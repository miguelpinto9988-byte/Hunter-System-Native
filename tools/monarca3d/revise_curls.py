"""Bake exact biceps-clip corrections into a small, reproducible offline overlay.

Run after extracting the existing, checksum-verified Monarca payload archives:
  python tools/monarca3d/revise_curls.py --media /path/to/assets/monarca3d
Requires numpy and scipy (authoring only; the APK has no new dependency).
Original descriptors, mesh, skin, apparatus and other clips remain recoverable.
"""
import argparse
import copy
import csv
import gzip
import hashlib
import io
import json
import math
import re
import tarfile
from collections import defaultdict
from pathlib import Path

import numpy as np
from scipy.spatial.transform import Rotation as R, Slerp

ROOT = Path(__file__).resolve().parents[2]
ASSETS = ROOT / 'app/src/main/assets/monarca3d'
PACK = ROOT / 'tools/monarca3d/payload/addenda/082'
MANIFEST = ROOT / 'tools/monarca3d/curl-revision.json'
CATALOG = ROOT / 'tools/data/HunterSystem_V41.20_Catalogo_Completo.csv'
# Only elbow curls. Explicit IDs, never substring matching in the runtime.
DUMBBELL = {
    'supinated': 'curl curl_pause curl_slow curl-control18 curl-pause19 seatedcurl seatedcurl_pause seatedcurl_slow concentration concentration_pause concentration_slow'.split(),
    'alternating': 'altcurl altseatedcurl'.split(),
    'neutral': 'hammer hammer_pause hammer_slow althammer hammer-control18 home-hammer-cross23 home-hammer-cross23-pause23 home-hammer-cross23-tempo23 curlhold curlhold_short curlhold_easy'.split(),
    'pronated': 'reversecurl reversecurl_pause reversecurl_slow'.split(),
    'lateral': 'pau-lateralcurl'.split(),
    'combo': 'pau-curlcombo'.split(),
    'zottman': 'home-zottman23 home-zottman23-pause23 home-zottman23-tempo23'.split(),
}
# These already have specific load/support kinematics: verify, don't retarget
# their grip (rigid bar/EZ/handle, strap anchors) or unweighted movement.
PRESERVE = set('gym-curl-bb23 gym-curl-bb23-pause23 gym-curl-bb23-tempo23 gym-cable-curl23 gym-cable-curl23-pause23 gym-cable-curl23-tempo23 new46-trxcurl gym-preacher-bb23 gym-preacher-bb23-pause23 gym-preacher-bb23-tempo23 gym-preacherm30 gym-preacherm30-hold30 gym-preacherm30-ecc30 pau-armcurl'.split())
FAMILIES = {id: family for family, ids in DUMBBELL.items() for id in ids}
INDEX = json.loads((ASSETS / 'index.json').read_text())
SIDES = ('R', 'L')

def digest(data):
    return hashlib.sha256(data).hexdigest()

def get_accessor(doc, body, index):
    a = doc['accessors'][index]
    v = doc['bufferViews'][a['bufferView']]
    n = {'SCALAR': 1, 'VEC2': 2, 'VEC3': 3, 'VEC4': 4, 'MAT4': 16}[a['type']]
    dt = np.dtype({5126: '<f4', 5125: '<u4', 5123: '<u2', 5121: 'u1'}[a['componentType']])
    return np.ndarray((a['count'], n), dtype=dt, buffer=body,
                      offset=v.get('byteOffset', 0) + a.get('byteOffset', 0),
                      strides=(v.get('byteStride', dt.itemsize*n), dt.itemsize)).copy()

