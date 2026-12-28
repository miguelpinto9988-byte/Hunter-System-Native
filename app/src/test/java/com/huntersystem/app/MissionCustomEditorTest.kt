package com.huntersystem.app

import androidx.activity.ComponentActivity
import androidx.compose.ui.test.*
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.test.core.app.ApplicationProvider
import com.huntersystem.app.planning.Category
import android.content.Context
import org.json.JSONArray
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
