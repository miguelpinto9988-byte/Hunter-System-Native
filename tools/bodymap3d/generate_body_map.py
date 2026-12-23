"""Original athletic hologram for Hunter. Blender 4.3, coordinates in mm, +Z forward."""
from math import cos, sin, pi, exp, radians, sqrt
from pathlib import Path
import bpy
import bmesh

out = Path(__file__).resolve().parents[2] / 'app/src/main/assets/bodymap3d'
stem = out / 'hunter-body-map-v1'
bpy.ops.wm.read_factory_settings(use_empty=True)
bpy.context.preferences.filepaths.save_version=0
verts,faces,tags=[],[],[]


def vertex(x,y,z):
    verts.append((x/1000,-z/1000,y/1000))
    return len(verts)-1


def quad(tag,*v):
    assert len(set(v))==4
    tags.append(tag)
    faces.append(v)


def sweep(tag,rim,coords,skip=()):
    row=[vertex(*p) for p in coords]
    if rim:
        assert len(rim)==len(row)
        for j in range(len(row)):
            if j not in skip:
                quad(tag,rim[j-1],rim[j],row[j],row[j-1])
    return row


def tip(tag,row,end):
    if len(row)==4:
        quad(tag,*row)
    else:
        center=vertex(*end)
        for i in range(0,len(row),2):
            quad(tag,center,row[i-2],row[i-1],row[i])


def gauss(x,m,w):
    return exp(-((x-m)/w)**2)


def skull_cap(row):
    # The top is a 5 x 5 tensor patch fitted to the skull, without a pole.
    rim=[(5,i) for i in range(5)]+[(5-i,5) for i in range(5)]
    rim+=[(0,5-i) for i in range(5)]+[(i,0) for i in range(5)]
    cells=dict(zip(rim,row[-2:]+row[:-2]))
    interior=[(i,j) for i in range(1,5) for j in range(1,5)]
    xy={k:complex(1000*verts[v][0]/65,(-1000*verts[v][1]-8)/78) for k,v in cells.items()}
    xy.update(dict.fromkeys(interior,0j))
    for _ in range(48):
        for i,j in interior:
            xy[i,j]=.25*(xy[i-1,j]+xy[i+1,j]+xy[i,j-1]+xy[i,j+1])
    for key in interior:
        c=xy[key]
        cells[key]=vertex(c.real*65,1802-31*abs(c)**2-3*abs(c)**4,8+c.imag*78)
    for i in range(5):
        for j in range(5):
            quad('body',cells[i,j],cells[i+1,j],cells[i+1,j+1],cells[i,j+1])


# Width, front and back depth are independent. Jaw loops climb behind the ear.
head=[
    (1768,65,86,-70,0),(1745,79,103,-90,0),(1714,86,113,-96,0),
    (1681,87,116,-96,2),(1649,83,117,-91,6),(1618,75,114,-79,13),
    (1593,63,109,-65,18),(1583,50,97,-57,11),
    (1574,54,72,-59,5),(1554,57,65,-63,0),(1521,65,69,-72,0)]
body=[
    (1498,106,77,-82),(1475,158,95,-95),(1440,179,115,-110),
    (1400,190,126,-119),(1361,191,129,-126),(1321,188,120,-124),
    (1278,173,108,-115),(1234,151,105,-105),(1188,131,103,-95),
    (1141,124,101,-86),(1095,126,102,-86),(1049,136,103,-96),
    (1004,151,103,-110),(961,162,102,-119),(916,170,97,-114),
    (880,168,88,-102)]
trunk={}
prev=None
for y,w,f,b,lift in head:
    points=[]
    for i in range(20):
        a=pi*i/10
        u,v=cos(a),sin(a)
        # A flattened face plane and a tapered jaw define the neutral mask.
        h=y+lift*(1-v)
        jaw=gauss(y,1596,28)
        x=w*u*(1-.22*jaw*max(v,0)**2)
        z=(b+f)/2+(f-b)/2*v*(1+.27*u*u*max(0,v)*gauss(y,1650,85))
        points.append((x,h,z))
    prev=sweep('body',prev,points)
    if y==1768:
        skull_cap(prev)

