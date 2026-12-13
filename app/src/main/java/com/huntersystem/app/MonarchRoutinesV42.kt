package com.huntersystem.app

import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.saveable.rememberSaveableStateHolder
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import com.huntersystem.app.planning.TrainingHistory
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import org.json.JSONObject

/** Fase 06 V42.5. Nueva interfaz, motor Planner/Rules original y catálogo local. */
internal val routineGroupColors = mapOf(
    "upper" to Color(0xFF448CFF),
    "lower" to Color(0xFFEE82B1),
    "core" to Color(0xFFA784FE),
    "mobility" to Color(0xFF47D3AD),
    "cardio" to Color(0xFFFFBD61)
)
private val routineLevels = listOf("0" to "Básico","1" to "Intermedio","2" to "Avanzado")
private val routineDurations = listOf("" to "Todas","short" to "5–10 min","medium" to "10–20 min","long" to "21–30 min", "extra" to "Más de 30")
private val routineCategories = listOf("" to "Todas","Fuerza" to "Fuerza","Cardio" to "Cardio","Movilidad" to "Movilidad","Mixta" to "Mixta")
private val routineImpact = listOf("all" to "Todos","low" to "Sin saltos","jumps" to "Con saltos")
private val routineEquipment = listOf("all" to "Cualquiera","body" to "Sin equipo","db" to "Mancuernas","gym" to "Gimnasio")
private fun durationOk(mins:Int, selected:String):Boolean = when(selected) {
    "short" -> mins in 5..10
    "medium" -> mins in 11..20
    "long" -> mins in 21..30
    "extra" -> mins>30
    else -> true
}

/** No cambia las restricciones de seguridad; solo reduce la selección visible. */
private fun equipmentOk(r:JSONObject,s:NativeStore,filter:String):Boolean {
    val ex=r.a("items").objects().mapNotNull{s.catalog.byId[it.s("id")]}
    if(ex.isEmpty())return false
    return when(filter){
        "body" -> ex.all{it.equipment=="body"&&!it.gym}
        "db" -> ex.all{it.equipment=="body"||it.equipment=="db"}&&ex.none{it.gym}
        "gym" -> ex.any{it.gym||it.equipment=="gym"}
        else -> true
    }
}
private fun impactOk(r:JSONObject,s:NativeStore,filter:String):Boolean{
    val xs=r.a("items").objects().mapNotNull{s.catalog.byId[it.s("id")]}
    val impact=xs.any{it.impact||it.power}
    return when(filter){"low"->!impact;"jumps"->impact;else->true}
}
private fun routineReasons(s:NativeStore,r:JSONObject,p:JSONObject):List<String>{
    val gate=s.rules.gate(p)
    if(!gate.ok)return listOf(gate.reason)
    val rs=mutableListOf<String>()
    for(row in r.a("items").objects()){
        val e=s.catalog.byId[row.s("id")]
        if(e==null || s.catalog.classification(row.s("id"))==null)rs+="La rutina contiene ejercicios retirados del catálogo"
        else rs+=s.rules.reasons(e,p).take(2)
    }
    return rs.distinct()
}
private fun routineMinutes(s:NativeStore,r:JSONObject,p:JSONObject)=
    if(r.s("id").startsWith("monarca-routine-")) s.planner.minutes(r,p)
    else (if(r.has("minutes")) r.i("minutes") else s.planner.minutes(r,p)).coerceAtLeast(0)

