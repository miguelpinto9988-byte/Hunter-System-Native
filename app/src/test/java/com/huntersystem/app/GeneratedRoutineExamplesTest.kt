package com.huntersystem.app

import android.content.Context
import androidx.test.core.app.ApplicationProvider
import com.huntersystem.app.planning.Category
import java.io.File
import java.time.LocalDate
import org.json.JSONArray
import org.json.JSONObject
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

/**
 * Runs the real routine generators and writes their actual plans as JSON.
 * GitHub Actions uploads this file so a reviewer can inspect every selected
 * exercise, dose, duration, and generator input without relying on screenshots.
 */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [35])
class GeneratedRoutineExamplesTest {
    private val day = LocalDate.of(2026, 12, 7)

    private data class Scenario(
        val flow: String,
        val categoryKey: String,
        val category: Category,
        val equipment: String,
        val level: String,
        val levelIndex: Int,
        val goalGroup: String,
        val goal: String,
        val minutes: Int,
        val count: Int
    )

    private fun profile(store: NativeStore, scenario: Scenario): JSONObject {
        val materials = when (scenario.equipment) {
            "gym" -> store.catalog.automaticExercises.filter { it.gym }
                .flatMap { it.gymRequirements + it.equipmentKeys }.distinct()
            "db" -> listOf("mat", "wall", "chair", "step", "db")
            else -> listOf("mat", "wall", "chair", "step")
        }
        return obj(
            "name" to "Ejemplo verificable",
            "age" to 30,
            "height" to 175,
            "weight" to 75,
            "gender" to "unspecified",
            "equipment" to scenario.equipment,
            "bodyAvailable" to true,
            "dumbbellsAvailable" to (scenario.equipment != "body"),
            "dumbbellWeightsKg" to arr(listOf(2.0, 4.0, 6.0)),
            "materials46" to arr(materials),
            "gymEquipment23" to arr(if (scenario.equipment == "gym") materials else emptyList<String>()),
            "bench" to true,
            "step" to true,
            "restSeconds" to 60,
            "experience" to scenario.level,
            "difficulty" to scenario.level,
            "intensityPreference" to "moderada",
            "trainingScale" to 1.0,
            "hunterXpRankIndex" to scenario.levelIndex * 2,
            "goalGroup" to scenario.goalGroup,
            "goal" to scenario.goal,
            "finalGoal" to scenario.goalGroup,
            "finalTarget" to scenario.goal,
            "profileObjective" to scenario.goalGroup,
            "custom_goal" to scenario.goalGroup,
            "trainingMode" to "routines",
            "minutes" to scenario.minutes,
            "routineExerciseCount" to scenario.count,
            "automaticRoutineCount" to false,
            "blockMode22" to "exercise",
            "optionalFiltersEnabled" to true,
            "optionalTrainingFilters" to obj("noImpact" to false, "noLoad" to false),
            "restrictions" to JSONObject(),
            "health" to obj("pain" to "none"),
            "injuries" to arr(emptyList<String>()),
            "weeklyCategories" to arr(List(7) { scenario.category.ordinal }),
            "weekPlan" to arr(List(7) { "train" }),
            "weekFocus" to arr(List(7) { scenario.categoryKey }),
            "frequency" to 7
        )
    }

    @Test
    fun writesActualPlansForEachGenerator() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val store = NativeStore(context)
        val scenarios = listOf(
            Scenario("perfil", "upper", Category.UPPER, "body", "basic", 0,
                "build", "muscle", 20, 3),
            Scenario("offline", "upper", Category.UPPER, "body", "basic", 0,
                "build", "muscle", 20, 3),
            Scenario("gym", "lower", Category.LOWER, "gym", "intermediate", 1,
                "build", "strength", 30, 4)
        )
        val examples = JSONArray()

        for (scenario in scenarios) {
            val p = profile(store, scenario)
            val label = "example/${scenario.flow}/${scenario.categoryKey}/${scenario.level}/${scenario.minutes}"
            val plans = if (scenario.flow == "perfil") {
                val trainingProfile = checkNotNull(MonarchProfileAdapter.from(p, day))
                listOf(store.planner.choose(
                    p, "strength", label, logs = JSONObject(), date = day.toString(),
                    trainingProfile = trainingProfile
                ))
            } else {
                store.planner.generateRoutineOptions(
                    scenario.flow,
                    scenario.categoryKey,
                    scenario.levelIndex,
                    scenario.minutes,
                    label,
                    p,
                    JSONObject(),
                    day,
                    requestedCount = scenario.count,
                    automaticStrengthCount = true
                )
            }

            assertTrue("$label: el generador no devolvió planes", plans.isNotEmpty())
            for ((index, plan) in plans.withIndex()) {
                val items = plan.a("items").objects().filterNot { it.b("cardioExtra") }
                assertFalse("$label: plan sin ejercicios", items.isEmpty())
                examples.put(obj(
                    "scenario" to label,
                    "candidate" to (index + 1),
                    "input" to obj(
                        "generator" to scenario.flow,
                        "category" to scenario.categoryKey,
                        "level" to scenario.level,
                        "equipment" to scenario.equipment,
                        "minutes" to scenario.minutes,
                        "requestedCount" to scenario.count,
                        "goal" to scenario.goal
                    ),
                    "plan" to plan.copyJson()
                ))
            }
        }

        val outputPath = System.getenv("HUNTER_GENERATED_EXAMPLES_OUTPUT")
            ?: File(System.getProperty("user.dir"), "build/qa/generated-routines.json").path
        val output = File(outputPath)
        output.parentFile?.mkdirs()
        output.writeText(obj(
            "source" to "Hunter-System-Native",
            "generatedBy" to "GeneratedRoutineExamplesTest",
            "date" to day.toString(),
            "examples" to examples
        ).toString(2))
        println("HUNTER_GENERATED_EXAMPLES_FILE=${output.absolutePath}")
        println("HUNTER_GENERATED_EXAMPLES_COUNT=${examples.length()}")
    }
}
