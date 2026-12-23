#!/usr/bin/env python3
"""Import the owner's complete CSV as the sole current catalog, retaining record lookups only."""
import argparse,csv,hashlib,json
from pathlib import Path
P=Path(__file__).resolve().parents[1]
A=P/'app/src/main/assets'
SOURCE=P/'tools/data/HunterSystem_V41.20_Catalogo_Completo.csv'
CARDIO_ADDITIONS = (
 'cardio-cross-jack', 'cardio-star-jump',
 'cardio-box-jab-upper', 'cardio-heel-flick-run', 'cardio-knee-hop', 'cardio-squat-front-punch',
 'cardio-stepback-thrust', 'cardio-cross-body-climber',
)
CARDIO_NAMES = {
 'jog': 'Trote en el lugar',
 'jog_short': 'Trote en el lugar · intervalos breves',
 'seatedpunch': 'Boxeo al aire sentado por intervalos',
 'boxinterval': 'Boxeo al aire rápido por intervalos',
 'shadowcombo': 'Boxeo al aire con pasos continuos',
 'shadowcombo_short': 'Boxeo al aire con pasos continuos · intervalos breves',
 'boxupper': 'Boxeo al aire con ganchos ascendentes',
}
def load(f):return json.loads((A/f).read_text(encoding='utf8'))
def save(path,data):path.write_text(json.dumps(data,ensure_ascii=False,separators=(',',':'))+'\n',encoding='utf8')
def rows():
 # Keep the original V41.20 CSV as provenance, not as a way to restore retired IDs.
 with SOURCE.open(encoding='utf-8-sig',newline='') as f: master=list(csv.DictReader(f,delimiter=';'))
 retired={key for key,x in load('legacy-history-index.json').items() if x.get('retiredCardio') or x.get('retiredV4')}
 assert len(master)==len({r['id'] for r in master})==1214
 assert len(retired)==62 and retired <= {r['id'] for r in master}
 return [r for r in master if r['id'] not in retired]
def current_catalog_ids_are_exact(ids):
 """Match the active CSV subset with only explicitly registered native additions."""
 expected=[r['id'] for r in rows()]
 return len(expected)==len(set(expected))==1152 and ids in (expected, expected+list(CARDIO_ADDITIONS))
def setup():
 base=load('catalog.json')
 if not (A/'catalog-update-v41-20.json').exists():
  return {x['id']:x for x in base},list(load('legacy-history-index.json').values())
 delta=load('catalog-update-v41-20.json')
 return {x['id']:x for x in base+delta['exercises']},sum((load(n) for n in ('catalog-sports.json','catalog-hunter2000-extra.json','performance-exercises.json')),[])
def import_csv():
 current,old=setup(); master=rows(); ids={x['id'] for x in master}
 additions=[current.pop(id) for id in CARDIO_ADDITIONS]
 assert ids==set(current) and len(ids)==len(master)==1152
 level={'Básico':0,'Intermedio':1,'Avanzado':2}
 equipment={'Peso corporal':'body','Equipamiento de gimnasio':'gym','Mancuernas':'db'}
 group={'Tren central':'core','Tren superior':'upper','Tren inferior':'lower','Movilidad':'mobility','Cardio':'cardio'}
 variant={'Base':'base','Pausa':'pause','Controlada':'controlled','Lenta':'slow','Corta':'short','Fácil':'easy'}
 result=[]
 for r in master:
  x=dict(current[r['id']])
  keys=[k.strip() for k in r['codigos_materiales'].split(',') if k.strip()]
  x.update(name=CARDIO_NAMES.get(r['id'],r['ejercicio']),group=r['grupo_muscular'],category=r['categoria'],equipment=equipment[r['equipo_base']],baseId=r['id_base'],
           level=level[r['nivel']],unit='sec' if r['unidad']=='Segundos' else 'reps',variant=variant[r['variante']],
           steps=r['tecnica'],cue=r['indicacion'],materialRequirements=keys,catalogSource='V41.20',
           catalogAssignmentV4120={'Consulta técnica':'technical','Automática condicionada':'conditional'}.get(r['asignacion'],'filtered'))
  x['planning49']={**x.get('planning49',{}),'group':group[r['zona_planificacion']],'level':level[r['nivel']]}
  x['catalogMuscles']=r['musculos']
  if r['progresion_v41_20']:x['catalogProgression']=r['progresion_v41_20']
  if r['estado']=='Archivado':x['reactivatedV4120']=True
  # The native cardio revision supersedes the original technique and unit cues.
  if x['id'] in CARDIO_NAMES or x['id']=='squatstep':
   for field in ('steps','cue','catalogProgression','materialRequirements'):
    if field in current[x['id']]:x[field]=current[x['id']][field]
    else:x.pop(field,None)
  result.append(x)
 # Minimal metadata for already recorded exercise IDs, never an exercise source or discovery surface.
 fields=('id','name','category','group','unit','equipment','sides','baseId','planning49','recordExternalLoad','sport','sequenceParts','sequenceLabels','compositeSequence','motionReference')
 history={x['id']:x if x.get('retiredCardio') or x.get('retiredV4') else {k:x[k] for k in fields if k in x} for x in old if x['id'] not in ids}
 assert len(history)==len(old)
 save(A/'catalog.json',result+additions)
 save(A/'legacy-history-index.json',history)
 for name in ('catalog-update-v41-20.json','catalog-sports.json','catalog-hunter2000-extra.json','performance-exercises.json'):
  (A/name).unlink(missing_ok=True)
