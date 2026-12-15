package com.huntersystem.app

import android.os.SystemClock
import androidx.test.core.app.ActivityScenario
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import androidx.test.uiautomator.By
import androidx.test.uiautomator.BySelector
import androidx.test.uiautomator.UiDevice
import java.io.File
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class SceneTransitionOnDeviceTest {
    @Test fun measuresRealTabsAndModalTransitions() {
        MissionFrameFixtureOnDeviceTest().seedDashboardWithRealRoutine()
        val instrumentation = InstrumentationRegistry.getInstrumentation()
        val device = UiDevice.getInstance(instrumentation)
        val panelTab = By.descStartsWith("Panel")
        val missionTab = By.descStartsWith("Misiones")
        val panelSelected = By.desc("Panel, seleccionada")
        val missionSelected = By.desc("Misiones, seleccionada")
        val panelContent = By.textStartsWith("Bienvenido")
        val missionContent = By.text("Tus misiones")
        val routineTab = By.descStartsWith("Rutinas")
        val routineSelected = By.desc("Rutinas, seleccionada")
        val routineContent = By.text("Centro de rutinas")
        val hunterLibrary = By.text("Biblioteca Hunter")
        val hunterContents = By.text("Biblioteca de rutinas")
        val goalsLink = By.textStartsWith("VER TODAS")
        val goalsContent = By.text("Tus objetivos")
        val goalButton = By.text("+ Añadir objetivo")
        val goalSave = By.text("Guardar objetivo")
        val panelMission = By.text("Ver rutina de hoy")
        val modal = By.textContains("MISIÓN SELECCIONADA")
        val calendarButton = By.textContains("REVISAR OTRAS FECHAS")
        val calendar = By.text("Selecciona una fecha")
        val output = File(instrumentation.targetContext.getExternalFilesDir(null), "transition-qa")
        output.mkdirs()

        fun awaitVisible(selector: BySelector, timeout: Long = 12_000, absent: BySelector? = null,
                         companion: BySelector? = null): Long {
            val deadline = SystemClock.elapsedRealtime() + timeout
            while (SystemClock.elapsedRealtime() < deadline) {
                if (device.hasObject(selector) && (absent == null || !device.hasObject(absent)) &&
                    (companion == null || device.hasObject(companion))) return SystemClock.elapsedRealtime()
                SystemClock.sleep(45)
            }
            error("Vista no confirmada: $selector, ausente=$absent, contenido=$companion")
        }

        fun restoreHeading(heading: BySelector) {
            repeat(14) {
                if (device.hasObject(heading)) return
                device.swipe(device.displayWidth / 4, device.displayHeight * 43 / 100,
                    device.displayWidth / 4, device.displayHeight * 74 / 100, 35)
                SystemClock.sleep(160)
            }
            awaitVisible(heading)
        }

        fun target(selector: BySelector, scroll: Boolean): android.graphics.Point {
            val attempts = if (scroll) 14 else 1
            repeat(attempts) {
                val b = device.findObject(selector)?.visibleBounds
                if (b != null && b.height() >= 19 && b.centerY() > 35 &&
                    (if (scroll) b.centerY() < device.displayHeight * 84 / 100 else true)) {
                    return android.graphics.Point(b.centerX(), b.centerY())
                }
                if (scroll) {
                    device.swipe(device.displayWidth / 4, device.displayHeight * 71 / 100,
                        device.displayWidth / 4, device.displayHeight * 56 / 100, 36)
                    SystemClock.sleep(160)
                }
            }
            error("Control no visible para tocar: $selector")
        }

        fun tapMeasure(label: String, trigger: BySelector, destination: BySelector,
                       scroll: Boolean = false, companion: BySelector? = null) {
            val hit = target(trigger, scroll)
            val start = SystemClock.elapsedRealtime()
            check(device.click(hit.x, hit.y))
            val visible = awaitVisible(destination, companion = companion)
            println("Hunter transition QA: $label ${visible - start} ms [elapsed=${start}..${visible}] (tap ${hit.x},${hit.y})")
        }

        fun backMeasure(label: String, destination: BySelector, gone: BySelector) {
            val start = SystemClock.elapsedRealtime()
            // UiDevice can return false after delivering Back when the animated
            // modal prevents its idle wait. Grade the observed destination instead.
            device.executeShellCommand("input keyevent KEYCODE_BACK")
            val visible = awaitVisible(destination, absent = gone)
            println("Hunter transition QA: $label ${visible - start} ms [elapsed=${start}..${visible}] (back)")
        }

        ActivityScenario.launch(MainActivity::class.java).use {
            try {
                awaitVisible(panelSelected, 45_000, companion = panelContent)
                repeat(4) { index ->
                    val sample = if (index == 0) "first" else "warm-$index"
                    tapMeasure("Panel→Misiones $sample", missionTab, missionSelected, companion = missionContent)
                    tapMeasure("Calendar open $sample", calendarButton, calendar, scroll = true)
                    backMeasure("Calendar close $sample", missionSelected, calendar)
                    restoreHeading(missionContent)
                    tapMeasure("Misiones→Panel $sample", panelTab, panelSelected, companion = panelContent)
                    tapMeasure("Mission open $sample", panelMission, modal, scroll = true)
                    backMeasure("Mission close $sample", panelSelected, modal)
                    restoreHeading(panelContent)
                    tapMeasure("Panel→Rutinas $sample", routineTab, routineSelected, companion = routineContent)
                    tapMeasure("Biblioteca open $sample", hunterLibrary, hunterContents, scroll = true)
                    backMeasure("Biblioteca close $sample", routineContent, hunterContents)
                    tapMeasure("Rutinas→Panel $sample", panelTab, panelSelected, companion = panelContent)
                }
                tapMeasure("Panel→Objetivos", goalsLink, goalsContent, scroll = true)
                repeat(4) { index ->
                    val sample = if (index == 0) "first" else "warm-$index"
                    tapMeasure("Goal editor open $sample", goalButton, goalSave, scroll = true)
                    backMeasure("Goal editor close $sample", goalsContent, goalSave)
                }
                check(HunterRepository.get(instrumentation.targetContext).state.a("goals").length() == 0)

            } catch (failure: Throwable) {
                device.takeScreenshot(File(output, "failure.png"))
                device.dumpWindowHierarchy(File(output, "failure.xml"))
                throw failure
            }
        }
    }
}
