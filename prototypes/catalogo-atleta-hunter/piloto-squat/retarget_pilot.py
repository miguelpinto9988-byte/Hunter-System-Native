import argparse,copy,io,sys,os,json,math,struct,hashlib,base64,zipfile,subprocess
import numpy as np
from scipy.spatial.transform import Rotation as R
from pathlib import Path
def readglb(raw):
 n=struct.unpack_from('<I',raw,12)[0];return json.loads(raw[20:20+n]),raw[28+n:]
def glb(g,b):
 g['buffers'][0]['byteLength']=len(b); j=json.dumps(g,separators=(',',':'),allow_nan=False,ensure_ascii=False).encode();j+=b' '*(-len(j)%4)
 return struct.pack('<4sIIII',b'glTF',2,28+len(j)+len(b),len(j),0x4e4f534a)+j+struct.pack('<II',len(b),0x004e4942)+b
def attr(g,body,i):
 a=g['accessors'][i];v=g['bufferViews'][a['bufferView']];l={'SCALAR':1,'VEC2':2,'VEC3':3,'VEC4':4,'MAT4':16}[a['type']]; dt={5126:'<f4',5121:'u1',5123:'<u2',5125:'<u4'}[a['componentType']]
 b=np.dtype(dt); x=np.ndarray((a['count'],l),dtype=b,buffer=body,offset=a.get('byteOffset',0)+v.get('byteOffset',0),strides=(v.get('byteStride',b.itemsize*l),b.itemsize))
 return x.astype(float)/np.iinfo(b).max if a.get('normalized') else x
def unit(a):return a/np.maximum(1e-12,np.linalg.norm(a))
I=np.eye(3); up=np.array([0.,1.,0.]); down=-up; X=np.array([1.,0.,0.]); Z=np.array([0.,0.,1.])
def turn(a,b):
 a,b=unit(a),unit(b); c=np.clip(a@b,-1,1); z=np.cross(a,b);
 if np.linalg.norm(z)<1e-9: return I if c>0 else R.from_rotvec(np.pi*unit(np.cross(a,X if abs(a@X)<.95 else Z))).as_matrix()
 return R.from_rotvec(np.arccos(c)*unit(z)).as_matrix()
def mix(a,b,k):return a@R.from_rotvec(R.from_matrix(a.T@b).as_rotvec()*k).as_matrix()
rx=lambda x:R.from_euler('x',x).as_matrix()
V=lambda *xs:np.array(xs,dtype=float)
z=zipfile.ZipFile(sys.argv[2])
raw=z.read('Hunter_3D/modelo/Sentadilla_3D.glb');g,body=readglb(raw)
meta=json.loads(z.read('Hunter_3D/guia/huesos.json'));bind={m['nombre']:V(*m['enlace_m']) for m in meta};par={m['nombre']:m['padre'] for m in meta};index={m['nombre']:m['nodo'] for m in meta}
M=g['nodes']; skin=g['skins'][0]
source=json.loads(Path(sys.argv[1]).read_text()); T=source['duration']; frames=np.asarray(source['frames']); idx={n:i for i,n in enumerate(source['names'])}
loc=lambda f,n:f[idx[n]]; L,Rt='.L','.R'; sides=[(1,L),(-1,Rt)];
# Find legacy model lateral axis from left/right hip offsets and its actual up axis from standing height.
sample0=frames[0]
hip=lambda f:(loc(f,'upperleg01'+L)+loc(f,'upperleg01'+Rt))*.5
foot=lambda f:(loc(f,'foot'+L)+loc(f,'foot'+Rt))*.5
Y=unit(hip(sample0)-foot(sample0)); axis=up
# The packaged scene is glTF Y-up; fail loudly if that is not the observed direction.
assert Y@up>.85,f'unexpected dominant up direction: {Y}'
rightToLeft=loc(sample0,'upperleg01'+L)-loc(sample0,'upperleg01'+Rt); rightToLeft-=up*(rightToLeft@up)
ox=unit(rightToLeft); oz=unit(np.cross(ox,up)); basis=np.stack([ox,up,oz],axis=1)
# Corroborate forward with toes; do not flip one axis (would reflect limbs).
assert np.median([(loc(f,'toe1-1.L')-loc(f,'foot.L'))@oz for f in frames])>0,'source faces the opposite direction; inspect matrices'
V0={}
for n in index:
 a=M[index[n]]; rm=R.from_quat(a.get('rotation',[0,0,0,1])).as_matrix(); v=np.array(a.get('translation',[0,0,0]),float)
 parent=par[n]
 V0[n]=(v,rm) if parent is None else (V0[parent][0]+V0[parent][1]@v,V0[parent][1]@rm)
