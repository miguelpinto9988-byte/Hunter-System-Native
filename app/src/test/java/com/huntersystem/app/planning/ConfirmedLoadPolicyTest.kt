package com.huntersystem.app.planning

import java.time.LocalDate
import org.junit.Assert.*
import org.junit.Test

class ConfirmedLoadPolicyTest {
    private val today=LocalDate.of(2026,11,29)
    private fun session(days:Long, kg:Double?=10.0, reps:Double?=12.0, effort:Int?=2,
                        interrupted:Boolean=false)=ConfirmedLoadDay(today.minusDays(days),
        listOf(kg,kg),listOf(reps,reps),effort,interrupted)
    private fun review(vararg days:ConfirmedLoadDay, inventory:List<Double> = listOf(9.0,12.5,15.0),
                       ceiling:Double?=12.0, suppressed:Boolean=false)=
        ConfirmedLoadPolicy.reference(today,days.toList(),inventory,ceiling,suppressed)

    @Test fun doesNotTreatInventoryAsPerformedLoad() {
        assertEquals(LoadReference(null,null),review())
        assertEquals(LoadReference(null,null),review(session(2,kg=0.0),session(1,kg=null)))
    }
    @Test fun remembersActualAndSelectsSmallestDeclaredHigherStepOnly() {
        assertEquals(LoadReference(10.0,12.5),review(session(2),session(4)))
        assertEquals(LoadReference(10.0,null),review(session(2),session(4),inventory=listOf(9.0,10.0)))
    }
    @Test fun noIncreaseWithMissingRpePartialOrInconsistentSets() {
        val irregular = session(3).copy(loads=listOf(10.0,9.0))
        val partial = session(3).copy(repetitions=listOf(12.0,null))
        for (bad in listOf(session(3,effort=null),session(3,reps=11.0),session(3,kg=9.0),irregular,partial)) {
            assertNull(review(session(2),bad).candidateKg)
        }
    }
    @Test fun safetyAndDuplicateDatesOverrideAdvancement() {
        assertNull(review(session(2),session(3),session(4,effort=8)).candidateKg)
        assertNull(review(session(2),session(3),session(4,interrupted=true)).candidateKg)
        assertNull(review(session(2),session(3),session(3)).candidateKg)
        assertNull(review(session(2),session(3),suppressed=true).candidateKg)
        assertNull(review(session(2),session(3),ceiling=null).candidateKg)
        assertNull(review(session(22),session(23)).candidateKg)
    }
}
