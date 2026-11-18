package corobs.bench

import corobs.seeding.SeededPrng

/** How well a neighbour function recovers relationships that were hidden from it. */
data class RecallResult(val hidden: Int, val recovered: Int, val predicted: Int, val predictedTrue: Int) {
    /** Share of the hidden pairs that the predictor recovered. */
    val recall: Double get() = if (hidden == 0) 0.0 else recovered / hidden.toDouble()

    /** Share of the predictor's own guesses that were actually true (anywhere in the full truth). */
    val precision: Double get() = if (predicted == 0) 0.0 else predictedTrue / predicted.toDouble()
}

/**
 * How far a thing can reach through a relationship: mean reachable count per hop and how many
 * things reach nothing at all (dead records).
 */
data class ReachResult(val meanReachableByHop: List<Double>, val isolated: Int, val total: Int)

/** An unordered pair, canonicalised so (a, b) and (b, a) hash and compare equal. */
private data class UnorderedPair<TId : Any>(val a: TId, val b: TId) {
    override fun equals(other: Any?): Boolean =
        other is UnorderedPair<*> && ((a == other.a && b == other.b) || (a == other.b && b == other.a))

    override fun hashCode(): Int = a.hashCode() xor b.hashCode()
}

/**
 * Scores any way of relating things against any other on the same ground truth - the old way
 * and the COROBS way answer the same questions, and these are the questions. Everything here is
 * arithmetic over ids; the caller supplies the truth and the predictors.
 */
object Bench {
    /**
     * Hide [holdoutFraction] of the true pairs (deterministically, by seed), ask the predictor
     * for each hidden endpoint's neighbours, and count how many hidden pairs come back.
     * Precision counts predicted neighbours of those endpoints that are true pairs anywhere in
     * the full truth.
     */
    fun <TId : Any> holdoutRecall(
        truePairs: List<Pair<TId, TId>>,
        holdoutFraction: Double,
        seed: Long,
        neighbours: (TId) -> Collection<TId>,
    ): RecallResult {
        require(holdoutFraction > 0 && holdoutFraction < 1) { "holdoutFraction" }

        fun canon(p: Pair<TId, TId>) =
            if (p.first.toString().compareTo(p.second.toString()) <= 0) UnorderedPair(p.first, p.second)
            else UnorderedPair(p.second, p.first)

        val truth = truePairs.map { canon(it) }.toHashSet()

        val prng = SeededPrng(seed)
        // COR-T4 (docs/BUGS.md): a pair listed twice, or both ways round, is one relationship to hide.
        val shuffled = truePairs.map { canon(it) }.distinct().toMutableList()
        for (i in shuffled.size - 1 downTo 1) {
            val j = prng.next(i + 1)
            val t = shuffled[i]; shuffled[i] = shuffled[j]; shuffled[j] = t
        }
        val hiddenCount = Math.rint(shuffled.size * holdoutFraction).toInt()
        val hidden = shuffled.take(hiddenCount)

        var recovered = 0
        var predicted = 0
        var predictedTrue = 0
        val endpoints = LinkedHashSet<TId>()
        for (p in hidden) { endpoints.add(p.a); endpoints.add(p.b) }
        val seen = HashSet<UnorderedPair<TId>>()
        val remainingHidden = hidden.toHashSet()
        for (e in endpoints) {
            for (nb in neighbours(e)) {
                val pair = canon(Pair(e, nb))
                if (!seen.add(pair)) continue
                predicted++
                if (truth.contains(pair)) predictedTrue++
                if (remainingHidden.remove(pair)) recovered++
            }
        }
        return RecallResult(hidden.size, recovered, predicted, predictedTrue)
    }

    /** Breadth-first reach from every id through [adjacency], up to [maxHops]. */
    fun <TId : Any> reach(
        ids: Collection<TId>,
        adjacency: (TId) -> Iterable<TId>,
        maxHops: Int,
    ): ReachResult {
        require(maxHops > 0) { "maxHops" }
        val sums = DoubleArray(maxHops)
        var isolated = 0
        for (start in ids) {
            val visited = HashSet<TId>().apply { add(start) }
            var frontier: List<TId> = listOf(start)
            var reached = 0
            for (hop in 0 until maxHops) {
                val next = mutableListOf<TId>()
                for (f in frontier) {
                    for (a in adjacency(f)) {
                        if (visited.add(a)) next.add(a)
                    }
                }
                reached += next.size
                sums[hop] += reached
                frontier = next
                if (next.isEmpty()) {
                    for (h in hop + 1 until maxHops) sums[h] += reached
                    break
                }
            }
            if (reached == 0) isolated++
        }
        val means = sums.map { if (ids.isEmpty()) 0.0 else it / ids.size }
        return ReachResult(means, isolated, ids.size)
    }

    /**
     * Hits that closed because something else was fixed, per direct fix. The old way scores
     * zero by construction; that is a fact to report, not to hide.
     */
    fun cascadeYield(closedByCascade: Int, directFixes: Int): Double =
        if (directFixes == 0) 0.0 else closedByCascade / directFixes.toDouble()
}
