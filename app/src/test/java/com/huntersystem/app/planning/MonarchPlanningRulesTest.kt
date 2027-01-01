package com.huntersystem.app.planning

import org.junit.Assert.*
import org.junit.Test
import java.time.LocalDate

/** Datos sintéticos solo para pruebas: no forman parte del catálogo de producción. */
class MonarchPlanningRulesTest {
    private val date = LocalDate.of(2026, 11, 16)
    @Test fun timedSetsAllowUnevenRepetitionsWithoutChangingTheLimits() {
        val plans=TrainingSessionCoordinator.timedSetTargets(3,5,8).toList()
        assertEquals((15..24).toList(),plans.map{it.sum()})
        assertTrue(listOf(7,6,6) in plans)
        assertTrue(plans.all{it.size==3&&it.all{reps->reps in 5..8}})
    }

    @Test fun timedFamilySearchHonorsDistinctFamiliesAndRealFinalRest() {
        val families = listOf(
            listOf(TimedFamilyChoice("a-short", 90, 60, 0, 3),
                   TimedFamilyChoice("a-long", 180, 60, 0, 4)),
            listOf(TimedFamilyChoice("b", 170, 90, 0, 4)),
            listOf(TimedFamilyChoice("c", 200, 30, 1, 9))
        )
        val actual = mapOf("a-short" to (90 to 60), "a-long" to (180 to 60),
            "b" to (170 to 90), "c" to (200 to 30))
        val result = TrainingSessionCoordinator.fitFamilies(families, 2, 260L..260L, 0) { rows ->
            rows.sumOf { actual.getValue(it).first } - actual.getValue(rows.last()).second == 260
        }
        assertEquals(listOf("a-long", "b"), result)
        assertNull(TrainingSessionCoordinator.fitFamilies(families.take(1), 2, 1L..300L, 0) { true })
    }

    @Test fun firstSurveyChangesOnlyTheNextPrescriptionAndRedistributesTheSameTotal() {
        fun plan(score:Int, size:List<Int> = listOf(19)) =
            TrainingSessionCoordinator.repetitions(score,size,12,3)!!
        assertEquals(listOf(5,3,1,0,0,0,0,-1,-2,-3),(1..10).map { plan(it).change })
        assertEquals(listOf(12,12),plan(1).targets)
        assertEquals(29,plan(1,listOf(12,12)).targets.sum())
        assertEquals(20,plan(4,listOf(10,10)).targets.sum())
        assertNull(TrainingSessionCoordinator.repetitions(1,emptyList(),12,3))
        assertEquals(19,TrainingSessionCoordinator.repetitions(1,listOf(19),12,3,true)!!.targets.sum())
        assertEquals(18,TrainingSessionCoordinator.repetitions(1,listOf(18),9,2)!!.targets.sum())
    }

    @Test fun technicalTrialsLearnFromIndividualEffortAndExpandOnlyOnMilestones() {
        val since = date
        val selected = (1..3).map { activity("old-$it",level=1,type="type-$it") }
        val alternatives = (1..3).map { activity("new-$it",level=2,type="type-$it") }
        fun at(days:Int, prior:List<RecordedTrial> = emptyList(), interrupted:Boolean = false) =
            TrainingSessionCoordinator.technicalTrials(since.plusDays(days.toLong()),since,Category.UPPER,
                TrainingHistory(efforts=listOf(
                    EffortObservation(since.plusDays(days-5L),Category.UPPER,2,true),
                    EffortObservation(since.plusDays(days-2L),Category.UPPER,3,true)),
                    interruptions=if(interrupted)listOf(SessionInterruption(since.plusDays(days-1L),Category.UPPER))
                    else emptyList()),selected,alternatives,prior,true)
        assertTrue(at(6).isEmpty())
        assertEquals(1,at(7).count{it.isNew})
        assertEquals(2,at(14).count{it.isNew})
        assertEquals(3,at(21).count{it.isNew})
        assertTrue(at(7,interrupted=true).isEmpty())
        val first=at(7).single()
        val accepted=RecordedTrial(first.id,first.slot,since.plusDays(7),7,5,false)
        assertTrue(at(9,listOf(accepted)).any{it.id==first.id&&!it.isNew})
        assertTrue(at(9,listOf(accepted.copy(effort=9))).none{it.id==first.id})
        assertTrue(at(14,listOf(accepted.copy(day=since.plusDays(13),effort=null))).none{it.isNew})
        val afterUnrated=at(14,listOf(accepted.copy(effort=null)))
        assertTrue(afterUnrated.any{it.isNew})
        assertTrue(afterUnrated.none{it.id==accepted.id})
        assertTrue(at(28,listOf(accepted)).none{it.isNew})
        assertTrue(at(34,listOf(accepted)).none{it.isNew})
        assertTrue(at(35,listOf(accepted)).any{it.id==first.id&&!it.isNew})
        assertEquals(1,at(35,listOf(accepted)).count{it.isNew})
        assertTrue(at(35,interrupted=true).none{it.isNew})
        assertEquals(2,at(42,listOf(accepted)).count{it.isNew})
        assertEquals(3,at(49).count{it.isNew})
        assertTrue(at(56).none{it.isNew})
        assertEquals(1,at(63).count{it.isNew})
        val current = at(35).single()
        val attempted = RecordedTrial(current.id,current.slot,since.plusDays(35),7,5,false)
        assertTrue(at(37,listOf(attempted)).none{it.isNew})
        assertEquals(1,at(37,listOf(attempted.copy(introduced=false))).count{it.isNew})
    }

    @Test fun coordinatorLearnsFromRecentDecisionsWithoutTreatingPendingAsFailure() {
        fun row(whenDays:Long,variant:String,status:ParticipationStatus,interrupted:Boolean=false)=
            Participation(date.minusDays(whenDays),variant,Category.UPPER,status,"",interrupted)
        val facts=listOf(row(1,"skipped",ParticipationStatus.SKIPPED),
            row(2,"repeat",ParticipationStatus.COMPLETED),
            row(4,"repeat",ParticipationStatus.COMPLETED),
            row(5,"interrupted",ParticipationStatus.COMPLETED,true),
            row(22,"old",ParticipationStatus.SKIPPED),
            row(1,"pending",ParticipationStatus.PENDING),
            row(0,"today",ParticipationStatus.COMPLETED))
        val result=TrainingSessionCoordinator.movementPreferences(date,facts+facts)
        assertEquals(mapOf("skipped" to -18,"repeat" to 10,"interrupted" to -18),result)
    }

