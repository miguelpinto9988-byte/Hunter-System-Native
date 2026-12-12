#!/usr/bin/env python3
import json
import re
from check_hunter_card_art import hunter_card_uses_profile
from pathlib import Path
from replace_catalog_v4120 import current_catalog_ids_are_exact
R=Path(__file__).resolve().parents[1]
def read(path):return (R/path).read_text(encoding="utf8")
prototype=read("app/src/main/assets/profile-monarca/profile.js")
src="app/src/main/java/com/huntersystem/app/"
gradle=read("app/build.gradle.kts")
version_code=re.search(r'\bversionCode\s*=\s*(\d+)\b', gradle)
checks={
 "version V43.12":bool(re.search(r'versionName\s*=\s*"43\.12(?:\.\d+)?-monarca-eclipse"', gradle)) and (version_code is not None and int(version_code.group(1)) >= 130),
 "Kotlin y Compose":'id("org.jetbrains.kotlin.plugin.compose")' in gradle,
 "identidad Eclipse":(R/(src+"EclipseVisuals.kt")).is_file(),
 "componentes Eclipse":(R/(src+"EclipseComponents.kt")).is_file(),
 "composición Monarca":(R/(src+"MonarchDashboardV42.kt")).is_file(),
 "cazador sin circulos en tarjeta de evolucion":hunter_card_uses_profile(R)
    and 'drawCircle(' not in read(src+"MonarchDashboardV42.kt").split("fun MonarchDashboardHero(",1)[1].split("fun MonarchDashboardWelcome(",1)[0]
    and 'ui33/companion-$companion.webp' not in read(src+"MonarchDashboardV42.kt").split("fun MonarchDashboardHero(",1)[1].split("fun MonarchDashboardWelcome(",1)[0],
 "portal Eclipse retirado":'FusionEclipsePortal()' not in read(src+"Screens.kt") and not (R/"app/src/main/assets/eclipse/portal.webp").exists(),
 "fondos planos sin imagenes de sombras":(R/(src+"HunterFlatBackground.kt")).is_file()
    and not (R/(src+"HunterRealmWallpaper.kt")).exists()
    and not (R/"app/src/main/assets/hunter-png/wallpapers").exists()
    and "HunterFlatBackground(Modifier.matchParentSize())" in read(src+"MainActivity.kt")
    and "HunterFlatBackground(Modifier.matchParentSize())" in read(src+"Overlays.kt")
    and "LocalHunter.current.bg" in read(src+"HunterFlatBackground.kt")
    and "AssetImage(" not in read(src+"HunterFlatBackground.kt"),
 "iconos existentes sin iconografía pixelada en rutinas":(R/(src+"HunterPngLibrary.kt")).is_file()
    and len(list((R/"app/src/main/res/drawable-nodpi").glob("hunter_pixel_*.png")))==49
    and 'ImageBitmap.imageResource(id = drawableId)' in read(src+"HunterPngLibrary.kt")
    and 'filterQuality = FilterQuality.None' in read(src+"HunterPngLibrary.kt")
    and 'AndroidView(' not in read(src+"HunterPngLibrary.kt")
    and 'hunterPixelPngResources' in read(src+"HunterPngLibrary.kt")
    and 'HunterPngIcon(' not in read(src+"MonarchRoutinesV42.kt")
    and 'FitnessIcon("progress"' in read(src+"MonarchProgressV42.kt")
    and 'HunterPngIcon(' in read(src+"Screens.kt"),
 "navegacion inferior unica":not (R/(src+"HunterSideMenu.kt")).exists()
    and "ModalNavigationDrawer(" not in read(src+"MainActivity.kt")
    and "MonarchNavigationRail(" not in read(src+"MainActivity.kt")
    and "MonarchNavigationRail(" not in read(src+"MonarchNavigationV42.kt")
    and "openMenu" not in read(src+"Screens.kt")
    and "MonarchBottomNavigation(ui)" in read(src+"MainActivity.kt"),
 "perfil inicial independiente":'profileStandalone -> ProfileScreen(ui)' in read(src+"MainActivity.kt")
    and ('val showNavigation=hasProfile && !profileStandalone && store.readError==null' in read(src+"MainActivity.kt")
      and 'if(showNavigation && !showRail) MonarchBottomNavigation(ui)' in read(src+"MainActivity.kt")
      and 'val showRail=horizontal && showNavigation' in read(src+"MainActivity.kt")
      and 'if(showRail) MonarchSideNavigation(ui,' in read(src+"MainActivity.kt"))
    and 'fun openProfile()' in read(src+"Screens.kt")
    and 'fun profileSaved()' in read(src+"Screens.kt")
    and 'ComposeHunterProfile(ui,session,' in read(src+"Profile.kt")
    and 'ui.profileSaved()' in read(src+"ComposeProfile.kt")
    and 'setOf("objectives","stats","profile")' not in read(src+"MonarchNavigationV42.kt"),
 "recompensa real":'if(!log.b("complete")) return' in read(src+"HunterMissionCompletedCard.kt")
    and 'HunterMissionCompletedCard(ui,selected)' in read(src+"MonarchMissionsV42.kt"),
 "jefes y demostraciones sin conexión":all(
    (R/"app/src/main/assets"/asset).is_file()
    for asset in ("monarch-boss/igris.webp","monarch-boss/baruka.webp","monarch-boss/kargalgan.webp",
                  "monarch-boss/baran.webp","monarch-boss/beru.webp"))
    and bool(re.search(r"\bMonarchExerciseStage\(\s*exercise\s*,\s*store\.catalog\s*,\s*mirror\b",
                       read(src+"MonarchBossScreen.kt"))),
 "reubicación Monarca":read(src+"Screens.kt").index("MonarchSpecialMissionsPanel(ui)") < read(src+"Screens.kt").index("MonarchHero(ui,stats)") and read(src+"Screens.kt").count("MonarchSpecialMissionsPanel(ui)")==1,
 "Monarca voluntario, acumulativo y separado del calendario":
    'Aceptar desafío' in read(src+"MonarchBossScreen.kt")
    and 'Duration.ofDays(5)' in read(src+"MonarchBossChallenge.kt")
    and 'EligibilityPolicy.compatible(it,profile)' in read(src+"MonarchBossChallenge.kt")
    and 'profile.weekly' not in read(src+"MonarchBossChallenge.kt"),
 "resultados heredados consultables":
    'LegacyMonarchMissionPanel(ui)' in read(src+"MonarchBossScreen.kt")
    and 'monarchCompletion' in read(src+"MonarchSpecialMissionUI.kt")
    and 'run.o("counts")' in read(src+"MonarchSpecialMissionUI.kt"),
 "temas conjuntos":'"constellation"' in read(src+"HunterDesignSystem.kt") and '"ice"' in read(src+"HunterDesignSystem.kt"),
 "splash animado":(R/"app/src/main/java/com/huntersystem/app/HunterAnimatedBootArtwork.kt").is_file() and (R/"app/src/main/assets/monarch_splash_background.webp").is_file() and "HunterAnimatedBootArtwork(" in read(src+"MonarchNavigationV42.kt"),
 "catálogo único e historial independiente":
    current_catalog_ids_are_exact([row["id"] for row in json.loads(read("app/src/main/assets/catalog.json"))])
    and "legacy-history-index.json" in read(src+"Catalog.kt")
    and 'blockedNewSelection' in read(src+"Catalog.kt")
    and not any((R/"app/src/main/assets"/old).exists() for old in (
        "catalog-hunter2000-extra.json", "catalog-sports.json", "performance-exercises.json",
        "catalog-update-v41-20.json")) ,
 "filtro de catálogo":'validationBlocked' in read(src+"Rules.kt"),
 "artefacto V43":'Hunter-System-V43-12-Monarca-Eclipse-APK' in read(".github/workflows/android-apk.yml"),
 "sin ventana Evolucionar Monarca":all(
     'EVOLUCIONAR' not in read(src+name)
     for name in ("MonarchDashboardV42.kt","Profile.kt"))
     and '"evolution"->' not in read(src+"Overlays.kt")
     and 'fun MonarchEvolutionScreen(' not in read(src+"MonarchProgressV42.kt")
     and 'fun Evolution(ui:NativeUi)' not in read(src+"Supplement.kt")
     and all('ui.open("evolution")' not in f.read_text(encoding="utf8")
             for f in (R/src).glob("*.kt"))
     and 'if(type=="evolution")return' in read(src+"Screens.kt")
     and 'RankXp.currentThreshold(xp)' in read(src+"MonarchDashboardV42.kt")
     and 'RankXp.nextThreshold(xp)' in read(src+"MonarchDashboardV42.kt")
     and 'HProgress(if(next==0)1f else (xp-current).toFloat()/(next-current))' in read(src+"MonarchDashboardV42.kt")
     and hunter_card_uses_profile(R),
 "contornos suaves V43.12":(R/"tools/check_monarch_outlines_v43.py").is_file()
    and 'fun Modifier.monarchOutline(' in read(src+"MonarchOutlineV43.kt")
    and 'fun Modifier.monarchPressable(' in read(src+"MonarchOutlineV43.kt")
    and 'if(emphasis)1.4.dp else .8.dp' in read(src+"MonarchOutlineV43.kt")
    and '.monarchOutline(shape,pressed=pressed)' in read(src+"Design.kt")
    and '.monarchOutline(shape,focused=focused)' in read(src+"Design.kt")
    and '.monarchOutline(shape,active=selected,pressed=pressed)' in read(src+"Design.kt")
    and '.monarchPressable(' in read(src+"EclipseComponents.kt")
    and '.hunterSystemWindowFrame()' in read(src+"Overlays.kt")
    and 'hunterMissionNotificationRim(accent, light)' in read(src+"HunterMissionWindow.kt")
    and 'hunterWindowComets(HunterMissionWindowShape, accent, light)' in read(src+"HunterMissionWindow.kt")
    and '.monarchPressable(' in read(src+"MonarchMissionsV42.kt"),
 "selector dual y compatibilidad con colores históricos":all(
     fragment in read(src+"HunterAppearanceV43.kt")
     for fragment in ('fun mode(', 'fun outline(', 'fun tokens(', 'val profileOutlines=listOf('))
    and all(hexcode in read(src+"HunterAppearanceV43.kt")
        for hexcode in ("#258FE6","#9A68F2","#ED72B8","#34BC91","#E65260","#F2F5FF"))
    and """theme:['theme',['light','dark']]""" in prototype
    and """edge:['outlineColor',['ocean','purple','pink','green','red','white']]""" in prototype
    and '.put("outlineColor",HunterAppearanceV43.outline(outlineColor))' in read(src+"NativeStore.kt")
    and 'HunterAppearanceV43.tokens(mode,border,p?.s("lightAccent"))' in read(src+"Design.kt")
    and 'ProfilePicker("Color del borde"' not in read(src+"ComposeProfile.kt")
    and 'emphasis->c.outlineAccent.copy' in read(src+"MonarchOutlineV43.kt"),
 "contorno elegido y acento legible":'val selectedAccent=readableAccent(rawAccent,bright)' in read(src+"HunterAppearanceV43.kt")
    and '"--accent" to selectedAccent' in read(src+"HunterAppearanceV43.kt")
    and '"--outlineAccent" to outlineAccent' in read(src+"HunterAppearanceV43.kt")
    and 'color=LocalHunter.current.accent' in read(src+"Design.kt")
    and 'emphasis->c.outlineAccent.copy' in read(src+"MonarchOutlineV43.kt"),
 "pruebas de catálogo":(R/"app/src/test/java/com/huntersystem/app/Hunter2000CatalogTest.kt").is_file(),
}
errors=[name for name,ok in checks.items() if not ok]
print(json.dumps({"version":"43.12-monarca-eclipse-pixel-png","checks":checks,"status":"ERROR" if errors else "OK","errors":errors},ensure_ascii=False,indent=2))
if errors:raise SystemExit(1)
