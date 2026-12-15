package com.huntersystem.app

import android.content.pm.ActivityInfo
import android.content.res.Configuration
import androidx.test.core.app.ActivityScenario
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import androidx.test.uiautomator.By
import androidx.test.uiautomator.UiDevice
import androidx.test.uiautomator.Until
import java.io.File
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class RankMotionOnDeviceTest {
    @Test fun promotionConfirmsAndContinues() {
        val instrumentation = InstrumentationRegistry.getInstrumentation()
        val context = instrumentation.targetContext
        val args = InstrumentationRegistry.getArguments()
        val light = args.getString("theme") == "light"
        val landscape = args.getString("wide") == "true"
        val store = HunterRepository.get(context)
        store.saveProfile(obj("name" to "QA ascenso", "age" to 30, "difficulty" to "basic",
            "trainingMode" to "missions", "equipment" to "body", "bodyAvailable" to true,
            "modalities" to arr(listOf("body")), "minutes" to 20,
            "theme" to if (light) "light" else "dark"))
        repeat(30) { if (RankXp.rank(store.hunterXp()) == "E") store.awardHunterXp("qa-motion:$it", 0, 5) }
        store.save()
        val promotion = checkNotNull(store.rankPromotion)
        check(promotion.from == "E" && promotion.to == "D")
        store.claimDailyMissionNotice(today())
        NativeNavigationSnapshot.saveForNextLaunch(context, NativeUi(store))
        val device = UiDevice.getInstance(instrumentation)
        val output = File(context.getExternalFilesDir(null), "rank-motion")
        output.mkdirs()
        try {
            ActivityScenario.launch(MainActivity::class.java).use { scenario ->
                if (landscape) {
                    scenario.onActivity { it.requestedOrientation = ActivityInfo.SCREEN_ORIENTATION_LANDSCAPE }
                    val deadline = android.os.SystemClock.elapsedRealtime() + 12_000
                    var wide = false
                    while (!wide && android.os.SystemClock.elapsedRealtime() < deadline) {
                        scenario.onActivity { wide = it.resources.configuration.orientation == Configuration.ORIENTATION_LANDSCAPE }
                        if (!wide) android.os.SystemClock.sleep(100)
                    }
                    check(wide)
                }
                val heading = By.textContains("Rango D confirmado")
                check(device.wait(Until.hasObject(heading), 25_000))
                device.takeScreenshot(File(output, "confirmed.png"))
                val button = By.text("Continuar")
                repeat(12) {
                    val b = device.findObject(button)?.visibleBounds
                    if (b == null || b.height() < 14) {
                        device.swipe(device.displayWidth / 3, device.displayHeight * 3 / 4,
                            device.displayWidth / 3, device.displayHeight / 2, 35)
                    }
                }
                val visible = checkNotNull(device.wait(Until.findObject(button), 5_000)).visibleBounds
                check(device.click(visible.centerX(), visible.centerY()))
                check(device.wait(Until.gone(heading), 5_000))
                check(store.rankPromotion == null)
            }
        } finally {
            device.takeScreenshot(File(output, "end.png"))
            device.dumpWindowHierarchy(File(output, "end.xml"))
        }
    }
}
