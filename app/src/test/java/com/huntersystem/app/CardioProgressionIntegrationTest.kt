package com.huntersystem.app

import android.content.Context
import androidx.test.core.app.ApplicationProvider
import java.time.LocalDate
import org.json.JSONArray
import org.json.JSONObject
import org.junit.Assert.*
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk=[35])
class CardioProgressionIntegrationTest {
    private lateinit var planner: Planner
    private val date = LocalDate.of(2026, 12, 8)

    @Before fun setup() {
        val catalog = Catalog(ApplicationProvider.getApplicationContext<Context>())
        planner = Planner(catalog, Rules(catalog))
    }

    private fun profile(difficulty: String): JSONObject =
        JSONArray(javaClass.classLoader!!.getResource("groups-golden.json")!!.readText())
            .objects()[7].o("p").copyJson()
            .put("difficulty", difficulty).put("intensityPreference", "moderate")
            .put("bodyAvailable",true).put("equipment","body")

    private fun intervals(level: Int, p: JSONObject, avoidImpact: Boolean = false) =
        planner.generateRoutineOptions("offline", "cardio", level, 20, "test", p, JSONObject(),
            date, avoidImpact=avoidImpact, cardioIntervals=true)

    private fun ids(routines: List<JSONObject>) =
        routines.flatMap{ it.a("items").objects() }.map{it.s("id")}.toSet()

    @Test fun retiredCardioIsInvisibleButOldIdsAndTheirDemosStayReadable() {
        val catalog = planner.catalog
        val hidden = setOf("walk", "fastmarch", "seatedmarch", "seatedpunch_easy", "box",
            "sidestep", "stepjack", "jog_easy", "jumpjack_easy")
        val active = catalog.activeExercises.map { it.id }.toSet()
        assertFalse(active.any { it in hidden })
        assertFalse(catalog.automaticExercises.any { it.id in hidden })
        val index = JSONObject(catalog.text("monarca3d/index.json"))
        assertTrue(hidden.all { catalog.byId[it] != null && index.has(it) })
        assertTrue(setOf("jog","boxinterval","shadowcombo","new46-burpee","highknees","new46-shuttle")
            .all { it in active && index.has(it) })
        assertEquals("Trote en el lugar",catalog.byId.getValue("jog").name)
        assertEquals("sec",catalog.byId.getValue("walk").unit)
    }

    @Test fun generatorOffersTrotThenJacksThenShuttle() {
        val beginner = ids(intervals(0,profile("basic")))
        val intermediate = ids(intervals(1,profile("intermediate")))
        val advanced = ids(intervals(2,profile("advanced")))
        assertTrue(beginner.toString(), "jog" in beginner)
        assertFalse("jumpjack" in beginner)
        assertTrue("jumpjack_short" in beginner)
        assertTrue(intermediate.toString(), "jumpjack" in intermediate)
        assertFalse("new46-shuttle" in intermediate)
        assertTrue(advanced.toString(), "new46-shuttle" in advanced)
        for (exerciseId in beginner+intermediate+advanced) {
            assertTrue(CardioProgression.allowsWork(planner.catalog.byId.getValue(exerciseId)))
        }
    }

    @Test fun newJumpsUseDistinctClipsAndNeverOverrideNoImpactOrSpace() {
        val catalog = planner.catalog
        val index = JSONObject(catalog.text("monarca3d/index.json"))
        val cross = catalog.byId.getValue("cardio-cross-jack")
        val star = catalog.byId.getValue("cardio-star-jump")
        assertNotEquals(index.getJSONObject(cross.id).s("file"),index.getJSONObject(star.id).s("file"))
        for (jump in listOf(cross,star)) {
            assertEquals(jump.id,index.getJSONObject(jump.id).s("clip"))
            assertTrue(jump.impact)
            assertFalse(planner.rules.compatible(jump,profile("advanced")
                .put("materials46",JSONArray())))
            assertFalse(planner.rules.compatible(jump,profile("advanced")
                .put("restrictions",obj("noImpact" to true))))
        }
        assertTrue(cross.id in ids(intervals(1,profile("intermediate"))))
        assertFalse(star.id in ids(intervals(1,profile("intermediate"))))
        assertTrue(star.id in ids(intervals(2,profile("advanced"))))
    }

