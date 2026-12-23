#!/usr/bin/env python3
"""Convert the approved offline V4 catalogue into exact-ID Android media.
The accepted 1,144 GLBs are reconstructed byte for byte; the 16 earlier
approved viewer motions are exported using their own mesh, weights and tracks.
No retired exercise is assigned another exercise's demonstration.
"""
import argparse,base64,collections,gzip,hashlib,json,re,struct,tarfile,io
from pathlib import Path
import numpy as np

def digest(b):return hashlib.sha256(b).hexdigest()
def pack_glb(j,b):
 j=json.dumps(j,separators=(',',':'),ensure_ascii=False).encode()
 j+=b' '*(-len(j)%4);b+=bytes(-len(b)%4)
 return struct.pack('<4sIII4s',b'glTF',2,28+len(j)+len(b),len(j),b'JSON')+j+struct.pack('<I4s',len(b),b'BIN\0')+b
def split(raw):
 n=struct.unpack_from('<I',raw,12)[0];assert raw[:4]==b'glTF' and struct.unpack_from('<I',raw,8)[0]==len(raw)
 return raw[20:20+n].decode(),raw[28+n:]
def token(s,id):return re.search(r'<script id="'+id+r'"[^>]*>(.*?)</script>',s,re.S)[1]
def dumbbell():
 pv=[]
 def cyl(z0,z1,r,color):
  def pt(a,z):return [np.cos(a)*r,np.sin(a)*r,z]
  def v(p,n):pv.append([*p,*n,*color])
  for j in range(24):
   a=j*np.pi/12;b=(j+1)*np.pi/12;n=[np.cos(a),np.sin(a),0];m=[np.cos(b),np.sin(b),0]
   p,q,s,t=pt(a,z0),pt(b,z0),pt(a,z1),pt(b,z1)
   for pp,nn in [(p,n),(q,m),(t,m),(p,n),(t,m),(s,n),([0,0,z0],[0,0,-1]),(q,[0,0,-1]),(p,[0,0,-1]),([0,0,z1],[0,0,1]),(s,[0,0,1]),(t,[0,0,1])]:v(pp,nn)
 for args in [(-.105,.105,.013,[.46,.49,.51]),(-.106,-.066,.048,[.15,.19,.24]),(.066,.106,.048,[.15,.19,.24]),(-.108,-.102,.036,[.18,.57,.56]),(.102,.108,.036,[.18,.57,.56])]:cyl(*args)
 return np.array(pv,dtype='<f4')