class Model:
    def __init__(self, media, filename):
        self.filename = filename
        self.desc = json.loads((media/'models'/filename).read_text())
        self.doc = json.loads(self.desc['json'])
        self.packs = [(media/'chunks'/f'{h}.bin').read_bytes() for h in self.desc['pack']]
        assert all(digest(b) == h for b,h in zip(self.packs,self.desc['pack']))
        self.body = bytearray(self.desc['bytes'])
        for pos, group, off, size in self.desc['parts']:
            self.body[pos:pos+size] = self.packs[group][off:off+size]
        self.original_size = len(self.body)
        self.nodes = {n['name']: i for i,n in enumerate(self.doc['nodes'])}
        self.parents = {child: i for i,n in enumerate(self.doc['nodes']) for child in n.get('children', [])}
        self.new_spans = []
    def animation(self, id):
        return next(a for a in self.doc['animations'] if a['name'] == INDEX[id]['clip'])
    def samples(self, sampler):
        return get_accessor(self.doc,self.body,sampler['input']).ravel(),get_accessor(self.doc,self.body,sampler['output'])
    def duration(self,a):
        return float(max(self.samples(s)[0][-1] for s in a['samplers']))
    def evaluate(self,a,times):
        nodes=self.doc['nodes'];nt=len(times);ns=len(nodes)
        ps=np.tile(np.array([n.get('translation',[0,0,0]) for n in nodes]),(nt,1,1))
        qs=np.tile(np.array([n.get('rotation',[0,0,0,1]) for n in nodes]),(nt,1,1))
        ss=np.tile(np.array([n.get('scale',[1,1,1]) for n in nodes]),(nt,1,1))
        for c in a['channels']:
            n=c['target']['node'];k=c['target']['path'];s=a['samplers'][c['sampler']]
            if k not in ('translation','scale','rotation'): continue
            mode=s.get('interpolation','LINEAR')
            assert mode in ('LINEAR','STEP')
            x,y=self.samples(s);ts=np.clip(times,x[0],x[-1])
            if mode=='STEP':
                (qs if k=='rotation' else ps if k=='translation' else ss)[:,n]=y[np.searchsorted(x,ts,side='right')-1]
            elif k=='rotation':
                qs[:,n]=Slerp(x,R.from_quat(y))(ts).as_quat() if len(x)>1 else y[0]
            else:
                (ps if k=='translation' else ss)[:,n]=np.stack([np.interp(ts,x,y[:,i]) for i in range(y.shape[1])],axis=1)
        return ps,qs,ss
    def world(self,ps,qs,ss):
        nt,ns=ps.shape[:2]
        local=np.tile(np.eye(4),(nt,ns,1,1))
        local[:,:,:3,:3]=R.from_quat(qs.reshape(-1,4)).as_matrix().reshape(nt,ns,3,3)*ss[:,:,None,:]
        local[:,:,:3,3]=ps
        world=local.copy()
        def walk(n,parent=None):
            if parent is not None:world[:,n]=world[:,parent]@local[:,n]
            for m in self.doc['nodes'][n].get('children',[]):walk(m,n)
        for n in self.doc['scenes'][self.doc.get('scene',0)]['nodes']:walk(n)
        return world
    def flex(self,world,side):
        p=world[:,:,:3,3];e=p[:,self.nodes['lowerarm01.'+side]];w=p[:,self.nodes['wrist.'+side]];s=p[:,self.nodes['upperarm01.'+side]]
        a=e-s;b=w-e
        return np.degrees(np.arccos(np.clip(np.sum(a*b,axis=1)/np.linalg.norm(a,axis=1)/np.linalg.norm(b,axis=1),-1,1)))
    def add_accessor(self,arr,kind):
        arr=np.ascontiguousarray(arr,dtype='<f4');data=arr.tobytes()
        pos=len(self.body);assert pos%4==0
        self.body+=data;self.new_spans.append((pos,data))
        v=len(self.doc['bufferViews']);self.doc['bufferViews'].append({'buffer':0,'byteOffset':pos,'byteLength':len(data)})
        a=len(self.doc['accessors']);r={'bufferView':v,'componentType':5126,'count':len(arr),'type':kind}
        if kind=='SCALAR':r.update(min=[float(arr.min())],max=[float(arr.max())])
        self.doc['accessors'].append(r)
        return a
    def replace_tracks(self,a,times,tracks):
        # Replace samplers only for exact channels; leave other animations and
        # their accessors untouched, including shared models.
        ta=self.add_accessor(times,'SCALAR')
        for (node,kind),values in tracks.items():
            c=next((c for c in a['channels'] if c['target']=={'node':node,'path':kind}),None)
            if c is None:
                c={'target':{'node':node,'path':kind}};a['channels'].append(c)
            if kind=='rotation':
                values=R.from_quat(values).as_quat()
                for i in range(1,len(values)):
                    if np.dot(values[i-1],values[i])<0: values[i]*=-1
            v=self.add_accessor(values,'VEC4' if kind=='rotation' else 'VEC3')
            c['sampler']=len(a['samplers'])
            a['samplers'].append({'input':ta,'output':v,'interpolation':'LINEAR'})
        # Unreferenced samplers must not inflate clip duration or confuse readers.
        used=sorted({c['sampler'] for c in a['channels']})
        remap={old:new for new,old in enumerate(used)}
        a['samplers']=[a['samplers'][i] for i in used]
        for c in a['channels']: c['sampler']=remap[c['sampler']]
    def pack(self):
        self.doc['buffers'][0]['byteLength']=len(self.body)
        personal=bytearray(self.packs[1]);parts=list(self.desc['parts'])
        for pos,data in self.new_spans:
            parts.append([pos,1,len(personal),len(data)]);personal+=data
        h=digest(personal)
        head=json.dumps(self.doc,ensure_ascii=False,separators=(',',':')).encode()
        head+=b' '*(-len(head)%4)
        assert len(head)<3000000 and len(self.body)<20000000
        out={'json':head.decode(),'bytes':len(self.body),'pack':[self.desc['pack'][0],h],'parts':parts}
        return out,h,bytes(personal)