def check(apk=None):
 master=rows(); expected=[r['id'] for r in master]
 def audit(read,names):
  a=json.loads(read('catalog.json'))
  base=a[:len(expected)]
  extra=a[len(expected):]
  assert [x['id'] for x in base]==expected
  assert len(expected)==len(set(expected))==1152
  assert [x['id'] for x in extra]==list(CARDIO_ADDITIONS)
  index=json.loads(read('monarca3d/index.json'))
  for x in extra:
   assert x['catalogSource']=='MONARCA-CARDIO-118' and x['demoFlavor']=='monarca3d',x['id']
   assert x['category']=='Cardio' and x['unit'] in ('sec','reps'),x['id']
   assert index[x['id']]['file']=='v4-'+x['id']+'.json' and index[x['id']]['clip'],x['id']
  assert {x['id'] for x in a if x.get('reactivatedV4120')}=={r['id'] for r in master if r['estado']=='Archivado'}
  assert {x['id'] for x in a if x['catalogAssignmentV4120']=='technical'}=={r['id'] for r in master if r['asignacion']=='Consulta técnica'}
  for x,r in zip(base,master):
   assert (x['name'],x['group'],x['category'],x['baseId'])==(CARDIO_NAMES.get(x['id'],r['ejercicio']),r['grupo_muscular'],r['categoria'],r['id_base']),x['id']
   assert x['unit']=={'Segundos':'sec','Repeticiones':'reps'}[r['unidad']],x['id']
   if x.get('unitBeforeReview')=='sec':
    assert x['unit']=='reps' and x.get('repetitionCounting') and x['repetitionCounting'] in x['cue'],x['id']
    assert x['tempoSeconds18']>0 and 0<x['repRange19'][0]<=x['repRange19'][1],x['id']
  expected_units={x['id']:x['unit'] for x in a}
  routines=json.loads(read('routines.json'))
  assert len(routines)==len({r['id'] for r in routines})==388
  for routine in routines:
   assert all(step.get('exerciseId') in expected_units for step in routine.get('sourceSequence',{}).get('steps',[]) if step.get('kind')=='exercise'),routine['id']
   for item in routine['items']:
    assert item['id'] in expected_units,(routine['id'],item['id'])
    if 'unit' in item and not routine.get('sourceSequence'):
     assert item['unit']==expected_units[item['id']],(routine['id'],item['id'])
  h=json.loads(read('legacy-history-index.json'));assert not set(expected_units)&set(h);assert len(h)==3899
  historical={key for key,row in h.items() if row.get('retiredCardio')}
  assert historical=={key for key,row in load('legacy-history-index.json').items() if row.get('retiredCardio')}
  assert set(index)==set(expected_units)
  assert all(key not in index for key in historical)
  assert {key for key,row in h.items() if row.get('retiredV4')}=={'new46-bigtoestretch','new46-shortfoot','new46-toeyoga','new46-toetowel'}
  equipment=json.loads(read('catalog-required-equipment.json'))
  assert set(equipment)<=set(expected) and equipment['towelrow']==['towel']
  assert equipment['home-ham-slide23']==['towel']
  historical_apparatus=json.loads(read('legacy-history-apparatus.json'))
  assert set(historical_apparatus)<=set(h) and historical_apparatus['hx_cardio_0006']['illustrationType']=='Intervalo compuesto'
  for f in ('catalog-update-v41-20.json','catalog-sports.json','catalog-hunter2000-extra.json','performance-exercises.json'):assert f not in names,f
  print(f'V41.20: {len(base)} vigentes + {len(extra)} de cardio, {len(routines)} plantillas y {len(h)} registros históricos')
 if apk:
  import zipfile
  with zipfile.ZipFile(apk) as z:audit(lambda x:z.read('assets/'+x),{x.removeprefix('assets/') for x in z.namelist() if x.startswith('assets/')})
 else:audit(lambda x:(A/x).read_bytes(),{p.name for p in A.iterdir()})
if __name__=='__main__':
 p=argparse.ArgumentParser();p.add_argument('--import',dest='run_import',action='store_true');p.add_argument('--apk');a=p.parse_args()
 if a.run_import:import_csv()
 check(a.apk)
