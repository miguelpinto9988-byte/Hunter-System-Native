package com.huntersystem.app

import android.animation.ValueAnimator
import android.graphics.BitmapFactory
import androidx.compose.animation.core.*
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.graphics.*
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.unit.*
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlin.math.roundToInt

internal data class HunterRankPromotion(
    val award: String, val from: String, val to: String,
    val collection: String, val gender: String, val scene: String,
)

internal fun hunterPromotionAssetPath(collection: String, gender: String, rank: String): String {
    val file = hunterEvolutionAssetPath(collection, gender, rank).substringAfterLast('/')
    val body = if (file.startsWith("reader-")) file.replaceFirst("reader-", "lector-") else file
    return "hunter-rank-up/$body"
}

@Composable
internal fun HunterRankPromotionDialog(promotion: HunterRankPromotion, dismiss: () -> Unit) {
    val c = LocalHunter.current
    val motion = !LocalMonarchMotion.current.reduced && ValueAnimator.areAnimatorsEnabled()
    val timeline = remember(promotion, motion) { Animatable(if (motion) 0f else 1f) }
    LaunchedEffect(timeline) { if (motion) timeline.animateTo(1f, tween(3000, easing = LinearEasing)) }
    val confirm = timeline.value >= .53f
    val shape = HunterMissionWindowShape
    Dialog(onDismissRequest = dismiss, properties = DialogProperties(usePlatformDefaultWidth = false)) {
        BoxWithConstraints(Modifier.fillMaxWidth().padding(horizontal = 14.dp, vertical = 12.dp), contentAlignment = Alignment.Center) {
            val wide = maxWidth >= 570.dp && maxWidth > maxHeight
            val veryShort = maxHeight < 290.dp
            val artHeight = if (wide) (maxHeight - (if (veryShort) 66.dp else 74.dp)).coerceIn(120.dp, 458.dp)
            else (maxHeight * .65f).coerceIn(155.dp, 510.dp)
            val shell = Modifier.widthIn(max = if (wide) 780.dp else 470.dp).fillMaxWidth()
                .heightIn(max = maxHeight).clip(shape).background(c.bg)
                .hunterMissionNotificationRim(c.accent, c.isLight)
                .hunterWindowComets(shape, c.accent, c.isLight)
                .testTag("hunter-rank-promotion")
            if (wide) {
                Column(shell.padding(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                  HunterCenteredWindowBanner("Notificación del sistema", size = 15)
                  Row(horizontalArrangement = Arrangement.spacedBy(18.dp),
                    verticalAlignment = Alignment.CenterVertically) {
                    PromotionArt(promotion, timeline.value, motion, Modifier.weight(1.3f).height(artHeight))
                    Column(Modifier.weight(1f).verticalScroll(rememberScrollState()),
                        verticalArrangement = Arrangement.spacedBy(14.dp)) {
                        PromotionHeading(promotion, confirm)
                        HButton("Continuar", Modifier.fillMaxWidth(), primary = true, onClick = dismiss)
                    }
                  }
                }
            } else {
                Column(shell.verticalScroll(rememberScrollState()).padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    HunterCenteredWindowBanner("Notificación del sistema", size = 15)
                    PromotionHeading(promotion, confirm)
                    PromotionArt(promotion, timeline.value, motion, Modifier.fillMaxWidth().height(artHeight))
                    HButton("Continuar", Modifier.fillMaxWidth(), primary = true, onClick = dismiss)
                }
            }
        }
    }
}

@Composable
private fun PromotionHeading(promotion: HunterRankPromotion, confirm: Boolean) {
    val c = LocalHunter.current
    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
        Text(if (confirm) "Rango ${promotion.to} confirmado" else "Verificando ascenso",
            color = c.text, fontSize = 26.sp,
            lineHeight = 31.sp, fontFamily = FontFamily(Font(R.font.solar_leveling_v10)))
        HText("RANGO ${promotion.from} → ${promotion.to}", size = 13, color = c.muted, bold = true)
    }
}

