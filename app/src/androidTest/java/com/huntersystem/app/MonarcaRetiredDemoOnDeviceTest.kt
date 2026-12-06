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
        assertEquals("Expected all reviewed retirement entries", 194, retired.size)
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
    fun animeCardPilotShowsOneMatchingStillAndDoesNotStartWebView() {
        val context = InstrumentationRegistry.getInstrumentation().targetContext
        val store = NativeStore(context)
        val ids = listOf(
            "altcurl", "altfloorpress", "althammer", "altseatedcurl", "altseatedpress",
            "ankle", "ankle_easy", "ankle_short", "ankledrive", "benchpress",
            "bentrow", "bird", "breathing", "bridge", "bridge-control18",
            "bridge_pause", "bridge_slow", "bridgehold", "bulgarian", "calf",
            "calf-control18", "calf_pause", "calf_slow", "calfhold", "calfstretch",
            "calfstretch_easy", "calfstretch_short", "cat", "chair", "chair_pause",
            "chair_slow", "chestopen", "chestopen_easy", "chestopen_short", "clam",
            "clam_pause", "clam_slow", "concentration", "curl", "curl-control18",
            "curl-pause19", "curlhold", "curlup", "dbcalf", "dbcalf_pause",
            "dbcalf_slow", "dblunge", "dbmarch", "dbsidelunge", "dbsplit",
            "dbsumo", "deadbug_pause", "doublefront", "elbowmob", "elbowmob_pause",
            "elbowmob_slow", "elite4120-archer-pullup", "elite4120-dragonflag-full", "elite4120-frontlever-advanced", "elite4120-ghr",
            "elite4120-pistol", "elite4120-reverse-hyper", "elite4120-ring-pushup", "elite4120-seal-row", "elite4120-trap-deadlift",
            "elite4120-tuck-planche", "elite4120-vsit", "elite4120-weighted-dip", "elite4120-weighted-pullup", "farmerhold",
            "fingers", "fingers_pause", "fingers_slow", "forearmmob", "forearmmob_pause",
            "forearmmob_slow", "front-seated-reference", "frontlift", "frontlift_pause", "frontlift_slow",
            "goblet", "goblet-15-19", "goblet-control18", "goblet_pause", "goblethold",
            "gym-abmachine30", "gym-back-bb23", "gym-belt30", "gym-bench-bb23", "gym-bench-bb23-pause23",
            "gym-bench-bb23-tempo23", "gym-box-bb23", "gym-cable-curl23", "gym-cable-curl23-pause23", "gym-cable-curl23-tempo23",
            "gym-cable-fly23", "gym-cable-high-fly23", "gym-cable-high-fly23-pause23", "gym-cable-high-fly23-tempo23", "gym-cable-high-row23",
            "gym-cable-low-fly23", "gym-cable-low-fly23-pause23", "gym-cable-low-fly23-tempo23", "gym-cable-one-row23", "gym-cable-one-tricep23",
            "gym-cable-one-tricep23-pause23", "gym-cable-one-tricep23-tempo23", "gym-cable-row23", "gym-calfseat30", "gym-chest-machine23",
            "gym-chest-machine23-pause23", "gym-chest-machine23-tempo23", "gym-close-bb23", "gym-crunchc30", "gym-curl-bb23",
            "gym-curl-bb23-pause23", "gym-curl-bb23-tempo23", "gym-dead-bb23", "gym-dead-bb23-pause23", "gym-front-bb23",
            "gym-hack23", "gym-incline-bb23", "gym-incline-bb23-pause23", "gym-incline-bb23-tempo23", "gym-kickc30",
            "gym-lat-neutral23", "gym-lat-under23", "gym-lat-under23-pause23", "gym-lat-wide23", "gym-leg-extension23",
            "gym-leg-press23", "gym-pallof23", "gym-pendlay23", "gym-pendulum30", "gym-preacher-bb23",
            "gym-preacher-bb23-pause23", "gym-preacher-bb23-tempo23", "gym-preacherm30", "gym-preacherm30-ecc30", "gym-preacherm30-hold30",
            "gym-press-bb23", "gym-press-seated-bb23", "gym-press4530", "gym-pressincline30", "gym-pressincline30-ecc30",
            "gym-pressincline30-hold30", "gym-presssingle30", "gym-pullthrough30", "gym-rdl-bb23", "gym-rope-tricep23",
            "gym-rope-tricep23-pause23", "gym-rope-tricep23-tempo23", "gym-rotary30", "gym-row-bb23", "gym-smith-squat23",
            "gym-smithrdl30", "gym-smithsplit30", "gym-smiththrust30", "gym-sumo-bb23", "gym-sumo-bb23-pause23",
            "gym-supportrow30", "gym-thrust-bb23", "gym-tricepsm30", "gym-tricepsm30-ecc30", "gym-tricepsm30-hold30",
            "gym-vsquat30", "gym-wood-chop23", "hammer", "hammer-control18", "hammer_pause",
            "hammer_slow", "hamstretch", "hamstretch_easy", "hamstretch_short", "heel",
            "heel_pause", "heel_slow", "heelback", "heelback_easy", "heelback_short",
            "heelcontrolled", "heeldig", "heeltoe", "heeltoe_pause", "heeltoe_slow",
            "highknees", "hinge", "hipflex", "hipflex_easy", "hipflex_short",
            "hipthrust", "home-airplane23", "home-airplane23-pause23", "home-airplane23-tempo23", "home-bear-return23",
            "home-bear-tap23", "home-bear-tap23-pause23", "home-bear-tap23-tempo23", "home-bearreach30", "home-bearreach30-hold30",
            "home-body-saw23", "home-body-saw23-pause23", "home-bridgemarch30", "home-bridgemarch30-ecc30", "home-bridgemarch30-hold30",
            "home-bridgesqueeze30", "home-bridgesqueeze30-ecc30", "home-bridgesqueeze30-hold30", "home-cossack23", "home-curtsy23",
            "home-deadbugpress30", "home-deadbugpress30-hold30", "home-floor-fly23", "home-floor-fly23-pause23", "home-floor-fly23-tempo23",
            "home-flutter23", "home-flutter23-pause23", "home-ham-slide23", "home-hammer-cross23", "home-hammer-cross23-pause23",
            "home-hammer-cross23-tempo23", "home-hip909030", "home-hollow-rock23", "home-hollow-rock23-pause23", "home-hollow-rock23-tempo23",
            "home-hollow-tuck23", "home-knee-tuck23", "home-knee-tuck23-pause23", "home-knee-tuck23-tempo23", "home-legraise23",
            "home-legraise23-pause23", "home-legraise23-tempo23", "home-lunge-front23", "home-lungefront30", "home-lungeoffset30",
            "home-pike-bench23", "home-pistol-box23", "home-pistol-db23", "home-plank-toe23", "home-plank-toe23-pause23",
            "home-plank-toe23-tempo23", "home-plankdrag30", "home-plankjack30", "home-plankjack30-ecc30", "home-plankjack30-hold30",
            "home-plankstep30", "home-plankstep30-hold30", "home-rack-lunge23", "home-rdlstagger30", "home-rdlsuit30",
            "home-renegade-knee23", "home-reverse-knee23", "home-reverse-plank-lift23", "home-reversebird30", "home-scappush30",
            "home-scissors23", "home-scissors23-pause23", "home-side-knee23", "home-side-knee23-pause23", "home-side-thread23",
            "home-side-thread23-pause23", "home-sideabduct30", "home-sideabduct30-ecc30", "home-sideabduct30-hold30", "home-sidehip30",
            "home-sidehip30-hold30", "home-splithigh30", "home-squat-lunge23", "home-squatheels30", "home-squatnarrow30",
            "home-squatpulse30", "home-thruster-db23", "home-vup23", "home-walking-lunge23", "home-zottman23",
            "home-zottman23-tempo23", "hs379-palms", "hs379-shoulderset", "incline", "inclinebench",
            "inclinebench_pause", "inclinebench_slow", "inclinefly", "jumpjack", "jumpjack_easy",
            "jumpjack_short", "kickback", "kneelingplank", "kneepush", "kneepush_pause",
            "kneepush_slow", "lateral", "lateral_pause", "lateralunge", "lateralunge_pause",
            "lateralunge_slow", "latstretch", "legextend", "linehop", "lowhop",
            "lungeknee", "lyingtricep", "lyingtricep_pause", "lyingtricep_slow", "neck",
            "neck_easy", "neck_short", "neutral", "neutral_pause", "neutral_slow",
            "new46-abwheel", "new46-abwheelstand", "new46-ankleevert", "new46-ankleinvert", "new46-ballpike",
            "new46-ballsqueeze", "new46-balltuck", "new46-banddeadbug", "new46-bandkick", "new46-bandplantar",
            "new46-bandrow", "new46-benchprayer", "new46-bentcalfstretch", "new46-bigtoestretch", "new46-burpee",
            "new46-chairthoracic", "new46-chinretract", "new46-chinup", "new46-copenhagen", "new46-couchstretch",
            "new46-crossshoulder", "new46-deepshift", "new46-doorpec", "new46-doublerack", "new46-dragonflag",
            "new46-foampec", "new46-halfturkish", "new46-hangingknee", "new46-hanginglegs", "new46-hangingwiper",
            "new46-heelwalk", "new46-hiphike", "new46-invertedrow", "new46-kneelchop", "new46-landminetwist",
            "new46-lsit", "new46-mbrotation", "new46-mbscoop", "new46-monsterwalk", "new46-mountainfast",
            "new46-overheadsquat", "new46-pallofwalk", "new46-pronehipcontrol", "new46-pullup", "new46-quadthoracic",
            "new46-rackcarry", "new46-ringlat", "new46-romanknee", "new46-rotationalrow", "new46-sciaticnerve",
            "new46-seatedhinge", "new46-seatedhipir", "new46-seatedpallof", "new46-sissysquat", "new46-sitthrough",
            "new46-sledrope", "new46-sleeper", "new46-slidelateral", "new46-slidereverse", "new46-sliderfly",
            "new46-spanishsquat", "new46-stepdown", "new46-stickextension", "new46-stirpot", "new46-suitcasecarry",
            "new46-thoracicroller", "new46-tke", "new46-toewalk", "new46-tricepsstretch", "new46-trxcurl",
            "new46-trxfly", "new46-trxhighrow", "new46-trxpike", "new46-trxpress", "new46-trxsplit",
            "new46-trxsquat", "new46-trxtriceps", "new46-trxtuck", "new46-tucklever", "new46-turkish",
            "new46-windmill", "new46-wristcurl", "new46-wristdeviation", "new46-wristrock", "new46-zercher",
            "new46-zpress", "pau-armfly", "pau-armsback", "pau-arnold", "pau-curlcombo",
            "pau-lateralcurl", "pau-overtriceps", "pau-plankup", "plank", "plank_easy",
            "plank_short", "plankreach19", "press", "press_pause", "press_slow",
            "pullover", "pushup", "rdl", "reverse", "reverse_pause",
            "reverse_slow", "reversecrunch", "reversefly", "reversefly_pause", "reversefly_slow",
            "reverselunge", "row", "seatedcalf", "seatedcalf_pause", "seatedcalf_slow",
            "seatedcurl", "seatedcurl_pause", "seatedcurl_slow", "seatedfly", "seatedfly_pause",
            "seatedfly_slow", "seatedheel", "seatedheel_pause", "seatedheel_slow", "seatedhip",
            "seatedhip_pause", "seatedhip_slow", "seatedlateral", "seatedlateral_pause", "seatedlateral_slow",
            "seatedmarch", "seatedmarch_easy", "seatedmarch_short", "seatedmarchinterval", "seatedpress",
            "seatedpress_pause", "seatedpress_slow", "seatedreach", "seatedreach_pause", "seatedreach_slow",
            "seatedside", "seatedside_slow", "seatedstep", "seatedstep_easy", "seatedstep_short",
            "seatedturn", "seatedturn_pause", "sideleg", "sideleg_pause", "sideleg_slow",
            "sideplank", "sideplank-lift19", "sideplank_easy", "sideplank_short", "single-rdl19",
            "single-squat19", "singlebridge", "singlecalf", "singlecalf_pause", "singlecalf_slow",
            "singlefront", "singlehinge", "singlelateral", "singletricep", "skater",
            "split", "splitpause", "squat", "squat_pause", "squat_slow",
            "squathold", "squatstep", "squeezepress", "squeezepress_pause", "squeezepress_slow",
            "standingabduct", "standingcurl", "standingcurl_slow", "standingextend", "standingextend_pause",
            "standingextend_slow", "stepjack", "stepjack_easy", "stepjack_short", "stepjackinterval",
            "stepup", "suitcase", "suitdead", "sumo", "sumodead",
            "thoracic", "toelift", "toelift_pause", "toelift_slow", "towelrow",
            "towelrow_easy", "towelrow_short", "tricep", "tricep_pause", "tricep_slow",
            "wall", "wall_pause", "wall_slow", "wallcalf", "wallcalf_pause",
            "wallcalf_slow", "wallplank", "wallplank_easy", "wallplank_short", "wallsit",
            "wallsit_easy", "wallsit_short", "wallslide_pause", "wallslide_slow", "wrist",
            "wrist_easy", "wrist_short", "wristmob", "wristmob_pause", "wristmob_slow"
        )
        val index = context.assets.open("monarca3d/up-next/index.json").bufferedReader()
            .use { GuidedNextIllustrations.parse(it.readText()) }
        assertEquals(ids.toSet(), index)
        assertNull(GuidedNextIllustrations.decode(context, "unknown-anime-exercise"))
        val current = mutableStateOf(ids.first())
        compose.setContent {
            HunterTheme(store) {
                val e = store.catalog.byId.getValue(current.value)
                GuidedSessionNext(e.name, "1 serie", e, store.catalog, mirror = false)
            }
        }
        for (id in ids) {
            compose.runOnIdle { current.value = id }
            val desc = "Ilustración: " + store.catalog.byId.getValue(id).name
            compose.waitUntil(9_000) {
                compose.onAllNodesWithContentDescription(desc).fetchSemanticsNodes().isNotEmpty()
            }
            assertEquals(1, compose.onAllNodesWithContentDescription(desc).fetchSemanticsNodes().size)
            compose.onNodeWithContentDescription(desc).assertIsDisplayed()
            assertNull(compose.runOnIdle {
                compose.activity.window.decorView.findViewWithTag<android.webkit.WebView>(MonarcaDemoAssets.VIEW_TAG)
            })
        }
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
            val anime = "Ilustración: $name"
            compose.waitUntil(9_000) { compose.onAllNodesWithContentDescription(anime).fetchSemanticsNodes().isNotEmpty() }
            assertEquals(1, compose.onAllNodesWithContentDescription(anime).fetchSemanticsNodes().size)
            compose.onNodeWithContentDescription(anime).assertIsDisplayed()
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
            val anime = "Ilustración: $title"
            compose.waitUntil(9_000) { compose.onAllNodesWithContentDescription(anime).fetchSemanticsNodes().isNotEmpty() }
            assertEquals(1, compose.onAllNodesWithContentDescription(anime).fetchSemanticsNodes().size)
            compose.onNodeWithContentDescription(anime).assertIsDisplayed()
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
            val anime = "Ilustración: $title"
            compose.waitUntil(9_000) { compose.onAllNodesWithContentDescription(anime).fetchSemanticsNodes().isNotEmpty() }
            assertEquals(1, compose.onAllNodesWithContentDescription(anime).fetchSemanticsNodes().size)
            compose.onNodeWithContentDescription(anime).assertIsDisplayed()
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
            val anime = "Ilustración: $title"
            compose.waitUntil(9_000) { compose.onAllNodesWithContentDescription(anime).fetchSemanticsNodes().isNotEmpty() }
            assertEquals(1, compose.onAllNodesWithContentDescription(anime).fetchSemanticsNodes().size)
            compose.onNodeWithContentDescription(anime).assertIsDisplayed()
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
            val anime = "Ilustración: $title"
            compose.waitUntil(9_000) { compose.onAllNodesWithContentDescription(anime).fetchSemanticsNodes().isNotEmpty() }
            assertEquals(1, compose.onAllNodesWithContentDescription(anime).fetchSemanticsNodes().size)
            compose.onNodeWithContentDescription(anime).assertIsDisplayed()
        }
    }


    @Test
    fun retirementAdditionalFifteenPreserveEquipmentGuidesAndExactPosters() {
        val instrumentation = InstrumentationRegistry.getInstrumentation()
        val context = instrumentation.targetContext
        val store = NativeStore(context)
        val ids = listOf("home-bearreach30-hold30", "home-bear-tap23-pause23", "home-hollow-rock23-pause23", "home-plankstep30-hold30", "home-hollow-rock23-tempo23", "home-plank-toe23-pause23", "home-scissors23-pause23", "home-flutter23-pause23", "home-legraise23-pause23", "home-legraise23-tempo23", "home-knee-tuck23-pause23", "home-knee-tuck23-tempo23", "home-side-thread23-pause23", "new46-kneelchop", "new46-stirpot")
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
            val anime = "Ilustración: $title"
            compose.waitUntil(9_000) { compose.onAllNodesWithContentDescription(anime).fetchSemanticsNodes().isNotEmpty() }
            assertEquals(1, compose.onAllNodesWithContentDescription(anime).fetchSemanticsNodes().size)
            compose.onNodeWithContentDescription(anime).assertIsDisplayed()
        }
    }


    @Test
    fun retirementAdditionalElevenPreserveEquipmentGuidesAndExactPosters() {
        val instrumentation = InstrumentationRegistry.getInstrumentation()
        val context = instrumentation.targetContext
        val store = NativeStore(context)
        val ids = listOf("altfloorpress", "althammer", "curl-control18", "curl-pause19", "dbmarch", "gym-cable-curl23-pause23", "gym-cable-curl23-tempo23", "gym-curl-bb23-pause23", "gym-curl-bb23-tempo23", "gym-dead-bb23-pause23", "gym-sumo-bb23-pause23")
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
            val anime = "Ilustración: $title"
            compose.waitUntil(9_000) { compose.onAllNodesWithContentDescription(anime).fetchSemanticsNodes().isNotEmpty() }
            assertEquals(1, compose.onAllNodesWithContentDescription(anime).fetchSemanticsNodes().size)
            compose.onNodeWithContentDescription(anime).assertIsDisplayed()
        }
    }





    @Test
    fun retirementFourPreacherVariantsPreserveExactEquipmentAndPosters() {
        val instrumentation = InstrumentationRegistry.getInstrumentation()
        val context = instrumentation.targetContext
        val store = NativeStore(context)
        val ids = listOf("gym-preacher-bb23-pause23", "gym-preacher-bb23-tempo23", "gym-preacherm30-ecc30", "gym-preacherm30-hold30")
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
            val labels = retiredExerciseEquipmentLabels(id)
            org.junit.Assert.assertTrue("Preserve exact labels for $id", labels.isNotEmpty())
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
            val anime = "Ilustración: $title"
            compose.waitUntil(9_000) { compose.onAllNodesWithContentDescription(anime).fetchSemanticsNodes().isNotEmpty() }
            assertEquals(1, compose.onAllNodesWithContentDescription(anime).fetchSemanticsNodes().size)
            compose.onNodeWithContentDescription(anime).assertIsDisplayed()
        }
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
                val start = "Demostración estática: $name. Inicio."
                val end = "Demostración estática: $name. Punto de control."
                compose.waitUntil(9_000) {
                    compose.onAllNodesWithContentDescription(end).fetchSemanticsNodes().isNotEmpty()
                }
                compose.onNodeWithContentDescription(start).assertIsDisplayed()
                compose.onNodeWithContentDescription(end).assertIsDisplayed()
                compose.onNodeWithContentDescription("Pausar demostración").assertDoesNotExist()
                assertNull(compose.runOnIdle {
                    compose.activity.window.decorView.findViewWithTag<android.webkit.WebView>(MonarcaDemoAssets.VIEW_TAG)
                })
            }
        }
    }
}
