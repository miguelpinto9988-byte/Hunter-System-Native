import sys,json,hashlib,io,tarfile,struct
from pathlib import Path
BASE=Path(sys.argv[1])
NAME='monarca3d/models/sentadilla-caida-baja-15c86afdf41d.json'
def fetch(k):return (BASE/k).read_bytes()
b=b''.join(fetch(f'demo-{i:03}.part') for i in range(16))
assert hashlib.sha256(b).hexdigest()==fetch('archive.sha256').decode().strip()
a=tarfile.open(fileobj=io.BytesIO(b),mode='r:gz')
d=json.load(a.extractfile(NAME)); j=json.loads(d['json'])
import numpy as np
from scipy.spatial.transform import Rotation as R
body=bytearray(d['bytes']); packs=[a.extractfile('monarca3d/chunks/'+h+'.bin').read() for h in d['pack']]
for pos,g,off,n in d['parts']:body[pos:pos+n]=packs[g][off:off+n]
head=d['json'].encode()
source=struct.pack('<4sIIII',b'glTF',2,28+len(head)+len(body),len(head),0x4e4f534a)+head+struct.pack('<II',len(body),0x004e4942)+body
hs=hashlib.sha256(source).hexdigest();assert hs.startswith('15c86afdf41d'),hs
def acc(g,b,i):
 ac=g['accessors'][i];vi=g['bufferViews'][ac['bufferView']];l={'SCALAR':1,'VEC3':3,'VEC4':4}[ac['type']]
 return np.ndarray((ac['count'],l),dtype='<f4',buffer=b,offset=vi.get('byteOffset',0)+ac.get('byteOffset',0),strides=(vi.get('byteStride',l*4),4)).astype(float)
an=next(x for x in j['animations'] if x['name']=='Sentadilla sin peso')
times=[];tracks={}
for sub in an['channels']:
 t=sub['target']; sp=an['samplers'][sub['sampler']]; ii,oo=acc(j,body,sp['input']).flatten(),acc(j,body,sp['output'])
 tracks[(t['node'],t['path'])]=(ii,oo,sp.get('interpolation','LINEAR'));times.append(ii)
def value(track,tm,kind):
 ii,oo,typ=track
 ix=min(len(ii)-1,max(0,int(np.searchsorted(ii,tm,side='right')-1)))
 if typ=='STEP' or len(ii)==1 or ix+1==len(ii):return oo[3*ix+1] if typ=='CUBICSPLINE' else oo[ix]
 if tm<=ii[0]:return oo[1] if typ=='CUBICSPLINE' else oo[0]
 dt=ii[ix+1]-ii[ix];q=(tm-ii[ix])/dt
 if typ=='CUBICSPLINE':
  a,b,c,e=oo[3*ix+1],oo[3*ix+2],oo[3*ix+3],oo[3*ix+4]
  return (2*q**3-3*q*q+1)*a+(q**3-2*q*q+q)*dt*b+(q**3-q*q)*dt*c+(-2*q**3+3*q*q)*e
 assert typ=='LINEAR',typ
 a,b=oo[ix],oo[ix+1]
 if kind=='rotation':
  a,b=R.from_quat(a),R.from_quat(b)
  return (a*R.from_rotvec((a.inv()*b).as_rotvec()*q)).as_quat()
 return a*(1-q)+b*q
total=max(x[-1] for x in times); print('source verified',hs,'time',total, 'allFrames',sorted(set(len(x) for x in times)),'interpolations',sorted({v[2] for v in tracks.values()}),file=sys.stderr,flush=True)
names=['spine05','spine04','spine02','neck01','head']+[n+s for s in ['.L','.R'] for n in ['upperleg01','lowerleg01','foot','toe1-1','upperarm01','lowerarm01','wrist','finger3-1']]
js={n['name']:i for i,n in enumerate(j['nodes']) if 'name'in n}; parent={ch:i for i,n in enumerate(j['nodes']) for ch in n.get('children',[])}
frames=[]
for tm in np.linspace(0,total,121):
 cache={}
 def world(i):
  if i in cache:return cache[i]
  n=j['nodes'][i]
  a=[]
  for k,v in [('translation',n.get('translation',[0,0,0])),('rotation',n.get('rotation',[0,0,0,1])),('scale',n.get('scale',[1,1,1]))]:
   if (i,k) in tracks:v=value(tracks[(i,k)],tm,k)
   a.append(np.asarray(v))
  p,q,s=a; m=np.eye(4);m[:3,:3]=R.from_quat(q).as_matrix()@np.diag(s);m[:3,3]=p
  if i in parent:m=world(parent[i])@m
  cache[i]=m;return m
 frames.append([[float(v) for v in np.round(world(js[n])[:3,3],6)] for n in names])
print(json.dumps(dict(names=names,frames=frames,duration=total,sha=hs),separators=(',',':')))
