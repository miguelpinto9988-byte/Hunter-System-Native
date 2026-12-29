package com.huntersystem.app

import com.huntersystem.app.planning.ConfirmedLoadPolicy
import java.time.LocalDate
import org.json.JSONObject

/** Equipment explicitly available today; never write this choice to the user's profile. */
private val routineSessionEquipmentFields = listOf(
    "equipment", "bodyAvailable", "dumbbellsAvailable", "dumbbellWeightsKg",
    "gymEquipment23", "materials46", "bench", "step"
)
private const val ROUTINE_SESSION_EQUIPMENT = "routineSessionEquipmentV1"

internal fun sessionRoutineProfile(
    base: JSONObject, mode: String, equipment: String,
    gymEquipment: List<String> = emptyList(), dumbbellWeights: List<Double> = emptyList()
): JSONObject {
    val p = base.copyJson()
    val choice = if (mode == "gym") "gym" else equipment
    val weights = dumbbellWeights.mapNotNull(ConfirmedLoadPolicy::kilos).distinct().map { it / 100.0 }
    when (choice) {
        "body" -> {
            // Bodyweight only intentionally excludes additional equipment.
            p.put("equipment", "body").put("bodyAvailable", true)
                .put("dumbbellsAvailable", false).put("dumbbellWeightsKg", arr(emptyList<Double>()))
                .put("gymEquipment23", arr(emptyList<String>()))
                .put("bench", false).put("step", false)
                .put("materials46", arr(base.a("materials46").strings().filter { it == "space" }))
        }
        "db" -> {
            p.put("equipment", "db").put("bodyAvailable", true)
                .put("dumbbellsAvailable", true).put("dumbbellWeightsKg", arr(weights))
                .put("gymEquipment23", arr(emptyList<String>()))
                .put("bench", false).put("step", false)
                .put("materials46", arr(base.a("materials46").strings().filter { it == "space" }))
        }
        "gym" -> {
            // Only actual machines the user selected or previously declared.
            val known = gymOptions.map { it.first }.toSet()
            val explicit = gymEquipment.distinct().filter { it in known }
            p.put("equipment", "gym").put("gymEquipment23", arr(explicit))
                .put("bench", "bench" in explicit)
                .put("step", false)
                .put("materials46", arr(base.a("materials46").strings().filter { it == "space" || it in explicit }))
                .put("dumbbellsAvailable", weights.isNotEmpty())
                .put("dumbbellWeightsKg", arr(weights))
        }
    }
    return p
}

/** Snapshot contains only inventory, never health, technical limits or injury information. */
internal fun stampRoutineSessionEquipment(routine: JSONObject, profile: JSONObject): JSONObject =
    routine.copyJson().put(ROUTINE_SESSION_EQUIPMENT, JSONObject().apply {
        for (key in routineSessionEquipmentFields) if (profile.has(key)) put(key, profile.opt(key))
    })

/** Restore the explicit, per-routine inventory against CURRENT safety restrictions. */
internal fun routineExecutionProfile(base: JSONObject, routine: JSONObject): JSONObject {
    val inventory = routine.optJSONObject(ROUTINE_SESSION_EQUIPMENT) ?: return base
    if (inventory.s("equipment") !in setOf("body", "db", "gym")) return base
    return base.copyJson().apply {
        for (key in routineSessionEquipmentFields) if (inventory.has(key)) put(key, inventory.opt(key))
    }
}

/** A preview only: the real award still runs exactly once in the actual optional completion flow. */
internal fun optionalRoutineRewardPreview(s: NativeStore, routine: JSONObject): Int? {
    val date = LocalDate.now()
    val id = routine.s("id")
    if (id.isBlank() || OptionalRoutineExecution.finished(s, date, routine)) return null
    if (MonarchProgressRepository(s).optionalRoutineBlockers(routine).isNotEmpty()) return null
    val primary = routine.a("items").objects().count(::isRankXpPrimary)
    if (primary == 0) return null
    val key = "optional:$date:$id"
    val ledger = s.state.o("hunterXpV1")
    if (ledger.o("awards").has(key) ||
        ledger.o("legacyRoutineCompletions").s(date.toString()) == id ||
        s.state.o("monarcaPlanningV2").o("routineCompletions").s(date.toString()) == id) return null
    return (RankXp.reward(s.hunterXp(), routine.i("level"), primary) -
        ledger.o("legacyOpenCredits").i(key)).coerceAtLeast(0)
}
