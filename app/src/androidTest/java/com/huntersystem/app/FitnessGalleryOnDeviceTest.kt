package com.huntersystem.app

import android.graphics.Bitmap
import android.graphics.BitmapFactory
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.assertIsDisplayed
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
class FitnessGalleryOnDeviceTest {
 @get:Rule val compose = createAndroidComposeRule<ComponentActivity>()

 @Test fun lightScreens()=screenshotNativeScreens("light")
 @Test fun darkScreens()=screenshotNativeScreens("dark")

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
   "dailyMissions" to 4,"animate" to false,"weekPlan" to arr(List(7){"train"}),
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
   Thread.sleep(650)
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
  tab("home","01-panel-principal")
  val primary=compose.onNodeWithText("Ver rutina de hoy")
  primary.performScrollTo().performClick()
  compose.runOnIdle {
   check(ui.stack.lastOrNull()?.type=="mission")
   check(!store.logs.o(day).b("complete"))
  }
  compose.runOnIdle { ui.go("home") }
  compose.onNodeWithText("Desafío Monarca").performScrollTo().performClick()
  compose.runOnIdle { check(ui.stack.lastOrNull()?.type=="monarch-boss") }
  tab("plan","02-misiones")
  modal("mission","03-mision-del-dia",dated,"plan")
  modal("mission-calendar","04-calendario",base="plan")
  for (boss in MonarchBoss.entries) {
   val bounds=BitmapFactory.Options().apply { inJustDecodeBounds=true }
   instr.targetContext.assets.open(boss.artwork).use { BitmapFactory.decodeStream(it,null,bounds) }
   check(bounds.outWidth==1280 && bounds.outHeight==720) { "Invalid illustration: ${boss.artwork}" }
   val label=if(boss==MonarchBoss.IGRIS) "05-desafio-monarca" else "05-desafio-${boss.name.lowercase()}"
   modal("monarch-boss",label,obj("selectedBoss" to boss.name),"plan")
   compose.onNodeWithContentDescription("Ilustración de ${boss.title}").assertIsDisplayed()
  }
  modal("record","06-registro-series",dated,"plan")
  modal("series","07-tarjeta-de-carga",obj("date" to day,"itemIndex" to 0,"setIndex" to 0),"plan")
  modal("session","08-rutina-guiada",dated,"plan")
  modal("pain","09-detener-por-molestias",dated,"plan")
  modal("reminders","10-recordatorios")
  modal("coach","11-acompanante")
  tab("routines","12-rutinas")
  store.catalog.routines.firstOrNull()?.let { r ->
   modal("routine","13-detalle-rutina",obj("id" to r.s("id")),"routines")
   modal("assign","14-asignar-rutina",obj("id" to r.s("id")),"routines")
  }
  modal("routine-editor","15-editor-rutina",base="routines")
  tab("book","16-ejercicios")
  modal("exercise","17-ficha-demostracion",obj("id" to id),"book")
  tab("stats","18-progreso")
  modal("history","19-historial",obj("date" to now.minusDays(2).toString()),"stats")
  modal("review","20-revision-progreso",base="stats")
  tab("objectives","21-objetivos")
  modal("goal-edit","22-editar-objetivo",base="objectives")
  modal("academy","23-academia")
  modal("guide","24-guia",obj("index" to 0))
  modal("body","25-biblioteca-corporal")
  modal("sources","26-fuentes")
  compose.runOnIdle {
   store.logs.o(day).a("items").getJSONObject(0).put("missionState",true)
  }
  modal("progress-survey","27-encuesta-final-de-progresion",dated.put("scope","daily"),"plan")
  modal("custom","28-personalizar-mision",dated,"plan")
  modal("creator-refresh","29-recursos-creador")
  modal("delete-goal","30-confirmar-eliminar",obj("title" to "Objetivo de prueba"),"objectives")
  modal("confirm-import","31-confirmar-restauracion",obj("profile" to profile))
  capture("32-rutinas-sin-conexion"){ui.go("routines");ui.library="offline"}
  capture("33-rutinas-gimnasio"){ui.go("routines");ui.library="gym"}

 }
}
