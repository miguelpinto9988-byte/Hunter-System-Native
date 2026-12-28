package com.huntersystem.app

import androidx.compose.foundation.layout.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.huntersystem.app.planning.*
import java.time.LocalDate

/** Componentes para el ÚNICO planificador nativo de Monarca Eclipse. */
@Composable
private fun CategoryWindowSelector(window:Int,onWindowChange:(Int)->Unit){
    Row(Modifier.fillMaxWidth(),horizontalArrangement = Arrangement.spacedBy(7.dp)) {
        HChip("7 DÍAS", window == 7, Modifier.weight(1f)) { onWindowChange(7) }
        HChip("30 DÍAS", window == 30, Modifier.weight(1f)) { onWindowChange(30) }
        HChip("TODO", window == 0, Modifier.weight(1f)) { onWindowChange(0) }
    }
}

/** Same calculations as before, with concise category and RPE rows. */
@Composable
fun MonarchCategoryReview(ui: NativeUi,window:Int,onWindowChange:(Int)->Unit) {
    val store = ui.store
    val revision = store.revision.intValue
    val progress = remember(store) { MonarchProgressRepository(store) }
    val date = LocalDate.now()
    val records = remember(store,revision) { progress.plannedParticipation() }
    val efforts = remember(store,revision) { progress.efforts() }
    val interruptions = remember(store,revision) { progress.interruptions() }
    val visible = records.filter {
        !it.date.isAfter(date) && (window == 0 || !it.date.isBefore(date.minusDays((window - 1).toLong())))
    }
    val summary = ProgressSummary.calculate(visible)
    val weeklyMonday = date.minusDays((date.dayOfWeek.value - 1).toLong())
    val weekly = ProgressSummary.calculate(records.filter {
        !it.date.isBefore(weeklyMonday) && !it.date.isAfter(date)
    })
    val c=LocalHunter.current
    CategoryWindowSelector(window,onWindowChange)
    Heading(summary.label, size = 23)
    HText("Planificadas: " + summary.planned + " · Completadas: " +
        summary.completed + " · Omitidas: " + summary.skipped +
        " · Pendientes: " + summary.pending, size = 13)
    HText("Las pendientes no son incumplimientos. Tasa semanal: " +
        weekly.label, size = 12, color = c.muted)
    Category.values().forEach { category ->
        val count = visible.count { it.category == category &&
            it.status == ParticipationStatus.COMPLETED }
        val categoryRatings = efforts.filter { it.category == category && it.date <= date &&
            (window == 0 || !it.date.isBefore(date.minusDays((window - 1).toLong()))) }
        val mean = categoryRatings.map { it.rpe }.takeIf { it.isNotEmpty() }?.average()
        val review = WeeklyCategoryChallengePolicy.review(efforts, date, category, interruptions)
        val reviewLabel=when(review){
            WeeklyDecision.WAIT->"En espera"
            WeeklyDecision.INSUFFICIENT->"Sin datos suficientes"
            WeeklyDecision.MAINTAIN->"Mantener"
            WeeklyDecision.EQUIVALENT_VARIATION->"Variación equivalente"
            WeeklyDecision.RECOVERY->"Recuperación"
        }
        Column(Modifier.fillMaxWidth().padding(vertical=3.dp),
            verticalArrangement=Arrangement.spacedBy(2.dp)){
            HText(category.code.replace('_',' ').replaceFirstChar{it.uppercase()}+" · $count completadas",
                size=14,bold=true)
            HText("Esfuerzo: "+(mean?.let { "%.1f".format(it)+"/10" } ?: "sin datos")+
                " · Revisión: "+reviewLabel,size=12,color=c.muted)
        }
    }
    val globalEfforts = efforts.filter { it.category == null }
    val first = globalEfforts.minOfOrNull { it.date } ?: date
    val global = EffortReviewEngine.review(first, date, globalEfforts)
    Eyebrow("CICLO DE RPE GLOBAL")
    HText("Día " + global.cycleDay + "/21 · Última revisión " +
        (if (global.previous == 0) "pendiente" else "día " + global.previous) +
        " · Próxima día " + global.next +
        (if (global.previous == 21) " del siguiente ciclo" else "") +
        " · " + global.observations + " valoraciones · " +
        (global.average?.let { "%.1f".format(it) + "/10" } ?: "sin datos suficientes"),
        size = 13, color = c.muted)
    HText(global.explanation, size = 12, color = c.muted)
}

