package com.huntersystem.app

import android.content.Context
import androidx.test.core.app.ApplicationProvider
import com.huntersystem.app.planning.Category
import com.huntersystem.app.planning.RoutineDurationPolicy
import java.time.LocalDate
import org.json.JSONObject
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

/**
 * Contract matrix for the three routine generators.
 *
 * The profile UI has independent controls, so this suite deliberately tests
 * their Cartesian core (goal, level, equipment, category and duration) and
 * then crosses every remaining control with every generator.  The result is
 * an executable matrix instead of a handful of hand-picked screenshots.
 */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [35])
class GeneratorProfileCombinationMatrixTest {
    private val day = LocalDate.of(2026, 12, 7)
    private val generators = listOf("perfil", "offline", "gym")
    private val categories = listOf(
        "upper" to Category.UPPER,
        "core" to Category.CENTRAL,
        "lower" to Category.LOWER,
        "mobility" to Category.MOBILITY,
        "cardio" to Category.CARDIO
    )
    private val levels = listOf(
        "basic" to 0,
        "intermediate" to 1,
        "advanced" to 2
    )
    private val goals = listOf(
        "build" to "muscle",
        "fitness" to "endurance",
        "athletic" to "athletic",
        "movement" to "mobility",
        "habit" to "general",
        "adapted" to "returning"
    )
    private val equipmentModes = listOf("body", "db", "gym")
    private val durations = listOf(10, 15, 20, 30, 45, 60)
    private val rests = listOf(30, 60, 90)
    private val formats = listOf("rounds", "exercise")
    private val filterMasks = 0..3 // none, no-impact, no-load, both
    private val counts = listOf(1, 3, 5, 7)

    private data class RunSummary(var total: Int = 0, var generated: Int = 0, var unavailable: Int = 0)

    private val slice = System.getProperty("hunter.matrix.slice", "").takeIf { it.isNotBlank() }
    private fun includes(flow: String, level: String) = slice == null || slice == "$flow-$level"

    private fun equipment(store: NativeStore, mode: String): List<String> = when (mode) {
        "gym" -> store.catalog.automaticExercises.filter { it.gym }
            .flatMap { it.gymRequirements + it.equipmentKeys }.distinct()
        "db" -> listOf("mat", "wall", "chair", "step", "db")
        else -> listOf("mat", "wall", "chair", "step")
    }

    private fun profile(
        store: NativeStore,
        mode: String,
        category: Category,
        level: String,
        goal: Pair<String, String>,
        minutes: Int,
        rest: Int = 60,
        format: String = "exercise",
        filterMask: Int = 0,
        count: Int = 3
    ): JSONObject {
        val materials = equipment(store, mode)
        val categoryKey = when (category) {
            Category.UPPER -> "upper"
            Category.CENTRAL -> "core"
            Category.LOWER -> "lower"
            Category.MOBILITY -> "mobility"
            Category.CARDIO -> "cardio"
        }
        val noImpact = filterMask and 1 != 0
        val noLoad = filterMask and 2 != 0
        return obj(
            "name" to "Matriz de generadores",
            "age" to 30,
            "height" to 175,
            "weight" to 75,
            "gender" to "unspecified",
            "equipment" to mode,
            "bodyAvailable" to true,
            "dumbbellsAvailable" to (mode != "body"),
            "dumbbellWeightsKg" to arr(listOf(2.0, 4.0, 6.0)),
            "materials46" to arr(materials),
            "gymEquipment23" to arr(if (mode == "gym") materials else emptyList<String>()),
            "bench" to true,
            "step" to true,
            "restSeconds" to rest,
            "experience" to level,
            "difficulty" to level,
            "intensityPreference" to "moderada",
            "trainingScale" to 1.0,
            "hunterXpRankIndex" to when (level) { "basic" -> 0; "intermediate" -> 2; else -> 4 },
            "goalGroup" to goal.first,
            "goal" to goal.second,
            "finalGoal" to goal.first,
            "finalTarget" to goal.second,
            "profileObjective" to goal.first,
            "custom_goal" to goal.first,
            "trainingMode" to "routines",
            "minutes" to minutes,
            "routineExerciseCount" to count,
            "automaticRoutineCount" to true,
            "blockMode22" to format,
            "optionalFiltersEnabled" to true,
            "optionalTrainingFilters" to obj("noImpact" to noImpact, "noLoad" to noLoad),
            "restrictions" to JSONObject(),
            "health" to obj("pain" to "none"),
            "injuries" to arr(emptyList<String>()),
            "weeklyCategories" to arr(List(7) { category.ordinal }),
            "weekPlan" to arr(List(7) { "train" }),
            "weekFocus" to arr(List(7) { categoryKey }),
            "frequency" to 7
        )
    }

