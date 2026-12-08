// Local adjustment for the right-hand pass: keep the bell coupled to the grip, not to the body.
function bakeFigureEightGrip(model, clip) {
 const root=model.getObjectByName('Pesa_rusa_·_traslación'),w=model.getObjectByName('wristR');
 if(!root||!w) throw new Error('Figure-eight grip nodes are missing');
 const p=clip.tracks.find(k=>k.name===root.name+'.position'),q=clip.tracks.find(k=>k.name===root.name+'.quaternion');
 if(!p||!q) throw new Error('Figure-eight grip tracks are missing');
 const mix=new THREE.AnimationMixer(model),act=mix.clipAction(clip).setLoop(THREE.LoopOnce,1).play();
 function pose(t){act.time= Math.min(t,clip.duration-1e-7);mix.update(0);model.updateMatrixWorld(true)}
 function anchor(phase){
   pose(phase*clip.duration);
   const wq=w.getWorldQuaternion(new THREE.Quaternion()).invert();
   return {p:w.worldToLocal(root.getWorldPosition(new THREE.Vector3())),q:wq.multiply(root.getWorldQuaternion(new THREE.Quaternion()))};
 }
 const from=anchor(.803), to=anchor(.825), time=Array.from(new Set([...p.times,...q.times,...Array.from({length:Math.ceil(clip.duration*240)+1},(_,i)=>Math.min(i/240,clip.duration))])).sort((a,b)=>a-b);
 const ps=p.createInterpolant(),qs=q.createInterpolant(),vals=[],ro=[];const smooth=(v)=>{v=Math.min(1,Math.max(0,v));return v*v*(3-2*v)};
 for(const t of time){
  const f=t/clip.duration, origP=new THREE.Vector3().fromArray(ps.evaluate(t)), origQ=new THREE.Quaternion().fromArray(qs.evaluate(t)).normalize();
  if(f>.787&&f<.849){
   pose(t);
   const u=smooth((f-.803)/.022), a=smooth((f-.787)/.018)*smooth((.849-f)/.030);
   const anchorP=from.p.clone().lerp(to.p,u), anchorQ=from.q.clone().slerp(to.q,u);
   const targetP=root.parent.worldToLocal(w.localToWorld(anchorP));
   const targetQ=root.parent.getWorldQuaternion(new THREE.Quaternion()).invert().multiply(w.getWorldQuaternion(new THREE.Quaternion()).multiply(anchorQ));
   origP.lerp(targetP,a);origQ.slerp(targetQ,a);
  }
  vals.push(...origP.toArray());ro.push(...origQ.toArray());
 }
 mix.stopAllAction();mix.uncacheRoot(model);
 const added=.045;
 const warp=(t)=>t+added*smooth((t/clip.duration-.795)/.040);
 const fixed=clip.tracks.map(t=>t===p?new THREE.VectorKeyframeTrack(t.name,time,vals):t===q?new THREE.QuaternionKeyframeTrack(t.name,time,ro):t.clone());
 // Add roughly one percent of a cycle locally, without modifying the limb poses.
 for(const track of fixed){track.times=track.times.map(warp);}
 return new THREE.AnimationClip(clip.name,clip.duration+added,fixed);
}
// Barbell and hip thrust machine contacts; each mechanism retains its fixed guides or pivots.
function bakeHipBarContact(model,clip) {
  const all=[];model.traverse(x=>all.push(x));
  const pad=all.find(x=>/(?:Barra_olímpica_·_almohadilla_central|Máquina_de_glúteos_·_almohadilla_de_cadera)/.test(x.name));
  const pants=all.filter(x=>x.isSkinnedMesh&&/^Buzo/.test(x.material?.name??''));
  if(!pad?.isMesh||!pants.length)throw new Error('Piezas de empuje de cadera no encontradas');
  const load=pad.parent;
  const machine=pad.name.startsWith('Máquina_de_glúteos');
  const metalRadius=machine?.018:.014;
  const arms=machine?['','001'].map(s=>{
    const get=n=>model.getObjectByName('Máquina_de_glúteos_·_'+n+s);
    const sleeve=get('camisa_del_brazo'), rod=get('vástago'), pivot=get('pivote');
    if(!sleeve?.isMesh||!rod?.isMesh||!pivot?.isMesh)throw Error('Falta un brazo de la máquina');
    const length=x=>{x.geometry.computeBoundingBox();return x.geometry.boundingBox.getSize(new THREE.Vector3()).y;};
    return {sleeve,rod,pivot,sleeveLen:length(sleeve),rodLen:length(rod)};
  }):[];
  const tracks=new Map(arms.flatMap(({sleeve,rod})=>[sleeve,rod]).map(o=>[o,{position:[],quaternion:[],scale:[]}]));
  const rail=all.find(x=>/Smith_·_guía_vertical$/.test(x.name));
  const hands=['L','R'].map(s=>{
    const w=model.getObjectByName('wrist'+s),a=model.getObjectByName('lowerarm01'+s);
    if(!w||!a?.parent?.parent)throw Error('Brazo del empuje no encontrado');
    return {w,a,u:a.parent.parent,hip:model.getObjectByName('upperleg01'+s),shoulder:model.getObjectByName('upperarm01'+s)};
  });
  pad.geometry.computeBoundingBox();
  const box=pad.geometry.boundingBox.clone(),localCenter=box.getCenter(new THREE.Vector3());
  const q=o=>o.getWorldQuaternion(new THREE.Quaternion()),p=o=>o.getWorldPosition(new THREE.Vector3()), v=new THREE.Vector3();
  const mix=new THREE.AnimationMixer(model),act=mix.clipAction(clip).setLoop(THREE.LoopOnce,1);
  act.clampWhenFinished=true;act.play();
  const skin=all.find(x=>x.isSkinnedMesh&&/^Piel uniforme/.test(x.material?.name??''));
  const skinIndex=skin.geometry.attributes.skinIndex, skinWeight=skin.geometry.attributes.skinWeight;
  // Pick a distal contact landmark on either hand in the original middle of the
  // cycle, then measure it in wrist space instead of pinning the bare wrist.
  act.time=clip.duration*.50;mix.update(0);model.updateMatrixWorld(true);
  const axis=pad.localToWorld(localCenter.clone());
  const fingerPoses=new Map();
  for(const item of hands){
    const side=item.w.name.at(-1);
    const finger=(n,k)=>all.find(b=>b.isBone&&b.name.replace(/[^a-zA-Z0-9]/g,'')==='finger'+n+k+side);
    const across=p(finger(2,1)).sub(p(finger(5,1))).normalize();
    const fingerForward=p(finger(3,2)).sub(p(finger(3,1))).normalize();
    const palm=fingerForward.clone().cross(across).normalize();
    const knuckle=p(finger(3,1)),toBar=new THREE.Vector3(knuckle.x,axis.y,axis.z).sub(knuckle).normalize();
    if(palm.dot(toBar)<0)palm.negate();
    for(let j=2;j<=5;j++)for(let k=1;k<=3;k++){
      const b=finger(j,k);if(!b)throw Error('Falta el hueso de un dedo');
      const local=across.clone().applyQuaternion(q(b.parent).invert());
      const dir=(k===3?p(b).sub(p(finger(j,2))):p(finger(j,k+1)).sub(p(b))).normalize();
      const sign=across.clone().cross(dir).dot(palm)>0?1:-1;
      const angle=([.27,.55,.42][k-1])*(j===5?.73:1);
      const dest=new THREE.Quaternion().setFromAxisAngle(local,angle*sign).multiply(b.quaternion).normalize();
      b.quaternion.copy(dest);b.updateWorldMatrix(false,true);
      fingerPoses.set(b,dest);
    }
  }
  for(const item of hands){
    const side=item.w.name.at(-1);
    let best=null,bestScore=Infinity;
    for(let k=0;k<skinIndex.count;k++){
      let weight=0;
      for(let j=0;j<4;j++){
        const bone=skin.skeleton.bones[skinIndex.getComponent(k,j)]?.name;
        if(bone?.startsWith('finger')&&bone.endsWith(side)&&/[23][LR]$/.test(bone))weight+=skinWeight.getComponent(k,j);
      }
      if(weight<.7)continue;
      skin.getVertexPosition(k,v);skin.localToWorld(v);
      if(Math.abs(v.x)<.224||Math.abs(v.x)>.56)continue;
      const score=Math.abs(Math.hypot(v.y-axis.y,v.z-axis.z)-metalRadius);
      if(score<bestScore){bestScore=score;best=v.clone();}
    }
    if(!best)throw Error('No se encontró un dedo de apoyo en la barra');
    item.contact=item.w.worldToLocal(best.clone());
    item.gripX=Math.max(.235,Math.min(.48,Math.abs(best.x)))*Math.sign(best.x);
    const radial=new THREE.Vector3(0,best.y-axis.y,best.z-axis.z).normalize();
    item.radial=radial.multiplyScalar(metalRadius+.001);
  }
  const aim=(j,src,dst)=>{
    const delta=new THREE.Quaternion().setFromUnitVectors(src.normalize(),dst.normalize());
    j.quaternion.copy(q(j.parent).invert().multiply(delta).multiply(q(j))).normalize();
    j.updateWorldMatrix(false,true);
  };
  const t=[],positions=[],rot=new Map([...hands.flatMap(({u,a,w})=>[u,a,w]),...fingerPoses.keys()].map(b=>[b,[]]));
  const count=Math.ceil(clip.duration*30-1e-3);
  for(let k=0;k<=count;k++){
    const time=k===count?clip.duration:k/30;
    act.time=Math.min(clip.duration-1e-6,time);mix.update(0);model.updateMatrixWorld(true);
    t.push(time);
    const hip=p(hands[0].hip).add(p(hands[1].hip)).multiplyScalar(.5);
    const shoulder=p(hands[0].shoulder).add(p(hands[1].shoulder)).multiplyScalar(.5);
    const center=pad.localToWorld(localCenter.clone());
    const size=box.clone().applyMatrix4(pad.matrixWorld).getSize(new THREE.Vector3());
    const radius=Math.max(size.y,size.z)*.5, half=.5*size.x;
    const z=rail?p(rail).z:hip.z+.02*Math.sign(shoulder.z-hip.z);
    let y=-Infinity;
    for(const mesh of pants)for(let i=0;i<mesh.geometry.attributes.position.count;i++){
      mesh.getVertexPosition(i,v);mesh.localToWorld(v);
      const dz=v.z-z;
      if(Math.abs(v.x-center.x)<half&&Math.abs(dz)<radius)y=Math.max(y,v.y+Math.sqrt(radius*radius-dz*dz));
    }
    if(!Number.isFinite(y))throw new Error('No se encontró la superficie de cadera');
    const delta=new THREE.Vector3(0,y+.003-center.y,z-center.z);
    // Keep the source pose intact between frames: WebGL's mixer may skip writing
    // an unchanged property when adjacent keys describe the same pose.
    const originalLoad=load.position.clone();
    const originalRot=[...rot.keys()].map(j=>[j,j.quaternion.clone()]);
    for(const [b,r] of fingerPoses){b.quaternion.copy(r);rot.get(b).push(...r.toArray());}
    model.updateMatrixWorld(true);
    load.position.copy(load.parent.worldToLocal(p(load).add(delta)));
    positions.push(...load.position.toArray());
    if(machine)for(const {sleeve,rod,pivot,sleeveLen,rodLen} of arms){
      const anchor=p(pivot), end=new THREE.Vector3(anchor.x,y+.003,z);
      const toward=end.clone().sub(anchor),dist=toward.length();toward.normalize();
      const sleeveStart=.038,rodStart=Math.max(sleeveStart,dist-rodLen);
      if(dist<.30||sleeveStart+sleeveLen-rodStart<.028)throw Error('Recorrido fuera de la guía telescópica');
      const worldQ=new THREE.Quaternion().setFromUnitVectors(new THREE.Vector3(0,1,0),toward);
      const pack=(o,from,len,stretch)=>{
        const a0=tracks.get(o),worldPos=anchor.clone().addScaledVector(toward,from+len/2);
        a0.position.push(...o.parent.worldToLocal(worldPos).toArray());
        a0.quaternion.push(...q(o.parent).invert().multiply(worldQ).toArray());
        a0.scale.push(o.scale.x,stretch,o.scale.z);
      };
      pack(sleeve,sleeveStart,sleeveLen,1);
      pack(rod,rodStart,dist-rodStart,(dist-rodStart)/rodLen);
    }
    for(const {u,a,w,contact,gripX,radial} of hands){
      const wrist=p(w),elbow=p(a),origin=p(u),keep=q(w);
      const v1=origin.distanceTo(elbow),v2=elbow.distanceTo(wrist);
      const worldContact=w.localToWorld(contact.clone()).sub(wrist);
      const contactTarget=new THREE.Vector3(gripX,y+.003,z).add(radial);
      const direction=contactTarget.sub(worldContact).sub(origin),len=THREE.MathUtils.clamp(direction.length(),Math.abs(v1-v2)+1e-5,v1+v2-1e-5);
      direction.normalize();
      const hint=elbow.clone().sub(origin);hint.addScaledVector(direction,-hint.dot(direction)).normalize();
      const x=(v1*v1-v2*v2+len*len)/(2*len);
      const bend=origin.clone().addScaledVector(direction,x).addScaledVector(hint,Math.sqrt(Math.max(0,v1*v1-x*x)));
      const pin=origin.clone().addScaledVector(direction,len);
      aim(u,elbow.clone().sub(origin),bend.sub(origin));
      const actual=p(a);aim(a,p(w).sub(actual),pin.sub(actual));
      w.quaternion.copy(q(w.parent).invert().multiply(keep)).normalize();
      for(const joint of [u,a,w])rot.get(joint).push(...joint.quaternion.toArray());
    }
  load.position.copy(originalLoad);
    for(const [j,q0] of originalRot)j.quaternion.copy(q0);
    model.updateMatrixWorld(true);
  }
  mix.stopAllAction();mix.uncacheRoot(model);
  const keys=new Set([...rot.keys()].map(b=>b.name+'.quaternion'));keys.add(load.name+'.position');
  for(const o of tracks.keys())for(const name of ['position','quaternion','scale'])keys.add(o.name+'.'+name);
  const outputTracks=clip.tracks.filter(x=>!keys.has(x.name));
  outputTracks.push(new THREE.VectorKeyframeTrack(load.name+'.position',t,positions));
  for(const [b,vals] of rot)outputTracks.push(new THREE.QuaternionKeyframeTrack(b.name+'.quaternion',t,vals));
  for(const [o,value] of tracks)for(const name of ['position','quaternion','scale']){
    const Track=name==='quaternion'?THREE.QuaternionKeyframeTrack:THREE.VectorKeyframeTrack;
    outputTracks.push(new Track(o.name+'.'+name,t,value[name]));
  }
  return new THREE.AnimationClip(clip.name,clip.duration,outputTracks,clip.blendMode);
}

const hipBarContactChoices={"piloto-558-4e32c686f210.json":"Hip thrust con barra y banco","piloto-559-3998119e2fab.json":"Hip thrust con barra y banco · con pausa de dos segundos","piloto-560-43dd36af4eb3.json":"Hip thrust con barra y banco · con retorno de tres segundos","piloto-561-7612e2b7b4d1.json":"Hip thrust en máquina Smith","piloto-562-d5e0c653233c.json":"Hip thrust en máquina Smith · pausa de dos segundos","piloto-563-211eb47a9e5c.json":"Hip thrust en máquina Smith · retorno de tres segundos","piloto-564-e7146931fe3d.json":"Hip thrust en máquina de glúteo","piloto-565-00ea95caffb0.json":"Hip thrust en máquina de glúteo · pausa de dos segundos","piloto-566-bf0ec48e75f0.json":"Hip thrust en máquina de glúteo · retorno de tres segundos"};
// Cut only exact clips to measured phase pairs; interpolate the new boundary samples.
const exactLoopWindows={"piloto-561-7612e2b7b4d1.json":["Hip thrust en máquina Smith",27,261],"piloto-562-d5e0c653233c.json":["Hip thrust en máquina Smith · pausa de dos segundos",27,353],"piloto-563-211eb47a9e5c.json":["Hip thrust en máquina Smith · retorno de tres segundos",26,337],"piloto-613-cea981d4b92b.json":["Subida continua en escaladora de peldaños",21,194],"piloto-614-b7403b46bc4f.json":["Subida continua en escaladora de peldaños · pausa de dos segundos",29,314],"piloto-615-26405f0c8390.json":["Subida continua en escaladora de peldaños · retorno de tres segundos",59,361]};
function cropEquivalentLoop(clip,beginIndex,endIndex){
  const begin=beginIndex/60,end=endIndex/60;
  const tracks=clip.tracks.map(tr=>{
    const n=tr.getValueSize();
    if(!Number.isInteger(n) || n<=0)throw new Error('Pista inválida');
    const evaluator=tr.createInterpolant();
    const ts=[0], vs=[...evaluator.evaluate(begin)];
    for(let j=0;j<tr.times.length;j++){
      const t=tr.times[j];
      if(t<=begin+1e-6||t>=end-1e-6)continue;
      ts.push(t-begin);vs.push(...tr.values.subarray(j*n,(j+1)*n));
    }
    ts.push(end-begin);vs.push(...evaluator.evaluate(end));
    return new tr.constructor(tr.name,ts,vs,tr.getInterpolation());
  });
  return new THREE.AnimationClip(clip.name,end-begin,tracks,clip.blendMode);
}

function bakePullThroughGrip(model, source){
  const lookup=name=>model.getObjectByName(name);
  const handle=lookup('Polea_·_empuñadura');
  const defs=['L','R'].map(side=>{
    const w=lookup('wrist'+side),a=lookup('lowerarm01'+side);
    return {w,a,u:a?.parent?.parent};
  });
  if(!handle || defs.some(({w,a,u})=>!w||!a||!u))throw new Error('Esqueleto de polea inesperado');
  const mix=new THREE.AnimationMixer(model);
  const act=mix.clipAction(source).setLoop(THREE.LoopOnce,1); act.play();
  const q=o=>o.getWorldQuaternion(new THREE.Quaternion());
  const p=o=>o.getWorldPosition(new THREE.Vector3());
  const aim=(joint,src,dst)=>{
    const delta=new THREE.Quaternion().setFromUnitVectors(src.normalize(),dst.normalize());
    joint.quaternion.copy(q(joint.parent).invert().multiply(delta).multiply(q(joint))).normalize();
    joint.updateWorldMatrix(false,true);
  };
  const times=[], updated=new Map(defs.flatMap(({u,a,w})=>[u,a,w]).map(b=>[b,[]]));
  const count=Math.ceil(source.duration*30-0.001);
  for(let i=0;i<=count;i++){
    const t=(i===count)?source.duration:i/30;
    act.time=Math.min(t,source.duration-1e-6);mix.update(0);model.updateMatrixWorld(true);
    times.push(t);
    for(const d of defs){
      const {w,a,u}=d;
      const wrist=p(w),shoulder=p(u),elbow=p(a);
      const local=handle.worldToLocal(wrist.clone());
      if(!d.lock)d.lock={relative:q(handle).invert().multiply(q(w)),point:local.clone()};
      const anchor=d.lock.point.clone();anchor.y=local.y;anchor.x-=.01;
      const wristTarget=handle.localToWorld(anchor);
      const d1=shoulder.distanceTo(elbow),d2=elbow.distanceTo(wrist);
      const dir=wristTarget.sub(shoulder),len=THREE.MathUtils.clamp(dir.length(),Math.abs(d1-d2)+1e-5,d1+d2-1e-5);dir.normalize();
      const hint=elbow.clone().sub(shoulder);hint.addScaledVector(dir,-hint.dot(dir)).normalize();
      const x=(d1*d1-d2*d2+len*len)/(2*len);
      const elbowTarget=shoulder.clone().addScaledVector(dir,x).addScaledVector(hint,Math.sqrt(Math.max(0,d1*d1-x*x)));
      const pin=shoulder.clone().addScaledVector(dir,len);
      aim(u,elbow.clone().sub(shoulder),elbowTarget.sub(shoulder));
      const newElbow=p(a);
      aim(a,p(w).sub(newElbow),pin.sub(newElbow));
      w.quaternion.copy(q(w.parent).invert().multiply(q(handle)).multiply(d.lock.relative)).normalize();
      for(const joint of [u,a,w])updated.get(joint).push(...joint.quaternion.toArray());
    }
  }
  mix.stopAllAction();mix.uncacheRoot(model);
  const names=new Set([...updated.keys()].map(b=>b.name+'.quaternion'));
  const tracks=source.tracks.filter(tr=>!names.has(tr.name));
  for(const [b,keyframes] of updated)tracks.push(new THREE.QuaternionKeyframeTrack(b.name+'.quaternion',times,keyframes));
  return new THREE.AnimationClip(source.name,source.duration,tracks,source.blendMode);
}

import * as THREE from 'three';
import {GLTFLoader} from 'three/addons/loaders/GLTFLoader.js';
import {OrbitControls} from 'three/addons/controls/OrbitControls.js';
import {mergeGeometries} from 'three/addons/utils/BufferGeometryUtils.js';
function addCatalogGym(stage,bounds,finishedLook,framingRadius) {
  const room = new THREE.Group();
  // Keep all backdrop equipment outside the model's own swept framing bounds.
  const farthest=Math.max(Math.abs(bounds.min.x),Math.abs(bounds.min.z),Math.abs(bounds.max.x),Math.abs(bounds.max.z));
  const center=bounds.getCenter(new THREE.Vector3());
  const cameraReach=framingRadius+Math.max(Math.abs(center.x),Math.abs(center.z));
  const baselineSetback=Math.max(0,farthest-2.65);
  // Extra room only for wide views: put the nearest decorative station behind the preset camera.
  const setback=cameraReach>8.5+baselineSetback?Math.max(baselineSetback,cameraReach+0.7-5.6):baselineSetback;
  document.documentElement.dataset.gymWideFraming=String(setback>baselineSetback);

  const shiftWall=(g,i)=>{g.rotation.y=i*Math.PI/2;g.position.set(-Math.sin(g.rotation.y)*setback,0,-Math.cos(g.rotation.y)*setback);};
  const span=23+2*setback;
  const mat = color => new THREE.MeshStandardMaterial({color, roughness:.84});
  const floor = mat(0x28333a), wall = mat(0x38454d), steel = mat(0x52616a);
  const rubber = mat(0x202830), panel = mat(0x445660);
  const lamp = new THREE.MeshBasicMaterial({color:0xa0b5bf});
  const box = (w,h,d,x,y,z,m,parent=room) => {
    const v = new THREE.Mesh(new THREE.BoxGeometry(w,h,d),m);
    v.position.set(x,y,z); parent.add(v); return v;
  };
  box(span,.045,span,0,-.032,0,floor);
  const tile = mat(0x263139);
  for(let x=-8;x<=8;x+=2) for(let z=-8;z<=8;z+=2) {
    if ((x+z)%4===0) box(1.982,.003,1.982,x,-.007,z,tile);
  }
  const equipment=[];
  const station=(parent,name,x,z)=>{
    const g=new THREE.Group();g.name=name;g.position.set(x,0,z);parent.add(g);equipment.push(g);return g;
  };
  const rack=(parent,x,z)=>{
    const a=station(parent,'rack',x,z);
    for(const u of [-1.19,1.19]){
      box(.09,1.05,.54,u,.52,0,steel,a);
      box(.23,.12,.72,u,.07,0,rubber,a);
    }
    for(const y of [.47,.92]){
      box(2.52,.075,.52,0,y-.09,0,steel,a);
      for(let j=0;j<6;j++){
        const x=(j-2.5)*.39;
        cyl(.032,.2,x,y,0,steel,'x',a);
        for(const k of [-1,1])cyl(.076+j*.0053,.078,x+k*.12,y,0,rubber,'x',a);
      }
    }
  };
  for(let i=0;i<4;i++){
    const side=new THREE.Group(); shiftWall(side,i);room.add(side);
    box(21,4.4,.16,0,2.17,-9,wall,side);
    box(21,.15,.19,0,.1,-8.88,steel,side);
    for(const x of [-7.3,-3.65,0,3.65,7.3])box(3.42,1.24,.035,x,1.72,-8.89,panel,side);
  }
  const bronze = mat(0x7a634e), tower = mat(0x354047), alloy=mat(0x82909a);
  const trim=mat(0x6b5948), warm=new THREE.MeshBasicMaterial({color:0xffd9ab});
  const cool=new THREE.MeshBasicMaterial({color:0x97bbc8});
  const pane=mat(0x506575), rope=mat(0x8b9b9f);
  const cyl=(r,h,x,y,z,m,rot,parent=room) => {
    const q=new THREE.Mesh(new THREE.CylinderGeometry(r,r,h,15),m);
    q.position.set(x,y,z); if(rot==='x')q.rotation.z=Math.PI/2;if(rot==='z')q.rotation.x=Math.PI/2;
    parent.add(q);return q;
  };
  const sign=(parent,text,small,x,y,z,w,h) => {
    const cv=document.createElement('canvas');cv.width=512;cv.height=128;
    const c=cv.getContext('2d');c.fillStyle='#28353b';c.fillRect(0,0,512,128);
    c.fillStyle='#c6a57e';c.fillRect(0,8,512,3);c.fillRect(0,118,512,3);
    c.textAlign='center';c.fillStyle='#e8ded0';c.font='600 43px sans-serif';c.fillText(text,256,64);
    c.fillStyle='#b7c5cc';c.font='500 17px sans-serif';c.fillText(small,256,94);
    const map=new THREE.CanvasTexture(cv);map.colorSpace=THREE.SRGBColorSpace;
    const s=new THREE.Mesh(new THREE.PlaneGeometry(w,h),new THREE.MeshBasicMaterial({map}));
    s.position.set(x,y,z);parent.add(s);
  };
  const bench=(p,x,z,angle=0)=>{
    const a=station(p,'banco',x,z);a.rotation.y=angle;
    box(.42,.12,1.14,0,.5,.23,rubber,a);
    const back=box(.45,.13,.82,0,.64,-.48,rubber,a);back.rotation.x=.38;
    box(.08,.37,1.14,0,.28,0,steel,a);
    for(const k of [-.43,.43])box(.77,.085,.16,0,.043,k,steel,a);
  };
  const cage=(p,x,z)=>{
    const a=station(p,'jaula',x,z);
    for(const k of [-.73,.73]) for(const l of [-.61,.61]) {
      box(.085,2.4,.094,k,1.2,l,tower,a);
      box(.38,.11,.28,k,.08,l,steel,a);
      for(let i=0;i<13;i++) box(.033,.035,.007,k,.58+i*.085,l+.051,rubber,a);
    }
    for(const k of [-.73,.73])box(.085,.11,1.31,k,2.35,0,steel,a);
    for(const l of [-.61,.61])box(1.52,.095,.10,0,2.34,l,bronze,a);
    cyl(.026,1.95,0,1.39,.57,alloy,'x',a);
    for(const v of [-1,1]){
      cyl(.219,.081,v*.85,1.39,.57,rubber,'x',a);
      cyl(.187,.046,v*.91,1.39,.57,trim,'x',a);
      cyl(.045,.36,v*.88,.55,-.61,alloy,'x',a);
      cyl(.222,.085,v*1.00,.55,-.61,rubber,'x',a);
    }
    box(1.85,.011,1.9,0,-.003,0,floor,a);
  };
  const cable=(p,x,z)=>{
    const a=station(p,'poleas',x,z);
    for(const k of [-.67,.67]){
      box(.14,2.36,.19,k,1.18,0,steel,a);
      box(.33,1.48,.40,k,.82,-.24,tower,a);
      box(.21,.99,.022,k,.73,-.025,pane,a);
      for(let i=0;i<9;i++) box(.18,.027,.035,k,.31+i*.067,-.006,rubber,a);
      cyl(.011,1.26,k,.71,.13,rope,'y',a);
      cyl(.075,.099,k,1.35,.11,rubber,'x',a);
      cyl(.010,.4,k,1.14,.24,rope,'y',a);
      box(.18,.045,.05,k,.94,.26,alloy,a);
      box(.48,.09,.9,k,.055,0,tower,a);
    }
    box(1.53,.13,.19,0,2.3,0,trim,a);
    box(.36,.085,.15,0,2.22,.04,panel,a);
  };
  for(let i=0;i<4;i++){
    const bg=new THREE.Group();shiftWall(bg,i);room.add(bg);
    for(const x of [-6.2,6.2])for(let j=-6;j<=6;j++){
      box(.035,2.42,.05,x+j*.115,1.3,-8.80,trim,bg);
    }
    for(const x of [-2.1,2.1]){
      box(.10,3.1,.28,x,1.58,-8.76,steel,bg);
      box(.024,1.83,.025,x,1.69,-8.60,i%2?cool:warm,bg);
    }
    box(8,.028,.055,0,2.58,-8.80,i%2?cool:warm,bg);
    if(i===0 || i===2){
      cage(bg,-3.9,-6.55);
      cable(bg,3.55,-6.8);
      sign(bg,'ZONA DE FUERZA','PESO LIBRE  /  POLEAS',0,2.45,-8.78,2.75,.69);
    } else {
      rack(bg,-3.85,-6.95);
      bench(bg,3.4,-6.36,.24);
      sign(bg,'MONARCA FITNESS','FUERZA  /  ENTRENAMIENTO',0,2.22,-8.78,3,.75);
    }
  }
  room.updateMatrixWorld(true);
  const footprints=equipment.map(o=>new THREE.Box3().setFromObject(o,true));
  let clearance=Infinity;
  for(let i=0;i<footprints.length;i++) for(let j=i+1;j<footprints.length;j++){
    const a=footprints[i],b=footprints[j];
    const dx=Math.max(a.min.x-b.max.x,b.min.x-a.max.x,0);
    const dz=Math.max(a.min.z-b.max.z,b.min.z-a.max.z,0);
    clearance=Math.min(clearance,Math.hypot(dx,dz));
  }
  document.documentElement.dataset.gymClearance=clearance.toFixed(3);
  const surface=document.createElement('canvas');
  surface.width=surface.height=96;
  const ctx=surface.getContext('2d');
  const shade=ctx.createRadialGradient(48,48,3,48,48,46);
  shade.addColorStop(0,'rgba(5,11,16,0.48)');shade.addColorStop(.52,'rgba(5,11,16,0.25)');shade.addColorStop(1,'rgba(5,11,16,0)');
  ctx.fillStyle=shade;ctx.fillRect(0,0,96,96);
  const map=new THREE.CanvasTexture(surface);
  const contact=new THREE.Mesh(new THREE.PlaneGeometry(1.42,.94),new THREE.MeshBasicMaterial({map,transparent:true,depthWrite:false,polygonOffset:true,polygonOffsetFactor:-1}));
  contact.rotation.x=-Math.PI/2;contact.position.set(0,-.003,-.05);
  // The small standing contact shadow does not belong under mats, equipment or travelling clips.
  const extent=bounds.getSize(new THREE.Vector3());
  if(extent.y>1.4 && extent.x<1.0 && extent.z<.8 && Math.abs(bounds.min.y)<.09)room.add(contact);
  const materials=new Map();
  room.updateMatrixWorld(true);
  room.traverse(o=>{
    if(!o.isMesh)return;
    const m=o.material;
    if(!materials.has(m))materials.set(m,[]);
    materials.get(m).push(o.geometry.clone().applyMatrix4(o.matrixWorld));
    o.geometry.dispose();
  });
  for(const [m,list] of materials) {
    const merged=mergeGeometries(list,false);
    list.forEach(g=>g.dispose());
    const object=new THREE.Mesh(merged,m);
    if(m===floor||m===tile)object.receiveShadow=true;
    stage.add(object);
  }
  document.documentElement.dataset.gymDrawMeshes=String(materials.size);
  stage.fog = new THREE.Fog(0x26333e,5.0+setback,19+2*setback);
  document.documentElement.dataset.gymBackdrop="on";
}


