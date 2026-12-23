package com.huntersystem.app

import android.os.SystemClock
import android.util.Log
import android.webkit.WebView
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Modifier
import androidx.test.core.app.ActivityScenario
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import androidx.test.uiautomator.By
import androidx.test.uiautomator.UiDevice
import org.json.JSONObject
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import java.util.concurrent.CountDownLatch
import java.util.concurrent.TimeUnit
import java.util.concurrent.atomic.AtomicReference

/** Exercises the signed-feature boundary without any viewer debugger or test-only UI hook. */
@RunWith(AndroidJUnit4::class)
class MonarcaFinitePlaybackOnDeviceTest {
    @Test fun movingLungeStopsAndReplays() = verify("home-walking-lunge23", 8.1333333)
    @Test fun heldMovingLungeStopsAndReplays() = verify("home-walking-lunge23-pause23", 12.1333333)
    @Test fun slowMovingLungeStopsAndReplays() = verify("home-walking-lunge23-tempo23", 10.8666667)
    @Test fun twoShortLateralCyclesStopAndReplay() = verify("squatstep_short", 16.0)
    @Test fun toeWalkStopsAndReplays() = verify("new46-toewalk", 5.4666667)
    @Test fun heelWalkStopsAndReplays() = verify("new46-heelwalk", 5.4666667)
    @Test fun ordinarySquatStillLoopsAndHasNoFiniteReplay() = verify("squat", null)

