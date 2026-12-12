package com.huntersystem.app

import androidx.compose.ui.graphics.Color
import org.junit.Assert.*
import org.junit.Test

class HunterSystemWindowCometsTest {
    @Test fun cornerPeakIsWhiteInBothPalettesWithoutChangingTheTail() {
        val accents = listOf(Color(0xff2963ca),Color(0xff9db6ff))
        val atCorner = hunterCometCornerPulse(9f,46f)
        assertEquals(1f,atCorner,0.001f)
        for (accent in accents) {
            assertEquals(accent,hunterCometTipTint(accent,1f,0f))
            assertEquals(accent,hunterCometTipTint(accent,0f,atCorner))
            val tip = hunterCometTipTint(accent,1f,atCorner)
            assertTrue(tip.red>.98f && tip.green>.98f && tip.blue>.98f)
        }
        assertTrue(hunterCometCornerPulse(19f,46f) > hunterCometCornerPulse(33f,46f))
        assertEquals(0f,hunterCometCornerPulse(49f,46f),0.001f)
        assertTrue(hunterCometWidthDp(600) > hunterCometWidthDp(375))
        assertEquals(9000L,hunterCometLoopMillis)
    }
}
