package com.huntersystem.app

import android.os.SystemClock
import androidx.test.core.app.ActivityScenario
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import androidx.test.uiautomator.By
import androidx.test.uiautomator.BySelector
import androidx.test.uiautomator.UiDevice
import androidx.test.uiautomator.Until
import java.time.YearMonth
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class MissionCalendarOnDeviceTest {
    @Test fun opensRealCalendarAndBrowsesMonths() = runSavedProfile("calendar")
    @Test fun rendersProgressAndSwitchesGraph() = runSavedProfile("progress")
    @Test fun createsUpdatesCompletesAndDeletesGoal() = runSavedProfile("goals")

    @Test fun measuresAnalyticsWithSyntheticHistory() {
        val instrumentation = InstrumentationRegistry.getInstrumentation()
        val store = HunterRepository.get(instrumentation.targetContext)
        store.saveProfile(obj(
            "name" to "QA historial sintético", "age" to 30, "difficulty" to "basic",
            "trainingMode" to "missions", "equipment" to "body", "bodyAvailable" to true,
            "modalities" to arr(listOf("body")), "minutes" to 30, "restSeconds" to 60,
            "weeklyCategories" to arr(List(7) { 0 }), "weekPlan" to arr(List(7) { "train" }),
            "weekFocus" to arr(List(7) { "upper" })
        ))
        val first=store.log(today())
        check(first.a("items").length()>0)
        first.a("items").objects().forEachIndexed { index,row ->
            store.completeGuidedExercise(today(),index,row.s("id"),confirmedKg=null)
        }
        check(store.finishWithSurvey(today(),ProgressSurveyAnswer(overall=5)))
        val sample=store.logs.getJSONObject(today()).copyJson()
        store.logs.remove(today())
        // Time the exact builders, not frame time/recomposition. Do not save the synthetic history.
        val todayDate=java.time.LocalDate.parse(today())
        instrumentation.runOnMainSync {
            val logs=store.logs
            val inserted=mutableListOf<String>()
            try {
                for (offset in 1L..730L) {
                    val date=todayDate.minusDays(offset).toString()
                    if (!logs.has(date)) {
                        logs.put(date,sample.copyJson().put("date",date))
                        inserted.add(date)
                    }
                }
                val rt=Runtime.getRuntime()
                fun usedHeap()=rt.totalMemory()-rt.freeMemory()
                fun measure(label:String, expected:Int, calculation:()->Int) {
                    val before=usedHeap()
                    val times=(1..6).map {
                        val started=SystemClock.elapsedRealtimeNanos()
                        val result=calculation()
                        val elapsed=(SystemClock.elapsedRealtimeNanos()-started)/1_000_000.0
                        check(result==expected) { "$label expected $expected, got $result" }
                        elapsed
                    }
                    val warm=times.drop(1).sorted()
                    val last=usedHeap()
                    println("Hunter QA: historial 730, $label llamadas=${times.size} primera_ms=${times.first()} mediana_ms=${warm[2]} heap_delta_bytes=${last-before}")
                }
                check(logs.length()==730)
                measure("resumen",730) { store.stats().i("days") }
                val xpBefore=store.stats().i("xp")
                measure("XP del encabezado",xpBefore) { store.hunterXp() }
                val previousLedger=store.state.optJSONObject("hunterXpV1")?.copyJson()
                try {
                    val rankBefore=RankXp.rank(xpBefore)
                    val changedXp=if(rankBefore=="S") 0 else Int.MAX_VALUE
                    store.restoreHunterXp(obj("baseline" to changedXp))
                    check(store.hunterXp()==changedXp)
                    check(RankXp.rank(store.hunterXp())!=rankBefore)
                    check(RankXp.rank(store.hunterXp())==RankXp.rank(store.stats().i("xp")))
                } finally {
                    store.restoreHunterXp(previousLedger)
                }
                for (period in listOf(7,30,90)) {
                    // No entry for today; the period includes today.
                    measure("gráfica $period días",period-1){ MonarchAnalytics.calculate(store,period).completed }
                }
            } finally {
                inserted.forEach { logs.remove(it) }
            }
        }
    }

    private fun runSavedProfile(section: String) {
        val instrumentation = InstrumentationRegistry.getInstrumentation()
        val device = UiDevice.getInstance(instrumentation)
        fun logStartup() {
            device.executeShellCommand("logcat -d -s HunterStartup:I").lineSequence()
                .filter { it.contains("HunterStartup") }.toList().takeLast(18).forEach {
                    println("Hunter QA: $it")
                }
        }
        fun find(selector:BySelector, timeout:Long = 8_000):androidx.test.uiautomator.UiObject2 {
            val until=SystemClock.elapsedRealtime()+timeout
            var dismissedLauncher=false
            while(SystemClock.elapsedRealtime()<until) {
                device.wait(Until.findObject(selector),1_000)?.let { return it }
                if(!dismissedLauncher &&
                    device.hasObject(By.text("Pixel Launcher isn't responding"))) {
                    val close=device.findObject(By.text("Close app"))
                    if(close!=null) {
                        close.click()
                        dismissedLauncher=true
                        println("Hunter QA: dismissed emulator launcher dialog only")
                    }
                }
            }
            val base=java.io.File(instrumentation.targetContext.getExternalFilesDir(null),"hunter-qa")
            base.mkdirs()
            device.takeScreenshot(java.io.File(base,"calendar-missing-view.png"))
            val state=java.io.File(base,"calendar-missing-view.xml")
            device.dumpWindowHierarchy(state)
            val labels=Regex("(?:text|content-desc)=\"([^\"]+)\"").findAll(state.readText())
                .map { it.groupValues[1] }.distinct().take(35).joinToString(" | ")
            logStartup()
            error("Missing view: $selector; visible labels: $labels")
        }
        // Measure before any test helper opens the application repository.
        val coldStart=SystemClock.elapsedRealtime()
        ActivityScenario.launch(MainActivity::class.java).use {
            find(By.text("PASO 1 DE 4"),45_000)
            println("Hunter QA: arranque sin perfil en "+(SystemClock.elapsedRealtime()-coldStart)+" ms")
        }
        val store = HunterRepository.get(instrumentation.targetContext)
        store.saveProfile(obj(
            "name" to "QA calendario", "age" to 30, "difficulty" to "basic",
            "trainingMode" to "missions", "equipment" to "body", "bodyAvailable" to true,
            "modalities" to arr(listOf("body")), "minutes" to 30, "restSeconds" to 60,
            "weeklyCategories" to arr(List(7) { 0 }), "weekPlan" to arr(List(7) { "train" }),
            "weekFocus" to arr(List(7) { "upper" })
        ))
        store.claimDailyMissionNotice(today())
        // Build a first completed session, then place that persisted record
        // on the previous day to exercise reopening with real training data.
        val first=store.log(today())
        val initial=first.a("items").objects()
        check(initial.isNotEmpty()) {"Expected a first session in this fixture"}
        initial.forEachIndexed { index,row ->
            store.completeGuidedExercise(today(),index,row.s("id"),confirmedKg=null)
        }
        check(store.finishWithSurvey(today(),ProgressSurveyAnswer(overall=5)))
        val yesterday=java.time.LocalDate.now().minusDays(1).toString()
        val recorded=store.logs.getJSONObject(today()).copyJson().put("date",yesterday)
            .put("finishedAt",java.time.LocalDate.parse(yesterday).atStartOfDay(java.time.ZoneId.systemDefault()).toInstant().toString())
        store.logs.remove(today())
        store.logs.put(yesterday,recorded)
        if (section == "progress") {
            val older = java.time.LocalDate.parse(today()).minusDays(14)
            store.logs.put(older.toString(), recorded.copyJson().put("date", older.toString())
                .put("finishedAt", older.atStartOfDay(java.time.ZoneId.systemDefault()).toInstant().toString()))
        }
        // Model a date or profile change, not a fast path using a cached weekly plan.
        val currentWeek=store.state.a("cycles").objects().maxByOrNull { it.s("start") }
            ?: error("The saved test profile did not produce a weekly cycle")
        currentWeek.remove("nativeKey")
        store.save()
        // Programmatic setup bypasses the real profile screen's close action.
        // Make the fixture reflect a saved profile whose onboarding was closed.
        NativeNavigationSnapshot.saveForNextLaunch(instrumentation.targetContext,NativeUi(store))
        // Drop only the in-memory store in this isolated emulator test.
        // The profile file stays intact so MainActivity reopens it on launch.
        HunterRepository::class.java.getDeclaredField("instance").apply {
            isAccessible=true
            set(null,null)
        }
        // On Monday, model the previous Sunday's saved profile with an actual
        // missing current-week cycle rather than just an invalid cache key.
        val monday=java.time.LocalDate.parse(today()).with(java.time.DayOfWeek.MONDAY)
        val rollover=java.time.LocalDate.parse(yesterday).isBefore(monday)
        if(rollover) {
            currentWeek.put("start",monday.minusWeeks(1).toString())
            val firstSavedDay=currentWeek.a("days").objects().firstOrNull { it.s("date")==today() }
                ?: error("Expected a saved training day")
            currentWeek.put("days",arr(listOf(firstSavedDay.copyJson().put("date",yesterday))))
            check(store.state.a("cycles").objects().none { it.s("start")==monday.toString() })
            store.save()
        }
        val savedStart=SystemClock.elapsedRealtime()
        ActivityScenario.launch(MainActivity::class.java).use { scenario ->
            val missions=find(By.descStartsWith("Misiones"), 45_000)
            println("Hunter QA: arranque con perfil ya guardado en "+(SystemClock.elapsedRealtime()-savedStart)+" ms")
            logStartup()
            val reopened=HunterRepository.get(instrumentation.targetContext)
            if(rollover) {
                val week=reopened.state.a("cycles").objects().firstOrNull { it.s("start")==monday.toString() }
                    ?: error("Monday's cycle did not get created")
                check(week.a("days").objects().size==7)
                println("Hunter QA: rollover +7 days, separate previous Sunday retained")
            }
            check(reopened.logs.getJSONObject(yesterday).b("complete")) {"Yesterday's workout was not retained"}
            check(reopened.logs.getJSONObject(yesterday).a("items").length()==initial.size)
            if (section != "calendar") {
                auditProgressAndGoals(scenario, device, ::find, section)
                return@use
            }
            missions.click()
            val entry = By.textContains("REVISAR OTRAS FECHAS")
            for (i in 0..11) {
                if (device.wait(Until.hasObject(entry), 600)) break
                device.swipe(device.displayWidth / 2, device.displayHeight * 3 / 4,
                    device.displayWidth / 2, device.displayHeight * 2 / 5, 18)
            }
            val button = find(entry)
            val start = SystemClock.elapsedRealtime()
            button.click()
            find(By.text("Selecciona una fecha"))
            val month = YearMonth.now()
            println("Calendario accesible en " + (SystemClock.elapsedRealtime() - start) + " ms")
            find(By.text("‹")).click()
            val historicalDate=month.minusMonths(1).atDay(1).toString()
            find(By.descStartsWith(historicalDate)).click()
            find(By.text("Sin misión guardada"))
            find(By.text(historicalDate))
            device.pressBack()
            find(By.text("Selecciona una fecha"))
            if(!device.hasObject(By.descStartsWith(month.atDay(1).toString()))) {
                find(By.text("›")).click()
            }
            find(By.descStartsWith(month.atDay(1).toString()))
            device.pressBack()
            find(By.descContains("Misiones"))
            // Re-seed a missing current cycle for the host's subsequent force-stop
            // launch. Otherwise this launch measures only a warmed weekly cache.
            scenario.onActivity {
                val priorSunday=monday.minusDays(1)
                if (!reopened.logs.has(priorSunday.toString())) {
                    reopened.logs.put(priorSunday.toString(),
                        reopened.logs.getJSONObject(yesterday).copyJson().put("date",priorSunday.toString())
                            .put("finishedAt",priorSunday.atStartOfDay(java.time.ZoneId.systemDefault()).toInstant().toString()))
                }
                val preserved=reopened.state.a("cycles").objects().filterNot { it.s("start")==monday.toString() }
                reopened.state.put("cycles",arr(preserved))
                check(reopened.state.a("cycles").objects().none { it.s("start")==monday.toString() })
                check(reopened.logs.getJSONObject(priorSunday.toString()).b("complete"))
                reopened.save()
                val start=java.time.LocalDate.parse(today())
                println("Hunter QA: seeded process-cold cycle miss; prior Sunday retained; weekday=${start.dayOfWeek}")
            }
        }
    }

    private fun auditProgressAndGoals(
        scenario: ActivityScenario<MainActivity>, device: UiDevice,
        find: (BySelector, Long) -> androidx.test.uiautomator.UiObject2,
        section: String
    ) {
        // Route through the production navigation controller. This measures
        // rendering and interaction, not the dashboard shortcut itself.
        fun open(route: String) {
            scenario.onActivity { activity ->
                val field = MainActivity::class.java.getDeclaredField("ui")
                field.isAccessible = true
                (field.get(activity) as NativeUi).go(route)
            }
        }
        fun reveal(label: String): androidx.test.uiautomator.UiObject2 {
            val selector = By.text(label)
            repeat(14) {
                device.wait(Until.findObject(selector), 500)?.let {
                    if (it.visibleBounds.height() > 16) return it
                }
                device.swipe(device.displayWidth / 2, device.displayHeight * 3 / 4,
                    device.displayWidth / 2, device.displayHeight * 3 / 5, 26)
            }
            return find(selector, 8_000)
        }
        fun tap(node: androidx.test.uiautomator.UiObject2) {
            val b = node.visibleBounds
            device.click(b.left + b.width() / 3, b.centerY())
            device.waitForIdle()
        }
        if (section == "progress") {
            val progressStart = SystemClock.elapsedRealtime()
            open("stats")
            find(By.text("Tu evolución"), 8_000)
            println("Hunter QA: abre Progreso en ${SystemClock.elapsedRealtime() - progressStart} ms")
            val store = HunterRepository.get(InstrumentationRegistry.getInstrumentation().targetContext)
            check(MonarchAnalytics.calculate(store,7).completed==1)
            check(MonarchAnalytics.calculate(store,30).completed==2)

            fun inProgressViewport(label: String): androidx.test.uiautomator.UiObject2 {
                val target=By.text(label)
                val heading=By.text("Tu evolución")
                for (down in listOf(true,false,true)) {
                    repeat(13) {
                        device.findObject(target)?.takeIf { it.visibleBounds.height() >= 16 }?.let { return it }
                        if (down || !device.hasObject(heading)) {
                            val scroll=device.findObjects(By.scrollable(true)).maxByOrNull { it.visibleBounds.height() }
                            val b=scroll?.visibleBounds
                            val x=b?.let { it.left+it.width()/3 } ?: device.displayWidth/3
                            val upper=b?.let { it.top+it.height()/3 } ?: device.displayHeight*2/5
                            val lower=b?.let { it.bottom-it.height()/3 } ?: device.displayHeight*3/5
                            device.swipe(x,if(down)lower else upper,x,if(down)upper else lower,34)
                            device.waitForIdle(700)
                        }
                    }
                }
                return find(target,8_000)
            }
            tap(inProgressViewport("30 DÍAS"))
            inProgressViewport("Cada barra agrupa un tramo consecutivo del período (B1–B7).")
            val graphStart = SystemClock.elapsedRealtime()
            repeat(3) {
                if (!device.hasObject(By.text("Sesiones completadas"))) {
                    tap(inProgressViewport("SESIONES"))
                    device.wait(Until.hasObject(By.text("Sesiones completadas")),1_200)
                }
            }
            inProgressViewport("Sesiones completadas")
            inProgressViewport("Cada barra agrupa un tramo consecutivo del período (B1–B7).")
            println("Hunter QA: gráfica de sesiones 30 días en ${SystemClock.elapsedRealtime() - graphStart} ms; fixture mensual 2 frente a semanal 1")

            return
        }

        val goalStart = SystemClock.elapsedRealtime()
        open("objectives")
        reveal("Tus objetivos")
        println("Hunter QA: abre Objetivos en ${SystemClock.elapsedRealtime() - goalStart} ms")
        tap(reveal("+ Añadir objetivo"))
        device.waitForIdle()
        scenario.onActivity { activity ->
            val field = MainActivity::class.java.getDeclaredField("ui").apply { isAccessible = true }
            check((field.get(activity) as NativeUi).stack.lastOrNull()?.type == "goal-edit") {
                "Add goal did not open the editor"
            }
        }
        val ctx = InstrumentationRegistry.getInstrumentation().targetContext
        val store = HunterRepository.get(ctx)
        val original = "Meta QA conservar datos"
        val updated = "Meta QA progreso semanal"
        fun goals() = store.state.a("goals").objects()
        fun awaitGoal(predicate: () -> Boolean) {
            repeat(100) {
                if (predicate()) return
                SystemClock.sleep(250)
            }
            check(predicate()) { "Goal state did not settle after the UI action" }
        }
        fun submit(title: String) {
            val input = find(By.clazz("android.widget.EditText"), 8_000)
            input.text = title
            if (device.hasObject(By.pkg("com.google.android.inputmethod.latin"))) device.pressBack()
            val save = By.text("Guardar objetivo")
            device.waitForIdle(1_500)
            repeat(12) {
                try {
                    val bounds=device.findObject(save)?.visibleBounds
                    if (bounds!=null && bounds.height()>=16 && bounds.width()>0) {
                        device.click(bounds.left+bounds.width()/3,bounds.centerY())
                        device.waitForIdle(1_500)
                        return
                    }
                } catch (_: androidx.test.uiautomator.StaleObjectException) {
                    // Keyboard dismissal/layout can replace the node before bounds are read.
                    // Reacquire the selector; the persisted goal assertions remain unchanged.
                    device.waitForIdle(700)
                    return@repeat
                }
                val editor = device.findObjects(By.scrollable(true))
                    .filter { it.visibleBounds.height() >= 40 }
                    .maxByOrNull { it.visibleBounds.height() }
                if (editor == null) {
                    device.swipe(device.displayWidth / 3, device.displayHeight * 3 / 4,
                        device.displayWidth / 3, device.displayHeight / 2, 40)
                } else {
                    editor.scroll(androidx.test.uiautomator.Direction.DOWN, 0.45f)
                }
                device.waitForIdle(700)
            }
            tap(find(save, 8_000))
        }
        check(goals().none { it.s("title") in setOf(original, updated) })
        submit(original)
        awaitGoal { goals().any { it.s("title") == original } }
        val id = goals().single { it.s("title") == original }.s("id")
        val editorInput = By.clazz("android.widget.EditText")
        repeat(4) {
            if (!device.hasObject(editorInput)) {
                val action = reveal("Editar objetivo")
                tap(action)
                device.wait(Until.hasObject(editorInput), 1_200)
            }
        }
        find(editorInput, 8_000)
        submit(updated)
        awaitGoal { goals().any { it.s("id") == id && it.s("title") == updated } }
        tap(reveal("Completado hoy"))
        awaitGoal { goals().any { it.s("id") == id && today() in it.a("dates").strings() } }
        val deleteTitle=By.text("Eliminar objetivo")
        repeat(4) {
            if (!device.hasObject(deleteTitle)) {
                val leaf=reveal("Eliminar")
                var action=leaf
                while (!action.isClickable) action=action.parent ?: error("No action for delete")
                val b=action.visibleBounds
                // Use the exposed left side; the floating guide can cover the
                // trailing edge of a control near the bottom of the screen.
                device.click(b.left + b.width()/4,b.centerY())
                device.wait(Until.hasObject(deleteTitle),1_200)
            }
        }
        find(deleteTitle, 8_000)
        val confirm = device.findObjects(By.text("Eliminar")).last()
        tap(confirm)
        awaitGoal { goals().none { it.s("id") == id } }
        println("Hunter QA: meta creada, editada, marcada para hoy y eliminada")
    }
}
