# 7metros

Android app to show live handball scores, focused on Spanish competitions.
The goal is to show the current scores straight away, right after opening the app.

## Project status

Greenfield project. Functionality is minimal for now and will grow incrementally.
Current priorities below reflect the MVP scope, not the final feature set.

## Core idea

Scores are obtained via web scraping, pulling from the best free and open
sources available. The app is designed to support multiple data sources per
type of information (scores, standings, etc.), not tied to a single provider.

## Features

- **Scores** (main feature, MVP)
- **Standings** (main feature, MVP)
- More features may be added later (schedules, team/player info, stats...),
  but these two are the current focus.

## Architecture

- Multi-module project, following a layered architecture. Each module has a
  single responsibility (e.g. presentation + ViewModels, use cases, data
  sources, repositories, network...).
- The agent decides the exact module breakdown and layer structure as the
  project evolves — this is not fixed up front.
- Designed to be extensible: adding a new data source or feature should not
  require touching unrelated modules.

### Modules

| Module | Plugin | Depends on | Responsibility |
|---|---|---|---|
| `7metros` | android application | all modules | Entry point (`MainActivity`), manifest, app resources, DI composition root (`App`) |
| `7metros-presentation` | android library + compose | `domain` | Compose screens, theme, ViewModels, screen string resources (`res/values/strings.xml`) |
| `7metros-domain` | kotlin jvm | — | Models, use cases, repository interfaces |
| `7metros-data` | kotlin jvm | `domain`, `datasource` | Repository implementations; picks or merges sources |
| `7metros-datasource` | kotlin jvm | `network` | One scraper per provider behind a common data-source abstraction |
| `7metros-network` | kotlin jvm | — | HTTP client and raw fetching |
| `7metros-architecture-test` | kotlin jvm | — | Konsist architecture-conformance tests |

- Dependencies only point inward, with `domain` at the center and no
  dependencies of its own:
  `7metros → presentation, domain, data, datasource, network`;
  `presentation → domain`; `data → domain, datasource`; `datasource → network`.
- Naming convention: Gradle path and folder `7metros-<layer>`, flat at the
  repo root; Android namespace / Kotlin package root `com.example.a7metros.<layer>`.
  The top module keeps the bare `7metros` name and `com.example.a7metros` package.
- Plugin rule: `7metros` and `7metros-presentation` use the Android plugins
  (`com.android.application` / `com.android.library`) because they need the
  Android framework or Compose UI. `7metros-domain`, `7metros-data`,
  `7metros-datasource`, `7metros-network` and `7metros-architecture-test`
  use the plain `org.jetbrains.kotlin.jvm` plugin instead — they don't need
  Android APIs, build faster, and run their unit tests directly on the JVM.
  Switch a module
  to the Android library plugin only if it genuinely needs Android (e.g.
  on-device caching).
- Dependency injection: [Koin](https://insert-koin.io/) (classic Kotlin DSL,
  no annotation processing/KSP). Each Gradle module declares its own Koin
  module (`networkModule`, `datasourceModule`, `domainModule`, `dataModule`,
  `presentationModule`) as a top-level `val` beside the code it binds, listing
  only the bindings that module owns. `7metros`'s `App : Application()` class
  is the single composition point: it calls `startKoin` with every layer's
  module combined, the same role the project's earlier hand-built
  `CompositionRoot` played. A new module providing bindings follows this same
  one-module-per-Gradle-module convention.

### Libraries

