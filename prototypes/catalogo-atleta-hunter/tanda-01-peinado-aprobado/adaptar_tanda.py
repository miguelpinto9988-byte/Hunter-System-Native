#!/usr/bin/env python3
"""Recreate the V4 test batch locally from the published prior HTML and the separately supplied approved model."""
import argparse
from pathlib import Path
import base64,gzip,hashlib,re,json,struct
from copy import deepcopy
import numpy as np

def read_glb(buf):
 assert len(buf)>=20 and struct.unpack_from('<4sII',buf)==(b'glTF',2,len(buf))
 n,t=struct.unpack_from('<I4s',buf,12);assert t==b'JSON'
 g=json.loads(buf[20:20+n])
 m,t=struct.unpack_from('<I4s',buf,20+n);assert t==b'BIN\0'
 b=buf[28+n:28+n+m];assert len(b)==m
 return g,b

def pack(g,b):
 g['buffers'][0]['byteLength']=len(b)
 j=json.dumps(g,ensure_ascii=False,separators=(',',':')).encode()
 j+=b' '*(-len(j)%4);b+=bytes(-len(b)%4)
 return struct.pack('<4sIII4s',b'glTF',2,28+len(j)+len(b),len(j),b'JSON')+j+struct.pack('<I4s',len(b),b'BIN\0')+b

parser=argparse.ArgumentParser(description=__doc__)
parser.add_argument('visor_anterior',type=Path)
parser.add_argument('atleta_aprobado_glb',type=Path)
parser.add_argument('salida',type=Path)
args=parser.parse_args()
def token(html,id):
 return re.search(fr'<script id="{id}"[^>]*>([^<]*)</script>',html)[1]
s=args.visor_anterior.read_text()
before=s
old=gzip.decompress(base64.b64decode(token(s,'binary')))
newdata=args.atleta_aprobado_glb.read_bytes()
assert hashlib.sha256(old).hexdigest()=='8ac119135f8ec8d4e2a19009f998784d536209326a50265a679e8dafda6d410f'
assert hashlib.sha256(newdata).hexdigest()=='c88efa557b2b302601a5eba632454c2a03f8bf49fc53c4f73c400be76f67338b'
orig,obb=read_glb(old);new,nbb=read_glb(newdata)
assert all(orig[i]==new[i] for i in ('nodes','animations','skins','textures','images'))
def material(g,p):
 return g['materials'][p['material']]['name']
def trim(g,b):
 g=deepcopy(g)
 # Renderer interprets an accessor via block(view), so preserve that view in full.
 used=set()
 def add(k):
  if isinstance(k,dict): 
   for key,val in k.items():
    if key=='bufferView' and isinstance(val,int):used.add(val)
    else:add(val)
  elif isinstance(k,list):
   for v in k:add(v)
 # Remove stale or replaced accessors only if not referenced.
 act=set()
 for obj in g['meshes']:
  for p in obj['primitives']:
   act.add(p['indices']); act.update(p['attributes'].values())
 for a in g['animations']:
  for sm in a['samplers']:act.update([sm['input'],sm['output']])
 for skin in g['skins']:act.add(skin['inverseBindMatrices'])
 # Maintain accessor numbering (placeholder takes no bytes).
 for i in range(len(g['accessors'])):
  if i not in act:g['accessors'][i]=None
 add(g['accessors']);add(g['images'])
 out=bytearray()
 for i,v in enumerate(g['bufferViews']):
  if i not in used:g['bufferViews'][i]=None;continue
  p=v.get('byteOffset',0);out.extend(bytes(-len(out)%4));v['byteOffset']=len(out);out.extend(b[p:p+v['byteLength']])
 # GLB standard requires valid arrays, remap compacted entries rather than leave placeholders.
 vm={j:i for i,j in enumerate(sorted(used))}
 am={j:i for i,j in enumerate(sorted(act))}
 g['bufferViews']=[v for v in g['bufferViews'] if v is not None]
 g['accessors']=[a for a in g['accessors'] if a is not None]
 for a in [*g['accessors'],*g['images']]:a['bufferView']=vm[a['bufferView']]
 for obj in g['meshes']:
  for p in obj['primitives']:
   p['indices']=am[p['indices']];p['attributes']={k:am[i] for k,i in p['attributes'].items()}
 for a in g['animations']:
  for sm in a['samplers']:
   for k in ('input','output'):sm[k]=am[sm[k]]
 for skin in g['skins']:skin['inverseBindMatrices']=am[skin['inverseBindMatrices']]
 return pack(g,out)
# Mobile-sized GPU attributes. Positions, skinning and all clip data remain exact.
packed=deepcopy(new); buf=bytearray(nbb)
hair=next(p for p in packed['meshes'][0]['primitives'] if material(packed,p)=='Castaño contorno')
for k,scale,dt,typ,cols in [('NORMAL',32767,'<i2',5122,3),('COLOR_0',255,'u1',5121,4)]:
 a=packed['accessors'][hair['attributes'][k]];old=packed['bufferViews'][a['bufferView']]
 f=np.frombuffer(nbb,'<f4',a['count']*cols,old.get('byteOffset',0)+a.get('byteOffset',0))
 u=np.rint(f*scale).astype(dt)
 assert np.max(abs(f-u.astype(float)/scale))<.5/scale+1e-6
 buf.extend(bytes(-len(buf)%4)); vi=len(packed['bufferViews'])
 packed['bufferViews'].append(dict(buffer=0,byteOffset=len(buf),byteLength=u.nbytes));buf.extend(u.tobytes())
 packed['accessors'][hair['attributes'][k]]=dict(bufferView=vi,componentType=typ,count=a['count'],type=a['type'],normalized=True)
blob=trim(packed,buf)
model64=base64.b64encode(gzip.compress(blob,9,mtime=0)).decode()
s=s.replace(token(s,'binary'),model64,1)
s=s.replace("'Cabello','Castaño','Cejas'","'Cabello','Castaño','Castaño contorno','Cejas'").replace('spec*=1.-hair*.42;', 'spec*=1.-hair*.74;').replace('float edge=highlight(n,R,v,finish.x)*rim*.515;','float edge=highlight(n,R,v,finish.x)*rim*mix(.515,.32,hair);').replace('vec3 albedo=shade*base;', 'light*=mix(vec3(1.),vec3(1.04,.94,.85),hair);\n vec3 albedo=shade*base;')
s=s.replace('Tanda 01','Tanda 01 · Peinado aprobado')
assert not re.search(r'<video\b',s,re.I)
assert token(s,'motions')==token(before,'motions') and token(s,'garment')==token(before,'garment')
assert gzip.decompress(base64.b64decode(token(s,'binary')))==blob
print('HTML bytes',len(s.encode()), flush=True)
assert len(s.encode())<5*1024*1024
args.salida.write_text(s)
