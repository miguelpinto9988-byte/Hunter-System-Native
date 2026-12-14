package com.huntersystem.app

import android.app.PendingIntent
import android.content.Intent
import android.net.Uri
import androidx.test.core.app.ActivityScenario
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import androidx.test.uiautomator.By
import androidx.test.uiautomator.UiDevice
import androidx.test.uiautomator.Until
import java.time.LocalTime
import org.junit.Test
import org.junit.runner.RunWith
import org.json.JSONObject

@RunWith(AndroidJUnit4::class)
class BackupAlarmOnDeviceTest {
    @Test fun restoredBackupCancelsOnlyRemovedAlarms() {
        val instrumentation = InstrumentationRegistry.getInstrumentation()
        val context = instrumentation.targetContext
        val device = UiDevice.getInstance(instrumentation)
        val store = HunterRepository.get(context)
        store.saveProfile(obj(
            "name" to "QA copia", "age" to 30, "difficulty" to "basic",
            "trainingMode" to "missions", "equipment" to "body",
            "bodyAvailable" to true, "minutes" to 20,
            "weeklyCategories" to arr(List(7) { 0 }), "weekPlan" to arr(List(7) { "train" }),
            "weekFocus" to arr(List(7) { "upper" })
        ))
        NativeNavigationSnapshot.saveForNextLaunch(context, NativeUi(store))
        fun alarm(title: String) = HunterAlarms.newAlarm(title,LocalTime.of(18,30),(1..7).toSet(),"soft","")
        fun pending(id: String, snoozed: Boolean): PendingIntent? {
            val uri = Uri.parse("hunteralarm://ALARM_FIRE/"+ Uri.encode(id)+if(snoozed)"/snooze" else "")
            val intent = Intent(context,HunterAlarmReceiver::class.java).setAction(HunterAlarms.FIRE).setData(uri)
            return PendingIntent.getBroadcast(context,0,intent,PendingIntent.FLAG_NO_CREATE or PendingIntent.FLAG_IMMUTABLE)
        }
        val keep = alarm("Conservar")
        val remove = alarm("Quitar")
        HunterAlarms.persist(store,listOf(keep))
        val backup = JSONObject(store.export())
        HunterAlarms.persist(store,listOf(keep,remove))
        HunterAlarms.snooze(context,remove.id)
        check(pending(remove.id,false)!=null && pending(remove.id,true)!=null)
        val before=store.export()
        check(runCatching { store.restore(JSONObject()) }.isFailure)
        check(store.export()==before) { "Invalid copy altered local data" }
        ActivityScenario.launch(MainActivity::class.java).use { scenario ->
            val field=MainActivity::class.java.getDeclaredField("ui").apply{isAccessible=true}
            fun waitForApp(): Boolean {
                var ready=false
                val deadline=android.os.SystemClock.elapsedRealtime()+45_000
                while(!ready && android.os.SystemClock.elapsedRealtime()<deadline){
                    scenario.onActivity { ready=field.get(it) is NativeUi }
                    if(!ready)android.os.SystemClock.sleep(150)
                }
                return ready
            }
            fun missingView(message: String): Nothing {
                val folder=java.io.File(context.getExternalFilesDir(null),"hunter-qa")
                folder.mkdirs()
                device.dumpWindowHierarchy(java.io.File(folder,"backup-missing.xml"))
                device.takeScreenshot(java.io.File(folder,"backup-missing.png"))
                val startup=device.executeShellCommand("logcat -d -s HunterStartup:I")
                error("$message: "+startup.lineSequence().toList().takeLast(14).joinToString(" | "))
            }
            if(!waitForApp())missingView("El controlador de Hunter no se inició")
            fun showConfirmation() = scenario.onActivity { activity ->
                (field.get(activity) as NativeUi).open("confirm-import",backup)
            }
            val beforeCancel=store.export()
            showConfirmation()
            val confirmationButton=By.text("Restaurar esta copia")
            if(!device.wait(Until.hasObject(confirmationButton),8_000))missingView("No apareció el botón de confirmación")
            device.pressBack()
            check(device.wait(Until.gone(confirmationButton),8_000))
            check(store.export()==beforeCancel) { "Canceling import altered local data" }
            showConfirmation()
            val confirm=device.wait(Until.findObject(By.text("Restaurar esta copia")),8_000)
                ?: missingView("No se abrió la confirmación de la copia")
            confirm.click()
            val deadline=android.os.SystemClock.elapsedRealtime()+20_000L
            while(pending(remove.id,false)!=null && android.os.SystemClock.elapsedRealtime()<deadline)
                android.os.SystemClock.sleep(100)
            check(HunterAlarms.list(store).map{it.id}==listOf(keep.id))
            check(pending(keep.id,false)!=null)
            check(pending(remove.id,false)==null && pending(remove.id,true)==null)
        }
    }
}
