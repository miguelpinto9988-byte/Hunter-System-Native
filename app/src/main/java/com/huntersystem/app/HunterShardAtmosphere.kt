package com.huntersystem.app

import android.animation.ValueAnimator
import androidx.compose.animation.core.withInfiniteAnimationFrameNanos
import androidx.compose.runtime.*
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
import androidx.compose.ui.graphics.toArgb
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
    CompositionLocalProvider(LocalShardTime provides if (tier == VisualTier.SAVER) null else time) {
        content()
    }
}

/** Palette follows the existing profile accent in either theme.
 * Preserve the exact approved blue palette; custom hues retain their identity,
 * including neutral greys and white (no forced saturation for neutral selections). */
internal data class HunterAtmospherePalette(val halo: List<Color>, val fragments: List<Color>)

internal fun hunterAtmospherePalette(light: Boolean, accent: Color, defaultAccent: Color): HunterAtmospherePalette {
    if (accent == defaultAccent) return if (light)
        HunterAtmospherePalette(listOf(Color(0xff1c53b8),Color(0xff225bc1),Color(0xff2b60b8)),
            listOf(Color(0xff0e3578),Color(0xff125194),Color(0xff223982)))
    else HunterAtmospherePalette(listOf(Color(0xff1d62de),Color(0xff1c5bcd),Color(0xff174597)),
        listOf(Color(0xff589df0),Color(0xff407ed1),Color(0xff788beb)))
    val hsv = FloatArray(3)
    android.graphics.Color.colorToHSV(accent.toArgb(), hsv)
    fun tint(hueOffset: Float, saturation: Float, value: Float): Color =
        Color(android.graphics.Color.HSVToColor(floatArrayOf(
            ((hsv[0] + hueOffset) % 360f + 360f) % 360f, saturation, value)))
    val neutral = hsv[1] < .08f
    val saturation = if (neutral) 0f else hsv[1].coerceIn(.60f,.92f)
    val color = tint(0f, saturation, if (light) .72f else .87f)
    val fragmentSat = if (neutral) 0f else hsv[1].coerceIn(.50f,.92f)
    return HunterAtmospherePalette(List(3){ color },
        listOf(tint(-6.48f,fragmentSat,if(light).53f else .94f),
            tint(0f,fragmentSat,if(light).65f else .78f),
            tint(9f,fragmentSat,if(light).57f else .87f)))
}

/** Draw the halo and the field BEFORE content only. Cards, text and buttons
 * remain opaque, with absolutely no foreground particle overlay. */
@Composable
internal fun Modifier.hunterShardBackground(
    window: Boolean = false,
    light: Boolean = LocalHunter.current.isLight,
    accent: Color = LocalHunter.current.outlineAccent
): Modifier {
    val time = LocalShardTime.current ?: return this
    val defaultAccent = remember(light) {
        HunterColors(HunterAppearanceV43.tokens(if (light) "light" else "dark", "eclipse")).outlineAccent
    }
    val palette = remember(light, accent, defaultAccent) { hunterAtmospherePalette(light,accent,defaultAccent) }
    val motion = !LocalMonarchMotion.current.reduced && ValueAnimator.areAnimatorsEnabled()
    return drawWithCache {
        val shards = if (window) hunterWindowShards else hunterShards
        val shape = Path().apply {
            moveTo(0f,-1.85f);lineTo(.72f,-.22f);lineTo(.22f,1.4f);lineTo(-.65f,.4f);close()
        }
        val unit = 1.dp.toPx()
        val wide = size.width / unit > 650f
        val halo = Brush.radialGradient(
            0f to palette.halo[0].copy(alpha=if(light).37f else .48f),
            .28f to palette.halo[1].copy(alpha=if(light).24f else .29f),
            .63f to palette.halo[2].copy(alpha=if(light).095f else .11f),
            1f to Color.Transparent,
            center=Offset(size.width*.75f,size.height*(if(window).19f else .157f)),
            radius=(size.width*.73f).coerceAtLeast(1f)
        )
        fun DrawScope.drawField() {
            val seconds = if (motion) time.value else 0f
            drawRect(halo)
            clipRect {
                val margin = minOf(20.dp.toPx(),size.height*.07f)
                for (shard in shards) {
                    val pose = shard.pose(seconds,light,wide)
                    if(pose.opacity <= .02f) continue
                    val radius=pose.radius*unit
                    val center=Offset(pose.x*size.width,margin+pose.y*(size.height-2*margin))
                    val color=palette.fragments[shard.colorIndex]
                    withTransform({
                        translate(center.x,center.y)
                        rotate(pose.angleRadians*57.29578f,pivot=Offset.Zero)
                        scale(radius,radius,pivot=Offset.Zero)
                    }) {
                        drawPath(shape,color.copy(alpha=pose.opacity*.60f))
                        drawPath(shape,color.copy(alpha=pose.opacity*.75f),
                            style=Stroke(.65f*unit/radius))
                        drawLine((if(light) Color(0xff0a2a62) else Color(0xffd1edff))
                            .copy(alpha=pose.opacity*(if(light).35f else .40f)),
                            Offset(0f,-1.85f),Offset(.16f,1.4f),strokeWidth=.45f*unit/radius)
                    }
                }
            }
        }
        onDrawWithContent { drawField();drawContent() }
    }
}

/** Separate Android windows keep the original layout. Their own background
 * frame supplies the esquirlas; no overlay draws above dialog content. */
@Composable
internal fun HunterAtmosphereDialog(
    onDismissRequest: () -> Unit,
    properties: DialogProperties = DialogProperties(),
    content: @Composable () -> Unit
) {
    Dialog(onDismissRequest=onDismissRequest,properties=properties,content=content)
}
