package com.huntersystem.app

import android.app.AlarmManager
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Build
import android.os.Handler
import android.os.Looper
import android.os.SystemClock
import android.provider.Settings
import android.widget.Toast
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import org.json.JSONObject
import java.util.UUID

/** One active Monarca block per device; only recorded time changes a challenge. */
internal object MonarchCardioTimer {
    internal data class Block(
        val token:String,val run:Long,val exercise:String,val title:String,
        val originalCount:Int,val wallStart:Long,val clock:CardioCountdown,val boot:Int,
        val carriedSeconds:Int=0,val pausedAtWall:Long?=null
    ) {
        val paused get()=pausedAtWall!=null
        fun elapsed(now:Long)=carriedSeconds+(if(paused)0 else clock.elapsed(now))
        fun remaining(now:Long)=if(paused)clock.durationSeconds else clock.remaining(now)
        fun encode()=obj("token" to token,"run" to run,"exercise" to exercise,"title" to title,
            "originalCount" to originalCount,"wallStart" to wallStart,
            "elapsedStart" to clock.startedAt,"duration" to clock.durationSeconds,"boot" to boot,
            "carried" to carriedSeconds,"pausedAtWall" to (pausedAtWall?:0L))
    }

    private const val KEY="active-block"
    internal const val PAUSE="com.huntersystem.app.cardio.PAUSE"
    internal const val SAVE="com.huntersystem.app.cardio.SAVE"
    internal const val FINISH="com.huntersystem.app.cardio.FINISH"
    private val handler=Handler(Looper.getMainLooper())
    private var notice:CardioLockNotice?=null
    private var finishTask:Runnable?=null
    var active by mutableStateOf<Block?>(null)
        private set

    private fun prefs(context:Context)=context.getSharedPreferences("monarch-cardio-timer",Context.MODE_PRIVATE)
    private fun boot(context:Context)=Settings.Global.getInt(context.contentResolver,Settings.Global.BOOT_COUNT,-1)
    private fun persisted(context:Context):Block?=runCatching {
        val p=JSONObject(prefs(context).getString(KEY,null)?:return null)
        Block(p.s("token"),p.optLong("run"),p.s("exercise"),p.s("title"),p.i("originalCount"),
            p.optLong("wallStart"),CardioCountdown(p.optLong("elapsedStart"),p.i("duration")),p.i("boot",-1),
            p.i("carried"),p.optLong("pausedAtWall").takeIf{it>0L})
            .takeIf { it.token.isNotBlank() && it.run>0L && it.exercise.isNotBlank() &&
                (it.clock.durationSeconds in 1..6300 || it.paused&&it.clock.durationSeconds==0) && it.carriedSeconds in 0..(6300-it.clock.durationSeconds) && it.clock.startedAt in 0L..SystemClock.elapsedRealtime() &&
                it.boot!=-1 && it.boot==boot(context) }
    }.getOrNull()

    fun start(store:NativeStore,runId:Long,exercise:String,title:String) {
        val context=store.context
        restore(store)
        check(active==null){"Ya hay un temporizador de cardio en marcha."}
        val wall=System.currentTimeMillis()
        val repository=MonarchBossChallenges(store)
        val run=repository.current()?.takeIf{it.startedAt==runId && it.status(wall)==BossStatus.ACTIVE}
            ?:error("El desafío Monarca ya no está activo.")
        val goal=run.offer.goals.firstOrNull{it.id==exercise}?:error("Ejercicio fuera del desafío.")
        check(repository.compatible(exercise)){"El ejercicio requiere un perfil compatible."}
        val duration=minOf(goal.target-goal.count,goal.maxRecord(run.day(wall)),
            ((run.deadline-wall-1)/1000L).coerceAtLeast(0L).toInt())
        check(duration>0){"No queda tiempo disponible para este objetivo."}
        val block=Block(UUID.randomUUID().toString(),runId,exercise,title,goal.count,wall,
            CardioCountdown(SystemClock.elapsedRealtime(),duration),boot(context))
        check(prefs(context).edit().putString(KEY,block.encode().toString()).commit()){"No se pudo iniciar el temporizador."}
        schedule(store,block)
    }

