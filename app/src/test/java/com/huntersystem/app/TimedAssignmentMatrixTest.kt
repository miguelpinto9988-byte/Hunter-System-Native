package com.huntersystem.app

import android.content.Context
import androidx.test.core.app.ApplicationProvider
import com.huntersystem.app.planning.*
import java.time.LocalDate
import org.json.JSONObject
import org.junit.Assert.*
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [35])
class TimedAssignmentMatrixTest {
    private val day = LocalDate.of(2026, 12, 7)
    // Independent acceptance windows, in seconds; don't derive them from production code.
    private val windows = mapOf(10 to 480..600, 15 to 780..900, 20 to 1080..1200,
        30 to 1620..1800, 45 to 2580..2700, 60 to 3300..3600)
    private val counts = mapOf(10 to listOf(2, 4, 7), 15 to listOf(2, 4, 6),
        20 to listOf(3, 5, 7), 30 to listOf(3, 5, 7),
        45 to listOf(3, 5, 7), 60 to listOf(3, 5, 7))
    private data class Fixture(val level: Int, val rest: Int, val goal: String)
    private val fixtures = listOf(Fixture(0, 60, "strength"),
        Fixture(1, 60, "muscle"), Fixture(2, 90, "strength"))
    private val experience = listOf("beginner", "intermediate", "advanced")
    private val difficulty = listOf("basic", "intermediate", "advanced")

    private fun settings(f: Fixture, gym: Boolean, equipment: List<String>, minutes: Int, count: Int) =
        obj("name" to "Perfil de prueba", "age" to 30, "bodyAvailable" to true,
            "dumbbellsAvailable" to !gym, "equipment" to if (gym) "gym" else "db",
            "gymEquipment23" to arr(if (gym) equipment else emptyList<String>()),
            "materials46" to arr(if (gym) equipment else emptyList<String>()),
            "restSeconds" to f.rest, "experience" to experience[f.level],
            "difficulty" to difficulty[f.level], "intensityPreference" to "moderada",
            "trainingScale" to 1.0, "hunterXpRankIndex" to listOf(0, 2, 4)[f.level],
            "goalGroup" to "build", "goal" to f.goal, "finalTarget" to f.goal,
            "profileObjective" to f.goal, "trainingMode" to "routines",
            "minutes" to minutes, "routineExerciseCount" to count,
            "weeklyCategories" to arr(List(7) { if (gym) 2 else 0 }))

    private fun validate(planner: Planner, p: JSONObject, plan: JSONObject,
                         seconds: IntRange, count: Int, context: String): Int {
        val rows = plan.a("items").objects().filterNot { it.b("cardioExtra") }
        assertEquals(context, count, rows.size)
        assertEquals(context, count, rows.map { planner.catalog.byId.getValue(it.s("id")).family }.toSet().size)
        val guide = planner.steps(plan, p)
        val measuredPlan = guide.sumOf { it.i("seconds") }
        assertTrue("$context: guía=$measuredPlan, permitido=$seconds", measuredPlan in seconds)
        assertEquals(context, measuredPlan, plan.i("coordinatedSeconds"))
        val work = guide.filter { it.s("kind") == "exercise" }
        assertTrue(context, work.isNotEmpty())
        assertTrue(context, rows.all { row -> work.any { it.s("id") == row.s("id") } })
        return measuredPlan
    }

    private fun matrix(minutes: Int) {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val s = NativeStore(context)
        val planner = s.planner
        val gymMaterials = planner.catalog.automaticExercises.filter { it.gym }
            .flatMap { it.gymRequirements + it.equipmentKeys }.distinct()
        val window = windows.getValue(minutes)
        val summary = mutableListOf<String>()
        var checks = 0
        val positiveCells = mutableMapOf<String, Int>()
        var profile45WithFive = 0
        val failures = mutableListOf<String>()
        for (flow in listOf("perfil", "offline", "gym")) {
            for ((index, count) in counts.getValue(minutes).withIndex()) {
                val gym = flow == "gym"
                val options = if (index == 1) fixtures else listOf(fixtures[index])
                for (f in options) for (variation in listOf("a", "b")) {
                    val p = settings(f, gym, gymMaterials, minutes, count)
                    val before = p.toString()
                    val logs = JSONObject()
                    val cases = if (flow == "perfil") {
                        val profile = checkNotNull(MonarchProfileAdapter.from(p, day.minusDays(1)))
                        assertEquals(count, profile.dailyLimit)
                        val planned = planner.choose(p, "strength", variation, logs=logs,
                            date=day.toString(), trainingProfile=profile)
                        if (planned.a("items").length() == 0) {
                            assertTrue("Ausencia de explicación en perfil $minutes/$count", planned.s("blocked").isNotBlank())
                            emptyList()
                        } else listOf(planned)
                    } else {
                        planner.generateRoutineOptions(flow, if (gym) "lower" else "upper",
                            f.level, minutes, variation, p, logs, day, requestedCount=count)
                    }
                    val label = "$flow:${f.level}/$count/$variation"
                    val rendered = cases.mapNotNull { plan ->
                        try {
                            validate(planner, p, plan, window, count, "$minutes min $label")
                        } catch (failure: AssertionError) {
                            failures += "$label: ${failure.message}"
                            null
                        }
                    }
                    val cellResult = when {
                        cases.size != rendered.size -> "INVALIDA"
                        rendered.isEmpty() -> "SIN_PROPUESTA"
                        else -> rendered.joinToString(",")
                    }
                    summary += "$label=$cellResult"
                    checks++
                    if (cellResult != "INVALIDA" && rendered.isNotEmpty()) {
                        positiveCells[flow] = (positiveCells[flow] ?: 0) + 1
                        if (minutes == 45 && flow == "perfil" && count == 5) profile45WithFive++
                    }
                    assertEquals("La consulta no modifica el perfil", before, p.toString())
                    assertEquals("La consulta no registra actividad", 0, logs.length())
                }
            }
        }
        println("HUNTER_DURATION_MATRIX=$minutes|${summary.joinToString("|")}")
        assertEquals(30, checks)
        for (flow in listOf("perfil", "offline", "gym")) {
            if ((positiveCells[flow] ?: 0) == 0) failures += "$minutes min: $flow no obtuvo ninguna propuesta compatible"
        }
        if (minutes == 45 && profile45WithFive == 0)
            failures += "Perfil: no se reprodujo una rutina de 43–45 min con 5 ejercicios principales"
        assertTrue(failures.joinToString("\n"), failures.isEmpty())
    }

    @Test fun variants10Minutes() = matrix(10)
    @Test fun variants15Minutes() = matrix(15)
    @Test fun variants20Minutes() = matrix(20)
    @Test fun variants30Minutes() = matrix(30)
    @Test fun variants45Minutes() = matrix(45)
    @Test fun variants60Minutes() = matrix(60)
}
