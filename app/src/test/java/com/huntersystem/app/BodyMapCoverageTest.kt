package com.huntersystem.app
import org.junit.Test
import org.junit.Assert.*
import org.json.JSONObject
import java.io.File
import java.time.LocalDate
import com.huntersystem.app.planning.CategoryMapper

class BodyMapCoverageTest {
 @Test fun representativeZonesAllCategoriesBothModes() {
  fun asset(name:String)=listOf(File("src/main/assets",name),File("app/src/main/assets",name)).first { it.isFile }.readText()
  val c=Catalog(loader=::asset);val rules=Rules(c);val planner=Planner(c,rules)
  val zones=listOf("head_anterior","neck_anterior","chest_anterior","upper_back","middle_back","abdomen_anterior","lumbar_back",
   "pelvis_anterior","sacrum","coccyx","shoulder_left_anterior","upper_arm_left_anterior","elbow_left_anterior","forearm_left_anterior",
   "wrist_left","hip_left","glute_left","thigh_left_anterior","knee_left_anterior","lower_leg_left_anterior","calf_left","ankle_left","foot_left_dorsal")
  val date=LocalDate.of(2026,12,23)
  var cases=0;var generated=0;var full=0
  for(id in zones)for(gym in listOf(false,true))for(category in listOf("upper","core","lower","mobility","cardio")){
   val mode=if(gym)"gym" else "offline"
   val p=obj("age" to 28,"difficulty" to "basic","equipment" to (if(gym)"gym" else "body"),"bodyAvailable" to true,
    "dumbbellsAvailable" to gym,"dumbbellWeightsKg" to arr(listOf(2.5,5.0)),
    "minutes" to 20,"trainingMode" to "routines","automaticRoutineCount" to true,"routineExerciseCount" to 5,
    "profileObjective" to "general","goal" to "general","restSeconds" to 30,"intensityPreference" to "baja",
    "materials46" to arr(listOf("mat","wall","chair")),"gymEquipment23" to arr(if(gym)listOf("bench","machine","cable","barbell","bike","rower","elliptical","cardio","smith") else emptyList()),
    "weeklyCategories" to arr(List(7){CategoryMapper.normalize(category)!!.ordinal}),
    "health" to obj("pain" to "none"),"restrictions" to JSONObject(),BodyMapRestrictions.KEY to arr(listOf(obj("id" to id,"tri" to 123,"xyz" to arr(listOf(.1,.52,.1)),"condition" to "mild","painLevel" to "","recent" to false))))
   val rows=planner.generateRoutineOptions(mode,category,0,20,"default",p,JSONObject(),date=date,automaticStrengthCount=category in listOf("upper","core","lower"))
   val violations=mutableListOf<String>()
   for(r in rows){
    val actual=planner.steps(r,p).sumOf{it.i("seconds")}
    if(actual !in 1..1200 || actual!=r.i("coordinatedSeconds"))violations+="duration"
    val items=r.a("items").objects();if(items.size!=items.map{it.s("id")}.distinct().size||items.size>10)violations+="count"
    for(item in items){
     val ex=c.byId.getValue(item.s("id"))
     if(c.classification(ex.id)?.category!=CategoryMapper.normalize(category)||!rules.compatible(ex,p))violations+=ex.id
    }
    for(step in planner.steps(r,p))if(step.s("id") in c.byId&&!rules.compatible(c.byId.getValue(step.s("id")),p))violations+=step.s("id")
   }
   cases++;if(rows.isNotEmpty())generated++;if(rows.any{it.i("coordinatedSeconds")>=1080})full++
   assertTrue("$id $mode $category: $violations",violations.isEmpty())
  }
  assertEquals(230,cases)
  assertTrue("At least some compatible routines must exist",generated>0)
  println("Body map coverage: "+cases+" cases; "+generated+" generated; "+full+" reached 18–20 minutes; zero incompatible exercises")
 }
}
