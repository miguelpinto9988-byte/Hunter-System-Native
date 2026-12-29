package com.huntersystem.app

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.scale
import androidx.compose.ui.graphics.drawscope.translate
import androidx.compose.ui.graphics.vector.PathParser
import androidx.compose.ui.unit.dp

private const val prefix = "step2:"

// Keep the approved main icons for the same concepts; only add the silhouettes missing from that set.
private val approved = mapOf(
    "strength" to HunterApprovedGlyph.EXERCISES, "endurance" to HunterApprovedGlyph.PROGRESS,
    "habit" to HunterApprovedGlyph.ROUTINES, "db" to HunterApprovedGlyph.EXERCISES,
    "checklist" to HunterApprovedGlyph.MISSIONS, "filters" to HunterApprovedGlyph.FILTERS,
    "view" to HunterApprovedGlyph.VIEW
)

// No tinted badge. Keep the approved silhouettes and add two coordinated inks.
private val paths = mapOf(
    "gender-male" to "M14 14a6 6 0 1 1-12 0 6 6 0 0 1 12 0z M12.2 9.8 21 1m-6 0h6v6",
    "gender-female" to "M18 8a6 6 0 1 1-12 0 6 6 0 0 1 12 0z M12 14v9m-4-5h8",
    "gender-unspecified" to "M22 12a10 10 0 1 1-20 0 10 10 0 0 1 20 0z M8.8 9a3.3 3.3 0 1 1 5.1 2.8c-1.5.8-1.9 1.6-1.9 3 M12 18h.1",
    "general" to "M12 20 4.7 12.8C.2 8.2 6.4 3 10 6.8l2 2 2-2c3.6-3.8 9.8 1.4 5.3 6L12 20z M6 12h3l1.4-2.4 2.3 4.5 1.4-2.1H18",
    "mobility" to "M4 10l3-3 3 3m-3-3v5a5 5 0 0 0 5 5h4m-1-3 3 3-3 3m5-6a7 7 0 0 0-7-7h-1",
    "rounds" to "M20 9a8 8 0 0 0-13-3L4 9m0-5v5h5m-5 6a8 8 0 0 0 13 3l3-3m0 5v-5h-5",
    "exercise" to "M3 6h3m3 0h12M3 12h3m3 0h9M3 18h3m3 0h6",
    "body" to "M12 7a2 2 0 1 0 0-4 2 2 0 1 0 0 4z M4 9h16M12 9v5m0 0-4 7m4-7 4 7",
    "mat" to "M4 18h14a3 3 0 1 0-3-3V6H7a3 3 0 0 0-3 3z M15 15a3 3 0 0 0 3 3",
    "wall" to "M3 5h18v14H3zM3 12h18M9 5v7m6 0v7",
    "chair" to "M7 4h10v8H7zM6 16h12M7 12v9m10-9v9",
    "gym" to "M3 20V8l9-5 9 5v12H3m6 0v-8h6v8m-6-3h6",
    "cable" to "M4 20V4h16v16M4 7h16m-5 0v7l-3 3m0-2v4m0-10h3",
    "machine" to "M4 20h16M6 20V4h5v11H6m0-6h5m0 5h7v6m-2-6V8h4",
    "bench" to "M3 11h13m-9 0v7m8-7v7M4 18h15m-3-7 4-4 2 2",
    "barbell" to "M2 12h20M5 7v10m2-12v14M17 5v14m2-12v10",
    "bike" to "M5 18a3 3 0 1 0 0-.01m14 .01a3 3 0 1 0 0-.01M8 18l4-8 4 8H8m2-8h7m-1-4 2 1 1 8",
    "rower" to "M2 18h20M5 18v-4h8l5-6h4M8 12a1.8 1.8 0 1 0 0-3.6 1.8 1.8 0 1 0 0 3.6z",
    "elliptical" to "M3 17h18m-13 0 7-9m4 9-5-10m1 1V4m2 5h4m-16 8a3 3 0 1 0 6 0",
    "smith" to "M4 20V4h16v16M7 7v13m10-13v13M2 12h20m-13-3v6m6-6v6",
    "airbike" to "M13 15.5a4.5 4.5 0 1 0 9 0 4.5 4.5 0 1 0-9 0z M17.5 11v9m-4.5-4.5h9M3 18h4l4-7h4M8 10h4m-1 1 1 7",
    "skierg" to "M5 20V4h14v16M6 7h12m-9 0 2 6m4-6-2 6m-3 0h5m-8 7h10",
    "cardio" to "M3 14h4l3-7 4 11 3-6h4",
    "accessories" to "M4 8h16v12H4zM9 8V5h6v3m-11 5h16m-10 0v3h4v-3",
    "skill" to "M12 3l2.3 5.5 5.7 2-5.7 2.4L12 19l-2.3-6.1L4 10.5l5.7-2L12 3z M19 17v4m-2-2h4",
    "no-impact" to "M3 18h18m-15-5 4-4 2 2 4-5m-4 0h4v4M4 4l16 16",
    "no-load" to "M3 11v2m3-5v8m12-8v8m3-5v2M6 12h12M4 4l16 16",
    "health" to "M12 3l8 3v5c0 5-3 8-8 10-5-2-8-5-8-10V6z M12 8v7M8.5 11.5h7"
)