    @Test fun dailyBudgetKeepsUsefulUpgradesThatFitAndNeverOverrunsTheGuide() {
        fun seconds(values:List<Int>)=values.sumOf{it.toLong()}+maxOf(0,values.size-1)*20
        val candidate=listOf(100,70,50)
        val fallback=listOf(40,40,40)
        assertEquals(listOf(40,70,40),
            TrainingSessionCoordinator.fitDaily(candidate,fallback,listOf(30,30,30),::seconds,195))
        for(cap in 10L..260L) {
            val result=TrainingSessionCoordinator.fitDaily(candidate,fallback,listOf(30,30,30),::seconds,cap)
            assertTrue(seconds(result)<=cap)
        }
    }

    @Test fun timelineDistinguishesWorkRestWarmupAndTransitionsWithoutCallingThemActual() {
        val plan=TrainingSessionCoordinator.sessionClock(listOf("preparation" to 30L,
            "exercise" to 90L,"rest" to 60L,"mobility" to 15L,"cooldown" to 20L,
            "work" to 45L,"rest" to 45L))
        assertEquals(135L,plan.work)
        assertEquals(105L,plan.rest)
        assertEquals(50L,plan.preparation)
        assertEquals(15L,plan.transition)
        assertEquals(305L,plan.total)
        assertEquals(0L,TrainingSessionCoordinator.sessionClock(emptyList()).total)
    }

    @Test fun assignedLoadHonorsInventoryAndDoesNotStackWithVolumeProgression() {
        fun choose(old:Double?,next:Double?,inventory:List<Double>,grow:Boolean=true,volume:Boolean=false)=
            TrainingSessionCoordinator.assignedLoad(LoadReference(old,next),inventory,grow,volume)
        assertEquals(5.5,choose(5.0,5.5,listOf(5.0,5.5)))
        assertEquals(5.0,choose(5.0,7.5,listOf(5.0,7.5)))
        assertEquals(5.0,choose(5.0,5.5,listOf(5.0,5.5),volume=true))
        assertEquals(5.0,choose(5.0,5.5,listOf(5.0)))
        assertEquals(5.0,choose(5.0,5.5,listOf(5.0,5.5),grow=false))
        assertNull(choose(5.0,5.5,listOf(5.5)))
        assertNull(choose(null,5.5,listOf(5.5)))
    }

    @Test fun repetitionProgressIsBoundedInEverySurveyAndSeriesConfiguration() {
        for (rpe in 1..10) for (count in 1..5) for (ceiling in listOf(6,12,16,24)) {
            val actual=List(count){ceiling-1}
            val proposal=TrainingSessionCoordinator.repetitions(rpe,actual,ceiling,5)!!
            assertTrue(proposal.targets.size in 1..5)
            assertTrue(proposal.targets.all{it in 1..ceiling})
            assertTrue(proposal.targets.sum() <= actual.sum()+5)
            assertTrue(proposal.targets.max()-proposal.targets.min()<=1)
        }
    }

    @Test fun preferenceIsNotPermissionToAssignMissingEquipment() {
        val body=activity("body")
        val bench=activity("bench",gear=setOf("bench"))
        val source=FakeRepo(listOf(body,bench))
        val history=TrainingHistory(participation=listOf(
            Participation(date.minusDays(1),"bench",Category.UPPER,ParticipationStatus.COMPLETED,"",false)))
        val ranks=TrainingSessionCoordinator.movementPreferences(date,history.participation)
        assertTrue((ranks["bench"]?:0)>0)
        val planned=TrainingSessionCoordinator.plan(date,profile(),source,history,
            historicalPriority=mapOf("bench" to 1_000_000))
        assertTrue("body" in planned.mission.ids)
        assertFalse("bench" in planned.mission.ids)
    }

    @Test fun aWeeklyCategoryStillNeedsTwoEasyDatesButCanReachItsNextCheckpoint() {
        val since=date
        val first=activity("first",level=1,type="type")
        val next=activity("next",level=2,type="type")
        val evidence=listOf(EffortObservation(since,Category.UPPER,2,true),
            EffortObservation(since.plusDays(7),Category.UPPER,3,true))
        fun plan(day:Long,rows:List<EffortObservation>,perWeek:Int)=
            TrainingSessionCoordinator.technicalTrials(since.plusDays(day),since,Category.UPPER,
                TrainingHistory(efforts=rows),listOf(first),listOf(next),emptyList(),true,perWeek)
        assertTrue(plan(7,evidence,1).isEmpty()) // the session for day 7 has not happened yet
        assertEquals(1,plan(14,evidence,1).size)
        assertTrue(plan(14,evidence,2).isEmpty())
        assertTrue(plan(14,evidence.takeLast(1),1).isEmpty())
        assertTrue(plan(14,evidence+EffortObservation(since.plusDays(10),Category.UPPER,6,true),1).isEmpty())
    }

    @Test fun generatedPlanUsesAvailableTimeWithoutChangingCountOrInventingDose() {
        val options=listOf(listOf(40,110,185),listOf(40,130,200),listOf(20,70,120))
        fun exact(rows:List<Int>)=rows.sumOf{it.toLong()}+60*(rows.size-1L)
        val short=TrainingSessionCoordinator.fitGenerated(options,300,::exact)!!
        val medium=TrainingSessionCoordinator.fitGenerated(options,520,::exact)!!
        val long=TrainingSessionCoordinator.fitGenerated(options,3600,::exact)!!
        assertEquals(3,short.size)
        assertEquals(3,medium.size)
        assertEquals(listOf(185,200,120),long)
        assertTrue(exact(short)<=300)
        assertTrue(exact(medium) in (exact(short)+1)..520L)
        assertTrue(TrainingSessionCoordinator.TimeFit(exact(long),3600).substantialGap)
        assertNull(TrainingSessionCoordinator.fitGenerated(options,210,::exact))
    }

