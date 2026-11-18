package corobs.geometry

import corobs.seeding.SeededPrng
import kotlin.math.sqrt

/**
 * A correlithm object: one point in the real unit N-cube, every coordinate in [0, 1]. A CO is a
 * *soft token* (Ch. IV) - it stands for its datum exactly at its coordinates and, to a degree
 * [NCube.bitContent] quantifies, at every point nearby. Immutable.
 */
class Correlithm private constructor(private val c: DoubleArray) {
    /**
     * N: the dimensionality of the cube this point lives in. All the N-cube statistics ([NCube])
     * are a function of this number.
     */
    val dimensions: Int get() = c.size

    /** The coordinate on one dimension, in [0, 1]. */
    operator fun get(dimension: Int): Double = c[dimension]

    /** All N coordinates, in order. */
    val coordinates: DoubleArray get() = c.copyOf()

    /** Euclidean distance squared to [other], from the same cube. */
    fun squaredDistanceTo(other: Correlithm): Double {
        checkSame(other)
        var s = 0.0
        val a = c
        val b = other.c
        for (i in a.indices) {
            val d = a[i] - b[i]
            s += d * d
        }
        return s
    }

    /**
     * Euclidean distance to [other] - compare against [NCube.standardDistance] to read it as
     * information ([NCube.bitContent]).
     */
    fun distanceTo(other: Correlithm): Double = sqrt(squaredDistanceTo(other))

    /**
     * Linear interpolation by [fraction] from this point toward [other]. Note Ch. VII's warning:
     * interpolated points "take a shortcut" and sit closer than standard distance to third
     * points; use `StringCo` for sequences.
     */
    fun interpolate(other: Correlithm, fraction: Double): Correlithm {
        checkSame(other)
        require(fraction in 0.0..1.0) { "fraction" }
        val out = DoubleArray(c.size)
        for (i in out.indices) out[i] = c[i] + (other.c[i] - c[i]) * fraction
        return Correlithm(out)
    }

    /** True when every coordinate matches exactly - not a proximity test. Two independently drawn
     * points are, by the book's statistics, never equal; use [distanceTo] for that. */
    override fun equals(other: Any?): Boolean =
        other is Correlithm && c.contentEquals(other.c)

    /** Consistent with [equals]: equal points hash equal. */
    override fun hashCode(): Int = c.contentHashCode()

    /** Just the dimensionality; coordinates are not meant to be read as text. */
    override fun toString(): String = "CO[$dimensions]"

    private fun checkSame(other: Correlithm) {
        require(other.c.size == c.size) { "Points from different spaces have no distance." }
    }

    companion object {
        /**
         * A point chosen uniformly at random from the whole cube - a fresh token, at standard
         * distance from every other random token with overwhelming probability.
         */
        fun random(prng: SeededPrng, dimensions: Int): Correlithm {
            val c = DoubleArray(checkDimensions(dimensions))
            for (i in c.indices) c[i] = prng.nextDouble()
            return Correlithm(c)
        }

        /**
         * The cube's centre, 0.5 in every dimension - where a missing value goes, because the
         * midpoint is at [NCube.standardRadius] from everything and carries no bits.
         */
        fun midpoint(dimensions: Int): Correlithm {
            val c = DoubleArray(checkDimensions(dimensions)) { 0.5 }
            return Correlithm(c)
        }

        /** A point at exactly these coordinates; each must lie in [0, 1]. */
        fun of(coordinates: DoubleArray): Correlithm {
            require(coordinates.isNotEmpty()) { "A point needs at least one coordinate." }
            for (v in coordinates) require(!v.isNaN() && v in 0.0..1.0) { "Every coordinate must lie in [0, 1]." }
            return Correlithm(coordinates.copyOf())
        }

        /** The coordinate-wise mean of a set of points. */
        fun centroid(points: Collection<Correlithm>): Correlithm {
            require(points.isNotEmpty()) { "A centroid needs at least one point." }
            var sum: DoubleArray? = null
            for (p in points) {
                if (sum == null) sum = DoubleArray(p.dimensions)
                require(sum.size == p.dimensions) { "All points must share one dimensionality." }
                for (i in sum.indices) sum[i] += p.c[i]
            }
            val out = sum!!
            for (i in out.indices) out[i] /= points.size
            return Correlithm(out)
        }

        /**
         * A point that superposes several: their centroid. Each component remains recoverable -
         * the centroid of K random points lies at about mu*sqrt((K-1)/K)*... closer to each than
         * a random point would be (Ch. VIII, Superposition).
         */
        fun superpose(points: Collection<Correlithm>): Correlithm = centroid(points)

        private fun checkDimensions(dimensions: Int): Int {
            require(dimensions > 0) { "dimensions" }
            return dimensions
        }
    }
}
