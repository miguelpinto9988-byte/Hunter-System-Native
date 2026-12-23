"""Build a single editable quad cage. Run with Blender 4.3 in background."""
from math import cos, sin, pi, exp, radians
from pathlib import Path
import json
import bpy
import bmesh

out = Path(__file__).resolve().parents[2] / 'app/src/main/assets/bodymap3d'
stem = out / 'hunter-body-map-v1'
bpy.ops.wm.read_factory_settings(use_empty=True)
bpy.context.preferences.filepaths.save_version = 0
verts, faces, tags = [], [], []
group = 'body'


def pt(x, y, z):
    verts.append((x*.001, -z*.001, y*.001))
    return len(verts)-1


def face(a, b, c, d):
    faces.append((a, b, c, d))
    tags.append(group)


def link(a, b, omit=()):
    assert len(a) == len(b)
    for i in range(len(a)):
        if i not in omit:
            face(a[i-1], a[i], b[i], b[i-1])


def seal(row, center):
    for i in range(0, len(row), 2):
        face(row[i-2], row[i-1], row[i], center)


def ring(n, fn):
    return [pt(*fn(2*pi*i/n)) for i in range(n)]


def opening(rows, k):
    return (rows[0][-k:] + rows[0][:k]
            + [r[k] for r in rows[:-1]]
            + [rows[-1][i] for i in range(k, -k, -1)]
            + [r[-k] for r in rows[:0:-1]])


def bump(v, c, w):
    return exp(-((v-c)/w)**2)


def crown(row):
    # Relax an 8 x 8 square patch onto the rim instead of gathering strips at a pole.
    rim = ([(8,j) for j in range(8)]+[(8-i,8) for i in range(8)]
           +[(0,8-j) for j in range(8)]+[(i,0) for i in range(8)])
    grid = dict(zip(rim,row[-4:]+row[:-4]))
    coords = {k:complex(1000*verts[v][0]/64,(-1000*verts[v][1]+12)/81)
              for k,v in grid.items()}
    inner = [(i,j) for i in range(1,8) for j in range(1,8)]
    coords.update(dict.fromkeys(inner,0j))
    for _ in range(90):
        for i,j in inner:
            coords[i,j]=(coords[i-1,j]+coords[i+1,j]+coords[i,j-1]+coords[i,j+1])/4
    for k in inner:
        c=coords[k]
        grid[k]=pt(64*c.real,1800-28*abs(c)**2,-12+81*c.imag)
    for i in range(8):
        for j in range(8):
            face(grid[i,j],grid[i+1,j],grid[i+1,j+1],grid[i,j+1])


def torso(t):
    x = rx*cos(t)
    z = offset+rz*sin(t)
    a = abs(x)
    if h > 1550:
        if sin(t) > 0:
            z += (24*bump(h,1647,20)*bump(x,0,13)
                  + 7*bump(h,1672,28)*bump(x,0,11)
                  - 14*bump(h,1683,12)*bump(a,32,19)
                  + 6*bump(h,1699,9)*bump(a,30,26)
                  + 5*bump(h,1650,21)*bump(a,44,18)
                  + 5*bump(h,1621,7)*bump(x,0,28)
                  - 4*bump(h,1615,4)*bump(x,0,23)
                  + 6*bump(h,1595,13)*bump(x,0,27))
        x *= 1+.145*bump(z,-18,12)*bump(h,1660,28)
    elif sin(t) > 0:
        z += sin(t)**2*(19*bump(h,1358,57)*bump(a,86,65)
                          + 5*bump(a,42,29)*sum(bump(h,v,25) for v in [1270,1210,1150])
                          - 5*bump(x,0,13)*bump(h,1330,175))
    else:
        z += sin(t)**2*(10*bump(x,0,25)*bump(h,1240,300)
                          - 18*bump(a,85,58)*bump(h,943,78)
                          + 12*bump(x,0,15)*bump(h,925,66))
    return x,h,z


