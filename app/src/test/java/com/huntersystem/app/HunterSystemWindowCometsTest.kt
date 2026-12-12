package com.huntersystem.app

import androidx.compose.ui.graphics.Color
import org.junit.Assert.*
import org.junit.Test

class HunterSystemWindowCometsTest {
    @Test fun cornerPeakIsWhiteInBothPalettesWithoutChangingTheTail() {
        val accents = listOf(Color(0xff2963ca),Color(0xff9db6ff))
        val atCorner = hunterCometCornerPulse(0f)
        assertEquals(1f,atCorner,0.001f)
        for (accent in accents) {
            assertEquals(accent,hunterCometTipTint(accent,1f,0f))
            assertEquals(accent,hunterCometTipTint(accent,0f,atCorner))
            val tip = hunterCometTipTint(accent,1f,atCorner)
            assertEquals(hunterCometApprovedWhite,tip)
        }
        assertTrue(hunterCometCornerPulse(.035f) > hunterCometCornerPulse(-.035f))
        assertTrue(hunterCometCornerPulse(.20f) < .001f)
        assertEquals(7.1f,hunterCometStroke(5f,atCorner),.001f)
        assertEquals(2,hunterCometTailShares.size)
        assertTrue(hunterCometWidthDp(600) > hunterCometWidthDp(375))
        assertEquals(9000L,hunterCometLoopMillis)
    }
}
