package com.huntersystem.app.planning

import java.time.LocalDate
import org.junit.Assert.*
import org.junit.Test

class LoadReviewTest {
    private val today = LocalDate.of(2026, 12, 1)
    private fun row(days: Long, reps: Double = 10.0, effort: Int? = 3, kg: Double = 40.0,
                    interrupted: Boolean = false) =
        ConfirmedLoadDay(today.minusDays(days), List(3) { kg }, List(3) { reps }, effort, interrupted)

    @Test fun readyUsesExactlyTheDatesAndWeightsThatProducedTheDecision() {
        val history = listOf(row(6), row(2), row(4), row(-1))
        val review = ConfirmedLoadPolicy.review(today, history, listOf(47.5, 42.5), 10.0, false)
        assertEquals(LoadReference(40.0, 42.5), review.reference)
        assertEquals(LoadReason.READY, review.reason)
        assertEquals(listOf(today.minusDays(2), today.minusDays(4)), review.evidence.map { it.date })
        assertEquals(listOf(10.0, 10.0, 10.0), review.evidence.first().repetitions)
    }

    @Test fun retentionExplainsTheActualGateWithoutChangingTheExistingDecision() {
        val cases = listOf(
            listOf(row(2)) to LoadReason.NEED_SESSIONS,
            listOf(row(2), row(4, reps = 8.0)) to LoadReason.NEED_REPS,
            listOf(row(2), row(4, effort = null)) to LoadReason.NEED_EFFORT,
            listOf(row(2), row(4, kg = 35.0)) to LoadReason.NEED_COMPARABLE_LOAD,
            listOf(row(2, effort = 8), row(4)) to LoadReason.RECENT_RISK,
            listOf(row(2, interrupted = true), row(4)) to LoadReason.RECENT_RISK
        )
        for ((history, expected) in cases) {
            val review = ConfirmedLoadPolicy.review(today, history, listOf(42.5), 10.0, false)
            assertEquals(expected, review.reason)
            assertNull(review.reference.candidateKg)
            assertEquals(40.0, checkNotNull(review.reference.rememberedKg), 0.0)
        }
        val history = listOf(row(2), row(4))
        assertEquals(LoadReason.NO_NEXT_WEIGHT, ConfirmedLoadPolicy.review(today, history, emptyList(), 10.0, false).reason)
        assertEquals(LoadReason.SUPPRESSED, ConfirmedLoadPolicy.review(today, history, listOf(42.5), 10.0, true).reason)
        assertEquals(LoadReason.NO_HISTORY, ConfirmedLoadPolicy.review(today, emptyList(), listOf(42.5), 10.0, false).reason)
    }
}