# Height, half width, sagittal radius and offset in millimetres.
profiles = [
    (1772,64,81,-12),(1756,74,94,-12),
    (1738,79,101,-12),(1719,82,103,-12),(1701,82,104,-11),(1683,81,102,-10),
    (1666,81,100,-9),(1648,79,98,-7),(1635,75,93,-4),(1622,71,88,0),
    (1615,68,84,2),(1606,64,81,6),(1594,57,76,10),(1583,49,70,13),
    (1575,45,57,8),(1565,49,53,-4),(1547,54,57,-9),(1526,61,62,-10),
    (1508,90,68,-10),(1492,132,76,-10),(1478,171,84,-9),
    (1445,182,98,-8),(1410,179,111,-7),(1375,177,118,-6),(1340,179,119,-4),
    (1309,181,118,-2),(1280,176,114,-1),(1251,169,108,1),(1221,160,104,1),
    (1191,152,100,2),(1161,146,98,3),(1131,143,98,4),(1101,144,101,4),
    (1071,150,104,2),(1041,161,108,-1),(1011,172,112,-4),(980,179,115,-6),
    (950,181,113,-7),(920,179,105,-8),(897,171,91,-7)]
trunk = []
for h,rx,rz,offset in profiles:
    row = ring(32, torso)
    if not trunk:
        crown(row)
    else:
        omit = [31,0,1,2,15,16,17,18] if 1340 <= h < 1478 else []
        link(trunk[-1],row,omit)
    trunk.append(row)


def digits(row, count, x0, y0, z0, width, lengths, radii, foot=False):
    global group
    # The web between adjacent digits is shared by both loops.
    splits = {}
    for i in range(2,2*count,2):
        splits[i] = pt(s*(x0+width*(1-i/count)),y0,z0)
    for j in range(count):
        group = ('toe' if foot else 'finger')+str(j)
        i = j*2
        base = row[i:i+3]
        if j < count-1:
            base.extend([splits[i+2],row[-i-2]])
        base.append(row[-i-1])
        if j:
            base.extend([row[-i],splits[i]])
        for f,r in [(.16,.96),(.42,1),(.65,.89),(.84,.86),(.96,.61)]:
            radius = radii[j]*r
            x = x0+width*(1-(i+1)/count)*(1+f*(.08 if foot else .16))
            y = y0-(2 if foot else lengths[j])*f
            z = z0+(lengths[j] if foot else 7)*f
            start = 2*pi/len(base) if j else 0
            nxt = ring(len(base),lambda t:(s*(x+radius*cos(t+start)),
                       y+radius*sin(t+start) if foot else y,
                       z if foot else z+radius*sin(t+start)))
            link(base,nxt)
            base = nxt
        seal(base,pt(s*x,y if foot else y-4,z+4 if foot else z))


