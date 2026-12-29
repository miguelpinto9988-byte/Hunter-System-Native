package com.huntersystem.app
import androidx.activity.ComponentActivity
import androidx.compose.ui.test.*
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.graphics.asAndroidBitmap
import androidx.test.core.app.ApplicationProvider
import org.json.JSONObject
import org.json.JSONArray
import org.junit.*
import org.junit.Assert.assertTrue
import org.junit.Assert.assertFalse
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.*
import org.robolectric.shadows.ShadowDialog
import android.content.Context
import android.graphics.Bitmap
import java.io.File

@RunWith(RobolectricTestRunner::class)
@Config(sdk=[35],qualifiers="w393dp-h851dp-mdpi")
@LooperMode(LooperMode.Mode.PAUSED)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
class ComposeSmokeTest {
 @get:Rule val compose=createAndroidComposeRule<ComponentActivity>()
 lateinit var store:NativeStore
 lateinit var ui:NativeUi
 @Before fun setup(){val c=ApplicationProvider.getApplicationContext<Context>();c.filesDir.listFiles()?.filter{it.name.startsWith("hunter-system-native")}?.forEach{it.delete()};store=NativeStore(c);val profile=JSONArray(javaClass.classLoader!!.getResource("groups-golden.json")!!.readText()).objects()[7].o("p").copyJson().put("name","Cazador").put("animate",false).put("goalGroup","build").put("finalGoal","Aumentar mi fuerza").put("finalTarget","strength").put("weekFocus",arr(listOf("upper","upper","upper","lower","upper","core","upper")));store.saveProfile(profile);ui=NativeUi(store);compose.mainClock.autoAdvance=true;compose.setContent{HunterTheme(store){HunterRoot(ui)}};compose.mainClock.advanceTimeByFrame();compose.waitForIdle()}
 fun capture(name:String){compose.runOnIdle{val view=compose.activity.window.decorView;val image=Bitmap.createBitmap(view.width.coerceAtLeast(393),view.height.coerceAtLeast(851),Bitmap.Config.ARGB_8888);view.draw(android.graphics.Canvas(image));val qa=File("../qa");qa.mkdirs();File(qa,"native-$name.png").outputStream().use{image.compress(Bitmap.CompressFormat.PNG,100,it)}}}
 @Test(timeout=120000) fun sixScreensAndExerciseDialogRender(){
  for(tab in listOf("home","plan","routines","book","stats","profile")){
   compose.runOnIdle{ui.go(tab)};compose.waitForIdle();if(tab=="profile")assertProfileLoaded() else {
    compose.onAllNodesWithText("Hunter System", ignoreCase = true).onFirst().assertIsDisplayed()
    capture(tab)
   }
  }
  compose.runOnIdle{ui.open("exercise",obj("id" to "chair"))};compose.waitForIdle();compose.onAllNodesWithText("Sentadilla a silla").onFirst().assertExists();compose.onNodeWithText("Pausar demostración").assertExists();compose.runOnIdle{ui.back()};compose.waitForIdle()
 }
 @Test(timeout=60000) fun homeHasOneWeeklyCardAndRetainsBothDestinations() {
  compose.onAllNodesWithText("Tu progreso").assertCountEquals(1)
  compose.onNodeWithText("Progreso semanal").assertDoesNotExist()
  compose.onNodeWithText("Tus estadísticas").assertDoesNotExist()
  compose.onNodeWithText("Ver progreso").performScrollTo().performClick()
  compose.runOnIdle { Assert.assertEquals("stats",ui.tab) }
  compose.onNodeWithText("Ajustar próximas misiones").performScrollTo().performClick()
  compose.runOnIdle { Assert.assertEquals("review",ui.stack.last().type);ui.back() }
  compose.onNodeWithText("Estadísticas").performScrollTo().performClick()
  compose.runOnIdle { Assert.assertEquals("progress-stats",ui.stack.last().type) }
 }
 @Test(timeout=60000) fun catalogSearchOpensMatchingExercise() {
  compose.runOnIdle { ui.go("book") }
  val catalog = compose.onNodeWithTag("exerciseCatalog")
  catalog.performScrollToNode(hasSetTextAction())
  compose.onNode(hasSetTextAction()).performTextReplacement("Sentadilla a silla")
  val card = hasContentDescription("Abrir ejercicio: Sentadilla a silla")
  catalog.performScrollToNode(card)
  compose.onNode(card).performClick()
  compose.onNodeWithText("DEMOSTRACIÓN").assertExists()
  compose.onNodeWithText("Pausar demostración").assertExists()
 }
 @Test(timeout=60000) fun techniqueGuidesRenderWithAutoplay() {
  val cases=mapOf("bridge" to TechniqueDiagram.BRIDGE,"home-diamond23" to TechniqueDiagram.DIAMOND,
      "home-vup23-tempo23" to TechniqueDiagram.V_UP,"new46-reverseclam" to TechniqueDiagram.REVERSE_CLAM,
      "kickback" to TechniqueDiagram.KICKBACK)
  for((id,diagram) in cases){
   compose.runOnIdle { ui.open("exercise",obj("id" to id)) }
   compose.onNodeWithText("Pausar demostración").assertExists()
   val illustration=compose.onNodeWithContentDescription(diagram.title+". "+diagram.cue)
   illustration.performScrollTo().assertIsDisplayed()
   compose.runOnIdle {
    val view=checkNotNull(ShadowDialog.getLatestDialog()?.window?.decorView)
    val picture=Bitmap.createBitmap(view.width,view.height,Bitmap.Config.ARGB_8888)
    view.draw(android.graphics.Canvas(picture))
    val folder=File("../qa").apply { mkdirs() }
    File(folder,"tecnica-$id.png").outputStream().use { picture.compress(Bitmap.CompressFormat.PNG,100,it) }
   }
   compose.runOnIdle { ui.back() }
  }
 }
 @Test(timeout=60000) fun opensTheSingleActiveCatalog(){
  compose.runOnIdle { ui.go("book") }
  compose.onNodeWithText("Catálogo de ejercicios").assertExists()
  compose.onNodeWithText("${store.catalog.activeExercises.size} fichas").assertExists()
  Assert.assertTrue(store.catalog.activeExercises.none { it.id == "walk" || it.id == "jog_easy" })
  Assert.assertTrue(store.catalog.byId.getValue("walk").name.isNotBlank())
  val list = compose.onNodeWithTag("exerciseCatalog")
  list.performScrollToNode(hasSetTextAction())
  compose.onNode(hasSetTextAction()).performTextInput("Caminata continua en casa")
  list.performScrollToNode(hasText("0 ejercicios"))
  compose.onNodeWithText("0 ejercicios").assertExists()
  compose.onNodeWithText("Catálogo 2.000").assertDoesNotExist()
 }
 @Test(timeout=60000) fun firstLaunchProfileCanRender(){
  compose.runOnIdle{store.state.put("profile",JSONObject.NULL);store.save();ui.go("profile")};compose.waitForIdle()
  assertProfileLoaded()
  compose.onNodeWithContentDescription("Panel, seleccionada").assertDoesNotExist()
 }
 @Test(timeout=60000) fun avatarOpensIndependentEditorAndBackReturnsToPanel(){
  compose.onNodeWithContentDescription("Abrir perfil").performClick()
  compose.waitForIdle()
  assertProfileLoaded()
  compose.onNodeWithContentDescription("Panel, seleccionada").assertDoesNotExist()
  compose.runOnIdle { ui.closeProfile() }
  compose.waitForIdle()
  compose.onNodeWithText("Bienvenido, Cazador").assertExists()
 }
 private fun assertProfileLoaded() {
  compose.onNodeWithText("Identidad del cazador").assertIsDisplayed()
  compose.onNodeWithText("PASO 1 DE 4").assertIsDisplayed()
 }
 @Test(timeout=120000) fun profileTrainingMenusOpenScrollChooseAndClose() {
  compose.runOnIdle { store.state.put("profile", JSONObject.NULL); store.save(); ui.openProfile() }
  compose.onAllNodes(hasSetTextAction())[0].performTextReplacement("Prueba de menús")
  compose.onAllNodes(hasSetTextAction())[1].performTextReplacement("26")
  fun choose(title: String, id: String, label: String) {
   val picker=compose.onNodeWithTag("profile-picker:$title")
   val option=hasTestTag("profile-option:$title:$id") and hasAnyAncestor(hasTestTag("profile-field:$title"))
   picker.performScrollTo().performClick()
   compose.onNode(hasTestTag("profile-menu:$title") and hasAnyAncestor(hasTestTag("profile-field:$title")),useUnmergedTree=true).assertExists()
   compose.onAllNodes(isDialog()).assertCountEquals(0)
   compose.onNode(option,useUnmergedTree=true).assertExists()
   picker.performScrollTo().performClick()
   compose.onNodeWithTag("profile-menu:$title").assertDoesNotExist()
   picker.performScrollTo().performClick()
   compose.onNodeWithTag("profile-option:$title:$id").performScrollTo().performClick()
   compose.onNodeWithTag("profile-menu:$title").assertDoesNotExist()
   picker.assertTextContains(label)
   picker.performScrollTo().performClick()
   compose.onNodeWithTag("profile-option:$title:$id").performScrollTo().assertIsSelected()
   compose.onAllNodes(hasText(label) and hasAnyAncestor(hasTestTag("profile-field:$title")),
    useUnmergedTree=true).assertCountEquals(1)
   val arrow=compose.onNodeWithTag("profile-picker-indicator:$title",useUnmergedTree=true).getUnclippedBoundsInRoot()
   val mark=compose.onNode(hasTestTag("hunter-inline-option-indicator") and
    hasAnyAncestor(hasTestTag("profile-option:$title:$id")),useUnmergedTree=true).getUnclippedBoundsInRoot()
   val arrowCenter=(arrow.left+arrow.right)/2
   val markCenter=(mark.left+mark.right)/2
   assertTrue("Arrow and option marker must share the same horizontal center",
     kotlin.math.abs((arrowCenter-markCenter).value)<=1f)
   compose.runOnIdle { compose.activity.onBackPressedDispatcher.onBackPressed() }
   compose.onNodeWithTag("profile-menu:$title").assertDoesNotExist()
   picker.assertTextContains(label)
  }
  choose("Género","male","Masculino")
  choose("Género","female","Femenino")
  choose("Género","unspecified","No especificado")
  compose.onNodeWithText("SIGUIENTE").performClick()
  compose.onNodeWithText("Entrenamiento").assertIsDisplayed()
  choose("Objetivo principal","strength","Desarrollar fuerza funcional")
  compose.onNodeWithText("Misiones diarias").performScrollTo().performClick()
  choose("Cantidad de misiones","7","7 misiones")
  compose.onNodeWithText("Rutinas").performScrollTo().performClick()
  choose("Tiempo disponible","60","60 minutos")
  compose.onNodeWithText("Cantidad de ejercicios").assertDoesNotExist()
  choose("Descanso","90","90 segundos")
  choose("Organización","rounds","Por rondas")
  compose.onNodeWithTag("profile-gear:db").performScrollTo().assertIsDisplayed().performClick()
  compose.onNodeWithText("2 kg").performScrollTo().performClick()
  compose.onNodeWithText("4 kg").performScrollTo().performClick()
  compose.onNodeWithTag("profile-gear:gym").performScrollTo().performClick()
  compose.onNodeWithTag("profile-group:gym-basic").performScrollTo().performClick()
  compose.onNodeWithTag("profile-personalize-equipment").performScrollTo().performClick()
  compose.onNodeWithTag("profile-entry-home").performScrollTo().performClick()
  fun assertSectionNoArrow(tag:String,expanded:Boolean=false){
   val row=compose.onNodeWithTag(tag,useUnmergedTree=true).performScrollTo()
   row.assert(SemanticsMatcher.expectValue(androidx.compose.ui.semantics.SemanticsProperties.StateDescription,
    if(expanded)"Desplegado" else "Cerrado"))
   compose.onAllNodes((hasText("⌃") or hasText("⌄")) and hasAnyAncestor(hasTestTag(tag)),
    useUnmergedTree=true).assertCountEquals(0)
  }
  fun assertGroupNoArrow(id:String,expanded:Boolean=false)=
   assertSectionNoArrow("profile-group-open:$id",expanded)
  listOf("home","calisthenics","bands").forEach{assertGroupNoArrow(it)}
  assertSectionNoArrow("profile-equipment-additional")
  compose.onNodeWithTag("profile-detail-group:home").performScrollTo().performClick()
  compose.onNodeWithTag("profile-group-open:home").performScrollTo().performClick()
  assertGroupNoArrow("home",expanded=true)
  compose.onNodeWithTag("profile-item:mat").performScrollTo().assertIsOn()
  compose.onNodeWithTag("profile-item:wall").performScrollTo().performClick().assertIsOff()
  compose.onNodeWithTag("profile-equipment-additional").performScrollTo().performClick()
  assertSectionNoArrow("profile-equipment-additional",expanded=true)
  assertGroupNoArrow("other-db")
  assertGroupNoArrow("skills")
  compose.onNodeWithTag("profile-group-open:skills").performScrollTo().performClick()
  assertGroupNoArrow("skills",expanded=true)
  compose.onNodeWithTag("profile-item:cap_landing").performScrollTo().assertExists()
  compose.onNodeWithTag("profile-detail-done").assertIsDisplayed().performClick()
  compose.onNodeWithTag("profile-personalize-equipment").performScrollTo().performClick()
  compose.onNodeWithTag("profile-entry-gym").performScrollTo().performClick()
  listOf("gym-basic","gym-cardio","gym-special").forEach{assertGroupNoArrow(it)}
  assertSectionNoArrow("profile-equipment-additional")
  compose.onNodeWithTag("profile-equipment-additional").performScrollTo().performClick()
  assertSectionNoArrow("profile-equipment-additional",expanded=true)
  assertGroupNoArrow("other-gym")
  assertGroupNoArrow("skills")
  compose.onNodeWithTag("profile-group-open:gym-cardio").performScrollTo().performClick()
  assertGroupNoArrow("gym-cardio",expanded=true)
  compose.onNodeWithTag("profile-item:gym_bike").performScrollTo().assertExists()
  compose.onNodeWithTag("profile-group-open:gym-special").performScrollTo().performClick()
  assertGroupNoArrow("gym-special",expanded=true)
  val hexBarKey=if(store.catalog.originalEquipmentOptions.any{it.first=="trapbar"})"trapbar" else "trapbar4120"
  compose.onNodeWithTag("profile-item:$hexBarKey").performScrollTo().assertIsDisplayed().performClick().assertIsOn()
  compose.onAllNodesWithText("Barra hexagonal").assertCountEquals(1)
  compose.onNodeWithTag("profile-detail-done").assertIsDisplayed().performClick()
 }
 @Test(timeout=120000) fun composeProfileNavigatesAndRequiresConsent() {
  compose.runOnIdle { store.state.put("profile", JSONObject.NULL); store.save(); ui.openProfile() }
  capture("profile-01-identidad-claro")
  compose.onNodeWithText("SIGUIENTE").performClick()
  compose.onNodeWithText("Escribe tu nombre").assertExists()
  compose.onAllNodes(hasSetTextAction())[0].performTextReplacement("Auditoría Compose")
  compose.onAllNodes(hasSetTextAction())[1].performTextReplacement("14")
  compose.onNodeWithText("SIGUIENTE").performClick()
  capture("profile-02-entrenamiento-claro")
  compose.onNodeWithContentDescription("Lunes: Descanso").performScrollTo().performClick()
  compose.onNodeWithContentDescription("Lunes: Tren superior").assertExists()
  compose.onNodeWithText("Rutinas").performScrollTo().performClick()
  compose.onNodeWithText("Tiempo disponible", substring = true).assertExists()
  compose.onNodeWithText("Cantidad de misiones", substring = true).assertDoesNotExist()
  compose.onNodeWithTag("profile-gear:body").performScrollTo().assertIsDisplayed().assertIsOn()
  compose.onNodeWithTag("profile-personalize-equipment").performScrollTo().assertIsDisplayed()
  compose.onNodeWithText("Ver equipo").assertDoesNotExist()
  compose.onNodeWithText("SIGUIENTE").performClick()
  compose.onNodeWithText("Personalización").assertIsDisplayed()
  capture("profile-03-personalizacion-claro")
  val darkTheme = compose.onNodeWithText("Oscuro")
  darkTheme.performScrollTo().performClick()
  darkTheme.assertIsSelected()
  capture("profile-03-personalizacion-oscuro")
  compose.onNodeWithText("SIGUIENTE").performClick()
  capture("profile-04-activacion-oscuro")
  compose.onNodeWithText("ACTIVAR PERFIL").assertIsNotEnabled()
  compose.onNodeWithText("He revisado mi información y deseo activar mi perfil de cazador.").performScrollTo().performClick()
  compose.onNodeWithText("ACTIVAR PERFIL").performClick()
  compose.waitUntil(timeoutMillis=90000) { compose.onAllNodesWithText("SISTEMA ACTIVADO").fetchSemanticsNodes().isNotEmpty() }
  compose.onNodeWithText("SISTEMA ACTIVADO").performScrollTo().assertIsDisplayed()
  compose.onNodeWithText("ENTRAR AL SISTEMA").assertIsEnabled().performClick()
  compose.runOnIdle {
   Assert.assertEquals("Auditoría Compose", store.profile!!.s("name"))
   Assert.assertEquals("dark", store.profile!!.s("theme"))
   Assert.assertEquals("routines", store.profile!!.s("trainingMode"))
   Assert.assertEquals(0, store.profile!!.a("weeklyCategories").getInt(0))
  }
 }
 @Test(timeout=120000) fun fourStepProfileActivatesAndConnectsThePlanner(){
  compose.runOnIdle {
   store.state.put("profile",JSONObject.NULL)
   store.save()
   ui.go("profile")
   val registration=ProfileRegistration(ui)
   val input=registration.initialData()
   input.o("fields").put("name","Alex").put("age","14").put("difficulty","intermediate")
    .put("companionCharacter","tusk").put("finalGoal","Caminar\nMejorar mi equilibrio")
   input.put("week",arr(listOf(0,5,5,5,5,5,5)))
   Assert.assertThrows(IllegalArgumentException::class.java){registration.submit(input)}
   Assert.assertNull(store.profile)
   registration.submit(input.put("confirmed",true))
   val saved=store.profile!!
   Assert.assertEquals("intermediate",saved.s("difficulty"))
   Assert.assertEquals("light",saved.s("theme"))
   Assert.assertEquals("tusk",companionKey(saved))
   Assert.assertEquals("Caminar\nMejorar mi equilibrio",saved.s("custom_goal"))
   Assert.assertTrue(saved.isNull("height"))
   Assert.assertTrue(store.rules.gate(saved).ok)
   Assert.assertEquals(listOf(0,5,5,5,5,5,5),MonarchProfileAdapter.from(store)!!.weekly)
   Assert.assertEquals("intermediate",store.state.o("monarcaPlanningV2").s("experience"))
   ui.profileSaved()
  }
  compose.onNodeWithText("Bienvenido, Alex").assertExists()
 }
 @Test(timeout=120000) fun missionScreenShowsExactMainCountAndEveryRow() {
  compose.runOnIdle{ui.go("plan")}
  for(count in 5..7){
   val day=compose.runOnIdle{
    store.saveProfile(store.profile!!.copyJson().put("trainingMode","challenges").put("minutes",30)
     .put("dailyMissions",count).put("routineExerciseCount",2).put("weeklyCategories",arr(List(7){0})))
    store.day(today())
   }
   val mainItems=day.a("items").objects().filterNot{it.b("cardioExtra")}
   org.junit.Assert.assertEquals(count, mainItems.size)
   compose.onNodeWithText("$count ejercicios principales",substring=true).assertDoesNotExist()
   compose.onNodeWithText("planificados",substring=true).assertDoesNotExist()
   mainItems.forEach{
    val name=store.catalog.byId.getValue(it.s("id")).name
    // Variant subtitles are visually separated, but the full catalogue name
    // must remain exposed on the tappable exercise-details row.
    compose.onNodeWithContentDescription("Ver ficha: $name").assertExists()
   }
  }
 }
 @Test(timeout=120000) fun generatedRoutineShowsAllAutomaticallyChosenRowsAndMeasuredTime() {
  compose.runOnIdle {
   store.saveProfile(store.profile!!.copyJson().put("minutes",10).put("routineExerciseCount",1).put("weeklyCategories",arr(List(7){0})))
   ui.go("routines")
   ui.library="offline"
  }
  val scroll=compose.onNodeWithTag("routineLibrary")
  compose.onNodeWithText("Cantidad de ejercicios").assertDoesNotExist()
  compose.onNodeWithText("GENERAR RUTINAS COMPATIBLES",substring=true).assertDoesNotExist()
  // The legacy fixture declares equipment=db but no actual load. Bodyweight
  // remains available and automatically selected; never invent a weight.
  scroll.performScrollToNode(hasText("Sin equipo"))
  compose.onNodeWithText("Sin equipo").assertIsSelected()
  compose.onNodeWithTag("routineLibrary").performScrollToNode(hasTestTag("routine-generate-action"))
  compose.onNodeWithTag("routine-generate-action").assertIsEnabled().performClick()
  compose.waitUntil(35000) { compose.runOnIdle{ui.generated["offline"]?.isNotEmpty()==true} }
  val routine=compose.runOnIdle{ui.generated.getValue("offline").first()}
  val position=routine.a("items").length()
  assertTrue(position in 1..10)
  assertTrue(store.planner.steps(routine,store.adjusted()).sumOf{it.i("seconds")} in 480..600)
  assertFalse(routine.has("evidenceRefs"))
  val inventory=routineExecutionProfile(store.adjusted(),routine)
  Assert.assertEquals("body",inventory.s("equipment"))
  assertFalse(inventory.b("dumbbellsAvailable"))
  // Compact results preview three movements. The full, exact generated
  // sequence must remain accessible from that result, including the last row.
  val entry="routine-result-open-${routine.s("id")}"
  scroll.performScrollToNode(hasTestTag(entry))
  compose.onNodeWithTag(entry).performClick()
  compose.runOnIdle{Assert.assertEquals(routine.s("id"),ui.stack.last().data.s("id"))}
  for((index,row) in routine.a("items").objects().withIndex()){
   val name=store.catalog.byId.getValue(row.s("id")).name
   compose.onNodeWithTag("routine-exercise-view-$index").performScrollTo().assertExists()
   compose.onAllNodesWithContentDescription("Ver ficha: $name").onFirst().assertExists()
  }
 }
 @Test(timeout=90000) fun advancedProfilePlansStrengthOnExplicitGeneration(){
  compose.runOnIdle {
   store.saveProfile(store.profile!!.copyJson().put("difficulty","advanced")
    .put("weeklyCategories",arr(List(7){0})).put("minutes",20)
    .put("bodyAvailable",true).put("intensityPreference","moderada"))
   ui.go("routines")
   ui.library="offline"
  }
  compose.onNodeWithTag("routineLibrary").performScrollToNode(hasTestTag("routine-generate-action"))
  compose.onNodeWithTag("routine-generate-action").assertIsEnabled().performClick()
  compose.waitUntil(30000){compose.runOnIdle{ui.generated["offline"]?.isNotEmpty()==true}}
  compose.runOnIdle {
   val plan=ui.generated.getValue("offline").first()
   check(plan.i("requestedLevel")==2 && plan.s("name").contains("Avanzado"))
   check(plan.a("items").objects().isNotEmpty())
  }
 }
 @Test(timeout=90000) fun searchingAndGeneratingKeepIndependentFiltersAndResults(){
  compose.runOnIdle{
   store.saveProfile(store.profile!!.copyJson().put("weeklyCategories",arr(List(7){0})).put("minutes",10))
   ui.go("routines");ui.library="offline"
  }
  val scroll=compose.onNodeWithTag("routineLibrary")
  fun expose(label:String,substring:Boolean=false){
   scroll.performScrollToNode(hasText(label,substring=substring))
  }
  compose.onNodeWithText("Buscar").performClick()
  scroll.performScrollToNode(hasTestTag("routineSearch"))
  compose.onNode(hasSetTextAction()).performTextInput("zz-busqueda-independiente-zz")
  compose.onNodeWithText("0 rutinas encontradas").assertExists()
  compose.onNodeWithText("Generar").performClick()
  compose.onNodeWithText("Encuentra tu sesión").assertDoesNotExist()
  compose.onNodeWithText("GENERAR RUTINAS COMPATIBLES",substring=true).assertDoesNotExist()
  compose.onNodeWithTag("routineLibrary").performScrollToNode(hasTestTag("routine-generate-action"))
  compose.onNodeWithTag("routine-generate-action").assertIsEnabled().performClick()
  compose.waitUntil(65000){
   compose.onAllNodesWithText("Generar rutinas").fetchSemanticsNodes().isNotEmpty()
  }
  compose.runOnIdle { assertTrue(ui.generated["offline"]?.isNotEmpty()==true) }
  val generated=compose.runOnIdle{ui.generated.getValue("offline").first().copyJson()}
  val generatedName=generated.s("name")
  val generatedEntry="routine-result-open-${generated.s("id")}"
  scroll.performScrollToNode(hasTestTag(generatedEntry))
  compose.onNodeWithTag(generatedEntry).assertExists()
  compose.onNodeWithText("Buscar").performClick()
  scroll.performScrollToNode(hasTestTag("routineSearch"))
  compose.onNode(hasSetTextAction()).assertTextContains("zz-busqueda-independiente-zz")
  compose.onNodeWithText("0 rutinas encontradas").assertExists()
  compose.onAllNodesWithText(generatedName).assertCountEquals(0)
  compose.onNodeWithTag(generatedEntry).assertDoesNotExist()
  compose.onNodeWithText("Generar").performClick()
  scroll.performScrollToNode(hasTestTag(generatedEntry))
  compose.onNodeWithTag(generatedEntry).assertExists()
  // Several genuine alternatives may share a descriptive name. Preserve
  // the specific generated ID and prescription instead of assuming a unique title.
  compose.runOnIdle {
   val restored=ui.generated.getValue("offline").first{it.s("id")==generated.s("id")}
   Assert.assertEquals(generated.a("items").toString(),restored.a("items").toString())
  }
  expose("Superior")
  compose.onNodeWithText("Superior").assertExists()
  compose.onNodeWithText("Tren superior  ▾").assertDoesNotExist()
 }
 @Test(timeout=90000) fun generatedRoutineAssignmentPreservesDisplayedItems(){
  // El diseño Monarca 42 cambió la selección visual; ejercitamos el generador real y la asignación.
  lateinit var displayed:JSONObject
  compose.runOnIdle {
    ui.go("routines");ui.library="offline"
    val p=store.adjusted()
    val options=(0..1).mapNotNull{variant->
      store.planner.generateRoutine("offline","upper",level(store.profile!!),variant,
        "short",++ui.serial,p,store.logs.copyJson())
    }
    org.junit.Assert.assertTrue("Debe generarse al menos una rutina compatible",options.isNotEmpty())
    ui.generated["offline"]=options
    displayed=options.first()
  }
  compose.waitForIdle()
  compose.onNodeWithText("Biblioteca de rutinas").assertExists()
  compose.runOnIdle { store.assign(displayed,today()) }
  compose.waitForIdle()
  org.junit.Assert.assertEquals(displayed.a("items").toString(),store.day(today()).a("items").toString())
  org.junit.Assert.assertEquals(displayed.s("name"),store.day(today()).s("title"))
 }

}

