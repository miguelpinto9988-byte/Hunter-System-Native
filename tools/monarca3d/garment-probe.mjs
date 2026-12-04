import { Vector3 } from 'three';

// Diagnostic only. This module and the exact test-only routes must not be merged to main.
export function installGarmentProbe({model, clip, draw, seek, camera, controls}) {
  const meshes={polo:[],buzo:[]};
  const norm=(s)=>(s||'').normalize('NFD').replace(/[^A-Za-z0-9]/g,'').toLowerCase();
  model.traverse(mesh=>{
    if(!mesh.isSkinnedMesh || !mesh.morphTargetInfluences || mesh.geometry.morphAttributes.position?.length!==1)return;
    if(!Object.keys(mesh.morphTargetDictionary||{}).some(k=>norm(k)==='caidaaldescender'))return;
    const label=[mesh.name,mesh.parent?.name,mesh.parent?.parent?.name].map(norm);
    for(const key of ['polo','buzo'])if(label.some(n=>n.startsWith(key+'deportivo')))meshes[key].push(mesh);
  });
  if(!meshes.polo.length||!meshes.buzo.length)throw Error('Missing exactly named garment targets');
  const v=new Vector3(),w=new Vector3();
  function measure(which){
    let lowest=Infinity, change=0, lower=0,count=0;
    for(const mesh of meshes[which]){
      const influence=mesh.morphTargetInfluences[0], size=mesh.geometry.attributes.position.count;
      const reference=new Float32Array(size*3);
      for(let i=0;i<size;i++){mesh.getVertexPosition(i,v);mesh.localToWorld(v);v.toArray(reference,i*3);lowest=Math.min(lowest,v.y);}
      mesh.morphTargetInfluences[0]=0;
      for(let i=0;i<size;i++){
        mesh.getVertexPosition(i,w);mesh.localToWorld(w);
        const dx=reference[i*3]-w.x,dy=reference[i*3+1]-w.y,dz=reference[i*3+2]-w.z;
        change=Math.max(change,Math.sqrt(dx*dx+dy*dy+dz*dz));
        if(reference[i*3+1]-lowest <= .055)lower=Math.max(lower,-dy);
        if(Math.abs(dx)+Math.abs(dy)+Math.abs(dz) > .0004)count++;
      }
      mesh.morphTargetInfluences[0]=influence;
    }
    const weights=meshes[which].map(m=>m.morphTargetInfluences[0]);
    return {maxWeight:Math.max(...weights),minWeight:Math.min(...weights),maxOffsetM:change,maxHemLowerM:lower,verticesChanged:count,parts:meshes[which].length};
  }
  const cameraDirection=new Vector3(), originalTarget=new Vector3();
  window.__monarcaGarmentQA = ({progress,variant='normal',direction='entry',withImage=false})=>{
    if(!Number.isFinite(progress)||progress<0||progress>.9999||!['normal','polo','buzo'].includes(variant))throw Error('Invalid diagnostic parameters');
    if(!['entry','rear','side'].includes(direction))throw Error('Invalid diagnostic angle');
    seek(progress);model.updateMatrixWorld(true);
    const baseline={polo:measure('polo'),buzo:measure('buzo')};
    const selected=meshes[variant]||[],saved=selected.map(x=>x.morphTargetInfluences[0]);
    originalTarget.copy(controls.target);cameraDirection.copy(camera.position);
    try{
      for(const m of selected)m.morphTargetInfluences[0]=0;
      if(direction!=='entry'){
        const distance=originalTarget.distanceTo(cameraDirection);
        const offset=direction==='rear'?new Vector3(.42,.28,-1):new Vector3(1,.22,.70);
        camera.position.copy(originalTarget).addScaledVector(offset.normalize(),distance);
        controls.update();
      }
      return {clip:clip.name,duration:clip.duration,...baseline,frame:draw(withImage)};
    } finally {
      for(let i=0;i<selected.length;i++)selected[i].morphTargetInfluences[0]=saved[i];
      if(direction!=='entry'){camera.position.copy(cameraDirection);controls.update();}
      draw(false);
    }
  };
}