/** Panel principal de bibliotecas y material de referencia. */
@Composable fun MonarchRoutinesScreen(ui:NativeUi){
    val s=ui.store
    val libraryState = rememberSaveableStateHolder()
    if(ui.library.isNotBlank()){
        val mode=ui.library
        libraryState.SaveableStateProvider("biblioteca-$mode") { MonarchRoutinesLibrary(ui,mode) }
        return
    }
    val normal=s.catalog.trainingRoutines.count{!it.b("gymOnly23")}
    val gym=s.catalog.trainingRoutines.count{it.b("gymOnly23")}
    SceneColumn(ui){
        Eyebrow("SISTEMA MONARCA  /  ENTRENAMIENTO")
        Heading("Centro de rutinas",size=36)
        HText("Elige una secuencia de la biblioteca o genera una sesión adaptada a tu perfil, totalmente sin conexión.",
            size=16,color=LocalHunter.current.muted)
        val hunterLibrary: @Composable () -> Unit = {
            MonarchRoutineModeCard(
                title="Biblioteca Hunter",subtitle="$normal rutinas originales · sin conexión",
                tag="01  /  ENTRENAR SIN EQUIPO DE GIMNASIO",
                count="$normal",color=routineGroupColors.getValue("upper")
            ){ui.library="offline"}
        }
        val gymLibrary: @Composable () -> Unit = {
            MonarchRoutineModeCard(
                title="Modo gimnasio",subtitle="$gym rutinas especializadas · equipamiento configurable",
                tag="02  /  ENTRENAMIENTO CON MÁQUINAS Y PESAS",
                count="$gym",color=routineGroupColors.getValue("core")
            ){ui.library="gym"}
        }
        if(LocalHunterLandscape.current) HunterLandscapePair(hunterLibrary,gymLibrary)
        else {
            hunterLibrary()
            gymLibrary()
        }
        Heading("Entrenadores de referencia",size=27)
        for((idx,ch)in s.catalog.editorial.a("channels").objects().withIndex()){
            HPanel(onClick={ui.open("creator",obj("key" to ch.s("key")))},padding=16) {
                Row(verticalAlignment=Alignment.CenterVertically,
                    horizontalArrangement=Arrangement.spacedBy(12.dp)){
                    HText((idx+1).toString().padStart(2,'0'),size=23,
                        color=LocalHunter.current.accent,bold=true)
                    Column(Modifier.weight(1f)){
                        HText(ch.s("name"),size=19,bold=true)
                        HText("Material de referencia y enlaces originales  ↗",
                            size=14,color=LocalHunter.current.muted)
                    }
                }
            }
        }
        HNotice("Las secuencias generadas aquí son diseños originales de Hunter System. No se reproducen automáticamente rutinas completas de terceros.")
        HButton("FUENTES Y PUBLICACIONES  ↗"){ui.open("sources")}
    }
}
@Composable
private fun MonarchRoutineModeCard(title:String,subtitle:String,tag:String,count:String,
    color:Color,onClick:()->Unit){
    val c=LocalHunter.current
    val shape=RoundedCornerShape(23.dp)
    Box(Modifier.fillMaxWidth().clip(shape)
        .background(Brush.linearGradient(listOf(c.surface,c.panel,c.input)))
        .monarchPressable(shape,role=Role.Button,onClick=onClick)
        .semantics { contentDescription="$title, $subtitle. Abrir biblioteca." }
        .padding(21.dp)){
        Column(verticalArrangement=Arrangement.spacedBy(10.dp)){
            HText(tag,size=12,color=color,bold=true)
            Heading(title,size=29)
            HText(subtitle,size=15,color=c.muted)
            Row(Modifier.fillMaxWidth(),horizontalArrangement=Arrangement.SpaceBetween,
                verticalAlignment=Alignment.CenterVertically){
                HText("EXPLORAR SESIONES",size=14,color=c.accent,bold=true)
                HText("→",size=28,color=color,bold=true)
            }
        }
    }
}
@Composable fun MonarchRoutinesLibrary(ui:NativeUi,mode:String){
    val s=ui.store
    val c=LocalHunter.current
    val revision=s.revision.intValue
    var tab by rememberSaveable(mode){mutableStateOf("generate")}
    var n by rememberSaveable(mode){mutableIntStateOf(level(s.profile?:JSONObject()))}
    var category by rememberSaveable(mode){mutableStateOf("")}
    var duration by rememberSaveable(mode){mutableStateOf("")}
    var equipment by rememberSaveable(mode){mutableStateOf("all")}
    var impact by rememberSaveable(mode){mutableStateOf("all")}
    var query by rememberSaveable(mode){mutableStateOf("")}
    var safeOnly by rememberSaveable(mode){mutableStateOf(false)}
    var moreFilters by rememberSaveable(mode){mutableStateOf(false)}
    val generationBusy=remember(mode){mutableStateOf(false)}
    val generationInfo=rememberSaveable(mode){mutableStateOf("")}
    val generationScope=rememberCoroutineScope()
    val generatedScroll=rememberLazyListState()
    val searchScroll=rememberLazyListState()
    val p=remember(revision){s.adjusted()}
    val generated=ui.generated[mode]
    val base=remember(revision,mode){
        (s.catalog.trainingRoutines+s.state.a("customRoutines").objects())
            .filter{it.b("gymOnly23")== (mode=="gym") &&
                it.a("items").objects().all { item -> s.catalog.classification(item.s("id")) != null }}
    }
    val list=remember(base,revision,n,category,duration,equipment,impact,query,safeOnly){
        base.filter{r->
            r.i("level")==n &&
            (category.isBlank()||r.s("category")==category) &&
            (query.isBlank()||normalize(r.s("name")).contains(normalize(query))) &&
            durationOk(routineMinutes(s,r,p),duration) &&
            equipmentOk(r,s,equipment) && impactOk(r,s,impact) &&
            (!safeOnly||routineReasons(s,r,p).isEmpty())
        }
    }
    Column(Modifier.fillMaxSize().wrapContentWidth(Alignment.CenterHorizontally)
        .widthIn(max=960.dp).fillMaxWidth().padding(start=18.dp,top=20.dp,end=18.dp)){
        Header(ui)
        Column(Modifier.fillMaxWidth().padding(vertical=6.dp),
            verticalArrangement=Arrangement.spacedBy(6.dp)){
            HButton("‹ VOLVER AL CENTRO",Modifier.fillMaxWidth()){ui.library=""}
            Heading(if(mode=="gym")"Centro de gimnasio" else "Biblioteca de rutinas",size=30)
            Chips(listOf("generate" to "Generar","search" to "Buscar"),tab){tab=it}
        }
        LazyColumn(Modifier.weight(1f).fillMaxWidth().testTag("routineLibrary"),
            state=if(tab=="generate")generatedScroll else searchScroll,
            verticalArrangement=Arrangement.spacedBy(15.dp),
            contentPadding=PaddingValues(top=8.dp,bottom=35.dp)){
            if(tab=="generate"){
                item(key="generator"){
                    MonarchRoutineGenerator(ui,mode,generationScope,generationBusy,generationInfo)
                }
                if(generated!=null){
                    items(generated,key={ "generated-${it.s("id")}" }){r->
                        MonarchRoutineCard(ui,r,p)
                    }
                }
            }else{
                item(key="search-filters"){
                    HPanel(padding=16){
                        Heading("Encuentra tu sesión",size=26)
                        HunterWindowSections(minimumWidth=512, spacing=10, first = {
 HInput(query,{query=it},"Buscar por nombre")
                        Eyebrow("NIVEL DE ENTRENAMIENTO")
                        Chips(routineLevels,n.toString()){n=it.toInt()}

 }, second = {
 HSelect("Categoría",category,routineCategories){category=it}
                        HSelect("Duración estimada",duration,routineDurations){duration=it}
                        HButton(if(moreFilters)"Ocultar más filtros" else "Más filtros",Modifier.fillMaxWidth()){
                            moreFilters=!moreFilters
                        }
                        if(moreFilters){
                            HSelect("Equipo de la secuencia",equipment,routineEquipment){equipment=it}
                            HSelect("Impacto y potencia",impact,routineImpact){impact=it}
                            HCheck("Mostrar solo rutinas compatibles con mi perfil",safeOnly){safeOnly=!safeOnly}
                        }

 })
 HText("${list.size} rutinas encontradas",size=16,color=c.accent,bold=true)
                        if(category.isNotBlank()||duration.isNotBlank()||equipment!="all"||
                            impact!="all"||query.isNotBlank()||safeOnly||
                            n!=level(s.profile?:JSONObject())){
                            HButton("LIMPIAR FILTROS",Modifier.fillMaxWidth()){
                                n=level(s.profile?:JSONObject())
                                category="";duration="";equipment="all";impact="all";query="";safeOnly=false
                            }
                        }
                    }
                }
                if(list.isEmpty())item(key="search-empty"){
                    HNotice("No hay resultados con los filtros seleccionados. Prueba otra duración, equipamiento o nivel.")
                }
                items(list,key={ "library-${it.s("id")}" }){r->
                    MonarchRoutineCard(ui,r,p)
                }
            }
        }
    }
}
internal fun generatedExerciseSignature(plan:JSONObject,catalog:Catalog):String =
    plan.a("items").objects().filterNot{it.b("cardioExtra")}.map{
        val id=it.s("id")
        val family=catalog.byId[id]?.family?:id
        val category=catalog.classification(id)?.category
        if(category==null)family else com.huntersystem.app.planning.timedStrengthIdentity(category,id,family)
    }.sorted().joinToString("|")

