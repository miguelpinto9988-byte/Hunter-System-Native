package com.huntersystem.app

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import com.huntersystem.app.planning.Category
import com.huntersystem.app.planning.CategoryMapper
import org.json.JSONObject
import java.time.LocalDate
import java.time.YearMonth
import java.time.format.DateTimeFormatter
import java.util.Locale
import kotlin.math.roundToInt
import kotlinx.coroutines.launch

/**
 * Hunter System V42.4 — Fase 05: Misiones Monarca.
 *
 * Vista estrictamente nativa y offline. Los datos proceden del motor real.
 * No se crean registros hasta que el usuario marca o guarda una actividad.
 * El registro de series sigue siendo la única fuente de repeticiones y cargas.
 */
private object MissionHue {
    val upper = Color(0xFF438DFF)
    val lower = Color(0xFFF378B4)
    val cardio = Color(0xFFF9AE57)
    val mobility = Color(0xFF48CDB2)
    val rest = Color(0xFF8490A3)
}

private data class MissionDayStyle(
    val title: String,
    val short: String,
    val tint: Color
)

private fun missionDayStyle(store:NativeStore, date:String, day:JSONObject):MissionDayStyle {
    val assignedGroup = CategoryMapper.normalize(day.s("progressCategory"))
    val legacyGroup = store.profile?.a("weekFocus")?.optString(weekday(date), "upper") ?: "upper"
    return missionDayStyle(day.s("kind"), assignedGroup ?: CategoryMapper.normalize(legacyGroup))
}

private fun missionDayStyle(kind:String, focus:Category?):MissionDayStyle = when (kind) {
        "strength" -> when(focus) {
            com.huntersystem.app.planning.Category.LOWER -> MissionDayStyle("Fuerza · tren inferior", "INF", MissionHue.lower)
            com.huntersystem.app.planning.Category.CENTRAL -> MissionDayStyle("Fuerza · tren central", "CEN", MissionHue.upper)
            else -> MissionDayStyle("Fuerza · tren superior", "SUP", MissionHue.upper)
        }
        "cardio" -> MissionDayStyle("Cardio", "CAR", MissionHue.cardio)
        "recovery" -> MissionDayStyle("Movilidad y recuperación", "MOV", MissionHue.mobility)
        "mixed" -> MissionDayStyle("Entrenamiento mixto", "MIX", MissionHue.upper)
        else -> MissionDayStyle("Descanso programado", "DES", MissionHue.rest)
}

internal data class MissionCalendarDay(val date:String, val kind:String, val category:Category?, val completed:Boolean)

/** Calendar markers need schedule metadata, never a generated workout or its history. */
internal fun NativeStore.missionCalendarMonth(month:YearMonth):List<MissionCalendarDay> =
    missionCalendarDays(month.atDay(1), month.lengthOfMonth())

internal fun NativeStore.missionCalendarDays(start:LocalDate, count:Int):List<MissionCalendarDay> {
    require(count in 1..31)
    val first = start.toString()
    val last = start.plusDays(count.toLong()-1).toString()
    val saved = mutableMapOf<String,JSONObject>()
    // Keep the first copy, as NativeStore.day does for older backups.
    for (day in allDays()) {
        val date = day.s("date")
        if (date in first..last) saved.putIfAbsent(date, day)
    }
    val logs = this.logs
    val schedule = MonarchProfileAdapter.from(this)
    val legacyFocus = profile?.a("weekFocus")
    return List(count) { offset ->
        val localDate = start.plusDays(offset.toLong())
        val date = localDate.toString()
        val day = saved[date]
        val log = logs.optJSONObject(date)
        val source = day ?: log
        val scheduledCategory = schedule?.category(localDate)
        val kind = source?.s("kind")?.takeIf { it.isNotBlank() } ?: when (scheduledCategory) {
            Category.CARDIO -> "cardio"
            Category.MOBILITY -> "recovery"
            null -> "rest"
            else -> "strength"
        }
        val category = CategoryMapper.normalize(source?.s("progressCategory").orEmpty())
            ?: CategoryMapper.normalize(log?.s("trainingGroup").orEmpty())
            ?: if (source == null) scheduledCategory else if (kind != "strength") null else
                CategoryMapper.normalize(legacyFocus?.optString(localDate.dayOfWeek.value % 7, "upper") ?: "upper")
        MissionCalendarDay(date,kind,category,log?.b("complete") == true)
    }
}

