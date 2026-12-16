# Team-Logos Specification

## Purpose

The team-logos capability fetches each team's crest image — part of a team's info alongside its existing full and medium names — and exposes it for display, starting with Liga Asobal's per-club crests.

## Requirements

### Requirement: A Liga Asobal team's crest is available as part of its team info
The system SHALL expose a crest image reference for each Liga Asobal team resolved from asobal.es's scraped markup, alongside that team's existing full and medium name. The reference SHALL be a directly loadable, absolute URL, not a page-relative fragment that requires further knowledge of the page it came from.

#### Scenario: A match's team has a crest reference
- **WHEN** a match's team is resolved from asobal.es's club markup
- **THEN** that team's info includes an absolute, directly loadable crest image URL for that club

### Requirement: A team's info is usable even without a crest reference
A team's crest reference SHALL be optional. The system SHALL produce a usable team info even when no crest reference is available for that team, rather than failing the request that team's info is part of.

#### Scenario: Team info is still produced without a crest
- **WHEN** a team's info is built for a source, or for a specific team, that cannot supply a crest reference
- **THEN** that team's info is still produced, with no crest reference, rather than the containing request failing
