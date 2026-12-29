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
        synchronized(lock){
            val old=candidates[key]
            if(old==null || exact(row)&&!exact(old) ||
                exact(row)==exact(old)&&duration>nominal(old)){
                candidates[key]=row.copyJson()
            }
        }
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
    // Preserve the established automatic planner as the first and ordinary
    // path. A successful six-result batch is returned in its ORIGINAL order,
    // without running any fixed-count searches or replacing its selections.
    val direct=probe(null,false,if(specialized)budgetMillis else 15_000L,variation)
    coroutineContext.ensureActive()
    if(!specialized && direct!=null && direct.size>=6 && direct.take(6).all(::exact))
        return RoutineBatchResult(direct.take(6),elapsed(),timedOut)
    // Only a genuinely incomplete/constrained direct search triggers bounded
    // fallback. Authored cardio formats already enumerate their movements.
    if(!specialized && snapshot().count(::exact)<6 && strength){
        val preferred=allowedCounts.filter{it>=3}.ifEmpty{allowedCounts}.distinct()
        for(size in preferred){
            if(remaining()<=0||snapshot().count(::exact)>=6)break
            // A complete set of safe short alternatives needs no additional
            // probes after the nearby counts have had a chance to fit exactly.
            if(snapshot().size>=6&&probed.size>=2)break
            probe(size,true,if(probed.size<2)8_000L else 5_000L,"$variation|batch-$size")
        }
    }else if(!specialized && !strength && snapshot().size<6){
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
