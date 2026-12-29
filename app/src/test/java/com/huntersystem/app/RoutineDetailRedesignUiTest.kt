package com.huntersystem.app

import android.content.Context
import android.content.ContextWrapper
import androidx.activity.ComponentActivity
import androidx.compose.ui.test.*
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.test.core.app.ApplicationProvider
import java.io.File
import java.time.LocalDate
import java.util.UUID
import org.json.JSONArray
import org.json.JSONObject
import org.junit.Assert.*
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode
import org.robolectric.annotation.LooperMode

@RunWith(RobolectricTestRunner::class)
@Config(sdk=[35], qualifiers="w393dp-h851dp-mdpi")
@LooperMode(LooperMode.Mode.PAUSED)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
class RoutineDetailRedesignUiTest {
    @get:Rule val compose=createAndroidComposeRule<ComponentActivity>()

    private data class Fixture(val s:NativeStore,val ui:NativeUi,val routine:JSONObject)
    private fun fixture(gym:Boolean=false):Fixture {
        val context=ApplicationProvider.getApplicationContext<Context>()
        val directory=File(context.cacheDir,"routine-detail-"+UUID.randomUUID()).apply{mkdirs()}
        val s=NativeStore(object:ContextWrapper(context){
            override fun getFilesDir():File=directory
        })
        val profile=JSONArray(javaClass.classLoader!!.getResource("groups-golden.json")!!.readText())
            .objects()[7].o("p").copyJson().put("name","Prueba de rutina").put("animate",false)
        s.state.put("profile",profile)
        val source=s.catalog.trainingRoutines.first { row ->
            row.b("gymOnly23")==gym && MonarchProgressRepository(s).canRunOptionalRoutine(LocalDate.now(),row) &&
                row.a("items").objects().any(::isRankXpPrimary)
        }
        val item=source.a("items").objects().first(::isRankXpPrimary)
        // Explicitly short fixture: one item and no separate automatic warmup/cooldown.
        val routine=obj("id" to "test-routine-short","name" to "Rutina breve de prueba",
            "category" to source.s("category"),"level" to source.i("level"),
            "unifiedPlanning" to true,"items" to arr(listOf(item.copyJson())))
        val ui=NativeUi(s)
        ui.generated["fixture"]=listOf(routine)
        ui.open("routine",obj("id" to routine.s("id")))
        return Fixture(s,ui,routine)
    }

    private fun render(f:Fixture) {
        compose.setContent { HunterTheme(f.s) {
            f.ui.stack.lastOrNull()?.let { OverlayRoot(f.ui,it) }
        } }
    }

    @Test(timeout=120_000) fun frameWrapsShortRoutineButCapsLongRoutineAndKeepsRowsReachable() {
        val f=fixture()
        val large=f.routine.copyJson().put("id","test-routine-long").put("name","Rutina larga de prueba")
            .put("items",arr(List(14){f.routine.a("items").getJSONObject(0).copyJson()}))
        f.ui.generated["fixture"]=listOf(f.routine,large)
        render(f)
        val shortFrame=compose.onNodeWithTag("routine-detail-frame",useUnmergedTree=true)
            .getUnclippedBoundsInRoot()
        assertTrue("Short detail should wrap content rather than fill the screen: $shortFrame",
            (shortFrame.bottom - shortFrame.top).value < 760f)
        val view=compose.onNodeWithTag("routine-exercise-view-0")
        val done=compose.onNodeWithTag("routine-exercise-done-0")
        view.assertIsDisplayed()
        done.assertIsDisplayed().assertIsOff()
        assertTrue("Checkbox must be to the right of the exercise name",
            done.getUnclippedBoundsInRoot().left > view.getUnclippedBoundsInRoot().right)
        view.performClick()
        compose.runOnIdle {
            assertEquals("exercise",f.ui.stack.last().type)
            assertEquals(f.routine.a("items").getJSONObject(0).s("id"),f.ui.stack.last().data.s("id"))
            assertTrue(OptionalRoutineExecution.selected(f.s,LocalDate.now(),f.routine).isEmpty())
            f.ui.back()
            f.ui.back()
            f.ui.open("routine",obj("id" to large.s("id")))
        }
        val longFrame=compose.onNodeWithTag("routine-detail-frame",useUnmergedTree=true)
            .getUnclippedBoundsInRoot()
        assertTrue("Long content should increase frame height but remain within the display: $longFrame",
            (longFrame.bottom - longFrame.top) > (shortFrame.bottom - shortFrame.top) &&
                (longFrame.bottom - longFrame.top).value <= 851f)
        compose.onNodeWithTag("routine-exercise-done-13").performScrollTo().assertIsDisplayed()
    }

    @Test(timeout=120_000) fun markingActivatesDirectFinishWithoutInventingLogsAndRewardIsGrantedOnlyOnce() {
        checklistFinishesDirectly(gym=false)
    }

