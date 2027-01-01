package com.huntersystem.app
import android.content.Context
import android.graphics.Bitmap
import android.graphics.Canvas
import android.view.View
import androidx.test.core.app.ApplicationProvider
import org.json.JSONObject
import org.json.JSONArray
import org.junit.*
import org.junit.Assert.*
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode
import org.robolectric.annotation.LooperMode
import java.time.ZonedDateTime
import java.io.File

@RunWith(RobolectricTestRunner::class)
@Config(sdk=[35],qualifiers="w393dp-h851dp-mdpi")
@LooperMode(LooperMode.Mode.PAUSED)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
class NativeStoreTest {
 lateinit var context:Context
 @Before fun prepare(){context=ApplicationProvider.getApplicationContext();context.filesDir.listFiles()?.filter{it.name.startsWith("hunter-system-native")}?.forEach{it.delete()}}
 fun profile():JSONObject {val tests=JSONArray(javaClass.classLoader!!.getResource("groups-golden.json")!!.readText()).objects();return tests[7].o("p").copyJson().put("name","Cazador").put("animate",false).put("goalGroup","build").put("finalGoal","Aumentar mi fuerza").put("finalTarget","strength").put("weekPlan",arr(List(7){"train"})).put("weekFocus",arr(List(7){"upper"}))}
 fun store()=NativeStore(context).also{it.saveProfile(profile())}
 @Test(timeout=30000) fun checkboxesDoNotInventQuantitiesAndPersist(){val s=store();val d=s.day(today());assertTrue(d.a("items").length()>0);s.toggleMission(today(),0);assertEquals(0,s.stats().i("series"));assertEquals(0,s.stats().i("reps"));assertTrue(s.logs.o(today()).a("items").getJSONObject(0).b("missionState"));val reopened=NativeStore(context);assertTrue(reopened.logs.o(today()).a("items").getJSONObject(0).b("missionState"));assertEquals(0,reopened.stats().i("series"));val l=reopened.log();for(i in 1 until l.a("items").length())reopened.toggleMission(today(),i);for(i in 0 until l.a("missionTasks").length())reopened.toggleTask(today(),i);reopened.feedback(today(),6,"Sesión hecha");reopened.finish(today());assertEquals(1,reopened.stats().i("days"));assertEquals(0,reopened.stats().i("series"));assertEquals(0,reopened.stats().i("reps"));assertTrue(reopened.stats().i("xp")>0)}
 @Test fun firstDailyMissionNoticeIsReadOnlyAndOnlyOncePerLocalDate() {
  val s=store()
  val first="2041-01-01"
  context.getSharedPreferences("hunter-daily-mission-notice",Context.MODE_PRIVATE).edit().clear().commit()
  s.state.put("guidedSessions",obj(first to obj("index" to 1)))
  assertFalse(s.claimDailyMissionNotice(first))
  s.state.remove("guidedSessions")
  val before=s.export()
  val d=s.dailyMissionNotice(today())
  assertEquals(s.day(today()).a("items").objects().count { !it.b("archived") && s.catalog.byId.containsKey(it.s("id")) },
    d.exercises.size)
  assertEquals(before,s.export())
  assertEquals(0,s.logs.length())
  assertTrue(s.claimDailyMissionNotice(first))
  assertFalse(s.claimDailyMissionNotice(first))
  val reopened=NativeStore(context)
  assertFalse(reopened.claimDailyMissionNotice(first))
  assertTrue(reopened.claimDailyMissionNotice("2041-01-02"))
  context.getSharedPreferences("hunter-daily-mission-notice",Context.MODE_PRIVATE).edit().clear().commit()
 }
 @Test fun rankPromotionOnlyAfterCommittedAwardAndNeverOnReload(){
  val s=store()
  s.state.o("hunterXpV1").put("baseline",950)
  s.state.put("appearance33",obj("collection" to "reader","scene" to "biblioteca-lunar"))
  s.save()
  val before=s.state.o("hunterXpV1").copyJson()
  assertTrue(s.awardHunterXp("fixture:rollback",0,3)>0)
  assertNull(s.rankPromotion)
  s.restoreHunterXp(before)
  s.save()
  assertNull(s.rankPromotion)
  assertTrue(s.awardHunterXp("fixture:ascenso",0,3)>0)
  assertNull(s.rankPromotion)
  s.save()
  val event=checkNotNull(s.rankPromotion)
  assertEquals("E",event.from)
  assertEquals("D",event.to)
  assertEquals("reader",event.collection)
  assertEquals("biblioteca-lunar",event.scene)
  assertEquals(0,s.awardHunterXp("fixture:ascenso",0,3))
  s.dismissRankPromotion(event)
  assertTrue(s.awardHunterXp("fixture:still-d",0,3)>0)
  s.save()
  assertNull(s.rankPromotion)
  assertNull(NativeStore(context).rankPromotion)
 }
 @Test fun allEightCardCollectionsResolveToSeparateFullBodyArtForSixRanks(){
  val paths=profileHunterFigures.flatMap{(collection,_)->
   listOf("E","D","C","B","A","S").map{rank->
    val cropped=hunterEvolutionAssetPath(collection,"",rank)
    val body=hunterPromotionAssetPath(collection,"",rank)
    assertNotEquals(cropped,body)
    val options=android.graphics.BitmapFactory.Options().apply{inJustDecodeBounds=true}
    context.assets.open(body).use{android.graphics.BitmapFactory.decodeStream(it,null,options)}
    assertTrue(body,options.outHeight>options.outWidth&&options.outWidth>0)
    body
   }
  }
  assertEquals(48,paths.toSet().size)
  assertEquals("hunter-rank-up/lector-s.webp",hunterPromotionAssetPath("reader","","S"))
  assertEquals("hunter-rank-up/plateada-e.webp",hunterPromotionAssetPath("hunter","female","E"))
 }
 @Test fun retiredExerciseBackupRemainsReadableWithoutBeingSelectable(){
  val s=store()
  val id="hx_core_0002"
  val oldItem=obj("id" to id,"sets" to 1,"target" to 5,"unit" to "reps","actual" to arr(listOf(obj("done" to true,"value" to 5,"kg" to 0))))
  val backup=JSONObject(s.export())
  backup.put("logs",obj("2026-01-01" to obj("complete" to true,"items" to arr(listOf(oldItem)))))
  val validated=s.validateBackup(backup)
  assertEquals(id,validated.o("logs").o("2026-01-01").a("items").getJSONObject(0).s("id"))
  assertTrue(s.catalog.blockedNewSelection(s.catalog.byId.getValue(id)))
  assertNull(s.catalog.originalExercise(id))
 }
 @Test(timeout=30000) fun futurePreviewDoesNotCreateRecords(){val s=store();val before=s.export();for(i in 30L..39L)s.day(plus(today(),i));assertEquals(before,s.export());assertEquals(0,s.logs.length())}
 @Test(timeout=30000) fun routineAssignmentCopiesExactItemsAndProtectsConfirmedWork(){val s=store();val r=obj("id" to "test-exact","name" to "Mi secuencia","category" to "Fuerza","items" to s.day(today()).a("items").copyJson());s.assign(r,today());assertEquals(r.a("items").toString(),s.day(today()).a("items").toString());s.confirmSet(today(),0,0,3.0,0.0);assertEquals(1,s.stats().i("series"));val recorded=s.export();try{s.assign(r,today());fail("Debe conservar el registro")}catch(_:IllegalArgumentException){};assertEquals(recorded,s.export());s.saveProfile(profile().put("trainingScale",.5));assertTrue(s.logs.o(today()).a("items").getJSONObject(0).a("actual").getJSONObject(0).b("done"))}
 @Test(timeout=30000) fun restoreKeepsLegacyFieldsAndRejectsBrokenBackup(){val s=store();s.state.put("legacyUnknown",obj("retained" to true));s.save();val backup=JSONObject(s.export());s.restore(backup);assertTrue(s.state.o("legacyUnknown").b("retained"));val before=s.export();try{s.restore(obj("profile" to JSONObject(),"cycles" to JSONArray(),"logs" to JSONObject()));fail("Perfil incompleto")}catch(_:IllegalArgumentException){};assertEquals(before,s.export());val reloaded=NativeStore(context);assertTrue(reloaded.state.o("legacyUnknown").b("retained"))}
 @Test fun deprecatedExerciseMediaIsAbsentFromAndroidAssets(){
  for(folder in listOf("media2d","offline2d","demos120","sports2d","demos-rive"))
   assertTrue(folder,context.assets.list(folder).orEmpty().isEmpty())
  assertFalse(context.assets.list("demos30").orEmpty().any{it.endsWith(".svg")})
  assertEquals(0,Catalog(context).editorial.o("clips").length())
 }

