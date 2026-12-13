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
    private val counts = mapOf(10 to 1..7, 15 to 1..7, 20 to 1..7, 30 to 1..7, 45 to 5..7, 60 to 6..7)
    private val groups = mapOf("upper" to Category.UPPER, "lower" to Category.LOWER, "core" to Category.CENTRAL)
    private data class Fixture(val level: Int, val rest: Int, val goal: String)
    private val fixtures = listOf(Fixture(0, 60, "strength"),
        Fixture(1, 60, "muscle"), Fixture(2, 90, "strength"))
    private val experience = listOf("beginner", "intermediate", "advanced")
    private val difficulty = listOf("basic", "intermediate", "advanced")

    private fun settings(f: Fixture, gym: Boolean, equipment: List<String>, minutes: Int, count: Int, group: Category) =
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
            "weeklyCategories" to arr(List(7) { group.ordinal }))

    private fun validate(planner: Planner, p: JSONObject, plan: JSONObject,
                         seconds: IntRange, count: Int, group: Category, context: String): Int {
        val rows = plan.a("items").objects().filterNot { it.b("cardioExtra") }
        assertEquals(context, count, rows.size)
        assertEquals(context, count, rows.map { planner.catalog.byId.getValue(it.s("id")).family }.toSet().size)
        assertTrue(context, rows.all { planner.catalog.classification(it.s("id"))?.category == group })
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
            for ((groupKey, group) in groups) for (count in counts.getValue(minutes)) {
                val gym = flow == "gym"
                for ((variantIndex, variation) in listOf("a", "b").withIndex()) {
                    val fixtureIndex = if (minutes >= 45) variantIndex + 1
                        else (count - 1 + group.ordinal + variantIndex) % fixtures.size
                    val f = fixtures[fixtureIndex]
                    val p = settings(f, gym, gymMaterials, minutes, count, group)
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
                        planner.generateRoutineOptions(flow, groupKey,
                            f.level, minutes, variation, p, logs, day, requestedCount=count)
                    }
                    val label = "$flow/$groupKey:${f.level}/$count/$variation"
                    val rendered = cases.mapNotNull { plan ->
                        try {
                            validate(planner, p, plan, window, count, group, "$minutes min $label")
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
                        val bucket = "$flow/$groupKey"
                        positiveCells[bucket] = (positiveCells[bucket] ?: 0) + 1
                        if (minutes == 45 && flow == "perfil" && count == 5) profile45WithFive++
                    }
                    assertEquals("La consulta no modifica el perfil", before, p.toString())
                    assertEquals("La consulta no registra actividad", 0, logs.length())
                }
            }
        }
        println("HUNTER_DURATION_MATRIX=$minutes|${summary.joinToString("|")}")
        assertEquals(3 * groups.size * counts.getValue(minutes).count() * 2, checks)
        for (flow in listOf("perfil", "offline", "gym")) for (groupKey in groups.keys) {
            val bucket = "$flow/$groupKey"
            if ((positiveCells[bucket] ?: 0) == 0) failures += "$minutes min: $bucket no obtuvo ninguna propuesta compatible"
        }
        if (minutes == 45 && profile45WithFive == 0)
            failures += "Perfil: no se reprodujo una rutina de 43–45 min con 5 ejercicios principales"
        assertTrue(failures.joinToString("\n"), failures.isEmpty())
    }

    private fun restrictedProfileMatrix(zone: String, minutesToTry: List<Int>) {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val planner = NativeStore(context).planner
        val equipment = planner.catalog.automaticExercises.filter { it.gym }
            .flatMap { it.gymRequirements + it.equipmentKeys }.distinct()
        var checked = 0
        for (minutes in minutesToTry) for ((groupKey, group) in groups) for (flow in listOf("perfil", "offline", "gym")) {
            val count = counts.getValue(minutes).first
            val p = settings(fixtures[1], flow == "gym", equipment, minutes, count, group)
                .put("injuries", arr(listOf(obj("zone" to zone, "stage" to "current"))))
                .put("health", obj("pain" to "mild"))
                .put("restrictions", obj("noImpact" to true, "noKnee" to (zone == "knee"), "noSpine" to (zone == "back")))
            val label = "$zone/$flow/$groupKey/$minutes"
            assertTrue(label, planner.rules.gate(p).reduced)
            val logs = JSONObject()
            val before = p.toString()
            val plans = if (flow == "perfil") {
                val profile = checkNotNull(MonarchProfileAdapter.from(p, day.minusDays(1)))
                listOf(planner.choose(p, "strength", "restricted", logs = logs,
                    date = day.toString(), trainingProfile = profile))
            } else planner.generateRoutineOptions(flow, groupKey, 1, minutes, "restricted", p, logs, day,
                avoidImpact = true, requestedCount = count)
            for (plan in plans) {
                val ids = (plan.a("items").objects() + planner.steps(plan, p))
                    .map { it.s("id") }.filter { it.isNotBlank() }.toSet()
                for (id in ids) {
                    val e = planner.catalog.byId.getValue(id)
                    assertFalse("$label: impacto en $id", e.impact || e.power)
                    assertFalse("$label: zona afectada en $id", zone in e.raw.a("zones").strings())
                    assertFalse("$label: flexión de rodilla en $id", zone == "knee" && e.raw.b("kneeBend"))
                    assertFalse("$label: giro o flexión de tronco en $id", zone == "back" && e.raw.b("spineMove"))
                    assertTrue("$label: $id", planner.rules.clinicalReasons(e, p, risk = true).isEmpty())
                }
            }
            assertEquals(label, before, p.toString())
            assertEquals(label, 0, logs.length())
            checked++
        }
        assertEquals(minutesToTry.size * groups.size * 3, checked)
    }

    @Test fun kneeDiscomfortAcrossAllDurations() = restrictedProfileMatrix("knee", windows.keys.toList())
    @Test fun backDiscomfortAcrossAllDurations() = restrictedProfileMatrix("back", windows.keys.toList())
    @Test fun otherConfiguredPainZonesAcrossGroupsAndGenerators() {
        for ((i, zone) in listOf("neck", "shoulder", "elbow", "wrist", "hip", "ankle").withIndex()) {
            restrictedProfileMatrix(zone, listOf(windows.keys.elementAt(i)))
        }
    }

    @Test fun acutePainBlocksAutomaticExercisesEvenWithTheRightEquipment() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val planner = NativeStore(context).planner
        val base = settings(fixtures[2], false, emptyList(), 60, 7, Category.LOWER)
        val p = base.put("health", obj("pain" to "strong", "acute" to true))
        val profile = checkNotNull(MonarchProfileAdapter.from(p, day.minusDays(1)))
        val plan = planner.choose(p, "strength", "strong-pain", date = day.toString(), trainingProfile = profile)
        assertEquals(0, plan.a("items").length())
        assertTrue(plan.s("blocked").isNotBlank())
        for (flow in listOf("offline", "gym")) {
            val effective = p.copyJson().put("equipment", if (flow == "gym") "gym" else "db")
            assertTrue(planner.generateRoutineOptions(flow, "lower", 2, 60, "strong-pain", effective,
                JSONObject(), day, requestedCount = 7).isEmpty())
        }
    }

    @Test fun variants10Minutes() = matrix(10)
    @Test fun variants15Minutes() = matrix(15)
    @Test fun variants20Minutes() = matrix(20)
    @Test fun variants30Minutes() = matrix(30)
    @Test fun variants45Minutes() = matrix(45)
    @Test fun variants60Minutes() = matrix(60)
}
