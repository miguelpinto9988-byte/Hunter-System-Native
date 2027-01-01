package com.huntersystem.app

import com.huntersystem.app.planning.*
import org.json.JSONObject
import org.json.JSONArray
import java.time.LocalDate
import kotlin.math.*

data class Feedback(val strain:Boolean,val avg:Double,val adherence:Double,val completed:Int,val canProgress:Boolean)
class Planner(val catalog:Catalog,val rules:Rules){
 private val routineEvidence by lazy { RoutineEvidenceBank(catalog::text,catalog::openBinary) }
 // Instrumentation can verify usage; this is never serialized or shown in the UI.
 internal data class EvidenceUse(val sources:Set<String>,val scoreChanges:Map<String,Int>,val orderChanged:Boolean)
 internal var observeEvidence:((EvidenceUse)->Unit)?=null
 private fun observeEvidence(hits:List<RoutineEvidenceBank.Hit>,scores:Map<String,Int>,changed:Boolean) {
  observeEvidence?.invoke(EvidenceUse(hits.map{it.id}.toSet(),scores.toMap(),changed))
 }
 private fun primaryBeforeAccessory(rows:List<JSONObject>,active:Boolean):List<JSONObject> =
  if(!active)rows else rows.sortedBy { if(catalog.byId[it.s("id")]?.role=="primary")0 else 1 }

