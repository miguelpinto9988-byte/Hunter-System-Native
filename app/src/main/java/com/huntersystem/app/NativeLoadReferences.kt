package com.huntersystem.app

import com.huntersystem.app.planning.*
import java.time.LocalDate
import org.json.JSONObject

// Additive metadata: old kg without an explicit context remains visible but is not evidence
// of either kg per dumbbell or kg on an identified piece of equipment.
internal enum class LoadContextUnit { DUMBBELL, GYM }
internal object NativeLoadReferences {
    private const val CONTEXT = "confirmedLoadContextV41"
    private const val LADDER = "confirmedLoadStepsV41"

    fun unit(exercise: Exercise): LoadContextUnit? = when {
        !exercise.recordsExternalLoad -> null
        exercise.equipment == "db" || "db" in exercise.equipmentKeys -> LoadContextUnit.DUMBBELL
        exercise.gym || exercise.equipment == "gym" -> LoadContextUnit.GYM
        else -> null
    }

    fun context(exercise: Exercise, equipmentLabel: String): String? = when (unit(exercise)) {
        LoadContextUnit.DUMBBELL -> "kg_por_mancuerna"
        LoadContextUnit.GYM -> normalize(equipmentLabel.trim().take(48))
            .replace(Regex("\\s+"), " ").takeIf { it.isNotBlank() }?.let { "kg_equipo:$it" }
        null -> null
    }

    fun declaredDumbbellWeights(profile: JSONObject): List<Double> {
        val values = profile.a("dumbbellWeightsKg")
        val raw = if (profile.has("dumbbellWeightsKg"))
            (0 until values.length()).map { values.optDouble(it) }
        else listOf(profile.n("load"))
        return raw.mapNotNull(ConfirmedLoadPolicy::kilos).distinct().map { it / 100.0 }
    }

    fun recordedEquipment(a: JSONObject): String? = a.s(CONTEXT)
        .takeIf { a.b("done") && it.startsWith("kg_equipo:") }?.substringAfter(':')

    fun recordedContext(a: JSONObject, exercise: Exercise, equipment: String): Boolean =
        a.b("done") && context(exercise, equipment)?.let { a.s(CONTEXT) == it } == true

    fun recordedStep(a: JSONObject): Double? = a.n(LADDER).takeIf { ConfirmedLoadPolicy.kilos(it) != null }

    fun rememberedEquipment(item: JSONObject): String =
        item.a("actual").objects().firstNotNullOfOrNull {
            if (it.b("done")) it.s(CONTEXT).takeIf { s -> s.startsWith("kg_equipo:") }
                ?.substringAfter(':') else null
        }.orEmpty()

    fun record(
        actual: JSONObject, exercise: Exercise, equipment: String?,
        nextAvailable: Double?
    ) {
        val ctx = equipment?.let { context(exercise, it) }
        val kg = ConfirmedLoadPolicy.kilos(actual.n("kg"))
        if (!actual.b("done")) return
        if (nextAvailable != null) require(ctx != null && kg != null &&
            ConfirmedLoadPolicy.kilos(nextAvailable) != null) {
            "Registra la carga utilizada y el equipo antes de indicar otro peso disponible"
        }
        if (ctx == null || kg == null) return
        actual.put(CONTEXT, ctx)
        val next = nextAvailable?.let(ConfirmedLoadPolicy::kilos) ?: return
        require(next > kg) { "El siguiente peso disponible debe superar la carga registrada" }
        // This is an inventory declaration only, never a performed load.
        actual.put(LADDER, next / 100.0)
    }

    fun review(
        logs: JSONObject, date: String, item: JSONObject, exercise: Exercise, equipment: String,
        effort: List<EffortObservation>, category: Category?, suppress: Boolean,
        declaredDumbbells: List<Double>? = null
    ): LoadReference = reviewDetailed(logs, date, item, exercise, equipment, effort, category,
        suppress, declaredDumbbells).reference

