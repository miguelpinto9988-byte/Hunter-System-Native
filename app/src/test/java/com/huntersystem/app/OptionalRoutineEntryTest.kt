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
@Config(sdk=[35],qualifiers="w393dp-h851dp-mdpi")
@LooperMode(LooperMode.Mode.PAUSED)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
class OptionalRoutineEntryTest {
    @get:Rule val compose=createAndroidComposeRule<ComponentActivity>()

    @Test(timeout=120_000) fun libraryDetailAndGuideRecordOnlyExplicitCompletionThenFinishDirectly() {
        val context=ApplicationProvider.getApplicationContext<Context>()
        context.filesDir.listFiles()?.filter { it.name.startsWith("hunter-system-native") }?.forEach { it.delete() }
        val store=NativeStore(context)
        val fixture=JSONArray(javaClass.classLoader!!.getResource("groups-golden.json")!!.readText()).objects()[7]
        store.saveProfile(fixture.o("p").copyJson().put("name","Cazador").put("animate",false)
            .put("weekFocus",arr(listOf("upper","upper","upper","lower","upper","core","upper"))))
        val ui=NativeUi(store)
        val date=LocalDate.now()
        val repository=MonarchProgressRepository(store)
        val routine=store.catalog.trainingRoutines.first { row ->
            !row.b("gymOnly23") && OptionalRoutineExecution.requiredPrimaryIndices(row).size > 1 &&
                row.a("items").optJSONObject(0)?.let(::isRankXpPrimary)==true &&
                repository.canRunOptionalRoutine(date,row) &&
                store.planner.steps(row,store.adjusted()).any {
                    it.s("kind")=="exercise" && it.i("itemIndex",-1)==0
                }
        }
        val id=routine.s("id")
        val dailyBefore=store.logs.toString()
        val xpBefore=store.stats().i("xp")
        val reward=checkNotNull(optionalRoutineRewardPreview(store,routine))
        assertTrue(reward>0)
        compose.setContent { HunterTheme(store) { HunterRoot(ui) } }
        compose.runOnIdle { ui.go("routines"); ui.library="offline"; ui.open("routine",obj("id" to id)) }
        compose.onNodeWithText("Usar esta rutina").assertDoesNotExist()
        compose.onNodeWithTag("routine-exercise-view-0").performScrollTo().performClick()
        compose.onNodeWithText("DEMOSTRACIÓN").assertExists()
        compose.runOnIdle { ui.back() }
        compose.onNodeWithTag("routine-exercise-done-0").performScrollTo().assertIsOff().performClick()
        compose.onNodeWithTag("routine-exercise-done-0").assertIsOn().performClick()
        compose.onNodeWithTag("routine-exercise-done-0").assertIsOff()
        compose.onNodeWithText("Ver sesión paso a paso").performScrollTo().performClick()
        val plannedSteps=store.planner.steps(routine,store.adjusted())
        val firstExercise=plannedSteps.indexOfFirst { it.s("kind")=="exercise" }
        assertEquals(0,plannedSteps[firstExercise].i("itemIndex",-1))
        repeat(firstExercise) { compose.onNodeWithText("Siguiente").performClick() }
        compose.onNodeWithText("Completar y registrar").assertExists()
        compose.onNodeWithText("Siguiente").performClick()
        compose.runOnIdle { assertTrue(OptionalRoutineExecution.selected(store,date,routine).isEmpty()) }
        compose.onNodeWithText("Anterior").performClick()
        compose.onNodeWithText("Completar y registrar").performClick()
        compose.runOnIdle {
            assertEquals(setOf(0),OptionalRoutineExecution.selected(store,date,routine))
            assertEquals(dailyBefore,store.logs.toString())
            assertEquals(xpBefore,store.stats().i("xp"))
            ui.back()
        }
        compose.onNodeWithTag("routine-exercise-done-0").performScrollTo().assertIsOn()
        compose.onNodeWithTag("routine-exercise-done-1").performScrollTo().assertIsOff()
        compose.onNodeWithText("Finalizar rutina").assertDoesNotExist()
        for(index in OptionalRoutineExecution.requiredPrimaryIndices(routine).filter { it!=0 }){
            compose.onNodeWithTag("routine-exercise-done-$index").performScrollTo().assertIsOff().performClick()
        }
        compose.onNodeWithText("Finalizar rutina").performScrollTo().performClick()
        compose.onNodeWithText("ENCUESTA ÚNICA DE PROGRESIÓN").assertDoesNotExist()
        compose.onNodeWithText("Rutina completada").assertExists()
        compose.runOnIdle {
            assertTrue(OptionalRoutineExecution.finished(store,date,routine))
            assertFalse(ProgressSurvey.saved(store,ProgressSurvey.optionalKey(date,id)))
            assertEquals(xpBefore+reward,store.stats().i("xp"))
            assertEquals(0,OptionalRoutineExecution.finish(store,date,routine))
            assertEquals(dailyBefore,store.logs.toString())
            ui.back()
            ui.open("routine",obj("id" to id))
        }
        compose.onNodeWithText("Finalizar rutina").assertDoesNotExist()
        compose.onNodeWithText("✓ Rutina registrada.").assertExists()
    }