 // Un solo adaptador del catálogo por configuración; evita reanalizar los
 // ejercicios elegibles al dibujar siete días del mismo calendario.
 private var cachedPlanningKey:String?=null
 private var cachedPlanningSource:MonarchActivitySource?=null
 @Synchronized internal fun planningSource(p:JSONObject):MonarchActivitySource {
  val key=profileKey(p)
  val previous=cachedPlanningSource
  if(key==cachedPlanningKey&&previous!=null)return previous
  val source=MonarchActivitySource(catalog,rules,p.copyJson())
  cachedPlanningSource=source
  cachedPlanningKey=key
  return source
 }
 val fields=listOf("dumbbellsAvailable","bodyAvailable","dumbbellWeightsKg","goal","profileObjective","goalGroup","finalGoal","finalTarget","focus","difficulty","experience","equipment","gymEquipment23","bench","step","minutes","frequency","dailyMissions","routineExerciseCount","automaticRoutineCount","trainingMode","trainingScale","weekPlan","weekFocus","injuries","restrictions","physicalLimits",BodyMapRestrictions.KEY,"preferences","optionalFiltersEnabled","optionalTrainingFilters","health","limits","preferredTrainer","load","restSeconds","materials46","capabilities46","dynamicRequestedFocus3847","weeklyCategories","weekCategories","custom_goal","intensityPreference","blockMode22")
 fun profileKey(p:JSONObject)=hash(arr(fields.map{arr(listOf(it,p.opt(it)))}).toString()).toString(36)
 fun recent(logs:JSONObject,date:String,days:Long)=logs.entries().mapNotNull{(d,l)->if(d<date&&d>=plus(date,-days)&&l is JSONObject)d to l else null}
 fun feedback(logs:JSONObject,date:String):Feedback{val rows=recent(logs,date,7);val done=rows.map{it.second}.filter{it.b("complete")&&!it.b("pain")&&!it.b("manual")};val efforts=done.map{it.n("rpe")}.filter{it in 1.0..10.0};val avg=if(efforts.isEmpty())0.0 else efforts.average();val strain=recent(logs,date,14).any{(_,l)->l.b("pain")||l.b("fatigue")||l.n("rpe")>=8};val adherence=if(rows.isEmpty())0.0 else done.size.toDouble()/rows.size;return Feedback(strain,avg,adherence,done.size,done.size>=2&&adherence>=.8&&avg>0&&avg<=7&&!strain)}
 fun rest(p:JSONObject)=p.i("restSeconds").takeIf{it in listOf(30,60,90)}?:listOf(30,60,90)[level(p)]
 fun cap(e:Exercise,p:JSONObject,item:JSONObject,logs:JSONObject=JSONObject(),date:String=today(),status:Gate=rules.gate(p),fb:Feedback=feedback(logs,date)):JSONObject{
  val c=e.raw.optJSONObject("doseCap46")?:return item;val out=item.copyJson();val scale=p.n("trainingScale",1.0).coerceIn(.25,1.0);val risky=rules.active(p)||status.reduced||fb.strain||recent(logs,date,14).any{(_,l)->l.b("pain")}
  // Los límites originales admiten reducción, nunca incremento implícito
  // por completar días o registrar RPE bajo. Solo un perfil numérico validado
  // puede proponer una referencia opcional fuera de la sesión automática.
  var ceiling=max(1,floor(c.n("target")*scale).toInt())
  val start=max(1,floor(c.n("initial")*scale).toInt())
  ceiling=min(ceiling,start)
  out.put("target",out.i("target",start).coerceIn(1,ceiling));out.put("sets",out.i("sets",1).coerceIn(1,if(risky)1 else c.i("sets",1)));out.put("rest",max(c.i("rest"),out.i("rest")).coerceAtMost(90));out.put("catalog46",true);out.put("noAutoLoad",out.b("noAutoLoad")||risky||e.raw.b("highSkill46"));out.put("safetyNote",listOf(out.s("safetyNote"),e.raw.a("restrictions46").strings().joinToString(" ")).filter{it.isNotBlank()}.joinToString(" "));return out
 }
 fun load(logs:JSONObject,date:String):Triple<Map<String,Int>,Map<String,Int>,Map<String,Int>>{val groups=mutableMapOf<String,Int>();val patterns=mutableMapOf<String,Int>();val ids=mutableMapOf<String,Int>();for((_,l) in recent(logs,date,7)){if(l.b("pain"))continue;for(x in l.a("items").objects()){val n=x.a("actual").objects().count{it.b("done")};val e=catalog.byId[x.s("id")]?:continue;if(n>0){groups[e.group]=(groups[e.group]?:0)+n;patterns[e.pattern]=(patterns[e.pattern]?:0)+n;ids[e.oldFamily]=(ids[e.oldFamily]?:0)+n}}};return Triple(groups,patterns,ids)}
 fun supportScore(e:Exercise,p:JSONObject):Int{val affected=rules.injuries(p).map{it.s("zone")};if(affected.isEmpty())return 0;var s=0;if(affected.any{it in listOf("hip","knee","ankle")}){if(e.raw.b("seated"))s+=12;if(e.group in listOf("Brazos","Pecho","Espalda","Hombros"))s+=4};if(affected.any{it in listOf("neck","shoulder","elbow","wrist")}&&e.group in listOf("Piernas","Cadera"))s+=6;if("back" in affected&&e.raw.b("seated"))s+=5;if(e.raw.s("impact")=="Con saltos"||e.equipment in listOf("db","gym")||"db" in e.raw.a("requirements").strings())s-=4;return s}
 /**
  * ÚNICA selección de ejercicios para misiones y sesiones históricas.
  * Las políticas técnicas filtran variantes; la dosificación/reproductor
  * siguen siendo los de Planner y Rules. No se escribe otro plan en paralelo.
  */
 fun choose(p:JSONObject,kind:String,seed:String,logs:JSONObject=JSONObject(),
            date:String=today(),usedBases:Set<String> = emptySet(),
            planned:MutableList<PlanRow> = mutableListOf(),weekIndex:Int=0,
            trainingProfile:com.huntersystem.app.planning.TrainingProfile?=null,
            observations:List<com.huntersystem.app.planning.EffortObservation>?=null,
            phases:Map<com.huntersystem.app.planning.Category,com.huntersystem.app.planning.TechnicalPhase> = emptyMap(),
            pinned:DailyMission?=null,
            participation:List<Participation> = emptyList(),
            interruptions:List<SessionInterruption> = MonarchLegacyHistory.interruptions(logs,catalog),
            learnedPace:Map<String,Double> = emptyMap(), learnedPriorities:Map<String,Int> = emptyMap(),
            timedSearchTrace:((String)->Unit)?=null,
            timingAvailability:((Set<Pair<Int,Int>>)->Unit)?=null,
            varietyPenalties:Map<String,Int> = emptyMap()):JSONObject{
  val gate=rules.gate(p)
  if(!gate.ok)return obj("items" to JSONArray(),"blocked" to gate.reason,"requested" to kind)
  if(kind=="rest")return obj("items" to JSONArray(),"effective" to "rest","requested" to "rest",
   "progressCategory" to "descanso")
  val localDate=runCatching{java.time.LocalDate.parse(date)}.getOrNull()
   ?:return obj("items" to JSONArray(),"blocked" to "Fecha no válida","requested" to kind)
  val baseProfile=trainingProfile?:MonarchProfileAdapter.from(p,localDate)
   ?:return obj("items" to JSONArray(),"blocked" to "Perfil de planificación incompleto","requested" to kind)
  val current=baseProfile.category(localDate)
  if(trainingProfile!=null&&current==null)return obj("items" to JSONArray(),
   "effective" to "rest","requested" to kind,"progressCategory" to "descanso",
   "planningNote" to "Descanso programado.")
  val focus=p.s("dynamicRequestedFocus3847").takeIf{it in listOf("upper","core","lower")}
   ?:p.a("weekFocus").optString(weekday(date),"upper")
  val requested=(if(trainingProfile!=null)current else when(kind){
   "cardio"->com.huntersystem.app.planning.Category.CARDIO
   "recovery","mobility"->com.huntersystem.app.planning.Category.MOBILITY
   "strength"->if(current in listOf(com.huntersystem.app.planning.Category.UPPER,
     com.huntersystem.app.planning.Category.CENTRAL,
     com.huntersystem.app.planning.Category.LOWER))current
     else com.huntersystem.app.planning.CategoryMapper.normalize(focus)
   else->current
  })?:return obj("items" to JSONArray(),"effective" to "rest","requested" to kind)
  val index=localDate.dayOfWeek.value-1
  val week=baseProfile.weekly.toMutableList()
  week[index]=requested.ordinal
  val baseline=baseProfile.experience.ordinal
  val rankLevel=if(gate.reduced||rules.active(p)) baseline else RankXp.trainingLevel(baseline,p.i("hunterXpRankIndex"))
  val challenges=trainingProfile!=null && baseProfile.mode=="misiones" && p.s("trainingMode")=="challenges"
  // This value has no bearing on the mission; normalize the inactive field
  // so a duration previously saved in Rutinas cannot reseed daily missions.
  val profile=baseProfile.copy(weekly=week,experience=Experience.values()[rankLevel],
   minutes=if(challenges)20 else baseProfile.minutes)
  val doseProfile=p.copyJson().put("difficulty",listOf("basic","intermediate","advanced")[rankLevel])
  val source=planningSource(p)
  val history=observations?:MonarchLegacyHistory.efforts(logs,catalog)
  val lastUse=mutableMapOf<String, String>()
  for((day,log) in recent(logs,date,21)) {
   if(!log.b("complete"))continue
   for(item in log.a("items").objects()) {
    val id=item.s("id")
    if(catalog.byId[id]==null)continue
    if(day>(lastUse[id]?:""))lastUse[id]=day
   }
  }
  val preferences=TrainingSessionCoordinator.movementPreferences(localDate,
   participation.filter{it.category==requested})
  val load=load(logs,date)
  val categoryEffort=CategoryEffortPolicy.latest(history,localDate,requested)
  val anchorIds=if(trainingProfile!=null && kind=="strength" && categoryEffort?.completed==true &&
      !categoryEffort.interrupted && categoryEffort.rpe in 1..7)
    logs.o(categoryEffort.date.toString()).a("items").objects()
     .filter{!it.b("archived")&&it.a("actual").objects().any{row->row.b("done")}}
     .map{it.s("id")}.toSet() else emptySet()
  val evidence=if(kind=="strength" && !challenges && trainingProfile!=null && usesAutomaticRoutineCount(p))
   routineEvidence.forRoutine(p.i("age"),profile.primaryGoal,profile.rounds) else emptyList()
  val evidenceActions=evidence.flatMap{it.actions}.toSet()
  val evidencePriority=if(evidenceActions.isEmpty())emptyMap() else source.all().asSequence()
   .filter{it.category==requested}.mapNotNull{item->
    val e=catalog.byId[item.id]?:return@mapNotNull null
    val primary=if("prefer_main_patterns" in evidenceActions&&e.role=="primary")3 else 0
    val variation=if("prefer_equivalent_variants" in evidenceActions&&item.id !in anchorIds&&
     item.technicalLevel<=1&&lastUse[item.id]!=null)2 else 0
    (primary+variation).takeIf{it>0}?.let{item.id to it}
   }.toMap()
  val group=when(requested){
   com.huntersystem.app.planning.Category.UPPER->"upper"
   com.huntersystem.app.planning.Category.CENTRAL->"core"
   com.huntersystem.app.planning.Category.LOWER->"lower"
   com.huntersystem.app.planning.Category.MOBILITY->"mobility"
   com.huntersystem.app.planning.Category.CARDIO->"cardio"
  }
  val groupFeedback=GroupEvolution.feedback(logs,date,group,p,catalog)
  val advanced=kind=="strength" && !groupFeedback.strain && advancedProfile(p,baseProfile) && !rules.reduced(p,gate) &&
   CategoryEffortPolicy.decide(history,localDate,requested,interruptions) !in
    setOf(Adaptation.REDUCE_TWO,Adaptation.RECOVER_ONE)
  val priority=source.all().associate{item->
   val e=catalog.byId[item.id]
   item.id to if(e==null)0 else (
    -min(24,(load.first[e.group]?:0)*2)
    -min(15,(load.second[e.pattern]?:0)*2)
    -min(25,(load.third[e.oldFamily]?:0)*7)
    -(lastUse[item.id]?.let{(30-distance(it,date).toInt()).coerceAtLeast(0)}?:0)
    -min(20,planned.filter{distance(it.date,date)<=6&&it.group==e.group}.sumOf{it.sets}*2)
    +((if(challenges)null else learnedPriorities[e.id])?:preferences[e.id]?:0)
    -(varietyPenalties[if(profile.mode=="rutinas")item.routineFamilyId else item.familyId]
      ?:varietyPenalties[item.id]?:0)
    +supportScore(e,p)
    +(if(advanced) MilitaryTraining.priority(e,requested) else 0)
    +(rules.score(e,p,kind,emptyList())/5.0).coerceIn(-25.0,25.0).roundToInt()
   ).coerceIn(-90,65) + (evidencePriority[item.id]?:0) + if(item.id in anchorIds) 155 else 0
  }
  val bodyMapSelected=BodyMapRestrictions.hasSelection(p)
  // The coordinator sometimes offers one technical step above a basic level.
  // With mapped symptoms keep every candidate at the actual profile level,
  // both during selection and after a pinned/rotated movement is resolved.
  fun mapLevelEligible(item:ActivityMetadata):Boolean = !bodyMapSelected ||
   (item.technicalLevel<=rankLevel+1 && catalog.byId[item.id]?.let{
    rules.compatible(it,p,maxPlanningLevel=rankLevel)}==true)
  val routineFamilies=profile.mode=="rutinas"
  val usedKeys=if(routineFamilies)source.all().asSequence().filter{it.id in usedBases}
   .map{it.routineFamilyId}.toSet() else usedBases
  fun uniquenessKey(item:ActivityMetadata)=if(routineFamilies)item.routineFamilyId else item.id
  val candidateFresh=source.all().asSequence().filter{item->
   item.category==requested && mapLevelEligible(item) &&
    uniquenessKey(item) !in usedKeys &&
    com.huntersystem.app.planning.EligibilityPolicy.compatible(item,profile)
  }.map(::uniquenessKey).distinct().count()>=profile.dailyLimit
  val excluded=if(candidateFresh)source.all().filter{item->
    catalog.byId[item.id]==null || uniquenessKey(item) in usedKeys
  }.map{it.id}.toSet() - anchorIds else emptySet()
  val trialHistory=if(trainingProfile!=null&&kind=="strength") compatibleTrials(logs,date,requested) else emptyList()
  val rejectedTrials=trialHistory.groupBy{it.id}.values.mapNotNull{rows->rows.maxByOrNull{it.day}}
   .filter{it.interrupted || (it.effort?:0)>=8}.map{it.id}.toSet()
  val safeSource=if(rejectedTrials.isEmpty()&&!bodyMapSelected) source else object:ActivityRepositoryInterface {
   override val revision="coordinated-trial-filter"+if(bodyMapSelected)"|body-map-level" else ""
   override fun all()=source.all().filter{it.id !in rejectedTrials&&mapLevelEligible(it)}
   override fun verified()=source.verified().filter{it.id !in rejectedTrials&&mapLevelEligible(it)}
  }
  val coordinated=TrainingSessionCoordinator.plan(localDate,profile,safeSource,
   TrainingHistory(history,participation,interruptions,phases),
   pinned?.takeIf{it.ids.size==profile.dailyLimit},priority,excluded,seed,allowFlexibleMix=advanced)
  val mission=coordinated.mission
  val adaptation=coordinated.adaptation
  val stop=gate.reduced||rules.active(p)||
   adaptation==com.huntersystem.app.planning.Adaptation.RECOVER_ONE
  val limited=adaptation==com.huntersystem.app.planning.Adaptation.REDUCE_TWO
  val oldReview=GroupEvolution.evaluate(logs,date,group,p,catalog)
  val safeReview=oldReview.copy(steps=min(0,oldReview.steps))
  val autonomous=trainingProfile!=null && kind=="strength"
  val progressionHistory=if(autonomous && advanced && !stop && !limited && !groupFeedback.strain)
   advancedHistory(logs,localDate,requested,history,groupFeedback) else null
  val trainingHistory=TrainingHistory(history,participation,interruptions,phases)
  val eligibleTrials=if(autonomous && !stop && !limited && !groupFeedback.strain)
   TrainingSessionCoordinator.technicalTrials(localDate,baseProfile.experienceStart,requested,trainingHistory,
    mission.ids.mapNotNull(source::byId),
    safeSource.verified().filter{m-> catalog.byId[m.id]?.let{e->
     !e.power&&!e.impact&&!e.raw.b("highSkill46") &&
      EligibilityPolicy.compatible(m,profile,min(3,baseProfile.experience.ordinal+2)) &&
      rules.compatible(e,p,maxPlanningLevel=rankLevel)}==true},
    trialHistory,true,baseProfile.weekly.count{it==requested.ordinal})
  else emptyList()
  val bySlot=eligibleTrials.associateBy{it.slot}
  fun dose(id:String,trial:TechnicalTrial?=null,allowGrowth:Boolean=true):JSONObject? {
   val e=catalog.byId[id]?:return null
   val metadata=source.byId(id)?:return null
   if(!mapLevelEligible(metadata))return null
   val baseLevel=profile.experience.ordinal+1
   val progression=metadata.technicalLevel>baseLevel
   if(!rules.compatible(e,p,maxPlanningLevel=if(progression)min(2,baseLevel) else rankLevel))
    return null
   val localDose=localInitialDose(e,doseProfile,kind,logs,date,
    adaptation in setOf(Adaptation.RECOVER_ONE,Adaptation.REDUCE_TWO)||groupFeedback.strain,
    if(challenges)profile.dailyLimit else 1)
   val first=localDose?:libraryDose(e,doseProfile,kind)
   if(localDose==null&&trainingProfile!=null&&kind=="strength"&&first.s("unit",e.unit)=="reps"){
    val completed=if(!e.impact&&!e.power&&!e.raw.b("highSkill46")) priorConfirmedRepetitions(logs,date,e)
     else emptyList()
    first.put("sets",OfflineStrengthDosePolicy.maximumSets(baseline,first.i("sets",1),completed,
     stop||groupFeedback.strain||rules.active(p),e.impact||e.power||e.raw.b("highSkill46"),p.i("age")>=18,
     sessionCount=if(challenges)profile.dailyLimit else 1))
   }
   if(challenges && profile.dailyLimit>=6 && baseline==0 && first.s("unit",e.unit)=="reps" &&
    !e.impact && !e.power && !e.raw.b("highSkill46") &&
    priorConfirmedRepetitions(logs,date,e).isEmpty()){
    val target=first.i("target",1)
    first.put("target", maxOf(1,target-(target/5)))
   }
   if(stop&&localDose==null)first.put("sets",1)
   else if(limited)first.put("sets",min(2,first.i("sets",1)))
   if(stop)first.put("noAutoLoad",true)
   val capped=if(localDose!=null)rules.groupDose(e,p,kind,first,logs,date,gate,true)
    else cap(e,p,rules.groupDose(e,p,kind,first,logs,date,gate,
    stop||limited||groupFeedback.strain),logs,date,gate,groupFeedback)
   val item=if(autonomous&&capped.s("unit",e.unit)=="reps"&&!e.power&&!e.impact)
    capped else GroupEvolution.apply(e,capped,safeReview)
   item.put("typeId",metadata.typeId)
   item.put("technicalLevel",metadata.technicalLevel)
   if(rankLevel>baseline)item.put("hunterRankPlanningLevel",rankLevel)
   item.put("progressStatus","PENDING")
   if(trainingProfile!=null)item.put("coordinatedPlan",true)
   item.put("unifiedPlanning",true)
   mission.equivalentFrom[id]?.let { originalId ->
    val original=catalog.byId[originalId]
    val initial=original?.let { libraryDose(it,p,kind) }
    if(initial!=null && initial.s("unit")==item.s("unit")){
     item.put("sets",min(item.i("sets",1),initial.i("sets",1)))
     item.put("target",min(item.i("target",1),initial.i("target",1)))
     item.put("rest",max(item.i("rest",30),initial.i("rest",30)))
    }else{
     item.put("sets",1)
    }
    item.put("noAutoLoad",true)
   }
   if(progression){
    item.put("progressionFromLevel",baseLevel)
    item.put("sets",1)
    item.put("noAutoLoad",true)
    val limit=e.raw.o("doseCap46").i("initial",if(item.s("unit")=="sec")15 else 5)
    item.put("target",min(item.i("target",1),limit))
   }
   if(trial!=null) {
    item.put("coordinatedTrial",obj("category" to requested.code,"milestone" to trial.milestone,
     "replaces" to trial.slot,"new" to trial.isNew))
    if(trial.isNew){
     val start=e.raw.o("doseCap46").i("initial",e.raw.a("repRange19").optInt(0,item.i("target",1)))
     item.put("sets",1).put("target",minOf(item.i("target",1),start.coerceAtLeast(1)))
     item.put("noAutoLoad",true)
    }
   }
   val established=autonomous && trial?.isNew!=true && !progression && !mission.equivalentFrom.containsKey(id)
   val progressed=established && !metadata.requiresSupervision &&
    progressionHistory?.applyTo(e,item,allowGrowth)==true
   if(established && !progressed &&
    item.s("unit",e.unit)=="reps" && !e.impact && !e.power && !e.raw.b("highSkill46")){
    val old=priorConfirmedRepetitions(logs,date,e)
    val effort=categoryEffort?.takeIf{it.completed||it.rpe>=8}?.rpe
    if(old.isNotEmpty() && effort!=null){
     val ceiling=e.raw.o("doseCap46").i("initial",
      e.raw.a("repRange19").optInt(1,24)).coerceIn(1,24)
     if(!stop && !limited && !groupFeedback.strain || effort>=8) {
      val capSets=if(stop||limited) item.i("sets",1) else
       e.raw.o("doseCap46").i("sets",maxOf(item.i("sets",1),2))
      val held=if(stop||limited)old.take(capSets.coerceAtLeast(1)).map{min(it,item.i("target",1))} else old
      val dosage=TrainingSessionCoordinator.repetitions(effort,held,ceiling,capSets.coerceIn(1,5),
       !allowGrowth||suppressedIncrease(p,groupFeedback.strain||categoryEffort?.interrupted==true))
      if(dosage!=null) {
       item.put("sets",dosage.targets.size).put("target",dosage.targets.first())
       item.put("coordinatedSetTargets",arr(dosage.targets))
       item.put("coordinatedDoseReason",obj("effort" to effort,"change" to dosage.change,
        "setsChanged" to (dosage.targets.size!=old.size),"previousDate" to categoryEffort?.date?.toString()))
      }
     }
    }
   }
   if(autonomous&&trial?.isNew!=true&&!item.b("noAutoLoad")&&!stop&&!limited&&!groupFeedback.strain &&
    p.i("age")>=18&&NativeLoadReferences.unit(e)==LoadContextUnit.DUMBBELL){
    val inventory=NativeLoadReferences.declaredDumbbellWeights(p)
    val load=NativeLoadReferences.reviewDetailed(logs,date,item,e,"",history,requested,false,inventory)
    val reason=item.o("coordinatedDoseReason")
    TrainingSessionCoordinator.assignedLoad(load.reference,inventory,allowGrowth,
      reason.i("change")!=0||reason.b("setsChanged"))?.let{kg->
     item.put("coordinatedLoadKg",kg)
     item.put("coordinatedLoadIncrease",kg>(load.reference.rememberedKg?:kg))
    }
   }
   return item
  }
  if(timingAvailability!=null){
   if(!challenges&&kind=="strength"&&!stop&&!limited&&!groupFeedback.strain&&logs.length()==0&&
    eligibleTrials.isEmpty()&&mission.equivalentFrom.isEmpty()){
    val eligible=safeSource.compatible(profile,requested,if(profile.experience==Experience.BEGINNER)2 else 3)
    val families=timedFamilyDoses(eligible,p,learnedPace,"profile-preview") { e ->
     val row=dose(e.id,allowGrowth=false)
     if(row==null)emptyList() else {
      val adjustable=row.s("unit",e.unit)=="reps"&&!e.power&&!e.impact&&!e.raw.b("highSkill46")&&
       !row.has("progressionFromLevel")&&!row.has("coordinatedTrial")
      adjustableDoses(e,row,doseProfile,adjustable,raiseWithinCatalog=adjustable)
     }
    }
    timingAvailability(provenTimedOptions(families,p,requested).map{it.minutes to it.count}.toSet())
   }
   return JSONObject()
  }
  val baselineOptions=mission.ids.mapNotNull{dose(it)}
  val doseOptions=mission.ids.mapNotNull{ original ->
   bySlot[original]?.let{dose(it.id,it)} ?: dose(original)
  }

  val items=mutableListOf<JSONObject>()
  val budget=profile.minutes.toLong()*60
  val autoRoutineExtras = kind=="strength" && !challenges
  val dateCategory = requested.code
  // Candidate guides have no saved routine ID or optional overrides; all use p.
  // Reuse fixed eligibility checks across these candidates, not chosen exercises.
  val weeklyComplementEligibility = mutableMapOf<String, Boolean>()
  val weeklyCooldownRank = mutableMapOf<Pair<String,String>,String>()
  fun weeklyCooldownKey(seed:String,id:String):String =
   weeklyCooldownRank.getOrPut(seed to id){ ProfileSignature.stable(seed,id) }
  fun weeklyComplementAllowed(exercise: Exercise): Boolean =
   weeklyComplementEligibility.getOrPut(exercise.id) { rules.compatible(exercise, p) }
  // The mobile transition order depends on day, category and slot, not the
  // candidate's dose. Only eligibility and previously used IDs vary.
  val weeklyMobilityOrder=mutableMapOf<Pair<Category?,String>,List<Exercise>>()
  val weeklyPhaseByExercises=mutableMapOf<List<String>,Pair<Exercise?,Exercise?>>()
  fun orderedWeeklyMobility(category:Category?,seed:String):List<Exercise> =
   weeklyMobilityOrder.getOrPut(category to seed) {
    val end="|"+seed.reversed()
    timedComplements[category].orEmpty().filter { it.type=="mobility" }
     .sortedBy { (seed+"|"+it.id+end).hashCode() }
   }
  fun sessionSteps(rows:List<JSONObject>,openingSeconds:Int=0):List<JSONObject> {
   val tentative=obj("items" to arr(rows),"unifiedPlanning" to true,"autoRoutineExtras" to autoRoutineExtras,
    "progressCategory" to dateCategory,"date" to date,"variedTimedComplements" to autoRoutineExtras,"coordinatedWarmupSeconds" to openingSeconds)
   return guidedSteps(tentative,p,::weeklyComplementAllowed,::weeklyCooldownKey,::orderedWeeklyMobility,
    weeklyPhaseByExercises)
  }
  fun elapsed(rows:List<JSONObject>):Long=predictedSeconds(sessionSteps(rows),learnedPace)
  fun fits(rows:List<JSONObject>):Boolean=challenges || elapsed(rows)<=budget
  val durationBand=TrainingSessionCoordinator.durationBand(profile.minutes)
  fun optionalOpening(rows:List<JSONObject>):Int {
   if(trainingProfile==null||!autoRoutineExtras||stop||limited||groupFeedback.strain||
    rows.size!=profile.dailyLimit)return 0
   val steps=sessionSteps(rows)
   return timedWarmupSeconds(steps,p,profile.minutes,rows.size,durationBand.first-predictedSeconds(steps,learnedPace))
  }
  val tags=PersonalGoalInterpreter.forAssignment(profile.customGoal).tags
  fun goalAffinity(row:JSONObject):Int=source.byId(row.s("id"))?.let {
    DeterministicSelection.goalScore(it,profile.primaryGoal,tags)
   }?:0
  if(challenges){
   // Untimed missions use compatible prescribed doses and prioritize the day’s objective.
   // Do not infer a repetition maximum or prescribe training to failure.
   val focus=doseOptions.maxOfOrNull(::goalAffinity)?:0
   items.addAll(doseOptions.map { row ->
    val e=catalog.byId.getValue(row.s("id"))
    val isAccessory=e.role=="accessory" && focus-goalAffinity(row)>=14
    val canTrim=kind=="strength" && !stop && !limited && !groupFeedback.strain &&
     row.s("unit",e.unit)=="reps" && !row.has("coordinatedSetTargets") && !row.has("coordinatedTrial") &&
     !row.has("progressionFromLevel") && !row.b("coordinatedLoadIncrease")
    if(isAccessory&&canTrim&&row.i("sets",1)>1)row.copyJson().put("sets",row.i("sets")-1) else row
   }.let { if(!stop&&!limited&&doseOptions.none{it.has("coordinatedTrial")})it.sortedByDescending(::goalAffinity) else it })
  }else{
  val timeFallback=if(autonomous && !fits(doseOptions)) mission.ids.mapNotNull{dose(it,allowGrowth=false)}
   else baselineOptions
  val fallback=timeFallback.ifEmpty{baselineOptions}
  val compact=fallback.map{it.copyJson().put("sets",1).also { row ->
   if(row.has("coordinatedSetTargets"))row.put("coordinatedSetTargets",arr(listOf(seriesTarget(row,0))))
   row.remove("coordinatedDoseReason")
  }}
  val fitted=TrainingSessionCoordinator.fitDaily(doseOptions,fallback,compact,::elapsed,budget)
  fun fitTimed(rows:List<JSONObject>, preferredRows:List<JSONObject>):List<JSONObject>? {
   val preferredFits=fits(preferredRows)
   val alternatives=rows.mapIndexed { index, row ->
    val preferred=preferredRows.getOrNull(index)?.takeIf{it.s("id")==row.s("id")} ?: row
    val e=catalog.byId.getValue(row.s("id"))
    val adjustable=kind=="strength" && !stop && !limited && !groupFeedback.strain &&
     row.s("unit",e.unit)=="reps" && !e.power && !e.impact &&
     !e.raw.b("highSkill46") && !row.has("progressionFromLevel") && !row.has("coordinatedTrial") &&
     !mission.equivalentFrom.containsKey(e.id)
    val top=if(preferredFits)preferred else row
    adjustableDoses(e,top,doseProfile,adjustable,raiseWithinCatalog=adjustable &&
     priorConfirmedRepetitions(logs,date,e).isEmpty())
   }
   // During this fit the profile is fixed. The guide's non-exercise time
   // depends on ordered IDs, sets, and rests, never on rep or hold targets.
   data class GuideShape(val id:String,val sets:Int,val rest:Int,val coordinated:Boolean)
   val fixedTime=mutableMapOf<List<GuideShape>,Long>()
   val workByOption=mutableMapOf<JSONObject,Long>()
   val defaultRest=rest(p)
   fun fitElapsed(rows:List<JSONObject>):Long {
    val work=rows.sumOf { row -> workByOption.getOrPut(row) {
     val exercise=catalog.byId.getValue(row.s("id"))
     val pace=if(row.s("unit",exercise.unit)=="reps") learnedPace[exercise.id]?:1.0 else 1.0
     (0 until row.i("sets")).sumOf { set ->
      CoordinatorLocalLearning.predictedStep(workSeconds(exercise,row,seriesTarget(row,set)).coerceAtLeast(0),pace)
     }
    }}
    val shape=rows.map { GuideShape(it.s("id"),it.i("sets"),it.i("rest",defaultRest),it.b("coordinatedPlan")) }
    return work+fixedTime.getOrPut(shape){ elapsed(rows)-work }
   }
   return TrainingSessionCoordinator.fitGenerated(alternatives,budget,::fitElapsed,durationBand.first) { row ->
    val metadata=source.byId(row.s("id"))
    val e=catalog.byId[row.s("id")]
    if(metadata==null||e==null)0L else goalWork(row,e,metadata,profile.primaryGoal,tags)
   }
  }
  val balanced=fitTimed(fallback,doseOptions)
  val firstFit=if(balanced!=null && (!fits(fitted)||elapsed(balanced)>=durationBand.first ||
    elapsed(balanced)>elapsed(fitted))) balanced else fitted
  val firstInBand=firstFit.size==profile.dailyLimit &&
    (elapsed(firstFit) in durationBand || optionalOpening(firstFit)>0)
  val mayTryAlternatives=trainingProfile!=null && profile.mode=="rutinas" && !firstInBand &&
   kind=="strength" && !stop && !limited && !groupFeedback.strain && pinned==null &&
   anchorIds.isEmpty() && eligibleTrials.isEmpty() && mission.equivalentFrom.isEmpty() &&
   categoryEffort==null
  // A first-time timed assignment can try another set of eligible movements.
  // Use the same count, equipment, health filters and dose ceilings.
  var bestCompatible=firstFit
  val alternative=if(mayTryAlternatives){
   val tried=mutableSetOf(mission.ids.toSet())
   // Try already-compatible movements with more work per safe dose only
   // after objective-first attempts fail. No extra sets or longer rest.
   val durationPriority by lazy {
    priority + safeSource.compatible(profile,requested,rankLevel+1).associate { candidate ->
     val row=dose(candidate.id,allowGrowth=false)
     val exercise=catalog.byId[candidate.id]
     val work=if(row!=null&&exercise!=null&&!row.has("progressionFromLevel")&&
      !row.has("coordinatedTrial")&&!row.has("coordinatedSetTargets")) {
      timedDoseContribution(exercise,row,p)
     }else 0
     candidate.id to ((priority[candidate.id]?:0)+(work/3).coerceIn(0,240))
    }
   }
   val needsDurationSearch=profile.minutes>=45 || requested==Category.CENTRAL&&profile.minutes>=20
   val perMovement=(budget+rest(p))/profile.dailyLimit.coerceAtLeast(1)
   val fitPriority by lazy {
    priority + safeSource.compatible(profile,requested,rankLevel+1).mapNotNull { candidate ->
     val e=catalog.byId[candidate.id]?:return@mapNotNull null
     val top=dose(candidate.id,allowGrowth=false)?:return@mapNotNull null
     if(top.has("progressionFromLevel")||top.has("coordinatedTrial")||top.has("coordinatedSetTargets"))
      return@mapNotNull null
     val simple=top.s("unit",e.unit)=="reps"&&!e.impact&&!e.power&&!e.raw.b("highSkill46")
     val doses=adjustableDoses(e,top,doseProfile,simple,raiseWithinCatalog=simple&&
      priorConfirmedRepetitions(logs,date,e).isEmpty())
     val bonus=timedDoseFitPriority(e,doses,p,perMovement)
     candidate.id to ((priority[candidate.id]?:0)+bonus)
    }.toMap()
   }
   (1..12).asSequence().mapNotNull { attempt ->
    val ranking=when {
     attempt>8 -> fitPriority
     needsDurationSearch&&attempt>4 -> durationPriority
     else -> priority
    }
    val other=TrainingSessionCoordinator.plan(localDate,profile,safeSource,trainingHistory,
     null,ranking,excluded,"$seed|timed|$attempt",allowFlexibleMix=advanced).mission
    if(other.ids.size!=profile.dailyLimit || other.equivalentFrom.isNotEmpty() ||
      !tried.add(other.ids.toSet())) return@mapNotNull null
    val rows=other.ids.mapNotNull{dose(it,allowGrowth=false)}
    if(rows.size!=profile.dailyLimit || rows.any{it.has("progressionFromLevel") ||
      it.has("coordinatedTrial") || it.has("coordinatedSetTargets")}) return@mapNotNull null
    fitTimed(rows,rows)?.also{candidate->
     if(profile.minutes in RoutineDurationPolicy.supported && usesAutomaticRoutineCount(p) && fits(candidate)&&elapsed(candidate)>elapsed(bestCompatible))bestCompatible=candidate
    }?.takeIf{elapsed(it) in durationBand||optionalOpening(it)>0}
   }.firstOrNull() ?: run {
    val experience=profile.experience
    val phase=phases[requested]?.phase?:0
    val third=if(advanced)profile.dailyLimit else
     (profile.dailyLimit*MissionDifficultyMixPolicy.levelThreeTarget(experience,phase)/100.0)
     .roundToInt().coerceIn(0,profile.dailyLimit)
    val eligible=safeSource.compatible(profile,requested,if(experience==Experience.BEGINNER)2 else 3)
     .filter{it.id !in excluded}
    timedFamilyFit(eligible,profile.dailyLimit,durationBand,p,profile.minutes,requested,learnedPace,seed,third,{ e ->
     val row=dose(e.id,allowGrowth=false)
     if(row==null||row.has("progressionFromLevel")||row.has("coordinatedTrial")||
      row.has("coordinatedSetTargets"))emptyList() else {
      val adjustable=row.s("unit",e.unit)=="reps"&&!e.power&&!e.impact&&!e.raw.b("highSkill46")
      val fresh=adjustable&&priorConfirmedRepetitions(logs,date,e).isEmpty()
      adjustableDoses(e,row,doseProfile,adjustable,raiseWithinCatalog=fresh,expanded=fresh)
     }
    },::elapsed,::optionalOpening,timedSearchTrace) { meta,row ->
     (goalWork(row,catalog.byId.getValue(meta.id),meta,profile.primaryGoal,tags)/100L+100L).toInt()
    }
   }
  }else null
  // A first-time automatic timed day must retain the longest actual safe
  // strength block, even when all ordinary choices miss the time band.
  // Do not change pinned, learned, technical-trial or recovery days.
  if(alternative==null&&mayTryAlternatives&&profile.minutes in RoutineDurationPolicy.supported&&usesAutomaticRoutineCount(p)){
   val ranked=safeSource.compatible(profile,requested,rankLevel+1).filter{it.id !in excluded}
    .mapNotNull{candidate->
     val e=catalog.byId[candidate.id]?:return@mapNotNull null
     val row=dose(candidate.id,allowGrowth=false)?:return@mapNotNull null
     if(row.has("progressionFromLevel")||row.has("coordinatedTrial")||row.has("coordinatedSetTargets"))return@mapNotNull null
     val simple=row.s("unit",e.unit)=="reps"&&!e.impact&&!e.power&&!e.raw.b("highSkill46")
     val options=adjustableDoses(e,row,doseProfile,simple,raiseWithinCatalog=simple&&priorConfirmedRepetitions(logs,date,e).isEmpty())
     val work=options.maxOfOrNull{timedDoseContribution(e,it,p)}?:0
     row to work
    }.sortedByDescending{it.second}.distinctBy{it.first.s("id")}.take(profile.dailyLimit).map{it.first}
   if(ranked.size==profile.dailyLimit){
    val fittedCandidate=fitTimed(ranked,ranked)
    if(fittedCandidate!=null&&fits(fittedCandidate)&&elapsed(fittedCandidate)>elapsed(bestCompatible))bestCompatible=fittedCandidate
   }
  }
  items.addAll(alternative?:bestCompatible)
  }
  val mainCountNote = when {
   items.size>=profile.dailyLimit || items.isEmpty() -> ""
   limited || stop -> "Hoy: ${items.size} de ${profile.dailyLimit} ejercicios principales por recuperación."
   !challenges && items.size<doseOptions.size -> "Caben ${items.size} de ${profile.dailyLimit} ejercicios principales en ${profile.minutes} min, con sus descansos."
   else -> "Solo hay ${items.size} de ${profile.dailyLimit} ejercicios principales compatibles con tu perfil."
  }
  val cardioExtras=mutableListOf<JSONObject>()
  if(challenges && kind=="strength" && items.isNotEmpty() && !stop && !limited){
   val proposals=challengeCardio(items,p,profile,source,date)
   cardioExtras.addAll(proposals)
  }
  val mayReorder="prefer_main_patterns" in evidenceActions && !challenges && mission.equivalentFrom.isEmpty() &&
   pinned==null && !stop && !limited && !groupFeedback.strain && items.none{it.has("coordinatedTrial")}
  val reordered=primaryBeforeAccessory(items,mayReorder)
  val candidateOpening=optionalOpening(reordered)
  val orderChanged=reordered!=items && predictedSeconds(sessionSteps(reordered,candidateOpening),learnedPace) in durationBand &&
   sessionSteps(reordered,candidateOpening).sumOf{it.i("seconds")}.toLong() in durationBand
  if(orderChanged){items.clear();items.addAll(reordered)}
  val openingSeconds=optionalOpening(items)
  val finalSteps=sessionSteps(items+cardioExtras,openingSeconds)
  val clock=TrainingSessionCoordinator.sessionClock(finalSteps.map{it.s("kind") to it.i("seconds").toLong()})
  val estimate=predictedSeconds(finalSteps,learnedPace)
  val missesBand=!challenges && estimate>0 && estimate !in TrainingSessionCoordinator.durationBand(profile.minutes)
  val wouldDropRequestedExercises=!stop && !limited && items.size != profile.dailyLimit
  val bodyMapCompatiblePlan=BodyMapRestrictions.permitsCompatibleShortfall(p) && items.isNotEmpty() &&
   BodyMapRestrictions.withinRequestedBudget(clock.total,estimate,profile.minutes)
  val automaticCompatiblePlan=usesAutomaticRoutineCount(p) && profile.mode=="rutinas" && profile.minutes in RoutineDurationPolicy.supported && items.isNotEmpty() &&
   BodyMapRestrictions.withinRequestedBudget(clock.total,estimate,profile.minutes)
  if(trainingProfile!=null && profile.mode=="rutinas" && (missesBand || wouldDropRequestedExercises) && !bodyMapCompatiblePlan && !automaticCompatiblePlan){
   return obj("items" to JSONArray(),"effective" to kind,"requested" to kind,
    "progressCategory" to requested.code,"coordinatedAvailableMinutes" to profile.minutes,
    "progressSettingsHash" to mission.profileHash,"progressCatalogHash" to mission.catalogHash,
    "blocked" to "No hay una rutina compatible con ${profile.dailyLimit} ejercicios principales en ${profile.minutes} min. Ajusta la duración o la cantidad en Perfil.")
  }
  for(item in items){val e=catalog.byId[item.s("id")]?:continue
   planned+=PlanRow(date,e.oldFamily,e.group,e.pattern,item.i("sets").coerceAtMost(6))}
  if(observeEvidence!=null)observeEvidence(evidence,evidencePriority.filterKeys{id->items.any{it.s("id")==id}},orderChanged)
  return obj("items" to arr(items+cardioExtras),"effective" to kind,"requested" to kind,
   "unifiedPlanning" to true,"date" to date,
   "autoRoutineExtras" to autoRoutineExtras,"variedTimedComplements" to autoRoutineExtras,"coordinatedWarmupSeconds" to openingSeconds,
   "count" to items.size,"mainCountNote" to mainCountNote,"coordinatedSeconds" to clock.total,"coordinatedAvailableMinutes" to (if(challenges)0 else profile.minutes),
   "coordinatedTimeLimitedByDose" to missesBand,
   "learnedEstimatedSeconds" to (estimate.takeIf{it>clock.total}?:0L),
   "coordinatedTimeline" to obj("work" to clock.work,"rest" to clock.rest,
    "preparation" to clock.preparation,"transition" to clock.transition),"progressCategory" to requested.code,
   "progressSettingsHash" to mission.profileHash,
   "progressCatalogHash" to mission.catalogHash,
   "progressEquivalentFrom" to JSONObject(mission.equivalentFrom),
   "planningNote" to mission.explanation,
   "blocked" to if(!challenges&&items.isEmpty()&&doseOptions.isNotEmpty())
    "Ninguna actividad compatible cabe en el tiempo disponible."
   else if(items.isEmpty())mission.explanation else "")
 }
 // The guide, detailed editor and persisted series all use this same prescription.
 internal fun seriesTarget(item:JSONObject,index:Int):Int =
  item.a("coordinatedSetTargets").optInt(index,item.i("target"))