function polishBody(model) {
  const palette = new Map();
  const garment = /^(Polo|Buzo) · /;
  // Mark only hand/forearm vertices in bind space. Face and hair use the original shading.
  function applyHandFinish(mesh, materials) {
    const j=mesh.geometry.getAttribute('skinIndex'),w=mesh.geometry.getAttribute('skinWeight');
    const position=mesh.geometry.getAttribute('position'),bones=mesh.skeleton?.bones;
    if(!j || !w || !bones || !position)return 0;
    const hand=new Set(bones.map((b,i)=>[/^(finger|wrist|lowerarm)/i.test(b.name),i]).filter(x=>x[0]).map(x=>x[1]));
    const influence=new Float32Array(j.count);let count=0;
    for(let i=0;i<j.count;i++){
      if(position.getY(i)>=.66)continue;
      let factor=0;
      for(let k=0;k<4;k++) if(hand.has(j.getComponent(i,k)))factor+=w.getComponent(i,k);
      influence[i]=Math.min(1,factor);
      if(factor>.1)count++;
    }
    if(!count)return 0;
    mesh.geometry=mesh.geometry.clone();
    mesh.geometry.setAttribute('handDetailWeight',new THREE.BufferAttribute(influence,1));
    const surface=base=>{
      if(!base.isMeshStandardMaterial)return base;
      if(palette.has(base))return palette.get(base);
      const m=base.clone();
      m.customProgramCacheKey=()=>'body-hand-surface-v1';
      m.onBeforeCompile=s=>{
        const varying='varying vec4 handBodySurface;\n';
        s.vertexShader='attribute float handDetailWeight;\n'+varying+s.vertexShader.replace(
          '#include <begin_vertex>','#include <begin_vertex>\nhandBodySurface=vec4(position,handDetailWeight);');
        s.fragmentShader=varying+s.fragmentShader.replace('#include <color_fragment>',
          '#include <color_fragment>\nvec3 handP=handBodySurface.xyz*138.0;\n'+
          'float hm=smoothstep(.25,.84,handBodySurface.w)*(1.0-smoothstep(.54,.66,handBodySurface.y));\n'+
          'float hdetail=1.0-smoothstep(.35,1.70,max(length(dFdx(handP)),length(dFdy(handP))));\n'+
          'float handGrain=sin(handP.x+handP.y*.26)*sin(handP.z-handP.y*1.83);\n'+
          'diffuseColor.rgb*=1.+(handGrain*hdetail*.027-.011)*hm;')
          .replace('#include <roughnessmap_fragment>',
          '#include <roughnessmap_fragment>\nroughnessFactor=mix(roughnessFactor,max(roughnessFactor,.77),hm*.75);');
      };
      palette.set(base,m);return m;
    };
    mesh.material=Array.isArray(mesh.material)?materials.map(surface):surface(mesh.material);
    return count;
  }
  function finish(base) {
    const name=base?.name??'';
    if (!base?.isMeshStandardMaterial || !garment.test(name)) return base;
    if (palette.has(base)) return palette.get(base);
    const m=base.clone(), polo=name.startsWith('Polo'), main=/petróleo|grafito/.test(name);
    m.roughness=main?(polo?.90:.95):.82;m.metalness=0;
    if (main) {
      m.customProgramCacheKey=()=>polo?'body-cotton-v1':'body-knit-v1';
      m.onBeforeCompile=s=>{
        const scale=polo?'296.0':'245.0', amount=polo?'0.037':'0.028';
        s.vertexShader='varying vec3 bodyFabricPosition;\n'+s.vertexShader.replace(
          '#include <begin_vertex>','#include <begin_vertex>\nbodyFabricPosition=position;');
        s.fragmentShader='varying vec3 bodyFabricPosition;\n'+s.fragmentShader.replace('#include <color_fragment>',
          '#include <color_fragment>\nvec3 knit=bodyFabricPosition*'+scale+';\n'+
          'float strands=sin(knit.x+knit.z*.44)*sin(knit.y*.81-knit.z*.33);\n'+
          'float sf=1.0-smoothstep(.42,1.85,max(length(dFdx(knit)),length(dFdy(knit))));\n'+
          'diffuseColor.rgb *= 1.0+strands*sf*'+amount+';')
          .replace('#include <roughnessmap_fragment>',
           '#include <roughnessmap_fragment>\nroughnessFactor=clamp(roughnessFactor+strands*sf*.023,.60,1.0);')
          .replace('#include <normal_fragment_maps>', `#include <normal_fragment_maps>
            vec3 dPdx=dFdx(-vViewPosition), dPdy=dFdy(-vViewPosition);
            vec3 r1=cross(dPdy,normal),r2=cross(normal,dPdx);
            float det=dot(dPdx,r1)*faceDirection;
            float h=strands*sf*.000028;
            if(abs(det)>1e-7) normal=normalize(abs(det)*normal-sign(det)*(dFdx(h)*r1+dFdy(h)*r2));
          `);
      };
    }
    palette.set(base,m);return m;
  }
  const report={garments:0,handVertices:0};
  model.traverse(mesh=>{
    if(!mesh.isSkinnedMesh)return;
    const materials=Array.isArray(mesh.material)?mesh.material:[mesh.material];
    const hasGarment=materials.some(m=>garment.test(m?.name??''));
    const onlySkin=materials.every(m=>/^Piel · |^Piel uniforme · /.test(m?.name??''));
    if(hasGarment){
      report.garments++;
      mesh.material=Array.isArray(mesh.material)?materials.map(finish):finish(mesh.material);
    }else if(onlySkin)report.handVertices+=applyHandFinish(mesh,materials);
  });
  return report;
}

