package com.huntersystem.app
import android.content.Context
import android.content.ContextWrapper
import androidx.test.core.app.ApplicationProvider
import com.huntersystem.app.planning.*
import java.io.File
import java.time.LocalDate
import java.util.UUID
import org.json.JSONObject
import org.junit.Assert.*
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk=[35])
class AllDurationProfileCoverageTest {
 private val date=LocalDate.of(2026,12,23)
 private fun checkLevel(level:Int){
  val context=ApplicationProvider.getApplicationContext<Context>()
  val folder=File(context.cacheDir,"long-profile-"+UUID.randomUUID()).apply{mkdirs()}
  val store=NativeStore(object:ContextWrapper(context){override fun getFilesDir()=folder})
  val equipment=store.catalog.automaticExercises.filter{it.gym}.flatMap{it.gymRequirements+it.equipmentKeys}.distinct()
  val report=File("build/qa/all-minutes-profile-$level.txt").apply{parentFile?.mkdirs();writeText("")}
  try{
   val failures=mutableListOf<String>()
   for(mode in listOf("body","db","gym"))for(key in listOf("upper","core","lower")){
    val group=checkNotNull(CategoryMapper.normalize(key))
    val p=obj("age" to 28,"name" to "Perfil prueba","height" to 175,"weight" to 75,
      "equipment" to mode,"bodyAvailable" to true,"dumbbellsAvailable" to (mode=="db"),
      "dumbbellWeightsKg" to arr(listOf(2.5,5.0)),
      "gymEquipment23" to arr(if(mode=="gym")equipment else emptyList<String>()),
      "materials46" to arr(if(mode=="gym")equipment else listOf("mat","wall","chair")),
      "restSeconds" to 60,"experience" to listOf("beginner","intermediate","advanced")[level],
      "difficulty" to listOf("basic","intermediate","advanced")[level],
      "intensityPreference" to "moderada","trainingScale" to 1.0,
      "goalGroup" to "build","goal" to "strength","finalTarget" to "strength","profileObjective" to "strength",
      "automaticRoutineCount" to true,"routineExerciseCount" to 10,"dailyMissions" to 3,
      "weekPlan" to arr(List(7){"train"}),"weekFocus" to arr(List(7){key}),
      "weeklyCategories" to arr(List(7){group.ordinal}),"optionalFiltersEnabled" to false,
      "health" to obj("pain" to "none"),"restrictions" to JSONObject())
    val rank=listOf(0,2,4)[level]
    val xp=(0..100000 step 10).first{RankXp.rankIndex(it)==rank}
    store.state.put("hunterXpV1",obj("baseline" to xp,"awards" to obj()))
    for(minutes in 10..60){
     val missions=minutes==0
     val profile=p.copyJson().put("trainingMode",if(missions)"challenges" else "routines").put("minutes",if(missions)60 else minutes)
     store.state.put("profile",profile)
     val label="profile/$mode/$key/$level/${if(missions)"mission" else minutes}"
     val start=System.nanoTime()
     val proposal=store.makeDay(date.toString(),reuseTodayPin=false)
     val rows=proposal.a("items").objects().filterNot{it.b("cardioExtra")}
     val seconds=store.planner.steps(proposal,store.adjusted()).sumOf{it.i("seconds")}
     val line="$label | ${rows.size} | $seconds | ${proposal.b("coordinatedTimeLimitedByDose")} | ${proposal.s("blocked381")} | ${(System.nanoTime()-start)/1_000_000} ms"
     println(line);report.appendText(line+"\n")
     if(rows.isEmpty()){failures+=line;continue}
     assertTrue(label,rows.size in 1..10)
     assertEquals(label,rows.size,rows.map{it.s("id")}.distinct().size)
     assertTrue(label,rows.all{store.catalog.classification(it.s("id"))?.category==group})
     if(missions){assertEquals(label,0,proposal.i("coordinatedAvailableMinutes"))}
     else{
      assertTrue("$label budget",seconds in 1..minutes*60)
      assertEquals(label,seconds,proposal.i("coordinatedSeconds"))
      assertEquals(label,minutes,proposal.i("coordinatedAvailableMinutes"))
      val checkpoints=mapOf(10 to 480,15 to 780,20 to 1080,30 to 1620,45 to 2580,60 to 3300)
      val points=checkpoints.keys.sorted();val lo=points.last{it<=minutes};val hi=points.first{it>=minutes}
      val min=if(lo==hi)checkpoints.getValue(lo) else checkpoints.getValue(lo)+(checkpoints.getValue(hi)-checkpoints.getValue(lo))*(minutes-lo)/(hi-lo)
      if(seconds<min)failures+="$label short $seconds"
     }
     assertEquals(label,0,store.logs.length())
    }
   }
   assertTrue(failures.joinToString("\n"),failures.isEmpty())
  }finally{folder.deleteRecursively()}
 }
 @Test fun basic()=checkLevel(0)
 @Test fun intermediate()=checkLevel(1)
 @Test fun advanced()=checkLevel(2)
}
