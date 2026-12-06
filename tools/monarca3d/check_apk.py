"""Audit the active IDs and all demo asset relationships inside the actual APK."""
import argparse, hashlib, json, zipfile
from pathlib import Path
p=argparse.ArgumentParser()
p.add_argument('apk');p.add_argument('--minimum',type=int,default=369)
p.add_argument('--retired-minimum',type=int,default=0)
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
    # The curl revision must replace its canonical descriptors in the APK,
    # not merely ship another unused copy. Exact IDs and all old clip names
    # stay routed through the existing index.
    revision=json.loads(Path(__file__).with_name('curl-revision.json').read_text())
    assert set(revision['revisedIds']) | set(revision['preservedIds']) <= active
    assert len(revision['revisedIds']) == 32 and len(revision['preservedIds']) == 14
    assert {index[id]['file'] for id in revision['revisedIds']} == set(revision['models'])
    for filename,h in revision['modelSha256'].items():
        assert hashlib.sha256(z.read(base+'models/'+filename)).hexdigest()==h, ('Curl overlay missing',filename)
    assert not any(n.startswith(base+'curl-revision/') for n in names), 'Duplicate curl overlay paths'
    retired=json.loads(z.read(base+'retired.json')) if base+'retired.json' in names else {}
    assert set(retired) <= set(index)
    assert len(retired)>=args.retired_minimum
    for eid,posters in retired.items():
        assert f'assets/demos30/{eid}.json' not in names
        assert posters==[f'{eid}-0.webp',f'{eid}-1.webp']
        for poster in posters:
            buf=z.read(base+'posters/'+poster)
            assert buf[:4]==b'RIFF' and buf[8:12]==b'WEBP' and len(buf)>512
    catalog=json.loads(z.read('assets/catalog.json'))
    history = json.loads(z.read('assets/legacy-history-index.json')) if 'assets/legacy-history-index.json' in names else {}
    aliases = json.loads(z.read('assets/exercise-aliases.json')) if 'assets/exercise-aliases.json' in names else {}
    assert not (set(retired) & (set(aliases) | set(aliases.values()))), 'Retired legacy alias endpoint'
    for row in catalog + list(history.values()):
        eid = row['id']
        if eid in retired: continue
        for component in (row.get('sequenceParts') or []):
            assert component not in retired, ('Retired legacy sequence component', eid, component)
        for key in ('motionReference', 'baseId'):
            assert row.get(key) not in retired, ('Retired legacy dependency', eid, key)
    if set(index) != active:
        assert any(x.startswith('assets/demos30/') for x in names), 'No legacy fallback for uncovered entries'
    compressed=sum(x.compress_size for x in z.infolist() if x.filename.startswith(base))
print(json.dumps({'active':len(active),'demos3d':len(index),'models':len(models),'retiredLegacyDemos':len(retired),'assetCompressedBytes':compressed}))
