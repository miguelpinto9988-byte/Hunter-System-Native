package com.huntersystem.app

import androidx.activity.ComponentActivity
import androidx.compose.ui.test.*
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.test.core.app.ApplicationProvider
import com.huntersystem.app.planning.Category
import android.content.Context
import org.json.JSONArray
import org.json.JSONObject
import org.junit.*
import org.junit.Assert.*
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.*

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [35], qualifiers = "w393dp-h851dp-mdpi")
@LooperMode(LooperMode.Mode.PAUSED)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
class MissionCustomEditorTest {
    @get:Rule val compose = createAndroidComposeRule<ComponentActivity>()
    private lateinit var store: NativeStore
    private lateinit var ui: NativeUi

    @Before fun setup() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        context.filesDir.listFiles()?.filter { it.name.startsWith("hunter-system-native") }?.forEach { it.delete() }
        store = NativeStore(context)
        val profile = JSONArray(javaClass.classLoader!!.getResource("groups-golden.json")!!.readText())
            .objects()[7].o("p").copyJson().put("name", "Cazador").put("animate", false)
            .put("goalGroup", "build").put("finalGoal", "Aumentar mi fuerza").put("finalTarget", "strength")
            .put("weekFocus", arr(listOf("upper", "upper", "upper", "lower", "upper", "core", "upper")))
        store.saveProfile(profile)
        ui = NativeUi(store)
        compose.mainClock.autoAdvance = true
        compose.setContent { HunterTheme(store) { HunterRoot(ui) } }
        compose.waitForIdle()
    }

    @Test(timeout=120000)
    fun missionEditorKeepsTheWholeCatalogAndSavesThroughTheOriginalEntry() {
        val catalog = store.catalog
        val profile = store.adjusted()
        val all = Category.values().flatMap { missionPickerEntries(catalog, it, "") }
        assertEquals(catalog.activeExercises.map { it.id }.toSet(), all.map { it.id }.toSet())
        assertEquals(all.size, all.map { it.id }.distinct().size)
        assertTrue(Category.values().any { missionPickerEntries(catalog, it, "").size > 16 })
        val compatible = missionPickerEntries(catalog, Category.UPPER, "")
            .filter { missionPickerBlockedReason(store, it, profile, emptySet()) == null }
        assertTrue(compatible.size >= 2)
        val first = compatible[0]
        val added = compatible[1]
        val firstDose = missionCustomDose(store, first, store.planner.libraryDose(first, profile, "strength"))
        compose.runOnIdle {
            store.customize(today(), listOf(firstDose), listOf("Beber agua"), "Mi misión")
            ui.open("custom", obj("date" to today()))
        }

        compose.onNodeWithTag("missionCustomEdit-0").performScrollTo().performClick()
        compose.onNodeWithContentDescription("Reducir series").assertExists()
        compose.onNodeWithContentDescription("Aumentar series").assertExists()
        compose.onNodeWithTag("missionCustomDone").performScrollTo().performClick()
        compose.onNodeWithTag("missionCustomAdd").performScrollTo().performClick()
        compose.onNodeWithText("Añadir ejercicio").assertExists()
        // Search from the full library, not a fixed initial results subset.
        compose.onAllNodes(hasSetTextAction()).onLast().performTextReplacement(added.name)
        compose.onNodeWithTag("missionCustomCatalog").performScrollToNode(hasTestTag("missionCatalogAdd-${added.id}"))
        compose.onNodeWithTag("missionCatalogAdd-${added.id}").assertIsEnabled().performClick()
        compose.onNodeWithTag("missionCatalogAdd-${added.id}").assertIsNotEnabled()
        compose.onNodeWithText("Volver a misión").performClick()
        compose.onNodeWithText("Ejercicios · 2").performScrollTo().assertIsDisplayed()
        compose.onNodeWithText("Beber agua").performScrollTo().assertIsDisplayed()
        compose.onNodeWithTag("missionCustomSave").performScrollTo().performClick()
        compose.runOnIdle {
            val saved = store.day(today())
            assertEquals(listOf(first.id, added.id), saved.a("items").objects().map { it.s("id") })
            assertEquals("Beber agua", saved.a("tasks").objects().single().s("text"))
            assertTrue(saved.b("customized"))
        }
    }

    @Test(timeout=120000)
    fun missionAndCustomizationWrapShortContentAndScrollLongContent() {
        val profile=store.adjusted()
        val catalog=store.catalog
        val compatible=catalog.activeExercises.filter {
            missionPickerBlockedReason(store,it,profile,emptySet())==null
        }.take(12)
        assertTrue(compatible.size>=10)
        val doses=compatible.map { e->
            val kind=when(e.type){"cardio"->"cardio";"mobility"->"recovery";else->"strength"}
            missionCustomDose(store,e,store.planner.libraryDose(e,profile,kind))
        }
        for(route in listOf("mission","custom")){
            compose.runOnIdle {
                ui.stack.clear()
                store.customize(today(),doses.take(1),emptyList(),"Misión breve QA")
                ui.open(route,obj("date" to today(),"qaLength" to "one"))
            }
            val shortFrame=compose.onNodeWithTag("$route-detail-frame",useUnmergedTree=true).getUnclippedBoundsInRoot()
            val shortHeight=(shortFrame.bottom-shortFrame.top).value
            assertTrue("$route short window should not fill viewport: $shortFrame",shortHeight<760f)
            compose.runOnIdle {
                ui.stack.clear()
                store.customize(today(),doses,emptyList(),"Misión larga QA")
                ui.open(route,obj("date" to today(),"qaLength" to "many"))
            }
            val longFrame=compose.onNodeWithTag("$route-detail-frame",useUnmergedTree=true).getUnclippedBoundsInRoot()
            val longHeight=(longFrame.bottom-longFrame.top).value
            assertTrue("$route long window should be bounded and grow: $longFrame",
                longHeight>shortHeight&&longHeight<=851f)
            if(route=="custom")compose.onNodeWithTag("missionCustomSave").performScrollTo().assertIsDisplayed()
            else compose.onNodeWithText("◈  Registro detallado").performScrollTo().assertIsDisplayed()
        }
    }

    @Test(timeout=120000)
    fun explicitlyAddingExerciseToRestDayChangesOnlyThatDateAndAllowsGuidedSession(){
        val profile=store.adjusted()
        val exercise=store.catalog.activeExercises.first{
            missionPickerCategory(store.catalog,it)==Category.LOWER&&
                missionPickerBlockedReason(store,it,profile,emptySet())==null
        }
        val dose=missionCustomDose(store,exercise,store.planner.libraryDose(exercise,profile,"strength"))
        val date=today()
        val tomorrow=plus(date,1)
        val otherBefore=store.day(tomorrow).toString()
        val weekBefore=store.profile!!.a("weekPlan").toString()
        compose.runOnIdle {
            val day=store.mutableDay(date)
            day.put("kind","rest").put("items",arr(emptyList<JSONObject>())).put("title","Descanso elegido")
            store.customize(date,listOf(dose),emptyList(),"Mi entrenamiento manual")
            val changed=store.day(date)
            assertEquals("strength",changed.s("kind"))
            assertEquals(Category.LOWER.code,changed.s("progressCategory"))
            assertEquals("Mi entrenamiento manual",changed.s("title"))
            assertEquals(otherBefore,store.day(tomorrow).toString())
            assertEquals(weekBefore,store.profile!!.a("weekPlan").toString())
            assertFalse(store.logs.has(date))
            ui.open("mission",obj("date" to date))
        }
        val missionFrame=hasAnyAncestor(hasTestTag("mission-detail-frame"))
        compose.onNode(hasText("Mi entrenamiento manual") and missionFrame).assertExists()
        compose.onNode(hasText("Descanso programado",substring=true) and missionFrame).assertDoesNotExist()
        compose.onNode(hasContentDescription("Iniciar sesión guiada") and missionFrame).performScrollTo().assertIsDisplayed().performClick()
        compose.runOnIdle {
            assertEquals("session",ui.stack.last().type)
            assertEquals(date,ui.stack.last().data.s("date"))
        }
    }

    @Test(timeout=120000)
    fun replacingPristineRegisterRebuildsOnlyThatDateButPreservesActualOrUndoEvidence(){
        val profile=store.adjusted()
        val candidates=store.catalog.activeExercises.filter{
            missionPickerCategory(store.catalog,it)==Category.UPPER&&
                missionPickerBlockedReason(store,it,profile,emptySet())==null
        }.take(2)
        assertEquals(2,candidates.size)
        val first=missionCustomDose(store,candidates[0],store.planner.libraryDose(candidates[0],profile,"strength"))
        val second=missionCustomDose(store,candidates[1],store.planner.libraryDose(candidates[1],profile,"strength"))
        val date=today()
        compose.runOnIdle {
            store.customize(date,listOf(first),emptyList(),"Primera misión")
            val original=store.log(date)
            assertEquals(first.s("id"),original.a("items").getJSONObject(0).s("id"))
            assertTrue("Opening Registro only creates a pristine pending snapshot",store.canCustomizeMission(date))
            store.customize(date,listOf(second),emptyList(),"Nueva misión")
            assertFalse("Old pristine snapshot is invalidated",store.logs.has(date))
            val replacement=store.log(date)
            assertEquals(second.s("id"),replacement.a("items").getJSONObject(0).s("id"))
            assertTrue(replacement.a("items").getJSONObject(0).a("actual").objects().none{it.b("done")})
            store.toggleRecordedSet(date,0,0)
            val completed=store.logs.o(date).toString()
            assertFalse(store.canCustomizeMission(date))
            assertTrue(runCatching{store.customize(date,listOf(first),emptyList(),"No sustituir")}.isFailure)
            assertEquals(completed,store.logs.o(date).toString())
            store.toggleRecordedSet(date,0,0)
            val undo=store.logs.o(date).toString()
            assertFalse("Undo snapshot is history, not a pristine log",store.canCustomizeMission(date))
            assertTrue(runCatching{store.customize(date,listOf(first),emptyList(),"No eliminar recuperación")}.isFailure)
            assertEquals(undo,store.logs.o(date).toString())
            assertEquals(second.s("id"),store.day(date).a("items").getJSONObject(0).s("id"))
        }
    }

    @Test(timeout=120000)
    @Config(sdk=[35], qualifiers="w320dp-h640dp-mdpi")
    fun narrowEditorKeepsStepperTouchTargetsRatherThanClippingControls(){
        val profile=store.adjusted()
        val exercise=store.catalog.activeExercises.first{
            missionPickerBlockedReason(store,it,profile,emptySet())==null
        }
        val kind=when(exercise.type){"cardio"->"cardio";"mobility"->"recovery";else->"strength"}
        val dose=missionCustomDose(store,exercise,store.planner.libraryDose(exercise,profile,kind))
        compose.runOnIdle{
            store.customize(today(),listOf(dose),emptyList(),"Misión QA estrecha")
            ui.open("custom",obj("date" to today()))
        }
        compose.onNodeWithTag("missionCustomEdit-0").performScrollTo().performClick()
        val minus=compose.onNodeWithContentDescription("Reducir series").performScrollTo()
        val plus=compose.onNodeWithContentDescription("Aumentar series")
        val mb=minus.getUnclippedBoundsInRoot()
        val pb=plus.getUnclippedBoundsInRoot()
        assertTrue((mb.right-mb.left).value>=48f)
        assertTrue((pb.right-pb.left).value>=48f)
        compose.onNodeWithTag("missionCustomTarget").performScrollTo().assertIsDisplayed()
        compose.onNodeWithTag("missionCustomDone").performScrollTo().assertIsDisplayed()
    }

    @Test(timeout=120000)
    fun seriesUseExerciseSafetyInsteadOfTheOldFixedFour() {
        val profile = store.adjusted()
        val catalog = store.catalog
        val exercise = catalog.activeExercises.firstOrNull {
            missionPickerBlockedReason(store, it, profile, emptySet()) == null &&
                run {
                    val kind = if (it.type == "cardio") "cardio" else if (it.type == "mobility") "recovery" else "strength"
                    missionCustomDose(store, it, store.planner.libraryDose(it, profile, kind).put("sets", 5)).i("sets") == 5
                }
        } ?: throw AssertionError("Falta caso no limitado por reglas por debajo de cinco series")
        val selected = missionPickerBlockedReason(store, exercise, profile, setOf(exercise.id))
        assertEquals("Ya añadido", selected)
        val inaccessible = catalog.activeExercises.firstOrNull {
            missionPickerBlockedReason(store, it, profile, emptySet()) != null
        }
        assertNotNull(inaccessible)
    }
}
