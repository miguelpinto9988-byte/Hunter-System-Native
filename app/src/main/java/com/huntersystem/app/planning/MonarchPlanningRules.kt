package com.huntersystem.app.planning

import java.security.MessageDigest
import java.text.Normalizer
import java.time.LocalDate
import java.time.temporal.ChronoUnit
import kotlin.math.min
import kotlin.math.roundToInt

/** Núcleo local: ninguna regla crea contenido de catálogo ni modifica registros por consultar. */
enum class Category(val code: String) {
    UPPER("tren_superior"), CENTRAL("tren_central"), LOWER("tren_inferior"),
    MOBILITY("movilidad"), CARDIO("cardio")
}
object CategoryMapper {
    val codes = Category.values().map { it.code }
    fun normalize(value: String): Category? {
        val code = when (value.lowercase().trim()) {
            "upper", "tren_superior" -> "tren_superior"
            "core", "tronco", "integrado", "tren_central" -> "tren_central"
            "lower", "piernas", "tren_inferior" -> "tren_inferior"
            "mobility", "coordinacion", "movilidad" -> "movilidad"
            "cardio" -> "cardio"
            else -> value.lowercase().trim()
        }
        return Category.values().firstOrNull { it.code == code }
    }
    fun day(code: Int): Category? {
        require(code in 0..5) { "Índice de calendario inválido" }
        return Category.values().getOrNull(code) // 5 = descanso, sin categoría
    }
}
enum class Experience { BEGINNER, INTERMEDIATE, ADVANCED }
enum class Intensity { LOW, MODERATE, HIGH, UNKNOWN }
enum class VolumeUnit { REPETITIONS, SECONDS }
enum class ParticipationStatus { PENDING, COMPLETED, SKIPPED }
enum class Adaptation { MAINTAIN, EQUIVALENT_VARIATION, REDUCE_TWO, RECOVER_ONE }
enum class TechnicalDecision { WAIT, MAINTAIN, SIMPLIFY, ADVANCE_PHASE, ROTATE_EQUIVALENT }
enum class VolumeDecision {
    NO_HISTORY, MAINTAIN, OPTIONAL_INCREASE, REDUCE, REVIEW_EXTRA_SET,
    GUIDED_REVIEW, RECOVERY_PRIORITY, PAUSED, OPTIONAL_MINIMUM_ADJUSTMENT
}
enum class RoutineLevel(val maxTechnical: Int) {
    BASIC(1), INTERMEDIATE(2), ADVANCED(3)
}

/** IDs de familia y tipo son externos; no se asignan movimientos concretos aquí. */
data class ActivityMetadata(
    val id: String, val category: Category, val familyId: String, val typeId: String,
    val technicalLevel: Int, val intensity: Intensity, val equipment: Set<String>,
    val modality: String, val requiresSupervision: Boolean, val automaticEligible: Boolean,
    val tags: Set<String> = emptySet(), val restrictionTags: Set<String> = emptySet(),
    val sport: String = "", val displayName: String = "", val workUnit: VolumeUnit? = null,
    val routineFamilyId: String = familyId
) {
    init {
        require(id.isNotBlank() && familyId.isNotBlank() && typeId.isNotBlank() && routineFamilyId.isNotBlank())
        require(technicalLevel in 0..5)
        require(equipment.none { it.isBlank() })
    }
}
interface ActivityRepositoryInterface {
    /** La revisión cambia cuando cambia cualquier metadato de elegibilidad o relación. */
    val revision: String
    fun all(): List<ActivityMetadata>
    fun verified(): List<ActivityMetadata> = all().also(ActivityCatalogValidator::verify)
    fun signature(): String = ProfileSignature.source(all()) + ":" + revision
    fun byId(id: String): ActivityMetadata? = verified().firstOrNull { it.id == id }
    fun categories(): List<Category> = Category.values().toList()
    fun families(category: Category): List<String> =
        verified().filter { it.category == category }.map { it.familyId }.distinct().sorted()
    fun types(category: Category, familyId: String): List<String> =
        verified().filter { it.category == category && it.familyId == familyId }
            .map { it.typeId }.distinct().sorted()
    fun variants(category: Category, familyId: String? = null, typeId: String? = null): List<ActivityMetadata> =
        verified().filter { it.category == category &&
            (familyId == null || it.familyId == familyId) &&
            (typeId == null || it.typeId == typeId) }
    fun search(text: String, category: Category? = null): List<ActivityMetadata> {
        val words = planningText(text).split(Regex("\\s+")).filter(String::isNotBlank)
        return verified().filter { item ->
            val textFields = planningText((item.tags + setOf(
                item.id, item.typeId, item.familyId, item.sport, item.modality, item.displayName
            )).joinToString(" "))
            (category == null || category == item.category) && words.all { it in textFields }
        }.sortedBy { it.id }
    }

    fun compatible(profile: TrainingProfile, category: Category, maxLevel: Int = 3): List<ActivityMetadata> =
        variants(category).filter { EligibilityPolicy.compatible(it, profile, maxLevel) }

}
object ActivityCatalogValidator {
    fun verify(rows: List<ActivityMetadata>) {
        require(rows.map { it.id }.distinct().size == rows.size) { "IDs de variante duplicados" }
        require(rows.all { it.familyId.isNotBlank() && it.typeId.isNotBlank() })
        require(rows.groupBy { it.typeId }.values.all { items ->
            items.map { it.category to it.familyId }.distinct().size == 1
        }) { "Tipo vinculado a categorías o familias incompatibles" }
        require(rows.groupBy { it.familyId }.values.all { items ->
            items.map { it.category }.distinct().size == 1
        }) { "Familia vinculada a más de una categoría" }
    }
}

