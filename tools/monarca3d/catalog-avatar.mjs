/** Apply the approved torso only to asset descriptors audited in advance.
 * Existing bone tracks, camera routing, and equipment stay unchanged. */
export async function catalogAvatar(data, packs, filename, clip, fetchLocal) {
  if (filename === 'singletricep-8ac924855dfa.json' && clip === 'Extensión de tríceps tumbado unilateral') {
    const pilot = await fetchLocal('avatar/pilot.json','json');
    if (!Array.isArray(pilot.pack) || pilot.pack.length !== 2 ||
        pilot.pack[0] !== data.pack[0] || !/^[a-f0-9]{64}$/.test(pilot.pack[1])) throw Error('Piloto 3D inválido');
    return [pilot, [packs[0],new Uint8Array(await fetchLocal('avatar/'+pilot.pack[1]+'.bin','arrayBuffer'))], 'pilot'];
  }
  const patch = await fetchLocal('avatar/map.json','json');
  if (!Object.hasOwn(patch.files,filename)) return [data,packs,'original'];
  const plan = patch.codecs[patch.files[filename]];
  const shared = new Uint8Array(await fetchLocal('avatar/mesh.bin','arrayBuffer'));
  const doc = JSON.parse(data.json);
  const byName = new Map(doc.nodes.map(n=>[n.name,n]));
  const shirt = doc.meshes[byName.get('Polo deportivo').mesh];
  const skin = doc.meshes[byName.get('Piel visible').mesh];
  const image = doc.images.find(i=>i.name==='polo-textil');
  if (shirt.primitives.length !== plan.shirt.length || skin.primitives.length !== 1 || !image) throw Error('Malla 3D incompatible');
  const parts=data.parts.slice();
  let cursor=data.bytes;
  function view(src,target){
    const [offset,size]=src;
    if (!Number.isSafeInteger(offset)||!Number.isSafeInteger(size)||offset<0||size<1||offset+size>shared.length)throw Error('Segmento de avatar inválido');
    cursor=(cursor+3)&~3;
    const v={buffer:0,byteOffset:cursor,byteLength:size};
    if(target)v.target=target;
    parts.push([cursor,2,offset,size]);cursor+=size;
    return doc.bufferViews.push(v)-1;
  }
  function accessor(record,index=false){
    const {src,...a}=record;
    a.bufferView=view(src,index?34963:34962);
    return doc.accessors.push(a)-1;
  }
  function attrs(records){
    return Object.fromEntries(Object.entries(records).map(([name,p])=>[name,accessor(p)]));
  }
  for (const [i,q] of shirt.primitives.entries()) {
    if (plan.shirt[i].indices) q.indices=accessor(plan.shirt[i].indices,true);
    Object.assign(q.attributes,attrs(plan.shirt[i].attrs));
  }
  Object.assign(skin.primitives[0].attributes,attrs(plan.skin));
  skin.primitives.push({material:skin.primitives[0].material,indices:accessor(plan.liner.indices,true),attributes:attrs(plan.liner.attrs)});
  image.bufferView=view(patch.texture);
  const bytes=(cursor+3)&~3;
  doc.buffers[0].byteLength=bytes;
  let json=JSON.stringify(doc);
  json+=' '.repeat((4-(new TextEncoder().encode(json).length%4))%4);
  return [{...data,parts,bytes,json},[...packs,shared],'torso'];
}
