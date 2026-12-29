package com.huntersystem.app

import com.huntersystem.app.planning.Category
import com.huntersystem.app.planning.ProfileSignature
import com.huntersystem.app.planning.TrainingSessionCoordinator
import com.huntersystem.app.planning.DailyMission
import com.huntersystem.app.planning.RoutineDurationPolicy
import com.huntersystem.app.planning.EffortObservation
import java.io.File
import java.time.LocalDate
import org.json.JSONObject
import org.junit.Assert.*
import org.junit.Test

/** Real catalogue and the same generator entry as the offline/gym screens.
 * Independent windows measure the actual rendered guide, not its label.
 */
class MilitaryTrainingTest {
    private val catalog = Catalog(loader = { File("src/main/assets", it).readText() },
        binaryLoader = { File("src/main/assets",it).takeIf(File::isFile)?.inputStream() })
    private val planner = Planner(catalog, Rules(catalog))
    private val day = LocalDate.of(2026, 12, 20)
    private val categories = mapOf("upper" to Category.UPPER, "core" to Category.CENTRAL, "lower" to Category.LOWER)
    private val equipment = catalog.automaticExercises.filter { it.gym }
        .flatMap { it.gymRequirements + it.equipmentKeys }.distinct()

    private fun settings(mode:String, group:Category, minutes:Int) =
        obj("name" to "Perfil de prueba","age" to 30,"bodyAvailable" to true,
            "dumbbellsAvailable" to (mode!="gym"),"equipment" to if(mode=="gym")"gym" else "db",
            "gymEquipment23" to arr(if(mode=="gym")equipment else emptyList<String>()),
            "materials46" to arr(if(mode=="gym")equipment else emptyList<String>()),
            "restSeconds" to 90,"experience" to "advanced","difficulty" to "advanced",
            "intensityPreference" to "moderada","trainingScale" to 1.0,"hunterXpRankIndex" to 4,
            "goalGroup" to "build","goal" to "strength","finalTarget" to "strength",
            "profileObjective" to "strength","trainingMode" to "routines",
            "minutes" to minutes,"routineExerciseCount" to 1,"automaticRoutineCount" to true,
            "weeklyCategories" to arr(List(7){group.ordinal}))

    @Test fun militaryBranchProfilesUseAdvancedWithThreeTechnicalLevels() {
        val p=settings("offline",Category.UPPER,20)
        val before=p.toString()
        val old=p.copyJson().put("difficulty","military")
        MilitaryTraining.migrate(old)
        assertEquals(2,level(old))
        assertEquals(MonarchProfileAdapter.from(p,day),MonarchProfileAdapter.from(old,day))
        for ((i,choice) in listOf("basic","intermediate","advanced").withIndex()) {
            val profile=p.copyJson().put("difficulty",choice)
            MilitaryTraining.migrate(profile)
            assertEquals(i,level(profile))
            assertTrue(RankXp.trainingLevel(i,5)<=2)
        }
        assertTrue(planner.generateRoutineOptions("offline","upper",3,20,"test",p,JSONObject(),day).isEmpty())
        assertEquals(before,p.toString())
    }

    @Test fun usesRealCatalogAndOnlyThreeGroups() {
        val selected=catalog.activeExercises.filter{MilitaryTraining.includes(it,catalog.classification(it.id)?.category)}
        assertEquals(categories.values.toSet(),selected.map{catalog.classification(it.id)!!.category}.toSet())
        assertTrue(selected.map{it.id}.containsAll(listOf("pushup","new46-pullup","home-handrelease23",
            "plank","farmerwalk","new46-sledback","elite4120-trap-deadlift","home-hopforward30","curlup")))
        assertEquals(selected.size,selected.distinctBy{it.id}.size)
        assertFalse(selected.any { it.id=="curl" || it.id=="jog" })
    }

