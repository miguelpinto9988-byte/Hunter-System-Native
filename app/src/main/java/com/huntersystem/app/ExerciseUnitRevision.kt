package com.huntersystem.app

import org.json.JSONObject
import kotlin.math.floor

/**
 * Catalog unit corrections are not a conversion of recorded work.
 * A previously confirmed second remains a second, while unstarted
 * prescriptions are translated to a conservative count of complete reps.
 */
internal object ExerciseUnitRevision {
    const val REVISION = "units-v2"

    fun historicalUnit(item: JSONObject, exercise: Exercise): String =
        item.s("unit", exercise.raw.s("unitBeforeReview", exercise.unit))

    fun stampCurrent(item: JSONObject, exercise: Exercise): JSONObject =
        item.copyJson().put("unit", item.s("unit", exercise.unit))

    fun reviseItem(item: JSONObject, exercise: Exercise, preserve: Boolean) {
        if (exercise.raw.s("unitBeforeReview") != "sec" || exercise.unit != "reps") return
        val previous = historicalUnit(item, exercise)
        if (previous != "sec") return
        if (preserve) {
            item.put("unit", "sec")
            return
        }
        val target = item.n("target")
        if (target <= 0) return
        val cadence = exercise.raw.n("tempoSeconds18", 4.0).coerceIn(1.0, 30.0)
        val upper = exercise.raw.a("repRange19").optInt(1, 12).coerceAtLeast(1)
        val cap = exercise.raw.o("doseCap46").i("target", upper).coerceAtLeast(1)
        val count = floor(target / cadence).toInt().coerceIn(1, minOf(upper, cap))
        item.put("unit", "reps").put("target", count)
        // Unstarted placeholders are estimates; real, confirmed values are never converted.
        item.a("actual").objects().forEach {
            if (!it.b("done") && it.n("value") == target) it.put("value", count)
        }
    }

    fun migrate(state: JSONObject, catalog: Catalog, today: String, activeLog: (JSONObject?) -> Boolean) {
        val logs = state.o("logs")
        val days = state.a("cycles").objects().flatMap { it.a("days").objects() }
        val byDate = days.associateBy { it.s("date") }
        val guided = state.o("guidedSessions")
        fun started(date: String): Boolean {
            val log = logs.optJSONObject(date)
            val entered = log?.a("items")?.objects().orEmpty().any { item ->
                item.a("actual").objects().any {
                    it.b("done") || it.n("kg") > 0 || (it.has("value") && it.n("value") != item.n("target"))
                }
            }
            return date < today || activeLog(log) || entered ||
                guided.optJSONObject(date)?.length()?.let { it > 0 } == true ||
                byDate[date]?.optJSONObject("sourceSequence") != null
        }
        fun revise(container: JSONObject, preserve: Boolean) {
            container.a("items").objects().forEach { item ->
                catalog.byId[item.s("id")]?.let { exercise -> reviseItem(item, exercise, preserve) }
            }
        }
        // Determine started status before changing any pending targets.
        val preserveDates = (days.map { it.s("date") } + logs.entries().map { it.first })
            .distinct().associateWith(::started)
        days.forEach { revise(it, preserveDates[it.s("date")] == true) }
        logs.entries().forEach { (date, raw) ->
            (raw as? JSONObject)?.let { revise(it, preserveDates[date] == true) }
        }
        for (key in listOf("customRoutines", "creatorRoutines")) {
            state.a(key).objects().forEach { routine ->
                revise(routine, routine.optJSONObject("sourceSequence") != null)
            }
        }
    }
}
