package com.huntersystem.app

import android.content.Context
import androidx.test.core.app.ApplicationProvider
import java.time.LocalDate
import org.junit.Assert.assertEquals
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [35])
class MonarchProgressReadTest {
    @Test fun keepsSeriesHistoryAndQuickCompletionsDistinctAcrossPeriods() {
        val context=ApplicationProvider.getApplicationContext<Context>()
        val s=NativeStore(context)
        val end=LocalDate.of(2040,2,29)
        val recent=end.minusDays(1).toString()
        val earlier=end.minusDays(23).toString()
        fun exercise(vararg done:Boolean) = obj("actual" to arr(done.map { obj("done" to it) }))
        s.state.put("logs",obj(
            end.toString() to obj("complete" to true,"kind" to "cardio"),
            recent to obj("complete" to true,"kind" to "strength","trainingGroup" to "lower",
                "items" to arr(listOf(exercise(true,true,false),exercise(false)))),
            end.minusDays(2).toString() to obj("complete" to false,"kind" to "strength",
                "items" to arr(listOf(exercise(true)))),
            earlier to obj("complete" to true,"kind" to "recovery","items" to arr(listOf(exercise(true,true,true)))),
            end.plusDays(1).toString() to obj("complete" to true,"kind" to "strength","items" to arr(listOf(exercise(true))))
        ))
        s.state.put("cycles",arr(listOf(obj("days" to arr(listOf(
            obj("date" to recent,"kind" to "strength"),obj("date" to earlier,"kind" to "recovery")
        ))))))
        val before=s.export()
        val week=MonarchAnalytics.calculate(s,7,end)
        assertEquals(3,week.loggedSets)
        assertEquals(2,week.loggedExercises)
        assertEquals(2,week.trainingDays)
        assertEquals(2,week.completed)
        assertEquals(1,week.quickCompletions)
        assertEquals(1,week.plannedCompleted)
        assertEquals(1,week.cardio)
        assertEquals("lower",week.buckets[5].trainingGroup)
        assertEquals(3,week.buckets.sumOf { it.sets })
        val month=MonarchAnalytics.calculate(s,30,end)
        assertEquals(6,month.loggedSets)
        assertEquals(3,month.loggedExercises)
        assertEquals(3,month.trainingDays)
        assertEquals(3,month.completed)
        assertEquals(1,month.quickCompletions)
        assertEquals(2,month.plannedCompleted)
        assertEquals(1,month.mobility)
        assertEquals(6,month.buckets.sumOf { it.sets })
        assertEquals(before,s.export())
    }
}
