"""Adaptación al esqueleto Hunter V4. Metros, eje Y vertical y +Z al frente."""
import base64, gzip, json, re, struct
import numpy as np
from scipy.spatial.transform import Rotation as R
from origen import digest, attr

X,Y,Z = np.eye(3)
I = np.eye(3)
sides = [(1,0,'.L'),(-1,21,'.R')]
def vec(*x): return np.array(x,float)
def unit(v): return v/max(np.linalg.norm(v),1e-9)
def mix(a,b,t): return a+(b-a)*t
def step(a,b,t):
    x = np.clip((t-a)/(b-a),0,1)
    return x*x*(3-2*x)
def rot(v): return R.from_rotvec(v).as_matrix()
def rx(v): return rot(X*v)
def ry(v): return rot(Y*v)
def rz(v): return rot(Z*v)
def blend(a,b,t): return a @ rot(R.from_matrix(a.T@b).as_rotvec()*t)
def plane(y,z):
    y = unit(y)
    x = unit(np.cross(y,z))
    return np.column_stack((x,y,np.cross(x,y)))
def intersect(o,end,pole,u,v):
    d = end-o
    dist = np.linalg.norm(d)
    n = unit(d)
    a = np.clip(dist,abs(u-v)+1e-5,u+v-2e-5)
    h = (u*u-v*v+a*a)/(2*a)
    return o+h*n+unit(pole-n*(pole@n))*np.sqrt(max(0,u*u-h*h))
def token(s,key):
    return re.search('<script id="'+key+'"[^>]*>([^<]*)</script>',s)[1]
def dec(s):
    return gzip.decompress(base64.b64decode(s))
def enc(data):
    return base64.b64encode(gzip.compress(data,9,mtime=0)).decode()

class Athlete:
    def __init__(self,html):
        data = dec(token(html,"binary"))
        assert digest(data)=="e05a2ff79b344e83729e5b757090e50743f51904d3358df3d0670565aa9779f3"
        size = struct.unpack_from('<I',data,12)[0]
        self.g = g = json.loads(data[20:20+size])
        self.body = data[28+size:]
        assert g['skins'][0]['joints']==list(range(50))
        self.par = {k:i for i,n in enumerate(g['nodes']) for k in n.get('children',[])}
        self.t = np.array([n['translation'] for n in g['nodes'][:50]])
        self.rest = R.from_quat([n['rotation'] for n in g['nodes'][:50]]).as_matrix()
        hammer, = [m for m in json.loads(dec(token(html,"motions"))) if m['id']=='althammer']
        self.grip = R.from_quat([q for q,t in hammer['base']]).as_matrix()
        self.inv = attr(g,self.body,g['skins'][0]['inverseBindMatrices']).reshape(-1,4,4).transpose(0,2,1)

