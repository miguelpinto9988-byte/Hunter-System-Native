package com.huntersystem.app

import android.content.Context
import android.content.ContextWrapper
import androidx.test.core.app.ApplicationProvider
import com.huntersystem.app.planning.*
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.withContext
import org.json.JSONObject
import org.junit.Assert.*
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import java.io.File
import java.time.LocalDate
import java.util.UUID

/** Real registration/edition at rank E, minimal declared equipment, low intensity,
 * general goal, enabled empty optional filters, and no assumed training history. */
@RunWith(RobolectricTestRunner::class)
@Config(sdk=[35])
class FreshProfileThreeFlowMatrixTest {
    private val levels=listOf("basic","intermediate","advanced")
    private val groups=listOf("upper","core","lower")
    private val date=LocalDate.of(2026,12,29)
    private val week=listOf(5,0,1,2,5,5,5)
    private fun store():Pair<NativeStore,File>{
        val ctx=ApplicationProvider.getApplicationContext<Context>()
        val folder=File(ctx.cacheDir,"fresh-level-matrix-"+UUID.randomUUID()).apply{mkdirs()}
        return NativeStore(object:ContextWrapper(ctx){override fun getFilesDir()=folder}) to folder
    }

    private fun profile(difficulty:String, weekly:List<Int> = List(7){5})=obj(
        "name" to "Fresh registration QA","age" to 28,"difficulty" to difficulty,
        "equipment" to "body","bodyAvailable" to true,"dumbbellsAvailable" to false,
        "gymEquipment23" to arr(emptyList<String>()),"materials46" to arr(emptyList<String>()),
        "capabilities46" to arr(emptyList<String>()),"dumbbellWeightsKg" to arr(emptyList<Double>()),
        "goal" to "general","profileObjective" to "general","goalGroup" to "habit",
        "intensityPreference" to "baja","trainingScale" to 1.0,
        "optionalFiltersEnabled" to true,"limits" to false,
        "restrictions" to obj(),"health" to obj(),"injuries" to arr(emptyList<String>()),
        "weeklyCategories" to arr(weekly),"trainingMode" to "challenges",
        "minutes" to 30,"restSeconds" to 60,"dailyMissions" to 3,"routineExerciseCount" to 3,
        "animate" to false
    )

    @Test(timeout=240000)
    fun missionsAfterRegistrationAndEachLevelEditGenerateScheduledGroupsAndKeepRest(){
        val (s,folder)=store()
        val errors=mutableListOf<String>()
        try {
            s.saveProfile(profile("basic",week))
            for (difficulty in levels) {
                if(s.profile!!.s("difficulty")!=difficulty)
                    s.saveProfile(s.profile!!.copyJson().put("difficulty",difficulty))
                assertEquals(difficulty,s.profile!!.s("difficulty"))
                assertEquals(week,(0..6).map{s.profile!!.a("weeklyCategories").getInt(it)})
                for((offset,group) in groups.withIndex()){
                    val day=s.makeDay(date.plusDays(offset.toLong()).toString(),reuseTodayPin=false)
                    val main=day.a("items").objects().filterNot{it.b("cardioExtra")}
                    val label="missions/$difficulty/$group"
                    println("FRESH_MATRIX "+label+" "+main.size+" "+day.s("blocked381"))
                    if(main.isEmpty()){errors+=label+": empty "+day.s("blocked381");continue}
                    assertTrue(label,main.size in 1..7)
                    assertEquals(label,main.size,main.map{it.s("id")}.distinct().size)
                    assertTrue(label,main.all{s.catalog.classification(it.s("id"))?.category==CategoryMapper.normalize(group)})
                    val p=s.adjusted()
                    assertTrue(label,main.all{row->s.rules.compatibleWithMission(s.catalog.byId.getValue(row.s("id")),p,row)})
                    assertEquals(label,0,s.logs.length())
                }
                val rest=s.makeDay(date.plusDays(3).toString(),reuseTodayPin=false)
                assertEquals("A planned rest must not be overwritten","rest",rest.s("kind"))
                assertTrue(rest.a("items").objects().isEmpty())
            }
            assertTrue(errors.joinToString("\n"),errors.isEmpty())
        }finally{folder.deleteRecursively()}
    }

    @Test(timeout=300000)
    fun libraryAndGymActualBatchForFreshAndEditedMatchingLevels()=runBlocking {
        val (s,folder)=store()
        val errors=mutableListOf<String>()
        try{
            s.saveProfile(profile("basic"))
            for((idx,difficulty) in levels.withIndex()){
                if(s.profile!!.s("difficulty")!=difficulty)
                    s.saveProfile(s.profile!!.copyJson().put("difficulty",difficulty))
                for(mode in listOf("offline","gym")){
                    val before=s.profile!!.toString()
                    val group="upper"
                    val inventory=if(mode=="gym")listOf("cable","machine","bench","barbell","smith")else emptyList()
                    val session=sessionRoutineProfile(s.adjusted(),mode,if(mode=="gym")"gym" else "body",
                        gymEquipment=inventory)
                    val batch=actualBatch(s,session,mode,group,idx,30)
                    val label="$mode/$difficulty/$group/30"
                    println("FRESH_MATRIX "+label+" "+batch.offers.size+" "+batch.elapsedMillis+"ms timeout="+batch.timedOut)
                    if(batch.offers.isEmpty())errors+=label+": empty"
                    else validate(s,session,batch,mode,group,30)
                    assertEquals(label,before,s.profile!!.toString())
                    assertEquals(label,0,s.logs.length())
                }
            }
            assertTrue(errors.joinToString("\n"),errors.isEmpty())
        }finally{folder.deleteRecursively()}
    }