private fun missionState(log:JSONObject?, date:String):String = when {
    log?.b("complete") == true -> "COMPLETADA"
    log?.b("pain") == true -> "DETENIDA"
    log != null -> "EN CURSO"
    date > today() -> "PROGRAMADA"
    date < today() -> "SIN REGISTRO"
    else -> "PENDIENTE"
}

@Composable
fun MonarchMissionsScreen(ui:NativeUi) {
    val store=ui.store
    val revision=store.revision.intValue
    var selected by rememberSaveable { mutableStateOf(today()) }
    // Fuerza la relectura sin sustituir los datos del motor por estado UI.
    SceneColumn(ui) {
        MonarchMissionsTitle(store)
        if(LocalHunterLandscape.current){
            HunterLandscapePair(
                first={ key(revision) { MonarchMissionsWeek(ui,selected){ selected=it } } },
                second={
                    MonarchMissionContent(ui,selected)
                    if(store.logs.o(selected).b("complete")) HunterMissionCompletedCard(ui,selected)
                }
            )
            HunterLandscapePair(
                first={ key(revision) { MonarchMissionsProgress(ui) } },
                second={ MonarchMissionsActions(ui) }
            )
        }else{
            key(revision) { MonarchMissionsWeek(ui,selected){ selected=it } }
            MonarchMissionContent(ui,selected)
            // Solo aparece una recompensa cuando la fecha elegida se guardó.
            if(store.logs.o(selected).b("complete")) HunterMissionCompletedCard(ui,selected)
            key(revision) { MonarchMissionsProgress(ui) }
            MonarchMissionsActions(ui)
        }
    }
}

@Composable
private fun MonarchMissionsTitle(store:NativeStore) {
    val colors=LocalHunter.current
    Column(verticalArrangement=Arrangement.spacedBy(5.dp)) {
        Eyebrow("SISTEMA MONARCA  /  PANEL DE MISIONES")
        Heading("Tus misiones",size=34)
        HText("Entrena según tu calendario, registra avances reales y mantén tu ritmo.",
            size=15,color=colors.muted)
        HText("CICLO ${store.state.a("cycles").length().coerceAtLeast(1).toString().padStart(2,'0')}",
            size=13,color=colors.accent,bold=true)
    }
}

@Composable
private fun MonarchMissionsWeek(ui:NativeUi, selected:String, onSelect:(String)->Unit) {
    val s=ui.store
    val c=LocalHunter.current
    val current=LocalDate.parse(today())
    val monday=current.minusDays((current.dayOfWeek.value-1).toLong())
    val names=listOf("LU","MA","MI","JU","VI","SA","DO")
    val revision=s.revision.intValue
    val days=remember(s,monday,revision) { s.missionCalendarDays(monday,7) }
    HPanel(padding=14) {
        Row(Modifier.fillMaxWidth(),horizontalArrangement=Arrangement.SpaceBetween,
            verticalAlignment=Alignment.CenterVertically) {
            Column {
                Eyebrow("01  ·  SEMANA ACTUAL")
                Heading("Escoge tu día",size=23)
            }
            HText("${monday.dayOfMonth}–${monday.plusDays(6).dayOfMonth}",
                size=16,bold=true,color=c.accent)
        }
        Row(Modifier.fillMaxWidth(),horizontalArrangement=Arrangement.spacedBy(3.dp)) {
            days.forEachIndexed { i,day ->
                val date=day.date
                val style=missionDayStyle(day.kind,day.category)
                val complete=day.completed
                val isSelected=selected==date
                val shape=RoundedCornerShape(12.dp)
                Column(Modifier.weight(1f).defaultMinSize(minHeight=91.dp)
                    .clip(shape)
                    .background(if(isSelected)c.selected else c.input)
                    .monarchPressable(shape,active=isSelected,role=Role.Button){onSelect(date)}
                    .semantics { contentDescription = "${names[i]}, ${style.title}, ${if(complete)"completado" else missionState(s.logs.optJSONObject(date),date)}" }
                    .padding(horizontal=1.dp,vertical=9.dp),
                    horizontalAlignment=Alignment.CenterHorizontally,
                    verticalArrangement=Arrangement.spacedBy(6.dp)) {
                    HText(names[i],size=11,color=if(isSelected)c.accent else c.muted,bold=true)
                    HText(if(complete)"✓" else LocalDate.parse(date).dayOfMonth.toString(),
                        size=17,color=c.text,bold=isSelected||complete)
                    Box(Modifier.size(17.dp,4.dp).clip(RoundedCornerShape(3.dp))
                        .background(style.tint))
                    HText(style.short,size=10,color=style.tint,bold=true)
                }
            }
        }
        HText("Azul: superior   ·   Rosa: inferior   ·   Naranja: cardio   ·   Verde: movilidad",
            size=12,color=c.muted)
        HButton("REVISAR OTRAS FECHAS  ↗",Modifier.fillMaxWidth()) {
            ui.open("mission-calendar")
        }
    }
}

