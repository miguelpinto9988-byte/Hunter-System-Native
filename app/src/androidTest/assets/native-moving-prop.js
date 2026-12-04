(async (top, duration) => {
 window.__monarcaMovingResult=null;
 try {
   const get=window.__monarcaMovingQA;
   if(typeof get!=='function'||document.title!=='monarca-ready')throw Error('Exact moving prop entry not ready');
   const canvas=document.querySelector('canvas'), w=canvas.width,h=canvas.height;
   async function analyze(frame){
     const image=await createImageBitmap(await (await fetch(frame)).blob());
     const sc=new OffscreenCanvas(w,h),cx=sc.getContext('2d');cx.drawImage(image,0,0);image.close();
     return cx.getImageData(0,0,w,h).data;
   }
   function diff(visible,hidden) {
     let pixels=0,minX=w,maxX=-1,minY=h,maxY=-1, sy=0;
     for(let p=0;p<w*h;p++){
       const i=p*4;
       if(Math.max(...[0,1,2].map(j=>Math.abs(visible[i+j]-hidden[i+j])))<=4)continue;
       const x=p%w,y=Math.floor(p/w);
       pixels++; minX=Math.min(minX,x);maxX=Math.max(maxX,x);minY=Math.min(minY,y);maxY=Math.max(maxY,y);sy+=y;
     }
     return {pixels,minX,maxX,minY,maxY,centerY:pixels?sy/pixels:null};
   }
   const d=(x,y)=>Math.hypot(...x.map((v,i)=>v-y[i]));
   async function phase(progress,view){
     const vis=get({progress,view,image:true}), hidden=get({progress,view,image:true,hidden:true});
     const [a,b]=await Promise.all([analyze(vis.frame),analyze(hidden.frame)]);
     const {frame,...measure}=vis; return {...measure,...diff(a,b)};
   }
   const entry=[await phase(0,'entry'),await phase(top,'entry'),await phase(.9998,'entry')];
   const side=[await phase(0,'side'),await phase(top,'side')];
   const [a,b,c]=entry;
   const sumo=a.kind==='sumo', yTravel=b.world[1]-a.world[1], localTravel=d(a.propLocal,b.propLocal);
   const footDrift=Math.max(...a.feet.map((f,i)=>d(f,b.feet[i])));
   const gripRadialMax=Math.max(...entry.flatMap(f=>f.grasp.map(g=>g.radial)));
   const gripDrift=Math.max(...a.grasp.flatMap((g,i)=>[Math.abs(g.radial-b.grasp[i].radial),Math.abs(g.axial-b.grasp[i].axial)]));
   const gripSpan=Math.abs(a.grasp[0].axial-a.grasp[1].axial);
   const footSpan=d(a.feet[0],a.feet[1]);
   const cropped=[...entry,...side].some(f=>f.minX<2||f.minY<2||f.maxX>w-3||f.maxY>h-3);
   const visible=[...entry,...side].every(f=>f.pixels>95);
   const verticalPixels=a.centerY-b.centerY;
   const soleDrift=Math.max(...a.soleY.map((v,i)=>Math.abs(v-b.soleY[i])));
   const grounded=entry.every(f=>f.soleY.every(v=>v>=-.008&&v<.020));
   const plateContact=[a,c].every(f=>f.equipmentMinY>-.003&&f.equipmentMinY<.010) && b.equipmentMinY>.57;
   const reset=d(a.world,c.world);
   const passed=visible&&!cropped&&Math.abs(yTravel-(sumo?.626:.681))<.025&&localTravel>.60&&verticalPixels>25&&reset<.005
     &&grounded&&soleDrift<.009&&plateContact&&footDrift<.006&&Math.abs(gripRadialMax-.05127)<.008&&gripDrift<.008
     &&Math.abs(gripSpan-(sumo?.25:.536))<.025&&Math.abs(footSpan-(sumo?.746:.362))<.035&&entry.every(f=>Math.abs(f.shaftAxis[1])<.03)
     &&Math.abs(a.duration-duration)<.04&&a.positionKeys>=40
     &&entry.every(s=>s.pieces.length===7);
   const summarize=f=>({pixels:f.pixels,bbox:[f.minX,f.minY,f.maxX,f.maxY],world:f.world,grasp:f.grasp,soleY:f.soleY,equipmentMinY:f.equipmentMinY});
   window.__monarcaMovingResult={passed,width:w,height:h,clip:a.clip,stem:a.stem,pieces:a.pieces,entry:entry.map(summarize),side:side.map(summarize),visible,cropped,grounded,soleDrift,plateContact,
     yTravel,localTravel,verticalPixels,reset,footDrift,gripRadialMax,gripDrift,gripSpan,footSpan};
 } catch(e){window.__monarcaMovingResult={passed:false,error:String(e)};}
})