@Composable
internal fun MonarchRoutineGenerator(ui:NativeUi,mode:String,scope:CoroutineScope,
    busyState:MutableState<Boolean>,infoState:MutableState<String>){
    val s=ui.store
    val c=LocalHunter.current
    var selected by rememberSaveable(mode){mutableStateOf("")}
    var generationAttempt by rememberSaveable(mode){mutableStateOf(0)}
    var lastLeadSignature by rememberSaveable(mode){mutableStateOf("")}
    var duration by rememberSaveable(mode){mutableStateOf((s.profile?.i("minutes",30)?.takeIf { it in listOf(10,15,20,30,45,60) }?:30).toString())}
    var level by rememberSaveable(mode){mutableStateOf(level(s.profile?:JSONObject()).toString())}
    val defaultCount=s.profile?.let{it.i("routineExerciseCount",it.i("dailyMissions",3))}?.coerceIn(1,7)?:3
    var exerciseCount by rememberSaveable(mode,defaultCount){mutableStateOf(defaultCount.toString())}
    val strengthGroups=setOf("upper","lower","core")
    var separateOptions by rememberSaveable(mode){mutableStateOf(false)}
    val strengthGroup=selected in strengthGroups
    val allowedCounts=if(strengthGroup)timedStrengthCounts(duration.toInt()) else 1..7
    val displayedCount=exerciseCount.toInt()
    var noImpact by rememberSaveable(mode){mutableStateOf(false)}
    var noGear by rememberSaveable(mode){mutableStateOf(false)}
    var cardioFormat by rememberSaveable(mode){mutableStateOf("")}
    var extras by rememberSaveable(mode){mutableStateOf(false)}
    var busy by busyState
    var info by infoState
    val revision=s.revision.intValue
    var confirmedBlocked by remember(revision,mode,selected,level,noImpact,noGear) {
        mutableStateOf(setOf<TimedStrengthOption>())
    }
    val provenUnavailable by produceState<Set<TimedStrengthOption>>(emptySet(),revision,mode,selected,level,noImpact,noGear) {
        value=emptySet()
        if(strengthGroup) {
            val profile=s.adjusted().copyJson()
            val logs=s.logs.copyJson()
            val date=java.time.LocalDate.now()
            val pace=s.coordinatorLearning().paceFactors(date)
            val progress=MonarchProgressRepository(s)
            val history=TrainingHistory(efforts=progress.efforts(),interruptions=progress.interruptions())
            value=withContext(Dispatchers.Default) {
                s.planner.generatorProvenUnavailable(mode,selected,level.toInt(),profile,logs,noImpact,noGear,history,date,pace)
            }
        }
    }
    fun blocked(request:TimedStrengthOption):Boolean = request.count !in timedStrengthCounts(request.minutes) ||
        request in provenUnavailable || request in confirmedBlocked
    val request=TimedStrengthOption(duration.toInt(),displayedCount)
    val unavailable=strengthGroup&&blocked(request)
    val nearby=if(unavailable)nearestTimedStrengthOptions(request,::blocked).firstOrNull() else null
    fun applyAlternative(option:TimedStrengthOption) {
        duration=option.minutes.toString()
        exerciseCount=option.count.toString()
        info=""
    }
    HPanel(padding=17){
        Eyebrow("GENERADOR MONARCA  /  100 % LOCAL")
        Heading("Genera una rutina",size=29)
        HText("Elige una categoría, el tiempo disponible y el nivel técnico.",
            size=15,color=c.muted)
        HunterWindowSections(minimumWidth=512, spacing=10, first = {
        val label=if(separateOptions) "Actividad independiente" else "Grupo de trabajo"
        val options=groupLabels.toList().filter { (it.first in strengthGroups)!=separateOptions }
        HSelect(label,selected,listOf("" to if(separateOptions)"Elige una actividad" else "Elige un grupo")+options){
            selected=it
        }
        HButton(if(separateOptions) "VOLVER A LOS TRES GRUPOS" else "CARDIO O MOVILIDAD POR SEPARADO",
            Modifier.fillMaxWidth(),enabled=!busy) {
            separateOptions=!separateOptions
            selected=""
            info=""
        }
        HSelect("Tiempo disponible",duration,timedStrengthDurations.map{it.toString() to "$it min"},
            disabled=if(strengthGroup)timedStrengthDurations.filter{ minutes ->
                timedStrengthCounts(minutes).all{ blocked(TimedStrengthOption(minutes,it)) }
            }.map{it.toString()}.toSet() else emptySet()){
            duration=it
            info=""
        }

 }, second = {
 HSelect("Nivel técnico",level,routineLevels){level=it}
        HButton(if(extras)"Ocultar ajustes extra" else "Ajustes extra",Modifier.fillMaxWidth()){
            extras=!extras
        }
        if(extras||strengthGroup){
            if(selected!="cardio" || cardioFormat.isBlank()){
                HSelect("Cantidad de ejercicios",displayedCount.toString(),
                    (allowedCounts.toList()+displayedCount).distinct().sorted()
                        .map{it.toString() to if(it==1)"1 ejercicio" else "$it ejercicios"},
                    disabled=if(strengthGroup)(allowedCounts.toList()+displayedCount)
                        .filter{blocked(TimedStrengthOption(request.minutes,it))}.map{it.toString()}.toSet()
                    else emptySet()){
                    exerciseCount=it
                    info=""
                }
                HText("Solo ejercicios principales; los complementos cuentan para el tiempo.",size=14,color=c.muted)
            }
        }
        if(extras){
            if(selected=="cardio"){
                val formats=listOf("" to "General","intervals" to "Por intervalos")
                HSelect("Formato de cardio",cardioFormat,
                    if(mode=="offline") formats+("continuous" to "Carrera continua") else formats){
                    cardioFormat=it
                }
                if(cardioFormat=="intervals")HText("Alterna esfuerzo y recuperación. Elige un ritmo que puedas repetir.",
                    size=14,color=c.muted)
                if(cardioFormat=="continuous")HText("Mantén un ritmo conversacional después del calentamiento.",
                    size=14,color=c.muted)
            }
            HCheck("Limitar a ejercicios sin saltos ni potencia",noImpact){noImpact=!noImpact}
            if(mode=="offline"){
                HCheck("Generar únicamente ejercicios sin equipamiento",noGear){noGear=!noGear}
            }else{
                HText("Modo gimnasio: solo usa el material declarado en Perfil.",size=14,color=c.muted)
            }
        }

 })
        if(unavailable){
            HNotice("La combinación de ${request.text()} no está disponible con estos ajustes.")
            if(nearby!=null)HButton("PROBAR ${nearby.text()}",
                Modifier.fillMaxWidth(),enabled=!busy){applyAlternative(nearby)}
            else HText("Prueba otro grupo, nivel o equipamiento.",size=14,color=c.muted)
        }
 HButton(if(busy)"GENERANDO…" else "✦  GENERAR RUTINAS COMPATIBLES",
            Modifier.fillMaxWidth(),primary=true,enabled=!busy&&!unavailable) {
            val gate=s.rules.gate(s.adjusted())
            when {
                selected.isEmpty()->info="Selecciona una categoría."
                !gate.ok->info=gate.reason
                mode=="gym"&&s.profile?.s("equipment")!="gym" ->
                    info="Configura el equipamiento de gimnasio en Perfil para continuar."
                else -> {
                    val p=s.adjusted().copyJson()
                    val category=selected
                    val requestedLevel=level.toInt()
                    val requestedMinutes=duration.toInt()
                    val requestedCount=displayedCount
                    val variation=if(generationAttempt==0)"default" else "generation-$generationAttempt"
                    generationAttempt++
                    val earlierLead=lastLeadSignature
                    val alreadyShown=ui.generated[mode].orEmpty().map{generatedExerciseSignature(it,s.catalog)}.toSet()
                    val requestedRevision=s.revision.intValue
                    val logs=s.logs.copyJson()
                    val now=java.time.LocalDate.now()
                    val learned=s.coordinatorLearning()
                    val learnedPace=learned.paceFactors(now)
                    val learnedPriorities=com.huntersystem.app.planning.CategoryMapper.normalize(category)
                        ?.let{learned.priorities(now,it,requestedMinutes)}.orEmpty()
                    val progress=MonarchProgressRepository(s)
                    val history=TrainingHistory(efforts=progress.efforts(), interruptions=progress.interruptions())
                    val avoidImpact=noImpact
                    val onlyBody=noGear
                    val intervals=cardioFormat=="intervals" && category=="cardio"
                    val continuous=cardioFormat=="continuous" && category=="cardio"
                    busy=true
                    info="Construyendo sesiones compatibles con tu perfil…"
                    scope.launch {
                        try {
                            var timingProved=false
                            val result=withContext(Dispatchers.Default){
                                s.planner.generateRoutineOptions(mode,category,requestedLevel,
                                    requestedMinutes,variation,p,logs,avoidImpact=avoidImpact,onlyBody=onlyBody,
                                    cardioIntervals=intervals,cardioContinuous=continuous,history=history,
                                    requestedCount=requestedCount,learnedPace=learnedPace,learnedPriorities=learnedPriorities,
                                    timedSearchTrace={ reason ->
                                        timingProved=reason.startsWith("MINIMO_")||reason.startsWith("MAXIMO_")||
                                            reason.startsWith("FAMILIAS=")
                                    })
                            }
                            if(s.revision.intValue!=requestedRevision){
                                info="El perfil cambió mientras se generaban las rutinas. Vuelve a generar para usar la configuración actual."
                            }else if(result.isEmpty()){
                                if(timingProved&&category==selected&&strengthGroup&&requestedLevel==level.toInt()&&
                                    avoidImpact==noImpact&&onlyBody==noGear)
                                    confirmedBlocked=confirmedBlocked+TimedStrengthOption(requestedMinutes,requestedCount)
                                ui.generated[mode]=emptyList()
                                info=if(intervals||continuous)
                                    "No hay combinaciones compatibles para este formato, material y duración."
                                else "No hay una combinación compatible con $requestedCount ejercicios principales en $requestedMinutes min. Ajusta el tiempo o revisa los filtros."
                            }else{
                                val ranked=if(category in strengthGroups)result.sortedBy{plan->
                                    when(val signature=generatedExerciseSignature(plan,s.catalog)){
                                        earlierLead->2
                                        in alreadyShown->1
                                        else->0
                                    }
                                }else result
                                ui.generated[mode]=ranked
                                lastLeadSignature=generatedExerciseSignature(ranked.first(),s.catalog)
                                val actual=ranked.first().a("items").length()
                                info=if(!intervals&&!continuous&&actual<requestedCount)
                                    "Por recuperación se incluyeron $actual de $requestedCount ejercicios principales."
                                else if(result.all{it.b("coordinatedTimeLimitedByDose")})
                                    "No se alcanzó el tiempo elegido. Estas son alternativas compatibles más cortas."
                                else if(intervals||continuous) "${result.size} rutinas generadas."
                                else "${result.size} rutinas generadas con $actual ejercicios principales."
                            }
                        }catch(e:kotlinx.coroutines.CancellationException){
                            throw e
                        }catch(e:Exception){
                            info=e.message?:"No fue posible generar la sesión."
                        }finally{busy=false}
                    }
                }
            }
        }
        if(info.isNotBlank())HNotice(info)
        if(ui.generated[mode]!=null)HButton("REINICIAR GENERACIÓN",Modifier.fillMaxWidth(),enabled=!busy){
            ui.generated.remove(mode)
            info=""
        }
        HText("La intensidad se adapta al nivel, historial y restricciones del perfil. Esta función no modifica las misiones diarias.",
            size=13,color=c.muted)
    }
}
@Composable
fun MonarchRoutineCard(ui:NativeUi,r:JSONObject,p:JSONObject){
    val s=ui.store
    val c=LocalHunter.current
    val reasons=remember(r,s.revision.intValue){routineReasons(s,r,p)}
    val valid=reasons.isEmpty()
    val rows=r.a("items").objects()
    val minutes=remember(r,p) { maxOf(routineMinutes(s,r,p),(r.i("learnedEstimatedSeconds")+59)/60) }
    val tag=r.s("focus3845")
    val tint=routineGroupColors[tag]?:when(r.s("category")){
        "Cardio"->routineGroupColors.getValue("cardio")
        "Movilidad"->routineGroupColors.getValue("mobility")
        else->c.accent
    }
    HPanel(padding=18){
        Row(Modifier.fillMaxWidth(),horizontalArrangement=Arrangement.SpaceBetween,
            verticalAlignment=Alignment.CenterVertically){
            HText(r.s("category","RUTINA").uppercase(),size=12,color=tint,bold=true)
            HText(if(valid)"✓ COMPATIBLE" else "REVISAR PERFIL",
                size=12,color=if(valid)routineGroupColors.getValue("mobility") else
                    routineGroupColors.getValue("lower"),bold=true)
        }
        Heading(r.s("name","Secuencia de entrenamiento"),size=25)
        Row(Modifier.fillMaxWidth(),horizontalArrangement=Arrangement.spacedBy(10.dp)){
            HText("≈ $minutes min",size=15,color=c.muted)
            HText("◈ ${rows.size} ejercicios",size=15,color=c.muted)
            HText("${rows.sumOf{it.i("sets")}} series",size=15,color=c.muted)
        }
        if (r.has("availableMinutes")) {
            val budget=r.i("availableMinutes")
            HText("Tiempo disponible · $budget min", size=13, color=c.muted)
            if (r.b("coordinatedTimeLimitedByDose") && minutes<budget)
                HText("Queda tiempo libre con la dosis compatible. Si quieres ocupar más tiempo, prueba con más ejercicios.",
                    size=13,color=c.muted)
            if (budget>0 && minutes>budget)
                HText("La guía supera el tiempo elegido con tu configuración actual. Genera otra para ajustarla a ese límite.",
                    size=13,color=c.muted)
        }
        rows.forEachIndexed{index,row->
            val e=s.catalog.byId[row.s("id")]
            HText("${index+1}. ${e?.name?:row.s("id")}",size=15,maxLines=2)
        }
        if(!valid){
            HText("No asignable: "+reasons.take(2).joinToString("; "),
                size=14,color=c.muted)
        }
        HButton("VER SECUENCIA Y EJERCICIOS  ↗",Modifier.fillMaxWidth(),
            primary=valid){
            ui.open("routine",obj("id" to r.s("id")))
        }
    }
}