data class TrainingProfile(
    val experience: Experience,
    val experienceStart: LocalDate,
    val weekly: List<Int>, // lunes a domingo, 5 = descanso
    val equipment: Set<String> = emptySet(),
    val restrictions: Set<String> = emptySet(),
    val lowIntensityOnly: Boolean = false,
    val dailyLimit: Int = 3,
    val minutes: Int = 20,
    val customGoal: String = "",
    val primaryGoal: String = "",
    val mode: String = "misiones",
    val restSeconds: Int = 60,
    val rounds: Boolean = false
) {
    init {
        require(weekly.size == 7 && weekly.all { it in 0..5 })
        require(dailyLimit in 1..(if(mode=="rutinas")AutomaticTimedCount.MAX else 7))
        require(minutes > 0)
        require(equipment.none { it.isBlank() })
    }
    fun category(date: LocalDate): Category? = CategoryMapper.day(weekly[date.dayOfWeek.value - 1])
}
object EligibilityPolicy {
    fun reason(item: ActivityMetadata, profile: TrainingProfile, maxLevel: Int = 3): String? = when {
        !item.automaticEligible -> "No elegible automáticamente"
        item.requiresSupervision -> "Requiere supervisión"
        item.technicalLevel == 0 || item.technicalLevel >
            min(if (profile.experience == Experience.BEGINNER) 2 else 3, maxLevel) ->
            "Complejidad técnica no permitida"
        item.intensity == Intensity.HIGH || item.intensity == Intensity.UNKNOWN ->
            "Intensidad fuera del filtro conservador"
        profile.lowIntensityOnly && item.intensity != Intensity.LOW -> "Preferencia de intensidad baja"
        !profile.equipment.containsAll(item.equipment) -> "Equipamiento no declarado"
        item.restrictionTags.any { it in profile.restrictions } -> "Restricción del perfil"
        else -> null
    }
    fun compatible(item: ActivityMetadata, profile: TrainingProfile, maxLevel: Int = 3): Boolean =
        reason(item, profile, maxLevel) == null
}
data class GoalInterpretation(val text: String, val tags: Set<String>, val recognized: Boolean)
private fun planningText(value: String): String =
    Normalizer.normalize(value.lowercase(java.util.Locale.ROOT), Normalizer.Form.NFD)
        .replace(Regex("\\p{M}+"), "")

object PersonalGoalInterpreter {
    private val dictionary = linkedMapOf(
        "caminar" to listOf("caminar", "caminata", "andar"),
        "bicicleta" to listOf("bicicleta", "ciclismo", "pedalear"),
        "carrera" to listOf("correr", "carrera", "trotar"),
        "danza" to listOf("danza", "bailar", "baile"),
        "equilibrio" to listOf("equilibrio", "balance"),
        "movilidad" to listOf("movilidad", "movilizar"),
        "flexibilidad" to listOf("flexibilidad", "estirar"),
        "postura" to listOf("postura", "postural"),
        "fuerza_funcional" to listOf("fuerza funcional", "fortalecer", "fuerza"),
        "coordinacion" to listOf("coordinacion", "coordinar"),
        "resistencia" to listOf("resistencia", "aguante")
    )
    private val boundary = Regex("[.;,!?]|\\bpero\\b|\\baunque\\b|\\bsino\\b")
    private val denied = Regex("\\b(no|ni|evitar|evito|sin interes en|sin ganas de)\\b")
    private val patterns = dictionary.mapValues { (_, words) ->
        Regex("\\b(?:" + words.joinToString("|") { Regex.escape(it) } + ")\\b")
    }
    fun affinity(value: String): Set<String> {
        val normalized = planningText(value).replace('_', ' ').replace('-', ' ')
        return patterns.filterValues { it.containsMatchIn(normalized) }.keys
    }
    private fun positiveParts(text: String) = planningText(text).split(boundary).joinToString(" ") { part ->
        denied.find(part)?.let { part.substring(0, it.range.first) } ?: part
    }
    fun interpret(text: String): GoalInterpretation {
        val tags = affinity(positiveParts(text))
        return GoalInterpretation(text, tags, tags.isNotEmpty())
    }
    internal fun forAssignment(text: String): GoalInterpretation {
        val positive = positiveParts(text)
        val tags = affinity(positive).toMutableSet()
        if (Regex("\\b(empuje|empujes|pecho|flexiones)\\b").containsMatchIn(positive)) tags += "empuje"
        if (Regex("\\b(traccion|jalon|jalones|espalda)\\b").containsMatchIn(positive)) tags += "traccion"
        return GoalInterpretation(text, tags, tags.isNotEmpty())
    }
}
object ProfileSignature {
    private const val hex = "0123456789abcdef"
    private fun hash(text: String): String {
        val bytes = MessageDigest.getInstance("SHA-256").digest(text.toByteArray(Charsets.UTF_8))
        return buildString(bytes.size * 2) {
            for (byte in bytes) {
                val value = byte.toInt() and 0xff
                append(hex[value ushr 4])
                append(hex[value and 0x0f])
            }
        }
    }
    fun of(profile: TrainingProfile): String = hash(listOf(
        profile.experience.name, profile.experienceStart.toString(),
        profile.weekly.joinToString(","), profile.equipment.sorted().joinToString(","),
        profile.restrictions.sorted().joinToString(","), profile.lowIntensityOnly.toString(),
        profile.dailyLimit.toString(), profile.minutes.toString(),
        PersonalGoalInterpreter.interpret(profile.customGoal).tags.sorted().joinToString(","),
        profile.primaryGoal, profile.mode, profile.restSeconds.toString(), profile.rounds.toString()
    ).joinToString("\u001f"))
    fun source(rows: List<ActivityMetadata>): String = hash(rows.sortedBy { it.id }.joinToString("\u001f") {
        listOf(it.id, it.category.code, it.familyId, it.routineFamilyId, it.typeId, it.technicalLevel,
            it.intensity, it.equipment.sorted(), it.modality, it.requiresSupervision,
            it.automaticEligible, it.tags.sorted(), it.restrictionTags.sorted(), it.sport, it.workUnit).joinToString("|")
    })
    fun stable(seed: String, id: String): String = hash(seed + "|" + id)
}
data class Participation(
    val date: LocalDate, val variantId: String, val category: Category,
    val status: ParticipationStatus, val notes: String = "", val interrupted: Boolean = false
)
data class SessionInterruption(val date: LocalDate, val category: Category)

