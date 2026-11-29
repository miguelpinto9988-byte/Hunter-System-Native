package com.huntersystem.app

import com.huntersystem.app.planning.*
import java.time.LocalDate
import org.junit.Assert.*
import org.junit.Test

class NativeLoadReferencesTest {
    private val date = LocalDate.of(2026, 11, 29)
    private val db = Exercise(obj("id" to "db-test", "equipment" to "db", "unit" to "rep", "repRange19" to arr(listOf(8,12))))
    private val gym = Exercise(obj("id" to "gym-test", "equipment" to "gym", "unit" to "rep", "repRange19" to arr(listOf(8,12))))
    private val body = Exercise(obj("id" to "body-test", "equipment" to "body", "unit" to "rep"))
    private fun log(exercise:Exercise, label:String?, kg:Double=10.0):org.json.JSONObject {
        val set = obj("done" to true,"value" to 12,"kg" to kg)
        NativeLoadReferences.record(set,exercise,label,if (label==null) null else kg+2.5)
        return obj("complete" to true,"items" to arr(listOf(obj("id" to exercise.id,"sets" to 1,"actual" to arr(listOf(set))))))
    }
    private fun reference(ex:Exercise, stored:org.json.JSONObject, label:String, effort:List<EffortObservation> = emptyList())=
        NativeLoadReferences.review(stored,date.toString(),obj(),ex,label,effort,Category.UPPER,false)

    @Test fun oldKgRemainsUnchangedAndDoesNotBecomeConfirmed() {
        val old = log(db,null)
        val history = obj(date.minusDays(1).toString() to old)
        val before = history.toString()
        assertNull(reference(db,history,"").rememberedKg)
        assertEquals(before,history.toString())
        assertTrue(old.a("items").getJSONObject(0).a("actual").getJSONObject(0).n("kg")==10.0)
        assertNull(NativeLoadReferences.context(body,"anything"))
    }
    @Test fun machineAndExerciseAreKeptSeparate() {
        val history = obj(date.minusDays(1).toString() to log(gym,"Polea A"))
        assertEquals(10.0,reference(gym,history,"  POLEA A ").rememberedKg ?: 0.0,0.0)
        assertNull(reference(gym,history,"Polea B").rememberedKg)
        assertNull(reference(db,history,"").rememberedKg)
    }
    @Test fun onlyExplicitRpeForTheCategoryCanUnlockTheNextStep() {
        val dates=listOf(date.minusDays(1),date.minusDays(3))
        val history=obj(*dates.map { it.toString() to log(db,"") }.toTypedArray())
        assertNull(reference(db,history,"",dates.map{EffortObservation(it,null,2,true)}).candidateKg)
        assertEquals(12.5,reference(db,history,"",dates.map{EffortObservation(it,Category.UPPER,2,true)}).candidateKg ?: 0.0,0.0)
    }
}