def legacy_glb(s,exercise):
 raw=gzip.decompress(base64.b64decode(token(s,'binary')));h,b=split(raw);g=json.loads(h);b=bytearray(b)
 clips=json.loads(gzip.decompress(base64.b64decode(token(s,'motions'))));assert len(clips)==1 and clips[0]['id']==exercise;m=clips[0]
 # Bake precisely the original custom viewer's garment weights.
 rows=json.loads(token(s,'garment'));alpha=.19 if m['id']=='jumpjack' or m.get('camera_mode')=='jump' else .24
 primitive=next(x for x in g['meshes'][0]['primitives'] if g['materials'][x['material']]['name']=='Petroleo')
 def arr(attr,typ):
  a=g['accessors'][primitive['attributes'][attr]];v=g['bufferViews'][a['bufferView']]
  return np.frombuffer(b,dtype=typ,count=a['count']*4,offset=v.get('byteOffset',0)+a.get('byteOffset',0)).reshape(-1,4).copy(),v.get('byteOffset',0)+a.get('byteOffset',0)
 ji,jo=arr('JOINTS_0','u1');we,wo=arr('WEIGHTS_0','<f4')
 for i,rawWeight,bs in rows:
  c=alpha*rawWeight;d={}
  for k,w in zip(ji[i],we[i]):d[int(k)]=d.get(int(k),0)+float(w)*(1-c)
  for k,w in bs:d[k]=d.get(k,0)+w*c
  ss=sorted(d.items(),key=lambda x:-x[1])[:4];su=sum(x[1] for x in ss)
  ji[i]=[ss[k][0] if k<len(ss) else 0 for k in range(4)];we[i]=[ss[k][1]/su if k<len(ss) else 0 for k in range(4)]
 b[jo:jo+ji.nbytes]=ji.tobytes();b[wo:wo+we.nbytes]=we.tobytes()
 common=bytes(b)
 def accessor(values,typ,target=None):
  a=np.asarray(values,dtype='<f4').reshape(-1,{'SCALAR':1,'VEC3':3,'VEC4':4}[typ])
  b.extend(bytes(-len(b)%4));vi=len(g['bufferViews']);view=dict(buffer=0,byteOffset=len(b),byteLength=a.nbytes)
  if target:view['target']=target
  g['bufferViews'].append(view);b.extend(a.tobytes());i=len(g['accessors'])
  a0=dict(bufferView=vi,componentType=5126,count=len(a),type=typ)
  if target==34962 or typ=='SCALAR':a0.update(min=a.min(0).tolist(),max=a.max(0).tolist())
  g['accessors'].append(a0);return i
 for i,(q,t) in enumerate(m['base']):g['nodes'][i]['rotation']=q;g['nodes'][i]['translation']=t
 tracks=[(j,k,t,v) for j,k,t,v in m['tracks']]
 def mesh(vals):
  a=np.array(vals,dtype='<f4').reshape(-1,9);mi=len(g['meshes'])
  material=len(g['materials']);g['materials'].append({'name':'Equipo V4','pbrMetallicRoughness':{'baseColorFactor':[1,1,1,1],'metallicFactor':.15,'roughnessFactor':.62}})
  g['meshes'].append({'primitives':[{'attributes':{'POSITION':accessor(a[:,:3],'VEC3',34962),'NORMAL':accessor(a[:,3:6],'VEC3',34962),'COLOR_0':accessor(a[:,6:9],'VEC3',34962)},'material':material,'mode':4}]})
  return mi
 if m.get('equip') and not m.get('gear'):
  mi=mesh(dumbbell())
  for i,x in [(19,-.0292),(40,.0292)]:
   j=len(g['nodes']);g['nodes'].append({'name':f'Mancuerna V4 {i}','mesh':mi,'translation':[x,-.0885,.003]});g['nodes'][i].setdefault('children',[]).append(j)
 if m.get('gear'):
  ge=m['gear'];meshes=[mesh(x) for x in ge['meshes']];off=len(g['nodes'])
  for n in ge['nodes']:
   d=dict(name=n.get('name','Equipo'),translation=n.get('t',[0,0,0]),rotation=n.get('r',[0,0,0,1]),scale=n.get('s',[1,1,1]))
   if n['mesh']>=0:d['mesh']=meshes[n['mesh']]
   g['nodes'].append(d)
  for i,n in enumerate(ge['nodes']):
   if n['parent']<0:g['scenes'][g.get('scene',0)]['nodes'].append(off+i)
   else:g['nodes'][off+n['parent']].setdefault('children',[]).append(off+i)
   tracks.extend((off+i,k,t,v) for k,t,v in n['tracks'])
 samples=[];channels=[];times={}
 for j,k,t,v in tracks:
  tid=tuple(t)
  if tid not in times:times[tid]=accessor(t,'SCALAR')
  a=np.asarray(v,dtype='<f4').reshape(-1,4 if k=='rotation' else 3)
  assert len(a)==len(t)
  if k=='rotation':
   a/=np.linalg.norm(a,axis=1)[:,None];a[1:]*=np.cumprod(np.where((a[1:]*a[:-1]).sum(1)<0,-1,1))[:,None]
  channels.append(dict(sampler=len(samples),target=dict(node=j,path=k)));samples.append(dict(input=times[tid],output=accessor(a,'VEC4' if k=='rotation' else 'VEC3'),interpolation='LINEAR'))
 g['animations']=[dict(name=m['name'],channels=channels,samplers=samples)]
 g['extras']={**g.get('extras',{}),'catalogId':exercise,'playback':'once' if m.get('once') else 'loop','migration':'approved V4 legacy viewer export'}
 b.extend(bytes(-len(b)%4));g['buffers'][0]['byteLength']=len(b)
 return pack_glb(g,bytes(b)),common,m