 @Test fun reminderTimesRespectChosenDays(){
  val old=obj("enabled" to true,"mode" to "daily","time" to "18:00",
   "days" to arr(listOf(1)))
  val monday=ZonedDateTime.parse("2026-10-23T19:00:00-05:00[America/Lima]")
  val alarms=HunterAlarms.legacy(old)
  assertEquals("2026-10-26T18:00-05:00[America/Lima]",
   HunterAlarms.next(alarms.single(),monday).toString())
  old.put("mode","interval").put("start","09:00").put("end","20:00").put("interval",3)
  val migrated=HunterAlarms.legacy(old)
  val mondayAfternoon=ZonedDateTime.parse("2026-10-26T17:00:00-05:00[America/Lima]")
  assertEquals("2026-10-26T18:00-05:00[America/Lima]",
   migrated.mapNotNull{HunterAlarms.next(it,mondayAfternoon)}.minOrNull().toString())
 }
 @Test fun roundsKeepExerciseOrderAndOnlyRestBetweenRounds(){val s=store();val p=s.adjusted().put("blockMode22","rounds");val d=obj("items" to arr(listOf(obj("id" to "chair","sets" to 2,"target" to 6),obj("id" to "row","sets" to 2,"target" to 6))));val steps=s.planner.steps(d,p);assertEquals(listOf("chair","row","chair","row"),steps.filter{it.s("kind")=="exercise"}.map{it.s("id")});assertEquals(1,steps.count{it.s("kind")=="rest"})}
 @Test fun pauseOnlyChangesPendingDaysAndCanResume(){org.junit.Assume.assumeTrue("La revisión de días futuros del ciclo no aplica el domingo", java.time.LocalDate.now().dayOfWeek != java.time.DayOfWeek.SUNDAY);val s=store();val tomorrow=plus(today(),1);s.toggleMission(today(),0);val original=s.day(today()).toString();s.review("pausar");assertEquals(original,s.day(today()).toString());assertEquals(0,s.day(tomorrow).a("items").length());s.review("mantener");assertTrue(s.day(tomorrow).a("items").length()>0);assertEquals(original,s.day(today()).toString())}

