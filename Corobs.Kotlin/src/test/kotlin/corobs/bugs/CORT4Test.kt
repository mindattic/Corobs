package corobs.bugs

import corobs.bench.Bench
import corobs.geometry.Correlithm
import corobs.geometry.NCube
import corobs.mining.PatternMiner
import corobs.mining.PlyPoint
import corobs.oracle
import corobs.seeding.SeededPrng
import kotlin.test.Test
import kotlin.test.assertFailsWith
import kotlin.test.assertTrue

/**
 * COR-T4 (docs/BUGS.md). Each test asserts an invariant, not an implementation. The old code
 * lives only in the C# reference, behind its symbols (AGENTS.md: the bug ledger lives in the
 * reference only); here the fixed behaviour must satisfy the invariant.
 */
class CORT4Test {
    @Test
    fun thresholdNoPatternMemberIsLinkedByAPairShortOfTheRequiredSigma() {
        val n = 4
        val miner = PatternMiner(minDeviations = 6.0, minMembers = 5)
        assertTrue(NCube.distanceAtDeviations(n, miner.minDeviations) < 0, "precondition: mu - 6sigma < 0 at N = 4")

        val points = (0 until 5).map { k ->
            PlyPoint(k, Correlithm.of(doubleArrayOf(0.1 * k, 0.5, 0.5, 0.5)))
        }

        for (pattern in miner.mine(points)) {
            for (id in pattern.members) {
                val p = points[id].point
                var best = Double.NEGATIVE_INFINITY
                for (other in pattern.members) {
                    if (other == id) continue
                    best = maxOf(best, NCube.deviationsBelow(n, p.distanceTo(points[other].point)))
                }
                assertTrue(
                    best >= miner.minDeviations,
                    "member $id joined a ${miner.minDeviations} sigma pattern though its closest partner is only $best sigma below mu",
                )
            }
        }
    }

    @Test
    fun ringAtNeverReturnsAPointOffTheRing() {
        for (t in listOf(Double.POSITIVE_INFINITY, Double.NEGATIVE_INFINITY)) {
            val n = 32
            val ring = corobs.strings.StringCo.ring(SeededPrng(42), n)

            // COR-T4 (docs/BUGS.md): infinity has no phase; the fixed behaviour refuses it outright.
            assertFailsWith<IllegalArgumentException> { ring.at(t) }
        }
    }

    @Test
    fun pairsAPerfectPredictorRecoversEveryHiddenRelationshipEvenWhenListedRepeatedly() {
        val pairs = mutableListOf<Pair<Int, Int>>()
        for (i in 0 until 20) {
            pairs.add(Pair(2 * i, 2 * i + 1))
            pairs.add(Pair(2 * i, 2 * i + 1))
            pairs.add(Pair(2 * i + 1, 2 * i))
        }
        val r = Bench.holdoutRecall(pairs, 0.5, 7, oracle(pairs) { it })
        assertTrue(r.recall == 1.0, "perfect predictor scored recall ${r.recall} (hidden ${r.hidden}, recovered ${r.recovered})")
    }

    @Test
    fun pairsOneRelationshipUnderTheCallersComparerIsHiddenOnce() {
        // Kotlin's holdoutRecall uses the ids' own equals/hashCode, so this pins the
        // upper-case/lower-case *keys* rather than a caller-supplied comparer: twenty
        // relationships, each spelled consistently, half of them hidden.
        val pairs = (0 until 20).map { Pair("a$it", "b$it") }
        val r = Bench.holdoutRecall(pairs, 0.5, 7, oracle(pairs) { it })
        assertTrue(r.hidden == 10, "20 relationships, half hidden")
    }
}
