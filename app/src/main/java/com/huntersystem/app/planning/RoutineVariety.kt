package com.huntersystem.app.planning

import java.math.BigInteger

/**
 * Exploration memory is about proposals shown, not training performed. It never
 * changes the eligibility, technical ceiling, workload or recovery decision.
 */
internal object RoutineVariety {
    const val MAX_RECENT = 48
    const val MAX_SCOPES = 12

    fun signature(ids: Iterable<String>): String =
        ids.filter { it.isNotBlank() }.sorted().joinToString("|")

    fun recent(signatures: Iterable<String>): List<String> =
        signatures.filter { it.isNotBlank() && it.length <= 4096 }
            .toList().asReversed().distinct().take(MAX_RECENT).asReversed()

    fun record(previous: List<String>, shown: List<String>): List<String> =
        recent(previous + shown)

    /** Soft preference for underrepresented eligible variants. */
    fun penalties(previous: List<String>): Map<String, Int> {
        val counts = mutableMapOf<String, Int>()
        for (combination in recent(previous)) for (id in combination.split('|').distinct()) {
            counts[id] = (counts[id] ?: 0) + 1
        }
        return counts.mapValues { (_, count) -> minOf(96, count * 12) }
    }

    /** Order valid proposals by overlap with those already shown. IDs identify
     * individual variants. The input order breaks ties and remains the quality
     * preference. Every proposal is retained, even when the pool is small. */
    fun <T> diversify(offers: List<T>, previous: List<String>, familyOf: (String) -> String = { it },
                      signature: (T) -> String): List<T> {
        if (offers.size < 2) return offers
        fun ids(key: String) = key.split('|').filter(String::isNotBlank).toSet()
        data class Entry<T>(val value: T, val key: String, val ids: Set<String>, val index: Int,
                            val familyRepeat: Int, val families: Set<String>, var overlap: Int = 0,
                            var familyOverlap: Int = 0)
        val pending = offers.mapIndexed { index, value ->
            val key = signature(value)
            val individual = ids(key)
            val families = individual.map(familyOf).toSet()
            Entry(value, key, individual, index,
                (individual.size - families.size) * 1000 / maxOf(1, individual.size), families)
        }.toMutableList()
        val recent = recent(previous)
        val seen = recent.toSet()
        val counts = penalties(recent).toMutableMap()
        val result = ArrayList<T>(offers.size)
        // Bound the ordering work for very large result sets. Keep the rest.
        while (pending.isNotEmpty() && result.size < 128) {
            val next = pending.minWithOrNull(compareBy<Entry<T>> { it.key in seen }
                .thenBy { it.familyRepeat }
                .thenBy { it.overlap }
                .thenBy { it.familyOverlap }
                .thenBy { entry -> entry.ids.sumOf { counts[it] ?: 0 } / maxOf(1, entry.ids.size) }
                .thenBy { it.index }) ?: break
            pending.remove(next)
            result += next.value
            for (id in next.ids) counts[id] = (counts[id] ?: 0) + 12
            for (entry in pending) {
                val shared = entry.ids.count { it in next.ids }
                val union = entry.ids.size + next.ids.size - shared
                val similarity = if (union == 0) 0 else shared * 1000 / union
                entry.overlap = maxOf(entry.overlap, similarity)
                val sharedFamilies = entry.families.count { it in next.families }
                val familyUnion = entry.families.size + next.families.size - sharedFamilies
                val familySimilarity = if (familyUnion == 0) 0 else sharedFamilies * 1000 / familyUnion
                entry.familyOverlap = maxOf(entry.familyOverlap, familySimilarity)
            }
        }
        result.addAll(pending.map { it.value })
        return result
    }

    /** Never hide every valid offer when no fresh one is found in the budget. */
    fun <T> preferFresh(offers: List<T>, previous: List<String>, signature: (T) -> String): List<T> {
        val seen = recent(previous).toSet()
        val fresh = offers.filter { signature(it) !in seen }
        if (fresh.isNotEmpty() || offers.isEmpty()) return fresh
        val age = seen.withIndex().associate { it.value to it.index }
        return offers.sortedBy { age[signature(it)] ?: -1 }
    }

    /**
     * Uniform traversal of group combinations without materializing a
     * combinatorial catalogue. BigInteger avoids overflow with large libraries.
     * A coprime stride visits distinct ranks even when the space is small.
     */
    fun <T> explore(groups: List<List<T>>, size: Int, seed: String, limit: Int): Sequence<List<List<T>>> {
        if (size !in 1..groups.size || limit <= 0) return emptySequence()
        val total = choose(groups.size, size)
        val base = BigInteger(ProfileSignature.stable(seed, "combination"), 16).mod(total)
        var stride = if (total == BigInteger.ONE) BigInteger.ONE else
            BigInteger(ProfileSignature.stable(seed, "stride"), 16).mod(total).max(BigInteger.ONE)
        repeat(64) {
            if (stride.gcd(total) != BigInteger.ONE) stride = stride.add(BigInteger.ONE).mod(total).max(BigInteger.ONE)
        }
        if (stride.gcd(total) != BigInteger.ONE) stride = BigInteger.ONE
        val count = total.min(BigInteger.valueOf(limit.toLong())).toInt()
        return (0 until count).asSequence().map { index ->
            val rank = base.add(stride.multiply(BigInteger.valueOf(index.toLong()))).mod(total)
            unrank(groups, size, rank)
        }
    }

    internal fun choose(n: Int, k: Int): BigInteger {
        if (k < 0 || k > n) return BigInteger.ZERO
        var result = BigInteger.ONE
        for (i in 1..minOf(k, n - k))
            result = result.multiply(BigInteger.valueOf((n - i + 1).toLong()))
                .divide(BigInteger.valueOf(i.toLong()))
        return result
    }

    private fun <T> unrank(groups: List<List<T>>, size: Int, initial: BigInteger): List<List<T>> {
        var rank = initial
        var start = 0
        val chosen = ArrayList<List<T>>(size)
        for (remaining in size downTo 1) {
            for (index in start..groups.size - remaining) {
                val block = choose(groups.size - index - 1, remaining - 1)
                if (rank < block) {
                    chosen += groups[index]
                    start = index + 1
                    break
                }
                rank = rank.subtract(block)
            }
        }
        return chosen
    }
}