// Exact-clip grip calibration. Never reuse motion or contacts on unverified geometry.
const gripProfiles={"altfloorpress-f24996c19ed0.json":{"Press de suelo alterno":{"L":{"offset":[0,0.01,0.006],"digits":{"1":[2.06,1.91,1.33],"2":[1.94,1.6,1.33],"3":[2,1.85,0.83],"4":[1.56,1.85,1],"5":[0.94,1.66,0.92]}},"R":{"offset":[0,0.01,0.006],"digits":{"1":[2.06,1.91,1.33],"2":[1.94,1.6,1.33],"3":[2,1.85,0.83],"4":[1.56,1.85,1],"5":[0.94,1.66,0.92]}}}},"singlepress-af21ee09d3b2.json":{"Press de suelo unilateral":{"R":{"offset":[0,0.01,0.006],"digits":{"1":[2.06,1.91,1.33],"2":[1.94,1.6,1.33],"3":[2,1.85,0.83],"4":[1.56,1.85,1],"5":[0.94,1.66,0.92]}}}},"althammer-6a363c0627ff.json":{"Curl martillo alterno":{"L":{"digits":{"1":[2.06,1.91,1.33],"2":[1.94,1.6,1.33],"3":[2,1.85,0.83],"4":[1.56,1.85,1],"5":[0.94,1.66,0.92]},"offset":[0,0.01,0.006]},"R":{"digits":{"1":[2.06,1.91,1.33],"2":[1.94,1.6,1.33],"3":[2,1.85,0.83],"4":[1.56,1.85,1],"5":[0.94,1.66,0.92]},"offset":[0,0.01,0.006]}}},"hammer-control18-c959bf9cf493.json":{"Curl martillo con descenso controlado":{"L":{"digits":{"1":[2.06,1.91,1.33],"2":[1.94,1.6,1.33],"3":[2,1.85,0.83],"4":[1.56,1.85,1],"5":[0.94,1.66,0.92]},"offset":[0,0.01,0.006]},"R":{"digits":{"1":[2.06,1.91,1.33],"2":[1.94,1.6,1.33],"3":[2,1.85,0.83],"4":[1.56,1.85,1],"5":[0.94,1.66,0.92]},"offset":[0,0.01,0.006]}}},"home-hammer-cross23-8f8b0e48d43e.json":{"Curl martillo hacia el hombro contrario":{"L":{"digits":{"1":[2.06,1.91,1.33],"2":[1.94,1.6,1.33],"3":[2,1.85,0.83],"4":[1.56,1.85,1],"5":[0.94,1.66,0.92]},"offset":[0,0.01,0.006]},"R":{"digits":{"1":[2.06,1.91,1.33],"2":[1.94,1.6,1.33],"3":[2,1.85,0.83],"4":[1.56,1.85,1],"5":[0.94,1.66,0.92]},"offset":[0,0.01,0.006]}},"Curl martillo hacia el hombro contrario · con pausa de dos segundos":{"L":{"digits":{"1":[2.06,1.91,1.33],"2":[1.94,1.6,1.33],"3":[2,1.85,0.83],"4":[1.56,1.85,1],"5":[0.94,1.66,0.92]},"offset":[0,0.01,0.006]},"R":{"digits":{"1":[2.06,1.91,1.33],"2":[1.94,1.6,1.33],"3":[2,1.85,0.83],"4":[1.56,1.85,1],"5":[0.94,1.66,0.92]},"offset":[0,0.01,0.006]}},"Curl martillo hacia el hombro contrario · con retorno de tres segundos":{"L":{"digits":{"1":[2.06,1.91,1.33],"2":[1.94,1.6,1.33],"3":[2,1.85,0.83],"4":[1.56,1.85,1],"5":[0.94,1.66,0.92]},"offset":[0,0.01,0.006]},"R":{"digits":{"1":[2.06,1.91,1.33],"2":[1.94,1.6,1.33],"3":[2,1.85,0.83],"4":[1.56,1.85,1],"5":[0.94,1.66,0.92]},"offset":[0,0.01,0.006]}}},"bentrow-control18-c32d150d2d32.json":{"Remo bilateral con retorno controlado":{"L":{"digits":{"1":[2.06,1.91,1.33],"2":[1.94,1.66,1.17],"3":[2,1.85,0.83],"4":[1.56,1.85,1],"5":[0.94,1.66,0.92]},"offset":[0,0.01,0.006]},"R":{"digits":{"1":[2.06,1.91,1.33],"2":[1.94,1.6,1.33],"3":[2,1.85,0.83],"4":[1.56,1.85,1],"5":[0.94,1.66,0.92]},"offset":[0,0.01,0.006]}}},"curl-alterno-mancuernas-ef1c18527a5a.json":{"Curl alterno con mancuernas":{"L":{"digits":{"1":[2.06,1.91,1.33],"2":[1.94,1.6,1.33],"3":[2,1.85,0.83],"4":[1.56,1.85,1],"5":[0.94,1.66,0.92]},"offset":[0,0.01,0.006]},"R":{"digits":{"1":[2.06,1.91,1.33],"2":[1.94,1.6,1.33],"3":[2,1.85,0.83],"4":[1.56,1.85,1],"5":[0.94,1.66,0.92]},"offset":[0,0.01,0.006]}}},"curl-biceps-descenso-tres-segundos-37552c834b04.json":{"Curl de bíceps con descenso de tres segundos":{"L":{"digits":{"1":[2.06,1.91,1.33],"2":[1.94,1.6,1.33],"3":[2,1.85,0.83],"4":[1.56,1.85,1],"5":[0.94,1.66,0.92]},"offset":[0,0.01,0.006]},"R":{"digits":{"1":[2.06,1.91,1.33],"2":[1.94,1.6,1.33],"3":[2,1.85,0.83],"4":[1.56,1.85,1],"5":[0.94,1.66,0.92]},"offset":[0,0.01,0.006]}}},"curl-biceps-pausa-descenso-c7e2d6db0fb4.json":{"Curl de bíceps con pausa y descenso controlado":{"L":{"digits":{"1":[2.06,1.91,1.33],"2":[1.94,1.6,1.33],"3":[2,1.85,0.83],"4":[1.56,1.85,1],"5":[0.94,1.66,0.92]},"offset":[0,0.01,0.006]},"R":{"digits":{"1":[2.06,1.91,1.33],"2":[1.94,1.6,1.33],"3":[2,1.85,0.83],"4":[1.56,1.85,1],"5":[0.94,1.66,0.92]},"offset":[0,0.01,0.006]}}},"curl-alterno-sentado-a62d18a3431f.json":{"Curl alterno sentado":{"L":{"digits":{"1":[2.06,1.91,1.33],"2":[1.94,1.66,1.17],"3":[2,1.85,0.83],"4":[1.56,1.85,1],"5":[0.94,1.66,0.92]},"offset":[0,0.01,0.006]},"R":{"digits":{"1":[2.06,1.91,1.33],"2":[1.94,1.6,1.33],"3":[2,1.85,0.83],"4":[1.56,1.85,1],"5":[0.94,1.66,0.92]},"offset":[0,0.01,0.006]}}},"curls-laterales-pausa-40eadf83e2d3.json":{"Curl lateral y curl martillo":{"L":{"digits":{"1":[2.06,1.91,1.33],"2":[1.94,1.6,1.33],"3":[2,1.85,0.83],"4":[1.56,1.85,1],"5":[0.94,1.66,0.92]},"offset":[0,0.01,0.006]},"R":{"digits":{"1":[2.06,1.91,1.33],"2":[1.94,1.6,1.33],"3":[2,1.85,0.83],"4":[1.56,1.85,1],"5":[0.94,1.66,0.92]},"offset":[0,0.01,0.006]}},"Curl de bíceps lateral":{"L":{"digits":{"1":[2.06,1.91,1.33],"2":[1.94,1.6,1.33],"3":[2,1.85,0.83],"4":[1.56,1.85,1],"5":[0.94,1.66,0.92]},"offset":[0,0.01,0.006]},"R":{"digits":{"1":[2.06,1.91,1.33],"2":[1.94,1.6,1.33],"3":[2,1.85,0.83],"4":[1.56,1.85,1],"5":[0.94,1.66,0.92]},"offset":[0,0.01,0.006]}}},"elevacion-frontal-tres-variantes-bbf6ea500432.json":{"Elevación frontal con mancuernas":{"L":{"digits":{"1":[2.06,1.91,1.33],"2":[1.94,1.66,1.17],"3":[2,1.85,0.83],"4":[1.56,1.85,1],"5":[0.94,1.66,0.92]},"offset":[0,0.01,0.006]},"R":{"digits":{"1":[2.06,1.91,1.33],"2":[1.94,1.66,1.17],"3":[2,1.85,0.83],"4":[1.56,1.85,1],"5":[0.94,1.66,0.92]},"offset":[0,0.01,0.006]}},"Elevación frontal con mancuernas · pausa de control":{"L":{"digits":{"1":[2.06,1.91,1.33],"2":[1.94,1.66,1.17],"3":[2,1.85,0.83],"4":[1.56,1.85,1],"5":[0.94,1.66,0.92]},"offset":[0,0.01,0.006]},"R":{"digits":{"1":[2.06,1.91,1.33],"2":[1.94,1.66,1.17],"3":[2,1.85,0.83],"4":[1.56,1.85,1],"5":[0.94,1.66,0.92]},"offset":[0,0.01,0.006]}},"Elevación frontal con mancuernas · retorno lento":{"L":{"digits":{"1":[2.06,1.91,1.33],"2":[1.94,1.66,1.17],"3":[2,1.85,0.83],"4":[1.56,1.85,1],"5":[0.94,1.66,0.92]},"offset":[0,0.01,0.006]},"R":{"digits":{"1":[2.06,1.91,1.33],"2":[1.94,1.66,1.17],"3":[2,1.85,0.83],"4":[1.56,1.85,1],"5":[0.94,1.66,0.92]},"offset":[0,0.01,0.006]}}},"elevacion-lateral-variantes-fe2935c5f6d1.json":{"Elevación lateral ligera":{"L":{"digits":{"1":[2.06,1.91,1.33],"2":[1.94,1.6,1.33],"3":[2,1.85,0.83],"4":[1.56,1.85,1],"5":[0.94,1.66,0.92]},"offset":[0,0.01,0.006]},"R":{"digits":{"1":[2.06,1.91,1.33],"2":[1.94,1.6,1.33],"3":[2,1.85,0.83],"4":[1.56,1.85,1],"5":[0.94,1.66,0.92]},"offset":[0,0.01,0.006]}},"Elevación lateral con pausa y descenso controlado":{"L":{"digits":{"1":[2.06,1.91,1.33],"2":[1.94,1.6,1.33],"3":[2,1.85,0.83],"4":[1.56,1.85,1],"5":[0.94,1.66,0.92]},"offset":[0,0.01,0.006]},"R":{"digits":{"1":[2.06,1.91,1.33],"2":[1.94,1.6,1.33],"3":[2,1.85,0.83],"4":[1.56,1.85,1],"5":[0.94,1.66,0.92]},"offset":[0,0.01,0.006]}},"Elevación lateral ligera · pausa de control":{"L":{"digits":{"1":[2.06,1.91,1.33],"2":[1.94,1.6,1.33],"3":[2,1.85,0.83],"4":[1.56,1.85,1],"5":[0.94,1.66,0.92]},"offset":[0,0.01,0.006]},"R":{"digits":{"1":[2.06,1.91,1.33],"2":[1.94,1.6,1.33],"3":[2,1.85,0.83],"4":[1.56,1.85,1],"5":[0.94,1.66,0.92]},"offset":[0,0.01,0.006]}},"Elevación lateral ligera · retorno lento":{"L":{"digits":{"1":[2.06,1.91,1.33],"2":[1.94,1.6,1.33],"3":[2,1.85,0.83],"4":[1.56,1.85,1],"5":[0.94,1.66,0.92]},"offset":[0,0.01,0.006]},"R":{"digits":{"1":[2.06,1.91,1.33],"2":[1.94,1.6,1.33],"3":[2,1.85,0.83],"4":[1.56,1.85,1],"5":[0.94,1.66,0.92]},"offset":[0,0.01,0.006]}}},"singlelateral-2b719381d6f2.json":{"Elevación lateral unilateral":{"L":{"digits":{"1":[2.06,1.91,1.33],"2":[1.94,1.6,1.33],"3":[2,1.85,0.83],"4":[1.56,1.85,1],"5":[0.94,1.66,0.92]},"offset":[0,0.01,0.006]},"R":{"digits":{"1":[2.06,1.91,1.33],"2":[1.94,1.6,1.33],"3":[2,1.85,0.83],"4":[1.56,1.85,1],"5":[0.94,1.66,0.92]},"offset":[0,0.01,0.006]}}},"elevacion-sentada-variantes-2fbbf1450800.json":{"Elevación lateral sentado":{"L":{"digits":{"1":[2.06,1.91,1.33],"2":[1.94,1.6,1.33],"3":[2,1.85,0.83],"4":[1.56,1.85,1],"5":[0.94,1.66,0.92]},"offset":[0,0.01,0.006]},"R":{"digits":{"1":[2.06,1.91,1.33],"2":[1.94,1.6,1.33],"3":[2,1.85,0.83],"4":[1.56,1.85,1],"5":[0.94,1.66,0.92]},"offset":[0,0.01,0.006]}},"Elevación lateral sentado · pausa de control":{"L":{"digits":{"1":[2.06,1.91,1.33],"2":[1.94,1.6,1.33],"3":[2,1.85,0.83],"4":[1.56,1.85,1],"5":[0.94,1.66,0.92]},"offset":[0,0.01,0.006]},"R":{"digits":{"1":[2.06,1.91,1.33],"2":[1.94,1.6,1.33],"3":[2,1.85,0.83],"4":[1.56,1.85,1],"5":[0.94,1.66,0.92]},"offset":[0,0.01,0.006]}},"Elevación lateral sentado · retorno lento":{"L":{"digits":{"1":[2.06,1.91,1.33],"2":[1.94,1.6,1.33],"3":[2,1.85,0.83],"4":[1.56,1.85,1],"5":[0.94,1.66,0.92]},"offset":[0,0.01,0.006]},"R":{"digits":{"1":[2.06,1.91,1.33],"2":[1.94,1.6,1.33],"3":[2,1.85,0.83],"4":[1.56,1.85,1],"5":[0.94,1.66,0.92]},"offset":[0,0.01,0.006]}}},"elite4120-seal-row-ebcc53b05df8.json":{"Remo Seal con mancuernas":{"L":{"digits":{"1":[2.06,1.91,1.33],"2":[1.94,1.6,1.33],"3":[2,1.85,0.83],"4":[1.56,1.85,1],"5":[0.94,1.66,0.92]},"offset":[0,0.01,0.006]},"R":{"digits":{"1":[2.06,1.91,1.33],"2":[1.94,1.66,1.17],"3":[2,1.85,0.83],"4":[1.56,1.85,1],"5":[0.94,1.66,0.92]},"offset":[0,0.01,0.006]}}},"front-seated-reference-3050e8ca9584.json":{"Elevación frontal con mancuernas sentado en banco":{"L":{"digits":{"1":[2.06,1.91,1.33],"2":[1.94,1.66,1.17],"3":[2,1.85,0.83],"4":[1.56,1.85,1],"5":[0.94,1.66,0.92]},"offset":[0,0.01,0.006]},"R":{"digits":{"1":[2.06,1.91,1.33],"2":[1.94,1.6,1.33],"3":[2,1.85,0.83],"4":[1.56,1.85,1],"5":[0.94,1.66,0.92]},"offset":[0,0.01,0.006]}}},"home-floor-fly23-4fcdb3507168.json":{"Apertura de pecho con mancuernas en suelo":{"L":{"digits":{"1":[2.06,1.91,1.33],"2":[1.94,1.6,1.33],"3":[2,1.85,0.83],"4":[1.56,1.85,1],"5":[0.94,1.66,0.92]},"offset":[0,0.01,0.006]},"R":{"digits":{"1":[2.06,1.91,1.33],"2":[1.94,1.6,1.33],"3":[2,1.85,0.83],"4":[1.56,1.85,1],"5":[0.94,1.66,0.92]},"offset":[0,0.01,0.006]}}},"home-floor-fly23-910042b525db.json":{"Apertura de pecho con mancuernas en suelo · con pausa de dos segundos":{"L":{"digits":{"1":[2.06,1.91,1.33],"2":[1.94,1.6,1.33],"3":[2,1.85,0.83],"4":[1.56,1.85,1],"5":[0.94,1.66,0.92]},"offset":[0,0.01,0.006]},"R":{"digits":{"1":[2.06,1.91,1.33],"2":[1.94,1.6,1.33],"3":[2,1.85,0.83],"4":[1.56,1.85,1],"5":[0.94,1.66,0.92]},"offset":[0,0.01,0.006]}},"Apertura de pecho con mancuernas en suelo · con retorno de tres segundos":{"L":{"digits":{"1":[2.06,1.91,1.33],"2":[1.94,1.6,1.33],"3":[2,1.85,0.83],"4":[1.56,1.85,1],"5":[0.94,1.66,0.92]},"offset":[0,0.01,0.006]},"R":{"digits":{"1":[2.06,1.91,1.33],"2":[1.94,1.6,1.33],"3":[2,1.85,0.83],"4":[1.56,1.85,1],"5":[0.94,1.66,0.92]},"offset":[0,0.01,0.006]}}},"home-renegade-knee23-c14bb64042f1.json":{"Remo en plancha con rodillas apoyadas":{"L":{"digits":{"1":[2.06,1.91,1.33],"2":[1.94,1.6,1.33],"3":[2,1.85,0.83],"4":[1.56,1.85,1],"5":[0.94,1.66,0.92]},"offset":[0,0.01,0.006]},"R":{"digits":{"1":[2.06,1.91,1.33],"2":[1.94,1.6,1.33],"3":[2,1.85,0.83],"4":[1.56,1.85,1],"5":[0.94,1.66,0.92]},"offset":[0,0.01,0.006]}},"Remo en plancha con rodillas apoyadas · con pausa de dos segundos":{"L":{"digits":{"1":[2.06,1.91,1.33],"2":[1.94,1.6,1.33],"3":[2,1.85,0.83],"4":[1.56,1.85,1],"5":[0.94,1.66,0.92]},"offset":[0,0.01,0.006]},"R":{"digits":{"1":[2.06,1.91,1.33],"2":[1.94,1.6,1.33],"3":[2,1.85,0.83],"4":[1.56,1.85,1],"5":[0.94,1.66,0.92]},"offset":[0,0.01,0.006]}},"Remo en plancha con rodillas apoyadas · con retorno de tres segundos":{"L":{"digits":{"1":[2.06,1.91,1.33],"2":[1.94,1.6,1.33],"3":[2,1.85,0.83],"4":[1.56,1.85,1],"5":[0.94,1.66,0.92]},"offset":[0,0.01,0.006]},"R":{"digits":{"1":[2.06,1.91,1.33],"2":[1.94,1.6,1.33],"3":[2,1.85,0.83],"4":[1.56,1.85,1],"5":[0.94,1.66,0.92]},"offset":[0,0.01,0.006]}}},"home-renegade23-bd1ff424b077.json":{"Remo en plancha con mancuerna":{"L":{"digits":{"1":[2.06,1.91,1.33],"2":[1.94,1.6,1.33],"3":[2,1.85,0.83],"4":[1.56,1.85,1],"5":[0.94,1.66,0.92]},"offset":[0,0.01,0.006]},"R":{"digits":{"1":[2.06,1.91,1.33],"2":[1.94,1.6,1.33],"3":[2,1.85,0.83],"4":[1.56,1.85,1],"5":[0.94,1.66,0.92]},"offset":[0,0.01,0.006]}},"Remo en plancha con mancuerna · con pausa de dos segundos":{"L":{"digits":{"1":[2.06,1.91,1.33],"2":[1.94,1.6,1.33],"3":[2,1.85,0.83],"4":[1.56,1.85,1],"5":[0.94,1.66,0.92]},"offset":[0,0.01,0.006]},"R":{"digits":{"1":[2.06,1.91,1.33],"2":[1.94,1.6,1.33],"3":[2,1.85,0.83],"4":[1.56,1.85,1],"5":[0.94,1.66,0.92]},"offset":[0,0.01,0.006]}},"Remo en plancha con mancuerna · con retorno de tres segundos":{"L":{"digits":{"1":[2.06,1.91,1.33],"2":[1.94,1.6,1.33],"3":[2,1.85,0.83],"4":[1.56,1.85,1],"5":[0.94,1.66,0.92]},"offset":[0,0.01,0.006]},"R":{"digits":{"1":[2.06,1.91,1.33],"2":[1.94,1.6,1.33],"3":[2,1.85,0.83],"4":[1.56,1.85,1],"5":[0.94,1.66,0.92]},"offset":[0,0.01,0.006]}}},"inclinefly-b9d95093983c.json":{"Apertura posterior con apoyo en banco":{"L":{"digits":{"1":[2.06,1.91,1.33],"2":[1.94,1.6,1.33],"3":[2,1.85,0.83],"4":[1.56,1.85,1],"5":[0.94,1.66,0.92]},"offset":[0,0.01,0.006]},"R":{"digits":{"1":[2.06,1.91,1.33],"2":[1.94,1.6,1.33],"3":[2,1.85,0.83],"4":[1.56,1.85,1],"5":[0.94,1.66,0.92]},"offset":[0,0.01,0.006]}}},"lyingtricep-b46d0c34379c.json":{"Extensión de tríceps en suelo":{"L":{"digits":{"1":[2.06,1.91,1.33],"2":[1.94,1.66,1.17],"3":[2,1.85,0.83],"4":[1.56,1.85,1],"5":[0.94,1.66,0.92]},"offset":[0,0.01,0.006]},"R":{"digits":{"1":[2.06,1.91,1.33],"2":[1.94,1.6,1.33],"3":[2,1.85,0.83],"4":[1.56,1.85,1],"5":[0.94,1.66,0.92]},"offset":[0,0.01,0.006]}},"Extensión de tríceps en suelo · pausa de control":{"L":{"digits":{"1":[2.06,1.91,1.33],"2":[1.94,1.66,1.17],"3":[2,1.85,0.83],"4":[1.56,1.85,1],"5":[0.94,1.66,0.92]},"offset":[0,0.01,0.006]},"R":{"digits":{"1":[2.06,1.91,1.33],"2":[1.94,1.6,1.33],"3":[2,1.85,0.83],"4":[1.56,1.85,1],"5":[0.94,1.66,0.92]},"offset":[0,0.01,0.006]}},"Extensión de tríceps en suelo · retorno lento":{"L":{"digits":{"1":[2.06,1.91,1.33],"2":[1.94,1.66,1.17],"3":[2,1.85,0.83],"4":[1.56,1.85,1],"5":[0.94,1.66,0.92]},"offset":[0,0.01,0.006]},"R":{"digits":{"1":[2.06,1.91,1.33],"2":[1.94,1.6,1.33],"3":[2,1.85,0.83],"4":[1.56,1.85,1],"5":[0.94,1.66,0.92]},"offset":[0,0.01,0.006]}}},"singletricep-8ac924855dfa.json":{"Extensión de tríceps tumbado unilateral":{"L":{"digits":{"1":[2.06,1.91,1.33],"2":[1.94,1.66,1.17],"3":[2,1.85,0.83],"4":[1.56,1.85,1],"5":[0.94,1.66,0.92]},"offset":[0,0.01,0.006]},"R":{"digits":{"1":[2.06,1.91,1.33],"2":[1.94,1.6,1.33],"3":[2,1.85,0.83],"4":[1.56,1.85,1],"5":[0.94,1.66,0.92]},"offset":[0,0.01,0.006]}}},"mancuernas-0f1c8c1ac4f0.json":{"Curl con mancuernas":{"L":{"digits":{"1":[2.06,1.91,1.33],"2":[1.94,1.66,1.17],"3":[2,1.85,0.83],"4":[1.56,1.85,1],"5":[0.94,1.66,0.92]},"offset":[0,0.01,0.006]},"R":{"digits":{"1":[2.06,1.91,1.33],"2":[1.94,1.6,1.33],"3":[2,1.85,0.83],"4":[1.56,1.85,1],"5":[0.94,1.66,0.92]},"offset":[0,0.01,0.006]}},"Press de hombros con mancuernas":{"L":{"digits":{"1":[2.06,1.91,1.33],"2":[1.94,1.6,1.33],"3":[2,1.85,0.83],"4":[1.56,1.85,1],"5":[0.94,1.66,0.92]},"offset":[0,0.01,0.006]},"R":{"digits":{"1":[2.06,1.91,1.33],"2":[1.94,1.6,1.33],"3":[2,1.85,0.83],"4":[1.56,1.85,1],"5":[0.94,1.66,0.92]},"offset":[0,0.01,0.006]}},"Peso muerto rumano con mancuernas":{"L":{"digits":{"1":[2.06,1.91,1.33],"2":[1.94,1.66,1.17],"3":[2,1.85,0.83],"4":[1.56,1.85,1],"5":[0.94,1.66,0.92]},"offset":[0,0.01,0.006]},"R":{"digits":{"1":[2.06,1.91,1.33],"2":[1.94,1.6,1.33],"3":[2,1.85,0.83],"4":[1.56,1.85,1],"5":[0.94,1.66,0.92]},"offset":[0,0.01,0.006]}}},"mancuernas-tempo-98841d0f1686.json":{"Flexión de bíceps con mancuernas · pausa de control":{"L":{"digits":{"1":[2.06,1.91,1.33],"2":[1.94,1.66,1.17],"3":[2,1.85,0.83],"4":[1.56,1.85,1],"5":[0.94,1.66,0.92]},"offset":[0,0.01,0.006]},"R":{"digits":{"1":[2.06,1.91,1.33],"2":[1.94,1.6,1.33],"3":[2,1.85,0.83],"4":[1.56,1.85,1],"5":[0.94,1.66,0.92]},"offset":[0,0.01,0.006]}},"Flexión de bíceps con mancuernas · retorno lento":{"L":{"digits":{"1":[2.06,1.91,1.33],"2":[1.94,1.66,1.17],"3":[2,1.85,0.83],"4":[1.56,1.85,1],"5":[0.94,1.66,0.92]},"offset":[0,0.01,0.006]},"R":{"digits":{"1":[2.06,1.91,1.33],"2":[1.94,1.6,1.33],"3":[2,1.85,0.83],"4":[1.56,1.85,1],"5":[0.94,1.66,0.92]},"offset":[0,0.01,0.006]}},"Press de hombros con mancuernas · pausa de control":{"L":{"digits":{"1":[2.06,1.91,1.33],"2":[1.94,1.6,1.33],"3":[2,1.85,0.83],"4":[1.56,1.85,1],"5":[0.94,1.66,0.92]},"offset":[0,0.01,0.006]},"R":{"digits":{"1":[2.06,1.91,1.33],"2":[1.94,1.6,1.33],"3":[2,1.85,0.83],"4":[1.56,1.85,1],"5":[0.94,1.66,0.92]},"offset":[0,0.01,0.006]}},"Press de hombros con mancuernas · retorno lento":{"L":{"digits":{"1":[2.06,1.91,1.33],"2":[1.94,1.6,1.33],"3":[2,1.85,0.83],"4":[1.56,1.85,1],"5":[0.94,1.66,0.92]},"offset":[0,0.01,0.006]},"R":{"digits":{"1":[2.06,1.91,1.33],"2":[1.94,1.6,1.33],"3":[2,1.85,0.83],"4":[1.56,1.85,1],"5":[0.94,1.66,0.92]},"offset":[0,0.01,0.006]}},"Peso muerto rumano con mancuernas · pausa de control":{"L":{"digits":{"1":[2.06,1.91,1.33],"2":[1.94,1.66,1.17],"3":[2,1.85,0.83],"4":[1.56,1.85,1],"5":[0.94,1.66,0.92]},"offset":[0,0.01,0.006]},"R":{"digits":{"1":[2.06,1.91,1.33],"2":[1.94,1.6,1.33],"3":[2,1.85,0.83],"4":[1.56,1.85,1],"5":[0.94,1.66,0.92]},"offset":[0,0.01,0.006]}},"Peso muerto rumano con mancuernas · retorno lento":{"L":{"digits":{"1":[2.06,1.91,1.33],"2":[1.94,1.66,1.17],"3":[2,1.85,0.83],"4":[1.56,1.85,1],"5":[0.94,1.66,0.92]},"offset":[0,0.01,0.006]},"R":{"digits":{"1":[2.06,1.91,1.33],"2":[1.94,1.6,1.33],"3":[2,1.85,0.83],"4":[1.56,1.85,1],"5":[0.94,1.66,0.92]},"offset":[0,0.01,0.006]}}},"overheadpress-control18-e789ee066864.json":{"Press de hombros con descenso controlado":{"L":{"digits":{"1":[2.06,1.91,1.33],"2":[1.94,1.6,1.33],"3":[2,1.85,0.83],"4":[1.56,1.85,1],"5":[0.94,1.66,0.92]},"offset":[0,0.01,0.006]},"R":{"digits":{"1":[2.06,1.91,1.33],"2":[1.94,1.6,1.33],"3":[2,1.85,0.83],"4":[1.56,1.85,1],"5":[0.94,1.66,0.92]},"offset":[0,0.01,0.006]}}},"press-hombros-repeticion-y-media-00c8fba14cc2.json":{"Press de hombros de una repetición y media":{"L":{"digits":{"1":[2.06,1.91,1.33],"2":[1.94,1.6,1.33],"3":[2,1.85,0.83],"4":[1.56,1.85,1],"5":[0.94,1.66,0.92]},"offset":[0,0.01,0.006]},"R":{"digits":{"1":[2.06,1.91,1.33],"2":[1.94,1.6,1.33],"3":[2,1.85,0.83],"4":[1.56,1.85,1],"5":[0.94,1.66,0.92]},"offset":[0,0.01,0.006]}}},"muneca-mancuerna-apoyo-94dfffb81355.json":{"Flexión de muñeca con antebrazo apoyado":{"L":{"digits":{"1":[2.06,1.91,1.33],"2":[1.81,1.79,1.08],"3":[1.69,1.91,1.17],"4":[1.69,1.85,1.08],"5":[1.5,1.4,1.08]},"offset":[-0.0004,0.01,0.0064]}},"Extensión de muñeca con antebrazo apoyado":{"L":{"digits":{"1":[2.06,1.91,1.33],"2":[1.81,1.79,1.08],"3":[1.69,1.91,1.17],"4":[1.69,1.85,1.08],"5":[1.5,1.4,1.08]},"offset":[-0.0004,0.01,0.0064]}}},"neutral-control18-97b6df3a4991.json":{"Press neutro con retorno controlado":{"L":{"digits":{"1":[2.06,1.91,1.33],"2":[1.94,1.66,1.17],"3":[2,1.85,0.83],"4":[1.56,1.85,1],"5":[0.94,1.66,0.92]},"offset":[0,0.01,0.006]},"R":{"digits":{"1":[2.06,1.91,1.33],"2":[1.94,1.66,1.17],"3":[2,1.85,0.83],"4":[1.56,1.85,1],"5":[0.94,1.66,0.92]},"offset":[0,0.01,0.006]}}},"press-neutro-tres-variantes-a7a2c5060a7e.json":{"Press de pecho con agarre neutro":{"L":{"digits":{"1":[2.06,1.91,1.33],"2":[1.94,1.66,1.17],"3":[2,1.85,0.83],"4":[1.56,1.85,1],"5":[0.94,1.66,0.92]},"offset":[0,0.01,0.006]},"R":{"digits":{"1":[2.06,1.91,1.33],"2":[1.94,1.66,1.17],"3":[2,1.85,0.83],"4":[1.56,1.85,1],"5":[0.94,1.66,0.92]},"offset":[0,0.01,0.006]}},"Press de pecho con agarre neutro · pausa de control":{"L":{"digits":{"1":[2.06,1.91,1.33],"2":[1.94,1.66,1.17],"3":[2,1.85,0.83],"4":[1.56,1.85,1],"5":[0.94,1.66,0.92]},"offset":[0,0.01,0.006]},"R":{"digits":{"1":[2.06,1.91,1.33],"2":[1.94,1.66,1.17],"3":[2,1.85,0.83],"4":[1.56,1.85,1],"5":[0.94,1.66,0.92]},"offset":[0,0.01,0.006]}},"Press de pecho con agarre neutro · retorno lento":{"L":{"digits":{"1":[2.06,1.91,1.33],"2":[1.94,1.66,1.17],"3":[2,1.85,0.83],"4":[1.56,1.85,1],"5":[0.94,1.66,0.92]},"offset":[0,0.01,0.006]},"R":{"digits":{"1":[2.06,1.91,1.33],"2":[1.94,1.66,1.17],"3":[2,1.85,0.83],"4":[1.56,1.85,1],"5":[0.94,1.66,0.92]},"offset":[0,0.01,0.006]}}},"pau-kickback-e3dcc7f03453.json":{"Patada de tríceps con ambas mancuernas":{"L":{"digits":{"1":[2.06,1.91,1.33],"2":[1.94,1.66,1.17],"3":[2,1.85,0.83],"4":[1.56,1.85,1],"5":[0.94,1.66,0.92]},"offset":[0,0.01,0.006]},"R":{"digits":{"1":[2.06,1.91,1.33],"2":[1.94,1.66,1.17],"3":[2,1.85,0.83],"4":[1.56,1.85,1],"5":[0.94,1.66,0.92]},"offset":[0,0.01,0.006]}}},"pau-raisecombo-58cec37b1d28.json":{"Elevación lateral y frontal":{"L":{"digits":{"1":[2.06,1.91,1.33],"2":[1.94,1.6,1.33],"3":[2,1.85,0.83],"4":[1.56,1.85,1],"5":[0.94,1.66,0.92]},"offset":[0,0.01,0.006]},"R":{"digits":{"1":[2.06,1.91,1.33],"2":[1.94,1.6,1.33],"3":[2,1.85,0.83],"4":[1.56,1.85,1],"5":[0.94,1.66,0.92]},"offset":[0,0.01,0.006]}}},"singlefront-719081ffbf1f.json":{"Elevación frontal unilateral":{"L":{"digits":{"1":[2.06,1.91,1.33],"2":[1.94,1.6,1.33],"3":[2,1.85,0.83],"4":[1.56,1.85,1],"5":[0.94,1.66,0.92]},"offset":[0,0.01,0.006]},"R":{"digits":{"1":[2.06,1.91,1.33],"2":[1.94,1.6,1.33],"3":[2,1.85,0.83],"4":[1.56,1.85,1],"5":[0.94,1.66,0.92]},"offset":[0,0.01,0.006]}}},"pau-standingfly-f9e9ac30d0cf.json":{"Apertura y cierre de pecho de pie con mancuernas":{"L":{"digits":{"1":[2.06,1.91,1.33],"2":[1.94,1.66,1.17],"3":[2,1.85,0.83],"4":[1.56,1.85,1],"5":[0.94,1.66,0.92]},"offset":[0,0.01,0.006]},"R":{"digits":{"1":[2.06,1.91,1.33],"2":[1.94,1.6,1.33],"3":[2,1.85,0.83],"4":[1.56,1.85,1],"5":[0.94,1.66,0.92]},"offset":[0,0.01,0.006]}}},"peso-muerto-mancuernas-laterales-0da83fe9f004.json":{"Peso muerto con mancuernas a los lados":{"L":{"digits":{"1":[2.06,1.91,1.33],"2":[1.94,1.6,1.33],"3":[2,1.85,0.83],"4":[1.56,1.85,1],"5":[0.94,1.66,0.92]},"offset":[0,0.01,0.006]},"R":{"digits":{"1":[2.06,1.91,1.33],"2":[1.94,1.66,1.17],"3":[2,1.85,0.83],"4":[1.56,1.85,1],"5":[0.94,1.66,0.92]},"offset":[0,0.01,0.006]}},"Peso muerto con mancuernas a los lados · pausa de control":{"L":{"digits":{"1":[2.06,1.91,1.33],"2":[1.94,1.6,1.33],"3":[2,1.85,0.83],"4":[1.56,1.85,1],"5":[0.94,1.66,0.92]},"offset":[0,0.01,0.006]},"R":{"digits":{"1":[2.06,1.91,1.33],"2":[1.94,1.66,1.17],"3":[2,1.85,0.83],"4":[1.56,1.85,1],"5":[0.94,1.66,0.92]},"offset":[0,0.01,0.006]}},"Peso muerto con mancuernas a los lados · retorno lento":{"L":{"digits":{"1":[2.06,1.91,1.33],"2":[1.94,1.6,1.33],"3":[2,1.85,0.83],"4":[1.56,1.85,1],"5":[0.94,1.66,0.92]},"offset":[0,0.01,0.006]},"R":{"digits":{"1":[2.06,1.91,1.33],"2":[1.94,1.66,1.17],"3":[2,1.85,0.83],"4":[1.56,1.85,1],"5":[0.94,1.66,0.92]},"offset":[0,0.01,0.006]}}},"peso-muerto-rumano-apoyo-b-0a2b49b08670.json":{"Peso muerto rumano con apoyo en B":{"L":{"digits":{"1":[2.06,1.91,1.33],"2":[1.94,1.6,1.33],"3":[2,1.85,0.83],"4":[1.56,1.85,1],"5":[0.94,1.66,0.92]},"offset":[0,0.01,0.006]},"R":{"digits":{"1":[2.06,1.91,1.33],"2":[1.94,1.6,1.33],"3":[2,1.85,0.83],"4":[1.56,1.85,1],"5":[0.94,1.66,0.92]},"offset":[0,0.01,0.006]}},"Peso muerto rumano con apoyo en B · pausa de dos segundos":{"L":{"digits":{"1":[2.06,1.91,1.33],"2":[1.94,1.6,1.33],"3":[2,1.85,0.83],"4":[1.56,1.85,1],"5":[0.94,1.66,0.92]},"offset":[0,0.01,0.006]},"R":{"digits":{"1":[2.06,1.91,1.33],"2":[1.94,1.6,1.33],"3":[2,1.85,0.83],"4":[1.56,1.85,1],"5":[0.94,1.66,0.92]},"offset":[0,0.01,0.006]}},"Peso muerto rumano con apoyo en B · retorno de tres segundos":{"L":{"digits":{"1":[2.06,1.91,1.33],"2":[1.94,1.6,1.33],"3":[2,1.85,0.83],"4":[1.56,1.85,1],"5":[0.94,1.66,0.92]},"offset":[0,0.01,0.006]},"R":{"digits":{"1":[2.06,1.91,1.33],"2":[1.94,1.6,1.33],"3":[2,1.85,0.83],"4":[1.56,1.85,1],"5":[0.94,1.66,0.92]},"offset":[0,0.01,0.006]}}},"peso-muerto-rumano-carga-unilateral-4eded6570999.json":{"Peso muerto rumano con carga unilateral":{"L":{"digits":{"1":[2.06,1.91,1.33],"2":[1.94,1.66,1.17],"3":[2,1.85,0.83],"4":[1.56,1.85,1],"5":[0.94,1.66,0.92]},"offset":[0,0.01,0.006]}},"Peso muerto rumano con carga unilateral · pausa de dos segundos":{"L":{"digits":{"1":[2.06,1.91,1.33],"2":[1.94,1.66,1.17],"3":[2,1.85,0.83],"4":[1.56,1.85,1],"5":[0.94,1.66,0.92]},"offset":[0,0.01,0.006]}},"Peso muerto rumano con carga unilateral · retorno de tres segundos":{"L":{"digits":{"1":[2.06,1.91,1.33],"2":[1.94,1.66,1.17],"3":[2,1.85,0.83],"4":[1.56,1.85,1],"5":[0.94,1.66,0.92]},"offset":[0,0.01,0.006]}}},"peso-muerto-rumano-descenso-3s-25a2c0899cab.json":{"Peso muerto rumano con descenso de tres segundos":{"L":{"digits":{"1":[2.06,1.91,1.33],"2":[1.94,1.6,1.33],"3":[2,1.85,0.83],"4":[1.56,1.85,1],"5":[0.94,1.66,0.92]},"offset":[0,0.01,0.006]},"R":{"digits":{"1":[2.06,1.91,1.33],"2":[1.94,1.6,1.33],"3":[2,1.85,0.83],"4":[1.56,1.85,1],"5":[0.94,1.66,0.92]},"offset":[0,0.01,0.006]}}},"piloto-364-9060eb4b1800.json":{"Curl Zottman con mancuernas":{"L":{"digits":{"1":[2.06,1.91,1.33],"2":[1.94,1.6,1.33],"3":[2,1.85,0.83],"4":[1.56,1.85,1],"5":[0.94,1.66,0.92]},"offset":[0,0.01,0.006]},"R":{"digits":{"1":[2.06,1.91,1.33],"2":[1.94,1.6,1.33],"3":[2,1.85,0.83],"4":[1.56,1.85,1],"5":[0.94,1.66,0.92]},"offset":[0,0.01,0.006]}}},"piloto-365-5bd27102c682.json":{"Curl Zottman con mancuernas · con pausa de dos segundos":{"L":{"digits":{"1":[2.06,1.91,1.33],"2":[1.94,1.6,1.33],"3":[2,1.85,0.83],"4":[1.56,1.85,1],"5":[0.94,1.66,0.92]},"offset":[0,0.01,0.006]},"R":{"digits":{"1":[2.06,1.91,1.33],"2":[1.94,1.6,1.33],"3":[2,1.85,0.83],"4":[1.56,1.85,1],"5":[0.94,1.66,0.92]},"offset":[0,0.01,0.006]}}},"piloto-366-78df3397ee54.json":{"Curl Zottman con mancuernas · con retorno de tres segundos":{"L":{"digits":{"1":[2.06,1.91,1.33],"2":[1.94,1.6,1.33],"3":[2,1.85,0.83],"4":[1.56,1.85,1],"5":[0.94,1.66,0.92]},"offset":[0,0.01,0.006]},"R":{"digits":{"1":[2.06,1.91,1.33],"2":[1.94,1.6,1.33],"3":[2,1.85,0.83],"4":[1.56,1.85,1],"5":[0.94,1.66,0.92]},"offset":[0,0.01,0.006]}}},"piloto-367-b34b76511fc7.json":{"Flexión de bíceps con agarre prono":{"L":{"digits":{"1":[2.06,1.91,1.33],"2":[1.94,1.6,1.33],"3":[2,1.85,0.83],"4":[1.56,1.85,1],"5":[0.94,1.66,0.92]},"offset":[0,0.01,0.006]},"R":{"digits":{"1":[2.06,1.91,1.33],"2":[1.94,1.66,1.17],"3":[2,1.85,0.83],"4":[1.56,1.85,1],"5":[0.94,1.66,0.92]},"offset":[0,0.01,0.006]}}},"piloto-371-9585c610f40e.json":{"Flexión de bíceps con agarre prono · pausa de control":{"L":{"digits":{"1":[2.06,1.91,1.33],"2":[1.94,1.6,1.33],"3":[2,1.85,0.83],"4":[1.56,1.85,1],"5":[0.94,1.66,0.92]},"offset":[0,0.01,0.006]},"R":{"digits":{"1":[2.06,1.91,1.33],"2":[1.94,1.66,1.17],"3":[2,1.85,0.83],"4":[1.56,1.85,1],"5":[0.94,1.66,0.92]},"offset":[0,0.01,0.006]}}},"piloto-372-37abae83db9a.json":{"Flexión de bíceps con agarre prono · retorno lento":{"L":{"digits":{"1":[2.06,1.91,1.33],"2":[1.94,1.6,1.33],"3":[2,1.85,0.83],"4":[1.56,1.85,1],"5":[0.94,1.66,0.92]},"offset":[0,0.01,0.006]},"R":{"digits":{"1":[2.06,1.91,1.33],"2":[1.94,1.66,1.17],"3":[2,1.85,0.83],"4":[1.56,1.85,1],"5":[0.94,1.66,0.92]},"offset":[0,0.01,0.006]}}},"piloto-368-658d2e93e0b9.json":{"Flexión de bíceps con agarre martillo":{"L":{"digits":{"1":[2.06,1.91,1.33],"2":[1.94,1.6,1.33],"3":[2,1.85,0.83],"4":[1.56,1.85,1],"5":[0.94,1.66,0.92]},"offset":[0,0.01,0.006]},"R":{"digits":{"1":[2.06,1.91,1.33],"2":[1.94,1.6,1.33],"3":[2,1.85,0.83],"4":[1.56,1.85,1],"5":[0.94,1.66,0.92]},"offset":[0,0.01,0.006]}}},"piloto-369-7c28d74cb74a.json":{"Flexión de bíceps con agarre martillo · pausa de control":{"L":{"digits":{"1":[2.06,1.91,1.33],"2":[1.94,1.6,1.33],"3":[2,1.85,0.83],"4":[1.56,1.85,1],"5":[0.94,1.66,0.92]},"offset":[0,0.01,0.006]},"R":{"digits":{"1":[2.06,1.91,1.33],"2":[1.94,1.6,1.33],"3":[2,1.85,0.83],"4":[1.56,1.85,1],"5":[0.94,1.66,0.92]},"offset":[0,0.01,0.006]}}},"piloto-370-9807155e9310.json":{"Flexión de bíceps con agarre martillo · retorno lento":{"L":{"digits":{"1":[2.06,1.91,1.33],"2":[1.94,1.6,1.33],"3":[2,1.85,0.83],"4":[1.56,1.85,1],"5":[0.94,1.66,0.92]},"offset":[0,0.01,0.006]},"R":{"digits":{"1":[2.06,1.91,1.33],"2":[1.94,1.6,1.33],"3":[2,1.85,0.83],"4":[1.56,1.85,1],"5":[0.94,1.66,0.92]},"offset":[0,0.01,0.006]}}},"piloto-376-2d76b8acb1c2.json":{"Sujeción de bíceps a medio recorrido":{"L":{"digits":{"1":[2.06,1.91,1.33],"2":[1.94,1.6,1.33],"3":[2,1.85,0.83],"4":[1.56,1.85,1],"5":[0.94,1.66,0.92]},"offset":[0,0.01,0.006]},"R":{"digits":{"1":[2.06,1.91,1.33],"2":[1.94,1.6,1.33],"3":[2,1.85,0.83],"4":[1.56,1.85,1],"5":[0.94,1.66,0.92]},"offset":[0,0.01,0.006]}}},"piloto-377-a7bc26f302a0.json":{"Sujeción de bíceps a medio recorrido · intervalos breves":{"L":{"digits":{"1":[2.06,1.91,1.33],"2":[1.94,1.6,1.33],"3":[2,1.85,0.83],"4":[1.56,1.85,1],"5":[0.94,1.66,0.92]},"offset":[0,0.01,0.006]},"R":{"digits":{"1":[2.06,1.91,1.33],"2":[1.94,1.6,1.33],"3":[2,1.85,0.83],"4":[1.56,1.85,1],"5":[0.94,1.66,0.92]},"offset":[0,0.01,0.006]}}},"piloto-378-32ae1c6b352d.json":{"Sujeción de bíceps a medio recorrido · ritmo suave":{"L":{"digits":{"1":[2.06,1.91,1.33],"2":[1.94,1.6,1.33],"3":[2,1.85,0.83],"4":[1.56,1.85,1],"5":[0.94,1.66,0.92]},"offset":[0,0.01,0.006]},"R":{"digits":{"1":[2.06,1.91,1.33],"2":[1.94,1.6,1.33],"3":[2,1.85,0.83],"4":[1.56,1.85,1],"5":[0.94,1.66,0.92]},"offset":[0,0.01,0.006]}}},"piloto-373-2a12af1d4572.json":{"Flexión de bíceps sentado":{"L":{"digits":{"1":[2.06,1.91,1.33],"2":[1.94,1.66,1.17],"3":[2,1.85,0.83],"4":[1.56,1.85,1],"5":[0.94,1.66,0.92]},"offset":[0,0.01,0.006]},"R":{"digits":{"1":[2.06,1.91,1.33],"2":[1.94,1.6,1.33],"3":[2,1.85,0.83],"4":[1.56,1.85,1],"5":[0.94,1.66,0.92]},"offset":[0,0.01,0.006]}}},"piloto-374-3c2e90212ad3.json":{"Flexión de bíceps sentado · pausa de control":{"L":{"digits":{"1":[2.06,1.91,1.33],"2":[1.94,1.66,1.17],"3":[2,1.85,0.83],"4":[1.56,1.85,1],"5":[0.94,1.66,0.92]},"offset":[0,0.01,0.006]},"R":{"digits":{"1":[2.06,1.91,1.33],"2":[1.94,1.6,1.33],"3":[2,1.85,0.83],"4":[1.56,1.85,1],"5":[0.94,1.66,0.92]},"offset":[0,0.01,0.006]}}},"piloto-375-cad9cd558ab8.json":{"Flexión de bíceps sentado · retorno lento":{"L":{"digits":{"1":[2.06,1.91,1.33],"2":[1.94,1.66,1.17],"3":[2,1.85,0.83],"4":[1.56,1.85,1],"5":[0.94,1.66,0.92]},"offset":[0,0.01,0.006]},"R":{"digits":{"1":[2.06,1.91,1.33],"2":[1.94,1.6,1.33],"3":[2,1.85,0.83],"4":[1.56,1.85,1],"5":[0.94,1.66,0.92]},"offset":[0,0.01,0.006]}}},"piloto-438-b050315eee46.json":{"Flexión de bíceps con apoyo":{"R":{"digits":{"1":[2.06,1.91,1.33],"2":[1.94,1.6,1.33],"3":[2,1.85,0.83],"4":[1.56,1.85,1],"5":[0.94,1.66,0.92]},"offset":[0,0.01,0.006]}}},"piloto-439-a4b2dc9c501a.json":{"Flexión de bíceps con apoyo · pausa de control":{"R":{"digits":{"1":[2.06,1.91,1.33],"2":[1.94,1.6,1.33],"3":[2,1.85,0.83],"4":[1.56,1.85,1],"5":[0.94,1.66,0.92]},"offset":[0,0.01,0.006]}}},"piloto-440-1221295525d4.json":{"Flexión de bíceps con apoyo · retorno lento":{"R":{"digits":{"1":[2.06,1.91,1.33],"2":[1.94,1.6,1.33],"3":[2,1.85,0.83],"4":[1.56,1.85,1],"5":[0.94,1.66,0.92]},"offset":[0,0.01,0.006]}}},"piloto-447-41f1eac79e46.json":{"Elevación diagonal con mancuerna":{"R":{"digits":{"1":[2.06,1.91,1.33],"2":[1.94,1.66,1.17],"3":[2,1.85,0.83],"4":[1.56,1.85,1],"5":[0.94,1.66,0.92]},"offset":[0,0.01,0.006]}}},"piloto-448-649899fbc1fe.json":{"Press de hombros sentado":{"L":{"digits":{"1":[2.06,1.91,1.33],"2":[1.94,1.6,1.33],"3":[2,1.85,0.83],"4":[1.56,1.85,1],"5":[0.94,1.66,0.92]},"offset":[0,0.01,0.006]},"R":{"digits":{"1":[2.06,1.91,1.33],"2":[1.94,1.66,1.17],"3":[2,1.85,0.83],"4":[1.56,1.85,1],"5":[0.94,1.66,0.92]},"offset":[0,0.01,0.006]}}},"piloto-449-8018088f253f.json":{"Press de hombros sentado · pausa de control":{"L":{"digits":{"1":[2.06,1.91,1.33],"2":[1.94,1.6,1.33],"3":[2,1.85,0.83],"4":[1.56,1.85,1],"5":[0.94,1.66,0.92]},"offset":[0,0.01,0.006]},"R":{"digits":{"1":[2.06,1.91,1.33],"2":[1.94,1.66,1.17],"3":[2,1.85,0.83],"4":[1.56,1.85,1],"5":[0.94,1.66,0.92]},"offset":[0,0.01,0.006]}}},"piloto-450-d3319411e74d.json":{"Press de hombros sentado · retorno lento":{"L":{"digits":{"1":[2.06,1.91,1.33],"2":[1.94,1.6,1.33],"3":[2,1.85,0.83],"4":[1.56,1.85,1],"5":[0.94,1.66,0.92]},"offset":[0,0.01,0.006]},"R":{"digits":{"1":[2.06,1.91,1.33],"2":[1.94,1.66,1.17],"3":[2,1.85,0.83],"4":[1.56,1.85,1],"5":[0.94,1.66,0.92]},"offset":[0,0.01,0.006]}}},"piloto-451-3e9fd2759dc5.json":{"Press alterno sentado":{"L":{"digits":{"1":[2.06,1.91,1.33],"2":[1.94,1.6,1.33],"3":[2,1.85,0.83],"4":[1.56,1.85,1],"5":[0.94,1.66,0.92]},"offset":[0,0.01,0.006]},"R":{"digits":{"1":[2.06,1.91,1.33],"2":[1.94,1.66,1.17],"3":[2,1.85,0.83],"4":[1.56,1.85,1],"5":[0.94,1.66,0.92]},"offset":[0,0.01,0.006]}}},"piloto-452-09bcd167a252.json":{"Press de hombro unilateral":{"L":{"digits":{"1":[2.06,1.91,1.33],"2":[1.94,1.66,1.17],"3":[2,1.85,0.83],"4":[1.56,1.85,1],"5":[0.94,1.66,0.92]},"offset":[0,0.01,0.006]},"R":{"digits":{"1":[2.06,1.91,1.33],"2":[1.94,1.6,1.33],"3":[2,1.85,0.83],"4":[1.56,1.85,1],"5":[0.94,1.66,0.92]},"offset":[0,0.01,0.006]}}},"piloto-454-7b94587a5603.json":{"Push press con mancuernas":{"L":{"digits":{"1":[2.06,1.91,1.33],"2":[1.94,1.66,1.17],"3":[2,1.85,0.83],"4":[1.56,1.85,1],"5":[0.94,1.66,0.92]},"offset":[0,0.01,0.006]},"R":{"digits":{"1":[2.06,1.91,1.33],"2":[1.94,1.6,1.33],"3":[2,1.85,0.83],"4":[1.56,1.85,1],"5":[0.94,1.66,0.92]},"offset":[0,0.01,0.006]}}},"piloto-453-8620cf4f4406.json":{"Press Z sentado en el suelo":{"L":{"digits":{"1":[2.06,1.91,1.33],"2":[1.94,1.66,1.17],"3":[2,1.85,0.83],"4":[1.56,1.85,1],"5":[0.94,1.66,0.92]},"offset":[0,0.01,0.006]},"R":{"digits":{"1":[2.06,1.91,1.33],"2":[1.94,1.66,1.17],"3":[2,1.85,0.83],"4":[1.56,1.85,1],"5":[0.94,1.66,0.92]},"offset":[0,0.01,0.006]}}},"piloto-458-41974397535f.json":{"Cargada de mancuernas hasta los hombros":{"L":{"digits":{"1":[2.06,1.91,1.33],"2":[1.94,1.6,1.33],"3":[2,1.85,0.83],"4":[1.56,1.85,1],"5":[0.94,1.66,0.92]},"offset":[0,0.01,0.006]},"R":{"digits":{"1":[2.06,1.91,1.33],"2":[1.94,1.66,1.17],"3":[2,1.85,0.83],"4":[1.56,1.85,1],"5":[0.94,1.66,0.92]},"offset":[0,0.01,0.006]}}},"piloto-459-a4992edb2821.json":{"Cargada de mancuernas hasta los hombros · con pausa de dos segundos":{"L":{"digits":{"1":[2.06,1.91,1.33],"2":[1.94,1.6,1.33],"3":[2,1.85,0.83],"4":[1.56,1.85,1],"5":[0.94,1.66,0.92]},"offset":[0,0.01,0.006]},"R":{"digits":{"1":[2.06,1.91,1.33],"2":[1.94,1.66,1.17],"3":[2,1.85,0.83],"4":[1.56,1.85,1],"5":[0.94,1.66,0.92]},"offset":[0,0.01,0.006]}}},"piloto-460-365ba1659d66.json":{"Cargada de mancuernas hasta los hombros · con retorno de tres segundos":{"L":{"digits":{"1":[2.06,1.91,1.33],"2":[1.94,1.6,1.33],"3":[2,1.85,0.83],"4":[1.56,1.85,1],"5":[0.94,1.66,0.92]},"offset":[0,0.01,0.006]},"R":{"digits":{"1":[2.06,1.91,1.33],"2":[1.94,1.66,1.17],"3":[2,1.85,0.83],"4":[1.56,1.85,1],"5":[0.94,1.66,0.92]},"offset":[0,0.01,0.006]}}},"piloto-461-af10f03abe8a.json":{"Sentadilla y press con mancuernas":{"L":{"digits":{"1":[2.06,1.91,1.33],"2":[1.94,1.66,1.17],"3":[2,1.85,0.83],"4":[1.56,1.85,1],"5":[0.94,1.66,0.92]},"offset":[0,0.01,0.006]},"R":{"digits":{"1":[2.06,1.91,1.33],"2":[1.94,1.66,1.17],"3":[2,1.85,0.83],"4":[1.56,1.85,1],"5":[0.94,1.66,0.92]},"offset":[0,0.01,0.006]}}},"piloto-462-0849afd71507.json":{"Sentadilla y press con mancuernas · con pausa de dos segundos":{"L":{"digits":{"1":[2.06,1.91,1.33],"2":[1.94,1.66,1.17],"3":[2,1.85,0.83],"4":[1.56,1.85,1],"5":[0.94,1.66,0.92]},"offset":[0,0.01,0.006]},"R":{"digits":{"1":[2.06,1.91,1.33],"2":[1.94,1.66,1.17],"3":[2,1.85,0.83],"4":[1.56,1.85,1],"5":[0.94,1.66,0.92]},"offset":[0,0.01,0.006]}}},"piloto-463-fd26f84d48a9.json":{"Sentadilla y press con mancuernas · con retorno de tres segundos":{"L":{"digits":{"1":[2.06,1.91,1.33],"2":[1.94,1.66,1.17],"3":[2,1.85,0.83],"4":[1.56,1.85,1],"5":[0.94,1.66,0.92]},"offset":[0,0.01,0.006]},"R":{"digits":{"1":[2.06,1.91,1.33],"2":[1.94,1.66,1.17],"3":[2,1.85,0.83],"4":[1.56,1.85,1],"5":[0.94,1.66,0.92]},"offset":[0,0.01,0.006]}}},"piloto-467-249cc17c20c7.json":{"Arrancada unilateral con mancuerna":{"R":{"digits":{"1":[2.06,1.91,1.33],"2":[1.94,1.6,1.33],"3":[2,1.85,0.83],"4":[1.56,1.85,1],"5":[0.94,1.66,0.92]},"offset":[0,0.01,0.006]}}},"press-banca-cuatro-variantes-2b87bc104035.json":{"Press de banca con mancuernas":{"L":{"digits":{"1":[2.06,1.91,1.33],"2":[1.94,1.6,1.33],"3":[2,1.85,0.83],"4":[1.56,1.85,1],"5":[0.94,1.66,0.92]},"offset":[0,0.01,0.006]},"R":{"digits":{"1":[2.06,1.91,1.33],"2":[1.94,1.6,1.33],"3":[2,1.85,0.83],"4":[1.56,1.85,1],"5":[0.94,1.66,0.92]},"offset":[0,0.01,0.006]}},"Press de banca con retorno de tres segundos":{"L":{"digits":{"1":[2.06,1.91,1.33],"2":[1.94,1.6,1.33],"3":[2,1.85,0.83],"4":[1.56,1.85,1],"5":[0.94,1.66,0.92]},"offset":[0,0.01,0.006]},"R":{"digits":{"1":[2.06,1.91,1.33],"2":[1.94,1.6,1.33],"3":[2,1.85,0.83],"4":[1.56,1.85,1],"5":[0.94,1.66,0.92]},"offset":[0,0.01,0.006]}},"Press de banca con mancuernas · pausa de control":{"L":{"digits":{"1":[2.06,1.91,1.33],"2":[1.94,1.6,1.33],"3":[2,1.85,0.83],"4":[1.56,1.85,1],"5":[0.94,1.66,0.92]},"offset":[0,0.01,0.006]},"R":{"digits":{"1":[2.06,1.91,1.33],"2":[1.94,1.6,1.33],"3":[2,1.85,0.83],"4":[1.56,1.85,1],"5":[0.94,1.66,0.92]},"offset":[0,0.01,0.006]}},"Press de banca con mancuernas · retorno lento":{"L":{"digits":{"1":[2.06,1.91,1.33],"2":[1.94,1.6,1.33],"3":[2,1.85,0.83],"4":[1.56,1.85,1],"5":[0.94,1.66,0.92]},"offset":[0,0.01,0.006]},"R":{"digits":{"1":[2.06,1.91,1.33],"2":[1.94,1.6,1.33],"3":[2,1.85,0.83],"4":[1.56,1.85,1],"5":[0.94,1.66,0.92]},"offset":[0,0.01,0.006]}}},"press-control18-58836745eee2.json":{"Press de suelo con retorno de tres segundos":{"L":{"digits":{"1":[2.06,1.91,1.33],"2":[1.94,1.6,1.33],"3":[2,1.85,0.83],"4":[1.56,1.85,1],"5":[0.94,1.66,0.92]},"offset":[0,0.01,0.006]},"R":{"digits":{"1":[2.06,1.91,1.33],"2":[1.94,1.6,1.33],"3":[2,1.85,0.83],"4":[1.56,1.85,1],"5":[0.94,1.66,0.92]},"offset":[0,0.01,0.006]}}},"press-suelo-tres-variantes-78c691c76a82.json":{"Press de pecho en suelo":{"L":{"digits":{"1":[2.06,1.91,1.33],"2":[1.94,1.6,1.33],"3":[2,1.85,0.83],"4":[1.56,1.85,1],"5":[0.94,1.66,0.92]},"offset":[0,0.01,0.006]},"R":{"digits":{"1":[2.06,1.91,1.33],"2":[1.94,1.6,1.33],"3":[2,1.85,0.83],"4":[1.56,1.85,1],"5":[0.94,1.66,0.92]},"offset":[0,0.01,0.006]}},"Press de pecho en suelo · pausa de control":{"L":{"digits":{"1":[2.06,1.91,1.33],"2":[1.94,1.6,1.33],"3":[2,1.85,0.83],"4":[1.56,1.85,1],"5":[0.94,1.66,0.92]},"offset":[0,0.01,0.006]},"R":{"digits":{"1":[2.06,1.91,1.33],"2":[1.94,1.6,1.33],"3":[2,1.85,0.83],"4":[1.56,1.85,1],"5":[0.94,1.66,0.92]},"offset":[0,0.01,0.006]}},"Press de pecho en suelo · retorno lento":{"L":{"digits":{"1":[2.06,1.91,1.33],"2":[1.94,1.6,1.33],"3":[2,1.85,0.83],"4":[1.56,1.85,1],"5":[0.94,1.66,0.92]},"offset":[0,0.01,0.006]},"R":{"digits":{"1":[2.06,1.91,1.33],"2":[1.94,1.6,1.33],"3":[2,1.85,0.83],"4":[1.56,1.85,1],"5":[0.94,1.66,0.92]},"offset":[0,0.01,0.006]}}},"press-cubano-mancuernas-eed94c66dfe9.json":{"Press cubano con mancuernas":{"L":{"digits":{"1":[2.06,1.91,1.33],"2":[1.94,1.66,1.17],"3":[2,1.85,0.83],"4":[1.56,1.85,1],"5":[0.94,1.66,0.92]},"offset":[0,0.01,0.006]},"R":{"digits":{"1":[2.06,1.91,1.33],"2":[1.94,1.6,1.33],"3":[2,1.85,0.83],"4":[1.56,1.85,1],"5":[0.94,1.66,0.92]},"offset":[0,0.01,0.006]}}},"press-inclinado-tres-variantes-54788bd551a1.json":{"Press inclinado con mancuernas":{"L":{"digits":{"1":[2.06,1.91,1.33],"2":[1.94,1.66,1.17],"3":[2,1.85,0.83],"4":[1.56,1.85,1],"5":[0.94,1.66,0.92]},"offset":[0,0.01,0.006]},"R":{"digits":{"1":[2.06,1.91,1.33],"2":[1.94,1.66,1.17],"3":[2,1.85,0.83],"4":[1.56,1.85,1],"5":[0.94,1.66,0.92]},"offset":[0,0.01,0.006]}},"Press inclinado con mancuernas · pausa de control":{"L":{"digits":{"1":[2.06,1.91,1.33],"2":[1.94,1.66,1.17],"3":[2,1.85,0.83],"4":[1.56,1.85,1],"5":[0.94,1.66,0.92]},"offset":[0,0.01,0.006]},"R":{"digits":{"1":[2.06,1.91,1.33],"2":[1.94,1.66,1.17],"3":[2,1.85,0.83],"4":[1.56,1.85,1],"5":[0.94,1.66,0.92]},"offset":[0,0.01,0.006]}},"Press inclinado con mancuernas · retorno lento":{"L":{"digits":{"1":[2.06,1.91,1.33],"2":[1.94,1.66,1.17],"3":[2,1.85,0.83],"4":[1.56,1.85,1],"5":[0.94,1.66,0.92]},"offset":[0,0.01,0.006]},"R":{"digits":{"1":[2.06,1.91,1.33],"2":[1.94,1.66,1.17],"3":[2,1.85,0.83],"4":[1.56,1.85,1],"5":[0.94,1.66,0.92]},"offset":[0,0.01,0.006]}}},"press-juntas-tres-variantes-f3ec02e7c156.json":{"Press de pecho con mancuernas juntas":{"L":{"digits":{"1":[2.06,1.91,1.33],"2":[1.94,1.66,1.17],"3":[2,1.85,0.83],"4":[1.56,1.85,1],"5":[0.94,1.66,0.92]},"offset":[0,0.01,0.006]},"R":{"digits":{"1":[2.06,1.91,1.33],"2":[1.94,1.66,1.17],"3":[2,1.85,0.83],"4":[1.56,1.85,1],"5":[0.94,1.66,0.92]},"offset":[0,0.01,0.006]}},"Press de pecho con mancuernas juntas · pausa de control":{"L":{"digits":{"1":[2.06,1.91,1.33],"2":[1.94,1.66,1.17],"3":[2,1.85,0.83],"4":[1.56,1.85,1],"5":[0.94,1.66,0.92]},"offset":[0,0.01,0.006]},"R":{"digits":{"1":[2.06,1.91,1.33],"2":[1.94,1.66,1.17],"3":[2,1.85,0.83],"4":[1.56,1.85,1],"5":[0.94,1.66,0.92]},"offset":[0,0.01,0.006]}},"Press de pecho con mancuernas juntas · retorno lento":{"L":{"digits":{"1":[2.06,1.91,1.33],"2":[1.94,1.66,1.17],"3":[2,1.85,0.83],"4":[1.56,1.85,1],"5":[0.94,1.66,0.92]},"offset":[0,0.01,0.006]},"R":{"digits":{"1":[2.06,1.91,1.33],"2":[1.94,1.66,1.17],"3":[2,1.85,0.83],"4":[1.56,1.85,1],"5":[0.94,1.66,0.92]},"offset":[0,0.01,0.006]}}},"press-mancuernas-pausa-59bd0ada0049.json":{"Press de hombros alterno":{"L":{"digits":{"1":[2.06,1.91,1.33],"2":[1.94,1.66,1.17],"3":[2,1.85,0.83],"4":[1.56,1.85,1],"5":[0.94,1.66,0.92]},"offset":[0,0.01,0.006]},"R":{"digits":{"1":[2.06,1.91,1.33],"2":[1.94,1.6,1.33],"3":[2,1.85,0.83],"4":[1.56,1.85,1],"5":[0.94,1.66,0.92]},"offset":[0,0.01,0.006]}},"Press Arnold":{"L":{"digits":{"1":[2.06,1.91,1.33],"2":[1.94,1.6,1.33],"3":[2,1.85,0.83],"4":[1.56,1.85,1],"5":[0.94,1.66,0.92]},"offset":[0,0.01,0.006]},"R":{"digits":{"1":[2.06,1.91,1.33],"2":[1.94,1.66,1.17],"3":[2,1.85,0.83],"4":[1.56,1.85,1],"5":[0.94,1.66,0.92]},"offset":[0,0.01,0.006]}},"Press frontal y press lateral":{"L":{"digits":{"1":[2.06,1.91,1.33],"2":[1.94,1.66,1.17],"3":[2,1.85,0.83],"4":[1.56,1.85,1],"5":[0.94,1.66,0.92]},"offset":[0,0.01,0.006]},"R":{"digits":{"1":[2.06,1.91,1.33],"2":[1.94,1.6,1.33],"3":[2,1.85,0.83],"4":[1.56,1.85,1],"5":[0.94,1.66,0.92]},"offset":[0,0.01,0.006]}}},"remo-inclinado-db709f991a93.json":{"Remo inclinado con mancuernas":{"L":{"digits":{"1":[2.06,1.91,1.33],"2":[1.94,1.66,1.17],"3":[2,1.85,0.83],"4":[1.56,1.85,1],"5":[0.94,1.66,0.92]},"offset":[0,0.01,0.006]},"R":{"digits":{"1":[2.06,1.91,1.33],"2":[1.94,1.6,1.33],"3":[2,1.85,0.83],"4":[1.56,1.85,1],"5":[0.94,1.66,0.92]},"offset":[0,0.01,0.006]}}},"remo-tempo-151fd814eccb.json":{"Remo inclinado con mancuernas · pausa de control":{"L":{"digits":{"1":[2.06,1.91,1.33],"2":[1.94,1.66,1.17],"3":[2,1.85,0.83],"4":[1.56,1.85,1],"5":[0.94,1.66,0.92]},"offset":[0,0.01,0.006]},"R":{"digits":{"1":[2.06,1.91,1.33],"2":[1.94,1.6,1.33],"3":[2,1.85,0.83],"4":[1.56,1.85,1],"5":[0.94,1.66,0.92]},"offset":[0,0.01,0.006]}},"Remo inclinado con mancuernas · retorno lento":{"L":{"digits":{"1":[2.06,1.91,1.33],"2":[1.94,1.66,1.17],"3":[2,1.85,0.83],"4":[1.56,1.85,1],"5":[0.94,1.66,0.92]},"offset":[0,0.01,0.006]},"R":{"digits":{"1":[2.06,1.91,1.33],"2":[1.94,1.6,1.33],"3":[2,1.85,0.83],"4":[1.56,1.85,1],"5":[0.94,1.66,0.92]},"offset":[0,0.01,0.006]}}},"reversefly-59d8afffaa11.json":{"Apertura posterior con mancuernas":{"L":{"digits":{"1":[2.06,1.91,1.33],"2":[1.94,1.66,1.17],"3":[2,1.85,0.83],"4":[1.56,1.85,1],"5":[0.94,1.66,0.92]},"offset":[0,0.01,0.006]},"R":{"digits":{"1":[2.06,1.91,1.33],"2":[1.94,1.6,1.33],"3":[2,1.85,0.83],"4":[1.56,1.85,1],"5":[0.94,1.66,0.92]},"offset":[0,0.01,0.006]}},"Apertura posterior con mancuernas · pausa de control":{"L":{"digits":{"1":[2.06,1.91,1.33],"2":[1.94,1.66,1.17],"3":[2,1.85,0.83],"4":[1.56,1.85,1],"5":[0.94,1.66,0.92]},"offset":[0,0.01,0.006]},"R":{"digits":{"1":[2.06,1.91,1.33],"2":[1.94,1.6,1.33],"3":[2,1.85,0.83],"4":[1.56,1.85,1],"5":[0.94,1.66,0.92]},"offset":[0,0.01,0.006]}},"Apertura posterior con mancuernas · retorno lento":{"L":{"digits":{"1":[2.06,1.91,1.33],"2":[1.94,1.66,1.17],"3":[2,1.85,0.83],"4":[1.56,1.85,1],"5":[0.94,1.66,0.92]},"offset":[0,0.01,0.006]},"R":{"digits":{"1":[2.06,1.91,1.33],"2":[1.94,1.6,1.33],"3":[2,1.85,0.83],"4":[1.56,1.85,1],"5":[0.94,1.66,0.92]},"offset":[0,0.01,0.006]}}},"rotacion-cubana-mancuernas-b9613e701f08.json":{"Rotación cubana con mancuernas":{"L":{"digits":{"1":[2.06,1.91,1.33],"2":[1.94,1.6,1.33],"3":[2,1.85,0.83],"4":[1.56,1.85,1],"5":[0.94,1.66,0.92]},"offset":[0,0.01,0.006]},"R":{"digits":{"1":[2.06,1.91,1.33],"2":[1.94,1.66,1.17],"3":[2,1.85,0.83],"4":[1.56,1.85,1],"5":[0.94,1.66,0.92]},"offset":[0,0.01,0.006]}}},"row-fdd40d77f351.json":{"Remo unilateral con mancuerna":{"L":{"digits":{"1":[2.06,1.91,1.33],"2":[1.94,1.6,1.33],"3":[2,1.85,0.83],"4":[1.56,1.85,1],"5":[0.94,1.66,0.92]},"offset":[0,0.01,0.006]}},"Remo unilateral de una repetición y media":{"L":{"digits":{"1":[2.06,1.91,1.33],"2":[1.94,1.6,1.33],"3":[2,1.85,0.83],"4":[1.56,1.85,1],"5":[0.94,1.66,0.92]},"offset":[0,0.01,0.006]}},"Remo unilateral con retorno de tres segundos":{"L":{"digits":{"1":[2.06,1.91,1.33],"2":[1.94,1.6,1.33],"3":[2,1.85,0.83],"4":[1.56,1.85,1],"5":[0.94,1.66,0.92]},"offset":[0,0.01,0.006]}},"Remo unilateral con mancuerna · pausa de control":{"L":{"digits":{"1":[2.06,1.91,1.33],"2":[1.94,1.6,1.33],"3":[2,1.85,0.83],"4":[1.56,1.85,1],"5":[0.94,1.66,0.92]},"offset":[0,0.01,0.006]}},"Remo unilateral con mancuerna · retorno lento":{"L":{"digits":{"1":[2.06,1.91,1.33],"2":[1.94,1.6,1.33],"3":[2,1.85,0.83],"4":[1.56,1.85,1],"5":[0.94,1.66,0.92]},"offset":[0,0.01,0.006]}},"Remo unilateral con pausa junto a la cadera":{"L":{"digits":{"1":[2.06,1.91,1.33],"2":[1.94,1.6,1.33],"3":[2,1.85,0.83],"4":[1.56,1.85,1],"5":[0.94,1.66,0.92]},"offset":[0,0.01,0.006]}}},"seatedfly-8c2f750ce890.json":{"Apertura posterior sentado":{"L":{"digits":{"1":[2.06,1.91,1.33],"2":[1.94,1.6,1.33],"3":[2,1.85,0.83],"4":[1.56,1.85,1],"5":[0.94,1.66,0.92]},"offset":[0,0.01,0.006]},"R":{"digits":{"1":[2.06,1.91,1.33],"2":[1.94,1.6,1.33],"3":[2,1.85,0.83],"4":[1.56,1.85,1],"5":[0.94,1.66,0.92]},"offset":[0,0.01,0.006]}},"Apertura posterior sentado · pausa de control":{"L":{"digits":{"1":[2.06,1.91,1.33],"2":[1.94,1.6,1.33],"3":[2,1.85,0.83],"4":[1.56,1.85,1],"5":[0.94,1.66,0.92]},"offset":[0,0.01,0.006]},"R":{"digits":{"1":[2.06,1.91,1.33],"2":[1.94,1.6,1.33],"3":[2,1.85,0.83],"4":[1.56,1.85,1],"5":[0.94,1.66,0.92]},"offset":[0,0.01,0.006]}},"Apertura posterior sentado · retorno lento":{"L":{"digits":{"1":[2.06,1.91,1.33],"2":[1.94,1.6,1.33],"3":[2,1.85,0.83],"4":[1.56,1.85,1],"5":[0.94,1.66,0.92]},"offset":[0,0.01,0.006]},"R":{"digits":{"1":[2.06,1.91,1.33],"2":[1.94,1.6,1.33],"3":[2,1.85,0.83],"4":[1.56,1.85,1],"5":[0.94,1.66,0.92]},"offset":[0,0.01,0.006]}}},"sentadilla-dividida-mancuernas-9207b7e0e028.json":{"Sentadilla dividida con mancuernas":{"L":{"digits":{"1":[2.06,1.91,1.33],"2":[1.94,1.6,1.33],"3":[2,1.85,0.83],"4":[1.56,1.85,1],"5":[0.94,1.66,0.92]},"offset":[0,0.01,0.006]},"R":{"digits":{"1":[2.06,1.91,1.33],"2":[1.94,1.66,1.17],"3":[2,1.85,0.83],"4":[1.56,1.85,1],"5":[0.94,1.66,0.92]},"offset":[0,0.01,0.006]}},"Sentadilla dividida con mancuernas · pausa de control":{"L":{"digits":{"1":[2.06,1.91,1.33],"2":[1.94,1.6,1.33],"3":[2,1.85,0.83],"4":[1.56,1.85,1],"5":[0.94,1.66,0.92]},"offset":[0,0.01,0.006]},"R":{"digits":{"1":[2.06,1.91,1.33],"2":[1.94,1.66,1.17],"3":[2,1.85,0.83],"4":[1.56,1.85,1],"5":[0.94,1.66,0.92]},"offset":[0,0.01,0.006]}},"Sentadilla dividida con mancuernas · retorno lento":{"L":{"digits":{"1":[2.06,1.91,1.33],"2":[1.94,1.6,1.33],"3":[2,1.85,0.83],"4":[1.56,1.85,1],"5":[0.94,1.66,0.92]},"offset":[0,0.01,0.006]},"R":{"digits":{"1":[2.06,1.91,1.33],"2":[1.94,1.66,1.17],"3":[2,1.85,0.83],"4":[1.56,1.85,1],"5":[0.94,1.66,0.92]},"offset":[0,0.01,0.006]}}},"sentadilla-dividida-pie-elevado-eb5fa87bff57.json":{"Sentadilla dividida con pie delantero en plataforma":{"L":{"digits":{"1":[2.06,1.91,1.33],"2":[1.94,1.6,1.33],"3":[2,1.85,0.83],"4":[1.56,1.85,1],"5":[0.94,1.66,0.92]},"offset":[0,0.01,0.006]},"R":{"digits":{"1":[2.06,1.91,1.33],"2":[1.94,1.66,1.17],"3":[2,1.85,0.83],"4":[1.56,1.85,1],"5":[0.94,1.66,0.92]},"offset":[0,0.01,0.006]}}},"sentadilla-dividida-pie-elevado-ritmos-876cd29d0fd8.json":{"Sentadilla dividida con pie delantero en plataforma · pausa de dos segundos":{"L":{"digits":{"1":[2.06,1.91,1.33],"2":[1.94,1.6,1.33],"3":[2,1.85,0.83],"4":[1.56,1.85,1],"5":[0.94,1.66,0.92]},"offset":[0,0.01,0.006]},"R":{"digits":{"1":[2.06,1.91,1.33],"2":[1.94,1.66,1.17],"3":[2,1.85,0.83],"4":[1.56,1.85,1],"5":[0.94,1.66,0.92]},"offset":[0,0.01,0.006]}},"Sentadilla dividida con pie delantero en plataforma · retorno de tres segundos":{"L":{"digits":{"1":[2.06,1.91,1.33],"2":[1.94,1.6,1.33],"3":[2,1.85,0.83],"4":[1.56,1.85,1],"5":[0.94,1.66,0.92]},"offset":[0,0.01,0.006]},"R":{"digits":{"1":[2.06,1.91,1.33],"2":[1.94,1.66,1.17],"3":[2,1.85,0.83],"4":[1.56,1.85,1],"5":[0.94,1.66,0.92]},"offset":[0,0.01,0.006]}}},"sentadilla-dos-mancuernas-pecho-f5cc03b47da0.json":{"Sentadilla con dos mancuernas al pecho":{"L":{"digits":{"1":[2.06,1.91,1.33],"2":[1.94,1.6,1.33],"3":[2,1.85,0.83],"4":[1.56,1.85,1],"5":[0.94,1.66,0.92]},"offset":[0,0.01,0.006]},"R":{"digits":{"1":[2.06,1.91,1.33],"2":[1.94,1.6,1.33],"3":[2,1.85,0.83],"4":[1.56,1.85,1],"5":[0.94,1.66,0.92]},"offset":[0,0.01,0.006]}},"Sentadilla con dos mancuernas al pecho · pausa de control":{"L":{"digits":{"1":[2.06,1.91,1.33],"2":[1.94,1.6,1.33],"3":[2,1.85,0.83],"4":[1.56,1.85,1],"5":[0.94,1.66,0.92]},"offset":[0,0.01,0.006]},"R":{"digits":{"1":[2.06,1.91,1.33],"2":[1.94,1.6,1.33],"3":[2,1.85,0.83],"4":[1.56,1.85,1],"5":[0.94,1.66,0.92]},"offset":[0,0.01,0.006]}},"Sentadilla con dos mancuernas al pecho · retorno lento":{"L":{"digits":{"1":[2.06,1.91,1.33],"2":[1.94,1.6,1.33],"3":[2,1.85,0.83],"4":[1.56,1.85,1],"5":[0.94,1.66,0.92]},"offset":[0,0.01,0.006]},"R":{"digits":{"1":[2.06,1.91,1.33],"2":[1.94,1.6,1.33],"3":[2,1.85,0.83],"4":[1.56,1.85,1],"5":[0.94,1.66,0.92]},"offset":[0,0.01,0.006]}}},"talones-con-mancuernas-1ec8d706cbfa.json":{"Talones con mancuernas":{"L":{"digits":{"1":[2.06,1.91,1.33],"2":[1.94,1.6,1.33],"3":[2,1.85,0.83],"4":[1.56,1.85,1],"5":[0.94,1.66,0.92]},"offset":[0,0.01,0.006]},"R":{"digits":{"1":[2.06,1.91,1.33],"2":[1.94,1.6,1.33],"3":[2,1.85,0.83],"4":[1.56,1.85,1],"5":[0.94,1.66,0.92]},"offset":[0,0.01,0.006]}},"Talones con mancuernas · pausa de control":{"L":{"digits":{"1":[2.06,1.91,1.33],"2":[1.94,1.6,1.33],"3":[2,1.85,0.83],"4":[1.56,1.85,1],"5":[0.94,1.66,0.92]},"offset":[0,0.01,0.006]},"R":{"digits":{"1":[2.06,1.91,1.33],"2":[1.94,1.6,1.33],"3":[2,1.85,0.83],"4":[1.56,1.85,1],"5":[0.94,1.66,0.92]},"offset":[0,0.01,0.006]}},"Talones con mancuernas · retorno lento":{"L":{"digits":{"1":[2.06,1.91,1.33],"2":[1.94,1.6,1.33],"3":[2,1.85,0.83],"4":[1.56,1.85,1],"5":[0.94,1.66,0.92]},"offset":[0,0.01,0.006]},"R":{"digits":{"1":[2.06,1.91,1.33],"2":[1.94,1.6,1.33],"3":[2,1.85,0.83],"4":[1.56,1.85,1],"5":[0.94,1.66,0.92]},"offset":[0,0.01,0.006]}}},"tricep-7fe2979d0306.json":{"Extensión de tríceps inclinada":{"L":{"digits":{"1":[2.06,1.91,1.33],"2":[1.94,1.6,1.33],"3":[2,1.85,0.83],"4":[1.56,1.85,1],"5":[0.94,1.66,0.92]},"offset":[0,0.01,0.006]}},"Extensión de tríceps inclinada · pausa de control":{"L":{"digits":{"1":[2.06,1.91,1.33],"2":[1.94,1.6,1.33],"3":[2,1.85,0.83],"4":[1.56,1.85,1],"5":[0.94,1.66,0.92]},"offset":[0,0.01,0.006]}},"Extensión de tríceps inclinada · retorno lento":{"L":{"digits":{"1":[2.06,1.91,1.33],"2":[1.94,1.6,1.33],"3":[2,1.85,0.83],"4":[1.56,1.85,1],"5":[0.94,1.66,0.92]},"offset":[0,0.01,0.006]}}},"zancada-frontal-mancuernas-5f54ef75b282.json":{"Zancada al frente con mancuernas":{"L":{"digits":{"1":[2.06,1.91,1.33],"2":[1.94,1.6,1.33],"3":[2,1.85,0.83],"4":[1.56,1.85,1],"5":[0.94,1.66,0.92]},"offset":[0,0.01,0.006]},"R":{"digits":{"1":[2.06,1.91,1.33],"2":[1.94,1.6,1.33],"3":[2,1.85,0.83],"4":[1.56,1.85,1],"5":[0.94,1.66,0.92]},"offset":[0,0.01,0.006]}},"Zancada al frente con mancuernas · retorno de tres segundos":{"L":{"digits":{"1":[2.06,1.91,1.33],"2":[1.94,1.6,1.33],"3":[2,1.85,0.83],"4":[1.56,1.85,1],"5":[0.94,1.66,0.92]},"offset":[0,0.01,0.006]},"R":{"digits":{"1":[2.06,1.91,1.33],"2":[1.94,1.6,1.33],"3":[2,1.85,0.83],"4":[1.56,1.85,1],"5":[0.94,1.66,0.92]},"offset":[0,0.01,0.006]}},"Zancada al frente con mancuernas · pausa de dos segundos":{"L":{"digits":{"1":[2.06,1.91,1.33],"2":[1.94,1.66,1.17],"3":[2,1.85,0.83],"4":[1.56,1.85,1],"5":[0.94,1.66,0.92]},"offset":[0,0.01,0.006]},"R":{"digits":{"1":[2.06,1.91,1.33],"2":[1.94,1.6,1.33],"3":[2,1.85,0.83],"4":[1.56,1.85,1],"5":[0.94,1.66,0.92]},"offset":[0,0.01,0.006]}}},"zancada-posterior-carga-asimetrica-9ba96dc5d23b.json":{"Zancada atrás con mancuerna en un lado":{"L":{"digits":{"1":[2.06,1.91,1.33],"2":[1.94,1.6,1.33],"3":[2,1.85,0.83],"4":[1.56,1.85,1],"5":[0.94,1.66,0.92]},"offset":[0,0.01,0.006]}},"Zancada atrás con mancuerna en un lado · retorno de tres segundos":{"L":{"digits":{"1":[2.06,1.91,1.33],"2":[1.94,1.6,1.33],"3":[2,1.85,0.83],"4":[1.56,1.85,1],"5":[0.94,1.66,0.92]},"offset":[0,0.01,0.006]}},"Zancada atrás con mancuerna en un lado · pausa de dos segundos":{"L":{"digits":{"1":[2.06,1.91,1.33],"2":[1.94,1.6,1.33],"3":[2,1.85,0.83],"4":[1.56,1.85,1],"5":[0.94,1.66,0.92]},"offset":[0,0.01,0.006]}}},"zancada-posterior-dos-mancuernas-7bc75eefd5f9.json":{"Zancada hacia atrás con mancuernas":{"L":{"digits":{"1":[2.06,1.91,1.33],"2":[1.94,1.6,1.33],"3":[2,1.85,0.83],"4":[1.56,1.85,1],"5":[0.94,1.66,0.92]},"offset":[0,0.01,0.006]},"R":{"digits":{"1":[2.06,1.91,1.33],"2":[1.94,1.6,1.33],"3":[2,1.85,0.83],"4":[1.56,1.85,1],"5":[0.94,1.66,0.92]},"offset":[0,0.01,0.006]}},"Zancada hacia atrás con mancuernas · retorno lento":{"L":{"digits":{"1":[2.06,1.91,1.33],"2":[1.94,1.6,1.33],"3":[2,1.85,0.83],"4":[1.56,1.85,1],"5":[0.94,1.66,0.92]},"offset":[0,0.01,0.006]},"R":{"digits":{"1":[2.06,1.91,1.33],"2":[1.94,1.6,1.33],"3":[2,1.85,0.83],"4":[1.56,1.85,1],"5":[0.94,1.66,0.92]},"offset":[0,0.01,0.006]}},"Zancada hacia atrás con mancuernas · pausa de control":{"L":{"digits":{"1":[2.06,1.91,1.33],"2":[1.94,1.6,1.33],"3":[2,1.85,0.83],"4":[1.56,1.85,1],"5":[0.94,1.66,0.92]},"offset":[0,0.01,0.006]},"R":{"digits":{"1":[2.06,1.91,1.33],"2":[1.94,1.6,1.33],"3":[2,1.85,0.83],"4":[1.56,1.85,1],"5":[0.94,1.66,0.92]},"offset":[0,0.01,0.006]}}},"zancada-lateral-mancuernas-d28bd58f3df5.json":{"Zancada lateral con mancuernas":{"L":{"digits":{"1":[2.06,1.91,1.33],"2":[1.94,1.66,1.17],"3":[2,1.85,0.83],"4":[1.56,1.85,1],"5":[0.94,1.66,0.92]},"offset":[0,0.01,0.006]},"R":{"digits":{"1":[2.06,1.91,1.33],"2":[1.94,1.66,1.17],"3":[2,1.85,0.83],"4":[1.56,1.85,1],"5":[0.94,1.66,0.92]},"offset":[0,0.01,0.006]}}},"zancada-mancuernas-rack-ed76b7fb5080.json":{"Zancada con mancuernas en posición frontal":{"L":{"digits":{"1":[2.06,1.91,1.33],"2":[1.94,1.6,1.33],"3":[2,1.85,0.83],"4":[1.56,1.85,1],"5":[0.94,1.66,0.92]},"offset":[0,0.01,0.006]},"R":{"digits":{"1":[2.06,1.91,1.33],"2":[1.94,1.6,1.33],"3":[2,1.85,0.83],"4":[1.56,1.85,1],"5":[0.94,1.66,0.92]},"offset":[0,0.01,0.006]}},"Zancada con mancuernas en posición frontal · con pausa de dos segundos":{"L":{"digits":{"1":[2.06,1.91,1.33],"2":[1.94,1.6,1.33],"3":[2,1.85,0.83],"4":[1.56,1.85,1],"5":[0.94,1.66,0.92]},"offset":[0,0.01,0.006]},"R":{"digits":{"1":[2.06,1.91,1.33],"2":[1.94,1.6,1.33],"3":[2,1.85,0.83],"4":[1.56,1.85,1],"5":[0.94,1.66,0.92]},"offset":[0,0.01,0.006]}},"Zancada con mancuernas en posición frontal · con retorno de tres segundos":{"L":{"digits":{"1":[2.06,1.91,1.33],"2":[1.94,1.6,1.33],"3":[2,1.85,0.83],"4":[1.56,1.85,1],"5":[0.94,1.66,0.92]},"offset":[0,0.01,0.006]},"R":{"digits":{"1":[2.06,1.91,1.33],"2":[1.94,1.66,1.17],"3":[2,1.85,0.83],"4":[1.56,1.85,1],"5":[0.94,1.66,0.92]},"offset":[0,0.01,0.006]}}}};
function calibratedGrip(model,profile) {
  const nodes=[];model.traverse(o=>nodes.push(o));
  const skin=nodes.find(o=>o.isSkinnedMesh && /^Piel uniforme/.test(o.material?.name??''));
  if(!skin)return null;
  const canonical=n=>n.normalize('NFD').toLowerCase().replace(/[^a-z0-9]/g,'');
  const inv=skin.skeleton.boneInverses,bones=skin.skeleton.bones;
  const corrections=[];
  for(const [side,info] of Object.entries(profile)){
    const lookup=n=>bones.findIndex(o=>canonical(o.name)===canonical(n+'.'+side));
    const ids=['wrist','finger3-1','finger2-1','finger5-1'].map(lookup);
    if(ids.some(x=>x<0))continue;
    const prop=nodes.find(o=>canonical(o.name)==='mancuerna'+(side==='L'?'izquierda':'derecha'));
    const metal=prop?.children.find(o=>o.isSkinnedMesh&&/acero cepillado/.test(o.material?.name??''));
    if(!metal)continue;
    const [w,mid,l,r]=ids.map(i=>new THREE.Vector3().setFromMatrixPosition(inv[i].clone().invert()));
    const fore=mid.clone().sub(w).normalize(),across=l.clone().sub(r);
    across.addScaledVector(fore,-across.dot(fore)).normalize();
    const palm=fore.clone().cross(across).normalize();
    const center=new THREE.Vector3(),pos=metal.geometry.attributes.position,v=new THREE.Vector3();
    for(let i=0;i<pos.count;i++)center.add(v.fromBufferAttribute(pos,i));center.divideScalar(pos.count);
    if(center.sub(w).dot(palm)<0)palm.negate();
    const shift=fore.multiplyScalar(info.offset[0]).addScaledVector(palm,info.offset[1]).addScaledVector(across,info.offset[2]);
    for(const item of prop.children)if(item.isSkinnedMesh){
      // Static culling bounds can hide the dumbbell when the animated wrist
      // moves away from the first pose on an orbit or in a close view.
      item.frustumCulled=false;
      item.geometry=item.geometry.clone();const p=item.geometry.attributes.position;
      for(let k=0;k<p.count;k++)p.setXYZ(k,p.getX(k)+shift.x,p.getY(k)+shift.y,p.getZ(k)+shift.z);
      p.needsUpdate=true;item.geometry.computeBoundingBox();item.geometry.computeBoundingSphere();
      item.boundingBox=null;item.boundingSphere=null;
    }
    for(const [finger,z] of Object.entries(info.digits))for(let j=0;j<z.length;j++){
      const i=lookup('finger'+finger+'-'+(j+1));if(i<0)continue;
      const bone=bones[i],parent=bones.indexOf(bone.parent);if(parent<0)continue;
      const local=inv[parent].clone().multiply(inv[i].clone().invert());
      const target=new THREE.Quaternion().setFromRotationMatrix(local).normalize().slerp(bone.quaternion,z[j]).normalize();
      corrections.push([bone,target]);
    }
  }
  return corrections.length?()=>{for(const [b,q] of corrections)b.quaternion.copy(q);}:null;
}

