package com.huntersystem.app

import android.os.SystemClock
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.*
import androidx.compose.ui.unit.*
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.testTagsAsResourceId
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.draw.clip
import androidx.compose.ui.window.*
import androidx.lifecycle.*
import androidx.lifecycle.compose.LocalLifecycleOwner
import com.huntersystem.app.planning.Category
import kotlinx.coroutines.*
import org.json.JSONObject
import org.json.JSONArray
import java.time.LocalDate
import kotlin.math.*

@Composable fun OverlayRoot(ui:NativeUi,overlay:Overlay){val c=LocalHunter.current;Dialog(onDismissRequest={ui.back()},properties=DialogProperties(usePlatformDefaultWidth=false,decorFitsSystemWindows=true)){
 val missionWindow=overlay.type=="mission"
 val frame=when(overlay.type){
   "session"->GuidedSessionFrame
   "mission"->HunterMissionWindowShape
   else->RoundedCornerShape(HunterDesignSystem.Dimensions.cornerDialog)
 }
 val landscape=LocalHunterLandscape.current
 val guided=overlay.type=="session"
 BoxWithConstraints(contentAlignment=Alignment.Center){
 val short=landscape && maxHeight<480.dp
 val side=if(short)8.dp else 16.dp
 val edge=if(short)4.dp else 10.dp
 val shell=if(landscape){
    Modifier.padding(horizontal=side,vertical=edge)
     .widthIn(max=hunterWindowWidthLimit(overlay.type).dp).fillMaxWidth()
     .heightIn(max=(maxHeight-edge*2).coerceAtLeast(1.dp))
     .then(if(guided)Modifier.fillMaxHeight() else Modifier)
 }else Modifier.fillMaxWidth().fillMaxHeight(.96f).padding(horizontal=10.dp,vertical=8.dp)
 val rim=if(missionWindow)Modifier.hunterMissionNotificationRim(c.accent,c.isLight) else Modifier.monarchOutline(frame)
 Box(shell.clip(frame).background(c.bg).then(rim).hunterWindowComets(frame,c.accent,c.isLight)){
 if(!missionWindow) HunterFlatBackground(Modifier.matchParentSize())
 val inset=if(short)10.dp else if(landscape)20.dp else 16.dp
 Column((if(!landscape||guided)Modifier.fillMaxSize() else Modifier.fillMaxWidth()).padding(inset)){
 if(overlay.type=="session"){
  GuidedSessionToolbar(onBack={ui.back()},onClose={ui.stack.clear()})
 }else if(overlay.type=="monarch-boss"||overlay.type=="monarch-boss-exercise"){
  FitnessWindowToolbar("Misiones Monarca",onBack={ui.back()})
 }else{
  FitnessWindowToolbar(fitnessWindowLabel(overlay.type),onBack={ui.back()},onClose={ui.stack.clear()})
 }
 if(overlay.type in listOf("delete-goal","confirm-import")){
    Row(Modifier.fillMaxWidth().padding(vertical=10.dp),
       verticalAlignment=Alignment.CenterVertically,
       horizontalArrangement=Arrangement.spacedBy(12.dp)){
       FitnessIcon("warning",Modifier.size(27.dp),c.accent)
       Column(Modifier.weight(1f)){
          Heading("¿Estás seguro?",size=25)
          HText("Revisa la acción antes de confirmar.",size=14,color=c.muted)
       }
    }
 }
 if(overlay.type=="session"){
  key(overlay.type,overlay.data.toString()){SessionPlayer(ui,overlay.data)}
 }else{
 val scroll = if(overlay.type.startsWith("monarch-boss")) key(overlay.type,overlay.data.toString()) { rememberScrollState() } else rememberScrollState()
 Column(Modifier.weight(1f,fill=!landscape).fillMaxWidth().verticalScroll(scroll)
    .padding(top=if(short)8.dp else 18.dp,bottom=if(short)10.dp else 20.dp),
    verticalArrangement=Arrangement.spacedBy(if(short)10.dp else 16.dp)){key(overlay.type,overlay.data.toString()){when(overlay.type){
 "exercise"->ExerciseDetail(ui,overlay.data.s("id"),overlay.data.b("originalCatalog"))
 "monarch-boss"->MonarchBossScreen(ui,overlay.data)
 "monarch-boss-exercise"->MonarchBossExercise(ui,overlay.data)
 "mission"->MissionContent(ui,overlay.data.s("date",today()))
 "mission-calendar"->{Eyebrow("CALENDARIO DE MISIONES");Heading("Selecciona una fecha",size=28);MonarchMissionsCalendar(ui)}
 "progress-survey"->ProgressSurveyScreen(ui,overlay.data)
 "record"->SessionRecord(ui,overlay.data.s("date",today()))
 "series"->SeriesEditor(ui,overlay.data)
 "routine"->RoutineDetail(ui,overlay.data.s("id"))
 "assign"->AssignRoutine(ui,overlay.data.s("id"))
 "custom","routine-editor"->CustomEditor(ui,overlay.type,overlay.data)
 "academy"->Academy(ui)
 "guide"->GuideDetail(ui,overlay.data.i("index"))
 "body"->BodyLibrary(ui)
  "sources"->Sources(ui)
 "creator"->CreatorDetail(ui,overlay.data.s("key"))
 "creator-refresh"->CreatorRefresh(ui)
 "coach"->CoachPanel(ui)
 "reminders"->ReminderPanel(ui)
 "goal-edit"->GoalEditor(ui,overlay.data)
 "delete-goal"->{Heading("Eliminar objetivo");HText(overlay.data.s("title",overlay.data.s("text")));HButton("Eliminar",primary=true){ui.store.removeGoal(overlay.data.s("id"));ui.back()}}
 "confirm-import"->{Heading("Restaurar copia");HText("Se sustituirá el guardado de este dispositivo por el contenido de la copia seleccionada.");HText("Perfil: ${overlay.data.o("profile").s("name")} · ${overlay.data.o("logs").length()} registros");HButton("Restaurar esta copia",primary=true){ui.attempt{ui.store.restore(overlay.data);HunterAlarms.sync(ui.store);ui.stack.clear();ui.go(if(ui.store.profile==null)"profile" else "home");ui.message("Copia restaurada")}}}
 "saved"->{Heading(overlay.data.s("title"));HNotice(overlay.data.s("body"));HButton("Continuar",Modifier.fillMaxWidth(),primary=true){ui.back()}}
 "pain"->{Heading("Detener por molestias");HNotice("Si aparece dolor nuevo o empeoran las molestias, detén la sesión y actualiza las zonas y restricciones de tu perfil.");var note by rememberSaveable{mutableStateOf("")};HInput(note,{note=it},"Anota lo que sentiste",multiline=true);HButton("Detener y guardar",primary=true){ui.attempt{ui.store.pain(overlay.data.s("date",today()),note);ui.stack.clear();ui.go("plan")}}}
 "history"->HistoryDetail(ui,overlay.data.s("date"))
 "review"->ReviewPanel(ui)
 else->HNotice("Selecciona una sección para continuar.")
 }}}
 }
 }}}}}