    @Test fun sharedDurationBandsAndFixedCountsRespectTheRenderedSessionClock() {
        val windows = mapOf(10 to 8, 15 to 13, 20 to 18, 30 to 27, 45 to 43, 60 to 55)
        for ((minutes, minimum) in windows) for (count in 1..7) {
            val band = TrainingSessionCoordinator.durationBand(minutes)
            assertEquals(minimum * 60L..minutes * 60L, band)
            val doses = List(count) { (30..3600 step 30).toList() }
            fun clock(rows: List<Int>) = rows.sumOf { it.toLong() } + (rows.size - 1) * 30L
            val plan = TrainingSessionCoordinator.fitGenerated(doses, band.last, ::clock, band.first)!!
            assertEquals(count, plan.size)
            assertTrue(clock(plan) in band)
        }
    }

    @Test fun durationFitCanMoveVolumeFromAnAccessoryToTheGoalMovement() {
        data class Dose(val time: Long, val primary: Boolean)
        val options = listOf(
            listOf(Dose(320, false), Dose(380, false)),
            listOf(Dose(340, true), Dose(400, true))
        )
        val plan = TrainingSessionCoordinator.fitGenerated(options, 820L, { row ->
            row.sumOf { it.time } + 60L
        }, 780L) { if (it.primary) it.time else 0L }!!
        assertEquals(320L, plan.first().time)
        assertEquals(400L, plan.last().time)
    }

    @Test fun smallLocalModelRequiresDistinctEvidenceAndNeverPlansFasterThanCatalog() {
        fun pace(day:Long, elapsed:Long) = PaceObservation(date.minusDays(day),"carry",20,elapsed)
        val usable=(1L..3L).map{pace(it,32_000)}
        assertTrue(CoordinatorLocalLearning(usable.take(2)+usable.take(1)).paceFactors(date).isEmpty())
        val factor=CoordinatorLocalLearning(usable+pace(4,180_000)+pace(0,36_000)+pace(50,36_000))
            .paceFactors(date).getValue("carry")
        assertTrue(factor in 1.3..1.4)
        assertEquals(28L,CoordinatorLocalLearning.predictedStep(20,factor))
        val fast=(1L..3L).map{pace(it,11_000)}
        assertEquals(1.0,CoordinatorLocalLearning(fast).paceFactors(date)["carry"])
    }

    @Test fun localModelActivatesFinerContextOnlyAfterEnoughOutcomes() {
        fun outcome(day:Long,minutes:Int,done:Boolean)=WorkoutOutcome(date.minusDays(day),"press",
            Category.UPPER,minutes,if(done)5 else 9,done,!done,false)
        val long=(1L..3L).map{outcome(it,60,true)}
        val mid=(4L..6L).map{outcome(it,45,false)}
        assertTrue(CoordinatorLocalLearning(outcomes=long.take(2)).priorities(date,Category.UPPER,60).isEmpty())
        val learner=CoordinatorLocalLearning(outcomes=long+mid)
        assertTrue(learner.priorities(date,Category.UPPER,60).getValue("press")>0)
        assertTrue(learner.priorities(date,Category.UPPER,45).getValue("press")<0)
        assertTrue(learner.priorities(date,Category.LOWER,60).isEmpty())
        assertTrue(learner.priorities(date,Category.UPPER,10).isEmpty())
    }

    private fun profile(week: List<Int> = List(7) { 0 }, experience: Experience = Experience.INTERMEDIATE,
                        equipment: Set<String> = emptySet(), goal: String = "") =
        TrainingProfile(experience, date.minusDays(21), week, equipment = equipment,
            customGoal = goal, dailyLimit = 4)
    private fun activity(id: String, category: Category = Category.UPPER, level: Int = 1,
                         family: String = "family-" + id, type: String = "type-" + id,
                         gear: Set<String> = emptySet(), intensity: Intensity = Intensity.LOW,
                         eligible: Boolean = true, supervisor: Boolean = false,
                         tags: Set<String> = emptySet()) =
        ActivityMetadata(id, category, family, type, level, intensity, gear, "synthetic-test",
            supervisor, eligible, tags)
    private class FakeRepo(private val rows: List<ActivityMetadata>) : ActivityRepositoryInterface {
        override val revision: String = "synthetic-tests-v1"
        override fun all(): List<ActivityMetadata> = rows
    }
    private fun effort(day: Int, category: Category, rpe: Int, completed: Boolean = true,
                       interruption: Boolean = false) =
        EffortObservation(date.minusDays(day.toLong()), category, rpe, completed, interruption)
    private fun volume(id: String, daysAgo: Long, rpe: Int, sets: Int = 2,
                       unit: VolumeUnit = VolumeUnit.REPETITIONS, block: String = "one",
                       interrupted: Boolean = false) =
        VolumeObservation(id + daysAgo, date.minusDays(daysAgo), Category.UPPER, "a",
            "type-a", 1, unit, sets, 10, rpe, true, interrupted, block)
    private val meta get() = activity("a", type = "type-a")
    private val reference get() =
        VolumeProfile("a", VolumeUnit.REPETITIONS, 2, 10, 5, 20, 2, true)

    @Test fun fiveCategoriesAndRestAreStable() {
        assertEquals(listOf("tren_superior", "tren_central", "tren_inferior",
            "movilidad", "cardio"), CategoryMapper.codes)
        assertNull(CategoryMapper.day(5))
        assertEquals(Category.CENTRAL, CategoryMapper.day(1))
        assertTrue(DailyMissionPlanner.plan(date, profile(List(7) { 5 }),
            FakeRepo(listOf(meta)), emptyList()).ids.isEmpty())
    }
    @Test fun primaryGoalImprovesRankingWithoutBypassingEligibilityOrCreatingAnotherPool() {
        val dynamic = activity("curl", tags = setOf("role:accessory"))
            .copy(workUnit = VolumeUnit.REPETITIONS)
        val hold = activity("hold", tags = setOf("role:accessory"))
            .copy(workUnit = VolumeUnit.SECONDS)
        val unavailable = dynamic.copy(id = "machine", equipment = setOf("machine"))
        val cardio = activity("cardio", category = Category.CARDIO).copy(
            tags = setOf("role:conditioning"), workUnit = VolumeUnit.SECONDS)
        val p = profile().copy(primaryGoal = "strength", dailyLimit = 1)
        val repo = FakeRepo(listOf(hold, unavailable, cardio, dynamic))
        val chosen = DailyMissionPlanner.plan(date, p, repo, emptyList())
        assertEquals(listOf("curl"), chosen.ids)
        assertTrue(chosen.explanation.contains("objetivo principal"))
        assertEquals(listOf("curl"), DeterministicSelection.select(listOf(dynamic, hold), 1, "rotation",
            emptySet(), p.experience, 0, primaryGoal = p.primaryGoal).map { it.id })
        assertEquals(0, DeterministicSelection.goalScore(cardio, "strength", emptySet()))
        assertTrue(DeterministicSelection.goalScore(cardio, "endurance", emptySet()) > 24)
        assertEquals(0, DeterministicSelection.goalScore(dynamic, "general", emptySet()))
        assertEquals(55, DeterministicSelection.goalScore(dynamic.copy(tags = setOf("equilibrio")),
            "general", setOf("equilibrio")))
    }

