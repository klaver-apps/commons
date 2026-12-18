# Klaver Commons

Shared Android library for the Klaver apps (a fork of FossifyOrg/commons). It holds the common UI, theming, helpers,
dialogs, settings screens and the "Credits and licenses" screen used by every app.

## Layout

- `:commons` (package `com.klaver.commons`, minSdk 36): the library. Views-based UI (activities, adapters, dialogs,
  custom views, extensions, helpers, Room databases) plus Jetpack Compose components under
  `commons/src/main/kotlin/com/klaver/commons/compose/` (theme, settings, lists, dialogs, bottom sheets...).
  Resources are in `commons/src/main/res/` (about 100 translated `values-*` folders). Exposes `:credits` with
  `api(project(":credits"))`.
- `:credits` (minSdk 24, lower on purpose): Compose + Material 3 only. Credits model, loader, screens, the app's design
  tokens for Compose (colors, typography, list groups, selection controls). Usable by apps that do not use `:commons`.
- `:samples`: a small app (flavors `foss` and `gplay`) that exercises the library and applies the credits check.
- `gradle/`: version catalog (`libs.versions.toml`), `klaver-app.gradle` and `klaver-credits.gradle` (scripts applied
  by the apps), and `gradle/credits/` (license catalog, license texts, shared overrides, per-project components).
- `docs/credits.md`: how the credits screen and the license check work, and how to integrate them in an app.

## How it is consumed

The apps live in sibling repositories and include this repository as a Gradle composite build (`includeBuild("../commons")`),
so a change here is built into every app at once. Do not break the public API (classes, extensions, resource names,
styles, attributes) without updating the apps that use it, or keep a compatible alternative. Dependency versions
(AGP, Kotlin) must stay aligned with the apps: AGP refuses two versions in one build.

Run only one Gradle build at a time: apps share `commons/*/build/` through the composite build and concurrent builds
can corrupt the Kotlin caches.

## Build, test, lint

Use JDK 17 or newer that includes a Java compiler (the JDK bundled with Android Studio works); set `JAVA_HOME`
accordingly before running Gradle.

```bash
./gradlew :commons:assembleDebug        # build the library
./gradlew :credits:assembleDebug        # build the credits module
./gradlew :samples:assembleFossDebug    # build the samples app; also runs generateFossDebugCredits
./gradlew :commons:testDebugUnitTest    # unit tests (commons/src/test)
./gradlew :credits:testDebugUnitTest    # unit tests (credits/src/test)
./gradlew :commons:lintDebug :credits:lintDebug
./gradlew :commons:detekt
```

- Lint uses `lint.xml` and the per-module `lint-baseline.xml`; detekt uses `detekt.yml` and `detekt-baseline.xml`. Do
  not add new issues; do not grow the baselines to hide them.
- Keep `:credits:lintDebug` passing when changing that module: its low minSdk makes `NewApi` strict.
- Publish locally for an app that does not use the composite build:
  `./gradlew -PVERSION=1.2.3 publishToMavenLocal`.

## Code conventions

- Kotlin, JVM target 17. Match the surrounding style; Compose code follows the Compose detekt rules.
- Views-based screens and Compose screens coexist: add to the side the surrounding feature already uses.
- Resource names: the app's design tokens are prefixed `ardoise_` (colors, dimens, integers, bools, type, components,
  themes, styles such as `Widget.Ardoise.*`) and live in `commons/src/main/res/values/ardoise_*.xml`. Reuse a token
  before adding a value; Compose counterparts are in `compose/theme/ardoise/` and in `:credits`.
- Strings: add the English text in `values/strings.xml`; translations live in `values-<lang>/` (French included).
  Never hard-code user-visible text.
- Do not add dependencies lightly: each one ships in every app and must have an identified license (see below).
- Commits, code comments and identifiers are in English.

## Credits and licenses

The build fails when a shipped component has no identified license. When adding or bumping a dependency, or adding
copied code, fonts, icons or other third-party assets:

- Read `docs/credits.md` (rules per license, NOTICE handling, native libraries, checklist) before changing anything.
- Add a license to `gradle/credits/license-catalog.json` only after reading it; check licenses and NOTICE files in the
  upstream repository at the version used, never guess.
- Keep every upstream copyright and attribution notice (Fossify, Simple Mobile Tools, authors of copied code).
- Run `./gradlew :samples:generateFossDebugCredits` and read the report in `samples/build/reports/klaver-credits/`.
- Online builds are needed after adding or bumping a dependency (POMs are read from the Gradle cache afterwards).

## Local notes

Local, machine-specific notes go in `CLAUDE.local.md` (git-ignored).
