package com.huntersystem.app

import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.*
import androidx.compose.ui.unit.*
import kotlinx.coroutines.*
import org.json.JSONObject
import org.json.JSONArray
import java.time.LocalTime
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.time.format.FormatStyle
import java.util.Locale

@Composable fun CustomEditor(ui:NativeUi,type:String,data:JSONObject){val s=ui.store;val custom=type=="custom";val date=data.s("date",today());val source=if(custom)s.day(date) else JSONObject();val list=remember{mutableStateListOf<JSONObject>().apply{addAll(source.a("items").objects().map{it.copyJson()})}};val tasks=remember{mutableStateListOf<String>().apply{addAll(source.a("tasks").objects().map{it.s("text")})}};var title by remember{mutableStateOf(source.s("title",if(custom)"Mi misión" else "Mi rutina"))};var query by remember{mutableStateOf("")};var newTask by remember{mutableStateOf("")};var category by remember{mutableStateOf("strength")}
 Heading(if(custom)"Personalizar misión" else "Crear mi rutina",size=33)
 if(custom&&(date<today()||s.activeLog(s.logs.optJSONObject(date)))){HNotice("Este día ya tiene actividad o pertenece al pasado. Sus registros se conservan.");return}
 HunterWindowSections(minimumWidth=640, firstFraction=.55f, first = {
 HInput(title,{title=it},"Nombre");if(!custom)HSelect("Tipo",category,listOf("strength" to "Fuerza","cardio" to "Cardio","recovery" to "Movilidad","mixed" to "Mixta")){category=it}
 for((i,x)in list.withIndex()){val e=s.catalog.byId[x.s("id")]?:continue;HPanel(padding=15){Heading(e.name,size=26);Row(horizontalArrangement=Arrangement.spacedBy(8.dp)){HSelect("Series",x.i("sets").toString(),(1..4).map{it.toString() to it.toString()},Modifier.weight(1f)){v->val changed=x.copyJson().put("sets",v.toInt());list[i]=s.planner.cap(e,s.adjusted(),s.rules.groupDose(e,s.adjusted(),if(e.type=="cardio")"cardio" else if(e.type=="mobility")"recovery" else "strength",changed),s.logs)};HInput(x.i("target").toString(),{v->v.toIntOrNull()?.takeIf{it in 1..if(x.s("unit",e.unit)=="sec")300 else 50}?.let{n->val changed=x.copyJson().put("target",n);list[i]=s.planner.cap(e,s.adjusted(),s.rules.groupDose(e,s.adjusted(),if(e.type=="cardio")"cardio" else if(e.type=="mobility")"recovery" else "strength",changed),s.logs)}},if(x.s("unit",e.unit)=="sec")"Segundos" else "Repeticiones",Modifier.weight(1f),number=true)};Row(horizontalArrangement=Arrangement.spacedBy(7.dp)){HButton("↑",enabled=i>0){val x2=list.removeAt(i);list.add(i-1,x2)};HButton("↓",enabled=i<list.lastIndex){val x2=list.removeAt(i);list.add(i+1,x2)};HButton("Quitar"){list.removeAt(i)}}}}
 }, second = {
 HInput(query,{query=it},"Buscar ejercicio para añadir");if(query.isNotBlank()){val candidates=s.catalog.activeExercises.filter{s.catalog.matchesExercise(it,normalize(query))&&list.none{x->s.catalog.byId[x.s("id")]?.id==it.id}&&s.rules.compatible(it,s.adjusted())}.take(16);if(candidates.isEmpty())HNotice("No hay ejercicios compatibles con esa búsqueda.");for(e in candidates)HButton("+ ${e.name}"){val kind=if(e.type=="cardio")"cardio" else if(e.type=="mobility")"recovery" else "strength";list+=s.planner.cap(e,s.adjusted(),s.rules.groupDose(e,s.adjusted(),kind,s.planner.libraryDose(e,s.adjusted(),kind)),s.logs);query=""}}
 if(custom){Heading("Objetivos personales del día",size=27);for((i,t)in tasks.withIndex())Row(verticalAlignment=Alignment.CenterVertically){HText(t,Modifier.weight(1f),size=16);HButton("×"){tasks.removeAt(i)}};HInput(newTask,{newTask=it},"Nuevo objetivo");HButton("+ Añadir objetivo"){if(newTask.isNotBlank()){tasks+=newTask;newTask=""}}}
 })
 HButton("Guardar",Modifier.fillMaxWidth(),primary=true){ui.attempt{require(title.isNotBlank());if(custom)s.customize(date,list.toList(),tasks.toList(),title) else{require(list.isNotEmpty()){"Añade al menos un ejercicio"};val r=obj("id" to "custom-"+System.currentTimeMillis(),"name" to title.take(160),"category" to if(category=="mixed")"Mixta" else kindLabel(category),"level" to level(s.profile?:JSONObject()),"items" to arr(list.toList()),"description" to "Rutina personal","custom" to true);r.put("minutes",s.planner.minutes(r,s.adjusted()));val rs=s.state.a("customRoutines");rs.put(r);s.state.put("customRoutines",rs);s.save()};ui.back();ui.message(if(custom)"Misión guardada" else "Rutina guardada en tu biblioteca")}}
}
@Composable fun Academy(ui:NativeUi){val e=ui.store.catalog.editorial;Eyebrow("ACADEMIA DEL CAZADOR");Heading("Aprende a entrenar.");HText("Guías y demostraciones disponibles sin conexión. Los enlaces de consulta se abren con Internet.",color=LocalHunter.current.muted);HButton("Biblioteca de anatomía y motricidad"){ui.open("body")};val guides=e.a("guides").objects();HunterWindowCards(guides.size){i->val g=guides[i];HPanel(onClick={ui.open("guide",obj("index" to i))},padding=17){Eyebrow(g.s("group"));Heading(g.s("title"),size=26)}};Heading("Galería de movimientos",size=31);var query by remember{mutableStateOf("")};HInput(query,{query=it},"Buscar demostración");val all=ui.store.catalog.activeExercises.filter{it.raw.s("variant")=="base"&&normalize(it.name).contains(normalize(query))};HText("${all.size} movimientos",size=15);for(pair in all.take(if(query.isBlank())64 else 40).chunked(2))Row(horizontalArrangement=Arrangement.spacedBy(8.dp)){for(x in pair)HPanel(Modifier.weight(1f),onClick={ui.open("exercise",obj("id" to x.id))},padding=12){HText("◉ 2D",color=LocalHunter.current.accent,size=28);HText(x.name,size=16)};if(pair.size==1)Spacer(Modifier.weight(1f))};HText("Recursos visuales originales; no se redistribuyen vídeos de terceros.",size=14,color=LocalHunter.current.muted)}
@Composable fun GuideDetail(ui:NativeUi,index:Int){val editorial=ui.store.catalog.editorial;val g=editorial.a("guides").optJSONObject(index)?:return;Eyebrow(g.s("group"));Heading(g.s("title"),size=33);HText(g.s("body"));for(t in g.a("points").strings())HText("• $t");for(key in g.a("sources").strings()){val src=editorial.o("sources").o(key);HButton(src.s("name",key)){ui.openUrl(src.s("url"))}}}
@Composable fun BodyLibrary(ui:NativeUi){val editorial=ui.store.catalog.editorial;var query by remember{mutableStateOf("")};Heading("Anatomía y motricidad",size=33);HInput(query,{query=it},"Buscar concepto");val cards=editorial.a("body").objects().filter{query.isBlank()||normalize(it.toString()).contains(normalize(query))};HunterWindowCards(cards.size){index->val x=cards[index];HPanel(padding=17){Eyebrow(x.s("category"));Heading(x.s("title"),size=26);HText(x.s("body"),size=17);val src=editorial.o("bodySources").o(x.s("source"));if(src.s("url").isNotBlank())HButton(src.s("name")){ui.openUrl(src.s("url"))}}}}
@Composable fun Sources(ui:NativeUi){
 Heading("Fuentes y publicaciones",size=33)
 val sources=ui.store.catalog.editorial.o("sources").entries().mapNotNull{(_,v)->v as? JSONObject}
 HunterWindowCards(sources.size,minimumWidth=590){i->
  val source=sources[i]
  HPanel(padding=16){Heading(source.s("name"),size=25);HButton("Abrir fuente ↗"){ui.openUrl(source.s("url"))}}
 }
 HText("Las referencias educativas no validan clínicamente cada ejercicio ni sustituyen las indicaciones individuales.",size=15,color=LocalHunter.current.muted)
}
@Composable fun CreatorDetail(ui:NativeUi,key:String){val s=ui.store;val channel=s.state.o("creatorData").a("channels").objects().firstOrNull{it.s("key")==key}?:s.catalog.editorial.a("channels").objects().firstOrNull{it.s("key")==key}?:return;Heading(channel.s("name"),size=34);HButton("Abrir canal original ↗",Modifier.fillMaxWidth(),primary=true){ui.openUrl(channel.s("url"))};HButton("Actualizar publicaciones"){ui.open("creator-refresh")};HNotice("Los títulos y enlaces de referencia no se convierten en rutinas ni cantidades de entrenamiento.");var query by remember{mutableStateOf("")};HInput(query,{query=it},"Buscar publicación");val videos=channel.a("videos").objects().filter{query.isBlank()||normalize(it.s("title")).contains(normalize(query))};HText("${videos.size} publicaciones guardadas",size=16);HunterWindowCards(videos.size){i->val video=videos[i];HPanel(onClick={ui.openUrl(video.s("url"))},padding=16){HText(video.s("title"),bold=true);HText(video.s("published").take(10)+"  ↗",size=15,color=LocalHunter.current.muted)}};if(videos.isEmpty())HNotice("No hay publicaciones guardadas para este canal.")}
@Composable fun CreatorRefresh(ui:NativeUi){val s=ui.store;var status by remember{mutableStateOf("Consultando los canales…")};var done by remember{mutableStateOf(false)};LaunchedEffect(Unit){try{val data=withContext(Dispatchers.IO){CreatorFeedNative.refresh(s)};s.state.put("creatorData",data);s.save();val ok=data.a("channels").objects().count{it.s("status")=="ok"};status="${ok} de 5 canales actualizados. Se conservan las publicaciones anteriores cuando no hay conexión."}catch(e:Exception){status="No se pudo actualizar. Se conservan las publicaciones guardadas."}finally{done=true}};Heading("Publicaciones de entrenadores",size=32);HNotice(status);if(done)HButton("Continuar",primary=true){ui.back()}}
private val goalDateFormat = DateTimeFormatter.ofLocalizedDate(FormatStyle.LONG)
 .withLocale(Locale.forLanguageTag("es-PE"))

