package com.huntersystem.app

import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.shape.GenericShape
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.layout.ContentScale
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
import com.huntersystem.app.planning.CategoryEffortPolicy
import com.huntersystem.app.planning.CategoryMapper
import com.huntersystem.app.planning.AutomaticTimedCount
import com.huntersystem.app.planning.RoutineDurationPolicy
import com.huntersystem.app.planning.ProfileSignature
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.TimeoutCancellationException
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.withTimeout
import kotlinx.coroutines.withTimeoutOrNull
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

/** Centro de rutinas: dos bibliotecas con arte propio y marcos vectoriales adaptables. */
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
        val hunterLibrary: @Composable () -> Unit = {
            MonarchRoutineModeCard(
                title="Biblioteca Hunter",subtitle="$normal rutinas · Sin conexión",
                gym=false,color=Color(0xFF49B9FF),asset="ui46/routine-library.webp"
            ){ui.library="offline"}
        }
        val gymLibrary: @Composable () -> Unit = {
            MonarchRoutineModeCard(
                title="Modo Gimnasio",subtitle="$gym rutinas · Máquinas y pesas",
                gym=true,color=Color(0xFFB68BFF),asset="ui46/routine-gym.webp"
            ){ui.library="gym"}
        }
        if(LocalHunterLandscape.current) HunterLandscapePair(hunterLibrary,gymLibrary)
        else Column(Modifier.fillMaxWidth(),verticalArrangement=Arrangement.spacedBy(26.dp)){
            hunterLibrary()
            gymLibrary()
        }
    }
}
@Composable
private fun MonarchRoutineModeCard(title:String,subtitle:String,gym:Boolean,
    color:Color,asset:String,onClick:()->Unit){
    val shape=remember(gym){GenericShape { size,_ ->
        val c= minOf(size.width,size.height)*0.085f
        moveTo(c,0f);lineTo(size.width-c,0f);lineTo(size.width,c)
        lineTo(size.width,size.height-c);lineTo(size.width-c,size.height)
        lineTo(c,size.height);lineTo(0f,size.height-c);lineTo(0f,c);close()
    }}
    BoxWithConstraints(Modifier.fillMaxWidth().testTag(if(gym)"routine-entry-Modo gimnasio" else "routine-entry-Biblioteca Hunter")
        .semantics(mergeDescendants = true) { contentDescription="$title, $subtitle. Abrir biblioteca." }
        .monarchPressable(shape,role=Role.Button,onClick=onClick)){
        val cardHeight=(maxWidth*0.56f).coerceIn(176.dp,270.dp)
        val compact=maxWidth<320.dp
        Box(Modifier.fillMaxWidth().height(cardHeight)){
            Box(Modifier.matchParentSize().padding(top=10.dp,bottom=4.dp).clip(shape)
                .background(Color(0xFF0C1220))){
                AssetImage(asset,Modifier.matchParentSize(),scale=ContentScale.Crop,alignment=Alignment.CenterEnd)
                Box(Modifier.matchParentSize().background(Brush.horizontalGradient(
                    0f to Color(0xF20B101A),0.43f to Color(0xD00B101A),0.67f to Color(0x250B101A),1f to Color.Transparent)))
                Column(Modifier.align(Alignment.CenterStart).fillMaxWidth(0.58f).padding(start=23.dp,end=3.dp),
                    verticalArrangement=Arrangement.spacedBy(8.dp)){
                    HText(title,size=if(compact)24 else 28,color=Color.White,bold=true)
                    HText(subtitle,size=if(compact)12 else 13,color=Color(0xFFDFE6F7),bold=true)
                }
                HText("→",Modifier.align(Alignment.BottomEnd).padding(end=20.dp,bottom=10.dp),
                    size=28,color=color,bold=true)
            }
            // Canvas is drawn at the real card size; no screenshot or fixed raster border.
            Canvas(Modifier.matchParentSize()){
                val w=size.width; val h=size.height; val top=10.dp.toPx(); val bottom=h-4.dp.toPx()
                val edge=minOf(w,bottom-top)*0.085f
                fun outline(inset:Float):Path=Path().apply{
                    val l=inset;val r=w-inset;val t=top+inset;val b=bottom-inset
                    val cut=(edge-inset*0.4f).coerceAtLeast(3.dp.toPx())
                    moveTo(l+cut,t);lineTo(r-cut,t);lineTo(r,t+cut);lineTo(r,b-cut)
                    lineTo(r-cut,b);lineTo(l+cut,b);lineTo(l,b-cut);lineTo(l,t+cut);close()
                }
                drawPath(outline(2.dp.toPx()),Color(0xFF121D35),style=Stroke(6.dp.toPx()))
                drawPath(outline(2.dp.toPx()),color.copy(alpha=0.72f),style=Stroke(1.7.dp.toPx()))
                drawPath(outline(6.dp.toPx()),color.copy(alpha=0.42f),style=Stroke(1.dp.toPx()))
                drawPath(outline(9.dp.toPx()),Color.White.copy(alpha=0.15f),style=Stroke(0.7.dp.toPx()))
                val rail=if(gym)0.20f else 0.30f
                drawLine(Brush.horizontalGradient(listOf(Color.Transparent,color,Color.White,color,Color.Transparent)),
                    Offset(w*0.08f,top+3.dp.toPx()),Offset(w*(0.08f+rail),top+3.dp.toPx()),strokeWidth=2.dp.toPx())
                drawLine(color,Offset(w*(1f-0.08f-rail),bottom-3.dp.toPx()),Offset(w*0.92f,bottom-3.dp.toPx()),strokeWidth=2.dp.toPx())
                val cx=w/2f; val badge=18.dp.toPx()
                val gem=Path().apply{
                    if(gym){moveTo(cx-badge*1.6f,top);lineTo(cx-badge,top-7.dp.toPx());lineTo(cx+badge,top-7.dp.toPx());lineTo(cx+badge*1.6f,top);lineTo(cx,top+badge*1.1f);lineTo(cx-badge*1.6f,top)}
                    else{moveTo(cx,0f);lineTo(cx+badge*1.6f,top);lineTo(cx,top+badge*1.25f);lineTo(cx-badge*1.6f,top)}
                    close()
                }
                drawPath(gem,Color(0xFF101A2B))
                drawPath(gem,color,style=Stroke(1.7.dp.toPx()))
                val cy=top+2.dp.toPx()
                if(gym){
                    drawLine(color,Offset(cx-9.dp.toPx(),cy),Offset(cx+9.dp.toPx(),cy),strokeWidth=2.dp.toPx())
                    for(d in listOf(-1,1))drawLine(color,Offset(cx+d*6.dp.toPx(),cy-5.dp.toPx()),Offset(cx+d*6.dp.toPx(),cy+5.dp.toPx()),strokeWidth=3.dp.toPx())
                }else{
                    val emblem=Path().apply{moveTo(cx,cy+7.dp.toPx());lineTo(cx-7.dp.toPx(),cy+1.dp.toPx());lineTo(cx-7.dp.toPx(),cy-6.dp.toPx());lineTo(cx,cy-2.dp.toPx());lineTo(cx+7.dp.toPx(),cy-6.dp.toPx());lineTo(cx+7.dp.toPx(),cy+1.dp.toPx());close()}
                    drawPath(emblem,color,style=Stroke(1.5.dp.toPx()))
                }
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
    val controls=automaticRoutineControls(ui,mode,tab=="generate" && ui.stack.isEmpty())
    val generatedScroll=rememberLazyListState()
    val searchScroll=rememberLazyListState()
    val p=remember(revision){s.adjusted()}
    val generated=ui.generated[mode]
    // The generator has no dependency on the original-library search results.
    // Avoid walking/filtering those routines at entry or while generating.
    val list=if(tab=="search"){
        val base=remember(revision,mode){
            (s.catalog.trainingRoutines+s.state.a("customRoutines").objects())
                .filter{it.b("gymOnly23")== (mode=="gym") &&
                    it.a("items").objects().all { item -> s.catalog.classification(item.s("id")) != null }}
        }
        remember(base,revision,n,category,duration,equipment,impact,query,safeOnly){
            val needle=normalize(query)
            base.filter{r->
                r.i("level")==n &&
                (category.isBlank()||r.s("category")==category) &&
                (needle.isBlank()||normalize(r.s("name")).contains(needle)) &&
                (duration.isBlank()||durationOk(routineMinutes(s,r,p),duration)) &&
                equipmentOk(r,s,equipment) && (impact=="all"||impactOk(r,s,impact)) &&
                (!safeOnly||routineReasons(s,r,p).isEmpty())
            }
        }
    }else emptyList()
    Box(Modifier.fillMaxSize(),contentAlignment=Alignment.TopCenter) {
    Column(Modifier.widthIn(max=960.dp).fillMaxWidth().fillMaxHeight()
        .padding(start=18.dp,top=20.dp,end=18.dp)){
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
                    controls()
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
                        HText("${list.size} rutinas encontradas",size=16,color=c.accent,bold=true)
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
}
@Composable
private fun automaticRoutineControls(ui:NativeUi,mode:String,active:Boolean): @Composable () -> Unit {
    val s=ui.store
    val c=LocalHunter.current
    val revision=s.revision.intValue
    val date=java.time.LocalDate.now()
    val preferred=remember(s,revision,date){automaticRoutineGroup(s.coordinatedTrainingProfile(date),date)}
    var selected by rememberSaveable(mode,preferred){mutableStateOf(preferred)}
    var duration by rememberSaveable(mode){mutableStateOf((s.profile?.i("minutes",30)?.takeIf { it in RoutineDurationPolicy.supported }?:30).toString())}
    var customTimeOpen by rememberSaveable(mode){mutableStateOf(false)}
    var customTime by rememberSaveable(mode){mutableStateOf(duration)}
    var level by rememberSaveable(mode){mutableStateOf(level(s.profile?:JSONObject()).toString())}
    val strengthGroups=setOf("upper","lower","core")
    var separateOptions by rememberSaveable(mode,preferred){mutableStateOf(preferred !in strengthGroups)}
    val strengthGroup=selected in strengthGroups
    var noImpact by rememberSaveable(mode){mutableStateOf(false)}
    var noGear by rememberSaveable(mode){mutableStateOf(false)}
    var cardioFormat by rememberSaveable(mode){mutableStateOf("")}
    var extras by rememberSaveable(mode){mutableStateOf(false)}
    var info by remember(mode){mutableStateOf("")}
    // Keep the effect outside LazyColumn. Scrolling past the controls must
    // neither cancel a request nor produce another set on the way back.
    val key=listOf(mode,date,revision,selected,level,duration,
        noImpact,noGear,cardioFormat.takeIf{selected=="cardio"})
    var completed by remember(mode){mutableStateOf<List<Any?>?>(null)}
    LaunchedEffect(active,key) {
        if(!active || completed==key && !ui.generated[mode].isNullOrEmpty())return@LaunchedEffect
        completed=null
        ui.generated.remove(mode)
        info="Preparando sesiones compatibles con tu perfil…"
        kotlinx.coroutines.delay(300)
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
                val requestedRevision=s.revision.intValue
                val logs=s.logs.copyJson()
                val now=java.time.LocalDate.now()
                val learned=s.coordinatorLearning()
                val learnedPace=learned.paceFactors(now)
                val learnedPriorities=CategoryMapper.normalize(category)
                    ?.let{learned.priorities(now,it,requestedMinutes)}.orEmpty()
                val progress=MonarchProgressRepository(s)
                val history=TrainingHistory(efforts=progress.efforts(), interruptions=progress.interruptions())
                val avoidImpact=noImpact
                val onlyBody=noGear
                val intervals=cardioFormat=="intervals" && category=="cardio"
                val continuous=cardioFormat=="continuous" && category=="cardio"
                val profileKey=ProfileSignature.stable(s.planner.profileKey(p),p.i("hunterXpRankIndex").toString())
                val memoryScope=RoutineGenerationMemory.scope(profileKey,mode,category,requestedLevel,
                    requestedMinutes,null,avoidImpact,onlyBody,
                    if(intervals)"intervals" else if(continuous)"continuous" else "general")
                val recentlyShown=RoutineGenerationMemory.read(s.context,memoryScope)
                val variation=if(recentlyShown.isEmpty())"default" else java.util.UUID.randomUUID().toString()
                info="Construyendo sesiones compatibles con tu perfil…"
                // Counts are a search option, not a fixed prescription. The first
                // answer still uses the established generator and its exact timing,
                // eligibility, dose and recovery checks. A specialist cardio guide
                // keeps its authored structure entirely unchanged.
                val policyCategory=CategoryMapper.normalize(category)
                val allowedCounts=policyCategory?.let {
                    AutomaticTimedCount.order(requestedMinutes,
                        CategoryEffortPolicy.decide(history.efforts,now,it,history.interruptions))
                }.orEmpty()
                suspend fun generate(candidateCount:Int?=null,seed:String=variation,
                    recent:List<String> = recentlyShown):List<JSONObject> = withContext(Dispatchers.Default) {
                    val generationContext=coroutineContext
                    s.planner.generateRoutineOptions(mode,category,requestedLevel,
                        requestedMinutes,seed,p,logs,avoidImpact=avoidImpact,onlyBody=onlyBody,
                        cardioIntervals=intervals,cardioContinuous=continuous,history=history,
                        requestedCount=candidateCount,learnedPace=learnedPace,learnedPriorities=learnedPriorities,
                        automaticStrengthCount=strengthGroup,recentCombinations=recent,
                        checkpoint={generationContext.ensureActive()})
                }
                fun describe(results:List<JSONObject>):String {
                    val sizes=results.map{it.a("items").length()}.distinct().sorted()
                    val base=when {
                        results.all{it.b("bodyMapCompatibleShortfall")} ->
                            "Mantienes el objetivo de $requestedMinutes min. Estas opciones muestran el tiempo compatible real; no se amplía la dosis para llenar el tiempo."
                        results.all{it.b("coordinatedTimeLimitedByDose")} ->
                            "No se alcanzó el tiempo elegido. Estas son alternativas compatibles más cortas."
                        intervals||continuous -> "${results.size} rutinas generadas."
                        sizes.size>1 -> "${results.size} rutinas generadas con ${sizes.first()}–${sizes.last()} ejercicios principales."
                        else -> "${results.size} rutinas generadas con ${sizes.first()} ejercicios principales."
                    }
                    return if(recentlyShown.isNotEmpty()&&results.all{generatedExerciseSignature(it) in recentlyShown})
                        "$base No se encontró una combinación nueva en esta búsqueda; se muestran opciones válidas ya vistas."
                    else base
                }
                try {
                    val result=withTimeout(60_000L) {
                        val initial=generate()
                        if(initial.isNotEmpty() || strengthGroup || intervals || continuous) initial
                        else {
                            // The general generator's automatic branch already
                            // searches its duration-based count downward. Only
                            // if nothing fits, try the remaining higher counts
                            // (up to ten) and the previous profile preference as
                            // a fallback candidate, never as a required count.
                            val initialSize=when {
                                requestedMinutes<=15->3
                                requestedMinutes<=20->4
                                requestedMinutes<=30->5
                                else->6
                            }
                            val profilePreference=p.i("routineExerciseCount",p.i("dailyMissions",3))
                            val trialCounts=(allowedCounts.filter{it>initialSize}+
                                listOf(profilePreference).filter{it in allowedCounts}).distinct()
                            var fallback=emptyList<JSONObject>()
                            for(size in trialCounts) {
                                coroutineContext.ensureActive()
                                fallback=generate(size)
                                if(fallback.isNotEmpty())break
                            }
                            fallback
                        }
                    }
                    coroutineContext.ensureActive()
                    if(s.revision.intValue!=requestedRevision){
                        info="Actualizando las propuestas según tu perfil."
                    }else if(result.isEmpty()){
                        ui.generated[mode]=emptyList()
                        info=if(s.rules.gate(p).ok.not()) s.rules.gate(p).reason
                        else if(BodyMapRestrictions.hasSelection(p)) "No hay una combinación compatible con las zonas marcadas, la categoría y el material elegido. Puedes elegir otra categoría sin quitar las restricciones."
                        else if(intervals||continuous)
                            "No hay combinaciones compatibles para este formato, material y duración."
                        else "No se encontró una rutina compatible en el rango de $requestedMinutes min. Cambia el tiempo o revisa los filtros."
                    }else{
                        val seen=recentlyShown.toSet()
                        val ranked=result.sortedBy{generatedExerciseSignature(it) in seen}
                        ui.generated[mode]=ranked
                        completed=key
                        RoutineGenerationMemory.record(s.context,memoryScope,ranked.map(::generatedExerciseSignature))
                        info=describe(ranked)

                        // Show and retain the first valid result immediately.
                        // Bounded, optional nearby-count probes may contribute
                        // one genuinely different-size routine per count while
                        // using the same planner; they cannot erase or delay it.
                        if(!intervals&&!continuous){
                            val existingSizes=ranked.map{it.a("items").length()}.toMutableSet()
                            val anchor=ranked.first().a("items").length()
                            val trialCounts=allowedCounts.filter{it !in existingSizes}
                                .sortedWith(compareBy<Int>{kotlin.math.abs(it-anchor)}.thenBy{it}).take(2)
                            val distinctAlternatives=mutableListOf<JSONObject>()
                            val signatures=ranked.mapTo(mutableSetOf(),::generatedExerciseSignature)
                            val timeBand=RoutineDurationPolicy.band(requestedMinutes)
                            for(size in trialCounts){
                                coroutineContext.ensureActive()
                                if(s.revision.intValue!=requestedRevision) break
                                val additional=try {
                                    withTimeoutOrNull(2_500L){
                                        generate(size,"$variation|auto-count-$size",recentlyShown+signatures)
                                    }.orEmpty()
                                }catch(e:kotlinx.coroutines.CancellationException){throw e}
                                catch(_:Exception){emptyList()}
                                val alternative=additional.firstOrNull {
                                    val count=it.a("items").length()
                                    val nominal=it.i("coordinatedSeconds").toLong()
                                    val estimated=maxOf(nominal,it.i("learnedEstimatedSeconds").toLong())
                                    count in allowedCounts && count !in existingSizes &&
                                        !it.b("coordinatedTimeLimitedByDose") &&
                                        nominal in timeBand && estimated in timeBand &&
                                        generatedExerciseSignature(it) !in signatures
                                }
                                if(alternative!=null && s.revision.intValue==requestedRevision){
                                    existingSizes+=alternative.a("items").length()
                                    signatures+=generatedExerciseSignature(alternative)
                                    distinctAlternatives+=alternative
                                    val merged=(ranked.take(1)+distinctAlternatives+ranked.drop(1))
                                        .distinctBy(::generatedExerciseSignature).take(6)
                                    ui.generated[mode]=merged
                                    RoutineGenerationMemory.record(s.context,memoryScope,merged.map(::generatedExerciseSignature))
                                    info=describe(merged)
                                }
                            }
                        }
                    }
                }catch(e:TimeoutCancellationException){
                    info="Se agotó el tiempo de búsqueda con estos ajustes."
                }catch(e:kotlinx.coroutines.CancellationException){
                    throw e
                }catch(e:Exception){
                    info=e.message?:"No fue posible generar la sesión."
                }
            }
        }

}
    return {
    HPanel(padding=17){
        Eyebrow("GENERADOR MONARCA  /  100 % LOCAL")
        Heading("Genera una rutina",size=29)
        HText("Las propuestas se actualizan al cambiar el grupo, el tiempo o el nivel.",
            size=15,color=c.muted)
        HunterWindowSections(minimumWidth=512, spacing=10, first = {
        val label=if(separateOptions) "Actividad independiente" else "Grupo de trabajo"
        val options=groupLabels.toList().filter { (it.first in strengthGroups)!=separateOptions }
        HSelect(label,selected,options){
            selected=it
        }
        HButton(if(separateOptions) "VOLVER A LOS TRES GRUPOS" else "CARDIO O MOVILIDAD POR SEPARADO",
            Modifier.fillMaxWidth()) {
            separateOptions=!separateOptions
            selected=if(separateOptions)"cardio" else preferred.takeIf{it in strengthGroups}?:"upper"
            info=""
        }

 }, second = {
 HSelect("Nivel técnico",level,routineLevels){level=it}
        HButton(if(extras)"Ocultar ajustes extra" else "Ajustes extra",Modifier.fillMaxWidth()){
            extras=!extras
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
        val timeOptions=(timedStrengthDurations+listOfNotNull(duration.toIntOrNull())).distinct().sorted()
        HSelect("Tiempo disponible",duration,timeOptions.map{it.toString() to "$it min"},Modifier.fillMaxWidth()){
            duration=it; info=""; customTime=it; customTimeOpen=false
        }
        HButton(if(customTimeOpen)"Ocultar tiempo personalizado" else "Tiempo personalizado",Modifier.fillMaxWidth()){
            customTime=duration
            customTimeOpen=!customTimeOpen
        }
        if(customTimeOpen){
            HInput(customTime,{customTime=it.filter(Char::isDigit).take(2)},"Minutos (10 a 60)",number=true)
            val valid=customTime.toIntOrNull()?.let{it in RoutineDurationPolicy.supported}==true
            HButton("Aplicar tiempo",Modifier.fillMaxWidth(),enabled=valid){
                duration=customTime.toInt().toString(); customTimeOpen=false; info=""
            }
        }
        HText(if(strengthGroup)
            "El coordinador ajusta la cantidad según el tiempo y el perfil. Cardio y movilidad cuentan solo para el tiempo."
            else "El coordinador ajusta la cantidad de ejercicios según el tiempo y el perfil.",
            size=14,color=c.muted)
        if(info.isNotBlank())HNotice(info)
        HText("La intensidad se adapta al nivel, historial y restricciones del perfil. Esta función no modifica las misiones diarias.",
            size=13,color=c.muted)
    }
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
        if(r.b("longRoutineGymMixed"))HText("Gimnasio · incluye ejercicios sin carga compatibles",size=13,color=c.muted)
        if(r.b("longRoutineBalanced"))HText("Duración total: fuerza, preparación, cardio suave y vuelta a la calma. La dosis de fuerza no aumenta.",size=13,color=c.muted)
        if (r.has("availableMinutes")) {
            val budget=r.i("availableMinutes")
            HText("Tiempo disponible · $budget min", size=13, color=c.muted)
            if (r.b("coordinatedTimeLimitedByDose") && minutes<budget)
                HText(if(r.b("bodyMapCompatibleShortfall"))
                    "Tiempo real de los movimientos compatibles con las zonas marcadas; no se agrega dosis para llenar el tiempo."
                    else "No se alcanza el tiempo elegido con los ejercicios y las dosis compatibles; la guía muestra su duración real.",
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
