package com.huntersystem.app

import com.huntersystem.app.planning.CategoryMapper
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.withContext
import java.io.File
import java.time.LocalDate
import org.json.JSONObject
import org.junit.Assert.*
import org.junit.Test

class RoutineGeneratorSessionRegressionTest {
    private val catalog=Catalog(loader={ File("src/main/assets",it).readText() },
        binaryLoader={File("src/main/assets",it).takeIf(File::isFile)?.inputStream()})
    private val planner=Planner(catalog,Rules(catalog))
    private val date=LocalDate.of(2026,12,28)

    private fun profile(age:Int,difficulty:String)=obj(
        "age" to age,"weight" to 77,"name" to "Auditoría generación",
        "equipment" to "body","bodyAvailable" to true,"dumbbellsAvailable" to false,
        "materials46" to arr(listOf("space","mat","wall","chair")),
        "gymEquipment23" to arr(emptyList<String>()),
        "difficulty" to difficulty,"experience" to when(difficulty) {
            "basic"->"beginner";"intermediate"->"intermediate";else->"advanced"
        },
        "trainingScale" to 1.0,"hunterXpRankIndex" to 0,"goal" to "strength",
        "finalTarget" to "strength","goalGroup" to "build","profileObjective" to "strength",
        "trainingMode" to "routines","minutes" to 30,"restSeconds" to 60,
        "weeklyCategories" to arr(List(7){5}),"intensityPreference" to "moderada",
        "optionalFiltersEnabled" to false,"health" to obj("pain" to "none"),
        "restrictions" to obj(),"injuries" to arr(emptyList<String>())
    )

    @Test fun actualSessionInventoryAllowsOnlyDeclaredSpaceAndNoOtherBodyweightEquipment() {
        val p=profile(14,"basic")
        val body=sessionRoutineProfile(p,"offline","body")
        assertEquals(listOf("space"),body.a("materials46").strings())
        assertTrue(body.a("gymEquipment23").strings().isEmpty())
        assertFalse(body.b("dumbbellsAvailable"))
        val absent=sessionRoutineProfile(p.copyJson().put("materials46",arr(listOf("mat"))),"offline","body")
        assertTrue(absent.a("materials46").strings().isEmpty())
        val start=System.nanoTime()
        val observed=mutableListOf<JSONObject>()
        val offers=planner.generateRoutineOptions("offline","upper",0,30,"default",body,JSONObject(),date,
            onlyBody=true,automaticStrengthCount=true,requestedCount=5,allowTimedShortfall=true,proposalLimit=1,
            onAcceptedRoutine={observed+=it},
            checkpoint={check(System.nanoTime()-start<35_000_000_000L){"Starter exceeded bounded search"}})
        assertTrue("real candidate",offers.isNotEmpty())
        assertTrue("actual accepted observation",observed.isNotEmpty())
        offers.forEach { validate(it,body,"upper",30) }
        assertEquals(listOf("space","mat","wall","chair"),p.a("materials46").strings())
        // A severe contraindication still blocks even a short starter.
        val blocked=body.copyJson().put("health",obj("pain" to "strong","acute" to true))
        assertTrue(planner.generateRoutineOptions("offline","upper",0,30,"blocked",blocked,JSONObject(),date,
            onlyBody=true,automaticStrengthCount=true,requestedCount=5,allowTimedShortfall=true,proposalLimit=1).isEmpty())
    }

    @Test fun representativeLevelsDurationsAndExplicitEquipmentProduceMeasuredCandidates() {
        data class Case(val group:String,val level:Int,val minutes:Int,val gear:String)
        val cases=listOf(Case("lower",1,20,"db"),Case("core",2,45,"body"),Case("upper",0,15,"gym"))
        for(case in cases) {
            val p=profile(28,listOf("basic","intermediate","advanced")[case.level]).apply{
                put("minutes",case.minutes)
            }
            val before=p.toString()
            val mode=if(case.gear=="gym")"gym" else "offline"
            val session=sessionRoutineProfile(p,mode,case.gear,
                gymEquipment=if(mode=="gym")listOf("cable","machine","bench","barbell","smith")else emptyList(),
                dumbbellWeights=if(case.gear=="db")listOf(3.0,5.0)else emptyList())
            val start=System.nanoTime()
            val offers=planner.generateRoutineOptions(mode,case.group,case.level,case.minutes,"default",
                session,JSONObject(),date,onlyBody=case.gear=="body",automaticStrengthCount=true,
                requestedCount=if(case.minutes<=15)3 else if(case.minutes<=20)4 else 6,
                allowTimedShortfall=true,proposalLimit=1,
                checkpoint={check(System.nanoTime()-start<35_000_000_000L){"Starter timeout: $case"}})
            assertTrue("real candidate $case",offers.isNotEmpty())
            offers.forEach { validate(it,session,case.group,case.minutes) }
            assertEquals(before,p.toString())
        }
    }

