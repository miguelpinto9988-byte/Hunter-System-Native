package com.huntersystem.app

import android.content.Context
import android.content.ContextWrapper
import java.io.File
import java.util.UUID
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
class TimedAssignmentMatrixTest {
    private val day = LocalDate.of(2026, 12, 7)
    // Independent acceptance windows, in seconds; don't derive them from production code.
    private val windows = mapOf(10 to 480..600, 15 to 780..900, 20 to 1080..1200,
        30 to 1620..1800, 45 to 2580..2700, 60 to 3300..3600)
    private val counts = mapOf(10 to 1..7, 15 to 1..7, 20 to 1..7, 30 to 1..7, 45 to 5..7, 60 to 6..7)
    private val groups = mapOf("upper" to Category.UPPER, "lower" to Category.LOWER, "core" to Category.CENTRAL)
    private data class Fixture(val level: Int, val rest: Int, val goal: String)
    private val fixtures = listOf(Fixture(0, 60, "strength"),
        Fixture(1, 60, "muscle"), Fixture(2, 90, "strength"))
    private val experience = listOf("beginner", "intermediate", "advanced")
    private val difficulty = listOf("basic", "intermediate", "advanced")

    private fun settings(f: Fixture, gym: Boolean, equipment: List<String>, minutes: Int, count: Int, group: Category) =
        obj("name" to "Perfil de prueba", "age" to 30, "bodyAvailable" to true,
            "dumbbellsAvailable" to !gym, "equipment" to if (gym) "gym" else "db",
            "gymEquipment23" to arr(if (gym) equipment else emptyList<String>()),
            "materials46" to arr(if (gym) equipment else emptyList<String>()),
            "restSeconds" to f.rest, "experience" to experience[f.level],
            "difficulty" to difficulty[f.level], "intensityPreference" to "moderada",
            "trainingScale" to 1.0, "hunterXpRankIndex" to listOf(0, 2, 4)[f.level],
            "goalGroup" to "build", "goal" to f.goal, "finalTarget" to f.goal,
            "profileObjective" to f.goal, "trainingMode" to "routines",
            "minutes" to minutes, "routineExerciseCount" to count,
            "weeklyCategories" to arr(List(7) { group.ordinal }))

    private fun validate(planner: Planner, p: JSONObject, plan: JSONObject,
                         seconds: IntRange, count: Int, group: Category, context: String): Int {
        val rows = plan.a("items").objects().filterNot { it.b("cardioExtra") }
        assertEquals(context, count, rows.size)
        assertEquals(context,count,rows.map { it.s("id") }.toSet().size)
        assertTrue(context, rows.all { planner.catalog.classification(it.s("id"))?.category == group })
        val guide = planner.steps(plan, p)
        val measuredPlan = guide.sumOf { it.i("seconds") }
        assertTrue("$context: guía=$measuredPlan, permitido=$seconds, IDs=${rows.map{it.s("id")}}, long=${plan.b("longRoutineBalanced")}", measuredPlan in seconds)
        assertEquals(context, measuredPlan, plan.i("coordinatedSeconds"))
        val mobility = guide.filter { it.s("kind")=="mobility" }
        assertEquals(context,mobility.size,mobility.map{it.s("id")}.distinct().size)
        assertTrue(context,mobility.all {
            it.i("seconds") in 10..15&&TimedRoutineComplements.matches(group,planner.catalog.byId.getValue(it.s("id")))&&
                rows.none{ row -> row.s("id")==it.s("id") }
        })
        val work = guide.filter { it.s("kind") == "exercise" }
        assertTrue(context, work.isNotEmpty())
        assertTrue(context, rows.all { row -> work.any { it.s("id") == row.s("id") } })
        return measuredPlan
    }

