package com.huntersystem.app

import androidx.compose.foundation.Canvas
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.scale
import androidx.compose.ui.graphics.drawscope.translate
import androidx.compose.ui.graphics.vector.PathParser

/**
 * Specific transparent vector glyphs for every capability in capabilities.json.
 * The silhouette depicts the skill itself; the second ink marks its apparatus,
 * movement context or support. No unrelated fallback symbol is used.
 */
internal data class ProfileCapabilityGlyph(val body:String,val detail:String,val palette:String)

internal val profileCapabilityGlyphs=linkedMapOf(
    // Low landing: crouched stance, landing arrow and ground marks.
    "landing" to ProfileCapabilityGlyph(
        "M13 4a2 2 0 1 1-4 0a2 2 0 1 1 4 0 M11 7l-2 6 6 2 3 5h3 M9 13l-4 4-1 3h4 M10 9l5 2 3-3",
        "M20 2v7m-2-2 2 2 2-2M2 22h20 M5 20l-1-2m14 2 1-2","habit"),
    // Dead hang: extended arms and straight legs, distinct from a pull-up.
    "hanging" to ProfileCapabilityGlyph(
        "M14 7a2 2 0 1 1-4 0a2 2 0 1 1 4 0 M12 10v6m0 0-2 6m2-6 2 6 M11 10 8 7V2m5 8 3-3V2",
        "M4 2h16 M5 1v3m14-3v3","endurance"),
    // Strict pull-up: bent elbows and chin above the bar.
    "strictpull" to ProfileCapabilityGlyph(
        "M14 4a2 2 0 1 1-4 0a2 2 0 1 1 4 0 M12 7v8m0 0-2 6m2-6 2 6 M11 7 6 10 5 5m8 2 5 3 1-5",
        "M3 5h6m6 0h6 M4 3v4m16-4v4 M12 22v-3","strength"),
    // Straight-arm support on two parallel supports.
    "supporthold" to ProfileCapabilityGlyph(
        "M14 4a2 2 0 1 1-4 0a2 2 0 1 1 4 0 M12 7v8m0 0-2 6m2-6 2 6 M11 7l-3 3-2 5m7-8 3 3 2 5",
        "M2 15h7m6 0h7 M4 15v7m4-7v7m8-7v7m4-7v7","strength"),
    // Stable light overhead load.
    "overhead" to ProfileCapabilityGlyph(
        "M14 7a2 2 0 1 1-4 0a2 2 0 1 1 4 0 M12 10v6m0 0-4 6m4-6 4 6 M11 10 7 7V3m6 7 4-3V3",
        "M4 3h16 M4 1v4m3-4v4m10-4v4m3-4v4","strength"),
    // Handstand against a wall; head and hands visibly below the body.
    "inverted" to ProfileCapabilityGlyph(
        "M13 17a2 2 0 1 1-4 0a2 2 0 1 1 4 0 M11 14 13 8l3-6m-3 6-2-6 M10 14l-3 3-1 5m6-8 3 3 1 5",
        "M20 2v20M2 22h20 M16 2h4m-9 0h2","mobility"),
    // One-legged balance; free knee raised out to the side.
    "singlebalance" to ProfileCapabilityGlyph(
        "M14 4a2 2 0 1 1-4 0a2 2 0 1 1 4 0 M12 7v8m0 0v7m0-7 5-4 3 4 M11 8 5 10 2 8m11 0 6 2 3-2",
        "M8 22h8 M3 16l2 2m16-2-2 2","habit"),
    // Hip hinge with load held directly below the shoulder.
    "ballistichinge" to ProfileCapabilityGlyph(
        "M6 5a2 2 0 1 1-4 0a2 2 0 1 1 4 0 M6 7l9 6-4 4 2 5h4 M15 13l3 4-1 5 M8 9l-1 6 2 3",
        "M6 20h6 M7 18v-2h4v2m-5 2v2h6v-2","strength"),
    // Turkish get-up: supported half-kneel and unloaded vertical arm.
    "turkish" to ProfileCapabilityGlyph(
        "M12 5a2 2 0 1 1-4 0a2 2 0 1 1 4 0 M11 8l3 7-5 5H3 M14 15l5 3 2 4 M11 8l4-3V1 M11 9l-5 5-2 6",
        "M2 22h21 M14 2l1-1 1 1","mobility"),
    // Assisted Nordic lowering: long straight torso angled from anchored knees.
    "nordic" to ProfileCapabilityGlyph(
        "M8 5a2 2 0 1 1-4 0a2 2 0 1 1 4 0 M8 7l8 11 4 3h2 M10 10l-5 5-3 2m14 1-4 2",
        "M2 22h20 M13 20h9v2 M2 17v3","endurance"),
    // Coordinated foot/hip pivot; curved arrows show rotation rather than load.
    "rotation" to ProfileCapabilityGlyph(
        "M14 4a2 2 0 1 1-4 0a2 2 0 1 1 4 0 M12 7v8l-4 6m4-6 5 6 M11 8l-5 3-2-3m9 0 5 3 2-3",
        "M3 15a8 5 0 0 0 7 4m-3-3 3 3-4 1 M21 15a8 5 0 0 0-7-4m3 3-3-3 4-1","mobility"),
    // Split reception and overhead barbell for supervised clean/jerk practice.
    "olympic" to ProfileCapabilityGlyph(
        "M14 7a2 2 0 1 1-4 0a2 2 0 1 1 4 0 M12 10v6l-5 2-4 4m9-6 5 3 3 3 M11 10 6 6l1-3m6 7 5-4-1-3",
        "M2 3h20 M3 1v4m3-4v4m12-4v4m3-4v4","strength"),
    // Specific prescribed neural glide: seated posture with guided extended arm.
    "neuralguidance" to ProfileCapabilityGlyph(
        "M10 4a2 2 0 1 1-4 0a2 2 0 1 1 4 0 M8 7v9h5v6m0-6h4l4 5 M9 8l5-1 4 2 3-2",
        "M3 12v10m0-6h10 M13 5l3-2 2 2 3-2m-2 12 2 2 3-4","general"),
    // Controlled reverse hyper: prone torso supported by bench, legs angled outward.
    "elite4120-reverse-hyper-control" to ProfileCapabilityGlyph(
        "M5 8a2 2 0 1 1-4 0a2 2 0 1 1 4 0 M6 9l8 1 6-5 2 1 M8 10l-2 4-3 2m8-6 2 5-1 3",
        "M3 12h12v3H3z M5 15v7m8-7v7 M18 9l3-3 1 2","strength"),
    // Seal row: horizontal chest-supported pose; both arms pull beneath bench.
    "elite4120-seal-row-control" to ProfileCapabilityGlyph(
        "M5 6a2 2 0 1 1-4 0a2 2 0 1 1 4 0 M6 7h9l6 3 M8 7l1 6-3 3m5-7 4 5-3 3",
        "M3 10h19 M6 11v11m12-11v11 M3 17h6m-6-2v4m6-4v4 M10 18h5m-5-2v4m5-4v4","strength"),
    // Ring push-up: tilted rigid plank, arms descend to separate hanging rings.
    "elite4120-ring-pushup-control" to ProfileCapabilityGlyph(
        "M6 9a2 2 0 1 1-4 0a2 2 0 1 1 4 0 M7 10l8 5 6 5h2 M9 11l-2 5m5-3 1 5",
        "M7 2v13m6-13v15 M9 17a2 2 0 1 1-4 0a2 2 0 1 1 4 0 M15 19a2 2 0 1 1-4 0a2 2 0 1 1 4 0 M18 22h5","endurance"),
    // GHR: knees supported on GHD pad, rear feet locked; body extends forward.
    "elite4120-ghr-control" to ProfileCapabilityGlyph(
        "M5 5a2 2 0 1 1-4 0a2 2 0 1 1 4 0 M6 6l10 4 2 6h4 M8 7l-4 4-2-1m10-1-5 4",
        "M12 12q4-5 7 0v3h-7z M15 15v7m-7 0h14 M21 12v5m-2-5h4","endurance"),
    // Trap-bar deadlift: hexagonal bar around the lifter's feet.
    "elite4120-trap-deadlift-control" to ProfileCapabilityGlyph(
        "M14 4a2 2 0 1 1-4 0a2 2 0 1 1 4 0 M12 7l1 7-4 3-1 4m5-7 4 3 1 4 M11 8l-5 6m7-6 5 6",
        "M6 12h12l4 4-4 5H6l-4-5z M2 14v4m20-4v4 M2 22h20","strength"),
    // Pistol: deep one-legged squat with extended leg and arms held forward.
    "elite4120-pistol-control" to ProfileCapabilityGlyph(
        "M10 4a2 2 0 1 1-4 0a2 2 0 1 1 4 0 M9 7l3 7-5 3 2 4H5 M12 14l9 3h2 M10 8l5 2 5-1",
        "M2 22h20 M20 17l2-1","habit")
)

