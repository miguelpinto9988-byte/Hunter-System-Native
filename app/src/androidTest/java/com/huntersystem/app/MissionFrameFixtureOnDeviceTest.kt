package com.huntersystem.app

import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class MissionFrameFixtureOnDeviceTest {
    @Test fun seedDashboardWithRealRoutine() {
        val context = InstrumentationRegistry.getInstrumentation().targetContext
        val args = InstrumentationRegistry.getArguments()
        check(context.getSharedPreferences("hunter_frame_qa", 0).edit().putBoolean(
            "freeze_comets", args.getString("freeze_comets") == "true"
        ).putBoolean("isolate_comet_content", args.getString("isolate_comet_content") == "true").commit())
        val store = HunterRepository.get(context)
        store.saveProfile(obj(
            "name" to "QA fotogramas", "age" to 30, "difficulty" to "basic",
            "trainingMode" to "routines", "equipment" to "body", "bodyAvailable" to true,
            "modalities" to arr(listOf("body")), "minutes" to 30, "restSeconds" to 60,
            "weeklyCategories" to arr(List(7) { 2 }), "weekPlan" to arr(List(7) { "train" }),
            "weekFocus" to arr(List(7) { "lower" })
        ))
        val date = today()
        val exercise = checkNotNull(store.catalog.byId.values.firstOrNull {
            store.catalog.classification(it.id) != null && store.rules.compatible(it, store.adjusted())
        })
        store.customize(date, listOf(obj("id" to exercise.id, "sets" to 2, "reps" to 10)),
            emptyList(), "Ventana de misión QA")
        check(store.day(date).a("items").length() > 0)
        store.claimDailyMissionNotice(date)
        NativeNavigationSnapshot.saveForNextLaunch(context, NativeUi(store))
    }
}
