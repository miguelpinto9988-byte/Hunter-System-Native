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

    @Test fun generatorOffersTrotThenJacksThenShuttle() {
        val beginner = ids(intervals(0,profile("basic")))
        val intermediate = ids(intervals(1,profile("intermediate")))
        val advanced = ids(intervals(2,profile("advanced")))
        assertTrue(beginner.toString(), "jog" in beginner)
        assertFalse("jumpjack" in beginner)
        assertTrue(intermediate.toString(), "jumpjack" in intermediate)
        assertFalse("new46-shuttle" in intermediate)
        assertTrue(advanced.toString(), "new46-shuttle" in advanced)
        for (exerciseId in beginner+intermediate+advanced) {
            assertTrue(CardioProgression.allowsWork(planner.catalog.byId.getValue(exerciseId)))
        }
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
