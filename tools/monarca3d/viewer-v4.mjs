import * as THREE from 'three';
import {GLTFLoader} from 'three/addons/loaders/GLTFLoader.js';
import {OrbitControls} from 'three/addons/controls/OrbitControls.js';

// The native app retains its local-only URL, playback, mirror and camera contract.
// V4 geometry and motion are already approved; never apply the old avatar patches.
const p=new URLSearchParams(location.search),file=p.get('file')||'',name=p.get('clip')||'';
const localFile=/^v4-[A-Za-z0-9_-]{1,110}\.json$/,hash=/^[a-f0-9]{64}$/;
const cfg={playing:false,mirror:p.get('mirror')==='true',angle:/^[0-3]$/.test(p.get('angle'))?+p.get('angle'):0,speed:1};
let mixer,action,clip,model,renderer,camera,orbit,scene,bounds,center,frame=0,last=0,ready=false,once=false,ended=false,cursor=0,fresh=false,dirty=true;
const ds=document.documentElement.dataset;
function renderable(){return ready&&renderer&&scene&&camera}
function requestRender(){dirty=true;if(renderable()&&!frame)frame=requestAnimationFrame(render)}
function setEnd(v){ended=v;ds.ended=String(v);if(ready)document.title=v?'monarca-ended':'monarca-ready'}
function poseAt(t){action.enabled=true;action.paused=false;action.time=t;mixer.update(0);model.updateMatrixWorld(true);ds.progress=String(t/clip.duration)}
window.monarcaSetControls=next=>{
 if(!next||typeof next!=='object')return;
 const was=cfg.playing;
 if(typeof next.playing==='boolean')cfg.playing=next.playing&&!(once&&ended);
 if(Number.isFinite(next.speed))cfg.speed=Math.max(.1,Math.min(2,next.speed));
 if(typeof next.mirror==='boolean')cfg.mirror=next.mirror;
 if(Number.isInteger(next.angle)&&next.angle>=0&&next.angle<=3&&next.angle!==cfg.angle){cfg.angle=next.angle;if(camera)steer(cfg.angle);}
 if(model)model.scale.x=cfg.mirror?-1:1;
 if(action&&Number.isFinite(next.progress)){
  const fraction=Math.min(1,Math.max(0,next.progress));
  if(once){if(!ended||fraction===0){cursor=clip.duration*fraction;setEnd(fraction===1);if(fraction===0&&next.playing===true){cfg.playing=true;fresh=true;}if(ended)cfg.playing=false;poseAt(cursor);}}
  else{action.time=Math.min(clip.duration-.000001,clip.duration*fraction);mixer.update(0);ds.progress=String(fraction);}
 }
 if(once&&!was&&cfg.playing)fresh=true;
 requestRender();
};
async function get(path,mode){
 const response=await fetch(path,{credentials:'omit',redirect:'error'});
 if(!response.ok)throw Error('Recurso 3D no disponible');return response[mode]();
}
const bounded=(x,n)=>Number.isSafeInteger(x)&&x>=0&&x<=n;
function assemble(d,packs){
 const j=new TextEncoder().encode(d.json);
 if(j.length%4||j.length>3000000||!bounded(d.bytes,20000000))throw Error('Modelo V4 inválido');
 const buffer=new Uint8Array(28+j.length+d.bytes),view=new DataView(buffer.buffer),start=28+j.length;
 view.setUint32(0,0x46546c67,true);view.setUint32(4,2,true);view.setUint32(8,buffer.length,true);view.setUint32(12,j.length,true);view.setUint32(16,0x4e4f534a,true);
 buffer.set(j,20);view.setUint32(start-8,d.bytes,true);view.setUint32(start-4,0x004e4942,true);
 for(const [pos,group,off,len] of d.parts){
  if(!bounded(group,1)||!bounded(pos,d.bytes)||!bounded(len,d.bytes-pos)||!bounded(off,packs[group].length)||len>packs[group].length-off)throw Error('Segmento inválido');
  buffer.set(packs[group].subarray(off,off+len),start+pos);
 }
 return buffer.buffer;
}
function addCircle(box){
 const size=box.getSize(new THREE.Vector3()),c=box.getCenter(new THREE.Vector3()),r=Math.max(.54,Math.max(size.x,size.z)*.55);
 const circle=new THREE.Group();circle.position.set(c.x,-.012,c.z);
 function plane(geometry,color,opacity,y=0){const m=new THREE.Mesh(geometry,new THREE.MeshBasicMaterial({color,transparent:true,opacity,depthWrite:false,side:THREE.DoubleSide}));m.rotation.x=-Math.PI/2;m.position.y=y;circle.add(m);}
 plane(new THREE.CircleGeometry(r,96),0x1d8fa1,.09);plane(new THREE.RingGeometry(r*.993,r*1.007,128),0x69d6dd,.7,.001);plane(new THREE.RingGeometry(r*1.034,r*1.048,128),0x3c9eb0,.35,.001);
 const v=[];for(let i=0;i<48;i++){const a=i*Math.PI/24,ra=r*.93,rb=r*(i%4===0?.96:.945);v.push(Math.cos(a)*ra,.002,Math.sin(a)*ra,Math.cos(a)*rb,.002,Math.sin(a)*rb)}
 const g=new THREE.BufferGeometry();g.setAttribute('position',new THREE.Float32BufferAttribute(v,3));circle.add(new THREE.LineSegments(g,new THREE.LineBasicMaterial({color:0x70d4db,transparent:true,opacity:.53})));
 scene.add(circle);ds.circle='on';
}
function steer(i){
 if(!bounds)return;
 const vectors=[[.25,.20,1],[1,.10,.06],[.001,1,.001],[.10,.21,-1]],d=new THREE.Vector3(...vectors[i]).normalize();
 const right=new THREE.Vector3().crossVectors(new THREE.Vector3(0,1,0),d).normalize();if(right.lengthSq()<.001)right.set(1,0,0);
 const up=new THREE.Vector3().crossVectors(d,right).normalize(),half=bounds.getSize(new THREE.Vector3()).multiplyScalar(.5);
 const vf=Math.tan(THREE.MathUtils.degToRad(camera.fov/2)),hf=vf*Math.max(.1,camera.aspect);
 let m=0;for(const a of [-1,1])for(const b of [-1,1])for(const c of [-1,1]){
  const v=new THREE.Vector3(a*half.x,b*half.y,c*half.z);m=Math.max(m,v.dot(d)+Math.abs(v.dot(right))/hf,v.dot(d)+Math.abs(v.dot(up))/vf);
 }
 const dist=Math.max(1.55,m*1.12);
 camera.position.copy(center).addScaledVector(d,dist);orbit.target.copy(center);orbit.minDistance=Math.max(.3,dist*.2);orbit.maxDistance=dist*3.2;orbit.update();
}
let firstSize=true,nativeViewport=null;
window.monarcaSetViewport=(w,h)=>{
 if(!Number.isFinite(w)||!Number.isFinite(h)||w<1||h<1||w>4096||h>4096)return;
 nativeViewport=[Math.round(w),Math.round(h)];
 if(renderer&&camera&&orbit)resize();
};
function resize(){
 const w=nativeViewport?.[0]||Math.max(1,document.documentElement.clientWidth),h=nativeViewport?.[1]||Math.max(1,document.documentElement.clientHeight);
 // Android WebView can report a valid innerHeight and a zero-height body.
 // Its overflow:hidden then clips the canvas even when WebGL drew pixels.
 if(nativeViewport){for(const node of [document.documentElement,document.body]){node.style.width=w+'px';node.style.height=h+'px';}}
 const canvas=renderer.domElement;
 canvas.style.width=w+'px';canvas.style.height=h+'px';
 camera.aspect=w/h;camera.updateProjectionMatrix();
 renderer.setSize(w,h,true);
 if(firstSize){steer(cfg.angle);firstSize=false;}requestRender();
}
function render(now){
 frame=0;if(!renderable())return;
 const dt=last?Math.min(.10,(now-last)/1000):0;last=now;dirty=false;
 let reached=false;
 if(cfg.playing){
  if(once){cursor=Math.min(clip.duration,cursor+(fresh?0:dt)*cfg.speed);fresh=false;poseAt(cursor);if(cursor>=clip.duration){cfg.playing=false;reached=true;}}
  else{mixer.update(dt*cfg.speed);ds.progress=String(action.time/clip.duration);}
 }
 orbit.update();renderer.render(scene,camera);
 if(reached)requestAnimationFrame(()=>{if(!cfg.playing&&cursor===clip.duration){setEnd(true);requestRender();}});
 if(cfg.playing&&!frame)frame=requestAnimationFrame(render);
}
async function initialize(){
 if(!localFile.test(file)||!name||name.length>300)throw Error('Ficha inválida');
 const d=await get('models/'+file,'json');
 if(!d.v4||file!=='v4-'+d.id+'.json'||!Array.isArray(d.pack)||d.pack.length!==2||!d.pack.every(x=>hash.test(x)))throw Error('Paquete inválido');
 const packs=await Promise.all(d.pack.map(async h=>new Uint8Array(await get('chunks/'+h+'.bin','arrayBuffer'))));
 const gltf=await new GLTFLoader().parseAsync(assemble(d,packs),new URL('./',location).href);
 clip=gltf.animations.find(x=>x.name===name);if(!clip||clip.duration<=0)throw Error('El clip no coincide');
 model=gltf.scene;model.traverse(o=>{if(o.isMesh)o.frustumCulled=false});
 once=!!d.once;ds.catalogAvatar='v4';ds.assetId=d.id;ds.duration=String(clip.duration);ds.finite=String(once);
 scene=new THREE.Scene();scene.add(model);
 renderer=new THREE.WebGLRenderer({antialias:true,alpha:false,powerPreference:'low-power'});renderer.setPixelRatio(Math.min(devicePixelRatio,1.5));renderer.setClearColor(0x1a303c);renderer.outputColorSpace=THREE.SRGBColorSpace;renderer.toneMapping=THREE.NoToneMapping;
 document.body.append(renderer.domElement);renderer.domElement.addEventListener('webglcontextlost',()=>{ready=false;document.title='monarca-error'});
 camera=new THREE.PerspectiveCamera(37,1,.015,150);orbit=new OrbitControls(camera,renderer.domElement);orbit.enableDamping=false;orbit.enablePan=false;orbit.rotateSpeed=.7;
 scene.add(new THREE.HemisphereLight(0xe7f4ff,0x7b8588,2.2));for(const [x,y,z,c,w] of [[3,6,4,0xfff1e1,3.15],[-4,3,-2,0xb5e2ff,1.35],[1,4,-5,0xe4fcff,1.2]]){const l=new THREE.DirectionalLight(c,w);l.position.set(x,y,z);scene.add(l);}
 mixer=new THREE.AnimationMixer(model);action=mixer.clipAction(clip).setLoop(once?THREE.LoopOnce:THREE.LoopRepeat,once?1:Infinity);action.clampWhenFinished=once;action.play();
 bounds=new THREE.Box3();for(const f of [0,.125,.25,.375,.5,.625,.75,.875,1]){poseAt(clip.duration*f);bounds.union(new THREE.Box3().setFromObject(model,true));}
 if(bounds.isEmpty())throw Error('Modelo sin malla');center=bounds.getCenter(new THREE.Vector3());addCircle(bounds);action.reset().play();poseAt(0);model.scale.x=cfg.mirror?-1:1;
 orbit.addEventListener('change',requestRender);window.addEventListener('resize',resize);resize();ready=true;renderer.render(scene,camera);document.title='monarca-ready';requestRender();
}
initialize().catch(e=>{console.error('Monarca V4: '+String(e));document.title='monarca-error'});