scale=.885/np.mean([np.linalg.norm(loc(sample0,'upperleg01'+s)-loc(sample0,'lowerleg01'+s))+np.linalg.norm(loc(sample0,'lowerleg01'+s)-loc(sample0,'foot'+s)) for _,s in sides])
drop=max(.0001,np.max([hip(sample0)[1]-hip(f)[1] for f in frames])*scale)
def localvec(F,a,b):return basis.T@(loc(F,b)-loc(F,a))
def vecFrame(dir_,forward):
 y=unit(dir_); center=unit(np.cross(y,forward));return np.stack([center,y,np.cross(center,y)],axis=1)
def orthoZ(oldForward,up_):
 z=unit(oldForward-up_*(oldForward@up_));return z
def legFrame(h,k,side):
 y=unit(h-k);forward=R.from_euler('y',side*12,degrees=True).apply(Z);return vecFrame(y,forward)
def solve(h,a,pole,AA=.45,BB=.435):
 direction=a-h;D=np.linalg.norm(direction);assert abs(AA-BB)<D<AA+BB+1e-7,(D,h,a)
 unitD=unit(direction);u=(AA*AA-BB*BB+D*D)/(2*D)
 a2=pole-unitD*(pole@unitD)
 if np.linalg.norm(a2)<1e-5:a2=Z-unitD*(Z@unitD)
 return h+unitD*u+unit(a2)*np.sqrt(max(0,AA*AA-u*u))
