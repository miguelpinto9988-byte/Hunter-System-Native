package com.huntersystem.app

import android.content.Context
import android.content.ContextWrapper
import androidx.activity.ComponentActivity
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import androidx.compose.ui.test.*
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.test.core.app.ApplicationProvider
import java.io.File
import java.time.LocalDate
import java.util.UUID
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
@Config(sdk=[35], qualifiers="w393dp-h851dp-mdpi")
@LooperMode(LooperMode.Mode.PAUSED)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
class RoutineLibraryRedesignTest {
    @get:Rule val compose=createAndroidComposeRule<ComponentActivity>()

    private fun store(blockGeneration:Boolean):NativeStore {
        val ctx=ApplicationProvider.getApplicationContext<Context>()
        val folder=File(ctx.cacheDir,"library-redesign-"+UUID.randomUUID()).apply{mkdirs()}
        return NativeStore(object:ContextWrapper(ctx){override fun getFilesDir()=folder}).apply{
            val fixture=JSONArray(javaClass.classLoader!!.getResource("groups-golden.json")!!.readText()).objects()[7].o("p").copyJson()
            fixture.put("name","QA Biblioteca").put("animate",false)
                .put("difficulty","advanced").put("experience","advanced")
                .put("equipment","body").put("bodyAvailable",true).put("dumbbellsAvailable",false)
                .put("dumbbellWeightsKg",arr(emptyList<Double>())).put("gymEquipment23",arr(emptyList<String>()))
                .put("health",obj("pain" to if(blockGeneration)"strong" else "none","acute" to blockGeneration))
                .put("limits",false).put("restrictions",obj()).put("injuries",arr(emptyList<Any>()))
            state.put("profile",fixture)
        }
    }
    private fun open(store:NativeStore, gym:Boolean=false):NativeUi{
        val ui=NativeUi(store)
        compose.setContent{HunterTheme(store){HunterRoot(ui)}}
        compose.runOnIdle{ui.go("routines")}
        compose.onNodeWithTag(if(gym)"routine-entry-Modo gimnasio" else "routine-entry-Biblioteca Hunter")
            .performScrollTo().performClick()
        return ui
    }
    private fun list()=compose.onNodeWithTag("routineLibrary")
    private fun choice(text:String)=compose.onNodeWithText(text)
    private fun generate():SemanticsNodeInteraction {
        list().performScrollToNode(hasTestTag("routine-generate-action"))
        return compose.onNodeWithTag("routine-generate-action")
    }
    private fun choose(text:String):SemanticsNodeInteraction {
        if(text.matches(Regex("\\d+ min"))){
            list().performScrollToNode(hasText("Tiempo disponible"))
            return choice(text).performScrollTo().assertIsDisplayed().performClick().assertIsSelected()
        }
        list().performScrollToNode(hasText(text))
        return choice(text).performClick().assertIsSelected()
    }
    private fun routine(id:String, name:String, exercise:String, gym:Boolean=false)=obj(
        "id" to id,"name" to name,"level" to 2,"category" to "Fuerza",
        "gymOnly23" to gym,"minutes" to 15,
        "items" to arr(listOf(obj("id" to exercise,"sets" to 1,"target" to 8,"unit" to "reps")))
    )

    @Test(timeout=120000)
    fun actualBasicBodyweightAge14GeneratorShowsRealRoutine() {
        val s=store(false)
        s.profile!!.apply {
            put("age",14);put("weight",77);put("difficulty","basic");put("experience","beginner")
            put("minutes",30);put("trainingMode","routines")
            put("weeklyCategories",arr(List(7){5}));put("weekPlan",arr(List(7){"rest"}))
            put("materials46",arr(emptyList<String>()));put("capabilities46",arr(emptyList<String>()));put("optionalFiltersEnabled",false)
            put("intensityPreference","baja")
        }
        val before=s.profile!!.toString()
        val ui=open(s)
        choose("Superior")
        choose("Básico")
        choose("30 min")
        compose.runOnIdle{assertTrue(ui.generated["offline"].isNullOrEmpty())}
        generate().assertIsEnabled().performClick()
        // The former UI tests intentionally blocked the real generator. This
        // one waits for a verified actual result instead of injecting a fake.
        compose.waitUntil(timeoutMillis=40_000) { !ui.generated["offline"].isNullOrEmpty() }
        compose.runOnIdle {
            val routine=ui.generated.getValue("offline").first()
            val profile=routineExecutionProfile(s.adjusted(),routine)
            val ids=routine.a("items").objects().map{it.s("id")}
            assertTrue(ids.size in 1..10 && ids.distinct().size==ids.size)
            assertTrue(ids.all { id -> s.catalog.classification(id)?.category ==
                com.huntersystem.app.planning.Category.UPPER })
            assertTrue(s.planner.steps(routine,profile).sumOf{it.i("seconds")} in 1..1800)
            assertEquals(30,routine.i("availableMinutes"))
            assertEquals(before,s.profile!!.toString())
        }
        list().performScrollToNode(hasText("Rutinas sugeridas"))
        choice("Rutinas sugeridas").assertIsDisplayed()
    }

