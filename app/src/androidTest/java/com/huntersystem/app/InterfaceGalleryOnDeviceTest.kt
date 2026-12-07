package com.huntersystem.app

import android.graphics.Bitmap
import androidx.activity.ComponentActivity
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import androidx.test.uiautomator.UiDevice
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import java.time.LocalDate

@RunWith(AndroidJUnit4::class)
class InterfaceGalleryOnDeviceTest {
 @get:Rule val compose = createAndroidComposeRule<ComponentActivity>()

 @Test fun screenshotNativeScreens() {
  val instr=InstrumentationRegistry.getInstrumentation()
  val device=UiDevice.getInstance(instr)
  val store=NativeStore(compose.activity)
  val now=LocalDate.now()
  val day=now.toString()
  store.state.put("profile",obj("name" to "Vista de prueba","age" to 30,"height" to 173,
   "weight" to 72,"equipment" to "db","bodyAvailable" to true,"dumbbellsAvailable" to true,
   "load" to 10,"dumbbellWeightsKg" to arr(listOf(10.0,12.5)),"difficulty" to "intermediate",
   "experience" to "intermediate","trainingMode" to "challenges","minutes" to 30,
   "dailyMissions" to 4,"animate" to false,"weekPlan" to arr(List(7){"train"}),
   "weekFocus" to arr(List(7){"upper"}),"weeklyCategories" to arr(List(7){0})))
  val id="goblet-15-19"
  val exercise=store.catalog.byId.getValue(id)
  val profile=store.profile!!
  profile.put("difficulty","advanced")
  fun item(recorded:Boolean):org.json.JSONObject {
   val series=obj("done" to recorded,"value" to 12,"kg" to 10)
   if(recorded) NativeLoadReferences.record(series,exercise,"",null)
   return obj("id" to id,"sets" to 1,"target" to 10,"unit" to "reps","rest" to 45,
    "actual" to arr(listOf(series)))
  }
  fun historic()=obj("complete" to true,"kind" to "strength","rpe" to 2,
   "categoryRpe" to "tren_inferior","items" to arr(listOf(item(true))))
  val plan=obj("date" to day,"kind" to "strength","items" to arr(listOf(item(false))),
   "tasks" to arr(emptyList<String>()),"progressCategory" to "tren_inferior","autoRoutineExtras" to true)
  store.state.put("cycles",arr(listOf(obj("start" to day,"index" to 1,"days" to arr(listOf(plan))))))
  store.state.put("logs",obj(now.minusDays(2).toString() to historic(), now.minusDays(4).toString() to historic(),
   day to obj("date" to day,"kind" to "strength","complete" to false,
   "items" to arr(listOf(item(false))),"missionTasks" to arr(emptyList<String>()))))
  val ui=NativeUi(store)
  compose.setContent { HunterTheme(store) { HunterRoot(ui) } }
  fun capture(name:String, setup:()->Unit={}) {
   compose.runOnIdle { setup() }
   compose.waitForIdle()
   device.waitForIdle(2000)
   Thread.sleep(650)
   val bmp=checkNotNull(instr.uiAutomation.takeScreenshot())
   try {
    instr.targetContext.openFileOutput("gallery-$name.png",0).use {
     check(bmp.compress(Bitmap.CompressFormat.PNG,100,it))
    }
   } finally { bmp.recycle() }
  }
  fun tab(key:String,name:String)=capture(name){ui.go(key)}
  fun modal(key:String,name:String,data:org.json.JSONObject=obj(),base:String="home")=
   capture(name){ui.go(base);ui.open(key,data)}
  val dated=obj("date" to day)
  modal("series","07-tarjeta-de-carga",obj("date" to day,"itemIndex" to 0,"setIndex" to 0),"plan")
  runCatching {
   compose.onNodeWithText("Ver registros").performScrollTo().performClick()
   capture("28-tarjeta-de-carga-registros")
  }
  compose.runOnIdle { ui.go("book"); ui.open("exercise",obj("id" to id)) }
  Thread.sleep(6200)
  capture("17-ficha-demostracion")
  compose.runOnIdle { ui.go("plan"); ui.open("session",dated) }
  Thread.sleep(6200)
  capture("08-rutina-guiada")
  modal("custom","29-personalizar-mision",dated,"plan")
  modal("creator-refresh","30-recursos-creador")
  modal("monarch-boss","31-ventana-monarca",base="plan")
  modal("delete-goal","32-confirmar-eliminar-objetivo",obj("title" to "Objetivo de prueba"),"objectives")
  modal("confirm-import","33-confirmar-restauracion",obj("profile" to profile))
 }
}
