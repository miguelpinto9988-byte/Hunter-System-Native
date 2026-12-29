package com.huntersystem.app

import android.content.Context
import androidx.activity.ComponentActivity
import androidx.compose.ui.test.*
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.test.core.app.ApplicationProvider
import com.huntersystem.app.planning.Category
import java.time.YearMonth
import org.json.JSONArray
import org.junit.Assert.*
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode
import org.robolectric.annotation.LooperMode

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [35], qualifiers = "w393dp-h851dp-mdpi")
@LooperMode(LooperMode.Mode.PAUSED)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
class MissionCalendarNavigationTest {
    @get:Rule val compose = createAndroidComposeRule<ComponentActivity>()
    private lateinit var store: NativeStore

    @Before fun prepare() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        context.filesDir.listFiles()?.filter { it.name.startsWith("hunter-system-native") }?.forEach { it.delete() }
        store = NativeStore(context)
        val fixture = checkNotNull(javaClass.classLoader?.getResource("groups-golden.json")).readText()
        val profile = JSONArray(fixture).objects()[7].o("p").copyJson()
            .put("name", "Cazador").put("animate", false)
            .put("weeklyCategories", arr(List(7) { 0 })).put("weekPlan", arr(List(7) { "train" }))
            .put("weekFocus", arr(List(7) { "upper" }))
        store.saveProfile(profile)
    }

    @Test fun calendarUsesSavedMissionsAndLogsWithoutGeneratingDates() {
        val month = YearMonth.of(2040, 2)
        val saved = "2040-02-02"
        val logOnly = "2040-02-05"
        store.state.put("cycles", arr(listOf(obj("days" to arr(listOf(
            obj("date" to saved, "kind" to "strength", "progressCategory" to "lower")
        ))))))
        store.state.put("logs", obj(saved to obj("complete" to true), logOnly to
            obj("kind" to "cardio", "complete" to true)))
        val before = store.export()
        val days = store.missionCalendarMonth(month)
        assertEquals(29, days.size)
        assertEquals(MissionCalendarDay(saved, "strength", Category.LOWER, true), days[1])
        assertEquals(MissionCalendarDay(logOnly, "cardio", null, true), days[4])
        assertEquals(MissionCalendarDay("2040-02-29", "strength", Category.UPPER, false), days.last())
        assertEquals(before, store.export())
        assertTrue(previewDates().isEmpty())
    }

    @Test fun calendarPrioritizesAssignedThenLoggedGroupAndKeepsLegacyWeekFallback() {
        val month = YearMonth.of(2040, 2)
        val assigned = "2040-02-01"
        val logged = "2040-02-02"
        val legacy = "2040-02-03"
        // Existing stored strength plans may predate progressCategory.
        store.state.put("cycles", arr(listOf(obj("days" to arr(listOf(
            obj("date" to assigned, "kind" to "strength", "progressCategory" to "lower"),
            obj("date" to logged, "kind" to "strength"),
            obj("date" to legacy, "kind" to "strength")
        ))))))
        store.state.put("logs", obj(
            assigned to obj("trainingGroup" to "core", "complete" to true),
            logged to obj("trainingGroup" to "core", "complete" to true)
        ))
        val before = store.export()
        val days = store.missionCalendarMonth(month)
        assertEquals(MissionCalendarDay(assigned, "strength", Category.LOWER, true), days[0])
        assertEquals(MissionCalendarDay(logged, "strength", Category.CENTRAL, true), days[1])
        assertEquals(MissionCalendarDay(legacy, "strength", Category.UPPER, false), days[2])
        assertEquals(before, store.export())
        assertTrue(previewDates().isEmpty())
    }

    @Test(timeout = 90000) fun opensThroughMissionsAndMovesThroughMonthsWithoutGeneratingTheirRoutines() {
        val ui = NativeUi(store)
        compose.setContent { HunterTheme(store) { HunterRoot(ui) } }
        compose.runOnIdle { ui.go("plan") }
        val entry = compose.onNodeWithText("Ver progreso")
        compose.onAllNodesWithText("Ver progreso").assertCountEquals(1)
        entry.performScrollTo()
        val before = compose.runOnIdle { previewDates() }
        entry.performClick()
        compose.runOnIdle { assertEquals("stats", ui.tab) }
        compose.onNodeWithText("Tu progreso").assertExists()
        val previous = YearMonth.now().minusMonths(1).atDay(1).toString()
        val next = YearMonth.now().plusMonths(1).atEndOfMonth().toString()
        compose.onNodeWithText("‹").performScrollTo().performClick()
        compose.onNodeWithContentDescription(previous, substring = true).assertExists()
        repeat(2) { compose.onNodeWithText("›").performScrollTo().performClick() }
        compose.onNodeWithContentDescription(next, substring = true).assertExists()
        compose.runOnIdle { assertEquals(before, previewDates()) }
    }

    @Test fun historicalDetailsNeverCreateAPreviewOrReplaceSavedData() {
        val missing = "2001-01-01"
        val stored = "2001-01-02"
        val logged = "2001-01-03"
        val mission = obj("date" to stored, "kind" to "strength", "title" to "Misión conservada")
        val log = obj("date" to logged, "kind" to "cardio", "complete" to true)
        store.state.put("cycles", arr(listOf(obj("days" to arr(listOf(mission))))))
        store.state.put("logs", obj(logged to log))
        val before = store.export()
        assertNull(store.missionForDisplay(missing))
        assertSame(mission, store.missionForDisplay(stored))
        assertSame(log, store.missionForDisplay(logged))
        assertEquals(before, store.export())
        assertTrue(previewDates().isEmpty())
    }

    // Detect regressions where a seemingly read-only month calls NativeStore.day.
    private fun previewDates(): Set<*> {
        val field = NativeStore::class.java.getDeclaredField("previews").apply { isAccessible = true }
        return (field.get(store) as Map<*, *>).keys.toSet()
    }
}