/** Original dated participation and declared volumes, available together with the diary. */
@Composable
internal fun MonarchCategoryHistory(ui:NativeUi,window:Int,onWindowChange:(Int)->Unit){
    val store=ui.store
    val revision=store.revision.intValue
    val progress=remember(store){MonarchProgressRepository(store)}
    val date=LocalDate.now()
    val records=remember(store,revision){progress.plannedParticipation()}
    val volume=remember(store,revision){progress.volume()}
    val visible=records.filter{
        !it.date.isAfter(date)&&(window==0||!it.date.isBefore(date.minusDays((window-1).toLong())))
    }
    val c=LocalHunter.current
    Eyebrow("RESULTADOS POR FECHA · ÚLTIMOS REGISTROS")
    CategoryWindowSelector(window,onWindowChange)
    if(visible.isNotEmpty()){
        visible.sortedWith(compareByDescending<Participation>{it.date}.thenBy{it.variantId})
            .take(12).forEach{entry->
                val status=when(entry.status){
                    ParticipationStatus.COMPLETED->"Completada"
                    ParticipationStatus.SKIPPED->"Omitida"
                    ParticipationStatus.PENDING->"Pendiente"
                }
                Column(Modifier.fillMaxWidth().padding(vertical=3.dp),
                    verticalArrangement=Arrangement.spacedBy(2.dp)){
                    HText(store.catalog.byId[entry.variantId]?.name ?: entry.variantId,size=13,bold=true)
                    HText(entry.date.toString()+" · "+status+(if(entry.interrupted)" · interrumpida" else ""),
                        size=12,color=c.muted)
                }
            }
    }else HText("Sin actividades registradas para el período seleccionado.",size=13,color=c.muted)
    val volumes=volume.filter{
        it.date<=date&&(window==0||it.date>=date.minusDays((window-1).toLong()))
    }.sortedByDescending{it.date}.take(12)
    if(volumes.isNotEmpty()){
        Eyebrow("VOLUMEN DECLARADO")
        volumes.forEach{entry->
            val name=store.catalog.byId[entry.variantId]?.name ?: entry.variantId
            val unit=if(entry.unit==VolumeUnit.SECONDS)"segundos" else "repeticiones"
            val effort=entry.rpe?.let{" · esfuerzo $it/10"}.orEmpty()
            val interruption=if(entry.interrupted)" · interrumpida" else ""
            HText("${entry.date} · $name · ${entry.sets} × ${entry.quantityPerSet} $unit$effort$interruption",
                size=12,color=c.muted)
        }
    }
}

/** Entrada voluntaria: sin referencias automáticas, sin series ni RPE inventados. */
@Composable
private fun MonarchVolumeEntry(
    ui: NativeUi, progress: MonarchProgressRepository,
    day: LocalDate, id: String, category: Category?
) {
    if (category == null) return
    val exercise = ui.store.catalog.byId[id] ?: return
    val unit = when (exercise.unit) {
        "sec" -> VolumeUnit.SECONDS
        "reps" -> VolumeUnit.REPETITIONS
        else -> return
    }
    val metadata = remember(ui.store, id) { ui.store.planner.planningSource(ui.store.adjusted()).byId(id) }
        ?: return
    if (metadata.technicalLevel !in 1..3 || metadata.category != category) return
    var sets by remember(day, id) { mutableStateOf("") }
    var amount by remember(day, id) { mutableStateOf("") }
    val saved = progress.volume().firstOrNull {
        it.date == day && it.variantId == id
    }
    HText("Volumen realizado opcional (" +
        (if (unit == VolumeUnit.SECONDS) "segundos" else "repeticiones") +
        "). Sin registrar no se presume cantidad.", size = 12,
        color = LocalHunter.current.muted)
    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        HInput(sets, { sets = it }, "Series realizadas", Modifier.weight(1f), number = true)
        HInput(amount, { amount = it }, "Cantidad por serie", Modifier.weight(1f), number = true)
    }
    HText("El esfuerzo se registra una sola vez en la encuesta final.", size = 12, color = LocalHunter.current.muted)
    HButton("REGISTRAR CANTIDAD REAL", Modifier.fillMaxWidth()) {
        ui.attempt {
            val numberSets = sets.toIntOrNull() ?: error("Indica las series reales")
            val perSet = amount.toIntOrNull() ?: error("Indica una cantidad real")
            require(numberSets in 1..30 && perSet in 1..3600) { "Cantidad fuera de rango" }
            val p = MonarchProfileAdapter.from(ui.store) ?: error("Perfil no disponible")
            val block = progress.currentVolumeBlock(metadata, p)
            progress.recordVolume(VolumeObservation(
                "asterion|" + day + "|" + id,
                day, category, id, metadata.typeId, metadata.technicalLevel,
                unit, numberSets, perSet, saved?.rpe, true, false, block))
        }
    }
    if (saved != null)
        HText("Registro real guardado: " + saved.sets + " series · " +
            saved.quantityPerSet + " " + saved.unit.name, size = 12,
            color = LocalHunter.current.muted)
}


/** Misma misión fijada que ve la pantalla Misiones; nunca genera un segundo plan. */