def axial(theta):
    theta=np.asarray(theta)
    return R.from_rotvec(np.stack([np.zeros_like(theta),theta,np.zeros_like(theta)],axis=-1))

def angle(q,neutral):
    # Signed swing/twist decomposition about longitudinal forearm (+Y).
    r=(R.from_quat(q)*R.from_quat(neutral).inv()).as_quat()
    return (2*np.arctan2(r[:,1],r[:,3])+np.pi)%(2*np.pi)-np.pi

def smooth(t):
    t=np.clip(t,0,1)
    return t*t*(3-2*t)

def flex_fraction(f):
    return np.clip((f-f.min())/max(float(f.max()-f.min()),1e-6),0,1)

def reference(model,id):
    a=model.animation(id);t=np.linspace(0,model.duration(a),301)
    p,q,s=model.evaluate(a,t);w=model.world(p,q,s);result={}
    for side in SIDES:
        f=model.flex(w,side);peak=np.argmax(f);x=f[:peak+1];_,ii=np.unique(x,return_index=True)
        xx=x[ii];y=q[ii,model.nodes['wrist.'+side]]
        result[side]=(xx,Slerp(xx,R.from_quat(y)))
    return result

def reference_at(ref,side,f):
    x,interp=ref[side]
    return interp(np.clip(f,x.min(),x.max())).as_quat()

def movement_anchors(f,times):
    x=flex_fraction(f)
    active=np.flatnonzero(x>.0005)
    top=np.flatnonzero(x>.9999)
    # Include the exact low and high poses, omit idle tails from moving phases.
    start=max(0,active[0]-1);end=min(len(times)-1,active[-1]+1)
    return times[start],times[top[0]],times[top[-1]],times[end]

def zottman_schedule(total,id):
    # Preserve exact original clip duration (used by the offline viewer).
    # Pause variant holds palms-up for two seconds BEFORE the deliberate turn;
    # tempo variant devotes exactly three seconds to the lowering phase.
    rise=1.45 if id.endswith('-tempo23') else 1.55
    hold=2.0 if id.endswith('-pause23') else 0.12
    turn=.65;reset=.46
    fall=3.0 if id.endswith('-tempo23') else total-.22-rise-hold-turn-reset-.13
    margin=total-(rise+hold+turn+fall+reset)
    start=max(.06,margin*.6)
    return np.array([0,start,start+rise,start+rise+hold,start+rise+hold+turn,
                     start+rise+hold+turn+fall,start+rise+hold+turn+fall+reset,total])

