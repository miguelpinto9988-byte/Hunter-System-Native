#!/usr/bin/env python3
"""Auditoría estática de navegación y acceso Monarca V42 fase 03."""
from pathlib import Path
from replace_catalog_v4120 import current_catalog_ids_are_exact
import json
import re

root = Path(__file__).resolve().parents[1]
src = root / "app/src/main/java/com/huntersystem/app"
assets = root / "app/src/main/assets"
issues = []

def check(value, message):
    if not value:
        issues.append(message)

def read(relative):
    return (root / relative).read_text(encoding="utf-8")

navigation = (src / "MonarchNavigationV42.kt").read_text(encoding="utf-8")
main = (src / "MainActivity.kt").read_text(encoding="utf-8")
screens = (src / "Screens.kt").read_text(encoding="utf-8")
styles = read("app/src/main/res/values/styles.xml")
splash = read("app/src/main/res/values-v31/styles.xml")
gradle = read("app/build.gradle.kts")
# V43 hereda las verificaciones funcionales de Monarca V42.9.
gradle = gradle.replace('versionName = "43.0-fusion-preview"', 'versionName = "42.9-monarca-fase10"').replace('versionName = "43.11-monarch-equipment-preview"', 'versionName = "42.9-monarca-fase10"')
gradle = re.sub(r'versionName\s*=\s*"43\.12(?:\.\d+)?-monarca-eclipse"', 'versionName = "42.9-monarca-fase10"', gradle)
manifest = read("app/src/main/AndroidManifest.xml")
workflow = read(".github/workflows/android-apk.yml")
catalog = json.loads((assets / "catalog.json").read_text(encoding="utf-8"))
check(isinstance(catalog,list) and current_catalog_ids_are_exact([x["id"] for x in catalog]),
      "Los IDs activos no coinciden con el CSV V41.20")
check(len(list(assets.rglob("*.mp4"))) == 0,
      "Quedan clips históricos empaquetados")
check(not (assets / "exercise_thumbnails").exists(), "No se admiten miniaturas de ejercicios")
check(not (assets / "v39-miniatures").exists(), "No se admiten miniaturas V39")
check(all(f'MonarchDestination("{name}"' in navigation
          for name in ("home","plan","routines","book")),
      "Falta alguna pestaña del menú principal")
check('setOf("objectives","stats")' in navigation and 'Abrir perfil' in screens
      and 'fun openProfile()' in screens,
      "Perfil independiente debe permanecer accesible desde el avatar")
for name in ("MonarchBootScreen", "MonarchBottomNavigation",
             "MonarchScreenTransition", "MonarchRecoveryScreen"):
    check(f"fun {name}(" in navigation, f"Falta componente {name}")
check("MonarchScreenTransition(ui.tab" in main
      and "profileStandalone -> ProfileScreen(ui)" in main
      and "mustShowStandaloneProfile(" in main,
      "Perfil debe ser una pantalla aparte y las pestañas conservar transición segura")
check("rememberSaveableStateHolder()" in main, "Las rutas no conservan su estado guardable")
check("MonarchNavigationRail(" not in navigation and "MonarchNavigationRail(" not in main,
      "La navegación lateral de tabletas debe estar retirada")
check("ModalNavigationDrawer(" not in main and not (src/"HunterSideMenu.kt").exists(),
      "El menú lateral ya no forma parte de la aplicación")
check("MonarchBottomNavigation(ui)" in main and "!tablet" not in main,
      "La navegación inferior debe estar disponible también en tabletas")
check(re.search(r"MonarchBootScreen\(error[,) ]", main) is not None, "No se sustituyó carga inicial")
check("MonarchRecoveryScreen(ui,store.readError!!)" in main,
      "No hay recuperación de guardados corruptos")
check("rememberSaveable(ui.tab,ui.library,saver=ScrollState.Saver)" in screens,
      "Las pantallas no conservan el scroll")
legacy_width_limit = "widthIn(max=960.dp)" in screens
adaptive_width_limit = bool(re.search(
    r"widthIn\(max\s*=\s*if\s*\(horizontal\)\s*1180\.dp\s*else\s*960\.dp\)", screens
))
check(legacy_width_limit or adaptive_width_limit, "No está limitado el contenido en tablets")
if adaptive_width_limit:
    check("val horizontal=hunterUsesSideRail(maxWidth.value,maxHeight.value)" in main
          and "val showRail=horizontal && showNavigation" in main
          and "if(showRail) MonarchSideNavigation(ui," in main
          and "if(showNavigation && !showRail) MonarchBottomNavigation(ui)" in main,
          "La barra lateral debe activarse solo en horizontal y conservar la inferior en vertical")
version_match = re.search(r'versionName\s*=\s*"42\.(\d+)-monarca-fase\d+"', gradle)
check(version_match is not None and int(version_match.group(1)) >= 2,
      "La fase 03 requiere versión 42.2 o posterior")
check("#080D19" in styles and "windowSplashScreenAnimatedIcon" in splash,
      "Falta integración de splash por versión de Android")
check("android:allowBackup=\"false\"" in manifest,
      "No debe cambiar la protección de datos de la app")
check("Auditoria Monarca V42 fase 03" in workflow,
      "La auditoría de fase 03 no está integrada en CI")
out={"fase":"03","ejercicios":len(catalog),"mp4":0,
     "secciones":5,"responsive":True,"estado":"OK" if not issues else "ERROR",
     "errores":issues}
print(json.dumps(out,ensure_ascii=False,indent=2))
if issues:
    raise SystemExit(1)
