package com.huntersystem.app

import android.content.Context
import androidx.test.core.app.ApplicationProvider
import com.huntersystem.app.planning.*
import java.time.LocalDate
import org.json.JSONArray
import org.json.JSONObject
import org.junit.Assert.*
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

/** Integración del único Planner con las pantallas/registros nativos antiguos. */
@RunWith(RobolectricTestRunner::class)
@Config(sdk=[35])
class MonarchSinglePlannerIntegrationTest {
    private lateinit var context: Context

    @Before fun reset() {
        context = ApplicationProvider.getApplicationContext()
        context.filesDir.listFiles()?.filter {
            it.name.startsWith("hunter-system-native")
        }?.forEach { it.delete() }
    }

    private fun store(): NativeStore {
        val fixture = JSONArray(javaClass.classLoader!!
            .getResource("groups-golden.json")!!.readText()).objects()[7].o("p")
        val p=fixture.copyJson()
            .put("name","Cazador")
            .put("weekPlan",arr(List(7){"train"}))
            .put("weekFocus",arr(List(7){"upper"}))
            .put("dailyMissions",3)
        return NativeStore(context).also { it.saveProfile(p) }
    }

    @Test fun extraRoutineMayMixCategoriesOnRestDayWithoutProfileEquipmentGate() {
        val store=store()
        val p=store.profile!!.copyJson().put("difficulty","basic")
            .put("equipment","body").put("dumbbellsAvailable",false)
            .put("weekPlan",arr(List(7){"rest"}))
        store.saveProfile(p)
        val day=LocalDate.now()
        val before=store.logs.toString()
        val repo=MonarchProgressRepository(store)
        val ids=listOf("squat","curl")
        val routine=obj("id" to "extra-mixed-test","level" to 1,
            "items" to arr(ids.map{obj("id" to it,"sets" to 2,"target" to 10)}))
        assertTrue(ids.all{store.catalog.byId.containsKey(it)})
        assertTrue(repo.canRunOptionalRoutine(day,routine))
        assertTrue(repo.declareOptionalRoutine(day,routine,true)>0)
        assertEquals(0,repo.declareOptionalRoutine(day,routine,true))
        assertEquals(before,store.logs.toString())
        store.saveProfile(p.put("restrictions",obj("noLoad" to true)))
        assertFalse(repo.canRunOptionalRoutine(day,routine))
    }

    @Test fun nativeDayContainsOnlySinglePlayablePlan() {
        val store=store()
        val day=store.day(today())
        val profile=MonarchProfileAdapter.from(store)!!
        val chosen=day.a("items").objects()
        assertTrue(day.b("unifiedPlanning"))
        assertEquals(profile.category(LocalDate.parse(today()))?.code,
            day.s("progressCategory"))
        assertTrue(chosen.isNotEmpty())
        val source=MonarchActivitySource(store)
        for (item in chosen) {
            val meta=source.byId(item.s("id"))!!
            assertTrue(EligibilityPolicy.compatible(meta,profile))
            assertTrue(store.rules.compatibleWithMission(store.catalog.byId.getValue(meta.id),
                store.adjusted(), item))
        }
        val persisted=NativeStore(context).day(today())
        assertEquals(chosen.map{it.s("id")},
            persisted.a("items").objects().map{it.s("id")})
    }

    @Test fun skippedMissionAndNotesStayOnTheHistoricalLog() {
        val store=store()
        val date=today()
        val original=store.day(date).a("items").getJSONObject(0).s("id")
        store.setMissionStatus(date,0,ParticipationStatus.SKIPPED,"Omitida hoy")
        val restored=NativeStore(context)
        assertTrue(restored.activeLog(restored.logs.optJSONObject(date)))
        assertEquals(original,restored.log().a("items").getJSONObject(0).s("id"))
        assertEquals("SKIPPED",restored.log().a("items").getJSONObject(0).s("progressStatus"))
        assertTrue(MonarchProgressRepository(restored).participation().any {
            it.date==LocalDate.parse(date)&&it.variantId==original&&
                it.status==ParticipationStatus.SKIPPED
        })
    }

