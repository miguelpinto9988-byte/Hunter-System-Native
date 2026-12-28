package com.huntersystem.app

import android.content.Context
import android.content.ContextWrapper
import androidx.activity.ComponentActivity
import androidx.compose.ui.test.*
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.test.core.app.ApplicationProvider
import java.io.File
import java.util.UUID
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
class MissionDirectRecordUiTest {
    @get:Rule val compose=createAndroidComposeRule<ComponentActivity>()

    private data class Fixture(val store:NativeStore,val ui:NativeUi,val date:String)
    private fun fixture(weighted:Boolean):Fixture {
        val context=ApplicationProvider.getApplicationContext<Context>()
        val directory=File(context.cacheDir,"record-test-"+UUID.randomUUID()).apply{mkdirs()}
        val store=NativeStore(object:ContextWrapper(context) {
            override fun getFilesDir():File=directory
        })
        val profile=obj("name" to "QA Monarca","age" to 30,"height" to 175,"weight" to 75,
            "gender" to "male","theme" to "dark","difficulty" to "advanced","experience" to "advanced",
            "equipment" to if(weighted)"db" else "body","dumbbellsAvailable" to weighted,
            "bodyAvailable" to true,"load" to 10,"dumbbellWeightsKg" to arr(listOf(10.0)),
            "animate" to false,"trainingScale" to 1.0)
        store.state.put("profile",profile)
        val date=today()
        val exercise=store.catalog.byId.getValue(if(weighted)"goblet-15-19" else "pushup")
        val item=obj("id" to exercise.id,"unit" to exercise.unit,"sets" to 3,"target" to 10,
            "coordinatedSetTargets" to arr(listOf(10,9,8)),
            "coordinatedLoadKg" to if(weighted)10.0 else 0.0,
            "actual" to arr(List(3){i->obj("done" to false,"value" to (10-i),"kg" to 0)}))
        assertTrue("Fixture must be compatible",
            store.rules.compatibleWithMission(exercise,store.adjusted(),item))
        assertEquals(weighted,guidedExerciseNeedsLoad(exercise))
        store.state.put("logs",obj(date to obj("date" to date,"kind" to "strength",
            "items" to arr(listOf(item)),"missionTasks" to arr(emptyList<Any>()),
            "complete" to false,"pain" to false)))
        store.save()
        val ui=NativeUi(store)
        ui.open("record",obj("date" to date))
        compose.setContent{HunterTheme(store){HunterRoot(ui)}}
        return Fixture(store,ui,date)
    }

    private fun actual(f:Fixture,index:Int):org.json.JSONObject =
        f.store.logs.o(f.date).a("items").getJSONObject(0).a("actual").getJSONObject(index)

    @Test(timeout=120000)
    fun directTapRecordsOnlyChosenSeriesAndPencilCommitsExplicitEdit() {
        val f=fixture(false)
        compose.onNodeWithTag("recordSet-0-1").performScrollTo().performClick()
        compose.runOnIdle {
            assertTrue(actual(f,1).b("done"))
            assertEquals(9.0,actual(f,1).n("value"),0.0)
            assertEquals(0.0,actual(f,1).n("kg"),0.0)
            assertFalse(actual(f,0).b("done"))
            assertFalse(actual(f,2).b("done"))
            assertEquals(listOf("record"),f.ui.stack.map{it.type})
        }
        compose.onNodeWithText("1 de 3 series registradas").assertExists()
        compose.onNodeWithTag("recordEdit-0").performScrollTo().performClick()
        compose.onAllNodes(hasSetTextAction()).onFirst().performTextReplacement("7")
        compose.runOnIdle { assertEquals(9.0,actual(f,1).n("value"),0.0) }
        compose.onNodeWithText("Listo").performScrollTo().performClick()
        compose.runOnIdle {
            assertEquals(7.0,actual(f,1).n("value"),0.0)
            assertFalse(actual(f,0).b("done"))
            assertFalse(actual(f,2).b("done"))
            assertEquals(listOf("record"),f.ui.stack.map{it.type})
        }
        compose.onNodeWithText("Ajustar repeticiones").assertDoesNotExist()
    }

    @Test(timeout=120000)
    fun weightedTapRequiresActualLoadAndNeverRecordsAssignedWeightByDefault() {
        val f=fixture(true)
        compose.onNodeWithTag("recordSet-0-0").performScrollTo().performClick()
        compose.onNodeWithText("Ajustar repeticiones").assertExists()
        compose.runOnIdle {
            assertFalse(actual(f,0).b("done"))
            assertEquals(0.0,actual(f,0).n("kg"),0.0)
            assertEquals(listOf("record"),f.ui.stack.map{it.type})
        }
        compose.onNodeWithText("Listo").performScrollTo().performClick()
        compose.runOnIdle{assertFalse(actual(f,0).b("done"))}
        compose.onAllNodes(hasSetTextAction())[1].performTextReplacement("8")
        compose.onNodeWithText("Listo").performScrollTo().performClick()
        compose.runOnIdle {
            assertTrue(actual(f,0).b("done"))
            assertEquals(8.0,actual(f,0).n("kg"),0.0)
            assertFalse(actual(f,1).b("done"))
            assertFalse(actual(f,2).b("done"))
            assertEquals(listOf("record"),f.ui.stack.map{it.type})
        }
    }
}
