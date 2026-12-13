package com.huntersystem.app

import android.content.ContextWrapper
import android.os.Bundle
import androidx.activity.compose.setContent
import androidx.test.core.app.ActivityScenario
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import androidx.test.uiautomator.By
import androidx.test.uiautomator.UiDevice
import androidx.test.uiautomator.Until
import java.io.File
import java.util.UUID
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class MissionWindowPreviewOnDeviceTest {
    @Test fun captureNativeMissionWindow() {
        val inst=InstrumentationRegistry.getInstrumentation()
        val args:Bundle=InstrumentationRegistry.getArguments()
        val dark=args.getString("captureTheme")=="dark"
        val landscape=args.getString("captureMode")=="landscape"
        val record=args.getString("captureComets")=="true"
        val device=UiDevice.getInstance(inst)
        val files=File(inst.targetContext.cacheDir,"mission-preview-"+UUID.randomUUID()).apply { mkdirs() }
        try {
            if(landscape)device.setOrientationLeft() else device.setOrientationNatural()
            ActivityScenario.launch(MainActivity::class.java).use { scenario ->
                var expected=""
                var readyTitle=""
                scenario.onActivity { activity ->
                    val store=NativeStore(object:ContextWrapper(activity.applicationContext) {
                        override fun getFilesDir():File=files
                    })
                    store.saveProfile(obj("name" to "Cazador", "age" to 30,"height" to 175,"weight" to 75,
                        "gender" to "male","theme" to if(dark)"dark" else "light",
                        "difficulty" to "intermediate","experience" to "regular",
                        "equipment" to "db","frequency" to 3,"load" to 0,"goal" to "strength","goalGroup" to "build",
                        "finalGoal" to "Aumentar mi fuerza","finalTarget" to "strength","minutes" to 30,
                        "dailyMissions" to 3,"trainingScale" to 1,"animate" to false,"bench" to true,"step" to true,
                        "weekPlan" to arr(List(7){"train"}), "weekFocus" to arr(List(7){"lower"}),
                        "weeklyCategories" to arr(List(7){2})))
                    val day=today()
                    val plan=store.day(day)
                    val items=plan.a("items").objects().filter { !it.b("archived") && it.i("sets") in 1..60
                        && store.catalog.byId[it.s("id")]!=null &&
                        (0 until it.i("sets")).all{ index -> store.planner.seriesTarget(it,index)>0 } }
                    val item=items.first()
                    val e=store.catalog.byId.getValue(item.s("id"))
                    val label=checkNotNull(hunterMissionDoseLabel(
                        List(item.i("sets")){store.planner.seriesTarget(item,it)},
                        item.s("unit",e.unit)=="sec",e.sides))
                    expected="${e.name}: $label"
                    readyTitle=plan.s("title","Misión del día")
                    val ui=NativeUi(store)
                    ui.open("mission",obj("date" to day))
                    activity.setContent { HunterTheme(store) { HunterRoot(ui) } }
                }
                assertTrue(device.wait(Until.hasObject(By.text("Misión del día")),18_000))
                assertTrue("No se encontró la misión $readyTitle",device.wait(Until.hasObject(By.text(readyTitle)),10_000))
                device.waitForIdle()
                val screenshot=File(inst.targetContext.filesDir,"hunter-mission-preview.png")
                assertTrue("La captura real del emulador falló",device.takeScreenshot(screenshot))
                assertTrue(screenshot.length()>0)
                if (record) {
                    assertTrue("Las animaciones de Android deben estar habilitadas",
                        android.animation.ValueAnimator.areAnimatorsEnabled())
                    // Capture several real frames without the encoder or a parallel adb process.
                    repeat(5) { frame ->
                        assertTrue(device.takeScreenshot(File(inst.targetContext.filesDir, "hunter-comet-frame-$frame.png")))
                        Thread.sleep(650)
                    }
                    return@use
                }
                var visible=device.hasObject(By.text(expected))
                repeat(4) {
                    if(!visible){
                        device.swipe(device.displayWidth/2,device.displayHeight*3/4,
                            device.displayWidth/2,device.displayHeight/3,22)
                        visible=device.wait(Until.hasObject(By.text(expected)),1250)
                    }
                }
                assertTrue("Falta la dosis real: $expected",visible)
                assertTrue("No se pudo capturar la zona de ejercicios",
                    device.takeScreenshot(File(inst.targetContext.filesDir,"hunter-mission-dose.png")))
            }
        } finally {
            device.unfreezeRotation()
            files.deleteRecursively()
        }
    }
}
