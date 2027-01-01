package com.huntersystem.app

import com.huntersystem.app.planning.Category
import java.io.File
import java.time.LocalDate
import org.json.JSONObject
import org.junit.Assert.*
import org.junit.Test

/** Real catalogue and the same generator entry as the offline/gym screens.
 * Independent windows measure the actual rendered guide, not its label.
 */
class RoutineTimeMatrixTest {
    private val catalog = Catalog(loader = { File("src/main/assets", it).readText() },
        binaryLoader = { File("src/main/assets",it).takeIf(File::isFile)?.inputStream() })
    private val planner = Planner(catalog, Rules(catalog))
    private val day = LocalDate.of(2026, 12, 20)
    private val windows = mapOf(30 to 1620..1800, 45 to 2580..2700, 60 to 3300..3600)
    private val categories = mapOf("upper" to Category.UPPER, "core" to Category.CENTRAL, "lower" to Category.LOWER)
    private val equipment = catalog.automaticExercises.filter { it.gym }
        .flatMap { it.gymRequirements + it.equipmentKeys }.distinct()

    private fun compatibleMode(id:String,plan:JSONObject,p:JSONObject,mode:String):Boolean {
        val exercise=catalog.byId.getValue(id)
        if(mode!="gym" || exercise.gym)return true
        if(exercise.equipmentKeys.isNotEmpty() &&
            exercise.equipmentKeys.all{it in p.a("gymEquipment23").strings()})return true
        return plan.b("bodyweightFallback") && p.b("bodyAvailable") &&
            exercise.equipment=="body" && exercise.equipmentKeys.all{it=="space"}
    }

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

    private fun checkCell(mode:String, key:String, minutes:Int, pace:Map<String,Double> = emptyMap()) {
        val group=categories.getValue(key)
        val p=settings(mode,group,minutes)
        val before=p.toString()
        val logs=JSONObject()
        val label="$mode/$key/$minutes"+if(pace.isEmpty())"" else "/ritmo-aprendido"
        val start=System.nanoTime()
        val trace=mutableListOf<String>()
        val offers=planner.generateRoutineOptions(mode,key,2,minutes,"default",p,logs,day,
            learnedPace=pace,automaticStrengthCount=true,timedSearchTrace={trace+=it},
            checkpoint={check(System.nanoTime()-start < 60_000_000_000L){"$label excedió el límite real de 60 segundos"}})
        assertTrue("$label: no hay propuesta; trace=$trace", offers.isNotEmpty())
        val measured=offers.map { plan ->
            val rows=plan.a("items").objects().filterNot{it.b("cardioExtra")}
            val ids=rows.map{it.s("id")}
            assertTrue("$label: cantidad",ids.size in 1..10)
            assertEquals("$label: ID repetido",ids.size,ids.toSet().size)
            assertTrue("$label: grupo",ids.all{catalog.classification(it)?.category==group})
            val families=ids.map{routineCatalogFamily(catalog,it)}
            assertEquals("$label: tempo duplicado dentro de la familia",families.size,families.toSet().size)
            assertTrue("$label: modo",ids.all{compatibleMode(it,plan,p,mode)})
            val guide=planner.steps(plan,p)
            val seconds=guide.sumOf{it.i("seconds")}
            assertTrue("$label: $seconds s", seconds in windows.getValue(minutes))
            assertEquals("$label: reloj",seconds,plan.i("coordinatedSeconds"))
            assertTrue("$label: falta demostración en guía",ids.all{id->guide.any{it.s("kind")=="exercise"&&it.s("id")==id}})
            "$seconds s / ${ids.size} ejercicios"
        }
        assertEquals(before,p.toString())
        assertEquals(0,logs.length())
        println("HUNTER_ROUTINE_10 $label: ${measured.joinToString(", ")} | ${(System.nanoTime()-start)/1_000_000} ms | $trace")
    }

    @Test fun offlineUpper() { for(minutes in windows.keys)checkCell("offline","upper",minutes) }
    @Test fun offlineCentral() { for(minutes in windows.keys)checkCell("offline","core",minutes) }
    @Test fun offlineLower() { for(minutes in windows.keys)checkCell("offline","lower",minutes) }
    @Test fun gymUpper() { for(minutes in windows.keys)checkCell("gym","upper",minutes) }
    @Test fun gymCentral() { for(minutes in windows.keys)checkCell("gym","core",minutes) }
    @Test fun gymLower() { for(minutes in windows.keys)checkCell("gym","lower",minutes) }
    @Test fun customTimeAndRecentProposalsInBothOptionalGenerators() {
        val minutes=37
        val window=2068..2220
        for(mode in listOf("offline","gym")){
            val p=settings(mode,Category.UPPER,minutes)
            val logs=JSONObject()
            val original=p.toString()
            var recent=emptyList<String>()
            val all=mutableSetOf<String>()
            repeat(3){ index ->
                val start=System.nanoTime()
                val offers=planner.generateRoutineOptions(mode,"upper",2,minutes,"continuous-$index",p,logs,day,
                    automaticStrengthCount=true,recentCombinations=recent,
                    checkpoint={check(System.nanoTime()-start < 60_000_000_000L){"$mode custom time exceeded 60 seconds"}})
                assertTrue("$mode generation $index",offers.isNotEmpty())
                for(plan in offers){
                    val rows=plan.a("items").objects().filterNot{it.b("cardioExtra")}
                    assertTrue(rows.size in 1..10)
                    assertEquals(rows.size,rows.map{it.s("id")}.distinct().size)
                    val families=rows.map{routineCatalogFamily(catalog,it.s("id"))}
                    assertEquals("$mode: familia repetida en la rutina",families.size,families.toSet().size)
                    assertTrue(rows.all{catalog.classification(it.s("id"))?.category==Category.UPPER})
                    assertTrue(rows.all{compatibleMode(it.s("id"),plan,p,mode)})
                    val actual=planner.steps(plan,p).sumOf{it.i("seconds")}
                    assertTrue("$mode guide: $actual",actual in window)
                    assertEquals(actual,plan.i("coordinatedSeconds"))
                }
                val signatures=offers.map(::generatedExerciseSignature)
                all.addAll(signatures)
                recent=com.huntersystem.app.planning.RoutineVariety.record(recent,signatures)
            }
            assertTrue("$mode: no new combinations",all.size>1)
            assertEquals(original,p.toString())
            assertEquals(0,logs.length())
        }
    }
    @Test fun learnedCentral45GuideStillFits() {
        val pace=catalog.automaticExercises.associate{it.id to 1.6}
        checkCell("offline","core",45,pace)
    }
}
