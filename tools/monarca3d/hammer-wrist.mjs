import * as T from 'three';

// Smooth the forearm-to-hand twist without moving the wrist joint, fingers,
// or dumbbell. One instance per skin; only the reviewed model uses it.
export function bindHammerWrist(model) {
  const skin=[];
  model.traverse(o=>{
    if(o.isSkinnedMesh && /^Piel uniforme/.test(o.material?.name??'') &&
       o.geometry.getAttribute('position')?.count===8439) skin.push(o);
  });
  if(skin.length!==1)return null;
  const o=skin[0], base=o.skeleton;
  const pos=o.geometry.getAttribute('position');
  const sourceIndex=o.geometry.getAttribute('skinIndex');
  const sourceWeight=o.geometry.getAttribute('skinWeight');
  const joints=new Uint16Array(sourceIndex.count*4),weights=new Float32Array(sourceWeight.count*4);
  const specs=[];
  const bones=base.bones.slice(), inverses=base.boneInverses.slice();
  const p=new T.Vector3();
  const smooth=t=>{t=T.MathUtils.clamp(t,0,1);return t*t*(3-2*t);};
  for(let i=0;i<pos.count;i++) for(let k=0;k<4;k++){
    joints[i*4+k]=sourceIndex.getComponent(i,k);
    weights[i*4+k]=sourceWeight.getComponent(i,k);
  }
  for(const side of ['L','R']){
    const wrist=base.bones.findIndex(b=>b.name==='wrist'+side);
    const fore=base.bones.findIndex(b=>b.name==='lowerarm02'+side);
    if(wrist<0||fore<0)return null;
    const wInv=inverses[wrist],wBind=wInv.clone().invert();
    const max=.022,min=-.064,N=14, step=(max-min)/(N-1),first=bones.length;
    const refs=[];
    for(let k=0;k<N;k++){
      const y=min+k*step,f=smooth((y-min)/(max-min));
      const center=(side==='L'?1:-1)*T.MathUtils.lerp(-.051,.005,smooth((y-min)/(max-min)));
      const anchor=new T.Vector3(0,y,center).applyMatrix4(wBind);
      const b=new T.Bone();b.name='hammerWrist'+side+k;
      bones[wrist].add(b);bones.push(b);inverses.push(wInv);
      refs.push({b,anchor,f});
    }
    specs.push({wrist,fore,wBind,refs});
    for(let i=0;i<pos.count;i++){
      p.fromBufferAttribute(pos,i);
      if((side==='L'?1:-1)*p.x<=.31)continue;
      p.applyMatrix4(wInv);
      const y=p.y;
      if(y<=min||y>=max)continue;
      const q=(y-min)/step, k=Math.min(N-2,Math.floor(q)), u=q-k;
      const blend=smooth((y-min)/.020)*smooth((max-y)/.012);
      const vals=Array.from({length:4},(_,j)=>[joints[i*4+j],(1-blend)*weights[i*4+j]]);
      vals.push([first+k,blend*(1-u)],[first+k+1,blend*u]);
      const w=vals.sort((a,b)=>b[1]-a[1]).slice(0,4);
      const sum=w.reduce((t,a)=>t+a[1],0);
      for(let j=0;j<4;j++){joints[i*4+j]=w[j][0];weights[i*4+j]=w[j][1]/sum;}
    }
  }
  o.geometry=o.geometry.clone();
  o.geometry.setAttribute('skinIndex',new T.Uint16BufferAttribute(joints,4));
  o.geometry.setAttribute('skinWeight',new T.Float32BufferAttribute(weights,4));
  o.bind(new T.Skeleton(bones,inverses),o.bindMatrix);
  const im=new T.Matrix4(),w=new T.Matrix4(),f=new T.Matrix4(),toWrist=new T.Matrix4(),m=new T.Matrix4();
  const wr=new T.Quaternion(),fr=new T.Quaternion(),rot=new T.Quaternion();
  const a=new T.Vector3(),b=new T.Vector3(),p1=new T.Vector3(),sc=new T.Vector3(),unit=new T.Vector3(1,1,1);
  return ()=>{
    model.updateMatrixWorld(true);im.copy(model.matrixWorld).invert();
    for(const x of specs){
      w.multiplyMatrices(im,bones[x.wrist].matrixWorld).multiply(inverses[x.wrist]);
      f.multiplyMatrices(im,bones[x.fore].matrixWorld).multiply(inverses[x.fore]);
      w.decompose(p1,wr,sc);f.decompose(p1,fr,sc);
      toWrist.multiplyMatrices(im,bones[x.wrist].matrixWorld).invert();
      for(const {b:helper,anchor,f:frac} of x.refs){
        rot.copy(fr).slerp(wr,frac);
        a.copy(anchor).applyMatrix4(f).lerp(b.copy(anchor).applyMatrix4(w),frac);
        p1.copy(anchor).applyQuaternion(rot).negate().add(a);
        m.compose(p1,rot,unit).premultiply(toWrist).multiply(x.wBind).decompose(helper.position,helper.quaternion,helper.scale);
      }
    }
    model.updateMatrixWorld(true);
  };
}