internal fun parseGoalTargetDate(value:String):LocalDate? =
 runCatching { LocalDate.parse(value) }.getOrNull()

internal fun goalTimingLabel(goal:JSONObject):String {
 val target=parseGoalTargetDate(goal.s("targetDate"))
 val timing=when {
  target!=null -> "Fecha objetivo: ${target.format(goalDateFormat)}"
  goal.s("horizon")=="long_term" -> "A largo plazo · Sin fecha límite"
  else -> ""
 }
 val recurrence=if(goal.s("repeat")=="daily") "Repetir cada día" else ""
 return listOf(timing,recurrence).filter{it.isNotBlank()}.joinToString(" · ")
  .ifBlank{"Objetivo personal"}
}

@Composable fun GoalEditor(ui:NativeUi,data:JSONObject){
 val id=data.s("id")
 val context=LocalContext.current
 var title by rememberSaveable(id){mutableStateOf(data.s("title",data.s("text")))}
 var targetDate by rememberSaveable(id){mutableStateOf(data.s("targetDate"))}
 var hasDate by rememberSaveable(id){mutableStateOf(parseGoalTargetDate(data.s("targetDate"))!=null)}
 val target=parseGoalTargetDate(targetDate)
 Heading(if(id.isBlank())"Añadir objetivo" else "Editar objetivo",size=34)
 HPanel {
  HunterWindowSections(minimumWidth=540, first = {
 HText("¿Qué quieres lograr?",bold=true)
  HInput(title,{title=it.take(200)},"Escribe tu objetivo",multiline=true)

 }, second = {
 HText("Plazo",bold=true)
  Chips(listOf("dated" to "Con fecha objetivo","long_term" to "A largo plazo"),
   if(hasDate)"dated" else "long_term"){hasDate=it=="dated"}
  if(hasDate){
   HButton(target?.format(goalDateFormat) ?: "Elegir fecha",Modifier.fillMaxWidth()){
    val initial=target ?: LocalDate.now()
    android.app.DatePickerDialog(context,{_,year,month,day->
     targetDate=LocalDate.of(year,month+1,day).toString()
    },initial.year,initial.monthValue-1,initial.dayOfMonth)
     .apply{setTitle("Fecha objetivo")}.show()
   }
  } else {
   HText("Sin fecha límite",size=16,color=LocalHunter.current.muted)
   HText("Puedes marcarlo como logrado cuando alcances tu objetivo.",size=14,color=LocalHunter.current.muted)
  }
 })

 }
 HButton("Guardar objetivo",Modifier.fillMaxWidth(),primary=true,
  enabled=title.isNotBlank()&&(!hasDate||target!=null)){
  ui.attempt{
   ui.store.savePersonalGoal(id,title,if(hasDate)target else null)
   ui.back()
  }
 }
}
@Composable fun HistoryDetail(ui:NativeUi,date:String){val l=ui.store.logs.o(date);Eyebrow(date);Heading(kindLabel(l.s("kind")),size=34);HText("${if(l.b("complete"))"Completado" else if(l.b("pain"))"Detenido" else "Parcial"} · Esfuerzo ${l.i("rpe")}/10");val items=l.a("items").objects();HunterWindowCards(items.size){j->val x=items[j];HPanel(padding=16){Heading(ui.store.catalog.byId[x.s("id")]?.name?:x.s("id"),size=26);for((i,a)in x.a("actual").objects().withIndex())if(a.b("done"))HText("✓ Serie ${i+1}: ${a.n("value")} · ${a.n("kg")} kg",size=16);if(x.b("missionState"))HText("Objetivo marcado",size=15,color=LocalHunter.current.muted)}};HText(l.s("notes"));if(date==today()&&!l.b("complete")&&!l.b("pain"))HButton("Continuar registro"){ui.open("record",obj("date" to date))}}
/** Compatibilidad con la ruta histórica de recordatorios. */
@Composable fun ReminderPanel(ui:NativeUi)=HunterAlarmScreen(ui)
@Composable fun ReviewPanel(ui:NativeUi){val s=ui.store;val fb=s.planner.feedback(s.logs,today());Heading("Adaptación según tus registros",size=33);HText("${fb.completed} sesiones completadas · Esfuerzo medio ${"%.1f".format(fb.avg)} · Adherencia ${(fb.adherence*100).toInt()} %");HNotice(if(fb.strain)"Se registraron molestias, fatiga o esfuerzo alto. Revisa el volumen pendiente y tu perfil." else if(fb.canProgress)"Hay registros favorables para revisar una progresión compatible con tu nivel." else "Faltan sesiones completadas y datos de esfuerzo suficientes. Se mantiene el volumen.");HButton("Mantener próximas misiones",Modifier.fillMaxWidth(),primary=true){ui.attempt{s.review("mantener");ui.back()}};HButton("Reducir próximas misiones",Modifier.fillMaxWidth()){ui.attempt{s.review("reducir");ui.back()}};HButton("Pausar asignación automática",Modifier.fillMaxWidth()){ui.attempt{s.review("pausar");ui.back()}}}
fun coachAnswer(s:NativeStore,question:String):String{val q=normalize(question);val p=s.profile?:return "Completa tu perfil para revisar el plan.";val prefix=companionName(p)+": ";val ap=s.adjusted();val gate=s.rules.gate(ap);val fb=s.planner.feedback(s.logs,today())
 if(Regex("guardar perfil|actualizar perfil|cambiar objetivos|interpretacion del perfil").containsMatchIn(q))return prefix+"Tus objetivos, días, equipo, intensidad, modalidad, restricciones, apariencia y elección del acompañante se guardan juntos desde el botón «Guardar perfil». Los registros completados se mantienen."
 if(Regex("dolor|lesion|molestia|indicacion").containsMatchIn(q))return prefix+gate.reason+" Si aparece dolor, detén la sesión y actualiza tu perfil. No puedo diagnosticar ni indicar rehabilitación."
 if(Regex("progres|adaptacion|rendimiento|fatiga|esfuerzo|calendario|semana|descanso").containsMatchIn(q))return prefix+"La revisión semanal utiliza tus sesiones y esfuerzo registrados. "+when{fb.strain->"Se registró fatiga, molestias o esfuerzo alto; revisa y reduce las próximas misiones.";fb.canProgress->"Hay sesiones completadas y esfuerzo favorable para revisar una progresión compatible.";else->"Faltan registros comparables suficientes; se mantiene el volumen."}+" Los días manuales y con actividad se conservan."
 if(Regex("calent|cardio.*final").containsMatchIn(q))return prefix+"El calentamiento dura ${s.planner.phaseSeconds(ap)} segundos según tu nivel y la reducción elegida, con un máximo de 60 segundos. El cardio suave final usa la misma duración. Las series principales y sus descansos se conservan."
 if(Regex("animacion|velocidad|modelo|2d|3d|demostracion|video|visor").containsMatchIn(q))return prefix+"Abre la ficha del ejercicio para consultar su demostración y sus indicaciones. La velocidad de la demostración no modifica el reloj ni lo que registras."
 if(Regex("gimnasio|maquina|polea|barra").containsMatchIn(q))return prefix+"Hay 122 sesiones de gimnasio en tres niveles. La selección usa tu equipo, objetivo, nivel y restricciones. Configura el equipo en Perfil y abre Rutinas especializadas en gimnasio."
 if(Regex("objetivo|meta|plan|perfil|quiero").containsMatchIn(q)){val intent=s.goals.interpret(p.s("finalGoal"),p.s("goalGroup","habit"));val plan=s.catalog.editorial.o("goalPlans").o(p.s("finalTarget",intent.s("target")));return prefix+"Tu objetivo es: ${plan.s("name")}. ${plan.s("why")} ${gate.reason} Revisa la familia y tu meta escrita desde Perfil."}
 if(Regex("entrenador|youtube|sergio|paufit|naty|metal|chuy").containsMatchIn(q))return prefix+"Los cinco entrenadores conservan sus apartados con enlaces a los canales y videos. Las 456 sesiones de biblioteca son diseños de Hunter System. Las publicaciones pendientes no se convierten en dosis."
 val terms=q.split(Regex("\\W+")).filter{it.length>3&&it !in listOf("como","hacer","hago","para","ejercicio","puedo","quiero")};val body=s.catalog.editorial.a("body").objects().map{it to terms.count{word->word in normalize(it.s("title")+" "+it.s("tags"))}}.filter{it.second>0}.sortedByDescending{it.second}.firstOrNull();if(body!=null&&Regex("anatom|fisioter|neuro|motric|equilibr|articul|flexion|supin|pronac").containsMatchIn(q))return body.first.s("title")+": "+body.first.s("body")
 val exercise=s.catalog.activeExercises.filter{it.raw.s("variant")=="base"}.map{it to terms.count{word->word in normalize(it.name)}}.filter{it.second>0}.maxByOrNull{it.second}?.first;if(exercise!=null){val reasons=s.rules.reasons(exercise,ap);return exercise.name+": "+exercise.raw.a("instructions").strings().joinToString(" ")+" "+exercise.raw.s("cue")+if(reasons.isEmpty())"" else " No está incluido para tu perfil: "+reasons.joinToString(", ")+"."}
 return "No encuentro esa pregunta en mis respuestas locales. Puedo explicar ejercicios del catálogo, tu plan, las restricciones y la evolución semanal. No tengo acceso a un modelo generativo ni a consultas en Internet."
}
@Composable fun CoachPanel(ui:NativeUi){
 val store=ui.store
 val colors=LocalHunter.current
 val coach=MonarchCompanions.forId(store.profile?.s("companionCharacter"))
 val displayName=if(coach.id=="scientist")"Dokja Kim" else coach.title.lowercase(Locale("es","PE")).replaceFirstChar{it.titlecase()}
 store.revision.intValue
 val date=today()
 val day=store.day(date)
 val log=store.logs.optJSONObject(date)
 val items=(log?.takeIf{it.a("items").length()>0}?:day).a("items").objects()
 val first=items.asSequence().filterNot{it.b("archived")||it.b("cardioExtra")||it.b("mobilityExtra")}
     .mapNotNull{store.catalog.byId[it.s("id")]}.firstOrNull()
 val group=GroupEvolution.sessionGroup(day,store.profile,store.catalog)?.let(GroupEvolution::label)
 val todayQuestion=group?.let{"¿Por qué me toca ${it.lowercase(Locale("es","PE"))}?"}
     ?: "¿Qué me toca hoy?"
 val exerciseQuestion="¿Cómo hago el primer ejercicio?"
 var question by rememberSaveable{mutableStateOf("")}
 var answer by rememberSaveable{mutableStateOf("")}
 var demoId by rememberSaveable{mutableStateOf<String?>(null)}

 fun ask(input:String){
    val q=input.trim()
    if(q.isBlank())return
    question=q
    demoId=null
    val normalized=normalize(q)
    answer=when {
        normalized==normalize(exerciseQuestion)->if(first==null) "Hoy no hay un ejercicio asignado para mostrar." else {
            demoId=first.id
            val instructions=first.raw.a("instructions").strings().filter{it.isNotBlank()}.take(3).joinToString(" ")
            val detail=instructions.ifBlank{first.raw.s("cue","Abre la ficha para consultar la técnica y la demostración.")}
            "El primer ejercicio de tu sesión es ${first.name}. $detail"
        }
        normalized==normalize(todayQuestion)->if(day.s("kind")=="rest") "Hoy tienes descanso en tu calendario."
            else "Para hoy, tu calendario indica ${day.s("title",group?:"tu sesión de entrenamiento")}. El plan usa el nivel, el equipo y las restricciones que configuraste en tu perfil."
        else->coachAnswer(store,q)
    }
 }

 HunterWindowSections(minimumWidth=570, firstFraction=.42f, first = {
 CompanionStage(coach.asset,Modifier.fillMaxWidth().height(if(LocalHunterLandscape.current&&!LocalHunterShortLandscape.current)340.dp else 250.dp),
    description="Ilustración de $displayName",driftingParticles=true)
 }, second = {
 Eyebrow("${coach.title} · GUÍA PERSONAL")
 Heading("Pregúntale a $displayName",size=28)
 HText("Sobre tu plan, tu equipo o un ejercicio.",size=15,color=colors.muted)
 HInput(question,{question=it.take(250)},"Escribe tu pregunta…",Modifier.fillMaxWidth())
 HButton("Preguntar",Modifier.fillMaxWidth(),primary=true,enabled=question.isNotBlank()){ask(question)}
 if(answer.isNotBlank()){
    HPanel(padding=15,decor=false){
        Eyebrow("RESPUESTA DE ${coach.title}")
        HText(answer,size=16)
        demoId?.takeIf{it in store.catalog.byId}?.let{id->
            HButton("Ver demostración",Modifier.fillMaxWidth()){ui.open("exercise",obj("id" to id))}
        }
    }
 }
 Eyebrow("PREGUNTAS RÁPIDAS")
 HButton(todayQuestion,Modifier.fillMaxWidth()){ask(todayQuestion)}
 if(first!=null)HButton(exerciseQuestion,Modifier.fillMaxWidth()){ask(exerciseQuestion)}
 HText("Respuestas basadas en tus datos y el catálogo. Funcionan sin conexión.",size=13,color=colors.muted)
 })

}
