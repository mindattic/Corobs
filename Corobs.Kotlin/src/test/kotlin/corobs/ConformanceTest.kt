package corobs

import corobs.bench.Bench
import corobs.bench.RecallResult
import corobs.converters.CardinalConverter
import corobs.converters.ContinuousConverter
import corobs.converters.OrdinalConverter
import corobs.converters.PlanarConverter
import corobs.geometry.Correlithm
import corobs.geometry.NCube
import corobs.mining.Cue
import corobs.mining.PatternMiner
import corobs.mining.PlyPoint
import corobs.mining.RuleMiner
import corobs.seeding.SeededPrng
import corobs.strings.StringCo
import kotlin.test.Test
import kotlin.test.assertTrue

/**
 * conformance/vectors.json is the C# reference implementation's exact output on a fixed set of
 * inputs. This port must reproduce it. Hex strings are IEEE-754 bits compared exactly; JSON
 * numbers pass through log/pow or a support ratio and compare to 1e-12 relative. See
 * conformance/README.md.
 */
class ConformanceTest {
    @Test
    fun prng() {
        val v = loadVectors()
        val bad = mutableListOf<String>()
        for (c in v.getJSONArray("prng").objects()) {
            val seed = c.getString("seed").toLong()
            val u = SeededPrng(seed)
            val uint64 = c.getJSONArray("uint64")
            for (i in 0 until uint64.length()) {
                if (u.nextUInt64() != uint64.getString(i).toULong()) bad.add("seed $seed uint64[$i]")
            }
            val d = SeededPrng(seed)
            val doubles = c.getJSONArray("doubles")
            for (i in 0 until doubles.length()) {
                if (!sameBits(d.nextDouble(), doubles.getString(i))) bad.add("seed $seed doubles[$i]")
            }
            for (nx in c.getJSONArray("next").objects()) {
                val max = nx.getInt("max")
                val p = SeededPrng(seed)
                val values = nx.getJSONArray("values")
                for (i in 0 until values.length()) {
                    if (p.next(max) != values.getInt(i)) bad.add("seed $seed next($max)[$i]")
                }
            }
        }
        assertTrue(bad.isEmpty(), bad.take(10).toString())
    }

    @Test
    fun derive() {
        val v = loadVectors()
        val bad = mutableListOf<String>()
        for (c in v.getJSONArray("derive").objects()) {
            val seed = c.getString("seed").toLong()
            val label = c.getString("label")
            val child = SeededPrng(seed).derive(label)
            if (child.seed != c.getString("childSeed").toLong()) bad.add("$seed/$label childSeed")
            if (child.nextUInt64() != c.getString("firstUint64").toULong()) bad.add("$seed/$label firstUint64")
            if (child.derive("x").seed != c.getString("grandchildSeed").toLong()) bad.add("$seed/$label grandchildSeed")
        }
        assertTrue(bad.isEmpty(), bad.take(10).toString())
    }

    @Test
    fun ncube() {
        val v = loadVectors().getJSONObject("ncube")
        val bad = mutableListOf<String>()
        fun check(name: String, actual: Double, expected: Double) {
            if (!close(actual, expected)) bad.add("$name: $actual vs $expected")
        }
        check("standardDeviation", NCube.STANDARD_DEVIATION, v.getDouble("standardDeviation"))
        check("radiusDeviation", NCube.RADIUS_DEVIATION, v.getDouble("radiusDeviation"))
        check("diameterDeviation", NCube.DIAMETER_DEVIATION, v.getDouble("diameterDeviation"))
        for (c in v.getJSONArray("cases").objects()) {
            val n = c.getInt("n")
            check("N=$n standardDistance", NCube.standardDistance(n), c.getDouble("standardDistance"))
            check("N=$n standardRadius", NCube.standardRadius(n), c.getDouble("standardRadius"))
            check("N=$n standardDiameter", NCube.standardDiameter(n), c.getDouble("standardDiameter"))
            check("N=$n cornerDistance", NCube.cornerDistance(n), c.getDouble("cornerDistance"))
            check("N=$n halfDiagonal", NCube.halfDiagonal(n), c.getDouble("halfDiagonal"))
            check("N=$n majorDiagonal", NCube.majorDiagonal(n), c.getDouble("majorDiagonal"))
            for (e in c.getJSONArray("distances").objects()) {
                val d = e.getDouble("distance")
                check("N=$n d=$d deviationsBelow", NCube.deviationsBelow(n, d), e.getDouble("deviationsBelow"))
                check("N=$n d=$d bitContent", NCube.bitContent(n, d), e.getDouble("bitContent"))
                check("N=$n d=$d probabilityOfProximity", NCube.probabilityOfProximity(n, d), e.getDouble("probabilityOfProximity"))
                check("N=$n d=$d pointCapacity", NCube.pointCapacity(n, d), e.getDouble("pointCapacity"))
            }
            for (e in c.getJSONArray("bitsToDistance").objects()) {
                check("N=$n distanceForBits", NCube.distanceForBits(n, e.getDouble("bits")), e.getDouble("distanceForBits"))
            }
            for (e in c.getJSONArray("distanceAtDeviations").objects()) {
                check("N=$n distanceAtDeviations", NCube.distanceAtDeviations(n, e.getDouble("deviations")), e.getDouble("distance"))
            }
        }
        assertTrue(bad.isEmpty(), bad.take(10).toString())
    }