internal val profileCapabilityIconKeys:Set<String> = profileCapabilityGlyphs.keys

internal fun profileCapabilityIconKey(name:String):String? =
    name.removePrefix("step2:capability:").removePrefix("capabilities46|")
        .removePrefix("cap_").takeIf{it in profileCapabilityIconKeys}

@Composable
internal fun ProfileCapabilityIcon(key:String,modifier:Modifier,dark:Boolean){
    val glyph=profileCapabilityIconKey(key)?.let(profileCapabilityGlyphs::get) ?: return
    val body=remember(glyph.body){PathParser().parsePathString(glyph.body).toPath()}
    val detail=remember(glyph.detail){PathParser().parsePathString(glyph.detail).toPath()}
    val (bodyInk,detailInk)=profileStepTwoInks("step2:${glyph.palette}",dark)
    Canvas(modifier){
        val fit=minOf(size.width,size.height)/26f
        translate(center.x-12f*fit,center.y-12f*fit){
            scale(fit,fit,pivot=Offset.Zero){
                val bodyStroke=Stroke(1.8f,cap=StrokeCap.Round,join=StrokeJoin.Round)
                val detailStroke=Stroke(1.55f,cap=StrokeCap.Round,join=StrokeJoin.Round)
                drawPath(detail,detailInk,style=detailStroke)
                drawPath(body,bodyInk,style=bodyStroke)
            }
        }
    }
}
