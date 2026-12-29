package com.huntersystem.app

import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.shape.CutCornerShape
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.window.DialogProperties
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.*
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.*
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.imageResource
import androidx.compose.ui.semantics.testTagsAsResourceId
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.*
import kotlinx.coroutines.*
import com.huntersystem.app.planning.CategoryMapper
import org.json.JSONObject
import org.json.JSONArray
import java.time.*
import java.time.format.DateTimeFormatter
import java.util.Locale
import kotlin.math.*

data class Overlay(val type:String,val data:JSONObject=JSONObject())
class NativeUi(val store:NativeStore,automaticTutorial:Boolean=false,resumeFirstProfile:Boolean=false){
 internal val hadProfileAtLaunch=store.profile!=null
 internal val tutorial=HunterTutorialController(store.context,automaticTutorial&&(!hadProfileAtLaunch||resumeFirstProfile))
 var tab by mutableStateOf("home")
 var profileEditorOpen by mutableStateOf(store.profile==null)
 var top by mutableStateOf("home")
 var library by mutableStateOf("")
 val stack=mutableStateListOf<Overlay>()
 val generated=mutableStateMapOf<String,List<JSONObject>>()
 internal val optionalGuideCursors=mutableMapOf<String,JSONObject>()
 internal var checkpointVisibleGuide:(()->Unit)?=null
 var serial=0
 var pendingAvatar by mutableStateOf<String?>(null)
 var message:(String)->Unit={}
 var export:()->Unit={}
 var import:()->Unit={}
 var chooseAvatar:()->Unit={}
 var openUrl:(String)->Unit={}
 var requestNotifications:()->Unit={}
 fun openProfile(){
  profileEditorOpen=true
  library=""
  stack.clear()
 }
 fun closeProfile(){
  if(store.profile==null)return // El usuario debe completar la creación inicial.
  profileEditorOpen=false
  tab="home"
  top="home"
  library=""
  pendingAvatar=null
  stack.clear()
 }
 fun profileSaved(){
  check(store.profile!=null){"Guarda tu perfil antes de entrar al Panel"}
  closeProfile()
  tutorial.profileCompleted()
 }
 internal fun startPendingTutorial(){
  if(tutorial.startPending())showTutorialStep()
 }
 internal fun restoreTutorial(flow:String,index:Int){
  if(store.readError!=null)return
  if(flow==HunterTutorialFlow.MAIN.key){
   if(store.profile!=null&&tutorial.restore(flow,index))showTutorialStep()
  }else if(tutorial.permitFirstUse&&!hadProfileAtLaunch&&profileEditorOpen){
   tutorial.restore(flow,index)
  }
 }
 internal fun replayTutorial(){
  if(store.profile==null||store.readError!=null)return
  tutorial.replay()
  showTutorialStep()
 }
 internal fun nextTutorialStep(){
  if(!tutorial.active)return
  val main=tutorial.flow==HunterTutorialFlow.MAIN
  if(tutorial.next()){if(main)showTutorialStep()} else if(main)go("home")
 }
 internal fun previousTutorialStep(){
  if(tutorial.previous()&&tutorial.flow==HunterTutorialFlow.MAIN)showTutorialStep()
 }
 internal fun tutorialWindowExpected(type:String):Boolean =
  tutorial.active && tutorial.step?.window==type && stack.size==1 && stack.lastOrNull()?.type==type
 internal fun stopTutorial(){
  val guidedWindow=stack.lastOrNull()?.type?.let(::tutorialWindowExpected)==true
  tutorial.skip()
  if(guidedWindow)stack.clear()
 }
 private fun showTutorialStep(){
  val step=tutorial.step?:return
  if(step.route=="profile"){
   if(!profileEditorOpen)openProfile()
  }else{
   val expected=step.window
   val correctStack=if(expected==null)stack.isEmpty() else stack.size==1&&stack.last().type==expected
   if(profileEditorOpen||tab!=step.route||library!=step.library||!correctStack){
    go(step.route)
    library=step.library
    if(expected!=null)open(expected)
   }
  }
 }
 fun go(t:String){
  if(t=="profile" || store.profile==null){
   openProfile()
   return
  }
  profileEditorOpen=false
  tab=t
  library=""
  stack.clear()
 }
 // La antigua ventana de rangos ya no está disponible.
 fun open(type:String,data:JSONObject=JSONObject()){
  if(type=="evolution")return
  stack+=Overlay(type,data)
 }
 fun back(){
  when{
   stack.isNotEmpty()->stack.removeAt(stack.lastIndex)
   profileEditorOpen->closeProfile()
   library.isNotBlank()->library=""
   tab!="home"->tab="home"
  }
 }
 fun attempt(block:()->Unit){
  try{block()}catch(e:Exception){message(e.message?:"No se pudo completar la acción")}
 }
 fun routine(id:String)=generated.values.flatten().firstOrNull{it.s("id")==id}
  ?:store.state.a("customRoutines").objects().firstOrNull{it.s("id")==id}
  ?:store.catalog.routines.firstOrNull{it.s("id")==id}
}