def angDown(a,b):return math.degrees(math.acos(float(np.clip(unit(a)@unit(b),-1,1))))
def make(f):
 W={}
 def put(n,rot,pos=None):
  P=par[n]
  if pos is None:pos=W[P][0]+W[P][1]@(bind[n]-bind[P])
  W[n]=(pos,rot)
 delta=basis.T@(hip(f)-hip(sample0))*scale; dy,dz=delta[1],delta[2]
 u=np.clip(-dy/drop,0,1)
 lp=localvec(f,'spine05','spine02'); nt=localvec(f,'spine02','neck01'); hd=localvec(f,'neck01','head')
 pitch=np.arctan2(lp[2],lp[1]); pp=np.clip(pitch*.55,-.48,.70)
 pelvisRot=rx(pp);P=V0['Pelvis'][0]+V(delta[0],dy,dz)
 # Preserve catalog travel, only project hip down slightly if the new fixed-foot anatomy cannot reach.
 for _ in range(22):
  D=max(np.linalg.norm(P+pelvisRot@(bind['Thigh'+s]-bind['Pelvis'])-V0['Foot'+s][0]) for _,s in sides)
  if D<=.8845:break
  P[1]-=.0018
 assert P[1]>.29
 put('Pelvis',pelvisRot,P)
 put('Hem',pelvisRot,P+pelvisRot@V(0,.05+.072*u**1.25,0))
 put('Seat',rx((1-20*u)*np.pi/180))
 put('Spine',turn(up,lp)); put('Chest',turn(up,nt))
 put('Neck',turn(up,hd)); put('Head',mix(I,W['Neck'][1],.43)); put('Eyelids',W['Head'][1])
 for sign,s in sides:
  h=P+pelvisRot@(bind['Thigh'+s]-bind['Pelvis']); a,fo=V0['Foot'+s]
  oldH=loc(f,'upperleg01'+s); oldK=loc(f,'lowerleg01'+s)
  pole=basis.T@(oldK-oldH)
  k=solve(h,a,pole);t1=legFrame(h,k,sign);t2=legFrame(k,a,sign)
  put('Thigh'+s,t1,h);put('Shin'+s,t2,k)
  rb=mix(t1,t2,.5)
  put('Knee'+s,rb,k+rb@V(0,0,.0038*u*u));put('BackKnee'+s,rb,k+rb@V(0,0,-.045*u**1.9))
  put('Foot'+s,fo,a);put('HipFold'+s,mix(pelvisRot,t1,.50),h+V(sign*.0015*u,-.0015*u,-.004*u))
  vv=localvec(f,'upperarm01'+s,'lowerarm01'+s);ww=localvec(f,'lowerarm01'+s,'wrist'+s);hh=localvec(f,'wrist'+s,'finger3-1'+s)
  clav=W['Chest'][1];arm=turn(down,vv);fold=turn(arm@down,ww)@arm
  hand=turn(fold@down,hh)@fold
  put('Clavicle'+s,clav);put('UpperArm'+s,arm);put('Deltoid'+s,mix(clav,arm,.61))
  put('Forearm'+s,fold);put('ForearmTwist'+s,mix(fold,hand,.7));put('Hand'+s,hand)
  for finger in ['Index','Middle','Ring','Little']:
   for ix in [1,2]:
    n=f'{finger}{ix}{s}'
    put(n,W[par[n]][1]@R.from_euler('z',-sign*(10 if ix==1 else 16)*(1-.65*u),degrees=True).as_matrix())
  put('Thumb'+s,hand@rx(.11))
 return W
sampled=[make(f) for f in frames]
assert set(sampled[0])==set(index)
# Endpoint closure is measured, not forced. If mismatched we reject before producing any derivative.
loop=max(np.linalg.norm(sampled[0][n][0]-sampled[-1][n][0]) for n in index)
loopRot=max(np.linalg.norm(R.from_matrix(sampled[0][n][1].T@sampled[-1][n][1]).as_rotvec()) for n in index)
def track(n,k):
 p=par[n];rows=[]
 for W in sampled:
  tr,rot=W[n]
  if p:
   tr0,rot0=W[p];tr=rot0.T@(tr-tr0);rot=rot0.T@rot
  vals=tr if k=='translation' else R.from_matrix(rot).as_quat()
  if k=='rotation' and rows and vals@rows[-1]<0: vals=-vals
  rows.append(vals)
 return np.asarray(rows)
def emit(mode):
 out=bytearray(body);baked=copy.deepcopy(g)
 def add(rows,k):
  global _
  rows=np.asarray(rows,dtype='<f4')
  off=len(out);out.extend(rows.tobytes());vi=len(baked['bufferViews']);ai=len(baked['accessors'])
  baked['bufferViews'].append({'buffer':0,'byteOffset':off,'byteLength':int(rows.nbytes)})
  ac={'bufferView':vi,'componentType':5126,'count':len(rows),'type':k}
  if k=='SCALAR':ac.update({'min':[float(rows.min())],'max':[float(rows.max())]})
  baked['accessors'].append(ac);return ai
 iu=add(np.linspace(0,T,len(sampled)),'SCALAR'); C,S=[],[]
 for n in index:
  for k in ['translation','rotation']:
   y=track(n,k)
   if np.max(np.abs(y-y[0]))<2e-7:
    baked['nodes'][index[n]][k]=y[0].tolist();continue
   baked['nodes'][index[n]][k]=y[0].tolist()
   C.append({'sampler':len(S),'target':{'node':index[n],'path':k}});S.append({'input':iu,'output':add(y,'VEC3' if k=='translation' else 'VEC4'),'interpolation':'LINEAR'})
 baked['animations']=[{'name':'Sentadilla sin peso (catálogo squat — piloto de retarget)','samplers':S,'channels':C,'extras':{'catalogExerciseId':'squat','originalClip':'Sentadilla sin peso','sourceGlbSha256':source['sha'],'pilot':True,'contacts':'fixed with two-link IK','motionFrames':len(sampled)}}]
 assert baked['skins']==g['skins'] and baked['meshes']==g['meshes'] and baked['materials']==g['materials'] and baked['images']==g['images']
 assert bytes(out[:len(body)])==body
 return baked,glb(baked,bytes(out))
