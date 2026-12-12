package com.huntersystem.app

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class HunterMissionWindowTest {
    @Test fun showsFourSetsOfTwelve() {
        assertEquals("4 × 12",hunterMissionDoseLabel(List(4){12},false,false))
    }
    @Test fun namesSecondsAndSides() {
        assertEquals("3 × 30 s por lado",hunterMissionDoseLabel(List(3){30},true,true))
    }
    @Test fun preservesTheOrderOfUnevenSets() {
        assertEquals("2 × 12 + 1 × 13 + 1 × 12",hunterMissionDoseLabel(listOf(12,12,13,12),false,false))
    }
    @Test fun doesNotInventMissingDoses() {
        assertNull(hunterMissionDoseLabel(emptyList(),false,false))
        assertNull(hunterMissionDoseLabel(listOf(12,0),false,false))
    }
}
