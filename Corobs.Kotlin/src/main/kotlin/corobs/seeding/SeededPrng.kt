package corobs.seeding

/**
 * A deterministic pseudo-random stream (xoshiro256** seeded through SplitMix64). The same seed
 * yields the same doubles on every machine and every JVM — unlike `kotlin.random.Random`, whose
 * algorithm is not a contract. Everything stochastic in COROBS draws from one of these, so a space
 * can be rebuilt bit-for-bit from its seed.
 */
class SeededPrng(val seed: Long) {
    private var s0: ULong
    private var s1: ULong
    private var s2: ULong
    private var s3: ULong

    init {
        var x = seed.toULong()
        fun splitMixNext(): ULong {
            x += 0x9E3779B97F4A7C15UL
            var z = x
            z = (z xor (z shr 30)) * 0xBF58476D1CE4E5B9UL
            z = (z xor (z shr 27)) * 0x94D049BB133111EBUL
            return z xor (z shr 31)
        }
        s0 = splitMixNext()
        s1 = splitMixNext()
        s2 = splitMixNext()
        s3 = splitMixNext()
    }

    /**
     * A child stream named by [label]: the same parent seed and label always give the same child,
     * independent of how many values the parent has produced. This is how a converter gets one
     * fixed point per category value (`prng(seed, ply, value)`).
     */
    fun derive(label: String): SeededPrng = SeededPrng(fnv1a64(seed, label).toLong())

    /**
     * The next raw 64-bit word of the xoshiro256** stream; [nextDouble] and [next] are built on
     * this.
     */
    fun nextUInt64(): ULong {
        val result = rotl(s1 * 5UL, 7) * 9UL
        val t = s1 shl 17
        s2 = s2 xor s0
        s3 = s3 xor s1
        s1 = s1 xor s2
        s0 = s0 xor s3
        s2 = s2 xor t
        s3 = rotl(s3, 45)
        return result
    }

    /** Uniform on [0, 1). */
    fun nextDouble(): Double = (nextUInt64() shr 11).toDouble() * (1.0 / (1UL shl 53).toDouble())

    /** Uniform integer on [0, [maxExclusive]). */
    fun next(maxExclusive: Int): Int {
        require(maxExclusive > 0) { "maxExclusive" }
        return (nextDouble() * maxExclusive).toInt()
    }

    private companion object {
        fun rotl(x: ULong, k: Int): ULong = (x shl k) or (x shr (64 - k))

        fun fnv1a64(seed: Long, label: String): ULong {
            var h = 14695981039346656037UL
            val s = seed.toULong()
            for (i in 0 until 8) {
                h = h xor ((s shr (8 * i)) and 0xFFUL)
                h *= 1099511628211UL
            }
            for (b in label.toByteArray(Charsets.UTF_8)) {
                h = h xor b.toUByte().toULong()
                h *= 1099511628211UL
            }
            return h
        }
    }
}
