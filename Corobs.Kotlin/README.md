# Corobs for Kotlin

The Kotlin port of [Corobs](../README.md): Correlithm Object technology from Dr. P. Nick Lawrence's
*Correlithm Object Technology* (2004), pure and deterministic. It reproduces the C# reference
(`Corobs.Csharp`) bit for bit under the same seed, checked against
[`conformance/vectors.json`](../conformance/README.md). No runtime dependency — the build declares
none, and `PurityTest` checks it.

| Package | Holds |
|---|---|
| `corobs.seeding` | `SeededPrng` — xoshiro256** under one seed; `derive(label)` child streams |
| `corobs.geometry` | `NCube` statistics (Table II-1, Eq. III-H/J/Q); `Correlithm` points |
| `corobs.strings` | string COs: `StringCo.line/ring/plane` (Ch. VII) |
| `corobs.converters` | `CardinalConverter`, `OrdinalConverter`, `ContinuousConverter`, `PlanarConverter`; `null` converts to the midpoint |
| `corobs.mining` | `PatternMiner`, `RuleMiner`, `Cue.find`: patterns, rules `s.p >: t.q`, ranked cues |
| `corobs.bench` | `Bench.holdoutRecall`, `Bench.reach`, `Bench.cascadeYield` |

## Example

```kotlin
val root = SeededPrng(2004)
val faction = CardinalConverter<String>(root.derive("faction"), 64)
val age = ContinuousConverter(root.derive("age"), 64, 0.0, 120.0)

val a = faction.convert("Underclan")
val b = faction.convert("Arcturus")
println("strangers: ${a.distanceTo(b) / NCube.standardDistance(64)} of mu")

val x = age.convert(30.0)
val y = age.convert(31.0)
println("neighbours: ${NCube.bitContent(64, x.distanceTo(y))} bits")

val points = (0 until 200).map { PlyPoint(it, Correlithm.random(root, 64)) }
println("${PatternMiner().mine(points).size} patterns among random points")
```

Missing values are `null` (and `NaN` for `ContinuousConverter`); they convert to the cube's
midpoint.

## Errors

Every refusal the C# reference throws as `ArgumentException`/`ArgumentOutOfRangeException` is an
`IllegalArgumentException` here; `InvalidOperationException` (a planar `StringCo.at(t)`, or a
non-planar `at(x, y)`) is an `IllegalStateException`.

Generic functions that need an order (`PatternMiner.mine`, `Cue.find`) take an optional
`Comparator<TId>`; when omitted they fall back to `TId`'s own `Comparable` order, mirroring C#'s
`Comparer<T>.Default`. Equality always uses `TId`'s own `equals`/`hashCode` — there is no separate
`IEqualityComparer` parameter, since every conformance case (and the natural Kotlin idiom) needs
only natural equality; a caller after custom identity wraps its id in its own type.

## Determinism notes

- `sin`, `cos`, `log` and `pow` come from `kotlin.math` (`java.lang.Math`); `sqrt` is IEEE-754
  correctly rounded on every JVM, so distances compare bit for bit. The conformance tolerance
  (1e-12 relative) covers the few transcendental results that could, in principle, differ in the
  last bit between JVMs.
- The JVM never fuses multiply-add on its own, so `a + (b - a) * f`, `x * dx + y * dy` and the
  squared-distance sum round exactly as the reference's do.
- `Bench.holdoutRecall` rounds half to even (`Math.rint`), as .NET's `Math.Round` does, and orders
  pair ids by their own `toString()` text compared as UTF-16 code units (`"10" < "9"`), matching
  C#'s `string.CompareOrdinal`.
- `SeededPrng` uses `ULong` throughout, so xoshiro256**, SplitMix64 and the FNV-1a64 hash in
  `derive` wrap at 2^64 exactly as the reference's `ulong` arithmetic does. `derive` hashes the
  seed's 8 little-endian bytes, then the label's UTF-8 bytes.
- Ring phase is `phase = t - o; phase -= floor(phase)`, written exactly like that (not `%`, which
  differs from `floor`-based wrapping for negative values).

## Build and test

```
./gradlew build
./gradlew test
```

or, from the repository root, `pwsh ./build.ps1 -Profile Kotlin -Test`.

Tests read the vectors at `../conformance/vectors.json` (or the `corobs.vectors` system property);
Gradle sets it automatically.
