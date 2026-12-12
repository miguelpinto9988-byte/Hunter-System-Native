package com.huntersystem.app.planning

/**
 * Offline strength starting limits, not a model of an individual’s reps to failure.
 *
 * Evidence reviewed:
 * - Currier et al., ACSM 2026, doi:10.1249/MSS.0000000000003897: multiple effective
 *   prescriptions, adequate effort and progressive resistance; failure is not required.
 * - Refalo et al. 2024, doi:10.1080/02640414.2024.2321021: similar quadriceps growth
 *   at 1–2 RIR versus failure in this trained sample, with more fatigue at failure.
 * - Nuzzo et al. 2024, doi:10.1007/s40279-023-01937-7: repetitions at a relative load
 *   vary by exercise and individual; do not infer someone's failure from demographics.
 *
 * The set limits here are deliberately conservative product defaults, not published
 * thresholds for hypertrophy. The catalog, symptom gates, recovery and actual history
 * take precedence. Neither rank XP nor sex, stature or body mass implies a load/RIR.
 */
internal object OfflineStrengthDosePolicy {
    private data class SetLimits(val unfamiliar: Int, val familiar: Int)
    private val byLevel = listOf(SetLimits(2, 3), SetLimits(3, 4), SetLimits(3, 5))

    fun maximumSets(
        declaredLevel: Int, catalogSets: Int, completedRepetitions: List<Int>,
        restricted: Boolean, higherDemandMovement: Boolean, adult: Boolean, sessionCount: Int = 1
    ): Int {
        val catalogLimit = catalogSets.coerceAtLeast(1)
        if (restricted) return 1
        if (higherDemandMovement) return minOf(catalogLimit, 2)
        val level = byLevel[declaredLevel.coerceIn(0, byLevel.lastIndex)]
        val verified = completedRepetitions.isNotEmpty() && completedRepetitions.all { it > 0 }
        val ceiling = when {
            !adult -> minOf(2, level.unfamiliar)
            !verified -> level.unfamiliar
            else -> minOf(level.familiar, maxOf(level.unfamiliar, completedRepetitions.size))
        }
        val crowded = if (sessionCount >= 6 && declaredLevel == 0) 1 else ceiling
        return minOf(catalogLimit, ceiling, crowded)
    }
}
