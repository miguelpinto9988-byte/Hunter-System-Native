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
            val initial = screenshot(scenario)
            controls(scenario, """{playing:true,speed:2}""")
            if (duration == null) {
                SystemClock.sleep(700)
                val moving = screenshot(scenario)
                SystemClock.sleep(2300)
                val later = screenshot(scenario)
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
            val terminal = screenshot(scenario)
            controls(scenario, """{playing:true,speed:.1}""")
            SystemClock.sleep(750)
            assertEquals("Play alone must not rewind a completed clip", "monarca-ended", title(scenario))
            val held = screenshot(scenario)
            assertEquals("the completed pixels must stay unchanged despite elapsed time", terminal, held)
            controls(scenario, """{angle:3,playing:false}""")
            assertEquals("camera movement does not leave terminal state", "monarca-ended", title(scenario))
            val rotated = screenshot(scenario)
            assertNotEquals("terminal pose must still react to viewpoint controls", terminal.signature, rotated.signature)
            val target = findReplay(true, 5000) ?: run {
                runCatching {
                    val uiDevice = UiDevice.getInstance(inst)
                    val hierarchy = java.io.File.createTempFile("replay-", ".xml", inst.context.cacheDir)
                    try {
                        uiDevice.dumpWindowHierarchy(hierarchy)
                        val tags = Regex("<node[^>]+>").findAll(hierarchy.readText()).map { it.value }
                            .filter { it.contains("monarcaFiniteReplay") || it.contains("Repetir") ||
                                it.contains("ESPEJO") || it.contains("demostración") ||
                                it.contains("android.widget.ScrollView") }
                            .take(12).toList()
                        Log.w("MonarcaFinitePlayback", "ReplayMissing $id title=${title(scenario)} " +
                            "display=${uiDevice.displayWidth}x${uiDevice.displayHeight} nodes=$tags")
                    } finally { hierarchy.delete() }
                }.onFailure { Log.w("MonarcaFinitePlayback", "ReplayMissing capture failed for $id", it) }
                error("The real finite Replay control is not visible in $id")
            }
            Log.i("MonarcaFinitePlayback", "ReplayPointer $id x=${target.centerX()} y=${target.centerY()} bounds=$target")
            val clicked = UiDevice.getInstance(inst).click(target.centerX(), target.centerY())
            assertTrue("native touchscreen did not tap Replay", clicked)
            waitFor(8_500, "$id native replay ready") {
                true.takeIf { title(scenario) == "monarca-ready" }
            }
            val replayed = screenshot(scenario)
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

    private fun screenshot(scenario: ActivityScenario<MainActivity>): Frame {
        val script = """
            (() => {
              const canvas=document.querySelector('canvas');
              const gl=canvas?.getContext('webgl2');
              if(!gl) return false;
              const w=gl.drawingBufferWidth,h=gl.drawingBufferHeight;
              if(w<300 || h<300 || w>800 || h>800) return false;
              const shot={attempts:0,callbacks:0,lastArm:0,raf:0,frame:null};
              if(window.__nativeFiniteShot) cancelAnimationFrame(window.__nativeFiniteShot.raf);
              window.__nativeFiniteShot=shot;
              shot.arm=()=>{
                cancelAnimationFrame(shot.raf);
                shot.lastArm=performance.now();
                shot.attempts++;
                window.monarcaSetControls({});
                shot.raf=requestAnimationFrame(()=>{
                  if(window.__nativeFiniteShot!==shot || shot.frame) return;
                  shot.callbacks++;
                  const p=new Uint8Array(w*h*4);
                  gl.readPixels(0,0,w,h,gl.RGBA,gl.UNSIGNED_BYTE,p);
                  let hash=2166136261, visible=0;
                  for(let i=0;i<p.length;i+=4){
                    hash=Math.imul(hash^p[i],16777619);hash=Math.imul(hash^p[i+1],16777619);hash=Math.imul(hash^p[i+2],16777619);
                    if (p[i]||p[i+1]||p[i+2]) visible++;
                  }
                  const error=gl.getError();
                  shot.frame={hash,width:w,height:h,valid:visible>1000&&error===gl.NO_ERROR,error,visible};
                });
              };
              shot.poll=()=>{
                if(!shot.frame && performance.now()-shot.lastArm>=900) shot.arm();
                return { frame:shot.frame, attempts:shot.attempts, callbacks:shot.callbacks,
                  title:document.title, visibility:document.visibilityState, lost:gl.isContextLost(), w, h };
              };
              shot.arm();
              return true;
            })()
        """.trimIndent()
        assertEquals("viewer has a real bounded WebGL surface", "true", eval(scenario, script))
        var captureStatus = "no JavaScript poll response"
        val data = try {
            waitFor(6_000, "real framebuffer") {
                val raw = eval(scenario, "window.__nativeFiniteShot?.poll() ?? null")
                raw?.takeIf { it.startsWith("{") }?.let(::JSONObject)?.let { shot ->
                    captureStatus = shot.toString()
                    shot.optJSONObject("frame")
                }
            }
        } catch (failure: AssertionError) {
            throw AssertionError("Timed out waiting for real framebuffer: " + captureStatus, failure)
        }
        Log.i("MonarcaFinitePlayback", "framebuffer capture " + captureStatus)
        assertTrue("actual rendered framebuffer pixels", data.getBoolean("valid"))
        return Frame(data.getInt("hash"), data.getInt("width"), data.getInt("height"))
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