/** Perfil separado del host de navegación, visible tras el splash solo si falta. */
internal fun mustShowStandaloneProfile(profileExists:Boolean,editorRequested:Boolean,readError:Boolean):Boolean =
 !readError && (!profileExists || editorRequested)

fun rankKey(level:Int)=listOf("E","D","C","B","A","S")[((level-1)/5).coerceIn(0,5)]
private val SolarHeaderTypeface = FontFamily(Font(R.font.solar_leveling_v10))

@Composable fun Header(ui:NativeUi){
 val s=ui.store
 // The header only needs XP; the full history totals belong to Panel/Progress.
 val revision=s.revision.intValue
 val rank=remember(s,revision){RankXp.rank(s.hunterXp())}
 Row(Modifier.fillMaxWidth().padding(bottom=12.dp),
     verticalAlignment=Alignment.CenterVertically,
     horizontalArrangement=Arrangement.spacedBy(8.dp)){
  Image(
    painter = painterResource(R.drawable.launcher_sello_ascenso),
    contentDescription = null,
    modifier = Modifier.size(32.dp).clip(RoundedCornerShape(8.dp)),
  )
  BoxWithConstraints(Modifier.weight(1f), contentAlignment = Alignment.CenterStart) {
    // The wordmark with its final swash measures 7.51 em; allow space for Android shaping.
    val scale = LocalDensity.current.fontScale
    val em = (maxWidth.value / (8f * scale)).coerceIn(10f, 26f)
    Text(
      text = "Hunter System",
      modifier = Modifier.semantics { heading() },
      fontFamily = SolarHeaderTypeface,
      fontSize = em.sp,
      style = LocalTextStyle.current.copy(fontFeatureSettings = "'calt' 1"),
      lineHeight = (em * 1.3f).sp,
      letterSpacing = 0.sp,
      color = LocalHunter.current.text,
      maxLines = 1,
      softWrap = false,
      overflow = TextOverflow.Ellipsis,
    )
  }
  val colors = LocalHunter.current
  Text(
    text = buildAnnotatedString {
      withStyle(SpanStyle(
        fontFamily = FitnessSans, fontSize = 12.sp, fontWeight = FontWeight.Bold,
        color = colors.muted, letterSpacing = 0.25.sp,
      )) { append("Rango ") }
      withStyle(SpanStyle(
        fontFamily = SolarHeaderTypeface, fontSize = 24.sp,
        color = colors.text,
      )) { append(rank) }
    },
    maxLines = 1,
    softWrap = false,
  )
  Avatar(s.state.s("avatar"),s.profile?.s("name")?:"C",
    Modifier.size(36.dp).then(if(ui.tab=="home")Modifier.hunterTutorialAnchor("profile-entry") else Modifier)
    .clickable{ui.go("profile")}.semantics{
      contentDescription="Abrir perfil"
    })
 }
}
@Composable fun SceneColumn(ui:NativeUi,showHeader:Boolean=true,spacing:Int?=null,content:@Composable ColumnScope.()->Unit){
 val scroll=rememberSaveable(ui.tab,ui.library,saver=ScrollState.Saver){ScrollState(0)}
 val horizontal=LocalHunterLandscape.current
 Box(Modifier.fillMaxSize(),contentAlignment=Alignment.TopCenter){
  Column(Modifier.widthIn(max=if(horizontal)1180.dp else 960.dp).fillMaxWidth().fillMaxHeight()
    .verticalScroll(scroll).padding(horizontal=18.dp,vertical=if(horizontal)12.dp else 20.dp),
    verticalArrangement=Arrangement.spacedBy((spacing?:if(horizontal)14 else 20).dp)){
    if(showHeader)Header(ui)
    content()
    Spacer(Modifier.height(25.dp))
  }
 }
}
internal inline fun <T> hunterPanelTrace(section:String,body:()->T):T {
 android.os.Trace.beginSection(section)
 return try { body() } finally { android.os.Trace.endSection() }
}