    @Test(timeout=120000)
    fun gymDrawerCollapsesAndFiveIndependentSelectionsSurviveAndGenerate() {
        val s=store(false)
        s.profile!!.apply {
            put("age",28);put("difficulty","basic");put("experience","beginner")
            put("minutes",15);put("materials46",arr(emptyList<String>()))
            put("optionalFiltersEnabled",false)
        }
        val before=s.profile!!.toString()
        val ui=open(s,true)
        choose("Superior")
        choose("Básico")
        choose("15 min")
        val header="Selecciona el equipo disponible"
        list().performScrollToNode(hasText(header))
        choice("Confirmar equipo de hoy").assertDoesNotExist()
        choice(header).performClick()
        val keys=listOf("cable","machine","bench","barbell","smith")
        for(key in keys) {
            val label=gymOptions.first{it.first==key}.second
            list().performScrollToNode(hasContentDescription(label))
            compose.onNodeWithContentDescription(label).assertIsOff().performClick().assertIsOn()
        }
        for(key in keys) {
            val label=gymOptions.first{it.first==key}.second
            list().performScrollToNode(hasContentDescription(label))
            compose.onNodeWithContentDescription(label).assertIsOn()
        }
        list().performScrollToNode(hasText(header));choice(header).performClick()
        val selected="Equipo seleccionado · 5 opciones"
        choice("Confirmar equipo de hoy").assertDoesNotExist()
        compose.runOnIdle{assertTrue(ui.generated["gym"].isNullOrEmpty())}
        choice(selected).performClick()
        for(key in keys) {
            val label=gymOptions.first{it.first==key}.second
            list().performScrollToNode(hasContentDescription(label))
            compose.onNodeWithContentDescription(label).assertIsOn()
        }
        list().performScrollToNode(hasText(header));choice(header).performClick()
        choice(selected).assertExists()
        compose.runOnIdle{assertTrue(ui.generated["gym"].isNullOrEmpty())}
        generate().assertIsEnabled().performClick()
        compose.waitUntil(timeoutMillis=40_000){!ui.generated["gym"].isNullOrEmpty()}
        compose.runOnIdle {
            val routine=ui.generated.getValue("gym").first()
            val profile=routineExecutionProfile(s.adjusted(),routine)
            assertEquals(keys.toSet(),profile.a("gymEquipment23").strings().toSet())
            assertTrue(routine.a("items").objects().any{row->s.catalog.byId.getValue(row.s("id")).gym})
            assertTrue(s.planner.steps(routine,profile).sumOf{it.i("seconds")} in 1..900)
            assertEquals(before,s.profile!!.toString())
        }
    }

