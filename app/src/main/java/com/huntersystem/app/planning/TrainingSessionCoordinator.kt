package com.huntersystem.app.planning

import java.time.LocalDate

/** Orquesta decisiones; los historiales y las fuentes se leen fuera del motor. */
data class TrainingHistory(
    val efforts: List<EffortObservation> = emptyList(),
    val participation: List<Participation> = emptyList(),
    val interruptions: List<SessionInterruption> = emptyList(),
    val phases: Map<Category, TechnicalPhase> = emptyMap()
)

data class CoordinatedTrainingPlan(
    val mission: DailyMission,
    val adaptation: Adaptation,
    val checkpoint: TechnicalCheckpoint?
)

internal data class CoordinatedRepetitions(val targets: List<Int>, val change: Int)
internal data class RecordedTrial(val id: String, val slot: String, val day: LocalDate,
                                  val milestone: Int, val effort: Int?, val interrupted: Boolean,
                                  val introduced: Boolean = true)
internal data class TechnicalTrial(val id: String, val slot: String, val milestone: Int,
                                   val isNew: Boolean)

internal data class TimedFamilyChoice<T>(
    val row:T, val total:Int, val rest:Int, val technical:Int, val preference:Int
)

object TrainingSessionCoordinator {
    /** Preference is a ranking signal, never permission to increase load or bypass eligibility.
     * Omitted days with no record are neutral. Older omissions expire instead of blacklisting a movement. */
    fun movementPreferences(on:LocalDate, participation:List<Participation>):Map<String,Int> =
        participation.filter{it.date>=on.minusDays(21)&&it.date<on&&it.status!=ParticipationStatus.PENDING}
            .groupBy{it.variantId}.mapValues { (_, decisions) ->
                decisions.groupBy{it.date}.values.map { sameDay ->
                    val recent=sameDay.first().date>=on.minusDays(7)
                    when {
                        sameDay.any{it.interrupted||it.status==ParticipationStatus.SKIPPED} -> if(recent) -18 else -8
                        sameDay.any{it.status==ParticipationStatus.COMPLETED} -> if(recent) 5 else 2
                        else -> 0
                    }
                }.sum().coerceIn(-45,18)
            }

    /** Choose one feasible daily plan, then accept useful upgrades individually.
     * The renderer is supplied by the caller: estimating rest twice would diverge. */
    internal fun <T> fitDaily(
        preferred:List<T>, affordable:List<T>, compact:List<T>, seconds: (List<T>)->Long, budget:Long
    ): List<T> {
        if(seconds(preferred)<=budget)return preferred
        if(affordable.size==preferred.size&&seconds(affordable)<=budget){
            val result=affordable.toMutableList()
            for(i in result.indices){
                val before=result[i]
                result[i]=preferred[i]
                if(seconds(result)>budget)result[i]=before
            }
            return result
        }
        if(seconds(compact)<=budget)return compact
        val result=mutableListOf<T>()
        for(row in compact)if(seconds(result+row)<=budget)result+=row
        return result
    }

    internal data class TimeFit(val seconds:Long,val budget:Long) {
        val shortfall get() = (budget-seconds).coerceAtLeast(0)
        val substantialGap get() = seconds>0 && shortfall>=maxOf(300L,budget/4)
    }

    internal fun durationBand(minutes: Int): LongRange = RoutineDurationPolicy.band(minutes)

