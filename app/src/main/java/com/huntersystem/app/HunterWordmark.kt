package com.huntersystem.app

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.text
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.unit.TextUnit

/** Artwork is reserved for the app brand; interface typography stays in Design.kt. */
@Composable
internal fun HunterWordmark(
    size: TextUnit,
    modifier: Modifier = Modifier,
    tint: Color = LocalHunter.current.text,
) {
    val capHeight = with(LocalDensity.current) { size.toDp() }
    Box(
        modifier.semantics {
            heading()
            text = AnnotatedString("HUNTER SYSTEM")
        },
        contentAlignment = Alignment.CenterStart,
    ) {
        Image(
            painter = painterResource(R.drawable.hunter_wordmark),
            contentDescription = null,
            modifier = Modifier.size(width = capHeight * 7.2f, height = capHeight),
            contentScale = ContentScale.Fit,
            colorFilter = ColorFilter.tint(tint),
        )
    }
}
