#!/usr/bin/env python3
"""Protege el flujo de perfil independiente tras splash y al guardar."""
import re
from pathlib import Path

root=Path(__file__).resolve().parents[1]
src=root/"app/src/main/java/com/huntersystem/app"
main=(src/"MainActivity.kt").read_text(encoding="utf-8")
screens=(src/"Screens.kt").read_text(encoding="utf-8")
profile=(src/"Profile.kt").read_text(encoding="utf-8")
prototype=(src/"ComposeProfile.kt").read_text(encoding="utf-8")
nav=(src/"MonarchNavigationV42.kt").read_text(encoding="utf-8")
store=(src/"NativeStore.kt").read_text(encoding="utf-8")
checks={
 "onboarding tras carga":re.search(r"MonarchBootScreen\(error[,) ]", main) is not None and
     'profileStandalone -> ProfileScreen(ui)' in main and
     'profileEditorOpen by mutableStateOf(store.profile==null)' in screens,
 "edicion desde avatar":'ui.go("profile")' in screens and
     'fun openProfile()' in screens and 'if(t=="profile" || store.profile==null)' in screens,
 "sin barra inferior en perfil":('val showNavigation=hasProfile && !profileStandalone && store.readError==null' in main
      and 'if(showNavigation && !showRail) MonarchBottomNavigation(ui)' in main
      and 'val showRail=horizontal && showNavigation' in main
      and 'if(showRail) MonarchSideNavigation(ui,' in main) and
     'ComposeHunterProfile(ui,session,' in profile,
 "el perfil no es una pestaña":'setOf("objectives","stats","profile")' not in nav and
     'MonarchScreenTransition(ui.tab' in main,
 "guardar vuelve al Panel":'ui.profileSaved()' in prototype and 'ENTRAR AL SISTEMA' in prototype and
     'tab="home"' in screens and 'fun profileSaved()' in screens,
 "persistencia y plan sin bloquear la interfaz":
     'registration.submitWithoutBlocking(' in prototype and
     'store.saveProfileWithoutBlocking(checkNotNull(update))' in profile and
     'target.saveProfile(p,appearance,avatar)' in profile and
     'save();refreshWeek(replanToday)' in store and 'saveProfile(p:JSONObject' in store and
     'withContext(kotlinx.coroutines.Dispatchers.Default)' in store and
     'update(sandbox)' in store and
     'baselineRevision==revision.intValue&&baseline==state.toString()&&date==today()' in store and
     'try { save() } catch(e:Exception) { state=previous; throw e }' in store,
 "recuperacion mantiene prioridad":'store.readError!=null -> MonarchRecoveryScreen(ui,store.readError!!)' in main,
 "orientacion conserva editor":'NativeNavigationSnapshot::capture' in main and
     'NativeNavigationSnapshot.restore(controller,snapshot,restoreSavedRoute=!openPanelOnLauncher)' in main and
     'putBoolean("profileOpen", ui.profileEditorOpen)' in (src/"NativeNavigationSnapshot.kt").read_text(encoding="utf-8") and
     'ui.profileEditorOpen = stored.getBoolean("profileOpen")' in (src/"NativeNavigationSnapshot.kt").read_text(encoding="utf-8"),
}
failures=[name for name,ok in checks.items() if not ok]
for name,ok in checks.items():
 print(("OK" if ok else "ERROR")+": "+name)
if failures:
 raise SystemExit(1)
