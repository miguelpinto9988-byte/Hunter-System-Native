package com.huntersystem.app

import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.shape.GenericShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material3.Switch
import androidx.compose.ui.layout.ContentScale
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.saveable.rememberSaveableStateHolder
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.FilterQuality
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.res.imageResource
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.stateDescription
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
internal fun routineOrderedTimeOptions(current:Int?):List<Int> =
    (timedStrengthDurations+listOfNotNull(current)).distinct().sorted()
private val routineDurations = listOf("" to "Todas","short" to "5–10 min","medium" to "10–20 min","long" to "21–30 min", "extra" to "Más de 30")
private val routineCategories = listOf("" to "Todas","Fuerza" to "Fuerza","Cardio" to "Cardio","Movilidad" to "Movilidad","Mixta" to "Mixta")
private val routineImpact = listOf("all" to "Todos","low" to "Sin saltos","jumps" to "Con saltos")
private val routineEquipment = listOf("all" to "Todas","body" to "Peso corporal","db" to "Mancuernas")
private val routineGymFilters = listOf("all" to "Todas","machine" to "Máquinas","cable" to "Poleas",
    "bars" to "Barras y banco","cardio" to "Cardio","db" to "Mancuernas")
private val routineCardioGear = setOf("cardio","bike","rower","elliptical","airbike","skierg")
private fun routineSearchEquipment(mode: String)=if(mode=="gym")routineGymFilters else routineEquipment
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
    val keys=ex.flatMap{it.equipmentKeys}.toSet()
    return when(filter){
        "body" -> ex.all{it.equipment=="body"&&!it.gym} && "db" !in keys
        "db" -> "db" in keys || ex.any{it.equipment=="db"}
        "machine","cable" -> filter in keys
        "bars" -> keys.any{it in setOf("barbell","bench","smith","inclinebench","trapbar","rack")}
        "cardio" -> keys.any{it in routineCardioGear} || ex.any{it.cardioEquipment!=null}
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
        else rs+=s.rules.optionalRoutineReasons(e,p).take(2)
    }
    return rs.distinct()
}
/** Display the actual prescribed guided duration, not the catalog's old
 * declared metadata or a learned pace prediction. All routine surfaces and
 * duration filters use this same value. Existing generation/fit logic is unchanged. */
internal fun routineDisplayMinutes(s:NativeStore,r:JSONObject,p:JSONObject):Int =
    s.planner.minutes(r,routineExecutionProfile(p,r)).coerceAtLeast(0)

internal fun routineLearnedMinutes(r:JSONObject):Int =
    ((r.i("learnedEstimatedSeconds").coerceAtLeast(0).toLong()+59)/60).toInt()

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
/** The frame WebPs contain transparent margins and asymmetric crests. Their artwork
 * must use the same normalized bevel, not the bounds of the bitmap: otherwise
 * the image escapes the metal at the top/right on wide or short cards.
 * Coordinates were traced in the original 801×490 and 807×498 frame assets.
 */
private fun routineModeFrameShape(gym:Boolean,outer:Boolean)=GenericShape { size,_ ->
    val sourceWidth=if(gym)807f else 801f
    val sourceHeight=if(gym)498f else 490f
    val points=when {
        gym&&outer -> floatArrayOf(6f,73f,43f,31f,300f,31f,364f,4f,445f,4f,479f,27f,
            763f,31f,801f,70f,801f,435f,762f,477f,443f,477f,404f,498f,368f,477f,42f,477f,6f,437f)
        gym -> floatArrayOf(16f,77f,48f,39f,760f,39f,791f,77f,791f,430f,757f,470f,48f,470f,16f,430f)
        outer -> floatArrayOf(7f,77f,45f,37f,246f,37f,256f,28f,339f,28f,400f,4f,456f,28f,
            530f,28f,543f,37f,754f,37f,793f,78f,793f,433f,754f,480f,46f,480f,7f,434f)
        else -> floatArrayOf(17f,80f,49f,46f,751f,46f,784f,80f,784f,429f,750f,472f,50f,472f,17f,429f)
    }
    moveTo(size.width*points[0]/sourceWidth,size.height*points[1]/sourceHeight)
    for(index in 2 until points.size step 2)
        lineTo(size.width*points[index]/sourceWidth,size.height*points[index+1]/sourceHeight)
    close()
}

/** A faceted, theme-tinted navigation glyph that matches the native Hunter
 * crystal/metal language; the enclosing card remains the sole touch target.
 */
@Composable
private fun RoutineForwardAffordance(modifier:Modifier=Modifier,tint:Color=LocalHunter.current.accent){
    Canvas(modifier){
        val w=size.width
        val h=size.height
        fun facet(inset:Float)=androidx.compose.ui.graphics.Path().apply {
            moveTo(w*(.21f+inset),h*.11f)
            lineTo(w*(.86f+inset),h*.50f)
            lineTo(w*(.21f+inset),h*.89f)
            lineTo(w*(.40f+inset),h*.50f)
            close()
        }
        val front=facet(0f)
        drawPath(front,Brush.horizontalGradient(listOf(tint.copy(alpha=.3f),tint)))
        drawPath(front,tint.copy(alpha=.95f),style=androidx.compose.ui.graphics.drawscope.Stroke(width=1.dp.toPx()))
        drawLine(tint.copy(alpha=.55f),androidx.compose.ui.geometry.Offset(w*.07f,h*.29f),
            androidx.compose.ui.geometry.Offset(w*.26f,h*.50f),strokeWidth=1.dp.toPx())
        drawLine(tint.copy(alpha=.55f),androidx.compose.ui.geometry.Offset(w*.26f,h*.50f),
            androidx.compose.ui.geometry.Offset(w*.07f,h*.71f),strokeWidth=1.dp.toPx())
    }
}

