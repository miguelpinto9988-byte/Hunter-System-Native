package com.huntersystem.app.planning

/** Preserve all approved presets; custom times interpolate the same safe
 * guide bands. No extension beyond the existing 10–60 minute range. */
internal object RoutineDurationPolicy {
    const val MIN = 10
    const val MAX = 60
    val supported = MIN..MAX
    val presets = listOf(10, 15, 20, 30, 45, 60)
    private val minima = listOf(8, 13, 18, 27, 43, 55)

    fun band(minutes: Int): LongRange {
        // Legacy profiles outside the UI range keep their original exact budget.
        if (minutes !in supported) return minutes * 60L..minutes * 60L
        val exact = presets.indexOf(minutes)
        val low = if (exact >= 0) minima[exact] * 60L else {
            val hi = presets.indexOfFirst { it > minutes }
            val before = hi - 1
            val width = presets[hi] - presets[before]
            minima[before] * 60L +
                (minima[hi] - minima[before]) * 60L * (minutes - presets[before]) / width
        }
        return low..minutes * 60L
    }

    fun preferredCount(minutes: Int): Int? = when (minutes) {
        in MIN..15 -> 3
        in 16..20 -> 4
        in 21..30 -> 5
        in 31..45 -> 6
        in 46..MAX -> 7
        else -> null
    }
}