- **HTTP client: [OkHttp](https://square.github.io/okhttp/)**, in
  `7metros-network`. Coroutine-friendly, testable against a local server
  (MockWebServer) without hitting real sites in unit tests.
- **HTML parsing: [Jsoup](https://jsoup.org/)**, in `7metros-datasource`.
  Tolerant of malformed markup (expected from scraped sites, not APIs), and
  lets a scraper force a specific charset when a source's declared encoding
  can't be trusted.
- **Dependency injection: [Koin](https://insert-koin.io/)**, via the Koin BOM
  for coherent cross-artifact versions. `koin-core` in every `kotlin.jvm`
  module that provides bindings; `koin-android` + `koin-androidx-compose` in
  `7metros-presentation` and `7metros` for ViewModel/Compose integration.
  Chosen over Dagger/Hilt for its lightweight, reflection-free DSL that needs
  no Android APIs in the lower layers, matching this project's mix of
  `kotlin.jvm` and Android-plugin modules.
- **Image loading: [Coil](https://coil-kt.github.io/coil/) 3, with
  `coil-svg`'s `SvgDecoder`**, in `7metros-presentation` (Compose's
  `AsyncImage`) and `7metros` (the singleton `ImageLoader`, configured in
  `App.onCreate()` with `SvgDecoder.Factory()` registered). Used to render
  each Asobal team's SVG crest without hand-writing an SVG-to-`Path`
  renderer. `coil-network-okhttp` is also required alongside `coil` and
  `coil-svg` — Coil 3's core artifact has no network-fetching capability of
  its own, unlike Coil 2. Pinned to `3.4.0`, not the latest `3.7.0` —
  `3.5.0`+ pulls in a Kotlin Multiplatform Compose dependency that needs a
  newer `kotlin-stdlib` than this project's Kotlin `2.2.10` compiler can
  read.

### Architecture tests

- `7metros-architecture-test` (`kotlin.jvm` plugin, no module dependencies —
  it reads every other module's Kotlin source straight from disk via
  [Konsist](https://docs.konsist.lemonappdev.com/)'s `scopeFromModule`/
  `scopeFromProduction`) holds plain JUnit4 tests that check what the
  Gradle module graph and plugin choice (above) do *not* already guarantee
  for free.
- The module graph/plugin choice alone already block cross-module leakage
  at compile time (e.g. `7metros-domain` can't import Android APIs — it
  doesn't depend on them). What they can't see is *intra-module* layering:
  code that compiles fine but still violates the project's conventions
  within a single module. The Konsist tests cover that gap: only
  `*ViewModel` classes in `7metros-presentation` may import domain
  use-case/repository types (`@Composable` functions must not), and
  `org.jsoup.*`/`okhttp3.*` imports stay confined to
  `7metros-datasource`/`7metros-network` respectively.
- Run via `./gradlew test` like any other unit test — no separate CI step;
  the existing `unit-tests.yml` workflow and the root `subprojects {}`
  detekt block already cover this module like every other.

## Testing strategy

- **Presentation layer**: instrumented UI tests, verifying the UI reacts
  correctly and renders the right information for different data sets coming
  from the layers below. `7metros-presentation` owns its own `androidTest`
  source set (`testInstrumentationRunner` and the `androidx.test`/Compose-test
  dependencies configured in its own `build.gradle.kts`) — these tests no
  longer need to go through the `7metros` app module.
- **Rest of the layers** (use cases, repositories, data sources, network...):
  unit tests.
- All tests run in CI on every change.

## Static Analysis

- [detekt](https://detekt.dev/) is the project's static analyzer. It's
  applied from the root `build.gradle.kts` to every module via a
  `subprojects {}` block — a new module gets it automatically, no
  per-module setup needed.
- Shared ruleset: `config/detekt/detekt.yml` (built on detekt's defaults
  via `buildUponDefaultConfig = true`, so it only lists what diverges from
  them). Documented exceptions: `MagicNumber` excluded for
  `7metros-presentation` (Compose layout literals like `16.dp`/`0.7f`
  aren't bugs), `FunctionNaming` ignores `@Composable` functions
  (detekt's default naming rule otherwise contradicts the mandatory
  PascalCase convention for composables), and `UnusedPrivateMember`
  ignores `@Preview` functions (tooling renders them, not application
  code, so detekt can't see the call site).
- Zero-tolerance: any finding — warning or error — fails the build.
  `ignoreFailures` stays at Gradle's default (`false`), there is no
  baseline file, and `check` depends on `detekt`. `./gradlew detekt` /
  `./gradlew check` must pass with zero findings before code is accepted.
- The Gradle daemon JVM is pinned to 17 in
  `gradle/gradle-daemon-jvm.properties` — detekt's analysis engine does
  not run under newer JDKs (confirmed empirically against JDK 25). This is
  independent of the project's own Java 11 source/target compatibility and
  applies to every contributor's and CI's Gradle daemon, not just one
  machine.

## CI

- Tests (unit + instrumented) run automatically in CI.
- CI should also cover build correctness and static analysis (detekt,
  already wired locally via `./gradlew check`) as the project sets up its
  first CI pipeline.

## Conventions

- Keep each module focused on its single responsibility — don't leak logic
  across layers.
- Prefer small, incremental PRs given the greenfield/evolving nature of the
  project.
- Document new modules and their responsibility briefly as they're created,
  so the structure stays legible as it grows.
- Whenever a module boundary, naming convention, or architectural decision
  is settled (even informally), update this file in the same PR — CLAUDE.md
  must always reflect the actual current structure, not the initial plan.
