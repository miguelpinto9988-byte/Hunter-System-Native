package com.huntersystem.app

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.requiredSize
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Modifier
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onAllNodesWithTag
import androidx.compose.ui.unit.dp
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test

class StartupArtworkOnDeviceTest {
    @get:Rule val compose = createComposeRule()

    @Test fun loadsPhoneArtworkAndKeepsBrandAndIndicator() = renders(300, 700, "hunter-boot-phone")
    @Test fun loadsWideArtworkInPortrait() = renders(420, 600, "hunter-boot-wide")
    @Test fun loadsWideArtworkInLandscape() = renders(610, 420, "hunter-boot-wide")

    private fun renders(width: Int, height: Int, artTag: String) {
        compose.setContent {
            CompositionLocalProvider(
                LocalMonarchMotion provides MonarchMotionSettings(
                    reduced = true, userReduced = true, systemReduced = false, setReduced = {}
                )
            ) {
                Box(Modifier.requiredSize(width.dp, height.dp)) { MonarchBootScreen(null) {} }
            }
        }
        compose.waitUntil(10_000) {
            compose.onAllNodesWithTag(artTag, useUnmergedTree = true).fetchSemanticsNodes().isNotEmpty()
        }
        assertEquals(1, compose.onAllNodesWithTag("hunter-boot-title", useUnmergedTree = true).fetchSemanticsNodes().size)
        assertEquals(1, compose.onAllNodesWithTag("hunter-boot-indeterminate", useUnmergedTree = true).fetchSemanticsNodes().size)
    }
}
