package com.huntersystem.app

import android.content.ContextWrapper
import androidx.activity.ComponentActivity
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
    @get:Rule val compose = createAndroidComposeRule<ComponentActivity>()
    @Test fun originalSearchAndGeneratedRoutinesRemainSeparate() {
        val inst = InstrumentationRegistry.getInstrumentation()
        val files = File(inst.targetContext.cacheDir, "routine-library-" + UUID.randomUUID()).apply { mkdirs() }
        try {
            run {
                    val store = NativeStore(object : ContextWrapper(inst.targetContext.applicationContext) {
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
                    val ui = NativeUi(store)
                    ui.go("routines")
                    compose.setContent { HunterTheme(store) { HunterRoot(ui) } }
                val title = compose.onNodeWithText("Hunter System")
                val profile = compose.onNodeWithContentDescription("Abrir perfil")
                val homeTitle = title.getUnclippedBoundsInRoot()
                val homeProfile = profile.getUnclippedBoundsInRoot()
                for (library in listOf("Biblioteca Hunter", "Modo gimnasio")) {
                    compose.onNodeWithTag("routine-entry-$library").performScrollTo().performClick()
                    val heading = compose.onNodeWithText(
                        if(library=="Modo gimnasio") "Centro de gimnasio" else "Biblioteca de rutinas")
                    try {
                        heading.assertIsDisplayed()
                    } catch (failure: AssertionError) {
                        val screen = compose.onRoot().getUnclippedBoundsInRoot()
                        val rendered = runCatching { heading.getUnclippedBoundsInRoot() }.getOrNull()
                        val route = compose.runOnIdle { "${ui.tab}/${ui.library}" }
                        throw AssertionError("Biblioteca=$library; ruta=$route; ventana=$screen; encabezado=$rendered", failure)
                    }
                    compose.onNodeWithText("Generar").assertIsDisplayed()
                    compose.onNodeWithTag("routineLibrary").assertExists()
                    assertEquals("Título en $library", homeTitle, title.getUnclippedBoundsInRoot())
                    assertEquals("Perfil en $library", homeProfile, profile.getUnclippedBoundsInRoot())
                    compose.onNodeWithText("VOLVER AL CENTRO", substring = true).performClick()
                }
                compose.onNodeWithTag("routine-entry-Biblioteca Hunter").performScrollTo().performClick()
                val scroll=compose.onNodeWithTag("routineLibrary")
                fun expose(label:String,substring:Boolean=false){
                    scroll.performScrollToNode(hasText(label,substring=substring))
                }
                compose.onNodeWithText("Buscar").performClick()
                expose("Buscar por nombre")
                compose.onNode(hasSetTextAction()).performTextInput("zz-rutina-inexistente-zz")
                expose("0 rutinas encontradas")
                compose.onNodeWithText("0 rutinas encontradas").assertIsDisplayed()
                compose.onNodeWithText("Generar").performClick()
                expose("Elige un grupo",true)
                compose.onNodeWithText("Elige un grupo",substring=true).performClick()
                compose.onNodeWithText("Tren superior").performClick()
                expose("GENERAR RUTINAS COMPATIBLES",true)
                compose.onNodeWithText("GENERAR RUTINAS COMPATIBLES",substring=true).performClick()
                compose.waitUntil(45000){compose.runOnIdle{ui.generated["offline"]?.isNotEmpty()==true}}
                val result=compose.runOnIdle{ui.generated.getValue("offline").first().s("name")}
                expose(result)
                compose.onAllNodesWithText(result).onFirst().assertExists()
                compose.onNodeWithText("Buscar").performClick()
                expose("Buscar por nombre")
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
