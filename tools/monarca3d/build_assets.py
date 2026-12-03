"""Build compact offline demo assets from the reviewed Monarca animation manifest."""
import argparse
from collections import Counter
from hashlib import sha256
import json
from pathlib import Path
import struct
import zlib

def digest(d):
    return sha256(d).hexdigest()

def split_glb(d):
    assert d[:4] == b'glTF' and struct.unpack_from('<II', d, 4) == (2, len(d))
    n = struct.unpack_from('<I', d, 12)[0]; boundary = 20 + n
    assert d[16:20] == b'JSON' and d[boundary + 4:boundary + 8] == b'BIN\0'
    head = d[20:boundary]; j = json.loads(head); body = d[boundary + 8:]
    assert len(body) == struct.unpack_from('<I', d, boundary)[0]
    assert len(j['buffers']) == 1 and 'uri' not in j['buffers'][0]
    assert not any('uri' in x for x in j.get('images', [])), 'External images are not offline'
    views = sorted({(v.get('byteOffset', 0), v.get('byteOffset', 0) + v['byteLength'])
                    for v in j['bufferViews']})
    spans = []; last = 0
    for a,b in views:
        assert 0 <= a <= b <= len(body)
        if a > last:
            spans.append((last, body[last:a]))
        if b > last:
            a = max(a, last); spans.append((a,body[a:b])); last = b
    if last < len(body):
        spans.append((last, body[last:]))
    return head, body, spans, j

def write_json(path, value):
    path.write_text(json.dumps(value, ensure_ascii=False, separators=(',', ':'))+'\n',encoding='utf-8')

def main():
    ap = argparse.ArgumentParser()
    ap.add_argument('--manifest', type=Path, required=True)
    ap.add_argument('--asset-source',type=Path,required=True)
    ap.add_argument('--catalog',type=Path,required=True)
    ap.add_argument('--out',type=Path,required=True)
    args=ap.parse_args()
    catalog={x['id'] for x in json.loads(args.catalog.read_text())}
    rows=json.loads(args.manifest.read_text())['animation_batch']
    assert rows and set(rows) <= catalog, f"Not in catalog: {set(rows)-catalog}"
    models={}
    for eid, row in rows.items():
        models.setdefault(row['sha256'], []).append((eid,row))
    wanted={row['file'] for es in models.values() for _,row in es}
    paths={}
    for path in args.asset_source.rglob('*.glb'):
        if path.name in wanted:
            d=path.read_bytes(); h=digest(d)
            if h in models: paths[h]=path
    assert set(paths)==set(models),[models[x][0][1]['file'] for x in set(models)-set(paths)]
    out=args.out; (out/'models').mkdir(parents=True,exist_ok=True);(out/'chunks').mkdir(exist_ok=True)
    count=Counter(); parts={}; all_models={}; raw=0
    for h, path in sorted(paths.items()):
        d=path.read_bytes(); assert digest(d)==h;raw+=len(d)
        head,body,spans,j=split_glb(d)
        meta=[];used=set()
        for pos, chunk in spans:
            if not any(chunk):continue
            ch=digest(chunk);parts.setdefault(ch,chunk)
            if ch not in used:count[ch]+=1;used.add(ch)
            meta.append((pos,ch))
        clips=[x['name'] for x in j['animations']]
        for eid,r in models[h]:
            assert clips.count(r['animation'])==1, (eid,r['animation'])
        label=path.stem.lower().replace('monarca-','',1)
        slug=''.join(c if c.isascii() and (c.isalnum() or c in '-_') else '-' for c in label)[:48]+'-'+h[:12]
        all_models[h]=(slug,head.decode('utf-8'),len(body),meta)
    common=bytearray(); common_ref={}
    for h,n in sorted(count.items()):
        if n>1:
            common_ref[h]=len(common);common+=parts[h]
    common_hash=digest(common)
    (out/'chunks'/f'{common_hash}.bin').write_bytes(common)
    index={};used_chunks={common_hash}
    for h,(slug,head,rawlen,meta) in all_models.items():
        personal=bytearray(); personal_ref={}
        desc=[]
        for pos,ch in meta:
            seg=parts[ch]
            if ch in common_ref:
                desc.append((pos,0,common_ref[ch],len(seg)))
            else:
                if ch not in personal_ref:
                    personal_ref[ch]=len(personal);personal+=seg
                desc.append((pos,1,personal_ref[ch],len(seg)))
        ph=digest(personal);used_chunks.add(ph)
        (out/'chunks'/f'{ph}.bin').write_bytes(personal)
        data=bytearray(rawlen)
        for pos,group,off,size in desc:
            buf=personal if group else common
            data[pos:pos+size]=buf[off:off+size]
        j=head.encode('utf-8')
        reassembled=struct.pack('<4sII',b'glTF',2,28+len(j)+len(data))+struct.pack('<I4s',len(j),b'JSON')+j+struct.pack('<I4s',len(data),b'BIN\0')+data
        assert digest(reassembled)==h, slug
        write_json(out/'models'/f'{slug}.json',{'json':head,'bytes':rawlen,'pack':[common_hash,ph],'parts':desc})
        for eid,r in models[h]:index[eid]={'file':slug+'.json','clip':r['animation']}
    for file in (out/'models').glob('*.json'):
        if file.stem not in {x[0] for x in all_models.values()}:file.unlink()
    for file in (out/'chunks').glob('*.bin'):
        if file.stem not in used_chunks:file.unlink()
    write_json(out/'index.json',index)
    files=[x for x in out.rglob('*') if x.is_file() and x.suffix in ('.bin','.json')]
    print(json.dumps({'clips':len(rows),'models':len(models),'rawGlbBytes':raw,'packFiles':len(files),'packBytes':sum(x.stat().st_size for x in files),'compressedBytes':sum(len(zlib.compress(x.read_bytes(),6)) for x in files)}))
if __name__=='__main__':main()