    private fun currentAutomaticAudit(flow:String, key:String) {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val auditStore = NativeStore(context)
        val planner = auditStore.planner
        val material = planner.catalog.automaticExercises.filter { it.gym }
            .flatMap { it.gymRequirements + it.equipmentKeys }.distinct()
        val group = groups.getValue(key)
        val errors = mutableListOf<String>()
        fun checkCase(f:Fixture, minutes:Int, variation:String, rounds:Boolean, onlyBody:Boolean, noImpact:Boolean): Set<String> {
            val p = settings(f,flow=="gym",material,minutes,1,group)
                .put("automaticRoutineCount",true)
                .put("blockMode22",if(rounds)"rounds" else "exercise")
            if(flow=="perfil")p.put("weekPlan",arr(List(7){"train"})).put("weekFocus",arr(List(7){key}))
            if(onlyBody) p.put("equipment","body").put("dumbbellsAvailable",false)
            if(noImpact && flow=="perfil") p.put("restrictions",obj("noImpact" to true))
            val before=p.toString()
            val history=JSONObject()
            val starting=System.nanoTime()
            val out=if(flow=="perfil") {
                val targetRank=listOf(0,2,4)[f.level]
                val xp=(0..100000 step 10).first { RankXp.rankIndex(it)==targetRank }
                auditStore.state.put("profile", p.copyJson())
                auditStore.state.put("hunterXpV1",obj("baseline" to xp,"awards" to obj()))
                val date=day.plusDays(when(variation){"generation-1"->7L;"generation-2"->14L;else->0L})
                val proposal=auditStore.makeDay(date.toString(),reuseTodayPin=false)
                assertEquals("El motor de Perfil respeta el grupo elegido",group.code,proposal.s("progressCategory"))
                assertTrue("La vista previa no registra actividad",auditStore.logs.length()==0)
                if(proposal.a("items").length()==0) {
                    assertTrue("Perfil debe explicar una fecha sin rutina",proposal.s("blocked381").isNotBlank())
                    emptyList()
                } else listOf(proposal)
            } else planner.generateRoutineOptions(flow,key,f.level,minutes,variation,p,history,day,
                avoidImpact=noImpact,onlyBody=onlyBody,automaticStrengthCount=true)
            val duration=(System.nanoTime()-starting)/1_000_000
            val label="$flow|$key|${f.level}|$minutes|$variation|$rounds|$onlyBody|$noImpact"
            println("HUNTER_AUTO_AUDIT=$label|${out.size}|$duration")
            for(plan in out){
                try {
                    val count=plan.a("items").objects().count { !it.b("cardioExtra") }
                    assertTrue(label,count in 1..10)
                    validate(planner,p,plan,windows.getValue(minutes),count,group,label)
                    assertFalse(label,plan.has("evidenceRefs"))
                    if(onlyBody){
                        val equipment=planner.steps(plan,p).filter{it.s("kind")=="exercise"}.map{it.s("id")}
                        assertTrue(label,equipment.all{planner.catalog.byId.getValue(it).equipment=="body"})
                    }
                }catch(e:AssertionError){errors += "$label: ${e.message}"}
            }
            assertEquals(label,before,p.toString())
            assertEquals(label,0,history.length())
            return out.map(::generatedExerciseSignature).toSet()
        }
        for (f in fixtures) for (minutes in windows.keys) {
            checkCase(f,minutes,"default",false,false,false)
        }
        // A second generation and a change of settings must not silently
        // duplicate the first offering or mutate the original profile.
        val f=fixtures.last()
        val first=checkCase(f,20,"default",false,flow=="offline",false)
        val next=checkCase(f,20,"generation-1",false,flow=="offline",false)
        val adapted=checkCase(f,20,"generation-2",true,flow=="offline",true)
        println("HUNTER_AUTO_VARIETY=$flow|$key|${first.size}|${next.size}|${adapted.size}|${(first+next).size}")
        assertTrue(errors.joinToString("\n"),errors.isEmpty())
    }

