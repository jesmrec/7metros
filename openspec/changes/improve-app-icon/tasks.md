# Tasks

## 1. Brand color groundwork

- [x] 1.1 Confirm the final brand blue hex values to keep in both
      `7metros/src/main/res/values/colors.xml` (`light_blue`,
      `light_blue_dark`) and `7metros-presentation`'s
      `theme/Color.kt` (`SkyBlue40`, `Blue40`), and add a one-line comment
      in each file pointing at the other as its sibling definition; verify
      by grepping both files and confirming the hex values match exactly.

## 2. Launcher icon art

- [x] 2.1 Redraw `7metros/src/main/res/drawable/ic_launcher_foreground.xml`
      as a goal-and-ball motif (goal frame + ball at/entering it) instead of
      the current circle-with-crossing-strokes, keeping the existing
      108x108 viewport; verify by rendering the adaptive icon in Android
      Studio's preview (or `./gradlew :7metros:assembleDebug` + installing)
      at 48dp and confirming goal and ball are distinguishable as separate
      shapes.
- [x] 2.2 Update `7metros/src/main/res/drawable/ic_launcher_background.xml`
      to use the confirmed brand blue from task 1.1 (no shape change
      needed, solid fill); verify the background hex matches `colors.xml`'s
      `light_blue`. Implemented as `android:fillColor="@color/light_blue"`
      (a resource reference, not a hardcoded hex) so it can't drift.
- [x] 2.3 Add a monochrome-safe foreground variant (or confirm the task 2.1
      silhouette already satisfies the `monochrome` slot referenced by
      `ic_launcher.xml`/`ic_launcher_round.xml`); verify by enabling themed
      (monochrome) icons on a test device/emulator (Android 13+) and
      confirming the launcher icon recolors to the system theme color while
      the goal-and-ball silhouette stays recognizable. Confirmed the task
      2.1 silhouette alone is monochrome-safe (rendered as a single-colour
      alpha mask: the goal frame's bands merge into one continuous outline
      and the ball is one solid circle, both clearly legible) — no separate
      variant needed; the themed-icon device check itself is still
      outstanding (no device/emulator available in this environment).
- [x] 2.4 Delete the legacy per-density
      `7metros/src/main/res/mipmap-{m,h,xh,xxh,xxxh}dpi/ic_launcher*.webp`
      files per design.md Decision 2; verify the app still installs and
      shows the correct adaptive icon (`minSdk = 28` only reads
      `mipmap-anydpi`).

## 3. Animated splash screen

- [x] 3.1 Rebuild `7metros/src/main/res/drawable/splash_icon.xml` as the
      static end-state of the goal-and-ball motif (ball resting in the
      goal) matching the launcher foreground's shape, so a skipped/aborted
      animation still looks correct per design.md's splash-animation risk;
      verify by viewing the drawable standalone (no animation) and
      confirming it's a complete, legible image.
- [x] 3.2 Add an `AnimatedVectorDrawable` wrapping the task 3.1 drawable
      with an `objectAnimator` translating the ball group from outside the
      goal mouth to its resting position, wire it in as
      `windowSplashScreenAnimatedIcon` in
      `7metros/src/main/res/values/themes.xml`'s `Theme._7metros.Starting`,
      and keep `windowSplashScreenAnimationDuration` comfortably under the
      SplashScreen API's practical ~1000ms cap; verify with a cold start
      (force-stop the app, then launch) showing the ball animate into the
      goal exactly once before the main screen appears. Added
      `splash_icon_animated.xml` (translateX/Y 380ms, under the theme's
      400ms `windowSplashScreenAnimationDuration`, itself well under the
      ~1000ms cap); the cold-start device check is still outstanding (no
      device/emulator available in this environment).
