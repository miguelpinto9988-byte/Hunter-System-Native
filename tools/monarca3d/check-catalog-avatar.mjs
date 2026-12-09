import assert from 'node:assert/strict';
import fs from 'node:fs';
import path from 'node:path';
import { catalogAvatar } from './catalog-avatar.mjs';
const base = process.argv[2]; // unzipped the APK assets/monarca3d directory
const overlay = process.argv[3] ?? base;
const read = (dir,name) => fs.readFileSync(path.join(dir,name));
const fetchLocal = async (f,mode) => mode==='json' ? JSON.parse(read(overlay,f)) : read(overlay,f);
const index=JSON.parse(read(base,'index.json'));
const map=await fetchLocal('avatar/map.json','json');
let models=0, clips=0;
const batches=new Map();
for (const row of Object.values(index)) {
  if (!batches.has(row.file)) batches.set(row.file,[]);
  batches.get(row.file).push(row.clip);
}
for (const [filename,names] of batches) {
  const data=JSON.parse(read(base,'models/'+filename));
  const orig=JSON.parse(data.json);
  const chunks=data.pack.map(h=>read(base,'chunks/'+h+'.bin'));
  const [patch,packs,kind]=await catalogAvatar(data,chunks,filename,names[0],fetchLocal);
  assert.notEqual(kind,'original',filename);
  assert.ok(patch.bytes<20000000 && patch.bytes%4===0);
  assert.ok(Buffer.byteLength(patch.json)<3000000 && Buffer.byteLength(patch.json)%4===0);
  for (const [o,g,s,n] of patch.parts) {
    assert.ok(o>=0&&o+n<=patch.bytes&&g>=0&&g<packs.length&&s>=0&&s+n<=packs[g].length);
  }
  const doc=JSON.parse(patch.json);
  assert.equal(doc.buffers[0].byteLength,patch.bytes);
  if(kind==='torso') {
    assert.deepEqual(doc.animations,orig.animations);
    assert.deepEqual(doc.skins,orig.skins);
    assert.deepEqual(doc.nodes,orig.nodes);
    const touched=new Set(['Piel visible','Polo deportivo']);
    for(const node of doc.nodes)if('mesh'in node&&!touched.has(node.name))assert.deepEqual(doc.meshes[node.mesh],orig.meshes[node.mesh]);
    const shirt=doc.meshes[doc.nodes.find(n=>n.name==='Polo deportivo').mesh];
    const skin=doc.meshes[doc.nodes.find(n=>n.name==='Piel visible').mesh];
    assert.equal(skin.primitives.length,2);
    assert.ok(shirt.primitives.length>=3);
    for(const {attributes} of shirt.primitives.concat(skin.primitives)) {
      const counts=Object.values(attributes).map(a=>doc.accessors[a].count);
      assert.ok(counts.every(n=>n===counts[0]),filename);
    }
  }
  for(const clip of names)assert.equal(doc.animations.filter(a=>a.name===clip).length,1,clip);
  models++;clips+=names.length;
}
assert.equal(Object.keys(map.files).length,models-1);
console.log(JSON.stringify({models,clips}));
