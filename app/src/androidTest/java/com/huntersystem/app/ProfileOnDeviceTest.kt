package com.huntersystem.app

import android.graphics.Color
import android.graphics.Rect
import android.os.SystemClock
import android.view.KeyEvent
import android.view.View
import android.view.WindowManager
import androidx.compose.ui.test.*
import androidx.compose.ui.test.junit4.createEmptyComposeRule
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
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class ProfileOnDeviceTest {
    @get:Rule val compose = createEmptyComposeRule()

    @Test
    fun freshInstallActivatesNativeProfileAndPersistsAfterRecreation() {
        val instrumentation = InstrumentationRegistry.getInstrumentation()
        val device = UiDevice.getInstance(instrumentation)
        ActivityScenario.launch(MainActivity::class.java).use { scenario ->
            fun awaitText(label: String) = checkNotNull(device.wait(Until.findObject(By.text(label)), 25_000)) {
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
                    val focusedEdit = By.clazz("android.widget.EditText").focused(true)
                    val focused = checkNotNull(device.wait(Until.findObject(focusedEdit), 4_000))
                    val shown = focused.visibleBounds
                    val available = visibleFrame()
                    android.util.Log.i("HunterProfile", "Lower input: rect=$shown, visible window=$available")
                    assertTrue("The lower input must stay visible above the keyboard: $shown; available: $available",
                        shown.height() > 26 && shown.bottom <= available.bottom + 3)
                    assertTrue("Failed to type a digit in the lower field", device.pressKeyCode(KeyEvent.KEYCODE_7))
                    val readBack = device.wait(Until.findObject(By.clazz("android.widget.EditText").focused(true).textContains("7")), 4_000)
                    assertTrue("Typed digit did not reach the focused decimal field", readBack != null)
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
            awaitText("Rutinas").click()
            compose.onNodeWithText("Cantidad de ejercicios").assertDoesNotExist()
            // Use the clickable Compose parent, not the physical center of a
            // possibly clipped text child exposed by Android accessibility.
            val time = compose.onNodeWithTag("profile-picker:Tiempo disponible")
            fun selectDuration(label: String) {
                time.performScrollTo().performClick()
                val menu = compose.onNodeWithTag("profile-menu:Tiempo disponible").assertIsDisplayed()
                compose.onNode(hasText(label) and hasAnyAncestor(hasTestTag("profile-menu:Tiempo disponible")))
                    .performScrollTo().performClick()
                menu.assertDoesNotExist()
                time.assert(hasText(label))
            }
            selectDuration("15 minutos")
            selectDuration("10 minutos")
            capture("2-claro")
            fun checkTrainingEquipment(theme: String) {
                val rest = compose.onNodeWithTag("profile-picker:Descanso")
                val organization = compose.onNodeWithTag("profile-picker:Organización")
                rest.performScrollTo()
                val timeBounds = time.getUnclippedBoundsInRoot()
                val restBounds = rest.getUnclippedBoundsInRoot()
                val organizationBounds = organization.getUnclippedBoundsInRoot()
                // Narrow viewports intentionally stack the two secondary controls.
                val sameRow = kotlin.math.abs(restBounds.top.value - organizationBounds.top.value) < 4f
                val timeWidth = timeBounds.right.value - timeBounds.left.value
                val restWidth = restBounds.right.value - restBounds.left.value
                assertTrue("Available time must fill the card in either layout",
                    kotlin.math.abs(timeBounds.left.value - restBounds.left.value) < 4f &&
                    kotlin.math.abs(timeBounds.right.value - organizationBounds.right.value) < 4f &&
                    (if (sameRow) timeWidth > restWidth
                     else kotlin.math.abs(timeWidth - restWidth) < 4f))
                repeat(8) { if (!device.hasObject(By.text("Ver equipo"))) scrollForm(true) }
                assertTrue("Equipment must start collapsed", !device.hasObject(By.text("Equipamiento disponible")))
                awaitText("Ver equipo").click()
                repeat(8) { if (!device.hasObject(By.text("Peso corporal / sin equipo"))) scrollForm(true) }
                awaitText("Peso corporal / sin equipo")
                capture("2-equipo-$theme")
                repeat(8) { if (!device.hasObject(By.text("Cerrar equipo"))) scrollForm(false) }
                awaitText("Cerrar equipo").click()
                assertTrue("Equipment options must close",
                    device.wait(Until.gone(By.text("Peso corporal / sin equipo")), 4_000))
            }
            checkTrainingEquipment("claro")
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
            repeat(7) { if(!device.hasObject(By.text("Indicaciones y restricciones"))) scrollForm(true) }
            awaitText("Indicaciones y restricciones")
            val filterSwitch=checkNotNull(device.wait(Until.findObject(By.desc("Filtros opcionales")),4_000))
            filterSwitch.click()
            awaitText("PAUSADOS")
            capture("2-restricciones-oscuro")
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
            repeat(8) { if (!device.hasObject(By.text(consent))) scrollForm(true) }
            awaitText(consent).click()
            awaitText("ACTIVAR PERFIL").click()
            awaitText("SISTEMA ACTIVADO")
            awaitText("ENTRAR AL SISTEMA").click()
            awaitText("Ejercicios")
            scenario.recreate()
            awaitText("Ejercicios")
        }
    }
}