    /** One compatible dose per exercise. Keep several durations in play so
     * an early accessory does not consume the budget for a later priority. */
    internal fun <T> fitGenerated(
        options: List<List<T>>, budget: Long, seconds: (List<T>) -> Long,
        minimumSeconds: Long = 0L, priorityWork: (T) -> Long = { 0L }
    ): List<T>? {
        if (options.isEmpty() || options.any { it.isEmpty() } || budget <= 0) return null
        val floor = options.map { it.first() }
        fun order() = compareByDescending<Triple<List<T>, Long, Long>> { it.second >= minimumSeconds }
            .thenByDescending { if (it.second >= minimumSeconds) it.third else 0L }
            .thenByDescending { it.second }
        val scores = mutableMapOf<T, Long>()
        fun affinity(rows: List<T>) = rows.sumOf { scores.getOrPut(it) { priorityWork(it) } }
        var frontier = listOf(floor)
        for (index in options.indices) {
            val choices = frontier.flatMap { rows ->
                options[index].map { choice -> rows.toMutableList().apply { set(index, choice) }.toList() }
            }.distinct().mapNotNull { rows ->
                val time = seconds(rows)
                if (time > budget) null else Triple(rows, time, affinity(rows))
            }
            // A candidate per time bucket plus the strongest goal-aligned candidates.
            val buckets = choices.groupBy { it.second / 15L }.values.mapNotNull { it.minWithOrNull(order()) }
                .sortedBy { it.second }
            val bestAtTime = if (buckets.size <= 16) buckets else
                (0..15).map { buckets[it * buckets.lastIndex / 15] }
            frontier = (bestAtTime + choices.sortedWith(order()).take(8)).distinct().map { it.first }
            if (frontier.isEmpty()) return null
        }
        return frontier.map { Triple(it, seconds(it), affinity(it)) }.minWithOrNull(order())?.first
    }

    /** Bounded multiple-choice knapsack: every transition consumes one family.
     * Totals include each set's existing rest; the final set loses its following rest.
     * Five-second bins keep UI latency bounded. The guide decides exact feasibility. */
    internal fun <T> fitFamilies(
        families:List<List<TimedFamilyChoice<T>>>, count:Int, band:LongRange, maxTechnical:Int,
        checkpoint:()->Unit = {}, accept:(List<T>)->Boolean
    ):List<T>? {
        data class Node<T>(val total:Int,val score:Int,val choice:TimedFamilyChoice<T>?,val prev:Node<T>?)
        val maxTime=(band.last+90).toInt()
        val bins=maxTime/5+1
        val levels=maxTechnical+1
        val states=Array(count+1){ arrayOfNulls<Node<T>>(bins*levels) }
        states[0][0]=Node(0,0,null,null)
        for((index,family) in families.withIndex()) {
            checkpoint()
            for(size in minOf(count-1,index) downTo 0) {
                for(key in states[size].indices) {
                    if(key % 256 == 0) checkpoint()
                    val node=states[size][key]?:continue
                    val technical=key/bins
                    for(next in family) {
                        val level=technical+next.technical
                        val time=node.total+next.total
                        if(level>maxTechnical||time>maxTime)continue
                        val slot=level*bins+time/5
                        val score=node.score+next.preference
                        if((states[size+1][slot]?.score?:-1)<score)
                            states[size+1][slot]=Node(time,score,next,node)
                    }
                }
            }
        }
        val target=(band.first+band.last)/2
        for(node in states[count].filterNotNull().sortedBy{ kotlin.math.abs(it.total-60+45-target) }) {
            checkpoint()
            val chosen=generateSequence(node){it.prev}.mapNotNull{it.choice}.toList()
            // Rest after the last movement isn't included; try each distinct ending.
            for(last in chosen.distinctBy{it.rest}) {
                val rows=chosen.filterNot{it===last}.map{it.row}+last.row
                if(accept(rows))return rows
            }
        }
        return null
    }

    /** All totals between the already approved per-set limits. The split
     * never adds a set or exceeds the upper repetition limit for that set. */
    internal fun timedSetTargets(sets:Int,minimum:Int,maximum:Int):Sequence<List<Int>> {
        require(sets in 1..30 && minimum in 1..maximum)
        return (sets*minimum..sets*maximum).asSequence().map { total ->
            List(sets) { i -> total/sets + if(i<total%sets)1 else 0 }
        }
    }

    /** Keep the time estimate typed. It describes the plan, never a measured elapsed time. */
    internal data class SessionClock(val work:Long,val rest:Long,val preparation:Long,val transition:Long) {
        val total get()=work+rest+preparation+transition
    }

    internal fun sessionClock(steps:List<Pair<String,Long>>):SessionClock {
        val totals=steps.groupBy({it.first},{it.second.coerceAtLeast(0L)})
            .mapValues{it.value.sum()}
        val work=listOf("exercise","work","conditioning").sumOf{totals[it]?:0L}
        val rest=totals["rest"]?:0L
        val preparation=listOf("preparation","cooldown").sumOf{totals[it]?:0L}
        return SessionClock(work,rest,preparation,totals.values.sum()-work-rest-preparation)
    }

