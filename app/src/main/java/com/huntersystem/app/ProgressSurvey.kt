package com.huntersystem.app

import androidx.compose.foundation.layout.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import com.huntersystem.app.planning.Category
import com.huntersystem.app.planning.CategoryMapper
import com.huntersystem.app.planning.EffortObservation
import com.huntersystem.app.planning.SessionInterruption
import org.json.JSONObject
import java.time.LocalDate

/** Stable participation context for saving one global survey per session. */
internal data class SurveyActivity(val id: String, val category: Category?, val label: String)

internal data class ProgressSurveyAnswer(
    val overall: Int = 0, val variants: Map<String, Int> = emptyMap(),
    val fatigue: Boolean = false, val notes: String = "",
    val categoryRatings: Map<Category,Int> = emptyMap()
)

internal object ProgressSurvey {
    const val KEY = "progressSurveyV1"
    const val STANDALONE = "standaloneProgressSurveysV1"
    fun activities(ids: Iterable<String>, catalog: Catalog): List<SurveyActivity> =
        ids.distinct().mapNotNull { id ->
            catalog.byId[id]?.let { SurveyActivity(id, catalog.classification(id)?.category
                ?: CategoryMapper.normalize(it.type), it.name) }
        }

    fun daily(log: JSONObject, catalog: Catalog): List<SurveyActivity> =
        log.a("items").objects().filter {
            !it.b("archived") && it.s("progressStatus") != "SKIPPED" &&
                (MonarchLegacyHistory.completed(it) || it.a("actual").objects().any { a -> a.b("done") })
        }.mapNotNull { item ->
            val id=item.s("id")
            catalog.byId[id]?.let { SurveyActivity(id, MonarchLegacyHistory.categoryOf(item,catalog),it.name) }
        }.distinctBy { it.id }

    fun encode(activities: List<SurveyActivity>, answer: ProgressSurveyAnswer): JSONObject {
        val unique = activities.distinctBy { it.id }
        val scores = unique.filter { answer.variants.isNotEmpty() }.associate { it.id to (answer.variants[it.id] ?: 0).also { n ->
            require(n in 0..10) { "Esfuerzo fuera de rango" }
        } }
        require(answer.overall in 0..10)
        val global = when (unique.size) {
            0 -> 0
            1 -> if (answer.variants.isEmpty()) answer.overall else scores.getValue(unique.single().id)
            else -> answer.overall
        }
        val categories = JSONObject()
        for ((category, items) in unique.filter { it.category != null }.groupBy { it.category!! }) {
            val ratings = items.mapNotNull { scores[it.id] }
            if (ratings.isEmpty()) continue
            // A high rating is a valid warning even when another variant is unrated.
            // Never infer a low category effort from an incomplete set of answers.
            val highest = ratings.maxOrNull() ?: 0
            if (highest >= 8 || ratings.all { it in 1..10 }) categories.put(category.code, highest)
        }
        return obj("global" to global, "variants" to obj(*scores.map { it.key to it.value }.toTypedArray()),
            "categories" to categories, "fatigue" to answer.fatigue, "notes" to answer.notes.take(3000),
            "activityIds" to arr(unique.map { it.id }))
    }

    /** An explicit single-category daily session can use the same one-tap
     * effort answer. Mixed sessions never copy their global rating to groups. */
    fun encodeCoordinatedDaily(log:JSONObject,catalog:Catalog,answer:ProgressSurveyAnswer):JSONObject {
        val activities=daily(log,catalog)
        val encoded=encode(activities,answer)
        if(log.i("coordinatorVersion")!=1)return encoded
        val extras=log.a("items").objects().filter{it.b("cardioExtra")}.map{it.s("id")}.toSet()
        val principal=activities.filterNot{it.id in extras}
        val categories=principal.mapNotNull{it.category}.distinct()
        val single=categories.singleOrNull()?.takeIf{principal.all{a->a.category==it}}
        val scoped=encoded.o("categories")
        categories.forEach { category ->
            val explicit=answer.categoryRatings[category]
            val score=explicit ?: answer.overall.takeIf{category==single && it in 1..10}
            if(score!=null && score in 1..10) {
                val warning=scoped.i(category.code).takeIf{it>=8}?:0
                scoped.put(category.code,maxOf(score,warning))
            }
        }
        encoded.put("categories",scoped).put("global",answer.overall)
        return encoded
    }

