# Design

## Context

See `proposal.md` - Why. The current `MatchRow` (`7metros-presentation/.../MainScreen.kt`) renders a `Box` with each crest pinned to a corner and a single `Text` line: `"${home.mediumName} $scoreText ${away.mediumName} ($statusText)"`, where `statusText` is built by one `when` block (`shortLabel()` + minute or kickoff, see current `MatchRow`/`MatchStatus.shortLabel()`). All the data this redesign needs - `score`, `status`, `minute`, `kickoff` - already exists on the domain `Match`/`Team` (`7metros-domain/.../Match.kt`); this is a presentation-only change.

The project has no string-resource setup anywhere in `7metros-presentation` (no `res/` directory at all) and no instrumented-test scaffolding beyond the unused generated `7metros/src/androidTest/.../ExampleInstrumentedTest.kt` - `./gradlew connectedCheck` already runs in CI (`.github/workflows/instrumented-tests.yml`) against every module, so tests added to `7metros-presentation`'s own `androidTest` source set run there with no workflow changes.

A static visual prototype of the new layout (a phone-frame mockup covering all 8 match-info states) was built and iterated on with the user before this design was finalized: <https://claude.ai/artifact/9Z9Zg4NiKP6m9Dynv2KYrL>. Two of the Decisions below - the two-line not-yet-played layout and the live-state color/dot - came directly out of that review; everything else in this design predates it.

## Goals / Non-Goals

**Goals:**
- Restructure `MatchRow` into a three-part layout - home team, a fixed-width central match-info column, away team - so info is always between the team names and every row aligns the same way regardless of content length.
- Make the match-info column's text state-driven per the `scores` delta: not-yet-played (date-or-"Hoy" / time, two lines), live-with-minute, extra-time (minute marked "ET"), half-time ("Descanso"), penalty shootout ("Penaltis"), live-with-no-minute (score only), finished (score only).
- Give team names, the score, and status/minute text distinct `TextStyle`s, with tabular (fixed-width) digits on the score so differing digit counts don't shift the center column.
- Render any live state's score and status/minute text in a color that flags it as in-progress, with a small dot preceding the status/minute line.
- Move every string this screen shows into Android string resources in `7metros-presentation`, so the screen is structurally ready for translation.
- Set up Compose instrumented-test scaffolding in `7metros-presentation` and cover the new layout/state logic there.

**Non-Goals:**
- The Clasificación tab and any other screen - untouched.
- Any new app-wide color/theme rework - only the new text styles this change introduces; the rest of `MaterialTheme.colorScheme` is unchanged.
- Shipping an actual second-language translation (e.g. `values-en`) - this change only adds the resource-based infrastructure (a single default `values/strings.xml`, in Spanish, matching every string's current text) so a translation can be added later with no code change. "Translatable" in the `scores` delta means structurally ready for translation, not multilingual right now.
- Any timezone conversion for "is this match today" - `kickoff` is already a timezone-naive `LocalDateTime` in the source's own local wall-clock time (see `AsobalResultsParser.parseKickoff`), and the rest of the app does no timezone handling; "today" compares `kickoff.toLocalDate()` against `LocalDate.now()` in the device's default zone, the same no-conversion approach already in use.
- Changing CI workflows - `connectedCheck` already covers every module's `androidTest`.
- An animated or pulsing "live" indicator - the dot introduced for live states is static, matching the prototype; motion is not part of this change.

## Decisions

**Layout: a `Row` of three fixed roles - home side, a fixed-width center column, away side - not one `Text` with a trailing label.**
Each side is `Modifier.weight(1f)`, holding that team's crest and name; home renders crest-then-name (name nearest the center, end-aligned), away renders name-then-crest (name nearest the center, start-aligned), so both names face the center column symmetrically. The center column gets a fixed width (not `weight`), so its content - one or two lines - never shifts horizontally between rows regardless of how long a team name or how wide a score is. This directly satisfies "match info always between the team names" and "everything correctly aligned" without per-row special-casing.

**Match-info text: one `@Composable` `when` over `Match`, branching on `status`/`minute`/`kickoff`/`score` - not a pre-computed sealed class.**
Every branch needs a localized string (`"Hoy"`, `"Descanso"`, `"Penaltis"`, the "ET" marker) via `stringResource()`, which requires composable/Android-resource context. Splitting the branch selection into a plain, separately unit-testable function would only move where the decision happens, not remove the need for Android resources at render time - and CLAUDE.md's testing strategy puts all presentation-layer testing (not just rendering) in instrumented tests, not JVM unit tests, so there's no testing benefit to the split either. The `when` covers, in order: not-yet-played (date-or-"Hoy" / time, two lines if `kickoff.toLocalDate() == LocalDate.now()`), half-time, penalty shootout, has a minute (prefixed "ET" if `status == EXTRA_TIME`), finished, else (live, no minute) - each producing the one- or two-line content the `scores` delta's scenarios describe.

**Not-yet-played info is always two stacked lines - date-or-"Hoy" on top, time below - not one combined string.**
The proposal's original phrasing ("Hoy 20:00" as one string) read fine as a sentence but didn't match how the rest of the center column works: every live state already splits the score (top, emphasized) from its status/minute (bottom, de-emphasized) onto two lines. The prototype review showed a combined "Hoy 20:00" line reads as one awkward phrase instead of two distinct facts ("it's today" and "it kicks off at this time"); splitting it - "Hoy" on top, "20:00" below, same two-line shape as a live state's score/status - reads as a date, consistent with every other state's two-line rhythm. The non-today case is split the same way (date on top, time below) for the same consistency, even though it fit on one line - this doesn't change its content, only how it wraps.

**Live-state color reuses Material3's semantic `error` role (`MaterialTheme.colorScheme.error`), not a new hardcoded color.**
`_7metrosTheme` (`theme/Theme.kt`) already defines separate light and dark `ColorScheme`s, each generated by `lightColorScheme()`/`darkColorScheme()` from only `primary`/`secondary`/`tertiary` - every other role, `error` included, comes from Material3's baseline algorithm, which picks a role-appropriate, contrast-checked color for each theme. Binding the live-state color to `colorScheme.error` gets a correct-for-the-theme "attention" red in both light and dark mode for free, rather than a fixed hex that would need separate tuning (and separate contrast verification) for dark mode. The prototype used a fixed hex (`#C62828`) only because it's a static, light-mode-only web mockup with no access to the app's actual `ColorScheme`; the real implementation binds to `colorScheme.error` instead. A small (~6dp) filled circle in the same color precedes the status/minute line wherever one is shown (first half, second half, extra time, half-time, penalty shootout); the live-with-no-minute state has no second line, so it gets the color on its score only, with no dot. Finished and not-yet-played matches are unaffected - they keep today's neutral `onSurface`/muted text color, so the error color reads unambiguously as "this one's live" rather than just "this one's different."

**Score uses tabular (lining) figures: `TextStyle(fontFeatureSettings = "tnum")`.**
Without it, proportional digits (e.g. "1" narrower than "0") can shift the center column's effective width match-to-match even though the column itself has a fixed width, since the *text within it* still varies in rendered width. Tabular figures give every digit the same advance width, so "9 - 10" and "22 - 20" occupy a visually consistent column. Supported by Roboto (the default face on effectively every device at this project's `minSdk 28`); a device with a different default system font lacking the feature degrades to proportional digits, same as today - not worse.

