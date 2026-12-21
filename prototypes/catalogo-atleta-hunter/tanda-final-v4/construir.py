"""Monta la tanda con los clips validados o regenera las curvas desde el catálogo."""
import argparse
import gzip
import json
from pathlib import Path
from origen import digest, HERE, IDS, Source, read_payload
from atleta import Athlete, token, dec
from movimientos import convert
from comprobar import PACKS, validate, load_packs
from visor import build

def compact(value):
    return json.dumps(value,ensure_ascii=False,separators=(',',':'),allow_nan=False).encode()

def regenerate(template):
    actor = Athlete(template)
    payload = read_payload()
    packs = {}
    reports = []
    for name in IDS:
        src = Source(name,payload)
        clip,frames = convert(actor,src)
        data = gzip.compress(compact(clip),9,mtime=0)
        report = validate(json.loads(gzip.decompress(data)),src,frames)
        report['sha256_clip'] = digest(data)
        reports.append(report)
        packs[name] = data
    PACKS.mkdir(exist_ok=True)
    for name,data in packs.items():
        (PACKS/(name+'.json.gz')).write_bytes(data)
    (HERE/'control.json').write_text(json.dumps(reports,ensure_ascii=False,indent=2)+'\n',encoding='utf8')

if __name__=='__main__':
    parser = argparse.ArgumentParser(description=__doc__)
    parser.add_argument('tanda_7',type=Path)
    parser.add_argument('salida',type=Path)
    parser.add_argument('--regenerar',type=Path,metavar='TANDA_1_APROBADA')
    args = parser.parse_args()
    player = args.tanda_7.read_text(encoding='utf8')
    assert args.salida.resolve()!=args.tanda_7.resolve()
    if args.regenerar:
        assert args.salida.resolve()!=args.regenerar.resolve()
        regenerate(args.regenerar.read_text(encoding='utf8'))
    clips = load_packs()
    raw = compact(clips)
    output = build(player,raw)
    assert dec(token(output,'motions'))==raw
    assert token(output,'binary')==token(player,'binary')
    assert len(output.encode())<5*1024*1024
    args.salida.write_text(output,encoding='utf8')
    print(args.salida,len(output.encode()),digest(output.encode()))
