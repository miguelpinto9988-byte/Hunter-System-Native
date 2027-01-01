package com.huntersystem.app

import com.huntersystem.app.planning.*
import org.json.JSONObject
import java.time.LocalDate

/**
 * Long healthy-adult sessions may combine the selected strength block with
 * explicit preparation, low-demand conditioning and cooldown. Never change a
 * main exercise, its sets, targets, confirmed weight or configured rests.
 *
 * AHA Warm Up, Cool Down (5–10 min phases, 10–30 s stretching)
 * https://www.heart.org/en/healthy-living/exercise-and-physical-activity/fitness-basics/warm-up-cool-down
 * HHS Physical Activity Guidelines, 2nd ed., pp. 72, 89–90: gradual
 * progression, light/moderate activity; no prescribed strength duration.
 * Cardio work/rest is drawn from our reviewed guidedCardioRoutines policy.
 * These are product ceilings, not personalized medical clearance.
 */
internal object LongRoutineCompletion {
    const val BEFORE="longRoutineBefore"
    const val AFTER="longRoutineAfter"
    private val gentleCardio=setOf("seatedpunch","gym-bike30","gym-recumbent30","gym-elliptical30")
    private fun eligibleProfile(planner:Planner,p:JSONObject)=
        p.i("age")>=18 && !planner.rules.active(p) && planner.rules.gate(p).ok && !planner.rules.reduced(p)

    /** Revalidate stored activity before playback, especially after profile edits.
     * A stale or incompatible block is omitted as a whole. */
    fun extras(planner:Planner,day:JSONObject,p:JSONObject,allowed:(Exercise)->Boolean):Pair<List<JSONObject>,List<JSONObject>> {
        val before=day.a(BEFORE).objects();val after=day.a(AFTER).objects()
        if(before.isEmpty()&&after.isEmpty())return emptyList<JSONObject>() to emptyList()
        if(!day.b("longRoutineBalanced")||!eligibleProfile(planner,p))return emptyList<JSONObject>() to emptyList()
        fun valid(step:JSONObject,beforePhase:Boolean):Boolean {
            val kind=step.s("kind");val seconds=step.i("seconds")
            if(kind=="rest")return !beforePhase&&seconds in 30..75&&step.s("id").isBlank()
            val e=planner.catalog.byId[step.s("id")]?:return false
            if(!allowed(e)||e.impact||e.power||e.validationBlocked||planner.catalog.blockedNewSelection(e)||
                e.raw.b("requiresSupervision")||e.raw.b("highSkill46"))return false
            return when(kind){
                "preparation","cooldown" -> (kind=="preparation")==beforePhase &&
                    if(e.type=="mobility")seconds in 10..30 else
                    e.id in gentleCardio && e.type=="cardio" && seconds in 10..180
                "conditioning" -> !beforePhase && e.type=="cardio" && e.unit=="sec" &&
                    CardioProgression.tier(e)==0 && seconds in 10..900 &&
                    (!step.b("continuous") || e.id in CardioProgression.continuousIds &&
                     (e.id!="jog" || "space" in p.a("materials46").strings()))
                else -> false
            }
        }
        if(before.sumOf{it.i("seconds")}>600||after.filter{it.s("kind")=="cooldown"}.sumOf{it.i("seconds")}>600||
           after.filter{it.s("kind") in setOf("conditioning","rest")}.sumOf{it.i("seconds")}>1080||
           before.any{!valid(it,true)}||after.any{!valid(it,false)})return emptyList<JSONObject>() to emptyList()
        return before to after
    }

    fun playbackBlocker(planner:Planner,day:JSONObject,p:JSONObject):String? {
        if(!day.b("longRoutineBalanced"))return null
        val (before,after)=extras(planner,day,p){planner.rules.compatible(it,p)}
        return if(before.size==day.a(BEFORE).length()&&after.size==day.a(AFTER).length())null
        else "La parte complementaria de esta sesión ya no es compatible con tu perfil. Revisa las restricciones antes de continuar."
    }