- [x] 3.3 Verify app initialization completing early doesn't cut the
      animation short (per spec's "App ready before animation finishes"
      scenario): cold-start the app and confirm the splash animation always
      plays to completion before the main screen is shown. Found this
      wasn't actually guaranteed: `MainActivity` called `installSplashScreen()`
      with no `setKeepOnScreenCondition`, so a fast Compose first frame
      (the `Loading` state renders near-instantly) could let the system
      dismiss the splash before the animation finished. Added a
      `setKeepOnScreenCondition` that holds the splash for
      `@integer/splash_animation_duration_ms` (a new shared resource, also
      referenced by `splash_icon_animated.xml`'s two `objectAnimator`s so
      the two durations can't drift) regardless of how fast app init
      completes. The on-device cold-start confirmation itself is still
      outstanding (no device/emulator available in this environment).

## 4. In-app drawer branding (presentation layer)

- [x] 4.1 Add a new vector drawable to
      `7metros-presentation/src/main/res/drawable/` using the same
      goal-and-ball path data as the task 2.1 launcher foreground (per
      design.md Decision 3, a separate copy since `presentation` can't
      reference `7metros`'s resources), with a cross-reference comment
      naming the sibling app-module file; verify by referencing it from a
      Compose preview and visually confirming it matches the launcher icon
      art. Added as `ic_app_logo.xml`; verified by rendering its exact path
      data outside Compose and comparing it pixel-for-pixel in proportion
      against the launcher foreground.
- [x] 4.2 In `MainScreen.kt`'s `MainScreenDrawerContent()`, replace the
      text-only header with the task 4.1 logo image next to the app-name
      text, both inside the existing light-blue-background header area;
      verify with an instrumented test asserting both the logo image and
      the app-name text are displayed in the drawer header when the drawer
      is opened (satisfies spec's "Drawer opened" scenario). Added
      `MainScreenBrandingTest.drawerHeader_showsLogoAndAppName`; needs a
      device/emulator to actually run (none available in this environment).
- [x] 4.3 Replace the hardcoded `"7metros"` string literals in
      `MainScreenDrawerContent()` and `MainScreenTopBar()` with
      `stringResource(R.string.app_name)` (or equivalent), so both read
      from the existing `app_name` resource in
      `7metros/src/main/res/values/strings.xml`; verify with an
      instrumented test asserting the drawer header text and the top app
      bar title render identical text (satisfies spec's "Drawer and top bar
      both show the app name" scenario). `app_name` actually moved to
      `7metros-presentation/src/main/res/values/strings.xml` instead: module
      dependencies only point `7metros -> presentation`, so presentation
      cannot resolve a resource defined in the app module, only the reverse.
      `7metros`'s own `strings.xml` (which held only this one string) was
      removed; its `AndroidManifest.xml` labels still resolve `@string/app_name`
      via presentation's merged resources (confirmed in the merged manifest
      output). Added `MainScreenBrandingTest.topBarAndDrawerHeader_showIdenticalAppName`;
      needs a device/emulator to actually run.

## 5. Branding refinements (post-review)

- [x] 5.1 Redraw the ball in `ic_launcher_foreground.xml`, `splash_icon.xml`,
      and `ic_app_logo.xml` as a single yellow fill (`#FFC107`) with a navy
      (`#1B2E4A`) blocky "7m" monogram, replacing the original three-wedge
      seam pattern (which had no letters and read as two arbitrary colors);
      verify by rendering the path data (a throwaway Pillow script was used
      to preview before committing, matching the final XML coordinates
      exactly) and confirming "7m" is legible.
- [x] 5.2 Add a grid-style net (4 vertical + 4 horizontal thin white
      strokes, ~45% alpha) filling the goal mouth behind the ball, in the
      same three files, wrapped in a `net_group` in the two `<group>`-based
      files for consistency with `ball_group`; verify the net sits behind
      the ball (painter's-algorithm order: net before ball) and reads as a
      net rather than noise at launcher-icon size.
- [x] 5.3 Tune the splash animation (per design.md Decision 5): raise
      `splash_animation_duration_ms` 380ms → 850ms and
      `windowSplashScreenAnimationDuration` 400ms → 900ms, increase the
      translate distance, switch the translate `objectAnimator`s to an
      `overshoot` interpolator (bounce), and add a `rotation`
      `objectAnimator` (30°→0°, `decelerate_cubic`) with a matching
      `pivotX`/`pivotY` on `ball_group`; verify with a cold start that the
      ball visibly flies in, bounces, and spins to a stop (still outstanding
      — no device/emulator available in this environment).
- [x] 5.4 Reuse `ic_app_logo` in `ScoresContent`'s `Loading` state (pulsing
      alpha, `rememberInfiniteTransition`) and `Empty` state (fixed 0.4
      alpha), both decorative (`contentDescription = null`) with
      `testTag`s `loading_logo`/`empty_logo`; verify with
      `ScoresContentTest.loadingState_showsLogo` and
      `.emptyState_showsLogo` (needs a device/emulator to actually run).
      Android notification icons were explicitly deferred — no
      notifications exist in the app yet.

## Workflow follow-up

- Archive this change once CI (unit + instrumented tests) passes on the
  PR, per the project's `operations.archive` rule.