// Corrección local de la trayectoria inferior. La mancuerna se conserva en la mano.
function classicCurlClearance(model) {
  const arms = [];
  const key = n => n.replace(/[^a-zA-Z0-9]/g, '');
  const bones = new Map();
  model.traverse(n => { if (n.isBone) bones.set(key(n.name), n); });
  for (const [side, sign] of [['L', 1], ['R', -1]]) {
    const upper = bones.get('upperarm01' + side), wrist = bones.get('wrist' + side), elbow = bones.get('lowerarm01' + side);
    if (!upper?.parent || !wrist || !elbow) continue;
    const inverseParent = upper.parent.getWorldQuaternion(new THREE.Quaternion()).invert();
    const axis = new THREE.Vector3(0, 0, sign).applyQuaternion(inverseParent).normalize();
    arms.push({upper,wrist,elbow,axis,neutral:upper.quaternion.clone()});
  }
  if(arms.length!==2)return null;
  const pivot = new THREE.Quaternion(), wrist = new THREE.Vector3(), elbow = new THREE.Vector3();
  return () => {
    for (const a of arms) a.upper.quaternion.copy(a.neutral);
    model.updateMatrixWorld(true);
    for (const a of arms) {
      a.wrist.getWorldPosition(wrist); a.elbow.getWorldPosition(elbow);
      const armDrop = elbow.y - wrist.y;
      const weight = THREE.MathUtils.smoothstep(armDrop, .10, .222);
      a.upper.quaternion.premultiply(pivot.setFromAxisAngle(a.axis, weight * .20)).normalize();
    }
  };
}

