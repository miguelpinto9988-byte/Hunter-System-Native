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

    @Test fun partialPublicationUsesOnlyAcceptedMeasuredRowsBeforeCompletion()=runBlocking {
        val first=row("first",3,720,true)
        val second=row("second",5,1650,false)
        val updates=mutableListOf<List<JSONObject>>()
        val result=collectRoutineBatch(30,true,false,listOf(3,5),5,"seed",emptyList(),
            budgetMillis=1_000,quickPreview=true,onProgress={updates+=it}) { count,_,_,_,accept ->
            if(count==3){
                accept(row("over",3,2000,false))
                accept(first)
                assertEquals(listOf("mock-first"),updates.first().map{it.s("id")})
                listOf(first)
            }else{
                accept(second);listOf(second)
            }
        }
        assertEquals(2,result.offers.size)
        assertEquals("mock-second",result.offers.first().s("id"))
        assertTrue(updates.flatten().none{it.s("id")=="mock-over"})
    }

    @Test fun originalAutomaticPathFirstRetainsAllDiscoveredWithoutSixCardCap()=runBlocking {
        val direct=(1..9).map{row("original-$it",8,1740-it*5,false)}
        val invoked=mutableListOf<Int?>()
        val batch=collectRoutineBatch(30,true,false,listOf(5,4,6,8),5,"original",emptyList(),budgetMillis=1_000) {
                count,seed,_,shortfall,accepted ->
            invoked+=count
            if(count==null){
                assertEquals("original",seed)
                assertFalse(shortfall)
                accepted(row("examined",7,1800,false))
                direct.forEach(accepted)
                direct
            }else{
                assertTrue(shortfall)
                val row=row("count-$count",count,1700,false)
                accepted(row);listOf(row)
            }
        }
        assertEquals(null,invoked.first())
        assertEquals(listOf<Int?>(null,5,4,6),invoked)
        assertEquals(13,batch.offers.size)
        assertTrue(batch.offers.map(::generatedExerciseSignature).containsAll(direct.map(::generatedExerciseSignature)))
        assertEquals(batch.offers.size,batch.offers.map(::generatedExerciseSignature).distinct().size)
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
        assertEquals(listOf<Int?>(null,5,4),invoked)
        assertEquals(4,batch.offers.size)
        assertFalse(batch.offers.first().b("coordinatedTimeLimitedByDose"))
        assertEquals(setOf(4,5,6),batch.offers.map{it.a("items").length()}.toSet())
        assertEquals(4,batch.offers.map(::generatedExerciseSignature).distinct().size)
    }

    @Test fun tempoVariantsOfTheSameExerciseCollapseAcrossRoutineOptions()=runBlocking {
        fun variant(first:String,second:String,seconds:Int)=row(first,2,seconds,false).put("items",arr(listOf(
            obj("id" to first),obj("id" to second))))
        val base=variant("hinge","row",1700)
        val slow=variant("hinge-slow","row",1760)
        val familyOf:(String)->String={id->if(id.startsWith("hinge"))"hinge" else id}
        val batch=collectRoutineBatch(30,true,false,listOf(2),2,"tempo",emptyList(),
            budgetMillis=1_000,familyOf=familyOf) { _,_,_,_,accepted ->
            accepted(base);accepted(slow);listOf(base,slow)
        }
        assertEquals(1,batch.offers.size)
        assertEquals("hinge|row",generatedExerciseSignature(batch.offers.single(),familyOf))
    }
}
