"""Verify baked motion from the real packed assets, not from synthetic poses.

Usage: python tools/monarca3d/verify_curl_revision.py --media <original monarca3d>
Authoring QA requires numpy/scipy; check_apk.py separately verifies the final APK.
"""
import argparse
import io
import json
import tempfile
import tarfile
from pathlib import Path

import numpy as np
from scipy.spatial.transform import Rotation as R

from revise_curls import Model, INDEX, FAMILIES, PRESERVE, MANIFEST, PACK, digest, SIDES


def setup_media(original, revision, dest):
    raw=b''.join(p.read_bytes() for p in sorted(PACK.glob('demo-*.part')))
    assert digest(raw)==revision['archiveSha256']==(PACK/'archive.sha256').read_text().strip()
    assert len(raw)==revision['archiveBytes']
    for sub in ('models','chunks'):
        (dest/sub).mkdir()
        for f in (original/sub).iterdir():
            (dest/sub/f.name).symlink_to(f.resolve())
    replaced=set()
    with tarfile.open(fileobj=io.BytesIO(raw),mode='r:gz') as tar:
        for item in tar:
            assert item.isfile()
            data=tar.extractfile(item).read()
            if item.name.startswith('monarca3d/curl-revision/models/'):
                name=Path(item.name).name
                assert name in revision['models'] and name not in replaced
                assert digest(data)==revision['modelSha256'][name]
                target=dest/'models'/name
                assert target.is_symlink()
                target.unlink()
                replaced.add(name)
            else:
                assert item.name.startswith('monarca3d/chunks/')
                name=Path(item.name).name
                assert name==digest(data)+'.bin'
                target=dest/'chunks'/name
                assert not target.exists()
            target.write_bytes(data)
    assert replaced==set(revision['models'])

def pose(model,id,t):
    return model.world(*model.evaluate(model.animation(id),np.asarray(t,dtype=float)))

def grip_normal(m,w,side='R'):
    p=w[:,:,:3,3]
    wrist=p[:,m.nodes['wrist.'+side]]
    n=np.cross(p[:,m.nodes['finger1-1.'+side]]-wrist,p[:,m.nodes['finger3-1.'+side]]-wrist)
    return n/np.linalg.norm(n,axis=1)[:,None]

def degrees(a,b):
    return float(np.degrees(np.arccos(np.clip(np.dot(a,b),-1,1))))