@Composable
private fun MonarchRoutineModeCard(title:String,subtitle:String,gym:Boolean,
    color:Color,asset:String,onClick:()->Unit){
    val frameShape=remember(gym){routineModeFrameShape(gym,outer=true)}
    val artShape=remember(gym){routineModeFrameShape(gym,outer=false)}
    BoxWithConstraints(Modifier.fillMaxWidth().testTag(if(gym)"routine-entry-Modo gimnasio" else "routine-entry-Biblioteca Hunter")
        .semantics(mergeDescendants = true) { contentDescription="$title, $subtitle. Abrir biblioteca." }
        .clickable(role=Role.Button,onClick=onClick)){
        // Keep the approved landscape-phone pairing. Larger screens may use
        // a proportionately taller illustration without changing navigation.
        val cardHeight=(maxWidth*0.56f).coerceIn(176.dp,if(maxWidth>=480.dp)336.dp else 270.dp)
        val compact=maxWidth<320.dp
        Box(Modifier.fillMaxWidth().height(cardHeight)){
            Box(Modifier.matchParentSize().clip(artShape)
                .background(Color(0xFF0C1220))){
                AssetImage(asset,Modifier.matchParentSize(),scale=ContentScale.Crop,alignment=Alignment.CenterEnd,filterQuality=FilterQuality.High)
                Box(Modifier.matchParentSize().background(Brush.horizontalGradient(
                    0f to Color(0xF20B101A),0.43f to Color(0xD00B101A),0.67f to Color(0x250B101A),1f to Color.Transparent)))
                Column(Modifier.align(Alignment.CenterStart).fillMaxWidth(0.58f).padding(start=23.dp,end=3.dp),
                    verticalArrangement=Arrangement.spacedBy(8.dp)){
                    HText(title,size=if(compact)24 else 28,color=Color.White,bold=true)
                    HText(subtitle,size=if(compact)12 else 13,color=Color(0xFFDFE6F7),bold=true)
                }
                RoutineForwardAffordance(Modifier.align(Alignment.BottomEnd)
                    .padding(end=26.dp,bottom=20.dp).size(30.dp,24.dp),color)
            }
            // Both layers share identical live card bounds. Clip the isolated
            // original frame itself too, removing stray alpha outside its
            // metallic silhouette while preserving its embossed crests.
            AssetImage(if(gym)"ui46/routine-gym-frame.webp" else "ui46/routine-library-frame.webp",
                Modifier.matchParentSize().clip(frameShape),scale=ContentScale.FillBounds,filterQuality=FilterQuality.High)
        }
    }
}
/** Only the actual glyphs cropped from the approved Generator and Results
 * artwork are used here, with their panel backgrounds removed. The monochrome
 * assets take the current Hunter theme tint (light/dark and selected accent).
 * Other screens retain their existing icon vocabulary. */
@Composable
private fun RoutineApprovedIcon(key:String,modifier:Modifier=Modifier,tint:Color=LocalHunter.current.muted){
    if(key=="dumbbell"){
        HunterApprovedIcon(HunterApprovedGlyph.EXERCISES,modifier,tint)
        return
    }
    if(key=="clock"){
        HunterApprovedIcon(HunterApprovedGlyph.CLOCK,modifier,tint)
        return
    }
    val id=when(key){
        "week_upper"->R.drawable.hunter_routine_approved_upper
        "week_lower"->R.drawable.hunter_routine_approved_lower
        "week_core"->R.drawable.hunter_routine_approved_core
        "week_cardio"->R.drawable.hunter_routine_approved_cardio
        "week_mobility"->R.drawable.hunter_routine_approved_mobility
        "settings"->R.drawable.hunter_routine_approved_gear
        "shield"->R.drawable.hunter_routine_approved_shield
        "edit"->R.drawable.hunter_routine_approved_pencil
        "series"->R.drawable.hunter_routine_approved_series
        "radio_off"->R.drawable.hunter_routine_approved_radio_off
        "radio_on"->R.drawable.hunter_routine_approved_radio_on
        "crystal"->R.drawable.hunter_routine_approved_crystal
        else->return
    }
    Image(bitmap=ImageBitmap.imageResource(id=id),contentDescription=null,
        modifier=modifier,contentScale=ContentScale.Fit,filterQuality=FilterQuality.High,
        colorFilter=if(key=="crystal")null else ColorFilter.tint(tint))
}

@Composable
private fun RoutineChoice(label:String,chosen:Boolean,modifier:Modifier=Modifier,
                          icon:String?=null,large:Boolean=false,mark:Boolean=false,compact:Boolean=false,
                          short:Boolean=false,onClick:()->Unit){
    val c=LocalHunter.current
    val shape=RoundedCornerShape(12.dp)
    Box(modifier.defaultMinSize(minHeight=if(large)92.dp else if(short)44.dp else 48.dp)
        .then(if(compact||short)Modifier.padding(vertical=3.dp) else Modifier)
        .clip(shape).background(if(chosen)c.selected else c.surface)
        .monarchPressable(shape,active=chosen,role=Role.RadioButton,onClick=onClick)
        .semantics { selected=chosen },contentAlignment=Alignment.Center){
        if(large) Column(Modifier.padding(vertical=8.dp,horizontal=4.dp),
            horizontalAlignment=Alignment.CenterHorizontally,verticalArrangement=Arrangement.spacedBy(3.dp)){
            if(icon!=null) RoutineApprovedIcon(icon,Modifier.size(50.dp),if(chosen)c.accent else c.muted)
            HText(label,size=14,bold=true,color=if(chosen)c.accent else c.text)
        }else Row(Modifier.padding(horizontal=if(compact)4.dp else 7.dp,vertical=if(compact||short)5.dp else 8.dp),
            horizontalArrangement=Arrangement.spacedBy(5.dp),verticalAlignment=Alignment.CenterVertically){
            if(mark)RoutineApprovedIcon(if(chosen)"radio_on" else "radio_off",
                Modifier.size(19.dp),if(chosen)c.accent else c.muted)
            if(icon!=null) RoutineApprovedIcon(icon,Modifier.size(23.dp),if(chosen)c.accent else c.muted)
            HText(label,size=if(compact)12 else 14,bold=true,color=if(chosen)c.accent else c.text,
                textAlign=androidx.compose.ui.text.style.TextAlign.Center)
        }
    }
}

@Composable
private fun RoutineTimeChoice(minutes:Int,chosen:Boolean,modifier:Modifier=Modifier,onClick:()->Unit){
    val c=LocalHunter.current
    val shape=RoundedCornerShape(12.dp)
    Box(modifier.heightIn(min=44.dp).clip(shape)
        .background(if(chosen)c.selected else c.surface)
        .monarchPressable(shape,active=chosen,role=Role.RadioButton,onClick=onClick)
        .semantics{selected=chosen},
        contentAlignment=Alignment.Center){
        HText("$minutes min",size=11,bold=true,color=if(chosen)c.accent else c.text,
            textAlign=androidx.compose.ui.text.style.TextAlign.Center,maxLines=1)
    }
}

