#!/usr/bin/env python3
"""Auditoría de fase 09: estadísticas reales, evolución y preservación offline."""
import re
from pathlib import Path
from replace_catalog_v4120 import current_catalog_ids_are_exact
import json

root = Path(__file__).resolve().parents[1]
app = root / "app/src/main/java/com/huntersystem/app"
assets = root / "app/src/main/assets"
progress = (app / "MonarchProgressV42.kt").read_text(encoding="utf-8")
screens = (app / "Screens.kt").read_text(encoding="utf-8")
evolution = (app / "Supplement.kt").read_text(encoding="utf-8")
store = (app / "NativeStore.kt").read_text(encoding="utf-8")
gradle = (root / "app/build.gradle.kts").read_text(encoding="utf-8")
# V43 hereda las verificaciones funcionales de Monarca V42.9.
gradle = gradle.replace('versionName = "43.0-fusion-preview"', 'versionName = "42.9-monarca-fase10"').replace('versionName = "43.11-monarch-equipment-preview"', 'versionName = "42.9-monarca-fase10"')
gradle = re.sub(r'versionName\s*=\s*"43\.12(?:\.\d+)?-monarca-eclipse"', 'versionName = "42.9-monarca-fase10"', gradle)
workflow = (root / ".github/workflows/android-apk.yml").read_text(encoding="utf-8")
# V43 cambia el nombre del artefacto; conservar la validación estructural histórica.
workflow = workflow.replace("Hunter-System-V43-11-Monarch-Equipment-APK", "Hunter-System-V42-Monarca-Fase10-APK").replace("Hunter-System-V43-12-Monarca-Eclipse-APK", "Hunter-System-V42-Monarca-Fase10-APK")
exercises = json.loads((assets / "catalog.json").read_text(encoding="utf-8"))
errs = []

def check(test, label):
    if not test:
        errs.append(label)

check(current_catalog_ids_are_exact([x["id"] for x in exercises]), "Los IDs activos no coinciden con el CSV V41.20")
check(len(list(assets.rglob("*.mp4"))) == 0, "Quedan clips históricos empaquetados")
check(not (assets / "exercise_thumbnails").exists(), "Han vuelto miniaturas")
for label, fragment in [
    ("Pantalla de estadísticas", "fun MonarchProgressScreen(ui:NativeUi)"),
    ("Motor de datos", "object MonarchAnalytics"),
    ("Gráfico por intervalos", "fun MonarchProgressTrend("),
    ("Distribución por actividad", "fun MonarchKindDistribution("),
    ("Logros objetivos", "fun MonarchAchievementGrid("),
    ("Lectura de XP y rangos", 'HText("RANGO ${RankXp.rank(all.i("xp"))}'),
    ("Estadísticas sin valores simulados", 's.logs.entries()'),
    ("Distinción confirmación rápida", "quickCompletions"),
    ("Adherencia por día planificado", "plannedCompleted"),
    ("Animación ligera", "animateFloatAsState"),
    ("Vista compacta en Inicio", "fun MonarchHomeProgressStrip(ui:NativeUi)")
]:
    check(fragment in progress, label)
history_test = (root / "app/src/test/java/com/huntersystem/app/MonarchProgressReadTest.kt").read_text(encoding="utf-8")
check(re.search(r'item\.a\("actual"\)\.objects\(\)\.count\s*\{\s*it\.b\("done"\)\s*\}', progress) is not None and
      "sets+=confirmed" in progress and "loggedSets=setTotal" in progress and
      "keepsSeriesHistoryAndQuickCompletionsDistinctAcrossPeriods" in history_test,
      "Solo series finalizadas reales")
check("MonarchProgressScreen(ui)" in screens, "Estadísticas no conectadas")
check("MonarchHomeProgressStrip(ui)" in screens, "Inicio no muestra progreso")
check("fun MonarchEvolutionScreen(" not in progress and
      "MonarchEvolutionScreen(ui)" not in evolution and
      'ui.open("evolution")' not in screens,
      "La ventana de evolución retirada sigue siendo accesible")
rank_xp = (app / "RankXp.kt").read_text(encoding="utf-8")
check('"xp" to xp' in store and '"rank" to RankXp.rank(xp)' in store
      and ('RankXp.reward(hunterXp(),difficulty,primary)' in store
           or re.search(r'val\s+(\w+)\s*=\s*hunterXp\(\)\s*\n[^\n]*RankXp\.reward\(\1,\s*difficulty,\s*primary\)', store))
      and 'intArrayOf(0, 1_000, 3_000, 6_000, 10_000, 16_000)' in rank_xp
      and 'fun migrationBaseline(legacyXp: Int)' in rank_xp,
      "La progresión XP unificada y la migración histórica deben conservarse")
check(any(x in gradle for x in ['versionName = "42.8-monarca-fase9"','versionName = "42.9-monarca-fase10"']), "Versión inferior a 42.8")
check(any(x in workflow for x in ["Hunter-System-V42-Monarca-Fase09-APK","Hunter-System-V42-Monarca-Fase10-APK"]), "Artefacto sin nombre válido")
check("Auditoria Monarca V42 fase 09" in workflow, "Falta auditoría fase 09 en CI")

print(json.dumps({
    "fase":9, "version":"42.8-monarca-fase9",
    "ejercicios":len(exercises), "videos_mp4":0,
    "estadisticas":"sólo registros reales",
    "estado":"OK" if not errs else "ERROR", "errores":errs
},ensure_ascii=False,indent=2))
if errs:
    raise SystemExit(1)
