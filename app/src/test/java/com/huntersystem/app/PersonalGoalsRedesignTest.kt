package com.huntersystem.app

import android.content.Context
import androidx.activity.ComponentActivity
import androidx.compose.ui.test.*
import androidx.compose.ui.semantics.ProgressBarRangeInfo
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.unit.dp
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.test.core.app.ApplicationProvider
import org.json.JSONArray
import org.junit.*
import org.junit.Assert.*
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.*

@RunWith(RobolectricTestRunner::class)
@Config(sdk=[35],qualifiers="w393dp-h851dp-mdpi")
@LooperMode(LooperMode.Mode.PAUSED)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
class PersonalGoalsRedesignTest {
 @get:Rule val compose=createAndroidComposeRule<ComponentActivity>()
 private lateinit var store:NativeStore
 private lateinit var ui:NativeUi
 private lateinit var context:Context

 @Before fun setup(){
  context=ApplicationProvider.getApplicationContext()
  context.filesDir.listFiles()?.filter{it.name.startsWith("hunter-system-native")}?.forEach{it.delete()}
  store=NativeStore(context)
  val profile=JSONArray(javaClass.classLoader!!.getResource("groups-golden.json")!!.readText())
   .objects()[7].o("p").copyJson().put("name","Cazador").put("animate",false)
   .put("goalGroup","build").put("finalGoal","Aumentar mi fuerza").put("finalTarget","strength")
   .put("weekFocus",arr(listOf("upper","upper","upper","lower","upper","core","upper")))
  store.saveProfile(profile)
  ui=NativeUi(store)
 }
 private fun showFromDashboard(){
  compose.mainClock.autoAdvance=true
  compose.setContent{HunterTheme(store){HunterRoot(ui)}}
  compose.waitForIdle()
  val goalsEntry=compose.onNodeWithTag("dashboard-personal-goals")
  goalsEntry.performScrollTo().assertIsDisplayed().assertHasClickAction()
  // Test the real right-hand CTA where the companion used to intercept the tap.
  // Unmerged text bounds ensure we tap the visible cue, not the safer card center.
  compose.onNodeWithText("VER TODAS",substring=true,useUnmergedTree=true)
   .assertIsDisplayed().performTouchInput{click(center)}
  compose.runOnIdle{assertEquals("objectives",ui.tab)}
  compose.onNodeWithText("OBJETIVOS PERSONALES").assertExists()
  compose.onNodeWithText("Mis metas").assertExists()
  compose.onAllNodesWithTag("personal-goal-summary").assertCountEquals(1)
  compose.onAllNodesWithTag("personal-goal-shield").assertCountEquals(1)
  compose.onAllNodesWithText("Tus objetivos").assertCountEquals(1)
  compose.onNodeWithText("Objetivos",substring=false).assertDoesNotExist()
  compose.onNodeWithText("Ver todos ↗").assertDoesNotExist()
  compose.onAllNodesWithTag("personal-goal-add").assertCountEquals(1)
 }
 private fun fixture(id:String,title:String,dates:List<String> = emptyList()) =
  obj("id" to id,"title" to title,"text" to title,"repeat" to "daily","horizon" to "long_term","dates" to arr(dates))

 @Test(timeout=120000) fun dashboardEntryCreatesMarksEditsAndDeletesWithoutLosingAnotherGoal(){
  val untouched=fixture("other","Conservar objetivo",listOf("2026-01-01")).put("targetDate","2030-12-31").put("horizon","dated")
  store.state.put("goals",arr(listOf(untouched)));store.save()
  val original=untouched.toString()
  showFromDashboard()
  compose.onNodeWithTag("personal-goal-add").performScrollTo().performClick()
  compose.onNodeWithText("Añadir objetivo",substring=false).assertExists()
  assertCompactGoalEditor("Guardar objetivo")
  compose.onNode(hasSetTextAction()).performTextInput("Leer veinte minutos")
  compose.onNodeWithText("Guardar objetivo").performScrollTo().performClick()
  lateinit var id:String
  compose.runOnIdle{
   assertTrue(ui.stack.isEmpty())
   val goals=store.state.a("goals").objects()
   assertEquals(2,goals.size)
   id=goals.first{it.s("title")=="Leer veinte minutos"}.s("id")
   assertTrue(id.isNotBlank())
   assertEquals("long_term",goals.first{it.s("id")==id}.s("horizon"))
  }
  compose.onAllNodesWithText("Leer veinte minutos").assertCountEquals(1)
  compose.onNodeWithTag("personal-goal-check:$id").performScrollTo().performClick().assertIsOn()
  compose.onNodeWithText("1 de 2 metas logradas").assertExists()
  compose.onNodeWithTag("personal-goal-progress").assert(SemanticsMatcher.expectValue(
   SemanticsProperties.ProgressBarRangeInfo,ProgressBarRangeInfo(.5f,0f..1f)))
  compose.runOnIdle{
   assertTrue(today() in store.state.a("goals").objects().first{it.s("id")==id}.a("dates").strings())
  }
  compose.onNodeWithTag("personal-goal-edit:$id").performScrollTo().performClick()
  compose.onNodeWithText("Editar objetivo",substring=false).assertExists()
  assertCompactGoalEditor("Eliminar objetivo")
  compose.onNode(hasSetTextAction()).performTextReplacement("Leer treinta minutos")
  compose.onNodeWithText("Guardar objetivo").performScrollTo().performClick()
  compose.onAllNodesWithText("Leer treinta minutos").assertCountEquals(1)
  compose.onNodeWithTag("personal-goal-check:$id").assertIsOn()
  compose.runOnIdle{
   val edited=store.state.a("goals").objects().first{it.s("id")==id}
   assertTrue(today() in edited.a("dates").strings())
   assertEquals("once",edited.s("repeat"))
   assertEquals(original,store.state.a("goals").objects().first{it.s("id")=="other"}.toString())
  }
  compose.onNodeWithTag("personal-goal-check:$id").performScrollTo().performClick().assertIsOff()
  compose.onNodeWithTag("personal-goal-edit:$id").performScrollTo().performClick()
  compose.onNodeWithText("Eliminar objetivo").performScrollTo().performClick()
  compose.onNodeWithText("¿Estás seguro?").assertExists()
  compose.runOnIdle{
   assertEquals("delete-goal",ui.stack.last().type)
   assertEquals(2,store.state.a("goals").length())
   // Cancellation returns to editor and must not mutate persisted goals.
   ui.back()
   assertEquals("goal-edit",ui.stack.last().type)
  }
  compose.onNodeWithText("Eliminar objetivo").performScrollTo().performClick()
  compose.onNodeWithText("Eliminar",substring=false).performScrollTo().performClick()
  compose.runOnIdle{
   assertTrue(ui.stack.isEmpty())
   assertEquals(1,store.state.a("goals").length())
   assertEquals(original,store.state.a("goals").objects().single().toString())
   val reopened=NativeStore(context)
   assertEquals(original,reopened.state.a("goals").objects().single().toString())
  }
  compose.onNodeWithText("Leer treinta minutos").assertDoesNotExist()
  compose.onNodeWithText("Conservar objetivo").assertExists()
 }

