#!/usr/bin/env python3
"""Validate the exact offline illustration IDs and container in the actual APK."""
import argparse,json,re,struct,zipfile
p=argparse.ArgumentParser()
p.add_argument('apk')
p.add_argument('--minimum',type=int,default=10)
a=p.parse_args()
with zipfile.ZipFile(a.apk) as z:
    home='assets/monarca3d/up-next/'
    active={e['id'] for e in json.loads(z.read('assets/catalog.json'))}
    assert len(active)==1214
    index=json.loads(z.read(home+'index.json'))
    assert isinstance(index,dict) and a.minimum <= len(index) <= len(active)
    assert set(index)<=active
    expected={home+'index.json'}
    for eid,f in index.items():
        assert re.fullmatch(r'[A-Za-z0-9_-]{1,100}',eid) and f==eid+'.webp'
        p=home+f
        b=z.read(p)
        assert 1200 < len(b) < 75_000, (eid,len(b))
        assert b[:4]==b'RIFF' and b[8:12]==b'WEBP' and struct.unpack_from('<I',b,4)[0]+8==len(b)
        expected.add(p)
    actual={f for f in z.namelist() if f.startswith(home) and not f.endswith('/')}
    assert actual==expected
print(f'{len(index)} valid images correctly mapped to the active catalog')
