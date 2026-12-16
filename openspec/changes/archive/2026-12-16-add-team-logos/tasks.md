# Tasks

## 1. Dependencies

- [x] 1.1 Add `coil3-bom`, `coil3-compose`, and `coil3-svg` entries to `gradle/libs.versions.toml`, declared in `7metros-presentation`'s `build.gradle.kts`, and verify `./gradlew :7metros-presentation:dependencies` resolves them with no conflicts. Pinned to `3.4.0`, not the latest `3.7.0` — `3.5.0`+ requires a Kotlin stdlib newer than this project's `2.2.10` can compile against (see design.md's Decisions/Risks); verified via `./gradlew check`, not just dependency resolution.

## 2. Datasource: crest URL extraction (unit tests)

- [x] 2.1 Add `logoUrl: String?` to `AsobalTeam` (`7metros-datasource/.../asobal/AsobalMatch.kt`).
- [x] 2.2 In `AsobalResultsParser.parseClubNames`, read `img.absUrl("src")` off the same `<img>` element already used for `title`/full name, passing it into the built `AsobalTeam`; treat a blank result as `null` rather than an empty string.
- [x] 2.3 Update `AsobalResultsParserTest`'s fixture HTML to include a `<base href="...">` tag and a relative `src` on the club-menu `<img>`, and assert the parsed `AsobalTeam.logoUrl` resolves to the expected absolute URL for at least one club.
- [x] 2.4 Add a parser test case for a club-menu entry whose `<img>` has no `src` attribute, asserting `logoUrl` is `null` and the team's `fullName`/`mediumName` are still parsed normally (verifies `AsobalDataSourceTest`/`AsobalResultsParserTest` pass with `./gradlew :7metros-datasource:test`).

## 3. Domain and data mapping (unit tests)

- [x] 3.1 Add `logoUrl: String?` to the domain `Team` (`7metros-domain/.../Match.kt`).
- [x] 3.2 Update `AsobalScoresRepository`'s `AsobalTeam.toDomain()` mapping to carry `logoUrl` through unchanged.
- [x] 3.3 Update `AsobalScoresRepositoryTest`'s fixtures and expectations to include `logoUrl` (both a present and a `null` case) and verify `./gradlew :7metros-data:test` passes.

## 4. Presentation: Coil setup and crest rendering

- [x] 4.1 Configure Coil's singleton `ImageLoader` in `App.onCreate()` (implementing `SingletonImageLoader.Factory` or calling its setter) with `SvgDecoder.Factory()` added to the component registry, verified by a unit test in `7metros`'s test source set that the configured `ImageLoader`'s components include the SVG decoder. Also requires `coil-network-okhttp` (and `OkHttpNetworkFetcherFactory()` in the same registry) — Coil 3 has no network-fetching capability in its core artifact at all, unlike Coil 2; without it every remote crest URL fails silently at fetch time, never reaching the SVG decoder (see design.md's Decisions/Risks). Found only by running the app with Coil's debug logger temporarily enabled, not by code review or unit tests.
- [x] 4.2 Update `MatchRow` (`7metros-presentation/.../MainScreen.kt`) to render each team's crest via `AsyncImage(model = team.logoUrl, ...)` next to its medium name when `logoUrl` is non-null, with no image slot reserved when it's `null`. Verified manually by running the app on a real connected device: crests render next to team names in the resultados view for the live current jornada.
- [x] 4.3 Shorten the `FINISHED` status label to `F` in `MatchRow`'s status text (`MatchStatus.shortLabel()`) — the full word "(FINISHED)" left no room for the away-team crest on a typical phone width. Other statuses are unaffected. Verified manually on a real device: all crests visible alongside "(F)" with room to spare.

## 5. Documentation

- [x] 5.1 Update `CLAUDE.md` to record the new Coil/coil-svg dependency in `7metros-presentation`'s Libraries section, following the existing per-library documentation style (what it is, why chosen, alternative considered).

## Workflow follow-up

- Set up a Compose/Espresso instrumented UI testing framework in a separate future change.
- Once that's in place, add the instrumented UI test this change deferred: a `Match` whose teams have a `logoUrl` renders a crest per team in the resultados row, and a `Match` whose team has `logoUrl = null` renders with no crest and no broken-image placeholder.
