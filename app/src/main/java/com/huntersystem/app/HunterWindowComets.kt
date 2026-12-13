package com.huntersystem.app

import android.animation.ValueAnimator
import android.graphics.PathMeasure
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.asAndroidPath
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.unit.dp
import kotlin.math.abs
import kotlin.math.exp
import kotlin.math.min
import kotlin.math.pow
import kotlin.math.sqrt

internal const val hunterCometLoopMillis = 9_000L
internal fun hunterCometWidthDp(smallestWidthDp: Int): Float = if (smallestWidthDp >= 600) 8.4f else 5f

// Perimeter in the approved 9 s render. Ratios preserve the same timing on any window size.
private const val approvedReferencePerimeter = 2079.3918f
internal val hunterCometTailShares = listOf(168f / approvedReferencePerimeter, 148f / approvedReferencePerimeter)
internal val hunterCometApprovedWhite = Color(0xfff5fbff)
internal fun hunterCometCornerPulse(deltaShare: Float): Float {
    val spread = (if (deltaShare < 0f) 65f else 111f) / approvedReferencePerimeter
    return exp(-((deltaShare / spread).pow(2)))
}
internal fun hunterCometTipTint(base: Color, along: Float, pulse: Float): Color =
    lerp(base, hunterCometApprovedWhite, (pulse * along.coerceIn(0f, 1f).pow(2.7f)).coerceIn(0f, 1f))
internal fun hunterCometStroke(base: Float, pulse: Float): Float = base * (1f + .42f * pulse)

// On white windows part of the glow crosses into the dim backdrop. Move only
// its track inward by about one pixel at the reference phone density, leaving
// width, tail, pulse, palette, and speed identical to the approved effect.
private val hunterCometLightOpticalInset = .6.dp

internal fun hunterCometOpticalTrack(
    rim: HunterWindowRimGeometry, light: Boolean, adjustment: Float,
): HunterWindowRimGeometry {
    if (!light) return rim
    val shift = adjustment.coerceIn(0f, min(rim.horizontalSpan, rim.verticalSpan) / 4f)
    // Offset the straight and chamfered edges by the same perpendicular amount.
    return rim.copy(inset = rim.inset + shift, cut = rim.cut + (sqrt(2f) - 2f) * shift)
}


/** The same two single-tail comets follow the actual outline on each app dialog. */
@Composable
internal fun Modifier.hunterWindowComets(
    accent: Color = LocalHunter.current.accent,
    light: Boolean = LocalHunter.current.isLight,
): Modifier {
    if (LocalMonarchMotion.current.reduced || !ValueAnimator.areAnimatorsEnabled()) return this
    val widthDp = hunterCometWidthDp(LocalConfiguration.current.smallestScreenWidthDp)
    val main = remember(accent,light) {
        val systemBlue = HunterColors(HunterAppearanceV43.tokens(if(light) "light" else "dark","eclipse")).accent
        if (accent != systemBlue) accent else if (light) Color(0xff0e57d0) else Color(0xff3d94e8)
    }
    // Compose distinguishes continuous decoration from layout work so UI tests can idle.
    val phase = rememberInfiniteTransition(label = "hunter-window-comets").animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(tween(hunterCometLoopMillis.toInt(), easing = LinearEasing)),
        label = "hunter-comet-phase",
    )
    return drawWithCache {
        val stroke = widthDp.dp.toPx()
        val rim = hunterWindowRimGeometry(size.width, size.height, 1.dp.toPx(), hunterMissionWindowCut.toPx())
        val track = rim?.let { hunterCometOpticalTrack(it, light, hunterCometLightOpticalInset.toPx()) }
        val measure = track?.let { PathMeasure(it.path().asAndroidPath(), true) }
        val corners = track?.cornerMidpointDistances()
        val segment=Path()
        val scratch=segment.asAndroidPath()
        onDrawWithContent {
            drawContent()
            if (measure == null || corners == null) return@onDrawWithContent
            val length = measure.length
            if (length <= 0f) return@onDrawWithContent
            fun drawComet(offset: Float, share: Float, strength: Float) {
                val head = ((phase.value + offset + 103f / approvedReferencePerimeter) % 1f) * length
                val tail = length * share
                var delta=Float.POSITIVE_INFINITY
                for(corner in corners) {
                    val next=(head-corner+length*1.5f)%length-length/2f
                    if(abs(next)<abs(delta)) delta=next
                }
                val pulse = hunterCometCornerPulse(delta / length)
                val chunks = 64
                val step = tail / chunks
                fun paint(from: Float, to: Float, color: Color, line: Stroke) {
                    if (to <= from) return
                    scratch.rewind()
                    if (measure.getSegment(from, to, scratch, true)) drawPath(segment, color, style = line)
                }
                val line = Stroke(width = hunterCometStroke(stroke,pulse), cap = StrokeCap.Butt)
                for (i in 0 until chunks) {
                    val along = (i + 1f) / chunks
                    val color = hunterCometTipTint(main, along, pulse).copy(
                        alpha = (along.pow(1.18f) * strength * ((217f + 71f * pulse) / 255f)).coerceIn(0f, 1f)
                    )
                    val from = (head - tail + i * step + length) % length
                    val to = from + step + .45f
                    paint(from, min(to, length), color, line)
                    if (to > length) paint(0f, to - length, color, line)
                }
            }
            drawComet(0f, hunterCometTailShares[0], 1f)
            drawComet(.49f, hunterCometTailShares[1], .90f)
        }
    }
}
