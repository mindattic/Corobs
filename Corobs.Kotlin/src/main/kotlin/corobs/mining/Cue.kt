package corobs.mining

import corobs.geometry.Correlithm
import corobs.geometry.NCube

/**
 * A ranked contradiction candidate: a thing that sits inside a rule's source pattern yet lies at
 * or near standard distance from the rule's target - the anomaly a cueing system hands to the
 * expert (Ch. X-XI). What to do about it is the caller's hand decision.
 */
data class Hit<TId : Any>(
    val id: TId,
    val rule: Rule<TId>,
    val sourceDistance: Double,
    val targetDistance: Double,
    val bits: Double,
    val rank: Int,
) {
    /** The hit's rank, id and bits against the rule it violates, for logs and reports. */
    override fun toString(): String =
        "#$rank $id: ${String.format(java.util.Locale.ROOT, "%.1f", bits)} bits - $rule"
}

/**
 * For every rule, every member of its source whose point on the target ply lies no closer than
 * [targetDeviations] sigma below standard distance from the target centroid is a hit. Bits =
 * (bits of the member's own distance to the source centroid) x rule support, so a thing deep
 * inside a strong source that misses the target outranks a marginal member of a weak one.
 * Deterministic.
 */
class Cue(
    /**
     * How close to the target centroid, in sigma below standard distance, a member must land to
     * not count as a hit (default 1).
     */
    val targetDeviations: Double = 1.0,
) {
    init {
        require(targetDeviations >= 0) { "targetDeviations" }
    }

    /**
     * @param rules Confirmed rules.
     * @param plies Each ply's points by id, keyed by ply name.
     * @param order Tie-break order for ids at equal bits; the natural order when null.
     */
    fun <TId : Any> find(
        rules: List<Rule<TId>>,
        plies: Map<String, Map<TId, Correlithm>>,
        order: Comparator<TId>? = null,
    ): List<Hit<TId>> {
        val cmp = order ?: naturalOrder()
        val hits = mutableListOf<Hit<TId>>()
        for (rule in rules) {
            val sourcePoints = plies[rule.sourcePly] ?: throw IllegalArgumentException("No points for ply '${rule.sourcePly}'.")
            val targetPoints = plies[rule.targetPly] ?: throw IllegalArgumentException("No points for ply '${rule.targetPly}'.")
            val n = rule.target.centroid.dimensions
            val farEnough = NCube.distanceAtDeviations(n, targetDeviations)
            for (id in rule.source.members) {
                val tp = targetPoints[id] ?: continue
                val sp = sourcePoints[id] ?: continue
                val targetDistance = tp.distanceTo(rule.target.centroid)
                if (targetDistance < farEnough) continue
                val sourceDistance = sp.distanceTo(rule.source.centroid)
                val bits = NCube.bitContent(sp.dimensions, sourceDistance) * rule.support
                hits.add(Hit(id, rule, sourceDistance, targetDistance, bits, 0))
            }
        }
        return hits
            .sortedWith(compareByDescending<Hit<TId>> { it.bits }.thenComparator { x, y -> cmp.compare(x.id, y.id) })
            .mapIndexed { i, h -> h.copy(rank = i + 1) }
    }
}
