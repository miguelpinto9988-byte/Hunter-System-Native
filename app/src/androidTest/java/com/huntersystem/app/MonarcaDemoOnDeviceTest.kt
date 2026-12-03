package com.huntersystem.app

import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.ui.Modifier
import androidx.test.core.app.ActivityScenario
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import androidx.test.uiautomator.By
import androidx.test.uiautomator.UiDevice
import androidx.test.uiautomator.Until
import org.junit.Assert.assertNotNull
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class MonarcaDemoOnDeviceTest {
    // Run on the Android emulator in airplane mode.
    @Test
    fun exactDemoRendersInsideTheRealExerciseDetail() {
        val instrumentation = InstrumentationRegistry.getInstrumentation()
        val device = UiDevice.getInstance(instrumentation)
        val context = instrumentation.targetContext
        val packaged = context.assets.open("monarca3d/index.json").bufferedReader()
            .use { MonarcaDemoAssets.parse(it.readText()) }
        val store = NativeStore(context)
        val exercise = checkNotNull(store.catalog.exercises.firstOrNull {
            it.id in packaged && ExerciseMotions.loadClips(context, it, store.catalog) == null
        }) { "No covered exercise in the active native catalog" }
        ActivityScenario.launch(MainActivity::class.java).use { scenario ->
            scenario.onActivity { activity ->
                val ui = NativeUi(store)
                activity.setContent {
                    HunterTheme(store) {
                        Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState())) {
                            ExerciseDetail(ui, exercise.id)
                        }
                    }
                }
            }
            assertNotNull("Actual exercise-detail WebView did not display the packaged 3D clip",
                device.wait(Until.findObject(By.desc("Demostración 3D lista")), 20_000L))
        }
    }
}
