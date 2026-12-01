package com.huntersystem.app

import androidx.activity.ComponentActivity
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.ui.Modifier
import androidx.compose.ui.test.*
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.huntersystem.app.planning.ConfirmedLoadDay
import com.huntersystem.app.planning.LoadReason
import com.huntersystem.app.planning.LoadReference
import com.huntersystem.app.planning.LoadReview
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import java.time.LocalDate

@RunWith(AndroidJUnit4::class)
class LoadRecommendationOnDeviceTest {
    @get:Rule val compose = createAndroidComposeRule<ComponentActivity>()

    @Test fun evidenceAndExplicitFillAreAvailableWithoutSavingARecord() {
        var chosen: Double? = null
        val formatted = "12,5 kg por mancuerna"
        val date = LocalDate.of(2026, 11, 29)
        val evidence = ConfirmedLoadDay(date, listOf(10.0, 10.0, 10.0), listOf(12.0, 12.0, 12.0), 2, false)
        val review = LoadReview(LoadReference(10.0, 12.5), LoadReason.READY, listOf(evidence), 12.0)
        val store = NativeStore(compose.activity)
        val before = store.export()
        compose.setContent {
            HunterTheme(store) {
                Column(Modifier.verticalScroll(rememberScrollState())) {
                    LoadRecommendationCard(review, LoadContextUnit.DUMBBELL, true) { chosen = it }
                }
            }
        }
        compose.onNodeWithText("Prueba $formatted").assertIsDisplayed()
        compose.runOnIdle { assertEquals(null, chosen) }
        compose.onNodeWithText("Ver registros").performClick()
        compose.onNodeWithText("2026-11-29 · RPE 2").assertExists()
        compose.onNodeWithText("1.ª: 12 reps · 10 kg por mancuerna", substring = true).assertExists()
        compose.onNodeWithText("Usar $formatted").performScrollTo().performClick()
        compose.runOnIdle { assertEquals(12.5, checkNotNull(chosen), 0.0); assertEquals(before, store.export()) }
    }

    @Test fun savedSeriesDoesNotPresentAnApplyButton() {
        val store = NativeStore(compose.activity)
        compose.setContent {
            HunterTheme(store) {
                LoadRecommendationCard(LoadReview(LoadReference(10.0, null), LoadReason.CURRENT_SESSION),
                    LoadContextUnit.DUMBBELL, false) { error("A saved series must not offer prefill") }
            }
        }
        compose.onNodeWithText("Referencia registrada: 10 kg por mancuerna").assertIsDisplayed()
        compose.onNodeWithText("Usar 10 kg por mancuerna").assertDoesNotExist()
    }

    @Test fun seriesEditorPrefillsTheWeightWithoutWritingTheWorkout() {
        val store = NativeStore(compose.activity)
        val day = LocalDate.now()
        val profile = obj("name" to "QA Monarca", "age" to 30, "equipment" to "db",
            "dumbbellsAvailable" to true, "load" to 10, "dumbbellWeightsKg" to arr(listOf(10.0)),
            "animate" to false, "difficulty" to "advanced")
        store.state.put("profile", profile)
        // This catalog variant has an explicit 6–10 rep range and requires advanced level.
        val exercise = store.catalog.byId.getValue("goblet-15-19")
        assertEquals(LoadContextUnit.DUMBBELL, NativeLoadReferences.unit(exercise))
        assertEquals(10.0, exercise.raw.a("repRange19").optDouble(1), 0.0)
        val reasons = store.rules.missionReasons(exercise, store.adjusted(), obj())
        assertEquals("The fixture must allow V41 recommendations: $reasons", emptyList<String>(), reasons)
        val historicSet = obj("done" to true, "value" to 12, "kg" to 10)
        NativeLoadReferences.record(historicSet, exercise, "", null)
        val historic = obj("id" to exercise.id, "unit" to "rep", "target" to 12, "sets" to 1,
            "actual" to arr(listOf(historicSet)))
        val pending = obj("id" to exercise.id, "unit" to "rep", "target" to 12, "sets" to 1,
            "actual" to arr(emptyList<Any>()))
        store.state.put("logs", obj(
            day.minusDays(2).toString() to obj("complete" to true, "items" to arr(listOf(historic))),
            day.toString() to obj("items" to arr(listOf(pending)))))
        store.save()
        val before = store.export()
        val file = java.io.File(store.context.filesDir, "hunter-system-native.json")
        val original = file.readBytes().toList()
        val ui = NativeUi(store)
        compose.setContent {
            HunterTheme(store) {
                Column(Modifier.verticalScroll(rememberScrollState())) {
                    SeriesEditor(ui, obj("date" to day.toString(), "itemIndex" to 0, "setIndex" to 0))
                }
            }
        }
        compose.onNodeWithText("Mantén 10 kg por mancuerna").performScrollTo().assertIsDisplayed()
        compose.onNodeWithText("Usar 10 kg por mancuerna").performScrollTo().performClick()
        compose.onAllNodes(hasSetTextAction())[1].assertTextContains("10")
        compose.runOnIdle {
            assertEquals(0, pending.a("actual").length())
            assertEquals(before, store.export())
            assertEquals(original, file.readBytes().toList())
        }
    }
}