    @Test fun timedAdvancedMatrixUsesCompatibleRowsAndRespectsClocks() {
        for(mode in listOf("offline","gym")) for((key,group) in categories) {
            val p=settings(mode,group,20)
            val snapshot=p.toString()
            val source=planner.planningSource(p)
            for(minutes in listOf(10,15,20,30,45,60)){
                val plans=planner.generateRoutineOptions(mode,key,2,minutes,"test",p,JSONObject(),day,
                    automaticStrengthCount=true)
                assertTrue("$mode/$key/$minutes", plans.isNotEmpty())
                for (plan in plans) {
                    assertTrue(plan.s("name").contains("Avanzado"))
                    assertEquals(2,plan.i("level"))
                    assertTrue(plan.i("coordinatedSeconds").toLong() in RoutineDurationPolicy.band(minutes))
                    val rows=plan.a("items").objects()
                    assertTrue(rows.isNotEmpty())
                    for(row in rows) {
                        val m=source.byId(row.s("id"))!!
                        assertEquals(group,m.category)
                        val exercise=catalog.byId.getValue(m.id)
                        val selectedGym=exercise.equipmentKeys.isNotEmpty() &&
                            exercise.equipmentKeys.all{it in p.a("gymEquipment23").strings()}
                        val bodyFallback=plan.b("bodyweightFallback") && p.b("bodyAvailable") &&
                            !exercise.gym && exercise.equipment=="body" &&
                            exercise.equipmentKeys.all{it=="space"}
                        assertTrue("$mode/$key/$minutes equipment for ${m.id}",
                            mode!="gym" || exercise.gym || selectedGym || bodyFallback)
                        assertFalse(m.requiresSupervision)
                    }
                }
            }
            assertEquals(snapshot,p.toString())
        }
    }

    @Test fun missionsRespectBodyOnlyRecoveryAndImpactFilters() {
        for((key,group) in categories) {
            val p=settings("offline",group,20).put("trainingMode","challenges").put("dailyMissions",5)
                .put("equipment","body").put("dumbbellsAvailable",false).put("restrictions",obj("noImpact" to true))
            val profile=MonarchProfileAdapter.from(p,day)!!
            val source=planner.planningSource(p)
            fun plan(effort:Int)=planner.choose(p,"strength","test",date=day.toString(),
                trainingProfile=profile,observations=listOf(EffortObservation(day.minusDays(1),group,effort,true)))
                .a("items").objects().filterNot{it.b("cardioExtra")}
            val normal=plan(5)
            assertEquals(key,5,normal.size)
            for(row in normal) {
                val m=source.byId(row.s("id"))!!
                assertEquals(group,m.category)
                assertTrue(m.equipment.isEmpty())
                assertFalse(catalog.byId.getValue(m.id).impact)
            }
            assertTrue(plan(9).size<=1)
            assertTrue(plan(8).size<=2)
        }
    }

    private fun logsFor(id:String,group:Category,target:Int,sets:Int,effort:Int):JSONObject {
        val logs=JSONObject()
        for (ago in listOf(4L,1L)) {
            val row=obj("id" to id,"sets" to sets,"unit" to catalog.byId.getValue(id).unit,
                "actual" to arr(List(sets){obj("done" to true,"value" to target)}))
            logs.put(day.minusDays(ago).toString(),obj("complete" to true,
                MonarchLegacyHistory.CATEGORY_EFFORTS to obj(group.code to effort),
                "items" to arr(listOf(row))))
        }
        return logs
    }

    private fun mission(id:String,group:Category,logs:JSONObject,age:Int=30):JSONObject {
        val p=settings("offline",group,20).put("trainingMode","challenges")
            .put("dailyMissions",1).put("hunterXpRankIndex",5).put("age",age)
        val profile=MonarchProfileAdapter.from(p,day)!!
        val pin=DailyMission(day,group,ProfileSignature.of(profile),"test",listOf(id),"test")
        val plan=planner.choose(p,"strength","test",logs,day.toString(),trainingProfile=profile,pinned=pin)
        return plan.a("items").objects().firstOrNull{it.s("id")==id}?:error("Missing $id in $plan")
    }

