# Proposal

## Why

The resultados row currently renders as one dense line per match
(`"Barça 22 - 20 Logroño (F)"`), with crests overlapping ad hoc corners of a
`Box` and no consistent spacing between matches. Status information (kickoff
time, live minute, half-time, etc.) is squeezed into a single trailing
parenthetical that reads the same whether the match hasn't started, is live,
or is finished. The view needs a clearer layout - team identity on each side,
match info always in a central column between the team names, more visual
separation between matches - and status text that is specific to each match
state instead of one generic label.

A visual prototype of the redesigned row, covering all 8 match-info states
below, was built and reviewed before finalizing this proposal:
<https://claude.ai/artifact/9Z9Zg4NiKP6m9Dynv2KYrL>. Two decisions below
(the two-line "Hoy" layout and the live-state color/dot) came directly out
of that review.

## What Changes

- Redesign `MatchRow`'s layout: each team's crest and name sit together on
  their own side (home on the left, away on the right, mirrored so both
  "face" the center), with a fixed-width central column between them holding
  the match info. Rows gain more vertical separation from one another.
- Replace the single parenthetical status string with match info text driven
  by match state:
  - Not yet played: the kickoff date and time, shown as two stacked lines
    (date on top, time below), e.g. `"mar 16/12"` / `"20:00"`; if the
    kickoff is today, the date line is replaced with `"Hoy"`
    (translatable), e.g. `"Hoy"` / `"20:00"`.
  - Live, with a minute (first half, second half): the score, with the
    minute shown below it, e.g. `"22 - 20"` / `"35'"`.
  - Live, in extra time: same as above, but the minute is prefixed with
    `"ET"`, e.g. `"ET 35'"`.
  - Half-time: the score, with `"Descanso"` shown below it in place of a
    minute.
  - Penalty shootout: the score, with `"Penaltis"` shown below it in place
    of a minute.
  - Live, in an unrecognized phase with no minute available: just the score,
    with no second line.
  - Finished: just the final score - no status label, no minute.
- Give team names, the score, and the status text their own distinct text
  styles (weight and size per role), and render the score with tabular
  (fixed-width) figures so scores of different digit counts don't shift the
  center column's alignment from row to row.
- Render a live match's score and status/minute text (every state above
  except not-yet-played and finished) in a distinct color, so an
  in-progress match is identifiable at a glance without reading the text.
  A static dot precedes the status/minute line to reinforce that: two
  dots, one highlighted for the active half, during first/second half (so
  the same-looking minute doesn't read as identical info in both halves);
  a single dot for extra time and penalty shootout; no dot at half-time,
  since the game is paused rather than running.
- Move every user-facing string on this screen - the new match-info strings
  and the screen's existing hardcoded Spanish literals (tab labels, app bar,
  drawer title, jornada header, loading/empty/error text, content
  descriptions) - into Android string resources in `7metros-presentation`,
  so the whole screen becomes translatable instead of only the new text.
- Set up the Compose/Espresso instrumented-test scaffolding that the
  previous change (`add-team-logos`) deferred, and add instrumented UI
  tests covering the new row layout and the state-driven match-info text
  (one case per match state above).

## Capabilities

### New Capabilities

(none)

### Modified Capabilities

- `scores`: the "Current scores display when the app opens" requirement's
  description of what match info is shown changes from one generic status
  label to the state-driven format above; a new requirement is added for
  the screen's text being locale-translatable.

## Impact

- `7metros-presentation`: `MainScreen.kt` (`MatchRow` layout and status-text
  logic), `theme/Type.kt` (new text styles for team name / score / status
  roles), new `res/values/strings.xml` (this module has no `res/` directory
  yet), new instrumented tests under `src/androidTest/`.
- `7metros`: existing `androidTest` dependencies (already declared, unused
  so far - only the generated `ExampleInstrumentedTest.kt` exists) get their
  first real tests if any app-level composition needs covering; `strings.xml`
  stays as-is (app name only, not part of this screen).
- No changes to `7metros-domain`, `7metros-data`, `7metros-datasource`, or
  `7metros-network` - every field this redesign displays (`score`, `status`,
  `minute`, `kickoff`) is already exposed by the existing `Match`/`Team`
  domain model.