    @Test
    fun correlithm() {
        val c = loadVectors().getJSONObject("correlithm")
        val prng = SeededPrng(c.getString("seed").toLong())
        val n = c.getInt("dimensions")
        val a = Correlithm.random(prng, n)
        val b = Correlithm.random(prng, n)
        val mid = Correlithm.midpoint(n)
        assertTrue(samePoint(a, c.getJSONArray("a")))
        assertTrue(samePoint(b, c.getJSONArray("b")))
        assertTrue(samePoint(mid, c.getJSONArray("midpoint")))
        assertTrue(sameBits(a.squaredDistanceTo(b), c.getString("squaredDistance")))
        assertTrue(sameBits(a.distanceTo(b), c.getString("distance")))
        assertTrue(samePoint(Correlithm.centroid(listOf(a, b, mid)), c.getJSONArray("centroidOfABMidpoint")))
        for (e in c.getJSONArray("interpolate").objects()) {
            val f = e.getDouble("fraction")
            assertTrue(samePoint(a.interpolate(b, f), e.getJSONArray("point")), "interpolate $f")
        }
    }

    @Test
    fun strings() {
        val s = loadVectors().getJSONObject("strings")
        val n = s.getInt("dimensions")
        val bad = mutableListOf<String>()

        val lineV = s.getJSONObject("line")
        val line = StringCo.line(SeededPrng(lineV.getString("seed").toLong()), n)
        for (e in lineV.getJSONArray("at").objects()) {
            val t = bitsOf(e.getString("t"))
            if (!samePoint(line.at(t), e.getJSONArray("point"))) bad.add("line at $t")
        }
        for (key in listOf("atIndex", "atIndexSingle")) {
            for (e in lineV.getJSONArray(key).objects()) {
                val index = e.getInt("index")
                val count = e.getInt("count")
                if (!samePoint(line.atIndex(index, count), e.getJSONArray("point"))) bad.add("line $key $index/$count")
            }
        }

        val ringV = s.getJSONObject("ring")
        val ring = StringCo.ring(SeededPrng(ringV.getString("seed").toLong()), n)
        for (e in ringV.getJSONArray("at").objects()) {
            val t = bitsOf(e.getString("t"))
            if (!samePoint(ring.at(t), e.getJSONArray("point"))) bad.add("ring at $t")
        }
        for (e in ringV.getJSONArray("atIndex").objects()) {
            val index = e.getInt("index")
            if (!samePoint(ring.atIndex(index, e.getInt("count")), e.getJSONArray("point"))) bad.add("ring atIndex $index")
        }

        val planeV = s.getJSONObject("plane")
        val plane = StringCo.plane(SeededPrng(planeV.getString("seed").toLong()), n)
        for (e in planeV.getJSONArray("at").objects()) {
            val x = bitsOf(e.getString("x"))
            val y = bitsOf(e.getString("y"))
            if (!samePoint(plane.at(x, y), e.getJSONArray("point"))) bad.add("plane at ($x, $y)")
        }
        assertTrue(bad.isEmpty(), bad.take(10).toString())
    }