@Composable
private fun PromotionArt(promotion: HunterRankPromotion, phase: Float, motion: Boolean, modifier: Modifier) {
    val before = hunterPromotionAssetPath(promotion.collection, promotion.gender, promotion.from)
    val after = hunterPromotionAssetPath(promotion.collection, promotion.gender, promotion.to)
    val cover = Color(0xff08111f)
    val oldAlpha = 1f - ((phase - .33f) / .16f).coerceIn(0f, 1f)
    val newAlpha = ((phase - .48f) / .25f).coerceIn(0f, 1f)
    val auraStrength = if (!motion) .51f else (.46f + .52f * (1f - kotlin.math.abs(phase - .50f) / .28f).coerceIn(0f, 1f))
    BoxWithConstraints(modifier.clip(HunterMissionWindowShape).clipToBounds().background(cover)) {
        AssetImage(chosenSceneArtwork(promotion.scene), Modifier.matchParentSize().graphicsLayer { alpha = .42f }, ContentScale.Crop)
        Box(Modifier.matchParentSize().background(Brush.verticalGradient(listOf(Color(0x4c12213b), cover))))
        PromotionSmoke(Modifier.matchParentSize(), motion, auraStrength)
        // Fit the complete asset by width while giving it extra vertical room below the fold.
        val artBox = Modifier.align(Alignment.TopCenter).fillMaxWidth()
            .wrapContentHeight(Alignment.Top, unbounded = true).requiredHeight(maxHeight * 1.17f)
        if (oldAlpha > 0f) PromotionSprite(before, promotion.from, oldAlpha, .99f, artBox)
        if (newAlpha > 0f) PromotionSprite(after, promotion.to, newAlpha, .94f + .06f * newAlpha, artBox)
        Box(Modifier.align(Alignment.BottomCenter).fillMaxWidth().height(maxHeight * .26f)
            .background(Brush.verticalGradient(0f to Color.Transparent, 1f to cover.copy(alpha = .96f))))
        PromotionSmoke(Modifier.align(Alignment.BottomCenter).fillMaxWidth().height(maxHeight * .39f),
            motion, auraStrength * .52f)
    }
}

@Composable
private fun PromotionSprite(file: String, rank: String, opacity: Float, zoom: Float, modifier: Modifier) {
    AssetImage(file, modifier.graphicsLayer {
        alpha = opacity
        scaleX = zoom
        scaleY = zoom
        transformOrigin = TransformOrigin(.5f, 0f)
        compositingStrategy = CompositingStrategy.Offscreen
    }.drawWithCache {
        val fade = Brush.verticalGradient(.67f to Color.White, .92f to Color.Transparent)
        onDrawWithContent {
            drawContent()
            drawRect(fade, blendMode = BlendMode.DstIn)
        }
    }, ContentScale.Fit, description = "Evolución · rango $rank", alignment = Alignment.TopCenter)
}

@Composable
private fun PromotionSmoke(modifier: Modifier, motion: Boolean, strength: Float) {
    val context = LocalContext.current
    val atlas by produceState<ImageBitmap?>(null, context) {
        value = withContext(Dispatchers.IO) {
            runCatching {
                context.assets.open("hunter-rank-up/aura.webp").use { BitmapFactory.decodeStream(it) }?.asImageBitmap()
            }.getOrNull()
        }
    }
    val phase = if (motion) rememberInfiniteTransition(label = "aura-ascenso").animateFloat(
        0f, 16f, infiniteRepeatable(tween(4300, easing = LinearEasing)), label = "humo"
    ) else null
    Canvas(modifier) {
        val art = atlas ?: return@Canvas
        val width = art.width / 4
        val height = art.height / 4
        val position = phase?.value ?: 5f
        val slot = position.toInt()
        val mix = position - slot
        val dst = IntSize(size.width.roundToInt().coerceAtLeast(1), size.height.roundToInt().coerceAtLeast(1))
        fun frame(index: Int, opacity: Float) {
            val i = index % 16
            drawImage(art, srcOffset = IntOffset((i % 4) * width, (i / 4) * height),
                srcSize = IntSize(width, height), dstSize = dst, alpha = opacity.coerceIn(0f, 1f))
        }
        frame(slot, strength * (1f - mix))
        if (mix > 0f) frame(slot + 1, strength * mix)
    }
}
