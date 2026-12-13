package com.huntersystem.app

import android.content.ContextWrapper
import androidx.activity.compose.setContent
import androidx.compose.ui.test.*
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import androidx.test.uiautomator.UiDevice
import java.io.File
import java.util.UUID
import org.junit.Assert.*
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class GeneratedRoutineCaptureOnDeviceTest {
    @get:Rule val compose = createAndroidComposeRule<MainActivity>()
    private val inst = InstrumentationRegistry.getInstrumentation()

    private fun initStore(f: File, gym: Boolean, minutes: Int, group: String, wantsProfileDay: Boolean = false): NativeStore {
        val s = NativeStore(object : ContextWrapper(inst.targetContext) {
            override fun getFilesDir(): File = f
        })
        val gymMaterials = s.catalog.automaticExercises.filter { it.gym }
            .flatMap { it.gymRequirements + it.equipmentKeys }.distinct()
        val groupIndex = if (group == "lower") 2 else 0
        val todayIndex = java.time.LocalDate.now().dayOfWeek.value - 1
        s.saveProfile(obj("name" to "Cazador de prueba", "age" to 30, "height" to 175, "weight" to 75,
            "theme" to "light", "gender" to "unspecified", "animate" to false, "trainingMode" to "routines",
            "equipment" to if (gym) "gym" else "db", "bodyAvailable" to true, "dumbbellsAvailable" to !gym,
            "gymEquipment23" to arr(if (gym) gymMaterials else emptyList<String>()),
            "materials46" to arr(if (gym) gymMaterials else emptyList<String>()),
            "difficulty" to "advanced", "intensityPreference" to "moderada", "goal" to "strength",
            "goalGroup" to "build", "profileObjective" to "strength", "finalTarget" to "strength",
            "minutes" to minutes, "restSeconds" to 90, "trainingScale" to 1,
            "blockMode22" to "exercise", "routineExerciseCount" to 5, "dailyMissions" to 3,
            "weeklyCategories" to arr(List(7) { if (wantsProfileDay && it == todayIndex) groupIndex else 5 })))
        return s
    }

    private fun saveScreenshot(tag: String) {
        compose.waitForIdle()
        val device = UiDevice.getInstance(inst)
        device.waitForIdle()
        val out = File(inst.targetContext.filesDir, "hunter-generated-$tag.png")
        assertTrue("No se pudo capturar la pantalla", device.takeScreenshot(out))
        assertTrue(out.length() > 0)
    }

    private fun verify(s: NativeStore, plan: org.json.JSONObject, minutes: Int, tag: String) {
        val rows = plan.a("items").objects().filterNot { it.b("cardioExtra") }
        assertEquals("$tag: ${plan.s("blocked381")}", 5, rows.size)
        val elapsed = s.planner.steps(plan, s.adjusted()).sumOf { it.i("seconds") }
        val lower = if (minutes == 45) 2580 else 1080
        assertTrue("$tag: $elapsed s", elapsed in lower..(minutes*60))
        println("HUNTER_CAPTURE_RESULT=$tag|$minutes|$elapsed|${rows.joinToString(",") { it.s("id") }}")
    }

    private fun captureLibrary(gym: Boolean) {
        val f = File(inst.targetContext.cacheDir, "qa-routines-" + UUID.randomUUID()).apply { mkdirs() }
        val screen = if (gym) "Modo gimnasio" else "Biblioteca Hunter"
        val group = if (gym) "lower" else "upper"
        val groupLabel = if (gym) "Tren inferior" else "Tren superior"
        val key = if (gym) "gym" else "offline"
        val tag = if (gym) "gimnasio" else "biblioteca"
        lateinit var ui: NativeUi
        try {
            // Create the fixture away from Android's UI thread.
            val store = initStore(f, gym, 45, group)
            compose.activityRule.scenario.onActivity { activity ->
                ui = NativeUi(store)
                ui.go("routines")
                activity.setContent { HunterTheme(store) { HunterRoot(ui) } }
            }
            compose.onNodeWithText(screen).performClick()
            compose.onNodeWithText("Generar").performClick()
            val scroll = compose.onNodeWithTag("routineLibrary")
            fun expose(label: String, substring: Boolean = false) {
                scroll.performScrollToNode(hasText(label, substring = substring))
            }
            expose("Elige un grupo", true)
            compose.onNodeWithText("Elige un grupo", substring = true).performClick()
            compose.onAllNodesWithText(groupLabel).onFirst().performClick()
            fun generate(): List<org.json.JSONObject> {
                expose("GENERAR RUTINAS COMPATIBLES", true)
                compose.onNodeWithText("GENERAR RUTINAS COMPATIBLES", substring = true).performClick()
                compose.waitUntil(90_000) { compose.runOnIdle { ui.generated[key] != null } }
                return compose.runOnIdle { ui.generated.getValue(key) }
            }
            var minutes = 45
            var result = generate()
            if (result.isEmpty()) {
                expose("No hay una combinación compatible", true)
                saveScreenshot("$tag-sin-propuesta-45")
                expose("REINICIAR GENERACIÓN", true)
                compose.onNodeWithText("REINICIAR GENERACIÓN", substring = true).performClick()
                expose("45 min")
                compose.onAllNodesWithText("45 min").onFirst().performClick()
                compose.onAllNodesWithText("20 min").onFirst().performClick()
                minutes = 20
                result = generate()
            }
            val plan = result.first()
            verify(store, plan, minutes, tag)
            expose(plan.s("name"))
            compose.onAllNodesWithText(plan.s("name")).onFirst().assertIsDisplayed()
            saveScreenshot("$tag-$minutes")
        } finally { f.deleteRecursively() }
    }

    @Test fun captureLibrary() = captureLibrary(false)
    @Test fun captureGym() = captureLibrary(true)

    @Test fun capturePlanFromProfile() {
        val f = File(inst.targetContext.cacheDir, "qa-routines-" + UUID.randomUUID()).apply { mkdirs() }
        try {
            var minutes = 45
            val s = initStore(f, false, minutes, "lower", wantsProfileDay = true)
            var plan=s.day(today())
            if (plan.a("items").length() == 0) {
                println("HUNTER_CAPTURE_NO_OFFER=perfil|45|5")
                minutes = 20
                s.saveProfile(checkNotNull(s.profile).copyJson().put("minutes", minutes))
                plan=s.day(today())
            }
            verify(s, plan, minutes, "perfil")
            val expectedTitle=plan.s("title")
            compose.activityRule.scenario.onActivity { activity ->
                val ui=NativeUi(s)
                ui.open("mission",obj("date" to today()))
                activity.setContent { HunterTheme(s) { HunterRoot(ui) } }
            }
            compose.onAllNodesWithText(expectedTitle).onFirst().assertExists()
            saveScreenshot("perfil-$minutes")
        } finally { f.deleteRecursively() }
    }
}
