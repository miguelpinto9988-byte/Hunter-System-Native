package com.huntersystem.app.planning

import org.junit.Assert.*
import org.junit.Test
import java.math.BigInteger
import java.time.LocalDate

class RoutineVarietyTest {
    private val date = LocalDate.of(2026, 12, 22)
    private val profile = TrainingProfile(Experience.INTERMEDIATE,date.minusDays(90),
        List(7){Category.UPPER.ordinal},mode="rutinas",equipment=setOf("body"),
        minutes=37,restrictions=setOf("limited"),primaryGoal="strength")

    private fun exercise(id:String,category:Category=Category.UPPER,level:Int=1,
                         gear:Set<String> = emptySet(), restriction:Set<String> = emptySet(),
                         intensity:Intensity=Intensity.LOW) =
        ActivityMetadata(id,category,"${category.code}-pattern","${category.code}-type",level,intensity,
            gear,"strength",false,true,tags=setOf("role:primary"),restrictionTags=restriction,
            workUnit=VolumeUnit.REPETITIONS)

    private fun repo(rows:List<ActivityMetadata>) = object : ActivityRepositoryInterface {
        override val revision = "test"
        override fun all()=rows
    }

    @Test fun diversityUsesIndividualIdsAndKeepsEveryValidOffer() {
        val offers=listOf("a|b|c", "a|b|d", "e|f|g", "a|c|h")
        val ranked=RoutineVariety.diversify(offers,emptyList()){it}
        assertEquals("a|b|c",ranked.first())
        assertEquals("e|f|g",ranked[1])
        assertEquals(offers.toSet(),ranked.toSet())
        val rows=listOf(exercise("variant-a").copy(familyId="family-a"),
            exercise("variant-b").copy(familyId="family-b"),exercise("variant-c").copy(familyId="family-c"))
        val req=RoutineRequest(Category.UPPER,20,RoutineLevel.INTERMEDIATE,date,"variants",3)
        val result=RoutineGenerator.generate(req,profile,repo(rows))
        assertTrue(result.isNotEmpty())
        assertEquals(rows.map{it.id}.toSet(),result.first().ids.toSet())
    }

    @Test fun variantsRemainAvailableWhileComparableFamiliesAreSpread() {
        val rows=listOf(exercise("a1").copy(familyId="a"),exercise("a2").copy(familyId="a"),
            exercise("b1").copy(familyId="b"))
        val selected=DeterministicSelection.select(rows,2,"seed",emptySet(),Experience.INTERMEDIATE,0)
        assertEquals(2,selected.map{it.familyId}.distinct().size)
        val offers=listOf("a1|a2", "a1|b1")
        val ranked=RoutineVariety.diversify(offers,emptyList(),{it.take(1)}){it}
        assertEquals(listOf("a1|b1","a1|a2"),ranked)
        assertEquals(2,DeterministicSelection.select(rows.take(2),2,"seed",emptySet(),Experience.INTERMEDIATE,0).size)
    }

    @Test fun customMinutesPreserveOriginalBoundsAndEveryMinuteIsSupported() {
        val known = mapOf(10 to 480L,15 to 780L,20 to 1080L,30 to 1620L,45 to 2580L,60 to 3300L)
        var previous=0L
        for(minutes in 10..60){
            val band=TrainingSessionCoordinator.durationBand(minutes)
            assertEquals(minutes*60L,band.last)
            assertTrue(band.first in previous..band.last)
            previous=band.first
            known[minutes]?.let { assertEquals(it,band.first) }
            assertTrue(AutomaticTimedCount.order(minutes,Adaptation.MAINTAIN).toSet()==(1..10).toSet())
            assertEquals(listOf(1),AutomaticTimedCount.order(minutes,Adaptation.RECOVER_ONE))
            assertEquals(setOf(1,2),AutomaticTimedCount.order(minutes,Adaptation.REDUCE_TWO).toSet())
            RoutineRequest(Category.UPPER,minutes,RoutineLevel.INTERMEDIATE,date,"minutes")
        }
        for (minutes in listOf(9,61,Int.MAX_VALUE)) {
            assertTrue(runCatching{RoutineRequest(Category.UPPER,minutes,RoutineLevel.BASIC,date,"invalid")}.isFailure)
        }
    }