    fun reviewDetailed(
        logs: JSONObject, date: String, item: JSONObject, exercise: Exercise, equipment: String,
        effort: List<EffortObservation>, category: Category?, suppress: Boolean,
        declaredDumbbells: List<Double>? = null
    ): LoadReview {
        val ctx = context(exercise, equipment)
            ?: return LoadReview(LoadReference(null, null), LoadReason.NO_EQUIPMENT)
        val planDate = LocalDate.parse(date)
        val historical = mutableListOf<ConfirmedLoadDay>()
        val inventory = mutableListOf<Double>()
        var current: Double? = null
        var hasCurrent = false
        logs.entries().forEach { (day, value) ->
            val dayDate = runCatching { LocalDate.parse(day) }.getOrNull() ?: return@forEach
            if (dayDate > planDate) return@forEach
            val log = value as? JSONObject ?: return@forEach
            val matching = log.a("items").objects().filter {
                it.s("id") == exercise.id && !it.b("archived") &&
                    ExerciseUnitRevision.historicalUnit(it, exercise) == item.s("unit", exercise.unit)
            }
            val allSets = matching.flatMap { it.a("actual").objects() }
            val confirmed = allSets.filter { it.b("done") && it.s(CONTEXT) == ctx }
            if (dayDate == planDate) {
                hasCurrent = confirmed.isNotEmpty()
                if (!log.b("pain") && !log.b("interrupted") && !log.b("fatigue")) {
                    val distinct = confirmed.mapNotNull { ConfirmedLoadPolicy.kilos(it.n("kg")) }.distinct()
                    if (distinct.size == 1) current = distinct.single() / 100.0
                }
                return@forEach
            }
            if (matching.isEmpty()) return@forEach
            if (log.b("complete") && !log.b("pain") && !log.b("interrupted") && !log.b("fatigue")) {
                inventory += confirmed.map { it.n(LADDER) }
            }
            val slots = matching.flatMap { match ->
                val count = match.i("sets").coerceIn(0, 30)
                (0 until count).map { match.a("actual").optJSONObject(it) }
            }
            if (slots.isEmpty()) return@forEach
            // Still include incomplete and mismatched dates; they cannot count as evidence.
            val ratings = effort.filter { it.date == dayDate && it.category != null && it.category == category }
            historical += ConfirmedLoadDay(dayDate,
                slots.map { it?.takeIf { a -> a.b("done") && a.s(CONTEXT) == ctx }?.n("kg") },
                slots.map { it?.takeIf { a -> a.b("done") && a.s(CONTEXT) == ctx }?.n("value") },
                ratings.filter { it.completed || it.rpe >= 8 }.maxOfOrNull { it.rpe },
                !log.b("complete") || log.b("fatigue") || log.b("pain") || log.b("interrupted") ||
                    ratings.any { it.interrupted } ||
                    matching.any { it.b("interrupted") || it.s("progressStatus") == "SKIPPED" })
        }
        val upper = listOf(exercise.raw.a("repRange19").optDouble(1),
            exercise.raw.o("doseCap46").n("target")).filter { it.isFinite() && it > 0 }.minOrNull()
        val available = if (unit(exercise) == LoadContextUnit.DUMBBELL && declaredDumbbells != null)
            declaredDumbbells else inventory
        val review = ConfirmedLoadPolicy.review(planDate, historical, available, upper,
            suppress || item.b("noAutoLoad") || item.s("unit", exercise.unit) == "sec")
        if (!hasCurrent) return review
        val ref = review.reference
        val currentReference = LoadReference(current,
            ref.candidateKg.takeIf { current != null && current == ref.rememberedKg })
        val todayEvidence = logs.optJSONObject(date)?.a("items")?.objects().orEmpty()
            .filter { it.s("id") == exercise.id && !it.b("archived") &&
                    ExerciseUnitRevision.historicalUnit(it, exercise) == item.s("unit", exercise.unit) }
            .flatMap { it.a("actual").objects() }
            .filter { it.b("done") && it.s(CONTEXT) == ctx }
        val evidence = ConfirmedLoadDay(planDate, todayEvidence.map { it.n("kg") },
            todayEvidence.map { it.n("value") }, null, false)
        return if (currentReference == ref && ref.candidateKg != null) review.copy(
            evidence = listOf(evidence) + review.evidence)
        else review.copy(reference = currentReference, reason = LoadReason.CURRENT_SESSION,
            evidence = listOf(evidence) + review.evidence)
    }
}
