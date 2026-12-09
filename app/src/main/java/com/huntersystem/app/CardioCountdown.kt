package com.huntersystem.app

/** The clock uses elapsed time (including deep sleep), not the editable wall clock. */
internal data class CardioCountdown(val startedAt:Long,val durationSeconds:Int) {
    val endsAt get()=startedAt+durationSeconds*1000L
    fun elapsed(now:Long) = ((now-startedAt).coerceIn(0L,durationSeconds*1000L)/1000L).toInt()
    fun remaining(now:Long) = durationSeconds-elapsed(now)
}

internal fun cardioClockText(seconds:Int):String {
    val n=seconds.coerceAtLeast(0)
    return "${n/60}:${(n%60).toString().padStart(2,'0')}"
}

internal fun showCardioNotice(appVisible:Boolean,deviceLocked:Boolean,remainingMillis:Long):Boolean =
    remainingMillis>0L && (!appVisible || deviceLocked)
