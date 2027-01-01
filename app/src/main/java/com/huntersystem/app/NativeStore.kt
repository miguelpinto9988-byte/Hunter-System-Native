package com.huntersystem.app

import android.content.Context
import android.util.AtomicFile
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import org.json.JSONObject
import org.json.JSONArray
import java.io.File
import java.time.LocalDate
import com.huntersystem.app.planning.AutomaticTimedCount
import com.huntersystem.app.planning.RoutineVariety
import com.huntersystem.app.planning.CoordinatorLocalLearning
import com.huntersystem.app.planning.PaceObservation
import com.huntersystem.app.planning.WorkoutOutcome
import kotlin.math.*

class NativeStore private constructor(val context:Context,val catalog:Catalog,private val isolated:Boolean,initial:JSONObject?){
 constructor(context:Context,catalog:Catalog=Catalog(context)):this(context,catalog,false,null)
 val rules=Rules(catalog);val planner=Planner(catalog,rules);val goals=Goals(catalog)
 private val file=AtomicFile(File(context.filesDir,"hunter-system-native.json"))
 var state:JSONObject=initial?:catalog.defaultState.copyJson();private set
 val revision=mutableIntStateOf(0)
 private val pendingRankPromotions=mutableListOf<HunterRankPromotion>()
 private val committedRankPromotions=mutableStateListOf<HunterRankPromotion>()
 internal val rankPromotion:HunterRankPromotion? get()=committedRankPromotions.firstOrNull()
 @Synchronized internal fun dismissRankPromotion(promotion:HunterRankPromotion){
  if(rankPromotion==promotion)committedRankPromotions.removeAt(0)
 }
 var readError:String?=null;private set
 private val previews=mutableMapOf<String,JSONObject>()
 init{if(!isolated && file.baseFile.exists())try{state=validateBackup(JSONObject(file.openRead().bufferedReader().use{it.readText()}))}catch(e:Exception){readError="No se pudo leer el guardado. Puedes restaurar una copia sin sobrescribir el archivo existente."};if(!isolated&&readError==null)ensureHunterXpLedger()}
 val profile:JSONObject? get()=state.optJSONObject("profile")
 val logs get()=state.o("logs")
 fun adjusted()=goals.forPlanner(profile?:JSONObject()).put("hunterXpRankIndex",RankXp.rankIndex(hunterXp()))
 internal fun coordinatorLearning():CoordinatorLocalLearning {
  val pace=mutableListOf<PaceObservation>()
  val outcomes=mutableListOf<WorkoutOutcome>()
  val now=LocalDate.now()
  for((key,raw) in logs.entries()){
   val date=runCatching{LocalDate.parse(key)}.getOrNull()?:continue
   if(date.isBefore(now.minusDays(35))||date>now)continue
   val log=raw as? JSONObject?:continue
   val risk=listOf("pain","interrupted","fatigue").any{log.b(it)}
   val survey=log.o(ProgressSurvey.KEY)
   for(row in log.a("items").objects()){
    val id=row.s("id").takeIf{it.isNotBlank()}?:continue
    if(row.b("archived")||row.b("cardioExtra"))continue
    val category=MonarchLegacyHistory.categoryOf(row,catalog)?:continue
    val stopped=risk||row.b("interrupted")
    val done=log.b("complete")&&MonarchLegacyHistory.completed(row)
    val effort=survey.o("variants").i(id).takeIf{it in 1..10}
     ?:survey.o("categories").i(category.code).takeIf{it in 1..10}
    val skipped=row.s("progressStatus")=="SKIPPED"
    outcomes+=WorkoutOutcome(date,id,category,log.i("coordinatedAvailableMinutes"),effort,done,skipped,stopped)
    if(!done||stopped||skipped||effort in listOf(8,9,10))continue
    for(set in row.a("actual").objects().filter{it.b("done")}){
     val duration=set.optJSONObject("guidedPaceV1")?:continue
     pace+=PaceObservation(date,id,duration.i("nominal"),duration.optLong("elapsed"))
    }
   }
  }
  return CoordinatorLocalLearning(pace,outcomes)
 }
 private fun legacyHunterXp()=logs.entries().sumOf{(date,entry)->
  val l=(entry as? JSONObject)?.takeIf{date<=today()}?:return@sumOf 0
  legacyLogXp(l)
 }
 private fun legacyLogXp(l:JSONObject)=floor(fraction(l)*when(l.s("kind")){
  "strength","mixed"->100;"cardio"->70;"recovery"->40;else->20
 }).toInt()
 private fun ensureHunterXpLedger(){
  if(state.optJSONObject("hunterXpV1")!=null)return
  val historical=legacyHunterXp()
  val legacyPlanning=state.optJSONObject("monarcaPlanningV2")?:state.o("asterionV1")
  val oldParticipation=legacyPlanning.a("routineDays").strings().distinct().size.toLong()*10
  val baseline=(RankXp.migrationBaseline(historical).toLong()+oldParticipation).coerceAtMost(Int.MAX_VALUE.toLong()).toInt()
  val pendingCredits=obj(*logs.entries().mapNotNull{(date,raw)->
   val l=(raw as? JSONObject)?.takeIf{date<=today()&&!it.b("complete")}?:return@mapNotNull null
   "daily:$date" to legacyLogXp(l)
  }.toTypedArray())
  state.put("hunterXpV1",obj("baseline" to baseline,"awards" to JSONObject(),"legacyOpenCredits" to pendingCredits,"legacyRoutineCompletions" to legacyPlanning.o("routineCompletions").copyJson()))
 }
 internal fun hunterXp():Int{
  val ledger=state.optJSONObject("hunterXpV1")?:return RankXp.migrationBaseline(legacyHunterXp())
  return (ledger.i("baseline").coerceAtLeast(0).toLong()+ledger.o("awards").entries().sumOf{
   (it.second as? JSONObject)?.i("xp")?.coerceIn(0,500)?.toLong()?:0L
  }).coerceAtMost(Int.MAX_VALUE.toLong()).toInt()
 }
 internal fun awardHunterXp(key:String,difficulty:Int,primary:Int):Int{
  if(primary<1)return 0
  ensureHunterXpLedger()
  val ledger=state.o("hunterXpV1")
  val awards=ledger.o("awards")
  if(awards.has(key))return 0
  val credit=ledger.o("legacyOpenCredits").i(key)
  val beforeXp=hunterXp()
  val amount=(RankXp.reward(beforeXp,difficulty,primary)-credit).coerceAtLeast(0)
  val updated=ledger.copyJson().put("awards",awards.copyJson().put(key,
   obj("xp" to amount,"difficulty" to difficulty,"principal" to primary)))
  state.put("hunterXpV1",updated)
  val from=RankXp.rank(beforeXp)
  val to=RankXp.rank(hunterXp())
  if(from!=to){
   val appearance=state.o("appearance33")
   pendingRankPromotions+=HunterRankPromotion(key,from,to,appearance.s("collection","hunter"),
    profile?.s("gender").orEmpty(),appearance.s("scene","auto"))
  }
  return amount
 }
 internal fun restoreHunterXp(snapshot:JSONObject?){
  val retained=snapshot?.optJSONObject("awards")
  pendingRankPromotions.removeAll{retained?.has(it.award)!=true}
  if(snapshot==null)state.remove("hunterXpV1") else state.put("hunterXpV1",snapshot)
 }
 private fun awardDailyXp(date:String,l:JSONObject):Int{
  val primary=l.a("items").objects().filter{isRankXpPrimary(it)&&MonarchLegacyHistory.completed(it)}
  val recordedDifficulty=primary.mapNotNull{it.i("technicalLevel").takeIf{tech->tech in 1..3}?.minus(1)}
  val difficulty=if(recordedDifficulty.isEmpty())level(profile?:JSONObject()) else recordedDifficulty.average().roundToInt()
  return awardHunterXp("daily:$date",difficulty,primary.size)
 }
 internal suspend fun saveProfileWithoutBlocking(update:(NativeStore)->Unit){
  check(readError==null){readError?:"Error de lectura"}
  val baseline=state.toString()
  val baselineRevision=revision.intValue
  val date=today()
  val completed=kotlinx.coroutines.withContext(kotlinx.coroutines.Dispatchers.Default) {
   val sandbox=NativeStore(context,catalog,true,JSONObject(baseline))
   update(sandbox)
   sandbox.state
  }
  // Do not replace a newer session, alarm or restore with an older snapshot.
  check(baselineRevision==revision.intValue&&baseline==state.toString()&&date==today()){
   "Los datos cambiaron mientras se preparaba el plan. Vuelve a guardar el perfil."
  }
  val previous=state
  state=completed
  try { save() } catch(e:Exception) { state=previous; throw e }
 }
 @Synchronized fun save(){if(isolated){previews.clear();return};check(readError==null){readError?:"Error de lectura"};val stream=file.startWrite();try{stream.write(state.toString().toByteArray());file.finishWrite(stream)}catch(e:Exception){file.failWrite(stream);throw e};previews.clear();revision.intValue++
  if(pendingRankPromotions.isNotEmpty()){
   committedRankPromotions.addAll(pendingRankPromotions)
   pendingRankPromotions.clear()
  }
 }
 fun export()=state.toString(2)
 fun validateBackup(data:JSONObject):JSONObject{
  require(data.has("version")||data.has("profile")){"No es una copia de Hunter System"};require(data.optJSONObject("logs")!=null&&data.optJSONArray("cycles")!=null){"La copia no contiene registros y ciclos válidos"};require(data.toString().length<=40*1024*1024){"Copia demasiado grande"}
  data.optJSONObject("profile")?.let(::validateProfileMeasures)
  for((date,v)in data.o("logs").entries()){LocalDate.parse(date);val l=v as? JSONObject?:error("Registro inválido");for(x in l.a("items").objects()){require(catalog.byId.containsKey(x.s("id"))){"Ejercicio desconocido en la copia"};require(x.i("sets") in 1..30&&x.n("target")>0&&x.n("target")<=3600){"Dosis inválida"};for(a in x.a("actual").objects())require(a.n("value") in 0.0..3600.0&&a.n("kg") in 0.0..1000.0){"Serie inválida"}}}
  val out=catalog.defaultState.copyJson();for((k,v)in data.copyJson().entries())out.put(k,v)
  out.optJSONObject("profile")?.let(MilitaryTraining::migrate)
  ExerciseUnitRevision.migrate(out,catalog,today(),::activeLog)
  return out
 }
 fun restore(data:JSONObject){val checked=validateBackup(data);pendingRankPromotions.clear();committedRankPromotions.clear();state=checked;readError=null;ensureHunterXpLedger();save();refreshWeek()}
 fun updateAppearanceOnly(theme:String,appearance:JSONObject,avatar:String?=null,outlineColor:String="eclipse",companion:String?=null,lightAccent:String?=null){
  val existing=profile?:error("Perfil no disponible")
  // Visual-only changes cannot silently re-interpret goals or rewrite training settings.
  val updated=existing.copyJson().put("theme",theme).put("outlineColor",HunterAppearanceV43.outline(outlineColor))
  companion?.let { updated.put("companionCharacter",it) }
  lightAccent?.let { updated.put("lightAccent",HunterAppearanceV43.normalizeLightAccent(it)) }
  state.put("profile",updated)
  state.put("appearance33",appearance.copyJson())
  avatar?.let{state.put("avatar",it)}
  save()
 }
 private fun validateProfileMeasures(p:JSONObject){
  val age=p.n("age",Double.NaN)
  require(age>=0&&age==kotlin.math.floor(age)&&age<=Int.MAX_VALUE){"Escribe una edad válida en años"}
  for(key in listOf("height","weight")){
   if(p.isNull(key))continue
   require(p.n(key,Double.NaN)>0){if(key=="height")"Revisa la estatura" else "Revisa el peso"}
  }
 }
 fun saveProfile(p:JSONObject,appearance:JSONObject?=null,avatar:String?=null){
  val previousPlanning=profile?.let{adjusted()}
  val q=p.copyJson()
  validateProfileMeasures(q)
  require(q.s("name").isNotBlank()){"Escribe tu nombre de cazador"}
  q.put("name",q.s("name").take(40));q.put("finalGoal",q.s("finalGoal",q.s("custom_goal")));q.put("minutes",q.i("minutes",20));q.put("dailyMissions",q.i("dailyMissions",3).coerceIn(1,7));q.put("routineExerciseCount",q.i("routineExerciseCount",q.i("dailyMissions",3)).coerceIn(1,AutomaticTimedCount.MAX));q.put("frequency",q.i("frequency",2));q.put("experience",if(level(q)==0)"beginner" else "regular");q.put("load",q.n("load").coerceIn(0.0,200.0));q.put("trainingScale",q.n("trainingScale",1.0).coerceIn(.4,1.0))
  if(q.s("trainingMode") in listOf("routines","rutinas"))
   q.put("routineExerciseCount",profileTrainingItemLimit(q))
  if(q.a("weekPlan").length()!=7)q.put("weekPlan",arr(listOf("rest","train","rest","train","rest","rest","rest")));if(q.a("weekFocus").length()!=7)q.put("weekFocus",arr(List(7){"upper"}))
  val goalText=q.s("finalGoal",q.s("custom_goal"))
  val interpreted=q.put("finalGoal",goalText).put("custom_goal",goalText)
  val calendarChanged=profile==null||
   profile!!.a("weekPlan").toString()!=interpreted.a("weekPlan").toString()||
   profile!!.a("weekFocus").toString()!=interpreted.a("weekFocus").toString()
  val explicitCalendarChanged=listOf("weeklyCategories","weekCategories").any{key->
   q.has(key)&&q.opt(key).toString()!=profile?.opt(key)?.toString()
  }
  if(calendarChanged&&!explicitCalendarChanged){
   // No trasladar el índice 0=domingo del perfil antiguo a lunes por error.
   val categories=(0..6).map{mon->val i=(mon+1)%7
    when(interpreted.a("weekPlan").optString(i,"rest")){
     "train"->when(interpreted.a("weekFocus").optString(i,"upper")){
      "upper"->0;"core","tronco","integrado"->1;"lower","piernas"->2;else->5
     }
     "mobility","recovery"->3;"cardio"->4;else->5
    }
   }
   interpreted.put("weeklyCategories",arr(categories))
  }
  require(MonarchProfileAdapter.from(interpreted)!=null){"Revisa el calendario y las preferencias"}
  for(d in allDays().filter{it.s("date")>=today()&&!activeLog(logs.optJSONObject(it.s("date")))})d.remove("reviewReducedNative")
  // Compatibilidad por lectura con el almacenamiento anterior; un único ciclo activo.
  val planning=(state.optJSONObject("monarcaPlanningV2")?:
   state.o("asterionV1")).copyJson()
  if(planning.s("experience")!=interpreted.s("difficulty")){
   planning.put("experience",interpreted.s("difficulty"))
   planning.put("experienceSince",today())
   planning.put("phases",JSONObject())
   planning.put("blocks",JSONObject())
   planning.put("acceptedTechnicalChanges",JSONObject())
  }
  state.put("monarcaPlanningV2",planning)
  if(previousPlanning!=null)freezeLegacyGuideBeforeEdit(previousPlanning)
  state.put("profile",interpreted);appearance?.let{state.put("appearance33",it.copyJson())};avatar?.let{state.put("avatar",it)}
  val replanToday=previousPlanning!=null&&todayPlanningChanged(previousPlanning,adjusted())&&logs.optJSONObject(today())?.b("complete")!=true
  // Confirmed work remains immutable; pending incompatible records are archived in place.
  val ap=adjusted();for((date,v)in logs.entries()){val l=v as? JSONObject?:continue;if(date<today()||l.b("complete")||(replanToday&&date==today()))continue;for(x in l.a("items").objects()){val e=catalog.byId[x.s("id")]?:continue;if(!rules.compatibleWithMission(e,ap,x)){x.put("archived",true);x.put("archiveReason","Perfil actualizado: revisar compatibilidad antes de continuar.")}}}
  save();refreshWeek(replanToday,preserveTodayOnProfileSave=previousPlanning!=null&&!replanToday)
 }
 internal fun todayPlanningChanged(previous:JSONObject,next:JSONObject):Boolean {
  val date=LocalDate.parse(today())
  // Preserve an in-progress session even when the scheduled category changes.
  if(activeLog(logs.optJSONObject(today()))||state.o("guidedSessions").has(today()))return false
  val oldDay=allDays().firstOrNull{it.s("date")==today()}
  if(oldDay!=null&&locked(oldDay))return false
  if(MonarchProfileAdapter.from(previous)?.category(date)!=MonarchProfileAdapter.from(next)?.category(date))return true
  // Compare planning settings only. Calendar edits for other days and display
  // changes should leave today's automatic routine intact.
  val calendarFields=setOf("weekPlan","weekFocus","weeklyCategories","weekCategories")
  val unorderedFields=setOf("gymEquipment23","dumbbellWeightsKg","materials46","capabilities46","injuries")
  fun canonical(value:Any?):String=when(value){
   is JSONObject->value.keys().asSequence().toList().sorted().joinToString(",","{","}"){key->
    JSONObject.quote(key)+":"+canonical(value.opt(key)) }
   is JSONArray->(0 until value.length()).joinToString(",","[","]"){canonical(value.opt(it))}
   is String->JSONObject.quote(value)
   else->value?.toString()?:"null"
  }
  fun setting(p:JSONObject,key:String):String {
   val array=p.optJSONArray(key)
   return if(key in unorderedFields&&array!=null)
    (0 until array.length()).map{canonical(array.opt(it))}.sorted().joinToString("|")
   else canonical(p.opt(key))
  }
  val planningFields=(planner.fields+listOf("age","height","weight","gender","hunterXpRankIndex"))
   .filterNot{it in calendarFields}
  return planningFields.any{setting(previous,it)!=setting(next,it)}||
   profileTrainingItemLimit(previous)!=profileTrainingItemLimit(next)
 }
 internal fun guidePlanIdentity(day:JSONObject):String = hash(arr(listOf(
  day.s("date"),day.s("id"),day.a("items"),day.optJSONObject("sourceSequence"),
  day.b("autoRoutineExtras"),day.s("progressCategory"))+
  listOfNotNull(day.i("coordinatedWarmupSeconds").takeIf{it>0})+
  (if(day.b("longRoutineBalanced"))listOf(day.a(LongRoutineCompletion.BEFORE),day.a(LongRoutineCompletion.AFTER)) else emptyList())).toString()).toString(16)

