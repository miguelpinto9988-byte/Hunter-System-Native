"""Bake stable region indices in triangle order into an embedded GLB buffer."""
import itertools
from math import radians, sin, cos, exp
import json
import struct


def region(group,x,y,z):
    side = 'left' if x>=0 else 'right'
    x = abs(x)
    def pair(p):
        return p+'_'+side
    def surface(p, mid=0):
        return pair(p)+('_anterior' if z>=mid else '_posterior')
    if group=='body':
        if y>=1576:
            if y<1630 and z>25:
                return pair('jaw')
            return 'head_anterior' if z>=-8 else 'head_posterior'
        if y>1500 and x<79:
            return 'neck_anterior' if z>=-9 else 'neck_posterior'
        if x>144 and y>1400:
            return surface('shoulder',-7)
        if z>=(0 if y>1100 else -6):
            if y>1190 and y<1355 and x>103:
                return pair('ribs')
            if y>1285:
                return 'chest_anterior'
            if y>1050:
                return 'abdomen_anterior'
            return pair('hip') if x>135 else 'pelvis_anterior'
        if y>1290:
            return 'upper_back'
        if y>1160:
            return 'middle_back'
        if y>1050:
            return 'lumbar_back'
        if x>135 and y>960:
            return pair('hip')
        if x<39:
            return 'sacrum' if y>960 else 'coccyx'
        return pair('glute')
    if group=='arm' and y>885:
        if y>1335:
            return surface('shoulder',-5)
        if y>1180:
            return surface('upper_arm')
        if y>1115:
            return surface('elbow',-4)
        if y>935:
            return surface('forearm',(1140-y)*.16)
        return pair('wrist')
    if group in ['arm','thumb'] or group.startswith('finger'):
        angle=radians(137)
        base=435-max(0,y-825)*.25+12*exp(-((y-756)/54)**2)
        z=43+(z-43)*cos(angle)-(x-base)*sin(angle)
        mid=40+.09*(860-y) if group!='thumb' else 46+.27*(856-y)
        if group.startswith('finger'):
            length=(77,85,79,61)[int(group[-1])]
            mid=44+21*((814-y)/length)**2
        return pair('hand' if group=='arm' else group)+('_palm' if z>mid else '_dorsal')
    if group=='leg':
        if y>560:
            return surface('thigh',6)
        if y>468:
            return surface('knee',10)
        if y>134:
            return pair('lower_leg')+'_anterior' if z>-16 else pair('calf')
        if y>75 and z<46:
            return pair('ankle')
        if z<0:
            return pair('heel')
    return pair('foot' if group=='leg' else group)+('_dorsal' if y>max(18,40-.14*z) else '_plantar')


def pack(out,table):
    registry=out/'regiones-anatomicas-es.json'
    data=json.loads(registry.read_text())
    data['axes']={'left':'+X','right':'-X','anterior':'+Z','posterior':'-Z','up':'+Y'}
    rows=data['regions']
    for row in rows:
        if row['id'].startswith(('fingers_','toes_')):
            row['aggregate']=True
    ids=[r['id'] for r in rows]
    for digit,name in zip(['thumb']+['finger'+str(i) for i in range(4)]+['toe'+str(i) for i in range(5)],
                          ['Pulgar','Índice','Medio','Anular','Meñique','Quinto dedo','Cuarto dedo',
                           'Tercer dedo','Segundo dedo','Dedo gordo']):
        foot=digit.startswith('toe')
        for side,label in [('left','del pie izquierdo' if foot else 'de la mano izquierda'),
                           ('right','del pie derecho' if foot else 'de la mano derecha')]:
            for surf in ['dorsal','plantar' if foot else 'palm']:
                key=digit+'_'+side+'_'+surf
                if key in ids:
                    continue
                ids.append(key)
                text={'dorsal':'dorso','plantar':'planta','palm':'cara palmar'}[surf]
                rows.append(dict(id=key,name=f'{name} {label} · {text}',part=digit,side=side,
                                 surface=surf,parent=('toes' if foot else 'fingers')+'_'+side+'_'+surf))
    registry.write_text(json.dumps(data,ensure_ascii=False,indent=2)+'\n')
    model=out/data['model']
    raw=model.read_bytes()
    end=20+struct.unpack_from('<I',raw,12)[0]
    doc=json.loads(raw[20:end])
    binary=raw[end+8:]
    prim=doc['meshes'][0]['primitives'][0]
    def array(index,fmt):
        acc=doc['accessors'][index]
        view=doc['bufferViews'][acc['bufferView']]
        start=view.get('byteOffset',0)+acc.get('byteOffset',0)
        return list(struct.iter_unpack(fmt,binary[start:start+view['byteLength']]))
    pos=array(prim['attributes']['POSITION'],'<3f')
    tris=array(prim['indices'],'<3H')
    index=bytearray()
    for tri in tris:
        center=[sum(axis)/3 for axis in zip(*(pos[i] for i in tri))]
        key=[round(v*100000) for v in center]
        group=table.get(','.join(map(str,key)))
        if not group:
            group=next(table[k] for d in itertools.product([-1,0,1],repeat=3)
                       if (k:=','.join(str(a+b) for a,b in zip(key,d))) in table)
        index.append(ids.index(region(group,*(1000*v for v in center))))
    missing=[r['id'] for i,r in enumerate(rows) if i not in index and not r.get('aggregate')]
    assert not missing, missing
    prim['extras']={'regionIds':ids,'triangleRegionsView':len(doc['bufferViews'])}
    doc['bufferViews'].append(dict(buffer=0,byteOffset=len(binary),byteLength=len(index)))
    binary+=bytes(index)
    binary+=b'\0'*(-len(binary)%4)
    doc['buffers'][0]['byteLength']=len(binary)
    header=json.dumps(doc,separators=(',',':')).encode()
    header+=b' '*(-len(header)%4)
    model.write_bytes(struct.pack('<4sIII4s',b'glTF',2,28+len(header)+len(binary),len(header),b'JSON')
                      +header+struct.pack('<I4s',len(binary),b'BIN\0')+binary)