    @Test fun fiveDayChallengeKeepsDailyMissionsAndEnforcesSeparateLimits() {
        val store=store()
        val monday=LocalDate.now().minusDays((LocalDate.now().dayOfWeek.value-1).toLong())
        val repository=MonarchProgressRepository(store)
        val native = (0L..4L).associate { offset ->
            val date = monday.plusDays(offset)
            date to store.day(date.toString()).a("items").objects().map { it.s("id") }
        }
        repository.setMonarchConsent(monday.toString(),true,Category.UPPER,MonarchEncounter.FORTALEZA)
        val plan=repository.monarchPlan(monday)
        assertTrue(plan.accepted)
        assertEquals(MonarchEncounter.FORTALEZA, repository.monarchEncounter(monday.toString()))
        assertTrue(plan.days.any { it.ids.isNotEmpty() })
        val source = MonarchActivitySource(store)
        val profile = MonarchProfileAdapter.from(store)!!
        for (day in plan.days) {
            assertEquals(native.getValue(day.date), store.day(day.date.toString()).a("items")
                .objects().map { it.s("id") })
            assertEquals(profile.category(day.date), day.category)
            assertTrue(day.ids.size <= MonarchChallengePlanner.MAX_ACTIVITIES)
            if (day.category == null) assertTrue(day.ids.isEmpty())
            assertTrue(day.ids.all { id ->
                source.byId(id)?.let { it.category == day.category &&
                    EligibilityPolicy.compatible(it, profile, MonarchChallengePlanner.MAX_TECHNICAL)
                } == true
            })
        }
        val reloaded=MonarchProgressRepository(NativeStore(context)).monarchPlan(monday)
        assertEquals(plan.days.map { it.ids },reloaded.days.map { it.ids })
    }
    @Test fun coordinatedSurveyPreservesFirstCategoryRatingAndTrialFeedbackSeparately() {
        val store=store()
        val e=store.catalog.automaticExercises.first { ex->
            store.catalog.classification(ex.id)?.category==Category.UPPER && ex.unit=="reps"
        }
        val l=obj("coordinatorVersion" to 1,"items" to arr(listOf(
            obj("id" to e.id,"sets" to 1,"target" to 8,"unit" to "reps",
                "actual" to arr(listOf(obj("done" to true,"value" to 8)))))))
        val survey=ProgressSurvey.encodeCoordinatedDaily(l,store.catalog,
            ProgressSurveyAnswer(overall=1))
        assertEquals(1,survey.o("categories").i(Category.UPPER.code))
        assertFalse(survey.o("variants").has(e.id))
        val trial=ProgressSurvey.encodeCoordinatedDaily(l,store.catalog,
            ProgressSurveyAnswer(overall=2,variants=mapOf(e.id to 5)))
        assertEquals(2,trial.i("global"))
        assertEquals(5,trial.o("variants").i(e.id))
        assertEquals(2,trial.o("categories").i(Category.UPPER.code))
    }

    @Test fun coordinatedDailyStrengthUsesExactlyTheGuidesTimeInAllSixWindows() {
        val store=store()
        val day=LocalDate.now()
        val limits=listOf(10,15,20,30,45,60)
        var planned=0
        for (setting in listOf("basic","intermediate","advanced")) for (minutes in limits) {
            val p=store.adjusted().copyJson().put("difficulty",setting).put("minutes",minutes)
                .put("weekCategories",arr(List(7){"tren_superior"}))
                .put("restSeconds",60)
            val profile=checkNotNull(MonarchProfileAdapter.from(p,day.minusDays(2)))
            val result=store.planner.choose(p,"strength","coordinated-time",date=day.toString(),
                trainingProfile=profile)
            val steps=store.planner.steps(result,p)
            assertEquals(steps.sumOf{it.i("seconds")},result.i("coordinatedSeconds"))
            val parts=result.o("coordinatedTimeline")
            assertEquals(result.i("coordinatedSeconds"),
                listOf("work","rest","preparation","transition").sumOf{parts.i(it)})
            assertTrue(result.i("coordinatedSeconds") in 0..minutes*60)
            assertTrue(steps.filter{it.s("kind")=="rest"}.all{it.i("seconds")>=60})
            if(steps.isNotEmpty())planned++
        }
        assertTrue(planned>=3)
    }

