package com.huntersystem.app

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.runtime.Composable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp

internal val LocalHunterLandscape = staticCompositionLocalOf { false }
internal val LocalHunterShortLandscape = staticCompositionLocalOf { false }

internal fun hunterUsesSideRail(width: Float, height: Float): Boolean =
    height > 0f && width > height

internal fun hunterUsesLandscapeColumns(horizontal: Boolean, availableWidth: Float): Boolean =
    horizontal && availableWidth >= 540f

/** Same card order on every screen. Narrow windows keep one column. */
@Composable
internal fun HunterLandscapePair(
    first: @Composable () -> Unit,
    second: @Composable () -> Unit,
) {
    val horizontal = LocalHunterLandscape.current
    BoxWithConstraints(Modifier.fillMaxWidth()) {
        if (hunterUsesLandscapeColumns(horizontal, maxWidth.value)) {
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(14.dp)) {
                Column(Modifier.weight(1f), content = { first() })
                Column(Modifier.weight(1f), content = { second() })
            }
        } else {
            Column(Modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(20.dp)) {
                first()
                second()
            }
        }
    }
}
