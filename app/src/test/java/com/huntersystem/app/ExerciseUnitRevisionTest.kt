package com.huntersystem.app

import org.json.JSONObject
import org.junit.Assert.*
import org.junit.Test
import java.io.File

class ExerciseUnitRevisionTest {
    private val catalog = Catalog(loader = { File("src/main/assets", it).readText() })
    private val planner = Planner(catalog, Rules(catalog))
    private val corrected = setOf(
        "pau-altpress", "pau-overtriceps", "pau-arnold", "pau-lateralcurl", "pau-curlcombo",
        "pau-raisecombo", "pau-standingfly", "pau-presscombo", "pau-kickback", "pau-plankup",
        "pau-pushchild", "pau-armworld", "pau-armcircle-f", "pau-armcircle-b", "pau-armupdown",
        "pau-armpulses", "pau-armfly", "pau-armsback", "pau-armraise", "pau-armcurl",
        "home-hip909030", "home-hip909030-hold30", "home-hip909030-ecc30",
        "home-wallangel30", "home-wallangel30-hold30", "home-wallangel30-ecc30", "new46-sidepallof", "squatstep"
    )

    @Test fun reviewedUnitsAreExplicitAndTimedActivitiesRemainTimed() {
        assertEquals(1152, catalog.libraryExercises.size)
        val nativeUnits = mapOf(
            "cardio-cross-jack" to "sec", "cardio-star-jump" to "sec",
            "cardio-box-jab-upper" to "sec", "cardio-heel-flick-run" to "sec",
            "cardio-knee-hop" to "sec", "cardio-squat-front-punch" to "reps",
            "cardio-stepback-thrust" to "reps", "cardio-cross-body-climber" to "sec"
        )
        assertEquals(nativeUnits, catalog.exercises.filter { it.id in CardioProgression.nativeAdditionIds }
            .associate { it.id to it.unit })
        assertEquals(catalog.libraryExercises.size + nativeUnits.size, catalog.exercises.size)
        assertEquals(corrected, catalog.exercises.filter {
            it.raw.s("unitBeforeReview") == "sec"
        }.map { it.id }.toSet())
        assertEquals(143, catalog.libraryExercises.count { it.unit == "sec" })
        // Four toe-mobility exercises were explicitly retired in V141.
        assertEquals(1009, catalog.libraryExercises.count { it.unit == "reps" })
        assertEquals(149, catalog.exercises.count { it.unit == "sec" })
        assertEquals(1011, catalog.exercises.count { it.unit == "reps" })
        for (id in corrected) {
            val e = catalog.byId.getValue(id)
            assertEquals(id, "reps", e.unit)
            assertTrue(id, e.raw.s("repetitionCounting").isNotBlank())
            assertTrue(id, e.raw.a("repRange19").optInt(1) <= 16)
            val p = obj("age" to 25, "difficulty" to "intermediate", "experience" to "regular",
                "equipment" to "db", "trainingScale" to 1)
            val item = planner.libraryDose(e,p,if(e.type=="mobility")"recovery" else "strength")
            assertEquals(id,"reps",item.s("unit"))
            assertTrue(id,item.i("target") in 1..e.raw.a("repRange19").optInt(1))
            val steps = planner.steps(obj("items" to arr(listOf(item.put("sets",1))),
                "unifiedPlanning" to true), p)
            assertEquals(id,"reps",steps.single().s("unit"))
            assertTrue(steps.single().i("seconds") > 0)
        }
        for (id in listOf("plank", "wallsit", "curlhold", "new46-lsit", "elite4120-vsit",
            "new46-ringturnout", "hs379-isobiceps", "farmerwalk", "walk", "jumpjack",
            "gym-bike30", "hamstretch", "breathing")) {
            assertEquals(id,"sec",catalog.byId.getValue(id).unit)
        }
        val affected = catalog.routines.flatMap { it.a("items").objects() }
            .filter { it.s("id") in corrected }
        assertTrue(affected.isNotEmpty())
        for(item in affected) {
            val e = catalog.byId.getValue(item.s("id"))
            assertEquals(e.id,"reps",item.s("unit"))
            assertTrue(e.id,item.i("target") in 1..e.raw.a("repRange19").optInt(1))
        }
    }