    @Test fun restDoesNotQueryTheExternalCatalog() {
        val offline = object : ActivityRepositoryInterface {
            override val revision = "synthetic"
            override fun all(): List<ActivityMetadata> = error("Descanso no consulta actividades")
        }
        assertTrue(DailyMissionPlanner.plan(date, profile(List(7) { 5 }), offline, emptyList()).ids.isEmpty())
    }
    @Test fun historicalAliasesNeverRewriteIds() {
        assertEquals(Category.CENTRAL, CategoryMapper.normalize("tronco"))
        assertEquals(Category.CENTRAL, CategoryMapper.normalize("integrado"))
        assertEquals(Category.LOWER, CategoryMapper.normalize("piernas"))
        assertEquals(Category.MOBILITY, CategoryMapper.normalize("coordinacion"))
        assertEquals("a", meta.id)
    }
    @Test fun duplicatesAndBrokenRelationshipsAreRejected() {
        try { ActivityCatalogValidator.verify(listOf(meta, meta)); fail("duplicate") }
        catch (_: IllegalArgumentException) {}
        try {
            ActivityCatalogValidator.verify(listOf(activity("a", type = "common"),
                activity("b", category = Category.CARDIO, type = "common")))
            fail("cross-category type")
        } catch (_: IllegalArgumentException) {}
    }
    @Test fun equipmentSupervisionAndUnsupportedLevelsFailClosed() {
        val rows = listOf(activity("mat", gear = setOf("mat")), activity("blocked", eligible = false),
            activity("supervisor", supervisor = true), activity("zero", level = 0),
            activity("four", level = 4), activity("five", level = 5),
            activity("unknown", intensity = Intensity.UNKNOWN), activity("safe"))
        val result = DailyMissionPlanner.plan(date, profile(), FakeRepo(rows), emptyList())
        assertEquals(listOf("safe"), result.ids)
    }
    @Test fun declaredModesAndMachinesCompeteInOnePoolWithoutQuotas() {
        val rows = listOf(activity("body",gear=setOf("body")),activity("db1",gear=setOf("db")),
            activity("db2",gear=setOf("db")),activity("cable",gear=setOf("gym","cable")),
            activity("smith",gear=setOf("gym","smith")))
        val repo=FakeRepo(rows)
        val mixed=profile(equipment=setOf("db","body","gym","cable"))
        val selection=DailyMissionPlanner.plan(date,mixed,repo,emptyList()).ids
        assertEquals(setOf("body","db1","db2","cable"),selection.toSet())
        val priority=mapOf("db1" to 2000,"db2" to 1500)
        val two=DailyMissionPlanner.plan(date,mixed.copy(dailyLimit=2),repo,emptyList(),
            historicalPriority=priority).ids
        assertEquals(setOf("db1","db2"),two.toSet())
        assertEquals(setOf("body","cable"),DailyMissionPlanner.plan(date,
            mixed.copy(equipment=mixed.equipment-"db"),repo,emptyList()).ids.toSet())
    }
    @Test fun unknownGoalAndNegationHaveNoPositiveAffinity() {
        assertFalse(PersonalGoalInterpreter.interpret("Me gusta el ajedrez").recognized)
        assertFalse(PersonalGoalInterpreter.interpret("No quiero correr").recognized)
        assertEquals(setOf("caminar"), PersonalGoalInterpreter.interpret(
            "No deseo correr, pero quiero caminar").tags)
        assertEquals(setOf("movilidad"), PersonalGoalInterpreter.interpret("MOVILIDÁD").tags)
    }
    @Test fun unknownTextDoesNotInvalidateTheEffectiveProfile() {
        val p = profile()
        assertEquals(ProfileSignature.of(p), ProfileSignature.of(p.copy(customGoal = "Ajedrez")))
        assertEquals(setOf("carrera"), PersonalGoalInterpreter.interpret("Quiero correr y no bicicleta").tags)
        val repo = FakeRepo(listOf(meta.copy(displayName = "Registro sintético"), activity("b")))
        assertEquals(listOf(meta.id), repo.search("registro sintetico", Category.UPPER).map { it.id })
    }
    @Test fun writtenGoalChangesOnlyCompatibleOrder() {
        val rows = listOf(activity("z", tags = setOf("caminar")),
            activity("a", tags = setOf("bicicleta")), activity("blocked",
                gear = setOf("gym"), tags = setOf("caminar")))
        val plan = DailyMissionPlanner.plan(date,
            profile(goal = "Quiero caminar"), FakeRepo(rows), emptyList())
        assertEquals("z", plan.ids.first())
        assertFalse("blocked" in plan.ids)
    }
    @Test fun dailyPinIsStableAndProfileChangeInvalidates() {
        val rows = listOf(activity("a"), activity("b"))
        val repository = FakeRepo(rows)
        val p = profile()
        val a = DailyMissionPlanner.plan(date, p, repository, emptyList())
        val b = DailyMissionPlanner.plan(date, p, repository,
            listOf(effort(1, Category.UPPER, 10)), pinned = a)
        assertEquals(a, b)
        val changed = p.copy(equipment = setOf("mat"))
        val c = DailyMissionPlanner.plan(date, changed, repository, emptyList(), pinned = a)
        assertNotEquals(a.profileHash, c.profileHash)
    }
    @Test fun missingCompatibleActivitiesMeansEmptyMission() {
        val result = DailyMissionPlanner.plan(date, profile(),
            FakeRepo(listOf(activity("no", level = 5))), emptyList())
        assertTrue(result.ids.isEmpty())
        assertTrue(result.explanation.contains("No existen"))
    }
    @Test fun categoriesNeverShareEffort() {
        val records = listOf(effort(1, Category.CARDIO, 10))
        assertEquals(Adaptation.MAINTAIN,
            CategoryEffortPolicy.decide(records, date, Category.UPPER))
        assertEquals(Adaptation.RECOVER_ONE,
            CategoryEffortPolicy.decide(records, date, Category.CARDIO))
        assertEquals(Adaptation.MAINTAIN,
            CategoryEffortPolicy.decide(listOf(EffortObservation(
                date.minusDays(1), null, 10, true)), date, Category.CARDIO))
    }
    @Test fun eightReducesTwoNineReducesOneAndSimplifies() {
        val rows = (1..5).map { activity(it.toString(), level = if (it == 1) 1 else 2) }
        val repo = FakeRepo(rows)
        val p = profile()
        assertEquals(2, DailyMissionPlanner.plan(date, p, repo,
            listOf(effort(1, Category.UPPER, 8))).ids.size)
        val recovery = DailyMissionPlanner.plan(date, p, repo,
            listOf(effort(1, Category.UPPER, 9)))
        assertEquals(listOf("1"), recovery.ids)
    }
    @Test fun recentHighSignalOverridesLaterLowReadingWithinSameCategory() {
        val readings = listOf(effort(5, Category.UPPER, 9),
            effort(1, Category.UPPER, 2),
            effort(1, Category.CARDIO, 2))
        assertEquals(Adaptation.RECOVER_ONE,
            CategoryEffortPolicy.decide(readings, date, Category.UPPER))
        assertEquals(Adaptation.EQUIVALENT_VARIATION,
            CategoryEffortPolicy.decide(readings, date, Category.CARDIO))
    }
    @Test fun staleEffortIsIgnoredAfterTwentyOneDays() {
        assertEquals(Adaptation.MAINTAIN, CategoryEffortPolicy.decide(
            listOf(effort(22, Category.UPPER, 10)), date, Category.UPPER))
    }
    @Test fun weeklyReviewRequiresTwoCompletedDifferentDays() {
        val recent = listOf(effort(6, Category.UPPER, 2),
            effort(2, Category.UPPER, 2, completed = false))
        assertNotEquals(WeeklyDecision.EQUIVALENT_VARIATION,
            WeeklyCategoryChallengePolicy.review(recent, date, Category.UPPER))
        val complete = recent + effort(1, Category.UPPER, 3)
        assertEquals(WeeklyDecision.EQUIVALENT_VARIATION,
            WeeklyCategoryChallengePolicy.review(complete + effort(10, Category.UPPER, 5),
                date, Category.UPPER))
        assertEquals(WeeklyDecision.RECOVERY,
            WeeklyCategoryChallengePolicy.review(complete + effort(1, Category.UPPER, 9),
                date, Category.UPPER))
    }
    @Test fun checkpointDaysDoNotAdvanceByTimeAlone() {
        val p = profile().copy(experienceStart = date.minusDays(7))
        val result = TechnicalCheckpointPolicy.review(p, Category.UPPER, date,
            emptyList(), TechnicalPhase())
        assertEquals(TechnicalDecision.MAINTAIN, result.decision)
        assertEquals(0, result.phase.phase)
        assertEquals(TechnicalDecision.MAINTAIN,
            TechnicalCheckpointPolicy.review(p.copy(experienceStart = date.minusDays(8)),
                Category.UPPER, date, emptyList(), TechnicalPhase()).decision)
    }
    @Test fun checkpointsSevenFourteenTwentyOneAndPhaseCeiling() {
        val evidence = listOf(effort(6, Category.UPPER, 2), effort(1, Category.UPPER, 2),
            effort(15, Category.UPPER, 4))
        for (days in listOf(7L, 14L, 21L)) {
            val p = profile().copy(experienceStart = date.minusDays(days))
            val result = TechnicalCheckpointPolicy.review(p, Category.UPPER, date,
                evidence, TechnicalPhase())
            assertEquals(days, result.day)
            assertEquals(TechnicalDecision.ADVANCE_PHASE, result.decision)
            val atMax = TechnicalCheckpointPolicy.review(p, Category.UPPER, date,
                evidence, TechnicalPhase(2))
            assertEquals(TechnicalDecision.ROTATE_EQUIVALENT, atMax.decision)
            assertEquals(2, atMax.phase.phase)
        }
        assertEquals(0, MissionDifficultyMixPolicy.levelThreeTarget(Experience.BEGINNER, 2))
        assertEquals(60, MissionDifficultyMixPolicy.levelThreeTarget(Experience.INTERMEDIATE, 2))
        assertEquals(75, MissionDifficultyMixPolicy.levelThreeTarget(Experience.ADVANCED, 2))
    }
    @Test fun recurringWindowKeepsAnAbsoluteStartWithoutOpeningInConsolidation() {
        val start = date.minusDays(35)
        val window = TechnicalReviewCalendar.window(date,start)!!
        assertEquals(start.plusDays(28),window.cycleStart)
        assertEquals(date,window.startsAt)
        assertTrue(window.contains(date.plusDays(6)))
        assertFalse(window.contains(date.plusDays(7)))
        assertNull(TechnicalReviewCalendar.window(date.minusDays(1),start))
        assertNull(TechnicalReviewCalendar.window(start.minusDays(1),start))
        assertEquals(14,TechnicalReviewCalendar.window(date.plusDays(7),start)!!.milestone)
        assertEquals(21,TechnicalReviewCalendar.window(date.plusDays(14),start)!!.milestone)
        assertNull(TechnicalReviewCalendar.window(start.plusDays(56),start))
        assertEquals(start.plusDays(56),TechnicalReviewCalendar.window(start.plusDays(63),start)!!.cycleStart)
    }