/** Los días pasados se consultan, no se recalculan con el perfil actual. */
internal fun NativeStore.missionForDisplay(date:String):JSONObject? {
    if (date >= today()) return day(date)
    return allDays().firstOrNull { it.s("date") == date }
        ?: logs.optJSONObject(date)
}

/** Utilizado por la pestaña de misiones y por el overlay de fechas históricas. */
@Composable
fun MonarchMissionContent(ui:NativeUi,date:String,notificationStyle:Boolean=false) {
    val s=ui.store
    val c=LocalHunter.current
    // Suscripción a NativeStore: log y día son objetos JSON, no snapshot state.
    val revision=s.revision.intValue
    val day=remember(s,date,revision) { s.missionForDisplay(date) }
    if(day==null){
        HPanel(padding=18) {
            Eyebrow("02  ·  MISIÓN SELECCIONADA")
            Heading("Sin misión guardada",size=27)
            HText(date,size=15,bold=true,color=c.accent)
            HNotice("No hay una misión o sesión registrada en esta fecha.")
        }
        return
    }
    key(date,revision) {
        val log=s.logs.optJSONObject(date)
        val items=(log?.a("items")?:day.a("items")).objects()
        val tasks=(log?.a("missionTasks")?:day.a("tasks")).objects()
        val style=missionDayStyle(s,date,day)
        val readOnly=date!=today()||log?.b("complete")==true||log?.b("pain")==true
        val canCustomize=date>=today()&&!s.activeLog(log)
        val completed = items.count(MonarchLegacyHistory::completed)
        val skipped = items.count { it.s("progressStatus") == "SKIPPED" }
        val summary = com.huntersystem.app.planning.ProgressSummary(
            items.size, completed, skipped, items.size - completed - skipped)
        val hasWorkout=items.isNotEmpty() && day.s("kind")!="rest"
        val canStart=date==today()&&!readOnly&&hasWorkout
        // La misma sesión nativa se muestra, ejecuta y registra en todos los casos.
        HPanel(padding=18) {
            Row(Modifier.fillMaxWidth(),
                horizontalArrangement=Arrangement.SpaceBetween,
                verticalAlignment=Alignment.CenterVertically) {
                Eyebrow("02  ·  MISIÓN SELECCIONADA")
                if(notificationStyle) HunterMissionStatus(missionState(log,date),warning=log?.b("pain")==true)
                else HText(missionState(log,date),size=12,bold=true,
                    color=if(log?.b("pain")==true)MissionHue.lower else c.accent)
            }
            Heading(day.s("title","Misión del día"),size=27)
            HText(date+"   ·   "+style.title,size=15,bold=true,color=style.tint)
            Row(Modifier.fillMaxWidth(),
                horizontalArrangement=Arrangement.SpaceBetween,
                verticalAlignment=Alignment.CenterVertically) {
                HText("CUMPLIMIENTO",size=12,color=c.muted,bold=true)
                HText(summary.label,size=16,color=c.accent,bold=true)
            }
            summary.percent?.let { HProgress(it / 100f) }
            if(tasks.isNotEmpty())HText("${tasks.size} tareas personales",size=14,color=c.muted)
            if(date>today())HNotice("Vista previa. No se permite confirmar ni registrar actividades futuras.")
            if(date<today())HNotice("Historial de solo lectura. Los días anteriores no pueden modificarse.")
            if(log?.b("complete")==true)HNotice("✓ Misión completada y guardada.")
            if(log?.b("pain")==true)HNotice("Sesión detenida por molestias. Consulta tu perfil antes de entrenar.")
            val estimateLearned=day.i("learnedEstimatedSeconds")
            val estimated=maxOf(day.i("coordinatedSeconds"),estimateLearned)
            if(estimated>0){
                val minutes=(estimated+59)/60
                val duration=if(notificationStyle){
                    "≈ $minutes "+(if(minutes==1)"minuto" else "minutos")+" con descansos"
                }else "≈ $minutes min con descansos"
                HText(duration+if(estimateLearned>0)" · según tu ritmo" else "",
                    size=14,color=if(notificationStyle)c.text else c.muted,bold=notificationStyle)
            }
            if(day.b("coordinatedTimeLimitedByDose"))
                HText("No se usa todo el tiempo disponible con la dosis compatible y los ejercicios de hoy.",
                    size=13,color=c.muted)
            day.s("mainCountNote").takeIf{it.isNotBlank()}?.let{HNotice(it)}
            day.s("blocked381").takeIf{it.isNotBlank()}?.let{
                HNotice(it)
                if(s.profile?.s("trainingMode")=="routines"&&day.i("coordinatedAvailableMinutes")>0&&items.isEmpty())
                    HButton("REVISAR TIEMPO Y EJERCICIOS EN PERFIL",Modifier.fillMaxWidth()){ui.openProfile()}
            }
            val tests=items.mapNotNull{item->item.optJSONObject("coordinatedTrial")?.let{ trial ->
                (s.catalog.byId[item.s("id")]?.name?:item.s("id")) to trial.i("milestone")
            }}
            if(tests.isNotEmpty())HNotice("Revisión técnica · " + tests.joinToString(", "){it.first})
            val adapted=items.firstOrNull{it.optJSONObject("groupAdaptation")!=null}
            adapted?.o("groupAdaptation")?.let{a->
                val delta=a.i("difference")
                HNotice("Adaptación · "+GroupEvolution.label(a.s("group"))+": "+
                    (if(delta>0)"+" else "")+delta+" unidades. "+
                    "Basada en esfuerzo "+a.i("rpe")+"/10 del "+a.s("previousDate")+
                    " y revisiones de 7, 14 y 21 días.")
            }
            if(items.isEmpty()&&tasks.isEmpty())HNotice(
                if(day.s("kind")=="rest")"Día de descanso elegido en tu calendario."
                else "Esta misión todavía no tiene ejercicios compatibles. Revisa tu Perfil."
            )
            if(items.isNotEmpty()) {
                Eyebrow("EJERCICIOS DE LA MISIÓN")
                val visible=items.withIndex().filter{s.catalog.byId[it.value.s("id")]!=null}
                HunterWindowCards(visible.size,minimumWidth=650) { row ->
                    val (index,item)=visible[row]
                    MonarchMissionExercise(ui,date,index,item,readOnly,style.tint,notificationStyle)
                }
            }
            if(tasks.isNotEmpty()) {
                Eyebrow("TAREAS COMPLEMENTARIAS")
                tasks.forEachIndexed { index,task ->
                    val done=task.b("done")
                    MonarchMissionCheck(
                        label=task.s("text","Actividad programada"),
                        done=done,
                        enabled=!readOnly,
                        subtitle=if(done)"Marcada como completada" else "Pendiente"
                    ) {ui.attempt{s.toggleTask(date,index)}}
                }
            }
            MonarchTechnicalSection(ui,date)
            if(canStart) {
                HunterMissionStartButton {
                    ui.open("session",obj("date" to date))
                }
            }
            if(date==today()) {
                HButton("◈  REGISTRO DETALLADO",Modifier.fillMaxWidth(),
                    enabled=log?.b("pain")!=true) {
                    ui.open("record",obj("date" to date))
                }
                if(s.canFinish(date))HButton("FINALIZAR MISIÓN · ENCUESTA",Modifier.fillMaxWidth(),primary=true){
                    ui.open("progress-survey",obj("scope" to "daily","date" to date))
                }
            } else if(log!=null) {
                HButton("VER HISTORIAL DEL DÍA  ↗",Modifier.fillMaxWidth()) {
                    ui.open("history",obj("date" to date))
                }
            }
            if(!notificationStyle && date==today() && log==null && s.canExploreDay(day)) {
                DailyCombinationPicker(ui,date)
            }
            if(canCustomize) {
                HButton("✎  PERSONALIZAR MISIÓN",Modifier.fillMaxWidth()) {
                    ui.open("custom",obj("date" to date))
                }
            }
            if(date==today()&&log!=null&&!readOnly) {
                HButton("!  DETENER POR MOLESTIAS",Modifier.fillMaxWidth()) {
                    ui.open("pain",obj("date" to date))
                }
            }
        }
    }
}

