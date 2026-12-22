package com.huntersystem.app

import org.json.JSONArray
import org.junit.Assert.*
import org.junit.Test
import com.huntersystem.app.planning.RoutineVariety

class RoutineGenerationMemoryTest {
    @Test fun historyHasSeparateConfigurationsAndBoundedStorage() {
        val a=RoutineGenerationMemory.scope("profile","offline","upper",2,37,null,false,false,"general")
        val b=RoutineGenerationMemory.scope("profile","gym","upper",2,37,null,false,false,"general")
        val c=RoutineGenerationMemory.scope("profile","offline","upper",2,36,null,false,false,"general")
        assertEquals(3,setOf(a,b,c).size)
        assertTrue(RoutineGenerationMemory.recent("invalid JSON",a).isEmpty())
        var stored=RoutineGenerationMemory.updated(null,a,(1..100).map{"id-$it"})
        assertEquals(RoutineVariety.MAX_RECENT,RoutineGenerationMemory.recent(stored,a).size)
        stored=RoutineGenerationMemory.updated(stored,b,listOf("id-b"))
        assertEquals(listOf("id-b"),RoutineGenerationMemory.recent(stored,b))
        assertTrue(RoutineGenerationMemory.recent(stored,c).isEmpty())
        for(i in 1..30)stored=RoutineGenerationMemory.updated(stored,"scope-$i",listOf("plan-$i"))
        assertEquals(RoutineVariety.MAX_SCOPES,JSONArray(stored).length())
        assertTrue(RoutineGenerationMemory.recent(stored,a).isEmpty())
    }
}
