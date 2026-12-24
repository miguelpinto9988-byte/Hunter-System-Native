package com.huntersystem.app
import com.huntersystem.app.planning.*
import java.io.File
import java.time.LocalDate
import org.json.JSONObject
import org.junit.Assert.*
import org.junit.Test

class AllDurationCoverageTest {
 private val catalog=Catalog(loader={File("src/main/assets",it).readText()},binaryLoader={File("src/main/assets",it).takeIf(File::isFile)?.inputStream()})
 private val planner=Planner(catalog,Rules(catalog))
 private val date=LocalDate.of(2026,12,23)
 private val equipment=catalog.automaticExercises.filter{it.gym}.flatMap{it.gymRequirements+it.equipmentKeys}.distinct()
 private fun checkLevel(level:Int){
  val missing=mutableListOf<String>()
  val report=File("build/qa/all-minutes-$level.txt").apply{parentFile.mkdirs();writeText("")}
  for(mode in listOf("body","db","gym")) for(key in listOf("upper","core","lower")) for(minutes in 10..60){
   val group=checkNotNull(CategoryMapper.normalize(key))
   val p=obj("age" to 28,"name" to "Perfil prueba","equipment" to mode,
    "bodyAvailable" to true,"dumbbellsAvailable" to (mode=="db"),"dumbbellWeightsKg" to arr(listOf(2.5,5.0)),
    "gymEquipment23" to arr(if(mode=="gym")equipment else emptyList<String>()),
    "materials46" to arr(if(mode=="gym")equipment else listOf("mat","wall","chair")),
    "restSeconds" to 60,"experience" to listOf("beginner","intermediate","advanced")[level],
    "difficulty" to listOf("basic","intermediate","advanced")[level],"intensityPreference" to "moderada",
    "trainingScale" to 1.0,"hunterXpRankIndex" to listOf(0,2,4)[level],"goalGroup" to "build",
    "goal" to "strength","finalTarget" to "strength","profileObjective" to "strength",
    "trainingMode" to "routines","minutes" to minutes,"automaticRoutineCount" to true,"routineExerciseCount" to 10,
    "weeklyCategories" to arr(List(7){group.ordinal}),"optionalFiltersEnabled" to false,"health" to obj("pain" to "none"),
    "restrictions" to JSONObject())
   val before=p.toString()
   val started=System.nanoTime()
   val trace=mutableListOf<String>()
   val label="$mode/$key/$minutes/level=$level"
   val result=runCatching{planner.generateRoutineOptions(if(mode=="gym")"gym" else "offline",key,level,minutes,"default",p,JSONObject(),date,
       automaticStrengthCount=true,timedSearchTrace={if(trace.size<80)trace+=it},
       checkpoint={check(System.nanoTime()-started < 60_000_000_000L){"60s timeout"}})}
   val rows=result.getOrDefault(emptyList())
   val measured=rows.map{row->
    val ids=row.a("items").objects().map{it.s("id")}
    val actual=planner.steps(row,p).sumOf{it.i("seconds")}
    val checkpoints=mapOf(10 to 480,15 to 780,20 to 1080,30 to 1620,45 to 2580,60 to 3300)
    val points=checkpoints.keys.sorted()
    val lo=points.last{it<=minutes}; val hi=points.first{it>=minutes}
    val minimum=if(lo==hi)checkpoints.getValue(lo) else checkpoints.getValue(lo)+(checkpoints.getValue(hi)-checkpoints.getValue(lo))*(minutes-lo)/(hi-lo)
    val expected=minimum..minutes*60
    assertTrue("$label: count",ids.size in 1..10 && ids.distinct().size==ids.size)
    assertTrue("$label: category",ids.all{catalog.classification(it)?.category==group})
    assertEquals("$label actual guide",actual,row.i("coordinatedSeconds"))
    if(actual !in expected)missing += "$label short $actual"
    val guide=planner.steps(row,p)
    assertTrue("$label guide contains only real active movements",guide.filter{it.s("kind")!="rest"}.all{
      val ex=catalog.byId[it.s("id")]; ex!=null && Rules(catalog).compatible(ex,p)
    })
    assertEquals("$label requested time",minutes,row.i("availableMinutes"))
    if(row.b("longRoutineBalanced")){
      assertFalse(row.b("coordinatedTimeLimitedByDose"))
      assertTrue(row.a(LongRoutineCompletion.BEFORE).length()+row.a(LongRoutineCompletion.AFTER).length()>0)
      val original=row.copyJson().apply{remove(LongRoutineCompletion.BEFORE);remove(LongRoutineCompletion.AFTER);remove("longRoutineBalanced")}
      val originalGuide=planner.steps(original,p)
      assertEquals(originalGuide.filter{it.s("kind")=="exercise"}.map{it.toString()},guide.filter{it.s("kind")=="exercise"}.map{it.toString()})
      assertEquals(actual,planner.steps(JSONObject(row.toString()),p).sumOf{it.i("seconds")})
      // Editing the profile must never keep a stale extra block on a minor or symptomatic profile.
      for(blocked in listOf(p.copyJson().put("age",17),p.copyJson().put("health",obj("pain" to "strong")))){
        val extras=LongRoutineCompletion.extras(planner,row,blocked){ex->Rules(catalog).compatible(ex,blocked)}
        assertTrue(extras.first.isEmpty()&&extras.second.isEmpty())
      }
      assertNull(LongRoutineCompletion.complete(planner,original,p,minutes,if(mode=="gym")"gym" else "offline",group,level,date,Adaptation.RECOVER_ONE,emptyMap(),false))
    }
    if(mode=="gym"){
      assertTrue("$label gym movement",ids.any{catalog.byId.getValue(it).gym})
      if(ids.any{!catalog.byId.getValue(it).gym})assertTrue(row.b("longRoutineGymMixed"))
    }
    "$actual s/${ids.size} exercises"
   }
   if(rows.isEmpty())missing += "$label NONE ${result.exceptionOrNull()?.message.orEmpty()}"
   val line="LONG_ROUTINE $label | ${measured.joinToString().ifBlank{"NONE"}} | ${(System.nanoTime()-started)/1_000_000} ms | ${result.exceptionOrNull()?.message.orEmpty()} | ${trace.joinToString()}"
   println(line);report.appendText(line+"\n")
   assertEquals(before,p.toString())
  }
  assertTrue(missing.joinToString("\n"),missing.isEmpty())
 }
 @Test fun basic()=checkLevel(0)
 @Test fun intermediate()=checkLevel(1)
 @Test fun advanced()=checkLevel(2)
}
