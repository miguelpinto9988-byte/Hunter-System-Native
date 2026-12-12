package com.huntersystem.app

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.movableContentOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp

internal fun hunterWindowWidthLimit(type: String): Int = when (type) {
    "delete-goal", "confirm-import", "saved", "pain", "creator-refresh" -> 560
    "assign", "goal-edit", "review", "sources", "guide" -> 760
    "series", "progress-survey" -> 860
    else -> 1120
}

/** Two native sections only if both can be used comfortably. Portrait adds no extra container. */
@Composable
internal fun HunterWindowSections(
    minimumWidth: Int = 560,
    firstFraction: Float = .5f,
    spacing: Int = 12,
    first: @Composable () -> Unit,
    second: @Composable () -> Unit,
) {
    val currentFirst by rememberUpdatedState(first)
    val currentSecond by rememberUpdatedState(second)
    val left = remember { movableContentOf { currentFirst() } }
    val right = remember { movableContentOf { currentSecond() } }
    if (!LocalHunterLandscape.current) {
        left()
        right()
    } else {
        BoxWithConstraints(Modifier.fillMaxWidth()) {
            if (maxWidth >= minimumWidth.dp) {
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(spacing.dp)) {
                    Column(Modifier.weight(firstFraction).fillMaxWidth(),
                        verticalArrangement = Arrangement.spacedBy(spacing.dp)) { left() }
                    Column(Modifier.weight(1f - firstFraction).fillMaxWidth(),
                        verticalArrangement = Arrangement.spacedBy(spacing.dp)) { right() }
                }
            } else {
                Column(Modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(spacing.dp)) {
                    left()
                    right()
                }
            }
        }
    }
}

/** Native cards in reading order. An odd last card uses the full width instead of leaving a hole. */
@Composable
internal fun HunterWindowCards(
    count: Int,
    minimumWidth: Int = 610,
    spacing: Int = 12,
    card: @Composable (Int) -> Unit,
) {
    if (!LocalHunterLandscape.current || count < 2) {
        repeat(count) { index -> key(index) { card(index) } }
        return
    }
    BoxWithConstraints(Modifier.fillMaxWidth()) {
        val columns = if (maxWidth >= minimumWidth.dp) 2 else 1
        Column(Modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(spacing.dp)) {
            (0 until count).chunked(columns).forEach { indices ->
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(spacing.dp)) {
                    indices.forEach { index ->
                        key(index) {
                            Column(Modifier.weight(1f).fillMaxWidth()) { card(index) }
                        }
                    }
                }
            }
        }
    }
}

internal fun hunterWideDemoHeight(columnWidth: Float, viewportHeight: Float): Int =
    minOf(columnWidth * .74f, viewportHeight - 66f, 490f).coerceAtLeast(116f).toInt()
