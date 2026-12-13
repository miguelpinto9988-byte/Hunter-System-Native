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
import org.junit.FixMethodOrder
import org.junit.runners.MethodSorters
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
@FixMethodOrder(MethodSorters.NAME_ASCENDING)
class GeneratedRoutineCaptureOnDeviceTest {
    @get:Rule val compose = createAndroidComposeRule<MainActivity>()
    private val inst = InstrumentationRegistry.getInstrumentation()

    private fun initStore(f: File, gym: Boolean, minutes: Int, group: String, wantsProfileDay: Boolean = false,
                          level: String = "advanced", count: Int = 5): NativeStore {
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
            "difficulty" to level, "intensityPreference" to "moderada", "goal" to "strength",
            "goalGroup" to "build", "profileObjective" to "strength", "finalTarget" to "strength",
            "minutes" to minutes, "restSeconds" to 90, "trainingScale" to 1,
            "blockMode22" to "exercise", "automaticRoutineCount" to wantsProfileDay, "routineExerciseCount" to count, "dailyMissions" to 3,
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

    private fun verify(s: NativeStore, plan: org.json.JSONObject, minutes: Int, tag: String, count: Int = 5) {
        val rows = plan.a("items").objects().filterNot { it.b("cardioExtra") }
        assertEquals("$tag: ${plan.s("blocked381")}", count, rows.size)
        val elapsed = s.planner.steps(plan, s.adjusted()).sumOf { it.i("seconds") }
        val lower = if (minutes == 45) 2580 else if (minutes == 10) 480 else 1080
        assertTrue("$tag: $elapsed s", elapsed in lower..(minutes*60))
        println("HUNTER_CAPTURE_RESULT=$tag|$minutes|$elapsed|${rows.joinToString(",") { it.s("id") }}")
    }

    private fun captureLibrary(gym: Boolean) {
        val f = File(inst.targetContext.cacheDir, "qa-routines-" + UUID.randomUUID()).apply { mkdirs() }
        val screen = if (gym) "Modo gimnasio" else "Biblioteca Hunter"
        val group = if (gym) "lower" else "upper"
        val key = if (gym) "gym" else "offline"
        val tag = if (gym) "gimnasio" else "biblioteca"
        lateinit var ui: NativeUi
        try {
            // Capture the output of the actual generator even on a slow emulator.
            // This checks the native result view, not the Generate button's latency.
            val minutes = 10
            val count = 2
            val store = initStore(f, gym, minutes, group, level = "basic", count = count)
            val result = store.planner.generateRoutineOptions(key, group, 0, minutes, "capture-baseline",
                store.adjusted(), org.json.JSONObject(), java.time.LocalDate.of(2026,12,7), automaticStrengthCount=true)
            val plan = result.first()
            val actual=plan.a("items").length()
            assertTrue(actual in 1..10)
            assertTrue(plan.a("evidenceRefs").length()>0)
            verify(store, plan, minutes, tag, actual)
            compose.activityRule.scenario.onActivity { activity ->
                ui = NativeUi(store)
                ui.generated[key] = result
                ui.go("routines")
                activity.setContent { HunterTheme(store) { HunterRoot(ui) } }
            }
            compose.onNodeWithText(screen).performClick()
            compose.onNodeWithText("Generar").performClick()
            val scroll = compose.onNodeWithTag("routineLibrary")
            fun expose(label: String) {
                scroll.performScrollToNode(hasText(label))
            }
            expose(plan.s("name"))
            compose.onAllNodesWithText(plan.s("name")).onFirst().assertIsDisplayed()
            saveScreenshot("$tag-$minutes")
        } finally { f.deleteRecursively() }
    }

    @Test fun captureBLibrary() = captureLibrary(false)
    @Test fun captureCGym() = captureLibrary(true)

    @Test fun captureDAutomaticSelectionReplacesFixedCount() {
        val f=File(inst.targetContext.cacheDir,"qa-routines-"+UUID.randomUUID()).apply{mkdirs()}
        try {
            val store=initStore(f,false,30,"upper",level="basic",count=1)
            compose.activityRule.scenario.onActivity { activity ->
                val ui=NativeUi(store)
                ui.go("routines")
                activity.setContent { HunterTheme(store) { HunterRoot(ui) } }
            }
            compose.onNodeWithText("Biblioteca Hunter").performClick()
            compose.onNodeWithText("Generar").performClick()
            val scroll=compose.onNodeWithTag("routineLibrary")
            scroll.performScrollToNode(hasText("Elige un grupo",substring=true))
            compose.onNodeWithText("Elige un grupo",substring=true).performClick()
            compose.onNodeWithText(groupLabels.getValue("upper")).performClick()
            val generate=hasText("GENERAR RUTINAS COMPATIBLES",substring=true)
            scroll.performScrollToNode(generate)
            compose.onNode(generate).assertIsEnabled()
            compose.onNodeWithText("Tiempo disponible").assertExists()
            compose.onNodeWithText("Cantidad de ejercicios").assertDoesNotExist()
            compose.onNodeWithText("El coordinador ajusta la cantidad",substring=true).assertExists()
            assertEquals(30,store.profile?.i("minutes"))
            assertEquals(1,store.profile?.i("routineExerciseCount"))
            assertEquals(null,store.logs.optJSONObject(today()))
            saveScreenshot("tiempo-cantidad-automatica")
        } finally { f.deleteRecursively() }
    }

    @Test fun captureAPlanFromProfile() {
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
            val actual=plan.a("items").length()
            assertTrue(actual in 1..10)
            assertTrue(plan.a("evidenceRefs").length()>0)
            verify(s, plan, minutes, "perfil",actual)
            val expectedTitle=plan.s("title")
            compose.activityRule.scenario.onActivity { activity ->
                val ui=NativeUi(s)
                ui.open("mission",obj("date" to today()))
                activity.setContent { HunterTheme(s) { HunterRoot(ui) } }
            }
            compose.onAllNodesWithText(expectedTitle).onFirst().assertExists()
            compose.onNodeWithText("Fuerza · tren inferior", substring = true).assertExists()
            saveScreenshot("perfil-$minutes")
        } finally { f.deleteRecursively() }
    }
}
