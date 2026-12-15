#!/usr/bin/env python3
"""Validación estática Hunter System V42.4 / Fase 05 - Misiones Monarca."""
from __future__ import annotations
from pathlib import Path
from replace_catalog_v4120 import current_catalog_ids_are_exact
import re
import json

root = Path(__file__).resolve().parents[1]
src = root / "app/src/main/java/com/huntersystem/app"
assets = root / "app/src/main/assets"
errors: list[str] = []

def check(ok: bool, label: str) -> None:
    if not ok:
        errors.append(label)

m = (src / "MonarchMissionsV42.kt").read_text(encoding="utf-8")
screens = (src / "Screens.kt").read_text(encoding="utf-8")
overlays = (src / "Overlays.kt").read_text(encoding="utf-8")
store = (src / "NativeStore.kt").read_text(encoding="utf-8")
survey = (src / "ProgressSurvey.kt").read_text(encoding="utf-8")
gradle = (root / "app/build.gradle.kts").read_text(encoding="utf-8")
# V43 hereda las verificaciones funcionales de Monarca V42.9.
gradle = gradle.replace('versionName = "43.0-fusion-preview"', 'versionName = "42.9-monarca-fase10"').replace('versionName = "43.11-monarch-equipment-preview"', 'versionName = "42.9-monarca-fase10"')
gradle = re.sub(r'versionName\s*=\s*"43\.12(?:\.\d+)?-monarca-eclipse"', 'versionName = "42.9-monarca-fase10"', gradle)
ci = (root / ".github/workflows/android-apk.yml").read_text(encoding="utf-8")
catalog = json.loads((assets / "catalog.json").read_text(encoding="utf-8"))

check(isinstance(catalog, list) and current_catalog_ids_are_exact([x["id"] for x in catalog]), "Los IDs activos no coinciden con el CSV V41.20")
check(len(list(assets.rglob("*.mp4"))) == 0, "Quedan clips históricos empaquetados")
check(not (assets / "exercise_thumbnails").exists() and
      not (assets / "v39-miniatures").exists(), "Se reintrodujeron miniaturas")

for fun in ("MonarchMissionsScreen", "MonarchMissionContent",
            "MonarchMissionsCalendar", "MonarchMissionsWeek",
            "MonarchMissionsProgress", "MonarchMissionExercise",
            "MonarchMissionCheck", "MonarchMissionsActions"):
    check(f"fun {fun}(" in m, f"Falta función nativa de misiones: {fun}")

check("MonarchMissionsScreen(ui)" in screens, "PlanScreen no abre la nueva vista")
check(bool(re.search(r"MonarchMissionContent\(ui\s*,\s*date(?:\s*,\s*notificationStyle\s*=\s*true)?\)", screens)),
      "El detalle de la misión no comparte el contenido nativo")
check("MonarchMissionsCalendar(ui)" in screens and
      '"mission-calendar"' in overlays, "Calendario no enlazado")
# Month markers consume saved metadata without calling the generation path.
month = m.split("internal fun NativeStore.missionCalendarDays(", 1)[-1].split("private fun missionState", 1)[0]
detail = m.split("internal fun NativeStore.missionForDisplay(", 1)[-1].split("@Composable", 1)[0]
calendar_test = (root / "app/src/test/java/com/huntersystem/app/MissionCalendarNavigationTest.kt").read_text(encoding="utf-8")
check('s.missionCalendarMonth(month)' in m and 'for (day in allDays())' in month and
      'val logs = this.logs' in month and 'logs.optJSONObject(date)' in month and
      re.search(r'\b(?:day|makeDay|mutableDay|log)\s*\(', month) is None and
      's.missionForDisplay(date)' in m and
      'if (date >= today()) return day(date)' in detail and
      'allDays().firstOrNull' in detail and 'logs.optJSONObject(date)' in detail and
      'calendarUsesSavedMissionsAndLogsWithoutGeneratingDates' in calendar_test and
      'historicalDetailsNeverCreateAPreviewOrReplaceSavedData' in calendar_test,
      "La vista debe consultar el plan y los registros reales sin generar fechas del calendario")