    @Test fun milestoneRemainsAvailableThroughTheNextScheduledSessionOnlyOnce() {
        val p = profile().copy(experienceStart = date.minusDays(8))
        val evidence = listOf(effort(7, Category.UPPER, 2), effort(2, Category.UPPER, 2))
        val offered = TechnicalCheckpointPolicy.review(p, Category.UPPER, date, evidence, TechnicalPhase())
        assertEquals(TechnicalDecision.ADVANCE_PHASE, offered.decision)
        assertEquals(TechnicalDecision.MAINTAIN, TechnicalCheckpointPolicy.review(
            p, Category.UPPER, date.plusDays(1), evidence, offered.phase).decision)
    }

    @Test fun technicalMixUsesTargetsAndNeverRepeatsAnIndividual() {
        val rows = (1..10).flatMap { person ->
            (1..3).map { level -> activity("synthetic-$person-$level", level = level,
                family = "family-$person") }
        }
        val repository = FakeRepo(rows)
        val beginner = profile(experience = Experience.BEGINNER)
        val beginnerPlan = DailyMissionPlanner.plan(date, beginner, repository, emptyList())
        assertEquals(4, beginnerPlan.ids.size)
        assertTrue(beginnerPlan.ids.all { repository.byId(it)!!.technicalLevel <= 2 })
        val intermediate = profile().copy(dailyLimit = 7)
        for ((phase, count) in listOf(2, 3, 4).withIndex()) {
            val plan = DailyMissionPlanner.plan(date, intermediate, repository, emptyList(),
                phases = mapOf(Category.UPPER to TechnicalPhase(phase)))
            val chosen = plan.ids.map { repository.byId(it)!! }
            assertEquals(7, chosen.size)
            assertEquals(count, chosen.count { it.technicalLevel == 3 })
            assertEquals(7, chosen.map { it.id }.distinct().size)
        }
        val recovery = DailyMissionPlanner.plan(date, intermediate, repository, emptyList(),
            interruptions = listOf(SessionInterruption(date.minusDays(1), Category.UPPER)))
        assertEquals(1, recovery.ids.size)
        assertEquals(1, repository.byId(recovery.ids.single())!!.technicalLevel)
    }

