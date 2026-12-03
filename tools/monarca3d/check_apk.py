"""Audit the active IDs and all demo asset relationships inside the actual APK."""
import argparse, hashlib, json, zipfile
p=argparse.ArgumentParser()
p.add_argument('apk');p.add_argument('--minimum',type=int,default=309)
args=p.parse_args()
with zipfile.ZipFile(args.apk) as z:
    base='assets/monarca3d/'
    names=set(z.namelist())
    index=json.loads(z.read(base+'index.json'))
    active={x['id'] for x in json.loads(z.read('assets/catalog.json'))}
    assert args.minimum <= len(index) <= len(active) and set(index) <= active
    assert base+'viewer.html' in names and base+'viewer.js' in names
    models={}
    chunks={}
    for row in index.values():
        f=row['file']
        if f not in models:
            obj=json.loads(z.read(base+'models/'+f))
            model=json.loads(obj['json'])
            clips=[a['name'] for a in model['animations']]
            for name in obj['pack']:
                if name not in chunks:
                    raw=z.read(base+'chunks/'+name+'.bin')
                    assert hashlib.sha256(raw).hexdigest()==name
                    chunks[name]=len(raw)
            for pos,pack,offset,length in obj['parts']:
                assert pack in (0,1) and 0<=pos<=pos+length<=obj['bytes']
                assert 0<=offset<=offset+length<=chunks[obj['pack'][pack]]
            models[f]=clips
        assert models[f].count(row['clip'])==1
    if set(index) != active:
        assert any(x.startswith('assets/demos30/') for x in names), 'No legacy fallback for uncovered entries'
    compressed=sum(x.compress_size for x in z.infolist() if x.filename.startswith(base))
print(json.dumps({'active':len(active),'demos3d':len(index),'models':len(models),'assetCompressedBytes':compressed}))
