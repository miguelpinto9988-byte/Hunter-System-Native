package com.huntersystem.app

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class RankXpTest {
    @Test fun ranksChangeOnlyAtPublishedThresholds() {
        val thresholds = listOf(0, 1_000, 3_000, 6_000, 10_000, 16_000)
        val rankNames = listOf("E", "D", "C", "B", "A", "S")
        thresholds.forEachIndexed { index, xp ->
            assertEquals(rankNames[index], RankXp.rank(xp))
            assertEquals(thresholds.getOrElse(index + 1) { 0 }, RankXp.nextThreshold(xp))
            if (index > 0) assertEquals(rankNames[index - 1], RankXp.rank(xp - 1))
        }
        assertEquals("S", RankXp.rank(Int.MAX_VALUE))
    }

    @Test fun rewardsRespectAllPublishedBandsAndRequireCompletedPrimaryWork() {
        listOf(0, 1_000, 3_000, 6_000, 10_000, 16_000).forEachIndexed { index, xp ->
            val minimum = 100 + index * 50
            assertEquals(0, RankXp.reward(xp, 2, 0))
            assertEquals(minimum, RankXp.reward(xp, 0, 1))
            assertEquals(minimum, RankXp.reward(xp, 0, 3))
            assertEquals(minimum + 150, RankXp.reward(xp, 2, 7))
            assertEquals(minimum + 150, RankXp.reward(xp, 99, 99))
            assertTrue(RankXp.reward(xp, 1, 3) > RankXp.reward(xp, 0, 3))
            assertTrue(RankXp.reward(xp, 1, 4) > RankXp.reward(xp, 1, 3))
        }
    }

    @Test fun migrationNeverLowersVisibleRankOrErasesHistoricalXp() {
        for (oldXp in 0..25_000) {
            val migrated = RankXp.migrationBaseline(oldXp)
            assertTrue(migrated >= oldXp)
            assertTrue(RankXp.rankIndex(migrated) >= (oldXp / 1_500).coerceAtMost(5))
        }
    }

    @Test fun aBasicOrIntermediateStartCanBecomeAdvancedWithoutEditingProfile() {
        assertEquals(0, RankXp.trainingLevel(0, 0))
        assertEquals(1, RankXp.trainingLevel(1, 0))
        assertEquals(2, RankXp.trainingLevel(2, 0))
        assertEquals(1, RankXp.trainingLevel(0, 2))
        assertEquals(2, RankXp.trainingLevel(0, 4))
        assertEquals(2, RankXp.trainingLevel(1, 4))
        assertEquals(2, RankXp.trainingLevel(2, 5))
    }
}
