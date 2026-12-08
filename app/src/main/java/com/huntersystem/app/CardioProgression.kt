package com.huntersystem.app

import com.huntersystem.app.planning.Intensity
import org.json.JSONObject

/** Cardio de trabajo y calentamiento; las fichas históricas permanecen intactas. */
internal object CardioProgression {
    private val basic = setOf("jog", "fastfeet", "gym-bike30", "gym-recumbent30", "gym-elliptical30", "squatstep")
    private val intermediate = setOf("jumpjack", "shuffle", "shadowcombo", "new46-jumpropealt",
        "new46-jumpropeside", "mountain", "gym-airbike30", "gym-row-erg23", "gym-skierg30",
        "gym-stepmill30")
    private val advanced = setOf("new46-shuttle", "new46-tdrill", "highknees", "shuffle-touch19",
        "new46-mountainfast", "new46-burpee")
    private val warmupIds = listOf("jog", "fastfeet", "gym-bike30", "gym-recumbent30", "gym-elliptical30")
    val intervalIds = (basic + intermediate + advanced + "jumpjack_easy")
    private val counted = setOf("squatstep", "new46-burpee")
    val continuousIds = listOf("jog", "gym-bike30", "gym-recumbent30", "gym-elliptical30")

    fun tier(exercise: Exercise): Int? = when {
        exercise.id == "jumpjack_easy" -> 0
        exercise.oldFamily in basic -> 0
        exercise.oldFamily in intermediate -> 1
        exercise.oldFamily in advanced -> 2
        else -> null
    }

    // La clasificación de trabajo no cambia ningún requisito de aptitud ni de impacto.
    fun placementLevel(exercise: Exercise): Int? = tier(exercise)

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
