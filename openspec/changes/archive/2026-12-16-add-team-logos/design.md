# Design

## Context

See `proposal.md` - Why. Confirmed live against asobal.es (raw HTML, not just a rendered/markdown view): the results page (`/liga/resultados/<n>/`) and the standings page (`/liga/clasificacion/`) both declare `<base href="https://asobal.es/" />`, and the same club-menu markup `AsobalResultsParser.parseClubNames` already visits for each team's full name (`div.clubs a > img.imgclubmenu`) carries a page-relative `src` pointing to that club's crest, e.g. `src="imagenes/jornada/club1.svg"` for Barça. Resolved against the base tag, that becomes `https://asobal.es/imagenes/jornada/club1.svg` — verified to return HTTP 200 with `content-type: image/svg+xml`. All 16 current Liga Asobal clubs have exactly one such SVG, keyed by a numeric image id unrelated to the 3-letter club code already used elsewhere (e.g. `BAR` → `club1.svg`, `BID` → `club8.svg`). No second request is needed to discover crest URLs — they come from the same page fetch the parser already does.

isquad.es was not confirmed to expose any equivalent markup (out of scope here — see proposal.md).

## Goals / Non-Goals

**Goals:**
- Carry a team's crest URL from the existing Asobal scrape through to the domain `Team` model with no new network round-trip.
- Render that crest in the resultados match row for Compose, without hand-writing SVG parsing.
- Degrade gracefully, per-team, when a crest is unavailable — never fail a whole fetch or a whole row over a missing image.

**Non-Goals:**
- isquad.es crests, a "reduced" name field, or showing crests anywhere other than the resultados match row (all explicitly out of scope per proposal.md).
- A placeholder/fallback icon for a crest URL that 404s or fails to decode at render time — Coil's default behavior (render nothing) is accepted for this slice.
- Any bespoke on-device crest cache or cache-management code — Coil's own memory/disk cache is relied on as-is, with no tuning.
- Binding Coil's `ImageLoader` through Koin — see Decisions below for why this stays outside the DI graph for now.
- Setting up a Compose/Espresso instrumented UI testing framework — deferred to a separate future change (see Risks). This change's own presentation-layer code (crest rendering in `MatchRow`) ships without an automated UI test for this slice.

## Decisions

**Crest URL resolution: `Element.absUrl("src")`, not manual string concatenation.**
Jsoup updates a parsed `Document`'s base URI when it encounters a `<base>` tag, and `Element.absUrl(key)` resolves an attribute against that base URI automatically. `parseClubNames` already holds the exact `<img>` element it reads `title` from for the full name; reading `img.absUrl("src")` off that same element needs no extra selector and no hand-written URL-joining logic (which would otherwise have to special-case the `<base href="https://asobal.es/">` the page declares, separately from the page's own request URL). Alternative considered: resolving against the request URL (e.g. `https://www.asobal.es/liga/resultados/9/` + relative path) — rejected because it ignores the `<base>` tag and would have produced the wrong, non-existent URL (`.../liga/resultados/9/imagenes/...`) during the live check in this change's proposal step.

**A missing crest degrades to `logoUrl = null` for that team, not a parse failure.**
If `img.absUrl("src")` is blank (e.g. a future markup change drops the `src` attribute for one club), `AsobalTeam.logoUrl` is `null` rather than `parseAsobalMatches` throwing. This matches the `team-logos` spec's "usable without a crest" requirement and keeps a crest regression from taking down score display entirely, consistent with how `mediumName` already falls back to `fullName` rather than failing.

**Domain/datasource model shape: `logoUrl: String?` added to `Team` and `AsobalTeam`, no new type.**
A single nullable field is enough for "one crest per team" — there's no need for a value class or a richer "image reference" type yet, since every known source so far (Asobal) provides at most one fixed-size SVG, not multiple resolutions to choose between. `AsobalScoresRepository.AsobalTeam.toDomain()` carries the field through unchanged, the same as `fullName`/`mediumName` today.

**Image loading: Coil 3 with `coil-svg`'s `SvgDecoder`, configured once as the app's singleton `ImageLoader`.**
Coil's `AsyncImage` composable handles fetching, decoding, and memory/disk caching for Compose; adding `SvgDecoder.Factory()` to its `ComponentRegistry` is the only extra step needed for SVG support, done once where `App` already acts as the composition root (alongside `startKoin`), via Coil's `SingletonImageLoader.Factory`. Alternative considered: binding the `ImageLoader` through Koin and injecting it at each call site — rejected for this slice; Coil's own singleton mechanism is its documented, supported pattern for Compose, and routing it through Koin as well would add indirection with no present benefit (nothing needs more than one `ImageLoader` configuration). Revisit only if a second, differently-configured loader is ever needed.
Alternative considered for SVG support itself: hand-writing an SVG-to-`Path` renderer — rejected per this change's proposal step (Coil is a new dependency either way; writing a renderer is strictly more code for the same outcome).