    @Test fun seatedBasicIntervalsFitTenWithoutPaddingTwenty() {
        val p = profile("basic")
            .put("restrictions", obj("seatedOnly" to true, "noImpact" to true))
            .put("materials46", arr(listOf("chair")))
        fun offers(minutes: Int) = planner.generateRoutineOptions(
            "offline", "cardio", 0, minutes, "seated-dose-boundary", p, JSONObject(), date,
            avoidImpact = true, cardioIntervals = true
        )
        val short = offers(10).single { it.a("items").objects().single().s("id") == "seatedpunch" }
        val guide = planner.steps(short, p)
        assertTrue(guide.sumOf { it.i("seconds") } in 480..600)
        assertTrue(guide.filter { it.s("kind") == "rest" }.all { it.i("seconds") == 60 })
        assertTrue(guide.filter { it.s("kind") == "exercise" }.all { it.s("id") == "seatedpunch" })

        // At the existing basic cap, 6 x 20 s of work plus 5 x 60 s of
        // recovery and the 8 min opening/closing total only 15 min.
        // The 20 min option requires at least 18 min, so it must not be padded.
        assertTrue(offers(20).isEmpty())
    }

    @Test fun usefulBoxingReturnsWithoutRestoringGentleEntries() {
        val catalog = planner.catalog
        val active = catalog.activeExercises.map { it.id }.toSet()
        assertTrue(active.containsAll(setOf("seatedpunch","boxupper","boxinterval","shadowcombo",
            "jumpjack","jumpjack_short","highknees","squatstep","squatstep_short")))
        assertTrue(active.intersect(setOf("walk","fastmarch","stepjack","stepjackinterval",
            "seatedpunch_easy","seatedpunch_short","shadowcombo_easy","heelback_easy")).isEmpty())
        assertTrue(catalog.automaticExercises.any { it.id=="seatedpunch" })
        val seated = profile("basic").put("restrictions",obj("seatedOnly" to true,"noImpact" to true))
            .put("materials46",arr(listOf("chair")))
        val seatedRoutines = intervals(0,seated)
        assertEquals(setOf("seatedpunch"),ids(seatedRoutines))
        assertEquals("seatedpunch",planner.steps(seatedRoutines.single(),seated).first().s("id"))
        assertTrue(ids(intervals(0,profile("basic"))).contains("boxinterval"))
        assertTrue(ids(intervals(1,profile("intermediate"))).containsAll(setOf("boxupper","shadowcombo")))
        assertFalse(planner.rules.compatible(catalog.byId.getValue("seatedpunch"),
            seated.copyJson().put("materials46",JSONArray())))
    }

    @Test fun newCardioKeepsDistinctMotionsTiersAndUnits() {
        val catalog = planner.catalog
        val index = JSONObject(catalog.text("monarca3d/index.json"))
        val newIds = listOf("cardio-box-jab-upper","cardio-heel-flick-run","cardio-knee-hop","cardio-squat-front-punch")
        assertEquals(newIds.size,newIds.map { index.getJSONObject(it).s("file") }.distinct().size)
        assertTrue(newIds.all { index.getJSONObject(it).s("clip")==it })
        val intermediate = ids(intervals(1,profile("intermediate")))
        assertTrue(intermediate.containsAll(listOf("cardio-box-jab-upper","cardio-heel-flick-run")))
        assertFalse("cardio-knee-hop" in intermediate)
        assertTrue("cardio-knee-hop" in ids(intervals(2,profile("advanced"))))
        val noImpact = ids(intervals(2,profile("advanced"),avoidImpact=true))
        assertTrue("cardio-box-jab-upper" in noImpact)
        assertFalse("cardio-heel-flick-run" in noImpact || "cardio-knee-hop" in noImpact)
        val squatJab = catalog.byId.getValue("cardio-squat-front-punch")
        assertTrue(CardioProgression.allowsWork(squatJab))
        assertEquals("reps",planner.libraryDose(squatJab,profile("basic"),"cardio").s("unit"))
    }

    @Test fun addedFloorOptionsRespectWristAndLandingRestrictions() {
        val catalog = planner.catalog
        val index = JSONObject(catalog.text("monarca3d/index.json"))
        val stepback = catalog.byId.getValue("cardio-stepback-thrust")
        val cross = catalog.byId.getValue("cardio-cross-body-climber")
        val additions = listOf(stepback,cross)
        assertEquals(2,additions.map { index.getJSONObject(it.id).s("file") }.distinct().size)
        assertTrue(additions.all { index.getJSONObject(it.id).s("clip")==it.id })
        val noImpact = profile("advanced").put("restrictions",obj("noImpact" to true))
        assertTrue(planner.rules.compatible(stepback,noImpact))
        assertTrue(planner.rules.compatible(cross,noImpact))
        val noWrist = profile("advanced").put("restrictions",obj("noWrist" to true))
        assertFalse(planner.rules.compatible(stepback,noWrist))
        assertFalse(planner.rules.compatible(cross,noWrist))
        assertTrue(CardioProgression.allowsWork(stepback))
        assertEquals("reps",planner.libraryDose(stepback,noImpact,"cardio").s("unit"))
        assertTrue(cross.id in ids(intervals(1,profile("intermediate"))))
        assertFalse(stepback.id in ids(intervals(1,profile("intermediate"))))
    }

