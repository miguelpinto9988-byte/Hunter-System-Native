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
    # Turn the palms towards the thighs and relax the fingers.
    if (group=='arm' and y<899) or group=='thumb' or group.startswith('finger'):
        theta=radians(137)
        base=435-max(0,y-825)*.25+12*bump(y,756,54)
        rest=394-max(0,y-825)*.17
        dx,dz=abs(x)-rest,z-43
        x=(1 if x>0 else -1)*(base+dx*cos(theta)-dz*sin(theta))
        z=43+dx*sin(theta)+dz*cos(theta)
    if group=='leg' or group.startswith('toe'):
        # Gentle external rotation at the ankle.
        theta=radians(19)*min(1,max(0,(280-y)/170))
        dx=abs(x)-180
        x=(1 if x>0 else -1)*(180+dx*cos(theta)+z*sin(theta))
        z=z*cos(theta)-dx*sin(theta)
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
    # Relax a square patch onto the rim instead of gathering strips at a pole.
    n = len(row)//4
    rim = ([(n,j) for j in range(n)]+[(n-i,n) for i in range(n)]
           +[(0,n-j) for j in range(n)]+[(i,0) for i in range(n)])
    grid = dict(zip(rim,row[-n//2:]+row[:-n//2]))
    coords = {k:complex(1000*verts[v][0]/64,(-1000*verts[v][1]+12)/81)
              for k,v in grid.items()}
    inner = [(i,j) for i in range(1,n) for j in range(1,n)]
    coords.update(dict.fromkeys(inner,0j))
    for _ in range(90):
        for i,j in inner:
            coords[i,j]=(coords[i-1,j]+coords[i+1,j]+coords[i,j-1]+coords[i,j+1])/4
    for k in inner:
        c=coords[k]
        grid[k]=pt(64*c.real,1800-28*abs(c)**2,-12+81*c.imag)
    for i in range(n):
        for j in range(n):
            face(grid[i,j],grid[i+1,j],grid[i+1,j+1],grid[i,j+1])


def torso(t):
    x = rx*cos(t)
    z = offset+rz*sin(t)
    a = abs(x)
    y = h
    if h > 1550:
        # Smooth visor-like face with a chin and an uninterrupted lattice.
        y += (1-sin(t))*11*bump(h,1595,35)
        z += sin(t)**3*3*bump(h,1595,29)
    else:
        # Sweep the transverse lines around the pectorals and iliac crests.
        y += (7*bump(h,1360,110)-26*bump(h,966,86))*sin(t)**2
        y += 14*bump(h,1465,55)*bump(a,94,56) - 9*bump(h,1320,40)*bump(a,88,49)
        if sin(t)>0:
            z += sin(t)**2*(32*bump(h,1370,64)*bump(a,83,70)
                             + 4*bump(a,40,28)*bump(h,1190,120)
                             - 6*bump(x,0,14)*bump(h,1360,140))
        else:
            z += sin(t)**2*(11*bump(x,0,26)*bump(h,1290,300)
                             - 12*bump(a,86,60)*bump(h,1395,98)
                             - 15*bump(a,75,58)*bump(h,943,78)
                             + 10*bump(x,0,15)*bump(h,925,66))
    return x,y,z


# Height, half width, sagittal radius and offset in millimetres.
profiles = [
    (1772,64,81,-12),(1750,78,95,-12),(1721,84,102,-10),(1690,84,103,-8),
    (1659,81,100,-6),(1632,75,92,2),(1609,64,82,12),(1587,52,66,21),
    (1576,50,56,19),(1565,57,62,1),(1533,60,63,-7),
    (1506,84,72,-8),(1478,150,89,-7),
    (1445,182,105,-6),(1410,180,119,-4),(1375,177,124,-3),(1340,176,121,-3),
    (1300,174,109,-2),(1257,158,102,0),(1210,134,95,2),(1163,124,90,4),
    (1116,121,90,5),(1069,129,96,3),(1026,145,104,-1),(984,154,108,-6),
    (939,162,109,-7),(897,162,94,-7)]
trunk = []
for h,rx,rz,offset in profiles:
    row = ring(24, torso)
    if not trunk:
        crown(row)
    else:
        omit = [23,0,1,2,11,12,13,14] if 1340 <= h < 1478 else []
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
            z = z0+(lengths[j]*f if foot else 21*f**2)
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


seam = [pt(0,862+12*(i/4)**2,-7+23*i) for i in range(3,-4,-1)]
for s in (1,-1):
    def mirror(row,i):
        return row[(i if s==1 else 12-i)%24]
    group = 'arm'
    shoulder = [row for row,profile in zip(trunk,profiles) if 1340<=profile[0]<=1478]
    hole = opening([[mirror(r,i) for i in range(24)] for r in shoulder],2)
    prev = hole[2:]+hole[:2]
    palm = []
    for x,y,z,w,d,tilt in [
        (196,1403,-6,17,72,69),(223,1380,-6,34,76,62),
        (237,1348,-6,49,70,40),(245,1312,-5,51,60,22),
        (254,1276,-2,52,60,16),(265,1236,1,50,55,14),
        (277,1196,-2,43,47,13),(289,1158,-4,37,40,12),
        (305,1122,0,40,44,16),(325,1084,6,46,48,21),
        (346,1047,13,48,48,21),(367,1011,20,42,42,18),
        (386,976,28,35,34,14),(400,944,37,30,28,10),
        (414,911,44,28,25,7),(387,892,38,33,21,0),
        (390,872,40,39,22,2),(392,851,42,42,21,0),
        (393,832,43,42,18,0)]:
        def arm(t):
            return s*(x+w*cos(t)),y+tilt*cos(t),z+d*sin(t)
        row = ring(16,arm)
        if y<895:
            # Align palm sector zero with the thumb after the 137 degree rotation.
            row=row[-6:]+row[:-6]
        link(prev,row,[6,7] if y in (872,851) else [])
        prev = row
        if 851<=y<=892:
            palm.append(row[6:]+row[:6])
    prev = prev[6:]+prev[:6]
    row = web(16,394,814,44,41,13)
    link(prev,row)
    digits(row,4,394,814,44,41,[77,85,79,61],[9.4,9.7,9.1,8.1])
    group = 'thumb'
    hole = opening(palm,1)
    prev = hole[1:]+hole[:1]
    for x,y,z,r in [(416,866,45,13),(424,854,50,12),(431,840,54,11),
                    (437,827,57,10),(441,815,59,9),(442,809,60,6)]:
        tilt = radians(72 if y>860 else 43 if y>850 else 25)
        row = ring(8,lambda t:(s*(x+25+cos(tilt)*r*cos(t)),y+sin(tilt)*r*cos(t),z+r*sin(t)))
        link(prev,row)
        prev = row
    seal(prev,pt(s*469,805,61))

    group = 'leg'
    base = [mirror(trunk[-1],i) for i in range(-6,7)]+seam
    prev = base[6:]+base[:6]
    for x,y,z,w,d,angle in [
        (83,856,-5,79,97,0),(92,815,0,89,101,0),(99,773,4,94,103,0),
        (108,728,7,95,99,0),(115,682,9,89,90,0),(121,637,11,79,79,0),
        (126,595,12,70,70,0),(130,553,13,62,63,0),(134,514,13,57,60,0),
        (138,476,9,55,56,0),(142,438,0,59,60,0),(146,400,-12,66,67,0),
        (150,362,-22,70,72,0),(154,320,-25,66,68,0),(158,278,-22,56,58,0),
        (162,238,-20,48,49,0),(166,200,-17,43,43,0),(169,166,-15,39,40,0),
        (171,138,-14,37,40,0),(172,112,-13,36,43,9),
        (173,91,-12,35,51,24),(154,73,-9,36,62,42),(155,58,1,37,66,57),
        (156,52,21,39,56,68),(157,47,45,42,46,75),(158,42,69,46,38,83),
        (159,36,92,51,34,88),(160,31,115,54,30,90),(161,26,137,55,24,90)]:
        a = radians(angle)
        row = ring(20,lambda t:(s*(x+w*cos(t)),y+d*sin(a)*sin(t),z+d*cos(a)*sin(t)))
        link(prev,row)
        prev = row
    row = web(20,181,20,153,54,16,True)
    link(prev,row)
    digits(row,5,181,20,153,54,[28,37,44,51,54],[8,9,9.5,10,12],True)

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
