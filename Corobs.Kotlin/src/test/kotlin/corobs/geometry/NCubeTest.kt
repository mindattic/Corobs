package corobs.geometry

import corobs.mean
import corobs.near
import corobs.seeding.SeededPrng
import kotlin.math.log10
import kotlin.math.ln
import kotlin.math.sqrt
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertTrue

/** Table II-1 and Ch. III, checked against the cube itself. */
class NCubeTest {
    @Test
    fun randomPointsSitAtStandardDistanceWithTheBooksDeviation() {
        for (n in listOf(64, 100)) {
            val prng = SeededPrng(2004)
            val distances = (0 until 3000).map {
                val a = Correlithm.random(prng, n)
                val b = Correlithm.random(prng, n)
                a.distanceTo(b)
            }
            val m = mean(distances)
            val sd = sqrt(distances.sumOf { (it - m) * (it - m) } / (distances.size - 1))
            assertTrue(near(m, NCube.standardDistance(n), 0.03), "mu = sqrt(N/6)")
            assertTrue(near(sd, NCube.STANDARD_DEVIATION, 0.025), "sigma = sqrt(7/120), independent of N")
        }
    }

    @Test
    fun midpointAndCornerDistancesMatchTheTable() {
        for (n in listOf(64, 100)) {
            val prng = SeededPrng(7)
            val mid = Correlithm.midpoint(n)
            val corner = Correlithm.of(DoubleArray(n) { 0.0 })
            val toMid = mutableListOf<Double>()
            val toCorner = mutableListOf<Double>()
            repeat(2000) {
                val p = Correlithm.random(prng, n)
                toMid.add(p.distanceTo(mid))
                toCorner.add(p.distanceTo(corner))
            }
            assertTrue(near(mean(toMid), NCube.standardRadius(n), 0.02), "standard radius sqrt(N/12)")
            assertTrue(near(mean(toCorner), NCube.standardDiameter(n), 0.03), "standard diameter sqrt(N/3)")
            assertTrue(near(NCube.halfDiagonal(n), mid.distanceTo(corner), 1e-12))
        }
    }

    @Test
    fun bitContentFollowsEquationIIIH() {
        val n = 100
        val mu = NCube.standardDistance(n)
        assertEquals(0.0, NCube.bitContent(n, mu))
        assertEquals(0.0, NCube.bitContent(n, mu + 1), "beyond mu carries nothing")
        // 24.75*(mu-d)^2 is the book's rounded form of ((mu-d)/sigma)^2/ln 2.
        assertTrue(near(NCube.bitContent(n, mu - 1), 24.75, 0.1))
        // Rule of thumb: a little over four bits per dimension at d = 0.
        assertTrue(near(NCube.bitContent(n, 0.0) / n, 4.12, 0.02))
        assertTrue(near(NCube.distanceForBits(n, 24.75), mu - 1, 0.005))
    }

    @Test
    fun probabilityOfProximityIsTwoToTheMinusBits() {
        val n = 100
        val mu = NCube.standardDistance(n)
        assertEquals(1.0, NCube.probabilityOfProximity(n, mu))
        // Eq. III-J: 10^(-7.45(mu-d)^2); at mu-d = 0.5 -> 10^-1.86.
        assertTrue(near(log10(NCube.probabilityOfProximity(n, mu - 0.5)), -1.86, 0.02))
    }

    @Test
    fun pointCapacityFollowsEquationIIIQ() {
        // Book: N=96, d=1.0 -> about 10^33 points before a pair falls within 1.0 of each other.
        assertTrue(near(log10(NCube.pointCapacity(96, 1.0)), 33.3, 0.3))
        assertEquals(1.0, NCube.pointCapacity(96, NCube.standardDistance(96)))
    }

    @Test
    fun deviationsAndDistancesRoundTrip() {
        val n = 64
        val d = NCube.distanceAtDeviations(n, 6.0)
        assertTrue(near(NCube.deviationsBelow(n, d), 6.0, 1e-9))
        assertTrue(near(NCube.bitContent(n, d), 36 / ln(2.0), 1e-9), "6 sigma ~= 52 bits")
    }

    @Test
    fun aSpaceNeedsADimension() {
        assertFailsWith<IllegalArgumentException> { NCube.standardDistance(0) }
        assertFailsWith<IllegalArgumentException> { NCube.distanceForBits(64, -1.0) }
    }
}