private fun List<SessionInterruption>.hasRecent(date: LocalDate, category: Category): Boolean =
    any { it.category == category && it.date < date && !it.date.isBefore(date.minusDays(7)) }

data class EffortObservation(
    val date: LocalDate, val category: Category?, val rpe: Int, val completed: Boolean,
    val interrupted: Boolean = false
) {
    init { require(rpe in 1..10) }
}
data class ProgressSummary(val planned: Int, val completed: Int, val skipped: Int, val pending: Int) {
    val evaluated: Int get() = completed + skipped
    val percent: Int? get() = if (evaluated == 0) null
        else (100.0 * completed / evaluated).roundToInt()
    val label: String get() = percent?.toString()?.plus("%") ?: "Sin datos suficientes"
    companion object {
        fun calculate(records: List<Participation>): ProgressSummary =
            ProgressSummary(records.size, records.count { it.status == ParticipationStatus.COMPLETED },
                records.count { it.status == ParticipationStatus.SKIPPED },
                records.count { it.status == ParticipationStatus.PENDING })
    }
}
object CategoryEffortPolicy {
    fun latest(history: List<EffortObservation>, date: LocalDate, category: Category): EffortObservation? =
        history.filter { it.category == category && it.date < date &&
            !it.date.isBefore(date.minusDays(21)) && (it.completed || it.interrupted || it.rpe >= 8) }
            .maxWithOrNull(compareBy<EffortObservation> { it.date }.thenBy { it.rpe })
    fun decide(history: List<EffortObservation>, date: LocalDate, category: Category,
               interruptions: List<SessionInterruption> = emptyList()): Adaptation {
        if (interruptions.hasRecent(date, category)) return Adaptation.RECOVER_ONE
        val last = latest(history, date, category) ?: return Adaptation.MAINTAIN
        val recent = history.filter { it.category == category && it.date < date &&
            !it.date.isBefore(date.minusDays(7)) }
        // Señales de recuperación recientes prevalecen sobre una valoración
        // baja posterior; las valoraciones de otras categorías no intervienen.
        return when {
            recent.any { it.interrupted || it.rpe >= 9 } -> Adaptation.RECOVER_ONE
            recent.any { it.rpe == 8 } -> Adaptation.REDUCE_TWO
            last.interrupted || last.rpe >= 9 -> Adaptation.RECOVER_ONE
            last.rpe == 8 -> Adaptation.REDUCE_TWO
            last.completed && last.rpe in 1..3 -> Adaptation.EQUIVALENT_VARIATION
            else -> Adaptation.MAINTAIN
        }
    }
}
enum class WeeklyDecision { WAIT, INSUFFICIENT, MAINTAIN, EQUIVALENT_VARIATION, RECOVERY }
object WeeklyCategoryChallengePolicy {
    fun review(history: List<EffortObservation>, date: LocalDate, category: Category,
               interruptions: List<SessionInterruption> = emptyList()): WeeklyDecision {
        if (interruptions.hasRecent(date, category)) return WeeklyDecision.RECOVERY
        val recent = history.filter { it.category == category && it.date < date &&
            !it.date.isBefore(date.minusDays(7)) }
        // La recuperación tiene prioridad incluso antes del primer hito semanal.
        if (recent.any { it.rpe >= 8 || it.interrupted }) return WeeklyDecision.RECOVERY
        val first = history.filter { it.category == category && it.date < date }.minOfOrNull { it.date }
            ?: return WeeklyDecision.WAIT
        if (ChronoUnit.DAYS.between(first, date) < 7) return WeeklyDecision.WAIT
        val completedLowDays = recent.filter { it.completed && !it.interrupted && it.rpe in 1..3 }
            .map { it.date }.distinct()
        if (completedLowDays.size >= 2) return WeeklyDecision.EQUIVALENT_VARIATION
        if (recent.filter { it.completed && !it.interrupted }.map { it.date }.distinct().size < 2) return WeeklyDecision.INSUFFICIENT
        return WeeklyDecision.MAINTAIN
    }
}
data class TechnicalPhase(val phase: Int = 0, val lastChange: LocalDate? = null) {
    init { require(phase in 0..2) }
}
data class TechnicalCheckpoint(val decision: TechnicalDecision, val phase: TechnicalPhase, val day: Long)
/** Independent 28-day blocks anchored to the current experience level. */
internal object TechnicalReviewCalendar {
    data class Window(val cycleStart: LocalDate, val milestone: Int) {
        val startsAt: LocalDate get() = cycleStart.plusDays(milestone.toLong())
        fun contains(date: LocalDate): Boolean =
            !date.isBefore(startsAt) && date.isBefore(startsAt.plusDays(7))
    }

