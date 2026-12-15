package com.huntersystem.app

import android.content.Context
import android.content.ContextWrapper
import androidx.test.core.app.ActivityScenario
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import androidx.test.uiautomator.By
import androidx.test.uiautomator.UiDevice
import androidx.test.uiautomator.Until
import java.io.File
import org.json.JSONObject
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class BackupSafOnDeviceTest {
    @Test fun exportsSyntheticProfileAndImportsThroughAndroidDocuments() {
        val instrumentation = InstrumentationRegistry.getInstrumentation()
        val context = instrumentation.targetContext
        val store = HunterRepository.get(context)
        val device = UiDevice.getInstance(instrumentation)
        val testName = "QA SAF Hunter"
        val filename = "Hunter-System-Backup-${today()}.json"
        store.saveProfile(obj(
            "name" to testName, "age" to 30, "difficulty" to "basic",
            "trainingMode" to "missions", "equipment" to "body", "bodyAvailable" to true,
            "minutes" to 20, "weeklyCategories" to arr(List(7) { 0 }),
            "weekPlan" to arr(List(7) { "train" }), "weekFocus" to arr(List(7) { "upper" })
        ))
        NativeNavigationSnapshot.saveForNextLaunch(context, NativeUi(store))
        val field = MainActivity::class.java.getDeclaredField("ui").apply { isAccessible = true }
        val documentsPackages = setOf("com.google.android.documentsui", "com.android.documentsui")
        fun safSaveControl(): androidx.test.uiautomator.UiObject2 {
            val until=android.os.SystemClock.elapsedRealtime()+15_000L
            val seen=linkedSetOf<String>()
            while(android.os.SystemClock.elapsedRealtime()<until) {
                val owner=device.currentPackageName
                if(owner in documentsPackages) {
                    seen.add("DocumentsUI")
                    val button=device.findObject(By.res(owner,"action_menu_save"))
                        ?: device.findObject(By.res(owner,"save_button"))
                        ?: device.findObject(By.text(java.util.regex.Pattern.compile("(?i)^\\s*(save|guardar)\\s*$")))
                    if(button != null && button.applicationPackage == owner && button.isEnabled) return button
                    for(label in listOf("Downloads","Descargas","Recent","Recientes","Cancel","Cancelar",filename)) {
                        if(device.hasObject(By.text(label)))seen.add(label)
                    }
                } else if(owner==context.packageName)seen.add("Hunter")
                else seen.add("Android-other-window")
                android.os.SystemClock.sleep(200)
            }
            error("Android save control not ready; recognized surfaces: ${seen.joinToString()}")
        }
        fun visible(label: String, timeout: Long = 10_000) = device.wait(Until.findObject(By.text(label)), timeout)
            ?: error("Expected test control was unavailable: $label")
        ActivityScenario.launch(MainActivity::class.java).use { scenario ->
            var controller: NativeUi? = null
            repeat(200) {
                if (controller == null) {
                    scenario.onActivity { controller = field.get(it) as? NativeUi }
                    if (controller == null) android.os.SystemClock.sleep(200)
                }
            }
            check(controller != null) { "Hunter controller did not attach" }
            // Use Hunter's registered real SAF contracts; do not mock the document provider.
            scenario.onActivity { controller!!.export() }
            val save = safSaveControl()
            check(save.applicationPackage in documentsPackages) {
                "Save control did not belong to Android DocumentsUI"
            }
            save.click()
            check(device.wait(Until.hasObject(By.pkg(context.packageName)), 12_000)) { "Export did not return to Hunter" }
            scenario.onActivity { controller!!.import() }
            val document = visible(filename)
            check(document.applicationPackage in documentsPackages) {
                "Exported synthetic document not visible in Android Files"
            }
            document.click()
            val confirm = visible("Restaurar esta copia", 12_000)
            check(confirm.applicationPackage == context.packageName)
            check(device.wait(Until.hasObject(By.textContains(testName)), 8_000)) { "Imported profile not validated from its JSON bytes" }
            val before = store.export()
            device.pressBack()
            check(device.wait(Until.gone(By.text("Restaurar esta copia")), 8_000))
            check(store.export() == before) { "Canceling the real SAF import changed synthetic local state" }
            println("Hunter QA: Android DocumentsUI export and import preview/cancel verified")
        }
    }

    @Test fun corruptStateIsPreservedUntilAnExplicitValidRestore() {
        val context = InstrumentationRegistry.getInstrumentation().targetContext
        val directory = File(context.cacheDir, "backup-recovery-${System.nanoTime()}").apply { mkdirs() }
        val isolated = object : ContextWrapper(context) {
            override fun getFilesDir(): File = directory
        }
        val stateFile = File(directory, "hunter-system-native.json")
        val valid = JSONObject(NativeStore(isolated).export())
        val fixture = "{broken QA master, preserve it"
        stateFile.writeText(fixture)
        val damaged = NativeStore(isolated)
        check(damaged.readError != null)
        check(runCatching { damaged.restore(JSONObject()) }.isFailure)
        check(stateFile.readText() == fixture)
        check(runCatching { damaged.save() }.isFailure)
        check(stateFile.readText() == fixture)
        damaged.restore(valid)
        check(damaged.readError == null)
        check(NativeStore(isolated).readError == null)
        println("Hunter QA: invalid restore preserved broken copy; explicit valid recovery reopened")
    }
}