def main():
 ap=argparse.ArgumentParser();ap.add_argument('html',type=Path);ap.add_argument('--out',type=Path,required=True);ap.add_argument('--catalog',type=Path,required=True);ap.add_argument('--old-index',type=Path,required=True);ap.add_argument('--old-viewer',type=Path,required=True);a=ap.parse_args()
 s=a.html.read_bytes();assert digest(s)=='dd8a4d981e7ca467d37d0f9b8207586c014d4845fd5f137a11a4f81ea0616343'
 refs=json.loads(re.search(rb'<script type="application/json" id="catalog">(.*?)</script>',s,re.S)[1]);assert len(refs)==len({x['id'] for x in refs})==1160
 catalog=json.loads(a.catalog.read_text());assert set(x['id'] for x in catalog)=={x['id'] for x in refs}
 old=json.loads(a.old_index.read_text());oldfinite=json.loads(re.search(r'const oneShotDurations = (\{.*?\});',a.old_viewer.read_text(),re.S)[1])
 spans={x[1].decode():x.span(2) for x in re.finditer(rb'<script type="text/plain" id="(b\d+)">(.*?)</script>',s,re.S)}
 cnt=collections.Counter(c for e in refs if e['kind']=='glb' for c in e['chunks'][1:])
 cache={}
 def get(k):
  if k in cache:return cache[k]
  p,q=spans[k];d=gzip.decompress(base64.b64decode(s[p:q]))
  if cnt[k]>1:cache[k]=d
  return d
 out=a.out;(out/'chunks').mkdir(parents=True,exist_ok=True);(out/'models').mkdir(exist_ok=True)
 def chunk(data):
  h=digest(data);p=out/'chunks'/f'{h}.bin'
  if not p.exists():p.write_bytes(data)
  return h
 rawCount=converted=0;index={};receipt={};commonCache={}
 for num,e in enumerate(refs):
  i=e['id'];legacy=False
  if e['kind']=='glb':
   header=get(e['chunks'][0]);n=struct.unpack_from('<I',header,12)[0];head=header[20:20+n].decode()
   blocks=[get(k) for k in e['chunks'][1:]];raw=header+b''.join(blocks);assert digest(raw)==e['sha256'] and len(raw)==e['bytes'],i
   commonKeys=tuple(k for k in e['chunks'][1:] if cnt[k]>1)
   keys=e['chunks'][1:];rawCount+=1
  else:
   html=b''.join(get(k) for k in e['chunks']).decode('utf8');raw,common,m=legacy_glb(html,i);head,body=split(raw)
   assert body.startswith(common);keys=['legacy-'+digest(common),'unique-'+i];blocks=[common,body[len(common):]];commonKeys=(keys[0],);converted+=1;legacy=True
  g=json.loads(head);assert len(g['animations'])==1;clip=g['animations'][0]['name'];assert g['skins'] and not any('uri' in z for z in g.get('images',[])+g['buffers'])
  shared={};personal=bytearray();common=bytearray();parts=[];pos=0
  for k,blob in zip(keys,blocks):
   if k in commonKeys:
    if k not in shared:shared[k]=len(common);common.extend(blob)
    parts.append([pos,0,shared[k],len(blob)])
   else:
    parts.append([pos,1,len(personal),len(blob)]);personal.extend(blob)
   pos+=len(blob)
  p0,p1=chunk(bytes(common)),chunk(bytes(personal))
  body=bytearray(pos)
  for o,p,b,n in parts:body[o:o+n]=(common,personal)[p][b:b+n]
  rebuilt=struct.pack('<4sIII4s',b'glTF',2,28+len(head.encode())+len(body),len(head.encode()),b'JSON')+head.encode()+struct.pack('<I4s',len(body),b'BIN\0')+body
  assert digest(rebuilt)==digest(raw),i
  once=(g.get('extras',{}).get('playback')=='once' or old[i]['clip'] in oldfinite.get(old[i]['file'],{}))
  file='v4-'+i+'.json';assert re.fullmatch('[a-zA-Z0-9_-]{1,120}\.json',file)
  desc={'json':head,'bytes':pos,'pack':[p0,p1],'parts':parts,'v4':True,'id':i,'once':once,'sha256':digest(raw)}
  (out/'models'/file).write_text(json.dumps(desc,separators=(',',':'),ensure_ascii=False))
  index[i]={'file':file,'clip':clip,'once':once};receipt[i]={'sha256':digest(raw),'bytes':len(raw),'source':'approved-viewer-export' if legacy else 'approved-GLB','once':once}
  if num%100==0:print(num+1,'packed',flush=True)
 assert rawCount==1144 and converted==16
 (out/'index.json').write_text(json.dumps(index,ensure_ascii=False,separators=(',',':'))+'\n')
 (out/'receipt.json').write_text(json.dumps({'sourceHTMLSHA256':digest(s),'count':1160,'glbExact':rawCount,'viewerExports':converted,'ids':receipt},ensure_ascii=False,separators=(',',':'))+'\n')
 print('PACK VERIFIED',rawCount,converted,len(index),flush=True)
if __name__=='__main__':main()
