package com.huntersystem.app

import com.huntersystem.app.planning.Category
import com.huntersystem.app.planning.DailyMission
import com.huntersystem.app.planning.ProfileSignature
import java.io.File
import org.json.JSONArray
import java.time.LocalDate
import org.junit.Assert.*
import org.junit.Test

class ExerciseTaxonomyTest {
    private val catalog = Catalog(loader = { File("src/main/assets", it).readText() })
    private val rules = Rules(catalog)
    private val today = LocalDate.parse("2026-11-16")
    private val profile = obj("name" to "Auditoría", "age" to 30, "difficulty" to "basic",
        "bodyAvailable" to true, "dailyMissions" to 3, "minutes" to 30)

    @Test fun everyTempoAndDurationVariantUsesItsBaseCatalogFamily() {
        val temporalVariants=catalog.activeExercises.filter {
            it.raw.s("variant") in setOf("pause","controlled","slow","short","easy") ||
                it.raw.s("variantDescription").lowercase().startsWith("variante de cadencia propia") ||
                it.raw.s("variantDescription").lowercase().let{description->
                    (description.contains("segundo")||description.contains("pausa")||description.contains("retorno lento"))&&
                        !description.contains("trayectoria 2d")
                }
        }
        assertTrue(temporalVariants.isNotEmpty())
        val mismatches=temporalVariants.mapNotNull { variant ->
            val base=catalog.originalExercise(variant.raw.s("baseId"))
            if(base==null||routineCatalogFamily(catalog,base.id)!=routineCatalogFamily(catalog,variant.id))
                "${variant.id} → ${variant.raw.s("baseId")}" else null
        }
        assertTrue("Variantes temporales fuera de la familia base: ${mismatches.take(12)}",mismatches.isEmpty())
        assertTrue(temporalVariants.all { variant ->
            catalog.routineFamily(variant.id)==catalog.routineFamily(variant.raw.s("baseId")) &&
                catalog.originalExercise(catalog.routineFamily(variant.id))!=null
        })
        assertEquals(catalog.routineFamily("kneepush"),catalog.routineFamily("kneepush-control18"))
        val trajectoryTempoFamilies=mapOf(
            "curl-pause19" to "curl",
            "singlebridge-pause19" to "singlebridge",
            "skater-stick19" to "skaterhop",
            "lateral-pause19" to "lateral",
            "pushup-control19" to "pushup",
            "singlecalf-pause19" to "singlecalf"
        )
        val catalogTrajectoryTempoIds=catalog.activeExercises.filter { exercise ->
            exercise.raw.s("variantDescription").lowercase().startsWith("variante propia con trayectoria 2d") &&
                exercise.raw.i("tempoSeconds18")>0
        }.map { it.id }.toSet()
        assertEquals("La lista de variantes temporales con recorrido propio debe cubrir el catálogo",
            trajectoryTempoFamilies.keys, catalogTrajectoryTempoIds)
        trajectoryTempoFamilies.forEach { (variant, base) ->
            assertEquals("$variant must share the base routine family",
                catalog.routineFamily(base), catalog.routineFamily(variant))
        }
        assertEquals(catalog.routineFamily("bird"),catalog.routineFamily("birdcontrolled"))
        assertEquals(catalog.routineFamily("row"),catalog.routineFamily("rowhold"))
        assertEquals(catalog.routineFamily("standingabduct"),catalog.routineFamily("abductcontrolled"))
    }

    @Test fun catalogFocusSeparatesMobilityAndHoldsFromDynamicTraining() {
        fun includes(focus: CatalogFocus, id: String): Boolean {
            val exercise = checkNotNull(catalog.originalExercise(id))
            return focus.includes(exercise, catalog.classification(id)?.category)
        }
        assertTrue(includes(CatalogFocus.MOBILITY, "neck"))
        assertFalse(includes(CatalogFocus.DYNAMIC, "neck"))
        assertFalse(includes(CatalogFocus.DYNAMIC, "plank"))
        assertTrue(includes(CatalogFocus.ALL, "plank"))
        assertTrue(includes(CatalogFocus.DYNAMIC, "home-plankjack30"))
        assertTrue(includes(CatalogFocus.DYNAMIC, "goblethold"))
        assertTrue(includes(CatalogFocus.DYNAMIC, "farmerwalk"))
        assertTrue(includes(CatalogFocus.POWER, "new46-kbswing"))
        assertFalse(includes(CatalogFocus.IMPACT, "new46-kbswing"))
        assertTrue(includes(CatalogFocus.IMPACT, "squatjump"))
    }


