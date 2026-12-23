# Spec Delta

## MODIFIED Requirements

### Requirement: Current scores display when the app opens
The system SHALL show the current jornada's matches on screen when the app is opened, without requiring any user action to trigger the fetch.

#### Scenario: Matches are available
- **WHEN** the app opens and current-jornada matches were fetched successfully
- **THEN** the jornada number is shown alongside each match, with both teams' names (each shown with its crest image when that team's info includes one) and, between them, that match's info

#### Scenario: No matches are available
- **WHEN** the app opens and the current jornada has no matches to show
- **THEN** the screen reflects that no matches are available, rather than showing stale or placeholder data

#### Scenario: Fetching fails
- **WHEN** the app opens and fetching current-jornada matches fails
- **THEN** the screen does not display match data as if the fetch had succeeded

#### Scenario: A not-yet-played match's info shows its scheduled date and time
- **WHEN** a match has not started yet and its scheduled kickoff is not today
- **THEN** that match's info shows the kickoff's date and time

#### Scenario: A not-yet-played match's info shows "Hoy" when it kicks off today
- **WHEN** a match has not started yet and its scheduled kickoff is today
- **THEN** that match's info shows a translatable "Hoy" label in place of the date, together with the kickoff time

#### Scenario: A live match in a timed phase shows its score and minute
- **WHEN** a match is in progress in a phase that reports an elapsed minute (first half, second half)
- **THEN** that match's info shows the current score, with the elapsed minute shown below it

#### Scenario: A live match in extra time shows its minute marked as extra time
- **WHEN** a match is in progress in extra time
- **THEN** that match's info shows the current score, with the elapsed minute shown below it, marked to distinguish it as extra time

#### Scenario: A match at half-time shows a half-time label instead of a minute
- **WHEN** a match is at half-time
- **THEN** that match's info shows the current score, with a translatable half-time label shown below it in place of a minute

#### Scenario: A match in a penalty shootout shows a penalty-shootout label instead of a minute
- **WHEN** a match is in a penalty shootout
- **THEN** that match's info shows the current score, with a translatable penalty-shootout label shown below it in place of a minute

#### Scenario: A live match in an unrecognized phase with no minute shows only its score
- **WHEN** a match is in progress in a phase the system does not recognize and no elapsed minute is available
- **THEN** that match's info shows only the current score, with no second line

#### Scenario: A finished match's info shows only its final score
- **WHEN** a match has finished
- **THEN** that match's info shows only the final score, with no status label or minute

## ADDED Requirements

### Requirement: A live match's info is visually flagged as in-progress
The system SHALL render a live match's score, and its status/minute text when shown, in a color distinct from the screen's neutral text color, and SHALL precede a status/minute line with a static dot indicator appropriate to that phase, per the scenarios below. The indicator does not animate, blink, or move.

#### Scenario: A live match in first or second half shows which half is active
- **WHEN** a match is in progress in a phase that reports an elapsed minute (first half, second half)
- **THEN** its score and minute are shown in the live-state color, preceded by two dots in that color, with the dot for the currently active half filled and the other dimmed

#### Scenario: A live match in extra time or a penalty shootout shows the live color and a single static dot
- **WHEN** a match is in progress in extra time or a penalty shootout
- **THEN** its score and status/minute text are shown in the live-state color, and a single small static dot in that color precedes the status/minute line

#### Scenario: A match at half-time shows the live color with no dot
- **WHEN** a match is at half-time
- **THEN** its score and half-time label are shown in the live-state color, with no dot, since the game is paused rather than running

#### Scenario: A live match with no minute shows the live color without a dot
- **WHEN** a match is in progress in an unrecognized phase with no elapsed minute available
- **THEN** its score is shown in the live-state color, with no dot, since there is no status/minute line to precede

#### Scenario: A not-yet-played or finished match shows neither the live color nor a dot
- **WHEN** a match has not yet started or has finished
- **THEN** its info is shown in the screen's neutral color, with no dot

### Requirement: The resultados screen's text is locale-translatable
The system SHALL expose every user-facing string on the resultados screen - including the match-info labels - as a translatable resource, rather than a literal fixed to one language, so a locale-specific translation can replace it without changing code.

#### Scenario: A translation is available for the device's locale
- **WHEN** a translation is provided for the device's locale
- **THEN** every string on the resultados screen, including the match-info labels, renders using that translation

#### Scenario: No translation is available for the device's locale
- **WHEN** no translation is provided for the device's locale
- **THEN** every string on the resultados screen falls back to its default-locale text, rather than the screen failing to render
