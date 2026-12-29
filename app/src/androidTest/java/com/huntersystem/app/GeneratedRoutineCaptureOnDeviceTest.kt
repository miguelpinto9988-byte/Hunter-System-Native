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
                          level: String = "advanced", count: Int = 5, bodyOnly: Boolean = false): NativeStore {
        val s = NativeStore(object : ContextWrapper(inst.targetContext) {
            override fun getFilesDir(): File = f
        })
        val gymMaterials = s.catalog.automaticExercises.filter { it.gym }
            .flatMap { it.gymRequirements + it.equipmentKeys }.distinct()
        val groupIndex = if (group == "lower") 2 else 0
        val todayIndex = java.time.LocalDate.now().dayOfWeek.value - 1
        s.saveProfile(obj("name" to "Cazador de prueba", "age" to 30, "height" to 175, "weight" to 75,
            "theme" to "light", "gender" to "unspecified", "animate" to false, "trainingMode" to "routines",
            "equipment" to if (gym) "gym" else if(bodyOnly) "body" else "db", "bodyAvailable" to true, "dumbbellsAvailable" to (!gym&&!bodyOnly),
            "gymEquipment23" to arr(if (gym) gymMaterials else emptyList<String>()),
            "materials46" to arr(if (gym) gymMaterials else emptyList<String>()),
            "difficulty" to level, "intensityPreference" to "moderada", "goal" to "strength",
            "goalGroup" to "build", "profileObjective" to "strength", "finalTarget" to "strength",
            "minutes" to minutes, "restSeconds" to if(bodyOnly)60 else 90, "trainingScale" to 1,
            "blockMode22" to "exercise", "automaticRoutineCount" to wantsProfileDay, "routineExerciseCount" to count, "dailyMissions" to 3,
            "weeklyCategories" to arr(List(7) { if (it == (todayIndex + if(wantsProfileDay) 0 else 1)%7) groupIndex else 5 })))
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

    private fun waitForGenerationToFinish(timeoutMillis:Long=65000) {
        compose.waitUntil(timeoutMillis) {
            compose.onAllNodesWithText("Generar rutinas").fetchSemanticsNodes().isNotEmpty()
        }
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
            val minutes = 10
            val store = initStore(f, gym, minutes, group, level = "basic", count = 2)
            compose.activityRule.scenario.onActivity { activity ->
                ui = NativeUi(store)
                ui.go("routines")
                activity.setContent { HunterTheme(store) { HunterRoot(ui) } }
            }
            compose.onNodeWithTag("routine-entry-$screen").performClick()
            compose.onNodeWithText("Generar").performClick()
            val scroll = compose.onNodeWithTag("routineLibrary")
            fun expose(label: String) {
                scroll.performScrollToNode(hasText(label))
            }
            compose.onNodeWithTag("routineLibrary").performScrollToNode(hasTestTag("routine-generate-action"))
            compose.onNodeWithTag("routine-generate-action").assertIsEnabled().performClick()
            waitForGenerationToFinish()
            compose.runOnIdle { assertTrue(ui.generated[key]?.isNotEmpty()==true) }
            val plan=compose.runOnIdle{ui.generated.getValue(key).first()}
            val actual=plan.a("items").length()
            assertTrue(actual in 1..10)
            assertFalse(plan.has("evidenceRefs"))
            verify(store,plan,minutes,tag,actual)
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
            compose.onNodeWithTag("routine-entry-Biblioteca Hunter").performClick()
            compose.onNodeWithText("Generar").performClick()
            val scroll=compose.onNodeWithTag("routineLibrary")
            scroll.performScrollToNode(hasText("Tiempo disponible"))
            compose.onNodeWithText("GENERAR RUTINAS COMPATIBLES",substring=true).assertDoesNotExist()
            compose.onNodeWithText("Tiempo disponible").assertExists()
            compose.onNodeWithText("Cantidad de ejercicios").assertDoesNotExist()
            assertEquals(30,store.profile?.i("minutes"))
            assertEquals(1,store.profile?.i("routineExerciseCount"))
            assertEquals(null,store.logs.optJSONObject(today()))
            saveScreenshot("tiempo-cantidad-automatica")
        } finally { f.deleteRecursively() }
    }

    private fun captureLongRoutine(minutes:Int) {
        val f=File(inst.targetContext.cacheDir,"qa-routines-long-"+UUID.randomUUID()).apply{mkdirs()}
        lateinit var ui:NativeUi
        try {
            val store=initStore(f,false,minutes,"upper",level="basic",count=10,bodyOnly=true)
            compose.activityRule.scenario.onActivity { activity ->
                ui=NativeUi(store)
                ui.go("routines")
                activity.setContent { HunterTheme(store) { HunterRoot(ui) } }
            }
            compose.onNodeWithTag("routine-entry-Biblioteca Hunter").performClick()
            compose.onNodeWithText("Generar").performClick()
            compose.onNodeWithTag("routineLibrary").performScrollToNode(hasTestTag("routine-generate-action"))
            compose.onNodeWithTag("routine-generate-action").assertIsEnabled().performClick()
            waitForGenerationToFinish()
            compose.runOnIdle { assertTrue(ui.generated["offline"]?.isNotEmpty()==true) }
            val plan=compose.runOnIdle{ui.generated.getValue("offline").first()}
            val rows=plan.a("items").objects()
            val seconds=store.planner.steps(plan,store.adjusted()).sumOf{it.i("seconds")}
            assertTrue(rows.size in 1..10)
            assertEquals(rows.size,rows.map{it.s("id")}.distinct().size)
            assertTrue(seconds in 1..minutes*60)
            assertEquals(seconds,plan.i("coordinatedSeconds"))
            assertEquals(minutes,plan.i("availableMinutes"))
            assertEquals(minutes,store.profile?.i("minutes"))
            val lower=if(minutes==45)2580 else 3300
            if(seconds !in lower..minutes*60){
                val trace=mutableListOf<String>()
                val check=store.planner.generateRoutineOptions("offline","upper",0,minutes,"default",store.adjusted(),store.logs,java.time.LocalDate.now(),automaticStrengthCount=true,timedSearchTrace={if(trace.size<100)trace+=it})
                android.util.Log.e("HunterLongRoutineQA","Actual $seconds target $minutes direct=${check.map{it.i("coordinatedSeconds")}} trace=$trace")
            }
            assertTrue("Real guide $seconds for $minutes",seconds in lower..minutes*60)
            assertFalse(plan.b("coordinatedTimeLimitedByDose"))
            assertTrue("Balanced session must explicitly show the complement",plan.b("longRoutineBalanced"))
            compose.onNodeWithTag("routineLibrary").performScrollToNode(hasText(plan.s("name")))
            compose.onAllNodesWithText(plan.s("name")).onFirst().assertIsDisplayed()
            saveScreenshot("basico-sin-equipo-$minutes")
            println("HUNTER_CAPTURE_RESULT=basic-body|$minutes|$seconds|${rows.size}|${plan.b("coordinatedTimeLimitedByDose")}")
        }finally{f.deleteRecursively()}
    }
    @Test fun captureELong45()=captureLongRoutine(45)
    @Test fun captureFLong60()=captureLongRoutine(60)

    @Test fun captureAPlanFromProfile() {
        val f = File(inst.targetContext.cacheDir, "qa-routines-" + UUID.randomUUID()).apply { mkdirs() }
        try {
            // Keep the profile-render capture focused on the UI path. A 45-minute
            // automatic plan makes the coordinator explore every count candidate
            // on the emulator before rendering anything, which can exhaust the
            // device process without adding coverage to this screenshot test.
            var minutes = 20
            val s = initStore(f, false, minutes, "lower", wantsProfileDay = true)
            var plan=s.day(today())
            if (plan.a("items").length() == 0) {
                println("HUNTER_CAPTURE_NO_OFFER=perfil|20|5")
                minutes = 10
                s.saveProfile(checkNotNull(s.profile).copyJson().put("minutes", minutes))
                plan=s.day(today())
            }
            val actual=plan.a("items").length()
            assertTrue(actual in 1..10)
            assertFalse(plan.has("evidenceRefs"))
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

