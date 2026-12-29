package com.huntersystem.app

import org.json.JSONObject
import org.junit.Assert.*
import org.junit.Test
import java.io.File
import java.time.LocalDate

/** Runs actual Library and scheduled planning entry points with synthetic profile points. */
class BodyMapGeneratorIntegrationTest {
    private val date=LocalDate.of(2026,12,23)
    private fun file(name:String)=listOf(File("src/main/assets",name),File("app/src/main/assets",name)).firstOrNull{it.isFile}
    private val catalog=Catalog(loader={name->checkNotNull(file(name)){name}.readText()},binaryLoader={name->file(name)?.inputStream()})
    private val rules=Rules(catalog)
    private val planner=Planner(catalog,rules)
    private fun point(id:String,condition:String="mild",pain:String="",recent:Boolean=false)=obj(
        "id" to id,"tri" to 123,"xyz" to arr(listOf(.1,.52,.1)),
        "condition" to condition,"painLevel" to pain,"recent" to recent)
    private fun profile(gym:Boolean,points:List<JSONObject>,category:Int=0,minutes:Int=20,
                        missions:Boolean=false)=obj("age" to 28,"difficulty" to "basic",
        "equipment" to if(gym)"gym" else "body","bodyAvailable" to true,
        "dumbbellsAvailable" to gym,"dumbbellWeightsKg" to arr(listOf(2.5,5.0)),
        "minutes" to minutes,"trainingMode" to if(missions)"challenges" else "routines",
        "dailyMissions" to 5,"routineExerciseCount" to 5,"automaticRoutineCount" to !missions,
        "profileObjective" to "general","goal" to "general","restSeconds" to 30,
        "intensityPreference" to "baja","materials46" to arr(listOf("mat","wall","chair")),
        "gymEquipment23" to arr(if(gym)listOf("bench","machine","cable","barbell","bike","rower","elliptical","cardio","smith") else emptyList()),
        "weeklyCategories" to arr(List(7){category}),"health" to obj("pain" to "none"),
        "restrictions" to JSONObject(),BodyMapRestrictions.KEY to arr(points))
    private fun offers(p:JSONObject,mode:String="offline",category:String="upper",minutes:Int=20)=
        planner.generateRoutineOptions(mode,category,0,minutes,"default",p,JSONObject(),date=date,automaticStrengthCount=true)
    private fun verifyOffer(p:JSONObject,row:JSONObject,maximumMinutes:Int,category:String,shortfall:Boolean?=null) {
        val items=row.a("items").objects()
        assertTrue("No main exercises",items.isNotEmpty())
        assertEquals(items.size,items.map{it.s("id")}.distinct().size)
        assertTrue(items.size<=10)
        val steps=planner.steps(row,p)
        val actual=steps.sumOf{it.i("seconds")}
        assertTrue("Duration must be actual and within original selected budget",actual in 1..maximumMinutes*60)
        assertEquals(actual,row.i("coordinatedSeconds"))
        if(shortfall!=null){
            val outsideBand=actual.toLong() !in com.huntersystem.app.planning.RoutineDurationPolicy.band(maximumMinutes)
            assertEquals("Time-limit flag must reflect the measured guide",outsideBand,row.b("coordinatedTimeLimitedByDose"))
            assertEquals("Body-map shortfall is only set for a measured short guide",
                shortfall&&outsideBand,row.b("bodyMapCompatibleShortfall"))
        }
        if(row.has("availableMinutes"))assertEquals(maximumMinutes,row.i("availableMinutes"))
        items.forEach{item->
            val id=item.s("id")
            assertEquals(com.huntersystem.app.planning.CategoryMapper.normalize(category),catalog.classification(id)?.category)
            assertTrue("$id violates rules: "+rules.reasons(catalog.byId.getValue(id),p),rules.compatible(catalog.byId.getValue(id),p))
        }
        steps.map{it.s("id")}.filter{it in catalog.byId}.distinct().forEach{id->
            assertTrue("Guide complement violates rules: $id",rules.compatible(catalog.byId.getValue(id),p))
        }
    }
    @Test fun basicUpperTwentyMaintainsSelectedDurationAndOffersActualCompatibleWork() {
        for(gym in listOf(false,true)){
            val mode=if(gym)"gym" else "offline"
            val unrestricted=profile(gym,emptyList())
            val baseline=offers(unrestricted,mode)
            assertTrue("Baseline must generate: $mode",baseline.isNotEmpty())
            baseline.forEach{verifyOffer(unrestricted,it,20,"upper",false);assertTrue(it.i("coordinatedSeconds")>=18*60)}
            val knee=profile(gym,listOf(point("knee_left_anterior")))
            val limited=offers(knee,mode)
            assertTrue("Knee must not remove unrelated upper work: $mode",limited.isNotEmpty())
            limited.forEach{verifyOffer(knee,it,20,"upper",true);assertTrue(it.a("items").objects().all{r->r.i("sets") in 1..2})}
            val first=limited.first()
            println("KNEE "+mode+" "+first.i("coordinatedSeconds")+"s "+first.a("items").objects().map{catalog.byId.getValue(it.s("id")).name})
        }
    }
    @Test fun anatomicalExceptionsAreNarrowAndMultiplePointsIntersect() {
        val wrist=profile(false,listOf(point("wrist_left")))
        val scapular=catalog.byId.getValue("hs379-scapular")
        assertNull(BodyMapRestrictions.reason(scapular,wrist))
        assertNotNull(BodyMapRestrictions.reason(catalog.byId.getValue("wall"),wrist))
        val fake=Exercise(scapular.raw.copyJson().put("wristLoad",true))
        assertNotNull(BodyMapRestrictions.reason(fake,wrist))
        val result=offers(wrist)
        assertTrue(result.isNotEmpty())
        result.forEach{verifyOffer(wrist,it,20,"upper",true)}
        val kneeWrist=profile(false,listOf(point("knee_left_anterior"),point("wrist_left")))
        val combined=offers(kneeWrist)
        assertTrue(combined.isNotEmpty());combined.forEach{verifyOffer(kneeWrist,it,20,"upper",true)}
        assertNull(BodyMapRestrictions.reason(catalog.byId.getValue("heel"),wrist))
        assertNotNull(BodyMapRestrictions.reason(catalog.byId.getValue("bird"),wrist))
        val knee=profile(false,listOf(point("knee_left_anterior")))
        assertNull(BodyMapRestrictions.reason(catalog.byId.getValue("toelift"),knee))
        assertNotNull(BodyMapRestrictions.reason(catalog.byId.getValue("legextend"),knee))
        val shoulder=profile(false,listOf(point("shoulder_left_anterior")))
        assertNotNull(BodyMapRestrictions.reason(scapular,shoulder))
        assertTrue("Do not fabricate compatible upper movements from other categories",offers(shoulder).isEmpty())
    }
    @Test fun scheduledRoutinesAndMissionsRespectPointsAndUseAvailableCandidates() {
        val ids=listOf("knee_left_anterior","wrist_left","lumbar_back")
        for(id in ids)for(missions in listOf(false,true)){
            val p=profile(false,listOf(point(id)),missions=missions)
            val adapted=checkNotNull(MonarchProfileAdapter.from(p,date))
            val row=planner.choose(p,"strength","map-qa",date=date.toString(),trainingProfile=adapted)
            assertTrue("$id missions=$missions: "+row.s("blocked"),row.a("items").length()>0)
            assertTrue(row.s("blocked").isBlank())
            assertTrue(row.a("items").objects().all{it.i("sets") in 1..2})
            if(!missions)verifyOffer(p,row,20,"upper")
            else {
                assertTrue(row.a("items").objects().all{rules.compatible(catalog.byId.getValue(it.s("id")),p)})
                assertEquals(0,row.i("coordinatedAvailableMinutes"))
            }
            println("SCHEDULE $id missions=$missions "+row.a("items").objects().map{it.s("id")})
        }
    }
    @Test fun requestedTimeIsNotClampedForLocalizedPointsAndModerateNeverIncreasesDose() {
        for(minutes in listOf(20,30,45,60))for(gym in listOf(false,true)){
            val mode=if(gym)"gym" else "offline"
            val mild=profile(gym,listOf(point("knee_left_anterior")),minutes=minutes)
            val result=offers(mild,mode,minutes=minutes)
            assertTrue(result.isNotEmpty())
            result.forEach{verifyOffer(mild,it,minutes,"upper");assertEquals(minutes,it.i("availableMinutes"))}
            println("DURATION "+minutes+" "+mode+" "+result.first().i("coordinatedSeconds"))
            val moderate=profile(gym,listOf(point("knee_left_anterior","pain","moderate")),minutes=minutes)
            val reduced=offers(moderate,mode,minutes=minutes)
            assertTrue(reduced.isNotEmpty())
            reduced.forEach{verifyOffer(moderate,it,minutes,"upper");assertTrue(it.a("items").objects().all{r->r.i("sets")==1&&!r.b("localInitialDose")})}
        }
    }
    @Test fun otherSelectedCategoriesAndDeclaredEquipmentAreNotSilentlyReplaced() {
        val db=profile(false,listOf(point("knee_left_anterior"))).put("equipment","db").put("dumbbellsAvailable",true)
        val upper=offers(db)
        assertTrue(upper.isNotEmpty())
        upper.forEach{verifyOffer(db,it,20,"upper")}
        println("DUMBBELL "+upper.first().i("coordinatedSeconds")+" "+upper.first().a("items").objects().map{it.s("id")})
        for((category,code) in listOf(1 to "core",2 to "lower",3 to "mobility",4 to "cardio")){
            val p=profile(false,listOf(point("wrist_left")),category=category)
            val kind=when(category){3->"recovery";4->"cardio";else->"strength"}
            val adapted=checkNotNull(MonarchProfileAdapter.from(p,date))
            val plan=planner.choose(p,kind,"map-qa",date=date.toString(),trainingProfile=adapted)
            if(code=="core") assertTrue("Unloaded supine heel work remains eligible for mild isolated wrist: "+plan.s("blocked"),plan.a("items").length()>0)
            if(plan.a("items").length()>0){
                verifyOffer(p,plan,20,code)
                assertTrue(plan.s("blocked").isBlank())
                println("CATEGORY "+code+" "+plan.i("coordinatedSeconds")+" "+plan.a("items").objects().map{it.s("id")})
            }else println("CATEGORY "+code+" unavailable: "+plan.s("blocked"))
        }
    }
    @Test fun recentHighEffortDisablesTheOrdinaryStartingDose() {
        val p=profile(false,listOf(point("knee_left_anterior")))
        val history=com.huntersystem.app.planning.TrainingHistory(efforts=listOf(
            com.huntersystem.app.planning.EffortObservation(date.minusDays(1),com.huntersystem.app.planning.Category.UPPER,9,true)))
        val result=planner.generateRoutineOptions("offline","upper",0,20,"default",p,JSONObject(),date=date,
            automaticStrengthCount=true,history=history)
        result.forEach{verifyOffer(p,it,20,"upper");assertTrue(it.a("items").objects().all{r->r.i("sets")==1&&!r.b("localInitialDose")})}
        val plan=planner.choose(p,"strength","map-qa",date=date.toString(),trainingProfile=MonarchProfileAdapter.from(p,date),observations=history.efforts)
        assertTrue(plan.a("items").objects().all{it.i("sets")==1&&!it.b("localInitialDose")})
    }
    @Test fun pausingOriginalOptionalFiltersNeverDisablesAnatomicalPointsOrClinicalRestrictions() {
        val p=profile(true,listOf(point("wrist_left"))).put("optionalFiltersEnabled",true)
            .put("optionalTrainingFilters",obj("noImpact" to true,"noLoad" to true))
        assertTrue(ProfileOptionalFilters.applies(p,"noLoad"))
        assertFalse(JumpPreference.permits(p))
        p.put("optionalFiltersEnabled",false)
        assertFalse(ProfileOptionalFilters.applies(p,"noLoad"))
        assertTrue(p.o("optionalTrainingFilters").b("noLoad"))
        assertTrue(BodyMapRestrictions.hasSelection(p))
        assertNotNull(BodyMapRestrictions.reason(catalog.byId.getValue("wall"),p))
        p.put("restrictions",obj("noImpact" to true,"noLoad" to true))
        assertFalse(JumpPreference.permits(p))
        assertTrue(rules.reasons(catalog.byId.getValue("curl"),p).any{it.contains("Carga externa")})
        assertTrue(BodyMapRestrictions.hasSelection(p))
    }
    @Test fun seriousOrIncompleteConditionsNeverGenerate() {
        val severe=listOf(point("wrist_left","fracture"),point("wrist_left","pain","strong"),
            point("wrist_left","mild",recent=true),point("wrist_left","other"),point("wrist_left","pending"))
        for(mark in severe)for(missions in listOf(false,true)){
            val p=profile(false,listOf(mark),missions=missions)
            assertFalse(rules.gate(p).ok)
            assertTrue(offers(p).isEmpty())
            val row=planner.choose(p,"strength","map-qa",date=date.toString(),trainingProfile=MonarchProfileAdapter.from(p,date))
            assertEquals(0,row.a("items").length())
            assertTrue(row.s("blocked").isNotBlank())
        }
    }
}