    @Test fun auditProfileUpper() = currentAutomaticAudit("perfil","upper")
    @Test fun auditProfileLower() = currentAutomaticAudit("perfil","lower")
    @Test fun auditProfileCore() = currentAutomaticAudit("perfil","core")
    @Test fun auditLibraryUpper() = currentAutomaticAudit("offline","upper")
    @Test fun auditLibraryLower() = currentAutomaticAudit("offline","lower")
    @Test fun auditLibraryCore() = currentAutomaticAudit("offline","core")
    @Test fun auditGymUpper() = currentAutomaticAudit("gym","upper")
    @Test fun auditGymLower() = currentAutomaticAudit("gym","lower")
    @Test fun auditGymCore() = currentAutomaticAudit("gym","core")

    @Test fun inspectBasicGymCoreAndLongRoutineLimits() {
        val context=ApplicationProvider.getApplicationContext<Context>()
        val planner=NativeStore(context).planner
        val catalog=planner.catalog
        val equipment=catalog.automaticExercises.filter{it.gym}.flatMap{it.gymRequirements+it.equipmentKeys}.distinct()
        val basic=fixtures.first()
        val scenarios=listOf(Triple("gym","core",20),Triple("gym","core",60),
            Triple("offline","core",45),Triple("offline","upper",60))
        for((flow,key,minutes) in scenarios){
            val group=groups.getValue(key)
            val p=settings(basic,flow=="gym",equipment,minutes,1,group)
            val profile=checkNotNull(MonarchProfileAdapter.from(p,day))
            val atLevel=planner.planningSource(p).compatible(profile,group,1)
            val gyms=atLevel.filter{catalog.byId.getValue(it.id).gym}
            val others=atLevel.filter{!catalog.byId.getValue(it.id).gym}
            val samples=mutableListOf<String>()
            val started=System.nanoTime()
            val out=planner.generateRoutineOptions(flow,key,0,minutes,"default",p,JSONObject(),day,
                timedSearchTrace={ if(samples.size<80) samples.add(it) },automaticStrengthCount=true)
            println("HUNTER_SEARCH_DIAGNOSTIC=$flow|$key|$minutes|ms=${(System.nanoTime()-started)/1_000_000}|trace=${samples.joinToString(" / ")}")
            println("HUNTER_BOTTLENECK=$flow|$key|$minutes|technical-gym=${gyms.size}|technical-other=${others.size}|options=${out.size}")
            for(plan in out){
                val count=plan.a("items").objects().count{!it.b("cardioExtra")}
                validate(planner,p,plan,windows.getValue(minutes),count,group,"$flow/$key/$minutes")
            }
        }
    }

