'use strict';
const assert=require('node:assert/strict');
const path=require('node:path');
const {pathToFileURL}=require('node:url');
const fs=require('node:fs/promises');
const {chromium}=require('playwright');
const viewports=[{width:360,height:800},{width:320,height:800}];
const quant=(a,q)=>[...a].sort((x,y)=>x-y)[Math.ceil(q*a.length)-1];
const cases=[
 {name:'svg',file:'index.html',slider:'#range',reset:'#restart',view:'#techProfile',side:'#techProfile summary',meta:'SVG'},
 {name:'canvas',file:'canvas-study.html',slider:'#seek',reset:'#reset',view:'#side',side:'#side',meta:'Canvas 2D'}
];
async function session(browser,spec,out,viewport){
 const context=await browser.newContext({viewport,isMobile:true,hasTouch:true,deviceScaleFactor:2,offline:true,reducedMotion:'reduce'});
 try{
 const page=await context.newPage(), errors=[], network=[];
 page.on('pageerror',error=>errors.push(error.message));
 page.on('console',msg=>{if(msg.type()==='error')errors.push(msg.text());});
 page.on('request',request=>{if(/^https?:/.test(request.url()))network.push(request.url());});
 const u=pathToFileURL(path.join(__dirname,spec.file));
 const res=await page.goto(u.href);
 const slider=page.locator(spec.slider), phase=page.locator('#phase'), play=page.locator('#play');
 const read=async()=>Number(await slider.inputValue());
 await play.waitFor();
 assert.equal((await phase.innerText()).includes('Brazos extendidos'),true);
 assert.equal(await read(),0);
 assert.equal(await play.innerText(),'Reproducir');
 assert.deepEqual(await page.evaluate(()=>[innerWidth,innerHeight,navigator.maxTouchPoints]),[viewport.width,viewport.height,1]);
 assert.ok(await page.evaluate(()=>document.documentElement.scrollWidth<=innerWidth),'no page-level horizontal overflow');
 await page.keyboard.press('Tab');
 const focused=await page.evaluate(()=>({tag:document.activeElement.tagName,visible:document.activeElement.matches(':focus-visible')}));
 assert.equal(focused.tag,'BUTTON');assert.ok(focused.visible);
 await slider.focus();
 await page.keyboard.press('Home'); assert.equal(await read(),0);
 await page.keyboard.press('ArrowRight'); assert.equal(await read(),1);
 await page.keyboard.press('End'); assert.equal(await read(),1000);
 await slider.scrollIntoViewIfNeeded();
 // Touchscreen.tap synthesizes native touch input, not an artificial input event.
 await slider.evaluate(el=>el.addEventListener('pointerdown',e=>{el.dataset.qaPointer=e.pointerType;}));
 const box=await slider.boundingBox();
 await page.touchscreen.tap(box.x+box.width/2,box.y+box.height/2);
 assert.equal(await slider.getAttribute('data-qa-pointer'),'touch');
 const newValue=await read();
 assert.ok(newValue>=450&&newValue<=550);
 assert.match(await phase.innerText(),/Punto más bajo/);
 assert.equal(await play.innerText(),'Reproducir');
 assert.match(await slider.getAttribute('aria-valuetext'),/Punto más bajo/);
 assert.equal(await page.locator('#slow').isChecked(),true);
 if(spec.name==='svg'){
  assert.equal(await page.locator(spec.view).evaluate(el=>el.open),false);
 } else assert.equal(await page.locator(spec.view).getAttribute('aria-pressed'),'false');
 await page.locator(spec.side).tap();
 if(spec.name==='svg'){
  assert.equal(await page.locator(spec.view).evaluate(el=>el.open),true);
  await page.locator('#techToe[cx]').waitFor({state:'attached',timeout:3000});
  assert.ok(await page.locator('#techToe').getAttribute('cx'));
  assert.ok(await page.locator('#techPalmDot').getAttribute('cx'));
 } else assert.equal(await page.locator(spec.view).getAttribute('aria-pressed'),'true');
 await page.screenshot({path:path.join(out,spec.name+'-'+viewport.width+'-mobile-side.png'),fullPage:true});
 await page.locator(spec.name==='svg'?spec.side:'#top').tap();
 await page.locator(spec.reset).tap();
 await page.locator('#slow').uncheck();
 await play.tap();
 assert.equal(await play.innerText(),'Pausar');
 const sampleFrames=()=>page.evaluate(id=>new Promise(resolve=>{
   const slider=document.querySelector(id), samples=[], shoulders=[]; let start,last,previous,wraps=0,bottom=false,climb=false;
   function tick(now){
      const value=Number(slider.value);
      start??=now;
      if(last!=null)samples.push(now-last);
      if(previous>=850&&value<=150)wraps++;
      if(value>=450&&value<=550)bottom=true;
      if(value>=600&&value<=900)climb=true;
      const shoulder=document.getElementById('techShoulder');if(shoulder&&document.getElementById('techProfile').open)shoulders.push(Number(shoulder.getAttribute('cy')));
      last=now;previous=value;
      if(now-start>=4150)resolve({samples,wraps,bottom,climb,elapsed:now-start,shoulderSpan:shoulders.length?Math.max(...shoulders)-Math.min(...shoulders):null});else requestAnimationFrame(tick);
   }
   requestAnimationFrame(tick);
 }),spec.slider);
 const measurements=await sampleFrames();
 await play.tap();
 assert.equal(await play.innerText(),'Reproducir');
 assert.equal(measurements.wraps,1);
 assert.ok(measurements.bottom&&measurements.climb&&measurements.samples.length>40);
 await page.locator(spec.reset).tap();
 assert.equal(await read(),0);
 await page.screenshot({path:path.join(out,spec.name+'-'+viewport.width+'-mobile-top.png'),fullPage:true});
 let expandedMeasurements;
 if(spec.name==='svg'){
    await page.locator(spec.side).tap();await play.tap();
    await page.locator('.side-view').scrollIntoViewIfNeeded();
    expandedMeasurements=await sampleFrames();
    assert.ok(expandedMeasurements.shoulderSpan>40,'visible side marker synchronized while playing');
    assert.equal(expandedMeasurements.wraps,1);
    await play.tap();assert.equal(await play.innerText(),'Reproducir');
 }
 assert.deepEqual(network,[]);
 assert.deepEqual(errors,[]);
 return {type:spec.meta,viewport,deviceScaleFactor:2,nativeChromiumTouchPointer:true,keyboard:{tabVisible:focused.visible,home:0,arrowRight:1,end:1000},scrub:{position:newValue,paused:true},range:{nominalMs:3600,wraps:measurements.wraps},frameIntervals:{samples:measurements.samples.length,medianMs:quant(measurements.samples,.5),p95Ms:quant(measurements.samples,.95),maxMs:Math.max(...measurements.samples),expandedProfile:expandedMeasurements?{samples:expandedMeasurements.samples.length,medianMs:quant(expandedMeasurements.samples,.5),p95Ms:quant(expandedMeasurements.samples,.95),maxMs:Math.max(...expandedMeasurements.samples),shoulderTravelSvgUnits:expandedMeasurements.shoulderSpan}:null,meaning:'rAF callback intervals, not GPU/render time or physical Android'}};
 }finally{await context.close();}
}
(async()=>{
 const out=process.env.QA_OUTPUT; assert.ok(out);
 await fs.mkdir(out,{recursive:true});
 const browser=await chromium.launch({channel:'chrome',headless:true,args:['--disable-gpu','--disable-background-timer-throttling']});
 try{
 const result={host:process.platform+' '+process.arch,browser:browser.version(),mode:'headless Chrome, --disable-gpu, simulated mobile viewport on desktop runner',cases:[]};
 for(const viewport of viewports)for(const spec of cases)result.cases.push(await session(browser,spec,out,viewport));
 await fs.writeFile(path.join(out,'chromium-results.json'),JSON.stringify(result,null,2)+'\n');
 console.log(JSON.stringify(result,null,2));
 }finally{await browser.close();}
})().catch(e=>{console.error(e);process.exitCode=1;});