    @Test(timeout=120000)
    fun gymCableLowerIntermediateThirtyMinutesRequiresOneExplicitTap() {
        val s=store(false)
        s.profile!!.apply {
            put("age",28);put("difficulty","intermediate");put("experience","intermediate")
            put("minutes",30);put("materials46",arr(emptyList<String>()))
            put("optionalFiltersEnabled",false)
        }
        val before=s.profile!!.toString()
        val ui=open(s,true)
        choose("Inferior");choose("Intermedio");choose("30 min")
        val header="Selecciona el equipo disponible"
        list().performScrollToNode(hasText(header));choice(header).performClick()
        val cable=gymOptions.first{it.first=="cable"}.second
        list().performScrollToNode(hasContentDescription(cable))
        compose.onNodeWithContentDescription(cable).assertIsOff().performClick().assertIsOn()
        list().performScrollToNode(hasText(header));choice(header).performClick()
        compose.runOnIdle{assertTrue(ui.generated["gym"].isNullOrEmpty())}
        generate().assertIsEnabled().performClick()
        compose.waitUntil(45000){!ui.generated["gym"].isNullOrEmpty()}
        compose.runOnIdle{
            for(r in ui.generated.getValue("gym")){
                assertEquals(30,r.i("availableMinutes"))
                assertEquals(1,r.i("requestedLevel"))
                val p=routineExecutionProfile(s.adjusted(),r)
                assertEquals(setOf("cable"),p.a("gymEquipment23").strings().toSet())
                assertTrue(s.planner.steps(r,p).sumOf{it.i("seconds")} in 1..1800)
            }
            assertEquals(before,s.profile!!.toString())
        }
        choose("20 min")
        compose.runOnIdle{assertTrue(ui.generated["gym"].isNullOrEmpty())}
        generate().assertIsEnabled()
        choose("30 min")
        compose.runOnIdle{assertTrue(ui.generated["gym"].isNullOrEmpty())}
        generate().assertIsEnabled()
    }

    @Test(timeout=120000)
    fun directGeneratorSelectionsAndSessionWeightsLeaveSavedProfileUntouched() {
        // Deliberate contraindication keeps the generator idle while testing UI transitions.
        val s=store(true)
        val before=s.profile!!.toString()
        val ui=open(s)
        choose("Superior")
        choose("Inferior")
        choice("Superior").assertIsNotSelected()
        choose("Central")
        choose("Cardio")
        choose("Movilidad")
        choose("Intermedio")
        choose("45 min")
        compose.onNodeWithText("Cantidad de ejercicios").assertDoesNotExist()
        list().performScrollToNode(hasTestTag("routine-custom-time"))
        compose.onNodeWithTag("routine-custom-time").assertTextContains("Personalizar")
            .assert(hasContentDescription("Personalizar tiempo")).performClick()
        list().performScrollToNode(hasSetTextAction())
        compose.onNode(hasSetTextAction()).performTextReplacement("37")
        choice("Aplicar tiempo").performScrollTo().performClick()
        choose("37 min")
        choose("Mancuernas")
        list().performScrollToNode(hasSetTextAction())
        compose.onNode(hasSetTextAction()).performTextReplacement("5, 8")
        choice("Confirmar pesos").performScrollTo().performClick()
        list().performScrollToNode(hasText("Pesos: 5.0, 8.0 kg por mancuerna"))
        choose("Sin equipo")
        compose.onNodeWithText("Confirmar pesos").assertDoesNotExist()
        compose.runOnIdle {
            assertEquals(before,s.profile!!.toString())
            assertEquals("offline",ui.library)
            assertTrue(ui.generated["offline"].isNullOrEmpty())
        }
    }

    @Test(timeout=120000)
    fun gymRequiresExplicitAvailableEquipmentAndDoesNotRewriteProfile() {
        val s=store(true)
        val before=s.profile!!.toString()
        val ui=open(s,true)
        choose("Inferior")
        choose("Avanzado")
        choose("20 min")
        compose.onNodeWithText("Cantidad de ejercicios").assertDoesNotExist()
        list().performScrollToNode(hasText("Selecciona el equipo disponible"))
        choice("Confirmar equipo de hoy").assertDoesNotExist()
        choice("Selecciona el equipo disponible").performClick()
        generate().assertIsNotEnabled()
        choice("Confirmar equipo de hoy").assertDoesNotExist()
        list().performScrollToNode(hasText("Selecciona el equipo disponible"))
        choice("Selecciona el equipo disponible").performClick()
        choice("Confirmar equipo de hoy").assertDoesNotExist()
        compose.onNodeWithText("Equipo pendiente de confirmar",substring=true).assertDoesNotExist()
        compose.onNodeWithText("Confirma qué equipo tienes hoy",substring=true).assertDoesNotExist()
        choice("Selecciona el equipo disponible").performClick()
        val labels=gymOptions.filter{it.first in setOf("bench","machine")}.map{it.second}
        assertEquals(2,labels.size)
        labels.forEach{label->
            list().performScrollToNode(hasContentDescription(label))
            compose.onNodeWithContentDescription(label).assertIsOff().performClick().assertIsOn()
        }
        list().performScrollToNode(hasText("Selecciona el equipo disponible"))
        choice("Selecciona el equipo disponible").performClick()
        choice("Confirmar equipo de hoy").assertDoesNotExist()
        choice("Equipo seleccionado · 2 opciones").performClick()
        labels.forEach{label->
            list().performScrollToNode(hasContentDescription(label))
            compose.onNodeWithContentDescription(label).assertIsOn()
        }
        compose.runOnIdle{assertTrue(ui.generated["gym"].isNullOrEmpty())}
        list().performScrollToNode(hasText("Selecciona el equipo disponible"))
        choice("Selecciona el equipo disponible").performClick()
        generate().assertIsEnabled().performClick()
        list().performScrollToNode(hasText("Equipo seleccionado · 2 opciones"))
        choice("Confirmar equipo de hoy").assertDoesNotExist()
        compose.onNodeWithText("Equipo pendiente de confirmar",substring=true).assertDoesNotExist()
        compose.runOnIdle {
            assertEquals(before,s.profile!!.toString())
            assertEquals("gym",ui.library)
        }
    }

