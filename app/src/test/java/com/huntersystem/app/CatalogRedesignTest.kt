package com.huntersystem.app

import android.content.Context
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.compose.ui.test.*
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.test.core.app.ApplicationProvider
import com.huntersystem.app.planning.CategoryMapper
import org.json.JSONArray
import org.junit.Assert.*
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode
import org.robolectric.annotation.LooperMode

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [35], qualifiers = "w393dp-h851dp-mdpi")
@LooperMode(LooperMode.Mode.PAUSED)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
class CatalogRedesignTest {
    @get:Rule val compose = createAndroidComposeRule<ComponentActivity>()
    private lateinit var store: NativeStore
    private lateinit var ui: NativeUi
    private val list get() = compose.onNodeWithTag("exerciseCatalog")

    @Before fun prepare() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        context.filesDir.listFiles()?.filter { it.name.startsWith("hunter-system-native") }?.forEach { it.delete() }
        store = NativeStore(context)
        val fixture = checkNotNull(javaClass.classLoader?.getResource("groups-golden.json")).readText()
        val profile = JSONArray(fixture).objects()[7].o("p").copyJson()
            .put("name", "Cazador").put("animate", false)
        store.saveProfile(profile)
        ui = NativeUi(store)
        compose.setContent { HunterTheme(store) { HunterRoot(ui) } }
        compose.runOnIdle { ui.go("book") }
    }

    private fun categoryOf(e: Exercise) =
        (store.catalog.classification(e.id)?.category ?: CategoryMapper.normalize(e.type)
            ?: CategoryMapper.normalize(e.category))?.code.orEmpty()

    private fun count(expected: Int) {
        val label = when (expected) {
            0 -> "0 ejercicios"
            1 -> "1 ficha"
            else -> "$expected fichas"
        }
        list.performScrollToNode(hasText(label))
        compose.onNodeWithText(label).assertIsDisplayed()
    }

    private fun tapCategory(label: String) {
        val choice = hasText(label) and SemanticsMatcher.keyIsDefined(SemanticsProperties.Selected)
        list.performScrollToNode(choice)
        compose.onNode(choice).performClick().assertIsSelected()
    }

    @Test(timeout = 90000) fun initialCatalogContainsAllActiveRowsAndDirectCategories() {
        assertEquals(1160, store.catalog.activeExercises.size)
        assertEquals(1160, store.catalog.activeExercises.map { it.id }.toSet().size)
        count(1160)
        compose.onNodeWithText("Filtros").assertDoesNotExist()
        for ((category, label) in listOf(
            "tren_superior" to "Superior", "tren_inferior" to "Inferior",
            "tren_central" to "Central", "cardio" to "Cardio", "movilidad" to "Movilidad"
        )) {
            tapCategory(label)
            val expected = store.catalog.activeExercises.count { categoryOf(it) == category }
            assertTrue("$category empty", expected > 0)
            count(expected)
        }
        tapCategory("Todas")
        count(1160)
    }

    @Test(timeout = 90000) fun normalizedSearchUsesRealExerciseAndDemoRoute() {
        tapCategory("Inferior")
        list.performScrollToNode(hasSetTextAction())
        compose.onNode(hasSetTextAction()).performTextReplacement("SENTADILLA A SILLA")
        val expected = store.catalog.activeExercises.count {
            categoryOf(it) == "tren_inferior" &&
                store.catalog.matchesExercise(it, normalize("SENTADILLA A SILLA"))
        }
        assertTrue(expected > 0)
        count(expected)
        list.performScrollToNode(hasTestTag("view-demo-chair"))
        compose.onNodeWithTag("view-demo-chair").performClick()
        compose.runOnIdle {
            assertEquals("exercise", ui.stack.last().type)
            assertEquals("chair", ui.stack.last().data.s("id"))
            assertTrue(ui.stack.last().data.b("originalCatalog"))
        }
        compose.onNodeWithText("Pausar demostración").assertExists()
    }

    private fun chooseOption(label: String) {
        val chooser=hasTestTag("hunter-inline-options")
        compose.onAllNodes(chooser).assertCountEquals(1)
        val related=hasAnyAncestor(chooser)
        compose.onAllNodes(SemanticsMatcher.expectValue(SemanticsProperties.Selected,true) and related).assertCountEquals(1)
        val option=compose.onNode(hasText(label) and related and hasClickAction())
        option.performScrollTo().assertIsDisplayed().performClick()
        compose.onAllNodes(chooser).assertCountEquals(0)
    }

    private fun filterControl(label: String) =
        compose.onNode(hasText(label) and hasAnyAncestor(isDialog()))

    @Test(timeout = 90000) fun filterModalPreservesTypeLevelEquipmentAndRestrictionsClearKeepsCategory() {
        tapCategory("Superior")
        val category = store.catalog.activeExercises.filter { categoryOf(it) == "tren_superior" }
        list.performScrollToNode(hasContentDescription("Más filtros"))
        compose.onNodeWithContentDescription("Más filtros").performClick()
        compose.onNodeWithText("Filtros").assertIsDisplayed()
        for (label in listOf("Tipo", "Familia", "Nivel", "Equipo", "Aplicar mis restricciones"))
            compose.onNodeWithText(label).assertExists()

        filterControl("Todo  ▾").performScrollTo().performClick()
        val chooser=hasTestTag("hunter-inline-options")
        compose.onNode(hasText("Tipo") and hasAnyAncestor(isDialog())).assertExists()
        compose.onAllNodes(isDialog()).assertCountEquals(1)
        compose.onAllNodes(isPopup()).assertCountEquals(0)
        compose.onNode(hasText("Todo") and hasAnyAncestor(chooser) and hasClickAction()).assertIsSelected()
        filterControl("Todo  ▴").assertDoesNotExist()
        val headerMark=compose.onNode(hasTestTag("hunter-inline-header-indicator") and
            hasAnyAncestor(hasText("Selecciona una opción  ▴")),useUnmergedTree=true).getUnclippedBoundsInRoot()
        val chosenMark=compose.onNode(hasTestTag("hunter-inline-option-indicator") and
            hasAnyAncestor(SemanticsMatcher.expectValue(SemanticsProperties.Selected,true)),
            useUnmergedTree=true).getUnclippedBoundsInRoot()
        assertTrue(kotlin.math.abs((headerMark.left.value+headerMark.right.value-chosenMark.left.value-chosenMark.right.value)/2f)<=1f)
        filterControl("Selecciona una opción  ▴").performScrollTo().performClick()
        compose.onAllNodes(chooser).assertCountEquals(0)
        filterControl("Todo  ▾").assertExists().performClick()
        chooseOption("Entrenamiento dinámico")
        filterControl("Entrenamiento dinámico  ▾").assertExists()
        // Three identical, closed selectors appear in order Familia, Nivel, Equipo.
        compose.onAllNodes(hasText("Todos  ▾") and hasAnyAncestor(isDialog()))[1].performScrollTo().performClick()
        chooseOption("Inicial")
        filterControl("Inicial  ▾").assertExists()
        compose.onAllNodes(hasText("Todos  ▾") and hasAnyAncestor(isDialog()))[1].performScrollTo().performClick()
        chooseOption("Sin equipo declarado")
        filterControl("Sin equipo declarado  ▾").assertExists()
        compose.onNode(SemanticsMatcher.keyIsDefined(SemanticsProperties.ToggleableState)).performScrollTo().performClick().assertIsOn()
        compose.onNodeWithText("Listo").performScrollTo().performClick()
        compose.onNodeWithText("Filtros").assertDoesNotExist()

        val p = store.adjusted()
        count(category.count { e ->
            val classification = store.catalog.classification(e.id)
            CatalogFocus.DYNAMIC.includes(e, classification?.category) &&
                (CardioProgression.placementLevel(e) ?: e.raw.i("level")) == 0 &&
                e.equipmentKeys.isEmpty() && classification != null &&
                store.rules.compatible(e, p)
        })
        list.performScrollToNode(hasContentDescription("Más filtros"))
        compose.onNodeWithContentDescription("Más filtros").performClick()
        compose.onNodeWithText("Limpiar").performScrollTo().performClick()
        compose.onNode(SemanticsMatcher.keyIsDefined(SemanticsProperties.ToggleableState)).assertIsOff()
        compose.onNodeWithText("Todo  ▾").assertExists()
        compose.onAllNodesWithText("Todos  ▾").assertCountEquals(3)
        compose.onNodeWithText("Listo").performClick()
        count(category.size)
        compose.onNode(hasText("Superior") and SemanticsMatcher.keyIsDefined(SemanticsProperties.Selected)).assertIsSelected()
    }

    @Test(timeout = 60000) fun oldCreatorWindowsCannotRestoreFromSavedNavigation() {
        compose.runOnIdle {
            val legacy = listOf("sources", "creator", "creator-refresh")
            val snapshot = Bundle().apply {
                putString("tab", "book")
                putStringArrayList("stack", ArrayList((legacy + "exercise").map {
                    obj("type" to it, "data" to obj("id" to "chair")).toString()
                }))
            }
            NativeNavigationSnapshot.restore(ui, snapshot)
            assertEquals(listOf("exercise"), ui.stack.map { it.type })
        }
    }
}