    private fun matrix(minutes: Int) {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val s = NativeStore(context)
        val planner = s.planner
        val gymMaterials = planner.catalog.automaticExercises.filter { it.gym }
            .flatMap { it.gymRequirements + it.equipmentKeys }.distinct()
        val window = windows.getValue(minutes)
        val summary = mutableListOf<String>()
        val traces = mutableListOf<String>()
        var checks = 0
        val positiveCells = mutableMapOf<String, Int>()
        var profile45WithFive = 0
        val failures = mutableListOf<String>()
        for (flow in listOf("perfil", "offline", "gym")) {
            for ((groupKey, group) in groups) for (count in counts.getValue(minutes)) {
                val gym = flow == "gym"
                val firstTwo = if (minutes >= 45) listOf(1, 2)
                    else listOf((count - 1 + group.ordinal) % fixtures.size, (count + group.ordinal) % fixtures.size)
                val byLevel = firstTwo + fixtures.indices.single { it !in firstTwo }
                for ((variantIndex, fixtureIndex) in byLevel.withIndex()) {
                    // Keep the previous seeds for comparison; the added seed covers the missing level.
                    val variation = listOf("a", "b", "c")[variantIndex]
                    val f = fixtures[fixtureIndex]
                    val p = settings(f, gym, gymMaterials, minutes, count, group)
                    val before = p.toString()
                    val logs = JSONObject()
                    val label = "$flow/$groupKey:${f.level}/$count/$variation"
                    val trace: (String)->Unit = { traces += "$label=$it" }
                    val cases = if (flow == "perfil") {
                        val profile = checkNotNull(MonarchProfileAdapter.from(p, day.minusDays(1)))
                        assertEquals(count, profile.dailyLimit)
                        val planned = planner.choose(p, "strength", variation, logs=logs,
                            date=day.toString(), trainingProfile=profile, timedSearchTrace=trace)
                        if (planned.a("items").length() == 0) {
                            assertTrue("Ausencia de explicación en perfil $minutes/$count", planned.s("blocked").isNotBlank())
                            emptyList()
                        } else listOf(planned)
                    } else {
                        planner.generateRoutineOptions(flow, groupKey,
                            f.level, minutes, variation, p, logs, day, requestedCount=count, timedSearchTrace=trace)
                    }
                    val rendered = cases.mapNotNull { plan ->
                        try {
                            validate(planner, p, plan, window, count, group, "$minutes min $label")
                        } catch (failure: AssertionError) {
                            failures += "$label: ${failure.message}"
                            null
                        }
                    }
                    val cellResult = when {
                        cases.size != rendered.size -> "INVALIDA"
                        rendered.isEmpty() -> "SIN_PROPUESTA"
                        else -> rendered.joinToString(",")
                    }
                    summary += "$label=$cellResult"
                    checks++
                    if (cellResult != "INVALIDA" && rendered.isNotEmpty()) {
                        val bucket = "$flow/$groupKey"
                        positiveCells[bucket] = (positiveCells[bucket] ?: 0) + 1
                        if (minutes == 45 && flow == "perfil" && count == 5) profile45WithFive++
                    }
                    assertEquals("La consulta no modifica el perfil", before, p.toString())
                    assertEquals("La consulta no registra actividad", 0, logs.length())
                }
            }
        }
        println("HUNTER_DURATION_MATRIX=$minutes|${summary.joinToString("|")}")
        println("HUNTER_DURATION_TRACE=$minutes|${traces.joinToString("|")}")
        assertEquals(3 * groups.size * counts.getValue(minutes).count() * fixtures.size, checks)
        for (flow in listOf("perfil", "offline", "gym")) for ((groupKey, group) in groups) {
            val bucket = "$flow/$groupKey"
            if ((positiveCells[bucket] ?: 0) > 0) continue
            // A completely empty group still fails unless every cell has a
            // conservative proof AND the real selector disables all of them.
            val proofs = traces.filter { it.startsWith("$bucket:") }
                .associate { it.substringBefore('=') to it.substringAfter('=') }
            val usableCounts = counts.getValue(minutes)
            val blocked = fixtures.all { f ->
                val p = settings(f, flow == "gym", gymMaterials, minutes, usableCounts.first, group)
                val unavailable = if (flow == "perfil") planner.profileProvenUnavailable(p, JSONObject(), day)
                    else planner.generatorProvenUnavailable(flow, groupKey, f.level, p, JSONObject(),
                        false, false, TrainingHistory(), day)
                usableCounts.all { count ->
                    val proof = proofs.entries.singleOrNull { it.key.startsWith("$bucket:${f.level}/$count/") }?.value
                    (proof?.startsWith("MAXIMO_A_LO_SUMO:") == true ||
                        proof?.startsWith("MINIMO_AL_MENOS:") == true || proof?.startsWith("FAMILIAS=") == true) &&
                        TimedStrengthOption(minutes,count) in unavailable
                }
            }
            if (blocked) println("HUNTER_GROUP_VERIFIED_UNAVAILABLE=$minutes|$bucket")
            else failures += "$minutes min: $bucket sin propuestas ni bloqueo comprobado para todas las configuraciones"
        }
        if (minutes == 45 && profile45WithFive == 0)
            failures += "Perfil: no se reprodujo una rutina de 43–45 min con 5 ejercicios principales"
        assertTrue(failures.joinToString("\n"), failures.isEmpty())
    }