check('ProgressSummary(' in m and 'summary.percent?.let' in m,
      "El progreso de misión no procede del resumen de participación")
check('s.toggleMission(date,index)' in m, "Ejercicios no vinculados a registro")
check('s.toggleTask(date,index)' in m, "Tareas no vinculadas a registro")
check('ui.open("session"' in m and 'ui.open("record"' in m,
      "Se han roto sesión guiada o registro")
check('ui.open("exercise"' in m, "Falta acceso a demostración en la ficha")
check('canCustomize=date>=today()&&!s.activeLog(log)' in m,
      "Se debe proteger un día con actividad contra cambios")
check('val readOnly=date!=today()' in m, "Faltan salvaguardas de fechas")
check('date==today()&&!readOnly&&hasWorkout' in m,
      "La sesión guiada no debe iniciarse en descanso, pasada ni cerrada")
# The current profile coordinator stores the day's group on the plan.
# Retain the legacy profile field only as a fallback for existing plans.
check('CategoryMapper.normalize(day.s("progressCategory"))' in m and
      'store.profile?.a("weekFocus")?.optString(weekday(date)' in m and
      'assignedGroup ?: CategoryMapper.normalize(legacyGroup)' in m and
      re.search(r'normalize\(source\?\.s\("progressCategory"\).*?normalize\(log\?\.s\("trainingGroup"\).*?normalize\(legacyFocus\?', month, re.S) is not None and
      'calendarPrioritizesAssignedThenLoggedGroupAndKeepsLegacyWeekFallback' in calendar_test,
      "El grupo debe salir del plan asignado o, para perfiles antiguos, de la semana guardada")
check('MissionHue.upper' in m and 'MissionHue.lower' in m and
      'MissionHue.cardio' in m and 'MissionHue.mobility' in m,
      "No están identificadas todas las categorías")
check('role=Role.Checkbox' in m and 'stateDescription=' in m,
      "Los controles requieren información accesible")
check('ui.open("reminders")' in m and 'ui.open("coach")' in m,
      "Recordatorios y acompañante no están conectados")
daily_survey = 'ui.open("progress-survey",obj("scope" to "daily","date" to date))'
check(daily_survey in m and daily_survey in overlays and
      '"progress-survey"->ProgressSurveyScreen(ui,overlay.data)' in overlays and
      'HButton("FINALIZAR Y GUARDAR"' in survey and
      '"daily" -> store.finishWithSurvey(date.toString(), answer)' in survey and
      'require(canFinish(date))' in store and
      'if(l.b("complete"))return@synchronized false' in store,
      "La misión debe confirmar una sola encuesta y guardar solo si puede finalizar")
check('ui.open("saved", obj("title" to "Sesión y encuesta guardadas"' in survey and
      '"saved"->{Heading(overlay.data.s("title"));HNotice(overlay.data.s("body"));HButton("Continuar"' in overlays,
      "La confirmación de guardado debe permanecer visible")
check('fun log(date:String=today())' in store and
      'fun finish(date:String)' in store and
      'fun toggleTask(date:String,index:Int)' in store,
      "No se pueden alterar los contratos originales del motor")
version_match = re.search(r'versionName\s*=\s*"42\.(\d+)-monarca-fase\d+"', gradle)
check(version_match is not None and int(version_match.group(1)) >= 4,
      "La fase 05 requiere versión 42.4 o posterior")
check("Auditoria Monarca V42 fase 05" in ci,
      "GitHub Actions no ejecuta auditoría 05")

print(json.dumps({
    "fase": "05", "version": "42.4-monarca-fase5",
    "ejercicios": len(catalog), "videos_mp4": 0,
    "resultado": "OK" if not errors else "ERROR", "errores": errors
}, indent=2, ensure_ascii=False))
if errors:
    raise SystemExit(1)
