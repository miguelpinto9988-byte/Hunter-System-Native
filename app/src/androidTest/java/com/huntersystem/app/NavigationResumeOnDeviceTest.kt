package com.huntersystem.app

import android.content.Intent
import android.os.Parcel
import android.os.SystemClock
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

    private fun seed(claimNotice:Boolean=true) {
        val s=store
        if(s.profile==null)s.saveProfile(obj(
            "name" to "QA reanudación", "age" to 30, "difficulty" to "basic",
            "trainingMode" to "routines", "equipment" to "body", "bodyAvailable" to true, "modalities" to arr(listOf("body")),
            "minutes" to 30, "restSeconds" to 60, "blockMode22" to "exercise",
            "weeklyCategories" to arr(List(7){2}),
            "weekPlan" to arr(List(7){"train"}),"weekFocus" to arr(List(7){"lower"})
        ))
        // This suite tests the navigation stack, not the once-per-day welcome dialog.
        if(claimNotice)s.claimDailyMissionNotice(today())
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
        fun locate(selector: BySelector): UiObject2 {
            device.wait(Until.findObject(selector), 3_000)?.let{return it}
            repeat(12){
                device.swipe(device.displayWidth/4,device.displayHeight*7/10,
                    device.displayWidth/4,device.displayHeight/2,48)
                device.wait(Until.findObject(selector),900)?.let{return it}
            }
            val xml=java.io.ByteArrayOutputStream()
            runCatching{device.dumpWindowHierarchy(xml)}
            val base=java.io.File(instrument.targetContext.getExternalFilesDir(null),"hunter-qa")
            base.mkdirs()
            runCatching {
                device.takeScreenshot(java.io.File(base,"resume-failure.png"))
                java.io.File(base,"resume-failure.xml").writeBytes(xml.toByteArray())
            }
            error("Could not locate real view: $selector; UI=" + xml.toString("UTF-8").takeLast(14_000))
        }
        fun guideStep(index:Int)=By.text("Paso $index de ${built.size}")
        fun countSets()=s.logs.o(date).a("items").objects().sumOf{it.a("actual").objects().count{set->set.b("done")}}
        var expectedSeconds = -1
        ActivityScenario.launch<MainActivity>(Intent(instrument.targetContext,MainActivity::class.java)).use{ scenario ->
            // Start on the real Missions tab, independently of the dashboard card's scroll.
            locate(By.desc("Misiones")).click()
            locate(By.textContains("MISIÓN SELECCIONADA"))
            val startLabel=By.textContains("INICIAR SESIÓN GUIADA")
            locate(startLabel)
            // A node at the clipped bottom edge is "visible" to UI Automator.
            // Bring the full label clear of the navigation bar before tapping.
            repeat(8) {
                val b=device.findObject(startLabel)?.visibleBounds
                if(b==null||b.height()<22||b.centerY()>device.displayHeight*4/5){
                    device.swipe(device.displayWidth/4,device.displayHeight*7/10,
                        device.displayWidth/4,device.displayHeight*6/10,32)
                    device.waitForIdle(1_500)
                }
            }
            val start=checkNotNull(device.findObject(startLabel)).visibleBounds
            val base=java.io.File(instrument.targetContext.getExternalFilesDir(null),"hunter-qa")
            base.mkdirs()
            device.takeScreenshot(java.io.File(base,"before-guided-tap.png"))
            device.dumpWindowHierarchy(java.io.File(base,"before-guided-tap.xml"))
            check(device.click(start.centerX(),start.centerY()))
            checkNotNull(device.wait(Until.findObject(guideStep(1)),15_000)){
                device.takeScreenshot(java.io.File(base,"after-guided-tap.png"))
                device.dumpWindowHierarchy(java.io.File(base,"after-guided-tap.xml"))
                "Guided session did not open from label bounds $start"
            }
            scenario.recreate()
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
            locate(guideStep(restIndex+1))
            locate(By.desc("Reanudar reloj"))
            locate(By.text(guidedSessionClock(seconds)))
            scenario.recreate()
            locate(guideStep(restIndex+1))
            locate(By.desc("Reanudar reloj"))
            locate(By.text(guidedSessionClock(seconds)))
            assertEquals("Restoring navigation must not duplicate the series",2,countSets())
            expectedSeconds = seconds
        }
        // Close the Activity, then launch a NEW one (not recreate). There is
        // no saved-instance Bundle to fall back to, as on some phone launchers.
        ActivityScenario.launch<MainActivity>(Intent(instrument.targetContext,MainActivity::class.java)).use {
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
        fun locate(selector: BySelector): UiObject2 {
            device.wait(Until.findObject(selector), 3_000)?.let{return it}
            repeat(12){
                device.swipe(device.displayWidth/4,device.displayHeight*7/10,
                    device.displayWidth/4,device.displayHeight/2,48)
                device.wait(Until.findObject(selector),900)?.let{return it}
            }
            val xml=java.io.ByteArrayOutputStream()
            runCatching{device.dumpWindowHierarchy(xml)}
            val base=java.io.File(instrument.targetContext.getExternalFilesDir(null),"hunter-qa")
            base.mkdirs()
            runCatching {
                device.takeScreenshot(java.io.File(base,"resume-failure.png"))
                java.io.File(base,"resume-failure.xml").writeBytes(xml.toByteArray())
            }
            error("Could not locate real view: $selector; UI=" + xml.toString("UTF-8").takeLast(14_000))
        }
        val mission=By.textContains("MISIÓN SELECCIONADA")
        val dashboard=By.text("Ver rutina de hoy")
        ActivityScenario.launch<MainActivity>(Intent(instrument.targetContext,MainActivity::class.java)).use{
            locate(dashboard)
            // A sliver of the label can appear above the bottom navigation
            // while the screen is settling. Tap only after scrolling it into view.
            repeat(8) {
                val hit=device.findObject(dashboard)?.visibleBounds
                if(hit==null||hit.height()<22||hit.centerY()>device.displayHeight*4/5) {
                    device.swipe(device.displayWidth/4,device.displayHeight*7/10,
                        device.displayWidth/4,device.displayHeight*6/10,32)
                    device.waitForIdle(1_500)
                }
            }
            val start=checkNotNull(device.findObject(dashboard)).visibleBounds
            val path=java.io.File(instrument.targetContext.getExternalFilesDir(null),"hunter-qa")
            path.mkdirs()
            device.takeScreenshot(java.io.File(path,"before-mission-window-tap.png"))
            device.dumpWindowHierarchy(java.io.File(path,"before-mission-window-tap.xml"))
            check(device.click(start.centerX(),start.centerY()))
            checkNotNull(device.wait(Until.findObject(mission),15_000)){
                device.takeScreenshot(java.io.File(path,"after-mission-window-tap.png"))
                device.dumpWindowHierarchy(java.io.File(path,"after-mission-window-tap.xml"))
                "Mission window did not open from dashboard label $start"
            }
        }
        ActivityScenario.launch<MainActivity>(Intent(instrument.targetContext,MainActivity::class.java)).use{ scenario ->
            locate(mission)
            scenario.moveToState(Lifecycle.State.CREATED)
            scenario.moveToState(Lifecycle.State.RESUMED)
            locate(mission)
            device.pressBack()
            locate(dashboard)
        }
        ActivityScenario.launch<MainActivity>(Intent(instrument.targetContext,MainActivity::class.java)).use{
            locate(dashboard)
            assertFalse("An explicitly closed window must not reopen",device.hasObject(mission))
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
        original.tab = "plan"
        val launcher=Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_LAUNCHER)
        assertTrue(NativeNavigationSnapshot.opensPanelOnNewLauncherTask(launcher,false,true))
        assertFalse(NativeNavigationSnapshot.opensPanelOnNewLauncherTask(launcher,true,true))
        assertFalse(NativeNavigationSnapshot.opensPanelOnNewLauncherTask(launcher,false,false))
        assertFalse(NativeNavigationSnapshot.opensPanelOnNewLauncherTask(Intent(HunterAlarms.OPEN),false,true))
        assertFalse(NativeNavigationSnapshot.opensPanelOnNewLauncherTask(Intent(Intent.ACTION_VIEW),false,true))
        val onPanel=NativeUi(store)
        NativeNavigationSnapshot.restore(onPanel,NativeNavigationSnapshot.capture(original),restoreSavedRoute=false)
        assertEquals("home",onPanel.tab)
        assertTrue(onPanel.stack.isEmpty())
        assertEquals("Rutina temporal",onPanel.routine(routine.s("id"))?.s("name"))
        assertEquals(2,onPanel.optionalGuideCursors[key]?.i("index"))
        assertEquals(17,onPanel.optionalGuideCursors[key]?.i("remaining"))
        val parcel=Parcel.obtain()
        try {
            parcel.writeBundle(NativeNavigationSnapshot.capture(original))
            assertTrue("Unsafe payload must not enter Binder state",parcel.dataSize()<40_000)
            parcel.setDataPosition(0)
            val restored=NativeUi(store)
            NativeNavigationSnapshot.restore(restored,checkNotNull(parcel.readBundle(javaClass.classLoader)))
            assertEquals("plan",restored.tab)
            assertEquals(listOf("routine","session"),restored.stack.map{it.type})
            assertEquals("Rutina temporal",restored.routine(routine.s("id"))?.s("name"))
            assertEquals(2,restored.optionalGuideCursors[key]?.i("index"))
            assertEquals(17,restored.optionalGuideCursors[key]?.i("remaining"))
        } finally { parcel.recycle() }

        val frontDoor=Intent(instrument.targetContext,MainActivity::class.java)
            .setAction(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_LAUNCHER)
            .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        val device=UiDevice.getInstance(instrument)
        val uiField=MainActivity::class.java.getDeclaredField("ui").apply{isAccessible=true}
        ActivityScenario.launch<MainActivity>(frontDoor).use { scenario ->
            check(device.wait(Until.hasObject(By.descStartsWith("Panel")),30_000))
            scenario.onActivity { activity ->
                check(activity.isTaskRoot) {"The launcher must own a real root task"}
                val ui=uiField.get(activity) as NativeUi
                ui.tab="plan"
                ui.open("history",obj("date" to "2000-01-01"))
                ui.optionalGuideCursors[key]=obj("index" to 2,"remaining" to 17)
            }
            scenario.moveToState(Lifecycle.State.CREATED)
            scenario.moveToState(Lifecycle.State.RESUMED)
            scenario.onActivity { activity ->
                val ui=uiField.get(activity) as NativeUi
                assertEquals("plan",ui.tab)
                assertEquals("history",ui.stack.lastOrNull()?.type)
                activity.finishAndRemoveTask()
            }
        }
        ActivityScenario.launch<MainActivity>(frontDoor).use { scenario ->
            check(device.wait(Until.hasObject(By.descStartsWith("Panel")),30_000))
            scenario.onActivity { activity ->
                val ui=uiField.get(activity) as NativeUi
                assertEquals("home",ui.tab)
                assertTrue(ui.stack.isEmpty())
                assertEquals(2,ui.optionalGuideCursors[key]?.i("index"))
                assertEquals(17,ui.optionalGuideCursors[key]?.i("remaining"))
                println("Hunter QA: task removed then launcher opens Panel and preserves guide cursor")
            }
        }
    }

    @Test fun androidOverviewSwipeOpensPanelFromLauncherIcon() {
        seed()
        val device=UiDevice.getInstance(instrument)
        check(device.executeShellCommand("getprop ro.kernel.qemu").trim()=="1")
        val pkg=instrument.targetContext.packageName
        check(pkg.endsWith(".progressqa"))
        val launcher=Intent(instrument.targetContext,MainActivity::class.java)
            .setAction(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_LAUNCHER)
            .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        val panel=By.descStartsWith("Panel, seleccionada").pkg(pkg)
        val calendar=By.text("Selecciona una fecha").pkg(pkg)
        val label=instrument.targetContext.applicationInfo.loadLabel(instrument.targetContext.packageManager).toString()
        val card=By.res(java.util.regex.Pattern.compile(".*:id/(task|task_view)")).desc(label)
        val field=MainActivity::class.java.getDeclaredField("ui").apply{isAccessible=true}
        fun waitFor(selector:BySelector,label:String):UiObject2 {
            device.wait(Until.findObject(selector),20_000)?.let{return it}
            val output=java.io.File(instrument.targetContext.getExternalFilesDir(null),"hunter-qa")
            output.mkdirs()
            device.dumpWindowHierarchy(java.io.File(output,"android-overview-missing.xml"))
            error("Launcher QA failed at: $label")
        }
        ActivityScenario.launch<MainActivity>(launcher).use { scenario ->
            waitFor(panel,"initial Panel")
            scenario.onActivity {
                val ui=field.get(it) as NativeUi
                ui.tab="plan"
                ui.open("mission-calendar")
            }
            waitFor(calendar,"actual calendar overlay")
            device.pressHome()
            check(device.wait(Until.gone(calendar),12_000)) {"Home did not background Hunter"}
            device.pressRecentApps()
            waitFor(card,"Hunter card in Android overview").click()
            waitFor(calendar,"calendar preserved when returning through Android overview")
            device.pressRecentApps()
            waitFor(card,"card before dismiss gesture")
            var removed=false
            for(steps in listOf(12,8,16)){
                val task=device.findObject(card)?:break
                val b=task.visibleBounds
                val start=b.top+b.height()*2/3
                check(device.swipe(b.centerX(),start,b.centerX(),maxOf(8,b.top/2),steps))
                if(device.wait(Until.gone(card),4_000)){removed=true;break}
            }
            if(!removed){
                val output=java.io.File(instrument.targetContext.getExternalFilesDir(null),"hunter-qa").apply{mkdirs()}
                device.dumpWindowHierarchy(java.io.File(output,"android-overview-after-gesture.xml"))
                error("Overview still exposes the Hunter card after the swipe")
            }
            device.pressHome()
            val x=device.displayWidth/2
            device.swipe(x,device.displayHeight*9/10,x,device.displayHeight/5,34)
            waitFor(By.text(label),"Hunter icon in launcher drawer").click()
            waitFor(panel,"usable Panel after removing Hunter")
            check(!device.hasObject(calendar)) {"Calendar incorrectly resurfaced after task removal"}
            println("Hunter QA: physical overview swipe on emulator removed Hunter; launcher returned to Panel")
        }
    }

    @Test fun freshDailyNoticeDoesNotRestoreStaleOverlay() {
        seed(claimNotice=false)
        val context=instrument.targetContext
        val prefs=context.getSharedPreferences("hunter-daily-mission-notice",android.content.Context.MODE_PRIVATE)
        check(context.packageName.endsWith(".progressqa"))
        // Only this isolated day's notification claim is reset in the QA app;
        // no clocks or workout records are changed.
        check(prefs.edit().clear().commit())
        val old=NativeUi(store)
        old.tab="plan"
        old.open("mission-calendar")
        NativeNavigationSnapshot.saveForNextLaunch(context,old)
        val launch=Intent(context,MainActivity::class.java).setAction(Intent.ACTION_MAIN)
            .addCategory(Intent.CATEGORY_LAUNCHER).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        val device=UiDevice.getInstance(instrument)
        ActivityScenario.launch<MainActivity>(launch).use {
            if(device.wait(Until.findObject(By.text("Misiones de hoy")),35_000)==null) {
                val folder=java.io.File(context.getExternalFilesDir(null),"hunter-qa").apply{mkdirs()}
                val xml=java.io.File(folder,"launcher-daily-notice-missing.xml")
                device.dumpWindowHierarchy(xml)
                val uiField=MainActivity::class.java.getDeclaredField("ui").apply{isAccessible=true}
                it.onActivity { activity ->
                    val ui=uiField.get(activity) as? NativeUi
                    println("Hunter QA: missing daily notice; root=${activity.isTaskRoot}; action=${activity.intent.action}; categories=${activity.intent.categories}; tab=${ui?.tab}; stack=${ui?.stack?.map{row->row.type}}; claimed=${prefs.all}; log=${ui?.store?.logs?.has(today())}; guide=${ui?.store?.state?.o("guidedSessions")?.has(today())}; cardio=${MonarchCardioTimer.hasOngoingBlock()}")
                }
                val labels=Regex("""(?:text|content-desc)="([^"]+)"""").findAll(xml.readText())
                    .map{match->match.groupValues[1]}.distinct().take(30).joinToString(" | ")
                error("A legitimate first-unseen daily notice should still open; visible: $labels")
            }
            check(!device.hasObject(By.text("Selecciona una fecha")))
            device.pressBack()
            checkNotNull(device.wait(Until.findObject(By.descStartsWith("Panel, seleccionada")),20_000))
            println("Hunter QA: new daily notice preserved, stale calendar not restored")
        }
    }
}