    /** The next real increment may be too large. A move in volume or number
     * of sets and a move in load are independent decisions. */
    internal fun assignedLoad(reference:LoadReference, inventory:List<Double>, allowIncrease:Boolean,
                              madeVolumeChange:Boolean):Double? {
        val available=inventory.mapNotNull(ConfirmedLoadPolicy::kilos).toSet()
        val previous=reference.rememberedKg?.let(ConfirmedLoadPolicy::kilos)?.takeIf{it in available}
            ?:return null
        val next=reference.candidateKg?.let(ConfirmedLoadPolicy::kilos)
        if(!allowIncrease||madeVolumeChange||next==null||next !in available||next<=previous||
            10L*next>11L*previous)return previous/100.0
        return next/100.0
    }

    /** Do not multiply a survey adjustment by the number of series. Split
     * the same total when it exceeds the catalog's per-series ceiling. */
    internal fun repetitions(effort: Int?, prior: List<Int>, ceiling: Int, maxSets: Int,
                             suppressIncrease: Boolean = false): CoordinatedRepetitions? {
        if (prior.isEmpty() || prior.size > 30 || prior.any { it !in 1..300 } ||
            ceiling !in 1..300 || maxSets !in 1..30) return null
        val change = VolumeProgressionEngine.repetitionDelta(effort)
            .let { if (suppressIncrease) it.coerceAtMost(0) else it }
        val lastTotal = prior.sum()
        val total = (lastTotal + change).coerceIn(1, ceiling * maxSets)
        val sets = maxOf(minOf(prior.size,maxSets), (total + ceiling - 1) / ceiling)
            .coerceAtMost(total)
        val reps = List(sets) { i -> total / sets + if(i < total % sets) 1 else 0 }
        return CoordinatedRepetitions(reps, total - lastTotal)
    }

    // The catalogue initializes new movements. A confirmed advanced dose keeps
    // its actual distribution, with one survey delta for the entire exercise.
    internal fun advancedTargets(prior: List<Int>, effort: Int, timed: Boolean,
                                 allowGrowth: Boolean): CoordinatedRepetitions? {
        // Match the editor and backup format, including when splitting a full set.
        val perSet = if (timed) 3600 else 300
        if (prior.size !in 1..30 || prior.any { it !in 1..perSet } || effort !in 1..7) return null
        val delta = if (allowGrowth) VolumeProgressionEngine.repetitionDelta(effort) else 0
        val targets = prior.toMutableList()
        repeat(delta) {
            val slot = targets.indices.minBy { targets[it] }
            if (targets[slot] < perSet) targets[slot]++
            else if (targets.size < 30) {
                val total = targets.sum() + 1
                val count = targets.size + 1
                targets.clear()
                repeat(count) { targets.add(total / count + if (it < total % count) 1 else 0) }
            }
        }
        return CoordinatedRepetitions(targets, targets.sum() - prior.sum())
    }

