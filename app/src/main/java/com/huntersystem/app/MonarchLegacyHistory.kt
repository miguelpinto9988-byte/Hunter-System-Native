package com.huntersystem.app

import com.huntersystem.app.planning.*
import org.json.JSONObject
import java.time.LocalDate

/**
 * Vista de los registros históricos: NO migra, NO borra ni reescribe datos.
 * Un RPE global heredado permanece global salvo si tiene categoryRpe explícito.
 */
object MonarchLegacyHistory {
    private fun validDate(raw: String): LocalDate? =
        runCatching { LocalDate.parse(raw) }.getOrNull()

    private fun categoryOf(id: String, catalog: Catalog): Category? =
        CategoryMapper.normalize(catalog.byId[id]?.type ?: "")

    internal fun categoryOf(item: JSONObject, catalog: Catalog): Category? =
        CategoryMapper.normalize(item.s("typeId").substringBefore('/')) ?: categoryOf(item.s("id"), catalog)

    internal fun completed(item: JSONObject): Boolean =
        !item.b("archived") && item.s("progressStatus") != "SKIPPED" &&
            (item.s("progressStatus") == "COMPLETED" || item.b("missionState") ||
                item.b("selfReported") || (item.i("sets") > 0 &&
                    item.a("actual").objects().count { it.b("done") } >= item.i("sets")))

    internal const val CATEGORY_EFFORTS = "categoryEffortV41"

    internal fun categoriesWithWork(log: JSONObject, catalog: Catalog): List<Category> =
        log.a("items").objects().filter {
            !it.b("archived") && it.s("progressStatus") != "SKIPPED" &&
                (completed(it) || it.a("actual").objects().any { a -> a.b("done") })
        }.mapNotNull { categoryOf(it, catalog) }.distinct().sortedBy { it.ordinal }

    private fun interrupted(log: JSONObject): Boolean =
        log.b("interrupted") || log.b("pain") || log.b("fatigue")

    private fun interruptionCategory(log: JSONObject, catalog: Catalog?): Category? {
        CategoryMapper.normalize(log.s("progressCategory"))
            ?.let { return it }
        CategoryMapper.normalize(log.s("categoryRpe"))
            ?.let { return it }
        if (catalog == null) return null
        val categories = log.a("items").objects().map { categoryOf(it, catalog) }
        return categories.distinct().singleOrNull()
    }

    fun interruptions(logs: JSONObject, catalog: Catalog? = null): List<SessionInterruption> =
        logs.entries().flatMap { (day, raw) ->
            val date = validDate(day) ?: return@flatMap emptyList()
            val log = raw as? JSONObject ?: return@flatMap emptyList()
            val category = if (interrupted(log)) interruptionCategory(log, catalog) else null
            val explicitItems = if (catalog == null) emptyList() else log.a("items").objects()
                .filter { it.b("interrupted") }
                .mapNotNull { categoryOf(it, catalog) }
            (listOfNotNull(category) + explicitItems).distinct().map { SessionInterruption(date, it) }
        }

    fun participation(logs: JSONObject, catalog: Catalog): List<Participation> {
        val records = mutableListOf<Participation>()
        for ((rawDate, rawValue) in logs.entries()) {
            val date = validDate(rawDate) ?: continue
            val log = rawValue as? JSONObject ?: continue
            val sessionCategory = if (interrupted(log)) interruptionCategory(log, catalog) else null
            for (item in log.a("items").objects()) {
                val id = item.s("id")
                val category = categoryOf(item, catalog) ?: continue
                val status = when {
                    item.s("progressStatus") == "SKIPPED" -> ParticipationStatus.SKIPPED
                    completed(item) -> ParticipationStatus.COMPLETED
                    else -> ParticipationStatus.PENDING
                }
                records += Participation(date, id, category, status, item.s("progressNote"),
                    item.b("interrupted") ||
                        (interrupted(log) && (sessionCategory == null || category == sessionCategory)))
            }
        }
        return records
    }

    fun efforts(logs: JSONObject, catalog: Catalog? = null): List<EffortObservation> {
        val result = mutableListOf<EffortObservation>()
        for ((rawDate, rawValue) in logs.entries()) {
            val date = validDate(rawDate) ?: continue
            val log = rawValue as? JSONObject ?: continue
            val category = CategoryMapper.normalize(log.s("categoryRpe"))
            val completedItems = log.a("items").objects().filter(::completed)
            val rpe = log.i("rpe")
            if (category != null && rpe in 1..10) {
                val participated = if (catalog == null) completedItems.isNotEmpty()
                    else completedItems.any { categoryOf(it, catalog) == category }
                result += EffortObservation(date, category, rpe, participated, interrupted(log))
            }
            val byCategory = log.o(CATEGORY_EFFORTS)
            for (rated in Category.values()) {
                val rating = byCategory.i(rated.code)
                if (rating !in 1..10 || catalog == null) continue
                val relevant = log.a("items").objects().filter {
                    !it.b("archived") && it.s("progressStatus") != "SKIPPED" && categoryOf(it,catalog) == rated
                }
                if (relevant.none { completed(it) || it.a("actual").objects().any { a -> a.b("done") } }) continue
                result.removeAll { it.date == date && it.category == rated }
                result += EffortObservation(date, rated, rating,
                    log.b("complete") && relevant.any(::completed), interrupted(log) || relevant.any { it.b("interrupted") })
            }
            val globalRpe = if (log.has("globalRpe")) log.i("globalRpe") else if (category == null) rpe else 0
            if (globalRpe in 1..10) {
                result += EffortObservation(date, null, globalRpe, completedItems.isNotEmpty(), interrupted(log))
            }
        }
        return result
    }

    fun mergeParticipation(legacy: List<Participation>,
                           explicit: List<Participation>): List<Participation> =
        (legacy + explicit).associateBy { it.date to it.variantId }.values
            .sortedWith(compareBy<Participation> { it.date }.thenBy { it.variantId })

    fun mergeEffort(legacy: List<EffortObservation>,
                    explicit: List<EffortObservation>): List<EffortObservation> =
        (legacy + explicit).associateBy { it.date to it.category }.values
            .sortedWith(compareBy<EffortObservation> { it.date }
                .thenBy { it.category?.code ?: "" })
}
