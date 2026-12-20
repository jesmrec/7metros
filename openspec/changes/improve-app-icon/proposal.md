# Proposal

## Why

The app's current launcher icon, splash screen, and in-app branding are all
the same abstract drawing: a white circle with four thin blue curved strokes
crossing through it. It was meant to suggest a ball's seams, but at launcher
size (and in the adaptive-icon mask) it reads as a plain blue cross/asterisk
with no connection to handball or to scores. The splash screen reuses the
same static drawable and isn't actually animated despite declaring an
`windowSplashScreenAnimatedIcon`. The side (navigation) drawer header shows
only a hardcoded "7metros" text label, no icon, and isn't pulling even that
label from `strings.xml`. For an app whose whole pitch is "see the score
immediately," the first few seconds a user sees (launcher icon, splash,
drawer) currently say nothing about handball or live scores.

## What Changes

- Replace the launcher icon (`ic_launcher_foreground.xml` /
  `ic_launcher_background.xml` and the legacy per-density `.webp` mipmaps) with
  a goal-and-ball motif on the app's light-blue brand color: a simplified
  goal frame with a ball at/entering it, legible at 48dp and surviving
  adaptive-icon masking (circle, squircle, square). Keep a monochrome variant
  for the themed-icon (Android 13+ "Material You" icon) slot already declared
  in `ic_launcher.xml`/`ic_launcher_round.xml`.
- Replace the splash icon drawable with the same goal-and-ball motif and make
  it an actual `AnimatedVectorDrawable` (e.g. ball drawing/dropping into the
  goal, or a short seam/line draw-in), played once via the existing
  `Theme.SplashScreen` / `windowSplashScreenAnimatedIcon` setup in
  `themes.xml` — no new screen or extra launch delay.
- Add an app logo asset (vector drawable, reusing the goal-and-ball motif) and
  render it in the navigation drawer header (`MainScreenDrawerContent` in
  `MainScreen.kt`) next to the app name, replacing the current text-only
  header.
- Switch the two places that currently hardcode the `"7metros"` string
  literal (`MainScreenDrawerContent` and `MainScreenTopBar` in `MainScreen.kt`)
  to read the existing `app_name` string resource instead, so the name is
  defined once.
- Reconcile the app's two separate light-blue color definitions — the Compose
  Material3 theme's `Color.kt` (`SkyBlue40 = 0xFF29B6F6`, `Blue40 =
  0xFF0277BD`, etc.) and the Android resource `colors.xml` (`light_blue =
  #29B6F6`, `light_blue_dark = #0277BD`) used by the launcher/splash — into a
  single source of truth so the new icon, splash, and drawer all use the same
  brand blue.

## Capabilities

### New Capabilities
- `app-branding`: the app's visual identity across the launcher icon, splash
  screen, and in-app drawer header — what each must depict, how they stay
  visually consistent with each other and with the brand color, and how the
  splash animates.

### Modified Capabilities
(none — no existing capability's requirements change; `scores` and
`team-logos` are unaffected)

## Impact

- **Affected modules**: `7metros` (app module: `res/drawable/ic_launcher_*`,
  `res/drawable/splash_icon.xml` → new `AnimatedVectorDrawable`,
  `res/mipmap-*/ic_launcher*.webp` regenerated or removed in favor of the
  adaptive icon alone, `res/values/colors.xml`, `res/values/themes.xml`);
  `7metros-presentation` (`MainScreen.kt` drawer header and top bar, new logo
  drawable resource, `theme/Color.kt`).
- **No dependency, network, or data-source changes.** Purely visual/resource
  assets plus two small Compose edits (string-resource usage, drawer header
  content) — no new Gradle modules, no new libraries.
- **Testing impact**: the drawer header's new logo + name composition is a
  presentation-layer UI change and needs an instrumented test asserting the
  logo and app name are both rendered in the drawer; no use-case/repository
  logic changes, so no new unit tests are required for this change.