for y,w,f,b in body:
    pts=[]
    for i in range(20):
        a=pi*i/10
        # Fan the two strips along the anterior and posterior deltoid borders.
        if i in (1,9,11,19):
            a+=radians(9 if i in (1,11) else -9)*gauss(y,1390,100)
        u,v=cos(a),sin(a)
        x=w*u
        r=abs(x)
        h=y+11*gauss(y,1470,54)*gauss(r,100,53)
        h+=v*v*(12*gauss(y,1420,90)-24*gauss(y,952,75))
        z=(b+f)/2+(f-b)/2*v
        if v>=0:
            pec=gauss(r,90,75)*gauss(y,1364,63)
            h-=15*gauss(r,96,54)*gauss(y,1322,46)
            z+=v*(40*pec-14*gauss(r,0,28)*gauss(y,1360,119))
            z+=v*(8*gauss(r,50,28)*gauss(y,1184,123)-6*gauss(r,0,19)*gauss(y,1178,98))
            z+=v*8*gauss(r,113,41)*gauss(y,1039,58)
        else:
            z-=(-v)*(16*gauss(r,91,47)*gauss(y,1380,85)
                    +23*gauss(r,78,55)*gauss(y,928,79)
                    -19*gauss(r,0,23)*gauss(y,1205,337))
            h-=10*gauss(y,1290,96)*v*v
        pts.append((x,h,z))
    prev=sweep('body',prev,pts,(0,1,10,11) if 1321<=y<1475 else ())
    trunk[y]=prev


def digits(s,row,edges,axes,at,tag):
    """Branch an open palm or metatarsal rim into independent closed digits."""
    n=len(row)
    first=0
    web={}
    for i in range(len(edges)-1):
        web[i]=vertex(*at(i,-1,0,0))
    for j,(width,(length,radius)) in enumerate(zip(edges,axes)):
        last=first+width
        ring=row[first:last+1]
        if last<n//2:
            ring+=[web[j],row[-last]]
        ring+=list(row[-k] for k in range(last-1,first,-1))
        if first:
            ring.extend([row[-first],web[j-1]])
        label=tag+str(j)
        count=len(ring)
        for t,d in [(.19,1.0),(.48,.94),(.72,.86),(.92,.80),(.992,.48)]:
            coords=[]
            for k in range(count):
                a=(k+int(first>0))*2*pi/count
                scale=d*(1.27 if count==4 else 1.07)
                coords.append(at(j,scale*cos(a),scale*sin(a),t))
            ring=sweep(label,ring,coords)
        tip(label,ring,at(j,0,0,1.032))
        first=last
    assert first==n//2


def branch_row(edges,at):
    front,back=[],[]
    for j,n in enumerate(edges):
        for q in range(n):
            u=1-2*q/n
            d=0 if j==0 and q==0 else (1 if q else .87)
            front.append(at(j,u,d,0))
            if d:
                back.append(at(j,u,-d,0))
    return front+[at(len(edges)-1,-1,0,0)]+back[::-1]


def hand(s,rim):
    # Local +u goes to the thumb, +v to the palm. Both hands mirror in X.
    def coord(u,v,y):
        a=radians(138)
        x=406+(867-y)*.19
        z=60-(867-y)*.17
        return (s*(x+u*cos(a)-v*sin(a)),y,z+u*sin(a)+v*cos(a))
    rows=[]
    for y,w,d in [(892,30,22),(871,37,22),(848,42,21),(827,43,17)]:
        pts=[coord(w*cos(i*pi/6),d*sin(i*pi/6),y) for i in range(12)]
        # At wrist, vertex 0 follows the outer side of the forearm.
        pts=pts[-5:]+pts[:-5]
        rim=sweep('arm',rim,pts,(5,6) if y in (871,848) else ())
        rows.append(rim[5:]+rim[:5])
    a,b,c=rows[:3]
    thumb=[a[0],a[1],b[1],c[1],c[0],c[-1],b[-1],a[-1]]
    for x,y,z,r,e in [(48,865,4,14,72),(57,853,8,13,47),(66,840,11,11.8,32),
                      (72,826,14,11,23),(75,814,17,9.5,15),(75,809,19,5,9)]:
        pts=[]
        for i in range(8):
            u,v=cos(pi*i/4)*r,sin(pi*i/4)*r
            pts.append(coord(x+u*cos(radians(e)),z+v,y+u*sin(radians(e))))
        thumb=sweep('thumb',thumb,pts)
    tip('thumb',thumb,coord(74,20,807))
    lengths=[(74,9.6),(84,9.6),(78,9),(63,8.5)]
    def at(j,u,v,t):
        length,r=lengths[j]
        gap=10.4 if t==0 else r
        x=(1.5-j)*(20.8+2*t)+gap*u
        return coord(x,11.5*v*(1-.26*t)+t*t*19,810-t*length-2*j)
    edges=[1,2,2,1]
    root=sweep('arm',rows[-1],branch_row(edges,at))
    digits(s,root,edges,lengths,at,'finger')