/** La participación numérica se anota en la MISMA sesión nativa. */
@Composable
fun MonarchVolumeEditor(ui: NativeUi, date: String, variantId: String) {
    if (date != today()) return
    val store = ui.store
    val revision = store.revision.intValue
    val day = LocalDate.parse(date)
    val repository = remember(store) { MonarchProgressRepository(store) }
    val metadata = remember(store, revision, variantId) {
        store.planner.planningSource(store.adjusted()).byId(variantId)
    } ?: return
    val status = remember(revision, date, variantId) {
        repository.participation().firstOrNull {
            it.date == day && it.variantId == variantId
        }
    }
    if (status?.status == ParticipationStatus.COMPLETED)
        MonarchVolumeEntry(ui, repository, day, variantId, metadata.category)
    val recommendation = remember(revision, date, variantId) {
        runCatching { repository.volumeRecommendation(day, variantId) }.getOrNull()
    } ?: return
    val bounds = remember(revision, variantId) { repository.find(variantId) }
    if (bounds == null && status?.status != ParticipationStatus.COMPLETED) return
    HText(recommendation.explanation, size = 12, color = LocalHunter.current.muted)
    val accepted = remember(revision, variantId) { repository.acceptedReference(variantId) }
    val unit = bounds?.unit ?: return
    val label = if (unit == VolumeUnit.SECONDS) "segundos" else "repeticiones"
    if (recommendation.reference != null && recommendation.sets != null)
        HText("Referencia orientativa · ${recommendation.sets} series de ${recommendation.reference} $label", size = 12)
    if (accepted != null)
        HText("Referencia guardada · ${accepted.sets} series de ${accepted.value} $label", size = 12)
    if (recommendation.optional && recommendation.reference != null && recommendation.sets != null) {
        HButton("ACEPTAR REFERENCIA OPCIONAL", Modifier.fillMaxWidth()) {
            ui.attempt { repository.acceptVolumeReference(day, variantId) }
        }
    }
    if (accepted != null || recommendation.reference != null) {
        var editing by remember(day, variantId) { mutableStateOf(false) }
        HButton(if (editing) "CERRAR EDICIÓN" else "EDITAR REFERENCIA", Modifier.fillMaxWidth()) {
            editing = !editing
        }
        if (editing) {
            var sets by remember(accepted) { mutableStateOf((accepted?.sets ?: recommendation.sets)?.toString().orEmpty()) }
            var amount by remember(accepted) { mutableStateOf((accepted?.value ?: recommendation.reference)?.toString().orEmpty()) }
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                HInput(sets, { sets = it }, "Series (1–3)", Modifier.weight(1f), number = true)
                HInput(amount, { amount = it }, label, Modifier.weight(1f), number = true)
            }
            HButton("GUARDAR MI REFERENCIA", Modifier.fillMaxWidth()) {
                ui.attempt {
                    val value = amount.toIntOrNull() ?: error("Indica una cantidad")
                    val setCount = sets.toIntOrNull() ?: error("Indica la cantidad de series")
                    require(value in bounds.minimum..bounds.maximum && setCount in 1..3) {
                        "Usa ${bounds.minimum}–${bounds.maximum} $label y 1–3 series"
                    }
                    repository.saveVolumeReference(day, variantId, VolumeReference(value, setCount, unit))
                    editing = false
                }
            }
        }
    }

}

@Composable
fun MonarchTechnicalSection(ui: NativeUi, date: String) {
    if (ui.store.day(date).let{it.i("coordinatorVersion")==1&&it.s("kind")=="strength"}) return

    if (date != today()) return
    val store = ui.store
    val revision = store.revision.intValue
    val today = LocalDate.parse(date)
    val profile = MonarchProfileAdapter.from(store) ?: return
    val category = profile.category(today) ?: return
    val repository = remember(store) { MonarchProgressRepository(store) }
    val phases = remember(revision) { repository.phases() }
    val checkpoint = remember(revision, date) {
        TechnicalCheckpointPolicy.review(profile, category, today,
            repository.efforts(), phases[category] ?: TechnicalPhase(), repository.interruptions())
    }
    Eyebrow("REVISIÓN TÉCNICA · MISMA SESIÓN")
    HText("Fase actual: " + (phases[category]?.phase ?: 0) +
        "/2 · día de experiencia " + checkpoint.day +
        " · " + checkpoint.decision.name.lowercase().replace('_',' '),
        size = 13, color = LocalHunter.current.muted)
    if (checkpoint.decision == TechnicalDecision.ADVANCE_PHASE) {
        HButton("ACEPTAR FASE OPCIONAL", Modifier.fillMaxWidth()) {
            ui.attempt { repository.acceptPhase(category, checkpoint) }
        }
    }
    if ((phases[category]?.phase ?: 0) > 0) {
        HButton("VOLVER A FASE ANTERIOR", Modifier.fillMaxWidth()) {
            ui.attempt { repository.revertPhase(category) }
        }
    }
}

/** El XP de entrenamiento se acredita al completar la sesión, sin una segunda acción. */
@Composable
fun MonarchRoutineParticipation(ui: NativeUi) {
    val s = ui.store
    val revision = s.revision.intValue
    val repo = remember(s) { MonarchProgressRepository(s) }
    val xp = remember(revision) { s.hunterXp() }
    HPanel(padding = 14) {
        Eyebrow("PARTICIPACIÓN DE RUTINAS")
        HText("$xp XP acumulada · Rango ${RankXp.rank(xp)}", size = 13)
        val dates = remember(revision) { repo.routineDates() }
        if (dates.isNotEmpty()) HText("Fechas recientes · " + dates.take(5).joinToString(), size = 12)
    }
}
