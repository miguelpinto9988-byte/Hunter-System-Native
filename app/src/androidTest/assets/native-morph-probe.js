// Android instrumentation-only snippet: execute in the ready offline WebView. Poll window.__monarcaMorphProbe.
// The caller supplies the exact clip peak fraction in `peak`; preserves the selected camera.
((peak, mirror = false, scaleTargets = []) => {
  const canvas=document.querySelector('canvas');
  const gl=canvas?.getContext('webgl2');
  if(!gl || document.title!=='monarca-ready' || !(peak>0&&peak<1)) {
    window.__monarcaMorphProbe={passed:false,error:'missing canvas or invalid peak'}; return;
  }
  const w=gl.drawingBufferWidth, h=gl.drawingBufferHeight;
  const phases=mirror?[peak,peak,peak]:[0,peak,1], samples=[];
  window.__monarcaMorphProbe=null;
  const diff=(a,b)=>{
    let cnt=0;
    for(let i=0;i<a.length;i+=4){
      if(Math.max(Math.abs(a[i]-b[i]),Math.abs(a[i+1]-b[i+1]),Math.abs(a[i+2]-b[i+2]))>4)cnt++;
    }
    return cnt;
  };
  const auditScale = async () => {
    if(!scaleTargets.length)return {};
    const q=new URLSearchParams(location.search), file=q.get('file'), clip=q.get('clip');
    if(!file || !clip || !/^[a-z0-9_-]+\.json$/.test(file))throw Error('bad selected file');
    const response=await fetch('models/'+file,{credentials:'omit',redirect:'error'});
    if(!response.ok)throw Error('missing selected model');
    const desc=await response.json(), parsed=JSON.parse(desc.json);
    const raw=new Uint8Array(desc.bytes);
    const packs=await Promise.all(desc.pack.map(async k=>{
      if(!/^[a-f0-9]{64}$/.test(k))throw Error('bad chunk hash');
      const r=await fetch('chunks/'+k+'.bin',{credentials:'omit',redirect:'error'});
      if(!r.ok)throw Error('missing chunk');
      return new Uint8Array(await r.arrayBuffer());
    }));
    for(const [pos, g, off, size] of desc.parts)raw.set(packs[g].subarray(off,off+size),pos);
    const d=new DataView(raw.buffer), clipData=parsed.animations.find(a=>a.name===clip), changes={};
    for(const name of scaleTargets){
      const found=clipData.channels.filter(c=>c.target.path==='scale' && parsed.nodes[c.target.node]?.name===name);
      if(found.length!==1)throw Error('no exact scale track '+name);
      const a=parsed.accessors[clipData.samplers[found[0].sampler].output], v=parsed.bufferViews[a.bufferView];
      if(a.componentType!==5126 || a.type!=='VEC3' || a.sparse || a.count<3 || v.buffer!==0)throw Error('invalid scale accessor '+name);
      const pos=(v.byteOffset||0)+(a.byteOffset||0), stride=v.byteStride||12;
      let lo=Infinity, hi=-Infinity;
      for(let i=0;i<a.count;i++){
        const y=d.getFloat32(pos+i*stride+4,true);
        if(!Number.isFinite(y))throw Error('non-finite equipment scale');
        lo=Math.min(lo,y);hi=Math.max(hi,y);
      }
      if(hi-lo<.010)throw Error('equipment scale remains static '+name);
      changes[name]=Number((hi-lo).toFixed(5));
    }
    return changes;
  };
  const capture = i => {
    window.monarcaSetControls({playing:false,progress:phases[i],mirror:mirror&&i===1});
    // The production renderer registered its RAF first and draws into this same framebuffer.
    // Read in the same refresh callback queue, before WebView composites/clears the buffer.
    requestAnimationFrame(()=>{
      const pixel=new Uint8Array(w*h*4);
      gl.readPixels(0,0,w,h,gl.RGBA,gl.UNSIGNED_BYTE,pixel);
      if(gl.getError()!==gl.NO_ERROR){
        window.__monarcaMorphProbe={passed:false,error:'readPixels failed'}; return;
      }
      samples.push(pixel);
      if(i+1<phases.length){setTimeout(()=>capture(i+1),60);return;}
      const movement=diff(samples[0],samples[1]), recovery=diff(samples[0],samples[2]);
      const threshold=Math.max(24,Math.floor(w*h/600));
      const visible=samples.every(p=>p.some((v,index)=>index%4!==3&&v>20));
      const output={passed:visible&&movement>=threshold&&recovery<=Math.max(8,movement*.12),
        width:w,height:h,movement,recovery,threshold,visible};
      auditScale().then(scale=>{window.__monarcaMorphProbe={...output,scale};})
        .catch(error=>{window.__monarcaMorphProbe={...output,passed:false,error:error.message};});
    });
  };
  capture(0);
})