    @Test fun dailyMissionsDoNotInheritTheMinutesSavedForRoutines() {
        val store=store()
        val day=LocalDate.now()
        val p=store.adjusted().copyJson().put("trainingMode","challenges")
            .put("dailyMissions",3).put("weekCategories",arr(List(7){"tren_superior"}))
        fun generate(minutes:Int):JSONObject {
            val settings=p.copyJson().put("minutes",minutes)
            val profile=checkNotNull(MonarchProfileAdapter.from(settings,day.minusDays(2)))
            return store.planner.choose(settings,"strength","untimed-mission",date=day.toString(),trainingProfile=profile)
        }
        val short=generate(10)
        val long=generate(60)
        assertTrue(short.i("count")>0)
        assertEquals(short.a("items").toString(),long.a("items").toString())
        assertEquals(0,short.i("coordinatedAvailableMinutes",-1))
        assertFalse(short.b("coordinatedTimeLimitedByDose"))
        assertTrue(short.i("coordinatedSeconds")>0)
    }

    @Test fun captureCoordinatorExamplesForVisualReview() {
        val store=store()
        val planner=store.planner
        val day=LocalDate.of(2026,12,7)
        // Explicit demo settings: don't inherit historical health, recovery,
        // equipment, rounds or eligibility flags from an unrelated golden case.
        val p=obj("name" to "Perfil de prueba", "age" to 25,"bodyAvailable" to true,
            "restSeconds" to 60,"weeklyCategories" to arr(List(7){0}),
            "intensityPreference" to "moderada","hunterXpRankIndex" to 0,
            "experience" to "beginner","difficulty" to "basic","trainingScale" to 1.0,
            "trainingMode" to "routines","minutes" to 20,
            "goalGroup" to "build","goal" to "strength","finalTarget" to "strength")
        fun example(origin:String, profile:JSONObject, result:JSONObject, requested:Int, count:Int,
            level:String, goal:String, group:String, parameter:String):JSONObject {
            val guide=planner.steps(result,profile)
            val elapsed=guide.sumOf{it.i("seconds")}
            assertEquals(elapsed,result.i("coordinatedSeconds"))
            val rows=result.a("items").objects().map { row ->
                obj("name" to store.catalog.byId.getValue(row.s("id")).name,
                    "sets" to arr((0 until row.i("sets",1)).map{planner.seriesTarget(row,it)}),
                    "unit" to row.s("unit"), "extra" to row.b("cardioExtra"))
            }
            return obj("origin" to origin,"level" to level,"goal" to goal,"group" to group,
                "parameter" to parameter,"requestedMinutes" to requested,"requestedCount" to count,
                "estimatedSeconds" to elapsed,"underBand" to result.b("coordinatedTimeLimitedByDose"),
                "steps" to arr(rows))
        }
        fun request(mode:String, profile:JSONObject, category:String, level:Int, minutes:Int, count:Int,
            avoidImpact:Boolean=false, onlyBody:Boolean=false):List<JSONObject> =
            planner.generateRoutineOptions(mode,category,level,minutes,"visual-examples",profile,JSONObject(),day,
                avoidImpact=avoidImpact,onlyBody=onlyBody,requestedCount=count)
        val home=p.copyJson().put("equipment","body").put("difficulty","basic")
            .put("profileObjective","strength").put("custom_goal","Fuerza funcional y empuje")
        val shortCases=listOf(15 to 2,10 to 2,10 to 4,15 to 4,20 to 4,10 to 5,15 to 5,
            20 to 5,10 to 6,15 to 6,10 to 7,15 to 7,10 to 1)
        val homeExample=listOf(home to "Peso corporal · Sin saltos",
            home.copyJson().put("equipment","db").put("dumbbellsAvailable",true) to "Mancuernas disponibles · Sin saltos")
            .firstNotNullOfOrNull { (homeProfile, detail) ->
                shortCases.firstNotNullOfOrNull { (minutes,count) ->
                    val options=request("offline",homeProfile,"upper",0,minutes,count,true,detail.startsWith("Peso"))
                    options.firstOrNull()?.let {
                        example("Biblioteca Hunter",homeProfile,it,minutes,count,"Básico","Fuerza funcional",
                            "Tren superior",detail)
                    }
                }
            } ?: error("No feasible timed strength example for the basic home profile")
        val machines=store.catalog.automaticExercises.filter{it.gym}
        val allEquipment=machines.flatMap{it.gymRequirements+it.equipmentKeys}.distinct()
        val gym=p.copyJson().put("equipment","gym").put("experience","intermediate").put("hunterXpRankIndex",2).put("difficulty","intermediate").put("profileObjective","muscle")
            .put("gymEquipment23",arr(allEquipment)).put("materials46",arr(allEquipment))
        val gymExample=listOf(30 to 5,20 to 4,45 to 6,20 to 6,15 to 4,15 to 5,10 to 2,10 to 4,10 to 5,15 to 6,20 to 7).filter {
            it.first!=homeExample.i("requestedMinutes") && it.second!=homeExample.i("requestedCount")
        }.firstNotNullOfOrNull { (minutes,count) ->
            request("gym",gym,"lower",1,minutes,count).firstOrNull()?.let {
                example("Modo gimnasio",gym,it,minutes,count,"Intermedio","Ganar masa muscular",
                    "Tren inferior","Equipamiento de gimnasio")
            }
        } ?: listOf(30 to 5,20 to 4,45 to 6,20 to 6,15 to 4,15 to 5,10 to 2,10 to 4,10 to 5,15 to 6,20 to 7).filter {
            it.first!=homeExample.i("requestedMinutes") && it.second!=homeExample.i("requestedCount")
        }.firstNotNullOf { (minutes,count) ->
            val dumbbells=gym.copyJson().put("equipment","db").put("dumbbellsAvailable",true)
            request("offline",dumbbells,"lower",1,minutes,count,true).firstOrNull()?.let {
                example("Biblioteca Hunter",dumbbells,it,minutes,count,"Intermedio","Ganar masa muscular",
                    "Tren inferior","Mancuernas · Sin saltos")
            }
        }
        val mission=p.copyJson().put("equipment","body").put("experience","advanced").put("difficulty","advanced")
            .put("trainingMode","challenges").put("dailyMissions",3).put("profileObjective","strength")
            .put("custom_goal","Tracción y espalda")
        val profile=checkNotNull(MonarchProfileAdapter.from(mission,day.minusDays(2)))
        val result=planner.choose(mission,"strength","visual-examples",date=day.toString(),trainingProfile=profile)
        assertTrue(result.i("count")>0)
        val missionExample=example("Misiones diarias",mission,result,0,3,"Avanzado","Fuerza con énfasis en tracción",
            "Tren superior","Peso corporal · Sin tiempo objetivo")
        println("HUNTER_COORDINATOR_EXAMPLES="+arr(listOf(homeExample,gymExample,missionExample)))
    }

