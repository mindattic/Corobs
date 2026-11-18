package corobs.geometry

import kotlin.math.ln
import kotlin.math.pow
import kotlin.math.sqrt

/**
 * The statistics of the real unit N-cube (Lawrence, *Correlithm Object Technology*, Ch. II-III).
 * Two points chosen at random are almost always [standardDistance] apart, with a standard
 * deviation that does not grow with N (Table II-1). Proximity far below that distance is
 * therefore information: [bitContent] says how much (Eq. III-H), [probabilityOfProximity] how
 * unlikely by chance (Eq. III-J), [pointCapacity] how many random points fit before two collide
 * (Eq. III-Q). Valid for N of about 20 and up; 50-128 is the working range.
 */
object NCube {
    /** sigma of the distance between two random points: sqrt(7/120) ~= 0.2415, independent of N. */
    const val STANDARD_DEVIATION: Double = 0.24152294576982397

    /** sigma of the distance from the midpoint to a random point: sqrt(1/60) ~= 0.1291. */
    const val RADIUS_DEVIATION: Double = 0.12909944487358055

    /** sigma of the distance from a corner to a random point: sqrt(1/15) ~= 0.2582. */
    const val DIAMETER_DEVIATION: Double = 0.2581988897471611

    /** mu: expected distance between two random points, sqrt(N/6). */
    fun standardDistance(dimensions: Int): Double = sqrt(check(dimensions) / 6.0)

    /** Expected distance from the midpoint to a random point, sqrt(N/12). */
    fun standardRadius(dimensions: Int): Double = sqrt(check(dimensions) / 12.0)

    /** Expected distance from a corner to a random point, sqrt(N/3). */
    fun standardDiameter(dimensions: Int): Double = sqrt(check(dimensions) / 3.0)

    /** Expected distance between two random corners, sqrt(N/2). */
    fun cornerDistance(dimensions: Int): Double = sqrt(check(dimensions) / 2.0)

    /** Midpoint to any corner, exactly sqrt(N/4). */
    fun halfDiagonal(dimensions: Int): Double = sqrt(check(dimensions) / 4.0)

    /** Opposite corners, exactly sqrt(N). */
    fun majorDiagonal(dimensions: Int): Double = sqrt(check(dimensions).toDouble())

    /** How many standard deviations below mu a distance lies (negative when beyond mu). */
    fun deviationsBelow(dimensions: Int, distance: Double): Double =
        (standardDistance(dimensions) - distance) / STANDARD_DEVIATION

    /** The distance that lies [deviations] sigma below mu. */
    fun distanceAtDeviations(dimensions: Int, deviations: Double): Double =
        standardDistance(dimensions) - deviations * STANDARD_DEVIATION

    /**
     * Eq. III-H: bits of information in two points lying [distance] apart,
     * ((mu - d)/sigma)^2 / ln 2 ~= 24.75*(mu - d)^2. Zero at or beyond standard distance. The
     * book's rule of thumb - a little over four bits per dimension at d = 0 - falls out of this.
     */
    fun bitContent(dimensions: Int, distance: Double): Double {
        val x = deviationsBelow(dimensions, distance)
        return if (x <= 0) 0.0 else x * x / ln(2.0)
    }

    /** The distance at which proximity is worth [bits] bits. */
    fun distanceForBits(dimensions: Int, bits: Double): Double {
        require(bits >= 0) { "bits" }
        return standardDistance(dimensions) - STANDARD_DEVIATION * sqrt(bits * ln(2.0))
    }

    /**
     * Eq. III-J: the probability that two random points lie closer than [distance],
     * 10^(-7.45(mu - d)^2) = 2^(-bits). One at or beyond mu.
     */
    fun probabilityOfProximity(dimensions: Int, distance: Double): Double =
        2.0.pow(-bitContent(dimensions, distance))

    /**
     * Eq. III-Q: how many random points can be placed before two are expected to lie closer than
     * [distance], 10^(3.7(mu - d)^2).
     */
    fun pointCapacity(dimensions: Int, distance: Double): Double {
        val gap = standardDistance(dimensions) - distance
        return if (gap <= 0) 1.0 else 10.0.pow(3.7 * gap * gap)
    }

    private fun check(dimensions: Int): Int {
        require(dimensions > 0) { "A space needs at least one dimension; the statistics hold from about 20." }
        return dimensions
    }
}