class Pose:
    def __init__(self,model):
        self.model = model
        self.p = np.zeros((50,3))
        self.r = np.zeros((50,3,3))
        self.aim = {}
    def at(self,j):
        k = self.model.par[j]
        return self.p[k]+self.r[k]@self.model.t[j]
    def put(self,j,rot,pos=None):
        self.p[j] = self.at(j) if pos is None else pos
        self.r[j] = rot
    def body(self,hip,pitch,lean,twist,bend,head):
        pelvis = rz(lean*.13)@ry(twist*.22)@rx(pitch*.52)
        self.put(0,pelvis,hip)
        self.put(1,pelvis,self.at(1)+pelvis@Y*.052*bend)
        self.put(2,rx(-.34*bend))
        self.put(3,rz(lean*.82)@ry(twist*.58)@rx(pitch*.98))
        chest = rz(lean)@ry(twist)@rx(pitch*1.06)
        self.put(4,chest)
        self.put(5,blend(chest,head,.56))
        self.put(6,head)
        self.put(7,head)
    def legs(self,k,foot,knee,splay,bend):
        h = self.at(8+k)
        assert np.linalg.norm(h-foot)<.885, (h,foot)
        j = intersect(h,foot,knee,.45,.435)
        f = ry(splay)
        thigh = plane(h-j,f@Z)
        shin = plane(j-foot,f@Z)
        self.put(8+k,thigh)
        self.put(9+k,shin)
        half = blend(thigh,shin,.5)
        self.put(10+k,half,j+half@Z*.0038*bend**2)
        self.put(11+k,half,j-half@Z*.042*bend**2)
        self.put(12+k,f)
        self.put(13+k,blend(self.r[0],thigh,.5),h-vec(0,.001,.004)*bend)
        assert np.linalg.norm(self.p[12+k]-foot)<1e-5
    def arm(self,k,goal,axis,back,pole,closed,clav,hold=1,free=0.):
        sign = 1 if k==0 else -1
        self.put(14+k,clav)
        shoulder = self.at(15+k)
        # El eje Z de la mano atraviesa la empuñadura, como en el curl validado.
        z = unit(axis)
        H = plane(back-z*(z@back),z)
        hand_offset = vec(-sign*.0292,-.0885,.003)
        w = goal-H@hand_offset
        d = np.linalg.norm(w-shoulder)
        if d>.5845:
            w = shoulder+unit(w-shoulder)*.5845
        if np.isscalar(pole):
            d0 = unit(w-shoulder)
            e0 = sign*unit(X-d0*d0[0])
            e1 = unit(np.cross(X,d0))
            pole = e0*np.cos(pole)+e1*np.sin(pole)
        e = intersect(shoulder,w,pole,.32,.265)
        y1 = unit(shoulder-e)
        y2 = unit(e-w)
        # Un solo eje de flexión del codo. Distribuir la pronación sobre el radio.
        x = unit(np.cross(y2,y1))
        u = np.column_stack((x,y1,np.cross(x,y1)))
        f = np.column_stack((x,y2,np.cross(x,y2)))
        self.put(15+k,u)
        # El peso de la manga sigue la dirección del brazo sin copiar todo el giro axial.
        cosine = np.clip(y1@clav[:,1],-1,1)
        abduction = rot(unit(np.cross(clav[:,1],y1))*(.59*np.arccos(cosine)))
        self.put(16+k,abduction@clav)
        self.put(17+k,f)
        self.put(18+k,f)
        if free>0:
            angle = np.arccos(np.clip(H[:,1]@y2,-1.,1.))
            H = rot(unit(np.cross(H[:,1],y2))*angle*.90*free)@H
        self.put(19+k,H)
        for i in range(20+k,29+k):
            self.put(i,self.r[self.model.par[i]]@blend(self.model.rest[i],self.model.grip[i],closed))
        self.aim[sign] = (goal,self.p[19+k]+H@hand_offset,hold,d)
    def local(self):
        r,t = self.r.copy(),self.p.copy()
        for i,j in self.model.par.items():
            r[i] = self.r[j].T@self.r[i]
            t[i] = self.r[j].T@(self.p[i]-self.p[j])
        return r,t

def align_twist(frames):
    # Mantener el giro del antebrazo continuo incluso al cruzar ±π.
    for _,k,_ in sides:
        offsets = np.array([f.r[17+k].T@f.r[19+k] for f in frames])
        a = np.unwrap(np.arctan2(offsets[:,0,2]-offsets[:,2,0],offsets[:,0,0]+offsets[:,2,2]))
        a -= np.round(np.mean(a)/(2*np.pi))*2*np.pi
        for f,b in zip(frames,a):
            f.r[18+k] = f.r[17+k]@ry(.85*b)

def quats(mat):
    q = R.from_matrix(mat).as_quat()
    q[1:] *= np.cumprod(np.where((q[1:]*q[:-1]).sum(axis=1)<0,-1.,1.))[:,None]
    return q

def track_data(frames,times):
    r,t = [np.array(seq) for seq in zip(*(f.local() for f in frames))]
    base,tracks = [],[]
    for j in range(50):
        q = quats(r[:,j])
        base.append([q[0].round(7).tolist(),t[0,j].round(7).tolist()])
        for what,ys in [('rotation',q),('translation',t[:,j])]:
            if np.max(abs(ys-ys[0]))>1e-6:
                tracks.append([j,what,times,ys.round(7).ravel().tolist()])
    return base,tracks