// Parámetros medidos en la malla vestida, por archivo y clip exactos.
const testedLegClearance={"mancuernas-0f1c8c1ac4f0.json":{"Peso muerto rumano con mancuernas":{"side":0,"front":0.08,"fade":[-0.22,0.015],"reverse":true}},"mancuernas-tempo-98841d0f1686.json":{"Peso muerto rumano con mancuernas · pausa de control":{"side":0,"front":0.08,"fade":[-0.22,0.015],"reverse":true},"Peso muerto rumano con mancuernas · retorno lento":{"side":0,"front":0.08,"fade":[-0.22,0.015],"reverse":true}},"remo-tempo-151fd814eccb.json":{"Remo inclinado con mancuernas · pausa de control":{"side":0.15,"front":0,"fade":[-0.38,-0.19],"reverse":true},"Remo inclinado con mancuernas · retorno lento":{"side":0.15,"front":0,"fade":[-0.38,-0.19],"reverse":true}},"remo-inclinado-db709f991a93.json":{"Remo inclinado con mancuernas":{"side":0.15,"front":0,"fade":[-0.38,-0.19],"reverse":true}},"elevacion-lateral-variantes-fe2935c5f6d1.json":{"Elevación lateral con pausa y descenso controlado":{"side":0.2,"front":0,"fade":[-0.1,0.14]},"Elevación lateral ligera":{"side":0.2,"front":0,"fade":[-0.1,0.14]},"Elevación lateral ligera · pausa de control":{"side":0.2,"front":0,"fade":[-0.1,0.14]},"Elevación lateral ligera · retorno lento":{"side":0.2,"front":0,"fade":[-0.1,0.14]}},"singlelateral-2b719381d6f2.json":{"Elevación lateral unilateral":{"side":0.2,"front":0,"fade":[-0.1,0.14]}},"elevacion-sentada-variantes-2fbbf1450800.json":{"Elevación lateral sentado":{"side":0.1,"front":0,"fade":[-0.1,0.14]},"Elevación lateral sentado · pausa de control":{"side":0.1,"front":0,"fade":[-0.1,0.14]},"Elevación lateral sentado · retorno lento":{"side":0.1,"front":0,"fade":[-0.1,0.14]}},"curls-laterales-pausa-40eadf83e2d3.json":{"Curl lateral y curl martillo":{"side":0.14,"front":0,"fade":[0.065,0.18]}}};
function bindLegClearance(model,clip,settings) {
  const key=n=>n.replace(/[^a-zA-Z0-9]/g,'');
  const bones=new Map();
  model.traverse(n=>{ if(n.isBone)bones.set(key(n.name),n); });
  const arms=[];
  for(const [side,sign] of [['L',1],['R',-1]]){
    const upper=bones.get('upperarm01'+side),wrist=bones.get('wrist'+side),hip=bones.get('upperleg01'+side);
    if(!upper?.parent||!wrist||!hip)continue;
    const track=clip.tracks.find(t=>t.name.endsWith('.quaternion')&&key(t.name.slice(0,-11))===key(upper.name));
    if(track) arms.push({upper,wrist,hip,track:track.createInterpolant(),sign});
  }
  if(!arms.length)return null;
  const wrist=new THREE.Vector3(),hip=new THREE.Vector3(),inv=new THREE.Quaternion();
  const x=new THREE.Vector3(),z=new THREE.Vector3(),offset=new THREE.Quaternion(),temp=new THREE.Quaternion();
  return time=>{
    const originalX=model.scale.x;
    model.scale.x=Math.abs(originalX);
    for(const a of arms)a.upper.quaternion.fromArray(a.track.evaluate(time));
    model.updateMatrixWorld(true);
    for(const a of arms){
      a.wrist.getWorldPosition(wrist);a.hip.getWorldPosition(hip);
      let w=1-THREE.MathUtils.smoothstep(wrist.y-hip.y,...settings.fade);
      if(settings.reverse)w=1-w;
      a.upper.parent.getWorldQuaternion(inv).invert();
      x.set(-1,0,0).applyQuaternion(inv).normalize();
      z.set(0,0,a.sign).applyQuaternion(inv).normalize();
      offset.setFromAxisAngle(z,settings.side*w);
      temp.setFromAxisAngle(x,settings.front*w);
      a.upper.quaternion.premultiply(offset.multiply(temp)).normalize();
    }
    model.scale.x=originalX;
  };
}