    @Test
    fun converters() {
        val cv = loadVectors().getJSONObject("converters")
        val n = cv.getInt("dimensions")
        val bad = mutableListOf<String>()
        assertTrue(samePoint(Correlithm.midpoint(n), cv.getJSONArray("missing")))

        val cardV = cv.getJSONObject("cardinal")
        val cardinal = CardinalConverter<String>(SeededPrng(cardV.getString("seed").toLong()), n)
        for (e in cardV.getJSONArray("cases").objects()) {
            val value = e.getString("value")
            if (!samePoint(cardinal.convert(value), e.getJSONArray("point"))) bad.add("cardinal '$value'")
        }

        val ordV = cv.getJSONObject("ordinal")
        val order = ordV.getJSONArray("order").let { a -> (0 until a.length()).map { a.getString(it) } }
        val ordinal = OrdinalConverter(SeededPrng(ordV.getString("seed").toLong()), n, order)
        for (e in ordV.getJSONArray("cases").objects()) {
            val value = e.getString("value")
            if (!samePoint(ordinal.convert(value), e.getJSONArray("point"))) bad.add("ordinal '$value'")
        }

        for (name in listOf("continuousLine", "continuousRing")) {
            val c = cv.getJSONObject(name)
            val conv = ContinuousConverter(
                SeededPrng(c.getString("seed").toLong()), n,
                c.getDouble("min"), c.getDouble("max"), wraps = name == "continuousRing",
            )
            for (e in c.getJSONArray("cases").objects()) {
                val value = bitsOf(e.getString("value"))
                if (!samePoint(conv.convert(value), e.getJSONArray("point"))) bad.add("$name $value")
            }
        }

        val plV = cv.getJSONObject("planar")
        val planar = PlanarConverter(
            SeededPrng(plV.getString("seed").toLong()), n,
            plV.getDouble("minX"), plV.getDouble("maxX"), plV.getDouble("minY"), plV.getDouble("maxY"),
        )
        for (e in plV.getJSONArray("cases").objects()) {
            val x = bitsOf(e.getString("x"))
            val y = bitsOf(e.getString("y"))
            if (!samePoint(planar.convert(Pair(x, y)), e.getJSONArray("point"))) bad.add("planar ($x, $y)")
        }
        assertTrue(bad.isEmpty(), bad.take(10).toString())
    }

    @Test
    fun mining() {
        val m = loadVectors().getJSONObject("mining")
        fun ply(name: String): List<PlyPoint<Int>> =
            m.getJSONObject("plies").getJSONArray(name).objects().map { e ->
                PlyPoint(e.getInt("id"), pointOf(e.getJSONArray("point")))
            }
        val faction = ply("faction")
        val turf = ply("turf")
        val pm = m.getJSONObject("patternMiner")
        val miner = PatternMiner(minDeviations = pm.getDouble("minDeviations"), minMembers = pm.getInt("minMembers"))
        val fp = miner.mine(faction)
        val tp = miner.mine(turf)

        val bad = mutableListOf<String>()
        for ((name, actual) in listOf("faction" to fp, "turf" to tp)) {
            val expected = m.getJSONObject("patterns").getJSONArray(name).objects()
            if (expected.size != actual.size) {
                bad.add("$name: ${actual.size} patterns, expected ${expected.size}")
                continue
            }
            for (i in expected.indices) {
                val e = expected[i]
                val p = actual[i]
                if (p.members != e.getJSONArray("members").ints()) bad.add("$name[$i] members ${p.members}")
                if (!samePoint(p.centroid, e.getJSONArray("centroid"))) bad.add("$name[$i] centroid")
                if (!sameBits(p.radius, e.getString("radius"))) bad.add("$name[$i] radius")
                if (!sameBits(p.meanPairDistance, e.getString("meanPairDistance"))) bad.add("$name[$i] meanPairDistance")
                if (!close(p.bits, e.getDouble("bits"))) bad.add("$name[$i] bits")
            }
        }

        val rules = RuleMiner(minSupport = m.getJSONObject("ruleMiner").getDouble("minSupport"))
            .mine("faction", fp, "turf", tp)
        val expectedRules = m.getJSONArray("rules").objects()
        if (expectedRules.size != rules.size) bad.add("${rules.size} rules, expected ${expectedRules.size}")
        for (i in 0 until minOf(expectedRules.size, rules.size)) {
            val e = expectedRules[i]
            val r = rules[i]
            if (r.sourcePly != e.getString("sourcePly") || r.targetPly != e.getString("targetPly")) bad.add("rule[$i] plies")
            if (r.source !== fp[e.getInt("sourcePattern")]) bad.add("rule[$i] source pattern")
            if (r.target !== tp[e.getInt("targetPattern")]) bad.add("rule[$i] target pattern")
            if (!close(r.support, e.getDouble("support"))) bad.add("rule[$i] support")
            if (!close(r.bits, e.getDouble("bits"))) bad.add("rule[$i] bits")
        }

        val plies = mapOf(
            "faction" to faction.associate { it.id to it.point },
            "turf" to turf.associate { it.id to it.point },
        )
        val hits = Cue(targetDeviations = m.getJSONObject("cue").getDouble("targetDeviations")).find(rules, plies)
        val expectedHits = m.getJSONArray("hits").objects()
        if (expectedHits.size != hits.size) bad.add("${hits.size} hits, expected ${expectedHits.size}")
        for (i in 0 until minOf(expectedHits.size, hits.size)) {
            val e = expectedHits[i]
            val h = hits[i]
            val rule = rules[e.getInt("rule")]
            if (h.id != e.getInt("id")) bad.add("hit[$i] id ${h.id}")
            if (h.rule.source !== rule.source || h.rule.target !== rule.target) bad.add("hit[$i] rule")
            if (!sameBits(h.sourceDistance, e.getString("sourceDistance"))) bad.add("hit[$i] sourceDistance")
            if (!sameBits(h.targetDistance, e.getString("targetDistance"))) bad.add("hit[$i] targetDistance")
            if (!close(h.bits, e.getDouble("bits"))) bad.add("hit[$i] bits")
            if (h.rank != e.getInt("rank")) bad.add("hit[$i] rank")
        }
        assertTrue(bad.isEmpty(), bad.take(10).toString())
    }

