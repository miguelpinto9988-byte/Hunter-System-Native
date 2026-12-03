package com.huntersystem.app

import androidx.activity.ComponentActivity
import androidx.compose.runtime.mutableStateOf
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onAllNodesWithContentDescription
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class MonarcaRetiredDemoOnDeviceTest {
    @get:Rule val compose = createAndroidComposeRule<ComponentActivity>()

    @Test
    fun retiredDemosDisplayTwoNativeFramesWithoutLegacyAssetsOrPretendPlayback() {
        val context = InstrumentationRegistry.getInstrumentation().targetContext
        val store = NativeStore(context)
        val retired = context.assets.open("monarca3d/retired.json").bufferedReader().use { MonarcaDemoPosters.parse(it.readText()) }
        assertEquals("Expected all reviewed retirement entries", 111, retired.size)
        val ids = retired.keys.sorted()
        val active = mutableStateOf(ids.first())
        for (id in ids) {
            assertNotNull("Replacement GLB index: $id", MonarcaDemoAssets.find(context, id))
            assertEquals("Two complete native posters: $id", 2, MonarcaDemoPosters.find(context, id)?.size)
            assertNull("Exact legacy demo must not ship: $id", ExerciseMotions.load(context, id))
            assertEquals("Exact legacy file must not be present in APK: $id", true,
                runCatching { context.assets.open("demos30/$id.json").close() }.isFailure)
        }
        compose.setContent {
            HunterTheme(store) {
                MonarchExerciseStage(store.catalog.byId.getValue(active.value), store.catalog,
                    mirror=false,height=280,prefer3d=false,onTogglePlayback={})
            }
        }
        for (id in ids) {
            compose.runOnIdle { active.value = id }
            val name = store.catalog.byId.getValue(id).name
            val start = "Demostración estática: $name. Inicio."
            val end = "Demostración estática: $name. Punto de control."
            compose.waitUntil(9_000) { compose.onAllNodesWithContentDescription(end).fetchSemanticsNodes().isNotEmpty() }
            compose.onNodeWithContentDescription(start).assertIsDisplayed()
            compose.onNodeWithContentDescription(end).assertIsDisplayed()
            compose.onNodeWithContentDescription("Pausar demostración").assertDoesNotExist()
            compose.onNodeWithText("Este ejercicio aún no tiene demostración.").assertDoesNotExist()
            assertNull(compose.runOnIdle {
                compose.activity.window.decorView.findViewWithTag<android.webkit.WebView>(MonarcaDemoAssets.VIEW_TAG)
            })
        }
    }
}