    @Test fun generatedThreeExerciseRoutinesNeverPassAsAnHourBelowTheMinimum() {
        val store=store()
        val date=LocalDate.now()
        val profile=store.adjusted().copyJson().put("hunterXpRankIndex",5).put("minutes",15)
        val results=store.planner.generateRoutineOptions("offline","upper",2,60,
            "three-exercises-hour",profile,store.logs,date,requestedCount=3)
        val seconds=results.map{it.i("coordinatedSeconds")}
        assertEquals("Present the closest feasible plans first",seconds.sortedDescending(),seconds)
        results.forEach { plan ->
            assertEquals(3,plan.a("items").length())
            assertEquals(60,plan.i("availableMinutes"))
            assertEquals(store.planner.steps(plan,profile).sumOf{it.i("seconds")},plan.i("coordinatedSeconds"))
            assertTrue(plan.i("coordinatedSeconds") in 3300..3600)
            assertFalse(plan.b("coordinatedTimeLimitedByDose"))
        }
    }

    @Test fun localTrainingHistoryUsesCompletedMeasurementsWithoutLearningFromFutureOrPending() {
        val store=store()
        val today=LocalDate.now()
        val item=store.catalog.automaticExercises.first {
            it.unit=="reps"&&store.catalog.classification(it.id)?.category==Category.UPPER
        }
        val history=store.logs
        for(days in 0L..5L){
            val date=today.minusDays(days)
            val confirmed=days in 1L..3L
            history.put(date.toString(),obj("complete" to confirmed,"coordinatedAvailableMinutes" to 30,
                ProgressSurvey.KEY to obj("categories" to obj(Category.UPPER.code to 4)),
                "items" to arr(listOf(obj("id" to item.id,"unit" to "reps","sets" to 1,
                    "actual" to arr(listOf(obj("done" to confirmed,"value" to 6,
                        "guidedPaceV1" to obj("nominal" to 20,"elapsed" to 32000)))))))))
        }
        val model=store.coordinatorLearning()
        assertTrue(model.paceFactors(today).getValue(item.id)>1.0)
        assertTrue(model.priorities(today,Category.UPPER,30).getValue(item.id)>0)
        assertTrue(model.priorities(today,Category.UPPER,60).isEmpty())
        val before=history.toString()
        val profile=store.adjusted()
        val learned=store.planner.generateRoutineOptions("offline","upper",2,30,"local",
            profile,history,today,requestedCount=3,learnedPace=model.paceFactors(today),
            learnedPriorities=model.priorities(today,Category.UPPER,30))
        for(option in learned) {
            val nominal=store.planner.steps(option,profile).sumOf{it.i("seconds")}
            assertEquals(nominal,option.i("coordinatedSeconds"))
            assertTrue(option.i("learnedEstimatedSeconds",nominal) in nominal..1800)
        }
        assertEquals(before,history.toString())
    }

