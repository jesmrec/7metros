# Tasks

## 1. Instrumented-test scaffolding

- [x] 1.1 Add `testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"` to `7metros-presentation`'s `android {}` block, and the `androidx.test`/Compose-test dependencies `7metros` already declares (`androidx.espresso.core`, `androidx.junit`, `androidx.compose.ui.test.junit4`, debug-only `androidx.compose.ui.test.manifest`) to its `build.gradle.kts`; verify `./gradlew :7metros-presentation:assembleDebugAndroidTest` succeeds.
- [x] 1.2 Create `7metros-presentation/src/androidTest/.../MatchRowTest.kt` with a `createComposeRule()` and one smoke test rendering a finished-match fixture and asserting its score text is shown, to confirm the harness works end to end; verify `./gradlew :7metros-presentation:connectedDebugAndroidTest` passes it on a connected device or emulator.

## 2. Translatable string resources

- [x] 2.1 Create `7metros-presentation/src/main/res/values/strings.xml` and give every current literal in `MainScreen.kt` (app bar title, drawer title, both bottom-nav tab labels, all content descriptions, the "Jornada N" header text, loading/empty/error text) a resource entry, with default text matching today's literal exactly; verify the file is valid resource XML (`./gradlew :7metros-presentation:assembleDebug`).
- [x] 2.2 Replace those literals in `MainScreen.kt` with `stringResource(R.string.<name>)` (or `stringResource` passed into `contentDescription`/`Text` as appropriate) - leaving the `DateTimeFormatter` pattern string and other non-screen-text code untouched; verify `./gradlew :7metros-presentation:compileDebugKotlin` succeeds and a manual run of the app shows identical text to before this task.
- [x] 2.3 Add the new match-info label resources to `strings.xml`: `match_info_today` ("Hoy"), `match_info_half_time` ("Descanso"), `match_info_penalties` ("Penaltis"), `match_info_extra_time_marker` ("ET"); verify they parse correctly (`./gradlew :7metros-presentation:assembleDebug`) - they're wired up in task 4.2.

## 3. Match-row text styles

- [x] 3.1 Add `teamNameText`, `matchScoreText` (bold weight, larger size, `fontFeatureSettings = "tnum"` for tabular digits), and `matchStatusText` (smaller size) `TextStyle` vals to `theme/Type.kt` per design.md's Decisions, leaving color unset there (applied at the call site via `MaterialTheme.colorScheme`, since `Type.kt` isn't a composable context); verify a Compose preview of `matchScoreText` with two scores of different digit counts (e.g. "9 - 10" and "22 - 20") renders both at the same text width.

## 4. MatchRow layout and state-driven match info

- [x] 4.1 Restructure `MatchRow` into a `Row` of a `Modifier.weight(1f)` home side (crest then name, name end-aligned toward the center), a fixed-width center `Column`, and a `Modifier.weight(1f)` away side (name then crest, name start-aligned toward the center), per design.md's Decisions; verify by rendering both a match whose teams have a `logoUrl` and one whose team has `logoUrl = null` (the two cases `add-team-logos` covers) through the instrumented harness from task 1.2, confirming both still render without a broken-image placeholder.
- [x] 4.2 Implement the center column's match-info `when` block per design.md's Decisions and the `scores` delta's scenarios: not-yet-played (date-or-"Hoy" on one line, time on the line below, "Hoy" used when `kickoff.toLocalDate() == LocalDate.now()`), half-time ("Descanso"), penalty shootout ("Penaltis"), has a minute (prefixed "ET" when `status == EXTRA_TIME`), finished (score only), live with no minute (score only) - using the resources from task 2.3; add one instrumented test per scenario (8 total) in `MatchRowTest.kt` asserting the exact match-info text shown for a fixture `Match` in that state; verify `./gradlew :7metros-presentation:connectedDebugAndroidTest` passes all 8.
- [x] 4.3 Apply `teamNameText` to each team's name, `matchScoreText` to the score, and `matchStatusText` to the status/minute/kickoff line(s), per design.md's Decisions; verify manually on a real device that scores with different digit counts keep the center column visually aligned across consecutive rows.
- [x] 4.4 For any live state (first half, second half, extra time, half-time, penalty shootout, or live with no minute), render the score and status/minute text in `MaterialTheme.colorScheme.error` instead of the neutral color, and add a small (~6dp) filled circle in the same color immediately before the status/minute line wherever one is shown; leave finished and not-yet-played rows in their existing neutral color with no dot; verify manually on a real device, in both light and dark theme, that every live state shows the color and (where it has a second line) the dot, and that finished/not-yet-played rows show neither.
- [x] 4.5 Increase the vertical spacing between consecutive match rows (e.g. row padding or a subtle divider) so matches read as visibly separated, addressing the proposal's "more separation between games"; verify manually on a real device with a jornada of several matches.
- [x] 4.6 Revise the live dot from task 4.4: first half and second half now render two small circles side by side instead of one, with the circle for the active half filled and the other at reduced opacity, so the same-looking minute in both halves no longer reads as identical info; half-time now renders no dot at all (the game is paused, not running) instead of the single dot it had before. Extra time and penalty shootout keep the single dot unchanged. Added instrumented tests asserting a content-description semantic ("Primera parte"/"Segunda parte") on the two-dot indicator for first/second half, and asserting that content description is absent at half-time; verify `./gradlew :7metros-presentation:connectedDebugAndroidTest` passes.

## 5. Documentation

- [x] 5.1 Update `CLAUDE.md` to note that `7metros-presentation` now owns its own `androidTest` source set (instrumented tests for the presentation layer no longer need to go through `7metros`) and its own `res/values/strings.xml` for screen text, following the existing per-module documentation style.

## Workflow follow-up

- Archive the change once implementation, the 8 instrumented scenario tests, and manual on-device verification of layout/alignment/spacing are all complete.