const q = new URLSearchParams(location.search);
const filename = q.get('file') || '', clipName = q.get('clip') || '';
const finishedLook=q.get('appearance')!=='original';
const pressPolished=finishedLook&&filename==='altfloorpress-f24996c19ed0.json'&&clipName==='Press de suelo alterno';
const asset = '[a-z0-9_-]+\\.json';
const safeFile = new RegExp('^'+asset+'$');
const handsCloseup = filename === "apertura-cierre-dedos-fb75602b1b79.json" && ["Apertura y cierre suave de manos", "Apertura y cierre suave de manos · pausa de control", "Apertura y cierre suave de manos · retorno lento"].includes(clipName);
const pelvisCloseup = filename === "reloj-pelvico-5b2835083637.json" && clipName === "Reloj pélvico tumbado";
const wristCloseup = filename === "muneca-mancuerna-apoyo-94dfffb81355.json" && ["Flexión de muñeca con antebrazo apoyado", "Extensión de muñeca con antebrazo apoyado"].includes(clipName);
const wristDeviationCloseup = filename === "desviacion-muneca-palanca-40ce4f44423d.json" && clipName === "Desviación radial y cubital con carga ligera";
const restrictedDetails = {"new46-doorpec": ["estiramiento-pectoral-marco-16f419ba55ee.json", "Estiramiento pectoral en marco con codo a 90 grados"], "new46-bandplantar": ["flexion-plantar-banda-46a869f9c10b.json", "Flexión plantar sentado contra banda"], "new46-ankleinvert": ["inversion-tobillo-banda-2926e54d8f0c.json", "Inversión de tobillo contra banda"], "new46-ankleevert": ["eversion-tobillo-banda-5f01ec1c13b1.json", "Eversión de tobillo contra banda"]};
const detailId=Object.keys(restrictedDetails).find(k=>restrictedDetails[k][0]===filename && restrictedDetails[k][1]===clipName);
const lungeObliqueClips = {"zancada-frontal-ritmos-de47a2380424.json": ["Zancada hacia delante", "Zancada hacia delante · con pausa de dos segundos", "Zancada hacia delante · con retorno de tres segundos"], "zancada-frontal-mancuernas-5f54ef75b282.json": ["Zancada al frente con mancuernas", "Zancada al frente con mancuernas · pausa de dos segundos", "Zancada al frente con mancuernas · retorno de tres segundos"], "zancada-posterior-carga-asimetrica-9ba96dc5d23b.json": ["Zancada atrás con mancuerna en un lado", "Zancada atrás con mancuerna en un lado · pausa de dos segundos", "Zancada atrás con mancuerna en un lado · retorno de tres segundos"], "zancada-posterior-dos-mancuernas-7bc75eefd5f9.json": ["Zancada hacia atrás con mancuernas", "Zancada hacia atrás con mancuernas · pausa de control", "Zancada hacia atrás con mancuernas · retorno lento"], "zancada-mancuernas-rack-ed76b7fb5080.json": ["Zancada con mancuernas en posición frontal", "Zancada con mancuernas en posición frontal · con pausa de dos segundos", "Zancada con mancuernas en posición frontal · con retorno de tres segundos"], "zancada-rodilla-equilibrio-7c28ed03a7be.json": ["Zancada atrás y elevación de rodilla"], "sentadilla-zancada-alterna-b64fa9e1d065.json": ["Sentadilla y zancada posterior alternadas", "Sentadilla y zancada posterior alternadas · con pausa de dos segundos", "Sentadilla y zancada posterior alternadas · con retorno de tres segundos"]};
const lungeOblique = Object.prototype.hasOwnProperty.call(lungeObliqueClips,filename) && lungeObliqueClips[filename].includes(clipName);
const curtsyDiagonal = filename==="zancada-posterior-cruzada-813e3e6b91eb.json" && ["Zancada cruzada posterior", "Zancada cruzada posterior · con pausa de dos segundos", "Zancada cruzada posterior · con retorno de tres segundos"].includes(clipName);
const bridgeObliqueClips = {"puente-una-pierna-ritmos-a49d9bda6d3a.json": ["Puente de glúteo a una pierna", "Puente de glúteo a una pierna · pausa de control", "Puente de glúteo a una pierna · retorno lento", "Puente a una pierna con pausa de dos segundos"], "puente-marcha-alterna-f62e2bcc2f4c.json": ["Puente de glúteos con marcha alterna", "Puente de glúteos con marcha alterna · pausa de dos segundos", "Puente de glúteos con marcha alterna · retorno de tres segundos"], "balanceo-rana-06a2dfccb4e8.json": ["Balanceo de aductores en posición rana"]};
const bridgeOblique = Object.prototype.hasOwnProperty.call(bridgeObliqueClips,filename) && bridgeObliqueClips[filename].includes(clipName);
const frogSupportOblique = filename==="balanceo-rana-06a2dfccb4e8.json" && clipName==="Balanceo de aductores en posición rana";
const exactPosePresets = {"puente-plantas-juntas-8daadebbe22e.json": [2, [0.65, 0.78, 0.58], ["Puente de glúteos con plantas juntas", "Puente de glúteos con plantas juntas · con pausa de dos segundos", "Puente de glúteos con plantas juntas · con retorno de tres segundos"]], "rotacion-cadera-prona-e5101876990f.json": [2, [0.68, 0.73, -0.61], ["Rotación interna de cadera boca abajo"]], "control-cadera-prona-2099ceb9b88c.json": [2, [0.82, 0.62, -0.56], ["Extensión corta de cadera boca abajo con rodilla flexionada"]], "cadera-balanceo-diagonal-f1ffa4212310.json": [1, [1, 0.51, 0.56], ["Balanceo posterior de cadera en apoyo diagonal"]], "cadera-elevacion-posterior-a200a4e8070b.json": [3, [-0.76, 0.62, -0.83], ["Despegue activo de pierna en posición 90–90"]], "cadera-abduccion-cuadrupedia-325811077296.json": [2, [0.72, 0.69, 0.63], ["Abducción de cadera en cuadrupedia"]], "flexor-cadera-pie-pared-2b5674e0a154.json": [1, [1, 0.27, 0.28], ["Estiramiento de flexor de cadera con pie en pared"]], "zancada-rotacion-toracica-039bfdf466fd.json": [0, [0.61, 0.51, 1.0], ["Rotación torácica en zancada con mano apoyada"]], "bisagra-apertura-apoyo-eb8b0e85ce1f.json": [1, [0.94, 0.39, 0.43], ["Bisagra con apertura de cadera y apoyo", "Bisagra con apertura de cadera y apoyo · con pausa de dos segundos", "Bisagra con apertura de cadera y apoyo · con retorno de tres segundos"]], "zancada-salto-cambio-a8dd5a95ec68.json": [1, [1, 0.2, 0.4], ["Zancada con cambio de piernas en salto"]], "press-cubano-mancuernas-eed94c66dfe9.json": [0, [0.37, 0.23, 1], ["Press cubano con mancuernas"]], "circulo-hombro-unilateral-91ca38ebb705.json": [1, [0.88, 0.29, 0.66], ["CAR de hombro unilateral"]], "descenso-lateral-escalon-1df0b0c7b5cb.json": [0, [0.29, 0.22, 1], ["Descenso lateral de escalón con toque de talón"]], "elevacion-pelvis-escalon-f52a67e733e3.json": [0, [0.28, 0.3, 1], ["Elevación lateral de pelvis en escalón"]], "patadas-cortas-tumbado-0663ed088bf2.json": [1, [1, 0.86, 0.51], ["Patadas alternas cortas tumbado", "Patadas alternas cortas tumbado · con pausa de dos segundos", "Patadas alternas cortas tumbado · con retorno de tres segundos"]], "cruces-piernas-tumbado-9a8afcf646d5.json": [1, [0.345, 1, 0.621], ["Cruces controlados de piernas tumbado", "Cruces controlados de piernas tumbado · con pausa de dos segundos", "Cruces controlados de piernas tumbado · con retorno de tres segundos"]], "abduccion-lateral-suelo-bab7127807eb.json": [1, [-1, 0.58, 0.72], ["Abducción lateral", "Abducción lateral · pausa de control", "Abducción lateral · retorno lento"]], "apertura-cadera-lateral-43b595ff41a1.json": [2, [-0.77, 0.97, -1], ["Apertura de cadera de lado", "Apertura de cadera de lado · pausa de control", "Apertura de cadera de lado · retorno lento"]], "cuadrupedia-extension-cadera-e33544984516.json": [1, [1, 0.54, 0.51], ["Extensión de cadera en cuadrupedia", "Extensión de cadera en cuadrupedia · pausa de control", "Extensión de cadera en cuadrupedia · retorno lento"]], "sosten-oso-52b7b9325c9a.json": [1, [1, 0.36, 0.44], ["Cuadrupedia con rodillas suspendidas"]], "plancha-toque-lateral-punta-7216b8e73ef8.json": [2, [1, 0.84, -0.79], ["Plancha alta con toque lateral de punta", "Plancha alta con toque lateral de punta · con pausa de dos segundos", "Plancha alta con toque lateral de punta · con retorno de tres segundos"]], "plancha-toque-hombros-d9a880c5b0ec.json": [2, [0.86, 0.64, 1], ["Toque alterno de hombros", "Toque alterno de hombros · pausa de control", "Toque alterno de hombros · retorno lento"]], "talones-con-mancuernas-1ec8d706cbfa.json": [1, [1, 0.51, 0.65], ["Talones con mancuernas", "Talones con mancuernas · pausa de control", "Talones con mancuernas · retorno lento"]], "extension-rodilla-dos-segundos-60b1cfc0e08d.json": [1, [1, 0.4, 0.41], ["Extensión de rodilla sentada con pausa"]], "sentadilla-dividida-ritmos-1f55190f5fe5.json": [1, [1, 0.52, 0.36], ["Sentadilla dividida con descenso controlado", "Sentadilla dividida con pausa inferior"]], "sentadilla-dividida-repeticion-y-media-1f1f8cece058.json": [1, [1, 0.52, 0.36], ["Sentadilla dividida de una repetición y media"]], "sentadilla-goblet-repeticion-y-media-24563dba30c6.json": [0, [0.62, 0.59, 1], ["Sentadilla goblet de una repetición y media"]], "sentadilla-goblet-ritmos-240837afa80e.json": [0, [0.62, 0.59, 1], ["Sentadilla goblet con descenso controlado", "Sentadilla goblet con pausa inferior"]], "press-hombros-repeticion-y-media-00c8fba14cc2.json": [0, [0.49, 0.51, 1], ["Press de hombros de una repetición y media"]], "sentadilla-postura-estrecha-5a65d0beb52a.json": [1, [0.194, 0.167, 1], ["Sentadilla con postura estrecha", "Sentadilla con postura estrecha · pausa de dos segundos", "Sentadilla con postura estrecha · retorno de tres segundos"]], "sentadilla-postura-amplia-d0ca2610d0c7.json": [1, [0.194, 0.167, 1], ["Sentadilla con postura amplia", "Sentadilla con postura amplia · pausa de control", "Sentadilla con postura amplia · retorno lento"]], "sentadilla-dos-mancuernas-pecho-f5cc03b47da0.json": [1, [0.358, 0.186, 1], ["Sentadilla con dos mancuernas al pecho", "Sentadilla con dos mancuernas al pecho · pausa de control", "Sentadilla con dos mancuernas al pecho · retorno lento"]], "sentadilla-a-silla-5a71fdfef371.json": [1, [1, 0.209, 0.711], ["Sentadilla a silla", "Sentadilla a silla · pausa de control", "Sentadilla a silla · retorno lento"]], "sentadilla-cuna-talones-0c8aeee82b5f.json": [1, [0.973, 0.229, 1], ["Sentadilla con talones sobre cuña de ejercicio", "Sentadilla con talones sobre cuña de ejercicio · pausa de dos segundos", "Sentadilla con talones sobre cuña de ejercicio · retorno de tres segundos"]], "sentadilla-ciclista-mancuerna-d0903aa0009c.json": [1, [0.654, 0.214, 1], ["Sentadilla ciclista con mancuerna al pecho", "Sentadilla ciclista con mancuerna al pecho · pausa de dos segundos", "Sentadilla ciclista con mancuerna al pecho · retorno de tres segundos"]], "sentadilla-trasera-barra-12d935d214ef.json": [1, [0.589, 0.202, 1], ["Sentadilla trasera con barra", "Sentadilla trasera con barra · con pausa de dos segundos", "Sentadilla trasera con barra · con retorno de tres segundos"]], "sentadilla-barra-hasta-banco-2e8e30ff58ab.json": [1, [0.701, 0.188, 1], ["Sentadilla con barra hasta banco", "Sentadilla con barra hasta banco · con pausa de dos segundos", "Sentadilla con barra hasta banco · con retorno de tres segundos"]], "sentadilla-frontal-barra-c57ac750c78a.json": [1, [0.537, 0.182, 1], ["Sentadilla frontal con barra", "Sentadilla frontal con barra · con pausa de dos segundos", "Sentadilla frontal con barra · con retorno de tres segundos"]], "sentadilla-zercher-barra-cc0480d3ece2.json": [1, [0.597, 0.206, 1], ["Sentadilla Zercher con barra"]], "sentadilla-profunda-traslado-peso-a4eb3c00bfdb.json": [1, [0.416, 0.18, 1], ["Sentadilla profunda sostenida con traslado de peso"]], "sentadilla-una-pierna-283e92db17db.json": [1, [1.68, 1.39, 2.77, 0.14, 0.87, 0.12], ["Sentadilla a una pierna"]], "sentadilla-pistol-libre-2be92745b8b4.json": [1, [1.68, 1.39, 2.77, 0.14, 0.87, 0.12], ["Sentadilla pistol libre"]], "sentadilla-pistol-contrapeso-5d8db3786d32.json": [1, [1.68, 1.39, 2.77, 0.14, 0.87, 0.12], ["Sentadilla pistol con contrapeso de mancuerna"]], "sentadilla-pistol-contrapeso-ritmos-6c6a92df4f60.json": [1, [1.68, 1.39, 2.77, 0.14, 0.87, 0.12], ["Sentadilla pistol con contrapeso de mancuerna · con pausa de dos segundos", "Sentadilla pistol con contrapeso de mancuerna · con retorno de tres segundos"]], "sentadilla-pistol-banco-3cfd7f9c1bd7.json": [1, [1.68, 1.39, 2.77, 0.14, 0.87, 0.12], ["Sentadilla pistol hasta banco"]], "sentadilla-pistol-banco-ritmos-f2377675b1ea.json": [1, [1.68, 1.39, 2.77, 0.14, 0.87, 0.12], ["Sentadilla pistol hasta banco · con pausa de dos segundos", "Sentadilla pistol hasta banco · con retorno de tres segundos"]], "sentadilla-patinador-d61aa26cc8b6.json": [1, [1.68, 1.39, 2.77, 0.14, 0.87, 0.12], ["Sentadilla de patinador a una pierna"]], "sentadilla-patinador-ritmos-61d8fe6db622.json": [1, [1.68, 1.39, 2.77, 0.14, 0.87, 0.12], ["Sentadilla de patinador a una pierna · con pausa de dos segundos", "Sentadilla de patinador a una pierna · con retorno de tres segundos"]], "sentadilla-amplia-mancuerna-d2a2ca29aa2c.json": [1, [1.5, 1.51, 3.12, 0.14, 0.9, 0.08], ["Sentadilla amplia con mancuerna", "Sentadilla amplia con mancuerna · pausa de control", "Sentadilla amplia con mancuerna · retorno lento"]], "sentadilla-barra-sobre-cabeza-8937ab553a68.json": [1, [1.25, 1.64, 3.78, 0.14, 1.08, 0.08], ["Sentadilla con barra sobre la cabeza"]], "zancada-caminando-ritmos-3712631e606d.json": [1, [2.46, 1.42, 2.76], ["Zancadas caminando", "Zancadas caminando · con pausa de dos segundos", "Zancadas caminando · con retorno de tres segundos"]], "sentadilla-paso-lateral-568a4fc666eb.json": [1, [0.62, 1.43, 3.16], ["Sentadilla y paso lateral · intervalos breves"]], "caminata-puntas-096377ebbf03.json": [1, [2.94, 1.27, 2.69], ["Caminata sobre puntas"]], "caminata-talones-170958dce45d.json": [1, [2.94, 1.27, 2.69], ["Caminata sobre talones"]], "sentadilla-camaron-apoyo-1f03115d5faa.json": [1, [2.72, 1.42, 1.95, 0.14, 0.87, 0.12], ["Sentadilla camarón con apoyo auxiliar"]], "sentadilla-camaron-apoyo-ritmos-6437b18a64a6.json": [1, [2.72, 1.42, 1.95, 0.14, 0.87, 0.12], ["Sentadilla camarón con apoyo auxiliar · con pausa de dos segundos", "Sentadilla camarón con apoyo auxiliar · con retorno de tres segundos"]], "sentadilla-sissy-apoyo-4e4508dde613.json": [1, [2.9, 1.22, 1.58, 0.14, 0.87, 0.12], ["Sentadilla sissy con apoyo de mano"]], "subida-lateral-plataforma-41f7efb6a1b0.json": [1, [1.65, 1.35, 3.18, 0.27, 0.9, 0.08], ["Subida lateral a plataforma"]], "subida-lateral-plataforma-ritmos-cc12d1e9c93a.json": [1, [1.65, 1.35, 3.18, 0.27, 0.9, 0.08], ["Subida lateral a plataforma · con pausa de dos segundos", "Subida lateral a plataforma · con retorno de tres segundos"]], "subida-cruzada-plataforma-306f0d84d7eb.json": [1, [1.25, 1.62, 3.49, 0.27, 0.9, 0.28], ["Subida cruzada a plataforma"]], "subida-cruzada-plataforma-ritmos-76d37864b0b7.json": [1, [1.25, 1.62, 3.49, 0.27, 0.9, 0.28], ["Subida cruzada a plataforma · con pausa de dos segundos", "Subida cruzada a plataforma · con retorno de tres segundos"]], "sentadilla-dividida-pie-elevado-eb5fa87bff57.json": [1, [2.89, 1.49, 2.19, 0, 0.89, 0.12], ["Sentadilla dividida con pie delantero en plataforma"]], "sentadilla-dividida-pie-elevado-ritmos-876cd29d0fd8.json": [1, [2.89, 1.49, 2.19, 0, 0.89, 0.12], ["Sentadilla dividida con pie delantero en plataforma · retorno de tres segundos", "Sentadilla dividida con pie delantero en plataforma · pausa de dos segundos"]], "sentadilla-dividida-mancuernas-9207b7e0e028.json": [1, [2.89, 1.49, 2.19, 0, 0.89, 0.12], ["Sentadilla dividida con mancuernas · retorno lento", "Sentadilla dividida con mancuernas · pausa de control", "Sentadilla dividida con mancuernas"]], "sentadilla-bulgara-mancuerna-b7894c057881.json": [1, [2.78, 1.45, 2.25, 0, 0.89, -0.13], ["Sentadilla búlgara con mancuerna"]], "peso-muerto-rumano-apoyo-b-0a2b49b08670.json": [1, [2.64, 1.4, 2.43, 0, 0.89, 0.12], ["Peso muerto rumano con apoyo en B · retorno de tres segundos", "Peso muerto rumano con apoyo en B · pausa de dos segundos", "Peso muerto rumano con apoyo en B"]], "peso-muerto-rumano-carga-unilateral-4eded6570999.json": [1, [2.64, 1.4, 2.43, 0, 0.89, 0.12], ["Peso muerto rumano con carga unilateral · retorno de tres segundos", "Peso muerto rumano con carga unilateral · pausa de dos segundos", "Peso muerto rumano con carga unilateral"]], "peso-muerto-mancuernas-laterales-0da83fe9f004.json": [1, [2.64, 1.4, 2.43, 0, 0.89, 0.12], ["Peso muerto con mancuernas a los lados", "Peso muerto con mancuernas a los lados · pausa de control", "Peso muerto con mancuernas a los lados · retorno lento"]], "peso-muerto-convencional-barra-1b32ea5acb1b.json": [1, [2.45, 1.41, 2.87, 0, 0.89, 0.12], ["Peso muerto convencional con barra · con retorno de tres segundos", "Peso muerto convencional con barra · con pausa de dos segundos", "Peso muerto convencional con barra"]], "peso-muerto-sumo-barra-34d0750ef5d6.json": [1, [2.45, 1.41, 2.87, 0, 0.89, 0.12], ["Peso muerto sumo con barra · con retorno de tres segundos", "Peso muerto sumo con barra · con pausa de dos segundos", "Peso muerto sumo con barra"]], "peso-muerto-barra-hexagonal-583a01a39b7b.json": [1, [2.45, 1.41, 2.87, 0, 0.89, 0.12], ["Peso muerto con barra hexagonal"]], "peso-muerto-amplio-mancuerna-f095c700b947.json": [1, [2.64, 1.4, 2.43, 0, 0.89, 0.12], ["Peso muerto con postura amplia", "Peso muerto con postura amplia · pausa de control", "Peso muerto con postura amplia · retorno lento"]], "piloto-341-12d732664809.json": [1, [0.88, 0.26, 0.68], ["Rueda abdominal desde rodillas"]], "piloto-338-1921784ae367.json": [1, [0.95, 0.52, 0.53], ["Plancha alta con arrastre lateral de mancuerna"]], "piloto-339-1efdc23577f0.json": [1, [0.95, 0.52, 0.53], ["Plancha alta con arrastre lateral de mancuerna · pausa de dos segundos"]], "piloto-347-4b4e89e4b5dd.json": [1, [-0.23, 0.27, 1], ["Elevación de pelvis en plancha lateral"]], "piloto-346-54034be7c7bc.json": [1, [-0.23, 0.27, 1], ["Plancha lateral con piernas extendidas"]], "piloto-342-6b9ab1d7b1d8.json": [1, [0.88, 0.26, 0.68], ["Rueda abdominal de pie con recorrido parcial"]], "piloto-348-7aae2a8d6f08.json": [1, [-0.21, 0.22, 1], ["Plancha Copenhagen de aductores"]], "piloto-349-a0abb6d02c8a.json": [1, [-0.21, 0.22, 1], ["Aducción de pierna inferior en Copenhagen"]], "piloto-345-a839e6391b2d.json": [1, [0.8, 0.47, 0.66], ["Plancha abdominal · ritmo suave"]], "piloto-340-ae323fcce72d.json": [1, [0.95, 0.52, 0.53], ["Plancha alta con arrastre lateral de mancuerna · retorno de tres segundos"]], "piloto-344-c6d0cc571f6f.json": [1, [0.8, 0.47, 0.66], ["Plancha abdominal · intervalos breves"]], "piloto-343-d5a8f7cb3d51.json": [1, [0.8, 0.47, 0.66], ["Plancha alta con alcance alterno"]], "piloto-357-08ce739782e1.json": [1, [0.98, 0.41, 0.36], ["Bisagra de cadera a una pierna sin apoyo"]], "piloto-361-0aeeb25cd93e.json": [1, [-2.75, 1.52, -0.93], ["Bisagra de cadera con apoyo"]], "piloto-355-16fa42545e47.json": [1, [0.94, 0.4, 0.58], ["Bisagra de cadera · retorno lento"]], "piloto-352-3fe8a311f241.json": [1, [0.83, 0.4, 0.87], ["Extensión torácica sobre rodillo"]], "piloto-351-4bd31d88a5cf.json": [1, [0.83, 0.4, 0.87], ["Press Pallof sentado sin respaldo"]], "piloto-360-4eb9fd100cf6.json": [1, [3.25, 1.55, 2.72], ["Paseo unilateral en rack frontal"]], "piloto-354-59da6aa97027.json": [1, [0.94, 0.4, 0.58], ["Bisagra de cadera · pausa de control"]], "piloto-359-686e9d41c33f.json": [1, [3.25, 1.55, 2.72], ["Paseo de maleta unilateral"]], "piloto-353-a97346438131.json": [1, [0.94, 0.4, 0.58], ["Bisagra de cadera"]], "piloto-350-b12f05acf727.json": [1, [0.83, 0.4, 0.87], ["Plancha lateral con alcance antirrotación de banda"]], "piloto-358-f02d3c5aaf7d.json": [1, [3.25, 1.55, 2.72], ["Paseo con dos kettlebells en rack frontal"]], "piloto-356-f39995370bb4.json": [1, [-0.23, 0.27, 1], ["Elevación de pierna inferior de lado"]], "piloto-363-072b20d207fc.json": [1, [-2.75, 1.52, -0.93], ["Bisagra de cadera con apoyo · retorno lento"]], "piloto-362-10d52e50bf49.json": [1, [-2.75, 1.52, -0.93], ["Bisagra de cadera con apoyo · pausa de control"]], "piloto-373-2a12af1d4572.json": [1, [2.12, 1.42, 2.39], ["Flexión de bíceps sentado"]], "piloto-372-37abae83db9a.json": [1, [2.05, 1.47, 2.32], ["Flexión de bíceps con agarre prono · retorno lento"]], "piloto-365-5bd27102c682.json": [1, [2.05, 1.47, 2.32], ["Curl Zottman con mancuernas · con pausa de dos segundos"]], "piloto-368-658d2e93e0b9.json": [1, [2.05, 1.47, 2.32], ["Flexión de bíceps con agarre martillo"]], "piloto-366-78df3397ee54.json": [1, [2.05, 1.47, 2.32], ["Curl Zottman con mancuernas · con retorno de tres segundos"]], "piloto-369-7c28d74cb74a.json": [1, [2.05, 1.47, 2.32], ["Flexión de bíceps con agarre martillo · pausa de control"]], "piloto-364-9060eb4b1800.json": [1, [2.05, 1.47, 2.32], ["Curl Zottman con mancuernas"]], "piloto-371-9585c610f40e.json": [1, [2.05, 1.47, 2.32], ["Flexión de bíceps con agarre prono · pausa de control"]], "piloto-370-9807155e9310.json": [1, [2.05, 1.47, 2.32], ["Flexión de bíceps con agarre martillo · retorno lento"]], "piloto-367-b34b76511fc7.json": [1, [2.05, 1.47, 2.32], ["Flexión de bíceps con agarre prono"]], "piloto-385-072060f00f3d.json": [1, [2.1, 1.43, 2.1], ["Rotación de caderas sentado en posición 90–90 · retorno de tres segundos"]], "piloto-376-2d76b8acb1c2.json": [1, [2.05, 1.47, 2.32], ["Sujeción de bíceps a medio recorrido"]], "piloto-378-32ae1c6b352d.json": [1, [2.05, 1.47, 2.32], ["Sujeción de bíceps a medio recorrido · ritmo suave"]], "piloto-374-3c2e90212ad3.json": [1, [2.05, 1.47, 2.32], ["Flexión de bíceps sentado · pausa de control"]], "piloto-380-5dbed0e9184f.json": [1, [0.08, 1.47, 3.07], ["Ángel de pared con brazos y codos apoyados · pausa de dos segundos"]], "piloto-384-8f2754b58031.json": [1, [2.1, 1.43, 2.1], ["Rotación de caderas sentado en posición 90–90 · pausa de dos segundos"]], "piloto-377-a7bc26f302a0.json": [1, [2.05, 1.47, 2.32], ["Sujeción de bíceps a medio recorrido · intervalos breves"]], "piloto-382-adffaaa99869.json": [1, [2.1, 1.43, 2.1], ["Balanceo de aductores con una pierna extendida"]], "piloto-383-af245475990d.json": [1, [2.1, 1.43, 2.1], ["Rotación de caderas sentado en posición 90–90"]], "piloto-381-bbe82b3d81d6.json": [1, [0.08, 1.47, 3.07], ["Ángel de pared con brazos y codos apoyados · retorno de tres segundos"]], "piloto-375-cad9cd558ab8.json": [1, [2.05, 1.47, 2.32], ["Flexión de bíceps sentado · retorno lento"]], "piloto-379-e6dd34dc91f5.json": [1, [0.08, 1.47, 3.07], ["Ángel de pared con brazos y codos apoyados"]], "piloto-408-0369c3b7335f.json": [1, [1.75, 1.42, 2.62], ["Saltos bajos con aterrizaje controlado"]], "piloto-395-05b13feab601.json": [1, [1.35, 1.38, 2.7], ["Paso en V sin salto"]], "piloto-388-0a93986a1ae5.json": [1, [-2.86, 1.52, 2.33], ["Caminata de pasos cortos junto a pared"]], "piloto-393-0c6c1083cce5.json": [1, [1.35, 1.38, 2.7], ["Paso de patinador sin salto · ritmo suave"]], "piloto-406-0dd401dd27cf.json": [1, [1.68, 1.42, 2.7], ["Desplazamiento lateral con cambio de dirección"]], "piloto-390-1e65dd8917ce.json": [1, [-2.86, 1.52, 2.33], ["Caminata de pasos cortos junto a pared · ritmo suave"]], "piloto-400-2701d5143f99.json": [1, [1.68, 1.42, 2.7], ["Rodillas alternas sin salto · ritmo suave"]], "piloto-386-289fc0c5f858.json": [1, [2.68, 1.48, 2.55], ["Estiramiento dorsal con apoyo"]], "piloto-399-2cc5b5e2eb1c.json": [1, [1.68, 1.42, 2.7], ["Rodillas alternas sin salto · intervalos breves"]], "piloto-404-346cdf1b7164.json": [1, [1.68, 1.42, 2.7], ["Paso lateral con alcance contralateral"]], "piloto-392-34de23e0a5c7.json": [1, [1.35, 1.38, 2.7], ["Paso de patinador sin salto · intervalos breves"]], "piloto-397-38324b573833.json": [1, [1.35, 1.38, 2.7], ["Paso adelante y atrás"]], "piloto-398-5982631e26e7.json": [1, [1.68, 1.42, 2.7], ["Rodillas alternas sin salto"]], "piloto-396-5a43b0f10569.json": [1, [1.35, 1.38, 2.7], ["Doble paso lateral"]], "piloto-389-70532fcda920.json": [1, [-2.86, 1.52, 2.33], ["Caminata de pasos cortos junto a pared · intervalos breves"]], "piloto-401-8193ed936244.json": [1, [2.38, 1.52, 2.63], ["Caminata continua en casa"]], "piloto-405-832bdd67e56d.json": [1, [1.68, 1.42, 2.7], ["Desplazamiento lateral de agilidad"]], "piloto-394-89ed6f7d6ea9.json": [1, [1.35, 1.38, 2.7], ["Paso lateral con alcance frontal"]], "piloto-402-93cb4fea42a6.json": [1, [2.38, 1.52, 2.63], ["Caminata continua en casa · intervalos breves"]], "piloto-387-944a4ad6540f.json": [1, [2.1, 1.43, 2.1], ["Postura del niño"]], "piloto-403-a26374126941.json": [1, [2.38, 1.52, 2.63], ["Caminata continua en casa · ritmo suave"]], "piloto-407-c5eccde6b807.json": [1, [1.68, 1.42, 2.7], ["Pasos cruzados de coordinación"]], "piloto-409-c81d2f4b1877.json": [1, [1.75, 1.42, 2.62], ["Saltos con apertura de piernas"]], "piloto-391-ecef08a52e7e.json": [1, [1.35, 1.38, 2.7], ["Paso de patinador sin salto"]], "piloto-429-0078bb8bb18d.json": [1, [2.75, 1.55, 2.75], ["Marcha del granjero con mancuernas"]], "piloto-432-0e463ed84bea.json": [1, [2.36, 2.45, 3.66], ["Cruce carioca lateral en escalera"]], "piloto-418-11c43d605d8f.json": [1, [2.05, 1.61, 2.8], ["Salto corto hacia delante con aterrizaje estable"]], "piloto-411-1572b4ad566c.json": [1, [1.75, 1.42, 2.62], ["Saltos con apertura de piernas · ritmo suave"]], "piloto-410-159cd1c20adc.json": [1, [1.75, 1.42, 2.62], ["Saltos con apertura de piernas · intervalos breves"]], "piloto-421-1ad491ab8fff.json": [1, [3.19, 1.65, 2.4], ["Salto al cajón con recepción estable"]], "piloto-417-2c7db62825d0.json": [1, [1.75, 1.42, 2.62], ["Salto adelante a una pierna con estabilización"]], "piloto-420-2d15a521f1a8.json": [1, [2.05, 1.61, 2.8], ["Salto corto hacia delante con aterrizaje estable · retorno de tres segundos"]], "piloto-433-3b0ffcff5737.json": [1, [1.95, 1.56, 2.61], ["Carrera en el lugar con rodillas altas"]], "piloto-426-3dd71b0a9c83.json": [1, [1.8, 2.4, 2.82], ["Saltos sobre trazado hexagonal"]], "piloto-430-4470056572b3.json": [1, [2.36, 2.45, 3.66], ["Escalera de agilidad dentro-dentro-fuera-fuera"]], "piloto-419-630a9fc61ca0.json": [1, [2.05, 1.61, 2.8], ["Salto corto hacia delante con aterrizaje estable · pausa de dos segundos"]], "piloto-412-64bf9aa5f62a.json": [1, [1.75, 1.42, 2.62], ["Saltos cortos sobre una línea"]], "piloto-424-6d967cc02b2a.json": [1, [2.05, 1.61, 2.8], ["Saltos laterales sobre valla baja"]], "piloto-415-72b3f5d26bf3.json": [1, [1.75, 1.42, 2.62], ["Salto lateral de patinador"]], "piloto-413-812ca7c24e08.json": [1, [1.75, 1.42, 2.62], ["Saltos pogo bilaterales"]], "piloto-422-98a660c66218.json": [1, [3.19, 1.65, 2.4], ["Recepción desde cajón bajo sin rebote"]], "piloto-427-c96cd131027d.json": [1, [3.19, 1.65, 2.4], ["Salto reactivo desde cajón bajo"]], "piloto-428-ca83fb277fe7.json": [1, [2.75, 1.55, 2.75], ["Caminata del granjero con mancuernas"]], "piloto-431-d8334df0bf89.json": [1, [2.36, 2.45, 3.66], ["Icky shuffle en escalera de agilidad"]], "piloto-414-dd635473828d.json": [1, [1.75, 1.42, 2.62], ["Saltos pogo unipodales"]], "piloto-416-e87184ea24b3.json": [1, [1.75, 1.42, 2.62], ["Salto de patinador con pausa de equilibrio"]], "piloto-425-f985f6362689.json": [1, [1.8, 2.4, 2.82], ["Saltos unipodales en cruz"]], "piloto-423-fefc194c5073.json": [1, [2.18, 1.63, 2.78], ["Salto con giro de 180 grados"]], "piloto-452-09bcd167a252.json": [1, [1.73, 1.67, 3.12], ["Press de hombro unilateral"]], "piloto-437-10dd6272745a.json": [1, [1.79, 1.56, 2.76], ["Trote suave en el lugar · ritmo suave"]], "piloto-440-1221295525d4.json": [1, [-1.45, 1.39, 2.06], ["Flexión de bíceps con apoyo · retorno lento"]], "piloto-445-24292990d789.json": [1, [1.69, 1.59, 3.18], ["Sujeción bilateral de mancuernas · intervalos breves"]], "piloto-446-3911723d72a5.json": [1, [1.69, 1.59, 3.18], ["Sujeción bilateral de mancuernas · ritmo suave"]], "piloto-451-3e9fd2759dc5.json": [1, [1.58, 1.49, 2.56], ["Press alterno sentado"]], "piloto-447-41f1eac79e46.json": [1, [1.73, 1.67, 3.12], ["Elevación diagonal con mancuerna"]], "piloto-434-435b698986ea.json": [1, [1.79, 1.56, 2.76], ["Pasos rápidos en el lugar"]], "piloto-455-43f25f4277b2.json": [1, [2.42, 1.32, 2.14], ["Elevación de cadera con espalda en banco"]], "piloto-457-4861a0e195f3.json": [1, [1.73, 1.67, 3.12], ["Paseo del camarero con carga elevada"]], "piloto-436-50906995fae7.json": [1, [1.79, 1.56, 2.76], ["Trote suave en el lugar · intervalos breves"]], "piloto-441-5a7ae4ab11b8.json": [1, [2.42, 1.32, 2.14], ["Puente de glúteos con mancuerna"]], "piloto-444-61473f0f5332.json": [1, [1.69, 1.59, 3.18], ["Sujeción bilateral de mancuernas"]], "piloto-448-649899fbc1fe.json": [1, [1.58, 1.49, 2.56], ["Press de hombros sentado"]], "piloto-454-7b94587a5603.json": [1, [1.73, 1.67, 3.12], ["Push press con mancuernas"]], "piloto-449-8018088f253f.json": [1, [1.58, 1.49, 2.56], ["Press de hombros sentado · pausa de control"]], "piloto-453-8620cf4f4406.json": [1, [1.58, 1.49, 2.56], ["Press Z sentado en el suelo"]], "piloto-439-a4b2dc9c501a.json": [1, [-1.45, 1.39, 2.06], ["Flexión de bíceps con apoyo · pausa de control"]], "piloto-438-b050315eee46.json": [1, [-1.45, 1.39, 2.06], ["Flexión de bíceps con apoyo"]], "piloto-435-d2239948de48.json": [1, [1.79, 1.56, 2.76], ["Trote suave en el lugar"]], "piloto-450-d3319411e74d.json": [1, [1.58, 1.49, 2.56], ["Press de hombros sentado · retorno lento"]], "piloto-442-e7393ae95832.json": [1, [2.42, 1.32, 2.14], ["Puente de glúteos con mancuerna · pausa de control"]], "piloto-456-f09061875817.json": [1, [1.73, 1.67, 3.12], ["Peso muerto rumano a una pierna con mancuerna"]], "piloto-443-f34c0c3f48cc.json": [1, [2.42, 1.32, 2.14], ["Puente de glúteos con mancuerna · retorno lento"]], "piloto-473-023b69e52f9a.json": [1, [1.82, 1.65, 2.88], ["Paso lateral sobre línea con rodilla alta"]], "piloto-480-071860916d5d.json": [1, [2.19, 1.42, 2.62], ["Caminata de cangrejo"]], "piloto-462-0849afd71507.json": [1, [2.04, 1.55, 3.03], ["Sentadilla y press con mancuernas · con pausa de dos segundos"]], "piloto-477-0d333ad8cead.json": [1, [1.76, 1.62, 3.04], ["Hip airplane a una pierna sin apoyo"]], "piloto-465-11c5d637f122.json": [1, [2.55, 1.62, 3.87], ["Sujeción unilateral de mancuerna · intervalos breves"]], "piloto-464-24801f11e766.json": [1, [2.55, 1.62, 3.87], ["Sujeción unilateral de mancuerna"]], "piloto-467-249cc17c20c7.json": [1, [1.87, 1.7, 3.33], ["Arrancada unilateral con mancuerna"]], "piloto-470-2faac5d2614e.json": [1, [2.5, 1.47, 2.4], ["Hip thrust a una pierna con banco"]], "piloto-475-30843080b88f.json": [1, [1.82, 1.65, 2.88], ["Paso lateral sobre línea con rodilla alta · retorno de tres segundos"]], "piloto-460-365ba1659d66.json": [1, [2.04, 1.55, 3.03], ["Cargada de mancuernas hasta los hombros · con retorno de tres segundos"]], "piloto-476-37d827229d03.json": [1, [1.76, 1.62, 3.04], ["Abducción con apoyo y retorno lento"]], "piloto-458-41974397535f.json": [1, [2.04, 1.55, 3.03], ["Cargada de mancuernas hasta los hombros"]], "piloto-479-488d6e5e72a6.json": [1, [2.19, 1.42, 2.62], ["Marcha diagonal con minibanda"]], "piloto-474-7166fa788b66.json": [1, [1.82, 1.65, 2.88], ["Paso lateral sobre línea con rodilla alta · pausa de dos segundos"]], "piloto-472-89bc05c91d19.json": [1, [2.5, 1.47, 2.4], ["Hip thrust a una pierna con banco · retorno de tres segundos"]], "piloto-469-a35b594f8197.json": [1, [2.5, 1.47, 2.4], ["Flexión de rodilla boca abajo con correa"]], "piloto-459-a4992edb2821.json": [1, [2.04, 1.55, 3.03], ["Cargada de mancuernas hasta los hombros · con pausa de dos segundos"]], "piloto-471-ab42c6a95cc1.json": [1, [2.5, 1.47, 2.4], ["Hip thrust a una pierna con banco · pausa de dos segundos"]], "piloto-461-af10f03abe8a.json": [1, [2.04, 1.55, 3.03], ["Sentadilla y press con mancuernas"]], "piloto-478-b19ac015e7e5.json": [1, [1.76, 1.62, 3.04], ["Caminata lateral con minibanda"]], "piloto-481-de1cb75815a0.json": [1, [2.19, 1.42, 2.62], ["Caminata de cangrejo · con pausa de dos segundos"]], "piloto-468-df285917dfe7.json": [1, [2.5, 1.47, 2.4], ["Apertura de pecho sobre rodillo longitudinal"]], "piloto-466-ecdea9d89a44.json": [1, [2.55, 1.62, 3.87], ["Sujeción unilateral de mancuerna · ritmo suave"]], "piloto-463-fd26f84d48a9.json": [1, [2.04, 1.55, 3.03], ["Sentadilla y press con mancuernas · con retorno de tres segundos"]], "piloto-509-010a8239168c.json": [1, [1.34, 1.46, 2.85], ["Boxeo al aire suave · intervalos breves"]], "piloto-515-1836e3d6f0bf.json": [1, [1.1, 1.47, 2.71], ["Boxeo al aire con pasos · intervalos breves"]], "piloto-505-1a79ceb42906.json": [1, [1.69, 1.4, 2.2], ["Marcha supina con banda entre pies"]], "piloto-494-1c006c464484.json": [1, [-2.16, 1.37, 2.16], ["Flexión de recorrido ondulado"]], "piloto-491-22436e4053c6.json": [1, [-2.24, 1.24, 2.18], ["Flexión con empuje explosivo"]], "piloto-522-2bb4a863de49.json": [1, [1.76, 1.45, 2.76], ["Salto de cuerda con desplazamiento lateral"]], "piloto-497-30592bd62e8b.json": [1, [2.04, 1.57, 2.85], ["Burpee completo con transición al suelo"]], "piloto-502-330378a0fa56.json": [1, [-1.49, 1.75, 3.46], ["Windmill con kettlebell elevada"]], "piloto-517-3375eadd557e.json": [1, [1.34, 1.46, 2.85], ["Golpes ascendentes al aire sin carga"]], "piloto-483-34f17a1189ad.json": [1, [2.03, 1.38, 2.65], ["Escalador lento"]], "piloto-487-37f8702dee1c.json": [1, [2.03, 1.38, 2.65], ["Caminata de oso"]], "piloto-490-3f1f408a6dd7.json": [1, [-2.24, 1.24, 2.18], ["Flexión unilateral con apoyo de mano auxiliar · con retorno de tres segundos"]], "piloto-510-45378ab1d01a.json": [1, [1.34, 1.46, 2.85], ["Boxeo al aire suave · ritmo suave"]], "piloto-493-4ed591164690.json": [1, [-2.24, 1.24, 2.18], ["Flexión con empuje explosivo · con retorno de tres segundos"]], "piloto-482-52b920e5b4f7.json": [1, [2.03, 1.38, 2.65], ["Caminata de cangrejo · con retorno de tres segundos"]], "piloto-523-5b40b4eb8832.json": [1, [-3.08, 2.08, 3.94], ["Skipping A con impulso alterno"]], "piloto-501-6187ce004bb6.json": [1, [-1.49, 1.75, 3.46], ["Halo con kettlebell alrededor de la cabeza"]], "piloto-521-6250d73cbbb6.json": [1, [1.76, 1.45, 2.76], ["Salto de cuerda alternando apoyos"]], "piloto-485-6b2db24fa06a.json": [1, [2.03, 1.38, 2.65], ["Escalador lento · ritmo suave"]], "piloto-519-6dc131fbf57a.json": [1, [1.76, 1.45, 2.76], ["Salto de cuerda simulado · intervalos breves"]], "piloto-508-6e4ed1acdd30.json": [1, [1.34, 1.46, 2.85], ["Boxeo al aire suave"]], "piloto-529-7b3a4f7592c7.json": [1, [-2.0, 1.56, 3.12], ["Abducción de cadera en polea con tobillera · pausa de dos segundos"]], "piloto-513-7fe5982b918b.json": [1, [1.4, 1.38, 2.25], ["Boxeo al aire sentado · ritmo suave"]], "piloto-520-8d9542c1a400.json": [1, [1.76, 1.45, 2.76], ["Salto de cuerda simulado · ritmo suave"]], "piloto-528-8fb1f56953dc.json": [1, [-2.0, 1.56, 3.12], ["Abducción de cadera en polea con tobillera"]], "piloto-518-915e0f5b5034.json": [1, [1.76, 1.45, 2.76], ["Salto de cuerda simulado"]], "piloto-514-9241241681a8.json": [1, [1.1, 1.47, 2.71], ["Boxeo al aire con pasos"]], "piloto-492-98244f36c8bd.json": [1, [-2.24, 1.24, 2.18], ["Flexión con empuje explosivo · con pausa de dos segundos"]], "piloto-516-98479ba5fe6f.json": [1, [1.1, 1.47, 2.71], ["Boxeo al aire con pasos · ritmo suave"]], "piloto-488-98a864f992ba.json": [1, [-2.24, 1.24, 2.18], ["Flexión unilateral con apoyo de mano auxiliar"]], "piloto-496-9fe5e1769104.json": [1, [-2.16, 1.37, 2.16], ["Flexión de recorrido ondulado · con retorno de tres segundos"]], "piloto-506-9ffc715baba8.json": [1, [-0.53, 1.5, 1.02], ["Secuencia de deslizamiento tendinoso de dedos"]], "piloto-504-a65e33abbb35.json": [1, [-1.85, 1.32, 2.52], ["Tracción diagonal alta en media rodilla"]], "piloto-511-a6d5da99d270.json": [1, [1.4, 1.38, 2.25], ["Boxeo al aire sentado"]], "piloto-526-a6f1f1aa97a2.json": [1, [1.35, 4.74, 11.14], ["Carrera shuttle 5–10–5"]], "piloto-486-b2a6c8731c67.json": [1, [2.03, 1.38, 2.65], ["Escalador con cambio de pies en vuelo"]], "piloto-527-baa6d56f5665.json": [1, [2.21, 5.14, 11.58], ["Recorrido de agilidad en T"]], "piloto-525-bf897ed4f402.json": [1, [-5.81, 3.5, 5.8], ["Sprint corto con aceleración y frenada"]], "piloto-500-c25ba56f26fd.json": [1, [-1.49, 1.75, 3.46], ["Balanceo de kettlebell a dos manos"]], "piloto-503-c806b5fb0b6c.json": [1, [-1.85, 1.32, 2.52], ["Elevación diagonal baja en media rodilla"]], "piloto-484-cdba28b17cda.json": [1, [2.03, 1.38, 2.65], ["Escalador lento · intervalos breves"]], "piloto-495-cf3ba396ed10.json": [1, [-2.16, 1.37, 2.16], ["Flexión de recorrido ondulado · con pausa de dos segundos"]], "piloto-507-d67bbbfbbc2d.json": [1, [2.03, 1.38, 2.65], ["Paso de pierna bajo el tronco desde cuadrupedia"]], "piloto-499-e50ca00d6577.json": [1, [-1.49, 1.75, 3.46], ["Cargada de kettlebell con base invertida"]], "piloto-498-e68f0697dfd6.json": [1, [-1.49, 1.75, 3.46], ["Press de kettlebell con base invertida"]], "piloto-489-f2086b078943.json": [1, [-2.24, 1.24, 2.18], ["Flexión unilateral con apoyo de mano auxiliar · con pausa de dos segundos"]], "piloto-524-fee3514b06c9.json": [1, [-3.43, 2.04, 2.53], ["Carrera hacia atrás controlada"]], "piloto-512-ffd452eee8eb.json": [1, [1.4, 1.38, 2.25], ["Boxeo al aire sentado · intervalos breves"]], "piloto-565-00ea95caffb0.json": [1, [2.38, 1.59, 3.09], ["Hip thrust en máquina de glúteo · pausa de dos segundos"]], "piloto-575-018d7ed589d1.json": [1, [1.64, 1.45, 2.1], ["Rotación controlada en máquina de torso · pausa de dos segundos"]], "piloto-568-077ca88ddb2c.json": [1, [1.64, 1.45, 2.1], ["Flexión abdominal en máquina"]], "piloto-548-0a6ba36d69dd.json": [1, [1.52, 1.55, 3.05], ["Flexión de cadera en polea con tobillera · pausa de dos segundos"]], "piloto-549-1449df41eeae.json": [1, [1.52, 1.55, 3.05], ["Flexión de cadera en polea con tobillera · retorno de tres segundos"]], "piloto-567-1c481d4d9dde.json": [1, [1.63, 1.61, 3.24], ["Sostén en anillas con giro externo"]], "piloto-563-211eb47a9e5c.json": [1, [2.38, 1.59, 3.09], ["Hip thrust en máquina Smith · retorno de tres segundos"]], "piloto-547-2381324cecbc.json": [1, [2.48, 1.5, 2.28], ["Buenos días con barra en espalda alta"]], "piloto-574-2383be2aacdb.json": [1, [1.64, 1.45, 2.1], ["Rotación controlada en máquina de torso"]], "piloto-569-31f757d47467.json": [1, [1.64, 1.45, 2.1], ["Flexión abdominal en máquina · pausa de dos segundos"]], "piloto-555-36f6c4c8a60b.json": [1, [2.4, 1.61, 2.55], ["Extensión de cadera entre piernas en polea · retorno de tres segundos"]], "piloto-559-3998119e2fab.json": [1, [2.47, 1.31, 2.38], ["Hip thrust con barra y banco · con pausa de dos segundos"]], "piloto-532-3cfbc775f59e.json": [1, [-2.0, 1.56, 3.12], ["Aducción de cadera en polea con tobillera · pausa de dos segundos"]], "piloto-560-43dd36af4eb3.json": [1, [2.47, 1.31, 2.38], ["Hip thrust con barra y banco · con retorno de tres segundos"]], "piloto-576-451c76757747.json": [1, [1.64, 1.45, 2.1], ["Rotación controlada en máquina de torso · retorno de tres segundos"]], "piloto-557-48eb182903c1.json": [1, [1.34, 1.46, 2.85], ["Boxeo al aire por intervalos"]], "piloto-573-499555e176b8.json": [1, [1.64, 1.45, 2.1], ["Extensión de tronco sentado en máquina · retorno de tres segundos"]], "piloto-558-4e32c686f210.json": [1, [2.47, 1.31, 2.38], ["Hip thrust con barra y banco"]], "piloto-577-523e6dfc06d1.json": [1, [-0.53, 1.5, 1.02], ["Oposición del pulgar a cada dedo"]], "piloto-570-526388f773c1.json": [1, [1.64, 1.45, 2.1], ["Flexión abdominal en máquina · retorno de tres segundos"]], "piloto-552-54ec082245b5.json": [1, [-1.84, 1.6, 3.13], ["Tracción diagonal de tronco en polea · con retorno de tres segundos"]], "piloto-537-5b2c11b05bf6.json": [1, [1.52, 1.55, 3.05], ["Flexión de cadera en polea con tobillera"]], "piloto-541-64d990e4fbe9.json": [1, [1.65, 1.48, 2.76], ["Press de hombros sentado con barra"]], "piloto-535-665e61dd52a9.json": [1, [2.53, 1.48, 2.16], ["Extensión de cadera en polea con tobillera · pausa de dos segundos"]], "piloto-554-69d84a80f5f3.json": [1, [2.4, 1.61, 2.55], ["Extensión de cadera entre piernas en polea · pausa de dos segundos"]], "piloto-530-6cb171c981b6.json": [1, [1.52, 1.55, 3.05], ["Abducción de cadera en polea con tobillera · retorno de tres segundos"]], "piloto-534-6f3cbd2d556e.json": [1, [2.53, 1.48, 2.16], ["Extensión de cadera en polea con tobillera"]], "piloto-561-7612e2b7b4d1.json": [1, [2.38, 1.59, 3.09], ["Hip thrust en máquina Smith"]], "piloto-556-89c4f4d28eeb.json": [1, [-1.31, 1.36, 2.05], ["Flexión de codo con resistencia propia sentado"]], "piloto-546-8f85a08536ce.json": [1, [2.31, 1.43, 2.48], ["Press de banca con barra y agarre cerrado · con retorno de tres segundos"]], "piloto-542-a060ae8bcc7b.json": [1, [1.65, 1.48, 2.76], ["Press de hombros sentado con barra · con pausa de dos segundos"]], "piloto-536-a5463a6f2f5f.json": [1, [2.53, 1.48, 2.16], ["Extensión de cadera en polea con tobillera · retorno de tres segundos"]], "piloto-540-ad7931da69af.json": [1, [1.71, 1.59, 3.34], ["Press militar de pie con barra · con retorno de tres segundos"]], "piloto-550-ae96804078b8.json": [1, [-1.84, 1.6, 3.13], ["Tracción diagonal de tronco en polea"]], "piloto-539-b612f508ca9c.json": [1, [1.71, 1.59, 3.34], ["Press militar de pie con barra · con pausa de dos segundos"]], "piloto-551-b644f7841e4c.json": [1, [-1.84, 1.6, 3.13], ["Tracción diagonal de tronco en polea · con pausa de dos segundos"]], "piloto-543-b898b0f80ff2.json": [1, [1.65, 1.48, 2.76], ["Press de hombros sentado con barra · con retorno de tres segundos"]], "piloto-544-bb5d31aa3c41.json": [1, [2.31, 1.43, 2.48], ["Press de banca con barra y agarre cerrado"]], "piloto-566-bf0ec48e75f0.json": [1, [2.38, 1.59, 3.09], ["Hip thrust en máquina de glúteo · retorno de tres segundos"]], "piloto-545-c7ea02a5bec1.json": [1, [2.31, 1.43, 2.48], ["Press de banca con barra y agarre cerrado · con pausa de dos segundos"]], "piloto-571-caf8c10dfdf2.json": [1, [1.64, 1.45, 2.1], ["Extensión de tronco sentado en máquina"]], "piloto-533-cb34873b83be.json": [1, [-2.0, 1.56, 3.12], ["Aducción de cadera en polea con tobillera · retorno de tres segundos"]], "piloto-553-d13da12101bc.json": [1, [2.4, 1.61, 2.55], ["Extensión de cadera entre piernas en polea"]], "piloto-562-d5e0c653233c.json": [1, [2.38, 1.59, 3.09], ["Hip thrust en máquina Smith · pausa de dos segundos"]], "piloto-572-d76aea3bfe76.json": [1, [1.64, 1.45, 2.1], ["Extensión de tronco sentado en máquina · pausa de dos segundos"]], "piloto-564-e7146931fe3d.json": [1, [2.38, 1.59, 3.09], ["Hip thrust en máquina de glúteo"]], "piloto-538-ee0e5a2ecdc5.json": [1, [1.71, 1.59, 3.34], ["Press militar de pie con barra"]], "piloto-531-fda7e695769d.json": [1, [-2.0, 1.56, 3.12], ["Aducción de cadera en polea con tobillera"]], "piloto-578-054fe6b4e83a.json": [1, [2.28, 1.48, 2.53], ["Press declinado con barra"]], "piloto-603-07b589f89c4b.json": [1, [2.27, 1.45, 2.43], ["Pedaleo en bicicleta reclinada · retorno de tres segundos"]], "piloto-622-088f17d40290.json": [1, [1.74, 1.74, 3.1], ["Dominada en máquina asistida"]], "piloto-601-0cb73b1393c4.json": [1, [2.27, 1.45, 2.43], ["Pedaleo en bicicleta reclinada"]], "piloto-602-1606260107bc.json": [1, [2.27, 1.45, 2.43], ["Pedaleo en bicicleta reclinada · pausa de dos segundos"]], "piloto-593-1906d767e8b5.json": [1, [1.21, 1.5, 2.51], ["Aducción de cadera en máquina · retorno de tres segundos"]], "piloto-615-26405f0c8390.json": [1, [3.23, 2.02, 2.43], ["Subida continua en escaladora de peldaños · retorno de tres segundos"]], "piloto-625-2f677dc9444b.json": [1, [2.23, 1.65, 2.76], ["Sentadilla dividida en Smith"]], "piloto-608-338024a868a9.json": [1, [2.48, 1.67, 2.28], ["Caminata rápida en cinta de gimnasio · con pausa de dos segundos"]], "piloto-617-3bf49a1f3533.json": [1, [2.32, 1.63, 2.55], ["Tracción en ergómetro de esquí · pausa de dos segundos"]], "piloto-587-3c597f02e750.json": [1, [2.0, 1.5, 2.47], ["Elevación de rodillas en silla romana"]], "piloto-580-40ff547cd7e6.json": [1, [2.28, 1.48, 2.53], ["Press declinado con barra · con retorno de tres segundos"]], "piloto-592-453d0af40a63.json": [1, [1.21, 1.5, 2.51], ["Aducción de cadera en máquina · pausa de dos segundos"]], "piloto-589-46a5348bc31b.json": [1, [1.21, 1.5, 2.51], ["Abducción de cadera en máquina · con pausa de dos segundos"]], "piloto-618-4d2dbb4e9e3a.json": [1, [2.32, 1.63, 2.55], ["Tracción en ergómetro de esquí · retorno de tres segundos"]], "piloto-584-4dacd0879114.json": [1, [1.56, 1.35, 2.21], ["Curl predicador en máquina"]], "piloto-606-53a04ec64810.json": [1, [2.3, 1.61, 2.44], ["Pedaleo y empuje alterno en bicicleta de aire · retorno de tres segundos"]], "piloto-621-6597d92f92db.json": [1, [-2.49, 1.55, 2.18], ["Press unilateral en landmine · con retorno de tres segundos"]], "piloto-607-710a0065149d.json": [1, [2.48, 1.67, 2.28], ["Caminata rápida en cinta de gimnasio"]], "piloto-590-76aadf422465.json": [1, [1.21, 1.5, 2.51], ["Abducción de cadera en máquina · con retorno de tres segundos"]], "piloto-581-86e8c495f197.json": [1, [1.56, 1.35, 2.21], ["Curl predicador con barra EZ"]], "piloto-611-882775179a55.json": [1, [2.48, 1.67, 2.28], ["Paso coordinado en elíptica · pausa de dos segundos"]], "piloto-595-9218426d18e4.json": [1, [-2.36, 1.46, 1.4], ["Extensión de cadera en máquina de glúteo · pausa de dos segundos"]], "piloto-623-94cf3a780006.json": [1, [1.74, 1.74, 3.1], ["Dominada en máquina asistida · pausa de dos segundos"]], "piloto-598-9c6e9a085632.json": [1, [2.26, 1.62, 2.34], ["Pedaleo en bicicleta estática"]], "piloto-599-9f0ff863b2de.json": [1, [2.26, 1.62, 2.34], ["Pedaleo en bicicleta estática · pausa de dos segundos"]], "piloto-605-afe0c7a536c0.json": [1, [2.3, 1.61, 2.44], ["Pedaleo y empuje alterno en bicicleta de aire · pausa de dos segundos"]], "piloto-585-b1a0e0786958.json": [1, [1.56, 1.35, 2.21], ["Curl predicador en máquina · pausa de dos segundos"]], "piloto-612-b40574ab7a53.json": [1, [2.48, 1.67, 2.28], ["Paso coordinado en elíptica · retorno de tres segundos"]], "piloto-614-b7403b46bc4f.json": [1, [3.23, 2.02, 2.43], ["Subida continua en escaladora de peldaños · pausa de dos segundos"]], "piloto-591-bab852af1f30.json": [1, [1.21, 1.5, 2.51], ["Aducción de cadera en máquina"]], "piloto-582-baf7fd094990.json": [1, [1.56, 1.35, 2.21], ["Curl predicador con barra EZ · con pausa de dos segundos"]], "piloto-594-bc38898b71ad.json": [1, [-2.36, 1.46, 1.4], ["Extensión de cadera en máquina de glúteo"]], "piloto-596-bcd0157621be.json": [1, [-2.36, 1.46, 1.4], ["Extensión de cadera en máquina de glúteo · retorno de tres segundos"]], "piloto-600-c35b8e27da0e.json": [1, [2.26, 1.62, 2.34], ["Pedaleo en bicicleta estática · retorno de tres segundos"]], "piloto-613-cea981d4b92b.json": [1, [3.23, 2.02, 2.43], ["Subida continua en escaladora de peldaños"]], "piloto-597-d3089b98d624.json": [1, [4.18, 2.01, 2.18], ["Arrastre de trineo hacia atrás"]], "piloto-586-d3379a7ef65a.json": [1, [1.56, 1.35, 2.21], ["Curl predicador en máquina · retorno de tres segundos"]], "piloto-610-dbdc41b015dd.json": [1, [2.48, 1.67, 2.28], ["Paso coordinado en elíptica"]], "piloto-604-e09de8aa998b.json": [1, [2.3, 1.61, 2.44], ["Pedaleo y empuje alterno en bicicleta de aire"]], "piloto-588-e221ebf5a65f.json": [1, [1.21, 1.5, 2.51], ["Abducción de cadera en máquina"]], "piloto-620-e273f23a2da2.json": [1, [-2.49, 1.55, 2.18], ["Press unilateral en landmine · con pausa de dos segundos"]], "piloto-619-e38dde3eb1d5.json": [1, [-2.49, 1.55, 2.18], ["Press unilateral en landmine"]], "piloto-579-e44edbf98648.json": [1, [2.28, 1.48, 2.53], ["Press declinado con barra · con pausa de dos segundos"]], "piloto-583-e6fc931f9954.json": [1, [1.56, 1.35, 2.21], ["Curl predicador con barra EZ · con retorno de tres segundos"]], "piloto-609-ef3ed31c5b3e.json": [1, [2.48, 1.67, 2.28], ["Caminata rápida en cinta de gimnasio · con retorno de tres segundos"]], "piloto-616-f07d35bf689e.json": [1, [2.32, 1.63, 2.55], ["Tracción en ergómetro de esquí"]], "piloto-624-f5858d33941e.json": [1, [1.74, 1.74, 3.1], ["Dominada en máquina asistida · retorno de tres segundos"]], "piloto-652-047f317ef08d.json": [1, [-2.13, 1.45, 2.42], ["Prensa de piernas unilateral"]], "piloto-666-04af19c9b425.json": [1, [1.94, 1.33, 1.81], ["Dorsiflexión en máquina de tibial anterior · retorno de tres segundos"]], "piloto-655-05738f8974d0.json": [1, [-2.58, 1.44, 1.27], ["Curl femoral de pie en máquina"]], "piloto-635-05e7019c56a1.json": [1, [2.48, 1.71, 2.38], ["Sentadilla en máquina de palanca en V · pausa de dos segundos"]], "piloto-667-085811bfaf7e.json": [1, [1.93, 1.22, 2.12], ["Curl nórdico femoral excéntrico"]], "piloto-656-0cf80c8d5645.json": [1, [-2.58, 1.44, 1.27], ["Curl femoral de pie en máquina · pausa de dos segundos"]], "piloto-653-193a1296a82a.json": [1, [-2.13, 1.45, 2.42], ["Prensa de piernas unilateral · pausa de dos segundos"]], "piloto-639-1b35f047e1f3.json": [1, [2.17, 1.55, 2.58], ["Sentadilla en máquina con cinturón · retorno de tres segundos"]], "piloto-658-1b994878bef7.json": [1, [2.69, 1.57, 2.23], ["Elevación de talones en máquina Smith"]], "piloto-645-1c2e8512076f.json": [1, [1.86, 1.45, 2.26], ["Curl femoral sentado en máquina · con retorno de tres segundos"]], "piloto-627-1ca01fefc545.json": [1, [2.23, 1.65, 2.76], ["Sentadilla dividida en Smith · retorno de tres segundos"]], "piloto-626-1de9c6dcffff.json": [1, [2.23, 1.65, 2.76], ["Sentadilla dividida en Smith · pausa de dos segundos"]], "piloto-664-2d1b3cd0a1e1.json": [1, [1.94, 1.33, 1.81], ["Dorsiflexión en máquina de tibial anterior"]], "piloto-661-33bf25cb1ec2.json": [1, [1.94, 1.33, 1.81], ["Elevación de talones en máquina sentado"]], "piloto-628-38cbe8055c15.json": [1, [2.22, 1.65, 2.71], ["Sentadilla en máquina Smith"]], "piloto-650-3b313535c7ad.json": [1, [2.32, 1.57, 2.29], ["Prensa de piernas a 45 grados · pausa de dos segundos"]], "piloto-663-450b24d65161.json": [1, [1.94, 1.33, 1.81], ["Elevación de talones en máquina sentado · retorno de tres segundos"]], "piloto-651-482d79cf2055.json": [1, [2.32, 1.57, 2.29], ["Prensa de piernas a 45 grados · retorno de tres segundos"]], "piloto-673-52e9cbec8124.json": [1, [1.88, 1.25, 2.25], ["Curl femoral tumbado en máquina · con retorno de tres segundos"]], "piloto-630-5e87d208114f.json": [1, [2.22, 1.65, 2.71], ["Sentadilla en máquina Smith · con retorno de tres segundos"]], "piloto-670-62e67ad9e681.json": [1, [1.92, 1.42, 2.03], ["Extensión de rodillas en máquina · con retorno de tres segundos"]], "piloto-657-7211fec34cdd.json": [1, [-2.58, 1.44, 1.27], ["Curl femoral de pie en máquina · retorno de tres segundos"]], "piloto-634-744fa75f9825.json": [1, [2.48, 1.71, 2.38], ["Sentadilla en máquina de palanca en V"]], "piloto-636-7fe6ff5b1a4c.json": [1, [2.48, 1.71, 2.38], ["Sentadilla en máquina de palanca en V · retorno de tres segundos"]], "piloto-669-801a98771ef9.json": [1, [1.92, 1.42, 2.03], ["Extensión de rodillas en máquina · con pausa de dos segundos"]], "piloto-631-8856244a71c1.json": [1, [2.48, 1.71, 2.38], ["Sentadilla en máquina hack"]], "piloto-672-88d19653b049.json": [1, [1.88, 1.25, 2.25], ["Curl femoral tumbado en máquina · con pausa de dos segundos"]], "piloto-649-90a06d239167.json": [1, [2.32, 1.57, 2.29], ["Prensa de piernas a 45 grados"]], "piloto-662-919ac26891da.json": [1, [1.94, 1.33, 1.81], ["Elevación de talones en máquina sentado · pausa de dos segundos"]], "piloto-632-95280c0b7e78.json": [1, [2.48, 1.71, 2.38], ["Sentadilla en máquina hack · con pausa de dos segundos"]], "piloto-629-95afcddde358.json": [1, [2.22, 1.65, 2.71], ["Sentadilla en máquina Smith · con pausa de dos segundos"]], "piloto-659-99b322956028.json": [1, [2.69, 1.57, 2.23], ["Elevación de talones en máquina Smith · con pausa de dos segundos"]], "piloto-637-a692b50ab635.json": [1, [2.17, 1.55, 2.58], ["Sentadilla en máquina con cinturón"]], "piloto-640-aaba64a9f7f1.json": [1, [2.76, 1.77, 2.62], ["Sentadilla en máquina péndulo"]], "piloto-643-ad9d81ca1813.json": [1, [1.86, 1.45, 2.26], ["Curl femoral sentado en máquina"]], "piloto-641-aef22e61fde4.json": [1, [2.76, 1.77, 2.62], ["Sentadilla en máquina péndulo · pausa de dos segundos"]], "piloto-642-afd3161664a9.json": [1, [2.76, 1.77, 2.62], ["Sentadilla en máquina péndulo · retorno de tres segundos"]], "piloto-654-bdfb4e045320.json": [1, [-2.13, 1.45, 2.42], ["Prensa de piernas unilateral · retorno de tres segundos"]], "piloto-671-bf885fca9e7c.json": [1, [1.88, 1.25, 2.25], ["Curl femoral tumbado en máquina"]], "piloto-646-c0fb5b22ec02.json": [1, [2.22, 1.45, 2.44], ["Prensa de piernas horizontal"]], "piloto-648-d78ec8aa4280.json": [1, [2.22, 1.45, 2.44], ["Prensa de piernas horizontal · con retorno de tres segundos"]], "piloto-633-dd55fe52c129.json": [1, [2.48, 1.71, 2.38], ["Sentadilla en máquina hack · con retorno de tres segundos"]], "piloto-644-edcd0384b5b6.json": [1, [1.86, 1.45, 2.26], ["Curl femoral sentado en máquina · con pausa de dos segundos"]], "piloto-647-f351226f7230.json": [1, [2.22, 1.45, 2.44], ["Prensa de piernas horizontal · con pausa de dos segundos"]], "piloto-665-f39cdaec9a7d.json": [1, [1.94, 1.33, 1.81], ["Dorsiflexión en máquina de tibial anterior · pausa de dos segundos"]], "piloto-660-f637a436b01b.json": [1, [2.69, 1.57, 2.23], ["Elevación de talones en máquina Smith · con retorno de tres segundos"]], "piloto-668-fc8d943d567b.json": [1, [1.92, 1.42, 2.03], ["Extensión de rodillas en máquina"]], "piloto-638-ff02b0dafa13.json": [1, [2.17, 1.55, 2.58], ["Sentadilla en máquina con cinturón · pausa de dos segundos"]], "piloto-674-067c28fbee70.json": [1, [2.33, 1.51, 2.15], ["Elevación de talones en máquina burro"]], "piloto-675-d921815e52b0.json": [1, [2.33, 1.51, 2.15], ["Elevación de talones en máquina burro · pausa de dos segundos"]], "piloto-676-3f0f3a51198d.json": [1, [2.33, 1.51, 2.15], ["Elevación de talones en máquina burro · retorno de tres segundos"]], "piloto-677-2407bbab5c33.json": [1, [2.08, 1.44, 2.22], ["Glute Ham Raise"]], "piloto-678-facca327e0be.json": [1, [4.28, 2.03, 2.29], ["Empuje de trineo lastrado"]], "piloto-679-823370c6b4d1.json": [1, [3.48, 2.3, 2.94], ["Ondas alternas con cuerdas de batalla"]], "piloto-680-2e4ccffe9dba.json": [1, [3.48, 2.3, 2.94], ["Ondas simultáneas con cuerdas de batalla"]], "piloto-681-b7b686bcf174.json": [1, [3.48, 2.3, 2.94], ["Golpes de potencia con cuerdas de batalla"]], "piloto-682-3fa9cea114db.json": [1, [3.48, 2.3, 2.94], ["Círculos externos con cuerdas de batalla"]], "piloto-683-984789519e42.json": [1, [3.37, 1.71, 2.87], ["Pase de pecho con balón medicinal a pared"]], "piloto-684-d7abf966cafc.json": [1, [2.5, 1.58, 2.46], ["Golpe descendente de balón medicinal"]], "piloto-685-b0a46b2b0d85.json": [1, [2.91, 1.78, 2.57], ["Lanzamiento de balón por debajo de la cintura"]], "piloto-686-91fa6b7d8855.json": [1, [2.5, 1.58, 2.46], ["Recepción lateral amortiguada de balón"]], "piloto-687-d909a0b18d94.json": [1, [3.37, 1.71, 2.87], ["Lanzamiento rotacional de balón a pared"]], "piloto-688-8865d6f14520.json": [1, [3.1, 1.74, 2.86], ["Flexiones en anillas"]], "piloto-689-6b8f9637dc64.json": [1, [2.35, 1.49, 2.47], ["Press landmine en media rodilla"]], "piloto-690-210fcbfba82a.json": [1, [3.21, 1.93, 3.49], ["Arrastre lateral de trineo"]], "piloto-691-cc2368c8f706.json": [1, [3.25, 1.65, 2.4], ["Tracción de trineo con cuerda sentado"]], "piloto-692-68a1d4c96ef6.json": [1, [2.6, 1.7, 2.8], ["Rotación de barra en landmine con pivote"]], "piloto-693-85af34a34e46.json": [1, [3.43, 2.24, 2.72], ["Lanzamiento posterior de balón sobre la cabeza"]], "piloto-694-ad6067961bd6.json": [1, [2.59, 1.63, 2.59], ["Hiperextensión inversa en máquina"]], "piloto-695-f8f8355b4fb0.json": [1, [2.89, 1.73, 2.55], ["Dragon flag completo"]], "piloto-696-e49aa9156b7c.json": [1, [2.89, 1.73, 2.55], ["Descenso de dragon flag con rodillas flexionadas"]], "piloto-697-153cf8cc8ae5.json": [1, [3.06, 1.72, 2.84], ["Extensión de hombros en suspensión con brazos rectos"]], "piloto-698-52e9e49bee0c.json": [1, [2.33, 1.62, 2.34], ["Deslizamiento neural cubital de brazo"]], "piloto-699-6cf5b01acbad.json": [1, [2.33, 1.62, 2.34], ["Deslizamiento neural mediano de brazo"]], "piloto-700-3289122945fc.json": [1, [2.17, 1.36, 1.98], ["Deslizamiento neural ciático sentado"]], "piloto-701-3c85b1c322ec.json": [1, [2.69, 1.4, 1.89], ["Deslizamiento neural peroneo tumbado"]], "piloto-702-e10dac7af531.json": [1, [0.45, 0.31, 0.57], ["Elevación disociada del dedo gordo"]], "piloto-703-b154cf4dda02.json": [1, [0.45, 0.31, 0.57], ["Acortamiento activo del arco plantar"]], "piloto-704-8552a86e6ac3.json": [1, [0.45, 0.31, 0.57], ["Recogida de toalla con los dedos del pie"]], "piloto-705-b01bae2a1377.json": [1, [-0.71, 0.34, 0.34], ["Extensión del dedo gordo en media rodilla"]], "piloto-706-42b6f292022b.json": [1, [2.5, 1.58, 2.46], ["Cargada de potencia con barra desde suspensión"]], "piloto-707-3457b222744a.json": [1, [2.5, 1.58, 2.46], ["Push jerk con barra"]], "piloto-708-c56ff96ef485.json": [1, [2.5, 1.58, 2.46], ["Flexión vertical de pino asistida contra pared"]], "piloto-709-ebf92f556846.json": [1, [4.34, 2.08, 2.95], ["Carrera corta resistida con arnés"]], "piloto-710-921f44bfe368.json": [1, [2.36, 1.6, 2.41], ["Peso muerto Jefferson con barra entre piernas"]], "piloto-711-479f24194702.json": [1, [3.44, 2.13, 2.84], ["Muscle-up estricto en barra"]], "piloto-712-214115886e98.json": [1, [-2.54, 1.49, 2.61], ["Medio levantamiento turco hasta puente"]], "piloto-713-b7555e747972.json": [1, [-2.54, 1.49, 2.61], ["Levantamiento turco completo"]], "piloto-714-abcf43010afe.json": [1, [2.51, 1.73, 2.56], ["Paso de kettlebell en figura de ocho"]], "zancada-lateral-deslizante-a9c28b41b1e0.json": [1, [3.04, 1.38, 2.47], ["Zancada lateral con disco deslizante"]], "soleo-con-apoyo-47596b6b8ede.json": [1, [3.04, 1.38, 2.47], ["Elevación de talones con rodillas flexionadas"]], "plancha-balanceo-pausa-dos-segundos-e68a397cf453.json": [1, [3.04, 1.38, 2.47], ["Plancha de antebrazos con balanceo corto · con pausa de dos segundos"]], "plancha-balanceo-retorno-tres-segundos-e79c0b831ee6.json": [1, [3.04, 1.38, 2.47], ["Plancha de antebrazos con balanceo corto · con retorno de tres segundos"]], "piloto-310-6c62ae1b0b0a.json": [1, [3.04, 1.38, 2.47], ["Recogida de rodillas sentado con apoyo"]], "piloto-311-4cafca9e3cfb.json": [1, [3.04, 1.38, 2.47], ["Recogida de rodillas sentado con apoyo · con pausa de dos segundos"]], "piloto-312-fe424825a6e6.json": [1, [3.04, 1.38, 2.47], ["Recogida de rodillas sentado con apoyo · con retorno de tres segundos"]], "piloto-313-c41a4aa1e2a2.json": [1, [3.04, 1.38, 2.47], ["Elevación abdominal en V"]], "piloto-314-6792d3aac19b.json": [1, [3.04, 1.38, 2.47], ["Elevación abdominal en V · con pausa de dos segundos"]], "piloto-315-962d55941903.json": [1, [3.04, 1.38, 2.47], ["Elevación abdominal en V · con retorno de tres segundos"]], "piloto-316-87b723bb8237.json": [1, [3.04, 1.38, 2.47], ["Plancha lateral con paso del brazo bajo el torso"]], "piloto-317-35d09a8c3280.json": [1, [3.04, 1.38, 2.47], ["Plancha lateral con paso del brazo bajo el torso · con pausa de dos segundos"]], "piloto-318-961a4af3684a.json": [1, [3.04, 1.38, 2.47], ["Plancha lateral con paso del brazo bajo el torso · con retorno de tres segundos"]], "piloto-319-8e7a4f0ae330.json": [1, [3.04, 1.38, 2.47], ["Plancha lateral con recogida de rodilla"]], "piloto-320-4fb5d9bbefa5.json": [1, [3.04, 1.38, 2.47], ["Plancha lateral con recogida de rodilla · con pausa de dos segundos"]], "piloto-321-31e3ae1d5551.json": [1, [3.04, 1.38, 2.47], ["Plancha lateral con recogida de rodilla · con retorno de tres segundos"]], "piloto-322-ae358cbfd491.json": [1, [3.04, 1.38, 2.47], ["Plancha lateral con abducción de pierna"]], "piloto-323-4966a989af02.json": [1, [3.04, 1.38, 2.47], ["Plancha lateral con abducción de pierna · pausa de dos segundos"]], "piloto-324-cc34f0f0b5be.json": [1, [3.04, 1.38, 2.47], ["Plancha lateral con abducción de pierna · retorno de tres segundos"]], "piloto-325-7d1c8b7aa439.json": [1, [3.04, 1.38, 2.47], ["Plancha lateral corta con elevación de pelvis"]], "piloto-326-6bf0bda54c4f.json": [1, [3.04, 1.38, 2.47], ["Plancha lateral corta con elevación de pelvis · pausa de dos segundos"]], "piloto-327-52c7c29274be.json": [1, [3.04, 1.38, 2.47], ["Plancha lateral corta con elevación de pelvis · retorno de tres segundos"]], "piloto-328-81ba8fe4837f.json": [1, [3.04, 1.38, 2.47], ["Plancha alta con saltos de apertura de pies"]], "piloto-329-f37e2f9ac23b.json": [1, [3.04, 1.38, 2.47], ["Plancha alta con saltos de apertura de pies · pausa de dos segundos"]], "piloto-330-977c6a5fd930.json": [1, [3.04, 1.38, 2.47], ["Plancha alta con saltos de apertura de pies · retorno de tres segundos"]], "piloto-331-cc3b2580a538.json": [1, [3.04, 1.38, 2.47], ["Apertura de manos sobre discos en plancha de rodillas"]], "piloto-332-0bbf0d1d3afe.json": [1, [3.04, 1.38, 2.47], ["Elevación de pelvis en plancha invertida"]], "piloto-333-7637f8214388.json": [1, [3.04, 1.38, 2.47], ["Elevación de pelvis en plancha invertida · con pausa de dos segundos"]], "piloto-334-3baa7c8f4488.json": [1, [3.04, 1.38, 2.47], ["Elevación de pelvis en plancha invertida · con retorno de tres segundos"]], "piloto-335-6bc8e858c8ff.json": [1, [3.04, 1.38, 2.47], ["Plancha invertida con rodilla alterna"]], "piloto-336-d226a93cef53.json": [1, [3.04, 1.38, 2.47], ["Plancha invertida con rodilla alterna · con pausa de dos segundos"]], "piloto-337-84b41220e473.json": [1, [3.04, 1.38, 2.47], ["Plancha invertida con rodilla alterna · con retorno de tres segundos"]]};
const oneShotDurations = {"zancada-caminando-ritmos-3712631e606d.json": {"Zancadas caminando": 8.133333333333333, "Zancadas caminando · con pausa de dos segundos": 12.133333333333333, "Zancadas caminando · con retorno de tres segundos": 10.866666666666667}, "sentadilla-paso-lateral-568a4fc666eb.json": {"Sentadilla y paso lateral · intervalos breves": 16.0}, "caminata-puntas-096377ebbf03.json": {"Caminata sobre puntas": 5.466666666666667}, "caminata-talones-170958dce45d.json": {"Caminata sobre talones": 5.466666666666667}, "piloto-360-4eb9fd100cf6.json": {"Paseo unilateral en rack frontal": 5.033333333333333}, "piloto-359-686e9d41c33f.json": {"Paseo de maleta unilateral": 5.033333333333333}, "piloto-358-f02d3c5aaf7d.json": {"Paseo con dos kettlebells en rack frontal": 5.033333333333333}, "piloto-388-0a93986a1ae5.json": {"Caminata de pasos cortos junto a pared": 15.5}, "piloto-390-1e65dd8917ce.json": {"Caminata de pasos cortos junto a pared · ritmo suave": 18.1}, "piloto-389-70532fcda920.json": {"Caminata de pasos cortos junto a pared · intervalos breves": 13.566666666666666}, "piloto-401-8193ed936244.json": {"Caminata continua en casa": 9.233333333333333}, "piloto-402-93cb4fea42a6.json": {"Caminata continua en casa · intervalos breves": 7.333333333333333}, "piloto-403-a26374126941.json": {"Caminata continua en casa · ritmo suave": 12.233333333333333}, "piloto-432-0e463ed84bea.json": {"Cruce carioca lateral en escalera": 6.133333333333334}, "piloto-418-11c43d605d8f.json": {"Salto corto hacia delante con aterrizaje estable": 4.566666666666666}, "piloto-420-2d15a521f1a8.json": {"Salto corto hacia delante con aterrizaje estable · retorno de tres segundos": 5.433333333333334}, "piloto-430-4470056572b3.json": {"Escalera de agilidad dentro-dentro-fuera-fuera": 7.866666666666666}, "piloto-419-630a9fc61ca0.json": {"Salto corto hacia delante con aterrizaje estable · pausa de dos segundos": 6.133333333333334}, "piloto-428-ca83fb277fe7.json": {"Caminata del granjero con mancuernas": 6.466666666666667}, "piloto-431-d8334df0bf89.json": {"Icky shuffle en escalera de agilidad": 8.166666666666666}, "piloto-445-24292990d789.json": {"Sujeción bilateral de mancuernas · intervalos breves": 10.4}, "piloto-446-3911723d72a5.json": {"Sujeción bilateral de mancuernas · ritmo suave": 6.4}, "piloto-457-4861a0e195f3.json": {"Paseo del camarero con carga elevada": 6.466666666666667}, "piloto-444-61473f0f5332.json": {"Sujeción bilateral de mancuernas": 7.266666666666667}, "piloto-480-071860916d5d.json": {"Caminata de cangrejo": 6.2}, "piloto-465-11c5d637f122.json": {"Sujeción unilateral de mancuerna · intervalos breves": 10.4}, "piloto-464-24801f11e766.json": {"Sujeción unilateral de mancuerna": 7.266666666666667}, "piloto-479-488d6e5e72a6.json": {"Marcha diagonal con minibanda": 5.133333333333334}, "piloto-478-b19ac015e7e5.json": {"Caminata lateral con minibanda": 6.5}, "piloto-481-de1cb75815a0.json": {"Caminata de cangrejo · con pausa de dos segundos": 8.2}, "piloto-466-ecdea9d89a44.json": {"Sujeción unilateral de mancuerna · ritmo suave": 6.4}, "piloto-491-22436e4053c6.json": {"Flexión con empuje explosivo": 3.8}, "piloto-497-30592bd62e8b.json": {"Burpee completo con transición al suelo": 5.7}, "piloto-487-37f8702dee1c.json": {"Caminata de oso": 5.866666666666666}, "piloto-490-3f1f408a6dd7.json": {"Flexión unilateral con apoyo de mano auxiliar · con retorno de tres segundos": 5.333333333333333}, "piloto-493-4ed591164690.json": {"Flexión con empuje explosivo · con retorno de tres segundos": 6.766666666666667}, "piloto-482-52b920e5b4f7.json": {"Caminata de cangrejo · con retorno de tres segundos": 8.2}, "piloto-492-98244f36c8bd.json": {"Flexión con empuje explosivo · con pausa de dos segundos": 5.7}, "piloto-488-98a864f992ba.json": {"Flexión unilateral con apoyo de mano auxiliar": 3.8}, "piloto-526-a6f1f1aa97a2.json": {"Carrera shuttle 5–10–5": 12.266666666666667}, "piloto-527-baa6d56f5665.json": {"Recorrido de agilidad en T": 20.3}, "piloto-525-bf897ed4f402.json": {"Sprint corto con aceleración y frenada": 5.866666666666666}, "piloto-489-f2086b078943.json": {"Flexión unilateral con apoyo de mano auxiliar · con pausa de dos segundos": 5.7}, "piloto-597-d3089b98d624.json": {"Arrastre de trineo hacia atrás": 5.733333333333333}, "piloto-678-facca327e0be.json": {"Empuje de trineo lastrado": 6.2}, "piloto-683-984789519e42.json": {"Pase de pecho con balón medicinal a pared": 3.033333333333333}, "piloto-684-d7abf966cafc.json": {"Golpe descendente de balón medicinal": 3.033333333333333}, "piloto-685-b0a46b2b0d85.json": {"Lanzamiento de balón por debajo de la cintura": 3.033333333333333}, "piloto-686-91fa6b7d8855.json": {"Recepción lateral amortiguada de balón": 3.033333333333333}, "piloto-687-d909a0b18d94.json": {"Lanzamiento rotacional de balón a pared": 3.033333333333333}, "piloto-690-210fcbfba82a.json": {"Arrastre lateral de trineo": 4.633333333333334}, "piloto-691-cc2368c8f706.json": {"Tracción de trineo con cuerda sentado": 4.233333333333333}, "piloto-693-85af34a34e46.json": {"Lanzamiento posterior de balón sobre la cabeza": 3.033333333333333}, "piloto-709-ebf92f556846.json": {"Carrera corta resistida con arnés": 2.966666666666667}, "piloto-713-b7555e747972.json": {"Levantamiento turco completo": 6.233333333333333}};
const oneShotDuration = Object.hasOwn(oneShotDurations,filename) && Object.hasOwn(oneShotDurations[filename],clipName)
  ? oneShotDurations[filename][clipName] : null;
