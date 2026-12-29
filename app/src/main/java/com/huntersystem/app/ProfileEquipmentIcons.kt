package com.huntersystem.app

import androidx.compose.foundation.Image
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.FilterQuality
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource

/** Specific equipment pictures, keyed by the catalog material ID (not by a
 * generic equipment category). Only genuinely identical historical aliases
 * share an image. The approved original transparent WebPs are retained where
 * their subject is the actual piece of equipment. */
private val profileEquipmentOriginalArt = mapOf(
    "mat" to "profile-equipment/mat.webp",
    "chair" to "profile-equipment/chair.webp",
    "step" to "profile-equipment/step.webp",
    "pullbar" to "profile-equipment/bar.webp",
    "rower" to "profile-equipment/rower.webp",
    "smith" to "profile-equipment/smith.webp",
    "db" to "profile-equipment/db.webp",
    "body" to "profile-equipment/body.webp",
    "machine" to "profile-equipment/gym.webp",
    "gym" to "profile-equipment/gym.webp",
    "bike" to "profile-equipment/cardio.webp"
)

private val profileEquipmentVectorArt = mapOf(
    "abwheel" to R.drawable.profile_equipment_abwheel,
    "airbike" to R.drawable.profile_equipment_airbike,
    "anchor" to R.drawable.profile_equipment_anchor,
    "ball" to R.drawable.profile_equipment_ball,
    "band" to R.drawable.profile_equipment_band,
    "barbell" to R.drawable.profile_equipment_barbell,
    "battlerope" to R.drawable.profile_equipment_battlerope,
    "bench" to R.drawable.profile_equipment_bench,
    "cable" to R.drawable.profile_equipment_cable,
    "cardio" to R.drawable.profile_equipment_cardio,
    "cones" to R.drawable.profile_equipment_cones,
    "doorframe" to R.drawable.profile_equipment_doorframe,
    "elliptical" to R.drawable.profile_equipment_elliptical,
    "foamroller" to R.drawable.profile_equipment_foamroller,
    "footanchor" to R.drawable.profile_equipment_footanchor,
    "ghd4120" to R.drawable.profile_equipment_ghd4120,
    "harness" to R.drawable.profile_equipment_harness,
    "hurdle" to R.drawable.profile_equipment_hurdle,
    "inclinebench" to R.drawable.profile_equipment_inclinebench,
    "jumprope" to R.drawable.profile_equipment_jumprope,
    "kb" to R.drawable.profile_equipment_kb,
    "ladder" to R.drawable.profile_equipment_ladder,
    "landmine" to R.drawable.profile_equipment_landmine,
    "lightlever" to R.drawable.profile_equipment_lightlever,
    "lowbar" to R.drawable.profile_equipment_lowbar,
    "medball" to R.drawable.profile_equipment_medball,
    "parallels" to R.drawable.profile_equipment_parallels,
    "partner" to R.drawable.profile_equipment_partner,
    "plate" to R.drawable.profile_equipment_plate,
    "plyobox" to R.drawable.profile_equipment_plyobox,
    "rack" to R.drawable.profile_equipment_rack,
    "reversehyper4120" to R.drawable.profile_equipment_reversehyper4120,
    "rings" to R.drawable.profile_equipment_rings,
    "romanchair" to R.drawable.profile_equipment_romanchair,
    "rope" to R.drawable.profile_equipment_rope,
    "safetybar" to R.drawable.profile_equipment_safetybar,
    "sealbench4120" to R.drawable.profile_equipment_sealbench4120,
    "skierg" to R.drawable.profile_equipment_skierg,
    "slamball" to R.drawable.profile_equipment_slamball,
    "sled" to R.drawable.profile_equipment_sled,
    "slider" to R.drawable.profile_equipment_slider,
    "space" to R.drawable.profile_equipment_space,
    "stick" to R.drawable.profile_equipment_stick,
    "strap" to R.drawable.profile_equipment_strap,
    "support" to R.drawable.profile_equipment_support,
    "suspension" to R.drawable.profile_equipment_suspension,
    "swissball" to R.drawable.profile_equipment_swissball,
    "table" to R.drawable.profile_equipment_table,
    "throwspace" to R.drawable.profile_equipment_throwspace,
    "throwwall" to R.drawable.profile_equipment_throwwall,
    "towel" to R.drawable.profile_equipment_towel,
    "trapbar4120" to R.drawable.profile_equipment_trapbar4120,
    "wall" to R.drawable.profile_equipment_wall,
    "weightbelt4120" to R.drawable.profile_equipment_weightbelt4120
)

internal fun profileEquipmentIconKey(key:String):String? {
    val raw=key.removePrefix("gym_")
    val canonical=when(raw) {
        "trapbar" -> "trapbar4120"
        "weightbelt" -> "weightbelt4120"
        else -> raw
    }
    return canonical.takeIf { it in profileEquipmentOriginalArt || it in profileEquipmentVectorArt }
}
internal fun profileEquipmentIconResource(key:String):Int? =
    profileEquipmentIconKey(key)?.let(profileEquipmentVectorArt::get)
internal fun profileEquipmentIconAsset(key:String):String? =
    profileEquipmentIconKey(key)?.let(profileEquipmentOriginalArt::get)

@Composable
internal fun ProfileEquipmentIcon(key:String,modifier:Modifier=Modifier) {
    val art=profileEquipmentIconAsset(key)
    val resource=profileEquipmentIconResource(key)
    if(art!=null) AssetImage(art,modifier,scale=ContentScale.Fit,filterQuality=FilterQuality.High)
    else if(resource!=null) Image(painterResource(resource),contentDescription=null,
        modifier=modifier,contentScale=ContentScale.Fit)
}
