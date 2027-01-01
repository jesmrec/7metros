# Tasks

## 1. Module scaffolding

- [x] 1.1 Add Konsist's version and library coordinates to
      `gradle/libs.versions.toml`. Verify with `./gradlew help` (dependency
      resolves, no version-catalog errors).
- [x] 1.2 Create the `7metros-architecture-test` module (`kotlin.jvm`
      plugin, `testImplementation` on Konsist and `libs.junit`, no
      `project(...)` dependencies) and register it in `settings.gradle.kts`.
      Verify with `./gradlew :7metros-architecture-test:compileTestKotlin`
      against a placeholder test class.

## 2. Architecture-conformance rules

All of these are unit-style JVM tests (the new module uses the
`kotlin.jvm` plugin, not Android) run with `./gradlew
:7metros-architecture-test:test`.

- [x] 2.1 Implement the "ViewModel-only domain access in presentation"
      Konsist test (specs/architecture-conformance/spec.md). Run it against
      the current codebase; if it surfaces an existing violation, fix the
      violating `7metros-presentation` code in this task, then verify the
      test passes.
- [x] 2.2 Implement the "Scraping-library confinement" Konsist test
      (`org.jsoup.*` imports confined to `7metros-datasource`). Run it and
      fix any violation it surfaces; verify the test passes.
- [x] 2.3 Implement the "HTTP-client confinement" Konsist test
      (`okhttp3.*` imports confined to `7metros-network`). Run it and fix
      any violation it surfaces; verify the test passes.
- [x] 2.4 Implement the "Module package-root placement" Konsist test
      (each module's classes under their `com.example.a7metros.<layer>`
      root). Run it and fix any violation it surfaces; verify the test
      passes.

## 3. CI integration and documentation

- [x] 3.1 Run `./gradlew test` from the repo root and confirm the new
      module's architecture tests execute alongside the rest (same task
      already run by `.github/workflows/unit-tests.yml` — no new workflow
      file). Verify by inspecting the task's test report for the new
      module.
- [x] 3.2 Run `./gradlew detekt` and confirm the new module is linted with
      zero findings, same as every other module (root `subprojects {}`
      block). Verify by a clean `detekt` run.
- [x] 3.3 Update `CLAUDE.md`: add `7metros-architecture-test` to the module
      table (plugin: `kotlin.jvm`; depends on: none; responsibility:
      Konsist architecture-conformance tests) and add a short
      "Architecture tests" note distinguishing what's enforced for free by
      the module graph/plugin choice from what this module checks. Verify
      by re-reading the updated table against the actual module list.

## Workflow follow-up

- Archive the change once CI (unit tests including the new architecture
  tests, detekt, instrumented tests, build) passes on the pull request.
- Verify the archived main spec contains the `architecture-conformance`
  capability with its four conformance requirements plus CI enforcement.