 @Test fun reductionSurvivesReloadAndExplicitSecondsKeepTheirUnit(){org.junit.Assume.assumeTrue("La revisión de días futuros del ciclo no aplica el domingo", java.time.LocalDate.now().dayOfWeek != java.time.DayOfWeek.SUNDAY);val s=store();val date=plus(today(),1);val before=s.day(date).a("items").getJSONObject(0).i("target");s.review("reducir");val target=s.day(date).a("items").getJSONObject(0).i("target");assertTrue(target<before);val reopened=NativeStore(context);reopened.refreshWeek();assertEquals(target,reopened.day(date).a("items").getJSONObject(0).i("target"));val item=obj("id" to "chair","unit" to "sec","target" to 20);assertEquals(20,s.planner.workSeconds(s.catalog.byId["chair"]!!,item))}

 @Test fun changedRestrictionsBlockMarkingAnIncompatibleManualMission(){val s=store();val routine=obj("id" to "manual-floor","name" to "Press","category" to "Fuerza","items" to arr(listOf(obj("id" to "press","sets" to 2,"target" to 8,"rest" to 60))));s.assign(routine,today());s.saveProfile(profile().put("restrictions",obj("noFloor" to true)));try{s.toggleMission(today(),0);fail("No debe confirmar un ejercicio incompatible")}catch(_:IllegalArgumentException){};assertFalse(s.logs.o(today()).a("items").getJSONObject(0).b("missionState"));assertEquals(0,s.stats().i("series"))}