@Composable
private fun DailyCombinationPicker(ui:NativeUi,date:String) {
    val store=ui.store
    val scope=rememberCoroutineScope()
    var alternative by remember { mutableStateOf<NativeStore.DailyOption?>(null) }
    var pending by remember { mutableStateOf<kotlinx.coroutines.Job?>(null) }
    var saving by remember { mutableStateOf(false) }
    var note by remember { mutableStateOf("") }
    fun request() {
        if(pending!=null || saving)return
        note=""
        val job=scope.launch(start=kotlinx.coroutines.CoroutineStart.LAZY) {
            try {
                val result=kotlinx.coroutines.withTimeout(45_000L){store.exploreDay(date)}
                if(result==null)note="No se encontró otra combinación compatible. Tu plan sigue igual."
                else {
                    alternative=result
                    if(result.repeated)note="Ya viste esta opción. Es distinta de tu plan actual."
                }
            } catch(_:kotlinx.coroutines.TimeoutCancellationException){
                note="La búsqueda tardó demasiado. Puedes volver a intentarlo."
            } catch(cancel:kotlinx.coroutines.CancellationException){throw cancel}
            catch(_:Exception){note="No se pudo generar la propuesta. Se conserva el plan actual."}
            finally { pending=null }
        }
        pending=job
        job.start()
    }
    alternative?.let { option ->
        val plan=remember(option){option.plan()}
        val minutes=(maxOf(plan.i("learnedEstimatedSeconds"),plan.i("coordinatedSeconds"))+59)/60
        HPanel(padding=14) {
            Eyebrow("VISTA PREVIA · $minutes MIN APROX.")
            for(row in plan.a("items").objects()){
                val exercise=store.catalog.byId[row.s("id")]?:continue
                val dose=hunterMissionDoseLabel(List(row.i("sets")){store.planner.seriesTarget(row,it)},
                    row.s("unit",exercise.unit)=="sec",exercise.sides)
                HText(exercise.name+(dose?.let{" · $it"}?:""),size=15)
            }
            HButton(if(saving)"GUARDANDO…" else "USAR ESTA COMBINACIÓN HOY",Modifier.fillMaxWidth(),
                primary=true,enabled=pending==null&&!saving){
                saving=true
                scope.launch {
                    try {
                        store.applyDayOption(option)
                        ui.message("Se actualizó el entrenamiento de hoy.")
                    } catch(cancel:kotlinx.coroutines.CancellationException){throw cancel}
                    catch(_:Exception){note="No se pudo aplicar la propuesta. Vuelve a abrir la misión."}
                    finally {saving=false}
                }
            }
            HButton("CONSERVAR MI PLAN",Modifier.fillMaxWidth(),enabled=pending==null&&!saving){
                alternative=null
                note=""
            }
        }
    }
    if(note.isNotBlank())HNotice(note)
    if(pending!=null) HButton("CANCELAR BÚSQUEDA",Modifier.fillMaxWidth()){pending?.cancel()}
    else HButton("OTRA COMBINACIÓN",Modifier.fillMaxWidth(),enabled=!saving){request()}
}