# Skin every target vertex for representative floor/contact evidence.
joints=skin['joints']; inv=attr(g,body,skin['inverseBindMatrices']).reshape((len(joints),4,4)).transpose(0,2,1)
prim=g['meshes'][0]['primitives']
P0=np.concatenate([attr(g,body,p['attributes']['POSITION']) for p in prim]); Pts=np.column_stack([P0,np.ones(len(P0))])
Jt=np.concatenate([attr(g,body,p['attributes']['JOINTS_0']) for p in prim]).astype(int)
Wt=np.concatenate([attr(g,body,p['attributes']['WEIGHTS_0']) for p in prim])
if np.max(np.abs(Wt.sum(1)-1))>.01:raise ValueError('unnormalized weights')
def skinned(W):
 world=[]
 for k in joints:
  p,r=W[M[k]['name']]; t=np.eye(4);t[:3,:3]=r;t[:3,3]=p;world.append(t)
 A=np.asarray(world)@inv; Vt=np.zeros((len(Pts),3))
 for i in range(4):Vt+=np.einsum('vij,vj->vi',A[Jt[:,i]],Pts)[:,:3]*Wt[:,i,None]
 return Vt
pts0=skinned(sampled[0]); floor0=float(pts0[:,1].min())
contact={s:(np.any((Jt==index['Foot'+s])&(Wt>.95),axis=1)&(pts0[:,1] < floor0+.010)) for _,s in sides}
assert all(m.sum()>20 for m in contact.values())
measured=[skinned(W) for W in sampled]
drift=max(float(np.linalg.norm((Vv-v0)[:,[0,2]],axis=1).max()) for V in measured for m in contact.values() for Vv,v0 in [(V[m],pts0[m])])
heightSpan=max(float(np.abs(V[m,1]-pts0[m,1]).max()) for V in measured for m in contact.values())
minY=min(float(V[:,1].min()) for V in measured)
poserr=max(abs(np.linalg.norm(W['Foot'+s][0]-W['Shin'+s][0])-.435) for W in sampled for _,s in sides)
if loop>.008 or loopRot>.12 or drift>.004 or minY<floor0-.008 or poserr>1e-6:raise ValueError(dict(loop=loop,loopRot=loopRot,drift=drift,floor=floor0,minY=minY,poserr=poserr))
baked,payload=emit('preview')
report=dict(source=source['sha'],seconds=T,samples=len(sampled),sourceScale=scale,sourceHipDropM=drop/scale,targetHipDropM=float(max(W['Pelvis'][0][1] for W in sampled)-min(W['Pelvis'][0][1] for W in sampled)),floorTargetM=floor0,minSkinnedYm=minY,vertexContactCount={s:int(v.sum()) for s,v in contact.items()},contactDriftM=drift,contactVerticalTravelM=heightSpan,maxJointEndpointDriftM=loop,maxJointEndpointAngleRadians=loopRot,maxLegLengthErrorM=poserr,outputTracks=len(baked['animations'][0]['channels']),outputBytes=len(payload),outputSha=hashlib.sha256(payload).hexdigest())
print(json.dumps(report,ensure_ascii=False),flush=True)