    @Test fun exactRoutineWindowsUseReproducibleDistinctProposalsWithoutChangingMissions() {
        val store = store()
        val before = store.day(today()).toString()
        val day = LocalDate.parse(today())
        val p = store.adjusted()
        val proposals = listOf(10 to 3, 15 to 3, 20 to 4, 30 to 5, 45 to 6, 60 to 6)
            .flatMap { (minutes, steps) ->
                fun generate() = store.planner.generateRoutineOptions("offline", "upper", 2,
                    minutes, "synthetic-test-request", p, store.logs, day)
                val offers = generate()
                assertEquals(offers.map { it.toString() }, generate().map { it.toString() })
                assertTrue(offers.size <= 6)
                val sets = offers.map { it.a("items").objects().map { row -> row.s("id") }.toSet() }
                assertEquals(sets.size, sets.distinct().size)
                assertTrue(offers.all {
                    it.i("availableMinutes") == minutes && it.i("minutes") in 1..minutes &&
                        it.a("items").length() in 1..steps
                })
                offers
            }
        assertTrue(proposals.isNotEmpty())
        val repository = MonarchProgressRepository(store)
        val chosen = proposals.first()
        assertTrue(repository.canRunOptionalRoutine(day, chosen))
        assertEquals(0, repository.declareOptionalRoutine(day, chosen, false))
        val beforeXp=store.hunterXp()
        val expectedXp=RankXp.reward(beforeXp,chosen.i("level"),chosen.a("items").objects().count(::isRankXpPrimary))
        assertEquals(expectedXp, repository.declareOptionalRoutine(day, chosen, true))
        assertEquals(beforeXp+expectedXp,store.hunterXp())
        assertEquals(0, repository.declareOptionalRoutine(day, chosen, true))
        assertEquals(before, store.day(today()).toString())
        assertFalse(store.logs.has(today()))

    }

    @Test fun optionalRoutineUsesSameRecoveryHistoryAsDailyAndGuide() {
        val store = store()
        val day = LocalDate.now()
        val p = store.adjusted()
        val category = Category.UPPER
        val repo = MonarchProgressRepository(store)
        repo.addEffort(day.minusDays(1), category, 9, completed = true)
        assertEquals(Adaptation.RECOVER_ONE, CategoryEffortPolicy.decide(repo.efforts(),day,category,repo.interruptions()))
        val before = store.day(day.toString()).toString()
        val offers = store.planner.generateRoutineOptions("offline","upper",0,30,
            "recovery",p,store.logs,day,
            history=TrainingHistory(efforts=repo.efforts(),interruptions=repo.interruptions()))
        // Recovery is not used as a reason to pass a short session as a 30-minute result.
        assertTrue(offers.all{it.i("coordinatedSeconds") in 1620..1800})
        val source = MonarchActivitySource(store)
        for (offer in offers) {
            val items = offer.a("items").objects()
            assertEquals(1, items.size)
            val row = checkNotNull(source.byId(items.single().s("id")))
            assertEquals(Intensity.LOW,row.intensity)
            assertEquals(1,row.technicalLevel)
            assertTrue(repo.canRunOptionalRoutine(day,offer))
        }
        assertFalse("No shared recovery signal in the old log",store.logs.has(day.minusDays(1).toString()))
        assertEquals(before,store.day(day.toString()).toString())
    }