@Composable
private fun MonarchMissionExercise(
    ui:NativeUi,date:String,index:Int,item:JSONObject,
    readOnly:Boolean,tint:Color,notificationStyle:Boolean
) {
    val s=ui.store
    val colors=LocalHunter.current
    val e=s.catalog.byId[item.s("id")]?:return
    val doneSets=item.a("actual").objects().count{it.b("done")}
    val prescribed=item.i("sets").coerceAtLeast(0)
    val reported=item.b("missionState")||item.b("selfReported")
    val skipped=item.s("progressStatus")=="SKIPPED"
    val checked=!skipped&&(reported||(prescribed>0&&doneSets>=prescribed))
    val inactive=item.b("archived")
    val shape=RoundedCornerShape(17.dp)
    Column(Modifier.fillMaxWidth().clip(shape)
        .background(colors.input)
        .monarchOutline(shape)
        .padding(13.dp),verticalArrangement=Arrangement.spacedBy(9.dp)) {
        Row(Modifier.fillMaxWidth(),horizontalArrangement=Arrangement.spacedBy(9.dp),
            verticalAlignment=Alignment.CenterVertically) {
            Box(Modifier.width(4.dp).height(45.dp)
                .clip(RoundedCornerShape(3.dp)).background(tint))
            Column(Modifier.weight(1f)) {
                if(notificationStyle){
                    val dose=if(prescribed in 1..60&&!inactive) hunterMissionDoseLabel(
                        List(prescribed){ s.planner.seriesTarget(item,it) },
                        timed=item.s("unit",e.unit)=="sec",perSide=e.sides
                    ) else null
                    HText(if(dose==null)e.name else "${e.name}: $dose",size=17,bold=true)
                }else HText(e.name,size=17,bold=true,maxLines=2)
                if(item.o("coordinatedTrial").b("new"))
                    HText("Ejercicio de prueba · empieza con su propia dosis",size=12,color=colors.muted)
                val assigned=item.n("coordinatedLoadKg")
                if(assigned>0)HText(formatExerciseLoad(assigned)+" kg por mancuerna",size=12,color=colors.muted)
                item.optJSONObject("coordinatedDoseReason")?.takeIf{it.i("change")!=0}?.let{reason->
                    val delta=reason.i("change")
                    HText("Esfuerzo "+reason.i("effort")+"/10 · "+(if(delta>0)"+" else "")+delta+
                        " repeticiones en total",size=12,color=colors.muted)
                }
            }
            if(notificationStyle) HunterMissionViewButton(e.name) { ui.open("exercise",obj("id" to e.id)) }
            else HButton("Ver") { ui.open("exercise",obj("id" to e.id)) }
        }
        MonarchMissionCheck(
            label="Marcar ejercicio como realizado",
            done=checked,enabled=!readOnly&&!inactive
        ) {ui.attempt{s.toggleMission(date,index)}}
    }
}

