package com.huntersystem.app

import androidx.test.ext.junit.runners.AndroidJUnit4
import org.junit.Assert.*
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class ProfileFiltersOnDeviceTest {
 @Test fun optionalTogglePausesPreferencesButNeverClinicalRestrictions() {
  val p=obj("optionalFiltersEnabled" to true,"optionalTrainingFilters" to obj("noImpact" to true,"noLoad" to true))
  assertFalse(JumpPreference.permits(p))
  assertTrue(ProfileOptionalFilters.applies(p,"noLoad"))
  p.put("optionalFiltersEnabled",false)
  assertTrue(JumpPreference.permits(p))
  assertFalse(ProfileOptionalFilters.applies(p,"noLoad"))
  assertTrue(p.o("optionalTrainingFilters").b("noLoad"))
  p.put("restrictions",obj("noImpact" to true))
  assertFalse(JumpPreference.permits(p))
  assertTrue(p.o("restrictions").b("noImpact"))
 }

 @Test fun savedBodyPointsRegenerateScheduledRoutineAndMissions() {
  val context=androidx.test.platform.app.InstrumentationRegistry.getInstrumentation().targetContext
  val sandbox=java.io.File(context.cacheDir,"bodymap-qa-"+java.util.UUID.randomUUID()).apply{mkdirs()}
  val isolated=object:android.content.ContextWrapper(context){
   override fun getFilesDir()=sandbox
  }
  try {
   val store=NativeStore(isolated,Catalog(context))
   val date=java.time.LocalDate.now().toString()
   fun point(id:String,condition:String="mild")=obj("id" to id,"tri" to 123,"xyz" to arr(listOf(.1,.52,.1)),
    "condition" to condition,"painLevel" to "", "recent" to false)
   val p=obj("name" to "QA mapa corporal","age" to 28,"difficulty" to "basic","equipment" to "body",
    "bodyAvailable" to true,"dumbbellsAvailable" to false,"minutes" to 20,"trainingMode" to "routines",
    "automaticRoutineCount" to true,"routineExerciseCount" to 5,"dailyMissions" to 5,
    "profileObjective" to "general","goal" to "general","restSeconds" to 30,
    "intensityPreference" to "baja","materials46" to arr(listOf("mat","wall","chair")),
    "weeklyCategories" to arr(List(7){0}),"health" to obj("pain" to "none"),
    "restrictions" to org.json.JSONObject(),BodyMapRestrictions.KEY to arr(listOf(point("knee_left_anterior"))))
   p.put("optionalFiltersEnabled",true).put("optionalTrainingFilters",obj("noImpact" to true,"noLoad" to true))
   store.saveProfile(p)
   assertTrue(ProfileOptionalFilters.applies(store.profile!!,"noLoad"))
   assertTrue(BodyMapRestrictions.hasSelection(store.profile!!))
   val scheduled=store.day(date)
   assertTrue(scheduled.s("blocked381"),scheduled.a("items").length()>0)
   assertEquals(20,scheduled.i("coordinatedAvailableMinutes"))
   assertTrue(scheduled.i("coordinatedSeconds") in 1..1200)
   assertTrue(scheduled.a("items").objects().all{row->store.rules.compatibleWithMission(store.catalog.byId.getValue(row.s("id")),store.adjusted(),row)})
   val disabled=store.profile!!.copyJson().put("optionalFiltersEnabled",false)
   store.saveProfile(disabled)
   assertFalse(ProfileOptionalFilters.applies(store.profile!!,"noLoad"))
   assertTrue(store.profile!!.o("optionalTrainingFilters").b("noLoad"))
   assertTrue(BodyMapRestrictions.hasSelection(store.profile!!))
   val changed=store.profile!!.copyJson().put("trainingMode","challenges")
    .put(BodyMapRestrictions.KEY,arr(listOf(point("wrist_left"))))
   store.saveProfile(changed)
   val mission=store.day(date)
   assertTrue(mission.s("blocked381"),mission.a("items").length()>0)
   assertTrue(mission.a("items").objects().all{row->store.rules.compatibleWithMission(store.catalog.byId.getValue(row.s("id")),store.adjusted(),row)})
   store.saveProfile(store.profile!!.copyJson().put(BodyMapRestrictions.KEY,arr(listOf(point("wrist_left","fracture")))))
   val blocked=store.day(date)
   assertEquals(0,blocked.a("items").length())
   assertTrue(blocked.s("blocked381").isNotBlank())
  }finally{sandbox.deleteRecursively()}
 }
 @Test fun retainedClinicalFlagsSurviveProfilePauseAndMapCancellation(){
  val context=androidx.test.platform.app.InstrumentationRegistry.getInstrumentation().targetContext
  val sandbox=java.io.File(context.cacheDir,"profile-restrictions-qa-"+java.util.UUID.randomUUID()).apply{mkdirs()}
  val isolated=object:android.content.ContextWrapper(context){
   override fun getFilesDir()=sandbox
  }
  try{
   val store=NativeStore(isolated,Catalog(context))
   fun point(id:String,condition:String="mild")=obj("id" to id,"tri" to 123,"xyz" to arr(listOf(.1,.52,.1)),
    "condition" to condition,"painLevel" to "", "recent" to false)
   val first=point("knee_left_anterior")
   val second=point("wrist_left")
   store.saveProfile(obj("name" to "QA perfil","age" to 28,"difficulty" to "basic","equipment" to "body",
    "trainingMode" to "routines","minutes" to 20,"weeklyCategories" to arr(List(7){5}),
    "optionalFiltersEnabled" to true,"optionalTrainingFilters" to obj("noImpact" to true,"noLoad" to true),
    "restrictions" to obj("noImpact" to true,"noLoad" to true,"seatedOnly" to true),
    BodyMapRestrictions.KEY to arr(listOf(first))))
   val registration=ProfileRegistration(NativeUi(store))
   assertEquals("true",registration.healthValues["r_noImpact"])
   assertEquals("true",registration.healthValues["r_noLoad"])
   assertEquals("true",registration.healthValues["r_seatedOnly"])
   val cancelled=registration.openBodyMapDraft()
   cancelled.updateBodyMap("[]")
   assertEquals(0,cancelled.bodyMapCount())
   assertEquals(1,registration.bodyMapCount())
   val edit=registration.openBodyMapDraft()
   edit.updateBodyMap(arr(listOf(point("wrist_left","pending"))).toString())
   assertEquals(1,edit.bodyMapPendingCount())
   try{
    registration.confirmBodyMapDraft(edit)
    fail("A map with pending conditions must not be confirmed")
   }catch(_:IllegalArgumentException){}
   edit.updateBodyMap(arr(listOf(second)).toString())
   registration.confirmBodyMapDraft(edit)
   assertEquals("wrist_left",org.json.JSONArray(registration.bodyMapPayload).getJSONObject(0).s("id"))
   // Stale draft modifications cannot change an already confirmed profile point.
   edit.updateBodyMap("[]")
   cancelled.updateBodyMap(arr(listOf(first)).toString())
   assertEquals(1,registration.bodyMapCount())
   val input=registration.initialData().put("confirmed",true)
   input.o("fields").put("optionalFiltersEnabled","false")
   val result=checkNotNull(registration.timedDraft(input))
   assertFalse(result.b("optionalFiltersEnabled"))
   assertTrue(result.o("optionalTrainingFilters").b("noImpact"))
   assertTrue(result.o("optionalTrainingFilters").b("noLoad"))
   assertTrue(result.o("restrictions").b("noImpact"))
   assertTrue(result.o("restrictions").b("noLoad"))
   assertTrue(result.o("restrictions").b("seatedOnly"))
   store.saveProfile(result)
   val saved=checkNotNull(NativeStore(isolated,Catalog(context)).profile)
   assertFalse(ProfileOptionalFilters.applies(saved,"noLoad"))
   assertFalse(JumpPreference.permits(saved))
   assertTrue(saved.o("restrictions").b("noLoad"))
   assertTrue(saved.o("restrictions").b("seatedOnly"))
   assertEquals("wrist_left",BodyMapRestrictions.points(saved).getJSONObject(0).s("id"))
  }finally{sandbox.deleteRecursively()}
 }

}
