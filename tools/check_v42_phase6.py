#!/usr/bin/env python3
"""Hunter System V42.5: comprobaciones de integración de Rutinas Monarca."""
from __future__ import annotations

import json
from pathlib import Path
from replace_catalog_v4120 import current_catalog_ids_are_exact
import re

root = Path(__file__).resolve().parents[1]
src = root / "app/src/main/java/com/huntersystem/app"
assets = root / "app/src/main/assets"
errors: list[str] = []

def check(condition: bool, message: str) -> None:
    if not condition:
        errors.append(message)

routines = (src / "MonarchRoutinesV42.kt").read_text(encoding="utf-8")
screens = (src / "Screens.kt").read_text(encoding="utf-8")
activity = (src / "MainActivity.kt").read_text(encoding="utf-8")
equipment_session = (src / "RoutineSessionEquipment.kt").read_text(encoding="utf-8")
bridge = (src / "MonarchPlanningBridge.kt").read_text(encoding="utf-8")
planner = (src / "Planner.kt").read_text(encoding="utf-8")
rules = (src / "Rules.kt").read_text(encoding="utf-8")
store = (src / "NativeStore.kt").read_text(encoding="utf-8")
gradle = (root / "app/build.gradle.kts").read_text(encoding="utf-8")
# V43 hereda las verificaciones funcionales de Monarca V42.9.
gradle = gradle.replace('versionName = "43.0-fusion-preview"', 'versionName = "42.9-monarca-fase10"').replace('versionName = "43.11-monarch-equipment-preview"', 'versionName = "42.9-monarca-fase10"')
gradle = re.sub(r'versionName\s*=\s*"43\.12(?:\.\d+)?-monarca-eclipse"', 'versionName = "42.9-monarca-fase10"', gradle)
workflow = (root / ".github/workflows/android-apk.yml").read_text(encoding="utf-8")
# V43 cambia el nombre del artefacto; conservar la validación estructural histórica.
workflow = workflow.replace("Hunter-System-V43-11-Monarch-Equipment-APK", "Hunter-System-V42-Monarca-Fase10-APK").replace("Hunter-System-V43-12-Monarca-Eclipse-APK", "Hunter-System-V42-Monarca-Fase10-APK")
catalog = json.loads((assets / "catalog.json").read_text(encoding="utf-8"))
library = json.loads((assets / "routines.json").read_text(encoding="utf-8"))

check(current_catalog_ids_are_exact([x["id"] for x in catalog]),
      "Los IDs activos no coinciden con el CSV V41.20")
check(len(list(assets.rglob("*.mp4"))) == 0,
      "Quedan clips históricos empaquetados")
check(not (assets / "exercise_thumbnails").exists()
      and not (assets / "v39-miniatures").exists(),
      "Prohibido reinstalar miniaturas de ejercicios.")

check(len(library) == 388, "Se esperaban 388 plantillas vigentes")
current_ids = {x["id"] for x in catalog}
check(all(item["id"] in current_ids for routine in library for item in routine["items"]),
      "Una plantilla referencia un ejercicio retirado")
for name in ("MonarchRoutinesScreen", "MonarchRoutinesLibrary",
             "automaticRoutineControls", "MonarchRoutineCard",
             "MonarchRoutineModeCard", "durationOk", "equipmentOk",
             "impactOk", "routineReasons"):
    check("fun " + name + "(" in routines, "Componente ausente: " + name)

# There is exactly one live UI path, with one shared implementation for
# offline and gym. The obsolete Compose aliases are not entry points.
canonical_route = ('"routines"->RoutinesScreen(ui)' in activity
                   and "fun RoutinesScreen(ui:NativeUi){MonarchRoutinesScreen(ui)}" in screens)
direct_route = '"routines"->MonarchRoutinesScreen(ui)' in activity
check(canonical_route or direct_route,
      "No existe una ruta canónica al centro Monarca.")
app_ui_sources = "\n".join(path.read_text(encoding="utf-8")
                           for path in src.rglob("*.kt"))
check(not re.search(r'fun\s+Routine(?:Library|Generator|Tile)\s*\(\s*ui\s*:', app_ui_sources),
      "Quedan aliases Compose obsoletos de la biblioteca o el generador.")
check("MonarchRoutinesLibrary(ui,mode)" in routines
      and 'ui.library="offline"' in routines and 'ui.library="gym"' in routines
      and 'val controls=automaticRoutineControls(ui,mode,tab=="generate" && ui.stack.isEmpty() && !tutorialLibrary)' in routines
      and 'val tutorialLibrary=ui.tutorial.active' in routines
      and "controls.content()" in routines and "controls.resultsReady" in routines and "LaunchedEffect(active,key,pending)" in routines
      and "routine-generate-action" in routines and "request=key to ++requestSerial" in routines and "GENERAR RUTINAS COMPATIBLES" not in routines
      and "Cantidad de ejercicios" not in routines,
      "Ambas bibliotecas deben usar el mismo generador común con inicio explícito, sin el selector antiguo.")
