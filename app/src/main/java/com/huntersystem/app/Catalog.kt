package com.huntersystem.app

import android.content.Context
import com.huntersystem.app.planning.Category
import org.json.JSONObject
import org.json.JSONArray

private val catalogEquipmentLabels = mapOf(
 "gym" to "Gimnasio", "machine" to "Máquinas guiadas", "smith" to "Máquina Smith",
 "cardio" to "Máquinas de cardio", "partner" to "Compañero de entrenamiento", "weightbelt" to "Cinturón de lastre",
 "inclinebench" to "Banco inclinado"
)

class Exercise(val raw:JSONObject){
 val id=raw.s("id");val name=raw.s("name");val group=raw.s("group");val category=raw.s("category");val unit=raw.s("unit");val equipment=raw.s("equipment");val meta=raw.o("planning49");val type=meta.s("group");val family=meta.s("family",id);val oldFamily=raw.s("baseId",raw.s("family",id));val pattern=meta.s("pattern");val role=meta.s("role");val primary=meta.b("primary");val power=meta.b("power");val impact=meta.b("impact");val planningLevel=meta.i("level");val sides=raw.b("sides");val sport=raw.s("sport")
 internal val recordsExternalLoad=equipment!="body"||raw.b("recordExternalLoad")
 val hunter2000=raw.b("sourceExpansion2k")
 val gym=raw.b("gymOnly23")||hunter2000&&(equipment=="gym"||
  raw.a("materialRequirements").strings().any{it in setOf("barbell","trapbar","safetybar","cable","machine","smith")})
 val validationBlocked=!hunter2000&&(raw.b("pendingTechnicalReview")||raw.b("sourceOnly"))
 val isBaseVariant=raw.s("variant")=="base"||hunter2000&&raw.s("variant")=="pending_review"
 val gymRequirements=if(hunter2000)
  raw.a("materialRequirements").strings().filter{it in setOf("barbell","cable","machine","smith","cardio","bench")}
 else raw.a("gymRequirements23").strings()
 private val materialKeys = (raw.a("materialRequirements").strings() +
  raw.a("materials46").strings() + raw.a("requirements").strings() + gymRequirements).toSet()
 internal val equipmentKeys = materialKeys - "body" +
  (if(equipment=="db") setOf("db") else emptySet()) +
  (if(gym||equipment=="gym") setOf("gym") else emptySet())
 val cardioEquipment=when{
  id.startsWith("gym-airbike")->"airbike"
  id.startsWith("gym-bike")||id.startsWith("gym-recumbent")->"bike"
  id.startsWith("gym-row")->"rower"
  id.startsWith("gym-elliptical")->"elliptical"
  id.startsWith("gym-skierg")->"skierg"
  else->null
 }
}
private val temporalRoutineVariants=setOf("pause","controlled","slow","short","easy")
private val implicitTempoFamilyRoots=mapOf(
 "abductcontrolled" to "standingabduct", "rowhold" to "row",
 "curl-pause19" to "curl", "singlebridge-pause19" to "singlebridge",
 "skater-stick19" to "skaterhop", "lateral-pause19" to "lateral",
 "pushup-control19" to "pushup", "singlecalf-pause19" to "singlecalf")