# Read back encoded float32 channels; validate half-frame interpolation, not only authoring poses.
baked2, payloadBin=readglb(payload);a=baked2['animations'][0]
tracks2={(ch['target']['node'],ch['target']['path']):attr(baked2,payloadBin,a['samplers'][ch['sampler']]['output']) for ch in a['channels']}
verts_between_min=math.inf;betweenDrift=0.
for j in range(len(sampled)-1):
 W={}
 for n,nodeId in index.items():
  parName=par[n]; D=baked2['nodes'][nodeId]; keys=[]
  for k in ['translation','rotation']:
   arr=tracks2.get((nodeId,k))
   if arr is not None:
    c,d=np.asarray(arr[j]),np.asarray(arr[j+1])
    if k=='rotation':
     cr,dr=R.from_quat(c),R.from_quat(d); cr=cr*R.from_rotvec((cr.inv()*dr).as_rotvec()*.5); vec=cr.as_quat()
    else:vec=(c+d)*.5
   else:vec=np.asarray(D[k])
   keys.append(vec)
  t,q=keys;r=R.from_quat(q).as_matrix()
  if parName: p0,r0=W[parName];t=p0+r0@t;r=r0@r
  W[n]=(t,r)
 Vv=skinned(W);verts_between_min=min(verts_between_min,float(Vv[:,1].min()))
 betweenDrift=max(betweenDrift,max(float(np.linalg.norm(Vv[m]-pts0[m],axis=1).max()) for m in contact.values()))
assert verts_between_min>=floor0-.001 and betweenDrift<.001,(verts_between_min,betweenDrift)
print(json.dumps({'interpolatedSamples':len(sampled)-1,'minSkinnedY':verts_between_min,'contactDrift3DM':betweenDrift}),flush=True)
if len(sys.argv)>3:
 target=Path(sys.argv[3]); target.mkdir(parents=True,exist_ok=True)
 import gzip,html
 def read(name):return z.read('Hunter_3D/herramientas/visor/'+name)
 opts={'centro':[0,.92,.08],'alto':2.15,'ancho':1.65,'giro':38,'original':False,'dur':T}
 page=read('viewer.html').decode()
 fields={'nombre':'Sentadilla sin peso · piloto de catálogo','cfg':json.dumps(opts,allow_nan=False),'seg':'4,1','ms':str(round(T*1000)),
   'estilo':'h1{font-size:clamp(19px,3.2vw,34px);max-width:50vw}',
   'licenses':'\\n'.join(read(n).decode() for n in ['OFL-Manrope.txt','OFL-Inter.txt']),
   'modelo.gz':base64.b64encode(gzip.compress(payload,9,mtime=0)).decode(),'respaldo.mp4':'','portada.jpg':''}
 for k in ['renderer.js','actions.js']:fields[k]=read(k).decode()
 for k in ['Inter_400Regular.ttf','Inter_700Bold.ttf','Manrope_700Bold.ttf']:fields[k]=base64.b64encode(read(k)).decode()
 a=page.index('<video id="backup"');b=page.index('</video>',a); page=page[:a]+'<video id="backup" preload="none">'+page[b:]
 a=page.index('<noscript>');b=page.index('</noscript>',a);page=page[:a]+'<noscript>Este visor requiere JavaScript y WebGL 2.'+page[b:]
 for k,v in fields.items():page=page.replace('@@'+k+'@@',v)
 assert '@@' not in page and gzip.decompress(base64.b64decode(fields['modelo.gz']))==payload

 (target/'Hunter-Piloto-Sentadilla-Retarget.glb').write_bytes(payload)
 (target/'Hunter-Piloto-Sentadilla-Retarget.html').write_text(page,encoding='utf-8')
 (target/'retarget-report.json').write_text(json.dumps({**report,'interpolatedBound':{'samples':len(sampled)-1,'minSkinnedY':verts_between_min,'contactDrift3DM':betweenDrift}},ensure_ascii=False,indent=2)+'\n',encoding='utf-8')