    @Test fun csvAndExplicitNativeAdditionsShareOneLibraryAndRetiredIdsRemainReadable() {
        val displayed = catalog.activeExercises.map { it.id }.toSet()
        val csv = catalog.libraryExercises.map { it.id }.toSet()
        val automatic = catalog.automaticExercises.map { it.id }.toSet()
        assertEquals(1152, csv.size)
        assertEquals(CardioProgression.nativeAdditionIds, catalog.exercises.map { it.id }.toSet() - csv)
        assertTrue(displayed.containsAll(CardioProgression.nativeAdditionIds))
        assertFalse("walk" in displayed)
        assertNotNull(catalog.byId["walk"])
        assertEquals(36, catalog.libraryExercises.count { it.raw.b("reactivatedV4120") })
        assertTrue(displayed.containsAll(automatic))
        for (id in listOf("gym-bike30-ecc30", "performance-outdoor-run", "hx_core_0193", "sport-futbol-sole")) {
            val exercise = catalog.byId.getValue(id)
            if (id=="gym-bike30-ecc30") {
                assertTrue(id in displayed)
            } else {
                assertTrue(id !in displayed && catalog.blockedNewSelection(exercise))
                assertNull(catalog.classification(id))
            }
        }
        assertTrue(catalog.libraryExercises.filter(catalog::technicalOnly).none { it.id in automatic })
    }

    @Test fun intervalsUseDeclaredEquipmentAndFitTheTimeWindow() {
        val planner = Planner(catalog, rules)
        val home = profile.copyJson().put("difficulty", "intermediate")
            .put("materials46", arr(listOf("space", "jumprope")))
            .put("capabilities46", arr(listOf("landing"))).put("intensityPreference", "moderada")
        fun offers(p: org.json.JSONObject, mode: String, avoidImpact: Boolean = false, intervals: Boolean = true) =
            planner.generateRoutineOptions(mode, "cardio", 1, 15, "test", p, obj(), today,
                avoidImpact = avoidImpact, cardioIntervals = intervals)
        val outdoors = offers(home, "offline")
        val ids = outdoors.flatMap { it.a("items").objects() }.map { it.s("id") }
        assertTrue("jog" in ids)
        assertTrue("performance-outdoor-run" !in ids)
        val jumpRope = catalog.byId.getValue("new46-jumpropealt")
        assertFalse("new46-jumpropealt" in ids)
        assertEquals("reps", planner.libraryDose(jumpRope, home, "cardio").s("unit"))
        assertTrue(rules.compatible(jumpRope, home))
        assertFalse(rules.compatible(jumpRope, home.copyJson().put("materials46", arr(listOf("space")))))
        val lowImpact = offers(home, "offline", avoidImpact = true)
            .flatMap { it.a("items").objects() }.map { catalog.byId.getValue(it.s("id")) }
        assertTrue(lowImpact.isNotEmpty())
        assertTrue(lowImpact.all { !it.impact && !it.power })
        assertTrue("new46-askip" in ids)
        val withoutLanding = offers(home.copyJson().put("capabilities46", arr(emptyList<String>())), "offline")
            .flatMap { it.a("items").objects() }.map { it.s("id") }
        assertTrue("jog" in withoutLanding)
        assertFalse("new46-askip" in withoutLanding)
        val gym = home.copyJson().put("equipment", "gym").put("gymEquipment23", arr(listOf("rower")))
        val gymIntervals = offers(gym, "gym", avoidImpact = true)
        assertEquals(listOf("gym-row-erg23"), gymIntervals.flatMap { it.a("items").objects() }.map { it.s("id") })
        assertTrue(offers(gym, "gym", intervals = false).isNotEmpty())
        for ((routine, compatibleProfile) in outdoors.map { it to home } + gymIntervals.map { it to gym }) {
            val steps = planner.steps(routine, compatibleProfile)
            assertEquals("preparation", steps.first().s("kind"))
            assertEquals("cooldown", steps.last().s("kind"))
            assertTrue(steps.count { it.s("kind") == "exercise" } >= 2)
            assertTrue(steps.filter { it.s("kind") == "exercise" }.all { it.s("unit") == "sec" })
            assertTrue(planner.minutes(routine, compatibleProfile) <= 15)
        }
        assertEquals(Category.MOBILITY, catalog.classification("new46-bentcalfstretch")?.category)
        assertEquals(Category.MOBILITY, catalog.classification("new46-hip9090lift")?.category)
        assertTrue(catalog.byId.getValue("performance-weighted-pullup").recordsExternalLoad)
    }

