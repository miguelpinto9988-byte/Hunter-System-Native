package com.huntersystem.app

import android.graphics.Color
import android.graphics.Rect
import android.os.SystemClock
import android.view.KeyEvent
import android.view.View
import android.view.WindowManager
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import org.junit.Assert.assertEquals
import androidx.test.core.app.ActivityScenario
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import androidx.test.uiautomator.By
import androidx.test.uiautomator.UiDevice
import androidx.test.uiautomator.Until
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class ProfileOnDeviceTest {
    @Test
    fun freshInstallActivatesNativeProfileAndPersistsAfterRecreation() {
        val instrumentation = InstrumentationRegistry.getInstrumentation()
        val device = UiDevice.getInstance(instrumentation)
        ActivityScenario.launch(MainActivity::class.java).use { scenario ->
            fun awaitText(label: String) = checkNotNull(device.wait(Until.findObject(By.text(label)), 25_000)) {
                "Missing Compose control: $label"
            }
            fun capture(name: String) {
                // Accessibility changes can precede the compositor frame after a theme or step change.
                device.waitForIdle()
                SystemClock.sleep(550)
                device.waitForIdle()
                val image = checkNotNull(instrumentation.uiAutomation.takeScreenshot())
                try {
                    var bright = 0
                    for (y in image.height / 6 until image.height * 5 / 6 step 5) {
                        for (x in image.width / 10 until image.width * 9 / 10 step 5) {
                            val color = image.getPixel(x, y)
                            if (maxOf(Color.red(color), Color.green(color), Color.blue(color)) > 125) bright++
                        }
                    }
                    assertTrue("Application area appears blank", bright > 120)
                    instrumentation.targetContext.openFileOutput("profile-$name.png", 0).use {
                        image.compress(android.graphics.Bitmap.CompressFormat.PNG, 100, it)
                    }
                } finally {
                    image.recycle()
                }
            }
            awaitText("PASO 1 DE 4")
            capture("1-claro")
            val fields = device.findObjects(By.clazz("android.widget.EditText"))
            assertTrue("Missing identity fields", fields.size >= 2)
            fun contentSize(): Pair<Int, Int> {
                var size = 0 to 0
                scenario.onActivity { activity ->
                    val content = activity.findViewById<View>(android.R.id.content)
                    size = content.width to content.height
                    assertEquals("The activity must not request resize",
                        WindowManager.LayoutParams.SOFT_INPUT_ADJUST_PAN,
                        activity.window.attributes.softInputMode and WindowManager.LayoutParams.SOFT_INPUT_MASK_ADJUST)
                }
                return size
            }
            fun visibleFrame(): Rect {
                val frame = Rect()
                scenario.onActivity { activity ->
                    activity.window.decorView.getWindowVisibleDisplayFrame(frame)
                }
                return frame
            }
            val edits = By.clazz("android.widget.EditText")
            fun editableFields() = device.findObjects(edits).sortedBy { it.visibleBounds.top }
            // Compose exposes labels and editable accessibility nodes separately.
            fun inputBelow(label: String): androidx.test.uiautomator.UiObject2? {
                val labelNode = device.findObject(By.text(label)) ?: return null
                val bounds = labelNode.visibleBounds
                return editableFields().firstOrNull {
                    val edit = it.visibleBounds
                    edit.top >= bounds.bottom - 2 && edit.left <= bounds.centerX() && edit.right >= bounds.centerX() &&
                        edit.width() > 40 && edit.height() > 26
                }
            }
            fun checkKeyboard(fieldLabel: String, captureName: String, verifyEntry: Boolean = false,
                locate: () -> androidx.test.uiautomator.UiObject2?) {
                val beforeKeyboard = contentSize()
                val fullVisibleHeight = visibleFrame().height()
                assertTrue("Profile must be laid out before focusing", beforeKeyboard.second > 0)
                val input = checkNotNull(locate()) {
                    "Missing field $fieldLabel; edit rectangles: ${editableFields().map { it.visibleBounds }}"
                }
                input.click()
                val startWait = SystemClock.elapsedRealtime()
                var sawKeyboard = false
                while (!sawKeyboard && SystemClock.elapsedRealtime() - startWait < 10_000) {
                    scenario.onActivity { activity ->
                        sawKeyboard = ViewCompat.getRootWindowInsets(activity.window.decorView)
                            ?.isVisible(WindowInsetsCompat.Type.ime()) == true
                    }
                    sawKeyboard = sawKeyboard || fullVisibleHeight - visibleFrame().height() > beforeKeyboard.second / 5
                    if (!sawKeyboard) SystemClock.sleep(125)
                }
                assertTrue("Keyboard did not open for $fieldLabel", sawKeyboard)
                SystemClock.sleep(350)
                assertEquals("A real keyboard must not shrink the app: $fieldLabel", beforeKeyboard, contentSize())
                capture(captureName)
                if (verifyEntry) {
                    val focusedEdit = By.clazz("android.widget.EditText").focused(true)
                    val focused = checkNotNull(device.wait(Until.findObject(focusedEdit), 4_000))
                    val shown = focused.visibleBounds
                    val available = visibleFrame()
                    android.util.Log.i("HunterProfile", "Lower input: rect=$shown, visible window=$available")
                    assertTrue("The lower input must stay visible above the keyboard: $shown; available: $available",
                        shown.height() > 26 && shown.bottom <= available.bottom + 3)
                    assertTrue("Failed to type a digit in the lower field", device.pressKeyCode(KeyEvent.KEYCODE_7))
                    val readBack = device.wait(Until.findObject(By.clazz("android.widget.EditText").focused(true).textContains("7")), 4_000)
                    assertTrue("Typed digit did not reach the focused decimal field", readBack != null)
                }
                android.util.Log.i("HunterProfile", "Keyboard verified: $fieldLabel; size=$beforeKeyboard")
                device.pressBack()
                val closeWait = SystemClock.elapsedRealtime()
                while (fullVisibleHeight - visibleFrame().height() > beforeKeyboard.second / 5 &&
                    SystemClock.elapsedRealtime() - closeWait < 4_000) SystemClock.sleep(125)
                device.waitForIdle()
                assertEquals("Closing the keyboard must preserve the viewport", beforeKeyboard, contentSize())
            }
            checkKeyboard("Nombre del cazador", "1-teclado-letras") { editableFields().getOrNull(0) }
            checkKeyboard("Edad en años", "1-teclado") { editableFields().getOrNull(1) }
            val weightLabel = "Peso (kg) · Opcional"
            fun scrollForm(forward: Boolean) {
                val low = device.displayHeight * 3 / 5
                val high = device.displayHeight * 2 / 5
                device.swipe(device.displayWidth * 3 / 4, if (forward) low else high,
                    device.displayWidth * 3 / 4, if (forward) high else low, 30)
                device.waitForIdle()
            }
            repeat(6) { if (inputBelow(weightLabel) == null) scrollForm(true) }
            checkKeyboard(weightLabel, "1-teclado-decimal", verifyEntry = true) { inputBelow(weightLabel) }
            repeat(6) { if (!device.hasObject(By.text("Nombre del cazador"))) scrollForm(false) }
            val requiredInputs = editableFields()
            assertTrue("The two required inputs are not visible again", requiredInputs.size >= 2)
            requiredInputs[0].text = "Auditoría Android"
            requiredInputs[1].text = "14"
            awaitText("SIGUIENTE").click()
            awaitText("PASO 2 DE 4")
            awaitText("Rutinas").click()
            awaitText("Tiempo disponible")
            assertTrue("Routine quantity must no longer be a profile control",
                !device.hasObject(By.text("Cantidad de ejercicios")))
            capture("2-claro")
            awaitText("SIGUIENTE").click()
            awaitText("PASO 3 DE 4")
            capture("3-claro")
            awaitText("SIGUIENTE").click()
            awaitText("PASO 4 DE 4")
            capture("4-claro")
            awaitText("ATRÁS").click()
            awaitText("PASO 3 DE 4")
            assertTrue("The border color selector must not appear", !device.hasObject(By.textContains("Color del borde")))
            awaitText("Oscuro").click()
            capture("3-oscuro")
            awaitText("ATRÁS").click()
            awaitText("PASO 2 DE 4")
            capture("2-oscuro")
            val optionalFilters=By.desc("Filtros opcionales")
            repeat(16) {
                val bounds=device.findObject(optionalFilters)?.visibleBounds
                if(bounds==null||bounds.height()<38||bounds.centerY()>device.displayHeight*4/5) scrollForm(true)
            }
            val filterSwitch=checkNotNull(device.wait(Until.findObject(optionalFilters),4_000)) {
                "Missing optional filters switch after scrolling through Step 2"
            }
            filterSwitch.click()
            awaitText("PAUSADOS")
            capture("2-restricciones-oscuro")
            awaitText("ATRÁS").click()
            awaitText("PASO 1 DE 4")
            capture("1-oscuro")
            awaitText("SIGUIENTE").click()
            awaitText("PASO 2 DE 4")
            awaitText("SIGUIENTE").click()
            awaitText("PASO 3 DE 4")
            awaitText("SIGUIENTE").click()
            awaitText("PASO 4 DE 4")
            capture("4-oscuro")
            // The visible Text can expose its own Android accessibility node.
            // Check the effect of a physical tap on the disabled activation control.
            awaitText("ACTIVAR PERFIL").click()
            device.waitForIdle()
            assertTrue("Activation must not proceed without consent", device.hasObject(By.text("PASO 4 DE 4")))
            val consent = "He revisado mi información y deseo activar mi perfil de cazador."
            repeat(8) { if (!device.hasObject(By.text(consent))) scrollForm(true) }
            awaitText(consent).click()
            awaitText("ACTIVAR PERFIL").click()
            awaitText("SISTEMA ACTIVADO")
            awaitText("ENTRAR AL SISTEMA").click()
            awaitText("Ejercicios")
            scenario.recreate()
            // An eligible daily-mission dialog intentionally covers navigation on
            // the first launch after creating a profile. Verify and dismiss it,
            // then prove recreation restored the dashboard rather than onboarding.
            val noticeDismiss = device.wait(Until.findObject(By.text("Ahora no")), 8_000)
            if (noticeDismiss != null) {
                android.util.Log.i("HunterProfile", "Daily mission notice on first launch with saved profile")
                noticeDismiss.click()
                assertTrue("Daily mission notice did not close",
                    device.wait(Until.gone(By.text("Ahora no")), 4_000))
            }
            try {
                awaitText("Ejercicios")
                assertTrue("Recreation returned to onboarding", !device.hasObject(By.text("PASO 1 DE 4")))
            } catch (error: Throwable) {
                runCatching { capture("reapertura-error") }
                runCatching {
                    device.dumpWindowHierarchy(java.io.File(instrumentation.targetContext.filesDir, "profile-reapertura.xml"))
                }
                throw error
            }
        }
    }

    @Test fun seedProfileForClearData() {
        seedExistingProfile()
        check(HunterRepository.get(InstrumentationRegistry.getInstrumentation().targetContext).profile!=null)
    }

    private fun seedExistingProfile() {
        val store=HunterRepository.get(InstrumentationRegistry.getInstrumentation().targetContext)
        store.saveProfile(obj(
            "name" to "QA ajustes", "age" to 30, "difficulty" to "intermediate", "theme" to "light", "lightAccent" to "ocean",
            "trainingMode" to "routines", "equipment" to "body", "bodyAvailable" to true,
            "modalities" to arr(listOf("body")), "minutes" to 30, "restSeconds" to 60,
            "weeklyCategories" to arr(List(7) { 0 }), "weekPlan" to arr(List(7) { "train" }),
            "weekFocus" to arr(List(7) { "upper" })
        ))
        store.claimDailyMissionNotice(today())
    }

    @Test fun editingSavedProfileReplansAndPersistsThroughStepFour() = runProfileEditFlow(true)
    @Test fun createsAdvancedProfileFromScratchAfterDataClear() = runProfileEditFlow(false)

    private fun runProfileEditFlow(editing:Boolean) {
        val instrumentation=InstrumentationRegistry.getInstrumentation()
        val device=UiDevice.getInstance(instrumentation)
        val store=HunterRepository.get(instrumentation.targetContext)
        if(editing) seedExistingProfile()
        else check(store.profile==null) {"Profile unexpectedly survived the QA data clear"}
        val phase=if(editing) "existing profile" else "fresh profile after clear"
        fun get(label:String, timeout:Long=15_000)=checkNotNull(device.wait(Until.findObject(By.text(label)),timeout)){
            val output=java.io.File(instrumentation.targetContext.getExternalFilesDir(null),"hunter-qa").apply{mkdirs()}
            val xml=java.io.File(output,"profile-edit-missing.xml")
            device.dumpWindowHierarchy(xml)
            val labels=Regex("""(?:text|content-desc)="([^"]+)"""").findAll(xml.readText())
                .map{it.groupValues[1]}.distinct().take(35).joinToString(" | ")
            "Profile editor missing $label; visible: $labels"
        }
        fun tap(label:String){val b=get(label).visibleBounds; device.click(b.centerX(),b.centerY()); device.waitForIdle(700)}
        ActivityScenario.launch(MainActivity::class.java).use { scenario ->
            if(editing) checkNotNull(device.wait(Until.findObject(By.desc("Abrir perfil")),35_000)).click()
            get("PASO 1 DE 4",50_000)
            println("Hunter QA: $phase reached step one")
            if(!editing){
                val inputs=device.findObjects(By.clazz("android.widget.EditText")).sortedBy{it.visibleBounds.top}
                check(inputs.size>=2)
                inputs[0].text="QA datos limpios"
                inputs[1].text="30"
            }
            tap("SIGUIENTE")
            get("PASO 2 DE 4")
            println("Hunter QA: $phase identity validated")
            fun visible(selector:androidx.test.uiautomator.BySelector):androidx.test.uiautomator.UiObject2 {
                val h=device.displayHeight
                val w=device.displayWidth
                repeat(24) { attempt ->
                    device.findObject(selector)?.takeIf {
                        val bounds=it.visibleBounds
                        !bounds.isEmpty && bounds.centerY() in (h/9)..(h*9/10)
                    }?.let{return it}
                    val x=if(attempt%2==0) w*3/4 else w/2
                    val forward=attempt<12
                    device.swipe(x,if(forward) h*3/4 else h/3,x,if(forward) h/3 else h*3/4,36)
                    device.waitForIdle(700)
                }
                val output=java.io.File(instrumentation.targetContext.getExternalFilesDir(null),"hunter-qa").apply{mkdirs()}
                val xml=java.io.File(output,"profile-step-missing.xml")
                device.dumpWindowHierarchy(xml)
                val labels=Regex("""(?:text|content-desc)="([^"]+)"""").findAll(xml.readText())
                    .map{it.groupValues[1]}.distinct().take(60).joinToString(" | ")
                error("Missing step control $selector; visible: $labels")
            }
            tap("Avanzado")
            val dayIndex=java.time.LocalDate.now().dayOfWeek.value-1
            if(!editing){
                val day=listOf("Lunes","Martes","Miércoles","Jueves","Viernes","Sábado","Domingo")[dayIndex]
                visible(By.desc("$day: Descanso")).click()
                visible(By.desc("$day: Tren superior"))
            }
            tap("SIGUIENTE")
            get("PASO 3 DE 4")
            println("Hunter QA: $phase reached appearance")
            // Select an accent, then verify it survives the theme change and save.
            visible(By.desc("Violeta")).click()
            device.waitForIdle(700)
            visible(By.text("Oscuro")).click()
            val reviewStart=SystemClock.elapsedRealtime()
            tap("SIGUIENTE")
            get("PASO 4 DE 4",35_000)
            println("Hunter QA: $phase reached step four UI_ms=${SystemClock.elapsedRealtime()-reviewStart}")
            val confirm="He revisado mi información y deseo activar mi perfil de cazador."
            repeat(12){
                if(!device.hasObject(By.text(confirm))) {
                    val x=device.displayWidth/3
                    device.swipe(x,device.displayHeight*3/4,x,device.displayHeight/3,40)
                }
            }
            val mainThread = android.os.Looper.getMainLooper().thread
            val activeStage = java.util.concurrent.atomic.AtomicReference("confirm")
            val sampler = Thread({
                try {
                    repeat(42) {
                        Thread.sleep(if (it == 0) 1_000L else 3_000L)
                        val stack = mainThread.stackTrace.take(28).joinToString(" < ")
                        android.util.Log.i("HunterProfile", "QA main stage=${activeStage.get()} stack=$stack")
                        Thread.getAllStackTraces().values.firstOrNull { trace ->
                            trace.any { it.className=="com.huntersystem.app.NativeStore" && it.methodName=="refreshWeek" }
                        }?.let { trace ->
                            android.util.Log.i("HunterProfile", "QA plan stack=${trace.take(22).joinToString(" < ")}")
                        }
                    }
                } catch (_: InterruptedException) {
                    // Stop sampling once the test completes.
                }
            },"hunter-qa-profile-sampler").apply { isDaemon = true; start() }
            try {
                android.util.Log.i("HunterProfile", "QA tapping profile confirmation")
                tap(confirm)
                activeStage.set("find save")
                val save = get(if(editing)"GUARDAR CAMBIOS" else "ACTIVAR PERFIL")
                val b = save.visibleBounds
                activeStage.set("save")
                android.util.Log.i("HunterProfile", "QA tapping profile save bounds=$b")
                val start=SystemClock.elapsedRealtime()
                device.click(b.centerX(),b.centerY())
                val responsive=device.wait(
                    Until.hasObject(By.text(Regex("GUARDANDO PERFIL.*|ENTRAR AL SISTEMA").toPattern())),8_000)
                assertTrue("Saving must leave the profile screen responsive",responsive==true)
                get("ENTRAR AL SISTEMA",150_000)
                println("Hunter QA: $phase save UI_ms=${SystemClock.elapsedRealtime()-start}")
            } finally {
                sampler.interrupt()
            }
            device.executeShellCommand("logcat -d -s HunterProfile:I").lineSequence()
                .filter{it.contains("Profile save diskMs=")}.toList().takeLast(2)
                .forEach{ println("Hunter QA: $it") }
            assertEquals("advanced",store.profile?.s("difficulty"))
            assertEquals("dark",store.profile?.s("theme"))
            assertEquals("astral",store.profile?.s("lightAccent"))
            val fromDisk=NativeStore(instrumentation.targetContext,store.catalog)
            check(fromDisk.readError==null) { "The saved profile could not be read from disk" }
            assertEquals("advanced",fromDisk.profile?.s("difficulty"))
            assertEquals("dark",fromDisk.profile?.s("theme"))
            assertEquals("astral",fromDisk.profile?.s("lightAccent"))
            assertEquals(0,fromDisk.profile?.a("weeklyCategories")?.optInt(dayIndex))
            tap("ENTRAR AL SISTEMA")
            checkNotNull(device.wait(Until.findObject(By.descStartsWith("Panel")),25_000))
            scenario.recreate()
            device.wait(Until.findObject(By.text("Ahora no")),5_000)?.click()
            checkNotNull(device.wait(Until.findObject(By.descStartsWith("Panel")),25_000))
            assertEquals("advanced",store.profile?.s("difficulty"))
            assertEquals("dark",store.profile?.s("theme"))
            assertEquals("astral",store.profile?.s("lightAccent"))
        }
    }
}
