package com.huntersystem.app

import kotlinx.coroutines.delay
import kotlinx.coroutines.runBlocking
import org.json.JSONObject
import org.junit.Assert.*
import org.junit.Test

class RoutineBatchSearchTest {
    private fun row(prefix:String,count:Int,seconds:Int,shortfall:Boolean)=obj(
        "id" to "mock-$prefix","coordinatedSeconds" to seconds,"coordinatedTimeLimitedByDose" to shortfall,
        "items" to arr((1..count).map{obj("id" to "$prefix-$it")})
    )

    @Test fun originalAutomaticSixIsReturnedUnchangedWithOnlyOneProbe()=runBlocking {
        val direct=(1..6).map{row("original-$it",8,1740-it*5,false)}
        val invoked=mutableListOf<Int?>()
        val batch=collectRoutineBatch(30,true,false,listOf(5,4,6,8),5,"original",emptyList(),budgetMillis=1_000) {
                count,seed,_,shortfall,accepted ->
            invoked+=count
            assertEquals("original",seed)
            assertFalse(shortfall)
            // Other individually accepted candidates may have been examined
            // by the planner, but preserve its authoritative final six.
            accepted(row("examined",5,1800,false))
            direct.forEach(accepted)
            direct
        }
        assertEquals(listOf<Int?>(null),invoked)
        assertEquals(direct.map{it.toString()},batch.offers.map{it.toString()})
        assertFalse(batch.timedOut)
    }

    @Test fun collectsAllAcceptedBeforeTimeoutAndRejectsDuplicateOrOverBudget()=runBlocking {
        val invoked=mutableListOf<Int?>()
        val batch=collectRoutineBatch(30,true,false,listOf(5,4,6),5,"seed",emptyList(),budgetMillis=150) {
                count,_,_,_,accepted ->
            invoked+=count
            if(count==5){
                accepted(row("a",5,720,true))
                accepted(row("b",5,900,true))
                accepted(row("b",5,900,true)) // same real exercise signature
                accepted(row("unsafe",5,1900,false)) // above available time
                delay(200) // even if this search never finishes, preserve valid rows
            }
            emptyList<JSONObject>()
        }
        assertEquals(2,batch.offers.size)
        assertTrue(batch.timedOut)
        assertEquals(2,batch.offers.map(::generatedExerciseSignature).distinct().size)
    }

    @Test fun searchesSeveralCountsAndPrefersExactWithoutThrowingAwayEveryShorterOption()=runBlocking {
        val invoked=mutableListOf<Int?>()
        val batch=collectRoutineBatch(30,true,false,listOf(5,4,6),5,"seed",emptyList(),budgetMillis=1_000) {
                count,_,_,_,accepted ->
            invoked+=count
            val output=when(count){
                5->listOf(row("a",5,720,true),row("b",5,900,true))
                4->listOf(row("c",4,1100,true))
                6->listOf(row("d",6,1700,false))
                else->listOf(row("e",6,1780,false))
            }
            output.forEach(accepted)
            output
        }
        assertTrue(invoked.containsAll(listOf(5,4,6,null)))
        assertEquals(5,batch.offers.size)
        assertFalse(batch.offers.first().b("coordinatedTimeLimitedByDose"))
        assertEquals(setOf(4,5,6),batch.offers.map{it.a("items").length()}.toSet())
        assertEquals(5,batch.offers.map(::generatedExerciseSignature).distinct().size)
    }
}
