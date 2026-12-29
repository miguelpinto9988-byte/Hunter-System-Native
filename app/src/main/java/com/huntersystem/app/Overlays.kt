package com.huntersystem.app

import android.os.SystemClock
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.selection.toggleable
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.*
import androidx.compose.ui.unit.*
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.text.style.TextAlign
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

@Composable fun OverlayRoot(ui:NativeUi,overlay:Overlay){val c=LocalHunter.current
 val tutorialWindow=ui.tutorialWindowExpected(overlay.type)
 HunterAtmosphereDialog(onDismissRequest={if(tutorialWindow)ui.previousTutorialStep() else ui.back()},properties=DialogProperties(usePlatformDefaultWidth=false,decorFitsSystemWindows=true)){
 val landscape=LocalHunterLandscape.current
 val guided=overlay.type=="session"
 // Compact content windows (including both goals dialogs) wrap their own height.
 // Guided sessions and other full-screen flows retain the existing sizing.
 val goalWindow=overlay.type in setOf("goal-edit","delete-goal")
 val autoHeight=goalWindow||overlay.type in setOf("routine","mission","record","custom")
 val frameTag=if(overlay.type=="routine")"routine-detail-frame" else "${overlay.type}-detail-frame"
 BoxWithConstraints(if(tutorialWindow)Modifier.fillMaxSize() else Modifier,contentAlignment=Alignment.Center){
 val short=(landscape||goalWindow) && maxHeight<480.dp
 val side=if(short)8.dp else 16.dp
 val edge=if(short)4.dp else 10.dp
 val shell=when {
    autoHeight->Modifier.padding(horizontal=if(short)side else if(overlay.type=="routine")20.dp else 12.dp,vertical=edge)
     .widthIn(max=(if(goalWindow)620 else if(landscape)hunterWindowWidthLimit(overlay.type) else 760).dp)
     .fillMaxWidth()
     .heightIn(max=(maxHeight*.96f-edge*2).coerceAtLeast(1.dp))
    landscape->Modifier.padding(horizontal=side,vertical=edge)
     .widthIn(max=hunterWindowWidthLimit(overlay.type).dp).fillMaxWidth()
     .heightIn(max=(maxHeight-edge*2).coerceAtLeast(1.dp))
     .then(if(guided)Modifier.fillMaxHeight() else Modifier)
    else->Modifier.fillMaxWidth().fillMaxHeight(.96f).padding(horizontal=10.dp,vertical=8.dp)
 }
 Box(shell.hunterSystemWindowFrame().then(if(autoHeight)Modifier.testTag(frameTag) else Modifier)
  .then(if(tutorialWindow)Modifier.clearAndSetSemantics{} else Modifier)){
 val inset=if(short||overlay.type=="routine")10.dp else if(autoHeight)12.dp else if(landscape)20.dp else 16.dp
 Column((if((!landscape&&!autoHeight)||guided)Modifier.fillMaxSize() else Modifier.fillMaxWidth()).padding(inset)){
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
 Column(Modifier.weight(1f,fill=!landscape&&!autoHeight).fillMaxWidth().verticalScroll(scroll)
    .padding(top=if(short||autoHeight)8.dp else 18.dp,bottom=if(short||autoHeight)10.dp else 20.dp),
    verticalArrangement=Arrangement.spacedBy(if(overlay.type=="routine")6.dp else if(short||autoHeight)10.dp else 16.dp)){key(overlay.type,overlay.data.toString()){when(overlay.type){
 "exercise"->ExerciseDetail(ui,overlay.data.s("id"),overlay.data.b("originalCatalog"))
 "monarch-boss"->MonarchBossScreen(ui,overlay.data)
 "monarch-boss-exercise"->MonarchBossExercise(ui,overlay.data)
 "mission"->MissionContent(ui,overlay.data.s("date",today()))
 "mission-calendar"->MonarchProgressHubContent(ui)
 "progress-stats"->MonarchProgressStatistics(ui)
 "progress-survey"->ProgressSurveyScreen(ui,overlay.data)
 "record"->SessionRecord(ui,overlay.data.s("date",today()))
 "series"->SeriesEditor(ui,overlay.data)
 "routine"->RoutineDetail(ui,overlay.data.s("id"))
 "assign"->AssignRoutine(ui,overlay.data.s("id"))
 "custom","routine-editor"->CustomEditor(ui,overlay.type,overlay.data)
 "academy"->Academy(ui)
 "guide"->GuideDetail(ui,overlay.data.i("index"))
 "body"->BodyLibrary(ui)
 "coach"->CoachPanel(ui)
 "reminders"->ReminderPanel(ui)
 "goal-edit"->GoalEditor(ui,overlay.data)
 "delete-goal"->{
  Heading("Eliminar objetivo")
  HText(overlay.data.s("title",overlay.data.s("text")))
  HButton("Eliminar",primary=true){
   ui.attempt{
    val id=overlay.data.s("id")
    ui.store.removeGoal(id)
    ui.back()
    // Deleting from an editor must not return to a stale draft for the removed ID.
    if(ui.stack.lastOrNull()?.let{it.type=="goal-edit"&&it.data.s("id")==id}==true)ui.back()
   }
  }
 }
 "confirm-import"->{
  Heading("Restaurar copia")
  HText("Se sustituirá el guardado de este dispositivo por el contenido de la copia seleccionada.")
  HText("Perfil: ${overlay.data.o("profile").s("name")} · ${overlay.data.o("logs").length()} registros")
  HButton("Restaurar esta copia",primary=true){
   ui.attempt{
    val previousAlarmIds=HunterAlarms.list(ui.store).map{it.id}.toSet()
    ui.store.restore(overlay.data)
    HunterAlarms.sync(ui.store)
    val restoredAlarmIds=HunterAlarms.list(ui.store).map{it.id}.toSet()
    for(id in previousAlarmIds-restoredAlarmIds)HunterAlarms.cancel(ui.store.context,id)
    ui.stack.clear()
    ui.go(if(ui.store.profile==null)"profile" else "home")
    ui.message("Copia restaurada")
   }
  }
 }
 "saved"->{Heading(overlay.data.s("title"));HNotice(overlay.data.s("body"));HButton("Continuar",Modifier.fillMaxWidth(),primary=true){ui.back()}}
 "pain"->{Heading("Detener por molestias");HNotice("Si aparece dolor nuevo o empeoran las molestias, detén la sesión y actualiza las zonas y restricciones de tu perfil.");var note by rememberSaveable{mutableStateOf("")};HInput(note,{note=it},"Anota lo que sentiste",multiline=true);HButton("Detener y guardar",primary=true){ui.attempt{ui.store.pain(overlay.data.s("date",today()),note);ui.stack.clear();ui.go("plan")}}}
 "history"->HistoryDetail(ui,overlay.data.s("date"))
 "review"->ReviewPanel(ui)
 else->HNotice("Selecciona una sección para continuar.")
 }}}
 }
 }}
 // Render inside the real Dialog window so its own root coordinates, focus
 // and pointer blocker are correct. No imitation of the application's modal.
 if(tutorialWindow)HunterTutorialOverlay(ui,Modifier.matchParentSize())
 }}}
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
@Composable fun RoutineDetail(ui:NativeUi,id:String) {
 val s=ui.store
 val r=ui.routine(id)?:return
 val c=LocalHunter.current
 val p=routineExecutionProfile(s.adjusted(),r)
 val day=LocalDate.now()
 val rows=r.a("items").objects()
 s.revision.intValue
 val repository=remember(s){MonarchProgressRepository(s)}
 val finished=OptionalRoutineExecution.finished(s,day,r)
 val marks=OptionalRoutineExecution.selected(s,day,r)
 val reasons=repository.optionalRoutineBlockers(r)
 val eligible=reasons.isEmpty()
 val required=OptionalRoutineExecution.requiredPrimaryIndices(r)
 val completed=required.count{it in marks}
 val ready=eligible&&!finished&&OptionalRoutineExecution.allPrimaryDone(s,day,r)
 val reward=optionalRoutineRewardPreview(s,r)
 val earned=s.state.o("hunterXpV1").o("awards").o("optional:$day:${r.s("id")}").i("xp")
 val status=when {
    finished->"COMPLETADA"
    !eligible->"REVISAR SEGURIDAD"
    ready->"LISTA PARA FINALIZAR"
    marks.isNotEmpty()->"EN CURSO"
    else->"PENDIENTE"
 }
 HPanel(padding=8,decor=false) {
   Column(Modifier.fillMaxWidth(),verticalArrangement=Arrangement.spacedBy(2.dp)){
    Row(Modifier.fillMaxWidth(),horizontalArrangement=Arrangement.SpaceBetween,
        verticalAlignment=Alignment.CenterVertically) {
        Eyebrow(r.s("category").uppercase(),Modifier.weight(1f))
        HunterMissionStatus(status,warning=!eligible&&!finished)
    }
    Heading(r.s("name"),size=20)
    val minutes=routineDisplayMinutes(s,r,p)
    val learnedMinutes=routineLearnedMinutes(r)
    HText("≈ $minutes min · ${rows.size} ejercicios",Modifier.testTag("routine-detail-minutes"),size=15,bold=true)
    if(learnedMinutes>minutes)HText("Según tu ritmo: ≈ $learnedMinutes min",size=12,color=c.muted)
    when {
        finished&&earned>0->HText("Recompensa obtenida: +$earned XP",size=14,bold=true,color=c.accent)
        finished->HText("Rutina registrada · sin XP adicional",size=14,color=c.muted)
        reward!=null&&reward>0&&eligible->HText("Recompensa: +$reward XP",size=14,bold=true,color=c.accent)
        else->HText("Sin XP adicional disponible",size=14,color=c.muted)
    }
    HText("$completed de ${required.size} "+
        (if(required.size==rows.size)"realizados" else "principales realizados"),
        size=14,bold=true,color=c.accent)
    if(r.b("coordinatedTimeLimitedByDose")||r.b("bodyMapCompatibleShortfall"))
        r.s("description").takeIf{it.isNotBlank()}?.let{HText(it,size=13,color=c.muted)}
   }
 }
 val phase=if(r.b("unifiedPlanning"))null else s.planner.phase(rows,p)
 // Warm-up and cooldown retain the actual planner-prescribed phase and duration.
 if(phase!=null)HPanel(onClick={ui.open("exercise",obj("id" to phase.id))},padding=10,decor=false){
    HText("Calentamiento progresivo · ${phase.name}",size=15,bold=true)
    HText("${s.planner.phaseSeconds(p)} s",size=13,color=c.muted)
 }
 Row(Modifier.fillMaxWidth(),verticalAlignment=Alignment.CenterVertically,
    horizontalArrangement=Arrangement.spacedBy(9.dp)) {
    Box(Modifier.width(3.dp).height(36.dp).clip(RoundedCornerShape(2.dp)).background(c.accent))
    Column(Modifier.weight(1f)) {
        Heading("Ejercicios de la rutina",size=20)
        HText("Toca un ejercicio para ver su ficha · Marca al completar",size=12,color=c.muted)
    }
 }
 HunterWindowHeaderDivider()
 val visible=rows.withIndex().filter{s.catalog.byId[it.value.s("id")]!=null}
 val rests=visible.map{it.value.i("rest",s.planner.rest(p))}.distinct()
 val commonRest=rests.singleOrNull()
 if(commonRest!=null)HText("Descanso: $commonRest s",size=14,bold=true)
 else if(visible.isNotEmpty())HText("Descanso indicado por ejercicio",size=14,color=c.muted)
 HPanel(padding=6,decor=false) {
   Column(Modifier.fillMaxWidth()){
    Row(Modifier.fillMaxWidth(),verticalAlignment=Alignment.CenterVertically) {
        Spacer(Modifier.weight(1f))
        val timed=visible.any{(_,item)->item.s("unit",s.catalog.byId.getValue(item.s("id")).unit)=="sec"}
        HText(if(timed)"Series × reps/s" else "Series × reps",Modifier.width(89.dp),
            size=11,color=c.muted,textAlign=TextAlign.Center)
        Box(Modifier.width(1.dp).height(16.dp).background(c.line))
        HText("Hecho",Modifier.width(48.dp),size=12,color=c.muted,textAlign=TextAlign.Center)
    }
    visible.forEach{(index,item)->
        val e=s.catalog.byId.getValue(item.s("id"))
        val checked=index in marks
        val enabled=eligible&&!finished&&!item.b("archived")&&item.s("progressStatus")!="SKIPPED"
        Box(Modifier.fillMaxWidth().height(1.dp).background(c.line))
        Row(Modifier.fillMaxWidth(),verticalAlignment=Alignment.CenterVertically) {
            Column(Modifier.weight(1f)) {
                MissionCompactExerciseName(e,Modifier.fillMaxWidth().testTag("routine-exercise-view-$index")){
                    ui.open("exercise",obj("id" to e.id))
                }
                if(commonRest==null)HText("Descanso: ${item.i("rest",s.planner.rest(p))} s",
                    size=12,color=c.muted)
                if(item.b("archived"))HText(item.s("archiveReason","Ejercicio archivado"),
                    size=12,color=c.muted)
                else if(item.s("progressStatus")=="SKIPPED")HText("Omitido",size=12,color=c.muted)
            }
            HText(compactMissionDose(item,e),Modifier.width(89.dp).padding(horizontal=2.dp),
                size=13,bold=true,textAlign=TextAlign.Center)
            Box(Modifier.width(1.dp).height(28.dp).background(c.line))
            // The one right-hand checkbox uses the original optional-routine marks.
            // It never adds series or load evidence to the daily mission log.
            val shape=RoundedCornerShape(6.dp)
            Box(Modifier.size(48.dp)
                .toggleable(value=checked,enabled=enabled,role=Role.Checkbox,
                    onValueChange={done->ui.attempt{OptionalRoutineExecution.mark(s,day,r,index,done)}})
                .testTag("routine-exercise-done-$index")
                .semantics {
                    contentDescription="Realizado: ${e.name}"
                    stateDescription=if(checked)"Completado" else "Pendiente"
                },contentAlignment=Alignment.Center) {
                Box(Modifier.size(24.dp).clip(shape)
                    .background(if(checked)c.accent else c.input)
                    .monarchOutline(shape,active=checked,enabled=enabled),
                    contentAlignment=Alignment.Center) {
                    if(checked)HText("✓",size=18,color=c.onAccent,bold=true)
                }
            }
        }
    }
   }
 }
 if(phase!=null)HNotice("Cierre suave · ${phase.name} · ${s.planner.phaseSeconds(p)} s")
 if(reasons.isNotEmpty())HNotice("No se puede iniciar esta rutina:\n"+reasons.joinToString("\n"){"· $it"})
 HButton("Ver sesión paso a paso",Modifier.fillMaxWidth(),primary=!ready&&!finished){
    ui.open("session",obj("routineId" to id))
 }
 if(finished)HNotice("✓ Rutina registrada.")
 else if(ready)HButton("Finalizar rutina",Modifier.fillMaxWidth(),primary=true){
    finishOptionalRoutine(ui,day,r)
 }
}
@Composable fun AssignRoutine(ui:NativeUi,id:String){val r=ui.routine(id)?:return;var date by remember{mutableStateOf(today())};Heading("Usar esta rutina",size=35);HText(r.s("name"),bold=true);HText("Los ejercicios y cantidades mostrados se copiarán a la fecha elegida.",size=17,color=LocalHunter.current.muted);HSelect("Fecha",date,(0L..20L).map{val d=plus(today(),it);d to "$d${if(it==0L)" · Hoy" else ""}"}){date=it};for(x in r.a("items").objects())HText("${ui.store.catalog.byId[x.s("id")]?.name} · ${x.i("sets")} × ${x.i("target")}",size=16);HButton("Confirmar asignación",Modifier.fillMaxWidth(),primary=true){ui.attempt{ui.store.assign(r,date);ui.stack.clear();ui.go("plan");ui.message("Rutina asignada a $date")}}}
@Composable fun ColumnScope.SessionPlayer(ui:NativeUi,data:JSONObject){
 val s=ui.store
 val date=data.s("date",today())
 val preview=data.has("routineId")
 val sessionKey=if(preview)"$date|${data.s("routineId")}" else date
 val day=if(preview)ui.routine(data.s("routineId"))?:return else s.day(date)
 val p=if(preview)routineExecutionProfile(s.adjusted(),day) else s.adjusted()
 val repository=remember(s){MonarchProgressRepository(s)}
 s.revision.intValue
 val reasons=(if(preview)repository.optionalRoutineBlockers(day) else day.a("items").objects().flatMap{item->s.catalog.byId[item.s("id")]?.let{s.rules.missionReasons(it,p,item)}?:listOf("Ejercicio desconocido")}) + listOfNotNull(LongRoutineCompletion.playbackBlocker(s.planner,day,p))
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
             if(optionalFinished) HNotice("✓ Rutina registrada.")
             else if(optionalEligible && OptionalRoutineExecution.allPrimaryDone(s,localDate,day)){
                 HButton("Finalizar rutina",Modifier.fillMaxWidth(),primary=true){
                     finishOptionalRoutine(ui,localDate,day)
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