    @Test(timeout=100_000)
    fun oneRequestReturnsSeveralRealRoutinesInBothGenerators() = runBlocking {
        data class Case(val mode:String,val age:Int,val level:Int,val minutes:Int,val gear:String)
        val cases=listOf(Case("offline",14,1,30,"body"),Case("gym",28,0,15,"gym"))
        for(case in cases){
            val p=profile(case.age,listOf("basic","intermediate","advanced")[case.level]).apply{
                put("minutes",case.minutes)
                put("capabilities46",arr(emptyList<String>()))
                if(case.mode=="offline"){
                    put("materials46",arr(emptyList<String>()))
                    put("intensityPreference","baja")
                }
            }
            val before=p.toString()
            val inventory=if(case.mode=="gym")listOf("cable","machine","bench","barbell","smith")else emptyList()
            val session=sessionRoutineProfile(p,case.mode,case.gear,gymEquipment=inventory)
            val counts=com.huntersystem.app.planning.AutomaticTimedCount.order(case.minutes,
                com.huntersystem.app.planning.Adaptation.MAINTAIN)
            val batch=collectRoutineBatch(case.minutes,true,false,counts,5,"default",emptyList()){
                    count,seed,recent,shortfall,onAccepted ->
                withContext(Dispatchers.Default){
                    val generationContext=coroutineContext
                    planner.generateRoutineOptions(case.mode,"upper",case.level,case.minutes,seed,session,JSONObject(),date,
                        onlyBody=case.gear=="body",automaticStrengthCount=true,requestedCount=count,
                        recentCombinations=recent,allowTimedShortfall=shortfall,proposalLimit=null,
                        onAcceptedRoutine={onAccepted(stampRoutineSessionEquipment(it,session))},
                        checkpoint={generationContext.ensureActive()})
                        .map{stampRoutineSessionEquipment(it,session)}
                }
            }
            println("REAL_BATCH ${case.mode}: ${batch.offers.size} routines in ${batch.elapsedMillis}ms")
            assertTrue("real batch $case size=${batch.offers.size}",batch.offers.size>=2)
            if(case.mode=="gym")assertTrue("uncapped compatible gym candidates: ${batch.offers.size}",batch.offers.size>6)
            assertEquals(batch.offers.size,batch.offers.map(::generatedExerciseSignature).distinct().size)
            assertTrue("generation time ${batch.elapsedMillis}ms",batch.elapsedMillis<=40_000)
            batch.offers.forEach{row->
                validate(row,session,"upper",case.minutes)
                if(case.mode=="gym") {
                    assertTrue(row.a("items").objects().any{catalog.byId.getValue(it.s("id")).gym})
                    assertEquals(inventory.toSet(),routineExecutionProfile(p,row).a("gymEquipment23").strings().toSet())
                }
            }
            assertEquals(before,p.toString())
        }
    }

    private fun validate(row:JSONObject,session:JSONObject,group:String,budget:Int) {
        val stamped=stampRoutineSessionEquipment(row,session)
        val ids=row.a("items").objects().map{it.s("id")}
        assertTrue(ids.size in 1..10 && ids.distinct().size==ids.size)
        val families=ids.map{routineCatalogFamily(catalog,it)}
        assertEquals("$group contains multiple tempo variants from one family",families.size,families.toSet().size)
        assertTrue(ids.all { catalog.classification(it)?.category==CategoryMapper.normalize(group) })
        val guide=planner.steps(stamped,session)
        assertTrue(guide.isNotEmpty())
        val real=guide.sumOf{it.i("seconds")}
        assertEquals(real,row.i("coordinatedSeconds"))
        assertTrue("Measured duration $real / budget $budget",real in 1..budget*60)
        assertTrue(guide.filter{it.s("kind")!="rest"}.all {
            val ex=catalog.byId[it.s("id")]
            ex!=null && Rules(catalog).compatible(ex,session)
        })
        if(session.s("equipment")=="body") assertTrue(ids.all{
            catalog.byId.getValue(it).equipmentKeys.all{key->key=="space"}
        })
    }
}