    fun optionalKey(day: LocalDate, routineId: String) = "routine|$day|$routineId"
    fun bossKey(start: Long) = "boss|$start"
    fun saved(store: NativeStore, key: String) = store.state.o(STANDALONE).has(key)

    /** Distinct session identity; supplementary reports never invent same-day dose evidence. */
    fun saveStandalone(store: NativeStore, key: String, date: LocalDate,
                       activities: List<SurveyActivity>, answer: ProgressSurveyAnswer): Boolean = synchronized(store) {
        if (saved(store, key)) return@synchronized false
        require(!date.isAfter(LocalDate.now()))
        val row = encode(activities, answer).put("date", date.toString())
            .put("submittedAt", java.time.Instant.now().toString())
            .put("workedCategories", arr(activities.mapNotNull { it.category?.code }.distinct()))
        val previous = store.state.optJSONObject(STANDALONE)
        val next = (previous?.copyJson() ?: JSONObject()).put(key, row)
        store.state.put(STANDALONE, next)
        try { store.save() } catch (error: Exception) {
            if (previous == null) store.state.remove(STANDALONE) else store.state.put(STANDALONE, previous)
            throw error
        }
        true
    }

    // Optional guided sessions and five-day challenges have no comparable daily
    // confirmed series. Preserve their responses; pass recovery signals only.
    fun supplementaryEfforts(state: JSONObject): List<EffortObservation> =
        state.o(STANDALONE).entries().flatMap { (_, value) ->
            val row = value as? JSONObject ?: return@flatMap emptyList()
            val date = runCatching { LocalDate.parse(row.s("date")) }.getOrNull()
                ?: return@flatMap emptyList()
            val scores = row.o("categories")
            val observations = Category.entries.mapNotNull { category ->
                val score = scores.i(category.code)
                if (score >= 8 && score <= 10)
                    EffortObservation(date, category, score, false, row.b("fatigue")) else null
            }
            val global = row.i("global")
            observations + listOfNotNull(global.takeIf { it in 8..10 }?.let {
                EffortObservation(date, null, it, false, row.b("fatigue"))
            })
        }

    fun supplementaryInterruptions(state: JSONObject): List<SessionInterruption> =
        state.o(STANDALONE).entries().flatMap { (_, value) ->
            val row = value as? JSONObject ?: return@flatMap emptyList()
            if (!row.b("fatigue")) return@flatMap emptyList()
            val date = runCatching { LocalDate.parse(row.s("date")) }.getOrNull()
                ?: return@flatMap emptyList()
            row.a("workedCategories").strings().mapNotNull { CategoryMapper.normalize(it) }
                .distinct().map { SessionInterruption(date, it) }
        }

    /** Don't replace measured daily evidence with a low rating from a separate activity. */
    fun mergeRecovery(base: List<EffortObservation>, extra: List<EffortObservation>): List<EffortObservation> =
        (base + extra).groupBy { it.date to it.category }.values.map { rows ->
            rows.maxWithOrNull(compareBy<EffortObservation> { it.interrupted }.thenBy { it.rpe })!!
        }.sortedWith(compareBy<EffortObservation> { it.date }.thenBy { it.category?.code.orEmpty() })
}

