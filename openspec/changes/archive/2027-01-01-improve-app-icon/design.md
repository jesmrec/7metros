# Design

## Context

See proposal.md - Why/What Changes for motivation. Relevant current state:

- `minSdk = 28` (`7metros/build.gradle.kts`), well above the API 26 floor for
  adaptive icons and API 33 for themed (monochrome) icons — every device this
  app runs on supports both.
- All existing icon/splash art (`ic_launcher_foreground.xml`,
  `ic_launcher_background.xml`, `splash_icon.xml`) is hand-authored
  `VectorDrawable` XML, not imported from an external design tool. There is no
  designer or SVG source file in the repo.
- Module boundaries only allow dependencies to point inward
  (`7metros → presentation, domain, ...`; `presentation` depends only on
  `domain`). The app module's launcher/splash resources live in `7metros/res`;
  the drawer header lives in `7metros-presentation`, which cannot reference
  `7metros/res`. The new logo asset therefore cannot be a single shared
  resource file — it must exist once in each module.
- Brand blue is currently defined twice with no cross-reference: as Kotlin
  `Color` constants in `7metros-presentation`'s `theme/Color.kt`
  (`SkyBlue40 = 0xFF29B6F6`, `Blue40 = 0xFF0277BD`) and as Android XML color
  resources in `7metros/res/values/colors.xml` (`light_blue = #29B6F6`,
  `light_blue_dark = #0277BD`). `themes.xml`'s `windowSplashScreenBackground`
  requires a color *resource*, so the app module's XML definition can't be
  replaced by a Kotlin constant.

## Goals / Non-Goals

**Goals:**
- Keep the existing hand-authored-VectorDrawable workflow (no new asset
  pipeline, no external design tool dependency, no new Gradle plugin).
- Make the goal-and-ball motif work as: a static full-color adaptive icon, a
  monochrome themed-icon silhouette, an animated splash icon, and a static
  in-app logo — four renderings of one consistent shape.
- Give the ball a single fill color plus a "7m" monogram (replacing the
  original three-wedge seam pattern) and the goal a net, both as blocky
  shapes consistent with the existing pixel-art rectangle style, so the icon
  reads as a labeled handball goal rather than an abstract ball pattern.
- Keep the brand blue numerically identical everywhere even though it can't
  be a single physical resource across the `7metros`/`7metros-presentation`
  module boundary.

**Non-Goals:**
- No custom in-app splash Compose screen (ruled out in favor of the native
  `SplashScreen` API's `AnimatedVectorDrawable` support, per the answered
  question in the proposal discussion).
- No redesign of the drawer's menu items/content below the header — only the
  header (logo + name) is in scope.
- No change to `app_name`'s actual text/value — only to how consistently it's
  sourced.

## Decisions

### 1. Author the new icon as hand-written VectorDrawable XML, not an imported SVG/PNG
Keeps the existing project convention (every current icon/splash asset is
hand-coded vector XML) and needs no new tooling. Alternative considered:
design in an external tool (Figma/Inkscape) and import via Android Studio's
Image Asset wizard. Rejected for this change — no designer resource is
available, and a hand-coded goal-frame-plus-circle is simple enough to author
directly as path data, consistent with how the current (flawed) icon was
built.

### 2. Drop the legacy per-density `.webp` launcher mipmaps
Since `minSdk = 28`, `mipmap-anydpi/ic_launcher.xml` (the adaptive icon) is
what every supported device actually uses; the per-density
`mipmap-{m,h,xh,xxh,xxxh}dpi/ic_launcher*.webp` bitmaps are dead weight that
would otherwise need manual regeneration to match the new art and could drift
out of sync with it. Alternative considered: regenerate them from the new
vector via Android Studio's Image Asset tool. Rejected — they serve no
runtime purpose at this `minSdk` and removing them is simpler than keeping a
second, bitmap copy of the icon in sync.

### 3. Duplicate the motif as a second vector resource in `7metros-presentation`, rather than share one file
Module dependency direction (`7metros → presentation`, never the reverse)
makes a single shared drawable file impossible without an architecture change
that's out of scope here. The drawer-header logo becomes its own
`VectorDrawable` in `7metros-presentation/.../res/drawable/`, with the same
path data as the app module's `ic_launcher_foreground.xml`. This is a known,
accepted duplication (see Risks below) rather than a new shared
`:7metros-icons` module, which would be disproportionate for one drawable.

### 4. Keep two brand-blue definitions, but make them the single numeric source of truth by convention + a code comment, not a new mechanism
A true single resource isn't reachable across the module boundary (Kotlin
`Color` constants can't back an XML `windowSplashScreenBackground`, and
`7metros-presentation` can't be read by the lower-level app module's resource
compiler in the other direction either). Instead: keep `colors.xml` in
`7metros` and `Color.kt` in `7metros-presentation` as the two physical
definitions, but add a one-line comment at each site cross-referencing the
other and asserting they must stay byte-identical hex values. Alternative
considered: introduce a new `kotlin.jvm` or Android-library module purely to
host shared color constants. Rejected as disproportionate for two hex values
in a greenfield app with no other cross-cutting resource yet.

