# Tasks

## 1. Brand color groundwork

- [ ] 1.1 Confirm the final brand blue hex values to keep in both
      `7metros/src/main/res/values/colors.xml` (`light_blue`,
      `light_blue_dark`) and `7metros-presentation`'s
      `theme/Color.kt` (`SkyBlue40`, `Blue40`), and add a one-line comment
      in each file pointing at the other as its sibling definition; verify
      by grepping both files and confirming the hex values match exactly.

## 2. Launcher icon art

- [ ] 2.1 Redraw `7metros/src/main/res/drawable/ic_launcher_foreground.xml`
      as a goal-and-ball motif (goal frame + ball at/entering it) instead of
      the current circle-with-crossing-strokes, keeping the existing
      108x108 viewport; verify by rendering the adaptive icon in Android
      Studio's preview (or `./gradlew :7metros:assembleDebug` + installing)
      at 48dp and confirming goal and ball are distinguishable as separate
      shapes.
- [ ] 2.2 Update `7metros/src/main/res/drawable/ic_launcher_background.xml`
      to use the confirmed brand blue from task 1.1 (no shape change
      needed, solid fill); verify the background hex matches `colors.xml`'s
      `light_blue`.
- [ ] 2.3 Add a monochrome-safe foreground variant (or confirm the task 2.1
      silhouette already satisfies the `monochrome` slot referenced by
      `ic_launcher.xml`/`ic_launcher_round.xml`); verify by enabling themed
      (monochrome) icons on a test device/emulator (Android 13+) and
      confirming the launcher icon recolors to the system theme color while
      the goal-and-ball silhouette stays recognizable.
- [ ] 2.4 Delete the legacy per-density
      `7metros/src/main/res/mipmap-{m,h,xh,xxh,xxxh}dpi/ic_launcher*.webp`
      files per design.md Decision 2; verify the app still installs and
      shows the correct adaptive icon (`minSdk = 28` only reads
      `mipmap-anydpi`).

## 3. Animated splash screen

- [ ] 3.1 Rebuild `7metros/src/main/res/drawable/splash_icon.xml` as the
      static end-state of the goal-and-ball motif (ball resting in the
      goal) matching the launcher foreground's shape, so a skipped/aborted
      animation still looks correct per design.md's splash-animation risk;
      verify by viewing the drawable standalone (no animation) and
      confirming it's a complete, legible image.
- [ ] 3.2 Add an `AnimatedVectorDrawable` wrapping the task 3.1 drawable
      with an `objectAnimator` translating the ball group from outside the
      goal mouth to its resting position, wire it in as
      `windowSplashScreenAnimatedIcon` in
      `7metros/src/main/res/values/themes.xml`'s `Theme._7metros.Starting`,
      and keep `windowSplashScreenAnimationDuration` comfortably under the
      SplashScreen API's practical ~1000ms cap; verify with a cold start
      (force-stop the app, then launch) showing the ball animate into the
      goal exactly once before the main screen appears.
- [ ] 3.3 Verify app initialization completing early doesn't cut the
      animation short (per spec's "App ready before animation finishes"
      scenario): cold-start the app and confirm the splash animation always
      plays to completion before the main screen is shown.

## 4. In-app drawer branding (presentation layer)

- [ ] 4.1 Add a new vector drawable to
      `7metros-presentation/src/main/res/drawable/` using the same
      goal-and-ball path data as the task 2.1 launcher foreground (per
      design.md Decision 3, a separate copy since `presentation` can't
      reference `7metros`'s resources), with a cross-reference comment
      naming the sibling app-module file; verify by referencing it from a
      Compose preview and visually confirming it matches the launcher icon
      art.
- [ ] 4.2 In `MainScreen.kt`'s `MainScreenDrawerContent()`, replace the
      text-only header with the task 4.1 logo image next to the app-name
      text, both inside the existing light-blue-background header area;
      verify with an instrumented test asserting both the logo image and
      the app-name text are displayed in the drawer header when the drawer
      is opened (satisfies spec's "Drawer opened" scenario).
- [ ] 4.3 Replace the hardcoded `"7metros"` string literals in
      `MainScreenDrawerContent()` and `MainScreenTopBar()` with
      `stringResource(R.string.app_name)` (or equivalent), so both read
      from the existing `app_name` resource in
      `7metros/src/main/res/values/strings.xml`; verify with an
      instrumented test asserting the drawer header text and the top app
      bar title render identical text (satisfies spec's "Drawer and top bar
      both show the app name" scenario).

## Workflow follow-up

- Archive this change once CI (unit + instrumented tests) passes on the
  PR, per the project's `operations.archive` rule.
