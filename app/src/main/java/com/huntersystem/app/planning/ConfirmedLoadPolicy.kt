package com.huntersystem.app.planning

import java.time.LocalDate
import kotlin.math.roundToLong

internal data class ConfirmedLoadDay(
    val date: LocalDate, val loads: List<Double?>, val repetitions: List<Double?>,
    val categoryEffort: Int?, val interrupted: Boolean
)
internal data class LoadReference(val rememberedKg: Double?, val candidateKg: Double?)
internal enum class LoadReason {
    NO_EQUIPMENT, NO_HISTORY, SUPPRESSED, NO_REP_TARGET, RECENT_RISK,
    NEED_SESSIONS, NEED_COMPARABLE_LOAD, NEED_EFFORT, NEED_REPS, NO_NEXT_WEIGHT,
    READY, CURRENT_SESSION
}
internal data class LoadReview(
    val reference: LoadReference, val reason: LoadReason,
    val evidence: List<ConfirmedLoadDay> = emptyList(), val upperReps: Double? = null
)
internal object ConfirmedLoadPolicy {
    fun kilos(value: Double): Long? =
        value.takeIf { it.isFinite() && it >= 0.01 && it <= 200.0 }?.let { (it * 100).roundToLong() }

    fun reference(
        date: LocalDate, history: List<ConfirmedLoadDay>, declaredWeights: List<Double>,
        upperReps: Double?, suggestionsSuppressed: Boolean
    ): LoadReference = review(date, history, declaredWeights, upperReps, suggestionsSuppressed).reference

    /** Decision and the same supporting evidence, projected separately for the editor. */
    fun review(
        date: LocalDate, history: List<ConfirmedLoadDay>, declaredWeights: List<Double>,
        upperReps: Double?, suggestionsSuppressed: Boolean
    ): LoadReview {
        val past = history.filter { it.date < date }.groupBy { it.date }.toSortedMap(reverseOrder())
        val usable = past.mapNotNull { (_, entries) ->
            val row = entries.singleOrNull() ?: return@mapNotNull null
            val loads = row.loads.map { it?.let(::kilos) }
            val kg = loads.filterNotNull().distinct().singleOrNull() ?: return@mapNotNull null
            if (row.interrupted || loads.any { it == null }) null else row to kg
        }
        val two = past.entries.take(2).mapNotNull { it.value.singleOrNull() }
        val last = usable.firstOrNull()?.second
        val evidence = (two + listOfNotNull(usable.firstOrNull()?.first)).distinctBy { it.date }
        fun stop(reason: LoadReason) = LoadReview(
            LoadReference(last?.let { it / 100.0 }, null), reason, evidence, upperReps
        )
        if (last == null) return stop(LoadReason.NO_HISTORY)
        if (suggestionsSuppressed) return stop(LoadReason.SUPPRESSED)
        if (upperReps == null || !upperReps.isFinite() || upperReps <= 0) return stop(LoadReason.NO_REP_TARGET)
        // Review the last two actual dates, not the last two convenient dates.
        if (past.values.flatten().any {
            !it.date.isBefore(date.minusDays(7)) && (it.interrupted || (it.categoryEffort ?: 0) >= 8)
        }) return stop(LoadReason.RECENT_RISK)
        if (two.size != 2 || two.any { it.date.isBefore(date.minusDays(21)) || it.interrupted })
            return stop(LoadReason.NEED_SESSIONS)
        if (two.any { it.loads.isEmpty() || it.loads.any { kg -> kg?.let(::kilos) != last } })
            return stop(LoadReason.NEED_COMPARABLE_LOAD)
        if (two.any { it.categoryEffort !in setOf(1, 2, 3) }) return stop(LoadReason.NEED_EFFORT)
        if (two.any { row -> row.repetitions.size != row.loads.size ||
            row.repetitions.any { it == null || !it.isFinite() || it < upperReps } })
            return stop(LoadReason.NEED_REPS)
        val next = declaredWeights.mapNotNull(::kilos).filter { it > last }.minOrNull()
            ?: return stop(LoadReason.NO_NEXT_WEIGHT)
        return LoadReview(LoadReference(last / 100.0, next / 100.0), LoadReason.READY, two, upperReps)
    }
}
