package com.huntersystem.app

/** Single rank and reward policy shared by daily and standalone training. */
internal object RankXp {
    private val thresholds = intArrayOf(0, 1_000, 3_000, 6_000, 10_000, 16_000)
    private val names = listOf("E", "D", "C", "B", "A", "S")

    fun rankIndex(xp: Int): Int = thresholds.indexOfLast { xp >= it }.coerceAtLeast(0)
    fun rank(xp: Int) = names[rankIndex(xp)]
    fun currentThreshold(xp: Int) = thresholds[rankIndex(xp)]
    fun nextThreshold(xp: Int) = thresholds.getOrElse(rankIndex(xp) + 1) { 0 }
    // Preserve the rank previously derived from legacy levels (1 + xp/300, five levels per rank).
    fun migrationBaseline(legacyXp: Int): Int =
        maxOf(legacyXp, thresholds[(legacyXp.coerceAtLeast(0) / 1_500).coerceAtMost(5)])

    fun reward(currentXp: Int, difficulty: Int, primaryExercises: Int): Int {
        if (primaryExercises <= 0) return 0
        val intensity = difficulty.coerceIn(0, 2)
        val count = (primaryExercises - 3).coerceIn(0, 4)
        return 100 + 50 * rankIndex(currentXp) + 30 * intensity + ((90 * count + 2) / 4)
    }

    /** Difficulty selected by the user is the starting point, not a permanent cap. */
    fun trainingLevel(startingLevel: Int, rankIndex: Int): Int =
        (startingLevel.coerceIn(0, 2) + when {
            rankIndex >= 4 -> 2
            rankIndex >= 2 -> 1
            else -> 0
        }).coerceAtMost(2)
}

internal fun isRankXpPrimary(item: org.json.JSONObject): Boolean =
    !item.b("archived") && !item.b("cardioExtra") && item.s("progressStatus") != "SKIPPED"