    @Test
    fun bench() {
        val b = loadVectors().getJSONObject("bench")
        val pairsArr = b.getJSONArray("pairs")
        val pairs = (0 until pairsArr.length()).map { i ->
            val p = pairsArr.getJSONArray(i)
            Pair(p.getInt(0), p.getInt(1))
        }
        val predictors = b.getJSONObject("predictors")
        fun table(name: String): Map<Int, List<Int>> {
            val obj = predictors.getJSONObject(name)
            return obj.stringKeys().associate { k -> k.toInt() to obj.getJSONArray(k).ints() }
        }

        val bad = mutableListOf<String>()
        for (c in b.getJSONArray("holdoutRecall").objects()) {
            val name = c.getString("predictor")
            val t = table(name)
            val r = Bench.holdoutRecall(pairs, c.getDouble("holdoutFraction"), c.getString("seed").toLong()) { t[it] ?: emptyList() }
            val e = c.getJSONObject("result")
            val expected = RecallResult(e.getInt("hidden"), e.getInt("recovered"), e.getInt("predicted"), e.getInt("predictedTrue"))
            if (r != expected) bad.add("$name ${c.getDouble("holdoutFraction")}: $r vs $expected")
        }

        val reachV = b.getJSONObject("reach")
        val adjacencyObj = reachV.getJSONObject("adjacency")
        val adjacency = adjacencyObj.stringKeys().associate { k -> k.toInt() to adjacencyObj.getJSONArray(k).ints() }
        val ids = adjacency.keys.sorted()
        val reach = Bench.reach(ids, { adjacency[it] ?: emptyList() }, reachV.getInt("maxHops"))
        val means = reachV.getJSONArray("meanReachableByHop").let { a -> (0 until a.length()).map { a.getDouble(it) } }
        if (reach.meanReachableByHop.size != means.size) bad.add("meanReachableByHop size")
        for (i in means.indices) {
            if (!close(reach.meanReachableByHop[i], means[i])) bad.add("meanReachableByHop[$i]")
        }
        if (reach.isolated != reachV.getInt("isolated")) bad.add("isolated")
        if (reach.total != reachV.getInt("total")) bad.add("total")

        for (c in b.getJSONArray("cascadeYield").objects()) {
            val y = Bench.cascadeYield(c.getInt("closedByCascade"), c.getInt("directFixes"))
            if (!close(y, c.getDouble("yield"))) bad.add("cascadeYield")
        }
        assertTrue(bad.isEmpty(), bad.take(10).toString())
    }
}