    @Test fun explorationTraversesAllSmallCombinationsAndDoesNotOverflowLargeLibraries() {
        val groups=(0 until 8).map{listOf(it)}
        val found=RoutineVariety.explore(groups,3,"same",100).map { it.flatten() }.toList()
        assertEquals(56,found.size)
        assertEquals(56,found.toSet().size)
        assertEquals(found,RoutineVariety.explore(groups,3,"same",100).map{it.flatten()}.toList())
        assertNotEquals(found,RoutineVariety.explore(groups,3,"different",100).map{it.flatten()}.toList())
        assertTrue(RoutineVariety.choose(1164,10)>BigInteger.valueOf(Long.MAX_VALUE))
        val large=RoutineVariety.explore((0 until 1164).map{listOf(it)},10,"wide",36)
            .map{it.flatten()}.toList()
        assertEquals(36,large.distinct().size)
        assertTrue(large.all{it.size==10&&it.distinct().size==10})
    }

    @Test fun sustainableRepeatedGenerationPrefersUnseenEligibleCombinations() {
        val rows=(1..28).map { exercise("variant-$it").copy(familyId="family-$it") } + listOf(
            exercise("forbidden",gear=setOf("gym")),exercise("limited",restriction=setOf("limited")),
            exercise("too-complex",level=3),exercise("different",category=Category.LOWER),
            exercise("high",intensity=Intensity.HIGH))
        val catalog=repo(rows)
        val familyById=rows.associate{it.id to it.familyId}
        fun signature(ids:Iterable<String>)=RoutineVariety.signature(ids.map{familyById.getValue(it)})
        var recent=emptyList<String>()
        val all=mutableSetOf<String>()
        repeat(50){ index ->
            val request=RoutineRequest(Category.UPPER,37,RoutineLevel.INTERMEDIATE,date,"generation-$index",5)
            val offers=RoutineGenerator.generate(request,profile,catalog,recentCombinations=recent)
            assertTrue("generation $index",offers.isNotEmpty())
            assertTrue(offers.all{it.ids.size==5 && it.ids.distinct().size==5 &&
                it.ids.all{id->id.startsWith("variant-")}})
            val keys=offers.map{signature(it.ids)}
            assertEquals(keys.size,keys.toSet().size)
            assertTrue("generation $index has recently repeated combinations",keys.none{it in recent})
            recent=RoutineVariety.record(recent,keys)
            assertTrue(recent.size<=RoutineVariety.MAX_RECENT)
            all.addAll(keys)
        }
        println("HUNTER_CONTINUOUS_GENERATION=50 rounds, ${all.size} unique combinations")
        assertTrue(all.size>=200)
    }

    @Test fun finitePoolsAndRecoveryReturnValidFallbacksWithoutInventingExercises() {
        val rows=listOf(exercise("only-a").copy(familyId="family-a"),
            exercise("only-b").copy(familyId="family-b"),exercise("gym",gear=setOf("gym")),
            exercise("hard",level=3)))
        val catalog=repo(rows)
        val familyById=rows.associate{it.id to it.familyId}
        fun signature(ids:Iterable<String>)=RoutineVariety.signature(ids.map{familyById.getValue(it)})
        val req=RoutineRequest(Category.UPPER,25,RoutineLevel.INTERMEDIATE,date,"small",2)
        val a=RoutineGenerator.generate(req,profile,catalog)
        val history=a.map{signature(it.ids)}
        val b=RoutineGenerator.generate(req.copy(variation="new"),profile,catalog,recentCombinations=history)
        assertEquals(1,b.size)
        assertEquals(history,b.map{signature(it.ids)})
        val recover=RoutineGenerator.generate(req,profile,catalog,recentCombinations=history,
            efforts=listOf(EffortObservation(date.minusDays(1),Category.UPPER,9,true)))
        assertTrue(recover.isNotEmpty())
        assertTrue(recover.all{it.ids.size==1&&it.ids.first() in setOf("only-a","only-b")})
        assertTrue(RoutineGenerator.generate(req,profile,catalog,recentCombinations=history){false}.isEmpty())
        val cutoff=RoutineVariety.record((0..100).map{it.toString()},listOf("40","new"))
        assertEquals(RoutineVariety.MAX_RECENT,cutoff.size)
        assertEquals(listOf("40","new"),cutoff.takeLast(2))
    }

    @Test fun explorationIsCancellableAndPinnedPlansStayDeterministic() {
        val catalog=repo((1..30).map{exercise("variant-$it")})
        val req=RoutineRequest(Category.UPPER,20,RoutineLevel.INTERMEDIATE,date,"cancel",5)
        var calls=0
        val result=runCatching{
            RoutineGenerator.generate(req,profile,catalog,recentCombinations=listOf("variant-1"),
                checkpoint={ if(++calls==4) error("cancelled") }){false}
        }
        assertEquals("cancelled",result.exceptionOrNull()?.message)
        val pinned=DailyMissionPlanner.plan(date,profile,catalog,emptyList(),variation="first")
        assertEquals(pinned,DailyMissionPlanner.plan(date,profile,catalog,emptyList(),pinned=pinned,
            variation="after-many-generations"))
    }
}