    private fun verify(id: String, duration: Double?) {
        val inst = InstrumentationRegistry.getInstrumentation()
        val context = inst.targetContext
        val store = NativeStore(context)
        checkNotNull(store.catalog.byId[id]) { "Exercise is not in the active catalog: $id" }
        val entry = checkNotNull(MonarcaDemoAssets.find(context, id))
        val angle = if (duration != null) 1 else 0
        assertEquals("exact initial viewpoint", angle, entry.initialAngle)
        ActivityScenario.launch(MainActivity::class.java).use { scenario ->
            scenario.onActivity { activity ->
                val ui = NativeUi(store)
                activity.setContent {
                    HunterTheme(store) {
                        CompositionLocalProvider(LocalMonarchMotion provides
                            MonarchMotionSettings(false, false, false, {})) {
                            Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState())) {
                                ExerciseDetail(ui, id)
                            }
                        }
                    }
                }
            }
            val route = waitFor(25_000, "real detail $id") {
                val u = eval(scenario, """
                    (()=>document.title==='monarca-ready' && !!document.querySelector('canvas') &&
                       new URLSearchParams(location.search).get('file')===${JSONObject.quote(entry.file)} &&
                       new URLSearchParams(location.search).get('clip')===${JSONObject.quote(entry.clip)} &&
                       new URLSearchParams(location.search).get('angle')==='${angle}')()
                """.trimIndent())
                (u == "true").takeIf { it }
            }
            assertTrue(route)
            controls(scenario, """{playing:false,progress:0}""")
            val initial = screenshot(scenario,id,"initial")
            controls(scenario, """{playing:true,speed:2}""")
            if (duration == null) {
                SystemClock.sleep(700)
                val moving = screenshot(scenario,id,"moving")
                SystemClock.sleep(2300)
                val later = screenshot(scenario,id,"later")
                controls(scenario, """{playing:false}""")
                assertEquals("ordinary viewer remains ready after more than one repetition", "monarca-ready", title(scenario))
                assertNotEquals("the ordinary sequence did not freeze", moving.signature, later.signature)
                assertNotEquals("the ordinary sequence did not remain at frame zero", initial.signature, moving.signature)
                assertTrue("ordinary exercise must not expose finite replay", findReplay(false, 0) == null)
                Log.i("MonarcaFinitePlayback", "Loop $id three rendered stages on ${initial.width}x${initial.height}")
                return
            }
            val started = SystemClock.elapsedRealtime()
            if (duration == 16.0) {
                SystemClock.sleep(4800)
                assertEquals("short lateral exercise continues through its authored second cycle", "monarca-ready", title(scenario))
            }
            waitFor(35_000, "$id terminal state") {
                true.takeIf { title(scenario) == "monarca-ended" }
            }
            val elapsed = SystemClock.elapsedRealtime() - started
            assertTrue("exact finite playback did not jump to the last frame in $id", elapsed >= duration * 450.0)
            val terminal = screenshot(scenario,id,"terminal")
            controls(scenario, """{playing:true,speed:.1}""")
            SystemClock.sleep(750)
            assertEquals("Play alone must not rewind a completed clip", "monarca-ended", title(scenario))
            val held = screenshot(scenario,id,"held")
            assertEquals("the completed pixels must stay unchanged despite elapsed time", terminal, held)
            controls(scenario, """{angle:3,playing:false}""")
            assertEquals("camera movement does not leave terminal state", "monarca-ended", title(scenario))
            val rotated = screenshot(scenario,id,"rotated")
            assertNotEquals("terminal pose must still react to viewpoint controls", terminal.signature, rotated.signature)
            val target = checkNotNull(findReplay(true, 5000)) { "The real finite Replay control is not visible in $id" }
            Log.i("MonarcaFinitePlayback", "ReplayPointer $id x=${target.centerX()} y=${target.centerY()} bounds=$target")
            val clicked = UiDevice.getInstance(inst).click(target.centerX(), target.centerY())
            assertTrue("native touchscreen did not tap Replay", clicked)
            waitFor(8_500, "$id native replay ready") {
                true.takeIf { title(scenario) == "monarca-ready" }
            }
            val replayed = screenshot(scenario,id,"replayed")
            controls(scenario, """{playing:false}""")
            if (id != "squatstep_short") {
                assertNotEquals("travel must visibly rewind after tapping Replay", rotated.signature, replayed.signature)
            }
            Log.i("MonarcaFinitePlayback", "NativeReplay $id terminal=${terminal.signature}, held=${held.signature}, rotated=${rotated.signature}, replay=${replayed.signature}, elapsedMs=$elapsed, size=${held.width}x${held.height}")
        }
    }

    private data class Frame(val signature: Int, val width: Int, val height: Int)

    private fun title(scenario: ActivityScenario<MainActivity>): String =
        eval(scenario, "document.title")?.removeSurrounding("\"").orEmpty()

    private fun controls(scenario: ActivityScenario<MainActivity>, payload: String) {
        assertEquals("real bundled viewer accepted controls", "true",
            eval(scenario, "(()=>{ if(typeof window.monarcaSetControls!=='function')return false; window.monarcaSetControls($payload); return true; })()"))
    }

    private fun screenshot(scenario: ActivityScenario<MainActivity>,id:String,stage:String): Frame {
        val inst=InstrumentationRegistry.getInstrumentation()
        // Capture the actual composited Android surface. A synchronous
        // gl.readPixels while the emulator is rendering can stall/kill
        // Chromium, and RAF may be deferred when a finite clip stops.
        // Neither changes what is drawn on the device's display.
        var region=android.graphics.Rect()
        scenario.onActivity { activity ->
            val view=checkNotNull(activity.window.decorView.findViewWithTag<WebView>(MonarcaDemoAssets.VIEW_TAG))
            val offset=IntArray(2)
            view.getLocationOnScreen(offset)
            val visible=android.graphics.Rect()
            check(view.getGlobalVisibleRect(visible))
            val screen=android.graphics.Rect(offset[0],offset[1],offset[0]+view.width,offset[1]+view.height)
            check(screen.intersect(visible)) { "WebView is outside screen" }
            region=screen
        }
        region.inset(6,6)
        val diag=eval(scenario,"""(()=>{const c=document.querySelector('canvas'),r=c.getBoundingClientRect(),s=getComputedStyle(c);return {inner:[innerWidth,innerHeight],body:[document.body.clientWidth,document.body.clientHeight],canvas:[c.width,c.height,r.x,r.y,r.width,r.height],style:[s.display,s.visibility,s.opacity],element:document.elementFromPoint(innerWidth/2,innerHeight/2)?.tagName,visibility:document.visibilityState}})()""")
        Log.i("MonarcaFinitePlayback","native DOM $id/$stage $diag")
        // A ready WebView title may precede the actual Android composite.
        // Wait for real visible pixels, retain each final capture for audit.
        val deadline=SystemClock.elapsedRealtime()+8_000
        val captures=java.io.File(inst.targetContext.filesDir,"finite-replay-captures").apply{mkdirs()}
        do {
        SystemClock.sleep(400)
        val image=checkNotNull(inst.uiAutomation.takeScreenshot()){ "Android compositor did not return a screenshot" }
        try {
            assertTrue("actual demo surface must be visible",region.width()>=280&&region.height()>=250)
            assertTrue("surface lies within screenshot",region.left>=0&&region.top>=0&&region.right<=image.width&&region.bottom<=image.height)
            var hash=0x811c9dc5.toInt()
            var backdrop=0
            var colored=0
            val colors=HashMap<Int,Int>()
            for(y in region.top until region.bottom step 2)for(x in region.left until region.right step 2){
                val rgb=image.getPixel(x,y) and 0xffffff
                hash=(hash xor rgb)*16777619
                colors[rgb]=(colors[rgb]?:0)+1
                val delta=kotlin.math.abs((rgb shr 16 and 255)-26)+
                    kotlin.math.abs((rgb shr 8 and 255)-48)+kotlin.math.abs((rgb and 255)-60)
                if(delta<=25)backdrop++ else if(delta>=60)colored++
            }
            val valid=backdrop>1000&&colored>500&&colors.size>64
            val top=colors.entries.sortedByDescending{it.value}.take(4).joinToString { "%06x:%d".format(it.key,it.value) }
            Log.i("MonarcaFinitePlayback","native $id/$stage frame hash=$hash background=$backdrop model=$colored colors=${colors.size} top=$top region=$region")
            if(valid||SystemClock.elapsedRealtime()>=deadline){
                java.io.File(captures,"$id-$stage.png").outputStream().use{image.compress(android.graphics.Bitmap.CompressFormat.PNG,100,it)}
                assertTrue("native screenshot includes the viewer background ($top)",backdrop>1000)
                assertTrue("native screenshot includes non-background model pixels",colored>500&&colors.size>64)
                return Frame(hash,region.width(),region.height())
            }
        }finally{image.recycle()}
        }while(true)
    }

    private fun findReplay(required: Boolean, waitMs: Long): android.graphics.Rect? {
        val ui = UiDevice.getInstance(InstrumentationRegistry.getInstrumentation())
        val deadline = SystemClock.elapsedRealtime() + waitMs
        do {
            val node = ui.findObject(By.res("monarcaFiniteReplay"))
                ?: ui.findObject(By.desc("Repetir desde el inicio"))
            val visible = runCatching { node?.visibleBounds }.getOrNull()
            if (visible != null && visible.width() >= 32 && visible.height() >= 32) return visible
            if (!required) return null
            SystemClock.sleep(130)
        } while (SystemClock.elapsedRealtime() < deadline)
        return null
    }

    private fun eval(scenario: ActivityScenario<MainActivity>, js: String): String? {
        val done = CountDownLatch(1)
        val result = AtomicReference<String?>()
        scenario.onActivity { activity ->
            val view = activity.window.decorView.findViewWithTag<WebView>(MonarcaDemoAssets.VIEW_TAG)
            if (view == null) done.countDown()
            else view.evaluateJavascript(js) { value -> result.set(value); done.countDown() }
        }
        return if (done.await(3, TimeUnit.SECONDS)) result.get() else null
    }

    private fun <T> waitFor(timeout: Long, stage: String, probe: () -> T?): T {
        val deadline = SystemClock.elapsedRealtime() + timeout
        do {
            probe()?.let { return it }
            SystemClock.sleep(105)
        } while (SystemClock.elapsedRealtime() < deadline)
        throw AssertionError("Timed out waiting for $stage")
    }
}