    internal fun technicalTrials(
        date: LocalDate, since: LocalDate, category: Category, history: TrainingHistory,
        selected: List<ActivityMetadata>, candidates: List<ActivityMetadata>, previous: List<RecordedTrial>,
        allowUpshift: Boolean, scheduledDaysPerWeek: Int = 2
    ): List<TechnicalTrial> {
        if (!allowUpshift) return emptyList()
        val window = TechnicalReviewCalendar.window(date,since)
        val adaptation = CategoryEffortPolicy.decide(history.efforts,date,category,history.interruptions)
        if (adaptation in setOf(Adaptation.RECOVER_ONE,Adaptation.REDUCE_TWO)) return emptyList()
        val recent = previous.filter { it.day < date && !it.day.isBefore(since) }
        val latest = recent.groupBy { it.id }.mapValues { (_, rows) -> rows.maxBy { it.day } }
        val practiced = history.participation.filter { it.date < date && it.category == category &&
            it.status == ParticipationStatus.COMPLETED }.map { it.variantId }.toSet()
        val used = selected.map { it.id }.toMutableSet()
        val usedFamilies = selected.associate { it.id to it.familyId }.toMutableMap()
        val additions = mutableListOf<TechnicalTrial>()
        fun insert(row: ActivityMetadata, slot: ActivityMetadata, milestone: Int, isNew: Boolean) {
            additions += TechnicalTrial(row.id,slot.id,milestone,isNew)
            used.remove(slot.id); used.add(row.id)
            usedFamilies.remove(slot.id); usedFamilies[row.id] = row.familyId
        }
        fun compatibleVariant(row: ActivityMetadata, slot: ActivityMetadata) =
            row.id !in used && row.category == category && row.workUnit == slot.workUnit &&
                row.typeId == slot.typeId && row.familyId !in usedFamilies.filterKeys { it != slot.id }.values
        val completed = latest.values.filter { !it.interrupted && (it.effort ?: 0) in 1..7 }
        for (accepted in completed.sortedWith(compareByDescending<RecordedTrial>{it.day}.thenBy{it.id})) {
            if(accepted.id in used) {
                additions += TechnicalTrial(accepted.id,accepted.id,accepted.milestone,false)
                continue
            }
            val row = candidates.firstOrNull { it.id == accepted.id } ?: continue
            val slot = selected.firstOrNull { it.id !in additions.map { a -> a.slot } &&
                it.technicalLevel <= row.technicalLevel && compatibleVariant(row,it) } ?: continue
            insert(row,slot,accepted.milestone,false)
        }
        val evidenceDays = if(scheduledDaysPerWeek == 1) 14L else 7L
        val lastCategoryEffort=CategoryEffortPolicy.latest(history.efforts,date,category)
        val easyDates = history.efforts.asSequence().filter {
            it.date >= since && it.date >= date.minusDays(evidenceDays) && it.date < date &&
                it.category == category && it.completed && !it.interrupted && it.rpe in 1..3
        }.map{it.date}.distinct().count()
        if (window == null ||
            recent.any { it.introduced && it.milestone == window.milestone && window.contains(it.day) } ||
            easyDates < 2 ||
            lastCategoryEffort?.rpe !in listOf(1,2,3)) return additions
        // Without individual feedback, don't stack fresh trials on top of a pending one.
        if (latest.values.any { it.effort == null && !it.interrupted && it.day > date.minusDays(7) })
            return additions
        val cap = when(window.milestone) { 7 -> 1; 14 -> 2; else -> 3 }
        for (slot in selected.filterNot { s -> additions.any { it.slot == s.id } }) {
            if (additions.count { it.isNew } >= cap) break
            val row = candidates.filter { compatibleVariant(it,slot) && it.id !in latest && it.id !in practiced &&
                it.technicalLevel == slot.technicalLevel + 1 }
                .minByOrNull { ProfileSignature.stable("${window.cycleStart}|${window.milestone}|${category.code}",it.id) } ?: continue
            insert(row,slot,window.milestone,true)
        }
        return additions
    }

    fun plan(
        date: LocalDate,
        profile: TrainingProfile,
        source: ActivityRepositoryInterface,
        history: TrainingHistory,
        pinned: DailyMission? = null,
        historicalPriority: Map<String, Int> = emptyMap(),
        recentWeekIds: Set<String> = emptySet(),
        variation: String = "",
        allowFlexibleMix: Boolean = false
    ): CoordinatedTrainingPlan {
        val category = profile.category(date)
        val adaptation = category?.let {
            CategoryEffortPolicy.decide(history.efforts, date, it, history.interruptions)
        } ?: Adaptation.MAINTAIN
        val mission = DailyMissionPlanner.plan(date, profile, source, history.efforts, history.phases,
            pinned, historicalPriority, recentWeekIds, variation, history.participation, history.interruptions, allowFlexibleMix)
        val checkpoint = category?.let {
            TechnicalCheckpointPolicy.review(profile, it, date, history.efforts,
                history.phases[it] ?: TechnicalPhase(), history.interruptions)
        }
        return CoordinatedTrainingPlan(mission, adaptation, checkpoint)
    }

    fun reviewVolume(
        date: LocalDate,
        activity: ActivityMetadata,
        source: VolumeProfileInterface,
        observations: List<VolumeObservation>,
        blockId: String,
        history: TrainingHistory
    ): VolumeRecommendation = VolumeProgressionEngine.review(
        date, activity, source.find(activity.id), observations, blockId, history.efforts, history.interruptions
    )
}
