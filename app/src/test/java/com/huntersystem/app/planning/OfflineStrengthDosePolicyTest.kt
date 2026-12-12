package com.huntersystem.app.planning

import org.junit.Assert.assertEquals
import org.junit.Test

class OfflineStrengthDosePolicyTest {
    @Test fun firstExposureDoesNotTreatLevelOrRankAsProvenTolerance() {
        fun limits(level: Int) = OfflineStrengthDosePolicy.maximumSets(level, 6, emptyList(),
            restricted=false, higherDemandMovement=false, adult=true)
        assertEquals(listOf(2,3,3), (0..2).map(::limits))
    }

    @Test fun basicDailyMissionsWithSevenExercisesUseASmallerDose() {
        assertEquals(1, OfflineStrengthDosePolicy.maximumSets(0,4,emptyList(),false,false,true,7))
        assertEquals(2, OfflineStrengthDosePolicy.maximumSets(0,4,emptyList(),false,false,true,2))
    }

    @Test fun actualSetsCanSupportACompatibleHigherCeilingButNeverOverrideRestrictions() {
        val known = listOf(12,12,10,8)
        fun limit(sets: Int, restricted: Boolean=false, hard: Boolean=false, adult: Boolean=true) =
            OfflineStrengthDosePolicy.maximumSets(2,sets,known,restricted,hard,adult)
        assertEquals(4, limit(5))
        assertEquals(2, limit(2))
        assertEquals(1, limit(5,restricted=true))
        assertEquals(2, limit(5,hard=true))
        assertEquals(2, limit(5,adult=false))
    }
}