def upper_limb(s):
    # The shoulder socket is a closed border of twelve existing vertices.
    ribs=[trunk[h] for h in (1475,1440,1400,1361,1321)]
    def p(j,k):
        return ribs[j][k if s==1 else 10-k]
    rim=[p(0,0)]+[p(i,1) for i in range(5)]+[p(4,0)]+[p(i,-1) for i in range(4,-1,-1)]
    # Centres, local half-axes, upward slope. The elbow sits just behind the wrist.
    for x,y,z,w,d,tilt in [
        (204,1394,-5,10,72,78),(230,1373,-5,31,82,69),
        (244,1343,-6,43,78,52),(251,1313,-7,51,68,31),
        (255,1287,-6,53,61,19),(265,1251,-6,54,62,18),
        (277,1213,-9,51,55,18),(291,1177,-13,44,45,15),
        (305,1145,-12,38,40,14),(321,1114,-4,42,43,19),
        (338,1078,7,48,50,22),(355,1041,21,48,48,22),
        (371,1006,35,42,40,18),(383,973,47,35,33,13),
        (392,942,55,29,27,9),(398,915,60,27,23,6)]:
        pts=[]
        for i in range(12):
            a=pi*i/6
            u,v=cos(a),sin(a)
            # Separate peaks for deltoid, biceps, triceps and brachioradialis.
            px=x+w*u+5*u*gauss(y,1365,63)
            py=y+tilt*u+7*v*gauss(y,1318,84)
            pz=z+d*v+v*v*(8*gauss(y,1244,53) if v>0 else -8*gauss(y,1290,64))
            pts.append((s*px,py,pz))
        rim=sweep('arm',rim,pts)
    hand(s,rim)

def foot(s,rim):
    # Align the heel, arch, metatarsals and toes along the same turned axis.
    def frame(x,y,z):
        a=radians(17)*min(1,max(0,(202-y)/106))
        return s*(175+x*cos(a)+z*sin(a)),y,z*cos(a)-x*sin(a)
    for x,y,z,w,d,angle in [
        (-5,138,-14,35,41,0),(-4,111,-13,36,46,12),
        (-3,87,-13,38,53,26),(-2,68,-8,38,61,42),
        (-1,55,2,39,64,58),(0,49,22,40,54,68),
        (1,44,48,42,45,77),(1,38,77,47,36,84),
        (2,33,103,54,31,88),(2,29,127,56,27,90),
        (1,24,148,56,21,90)]:
        pts=[]
        phi=radians(angle)
        for i in range(16):
            u,v=cos(pi*i/8),sin(pi*i/8)
            arch=10*max(0,-u)*max(0,-v)*gauss(z,54,38)
            pts.append(frame(x+w*u,y+v*d*sin(phi)+arch,z+v*d*cos(phi)))
        rim=sweep('leg',rim,pts)
    lengths=[(28,8.5),(34,8.8),(41,9.2),(47,9.8),(49,12.3)]
    edges=[1,1,2,2,2]
    borders=[54,36,17,-4,-26,-54]
    def at(j,u,v,t):
        length,r=lengths[j]
        start=153+j*3
        cx=.5*(borders[j]+borders[j+1])
        w=.5*(borders[j]-borders[j+1]) if t==0 else r
        return frame(cx*(1+.05*t)+w*u,18-2*t+v*(14 if t==0 else r),start+length*t)
    root=sweep('leg',rim,branch_row(edges,at))
    digits(s,root,edges,lengths,at,'toe')


def lower_limb(s,seam):
    row=trunk[880]
    arc=[row[(i if s==1 else 10-i)%20] for i in range(-5,6)]+seam
    rim=arc[5:]+arc[:5]
    for x,y,z,w,d in [
        (86,843,-6,82,104),(92,801,-1,88,105),(99,759,5,93,107),
        (106,717,10,93,102),(112,675,14,86,92),(119,632,15,77,81),
        (126,592,16,69,70),(132,556,16,62,62),(136,525,15,58,60),
        (139,495,11,55,57),(142,466,4,54,55),(145,431,-7,60,59),
        (149,395,-16,66,66),(154,357,-21,69,70),(158,318,-23,65,66),
        (162,279,-24,57,58),(165,239,-23,48,50),(168,201,-20,40,44),
        (169,166,-17,36,40)]:
        pts=[]
        for i in range(16):
            a=i*pi/8
            u,v=cos(a),sin(a)
            quad_peak=gauss(y,700+u*53,84)
            knee=gauss(y,521,30)
            inner=gauss(y,584,41)*gauss(u,-.71,.28)
            px=x+u*(w+5*quad_peak+5*gauss(y,390-u*18,53))-6*inner
            py=y+u*(8*gauss(y,755,115)+5*gauss(y,362,87))
            pz=z+v*d+v*v*(10*quad_peak+13*knee+5*inner if v>0 else -6*gauss(y,363,68))
            pts.append((s*px,py,pz))
        rim=sweep('leg',rim,pts)
    foot(s,rim)


