package com.huntersystem.app

import com.huntersystem.app.planning.Adaptation
import com.huntersystem.app.planning.AutomaticTimedCount
import java.io.File
import org.junit.Assert.*
import org.junit.Test

class RoutineEvidenceBankTest {
    private val opened = mutableListOf<String>()
    private val bank = RoutineEvidenceBank({ File("src/main/assets",it).readText() },
        { opened+=it; File("src/main/assets",it).inputStream() })

    @Test fun searchReadsActualPassagesAndKeepsTheDecisionAllowlist() {
        val topics=setOf("descanso","variantes","metodos_avanzados","movilidad","frecuencia",
            "organizacion","tiempo","volumen","esfuerzo","carga")
        val hits=bank.search(topics,limit=10,scopes=setOf("general"))
        assertEquals(10,hits.size)
        assertTrue(hits.all{ it.passage.length>=80 && it.id.startsWith("PMC") })
        assertTrue(hits.first{it.topic=="descanso"}.passage.contains("rest",ignoreCase=true))
        assertTrue(hits.first{it.topic=="metodos_avanzados"}.actions.isEmpty())
        assertTrue(bank.forRoutine(16,"strength",false).isEmpty())
        val planning=bank.forRoutine(30,"muscle",true)
        assertTrue(planning.any{it.topic=="volumen"})
        assertTrue(planning.any{it.id=="BOOK_MHCC2019" && "prefer_main_patterns" in it.actions})
        assertTrue(planning.any{it.id=="THESIS_UNLP2016" && it.actions.isEmpty()})
        assertTrue(opened.any{it.endsWith("BOOK_MHCC2019.epub")})
        assertTrue(opened.any{it.endsWith("THESIS_UNLP2016.epub")})
        val manifest = org.json.JSONObject(File("src/main/assets/training_evidence/index.json").readText())
        assertEquals(10, manifest.a("documents").objects().count{it.s("format")=="epub"})
        val absent = RoutineEvidenceBank({ File("src/main/assets",it).readText() }, { null })
        assertTrue(absent.search(setOf("programacion")).isEmpty())
    }

    @Test fun automaticCountTriesAllSafeCountsWithoutBypassingRecovery() {
        val normal=AutomaticTimedCount.order(30,Adaptation.MAINTAIN)
        assertEquals(listOf(5,6,7,8,9,10,4,3,2,1),normal)
        assertEquals(setOf(1,2),AutomaticTimedCount.order(30,Adaptation.REDUCE_TWO,5).toSet())
        assertEquals(listOf(1),AutomaticTimedCount.order(60,Adaptation.RECOVER_ONE,7))
    }
}