    @Test fun shuttlePreservesSpaceConesAndImpactRestrictions() {
        val p = profile("advanced").apply { put("materials46",arr(listOf("space"))) }
        assertFalse("new46-shuttle" in ids(intervals(2,p)))
        val safe = ids(intervals(2,profile("advanced"),avoidImpact=true))
        assertTrue(safe.toString(), "fastfeet" in safe)
        assertTrue(safe.all { !planner.catalog.byId.getValue(it).impact })
    }

    @Test fun routineWarmupBeginsAtTrotAndCooldownRemainsEasy() {
        val p = profile("basic")
        val main = planner.catalog.automaticExercises.first { it.type=="upper" &&
            it.unit == "reps" && planner.rules.compatible(it,p) }
        val routine = obj("autoRoutineExtras" to true,
            "items" to arr(listOf(obj("id" to main.id,"target" to 8,"sets" to 1))))
        val normal = planner.steps(routine,p)
        assertEquals("preparation",normal.first().s("kind"))
        assertEquals("jog",normal.first().s("id"))
        assertEquals("cooldown",normal.last().s("kind"))
        assertFalse(planner.catalog.byId.getValue(normal.last().s("id")).impact)
        val safe = p.copyJson().put("restrictions",obj("noImpact" to true))
        val protected = planner.steps(routine,safe)
        assertEquals("fastfeet",protected.first().s("id"))
    }

    @Test fun jumpOptionDefaultsOnButNeverOverridesLowImpactOrTechnicalRequirements() {
        val fresh = profile("advanced").put("capabilities46",JSONArray())
        val jog = planner.catalog.byId.getValue("jog")
        val squatJump = planner.catalog.byId.getValue("squatjump")
        val technicalSkip = planner.catalog.byId.getValue("new46-askip")
        assertTrue(JumpPreference.permits(fresh))
        assertTrue(planner.rules.compatible(jog,fresh))
        assertTrue(planner.rules.compatible(squatJump,fresh))
        assertFalse(planner.rules.compatible(technicalSkip,fresh))
        val learner = fresh.copyJson().put("difficulty","basic")
        assertFalse(planner.rules.compatible(squatJump,learner))
        val easyJack = planner.catalog.byId.getValue("jumpjack_short")
        for (level in listOf("basic","intermediate","advanced")) {
            for (rank in listOf("E","D","C","B","A","S")) {
                val samePermission = fresh.copyJson().put("difficulty",level).put("hunterRank",rank)
                assertTrue("level=$level rank=$rank",planner.rules.compatible(easyJack,samePermission))
                samePermission.put("restrictions",obj("noImpact" to true))
                assertFalse(planner.rules.compatible(easyJack,samePermission))
            }
        }
        val optedOut = fresh.copyJson().put("restrictions",obj("noImpact" to true))
        assertFalse(planner.rules.compatible(jog,optedOut))
        assertFalse(planner.rules.compatible(squatJump,optedOut))
        val restricted = fresh.copyJson().put("physicalLimits",obj("noImpact" to true))
        assertFalse(planner.rules.compatible(jog,restricted))
        assertTrue(ids(intervals(2,optedOut)).all { !planner.catalog.byId.getValue(it).impact })
        val starter = CardioProgression.warmup(planner.catalog,planner.rules,optedOut)
        assertEquals("fastfeet",starter?.id)
    }

    @Test fun countedCardioRemainsRepsAndDoesNotEnterTimedIntervals() {
        val basic = planner.catalog.byId.getValue("squatstep")
        val advanced = planner.catalog.byId.getValue("new46-burpee")
        assertTrue(CardioProgression.allowsWork(basic))
        assertTrue(CardioProgression.allowsWork(advanced))
        assertEquals("reps",planner.libraryDose(basic,profile("basic"),"cardio").s("unit"))
        assertEquals("reps",planner.libraryDose(advanced,profile("advanced"),"cardio").s("unit"))
        assertFalse("new46-burpee" in ids(intervals(2,profile("advanced"))))
    }

    @Test fun normalCardioAndChallengesDontSelectPreparationOnlyRows() {
        val p = profile("basic")
        val technical = MonarchProfileAdapter.from(p,date)!!
        val source = planner.planningSource(p)
        val extra = planner.challengeCardio(listOf(obj("id" to "pushup")),p,technical,source,date.toString())
        assertTrue(extra.toString(),extra.isNotEmpty())
        assertTrue(extra.all{ CardioProgression.allowsWork(planner.catalog.byId.getValue(it.s("id"))) })
        assertNull(source.byId("walk"))
        assertNotNull(planner.catalog.byId["walk"])
        val routines = planner.generateRoutineOptions("offline","cardio",0,20,"normal",p,JSONObject(),date)
        assertTrue(routines.toString(),routines.isNotEmpty())
        assertTrue(ids(routines).all { CardioProgression.allowsWork(planner.catalog.byId.getValue(it)) })
    }
}
