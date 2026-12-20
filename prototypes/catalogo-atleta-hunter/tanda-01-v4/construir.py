from pathlib import Path
import argparse, base64, gzip, hashlib
p=argparse.ArgumentParser()
p.add_argument('modelo_v4',type=Path)
p.add_argument('html',type=Path)
a=p.parse_args()
b=a.modelo_v4.read_bytes()
assert hashlib.sha256(b).hexdigest()=='8ac119135f8ec8d4e2a19009f998784d536209326a50265a679e8dafda6d410f', 'Se necesita el GLB exacto Sentadilla_V4'
pack=''.join(f.read_text().strip() for f in sorted(Path(__file__).parent.glob('visor.pack.*')))
h=gzip.decompress(base64.b64decode(pack)).decode()
assert h.count('@@V4_GLB_GZ@@')==1
a.html.write_text(h.replace('@@V4_GLB_GZ@@',base64.b64encode(gzip.compress(b,9,mtime=0)).decode()))
