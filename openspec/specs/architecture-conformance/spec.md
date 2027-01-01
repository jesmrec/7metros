# Architecture-Conformance Specification

## Purpose

Automated, CI-enforced checks that catch violations of the layered
architecture's intra-module conventions that the Gradle module graph and
plugin choice do not already prevent at compile time.

## Requirements

### Requirement: ViewModel-only domain access in presentation
Within `7metros-presentation`, only `ViewModel` classes SHALL import domain
use-case or repository-interface types. `@Composable` functions SHALL NOT
import them directly.

#### Scenario: Composable imports a use case directly
- **WHEN** a `@Composable` function's file imports a type from
  `com.example.a7metros.domain`
- **THEN** the architecture check fails, naming the offending file and the
  disallowed import

#### Scenario: ViewModel imports a use case
- **WHEN** a class named `*ViewModel` in `7metros-presentation` imports a
  type from `com.example.a7metros.domain`
- **THEN** the architecture check passes

### Requirement: Scraping-library confinement
`org.jsoup.*` types SHALL be imported only by classes in
`7metros-datasource`.

#### Scenario: Jsoup import outside datasource
- **WHEN** a class outside the `7metros-datasource` module imports any
  `org.jsoup.*` type
- **THEN** the architecture check fails, naming the offending file

#### Scenario: Jsoup import inside datasource
- **WHEN** a class inside `7metros-datasource` imports an `org.jsoup.*` type
- **THEN** the architecture check passes

### Requirement: HTTP-client confinement
`okhttp3.*` types SHALL be imported only by classes in `7metros-network`.

#### Scenario: OkHttp import outside network
- **WHEN** a class outside the `7metros-network` module imports any
  `okhttp3.*` type
- **THEN** the architecture check fails, naming the offending file

#### Scenario: OkHttp import inside network
- **WHEN** a class inside `7metros-network` imports an `okhttp3.*` type
- **THEN** the architecture check passes

### Requirement: Module package-root placement
Every class declared in a given module SHALL live under that module's
expected `com.example.a7metros.<layer>` package root (e.g. all
`7metros-domain` classes under `com.example.a7metros.domain`).

#### Scenario: Class declared outside its module's package root
- **WHEN** a class in module `7metros-<layer>` declares a package outside
  `com.example.a7metros.<layer>` (or, for the `7metros` app module,
  `com.example.a7metros`)
- **THEN** the architecture check fails, naming the offending file and its
  actual package

#### Scenario: Class declared inside its module's package root
- **WHEN** a class in module `7metros-<layer>` declares a package under its
  expected root
- **THEN** the architecture check passes

### Requirement: CI enforcement
The architecture checks SHALL run automatically on every push, as part of
the project's existing test execution, and SHALL fail the build on any
violation.

#### Scenario: Violation introduced in a pushed change
- **WHEN** a push introduces code that violates any architecture-conformance
  requirement above
- **THEN** CI's test run fails, blocking merge

#### Scenario: No violations
- **WHEN** a push introduces no architecture-conformance violations
- **THEN** CI's test run passes with no architecture-related failures
