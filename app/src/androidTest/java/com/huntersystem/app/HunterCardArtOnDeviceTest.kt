package com.huntersystem.app

import android.graphics.Bitmap
import android.graphics.BitmapFactory
import androidx.test.core.app.ActivityScenario
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import androidx.test.uiautomator.By
import androidx.test.uiautomator.UiDevice
import androidx.test.uiautomator.Until
import org.junit.Assert.*
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class HunterCardArtOnDeviceTest {
    private val test = InstrumentationRegistry.getInstrumentation()
    private val device = UiDevice.getInstance(test)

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
        fun visible(text: String, contains: Boolean = false, scroll: Boolean = false): androidx.test.uiautomator.UiObject2 {
            val query = if (contains) By.textContains(text) else By.text(text)
            if (scroll) repeat(5) {
                val found = device.wait(Until.findObject(query), 1_500)
                if (found != null) return found
                val x = (device.displayWidth * .76).toInt()
                device.swipe(x, device.displayHeight * 73 / 100, x, device.displayHeight * 40 / 100, 25)
            }
            return checkNotNull(device.wait(Until.findObject(query), 20_000)) { "No se encontró $text" }
        }
        fun capture(name: String) {
            val png = checkNotNull(test.uiAutomation.takeScreenshot())
            try {
                test.targetContext.openFileOutput("tarjeta-$name.png", 0).use {
                    check(png.compress(Bitmap.CompressFormat.PNG, 100, it))
                }
            } finally { png.recycle() }
        }
        ActivityScenario.launch(MainActivity::class.java).use { scenario ->
            visible("PASO 1 DE 4")
            val fields = device.findObjects(By.clazz("android.widget.EditText"))
            assertTrue(fields.size >= 2)
            fields[0].text = "Prueba Monarca"
            fields[1].text = "25"
            visible("SIGUIENTE ›").click()
            visible("PASO 2 DE 4")
            visible("SIGUIENTE ›").click()
            visible("PASO 3 DE 4")
            visible("Personaje de la tarjeta", contains = true, scroll = true).click()
            visible("Guardiana", scroll = true).click()
            visible("Fondo de tarjeta", contains = true, scroll = true).click()
            visible("Niebla violeta", scroll = true).click()
            device.waitForIdle()
            visible("Vista previa del cazador", scroll = true)
            assertTrue(device.wait(Until.hasObject(By.desc("Guardiana · rango E")), 12_000))
            assertTrue(device.wait(Until.hasObject(By.desc("Fondo · Biblioteca lunar")), 12_000))
            capture("perfil")
            visible("SIGUIENTE ›").click()
            visible("PASO 4 DE 4")
            visible("He revisado mi información y deseo activar mi perfil de cazador.", scroll = true).click()
            visible("ACTIVAR PERFIL").click()
            visible("SISTEMA ACTIVADO")
            visible("ENTRAR AL SISTEMA").click()
            visible("Tu evolución", scroll = true)
            assertTrue(device.wait(Until.hasObject(By.desc("Guardiana · rango E")), 12_000))
            assertTrue(device.wait(Until.hasObject(By.desc("Fondo · Biblioteca lunar")), 12_000))
            capture("panel")
            scenario.recreate()
            visible("Tu evolución", scroll = true)
            assertTrue(device.wait(Until.hasObject(By.desc("Guardiana · rango E")), 12_000))
            assertTrue(device.wait(Until.hasObject(By.desc("Fondo · Biblioteca lunar")), 12_000))
        }
    }
}
