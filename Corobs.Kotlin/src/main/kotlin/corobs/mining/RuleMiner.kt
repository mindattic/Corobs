package corobs.mining

/**
 * A rule `s.p >: t.q` (Ch. IV): things inside pattern [source] on ply [sourcePly] are found
 * inside pattern [target] on ply [targetPly] with the given [support]. These are the strings
 * that pull.
 */
class Rule<TId : Any>(
    val sourcePly: String,
    val source: Pattern<TId>,
    val targetPly: String,
    val target: Pattern<TId>,
    val support: Double,
    val bits: Double,
) {
    /** The rule's plies, pattern sizes, support and bits, for logs and reports. */
    override fun toString(): String {
        val pct = String.format(java.util.Locale.ROOT, "%.0f%%", support * 100)
        val b = String.format(java.util.Locale.ROOT, "%.1f", bits)
        return "$sourcePly.[${source.members.size}] >: $targetPly.[${target.members.size}] support $pct, $b bits"
    }
}

/**
 * Proposes rules between the patterns of two plies: for every source pattern, the target pattern
 * that holds the largest share of its members, kept when that share reaches [minSupport]. Bits =
 * support x the source pattern's bits. Deterministic.
 */
class RuleMiner(
    /**
     * The smallest share of a source pattern's members that must land in the best target
     * pattern for a rule to be proposed (default 0.8).
     */
    val minSupport: Double = 0.8,
) {
    init {
        require(minSupport > 0 && minSupport <= 1) { "minSupport" }
    }

    /**
     * The rules from [sourcePly]'s patterns ([source]) to [targetPly]'s ([target]) that reach
     * [minSupport], ordered by bits descending.
     */
    fun <TId : Any> mine(
        sourcePly: String,
        source: List<Pattern<TId>>,
        targetPly: String,
        target: List<Pattern<TId>>,
    ): List<Rule<TId>> {
        require(sourcePly != targetPly) { "A rule relates two different plies." }
        val rules = mutableListOf<Rule<TId>>()
        for (p in source) {
            var best: Pattern<TId>? = null
            var bestCount = 0
            for (q in target) {
                val count = p.members.count { q.contains(it) }
                if (count > bestCount) {
                    best = q
                    bestCount = count
                }
            }
            if (best == null) continue
            val support = bestCount / p.members.size.toDouble()
            if (support >= minSupport) {
                rules.add(Rule(sourcePly, p, targetPly, best, support, support * p.bits))
            }
        }
        return rules.sortedByDescending { it.bits }
    }
}
