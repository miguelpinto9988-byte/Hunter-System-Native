(async (peak,duration) => {
  try {
    window.__monarcaGarmentResult=null;
    const qa=window.__monarcaGarmentQA;
    const opts={direction:'rear',withImage:true};
    const start=qa({progress:0});
    const end=qa({progress:.999});
    const normal=qa({progress:peak,...opts});
    const polo=qa({progress:peak,...opts,variant:'polo'});
    const buzo=qa({progress:peak,...opts,variant:'buzo'});
    const restored=qa({progress:peak,...opts});
    const read=async url=>{
      const bitmap=await createImageBitmap(await (await fetch(url)).blob());
      const canvas=new OffscreenCanvas(bitmap.width,bitmap.height),g=canvas.getContext('2d',{willReadFrequently:true});
      g.drawImage(bitmap,0,0);const r=g.getImageData(0,0,canvas.width,canvas.height);bitmap.close();return r;
    };
    const imgs=await Promise.all([normal,polo,buzo,restored].map(x=>read(x.frame)));
    const [{data:ref,width,height}]=imgs;
    const diff=(img)=>{let count=0;for(let i=0;i<ref.length;i+=4)if(Math.max(Math.abs(ref[i]-img.data[i]),Math.abs(ref[i+1]-img.data[i+1]),Math.abs(ref[i+2]-img.data[i+2]))>4)count++;return count;};
    const poloPixels=diff(imgs[1]),buzoPixels=diff(imgs[2]),resetPixels=diff(imgs[3]);
    let live=0;for(let i=0;i<ref.length;i+=4)if(ref[i]>90||ref[i+1]>95||ref[i+2]>95)live++;
    const picked=x=>({polo:x.polo,buzo:x.buzo});
    const moving=(x)=>x.minWeight>.8 && x.maxOffsetM>.004 && x.verticesChanged>20;
    const neutral=x=>x.polo.maxWeight<.06&&x.buzo.maxWeight<.06;
    const passed=neutral(start)&&neutral(end)&&moving(normal.polo)&&moving(normal.buzo)
      && normal.polo.maxHemLowerM>.004 && poloPixels>6 && buzoPixels>6 && resetPixels<8
      && Math.abs(normal.duration-duration)<.03 && live>250;
    window.__monarcaGarmentResult={passed,width,height,clip:normal.clip,poloPixels,buzoPixels,resetPixels,live,
      start:picked(start),peak:picked(normal),end:picked(end)};
  } catch(e) { window.__monarcaGarmentResult={passed:false,error:String(e)}; }
})
