package com.huntersystem.app

import com.huntersystem.app.planning.*
import org.json.JSONObject
import java.io.File
import java.time.LocalDate
import org.junit.Assert.*
import org.junit.Test

/** Availability audit, separate from exhaustive full-duration/dose tests.
 * Uses the actual planner, explicit session inventory, and a single measured
 * proposal to establish availability without running the UI's entire batch
 * thousands of times. No production proposal limit is changed. */
internal class ExpandedGearAudit {
    private val catalog=Catalog(loader={File("src/main/assets",it).readText()},
        binaryLoader={File("src/main/assets",it).takeIf(File::isFile)?.inputStream()})
    private val rules=Rules(catalog)
    private val planner=Planner(catalog,rules)
    private val day=LocalDate.of(2026,12,29)
    private val levels=listOf("basic","intermediate","advanced")
    private val experiences=listOf("beginner","intermediate","advanced")
    private val groups=listOf("upper","lower","core","cardio","mobility")
    private val cardio=listOf("bike","rower","elliptical","airbike","skierg")
    private val strengthGear=listOf("cable","machine","bench","barbell","smith")
    private val singleKeys=gymOptions.map{it.first}.filter{it!="cardio"}
    private val times=RoutineDurationPolicy.presets+listOf(37,53)
    data class Gear(val label:String,val mode:String,val keys:List<String>,val weights:List<Double> = emptyList())
    private val library=listOf(Gear("sin-equipo","offline",emptyList()),Gear("mancuernas","offline",emptyList(),listOf(2.5,5.0)))
    private val gymSingles=singleKeys.map{Gear(it,"gym",listOf(it))}+
        listOf(Gear("cardio-todas","gym",cardio+listOf("cardio")),
            Gear("mancuernas-gym","gym",emptyList(),listOf(2.5,5.0)))
    private val gymGroups=listOf(Gear("básico-gym","gym",strengthGear),
        Gear("especializado","gym",listOf("smith","cable","rower")),
        Gear("completo","gym",strengthGear+cardio+listOf("cardio"),listOf(2.5,5.0)))
    private val pairGears=singleKeys.flatMapIndexed{index,a->singleKeys.drop(index+1).map{b->Gear("$a+$b","gym",listOf(a,b))}}
    private val errors=mutableListOf<String>()
    private var checked=0; private var available=0; private var absent=0
    private var msTotal=0L; private var maxMs=0L
    private fun verify(label:String,body:()->Unit){
        checked++;val start=System.nanoTime()
        try{body()}catch(e:AssertionError){errors+=label+": "+e.message}
        catch(e:Exception){errors+=label+": "+e.javaClass.simpleName+" "+e.message}
        finally {val ms=(System.nanoTime()-start)/1_000_000;msTotal+=ms;maxMs=maxOf(maxMs,ms)}
    }
    private fun finish(name:String){
        println("EXPANDED_MATRIX $name cases=$checked generated=$available genuinelyUnavailable=$absent elapsedMs=$msTotal maxCaseMs=$maxMs errors="+errors.size)
        assertTrue(errors.take(100).joinToString("\n"),errors.isEmpty())
    }
    private fun profile(level:Int,group:Category,minutes:Int,mode:String)=obj(
        "age" to 28,"name" to "Expanded synthetic QA","weight" to 72,
        "difficulty" to levels[level],"experience" to experiences[level],
        "equipment" to "body","bodyAvailable" to true,"dumbbellsAvailable" to false,
        "gymEquipment23" to arr(emptyList<String>()),"materials46" to arr(emptyList<String>()),
        "dumbbellWeightsKg" to arr(emptyList<Double>()),"capabilities46" to arr(emptyList<String>()),
        "goal" to "general","goalGroup" to "habit","profileObjective" to "general",
        "intensityPreference" to if(level==0)"baja" else "moderada",
        "hunterXpRankIndex" to 0,"trainingScale" to 1.0,"health" to obj("pain" to "none"),
        "restrictions" to obj(),"injuries" to arr(emptyList<String>()),"optionalFiltersEnabled" to true,
        "weeklyCategories" to arr(List(7){group.ordinal}),"trainingMode" to mode,
        "minutes" to minutes,"restSeconds" to 60,"dailyMissions" to 3,
        "routineExerciseCount" to 5,"automaticRoutineCount" to true)
    private fun session(base:JSONObject,gear:Gear)=sessionRoutineProfile(base,gear.mode,
        if(gear.mode=="gym")"gym" else if(gear.weights.isEmpty())"body" else "db",
        gymEquipment=gear.keys,dumbbellWeights=gear.weights)
    private fun inspectPool(p:JSONObject,cat:Category,level:Int,gear:Gear,impact:Boolean):List<ActivityMetadata>{
        val native=checkNotNull(MonarchProfileAdapter.from(p,day))
        val rows=planner.planningSource(p).compatible(native,cat,RoutineLevel.values()[level].maxTechnical)
            .filter{r->val e=catalog.byId.getValue(r.id)
                rules.compatible(e,p,level)&&(!impact||!e.impact&&!e.power)}
        if(gear.mode=="offline")return rows.filter{r->val e=catalog.byId.getValue(r.id)
            !e.gym&&(gear.weights.isNotEmpty()||r.equipment.all{it=="space"})}
        val selected=rows.filter{r->val e=catalog.byId.getValue(r.id)
            e.gym || e.equipment=="db"&&gear.weights.isNotEmpty() ||
            e.equipment=="body"&&p.b("bodyAvailable",true)&&
            ("bench" in r.equipment&&"bench" in gear.keys||cat==Category.MOBILITY)}
        return selected.ifEmpty{if(p.b("bodyAvailable",true))rows.filter{r->val e=catalog.byId.getValue(r.id)
            !e.gym&&e.equipment=="body"&&r.equipment.all{it=="space"}}else emptyList()}
    }
    private fun optional(level:Int,group:String,minutes:Int,gear:Gear,impact:Boolean=false,body:Boolean=true){
        val label=gear.mode+"/"+gear.label+"/"+levels[level]+"/"+group+"/"+minutes+"/noImpact="+impact+"/body="+body
        verify(label){
            val cat=checkNotNull(CategoryMapper.normalize(group))
            val base=profile(level,cat,minutes,"routines").put("bodyAvailable",body)
            val before=base.toString()
            val p=session(base,gear)
            val saved=p.toString()
            val pool=inspectPool(p,cat,level,gear,impact)
            val strength=cat in listOf(Category.UPPER,Category.CENTRAL,Category.LOWER)
            val start=System.nanoTime()
            val offers=planner.generateRoutineOptions(gear.mode,group,level,minutes,"expanded-audit",
                p,JSONObject(),day,avoidImpact=impact,onlyBody=gear.mode=="offline"&&gear.weights.isEmpty(),
                requestedCount=1,automaticStrengthCount=strength,allowTimedShortfall=true,proposalLimit=1,
                checkpoint={check(System.nanoTime()-start<20_000_000_000L){"búsqueda mayor a 20s"}})
            assertEquals(label,before,base.toString());assertEquals(label,saved,p.toString())
            if(offers.isEmpty()){
                assertTrue("Ejercicios elegibles pero sin rutina: "+pool.map{it.id},pool.isEmpty())
                absent++;return@verify
            }
            assertTrue("rutina ofrecida sin fuente compatible",pool.isNotEmpty())
            val row=offers.first()
            val ids=row.a("items").objects().map{it.s("id")}
            assertTrue(ids.isNotEmpty()&&ids.size<=10&&ids.distinct().size==ids.size)
            assertTrue(ids.all{ id->
                val e=catalog.byId.getValue(id)
                catalog.classification(id)?.category==cat&&rules.optionalRoutineReasons(e,p).isEmpty()&&
                    rules.materialReasons(e,p,level).isEmpty()&&(!impact||!e.impact&&!e.power)
            })
            val seconds=planner.steps(row,p).sumOf{it.i("seconds")}
            assertEquals(seconds,row.i("coordinatedSeconds"))
            assertTrue("duration $seconds",seconds in 1..minutes*60)
            assertEquals(minutes,row.i("availableMinutes"))
            if(gear.mode=="gym"&&ids.all{!catalog.byId.getValue(it).gym&&catalog.byId.getValue(it).equipmentKeys.all{key->key=="space"}})
                assertTrue("Bodyweight alternative must be explicit",row.b("bodyweightFallback")&&p.b("bodyAvailable",true))
            if(gear.label=="bench"&&group=="upper"&&level==2&&minutes==30&&body&&!impact)
                assertTrue("Banco disponible debe producir un ejercicio de banco",ids.any{"bench" in catalog.byId.getValue(it).equipmentKeys})
            available++
        }
    }
    fun library(level:Int){
        // All integer durations accepted by the Custom control, both explicit equipment choices.
        for(gear in library)for(group in groups)for(min in RoutineDurationPolicy.supported)
            optional(level,group,min,gear)
        for(gear in library)for(group in groups)optional(level,group,30,gear,impact=true)
        finish("library-"+levels[level])
    }
    fun gym(level:Int){
        // Each single selector and the real grouped selectors at every preset plus two custom durations.
        for(gear in gymSingles+gymGroups)for(group in groups)for(min in times)optional(level,group,min,gear)
        // All distinct physical pairs at a representative time, plus every supported minute on the full setup.
        for(gear in pairGears)for(group in groups)optional(level,group,30,gear)
        for(min in RoutineDurationPolicy.supported.filterNot{it in times})for(group in groups)
            optional(level,group,min,gymGroups.last())
        for(gear in gymSingles)for(group in groups)optional(level,group,30,gear,impact=true)
        for(gear in gymSingles)optional(level,"upper",30,gear,body=false)
        finish("gym-"+levels[level])
    }
    private fun main(level:Int,group:String,minutes:Int,gear:Gear,mode:String){
        verify("perfil/"+mode+"/"+gear.label+"/"+levels[level]+"/"+group+"/"+minutes){
            val cat=checkNotNull(CategoryMapper.normalize(group))
            val p=session(profile(level,cat,minutes,mode),gear)
            val original=p.toString()
            val native=checkNotNull(MonarchProfileAdapter.from(p,day))
            val candidates=planner.planningSource(p).compatible(native,cat,RoutineLevel.values()[level].maxTechnical)
                .filter{rules.compatible(catalog.byId.getValue(it.id),p,level)}
            val kind=when(cat){Category.CARDIO->"cardio";Category.MOBILITY->"recovery";else->"strength"}
            val row=planner.choose(p,kind,"profile-expanded-audit",date=day.toString(),trainingProfile=native)
            assertEquals(original,p.toString())
            val items=row.a("items").objects().filterNot{it.b("cardioExtra")}
            if(items.isEmpty()){
                assertTrue("Perfil no genera pese a ejercicios elegibles: "+candidates.map{it.id}+" / "+row.s("blocked"),candidates.isEmpty())
                assertTrue("Bloqueo sin explicación",row.s("blocked").isNotBlank()||row.s("blocked381").isNotBlank()||row.s("planningNote").isNotBlank())
                absent++;return@verify
            }
            val ids=items.map{it.s("id")}
            assertTrue(ids.size in 1..10&&ids.distinct().size==ids.size)
            assertTrue(ids.all{catalog.classification(it)?.category==cat})
            assertTrue(items.all{rules.compatibleWithMission(catalog.byId.getValue(it.s("id")),p,it)})
            if(mode=="routines"){
                val seconds=planner.steps(row,p).sumOf{it.i("seconds")}
                assertTrue("duration $seconds",seconds in 1..minutes*60)
            }
            available++
        }
    }
    fun primary(level:Int){
        for(gear in library+gymSingles+gymGroups)for(group in groups){
            main(level,group,30,gear,"challenges")
            for(min in times)main(level,group,min,gear,"routines")
        }
        for(gear in pairGears)for(group in groups)main(level,group,30,gear,"routines")
        for(min in RoutineDurationPolicy.supported.filterNot{it in times})for(group in groups)
            main(level,group,min,gymGroups.last(),"routines")
        finish("profile-"+levels[level])
    }
}
class HunterExpandedLibraryMatrixTest {
    @Test(timeout=3600000) fun level0()=ExpandedGearAudit().library(0)
    @Test(timeout=3600000) fun level1()=ExpandedGearAudit().library(1)
    @Test(timeout=3600000) fun level2()=ExpandedGearAudit().library(2)
}
class HunterExpandedGymMatrixTest {
    @Test(timeout=3600000) fun level0()=ExpandedGearAudit().gym(0)
    @Test(timeout=3600000) fun level1()=ExpandedGearAudit().gym(1)
    @Test(timeout=3600000) fun level2()=ExpandedGearAudit().gym(2)
}
class HunterExpandedProfileMatrixTest {
    @Test(timeout=3600000) fun level0()=ExpandedGearAudit().primary(0)
    @Test(timeout=3600000) fun level1()=ExpandedGearAudit().primary(1)
    @Test(timeout=3600000) fun level2()=ExpandedGearAudit().primary(2)
}