    @Test fun actualSetsAndSurveysRemainAuthoritativeBeyondBenchmarksAndRankS() {
        for((id,group,n) in listOf(Triple("pushup",Category.UPPER,38),
            Triple("squat",Category.LOWER,32),Triple("curlup",Category.CENTRAL,42),
            Triple("bearcrawl",Category.CENTRAL,100))) {
            val logs=logsFor(id,group,n,2,3)
            val snapshot=logs.toString()
            val row=mission(id,group,logs)
            assertEquals(id,listOf(n+1,n),row.a("coordinatedSetTargets").ints())
            assertEquals(n+1,planner.seriesTarget(row,0))
            assertEquals(n,planner.seriesTarget(row,1))
            assertEquals(snapshot,logs.toString())
        }
        for((effort,delta) in listOf(1 to 5,2 to 3,3 to 1,5 to 0,7 to 0)){
            val row=mission("pushup",Category.UPPER,logsFor("pushup",Category.UPPER,12,6,effort))
            assertEquals(6,row.i("sets"))
            assertEquals(72+delta,row.a("coordinatedSetTargets").ints().sum())
        }
    }

    @Test fun successiveSurveysContinueWellPastTheReference() {
        val group=Category.UPPER
        val last=day.minusDays(1).toString()
        val older=day.minusDays(4).toString()
        val logs=logsFor("pushup",group,30,1,3)
        repeat(35) { step ->
            val target=mission("pushup",group,logs).i("target")
            assertEquals(31+step,target)
            logs.put(older,logs.o(last).copyJson())
            logs.o(last).a("items").getJSONObject(0).a("actual").getJSONObject(0).put("value",target)
        }
        logs.o(last).o(MonarchLegacyHistory.CATEGORY_EFFORTS).put(group.code,6)
        assertEquals(65,mission("pushup",group,logs).i("target"))
    }

    @Test fun timedGuideCanFitAConfirmedAdvancedMovement() {
        val group=Category.UPPER
        val logs=logsFor("pushup",group,38,2,3)
        val p=settings("offline",group,20)
        val offers=planner.generateRoutineOptions("offline","upper",2,20,"test",p,logs,day,
            learnedPriorities=mapOf("pushup" to 250),automaticStrengthCount=true)
        val rows=offers.flatMap{it.a("items").objects()}.filter{it.s("id")=="pushup"}
        assertTrue(rows.any{it.a("coordinatedSetTargets").ints()==listOf(39,38)})
        assertTrue(offers.all{it.i("coordinatedSeconds").toLong() in RoutineDurationPolicy.band(20)})
    }

    @Test fun partialStaleOrUnrelatedEvidenceCannotRaiseTheAdvancedDose() {
        val group=Category.UPPER
        fun logs()=logsFor("pushup",group,38,2,3)
        fun checkBlocked(history:JSONObject,age:Int=30) {
            val row=mission("pushup",group,history,age)
            assertTrue(row.i("target")<=24)
        }
        val last=day.minusDays(1).toString()
        for(flag in listOf("pain","fatigue","manual","interrupted")) {
            val l=logs()
            l.o(last).put(flag,true)
            checkBlocked(l)
        }
        val partial=logs()
        partial.o(last).a("items").getJSONObject(0).a("actual").getJSONObject(0).put("done",false)
        checkBlocked(partial)
        val unrelated=logs()
        unrelated.o(last).put(MonarchLegacyHistory.CATEGORY_EFFORTS,obj(Category.LOWER.code to 1))
        checkBlocked(unrelated)
        val stale=logs()
        stale.put(day.minusDays(22).toString(),stale.remove(day.minusDays(4).toString()))
        checkBlocked(stale)
        checkBlocked(logs(),17)
    }

    @Test fun surveyAdjustsTheTotalOnceAndPreservesUnevenSets() {
        fun next(values:List<Int>,allow:Boolean=true)=
            TrainingSessionCoordinator.advancedTargets(values,3,false,allow)!!.targets
        assertEquals(listOf(31,29,30),next(listOf(31,28,30)))
        assertEquals(listOf(31,28,30),next(listOf(31,28,30),false))
        assertEquals(601,next(listOf(300,300)).sum())
        assertNull(TrainingSessionCoordinator.advancedTargets(listOf(38),9,false,true))
    }
}
