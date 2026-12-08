package com.huntersystem.app

import android.graphics.Color
import android.graphics.Rect
import android.os.SystemClock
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
        ActivityScenario.launch(MainActivity::class.java).use { scenario ->
            fun awaitText(label: String) = checkNotNull(device.wait(Until.findObject(By.text(label)), 25_000)) {
                "Missing Compose control: $label"
            }
            fun capture(name: String) {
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
            fun visibleFrameHeight(): Int {
                var height = 0
                scenario.onActivity { activity ->
                    val frame = Rect()
                    activity.window.decorView.getWindowVisibleDisplayFrame(frame)
                    height = frame.height()
                }
                return height
            }
            fun checkKeyboard(fieldLabel: String, captureName: String) {
                val beforeKeyboard = contentSize()
                val fullVisibleHeight = visibleFrameHeight()
                assertTrue("Profile must be laid out before focusing", beforeKeyboard.second > 0)
                val input = checkNotNull(device.wait(Until.findObject(By.desc(fieldLabel).clazz("android.widget.EditText")), 5_000))
                input.click()
                val startWait = SystemClock.elapsedRealtime()
                var sawKeyboard = false
                while (!sawKeyboard && SystemClock.elapsedRealtime() - startWait < 10_000) {
                    scenario.onActivity { activity ->
                        sawKeyboard = ViewCompat.getRootWindowInsets(activity.window.decorView)
                            ?.isVisible(WindowInsetsCompat.Type.ime()) == true
                    }
                    sawKeyboard = sawKeyboard || fullVisibleHeight - visibleFrameHeight() > beforeKeyboard.second / 5
                    if (!sawKeyboard) SystemClock.sleep(125)
                }
                assertTrue("Keyboard did not open for $fieldLabel", sawKeyboard)
                SystemClock.sleep(350) // Check settled geometry, not the opening animation.
                assertEquals("A real keyboard must not shrink the app", beforeKeyboard, contentSize())
                capture(captureName)
                device.pressBack()
                device.waitForIdle()
                assertEquals("Closing the keyboard must preserve the viewport", beforeKeyboard, contentSize())
            }
            checkKeyboard("Nombre del cazador", "1-teclado-letras")
            checkKeyboard("Edad en años", "1-teclado")
            val weight = By.desc("Peso (kg) · Opcional").clazz("android.widget.EditText")
            repeat(5) {
                if (!device.hasObject(weight)) {
                    device.swipe(device.displayWidth * 3 / 4, device.displayHeight * 3 / 5,
                        device.displayWidth * 3 / 4, device.displayHeight * 2 / 5, 30)
                    device.waitForIdle()
                }
            }
            checkKeyboard("Peso (kg) · Opcional", "1-teclado-decimal")
            // Return to the form header before filling the two required inputs.
            repeat(4) {
                if (!device.hasObject(By.desc("Nombre del cazador").clazz("android.widget.EditText"))) {
                    device.swipe(device.displayWidth * 3 / 4, device.displayHeight * 2 / 5,
                        device.displayWidth * 3 / 4, device.displayHeight * 3 / 5, 30)
                    device.waitForIdle()
                }
            }
            checkNotNull(device.findObject(By.desc("Nombre del cazador").clazz("android.widget.EditText"))).text = "Auditoría Android"
            checkNotNull(device.findObject(By.desc("Edad en años").clazz("android.widget.EditText"))).text = "14"
            awaitText("SIGUIENTE ›").click()
            awaitText("PASO 2 DE 4")
            capture("2-claro")
            awaitText("SIGUIENTE ›").click()
            awaitText("PASO 3 DE 4")
            capture("3-claro")
            assertTrue("The border color selector must not appear", !device.hasObject(By.textContains("Color del borde")))
            val theme = checkNotNull(device.wait(Until.findObject(By.textContains("Tema del sistema")), 10_000))
            theme.click()
            awaitText("Negro").click()
            capture("3-oscuro")
            awaitText("SIGUIENTE ›").click()
            awaitText("PASO 4 DE 4")
            capture("4-oscuro")
            // The visible Text can expose its own Android accessibility node.
            // Check the effect of a physical tap on the disabled activation control.
            awaitText("ACTIVAR PERFIL").click()
            device.waitForIdle()
            assertTrue("Activation must not proceed without consent", device.hasObject(By.text("PASO 4 DE 4")))
            awaitText("He revisado mi información y deseo activar mi perfil de cazador.").click()
            awaitText("ACTIVAR PERFIL").click()
            awaitText("SISTEMA ACTIVADO")
            awaitText("ENTRAR AL SISTEMA").click()
            awaitText("Ejercicios")
            scenario.recreate()
            awaitText("Ejercicios")
        }
    }
}