    @Test fun calisthenicsProgressionsStayInTheLibraryAndContinuousRunningIsOptIn() {
        val ids = listOf("performance-ring-false-grip", "performance-ring-transition",
            "performance-strict-ring-muscle-up", "performance-advanced-tuck-lever", "performance-one-leg-lever")
        assertTrue(ids.all { id -> catalog.originalExercise(id) == null && id in catalog.byId })
        assertTrue(ids.none { id -> catalog.automaticExercises.any { it.id == id } })
        assertEquals(listOf("performance-ring-transition"),
            performanceProgressions.getValue("performance-ring-false-grip").nextIds.toList())
        assertEquals(listOf("performance-advanced-tuck-lever"),
            performanceProgressions.getValue("new46-tucklever").nextIds.toList())
        assertTrue(performanceProgressions.values.flatMap { it.nextIds.toList() }.all {
            catalog.byId[it] != null
        })
        val planner = Planner(catalog, rules)
        val home = profile.copyJson().put("difficulty", "intermediate")
            .put("materials46", arr(listOf("space"))).put("capabilities46", arr(listOf("landing")))
        fun running(level: Int, profile: org.json.JSONObject, avoidImpact: Boolean = false) =
            planner.generateRoutineOptions("offline", "cardio", level, 15, "test", profile,
                obj(), today, avoidImpact = avoidImpact, cardioContinuous = true)
        val routine = running(1, home).single()
        val steps = planner.steps(routine, home)
        assertEquals(listOf("preparation", "exercise", "cooldown"), steps.map { it.s("kind") })
        assertEquals("jog", steps[1].s("id"))
        assertEquals(420, steps[1].i("seconds"))
        assertEquals(15, planner.minutes(routine, home))
        val beginner = home.copyJson().put("difficulty", "basic")
        assertEquals("jog", running(0, beginner).single().a("items").objects().single().s("id"))
        assertTrue(running(1, home, avoidImpact = true).isEmpty())
        assertTrue(running(1, home.copyJson().put("materials46", arr(emptyList<String>()))).isEmpty())
    }

    @Test fun gymAndDumbbellAdditionsRequireTheirActualEquipment() {
        val planner = Planner(catalog, rules)
        val dumbbells = profile.copyJson().put("difficulty", "intermediate").put("equipment", "db")
            .put("dumbbellsAvailable", true).put("bench", true).put("step", true)
        val row = catalog.byId.getValue("performance-db-chest-supported-row")
        val step = catalog.byId.getValue("performance-db-step-up")
        val deadlift = catalog.byId.getValue("performance-high-handle-trapbar-deadlift")
        assertTrue(rules.materialReasons(row, dumbbells).isNotEmpty())
        dumbbells.put("materials46", arr(listOf("inclinebench")))
        assertTrue(rules.materialReasons(row, dumbbells).isEmpty())
        assertTrue(rules.materialReasons(step, dumbbells).isEmpty())
        assertTrue(rules.materialReasons(step, dumbbells.copyJson().put("step", false)).isNotEmpty())
        assertTrue(rules.materialReasons(row, dumbbells.copyJson().put("dumbbellsAvailable", false)).isNotEmpty())
        assertTrue(rules.materialReasons(deadlift, dumbbells).isNotEmpty())
        val gym = profile.copyJson().put("difficulty", "intermediate").put("equipment", "gym")
        gym.put("materials46", arr(listOf("trapbar")))
        assertTrue(rules.materialReasons(deadlift, gym).isNotEmpty())
        gym.put("materials46", arr(listOf("trapbar", "plate")))
        assertTrue(rules.materialReasons(deadlift, gym).isEmpty())
        assertTrue(catalog.byId.getValue("hx_lower_0002").raw.b("sourceOnly"))
        assertTrue(catalog.blockedNewSelection(deadlift))
        assertNull(planner.planningSource(gym).byId(deadlift.id))
        gym.put("gymEquipment23", arr(listOf("skierg"))).put("intensityPreference", "moderada")
        fun intervals(p: org.json.JSONObject) =
            planner.generateRoutineOptions("gym", "cardio", 1, 15, "test", p, obj(), today,
                avoidImpact = true, cardioIntervals = true)
        val routine = intervals(gym).single()
        assertEquals("gym-skierg30", routine.a("items").objects().single().s("id"))
        assertTrue(planner.steps(routine, gym).any { it.s("id") == "gym-skierg30" && it.s("unit") == "sec" })
        assertTrue(intervals(gym.copyJson().put("intensityPreference", "baja")).none {
            it.a("items").objects().any { item -> item.s("id") == "gym-skierg30" }
        })
        assertTrue(intervals(gym.copyJson().put("gymEquipment23", arr(listOf("bike")))).none {
            it.a("items").objects().any { item -> item.s("id") == "gym-skierg30" }
        })
    }