def main():
    parser=argparse.ArgumentParser();parser.add_argument('--media',type=Path,required=True);a=parser.parse_args()
    src=a.media.resolve()
    revision=json.loads(MANIFEST.read_text())
    assert set(revision['revisedIds'])==set(FAMILIES)
    assert set(revision['preservedIds'])==PRESERVE
    with tempfile.TemporaryDirectory() as tmp:
        dst=Path(tmp);setup_media(src,revision,dst)
        models={}
        for id in sorted(set(FAMILIES)|PRESERVE):
            file=INDEX[id]['file']
            old=Model(src,file);new=Model(dst,file);models[id]=new
            a0=old.animation(id);a1=new.animation(id)
            assert abs(old.duration(a0)-new.duration(a1))<1e-4
            for field in ('meshes','nodes','skins','materials','images','textures'):
                assert old.doc.get(field)==new.doc.get(field),(id,field)
            assert new.body[:len(old.body)]==old.body,(id,'geometry and original data')
            if id in PRESERVE:
                assert old.desc==new.desc
            for clip in old.doc['animations']:
                if clip['name'] not in {INDEX[e]['clip'] for e in FAMILIES if INDEX[e]['file']==file}:
                    assert clip in new.doc['animations'],(id,'unrelated clip')
            t=np.linspace(0,new.duration(a1),121);w=pose(new,id,t)
            assert np.isfinite(w).all()
            for side in SIDES:
                el=w[:,new.nodes['lowerarm01.'+side],:3,3];wr=w[:,new.nodes['wrist.'+side],:3,3]
                assert np.ptp(np.linalg.norm(wr-el,axis=1))<.0002,(id,side,'arm length')
            assert max(np.ptp(new.flex(w,s)) for s in SIDES)>35,(id,'motion missing')
        top={}
        for id in ('curl','hammer','reversecurl','pau-lateralcurl','althammer','home-hammer-cross23'):
            m=models[id];t=np.linspace(0,m.duration(m.animation(id)),181);w=pose(m,id,t);i=np.argmax(m.flex(w,'R'))
            top[id]=(grip_normal(m,w)[i],w[i,m.nodes['wrist.R'],:3,3])
        separation={a+' vs '+b:round(degrees(top[a][0],top[b][0]),1)
                    for a,b in [('curl','hammer'),('hammer','reversecurl'),('curl','reversecurl')]}
        assert separation['curl vs hammer']>55 and separation['hammer vs reversecurl']>55
        assert separation['curl vs reversecurl']>120
        assert abs(top['pau-lateralcurl'][1][0])>abs(top['curl'][1][0])+.09
        assert top['home-hammer-cross23'][1][0]>top['althammer'][1][0]+.20
        # Crossing arm stays anterior to the shirt, rather than following the
        # original trajectory through the torso. Check all three tempos.
        for id in ('home-hammer-cross23','home-hammer-cross23-pause23','home-hammer-cross23-tempo23'):
            m=models[id];old=Model(src,INDEX[id]['file'])
            t=np.linspace(0,m.duration(m.animation(id)),161)
            after=pose(m,id,t);before=pose(old,id,t)
            for side in SIDES:
                i=int(np.argmax(old.flex(before,side)))
                elbow=m.nodes['lowerarm01.'+side];mid=m.nodes['lowerarm02.'+side]
                assert after[i,elbow,2,3]-before[i,elbow,2,3]>.055,(id,side,'elbow clearance')
                assert after[i,mid,2,3]-before[i,mid,2,3]>.07,(id,side,'forearm clearance')
                assert abs(after[i,m.nodes['wrist.'+side],0,3])<.10,(id,side,'cross body')
        for id in ('altcurl','altseatedcurl','althammer'):
            m=models[id];w=pose(m,id,np.linspace(0,m.duration(m.animation(id)),161))
            l,r=m.flex(w,'L'),m.flex(w,'R')
            assert l[np.argmax(r)]<l.min()+12 and r[np.argmax(l)]<r.min()+12
        zreport={}
        for id in FAMILIES:
            if FAMILIES[id]!='zottman':continue
            m=models[id];t=revision['report'][id]['phasesSeconds'];w=pose(m,id,[0,t[2],t[3],(t[3]+t[4])/2,t[4],t[5],t[6]])
            f=m.flex(w,'R');n=grip_normal(m,w)
            assert np.ptp(f[1:5])<.5,(id,f)
            assert degrees(n[2],n[4])>145,(id,'top turn')
            assert abs(f[0]-f[5])<.5 and abs(f[0]-f[6])<.5
            assert degrees(n[0],n[6])<3
            if id.endswith('-pause23'):assert abs(t[3]-t[2]-2)<.002
            if id.endswith('-tempo23'):assert abs(t[5]-t[4]-3)<.002
            zreport[id]={'turnDegrees':round(degrees(n[2],n[4]),1),'peakFlexionDrift':round(float(np.ptp(f[1:5])),3)}
        for id,hold_start,hold_end,lower_end in [('curl-pause19',1.7,3.7,5.7),('curl-control18',2.3,2.7,5.7)]:
            m=models[id];w=pose(m,id,[0,hold_start,(hold_start+hold_end)/2,hold_end,lower_end]);f=m.flex(w,'R')
            assert np.ptp(f[1:4])<.5 and abs(f[4]-f[0])<.5,(id,f)
        print(json.dumps({'verifiedClips':len(models),'revised':len(FAMILIES),'preserved':len(PRESERVE),'gripSeparationDegrees':separation,'zottman':zreport,'originalMeshAndEquipmentUnchanged':True,'pauseAndReturnChecked':True},ensure_ascii=False))
if __name__=='__main__':main()