@Composable
fun HomeScreen(ui:NativeUi) {
 val stats=hunterPanelTrace("Hunter.Panel.Stats"){ui.store.stats()}
 SceneColumn(ui) {
  MonarchDashboardWelcome(ui)
  MonarchSpecialMissionsPanel(ui)
  MonarchHero(ui,stats)
  MonarchDashboardMission(ui)
  MonarchHomeProgressStrip(ui)
  MonarchDashboardCompanion(ui)
  MonarchDashboardGoals(ui)
  // The full-size companion floats over the scene; keep the last dashboard
  // card fully scrollable above it without reserving a fixed strip.
  Spacer(Modifier.height(HunterCompanionScrollClearance()))
 }
}
@Composable fun Hero(ui:NativeUi,stats:JSONObject){val s=ui.store;val p=s.profile?:JSONObject();val c=LocalHunter.current;val rank=RankXp.rank(stats.i("xp")).lowercase();val appearance=s.state.o("appearance33");var collection=appearance.s("collection","hunter");if(collection=="alternate")collection=listOf("hunter","reader","regressor")[(LocalDate.now().toEpochDay()%3).toInt()];val char=if(collection=="hunter")"hunter-"+if(p.s("gender")=="female")"female" else "male" else collection;val path="${char}-$rank.webp";val art=remember(path){if(runCatching{s.context.assets.open("ui34/$path").close()}.isSuccess)"ui34/$path" else "ui33/$path"};val scene=when(appearance.s("scene","auto")){"sanctuary"->0;"journey"->1;else->((LocalDate.now().toEpochDay()-LocalDate.of(2026,1,1).toEpochDay())%2).toInt()}
 Box(Modifier.fillMaxWidth().height(420.dp)){Box(Modifier.fillMaxWidth().height(350.dp).align(Alignment.BottomCenter).clip(RoundedCornerShape(9.dp)).monarchOutline(RoundedCornerShape(9.dp))){AssetImage("ui33/scene-$rank-$scene.webp",Modifier.fillMaxSize(),ContentScale.Crop);Box(Modifier.fillMaxSize().background(Brush.horizontalGradient(listOf(c.input,c.input.copy(alpha=.85f),c.input.copy(alpha=.25f)))))};AssetImage(art,Modifier.align(Alignment.TopEnd).offset(x=3.dp).fillMaxWidth(.58f).fillMaxHeight(),ContentScale.Crop,alignment=Alignment.TopCenter)
 Column(Modifier.align(Alignment.BottomStart).fillMaxWidth().height(350.dp).padding(22.dp),verticalArrangement=Arrangement.spacedBy(12.dp)){Row(Modifier.fillMaxWidth(),horizontalArrangement=Arrangement.SpaceBetween){Eyebrow("SISTEMA EN LÍNEA");Eyebrow("RANGO ${rank.uppercase()}")};HText("${p.s("name","Cazador")} · ${s.catalog.editorial.o("goalPlans").o(p.s("finalTarget","general")).s("name","Tu siguiente nivel")}",Modifier.fillMaxWidth(.64f),size=14);Heading("SUPERA\nTUS LÍMITES.",size=46);HText("Una misión a la vez. Tu próximo nivel empieza hoy.",Modifier.fillMaxWidth(.60f),size=16,color=c.muted);Spacer(Modifier.weight(1f));Column(Modifier.fillMaxWidth(.65f),verticalArrangement=Arrangement.spacedBy(5.dp)){HText("NIVEL ${stats.i("level",1).toString().padStart(2,'0')}",bold=true,size=16);HText("RANGO ${rank.uppercase()} · ${s.catalog.design.a("ranks").objects().firstOrNull{it.s("key")==rank.uppercase()}?.s("name")?.uppercase()}",size=12);HProgress((stats.i("xp")%300)/300f);HText("${stats.i("xp")%300} / 300 XP",size=13,color=c.muted)}}
}}
@Composable fun AcademyTile(ui:NativeUi){HPanel(onClick={ui.open("academy")}){Eyebrow("EL CONOCIMIENTO TAMBIÉN SUBE DE NIVEL");Heading("Explorar la academia ↗",size=28);HText("Técnica, descanso y preparación en casa",size=16,color=LocalHunter.current.muted)}}
/** Native Hunter frame shared by the goals summary and its single list. */
@Composable internal fun PersonalGoalsPanel(
 modifier:Modifier=Modifier,
 content:@Composable ColumnScope.()->Unit
){
 val c=LocalHunter.current
 val shape=CutCornerShape(11.dp)
 Column(modifier.fillMaxWidth().clip(shape)
  .background(Brush.verticalGradient(listOf(c.panel,c.bg)))
  .border(1.5.dp,c.outlineAccent.copy(alpha=.90f),shape)
  .padding(4.dp)
  .border(1.dp,c.outlineAccent.copy(alpha=.45f),CutCornerShape(8.dp))
  .padding(13.dp),verticalArrangement=Arrangement.spacedBy(12.dp),content=content)
}
/** Resolution-independent shield and target for the one aggregate card.
 * No decorative icons appear on individual objectives. */