    fun window(date: LocalDate, since: LocalDate): Window? {
        val elapsed = ChronoUnit.DAYS.between(since, date)
        if (elapsed < 0L) return null
        val withinCycle = (elapsed % 28L).toInt()
        val milestone = withinCycle / 7 * 7
        if (milestone == 0) return null
        return Window(since.plusDays(elapsed - withinCycle), milestone)
    }
}

object TechnicalCheckpointPolicy {
    fun review(profile: TrainingProfile, category: Category, date: LocalDate,
               history: List<EffortObservation>, state: TechnicalPhase,
               interruptions: List<SessionInterruption> = emptyList()): TechnicalCheckpoint {
        val day = ChronoUnit.DAYS.between(profile.experienceStart, date)
        val milestone = listOf(7L, 14L, 21L).lastOrNull { day in it until (it + 7) }
            ?: return TechnicalCheckpoint(TechnicalDecision.WAIT, state, day)
        if (state.lastChange?.let { !it.isBefore(profile.experienceStart.plusDays(milestone)) } == true)
            return TechnicalCheckpoint(TechnicalDecision.MAINTAIN, state, day)
        val weekly = WeeklyCategoryChallengePolicy.review(history, date, category, interruptions)
        if (weekly == WeeklyDecision.RECOVERY || CategoryEffortPolicy.decide(history, date, category, interruptions) in
            setOf(Adaptation.RECOVER_ONE, Adaptation.REDUCE_TWO)) return TechnicalCheckpoint(TechnicalDecision.SIMPLIFY, state, day)
        if (weekly != WeeklyDecision.EQUIVALENT_VARIATION)
            return TechnicalCheckpoint(TechnicalDecision.MAINTAIN, state, day)
        if (state.phase >= 2 || profile.experience == Experience.BEGINNER)
            return TechnicalCheckpoint(TechnicalDecision.ROTATE_EQUIVALENT, state, day)
        if (state.lastChange != null && ChronoUnit.DAYS.between(state.lastChange, date) < 7)
            return TechnicalCheckpoint(TechnicalDecision.MAINTAIN, state, day)
        return TechnicalCheckpoint(TechnicalDecision.ADVANCE_PHASE,
            TechnicalPhase(state.phase + 1, date), day)
    }
}
object MissionDifficultyMixPolicy {
    fun levelThreeTarget(experience: Experience, phase: Int): Int = when (experience) {
        Experience.BEGINNER -> 0
        Experience.INTERMEDIATE -> listOf(25, 40, 60)[phase.coerceIn(0, 2)]
        Experience.ADVANCED -> listOf(33, 55, 75)[phase.coerceIn(0, 2)]
    }
}
data class DailyMission(
    val date: LocalDate, val category: Category?, val profileHash: String,
    val catalogHash: String, val ids: List<String>, val explanation: String,
    val equivalentFrom: Map<String, String> = emptyMap()
)
object DeterministicSelection {
    internal fun goalScore(item: ActivityMetadata, primaryGoal: String, writtenTags: Set<String>): Int {
        val primary = when (primaryGoal) {
            "strength", "muscle" -> when {
                item.category !in setOf(Category.UPPER, Category.CENTRAL, Category.LOWER) -> 0
                item.workUnit == VolumeUnit.REPETITIONS && "role:primary" in item.tags -> 42
                item.workUnit == VolumeUnit.REPETITIONS && "role:accessory" in item.tags -> 28
                else -> 0
            }
            "endurance" -> if (item.category == Category.CARDIO && "role:conditioning" in item.tags &&
                item.workUnit == VolumeUnit.SECONDS) 42 else 0
            "mobility" -> if (item.category == Category.MOBILITY && "role:mobility" in item.tags &&
                item.tags.any { it in setOf("movilidad", "flexibilidad", "equilibrio") }) 38 else 0
            "habit" -> if (item.intensity == Intensity.LOW && item.technicalLevel == 1) 26 else 0
            else -> 0
        }
        if (writtenTags.none { it == "empuje" || it == "traccion" })
            return primary + if (item.tags.any { it in writtenTags }) 55 else 0
        val movementTags = item.tags.mapTo(mutableSetOf()) { planningText(it) }
        movementTags += planningText(item.typeId.substringAfterLast('/'))
        val emphasis = ("empuje" in writtenTags && movementTags.any {
            it.startsWith("push") || it.startsWith("empuje") || it.startsWith("press") || it.startsWith("flexion")
        }) || ("traccion" in writtenTags && movementTags.any {
            it.startsWith("pull") || it.startsWith("traccion") || it.startsWith("remo") || it.startsWith("jalon")
        })
        return primary + (if (item.tags.any { it in writtenTags }) 55 else 0) + (if (emphasis) 70 else 0)
    }

