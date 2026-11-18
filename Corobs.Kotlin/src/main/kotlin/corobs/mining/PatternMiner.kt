package corobs.mining

import corobs.geometry.Correlithm
import corobs.geometry.NCube

/**
 * Finds the clusters on one ply that are far tighter than chance: two points are linked when
 * they lie at least [minDeviations] sigma below standard distance (~= 52 bits at 6 sigma -
 * Eq. III-H), linked points are joined by union-find, and a component with at least
 * [minMembers] members is a proposed [Pattern]. Deterministic: points are processed in id order,
 * and the output is ordered by bits then by first member.
 */
class PatternMiner(
    /** The linking threshold, in sigma below standard distance (default 6, ~= 52 bits). */
    val minDeviations: Double = 6.0,
    /** The smallest cluster size kept as a pattern (default 5). */
    val minMembers: Int = 5,
) {
    init {
        require(minDeviations > 0) { "minDeviations" }
        require(minMembers >= 2) { "minMembers" }
    }

    /**
     * The patterns found among [points] (all on the same ply), ordered by bits descending then
     * by first member under [order] (the natural order when null).
     */
    fun <TId : Any> mine(points: List<PlyPoint<TId>>, order: Comparator<TId>? = null): List<Pattern<TId>> {
        if (points.size < minMembers) return emptyList()
        val n = points[0].point.dimensions
        val cmp = order ?: naturalOrder()
        val sorted = points.sortedWith(compareBy(cmp) { it.id })
        val threshold = NCube.distanceAtDeviations(n, minDeviations)
        // COR-T4 (docs/BUGS.md): distance is never negative, so a negative threshold links nothing.
        if (threshold < 0) return emptyList()
        val thresholdSq = threshold * threshold

        val parent = IntArray(sorted.size) { it }

        for (i in sorted.indices) {
            val pi = sorted[i].point
            for (j in i + 1 until sorted.size) {
                if (pi.squaredDistanceTo(sorted[j].point) <= thresholdSq) union(parent, i, j)
            }
        }

        val groups = LinkedHashMap<Int, MutableList<Int>>()
        for (i in sorted.indices) {
            val root = find(parent, i)
            groups.getOrPut(root) { mutableListOf() }.add(i)
        }

        val result = mutableListOf<Pattern<TId>>()
        for (members in groups.values) {
            if (members.size < minMembers) continue
            val pts = members.map { sorted[it].point }
            val centroid = Correlithm.centroid(pts)
            val radius = pts.maxOf { it.distanceTo(centroid) }
            var sum = 0.0
            var pairs = 0
            for (a in pts.indices) {
                for (b in a + 1 until pts.size) {
                    sum += pts[a].distanceTo(pts[b])
                    pairs++
                }
            }
            val mean = sum / pairs
            result.add(
                Pattern(
                    members = members.map { sorted[it].id },
                    centroid = centroid,
                    radius = radius,
                    meanPairDistance = mean,
                    bits = NCube.bitContent(n, mean),
                )
            )
        }

        return result.sortedWith(
            compareByDescending<Pattern<TId>> { it.bits }.thenComparator { x, y -> cmp.compare(x.members[0], y.members[0]) }
        )
    }

    private fun find(parent: IntArray, start: Int): Int {
        var i = start
        while (parent[i] != i) {
            parent[i] = parent[parent[i]]
            i = parent[i]
        }
        return i
    }

    private fun union(parent: IntArray, a: Int, b: Int) {
        val ra = find(parent, a)
        val rb = find(parent, b)
        if (ra == rb) return
        if (ra < rb) parent[rb] = ra else parent[ra] = rb
    }
}
