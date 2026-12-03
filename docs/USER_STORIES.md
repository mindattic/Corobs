---
codex: 1
project: Corobs
code: COR
layer: stories
status: living
updated: 2026-11-01
---
<!-- GENERATED from MindAttic.Tickets/data/Tickets.db by `tickets db render`. Do not edit: this file is rewritten from the database; change stories and tickets with the tickets CLI. -->

# Corobs — User Stories
> ✅ done (shipped & tested) · 🟡 partial · ⬜ planned. Every ✅ cites the test.

## Priority backlog
_Nothing recorded yet._

## Tickets
> Permanent log of every change and fix — this repo's ticket system. Rows are append-only: never
> delete or reword one; only move its Status (open → closed / wont-do) and fill in Ref. Status is
> a word, not a glyph, so tickets don't count toward the story index. Keep this section last.

| ID | Date | Type | Status | Summary | Ref |
|---|---|---|---|---|---|
| COR-T1 | 2026-11-01 | docs | closed | Start the permanent ticket log in the ticket database | — |
| COR-T2 | 2026-11-01 | feature | closed | Corobs: scaffold the pure Correlithm-Object library repo (solution, library, tests, source book in assets, house files) | 28a6c9a |
| COR-T3 | 2026-11-02 | docs | closed | Adopt MindAttic.Agency's docs-site pipeline and publish README to GitHub Pages (HOUSE-LAW-14) | adopt-docs-site.ps1 |
| COR-T4 | 2026-11-02 | fix | closed | Bughunt sweep, two passes: find and fix real bugs across tracked source (user request 2026-11-02) | — |
| COR-T5 | 2026-11-02 | fix | closed | Fix the open items the 2026-11-02 bughunt left for decision (ContinuousConverter wraps: Infinity like NaN) | — |
| COR-T6 | 2026-11-03 | docs | closed | Document every public member against the book; move Prose-specific consumer content out to Prose's own RFC | — |
| COR-T7 | 2026-11-03 | docs | closed | Codify core-stays-pristine and proven, catalogued bug-fix policy in AGENTS.md | — |
| COR-T8 | 2026-11-03 | chore | closed | Retrofit COR-T4/COR-T5 fixes to the bug policy: old code behind per-fix symbols, invariant tests, proofs in docs/BUGS.md | — |
| COR-T9 | 2026-11-05 | feature | closed | Restructure into a multi-language repo: C# moves to Corobs.Csharp, root build.ps1 profiles, cross-language conformance vectors generated from the C# reference | — |
| COR-T10 | 2026-11-05 | feature | closed | Port Corobs to Python (Corobs.Python): full library, pytest unit tests, passes conformance/vectors.json bit-for-bit | already done: ddca174 |
| COR-T11 | 2026-11-05 | feature | closed | Port Corobs to C++ (Corobs.Cpp): full library, GoogleTest via CMake unit tests, passes conformance/vectors.json bit-for-bit | already done: c791bd7 |
| COR-T12 | 2026-11-05 | feature | closed | Port Corobs to Java (Corobs.Java): full library, JUnit 5 via Maven unit tests, passes conformance/vectors.json bit-for-bit | already done: b38fa44 |
| COR-T13 | 2026-11-05 | feature | closed | Port Corobs to Rust (Corobs.Rust): full library, cargo test unit tests, passes conformance/vectors.json bit-for-bit | already done: 30c2f4b |
| COR-T14 | 2026-11-05 | feature | closed | Port Corobs to TypeScript (Corobs.TypeScript): full library, Vitest unit tests, passes conformance/vectors.json bit-for-bit | already done: 62b0b55 |
| COR-T15 | 2026-11-05 | feature | closed | Port Corobs to Go (Corobs.Go): full library, go test unit tests, passes conformance/vectors.json bit-for-bit | already done: 272008f |
| COR-T16 | 2026-11-05 | feature | closed | Port Corobs to Swift (Corobs.Swift): full library, Swift Testing via SwiftPM unit tests, passes conformance/vectors.json bit-for-bit | already done: e5dfd43 |
| COR-T17 | 2026-11-05 | feature | closed | Port Corobs to Julia (Corobs.Julia): full library, Test stdlib via Pkg unit tests, passes conformance/vectors.json bit-for-bit | already done: 62d51a2 |
| COR-T18 | 2026-11-10 | chore | closed | Crash recovery: commit the command-catalog sync (.agent/commands/*.md) and regenerated docs/USER_STORIES.md left uncommitted by the session crash | — |
| COR-T19 | 2026-11-17 | feature | closed | Port Corobs to Kotlin: dependency-free JVM module on the book's invariants, bit-exact conformance against conformance/vectors.json | — |
| COR-T20 | 2026-11-22 | feature | closed | Create Corobs.Python project with pytest setup and port the core Corobs primitives from Corobs.Csharp, zero runtime dependencies, fixed behaviour only | already done: ddca174 |
| COR-T21 | 2026-11-22 | feature | closed | Create Corobs.C++ project with GoogleTest via CMake setup and port the core Corobs primitives from Corobs.Csharp, zero runtime dependencies, fixed behaviour only | already done: c791bd7 |
| COR-T22 | 2026-11-22 | feature | closed | Create Corobs.Rust project with cargo test setup and port the core Corobs primitives from Corobs.Csharp, zero runtime dependencies, fixed behaviour only | already done: 30c2f4b |
| COR-T23 | 2026-11-22 | feature | closed | Create Corobs.TypeScript project with Vitest setup and port the core Corobs primitives from Corobs.Csharp, zero runtime dependencies, fixed behaviour only | already done: 62b0b55 |
| COR-T24 | 2026-11-22 | feature | closed | Create Corobs.Julia project with Test stdlib via Pkg setup and port the core Corobs primitives from Corobs.Csharp, zero runtime dependencies, fixed behaviour only | already done: 62d51a2 |
| COR-T25 | 2026-11-22 | feature | closed | Create Corobs.Java project with JUnit 5 via Maven setup and port the core Corobs primitives from Corobs.Csharp, zero runtime dependencies, fixed behaviour only | already done: b38fa44 |
| COR-T26 | 2026-11-22 | feature | closed | Port the rest of the Corobs library (including transcendental stats) from Corobs.Csharp to Java | already done: b38fa44 |
| COR-T27 | 2026-11-22 | feature | closed | Port the Corobs.Tests unit tests and the Corobs.Tests/Bugs invariant tests to Java (JUnit 5 via Maven) plus a purity test that the library has no runtime dependencies | already done: b38fa44 |
| COR-T28 | 2026-11-22 | feature | closed | Add a Java test that runs conformance/vectors.json: bit-for-bit match, 1e-12 relative for transcendental stats; fix any mismatches | already done: b38fa44 |
| COR-T29 | 2026-11-22 | feature | closed | Create Corobs.Go project with go test setup and port the core Corobs primitives from Corobs.Csharp, zero runtime dependencies, fixed behaviour only | already done: 272008f |
| COR-T30 | 2026-11-22 | feature | closed | Port the rest of the Corobs library (including transcendental stats) from Corobs.Csharp to Go | already done: 272008f |
| COR-T31 | 2026-11-22 | feature | closed | Port the Corobs.Tests unit tests and the Corobs.Tests/Bugs invariant tests to Go (go test) plus a purity test that the library has no runtime dependencies | already done: 272008f |
| COR-T32 | 2026-11-22 | feature | closed | Add a Go test that runs conformance/vectors.json: bit-for-bit match, 1e-12 relative for transcendental stats; fix any mismatches | already done: 272008f |
| COR-T33 | 2026-11-22 | feature | closed | Port the rest of the Corobs library (including transcendental stats) from Corobs.Csharp to Python | already done: ddca174 |
| COR-T34 | 2026-11-22 | feature | closed | Port the Corobs.Tests unit tests and the Corobs.Tests/Bugs invariant tests to Python (pytest) plus a purity test that the library has no runtime dependencies | already done: ddca174 |
| COR-T35 | 2026-11-22 | feature | closed | Add a Python test that runs conformance/vectors.json: bit-for-bit match, 1e-12 relative for transcendental stats; fix any mismatches | already done: ddca174 |
| COR-T36 | 2026-11-22 | feature | closed | Port the rest of the Corobs library (including transcendental stats) from Corobs.Csharp to C++ | already done: c791bd7 |
| COR-T37 | 2026-11-22 | feature | closed | Port the Corobs.Tests unit tests and the Corobs.Tests/Bugs invariant tests to C++ (GoogleTest via CMake) plus a purity test that the library has no runtime dependencies | already done: c791bd7 |
| COR-T38 | 2026-11-22 | feature | closed | Add a C++ test that runs conformance/vectors.json: bit-for-bit match, 1e-12 relative for transcendental stats; fix any mismatches | already done: c791bd7 |
| COR-T39 | 2026-11-22 | feature | closed | Port the rest of the Corobs library (including transcendental stats) from Corobs.Csharp to Rust | already done: 30c2f4b |
| COR-T40 | 2026-11-22 | feature | closed | Port the Corobs.Tests unit tests and the Corobs.Tests/Bugs invariant tests to Rust (cargo test) plus a purity test that the library has no runtime dependencies | already done: 30c2f4b |
| COR-T41 | 2026-11-22 | feature | closed | Add a Rust test that runs conformance/vectors.json: bit-for-bit match, 1e-12 relative for transcendental stats; fix any mismatches | already done: 30c2f4b |
| COR-T42 | 2026-11-22 | feature | closed | Port the rest of the Corobs library (including transcendental stats) from Corobs.Csharp to TypeScript | already done: 62b0b55 |
| COR-T43 | 2026-11-22 | feature | closed | Port the Corobs.Tests unit tests and the Corobs.Tests/Bugs invariant tests to TypeScript (Vitest) plus a purity test that the library has no runtime dependencies | already done: 62b0b55 |
| COR-T44 | 2026-11-22 | feature | closed | Add a TypeScript test that runs conformance/vectors.json: bit-for-bit match, 1e-12 relative for transcendental stats; fix any mismatches | already done: 62b0b55 |
| COR-T45 | 2026-11-22 | feature | closed | Create Corobs.Swift project with Swift Testing via SwiftPM setup and port the core Corobs primitives from Corobs.Csharp, zero runtime dependencies, fixed behaviour only | already done: e5dfd43 |
| COR-T46 | 2026-11-22 | feature | closed | Port the rest of the Corobs library (including transcendental stats) from Corobs.Csharp to Swift | already done: e5dfd43 |
| COR-T47 | 2026-11-22 | feature | closed | Port the Corobs.Tests unit tests and the Corobs.Tests/Bugs invariant tests to Swift (Swift Testing via SwiftPM) plus a purity test that the library has no runtime dependencies | already done: e5dfd43 |
| COR-T48 | 2026-11-22 | feature | closed | Add a Swift test that runs conformance/vectors.json: bit-for-bit match, 1e-12 relative for transcendental stats; fix any mismatches | already done: e5dfd43 |
| COR-T49 | 2026-11-22 | feature | closed | Port the rest of the Corobs library (including transcendental stats) from Corobs.Csharp to Julia | already done: 62d51a2 |
| COR-T50 | 2026-11-22 | feature | closed | Port the Corobs.Tests unit tests and the Corobs.Tests/Bugs invariant tests to Julia (Test stdlib via Pkg) plus a purity test that the library has no runtime dependencies | already done: 62d51a2 |
| COR-T51 | 2026-11-22 | feature | closed | Add a Julia test that runs conformance/vectors.json: bit-for-bit match, 1e-12 relative for transcendental stats; fix any mismatches | already done: 62d51a2 |
| COR-T52 | 2026-11-22 | docs | closed | 2026-11-22 morning | — |
| COR-T53 | 2026-11-24 | fix | wont-do | Hunt the whole repo for real bugs with no time limit and fix every confirmed one | portfolio reset: open-ended sweep, not a finish-line task; real bugs are filed one by one as fix tickets under the bug policy |
| COR-T54 | 2026-11-27 | chore | closed | Portfolio reset (MAT-T324): release charter (docs/RELEASE.md, one milestone), bible, and triage of every open ticket into epic>feature>task for: Corobs | 702066c |
| COR-T55 | 2026-11-27 | feature | open | Prove every language profile green and bit-for-bit conformant with the C# reference on main | — |
| COR-T56 | 2026-11-27 | feature | open | Version 1.0.0 everywhere, changelog and tag that freeze the behaviour consumers rely on | — |
| COR-T57 | 2026-11-27 | feature | open | Every language port builds and passes its tests on main | — |
| COR-T58 | 2026-11-27 | feature | closed | The conformance vectors match what the reference produces today | children done |
| COR-T59 | 2026-11-27 | feature | open | Reference and every port manifest at 1.0.0 with a changelog | — |
| COR-T60 | 2026-11-27 | feature | open | Tag v1.0.0 on main once the matrix is green and versions are bumped | — |
| COR-T61 | 2026-11-27 | chore | closed | Run build.ps1 -Profile Vectors; confirm conformance/vectors.json has no diff, or commit the regenerated file and note why | — |
| COR-T62 | 2026-11-27 | chore | open | Run build.ps1 -Profile All -Test on main; for any failing profile file a fix task (C# fixes follow the AGENTS.md bug policy) and fix it until all ten profiles pass | — |
| COR-T63 | 2026-11-27 | chore | open | Set version 1.0.0 in Corobs.csproj, pyproject.toml, Cargo.toml, package.json, pom.xml, Project.toml, CMake, Gradle and Swift/Go equivalents; add CHANGELOG.md with the 1.0.0 entry | — |
| COR-T64 | 2026-11-27 | chore | open | After the matrix is green and versions are 1.0.0, create and push annotated tag v1.0.0 on main and note it in README | — |
| COR-T65 | 2026-11-27 | feature | wont-do | MS-16 check #3 (exists) fails: CHANGELOG.md with the 1.0.0 entry; all manifests at 1.0.0; tag v1.0.0 | portfolio reset: covered by the milestone's own tasks; the check passes when they are done (steward does not re-propose a declined check ticket) |
| COR-T66 | 2026-11-29 | feature | closed | Replace the README-rendered GitHub Page with a marketing brochure (.github/brochure.json, shared Agency generator, MAT-T356) | f2655e0 |
| COR-T67 | 2026-11-29 | chore | closed | README.md becomes the standard short pointer to the repo's MindAttic docs wiki page; its full content moves to docs/overview.md, the wiki front page (MAT-T355) | — |
| COR-T68 | 2026-11-30 | feature | closed | The book implemented in C#: geometry, seeding, strings, converters, mining and bench, pure and deterministic | built: Corobs.Csharp (13cf299, 5d2862c) |
| COR-T69 | 2026-11-30 | feature | closed | NCube statistics, point correlithm objects and seeded derivable random streams | built: Corobs.Csharp/Corobs Geometry, Seeding |
| COR-T70 | 2026-11-30 | feature | closed | As a caller, I want mu, sigma, bits of proximity, probability and capacity for an N-cube, so that I can judge proximity against chance (Table II-1, Eq. III-H/J/Q) | built: Corobs.Geometry.NCube (13cf299) |
| COR-T71 | 2026-11-30 | feature | closed | As a caller, I want point COs with distance, centroid and superposition, so that facts become tokens in the cube | built: Corobs.Geometry.Correlithm (13cf299) |
| COR-T72 | 2026-11-30 | feature | closed | As a caller, I want one seed with Derive(label) child streams, so that a space rebuilds bit for bit on any machine | built: Corobs.Seeding.SeededPrng xoshiro256** (13cf299) |
| COR-T73 | 2026-11-30 | feature | closed | String COs and the converters that move world data into the cube | built: Corobs.Strings, Corobs.Converters |
| COR-T74 | 2026-11-30 | feature | closed | As a caller, I want line, ring and plane string COs built per the book, so that order, time and position become distance | built: Corobs.Strings.StringCo (13cf299) |
| COR-T75 | 2026-11-30 | feature | closed | As a caller, I want cardinal, ordinal, continuous (wrapping) and planar converters with a midpoint for missing values, so that any fact maps to a point | built: Corobs.Converters (13cf299, f7205da) |
| COR-T76 | 2026-11-30 | feature | closed | Patterns, rules, cues and the bench that measures them | built: Corobs.Mining, Corobs.Bench |
| COR-T77 | 2026-11-30 | feature | closed | As a caller, I want PatternMiner to find groups far tighter than chance per ply, so that unwritten truths surface | built: Corobs.Mining.PatternMiner (13cf299, efc4fce) |
| COR-T78 | 2026-11-30 | feature | closed | As a caller, I want RuleMiner to propose s.p >: t.q with support and Cue to rank members that miss a confirmed rule, so that a human reviews the best contradictions first | built: Corobs.Mining.RuleMiner, Cue (13cf299) |
| COR-T79 | 2026-11-30 | feature | closed | As a caller, I want hold-out recall, reach and cascade yield over ids, so that I can compare this method with any other on the same ground truth | built: Corobs.Bench (13cf299, efc4fce) |
| COR-T80 | 2026-11-30 | feature | closed | The laws that keep the core pristine, proven bug fixes and documented members | built: AGENTS.md, docs/BUGS.md |
| COR-T81 | 2026-11-30 | feature | closed | Nine ports that reproduce the C# reference bit for bit, each with invariant, purity and conformance tests | built: COR-T9..T19 port commits |
| COR-T82 | 2026-11-30 | feature | closed | Multi-language layout, build.ps1 profiles and conformance/vectors.json every port must reproduce | built: 5d2862c (COR-T9) |
| COR-T83 | 2026-11-30 | feature | closed | Python, C++, Java, Rust, TypeScript, Go, Swift, Julia and Kotlin ports | built: ddca174, c791bd7, b38fa44, 30c2f4b, 62b0b55, 272008f, e5dfd43, 62d51a2, 70b1b0b |
| COR-T84 | 2026-12-03 | chore | closed | Commit the regenerated docs/USER_STORIES.md before the workspace reset (MAT-T541) | 028514d |
| COR-T85 | 2026-12-03 | chore | open | Where a non-epic ticket filed without a parent is seated and flagged, so none enters the plan unseated; move its children to where they really belong | — |
| COR-T86 | 2026-12-03 | chore | closed | Where a non-epic ticket filed without a parent is seated and flagged, so none enters the plan unseated; move its children to where they really belong | children done |
