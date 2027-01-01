# Proposal

## Why

7metros's layered architecture (CLAUDE.md) relies on documented conventions —
module dependency direction, which modules may use the Android plugin, which
module may import `Jsoup`/`OkHttp`, where business logic must live within
`7metros-presentation` — that are currently enforced only by code review.
Cross-module leakage (e.g. UI code appearing in `7metros-domain`) is already
blocked for free by the Gradle module graph and plugin choice, but
intra-module layering violations (e.g. business logic sitting in a
`@Composable` instead of a `ViewModel`, or raw `Jsoup`/`OkHttp` usage leaking
outside `7metros-datasource`/`7metros-network`) compile and pass today with no
automated signal. As the project grows incrementally, this gap is more likely
to be missed in review. An automated architecture-conformance check closes it
and fails CI the same way detekt already does.

## What Changes

- Add a new `7metros-architecture-test` Gradle module (`kotlin.jvm` plugin)
  containing Konsist-based architecture tests. Konsist's `scopeFromModule`/
  `scopeFromModules`/`scopeFromProduction` scan Kotlin source files directly
  from each named module's `src` directory on disk, so this module needs
  only the Konsist test dependency itself — no `project(...)` dependency on
  the other six modules.
- Add Konsist's version/library coordinates to `gradle/libs.versions.toml`.
- Register the new module in `settings.gradle.kts`.
- Write an initial architecture-conformance rule set as plain JUnit4 tests
  (matching the project's existing test framework):
  - Only `*ViewModel` classes in `7metros-presentation` may import domain
    use-case types; `@Composable` functions must not.
  - `org.jsoup.*` imports are confined to `7metros-datasource`.
  - `okhttp3.*` imports are confined to `7metros-network`.
  - Each module's classes live under its expected
    `com.example.a7metros.<layer>` package root.
- No new CI workflow file: the tests are plain JUnit tests picked up by the
  existing `./gradlew test` step (`.github/workflows/unit-tests.yml`), and
  detekt already applies to the new module via the root `subprojects {}`
  block.
- Document the new module in `CLAUDE.md`'s module table and add a short
  "Architecture tests" note describing what it enforces and how it differs
  from the plugin/dependency-graph guarantees.

## Capabilities

### New Capabilities
- `architecture-conformance`: automated, CI-enforced checks that code stays
  within the layered-architecture rules that aren't already guaranteed by the
  module dependency graph and plugin choice (import/package placement rules
  within a module, e.g. ViewModel-vs-Composable logic placement and
  scraping-library confinement).

### Modified Capabilities
_None — no existing capability's requirements change; this adds a new
conformance capability alongside them._

## Impact

- **New module**: `7metros-architecture-test` (test-only, no production
  code, no dependency on the other modules — Konsist resolves their source
  from disk), added to `settings.gradle.kts`.
- **Build files**: `gradle/libs.versions.toml` (Konsist coordinates),
  `7metros-architecture-test/build.gradle.kts` (new).
- **CI**: no new workflow; `unit-tests.yml` now also runs the architecture
  tests as part of `./gradlew test`; `detekt.yml` now also lints the new
  module.
- **Docs**: `CLAUDE.md` module table and a new "Architecture tests" section.
- **Production code touched**: the initial rule set did surface one
  existing violation — `7metros-presentation`'s `MatchRow.kt` imported
  `domain.Match`/`domain.MatchStatus` directly from its `@Composable`
  functions. Fixed by adding a presentation-layer `MatchUiModel`/
  `MatchUiStatus` (new file `MatchUiModel.kt`), mapped from domain types in
  `ScoresViewModel`, and re-typing `MatchRow.kt` to use it instead —
  scoped to `7metros-presentation`; no other module's production code
  changed. Its `androidTest` fixtures (`MatchRowTest.kt`,
  `ScoresContentTest.kt`) were updated to construct `MatchUiModel` directly
  instead of domain types.