@Composable private fun PersonalGoalsShield(modifier:Modifier=Modifier){
 val c=LocalHunter.current
 Canvas(modifier){
  val u=size.minDimension/80f
  fun p(x:Float,y:Float)=Offset(x*u,y*u)
  val center=p(40f,37f)
  val shield=Path().apply{
   moveTo(40f*u,6f*u);lineTo(68f*u,18f*u);lineTo(68f*u,40f*u)
   quadraticBezierTo(68f*u,59f*u,40f*u,75f*u)
   quadraticBezierTo(12f*u,59f*u,12f*u,40f*u)
   lineTo(12f*u,18f*u);close()
  }
  drawPath(shield,c.accent.copy(alpha=.09f))
  drawPath(shield,c.outlineAccent,style=Stroke(2.7f*u,cap=StrokeCap.Round,join=StrokeJoin.Round))
  drawCircle(c.accent,radius=17f*u,center=center,style=Stroke(2.6f*u))
  drawCircle(c.accent,radius=10f*u,center=center,style=Stroke(2.6f*u))
  drawCircle(c.accent,radius=3.3f*u,center=center)
  drawLine(c.accent,center,p(61f,16f),strokeWidth=3.4f*u,cap=StrokeCap.Round)
  drawPath(Path().apply{
   moveTo(61f*u,16f*u);lineTo(55f*u,17f*u);lineTo(59f*u,11f*u)
   lineTo(65f*u,9f*u);lineTo(64f*u,15f*u);lineTo(68f*u,17f*u)
   lineTo(62f*u,20f*u);close()
  },c.accent)
 }
}
/** The dashboard entry opens a single list and a real, compact aggregate. */
@Composable fun ObjectivesScreen(ui:NativeUi){
 val s=ui.store
 s.revision.intValue
 val c=LocalHunter.current
 val goals=s.state.a("goals").objects()
 val date=today()
 val done=goals.count{date in it.a("dates").strings()}
 val progress=if(goals.isEmpty())0f else done.toFloat()/goals.size
 SceneColumn(ui){
  MonarchSectionHeading("OBJETIVOS PERSONALES","Mis metas")
  Box(Modifier.fillMaxWidth(),contentAlignment=Alignment.Center){
   Column(Modifier.widthIn(max=760.dp).fillMaxWidth(),verticalArrangement=Arrangement.spacedBy(14.dp)){
    PersonalGoalsPanel(Modifier.testTag("personal-goal-summary")){
     Row(Modifier.fillMaxWidth(),verticalAlignment=Alignment.CenterVertically,
      horizontalArrangement=Arrangement.spacedBy(13.dp)){
      PersonalGoalsShield(Modifier.size(72.dp).testTag("personal-goal-shield"))
      Spacer(Modifier.width(1.dp).height(60.dp).background(c.outlineAccent.copy(alpha=.45f)))
      Column(Modifier.weight(1f),verticalArrangement=Arrangement.spacedBy(7.dp)){
       HText("$done de ${goals.size} metas logradas",size=19,bold=true)
       HProgress(progress,Modifier.testTag("personal-goal-progress"))
       HText("Hoy",size=12,color=c.muted)
      }
     }
    }
    PersonalGoalsPanel(Modifier.testTag("personal-goals-list")){
     Heading("Tus objetivos",size=25)
     if(goals.isEmpty()){
      HText("Crea una meta y márcala cuando la hayas terminado.",size=16,color=c.muted)
     }else{
      goals.forEach{goal->
       key(goal.s("id")){
        HunterWindowHeaderDivider()
        PersonalGoalRow(ui,goal,date)
       }
      }
      HunterWindowHeaderDivider()
     }
     HButton("+ Añadir objetivo",Modifier.fillMaxWidth().testTag("personal-goal-add"),primary=true){ui.open("goal-edit")}
    }
   }
  }
  Spacer(Modifier.height(HunterCompanionScrollClearance()))
 }
}
@Composable private fun PersonalGoalRow(ui:NativeUi,goal:JSONObject,date:String){
 val c=LocalHunter.current
 val id=goal.s("id")
 val title=goal.s("title",goal.s("text"))
 val checked=date in goal.a("dates").strings()
 Row(Modifier.fillMaxWidth().testTag("personal-goal:$id").padding(vertical=4.dp),
     verticalAlignment=Alignment.CenterVertically,horizontalArrangement=Arrangement.spacedBy(6.dp)){
  Column(Modifier.weight(1f),verticalArrangement=Arrangement.spacedBy(3.dp)){
   HText(title,size=17,bold=true)
   HText(goalTimingLabel(goal),size=13,color=c.muted)
  }
  // Functional controls stay separately tappable; no per-goal decorative icon.
  val editShape=RoundedCornerShape(7.dp)
  Box(Modifier.size(48.dp).clip(editShape)
   .clickable(role=Role.Button){ui.open("goal-edit",goal)}
   .semantics{contentDescription="Editar objetivo: $title"}.testTag("personal-goal-edit:$id"),
    contentAlignment=Alignment.Center){
   HunterPngIcon("edit",Modifier.size(21.dp))
  }
  Box(Modifier.size(48.dp).toggleable(value=checked,role=Role.Checkbox,onValueChange={
   ui.attempt{ui.store.toggleGoal(id,date)}
  }).semantics{
   contentDescription="Completado hoy: $title"
  }.testTag("personal-goal-check:$id"),contentAlignment=Alignment.Center){
   val shape=RoundedCornerShape(5.dp)
   Box(Modifier.size(23.dp).clip(shape).background(if(checked)c.accent else c.input)
    .monarchOutline(shape,active=checked),contentAlignment=Alignment.Center){
    if(checked)HText("✓",size=18,color=c.onAccent,bold=true)
   }
  }
 }
}
@Composable fun TrainingMode(ui:NativeUi){val p=ui.store.profile?:return;Chips(listOf("challenges" to "Desafíos diarios","routines" to "Rutinas completas"),p.s("trainingMode","challenges")){mode->ui.attempt{ui.store.saveProfile(p.copyJson().put("trainingMode",mode))}}}
/** Fachada histórica para navegación; implementación Fase 05 en MonarchMissionsV42.kt. */
@Composable fun PlanScreen(ui:NativeUi) { MonarchMissionsScreen(ui) }
@Composable fun MissionContent(ui:NativeUi,date:String) {
    MonarchMissionContent(ui,date,notificationStyle=true)
}
/** Entrada de navegación al Centro de rutinas. */
@Composable fun RoutinesScreen(ui:NativeUi){MonarchRoutinesScreen(ui)}
@Composable
@OptIn(ExperimentalComposeUiApi::class)
fun ExercisesScreen(ui: NativeUi) {
    val store = ui.store
    var query by remember { mutableStateOf("") }
    var focus by rememberSaveable { mutableStateOf(CatalogFocus.ALL) }
    var category by remember { mutableStateOf("") }
    var group by remember { mutableStateOf("") }
    var difficulty by remember { mutableStateOf("") }
    var gear by remember { mutableStateOf("") }
    var restricted by remember { mutableStateOf(false) }
    val levels = listOf("Inicial", "Intermedio", "Avanzado")
    fun categoryCode(exercise: Exercise): String =
        (store.catalog.classification(exercise.id)?.category
            ?: CategoryMapper.normalize(exercise.type)
            ?: CategoryMapper.normalize(exercise.category))?.code.orEmpty()
    val families = remember(focus, category, store.catalog) {
        store.catalog.activeExercises.mapNotNull { exercise ->
            store.catalog.classification(exercise.id)?.takeIf { focus.includes(exercise, it.category) }
        }
            .filter { category.isBlank() || it.category.code == category }
            .map { it.family }.distinct().sorted()
    }
    val all = "" to "Todos"
    var showFilters by rememberSaveable { mutableStateOf(false) }
    val sections = remember(query, focus, category, group, difficulty, gear,
        restricted, store.revision.intValue) {
        val term = normalize(query)
        val profile = if (restricted && store.profile != null) store.adjusted() else null
        store.catalog.activeExercises.filter { exercise ->
            val classification = store.catalog.classification(exercise.id)
            focus.includes(exercise, classification?.category) &&
                store.catalog.matchesExercise(exercise,term) &&
                (category.isBlank() || categoryCode(exercise) == category) &&
                (group.isBlank() || classification?.family == group) &&
                (difficulty.isBlank() || (CardioProgression.placementLevel(exercise) ?: exercise.raw.i("level")).toString() == difficulty) &&
                (!restricted || profile != null && classification != null && store.rules.compatible(exercise, profile)) &&
                when (gear) {
                    "" -> true
                    "body" -> exercise.equipmentKeys.isEmpty()
                    else -> gear in exercise.equipmentKeys
                }
        }.groupBy(::categoryCode)
    }
    val c=LocalHunter.current
    val categories=listOf(
        Triple("","Todas",R.drawable.hunter_icon_home),
        Triple("tren_superior","Superior",R.drawable.hunter_routine_approved_upper),
        Triple("tren_inferior","Inferior",R.drawable.hunter_routine_approved_lower),
        Triple("tren_central","Central",R.drawable.hunter_routine_approved_core),
        Triple("cardio","Cardio",R.drawable.hunter_routine_approved_cardio),
        Triple("movilidad","Movilidad",R.drawable.hunter_routine_approved_mobility)
    )
    val activeFilterCount=listOf(focus!=CatalogFocus.ALL,group.isNotBlank(),
        difficulty.isNotBlank(),gear.isNotBlank(),restricted).count{it}
    val searchShape=RoundedCornerShape(12.dp)
    val exerciseRow: @Composable (Exercise,Modifier) -> Unit = { exercise, modifier ->
        val levelLabel = levels[(CardioProgression.placementLevel(exercise)
            ?: exercise.raw.i("level")).coerceIn(0,2)]
        val equipment = exercise.equipmentKeys
            .filter { it != "gym" || exercise.equipmentKeys.size == 1 }
            .map(store.catalog::equipmentLabel).joinToString(" · ")
            .ifBlank { "Sin equipo declarado" }
        val open = { ui.open("exercise", obj("id" to exercise.id,"originalCatalog" to true)) }
        Row(modifier.fillMaxWidth().heightIn(min=56.dp).padding(horizontal=7.dp,vertical=2.dp),
            verticalAlignment=Alignment.CenterVertically,horizontalArrangement=Arrangement.spacedBy(7.dp)) {
            Column(Modifier.weight(1f).clickable(role=Role.Button,onClick=open)
                .padding(vertical=2.dp),verticalArrangement=Arrangement.spacedBy(1.dp)) {
                HText(exercise.name,size=15,bold=true)
                Row(Modifier.fillMaxWidth(),verticalAlignment=Alignment.CenterVertically,
                    horizontalArrangement=Arrangement.spacedBy(6.dp)){
                    Box(Modifier.clip(RoundedCornerShape(6.dp)).background(c.selected)
                        .padding(horizontal=6.dp,vertical=3.dp)){
                        HText(levelLabel,size=10,color=c.accent,bold=true)
                    }
                    HText("·  "+equipment,Modifier.weight(1f),size=11,color=c.muted)
                }
                val warnings=listOfNotNull("Potencia".takeIf{exercise.isExplosiveMovement},
                    "Impacto".takeIf{exercise.impact},"Por tiempo".takeIf{exercise.unit=="sec"},
                    "Pendiente de validación".takeIf{exercise.validationBlocked})
                if(warnings.isNotEmpty())HText(warnings.joinToString(" · "),size=11,color=c.muted)
                val trainingCategory=store.catalog.classification(exercise.id)?.category
                if(store.profile?.s("difficulty")=="advanced"&&MilitaryTraining.includes(exercise,trainingCategory)){
                    HText(MilitaryTraining.description(exercise),size=12,color=c.accent)
                    if(exercise.id in setOf("pushup","new46-pullup","curlup","home-hopforward30")){
                        MilitaryTraining.reference(trainingCategory)?.let{
                            HText("Referencia de admisión EMCH 2027 · Nota 12. $it Son marcas de prueba, independientes de tus series.",size=12)
                        }
                    }
                }
            }
            Box(Modifier.size(48.dp)
                .clickable(role=Role.Button,onClick=open).testTag("view-demo-${exercise.id}")
                .semantics{contentDescription="Abrir ejercicio: ${exercise.name}"},contentAlignment=Alignment.Center){
                Box(Modifier.size(34.dp).clip(RoundedCornerShape(9.dp)).monarchOutline(RoundedCornerShape(9.dp),active=true),
                    contentAlignment=Alignment.Center){
                    HunterApprovedIcon(HunterApprovedGlyph.PLAY,Modifier.size(18.dp),c.text)
                }
            }
        }
    }
    val horizontal=LocalHunterLandscape.current
    val tutorialCatalog=ui.tutorial.step?.id=="exercises"
    val catalogScroll=rememberLazyListState()
    LaunchedEffect(tutorialCatalog){
        // The search row is a real LazyColumn item; it may not be composed
        // after replaying the tutorial from a long-scrolled catalog.
        if(tutorialCatalog)catalogScroll.scrollToItem(3)
    }
    BoxWithConstraints(Modifier.fillMaxSize()){
        val grid=hunterUsesLandscapeColumns(horizontal,maxWidth.value-36f)
        LazyColumn(Modifier.fillMaxSize().padding(horizontal=18.dp)
            .semantics{testTagsAsResourceId=true}.testTag("exerciseCatalog"),
            state=catalogScroll,verticalArrangement=Arrangement.spacedBy(11.dp),
            contentPadding=PaddingValues(top=if(horizontal)12.dp else 20.dp,bottom=30.dp)){
            item{Header(ui)}
            item{
                Eyebrow("MONARCA ECLIPSE · V41.20")
                Heading("Catálogo de ejercicios",size=30)
                val count=sections.values.sumOf{it.size}
                Row(Modifier.fillMaxWidth(),verticalAlignment=Alignment.CenterVertically){
                    HText(when(count){0->"0 ejercicios";1->"1 ficha";else->"$count fichas"},Modifier.weight(1f),size=14,color=c.muted)
                    Row(Modifier.heightIn(min=44.dp).clickable(role=Role.Button){ui.open("academy")}
                        .testTag("catalog-academy-access").padding(horizontal=4.dp),verticalAlignment=Alignment.CenterVertically,
                        horizontalArrangement=Arrangement.spacedBy(5.dp)){
                        FitnessIcon("book",Modifier.size(18.dp),c.accent)
                        HText("Academia",size=13,color=c.accent,bold=true)
                    }
                }
            }
            item{
                BoxWithConstraints(Modifier.fillMaxWidth()){
                    val columns=if(maxWidth<348.dp)3 else 6
                    Column(verticalArrangement=Arrangement.spacedBy(5.dp)){
                        categories.chunked(columns).forEach{choices->
                            Row(Modifier.fillMaxWidth(),horizontalArrangement=Arrangement.spacedBy(4.dp)){
                                choices.forEach{(id,label,icon)->
                                    val chosen=category==id
                                    val shape=RoundedCornerShape(10.dp)
                                    Column(Modifier.weight(1f).heightIn(min=54.dp)
                                        .clip(shape).background(if(chosen)c.selected else c.input)
                                        .monarchOutline(shape,active=chosen)
                                        .clickable(role=Role.RadioButton){category=id;group=""}
                                        .semantics{selected=chosen}
                                        .padding(horizontal=2.dp,vertical=5.dp),
                                        horizontalAlignment=Alignment.CenterHorizontally,
                                        verticalArrangement=Arrangement.Center){
                                        if(id.isBlank()) HunterApprovedIcon(HunterApprovedGlyph.PANEL,Modifier.size(25.dp),if(chosen)c.accent else c.muted)
                                        else Image(bitmap=ImageBitmap.imageResource(id=icon),contentDescription=null,modifier=Modifier.size(25.dp),contentScale=ContentScale.Fit,colorFilter=ColorFilter.tint(if(chosen)c.accent else c.muted),filterQuality=FilterQuality.High)
                                        HText(label,size=11,bold=true,color=if(chosen)c.accent else c.text,
                                            textAlign=TextAlign.Center)
                                    }
                                }
                            }
                        }
                    }
                }
            }
            item{
                Row(Modifier.fillMaxWidth().hunterTutorialAnchor("exercise-search"),horizontalArrangement=Arrangement.spacedBy(8.dp),
                    verticalAlignment=Alignment.CenterVertically){
                    BasicTextField(value=query,onValueChange={query=it},
                        modifier=Modifier.weight(1f).heightIn(min=48.dp).clip(searchShape)
                            .background(c.input).monarchOutline(searchShape)
                            .semantics{contentDescription="Buscar ejercicio"},
                        textStyle=TextStyle(fontFamily=FitnessSans,fontSize=16.sp,color=c.text,fontWeight=FontWeight.Bold),
                        cursorBrush=SolidColor(c.accent),singleLine=true,decorationBox={input->
                            Row(Modifier.padding(horizontal=11.dp,vertical=10.dp),
                                verticalAlignment=Alignment.CenterVertically,horizontalArrangement=Arrangement.spacedBy(7.dp)){
                                HunterApprovedIcon(HunterApprovedGlyph.SEARCH,Modifier.size(22.dp),c.muted)
                                Box(Modifier.weight(1f)){
                                    if(query.isBlank())HText("Buscar ejercicio",size=15,color=c.muted)
                                    input()
                                }
                            }
                        })
                    Box(Modifier.size(48.dp).clip(searchShape).background(if(activeFilterCount>0)c.selected else c.input)
                        .monarchOutline(searchShape,active=activeFilterCount>0)
                        .clickable(role=Role.Button){showFilters=true}
                        .semantics{contentDescription="Más filtros"},contentAlignment=Alignment.Center){
                        HunterApprovedIcon(HunterApprovedGlyph.FILTERS,Modifier.size(24.dp),c.accent)
                        if(activeFilterCount>0)Box(Modifier.align(Alignment.TopEnd).padding(3.dp)
                            .size(15.dp).clip(RoundedCornerShape(8.dp)).background(c.accent),
                            contentAlignment=Alignment.Center){HText("$activeFilterCount",size=10,color=c.onAccent,bold=true)}
                    }
                }
            }
            if(sections.isEmpty())item{HNotice("No se encontraron ejercicios con estos filtros.")}
            var firstSection=true
            for((code,label) in trainingCategoryLabels.map{(key,name)->key.code to name}+("" to "Otros ejercicios")){
                val rows=sections[code].orEmpty()
                if(rows.isEmpty())continue
                val guide=firstSection
                firstSection=false
                item(key="catalog-category-$code"){
                    Heading(label,size=23)
                    if(guide)Row(verticalAlignment=Alignment.CenterVertically,horizontalArrangement=Arrangement.spacedBy(6.dp)){
                        HText("ⓘ",size=16,color=c.accent)
                        Text("Toca un ejercicio para ver su demostración",fontSize=12.sp,fontStyle=androidx.compose.ui.text.font.FontStyle.Italic,color=c.muted)
                    }
                }
                // Keep lazy rendering: only small blocks of a long category are materialized.
                items(rows.chunked(if(grid)8 else 5),key={"catalog-exercise-block-${it.first().id}"}){block->
                    HPanel(padding=5,decor=false){
                        val pairs=block.chunked(if(grid)2 else 1)
                        pairs.forEachIndexed{index,pair->
                            if(index>0)HunterWindowHeaderDivider()
                            Row(Modifier.fillMaxWidth(),horizontalArrangement=Arrangement.spacedBy(5.dp),
                                verticalAlignment=Alignment.CenterVertically){
                                pair.forEach{exercise->exerciseRow(exercise,Modifier.weight(1f))}
                                if(grid&&pair.size==1)Spacer(Modifier.weight(1f))
                            }
                        }
                    }
                }
            }
        }
    }
    if(showFilters){
        HunterAtmosphereDialog(onDismissRequest={showFilters=false},
            properties=DialogProperties(usePlatformDefaultWidth=false)){
            BoxWithConstraints(Modifier.fillMaxWidth(),contentAlignment=Alignment.Center){
                val limit=(maxHeight*.88f).coerceAtLeast(1.dp)
                Box(Modifier.padding(16.dp).widthIn(max=350.dp).fillMaxWidth()
                    .heightIn(max=limit).hunterSystemWindowFrame()){
                    Column(Modifier.fillMaxWidth().verticalScroll(rememberScrollState()).padding(14.dp),
                        verticalArrangement=Arrangement.spacedBy(9.dp)){
                        Row(Modifier.fillMaxWidth(),verticalAlignment=Alignment.CenterVertically,
                            horizontalArrangement=Arrangement.spacedBy(8.dp)){
                            HunterApprovedIcon(HunterApprovedGlyph.FILTERS,Modifier.size(22.dp),c.accent)
                            Heading("Filtros",Modifier.weight(1f),size=23)
                            Box(Modifier.size(48.dp).clickable(role=Role.Button){showFilters=false}
                                .semantics{contentDescription="Cerrar filtros"},contentAlignment=Alignment.Center){
                                FitnessIcon("close",Modifier.size(20.dp),c.muted)
                            }
                        }
                        HunterWindowHeaderDivider()
                        HunterSelectGroup {
                            HSelect("Tipo",focus.name,CatalogFocus.entries.filter{it!=CatalogFocus.MOBILITY}
                                .map{it.name to it.label}){focus=CatalogFocus.valueOf(it);group=""}
                            HSelect("Familia",group,listOf(all)+families.map{it to it}){group=it}
                            HSelect("Nivel",difficulty,listOf(all)+levels.mapIndexed{index,label->index.toString() to label}){difficulty=it}
                            HSelect("Equipo",gear,listOf(all,"body" to "Sin equipo declarado")+
                                store.catalog.originalEquipmentOptions){gear=it}
                        }
                        Row(Modifier.fillMaxWidth().heightIn(min=48.dp),verticalAlignment=Alignment.CenterVertically){
                            Switch(checked=restricted,onCheckedChange={restricted=it})
                            Spacer(Modifier.width(8.dp))
                            HText("Aplicar mis restricciones",Modifier.weight(1f),size=14)
                        }
                        Row(Modifier.fillMaxWidth(),horizontalArrangement=Arrangement.spacedBy(8.dp)){
                            Box(Modifier.weight(1f).heightIn(min=48.dp).clickable(role=Role.Button){
                                focus=CatalogFocus.ALL;group="";difficulty="";gear="";restricted=false
                            },contentAlignment=Alignment.Center){
                                Text("Limpiar",color=c.accent,fontSize=15.sp,fontWeight=FontWeight.Bold,
                                    textDecoration=androidx.compose.ui.text.style.TextDecoration.Underline)
                            }
                            HButton("Listo",Modifier.weight(1f),primary=true){showFilters=false}
                        }
                    }
                }
            }
        }
    }
}
@Composable fun ProgressScreen(ui:NativeUi){ MonarchProgressScreen(ui) }