 private fun advancedProfile(p:JSONObject,profile:TrainingProfile)=
  p.s("difficulty")=="advanced" && profile.experience==Experience.ADVANCED &&
   !profile.lowIntensityOnly && p.i("age")>=18 && p.n("trainingScale",1.0)>=1.0 && !gentle(p)

 // Build once per plan, using the same survey and category as the coordinator.
 // Optional sessions can veto a rise, but cannot invent a completed set.
 private fun advancedHistory(logs:JSONObject,date:LocalDate,category:Category,
                             efforts:List<EffortObservation>,feedback:Feedback):AdvancedHistory? {
  if(feedback.strain)return null
  val current=logs.o(date.toString())
  if(current.b("pain")||current.b("fatigue")||current.b("interrupted")||current.i("rpe")>=8)return null
  val latest=CategoryEffortPolicy.latest(efforts,date,category)?:return null
  if(!latest.completed||latest.interrupted||latest.rpe>=8)return null
  val records=recent(logs,date.toString(),21).sortedByDescending{it.first}
  val byDate=efforts.filter{it.category==category}.groupBy{it.date.toString()}
  val samples=mutableMapOf<String,MutableList<ConfirmedSample>>()
  for((day,log) in records){
   val ratings=byDate[day].orEmpty()
   val valid=log.b("complete") && !log.b("manual") && !log.b("interrupted") &&
    !log.b("pain") && !log.b("fatigue") && ratings.none{it.interrupted||it.rpe>=8}
   val rating=if(valid)ratings.filter{it.completed}.maxOfOrNull{it.rpe}?:0 else 0
   val rows=log.a("items").objects().filterNot{it.b("archived")||it.b("cardioExtra")}
   for((id,items) in rows.groupBy{it.s("id")}){
    val pair=samples.getOrPut(id){mutableListOf()}
    if(pair.size>=2)continue
    val row=items.first()
    val score=log.o(ProgressSurvey.KEY).o("variants").i(id).takeIf{it in 1..10}?:rating
    val usable=items.size==1 && !row.b("interrupted") && row.s("progressStatus")!="SKIPPED" &&
     !row.b("selfReported") && rating>0 && score<8
    pair.add(ConfirmedSample(day,if(usable)maxOf(rating,score) else 0,row))
   }
  }
  return AdvancedHistory(samples,latest,feedback.canProgress)
 }