internal fun profileStepTwoIcon(category: String, id: String): String = prefix + when (category) {
    "gender" -> "gender-" + id.takeIf { it in setOf("male","female","unspecified") }.orEmpty().ifEmpty { "unspecified" }
    "objective" -> id.takeIf { it in setOf("general","strength","endurance","mobility","habit") } ?: "general"
    "equipment" -> profileEquipmentIconKey(id)?.let { "equipment:$it" } ?: "accessories"
    "capability" -> profileCapabilityIconKey(id)?.let { "capability:$it" } ?: "skill"
    "organization" -> if (id == "rounds") "rounds" else "exercise"
    "minutes" -> "time:" + (id.toIntOrNull()?.coerceIn(0,60) ?: 0)
    "rest" -> "rest:" + (id.toIntOrNull()?.coerceIn(0,120) ?: 0)
    "missions" -> "mission-count:" + (id.toIntOrNull()?.coerceIn(1,7) ?: 1)
    "exercises" -> "exercise-count:" + (id.toIntOrNull()?.coerceIn(1,7) ?: 1)
    else -> id.takeIf { it in paths.keys || it in approved.keys } ?: "filters"
}


private val stepTwoPalette = mapOf(
        "gender-male" to "blue",
        "gender-female" to "rose",
        "gender-unspecified" to "violet",
        "general" to "rose",
        "strength" to "blue",
        "endurance" to "mint",
        "mobility" to "violet",
        "habit" to "amber",
        "time" to "blue",
        "rest" to "amber",
        "rounds" to "violet",
        "exercise" to "blue",
        "mission-count" to "mint",
        "exercise-count" to "blue",
        "checklist" to "mint",
        "body" to "mint",
        "mat" to "violet",
        "wall" to "blue",
        "chair" to "amber",
        "db" to "blue",
        "gym" to "violet",
        "cable" to "blue",
        "machine" to "violet",
        "bench" to "amber",
        "barbell" to "blue",
        "bike" to "mint",
        "rower" to "mint",
        "elliptical" to "blue",
        "smith" to "violet",
        "airbike" to "mint",
        "skierg" to "blue",
        "cardio" to "rose",
        "accessories" to "amber",
        "skill" to "violet",
        "filters" to "blue",
        "view" to "mint",
        "no-impact" to "amber",
        "no-load" to "rose",
        "health" to "mint"
)
private val stepTwoColors = mapOf(
    "blue" to listOf(Color(0xff215cb1), Color(0xff007383), Color(0xff8bb8ff), Color(0xff6adbdc)),
    "mint" to listOf(Color(0xff087060), Color(0xff2458a1), Color(0xff69d9ba), Color(0xff8db9ff)),
    "violet" to listOf(Color(0xff553d98), Color(0xff176da3), Color(0xffbca4ff), Color(0xff7dc7fc)),
    "amber" to listOf(Color(0xff87500e), Color(0xff8a365c), Color(0xffffd084), Color(0xfff69fc0)),
    "rose" to listOf(Color(0xffa4355f), Color(0xff6544a1), Color(0xffffa3c6), Color(0xffc3a6ff))
)
internal fun profileStepTwoInks(key: String, dark: Boolean): Pair<Color, Color> {
    val family = stepTwoPalette[key.removePrefix(prefix).substringBefore(':')] ?: "blue"
    val inks = stepTwoColors.getValue(family)
    val offset = if (dark) 2 else 0
    return inks[offset] to inks[offset + 1]
}