    private fun assertPlan(
        store: NativeStore,
        planner: Planner,
        p: JSONObject,
        plan: JSONObject,
        category: Category,
        minutes: Int,
        label: String
    ): Boolean {
        val rows = plan.a("items").objects().filterNot { it.b("cardioExtra") }
        if (rows.isEmpty()) return false
        assertEquals("$label: ejercicios repetidos", rows.size, rows.map { it.s("id") }.toSet().size)
        assertTrue("$label: categoría incorrecta", rows.all {
            store.catalog.classification(it.s("id"))?.category == category
        })
        val guide = planner.steps(plan, p)
        val seconds = guide.sumOf { it.i("seconds") }
        val band = RoutineDurationPolicy.band(minutes)
        // Profile daily missions fit under the available-time cap; routine generators
        // target the approved band because their duration is a direct control.
        val profileMission = label.startsWith("perfil/") || label.startsWith("equipment/perfil/")
        val authoredShortDose = !profileMission && category in setOf(Category.MOBILITY, Category.CARDIO) &&
            plan.b("coordinatedTimeLimitedByDose") && seconds.toLong() in 1L until band.first
        val durationOk = if (profileMission) seconds.toLong() in 1L..band.last
            else seconds.toLong() in band || authoredShortDose
        assertTrue("$label: duración=$seconds, banda=$band, shortfall=${plan.b("coordinatedTimeLimitedByDose")}", durationOk)
        if (plan.has("coordinatedSeconds")) assertEquals(label, seconds, plan.i("coordinatedSeconds"))
        assertTrue("$label: guía sin ejercicios", guide.any { it.s("kind") == "exercise" })
        return true
    }

    private fun runCase(
        store: NativeStore,
        flow: String,
        mode: String,
        categoryKey: String,
        category: Category,
        level: String,
        goal: Pair<String, String>,
        minutes: Int,
        rest: Int,
        format: String,
        filterMask: Int,
        count: Int,
        summary: RunSummary
    ) {
        val planner = store.planner
        val p = profile(store, mode, category, level, goal, minutes, rest, format, filterMask, count)
        val before = p.toString()
        val logs = JSONObject()
        val label = "$flow/$mode/$categoryKey/$level/${goal.first}/$minutes/$rest/$format/$filterMask/$count"
        val profileForPlanning = checkNotNull(MonarchProfileAdapter.from(p, day))
        val plans = if (flow == "perfil") {
            val kind = when (category) {
                Category.CARDIO -> "cardio"
                Category.MOBILITY -> "recovery"
                else -> "strength"
            }
            listOf(planner.choose(
                p, kind, label, logs = logs, date = day.toString(),
                trainingProfile = profileForPlanning
            ))
        } else {
            planner.generateRoutineOptions(
                flow, categoryKey, levels.first { it.first == level }.second, minutes, label,
                p, logs, day, requestedCount = count,
                avoidImpact = filterMask and 1 != 0,
                automaticStrengthCount = category in setOf(Category.UPPER, Category.CENTRAL, Category.LOWER)
            )
        }
        summary.total++
        val generated = plans.any { assertPlan(store, planner, p, it, category, minutes, label) }
        if (generated) summary.generated++ else {
            val gate = planner.rules.gate(p)
            val noUsableCombination = plans.isEmpty() || plans.all {
                it.a("items").objects().none { row -> !row.b("cardioExtra") } ||
                    it.s("blocked").isNotBlank() || it.s("blocked381").isNotBlank()
            }
            assertTrue(
                "$label: salida no clasificada como bloqueada o sin combinación",
                !gate.ok || noUsableCombination
            )
            summary.unavailable++
        }
        assertEquals("$label: el generador modificó el perfil", before, p.toString())
        assertEquals("$label: la consulta registró actividad", 0, logs.length())
    }