    fun rankScore(item: ActivityMetadata, selected: List<ActivityMetadata>,
                  seed: String, baseLevel: Int, priority: Double,
                  primaryGoal: String = "", writtenTags: Set<String> = emptySet()): Double {
        val rotation = (seed + "|" + selected.size + "|" + item.id).hashCode()
        // Mix the string hash before using it so adjacent catalog IDs get different weights.
        val mixed = (rotation xor (rotation ushr 16)) * 0x45d9f3b
        val variety = Math.floorMod(mixed xor (mixed ushr 16), 25)
        val sportPenalty = if (item.sport.isBlank()) 0 else selected.count { it.sport == item.sport } * 14
        val patternPenalty = selected.count { it.typeId.substringAfterLast('/') ==
            item.typeId.substringAfterLast('/') } * 18
        // Variants remain individual candidates. Prefer another family when
        // comparable choices exist, and allow repeats when the pool is limited.
        val familyPenalty = selected.count { it.familyId == item.familyId } * 40
        return priority + goalScore(item, primaryGoal, writtenTags) + variety - sportPenalty - patternPenalty - familyPenalty -
            (baseLevel - item.technicalLevel).coerceAtLeast(0) * 12
    }

    fun select(rows: List<ActivityMetadata>, count: Int, seed: String,
               goalTags: Set<String>, experience: Experience, phase: Int,
               historicalPriority: Map<String, Int> = emptyMap(),
               baseLevel: Int = experience.ordinal + 1,
               stretchSlots: Int = if (phase > 0) 1 else 0,
               primaryGoal: String = "",
               selectionKey:(ActivityMetadata)->String = { it.id }): List<ActivityMetadata> {
        val selected = mutableListOf<ActivityMetadata>()
        val usedFamilies = mutableSetOf<String>()
        var stretches = 0
        while (selected.size < count) {
            val next = rows.asSequence().filter {
                selectionKey(it) !in usedFamilies &&
                    (it.technicalLevel <= baseLevel ||
                        it.technicalLevel == baseLevel + 1 && selected.isNotEmpty() && stretches < stretchSlots)
            }.maxWithOrNull(compareBy<ActivityMetadata> {
                val priority = (historicalPriority[it.id] ?: 0) +
                    (if (it.technicalLevel > baseLevel && selected.isNotEmpty()) 12 else 0)
                rankScore(it, selected, seed, baseLevel, priority.toDouble(), primaryGoal, goalTags)
            }.thenBy { it.id }) ?: break
            selected += next
            usedFamilies += selectionKey(next)
            if (next.technicalLevel > baseLevel) stretches++
        }
        return selected
    }
}
object DailyMissionPlanner {
    fun plan(date: LocalDate, profile: TrainingProfile, repository: ActivityRepositoryInterface,
             efforts: List<EffortObservation>, phases: Map<Category, TechnicalPhase> = emptyMap(),
             pinned: DailyMission? = null,
             historicalPriority: Map<String, Int> = emptyMap(),
             recentWeekIds: Set<String> = emptySet(),
             variation: String = "", participation: List<Participation> = emptyList(),
             interruptions: List<SessionInterruption> = emptyList(),
             allowFlexibleMix: Boolean = false): DailyMission {
        val category = profile.category(date)
        val profileHash = ProfileSignature.of(profile)
        if (category == null)
            return DailyMission(date, null, profileHash, "rest", emptyList(), "Descanso programado.")
        val maxInitial = if (profile.experience == Experience.BEGINNER) 2 else 3
        val rows = repository.verified()
        val catalogHash = repository.signature()
        val byId = rows.associateBy(ActivityMetadata::id)
        val previous = pinned?.takeIf {
            it.date == date && it.category == category && it.profileHash == profileHash &&
                (it.catalogHash == catalogHash || it.ids.isNotEmpty()) &&
                it.ids.size <= profile.dailyLimit && it.ids.distinct().size == it.ids.size &&
                it.ids.all { id -> byId[id]?.let { a ->
                    category == a.category && EligibilityPolicy.compatible(a, profile, maxInitial)
                } == true }
        }
        if (previous != null) return previous.copy(catalogHash = catalogHash)
        val adaptation = CategoryEffortPolicy.decide(efforts, date, category, interruptions)
        val limit = when (adaptation) {
            Adaptation.REDUCE_TWO -> min(profile.dailyLimit, 2)
            Adaptation.RECOVER_ONE -> 1
            else -> profile.dailyLimit
        }
        val maxLevel = when (adaptation) {
            Adaptation.RECOVER_ONE -> 1
            Adaptation.REDUCE_TWO -> 2
            else -> maxInitial
        }
        val candidates = rows.filter { it.category == category &&
            EligibilityPolicy.compatible(it, profile, maxLevel) &&
            (adaptation != Adaptation.RECOVER_ONE || it.intensity == Intensity.LOW) }
        val goal = PersonalGoalInterpreter.forAssignment(profile.customGoal)
        val weekly = WeeklyCategoryChallengePolicy.review(efforts, date, category, interruptions)
        val phase = phases[category]?.phase ?: 0
        val priority = candidates.associate {
            it.id to ((historicalPriority[it.id] ?: 0) - if (it.id in recentWeekIds) 250 else 0)
        }
        val seed = profileHash + catalogHash + date + category.code + variation + phase
        val levelThreeSlots = (limit * MissionDifficultyMixPolicy.levelThreeTarget(profile.experience, phase)
            / 100.0).roundToInt().coerceAtMost(limit)
        val selected = selectMissionMix(candidates, limit, levelThreeSlots, maxLevel, seed, goal.tags, profile.primaryGoal, priority,
            preferSimple = adaptation == Adaptation.REDUCE_TWO,
            preferSecondLevel = profile.experience == Experience.ADVANCED &&
                (adaptation == Adaptation.MAINTAIN || adaptation == Adaptation.EQUIVALENT_VARIATION),
            flexibleMix = allowFlexibleMix && profile.experience == Experience.ADVANCED && !profile.lowIntensityOnly &&
                maxLevel >= 3 && adaptation in setOf(Adaptation.MAINTAIN, Adaptation.EQUIVALENT_VARIATION),
            selectionKey={if(profile.mode=="rutinas")it.routineFamilyId else it.id},
            allowRepeatedFamilies=profile.mode!="rutinas")
        val final = if (adaptation == Adaptation.EQUIVALENT_VARIATION &&
            weekly == WeeklyDecision.EQUIVALENT_VARIATION)
            rotateEquivalent(selected, candidates, participation, efforts, date, category, seed)
        else selected
        val explanation = when {
            selected.isEmpty() -> "No existen alternativas compatibles con el perfil y las restricciones."
            adaptation == Adaptation.RECOVER_ONE -> "Esfuerzo alto o interrupción reciente. Recuperación y máximo una alternativa sencilla."
            adaptation == Adaptation.REDUCE_TWO -> "Esfuerzo reciente 8: máximo dos alternativas de baja complejidad."
            final != selected ->
                "Se eligió una variante del mismo tipo y nivel tras dos sesiones completadas con esfuerzo bajo."
            final.any { DeterministicSelection.goalScore(it, profile.primaryGoal, emptySet()) > 0 } ->
                "Se priorizaron ejercicios compatibles con el objetivo principal del perfil."
            goal.recognized -> "Selección compatible priorizada por objetivo escrito reconocido."
            else -> "Selección conservadora; sin evidencia suficiente para aumentar exigencia."
        }
        val equivalentFrom = final.zip(selected).filter { (variant, original) -> variant.id != original.id }
            .associate { (variant, original) -> variant.id to original.id }
        return DailyMission(date, category, profileHash, catalogHash, final.map { it.id }, explanation, equivalentFrom)
    }
    private fun selectMissionMix(
        rows: List<ActivityMetadata>, limit: Int, levelThreeSlots: Int, maxLevel: Int,
        seed: String, tags: Set<String>, primaryGoal: String, priority: Map<String, Int>, preferSimple: Boolean,
        preferSecondLevel: Boolean, flexibleMix: Boolean, selectionKey:(ActivityMetadata)->String,
        allowRepeatedFamilies:Boolean
    ): List<ActivityMetadata> {
        val selected = mutableListOf<ActivityMetadata>()
        var technical = 0
        repeat(limit) {
            val preferThree = levelThreeSlots - technical >= limit - selected.size
            // In routine mode the family key prevents tempo variants from
            // taking separate slots. Mission mode can still use alternatives.
            val available = rows.filter { row ->
                selected.none { it.id == row.id } &&
                    (flexibleMix || row.technicalLevel < 3 || technical < levelThreeSlots)
            }
            val unused = available.filter { row -> selected.none { selectionKey(it)==selectionKey(row) } }
            val next = (if(allowRepeatedFamilies)unused.ifEmpty{available}else unused)
                .maxWithOrNull(compareBy<ActivityMetadata> { item ->
                val desired = if ((item.technicalLevel == 3) == preferThree) 180 else 0
                val simple = if (!preferSimple) 0 else
                    (if (item.technicalLevel == 1) 200 else 0) + (if (item.intensity == Intensity.LOW) 100 else 0)
                val advancedPreference = if (preferSecondLevel && item.technicalLevel == 1) -400 else 0
                DeterministicSelection.rankScore(item, selected, seed, min(2, maxLevel),
                    ((priority[item.id] ?: 0) + desired + simple + advancedPreference).toDouble(), primaryGoal, tags)
            }.thenBy { it.id }) ?: return selected
            selected += next
            if (next.technicalLevel == 3) technical++
        }
        return selected
    }

