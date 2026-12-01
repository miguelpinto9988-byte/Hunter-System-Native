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
}