    @Test fun onlyPublishedEssentialMobilityExercisesAreSelectable() {
        val active = catalog.exercises.mapNotNull { exercise ->
            catalog.classification(exercise.id)?.let { it.category to exercise }
        }.groupBy({ it.first }, { it.second })
        assertEquals(Category.entries.toSet(), active.keys)
        assertEquals(ExerciseTaxonomy.essentialMobility.keys.filterNot(catalog::isWithdrawn).toSet(),
            active.getValue(Category.MOBILITY).map { it.id }.toSet())
        assertNull(catalog.classification("sport-yoga-warrior3"))
        assertNotNull(catalog.byId["sport-yoga-warrior3"])
        assertNull(catalog.classification("pau-armworld"))
        assertNull(catalog.classification("wallslide"))
        assertNull(catalog.classification("sport-futbol-sole"))
        assertNull(catalog.classification("march"))
        assertEquals(Category.CARDIO, catalog.classification("jog")!!.category)
        assertEquals(Category.LOWER, catalog.classification("calf")!!.category)
        assertEquals("Empuje horizontal", catalog.classification("pushup")!!.family)
        assertEquals("Flexión abdominal", catalog.classification("curlup")!!.family)
        println(active.mapValues { it.value.size })
    }

    @Test fun activeSequencesNeverCombineCategoriesOrUseRetiredMovements() {
        for (exercise in catalog.exercises) {
            val parts = exercise.raw.a("sequenceParts").strings()
            if (parts.isEmpty()) continue
            val category = catalog.classification(exercise.id)?.category
            if (category == null) {
                assertTrue(exercise !in catalog.automaticExercises)
                continue
            }
            for (part in exercise.raw.a("sequenceParts").strings()) {
                assertEquals(exercise.id, category, catalog.classification(part)?.category)
            }
        }
        assertNull(catalog.classification("sport-seq-calistenia-wallplank-sport-ampl-wall-plus"))
    }

    @Test fun dailyPlansAndRoutineOffersStayInSelectedCategory() {
        val planner = Planner(catalog, rules)
        // Use a feasible timed request for each category, and keep the
        // separate daily/pinned plan check on the original basic profile.
        val timedProfile = JSONArray(checkNotNull(javaClass.classLoader?.getResource("groups-golden.json")).readText())
            .objects()[7].o("p").copyJson().put("experience","intermediate")
            .put("difficulty","intermediate").put("restSeconds",60)
        for (category in Category.entries) {
            val p = profile.copyJson().put("weeklyCategories", arr(List(7) { category.ordinal }))
                .put("custom_goal", "Quiero mejorar mi movilidad")
            val kind = when (category) {
                Category.MOBILITY -> "recovery"
                Category.CARDIO -> "cardio"
                else -> "strength"
            }
            val native = checkNotNull(MonarchProfileAdapter.from(p, today))
            val pinned = if (category == Category.UPPER) DailyMission(today, category,
                ProfileSignature.of(native), "catálogo anterior", listOf("wallslide"), "Propuesta antigua") else null
            val day = planner.choose(p, kind, "strict-taxonomy", date = today.toString(),
                trainingProfile = native, pinned = pinned)
            val items = day.a("items").objects()
            assertTrue("$category: ${day.s("blocked")}", items.isNotEmpty())
            assertTrue(items.all { catalog.classification(it.s("id"))?.category == category })
            val offerProfile = if (category==Category.CARDIO) timedProfile.copyJson()
                .put("equipment","body").put("intensityPreference","moderate").put("bodyAvailable",true)
                else timedProfile
            val count = if (category==Category.MOBILITY) 6 else 3
            val offers = planner.generateRoutineOptions("offline", category.code, 1, 10, "strict-taxonomy",
                offerProfile, obj(), today, requestedCount=count)
            assertTrue("Sin rutinas para $category", offers.isNotEmpty())
            assertTrue(offers.all { offer ->
                val rows=offer.a("items").objects()
                rows.size==count && rows.all { catalog.classification(it.s("id"))?.category==category } &&
                    planner.steps(offer,offerProfile).sumOf { it.i("seconds") } in 480..600
            })
        }
    }
}
