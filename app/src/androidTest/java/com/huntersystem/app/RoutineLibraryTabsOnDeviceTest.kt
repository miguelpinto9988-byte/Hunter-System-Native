package com.huntersystem.app

import android.content.ContextWrapper
import androidx.activity.compose.setContent
import androidx.test.core.app.ActivityScenario
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import androidx.test.uiautomator.By
import androidx.test.uiautomator.BySelector
import androidx.test.uiautomator.UiDevice
import androidx.test.uiautomator.Until
import java.io.File
import java.util.UUID
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class RoutineLibraryTabsOnDeviceTest {
    @Test fun originalSearchAndGeneratedRoutinesRemainSeparate() {
        val inst = InstrumentationRegistry.getInstrumentation()
        val device = UiDevice.getInstance(inst)
        val files = File(inst.targetContext.cacheDir, "routine-library-" + UUID.randomUUID()).apply { mkdirs() }
        try {
            ActivityScenario.launch(MainActivity::class.java).use { scenario ->
                lateinit var ui: NativeUi
                scenario.onActivity { activity ->
                    val store = NativeStore(object : ContextWrapper(activity.applicationContext) {
                        override fun getFilesDir(): File = files
                    })
                    store.saveProfile(obj("name" to "Cazador", "age" to 30, "height" to 175, "weight" to 75,
                        "gender" to "male", "theme" to "blue", "difficulty" to "intermediate", "experience" to "regular",
                        "equipment" to "db", "frequency" to 3, "load" to 0, "goal" to "strength", "goalGroup" to "build",
                        "finalGoal" to "Aumentar mi fuerza", "finalTarget" to "strength", "minutes" to 60,
                        "routineExerciseCount" to 3, "dailyMissions" to 5, "trainingScale" to 1,
                        "animate" to false, "bench" to true, "step" to true,
                        "weekPlan" to arr(List(7) { "train" }), "weekFocus" to arr(List(7) { "upper" }),
                        "weeklyCategories" to arr(List(7) { 0 })))
                    ui = NativeUi(store)
                    ui.go("routines")
                    ui.library = "offline"
                    activity.setContent { HunterTheme(store) { HunterRoot(ui) } }
                }
                fun reveal(selector: BySelector) = run {
                    var found = device.wait(Until.findObject(selector), 2_500)
                    repeat(8) {
                        if (found == null) {
                            device.swipe(device.displayWidth / 2, device.displayHeight * 4 / 5,
                                device.displayWidth / 2, device.displayHeight * 2 / 5, 24)
                            found = device.wait(Until.findObject(selector), 600)
                        }
                    }
                    checkNotNull(found) { "No se encontró: $selector" }
                }
                val query = "zz-rutina-inexistente-zz"
                reveal(By.text("Buscar")).click()
                val field = reveal(By.clazz("android.widget.EditText"))
                field.text = query
                var keyboardVisible = false
                scenario.onActivity { activity ->
                    if (android.os.Build.VERSION.SDK_INT >= 30) keyboardVisible =
                        activity.window.decorView.rootWindowInsets?.isVisible(android.view.WindowInsets.Type.ime()) == true
                }
                if (keyboardVisible) device.pressBack()
                reveal(By.text("0 rutinas encontradas"))
                reveal(By.text("Generar")).click()
                reveal(By.textStartsWith("Elige un grupo")).click()
                reveal(By.text("Tren superior")).click()
                reveal(By.textContains("GENERAR RUTINAS COMPATIBLES")).click()
                var generated = emptyList<String>()
                for (attempt in 0 until 100) {
                    scenario.onActivity { generated = ui.generated["offline"].orEmpty().map { it.s("name") } }
                    if (generated.isNotEmpty()) break
                    android.os.SystemClock.sleep(350)
                }
                assertTrue("El generador real no devolvió ninguna rutina: " + device.findObjects(By.clazz("android.widget.TextView")).joinToString(" | ") { it.text.orEmpty() }, generated.isNotEmpty())
                val result = generated.first()
                reveal(By.text(result))
                reveal(By.text("Buscar")).click()
                assertEquals(query, reveal(By.clazz("android.widget.EditText")).text)
                reveal(By.text("0 rutinas encontradas"))
                assertFalse(device.hasObject(By.text(result)))
                reveal(By.text("Generar")).click()
                reveal(By.text(result))
            }
        } finally {
            files.deleteRecursively()
        }
    }
}