    @Test(timeout=120_000) fun gymGuideFinalizesDirectlyAndAwardsOnlyOnce() {
        exerciseGuideCompletesDirectly(gym=true)
    }

    @Test(timeout=120_000) fun libraryGuideFinalizesDirectlyAndAwardsOnlyOnce() {
        exerciseGuideCompletesDirectly(gym=false)
    }

    private fun exerciseGuideCompletesDirectly(gym:Boolean) {
        val context=ApplicationProvider.getApplicationContext<Context>()
        context.filesDir.listFiles()?.filter { it.name.startsWith("hunter-system-native") }?.forEach { it.delete() }
        val store=NativeStore(context)
        val profile=JSONArray(javaClass.classLoader!!.getResource("groups-golden.json")!!.readText())
            .objects()[7].o("p").copyJson().put("name","Cazador").put("animate",false)
        store.saveProfile(profile)
        val ui=NativeUi(store)
        val date=LocalDate.now()
        val repository=MonarchProgressRepository(store)
        val source=store.catalog.trainingRoutines.first { row ->
            row.b("gymOnly23")==gym && repository.canRunOptionalRoutine(date,row) &&
                row.a("items").objects().any(::isRankXpPrimary)
        }
        // Keep the real library/gym prescription and shorten the fixture for UI timing.
        val routine=source.copyJson().put("id", "guide-direct-${if(gym)"gym" else "library"}")
            .put("unifiedPlanning",true).put("items",arr(listOf(source.a("items").objects().first(::isRankXpPrimary))))
        ui.generated["guide-direct"]=listOf(routine)
        val id=routine.s("id")
        val dailyBefore=store.logs.toString()
        val xpBefore=store.hunterXp()
        val reward=checkNotNull(optionalRoutineRewardPreview(store,routine))
        assertTrue(reward>0)
        compose.setContent { HunterTheme(store) { HunterRoot(ui) } }
        compose.runOnIdle { ui.go("routines"); ui.library=if(gym)"gym" else "offline"; ui.open("routine",obj("id" to id)) }
        compose.onNodeWithText("Ver sesión paso a paso").performScrollTo().performClick()
        val steps=store.planner.steps(routine,routineExecutionProfile(store.adjusted(),routine))
        for(index in 0..steps.size) {
            if(compose.onAllNodesWithText("Secuencia terminada").fetchSemanticsNodes().isNotEmpty())break
            val complete=compose.onAllNodesWithText("Completar y registrar")
            if(complete.fetchSemanticsNodes().isNotEmpty())complete.onFirst().performClick()
            else compose.onNodeWithText("Siguiente").performClick()
        }
        compose.onNodeWithText("Secuencia terminada").assertExists()
        compose.runOnIdle {
            assertTrue(OptionalRoutineExecution.allPrimaryDone(store,date,routine))
            assertEquals(xpBefore,store.hunterXp())
        }
        compose.onNodeWithText("Finalizar rutina").performScrollTo().performClick()
        compose.onNodeWithText("ENCUESTA ÚNICA DE PROGRESIÓN").assertDoesNotExist()
        compose.onNodeWithText("Rutina completada").assertExists()
        compose.runOnIdle {
            assertTrue(OptionalRoutineExecution.finished(store,date,routine))
            assertFalse(ProgressSurvey.saved(store,ProgressSurvey.optionalKey(date,id)))
            assertEquals(xpBefore+reward,store.hunterXp())
            assertEquals(dailyBefore,store.logs.toString())
            assertEquals(0,OptionalRoutineExecution.finish(store,date,routine))
            assertEquals(xpBefore+reward,store.hunterXp())
            assertNull(optionalRoutineRewardPreview(store,routine))
        }
    }
}
