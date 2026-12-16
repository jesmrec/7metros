# Spec Delta

## MODIFIED Requirements

### Requirement: Current scores display when the app opens
The system SHALL show the current jornada's matches on screen when the app is opened, without requiring any user action to trigger the fetch.

#### Scenario: Matches are available
- **WHEN** the app opens and current-jornada matches were fetched successfully
- **THEN** the jornada number is shown alongside each match's team names (each shown with its crest image when that team's info includes one), score (if any), status, scheduled kickoff (for not-yet-played matches), and elapsed minute (for in-progress matches that report one)

#### Scenario: No matches are available
- **WHEN** the app opens and the current jornada has no matches to show
- **THEN** the screen reflects that no matches are available, rather than showing stale or placeholder data

#### Scenario: Fetching fails
- **WHEN** the app opens and fetching current-jornada matches fails
- **THEN** the screen does not display match data as if the fetch had succeeded