def web(n,x,y,z,w,d,foot=False):
    def point(i):
        f = 1-abs(i)*4/n
        b = (1 if i>0 else -1)*d*(1-abs(f)**6) if abs(f)<1 else 0
        return pt(s*(x+w*f),y+(b if foot else 0),z+(0 if foot else b))
    return [
        point(i if i<=n//2 else i-n) for i in range(n)]


seam = [pt(0,883,41),pt(0,876,-5),pt(0,883,-52)]
for s in (1,-1):
    def mirror(row,i):
        return row[(i if s==1 else 16-i)%32]
    group = 'arm'
    shoulder = [row for row,profile in zip(trunk,profiles) if 1340<=profile[0]<=1478]
    hole = opening([[mirror(r,i) for i in range(32)] for r in shoulder],2)
    prev = hole[2:]+hole[:2]
    palm = []
    for x,y,z,w,d,tilt in [
        (208,1402,-6,21,64,70),(231,1384,-6,42,70,61),
        (243,1356,-6,51,68,43),(250,1326,-5,51,60,24),
        (256,1296,-3,48,55,16),(265,1265,-1,47,55,13),
        (274,1235,1,46,53,12),(282,1204,1,41,47,10),
        (290,1174,-2,37,41,9),(298,1146,-4,36,39,8),
        (306,1120,-1,39,42,9),(314,1093,4,42,45,10),
        (322,1064,10,42,43,10),(330,1036,16,39,40,9),
        (338,1008,21,36,35,8),(345,980,26,32,30,6),
        (351,952,30,29,25,5),(356,928,34,28,22,4),
        (359,909,36,29,20,3),(362,892,38,33,21,2),
        (365,872,40,39,22,1),(367,851,42,42,21,0),
        (368,832,43,42,18,0)]:
        row = ring(16,lambda t:(s*(x+w*cos(t)),y+tilt*cos(t),z+d*sin(t)))
        link(prev,row,[0,1] if y in (872,851) else [])
        prev = row
        if 851<=y<=892:
            palm.append(row)
    row = web(16,369,814,44,41,13)
    link(prev,row)
    digits(row,4,369,814,44,41,[77,85,79,61],[9.4,9.7,9.1,8.1])
    group = 'thumb'
    hole = opening(palm,1)
    prev = hole[1:]+hole[:1]
    for x,y,z,r in [(416,866,45,13),(424,854,50,12),(431,840,54,11),
                    (437,827,57,10),(441,815,59,9),(442,809,60,6)]:
        tilt = radians(72 if y>860 else 43 if y>850 else 25)
        row = ring(8,lambda t:(s*(x+cos(tilt)*r*cos(t)),y+sin(tilt)*r*cos(t),z+r*sin(t)))
        link(prev,row)
        prev = row
    seal(prev,pt(s*444,805,61))

    group = 'leg'
    base = [mirror(trunk[-1],i) for i in range(-8,9)]+seam
    prev = base[8:]+base[:8]
    for x,y,z,w,d,angle in [
        (88,862,-5,82,97,0),(92,831,-2,84,101,0),(96,799,1,85,100,0),
        (100,767,4,84,98,0),(104,735,6,80,93,0),(108,703,9,75,88,0),
        (111,671,10,70,81,0),(114,639,10,65,74,0),(117,608,10,60,67,0),
        (119,577,10,57,61,0),(121,548,10,54,57,0),(123,520,11,52,58,0),
        (125,495,9,50,55,0),(127,470,4,50,52,0),(129,444,-3,52,55,0),
        (131,418,-12,55,60,0),(133,390,-19,58,64,0),(135,362,-23,59,65,0),
        (137,334,-24,57,62,0),(139,306,-23,53,57,0),(141,278,-21,48,51,0),
        (143,250,-19,43,45,0),(145,222,-17,38,40,0),(147,194,-16,34,37,0),
        (149,166,-15,31,36,0),(151,138,-14,30,37,0),(152,112,-13,33,41,9),
        (153,91,-12,35,51,24),(154,73,-9,36,62,42),(155,58,1,37,66,57),
        (156,52,21,39,56,68),(157,47,45,42,46,75),(158,42,69,46,38,83),
        (159,36,92,51,34,88),(160,31,115,54,30,90),(161,26,137,55,24,90)]:
        a = radians(angle)
        row = ring(20,lambda t:(s*(x+w*cos(t)),y+d*sin(a)*sin(t),z+d*cos(a)*sin(t)))
        link(prev,row)
        prev = row
    row = web(20,161,20,153,54,16,True)
    link(prev,row)
    digits(row,5,161,20,153,54,[28,37,44,51,54],[8,9,9.5,10,12],True)

mesh = bpy.data.meshes.new('Superficie continua')
mesh.from_pydata(verts, [], faces)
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
uv = mesh.uv_layers.new(name='Reticula')
for f in mesh.polygons:
    f.use_smooth=True
    for i,coord in zip(f.loop_indices,[(0,0),(0,1),(1,1),(1,0)]):
        uv.data[i].uv=coord
obj = bpy.data.objects.new('Hunter • Mapa corporal',mesh)
scene = bpy.context.scene
scene.collection.objects.link(obj)
bpy.context.view_layer.objects.active=obj
obj.select_set(True)
mod=obj.modifiers.new('Suavizado anatómico','SUBSURF')
mod.levels=mod.render_levels=1
mod.uv_smooth='NONE'
tile=bpy.data.images.new('Celda celeste',width=128,height=128)
pixels=[]
for j in range(128):
    for i in range(128):
        d=min(i+.5,j+.5,127.5-i,127.5-j)
        v=.8*exp(-(d/2.2)**2)+.2*exp(-(d/8)**2)
        pixels.extend([.003+.12*v,.016+.68*v,.068+.93*v,1])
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
bpy.ops.export_scene.gltf(filepath=str(stem)+'.glb',export_format='GLB',
    export_apply=True,export_extras=True,export_animations=True,export_yup=True)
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
    table[key]=groups[labels[tri.polygon_index].value]
print('Cage quads:',len(mesh.polygons),'Triangles:',len(table))
import runpy
runpy.run_path(str(Path(__file__).with_name('regions.py')))['pack'](out,table)
