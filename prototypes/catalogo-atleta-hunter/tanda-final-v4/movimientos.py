"""Las cuatro conversiones de la última tanda. Las fases proceden del clip de cada ficha."""
import numpy as np
from scipy.ndimage import gaussian_filter1d
from atleta import (Pose,X,Y,Z,vec,unit,mix,rx,ry,rz,step,sides,align_twist,track_data,quats)
from origen import IDS

def smooth(v,width):
    return gaussian_filter1d(v,width,axis=0,mode='nearest')

def close_curve(v,n=6):
    v = v.copy()
    v[-n:] += np.linspace(0,1,n)[:,None]**2*(v[0]-v[-1])
    return v

def gear(source,overrides):
    meshes, nodes = [],[]
    def visit(i,parent):
        node = source.nodes[i]
        data = source.local[i].copy()
        data.update(overrides.get(i,{}))
        entry = dict(parent=parent,mesh=-1,name=node['name'],tracks=[])
        index = len(nodes)
        nodes.append(entry)
        for key,abbr in [('translation','t'),('rotation','r'),('scale','s')]:
            v = np.asarray(data[key])
            if key=='rotation' and v.ndim==3:
                v = quats(v)
            entry[abbr] = v[0].round(7).tolist()
            if np.max(abs(v-v[0]))>1e-6:
                entry['tracks'].append([key,source.ts.round(7).tolist(),v.round(7).tolist()])
        if 'mesh' in node:
            entry['mesh'] = len(meshes)
            pieces = []
            for p in source.g['meshes'][node['mesh']]['primitives']:
                material = source.g['materials'][p['material']]['pbrMetallicRoughness']
                tone = np.power(material['baseColorFactor'][:3],1/2.2)
                v = source.acc(p['attributes']['POSITION'])
                n = source.acc(p['attributes']['NORMAL'])
                ids = source.acc(p['indices']).ravel()
                pieces.append(np.column_stack((v,n,np.tile(tone,(len(v),1))))[ids])
            meshes.append(np.vstack(pieces).astype(float).round(6).ravel().tolist())
        for j in node.get('children',[]):
            visit(j,index)
    for root in source.roots:
        visit(root,-1)
    return dict(nodes=nodes,meshes=meshes)

