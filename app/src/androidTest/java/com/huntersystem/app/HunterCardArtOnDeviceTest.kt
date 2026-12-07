package com.huntersystem.app

import android.graphics.Bitmap
import android.graphics.BitmapFactory
import androidx.compose.ui.test.*
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import androidx.test.uiautomator.By
import androidx.test.uiautomator.UiDevice
import androidx.test.uiautomator.Until
import org.junit.Assert.*
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class HunterCardArtOnDeviceTest {
    private val test = InstrumentationRegistry.getInstrumentation()
    @get:Rule val compose = createAndroidComposeRule<MainActivity>()

    @Test fun allSixRankSeriesDecodeWithAlphaAndLegacyPathsStayValid() {
        val assets = test.targetContext.assets
        val ranked = profileHunterFigures
            .filter { upgradedHunterArtwork(it.first, "", "E") != null }
            .flatMap { (id, _) -> "EDCBAS".map { rank -> checkNotNull(upgradedHunterArtwork(id, "", rank.toString())) } }
        assertEquals(36, ranked.toSet().size)
        assertEquals(36, assets.list("hunter-card-evolution")?.count { it.endsWith(".webp") })
        ranked.forEach { path ->
            val bmp = checkNotNull(assets.open(path).use { BitmapFactory.decodeStream(it) }) { path }
            try {
                assertTrue(path, bmp.hasAlpha())
                assertTrue(path, bmp.width >= 300 && bmp.height >= 300)
                assertTrue(path, android.graphics.Color.alpha(bmp.getPixel(0, 0)) < 100)
            } finally { bmp.recycle() }
        }
        for (id in listOf("reader", "regressor", "alternate")) {
            assertNull(upgradedHunterArtwork(id, "", "S"))
            assets.open(hunterEvolutionAssetPath(id, "", "S")).use { assertTrue(it.read() >= 0) }
        }
        assertEquals(upgradedHunterArtwork("hunter-female", "", "A"), upgradedHunterArtwork("hunter", "female", "A"))
        assertEquals(upgradedHunterArtwork("guardian", "", "E"), upgradedHunterArtwork("guardian", "", "?"))
    }

    @Test fun choosePortraitAndSceneInProfileAndKeepOnDashboard() {
        fun tap(text: String, substring: Boolean = false, scroll: Boolean = false) {
            val node = compose.onNodeWithText(text, substring = substring)
            if (scroll) node.performScrollTo()
            node.performClick()
        }
        fun art() {
            for (desc in listOf("Guardiana · rango E", "Fondo · Biblioteca lunar")) {
                compose.waitUntil(15_000) { 
                    compose.onAllNodesWithContentDescription(desc, useUnmergedTree = true)
                        .fetchSemanticsNodes().isNotEmpty()
                }
            }
        }
        fun capture(name: String) {
            compose.waitForIdle()
            val png = checkNotNull(test.uiAutomation.takeScreenshot())
            try {
                test.targetContext.openFileOutput("tarjeta-$name.png", 0).use {
                    check(png.compress(Bitmap.CompressFormat.PNG, 100, it))
                }
            } finally { png.recycle() }
        }
        compose.onNodeWithText("PASO 1 DE 4").assertIsDisplayed()
        val fields = compose.onAllNodes(hasSetTextAction())
        fields[0].performTextReplacement("Prueba Monarca")
        fields[1].performTextReplacement("25")
        tap("SIGUIENTE ›")
        compose.onNodeWithText("PASO 2 DE 4").assertIsDisplayed()
        tap("SIGUIENTE ›")
        compose.onNodeWithText("PASO 3 DE 4").assertIsDisplayed()
        tap("Personaje de la tarjeta", substring = true, scroll = true)
        tap("Guardiana", scroll = true)
        tap("Fondo de tarjeta", substring = true, scroll = true)
        tap("Niebla violeta", scroll = true)
        compose.onNodeWithText("Rango E", useUnmergedTree = true).performScrollTo()
        art()
        capture("perfil")
        tap("SIGUIENTE ›")
        compose.onNodeWithText("PASO 4 DE 4").assertIsDisplayed()
        tap("He revisado mi información y deseo activar mi perfil de cazador.", scroll = true)
        tap("ACTIVAR PERFIL")
        tap("ENTRAR AL SISTEMA")
        compose.onNodeWithText("Tu evolución").performScrollTo()
        art()
        capture("panel")
        compose.activityRule.scenario.recreate()
        compose.onNodeWithText("Tu evolución").performScrollTo()
        art()
    }
}
