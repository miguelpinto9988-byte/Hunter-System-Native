package com.huntersystem.app

import android.content.Context
import android.content.Intent
import android.os.Bundle
import org.json.JSONArray
import org.json.JSONObject

/**
 * Recreate the same task after an Android configuration change or background
 * process death. Navigation checkpoints never run the actions behind a dialog.
 */
internal object NativeNavigationSnapshot {
    const val KEY = "hunter.native-navigation.v1"
    private const val MAX_ROUTE_CHARS = 12_000
    private const val MAX_TOTAL_CHARS = 64_000
    private const val MAX_ROUTES = 16
    private const val PREFS = "hunter-navigation-checkpoint"
    private const val PREF_KEY = "task-v1"
    private const val MAX_PERSISTED_CHARS = 140_000
    private val arrayKeys = listOf("stack", "optionalGuides", "generated")
    private val textKeys = listOf("tab", "library", "top")
    private val restorableTypes = setOf(
        "exercise", "monarch-boss", "monarch-boss-exercise", "mission", "mission-calendar",
        "progress-survey", "record", "series", "session", "routine", "assign", "custom", "routine-editor",
        "academy", "guide", "body", "sources", "creator", "creator-refresh", "coach",
        "reminders", "goal-edit", "delete-goal", "saved", "pain", "history", "review"
    )

    fun capture(ui: NativeUi): Bundle {
        ui.checkpointVisibleGuide?.invoke()
        return Bundle().apply {
            putString("tab", ui.tab.take(64))
            putString("library", ui.library.take(64))
            putString("top", ui.top.take(64))
            putBoolean("profileOpen", ui.profileEditorOpen)

            var budget = MAX_TOTAL_CHARS
            fun keep(records: List<String>, key: String) {
                val kept = arrayListOf<String>()
                for (record in records) {
                    if (record.length <= MAX_ROUTE_CHARS && record.length <= budget) {
                        kept += record
                        budget -= record.length
                    }
                }
                putStringArrayList(key, kept)
            }
            val stack = ui.stack.takeLast(MAX_ROUTES).filter { it.type in restorableTypes }
            keep(stack.map { obj("type" to it.type, "data" to it.data).toString() }, "stack")
            // An imported backup can be 40 MB and requires a fresh confirmation.
            // Only small ordinary windows go into the Binder-backed saved state.
            val referencedRoutines = stack.mapNotNull {
                when (it.type) {
                    "session" -> it.data.s("routineId").takeIf(String::isNotBlank)
                    "routine", "assign" -> it.data.s("id").takeIf(String::isNotBlank)
                    else -> null
                }
            }.toSet()
            keep(ui.optionalGuideCursors.entries.toList().takeLast(24)
                .map { obj("id" to it.key, "cursor" to it.value).toString() }, "optionalGuides")
            val generated = ui.generated.flatMap { (mode, routines) ->
                routines.take(28).map { mode to it }
            }.sortedByDescending { (_, routine) -> routine.s("id") in referencedRoutines }
            keep(generated.map { (mode, routine) -> obj("mode" to mode, "routine" to routine).toString() }, "generated")
        }
    }

    /** OEM launchers can start a new activity with no saved task Bundle. */
    fun saveForNextLaunch(context: Context, ui: NativeUi) {
        val state = capture(ui)
        val record = JSONObject()
        for (key in textKeys) record.put(key, state.getString(key))
        record.put("profileOpen", state.getBoolean("profileOpen"))
        for (key in arrayKeys) record.put(key, JSONArray(state.getStringArrayList(key).orEmpty()))
        val encoded = record.toString()
        if (encoded.length > MAX_PERSISTED_CHARS) return
        val preferences = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
        // Writing an empty stack is intentional: an explicitly closed window
        // must never resurface on the following launch.
        if (preferences.getString(PREF_KEY, null) != encoded)
            preferences.edit().putString(PREF_KEY, encoded).apply()
    }

    fun readForNextLaunch(context: Context): Bundle? = runCatching {
        val raw = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE).getString(PREF_KEY, null)
            ?.takeIf { it.length <= MAX_PERSISTED_CHARS } ?: return@runCatching null
        val record = JSONObject(raw)
        Bundle().apply {
            for (key in textKeys) putString(key, record.optString(key).take(64))
            putBoolean("profileOpen", record.optBoolean("profileOpen"))
            for (key in arrayKeys) {
                val rows = record.optJSONArray(key) ?: continue
                val values = arrayListOf<String>()
                for (i in 0 until rows.length()) {
                    val value = rows.optString(i)
                    if (value.length <= MAX_ROUTE_CHARS) values += value
                }
                putStringArrayList(key, values)
            }
        }
    }.getOrNull()

    fun opensPanelOnProcessColdLauncher(
        intent: Intent?, hasSavedInstance: Boolean, firstActivity: Boolean, taskRoot: Boolean
    ): Boolean = firstActivity && taskRoot && !hasSavedInstance &&
        intent?.action == Intent.ACTION_MAIN && intent.hasCategory(Intent.CATEGORY_LAUNCHER) &&
        intent.data == null

    fun restore(ui: NativeUi, stored: Bundle, restoreSavedRoute: Boolean = true) {
        if (ui.store.readError != null || ui.store.profile == null) return
        fun rows(key: String) = stored.getStringArrayList(key).orEmpty()
            .asSequence().filter { it.length <= MAX_ROUTE_CHARS }
            .mapNotNull { runCatching { JSONObject(it) }.getOrNull() }
        if (restoreSavedRoute) {
            ui.tab = stored.getString("tab")?.takeIf { it in MonarchNavigation.routes } ?: "home"
            ui.library = stored.getString("library").orEmpty().take(64)
            ui.top = stored.getString("top").orEmpty().take(64).ifBlank { "home" }
            ui.profileEditorOpen = stored.getBoolean("profileOpen")
        }
        rows("generated").mapNotNull { row ->
            val routine = row.optJSONObject("routine") ?: return@mapNotNull null
            row.s("mode").takeIf(String::isNotBlank)?.let { it to routine }
        }.groupBy({ it.first }, { it.second }).forEach { (mode, options) -> ui.generated[mode] = options }
        rows("optionalGuides").take(24).forEach { row ->
            val key = row.s("id")
            row.optJSONObject("cursor")?.takeIf { key.isNotBlank() }?.let { ui.optionalGuideCursors[key] = it }
        }
        if (!restoreSavedRoute) return
        rows("stack").take(MAX_ROUTES).forEach { row ->
            val kind = row.s("type")
            if (kind in restorableTypes) ui.open(kind, row.optJSONObject("data") ?: JSONObject())
        }
    }
}
