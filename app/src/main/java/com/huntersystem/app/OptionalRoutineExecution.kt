package com.huntersystem.app

import java.time.LocalDate
import org.json.JSONObject

/** Manual/guided library marks are not daily mission sets or load evidence. */
internal object OptionalRoutineExecution {
    private const val KEY = "optionalRoutineExerciseMarksV1"

    fun signature(routine: JSONObject): String = arr(routine.a("items").objects().map {
        obj("id" to it.s("id"), "sets" to it.i("sets"), "target" to it.i("target"),
            "unit" to it.s("unit"), "rest" to it.i("rest"), "archived" to it.b("archived"),
            "cardioExtra" to it.b("cardioExtra"), "progressStatus" to it.s("progressStatus"))
    }).toString()

    fun selectedIndices(row: JSONObject?, routine: JSONObject): Set<Int> {
        if (row == null || row.s("signature") != signature(routine)) return emptySet()
        val items = routine.a("items").objects()
        val indices = row.a("indices")
        return (0 until indices.length()).map { indices.optInt(it, -1) }.filter {
            it in items.indices && !items[it].b("archived") && items[it].s("progressStatus") != "SKIPPED"
        }.toSet()
    }

    // Existing surveys are historical proof, not a requirement for new routines.
    // The durable award ledger records a unique date/routine even if the net XP is zero.
    fun finished(store: NativeStore, date: LocalDate, routine: JSONObject): Boolean {
        val id = routine.s("id").takeIf { it.isNotBlank() } ?: return false
        val ledger = store.state.o("hunterXpV1")
        val planning = store.state.optJSONObject("monarcaPlanningV2") ?: store.state.o("asterionV1")
        return ledger.o("awards").has("optional:$date:$id") ||
            ledger.o("legacyRoutineCompletions").s(date.toString()) == id ||
            planning.o("routineCompletions").s(date.toString()) == id ||
            ProgressSurvey.saved(store, ProgressSurvey.optionalKey(date,id))
    }

    /** Complete only today's explicitly confirmed exercises, without inventing feedback. */
    fun finish(store: NativeStore, date: LocalDate, routine: JSONObject): Int = synchronized(store) {
        require(date == LocalDate.now()) { "Solo se puede finalizar la actividad de hoy." }
        if (finished(store,date,routine)) return@synchronized 0
        require(allPrimaryDone(store,date,routine)) { "Quedan ejercicios principales sin confirmar." }
        val repository = MonarchProgressRepository(store)
        require(repository.canRunOptionalRoutine(date,routine)) {
            "La rutina contiene ejercicios sujetos a restricciones de seguridad"
        }
        val confirmedCount = completedItems(store,date,routine).count(::isRankXpPrimary)
        repository.declareOptionalRoutine(date,routine,true,completedPrimaryCount=confirmedCount)
    }

    fun selected(store: NativeStore, date: LocalDate, routine: JSONObject): Set<Int> =
        selectedIndices(store.state.o(KEY).optJSONObject(ProgressSurvey.optionalKey(date, routine.s("id"))), routine)

    fun requiredPrimaryIndices(routine: JSONObject): Set<Int> =
        routine.a("items").objects().mapIndexedNotNull { index, item ->
            index.takeIf { isRankXpPrimary(item) }
        }.toSet()

    fun allPrimaryDone(store: NativeStore, date: LocalDate, routine: JSONObject): Boolean =
        requiredPrimaryIndices(routine).let { it.isNotEmpty() && selected(store,date,routine).containsAll(it) }

    fun completedItems(store: NativeStore, date: LocalDate, routine: JSONObject): List<JSONObject> {
        val marks = selected(store, date, routine)
        return routine.a("items").objects().filterIndexed { index, _ -> index in marks }
    }

    fun mark(store: NativeStore, date: LocalDate, routine: JSONObject, index: Int, done: Boolean) =
        synchronized(store) {
            require(date == LocalDate.now()) { "Solo se puede registrar la actividad de hoy." }
            check(!finished(store, date, routine)) { "Esta rutina ya se finalizó hoy." }
            val items = routine.a("items").objects()
            require(index in items.indices && !items[index].b("archived") &&
                items[index].s("progressStatus") != "SKIPPED") { "No se puede marcar este ejercicio." }
            val chosen = selected(store, date, routine)
            val next = if (done) chosen + index else chosen - index
            if (next == chosen) return@synchronized
            val previous = store.state.optJSONObject(KEY)
            val visits = previous?.copyJson() ?: JSONObject()
            val key = ProgressSurvey.optionalKey(date, routine.s("id"))
            if (next.isEmpty()) visits.remove(key) else visits.put(key,
                obj("signature" to signature(routine), "indices" to arr(next.sorted())))
            store.state.put(KEY, visits)
            try { store.save() } catch (error: Exception) {
                if (previous == null) store.state.remove(KEY) else store.state.put(KEY, previous)
                throw error
            }
        }
}


// Both visible completion routes use exactly the same checked and persisted operation.
internal fun finishOptionalRoutine(ui: NativeUi, date: LocalDate, routine: JSONObject) {
    ui.attempt {
        val xp=OptionalRoutineExecution.finish(ui.store,date,routine)
        ui.stack.clear()
        ui.open("saved",obj("title" to "Rutina completada",
            "body" to if(xp>0)"+$xp XP por completar la rutina." else "Rutina registrada · sin XP adicional."))
    }
}
