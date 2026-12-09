package com.huntersystem.app

import androidx.activity.ComponentActivity
import androidx.compose.ui.test.*
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.test.ext.junit.runners.AndroidJUnit4
import org.junit.Assert.*
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class GuidedSessionRecordingOnDeviceTest {
 @get:Rule val compose=createAndroidComposeRule<ComponentActivity>()
 @Test fun recordsAllSeriesOnceAndNextNeverRecords() {
  val store=NativeStore(compose.activity)
  val date=today()
  val weighted="goblet-15-19"
  val body="chair"
  store.state.put("profile",obj("name" to "Prueba guiada","age" to 30,"height" to 173,
   "weight" to 72,"equipment" to "db","bodyAvailable" to true,"dumbbellsAvailable" to true,
   "dumbbellWeightsKg" to arr(listOf(6.0,10.0)),"difficulty" to "advanced",
   "experience" to "intermediate","trainingMode" to "challenges","minutes" to 30,
   "dailyMissions" to 4,"animate" to false,"weekPlan" to arr(List(7){"train"}),
   "weekFocus" to arr(List(7){"lower"}),"weeklyCategories" to arr(List(7){2})))
  val planned=listOf(obj("id" to weighted,"sets" to 3,"target" to 10,"unit" to "reps","rest" to 45),
   obj("id" to body,"sets" to 1,"target" to 8,"unit" to "reps","rest" to 45))
  fun actual(index:Int)=store.logs.o(date).a("items").getJSONObject(index).a("actual")
  val day=obj("date" to date,"title" to "Tren inferior","kind" to "strength","items" to arr(planned),
   "tasks" to arr(emptyList<String>()),"progressCategory" to "tren_inferior","unifiedPlanning" to true)
  store.state.put("cycles",arr(listOf(obj("start" to date,"index" to 1,"days" to arr(listOf(day))))))
  store.state.put("logs",obj(date to obj("date" to date,"kind" to "strength","complete" to false,
   "items" to arr(listOf(planned[0].copyJson().put("actual",arr(listOf(obj("done" to true,"value" to 8,"kg" to 6)))),
    planned[1].copyJson().put("actual",arr(emptyList<String>())))))))
  val ui=NativeUi(store)
  compose.setContent{HunterTheme(store){HunterRoot(ui)}}
  compose.runOnIdle{ui.go("plan");ui.open("session",obj("date" to date))}
  val complete=compose.onNodeWithText("Completar y registrar")
  complete.assertIsDisplayed().performClick()
  compose.runOnIdle{assertEquals(1,actual(0).objects().count{it.b("done")})}
  compose.onNode(hasSetTextAction() and hasAnyAncestor(hasTestTag("guided-record-load")))
   .performTextReplacement("10")
  complete.performClick()
  compose.waitForIdle()
  compose.onNodeWithText("Intervalo de recuperación").assertExists()
  compose.runOnIdle {
   val sets=actual(0).objects()
   assertEquals(listOf(8,10,10),sets.map{it.i("value")})
   assertEquals(listOf(6,10,10),sets.map{it.i("kg")})
   assertTrue(sets.all{it.b("done")})
   assertTrue(actual(1).objects().none{it.b("done")})
  }
  val next=compose.onNodeWithText("Siguiente")
  next.performClick()
  compose.onNodeWithText("Serie 1 de 1 · 8 repeticiones").assertExists()
  next.performClick()
  compose.onNodeWithText("Secuencia terminada").assertExists()
  compose.runOnIdle{assertTrue(actual(1).objects().none{it.b("done")})}
 }
}
