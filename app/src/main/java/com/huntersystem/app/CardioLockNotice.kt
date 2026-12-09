package com.huntersystem.app

import android.app.KeyguardManager
import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.os.PowerManager
import android.os.SystemClock
import androidx.core.content.ContextCompat

fun cardioScreenLocked(context:Context):Boolean =
    !context.getSystemService(PowerManager::class.java).isInteractive ||
        context.getSystemService(KeyguardManager::class.java).isKeyguardLocked

/** Main-thread visibility shared with the activity, separate from whether Android is locked. */
internal object CardioNoticeVisibility {
    var appVisible=true
        private set
    private val listeners=mutableSetOf<()->Unit>()
    fun add(listener:()->Unit){listeners.add(listener)}
    fun remove(listener:()->Unit){listeners.remove(listener)}
    fun setVisible(visible:Boolean) {
        appVisible=visible
        listeners.toList().forEach { it() }
    }
}

/** Silent lock-screen rendering shared by both surfaces, not a second exercise timer. */
internal class CardioLockNotice(
    context:Context, private val id:Int, private val title:String, private var endsAt:Long?,
    private val toggle:PendingIntent, private val save:PendingIntent?=null,
    private var pausedSeconds:Int=0
) : AutoCloseable {
    private val app=context.applicationContext
    private val notifications=app.getSystemService(NotificationManager::class.java)
    private var shown=false
    private var closed=false
    private val visibilityChanged:()->Unit={refresh()}
    private val receiver=object:BroadcastReceiver() {
        override fun onReceive(context:Context,intent:Intent) {
            refresh(when(intent.action) {
                Intent.ACTION_SCREEN_OFF -> true
                Intent.ACTION_USER_PRESENT -> false
                Intent.ACTION_SCREEN_ON ->
                    app.getSystemService(KeyguardManager::class.java).isKeyguardLocked
                else -> null
            })
        }
    }

    init {
        ContextCompat.registerReceiver(app,receiver,IntentFilter().apply {
            addAction(Intent.ACTION_SCREEN_OFF)
            addAction(Intent.ACTION_SCREEN_ON)
            addAction(Intent.ACTION_USER_PRESENT)
        },ContextCompat.RECEIVER_EXPORTED)
        CardioNoticeVisibility.add(visibilityChanged)
        refresh()
    }

    fun update(endsAt:Long?,pausedSeconds:Int=0) {
        this.endsAt=endsAt
        this.pausedSeconds=pausedSeconds
        refresh()
    }

    fun refresh(locked:Boolean?=null) {
        if(closed)return
        val remaining=endsAt?.let{it-SystemClock.elapsedRealtime()}
        if(!showCardioNotice(CardioNoticeVisibility.appVisible,locked?:cardioScreenLocked(app),remaining?:1L)||
            !notifications.areNotificationsEnabled()) {
            if(shown)notifications.cancel(id)
            shown=false
            return
        }
        val channel=NotificationChannel(CHANNEL,"Temporizador de cardio",NotificationManager.IMPORTANCE_LOW)
        channel.description="Temporizador de cardio fuera de la app o con la pantalla bloqueada"
        channel.setSound(null,null)
        notifications.createNotificationChannel(channel)
        val builder=Notification.Builder(app,CHANNEL)
            .setSmallIcon(R.drawable.notification_icon_pixel)
            .setContentTitle(title)
            .setContentText(if(remaining==null)"En pausa · ${cardioClockText(pausedSeconds)} restantes"
                else if(save==null)"Intervalo de cardio" else "Desafío Monarca")
            .setCategory(Notification.CATEGORY_PROGRESS)
            .setVisibility(Notification.VISIBILITY_PUBLIC)
            .setOngoing(true)
            .setOnlyAlertOnce(true)
        if(remaining!=null)builder.setShowWhen(true)
            .setWhen(System.currentTimeMillis()+remaining)
            .setUsesChronometer(true)
            .setChronometerCountDown(true)
            .setTimeoutAfter(remaining)
        else builder.setShowWhen(false)
        builder.addAction(Notification.Action.Builder(
            R.drawable.notification_icon_pixel,if(remaining==null)"Reanudar" else "Pausar",toggle
        ).build())
        save?.let {
            builder.addAction(Notification.Action.Builder(
                R.drawable.notification_icon_pixel,"Guardar progreso",it
            ).build())
        }
        shown=runCatching { notifications.notify(id,builder.build()); true }.getOrDefault(false)
    }

    override fun close() {
        if(closed)return
        closed=true
        notifications.cancel(id)
        CardioNoticeVisibility.remove(visibilityChanged)
        app.unregisterReceiver(receiver)
    }

    companion object {
        private const val CHANNEL="cardio-countdown"
        const val GUIDED_ID=0x434701
        const val MONARCH_ID=0x434702
    }
}
