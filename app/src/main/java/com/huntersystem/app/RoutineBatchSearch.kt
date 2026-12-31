package com.huntersystem.app

import com.huntersystem.app.planning.RoutineDurationPolicy
import com.huntersystem.app.planning.RoutineVariety
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.withTimeoutOrNull
import org.json.JSONObject
import kotlin.coroutines.coroutineContext
import kotlin.math.abs

internal data class RoutineBatchResult(val offers:List<JSONObject>,val elapsedMillis:Long,val timedOut:Boolean)
internal typealias RoutineBatchProbe = suspend (count:Int?,seed:String,recent:List<String>,
    allowShortfall:Boolean,onAccepted:(JSONObject)->Unit)->List<JSONObject>

/** One search, one result batch. Validated candidates may be shown while the
 * remaining search continues; an already valid option is retained on a timely cancellation
 * of an individual search probe. No selection/dose rules are changed here. */
internal suspend fun collectRoutineBatch(
    requestedMinutes:Int,strength:Boolean,specialized:Boolean,allowedCounts:List<Int>,
    profilePreference:Int,variation:String,recent:List<String>,
    budgetMillis:Long=35_000L,quickPreview:Boolean=false,
    onProgress:((List<JSONObject>)->Unit)?=null,familyOf:(String)->String={it},generate:RoutineBatchProbe
):RoutineBatchResult {
    require(budgetMillis>0)
    val started=System.nanoTime()
    val band=RoutineDurationPolicy.band(requestedMinutes)
    val candidates=linkedMapOf<String,JSONObject>()
    val lock=Any()
    var timedOut=false
    var lastPublished=-1L
    val probed=mutableSetOf<Int>()
    fun elapsed()=(System.nanoTime()-started)/1_000_000
    fun remaining()=(budgetMillis-elapsed()).coerceAtLeast(0)
    fun nominal(row:JSONObject)=row.i("coordinatedSeconds").toLong()
    fun exact(row:JSONObject)=nominal(row) in band&&!row.b("coordinatedTimeLimitedByDose")
    fun snapshot()=synchronized(lock){candidates.values.toList()}
    fun signatures()=synchronized(lock){candidates.keys.toList()}
    fun valid(row:JSONObject):Boolean{
        val duration=nominal(row)
        val estimated=maxOf(duration,row.i("learnedEstimatedSeconds",row.i("coordinatedSeconds")).toLong())
        val ids=row.a("items").objects().map{it.s("id")}
        if(ids.size !in 1..10||ids.any(String::isBlank)||ids.distinct().size!=ids.size||
            duration<=0||estimated>band.last) return false
        // A short strength option is allowed only when the existing planner
        // explicitly found compatible measured shortfall. Specialized cardio
        // retains its own authored timing (which can be shorter by design).
        return specialized || duration in band || row.b("coordinatedTimeLimitedByDose")
    }
    fun accept(row:JSONObject){
        if(!valid(row))return
        val duration=nominal(row)
        val key=generatedExerciseSignature(row)
        val update=synchronized(lock){
            val old=candidates[key]
            if(old==null || exact(row)&&!exact(old) ||
                exact(row)==exact(old)&&duration>nominal(old)){
                candidates[key]=row.copyJson()
                val now=elapsed()
                if(onProgress!=null&&(lastPublished<0||now-lastPublished>=500L)){
                    lastPublished=now
                    val rows=candidates.values.sortedByDescending(::exact)
                    (RoutineVariety.diversify(rows.filter(::exact),recent,familyOf,::generatedExerciseSignature)+
                        RoutineVariety.diversify(rows.filterNot(::exact),recent,familyOf,::generatedExerciseSignature)).map{it.copyJson()}
                }else null
            }else null
        }
        if(update!=null)onProgress?.invoke(update)
    }
    suspend fun probe(count:Int?,shortfall:Boolean,limitMillis:Long,seed:String):List<JSONObject>?{
        coroutineContext.ensureActive()
        val allowance=minOf(remaining(),limitMillis)
        if(allowance<=0){timedOut=true;return null}
        if(count!=null)probed+=count
        val rows=withTimeoutOrNull(allowance){
            generate(count,seed,(recent+signatures()).distinct(),shortfall,::accept)
        }
        if(rows==null)timedOut=true
        else rows.forEach(::accept)
        return rows?.filter(::valid)?.distinctBy(::generatedExerciseSignature)
    }
    // Preserve the established automatic planner as the first path. Collect
    // the accepted original options and, when there is time, other permitted
    // exercise counts. No card count truncates the bounded search or display.
    if(quickPreview&&strength&&!specialized){
        val starter=allowedCounts.filter{it in 1..3}.maxOrNull()?:allowedCounts.minOrNull()
        if(starter!=null)probe(starter,true,1_500L,"$variation|initial")
    }
    val directLimit=when {
        specialized -> budgetMillis
        requestedMinutes>=45 -> minOf(budgetMillis,30_000L)
        else -> 15_000L
    }
    val direct=probe(null,false,directLimit,variation)
    coroutineContext.ensureActive()
    val directCounts=(direct.orEmpty()+snapshot()).map{it.a("items").length()}.toSet()
    // Authored cardio already enumerates its valid movements. General options
    // and strength use the same total time budget in both libraries.
    if(!specialized && strength){
        val preferred=allowedCounts.filter{it>=3}.ifEmpty{allowedCounts}.distinct()
        for(size in preferred.filterNot{it in directCounts}){
            if(remaining()<=0)break
            probe(size,true,if(probed.size<2)8_000L else 5_000L,"$variation|batch-$size")
        }
    }else if(!specialized){
        val initialSize=when{
            requestedMinutes<=15->3
            requestedMinutes<=20->4
            requestedMinutes<=30->5
            else->6
        }
        val ordered=(allowedCounts.sortedBy{abs(it-initialSize)}+
            listOf(profilePreference).filter{it in allowedCounts}).distinct()
        for(size in ordered.filterNot{it in directCounts}){
            if(remaining()<=0)break
            probe(size,false,5_000L,"$variation|batch-$size")
        }
    }
    coroutineContext.ensureActive()
    val seen=recent.toSet()
    val directOrder=direct.orEmpty().map(::generatedExerciseSignature).withIndex().associate{it.value to it.index}
    val sorted=snapshot().sortedWith(compareByDescending<JSONObject>{exact(it)}
        .thenBy{generatedExerciseSignature(it) in seen}
        .thenBy{directOrder[generatedExerciseSignature(it)]?:Int.MAX_VALUE}
        .thenByDescending(::nominal))
    // Keep the duration and dosage priority. Within each group, put routines
    // with less overlap first, including alternatives with the same count.
    val result=RoutineVariety.diversify(sorted.filter(::exact),recent,familyOf,::generatedExerciseSignature)+
        RoutineVariety.diversify(sorted.filterNot(::exact),recent,familyOf,::generatedExerciseSignature)
    return RoutineBatchResult(result,elapsed(),timedOut||remaining()==0L)
}