    @Test fun bodyOnlyOptionalRoutinesNeverGrantEquipmentOrBodyAvailability() {
        val store = store()
        val day = LocalDate.now()
        val p = store.adjusted().copyJson().put("bodyAvailable",true)
            .put("dumbbellsAvailable",true).put("equipment","db").put("bench",true)
        // Clear space is not equipment, but it still has to be explicitly
        // declared. Retain all other deliberately incompatible inventory
        // in the input to prove the body-only session does not grant it.
        val originalMaterials=p.a("materials46").strings()
        val space=store.catalog.byId.getValue("cardio-box-jab-upper")
        assertEquals(setOf("space"),space.equipmentKeys)
        assertFalse(space.impact||space.power)
        for (declaresSpace in listOf(true,false)) {
            val profile=p.copyJson().put("materials46",arr(
                originalMaterials.filter{it!="space"}+(if(declaresSpace)listOf("space")else emptyList())))
            val before=profile.toString()
            val offers=store.planner.generateRoutineOptions("offline","upper",0,10,
                "solo-corporal",profile,store.logs,day,onlyBody=true,avoidImpact=true)
            assertTrue("body-only proposals, declared space=$declaresSpace",offers.isNotEmpty())
            val allowed=if(declaresSpace)setOf("space")else emptySet<String>()
            for (offer in offers) {
                assertTrue(offer.b("optionalBodyOnly"))
                assertTrue(offer.b("optionalImpactLimited"))
                assertEquals(offer.i("minutes"),store.planner.minutes(offer,profile))
                assertTrue(offer.i("minutes") in 1..10)
                for (step in store.planner.steps(offer,profile)) {
                    val id = step.s("id")
                    if (id.isBlank()) continue
                    val exercise=store.catalog.byId.getValue(id)
                    assertTrue("$id requires undeclared/hardware equipment: ${exercise.equipmentKeys}",
                        exercise.equipmentKeys.all{it in allowed})
                    assertFalse(id,exercise.impact||exercise.power)
                }
            }
            assertEquals(before,profile.toString())
            assertTrue(profile.b("dumbbellsAvailable"))
            assertFalse(profile.o("restrictions").b("noImpact"))
            val disabled=profile.copyJson().put("bodyAvailable",false)
            assertTrue(store.planner.generateRoutineOptions("offline","upper",0,10,
                "solo-corporal",disabled,store.logs,day,onlyBody=true).isEmpty())
        }
    }

    @Test fun outdoorIntervalsRemainPlayableAndRespondToProfileRestrictions() {
        val store = store()
        val day = LocalDate.now()
        val configured = store.profile!!.copyJson().put("difficulty", "intermediate")
            .put("equipment", "body").put("bodyAvailable", true)
            .put("intensityPreference", "moderada")
            .put("weeklyCategories", arr(List(7) { Category.CARDIO.ordinal }))
            .put("materials46", arr(listOf("space"))).put("capabilities46", arr(listOf("landing")))
        store.saveProfile(configured)
        val intervals = store.planner.generateRoutineOptions("offline", "cardio", 1, 15,
            "test", store.adjusted(), store.logs, day, cardioIntervals = true)
        val routine = intervals.single { it.a("items").objects().single().s("id") == "jog" }
        assertTrue(intervals.any { it.a("items").objects().single().s("id") == "jumpjack" })
        val continuous = store.planner.generateRoutineOptions("offline", "cardio", 1, 15,
            "test", store.adjusted(), store.logs, day, cardioContinuous = true).single()
        val repo = MonarchProgressRepository(store)
        assertTrue(intervals.all { repo.canRunOptionalRoutine(day, it) })
        assertTrue(repo.canRunOptionalRoutine(day, continuous))
        assertTrue(store.planner.steps(routine, store.adjusted()).any {
            it.s("id") == "jog" && it.s("unit") == "sec"
        })
        val history = TrainingHistory(efforts = listOf(
            EffortObservation(day.minusDays(1), Category.CARDIO, 9, completed=true, interrupted=false)))
        assertTrue(store.planner.generateRoutineOptions("offline", "cardio", 1, 15,
            "test", store.adjusted(), store.logs, day, cardioIntervals = true, history=history).isEmpty())
        assertTrue(store.planner.generateRoutineOptions("offline", "cardio", 1, 15,
            "test", store.adjusted(), store.logs, day, cardioContinuous = true, history=history).isEmpty())
        configured.put("restrictions", obj("noImpact" to true))
        store.saveProfile(configured)
        assertFalse(repo.canRunOptionalRoutine(day, routine))
        assertFalse(repo.canRunOptionalRoutine(day, continuous))
    }

