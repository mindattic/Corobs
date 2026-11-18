package corobs.geometry

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith

class CorrelithmTest {
    @Test
    fun coordinatesMustLieInTheUnitCube() {
        assertFailsWith<IllegalArgumentException> { Correlithm.of(DoubleArray(0)) }
        assertFailsWith<IllegalArgumentException> { Correlithm.of(doubleArrayOf(0.5, 1.5)) }
        assertFailsWith<IllegalArgumentException> { Correlithm.of(doubleArrayOf(Double.NaN)) }
    }

    @Test
    fun pointsFromDifferentSpacesHaveNoDistance() {
        val a = Correlithm.midpoint(4)
        val b = Correlithm.midpoint(5)
        assertFailsWith<IllegalArgumentException> { a.distanceTo(b) }
    }

    @Test
    fun centroidAndInterpolation() {
        val a = Correlithm.of(doubleArrayOf(0.0, 0.0))
        val b = Correlithm.of(doubleArrayOf(1.0, 0.5))
        assertEquals(Correlithm.of(doubleArrayOf(0.5, 0.25)), Correlithm.centroid(listOf(a, b)))
        assertEquals(Correlithm.of(doubleArrayOf(0.5, 0.25)), a.interpolate(b, 0.5))
        assertFailsWith<IllegalArgumentException> { a.interpolate(b, 2.0) }
        assertEquals("CO[2]", a.toString())
    }
}
