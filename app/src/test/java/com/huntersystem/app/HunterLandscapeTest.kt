package com.huntersystem.app

import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class HunterLandscapeTest {
    @Test fun railUsesActualWindowShape() {
        assertTrue(hunterUsesSideRail(740f, 360f))
        assertTrue(hunterUsesSideRail(1280f, 800f))
        assertFalse(hunterUsesSideRail(800f, 1280f))
        assertFalse(hunterUsesSideRail(360f, 740f))
        assertFalse(hunterUsesSideRail(700f, 700f))
        assertFalse(hunterUsesSideRail(1f, 0f))
    }

    @Test fun twoColumnsRequireLayoutWidthAfterNavigationAndCompanion() {
        assertFalse(hunterUsesLandscapeColumns(false, 900f))
        assertFalse(hunterUsesLandscapeColumns(true, 539f))
        assertTrue(hunterUsesLandscapeColumns(true, 540f))
        assertTrue(hunterUsesLandscapeColumns(true, 1000f))
    }
}