    private fun rotateEquivalent(
        selected: List<ActivityMetadata>, rows: List<ActivityMetadata>, participation: List<Participation>,
        efforts: List<EffortObservation>, date: LocalDate, category: Category, seed: String
    ): List<ActivityMetadata> {
        val lowDays = efforts.filter { it.category == category && it.completed && !it.interrupted &&
            it.rpe in 1..3 && it.date < date && !it.date.isBefore(date.minusDays(7)) }
            .mapTo(mutableSetOf()) { it.date }
        val completed = participation.filter { it.category == category && it.date in lowDays &&
            it.status == ParticipationStatus.COMPLETED && !it.interrupted }.mapTo(mutableSetOf()) { it.variantId }
        val index = selected.indexOfFirst { it.id in completed }
        if (index < 0) return selected
        val original = selected[index]
        val selectedIds=selected.mapTo(mutableSetOf()){ it.id }
        val alternate = rows.asSequence().filter {
            it.id !in selectedIds && it.id !in completed && it.typeId == original.typeId &&
                it.technicalLevel == original.technicalLevel && it.workUnit == original.workUnit &&
                it.intensity.ordinal <= original.intensity.ordinal
        }.minByOrNull { ProfileSignature.stable(seed, it.id) } ?: return selected
        return selected.toMutableList().also { it[index] = alternate }
    }

}
data class RoutineRequest(val category: Category, val duration: Int, val level: RoutineLevel,
                          val date: LocalDate, val variation: String, val requestedCount: Int? = null) {
    init { require(duration in RoutineDurationPolicy.supported); require(requestedCount == null || requestedCount in 1..AutomaticTimedCount.MAX) }
}
data class RoutineProposal(val ids: List<String>, val duration: Int, val explanation: String)
object RoutineGenerator {
    fun generate(request: RoutineRequest, profile: TrainingProfile,
                 repository: ActivityRepositoryInterface, maxProposals: Int? = 6,
                 efforts: List<EffortObservation> = emptyList(),
                 interruptions: List<SessionInterruption> = emptyList(),
                 quality: ((RoutineProposal)->Long)? = null,
                 preferences: Map<String,Int> = emptyMap(),
                 recentCombinations: List<String> = emptyList(),
                 checkpoint: () -> Unit = {},
                 accept: (RoutineProposal) -> Boolean = { true }): List<RoutineProposal> {
        require(maxProposals==null || maxProposals>=0)
        val adaptation = CategoryEffortPolicy.decide(efforts, request.date, request.category, interruptions)
        val count = when {
            adaptation == Adaptation.RECOVER_ONE -> 1
            adaptation == Adaptation.REDUCE_TWO -> minOf(request.requestedCount ?: 2, 2)
            request.requestedCount != null -> request.requestedCount
            request.duration <= 15 -> 3
            request.duration <= 20 -> 4
            request.duration <= 30 -> 5
            else -> 6
        }
        val technicalLimit = min(request.level.maxTechnical, when (adaptation) {
            Adaptation.RECOVER_ONE -> 1
            Adaptation.REDUCE_TWO -> 2
            else -> if (profile.experience == Experience.BEGINNER) 2 else 3
        })
        val pool = repository.compatible(profile, request.category, technicalLimit).filter {
            adaptation != Adaptation.RECOVER_ONE || it.intensity == Intensity.LOW
        }
        val goal = PersonalGoalInterpreter.forAssignment(profile.customGoal).tags
        // A time adjustment does not randomize a fixed-count workout.
        val timeKey=if(quality!=null&&request.requestedCount!=null)"fixed" else request.duration.toString()
        val seed = "${request.date}|${request.category.code}|$timeKey|${request.level}|" +
            "${request.variation}|${ProfileSignature.of(profile)}"
        val familyById = pool.associate { it.id to it.routineFamilyId }
        fun familyKeys(ids: Iterable<String>) = ids.map { familyById[it] ?: it }.sorted()
        fun familySignature(ids: Iterable<String>) = RoutineVariety.signature(familyKeys(ids))
        val distinct = linkedMapOf<List<String>, RoutineProposal>()
        // If no full-length option fits, try smaller lists instead of returning no compatible routine.
        // Prefer the largest feasible list and bound the deterministic search at each size.
        val selectionKey:(ActivityMetadata)->String = { it.routineFamilyId }
        val byKey = pool.groupBy(selectionKey).toSortedMap()
        val compatibleCount = byKey.size
        val minimumCount = if (request.requestedCount == null) 1 else count
        val recent = RoutineVariety.recent(recentCombinations)
        val seen = recent.toSet()
        val penalties = RoutineVariety.penalties(recent)
        val noveltyPreferences = preferences.toMutableMap().apply {
            pool.forEach { row ->
                val penalty = penalties[row.routineFamilyId] ?: 0
                if (penalty > 0) put(row.id, (get(row.id) ?: 0) - penalty)
            }
        }
        // null retains every genuinely accepted proposal in the existing
        // bounded deterministic search (36 attempts per exercise count).
        val target = maxProposals?.let { if (quality == null) it else min(it * 2L,36L).toInt() }
        if (target == 0) return emptyList()
        for (size in min(count, compatibleCount) downTo minimumCount) {
            val tested = mutableSetOf<List<String>>()
            val explorer = RoutineVariety.explore(
                byKey.values.toList(), size, "$seed|explore|$size", 12).iterator()
            val exploredPreferences = noveltyPreferences.toMutableMap()
            var freshCount = 0
            fun select(rows: List<ActivityMetadata>, index: Int, priorities: Map<String, Int>) =
                DeterministicSelection.select(rows, size, "$seed|$index",
                    goal, profile.experience, 0, priorities, baseLevel = technicalLimit,
                    primaryGoal = profile.primaryGoal, selectionKey = selectionKey)
            fun consider(picked: List<ActivityMetadata>) {
                if (picked.size != size) return
                val ids = picked.map { it.id }
                val combination = familyKeys(ids)
                if (!tested.add(combination)) return
                val proposal = RoutineProposal(ids, request.duration, "Propuesta opcional con filtros técnicos y materiales.")
                if (accept(proposal)) {
                    distinct[combination] = proposal
                    ids.forEach { id -> exploredPreferences[id] = (exploredPreferences[id] ?: 0) - 12 }
                    if (familySignature(ids) !in seen) freshCount++
                }
            }
            for (index in 0 until 36) {
                checkpoint()
                if (target!=null && freshCount >= target) break
                // Keep the legacy ranked search, add bounded novelty and
                // sample distinct combinations after the eligibility filter.
                consider(when {
                    index % 3 == 0 -> select(pool, index, preferences)
                    index % 3 == 1 -> select(pool, index, exploredPreferences)
                    explorer.hasNext() -> select(explorer.next().flatten(), index, exploredPreferences)
                    else -> select(pool, index, exploredPreferences)
                })
            }
            // Novelty must not turn an existing feasible routine into a
            // false negative. If none fits, finish the original ranked search.
            if (recent.isNotEmpty() && distinct.isEmpty()) for (index in 0 until 36) {
                checkpoint()
                if (index % 3 == 0) continue
                consider(select(pool, index, preferences))
                if (target!=null && freshCount >= target) break
            }
            if (distinct.isNotEmpty()) break
        }
        // In all-discovered library mode, aging is order only: do not hide
        // genuine already-seen alternatives merely because fresh ones exist.
        val offers = if(maxProposals==null)distinct.values.toList().sortedBy{
            familySignature(it.ids) in seen
        } else RoutineVariety.preferFresh(distinct.values.toList(), recent) {
            familySignature(it.ids)
        }
        val ranked=quality?.let { offers.sortedByDescending(it) } ?: offers
        return maxProposals?.let {
            val families = pool.associate { row -> row.id to row.routineFamilyId }
            RoutineVariety.diversify(ranked, recent, { id -> families[id] ?: id }) { proposal ->
                RoutineVariety.signature(proposal.ids)
            }.take(it)
        }?:ranked
    }
}
data class MonarchPlan(val start: LocalDate, val accepted: Boolean, val days: List<DailyMission>)
object MonarchChallengePlanner {
    const val MAX_TECHNICAL = 2
    const val MAX_ACTIVITIES = 2