    private fun schedule(store:NativeStore,block:Block) {
        show(store,block)
        val context=store.context
        val alarm=context.getSystemService(AlarmManager::class.java)
        val end=action(context,FINISH,block.token)
        if(Build.VERSION.SDK_INT<31 || alarm.canScheduleExactAlarms()) {
            runCatching { alarm.setExactAndAllowWhileIdle(AlarmManager.ELAPSED_REALTIME_WAKEUP,block.clock.endsAt,end) }
                .onFailure { alarm.setAndAllowWhileIdle(AlarmManager.ELAPSED_REALTIME_WAKEUP,block.clock.endsAt,end) }
        } else {
            alarm.setAndAllowWhileIdle(AlarmManager.ELAPSED_REALTIME_WAKEUP,block.clock.endsAt,end)
        }
    }

    fun pause(store:NativeStore,token:String,receivedAt:Long=SystemClock.elapsedRealtime()) {
        val context=store.context
        val block=(active?:persisted(context))?.takeIf{it.token==token&&!it.paused}?:return
        val remaining=block.remaining(receivedAt)
        if(remaining==0) { finish(store,token,receivedAt);return }
        val paused=block.copy(clock=CardioCountdown(receivedAt,remaining),
            carriedSeconds=block.elapsed(receivedAt),
            pausedAtWall=block.wallStart+block.clock.elapsed(receivedAt)*1000L)
        if(!prefs(context).edit().putString(KEY,paused.encode().toString()).commit()) {
            Toast.makeText(context,"No se pudo pausar el temporizador.",Toast.LENGTH_LONG).show()
            return
        }
        dismiss(context,block)
        showPaused(store,paused)
    }

    fun resume(store:NativeStore,token:String) {
        val context=store.context
        val paused=active?.takeIf{it.token==token&&it.paused}?:return
        val now=System.currentTimeMillis()
        val repository=MonarchBossChallenges(store)
        val run=repository.current()?.takeIf{it.startedAt==paused.run&&it.status(now)==BossStatus.ACTIVE}
            ?:error("El desafío Monarca ya no está activo.")
        check(!GuidedCardioNotificationAction.running){"Pausa el cardio de la sesión guiada antes de reanudar."}
        check(repository.compatible(paused.exercise)){"El ejercicio requiere un perfil compatible."}
        val duration=minOf(paused.clock.durationSeconds,((run.deadline-now-1)/1000L).coerceAtLeast(0L).toInt())
        check(duration>0){"No queda tiempo disponible. Aún puedes guardar el bloque pausado."}
        val block=paused.copy(token=UUID.randomUUID().toString(),wallStart=now,pausedAtWall=null,
            clock=CardioCountdown(SystemClock.elapsedRealtime(),duration))
        check(prefs(context).edit().putString(KEY,block.encode().toString()).commit()){"No se pudo reanudar el temporizador."}
        dismiss(context,paused)
        schedule(store,block)
    }

    fun toggle(store:NativeStore,token:String,receivedAt:Long=SystemClock.elapsedRealtime()) {
        val block=(active?:persisted(store.context))?.takeIf{it.token==token}?:return
        if(block.paused) {
            if(active==null)showPaused(store,block)
            runCatching{resume(store,token)}.onFailure {
                Toast.makeText(store.context,it.message ?: "No se pudo reanudar.",Toast.LENGTH_LONG).show()
            }
        } else pause(store,token,receivedAt)
    }

    internal fun hasOngoingBlock():Boolean = active != null

    fun restore(store:NativeStore) {
        if(active!=null) {
            val block=active!!
            if(!block.paused&&block.remaining(SystemClock.elapsedRealtime())==0) finish(store,block.token)
            else notice?.refresh()
            return
        }
        val block=persisted(store.context)?:return
        val run=MonarchBossChallenges(store).current()
        if(run==null || run.startedAt!=block.run || run.closedStatus!=null ||
            run.offer.goals.firstOrNull{it.id==block.exercise}?.count!=block.originalCount) {
            clear(store.context,block)
        } else if(block.paused) {
            showPaused(store,block)
        } else if(block.remaining(SystemClock.elapsedRealtime())==0) {
            finish(store,block.token)
        } else show(store,block)
    }

    private fun showPaused(store:NativeStore,block:Block) {
        active=block
        notice=CardioLockNotice(store.context,CardioLockNotice.MONARCH_ID,block.title,null,
            action(store.context,PAUSE,block.token),action(store.context,SAVE,block.token),block.clock.durationSeconds)
    }

    private fun show(store:NativeStore,block:Block) {
        active=block
        notice=CardioLockNotice(store.context,CardioLockNotice.MONARCH_ID,block.title,block.clock.endsAt,
            action(store.context,PAUSE,block.token),action(store.context,SAVE,block.token))
        finishTask=Runnable { finish(store,block.token,automatic=true) }.also {
            handler.postDelayed(it,(block.clock.endsAt-SystemClock.elapsedRealtime()).coerceAtLeast(0))
        }
    }