@Composable
internal fun ProgressSurveyForm(
    title: String, activities: List<SurveyActivity>, previous: ProgressSurveyAnswer = ProgressSurveyAnswer(),
    trials: Set<String> = emptySet(), categoryQuestions: List<Category> = emptyList(),
    onSubmit: (ProgressSurveyAnswer) -> Unit
) {
    var overall by remember { mutableStateOf(previous.overall.toString()) }
    var fatigue by remember { mutableStateOf(previous.fatigue) }
    var notes by remember { mutableStateOf(previous.notes) }
    var submitting by remember { mutableStateOf(false) }
    val trialAnswers=remember{mutableStateMapOf<String,Int>()}
    val categoryAnswers=remember{mutableStateMapOf<Category,Int>()}
    val choices = listOf("0" to "Sin valorar") + (1..10).map { score ->
        "$score" to "$score / 10" + when (score) {
            1 -> " · Muy fácil"; 3 -> " · Fácil"; 5 -> " · Moderado"
            7 -> " · Difícil"; 9 -> " · Muy difícil"; 10 -> " · Máximo"; else -> ""
        }
    }
    Eyebrow("ENCUESTA ÚNICA DE PROGRESIÓN")
    Heading(title, size = 30)
    HunterWindowSections(minimumWidth=590, first = {
 HSelect("¿Qué esfuerzo requirió la sesión en general?", overall, choices) { overall = it }
    categoryQuestions.forEach { category->
        HSelect("Esfuerzo · "+category.code.replace('_',' '),(categoryAnswers[category]?:0).toString(),choices) {
            categoryAnswers[category]=it.toIntOrNull()?:0
        }
    }
    activities.filter{it.id in trials}.forEach { trial->
        HSelect("Ejercicio de prueba · "+trial.label,(trialAnswers[trial.id]?:0).toString(),choices) {
            trialAnswers[trial.id]=it.toIntOrNull()?:0
        }
    }

 }, second = {
 HCheck("¿Sentiste fatiga?", fatigue) { fatigue = !fatigue }
    HInput(notes, { notes = it }, "Observaciones opcionales", multiline = true)

 })
 HText("Un esfuerzo bajo no garantiza una subida. Se mantienen los límites y el historial comparable del motor de progresión.", size = 14, color = LocalHunter.current.muted)
    HButton("FINALIZAR Y GUARDAR", Modifier.fillMaxWidth(), primary = true, enabled = !submitting) {
        submitting = true
        try {
            onSubmit(ProgressSurveyAnswer(overall = overall.toIntOrNull() ?: 0,
                variants=trialAnswers.filterValues{it in 1..10},fatigue=fatigue,notes=notes,
                categoryRatings=categoryAnswers.filterValues{it in 1..10}))
        } finally { submitting = false }
    }
}