**Three new named `TextStyle`s, not new Material3 `Typography` slots.**
`Typography`'s fixed roles (`titleMedium`, `bodyLarge`, etc.) are already used elsewhere on this screen (e.g. the jornada header) for unrelated purposes; redefining one of those slots to fit the match row would change those other uses too. Instead, `theme/Type.kt` gains three purpose-named `val`s - `teamNameText`, `matchScoreText` (bold, tabular figures, larger), `matchStatusText` (smaller, `onSurfaceVariant`) - built from `FontFamily.Default` (no new font dependency; none of this needs a custom typeface, only weight/size/feature differences per role).

**Strings live in `7metros-presentation/src/main/res/values/strings.xml`, a new file - not `7metros`'s existing one.**
`7metros`'s `strings.xml` only holds `app_name`, unrelated to this screen; every string this change touches belongs to composables that already live in `7metros-presentation`. Creating the module's first `res/` directory keeps the string resources next to the module that owns them, consistent with the project's per-module-responsibility convention.

**Instrumented tests live in `7metros-presentation`'s own new `androidTest` source set, testing `MatchRow`/`ScoresContent` directly - not in `7metros`'s `androidTest`.**
`7metros-presentation` is an Android library module and can have its own `androidTest`; testing the composables directly with fixture `Match`/`JornadaMatches` values (no ViewModel, no DI, no network) is simpler and more isolated than driving them through the full app. `7metros-presentation` needs its own `testInstrumentationRunner` (`androidx.test.runner.AndroidJUnitRunner`, same one `7metros` already uses) and the same `androidx.test`/Compose-test dependencies `7metros` already declares (`espresso-core`, `androidx.junit`, `compose-ui-test-junit4`, debug-only `compose-ui-test-manifest`) - `7metros`'s existing `androidTest` setup is unaffected and stays available for whole-app instrumented tests later.

## Risks / Trade-offs

- **Instrumented tests verify match-info *text* per state, not visual alignment/spacing/font/color correctness** - Compose UI tests assert on semantics (text, nodes), not rendered pixels → Mitigation: same as the previous change's crest work, the visual result (row spacing, alignment, font choices, the live-state color and dot) is confirmed by manual review on a real device; the `scores` delta's new scenarios give one instrumented test per state so the *content* shown in each state is still automatically verified.
- **Tabular-figure support isn't guaranteed on every device's default font** → Mitigation: accepted (see Decisions); degrades to today's proportional-digit behavior, not a regression.
- **Full-screen string-resource migration touches every composable in `MainScreen.kt`, not just `MatchRow`** → Mitigation: mechanical, behavior-preserving (`values/strings.xml`'s default text matches today's literals exactly); no logic changes ride along with it.
- **This is the first `androidTest` source set with real tests in the project** - any gap in the Gradle wiring (missing `testInstrumentationRunner`, a dependency only declared for `7metros` and not `7metros-presentation`) surfaces only when `connectedCheck` actually runs the new tests → Mitigation: mirror `7metros`'s already-working `androidTest` configuration exactly, dependency-for-dependency, rather than inventing new wiring.

## Migration Plan

Purely additive/refactoring: new layout and text styles replace the existing `MatchRow`, string literals move into resources with matching default text, and a new `androidTest` source set is added to `7metros-presentation`. No data model, API, or stored-state changes. Rollback is reverting the change; no feature flag is needed since there's no server-side or data dependency to sequence against.