    @Test(timeout=120_000) fun gymChecklistFinishesDirectlyAndAwardsOnlyOnce() {
        checklistFinishesDirectly(gym=true)
    }

    private fun checklistFinishesDirectly(gym:Boolean) {
        val f=fixture(gym)
        val day=LocalDate.now()
        val beforeLogs=f.s.logs.toString()
        val beforeXp=f.s.hunterXp()
        val reward=checkNotNull(optionalRoutineRewardPreview(f.s,f.routine))
        assertTrue(reward>0)
        render(f)
        compose.onNodeWithText("Recompensa: +$reward XP").assertExists()
        compose.onNodeWithText("Finalizar rutina").assertDoesNotExist()
        compose.onNodeWithTag("routine-exercise-done-0").performScrollTo().performClick().assertIsOn()
        compose.runOnIdle {
            assertEquals(beforeLogs,f.s.logs.toString())
            assertEquals(beforeXp,f.s.hunterXp())
            assertTrue(OptionalRoutineExecution.allPrimaryDone(f.s,day,f.routine))
        }
        compose.onNodeWithText("Finalizar rutina").performScrollTo().performClick()
        compose.onNodeWithText("ENCUESTA ÚNICA DE PROGRESIÓN").assertDoesNotExist()
        compose.onNodeWithText("Rutina completada").assertExists()
        compose.runOnIdle {
            assertEquals("saved",f.ui.stack.last().type)
            assertFalse(ProgressSurvey.saved(f.s,ProgressSurvey.optionalKey(day,f.routine.s("id"))))
            assertTrue(OptionalRoutineExecution.finished(f.s,day,f.routine))
            assertEquals(beforeXp+reward,f.s.hunterXp())
            assertEquals(beforeLogs,f.s.logs.toString())
            assertNull(optionalRoutineRewardPreview(f.s,f.routine))
            assertEquals(0,OptionalRoutineExecution.finish(f.s,day,f.routine))
            assertEquals(0,MonarchProgressRepository(f.s).declareOptionalRoutine(day,f.routine,true,1))
            assertEquals(beforeXp+reward,f.s.hunterXp())
            f.ui.stack.clear()
            f.ui.open("routine",obj("id" to f.routine.s("id")))
        }
        compose.onNodeWithText("Recompensa obtenida: +$reward XP").assertExists()
        compose.onNodeWithText("Finalizar rutina").assertDoesNotExist()
        compose.onNodeWithTag("routine-exercise-done-0").assertIsNotEnabled()
    }

    @Test(timeout=120_000) fun healthRestrictionPreventsMarkingOrAwardAndCannotBeBypassedByGuide() {
        val f=fixture()
        f.s.state.put("profile",f.s.profile!!.copyJson().put("health",obj("pain" to "strong")))
        val day=LocalDate.now()
        val before=f.s.hunterXp()
        assertTrue(MonarchProgressRepository(f.s).optionalRoutineBlockers(f.routine).isNotEmpty())
        assertNull(optionalRoutineRewardPreview(f.s,f.routine))
        render(f)
        compose.onNodeWithTag("routine-exercise-done-0").performScrollTo().assertIsNotEnabled().assertIsOff()
        compose.onNodeWithText("Finalizar rutina").assertDoesNotExist()
        compose.onNodeWithText("Sin XP adicional disponible").assertExists()
        compose.onNodeWithText("Ver sesión paso a paso").performScrollTo().performClick()
        compose.onNodeWithText("No se puede iniciar esta rutina").assertExists()
        compose.runOnIdle {
            assertTrue(OptionalRoutineExecution.selected(f.s,day,f.routine).isEmpty())
            assertEquals(before,f.s.hunterXp())
            assertTrue(runCatching { OptionalRoutineExecution.finish(f.s,day,f.routine) }.isFailure)
            assertFalse(OptionalRoutineExecution.finished(f.s,day,f.routine))
        }
    }

    @Test fun completionRejectsNewHealthRestrictionAfterMarkingAndKeepsActualMarks() {
        val f=fixture()
        val date=LocalDate.now()
        val before=f.s.hunterXp()
        assertTrue(runCatching{OptionalRoutineExecution.finish(f.s,date,f.routine)}.isFailure)
        OptionalRoutineExecution.mark(f.s,date,f.routine,0,true)
        f.s.state.put("profile",f.s.profile!!.copyJson().put("health",obj("pain" to "strong")))
        assertTrue(runCatching{OptionalRoutineExecution.finish(f.s,date,f.routine)}.isFailure)
        assertEquals(setOf(0),OptionalRoutineExecution.selected(f.s,date,f.routine))
        assertEquals(before,f.s.hunterXp())
        assertFalse(OptionalRoutineExecution.finished(f.s,date,f.routine))
        assertFalse(ProgressSurvey.saved(f.s,ProgressSurvey.optionalKey(date,f.routine.s("id"))))
    }
}
