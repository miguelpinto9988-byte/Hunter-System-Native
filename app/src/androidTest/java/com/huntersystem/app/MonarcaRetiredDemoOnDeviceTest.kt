package com.huntersystem.app

import androidx.activity.ComponentActivity
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.mutableStateOf
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onAllNodesWithContentDescription
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class MonarcaRetiredDemoOnDeviceTest {
    @get:Rule val compose = createAndroidComposeRule<ComponentActivity>()

    @Test
    fun retiredDemosDisplayTwoNativeFramesWithoutLegacyAssetsOrPretendPlayback() {
        val context = InstrumentationRegistry.getInstrumentation().targetContext
        val store = NativeStore(context)
        val retired = context.assets.open("monarca3d/retired.json").bufferedReader().use { MonarcaDemoPosters.parse(it.readText()) }
        assertEquals("Expected all reviewed retirement entries", 168, retired.size)
        val ids = retired.keys.sorted()
        val active = mutableStateOf(ids.first())
        for (id in ids) {
            assertNotNull("Replacement GLB index: $id", MonarcaDemoAssets.find(context, id))
            assertEquals("Two complete native posters: $id", 2, MonarcaDemoPosters.find(context, id)?.size)
            assertNull("Exact legacy demo must not ship: $id", ExerciseMotions.load(context, id))
            assertEquals("Exact legacy file must not be present in APK: $id", true,
                runCatching { context.assets.open("demos30/$id.json").close() }.isFailure)
        }
        compose.setContent {
            HunterTheme(store) {
                MonarchExerciseStage(store.catalog.byId.getValue(active.value), store.catalog,
                    mirror=false,height=280,prefer3d=false,onTogglePlayback={})
            }
        }
        for (id in ids) {
            compose.runOnIdle { active.value = id }
            val name = store.catalog.byId.getValue(id).name
            val start = "Demostración estática: $name. Inicio."
            val end = "Demostración estática: $name. Punto de control."
            compose.waitUntil(9_000) { compose.onAllNodesWithContentDescription(end).fetchSemanticsNodes().isNotEmpty() }
            compose.onNodeWithContentDescription(start).assertIsDisplayed()
            compose.onNodeWithContentDescription(end).assertIsDisplayed()
            compose.onNodeWithContentDescription("Pausar demostración").assertDoesNotExist()
            compose.onNodeWithText("Este ejercicio aún no tiene demostración.").assertDoesNotExist()
            assertNull(compose.runOnIdle {
                compose.activity.window.decorView.findViewWithTag<android.webkit.WebView>(MonarcaDemoAssets.VIEW_TAG)
            })
        }
    }

    @Test
    fun inclineVariantsKeepExactPostersInGuidedThumbnailAndReducedMotion() {
        assertExactPostersInGuidedThumbnailAndReducedMotion(listOf("incline_pause", "incline_slow"))
    }

    @Test
    fun seatedFlyAndTricepsVariantsKeepTheirExactGuidedAndReducedMotionPosters() {
        val context = InstrumentationRegistry.getInstrumentation().targetContext
        val variants = listOf("seatedfly_pause", "seatedfly_slow", "tricep_pause", "tricep_slow")
        for (base in listOf("seatedfly", "tricep")) {
            assertNotNull("Keep the legacy parent of $base", ExerciseMotions.load(context, base))
        }
        for (id in variants) {
            val entry = MonarcaDemoAssets.find(context, id)
            assertNotNull("Missing exact GLB for $id", entry)
            assertEquals("Initial view for $id", if (id.startsWith("tricep_")) 1 else 0, entry!!.initialAngle)
            assertEquals("Missing exact poster pair for $id", 2, MonarcaDemoPosters.find(context, id)?.size)
        }
        assertExactPostersInGuidedThumbnailAndReducedMotion(variants)
    }

    @Test
    fun guidedNextKeepsItsTitleAndSeriesWithoutBundledAnimeOrPlayback() {
        val context = InstrumentationRegistry.getInstrumentation().targetContext
        val store = NativeStore(context)
        assertEquals(emptyList<String>(), context.assets.list("monarca3d/up-next").orEmpty().toList())

        val exercise = store.catalog.byId.getValue("altfloorpress")
        compose.setContent {
            HunterTheme(store) {
                GuidedSessionNext(exercise.name, "1 serie", exercise, store.catalog, mirror = false)
            }
        }
        compose.onNodeWithText("A CONTINUACIÓN").assertIsDisplayed()
        compose.onNodeWithText(exercise.name).assertIsDisplayed()
        compose.onNodeWithText("1 serie").assertIsDisplayed()
        compose.onNodeWithContentDescription("Ilustración: ${exercise.name}").assertDoesNotExist()
        compose.onNodeWithContentDescription("Pausar demostración").assertDoesNotExist()
        assertNull(compose.runOnIdle {
            compose.activity.window.decorView.findViewWithTag<android.webkit.WebView>(MonarcaDemoAssets.VIEW_TAG)
        })
    }

    @Test
    fun retirementPilotPreservesEquipmentTechniqueAndUpcomingCard() {
        val instrumentation = InstrumentationRegistry.getInstrumentation()
        val context = instrumentation.targetContext
        val store = NativeStore(context)
        val ids = listOf("altcurl", "altseatedcurl")
        for (id in ids) {
            val exercise = store.catalog.byId.getValue(id)
            val oldJson = instrumentation.context.assets.open("monarca-retirement-baseline/$id.json")
                .bufferedReader().use { org.json.JSONObject(it.readText()) }
            val old = ExerciseMotions.parse(oldJson, "original", id)
            val withGear = old.copy(apparatus = ExerciseEquipmentPlan.forExercise(exercise, old))
            val candidate = ExerciseMotions.load(context, exercise)
            assertNull("Legacy exact asset must not resolve: $id", ExerciseMotions.load(context, id))
            assertNull("No composite should silently replace the exact exercise: $id",
                ExerciseMotions.loadClips(context, exercise, store.catalog))
            assertEquals("Equipment labels must match the old detail: $id",
                equipmentLabels(withGear), candidate?.let(::equipmentLabels) ?: retiredExerciseEquipmentLabels(id))
            assertEquals("Technique diagram must match the old detail: $id",
                techniqueDiagram(exercise, withGear), techniqueDiagram(exercise, candidate))
            assertNotNull("Missing exact 3D used by the normal detail and boss: $id",
                MonarcaDemoAssets.find(context, id))
            assertEquals("Two exact fallback images expected: $id",
                2, MonarcaDemoPosters.find(context, id)?.size)
        }
        assertNotNull("Untouched control must retain its historical help",
            ExerciseMotions.load(context, "seatedfly"))
        val selected = mutableStateOf(ids.first())
        val thumbnail = mutableStateOf(false)
        compose.setContent {
            HunterTheme(store) {
                val e = store.catalog.byId.getValue(selected.value)
                if (thumbnail.value) {
                    GuidedSessionNext(e.name, "1 serie", e, store.catalog, mirror = false)
                } else {
                    val settings = MonarchMotionSettings(true, true, false) {}
                    CompositionLocalProvider(LocalMonarchMotion provides settings) {
                        MonarchExerciseStage(e, store.catalog, mirror = false, height = 240)
                    }
                }
            }
        }
        for (id in ids) {
            val name = store.catalog.byId.getValue(id).name
            compose.runOnIdle { selected.value = id; thumbnail.value = false }
            val end = "Demostración estática: $name. Punto de control."
            compose.waitUntil(9_000) { compose.onAllNodesWithContentDescription(end).fetchSemanticsNodes().isNotEmpty() }
            compose.onNodeWithContentDescription(end).assertIsDisplayed()
            val labels = retiredExerciseEquipmentLabels(id)
            compose.onNodeWithText("Equipo · ${labels.joinToString(" · ")}").assertIsDisplayed()
            compose.runOnIdle { thumbnail.value = true }
            assertNativeGuidedPreview(name)
        }
    }

    @Test
    fun retirementAdditionalFivePreserveEquipmentGuidesAndExactPosters() {
        val instrumentation = InstrumentationRegistry.getInstrumentation()
        val context = instrumentation.targetContext
        val store = NativeStore(context)
        val ids = listOf("altseatedpress", "dbsidelunge", "single-squat19", "highknees", "new46-zpress")
        val expectedLabels = linkedMapOf<String, List<String>>()
        for (id in ids) {
            val exercise = store.catalog.byId.getValue(id)
            val oldJson = instrumentation.context.assets.open("monarca-retirement-baseline/$id.json")
                .bufferedReader().use { org.json.JSONObject(it.readText()) }
            val old = ExerciseMotions.parse(oldJson, "original", id)
            val withGear = old.copy(apparatus = ExerciseEquipmentPlan.forExercise(exercise, old))
            val current = ExerciseMotions.load(context, exercise)
            assertNull("Obsolete exact asset still resolves: $id", ExerciseMotions.load(context, id))
            assertNull("Unexpected alias or composite for $id", ExerciseMotions.loadClips(context, exercise, store.catalog))
            val labels = retiredExerciseEquipmentLabels(id).ifEmpty {
                exercise.equipmentKeys.filter { it != "gym" || exercise.equipmentKeys.size == 1 }
                    .map(store.catalog::equipmentLabel)
            }
            val oldLabels = equipmentLabels(withGear)
            assertEquals("Equipment retained for $id", oldLabels, labels)
            expectedLabels[id] = oldLabels
            assertEquals("Technique diagram retained for $id", techniqueDiagram(exercise, withGear), techniqueDiagram(exercise, current))
            assertNotNull("Exact normal 3D for $id", MonarcaDemoAssets.find(context, id))
            assertEquals("Exactly two offline positions: $id", 2, MonarcaDemoPosters.find(context, id)?.size)
        }
        assertNotNull("Unaffected legacy control", ExerciseMotions.load(context, "seatedfly"))
        val selected = mutableStateOf(ids.first())
        val nextCard = mutableStateOf(false)
        compose.setContent {
            HunterTheme(store) {
                val exercise = store.catalog.byId.getValue(selected.value)
                if (nextCard.value) {
                    GuidedSessionNext(exercise.name, "1 serie", exercise, store.catalog, mirror = false)
                } else {
                    val settings = MonarchMotionSettings(true, true, false) {}
                    CompositionLocalProvider(LocalMonarchMotion provides settings) {
                        MonarchExerciseStage(exercise, store.catalog, mirror = false, height = 240)
                    }
                }
            }
        }
        for (id in ids) {
            val title = store.catalog.byId.getValue(id).name
            compose.runOnIdle { selected.value = id; nextCard.value = false }
            val begin = "Demostración estática: $title. Inicio."
            val finish = "Demostración estática: $title. Punto de control."
            compose.waitUntil(9_000) { compose.onAllNodesWithContentDescription(finish).fetchSemanticsNodes().isNotEmpty() }
            compose.onNodeWithContentDescription(begin).assertIsDisplayed()
            compose.onNodeWithContentDescription(finish).assertIsDisplayed()
            val labels = expectedLabels.getValue(id)
            if (labels.isNotEmpty()) {
                compose.onNodeWithText("Equipo · ${labels.joinToString(" · ")}").assertIsDisplayed()
            }
            compose.runOnIdle { nextCard.value = true }
            assertNativeGuidedPreview(title)
        }
    }

    @Test
    fun retirementAdditionalSevenPreserveEquipmentGuidesAndExactPosters() {
        val instrumentation = InstrumentationRegistry.getInstrumentation()
        val context = instrumentation.targetContext
        val store = NativeStore(context)
        val ids = listOf("new46-burpee", "new46-mbscoop", "new46-overheadsquat", "new46-zercher", "pau-arnold", "single-rdl19", "squathold")
        val expectedLabels = linkedMapOf<String, List<String>>()
        for (id in ids) {
            val exercise = store.catalog.byId.getValue(id)
            val oldJson = instrumentation.context.assets.open("monarca-retirement-baseline/$id.json")
                .bufferedReader().use { org.json.JSONObject(it.readText()) }
            val old = ExerciseMotions.parse(oldJson, "original", id)
            val withGear = old.copy(apparatus = ExerciseEquipmentPlan.forExercise(exercise, old))
            val current = ExerciseMotions.load(context, exercise)
            assertNull("Obsolete exact asset still resolves: $id", ExerciseMotions.load(context, id))
            assertNull("Unexpected alias or composite for $id", ExerciseMotions.loadClips(context, exercise, store.catalog))
            val labels = retiredExerciseEquipmentLabels(id).ifEmpty {
                exercise.equipmentKeys.filter { it != "gym" || exercise.equipmentKeys.size == 1 }
                    .map(store.catalog::equipmentLabel)
            }
            val oldLabels = equipmentLabels(withGear)
            assertEquals("Equipment retained for $id", oldLabels, labels)
            expectedLabels[id] = oldLabels
            assertEquals("Technique diagram retained for $id", techniqueDiagram(exercise, withGear), techniqueDiagram(exercise, current))
            assertNotNull("Exact normal 3D for $id", MonarcaDemoAssets.find(context, id))
            assertEquals("Exactly two offline positions: $id", 2, MonarcaDemoPosters.find(context, id)?.size)
        }
        assertNotNull("Unaffected legacy control", ExerciseMotions.load(context, "seatedfly"))
        val selected = mutableStateOf(ids.first())
        val nextCard = mutableStateOf(false)
        compose.setContent {
            HunterTheme(store) {
                val exercise = store.catalog.byId.getValue(selected.value)
                if (nextCard.value) {
                    GuidedSessionNext(exercise.name, "1 serie", exercise, store.catalog, mirror = false)
                } else {
                    val settings = MonarchMotionSettings(true, true, false) {}
                    CompositionLocalProvider(LocalMonarchMotion provides settings) {
                        MonarchExerciseStage(exercise, store.catalog, mirror = false, height = 240)
                    }
                }
            }
        }
        for (id in ids) {
            val title = store.catalog.byId.getValue(id).name
            compose.runOnIdle { selected.value = id; nextCard.value = false }
            val begin = "Demostración estática: $title. Inicio."
            val finish = "Demostración estática: $title. Punto de control."
            compose.waitUntil(9_000) { compose.onAllNodesWithContentDescription(finish).fetchSemanticsNodes().isNotEmpty() }
            compose.onNodeWithContentDescription(begin).assertIsDisplayed()
            compose.onNodeWithContentDescription(finish).assertIsDisplayed()
            val labels = expectedLabels.getValue(id)
            if (labels.isNotEmpty()) {
                compose.onNodeWithText("Equipo · ${labels.joinToString(" · ")}").assertIsDisplayed()
            }
            compose.runOnIdle { nextCard.value = true }
            assertNativeGuidedPreview(title)
        }
    }
    @Test
    fun retirementAdditionalNinePreserveEquipmentGuidesAndExactPosters() {
        val instrumentation = InstrumentationRegistry.getInstrumentation()
        val context = instrumentation.targetContext
        val store = NativeStore(context)
        val ids = listOf("linehop", "lungeknee", "new46-chairthoracic", "new46-ringlat", "pau-plankup", "plankreach19", "splitpause", "squat_pause", "squat_slow")
        val expectedLabels = linkedMapOf<String, List<String>>()
        for (id in ids) {
            val exercise = store.catalog.byId.getValue(id)
            val oldJson = instrumentation.context.assets.open("monarca-retirement-baseline/$id.json")
                .bufferedReader().use { org.json.JSONObject(it.readText()) }
            val old = ExerciseMotions.parse(oldJson, "original", id)
            val withGear = old.copy(apparatus = ExerciseEquipmentPlan.forExercise(exercise, old))
            val current = ExerciseMotions.load(context, exercise)
            assertNull("Obsolete exact asset still resolves: $id", ExerciseMotions.load(context, id))
            assertNull("Unexpected alias or composite for $id", ExerciseMotions.loadClips(context, exercise, store.catalog))
            val labels = retiredExerciseEquipmentLabels(id).ifEmpty {
                exercise.equipmentKeys.filter { it != "gym" || exercise.equipmentKeys.size == 1 }
                    .map(store.catalog::equipmentLabel)
            }
            val oldLabels = equipmentLabels(withGear)
            assertEquals("Equipment retained for $id", oldLabels, labels)
            expectedLabels[id] = oldLabels
            assertEquals("Technique diagram retained for $id", techniqueDiagram(exercise, withGear), techniqueDiagram(exercise, current))
            assertNotNull("Exact normal 3D for $id", MonarcaDemoAssets.find(context, id))
            assertEquals("Exactly two offline positions: $id", 2, MonarcaDemoPosters.find(context, id)?.size)
        }
        assertNotNull("Unaffected legacy control", ExerciseMotions.load(context, "seatedfly"))
        val selected = mutableStateOf(ids.first())
        val nextCard = mutableStateOf(false)
        compose.setContent {
            HunterTheme(store) {
                val exercise = store.catalog.byId.getValue(selected.value)
                if (nextCard.value) {
                    GuidedSessionNext(exercise.name, "1 serie", exercise, store.catalog, mirror = false)
                } else {
                    val settings = MonarchMotionSettings(true, true, false) {}
                    CompositionLocalProvider(LocalMonarchMotion provides settings) {
                        MonarchExerciseStage(exercise, store.catalog, mirror = false, height = 240)
                    }
                }
            }
        }
        for (id in ids) {
            val title = store.catalog.byId.getValue(id).name
            compose.runOnIdle { selected.value = id; nextCard.value = false }
            val begin = "Demostración estática: $title. Inicio."
            val finish = "Demostración estática: $title. Punto de control."
            compose.waitUntil(9_000) { compose.onAllNodesWithContentDescription(finish).fetchSemanticsNodes().isNotEmpty() }
            compose.onNodeWithContentDescription(begin).assertIsDisplayed()
            compose.onNodeWithContentDescription(finish).assertIsDisplayed()
            val labels = expectedLabels.getValue(id)
            if (labels.isNotEmpty()) {
                compose.onNodeWithText("Equipo · ${labels.joinToString(" · ")}").assertIsDisplayed()
            }
            compose.runOnIdle { nextCard.value = true }
            assertNativeGuidedPreview(title)
        }
    }

    @Test
    fun retirementAdditionalTwelvePreserveEquipmentGuidesAndExactPosters() {
        val instrumentation = InstrumentationRegistry.getInstrumentation()
        val context = instrumentation.targetContext
        val store = NativeStore(context)
        val ids = listOf("new46-ballpike", "new46-balltuck", "new46-trxpike", "new46-doublerack", "new46-trxcurl", "new46-windmill", "new46-abwheel", "new46-abwheelstand", "new46-trxtuck", "new46-halfturkish", "new46-turkish", "new46-landminetwist")
        val expectedLabels = linkedMapOf<String, List<String>>()
        for (id in ids) {
            val exercise = store.catalog.byId.getValue(id)
            val oldJson = instrumentation.context.assets.open("monarca-retirement-baseline/$id.json")
                .bufferedReader().use { org.json.JSONObject(it.readText()) }
            val old = ExerciseMotions.parse(oldJson, "original", id)
            val withGear = old.copy(apparatus = ExerciseEquipmentPlan.forExercise(exercise, old))
            val current = ExerciseMotions.load(context, exercise)
            assertNull("Obsolete exact asset still resolves: $id", ExerciseMotions.load(context, id))
            assertNull("Unexpected alias or composite for $id", ExerciseMotions.loadClips(context, exercise, store.catalog))
            val labels = retiredExerciseEquipmentLabels(id).ifEmpty {
                exercise.equipmentKeys.filter { it != "gym" || exercise.equipmentKeys.size == 1 }
                    .map(store.catalog::equipmentLabel)
            }
            val oldLabels = equipmentLabels(withGear)
            assertEquals("Equipment retained for $id", oldLabels, labels)
            expectedLabels[id] = oldLabels
            assertEquals("Technique diagram retained for $id", techniqueDiagram(exercise, withGear), techniqueDiagram(exercise, current))
            assertNotNull("Exact normal 3D for $id", MonarcaDemoAssets.find(context, id))
            assertEquals("Exactly two offline positions: $id", 2, MonarcaDemoPosters.find(context, id)?.size)
        }
        assertNotNull("Unaffected legacy control", ExerciseMotions.load(context, "seatedfly"))
        val selected = mutableStateOf(ids.first())
        val nextCard = mutableStateOf(false)
        compose.setContent {
            HunterTheme(store) {
                val exercise = store.catalog.byId.getValue(selected.value)
                if (nextCard.value) {
                    GuidedSessionNext(exercise.name, "1 serie", exercise, store.catalog, mirror = false)
                } else {
                    val settings = MonarchMotionSettings(true, true, false) {}
                    CompositionLocalProvider(LocalMonarchMotion provides settings) {
                        MonarchExerciseStage(exercise, store.catalog, mirror = false, height = 240)
                    }
                }
            }
        }
        for (id in ids) {
            val title = store.catalog.byId.getValue(id).name
            compose.runOnIdle { selected.value = id; nextCard.value = false }
            val begin = "Demostración estática: $title. Inicio."
            val finish = "Demostración estática: $title. Punto de control."
            compose.waitUntil(9_000) { compose.onAllNodesWithContentDescription(finish).fetchSemanticsNodes().isNotEmpty() }
            compose.onNodeWithContentDescription(begin).assertIsDisplayed()
            compose.onNodeWithContentDescription(finish).assertIsDisplayed()
            val labels = expectedLabels.getValue(id)
            if (labels.isNotEmpty()) {
                compose.onNodeWithText("Equipo · ${labels.joinToString(" · ")}").assertIsDisplayed()
            }
            compose.runOnIdle { nextCard.value = true }
            assertNativeGuidedPreview(title)
        }
    }



    private fun assertNativeGuidedPreview(name: String) {
        val start = "Demostración estática: $name. Inicio."
        val end = "Demostración estática: $name. Punto de control."
        compose.waitUntil(9_000) {
            compose.onAllNodesWithContentDescription(end).fetchSemanticsNodes().isNotEmpty()
        }
        compose.onNodeWithContentDescription(start).assertIsDisplayed()
        compose.onNodeWithContentDescription(end).assertIsDisplayed()
        compose.onNodeWithContentDescription("Ilustración: $name").assertDoesNotExist()
        compose.onNodeWithContentDescription("Pausar demostración").assertDoesNotExist()
        assertNull(compose.runOnIdle {
            compose.activity.window.decorView.findViewWithTag<android.webkit.WebView>(MonarcaDemoAssets.VIEW_TAG)
        })
    }

    private fun assertExactPostersInGuidedThumbnailAndReducedMotion(variants: List<String>) {
        val context = InstrumentationRegistry.getInstrumentation().targetContext
        val store = NativeStore(context)
        val exerciseId = mutableStateOf(variants.first())
        val thumbnail = mutableStateOf(true)

        compose.setContent {
            HunterTheme(store) {
                val exercise = store.catalog.byId.getValue(exerciseId.value)
                if (thumbnail.value) {
                    GuidedSessionNext(exercise.name, "1 serie", exercise, store.catalog, mirror = false)
                } else {
                    val reduced = MonarchMotionSettings(reduced = true, userReduced = true,
                        systemReduced = false, setReduced = {})
                    CompositionLocalProvider(LocalMonarchMotion provides reduced) {
                        MonarchExerciseStage(exercise, store.catalog, mirror = false,
                            height = 280, onTogglePlayback = {})
                    }
                }
            }
        }
        for (useThumbnail in listOf(true, false)) {
            for (id in variants) {
                compose.runOnIdle {
                    thumbnail.value = useThumbnail
                    exerciseId.value = id
                }
                val name = store.catalog.byId.getValue(id).name
                assertNativeGuidedPreview(name)
            }
        }
    }
}