 @Test(timeout=60000)
 @Config(sdk=[35],qualifiers="w1280dp-h800dp-land-mdpi")
 fun tabletShowsEveryGoalOnceAndKeepsControlsReachable(){
  val goals=(1..7).map{fixture("tablet-$it","Objetivo de prueba $it")}
  store.state.put("goals",arr(goals));store.save()
  showFromDashboard()
  goals.forEach{goal->
   compose.onAllNodesWithTag("personal-goal:${goal.s("id")}").assertCountEquals(1)
   compose.onAllNodesWithText(goal.s("title"),substring=false).assertCountEquals(1)
   compose.onNodeWithTag("personal-goal-edit:${goal.s("id")}").performScrollTo().assertIsDisplayed().assertHasClickAction()
   compose.onNodeWithTag("personal-goal-check:${goal.s("id")}").performScrollTo().assertIsDisplayed().assertHasClickAction()
  }
  compose.onNodeWithTag("personal-goal-add").performScrollTo().assertIsDisplayed()
  compose.runOnIdle{assertEquals(7,store.state.a("goals").length())}
 }

 private fun assertCompactGoalEditor(lastAction:String){
  val frame=compose.onNodeWithTag("goal-edit-detail-frame",useUnmergedTree=true)
   .assertIsDisplayed().getUnclippedBoundsInRoot()
  val action=compose.onNodeWithText(lastAction).assertIsDisplayed().getUnclippedBoundsInRoot()
  assertTrue("El marco del editor no debe rellenar toda la pantalla: $frame",(frame.bottom-frame.top).value<780f)
  assertTrue("No debe haber un hueco vacío al final del editor",frame.bottom-action.bottom<64.dp)
 }

 @Test(timeout=60000)
 @Config(sdk=[35],qualifiers="w640dp-h360dp-land-mdpi")
 fun shortLandscapeEditorRetainsInlineChoiceAndReachableSave(){
  compose.setContent{HunterTheme(store){HunterRoot(ui)}}
  compose.runOnIdle{ui.go("objectives");ui.open("goal-edit")}
  compose.onNodeWithText("Añadir objetivo",substring=false).assertExists()
  compose.onNodeWithTag("goal-edit-detail-frame",useUnmergedTree=true)
   .assertIsDisplayed().getUnclippedBoundsInRoot().let{frame->
    assertTrue((frame.bottom-frame.top).value<=360f)
   }
  compose.onNode(hasSetTextAction()).performScrollTo().performTextInput("Prueba")
  compose.onNode(hasClickAction() and hasText("A largo plazo  ▾")).performScrollTo().performClick()
  compose.onNodeWithText("Con fecha objetivo",substring=false).assertExists()
  compose.onNodeWithText("A largo plazo",substring=false).performScrollTo().performClick()
  compose.onNodeWithText("Guardar objetivo").performScrollTo().assertIsDisplayed().performClick()
  compose.runOnIdle{
   assertTrue(ui.stack.isEmpty())
   assertEquals("Prueba",store.state.a("goals").objects().single().s("title"))
  }
 }

 @Test(timeout=60000) fun emptyStateShowsSingleCreateAction(){
  store.state.put("goals",JSONArray());store.save()
  showFromDashboard()
  compose.onNodeWithText("0 de 0 metas logradas").assertExists()
  compose.onNodeWithTag("personal-goal-progress").assert(SemanticsMatcher.expectValue(
   SemanticsProperties.ProgressBarRangeInfo,ProgressBarRangeInfo(0f,0f..1f)))
  compose.onNodeWithText("Crea una meta y márcala cuando la hayas terminado.").assertExists()
  compose.onNodeWithTag("personal-goal-add").performScrollTo().assertIsDisplayed()
  compose.runOnIdle{assertEquals(0,store.state.a("goals").length())}
 }
}