    fun propose(start: LocalDate, accepted: Boolean, profile: TrainingProfile,
                repository: ActivityRepositoryInterface, efforts: List<EffortObservation>,
                preferred: List<Category> = emptyList(),
                previousUsed: Set<String> = emptySet(),
                interruptions: List<SessionInterruption> = emptyList()): MonarchPlan {
        if (!accepted || profile.weekly.all { it == 5 }) return MonarchPlan(start, accepted, emptyList())
        val used = previousUsed.toMutableSet()
        val profileHash = ProfileSignature.of(profile)
        val sourceHash = repository.signature()
        val goal = PersonalGoalInterpreter.interpret(profile.customGoal).tags
        val days = (0L..4L).map { start.plusDays(it) }.map { day ->
            val category = profile.category(day)
            if (category == null) {
                DailyMission(day, null, profileHash, sourceHash, emptyList(), "Descanso programado.")
            } else {
                val adaptation = CategoryEffortPolicy.decide(efforts, start, category, interruptions)
                val recovery = adaptation == Adaptation.RECOVER_ONE
                val level = if (recovery) 1 else MAX_TECHNICAL
                val count = min(profile.dailyLimit, if (recovery) 1 else MAX_ACTIVITIES)
                val pool = repository.compatible(profile, category, level).filter {
                    !recovery || it.intensity == Intensity.LOW
                }
                val priorities = pool.associate { it.id to if (it.id in used) -120 else 0 }
                val selected = DeterministicSelection.select(pool, count,
                    "$start|$day|monarca", goal, profile.experience, 0, priorities,
                    baseLevel = level, primaryGoal = profile.primaryGoal).map { it.id }
                used.addAll(selected)
                val ids = if (category in preferred) selected.sortedBy {
                    ProfileSignature.stable("$start|encuentro", it)
                } else selected
                val explanation = when {
                    ids.isEmpty() -> "Sin alternativas compatibles para Monarca."
                    recovery -> "Monarca voluntario. Se prioriza la recuperación."
                    category in preferred -> "Monarca voluntario. Categoría de enfoque del encuentro."
                    else -> "Monarca voluntario. Alternativas compatibles con el calendario y el equipo."
                }
                DailyMission(day, category, profileHash, sourceHash, ids, explanation)
            }
        }
        return MonarchPlan(start, true, days)
    }
}
object EffortReviewEngine {
    data class Review(val cycleDay: Int, val previous: Int, val next: Int,
                      val observations: Int, val average: Double?, val explanation: String)
    fun review(start: LocalDate, date: LocalDate, history: List<EffortObservation>): Review {
        val elapsed = ChronoUnit.DAYS.between(start, date).coerceAtLeast(0).toInt()
        val cycleDay = (elapsed % 21) + 1
        val previous = (cycleDay / 7) * 7
        val next = if (previous == 21) 7 else previous + 7
        val from = date.minusDays(20).coerceAtLeast(start.plusDays((elapsed / 21 * 21).toLong()))
        val samples = history.filter {
            it.category == null && !it.date.isBefore(from) && !it.date.isAfter(date)
        }.distinctBy { it.date }
        val average = samples.map { it.rpe }.takeIf { it.isNotEmpty() }?.average()
        return Review(cycleDay, previous, next, samples.size, average,
            if (average == null) "Sin datos suficientes para determinar una tendencia."
            else "Media descriptiva de valoraciones reales; no aumenta automáticamente el entrenamiento.")
    }
}
