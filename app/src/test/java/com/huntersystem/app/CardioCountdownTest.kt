package com.huntersystem.app

import org.junit.Assert.*
import org.junit.Test

class CardioCountdownTest {
    @Test fun usesElapsedTimeAndCanResumeAtTheSavedRemainder() {
        val first=CardioCountdown(10_000L,2700)
        assertEquals("45:00",cardioClockText(first.remaining(10_000L)))
        assertEquals("44:59",cardioClockText(first.remaining(11_000L)))
        assertEquals(720,first.elapsed(730_800L))
        assertEquals("33:00",cardioClockText(first.remaining(730_800L)))
        val resumed=CardioCountdown(90_000L,1980)
        assertEquals(1980,resumed.elapsed(resumed.endsAt+60_000L))
        assertEquals("0:00",cardioClockText(resumed.remaining(resumed.endsAt+60_000L)))
    }

    @Test fun noticesAppearWhenBackgroundedOrLockedButOnlyForAnActiveCountdown() {
        assertFalse(showCardioNotice(true,false,45_000L))
        assertTrue(showCardioNotice(true,true,45_000L))
        assertTrue(showCardioNotice(false,false,45_000L))
        assertTrue(showCardioNotice(false,true,45_000L))
        assertFalse(showCardioNotice(false,true,0L))
    }
}