    @Test fun weeklyEvidenceIgnoresOtherCategoriesAndDuplicateDates() {
        val recent = listOf(effort(6, Category.UPPER, 2), effort(2, Category.UPPER, 2))
        assertEquals(WeeklyDecision.WAIT, WeeklyCategoryChallengePolicy.review(
            recent + effort(20, Category.CARDIO, 5), date, Category.UPPER))
        val repeated = listOf(effort(20, Category.UPPER, 5)) + List(2) { effort(2, Category.UPPER, 2) }
        assertEquals(WeeklyDecision.INSUFFICIENT,
            WeeklyCategoryChallengePolicy.review(repeated, date, Category.UPPER))
        assertEquals(WeeklyDecision.RECOVERY, WeeklyCategoryChallengePolicy.review(
            recent, date, Category.UPPER, listOf(SessionInterruption(date.minusDays(1), Category.UPPER))))
    }

    @Test fun lowEffortRotatesOnlyEquivalentCompatibleVariantsAfterTwoDays() {
        val first = activity("synthetic-first", family = "f", type = "t", tags = setOf("caminar"))
        val sameType = first.copy(id = "synthetic-equivalent", tags = emptySet())
        val otherType = sameType.copy(id = "synthetic-other", typeId = "another")
        val higherIntensity = sameType.copy(id = "synthetic-higher", intensity = Intensity.MODERATE)
        val repository = FakeRepo(listOf(first, sameType, otherType, higherIntensity))
        val p = profile(goal = "Quiero caminar").copy(dailyLimit = 1)
        val dates = listOf(date.minusDays(6), date.minusDays(2))
        val records = dates.map { Participation(it, first.id, Category.UPPER, ParticipationStatus.COMPLETED) }
        val history = dates.map { EffortObservation(it, Category.UPPER, 2, true) }
        assertEquals(listOf(first.id), DailyMissionPlanner.plan(date, p, repository,
            history, participation = records).ids)
        val varied = DailyMissionPlanner.plan(date, p, repository,
            history + effort(12, Category.UPPER, 4), participation = records)
        assertEquals(listOf(sameType.id), varied.ids)
        assertEquals(mapOf(sameType.id to first.id), varied.equivalentFrom)
    }

    @Test fun rotationChangesAcrossVariationsAndKeepsAPinnedMission() {
        val rows = (1..12).map { activity("item-$it") }
        val repo = FakeRepo(rows)
        val p = profile()
        val choices = (0..15).map {
            DailyMissionPlanner.plan(date, p, repo, emptyList(), variation = "$it")
        }
        assertTrue(choices.map { it.ids.toSet() }.distinct().size > 1)
        assertEquals(choices.first(), DailyMissionPlanner.plan(date, p, repo, emptyList(),
            pinned = choices.first(), variation = "another"))
    }

    @Test fun routinesHaveValidDurationsStepsAndDeterministicVariants() {
        val pool = (1..12).map { activity("synthetic-" + it) }
        val repo = FakeRepo(pool)
        val req = RoutineRequest(Category.UPPER, 20, RoutineLevel.BASIC, date, "variation")
        val a = RoutineGenerator.generate(req, profile(), repo)
        assertEquals(a, RoutineGenerator.generate(req, profile(), repo))
        assertTrue(a.size in 1..6)
        assertTrue(a.all { it.ids.size == 4 })
        assertEquals(3, RoutineGenerator.generate(req.copy(duration = 10),
            profile(), repo).first().ids.size)
        assertEquals(6, RoutineGenerator.generate(req.copy(duration = 60),
            profile(), repo).first().ids.size)
        assertEquals(a.size, a.map { it.ids }.distinct().size)
    }
    @Test fun allDiscoveredProposalModeKeepsMoreThanSixWithoutRemovingTechnicalEligibility() {
        val allowed=(1..40).map{activity("eligible-$it")}
        val forbidden=(1..10).map{activity("blocked-$it",level=5)}
        val repo=FakeRepo(allowed+forbidden)
        val req=RoutineRequest(Category.UPPER,20,RoutineLevel.BASIC,date,"uncapped-discovery")
        val all=RoutineGenerator.generate(req,profile(),repo,maxProposals=null)
        assertTrue("distinct discovered options: ${all.size}",all.size>6)
        assertEquals(all.size,all.map{it.ids.sorted()}.distinct().size)
        assertTrue(all.all{row->row.ids.size==4&&row.ids.all{id->allowed.any{it.id==id}}})
        assertEquals(all,RoutineGenerator.generate(req,profile(),repo,maxProposals=null))
        assertTrue(RoutineGenerator.generate(req,profile(),repo).size<=6)
    }
    @Test fun routineGeneratorsCountTempoVariantsAsOneFamily() {
        for (category in Category.values()) {
            val rows=listOf(activity("variant-a",category=category,family="same-family"),
                activity("variant-b",category=category,family="same-family"),
                activity("variant-hard",category=category,family="same-family",level=3),
                activity("independent",category=category,family="independent-family"))
            val p=profile(week=List(7){category.ordinal},experience=Experience.BEGINNER)
                .copy(dailyLimit=2,mode="rutinas")
            val repo=FakeRepo(rows)
            val request=RoutineRequest(category,20,RoutineLevel.BASIC,date,"variants",2)
            val offers=RoutineGenerator.generate(request,p,repo)
            assertTrue(offers.isNotEmpty())
            assertTrue(offers.all{row->
                row.ids.size==2&&row.ids.mapNotNull{ id->rows.firstOrNull{it.id==id}?.familyId}.distinct().size==2
            })
            assertTrue(offers.all{it.ids.contains("independent")})
            val tempoOnly=FakeRepo(rows.take(3))
            assertTrue(RoutineGenerator.generate(request,p,tempoOnly).isEmpty())
            val routine=DailyMissionPlanner.plan(date,p,repo,emptyList())
            assertEquals(2,routine.ids.size)
            assertTrue(routine.ids.contains("independent"))
            assertEquals(1,routine.ids.count{it in setOf("variant-a","variant-b")})
            assertEquals(setOf("variant-a","variant-b"),
                DailyMissionPlanner.plan(date,p.copy(mode="misiones"),tempoOnly,emptyList()).ids.toSet())
        }
    }

