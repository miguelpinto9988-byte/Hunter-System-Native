package com.huntersystem.app

import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.*
import androidx.compose.ui.unit.*
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.testTagsAsResourceId
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.draw.clip
import androidx.compose.ui.window.*
import androidx.lifecycle.*
import androidx.lifecycle.compose.LocalLifecycleOwner
import kotlinx.coroutines.*
import org.json.JSONObject
import org.json.JSONArray
import java.time.LocalDate
import kotlin.math.*

@Composable fun OverlayRoot(ui:NativeUi,overlay:Overlay){val c=LocalHunter.current;Dialog(onDismissRequest={ui.back()},properties=DialogProperties(usePlatformDefaultWidth=false,decorFitsSystemWindows=true)){
 val frame=if(overlay.type=="session")GuidedSessionFrame else RoundedCornerShape(HunterDesignSystem.Dimensions.cornerDialog)
 Box(Modifier.fillMaxWidth().fillMaxHeight(.96f).padding(horizontal=10.dp,vertical=8.dp).clip(frame).background(Brush.verticalGradient(listOf(c.surface,c.panel))).monarchOutline(frame,active=overlay.type=="session")){
 HunterFlatBackground(Modifier.matchParentSize())
 Column(Modifier.fillMaxSize().padding(16.dp)){
 if(overlay.type=="session"){
  GuidedSessionToolbar(onBack={ui.back()},onClose={ui.stack.clear()})
 }else if(overlay.type=="monarch-boss"||overlay.type=="monarch-boss-exercise"){
  Row(Modifier.fillMaxWidth(),horizontalArrangement=Arrangement.SpaceBetween,verticalAlignment=Alignment.CenterVertically){
   HButton("‹"){ui.back()}
   HText("Misiones Monarca",bold=true)
   Image(painterResource(R.drawable.launcher_sello_ascenso),null,Modifier.size(34.dp).clip(RoundedCornerShape(8.dp)))
  }
 }else{
  Row(Modifier.fillMaxWidth(),horizontalArrangement=Arrangement.SpaceBetween,verticalAlignment=Alignment.CenterVertically){HButton("‹"){ui.back()};OriginalSvg("decor/crest.svg",Modifier.width(72.dp).height(22.dp),accent=c.hex("accent"),metal=c.hex("metal26"),ornament=c.hex("ornament26"));HButton("×"){ui.stack.clear()}}
 }
 if(overlay.type in listOf("confirm-finish","delete-goal","confirm-import")){
    Row(Modifier.fillMaxWidth().padding(vertical=10.dp),
       verticalAlignment=Alignment.CenterVertically,
       horizontalArrangement=Arrangement.spacedBy(12.dp)){
       HunterPngIcon("warning",Modifier.size(62.dp),"Advertencia")
       Column(Modifier.weight(1f)){
          Heading("¿Estás seguro?",size=25)
          HText("Revisa la acción antes de confirmar.",size=14,color=c.muted)
       }
    }
 }
 if(overlay.type=="session"){
  key(overlay){SessionPlayer(ui,overlay.data)}
 }else{
 val scroll = if(overlay.type.startsWith("monarch-boss")) key(overlay) { rememberScrollState() } else rememberScrollState()
 Column(Modifier.weight(1f).fillMaxWidth().verticalScroll(scroll)
    .padding(top=18.dp,bottom=20.dp),
    verticalArrangement=Arrangement.spacedBy(16.dp)){key(overlay){when(overlay.type){
 "exercise"->ExerciseDetail(ui,overlay.data.s("id"),overlay.data.b("originalCatalog"))
 "monarch-boss"->MonarchBossScreen(ui,overlay.data)
 "monarch-boss-exercise"->MonarchBossExercise(ui,overlay.data)
 "mission"->{val date=overlay.data.s("date",today());Eyebrow(date);MissionContent(ui,date)}
 "mission-calendar"->{Eyebrow("CALENDARIO DE MISIONES");Heading("Selecciona una fecha",size=28);MonarchMissionsCalendar(ui)}
 "confirm-finish"->{
   val date=overlay.data.s("date",today())
   val log=ui.store.logs.optJSONObject(date)
   Heading("Confirmar misión",size=30)
   HNotice("Se registrará esta sesión como completada. Comprueba que marcaste únicamente las actividades realizadas y consignaste el esfuerzo.")
   HText("Fecha: $date · RPE global: "+(if(overlay.data.i("rpe") in 1..10)
     overlay.data.i("rpe").toString()+"/10" else "sin registrar"),size=16)
   val rated=overlay.data.o(MonarchLegacyHistory.CATEGORY_EFFORTS).entries().count { (_,value) ->
       ((value as? Number)?.toInt() ?: 0) in 1..10
   }
   if(rated>0)HText("Valoraciones por categoría: $rated",size=16)
   HButton("VOLVER AL REGISTRO",Modifier.fillMaxWidth()){ui.back()}
   HButton("CONFIRMAR Y GUARDAR",Modifier.fillMaxWidth(),primary=true,
     enabled=date==today() && log!=null && !log.b("complete") && !log.b("pain")) {
       ui.attempt {
         val s=ui.store
         s.feedback(date,overlay.data.i("rpe"),overlay.data.s("notes"),overlay.data.optJSONObject(MonarchLegacyHistory.CATEGORY_EFFORTS))
         val current=s.logs.optJSONObject(date) ?: error("No se encontró el registro")
         current.put("fatigue",overlay.data.b("fatigue"))
         s.save()
         s.finish(date)
         ui.stack.clear()
         ui.open("saved",obj(
             "title" to "Misión completada",
             "body" to "Tu sesión y su progreso se guardaron en este dispositivo."
         ))
       }
     }
 }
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
 "pain"->{Heading("Detener por molestias");HNotice("Si aparece dolor nuevo o empeoran las molestias, detén la sesión y actualiza las zonas y restricciones de tu perfil.");var note by remember{mutableStateOf("")};HInput(note,{note=it},"Anota lo que sentiste",multiline=true);HButton("Detener y guardar",primary=true){ui.attempt{ui.store.pain(overlay.data.s("date",today()),note);ui.stack.clear();ui.go("plan")}}}
 "history"->HistoryDetail(ui,overlay.data.s("date"))
 "review"->ReviewPanel(ui)
 else->HNotice("Selecciona una sección para continuar.")
 }}}
 }
 }}}}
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
 MonarchExerciseStage(e,s.catalog,mirror,height=360,play=play,reset=replayRevision,
  onPlaybackAvailable={demoPlayable=it},
  onPlaybackCompleted=if(isFiniteDemo) ({ finished: Boolean -> finiteFinished=finished }) else null)
 if(reviewing || archived) return
 if(e.raw.a("instructions").length()==0&&e.raw.s("steps").isNotBlank())
  HPanel(decor=false,padding=16){Heading("Ejecución",size=25);HText(e.raw.s("steps"),size=17)}
 for((key,label)in listOf("setup" to "Preparación","instructions" to "Ejecución","commonErrors" to "Errores comunes","initialDose" to "Dosis inicial","control" to "Control","breath" to "Respiración","tempo" to "Ritmo","muscles" to "Músculos implicados","cue" to "Punto clave")){val text=if(key=="instructions")e.raw.a(key).strings().mapIndexed{i,t->"${i+1}. $t"}.joinToString("\n") else e.raw.s(key);if(text.isNotBlank())HPanel(decor=false,padding=16){Heading(label,size=25);HText(text,size=17)}}
 performanceProgressions[e.oldFamily]?.let { progression ->
  HPanel(decor=false,padding=16) {
   Heading("Progresión",size=25)
   HText(progression.guidance,size=17)
   for (next in progression.nextIds.mapNotNull(s.catalog::originalExercise)) HButton(next.name,Modifier.fillMaxWidth()) {
    ui.open("exercise",obj("id" to next.id,"originalCatalog" to true))
   }
  }
 }
 e.raw.s("catalogProgression", e.raw.s("progressionV4120")).takeIf{it.isNotBlank()}?.let{ HPanel(decor=false,padding=16){Heading("Progresión técnica",size=25);HText(it,size=17)} }
 if(s.catalog.technicalOnly(e) || e.raw.b("requiresSupervision"))HNotice("Practica esta habilidad con supervisión técnica.")
 if(e.sides)HNotice("Realiza la cantidad indicada en cada lado. El registro especifica si corresponde a un lado o a ambos.")
 if(s.profile!=null){val reasons=s.rules.reasons(e,s.adjusted());HPanel(decor=false,padding=16){Heading("Compatibilidad con tu perfil",size=26);HText(if(reasons.isEmpty())"Incluido por los filtros del perfil actual" else reasons.joinToString("\n"){"· $it"},size=16)}}
}
@Composable fun SessionRecord(ui:NativeUi,date:String){val s=ui.store;val l=remember(date){runCatching{s.log(date)}.getOrNull()};if(l==null){HNotice("El registro está disponible en la fecha de hoy.");return};val closed=l.b("complete")||l.b("pain");var rpe by remember(date){mutableStateOf(l.i("rpe").toString())};var notes by remember(date){mutableStateOf(l.s("notes"))};var fatigue by remember(date){mutableStateOf(l.b("fatigue"))};// La navegación no guarda valoraciones ni observaciones implícitamente.
 Eyebrow("REGISTRO DETALLADO · $date");Heading("Cada serie cuenta.")
 HText(CompanionDialogue.message(s.profile,LocalVisualTier.current,DialogueContext(
  DialogueMoment.SURVEY,group=l.s("trainingGroup"),rpe=l.i("rpe"),fatigue=fatigue)),
  size=15,color=LocalHunter.current.muted)
 HNotice("Confirma únicamente lo que hayas realizado. Marcar la misión no añade series ni cantidades a este registro.")
 for((i,x)in l.a("items").objects().withIndex()){val e=s.catalog.byId[x.s("id")]?:continue;HPanel(padding=15){Heading(e.name,size=27);if(x.b("archived"))HNotice(x.s("archiveReason"));HText("${x.i("sets")} × ${x.i("target")} ${if(x.s("unit",e.unit)=="sec")"s" else "repeticiones"}${if(e.sides)" por lado" else ""}",size=15);for(si in 0 until x.i("sets")){val actual=x.a("actual").optJSONObject(si);Row(Modifier.fillMaxWidth(),verticalAlignment=Alignment.CenterVertically,horizontalArrangement=Arrangement.spacedBy(10.dp)){HText("${if(actual?.b("done")==true)"✓" else "○"} Serie ${si+1}",Modifier.weight(1f),size=17);HText(if(actual?.b("done")==true)"${actual.n("value")} ${if(x.s("unit",e.unit)=="sec")"s" else "rep"} · ${actual.n("kg")} kg" else "Pendiente",size=15,color=LocalHunter.current.muted);if(!closed&&!x.b("archived"))HButton("Registrar"){ui.open("series",obj("date" to date,"itemIndex" to i,"setIndex" to si))}}}}}
 if(!closed){
  val choices=listOf("0" to "Sin valorar")+(1..10).map{it.toString() to "$it / 10"}
  val planCategories=l.a("items").objects().filterNot{it.b("archived")}.mapNotNull{
   s.catalog.classification(it.s("id"))?.category
  }.distinct()
  val mixed=planCategories.size>1
  val categories=MonarchLegacyHistory.categoriesWithWork(l,s.catalog)
  val ratings=remember(date){mutableStateMapOf<String,String>().apply{
   for((code,score)in l.o(MonarchLegacyHistory.CATEGORY_EFFORTS).entries())put(code,score.toString())
  }}
  fun categoryRatings():JSONObject?=if(!mixed)null else JSONObject().apply{
   for(category in categories)put(category.code,ratings[category.code]?.toIntOrNull()?:0)
  }
  HSelect(if(mixed)"Esfuerzo global (opcional)" else "Esfuerzo percibido · RPE (opcional)",rpe,choices){rpe=it}
  if(mixed&&categories.isNotEmpty()){
   HText("Puedes valorar cada categoría por separado (opcional). El esfuerzo global no se les asigna.",size=15,color=LocalHunter.current.muted)
   for(category in categories){
    val label=when(category.code){
     "tren_superior"->"Tren superior";"tren_central"->"Tren central";"tren_inferior"->"Tren inferior"
     "movilidad"->"Movilidad";else->"Cardio"
    }
    HSelect("Esfuerzo · $label",ratings[category.code]?:"0",choices){ratings[category.code]=it}
   }
  }
  HInput(notes,{notes=it},"Notas del día",multiline=true)
  HCheck("He sentido fatiga",fatigue){fatigue=!fatigue}
  HButton("Guardar registro parcial",Modifier.fillMaxWidth()){ui.attempt{
   s.feedback(date,rpe.toIntOrNull()?:0,notes,categoryRatings());l.put("fatigue",fatigue);s.save()
   ui.message("Registro parcial guardado")
  }}
  HButton("Completar sesión",Modifier.fillMaxWidth(),primary=true){
   ui.open("confirm-finish",obj(
     "date" to date,
     "rpe" to (rpe.toIntOrNull()?:0),
     "notes" to notes.take(3000),
     "fatigue" to fatigue,
     MonarchLegacyHistory.CATEGORY_EFFORTS to categoryRatings()
   ))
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
 var amount by remember(date,itemIndex,setIndex){mutableStateOf(number(a.n("value",x.n("target"))))}
 var load by remember(date,itemIndex,setIndex){mutableStateOf(a.n("kg").takeIf{it>0}?.let(::number).orEmpty())}
 val loadUnit=NativeLoadReferences.unit(e)
 var machine by remember(date,itemIndex,setIndex){mutableStateOf(
  NativeLoadReferences.recordedEquipment(a)?:NativeLoadReferences.rememberedEquipment(x))}
 var nextWeight by remember(date,itemIndex,setIndex){mutableStateOf(NativeLoadReferences.recordedStep(a)?.let(::number).orEmpty())}
 var loadEdited by remember(date,itemIndex,setIndex){mutableStateOf(false)}
 val revision=s.revision.intValue
 val efforts=remember(s,revision){if(loadUnit==null)emptyList() else MonarchProgressRepository(s).efforts()}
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
 if(loadUnit!=null&&reference!=null){
  LoadRecommendationCard(reference,loadUnit,canFill=!a.b("done") && !x.b("archived") &&
   !l.b("complete") && !l.b("pain") && !l.b("interrupted")){
   load=number(it)
   loadEdited=true
   // The optional inventory input must still be greater than the performed load.
   if(nextWeight.replace(',','.').toDoubleOrNull()?.let{ next -> next<=it }==true)nextWeight=""
  }
 }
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
@Composable fun RoutineDetail(ui:NativeUi,id:String){val s=ui.store;val r=ui.routine(id)?:return;Eyebrow(r.s("category"));Heading(r.s("name"),size=35);HText(r.s("description"),size=17,color=LocalHunter.current.muted);HText("≈ ${s.planner.minutes(r,s.adjusted())} min · ${r.a("items").length()} ejercicios",size=16);val phase=if(r.b("unifiedPlanning")) null else s.planner.phase(r.a("items").objects(),s.adjusted());if(phase!=null)HPanel(onClick={ui.open("exercise",obj("id" to phase.id))},padding=15){HText("Calentamiento progresivo · ${phase.name}",bold=true);HText("${s.planner.phaseSeconds(s.adjusted())} s",size=15)}
 for(x in r.a("items").objects()){val e=s.catalog.byId[x.s("id")]?:continue;HPanel(onClick={ui.open("exercise",obj("id" to e.id))},padding=16){Heading(e.name,size=26);HText("${x.i("sets")} × ${x.i("target")} ${if(x.s("unit",e.unit)=="sec")"segundos" else "repeticiones"}${if(e.sides)" por lado" else ""} · ${x.i("rest",s.planner.rest(s.adjusted()))} s descanso  ↗",size=16,color=LocalHunter.current.muted)}}
 if(phase!=null)HNotice("Cierre suave · ${phase.name} · ${s.planner.phaseSeconds(s.adjusted())} s")
 val reasons=r.a("items").objects().flatMap{x->s.catalog.byId[x.s("id")]?.let{s.rules.reasons(it,s.adjusted())}?:listOf("Ejercicio desconocido")}.distinct();if(reasons.isNotEmpty())HNotice("Revisa compatibilidad y equipo en Perfil:\n"+reasons.joinToString("\n"){"· $it"})
 HButton("Ver sesión paso a paso",Modifier.fillMaxWidth()){ui.open("session",obj("routineId" to id))}
 if(!id.startsWith("monarca-routine-"))HButton("Usar esta rutina",Modifier.fillMaxWidth(),primary=true,enabled=reasons.isEmpty()){ui.open("assign",obj("id" to id))}
}
@Composable fun AssignRoutine(ui:NativeUi,id:String){val r=ui.routine(id)?:return;var date by remember{mutableStateOf(today())};Heading("Usar esta rutina",size=35);HText(r.s("name"),bold=true);HText("Los ejercicios y cantidades mostrados se copiarán a la fecha elegida.",size=17,color=LocalHunter.current.muted);HSelect("Fecha",date,(0L..20L).map{val d=plus(today(),it);d to "$d${if(it==0L)" · Hoy" else ""}"}){date=it};for(x in r.a("items").objects())HText("${ui.store.catalog.byId[x.s("id")]?.name} · ${x.i("sets")} × ${x.i("target")}",size=16);HButton("Confirmar asignación",Modifier.fillMaxWidth(),primary=true){ui.attempt{ui.store.assign(r,date);ui.stack.clear();ui.go("plan");ui.message("Rutina asignada a $date")}}}
@Composable fun ColumnScope.SessionPlayer(ui:NativeUi,data:JSONObject){val s=ui.store;val date=data.s("date",today());val preview=data.has("routineId");val day=if(preview)ui.routine(data.s("routineId"))?:return else s.day(date);val p=s.adjusted();val reasons=day.a("items").objects().flatMap{item->s.catalog.byId[item.s("id")]?.let{s.rules.missionReasons(it,p,item)}?:listOf("Ejercicio desconocido")};if(reasons.isNotEmpty()){GuidedSessionContent { Heading("Revisa tu perfil");HNotice(reasons.distinct().joinToString("\n")) };return};val steps=remember(day.toString(),p.toString()){s.planner.steps(day,p)};if(steps.isEmpty()){GuidedSessionContent { Heading("No hay ejercicios para esta sesión") };return};val signature=hash(arr(steps).toString()).toString(16);val saved=if(preview)JSONObject() else s.state.o("guidedSessions").o(date).takeIf{it.s("nativeSignature")==signature}?:JSONObject();var index by remember(signature){mutableIntStateOf(saved.i("index").coerceIn(0,steps.size))};var remaining by remember(signature){mutableIntStateOf(saved.i("remaining",steps.getOrNull(index)?.i("seconds")?:0).coerceAtLeast(0))};var running by remember{mutableStateOf(false)};var pending by remember(index){mutableStateOf(false)};var mirror by remember{mutableStateOf(false)};var demoPlaying by remember(signature,index){mutableStateOf(true)};val latestIndex by rememberUpdatedState(index);val latestRemaining by rememberUpdatedState(remaining)
 fun persist(){if(!preview){val all=s.state.o("guidedSessions");all.put(date,obj("nativeSignature" to signature,"index" to latestIndex,"remaining" to latestRemaining,"mode22" to p.s("blockMode22","exercise")));s.state.put("guidedSessions",all);s.save()}}
 if(preview && day.s("id").startsWith("monarca-routine-")){
     val repository=remember(s){MonarchProgressRepository(s)}
     val revision=s.revision.intValue
     val localDate=java.time.LocalDate.now()
     if(!remember(revision,localDate,day){repository.canRunOptionalRoutine(localDate,day)}){
         GuidedSessionContent { HNotice("La guía requiere una fecha de actividad y un perfil compatible.") }
         return
     }
 }
 val lifecycle=LocalLifecycleOwner.current.lifecycle;DisposableEffect(lifecycle,signature){val observer=LifecycleEventObserver{_,event->if(event==Lifecycle.Event.ON_STOP){running=false;persist()}};lifecycle.addObserver(observer);onDispose{lifecycle.removeObserver(observer);persist()}}
 LaunchedEffect(running,index){while(running&&remaining>0){delay(1000);remaining--;if(remaining==0){running=false;TimerSound.play(s.context)}}}

 GuidedSessionHeader(preview,day.s("title",day.s("name")),min(index+1,steps.size),steps.size)
 if(index>=steps.size){
     GuidedSessionContent {
         Heading("Secuencia terminada",size=30)
         HText(CompanionDialogue.message(s.profile,LocalVisualTier.current,DialogueContext(
             DialogueMoment.COMPLETED,group=GroupEvolution.sessionGroup(day,s.profile,s.catalog)?:"")),
             size=15,color=LocalHunter.current.muted)
         HNotice("El registro se completa únicamente con las series o misiones que confirmes.")
         if (preview && day.s("id").startsWith("monarca-routine-")) {
             val repository = remember(s) { MonarchProgressRepository(s) }
             val localDay = java.time.LocalDate.now()
             if (repository.canRunOptionalRoutine(localDay, day)) {
                 HButton("DECLARAR RUTINA COMPLETADA", Modifier.fillMaxWidth(), primary = true) {
                     ui.attempt {
                         val points = repository.declareOptionalRoutine(localDay, day, true)
                         ui.message(if (points > 0) "Participación registrada · +10 puntos" else
                             "La participación de hoy ya está registrada.")
                     }
                 }
             } else HNotice("La rutina queda disponible para consulta. Revisa el calendario y la compatibilidad del perfil.")
         }
         if(!preview&&date==today())HButton("Revisar y completar sesión",
             Modifier.fillMaxWidth(),primary=true){ui.open("record",obj("date" to date))}
     }
     return
 }
 val step=steps[index]
 val e=s.catalog.byId[step.s("id")]
 val kind=step.s("kind")
 val isExercise=kind=="exercise"
 val canRecord=!preview&&date==today()
 val summary=when(kind){
     "exercise"->"Serie ${step.i("setIndex")+1} de ${step.i("sets")} · ${step.i("target")} ${if(step.s("unit")=="sec")"segundos" else "repeticiones"}${if(e?.sides==true)" por lado" else ""}"
     "rest"->"Intervalo de recuperación"
     else->"${step.i("seconds")} segundos"
 }
 val title=if(kind=="preparation"||kind=="cooldown") e?.name?:step.s("label") else step.s("label")
 key(index){
     GuidedSessionContent {
         GuidedSessionStep(title,summary,kind)
         if(e!=null)GuidedSessionDemo(e,s.catalog,mirror,demoPlaying){demoPlaying=!demoPlaying}
         GuidedSessionTimer(remaining,step.i("seconds"),running,emphasized=kind=="rest",orientative=isExercise&&step.s("unit")=="reps",
             onToggle={running=!running},
             onRestart={running=false;remaining=step.i("seconds")})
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
 }
 GuidedSessionFooter {
     if(isExercise&&canRecord)
         GuidedSessionButton("Completar y registrar",GuidedSessionGlyph.RECORD,Modifier.fillMaxWidth(),primary=true){
             running=false
             ui.attempt{s.log(date);ui.open("series",obj(
                 "date" to date,"itemIndex" to step.i("itemIndex"),
                 "setIndex" to step.i("setIndex")))}
         }
     if(pending)HNotice("La serie sigue pendiente. Pulsa de nuevo «Siguiente» para avanzar sin registrarla.")
     Row(Modifier.fillMaxWidth(),horizontalArrangement=Arrangement.spacedBy(8.dp)){
         GuidedSessionButton("Anterior",GuidedSessionGlyph.BACK,Modifier.weight(1f),enabled=index>0){
             running=false;index--;remaining=steps[index].i("seconds");pending=false
         }
         GuidedSessionButton("Siguiente",GuidedSessionGlyph.NEXT,Modifier.weight(1.4f),primary=!isExercise||!canRecord){
             running=false
             val done=preview||step.s("kind")!="exercise"||
                 s.logs.o(date).a("items").optJSONObject(step.i("itemIndex"))
                     ?.a("actual")?.optJSONObject(step.i("setIndex"))?.b("done")==true
             if(!done&&!pending)pending=true
             else{
                 index++;remaining=steps.getOrNull(index)?.i("seconds")?:0
                 pending=false;persist()
             }
         }
     }
     if(canRecord){
         Row(Modifier.fillMaxWidth(),horizontalArrangement=Arrangement.spacedBy(8.dp)){
             GuidedSessionButton("Interrumpir",GuidedSessionGlyph.PAUSE,Modifier.weight(1f)){
                 running=false
                 ui.attempt{s.interruptSession(date);ui.back()}
             }
             GuidedSessionButton("Detener por molestias",GuidedSessionGlyph.STOP,Modifier.weight(1.4f),
                 ink=if(LocalHunter.current.isLight) Color(0xFF9A2543) else Color(0xFFFF8A9C)){
                 running=false
                 ui.open("pain",obj("date" to date))
             }
         }
     }
 }
}