private val implicitTempoSuffixes=listOf("controlled","hold","pause")
class Catalog(val context:Context?=null,val loader:((String)->String)?=null,
 val binaryLoader:((String)->java.io.InputStream?)?=null){
 internal fun openBinary(path:String)=binaryLoader?.invoke(path)?:context?.assets?.open(path)
 fun text(path:String)=loader?.invoke(path)?:context!!.assets.open(path).bufferedReader().use{it.readText()}
 private val requiredEquipment=JSONObject(text("catalog-required-equipment.json"))
 val originalExercises=JSONArray(text("catalog.json")).objects().map { row ->
  val extra=requiredEquipment.a(row.s("id")).strings()
  if(extra.isNotEmpty())row.put("materialRequirements",arr((row.a("materialRequirements").strings()+extra).distinct()))
  Exercise(row)
 }
 private val originalById=originalExercises.associateBy{it.id}
 private val historyApparatus=JSONObject(text("legacy-history-apparatus.json"))
 private val legacy=JSONObject(text("legacy-history-index.json")).entries().associate { (id,row) ->
  val record=row as JSONObject
  historyApparatus.o(id).entries().forEach { (key,value) -> record.put(key,value) }
  record.put("historicalRecordOnly",true)
  if(id.startsWith("performance-") && !record.has("materialRequirements"))
   record.put("materialRequirements",record.a("materials46"))
  id to Exercise(record)
 }
 private val aliases=JSONObject(text("exercise-aliases.json")).entries().associate { (id,row) -> id to (row as String) }
   .filterKeys { it !in originalById }
   .filterValues { it in originalById || it in legacy }
 // Record lookups preserve real names and units; legacy entries are never classified or listed.
 val byId=legacy+originalById+aliases.mapValues { (_,id) -> originalById[id] ?: legacy.getValue(id) }
 private val routineFamilyById by lazy {
  originalExercises.associate { exercise ->
   val seen=mutableSetOf<String>()
   var current=exercise
   while(seen.add(current.id)){
    val description=current.raw.s("variantDescription").lowercase()
    val explicitTempo=description.startsWith("variante de cadencia propia")||
     current.raw.i("tempoSeconds18")>0
    val implicitTempo=description.contains("segundo")||description.contains("pausa")||
     description.contains("retorno lento")
    val temporalBase=when{
     current.raw.s("variant") in temporalRoutineVariants->current.raw.s("baseId")
     explicitTempo&&current.family!=current.id->current.family
     implicitTempo&&(!description.contains("trayectoria 2d")||current.id in implicitTempoFamilyRoots)->
      implicitTempoFamilyRoots[current.id]?:current.family.takeIf{it!=current.id}?:
       implicitTempoSuffixes.firstNotNullOfOrNull { suffix ->
        current.id.removeSuffix(suffix).takeIf{it!=current.id}?.let(originalById::get)
         ?.takeIf{it.group==current.group&&it.pattern==current.pattern}?.id
       }?:break
     else->break
    }
    val base=originalById[temporalBase]?:break
    current=base
   }
   exercise.id to current.id
  }
 }
 internal fun routineFamily(id:String)=routineFamilyById[id]?:id
 internal fun originalExercise(id:String)=originalById[id]
 // Láminas de la biblioteca V41.20, incluidas fichas históricas con renderizador vectorial.
 internal val libraryExercises=originalExercises.filter { it.raw.s("catalogSource")=="V41.20" }
 internal val historicalExercises=originalExercises
 val expansionExercises=emptyList<Exercise>()
 val sportExercises=emptyList<Exercise>()
 internal fun technicalOnly(e:Exercise)=e.raw.s("catalogAssignmentV4120")=="technical"
 internal fun archivedInUpdate(id:String)=id !in originalById && byId[id]?.id !in originalById
 internal fun isWithdrawn(id:String)=archivedInUpdate(id)
 internal fun blockedNewSelection(e:Exercise)=e.id !in originalById || technicalOnly(e) ||
  e.raw.a("sequenceParts").strings().any { isWithdrawn(it)||byId[it]?.let(::technicalOnly)==true }
 // Search is optional; keep name normalization out of app startup and reuse
 // it across keystrokes. Match semantics remain identical for custom entries.
 private val normalizedExerciseNames by lazy {
  originalExercises.associate { it.id to (it.name to normalize(it.name)) }
 }
 fun matchesExercise(exercise:Exercise,normalizedQuery:String):Boolean {
  if(normalizedQuery.isEmpty())return true
  val indexed=normalizedExerciseNames[exercise.id]
  val name=if(indexed!=null&&indexed.first==exercise.name)indexed.second else normalize(exercise.name)
  return normalizedQuery in name
 }
 private val classifications=originalExercises.mapNotNull{exercise->
  ExerciseTaxonomy.classify(exercise){originalById[it]}?.let{exercise.id to it}
 }.toMap()
 val exercises=originalExercises
 // El catálogo ya contiene solo fichas vigentes. Los ID retirados se resuelven desde byId.
 internal val activeExercises=exercises
 internal val automaticExercises=activeExercises.filter { exercise ->
  val category=classifications[exercise.id]?.category
  category!=null && !blockedNewSelection(exercise) && !exercise.raw.b("requiresSupervision") &&
   !exercise.validationBlocked && (category==Category.MOBILITY || exercise.isMainTraining(category))
 }
 private val automaticExerciseIds=automaticExercises.mapTo(hashSetOf()){it.id}
 private fun isTrainingExercise(id:String)=id in automaticExerciseIds
 internal fun classification(id:String)=classifications[id]
 val materials=JSONObject(text("materials.json"));val capabilities=JSONObject(text("capabilities.json"))
 val routines=JSONArray(text("routines.json")).objects().filter{routine->
  routine.a("items").objects().all{classification(it.s("id"))!=null}
 }
 val trainingRoutines=routines.filter{routine->
  routine.a("items").objects().all{isTrainingExercise(it.s("id"))} &&
   routine.o("sourceSequence").a("steps").objects().all{step->
    step.s("kind")!="exercise"||isTrainingExercise(step.s("exerciseId"))
   }
 }
 val editorial=JSONObject(text("editorial.json"));val design=JSONObject(text("design.json"));val defaultState=JSONObject(text("default-state.json"));val profileForm=JSONArray(text("profile-form.json"))
 internal fun equipmentLabel(key:String)=catalogEquipmentLabels[key] ?: materials.s(key,key)
 internal val originalEquipmentOptions by lazy {
  activeExercises.flatMap{it.equipmentKeys}.distinct()
   .map{it to equipmentLabel(it)}.sortedBy{normalize(it.second)}
 }
 init {
  val additions=CardioProgression.nativeAdditionIds
  require(originalExercises.size==1152+additions.size && originalById.size==originalExercises.size)
  require(originalExercises.all(CardioProgression::visible))
  require(originalExercises.filter { it.raw.s("catalogSource")==CardioProgression.nativeAdditionSource }
   .map { it.id }.toSet()==additions)
  require(libraryExercises.size==1152)
  require(originalById.keys.none{it in legacy})
 }
}
