package corobs.bench

import corobs.oracle
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith

class BenchTest {
    @Test
    fun holdoutRecallCountsHiddenPairsThePredictorRecovers() {
        val pairs = (0 until 20).map { Pair("a$it", "b$it") }
        // A predictor that knows every pair recovers everything with perfect precision.
        val all = oracle(pairs) { it }
        val perfect = Bench.holdoutRecall(pairs, 0.25, 1, all)
        assertEquals(5, perfect.hidden)
        assertEquals(1.0, perfect.recall)
        assertEquals(1.0, perfect.precision)
        // A predictor that knows nothing recovers nothing.
        val blind = Bench.holdoutRecall(pairs, 0.25, 1) { emptyList() }
        assertEquals(0.0, blind.recall)
        // Same seed, same hidden set.
        assertEquals(blind.hidden, Bench.holdoutRecall(pairs, 0.25, 1) { emptyList() }.hidden)
        assertFailsWith<IllegalArgumentException> { Bench.holdoutRecall(pairs, 1.0, 1) { emptyList() } }
    }

    @Test
    fun reachCountsHopsAndIsolatedRecords() {
        val adj = mapOf(1 to listOf(2), 2 to listOf(1, 3), 3 to listOf(2), 4 to emptyList())
        val r = Bench.reach(listOf(1, 2, 3, 4), { adj.getValue(it) }, 2)
        assertEquals(1, r.isolated)
        assertEquals(4, r.total)
        assertEquals((1 + 2 + 1 + 0) / 4.0, r.meanReachableByHop[0])
        assertEquals((2 + 2 + 2 + 0) / 4.0, r.meanReachableByHop[1])
        assertFailsWith<IllegalArgumentException> { Bench.reach(listOf(1), { adj.getValue(it) }, 0) }
    }

    @Test
    fun cascadeYieldIsClosedByCascadePerDirectFix() {
        assertEquals(1.5, Bench.cascadeYield(6, 4))
        assertEquals(0.0, Bench.cascadeYield(0, 0))
    }
}