    fun complete(planner:Planner,plan:JSONObject,p:JSONObject,minutes:Int,mode:String,
                 category:Category,requestedLevel:Int,date:LocalDate,adaptation:Adaptation,
                 learnedPace:Map<String,Double>,strain:Boolean,trace:((String)->Unit)?=null):JSONObject?{
        if(minutes !in RoutineDurationPolicy.supported||!eligibleProfile(planner,p)||strain||
            adaptation in setOf(Adaptation.RECOVER_ONE,Adaptation.REDUCE_TWO)||
            plan.a("items").length() !in 1..AutomaticTimedCount.MAX)return null
        val base=planner.steps(plan,p)
        if(base.isEmpty())return null
        val band=RoutineDurationPolicy.band(minutes)
        fun predicted(rows:List<JSONObject>)=rows.sumOf{ row->
            CoordinatorLocalLearning.predictedStep(row.i("seconds").coerceAtLeast(0),
                if(row.s("kind")=="exercise"&&row.s("unit")=="reps")learnedPace[row.s("id")]?:1.0 else 1.0)
        }
        val nominal=base.sumOf{it.i("seconds").toLong()};val estimate=predicted(base)
        // Preserve a substantial strength block before adding low-demand
        // phases; a third of the guided minimum allows one minute of timing tolerance.
        if(nominal*3+180<band.first || estimate*3+180<band.first)return null
        val required=maxOf(band.first-nominal,band.first-estimate)
        val budget=minOf(band.last-nominal,band.last-estimate)
        if(required<=0 || budget<required)return null

        val catalog=planner.catalog
        fun safe(e:Exercise)= !e.impact&&!e.power&&!e.validationBlocked&&!catalog.blockedNewSelection(e)&&
            !e.raw.b("requiresSupervision")&&!e.raw.b("highSkill46")&&planner.rules.compatible(e,p)
        val used=base.map{it.s("id")}.filter(String::isNotBlank).toSet()
        val usedFamilies=base.mapTo(mutableSetOf()){catalog.routineFamily(it.s("id"))}
        val phaseMoves=catalog.activeExercises.filter{e->
            e.id !in used && catalog.routineFamily(e.id) !in usedFamilies && safe(e) &&
            ((e.type=="mobility" && e.raw.i("level")==0 && !e.recordsExternalLoad) ||
             (e.id in gentleCardio && e.type=="cardio"&&e.unit=="sec"&&(!e.gym||mode=="gym")))
        }.sortedWith(compareByDescending<Exercise>{it.id in gentleCardio}
            .thenByDescending{TimedRoutineComplements.matches(category,it)}.thenBy{it.id})
            .distinctBy{catalog.routineFamily(it.id)}
        val before=mutableListOf<JSONObject>();val cooling=mutableListOf<JSONObject>();val conditioning=mutableListOf<JSONObject>()
        val usedBefore=mutableSetOf<String>();val usedAfter=mutableSetOf<String>()
        var extra=0L
        fun addPhase(rows:MutableList<JSONObject>,phaseUsed:MutableSet<String>,kind:String,existing:Int,ceiling:Int){
            val left=(ceiling-existing-rows.sumOf{it.i("seconds")}).coerceAtLeast(0)
            var remaining=if(extra<required)minOf(left.toLong(),budget-extra,maxOf(10L,required-extra)).toInt()else 0
            for(e in phaseMoves){
                if(remaining<10)break
                if(!phaseUsed.add(e.id)||!usedFamilies.add(catalog.routineFamily(e.id)))continue
                val cap=if(e.type=="mobility")30 else 180
                val seconds=minOf(cap,remaining)
                if(seconds<10)break
                rows+=obj("id" to e.id,"kind" to kind,"label" to e.name,"unit" to "sec","target" to seconds,"seconds" to seconds)
                extra+=seconds;remaining-=seconds
            }
        }
        val opening=base.filter{it.s("kind")=="preparation"}.sumOf{it.i("seconds")}
        val closing=base.filter{it.s("kind")=="cooldown"}.sumOf{it.i("seconds")}
        val phaseLimit=if(minutes>=45)600 else minOf(480,minutes*10)
        val initialPhase=minOf(300,phaseLimit)
        addPhase(before,usedBefore,"preparation",opening,initialPhase)
        addPhase(cooling,usedAfter,"cooldown",closing,initialPhase)
        if(extra<required){
            val maxBlock=minOf(1080L,budget-extra,minutes*18L)
            val remaining=(required-extra).coerceAtMost(maxBlock)
            // Reuse the established level-zero cardio session options and
            // their authored work/rest intervals, never extrapolate vigorous work.
            val modes=if(mode=="gym")listOf("gym","offline")else listOf("offline")
            val options=mutableListOf<List<JSONObject>>()
            for(m in modes)for(continuous in listOf(true,false)){
                val offers=guidedCardioRoutines(planner,m,0,25,p,date,true,false,continuous,adaptation,
                    preparedWithinStrengthSession=opening+before.sumOf{it.i("seconds")}>=300)
                for(offer in offers){
                    val e=catalog.byId[offer.a("items").optJSONObject(0)?.s("id")?:continue]?:continue
                    if(!safe(e)||catalog.routineFamily(e.id) in usedFamilies||e.unit!="sec"||CardioProgression.tier(e)!=0)continue
                    val cardio=planner.steps(offer,p).filter{it.s("kind") in setOf("exercise","rest")}
                    if(continuous){
                        val original=cardio.firstOrNull{it.s("kind")=="exercise"}?:continue
                        val seconds=minOf(original.i("seconds").toLong(),maxBlock,remaining).toInt()
                        if(seconds>=60)options+=listOf(obj("kind" to "conditioning","id" to e.id,"label" to e.name+" · ritmo suave y conversacional","seconds" to seconds,"target" to seconds,"unit" to "sec","continuous" to true))
                    }else{
                        var completed=0;val block=mutableListOf<JSONObject>()
                        for(row in cardio){
                            val segment=row.i("seconds")
                            if(block.sumOf{it.i("seconds")}+segment>maxBlock)break
                            if(row.s("kind")=="exercise"){
                                completed++
                                block+=obj("kind" to "conditioning","id" to e.id,"label" to e.name+" · ritmo suave","seconds" to segment,"target" to segment,"unit" to "sec")
                                if(completed>=2)options+=block.toList()
                            }else block+=obj("kind" to "rest","label" to "Recuperación de cardio","seconds" to segment)
                        }
                    }
                }
            }
            val blocks=options.map{block->block to block.sumOf{it.i("seconds")}}
                .filter{it.second in 10..maxBlock}
            var cardioBudget=minOf(maxBlock,budget-extra)
            var cardioNeeded=(required-extra).coerceAtLeast(0)
            var attempts=0
            while(cardioBudget>=10 && cardioNeeded>0 && attempts++<12){
                val fitting=blocks.filter{it.second<=cardioBudget && it.second<=cardioNeeded}
                val next=fitting.maxByOrNull{it.second}
                    ?:blocks.filter{it.second<=cardioBudget}.minByOrNull{it.second}
                if(next==null){
                    // A short, guided finish can bridge small rounding gaps
                    // without extending an authored interval beyond its source.
                    val template=blocks.asSequence().flatMap{it.first.asSequence()}
                        .firstOrNull{it.s("kind")=="conditioning"}?:break
                    val seconds=minOf(60,cardioBudget.toInt())
                    if(seconds<10)break
                    conditioning+=template.copyJson().put("seconds",seconds).put("target",seconds)
                    extra+=seconds
                    break
                }
                conditioning.addAll(next.first)
                extra+=next.second
                cardioBudget-=next.second
                cardioNeeded=(required-extra).coerceAtLeast(0)
                next.first.filter{it.s("kind")=="conditioning"}
                    .map{catalog.routineFamily(it.s("id"))}.forEach(usedFamilies::add)
            }
        }
        if(extra<required)addPhase(before,usedBefore,"preparation",opening,phaseLimit)
        if(extra<required)addPhase(cooling,usedAfter,"cooldown",closing,phaseLimit)
        if(extra<required){
            for((rows,kind,existing) in listOf(Triple(before,"preparation",opening),Triple(cooling,"cooldown",closing))){
                if(extra>=required)break
                val room=(phaseLimit-existing-rows.sumOf{it.i("seconds")}).coerceAtLeast(0)
                val template=rows.firstOrNull{it.s("kind")==kind}?:continue
                val seconds=minOf(30,room,maxOf(10L,required-extra).toInt())
                if(seconds<10)continue
                rows+=template.copyJson().put("seconds",seconds).put("target",seconds)
                extra+=seconds
            }
        }
        if(extra<required || extra>budget){trace?.invoke("LONG_COMPLETION_INSUFFICIENT:$extra/$required prep=${before.sumOf{it.i("seconds")}} cardio=${conditioning.sumOf{it.i("seconds")}} cooldown=${cooling.sumOf{it.i("seconds")}}");return null}
        val result=plan.copyJson().put(BEFORE,arr(before)).put(AFTER,arr(conditioning+cooling))
            .put("longRoutineBalanced",true)
        val rendered=planner.steps(result,p)
        val actual=rendered.sumOf{it.i("seconds").toLong()};val predicted=predicted(rendered)
        if(actual !in band||predicted !in band){trace?.invoke("LONG_COMPLETION_ACTUAL:$actual/$predicted target=$band extra=$extra");return null}
        val clock=TrainingSessionCoordinator.sessionClock(rendered.map{it.s("kind") to it.i("seconds").toLong()})
        return result.put("coordinatedSeconds",actual).put("learnedEstimatedSeconds",if(predicted>actual)predicted else 0)
            .put("minutes",((maxOf(actual,predicted)+59)/60).toInt()).put("coordinatedTimeLimitedByDose",false)
            .put("bodyMapCompatibleShortfall",false)
            .put("coordinatedTimeline",obj("work" to clock.work,"rest" to clock.rest,"preparation" to clock.preparation,"transition" to clock.transition))
            .put("description","Fuerza del grupo elegido, preparación, acondicionamiento suave y vuelta a la calma, con la dosis de fuerza original. Baja el ritmo o termina si aparece malestar.")
    }
}