    @Test fun explicitlySavedEffortUsesTodayCategoryNotAnotherDay() {
        val store=store()
        val day=store.day(today())
        store.feedback(today(),5,"Registro voluntario")
        val log=store.logs.o(today())
        assertEquals(day.s("progressCategory"),log.s("categoryRpe"))
        assertEquals(5,log.i("rpe"))
        val r=MonarchProgressRepository(NativeStore(context))
        assertTrue(r.efforts().any {
            it.date==LocalDate.parse(today())&&it.rpe==5&&
                it.category==CategoryMapper.normalize(day.s("progressCategory"))
        })
    }
    @Test fun writtenGoalStaysAdvisoryAndTheExplicitCalendarStaysInControl() {
        val store = store()
        val text = "No quiero hacer saltos. Tengo dolor. Quiero caminar."
        val existing = store.profile!!.copyJson()
        val originalRestrictions = existing.o("restrictions").toString()
        val originalWeek = existing.a("weeklyCategories").toString()
        store.saveProfile(existing.put("finalGoal", text))
        assertEquals(text, store.profile!!.s("custom_goal"))
        assertEquals(originalRestrictions, store.adjusted().o("restrictions").toString())
        assertEquals(originalWeek, store.profile!!.a("weeklyCategories").toString())
        assertEquals(setOf("caminar"), PersonalGoalInterpreter.interpret(text).tags)
    }

    @Test fun interruptionAndGlobalEffortArePersistedWithoutInventingCompletion() {
        val store = store()
        val day = LocalDate.parse(today())
        val ids = store.day(today()).a("items").objects().map { it.s("id") }
        assertTrue(ids.isNotEmpty())
        store.interruptSession(today())
        val restored = NativeStore(context)
        val repository = MonarchProgressRepository(restored)
        assertTrue(repository.efforts().isEmpty())
        assertEquals(listOf(SessionInterruption(day, Category.UPPER)), repository.interruptions())
        assertTrue(repository.plannedParticipation().none {
            it.date == day && it.status != ParticipationStatus.PENDING
        })
        restored.feedback(today(), 8, "Valoración voluntaria")
        val observations = MonarchProgressRepository(NativeStore(context)).efforts()
        assertEquals(setOf(null, Category.UPPER), observations.filter { it.date == day }.map { it.category }.toSet())
        assertTrue(observations.filter { it.date == day }.all { it.rpe == 8 && !it.completed })
        assertEquals(ids, NativeStore(context).day(today()).a("items").objects().map { it.s("id") })
    }

    @Test fun explicitRestAndAllSkippedDaysDoNotCountAsCompletedSessions() {
        val store = store()
        val items = store.day(today()).a("items")
        assertTrue(items.length() > 0)
        for (index in 0 until items.length()) store.setMissionStatus(today(), index, ParticipationStatus.SKIPPED)
        store.finish(today())
        assertEquals(0, store.stats().i("days"))
        val next = LocalDate.now().plusDays(1)
        store.saveProfile(store.profile!!.copyJson().put("weeklyCategories", arr(List(7) { 5 })))
        assertEquals("descanso", store.makeDay(next.toString()).s("progressCategory"))
        assertEquals(0, store.makeDay(next.toString()).a("items").length())
    }
}
