# Proposal

## Why

Match rows currently show only text team names, which is slower to scan than a crest and makes a club's identity harder to recognize at a glance. A team's logo is part of its info in the same way its full and medium names are, and asobal.es (the project's current data source) turns out to already expose one stable, fetchable crest image per club through markup the scraper already visits — so this is implementable now, not blocked on further research.

## What Changes

- `AsobalResultsParser` extracts each club's crest URL from the same club-menu markup it already scrapes for full names, resolving it against the page's `<base>` tag into an absolute URL.
- `AsobalTeam` and the domain `Team` model each gain a nullable `logoUrl: String?`, carried through `AsobalScoresRepository`'s existing mapping.
- `7metros-presentation` adds Coil (with Coil's SVG decoder) as a new dependency, declared in `gradle/libs.versions.toml`, so Compose can load and render a remote SVG crest via `AsyncImage`. Coil handles the fetch plus its own memory/disk caching — no new caching layer or module is introduced for this.
- `MatchRow` (the resultados view) renders each team's crest next to its medium name.
- When a team's `logoUrl` is null (e.g. a future data source that cannot provide one), the row still renders using only the medium name — never a broken-image placeholder.

Out of scope for this change: isquad.es/RFEBM sources (no `IsquadDataSource` exists yet, and its crest markup, if any, is unconfirmed); any "reduced"/short name field on `Team`; showing logos anywhere other than the resultados match row (e.g. a future clasificación view is a separate change).

## Capabilities

### New Capabilities
- `team-logos`: fetching the team crest that's part of a team's info — alongside its existing full and medium names — and exposing it for display, starting with Liga Asobal's per-club SVG crests.

### Modified Capabilities
- `scores`: the "Current scores display when the app opens" requirement's "Matches are available" scenario is extended — each match's display now also includes each team's logo when the team has one.

## Impact

- `7metros-domain`: `Team` gains `logoUrl: String?`.
- `7metros-datasource`: `AsobalTeam` gains `logoUrl: String?`; `AsobalResultsParser` extracts and resolves the crest URL from the already-scraped club-menu markup.
- `7metros-data`: `AsobalScoresRepository`'s `AsobalTeam.toDomain()` mapping carries `logoUrl` through unchanged in shape.
- `7metros-presentation`: new Coil + Coil-SVG dependencies (declared via the Gradle version catalog); `MatchRow` renders each team's crest.
- `7metros-network`: unaffected — Coil fetches and caches crest images itself rather than going through `OkHttpNetworkClient`.
- No breaking changes: `logoUrl` is additive and nullable on both the datasource- and domain-level team models.
