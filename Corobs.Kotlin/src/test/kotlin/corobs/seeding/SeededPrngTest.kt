package corobs.seeding

import corobs.mean
import kotlin.test.Test
import kotlin.test.assertFailsWith
import kotlin.test.assertNotEquals
import kotlin.test.assertTrue

class SeededPrngTest {
    @Test
    fun sameSeedSameStream() {
        val a = SeededPrng(42)
        val b = SeededPrng(42)
        repeat(1000) { assertTrue(a.nextUInt64() == b.nextUInt64()) }
    }

    @Test
    fun differentSeedsDiffer() {
        val a = SeededPrng(1)
        val b = SeededPrng(2)
        val xs = (0 until 16).map { a.nextUInt64() }
        val ys = (0 until 16).map { b.nextUInt64() }
        assertNotEquals(xs, ys)
    }

    @Test
    fun doublesAreUniformOnTheUnitInterval() {
        val p = SeededPrng(99)
        val xs = (0 until 20000).map { p.nextDouble() }
        assertTrue(xs.all { it >= 0 && it < 1 })
        assertTrue(Math.abs(mean(xs) - 0.5) <= 0.01)
    }

    @Test
    fun deriveIsDeterministicAndIndependentOfConsumption() {
        val a = SeededPrng(5)
        a.nextUInt64()
        a.nextUInt64()
        val b = SeededPrng(5)
        assertTrue(a.derive("faction").seed == b.derive("faction").seed)
        assertNotEquals(a.derive("faction").seed, b.derive("turf").seed)
        assertNotEquals(a.derive("faction").seed, a.seed)
    }

    @Test
    fun nextNeedsAPositiveBound() {
        assertFailsWith<IllegalArgumentException> { SeededPrng(1).next(0) }
    }
}
