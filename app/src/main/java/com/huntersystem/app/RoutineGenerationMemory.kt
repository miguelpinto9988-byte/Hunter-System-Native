package com.huntersystem.app

import android.content.Context
import com.huntersystem.app.planning.ProfileSignature
import com.huntersystem.app.planning.RoutineVariety
import org.json.JSONArray
import org.json.JSONObject

internal fun generatedExerciseSignature(plan: JSONObject,
                                        familyOf: (String) -> String = { it }): String =
    RoutineVariety.signature(plan.a("items").objects().filterNot { it.b("cardioExtra") }
        .map { row -> row.s("id").let(familyOf) })

internal fun routineCatalogFamily(catalog: Catalog, id: String): String =
    catalog.byId[id]?.let { exercise ->
        catalog.classification(exercise.id)?.let { "${it.category.code}/${exercise.routineFamily}" }
    } ?: id

/** Local preview history only. No logs, XP, pinned plans, or progression data. */
internal object RoutineGenerationMemory {
    private const val PREFS = "hunter-coordinator-variety-v2"
    private const val STATE = "scopes"

    fun scope(profileKey: String, mode: String, category: String, level: Int, minutes: Int,
              count: Int?, impact: Boolean, body: Boolean, format: String): String =
        ProfileSignature.stable("routine-preview-v2-family", listOf(
            profileKey,mode,category,level,minutes,count ?: "auto",impact,body,format
        ).joinToString("|"))

    internal fun recent(raw: String?, scope: String): List<String> = runCatching {
        val rows = JSONArray(raw ?: "[]")
        val match = (0 until rows.length()).mapNotNull(rows::optJSONObject)
            .lastOrNull { it.optString("scope") == scope }
        val entries = match?.optJSONArray("recent") ?: JSONArray()
        RoutineVariety.recent((0 until entries.length()).map(entries::optString))
    }.getOrDefault(emptyList())

    internal fun updated(raw: String?, scope: String, shown: List<String>): String {
        val rows = runCatching { JSONArray(raw ?: "[]") }.getOrDefault(JSONArray())
        val retained = (0 until rows.length()).mapNotNull(rows::optJSONObject)
            .filter { it.optString("scope") != scope }.takeLast(RoutineVariety.MAX_SCOPES - 1)
        val entries = RoutineVariety.record(recent(raw, scope), shown)
        return JSONArray(retained + JSONObject().put("scope", scope).put("recent", JSONArray(entries))).toString()
    }

    @Synchronized fun read(context: Context, scope: String): List<String> =
        recent(context.getSharedPreferences(PREFS, Context.MODE_PRIVATE).getString(STATE, null), scope)

    @Synchronized fun record(context: Context, scope: String, shown: List<String>) {
        if (shown.isEmpty()) return
        val prefs = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
        prefs.edit().putString(STATE, updated(prefs.getString(STATE, null), scope, shown)).apply()
    }
}

/** Rest days remain unchanged. The optional library can preview the next training group. */
internal fun automaticRoutineGroup(profile:com.huntersystem.app.planning.TrainingProfile?,
                                  today:java.time.LocalDate):String {
    val group=(0L..6L).firstNotNullOfOrNull { profile?.category(today.plusDays(it)) }
    return when(group) {
        com.huntersystem.app.planning.Category.CENTRAL -> "core"
        com.huntersystem.app.planning.Category.LOWER -> "lower"
        com.huntersystem.app.planning.Category.CARDIO -> "cardio"
        com.huntersystem.app.planning.Category.MOBILITY -> "mobility"
        else -> "upper"
    }
}
