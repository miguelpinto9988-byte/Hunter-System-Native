// Android instrumentation-only snippet: execute in the ready offline WebView. Poll window.__monarcaMorphProbe.
// The caller supplies the exact clip peak fraction in `peak`; preserves the selected camera.
((peak, mirror = false) => {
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
      window.__monarcaMorphProbe={passed:visible&&movement>=threshold&&recovery<=Math.max(8,movement*.12),
        width:w,height:h,movement,recovery,threshold,visible};
    });
  };
  capture(0);
})