    fun finish(store:NativeStore,token:String,receivedAt:Long=SystemClock.elapsedRealtime(),automatic:Boolean=false) {
        val context=store.context
        val block=(active?:persisted(context))?.takeIf{it.token==token}?:return
        if(automatic&&(block.paused||block.remaining(receivedAt)>0))return
        val elapsed=block.elapsed(receivedAt)
        val current=MonarchBossChallenges(store).current()
        if(elapsed>0 && current!=null && current.startedAt==block.run && current.closedStatus==null &&
            current.offer.goals.firstOrNull{it.id==block.exercise}?.count==block.originalCount) {
            val finishedWall=(block.pausedAtWall?:
                (block.wallStart+block.clock.elapsed(receivedAt)*1000L)).coerceAtMost(current.deadline-1)
            val result=runCatching {
                MonarchBossChallenges(store).record(block.run,block.exercise,elapsed,block.originalCount,finishedWall)
            }
            if(result.isFailure){
                val pending=block.copy(clock=CardioCountdown(receivedAt,block.remaining(receivedAt)),
                    carriedSeconds=elapsed,pausedAtWall=finishedWall)
                dismiss(context,block)
                showPaused(store,pending)
                val persisted=prefs(context).edit().putString(KEY,pending.encode().toString()).commit()
                Toast.makeText(context,if(persisted)"No se guardó el progreso. El tiempo quedó en pausa."
                    else "No se guardó el progreso. Reintenta antes de cerrar la app.",Toast.LENGTH_LONG).show()
                return
            }
        }
        clear(context,block)
    }

    fun cancelChallenge(store:NativeStore,runId:Long) {
        (active?:persisted(store.context))?.takeIf{it.run==runId}?.let{clear(store.context,it)}
    }

    private fun dismiss(context:Context,block:Block) {
        finishTask?.let{handler.removeCallbacks(it)}
        finishTask=null
        notice?.close()
        notice=null
        context.getSystemService(NotificationManager::class.java).cancel(CardioLockNotice.MONARCH_ID)
        context.getSystemService(AlarmManager::class.java).cancel(action(context,FINISH,block.token))
    }
    private fun clear(context:Context,block:Block) {
        dismiss(context,block)
        active=null
        prefs(context).edit().remove(KEY).commit()
    }

    internal fun action(context:Context,action:String,token:String):PendingIntent {
        val intent=Intent(context,MonarchCardioActionReceiver::class.java).setAction(action)
            .setData(Uri.parse("hunter-cardio://timer/$token"))
        return PendingIntent.getBroadcast(context,0,intent,PendingIntent.FLAG_IMMUTABLE)
    }
}

class MonarchCardioActionReceiver:BroadcastReceiver() {
    override fun onReceive(context:Context,intent:Intent) {
        val token=intent.data?.lastPathSegment?:return
        val signal=intent.action
        if(signal==GuidedCardioNotificationAction.PAUSE) {
            GuidedCardioNotificationAction.pause(token)
            return
        }
        if(signal !in setOf(MonarchCardioTimer.PAUSE,MonarchCardioTimer.SAVE,MonarchCardioTimer.FINISH))return
        val receivedAt=SystemClock.elapsedRealtime()
        val pending=goAsync()
        val app=context.applicationContext
        Thread {
            try {
                val store=HunterRepository.get(app)
                Handler(Looper.getMainLooper()).post {
                    try {
                        if(signal==MonarchCardioTimer.PAUSE) MonarchCardioTimer.toggle(store,token,receivedAt)
                        else MonarchCardioTimer.finish(store,token,receivedAt,automatic=signal==MonarchCardioTimer.FINISH)
                    } finally { pending.finish() }
                }
            } catch(error:Exception) {
                android.util.Log.w("MonarchCardio","Unable to restore countdown",error)
                pending.finish()
            }
        }.start()
    }
}


internal object GuidedCardioNotificationAction {
    const val PAUSE="com.huntersystem.app.cardio.PAUSE_GUIDED"
    private var control:Pair<String,()->Unit>?=null
    var running=false

    fun connect(context:Context,callback:()->Unit):Pair<PendingIntent,()->Unit> {
        val token=UUID.randomUUID().toString()
        control=token to callback
        return MonarchCardioTimer.action(context,PAUSE,token) to {
            if(control?.first==token){control=null;running=false}
        }
    }

    fun pause(token:String) { control?.takeIf{it.first==token}?.second?.invoke() }
}
