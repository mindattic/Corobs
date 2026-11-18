package corobs.strings

import corobs.geometry.Correlithm
import corobs.seeding.SeededPrng
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.floor
import kotlin.math.max
import kotlin.math.min
import kotlin.math.sin

/**
 * A string CO (Ch. VII): a lower-dimensional geometry - a line, a ring, a plane - embedded in the
 * N-cube so that distance along the geometry is reflected as distance in the cube, rising from
 * zero to standard distance as positions move apart, while every position stays at standard
 * distance from any unrelated random point.
 *
 * Construction follows the book's advice to "distribute the anomalies randomly": each dimension
 * carries two random values and switches between them at its own random breakpoint along the
 * geometry. Two positions then differ in exactly the dimensions whose breakpoint lies between
 * them, so the expected squared distance is mu^2 times the fraction of such dimensions -
 * sqrt(|dt|)*mu on a line, sqrt(2*delta)*mu around a ring (delta <= 1/2), and isotropic in the
 * plane. No interpolation is involved, so no position "takes a shortcut" toward third points.
 */
class StringCo private constructor(
    private val kind: Kind,
    private val a: DoubleArray,
    private val b: DoubleArray,
    private val o: DoubleArray,
    private val dx: DoubleArray?,
    private val dy: DoubleArray?,
) {
    private enum class Kind { LINE, RING, PLANE }

    /** N: the dimensionality of the cube this geometry is embedded in. */
    val dimensions: Int get() = a.size

    /** The point at position t on a line (clamped to [0, 1]) or a ring (taken mod 1). */
    fun at(t: Double): Correlithm {
        check(kind != Kind.PLANE) { "A planar string CO takes two coordinates." }
        require(!t.isNaN()) { "t" }
        val c = DoubleArray(dimensions)
        if (kind == Kind.LINE) {
            val tc = t.coerceIn(0.0, 1.0)
            for (i in c.indices) c[i] = if (tc < o[i]) a[i] else b[i]
        } else {
            // COR-T4 (docs/BUGS.md): infinity has no phase; the old path returned a point off the ring.
            require(!t.isInfinite()) { "t" }
            for (i in c.indices) {
                var phase = t - o[i]
                phase -= floor(phase)
                c[i] = if (phase < 0.5) a[i] else b[i]
            }
        }
        return Correlithm.of(c)
    }

    /** The point at (x, y) on a plane, each clamped to [0, 1]. */
    fun at(x: Double, y: Double): Correlithm {
        check(kind == Kind.PLANE) { "Only a planar string CO takes two coordinates." }
        require(!x.isNaN() && !y.isNaN()) { "x" }
        val xc = x.coerceIn(0.0, 1.0)
        val yc = y.coerceIn(0.0, 1.0)
        val c = DoubleArray(dimensions)
        for (i in c.indices) {
            val p = xc * dx!![i] + yc * dy!![i]
            c[i] = if (p < o[i]) a[i] else b[i]
        }
        return Correlithm.of(c)
    }

    /**
     * The [index]-th of [count] evenly spaced positions - an ordinal set such as an alphabet, a
     * rank or a tier (Fig. VII-8).
     */
    fun atIndex(index: Int, count: Int): Correlithm {
        require(count > 0) { "count" }
        require(index in 0 until count) { "index" }
        if (kind == Kind.RING) return at(index / count.toDouble())
        return at(if (count == 1) 0.0 else index / (count - 1).toDouble())
    }

    companion object {
        /** A line segment parameterised by t in [0, 1]. Distance between t and t' ~= mu*sqrt(|t - t'|). */
        fun line(prng: SeededPrng, dimensions: Int): StringCo {
            val (a, b) = values(prng, dimensions)
            val o = DoubleArray(dimensions) { prng.nextDouble() }
            return StringCo(Kind.LINE, a, b, o, null, null)
        }

        /**
         * A closed ring parameterised by t in [0, 1) with 0 == 1 - for hours, headings, seasons.
         * Distance between t and t' ~= mu*sqrt(2*delta) where delta is the circular gap (<= 1/2).
         */
        fun ring(prng: SeededPrng, dimensions: Int): StringCo {
            val (a, b) = values(prng, dimensions)
            val o = DoubleArray(dimensions) { prng.nextDouble() }
            return StringCo(Kind.RING, a, b, o, null, null)
        }

        /**
         * A unit square parameterised by (x, y) in [0, 1]^2. Each dimension watches a random
         * direction, so distance grows with planar separation in every direction alike - the
         * symmetric "cone" of Fig. VII-10, without the troughs of concatenated 1-D strings
         * (Fig. VII-11).
         */
        fun plane(prng: SeededPrng, dimensions: Int): StringCo {
            val (a, b) = values(prng, dimensions)
            val o = DoubleArray(dimensions)
            val dx = DoubleArray(dimensions)
            val dy = DoubleArray(dimensions)
            for (i in 0 until dimensions) {
                val theta = prng.nextDouble() * 2 * PI
                dx[i] = cos(theta)
                dy[i] = sin(theta)
                val lo = min(0.0, dx[i]) + min(0.0, dy[i])
                val hi = max(0.0, dx[i]) + max(0.0, dy[i])
                o[i] = lo + prng.nextDouble() * (hi - lo)
            }
            return StringCo(Kind.PLANE, a, b, o, dx, dy)
        }

        private fun values(prng: SeededPrng, dimensions: Int): Pair<DoubleArray, DoubleArray> {
            require(dimensions > 0) { "dimensions" }
            val a = DoubleArray(dimensions)
            val b = DoubleArray(dimensions)
            for (i in 0 until dimensions) {
                a[i] = prng.nextDouble()
                b[i] = prng.nextDouble()
            }
            return Pair(a, b)
        }
    }
}