 private data class ConfirmedSample(val day:String,val score:Int,val row:JSONObject)

 private class AdvancedHistory(
  private val samples:Map<String,List<ConfirmedSample>>,
  private val latest:EffortObservation,private val canProgress:Boolean
 ){
  fun applyTo(e:Exercise,row:JSONObject,allowGrowth:Boolean):Boolean {
   if(e.recordsExternalLoad||e.power||e.impact||e.raw.b("highSkill46")||
    e.raw.b("requiresSupervision")||e.raw.b("supervisionRequired")||
    e.raw.optJSONObject("doseCap46")!=null || e.unit !in setOf("reps","sec") ||
    row.s("unit",e.unit)!=e.unit || CategoryMapper.normalize(e.type)!=latest.category)return false
   val pair=samples[e.id]?:return false
   if(pair.size!=2||pair.any{it.score==0})return false
   fun actual(item:JSONObject):List<Int>? {
    if(ExerciseUnitRevision.historicalUnit(item,e)!=e.unit||item.s("side")!=row.s("side"))return null
    val count=item.i("sets")
    if(count !in 1..30||item.a("actual").length()!=count)return null
    return (0 until count).map { index ->
     val set=item.a("actual").optJSONObject(index)?:return null
     val value=set.n("value")
     if(!set.b("done")||set.n("kg")>0||value!=value.toInt().toDouble()||
        value !in 1.0..(if(e.unit=="sec")3600.0 else 300.0))return null
     value.toInt()
    }
   }
   val last=actual(pair[0].row)?:return false
   val previous=actual(pair[1].row)?:return false
   // A single exceptional entry cannot set a new baseline. A smaller result wins.
   val effort=maxOf(latest.rpe,pair.first().score)
   val expectedStep=VolumeProgressionEngine.repetitionDelta(pair[1].score)
   val comparable=last.size==previous.size && last.sum()<=previous.sum()+expectedStep
   val baseline=if(last.sum()>previous.sum()&&!comparable) previous else last
   val next=TrainingSessionCoordinator.advancedTargets(baseline,effort,e.unit=="sec",
    allowGrowth && canProgress && comparable && last.sum()>=previous.sum() &&
     pair.first().day==latest.date.toString())?:return false
   row.put("sets",next.targets.size).put("target",next.targets.first())
    .put("coordinatedSetTargets",arr(next.targets))
    .put("coordinatedDoseReason",obj("effort" to effort,"change" to (next.targets.sum()-last.sum()),
      "setsChanged" to (next.targets.size!=last.size),"previousDate" to pair.first().day))
   return true
  }
 }

 private fun priorConfirmedRepetitions(logs:JSONObject,date:String,e:Exercise):List<Int> =
  recent(logs,date,21).sortedByDescending{it.first}.firstNotNullOfOrNull { (_,log) ->
   if(!log.b("complete") || log.b("pain") || log.b("interrupted")) return@firstNotNullOfOrNull null
   val row=log.a("items").objects().singleOrNull{it.s("id")==e.id && !it.b("archived") &&
    !it.b("interrupted") && it.s("progressStatus")!="SKIPPED" &&
    ExerciseUnitRevision.historicalUnit(it,e)=="reps"} ?: return@firstNotNullOfOrNull null
   val count=row.i("sets").takeIf{it in 1..30} ?: return@firstNotNullOfOrNull null
   val actual=(0 until count).mapNotNull{idx->row.a("actual").optJSONObject(idx)
    ?.takeIf{it.b("done")}?.n("value")?.takeIf{it in 1.0..300.0 && it==it.toInt().toDouble()}?.toInt()}
   actual.takeIf{it.size==count}
  }.orEmpty()

 private fun suppressedIncrease(p:JSONObject,strain:Boolean)=strain||rules.active(p)||rules.gate(p).reduced

 private fun compatibleTrials(logs:JSONObject,date:String,category:Category):List<RecordedTrial> =
  recent(logs,date,28).flatMap { (day,log) ->
   val local=runCatching{LocalDate.parse(day)}.getOrNull()?:return@flatMap emptyList()
   log.a("items").objects().mapNotNull { item ->
    val trial=item.optJSONObject("coordinatedTrial")?:return@mapNotNull null
    if(trial.s("category")!=category.code)return@mapNotNull null
    val id=item.s("id")
    val score=log.o(ProgressSurvey.KEY).o("variants").i(id).takeIf{it in 1..10}
    val finished=log.b("complete")&&MonarchLegacyHistory.completed(item)
    val stopped=log.b("interrupted")||log.b("pain")||log.b("fatigue")||
     item.b("interrupted")||item.b("archived")||item.s("progressStatus")=="SKIPPED"
    if(!finished&&!stopped)return@mapNotNull null
    RecordedTrial(id,trial.s("replaces"),local,trial.i("milestone"),score,stopped,
     introduced=!trial.has("new")||trial.b("new"))
   }
  }

