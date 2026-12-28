package com.huntersystem.app

import android.content.Intent
import android.os.Parcel
import android.os.SystemClock
import android.view.WindowManager
import androidx.lifecycle.Lifecycle
import androidx.test.core.app.ActivityScenario
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import androidx.test.uiautomator.By
import androidx.test.uiautomator.BySelector
import androidx.test.uiautomator.UiDevice
import androidx.test.uiautomator.UiObject2
import androidx.test.uiautomator.Until
import org.junit.Assert.*
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class NavigationResumeOnDeviceTest {
    private val instrument = InstrumentationRegistry.getInstrumentation()
    private val store: NativeStore get() = HunterRepository.get(instrument.targetContext)

    // Class-based ActivityScenario launch uses a launcher Intent (MAIN/LAUNCHER).
    // A new launcher task intentionally starts on the Panel; the fallback
    // checkpoint handles new non-launcher activities without a saved Bundle.
    private fun launchRecovery(): ActivityScenario<MainActivity> =
        launchAndKeepAwake(Intent(instrument.targetContext, MainActivity::class.java).setAction(Intent.ACTION_VIEW))

    private fun launchAndKeepAwake(intent:Intent?=null): ActivityScenario<MainActivity> =
        (if(intent==null) ActivityScenario.launch(MainActivity::class.java)
         else ActivityScenario.launch<MainActivity>(intent)).also(::keepScreenOn)

    private fun keepScreenOn(scenario:ActivityScenario<MainActivity>) {
        scenario.onActivity { activity ->
            activity.window.addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
        }
    }

    // Do not navigate through, or dump the contents of, a system surface.
    // Only look for app controls once the app is the foreground package.
    private fun locateInApp(device:UiDevice,selector:BySelector):UiObject2 {
        val pkg=instrument.targetContext.packageName
        check(device.wait(Until.hasObject(By.pkg(pkg)),10_000) &&
            device.currentPackageName==pkg) {"QA app not foreground; package=${device.currentPackageName}"}
        device.wait(Until.findObject(selector.pkg(pkg)),3_000)?.let{return it}
        repeat(12){
            check(device.currentPackageName==pkg) {"QA interrupted by another package: ${device.currentPackageName}"}
            device.swipe(device.displayWidth/2,device.displayHeight*3/4,
                device.displayWidth/2,device.displayHeight*2/5,30)
            device.wait(Until.findObject(selector.pkg(pkg)),900)?.let{return it}
        }
        check(device.currentPackageName==pkg) {"QA interrupted by another package: ${device.currentPackageName}"}
        error("Could not locate view inside QA app: $selector")
    }

    private fun checkpointRoutes(): List<String> =
        checkNotNull(NativeNavigationSnapshot.readForNextLaunch(instrument.targetContext))
            .getStringArrayList("stack").orEmpty().map { org.json.JSONObject(it).s("type") }

    private fun seed() {
        val s=store
        if(s.profile==null)s.saveProfile(obj(
            "name" to "QA reanudación", "age" to 30, "difficulty" to "basic",
            "trainingMode" to "routines", "equipment" to "body", "bodyAvailable" to true, "modalities" to arr(listOf("body")),
            "minutes" to 30, "restSeconds" to 60, "blockMode22" to "exercise",
            "weeklyCategories" to arr(List(7){2}),
            "weekPlan" to arr(List(7){"train"}),"weekFocus" to arr(List(7){"lower"})
        ))
    }

    @Test fun guidedRemainderSurvivesBackgroundAndRecreation() {
        seed()
        val s=store
        val date=today()
        val exercise=checkNotNull(s.catalog.byId.values.firstOrNull { e ->
            e.unit=="reps" && !e.recordsExternalLoad && s.catalog.classification(e.id)!=null && s.rules.compatible(e,s.adjusted())
        }) { "The QA profile must have a compatible exercise" }
        val generated=obj("id" to exercise.id,"sets" to 2,"target" to 10,"unit" to "reps")
        val another=checkNotNull(s.catalog.byId.values.firstOrNull { e ->
            e.id!=exercise.id && e.unit=="reps" && !e.recordsExternalLoad && s.catalog.classification(e.id)!=null && s.rules.compatible(e,s.adjusted())
        })
        s.customize(date,listOf(generated,obj("id" to another.id,"sets" to 1,"target" to 10,"unit" to "reps")),
            emptyList(),"Rutina de reanudación QA")
        val built=s.planner.steps(s.day(date),s.adjusted())
        assertEquals("exercise",built[0].s("kind"))
        assertEquals("The QA fixture must prescribe a nonzero target",10,built[0].i("target"))
        val lastSetIndex=built.indexOfLast{it.s("kind")=="exercise" && it.i("itemIndex")==built[0].i("itemIndex")}
        val restIndex=lastSetIndex+1
        assertEquals("rest",built[restIndex].s("kind"))
        val device=UiDevice.getInstance(instrument)
        fun locate(selector: BySelector): UiObject2 = locateInApp(device,selector)
        fun guideStep(index:Int)=By.text("Paso $index de ${built.size}")
        fun countSets()=s.logs.o(date).a("items").objects().sumOf{it.a("actual").objects().count{set->set.b("done")}}
        var expectedSeconds = -1
        launchAndKeepAwake().use{ scenario ->
            device.wait(Until.findObject(By.text("Ahora no").pkg(instrument.targetContext.packageName)), 2_000)
                ?.takeIf { device.currentPackageName==instrument.targetContext.packageName }?.click()
            locate(By.text("Ver rutina de hoy")).click()
            locate(By.textContains("MISIÓN SELECCIONADA"))
            locate(By.textContains("INICIAR SESIÓN GUIADA")).click()
            locate(guideStep(1))
            scenario.recreate()
            keepScreenOn(scenario)
            locate(guideStep(1))
            assertEquals("Recreation must not confirm any series",0,countSets())
            locate(By.text("Completar y registrar")).click()
            locate(guideStep(restIndex+1))
            assertEquals("Explicit completion records the two prescribed series",2,countSets())
            assertTrue(s.logs.o(date).a("items").getJSONObject(0).a("actual").objects().all { it.b("done") && it.i("value")==10 })
            locate(By.desc("Iniciar reloj")).click()
            locate(By.desc("Pausar reloj"))
            SystemClock.sleep(1_400)
            scenario.moveToState(Lifecycle.State.CREATED)
            val saved=s.state.o("guidedSessions").o(date).copyJson()
            assertEquals(restIndex,saved.i("index"))
            val seconds=saved.i("remaining")
            assertTrue("Clock must save a partially elapsed interval: $seconds",seconds in 1 until built[restIndex].i("seconds"))
            SystemClock.sleep(1_500)
            // A timing-only profile edit is for the next plan; it must not
            // rebuild the already-started sequence or lose its recorded work.
            instrument.runOnMainSync {
                s.saveProfile(checkNotNull(s.profile).copyJson().put("minutes",20).put("restSeconds",90))
            }
            assertEquals(saved.s("nativeSignature"),s.state.o("guidedSessions").o(date).s("nativeSignature"))
            assertEquals(2,countSets())
            scenario.moveToState(Lifecycle.State.RESUMED)
            keepScreenOn(scenario)
            locate(guideStep(restIndex+1))
            locate(By.desc("Reanudar reloj"))
            locate(By.text(guidedSessionClock(seconds)))
            scenario.recreate()
            keepScreenOn(scenario)
            locate(guideStep(restIndex+1))
            locate(By.desc("Reanudar reloj"))
            locate(By.text(guidedSessionClock(seconds)))
            assertEquals("Restoring navigation must not duplicate the series",2,countSets())
            expectedSeconds = seconds
        }
        // Close the Activity, then launch a NEW one (not recreate). There is
        // no saved-instance Bundle to fall back to, as on some phone launchers.
        assertEquals(listOf("mission","session"),checkpointRoutes().takeLast(2))
        launchRecovery().use {
            locate(guideStep(restIndex+1))
            locate(By.desc("Reanudar reloj"))
            locate(By.text(guidedSessionClock(expectedSeconds)))
            assertEquals("A cold launch must not duplicate a series",2,countSets())
            device.pressBack()
            locate(By.textContains("INICIAR SESIÓN GUIADA"))
        }
    }

    @Test fun missionWindowRestoresOnNewActivityAndStaysClosedWhenDismissed(){
        seed()
        val s=store
        val day=today()
        val exercise=checkNotNull(s.catalog.byId.values.firstOrNull { e ->
            s.catalog.classification(e.id)!=null && s.rules.compatible(e,s.adjusted())
        })
        s.customize(day,listOf(obj("id" to exercise.id,"sets" to 2,"reps" to 10)),
            emptyList(),"Ventana de misión QA")
        val device=UiDevice.getInstance(instrument)
        fun locate(selector: BySelector): UiObject2 = locateInApp(device,selector)
        val mission=By.textContains("MISIÓN SELECCIONADA")
        val dashboard=By.text("Ver rutina de hoy")
        launchAndKeepAwake().use{
            device.wait(Until.findObject(By.text("Ahora no").pkg(instrument.targetContext.packageName)), 2_000)
                ?.takeIf { device.currentPackageName==instrument.targetContext.packageName }?.click()
            locate(dashboard).click()
            locate(mission)
        }
        assertEquals("Mission route must be persisted after Activity finishes", "mission",checkpointRoutes().lastOrNull())
        launchRecovery().use{ scenario ->
            locate(mission)
            scenario.moveToState(Lifecycle.State.CREATED)
            scenario.moveToState(Lifecycle.State.RESUMED)
            keepScreenOn(scenario)
            locate(mission)
            device.pressBack()
            locate(dashboard)
        }
        assertTrue("Dismissal must persist an empty mission stack",checkpointRoutes().isEmpty())
        launchRecovery().use{
            locate(dashboard)
            assertFalse("An explicitly closed window must not reopen",device.hasObject(mission))
            // Leave a mission route saved again, to prove a genuine fresh
            // launcher task still honors the Panel-first policy.
            locate(dashboard).click()
            locate(mission)
        }
        assertEquals("mission",checkpointRoutes().lastOrNull())
        val launcherIntent=Intent(instrument.targetContext,MainActivity::class.java)
            .setAction(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_LAUNCHER)
        launchAndKeepAwake(launcherIntent).use{
            it.onActivity { activity ->
                assertTrue(NativeNavigationSnapshot.opensPanelOnNewLauncherTask(
                    activity.intent,false,activity.isTaskRoot))
            }
            locate(dashboard)
            assertFalse("A fresh launcher task starts on the Panel by design",device.hasObject(mission))
        }
    }

    @Test fun savedTaskBundleKeepsOptionalRoutineStackAndCursorButNotImportPayload(){
        seed()
        val original=NativeUi(store)
        val routine=obj("id" to "monarca-routine-qa","name" to "Rutina temporal")
        original.generated["home"]=listOf(routine)
        original.open("routine",obj("id" to routine.s("id")))
        original.open("session",obj("routineId" to routine.s("id")))
        val key="${today()}|${routine.s("id")}"
        original.optionalGuideCursors[key]=obj("index" to 2,"remaining" to 17)
        original.open("confirm-import",obj("blob" to "x".repeat(1_000_000)))
        val parcel=Parcel.obtain()
        try {
            parcel.writeBundle(NativeNavigationSnapshot.capture(original))
            assertTrue("Unsafe payload must not enter Binder state",parcel.dataSize()<40_000)
            parcel.setDataPosition(0)
            val restored=NativeUi(store)
            NativeNavigationSnapshot.restore(restored,checkNotNull(parcel.readBundle(javaClass.classLoader)))
            assertEquals(listOf("routine","session"),restored.stack.map{it.type})
            assertEquals("Rutina temporal",restored.routine(routine.s("id"))?.s("name"))
            assertEquals(2,restored.optionalGuideCursors[key]?.i("index"))
            assertEquals(17,restored.optionalGuideCursors[key]?.i("remaining"))
        } finally { parcel.recycle() }
    }
}
