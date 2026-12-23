// Tests the production Android WebView entry and its exact local file boundary.
const assert=require('node:assert/strict'),fs=require('node:fs'),path=require('node:path');
const dir=process.argv[2],src=process.argv[3],output=process.argv[4];
const index=JSON.parse(fs.readFileSync(path.join(dir,'index.json')));const receipt=JSON.parse(fs.readFileSync(path.join(dir,'receipt.json')));
const HOST='https://monarca3d.local';const base=Object.keys(receipt.ids).filter(i=>receipt.ids[i].source==='approved-viewer-export');
const samples=[...new Set(['squat','jog','jog_short','gym-dead-bb23','gym-smith-squat23','new46-turkish','new46-laddercarioca','new46-balltuck','home-plankdrag30','new46-pushjerk','home-walking-lunge23','gym-airbike30',...base])];
(async()=>{const {chromium}=require('playwright');const bin=require('@sparticuz/chromium');const b=await chromium.launch({executablePath:await bin.executablePath(),headless:true,args:[...bin.args,'--enable-unsafe-swiftshader','--no-sandbox']});try{
 const ctx=await b.newContext({viewport:{width:344,height:340},offline:true,deviceScaleFactor:1});const calls=[],errors=[],results=[];
 await ctx.route('**/*',async r=>{const u=new URL(r.request().url());calls.push(u.href);if(u.origin!==HOST){return r.abort();}const name=u.pathname.slice(1),local=['viewer.html','viewer.js'].includes(name);
  if(!local&&!/^(models\/v4-[A-Za-z0-9_-]+\.json|chunks\/[a-f0-9]{64}\.bin)$/.test(name))return r.abort();
  const f=path.join(local?src:dir,name);if(!fs.existsSync(f))return r.fulfill({status:404,body:''});
  return r.fulfill({path:f,contentType:name.endsWith('html')?'text/html':name.endsWith('js')?'application/javascript':name.endsWith('json')?'application/json':'application/octet-stream',headers:{'Cache-Control':'no-store'}});
 });
 const pg=await ctx.newPage();pg.on('pageerror',e=>errors.push(String(e)));
 for(const id of samples){
  if(!index[id])throw Error('Missing selected sample '+id);const ent=index[id],u=new URL(HOST+'/viewer.html');u.searchParams.set('file',ent.file);u.searchParams.set('clip',ent.clip);u.searchParams.set('angle','1');u.searchParams.set('playing','false');u.searchParams.set('mirror','false');
  await pg.goto(u.toString());await pg.waitForFunction(()=>document.title!=='monarca-loading',{},{timeout:25000});assert.equal(await pg.title(),'monarca-ready',id);
  const state=await pg.evaluate(()=>({id:document.documentElement.dataset.assetId,finite:document.documentElement.dataset.finite,duration:+document.documentElement.dataset.duration,circle:document.documentElement.dataset.circle,canvas:[document.querySelector('canvas').width,document.querySelector('canvas').height]}));assert.equal(state.id,id);assert.equal(state.circle,'on');assert.equal(state.finite,String(ent.once));assert(state.duration>0&&state.canvas[0]>0&&state.canvas[1]>0);
  await pg.evaluate(()=>window.monarcaSetControls({playing:false,progress:.37,mirror:true,angle:0}));await pg.waitForTimeout(90);
  const snap=await pg.locator('canvas').screenshot({path:['jog','pushup','gym-smith-squat23','new46-turkish'].includes(id)?path.join(output,id+'.png'):undefined});
  assert(snap.length>2500,id+' blank/empty frame');
  if(ent.once){await pg.evaluate(()=>window.monarcaSetControls({playing:false,progress:1}));await pg.waitForFunction(()=>document.title==='monarca-ended');await pg.evaluate(()=>window.monarcaSetControls({playing:true,progress:0}));await pg.waitForFunction(()=>document.title==='monarca-ready');}
  results.push({id,...state});console.log('PASS',id,state.duration,state.finite);
 }
 assert.equal(errors.length,0,errors.join('\n'));assert(calls.every(x=>new URL(x).origin===HOST));console.log(JSON.stringify({totalIds:Object.keys(index).length,verifiedWebViewRoutes:results.length,requests:calls.length,external:0,errors}));
 }finally{await b.close()}})().catch(e=>{console.error(e);process.exit(1)});
