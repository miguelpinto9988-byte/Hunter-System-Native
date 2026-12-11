package com.huntersystem.app

import android.graphics.BitmapFactory
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.produceState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.drawscope.clipRect
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

internal const val HUNTER_BOOT_PHONE = "startup_jinwoo_phone.webp"
internal const val HUNTER_BOOT_WIDE = "startup_jinwoo_tablet.webp"

/** Use the extended artwork for 10:16, 3:4 and wider viewports, regardless of physical size. */
internal fun hunterBootArt(width: Float, height: Float): String =
    if (height > 0f && width / height >= .60f) HUNTER_BOOT_WIDE else HUNTER_BOOT_PHONE

/**
 * Responsive boot artwork with a real indeterminate indicator. No video player or network is
 * necessary. The caller removes this composition as soon as the local store is ready.
 */
@Composable
fun HunterAnimatedBootArtwork(
    modifier: Modifier = Modifier,
    animate: Boolean = true,
    showIndicator: Boolean = true,
) {
    val context = LocalContext.current.applicationContext
    val moving = animate && !LocalMonarchMotion.current.reduced
    BoxWithConstraints(modifier.clipToBounds().background(Color(0xFF080D19))) {
        val file = hunterBootArt(maxWidth.value, maxHeight.value)
        val wide = file == HUNTER_BOOT_WIDE
        val image by produceState<ImageBitmap?>(null, context, file) {
            value = withContext(Dispatchers.IO) {
                runCatching {
                    context.assets.open(file).use { stream ->
                        BitmapFactory.decodeStream(stream)?.asImageBitmap()
                    }
                }.getOrNull()
            }
        }
        val transition = if (moving) rememberInfiniteTransition(label = "hunter-boot") else null
        val drift = transition?.animateFloat(
            initialValue = 0f,
            targetValue = 1f,
            animationSpec = infiniteRepeatable(tween(6000, easing = LinearEasing), RepeatMode.Restart),
            label = "ambient-drift"
        )
        val pulse = transition?.animateFloat(
            initialValue = 0f,
            targetValue = 1f,
            animationSpec = infiniteRepeatable(tween(2600, easing = LinearEasing), RepeatMode.Restart),
            label = "loading-sweep"
        )

        image?.let { bitmap ->
            Image(
                bitmap = bitmap,
                contentDescription = null,
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize().testTag(if (wide) "hunter-boot-wide" else "hunter-boot-phone")
                    .graphicsLayer {
                        val wave = (1.0 - cos(2.0 * PI * (drift?.value ?: 0f))) / 2.0
                        val zoom = 1f + .021f * wave.toFloat()
                        scaleX = zoom
                        scaleY = zoom
                    }
            )
        }
        Canvas(Modifier.fillMaxSize()) {
            drawRect(
                brush = Brush.verticalGradient(
                    0f to Color.Transparent,
                    .63f to Color.Transparent,
                    1f to Color(0xD6050F1C)
                )
            )
            if (drift != null && image != null) {
                for (i in 0 until 12) {
                    val age = (drift.value + i * .217f) % 1f
                    val side = if (i % 2 == 0) .085f else .80f
                    val x = size.width * (side + (i % 5) * .028f) +
                        sin((age * PI + i).toDouble()).toFloat() * size.minDimension * .012f
                    val y = size.height * (.50f + (i % 4) * .07f - .09f * age)
                    val fade = sin(age * PI).toFloat()
                    drawCircle(
                        Color(0xFFFFAD63).copy(alpha = fade * fade * .29f),
                        radius = size.minDimension * (.0012f + (i % 3) * .0005f),
                        center = Offset(x, y)
                    )
                }
            }
        }

        val wordmarkWidth = minOf(maxWidth * .72f, maxHeight * .57f, 480.dp)
        val emblemSize = minOf(maxWidth * .106f, maxHeight * .064f, 66.dp)
        val bottom = maxHeight * if (wide) .071f else .110f
        val gap = minOf(maxHeight * .011f, 16.dp)
        val indicatorGap = minOf(maxHeight * .032f, 30.dp)
        Column(
            modifier = Modifier.align(Alignment.BottomCenter).padding(bottom = bottom)
                .windowInsetsPadding(WindowInsets.safeDrawing.only(WindowInsetsSides.Bottom)),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Image(
                painterResource(R.drawable.startup_emblem),
                contentDescription = null,
                modifier = Modifier.size(emblemSize),
                contentScale = ContentScale.Fit
            )
            Spacer(Modifier.height(gap))
            Image(
                painterResource(R.drawable.hunter_wordmark),
                contentDescription = null,
                modifier = Modifier.width(wordmarkWidth).aspectRatio(908f / 174f)
                    .testTag("hunter-boot-title"),
                contentScale = ContentScale.Fit,
                colorFilter = ColorFilter.tint(Color(0xFFF1F7FC))
            )
            if (showIndicator) {
                Spacer(Modifier.height(indicatorGap))
                Canvas(
                    Modifier.width(wordmarkWidth * .80f).height(5.dp)
                        .testTag("hunter-boot-indeterminate")
                ) {
                    val radius = CornerRadius(size.height / 2)
                    drawRoundRect(Color(0xFF29435C), cornerRadius = radius)
                    val center = size.width * (if (pulse == null) .48f else (-.12f + pulse.value * 1.24f))
                    val width = size.width * .34f
                    val start = center - width / 2f
                    val end = center + width / 2f
                    clipRect(left = 1f, right = size.width - 1f) {
                        drawRoundRect(
                            brush = Brush.horizontalGradient(
                                listOf(Color.Transparent, Color(0xFF79CEF5), Color.Transparent),
                                startX = start,
                                endX = end
                            ),
                            topLeft = Offset(start, 0f),
                            size = Size(width, size.height),
                            cornerRadius = radius
                        )
                    }
                }
            }
        }
    }
}