    @Test fun explicitRoutineQuantityIsExactOrHasNoOffer() {
        val repo = FakeRepo((1..12).map { activity("synthetic-$it") })
        for (count in 5..10) {
            val request = RoutineRequest(Category.UPPER, 30, RoutineLevel.BASIC, date, "exact", count)
            val result = RoutineGenerator.generate(request, profile(), repo)
            assertTrue(result.isNotEmpty())
            assertTrue(result.all { it.ids.size == count && it.ids.toSet().size == count })
            assertTrue(RoutineGenerator.generate(request, profile(), repo) { it.ids.size < count }.isEmpty())
        }
    }
    @Test fun everyRoutineCategoryAcceptsTenDistinctIdsButRecoveryStillLimitsCount() {
        for(category in Category.values()){
            val repo=FakeRepo((1..12).map{activity("same-$it",category=category,family="family-$it")})
            val p=profile(week=List(7){category.ordinal}).copy(mode="rutinas",dailyLimit=10)
            val req=RoutineRequest(category,60,RoutineLevel.BASIC,date,"ten-variants",10)
            val offers=RoutineGenerator.generate(req,p,repo)
            assertTrue(category.code,offers.isNotEmpty())
            assertTrue(category.code,offers.all{it.ids.size==10&&it.ids.distinct().size==10})
            val recovery=RoutineGenerator.generate(req,p,repo,efforts=listOf(effort(1,category,9)))
            assertTrue(category.code,recovery.isNotEmpty())
            assertTrue(category.code,recovery.all{it.ids.size==1})
            val reduced=RoutineGenerator.generate(req,p,repo,efforts=listOf(effort(1,category,8)))
            assertTrue(category.code,reduced.isNotEmpty())
            assertTrue(category.code,reduced.all{it.ids.size==2})
            assertTrue(runCatching{req.copy(requestedCount=11)}.isFailure)
        }
    }