@Composable
private fun MonarchMissionCheck(
    label:String,done:Boolean,enabled:Boolean,subtitle:String="",action:()->Unit
) {
    val c=LocalHunter.current
    val shape=RoundedCornerShape(8.dp)
    Row(Modifier.fillMaxWidth()
        .defaultMinSize(minHeight=48.dp)
        .clip(shape)
        .clickable(enabled=enabled,role=Role.Checkbox,onClick=action)
        .semantics {
            role=Role.Checkbox
            stateDescription=if(done)"Completado" else "Pendiente"
        }
        .padding(vertical=8.dp,horizontal=2.dp),
        verticalAlignment=Alignment.CenterVertically,
        horizontalArrangement=Arrangement.spacedBy(12.dp)) {
        Box(Modifier.size(25.dp).clip(RoundedCornerShape(7.dp))
            .background(if(done)c.accent else c.surface)
            .monarchOutline(RoundedCornerShape(7.dp),active=done),
            contentAlignment=Alignment.Center) {
            if(done)HText("✓",size=18,color=c.bg,bold=true)
        }
        Column(Modifier.weight(1f),verticalArrangement=Arrangement.spacedBy(2.dp)) {
            HText(label,size=15,color=if(enabled)c.text else c.muted,maxLines=3)
            if(subtitle.isNotBlank())HText(subtitle,size=12,color=c.muted)
        }
    }
}

@Composable
private fun MonarchMissionsProgress(ui:NativeUi) {
    val s=ui.store
    s.revision.intValue
    val c=LocalHunter.current
    val todayLocal=LocalDate.parse(today())
    val monday=todayLocal.minusDays((todayLocal.dayOfWeek.value-1).toLong())
    val records=MonarchProgressRepository(s).plannedParticipation().filter {
        !it.date.isBefore(monday) && !it.date.isAfter(todayLocal)
    }
    val summary=com.huntersystem.app.planning.ProgressSummary.calculate(records)
    HPanel(padding=17) {
        Eyebrow("03  ·  PARTICIPACIÓN SEMANAL")
        Row(Modifier.fillMaxWidth(),horizontalArrangement=Arrangement.SpaceBetween,
            verticalAlignment=Alignment.CenterVertically) {
            Heading("Tu progreso",size=25)
            HText(summary.label,size=17,color=c.accent,bold=true)
        }
        summary.percent?.let{HProgress(it/100f)}
        HText(summary.completed.toString()+" completadas · "+
            summary.skipped+" omitidas · "+summary.pending+" pendientes",
            size=15,color=c.muted)
        HButton("REVISIÓN DE MI SEMANA  ↗",Modifier.fillMaxWidth()) {
            ui.open("review")
        }
        HButton("VER ESTADÍSTICAS COMPLETAS",Modifier.fillMaxWidth()) {
            ui.go("stats")
        }
    }
}

