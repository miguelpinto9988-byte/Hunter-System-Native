package com.huntersystem.app

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

internal val profileHunterFigures = listOf(
    "hunter-male" to "Cazador Azul",
    "hunter-female" to "Cazadora Plateada",
    "reader" to "Lector",
    "regressor" to "Regresor",
    "reader-female" to "Cazadora Violeta",
    "guardian" to "Guardiana",
    "explorer" to "Explorador",
    "sentinel" to "Centinela"
)

private val newHunterArtNames = mapOf(
    "hunter-male" to "azul",
    "hunter-female" to "plateada",
    "reader-female" to "violeta",
    "guardian" to "guardiana",
    "explorer" to "explorador",
    "sentinel" to "centinela"
)

private fun hunterArtRank(rank: String) = rank.lowercase()
    .takeIf { it in setOf("e", "d", "c", "b", "a", "s") } ?: "e"

internal fun upgradedHunterArtwork(collection: String, gender: String, rank: String): String? {
    val key = if (collection == "hunter") {
        if (gender == "female") "hunter-female" else "hunter-male"
    } else collection
    val art = newHunterArtNames[key] ?: return null
    return "hunter-card-evolution/$art-${hunterArtRank(rank)}.webp"
}

@Composable
internal fun BoxScope.HunterCardArtwork(
    collection: String, gender: String, rank: String, scene: String, surface: Color,
    floatingCompanionInset: Dp = 0.dp
) {
    val figureLabel = profileHunterFigures.firstOrNull { it.first == collection }?.second ?: "Cazador Monarca"
    val sceneLabel = hunterProfileSceneChoices.firstOrNull { it.first == scene }?.second
    AssetImage(chosenSceneArtwork(scene), Modifier.matchParentSize(), ContentScale.Crop,
        description = sceneLabel?.let { "Fondo · $it" })
    BoxWithConstraints(Modifier.matchParentSize()) {
        HunterEvolutionImage(collection, gender, rank, profileMonarchHunterArtwork(collection, gender, rank),
            Modifier.align(Alignment.BottomEnd).width(maxWidth * .67f).fillMaxHeight()
                .padding(end = floatingCompanionInset.coerceAtMost(maxWidth * .20f)), ContentScale.Fit,
            description = "$figureLabel · rango $rank", alignment = Alignment.BottomEnd)
    }
    Box(Modifier.matchParentSize().background(Brush.horizontalGradient(
        0f to surface, .27f to surface.copy(alpha = .97f), .46f to surface.copy(alpha = .83f),
        .66f to surface.copy(alpha = .16f), .84f to Color.Transparent)))
    Box(Modifier.matchParentSize().background(Brush.verticalGradient(
        .72f to Color.Transparent, 1f to surface.copy(alpha = .64f))))
}

/**
 * Una misma evolución E/D/C/B/A/S en selector, vista previa y Panel Monarca.
 * Las nuevas ilustraciones tienen transparencia y se muestran completas (Fit).
 * Nunca dejar el hero vacío si una imagen no está instalada en los assets.
 */
internal fun hunterEvolutionAssetPath(collection: String, gender: String, rank: String): String {
    val who = when (collection) {
        "alternate" -> when (chosenHunterArtwork("alternate", gender)) {
            "ui34/reader-d.webp" -> "reader"
            "ui34/regressor-e.webp" -> "regressor"
            else -> "hunter"
        }
        else -> collection
    }
    return when (who) {
        "reader", "regressor" -> "hunter-evolutions-v43/$who-${hunterArtRank(rank)}.webp"
        else -> upgradedHunterArtwork(who, gender, rank)
            ?: checkNotNull(upgradedHunterArtwork("hunter", gender, rank))
    }
}

@Composable
internal fun HunterEvolutionImage(
 collection:String,gender:String,rank:String,fallback:String,
 modifier:Modifier=Modifier,scale:ContentScale=ContentScale.Fit,
 description:String?=null,alignment:Alignment=Alignment.Center
){
 val context=LocalContext.current
 val selected = hunterEvolutionAssetPath(collection, gender, rank)
 val available = remember(context, selected, fallback) {
  listOf(selected, fallback).firstOrNull { path ->
   runCatching { context.assets.open(path).use { true } }.getOrDefault(false)
  } ?: fallback
 }
 AssetImage(available,modifier,scale,description,alignment)
}
