package com.huntersystem.app

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotEquals
import org.junit.Test

class ProfileStepTwoIconsTest {
    @Test fun matchingIconUsesTwoDifferentInksAndAdaptsToBothThemes() {
        for (key in listOf("strength","time:15","rest:90","exercise-count:7","mat","health")) {
            val light=profileStepTwoInks(key,false)
            val dark=profileStepTwoInks(key,true)
            assertNotEquals(light.first,light.second)
            assertNotEquals(dark.first,dark.second)
            assertNotEquals(light,dark)
        }
    }
    @Test fun chooserOptionsHaveDistinctIcons() {
        fun distinguish(category: String, ids: List<String>) {
            assertEquals(category,ids.size,ids.map { profileStepTwoIcon(category,it) }.toSet().size)
        }
        distinguish("objective",objectives.keys.toList())
        distinguish("minutes",listOf("10","15","20","30","45","60"))
        distinguish("rest",listOf("30","60","90"))
        distinguish("organization",listOf("rounds","exercise"))
        distinguish("equipment",listOf("body","db","gym") + materials.map { it.first } + gymOptions.map { it.first })
        distinguish("missions",(1..7).map(Int::toString))
        distinguish("exercises",(1..7).map(Int::toString))
        assertNotEquals(profileStepTwoIcon("minutes","30"),profileStepTwoIcon("rest","30"))
        assertNotEquals(profileStepTwoIcon("missions","5"),profileStepTwoIcon("exercises","5"))
    }
}