def convert(model,a):
    kind = IDS.index(a.id)
    eight,sled,clean,halo = [kind==j for j in range(4)]
    frames = []
    p = a.p
    hip = (p['upperleg01.L']+p['upperleg01.R'])/2
    trunk = p['neck01']-hip
    obj = a.roots[0]
    trace = a.world[obj][:,:3,3]
    grip = trace.copy()
    orient = np.tile(np.eye(3),(a.n,1,1))
    overrides = {}
    if eight:
        # Suavizar la aceleración de los pases sin juntar las dos mitades del ocho.
        hip = close_curve(smooth(hip,2.15))
        trunk = close_curve(smooth(trunk,2.15))
        trace = close_curve(smooth(trace,1.50))
        grip = trace.copy()
        grip[:,2] += .247
        grip[:,1] += .035
    if clean:
        hip,trunk,trace = [close_curve(v) for v in (hip,trunk,trace)]
        smooth_rack = smooth(step(.209,.056,trace[:,2]),2.55)
    if halo:
        # Seguir el ángulo de la curva original, sin cruzar los antebrazos detrás de la nuca.
        sn,cs = -a.mat(obj)[:,2,0],a.mat(obj)[:,0,0]
        grip[:,0] = (.235-.048*step(.45,-.54,cs))*sn
        grip[:,2] = .265*cs+.012
        grip[:,1] = trace[:,1]-.048+.126*(1-cs)+.046*sn**2
        orient = np.array([rx(-np.pi+.31*c)@rz(.48*s) for s,c in zip(sn,cs)])
    if sled:
        # El tramo tenso une las dos manos y el enganche, y el cabo nace en el puño trasero.
        rope = a.mat(183)
        front = rope[:,:3,3]+.5*rope[:,:3,1]
        hitch = a.mat(175)[:,:3,3]
        front = front+vec(0,.026,.060)
        direction = np.array([unit(b-c) for b,c in zip(hitch,front)])
        back_end = front-.147*direction
        tail = back_end+vec(.016,-.179,.024)
        for j,b,c in [(183,back_end,hitch),(184,tail,back_end)]:
            scales = a.local[j]['scale'].copy()
            scales[:,1] = np.linalg.norm(b-c,axis=1)/1.012
            overrides[j] = dict(translation=(b+c)/2,rotation=np.array([plane_rope(v) for v in b-c]),scale=scales)
    for i,t in enumerate(a.ts):
        f = Pose(model)
        h = hip[i]
        v = trunk[i]
        pitch = np.arctan2(v[2],v[1])
        lean,twist = 0.,0.
        if eight:
            pass1 = step(1.17,1.46,t)*(1-step(1.67,1.92,t))
            pass2 = step(3.18,3.46,t)*(1-step(3.68,3.94,t))
            cross = pass1+pass2
            hip_pos = vec(h[0]*.86,.773+(h[1]-.719)*.50-.102*cross,.019+(h[2]+.205)*.78-.04*cross)
            pitch = mix(np.clip(pitch,.58,1.13),1.31,cross)
            lean = -np.arctan2(v[0],np.hypot(v[1],v[2]))*.67
            twist = -.12*(grip[i,0]/.53)+.55*(pass1-pass2)
            lean -= .19*(pass1-pass2)
            foot_x,foot_z,splay = .308,0.,.32
            bend = .71
            grip[i,0] += .091*(pass1-pass2)+.015*(np.exp(-((t-1.465)/.085)**2)-np.exp(-((t-3.467)/.085)**2))
            grip[i,1] -= .145*cross
            grip[i,2] -= .144*cross
            orient[i] = ry(-.80*(1-2*step(1.48,1.75,t)+2*step(3.50,3.77,t))*(1-cross)*(1-step(.13,.46,abs(grip[i,0]))))
        if clean:
            # El cambio de dirección de la barra marca la recepción y la salida.
            rack = smooth_rack[i]
            pull = step(.84,1.20,trace[i,1])
            hip_pos = vec(0,h[1]+.055,.013-.085*step(.92,.776,h[1]))
            foot_x,foot_z,splay = .178,0.,.14
            bend = step(.974,.695,hip_pos[1])
        if halo:
            hip_pos = vec(0,.974,-.018)
            foot_x,foot_z,splay = .174,0.,.12
            bend = .05
        if sled:
            hip_pos = vec(0,.315,-.39)
            foot_x,foot_z,splay = .205,.433,.075
            bend = .93
        head = ry(twist*.65)@rx(pitch*.58)
        f.body(hip_pos,pitch,lean,twist,bend,head)
        if clean:
            # Llevar el centro de la barra a la línea de los deltoides al acabar el tirón.
            y = trace[i,1]-.051+.055*pull
            grip[i] = vec(0,mix(y,f.p[5,1]+.048,rack),mix(.307+.040*bend-.087*pull,f.p[5,2]+.122,rack))
        for s,k,_ in sides:
            ft = vec(s*foot_x,.104207,foot_z)
            pole = vec(s*(.49 if eight else .13),.05,1.)
            if sled: pole = vec(s*.16,1.,.48)
            f.legs(k,ft,pole,s*splay,bend)
            clav = f.r[4]
            hold = closed = 1.
            if halo:
                # Elevar la mano opuesta para dejar espacio sobre la coronilla.
                a0 = sn[i]
                behind = (1-cs[i])*.5
                far = max(-s*a0,0.)
                clav = clav@rz(s*(.14+.34*behind+.39*far))
                goal = grip[i]+orient[i]@vec(s*.101,-.067,0)
                axis = -orient[i,:,1]
                back = vec(s*.91,-.12,.08+.85*behind+.61*far)
                pole = vec(s*(.63+.67*behind),-.48+1.44*behind+1.20*far,.82+1.49*far)
            if clean:
                clav = clav@rz(s*.12*pull)@ry(-s*.15*rack)
                goal = grip[i]+X*s*.309
                axis = -s*X
                angle = -.45-.20*pull-2.91*rack
                back = rx(angle)@Y
                pole = .80-.68*pull+3.15*step(.01,.99,rack)
                closed = 1.-.12*rack
            if eight:
                # Una mano mantiene la carga hasta que la otra se cierra en el centro.
                other = (step(1.60,1.97,t)*(1-step(3.23,3.55,t)) if s>0 else
                         1-step(1.22,1.54,t)+step(3.61,3.99,t))
                outbound = pass1 if s>0 else pass2
                inbound = pass2 if s>0 else pass1

                clav = clav@ry(-s*(.15+.14*inbound))@rz(-s*.34*outbound)
                hold = float(other<.0001)
                closed = 1.-step(0,.42,other)*.89
                reach = grip[i]+s*orient[i,:,0]*(.018+.028*cross)
                wait = f.at(14+k)+clav@model.t[15+k]+vec(s*.050,-.342,.19)
                goal = mix(reach,wait,other)
                if (s==1 and 1.60<t<1.97) or (s==-1 and 3.61<t<3.99):
                    release = (t-(1.60 if s>0 else 3.61))/(.37 if s>0 else .38)
                    goal += vec(s*.291,-.042,-.173)*np.sin(release*np.pi)**2
                if s>0: arrive,depart = (3.23,3.55),(3.68,4.09)
                else: arrive,depart = (1.22,1.54),(1.67,2.07)
                reach_in = np.sin(np.pi*step(*arrive,t))
                take_out = np.sin(np.pi*step(*depart,t))
                goal += vec(s*(.120 if s>0 else .154),.018,.108)*reach_in + vec(-s*.035,.010,.084)*take_out
                entering = step(arrive[0]-.05,arrive[1]-.04,t)*(1-step(depart[0]+.10,depart[1],t))
                around = (step(1.345,1.51,t) if s>0 else step(3.345,3.52,t))
                axis = -s*orient[i,:,0]
                back = mix(vec(.53*s,1.,-.60+.67*cross+.51*step(.4,.05,grip[i,2])-(1.17*around-.26)*outbound),vec(0.,.41,-1.),other)
                pole = mix(vec(s*(.39+4.25*outbound-.35*inbound),-.01-2.15*outbound,-.87-2.12*outbound+1.00*inbound),vec(s*.42,-.14,-.86),other)
                pole = mix(pole,vec(s*.30,-.46,.65),entering)
            if sled:
                swap1 = step(1.185,1.450,t)
                swap2 = step(2.225,2.474,t)
                a1 = swap1-swap2
                turn = a1 if s>0 else 1-a1
                free = 4*turn*(1-turn)
                # La mano que toma el relevo avanza por fuera de la cuerda.
                lifting = free*(1 if (s>0)==(t<1.9) else 0)
                goal = front[i]-.147*(1-turn)*direction[i]+vec(s*.108*lifting,.067*lifting,0)
                axis = direction[i]
                back = vec(s*.93,-.59,-.1)
                pole = vec(s*1.32,-.79,-.39)
                closed = 1-.76*lifting-.30*(1-turn)
                hold = float(lifting<1e-5)
            f.arm(k,goal,axis,back,pole,closed,clav,hold,step(.008,.18,other) if eight else 0.)
        frames.append(f)
    align_twist(frames)
    if not sled:
        overrides[obj] = dict(translation=grip,rotation=orient)
    base,tracks = track_data(frames,a.ts.round(7).tolist())
    return dict(id=a.id,name=a.name,dur=round(float(a.ts[-1]),7),base=base,tracks=tracks,
                gear=gear(a,overrides),horiz=bool(sled),equip=False,once=bool(sled),
                note=NOTES[kind],source=a.sha),frames

def plane_rope(d):
    y = unit(d)
    z = unit(np.cross(X,y))
    return np.column_stack((np.cross(y,z),y,z))

NOTES = ['Observa los dos cambios de mano al pasar la pesa entre las piernas.',
         'Tres tirones alternos. La reproducción se detiene al llegar el trineo. Pulsa «Reproducir» para repetir.',
         'Sigue la extensión de la cadera y el giro de los codos al recibir la barra.',
         'Usa la vista desde arriba para seguir el recorrido de la pesa alrededor de la cabeza.']