    @Test(timeout=120000)
    fun reportedBeginnerProfileCanRequestIntermediateCableRoutineWithRealBatch()=runBlocking {
        val (s,folder)=store()
        try {
            s.saveProfile(profile("basic"))
            val before=s.profile!!.toString()
            val p=sessionRoutineProfile(s.adjusted(),"gym","gym",gymEquipment=listOf("cable"))
            val batch=actualBatch(s,p,"gym","lower",1,30)
            println("FRESH_MATRIX gym/basic->intermediate/lower/30/cable "+batch.offers.size+" "+batch.elapsedMillis+"ms timeout="+batch.timedOut)
            assertTrue("Reported healthy profile/cable request was empty",batch.offers.isNotEmpty())
            validate(s,p,batch,"gym","lower",30)
            assertEquals(before,s.profile!!.toString())
            assertEquals(0,s.logs.length())
        }finally{folder.deleteRecursively()}
    }

    private suspend fun actualBatch(s:NativeStore,p:JSONObject,mode:String,group:String,requestLevel:Int,minutes:Int):RoutineBatchResult{
        val history=TrainingHistory(efforts=MonarchProgressRepository(s).efforts(),interruptions=MonarchProgressRepository(s).interruptions())
        val category=checkNotNull(CategoryMapper.normalize(group))
        val allowed=AutomaticTimedCount.order(minutes,CategoryEffortPolicy.decide(history.efforts,date,category,history.interruptions))
        return collectRoutineBatch(minutes,true,false,allowed,p.i("routineExerciseCount",3),"default",emptyList()){
            count,seed,recent,shortfall,onAccepted->
            withContext(Dispatchers.Default){
                val c=coroutineContext
                s.planner.generateRoutineOptions(mode,group,requestLevel,minutes,seed,p,s.logs.copyJson(),date,
                    onlyBody=mode=="offline",history=history,automaticStrengthCount=true,requestedCount=count,
                    recentCombinations=recent,allowTimedShortfall=shortfall,proposalLimit=null,
                    checkpoint={c.ensureActive()},onAcceptedRoutine={onAccepted(stampRoutineSessionEquipment(it,p))})
                    .map{stampRoutineSessionEquipment(it,p)}
            }
        }
    }

    private fun validate(s:NativeStore,p:JSONObject,batch:RoutineBatchResult,mode:String,group:String,minutes:Int){
        assertEquals(batch.offers.size,batch.offers.map(::generatedExerciseSignature).distinct().size)
        for(row in batch.offers){
            val ids=row.a("items").objects().map{it.s("id")}
            assertTrue(ids.size in 1..10 && ids.distinct().size==ids.size)
            val families=ids.map{routineCatalogFamily(s.catalog,it)}
            assertEquals("$mode/$group: tempo duplicado dentro de una familia",families.size,families.toSet().size)
            assertTrue(ids.all{s.catalog.classification(it)?.category==CategoryMapper.normalize(group)})
            assertTrue(ids.all{ id->
                val e=s.catalog.byId.getValue(id)
                s.rules.gate(p).ok && s.rules.optionalRoutineReasons(e,p).isEmpty() &&
                    s.rules.materialReasons(e,p,2).filterNot{it.startsWith("Nivel superior")||it.startsWith("Nivel de planificación superior")}.isEmpty()
            })
            val seconds=s.planner.steps(row,p).sumOf{it.i("seconds")}
            assertTrue("duration $seconds",seconds in 1..minutes*60)
            assertEquals(row.i("coordinatedSeconds"),seconds)
            assertEquals(minutes,row.i("availableMinutes"))
            if(mode=="gym"){
                val gymOrSelectedGear=ids.all{
                    val exercise=s.catalog.byId.getValue(it)
                    exercise.gym || exercise.equipmentKeys.isNotEmpty() &&
                        exercise.equipmentKeys.all{key->key in p.a("gymEquipment23").strings()}
                }
                val explicitBodyFallback=row.b("bodyweightFallback") &&
                    p.b("bodyAvailable") && ids.all{
                        val exercise=s.catalog.byId.getValue(it)
                        !exercise.gym && exercise.equipment=="body" &&
                            exercise.equipmentKeys.all{key->key=="space"}
                    }
                assertTrue("Gym routine must use selected gym equipment or an explicit bodyweight fallback: $ids",
                    gymOrSelectedGear||explicitBodyFallback)
                assertEquals(p.a("gymEquipment23").strings(),routineExecutionProfile(s.adjusted(),row).a("gymEquipment23").strings())
            }else assertTrue(ids.all{s.catalog.byId.getValue(it).equipmentKeys.all{key->key=="space"}})
        }
    }
}
