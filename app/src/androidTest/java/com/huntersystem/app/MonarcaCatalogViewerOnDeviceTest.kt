package com.huntersystem.app

import android.graphics.Bitmap
import android.graphics.Rect
import android.os.SystemClock
import android.util.Log
import android.view.inspector.WindowInspector
import android.webkit.WebView
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Modifier
import androidx.test.core.app.ActivityScenario
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import androidx.test.uiautomator.By
import androidx.test.uiautomator.UiDevice
import androidx.test.uiautomator.Until
import java.util.concurrent.CountDownLatch
import java.util.concurrent.TimeUnit
import java.util.concurrent.atomic.AtomicReference
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import kotlin.math.abs

/** Exercise the real catalog button, exercise overlay and Android compositor. */
@RunWith(AndroidJUnit4::class)
class MonarcaCatalogViewerOnDeviceTest {
    @Test
    fun verDemostracionShowsMovingPixelsInTheRealCatalogOverlay() {
        val inst = InstrumentationRegistry.getInstrumentation()
        val store = NativeStore(inst.targetContext)
        val exercise = checkNotNull(store.catalog.originalExercise("curl"))
        val device = UiDevice.getInstance(inst)
        ActivityScenario.launch(MainActivity::class.java).use { scenario ->
            lateinit var ui: NativeUi
            scenario.onActivity { activity ->
                ui = NativeUi(store)
                activity.setContent {
                    CompositionLocalProvider(LocalMonarchMotion provides
                        MonarchMotionSettings(reduced = false, userReduced = false, systemReduced = false, setReduced = {})) {
                        HunterTheme(store) {
                            Box(Modifier.fillMaxSize()) { ExercisesScreen(ui) }
                            ui.stack.lastOrNull()?.let { OverlayRoot(ui, it) }
                        }
                    }
                }
            }
            val input = checkNotNull(device.wait(Until.findObject(By.clazz("android.widget.EditText")), 20_000))
            input.text = exercise.name
            var button = device.findObject(By.desc("Abrir ejercicio: ${exercise.name}"))
            repeat(8) {
                if (button == null) {
                    device.swipe(device.displayWidth / 2, device.displayHeight * 3 / 4,
                        device.displayWidth / 2, device.displayHeight * 2 / 5, 28)
                    button = device.wait(Until.findObject(By.desc("Abrir ejercicio: ${exercise.name}")), 1_250)
                }
            }
            var opened = false
            repeat(3) {
                if (!opened) {
                    val tap = device.findObject(By.desc("Abrir ejercicio: ${exercise.name}"))
                        ?: button ?: error("Catalog Ver button for ${exercise.name} is missing")
                    tap.click()
                    SystemClock.sleep(350)
                    scenario.onActivity {
                        opened = ui.stack.lastOrNull()?.let { overlay ->
                            overlay.type == "exercise" && overlay.data.s("id") == exercise.id
                        } == true
                    }
                }
            }
            assertTrue("Tapping Ver did not open the exercise overlay", opened)

            data class Viewer(val title: String?, val bounds: Rect, val isDialog: Boolean, val hardware: Boolean, val frameReady: Boolean)
            fun readViewer(): Viewer? {
                var result: Viewer? = null
                scenario.onActivity { activity ->
                    for (root in WindowInspector.getGlobalWindowViews()) {
                        val web = root.findViewWithTag<WebView>(MonarcaDemoAssets.VIEW_TAG) ?: continue
                        val screen = IntArray(2)
                        web.getLocationOnScreen(screen)
                        result = Viewer(web.title, Rect(screen[0], screen[1], screen[0] + web.width,
                            screen[1] + web.height), root !== activity.window.decorView, web.isHardwareAccelerated,
                            web.contentDescription == "Demostración 3D lista")
                        break
                    }
                }
                return result
            }
            val expiry = SystemClock.elapsedRealtime() + 24_000
            var latest: Viewer?
            do {
                latest = readViewer()
                if (latest?.title == MonarcaDemoAssets.READY_TITLE && latest.frameReady) break
                SystemClock.sleep(120)
            } while (SystemClock.elapsedRealtime() < expiry)
            if (latest == null) {
                inst.targetContext.openFileOutput("catalog-ver-hierarchy.xml", 0).use { device.dumpWindowHierarchy(it) }
                inst.uiAutomation.takeScreenshot()?.let { image ->
                    try {
                        inst.targetContext.openFileOutput("catalog-ver-missing.png", 0).use {
                            image.compress(Bitmap.CompressFormat.PNG, 100, it)
                        }
                    } finally { image.recycle() }
                }
            }
            val current = checkNotNull(latest) { "No WebView found in real Ver overlay" }
            Log.i("MonarcaDemo3d", "Catalog Ver: provider=${WebView.getCurrentWebViewPackage()?.versionName} viewer=$current")
            assertTrue("Original catalog exercise dialog must remain in use: $current", current.isDialog)
            assertTrue("Catalog WebView is not ready: $current", current.title == MonarcaDemoAssets.READY_TITLE && current.frameReady)
            assertTrue("Dialog WebView is not hardware accelerated: $current", current.hardware)

            val b = Rect(current.bounds)
            b.inset(b.width() / 6, b.height() / 6)
            fun js(expression: String): String? {
                val value = AtomicReference<String?>()
                val done = CountDownLatch(1)
                scenario.onActivity {
                    val view = WindowInspector.getGlobalWindowViews().asSequence()
                        .mapNotNull { root -> root.findViewWithTag<WebView>(MonarcaDemoAssets.VIEW_TAG) }.firstOrNull()
                    if (view == null) done.countDown() else view.evaluateJavascript(expression) {
                        value.set(it)
                        done.countDown()
                    }
                }
                return if (done.await(3, TimeUnit.SECONDS)) value.get() else null
            }
            fun glPixels(label: String): String {
                js("""
                    (() => {
                      const c=document.querySelector("canvas");
                      if (!c) return "no canvas";
                      const gl=c.getContext("webgl2");
                      if (!gl) return "no webgl2";
                      const display=document.querySelector("canvas[data-monarca-display]");
                      const rect=(display??c).getBoundingClientRect();
                      const bh=document.body.getBoundingClientRect().height;
                      const hh=document.documentElement.getBoundingClientRect().height;
                      const top=document.elementFromPoint(rect.width/2,rect.height/2)?.getAttribute("data-monarca-display");
                      window.__catalogVerPixels=null;
                      window.monarcaSetControls({});
                      requestAnimationFrame(()=>{
                        const w=gl.drawingBufferWidth, h=gl.drawingBufferHeight;
                        const x=Math.floor(w/6), y=Math.floor(h/6);
                        const sw=w-2*x, sh=h-2*y;
                        const bytes=new Uint8Array(sw*sh*4);
                        gl.readPixels(x,y,sw,sh,gl.RGBA,gl.UNSIGNED_BYTE,bytes);
                        const colors=new Map();
                        let hash=2166136261;
                        for(let i=0;i<bytes.length;i+=4){
                          const shade=((bytes[i]&240)<<8)|((bytes[i+1]&240)<<4)|(bytes[i+2]&240);
                          colors.set(shade,1+(colors.get(shade)||0));
                          hash=Math.imul(hash^bytes[i],16777619);
                          hash=Math.imul(hash^bytes[i+1],16777619);
                          hash=Math.imul(hash^bytes[i+2],16777619);
                        }
                        window.__catalogVerPixels={w,h,sw,sh,rect:{x:rect.x,y:rect.y,w:rect.width,h:rect.height},
                          error:gl.getError(),state:document.title,gym:document.documentElement.dataset.gymBackdrop,bodyHeight:bh,htmlHeight:hh,top,
                          contextLost:gl.isContextLost(),preserved:gl.getContextAttributes().preserveDrawingBuffer,
                          colors:colors.size,hash,common:[...colors.entries()].sort((a,b)=>b[1]-a[1]).slice(0,6)};
                      });
                      return "armed";
                    })()
                """.trimIndent())
                val deadline = SystemClock.elapsedRealtime() + 5000
                var current: String?
                do {
                    current = js("window.__catalogVerPixels")
                    if (current?.startsWith("{") == true) break
                    SystemClock.sleep(100)
                } while (SystemClock.elapsedRealtime() < deadline)
                return (current ?: "no response").also { Log.i("MonarcaDemo3d", "Catalog WebGL $label: $it") }
            }
            fun sample(name: String): List<Int> {
                val image = checkNotNull(inst.uiAutomation.takeScreenshot())
                try {
                    val left = b.left.coerceIn(0, image.width - 1)
                    val top = b.top.coerceIn(0, image.height - 1)
                    val right = b.right.coerceIn(left + 1, image.width)
                    val bottom = b.bottom.coerceIn(top + 1, image.height)
                    assertTrue("Catalog viewer visible crop is unexpectedly small: $b", right - left >= 80 && bottom - top >= 80)
                    inst.targetContext.openFileOutput("catalog-ver-full-$name.png", 0).use {
                        image.compress(Bitmap.CompressFormat.PNG, 100, it)
                    }
                    val small = Bitmap.createBitmap(image, left, top, right - left, bottom - top)
                    try {
                        inst.targetContext.openFileOutput("catalog-ver-$name.png", 0).use {
                            small.compress(Bitmap.CompressFormat.PNG, 100, it)
                        }
                    } finally { if (small !== image) small.recycle() }
                    return buildList {
                        for (y in top until bottom step 4) for (x in left until right step 4) add(image.getPixel(x, y))
                    }
                } finally { image.recycle() }
            }
            fun delta(a: Int, b: Int, shift: Int) = abs(((a shr shift) and 255) - ((b shr shift) and 255))
            // Real composited pixels should not be one blue color, and the athlete must actually move.
            SystemClock.sleep(450) // Let Android's compositor settle before sampling.
            val glFirst = glPixels("a")
            val first = sample("a")
            SystemClock.sleep(850)
            val glSecond = glPixels("b")
            val second = sample("b")
            val firstRect = org.json.JSONObject(glFirst).getJSONObject("rect")
            val secondRect = org.json.JSONObject(glSecond).getJSONObject("rect")
            assertTrue("The presented canvas needs real CSS height in both frames: $firstRect / $secondRect",
                firstRect.getDouble("h") > 150 && secondRect.getDouble("h") > 150)
            val firstColors = first.map { it and 0x00f0f0f0 }.distinct().size
            val secondColors = second.map { it and 0x00f0f0f0 }.distinct().size
            Log.i("MonarcaDemo3d", "Screen crop=$b; screen colors $firstColors -> $secondColors")
            assertTrue("Catalog viewer rendered almost solid: $firstColors / $secondColors; GL: $glFirst / $glSecond",
                firstColors > 25 && secondColors > 25)
            val changed = first.zip(second).count { (a, b) -> delta(a, b, 16) + delta(a, b, 8) + delta(a, b, 0) > 30 }
            Log.i("MonarcaDemo3d", "Catalog Ver real pixels changed $changed of ${first.size}")
            assertTrue("The Android compositor did not display a moving athlete: $changed changed of ${first.size}",
                changed > first.size / 125)
        }
    }
}
