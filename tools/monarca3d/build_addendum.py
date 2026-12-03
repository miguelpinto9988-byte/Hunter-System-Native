"""Append new exact-ID clips without republishing the installed base archive."""
import argparse,json,struct
from pathlib import Path
from build_assets import digest,split_glb,write_json

def main():
    cli=argparse.ArgumentParser()
    cli.add_argument('--manifest',type=Path,required=True)
    cli.add_argument('--asset-source',type=Path,required=True)
    cli.add_argument('--current',type=Path,required=True,help='Extracted APK media, including canonical index.json')
    cli.add_argument('--out',type=Path,required=True,help='Clean output for addendum relative to assets root')
    cli.add_argument('--index',type=Path,required=True,help='Merged canonical index destination')
    cli.add_argument('--catalog',type=Path,required=True)
    a=cli.parse_args()
    active={x['id'] for x in json.loads(a.catalog.read_text())}
    manifest=json.loads(a.manifest.read_text())['animation_batch']
    previous=json.loads((a.current/'index.json').read_text())
    assert set(previous) <= active and set(manifest) <= active and set(previous) <= set(manifest)
    pending={key:val for key,val in manifest.items() if key not in previous}
    assert pending,'No new IDs'
    previews={v['file'] for v in pending.values()}; expected={v['sha256'] for v in pending.values()}
    found={}
    for f in a.asset_source.rglob('*.glb'):
        if f.name in previews:
            d=f.read_bytes(); h=digest(d)
            if h in expected:found[h]=f
    assert set(found)==expected, 'Missing or mismatched reviewed source GLB'
    common_lookup={};common_packs={};descriptors={}
    for path in (a.current/'models').glob('*.json'):
        desc=json.loads(path.read_text());descriptors[path.name]=desc
        pack=desc['pack'][0]
        if pack not in common_packs:
            common=(a.current/'chunks'/f'{pack}.bin').read_bytes()
            assert digest(common)==pack
            common_packs[pack]=common
        common=common_packs[pack]
        for pos,group,off,sz in desc['parts']:
            if group==0 and (off,sz) not in common_lookup.setdefault(pack,{}):
                common_lookup[pack][(off,sz)]=digest(common[off:off+sz])
    base=max(common_packs,key=lambda key:len(common_packs[key]));common=common_packs[base]
    locations={val:off for (off,sz),val in common_lookup[base].items()}
    output=a.out/'monarca3d'
    for d in ('models','chunks'):(output/d).mkdir(parents=True,exist_ok=True)
    new={}
    for h,path in sorted(found.items()):
        exact=path.read_bytes(); head,body,spans,json_doc=split_glb(exact)
        label=path.stem.lower().replace('monarca-','',1)
        slug=''.join(c if c.isascii() and (c.isalnum() or c in '-_') else '-' for c in label)[:48]+'-'+h[:12]+'.json'
        personal=bytearray(); detail=[]; refs={}
        for offset,data in spans:
            if not any(data):continue
            key=digest(data)
            if key in locations:group=0;i=locations[key]
            else:
                group=1
                if key not in refs:refs[key]=len(personal);personal+=data
                i=refs[key]
            detail.append((offset,group,i,len(data)))
        recon=bytearray(len(body))
        for offset,g,i,n in detail:
            recon[offset:offset+n]=(common if g==0 else personal)[i:i+n]
        assert exact==struct.pack('<4sII',b'glTF',2,28+len(head)+len(recon))+struct.pack('<I4s',len(head),b'JSON')+head+struct.pack('<I4s',len(recon),b'BIN\0')+recon
        blob=digest(personal)
        if not (a.current/'chunks'/f'{blob}.bin').exists():(output/'chunks'/f'{blob}.bin').write_bytes(personal)
        info={'json':head.decode('utf-8'),'bytes':len(body),'pack':[base,blob],'parts':detail}
        if slug in descriptors:assert info==descriptors[slug]
        else:write_json(output/'models'/slug,info)
        cs=[x['name'] for x in json_doc['animations']]
        for key,r in pending.items():
            if r['sha256']==h:
                assert cs.count(r['animation'])==1
                new[key]={'file':slug,'clip':r['animation']}
    assert set(new)==set(pending)
    write_json(a.index,previous|new)
    print(json.dumps({'original':len(previous),'added':len(new),'total':len(previous)+len(new),'ids':list(new)}))
if __name__=='__main__':main()