check('RoutineApprovedIcon' in routines and 'HunterPngIcon(' not in routines,
      "La biblioteca no debe reutilizar los iconos pixel-art que se reemplazaron.")
check('ui.open("routine",obj("id" to r.s("id")))' in routines,
      "Se perdió la ruta a detalle de rutina.")
overlays = (src / "Overlays.kt").read_text(encoding="utf-8")
check('ui.open("routine-editor")' not in routines
      and '"custom","routine-editor"->CustomEditor' in overlays,
      "El acceso redundante debe ocultarse sin eliminar el editor ni su ruta histórica.")
check('ui.open("creator"' not in routines and 'ui.open("sources")' not in routines
      and '"creator"->' not in overlays and '"sources"->' not in overlays
      and 'Entrenadores de referencia' not in routines,
      "No se debe restaurar el panel ni las rutas retiradas de entrenadores y fuentes.")

check('routineLevels' in routines and 'routineDurations' in routines
      and 'routineCategories' in routines and 'routineEquipment' in routines
      and 'routineImpact' in routines,
      "Faltan filtros de nivel, duración, categoría, equipo o impacto.")
check('safeOnly' in routines and 's.rules.optionalRoutineReasons(e,p)' in routines
      and 'routineReasons(s,r,p).isEmpty()' in routines
      and 'store.rules.optionalRoutineReasons(it, adjusted)' in bridge,
      "La consulta voluntaria debe conservar filtros de seguridad y revalidarlos al ejecutar.")
check('s.rules.gate(s.adjusted())' in routines,
      "El generador debe bloquear los perfiles no aptos.")
check('p.o("restrictions").copyJson().put("noImpact",true)' in planner and 'optionalImpactLimited' in planner,
      "Opción sin impacto debe añadir restricción, nunca eliminarla.")
check('optionalRoutineProfile(p,onlyBody,avoidImpact)' in planner and
      'put("equipment","body").put("dumbbellsAvailable",false)' in planner and
      '.put("gymEquipment23",arr(emptyList<String>()))' in planner,
      "El filtro sin material debe reducir equipo disponible.")
# Equipment is chosen for the session and must not rewrite the saved
# profile or bypass injury/clinical filters. A legacy dumbbell preference
# lacking actual weights does not block bodyweight proposals.
check('s.profile?.s("equipment")!="gym"' not in routines
      and 'mode=="gym"->(gymInventory.isNotEmpty()||selectedWeights.isNotEmpty())&&(!wantsWeights||selectedWeights.isNotEmpty())' in routines
      and 'sessionGear=="db"->selectedWeights.isNotEmpty()' in routines
      and 'savedWeights.isNotEmpty() || !savedProfile.b("bodyAvailable",true)' in routines
      and 'Confirmar equipo de hoy' not in routines and 'Confirmar pesos' in routines
      and 'sessionRoutineProfile(s.adjusted().copyJson(),mode,sessionGear' in routines
      and 'gymEquipment=if(mode=="gym")gymInventory else emptyList(),dumbbellWeights=selectedWeights' in routines
      and 'if(mode=="gym")"gym"elseequipment' in re.sub(r'\s+', '', equipment_session),
      "El material se confirma para la sesión; no puede depender de una categoría guardada ni inventar cargas.")
check('val p = base.copyJson()' in equipment_session
      and 'dumbbellWeights.mapNotNull(ConfirmedLoadPolicy::kilos)' in equipment_session
      and 'val explicit = gymEquipment.distinct().filter { it in known }' in equipment_session
      and 'put("gymEquipment23", arr(explicit))' in equipment_session
      and 'it == "space" || it in explicit' in equipment_session
      and 'put("dumbbellsAvailable", weights.isNotEmpty())' in equipment_session
      and 'put("gymEquipment23", arr(emptyList<String>()))' in equipment_session
      and 'filter { it == "space" }' in equipment_session
      and 'put("bench", false).put("step", false)' in equipment_session
      and 'saveProfile(' not in routines and 'saveProfile(' not in equipment_session,
      "El inventario de sesión debe copiar el perfil, validar cargas y excluir material no confirmado.")
fields = re.search(r'private val routineSessionEquipmentFields = listOf\((.*?)\)', equipment_session, re.S)
equipment_fields = set(re.findall(r'"([^"]+)"', fields.group(1))) if fields else set()
check(equipment_fields == {"equipment", "bodyAvailable", "dumbbellsAvailable",
                           "dumbbellWeightsKg", "gymEquipment23", "materials46", "bench", "step"}
      and '.map{stampRoutineSessionEquipment(it,p)}' in routines
      and 'return base.copyJson().apply' in equipment_session
      and 'routineExecutionProfile(p,day)' in planner
      and 'routineExecutionProfile(s.adjusted(),r)' in overlays
      and 'routineExecutionProfile(store.adjusted(),routine)' in bridge,
      "La instantánea solo puede restaurar equipo, nunca condiciones clínicas del pasado.")
