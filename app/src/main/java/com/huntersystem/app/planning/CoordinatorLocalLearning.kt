package com.huntersystem.app.planning

import java.time.LocalDate
import kotlin.math.ceil
import kotlin.math.roundToInt

internal data class PaceObservation(
    val date: LocalDate, val id: String, val nominalSeconds: Int, val elapsedMillis: Long
)

internal data class WorkoutOutcome(
    val date: LocalDate, val variantId: String, val category: Category,
    val availableMinutes: Int, val effort: Int?, val completed: Boolean,
    val skipped: Boolean, val interrupted: Boolean
)

/** One compact model within the coordinator: numbers only, no service or runtime dependency. */
internal class CoordinatorLocalLearning(
    private val pace: List<PaceObservation> = emptyList(),
    private val outcomes: List<WorkoutOutcome> = emptyList()
) {
    fun paceFactors(on: LocalDate): Map<String, Double> = pace.asSequence()
        .filter { it.date < on && !it.date.isBefore(on.minusDays(35)) }
        .mapNotNull { sample ->
            if (sample.nominalSeconds !in 3..300) return@mapNotNull null
            val ratio = sample.elapsedMillis / (1000.0 * sample.nominalSeconds)
            if (ratio !in 0.5..2.0) null else sample to ratio
        }.groupBy { it.first.id }.mapNotNull { (id, rows) ->
            val days = rows.groupBy { it.first.date }.values.map { day -> day.map { it.second }.average() }
            if (days.size < 3) null else {
                val ordered = days.sorted()
                val middle = (ordered[ordered.size / 2] + ordered[(ordered.size - 1) / 2]) * 0.5
                // Regularize toward the catalog; never make a plan tighter by guessing faster.
                id to ((middle * days.size + 2.0) / (days.size + 2.0)).coerceIn(1.0, 1.6)
            }
        }.toMap()

    fun priorities(on: LocalDate, category: Category, minutes: Int): Map<String, Int> = outcomes.asSequence()
        .filter { it.category == category && it.date < on && !it.date.isBefore(on.minusDays(35)) &&
            band(minutes) == band(it.availableMinutes) && (it.completed || it.skipped || it.interrupted) }
        .groupBy { it.variantId }.mapNotNull { (variant, rows) ->
            fun scores(entries:List<WorkoutOutcome>):List<Double> = entries.groupBy{it.date}.values.mapNotNull{day->
                day.mapNotNull { evidence ->
                    when {
                        evidence.interrupted || (evidence.effort ?: 0) >= 8 -> -1.0
                        evidence.skipped -> -0.6
                        evidence.completed && (evidence.effort ?: 0) in 1..7 -> 1.0
                        else -> null
                    }
                }.minOrNull()
            }
            val daily=scores(rows)
            if(daily.size<3) null else {
                val bucket=daily.sum()/(daily.size+3)
                val exact=if(daily.size>=6) scores(rows.filter{
                    kotlin.math.abs(it.availableMinutes-minutes)<=5
                }) else emptyList()
                val value=if(exact.size>=3) (exact.sum()+3*bucket)/(exact.size+3) else bucket
                variant to (35.0*value).roundToInt().coerceIn(-35,35)
            }
        }.toMap()

    companion object {
        private fun band(minutes: Int) = when (minutes) {
            in 1..20 -> 1
            in 21..30 -> 2
            in 31..60 -> 3
            else -> 0
        }

        fun predictedStep(nominalSeconds: Int, factor: Double): Long =
            ceil(nominalSeconds.coerceAtLeast(0) * factor.coerceIn(1.0, 1.6)).toLong()
    }
}
