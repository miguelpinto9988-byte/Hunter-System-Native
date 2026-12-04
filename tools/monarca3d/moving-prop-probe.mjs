import { Vector3 } from 'three';

// QA-only: independently identify the translated prop in the exact loaded clip,
// measure its grip geometry, then compare the rendered framebuffer at the same pose.
export function installMovingPropProbe({model,clip,draw,seek,camera,controls,kind}) {
 const hex=kind==='hex', stem=hex?'trap_deadlift_bar':'sumo_db_center';
 const get=(name)=>{
   const n=model.getObjectByName(name); if(!n)throw Error('Missing '+name);return n;
 };
 const prop=get(stem);
 const matches=n=>hex?['Agarre','Discos','Mangalateral','Marcohexagonal','Pieagarre','Segurojade'].some(x=>n.startsWith(x)):n.startsWith('Mancuernacentral');
 const gear=[]; model.traverse(n=>{if(n.isMesh&&matches(n.name.replace(/[^a-zA-Z0-9]/g,'')))gear.push(n);});
 if(gear.length!==(hex?18:4)) throw Error('Unexpected equipment mesh count '+gear.map(n=>n.name));
 const track=clip.tracks.find(t=>t.name===stem+'.position');
 if(!track || !track.values.length)throw Error('Missing separate position track on '+stem);
 const gripNames=['finger3-2L','finger3-2R'];
 const nodeByName=(n)=>{const direct=model.getObjectByName(n); if(direct)return direct;let found=null;model.traverse(i=>{if(i.name.replace(/[^a-zA-Z0-9-]/g,'')===n)found=i;}); if(!found)throw Error('Missing joint '+n);return found;};
 const grips=gripNames.map(nodeByName);
 const support=['footL','footR'].map(nodeByName);
 const shoes=[[],[]];
 const norm=s=>String(s||'').replace(/[^a-zA-Z0-9]/g,'').toLowerCase();
 model.traverse(n=>{
   if(!n.isMesh)return;
   const labels=[n.name,n.parent?.name,n.parent?.parent?.name].map(norm);
   ['zapatilladerecha','zapatillaizquierda'].forEach((prefix,i)=>{if(labels.some(n=>n.startsWith(prefix)))shoes[i].push(n);});
 });
 if(shoes.some(group=>!group.length))throw Error('Missing contacted footwear');
 const minY=o=>{let min=Infinity;const pt=new Vector3();for(let i=0;i<o.geometry.attributes.position.count;i++){o.getVertexPosition(i,pt);o.localToWorld(pt);min=Math.min(min,pt.y);}return min;};
 const start=new Vector3(),originalTarget=new Vector3();
 const position=n=>n.getWorldPosition(new Vector3()).toArray();
 window.__monarcaMovingQA=({progress,hidden=false,view='entry',image=false})=>{
   if(!Number.isFinite(progress)||progress<0||progress>.9999||!['entry','side'].includes(view))throw Error('Bad probe coordinates');
   seek(progress);model.updateMatrixWorld(true);
   start.copy(camera.position);originalTarget.copy(controls.target);
   if(view==='side'){
     const radius=start.distanceTo(originalTarget);
     camera.position.copy(originalTarget).addScaledVector(new Vector3(.88,.24,.53).normalize(),radius);
     controls.update();
   }
   try {
     const world=position(prop), shaftAxis=new Vector3(0,hex?0:1,hex?1:0).applyQuaternion(prop.getWorldQuaternion(camera.quaternion.clone())).normalize();
     const propLocal=prop.position.toArray();
     const grasp=grips.map((n,i)=>{
       const grip=n.getWorldPosition(new Vector3());
       let handleWorld=new Vector3(...world);
       if(hex) {
         const at=prop.worldToLocal(grip.clone());
         handleWorld=prop.localToWorld(new Vector3(Math.sign(at.x)*.376,.056,0));
       }
       const v=grip.clone().sub(handleWorld);
       const axial=v.dot(shaftAxis); return {axial,radial:v.addScaledVector(shaftAxis,-axial).length(), handX:grip.x-world[0]};
     });
     const values=gear.map(o=>o.visible);
     try {
       if(hidden) for(const g of gear)g.visible=false;
       return {clip:clip.name,duration:clip.duration,kind,stem,world,propLocal,grasp,feet:support.map(position),
        shaftAxis:shaftAxis.toArray(),pieces:gear.map(o=>o.name),soleY:shoes.map(side=>Math.min(...side.map(minY))),equipmentMinY:Math.min(...gear.map(minY)),positionKeys:track.times.length,frame:draw(image)};
     } finally { gear.forEach((g,i)=>{g.visible=values[i]}); }
   } finally {camera.position.copy(start);controls.update();draw(false);}
 };
}