**`coil-network-okhttp` is also required, alongside `coil` and `coil-svg`.**
Unlike Coil 2, Coil 3 ships with no network-fetching capability in its core artifact at all (split out for multiplatform reasons). Without an `OkHttpNetworkFetcherFactory()` registered in the same `ComponentRegistry` as the SVG decoder, every remote crest URL fails at fetch time with `IllegalStateException: Unable to create a fetcher that supports: <url>` — never reaching the SVG decoder, and silently rendering nothing per the "no placeholder" decision above, which is what made this fail quietly during manual verification (task 4.2) until Coil's debug logger was turned on temporarily to surface it. Uses Coil's own default `OkHttpClient`, not this project's `OkHttpNetworkClient` (`7metros-network`) — reusing that instance would mean exposing it outside its module/Koin graph for no present benefit, the same reasoning as keeping the `ImageLoader` itself out of Koin.

**Coil pinned to `3.4.0`, not the latest `3.7.0`.** `3.5.0` and later pull in a newer `org.jetbrains.compose.foundation` (Kotlin Multiplatform Compose, via `coil-compose-core`'s `accompanist-drawablepainter` dependency) whose `kotlin-stdlib` requirement exceeds what this project's Kotlin `2.2.10` compiler can read (confirmed empirically: `3.5.0`+ fails `7metros-presentation:compileDebugKotlin` with "compiled with an incompatible version of Kotlin"; `3.2.0` through `3.4.0` all compile cleanly). `3.4.0` is the newest version confirmed to compile. Revisit this pin together with the project's Kotlin version — bumping one without the other reopens the same incompatibility.

**`MatchRow` renders a crest only when `logoUrl` is non-null; no reserved space or placeholder when it's absent.**
Simplest layout that satisfies the `scores` spec delta's "shown with its crest when that team's info includes one" wording without inventing placeholder-icon behavior the spec doesn't ask for (see Non-Goals).

**`FINISHED` is displayed as `F`, not the full enum name.**
Manual verification on a real device (task 4.2) showed `match.status`'s full enum name (`"FINISHED"`) made the row too wide for a typical phone screen to fit the away-team crest at all — the very thing this change adds. `MatchRow.shortLabel()` maps `MatchStatus.FINISHED` to `"F"` and leaves every other status (`FIRST_HALF`, `NOT_YET_PLAYED`, etc.) as its enum name, since those weren't reported as crowding the row. This is a presentation-only display choice — the domain `MatchStatus` enum and the `scores` spec (which only requires "a finished status" be conveyed, not specific wording) are unaffected.

## Risks / Trade-offs

- **asobal.es's markup (including the `<base>` tag itself) can change without notice**, same as every other scraped structure this project depends on → Mitigation: degrades to `logoUrl = null` per team (see Decisions) rather than failing the match fetch; the existing "scraping failures are surfaced" requirement still covers a structural break severe enough to lose team names entirely.
- **Coil + coil-svg is a new runtime dependency**, adding to app size and a library surface this project didn't previously depend on → Mitigation: accepted per this change's proposal step as the standard, audited way to get SVG support in Compose; a hand-rolled alternative was considered and rejected as strictly more code for the same result.
- **No placeholder/error state for a crest that fails to load** (404, decode failure) → Mitigation: accepted for this slice (see Non-Goals); revisit if it proves visually jarring in practice.
- **Coil's singleton `ImageLoader` sits outside the Koin graph** → Mitigation: accepted now (see Decisions); isolated to one configuration point in `App`, so moving it into Koin later, if ever needed, is a localized change.
- **`MatchRow`'s crest rendering ships with no instrumented UI test** — CLAUDE.md's testing strategy calls for instrumented UI tests on the presentation layer, but this change's datasource/domain/data layers (unit-tested per tasks.md groups 2-3) are the only ones covered here; Compose UI test tooling setup is deliberately deferred to its own change → Mitigation: accepted for this change; the crest-rendering code (task 4.2) is small and manually verified, and the deferred UI test is tracked as follow-up work rather than silently dropped.
- **Coil is pinned below its latest release (`3.4.0` instead of `3.7.0`)** solely because this project's Kotlin version (`2.2.10`) can't compile against what `3.5.0`+ pulls in (see Decisions) → Mitigation: `3.4.0` was confirmed, empirically, to compile cleanly and resolve with no conflicts; the pin is documented here so a future Kotlin upgrade knows to revisit it, rather than the reason being lost.

## Migration Plan

Purely additive: `logoUrl` is a new nullable field on two existing data classes, and Coil/coil-svg are new Gradle dependencies declared via the version catalog. No existing data, API, or stored state needs migrating, and there is no rollback concern beyond reverting the change.