    @Test(timeout=120000)
    fun searchIncludesOtherEquipmentAndPencilOnlyFiltersCatalog() {
        val s=store(true)
        val body=routine("qa-library-body","QA catálogo corporal","pushup")
        val weighted=routine("qa-library-db","QA catálogo mancuerna","goblet-15-19")
        assertNotNull(s.catalog.classification(body.a("items").getJSONObject(0).s("id")))
        assertNotNull(s.catalog.classification(weighted.a("items").getJSONObject(0).s("id")))
        s.state.put("customRoutines",arr(listOf(body,weighted)))
        val before=s.profile!!.toString()
        open(s)
        choice("Buscar").performClick()
        list().performScrollToNode(hasTestTag("routineSearch"))
        compose.onNodeWithTag("routineSearch").performTextReplacement("QA catálogo")
        choose("Avanzado")
        list().performScrollToNode(hasText("2 rutinas encontradas"))
        list().performScrollToNode(hasText("QA catálogo mancuerna"))
        list().performScrollToNode(hasContentDescription("Editar filtro de equipo"))
        compose.onNodeWithContentDescription("Editar filtro de equipo").performClick()
        list().performScrollToNode(hasText("Mancuernas"))
        choice("Mancuernas").performClick()
        list().performScrollToNode(hasText("1 rutinas encontradas"))
        list().performScrollToNode(hasText("QA catálogo mancuerna"))
        list().performScrollToNode(hasContentDescription("Editar filtro de equipo"))
        compose.onNodeWithContentDescription("Editar filtro de equipo").performClick()
        list().performScrollToNode(hasText("Peso corporal"))
        choice("Peso corporal").performClick()
        list().performScrollToNode(hasText("1 rutinas encontradas"))
        list().performScrollToNode(hasText("QA catálogo corporal"))
        compose.runOnIdle{assertEquals(before,s.profile!!.toString())}
    }

    @Test(timeout=120000)
    fun catalogCardFilterAndDetailUseMeasuredPrescriptionNotHistoricalMetadata() {
        // The exact routine seen on device has 32 min in the historical catalog.
        // Duration should be derived from current guided steps, even if health
        // makes execution unavailable, and the library must still be browseable.
        val s=store(true)
        val r=s.catalog.trainingRoutines.first{it.s("id")=="own18-legs-0-brief-body"}
        assertEquals(32,r.i("minutes"))
        val before=r.toString()
        val expected=s.planner.minutes(r,s.adjusted())
        assertNotEquals(r.i("minutes"),expected)
        assertEquals(expected,routineDisplayMinutes(s,r,s.adjusted()))
        open(s)
        choice("Buscar").performClick()
        list().performScrollToNode(hasTestTag("routineSearch"))
        compose.onNodeWithTag("routineSearch").performTextReplacement(r.s("name"))
        choose("Básico")
        val metric="routine-result-minutes-${r.s("id")}"
        list().performScrollToNode(hasTestTag(metric))
        compose.onNodeWithTag(metric).assertTextContains("$expected min")
        // Historical >30-minute duration must not match a shorter real guide.
        val categorySelector=hasText("Todas  ▾")
        list().performScrollToNode(categorySelector)
        compose.onAllNodes(categorySelector).onLast().performScrollTo().performClick()
        val inlineMenu=hasTestTag("hunter-inline-options")
        fun durationOption(text:String)=compose.onNode(hasText(text) and hasAnyAncestor(inlineMenu) and hasClickAction())
        compose.onAllNodes(inlineMenu).assertCountEquals(1)
        compose.onAllNodes(isPopup()).assertCountEquals(0)
        if(expected<=30){
            durationOption("Más de 30").performScrollTo().performClick()
            list().performScrollToNode(hasText("0 rutinas encontradas"))
            list().performScrollToNode(hasText("Más de 30  ▾"))
            compose.onNodeWithText("Más de 30  ▾").performClick()
            durationOption("Todas").performScrollTo().performClick()
        }else{
            durationOption("Todas").performScrollTo().performClick()
        }
        val entry="routine-result-open-${r.s("id")}"
        list().performScrollToNode(hasTestTag(entry))
        compose.onNodeWithTag(entry).performClick()
        compose.onNodeWithTag("routine-detail-minutes").assertTextContains("≈ $expected min · ", substring=true)
        assertEquals(before,r.toString())
    }

