package com.huntersystem.app

import android.content.ContextWrapper
import androidx.activity.compose.setContent
import androidx.test.core.app.ActivityScenario
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import androidx.test.uiautomator.By
import androidx.test.uiautomator.UiDevice
import androidx.test.uiautomator.Until
import java.io.File
import java.time.LocalDate
import java.util.UUID
import org.junit.Assert.*
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class MissionGlobalSurveyOnDeviceTest {
    @Test fun missionCardToSingleProgressionSurvey() {
        val inst = InstrumentationRegistry.getInstrumentation()
        val device = UiDevice.getInstance(inst)
        val files = File(inst.targetContext.cacheDir, "mission-survey-" + UUID.randomUUID()).apply { mkdirs() }
        try {
            ActivityScenario.launch(MainActivity::class.java).use { scenario ->
                lateinit var store: NativeStore
                lateinit var day: String
                lateinit var exerciseName: String
                lateinit var ui: NativeUi
                scenario.onActivity { activity ->
                    store = NativeStore(object : ContextWrapper(activity.applicationContext) {
                        override fun getFilesDir(): File = files
                    })
                    store.saveProfile(obj("name" to "Cazador", "age" to 30, "height" to 175, "weight" to 75,
                        "gender" to "male", "theme" to "blue", "difficulty" to "intermediate", "experience" to "regular",
                        "equipment" to "db", "frequency" to 3, "load" to 0, "goal" to "strength", "goalGroup" to "build",
                        "finalGoal" to "Aumentar mi fuerza", "finalTarget" to "strength", "minutes" to 30, "dailyMissions" to 5,
                        "trainingScale" to 1, "animate" to false, "bench" to true, "step" to true,
                        "weekPlan" to arr(List(7) { "train" }), "weekFocus" to arr(List(7) { "upper" }),
                        "weeklyCategories" to arr(List(7) { 0 })))
                    day = today()
                    val item = store.day(day).a("items").objects().first { !it.b("cardioExtra") }
                    exerciseName = store.catalog.byId.getValue(item.s("id")).name
                    store.customize(day, listOf(item), emptyList(), "Misión del día")
                    ui = NativeUi(store)
                    ui.go("plan")
                    activity.setContent { HunterTheme(store) { HunterRoot(ui) } }
                }
                fun reveal(text: String, partial: Boolean = false, description: Boolean = false) = run {
                    val selector = if (description) By.desc(text) else if (partial) By.textContains(text) else By.text(text)
                    var found = device.wait(Until.findObject(selector), 3_000)
                    repeat(7) {
                        if (found == null) {
                            device.swipe(device.displayWidth / 2, device.displayHeight * 3 / 4,
                                device.displayWidth / 2, device.displayHeight * 2 / 5, 26)
                            found = device.wait(Until.findObject(selector), 750)
                        }
                    }
                    if (found == null) {
                        val details = StringBuilder()
                        scenario.onActivity {
                            details.append(ui.stack.map { it.type }).append(" log=").append(store.logs.o(day))
                        }
                        val dump = java.io.ByteArrayOutputStream()
                        device.dumpWindowHierarchy(dump)
                        error("No se encontró: $text; $details; ${dump.toString(Charsets.UTF_8.name()).take(16000)}")
                    }
                    checkNotNull(found)
                }
                reveal("Ver ficha: $exerciseName",description=true)
                assertFalse(device.hasObject(By.text("OMITIR ACTIVIDAD")))
                assertFalse(device.hasObject(By.text("Observación opcional")))
                assertFalse(device.hasObject(By.text("GUARDAR OBSERVACIÓN")))
                reveal("Marcar ejercicio como realizado: $exerciseName",description=true).click()
                var opened = false
                repeat(3) {
                    if (!opened) {
                        val trigger = reveal("FINALIZAR MISIÓN · ENCUESTA")
                        device.click(trigger.visibleCenter.x, trigger.visibleCenter.y)
                        device.waitForIdle()
                        scenario.onActivity { opened = ui.stack.lastOrNull()?.type == "progress-survey" }
                    }
                }
                assertTrue("El botón no abrió progress-survey", opened)
                reveal("esfuerzo requirió", partial = true)
                assertFalse(device.hasObject(By.text("Esfuerzo · $exerciseName")))
                checkNotNull(device.wait(Until.findObject(By.textStartsWith("Sin valorar")), 3_000)).click()
                reveal("8 / 10").click()
                reveal("¿Sentiste fatiga?").click()
                reveal("Observaciones opcionales")
                reveal("FINALIZAR Y GUARDAR").click()
                reveal("Sesión y encuesta guardadas")
                scenario.onActivity {
                    val log = store.logs.o(day)
                    assertTrue(log.b("complete"))
                    assertEquals(8, log.o(ProgressSurvey.KEY).i("global"))
                    assertFalse(store.finishWithSurvey(day, ProgressSurveyAnswer(overall = 3)))
                    val effort = MonarchProgressRepository(store).efforts()
                        .single { it.date == LocalDate.parse(day) && it.category == null }
                    assertEquals(8, effort.rpe)
                    assertTrue(effort.interrupted)
                }
            }
        } finally {
            files.deleteRecursively()
        }
    }
}
