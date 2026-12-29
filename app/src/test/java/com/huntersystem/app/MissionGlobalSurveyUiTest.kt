package com.huntersystem.app

import android.content.Context
import androidx.activity.ComponentActivity
import androidx.compose.ui.test.*
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.test.core.app.ApplicationProvider
import java.time.LocalDate
import org.json.JSONArray
import org.junit.Assert.*
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode
import org.robolectric.annotation.LooperMode

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [35], qualifiers = "w393dp-h851dp-mdpi")
@LooperMode(LooperMode.Mode.PAUSED)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
class MissionGlobalSurveyUiTest {
    @get:Rule val compose = createAndroidComposeRule<ComponentActivity>()

    @Test(timeout = 120000)
    fun oneCompletedExerciseOffersOneSurveyAndScopesItsFeedbackWithoutInventingReps() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        context.filesDir.listFiles()?.filter { it.name.startsWith("hunter-system-native") }?.forEach { it.delete() }
        val store = NativeStore(context)
        val profile = JSONArray(javaClass.classLoader!!.getResource("groups-golden.json")!!.readText())
            .objects()[7].o("p").copyJson().put("name", "Cazador").put("animate", false)
            .put("goalGroup", "build").put("finalGoal", "Aumentar mi fuerza").put("finalTarget", "strength")
            .put("weeklyCategories", arr(List(7) { 0 }))
            .put("weekFocus", arr(List(7) { "upper" }))
        store.saveProfile(profile)
        val day = today()
        val item = store.day(day).a("items").objects().first { !it.b("cardioExtra") }
        val name = store.catalog.byId.getValue(item.s("id")).name
        store.customize(day, listOf(item), emptyList(), "Misión del día")
        val ui = NativeUi(store)
        compose.setContent { HunterTheme(store) { HunterRoot(ui) } }
        compose.runOnIdle { ui.go("plan") }
        compose.onNodeWithContentDescription("Ver ficha: $name").assertExists()
        compose.onNodeWithText("Omitir actividad", ignoreCase = true).assertDoesNotExist()
        compose.onNodeWithText("Observación opcional", ignoreCase = true).assertDoesNotExist()
        compose.onNodeWithText("Guardar observación", ignoreCase = true).assertDoesNotExist()
        compose.onNodeWithContentDescription("Marcar ejercicio como realizado: $name")
            .performScrollTo().assertIsDisplayed().performTouchInput{click()}
        compose.runOnIdle {
            assertTrue("The visible checkbox must mark the mission, not open the companion: " +
                "stack=${ui.stack.map{it.type}} log=${store.logs.optJSONObject(day)}",
                store.canFinish(day))
            assertTrue("The checkbox must not open another overlay",ui.stack.isEmpty())
            // A proven volume rating recorded previously stays intact with a global-only survey.
            val previous = obj("id" to "previous-volume", "date" to day,
                "category" to "upper", "variantId" to item.s("id"), "typeId" to "press",
                "technicalLevel" to 1, "unit" to "REPETITIONS", "sets" to 2,
                "quantity" to 10, "rpe" to 6, "completed" to true, "blockId" to "confirmed-block")
            store.state.o("monarcaPlanningV2").let { planning ->
                planning.put("volume", arr(listOf(previous)))
                store.state.put("monarcaPlanningV2", planning)
            }
        }
        compose.onNodeWithText("FINALIZAR MISIÓN · ENCUESTA").performScrollTo().performClick()
        compose.onNodeWithText("¿Qué esfuerzo requirió la sesión en general?").assertExists()
        compose.onNodeWithText("¿Sentiste fatiga?").assertExists()
        compose.onNodeWithText("Observaciones opcionales").assertExists()
        compose.onNodeWithText("Esfuerzo · $name").assertDoesNotExist()
        compose.onNodeWithText("Sin valorar", substring = true).performScrollTo().assertIsDisplayed().performClick()
        compose.onNodeWithTag("hunter-inline-options").assertExists()
        // Inline options have a real bounded scroll. Rating 8 is below its
        // visible first rows, so a physical tap must scroll to it first.
        val rating=compose.onNode(hasText("8 / 10") and hasAnyAncestor(hasTestTag("hunter-inline-options")))
        rating.performScrollTo().assertIsDisplayed().performClick()
        compose.onNodeWithTag("hunter-inline-options").assertDoesNotExist()
        compose.onNodeWithText("8 / 10  ▾").performScrollTo().assertIsDisplayed()
        compose.onNodeWithText("¿Sentiste fatiga?").performScrollTo().assertIsDisplayed().performClick()
        compose.onNodeWithText("FINALIZAR Y GUARDAR").performScrollTo().performClick()
        compose.runOnIdle {
            val log = store.logs.o(day)
            val survey = log.o(ProgressSurvey.KEY)
            assertTrue(log.b("complete"))
            assertEquals(8, survey.i("global"))
            assertTrue(survey.b("fatigue"))
            assertEquals(0, survey.o("variants").length())
            assertEquals(8, survey.o("categories").i("tren_superior"))
            assertEquals(1, survey.o("categories").length())
            assertFalse(store.finishWithSurvey(day, ProgressSurveyAnswer(overall = 3)))
            assertEquals(8, store.logs.o(day).o(ProgressSurvey.KEY).i("global"))
            val effort = MonarchProgressRepository(store).efforts()
                .single { it.date == LocalDate.parse(day) && it.category == null }
            assertEquals(8, effort.rpe)
            assertTrue(effort.interrupted)
            val categoryEffort = MonarchProgressRepository(store).efforts()
                .single { it.date == LocalDate.parse(day) && it.category?.code == "tren_superior" }
            assertEquals(8,categoryEffort.rpe)
            assertTrue(categoryEffort.interrupted)
            assertTrue(log.a("items").objects().all{record->record.a("actual").objects().none{it.b("done")}})
            val priorVolume = MonarchProgressRepository(store).volume().single { it.id == "previous-volume" }
            assertEquals(6, priorVolume.rpe)
            assertTrue(priorVolume.interrupted)
        }
    }

    @Test fun globalEffortDoesNotInventRatingsInMixedSession() {
        val entries = listOf(SurveyActivity("a", null, "Primero"), SurveyActivity("b", null, "Segundo"))
        val survey = ProgressSurvey.encode(entries, ProgressSurveyAnswer(overall = 7, fatigue = true, notes = "Nota"))
        assertEquals(7, survey.i("global"))
        assertTrue(survey.b("fatigue"))
        assertEquals("Nota", survey.s("notes"))
        assertEquals(0, survey.o("variants").length())
        assertEquals(0, survey.o("categories").length())
    }
}
