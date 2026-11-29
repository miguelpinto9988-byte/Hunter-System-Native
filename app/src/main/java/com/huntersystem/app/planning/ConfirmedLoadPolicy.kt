package com.huntersystem.app.planning

import java.time.LocalDate
import kotlin.math.roundToLong

internal data class ConfirmedLoadDay(
    val date: LocalDate, val loads: List<Double?>, val repetitions: List<Double?>,
    val categoryEffort: Int?, val interrupted: Boolean
)
internal data class LoadReference(val rememberedKg: Double?, val candidateKg: Double?)
internal object ConfirmedLoadPolicy {
    fun kilos(value: Double): Long? =
        value.takeIf { it.isFinite() && it >= 0.01 && it <= 200.0 }?.let { (it * 100).roundToLong() }

    fun reference(
        date: LocalDate, history: List<ConfirmedLoadDay>, declaredWeights: List<Double>,
        upperReps: Double?, suggestionsSuppressed: Boolean
    ): LoadReference {
        val past = history.filter { it.date < date }.groupBy { it.date }.toSortedMap(reverseOrder())
        val usable = past.mapNotNull { (_, entries) ->
            val row = entries.singleOrNull() ?: return@mapNotNull null
            val loads = row.loads.map { it?.let(::kilos) }
            val kg = loads.filterNotNull().distinct().singleOrNull() ?: return@mapNotNull null
            if (row.interrupted || loads.any { it == null }) null else row to kg
        }
        val last = usable.firstOrNull()?.second ?: return LoadReference(null, null)
        val remembered = last / 100.0
        if (suggestionsSuppressed || upperReps == null || !upperReps.isFinite() || upperReps <= 0.0)
            return LoadReference(remembered, null)
        // Review the last two actual dates, not the last two convenient dates.
        val two = past.entries.take(2).mapNotNull { it.value.singleOrNull() }
        val recentRisk = past.values.flatten().any {
            !it.date.isBefore(date.minusDays(7)) && (it.interrupted || (it.categoryEffort ?: 0) >= 8)
        }
        if (recentRisk || two.size != 2 || two.any { row ->
            row.date.isBefore(date.minusDays(21)) || row.interrupted || row.categoryEffort !in setOf(1, 2, 3) ||
                row.loads.isEmpty() || row.loads.any { it?.let(::kilos) != last } ||
                row.repetitions.size != row.loads.size ||
                row.repetitions.any { it == null || !it.isFinite() || it < upperReps }
        }) return LoadReference(remembered, null)
        val next = declaredWeights.mapNotNull(::kilos).filter { it > last }.minOrNull()
        return LoadReference(remembered, next?.let { it / 100.0 })
    }
}