def correct_cross_path(model,p,q,s,world,fparts):
    # The authored cross-body clip pulled the active elbow into the shirt.
    # Rotate at the shoulder, then re-aim the forearm toward the other side
    # of the chest while preserving both bone lengths and the neutral grip.
    oldworld=world.copy()
    for side in SIDES:
        part=smooth(fparts[side])
        upper=model.nodes['upperarm01.'+side]
        parent=model.parents[upper]
        parentrot=R.from_matrix(world[:,parent,:3,:3])
        # Forward flexion in glTF coordinates (+Z is anterior).
        forward=R.from_rotvec(np.stack([-math.radians(22)*part,np.zeros_like(part),np.zeros_like(part)],axis=-1))
        q[:,upper]=(parentrot.inv()*forward*parentrot*R.from_quat(q[:,upper])).as_quat()
    world=model.world(p,q,s)
    for side in SIDES:
        part=smooth(fparts[side])
        lo=model.nodes['lowerarm01.'+side];wi=model.nodes['wrist.'+side]
        elbow=world[:,lo,:3,3]
        target=oldworld[:,wi,:3,3].copy()
        target[:,2]+=.105*part
        a=world[:,wi,:3,3]-elbow;b=target-elbow
        a/=np.linalg.norm(a,axis=1)[:,None];b/=np.linalg.norm(b,axis=1)[:,None]
        delta=R.from_quat(np.column_stack([np.cross(a,b),1+np.sum(a*b,axis=1)]))
        parent=model.parents[lo];parentrot=R.from_matrix(world[:,parent,:3,:3])
        q[:,lo]=(parentrot.inv()*delta*parentrot*R.from_quat(q[:,lo])).as_quat()
    return model.world(p,q,s)