@Composable
internal fun ProfileStepTwoOrLegacyIcon(name: String, tint: Color, iconSize: Int = 21, dark: Boolean = false) {
    if (!name.startsWith(prefix)) {
        ProfileGlyph(name, iconSize)
        return
    }
    val key = name.removePrefix(prefix)
    // Older callers share the same precise catalogs, not the generic symbols.
    if (key.startsWith("equipment:")) {
        ProfileEquipmentIcon(key.substringAfter(':'),Modifier.size(iconSize.dp))
        return
    }
    if (key.startsWith("capability:")) {
        ProfileCapabilityIcon(key.substringAfter(':'),Modifier.size(iconSize.dp),dark)
        return
    }
    val (bodyInk, detailInk) = profileStepTwoInks(key,dark)
    approved[key]?.let { glyph ->
        HunterApprovedIcon(glyph, Modifier.size(iconSize.dp), bodyInk, secondary = detailInk)
        return
    }
    val mode = key.substringBefore(':')
    val amount = key.substringAfter(':', "").toIntOrNull() ?: 0
    val pathData = paths[key]
    val shape = remember(pathData) { pathData?.let { PathParser().parsePathString(it).toPath() } }
    val line = Stroke(2f, cap = StrokeCap.Round, join = StrokeJoin.Round)
    Canvas(Modifier.size(iconSize.dp)) {
        val factor = minOf(size.width, size.height) / 26f
        translate(center.x - 12f * factor, center.y - 12f * factor) {
            scale(factor, factor, pivot = Offset.Zero) {
                if (shape != null) {
                    drawPath(shape, Brush.linearGradient(listOf(bodyInk, detailInk),
                        start=Offset(1f,3f),end=Offset(22f,23f)),style=line)
                } else when (mode) {
                    "time", "rest" -> {
                        val rest = mode == "rest"
                        val cc = Offset(12f, if (rest) 13f else 12f)
                        val r = if (rest) 8f else 9f
                        val arc = (if (rest) amount / 120f else amount / 60f) * 360f
                        drawCircle(bodyInk, radius = r, center = cc, style = line)
                        if (arc > 0f) drawArc(detailInk, -90f, arc, true,
                            topLeft = cc - Offset(r-2f,r-2f), size = Size((r-2f)*2,(r-2f)*2))
                        if (rest) {
                            drawLine(bodyInk, Offset(10f,2f), Offset(14f,2f), 2f, StrokeCap.Round)
                            drawLine(bodyInk, Offset(12f,2f), Offset(12f,5f), 2f, StrokeCap.Round)
                        }
                    }
                    "mission-count", "exercise-count" -> {
                        val mission = mode == "mission-count"
                        if (mission) {
                            drawRoundRect(bodyInk, Offset(3f,4f), Size(18f,17f),
                                cornerRadius = androidx.compose.ui.geometry.CornerRadius(2f), style = line)
                            drawLine(bodyInk, Offset(9f,3f), Offset(15f,3f), 2f, StrokeCap.Round)
                        } else drawLine(bodyInk, Offset(3f,19f), Offset(21f,19f), 2f, StrokeCap.Round)
                        repeat(amount.coerceIn(1,7)) { i ->
                            val px = 6.5f + (i % 4)*3.6f
                            val py = 9f + (i / 4)*5f
                            if(mission) drawCircle(detailInk, 1.15f, Offset(px,py))
                            else drawLine(detailInk, Offset(px,py-1f), Offset(px,py+1f), 2.1f, StrokeCap.Round)
                        }
                    }
                }
            }
        }
    }
}
