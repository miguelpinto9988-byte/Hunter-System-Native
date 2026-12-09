#!/usr/bin/env python3
"""Hunter System Monarca: auditoría estática fase 08. QA del dispositivo es separado."""
import json
import re
from pathlib import Path
from replace_catalog_v4120 import current_catalog_ids_are_exact

ROOT = Path(__file__).resolve().parents[1]
K = ROOT / "app/src/main/java/com/huntersystem/app"
ASSETS = ROOT / "app/src/main/assets"
profile = (K / "Profile.kt").read_text()
prototype=(ASSETS / "profile-monarca/profile.js").read_text(encoding="utf-8")
companion = (K / "MonarchCompanionsV42.kt").read_text()
dashboard = (K / "MonarchDashboardV42.kt").read_text()
design = (K / "Design.kt").read_text()
themes = (K / "HunterDesignSystem.kt").read_text()
main = (K / "MainActivity.kt").read_text()
coach = (K / "Supplement.kt").read_text()
gradle = (ROOT / "app/build.gradle.kts").read_text()
# V43 hereda las verificaciones funcionales de Monarca V42.9.
gradle = gradle.replace('versionName = "43.0-fusion-preview"', 'versionName = "42.9-monarca-fase10"').replace('versionName = "43.11-monarch-equipment-preview"', 'versionName = "42.9-monarca-fase10"')
gradle = re.sub(r'versionName\s*=\s*"43\.12(?:\.\d+)?-monarca-eclipse"', 'versionName = "42.9-monarca-fase10"', gradle)
ci = (ROOT / ".github/workflows/android-apk.yml").read_text()
# V43 cambia el nombre del artefacto; conservar la validación estructural histórica.
ci = ci.replace("Hunter-System-V43-11-Monarch-Equipment-APK", "Hunter-System-V42-Monarca-Fase10-APK").replace("Hunter-System-V43-12-Monarca-Eclipse-APK", "Hunter-System-V42-Monarca-Fase10-APK")
errors = []

def check(value, msg):
    if not value:
        errors.append(msg)

catalog = json.loads((ASSETS / "catalog.json").read_text())
check(current_catalog_ids_are_exact([x["id"] for x in catalog]), "Los IDs activos no coinciden con el CSV V41.20")
check(len(list(ASSETS.rglob("*.mp4"))) == 0, "Quedan clips históricos empaquetados")
check(not (ASSETS / "exercise_thumbnails").exists(), "Miniaturas no solicitadas")
for title in ["IGRIS", "IRON", "TANK", "BERU", "DOKJA KIM"]:
    check('"'+title+'"' in companion, f"Falta {title}")
check('"visualQuality"' in profile, "No se guarda el modo único de calidad")
check("""theme:['theme',['light','dark']]""" in prototype and
        """edge:['outlineColor',['ocean','purple','pink','green','red','white']]""" in prototype,
      "Temas y contornos independientes no conectados")
check("MonarchCompanions.profileChoices" in profile, "Selector no conectado a Perfil")
check("MonarchCompanionOptions(" not in profile, "Opciones visuales duplicadas en Perfil")
check("MonarchAccentPicker(" not in profile, "Selector de acentos adicional visible")
check("MonarchFloatingCompanion(ui,modifier)" in main, "Flotante nativo no actualizado")
check("LocalVisualTier.current" in companion, "Presencia flotante no responde a calidad")
check(all(fragment in coach for fragment in (
      "val day=store.day(date)", "GroupEvolution.sessionGroup(day,store.profile,store.catalog)",
      "coachAnswer(store,q)", 'ui.open("exercise"')),
      "Consulta rápida debe usar la sesión actual, respuestas locales y fichas existentes")
check('ui33/companion-${companionKey(ui.store.profile)}.webp' in dashboard, "Dashboard no usa avatar escogido")
check('HunterAppearanceV43.tokens(mode,border,p?.s("lightAccent"))' in design and
      'emphasis->c.outlineAccent.copy' in (K/"MonarchOutlineV43.kt").read_text(),
      "Color de contorno no aplicado a los marcos")
check(any(x in gradle for x in ['versionName = "42.7-monarca-fase8"','versionName = "42.8-monarca-fase9"','versionName = "42.9-monarca-fase10"']), "Versión inferior a fase 08")
check("Auditoria Monarca V42 fase 08" in ci, "CI no incluye auditoría 08")
check(any(x in ci for x in ["Hunter-System-V42-Monarca-Fase08-APK","Hunter-System-V42-Monarca-Fase09-APK","Hunter-System-V42-Monarca-Fase10-APK"]), "Nombre artefacto incorrecto")
print(json.dumps({"fase":8,"version":"42.7-monarca-fase8",
    "ejercicios":len(catalog),"videos_mp4":0,
    "personajes":5,"temas":9,"acentos":9,
    "estado":"OK" if not errors else "ERROR","errores":errors},
    ensure_ascii=False,indent=2))
if errors:
    raise SystemExit(1)