 @Test fun mappedRestrictionKeepsManualAssignmentButBlocksIncompatibleConfirmation(){
  val s=store()
  val date=today()
  val routine=obj("id" to "manual-map","name" to "Press","category" to "Fuerza","items" to arr(listOf(obj("id" to "press","sets" to 2,"target" to 8,"rest" to 60))))
  s.assign(routine,date)
  val point=obj("id" to "shoulder_left_anterior","tri" to 123,"xyz" to arr(listOf(.1,.52,.1)),"condition" to "mild","painLevel" to "","recent" to false)
  s.saveProfile(s.profile!!.copyJson().put(BodyMapRestrictions.KEY,arr(listOf(point))))
  assertEquals("manual-map",s.day(date).s("routineId"))
  assertEquals("press",s.day(date).a("items").getJSONObject(0).s("id"))
  assertFalse(s.rules.compatibleWithMission(s.catalog.byId.getValue("press"),s.adjusted(),s.day(date).a("items").getJSONObject(0)))
  try{s.toggleMission(date,0);fail("No debe confirmar un ejercicio incompatible con el mapa")}catch(_:IllegalArgumentException){}
  assertFalse(s.logs.o(date).a("items").getJSONObject(0).b("missionState"))
  assertEquals(0,s.stats().i("series"))
 }
 
 @Test(timeout=60000) fun choosingFiveSixSevenInEitherModeKeepsDistinctMainExercises(){
  val s=store()
  for (mode in listOf("routines","challenges")) for (count in 5..7){
   val p=profile().put("trainingMode",mode).put("minutes",30)
    .put("weeklyCategories",arr(List(7){0})).put("dailyMissions",if(mode=="challenges")count else 2)
    .put("routineExerciseCount",if(mode=="routines")count else 2)
   s.saveProfile(p)
   val day=s.day(today())
   val rows=day.a("items").objects().filterNot{it.b("cardioExtra")}
   assertEquals("$mode / $count: "+day.s("mainCountNote"),count,rows.size)
   val guide=s.planner.steps(day,s.adjusted())
   if(mode=="routines"){
    assertEquals(count,rows.map{it.s("id")}.toSet().size)
    assertEquals(count,rows.map{s.catalog.byId.getValue(it.s("id")).family}.toSet().size)
    val seconds=guide.sumOf{it.i("seconds")}
    assertTrue("$mode / $count: $seconds s",seconds in 1620..1800)
    assertEquals(seconds,day.i("coordinatedSeconds"))
   }else{
    assertEquals(count,rows.map{s.catalog.byId.getValue(it.s("id")).family}.toSet().size)
    assertEquals("Las misiones no tienen un tiempo elegido",0,day.i("coordinatedAvailableMinutes"))
   }
   val exercises=guide.filter{it.s("kind")=="exercise"}
   assertTrue(rows.all{row->exercises.any{it.s("id")==row.s("id")}})
  }
 }
 @Test fun profileRoutineUsesExerciseCountWithoutChangingMissionCount(){
  val s=NativeStore(context)
  val p=profile().put("trainingMode","routines").put("minutes",30)
   .put("routineExerciseCount",1).put("dailyMissions",4).put("weeklyCategories",arr(List(7){0}))
  s.saveProfile(p)
  assertEquals(1,MonarchProfileAdapter.from(s)!!.dailyLimit)
  val day=s.day(today())
  assertTrue("No se debe forzar un ejercicio durante 30 minutos",day.a("items").objects().isEmpty())
  assertTrue("Hay que explicar por qué no se ofreció una rutina",day.s("blocked381").isNotBlank())
  s.saveProfile(p.copyJson().put("trainingMode","challenges"))
  assertEquals(4,MonarchProfileAdapter.from(s)!!.dailyLimit)
  assertEquals(1,s.profile!!.i("routineExerciseCount"))
 }

 @Test fun timingOnlyEditKeepsTheCurrentGuideAndRecordedWork() {
  val store=NativeStore(context)
  val date=today()
  val configured=profile().put("trainingMode","routines").put("minutes",30)
   .put("restSeconds",60).put("weeklyCategories",arr(List(7){0}))
  store.saveProfile(configured)
  val day=store.day(date)
  val steps=arr(store.planner.steps(day,store.adjusted()))
  val sig=hash(steps.toString()).toString(16)
  val log=store.log(date)
  log.a("items").getJSONObject(0).a("actual").getJSONObject(0).put("done",true)
  val before=log.toString()
  store.state.put("guidedSessions",obj(date to obj("nativeSignature" to sig,"index" to 1,"remaining" to 12)))
  store.saveProfile(configured.copyJson().put("restSeconds",90).put("minutes",20))
  store.refreshWeek()
  val cursor=store.state.o("guidedSessions").o(date)
  assertEquals(1,cursor.i("index"))
  assertEquals(12,cursor.i("remaining"))
  assertEquals(sig,cursor.s("nativeSignature"))
  assertEquals(steps.toString(),cursor.a("planSteps").toString())
  assertEquals(store.guidePlanIdentity(store.day(date)),cursor.s("planIdentity"))
  assertEquals(before,store.logs.o(date).toString())
  assertTrue(store.replannedSessionLogs().isEmpty())
 }

