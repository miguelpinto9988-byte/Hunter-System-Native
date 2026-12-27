package com.huntersystem.app

import android.animation.ValueAnimator
import androidx.compose.animation.core.withInfiniteAnimationFrameNanos
import androidx.compose.foundation.layout.Box
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.clipRect
import androidx.compose.ui.graphics.drawscope.withTransform
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.currentStateAsState
import kotlinx.coroutines.isActive

private val LocalShardTime = staticCompositionLocalOf<State<Float>?> { null }

/** One lifecycle-aware clock for every screen/window. Only draw scopes read the ticks. */
@Composable
internal fun HunterShardAtmosphere(content: @Composable () -> Unit) {
    val visible = LocalLifecycleOwner.current.lifecycle.currentStateAsState().value
        .isAtLeast(Lifecycle.State.STARTED)
    val reduced = LocalMonarchMotion.current.reduced || !ValueAnimator.areAnimatorsEnabled()
    val tier = LocalVisualTier.current
    val time = remember { mutableFloatStateOf(0f) }
    LaunchedEffect(visible, reduced, tier) {
        if (!visible || reduced || tier == VisualTier.SAVER) return@LaunchedEffect
        var previous = withInfiniteAnimationFrameNanos { it }
        val interval = if (tier == VisualTier.MAX) 33_333_333L else 41_666_667L
        while (isActive) {
            val next = withInfiniteAnimationFrameNanos { it }
            if (next - previous >= interval) {
                time.floatValue += (next - previous).coerceAtMost(100_000_000L) / 1_000_000_000f
                previous = next
            }
        }
    }
    CompositionLocalProvider(LocalShardTime provides if (reduced || tier == VisualTier.SAVER) null else time) {
        content()
    }
}

/** Draw-only: no focus, hit testing, semantics, or layout changes. */
@Composable
internal fun Modifier.hunterShards(
    depth: HunterShardDepth,
    behindContent: Boolean = false,
    ambientLight: Boolean = false,
    light: Boolean = LocalHunter.current.isLight,
    accent: Color = LocalHunter.current.accent
): Modifier {
    val time = LocalShardTime.current ?: return this
    val defaultAccent = remember(light) {
        HunterColors(HunterAppearanceV43.tokens(if (light) "light" else "dark", "eclipse")).accent
    }
    val colors = remember(light, accent, defaultAccent) {
        val palette = if (light) listOf(Color(0xff14438f), Color(0xff1764a4), Color(0xff35499a))
            else listOf(Color(0xff72b5ff), Color(0xff499ef6), Color(0xff9d97ff))
        if (accent == defaultAccent) palette else palette.map { lerp(it, accent, .55f) }
    }
    return drawWithCache {
        val shards = hunterShards.filter { it.depth == depth }
        // Cache paths; transformation is draw-only, no per-fragment path allocation.
        val shape = Path().apply {
            moveTo(0f, -1.85f); lineTo(.72f, -.22f); lineTo(.22f, 1.4f)
            lineTo(-.65f, .4f); close()
        }
        val unit = 1.dp.toPx()
        val outline = Stroke(.8f)
        val wide = size.width / unit > 650f
        val halo = if (ambientLight) Brush.radialGradient(
            listOf(colors[1].copy(alpha = if (light) .07f else .11f), Color.Transparent),
            center = Offset(size.width * .65f, size.height * .24f),
            radius = (size.width * .88f).coerceAtLeast(1f)
        ) else null
        fun DrawScope.drawField() {
            val seconds = time.value
            halo?.let { drawRect(it) }
            clipRect {
                for (shard in shards) {
                    val pose = shard.pose(seconds, light, wide)
                    if (pose.opacity <= .02f) continue
                    val radius = pose.radius * unit
                    val center = Offset(pose.x * size.width, pose.y * size.height)
                    val color = colors[shard.colorIndex]
                    withTransform({
                        translate(center.x, center.y)
                        rotate(pose.angleRadians * 57.29578f, pivot = Offset.Zero)
                        scale(radius, radius, pivot = Offset.Zero)
                    }) {
                        drawPath(shape, color.copy(alpha = pose.opacity * .65f))
                        // Thin outline and one luminous internal facet; no costly real-time blur.
                        drawPath(shape, color.copy(alpha = pose.opacity * .86f),
                            style = Stroke(outline.width * unit / radius))
                        drawLine(if (light) Color(0xff0a2a62).copy(alpha = pose.opacity * .5f)
                            else Color(0xffd1edff).copy(alpha = pose.opacity * .55f),
                            Offset(0f, -1.85f), Offset(.16f, 1.4f),
                            strokeWidth = .6f * unit / radius)
                    }
                }
            }
        }
        onDrawWithContent {
            if (behindContent) drawField()
            drawContent()
            if (!behindContent) drawField()
        }
    }
}

/** Dialogs use a separate Android window: their foreground must be drawn here,
 * rather than relying on the activity's z-order. Keep original dialog bounds. */
@Composable
internal fun HunterAtmosphereDialog(
    onDismissRequest: () -> Unit,
    properties: DialogProperties = DialogProperties(),
    content: @Composable () -> Unit
) {
    Dialog(onDismissRequest = onDismissRequest, properties = properties) {
        Box(Modifier.hunterShards(HunterShardDepth.FRONT), contentAlignment = Alignment.Center) {
            content()
        }
    }
}
