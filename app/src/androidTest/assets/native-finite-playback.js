(async (expectedDuration, minimumTravel, once) => {
 window.__monarcaTravelResult=null;
 const set=next=>window.monarcaSetControls(next);
 const get=()=>window.__monarcaTravelQa();
 const sleep=ms=>new Promise(r=>setTimeout(r,ms));
 const distance=(a,b)=>Math.hypot(...a.map((v,i)=>v-b[i]));
 async function until(predicate,max) {
   const stop=performance.now()+max;
   do {const t=get();if(predicate(t))return t;await sleep(65);}while(performance.now()<stop);
   throw Error("Playback transition timed out at "+JSON.stringify(get()));
 }
 try{
   if(typeof window.__monarcaTravelQa!=='function')throw Error('Viewer probe missing');
   set({playing:false,progress:0});
   const start=get();
   if(start.once!==once||Math.abs(start.duration-expectedDuration)>.05)throw Error('Wrong finite mode/duration');
   if(start.width<302||start.width>344||start.height<330)throw Error('Wrong narrow frame '+start.width+'x'+start.height);
   set({playing:true,speed:2});
   if(!once){
     const late=await until(s=>s.time>expectedDuration-.45,12000);
     const wrapped=await until(s=>s.time<.65&&s.playing,8500);
     window.__monarcaTravelResult={passed:!wrapped.once&&!wrapped.ended&&wrapped.playing&&late.time>wrapped.time,
      clip:start.clip,width:start.width,height:start.height,once:false,late:late.time,wrapped:wrapped.time};return;
   }
   let demonstratedSecondCycle=false;
   if(expectedDuration===16) {
     const second=await until(s=>s.time>8.22&&!s.ended,22000);
     demonstratedSecondCycle=second.time>8.22&&second.time<16;
   }
   const end=await until(s=>s.ended&&!s.playing,24500);
   if(document.title!=='monarca-ended')throw Error('Completion title missing');
   const travel=distance(start.root,end.root);
   set({playing:true,speed:1.7});
   await sleep(740);
   const held=get();
   set({angle:3});
   await sleep(360);
   const orbit=get();
   set({playing:false,progress:0});
   await sleep(110);
   const replay=get();
   if(document.title!=='monarca-ready')throw Error('Rewind did not restore ready title');
   set({playing:true,speed:2});
   const startedAgain=await until(s=>s.time>.24&&s.playing,7000);
   const passed=Math.abs(end.time-expectedDuration)<.05&&end.time===held.time&&held.ended&&!held.playing
     &&distance(end.root,held.root)<1e-7
     &&(minimumTravel ? Math.abs(travel-minimumTravel)<.016 : travel<.02)
     &&distance(orbit.root,end.root)<1e-7&&orbit.ended
     &&distance(orbit.camera,end.camera)>.10&&distance(orbit.camera,replay.camera)<.003
     &&!replay.ended&&replay.time===0&&distance(replay.root,start.root)<1e-7
     &&startedAgain.time>.24&&(expectedDuration!==16||demonstratedSecondCycle);
   set({playing:false,speed:.1,progress:1});
   window.__monarcaTravelResult={passed,clip:start.clip,width:start.width,height:start.height,once,traveledM:travel,
     startRoot:start.root,finishRoot:end.root,heldRoot:held.root,endpoint:end.time,idleTime:held.time,
     orbitDelta:distance(orbit.camera,end.camera),replayCameraDrift:distance(orbit.camera,replay.camera),
     replayTime:replay.time,restartedAt:startedAgain.time,demonstratedSecondCycle};
 }catch(e){window.__monarcaTravelResult={passed:false,error:String(e)};}
})
