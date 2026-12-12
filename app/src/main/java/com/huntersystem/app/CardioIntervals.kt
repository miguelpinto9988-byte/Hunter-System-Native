package com.huntersystem.app

import com.huntersystem.app.planning.Adaptation
import com.huntersystem.app.planning.ProfileSignature
import com.huntersystem.app.planning.TrainingSessionCoordinator
import org.json.JSONObject
import java.time.LocalDate

internal val continuousGymCardio = setOf("gym-row-erg23", "gym-bike30", "gym-airbike30", "gym-skierg30")

internal fun canRunCardioSession(
    exercise: Exercise, rules: Rules, profile: JSONObject, level: Int, adaptation: Adaptation,
    continuous: Boolean = false
): Boolean = exercise.id in (if (continuous) CardioProgression.continuousIds else CardioProgression.intervalIds) &&
    // Sustained running needs a declared clear space; short in-place intervals do not.
    (!continuous || exercise.id != "jog" || "space" in profile.a("materials46").strings()) &&
    exercise.unit == "sec" && CardioProgression.allowsWork(exercise) && (CardioProgression.tier(exercise) ?: 3) <= level &&
    !(CardioProgression.tier(exercise) != 0 && profile.s("intensityPreference", "baja") in setOf("low", "baja")) &&
    !rules.reduced(profile) && adaptation != Adaptation.RECOVER_ONE &&
    adaptation != Adaptation.REDUCE_TWO && rules.compatible(exercise, profile)

internal fun guidedCardioRoutines(
    planner: Planner,
    mode: String,
    level: Int,
    duration: Int,
    profile: JSONObject,
    date: LocalDate,
    avoidImpact: Boolean,
    onlyBody: Boolean,
    continuous: Boolean,
    adaptation: Adaptation
): List<JSONObject> {
    val catalog = planner.catalog
    val rules = planner.rules
    if (mode !in setOf("offline", "gym") || duration !in 10..60 || rules.reduced(profile)) return emptyList()
    val band = TrainingSessionCoordinator.durationBand(duration)
    val warmup = if (duration >= 15) 300 else 240
    val cooldown = 180
    val candidates = if (continuous) CardioProgression.continuousIds else CardioProgression.intervalIds
    return candidates.mapNotNull(catalog::originalExercise)
        .filter { exercise ->
            exercise.gym == (mode == "gym") &&
                (!avoidImpact || !exercise.impact && !exercise.power) &&
                (!onlyBody || (exercise.equipmentKeys - "space").isEmpty()) &&
                canRunCardioSession(exercise, rules, profile, level, adaptation, continuous)
        }.sortedByDescending { CardioProgression.tier(it) ?: 0 }.mapNotNull { exercise ->
            val rope = "jumprope" in exercise.equipmentKeys
            val availableWork = duration * 60 - warmup - cooldown
            val maxWork = when {
                continuous -> minOf(availableWork, if (level == 2) 25 * 60 else 15 * 60)
                exercise.id == "new46-shuttle" -> 10
                exercise.id == "jumpjack_short" -> 15
                rope || exercise.impact -> listOf(15, 20, 25)[level]
                else -> listOf(20, 30, 45)[level]
            }
            val recovery = when {
                continuous -> 0
                level == 2 -> 75
                else -> 60
            }
            val maxRounds = if (exercise.id in setOf("new46-shuttle","jumpjack_short")) 4 else listOf(6, 8, 10)[level]
            val dosage = if (continuous) {
                if (maxWork <= 0 || (warmup + maxWork + cooldown).toLong() !in band) return@mapNotNull null
                1 to maxWork
            } else {
                // Try several safe interval lengths without padding recovery or
                // exceeding the original caps for duration and repetition.
                (2..maxRounds).flatMap { rounds ->
                    (10..maxWork step 5).filter { work ->
                        (warmup + cooldown + rounds * work + (rounds - 1) * recovery).toLong() in band
                    }.map { work -> rounds to work }
                }.maxWithOrNull(compareBy<Pair<Int, Int>> { (rounds, work) -> rounds * work }
                    .thenBy { (_, work) -> work }) ?: return@mapNotNull null
            }
            val (rounds, work) = dosage
            val id = exercise.id
            val starter = CardioProgression.warmup(catalog, rules, profile) {
                it.gym == exercise.gym && (!avoidImpact || !it.impact) &&
                    (!onlyBody || it.equipmentKeys.isEmpty())
            } ?: return@mapNotNull null
            val steps = listOf(
                obj("kind" to "preparation", "id" to starter.id, "seconds" to warmup,
                    "label" to "Calentamiento progresivo, a ritmo suave · ${starter.name}"),
                obj("kind" to "exercise", "exerciseId" to id, "sets" to rounds,
                    "target" to work, "unit" to "sec", "restSeconds" to recovery),
                obj("kind" to "cooldown", "label" to "Reduce el ritmo de forma gradual", "seconds" to cooldown)
            )
            val item = obj("id" to id, "sets" to rounds, "target" to work, "unit" to "sec",
                "rest" to recovery, "unifiedPlanning" to true, "noAutoLoad" to true)
            val format = if (continuous) "continuo" else "intervalos"
            val routine = obj(
                "id" to "monarca-routine-" + ProfileSignature.stable("$format|$date|$duration|$level", id),
                "name" to if (continuous) "Cardio continuo · ${exercise.name}" else "Intervalos · ${exercise.name}",
                "description" to if (continuous)
                    "${work / 60} min a ritmo conversacional. Reduce el ritmo cuando lo necesites."
                else "$rounds tramos de $work s con $recovery s de recuperación. " +
                    "Empieza a un ritmo que puedas repetir y baja la intensidad si pierdes el control.",
                "category" to "Cardio", "focus3845" to "cardio", "level" to level,
                "mode3845" to mode, "gymOnly23" to exercise.gym, "gymRequirements23" to arr(exercise.gymRequirements),
                "impact" to if (exercise.impact) "Con saltos" else "Sin saltos",
                "availableMinutes" to duration, "unifiedPlanning" to true,
                "optionalBodyOnly" to onlyBody, "optionalImpactLimited" to avoidImpact,
                "cardioIntervals" to !continuous, "cardioContinuous" to continuous, "items" to arr(listOf(item)),
                "sourceSequence" to obj("steps" to arr(steps))
            )
            val exact=planner.steps(routine,profile).sumOf{it.i("seconds").toLong()}
            routine.takeIf{exact in band}
                ?.put("minutes",((exact+59)/60).toInt())
                ?.put("coordinatedSeconds",exact)
                ?.put("coordinatedTimeLimitedByDose",exact !in band)
        }.let { options -> options.filterNot { it.b("coordinatedTimeLimitedByDose") }.ifEmpty { options } }
}
