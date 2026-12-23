"""Verify exact V4 model routes, chunk integrity and historical separation inside the APK."""
import argparse,hashlib,json,struct,zipfile,collections
from pathlib import Path
p=argparse.ArgumentParser();p.add_argument('apk');p.add_argument('--minimum',type=int,default=1160);p.add_argument('--retired-minimum',type=int,default=168);args=p.parse_args()
def sha(b):return hashlib.sha256(b).hexdigest()
with zipfile.ZipFile(args.apk) as z:
 base='assets/monarca3d/';names=set(z.namelist());index=json.loads(z.read(base+'index.json'));receipt=json.loads(z.read(base+'v4-receipt.json'))
 catalog=json.loads(z.read('assets/catalog.json'));active={x['id'] for x in catalog}
 history=json.loads(z.read('assets/legacy-history-index.json'))
 retired_catalog={i for i,v in history.items() if v.get('retiredCardio') or v.get('retiredV4')}
 assert len(active)==len(index)==len(receipt['ids'])==1160 and args.minimum<=1160
 assert set(index)==active==set(receipt['ids']) and not active&retired_catalog and len(retired_catalog)==62
 assert receipt['sourceHTMLSHA256']=='dd8a4d981e7ca467d37d0f9b8207586c014d4845fd5f137a11a4f81ea0616343'
 assert receipt['glbExact']==1144 and receipt['viewerExports']==16
 assert base+'viewer.html' in names and base+'viewer.js' in names
 assert not any(n.startswith((base+'avatar/',base+'curl-revision/')) for n in names),'Unexpected old 3D archive'
 descs={};uses=collections.Counter()
 for i,row in index.items():
  assert row['file']=='v4-'+i+'.json'
  d=json.loads(z.read(base+'models/'+row['file']));descs[i]=d
  assert d['id']==i and d['v4'] and d['sha256']==receipt['ids'][i]['sha256'] and d['once']==row['once']
  assert len(d['pack'])==2
  uses.update(d['pack'])
 cache={};models=set();chunks=set()
 def read(k):
  if k in cache:return cache[k]
  b=z.read(base+'chunks/'+k+'.bin');assert sha(b)==k
  if uses[k]>1:cache[k]=b
  chunks.add(k);return b
 for i,d in descs.items():
  row=index[i];j=json.loads(d['json']);assert len(j['animations'])==1 and j['animations'][0]['name']==row['clip']
  assert j['skins'] and not any('uri' in x for x in j.get('images',[])+j['buffers'])
  b=bytearray(d['bytes']);pks=[read(k) for k in d['pack']]
  for pos,group,off,length in d['parts']:
   assert group in (0,1) and 0<=pos<=pos+length<=len(b) and 0<=off<=off+length<=len(pks[group])
   b[pos:pos+length]=pks[group][off:off+length]
  h=d['json'].encode();raw=struct.pack('<4sIII4s',b'glTF',2,28+len(h)+len(b),len(h),b'JSON')+h+struct.pack('<I4s',len(b),b'BIN\0')+b
  assert len(raw)==receipt['ids'][i]['bytes'] and sha(raw)==d['sha256'],i
  models.add(row['file'])
 assert {n.removeprefix(base+'models/') for n in names if n.startswith(base+'models/') and n.endswith('.json')}==models
 assert {n.removeprefix(base+'chunks/').removesuffix('.bin') for n in names if n.startswith(base+'chunks/') and n.endswith('.bin')}==set(uses)
 retired=json.loads(z.read(base+'retired.json'))
 assert set(retired)<=active and len(retired)>=args.retired_minimum
 for i,posters in retired.items():
  assert f'assets/demos30/{i}.json' not in names
  assert posters==[f'{i}-0.webp',f'{i}-1.webp']
  for poster in posters:
   b=z.read(base+'posters/'+poster);assert b[:4]==b'RIFF' and b[8:12]==b'WEBP' and len(b)>512
 aliases=json.loads(z.read('assets/exercise-aliases.json'))
 assert not(set(retired)&(set(aliases)|set(aliases.values())))
 for row in catalog+list(history.values()):
  if row['id'] in retired:continue
  assert not (set(row.get('sequenceParts') or [])&set(retired))
  assert row.get('motionReference') not in retired and row.get('baseId') not in retired
 compressed=sum(x.compress_size for x in z.infolist() if x.filename.startswith(base))
 print(json.dumps({'active':len(active),'demos3d':len(index),'V4Exact':1144,'V4Converted':16,'historicalWithoutOldGLB':len(retired_catalog),'models':len(models),'chunks':len(chunks),'retiredLegacyDemos':len(retired),'assetCompressedBytes':compressed}))