    // The companion floats over the original, full-size scroll viewport.
    // In particular, there is no fixed footer band or landscape rail.
    private fun assertFloatingCompanion():SemanticsNodeInteraction {
        val guideMatcher=hasContentDescription("Abrir guía de",substring=true)
        compose.onAllNodes(guideMatcher).assertCountEquals(1)
        val guide=compose.onNode(guideMatcher).assertIsDisplayed()
        val surface=compose.onNodeWithTag("floating-companion-surface").fetchSemanticsNode().boundsInRoot
        val content=compose.onNodeWithTag("floating-companion-content").fetchSemanticsNode().boundsInRoot
        val avatar=guide.fetchSemanticsNode().boundsInRoot
        assertEquals("Route must retain all available width",surface.width,content.width,.5f)
        assertEquals("Route must retain all available height",surface.height,content.height,.5f)
        assertTrue("Native guide should float inside the lower-right part of the route",
            avatar.right<=content.right+.5f && avatar.bottom<=content.bottom+.5f &&
                avatar.left>=content.left+content.width*.50f &&
                avatar.width<content.width*.35f)
        return guide
    }

    @Test(timeout=120000)
    fun realTapOnAnOverlappingControlTakesPriorityOverFloatingCompanion() {
        val s=store(true)
        val ui=NativeUi(s)
        var underlyingHits=0
        compose.setContent {
            HunterTheme(s) {
                Box(Modifier.fillMaxSize()) {
                    // A real lower sibling button overlaps the bottom of the
                    // full-size character, as the mission checkbox can.
                    Box(Modifier.align(Alignment.BottomEnd).size(140.dp,48.dp)
                        .testTag("under-avatar").clickable{underlyingHits++})
                    MonarchFloatingCompanion(ui,Modifier.align(Alignment.BottomEnd))
                }
            }
        }
        val avatar=compose.onNodeWithContentDescription("Abrir guía de",substring=true).assertIsDisplayed()
        val button=compose.onNodeWithTag("under-avatar").assertIsDisplayed()
        val avatarBounds=avatar.fetchSemanticsNode().boundsInRoot
        val buttonBounds=button.fetchSemanticsNode().boundsInRoot
        assertTrue("The tested physical button center must really be beneath the avatar",
            avatarBounds.contains(buttonBounds.center))
        button.performTouchInput{click(center)}
        compose.runOnIdle{
            assertEquals(1,underlyingHits)
            assertTrue("Covered button tap must not open coach",ui.stack.isEmpty())
        }
        avatar.performTouchInput {
            swipe(start=Offset(width*.5f,height*.42f),end=Offset(width*.5f,height*.08f),durationMillis=200)
        }
        compose.runOnIdle{assertTrue("A drag is not a companion tap",ui.stack.isEmpty())}
        // Upper portion has no control behind it: a physical tap must still open Igris.
        avatar.performTouchInput{click(Offset(width*.5f,height*.20f))}
        compose.runOnIdle{
            assertEquals(1,underlyingHits)
            assertEquals("coach",ui.stack.last().type)
        }
    }

