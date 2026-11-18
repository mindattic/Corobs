package corobs.mining

import corobs.geometry.Correlithm

/** One thing's position on one ply (subspace). */
data class PlyPoint<TId : Any>(val id: TId, val point: Correlithm)

/**
 * An emergent truth: a set of things whose points on one ply lie far closer together than chance
 * allows. Proposed by [PatternMiner]; what it *means*, and whether it is true, is the caller's
 * hand decision.
 *
 * Callers normally get one from [PatternMiner] rather than constructing it directly.
 */
class Pattern<TId : Any>(
    /** The ids of the things in this cluster. */
    val members: List<TId>,
    /** The mean point of the members - what a rule's source or target pattern pulls toward. */
    val centroid: Correlithm,
    /** The furthest any member lies from the centroid. */
    val radius: Double,
    /** The mean distance between members, pairwise. */
    val meanPairDistance: Double,
    /** Eq. III-H bits of the mean pair distance: how far below chance this cluster is. */
    val bits: Double,
) {
    private val set: Set<TId> = members.toHashSet()

    /** Whether [id] is one of this pattern's members. */
    fun contains(id: TId): Boolean = set.contains(id)

    /** The member count and bits, for logs and reports. */
    override fun toString(): String =
        "Pattern[${members.size} members, ${String.format(java.util.Locale.ROOT, "%.1f", bits)} bits]"
}

/** The comparator used when no caller-supplied order is given: the natural (`Comparable`) order. */
internal fun <TId : Any> naturalOrder(): Comparator<TId> = Comparator { x, y ->
    @Suppress("UNCHECKED_CAST")
    (x as Comparable<TId>).compareTo(y)
}