    @Test
    fun everyCoreProfileCombinationRunsAcrossAllThreeGenerators() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val store = NativeStore(context)
        val summary = RunSummary()
        for (flow in generators) for (mode in equipmentModes) for ((categoryKey, category) in categories)
            for ((level, _) in levels) for (goal in goals) for (minutes in durations) {
                if (!includes(flow, level)) continue
                runCase(store, flow, mode, categoryKey, category, level, goal, minutes,
                    rest = 60, format = "exercise", filterMask = 0,
                    count = if (minutes >= 45) 5 else 3, summary = summary)
            }
        assertTrue("La matriz central no ejecutó casos", summary.total > 0)
        assertTrue("La matriz central no produjo rutinas", summary.generated > 0)
        println("HUNTER_GENERATOR_CORE_MATRIX=${summary.total}|generated=${summary.generated}|unavailable=${summary.unavailable}")
    }

    @Test
    fun everyRoutineControlCombinationRunsAcrossAllThreeGenerators() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val store = NativeStore(context)
        val summary = RunSummary()
        // The core Cartesian matrix above covers the semantic profile choices.
        // This second matrix crosses every independent routine control with all
        // generators, equipment families and categories.
        for (flow in generators) for (mode in equipmentModes) for ((categoryKey, category) in categories)
            for (rest in rests) for (format in formats) for (filterMask in filterMasks)
                for (count in counts) {
                    if (!includes(flow, "intermediate")) continue
                    runCase(store, flow, mode, categoryKey, category, "intermediate",
                        "habit" to "general", 20, rest, format, filterMask, count, summary)
                }
        val flows = generators.count { includes(it, "intermediate") }
        assertEquals("Controles de rutina faltantes", flows * 3 * 5 * 3 * 2 * 4 * 4, summary.total)
        if (flows == 0) return
        assertTrue("La matriz de controles no produjo rutinas", summary.generated > 0)
        println("HUNTER_GENERATOR_CONTROL_MATRIX=${summary.total}|generated=${summary.generated}|unavailable=${summary.unavailable}")
    }

    @Test
    fun everySelectableEquipmentAndSkillIsExercisedByAllGenerators() {
        if (slice != null && slice != "perfil-basic") return
        val context = ApplicationProvider.getApplicationContext<Context>()
        val store = NativeStore(context)
        val planner = store.planner
        val summary = RunSummary()
        val selections = mutableListOf<Pair<String, List<String>>>()
        for (mode in equipmentModes) {
            selections += mode to emptyList()
            val materials = if (mode == "gym") store.catalog.automaticExercises.filter { it.gym }
                .flatMap { it.gymRequirements + it.equipmentKeys }.distinct()
            else profileAllowedMaterials(mode)
            materials.forEach { selections += mode to listOf(it) }
        }
        val skills = profileAllowedCapabilities("gym").toList().sorted()
        for ((mode, selected) in selections) for (skill in skills + "") for (flow in generators) {
            val categoryKey = "upper"
            val category = Category.UPPER
            val p = profile(store, mode, category, "intermediate", "build" to "strength", 20)
                .put("materials46", arr(selected))
                .put("gymEquipment23", arr(if (mode == "gym") selected else emptyList<String>()))
                .put("capabilities46", arr(if (skill.isBlank()) emptyList<String>() else listOf(skill)))
            val label = "equipment/$flow/$mode/${selected.joinToString("+")}/$skill"
            val logs = JSONObject()
            val planningProfile = checkNotNull(MonarchProfileAdapter.from(p, day))
            val plans = if (flow == "perfil") listOf(planner.choose(
                p, "strength", label, logs = logs, date = day.toString(),
                trainingProfile = planningProfile
            )) else planner.generateRoutineOptions(
                flow, categoryKey, 1, 20, label, p, logs, day,
                requestedCount = 3, automaticStrengthCount = true
            )
            summary.total++
            if (plans.any { assertPlan(store, planner, p, it, category, 20, label) }) summary.generated++
            else {
                assertTrue("$label: salida sin ejercicios utilizables", plans.isEmpty() || plans.all {
                    it.a("items").objects().none { row -> !row.b("cardioExtra") } ||
                        it.s("blocked").isNotBlank() || it.s("blocked381").isNotBlank()
                })
                summary.unavailable++
            }
            assertFalse("$label: el perfil quedó vacío", p.toString().isBlank())
        }
        assertTrue("No se probaron los controles de equipo", summary.total > 100)
        println("HUNTER_GENERATOR_EQUIPMENT_MATRIX=${summary.total}|generated=${summary.generated}|unavailable=${summary.unavailable}")
    }

    @Test
    fun profileModeAndMissionOptionsAreCovered() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val store = NativeStore(context)
        val planner = store.planner
        var checks = 0
        for (goal in goals) for ((level, rank) in levels) for (mode in equipmentModes)
            for (missions in 1..7) {
                val category = Category.UPPER
                val p = profile(store, mode, category, level, goal, 60, count = missions)
                    .put("trainingMode", "challenges")
                    .put("dailyMissions", missions)
                    .put("routineExerciseCount", missions)
                    .put("hunterXpRankIndex", rank)
                val profileForPlanning = checkNotNull(MonarchProfileAdapter.from(p, day))
                val plan = planner.choose(
                    p, "strength", "mode/$mode/${goal.first}/$level/$missions",
                    date = day.toString(), trainingProfile = profileForPlanning
                )
                val rows = plan.a("items").objects().filterNot { it.b("cardioExtra") }
                assertTrue("Misiones sin ejercicios: $mode/${goal.first}/$level/$missions", rows.isNotEmpty())
                assertEquals("Cantidad de misiones incorrecta", missions, rows.size)
                checks++
            }
        assertEquals("Faltan combinaciones de modo/misiones", 6 * 3 * 3 * 7, checks)
    }
}