crotch=[vertex(0,h,z) for h,z in [(858,54),(850,24),(847,-7),(850,-37),(859,-68)]]
for side in (1,-1):
    upper_limb(side)
    lower_limb(side,crotch)

mesh=bpy.data.meshes.new('Hunter · Atleta / Cuadriláteros')
mesh.from_pydata(verts,[],faces)
mesh.update()
groups = sorted(set(tags))
attr = mesh.attributes.new('region_base','INT','FACE')
attr.data.foreach_set('value',[groups.index(t) for t in tags])
bm = bmesh.new()
bm.from_mesh(mesh)
bmesh.ops.delete(bm,geom=[v for v in bm.verts if not v.link_faces],context='VERTS')
bmesh.ops.recalc_face_normals(bm,faces=list(bm.faces))
assert all(e.is_manifold for e in bm.edges)
assert len(bm.verts)-len(bm.edges)+len(bm.faces)==2
bm.to_mesh(mesh)
bm.free()
# Match UV corners across adjacent cells. This keeps most border vertices shared
# on export, so Android can address the final surface with 16-bit indices.
from collections import deque
uv = mesh.uv_layers.new(name='Reticula')
neighbors={}
for poly in mesh.polygons:
    poly.use_smooth=True
    for edge in poly.edge_keys:
        neighbors.setdefault(edge,[]).append(poly.index)
colors=[(0,0),(1,0),(1,1),(0,1)]
assignments={0:dict(zip(mesh.polygons[0].vertices,colors))}
queue=deque([0])
while queue:
    idx=queue.popleft()
    poly=mesh.polygons[idx]
    local=assignments[idx]
    for i,v in zip(poly.loop_indices,poly.vertices):
        uv.data[i].uv=local[v]
    for edge in poly.edge_keys:
        for j in neighbors[edge]:
            if j in assignments:
                continue
            seq=list(mesh.polygons[j].vertices)
            a,b=edge
            ca,cb=colors.index(local[a]),colors.index(local[b])
            direction=(cb-ca)*(seq.index(b)-seq.index(a))
            assignments[j]={v:colors[(ca+(k-seq.index(a))*direction)%4] for k,v in enumerate(seq)}
            queue.append(j)
assert len(assignments)==len(mesh.polygons)
obj = bpy.data.objects.new('Hunter • Mapa corporal',mesh)
scene = bpy.context.scene
scene.collection.objects.link(obj)
bpy.context.view_layer.objects.active=obj
obj.select_set(True)
mod=obj.modifiers.new('Suavizado anatómico','SUBSURF')
mod.levels=mod.render_levels=2
mod.uv_smooth='NONE'
tile=bpy.data.images.new('Celda celeste',width=128,height=128)
pixels=[]
for j in range(128):
    for i in range(128):
        d=min(i+.5,j+.5,127.5-i,127.5-j)
        v=.8*exp(-(d/2.2)**2)+.2*exp(-(d/8)**2)
        pixels.extend([.0007+.10*v,.004+.65*v,.023+.97*v,1])
tile.pixels[:]=pixels
tile.filepath_raw=str(out/'reticula-cuadrada.png')
tile.file_format='PNG'
tile.save()
tile.pack()
mat=bpy.data.materials.new('Eclipse • cian luminoso')
mat.use_nodes=True
nt=mat.node_tree
bs=nt.nodes.get('Principled BSDF')
tex=nt.nodes.new('ShaderNodeTexImage')
tex.location=(-590,220)
tex.image=tile
for key in ['Base Color','Emission Color']:
    nt.links.new(tex.outputs[0],bs.inputs[key])
