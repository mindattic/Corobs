package corobs.converters

import corobs.geometry.Correlithm
import corobs.geometry.NCube
import corobs.near
import corobs.seeding.SeededPrng
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertTrue

class ConverterTest {
    private val n = 128

    @Test
    fun cardinalValuesAreFixedTokensAtStandardDistanceFromEachOther() {
        val c = CardinalConverter<String>(SeededPrng(1), n)
        val again = CardinalConverter<String>(SeededPrng(1), n)
        val first = c.convert("Underclan")
        assertEquals(first, c.convert("Underclan"), "a value is one token, cached")
        assertEquals(first, again.convert("Underclan"), "same seed, same token, whatever was seen first")
        val mu = NCube.standardDistance(n)
        assertTrue(near(c.convert("Underclan").distanceTo(c.convert("Arcturus")) / mu, 1.0, 0.2))
        assertEquals(Correlithm.midpoint(n), c.convert(null))
    }

    @Test
    fun ordinalNeighboursAreCloserThanExtremesAndUnknownsThrow() {
        val tiers = listOf("street", "runner", "fixer", "corpo", "board")
        val c = OrdinalConverter(SeededPrng(2), n, tiers)
        assertTrue(c.convert("street").distanceTo(c.convert("runner")) < c.convert("street").distanceTo(c.convert("board")))
        assertFailsWith<IllegalArgumentException> { c.convert("god") }
        assertEquals(c.missing, c.convert(null))
        assertEquals(5, c.count)
        assertFailsWith<IllegalArgumentException> { OrdinalConverter<String>(SeededPrng(2), n, emptyList()) }
    }

    @Test
    fun continuousValuesInterpolateAndCanWrap() {
        val years = ContinuousConverter(SeededPrng(3), n, 2200.0, 2300.0)
        assertTrue(years.convert(2230.0).distanceTo(years.convert(2231.0)) < years.convert(2230.0).distanceTo(years.convert(2290.0)))
        assertEquals(years.missing, years.convert(null))
        assertEquals(years.missing, years.convert(Double.NaN))

        val hours = ContinuousConverter(SeededPrng(4), n, 0.0, 24.0, wraps = true)
        assertTrue(hours.convert(23.5).distanceTo(hours.convert(0.5)) < hours.convert(23.5).distanceTo(hours.convert(12.0)))
        assertFailsWith<IllegalArgumentException> { ContinuousConverter(SeededPrng(4), n, 1.0, 1.0) }
    }

    @Test
    fun planarPositionsAreNearWhenTheMapSaysSo() {
        val map = PlanarConverter(SeededPrng(5), n, -10.0, 10.0, -10.0, 10.0)
        val here = map.convert(Pair(0.0, 0.0))
        assertTrue(here.distanceTo(map.convert(Pair(0.5, 0.5))) < here.distanceTo(map.convert(Pair(8.0, -7.0))))
        assertEquals(map.missing, map.convert(null))
    }
}
