package com.huntersystem.app

import android.os.Bundle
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

    fun restore(ui: NativeUi, stored: Bundle) {
        if (ui.store.readError != null || ui.store.profile == null) return
        fun rows(key: String) = stored.getStringArrayList(key).orEmpty()
            .asSequence().filter { it.length <= MAX_ROUTE_CHARS }
            .mapNotNull { runCatching { JSONObject(it) }.getOrNull() }
        ui.tab = stored.getString("tab")?.takeIf { it in MonarchNavigation.routes } ?: "home"
        ui.library = stored.getString("library").orEmpty().take(64)
        ui.top = stored.getString("top").orEmpty().take(64).ifBlank { "home" }
        ui.profileEditorOpen = stored.getBoolean("profileOpen")
        rows("generated").mapNotNull { row ->
            val routine = row.optJSONObject("routine") ?: return@mapNotNull null
            row.s("mode").takeIf(String::isNotBlank)?.let { it to routine }
        }.groupBy({ it.first }, { it.second }).forEach { (mode, options) -> ui.generated[mode] = options }
        rows("optionalGuides").take(24).forEach { row ->
            val key = row.s("id")
            row.optJSONObject("cursor")?.takeIf { key.isNotBlank() }?.let { ui.optionalGuideCursors[key] = it }
        }
        rows("stack").take(MAX_ROUTES).forEach { row ->
            val kind = row.s("type")
            if (kind in restorableTypes) ui.open(kind, row.optJSONObject("data") ?: JSONObject())
        }
    }
}