const oneShot=oneShotDuration!==null;
let cursor=0, ended=false, freshFiniteClock=false;
function setFiniteEnd(value){
  if(ended===value)return;
  ended=value;
  if(presented)document.title=ended?'monarca-ended':'monarca-ready';
}
const frontObliqueChoices={"piloto-683-984789519e42.json":["Pase de pecho con balón medicinal a pared"],"gym-rope-tricep23-9a0b4859cbc7.json":["Extensión de tríceps con cuerda en polea","Extensión de tríceps con cuerda en polea · con pausa de dos segundos","Extensión de tríceps con cuerda en polea · con retorno de tres segundos"],"gym-cable-one-tricep23-3c694868a114.json":["Extensión unilateral de tríceps en polea","Extensión unilateral de tríceps en polea · con pausa de dos segundos","Extensión unilateral de tríceps en polea · con retorno de tres segundos"],"piloto-687-d909a0b18d94.json":["Lanzamiento rotacional de balón a pared"],"gym-reversedeck30-5b8cf65d1200.json":["Apertura posterior en máquina pec deck"],"gym-face-pull23-0ef95c80fedc.json":["Face pull con cuerda en polea","Face pull con cuerda en polea · con pausa de dos segundos","Face pull con cuerda en polea · con retorno de tres segundos"],"gym-lat-wide23-c91faf64fa29.json":["Jalón al pecho con agarre ancho"],"gym-lat-neutral23-867cc20d63e6.json":["Jalón al pecho con agarre neutro","Jalón al pecho con agarre neutro · con pausa de dos segundos","Jalón al pecho con agarre neutro · con retorno de tres segundos"],"gym-lat-under23-00efd9a1db66.json":["Jalón al pecho con agarre supino","Jalón al pecho con agarre supino · con pausa de dos segundos","Jalón al pecho con agarre supino · con retorno de tres segundos"],"gym-straight-pull23-2269f1342e1b.json":["Jalón con brazos rectos en polea"],"gym-cable-high-row23-e209ea3238c9.json":["Remo alto sentado en polea"],"gym-cable-row23-b2151534f3b9.json":["Remo sentado en polea con agarre neutro","Remo sentado en polea con agarre neutro · con pausa de dos segundos","Remo sentado en polea con agarre neutro · con retorno de tres segundos"],"gym-cable-one-row23-f1fdad756526.json":["Remo unilateral en polea de pie","Remo unilateral en polea de pie · con pausa de dos segundos","Remo unilateral en polea de pie · con retorno de tres segundos"]};
const frontOblique=frontObliqueChoices[filename]?.includes(clipName);
const portraitFitChoices={"dead-bug-ritmos-7c0c33966dc4.json":["Dead bug con extensión controlada","Extensión alterna de brazo y pierna · pausa de control","Extensión alterna de brazo y pierna · retorno lento"],"deadbug-639f99b51e8f.json":["Extensión alterna de brazo y pierna"],"altfloorpress-f24996c19ed0.json":["Press de suelo alterno"]};
const portraitFit=portraitFitChoices[filename]?.includes(clipName);
const posePreset=Object.prototype.hasOwnProperty.call(exactPosePresets,filename) && exactPosePresets[filename][2].includes(clipName)?exactPosePresets[filename]:null;
const safeHash = /^[a-f0-9]{64}$/;
const startupAngle = q.getAll('angle');
const initialAngle = startupAngle.length === 1 && startupAngle[0].length === 1 && /^[0-3]$/.test(startupAngle[0]) ? Number(startupAngle[0]) : 0;
const config = {playing: false, speed: 1, angle: initialAngle, mirror: false};
let mixer, action, model, camera, controls, clip, origin, radius, presented;
let requestRender = ()=>{};
const stage = new THREE.Scene();
function valid(x,n){return Number.isSafeInteger(x)&&x>=0&&x<=n;}
async function fetchLocal(path, mode) {
  const x = await fetch(path,{credentials:'omit',redirect:'error'});
  if(!x.ok) throw new Error('No se encuentra la demostración');
  return await x[mode]();
}
function assemble(data, packs) {
  const json = new TextEncoder().encode(data.json);
  if (json.length%4!==0 || json.length>3000000 || !valid(data.bytes,20000000)) throw new Error('Modelo inválido');
  const all=new Uint8Array(28+json.length+data.bytes), view=new DataView(all.buffer), start=28+json.length;
  for(const [position,group,offset,bytes] of data.parts){
    if(!valid(group,1)||!valid(offset,packs[group].length)||!valid(bytes,packs[group].length-offset)||
       !valid(position,data.bytes)||bytes>data.bytes-position) throw new Error('Segmento inválido');
    all.set(packs[group].subarray(offset,offset+bytes), start+position);
  }
  view.setUint32(0,0x46546c67,true);view.setUint32(4,2,true);view.setUint32(8,all.length,true);
  view.setUint32(12,json.length,true);view.setUint32(16,0x4e4f534a,true);all.set(json,20);
  view.setUint32(start-8,data.bytes,true);view.setUint32(start-4,0x004e4942,true);
  return all.buffer;
}
const footFocusMap={"piloto-702-e10dac7af531.json": ["Elevación disociada del dedo gordo", [0.14, 0.068, 0.05], [0.31, 0.242, 0.52]], "piloto-703-b154cf4dda02.json": ["Acortamiento activo del arco plantar", [0.14, 0.068, 0.05], [0.31, 0.242, 0.52]], "piloto-704-8552a86e6ac3.json": ["Recogida de toalla con los dedos del pie", [0.14, 0.068, 0.05], [0.31, 0.242, 0.52]], "piloto-705-b01bae2a1377.json": ["Extensión del dedo gordo en media rodilla", [-0.12, 0.24, -0.4], [-0.59, 0.1, 0.74]]};
const footFocus=Object.hasOwn(footFocusMap,filename)&&footFocusMap[filename][0]===clipName?footFocusMap[filename]:null;
function steer(angle) {
  if(!controls || !origin || !radius) return;
  if(footFocus && angle===1) {
    const aim=footFocus[1].slice();
    if(config.mirror) aim[0]*=-1;
    controls.target.set(...aim);
    const fit=Math.max(1,1.08*window.innerHeight/Math.max(1,window.innerWidth));
    const position=footFocus[2].slice();
    if(config.mirror) position[0]*=-1;
    camera.position.copy(controls.target).addScaledVector(new THREE.Vector3(...position),fit);
    controls.update();
    return;
  }
  if(handsCloseup && angle===0) {
    controls.target.set(0,.77,.20);
    const fit=Math.max(1,1.12*window.innerHeight/Math.max(1,window.innerWidth));
    camera.position.copy(controls.target).addScaledVector(new THREE.Vector3(.13,.43,.95),fit);
    controls.update();
    return;
  }
  if(pelvisCloseup && angle===1) {
    controls.target.set(0,.22,-.03);
    const fit=Math.max(1,1.05*window.innerHeight/Math.max(1,window.innerWidth));
    camera.position.copy(controls.target).addScaledVector(new THREE.Vector3(1,1.09,.90),fit);
    controls.update();
    return;
  }
  if((wristCloseup || wristDeviationCloseup) && angle===2) {
    controls.target.set(.235,wristDeviationCloseup?.805:.754,.15);
    const fit=Math.max(1,1.10*window.innerHeight/Math.max(1,window.innerWidth));
    camera.position.copy(controls.target).addScaledVector(new THREE.Vector3(.77,.30,wristDeviationCloseup?.57:.68),fit);
    controls.update();
    return;
  }
  if(detailId==='new46-doorpec' && angle===3) {
    controls.target.set(.03,1.06,0);
    const fit=Math.max(1,1.07*window.innerHeight/Math.max(1,window.innerWidth));
    camera.position.copy(controls.target).addScaledVector(new THREE.Vector3(-.68,.42,3.48),fit);
    controls.update();
    return;
  }
  if(detailId && detailId!=='new46-doorpec' && angle===2) {
    const plantar=detailId==='new46-bandplantar';
    controls.target.set(0,plantar?.38:.34,.65);
    const fit=Math.max(1,1.08*window.innerHeight/Math.max(1,window.innerWidth));
    camera.position.copy(controls.target).addScaledVector(new THREE.Vector3(plantar?.63:.08,plantar?.46:.46,plantar?1.15:1.94),fit);
    controls.update();
    return;
  }
  const vectors=[[.12,.22,1],[1,.19,.08],[.12,1,.16],[.10,.21,-1]];
  const a=frontOblique&&angle===0?[.92,.29,.46]:pressPolished&&angle===0?[1,.44,.72]:posePreset?.[0]===angle?posePreset[1]:bridgeOblique && angle===1?(frogSupportOblique?[.60,.85,.72]:[.85,.34,.64]):lungeOblique && angle===1?[.78,.18,.76]:curtsyDiagonal && angle===0?[.43,.18,.91]:(vectors[angle]||vectors[0]);
  camera.position.copy(origin).addScaledVector(new THREE.Vector3(...a).normalize(),radius);
  controls.target.copy(origin);controls.update();
}
window.monarcaSetControls = next => {
  if(!next || typeof next!=='object')return;
  // A terminal pose never implicitly rewinds when external UI repeats Play.
  const wasPlaying=config.playing;
  if(typeof next.playing==='boolean') config.playing=next.playing && !(oneShot && (ended || (clip && cursor===clip.duration)));
  if(oneShot && config.playing && !wasPlaying)freshFiniteClock=true;
  if(Number.isFinite(next.speed))config.speed=Math.max(.1,Math.min(2,next.speed));
  if(typeof next.mirror==='boolean') config.mirror=next.mirror;
  if(Number.isInteger(next.angle) && next.angle>=0 && next.angle<=3 && next.angle!==config.angle){
    config.angle=next.angle;steer(config.angle);
  }
  if(model)model.scale.x=config.mirror?-1:1;
  if(action && Number.isFinite(next.progress)) {
    if(oneShot){
      const p=Math.max(0,Math.min(1,next.progress));
      if(!ended || next.progress===0){
        cursor=clip.duration*p;
        setFiniteEnd(p===1);
        if(p===0 && next.playing===true){config.playing=true;freshFiniteClock=true;}
        if(ended)config.playing=false;
        poseAt(cursor);
      }
    }else{
      action.time=Math.max(0,Math.min(1,next.progress))*(clip.duration-.0001);
      mixer.update(0);
    }
  }
  requestRender();
};
function poseAt(seconds) {
  action.enabled=true;
  action.paused=false;
  action.time=seconds;
  mixer.update(0);
}
async function initialize(){
  if(!safeFile.test(filename)||!clipName||clipName.length>240)throw new Error('Ficha inválida');
  const data = await fetchLocal('models/'+filename,'json');
  if(!Array.isArray(data.pack)||data.pack.length!==2||!data.pack.every(v=>safeHash.test(v)))throw new Error('Paquete inválido');
  const chunks=await Promise.all(data.pack.map(async key=>new Uint8Array(await fetchLocal('chunks/'+key+'.bin','arrayBuffer'))));
  const loader=new GLTFLoader();
  const gltf=await loader.parseAsync(assemble(data,chunks), new URL('./',location).href);
  clip=gltf.animations.find(a=>a.name===clipName);
  if(!clip)throw new Error('El clip no coincide');
  model=gltf.scene;
  if(filename==="piloto-714-abcf43010afe.json" && clip.name==="Paso de kettlebell en figura de ocho"){clip=bakeFigureEightGrip(model,clip);document.documentElement.dataset.figureEightGrip="on";}
  if(hipBarContactChoices[filename]===clip.name){
    clip=bakeHipBarContact(model,clip);
    document.documentElement.dataset.hipBarContact="on";
  }
  const loopWindow=exactLoopWindows[filename];
  if(!oneShot&&loopWindow?.[0]===clip.name){
    clip=cropEquivalentLoop(clip,loopWindow[1],loopWindow[2]);
    document.documentElement.dataset.loopWindow='on';
  }
  const exactPullGrip={'piloto-553-d13da12101bc.json':'Extensión de cadera entre piernas en polea','piloto-554-69d84a80f5f3.json':'Extensión de cadera entre piernas en polea · pausa de dos segundos','piloto-555-36f6c4c8a60b.json':'Extensión de cadera entre piernas en polea · retorno de tres segundos'};
  if(exactPullGrip[filename]===clip.name){
    clip=bakePullThroughGrip(model,clip);
    document.documentElement.dataset.pullGripContinuity='on';
  }
  if(frontOblique)document.documentElement.dataset.frontOblique="on";
  if(portraitFit)document.documentElement.dataset.portraitFit="on";
  if(finishedLook){
    const info=polishBody(model);
    if(info.garments>0)document.documentElement.dataset.bodyFinish='on';
  }
  stage.add(model);
  function microFinish(m,label,frequency,amount){
    m.customProgramCacheKey=()=>label;
    m.onBeforeCompile=s=>{
      const v='varying vec3 pressSurface;\n';
      s.vertexShader=v+s.vertexShader.replace('#include <begin_vertex>','#include <begin_vertex>\npressSurface=position;');
      s.fragmentShader=v+s.fragmentShader.replace('#include <color_fragment>',
        '#include <color_fragment>\nvec3 ps=pressSurface*'+frequency+';\n'+
        'float fade=1.-smoothstep(.24,1.9,max(length(dFdx(ps)),length(dFdy(ps))));\n'+
        'float stipple=cos(ps.x+sin(ps.y*.39))*sin(ps.y+cos(ps.z*.91))*cos(ps.z+ps.x*.42);\n'+
        'diffuseColor.rgb*=1.+stipple*fade*'+amount+';');
    };
    return m;
  }

  if(finishedLook){
    model.traverse(o=>{
      if(!o.isMesh)return;
      o.castShadow=true;
      const tune=base=>{
        const name=base?.name??'';
        if(!/^(Mancuerna|Zapatilla|Banco|Colchoneta|Agarre|Kettlebell|Polea|Paralelas) · |acero|caucho|goma|tapizado|empuñadura/i.test(name)||!base.isMeshStandardMaterial)return base;
        const m=base.clone();
        if(name.includes('acero cepillado')){m.metalness=.36;m.roughness=.43;m.color.set(0xb2b8bc);microFinish(m,'press-brushed-steel-r2','1850.0','0.13');}
        if(name.includes('caucho')){m.metalness=0;m.roughness=.89;microFinish(m,'press-rubber-r2','1160.0','0.08');}
        if(name.includes('entresuela')||name.includes('tapizado')){m.metalness=0;m.roughness=.89;}
        if(name.startsWith('Colchoneta')){m.roughness=.93;microFinish(m,'catalog-mat-v1','1600.0','0.065');}
        else if(!/^Mancuerna · /.test(name) && /acero|metal|barra eje|barra camisa/i.test(name)){m.roughness=Math.max(.45,Math.min(.82,m.roughness));microFinish(m,'catalog-steel-v1','1400.0','0.065');}
        else if(!/^Mancuerna · |^Zapatilla · /.test(name) && /caucho|goma|agarre mate/i.test(name)){m.metalness=0;m.roughness=.92;microFinish(m,'catalog-rubber-v1','1300.0','0.062');}
        return m;
      };
      o.material=Array.isArray(o.material)?o.material.map(tune):tune(o.material);
    });
  }

  if(oneShot && Math.abs(clip.duration-oneShotDuration)>.035)throw new Error('La duración del movimiento finito no coincide');
  mixer=new THREE.AnimationMixer(model);
  action=mixer.clipAction(clip).setLoop(oneShot?THREE.LoopOnce:THREE.LoopRepeat,oneShot?1:Infinity);
  action.clampWhenFinished=oneShot;
  action.play();
  const renderer=new THREE.WebGLRenderer({alpha:false,antialias:pressPolished,powerPreference:'low-power'});
  renderer.setPixelRatio(Math.min(devicePixelRatio,1.15));
  if(pressPolished){renderer.shadowMap.enabled=true;renderer.shadowMap.type=THREE.PCFShadowMap;}
  renderer.setClearColor(finishedLook?0x1a2430:0x171e29);
  renderer.toneMapping=THREE.ACESFilmicToneMapping;renderer.toneMappingExposure=finishedLook?1.15:1.22;
  // Keep the off-screen GL buffer and the composited Android presentation separate.
  // WebView can draw a completely valid GL frame without presenting its GPU canvas.
  const display=document.createElement('canvas');
  display.dataset.monarcaDisplay="on";
  const pixels=display.getContext('2d',{alpha:false,willReadFrequently:true});
  if(!pixels) throw new Error('No se pudo crear la superficie de presentación');
  const gl=renderer.getContext();
  let presentation,rgba,row;
  renderer.domElement.style.display='none';
  document.body.append(renderer.domElement,display);
  renderer.domElement.addEventListener('webglcontextlost',()=>{document.title='monarca-error';presented=false;});
  camera=new THREE.PerspectiveCamera(43,1,.025,45);
  controls=new OrbitControls(camera,display);controls.enableDamping=!oneShot; // Retain the exact manual orbit during finite rewinds.controls.enablePan=false;
  let mat;
  if(pressPolished){
    stage.add(new THREE.HemisphereLight(0xe5effe,0x5a626e,1.86));
    const key=new THREE.DirectionalLight(0xffeee0,2.22);key.position.set(2.6,4.5,2.0);stage.add(key);
    key.castShadow=true;key.shadow.mapSize.set(1024,1024);key.shadow.radius=2.3;key.shadow.bias=-.00034;key.shadow.normalBias=.012;
    key.shadow.camera.left=-1.8;key.shadow.camera.right=1.8;key.shadow.camera.top=1.7;key.shadow.camera.bottom=-1.7;
    key.shadow.camera.near=.1;key.shadow.camera.far=9;
    const rim=new THREE.DirectionalLight(0xbed6f9,1.10);rim.position.set(-2,2,-2);stage.add(rim);
    stage.fog=new THREE.Fog(0x1a2430,4.5,13);
    const matSurface=microFinish(new THREE.MeshStandardMaterial({color:0x344955,roughness:.94}),'press-mat-r2','1830.0','0.065');
    mat=new THREE.Mesh(new THREE.BoxGeometry(1, .010, 1),matSurface);mat.receiveShadow=true;mat.position.y=-.0065;stage.add(mat);
  }else if(finishedLook){
    stage.add(new THREE.HemisphereLight(0xe5effe,0x5a626e,1.86));
    const key=new THREE.DirectionalLight(0xffeee0,2.22);
    key.position.set(2.6,4.5,2.0);stage.add(key);
    const rim=new THREE.DirectionalLight(0xbed6f9,1.10);rim.position.set(-2,2,-2);stage.add(rim);
  }else{
    stage.add(new THREE.HemisphereLight(0xddeaff,0x526279,2.2));
    const light=new THREE.DirectionalLight(0xffeee2,2.15);light.position.set(2,4,3);stage.add(light);
    const rl=new THREE.DirectionalLight(0x8cb9ee,1.25);rl.position.set(-3,1.9,-2);stage.add(rl);

  }
  const bounds=new THREE.Box3();
  const exactHighReach = filename==='press-hombros-repeticion-y-media-00c8fba14cc2.json' && clipName==='Press de hombros de una repetición y media';
  // Include both top positions when fitting this exact clip. At half height the
  // dumbbells are lower than the fit sample used by the usual neutral view.
  const exactChairSquat = filename==='sentadilla-a-silla-5a71fdfef371.json' && posePreset!==null;
  const exactFullFrame={"piloto-695-f8f8355b4fb0.json":"Dragon flag completo","piloto-711-479f24194702.json":"Muscle-up estricto en barra","piloto-696-e49aa9156b7c.json":"Descenso de dragon flag con rodillas flexionadas","piloto-500-c25ba56f26fd.json":"Balanceo de kettlebell a dos manos"}[filename]===clipName;
  const fitPhases = exactFullFrame?[0,.08,.16,.24,.32,.40,.48,.56,.64,.72,.80,.88,.96]:pressPolished?[0,.13,.26,.39,.52,.65,.78,.91]:oneShot?[0,.16,.33,.5,.66,.83,1]:exactHighReach?[0,.314,.44,.707]:exactChairSquat?[0,.38,.50,.60]:[0,.44];
  for(const fraction of fitPhases){
    action.time=clip.duration*fraction;mixer.update(0);
    model.updateMatrixWorld(true);bounds.union(new THREE.Box3().setFromObject(model,oneShot||exactFullFrame));
  }
  if(bounds.isEmpty())throw new Error('Modelo sin malla');
  renderer.setClearColor(0x26333e);
  action.time=0;mixer.update(0);
  model.scale.x=config.mirror?-1:1;
  origin=bounds.getCenter(new THREE.Vector3());
  const size=bounds.getSize(new THREE.Vector3());
  if(mat){
    mat.scale.set(Math.max(size.x+.12,.92),1,Math.max(size.z+.14,1.92));
    mat.position.x=origin.x;mat.position.z=origin.z;
  }
  radius=Math.max(size.y*1.80,size.x*1.78,size.z*1.60,2.15);
  if(exactFullFrame) { radius*=1.08; document.documentElement.dataset.fullFrame='on'; }
  if(pressPolished) radius*=.99;
  if (exactChairSquat) { radius *= 1.20; origin.y += .06; } // Keep head, chair and both shoes within the first view.
  if (oneShot) radius *= 1.13;
  if (exactHighReach) radius *= 1.09; // Preserve a margin over the dumbbells at full reach.
  addCatalogGym(stage,bounds,finishedLook,radius);
  controls.minDistance=(handsCloseup || pelvisCloseup || wristCloseup || wristDeviationCloseup || detailId || footFocus)?.38:radius*.42;controls.maxDistance=radius*3.0;steer(config.angle);
  const profile=finishedLook&&Object.hasOwn(gripProfiles,filename)&&Object.hasOwn(gripProfiles[filename],clipName)?gripProfiles[filename][clipName]:null;
  const finishGrip=profile?calibratedGrip(model,profile):null;
  const classicCurlClip = (filename==='mancuernas-0f1c8c1ac4f0.json' && clipName==='Curl con mancuernas') ||
    (filename==='mancuernas-tempo-98841d0f1686.json' && [
      'Flexión de bíceps con mancuernas · pausa de control',
      'Flexión de bíceps con mancuernas · retorno lento'
    ].includes(clipName));
  const correctCurl = classicCurlClip ? classicCurlClearance(model) : null;
  if(correctCurl)document.documentElement.dataset.curlClearance='on';
  const legSettings=testedLegClearance[filename]?.[clipName];
  const preventLegOverlap=legSettings?bindLegClearance(model,clip,legSettings):null;
  if(preventLegOverlap)document.documentElement.dataset.legClearance='on';
  if(finishGrip)document.documentElement.dataset.gripFinish='on';
  let frame=0,last=0,dirty=true;
  requestRender=()=>{
    dirty=true;
    if(presented&&!frame)frame=requestAnimationFrame(render);
  };
  function render(now){
    frame=0;
    if(!presented)return;
    if(!dirty&&now-last<32){
      if(config.playing)frame=requestAnimationFrame(render);
      return;
    }
    const dt=last?Math.min(.10,(now-last)/1000):0;
    last=now; dirty=false;
    let reachedEnd=false;
    if(config.playing){
      if(oneShot){
        cursor=Math.min(clip.duration,cursor+(freshFiniteClock?0:dt)*config.speed);
        freshFiniteClock=false;
        poseAt(cursor);
        if(cursor===clip.duration){reachedEnd=true;config.playing=false;}
      }else mixer.update(dt*config.speed);
    }
    if(correctCurl)correctCurl();
    if(preventLegOverlap)preventLegOverlap(action.time);
    if(finishGrip)finishGrip();
    controls.update();
    renderer.render(stage,camera);
    if(presentation){
      const stride=presentation.width*4;
      gl.readPixels(0,0,presentation.width,presentation.height,gl.RGBA,gl.UNSIGNED_BYTE,rgba);
      for(let y=0;y<Math.floor(presentation.height/2);y++){
        const top=y*stride,bottom=(presentation.height-y-1)*stride;
        row.set(rgba.subarray(top,top+stride));
        rgba.copyWithin(top,bottom,bottom+stride);
        rgba.set(row,bottom);
      }
      pixels.putImageData(presentation,0,0);
    }
    // Present the terminal pose before Compose switches from Pause to Replay.
    // Hold it for one compositor frame without advancing the animation clock.
    if(reachedEnd) requestAnimationFrame(()=>{
      if(!presented || cursor!==clip.duration || config.playing)return;
      setFiniteEnd(true);
      requestRender();
    });
    if(config.playing&&!frame)frame=requestAnimationFrame(render);
  }
  const resize=()=>{
    const w=document.documentElement.clientWidth,h=document.documentElement.clientHeight;
    if(w&&h){
      camera.aspect=w/h;
      if(portraitFit)camera.zoom=Math.min(1,camera.aspect/(filename==="altfloorpress-f24996c19ed0.json"?.94:1.62));
      camera.updateProjectionMatrix();
      renderer.setPixelRatio(Math.min(devicePixelRatio,1.15,1024/Math.max(w,h)));
      renderer.setSize(w,h,false);
      const surfaceWidth=gl.drawingBufferWidth,surfaceHeight=gl.drawingBufferHeight;
      display.style.width=w+'px';display.style.height=h+'px';
      if(!presentation||presentation.width!==surfaceWidth||presentation.height!==surfaceHeight){
        display.width=surfaceWidth;display.height=surfaceHeight;
        presentation=pixels.createImageData(surfaceWidth,surfaceHeight);
        rgba=new Uint8Array(presentation.data.buffer);
        row=new Uint8Array(surfaceWidth*4);
      }
      requestRender();
    }
  };
  controls.addEventListener('change',requestRender);
  window.addEventListener('resize',resize);
  resize();
  presented=true;render(performance.now());document.title=ended?'monarca-ended':'monarca-ready';

}
initialize().catch(e => { console.error('Monarca3D: '+String(e)); document.title='monarca-error'; });