@Composable
internal fun ProgressSurveyScreen(ui: NativeUi, data: JSONObject) {
    val store = ui.store
    store.revision.intValue
    val scope = data.s("scope")
    val date = runCatching { LocalDate.parse(data.s("date", today())) }.getOrNull() ?: return
    val log = store.logs.optJSONObject(date.toString())
    val routine = data.optJSONObject("routine")
    val guidedExecution = scope == "routine" && data.b("guidedExecution")
    val completedItems = if(guidedExecution && routine != null)
        OptionalRoutineExecution.completedItems(store,date,routine) else emptyList()
    val boss = if (scope == "boss") MonarchBossChallenges(store).current()?.takeIf {
        it.startedAt == data.optLong("start") && it.status(System.currentTimeMillis()) == BossStatus.COMPLETED
    } else null
    val key = when (scope) {
        "routine" -> routine?.let { ProgressSurvey.optionalKey(date, it.s("id")) }
        "boss" -> boss?.let { ProgressSurvey.bossKey(it.startedAt) }
        else -> null
    }
    if ((scope == "daily" && log?.b("complete") == true) || (key != null && ProgressSurvey.saved(store, key))) {
        HNotice("✓ La encuesta de esta sesión ya está guardada.")
        HButton("Volver", Modifier.fillMaxWidth()) { ui.back() }
        return
    }
    val repository = remember(store) { MonarchProgressRepository(store) }
    val activities = when (scope) {
        "daily" -> if (log != null && store.canFinish(date.toString())) ProgressSurvey.daily(log, store.catalog) else null
        "routine" -> if (routine != null && repository.canRunOptionalRoutine(date, routine) &&
            (!guidedExecution || OptionalRoutineExecution.allPrimaryDone(store,date,routine)))
            ProgressSurvey.activities((if(guidedExecution)completedItems else routine.a("items").objects())
                .map { it.s("id") }, store.catalog) else null
        "boss" -> boss?.let { ProgressSurvey.activities(it.offer.goals.filter { goal -> goal.count > 0 }.map { goal -> goal.id }, store.catalog) }
        else -> null
    }
    if (activities == null) {
        HNotice("La sesión todavía no puede finalizarse. Revisa los objetivos, el registro y la fecha.")
        HButton("Volver", Modifier.fillMaxWidth()) { ui.back() }
        return
    }
    val legacy = if (scope == "daily" && log != null) ProgressSurveyAnswer(
        overall = log.i("rpe").coerceIn(0, 10),
        fatigue = log.b("fatigue"), notes = log.s("notes")) else ProgressSurveyAnswer()
    val coordinatedItems=if(scope=="daily"&&log?.i("coordinatorVersion")==1)
        log.a("items").objects() else emptyList()
    val trialIds=coordinatedItems.filter{it.has("coordinatedTrial")}.map{it.s("id")}.toSet()
    val extras=coordinatedItems.filter{it.b("cardioExtra")}.map{it.s("id")}.toSet()
    val categories=activities.filterNot{it.id in extras}.mapNotNull{it.category}.distinct()
    ProgressSurveyForm(when (scope) {
        "routine" -> "Rutina completada"
        "boss" -> "Desafío completado"
        else -> "Finalizar sesión"
    }, activities, legacy,trials=trialIds,categoryQuestions=categories.takeIf{coordinatedItems.isNotEmpty()&&it.size>1}.orEmpty()) { answer ->
        ui.attempt {
            val beforeXp = store.stats().i("xp")
            when (scope) {
                "daily" -> store.finishWithSurvey(date.toString(), answer)
                "routine" -> {
                    val selected = requireNotNull(routine)
                    val id = requireNotNull(key)
                    if (!ProgressSurvey.saved(store, id)) {
                        val confirmedCount = if(guidedExecution) {
                            val latest=OptionalRoutineExecution.completedItems(store,date,selected)
                            require(latest.map { it.s("id") }.distinct() == activities.map { it.id }) {
                                "El registro cambió. Vuelve a abrir la encuesta."
                            }
                            require(OptionalRoutineExecution.allPrimaryDone(store,date,selected)) {
                                "Quedan ejercicios principales sin confirmar."
                            }
                            latest.count(::isRankXpPrimary)
                        } else null
                        repository.declareOptionalRoutine(date, selected, true, completedPrimaryCount=confirmedCount)
                        ProgressSurvey.saveStandalone(store, id, date, activities, answer)
                    }
                }
                "boss" -> {
                    require(MonarchBossChallenges(store).current()?.let {
                        it.startedAt == data.optLong("start") && it.status(System.currentTimeMillis()) == BossStatus.COMPLETED
                    } == true) { "El desafío cambió" }
                    ProgressSurvey.saveStandalone(store, requireNotNull(key), LocalDate.now(), activities, answer)
                }
            }
            if(scope!="daily")store.refreshWeek()
            val xp=(store.stats().i("xp")-beforeXp).coerceAtLeast(0)
            ui.stack.clear()
            ui.open("saved", obj("title" to "Sesión y encuesta guardadas",
                "body" to ((if(scope in listOf("daily","routine") && xp>0)"+$xp XP por completar la sesión. " else "") +
                    "Tu valoración se registró una sola vez. Las recomendaciones respetan las cantidades confirmadas y el historial comparable.")))
        }
    }
}
