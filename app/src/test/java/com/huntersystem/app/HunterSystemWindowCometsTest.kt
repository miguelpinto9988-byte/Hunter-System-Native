package com.huntersystem.app

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import org.junit.Assert.*
import org.junit.Test

class HunterSystemWindowCometsTest {
    @Test fun cometCornerPeaksFollowTheRimCenterlineInPhoneAndTabletLayouts() {
        for ((w, h) in listOf(360f to 600f, 872f to 440f, 48f to 30f)) {
            val rim = checkNotNull(hunterWindowRimGeometry(w, h, inset = 1f, preferredCut = 12f))
            val cut = minOf(12f, w / 5f, h / 5f)
            val points = rim.vertices
            assertEquals(Offset(cut + 1f, 1f), points.first())
            assertEquals(Offset(w - 1f, cut + 1f), points[2])
            var distance = 0f
            val corners = ArrayList<Float>()
            for (i in points.indices) {
                val start = points[i]
                val end = points[(i + 1) % points.size]
                val segment = (end - start).getDistance()
                if (i % 2 == 1) corners += distance + .5f * segment
                distance += segment
            }
            assertArrayEquals(corners.toFloatArray(), rim.cornerMidpointDistances(), .001f)
        }
        assertNull(hunterWindowRimGeometry(7f, 30f, inset = 1f, preferredCut = 12f))
    }

    @Test fun lightThemeMovesOnlyTheTrackAndLeavesDarkGeometryUntouched() {
        val rim = checkNotNull(hunterWindowRimGeometry(360f, 640f, 1f, 12f))
        val shift = .6f
        assertSame(rim, hunterCometOpticalTrack(rim, light = false, adjustment = shift))
        val track = hunterCometOpticalTrack(rim, light = true, adjustment = shift)
        assertEquals(rim.inset + shift, track.vertices[0].y, .001f)
        assertEquals(rim.width - rim.inset - shift, track.vertices[2].x, .001f)
        val originalChamfer = rim.vertices[0].let { it.x + it.y }
        val movedChamfer = track.vertices[0].let { it.x + it.y }
        assertEquals(shift * kotlin.math.sqrt(2f), movedChamfer - originalChamfer, .001f)
        assertEquals(5f, hunterCometStroke(5f, 0f), .001f)
        assertEquals(7.1f, hunterCometStroke(5f, 1f), .001f)
    }

    @Test fun particlesAndTailWrapTheClosedRimWithoutLeavingItsLength() {
        assertEquals(99f, hunterWrapCometDistance(-1f, 100f), .001f)
        assertEquals(0f, hunterWrapCometDistance(100f, 100f), .001f)
        assertEquals(1f, hunterWrapCometDistance(201f, 100f), .001f)
        assertTrue(hunterCometTailShares[0] > hunterCometTailShares[1])
    }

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

    @Test fun brightCornerPulseStaysOnEachTrackInPortraitAndLandscape() {
        for ((width, height) in listOf(360f to 640f, 640f to 360f, 768f to 1024f, 1024f to 768f)) {
            val rim = checkNotNull(hunterWindowRimGeometry(width, height, 1f, 12f))
            for (light in listOf(false, true)) {
                val track = hunterCometOpticalTrack(rim, light, .6f)
                val points = track.vertices
                val segments = points.indices.map { (points[(it + 1) % points.size] - points[it]).getDistance() }
                val total = segments.sum()
                val corners = track.cornerMidpointDistances()
                assertEquals(4, corners.size)
                for ((corner, midpoint) in corners.withIndex()) {
                    val bevelIndex = corner * 2 + 1
                    val segmentStart = segments.take(bevelIndex).sum()
                    assertEquals(segmentStart + segments[bevelIndex] / 2f, midpoint, .002f)
                    val centerPulse = hunterCometCornerPulse(
                        (hunterWrapCometDistance(midpoint + total, total) - midpoint) / total
                    )
                    assertEquals(1f, centerPulse, .001f)
                    assertTrue(hunterCometStroke(5f, centerPulse) > hunterCometStroke(5f, 0f))
                }
            }
        }
    }
}
