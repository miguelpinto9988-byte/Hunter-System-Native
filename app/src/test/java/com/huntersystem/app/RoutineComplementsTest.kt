package com.huntersystem.app

import com.huntersystem.app.planning.*
import org.json.JSONArray
import java.time.LocalDate
import org.junit.Assert.*
import org.junit.Test
import java.io.File

class RoutineComplementsTest {
    private val catalog = Catalog(loader = { File("src/main/assets", it).readText() })
    private val planner = Planner(catalog, Rules(catalog))
    private fun profile(mode: String) =
        JSONArray(javaClass.classLoader!!.getResource("groups-golden.json")!!.readText())
            .objects()[7].o("p").copyJson().put("blockMode22", mode).put("restSeconds", 60)
    private fun day() = obj("date" to "2026-12-06", "autoRoutineExtras" to true,
        "unifiedPlanning" to true, "progressCategory" to "tren_inferior",
        "items" to arr(listOf("chair", "goblet", "squatstep").map {
            obj("id" to it, "sets" to 2, "target" to 8, "unit" to "reps")
        }))

    @Test fun roundsUseMobilityBeforeFullRestAndTwoDifferentCardioExercises() {
        val steps = planner.steps(day(), profile("rounds"))
        assertEquals(listOf("preparation", "exercise", "exercise", "exercise",
            "mobility", "rest", "exercise", "exercise", "exercise", "cooldown"),
            steps.map { it.s("kind") })
        assertTrue(steps[4].s("id") in setOf("hipcircle", "ankle"))
        assertEquals(60, steps[5].i("seconds"))
        assertNotEquals(steps.first().s("id"), steps.last().s("id"))
        assertFalse(steps[4].has("itemIndex"))
    }

    @Test fun exerciseOrderAddsOneLightPauseAfterSecondCompletedExercise() {
        val actual = planner.steps(day(), profile("exercise"))
        val mobility = actual.indexOfFirst { it.s("kind") == "mobility" }
        assertTrue(mobility > 0)
        assertEquals(1, actual.count { it.s("kind") == "mobility" })
        assertEquals("goblet", actual[mobility-1].s("id"))
        assertEquals(1, actual[mobility-1].i("setIndex"))
        assertTrue(actual[mobility].i("seconds") in 10..15)
        assertEquals("rest", actual[mobility+1].s("kind"))
        assertEquals(5, actual.count { it.s("kind") == "rest" && it.i("seconds") == 60 })
        assertEquals(6, actual.count { it.s("kind") == "exercise" })
    }
    @Test fun calendarOffersOnlyTheThreeStrengthCategoriesAndRest() {
        assertEquals(listOf(0,1,2,5), selectableWeekCategories)
        assertEquals(listOf(1,2,5,0), selectableWeekCategories.map(::nextSelectableWeekCategory))
        // A saved legacy day is not rewritten on read; changing it picks an allowed value.
        assertEquals(0, nextSelectableWeekCategory(3))
        assertEquals(0, nextSelectableWeekCategory(4))
    }

    @Test fun challengeExtrasAreStableAndRespectStrengthItemCountAndEligibleGear() {
        val p=profile("exercise").put("difficulty","basic").put("experience","beginner")
        val date=LocalDate.parse("2026-12-06")
        val adapted=TrainingProfile(Experience.BEGINNER,date.minusDays(10),List(7){2},
            equipment=setOf("body"),dailyLimit=5)
        val source=object: ActivityRepositoryInterface {
            override val revision="cardio-fixture"
            override fun all()=listOf("jog","fastfeet","gym-bike30","walk").map { id ->
                ActivityMetadata(id,Category.CARDIO,"family-$id","type-$id",1,
                    Intensity.LOW,if(id=="gym-bike30")setOf("gym","bike") else emptySet(),"fixture",
                    false,true,workUnit=VolumeUnit.SECONDS)
            }
        }
        val main=day().a("items").objects()
        val extra=planner.challengeCardio(main,p,adapted,source,date.toString())
        assertEquals(3,main.size)
        assertEquals(1,extra.size)
        assertTrue(extra.single().b("cardioExtra"))
        assertEquals("sec",extra.single().s("unit"))
        assertTrue(extra.single().s("id") in setOf("jog","fastfeet"))
        assertEquals(extra.toString(),planner.challengeCardio(main,p,adapted,source,date.toString()).toString())
        assertTrue(planner.challengeCardio(emptyList(),p,adapted,source,date.toString()).isEmpty())
    }
}