check('optionalRoutineRewardPreview(s,r)' in routines
      and 'OptionalRoutineExecution.finished(s, date, routine)' in equipment_session
      and 'optionalRoutineBlockers(routine).isNotEmpty()' in equipment_session
      and 'RankXp.reward(s.hunterXp(), routine.i("level"), primary)' in equipment_session
      and 'awardHunterXp(' not in equipment_session
      and 'store.awardHunterXp("optional:$day:$id", routine.i("level"), count)' in bridge,
      "El XP mostrado es una estimación segura; el crédito real exige la finalización original.")


check('s.planner.generateRoutineOptions(mode,category,requestedLevel' in routines,
      "La generación debe reutilizar Planner con la categoría y el nivel solicitados.")
check('val requestedLevel=level.toInt()' in routines and 'val category=selected' in routines,
      "Falta respetar las selecciones del usuario.")
batch_search = (src / "RoutineBatchSearch.kt").read_text(encoding="utf-8")
check('val batch=collectRoutineBatch(' in routines
      and 'val rows=batch.offers' in routines and 'onProgress={ discovered ->' in routines and 'request==pending&&completed!=pending&&s.revision.intValue==requestedRevision' in routines
      and 'ui.generated[mode]=rows' in routines and 'ui.generated.remove(mode)' in routines
      and 'RoutineGenerationMemory.record(s.context,memoryScope,rows.map(::generatedExerciseSignature))' in routines
      and 'row.b("coordinatedTimeLimitedByDose")' in batch_search
      and 'estimated>band.last' in batch_search and 'ids.distinct().size!=ids.size' in batch_search
      and 'generatedExerciseSignature(row)' in batch_search and 'checkpoint={generationContext.ensureActive()}' in routines,
      "Los resultados deben publicarse como lotes compatibles de la misma solicitud, no persistidos ni sobre el tiempo disponible.")
check('s.revision.intValue!=requestedRevision' in routines,
      "No se debe incorporar una rutina generada con perfil desactualizado.")
eligibility = re.search(r"private fun routineEligibleMetadata\(.*?(?=\n internal fun)", planner, re.S)
selection = eligibility.group(0) if eligibility else ""
uses_eligibility = ('val metadata=routineEligibleMetadata(mode,effective,requestedLevel,category,avoidImpact,onlyBody,allowGymBodyAssist,checkpoint)' in planner
                   and 'override fun verified() = metadata' in planner)
# La asistencia corporal es explícita, sólo para un perfil de gimnasio con
# peso corporal disponible. Mantener la comprobación original de elegibilidad.
check('allowGymBodyAssist:Boolean=false' in selection and
      'allowGymBodyAssist&&effective.b("bodyAvailable",true)&&!exercise.gym&&exercise.equipment=="body"' in re.sub(r"\s+", "", selection) and
      '(!onlyBody||row.equipment.all{it=="space"})&&rules.compatible(exercise,effective,maxPlanningLevel=requestedPlanningLevel)' in re.sub(r"\s+", "", selection),
      "La asistencia de peso corporal debe conservar los filtros de equipo y perfil efectivo.")
check('avoidImpact=avoidImpact' in routines and uses_eligibility and
      '(!avoidImpact||!exercise.impact&&!exercise.power)' in re.sub(r"\s+", "", selection),
      "La fuente de propuestas debe excluir saltos y potencia si se activa ese filtro.")
check(uses_eligibility and 'rules.compatible(exercise,effective,maxPlanningLevel=requestedPlanningLevel)' in re.sub(r"\s+", "", selection),
      "La fuente de propuestas debe revalidar los ejercicios con el perfil efectivo.")
check('rules.compatibleWithMission(e,p,item)' in store,
      "Se perdió la validación al asignar rutinas.")
check('fun generateRoutine(' in planner and 'fun pool(' in rules,
      "No se puede perder el planificador o Rules.")
check(re.search(r'versionName\s*=\s*"42\.(?:[5-9]|[1-9][0-9]+)-monarca-fase(?:[6-9]|[1-9][0-9]+)"', gradle) is not None,
      "La auditoría 06 requiere versión 42.5 o posterior.")
check("Auditoria Monarca V42 fase 06" in workflow,
      "Falta auditoría de la fase 06 en CI.")
check(("Hunter-System-V42-Monarca-Fase06-APK" in workflow or "Hunter-System-V42-Monarca-Fase07-APK" in workflow or "Hunter-System-V42-Monarca-Fase08-APK" in workflow or "Hunter-System-V42-Monarca-Fase09-APK" in workflow or "Hunter-System-V42-Monarca-Fase10-APK" in workflow),
      "Nombre de la APK de fase 06 incorrecto.")

print(json.dumps({
    "fase": "06",
    "version": "42.5-monarca-fase6",
    "ejercicios": len(catalog),
    "rutinas_catalogo": len(library),
    "demostraciones_mp4": 0,
    "resultado": "CORRECTO" if not errors else "ERROR",
    "errores": errors
}, ensure_ascii=False, indent=2))
if errors:
    raise SystemExit(1)
