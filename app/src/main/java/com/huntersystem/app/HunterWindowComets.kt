package com.huntersystem.app

import android.animation.ValueAnimator
import android.graphics.PathMeasure
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Outline
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.asAndroidPath
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.translate
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.unit.dp
import kotlin.math.hypot
import kotlin.math.min
import kotlin.math.pow

internal val hunterCometLoopMillis = 9_000L
internal fun hunterCometWidthDp(smallestWidthDp: Int): Float = if (smallestWidthDp >= 600) 5.4f else 3.2f

/** The same two single-tail comets follow the actual outline on each app dialog. */
@Composable
internal fun Modifier.hunterWindowComets(
    shape: Shape = RoundedCornerShape(28.dp),
    accent: Color = LocalHunter.current.accent,
    light: Boolean = LocalHunter.current.isLight,
): Modifier {
    if (LocalMonarchMotion.current.reduced || !ValueAnimator.areAnimatorsEnabled()) return this
    val widthDp = hunterCometWidthDp(LocalConfiguration.current.smallestScreenWidthDp)
    // Compose distinguishes continuous decoration from layout work so UI tests can idle.
    val phase = rememberInfiniteTransition(label = "hunter-window-comets").animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(tween(hunterCometLoopMillis.toInt(), easing = LinearEasing)),
        label = "hunter-comet-phase",
    )
    return drawWithCache {
        val stroke = widthDp.dp.toPx()
        val inset = stroke / 2 + .45.dp.toPx()
        val inner = Size((size.width - 2 * inset).coerceAtLeast(0f), (size.height - 2 * inset).coerceAtLeast(0f))
        val outline = Path()
        if (inner.width > 0f && inner.height > 0f) {
            when (val geometry = shape.createOutline(inner, layoutDirection, this)) {
                is Outline.Rectangle -> outline.addRect(geometry.rect)
                is Outline.Rounded -> outline.addRoundRect(geometry.roundRect)
                is Outline.Generic -> outline.addPath(geometry.path)
            }
        }
        val measure = PathMeasure(outline.asAndroidPath(), true)
        val segment = Path()
        val scratch = segment.asAndroidPath()
        val position = FloatArray(2)
        val main = if (light) lerp(accent, Color(0xFF14233D), .10f) else accent
        val turn = if (light) lerp(accent, Color(0xFFF6FBFF), .95f) else lerp(accent, Color(0xFFECF9FF), .52f)
        val cornerReach = min(46.dp.toPx(), min(inner.width, inner.height) * .31f)
        onDrawWithContent {
            drawContent()
            val length = measure.length
            if (length <= 0f || cornerReach <= 0f) return@onDrawWithContent
            fun drawComet(offset: Float, share: Float, strength: Float) {
                val head = ((phase.value + offset) % 1f) * length
                val tail = length * share
                measure.getPosTan(head, position, null)
                val dx = min(position[0], inner.width - position[0]).coerceAtLeast(0f)
                val dy = min(position[1], inner.height - position[1]).coerceAtLeast(0f)
                val proximity = (1f - hypot(dx, dy) / cornerReach).coerceIn(0f, 1f)
                val pulse = proximity * proximity * (3f - 2f * proximity)
                val chunks = 42
                val step = tail / chunks
                fun paint(from: Float, to: Float, color: Color, line: Stroke) {
                    if (to <= from) return
                    scratch.rewind()
                    if (measure.getSegment(from, to, scratch, true)) drawPath(segment, color, style = line)
                }
                val line = Stroke(width = stroke * (1f + if (light) pulse * .32f else 0f), cap = StrokeCap.Butt)
                for (i in 0 until chunks) {
                    val along = (i + .5f) / chunks
                    val glow = pulse * if (light) along.pow(2.7f) else (.28f + .72f * along.pow(1.5f))
                    val color = lerp(main, turn, glow).copy(
                        alpha = (along.pow(1.18f) * strength * (.84f + pulse * .24f)).coerceIn(0f, 1f)
                    )
                    val from = (head - tail + i * step + length) % length
                    val to = from + step + .45f
                    paint(from, min(to, length), color, line)
                    if (to > length) paint(0f, to - length, color, line)
                }
            }
            translate(inset, inset) {
                drawComet(0f, .080f, 1f)
                drawComet(.49f, .071f, .91f)
            }
        }
    }
}
