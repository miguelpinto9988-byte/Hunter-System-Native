package com.huntersystem.app

import android.content.Context
import android.content.ContextWrapper
import androidx.test.core.app.ApplicationProvider
import com.huntersystem.app.planning.*
import org.json.JSONObject
import org.junit.Assert.*
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import java.io.File
import java.time.LocalDate
import java.util.UUID

/** Exercise the production session adaptation and planner for independent profile/request levels.
 * A single proposal is enough to prove availability; never sets the production UI's proposal limit. */
@RunWith(RobolectricTestRunner::class)
@Config(sdk=[35])
class FreshProfileAllGroupGeneratorMatrixTest {
    private val levels=listOf("basic","intermediate","advanced")
    private val groups=listOf("upper","lower","core")
    private val date=LocalDate.of(2026,12,29)
    private val gymInventory=listOf("cable","machine","bench","barbell","smith","bike","rower","elliptical","airbike","skierg")
    private fun profile()=obj(
        "name" to "Fresh matrix QA","age" to 28,"difficulty" to "basic",
        "equipment" to "body","bodyAvailable" to true,"dumbbellsAvailable" to false,
        "gymEquipment23" to arr(emptyList<String>()),"materials46" to arr(emptyList<String>()),
        "capabilities46" to arr(emptyList<String>()),"dumbbellWeightsKg" to arr(emptyList<Double>()),
        "goal" to "general","profileObjective" to "general","goalGroup" to "habit",
        "intensityPreference" to "baja","trainingScale" to 1.0,"optionalFiltersEnabled" to true,
        "limits" to false,"restrictions" to obj(),"health" to obj(),"injuries" to arr(emptyList<String>()),
        "weeklyCategories" to arr(List(7){5}),"trainingMode" to "challenges",
        "minutes" to 30,"restSeconds" to 60,"dailyMissions" to 3,"routineExerciseCount" to 3,
        "animate" to false
    )

    private fun withEditedLevels(initial:JSONObject=profile(),action:(NativeStore,String)->Unit){
        val ctx=ApplicationProvider.getApplicationContext<Context>()
        val folder=File(ctx.cacheDir,"all-groups-"+UUID.randomUUID()).apply{mkdirs()}
        try {
            val s=NativeStore(object:ContextWrapper(ctx){override fun getFilesDir()=folder})
            s.saveProfile(initial)
            for(level in levels) {
                if(s.profile!!.s("difficulty")!=level)s.saveProfile(s.profile!!.copyJson().put("difficulty",level))
                assertEquals(level,s.profile!!.s("difficulty"))
                action(s,level)
            }
        } finally {folder.deleteRecursively()}
    }

    @Test(timeout=420000)
    fun libraryAllStrengthGroupsAcrossIndependentRequestedLevels(){
        strengthMatrix("offline")
    }

    @Test(timeout=420000)
    fun gymAllStrengthGroupsAcrossIndependentRequestedLevels(){
        strengthMatrix("gym")
    }

    @Test(timeout=420000)
    fun explicitHomeOrDumbbellGearOverridesSavedGymInventory(){
        val errors=mutableListOf<String>()
        val savedGym=profile().put("equipment","gym").put("bodyAvailable",false)
            .put("gymEquipment23",arr(listOf("bench"))).put("materials46",arr(listOf("bench")))
        withEditedLevels(savedGym) { s,profileLevel ->
            assertEquals("gym",s.profile!!.s("equipment"))
            for(gear in listOf("body","db"))for(group in groups){
                val label="saved-gym/$profileLevel->$gear/$group/30"
                try {
                    val p=sessionRoutineProfile(s.adjusted(),"offline",gear,
                        dumbbellWeights=if(gear=="db")listOf(2.5,5.0) else emptyList())
                    assertTrue(label,p.a("gymEquipment23").strings().isEmpty())
                    checkCase(s,p,"offline",group,levels.indexOf(profileLevel),30,label,expectAvailable=true)
                } catch(e:AssertionError){errors+="$label: ${e.message}"}
            }
        }
        assertTrue(errors.joinToString("\n"),errors.isEmpty())
    }

    private fun strengthMatrix(mode:String){
        val errors=mutableListOf<String>()
        withEditedLevels { s,profileLevel ->
            for ((requestIndex,requestedLevel) in levels.withIndex()) for(group in groups){
                val label="$mode/$profileLevel->$requestedLevel/$group/30"
                try {
                    val p=sessionRoutineProfile(s.adjusted(),mode,if(mode=="gym")"gym" else "body",
                        gymEquipment=if(mode=="gym")gymInventory else emptyList())
                    checkCase(s,p,mode,group,requestIndex,30,label,expectAvailable=true)
                } catch(e:AssertionError){errors+="$label: ${e.message}"}
            }
        }
        assertTrue(errors.joinToString("\n"),errors.isEmpty())
    }