def revise(model,id,neutral_ref,reverse_ref,report):
    a=model.animation(id);total=model.duration(a);family=FAMILIES[id]
    # All samples use identical time grids, including exact endpoint.
    times=np.linspace(0,total,math.ceil(total*30)+1)
    oldp,oldq,olds=model.evaluate(a,times);oldworld=model.world(oldp,oldq,olds)
    source=times.copy()
    if family=='zottman':
        # Use the original elbow ascent/descent but explicitly stop at peak
        # while twisting. Reset palms only once the dumbbells are back down.
        f=model.flex(oldworld,'R');start,up,down,end=movement_anchors(f,times)
        schedule=zottman_schedule(total,id)
        assert np.all(np.diff(schedule)>=-1e-8), (id,schedule)
        # easing stays in original arm trajectory. Each phase holds the source
        # pose, not a blend that could lower the elbows during pronation.
        source=np.interp(times,schedule,[start,start,up,up,down,end,end,end])
    elif id=='curl-pause19':
        # The former pause was <1s at top despite the two-second guide.
        f=model.flex(oldworld,'R');start,up,down,end=movement_anchors(f,times)
        source=np.interp(times,[0,.2,1.7,3.7,5.7,total],[start,start,up,down,end,end])
    elif id=='curl-control18':
        f=model.flex(oldworld,'R');start,up,down,end=movement_anchors(f,times)
        source=np.interp(times,[0,.30,2.30,2.70,5.70,total],[start,start,up,down,end,end])
    p,q,s=model.evaluate(a,source);w=model.world(p,q,s)
    revisions={}
    if id.startswith('home-hammer-cross23'):
        parts={side:flex_fraction(model.flex(w,side)) for side in SIDES}
        w=correct_cross_path(model,p,q,s,w,parts)
        for side in SIDES:
            n=model.nodes['upperarm01.'+side]
            revisions[n,'rotation']=q[:,n].copy()

    roll_report={}
    for side in SIDES:
        f=model.flex(w,side);fpart=flex_fraction(f)
        wi=model.nodes['wrist.'+side];lo1=model.nodes['lowerarm01.'+side];lo2=model.nodes['lowerarm02.'+side]
        # Non-working arm of a concentration curl stays untouched.
        if family=='supinated' and id.startswith('concentration') and side=='L': continue
        neutral=reference_at(neutral_ref,side,f)
        wrist=R.from_quat(q[:,wi])
        theta=angle(wrist.as_quat(),neutral)
        if family=='alternating':
            # The resting hand remains neutral; only the rising arm turns palm
            # up. Near the end of descent it returns to neutral before swap.
            target=theta*smooth((fpart-.08)/.78)
            wrist=axial(target-theta)*wrist
            theta=target
        elif family=='zottman':
            # Source upstroke uses supinated wrist. Explicitly map the grip
            # through neutral to the pronated reference at top, then keep the
            # pronated grip on descent, reset only at the bottom.
            t0,t1,t2,t3,t4,t5,t6,t7=schedule
            turn=smooth((times-t3)/(t4-t3))
            reset=smooth((times-t5)/(t6-t5))
            amount=turn*(1-reset)
            # 84 degrees each side of neutral, measured from the authored
            # hammer/pronated clips. Never rotate the elbow out of its plane.
            sign=1 if side=='R' else -1
            rev=angle(reference_at(reverse_ref,side,f),neutral)
            # Keep a full supinated wrist through ascent.
            sup=np.full_like(f,sign*math.radians(84))
            # unwrap relative to neutral so interpolation travels through the
            # neutral grip, not the backwards 190-degree path.
            target=(1-amount)*sup+amount*rev
            wrist=axial(target-theta)*wrist
            theta=target
        # Put the twisting motion in the forearm, rather than in a single wrist
        # joint. Compensate at wrist: same hand world transform and grip/load.
        # The local-Y translations on these rig bones are collinear.
        assert np.max(np.abs(p[:,lo2,[0,2]]))<1e-5
        assert np.max(np.abs(p[:,wi,[0,2]]))<1e-5
        transfer=np.clip(theta,-math.radians(100),math.radians(100))
        prox=axial(transfer*.24);dist=axial(transfer*.76)
        q[:,lo1]=(R.from_quat(q[:,lo1])*prox).as_quat()
        q[:,lo2]=(prox.inv()*R.from_quat(q[:,lo2])*dist).as_quat()
        q[:,wi]=(dist.inv()*wrist).as_quat()
        for node in (lo1,lo2,wi):revisions[node,'rotation']=q[:,node].copy()
        roll_report[side]=float(np.degrees(np.max(np.abs(theta))))
    # If source timing changed, resample all dynamic channels, including
    # finger/load/torso transforms. Static channels need not be duplicated.
    if not np.array_equal(source,times):
        for c in a['channels']:
            node=c['target']['node'];kind=c['target']['path']
            if kind not in ('translation','rotation','scale'):continue
            _,values=model.samples(a['samplers'][c['sampler']])
            if len(values)>2 or not np.allclose(values[0],values[-1],atol=1e-7):
                revisions[node,kind]={'translation':p,'rotation':q,'scale':s}[kind][:,node].copy()
    after=model.world(p,q,s)
    # Elbows, hand positions and limb lengths do not drift. Every preserved
    # grip maintains its world orientation; altered grips remain aligned.
    for side in SIDES:
        for name in ('lowerarm01.','lowerarm02.','wrist.'):
            node=model.nodes[name+side]
            assert np.max(np.linalg.norm(after[:,node,:3,3]-w[:,node,:3,3],axis=1))<1e-4,(id,name)
        if family not in ('alternating','zottman'):
            node=model.nodes['wrist.'+side]
            assert np.max(np.abs(after[:,node]-w[:,node]))<2e-4,(id,side)
    assert np.isfinite(q).all()
    model.replace_tracks(a,times,revisions)
    assert abs(model.duration(a)-total)<.0001
    # Verify serialized animation samples, not merely the authoring arrays.
    actual=model.world(*model.evaluate(a,times))
    for side in SIDES:
        n=model.nodes['wrist.'+side]
        assert np.max(np.abs(actual[:,n]-after[:,n]))<2e-4,(id,side,'serialized')
    report[id]={'family':family,'duration':round(total,3),'tracks':len(revisions),'forearmRollDegrees':roll_report}
    if family=='zottman':report[id]['phasesSeconds']=[round(float(x),3) for x in schedule]
    if id in ('curl-pause19','curl-control18'):report[id]['tempoCorrected']=True

