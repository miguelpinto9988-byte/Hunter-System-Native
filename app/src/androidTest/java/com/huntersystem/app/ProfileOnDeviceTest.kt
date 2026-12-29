package com.huntersystem.app

import android.graphics.Color
import android.graphics.Rect
import android.os.SystemClock
import android.view.KeyEvent
import android.view.View
import android.view.WindowManager
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import org.junit.Assert.assertEquals
import androidx.test.core.app.ActivityScenario
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import androidx.test.uiautomator.By
import androidx.test.uiautomator.UiDevice
import androidx.test.uiautomator.Until
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class ProfileOnDeviceTest {
    @Test
    fun freshInstallActivatesNativeProfileAndPersistsAfterRecreation() {
        val instrumentation = InstrumentationRegistry.getInstrumentation()
        val device = UiDevice.getInstance(instrumentation)
        val targetPackage = instrumentation.targetContext.packageName
        ActivityScenario.launch(MainActivity::class.java).use { scenario ->
            scenario.onActivity { it.window.addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON) }
            fun awaitText(label: String) = checkNotNull(device.wait(Until.findObject(By.pkg(targetPackage).text(label)), 25_000)) {
                "Missing Compose control: $label"
            }
            fun capture(name: String) {
                // Accessibility changes can precede the compositor frame after a theme or step change.
                device.waitForIdle()
                SystemClock.sleep(550)
                device.waitForIdle()
                val image = checkNotNull(instrumentation.uiAutomation.takeScreenshot())
                try {
                    var bright = 0
                    for (y in image.height / 6 until image.height * 5 / 6 step 5) {
                        for (x in image.width / 10 until image.width * 9 / 10 step 5) {
                            val color = image.getPixel(x, y)
                            if (maxOf(Color.red(color), Color.green(color), Color.blue(color)) > 125) bright++
                        }
                    }
                    assertTrue("Application area appears blank", bright > 120)
                    instrumentation.targetContext.openFileOutput("profile-$name.png", 0).use {
                        image.compress(android.graphics.Bitmap.CompressFormat.PNG, 100, it)
                    }
                } finally {
                    image.recycle()
                }
            }
            awaitText("PASO 1 DE 4")
            capture("1-claro")
            val fields = device.findObjects(By.clazz("android.widget.EditText"))
            assertTrue("Missing identity fields", fields.size >= 2)
            fun contentSize(): Pair<Int, Int> {
                var size = 0 to 0
                scenario.onActivity { activity ->
                    val content = activity.findViewById<View>(android.R.id.content)
                    size = content.width to content.height
                    assertEquals("The activity must not request resize",
                        WindowManager.LayoutParams.SOFT_INPUT_ADJUST_PAN,
                        activity.window.attributes.softInputMode and WindowManager.LayoutParams.SOFT_INPUT_MASK_ADJUST)
                }
                return size
            }
            fun visibleFrame(): Rect {
                val frame = Rect()
                scenario.onActivity { activity ->
                    activity.window.decorView.getWindowVisibleDisplayFrame(frame)
                }
                return frame
            }
            val edits = By.clazz("android.widget.EditText")
            fun editableFields() = device.findObjects(edits).sortedBy { it.visibleBounds.top }
            // Compose exposes labels and editable accessibility nodes separately.
            fun inputBelow(label: String): androidx.test.uiautomator.UiObject2? {
                val labelNode = device.findObject(By.text(label)) ?: return null
                val bounds = labelNode.visibleBounds
                return editableFields().firstOrNull {
                    val edit = it.visibleBounds
                    edit.top >= bounds.bottom - 2 && edit.left <= bounds.centerX() && edit.right >= bounds.centerX() &&
                        edit.width() > 40 && edit.height() > 26
                }
            }
            fun checkKeyboard(fieldLabel: String, captureName: String, verifyEntry: Boolean = false,
                locate: () -> androidx.test.uiautomator.UiObject2?) {
                val beforeKeyboard = contentSize()
                val fullVisibleHeight = visibleFrame().height()
                assertTrue("Profile must be laid out before focusing", beforeKeyboard.second > 0)
                val input = checkNotNull(locate()) {
                    "Missing field $fieldLabel; edit rectangles: ${editableFields().map { it.visibleBounds }}"
                }
                input.click()
                val startWait = SystemClock.elapsedRealtime()
                var sawKeyboard = false
                while (!sawKeyboard && SystemClock.elapsedRealtime() - startWait < 10_000) {
                    scenario.onActivity { activity ->
                        sawKeyboard = ViewCompat.getRootWindowInsets(activity.window.decorView)
                            ?.isVisible(WindowInsetsCompat.Type.ime()) == true
                    }
                    sawKeyboard = sawKeyboard || fullVisibleHeight - visibleFrame().height() > beforeKeyboard.second / 5
                    if (!sawKeyboard) SystemClock.sleep(125)
                }
                assertTrue("Keyboard did not open for $fieldLabel", sawKeyboard)
                SystemClock.sleep(350)
                assertEquals("A real keyboard must not shrink the app: $fieldLabel", beforeKeyboard, contentSize())
                capture(captureName)
                if (verifyEntry) {
                    val focusedEdit = By.pkg(targetPackage).clazz("android.widget.EditText").focused(true)
                    val focused = checkNotNull(device.wait(Until.findObject(focusedEdit), 4_000))
                    val shown = focused.visibleBounds
                    val available = visibleFrame()
                    android.util.Log.i("HunterProfile", "Lower input: rect=$shown, visible window=$available")
                    assertTrue("The lower input must stay visible above the keyboard: $shown; available: $available",
                        shown.height() > 26 && shown.bottom <= available.bottom + 3)
                    val typedDigit = By.pkg(targetPackage).clazz("android.widget.EditText").focused(true).textContains("7")
                    // On a physical phone an IME may briefly steal input focus. Retry only
                    // while the intended app field is focused; do not write into another app.
                    repeat(2) {
                        if (!device.hasObject(typedDigit)) {
                            checkNotNull(device.wait(Until.findObject(focusedEdit), 4_000)) {
                                "Focused decimal field no longer belongs to the QA application"
                            }
                            assertTrue("Failed to type a digit in the lower field", device.pressKeyCode(KeyEvent.KEYCODE_7))
                            device.wait(Until.findObject(typedDigit), 4_000)
                        }
                    }
                    assertTrue("Typed digit did not reach the focused decimal field", device.hasObject(typedDigit))
                }
                android.util.Log.i("HunterProfile", "Keyboard verified: $fieldLabel; size=$beforeKeyboard")
                device.pressBack()
                val closeWait = SystemClock.elapsedRealtime()
                while (fullVisibleHeight - visibleFrame().height() > beforeKeyboard.second / 5 &&
                    SystemClock.elapsedRealtime() - closeWait < 4_000) SystemClock.sleep(125)
                device.waitForIdle()
                assertEquals("Closing the keyboard must preserve the viewport", beforeKeyboard, contentSize())
            }
            checkKeyboard("Nombre del cazador", "1-teclado-letras") { editableFields().getOrNull(0) }
            checkKeyboard("Edad en años", "1-teclado") { editableFields().getOrNull(1) }
            val weightLabel = "Peso (kg) · Opcional"
            fun scrollForm(forward: Boolean) {
                check(device.currentPackageName == targetPackage) { "Profile test left the target application" }
                val low = device.displayHeight * 3 / 5
                val high = device.displayHeight * 2 / 5
                device.swipe(device.displayWidth * 3 / 4, if (forward) low else high,
                    device.displayWidth * 3 / 4, if (forward) high else low, 30)
                device.waitForIdle()
            }
            repeat(6) { if (inputBelow(weightLabel) == null) scrollForm(true) }
            checkKeyboard(weightLabel, "1-teclado-decimal", verifyEntry = true) { inputBelow(weightLabel) }
            repeat(6) { if (!device.hasObject(By.text("Nombre del cazador"))) scrollForm(false) }
            val requiredInputs = editableFields()
            assertTrue("The two required inputs are not visible again", requiredInputs.size >= 2)
            requiredInputs[0].text = "Auditoría Android"
            requiredInputs[1].text = "14"
            awaitText("SIGUIENTE").click()
            awaitText("PASO 2 DE 4")
            // The first contextual guide is a real new-install feature. Its
            // skip path leaves the existing profile validation test unchanged.
            awaitText("Omitir").click()
            awaitText("Rutinas").click()
            checkNotNull(device.wait(Until.findObject(By.textContains("Tiempo disponible")),25_000))
            assertTrue("Routine quantity must no longer be a profile control",
                !device.hasObject(By.text("Cantidad de ejercicios")))
            capture("2-claro")
            awaitText("SIGUIENTE").click()
            awaitText("PASO 3 DE 4")
            capture("3-claro")
            awaitText("SIGUIENTE").click()
            awaitText("PASO 4 DE 4")
            capture("4-claro")
            awaitText("ATRÁS").click()
            awaitText("PASO 3 DE 4")
            assertTrue("The border color selector must not appear", !device.hasObject(By.textContains("Color del borde")))
            awaitText("Oscuro").click()
            capture("3-oscuro")
            awaitText("ATRÁS").click()
            awaitText("PASO 2 DE 4")
            capture("2-oscuro")
            val filterSelector=By.desc("Filtros opcionales")
            fun awaitSwitch(expected: Boolean): androidx.test.uiautomator.UiObject2 {
                val deadline=SystemClock.elapsedRealtime()+12_000
                var last="No node"
                do {
                    val node=device.findObject(filterSelector)
                    val bounds=node?.visibleBounds
                    if(node==null||bounds==null||bounds.height()<32||bounds.centerY()>=device.displayHeight*.74) {
                        scrollForm(true)
                    } else {
                        val label=if(expected)"ACTIVOS" else "PAUSADOS"
                        val status=device.findObject(By.text(label))?.visibleBounds
                        val visibleStatus=status!=null&&bounds.contains(status.centerX(),status.centerY())
                        val actualSwitch=device.findObjects(By.checkable(true)).firstOrNull { candidate ->
                            val rect=candidate.visibleBounds
                            bounds.contains(rect.centerX(),rect.centerY())
                        }
                        last="label=$label visible=$visibleStatus checkable=${actualSwitch?.isCheckable}, checked=${actualSwitch?.isChecked}, bounds=$bounds"
                        if(visibleStatus||actualSwitch?.isChecked==expected)return node
                        SystemClock.sleep(150)
                    }
                }while(SystemClock.elapsedRealtime()<deadline)
                error("Optional filters switch did not reach checked=$expected: $last")
            }
            fun switchTap(expectedBefore: Boolean, expectedAfter: Boolean) {
                try {
                    var node=awaitSwitch(expectedBefore)
                    device.waitForIdle()
                    SystemClock.sleep(650)
                    node=awaitSwitch(expectedBefore)
                    val bounds=node.visibleBounds
                    // Tap the actual switch thumb area, not a label whose
                    // position can shift as the scroll settles.
                    val x=bounds.right-(bounds.width()*.10f).toInt()
                    assertTrue("Touch must reach optional filters switch",device.click(x,bounds.centerY()))
                    device.waitForIdle()
                    // Compose can merge the visible label into the switch or
                    // temporarily clip it below the fixed footer. Verify the
                    // real accessibility checked state after the physical tap.
                    awaitSwitch(expectedAfter)
                    device.waitForIdle()
                    SystemClock.sleep(550)
                } catch (failure: Throwable) {
                    capture("2-filtros-error")
                    runCatching { device.dumpWindowHierarchy(java.io.File(instrumentation.targetContext.filesDir,"profile-filtros-error.xml")) }
                    throw failure
                }
            }
            switchTap(true,false)
            capture("2-filtros-pausados")
            switchTap(false,true)
            capture("2-filtros-activos")
            val entrySelector=By.desc("Mapa corporal 3D")
            // The optional preferences and seated restriction must be present without a menu.
            for(label in listOf("Evitar saltos e impactos","Evitar carga externa","Solo ejercicios sentado")){
                repeat(12){if(!device.hasObject(By.text(label)))scrollForm(true)}
                awaitText(label)
            }
            assertTrue("Optional filters must not need a dropdown",!device.hasObject(By.text("Ver o editar")))
            assertTrue("No legacy health controls for a fresh profile",!device.hasObject(By.text("Revisar indicaciones anteriores")))
            capture("2-restricciones-oscuro")
            fun openMap(count:Int){
                val confirm=By.text("Confirmar zonas ($count)")
                repeat(16){
                    if(!device.hasObject(confirm)){
                        val bounds=device.findObject(entrySelector)?.visibleBounds
                        val footer=device.findObject(By.text("SIGUIENTE"))?.visibleBounds?.top ?: device.displayHeight
                        if(bounds!=null&&bounds.height()>=32&&bounds.bottom<=footer){
                            device.click(bounds.centerX(),bounds.centerY())
                            device.wait(Until.hasObject(confirm),2_000)
                        }else scrollForm(true)
                    }
                }
                if(!device.hasObject(confirm))capture("2-mapa-error")
                awaitText("Confirmar zonas ($count)")
                assertTrue("The map must open directly without the old intermediate dialog",!device.hasObject(By.text("Abrir mapa corporal 3D")))
                assertTrue("The map must not duplicate general filters",!device.hasObject(By.text("Sin saltos ni impactos")))
            }
            openMap(0)
            // Ready is signalled by the real rendered frame to a native Compose label.
            try {
            checkNotNull(device.wait(Until.findObject(By.text("Mapa listo · toca para marcar")),35_000)){"Viewer did not signal a rendered frame"}
            val body=checkNotNull(device.wait(Until.findObject(By.desc("Superficie del mapa corporal")),8_000)){
                "Native model surface not accessible"
            }
            val bounds=body.visibleBounds
            for (label in listOf("Frente","Espalda","Perfil","Girar","Mover","Centrar")){
                assertTrue("Unexpected camera control: "+label,!device.hasObject(By.text(label)))
            }
            // Drag twice in opposite directions; gestures must not create a restriction.
            val delta=(bounds.width()*.20f).toInt()
            device.swipe(bounds.centerX()-delta,bounds.centerY(),bounds.centerX()+delta,bounds.centerY(),20)
            awaitText("Confirmar zonas (0)")
            device.swipe(bounds.centerX()+delta,bounds.centerY(),bounds.centerX()-delta,bounds.centerY(),20)
            awaitText("Confirmar zonas (0)")
            device.click(bounds.centerX(),bounds.top+(bounds.height()*.28).toInt())
            awaitText("Condición de la zona")
            val mild=checkNotNull(device.wait(Until.findObject(By.descContains("Molestia leve en ")),10_000)){
                "Native condition choice not visible"
            }
            mild.click()
            capture("2-mapa-ficha-oscuro")
            awaitText("Listo").click()
            awaitText("Confirmar zonas (1)")
            capture("2-mapa-corporal-oscuro")
            awaitText("Confirmar zonas (1)").click()
            assertTrue("Confirmar must return directly to profile",device.wait(Until.gone(By.text("Confirmar zonas (1)")),5_000))
            openMap(1)
            checkNotNull(device.wait(Until.findObject(By.text("Mapa listo · toca para marcar")),35_000)){"Viewer did not signal a rendered frame"}
            awaitText("Limpiar").click()
            awaitText("Confirmar zonas (0)")
            device.pressBack()
            assertTrue("Cancel must close the map",device.wait(Until.gone(By.text("Confirmar zonas (0)")),5_000))
            // Cancelling discarded the clear: previously confirmed point must remain.
            openMap(1)
            checkNotNull(device.wait(Until.findObject(By.text("Mapa listo · toca para marcar")),35_000)){"Viewer did not signal a rendered frame"}
            awaitText("Limpiar").click()
            awaitText("Confirmar zonas (0)").click()
            assertTrue("Confirmar closes the map, with no intermediate dialog",device.wait(Until.gone(By.text("Confirmar zonas (0)")),5_000))
            assertTrue(!device.hasObject(By.text("Abrir mapa corporal 3D")))
            }catch (failure:Throwable){
                capture("2-mapa-error")
                throw failure
            }
            repeat(16){if(!device.hasObject(By.text("PASO 2 DE 4")))scrollForm(false)}
            awaitText("PASO 2 DE 4")
            awaitText("ATRÁS").click()
            awaitText("PASO 1 DE 4")
            capture("1-oscuro")
            awaitText("SIGUIENTE").click()
            awaitText("PASO 2 DE 4")
            awaitText("SIGUIENTE").click()
            awaitText("PASO 3 DE 4")
            awaitText("SIGUIENTE").click()
            awaitText("PASO 4 DE 4")
            capture("4-oscuro")
            // The visible Text can expose its own Android accessibility node.
            // Check the effect of a physical tap on the disabled activation control.
            awaitText("ACTIVAR PERFIL").click()
            device.waitForIdle()
            assertTrue("Activation must not proceed without consent", device.hasObject(By.text("PASO 4 DE 4")))
            val consent = "He revisado mi información y deseo activar mi perfil de cazador."
            try {
                repeat(12) {
                    val bounds=device.findObject(By.text(consent))?.visibleBounds
                    if(bounds==null||bounds.height()<25||bounds.centerY()>device.displayHeight*.80)scrollForm(true)
                }
                device.waitForIdle()
                SystemClock.sleep(650)
                awaitText(consent).click()
                device.waitForIdle()
                SystemClock.sleep(500)
                awaitText("ACTIVAR PERFIL").click()
                awaitText("SISTEMA ACTIVADO")
            }catch(failure:Throwable){
                capture("4-activacion-error")
                runCatching {device.dumpWindowHierarchy(java.io.File(instrumentation.targetContext.filesDir,"profile-activacion-error.xml"))}
                throw failure
            }
            awaitText("ENTRAR AL SISTEMA").click()
            // The separate Panel introduction starts only after successful
            // activation. Skip explicitly, then verify the actual application.
            awaitText("Omitir").click()
            awaitText("Ejercicios")
            scenario.recreate()
            scenario.onActivity { it.window.addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON) }
            // An eligible daily-mission dialog intentionally covers navigation on
            // the first launch after creating a profile. Verify and dismiss it,
            // then prove recreation restored the dashboard rather than onboarding.
            val noticeDismiss = device.wait(Until.findObject(By.text("Ahora no")), 8_000)
            if (noticeDismiss != null) {
                android.util.Log.i("HunterProfile", "Daily mission notice on first launch with saved profile")
                noticeDismiss.click()
                assertTrue("Daily mission notice did not close",
                    device.wait(Until.gone(By.text("Ahora no")), 4_000))
            }
            try {
                awaitText("Ejercicios")
                assertTrue("Recreation returned to onboarding", !device.hasObject(By.text("PASO 1 DE 4")))
            } catch (error: Throwable) {
                runCatching { capture("reapertura-error") }
                runCatching {
                    device.dumpWindowHierarchy(java.io.File(instrumentation.targetContext.filesDir, "profile-reapertura.xml"))
                }
                throw error
            }
        }
    }
}

