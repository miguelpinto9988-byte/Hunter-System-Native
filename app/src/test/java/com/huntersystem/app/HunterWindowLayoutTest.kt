package com.huntersystem.app

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class HunterWindowLayoutTest {
    @Test fun shortDialogsStayNarrowerThanContentWindows() {
        assertEquals(560, hunterWindowWidthLimit("delete-goal"))
        assertEquals(560, hunterWindowWidthLimit("confirm-import"))
        assertTrue(hunterWindowWidthLimit("goal-edit") < hunterWindowWidthLimit("routine"))
        assertTrue(hunterWindowWidthLimit("progress-survey") < hunterWindowWidthLimit("session"))
    }

    @Test fun guidedArtworkRespondsToTheSpaceItActuallyHas() {
        assertEquals(116, hunterWideDemoHeight(220f, 170f))
        assertEquals(234, hunterWideDemoHeight(400f, 300f))
        assertEquals(490, hunterWideDemoHeight(1000f, 900f))
    }
}