@Composable
private fun MonarchMissionsActions(ui:NativeUi) {
    HPanel(padding=16) {
        Eyebrow("04  ·  PLANIFICACIÓN")
        Heading("Preparación y avisos",size=23)
        HButton("✦  CONSULTAR ACOMPAÑANTE",Modifier.fillMaxWidth()) {
            ui.open("coach")
        }
        HButton("♢  CONFIGURAR RECORDATORIOS",Modifier.fillMaxWidth()) {
            ui.open("reminders")
        }
        HButton("AJUSTAR PLAN EN PERFIL",Modifier.fillMaxWidth()) {
            ui.go("profile")
        }
    }
}

/**
 * Calendario mensual: no crea datos y conserva la posibilidad de abrir una
 * misión de otro mes, solo lectura cuando no sea hoy.
 */
@Composable
fun MonarchMissionsCalendar(ui:NativeUi) {
    val s=ui.store
    val c=LocalHunter.current
    var month by remember { mutableStateOf(YearMonth.now()) }
    val locale=Locale("es")
    val offset=month.atDay(1).dayOfWeek.value-1
    val revision=s.revision.intValue
    val monthDays=remember(s,month,revision) { s.missionCalendarMonth(month) }
    val count=monthDays.size
    val todayDate=today()
    val short=LocalHunterShortLandscape.current
    HPanel(padding=if(short)10 else 14) {
        Row(Modifier.fillMaxWidth(),horizontalArrangement=Arrangement.SpaceBetween,
            verticalAlignment=Alignment.CenterVertically) {
            HButton("‹"){month=month.minusMonths(1)}
            HText(month.format(DateTimeFormatter.ofPattern("MMMM yyyy",locale))
                .replaceFirstChar{it.titlecase(locale)},size=19,bold=true)
            HButton("›"){month=month.plusMonths(1)}
        }
        Row(Modifier.fillMaxWidth()) {
            listOf("L","M","X","J","V","S","D").forEach {
                Box(Modifier.weight(1f),contentAlignment=Alignment.Center) {
                    HText(it,size=13,color=c.muted,bold=true)
                }
            }
        }
        for(row in 0..5) {
            if(row*7>=offset+count)break
            Row(Modifier.fillMaxWidth(),
                horizontalArrangement=Arrangement.spacedBy(3.dp)) {
                for(col in 0..6) {
                    val number=row*7+col-offset+1
                    if(number !in 1..count) {
                        Spacer(Modifier.weight(1f))
                    } else {
                        val day=monthDays[number-1]
                        val date=day.date
                        val style=missionDayStyle(day.kind,day.category)
                        val done=day.completed
                        val current=date==todayDate
                        val shape=RoundedCornerShape(9.dp)
                        Column(Modifier.weight(1f)
                            .defaultMinSize(minHeight=if(short)48.dp else 55.dp)
                            .clip(shape)
                            .background(if(current)c.selected else c.input)
                            .monarchPressable(shape,active=current,role=Role.Button) {
                                ui.open("mission",obj("date" to date))
                            }
                            .semantics {
                                contentDescription="$date, ${style.title}, ${if(done)"completado" else "sin completar"}"
                            }
                            .padding(vertical=7.dp,horizontal=2.dp),
                            horizontalAlignment=Alignment.CenterHorizontally,
                            verticalArrangement=Arrangement.spacedBy(5.dp)) {
                            HText(if(done)"✓" else number.toString(),
                                size=16,bold=done||current)
                            Box(Modifier.width(16.dp).height(4.dp)
                                .clip(RoundedCornerShape(2.dp))
                                .background(style.tint))
                        }
                    }
                }
            }
        }
        HText("✓ completada · la marca de color indica el tipo de actividad; las fechas futuras son previsiones.",
            size=12,color=c.muted)
    }
}