 // Local discomfort is not a reason to force the dose of every unrelated
 // low-demand exercise to a single series. Use the existing *starting*
 // prescription; do not raise it with the time target or historical progression.
 // The temporary snapshot below is used ONLY for reading the initial dosage,
 // never in a candidate pool, gate, exercise check, save, or guide.
 private fun localInitialDose(e:Exercise,p:JSONObject,kind:String,
  logs:JSONObject,date:String,effortLimited:Boolean,sessionCount:Int=1):JSONObject?{
  if(kind!="strength"||effortLimited||!BodyMapRestrictions.onlyMildLocal(p)||
   e.impact||e.power||e.raw.b("highSkill46")||e.raw.b("requiresSupervision")||
   !e.meta.has("conditioning")||e.meta.i("conditioning")>1||
   !rules.compatible(e,p)||BodyMapRestrictions.reason(e,p)!=null||
   feedback(logs,date).strain)return null
  val doseReference=p.copyJson().apply{remove(BodyMapRestrictions.KEY)}
  val base=libraryDose(e,doseReference,kind)
  // Same initial set policy as ordinary generation; no earned-volume increases.
  val maxSets=OfflineStrengthDosePolicy.maximumSets(level(p),base.i("sets",1),
   emptyList(),false,false,true,sessionCount)
  return base.put("sets",minOf(base.i("sets",1),maxSets)).put("noAutoLoad",true)
   .put("localInitialDose",true)
 }
 fun gentle(p:JSONObject)=rules.mode(p).reduced||catalog.editorial.o("goalPlans").o(p.s("finalTarget")).b("gentle")
 fun libraryDose(e:Exercise,p:JSONObject,kind:String):JSONObject{
  val unit=if(e.raw.b("adaptiveRoutineUnit") && !(kind=="cardio" && p.s("goal")=="endurance")) "reps" else e.unit
  val c=e.raw.optJSONObject("doseCap46");if(c!=null)return cap(e,p,obj("id" to e.id,"unit" to unit,"sets" to 2,"target" to c.i("initial"),"rest" to c.i("rest")))
  val n=level(p);val novice=p.s("experience")=="beginner";val scale=p.n("trainingScale",1.0).coerceIn(.4,1.0)
  if(gentle(p)||kind=="recovery")return obj("id" to e.id,"unit" to unit,"sets" to 1,"target" to if(unit=="sec")15 else if(e.raw.b("pack23"))5 else 6,"rest" to if(e.raw.b("pack23"))rest(p) else 30)
  var sets:Int;var target:Int
  if(e.raw.b("pack23")){val range=e.raw.a("repRange19").ints().ifEmpty{listOf(8,16)};sets=if(novice)2 else listOf(4,4,5)[n];target=if(unit=="sec")listOf(30,40,50)[n] else min(range.last(),range.first()+listOf(4,2,0)[n]);target=max(if(unit=="sec")10 else 3,floor(target*scale).toInt())}
  else{when{e.raw.s("family")=="power"->{sets=if(novice)2 else listOf(2,3,4)[n];target=listOf(4,5,6)[n]};unit=="sec"->{sets=if(novice)2 else listOf(3,4,4)[n];target=if(kind=="cardio")listOf(35,45,50)[n] else listOf(25,35,40)[n]};else->{sets=if(novice)2 else listOf(4,4,5)[n];target=e.raw.a("repRange19").optInt(0,listOf(14,12,10)[n]);if(novice)target=min(target,listOf(10,8,6)[n])}};target=max(if(unit=="sec")10 else 2,floor(target*scale).toInt())}
  return obj("id" to e.id,"unit" to unit,"sets" to sets,"target" to target,"rest" to rest(p))
 }
 fun phaseSeconds(p:JSONObject)=((if(gentle(p))30 else listOf(30,45,60)[level(p)])*p.n("trainingScale",1.0).coerceIn(.4,1.0)/5).let{floor(it+.5).toInt()*5}.coerceIn(20,60)
 fun warmKey(e:Exercise):String{
  val key=e.oldFamily
  return when {
   "box" in key || "shadow" in key || "punch" in key -> "boxing"
   key=="jog" || key=="heelback" || key=="highknees" -> "running"
   "march" in key -> "marching"
   else -> key
  }
 }
 fun phase(items:List<JSONObject>,p:JSONObject):Exercise?{val used=items.mapNotNull{catalog.byId[it.s("id")]};return listOf("fastmarch","stepjack","heelback","box","heeldig","sidestep","seatedpunch","seatedmarch","seatedstep").filterNot(catalog::isWithdrawn).mapNotNull{catalog.byId[it]}.filter{e->!e.impact&&!e.power&&used.none{it.family==e.family||warmKey(it)==warmKey(e)}&&rules.compatible(e,p)}.let{xs->xs.firstOrNull{!it.raw.b("seated")}?:xs.firstOrNull()}}
 fun workSeconds(e:Exercise,item:JSONObject):Int=workSeconds(e,item,item.i("target"))
 private fun workSeconds(e:Exercise,item:JSONObject,target:Int):Int{if(item.s("unit",e.unit)=="sec")
  return target*(if(item.b("coordinatedPlan")&&e.sides&&item.s("side").isBlank())2 else 1);return (target*e.raw.n("tempoSeconds18",4.0)*(if(e.sides&&item.s("side").isBlank())2 else 1)).roundToInt()}
 internal fun challengeCardio(
  main: List<JSONObject>, p: JSONObject, profile: TrainingProfile,
  source: ActivityRepositoryInterface, date: String
 ): List<JSONObject>{
  if (main.isEmpty() || gentle(p) || !rules.gate(p).ok || rules.active(p)) return emptyList()
  val technical = minOf(profile.experience.ordinal+1,level(p)+1)
  val used=main.mapNotNull { catalog.byId[it.s("id")] }
  val tags=PersonalGoalInterpreter.interpret(profile.customGoal).tags
  val rows=source.compatible(profile,Category.CARDIO,technical).filter { meta ->
   val exercise=catalog.byId[meta.id] ?: return@filter false
   CardioProgression.allowsWork(exercise) &&
    (exercise.role=="conditioning" || exercise.unit=="reps") && used.none{it.family==exercise.family || warmKey(it)==warmKey(exercise)} &&
    rules.compatible(exercise,p)
  }
  val seed="$date|cardio-extra|${ProfileSignature.of(profile)}"
  val count=if(technical==3)1+Math.floorMod(ProfileSignature.stable(seed,"count").hashCode(),2) else 1
  val priority=rows.associate { it.id to (CardioProgression.tier(catalog.byId.getValue(it.id)) ?: 0)*70 }
  return DeterministicSelection.select(rows,count,seed,tags,profile.experience,0,
   historicalPriority=priority,baseLevel=technical,primaryGoal=profile.primaryGoal).map { choice ->
   val exercise=catalog.byId.getValue(choice.id)
   val target=when {
    exercise.unit=="reps" -> if(exercise.impact)4 else 8
    exercise.impact -> listOf(15,20,25)[technical-1]
    else -> listOf(20,25,30)[technical-1]
   }
   cap(exercise,p,obj("id" to choice.id,"sets" to 1,"target" to target,
    "rest" to if(exercise.impact)maxOf(60,rest(p)) else rest(p),
    "unit" to exercise.unit,"cardioExtra" to true,"unifiedPlanning" to true,"noAutoLoad" to true,
    "typeId" to choice.typeId,"technicalLevel" to choice.technicalLevel,"progressStatus" to "PENDING"))
  }
 }
 // Only extend a compatible cardio warm-up, never rest or mobility.
 // A plan missing more than this brief allowance stays outside the band.
 private fun timedWarmupSeconds(steps:List<JSONObject>,p:JSONObject,minutes:Int,count:Int,gap:Long):Int {
  if(gap<=0||rules.active(p)||rules.gate(p).reduced)return 0
  val start=steps.firstOrNull()?.takeIf{it.s("kind")=="preparation"}?:return 0
  val e=catalog.byId[start.s("id")]?:return 0
  if(e.type!="cardio"||e.unit!="sec"||e.impact||e.power||!rules.compatible(e,p))return 0
  val easy=p.s("intensityPreference","baja") in setOf("baja","low")
  val intensityCap=TimedRoutineComplements.cardioCeiling(e,easy)
  val cap=(minOf(minutes*5,intensityCap)-(if(count>=6)15 else 0)).coerceAtLeast(start.i("seconds"))
  return if(gap<=cap-start.i("seconds"))start.i("seconds")+gap.toInt() else 0
 }
 private fun routineCooldown(day:JSONObject,items:List<JSONObject>,opening:Exercise?,allowed:(Exercise)->Boolean,
  cooldownRank:(String,String)->String):Exercise?{
  val ids=listOf("walk","fastmarch","stepjack","heeldig","sidestep","seatedmarch","seatedstep")
  val used=items.mapNotNull{catalog.byId[it.s("id")]}+listOfNotNull(opening)
  val seed=day.s("date",day.s("id",items.joinToString("|"){it.s("id")}))
  val usedFamilies=used.mapTo(hashSetOf()){it.family}
  val usedWarmKeys=used.mapTo(hashSetOf(),::warmKey)
  fun eligible(e:Exercise)=e.unit=="sec"&&!e.impact&&!e.power&&!e.validationBlocked&&
   !catalog.blockedNewSelection(e)&&!e.raw.b("requiresSupervision")&&e.family !in usedFamilies&&
   warmKey(e) !in usedWarmKeys&&allowed(e)
  val previous=ids.asSequence().filterNot(catalog::isWithdrawn).mapNotNull(catalog.byId::get)
   .filter{it.type=="cardio"&&eligible(it)}.minByOrNull{cooldownRank(seed,it.id)}
  // V141 retired the old light-cardio IDs. Recover the closing phase using
  // existing gentle active recovery, not withdrawn IDs or vigorous cardio.
  return previous?:listOf("breathing","ankle","neck","shoulder","chestopen")
   .asSequence().mapNotNull(catalog.byId::get).firstOrNull{it.type=="mobility"&&eligible(it)}
 }
 private val timedComplements by lazy {
  catalog.activeExercises.filter { (it.type=="mobility"||it.type=="cardio") &&
   (it.unit=="sec"||it.type=="mobility"&&it.unit=="reps")&&
   !it.power&&!it.impact&&!it.validationBlocked&&!catalog.blockedNewSelection(it)&&
   !it.raw.b("requiresSupervision")&&!it.raw.b("supervisionRequired")&&!it.raw.b("highSkill46") }
    .let { all -> Category.values().associateWith { group ->
      all.filter { TimedRoutineComplements.matches(group,it) }
    }}
 }
 private fun routineGroup(day:JSONObject,exercises:List<Exercise>):Category? =
  CategoryMapper.normalize(day.s("progressCategory"))
   ?:exercises.mapNotNull{catalog.classification(it.id)?.category}.distinct().singleOrNull()
 private fun routineCardioCandidates(category:Category?,p:JSONObject,
  allowed:(Exercise)->Boolean={rules.compatible(it,p)}):Sequence<Exercise> =
  timedComplements[category].orEmpty().asSequence().filter { e ->
   e.type=="cardio"&&CardioProgression.allowsWork(e)&&
    (CardioProgression.tier(e)?:3)<=level(p)&&allowed(e)
  }
 private fun routineOpening(day:JSONObject,p:JSONObject,exercises:List<Exercise>,allowed:(Exercise)->Boolean):Exercise? {
  val category=routineGroup(day,exercises)
  val seed=day.s("date")+"|"+exercises.joinToString("|"){it.id}
  val easy=p.s("intensityPreference","baja") in setOf("baja","low")
  return routineCardioCandidates(category,p,allowed).filter { e -> exercises.none{it.id==e.id} }.minWithOrNull(
   compareByDescending<Exercise>{TimedRoutineComplements.cardioCeiling(it,easy)}
    .thenBy { (seed+"|"+it.id+"|"+seed.reversed()).hashCode() }
  ) ?: CardioProgression.warmup(catalog,rules,p){e->
   !e.impact&&!e.power&&exercises.none{it.id==e.id}
  }
 }
 // Mobility is a short timed guide step, not an exercise slot or a substitute for rest.
 private fun transitionMobility(day:JSONObject,p:JSONObject,exercises:List<Exercise>,
  round:Int, used:MutableSet<String>,allowed:(Exercise)->Boolean,
  orderedMobility:((Category?,String)->List<Exercise>)?=null):JSONObject? {
  if(!day.b("autoRoutineExtras")||exercises.isEmpty())return null
  val category=routineGroup(day,exercises)
  val seed=day.s("date")+"|${category?.code}|$round"
  val varied=day.b("variedTimedComplements")
  val e=if(varied){
   fun eligible(candidate:Exercise)=candidate.type=="mobility"&&candidate.id !in used&&
    exercises.none{it.family==candidate.family}&&allowed(candidate)
   if(orderedMobility!=null)orderedMobility(category,seed).firstOrNull(::eligible)
   else {
    val end="|"+seed.reversed()
    timedComplements[category].orEmpty().asSequence().filter(::eligible)
     .minByOrNull{ (seed+"|"+it.id+end).hashCode() }
   }
  }else{
   val ids=when(category){
    Category.UPPER->listOf("shoulder","wrist")
    Category.CENTRAL->listOf("thoracic","new46-quadthoracic")
    Category.LOWER->listOf("hipcircle","ankle")
    else->return null
   }
   val old=ids.asSequence().filterNot(catalog::isWithdrawn).mapNotNull(catalog.byId::get)
    .filter{it.type=="mobility"&&!it.power&&!it.impact&&!it.raw.b("requiresSupervision")&&
     exercises.none{main->main.family==it.family}&&allowed(it)}.toList()
   old.takeIf{it.isNotEmpty()}?.let{it[round%it.size]}
  }?:return null
  if(varied)used.add(e.id)
  val seconds=if(gentle(p)||varied&&e.raw.s("variant")=="short")10 else 15
  return obj("kind" to "mobility","id" to e.id,"label" to e.name,"seconds" to seconds,
   "unit" to "sec","target" to seconds)
 }
 // Optional preferences narrow a snapshot only. Never grant equipment or erase profile safety flags.
 private fun optionalRoutineProfile(p:JSONObject,onlyBody:Boolean,avoidImpact:Boolean):JSONObject{
  if(!onlyBody&&!avoidImpact)return p
  return p.copyJson().apply {
   if(onlyBody){
    val materials=p.a("materials46").strings().filter { it=="space" }
    put("equipment","body").put("dumbbellsAvailable",false)
     .put("bench",false).put("step",false).put("gymEquipment23",arr(emptyList<String>()))
     .put("materials46",arr(materials))
   }
   if(avoidImpact)put("restrictions",p.o("restrictions").copyJson().put("noImpact",true))
  }
 }
 fun steps(day:JSONObject,p:JSONObject):List<JSONObject>{
  val sessionProfile=routineExecutionProfile(p,day)
  val renderedProfile=if(day.s("id").startsWith("monarca-routine-"))
   optionalRoutineProfile(sessionProfile,day.b("optionalBodyOnly"),day.b("optionalImpactLimited"))
  else sessionProfile
  return guidedSteps(day,renderedProfile)
 }
 private fun guidedSteps(day:JSONObject,p:JSONObject,
  complementAllowed:(Exercise)->Boolean={rules.compatible(it,p)},
  cooldownRank:(String,String)->String=ProfileSignature::stable,
  orderedMobility:((Category?,String)->List<Exercise>)?=null,
  phasesByExercises:MutableMap<List<String>,Pair<Exercise?,Exercise?>>?=null):List<JSONObject>{
  val items=day.a("items").objects();if(items.isEmpty())return emptyList();val out=mutableListOf<JSONObject>();val phase=if(day.b("unifiedPlanning") || items.any{it.b("unifiedPlanning")}) null
   else phase(items,p);val sec=phaseSeconds(p)
  val source=day.optJSONObject("sourceSequence")
  val automatic = day.b("autoRoutineExtras") && source==null
  val mainExercises=if(automatic)items.mapNotNull{catalog.byId[it.s("id")]} else emptyList()
  fun phases():Pair<Exercise?,Exercise?> {
   if(!automatic)return phase to phase
   val opening=if(day.b("variedTimedComplements"))routineOpening(day,p,mainExercises,complementAllowed)
    else CardioProgression.warmup(catalog,rules,p)
   return opening to routineCooldown(day,items,opening,complementAllowed,cooldownRank)
  }
  // The cache belongs to a single choose call with a fixed date, category
  // and profile. Different doses do not affect the selected start or finish.
  val (opening,closing)=if(automatic&&phasesByExercises!=null)
   phasesByExercises.getOrPut(items.map{it.s("id")},::phases) else phases()
  val usedComplements=(mainExercises.map{it.id}+listOfNotNull(opening?.id,closing?.id)).toMutableSet()
  fun addPhase(e:Exercise?,kind:String,label:String,seconds:Int){
   if(e!=null)out+=obj("kind" to kind,"id" to e.id,"label" to "$label · ${e.name}",
    "seconds" to seconds,"unit" to "sec","target" to seconds)
  }
  val openingSeconds=if(automatic&&!rules.active(p)&&!rules.gate(p).reduced)day.i("coordinatedWarmupSeconds").takeIf{it in sec..210}?:sec else sec
  val (longBefore,longAfter)=LongRoutineCompletion.extras(this,day,p,complementAllowed)
  addPhase(opening,"preparation","Calentamiento progresivo",openingSeconds)
  out.addAll(longBefore)
  if(source!=null){var itemIndex=0;for((bi,b)in source.a("steps").objects().withIndex()){if(b.s("kind")!="exercise"){out+=b.copyJson().put("blockIndex",bi);continue};val e=catalog.byId[b.s("exerciseId")]?:continue;val x=b.copyJson();val unit=b.s("unit",e.unit);for(si in 0 until b.i("sets",1)){out+=obj("kind" to "exercise","id" to e.id,"label" to e.name,"target" to b.i("target"),"unit" to unit,"side" to b.s("side"),"seconds" to if(unit=="sec")b.i("target") else workSeconds(e,x),"itemIndex" to itemIndex,"setIndex" to si,"sets" to b.i("sets"),"blockIndex" to bi);if(b.i("restSeconds")>0&&si<b.i("sets")-1)out+=obj("kind" to "rest","label" to "Descanso","seconds" to b.i("restSeconds").coerceIn(30,90),"blockIndex" to bi)};itemIndex++}}
  else{val rounds=p.s("blockMode22")=="rounds";val sequence=if(rounds)(0 until (items.maxOfOrNull{it.i("sets")}?:0)).flatMap{s->items.withIndex().filter{it.value.i("sets")>s}.map{Triple(it.index,s,it.value)}} else items.withIndex().flatMap{(i,x)->(0 until x.i("sets")).map{Triple(i,it,x)}}
   for((ix,v)in sequence.withIndex()){val (i,s,x)=v;val e=catalog.byId[x.s("id")]?:continue;val prescribed=seriesTarget(x,s);out+=obj("kind" to "exercise","id" to e.id,"label" to e.name,"target" to prescribed,"unit" to x.s("unit",e.unit),"side" to x.s("side"),"seconds" to workSeconds(e,x,prescribed),"itemIndex" to i,"setIndex" to s,"sets" to x.i("sets"),"blockIndex" to i);if(ix<sequence.lastIndex&&(!rounds||sequence[ix+1].second!=s)){
    val completedPair = !rounds && sequence[ix+1].first != i && (i+1)%2==0
    if(rounds || completedPair){
     val slot=if(rounds)s else (i+1)/2-1
     val relevant=if(rounds)items else items.subList(i-1,i+1)
     transitionMobility(day,p,relevant.mapNotNull{catalog.byId[it.s("id")]},slot,usedComplements,complementAllowed,orderedMobility)
      ?.let{out+=it.put("blockIndex",i)}
    }
    val restSeconds=if(x.b("coordinatedPlan")) maxOf(rest(p),x.i("rest",rest(p)).coerceIn(30,90))
     else rest(p)
    out+=obj("kind" to "rest","label" to "Descanso","seconds" to restSeconds,"blockIndex" to i)
   }}
  }
  out.addAll(longAfter)
  addPhase(closing,"cooldown","Cierre suave",if(automatic)30 else sec);return out
 }
 fun minutes(r:JSONObject,p:JSONObject)=ceil(steps(r,p).sumOf{it.n("seconds")}/60).toInt()
 private fun predictedSeconds(steps:List<JSONObject>, learned:Map<String,Double>):Long =
  steps.sumOf { step ->
   val seconds=step.i("seconds").coerceAtLeast(0)
   val factor=if(step.s("kind")=="exercise"&&step.s("unit")=="reps")learned[step.s("id")] else null
   CoordinatorLocalLearning.predictedStep(seconds,factor?:1.0)
  }

 // A change in dosage never carries forward an automatic increase in weight.
 private fun adjustableDoses(e:Exercise, top:JSONObject, p:JSONObject, adjustable:Boolean,
  raiseWithinCatalog:Boolean=false,expanded:Boolean=false):List<JSONObject> {
  val sets=top.i("sets",1).coerceAtLeast(1)
  val target=top.i("target",1).coerceAtLeast(1)
  val recorded=top.has("coordinatedSetTargets")
  val catalogRange=e.raw.a("repRange19").ints()
  val ceiling=if(raiseWithinCatalog&&!recorded&&catalogRange.size>=2&&e.raw.optJSONObject("doseCap46")==null&&
    !e.raw.b("pack23")&&!rules.active(p)&&p.n("trainingScale",1.0)>=1.0)
   maxOf(target,minOf(catalogRange.last(), target+2)) else target
  val minimum=if(adjustable)maxOf(1,(target+1)/2) else target
  return (1..sets).flatMap { count ->
   if(expanded&&adjustable&&!recorded&&!top.b("coordinatedLoadIncrease")) {
    TrainingSessionCoordinator.timedSetTargets(count,minimum,ceiling).map { targets ->
     if(count==sets&&targets.all{it==target})top else top.copyJson()
      .put("sets",count).put("target",targets.first()).apply{
       remove("coordinatedDoseReason")
       if(targets.distinct().size>1)put("coordinatedSetTargets",arr(targets))
      }
    }.toList()
   } else listOf(minimum,(minimum+ceiling)/2,target,ceiling).distinct().sorted().map { reps ->
    if(count==sets&&reps==target)top else top.copyJson().put("sets",count).put("target",reps).also { row ->
     row.remove("coordinatedDoseReason")
     if(recorded)row.put("coordinatedSetTargets",arr((0 until count).map { seriesTarget(top,it).coerceAtMost(reps) }))
     if(row.b("coordinatedLoadIncrease")){
      row.remove("coordinatedLoadIncrease")
      row.remove("coordinatedLoadKg")
     }
    }
   }
  }
 }

