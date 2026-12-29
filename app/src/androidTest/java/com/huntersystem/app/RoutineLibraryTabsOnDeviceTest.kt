package com.huntersystem.app

import android.content.ContextWrapper
import androidx.activity.compose.setContent
import androidx.compose.ui.test.*
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import org.junit.Rule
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
    @get:Rule val compose = createAndroidComposeRule<MainActivity>()
    @Test fun originalSearchAndGeneratedRoutinesRemainSeparate() {
        val inst = InstrumentationRegistry.getInstrumentation()
        val files = File(inst.targetContext.cacheDir, "routine-library-" + UUID.randomUUID()).apply { mkdirs() }
        try {
            val scenario = compose.activityRule.scenario
            run {
                lateinit var ui: NativeUi
                scenario.onActivity { activity ->
                    val store = NativeStore(object : ContextWrapper(activity.applicationContext) {
                        override fun getFilesDir(): File = files
                    })
                    store.saveProfile(obj("name" to "Cazador", "age" to 30, "height" to 175, "weight" to 75,
                        "gender" to "male", "theme" to "blue", "difficulty" to "intermediate", "experience" to "regular",
                        "equipment" to "db", "dumbbellsAvailable" to true, "dumbbellWeightsKg" to arr(listOf(5.0)), "frequency" to 3, "load" to 0, "goal" to "strength", "goalGroup" to "build",
                        "finalGoal" to "Aumentar mi fuerza", "finalTarget" to "strength", "minutes" to 60,
                        "routineExerciseCount" to 3, "dailyMissions" to 5, "trainingScale" to 1,
                        "animate" to false, "bench" to true, "step" to true,
                        "weekPlan" to arr(List(7) { "train" }), "weekFocus" to arr(List(7) { "upper" }),
                        "weeklyCategories" to arr(List(7) { 0 })))
                    ui = NativeUi(store)
                    ui.go("routines")
                    activity.setContent { HunterTheme(store) { HunterRoot(ui) } }
                }
                val title = compose.onNodeWithText("Hunter System")
                val profile = compose.onNodeWithContentDescription("Abrir perfil")
                val homeTitle = title.getUnclippedBoundsInRoot()
                val homeProfile = profile.getUnclippedBoundsInRoot()
                for (library in listOf("Biblioteca Hunter", "Modo gimnasio")) {
                    compose.onNodeWithTag("routine-entry-$library").performClick()
                    compose.onNodeWithTag("routineLibrary").assertIsDisplayed()
                    assertEquals("Título en $library", homeTitle, title.getUnclippedBoundsInRoot())
                    assertEquals("Perfil en $library", homeProfile, profile.getUnclippedBoundsInRoot())
                    compose.onNodeWithContentDescription("Volver al centro").performClick()
                }
                compose.onNodeWithTag("routine-entry-Biblioteca Hunter").performClick()
                val scroll=compose.onNodeWithTag("routineLibrary")
                fun expose(label:String,substring:Boolean=false){
                    scroll.performScrollToNode(hasText(label,substring=substring))
                }
                compose.onNodeWithText("Buscar").performClick()
                scroll.performScrollToNode(hasTestTag("routineSearch"))
                compose.onNode(hasSetTextAction()).performTextInput("zz-rutina-inexistente-zz")
                compose.onNodeWithText("0 rutinas encontradas").assertExists()
                compose.onNodeWithText("Generar").performClick()
                compose.onNodeWithText("GENERAR RUTINAS COMPATIBLES",substring=true).assertDoesNotExist()
                compose.onNodeWithTag("routineLibrary").performScrollToNode(hasTestTag("routine-generate-action"))
                compose.onNodeWithTag("routine-generate-action").assertIsEnabled().performClick()
                compose.waitUntil(65000) {
                    compose.onAllNodesWithText("Generar rutinas").fetchSemanticsNodes().isNotEmpty()
                }
                compose.runOnIdle { assertTrue(ui.generated["offline"]?.isNotEmpty()==true) }
                val result=compose.runOnIdle{ui.generated.getValue("offline").first().s("name")}
                expose(result)
                compose.onAllNodesWithText(result).onFirst().assertExists()
                compose.onNodeWithText("Buscar").performClick()
                scroll.performScrollToNode(hasTestTag("routineSearch"))
                compose.onNode(hasSetTextAction()).assertTextContains("zz-rutina-inexistente-zz")
                compose.onNodeWithText("0 rutinas encontradas").assertExists()
                compose.onAllNodesWithText(result).assertCountEquals(0)
                compose.onNodeWithText("Generar").performClick()
                expose(result)
                compose.onAllNodesWithText(result).onFirst().assertExists()
            }
        } finally {
            files.deleteRecursively()
        }
    }
}
