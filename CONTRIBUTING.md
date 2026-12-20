# Contributing to scala-structlog

## Project

`scala-structlog` is a structured-logging library for Scala 2.13 and Scala 3. It has one sbt 2 project
and publishes to Maven Central as `com.github.mwegrz:scala-structlog`.

## Layout

- `src/main/scala-2/` and `src/main/scala-3/` contain `Logger`, `KeyValueLogger` and `JsonLogger`.
  Scala 2 uses blackbox macros and Scala 3 uses inline methods to check log levels at the call site.
  Keep overloads consistent across both versions and all four levels (`debug`, `info`, `warning`, `error`).
- `src/main/scala/com/github/mwegrz/scalastructlog/` contains the shared API.
  - `Logging`, `KeyValueLogging`, `JsonLogging`: mixins that provide `log`.
  - `Adapter`, `KeyValueAdapter`, `JsonAdapter`: backend abstraction.
- `slf4j/`: SLF4J adapters. Context is passed through markers (`KeyValueMapMarker`, `JsonObjectMarker`).
- `logback/`: `KeyValueLayout` and `JsonLayout`.
- `src/test/`: ScalaTest specs (`UnitSpec` base). Logback is configured via `application.conf` (logback-hocon).

## Conventions

- Keep shared sources compatible with Scala 2.13 and Scala 3. Only the Scala 2 macros depend on `scala-reflect`.
- Backend libraries (slf4j, logback, json4s) are `Optional` dependencies. Don't make them required.
- Formatting follows `.scalafmt.conf` (max 120 columns).
- The package stays `com.github.mwegrz.scalastructlog` for compatibility with existing users.

## Commands

Install a JDK and sbt 2. The default Scala version is 2.13. Prefix tasks with `+` to run them on both versions.

```sh
sbt +compile
sbt +test
sbt +scalafmtAll
```

Before finishing a change, run `sbt ';+scalafmtCheckAll;+testFull'` to match CI.

## Releases

GitHub Actions (`.github/workflows/publish.yml`) runs `./publish` on every push. Versions are derived from Git tags
via [git-semver-release](https://github.com/michalstutzmann/setup-git-semver-release). A release tag (`vX.Y.Z`)
publishes both `scala-structlog_2.13` and `scala-structlog_3` in one signed Maven Central release and creates a
GitHub release. Every push checks formatting and runs tests on both Scala versions.

Don't edit the version in `build.sbt`. Don't create tags or push unless asked.