 @Test fun planningChangesRecreateOnlyUnstartedAutomaticToday(){
  val s=store()
  s.saveProfile(s.profile!!.copyJson().put("trainingMode","routines").put("minutes",30)
   .put("weeklyCategories",arr(List(7){0})))
  val p=s.adjusted()
  assertFalse(s.todayPlanningChanged(p,p.copyJson().put("name","Otro nombre")))
  for((field,value) in listOf("finalTarget" to (if(p.s("finalTarget")=="endurance")"strength" else "endurance"),
    "equipment" to (if(p.s("equipment")=="gym")"body" else "gym"),
    "restSeconds" to (if(p.i("restSeconds")==90)60 else 90),
    "optionalFiltersEnabled" to !p.b("optionalFiltersEnabled"))){
   assertTrue(field,s.todayPlanningChanged(p,p.copyJson().put(field,value)))
  }
  val original=s.day(today()).s("progressSettingsHash")
  s.saveProfile(s.profile!!.copyJson().put("minutes",45))
  assertNotEquals(original,s.day(today()).s("progressSettingsHash"))
  val log=s.log(today())
  log.a("items").getJSONObject(0).a("actual").getJSONObject(0).put("done",true)
  assertFalse(s.todayPlanningChanged(s.adjusted(),s.adjusted().put("weeklyCategories",arr(List(7){2}))))
 }

 @Test fun profileChangesKeepStartedSessionAndRecordedWork(){
  val s=NativeStore(context)
  val date=today()
  val lower=profile().put("trainingMode","routines").put("minutes",30)
   .put("weeklyCategories",arr(List(7){2}))
  s.saveProfile(lower)
  assertEquals("Tren inferior",s.day(date).s("title").substringBefore(" ·"))
  val l=s.log(date)
  val id=l.a("items").getJSONObject(0).s("id")
  l.a("items").getJSONObject(0).a("actual").getJSONObject(0).put("done",true)
  val before=l.toString()
  val cursor=obj("index" to 1,"remaining" to 12)
  s.state.put("guidedSessions",obj(date to cursor))
  val series=s.stats().i("series")
  assertEquals(1,series)
  s.saveProfile(lower.copyJson().put("weeklyCategories",arr(List(7){0})))
  assertEquals("Tren inferior",s.day(date).s("title").substringBefore(" ·"))
  assertEquals(before,s.log(date).toString())
  assertEquals(cursor.toString(),s.state.o("guidedSessions").o(date).toString())
  assertTrue(s.replannedSessionLogs().isEmpty())
  assertTrue(s.log(date).a("items").objects().any{it.s("id")==id})
  assertEquals(series,s.stats().i("series"))
  val reopened=NativeStore(context)
  assertEquals(series,reopened.stats().i("series"))
  assertEquals(before,reopened.log(date).toString())
 }

 @Test fun profileReplanDoesNotReplaceFinishedSessionsOrClearPain(){
  val s=store()
  val date=today()
  val changed=s.profile!!.copyJson().put("weeklyCategories",arr(List(7){2}))
  s.pain(date,"Molestia durante la rutina")
  val originalDay=s.day(date).toString()
  s.saveProfile(changed)
  assertEquals(originalDay,s.day(date).toString())
  val kept=s.log(date)
  assertTrue(kept.b("pain"))
  assertEquals("Molestia durante la rutina",kept.s("notes"))
  kept.put("complete",true)
  s.save()
  val before=s.day(date).toString()
  val finished=kept.toString()
  s.saveProfile(changed.copyJson().put("weeklyCategories",arr(List(7){0})))
  assertEquals(before,s.day(date).toString())
  assertEquals(finished,s.log(date).toString())
 }

}