    @Test fun autoCountKeepsRealTimingAndUsesTheOfflineBankInAllThreeGenerators() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val store = NativeStore(context)
        val planner = store.planner
        val f = fixtures[1]
        val group = Category.UPPER
        val inventory = planner.catalog.automaticExercises.filter { it.gym }
            .flatMap { it.gymRequirements + it.equipmentKeys }.distinct()
        for (flow in listOf("offline","gym")) {
            val p = settings(f,flow=="gym",inventory,10,1,group)
            val offers = planner.generateRoutineOptions(flow,"upper",1,10,"test-auto-count",p,JSONObject(),day,
                automaticStrengthCount=true)
            assertTrue(flow,offers.isNotEmpty())
            for (plan in offers) {
                val count=plan.a("items").length()
                assertTrue(count in 1..10)
                validate(planner,p,plan,480..600,count,group,flow)
                assertFalse(flow,plan.has("evidenceRefs"))
            }
        }
        val today = LocalDate.now().toString()
        val p = settings(f,false,inventory,10,1,group).put("automaticRoutineCount",true)
        store.saveProfile(p)
        val plan = store.day(today)
        val count = plan.a("items").length()
        assertTrue(plan.s("blocked381"),count in 1..10)
        validate(planner,store.adjusted(),plan,480..600,count,group,"Perfil")
        assertFalse(plan.has("evidenceRefs"))
    }

    @Test fun withAndWithoutEpubsChangesActualPlanningInEachGeneratorWithoutExposingSources() {
        val context=ApplicationProvider.getApplicationContext<Context>()
        val f=fixtures[1]
        val group=Category.UPPER
        val mark="BOOK_MHCC2019"
        val date=LocalDate.now()
        fun run(flow:String,withEpubs:Boolean):List<Planner.EvidenceUse> {
            val opened = mutableListOf<String>()
            val observations = mutableListOf<Planner.EvidenceUse>()
            val testFolder=File(context.cacheDir,"routine-evidence-"+UUID.randomUUID()).apply{mkdirs()}
            try {
                val local=object:ContextWrapper(context){override fun getFilesDir():File=testFolder}
                val catalog=Catalog(loader={context.assets.open(it).bufferedReader().use { src->src.readText() }},
                    binaryLoader={ path -> if(withEpubs)context.assets.open(path).also{opened+=path} else null })
                val store=NativeStore(local,catalog)
                val planner=store.planner
                planner.observeEvidence={ observations+=it }
                val inventory=catalog.automaticExercises.filter{it.gym}.flatMap{it.gymRequirements+it.equipmentKeys}.distinct()
                val p=settings(f,flow=="gym",inventory,10,1,group).put("automaticRoutineCount",true)
                val result=if(flow=="perfil"){
                    store.saveProfile(p)
                    val plan=store.day(date.toString())
                    validate(planner,store.adjusted(),plan,480..600,plan.a("items").length(),group,flow)
                    listOf(plan)
                }else planner.generateRoutineOptions(flow,"upper",1,10,"real-evidence",p,JSONObject(),date,
                    automaticStrengthCount=true).also{ plans ->
                    for(plan in plans)validate(planner,p,plan,480..600,plan.a("items").length(),group,flow)
                }
                assertTrue(flow,result.isNotEmpty())
                assertTrue(flow,result.all{ val n=it.a("items").length(); n in 1..10 &&
                    !it.has("evidenceRefs")&&!it.has("evidencePriority")&&!it.toString().contains(mark) })
                if(withEpubs)assertTrue(flow,opened.any{it.endsWith("$mark.epub")})
                else assertTrue(flow,opened.isEmpty())
                return observations.toList()
            } finally { testFolder.deleteRecursively() }
        }
        for(flow in listOf("perfil","offline","gym")){
            val without=run(flow,false)
            val with=run(flow,true)
            assertTrue(flow,without.isNotEmpty()&&without.none{mark in it.sources}&&
                without.none{it.scoreChanges.isNotEmpty()||it.orderChanged})
            assertTrue(flow,with.any{mark in it.sources&&(it.scoreChanges.isNotEmpty()||it.orderChanged)})
        }
    }

    @Test fun automaticRoutinesAcrossDurationsUseCatalogAndTheRenderedGuideInBothFormats() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val planner = NativeStore(context).planner
        val inventory = planner.catalog.automaticExercises.filter { it.gym }
            .flatMap { it.gymRequirements + it.equipmentKeys }.distinct()
        val groupList = groups.entries.toList()
        var offersFound=0
        for ((i, minutes) in windows.keys.withIndex()) for (flow in listOf("offline","gym")) {
            val (key,group)=groupList[i%groupList.size]
            val f=fixtures[(i+1)%fixtures.size]
            for (rounds in listOf(false,true)) {
                val p=settings(f,flow=="gym",inventory,minutes,1,group)
                    .put("blockMode22",if(rounds)"rounds" else "exercise")
                val cases=planner.generateRoutineOptions(flow,key,f.level,minutes,"auto-format",p,JSONObject(),day,
                    automaticStrengthCount=true)
                // In .142 these four 60-minute basic central cells returned
                // nothing. They must now deliver an honest compatible option;
                // the other previously complete cells keep the strict band.
                val previouslyEmptyLong=minutes==60 && f.level==0 && group==Category.CENTRAL
                if(previouslyEmptyLong)assertTrue("$flow/$key/$minutes/$rounds: no compatible alternative",cases.isNotEmpty())
                for(plan in cases){
                    val count=plan.a("items").length()
                    assertTrue("$flow/$key/$minutes", count in 1..10)
                    val window=windows.getValue(minutes)
                    val actual=planner.steps(plan,p).sumOf{it.i("seconds")}
                    val allowed=if(previouslyEmptyLong && actual<window.first){
                        assertTrue("Shortfall must be explicitly stated",plan.b("coordinatedTimeLimitedByDose"))
                        assertEquals(minutes,plan.i("availableMinutes"))
                        1..window.last
                    }else window
                    validate(planner,p,plan,allowed,count,group,"$flow/$key/$minutes/$rounds")
                    assertFalse(plan.has("evidenceRefs"))
                    offersFound++
                }
                println("HUNTER_AUTO_FORMAT=$flow|$key|${f.level}|$minutes|$rounds|${cases.map{it.a("items").length()}.distinct()}")
            }
        }
        assertTrue("Deben existir propuestas reales, no solo negativas",offersFound>0)
    }

    @Test fun automaticSixtyMinutesCanUseCompatibleLowerBodyOptions() {
        val context=ApplicationProvider.getApplicationContext<Context>()
        val planner=NativeStore(context).planner
        val materials=planner.catalog.automaticExercises.filter{it.gym}
            .flatMap{it.gymRequirements+it.equipmentKeys}.distinct()
        for (flow in listOf("offline","gym")) {
            val p=settings(fixtures[2],flow=="gym",materials,60,1,Category.LOWER)
            val offers=planner.generateRoutineOptions(flow,"lower",2,60,"b",p,JSONObject(),day,
                automaticStrengthCount=true)
            assertTrue("$flow debe ofrecer al menos una rutina viable de 60 min",offers.isNotEmpty())
            for(plan in offers) {
                val count=plan.a("items").length()
                assertTrue(flow,count in 1..10)
                validate(planner,p,plan,3300..3600,count,Category.LOWER,flow)
            }
        }
    }

    @Test fun strengthCountSelectorBoundsDoNotChangeDailyMissions() {
        for ((minutes, previousBounds) in counts) {
            val allowed=previousBounds.first..10
            assertEquals(allowed, timedStrengthCounts(minutes))
            for (requested in 1..12)
                assertEquals(requested.coerceIn(allowed), timedStrengthCount(minutes, requested))
        }
        assertEquals(6, timedStrengthCount(60, 5))
        assertEquals(7, timedStrengthCount(45, 7))
        val mission = obj("trainingMode" to "challenges", "minutes" to 60,
            "routineExerciseCount" to 7, "dailyMissions" to 3)
        assertEquals(3, profileTrainingItemLimit(mission))
        assertEquals(7, profileTrainingItemLimit(mission.copyJson().put("trainingMode", "routines")))
        assertEquals(10, profileTrainingItemLimit(mission.copyJson().put("trainingMode", "routines").put("routineExerciseCount",10)))
        assertEquals(3, profileTrainingItemLimit(mission.copyJson().put("routineExerciseCount",10)))
    }

    @Test fun profileCoordinatorAcceptsCustomTimeWithoutChangingMissionCount() {
        val context=ApplicationProvider.getApplicationContext<Context>()
        val store=NativeStore(context)
        val minutes=37
        val p=settings(fixtures[2],false,emptyList(),minutes,1,Category.UPPER)
            .put("automaticRoutineCount",true).put("dailyMissions",3)
            .put("weekPlan",arr(List(7){"train"})).put("weekFocus",arr(List(7){"upper"}))
        store.state.put("profile",p.copyJson())
        val xp=(0..100000 step 10).first{RankXp.rankIndex(it)==4}
        store.state.put("hunterXpV1",obj("baseline" to xp,"awards" to obj()))
        val plan=store.makeDay(day.toString(),reuseTodayPin=false)
        assertTrue("No se generó rutina para tiempo personalizado: ${plan.s("blocked381")}",
            plan.a("items").length()>0)
        val count=plan.a("items").objects().count{!it.b("cardioExtra")}
        assertTrue(count in 1..10)
        validate(store.planner,p,plan,2068..2220,count,Category.UPPER,"perfil/37")
        assertEquals(0,store.logs.length())
        assertEquals(3,profileTrainingItemLimit(p.copyJson().put("trainingMode","challenges")))
    }

    @Test fun freshCompatibleTrainingDoesNotRepeatTheWholeCombination() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val planner = NativeStore(context).planner
        val inventory = planner.catalog.automaticExercises.filter { it.gym }
            .flatMap { it.gymRequirements + it.equipmentKeys }.distinct()
        for ((flow, group, key) in listOf(
            Triple("offline", Category.UPPER, "upper"), Triple("gym", Category.LOWER, "lower")
        )) {
            val p = settings(fixtures[2], flow == "gym", inventory, 20, 5, group)
            val all = listOf("default", "generation-1").map { variation ->
                planner.generateRoutineOptions(flow, key, 2, 20, variation, p, JSONObject(), day, requestedCount = 5)
            }
            assertTrue("$flow: se necesitan dos generaciones reales", all.all { it.isNotEmpty() })
            assertTrue("$flow: falta una segunda combinación de familias", all.flatten()
                .map { generatedExerciseSignature(it) }.distinct().size > 1)
        }
        val p = settings(fixtures[2], false, emptyList(), 20, 5, Category.UPPER)
        val profile = checkNotNull(MonarchProfileAdapter.from(p, day.minusDays(1)))
        val first = planner.choose(p, "strength", "a", date = day.toString(), trainingProfile = profile)
        val firstIds = first.a("items").objects().map { it.s("id") }.toSet()
        assertEquals(5, first.a("items").objects().map { it.s("id") }.toSet().size)
        val next = planner.choose(p, "strength", "b", date = day.plusDays(1).toString(),
            usedBases = firstIds, trainingProfile = profile)
        assertEquals(5, next.a("items").length())
        assertNotEquals(generatedExerciseSignature(first), generatedExerciseSignature(next))
    }

    @Test fun provenUnavailableFiltersOnlyImpossibleOptions() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val planner = NativeStore(context).planner
        val p = settings(fixtures[0], false, emptyList(), 30, 1, Category.UPPER)
        val unavailable = planner.generatorProvenUnavailable("offline", "upper", 0,
            p, JSONObject(), false, false, TrainingHistory(), day)
        val request = TimedStrengthOption(30,1)
        assertTrue(request in unavailable)
        assertTrue(request in planner.profileProvenUnavailable(p,JSONObject(),day))
        assertTrue(nearestTimedStrengthOptions(request) { it in unavailable }
            .none { it in unavailable })
        assertEquals(30,p.i("minutes"))
        assertEquals(1,p.i("routineExerciseCount"))
        val usable = settings(fixtures[2], false, emptyList(), 20, 5, Category.UPPER)
        val good = TimedStrengthOption(20,5)
        assertFalse(good in planner.generatorProvenUnavailable("offline", "upper", 2,
            usable, JSONObject(), false, false, TrainingHistory(), day))
        assertTrue(planner.generateRoutineOptions("offline","upper",2,20,"default",
            usable,JSONObject(),day,requestedCount=5).isNotEmpty())
    }

    @Test fun timedComplementsUseExistingVariantsWithoutChangingCatalogTaxonomy() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val catalog = NativeStore(context).planner.catalog
        val cases=listOf(Triple("shoulder_short",Category.UPPER,Category.LOWER),
            Triple("thoracic_slow",Category.CENTRAL,Category.UPPER),
            Triple("hipcircle_short",Category.LOWER,Category.CENTRAL),
            Triple("cardio-box-jab-upper",Category.UPPER,Category.LOWER),
            Triple("mountain_short",Category.CENTRAL,Category.UPPER),
            Triple("jog_short",Category.LOWER,Category.CENTRAL))
        for((id,yes,no) in cases) {
            val variant=catalog.byId.getValue(id)
            val taxonomyBefore=catalog.classification(id)
            assertTrue(id,TimedRoutineComplements.matches(yes,variant))
            assertFalse(id,TimedRoutineComplements.matches(no,variant))
            assertEquals(taxonomyBefore,catalog.classification(id))
        }
    }

    @Test fun variants10Minutes() = matrix(10)
    @Test fun variants15Minutes() = matrix(15)
    @Test fun variants20Minutes() = matrix(20)
    @Test fun variants30Minutes() = matrix(30)
    @Test fun variants45Minutes() = matrix(45)
    @Test fun variants60Minutes() = matrix(60)

    @Test fun coordinatorAutomaticallyRotatesRecentDaysWithoutChangingAPin() {
        val base=ApplicationProvider.getApplicationContext<Context>()
        for(mode in listOf("challenges","routines")){
            val store=NativeStore(base)
            val p=settings(fixtures[2],false,emptyList(),37,1,Category.UPPER)
                .put("trainingMode",mode).put("automaticRoutineCount",true).put("dailyMissions",3)
                .put("weekPlan",arr(List(7){"train"})).put("weekFocus",arr(List(7){"upper"}))
            store.state.put("profile",p).put("logs",obj()).put("cycles",arr(emptyList<String>()))
            val xp=(0..100000 step 10).first{RankXp.rankIndex(it)==4}
            store.state.put("hunterXpV1",obj("baseline" to xp,"awards" to obj()))
            val now=today()
            val original=store.makeDay(now,reuseTodayPin=false)
            assertTrue("$mode: ${original.s("blocked381")}",original.a("items").length()>0)
            val prior=original.copyJson().put("date",plus(now,-7))
            val days=arr(listOf(prior))
            store.state.put("cycles",arr(listOf(obj("days" to days))))
            val before=store.state.toString()
            val next=store.makeDay(now)
            assertEquals(before,store.state.toString())
            val main=next.a("items").objects().filterNot{it.b("cardioExtra")}
            assertNotEquals(mode,generatedExerciseSignature(prior),generatedExerciseSignature(next))
            assertEquals(main.size,main.distinctBy{it.s("id")}.size)
            if(mode=="challenges")assertEquals(3,main.size)
            else validate(store.planner,p,next,2068..2220,main.size,Category.UPPER,"automática")
            days.put(original)
            assertEquals(generatedExerciseSignature(original),generatedExerciseSignature(store.makeDay(now)))
            assertEquals(0,store.logs.length())
            assertEquals(xp,store.hunterXp())
        }
    }
}
