# App-Branding Specification

## Purpose

Defines the app's visual identity — launcher icon, splash screen, and
in-app drawer header — so a user can recognize the app as a handball
scores app from the moment they see it, consistently across every
surface and launcher/OS mode.

## Requirements

### Requirement: Launcher icon depicts handball scoring
The launcher icon SHALL depict a goal-and-ball motif (a goal frame with a
ball at or entering it) on the app's brand light-blue color, and SHALL
remain legible — goal and ball distinguishable as separate shapes, not a
blur or abstract symbol — at the smallest standard launcher size (48dp)
and under every adaptive-icon mask shape (circle, squircle, rounded
square, square).

#### Scenario: Icon rendered at smallest launcher size
- **WHEN** the OS renders the launcher icon at 48dp (the smallest standard
  density bucket)
- **THEN** the goal frame and the ball remain visually distinguishable as
  separate shapes

#### Scenario: Icon rendered under each adaptive-icon mask
- **WHEN** the OS applies a circular, squircle, rounded-square, or square
  adaptive-icon mask to the icon
- **THEN** the goal-and-ball motif stays centered and uncropped beyond
  what each mask shape itself removes, with no part of the motif reading
  as an unrelated shape (e.g. a cross or asterisk)

### Requirement: Ball depicts a single-color "7m" monogram, goal shows a net
The goal-and-ball motif's ball SHALL be a single fill color bearing a "7m"
monogram (not a multi-color seam/panel pattern), and the goal frame's mouth
SHALL show a net behind the ball, across every rendering of the motif
(launcher icon, splash icon, in-app logo).

#### Scenario: Ball and net inspected on any rendering of the motif
- **WHEN** the launcher icon, splash icon, or in-app logo is inspected
- **THEN** the ball is a single solid color with a legible "7m" monogram on
  it, and a net is visible filling the goal's mouth behind the ball

### Requirement: Themed monochrome icon variant
The launcher icon SHALL provide a monochrome foreground variant for
Android's themed-icon mode (Android 13+ "Material You" icons), using the
same goal-and-ball silhouette as the full-color icon so the app stays
recognizable when the OS recolors it to match the user's wallpaper theme.

#### Scenario: Themed icons enabled on device
- **WHEN** the device has themed (monochrome) app icons enabled
- **THEN** the launcher shows the goal-and-ball silhouette recolored to
  the system's theme color, not a blank or mismatched shape

### Requirement: Animated splash screen
On cold start, the splash screen SHALL play a single, non-looping
animation of the goal-and-ball motif (e.g. the ball drawing in or
dropping into the goal) on the brand light-blue background, then
transition to the app's first screen without requiring any additional
screen or user interaction.

#### Scenario: Cold start shows the animated splash once
- **WHEN** the app is launched cold (process not already running)
- **THEN** the splash screen displays the goal-and-ball animation exactly
  once, then transitions directly to the main screen when the animation
  and app initialization both complete

#### Scenario: App ready before animation finishes
- **WHEN** the app's content is ready to display before the splash
  animation has finished playing
- **THEN** the splash screen still completes its animation before
  transitioning, rather than cutting the animation short

### Requirement: Drawer header shows logo and app name together
The navigation drawer's header SHALL display the app logo (the same
goal-and-ball motif, as a static image) together with the app name, both
visible without scrolling as soon as the drawer opens.

#### Scenario: Drawer opened
- **WHEN** the user opens the navigation drawer
- **THEN** the drawer header displays both the app logo and the app name,
  visible without scrolling

### Requirement: App name shown from a single source
Every surface that displays the app's name (the drawer header and the top
app bar) SHALL display the same string, sourced from one shared
definition, so the name cannot drift between surfaces.

#### Scenario: Drawer and top bar both show the app name
- **WHEN** the main screen and its drawer header are both visible
- **THEN** the app name text in the top bar and the app name text in the
  drawer header are identical

### Requirement: App logo shown in the scores loading and empty states
When the scores screen has nothing else to show (loading, or no matches for
the selected jornada), it SHALL display the same app logo used in the
drawer header, so the brand mark appears wherever the scores list itself is
blank.

#### Scenario: Scores are loading
- **WHEN** the scores screen is in its loading state
- **THEN** the app logo is displayed alongside the loading message

#### Scenario: No matches for the selected jornada
- **WHEN** the scores screen is in its empty state (no matches for the
  selected jornada)
- **THEN** the app logo is displayed alongside the empty-state message

### Requirement: Consistent brand color across branding surfaces
The launcher icon, splash screen background, and drawer header SHALL all
use the same brand light-blue color value, so none of the three surfaces
shows a visibly different shade of blue from the others.

#### Scenario: Comparing brand color across surfaces
- **WHEN** the launcher icon, the splash screen, and the drawer header are
  each inspected for their blue background/accent color
- **THEN** all three resolve to the same color value