 // A tie-break for the fallback search only. It estimates contribution
 // using the existing dose and rest; the final rendered guide still sets time.
 private fun timedDoseContribution(e:Exercise,row:JSONObject,p:JSONObject):Int {
  val sets=row.i("sets",1)
  val work=(0 until sets).sumOf { index ->
   workSeconds(e,row,seriesTarget(row,index))
  }
  if(p.s("blockMode22")=="rounds")return work
  return work + sets*maxOf(rest(p),row.i("rest",rest(p)).coerceIn(30,90))
 }
 // Search ordering only: never changes a dose or approves an out-of-range guide.
 private fun timedDoseFitPriority(e:Exercise,doses:List<JSONObject>,p:JSONObject,share:Long):Int {
  val distance=doses.minOfOrNull { kotlin.math.abs(timedDoseContribution(e,it,p)-share) }?:return -180
  return (160L-distance*2L).coerceIn(-180L,160L).toInt()
 }
 // Joint search across families and allowed doses, last resort after the normal
 // objective-first generator. Only the rendered guide can accept a candidate.
 private fun timedFamilyDoses(pool:List<ActivityMetadata>,p:JSONObject,
  pace:Map<String,Double>,seed:String,
  affinity:(ActivityMetadata,JSONObject)->Int={_,_->0},choices:(Exercise)->List<JSONObject>
 ):List<List<TimedFamilyChoice<JSONObject>>> {
  return pool.groupBy{it.routineFamilyId}.values.map { family ->
   family.flatMap { meta ->
    val e=catalog.byId.getValue(meta.id)
    val variety=(ProfileSignature.stable(seed,e.id).hashCode() and 31)
    choices(e).map { row ->
     val r=if(row.b("coordinatedPlan"))maxOf(rest(p),row.i("rest",rest(p)).coerceIn(30,90)) else rest(p)
     val work=(0 until row.i("sets",1)).sumOf { set ->
      val seconds=workSeconds(e,row.copyJson().put("target",seriesTarget(row,set)))
      val factor=if(row.s("unit",e.unit)=="reps")pace[e.id] else null
      CoordinatorLocalLearning.predictedStep(seconds,factor?:1.0).toInt()
     }
     val preference=affinity(meta,row).coerceIn(0,10000)*32+variety
     TimedFamilyChoice(row,work+row.i("sets",1)*r,r,
      if(meta.technicalLevel==3)1 else 0, preference)
    }
   }.sortedByDescending{it.preference}.distinctBy{Triple(it.total,it.rest,it.technical)}
  }.filter{it.isNotEmpty()}
 }
 private fun timedBlockProof(families:List<List<TimedFamilyChoice<JSONObject>>>,
  count:Int,band:LongRange,p:JSONObject,minutes:Int,group:Category):String? {
  if(families.size<count)return "FAMILIAS=${families.size}/$count"
  if(p.s("blockMode22")=="rounds")return null
  val low=families.map{family->family.minOf{it.total}}.sorted().take(count).sum()-90
  // Every option already includes its last rest, which the actual guide never plays.
  val shortestFinalRest=families.minOf { family -> family.minOf { it.rest } }
  val easy=p.s("intensityPreference","baja") in setOf("baja","low")
  val openingCandidates=routineCardioCandidates(group,p).toList()
  // Use the group's cap only when a candidate cannot be consumed by a main slot.
  // Otherwise the renderer may fall back to a different compatible warm-up.
  val primaryIds=families.map { it.first().row.s("id") }.toHashSet()
  val cardioCap=if(openingCandidates.any { it.id !in primaryIds })
   openingCandidates.maxOf { TimedRoutineComplements.cardioCeiling(it,easy) }
  else if(easy)210 else 180
  val maxWarmup=maxOf(phaseSeconds(p),minOf(minutes*5,cardioCap)-(if(count>=6)15 else 0))
  val high=families.map{family->family.maxOf{it.total}}.sortedDescending().take(count).sum()-
   shortestFinalRest+maxWarmup+30+15*((count-1)/2)
  // Ignore setup for the lower bound; permit all approved extras for the upper bound.
  return when {
   low>band.last -> "MINIMO_AL_MENOS:$low"
   high<band.first -> "MAXIMO_A_LO_SUMO:$high"
   else -> null
  }
 }
 private fun provenTimedOptions(families:List<List<TimedFamilyChoice<JSONObject>>>,p:JSONObject,group:Category) =
  timedStrengthDurations.flatMap { minutes ->
   val window=TrainingSessionCoordinator.durationBand(minutes)
   timedStrengthCounts(minutes).filter{timedBlockProof(families,it,window,p,minutes,group)!=null}.map { TimedStrengthOption(minutes,it) }
  }.toSet()

 private fun timedFamilyFit(
  pool:List<ActivityMetadata>, count:Int, band:LongRange, p:JSONObject, minutes:Int, group:Category,
  pace:Map<String,Double>, seed:String, maxTechnicalThree:Int,
  choices:(Exercise)->List<JSONObject>, elapsed:(List<JSONObject>)->Long,
  opening:(List<JSONObject>)->Int, trace:((String)->Unit)?,
  checkpoint:()->Unit={}, affinity:(ActivityMetadata,JSONObject)->Int
 ):List<JSONObject>? {
  if(p.s("blockMode22")=="rounds")return null
  val families=timedFamilyDoses(pool,p,pace,seed,affinity,choices)
  timedBlockProof(families,count,band,p,minutes,group)?.let{trace?.invoke(it);return null}
  fun fits(rows:List<JSONObject>):Boolean {
   val time=elapsed(rows)
   return time in band || time<band.first&&opening(rows)>0
  }
  // A second deterministic order keeps different ties in the five-second bins.
  return (TrainingSessionCoordinator.fitFamilies(families,count,band,maxTechnicalThree,checkpoint,::fits)
   ?: TrainingSessionCoordinator.fitFamilies(families.asReversed(),count,band,maxTechnicalThree,checkpoint,::fits))
   .also { if(it==null)trace?.invoke("BUSQUEDA_SIN_AJUSTE") }
 }
 private fun goalWork(row:JSONObject,e:Exercise,meta:ActivityMetadata,goal:String,tags:Set<String>):Long {
  val weight=DeterministicSelection.goalScore(meta,goal,tags)
  return weight.toLong() * (0 until row.i("sets",1)).sumOf { index ->
   workSeconds(e,row.copyJson().put("target",seriesTarget(row,index))).toLong()
  }
 }

