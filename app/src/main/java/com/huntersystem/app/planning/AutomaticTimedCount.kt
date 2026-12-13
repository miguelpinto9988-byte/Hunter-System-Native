package com.huntersystem.app.planning

/** Count is a search choice, never a reason to enlarge a dose or loosen the time band. */
internal object AutomaticTimedCount {
    const val MAX = 10

    fun order(minutes: Int, adaptation: Adaptation, previousCount: Int? = null): List<Int> {
        val preferred = when (minutes) {
            10 -> 3
            15 -> 3
            20 -> 4
            30 -> 5
            45 -> 6
            60 -> 7
            else -> return emptyList()
        }
        val cap = when (adaptation) {
            Adaptation.RECOVER_ONE -> 1
            Adaptation.REDUCE_TWO -> 2
            else -> MAX
        }
        val start = (previousCount ?: preferred).coerceIn(1, cap)
        // Preserve progression's preferred volume; try extra exercises when a
        // shorter plan cannot fill the window, then smaller safe alternatives.
        return (start..cap).toList() + (start-1 downTo 1).toList()
    }
}
