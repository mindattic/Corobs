package corobs.converters

import corobs.geometry.Correlithm
import corobs.seeding.SeededPrng
import corobs.strings.StringCo

/**
 * Moves world data into CO space (a *sensor*, Ch. IX). Every converter answers the same question
 * for a missing value: the cube's midpoint, which carries no bits.
 */
interface Converter<T : Any> {
    /** N: the dimensionality of the points this converter produces. */
    val dimensions: Int

    /** Where an absent value lands: [Correlithm.midpoint]. */
    val missing: Correlithm

    /** The point for a value, or [missing] for `null`. */
    fun convert(value: T?): Correlithm
}

/**
 * A cardinal set - values with no order (a faction, a species, a type): each distinct value gets
 * its own random CO, derived from the seed and the value's key so the mapping is the same on
 * every build regardless of the order values were first seen.
 */
class CardinalConverter<T : Any>(
    private val root: SeededPrng,
    override val dimensions: Int,
    private val key: (T) -> String = { it.toString() },
) : Converter<T> {
    private val cache = HashMap<String, Correlithm>()

    override val missing: Correlithm = Correlithm.midpoint(dimensions)

    /** The value's CO (created and cached on first use), or [missing] for `null`. */
    override fun convert(value: T?): Correlithm {
        if (value == null) return missing
        val k = key(value)
        return cache.getOrPut(k) { Correlithm.random(root.derive(k), dimensions) }
    }
}

/**
 * An ordinal set - values with an order but no scale (tiers, ranks, an alphabet): evenly spaced
 * positions on a line string CO, so neighbours are near and the extremes are at standard distance
 * (Fig. VII-8). An unknown value is an error, not a guess.
 */
class OrdinalConverter<T : Any>(
    prng: SeededPrng,
    override val dimensions: Int,
    order: List<T>,
) : Converter<T> {
    private val index: Map<T, Int>
    private val line: StringCo = StringCo.line(prng, dimensions)

    /** How many distinct values are in the order. */
    val count: Int get() = index.size

    override val missing: Correlithm = Correlithm.midpoint(dimensions)

    init {
        require(order.isNotEmpty()) { "An ordinal set needs at least one value." }
        val m = LinkedHashMap<T, Int>()
        for ((i, v) in order.withIndex()) m[v] = i
        index = m
    }

    /**
     * The value's position on the line ([missing] for `null`); throws for a value outside the
     * ordered set, since there is no sensible place to guess it belongs.
     */
    override fun convert(value: T?): Correlithm {
        if (value == null) return missing
        val i = index[value] ?: throw IllegalArgumentException("'$value' is not in this ordinal set.")
        return line.atIndex(i, index.size)
    }
}

/**
 * A continuous variable on [min, max] - an age, a date, a price - mapped onto a line string CO,
 * or onto a ring when the range wraps (hours of the day, compass bearings).
 */
class ContinuousConverter(
    prng: SeededPrng,
    override val dimensions: Int,
    private val min: Double,
    private val max: Double,
    private val wraps: Boolean = false,
) : Converter<Double> {
    private val string: StringCo = if (wraps) StringCo.ring(prng, dimensions) else StringCo.line(prng, dimensions)

    override val missing: Correlithm = Correlithm.midpoint(dimensions)

    init {
        require(max > min) { "max must exceed min." }
    }

    /**
     * The value's point on the string ([missing] for `null`, `NaN`, or an infinite value on a
     * ring, which has no phase to land on).
     */
    override fun convert(value: Double?): Correlithm {
        if (value == null || value.isNaN()) return missing
        // COR-T5 (docs/BUGS.md, a decision, not a proven error): a ring has no phase for infinity.
        if (wraps && value.isInfinite()) return missing
        val t = (value - min) / (max - min)
        return string.at(t)
    }
}

/** A point in a bounded plane - a map position - on a planar string CO (Fig. VII-10). */
class PlanarConverter(
    prng: SeededPrng,
    override val dimensions: Int,
    private val minX: Double,
    private val maxX: Double,
    private val minY: Double,
    private val maxY: Double,
) : Converter<Pair<Double, Double>> {
    private val plane: StringCo = StringCo.plane(prng, dimensions)

    override val missing: Correlithm = Correlithm.midpoint(dimensions)

    init {
        require(maxX > minX && maxY > minY) { "Each axis needs max > min." }
    }

    /** The value's point on the plane ([missing] for `null` or a `NaN` coordinate). */
    override fun convert(value: Pair<Double, Double>?): Correlithm {
        if (value == null) return missing
        val (x, y) = value
        if (x.isNaN() || y.isNaN()) return missing
        return plane.at((x - minX) / (maxX - minX), (y - minY) / (maxY - minY))
    }
}
