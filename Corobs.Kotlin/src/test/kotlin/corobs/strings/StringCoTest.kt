package corobs.strings

import corobs.geometry.Correlithm
import corobs.geometry.NCube
import corobs.near
import corobs.seeding.SeededPrng
import kotlin.math.sqrt
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertTrue

/** Ch. VII: distance along the geometry becomes distance in the cube; strangers stay at mu. */
class StringCoTest {
    private val n = 2048 // large so a single string's statistics are tight

    @Test
    fun lineDistanceGrowsAsRootOfSeparationAndReachesMu() {
        val line = StringCo.line(SeededPrng(11), n)
        val mu = NCube.standardDistance(n)
        val origin = line.at(0.0)
        val d1 = origin.distanceTo(line.at(0.1))
        val d3 = origin.distanceTo(line.at(0.3))
        val d6 = origin.distanceTo(line.at(0.6))
        val d10 = origin.distanceTo(line.at(1.0))
        assertTrue(d1 < d3 && d1 < d6)
        assertTrue(d3 < d6)
        assertTrue(d6 < d10)
        assertTrue(near(d1 / mu, sqrt(0.1), 0.06), "~= mu*sqrt(|dt|)")
        assertTrue(near(d10 / mu, 1.0, 0.06), "the far ends are at standard distance")
        assertEquals(0.0, origin.distanceTo(origin))
    }

    @Test
    fun ringWraps() {
        val ring = StringCo.ring(SeededPrng(12), n)
        val mu = NCube.standardDistance(n)
        val origin = ring.at(0.0)
        assertTrue(near(origin.distanceTo(ring.at(0.5)) / mu, 1.0, 0.06), "opposite side is mu")
        assertTrue(origin.distanceTo(ring.at(0.98)) < origin.distanceTo(ring.at(0.25)), "0.98 is next to 0")
        assertEquals(0.0, ring.at(0.3).distanceTo(ring.at(1.3)), "t is taken mod 1")
    }

    @Test
    fun planeIsIsotropic() {
        val plane = StringCo.plane(SeededPrng(13), n)
        val origin = plane.at(0.5, 0.5)
        val alongX = origin.distanceTo(plane.at(0.8, 0.5))
        val alongY = origin.distanceTo(plane.at(0.5, 0.8))
        val step = 0.3 / sqrt(2.0)
        val diagonal = origin.distanceTo(plane.at(0.5 + step, 0.5 + step))
        assertTrue(near(alongX, alongY, alongY * 0.15))
        assertTrue(near(diagonal, alongX, alongX * 0.2))
        assertTrue(origin.distanceTo(plane.at(0.55, 0.5)) < alongX)
    }

    @Test
    fun everyPositionIsAStrangerToAnUnrelatedPoint() {
        val prng = SeededPrng(14)
        val line = StringCo.line(prng, n)
        val stranger = Correlithm.random(prng, n)
        val mu = NCube.standardDistance(n)
        for (t in listOf(0.0, 0.25, 0.5, 0.75, 1.0)) {
            assertTrue(near(line.at(t).distanceTo(stranger) / mu, 1.0, 0.06))
        }
    }

    @Test
    fun ordinalPositionsAreEvenlySpaced() {
        val line = StringCo.line(SeededPrng(15), n)
        val a = line.atIndex(0, 26)
        val b = line.atIndex(1, 26)
        val e = line.atIndex(4, 26)
        val z = line.atIndex(25, 26)
        assertTrue(a.distanceTo(b) < a.distanceTo(e))
        assertTrue(a.distanceTo(e) < a.distanceTo(z))
    }

    @Test
    fun sameSeedSameString() {
        val a = StringCo.plane(SeededPrng(16), 64).at(0.2, 0.7)
        val b = StringCo.plane(SeededPrng(16), 64).at(0.2, 0.7)
        assertEquals(a, b)
    }

    @Test
    fun eachGeometryTakesItsOwnCoordinates() {
        val line = StringCo.line(SeededPrng(17), 8)
        val plane = StringCo.plane(SeededPrng(17), 8)
        assertFailsWith<IllegalStateException> { line.at(0.5, 0.5) }
        assertFailsWith<IllegalStateException> { plane.at(0.5) }
        assertFailsWith<IllegalArgumentException> { line.at(Double.NaN) }
        assertFailsWith<IllegalArgumentException> { line.atIndex(3, 3) }
    }
}