def make_tar(files):
    bio=io.BytesIO()
    with gzip.GzipFile(fileobj=bio,mode='wb',mtime=0,filename='',compresslevel=9) as gz:
        with tarfile.open(fileobj=gz,mode='w') as tar:
            for name,data in sorted(files.items()):
                info=tarfile.TarInfo(name);info.size=len(data);info.mtime=0;info.mode=0o644
                tar.addfile(info,io.BytesIO(data))
    return bio.getvalue()

def main():
    p=argparse.ArgumentParser();p.add_argument('--media',type=Path,required=True);args=p.parse_args()
    media=args.media
    with CATALOG.open(encoding='utf-8-sig') as f:rows=list(csv.DictReader(f,delimiter=';'))
    scope={r['id'] for r in rows if re.search(r'curl|bíceps|biceps|martillo|zottman|scott',r['ejercicio'],re.I) and 'femoral' not in r['ejercicio'].lower()}
    assert scope==set(FAMILIES)|PRESERVE,(scope^(set(FAMILIES)|PRESERVE))
    assert not set(FAMILIES)&PRESERVE and scope<=INDEX.keys()
    neutral=Model(media,INDEX['hammer']['file']);reverse=Model(media,INDEX['reversecurl']['file'])
    nr=reference(neutral,'hammer');rr=reference(reverse,'reversecurl')
    groups=defaultdict(list)
    for id in FAMILIES:groups[INDEX[id]['file']].append(id)
    files={};report={};model_hashes={}
    for name,ids in sorted(groups.items()):
        m=Model(media,name)
        original=copy.deepcopy(m.doc['animations'])
        for id in ids:revise(m,id,nr,rr,report)
        names={INDEX[id]['clip'] for id in ids}
        assert [a for a in original if a['name'] not in names]==[a for a in m.doc['animations'] if a['name'] not in names]
        desc,h,personal=m.pack()
        payload=json.dumps(desc,ensure_ascii=False,separators=(',',':')).encode()
        files['monarca3d/curl-revision/models/'+name]=payload
        model_hashes[name]=digest(payload)
        assert not (media/'chunks'/f'{h}.bin').exists()
        files['monarca3d/chunks/'+h+'.bin']=personal
        print(name,ids,flush=True)
    for id in sorted(PRESERVE):
        m=Model(media,INDEX[id]['file']);a=m.animation(id);t=np.linspace(0,m.duration(a),31);w=m.world(*m.evaluate(a,t))
        f=[float(np.ptp(m.flex(w,s))) for s in SIDES]
        assert max(f)>35,(id,f)
        report[id]={'family':'preserved-apparatus-or-unweighted','duration':round(m.duration(a),3),'flexionRangeDegrees':[round(x,1) for x in f]}
    raw=make_tar(files);PACK.mkdir(parents=True,exist_ok=True)
    for old in PACK.glob('demo-*.part'):old.unlink()
    for i in range(0,len(raw),900000):(PACK/f'demo-{i//900000:03}.part').write_bytes(raw[i:i+900000])
    (PACK/'archive.sha256').write_text(digest(raw)+'\n')
    MANIFEST.write_text(json.dumps({'schema':1,'models':sorted(groups),'modelSha256':model_hashes,'revisedIds':sorted(FAMILIES),'preservedIds':sorted(PRESERVE),'report':report,'archiveBytes':len(raw),'archiveSha256':digest(raw)},ensure_ascii=False,indent=2)+'\n')
    print(json.dumps({'reviewed':len(scope),'revised':len(FAMILIES),'preserved':len(PRESERVE),'models':len(groups),'archiveBytes':len(raw)}))
if __name__=='__main__':main()