    @Test fun optionalRoutineDoesNotGiveUpWhenOnlyShorterListsFit() {
        val repo = FakeRepo((1..12).map { activity("synthetic-$it") })
        val request = RoutineRequest(Category.UPPER, 30, RoutineLevel.BASIC, date, "budget")
        val accepted = RoutineGenerator.generate(request, profile(), repo) { it.ids.size <= 3 }
        assertTrue(accepted.isNotEmpty())
        assertTrue(accepted.all { it.ids.size == 3 })
        assertEquals(accepted, RoutineGenerator.generate(request, profile(), repo) { it.ids.size <= 3 })
        assertTrue(RoutineGenerator.generate(request, profile(), repo) { false }.isEmpty())
    }
    @Test fun routineFiltersNeverUseHigherLevelsOrMissingGear() {
        val repo = FakeRepo(listOf(activity("one"), activity("three", level = 3),
            activity("gym", gear = setOf("gym"))))
        val proposals = RoutineGenerator.generate(
            RoutineRequest(Category.UPPER, 15, RoutineLevel.BASIC, date, "x"), profile(), repo)
        assertTrue(proposals.all { it.ids == listOf("one") })
    }
    @Test fun participationAndSummaryAreExplicitAndIdempotent() {
        val pending = Participation(date, "one", Category.UPPER, ParticipationStatus.PENDING)
        assertNull(ProgressSummary.calculate(listOf(pending)).percent)
        assertEquals("Sin datos suficientes", ProgressSummary.calculate(listOf(pending)).label)
        val done = pending.copy(status = ParticipationStatus.COMPLETED)
        val history = ProgressTrackingService.record(
            ProgressTrackingService.record(listOf(pending), done), done)
        assertEquals(1, history.size)
        assertEquals(100, ProgressSummary.calculate(history).percent)
        val skipped = pending.copy(variantId = "other", status = ParticipationStatus.SKIPPED)
        assertEquals(50, ProgressSummary.calculate(history + skipped + pending).percent)
    }
    @Test fun volumeRejectsMixedUnitsAndVariantInheritance() {
        val history = listOf(volume("a", 2, 2), volume("a", 9, 2))
        val other = history.map { it.copy(unit = VolumeUnit.SECONDS) }
        assertEquals(VolumeDecision.NO_HISTORY,
            VolumeProgressionEngine.review(date, meta, reference, other, "one").decision)
        assertEquals(VolumeDecision.NO_HISTORY,
            VolumeProgressionEngine.review(date, meta, reference, history, "new-block").decision)
    }
    @Test fun volumeUsesValidatedInitialReferenceOrNoData() {
        val empty = VolumeProgressionEngine.review(date, meta, reference, emptyList(), "one")
        assertEquals(VolumeDecision.NO_HISTORY, empty.decision)
        assertEquals(10, empty.reference)
        val unknown = VolumeProgressionEngine.review(date, meta, null, emptyList(), "one")
        assertNull(unknown.reference)
        assertEquals(VolumeDecision.GUIDED_REVIEW, unknown.decision)
    }
    @Test fun volumeOptionalIncreaseNeedsEvidenceAndConsent() {
        val history = listOf(volume("a", 8, 2), volume("a", 1, 2))
        val rec = VolumeProgressionEngine.review(date, meta, reference, history, "one")
        assertEquals(VolumeDecision.OPTIONAL_INCREASE, rec.decision)
        assertTrue(rec.optional)
        assertEquals(12, rec.reference)
        assertEquals(2, rec.sets)
        assertEquals(VolumeDecision.MAINTAIN, VolumeProgressionEngine.review(
            date, meta, reference, listOf(volume("a", 1, 1)), "one").decision)
    }
    @Test fun highEffortOrInterruptionStopsIncrease() {
        val low = listOf(volume("a", 9, 1), volume("a", 2, 2))
        val high = VolumeProgressionEngine.review(date, meta, reference, low, "one",
            listOf(effort(1, Category.UPPER, 9)))
        assertEquals(VolumeDecision.RECOVERY_PRIORITY, high.decision)
        assertEquals(VolumeDecision.PAUSED, VolumeProgressionEngine.review(date, meta,
            reference, low + volume("a", 1, 2, interrupted = true), "one").decision)
        assertEquals(VolumeDecision.REDUCE, VolumeProgressionEngine.review(date,
            meta, reference, low + volume("a", 1, 8), "one").decision)
    }
    @Test fun extraSetNeedsThreeDistinctLowEffortDaysSeparatedBySevenDays() {
        val history = listOf(volume("a", 12, 2), volume("a", 8, 3), volume("a", 2, 2))
        val rec = VolumeProgressionEngine.review(date, meta, reference, history, "one")
        assertEquals(VolumeDecision.REVIEW_EXTRA_SET, rec.decision)
        assertEquals(3, rec.sets)
        assertEquals(10, rec.reference)
        assertEquals(VolumeDecision.OPTIONAL_MINIMUM_ADJUSTMENT, VolumeProgressionEngine.review(
            date, meta, reference, history.take(2), "one").decision)
    }
    @Test fun volumeRespectsBoundsAndManualReview() {
        val capped = reference.copy(maximum = 10, initialValue = 10)
        assertEquals(VolumeDecision.MAINTAIN, VolumeProgressionEngine.review(date, meta,
            capped, listOf(volume("a", 7, 2), volume("a", 1, 2)), "one").decision)
        val manual = reference.copy(automaticReviewEligible = false)
        assertEquals(VolumeDecision.GUIDED_REVIEW,
            VolumeProgressionEngine.review(date, meta, manual,
                listOf(volume("a", 1, 2)), "one").decision)
    }
    @Test fun referenceResetPreservesOldRecords() {
        val history = listOf(volume("a", 1, 2))
        val newBlock = VolumeResetPolicy.block(Category.UPPER, "a",
            Experience.INTERMEDIATE, date)
        assertNotEquals("one", newBlock)
        assertEquals(1, history.size)
        assertEquals(VolumeDecision.NO_HISTORY,
            VolumeProgressionEngine.review(date, meta, reference, history, newBlock).decision)
    }
    @Test fun routinePointsAreOncePerLocalDate() {
        val first = RoutineParticipation.award(emptySet(), date, true)
        assertEquals(10, first.second)
        assertEquals(0, RoutineParticipation.award(first.first, date, true).second)
        assertEquals(0, RoutineParticipation.award(first.first, date.plusDays(1), false).second)
    }
    @Test fun monarchPreferenceOnlyChangesSafeOrdering() {
        val p = profile()
        val rows = listOf(activity("a"), activity("b"), activity("c"), activity("d"))
        val repo = FakeRepo(rows)
        val base = MonarchChallengePlanner.propose(date, true, p, repo, emptyList(),
            previousUsed = setOf("a"))
        val focused = MonarchChallengePlanner.propose(
            date, true, p, repo, emptyList(), listOf(Category.UPPER),
            previousUsed = setOf("a"))
        assertEquals(base.days.map { it.category }, focused.days.map { it.category })
        assertEquals(base.days.map { it.ids.toSet() }, focused.days.map { it.ids.toSet() })
        assertFalse("a" in focused.days.first().ids)
        assertTrue(focused.days.all { it.ids.size <= 2 })
        assertEquals(focused, MonarchChallengePlanner.propose(
            date, true, p, repo, emptyList(), listOf(Category.UPPER),
            previousUsed = setOf("a")))
    }
    @Test fun monarchNeedsConsentAndPreservesRest() {
        val p = profile(listOf(5, 0, 5, 0, 5, 0, 5))
        val repo = FakeRepo(listOf(meta))
        assertTrue(MonarchChallengePlanner.propose(date, false, p, repo,
            emptyList()).days.isEmpty())
        val plan = MonarchChallengePlanner.propose(date, true, p, repo, emptyList())
        assertEquals(5, plan.days.size)
        assertTrue(plan.days.first().ids.isEmpty())
        assertTrue(MonarchChallengePlanner.propose(date, true,
            profile(List(7) { 5 }), repo, emptyList()).days.isEmpty())
    }
    @Test fun sourceAndProfileHashesAreDeterministic() {
        val p = profile(goal = "Resistencia")
        assertEquals(ProfileSignature.of(p), ProfileSignature.of(p))
        assertNotEquals(ProfileSignature.of(p), ProfileSignature.of(p.copy(customGoal = "Caminar")))
        assertEquals(ProfileSignature.source(listOf(meta, activity("b"))),
            ProfileSignature.source(listOf(activity("b"), meta)))
    }
    @Test fun globalReviewDoesNotInventTrend() {
        val empty = EffortReviewEngine.review(date.minusDays(21), date, emptyList())
        assertNull(empty.average)
        assertEquals(1, empty.cycleDay)
        val withRating = EffortReviewEngine.review(date.minusDays(21), date,
            listOf(EffortObservation(date, null, 5, true), EffortObservation(date, Category.UPPER, 9, true)))
        assertEquals(5.0, withRating.average!!, 0.00001)
    }
}
