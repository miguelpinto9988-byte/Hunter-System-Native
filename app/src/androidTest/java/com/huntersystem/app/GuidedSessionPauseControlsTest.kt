package com.huntersystem.app

import android.graphics.Bitmap
import android.graphics.BitmapFactory
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertCountEquals
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithTag
import androidx.activity.ComponentActivity
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performClick
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import androidx.test.uiautomator.UiDevice
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import java.time.LocalDate

@RunWith(AndroidJUnit4::class)
class GuidedSessionPauseControlsTest {
 @get:Rule val compose = createAndroidComposeRule<ComponentActivity>()

 @Test fun captureGuidedTablet()=screenshotNativeScreens("dark")

 private fun screenshotNativeScreens(mode:String) {
  val instr=InstrumentationRegistry.getInstrumentation()
  val device=UiDevice.getInstance(instr)
  val store=NativeStore(compose.activity)
  val now=LocalDate.now()
  val day=now.toString()
  store.state.put("profile",obj("name" to "Vista de prueba","age" to 30,"height" to 173,
   "weight" to 72,"equipment" to "db","bodyAvailable" to true,"dumbbellsAvailable" to true,
   "load" to 10,"dumbbellWeightsKg" to arr(listOf(10.0)),"difficulty" to "intermediate",
   "experience" to "intermediate","trainingMode" to "challenges","minutes" to 30,
   "dailyMissions" to 4,"animate" to true,"weekPlan" to arr(List(7){"train"}),
   "weekFocus" to arr(List(7){"upper"}),"weeklyCategories" to arr(List(7){0})))
  val id="goblet-15-19"
  val profile=store.profile!!
  profile.put("difficulty","advanced").put("theme",mode)
  fun item(recorded:Boolean)=obj("id" to id,"sets" to 1,"target" to 10,"unit" to "reps","rest" to 45,
   "actual" to arr(listOf(obj("done" to recorded,"value" to 12,"kg" to 10))))
  val plan=obj("date" to day,"title" to "Tren inferior","kind" to "strength","items" to arr(listOf(item(false))),
   "tasks" to arr(emptyList<String>()),"progressCategory" to "tren_inferior","autoRoutineExtras" to true)
  store.state.put("cycles",arr(listOf(obj("start" to day,"index" to 1,"days" to arr(listOf(plan))))))
  store.state.put("logs",obj(now.minusDays(2).toString() to obj("complete" to true,"kind" to "strength",
   "items" to arr(listOf(item(true)))),
   day to obj("date" to day,"kind" to "strength","complete" to false,
   "items" to arr(listOf(item(false))),"missionTasks" to arr(emptyList<String>()))))
  val ui=NativeUi(store)
  compose.setContent { HunterTheme(store) { HunterRoot(ui) } }
  fun capture(name:String, setup:()->Unit={}) {
   compose.runOnIdle { setup() }
   compose.waitForIdle()
   device.waitForIdle(2000)
   Thread.sleep(3_500)
   check(device.currentPackageName == instr.targetContext.packageName) {
    "Expected app foreground for $name, got ${device.currentPackageName}"
   }
   val bmp=checkNotNull(instr.uiAutomation.takeScreenshot())
   try {
    instr.targetContext.openFileOutput("gallery-$mode-$name.png",0).use {
     check(bmp.compress(Bitmap.CompressFormat.PNG,100,it))
    }
   } finally { bmp.recycle() }
  }
  fun tab(key:String,name:String)=capture(name){ui.go(key)}
  fun modal(key:String,name:String,data:org.json.JSONObject=obj(),base:String="home")=
   capture(name){ui.go(base);ui.open(key,data)}
  val dated=obj("date" to day)
  check(guidedSessionDemoHeight(840f, 1110f) > guidedSessionDemoHeight(340f, 410f))
  check(guidedSessionDemoHeight(690f, 235f) < guidedSessionDemoHeight(340f, 410f))
  check(guidedSessionDemoHeight(1600f, 1600f) <= 540)
  check(device.displayWidth >= 1000 && device.displayHeight >= 1500) { "Se necesita el tamaño configurado de tablet" }
  modal("session","tablet-01-calentamiento",dated,"plan")
  compose.onNodeWithText("Sesión paso a paso").assertIsDisplayed()
  compose.onNodeWithText("Siguiente").assertIsDisplayed().performClick()
  capture("tablet-02-ejercicio")
  compose.onNodeWithText("Sesión paso a paso").assertIsDisplayed()
  val frame = compose.onNodeWithTag("guided-demo-stage").fetchSemanticsNode().boundsInRoot
  check(frame.height > device.displayHeight * .24f) { "La demostración no creció en tablet: ${frame.height} px" }
  compose.onNodeWithText("Interrumpir").assertDoesNotExist()
  compose.onAllNodesWithText("Detener por molestias").assertCountEquals(1)
  compose.onNodeWithContentDescription("Pausar demostración").assertIsDisplayed().performClick()
  compose.onNodeWithContentDescription("Reanudar demostración").assertIsDisplayed().performClick()
  compose.onNodeWithContentDescription("Pausar demostración").assertIsDisplayed()
  compose.onNodeWithText("Detener por molestias").assertIsDisplayed().performClick()
  compose.waitForIdle()
  compose.runOnIdle { check(ui.stack.lastOrNull()?.type=="pain") }
 }
}
