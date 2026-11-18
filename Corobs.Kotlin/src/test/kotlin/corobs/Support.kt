package corobs

import corobs.geometry.Correlithm
import org.json.JSONArray
import org.json.JSONObject
import java.io.File

/**
 * conformance/vectors.json is the C# reference's exact output; every port must reproduce it.
 * Hex strings are IEEE-754 bits, compared exactly; JSON numbers pass through log/pow and compare
 * to 1e-12 relative. See conformance/README.md.
 */
fun loadVectors(): JSONObject {
    val path = System.getProperty("corobs.vectors")
        ?: File("..", "conformance/vectors.json").path
    return JSONObject(File(path).readText(Charsets.UTF_8))
}

/** A double from its IEEE-754 bits written as 16 hex digits. */
fun bitsOf(hex: String): Double = Double.fromBits(java.lang.Long.parseUnsignedLong(hex, 16))

fun sameBits(actual: Double, expectedHex: String): Boolean = actual.toRawBits() == java.lang.Long.parseUnsignedLong(expectedHex, 16)

fun pointOf(arr: JSONArray): Correlithm = Correlithm.of(DoubleArray(arr.length()) { bitsOf(arr.getString(it)) })

fun samePoint(actual: Correlithm, expected: JSONArray): Boolean {
    if (expected.length() != actual.dimensions) return false
    for (i in 0 until expected.length()) {
        if (!sameBits(actual[i], expected.getString(i))) return false
    }
    return true
}

/** Relative error <= 1e-12, or absolute <= 1e-300 near zero (conformance/README.md). */
fun close(actual: Double, expected: Double): Boolean {
    if (actual == expected) return true
    val diff = Math.abs(actual - expected)
    return diff <= 1e-12 * maxOf(Math.abs(actual), Math.abs(expected)) || diff <= 1e-300
}

fun JSONArray.objects(): List<JSONObject> = (0 until length()).map { getJSONObject(it) }

fun JSONArray.ints(): List<Int> = (0 until length()).map { getInt(it) }

fun JSONObject.stringKeys(): List<String> = keys().asSequence().toList()

// --- Test helpers shared across invariant tests (mirrors the other ports' Support files) ---

fun near(actual: Double, expected: Double, tolerance: Double): Boolean = Math.abs(actual - expected) <= tolerance

fun mean(xs: List<Double>): Double = xs.sum() / xs.size

private fun clamp(v: Double, lo: Double, hi: Double): Double = if (v < lo) lo else if (v > hi) hi else v

/** A point within [jitter] of [centre] on every axis, clamped to the cube. */
fun nearPoint(centre: Correlithm, prng: corobs.seeding.SeededPrng, jitter: Double): Correlithm {
    val c = DoubleArray(centre.dimensions) { i -> clamp(centre[i] + (prng.nextDouble() - 0.5) * 2 * jitter, 0.0, 1.0) }
    return Correlithm.of(c)
}

/** A predictor that knows every true pair, under the caller's key. */
fun <T : Any, K : Any> oracle(pairs: List<Pair<T, T>>, key: (T) -> K): (T) -> List<T> {
    val map = HashMap<K, MutableList<T>>()
    for ((a, b) in pairs) {
        map.getOrPut(key(a)) { mutableListOf() }.add(b)
        map.getOrPut(key(b)) { mutableListOf() }.add(a)
    }
    return { map[key(it)] ?: emptyList() }
}

