package com.huntersystem.app

import android.content.Context
import androidx.test.core.app.ApplicationProvider
import com.huntersystem.app.planning.*
import java.time.LocalDate
import org.json.JSONObject
import org.junit.Assert.*
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [35])
class ReleasedIntensityComparisonTest {
    @Test fun pairedCasesAcrossTheThreeEntryPoints() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val s = NativeStore(context)
        val source = MonarchActivitySource(s)
        val materials = s.catalog.automaticExercises.filter { it.gym }
            .flatMap { it.gymRequirements + it.equipmentKeys }.distinct()
        val day = LocalDate.now()
        val previous = day.minusDays(1)
        val category = Category.UPPER
        data class Scenario(val name: String, val score: Int = 0,
            val group: Category = Category.UPPER, val overall: Int = 0,
            val interrupted: Boolean = false, val minutes: Int = 20)
        val xp=(0..100000 step 10).first { RankXp.rankIndex(it)==2 }
        val missingBaselines=mutableListOf<String>()
        for (flow in listOf("perfil", "offline", "gym")) {
            val gym = flow == "gym"
            val p = obj("name" to "QA synthetic", "age" to 30, "bodyAvailable" to true,
                "dumbbellsAvailable" to !gym, "equipment" to if(gym) "gym" else "db",
                "gymEquipment23" to arr(if(gym) materials else emptyList<String>()),
                "materials46" to arr(if(gym) materials else emptyList<String>()),
                "restSeconds" to 60, "experience" to "intermediate", "difficulty" to "intermediate",
                "intensityPreference" to "moderada", "trainingScale" to 1.0, "hunterXpRankIndex" to 2,
                "goalGroup" to "build", "goal" to "muscle", "finalTarget" to "muscle",
                "profileObjective" to "muscle", "trainingMode" to "routines",
                "automaticRoutineCount" to true, "blockMode22" to "exercise", "minutes" to 20,
                "weeklyCategories" to arr(List(7){category.ordinal}),
                "weekPlan" to arr(List(7){"train"}), "weekFocus" to arr(List(7){"upper"}))
            fun seed(minutes:Int, prior:JSONObject? = null, scenario:Scenario = Scenario("none")) {
                s.state.put("profile",p.copyJson().put("minutes",minutes))
                s.state.put("hunterXpV1",obj("baseline" to xp,"awards" to obj()))
                s.state.put("monarcaPlanningV2",obj("efforts" to arr(if(scenario.score == 0) emptyList<JSONObject>()
                    else listOf(obj("date" to previous.toString(),"category" to scenario.group.code,
                        "rpe" to scenario.score,"completed" to true,"interrupted" to scenario.interrupted)))))
                val rows=prior?.a("items")?.objects().orEmpty().filterNot{it.b("cardioExtra")}
                val performed=rows.filter{it.s("unit")=="reps"}.map{row->
                    obj("id" to row.s("id"),"unit" to "reps","sets" to 2,"target" to 8,
                        "actual" to arr(List(2){obj("value" to 8,"done" to true)}))
                }
                val logs=JSONObject()
                if(prior!=null)logs.put(previous.toString(),obj("date" to previous.toString(),
                    "kind" to "strength","complete" to true,"items" to arr(performed)).also{
                        if(scenario.overall>0)it.put("rpe",scenario.overall).put("globalRpe",scenario.overall)
                    })
                s.state.put("logs",logs).put("cycles",arr(if(prior==null) emptyList<JSONObject>()
                    else listOf(obj("days" to arr(listOf(prior.copyJson().put("date",previous.toString())))))))
            }
            fun proposals(date:LocalDate, minutes:Int): List<JSONObject> {
                val repo=MonarchProgressRepository(s)
                if(flow=="perfil")return listOf(s.makeDay(date.toString(),reuseTodayPin=false))
                val learned=s.coordinatorLearning()
                return s.planner.generateRoutineOptions(flow,"upper",1,minutes,"paired-intensity",s.profile!!,s.logs,date,
                    history=TrainingHistory(efforts=repo.efforts(),interruptions=repo.interruptions()),
                    learnedPace=learned.paceFactors(date),learnedPriorities=learned.priorities(date,category,minutes),
                    automaticStrengthCount=true)
            }
            seed(20)
            val prior = proposals(previous,20).firstOrNull{it.a("items").length()>0}
            assertNotNull("Previous positive plan for $flow",prior)
            val cases = listOf(Scenario("none"),Scenario("3",3),Scenario("7",7),Scenario("8",8),
                Scenario("9",9), Scenario("45-baseline",minutes=45),Scenario("45-after-9",9,minutes=45),
                Scenario("other-9",9,Category.LOWER), Scenario("other-9-plus-overall-9",9,Category.LOWER,9),
                Scenario("interruption",5,interrupted=true))
            for (scenario in cases) {
                seed(scenario.minutes,prior,scenario)
                val proposals=proposals(day,scenario.minutes)
                val nonEmpty=proposals.filter{it.a("items").length()>0}
                val band=if(scenario.minutes==20)1080..1200 else 2580..2700
                val interpretations=MonarchProgressRepository(s)
                val decision=CategoryEffortPolicy.decide(interpretations.efforts(),day,category,interpretations.interruptions())
                println("HUNTER_INTENSITY|$flow|${scenario.name}|$decision|${nonEmpty.size}|${proposals.firstOrNull()?.s("blocked381").orEmpty()}")
                if(scenario.name=="none" && nonEmpty.isEmpty())missingBaselines += flow
                for(plan in nonEmpty){
                    val guide=s.planner.steps(plan,s.profile!!)
                    val work=plan.a("items").objects().filterNot{it.b("cardioExtra")}
                    assertTrue("Time band $flow ${scenario.name}",plan.i("coordinatedSeconds") in band)
                    if (decision==Adaptation.RECOVER_ONE){
                        assertEquals(1,work.size)
                        val meta=source.byId(work.single().s("id"))!!
                        assertEquals(Intensity.LOW,meta.intensity)
                        assertEquals(1,meta.technicalLevel)
                    }
                    if (decision==Adaptation.REDUCE_TWO) assertTrue(work.size<=2)
                    val dose=work.joinToString(";") { row ->
                        val id=row.s("id")
                        val meta=source.byId(id)
                        val targets=(0 until row.i("sets")).map{s.planner.seriesTarget(row,it)}
                        "$id:${meta?.technicalLevel}/${meta?.intensity}:$targets:${row.s("unit")}:rest=${row.i("rest")}"
                    }
                    println("HUNTER_DOSE|$flow|${scenario.name}|${plan.i("coordinatedSeconds")}|${guide.sumOf{it.i("seconds")}}|$dose")
                }
            }
        }
        assertTrue("No positive baseline with identical logged work: $missingBaselines",missingBaselines.isEmpty())
    }
}
