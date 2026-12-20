const fs=require('node:fs'),vm=require('node:vm'),assert=require('node:assert/strict');
const path=require('node:path');
const reader=f=>{
 const html=fs.readFileSync(f,'utf8'), source=html.split('<script>')[1].split('</script>')[0], attrs={}, elements={};
 const dom={getElementById(id){return elements[id]??=( {setAttribute(k,v){(attrs[id]??={})[k]=String(v);}} );}};
 const run=vm.runInNewContext(source+';({draw, pose:typeof pose==="function"?pose:null, armPose:typeof armPose==="function"?armPose:null})',{document:dom});
 const mv=(id,p,v)=>{const m=v?.match(/translate\(0 ([\d.e+-]+)\) scale\(1 ([\d.e+-]+)\)/); return m?+m[1]+p*+m[2]:p;};
 return {html,run,attrs,mv};
};
const range=xs=>Math.max(...xs)-Math.min(...xs);
function sample(r) {
 const s=[];
 for(let k=0;k<=360;k++){
   const t=k/360; r.run.draw(t);
   const a=structuredClone(r.attrs), state=r.run.pose?.(t), arm=r.run.armPose?.(state);
   const shoulder=r.mv('body',155,a.body.transform), hips=r.mv('body',245,a.body.transform), ankle=r.mv('legs',428,a.legs?.transform);
   const middle=(ankle-shoulder)*(245-155)/(428-155)+shoulder;
   s.push({t,a,state,arm,shoulder,hips,ankle,axisResidual:Math.abs(middle-hips)});
 }
 return s;
}
const base=reader(process.argv[3]||path.join(__dirname,'index.html')), candidate=reader(process.argv[2]||path.join(__dirname,'index.html'));
const before=sample(base), rows=sample(candidate);
const stats=items=>({maximumAxisResidual:Math.max(...items.map(s=>s.axisResidual)), ankleScreenTravel:range(items.map(s=>s.ankle)), shoulderScreenTravel:range(items.map(s=>s.shoulder)), toeScreenTravel:range(items.map(s=>s.state?.toeY??451)), heelElevationTravel:range(items.map(s=>s.state?.ankleZ??0))});
const close=(a,b,epsilon=1e-8)=>assert.ok(Math.abs(a-b)<epsilon,`${a} != ${b}`);
assert.match(candidate.html,/<use href="#hand"\/><use href="#hand" transform="translate\(400 0\)scale\(-1 1\)"\/>/);
assert.match(candidate.html,/<use href="#boot"\/><use href="#boot" transform="translate\(400 0\)scale\(-1 1\)"\/>/);
assert.match(candidate.html,/<circle cx="175" cy="451"/);
assert.match(candidate.html,/<circle cx="225" cy="451"/);
for(const s of rows){
 const p=s.state;
 assert.ok(p && Object.values(p).every(Number.isFinite));
 assert.equal(s.a.legs.transform,s.a.body.transform,'torso and legs share projected rigid axis');
 for (const id of ['arm','shirt','sideFoot','sideCalf','heelLift']) assert.ok(s.a[id]&&Object.values(s.a[id]).every(v=>!v.includes('NaN')&&!v.includes('Infinity')));
 assert.ok(p.ankleZ>0,'heel stays off floor');
 close(Math.hypot(p.toeY-p.ankleY,p.ankleZ),p.foot);
 close(s.axisResidual,0);
 close(p.toeY,451);
}
assert.deepEqual(rows[0].a,rows.at(-1).a,'loop endpoints');
assert.ok(rows[0].state.shoulderZ-rows[180].state.shoulderZ>35,'shoulders visibly lower in profile geometry');
assert.ok(Math.abs(rows[180].state.shoulderZ-rows[162].state.shoulderZ)<1e-6,'bottom hold');
assert.ok(rows[0].a.heelLift.transform!==rows[180].a.heelLift.transform);
assert.ok(rows[0].a.arm.d!==rows[180].a.arm.d);
assert.ok(stats(rows).ankleScreenTravel>4&&stats(rows).toeScreenTravel===0);

const dist=(a,b)=>Math.hypot(...a.map((x,i)=>x-b[i]));
const fixedWrist=rows[0].arm.wrist;
const angle=(a,b,c)=>Math.acos(Math.max(-1,Math.min(1,(a*a+b*b-c*c)/(2*a*b))))*180/Math.PI;
let maxLinkError=0, maxElbowStep=0, maxShoulderStep=0;
const elbowAngle=[];
for(let i=0;i<rows.length;i++){
 const q=rows[i], arm=q.arm;
 assert.deepEqual(arm.wrist,fixedWrist,'wrist anchor must not move');
 const upper=dist(arm.shoulder,arm.elbow), fore=dist(arm.elbow,arm.wrist);
 close(upper,arm.upper);close(fore,arm.fore);
 const armPath=q.a.arm.d,forePath=q.a.forearm.d;
 assert.ok(armPath.startsWith('M')&&forePath.startsWith('M')&&!armPath.includes('NaN')&&!forePath.includes('NaN'));
 maxLinkError=Math.max(maxLinkError,Math.abs(upper-arm.upper),Math.abs(fore-arm.fore));
 elbowAngle.push(angle(upper,fore,dist(arm.shoulder,arm.wrist)));
 if(i){maxElbowStep=Math.max(maxElbowStep,dist(rows[i-1].arm.elbow,arm.elbow));maxShoulderStep=Math.max(maxShoulderStep,dist(rows[i-1].arm.shoulder,arm.shoulder));}
}
assert.ok(elbowAngle[0]>150&&elbowAngle[0]<180,'model extended at top; not a prescription');
assert.ok(elbowAngle[0]-elbowAngle[180]>70,'visible elbow bend at bottom');
assert.ok(maxElbowStep<.5&&maxShoulderStep<.5,'no frame jumps');
assert.deepEqual(rows[0].arm,rows.at(-1).arm);
console.log(JSON.stringify({samples:rows.length,before:stats(before),after:stats(rows),arm:{wristTravel:0,maxLinkError,maxElbowStep,maxShoulderStep,topDegrees:elbowAngle[0],bottomDegrees:elbowAngle[180]}},null,2));