bs.inputs['Emission Strength'].default_value=1
bs.inputs['Roughness'].default_value=.65
mesh.materials.append(mat)
# Preserve a hidden control cage and a separate editable final surface.
cage=obj.copy()
cage.data=mesh
cage.name='01 · Jaula de control'
scene.collection.objects.link(cage)
cage.hide_viewport=True
cage.hide_render=True
cage.select_set(False)
obj.data=mesh.copy()
bpy.ops.object.modifier_apply(modifier=mod.name)
obj.name='02 · Defensor / superficie'
obj.shape_key_add(name='Base')
detail=obj.shape_key_add(name='Relieve atlético')
detail.value=1.0
for vert in detail.data:
    sx,sz,sy=vert.co
    x,y,z=abs(sx)*1000,sy*1000,-sz*1000
    def field(cx,cy,wx,wy):
        return gauss(x,cx,wx)*gauss(y,cy,wy)
    # Contours are defined in object space so the surface remains seamless.
    if y>1550:
        z+=12*gauss(y,1598,30)*gauss(z,107,45)
        y-=7*gauss(y,1591,22)*gauss(z,97,45)
        x*=1-.12*gauss(y,1596,28)*gauss(z,71,53)
    elif y>890:
        if z>0:
            front=min(1,z/90)**2
            pec=field(90,1377,74,68)
            cut=field(88,1316+.0014*(x-75)**2,83,15)
            sternum=field(0,1375,13,74)
            collar=field(78,1445+.18*x,82,14)
            core=sum(field(36,h,34,29) for h in (1270,1211,1152,1096))
            z+=front*(10*pec-10*cut-12*sternum+8*collar+8*core)
            z-=front*5*field(93+.37*(y-1050),1050,12,87)
        else:
            z-=min(1,-z/78)**2*(11*field(84,1390,47,65)-6*field(0,1330,15,150)
                                  +6*field(47,1148,24,89)+9*field(78,962,56,47)*min(1,(y-890)/36))
        x+=5*field(174,1315,34,60)-2*field(118,1133,37,102)
        x+=6*field(267,1399,56,72)-4*field(290,1308,32,29)
        z+=gauss(z,40,63)*(10*field(224,1382,52,59)+7*field(267,1246,40,57))
    elif y>260 and x<242:
        r=x-(135-.11*(y-510))
        x+=5*field(172,794,48,77)-4*field(182,479,26,37)
        if z>0:
            z+=min(1,z/70)**2*(9*gauss(r,6,24)*gauss(y,711,112)
                              +7*gauss(r,-36,24)*gauss(y,593,57)
                              +6*gauss(r,2,24)*gauss(y,523,25))
        else:
            z-=min(1,-z/60)**2*9*gauss(abs(r),28,22)*gauss(y,373,81)
    vert.co=((1 if sx>=0 else -1)*x/1000,-z/1000,y/1000)
bpy.context.view_layer.update()
scene.render.fps=30
scene.frame_end=361
for frame,angle in [(1,0),(361,2*pi)]:
    obj.rotation_euler[2]=angle
    obj.keyframe_insert('rotation_euler',frame=frame)
for curve in obj.animation_data.action.fcurves:
    for key in curve.keyframe_points:
        key.interpolation='LINEAR'
obj.animation_data.action.name='Vista 360'
scene.frame_set(1)
obj['region_groups']=','.join(groups)
bpy.ops.wm.save_as_mainfile(filepath=str(stem)+'.blend',compress=True)
# Bake the current shape without discarding the editable keys in the saved project.
graph=bpy.context.evaluated_depsgraph_get()
obj.data=bpy.data.meshes.new_from_object(obj.evaluated_get(graph),preserve_all_data_layers=True,depsgraph=graph)
bpy.context.view_layer.update()
bpy.ops.export_scene.gltf(filepath=str(stem)+'.glb',export_format='GLB',
    export_apply=True,use_selection=True,export_morph=False,export_extras=True,export_animations=True,export_yup=True)
# Share the evaluated face groups with the packer. Position keys are order independent.
evaluated=obj.evaluated_get(bpy.context.evaluated_depsgraph_get()).data
from mathutils.bvhtree import BVHTree
tree=BVHTree.FromPolygons([v.co for v in evaluated.vertices],[p.vertices[:] for p in evaluated.polygons])
assert not any(set(evaluated.polygons[i].vertices).isdisjoint(evaluated.polygons[j].vertices)
               for i,j in tree.overlap(tree) if i<j), 'Surface intersects itself'
evaluated.calc_loop_triangles()
labels=evaluated.attributes['region_base'].data
table={}
for tri in evaluated.loop_triangles:
    center=tri.center
    key=','.join(str(round(v*100000)) for v in (center.x,center.z,-center.y))
    normal=tri.normal
    table[key]=(groups[labels[tri.polygon_index].value],(normal.x,normal.z,-normal.y))
print('Cage quads:',len(mesh.polygons),'Triangles:',len(table))
import runpy
runpy.run_path(str(Path(__file__).with_name('regions.py')))['pack'](out,table)
