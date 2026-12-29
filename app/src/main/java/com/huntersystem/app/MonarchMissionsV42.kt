package com.huntersystem.app

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.selection.toggleable
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.selected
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
    val core = routineGroupColors.getValue("core")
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
            com.huntersystem.app.planning.Category.CENTRAL -> MissionDayStyle("Fuerza · tren central", "CEN", MissionHue.core)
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
        key(revision) { MonarchMissionsWeekProgress(ui,selected){ selected=it } }
        val mission: @Composable () -> Unit = {
            MonarchMissionContent(ui,selected)
            // Solo aparece una recompensa cuando la fecha elegida se guardó.
            if(store.logs.o(selected).b("complete")) HunterMissionCompletedCard(ui,selected)
        }
        if(LocalHunterLandscape.current){
            HunterLandscapePair(first=mission,second={ MonarchMissionsActions(ui) })
        }else{
            mission()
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

/** Planificación y gráfica real reunidas sin duplicar tarjetas ni destinos. */
@Composable
private fun MonarchMissionsWeekProgress(ui:NativeUi, selected:String, onSelect:(String)->Unit) {
    val s=ui.store
    val current=LocalDate.parse(today())
    val monday=current.minusDays((current.dayOfWeek.value-1).toLong())
    val revision=s.revision.intValue
    val days=remember(s,monday,revision) { s.missionCalendarDays(monday,7) }
    HPanel(Modifier.testTag("missions-week-progress"),padding=12,decor=false) {
        Eyebrow("01  ·  SEMANA ACTUAL")
        Heading("Tu progreso",size=23)
        HunterWindowSections(minimumWidth=650,firstFraction=.5f,spacing=10,
            first={MonarchMissionWeekDates(s,monday,days,selected,onSelect)},
            second={MonarchWeeklyProgressContent(ui,missions=true)})
        // El calendario mensual y las estadísticas se conservan en el mismo centro.
        HButton("Ver progreso",Modifier.fillMaxWidth().semantics {
            contentDescription="Ver progreso y calendario"
        },primary=true){ui.go("stats")}
    }
}

@Composable
private fun MonarchMissionWeekDates(
    s:NativeStore,monday:LocalDate,days:List<MissionCalendarDay>,selected:String,onSelect:(String)->Unit
) {
    val c=LocalHunter.current
    val sunday=monday.plusDays(6)
    val shortMonth=DateTimeFormatter.ofPattern("MMM",Locale("es","PE"))
    val range=if(monday.month==sunday.month&&monday.year==sunday.year)
        "${monday.dayOfMonth}–${sunday.dayOfMonth} ${sunday.format(shortMonth)}"
        else "${monday.dayOfMonth} ${monday.format(shortMonth)}–${sunday.dayOfMonth} ${sunday.format(shortMonth)}"
    val names=listOf("LU","MA","MI","JU","VI","SA","DO")
    Row(Modifier.fillMaxWidth(),verticalAlignment=Alignment.CenterVertically,
        horizontalArrangement=Arrangement.spacedBy(8.dp)){
        HText("Escoge tu día",Modifier.weight(1f),size=14,bold=true)
        HText(range,size=12,bold=true,color=c.accent,textAlign=TextAlign.End)
    }
    Row(Modifier.fillMaxWidth(),horizontalArrangement=Arrangement.spacedBy(3.dp)) {
        days.forEachIndexed { i,day ->
            val date=day.date
            val style=missionDayStyle(day.kind,day.category)
            val complete=day.completed
            val isSelected=selected==date
            val shape=RoundedCornerShape(10.dp)
            Column(Modifier.weight(1f).defaultMinSize(minHeight=74.dp)
                .clip(shape)
                .background(if(isSelected)c.selected else c.input)
                .monarchPressable(shape,active=isSelected,role=Role.Button){onSelect(date)}
                .testTag("mission-week-date:$date")
                .semantics {
                    this.selected=isSelected
                    contentDescription = "${names[i]}, ${style.title}, ${if(complete)"completado" else missionState(s.logs.optJSONObject(date),date)}, $date"
                }
                .padding(horizontal=1.dp,vertical=5.dp),
                horizontalAlignment=Alignment.CenterHorizontally,
                verticalArrangement=Arrangement.spacedBy(2.dp)) {
                HText(names[i],size=11,color=if(isSelected)c.accent else c.muted,bold=true)
                HText(if(complete)"✓" else LocalDate.parse(date).dayOfMonth.toString(),
                    size=17,color=c.text,bold=isSelected||complete)
                Box(Modifier.size(17.dp,4.dp).clip(RoundedCornerShape(3.dp))
                    .background(style.tint))
                HText(style.short,size=10,color=style.tint,bold=true)
            }
        }
    }
    // Solo las abreviaturas que no están en la leyenda de los grupos.
    if(days.any{it.kind=="rest"||it.kind=="mixed"}) HText(
        listOfNotNull(
            "DES: descanso".takeIf{days.any{it.kind=="rest"}},
            "MIX: mixto".takeIf{days.any{it.kind=="mixed"}}
        ).joinToString(" · "),size=11,color=c.muted)
    HunterWindowHeaderDivider()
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
        HPanel(Modifier.testTag("mission-selected-summary:$date"),padding=18) {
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
        val canCustomize=s.canCustomizeMission(date)
        val completed = items.count(MonarchLegacyHistory::completed)
        val skipped = items.count { it.s("progressStatus") == "SKIPPED" }
        val summary = com.huntersystem.app.planning.ProgressSummary(
            items.size, completed, skipped, items.size - completed - skipped)
        val hasWorkout=items.isNotEmpty() && day.s("kind")!="rest"
        val canStart=date==today()&&!readOnly&&hasWorkout
        // La misma sesión nativa se muestra, ejecuta y registra en todos los casos.
        Column(Modifier.fillMaxWidth(),verticalArrangement=Arrangement.spacedBy(10.dp)) {
          HPanel(Modifier.testTag("mission-selected-summary:$date"),padding=12,decor=false) {
            Row(Modifier.fillMaxWidth(),
                horizontalArrangement=Arrangement.SpaceBetween,
                verticalAlignment=Alignment.CenterVertically) {
                Eyebrow("02  ·  MISIÓN SELECCIONADA")
                if(notificationStyle) HunterMissionStatus(missionState(log,date),warning=log?.b("pain")==true)
                else HText(missionState(log,date),size=12,bold=true,
                    color=if(log?.b("pain")==true)MissionHue.lower else c.accent)
            }
            Heading(day.s("title","Misión del día"),size=23)
            val formattedDate=runCatching {
                LocalDate.parse(date).format(DateTimeFormatter.ofPattern("d MMM uuuu",Locale("es","PE")))
            }.getOrDefault(date)
            HText("$formattedDate · ${style.title}",size=15,bold=true,color=style.tint)
            val estimateLearned=day.i("learnedEstimatedSeconds")
            val estimated=maxOf(day.i("coordinatedSeconds"),estimateLearned)
            val duration=if(estimated>0)(estimated+59)/60 else if(items.isNotEmpty()&&day.b("customized"))
                s.planner.minutes(day,s.adjusted()) else 0
            if(items.isNotEmpty())HText(
                (if(duration>0)"≈ $duration min · " else "")+
                    "${items.size} "+(if(items.size==1)"ejercicio" else "ejercicios")+
                    (if(estimateLearned>0)" · según tu ritmo" else ""),
                size=16,bold=true)
            Row(Modifier.fillMaxWidth(),
                horizontalArrangement=Arrangement.spacedBy(8.dp),
                verticalAlignment=Alignment.CenterVertically) {
                HText("CUMPLIMIENTO",size=12,color=c.muted,bold=true)
                HText(summary.label,Modifier.weight(1f),size=14,color=c.accent,bold=true,textAlign=TextAlign.End)
            }
            summary.percent?.let { HProgress(it / 100f) }
            if(tasks.isNotEmpty())HText("${tasks.size} tareas personales",size=14,color=c.muted)
            if(date>today())HNotice("Vista previa. No se permite confirmar ni registrar actividades futuras.")
            if(date<today())HNotice("Historial de solo lectura. Los días anteriores no pueden modificarse.")
            if(log?.b("complete")==true)HNotice("✓ Misión completada y guardada.")
            if(log?.b("pain")==true)HNotice("Sesión detenida por molestias. Consulta tu perfil antes de entrenar.")
            if(day.b("longRoutineBalanced"))HText("La duración incluye preparación, acondicionamiento suave y vuelta a la calma, sin aumentar la dosis de fuerza.", size=13, color=c.muted)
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
          }
            if(items.isNotEmpty()) {
                Row(Modifier.fillMaxWidth(),verticalAlignment=Alignment.CenterVertically,
                    horizontalArrangement=Arrangement.spacedBy(10.dp)) {
                    Box(Modifier.width(3.dp).height(38.dp).clip(RoundedCornerShape(2.dp)).background(style.tint))
                    Column(Modifier.weight(1f)) {
                        Heading("Ejercicios de la misión",size=21)
                        HText("Toca un ejercicio para ver su ficha · Marca al completar",size=13,color=c.muted)
                    }
                }
                HunterWindowHeaderDivider()
                val visible=items.withIndex().filter{s.catalog.byId[it.value.s("id")]!=null}
                HPanel(padding=6,decor=false) {
                  Column(Modifier.fillMaxWidth()){
                    Row(Modifier.fillMaxWidth(),verticalAlignment=Alignment.CenterVertically) {
                        Spacer(Modifier.weight(1f))
                        val timed=visible.any{(_,item)->item.s("unit",s.catalog.byId.getValue(item.s("id")).unit)=="sec"}
                        HText(if(timed)"Series × reps/s" else "Series × reps",Modifier.width(89.dp),size=11,color=c.muted,textAlign=TextAlign.Center)
                        Box(Modifier.width(1.dp).height(16.dp).background(c.line))
                        HText("Hecho",Modifier.width(48.dp),size=12,color=c.muted,textAlign=TextAlign.Center)
                    }
                    visible.forEach { (index,item) ->
                        Box(Modifier.fillMaxWidth().height(1.dp).background(c.line))
                        MonarchMissionExercise(ui,date,index,item,readOnly)
                    }
                  }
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
                // Both entry points share these actions and their existing store preconditions.
                val record: @Composable (Modifier) -> Unit = { modifier ->
                    HButton("◈  Registro detallado",modifier,enabled=log?.b("pain")!=true) {
                        ui.open("record",obj("date" to date))
                    }
                }
                val customize: @Composable (Modifier) -> Unit = { modifier ->
                    HButton("✎  Personalizar misión",modifier) { ui.open("custom",obj("date" to date)) }
                }
                BoxWithConstraints(Modifier.fillMaxWidth()) {
                    if(canCustomize&&maxWidth>=320.dp) {
                        Row(Modifier.fillMaxWidth(),horizontalArrangement=Arrangement.spacedBy(8.dp)) {
                            record(Modifier.weight(1f)); customize(Modifier.weight(1f))
                        }
                    } else {
                        Column(verticalArrangement=Arrangement.spacedBy(8.dp)) {
                            record(Modifier.fillMaxWidth())
                            if(canCustomize)customize(Modifier.fillMaxWidth())
                        }
                    }
                }
                if(s.canFinish(date))HButton("FINALIZAR MISIÓN · ENCUESTA",Modifier.fillMaxWidth(),primary=true){
                    ui.open("progress-survey",obj("scope" to "daily","date" to date))
                }
            } else {
                if(log!=null)HButton("VER HISTORIAL DEL DÍA  ↗",Modifier.fillMaxWidth()) {
                    ui.open("history",obj("date" to date))
                }
                if(canCustomize)HButton("✎  Personalizar misión",Modifier.fillMaxWidth()) {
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

/** Presentation of the actual prescription, including non-uniform targets and timed work. */
internal fun compactMissionDose(item:JSONObject,e:Exercise):String {
    val sets=item.i("sets").coerceAtLeast(0)
    val unit=if(item.s("unit",e.unit)=="sec")" s" else ""
    val side=if(e.sides)" por lado" else ""
    if(sets==0)return "—"
    val explicit=item.a("coordinatedSetTargets")
    val groups=mutableListOf<Pair<Int,Int>>()
    fun append(target:Int,count:Int) {
        if(count<=0)return
        val last=groups.lastOrNull()
        if(last!=null&&last.first==target)groups[groups.lastIndex]=target to (last.second+count)
        else groups+=target to count
    }
    val specified=minOf(sets,explicit.length())
    for(i in 0 until specified)append(explicit.optInt(i,item.i("target")),1)
    append(item.i("target"),sets-specified)
    if(groups.any { it.first<=0 })return "—"
    return groups.joinToString(" + "){(target,count)->"$count × $target"}+unit+side
}

@Composable
internal fun MissionCompactExerciseName(e:Exercise,modifier:Modifier=Modifier,onClick:()->Unit) {
    val colors=LocalHunter.current
    val parts=e.name.split(" · ",limit=2)
    // Keep the complete catalogue name accessible even when a variant becomes a subtitle.
    Column(modifier.heightIn(min=48.dp)
        .clickable(role=Role.Button,onClick=onClick)
        .semantics { contentDescription="Ver ficha: ${e.name}" }
        .padding(vertical=5.dp)) {
        HText(parts[0],size=15,bold=true)
        parts.getOrNull(1)?.let{HText(it,size=12,color=colors.muted)}
    }
}

@Composable
private fun MonarchMissionExercise(
    ui:NativeUi,date:String,index:Int,item:JSONObject,readOnly:Boolean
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
    Column(Modifier.fillMaxWidth(),verticalArrangement=Arrangement.spacedBy(3.dp)) {
        Row(Modifier.fillMaxWidth(),verticalAlignment=Alignment.CenterVertically) {
            MissionCompactExerciseName(e,Modifier.weight(1f)) {
                ui.open("exercise",obj("id" to e.id))
            }
            // The visible checkbox remains on the right. Extend its touch target over
            // the adjacent dose cell; this avoids an inaccessible narrow target when
            // the floating companion temporarily overlaps the lower-right corner.
            // The name is still a wholly independent detail action.
            val shape=RoundedCornerShape(6.dp)
            Row(Modifier.width(138.dp).heightIn(min=48.dp)
                .toggleable(value=checked,enabled=!readOnly&&!inactive,role=Role.Checkbox,
                    onValueChange={ui.attempt{s.toggleMission(date,index)}})
                .semantics {
                    contentDescription="Marcar ejercicio como realizado: ${e.name}"
                    stateDescription=if(checked)"Completado" else "Pendiente"
                },verticalAlignment=Alignment.CenterVertically) {
                HText(compactMissionDose(item,e),Modifier.width(89.dp).padding(horizontal=2.dp),
                    size=14,bold=true,textAlign=TextAlign.Center)
                Box(Modifier.width(1.dp).height(28.dp).background(colors.line))
                Box(Modifier.size(48.dp),contentAlignment=Alignment.Center) {
                    Box(Modifier.size(24.dp).clip(shape)
                        .background(if(checked)colors.accent else colors.input)
                        .monarchOutline(shape,active=checked,enabled=!readOnly&&!inactive),
                        contentAlignment=Alignment.Center) {
                        if(checked)HText("✓",size=18,color=colors.onAccent,bold=true)
                    }
                }
            }
        }
        if(inactive)HText(item.s("archiveReason","Ejercicio archivado"),size=12,color=colors.muted)
        if(item.o("coordinatedTrial").b("new"))
            HText("Ejercicio de prueba · empieza con su propia dosis",size=12,color=colors.muted)
        val assigned=item.n("coordinatedLoadKg")
        if(assigned>0)HText(formatExerciseLoad(assigned)+" kg por mancuerna",size=12,color=colors.muted)
        item.optJSONObject("coordinatedDoseReason")?.takeIf{it.i("change")!=0}?.let{reason->
            val delta=reason.i("change")
            HText("Esfuerzo "+reason.i("effort")+"/10 · "+(if(delta>0)"+" else "")+delta+
                (if(item.s("unit",e.unit)=="sec") " s en total" else " repeticiones en total"),
                size=12,color=colors.muted)
        }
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
private fun MonarchMissionsActions(ui:NativeUi) {
    val c=LocalHunter.current
    val shape=RoundedCornerShape(12.dp)
    data class Action(val label:String,val icon:Int,val run:()->Unit)
    val actions=listOf(
        Action("Consultar acompañante",R.drawable.hunter_icon_star){ui.open("coach")},
        Action("Recordatorios",R.drawable.hunter_icon_bell){ui.open("reminders")},
        Action("Ajustar plan en perfil",R.drawable.hunter_icon_sliders){ui.go("profile")}
    )
    HPanel(padding=14,decor=false){
        Eyebrow("03  ·  PLANIFICACIÓN")
        Heading("Preparación y avisos",size=23)
        Column(Modifier.fillMaxWidth().clip(shape).monarchOutline(shape)){
            actions.forEachIndexed{index,action->
                if(index>0)Box(Modifier.fillMaxWidth().padding(horizontal=12.dp)
                    .height(1.dp).background(c.muted.copy(alpha=.24f)))
                Row(Modifier.fillMaxWidth().defaultMinSize(minHeight=52.dp)
                    .clip(RoundedCornerShape(8.dp))
                    .clickable(role=Role.Button,onClick=action.run)
                    .padding(horizontal=12.dp,vertical=8.dp),
                    verticalAlignment=Alignment.CenterVertically,
                    horizontalArrangement=Arrangement.spacedBy(12.dp)){
                    androidx.compose.material3.Icon(
                        androidx.compose.ui.res.painterResource(action.icon),
                        contentDescription=null,modifier=Modifier.size(24.dp),tint=c.text)
                    HText(action.label,Modifier.weight(1f),size=16)
                    FitnessIcon("next",Modifier.size(19.dp),tint=c.text)
                }
            }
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
    HPanel(padding=if(short)8 else 10,decor=false) {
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
                            .defaultMinSize(minHeight=48.dp)
                            .clip(shape)
                            .background(if(current)c.selected else c.input)
                            .monarchPressable(shape,active=current,role=Role.Button) {
                                ui.open("mission",obj("date" to date))
                            }
                            .semantics {
                                contentDescription="$date, ${style.title}, ${when { done->"completado"; date>todayDate->"previsión"; else->"sin completar" }}"
                            }
                            .padding(vertical=4.dp,horizontal=2.dp),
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
        HText("✓ Completada · Azul: superior · Rosa: inferior · Violeta: central",size=11,color=c.muted)
        HText("Naranja: cardio · Verde: movilidad · Gris: descanso. Fechas futuras: previsiones.",size=11,color=c.muted)
    }
}
