package com.huntersystem.app

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk=[35])
class OptionalRoutineExecutionTest {
    @Test fun independentRepeatedExercisePositionsDoNotMarkSkippedOrArchivedRows() {
        val item = obj("id" to "chair", "sets" to 2, "target" to 8, "unit" to "reps")
        val routine = obj("id" to "example", "items" to arr(listOf(item, item.copyJson(),
            item.copyJson().put("archived", true), item.copyJson().put("progressStatus", "SKIPPED"))))
        val selection = obj("signature" to OptionalRoutineExecution.signature(routine),
            "indices" to arr(listOf(-1, 1, 1, 2, 3, 90)))
        assertEquals(setOf(1), OptionalRoutineExecution.selectedIndices(selection, routine))
    }

    @Test fun changedPrescriptionDoesNotInheritOldCompletion() {
        val item = obj("id" to "chair", "sets" to 2, "target" to 8, "unit" to "reps")
        val routine = obj("id" to "example", "items" to arr(listOf(item)))
        val selection = obj("signature" to OptionalRoutineExecution.signature(routine), "indices" to arr(listOf(0)))
        val regenerated = routine.copyJson()
        regenerated.a("items").getJSONObject(0).put("target", 10)
        assertEquals(setOf(0), OptionalRoutineExecution.selectedIndices(selection, routine))
        assertTrue(OptionalRoutineExecution.selectedIndices(selection, regenerated).isEmpty())
        assertTrue(OptionalRoutineExecution.selectedIndices(null, routine).isEmpty())
    }
}
