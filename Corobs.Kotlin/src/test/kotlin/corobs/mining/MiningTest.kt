package corobs.mining

import corobs.geometry.Correlithm
import corobs.geometry.NCube
import corobs.near
import corobs.nearPoint
import corobs.seeding.SeededPrng
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertTrue

class MiningTest {
    private val n = 64

    @Test
    fun aPlantedClusterAmongRandomPointsIsTheOnlyPattern() {
        val prng = SeededPrng(100)
        val points = mutableListOf<PlyPoint<Int>>()
        for (i in 0 until 1000) points.add(PlyPoint(i, Correlithm.random(prng, n)))
        val centre = Correlithm.random(prng, n)
        for (i in 1000 until 1006) points.add(PlyPoint(i, nearPoint(centre, prng, 0.05)))

        val patterns = PatternMiner(minDeviations = 6.0, minMembers = 5).mine(points)

        assertEquals(1, patterns.size)
        assertEquals((1000 until 1006).toSet(), patterns[0].members.toSet())
        assertTrue(patterns[0].bits > NCube.bitContent(n, NCube.distanceAtDeviations(n, 6.0)))
        assertTrue(patterns[0].radius < patterns[0].meanPairDistance)
    }

    @Test
    fun randomPointsAloneYieldNoPattern() {
        val prng = SeededPrng(101)
        val points = (0 until 1500).map { PlyPoint(it, Correlithm.random(prng, n)) }
        assertTrue(PatternMiner().mine(points).isEmpty())
    }

    @Test
    fun miningIsDeterministic() {
        fun make(): List<PlyPoint<Int>> {
            val p = SeededPrng(102)
            return (0 until 300).map { i ->
                PlyPoint(i, if (i < 8) nearPoint(Correlithm.midpoint(n), p, 0.05) else Correlithm.random(p, n))
            }
        }
        val a = PatternMiner().mine(make())
        val b = PatternMiner().mine(make())
        assertEquals(a.map { it.members }, b.map { it.members })
        assertEquals(a.map { it.bits }, b.map { it.bits })
    }

    @Test
    fun aRuleEmergesAndTheOneMemberThatBreaksItIsTheTopHit() {
        val prng = SeededPrng(103)
        val cs = Correlithm.random(prng, n) // where the faction sits on ply s
        val ct = Correlithm.random(prng, n) // where its turf sits on ply t

        val s = mutableListOf<PlyPoint<Int>>()
        val t = mutableListOf<PlyPoint<Int>>()
        for (id in 1..10) s.add(PlyPoint(id, nearPoint(cs, prng, 0.05))) // ten members of one faction
        for (id in 1..9) t.add(PlyPoint(id, nearPoint(ct, prng, 0.05))) // nine share the turf
        t.add(PlyPoint(10, Correlithm.random(prng, n))) // one lives somewhere unrelated
        for (id in 11..40) {
            s.add(PlyPoint(id, Correlithm.random(prng, n)))
            t.add(PlyPoint(id, Correlithm.random(prng, n)))
        }

        val miner = PatternMiner()
        val ps = miner.mine(s)
        val pt = miner.mine(t)
        assertEquals(1, ps.size)
        assertEquals(1, pt.size)

        val rules = RuleMiner(minSupport = 0.8).mine("faction", ps, "turf", pt)
        assertEquals(1, rules.size)
        assertTrue(near(rules[0].support, 0.9, 1e-9))

        val plies = mapOf(
            "faction" to s.associate { it.id to it.point },
            "turf" to t.associate { it.id to it.point },
        )
        val hits = Cue().find(rules, plies)
        assertEquals(1, hits.size)
        assertEquals(10, hits[0].id)
        assertEquals(1, hits[0].rank)
        assertTrue(hits[0].bits > 0)
        assertTrue(hits[0].targetDistance > NCube.distanceAtDeviations(n, 1.0))
    }

    @Test
    fun aRuleNeedsSupport() {
        val prng = SeededPrng(104)
        val cs = Correlithm.random(prng, n)
        val ct = Correlithm.random(prng, n)
        val s = (1..10).map { PlyPoint(it, nearPoint(cs, prng, 0.05)) }
        val t = (1..5).map { PlyPoint(it, nearPoint(ct, prng, 0.05)) } +
            (6..10).map { PlyPoint(it, Correlithm.random(prng, n)) }
        val miner = PatternMiner()
        assertTrue(
            RuleMiner(minSupport = 0.8).mine("a", miner.mine(s), "b", miner.mine(t)).isEmpty(),
            "half the members is not a rule",
        )
        assertFailsWith<IllegalArgumentException> {
            RuleMiner().mine("a", miner.mine(s), "a", miner.mine(t))
        }
    }

    @Test
    fun minersRefuseNonsenseSettings() {
        assertFailsWith<IllegalArgumentException> { PatternMiner(minDeviations = 0.0) }
        assertFailsWith<IllegalArgumentException> { PatternMiner(minMembers = 1) }
        assertFailsWith<IllegalArgumentException> { RuleMiner(minSupport = 1.5) }
        assertFailsWith<IllegalArgumentException> { Cue(targetDeviations = -1.0) }
    }
}
