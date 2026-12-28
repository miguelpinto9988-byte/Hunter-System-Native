package com.huntersystem.app

import android.app.job.JobScheduler
import android.content.Context
import android.media.MediaPlayer

object TimerSound{fun play(context:Context){runCatching{MediaPlayer.create(context,R.raw.timer_finished)?.apply{setOnCompletionListener{it.release()};setOnErrorListener{mp,_,_->mp.release();true};start()}}}}

/** Retire the old periodic publication feed without affecting other alarm or job IDs. */
internal fun cancelLegacyCreatorFeed(context:Context) {
    runCatching { context.getSystemService(JobScheduler::class.java)?.cancel(2195) }
}
