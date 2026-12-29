package com.huntersystem.app

import com.huntersystem.app.planning.RoutineDurationPolicy
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.withTimeoutOrNull
import org.json.JSONObject
import kotlin.coroutines.coroutineContext
import kotlin.math.abs

internal data class RoutineBatchResult(val offers:List<JSONObject>,val elapsedMillis:Long,val timedOut:Boolean)
internal typealias RoutineBatchProbe = suspend (count:Int?,seed:String,recent:List<String>,
    allowShortfall:Boolean,onAccepted:(JSONObject)->Unit)->List<JSONObject>

/** One search, one result batch. Intermediate candidates stay private until the
 * search ends; an already validated option is retained on a timely cancellation
 * of an individual search probe. No selection/dose rules are changed here. */
internal suspend fun collectRoutineBatch(
    requestedMinutes:Int,strength:Boolean,specialized:Boolean,allowedCounts:List<Int>,
    profilePreference:Int,variation:String,recent:List<String>,
    budgetMillis:Long=35_000L,generate:RoutineBatchProbe
):RoutineBatchResult {
    require(budgetMillis>0)
    val started=System.nanoTime()
    val band=RoutineDurationPolicy.band(requestedMinutes)
    val candidates=linkedMapOf<String,JSONObject>()
    val lock=Any()
    var timedOut=false
    val probed=mutableSetOf<Int>()
    fun elapsed()=(System.nanoTime()-started)/1_000_000
    fun remaining()=(budgetMillis-elapsed()).coerceAtLeast(0)
    fun nominal(row:JSONObject)=row.i("coordinatedSeconds").toLong()
    fun exact(row:JSONObject)=nominal(row) in band&&!row.b("coordinatedTimeLimitedByDose")
    fun snapshot()=synchronized(lock){candidates.values.toList()}
    fun signatures()=synchronized(lock){candidates.keys.toList()}
    fun accept(row:JSONObject){
        val duration=nominal(row)
        val estimated=maxOf(duration,row.i("learnedEstimatedSeconds",row.i("coordinatedSeconds")).toLong())
        val ids=row.a("items").objects().map{it.s("id")}
        if(ids.size !in 1..10||ids.any(String::isBlank)||ids.distinct().size!=ids.size||
            duration<=0||estimated>band.last) return
        // A short strength option is allowed only when the existing planner
        // explicitly found compatible measured shortfall. Specialized cardio
        // retains its own authored timing (which can be shorter by design).
        if(!specialized && duration !in band && !row.b("coordinatedTimeLimitedByDose"))return
        val key=generatedExerciseSignature(row)
        synchronized(lock){
            val old=candidates[key]
            if(old==null || exact(row)&&!exact(old) ||
                exact(row)==exact(old)&&duration>nominal(old)){
                candidates[key]=row.copyJson()
            }
        }
    }
    suspend fun probe(count:Int?,shortfall:Boolean,limitMillis:Long,seed:String){
        coroutineContext.ensureActive()
        val allowance=minOf(remaining(),limitMillis)
        if(allowance<=0){timedOut=true;return}
        if(count!=null)probed+=count
        val rows=withTimeoutOrNull(allowance){
            generate(count,seed,(recent+signatures()).distinct(),shortfall,::accept)
        }
        if(rows==null)timedOut=true
        else rows.forEach(::accept)
    }
    // The authored formats already enumerate their valid movements; do not
    // substitute synthetic variants or alter their interval/continuous dose.
    if(specialized) probe(null,false,budgetMillis,variation)
    else if(strength){
        val preferred=allowedCounts.filter{it>=3}.ifEmpty{allowedCounts}.distinct()
        // A shortfall-enabled fixed-count search can find real compatible
        // sets early, including a complete option when one fits. Search nearby
        // counts before the expensive strict global duration fallback.
        for(size in preferred.take(3)){
            if(remaining()<=0)break
            probe(size,true,8_000L,if(probed.isEmpty())variation else "$variation|batch-$size")
            if(snapshot().count(::exact)>=6&&probed.size>=2)break
        }
        if(snapshot().count(::exact)<6&&remaining()>0)
            probe(null,false,10_000L,"$variation|strict")
        // Do not stop merely because one row was returned. Try further
        // permitted counts within the SAME time budget.
        for(size in preferred.filterNot{it in probed}){
            if(snapshot().size>=6||remaining()<=0)break
            probe(size,true,5_000L,"$variation|batch-$size")
        }
    }else{
        probe(null,false,15_000L,variation)
        val initialSize=when{
            requestedMinutes<=15->3
            requestedMinutes<=20->4
            requestedMinutes<=30->5
            else->6
        }
        val ordered=(allowedCounts.sortedBy{abs(it-initialSize)}+
            listOf(profilePreference).filter{it in allowedCounts}).distinct()
        for(size in ordered){
            if(snapshot().size>=6||remaining()<=0)break
            probe(size,false,5_000L,"$variation|batch-$size")
        }
    }
    coroutineContext.ensureActive()
    val seen=recent.toSet()
    val sorted=snapshot().sortedWith(compareByDescending<JSONObject>{exact(it)}
        .thenBy{generatedExerciseSignature(it) in seen}.thenByDescending(::nominal))
    val result=if(specialized)sorted else {
        // Prioritize genuine full-duration results, but fill open positions
        // with independently valid shorter alternatives. Vary exercise count
        // before filling from the same count whenever those choices exist.
        fun diverse(rows:List<JSONObject>)=rows.distinctBy{it.a("items").length()}+
            rows.filterNot{it in rows.distinctBy{r->r.a("items").length()}}
        (diverse(sorted.filter(::exact))+diverse(sorted.filterNot(::exact))).take(6)
    }
    return RoutineBatchResult(result,elapsed(),timedOut||remaining()==0L)
}