@Composable
private fun RoutineChoices(options:List<Pair<String,String>>,chosen:String,columns:Int=3,onChoose:(String)->Unit){
    Column(Modifier.fillMaxWidth(),verticalArrangement=Arrangement.spacedBy(6.dp)){
        options.chunked(columns).forEach { row ->
            Row(Modifier.fillMaxWidth(),horizontalArrangement=Arrangement.spacedBy(6.dp)){
                row.forEach{(id,label)->RoutineChoice(label,chosen==id,Modifier.weight(1f),short=true){onChoose(id)}}
                repeat(columns-row.size){Spacer(Modifier.weight(1f))}
            }
        }
    }
}

@Composable
private fun RoutineCompactSearch(query:String,onChange:(String)->Unit){
    val c=LocalHunter.current
    val shape=RoundedCornerShape(12.dp)
    BasicTextField(value=query,onValueChange=onChange,
        modifier=Modifier.fillMaxWidth().heightIn(min=48.dp).clip(shape).background(c.input)
            .monarchOutline(shape).semantics { contentDescription="Buscar por nombre" }
            .testTag("routineSearch"),
        textStyle=TextStyle(fontFamily=FitnessSans,fontSize=16.sp,color=c.text,fontWeight=FontWeight.Bold),
        singleLine=true,cursorBrush=SolidColor(c.accent),decorationBox={input->
            Row(Modifier.padding(horizontal=12.dp,vertical=10.dp),
                verticalAlignment=Alignment.CenterVertically,horizontalArrangement=Arrangement.spacedBy(8.dp)){
                HunterApprovedIcon(HunterApprovedGlyph.SEARCH,Modifier.size(22.dp),c.muted)
                Box(Modifier.weight(1f)){
                    if(query.isBlank())HText("Buscar por nombre",size=15,color=c.muted)
                    input()
                }
            }
        })
}

@Composable
private fun RoutineToggle(label:String,checked:Boolean,onChange:(Boolean)->Unit){
    Row(Modifier.fillMaxWidth(),horizontalArrangement=Arrangement.spacedBy(8.dp),
        verticalAlignment=Alignment.CenterVertically){
        HText(label,Modifier.weight(1f),size=15,bold=true)
        Switch(checked=checked,onCheckedChange=onChange)
    }
}

@Composable
private fun RoutineExpandableHeader(label:String,expanded:Boolean,icon:String?=null,onClick:()->Unit){
    val c=LocalHunter.current
    Row(Modifier.fillMaxWidth().heightIn(min=48.dp)
        .clickable(role=Role.Button,onClick=onClick)
        .semantics{stateDescription=if(expanded)"Abierto" else "Cerrado"}
        .padding(horizontal=3.dp,vertical=6.dp),
        horizontalArrangement=Arrangement.spacedBy(8.dp),
        verticalAlignment=Alignment.CenterVertically){
        if(icon!=null)RoutineApprovedIcon(icon,Modifier.size(24.dp),if(expanded)c.accent else c.muted)
        HText(label,Modifier.weight(1f),size=16,bold=true)
        HText(if(expanded)"▴" else "▾",size=16,color=c.muted,bold=true)
    }
}

@Composable
private fun RoutineOutlinedSection(content:@Composable ColumnScope.()->Unit){
    val c=LocalHunter.current
    val shape=RoundedCornerShape(12.dp)
    Column(Modifier.fillMaxWidth().clip(shape).background(c.surface).monarchOutline(shape)
        .padding(horizontal=9.dp),verticalArrangement=Arrangement.spacedBy(4.dp),content=content)
}

@Composable
private fun RoutineTextAction(label:String,modifier:Modifier=Modifier,maxLines:Int=2,onClick:()->Unit){
    val c=LocalHunter.current
    Box(modifier.heightIn(min=48.dp).clickable(role=Role.Button,onClick=onClick),
        contentAlignment=Alignment.Center){
        HText(label,size=13,color=c.accent,bold=true,
            textAlign=androidx.compose.ui.text.style.TextAlign.Center,maxLines=maxLines)
    }
}