    @Test fun routinePrescribesMountainClimbersByPurposeWithoutConvertingHistory() {
        val mountain = catalog.byId.getValue("mountain")
        val normal = obj("age" to 25, "difficulty" to "intermediate", "experience" to "regular",
            "goal" to "strength", "trainingScale" to 1)
        val cardio = normal.copyJson().put("goal", "endurance")
        val reps = planner.libraryDose(mountain, normal, "cardio").put("sets", 1)
        val seconds = planner.libraryDose(mountain, cardio, "cardio").put("sets", 1)
        assertEquals("reps", reps.s("unit"))
        assertTrue(reps.i("target") in 1..12)
        assertEquals("sec", seconds.s("unit"))
        assertTrue(seconds.i("target") >= 25)
        for (item in listOf(reps, seconds)) {
            val step = planner.steps(obj("items" to arr(listOf(item)),
                "unifiedPlanning" to true), normal).single()
            assertEquals(item.s("unit"), step.s("unit"))
            assertEquals(item.i("target"), step.i("target"))
        }
        val saved = seconds.copyJson()
        ExerciseUnitRevision.reviseItem(saved, mountain, false)
        assertEquals(seconds.toString(), saved.toString())
        assertEquals("reps", catalog.byId.getValue("squatstep").unit)
        assertEquals("sec", catalog.byId.getValue("squatstep_short").unit)
        assertEquals("sec", planner.libraryDose(catalog.byId.getValue("plank"), normal, "strength").s("unit"))
    }

    private fun item(done:Boolean=false, unit:String?=null):JSONObject =
        obj("id" to "pau-lateralcurl","sets" to 1,"target" to 30,
            "actual" to arr(listOf(obj("done" to done,"value" to 30,"kg" to if(done) 5 else 0))))
            .apply { if(unit!=null) put("unit",unit) }

    @Test fun pendingPrescriptionConvertsButConfirmedSecondsAreNotReinterpreted() {
        val past=item(true);val started=item(true);val pending=item()
        val planned=item();val futureAlreadyReps=item(unit="reps").put("target",8)
        val explicitCircuit=item()
        val state=obj("logs" to obj("2026-12-05" to obj("items" to arr(listOf(past))),
            "2026-12-06" to obj("items" to arr(listOf(started))),
            "2026-12-07" to obj("items" to arr(listOf(pending)))),
            "cycles" to arr(listOf(obj("days" to arr(listOf(
                obj("date" to "2026-12-07","items" to arr(listOf(planned))),
                obj("date" to "2026-12-08","items" to arr(listOf(futureAlreadyReps))),
                obj("date" to "2026-12-09","items" to arr(listOf(explicitCircuit)),
                    "sourceSequence" to obj("steps" to arr(emptyList<Any>())))
            ))))))
        val active: (JSONObject?) -> Boolean = { log ->
            log?.a("items")?.objects().orEmpty().any { it.a("actual").objects().any { a -> a.b("done") } }
        }
        ExerciseUnitRevision.migrate(state,catalog,"2026-12-06",active)
        for (e in listOf(past,started,explicitCircuit)) {
            assertEquals("sec",e.s("unit"))
            assertEquals(30,e.i("target"))
            assertEquals(30,e.a("actual").getJSONObject(0).i("value"))
        }
        for(e in listOf(pending,planned)) {
            assertEquals("reps",e.s("unit"))
            assertEquals(7,e.i("target"))
            assertEquals(7,e.a("actual").getJSONObject(0).i("value"))
        }
        assertEquals(8,futureAlreadyReps.i("target"))
        val before=state.toString()
        ExerciseUnitRevision.migrate(state,catalog,"2026-12-06",active)
        assertEquals(before,state.toString())
    }

    @Test fun timedLoadEvidenceCannotBecomeRepetitionEvidence() {
        val e=catalog.byId.getValue("pau-lateralcurl")
        val prior=item(true,"sec")
        val actual=prior.a("actual").getJSONObject(0)
        NativeLoadReferences.record(actual,e,"",7.5)
        val logs=obj("2026-12-05" to obj("complete" to true,"items" to arr(listOf(prior))))
        val review=NativeLoadReferences.review(logs,"2026-12-06",obj("unit" to "reps"),e,
            "",emptyList(),com.huntersystem.app.planning.Category.UPPER,false)
        assertNull(review.rememberedKg)
        assertNull(review.candidateKg)
    }
}