    @Test(timeout=240000)
    fun cardioAndMobilityWhereCatalogueProvidesCompatibleMovements(){
        val errors=mutableListOf<String>()
        withEditedLevels { s,profileLevel ->
            val requestIndex=levels.indexOf(profileLevel)
            for(mode in listOf("offline","gym")) {
                val p=sessionRoutineProfile(s.adjusted(),mode,if(mode=="gym")"gym" else "body",
                    gymEquipment=if(mode=="gym")gymInventory else emptyList())
                for(group in listOf("cardio","mobility")){
                    val label="$mode/$profileLevel/$group/15"
                    try {
                        // Gym mobility is allowed only when actual bodyweight mobility is available.
                        checkCase(s,p,mode,group,requestIndex,15,label,expectAvailable=true)
                        if(mode=="gym" && group=="mobility"){
                            val withoutBody=p.copyJson().put("bodyAvailable",false)
                            val gymMobilityPresent=s.catalog.automaticExercises.any{
                                it.gym && s.catalog.classification(it.id)?.category==Category.MOBILITY
                            }
                            if(!gymMobilityPresent)checkCase(s,withoutBody,mode,group,requestIndex,15,
                                "$label/no-body",expectAvailable=false)
                        }
                    } catch(e:AssertionError){errors+="$label: ${e.message}"}
                }
            }
        }
        assertTrue(errors.joinToString("\n"),errors.isEmpty())
    }

    private fun checkCase(s:NativeStore,p:JSONObject,mode:String,group:String,requestLevel:Int,
        minutes:Int,label:String,expectAvailable:Boolean){
        val before=s.profile!!.toString()
        val beforeSession=p.toString()
        val cat=checkNotNull(CategoryMapper.normalize(group))
        val history=TrainingHistory(efforts=MonarchProgressRepository(s).efforts(),
            interruptions=MonarchProgressRepository(s).interruptions())
        val started=System.nanoTime()
        val strength=cat in listOf(Category.UPPER,Category.CENTRAL,Category.LOWER)
        // UI's timed batch tries multiple permitted counts, so try a short candidate first,
        // then additional canonical counts if needed. Each individual search only needs one answer.
        val counts=if(strength)listOf(3,2,1)+AutomaticTimedCount.order(minutes,
            CategoryEffortPolicy.decide(history.efforts,date,cat,history.interruptions)) else listOf<Int?>(null)
        var offers=emptyList<JSONObject>()
        for(count in counts.distinct()){
            offers=s.planner.generateRoutineOptions(mode,group,requestLevel,minutes,"all-groups",
                p,s.logs.copyJson(),date,onlyBody=mode=="offline" && p.s("equipment")=="body",
                history=history,automaticStrengthCount=strength,requestedCount=count,
                allowTimedShortfall=strength,proposalLimit=1,
                checkpoint={if(System.nanoTime()-started>40_000_000_000L)throw AssertionError("$label exceeded bounded search")})
            if(offers.isNotEmpty())break
        }
        println("FRESH_ALL_GROUPS $label candidates=${offers.size} elapsedMs=${(System.nanoTime()-started)/1_000_000}")
        assertEquals(label,before,s.profile!!.toString())
        assertEquals(label,beforeSession,p.toString())
        assertEquals(label,0,s.logs.length())
        if(!expectAvailable){
            assertTrue("$label must not invent unavailable equipment exercises",offers.isEmpty())
            return
        }
        assertTrue("$label has no compatible proposals",offers.isNotEmpty())
        for(row in offers){
            val ids=row.a("items").objects().map{it.s("id")}
            assertTrue(label,ids.size in 1..10 && ids.distinct().size==ids.size)
            val families=ids.map{routineCatalogFamily(s.catalog,it)}
            assertEquals("$label repeats a tempo family",families.size,families.toSet().size)
            assertTrue(label,ids.all{s.catalog.classification(it)?.category==cat})
            assertTrue(label,ids.all{ id->
                val e=s.catalog.byId.getValue(id)
                s.rules.gate(p).ok && s.rules.optionalRoutineReasons(e,p).isEmpty() &&
                    s.rules.materialReasons(e,p,2).filterNot{it.startsWith("Nivel superior")||
                        it.startsWith("Nivel de planificación superior")}.isEmpty()
            })
            val seconds=s.planner.steps(row,p).sumOf{it.i("seconds")}
            assertTrue("$label duration=$seconds",seconds in 1..minutes*60)
            if(mode=="gym" && cat==Category.MOBILITY)assertTrue(label,ids.all{
                val exercise=s.catalog.byId.getValue(it)
                p.b("bodyAvailable") && !exercise.gym && exercise.equipment=="body" &&
                    exercise.equipmentKeys.all{key->key=="space"}
            })
            else if(mode=="gym")assertTrue(label,ids.all{s.catalog.byId.getValue(it).gym})
            else if(p.s("equipment")=="body")assertTrue(label,ids.all{
                s.catalog.byId.getValue(it).equipmentKeys.all{key->key=="space"}
            })
        }
    }
}