@Composable
private fun RoutineGymChecks(options:List<Pair<String,String>>,checked:(String)->Boolean,onToggle:(String)->Unit){
    BoxWithConstraints(Modifier.fillMaxWidth()){
        val columns=if(maxWidth>=292.dp)2 else 1
        Column(Modifier.fillMaxWidth(),verticalArrangement=Arrangement.spacedBy(2.dp)){
            options.filter{it.first!="cardio"}.chunked(columns).forEach{row->
                Row(Modifier.fillMaxWidth(),horizontalArrangement=Arrangement.spacedBy(8.dp)){
                    row.forEach{(id,label)->HCheck(label,checked(id),Modifier.weight(1f)){onToggle(id)}}
                    repeat(columns-row.size){Spacer(Modifier.weight(1f))}
                }
            }
            options.firstOrNull{it.first=="cardio"}?.let{(id,label)->
                HCheck(label,checked(id)){onToggle(id)}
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
    var equipmentOpen by rememberSaveable(mode){mutableStateOf(false)}
    var impact by rememberSaveable(mode){mutableStateOf("all")}
    var query by rememberSaveable(mode){mutableStateOf("")}
    var safeOnly by rememberSaveable(mode){mutableStateOf(false)}
    var moreFilters by rememberSaveable(mode){mutableStateOf(false)}
    val controls=automaticRoutineControls(ui,mode,tab=="generate" && ui.stack.isEmpty())
    val generatedScroll=rememberLazyListState()
    val searchScroll=rememberLazyListState()
    val p=remember(revision){s.adjusted()}
    val generated=ui.generated[mode].takeIf{controls.resultsReady}
    // The original routines are always browseable; equipment is an explicit
    // search filter, never a blocking condition from the stored profile.
    val list=if(tab=="search"){
        val base=remember(revision,mode){
            (s.catalog.trainingRoutines+s.state.a("customRoutines").objects())
                .filter{it.b("gymOnly23")== (mode=="gym") &&
                    it.a("items").objects().all { item -> s.catalog.classification(item.s("id")) != null }}
        }
        val durationCache=remember(base,revision,p){mutableMapOf<String,Int>()}
        remember(base,revision,n,category,duration,equipment,impact,query,safeOnly){
            val needle=normalize(query)
            base.filter{r->
                r.i("level")==n &&
                (category.isBlank()||r.s("category")==category) &&
                (needle.isBlank()||normalize(r.s("name")).contains(needle)) &&
                (duration.isBlank()||durationOk(durationCache.getOrPut(r.s("id")){
                    routineDisplayMinutes(s,r,p)
                },duration)) &&
                equipmentOk(r,s,equipment) && (impact=="all"||impactOk(r,s,impact)) &&
                (!safeOnly||routineReasons(s,r,p).isEmpty())
            }
        }
    }else emptyList()
    fun clearFilters(){
        n=level(s.profile?:JSONObject())
        category="";duration="";equipment="all";impact="all";query="";safeOnly=false
        equipmentOpen=false
    }
    Box(Modifier.fillMaxSize(),contentAlignment=Alignment.TopCenter) {
        Column(Modifier.widthIn(max=960.dp).fillMaxWidth().fillMaxHeight()
            .padding(start=18.dp,top=if(LocalHunterLandscape.current)12.dp else 20.dp,end=18.dp)){
            Header(ui)
            Row(Modifier.fillMaxWidth().padding(vertical=2.dp),verticalAlignment=Alignment.CenterVertically,
                horizontalArrangement=Arrangement.spacedBy(5.dp)){
                val backShape=RoundedCornerShape(10.dp)
                Box(Modifier.size(48.dp).clickable(role=Role.Button){ui.library=""}
                    .semantics{contentDescription="Volver al centro"},contentAlignment=Alignment.Center){
                    Box(Modifier.size(36.dp).clip(backShape).background(c.surface).monarchOutline(backShape),
                        contentAlignment=Alignment.Center){
                        HunterApprovedIcon(HunterApprovedGlyph.BACK,Modifier.size(20.dp),c.text)
                    }
                }
                Heading(if(mode=="gym")"Modo gimnasio" else "Biblioteca de rutinas",Modifier.weight(1f),size=27)
            }
            Row(Modifier.widthIn(max=246.dp).fillMaxWidth().padding(bottom=6.dp),horizontalArrangement=Arrangement.spacedBy(8.dp)){
                RoutineChoice("Generar",tab=="generate",Modifier.weight(1f),short=true){tab="generate"}
                RoutineChoice("Buscar",tab=="search",Modifier.weight(1f),short=true){tab="search"}
            }
            LazyColumn(Modifier.weight(1f).fillMaxWidth().testTag("routineLibrary"),
                state=if(tab=="generate")generatedScroll else searchScroll,
                verticalArrangement=Arrangement.spacedBy(11.dp),
                contentPadding=PaddingValues(top=6.dp,bottom=maxOf(35.dp,HunterCompanionScrollClearance()))){
                if(tab=="generate"){
                    item(key="generator"){controls.content()}
                    item(key="generator-title"){Heading("Rutinas sugeridas",size=24)}
                    if(generated!=null){
                        items(generated,key={ "generated-${it.s("id")}" }){r->MonarchRoutineCard(ui,r,p)}
                    }
                }else{
                    item(key="search-filters"){
                        HPanel(padding=12,decor=false){
                            RoutineCompactSearch(query){query=it}
                            HText("Nivel",size=15,color=c.muted,bold=true)
                            RoutineChoices(routineLevels,n.toString()){n=it.toInt()}
                            Row(Modifier.fillMaxWidth(),horizontalArrangement=Arrangement.spacedBy(7.dp)){
                                HSelect("Categoría",category,routineCategories,Modifier.weight(1f)){category=it}
                                HSelect("Duración",duration,routineDurations,Modifier.weight(1f)){duration=it}
                            }
                            RoutineOutlinedSection {
                                Row(Modifier.fillMaxWidth(),horizontalArrangement=Arrangement.spacedBy(8.dp),
                                    verticalAlignment=Alignment.CenterVertically){
                                    Row(Modifier.weight(2f).heightIn(min=48.dp)
                                        .clickable(role=Role.Button){moreFilters=!moreFilters}
                                        .semantics{stateDescription=if(moreFilters)"Abierto" else "Cerrado"},
                                        verticalAlignment=Alignment.CenterVertically,
                                        horizontalArrangement=Arrangement.spacedBy(8.dp)){
                                        RoutineApprovedIcon("settings",Modifier.size(24.dp),if(moreFilters)c.accent else c.muted)
                                        HText("Más filtros",Modifier.weight(1f),size=15,bold=true)
                                        HText(if(moreFilters)"▴" else "▾",size=16,color=c.muted,bold=true)
                                    }
                                    Box(Modifier.height(24.dp).width(1.dp).background(c.line))
                                    RoutineTextAction("Limpiar",Modifier.weight(1f)){clearFilters()}
                                }
                            }
                            if(moreFilters){
                                HSelect("Impacto y potencia",impact,routineImpact){impact=it}
                                RoutineToggle("Solo rutinas aptas según restricciones de salud",safeOnly){safeOnly=it}
                            }
                        }
                    }
                    item(key="search-equipment"){
                        RoutineOutlinedSection {
                            Row(Modifier.fillMaxWidth().heightIn(min=44.dp)
                                .clickable(role=Role.Button){equipmentOpen=!equipmentOpen}
                                .semantics{contentDescription="Editar filtro de equipo"},
                                horizontalArrangement=Arrangement.spacedBy(6.dp),verticalAlignment=Alignment.CenterVertically){
                                HText("Equipo de hoy: "+(routineSearchEquipment(mode).firstOrNull{it.first==equipment}?.second?:"Todas"),
                                    Modifier.weight(1f),size=15,bold=true)
                                RoutineApprovedIcon("edit",Modifier.size(26.dp),c.accent)
                            }
                            if(equipmentOpen){
                                RoutineChoices(routineSearchEquipment(mode),equipment,columns=if(mode=="gym")2 else 3){equipment=it;equipmentOpen=false}
                            }
                        }
                    }
                    item(key="search-count"){HText("${list.size} rutinas encontradas",size=18,color=c.accent,bold=true)}
                    if(list.isEmpty())item(key="search-empty"){
                        HNotice("No hay resultados con los filtros seleccionados. Prueba otra duración, equipamiento o nivel.")
                    }
                    items(list,key={ "library-${it.s("id")}" }){r->MonarchRoutineCard(ui,r,p)}
                }
            }
        }
    }
}
private data class AutomaticRoutineUi(val resultsReady:Boolean,val content:@Composable ()->Unit)

@Composable
private fun automaticRoutineControls(ui:NativeUi,mode:String,active:Boolean): AutomaticRoutineUi {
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
    val strengthGroup=selected in strengthGroups
    val savedProfile=remember(revision){s.adjusted()}
    val savedWeights=remember(revision){NativeLoadReferences.declaredDumbbellWeights(savedProfile)}
    // A legacy profile may allow dumbbells but contain no actual weights. If
    // bodyweight training is available, offer an immediately usable starting
    // point rather than blocking automatic proposals on an undefined load.
    // Explicitly choosing dumbbells still requires the user's confirmed weights.
    var sessionGear by rememberSaveable(mode){mutableStateOf(if(mode=="gym")"gym"
        else if(savedProfile.b("dumbbellsAvailable",savedProfile.s("equipment")=="db") &&
            (savedWeights.isNotEmpty() || !savedProfile.b("bodyAvailable",true))) "db" else "body")}
    var weightsText by rememberSaveable(mode){mutableStateOf(savedWeights.joinToString(", "){if(it%1.0==0.0)it.toLong().toString() else it.toString()})}
    var weightsConfirmed by rememberSaveable(mode){mutableStateOf(savedWeights.isNotEmpty())}
    var weightsOpen by rememberSaveable(mode){mutableStateOf(false)}
    val enteredWeights=remember(weightsText){runCatching{parseDumbbellWeights(weightsText)}.getOrElse{emptyList()}}
    val allowedGymKeys=gymOptions.map{it.first}.toSet()
    var gymSelection by rememberSaveable(mode){mutableStateOf(savedProfile.a("gymEquipment23").strings()
        .filter{it in allowedGymKeys}.distinct().joinToString(","))}
    var gymConfirmed by rememberSaveable(mode){mutableStateOf(false)}
    var gymOpen by rememberSaveable(mode){mutableStateOf(true)}
    var gymDumbbells by rememberSaveable(mode){mutableStateOf(savedWeights.isNotEmpty() &&
        savedProfile.b("dumbbellsAvailable",savedProfile.s("equipment") in setOf("db","gym")))}
    val gymInventory=gymSelection.split(',').filter{it in allowedGymKeys}.distinct()
    val wantsWeights=sessionGear=="db" || mode=="gym"&&gymDumbbells
    val selectedWeights=if(wantsWeights&&weightsConfirmed)enteredWeights else emptyList()
    val equipmentReady=when{
        mode=="gym"->gymConfirmed&&gymInventory.isNotEmpty()&&(!wantsWeights||selectedWeights.isNotEmpty())
        sessionGear=="db"->selectedWeights.isNotEmpty()
        else->true
    }
    fun toggleGym(key:String){
        // Read delegated state at the moment of the click. A second tap can
        // occur before the lazy row recomposes with a new inventory snapshot.
        val current=gymSelection.split(',').filter{it in allowedGymKeys}.toMutableSet()
        val individualCardio=routineCardioGear-"cardio"
        if(key=="cardio"){
            if(key in current){current.remove("cardio");current.removeAll(individualCardio)}
            else {current.add("cardio");current.addAll(individualCardio)}
        }else{
            if(key in individualCardio&&"cardio" in current){
                current.addAll(individualCardio);current.remove("cardio")
            }
            if(!current.add(key))current.remove(key)
        }
        gymSelection=allowedGymKeys.filter{it in current}.joinToString(",")
        gymConfirmed=false
    }
    var noImpact by rememberSaveable(mode){mutableStateOf(false)}
    var cardioFormat by rememberSaveable(mode){mutableStateOf("")}
    var extras by rememberSaveable(mode){mutableStateOf(false)}
    var info by remember(mode){mutableStateOf("")}
    // Keep the effect outside LazyColumn. Scrolling past the controls must
    // neither cancel a request nor produce another set on the way back.
    val key=listOf(mode,date,revision,selected,level,duration,
        noImpact,sessionGear,equipmentReady,gymSelection,selectedWeights,cardioFormat.takeIf{selected=="cardio"})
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
            !equipmentReady -> info=if(mode=="gym") "Confirma qué equipo tienes hoy para preparar rutinas de gimnasio."
                else "Indica y confirma los pesos disponibles hoy."
            else -> {
                val p=sessionRoutineProfile(s.adjusted().copyJson(),mode,sessionGear,
                    gymEquipment=if(mode=="gym")gymInventory else emptyList(),dumbbellWeights=selectedWeights)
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
                val onlyBody=mode=="offline"&&sessionGear=="body"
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
                    recent:List<String> = recentlyShown,allowShortfall:Boolean=false,
                    proposalLimit:Int=6,onAccepted:((JSONObject)->Unit)?=null):List<JSONObject> = withContext(Dispatchers.Default) {
                    val generationContext=coroutineContext
                    s.planner.generateRoutineOptions(mode,category,requestedLevel,
                        requestedMinutes,seed,p,logs,avoidImpact=avoidImpact,onlyBody=onlyBody,
                        cardioIntervals=intervals,cardioContinuous=continuous,history=history,
                        requestedCount=candidateCount,learnedPace=learnedPace,learnedPriorities=learnedPriorities,
                        automaticStrengthCount=strengthGroup,recentCombinations=recent,
                        checkpoint={generationContext.ensureActive()},allowTimedShortfall=allowShortfall,
                        proposalLimit=proposalLimit,onAcceptedRoutine=onAccepted?.let{accept->
                            { row -> accept(stampRoutineSessionEquipment(row,p)) }
                        })
                        .map{stampRoutineSessionEquipment(it,p)}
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
                var provisional=emptyList<JSONObject>()
                try {
                    // A real validated starter is visible while the longer exact-duration
                    // search continues. Never invent a movement, time or dose.
                    if(strengthGroup&&allowedCounts.isNotEmpty()){
                        val accepted=java.util.concurrent.atomic.AtomicReference<JSONObject?>(null)
                        val preferred=allowedCounts.filter{it>=3}.ifEmpty{allowedCounts}
                        val timeBand=RoutineDurationPolicy.band(requestedMinutes)
                        fun validStarter(row:JSONObject):Boolean{
                            val nominal=row.i("coordinatedSeconds").toLong()
                            val estimated=maxOf(nominal,row.i("learnedEstimatedSeconds",row.i("coordinatedSeconds")).toLong())
                            val ids=row.a("items").objects().map{it.s("id")}
                            return ids.size in 1..10 && ids.distinct().size==ids.size &&
                                nominal>0 && estimated<=timeBand.last &&
                                (nominal in timeBand || row.b("coordinatedTimeLimitedByDose"))
                        }
                        val early=withTimeoutOrNull(10_000L){
                            for(size in preferred.take(2)){
                                coroutineContext.ensureActive()
                                val rows=generate(size,variation,recentlyShown,allowShortfall=true,proposalLimit=1,
                                    onAccepted={row->if(validStarter(row))accepted.compareAndSet(null,row)})
                                    .filter(::validStarter)
                                if(rows.isNotEmpty())return@withTimeoutOrNull rows
                            }
                            emptyList()
                        }.orEmpty()
                        coroutineContext.ensureActive()
                        provisional=early.ifEmpty{listOfNotNull(accepted.get())}.filter(::validStarter)
                        if(provisional.isNotEmpty()&&s.revision.intValue==requestedRevision){
                            ui.generated[mode]=provisional
                            completed=key
                            info=describe(provisional)
                            RoutineGenerationMemory.record(s.context,memoryScope,provisional.map(::generatedExerciseSignature))
                        }
                    }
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
                    }else if(result.isEmpty()&&provisional.isNotEmpty()){
                        // A trustworthy starter must not disappear just because no
                        // further exact-duration combination can be found.
                        completed=key
                        info=describe(provisional)
                    }else if(result.isEmpty()){
                        ui.generated[mode]=emptyList()
                        info=if(s.rules.gate(p).ok.not()) s.rules.gate(p).reason
                        else if(BodyMapRestrictions.hasSelection(p)) "No hay una combinación compatible con las zonas marcadas, la categoría y el material elegido. Puedes elegir otra categoría sin quitar las restricciones."
                        else if(intervals||continuous)
                            "No hay combinaciones compatibles para este formato, material y duración."
                        else "No se encontró una rutina compatible en el rango de $requestedMinutes min. Cambia el tiempo o revisa los filtros."
                    }else{
                        val seen=recentlyShown.toSet()
                        val band=RoutineDurationPolicy.band(requestedMinutes)
                        val exact=result.filter { row ->
                            !row.b("coordinatedTimeLimitedByDose") &&
                                row.i("coordinatedSeconds").toLong() in band &&
                                maxOf(row.i("coordinatedSeconds"),row.i("learnedEstimatedSeconds")).toLong()<=band.last
                        }
                        val chosen=exact.ifEmpty {
                            if(provisional.isEmpty())result else
                                (result+provisional).distinctBy(::generatedExerciseSignature)
                                    .sortedByDescending{it.i("coordinatedSeconds")}.take(6)
                        }
                        val ranked=chosen.sortedBy{generatedExerciseSignature(it) in seen}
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
                    info=if(provisional.isNotEmpty())describe(provisional)
                        else "Se agotó el tiempo de búsqueda con estos ajustes. Cambia la duración o revisa el equipo disponible."
                }catch(e:kotlinx.coroutines.CancellationException){
                    throw e
                }catch(e:Exception){
                    info=e.message?:"No fue posible generar la sesión."
                }
            }
        }

}
    return AutomaticRoutineUi(completed==key) {
        HPanel(padding=12,decor=false){
            Eyebrow("GENERADOR MONARCA  /  100 % LOCAL")
            Heading("Genera una rutina",size=26)
            Row(Modifier.fillMaxWidth(),horizontalArrangement=Arrangement.spacedBy(6.dp)){
                listOf("upper" to "Superior","lower" to "Inferior","core" to "Central").forEach{(id,label)->
                    RoutineChoice(label,selected==id,Modifier.weight(1f),icon="week_$id",large=true){
                        selected=id;info=""
                    }
                }
            }
            Row(Modifier.fillMaxWidth(),horizontalArrangement=Arrangement.spacedBy(7.dp)){
                RoutineChoice("Cardio",selected=="cardio",Modifier.weight(1f),"week_cardio",short=true){
                    selected="cardio";info=""
                }
                RoutineChoice("Movilidad",selected=="mobility",Modifier.weight(1f),"week_mobility",short=true){
                    selected="mobility";info=""
                }
            }
            HText("Nivel técnico",size=15,color=c.muted,bold=true)
            RoutineChoices(routineLevels,level){level=it;info=""}
            HText("Tiempo disponible",size=15,color=c.muted,bold=true)
            // Keep the approved compact strip without partially clipping a
            // time tile. Extra presets and a custom value remain available.
            val timeOptions=routineOrderedTimeOptions(duration.toIntOrNull())
            val mainTimes=timeOptions.take(4)
            val chooseTime:(Int)->Unit={minutes->
                duration=minutes.toString();info="";customTime=duration;customTimeOpen=false
            }
            val toggleCustomTime:()->Unit={customTime=duration;customTimeOpen=!customTimeOpen}
            val customModifier=Modifier.testTag("routine-custom-time")
                .semantics{contentDescription=if(customTimeOpen)"Ocultar tiempo personalizado" else "Personalizar tiempo"}
            BoxWithConstraints(Modifier.fillMaxWidth()){
                val availableWidth=maxWidth
                val fontScale=androidx.compose.ui.platform.LocalDensity.current.fontScale.coerceAtLeast(1f)
                val fullWidth=(39*timeOptions.size+80+3*(timeOptions.size+1)+1).dp*fontScale
                val primaryWidth=(39*mainTimes.size+80+3*(mainTimes.size+1)+1).dp*fontScale
                if(availableWidth>=fullWidth){
                    Row(Modifier.fillMaxWidth(),verticalAlignment=Alignment.CenterVertically,
                        horizontalArrangement=Arrangement.spacedBy(3.dp)){
                        timeOptions.forEach{minutes->
                            RoutineTimeChoice(minutes,duration==minutes.toString(),Modifier.weight(1f)){chooseTime(minutes)}
                        }
                        Box(Modifier.height(26.dp).width(1.dp).background(c.line))
                        RoutineTextAction(if(customTimeOpen)"Ocultar" else "Personalizar",
                            customModifier.width((80*fontScale).dp),maxLines=1,onClick=toggleCustomTime)
                    }
                }else{
                    Column(Modifier.fillMaxWidth(),verticalArrangement=Arrangement.spacedBy(4.dp)){
                        if(availableWidth>=primaryWidth){
                            Row(Modifier.fillMaxWidth(),verticalAlignment=Alignment.CenterVertically,
                                horizontalArrangement=Arrangement.spacedBy(3.dp)){
                                mainTimes.forEach{minutes->
                                    RoutineTimeChoice(minutes,duration==minutes.toString(),Modifier.weight(1f)){chooseTime(minutes)}
                                }
                                Box(Modifier.height(26.dp).width(1.dp).background(c.line))
                                RoutineTextAction(if(customTimeOpen)"Ocultar" else "Personalizar",
                                    customModifier.width((80*fontScale).dp),maxLines=1,onClick=toggleCustomTime)
                            }
                            val extraTimes=timeOptions.filter{it !in mainTimes}
                            if(extraTimes.isNotEmpty()) Row(Modifier.fillMaxWidth(),
                                horizontalArrangement=Arrangement.spacedBy(6.dp)){
                                extraTimes.forEach{minutes->
                                    RoutineTimeChoice(minutes,duration==minutes.toString(),
                                        Modifier.widthIn(min=(48*fontScale).dp)){chooseTime(minutes)}
                                }
                            }
                        }else{
                            val columns=(availableWidth.value/(52*fontScale)).toInt().coerceIn(1,4)
                            timeOptions.chunked(columns).forEach{row->
                                Row(Modifier.fillMaxWidth(),horizontalArrangement=Arrangement.spacedBy(4.dp)){
                                    row.forEach{minutes->
                                        RoutineTimeChoice(minutes,duration==minutes.toString(),Modifier.weight(1f)){chooseTime(minutes)}
                                    }
                                    repeat(columns-row.size){Spacer(Modifier.weight(1f))}
                                }
                            }
                            RoutineTextAction(if(customTimeOpen)"Ocultar" else "Personalizar",
                                customModifier.fillMaxWidth(),onClick=toggleCustomTime)
                        }
                    }
                }
            }
            if(customTimeOpen){
                HInput(customTime,{customTime=it.filter(Char::isDigit).take(2)},"Minutos (10 a 60)",number=true)
                val valid=customTime.toIntOrNull()?.let{it in RoutineDurationPolicy.supported}==true
                HButton("Aplicar tiempo",Modifier.fillMaxWidth(),enabled=valid){
                    duration=customTime.toInt().toString();customTimeOpen=false;info=""
                }
            }
            HText("Equipo de hoy",size=15,color=c.muted,bold=true)
            if(mode=="offline"){
                Row(Modifier.fillMaxWidth(),horizontalArrangement=Arrangement.spacedBy(7.dp)){
                    RoutineChoice("Sin equipo",sessionGear=="body",Modifier.weight(1f),mark=true,short=true){
                        sessionGear="body";weightsOpen=false;info=""
                    }
                    RoutineChoice("Mancuernas",sessionGear=="db",Modifier.weight(1f),"dumbbell",mark=true,short=true){
                        sessionGear="db";weightsOpen=!weightsConfirmed;info=""
                    }
                }
                if(sessionGear=="db"){
                    if(weightsConfirmed&&!weightsOpen){
                        Row(Modifier.fillMaxWidth(),verticalAlignment=Alignment.CenterVertically){
                            HText("Pesos: ${selectedWeights.joinToString(", ")} kg por mancuerna",Modifier.weight(1f),size=13,color=c.muted)
                            HButton("Editar"){weightsOpen=true}
                        }
                    }else{
                        HInput(weightsText,{weightsText=it;weightsConfirmed=false},"Pesos disponibles (kg por mancuerna)")
                        HText("Separa cada peso con una coma; por ejemplo: 3, 5, 8.",size=12,color=c.muted)
                        HButton("Confirmar pesos",Modifier.fillMaxWidth(),enabled=enteredWeights.isNotEmpty()){
                            weightsConfirmed=true;weightsOpen=false;info=""
                        }
                    }
                }
            }else{
                RoutineOutlinedSection {
                    RoutineExpandableHeader(if(gymConfirmed)"Equipo confirmado · ${gymInventory.size} opciones"
                        else "Selecciona el equipo disponible",gymOpen,"dumbbell"){gymOpen=!gymOpen}
                    if(!gymOpen&&!gymConfirmed){
                        HText("Equipo pendiente de confirmar · ${gymInventory.size} opciones. Ábrelo para confirmar.",size=12,color=c.muted)
                    }
                    if(gymOpen){
                        HText("Fuerza",size=14,color=c.accent,bold=true)
                        RoutineGymChecks(gymOptions.filter{it.first !in routineCardioGear},
                            checked={it in gymInventory},onToggle=::toggleGym)
                        HText("Cardio",size=14,color=c.accent,bold=true)
                        RoutineGymChecks(gymOptions.filter{it.first in routineCardioGear},
                            checked={id->id in gymInventory || id!="cardio"&&"cardio" in gymInventory},
                            onToggle=::toggleGym)
                        RoutineToggle("También tengo mancuernas",gymDumbbells){
                            gymDumbbells=it;gymConfirmed=false
                        }
                        if(gymDumbbells){
                            HInput(weightsText,{weightsText=it;weightsConfirmed=false;gymConfirmed=false},
                                "Pesos disponibles (kg por mancuerna)")
                            HText("Separa los pesos con comas.",size=12,color=c.muted)
                        }
                        HButton("Confirmar equipo de hoy",Modifier.fillMaxWidth(),primary=true,
                            enabled=gymInventory.isNotEmpty()&&(!gymDumbbells||enteredWeights.isNotEmpty())){
                            if(gymDumbbells)weightsConfirmed=true
                            gymConfirmed=true;gymOpen=false;info=""
                        }
                    }
                }
            }
            RoutineOutlinedSection {
                RoutineExpandableHeader("Ajustes extra",extras,"settings"){extras=!extras}
                if(extras){
                    HunterWindowHeaderDivider()
                    if(selected=="cardio"){
                        val formats=listOf("" to "General","intervals" to "Por intervalos")
                        HSelect("Formato de cardio",cardioFormat,
                            if(mode=="offline")formats+("continuous" to "Carrera continua")else formats){cardioFormat=it}
                        if(cardioFormat=="intervals")HText("Alterna esfuerzo y recuperación. Elige un ritmo que puedas repetir.",
                            size=13,color=c.muted)
                        if(cardioFormat=="continuous")HText("Mantén un ritmo conversacional después del calentamiento.",
                            size=13,color=c.muted)
                    }
                    RoutineToggle("Sin saltos ni potencia",noImpact){noImpact=it}
                    // Sin equipo is already a direct equipment choice above.
                }
            }
            Row(verticalAlignment=Alignment.CenterVertically,horizontalArrangement=Arrangement.spacedBy(6.dp)){
                RoutineApprovedIcon("shield",Modifier.size(24.dp),c.accent)
                HText("Adaptada a tu perfil",
                    Modifier.semantics{contentDescription="Adaptada a tu perfil. Se respetan tus restricciones de salud."},
                    size=14,color=c.accent,bold=true)
            }
            // Loading, invalid equipment and genuine empty/error cases retain
            // their explanation; avoid repeating a success count over result cards.
            if(info.isNotBlank()&&ui.generated[mode].isNullOrEmpty())HText(info,size=13,color=c.muted)
        }
    }
}
private fun routineEquipmentLabel(s:NativeStore,r:JSONObject):String {
    val exercises=r.a("items").objects().mapNotNull{s.catalog.byId[it.s("id")]}
    val keys=exercises.flatMap{it.equipmentKeys}.toSet()
    if(keys.isEmpty()&&exercises.none{it.gym||it.equipment!="body"})return "Sin equipo"
    if(keys==setOf("db") || keys.isEmpty()&&exercises.any{it.equipment=="db"})return "Mancuernas"
    val meaningful=keys.filter{it!="gym"||keys.size==1}
    return meaningful.map(s.catalog::equipmentLabel).distinct().joinToString(" · ")
        .ifBlank{if(exercises.any{it.gym})"Gimnasio" else "Equipo requerido"}
}

@Composable
private fun RoutineRewardButton(xp:Int,modifier:Modifier=Modifier,onClick:()->Unit){
    val c=LocalHunter.current
    val shape=remember{GenericShape{size,_->
        val cut=minOf(size.height*.22f,size.width*.06f)
        moveTo(cut,0f);lineTo(size.width-cut,0f);lineTo(size.width,cut)
        lineTo(size.width,size.height-cut);lineTo(size.width-cut,size.height)
        lineTo(cut,size.height);lineTo(0f,size.height-cut);lineTo(0f,cut);close()
    }}
    Box(modifier.fillMaxWidth().heightIn(min=58.dp).clip(shape)
        .background(Brush.horizontalGradient(listOf(c.accent.copy(alpha=.19f),c.surface,c.accent.copy(alpha=.24f))))
        .clickable(role=Role.Button,onClick=onClick)
        .semantics(mergeDescendants=true){contentDescription="Ver secuencia. Completa esta rutina y gana $xp XP."},
        contentAlignment=Alignment.Center){
        Row(Modifier.fillMaxWidth().padding(10.dp),verticalAlignment=Alignment.CenterVertically,
            horizontalArrangement=Arrangement.spacedBy(7.dp)){
            RoutineApprovedIcon("crystal",Modifier.size(34.dp))
            HText("Completa esta rutina y gana",Modifier.weight(1f),size=13,bold=true)
            HText("+$xp XP",size=19,color=c.accent,bold=true)
            RoutineForwardAffordance(Modifier.size(20.dp),c.accent)
        }
        AssetImage("ui46/routine-reward-frame.webp",Modifier.matchParentSize(),
            scale=ContentScale.FillBounds,filterQuality=FilterQuality.High)
    }
}

@Composable
fun MonarchRoutineCard(ui:NativeUi,r:JSONObject,p:JSONObject){
    val s=ui.store
    val c=LocalHunter.current
    val revision=s.revision.intValue
    val reasons=remember(r,revision,p){routineReasons(s,r,p)}
    val valid=reasons.isEmpty()
    val rows=r.a("items").objects()
    val minutes=remember(r,p){routineDisplayMinutes(s,r,p)}
    val learnedMinutes=remember(r){routineLearnedMinutes(r)}
    val equipment=remember(r){routineEquipmentLabel(s,r)}
    val reward=remember(r,revision){optionalRoutineRewardPreview(s,r)}?.takeIf{valid&&it>0}
    val tag=r.s("focus3845")
    val tint=routineGroupColors[tag]?:when(r.s("category")){
        "Cardio"->routineGroupColors.getValue("cardio")
        "Movilidad"->routineGroupColors.getValue("mobility")
        else->c.accent
    }
    HPanel(padding=13,decor=false){
        Row(Modifier.fillMaxWidth(),horizontalArrangement=Arrangement.spacedBy(6.dp),
            verticalAlignment=Alignment.CenterVertically){
            HText(r.s("category","RUTINA").uppercase(),Modifier.weight(1f),size=12,color=tint,bold=true)
            HText(if(valid)"✓ $equipment" else "REVISAR SALUD",Modifier.weight(2f),
                size=12,color=if(valid){if(c.isLight)Color(0xFF047857) else Color(0xFF35D6A2)} else routineGroupColors.getValue("lower"),bold=true,
                maxLines=2,textAlign=androidx.compose.ui.text.style.TextAlign.End)
        }
        Heading(r.s("name","Secuencia de entrenamiento"),size=20)
        Row(Modifier.fillMaxWidth(),verticalAlignment=Alignment.CenterVertically,
            horizontalArrangement=Arrangement.spacedBy(8.dp)){
            listOf("clock" to "$minutes min","dumbbell" to "${rows.size} ejercicios",
                "series" to "${rows.sumOf{it.i("sets")}} series").forEach{(icon,label)->
                Row(Modifier.weight(1f),verticalAlignment=Alignment.CenterVertically,
                    horizontalArrangement=Arrangement.spacedBy(4.dp)){
                    RoutineApprovedIcon(icon,Modifier.size(17.dp),c.muted)
                    HText(label,modifier=if(icon=="clock")Modifier.testTag("routine-result-minutes-${r.s("id")}") else Modifier,
                        size=13,color=c.muted,bold=true,maxLines=2)
                }
            }
        }
        if(learnedMinutes>minutes)HText("Según tu ritmo: ≈ $learnedMinutes min",size=12,color=c.muted)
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
            if (budget>0 && maxOf(minutes,learnedMinutes)>budget)
                HText("El tiempo real o estimado por tu ritmo supera el elegido. Genera otra para ajustarla a ese límite.",
                    size=13,color=c.muted)
        }
        HunterWindowHeaderDivider()
        rows.take(3).forEachIndexed{index,row->
            val e=s.catalog.byId[row.s("id")]
            Row(verticalAlignment=Alignment.CenterVertically,horizontalArrangement=Arrangement.spacedBy(7.dp)){
                Box(Modifier.size(25.dp).clip(RoundedCornerShape(6.dp)).background(c.selected),contentAlignment=Alignment.Center){
                    HText((index+1).toString(),size=13,color=c.accent,bold=true)
                }
                HText(e?.name?:row.s("id"),Modifier.weight(1f),size=14,maxLines=2)
            }
        }
        if(rows.size>3)HText("Y ${rows.size-3} ejercicios más en la secuencia",size=12,color=c.muted)
        if(!valid){
            HText("No disponible para entrenar: "+reasons.take(2).joinToString("; "),
                size=13,color=c.muted)
        }
        val open={ui.open("routine",obj("id" to r.s("id")))}
        val entry=Modifier.fillMaxWidth().testTag("routine-result-open-${r.s("id")}")
        if(reward!=null)RoutineRewardButton(reward,entry,open)
        else HButton("Ver secuencia",entry){open()}
    }
}
