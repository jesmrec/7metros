# Design

## Context

See proposal.md - Why. The relevant constraint here: the module graph and
plugin choice (CLAUDE.md's Architecture/Modules section) already prevent
cross-module leakage for free. What's missing is a check for intra-module
layering — rules that hold *within* a module's own source, which Gradle's
dependency graph can't see. See specs/architecture-conformance/spec.md for
the exact requirements this design implements.

## Goals / Non-Goals

**Goals:**
- Run the architecture-conformance checks as ordinary JUnit4 tests, so they
  need no new CI workflow and reuse `./gradlew test` /
  `.github/workflows/unit-tests.yml`.
- Keep the new module dependency-free with respect to the other six modules.
- Make a failing check point at the offending file/import, the way detekt
  findings already do, so fixing a violation doesn't require reading the
  Konsist test itself.

**Non-Goals:**
- Re-checking what the module graph and plugin choice already guarantee
  (e.g. "domain has no Android imports" — that's a compile failure already).
- Type-resolution-based checks (e.g. "class X implements interface Y from
  another module"). The initial rule set is import/package-based only, which
  Konsist can check without classpath resolution; broader checks are future
  work if a concrete need arises.
- Enforcing anything not already in CLAUDE.md or the new spec delta.

## Decisions

### Tool: Konsist
Konsist is a Kotlin-native architecture-test library (ArchUnit-style, but
built for Kotlin's PSI rather than JVM bytecode), so it can express rules
like "imports" and "resides in package" directly, and plugs into any test
runner (JUnit4/5, Kotest) rather than requiring its own. Chosen over:
- **Hand-written Gradle task** walking `project.configurations` — cheaper to
  add but can only see module-level dependency declarations, not
  import-level usage inside a module (can't express "Composable must not
  import X" at all).
- **ArchUnit** — JVM-bytecode-based; works but its rule DSL targets Java
  conventions less naturally for Kotlin-specific shapes (top-level
  functions, `@Composable`, extension functions).

### Module shape: dedicated `7metros-architecture-test`, no module dependencies
Per Konsist's docs, `Konsist.scopeFromModule`/`scopeFromModules`/
`scopeFromProduction` (given a Gradle module name, e.g. `"7metros-domain"` —
no leading `:`, despite Konsist's own docs suggesting otherwise; confirmed
empirically against this project's flat module layout) scan that module's
`src` directory on disk directly — they don't need the calling module to
declare a `project(...)` dependency on what they scan. So
`7metros-architecture-test` only needs:
- `kotlin.jvm` plugin (matches every other non-Android module's convention)
- `testImplementation` on Konsist and JUnit4 (JUnit4 to match the rest of
  the project rather than introducing JUnit5 for this one module)

This keeps the new module a leaf with no production dependencies at all,
and avoids pulling every module's full compile classpath into one test
module just to read source text.

### Test framework: JUnit4
The rest of the project uses JUnit4 (`libs.junit`, version 4.13.2). Konsist
tests are plain functions annotated `@Test` with Konsist assertions inside
— no architecture-specific test runner is required, so there's no reason to
introduce JUnit5 for one module.

### Rule implementation approach
Each requirement in specs/architecture-conformance/spec.md becomes one
Konsist test function, checking imports (`.imports`) or package declarations
(`.resideInPackage(...)` / `.packagee`) rather than resolved types — this
keeps every check purely syntactic and avoids the classpath-resolution
pitfalls Konsist's own docs flag for cross-module type checks.

The "ViewModel-only domain access in presentation" check scopes to
production code only (`Konsist.scopeFromProduction(module, "main")`), not
the module's test sources. Running it against the full module (the other
three checks' default) flagged `ScoresViewModelTest` as a violation purely
because it constructs domain fixtures (`Match`, `Score`, ...) to drive the
`ScoresViewModel` under test — a legitimate pattern, not a layering leak.
The rule is about production code's structure, so test fixtures are out of
scope for it. The other three checks keep full-module scope (including
tests) since no equivalent false positive has shown up for them; narrow
them the same way only if one does.

### CI wiring: none new
Because the tests are plain JUnit4 tests in a module registered in
`settings.gradle.kts`, `./gradlew test` already runs them, and
`.github/workflows/unit-tests.yml` already runs `./gradlew test` on every
push. The root `subprojects {}` detekt block also picks up the new module
automatically. No new workflow file is needed.

## Risks / Trade-offs

- **Konsist version drift** → pin the version in `gradle/libs.versions.toml`
  like every other dependency; bump deliberately, not via a floating range.
  Pinned to `0.17.3`, not the latest `0.18.x` — `0.18.0`+ raises Konsist's
  required JVM target from 11 to 17, which conflicts with this module's
  (and the rest of the project's) Java 11 source/target compatibility. Same
  kind of trap as the Coil `3.5.0`+ pin already documented in CLAUDE.md.
  `0.18.0` also shipped a crash needing a same-week `0.18.1` hotfix, and the
  project is only now cutting `1.0.0-alpha` builds — reinforces bumping
  deliberately rather than automatically.
- **False negative if a scraping-library type is referenced fully
  qualified, with no import statement at all** (e.g. `org.jsoup.Jsoup`
  used inline) — the check reads each import's fully-qualified name, so an
  *aliased* import (`import org.jsoup.Jsoup as Doc`) is still caught; only
  an import statement's total absence evades it → acceptable for the
  initial rule set; Kotlin style in this codebase already favors imports,
  and tightening the check (e.g. also scanning fully-qualified references)
  is easy to add later if it's ever seen in review.
- **New module adds a small amount of build time** → mitigated by it having
  zero production dependencies and no Android/Compose classpath, so it's
  cheap to compile and run.
- **Running the initial rule set against the current codebase may surface
  pre-existing violations** → if so, fixing them is in scope for this
  change's tasks (see tasks.md), not deferred.

## Migration Plan

No runtime migration — this is additive tooling. Roll-out is: add the
module and dependency, write the tests, run them locally, fix any violation
they surface, then rely on existing CI to enforce going forward. No
rollback concern beyond removing the module if it proves too noisy, which
would be a separate follow-up decision, not part of this change.
