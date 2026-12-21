"""Recupera y verifica las cuatro curvas de los paquetes de Monarca."""
from pathlib import Path
import csv, hashlib, io, json, struct, tarfile
import numpy as np
from scipy.spatial.transform import Rotation as Rot, Slerp

HERE = Path(__file__).resolve().parent
IDS = ('new46-figureeight', 'new46-sledrope', 'new46-hangclean', 'new46-halo')
with (HERE.parent/'inventario.tsv').open(encoding='utf8') as inventory:
    FILES = {r['id']:r for r in csv.DictReader(inventory, delimiter='\t') if r['id'] in IDS}
assert set(FILES) == set(IDS) and all(r['visible']=='sí' for r in FILES.values())

def digest(b):
    return hashlib.sha256(b).hexdigest()

def read_payload():
    root = HERE.parents[2]/'tools/monarca3d/payload'
    need = {'monarca3d/models/'+d['descriptor_3d'] for d in FILES.values()}
    blocks = {}
    for k in ('074','079','080',''):
        p = root/'addenda'/k if k else root
        data = b''.join(f.read_bytes() for f in sorted(p.glob('demo-*.part')))
        assert digest(data) == (p/'archive.sha256').read_text().strip(), p
        with tarfile.open(fileobj=io.BytesIO(data),mode='r:gz') as archive:
            # Consultar primero las fichas. Los bloques pueden precederlas en el tar.
            names = set(archive.getnames())
            for key in sorted(need & names):
                if key.endswith('.json'):
                    data = archive.extractfile(key).read()
                    blocks[key] = data
                    need.update('monarca3d/chunks/'+i+'.bin' for i in json.loads(data)['pack'])
            for key in (need & names)-blocks.keys():
                blocks[key] = archive.extractfile(key).read()
    assert need == set(blocks)
    return blocks

def attr(g,b,i):
    a = g['accessors'][i]
    v = g['bufferViews'][a['bufferView']]
    n = dict(SCALAR=1, VEC2=2, VEC3=3, VEC4=4, MAT4=16)[a['type']]
    dtype = np.dtype({5121:'u1',5123:'<u2',5125:'<u4',5126:'<f4'}[a['componentType']])
    size = dtype.itemsize
    x = np.ndarray((a['count'], n), dtype, buffer=b, offset=v.get('byteOffset',0)+a.get('byteOffset',0),
                   strides=(v.get('byteStride',n*size),size))
    return x.astype(float)/np.iinfo(dtype).max if a.get('normalized') else x

class Source:
    def __init__(self, id_, blocks):
        self.id = id_
        row = FILES[id_]
        self.name = row['nombre']
        self.descriptor = row['descriptor_3d']
        d = json.loads(blocks['monarca3d/models/'+self.descriptor])
        chunks = [blocks['monarca3d/chunks/'+h+'.bin'] for h in d['pack']]
        assert all(digest(c)==h for c,h in zip(chunks,d['pack']))
        data = bytearray(d['bytes'])
        for pos,idx,off,n in d['parts']:
            data[pos:pos+n] = chunks[idx][off:off+n]
        head = d['json'].encode()
        raw = struct.pack('<4sIII4s',b'glTF',2,28+len(head)+len(data),len(head),b'JSON')+head+struct.pack('<I4s',len(data),b'BIN\0')+data
        self.sha = digest(raw)
        assert self.descriptor.endswith('-'+self.sha[:12]+'.json')
        g = self.g = json.loads(head)
        self.body = data
        an, = [a for a in g['animations'] if a['name']==row['clip']]
        self.nodes = nodes = g['nodes']
        self.idx = {n['name']:i for i,n in enumerate(nodes)}
        self.parent = {k:i for i,n in enumerate(nodes) for k in n.get('children',[])}
        raw_tracks = {}
        for ch in an['channels']:
            s = an['samplers'][ch['sampler']]
            assert s.get("interpolation","LINEAR") in ("LINEAR","STEP")
            raw_tracks[ch['target']['node'],ch['target']['path']] = (self.acc(s['input']).ravel(),self.acc(s['output']),s.get('interpolation','LINEAR'))
        times = np.unique(np.concatenate([x[0] for x in raw_tracks.values()])).astype(float)
        self.ts = np.r_[0.,times] if times[0]>0 else times
        self.n = len(self.ts)
        self.local = {}
        for i,node in enumerate(nodes):
            v = {}
            for key,default in [('translation',[0.,0.,0.]),('rotation',[0.,0.,0.,1.]),('scale',[1.,1.,1.])]:
                if (i,key) not in raw_tracks:
                    out = np.tile(node.get(key,default),(self.n,1))
                else:
                    t,y,interp = raw_tracks[i,key]
                    if interp=='STEP':
                        out = y[np.maximum(0,np.searchsorted(t,self.ts,side='right')-1)]
                    elif key=='rotation':
                        out = Slerp(t.astype(float),Rot.from_quat(y))(self.ts.clip(t[0],t[-1])).as_quat()
                    else:
                        out = np.array([np.interp(self.ts,t,col) for col in y.T]).T
                v[key] = out
            self.local[i] = v
        self.world = {}
        for i in range(len(nodes)):
            self.mat(i)
        self.p = {n['name']:self.world[i][:,:3,3] for i,n in enumerate(nodes)}
        self.roots = [i for i in g['scenes'][0]['nodes'] if nodes[i]['name']!='MonarcaRig']
    def acc(self,i):
        return attr(self.g,self.body,i)
    def mat(self,i):
        if i not in self.world:
            tr = self.local[i]
            mat = np.tile(np.eye(4),(self.n,1,1))
            mat[:,:3,3] = tr['translation']
            mat[:,:3,:3] = Rot.from_quat(tr['rotation']).as_matrix()*tr['scale'][:,None,:]
            self.world[i] = self.mat(self.parent[i])@mat if i in self.parent else mat
        return self.world[i]