### 5. Splash animation: a ball-into-goal toss-and-bounce via `AnimatedVectorDrawable` `objectAnimator`s on the existing path/group structure
Reuses the static foreground art as the animated vector's target, animating
the ball group's translation (from outside the goal mouth to resting inside
it) with `<animated-vector>` + `<target>` + `objectAnimator`, staying inside
the `SplashScreen` API's single-icon-animation model (`
windowSplashScreenAnimatedIcon` + `windowSplashScreenAnimationDuration`).
Alternative considered: a path-morph (seams drawing in) like a "trim path"
reveal. Rejected in favor of the ball-into-goal motion because it reads
unambiguously as "scoring," reinforcing the scores-app identity rather than
being a generic reveal effect.

Tuned after an initial pass felt too subtle to notice: duration raised from
380ms to 850ms (`windowSplashScreenAnimationDuration` raised from 400ms to
900ms to match, both still comfortably under the API's ~1000ms practical
cap), the translate distance increased, an `overshoot` interpolator swapped
in for `decelerate_cubic` on the translate (so the ball overshoots its
resting spot and bounces back rather than sliding smoothly to a stop), and
a `rotation` `objectAnimator` (30°→0°, `decelerate_cubic`) added so the ball
visibly spins as it settles. Rotation needs a pivot at the ball's own center
(`android:pivotX`/`pivotY` on `ball_group`, matching the ball's authored
center in each viewport), since a group's default pivot is the viewport
origin.

### 6. "7m" monogram and goal net as blocky geometric shapes, not imported letterforms or a fine mesh
The ball's navy "7m" is built from simple rectangles and a quadrilateral
(matching how the goal frame's own bands are authored), not real font
outlines — there's no text-to-path tooling in this project's toolchain
(confirmed: no `matplotlib`, `inkscape`, or `rsvg-convert` available), and a
blocky treatment matches the icon's existing pixel-art aesthetic better than
a precise font would at launcher-icon sizes anyway. The net is a simple
axis-aligned grid (4 vertical + 4 horizontal thin strokes, ~45% white alpha)
filling the goal mouth behind the ball, rather than a diagonal crosshatch —
straight lines stay crisp at small sizes where a diagonal mesh would alias,
and they match the frame's own axis-aligned band style. Both were validated
visually before being committed, via a throwaway Python/Pillow script
rendering the exact same rectangle coordinates later hand-transcribed into
the vector XML (scaled by the standard 20/9 factor for the 240-viewport
splash copy) — not via any project tooling, and not kept in the repo.

### 7. Reuse the drawer logo drawable in the scores loading/empty states, not a new asset
`ScoresContent`'s `Loading` and `Empty` branches now render the same
`ic_app_logo` drawable already used for the drawer header (`Image` +
`painterResource`), rather than introducing another icon variant. Loading
pulses its alpha (0.4↔1.0, 700ms, `rememberInfiniteTransition`) to signal
activity; Empty renders it at a fixed 0.4 alpha as a quiet placeholder.
Decorative in both cases (`contentDescription = null`, matching the drawer
header's existing pattern), with `testTag`s (`loading_logo`, `empty_logo`)
for instrumented assertions. Notification icons were explicitly deferred —
the app has no notifications yet, so there's nothing to brand there.

## Risks / Trade-offs

- **[Risk]** The two copies of the motif (app-module launcher art,
  presentation-module logo drawable) can drift apart if one is edited without
  the other. → **Mitigation**: cross-reference comments in both files (see
  Decision 4's pattern, applied here too) naming the sibling file; the new
  instrumented test (proposal's Impact section) only asserts the logo
  renders and the name matches, not pixel-parity, so drift would need to be
  caught at review time, not by CI — call this out explicitly in the PR.
- **[Risk]** `AnimatedVectorDrawable` splash animations are capped by the
  `SplashScreen` API (the OS can shorten or skip the animation under system
  load, and `windowSplashScreenAnimationDuration` has a practical upper bound
  around 1000ms). → **Mitigation**: keep the animation short (comfortably
  under that bound) and make sure the static end-state (ball resting in the
  goal) is itself a complete, legible image, so a skipped or truncated
  animation still leaves a correct-looking icon on screen.
- **[Trade-off]** Hand-coding goal-and-ball path data by hand (Decision 1) is
  slower and less visually refined than an imported professionally designed
  SVG would be. Accepted for this change given no design resource is
  available; revisit if/when a real design asset becomes available.
- **[Trade-off]** The blocky "7m" monogram (Decision 6) is a hand-built
  approximation of letterforms, not real typography — legible at the sizes
  this icon actually renders at, but it wouldn't scale up well (e.g. a store
  listing image or a large promotional asset) without redrawing. Accepted
  since every current use of this art is small (launcher, splash, 40dp
  drawer logo, 64dp loading/empty placeholders).