@Composable fun ExerciseDetail(ui:NativeUi,id:String,originalCatalog:Boolean=false){val s=ui.store;val e=(if(originalCatalog)s.catalog.originalExercise(id) else s.catalog.byId[id])?:return;val c=LocalHunter.current;var mirror by remember(id){mutableStateOf(false)}
 var play by remember(id){mutableStateOf(true)}
 var demoPlayable by remember(id){mutableStateOf(false)}
 var finiteFinished by remember(id){mutableStateOf(false)}
 var replayRevision by remember(id){mutableStateOf(0)}
 val isFiniteDemo = e.id in monarcaFiniteDemoIds
 Eyebrow(listOf(e.group,e.category,e.sport).filter{it.isNotBlank()}.joinToString(" · "));Heading(e.name,size=35);HText("${if(e.unit=="sec")"Por tiempo" else "Por repeticiones"}${if(e.sides)" · Cantidad por lado" else ""} · ${if(e.impact)"Con impacto" else "Sin impacto marcado"}",size=16,color=c.muted)
 val archived = s.catalog.archivedInUpdate(e.id)
 if(archived) HNotice("Ficha histórica de consulta. No forma parte de la biblioteca activa ni de las selecciones automáticas.")
 val reviewing = CoreExerciseClips.hasInconsistentInstructions(e)
 val preview: @Composable () -> Unit = {
 if(!reviewing && !e.id.startsWith("elite4120-")) Row(horizontalArrangement=Arrangement.spacedBy(8.dp)){
  if(demoPlayable && !finiteFinished) HButton(if(play)"Pausar demostración" else "Reanudar demostración"){play=!play}
  HButton(if(mirror)"⇄ ESPEJO ✓" else "⇄ ESPEJO"){mirror=!mirror}
 }
 if (isFiniteDemo && demoPlayable && !reviewing) HButton("Repetir desde el inicio",
  Modifier.semantics {
   testTagsAsResourceId = true
   contentDescription = "Repetir desde el inicio"
  }.testTag("monarcaFiniteReplay")
 ) {
  finiteFinished = false
  play = true
  replayRevision++
 }
 if(LocalHunterLandscape.current) {
  BoxWithConstraints(Modifier.fillMaxWidth()){
   MonarchExerciseStage(e,s.catalog,mirror,height=(maxWidth.value*.72f).toInt().coerceIn(180,510),
    play=play,reset=replayRevision,onPlaybackAvailable={demoPlayable=it},
    onPlaybackCompleted=if(isFiniteDemo) ({ finished: Boolean -> finiteFinished=finished }) else null)
  }
 } else MonarchExerciseStage(e,s.catalog,mirror,height=360,play=play,reset=replayRevision,
  onPlaybackAvailable={demoPlayable=it},
  onPlaybackCompleted=if(isFiniteDemo) ({ finished: Boolean -> finiteFinished=finished }) else null)
 }
 if(reviewing || archived){preview();return}
 val details: @Composable () -> Unit = {
 val execution=e.raw.a("instructions").strings().filter { it.isNotBlank() }
 val sections=listOf(
  "Preparación" to e.raw.s("setup"),
  "Ejecución" to execution.mapIndexed { i,t -> "${i+1}. $t" }.joinToString("\n").ifBlank { e.raw.s("steps") },
  "Control" to e.raw.s("control"),
  "Respiración" to e.raw.s("breath"),
  "Ritmo" to e.raw.s("tempo"),
  "Músculos implicados" to e.raw.s("muscles"),
  "Errores comunes" to e.raw.s("commonErrors"),
  "Dosis inicial" to e.raw.s("initialDose"),
  "Punto clave" to e.raw.s("cue")
 ).filter { (_,body) -> body.isNotBlank() }
 val progression=performanceProgressions[e.oldFamily]
 val technicalProgression=e.raw.s("catalogProgression",e.raw.s("progressionV4120"))
 if(sections.isNotEmpty()){
  HPanel(Modifier.fillMaxWidth().testTag("exerciseInstructions"),decor=false,padding=16){
   Heading("Indicaciones",size=25)
   Column(Modifier.fillMaxWidth(),verticalArrangement=Arrangement.spacedBy(11.dp)){
    sections.forEachIndexed { i,(label,body) ->
     if(i>0) HorizontalDivider(color=c.muted.copy(alpha=.22f))
     Column(verticalArrangement=Arrangement.spacedBy(4.dp)){
      HText(label,size=16,bold=true,color=if(label=="Punto clave")c.accent else c.text)
      HText(body,size=16)
     }
    }
   }
  }
 }
 progression?.let { nextProgression ->
  HPanel(decor=false,padding=16) {
   Heading("Progresión",size=25)
   HText(nextProgression.guidance,size=17)
   for(next in nextProgression.nextIds.mapNotNull(s.catalog::originalExercise)) HButton(next.name,Modifier.fillMaxWidth()) {
    ui.open("exercise",obj("id" to next.id,"originalCatalog" to true))
   }
  }
 }
 if(technicalProgression.isNotBlank()) HPanel(decor=false,padding=16){
  Heading("Progresión técnica",size=25)
  HText(technicalProgression,size=17)
 }
 if(s.catalog.technicalOnly(e)||e.raw.b("requiresSupervision"))HNotice("Practica esta habilidad con supervisión técnica.")
 if(e.sides)HNotice("Realiza la cantidad indicada en cada lado. El registro especifica si corresponde a un lado o a ambos.")
 }
 HunterWindowSections(minimumWidth=590,firstFraction=.54f,first=preview,second=details)
}
@Composable fun SessionRecord(ui:NativeUi,date:String){val s=ui.store;s.revision.intValue;val l=runCatching{s.log(date)}.getOrNull();if(l==null){HNotice("El registro está disponible en la fecha de hoy.");return};val closed=l.b("complete")||l.b("pain");
 Eyebrow("REGISTRO DETALLADO · $date");Heading("Cada serie cuenta.")
 HNotice("Confirma únicamente lo que hayas realizado. Marcar la misión no añade series ni cantidades a este registro.")
 val visible=l.a("items").objects().withIndex().filter{s.catalog.byId[it.value.s("id")]!=null}
 HunterWindowCards(visible.size,minimumWidth=650){row->val (i,x)=visible[row];val e=s.catalog.byId.getValue(x.s("id"));HPanel(padding=15){Heading(e.name,size=27);if(x.b("archived"))HNotice(x.s("archiveReason"));HText("${x.i("sets")} × ${x.i("target")} ${if(x.s("unit",e.unit)=="sec")"s" else "repeticiones"}${if(e.sides)" por lado" else ""}",size=15);for(si in 0 until x.i("sets")){val actual=x.a("actual").optJSONObject(si);Row(Modifier.fillMaxWidth(),verticalAlignment=Alignment.CenterVertically,horizontalArrangement=Arrangement.spacedBy(10.dp)){HText("${if(actual?.b("done")==true)"✓" else "○"} Serie ${si+1}",Modifier.weight(1f),size=17);HText(if(actual?.b("done")==true)"${actual.n("value")} ${if(x.s("unit",e.unit)=="sec")"s" else "rep"} · ${actual.n("kg")} kg" else "Pendiente",size=15,color=LocalHunter.current.muted);if(!closed&&!x.b("archived"))HButton("Registrar"){ui.open("series",obj("date" to date,"itemIndex" to i,"setIndex" to si))}}}}}
 if(!closed){
  val ready=s.canFinish(date)
  if(!ready)HNotice("Antes de finalizar, confirma los ejercicios y tareas realizados o marca como omitido lo que no hiciste.")
  HButton("Completar sesión · encuesta final",Modifier.fillMaxWidth(),primary=true,enabled=ready){
   ui.open("progress-survey",obj("scope" to "daily","date" to date))
  }
  HButton("Detener por molestias",Modifier.fillMaxWidth()){ui.open("pain",obj("date" to date))}
 }else HNotice(if(l.b("complete"))"✓ Sesión completada. Los registros se conservan." else "Sesión detenida por molestias.")

}
@Composable fun SeriesEditor(ui:NativeUi,data:JSONObject){
 val s=ui.store
 val date=data.s("date",today())
 val l=s.logs.optJSONObject(date)?:return
 val itemIndex=data.i("itemIndex")
 val setIndex=data.i("setIndex")
 val x=l.a("items").optJSONObject(itemIndex)?:return
 val e=s.catalog.byId[x.s("id")]?:return
 val a=x.a("actual").optJSONObject(setIndex)?:JSONObject()
 fun number(value:Double)=if(value % 1.0==0.0)value.toInt().toString() else value.toString()
 fun parse(value:String)=value.trim().replace(',','.').toDouble()
 var amount by rememberSaveable(date,itemIndex,setIndex){mutableStateOf(number(a.n("value",s.planner.seriesTarget(x,setIndex).toDouble())))}
 var load by rememberSaveable(date,itemIndex,setIndex){mutableStateOf((a.n("kg").takeIf{it>0} ?: x.n("coordinatedLoadKg").takeIf{it>0})
  ?.let(::number).orEmpty())}
 val loadUnit=NativeLoadReferences.unit(e)
 var machine by rememberSaveable(date,itemIndex,setIndex){mutableStateOf(
  NativeLoadReferences.recordedEquipment(a)?:NativeLoadReferences.rememberedEquipment(x))}
 var nextWeight by rememberSaveable(date,itemIndex,setIndex){mutableStateOf(NativeLoadReferences.recordedStep(a)?.let(::number).orEmpty())}
 var loadEdited by rememberSaveable(date,itemIndex,setIndex){mutableStateOf(false)}
 val revision=s.revision.intValue
 val efforts=remember(s,revision){if(loadUnit==null)emptyList() else MonarchProgressRepository(s).efforts()}
 val assignedKg=x.n("coordinatedLoadKg").takeIf{it>0}?.takeIf{loadUnit==LoadContextUnit.DUMBBELL}
 val reference=remember(date,itemIndex,setIndex,machine,revision) {
  if(loadUnit==null) null else {
   val p=s.adjusted()
   NativeLoadReferences.reviewDetailed(s.logs,date,x,e,machine,efforts,
    s.catalog.classification(e.id)?.category,
    s.rules.active(p)||s.rules.gate(p).reduced||p.i("age")<18||l.b("fatigue")||
    l.b("pain")||l.b("interrupted")||!s.rules.compatibleWithMission(e,p,x),
    NativeLoadReferences.declaredDumbbellWeights(p))
  }
 }
 Heading(e.name,size=32);Eyebrow("SERIE ${setIndex+1} DE ${x.i("sets")}")
 HText(CompanionDialogue.message(s.profile,LocalVisualTier.current,DialogueContext(
  DialogueMoment.SERIES,group=e.type,exercise=e.name,set=setIndex+1,sets=x.i("sets"))),
  size=15,color=LocalHunter.current.muted)
 val loadContext: @Composable () -> Unit = {
 if(loadUnit==LoadContextUnit.GYM){
  HInput(machine,{ text ->
    val updated=text.take(48)
    if(NativeLoadReferences.context(e,machine)!=NativeLoadReferences.context(e,updated)){
     nextWeight=if(NativeLoadReferences.recordedContext(a,e,updated))
      NativeLoadReferences.recordedStep(a)?.let(::number).orEmpty() else ""
     load=if(NativeLoadReferences.recordedContext(a,e,updated))
      a.n("kg").takeIf{it>0}?.let(::number).orEmpty() else ""
     loadEdited=false
    }
    machine=updated
  },"Máquina o equipo utilizado (opcional)")
  HText("Usa el mismo nombre para el mismo equipo. Si se deja vacío, el peso se registra sin usarlo para progresión.",
   size=15,color=LocalHunter.current.muted)
 }
 if(assignedKg!=null) {
  HNotice("Carga asignada: "+formatExerciseLoad(assignedKg)+" kg por mancuerna. Confirma la carga que realmente usaste.")
 } else if(loadUnit!=null&&reference!=null){
  LoadRecommendationCard(reference,loadUnit,canFill=!a.b("done") && !x.b("archived") &&
   !l.b("complete") && !l.b("pain") && !l.b("interrupted")){
   load=number(it)
   loadEdited=true
   // The optional inventory input must still be greater than the performed load.
   if(nextWeight.replace(',','.').toDoubleOrNull()?.let{ next -> next<=it }==true)nextWeight=""
  }
 }
 }
 val entry: @Composable () -> Unit = {
 HInput(amount,{amount=it},if(x.s("unit",e.unit)=="sec")"Segundos realizados" else "Repeticiones realizadas",number=true)
 if(e.sides)HText("Indica la cantidad por lado.",size=16,color=LocalHunter.current.muted)
 if(e.recordsExternalLoad){
  HInput(load,{load=it;loadEdited=true},when(loadUnit){
   LoadContextUnit.DUMBBELL->"Carga utilizada · kg por mancuerna"
   LoadContextUnit.GYM->"Carga utilizada · kg indicados en el equipo"
   null->"Carga utilizada · kg"
  },number=true)
  if(loadUnit==LoadContextUnit.GYM&&machine.isNotBlank()){
   HInput(nextWeight,{nextWeight=it},"Otro peso disponible que conoces · kg (opcional)",number=true)
   HText("El peso disponible no se guarda como carga utilizada.",size=14,color=LocalHunter.current.muted)
  }
 }
 }
 if(loadUnit==LoadContextUnit.GYM || assignedKg!=null || (loadUnit!=null&&reference!=null))
  HunterWindowSections(first=loadContext,second=entry)
 else { loadContext(); entry() }
 HButton("Confirmar serie realizada",Modifier.fillMaxWidth(),primary=true){ui.attempt{
  s.confirmSet(date,itemIndex,setIndex,parse(amount),if(load.isBlank())0.0 else parse(load),
   loadEquipment=machine.takeIf{loadUnit!=null&&(loadEdited||NativeLoadReferences.recordedContext(a,e,machine))},
   nextAvailableKg=nextWeight.takeIf{it.isNotBlank()}?.let(::parse))
  ui.back()
 }}
 if(a.b("done"))HButton("Desmarcar esta serie",Modifier.fillMaxWidth()){ui.attempt{
  s.confirmSet(date,itemIndex,setIndex,parse(amount),if(load.isBlank())0.0 else parse(load),false)
  ui.back()
 }}
}
@Composable fun RoutineDetail(ui:NativeUi,id:String) {
 val s=ui.store
 val r=ui.routine(id)?:return
 val p=s.adjusted()
 val day=LocalDate.now()
 val rows=r.a("items").objects()
 s.revision.intValue
 val repository=remember(s){MonarchProgressRepository(s)}
 val finished=OptionalRoutineExecution.finished(s,day,r)
 val marks=OptionalRoutineExecution.selected(s,day,r)
 val reasons=repository.optionalRoutineBlockers(r)
 val eligible=reasons.isEmpty()
 Eyebrow(r.s("category"))
 Heading(r.s("name"),size=35)
 HText(r.s("description"),size=17,color=LocalHunter.current.muted)
 HText("≈ ${s.planner.minutes(r,p)} min · ${rows.size} ejercicios",size=16)
 val phase=if(r.b("unifiedPlanning"))null else s.planner.phase(rows,p)
 if(phase!=null)HPanel(onClick={ui.open("exercise",obj("id" to phase.id))},padding=15){
  HText("Calentamiento progresivo · ${phase.name}",bold=true)
  HText("${s.planner.phaseSeconds(p)} s",size=15)
 }
 val visible=rows.withIndex().filter{s.catalog.byId[it.value.s("id")]!=null}
 HunterWindowCards(visible.size,minimumWidth=650) { row ->
  val (index,x)=visible[row]
  val e=s.catalog.byId.getValue(x.s("id"))
  HPanel(padding=16){
   Heading(e.name,size=26)
   HText("${x.i("sets")} × ${x.i("target")} ${if(x.s("unit",e.unit)=="sec")"segundos" else "repeticiones"}${if(e.sides)" por lado" else ""} · ${x.i("rest",s.planner.rest(p))} s descanso",
       size=16,color=LocalHunter.current.muted)
   Row(Modifier.fillMaxWidth(),verticalAlignment=Alignment.CenterVertically,
       horizontalArrangement=Arrangement.spacedBy(8.dp)){
    Checkbox(checked=index in marks,enabled=eligible&&!finished&&!x.b("archived")&&x.s("progressStatus")!="SKIPPED",
        modifier=Modifier.testTag("routine-exercise-done-$index").semantics { contentDescription="Realizado: ${e.name}" },
        onCheckedChange={done->ui.attempt{OptionalRoutineExecution.mark(s,day,r,index,done)}})
    HText("Realizado",size=15)
    Spacer(Modifier.weight(1f))
    HButton("Ver",Modifier.testTag("routine-exercise-view-$index")){ui.open("exercise",obj("id" to e.id))}
   }
  }
 }
 if(phase!=null)HNotice("Cierre suave · ${phase.name} · ${s.planner.phaseSeconds(p)} s")
 if(reasons.isNotEmpty())HNotice("No se puede iniciar esta rutina:\n"+reasons.joinToString("\n"){"· $it"})
 HButton("Ver sesión paso a paso",Modifier.fillMaxWidth()){ui.open("session",obj("routineId" to id))}
 if(finished)HNotice("✓ Rutina y encuesta final registradas.")
 else if(eligible && OptionalRoutineExecution.allPrimaryDone(s,day,r))
  HButton("Finalizar rutina · encuesta",Modifier.fillMaxWidth(),primary=true){
   ui.open("progress-survey",obj("scope" to "routine","date" to day.toString(),"routine" to r.copyJson(),"guidedExecution" to true))
  }
}
@Composable fun AssignRoutine(ui:NativeUi,id:String){val r=ui.routine(id)?:return;var date by remember{mutableStateOf(today())};Heading("Usar esta rutina",size=35);HText(r.s("name"),bold=true);HText("Los ejercicios y cantidades mostrados se copiarán a la fecha elegida.",size=17,color=LocalHunter.current.muted);HSelect("Fecha",date,(0L..20L).map{val d=plus(today(),it);d to "$d${if(it==0L)" · Hoy" else ""}"}){date=it};for(x in r.a("items").objects())HText("${ui.store.catalog.byId[x.s("id")]?.name} · ${x.i("sets")} × ${x.i("target")}",size=16);HButton("Confirmar asignación",Modifier.fillMaxWidth(),primary=true){ui.attempt{ui.store.assign(r,date);ui.stack.clear();ui.go("plan");ui.message("Rutina asignada a $date")}}}
@Composable fun ColumnScope.SessionPlayer(ui:NativeUi,data:JSONObject){
 val s=ui.store
 val date=data.s("date",today())
 val preview=data.has("routineId")
 val sessionKey=if(preview)"$date|${data.s("routineId")}" else date
 val day=if(preview)ui.routine(data.s("routineId"))?:return else s.day(date)
 val p=s.adjusted()
 val repository=remember(s){MonarchProgressRepository(s)}
 s.revision.intValue
 val reasons=if(preview)repository.optionalRoutineBlockers(day) else day.a("items").objects().flatMap{item->s.catalog.byId[item.s("id")]?.let{s.rules.missionReasons(it,p,item)}?:listOf("Ejercicio desconocido")}
 if(reasons.isNotEmpty()){GuidedSessionContent { Heading(if(preview)"No se puede iniciar esta rutina" else "Revisa tu perfil");HNotice(reasons.distinct().joinToString("\n")) };return}
 val stored=if(preview)ui.optionalGuideCursors[sessionKey] else s.state.o("guidedSessions").optJSONObject(date)
 val planIdentity=if(preview)"" else s.guidePlanIdentity(day)
 val frozen=stored?.optJSONArray("planSteps")?.takeIf{
     !preview && stored.s("planIdentity")==planIdentity &&
         hash(it.toString()).toString(16)==stored.s("nativeSignature")
 }
 val steps=remember(day.toString(),p.toString(),frozen?.toString()){
     frozen?.objects() ?: s.planner.steps(day,p)
 }
 if(steps.isEmpty()){GuidedSessionContent { Heading("No hay ejercicios para esta sesión") };return}
 val signature=hash(arr(steps).toString()).toString(16)
 val saved=stored?.takeIf{it.s("nativeSignature")==signature}?:JSONObject()
 var index by remember(signature,sessionKey){mutableIntStateOf(saved.i("index").coerceIn(0,steps.size))}
 var remaining by remember(signature,sessionKey){
     val initialSeconds=steps.getOrNull(index)?.i("seconds")?.coerceAtLeast(0)?:0
     mutableIntStateOf(saved.i("remaining",initialSeconds).coerceIn(0,initialSeconds))
 }
 var running by remember(signature,sessionKey){mutableStateOf(false)}
 var paceStarted by remember(signature,sessionKey,index){mutableLongStateOf(0L)}
 var paceElapsed by remember(signature,sessionKey,index){mutableLongStateOf(0L)}
 var paceInterrupted by remember(signature,sessionKey,index){mutableStateOf(false)}
 fun collectPace(){
     if(paceStarted>0L){paceElapsed+=(SystemClock.elapsedRealtime()-paceStarted).coerceAtLeast(0);paceStarted=0L}
 }
 fun resetPace(){paceStarted=0L;paceElapsed=0L;paceInterrupted=false}
 var cardioClock by remember(signature,sessionKey){mutableStateOf<CardioCountdown?>(null)}
 val cardioNotice=remember(signature,sessionKey){arrayOfNulls<CardioLockNotice>(1)}
 val cardioDisconnect=remember(signature,sessionKey){arrayOfNulls<()->Unit>(1)}
 var mirror by remember(signature,sessionKey){mutableStateOf(saved.b("mirror"))}
 var demoPlaying by remember(signature,sessionKey,index){mutableStateOf(true)}
 fun persist(){
     // Read the mutable state directly: the click may have advanced before a new composition.
     val cursor=obj("nativeSignature" to signature,"index" to index,"remaining" to remaining,
         "mode22" to p.s("blockMode22","exercise"),"mirror" to mirror)
     if(preview){
         if(ui.optionalGuideCursors[sessionKey]?.toString()!=cursor.toString())ui.optionalGuideCursors[sessionKey]=cursor
     }else if(s.readError==null){
         cursor.put("planIdentity",planIdentity).put("planSteps",frozen?:arr(steps))
         val all=s.state.o("guidedSessions")
         if(all.optJSONObject(date)?.toString()==cursor.toString())return
         all.put(date,cursor)
         s.state.put("guidedSessions",all)
         runCatching{s.save()}.onFailure{android.util.Log.w("HunterGuide","No se pudo guardar el punto de reanudación",it)}
     }
 }
 val localDate=LocalDate.now()
 val optionalEligible=preview && reasons.isEmpty()
 val optionalFinished=preview && OptionalRoutineExecution.finished(s,localDate,day)
 val optionalMarks=if(preview)OptionalRoutineExecution.selected(s,localDate,day) else emptySet()

 val activeStep=steps.getOrNull(index)
 val activeCardio=activeStep?.takeIf { it.s("kind")!="rest" }
     ?.let { s.catalog.byId[it.s("id")] }?.takeIf {
         s.catalog.classification(it.id)?.category==Category.CARDIO || it.type=="cardio"
     }
 val lifecycle=LocalLifecycleOwner.current.lifecycle
 fun checkpointCardio(){
     cardioClock?.let { remaining=it.remaining(SystemClock.elapsedRealtime()) }
     persist()
 }
 fun dismissGuideNotice(){
     cardioNotice[0]?.close()
     cardioNotice[0]=null
     cardioDisconnect[0]?.invoke()
     cardioDisconnect[0]=null
 }
 fun pauseGuide(keepNotice:Boolean=false){
     collectPace()
     running=false
     checkpointCardio()
     cardioClock=null
     GuidedCardioNotificationAction.running=false
     if(keepNotice&&remaining>0)cardioNotice[0]?.update(null,remaining)
     else dismissGuideNotice()
 }
 fun startGuide(){
     val exercise=activeCardio
     if(exercise!=null&&remaining>0){
         if(MonarchCardioTimer.active?.paused==false){
             ui.message("Pausa el temporizador del Desafío Monarca antes de iniciar otro cardio.")
             return
         }
         val clock=CardioCountdown(SystemClock.elapsedRealtime(),remaining)
         cardioClock=clock
         if(cardioNotice[0]==null){
             val control=GuidedCardioNotificationAction.connect(s.context) {
                 if(running)pauseGuide(keepNotice=true) else startGuide()
             }
             cardioDisconnect[0]=control.second
             cardioNotice[0]=CardioLockNotice(s.context,CardioLockNotice.GUIDED_ID,exercise.name,
                 clock.endsAt,control.first)
         } else cardioNotice[0]?.update(clock.endsAt)
         GuidedCardioNotificationAction.running=true
     }
     if(!preview && activeStep?.s("kind")=="exercise" && activeStep.s("unit")=="reps" &&
         paceStarted==0L && remaining>0) paceStarted=SystemClock.elapsedRealtime()
     running=true
 }
 val pauseAndSave by rememberUpdatedState(newValue={ pauseGuide() })
 val capture by rememberUpdatedState(newValue={
     if(paceStarted>0||paceElapsed>0)paceInterrupted=true
     if(cardioNotice[0]!=null)checkpointCardio() else pauseGuide()
 })
 DisposableEffect(lifecycle,signature,sessionKey){
     val checkpoint:()->Unit={capture()}
     ui.checkpointVisibleGuide=checkpoint
     val observer=LifecycleEventObserver{_,event->if(event==Lifecycle.Event.ON_PAUSE)checkpoint()}
     lifecycle.addObserver(observer)
     onDispose{
         lifecycle.removeObserver(observer)
         if(ui.checkpointVisibleGuide===checkpoint)ui.checkpointVisibleGuide=null
         pauseAndSave()
     }
 }
 LaunchedEffect(running,index,cardioClock){
     while(running&&remaining>0){
         val clock=cardioClock
         delay(if(clock==null)1000L else 200L)
         if(!running)break
         if(clock==null)remaining-- else remaining=clock.remaining(SystemClock.elapsedRealtime())
         if(remaining==0){running=false;cardioClock=null;dismissGuideNotice();persist();TimerSound.play(s.context)}
     }
 }

 GuidedSessionHeader(preview,day.s("title",day.s("name")),min(index+1,steps.size),steps.size)
 if(index>=steps.size){
     GuidedSessionContent {
         Heading("Secuencia terminada",size=30)
         HText(CompanionDialogue.message(s.profile,LocalVisualTier.current,DialogueContext(
             DialogueMoment.COMPLETED,group=GroupEvolution.sessionGroup(day,s.profile,s.catalog)?:"")),
             size=15,color=LocalHunter.current.muted)
         HNotice(if(preview)"Solo se guardan los ejercicios que confirmaste." else
             "El registro se completa únicamente con las series o misiones que confirmes.")
         if(preview){
             if(optionalFinished) HNotice("✓ Rutina y encuesta final registradas.")
             else if(optionalEligible && OptionalRoutineExecution.allPrimaryDone(s,localDate,day)){
                 HButton("Finalizar rutina · encuesta",Modifier.fillMaxWidth(),primary=true){
                     ui.open("progress-survey",obj("scope" to "routine","date" to localDate.toString(),
                         "routine" to day.copyJson(),"guidedExecution" to true))
                 }
             }else {
                 HNotice("Quedan ejercicios principales sin confirmar. Siguiente no marca un ejercicio como realizado.")
                 HButton("Volver al inicio de la guía",Modifier.fillMaxWidth()){
                     index=0;remaining=steps.first().i("seconds");persist()
                 }
             }
         }
         if(!preview&&date==today()){
             if(s.logs.optJSONObject(date)?.b("complete")==true)HNotice("✓ Sesión ya completada.")
             else HButton(if(s.canFinish(date))"Finalizar sesión · encuesta" else "Revisar y completar sesión",
                 Modifier.fillMaxWidth(),primary=true){
                 if(s.canFinish(date))ui.open("progress-survey",obj("scope" to "daily","date" to date))
                 else ui.open("record",obj("date" to date))
             }
         }
     }
     return
 }
 val step=steps[index]
 val e=s.catalog.byId[step.s("id")]
 val kind=step.s("kind")
 val isExercise=kind=="exercise"
 s.revision.intValue
 val activeLog=s.logs.optJSONObject(date)
 val canRecord=!preview&&date==today()&&activeLog?.b("complete")!=true&&activeLog?.b("pain")!=true
 val itemIndex=step.i("itemIndex",-1)
 val optionalCanRecord=optionalEligible&&!optionalFinished&&isExercise&&e!=null&&
     day.a("items").optJSONObject(itemIndex)?.let{it.s("id")==e.id&&!it.b("archived")&&it.s("progressStatus")!="SKIPPED"}==true
 val recorded=activeLog?.a("items")?.optJSONObject(itemIndex)?.a("actual")
 val needsLoad=isExercise&&canRecord&&e?.let(::guidedExerciseNeedsLoad)==true&&
     (0 until step.i("sets")).any{recorded?.optJSONObject(it)?.b("done")!=true}
 val plannedKg=if(!preview) day.a("items").optJSONObject(itemIndex)?.n("coordinatedLoadKg")
  ?.takeIf{it>0} else null
 var load by rememberSaveable(signature,sessionKey,itemIndex){mutableStateOf(plannedKg?.let(::formatExerciseLoad).orEmpty())}
 fun advance(wholeExercise:Boolean=false){
     resetPace()
     running=false;cardioClock=null;dismissGuideNotice()
     var next=index+1
     if(wholeExercise){
         // Keep the rest before the next exercise, not rests within the sets just confirmed.
         var scan=next
         while(scan<steps.size){
             val candidate=steps[scan]
             if(candidate.s("kind")=="exercise"){
                 if(candidate.i("itemIndex")!=itemIndex)break
                 next=scan+1
             }else if(candidate.s("kind")!="rest")break
             scan++
         }
     }
     while(next<steps.size){
         val candidate=steps[next]
         if(preview||candidate.s("kind")!="exercise")break
         val entry=s.logs.optJSONObject(date)?.a("items")?.optJSONObject(candidate.i("itemIndex"))
         if(entry?.a("actual")?.optJSONObject(candidate.i("setIndex"))?.b("done")!=true)break
         next++
     }
     index=next;remaining=steps.getOrNull(next)?.i("seconds")?:0;persist()
 }
 val summary=when(kind){
     "exercise"->"Serie ${step.i("setIndex")+1} de ${step.i("sets")} · ${step.i("target")} ${if(step.s("unit")=="sec")"segundos" else "repeticiones"}${if(e?.sides==true)" por lado" else ""}"
     "rest"->"Intervalo de recuperación"
     else->"${step.i("seconds")} segundos"
 }
 val title=if(kind=="preparation"||kind=="cooldown") e?.name?:step.s("label") else step.s("label")
 key(index){
     GuidedSessionContent {
         val stage: @Composable () -> Unit = {
             GuidedSessionStep(title,summary,kind)
             if(e!=null)GuidedSessionDemo(e,s.catalog,mirror,demoPlaying){demoPlaying=!demoPlaying}
         }
         val controls: @Composable () -> Unit = {
         GuidedSessionTimer(remaining,step.i("seconds"),running,emphasized=kind=="rest",orientative=isExercise&&step.s("unit")=="reps",
             onToggle={if(running)pauseGuide(keepNotice=true) else startGuide()},
             onRestart={resetPace();running=false;cardioClock=null;dismissGuideNotice();remaining=step.i("seconds");persist()})
         if(e!=null){
             var showGuide by remember { mutableStateOf(false) }
             Row(Modifier.fillMaxWidth(),horizontalArrangement=Arrangement.spacedBy(8.dp)){
                 GuidedSessionButton(if(mirror)"Espejo ✓" else "Espejo",GuidedSessionGlyph.MIRROR,Modifier.weight(1f)){
                     mirror=!mirror
                 }
                 if(isExercise)GuidedSessionButton(if(showGuide)"Ocultar indicaciones" else "Indicaciones",GuidedSessionGlyph.BOOK,
                     Modifier.weight(1.4f)){showGuide=!showGuide}
             }
             if(isExercise){
                 val context = LocalContext.current
                 val clips = remember(context, e.id, s.catalog) { ExerciseMotions.loadClips(context, e, s.catalog) }
                 if (clips == null) ExerciseTechniquePanel(e)
                 else clips.forEach { ExerciseTechniquePanel(e,it.motion,it.sourceId) }
             }
             if(isExercise&&showGuide)HNotice(CompanionDialogue.message(s.profile,LocalVisualTier.current,
                 DialogueContext(DialogueMoment.EXERCISE,group=e.type,exercise=e.name,
                     target=step.i("target"),set=step.i("setIndex")+1,sets=step.i("sets"),
                     seconds=step.s("unit")=="sec",cue=e.raw.s("cue"))))
         }else if(kind=="rest"){
             steps.getOrNull(index+1)?.takeIf { it.s("kind")=="exercise" }?.let { next ->
                 GuidedSessionNext(next.s("label"),"Serie ${next.i("setIndex")+1} de ${next.i("sets")}",
                     s.catalog.byId[next.s("id")],s.catalog,mirror)
             }
         }
         }
         if(e!=null) HunterWindowSections(minimumWidth=552,firstFraction=.54f,spacing=8,
             first=stage,second=controls)
         else { stage(); controls() }
     }
 }
 GuidedSessionFooter {
     val recording: @Composable () -> Unit = {
     if(optionalCanRecord){
         val done=itemIndex in optionalMarks
         GuidedSessionButton(if(done)"Realizado · continuar" else "Completar y registrar",GuidedSessionGlyph.RECORD,Modifier.fillMaxWidth(),primary=true){
             pauseGuide()
             ui.attempt{
                 if(!done)OptionalRoutineExecution.mark(s,localDate,day,itemIndex,true)
                 advance(wholeExercise=true)
             }
         }
     }
     if(isExercise&&canRecord&&e!=null){
         if(needsLoad)HInput(load,{load=it},"Carga utilizada (kg)",
             Modifier.testTag("guided-record-load"),number=true)
         GuidedSessionButton("Completar y registrar",GuidedSessionGlyph.RECORD,Modifier.fillMaxWidth(),primary=true){
             pauseGuide()
             ui.attempt{
                 s.completeGuidedExercise(date,itemIndex,e.id,load.trim().replace(',','.').toDoubleOrNull(),paceElapsed.takeIf{it>0&&!paceInterrupted},step.i("setIndex",-1))
                 advance(wholeExercise=true)
             }
         }
     }
     }
     val navigation: @Composable () -> Unit = {
     Row(Modifier.fillMaxWidth(),horizontalArrangement=Arrangement.spacedBy(8.dp)){
         GuidedSessionButton("Anterior",GuidedSessionGlyph.BACK,Modifier.weight(1f),enabled=index>0){
             resetPace();running=false;cardioClock=null;dismissGuideNotice();index--;remaining=steps[index].i("seconds");persist()
         }
         GuidedSessionButton("Siguiente",GuidedSessionGlyph.NEXT,Modifier.weight(1.4f),primary=!isExercise||(!canRecord&&!optionalCanRecord)){
             advance()
         }
     }
     if(canRecord){
         GuidedSessionButton("Detener por molestias",GuidedSessionGlyph.STOP,Modifier.fillMaxWidth(),
             ink=if(LocalHunter.current.isLight) Color(0xFF9A2543) else Color(0xFFFF8A9C)){
             running=false
             ui.open("pain",obj("date" to date))
         }
     }
     }
     if(optionalCanRecord||(isExercise&&canRecord&&e!=null))
         HunterWindowSections(minimumWidth=552,spacing=6,first=recording,second=navigation)
     else navigation()
 }
}
