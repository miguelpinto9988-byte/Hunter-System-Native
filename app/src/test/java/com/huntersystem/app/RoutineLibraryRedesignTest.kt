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
        list().performScrollToNode(hasText("Confirmar equipo de hoy"))
        choice("Confirmar equipo de hoy").assertIsNotEnabled()
        val label=gymOptions.first{it.first=="bench"}.second
        list().performScrollToNode(hasContentDescription(label))
        compose.onNodeWithContentDescription(label).assertIsOff().performClick().assertIsOn()
        list().performScrollToNode(hasText("Confirmar equipo de hoy"))
        choice("Confirmar equipo de hoy").assertIsEnabled().performClick()
        list().performScrollToNode(hasText("Equipo confirmado · 1 opciones"))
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
        compose.onAllNodes(categorySelector).onLast().performClick()
        if(expected<=30){
            compose.onNodeWithText("Más de 30").performClick()
            list().performScrollToNode(hasText("0 rutinas encontradas"))
            list().performScrollToNode(hasText("Más de 30  ▾"))
            compose.onNodeWithText("Más de 30  ▾").performClick()
            compose.onNodeWithText("Todas").performClick()
        }else{
            compose.onNodeWithText("Todas").performClick()
        }
        val entry="routine-result-open-${r.s("id")}"
        list().performScrollToNode(hasTestTag(entry))
        compose.onNodeWithTag(entry).performClick()
        compose.onNodeWithTag("routine-detail-minutes").assertTextContains("≈ $expected min · ", substring=true)
        assertEquals(before,r.toString())
    }

    @Test(timeout=120000)
    fun libraryCompanionIsOnlyInsideTheScrollContent() {
        val s=store(true)
        val ui=open(s)
        // The footer is a separate LazyColumn item, never an overlay on
        // the generator's controls, in both library modes.
        list().performScrollToNode(hasTestTag("routine-custom-time"))
        compose.onNodeWithTag("routine-custom-time").assertExists().performClick()
        compose.onNodeWithText("Aplicar tiempo").performScrollTo().assertExists()
        list().performScrollToNode(hasTestTag("routine-library-companion"))
        compose.onNodeWithTag("routine-library-companion").assertExists()
        compose.onAllNodes(hasContentDescription("Abrir guía de",substring=true) and
            !hasAnyAncestor(hasTestTag("routine-library-companion"))).assertCountEquals(0)
        compose.runOnIdle{assertEquals("offline",ui.library)}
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
