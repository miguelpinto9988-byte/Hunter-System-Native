const fs=require('node:fs'),vm=require('node:vm'),assert=require('node:assert/strict');
const path=require('node:path');
const reader=f=>{
 const html=fs.readFileSync(f,'utf8'), source=html.split('<script>')[1].split('</script>')[0], attrs={}, elements={};
 const dom={getElementById(id){return elements[id]??=( {setAttribute(k,v){(attrs[id]??={})[k]=String(v);}} );}};
 const run=vm.runInNewContext(source+';({draw, pose:typeof pose==="function"?pose:null, armPose:typeof armPose==="function"?armPose:null,technicalPose:typeof technicalPose==="function"?technicalPose:null,drawTechnical:typeof drawTechnical==="function"?drawTechnical:null})',{document:dom});
 const mv=(id,p,v)=>{const m=v?.match(/translate\(0 ([\d.e+-]+)\) scale\(1 ([\d.e+-]+)\)/); return m?+m[1]+p*+m[2]:p;};
 return {html,run,attrs,mv};
};
const range=xs=>Math.max(...xs)-Math.min(...xs);
function sample(r) {
 const s=[];
 for(let k=0;k<=360;k++){
   const t=k/360; r.run.draw(t);
   const state=r.run.pose?.(t), arm=r.run.armPose?.(state), profile=r.run.technicalPose?.(state); if (r.run.drawTechnical) r.run.drawTechnical(state); const a=structuredClone(r.attrs);
   const shoulder=r.mv('body',155,a.body.transform), hips=r.mv('body',245,a.body.transform), ankle=r.mv('legs',428,a.legs?.transform);
   const middle=(ankle-shoulder)*(245-155)/(428-155)+shoulder;
   s.push({t,a,state,arm,profile,shoulder,hips,ankle,axisResidual:Math.abs(middle-hips)});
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
const geometryOnly=({range,...links})=>links;
assert.deepEqual(geometryOnly(rows[0].a),geometryOnly(rows.at(-1).a),'loop endpoints');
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
const shadow=r=>{
 const a=r.a; 
 const v=a.cast.transform.match(/^translate\(([\d.e+-]+) ([\d.e+-]+)\)/);
 assert.ok(v&&a.castTorso.d===a.shirt.d&&a.jerseyClip.d===a.shirt.d);
 return {dx:Number(v[1]),dy:Number(v[2]),blur:Number(a.castSoftness.stdDeviation),
     opacity:Number(a.cast.opacity),textile:Number(a.compressionSoft.opacity)};
};
const shadows=rows.map(shadow);
assert.ok(shadows[0].dx>shadows[180].dx&&shadows[0].dy>shadows[180].dy&&shadows[0].blur>shadows[180].blur);
assert.ok(shadows[0].opacity<shadows[180].opacity&&shadows[0].textile<shadows[180].textile);
for (let i=1;i<=162;i++) {
 assert.ok(shadows[i].dx<=shadows[i-1].dx+1e-8&&shadows[i].blur<=shadows[i-1].blur+1e-8,
    'descending chest shadow offset and penumbra contract monotonically');
}
if(before.every(s=>s.arm))for(let i=0;i<rows.length;i++){
 assert.equal(JSON.stringify(rows[i].arm),JSON.stringify(before[i].arm),'no kinematic change from lighting');
 assert.equal(rows[i].a.heelLift.transform,before[i].a.heelLift.transform);
}
const joints=['head','shoulder','hip','ankle','elbow','wrist','toe','palm'];
let minClearance=Infinity,maxProfileStep=0,maxAxisError=0;
for(let i=0;i<rows.length;i++){
 const s=rows[i],p=s.profile;
 assert.ok(p&&p.bodyClearance>0,'modeled head, torso and hips clear the floor');
 minClearance=Math.min(minClearance,p.bodyClearance);
 for(const j of joints){
   const key='tech'+j[0].toUpperCase()+j.slice(1);
   const m=s.a[key+(j==='palm'?'Dot':'')], label=s.a[key+'Label'];
   assert.ok(m&&label&&p[j].every(Number.isFinite));
   close(Number(m.cx),28+(p[j][0]-69)*1.02);close(Number(m.cy),155-p[j][1]*1.05);
   assert.ok(Number(m.cx)>12&&Number(m.cx)<448&&Number(m.cy)>12&&Number(m.cy)<=155);
   if(i) maxProfileStep=Math.max(maxProfileStep,dist(rows[i-1].profile[j],p[j]));
 }
 for(const j of ['shoulder','elbow','wrist']) assert.equal(JSON.stringify(p[j]),JSON.stringify(s.arm[j].slice(1)));
 for(const j of ['toe','palm']) assert.deepEqual(p[j],rows[0].profile[j],'support anchored');
 const axisZ=p.head[1]+(p.ankle[1]-p.head[1])*(p.shoulder[0]-p.head[0])/(p.ankle[0]-p.head[0]);
 maxAxisError=Math.max(maxAxisError,Math.abs(axisZ-p.shoulder[1]));
}
assert.ok(maxAxisError<.4&&maxProfileStep<.55);
assert.deepEqual(rows[0].profile,rows.at(-1).profile);
console.log(JSON.stringify({profile:{minClearance,maxProfileStep,maxAxisError},samples:rows.length,before:stats(before),after:stats(rows),readability:{top:shadows[0],middle:shadows[90],bottom:shadows[180]},arm:{wristTravel:0,maxLinkError,maxElbowStep,maxShoulderStep,topDegrees:elbowAngle[0],bottomDegrees:elbowAngle[180]}},null,2));