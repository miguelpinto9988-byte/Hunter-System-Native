'use strict';
const assert=require('node:assert/strict'), fs=require('node:fs/promises'), path=require('node:path');
const {pathToFileURL}=require('node:url');
const {chromium}=require('playwright');
const cases=[{name:'svg',file:'index.html',seek:'#range',reset:'#restart'},{name:'canvas',file:'canvas-study.html',seek:'#seek',reset:'#reset'}];
async function test(browser,spec) {
 const context=await browser.newContext({viewport:{width:800,height:360},isMobile:true,hasTouch:true,deviceScaleFactor:2,offline:true});
 try{
 const page=await context.newPage(), navErrors=[], forbidden=[];
 page.on('request',request=>{if(/^https?:/.test(request.url()))forbidden.push(request.url());});
 page.on('pageerror',e=>navErrors.push(e.message));
 page.on('console',msg=>{if(msg.type()==='error')navErrors.push(msg.text());});
 const cdp=await context.newCDPSession(page);
 const play=page.locator('#play'), seek=page.locator(spec.seek), phase=page.locator('#phase');
 const n=async()=>Number(await seek.inputValue());
 await page.goto(pathToFileURL(path.join(__dirname,spec.file)).href);
 assert.deepEqual(await page.evaluate(()=>[innerWidth,innerHeight,document.documentElement.scrollWidth]),[800,360,800]);
 await cdp.send('Emulation.setPageScaleFactor',{pageScaleFactor:1.5});
 assert.ok(Math.abs(await page.evaluate(()=>visualViewport.scale)-1.5)<.02);
 await page.keyboard.press('Tab');
 assert.equal(await page.evaluate(()=>document.activeElement.tagName),'BUTTON');
 assert.ok(await page.evaluate(()=>document.activeElement.matches(':focus-visible')));
 // Traverse with native Tab, no locator focus: at most eight controls in either document.
 let tabCount=1;
 while(await page.evaluate(id=>document.activeElement!==document.querySelector(id),spec.seek)&&tabCount<9){await page.keyboard.press('Tab');tabCount++;}
 assert.equal(await seek.evaluate(el=>el===document.activeElement),true);
 assert.ok(await seek.evaluate(el=>el.matches(':focus-visible')));
 await page.keyboard.press('End');assert.equal(await n(),1000);
 await page.keyboard.press('Home');assert.equal(await n(),0);
 await page.keyboard.press('ArrowRight');assert.equal(await n(),1);
 await cdp.send('Emulation.setPageScaleFactor',{pageScaleFactor:1});
 await page.waitForFunction(()=>Math.abs(visualViewport.scale-1)<.02,undefined,{timeout:3500});
 await page.evaluate(()=>window.scrollTo(0,0));
 await page.locator(spec.reset).press('Enter');assert.equal(await n(),0);
 await play.tap();assert.equal(await play.innerText(),'Pausar');
 const timing=await page.evaluate(id=>new Promise(resolve=>{
   const range=document.querySelector(id);let begin,prev,wraps=0,samples=0;
   function step(ts){begin??=ts; samples++; const v=Number(range.value);
      if(prev>=850&&v<=150)wraps++;
      prev=v;
      if(ts-begin>=7740)resolve({wraps,samples,ms:ts-begin});else requestAnimationFrame(step);
   }
   requestAnimationFrame(step);
 }),spec.seek);
 assert.equal(timing.wraps,2);
 const hiddenEvents=await page.evaluate(()=>{document.documentElement.dataset.qaHiddenCount='0';document.addEventListener('visibilitychange',()=>{if(document.hidden)document.documentElement.dataset.qaHiddenCount=String(Number(document.documentElement.dataset.qaHiddenCount)+1);});return document.visibilityState;});
 assert.equal(hiddenEvents,'visible');
 const other=await context.newPage();await other.bringToFront();
 const background=await page.evaluate(()=>({state:document.visibilityState,count:Number(document.documentElement.dataset.qaHiddenCount)}));
 await page.bringToFront();await other.close();
 const actualTabPaused=(background.state==='hidden'||background.count>0)?(await play.innerText()==='Reproducir'):null;
 if(await play.innerText()==='Reproducir')await play.tap();
 await page.evaluate(()=>window.dispatchEvent(new PageTransitionEvent('pagehide',{persisted:true})));
 const pausedAfterPagehide=await play.innerText()==='Reproducir';
 // Give the scheduled animation a chance to reveal a missed cancellation.
 const still=await n(); await page.evaluate(()=>new Promise(r=>requestAnimationFrame(()=>requestAnimationFrame(r))));
 const stableAfterPagehide=(await n())===still;
 if(await play.innerText()==='Pausar')await play.tap();
 await play.tap(); assert.equal(await play.innerText(),'Pausar');
 await page.evaluate(()=>{
   // Headless may not make background tabs hidden. This validates the native event handler separately.
   Object.defineProperty(document,'hidden',{value:true,configurable:true});
   try{document.dispatchEvent(new Event('visibilitychange'));}finally{delete document.hidden;}
 });
 const pausedAfterVisibilityEvent=await play.innerText()==='Reproducir';
 const held=await n();await page.evaluate(()=>new Promise(r=>requestAnimationFrame(()=>requestAnimationFrame(r))));
 const stableAfterVisibilityEvent=(await n())===held;
 await seek.scrollIntoViewIfNeeded();const rect=await seek.boundingBox();
 await page.touchscreen.tap(rect.x+rect.width/2,rect.y+rect.height/2);
 assert.equal(await n(),500);assert.match(await phase.innerText(),/Punto más bajo/);
 assert.match(await seek.getAttribute('aria-valuetext'),/Punto más bajo/);
 await page.locator(spec.reset).tap();assert.equal(await n(),0);
 assert.equal(await play.innerText(),'Reproducir');
 assert.deepEqual(navErrors,[]);assert.deepEqual(forbidden,[]);
 return {name:spec.name,viewport:[800,360],zoomScale:1.5,nativeKeyboardTabStops:tabCount,timing,
   actualTabHidden:background.state==='hidden'||background.count>0,actualTabPaused,
   lifecycleEvent:'synthetic pagehide, native DOM dispatch',pausedAfterPagehide,stableAfterPagehide,pausedAfterVisibilityEvent,stableAfterVisibilityEvent,nativeTouchScrub:500,restart:0};
 }finally{await context.close();}
}
(async()=>{
 const browser=await chromium.launch({channel:'chrome',headless:true,args:['--disable-gpu']});
 try{const results={browser:browser.version(),softwareRenderer:true,tests:[]};
  for(const spec of cases)results.tests.push(await test(browser,spec));
  await fs.writeFile(path.join(process.env.QA_OUTPUT,'landscape-results.json'),JSON.stringify(results,null,2));
  console.log(JSON.stringify(results,null,2));
  if(results.tests.some(t=>!t.pausedAfterPagehide||!t.stableAfterPagehide||!t.pausedAfterVisibilityEvent||!t.stableAfterVisibilityEvent||t.actualTabPaused===false))throw Error('Playback was not paused after pagehide');
 }finally{await browser.close();}
})().catch(e=>{console.error(e);process.exitCode=1;});