const assert=require('node:assert/strict'), fs=require('fs'),path=require('path');
const base=process.argv[2];const src=process.argv[3];const proof=process.argv[4];
const index=JSON.parse(fs.readFileSync(path.join(base,'index.json')));
const fixtures=['gym-pressincline30-ecc30','gym-lateralm30','gym-cable-lateral23-pause23','gym-shoulderm30',
 'new46-trxtriceps','pau-overtriceps','lyingtricep_slow','new46-tricepsstretch','gym-tricepsm30','gym-dipassist30'];
const HOST='https://monarca3d.local';
const rules="default-src 'none'; script-src 'self'; connect-src 'self' blob: data:; style-src 'self' 'unsafe-inline'; img-src 'self' blob: data:; worker-src 'none'; frame-src 'none'; form-action 'none'; base-uri 'none'";
(async()=>{
 const {chromium}=require('playwright');
 const bin=(await import('@sparticuz/chromium')).default;
 const b=await chromium.launch({headless:true,executablePath:await bin.executablePath(),args:[...bin.args,'--enable-unsafe-swiftshader','--no-sandbox']});
 const ctx=await b.newContext({viewport:{width:390,height:340},offline:true});
 const requests=[],errs=[];
 await ctx.route('**/*',async route=>{
  const u=new URL(route.request().url()); requests.push(u.href);
  if(u.origin!==HOST){await route.abort();return}
  const n=u.pathname.slice(1);
  const local=n==='viewer.html'||n==='viewer.js';
  if(!local&&!/^(models\/[a-z0-9_-]+\.json|chunks\/[0-9a-f]{64}\.bin)$/.test(n)){await route.abort();return}
  const file=path.join(local?src:base,n); if(!fs.existsSync(file)){await route.fulfill({status:404,body:''});return}
  await route.fulfill({path:file,headers:{'Content-Security-Policy':rules,'Cache-Control':'no-store','X-Content-Type-Options':'nosniff'},contentType:n.endsWith('.js')?'text/javascript':n.endsWith('.json')?'application/json':n.endsWith('.html')?'text/html':'application/octet-stream'});
 });
 const p=await ctx.newPage();p.on('pageerror',x=>errs.push(x.message));const result={};
 for(const id of fixtures){
  const row=index[id];assert.ok(row,id);
  const url=new URL(HOST+'/viewer.html');url.searchParams.set('file',row.file);url.searchParams.set('clip',row.clip);
  await p.goto(url.toString());await p.waitForFunction(()=>document.title!=='monarca-loading',{},{timeout:20000});
  assert.equal(await p.title(),'monarca-ready',id);
  const initial=await p.locator('canvas').screenshot();
  await p.evaluate(()=>window.monarcaSetControls({progress:.4, playing:false, angle:1}));
  await p.waitForTimeout(120);
  const pose=await p.locator('canvas').screenshot({path:id===fixtures[0]?proof:undefined});
  assert.notDeepEqual(initial,pose,id);
  await p.evaluate(()=>window.monarcaSetControls({playing:true,speed:.5,mirror:true}));
  await p.waitForTimeout(300);
  assert.notDeepEqual(pose,await p.locator('canvas').screenshot());
  result[id]='passed';
 }
 const bad=new URL(HOST+'/viewer.html');bad.searchParams.set('file',index[fixtures[0]].file);bad.searchParams.set('clip','No such clip');
 await p.goto(bad.toString());await p.waitForFunction(()=>document.title==='monarca-error');
 assert.deepEqual(errs,[]);assert(requests.every(x=>new URL(x).origin===HOST));
 console.log(JSON.stringify({offline:true,clips:result,unknownClip:'rejected',requests:requests.length,pageErrors:errs}));
 await b.close();
})().catch(e=>{console.error(e);process.exit(1)});
