# Development

## Prerequisites

- A JDK 17 or newer that includes a Java compiler. Point `JAVA_HOME` at it before you run Gradle. The JDK bundled with
  Android Studio works; a JRE or a JDK without `javac` makes the build fail with "does not provide the required
  capabilities: [JAVA_COMPILER]".
- The Android SDK with platform 36 (`compileSdk` and `targetSdk` are 36, see `gradle/libs.versions.toml`).
- The Gradle wrapper (`./gradlew`) downloads Gradle itself. The first build needs network access.

Run one Gradle build at a time. Apps that consume this repository share `commons/*/build/` through the composite
build, and concurrent builds can corrupt the Kotlin caches.

## Commands

Run them from the repository root.

| Task | Command |
|---|---|
| Build the library | `./gradlew :commons:assembleDebug` |
| Build the credits module | `./gradlew :credits:assembleDebug` |
| Build the samples app | `./gradlew :samples:assembleFossDebug` |
| Install the samples app on a device | `./gradlew :samples:installFossDebug` |
| Unit tests | `./gradlew :commons:testDebugUnitTest :credits:testDebugUnitTest` |
| Lint | `./gradlew :commons:lintDebug :credits:lintDebug` |
| Detekt | `./gradlew :commons:detekt` |
| Generate the credits and check licenses | `./gradlew :samples:generateFossDebugCredits` |
| Publish to the local Maven repository | `./gradlew -PVERSION=1.2.3 publishToMavenLocal` |

Notes:

- Building the samples app already runs the credits generation. The report is in
  `samples/build/reports/klaver-credits/`.
- Lint uses `lint.xml` and the `lint-baseline.xml` of each module. Detekt uses `detekt.yml` and `detekt-baseline.xml`.
  Do not grow the baselines to hide new issues.
- Keep `:credits:lintDebug` passing when you change that module: its minSdk is 24, so `NewApi` is strict.
- `publishToMavenLocal` writes `:commons` and `:credits` to `~/.m2/repository` under the group `com.klaver`. The
  version comes from `-PVERSION` or the `VERSION` environment variable, and defaults to `1.0.0`.

## Samples app

`:samples` exercises the library: dialogs, settings, and the credits screen. It has one flavor dimension, `variants`,
with two flavors:

| Flavor | Use |
|---|---|
| `foss` | The default for development (`assembleFossDebug`, `installFossDebug`). Keeps the `is_google_play_build` bool at `false`. |
| `gplay` | Sets `is_google_play_build` to `true`, the value of the Google Play builds (`assembleGplayDebug`). |

Its credits configuration is in `samples/credits/`.

## Using the library in an app

An app can include this repository as a Gradle composite build, so a change here is built into the app directly. In
the app's `settings.gradle.kts`:

```kotlin
includeBuild("../commons") {
    dependencySubstitution { substitute(module("com.klaver:commons")).using(project(":commons")) }
}
```

Then the app declares `implementation("com.klaver:commons:<version>")`. An app that needs only the credits screen
substitutes `com.klaver:credits` with `project(":credits")` instead (see [credits.md](credits.md)).

The apps and this library must use the same Android Gradle Plugin and Kotlin versions: AGP refuses two versions in one
build. An app can read the shared versions with `create("commonsLibs") { from(files("../commons/gradle/libs.versions.toml")) }`
in `dependencyResolutionManagement { versionCatalogs { ... } }`.

For an app that does not use the composite build, publish the library locally and add `mavenLocal()` to the app's
repositories:

```bash
./gradlew -PVERSION=1.2.3 publishToMavenLocal
```

Set `commons = "1.2.3"` in the app's version catalog. Gradle takes repositories in order, so use a unique version
such as `1.2.3-local` or a commit hash to be sure it picks the local build.

## Release signing

The samples app signs its release build with a `keystore.properties` file at the repository root. The file is
git-ignored, and so is `keystore.jks`. Create it with:

```properties
storeFile=<path to the keystore file>
storePassword=<store password>
keyAlias=<key alias>
keyPassword=<key password>
```

Without the file, `assemble*Release` builds an unsigned APK. Never commit the keystore or the properties file.

## Project structure

| Path | Content |
|---|---|
| `commons/` | The library (`com.klaver.commons`, minSdk 36): views-based UI (activities, adapters, dialogs, custom views, extensions, helpers, a Room database) and Compose components under `compose/` (theme, settings, lists, dialogs, bottom sheets). Resources are in `src/main/res/`, with about 100 translated `values-*` folders. |
| `credits/` | The credits module (minSdk 24): Compose and Material 3 only. Credits model and loader, the screens, and the design tokens for Compose. Exposed by `:commons` through `api(project(":credits"))`. |
| `samples/` | The samples app. |
| `gradle/` | The version catalog, `klaver-app.gradle` and `klaver-credits.gradle` (scripts the apps apply), and `credits/` (license catalog, license texts, shared overrides, per-project components). |
| `docs/` | `credits.md` (credits screen and license check), this file. |

## Conventions

- Kotlin with JVM target 17. Match the style of the surrounding code. Compose code follows the Compose detekt rules.
- Views-based screens and Compose screens coexist: add to the side the surrounding feature already uses.
- Design tokens are XML resources named `ardoise_*` in `commons/src/main/res/values/`. Reuse a token before you add a
  value. Their Compose counterparts live in `commons/.../compose/theme/ardoise/` and in `:credits`.
- Strings: add the English text in `values/strings.xml`, translations in `values-<lang>/`. Never hard-code
  user-visible text.
- Add dependencies sparingly: each one ships in every app and needs an identified license.
- Do not break the public API (classes, extensions, resource names, styles, attributes) without updating the apps that
  use it, or keep a compatible alternative.
- Commits, code comments, and identifiers are in English.
- Third-party code, fonts, icons, and dependencies: read [credits.md](credits.md) first. The build fails when a shipped
  component has no identified license.