 // Conservative previews only remove combinations when too few distinct
 // compatible families exist. No claim is made that selectable counts fit time.
 internal fun profileTimedFamilyLimit(p:JSONObject,date:LocalDate=LocalDate.now()):Int? {
  val selected=MonarchProfileAdapter.from(p,date)?:return null
  if(selected.mode!="rutinas"||!rules.gate(p).ok)return null
  val level=if(rules.gate(p).reduced||rules.active(p)) selected.experience.ordinal
   else RankXp.trainingLevel(selected.experience.ordinal,p.i("hunterXpRankIndex"))
  val profile=selected.copy(experience=Experience.values()[level])
  val source=planningSource(p)
  return profile.weekly.distinct().filter{it in 0..2}.map { group ->
   source.compatible(profile,Category.values()[group],if(profile.experience==Experience.BEGINNER)2 else 3)
    .map{it.routineFamilyId}.distinct().size
  }.minOrNull()
 }
 internal fun profileProvenUnavailable(p:JSONObject,logs:JSONObject,date:LocalDate=LocalDate.now()):Set<TimedStrengthOption> {
  val cap=profileTimedFamilyLimit(p,date)?:return emptySet()
  val blocked=timedStrengthDurations.flatMap { minutes ->
   timedStrengthCounts(minutes).filter{it>cap}.map{TimedStrengthOption(minutes,it)}
  }.toMutableSet()
  // Once sessions exist, keep the conservative family proof only. A saved
  // profile's dated plan uses its own live pace/history, progression and pin.
  if(logs.length()!=0)return blocked
  val profile=MonarchProfileAdapter.from(p,date)?:return blocked
  for(group in profile.weekly.distinct().filter{it in 0..2}){
   choose(p,"strength","profile-preview",logs=logs,date=date.toString(),
    trainingProfile=profile.copy(weekly=List(7){group}),timingAvailability={ pairs ->
     blocked.addAll(pairs.map{TimedStrengthOption(it.first,it.second)})
    })
  }
  return blocked
 }
 private fun routineEligibleMetadata(mode:String,effective:JSONObject,requestedPlanningLevel:Int,category:Category,avoidImpact:Boolean,onlyBody:Boolean,allowGymBodyAssist:Boolean=false,checkpoint:()->Unit={}):List<ActivityMetadata> {
  val all=planningSource(effective).verified()
  val selected=all.filter { row ->
   checkpoint()
   val exercise=catalog.byId[row.id]?:return@filter false
   (if(mode=="gym")exercise.gym || allowGymBodyAssist&&effective.b("bodyAvailable",true)&&!exercise.gym&&exercise.equipment=="body" ||
     category==Category.MOBILITY&&row.category==Category.MOBILITY&&effective.b("bodyAvailable",true)&&!exercise.gym&&exercise.equipment=="body" ||
     !exercise.gym&&exercise.equipment=="body"&&effective.b("bodyAvailable",true)&&
      "bench" in row.equipment&&"bench" in effective.a("gymEquipment23").strings() ||
     !exercise.gym&&exercise.equipment=="db"&&effective.b("dumbbellsAvailable",false)&&
      NativeLoadReferences.declaredDumbbellWeights(effective).isNotEmpty() else !exercise.gym) &&
    (!avoidImpact||!exercise.impact&&!exercise.power) &&
    (!onlyBody||row.equipment.all{it=="space"})&&rules.compatible(exercise,effective,maxPlanningLevel=requestedPlanningLevel)
  }
  // Today’s declared equipment owns the request. If no selected apparatus
  // can actually train this category, use accessible bodyweight movements
  // only when the real profile explicitly permits them.
  if(mode!="gym"||allowGymBodyAssist||!effective.b("bodyAvailable",true))return selected
  val profile=MonarchProfileAdapter.from(effective)?:return selected
  if(selected.any{it.category==category&&EligibilityPolicy.compatible(it,profile,RoutineLevel.values()[requestedPlanningLevel].maxTechnical)})return selected
  val body=all.filter{row->
   checkpoint()
   val exercise=catalog.byId[row.id]?:return@filter false
   row.category==category&&!exercise.gym&&exercise.equipment=="body"&&
    row.equipment.all{it=="space"}&&(!avoidImpact||!exercise.impact&&!exercise.power)&&
    rules.compatible(exercise,effective,maxPlanningLevel=requestedPlanningLevel)&&
    EligibilityPolicy.compatible(row,profile,RoutineLevel.values()[requestedPlanningLevel].maxTechnical)
  }
  return (selected+body).distinctBy{it.id}
 }
 internal fun generatorProvenUnavailable(mode:String,type:String,requestedLevel:Int,p:JSONObject,
   logs:JSONObject,avoidImpact:Boolean,onlyBody:Boolean,history:TrainingHistory,
   date:LocalDate=LocalDate.now(),learnedPace:Map<String,Double> = emptyMap()):Set<TimedStrengthOption> {
  var unavailable=emptySet<TimedStrengthOption>()
  generateRoutineOptions(mode,type,requestedLevel,10,"availability",p,logs,date,avoidImpact,onlyBody,
   history=history,learnedPace=learnedPace,availability={unavailable=it})
  return unavailable
 }
 internal fun generateRoutineOptions(mode: String, type: String, requestedLevel: Int,
  duration: Int, variation: String, p: JSONObject, logs: JSONObject,
  date: LocalDate = LocalDate.now(), avoidImpact: Boolean = false,
  onlyBody: Boolean = false, cardioIntervals: Boolean = false, cardioContinuous: Boolean = false,
  history: TrainingHistory? = null, requestedCount: Int? = null,
  learnedPace:Map<String,Double> = emptyMap(),learnedPriorities:Map<String,Int> = emptyMap(),
  timedSearchTrace:((String)->Unit)?=null,availability:((Set<TimedStrengthOption>)->Unit)?=null,
  automaticStrengthCount:Boolean=false, recentCombinations:List<String> = emptyList(), checkpoint:()->Unit={},
  allowTimedShortfall:Boolean=false,allowGymBodyAssist:Boolean=false,
  proposalLimit:Int?=6,onAcceptedRoutine:((JSONObject)->Unit)?=null): List<JSONObject> {
  require(proposalLimit==null || proposalLimit>0)
  checkpoint()
  if (duration !in RoutineDurationPolicy.supported || (mode == "gym" && onlyBody)) return emptyList()
  val category = CategoryMapper.normalize(type) ?: return emptyList()
  fun routineSignature(plan:JSONObject)=generatedExerciseSignature(plan){id->routineCatalogFamily(catalog,id)}
  // A legacy explicit count outside its timed band cannot silently become
  // a different workout. The automatic generator still searches every safe count.
  if (category in listOf(Category.UPPER,Category.CENTRAL,Category.LOWER) && !automaticStrengthCount &&
   requestedCount!=null && requestedCount !in timedStrengthCounts(duration)) return emptyList()
  val specializedCardio = (cardioIntervals || cardioContinuous) && category == Category.CARDIO
  val effective = optionalRoutineProfile(p,onlyBody,avoidImpact)
  if (onlyBody && !effective.b("bodyAvailable",true)) return emptyList()
  val profile = MonarchProfileAdapter.from(effective, date) ?: return emptyList()
  if (requestedLevel !in RoutineLevel.values().indices) return emptyList()
  val rankIndex = effective.i("hunterXpRankIndex").coerceIn(0,5)
  val effectiveLevel = if(BodyMapRestrictions.hasSelection(effective))requestedLevel else RankXp.trainingLevel(requestedLevel,rankIndex)
  val routineLevel = RoutineLevel.values()[effectiveLevel]
  val doseProfile = effective.copyJson().put("difficulty",listOf("basic","intermediate","advanced")[effectiveLevel])
  if (!rules.gate(effective).ok) return emptyList()
  val bodyMapLimited=BodyMapRestrictions.permitsCompatibleShortfall(effective)
  val efforts = history?.efforts ?: MonarchLegacyHistory.efforts(logs,catalog)
  val interruptions = history?.interruptions ?: MonarchLegacyHistory.interruptions(logs,catalog)
  val adaptation = CategoryEffortPolicy.decide(efforts,date,category,interruptions)
  if (specializedCardio) {
   val plans=guidedCardioRoutines(this, mode, effectiveLevel, duration, doseProfile, date,
    avoidImpact, onlyBody, cardioContinuous, adaptation)
   // Specialized sessions keep their approved interval/continuous dosage;
   // only the eligible movement order can vary between requests.
   return if(proposalLimit==null)plans.sortedBy{routineSignature(it) in recentCombinations}
   else RoutineVariety.preferFresh(plans,recentCombinations,::routineSignature)
  }
  // An optional routine's explicit level owns the material/planning filter.
  // Preserve the real profile for clinical checks, experience technical cap,
  // intensity, equipment and dose. Never rewrite its saved difficulty.
  val metadata=routineEligibleMetadata(mode,effective,requestedLevel,category,avoidImpact,onlyBody,allowGymBodyAssist,checkpoint)
  checkpoint()
  val source = object : ActivityRepositoryInterface {
   override val revision = "routine"
   override fun all() = metadata
   override fun verified() = metadata
  }
  val kind = when (category) {
   com.huntersystem.app.planning.Category.CARDIO -> "cardio"
   com.huntersystem.app.planning.Category.MOBILITY -> "recovery"
   else -> "strength"
  }
  if(automaticStrengthCount && requestedCount==null && kind=="strength" && availability==null) {
   val band=TrainingSessionCoordinator.durationBand(duration)
   // The learned clock may fit while the guide displayed to the user does not.
   // Try the approved nominal clock at most once, only after such a mismatch.
   // Never relax the recovery, technical, equipment, dose or duration rules.
   val nominalFallbackAllowed = learnedPace.isNotEmpty() &&
    adaptation !in setOf(Adaptation.RECOVER_ONE,Adaptation.REDUCE_TWO) &&
    !rules.active(effective) && !rules.gate(effective).reduced && !feedback(logs,date.toString()).strain
   var triedNominalFallback=false
   val seen=RoutineVariety.recent(recentCombinations).toSet()
   var fallback=emptyList<JSONObject>()
   var bodyMapFallback=emptyList<JSONObject>()
   var additionalSizes=0
   fun unseen(valid:List<JSONObject>):List<JSONObject> {
    if(seen.isEmpty())return valid
    val fresh=valid.filterNot{routineSignature(it) in seen}
    if(fresh.isEmpty() && fallback.isEmpty())fallback=valid
    return fresh
   }
   for (size in AutomaticTimedCount.order(duration,adaptation)) {
    // Retain a fitting answer while checking nearby counts for a fresh one.
    if(fallback.isNotEmpty() && additionalSizes++>=2)break
    checkpoint()
    val offers=generateRoutineOptions(mode,type,requestedLevel,duration,variation,p,logs,date,avoidImpact,
     onlyBody,cardioIntervals,cardioContinuous,history,size,learnedPace,learnedPriorities,
     timedSearchTrace=timedSearchTrace,automaticStrengthCount=true,recentCombinations=recentCombinations,checkpoint=checkpoint,
     proposalLimit=proposalLimit,onAcceptedRoutine=onAcceptedRoutine)
    val valid=offers.filter { it.i("coordinatedSeconds").toLong() in band && !it.b("coordinatedTimeLimitedByDose") }
    if(bodyMapLimited){
     val shorter=offers.filter { it.b("coordinatedTimeLimitedByDose") &&
      BodyMapRestrictions.withinRequestedBudget(it.i("coordinatedSeconds").toLong(),
       it.i("learnedEstimatedSeconds",it.i("coordinatedSeconds")).toLong(),duration) }
     if((shorter.maxOfOrNull{it.i("coordinatedSeconds")}?:0) >
       (bodyMapFallback.maxOfOrNull{it.i("coordinatedSeconds")}?:0))bodyMapFallback=shorter
    }
    unseen(valid).takeIf{it.isNotEmpty()}?.let{return it}
    if(valid.isEmpty()&&nominalFallbackAllowed&&!triedNominalFallback&&offers.isNotEmpty()){
     triedNominalFallback=true
     checkpoint()
     timedSearchTrace?.invoke("RITMO_APRENDIDO_SIN_GUIA_COMPATIBLE")
     val nominal=generateRoutineOptions(mode,type,requestedLevel,duration,variation,p,logs,date,avoidImpact,
      onlyBody,cardioIntervals,cardioContinuous,history,size,emptyMap(),learnedPriorities,
      timedSearchTrace=timedSearchTrace,automaticStrengthCount=true,recentCombinations=recentCombinations,checkpoint=checkpoint,
     proposalLimit=proposalLimit,onAcceptedRoutine=onAcceptedRoutine)
      .filter{it.i("coordinatedSeconds").toLong() in band}
     unseen(nominal).takeIf{it.isNotEmpty()}?.let{return it}
    }
   }
   if(fallback.isNotEmpty())return fallback
   if(bodyMapFallback.isNotEmpty())return bodyMapFallback
   // The requested time is a budget, not a reason to manufacture training.
   // Only after trying the entire strict count search, keep the longest
   // compatible existing-dose alternative; disclose its measured duration.
   var shorter=emptyList<JSONObject>()
   for(size in AutomaticTimedCount.order(duration,adaptation).sortedDescending()){
    checkpoint()
    val candidates=generateRoutineOptions(mode,type,requestedLevel,duration,variation,p,logs,date,avoidImpact,
     onlyBody,cardioIntervals,cardioContinuous,history,size,learnedPace,learnedPriorities,
     timedSearchTrace=timedSearchTrace,automaticStrengthCount=true,recentCombinations=recentCombinations,
     checkpoint=checkpoint,allowTimedShortfall=true,proposalLimit=proposalLimit,onAcceptedRoutine=onAcceptedRoutine)
     .filter{it.b("coordinatedTimeLimitedByDose") && BodyMapRestrictions.withinRequestedBudget(
      it.i("coordinatedSeconds").toLong(),it.i("learnedEstimatedSeconds",it.i("coordinatedSeconds")).toLong(),duration)}
    if((candidates.maxOfOrNull{it.i("coordinatedSeconds")}?:0)>(shorter.maxOfOrNull{it.i("coordinatedSeconds")}?:0))shorter=candidates
   }
   fun balanced(rows:List<JSONObject>):List<JSONObject> = rows.mapNotNull { row ->
    checkpoint()
    LongRoutineCompletion.complete(this,row,effective,duration,mode,category,requestedLevel,date,adaptation,
     learnedPace,feedback(logs,date.toString()).strain,timedSearchTrace)
   }
   balanced(shorter).takeIf{it.isNotEmpty()}?.let{return it}
   // Gym profiles can also have bodyweight explicitly available. Only
   // after machine-only search fails, try a clearly labeled mixed strength
   // block of the same group, with at least one actual gym movement.
   if(mode=="gym"&&effective.b("bodyAvailable",true)&&!rules.active(effective)&&!rules.reduced(effective)&&
      adaptation !in setOf(Adaptation.RECOVER_ONE,Adaptation.REDUCE_TWO)){
    var mixed=emptyList<JSONObject>()
    for(size in AutomaticTimedCount.order(duration,adaptation).sortedDescending()){
     checkpoint()
     val rows=generateRoutineOptions(mode,type,requestedLevel,duration,variation,p,logs,date,avoidImpact,
      onlyBody,cardioIntervals,cardioContinuous,history,size,learnedPace,learnedPriorities,
      timedSearchTrace=timedSearchTrace,automaticStrengthCount=true,recentCombinations=recentCombinations,
      checkpoint=checkpoint,allowTimedShortfall=true,allowGymBodyAssist=true,proposalLimit=proposalLimit,onAcceptedRoutine=onAcceptedRoutine)
     val complete=rows.filter{it.i("coordinatedSeconds").toLong() in band&&!it.b("coordinatedTimeLimitedByDose")}
     if(complete.isNotEmpty())return complete
     if((rows.maxOfOrNull{it.i("coordinatedSeconds")}?:0)>(mixed.maxOfOrNull{it.i("coordinatedSeconds")}?:0))mixed=rows
    }
    balanced(mixed).takeIf{it.isNotEmpty()}?.let{return it}
    if((mixed.maxOfOrNull{it.i("coordinatedSeconds")}?:0)>(shorter.maxOfOrNull{it.i("coordinatedSeconds")}?:0))shorter=mixed
   }
   return shorter
  }
  val evidence=if(kind=="strength"&&automaticStrengthCount)
   routineEvidence.forRoutine(effective.i("age"),profile.primaryGoal,profile.rounds) else emptyList()
  val evidenceActions=evidence.flatMap{it.actions}.toSet()
  val priorTraining=if("prefer_equivalent_variants" in evidenceActions) {
   val pastIds=recent(logs,date.toString(),21).filter{it.second.b("complete")}.flatMap { (_, log) ->
    log.a("items").objects().map { row -> row.s("id") }
   }.toSet()
   metadata.filter{it.category==category&&it.id in pastIds}
  } else emptyList()
  val evidencePriority=if(evidenceActions.isEmpty())emptyMap() else metadata.asSequence()
   .filter{it.category==category}.mapNotNull{candidate->
    val anchor=if("prefer_main_patterns" in evidenceActions&&catalog.byId[candidate.id]?.role=="primary")3 else 0
    val variationBonus=if(priorTraining.none{it.id==candidate.id} &&
     priorTraining.any{it.familyId==candidate.familyId&&it.technicalLevel>=candidate.technicalLevel})2 else 0
    (anchor+variationBonus).takeIf{it>0}?.let{candidate.id to it}
   }.toMap()
  val offers = linkedMapOf<List<String>, JSONObject>()
  val configuredCount=if(kind=="strength") {
   requestedCount?.let{if(automaticStrengthCount)it.coerceIn(1,AutomaticTimedCount.MAX) else timedStrengthCount(duration,it)} ?: timedStrengthCounts(duration).first.takeIf{it>1}
  } else requestedCount?.coerceIn(1,AutomaticTimedCount.MAX)
  val count=if((bodyMapLimited||allowTimedShortfall)&&configuredCount!=null){
   val technicalCap=minOf(routineLevel.maxTechnical,when(adaptation){
    Adaptation.RECOVER_ONE->1
    Adaptation.REDUCE_TWO->2
    else->if(profile.experience==Experience.BEGINNER)2 else 3
   })
   val eligible=source.compatible(profile,category,technicalCap).count{
    adaptation!=Adaptation.RECOVER_ONE||it.intensity==Intensity.LOW
   }
   if(eligible==0)return emptyList()
   minOf(configuredCount,eligible)
  }else configuredCount
  val request = RoutineRequest(category, duration, routineLevel, date, "$mode|$variation", count)
  val band=TrainingSessionCoordinator.durationBand(duration)
  val budgetSeconds=band.last
  val tags=PersonalGoalInterpreter.forAssignment(profile.customGoal).tags
  val conservative=adaptation==Adaptation.RECOVER_ONE||adaptation==Adaptation.REDUCE_TWO||
    rules.active(effective)||rules.gate(effective).reduced||feedback(logs,date.toString()).strain
  val advanced=kind=="strength" && requestedLevel==2 && advancedProfile(effective,profile) &&
   !conservative && !rules.reduced(effective)
  val progressionHistory=if(advanced) advancedHistory(logs,date,category,efforts,
   GroupEvolution.feedback(logs,date.toString(),when(category){
    Category.UPPER -> "upper"
    Category.CENTRAL -> "core"
    else -> "lower"
   },effective,catalog)) else null
  val evidencePriorities=learnedPriorities.toMutableMap().apply {
   evidencePriority.forEach { (id,bonus) -> put(id,(get(id)?:0)+bonus) }
   if(allowGymBodyAssist)metadata.filter{catalog.byId[it.id]?.gym==true}.forEach{put(it.id,(get(it.id)?:0)+500)}
   if(advanced) metadata.filter{it.category==category}.forEach { m ->
    val bonus=MilitaryTraining.priority(catalog.byId.getValue(m.id),category)
    if(bonus>0)put(m.id,(get(m.id)?:0)+bonus)
   }
  }
  val dosesById=mutableMapOf<Pair<String,Boolean>,List<JSONObject>>()
  fun choicesFor(exercise:Exercise,expanded:Boolean=false):List<JSONObject> = dosesById.getOrPut(exercise.id to expanded) {
    val localDose=localInitialDose(exercise,doseProfile,kind,logs,date.toString(),
      adaptation in setOf(Adaptation.RECOVER_ONE,Adaptation.REDUCE_TWO))
    val base=localDose?:libraryDose(exercise,doseProfile,kind)
    val dose=if(localDose!=null)rules.groupDose(exercise,doseProfile,kind,base,
     logs,date.toString(),rules.gate(effective),true)
     else cap(exercise,doseProfile,rules.groupDose(exercise,doseProfile,kind,base,
      logs,date.toString(),rules.gate(effective),conservative),logs,date.toString(),rules.gate(effective))
    val repetitions=dose.s("unit",exercise.unit)=="reps"
    val simple=kind=="strength"&&repetitions&&!conservative&&!exercise.impact&&!exercise.power&&!exercise.raw.b("highSkill46")
    val last=if(simple) priorConfirmedRepetitions(logs,date.toString(),exercise) else emptyList()
    val evidenceCeiling=if(kind=="strength"&&repetitions)
     OfflineStrengthDosePolicy.maximumSets(minOf(requestedLevel,profile.experience.ordinal),dose.i("sets",1),
      last,conservative&&localDose==null,exercise.impact||exercise.power||exercise.raw.b("highSkill46"),effective.i("age")>=18)
     else dose.i("sets",1).coerceAtLeast(1)
    // Strength starting limits do not change timed cardio catalog doses.
    dose.put("sets",minOf(dose.i("sets",1).coerceAtLeast(1),evidenceCeiling))
     .put("unifiedPlanning",true).put("noAutoLoad",true).put("coordinatedPlan",true)
     .put("hunterRankPlanningLevel",effectiveLevel)
    val progressed=progressionHistory?.applyTo(exercise,dose,true)==true
    adjustableDoses(exercise,dose,doseProfile,simple,raiseWithinCatalog=simple&&last.isEmpty(),
     expanded=expanded&&last.isEmpty())
     .filter{progressed||last.isEmpty()||it.i("sets",1)*it.i("target",1)<=last.sum()}
  }
  if(availability!=null) {
   if(kind=="strength"&&!conservative){
    val pool=source.compatible(profile,category,routineLevel.maxTechnical)
    val families=timedFamilyDoses(pool,effective,learnedPace,"availability"){choicesFor(it)}
    availability(provenTimedOptions(families,effective,category))
   } else availability(emptySet())
   return emptyList()
  }
  // All fits below use the same immutable profile snapshot. Cache only checks
  // that depend on that snapshot, never the order or contents of a proposal.
  val guideProfile=optionalRoutineProfile(p,onlyBody,avoidImpact)
  val complementEligibility=mutableMapOf<String,Boolean>()
  fun allowedComplement(exercise:Exercise)=complementEligibility.getOrPut(exercise.id){
   rules.compatible(exercise,guideProfile)
  }
  fun renderCandidate(candidate:JSONObject)=guidedSteps(candidate,guideProfile,::allowedComplement)
  fun accept(proposal:RoutineProposal, prepared:List<JSONObject>?=null):Boolean {
   checkpoint()
   val exercises=proposal.ids.map{catalog.byId.getValue(it)}
   if(allowGymBodyAssist && exercises.none{it.gym})return false
   val key=ProfileSignature.stable("$date|$mode|$type|$requestedLevel|$duration|$variation",proposal.ids.joinToString("|"))
   val result=obj("id" to "monarca-routine-$key", "unifiedPlanning" to true,
    "autoRoutineExtras" to (kind=="strength"),"variedTimedComplements" to (kind=="strength"),"optionalBodyOnly" to onlyBody,
    "optionalImpactLimited" to avoidImpact,"progressCategory" to category.code)
   val choices=exercises.map{choicesFor(it)}
   var rendered=emptyList<JSONObject>()
   fun elapsed(rows:List<JSONObject>):Long {
    result.put("items",arr(rows))
    rendered=renderCandidate(result)
    return predictedSeconds(rendered,learnedPace)
   }
   // For a fixed proposal, rep/hold targets change work time but don't
   // change rests or the placement of cardio/mobility. Only sets, rest and
   // whether the row is coordinated affect that part of the guide.
   val workCache=mutableMapOf<JSONObject,Long>()
   val fixedTimeByShape=mutableMapOf<List<Triple<Int,Int,Boolean>>,Long>()
   fun fitElapsed(rows:List<JSONObject>):Long {
    checkpoint()
    val work=rows.sumOf { row -> workCache.getOrPut(row) {
     val exercise=catalog.byId.getValue(row.s("id"))
     val pace=if(row.s("unit",exercise.unit)=="reps") learnedPace[exercise.id] ?: 1.0 else 1.0
     (0 until row.i("sets")).sumOf { set ->
      CoordinatorLocalLearning.predictedStep(
       workSeconds(exercise,row,seriesTarget(row,set)).coerceAtLeast(0),pace)
     }
    }}
    val shape=rows.map { row -> Triple(row.i("sets"),row.i("rest",rest(guideProfile)),row.b("coordinatedPlan")) }
    val fixed=fixedTimeByShape.getOrPut(shape){elapsed(rows)-work}
    return fixed+work
   }
   val items=prepared?:TrainingSessionCoordinator.fitGenerated(choices,budgetSeconds,::fitElapsed,band.first) { row ->
    val ex=catalog.byId.getValue(row.s("id"))
    source.byId(ex.id)?.let{goalWork(row,ex,it,profile.primaryGoal,tags)}?:0L
   }?:return false
   var chosenItems=items
   var exact=elapsed(chosenItems)
   if(exact<band.first&&kind=="strength"&&!conservative){
    val openingSeconds=timedWarmupSeconds(rendered,effective,duration,items.size,band.first-exact)
    if(openingSeconds>0){
     result.put("coordinatedWarmupSeconds",openingSeconds)
     exact=elapsed(items)
    }
   }
   val nominalBefore=rendered.sumOf{it.i("seconds").toLong()}
   val shortfall=(bodyMapLimited||allowTimedShortfall) && BodyMapRestrictions.withinRequestedBudget(nominalBefore,exact,duration) &&
    (exact<band.first || nominalBefore<band.first)
   if(exact !in band && !shortfall)return false
   val reordered=primaryBeforeAccessory(chosenItems,"prefer_main_patterns" in evidenceActions&&!conservative)
   val orderChanged=if(reordered!=chosenItems) {
    val candidate=elapsed(reordered)
    val nominal=rendered.sumOf{it.i("seconds")}.toLong()
    if(candidate in band && nominal in band){exact=candidate;chosenItems=reordered;true}
    else{elapsed(chosenItems);false}
   } else false
   val estimated=((exact+59)/60).toInt()
   val nominal=rendered.sumOf{it.i("seconds").toLong()}
   result.put("coordinatedSeconds",nominal)
   if(observeEvidence!=null)observeEvidence(evidence,evidencePriority.filterKeys{it in proposal.ids},orderChanged)
   if(exact>nominal)result.put("learnedEstimatedSeconds",exact)
   result.put("coordinatedTimeLimitedByDose",exact !in band || ((bodyMapLimited||allowTimedShortfall) && nominal !in band))
   result.put("bodyMapCompatibleShortfall",bodyMapLimited&&shortfall)
   val group = when(category) {
    Category.UPPER -> "upper"
    Category.CENTRAL -> "core"
    Category.LOWER -> "lower"
    Category.CARDIO -> "cardio"
    Category.MOBILITY -> "mobility"
   }
   result.put("name", "${groupLabels.getValue(group)} · ${listOf("Básico", "Intermedio", "Avanzado")[requestedLevel]}")
   result.put("category", kindLabel(kind)).put("focus3845", type).put("mode3845", mode)
   result.put("level",effectiveLevel).put("requestedLevel",requestedLevel).put("minutes", estimated).put("availableMinutes", duration)
   result.put("gymOnly23", mode == "gym")
    result.put("longRoutineGymMixed",mode=="gym"&&exercises.any{it.gym}&&exercises.any{!it.gym})
   result.put("gymRequirements23", arr(exercises.flatMap { it.gymRequirements }.distinct()))
   result.put("impact", if (exercises.any { it.impact }) "Con saltos" else "Sin saltos")
   val bodyOnlyFallback=mode=="gym"&&exercises.all{!it.gym&&it.equipment=="body"&&it.equipmentKeys.all{key->key=="space"}}
   result.put("bodyweightFallback",bodyOnlyFallback)
   val description=if(shortfall) "Opción compatible con tu perfil. No alcanza el tiempo elegido con la dosis y el catálogo permitidos; se informa el tiempo real de la guía." else proposal.explanation
   result.put("family", "dynamic").put("safe381", true).put("description",
    if(bodyOnlyFallback) "Alternativa sin equipo: los movimientos elegidos usan peso corporal disponible en tu perfil. $description" else description)
   offers[proposal.ids] = result
   onAcceptedRoutine?.invoke(result.copyJson())
   return true
  }
  fun search(preferences:Map<String,Int>)=RoutineGenerator.generate(request, profile, source,maxProposals=proposalLimit,efforts=efforts,interruptions=interruptions,
   quality={plan->offers[plan.ids]?.let {
    val seconds=it.i("learnedEstimatedSeconds",it.i("coordinatedSeconds")).toLong()
    (if(seconds in band)10_000L else 0L)+seconds+plan.ids.sumOf{id->(learnedPriorities[id]?:0).coerceIn(-12,12)}
   }?:0L}, preferences=preferences,
   recentCombinations=recentCombinations,checkpoint=checkpoint,accept={ accept(it) })
  // The strict objective-first search has already been exhausted for
  // shortfall-only retries. Try existing higher-duration safe movements,
  // without increasing their dose or relaxing eligibility.
  val shortfallPriorities=if(allowTimedShortfall&&kind=="strength"&&!conservative)
   evidencePriorities + source.compatible(profile,category,routineLevel.maxTechnical).associate{candidate->
    val exercise=catalog.byId.getValue(candidate.id)
    val work=choicesFor(exercise).maxOfOrNull{timedDoseContribution(exercise,it,effective)}?:0
    candidate.id to ((evidencePriorities[candidate.id]?:0)+(work/2).coerceIn(0,300))
   }else evidencePriorities
  val ordinary=search(shortfallPriorities)
  val needsDurationSearch=duration>=45 || category==Category.CENTRAL&&duration>=20
  val ranked=if(ordinary.isEmpty()&&kind=="strength"&&needsDurationSearch&&!conservative){
   val durationPriority=evidencePriorities + source.compatible(profile,category,routineLevel.maxTechnical)
    .associate { candidate ->
     val exercise=catalog.byId.getValue(candidate.id)
     val work=choicesFor(exercise).maxOfOrNull { row ->
      timedDoseContribution(exercise,row,effective)
     }?:0
     candidate.id to ((evidencePriorities[candidate.id]?:0)+(work/3).coerceIn(0,240))
    }
   search(durationPriority)
  }else ordinary
  val fitted=if(ranked.isEmpty()&&kind=="strength"&&!conservative) {
   val slots=count?:when { duration<=15->3; duration<=20->4; duration<=30->5; else->6 }
   val perMovement=(budgetSeconds+rest(effective))/slots.coerceAtLeast(1)
   val fitPriority=evidencePriorities + source.compatible(profile,category,routineLevel.maxTechnical)
    .associate { candidate ->
     val e=catalog.byId.getValue(candidate.id)
     candidate.id to ((evidencePriorities[candidate.id]?:0)+timedDoseFitPriority(e,choicesFor(e),effective,perMovement))
    }
   search(fitPriority)
  }else ranked
  // General cardio and mobility may have short authored doses. If no
  // exact-duration proposal exists, offer real measured compatible work
  // instead of padding recovery/cardio or inventing movements. Specialized
  // interval and continuous cardio returned above with their own policies.
  if(fitted.isEmpty()&&category in listOf(Category.MOBILITY,Category.CARDIO)&&!allowTimedShortfall){
   checkpoint()
   return generateRoutineOptions(mode,type,requestedLevel,duration,variation,p,logs,date,avoidImpact,
    onlyBody,cardioIntervals,cardioContinuous,history,requestedCount,learnedPace,learnedPriorities,
    timedSearchTrace=timedSearchTrace,automaticStrengthCount=automaticStrengthCount,recentCombinations=recentCombinations,
    checkpoint=checkpoint,allowTimedShortfall=true,allowGymBodyAssist=allowGymBodyAssist,proposalLimit=proposalLimit,
    onAcceptedRoutine=onAcceptedRoutine)
  }
  if(fitted.isNotEmpty()||kind!="strength"||conservative||count==null)return fitted.map { offers.getValue(it.ids) }
  val pool=source.compatible(profile,category,routineLevel.maxTechnical)
  val shape=obj("id" to "monarca-routine-fit", "unifiedPlanning" to true,"autoRoutineExtras" to true,"variedTimedComplements" to true,
   "optionalBodyOnly" to onlyBody,"optionalImpactLimited" to avoidImpact,"progressCategory" to category.code)
  fun guide(rows:List<JSONObject>):List<JSONObject> {
   checkpoint()
   return renderCandidate(shape.put("items",arr(rows)))
  }
  val recentPenalty=RoutineVariety.penalties(recentCombinations)
  val extra=timedFamilyFit(pool,count,band,effective,duration,category,learnedPace,"$date|$variation",count,{checkpoint();choicesFor(it,expanded=true)},
   { predictedSeconds(guide(it),learnedPace) },{ rows ->
    val steps=guide(rows)
    timedWarmupSeconds(steps,effective,duration,rows.size,band.first-predictedSeconds(steps,learnedPace))
   },timedSearchTrace,checkpoint=checkpoint) { meta,row ->
    (goalWork(row,catalog.byId.getValue(meta.id),meta,profile.primaryGoal,tags)/100L+100L).toInt()+
     (evidencePriority[meta.id]?:0)-(recentPenalty[meta.routineFamilyId]?:recentPenalty[meta.id]?:0)
   } ?: return emptyList()
  val ids=extra.map{it.s("id")}
  val proposal=RoutineProposal(ids,duration,"Propuesta compatible con el tiempo, nivel y materiales elegidos.")
  return if(accept(proposal,extra)) listOf(offers.getValue(ids)) else emptyList()
 }
 fun generateRoutine(mode:String,type:String,n:Int,variant:Int,range:String,epoch:Int,p:JSONObject,logs:JSONObject=JSONObject(),date:String=today()):JSONObject?{
  val kind=if(type=="cardio")"cardio" else if(type=="mobility")"recovery" else "strength";val low=if(range=="medium")10 else 5;val high=if(range=="short")10 else if(range=="medium")20 else 30;val rankIndex=p.i("hunterXpRankIndex").coerceIn(0,5);val effectiveLevel=if(BodyMapRestrictions.hasSelection(p))n else RankXp.trainingLevel(n,rankIndex);val adjusted=p.copyJson().put("difficulty",listOf("basic","intermediate","advanced")[effectiveLevel]).put("minutes",high)
  // La biblioteca histórica y la misión usan exactamente el mismo filtro
  // técnico y de equipamiento, además de los filtros previos de Rules.
  val localDate=runCatching{LocalDate.parse(date)}.getOrNull()?:return null
  val nativeProfile=MonarchProfileAdapter.from(adjusted,localDate)?:return null
  val validated=planningSource(adjusted)
  val category=CategoryMapper.normalize(type)?:return null
  val adaptation=CategoryEffortPolicy.decide(MonarchLegacyHistory.efforts(logs,catalog),
   localDate,category,MonarchLegacyHistory.interruptions(logs,catalog))
  val levelLimit=when(adaptation){
   Adaptation.RECOVER_ONE->1
   Adaptation.REDUCE_TWO->2
   else->if(level(p)==0)2 else 3
  }
  val maxTechnical=min(effectiveLevel+1,levelLimit)
  val goalTags=PersonalGoalInterpreter.interpret(nativeProfile.customGoal).tags
  val safeMetadata=validated.all().filter{
   it.category==category && EligibilityPolicy.compatible(it,nativeProfile,maxTechnical) &&
    (adaptation!=Adaptation.RECOVER_ONE || it.intensity==Intensity.LOW)
  }.associateBy{it.id}
  val candidates=rules.pool(adjusted,kind).filter{it.id in safeMetadata &&
   (if(mode=="gym")it.gym||it.power else !it.gym) &&
   (mode!="gym"||it.gymRequirements.all{
     key->key in adjusted.a("gymEquipment23").strings()})}
  if(candidates.isEmpty())return null
  val seed="$epoch|$mode|$type|$n|$variant";val status=rules.gate(adjusted);val fb=GroupEvolution.feedback(logs,date,type,adjusted,catalog);val rawEvolution=GroupEvolution.evaluate(logs,date,type,adjusted,catalog);val evolution=if(status.reduced||rules.active(adjusted))rawEvolution.copy(steps=min(0,rawEvolution.steps)) else rawEvolution;val ready=rules.powerReady(adjusted,logs,date,status,fb.strain);var winner:List<JSONObject>?=null;var winMinutes=0;var winScore=Double.POSITIVE_INFINITY
  val adaptedCount=when(adaptation){
   Adaptation.RECOVER_ONE->1
   Adaptation.REDUCE_TWO->2
   else->AutomaticTimedCount.MAX
  }
  val bodyMapLimited=BodyMapRestrictions.permitsCompatibleShortfall(adjusted)
  val minimumCount=if(adaptation==Adaptation.RECOVER_ONE||bodyMapLimited)1 else 2
  val minimumMinutes=if(adaptation in setOf(Adaptation.RECOVER_ONE,Adaptation.REDUCE_TWO)||bodyMapLimited)0 else low
  val availableFamilies=candidates.mapTo(mutableSetOf()){catalog.routineFamily(it.id)}
  for(count in minimumCount..min(availableFamilies.size,adaptedCount)){val picked=mutableListOf<Exercise>();val used=mutableSetOf<String>();val usedFamilies=mutableSetOf<String>();val groups=mutableMapOf<String,Int>();while(picked.size<count){val possible=candidates.filter{it.id !in used&&catalog.routineFamily(it.id) !in usedFamilies};val preferred=rules.selection(possible,picked,count,adjusted,kind,type,ready);val allowed=if(bodyMapLimited&&preferred.isEmpty())possible.filter{!it.impact&&!it.power} else preferred;if(allowed.isEmpty())break;val selectedMetadata=picked.mapNotNull{safeMetadata[it.id]};val e=allowed.maxWithOrNull(compareBy<Exercise>{
      DeterministicSelection.rankScore(safeMetadata.getValue(it.id),selectedMetadata,seed,maxTechnical,
       rules.score(it,adjusted,kind,picked)-(groups[it.group]?:0)*14, nativeProfile.primaryGoal, goalTags)
     }.thenBy{it.id})?:break;picked+=e;used+=e.id;usedFamilies+=catalog.routineFamily(e.id);groups[e.group]=(groups[e.group]?:0)+1};if(picked.size<count)break;if(mode=="gym"&&picked.none{it.gym})continue
   for(sets in 1..if(adaptation==Adaptation.RECOVER_ONE)1 else 3){val items=picked.map{e->val localDose=localInitialDose(e,adjusted,kind,logs,date,adaptation in setOf(Adaptation.RECOVER_ONE,Adaptation.REDUCE_TWO)||fb.strain);val base=localDose?:libraryDose(e,adjusted,kind);val x=obj("id" to e.id,"unit" to base.s("unit",e.unit),"sets" to min(sets,base.i("sets",1)).coerceAtLeast(1),"target" to base.i("target",8).coerceIn(1,if(base.s("unit",e.unit)=="sec")50 else 15),"rest" to max(30,base.i("rest",60)),"libraryGen3845" to true);GroupEvolution.apply(e,if(localDose!=null)rules.groupDose(e,adjusted,kind,x.put("noAutoLoad",true).put("localInitialDose",true),logs,date,status,true) else cap(e,adjusted,rules.groupDose(e,adjusted,kind,x,logs,date,status,fb.strain),logs,date,status,fb),evolution)};val mins=minutes(obj("items" to arr(items),"autoRoutineExtras" to (kind=="strength")),adjusted);if(mins !in minimumMinutes..high)continue;val aim=if(range=="short")8 else if(range=="medium")15 else 25;val score=abs(aim-mins)*10.0+abs(count-if(range=="short")3 else 5)*2;if(score<winScore){winner=items;winMinutes=mins;winScore=score}}
  }
  val result=winner?:return null;return obj("id" to "hlib3845-$mode-$epoch-$type-$n-$variant","name" to "${groupLabels[type]} · ${listOf("Básico","Intermedio","Avanzado")[n]} · ${if(mode=="gym")"Gimnasio" else "Sin conexión"} ${variant+1}","category" to kindLabel(kind),"focus3845" to type,"mode3845" to mode,"level" to effectiveLevel,"requestedLevel" to n,"items" to arr(result),"autoRoutineExtras" to (kind=="strength"),"gymOnly23" to (mode=="gym"),"gymRequirements23" to arr(result.flatMap{catalog.byId[it.s("id")]!!.gymRequirements}.distinct()),"minutes" to winMinutes,"impact" to if(result.any{catalog.byId[it.s("id")]!!.impact})"Con saltos" else "Sin saltos","family" to "dynamic","safe381" to true,"description" to "Secuencia generada por categoría, equipo y restricciones del perfil. Estimación de tiempo con descansos. No altera las misiones del día.")
 }
}