    @Test(timeout=120000)
    fun libraryCompanionFloatsWithoutShrinkingEitherLibrary() {
        val s=store(true)
        val ui=open(s)
        val offlineBounds=assertFloatingCompanion().fetchSemanticsNode().boundsInRoot
        list().performScrollToNode(hasTestTag("routine-custom-time"))
        compose.onNodeWithTag("routine-custom-time").assertExists().performClick()
        compose.onNodeWithText("Aplicar tiempo").performScrollTo().assertIsDisplayed()
        assertFloatingCompanion()
        choice("Buscar").performClick()
        list().performScrollToNode(hasContentDescription("Editar filtro de equipo"))
        assertFloatingCompanion()
        compose.onNodeWithContentDescription("Volver al centro").performClick()
        val centerBounds=compose.onNodeWithContentDescription("Abrir guía de",substring=true)
            .assertIsDisplayed().fetchSemanticsNode().boundsInRoot
        assertEquals(centerBounds.width,offlineBounds.width,.5f)
        assertEquals(centerBounds.height,offlineBounds.height,.5f)
        compose.onNodeWithTag("routine-entry-Modo gimnasio").performScrollTo().performClick()
        val gymBounds=assertFloatingCompanion().fetchSemanticsNode().boundsInRoot
        assertEquals(centerBounds.width,gymBounds.width,.5f)
        assertEquals(centerBounds.height,gymBounds.height,.5f)
        list().performScrollToNode(hasText("Selecciona el equipo disponible"))
        choice("Confirmar equipo de hoy").assertDoesNotExist()
        choice("Selecciona el equipo disponible").performClick()
        generate().assertIsNotEnabled()
        choice("Confirmar equipo de hoy").assertDoesNotExist()
        // Scroll the final controls above the avatar so the guide's own
        // physical touch has no competing control beneath it.
        list().performScrollToIndex(1)
        list().performTouchInput{swipeUp()}
        assertFloatingCompanion().performTouchInput{click()}
        compose.runOnIdle{
            assertEquals("gym",ui.library)
            assertEquals("coach",ui.stack.last().type)
        }
        compose.onNodeWithTag("routine-library-companion").assertDoesNotExist()
        compose.onNodeWithTag("safe-companion-dock").assertDoesNotExist()
    }

    @Test(timeout=120000)
    fun missionCompanionStaysVisibleWhileScrollingAndOpensTheGuide() {
        val s=store(true)
        val ui=NativeUi(s)
        compose.setContent{HunterTheme(s){HunterRoot(ui)}}
        compose.runOnIdle{ui.go("home")}
        val panelBounds=compose.onNodeWithContentDescription("Abrir guía de",substring=true)
            .assertIsDisplayed().fetchSemanticsNode().boundsInRoot
        compose.runOnIdle{ui.go("plan")}
        val missionBounds=assertFloatingCompanion().fetchSemanticsNode().boundsInRoot
        assertEquals(panelBounds.width,missionBounds.width,.5f)
        assertEquals(panelBounds.height,missionBounds.height,.5f)
        compose.onNodeWithText("Consultar acompañante").performScrollTo().assertIsDisplayed()
        compose.onNodeWithText("Ajustar plan en perfil").performScrollTo().assertIsDisplayed()
        compose.onNodeWithTag("floating-companion-content").performTouchInput{swipeUp()}
        assertFloatingCompanion().performTouchInput{click()}
        compose.runOnIdle{assertEquals("coach",ui.stack.last().type)}
    }

    @Test(timeout=120000)
    @Config(qualifiers="w851dp-h393dp-mdpi")
    fun landscapeCompanionFloatsWithoutTakingSideSpace() {
        val s=store(true)
        open(s)
        assertFloatingCompanion()
        list().performScrollToNode(hasTestTag("routine-custom-time"))
        compose.onNodeWithTag("routine-custom-time").assertIsDisplayed()
        assertFloatingCompanion()
    }

    @Test fun routineDurationPresetsRemainAscendingIncludingCustomTime() {
        assertEquals(listOf(10,15,20,30,45,60),routineOrderedTimeOptions(30))
        assertEquals(listOf(10,15,20,30,37,45,60),routineOrderedTimeOptions(37))
        assertEquals(listOf(10,12,15,20,30,45,60),routineOrderedTimeOptions(12))
    }

