"""Comprueba la cobertura del inventario y reproduce las curvas publicadas sin el modelo."""
import csv
import gzip
import json
import numpy as np
from scipy.spatial.transform import Rotation as R
from origen import HERE, FILES, IDS, digest

PACKS = HERE/'clips'
INDEX = HERE.parents[2]/'app/src/main/assets/monarca3d/index.json'
LEDGER = HERE.parent/'avance-verificado.json'

def check_inventory():
    with (HERE.parent/'inventario.tsv').open(encoding='utf8') as f:
        rows = list(csv.DictReader(f,delimiter='\t'))
    visible = [r['id'] for r in rows if r['visible']=='sí']
    state = json.loads(LEDGER.read_text(encoding='utf8'))
    known = state['ids_verificados']
    assert len(visible)==len(set(visible))==state['total_visible']
    assert len(known)==len(set(known))==state['verificados']
    assert set(known)==set(visible) and state['pendientes']==0
    return len(visible)

def decode(m,n):
    # Reproducir la misma jerarquía que el visor de la tanda.
    q = np.tile([v[0] for v in m['base']],(n,1,1))
    t = np.tile([v[1] for v in m['base']],(n,1,1))
    keys = set()
    for j,path,x,v in m['tracks']:
        assert 0<=j<50 and path in ('rotation','translation')
        assert (j,path) not in keys and len(x)==n
        keys.add((j,path))
        assert np.all(np.diff(x)>0) and x[0]==0 and x[-1]==m['dur']
        a = q if path=='rotation' else t
        a[:,j] = np.reshape(v,(n,a.shape[-1]))
    assert np.isfinite(t).all() and np.max(abs(np.linalg.norm(q,axis=2)-1.))<1e-5
    assert np.min((q[1:]*q[:-1]).sum(axis=2))>=-1e-6
    q2 = np.empty((2*n-1,50,4))
    p = np.empty((2*n-1,50,3))
    q2[::2],q2[1::2] = q,q[1:]+q[:-1]
    p[::2],p[1::2] = t,.5*(t[1:]+t[:-1])
    r = R.from_quat(q2.reshape(-1,4)).as_matrix().reshape(-1,50,3,3)
    par = [-1,0,0,0,3,4,5,6]
    for k in (0,21):
        par += [x+k if x>=8 else x for x in (0,8,8,8,9,0,4,14,14,15,17,18,19,20,19,22,19,24,19,26,19)]
    for j,k in enumerate(par[1:],1):
        p[:,j] = p[:,k]+(r[:,k]@p[:,j,:,None]).squeeze(-1)
        r[:,j] = r[:,k]@r[:,j]
    assert np.isfinite(p).all() and np.isfinite(r).all()
    # El pie permanece anclado también entre claves, con tolerancia de 2 mm.
    drift = np.linalg.norm(p[:,[12,33]]-p[0,[12,33]],axis=2).max()*1000
    assert drift<2, (m['id'],drift)
    if not m['once']:
        assert np.allclose(p[0],p[-1],atol=1e-5)
        assert np.allclose(r[0],r[-1],atol=1e-5)
    return r,p,drift

def validate(m,source=None,frames=None):
    which = m['id']
    row = FILES[which]
    ref = json.loads(INDEX.read_text(encoding='utf8'))[which]
    assert row['nombre']==m['name'] and row['clip']==ref['clip']
    assert ref['file']==row['descriptor_3d'] and ref['file'].endswith('-'+m['source'][:12]+'.json')
    assert m['once']==(which=='new46-sledrope')
    assert len(m['base'])==50
    n = len(m['tracks'][0][2])
    r,p,drift = decode(m,n)
    gear = m['gear']
    assert len(gear['meshes'])==dict(zip(IDS,[7,12,9,3]))[which]
    for mesh in gear['meshes']:
        assert len(mesh)>0 and len(mesh)%27==0 and np.isfinite(mesh).all()
    for j,node in enumerate(gear['nodes']):
        assert -1<=node['parent']<j and -1<=node['mesh']<len(gear['meshes'])
        for key,x,y in node['tracks']:
            assert len(x)==len(y)==n and x==m['tracks'][0][2] and np.isfinite(y).all()
            if not m['once']:
                assert np.allclose(y[0],y[-1],atol=1e-6)
    tr = next(y for key,x,y in gear['nodes'][0]['tracks'] if key=='translation')
    tr = np.array(tr)
    if which==IDS[0]:
        assert tr[:,0].min()<-.45 and tr[:,0].max()>.45
        assert sum(np.diff((tr[:,2]<-.12).astype(int))==1)==2
    elif which==IDS[1]:
        assert abs(tr[0,2]-tr[-1,2]-.384)<1e-5 and np.diff(tr[:,2]).max()<1e-5
    elif which==IDS[2]:
        assert np.ptp(tr[:,1])>.65 and np.max(abs(tr[:,0]))<1e-5
    else:
        assert np.ptp(np.unwrap(np.arctan2(tr[:,0],tr[:,2])))>6.27
    result = dict(id=which, nombre=m['name'], descriptor=ref['file'], sha256_origen=m['source'],
                  duracion_s=round(m['dur'],6), instantes=n, pistas=len(m['tracks']),
                  mallas_equipo=len(gear['meshes']), bucle=not m['once'], deriva_max_pie_mm=round(float(drift),4))
    if frames is not None:
        assert source.sha==m['source'] and len(frames)==source.n==n
        assert np.allclose(source.ts,m['tracks'][0][2],atol=1e-6)
        assert np.max(abs(p[::2]-[f.p for f in frames]))<1e-5
        assert all(any(f.aim[side][2] for side in (-1,1)) for f in frames)
        span = []
        for sign,hand in [(1,19),(-1,40)]:
            tips = p[:,hand]+r[:,hand]@np.array([-.0292*sign,-.0885,.003])
            held = np.array([bool(f.aim[sign][2]) for f in frames])
            goals = np.array([f.aim[sign][0] for f in frames])
            assert np.linalg.norm((tips[::2]-goals)[held],axis=1).max()<1e-5
            delta = tips[1::2]-(goals[1:]+goals[:-1])*.5
            span.extend(np.linalg.norm(delta[held[1:]&held[:-1]],axis=1)*1000)
        assert max(span)<5
        result['desvio_max_agarre_punto_medio_mm'] = round(float(max(span)),4)
    return result

def load_packs():
    reports = json.loads((HERE/'control.json').read_text(encoding='utf8'))
    clips = []
    for name,report in zip(IDS,reports,strict=True):
        b = (PACKS/(name+'.json.gz')).read_bytes()
        assert digest(b)==report['sha256_clip']
        m = json.loads(gzip.decompress(b))
        assert m['id']==name
        for k,v in validate(m).items():
            assert v==report[k], (name,k,v)
        clips.append(m)
    return clips

if __name__=='__main__':
    print('Fichas visibles cubiertas:',check_inventory())
    for clip in load_packs():
        print(clip['id'],clip['name'],round(clip['dur'],4),'s')
