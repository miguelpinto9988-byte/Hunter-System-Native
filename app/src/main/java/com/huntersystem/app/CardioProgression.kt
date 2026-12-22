package com.huntersystem.app

import com.huntersystem.app.planning.Intensity
import org.json.JSONObject

/** Escalera única de cardio activo. El material retirado sigue disponible para registros y cierre. */
internal object CardioProgression {
    const val nativeAdditionSource = "MONARCA-CARDIO-118"
    private val nativeAdditionTiers = mapOf(
        "cardio-cross-jack" to 1, "cardio-star-jump" to 2,
        "cardio-box-jab-upper" to 1, "cardio-heel-flick-run" to 1,
        "cardio-knee-hop" to 2, "cardio-squat-front-punch" to 0,
        "cardio-stepback-thrust" to 1, "cardio-cross-body-climber" to 1
    )
    private val reactivatedTiers = mapOf("seatedpunch" to 0, "boxupper" to 1)
    fun isReactivated(exercise: Exercise): Boolean = exercise.id in reactivatedTiers
    val nativeAdditionIds: Set<String> = nativeAdditionTiers.keys
    private val basic = setOf("jog", "fastfeet", "boxinterval", "gym-bike30", "gym-recumbent30",
        "gym-elliptical30", "squatstep")
    private val intermediate = setOf("jumpjack", "shuffle", "shadowcombo", "new46-jumpropealt",
        "new46-jumpropeside", "rope", "mountain", "gym-airbike30", "gym-row-erg23", "gym-skierg30",
        "gym-stepmill30", "new46-ropealternating", "new46-ropecircles", "new46-ropedouble",
        "new46-laddercarioca", "new46-ladderinout", "new46-askip")
    private val advanced = setOf("new46-shuttle", "new46-tdrill", "highknees", "shuffle-touch19",
        "new46-mountainfast", "new46-burpee", "new46-backrun", "new46-sprintbrake", "new46-ickyshuffle")
    private val gentleOnlyFamilies = setOf("march", "slowmarch", "walk", "fastmarch", "stepjack",
        "stepjackinterval", "seatedmarch", "seatedmarchinterval", "seatedstep", "seatedpunch",
        "box", "boxupper", "heelback", "heeldig", "kneeliftcardio", "sidestep", "sidestepinterval",
        "doubletouch", "frontbackstep", "stepreach", "vstep", "stepcross", "skater", "skaterreach",
        "home-lateralstepover30", "gym-treadmill23")
    private val warmupIds = listOf("jog", "fastfeet", "gym-bike30", "gym-recumbent30",
        "gym-elliptical30", "gym-row-erg23", "gym-airbike30", "gym-skierg30", "seatedpunch")
    val intervalIds = basic + intermediate + advanced + nativeAdditionIds + reactivatedTiers.keys + setOf("jumpjack_short", "squatstep_short")
    private val counted = setOf("squatstep", "new46-burpee", "new46-jumpropealt",
        "new46-jumpropeside", "new46-sprintbrake", "cardio-squat-front-punch", "cardio-stepback-thrust")
    val continuousIds = listOf("jog", "gym-bike30", "gym-recumbent30", "gym-elliptical30")

    // Retired by the owner; keep original records readable, not selectable.
    val retiredToeIds = setOf("new46-bigtoestretch", "new46-shortfoot", "new46-toeyoga", "new46-toetowel")
    fun visible(exercise: Exercise): Boolean = exercise.id !in retiredToeIds && (isReactivated(exercise) ||
        (exercise.oldFamily !in gentleOnlyFamilies &&
            (exercise.type != "cardio" || exercise.raw.s("variant") != "easy")))

    fun tier(exercise: Exercise): Int? = when {
        !visible(exercise) -> null
        exercise.id == "jumpjack_short" -> 0
        isReactivated(exercise) -> reactivatedTiers.getValue(exercise.id)
        exercise.id in nativeAdditionTiers -> nativeAdditionTiers.getValue(exercise.id)
        exercise.oldFamily in basic -> 0
        exercise.oldFamily in intermediate -> 1
        exercise.oldFamily in advanced -> 2
        else -> null
    }

    fun placementLevel(exercise: Exercise): Int? = tier(exercise)

    // Intensidad de planificación y dosis no equivalen a una medición de esfuerzo individual.
    fun intensity(exercise: Exercise): Intensity = when (tier(exercise)) {
        0 -> Intensity.LOW
        else -> Intensity.MODERATE
    }

    fun allowsWork(exercise: Exercise): Boolean = tier(exercise) != null && !exercise.power &&
        (exercise.unit == "sec" || exercise.unit == "reps" && exercise.oldFamily in counted)

    fun warmup(catalog: Catalog, rules: Rules, profile: JSONObject,
               allowed: (Exercise) -> Boolean = { true }): Exercise? =
        warmupIds.asSequence().mapNotNull(catalog::originalExercise)
            .firstOrNull { allowed(it) && rules.compatible(it, profile) }
}
