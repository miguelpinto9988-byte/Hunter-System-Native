const fs=require('node:fs'), vm=require('node:vm'), assert=require('node:assert/strict');
function load(h, reducedMotion, open) {
 let scheduled, writes=0;const attrs={}, elements={};
 const elem=id=>elements[id]??=new Proxy({open:id==='techProfile'&&open,setAttribute(k,v){writes++;(attrs[id]??={})[k]=String(v);},
    getAttribute(k){return attrs[id]?.[k];},removeAttribute(k){if(attrs[id]?.[k]!=null){delete attrs[id][k];writes++;}}},{
    set(target,k,v){if(k==='textContent'||k==='value')writes++;target[k]=v;return true;}
 });
 const run=vm.runInNewContext(h.split('<script>')[1].split('</script>')[0]+';({draw,enablePlaybackForBenchmark:()=>{playing=true}})',{
   document:{getElementById:elem},requestAnimationFrame(cb){scheduled=cb;return 1;},cancelAnimationFrame(){scheduled=null;},
   matchMedia(q){assert.equal(q,'(prefers-reduced-motion: reduce)');return {matches:reducedMotion};}
 });
 return {run,elem,attrs,get writes(){return writes;},tick(t){assert.ok(scheduled);scheduled(t);},pending:()=>Boolean(scheduled)};
}
const next=fs.readFileSync(process.argv[2]||__dirname+'/index.html','utf8');
const base=process.argv[3]&&fs.readFileSync(process.argv[3],'utf8');
function benchmark(h,open) {
 const m=load(h,false,open); m.run.enablePlaybackForBenchmark();
 const n=m.writes; for(let i=0;i<=360;i++)m.run.draw(i/360);
 return m.writes-n;
}
const normal=load(next,false,false), reduced=load(next,true,false);
assert.equal(normal.pending(),false);assert.equal(reduced.pending(),false);
assert.equal(Boolean(normal.elem('slow').checked),false);assert.equal(reduced.elem('slow').checked,true);
for(const m of [normal,reduced]){
 m.elem('play').onclick();assert.equal(m.elem('play').textContent,'Pausar');
 m.tick(1000);m.tick(1900);
}
assert.equal(normal.elem('range').value,'250');assert.equal(reduced.elem('range').value,'125');
normal.elem('range').value='500';
normal.elem('range').oninput({target:normal.elem('range')});
assert.equal(normal.pending(),false);assert.equal(normal.elem('play').textContent,'Reproducir');
assert.match(normal.attrs.range['aria-valuetext'],/^50 %, Punto más bajo$/);
assert.equal(normal.attrs.techHead,undefined);
normal.elem('techProfile').open=true; normal.elem('techProfile').ontoggle();assert.ok(normal.attrs.techHead.cx);
normal.elem('restart').onclick();assert.match(normal.attrs.range['aria-valuetext'],/^0 %, Brazos extendidos$/);
const results={after:{closed:benchmark(next,false),open:benchmark(next,true)}};
if(base){
 results.before={closed:benchmark(base,false),open:benchmark(base,true)};
 assert.ok(results.after.closed<results.before.closed&&results.after.open<results.before.open);
}
console.log(JSON.stringify(results));