    @Test(timeout=120000)
    fun routineDisclosureRowsUseMatchingTrianglesAndOpenDirectly() {
        val s=store(true)
        open(s)
        list().performScrollToNode(hasText("Ajustes extra"))
        choice("Ajustes extra").assertTextContains("▾").performClick()
        choice("Ajustes extra").assertTextContains("▴")
        list().performScrollToNode(hasText("Sin saltos ni potencia"))
        choice("Sin saltos ni potencia").assertIsDisplayed()
        list().performScrollToNode(hasText("Ajustes extra"))
        choice("Ajustes extra").performClick()
        compose.onNodeWithText("Sin saltos ni potencia").assertDoesNotExist()
        choice("Buscar").performClick()
        list().performScrollToNode(hasText("Más filtros"))
        choice("Más filtros").assertTextContains("▾").performClick()
        choice("Más filtros").assertTextContains("▴")
        list().performScrollToNode(hasText("Impacto y potencia"))
        choice("Impacto y potencia").assertIsDisplayed()
        compose.onNodeWithText("⌃").assertDoesNotExist()
        compose.onNodeWithText("⌄").assertDoesNotExist()
        list().performScrollToNode(hasText("Más filtros"))
        choice("Más filtros").performClick()
        choice("Impacto y potencia").assertDoesNotExist()
    }

    @Test fun snapshotUsesExplicitEquipmentAndRetainsCurrentHealthRestrictions() {
        val s=store(false)
        val base=s.adjusted().put("equipment","gym").put("gymEquipment23",arr(listOf("bench","machine")))
            .put("dumbbellsAvailable",true).put("dumbbellWeightsKg",arr(listOf(12.0)))
        val before=base.toString()
        val db=sessionRoutineProfile(base,"offline","db",dumbbellWeights=listOf(5.0,8.0,5.0))
        assertEquals("db",db.s("equipment"))
        assertEquals(listOf(5.0,8.0),NativeLoadReferences.declaredDumbbellWeights(db))
        assertEquals(0,db.a("gymEquipment23").length())
        assertEquals(before,base.toString())
        val body=sessionRoutineProfile(base,"offline","body")
        assertFalse(body.b("dumbbellsAvailable"))
        assertFalse(body.b("bench"))
        assertEquals(0,body.a("gymEquipment23").length())
        val gym=sessionRoutineProfile(base,"gym","gym",gymEquipment=listOf("bench","not-an-equipment"))
        assertEquals(listOf("bench"),gym.a("gymEquipment23").strings())
        val source=routine("qa-snapshot","Snapshot","goblet-15-19")
        val stamped=stampRoutineSessionEquipment(source,db)
        val current=base.copyJson().put("health",obj("pain" to "strong","acute" to true))
        val effective=routineExecutionProfile(current,stamped)
        assertEquals("db",effective.s("equipment"))
        assertEquals(listOf(5.0,8.0),NativeLoadReferences.declaredDumbbellWeights(effective))
        assertEquals("strong",effective.o("health").s("pain"))
        assertFalse(s.rules.gate(effective).ok)
        assertEquals("gym",current.s("equipment"))
    }

    @Test fun xpPreviewIsReadOnlyAndNeverPromisesAgainAfterAwardOrContraindication() {
        val s=store(false)
        val r=s.catalog.trainingRoutines.first {
            it.a("items").objects().any(::isRankXpPrimary) &&
            MonarchProgressRepository(s).optionalRoutineBlockers(it).isEmpty()
        }
        val count=r.a("items").objects().count(::isRankXpPrimary)
        val xpBefore=s.hunterXp()
        val stateBefore=s.state.toString()
        val expected=RankXp.reward(xpBefore,r.i("level"),count)
        assertEquals(expected,optionalRoutineRewardPreview(s,r))
        assertEquals(stateBefore,s.state.toString())
        s.profile!!.put("health",obj("pain" to "strong","acute" to true))
        assertNull(optionalRoutineRewardPreview(s,r))
        s.profile!!.put("health",obj("pain" to "none","acute" to false))
        assertEquals(expected,optionalRoutineRewardPreview(s,r))
        s.awardHunterXp("optional:${LocalDate.now()}:${r.s("id")}",r.i("level"),count)
        assertNull(optionalRoutineRewardPreview(s,r))
        assertTrue(s.hunterXp()>xpBefore)
    }
}