 private fun freezeLegacyGuideBeforeEdit(previous:JSONObject){
  val date=today()
  val cursors=state.o("guidedSessions")
  val cursor=cursors.optJSONObject(date)?:return
  if(cursor.has("planSteps")||cursor.s("nativeSignature").isBlank())return
  val day=allDays().firstOrNull{it.s("date")==date}?:return
  val previousSteps=arr(planner.steps(day,previous))
  if(hash(previousSteps.toString()).toString(16)!=cursor.s("nativeSignature"))return
  cursor.put("planSteps",previousSteps).put("planIdentity",guidePlanIdentity(day))
  state.put("guidedSessions",cursors)
 }
 // Keep the overwritten plan, exact recorded sets and the guide cursor separate
 // from the new session. This avoids stale row/event indexes and double count.
 internal fun replannedSessionLogs():List<JSONObject> =
  state.a("replannedProfileSessions").objects().mapNotNull{it.optJSONObject("log")}
 private fun archiveReplacedToday(date:String,old:JSONObject,newDay:JSONObject) {
  val logs=state.o("logs")
  val log=logs.optJSONObject(date)
  val guided=state.o("guidedSessions")
  val cursor=guided.optJSONObject(date)
  if(log!=null||cursor!=null||old.a("tasks").objects().any{it.b("done")}) {
   val snapshots=state.a("replannedProfileSessions")
   snapshots.put(obj("date" to date,"oldDay" to old.copyJson(),"log" to log?.copyJson(),"guide" to cursor?.copyJson()))
   state.put("replannedProfileSessions",snapshots)
  }
  logs.remove(date)
  guided.remove(date)
  // A change of plan is never permission to clear an existing safety hold.
  if(log!=null&&listOf("pain","interrupted","fatigue").any{log.b(it)}) {
   val replacement=createLogFromDay(date,newDay)
   for(field in listOf("pain","interrupted","fatigue","notes","rpe"))if(log.has(field))replacement.put(field,log.opt(field))
   logs.put(date,replacement)
  }
  state.put("logs",logs)
  state.put("guidedSessions",guided)
 }
 fun activeLog(l:JSONObject?)=l!=null&&(l.b("complete")||l.b("manual")||
  l.b("pain")||l.b("fatigue")||l.b("interrupted")||l.b("selfReported")||l.i("rpe") in 1..10||
  l.s("notes").isNotBlank()||l.a("missionTasks").objects().any{it.b("done")}||
  l.a("items").objects().any{it.b("missionState")||it.b("selfReported")||
   it.s("progressStatus")=="SKIPPED"||it.s("progressNote").isNotBlank()||
   it.a("actual").objects().any{a->a.b("done")}})
 fun locked(day:JSONObject)=day.b("customized")||day.b("reviewReducedNative")||day.has("routineId")||day.b("creatorAssigned")||day.b("manual")||activeLog(logs.optJSONObject(day.s("date")))||(state.o("guidedSessions").optJSONObject(day.s("date"))?.length()?:0)>0||day.a("tasks").objects().any{it.b("done")}
 fun allDays()=state.a("cycles").objects().flatMap{it.a("days").objects()}
 private fun routineFamilySignature(plan:JSONObject)=generatedExerciseSignature(plan){id->routineCatalogFamily(catalog,id)}
 private inner class WeekHistory {
  // Keep the current planning pass in memory so tomorrow sees today's
  // selection before the entire week has been persisted.
  private val plans by lazy {
   allDays().associateByTo(mutableMapOf()){it.s("date")}
  }
  fun rememberDay(day:JSONObject){plans[day.s("date")]=day}
  fun recent(date:String,category:String):List<String> = RoutineVariety.recent(
   plans.asSequence().filter{(key,day)->key<date && day.s("progressCategory")==category}
    .sortedByDescending{it.key}.take(RoutineVariety.MAX_RECENT)
    .map{routineFamilySignature(it.value)}.toList().asReversed())
  val progress=MonarchProgressRepository(this@NativeStore)
  val learning by lazy { coordinatorLearning() }
  val efforts by lazy { progress.efforts() }
  val interruptions by lazy { progress.interruptions() }
  val phases by lazy { progress.phases() }
  val participation by lazy { progress.participation() }
 }
 fun makeDay(date:String,planned:MutableList<PlanRow> = mutableListOf(),used:Set<String> = emptySet(),reuseTodayPin:Boolean=true):JSONObject =
  makeDayWithHistory(date,planned,used,reuseTodayPin,WeekHistory())
 private fun makeDayWithHistory(date:String,planned:MutableList<PlanRow>,used:Set<String>,
  reuseTodayPin:Boolean,history:WeekHistory):JSONObject{
  val p=profile?:return obj("date" to date,"kind" to "rest","items" to JSONArray(),"tasks" to JSONArray(),"title" to "Completa tu perfil")
  val localDate=LocalDate.parse(date)
  val adapted=coordinatedTrainingProfile(localDate)
   ?:return obj("date" to date,"kind" to "rest","items" to JSONArray(),"tasks" to JSONArray(),"title" to "Revisa tu perfil")
  val category=adapted.category(localDate)
  val kind=when(category){
   com.huntersystem.app.planning.Category.CARDIO->"cardio"
   com.huntersystem.app.planning.Category.MOBILITY->"recovery"
   null->"rest"
   else->"strength"
  }
  val choice=p.a("weekPlan").optString(weekday(date),"rest")
  val progress=history.progress
  val old=allDays().firstOrNull{it.s("date")==date}
  val pinned=if(!reuseTodayPin)null else old?.takeIf{date==today()&&it.s("kind")!="rest"&&it.a("items").length()>0&&
   it.s("progressCategory").isNotBlank()&&it.s("progressSettingsHash").isNotBlank()}?.let{
   com.huntersystem.app.planning.DailyMission(localDate,category,
    it.s("progressSettingsHash"),it.s("progressCatalogHash"),
    it.a("items").objects().filterNot{x->x.b("cardioExtra")}.map{x->x.s("id")},it.s("planningNote"),
    it.o("progressEquivalentFrom").entries().mapNotNull { (id, value) ->
      (value as? String)?.let { original -> id to original }
    }.toMap())
  }?:progress.pinned(localDate)
  val q=adjusted()
  val learning=history.learning
  val efforts=history.efforts
  val interrupts=history.interruptions
  val phases=history.phases
  val participation=history.participation
  val pace=learning.paceFactors(localDate)
  val priorities=category?.let{learning.priorities(localDate,it,adapted.minutes)}.orEmpty()
  val recent by lazy { history.recent(date,category?.code.orEmpty()) }
  val penalties by lazy { RoutineVariety.penalties(recent) }
  fun generate(profile:com.huntersystem.app.planning.TrainingProfile, rows:MutableList<PlanRow>):JSONObject {
   fun attempt(seed:String,output:MutableList<PlanRow>,avoid:Map<String,Int>) =
    planner.choose(q,kind,seed,logs,date,used,output,trainingProfile=profile,
     observations=efforts,phases=phases,pinned=pinned,participation=participation,interruptions=interrupts,
     learnedPace=pace,learnedPriorities=priorities,varietyPenalties=avoid)
   val initialSize=rows.size
   val original=attempt("$date|unificado",rows,emptyMap())
   if(category==null || pinned!=null || original.a("items").length()==0 || recent.isEmpty() ||
    routineFamilySignature(original) !in recent || original.o("progressEquivalentFrom").length()>0 ||
    original.a("items").objects().any{it.has("coordinatedTrial")} ||
    com.huntersystem.app.planning.CategoryEffortPolicy.decide(efforts,localDate,category,interrupts)!=
     com.huntersystem.app.planning.Adaptation.MAINTAIN) return original
   val base=rows.take(initialSize)
   val band=com.huntersystem.app.planning.TrainingSessionCoordinator.durationBand(profile.minutes)
   val oldCount=original.a("items").objects().count{!it.b("cardioExtra")}
   val tried=mutableSetOf(routineFamilySignature(original))
   var best=original
   var bestRows=rows.toList()
   var oldest=recent.indexOf(routineFamilySignature(original))
   for(index in 1..(if(profile.mode=="rutinas")2 else 5)){
    val draft=base.toMutableList()
    val candidate=attempt("$date|variedad|$index",draft,penalties)
    val signature=routineFamilySignature(candidate)
    val items=candidate.a("items").objects()
    if(signature.isBlank() || !tried.add(signature) || candidate.s("blocked").isNotEmpty() ||
     items.any{it.has("coordinatedTrial")} || items.count{!it.b("cardioExtra")}!=oldCount ||
     (profile.mode=="rutinas" && candidate.i("coordinatedSeconds").toLong() !in band))continue
    val age=recent.indexOf(signature)
    if(age<oldest){
     best=candidate
     bestRows=draft
     oldest=age
     if(age<0)break
    }
   }
   if(best!==original){rows.clear();rows.addAll(bestRows)}
   return best
  }
  val auto = kind=="strength" && adapted.mode=="rutinas" && usesAutomaticRoutineCount(p)
  val result=if(!auto || category==null)generate(adapted,planned) else {
   val policy=com.huntersystem.app.planning.CategoryEffortPolicy.decide(efforts,localDate,category,interrupts)
   val band=com.huntersystem.app.planning.TrainingSessionCoordinator.durationBand(adapted.minutes)
   var accepted:JSONObject?=null
   var mapFallback:Pair<JSONObject,List<PlanRow>>?=null
   val reviewed=com.huntersystem.app.planning.CategoryEffortPolicy.latest(efforts,localDate,category)
   val reviewedDay=reviewed?.let { e -> allDays().firstOrNull { it.s("date")==e.date.toString() } }
   val previousCount=reviewedDay?.a("items")?.objects()?.count{!it.b("cardioExtra")}?.takeIf{it>0}
   val preferred=if(reviewed?.rpe==7 && previousCount!=null)(previousCount-1).coerceAtLeast(1) else previousCount
   val previous=pinned?.ids?.size?.takeIf{it>0} ?: preferred
   for(size in com.huntersystem.app.planning.AutomaticTimedCount.order(adapted.minutes,policy,previous)) {
    val rows=mutableListOf<PlanRow>()
    val candidate=generate(adapted.copy(dailyLimit=size),rows)
    if(candidate.a("items").length()>0 && candidate.i("coordinatedSeconds").toLong() in band && !candidate.b("coordinatedTimeLimitedByDose")) {
     planned.addAll(rows)
     accepted=candidate
     break
    }
    if((adapted.minutes in com.huntersystem.app.planning.RoutineDurationPolicy.supported||BodyMapRestrictions.permitsCompatibleShortfall(q))&&candidate.a("items").length()>0&&candidate.s("blocked").isBlank()&&
      BodyMapRestrictions.withinRequestedBudget(candidate.i("coordinatedSeconds").toLong(),
       candidate.i("learnedEstimatedSeconds").takeIf{it>0}?.toLong()?:candidate.i("coordinatedSeconds").toLong(),adapted.minutes)&&
      candidate.i("coordinatedSeconds")>(mapFallback?.first?.i("coordinatedSeconds")?:0)){
     mapFallback=candidate to rows.toList()
    }
   }
   accepted?:mapFallback?.let{(result,rows)->
    planned.addAll(rows)
    LongRoutineCompletion.complete(planner,result,q,adapted.minutes,if(q.s("equipment")=="gym")"gym" else "offline",
     category,adapted.experience.ordinal,localDate,policy,pace,planner.feedback(logs,date).strain)?:result
   }?:obj("items" to JSONArray(),"effective" to kind,"requested" to kind,
    "progressCategory" to category.code,"coordinatedAvailableMinutes" to adapted.minutes,
    "blocked" to "No se encontró una rutina compatible en el rango de ${adapted.minutes} min. Revisa el tiempo, el equipo o el grupo.")
  }
  if(reuseTodayPin && old!=null && date==today() && old.s("kind")==kind && old.s("progressCategory")==category?.code &&
   old.s("progressSettingsHash").isNotBlank() &&
   old.s("progressSettingsHash")==result.s("progressSettingsHash") &&
   old.s("mainCountNote")==result.s("mainCountNote") && old.i("coordinatorVersion")==1 &&
   old.o("coordinatedTimeline").toString()==result.o("coordinatedTimeline").toString() &&
   old.i("learnedEstimatedSeconds")==result.i("learnedEstimatedSeconds") &&
   old.a(LongRoutineCompletion.BEFORE).toString()==result.a(LongRoutineCompletion.BEFORE).toString() &&
   old.a(LongRoutineCompletion.AFTER).toString()==result.a(LongRoutineCompletion.AFTER).toString() &&
   old.a("items").toString()==result.a("items").toString())
   return old.copyJson().put("progressCatalogHash",result.s("progressCatalogHash"))
    .put("autoRoutineExtras",result.b("autoRoutineExtras"))
    .put("variedTimedComplements",result.b("variedTimedComplements"))
    .put("coordinatedWarmupSeconds",result.i("coordinatedWarmupSeconds"))
    .put("coordinatedAvailableMinutes",result.i("coordinatedAvailableMinutes"))
    .put("coordinatedTimeLimitedByDose",result.b("coordinatedTimeLimitedByDose"))
  val blocked=result.s("blocked")
  val title=when(category){
   null->"Descanso elegido"
   com.huntersystem.app.planning.Category.UPPER->"Tren superior"
   com.huntersystem.app.planning.Category.CENTRAL->"Tren central"
   com.huntersystem.app.planning.Category.LOWER->"Tren inferior"
   com.huntersystem.app.planning.Category.MOBILITY->"Movilidad"
   com.huntersystem.app.planning.Category.CARDIO->"Cardio"
  }
  return obj("date" to date,"kind" to kind,"scheduleChoice" to choice,
   "items" to result.a("items"),"tasks" to JSONArray(),
   "title" to title+(if(blocked.isNotBlank())" · requiere revisión" else ""),
   "dynamic381" to true,"unifiedPlanning" to true,"autoRoutineExtras" to result.b("autoRoutineExtras"),"variedTimedComplements" to result.b("variedTimedComplements"),"blocked381" to blocked,
   "progressCategory" to (category?.code?:"descanso"),
   "progressSettingsHash" to result.s("progressSettingsHash"),
   "progressCatalogHash" to result.s("progressCatalogHash"),
   "progressEquivalentFrom" to result.o("progressEquivalentFrom"),
   "planningNote" to result.s("planningNote","Plan local conservador."),
   "mainCountNote" to result.s("mainCountNote"),"coordinatorVersion" to 1,
   "coordinatedSeconds" to result.i("coordinatedSeconds"),
   "coordinatedWarmupSeconds" to result.i("coordinatedWarmupSeconds"),
   "learnedEstimatedSeconds" to result.i("learnedEstimatedSeconds"),
   "coordinatedAvailableMinutes" to result.i("coordinatedAvailableMinutes"),
   "coordinatedTimeLimitedByDose" to result.b("coordinatedTimeLimitedByDose"),"coordinatedTimeline" to result.o("coordinatedTimeline")).apply{
    if(result.b("longRoutineBalanced"))put("longRoutineBalanced",true).put(LongRoutineCompletion.BEFORE,result.a(LongRoutineCompletion.BEFORE).copyJson()).put(LongRoutineCompletion.AFTER,result.a(LongRoutineCompletion.AFTER).copyJson())
   }
 }
 private fun removeRetiredItems(day:JSONObject):JSONObject {
  if(activeLog(logs.optJSONObject(day.s("date"))))return day
  val items=day.a("items").objects()
  val available=items.filter{catalog.classification(it.s("id"))!=null}
  if(available.size==items.size)return day
  return day.copyJson().put("items",arr(available)).apply{remove("sourceSequence")}
 }
 fun refreshWeek(replanToday:Boolean=false,preserveTodayOnProfileSave:Boolean=false){if(profile==null||readError!=null)return;val monday=LocalDate.now().minusDays((LocalDate.now().dayOfWeek.value-1).toLong()).toString();val cycles=state.a("cycles");var c=cycles.objects().firstOrNull{it.s("start")==monday};if(c==null){c=obj("index" to cycles.length()+1,"start" to monday,"days" to JSONArray(),"reviews" to JSONArray());cycles.put(c);state.put("cycles",cycles)};val q=adjusted();val key="monarca-planner-v2|hunter-performance-intervals|main-count-v1|coordinator-time-v2-local-v1|auto-variety-v1|"+(if(q.s("trainingMode")=="routines")"timed-complements-v5-auto|" else "")+ExerciseUnitRevision.REVISION+"|"+(if(BodyMapRestrictions.hasSelection(q)||BodyMapRestrictions.invalid(q))"body-map-compatible-plan-v2|" else "")+planner.profileKey(q)+"|goals="+hash(coordinatorGoalText(today()).joinToString())+"|rank="+q.i("hunterXpRankIndex")+"|"+today()+"|"+hash(logs.toString()).toString(36)+"|"+MonarchProgressRepository(this).planningRevisionKey();if(c.s("nativeKey")==key&&!replanToday)return
  if(c.a("reviews").objects().lastOrNull()?.s("action")=="pausar")return
  val days=c.a("days").objects().associateBy{it.s("date")};val planned=allDays().filter{it.s("date")>=today()&&locked(it)&&!(replanToday&&it.s("date")==today())}.flatMap{d->d.a("items").objects().mapNotNull{x->catalog.byId[x.s("id")]?.let{PlanRow(d.s("date"),it.oldFamily,it.group,it.pattern,x.i("sets").coerceAtMost(6))}}}.toMutableList();val used=mutableSetOf<String>();val history=WeekHistory();val newDays=(0L..6L).mapNotNull{offset->val date=plus(monday,offset);val old=days[date];val d=when{
   // A missing past date has no plan to display. Do not create one during startup.
   date<today()->old?:return@mapNotNull null
   old==null->makeDayWithHistory(date,planned,used,true,history)
   replanToday&&date==today()->makeDayWithHistory(date,planned,used,false,history).also{archiveReplacedToday(date,old,it)}
   preserveTodayOnProfileSave&&date==today()->old
   locked(old)->removeRetiredItems(old)
   else->makeDayWithHistory(date,planned,used,true,history)
  };history.rememberDay(d);used+=d.a("items").objects().map{it.s("id")};d};c.put("days",arr(newDays));newDays.firstOrNull{it.s("date")==today()}?.let{
   MonarchProgressRepository(this).syncVolumeBlocks(LocalDate.parse(today()),it)
  };c.put("nativeKey",key);c.put("profile",profile!!.copyJson());c.put("dynamicVersion381","38.49");c.put("decision","Generación dinámica de sesiones: calendario, objetivo, historial y restricciones. Se conservan sesiones registradas.");save()
 }
 fun day(date:String)=allDays().firstOrNull{it.s("date")==date}?:previews.getOrPut(date){makeDay(date)}
 fun mutableDay(date:String):JSONObject{LocalDate.parse(date);allDays().firstOrNull{it.s("date")==date}?.let{return it};val start=LocalDate.parse(date).minusDays((LocalDate.parse(date).dayOfWeek.value-1).toLong()).toString();val cycles=state.a("cycles");var cycle=cycles.objects().firstOrNull{it.s("start")==start};if(cycle==null){cycle=obj("start" to start,"index" to cycles.length()+1,"days" to arr((0L..6L).map{day(plus(start,it)).copyJson()}));cycles.put(cycle);state.put("cycles",cycles)};return cycle.a("days").objects().first{it.s("date")==date}}
 fun log(date:String=today()):JSONObject{require(date==today()){ "El registro de series está disponible en la fecha de hoy" };logs.optJSONObject(date)?.let{return it};val l=createLogFromDay(date,day(date));val logs=state.o("logs");logs.put(date,l);state.put("logs",logs);save();return l}
 private fun createLogFromDay(date:String,d:JSONObject)=obj("date" to date,"coordinatorVersion" to d.i("coordinatorVersion"),"coordinatedAvailableMinutes" to d.i("coordinatedAvailableMinutes"),"kind" to d.s("kind"),"trainingGroup" to (GroupEvolution.sessionGroup(d,profile,catalog)?:""),"items" to arr(d.a("items").objects().map{x->(catalog.byId[x.s("id")]?.let{ExerciseUnitRevision.stampCurrent(x,it)}?:x.copyJson()).put("actual",arr((0 until x.i("sets")).map{idx->obj("done" to false,"value" to planner.seriesTarget(x,idx),"kg" to 0)}))}),"progressCategory" to d.a("items").objects().mapNotNull{
    if(it.b("cardioExtra"))null else catalog.classification(it.s("id"))?.category
   }.distinct().singleOrNull()?.code.orEmpty(),"missionTasks" to d.a("tasks").copyJson(),"complete" to false,"pain" to false,"notes" to "")
 fun toggleMission(date:String,index:Int){val l=log(date);require(!l.b("complete")&&!l.b("pain")){"La sesión está cerrada"};val x=l.a("items").getJSONObject(index);require(!x.b("archived")){x.s("archiveReason")};val e=catalog.byId[x.s("id")]?:error("Ejercicio desconocido");require(rules.compatibleWithMission(e,adjusted(),x)){"Revisa la compatibilidad del ejercicio en Perfil"};x.put("missionState",!x.b("missionState"));x.put("progressStatus",if(x.b("missionState"))"COMPLETED" else "PENDING");save()}
 fun setMissionStatus(date:String,index:Int,status:com.huntersystem.app.planning.ParticipationStatus,note:String?=null){
  val l=log(date)
  require(!l.b("complete")&&!l.b("pain")){"Sesión cerrada"}
  val item=l.a("items").getJSONObject(index)
  if(status==com.huntersystem.app.planning.ParticipationStatus.COMPLETED){
   require(!item.b("archived")){"Ejercicio archivado"}
   val e=catalog.byId[item.s("id")]?:error("Ejercicio no disponible")
   require(rules.compatibleWithMission(e,adjusted(),item)){"Revisa las restricciones del perfil"}
  }
  item.put("progressStatus",status.name)
  item.put("missionState",status==com.huntersystem.app.planning.ParticipationStatus.COMPLETED)
  if(note!=null)item.put("progressNote",note.take(1000))
  save()
 }
 fun toggleTask(date:String,index:Int){val l=log(date);require(!l.b("complete")&&!l.b("pain"));val x=l.a("missionTasks").getJSONObject(index);x.put("done",!x.b("done"));save()}
 /**
  * Direct completion toggle. Keep the previous explicitly recorded series in
  * an inactive undo snapshot, not as current load/volume evidence. Re-marking
  * restores that exact dose/context; a new mark records planned dose and unknown kg.
  */
 internal fun toggleRecordedSet(date:String,itemIndex:Int,setIndex:Int) {
  val item=log(date).a("items").getJSONObject(itemIndex)
  val e=catalog.byId[item.s("id")]?:error("Ejercicio desconocido")
  val existing=item.a("actual").optJSONObject(setIndex)
  val done=existing?.b("done")==true
  val snapshot=if(done)null else existing?.optJSONObject("manualSeriesUndoV1")
  val retained=snapshot?.takeIf{
   it.b("done")&&it.n("value")>0&&it.n("value")<=(if(item.s("unit",e.unit)=="sec")3600.0 else 300.0)
  }?.takeIf{it.n("kg") in 0.0..200.0}
  confirmSet(date,itemIndex,setIndex,
   retained?.n("value")?:planner.seriesTarget(item,setIndex).toDouble(),
   if(e.recordsExternalLoad)retained?.n("kg")?:0.0 else 0.0,
   done=!done,retainToggleActual=true)
 }
 fun confirmSet(date:String,itemIndex:Int,setIndex:Int,value:Double,kg:Double,done:Boolean=true,
                loadEquipment:String?=null,nextAvailableKg:Double?=null,retainToggleActual:Boolean=false){
  val l=log(date)
  require(!l.b("complete")&&!l.b("pain")){"La sesión está cerrada"}
  val x=l.a("items").getJSONObject(itemIndex)
  require(!x.b("archived")){x.s("archiveReason")}
  val e=catalog.byId[x.s("id")]?:error("Ejercicio desconocido")
  require(rules.compatibleWithMission(e,adjusted(),x)){"Revisa la compatibilidad del ejercicio en Perfil"}
  require(value.isFinite()&&value>0&&value<=if(x.s("unit",e.unit)=="sec")3600 else 300)
  require(kg.isFinite()&&kg in 0.0..200.0)
  val actual=x.a("actual")
  require(setIndex in 0 until x.i("sets"))
  val previous=actual.optJSONObject(setIndex)
  val retained=if(retainToggleActual&&done)previous?.optJSONObject("manualSeriesUndoV1")?.takeIf{
   it.b("done")&&it.n("value")==value&&it.n("kg")==kg
  }else null
  val record=retained?.copyJson()?.apply{remove("manualSeriesUndoV1")}
   ?:obj("done" to done,"value" to value,"kg" to if(e.recordsExternalLoad)kg else 0)
  if(retainToggleActual&&!done&&previous?.b("done")==true){
   val snapshot=previous.copyJson().apply{remove("manualSeriesUndoV1")}
   record.put("manualSeriesUndoV1",snapshot)
  }
  NativeLoadReferences.record(record,e,loadEquipment,nextAvailableKg)
  actual.put(setIndex,record)
  x.put("actual",actual)
  if(done&&x.s("progressStatus")=="SKIPPED")x.put("progressStatus","PENDING")
  save()
 }
 /** Completa únicamente las series pendientes del ejercicio que muestra la guía. */
 @Synchronized internal fun completeGuidedExercise(date:String,itemIndex:Int,expectedId:String,confirmedKg:Double?, paceMillis:Long?=null, paceSetIndex:Int?=null){
  require(date==today()){"El registro guiado solo está disponible para hoy"}
  val all=logs
  val previous=all.optJSONObject(date)
  val work=previous?.copyJson()?:createLogFromDay(date,day(date))
  require(!work.b("complete")&&!work.b("pain")){"La sesión está cerrada"}
  val item=work.a("items").optJSONObject(itemIndex)?:error("El ejercicio ya no está en la sesión")
  require(item.s("id")==expectedId&&!item.b("archived")){"La sesión cambió; vuelve a abrir la guía"}
  val e=catalog.byId[expectedId]?:error("Ejercicio desconocido")
  require(rules.compatibleWithMission(e,adjusted(),item)){"Revisa la compatibilidad del ejercicio en Perfil"}
  val sets=item.i("sets")
  val actual=item.a("actual")
  require(sets>0){"No hay series programadas"}
  val pending=(0 until sets).filterNot{actual.optJSONObject(it)?.b("done")==true}
  if(pending.isEmpty())return
  val amounts=pending.associateWith { planner.seriesTarget(item,it) }
  require(amounts.values.all { it in 1..(if(item.s("unit",e.unit)=="sec")3600 else 300) }){
   "La cantidad programada no es válida"
  }
  val weighted=guidedExerciseNeedsLoad(e)
  if(weighted)require(confirmedKg!=null&&confirmedKg.isFinite()&&confirmedKg>0&&confirmedKg<=200){
   "Indica la carga realmente utilizada en kg antes de registrar."
  }
  for(idx in pending){
   val row=obj("done" to true,"value" to amounts.getValue(idx),"kg" to if(weighted)confirmedKg else 0)
   NativeLoadReferences.record(row,e,null,null)
   // A single measured, confirmed and unweighted set is comparable without guessing.
   if(pending.size==1 && idx==paceSetIndex && !weighted && item.s("unit",e.unit)=="reps" && paceMillis!=null && !work.b("fatigue")){
    val seconds=planner.workSeconds(e,item.copyJson().put("target",amounts.getValue(idx)))
    if(seconds in 3..300 && paceMillis in (seconds*500L)..(seconds*2000L))
     row.put("guidedPaceV1",obj("nominal" to seconds,"elapsed" to paceMillis))
   }
   actual.put(idx,row)
  }
  item.put("actual",actual)
  if(item.s("progressStatus")=="SKIPPED")item.put("progressStatus","PENDING")
  all.put(date,work)
  state.put("logs",all)
  try{save()}catch(error:Exception){if(previous==null)all.remove(date) else all.put(date,previous);throw error}
 }
 // Un solo formulario y camino de guardado para registro parcial y cierre.
 // Las valoraciones específicas antiguas se conservan, pero no se vuelven a pedir.
 fun saveSessionSurvey(date:String,rpe:Int,notes:String,fatigue:Boolean){
  require(rpe in 0..10)
  val l=log(date)
  require(!l.b("complete")&&!l.b("pain")){"La sesión está cerrada"}
  l.put("fatigue",fatigue)
  feedback(date,rpe,notes)
 }
 fun feedback(date:String,rpe:Int,notes:String,categoryRatings:JSONObject?=null){
  require(rpe in 0..10)
  val l=log(date)
  l.put("notes",notes.take(3000))
  if(categoryRatings!=null){
   val allowed=MonarchLegacyHistory.categoriesWithWork(l,catalog)
   val ratings=JSONObject()
   for(category in allowed){
    val value=categoryRatings.n(category.code)
    if(value in 1.0..10.0&&value==value.toInt().toDouble())ratings.put(category.code,value.toInt())
   }
   if(ratings.length()==0)l.remove(MonarchLegacyHistory.CATEGORY_EFFORTS)
   else l.put(MonarchLegacyHistory.CATEGORY_EFFORTS,ratings)
  }
  if(rpe==0){
   l.remove("rpe")
   l.remove("globalRpe")
   l.remove("categoryRpe")
  }else{
   l.put("rpe",rpe)
   l.put("globalRpe",rpe)
   val categories=l.a("items").objects().filterNot{it.b("archived")}.mapNotNull{
    catalog.classification(it.s("id"))?.category
   }.distinct()
   val category=categories.singleOrNull()
   if(category==null)l.remove("categoryRpe") else l.put("categoryRpe",category.code)
  }
  save()
 }
 fun interruptSession(date:String){
  val l=log(date)
  require(!l.b("complete")&&!l.b("pain")){"La sesión está cerrada"}
  l.put("interrupted",true)
  save()
 }
 fun canFinish(date:String):Boolean {
  val l=logs.optJSONObject(date)?:return false
  return date==today()&&!l.b("complete")&&!l.b("pain")&&l.a("items").objects().all{
   it.b("archived")||it.s("progressStatus")=="SKIPPED"||it.b("missionState")||it.b("selfReported")||
    it.a("actual").objects().count{a->a.b("done")}>=it.i("sets")
  }&&l.a("missionTasks").objects().all{it.b("done")}
 }
 internal fun finishWithSurvey(date:String,answer:ProgressSurveyAnswer):Boolean=synchronized(this){
  val l=log(date)
  if(l.b("complete"))return@synchronized false
  require(canFinish(date)){"Completa los objetivos o registra las series pendientes"}
  val survey=ProgressSurvey.encodeCoordinatedDaily(l,catalog,answer)
  val before=l.copyJson()
  val legacy=obj(*listOf("rpe","globalRpe","categoryRpe",MonarchLegacyHistory.CATEGORY_EFFORTS)
   .filter{l.has(it)}.map{it to l.opt(it)}.toTypedArray())
  if(legacy.length()>0)survey.put("previousFeedback",legacy)
  l.put(ProgressSurvey.KEY,survey)
  l.put("notes",survey.s("notes")).put("fatigue",survey.b("fatigue"))
  val overall=survey.i("global")
  l.remove("categoryRpe") // Explicit category ratings are derived from actual distinct variants.
  if(overall in 1..10)l.put("rpe",overall).put("globalRpe",overall)
  else {l.remove("rpe");l.remove("globalRpe")}
  val categories=survey.o("categories")
  if(categories.length()>0)l.put(MonarchLegacyHistory.CATEGORY_EFFORTS,categories)
  else l.remove(MonarchLegacyHistory.CATEGORY_EFFORTS)
  val oldPlanning=state.optJSONObject("monarcaPlanningV2")
  val oldXp=state.optJSONObject("hunterXpV1")
  try{
   awardDailyXp(date,l)
   l.put("complete",true).put("trainingGroup",GroupEvolution.logGroup(l,profile,catalog)?:"")
    .put("finishedAt",java.time.Instant.now().toString())
   MonarchProgressRepository(this).confirmedSurveyVolumes(LocalDate.parse(date),l)?.let{
    state.put("monarcaPlanningV2",it)
   }
   save()
  }catch(e:Exception){
   logs.put(date,before)
   restoreHunterXp(oldXp)
   if(oldPlanning==null)state.remove("monarcaPlanningV2") else state.put("monarcaPlanningV2",oldPlanning)
   throw e
  }
  refreshWeek()
  true
 }
 @Synchronized fun finish(date:String){
  val l=log(date);require(canFinish(date)){"Completa los objetivos o registra las series pendientes"}
  val before=l.copyJson();val oldXp=state.optJSONObject("hunterXpV1")
  try{
   awardDailyXp(date,l)
   l.put("complete",true);l.put("trainingGroup",GroupEvolution.logGroup(l,profile,catalog)?:"")
   l.put("finishedAt",java.time.Instant.now().toString());save()
  }catch(e:Exception){logs.put(date,before);restoreHunterXp(oldXp);throw e}
  refreshWeek()
 }
 fun pain(date:String,notes:String){val l=log(date);require(!l.b("complete"));l.put("pain",true);l.put("notes",notes.take(3000));save()}
 fun assign(routine:JSONObject,date:String){
  require(!routine.s("id").startsWith("monarca-routine-")){"Las rutinas opcionales se ejecutan desde su guía"}
  require(date>=today()){ "No se pueden sustituir días pasados" };require(!activeLog(logs.optJSONObject(date))){"Este día ya tiene actividad registrada"};val p=adjusted();require(rules.gate(p).ok);val items=routine.a("items").objects();require(items.isNotEmpty()&&items.all{item->catalog.classification(item.s("id"))!=null && catalog.byId[item.s("id")]?.let{e->rules.compatibleWithMission(e,p,item)}==true}){"Revisa compatibilidad y equipo en Perfil"};val d=mutableDay(date);d.put("items",arr(items.map{item->ExerciseUnitRevision.stampCurrent(item,catalog.byId.getValue(item.s("id")))}));d.put("kind",when(routine.s("category")){"Cardio"->"cardio";"Movilidad"->"recovery";"Mixta"->"mixed";else->"strength"});d.put("title",routine.s("name"));d.put("routineId",routine.s("id"));d.put("autoRoutineExtras",routine.b("autoRoutineExtras"));d.put("coordinatedWarmupSeconds",routine.i("coordinatedWarmupSeconds"));d.put("customized",true);d.remove("longRoutineBalanced");d.remove(LongRoutineCompletion.BEFORE);d.remove(LongRoutineCompletion.AFTER);d.put("tasks",JSONArray());routine.optJSONObject("sourceSequence")?.let{d.put("sourceSequence",it.copyJson())};val logs=state.o("logs");logs.remove(date);state.put("logs",logs);save()}
 /**
  * Replace only a pristine log created by opening Registro, not actual history.
  * A guided cursor, XP award/legacy credit, or any changed/unknown log field
  * is evidence to preserve. JSON comparison ignores key insertion order only.
  */
 internal fun canCustomizeMission(date:String):Boolean {
  if(date<today())return false
  val current=logs.optJSONObject(date)
  if(activeLog(current)||state.o("guidedSessions").has(date))return false
  val ledger=state.o("hunterXpV1")
  val rewardKey="daily:$date"
  if(ledger.o("awards").has(rewardKey)||ledger.o("legacyOpenCredits").i(rewardKey)>0)return false
  if(current==null)return true
  return sameUnstartedJson(current,createLogFromDay(date,day(date)))
 }
 private fun sameUnstartedJson(a:Any?,b:Any?):Boolean = when {
  a is JSONObject && b is JSONObject -> a.length()==b.length()&&
    a.entries().all{(key,value)->b.has(key)&&sameUnstartedJson(value,b.opt(key))}
  a is JSONArray && b is JSONArray -> a.length()==b.length()&&
    (0 until a.length()).all{sameUnstartedJson(a.opt(it),b.opt(it))}
  a is Number && b is Number -> a.toDouble()==b.toDouble()
  else -> a==b
 }
 fun customize(date:String,items:List<JSONObject>,tasks:List<String>,title:String){require(canCustomizeMission(date)){"No se puede sustituir una sesión con actividad"};require(items.all{catalog.classification(it.s("id"))!=null && catalog.byId[it.s("id")]?.let{e->rules.compatible(e,adjusted())}==true}){"Revisa las restricciones del perfil"};val d=mutableDay(date);
  // A manually populated rest day is an intentional workout for this date only.
  // Keep the user's title, other days/profile, and the existing safety/log gates.
  if(d.s("kind")=="rest"&&items.isNotEmpty()){
   val categories=items.mapNotNull{catalog.classification(it.s("id"))?.category}.distinct()
   val category=categories.singleOrNull()
   d.put("kind",when(category){
    com.huntersystem.app.planning.Category.CARDIO->"cardio"
    com.huntersystem.app.planning.Category.MOBILITY->"recovery"
    null->"mixed"
    else->"strength"
   })
   if(category!=null)d.put("progressCategory",category.code) else d.remove("progressCategory")
  }
  d.put("items",arr(items.map{item->ExerciseUnitRevision.stampCurrent(item,catalog.byId.getValue(item.s("id")))}));d.put("tasks",arr(tasks.filter{it.isNotBlank()}.mapIndexed{i,t->obj("id" to "custom-$i","text" to t.take(300),"done" to false)}));d.put("customized",true);d.remove("autoRoutineExtras");d.remove("longRoutineBalanced");d.remove(LongRoutineCompletion.BEFORE);d.remove(LongRoutineCompletion.AFTER);d.put("title",title.take(160));d.remove("blocked381");
  // The old snapshot is provably the initial empty log; the new plan will
  // create its own log lazily on the next explicit recording action.
  val pendingLogs=state.o("logs")
  if(pendingLogs.has(date)){pendingLogs.remove(date);state.put("logs",pendingLogs)}
  save()}
 fun fraction(l:JSONObject?):Double{if(l==null)return 0.0;val tasks=l.a("missionTasks").objects();val items=l.a("items").objects();val total=tasks.size+items.size;if(total==0)return 0.0;return (tasks.count{it.b("done")}.toDouble()+items.sumOf{x->if(x.b("archived")||x.s("progressStatus")=="SKIPPED")0.0 else if(MonarchLegacyHistory.completed(x))1.0 else min(1.0,x.a("actual").objects().count{it.b("done")}.toDouble()/max(1,x.i("sets")))} )/total}
 fun stats():JSONObject{val entries=logs.entries().filter{it.first<=today()}.mapNotNull{(d,l)->(l as? JSONObject)?.let{d to it}};val completed=entries.filter{it.second.b("complete")&&
   it.second.a("items").objects().any(MonarchLegacyHistory::completed)};var series=0;var reps=0.0;var seconds=0.0;var volume=0.0;var exercises=0
  for(l in entries.map{it.second}+replannedSessionLogs())for(x in l.a("items").objects()){val e=catalog.byId[x.s("id")]?:continue;var count=0;for(a in x.a("actual").objects())if(a.b("done")){series++;count++;val n=a.n("value")*(if(e.sides&&(x.s("side").isBlank()||x.s("side")=="both"))2 else 1);if(x.s("unit",e.unit)=="sec")seconds+=n else{reps+=n;volume+=n*a.n("kg")}};if(count>0)exercises++}
  val dates=completed.map{it.first}.toSet();var cursor=if(today() in dates)today() else plus(today(),-1);var streak=0;while(cursor in dates){streak++;cursor=plus(cursor,-1)};val xp=hunterXp();return obj("days" to completed.size,"series" to series,"reps" to reps,"seconds" to seconds,"volume" to volume,"exerciseCount" to exercises,"streak" to streak,"xp" to xp,"rank" to RankXp.rank(xp),"nextRankXp" to RankXp.nextThreshold(xp),"level" to 1+5*RankXp.rankIndex(xp))
 }
 internal fun coordinatedTrainingProfile(on:LocalDate)=MonarchProfileAdapter.from(this)?.let{plan->
  val text=(listOf(plan.customGoal)+coordinatorGoalText(on.toString()))
   .filter{it.isNotBlank()}.joinToString(". ")
  plan.copy(customGoal=text)
 }
 // Active goals influence choice as affinity, never as clearance or a deadline-based volume multiplier.
 private fun coordinatorGoalText(on:String):List<String> = state.a("goals").objects().filter{goal->
  goal.a("dates").length()==0 && (goal.s("targetDate").isBlank()||goal.s("targetDate")>=on)
 }.map{it.s("title",it.s("text"))}.filter{it.isNotBlank()}.take(6)
 /** The deadline is display metadata only; historical check-ins and recurrence stay intact. */
 fun savePersonalGoal(id:String,title:String,targetDate:LocalDate?){
  val clean=title.trim().take(200)
  require(clean.isNotBlank()){"Escribe qué quieres lograr."}
  val goals=state.a("goals")
  val goal=if(id.isBlank()){
   obj("id" to "goal-"+java.util.UUID.randomUUID(),"repeat" to "once","dates" to JSONArray())
    .also{goals.put(it)}
  } else goals.objects().first{it.s("id")==id}
  goal.put("title",clean).put("text",clean)
   .put("horizon",if(targetDate==null)"long_term" else "dated")
  if(targetDate==null)goal.remove("targetDate") else goal.put("targetDate",targetDate.toString())
  state.put("goals",goals)
  save()
  refreshWeek()
 }
 fun toggleGoal(id:String,date:String=today()){val g=state.a("goals").objects().first{it.s("id")==id};val dates=g.a("dates").strings().toMutableSet();if(!dates.add(date))dates.remove(date);g.put("dates",arr(dates));save();refreshWeek()}
 fun removeGoal(id:String){state.put("goals",arr(state.a("goals").objects().filter{it.s("id")!=id}));save();refreshWeek()}
 fun review(action:String){
  require(action in listOf("mantener","reducir","pausar"))
  val c=state.a("cycles").objects().lastOrNull()?:return
  val rs=c.a("reviews");rs.put(obj("date" to today(),"action" to action));c.put("reviews",rs)
  for(d in c.a("days").objects().filter{it.s("date")>=today()&&!locked(it)}){
   if(action=="pausar"){d.put("items",JSONArray());d.put("kind","rest");d.put("title","Revisión de indicaciones");d.put("tasks",arr(listOf(obj("id" to "coach-review","text" to "Revisar el dolor y las indicaciones antes de volver a entrenar","done" to false))))}
   else if(action=="reducir"){for(x in d.a("items").objects()){val e=catalog.byId[x.s("id")]?:continue;x.put("target",max(if(e.unit=="sec")1 else 1,floor(x.n("target")*.8).toInt()))};d.put("reviewReducedNative",true)}
  }
  if(action=="mantener")c.remove("nativeKey")
  save();if(action=="mantener")refreshWeek()
 }

}
object HunterRepository{@Volatile private var instance:NativeStore?=null;fun get(context:Context):NativeStore=instance?:synchronized(this){instance?:NativeStore(context.applicationContext).also{instance=it}}}

/** Cardio equipment and mobility props do not imply measured external load. */
internal fun guidedExerciseNeedsLoad(exercise:Exercise):Boolean = exercise.recordsExternalLoad &&
 (exercise.raw.b("recordExternalLoad") || exercise.type !in setOf("cardio","mobility","movilidad"))
