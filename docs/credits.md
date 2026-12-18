# Credits and licenses

Every Klaver app has a **Settings › Credits and licenses** screen with the same UI. It shows the copyright notice of
the app, where it comes from, its license (full text, offline), its source code, and every component it ships with
its license and notice. Each app has its own list, generated from what its APK actually contains, and the build fails
when a component has no identified license.

This page is the integration guide: what exists, how to add the screen to an app, the license rules, and a checklist.

## How it works

| Piece | Where | Role |
|---|---|---|
| `klaver-credits.gradle` | `commons/gradle/` | Gradle script applied by the app. For each variant, task `generate<Variant>Credits`: reads the runtime classpath, the POMs, the jars and aars, and the config folders; writes the assets `credits/…`; fails on any license problem. Runs before every build of the variant. |
| License catalog | `commons/gradle/credits/license-catalog.json`, `licenses/*.txt` | The accepted licenses (SPDX ids), how POMs name them, their full texts (shipped offline), which need a copyright notice, which are incompatible with the GPL. Also the AARs whose native libraries Commons reviewed for every app. |
| Shared overrides | `commons/gradle/credits/shared/` | Overrides of Maven modules any app may ship, applied to every app (no error when an app doesn't ship the module): upstream NOTICE files missing from the artifacts (Kotlin, kotlinx.coroutines, kotlinx.serialization, FreeMarker, JJWT), the author of `viewbinding`. |
| Commons components | `commons/gradle/credits/projects/<project>/` | What `:commons` and `:credits` ship beyond Maven (Fossify Commons, Accompanist code, Figtree, Material Symbols) and their overrides of Maven modules (Glide, Reprint, PatternLockView…). Added automatically when the project is in the classpath. |
| App config | `<repo>/credits/` | `app.json` (app license, source URL, copyright lines), `libraries/*.json` (components and overrides), `notices/*.txt`, optional `licenses/` (a license missing from the catalog). |
| Module `:credits` | `commons/credits/` | Compose + Material 3 only. Model (`CreditsInfo`…), `CreditsLoader` (reads the assets), the screens (`CreditsNavigation`, `CreditsScreen`, `CreditsTextScreen`), `BaseCreditsActivity` and `CreditsTheme` for apps without Commons, and the shared Compose foundation the screen is drawn with (design tokens, `ArdoiseColors`, typography + Figtree, `ArdoiseListGroup/Row/Divider`, selection controls, progress, top bar colors). `:commons` exposes it with `api(project(":credits"))`: same packages as before, one implementation for every app. |
| `CreditsActivity` | `:commons` | The screen in apps using Commons (`AppThemeSurface`). Content: `Application` if it is a `CreditsProvider` (Notes), else the generated assets. |
| Settings row | `:commons`, `res/layout/item_settings_credits.xml` | The last group of a settings screen made of views, + `BaseSimpleActivity.setupCreditsSettingsEntry(root)`. |

Generated assets (`build/generated/klaverCredits/<variant>/credits/`): `credits.json`, `app-license.txt`,
`licenses/<SPDX>.txt`, `notices/<component>.txt`. Report for the review: `app/build/reports/klaver-credits/<variant>.txt`
(each row of the screen with its Maven modules).

What the generator does with the classpath:

- every Maven module of the variant's runtime classpath is listed (a module without files, like a BOM, is skipped);
- name, website, author and licenses come from its POM, then its parent POMs; POM licenses are mapped to catalog ids by
  name or URL;
- modules of the same Maven group, author and licenses are one row (`androidx.compose.ui`, 9 modules), unless an
  override gives them a `name` (then they are grouped under it, across groups: `Reprint`);
- NOTICE, LICENSE, COPYING, COPYRIGHT files of the jar, the aar and the `classes.jar` / `libs/*.jar` inside it become
  the notice of the row (Apache-2.0 §4(d), copyright lines of MIT/BSD, bundled code like the commons-codec inside
  ez-vcard). A file that is only the text of a catalog license is dropped (the license text is shown anyway);
- a NOTICE that is only in the upstream repository is added by an override (`shared/` when any app may ship the
  module, else the app's `credits/`);
- `jni/*.so` in an aar must be reviewed (see below).

POMs are downloaded once by Gradle (Gradle module metadata makes it skip them for compilation), then read from the
Gradle cache: the first build after adding or bumping a dependency must be online, later builds work `--offline`.

## Add the screen to an app

### 1. Apply the script

At the end of `app/build.gradle.kts`, after the android block (and after `klaver-app.gradle` if the app applies it):

```kotlin
// Credits and licenses: assets of the screen, build check of the licenses (commons/docs/credits.md)
apply(from = "../../commons/gradle/klaver-credits.gradle")
```

The config folder is `<repo>/credits/`. A project whose repository root is not the parent of the app module can set
`extra["klaverCreditsDir"] = "path"` (relative to the module) before `apply` (the Commons samples do).

### 2. `credits/app.json`

```json
{
  "license": "GPL-3.0-only",
  "licenseFile": "LICENSE",
  "sourceUrl": "https://github.com/klaver-apps/messages",
  "copyright": [
    "Copyright © 2026 Klaver",
    "Copyright © 2021–2026 the authors of Fossify Messages",
    "Copyright © 2020–2023 Simple Mobile Tools and the authors of Simple SMS Messenger"
  ],
  "origin": "Messages is a fork of Fossify Messages, itself based on Simple SMS Messenger by Simple Mobile Tools.",
  "nativeLibsReviewed": []
}
```

- `license`: SPDX id from the catalog. Fossify forks and Purr: `GPL-3.0-only`. Weather: `LGPL-3.0-only`.
- `licenseFile`: the full text shown as the app license, relative to the repository root (the app's `LICENSE`).
  Without it, the catalog text is used. A list gives the parts of the text in order, each a file of the repository or
  a license id of the catalog; every part after the first is shown under a title (its file name or license name).
  Weather: `["LICENSE", "LICENSE_ADDITIONAL", "GPL-3.0-only"]`: its LGPL (the repository's `LICENSE` is the LGPL
  alone), the additional terms of Breezy Weather (trademarks, origin of modified versions), then the GPL the LGPL
  incorporates.
- `sourceUrl`: `https://github.com/klaver-apps/<calendar|clock|contacts|files|launcher|messages|phone|voice-recorder|purr|weather>`.
  Empty: no "Source code" row.
- `copyright`: legal lines, not translated. Keep every upstream holder (see rules). Dates from the git history
  (`git log --reverse --format='%ad %an' --date=short`, `git log --author=… --format=%ad --date=format:%Y | sort -u`).
- `origin`: English fallback of the origin sentence. The translated one is the string `credits_app_origin` of the app
  (step 4).
  An app that is not a fork (Purr) sets `"origin": ""` and skips step 4: the screen shows no origin sentence.
- `nativeLibsReviewed`: aars of this app whose native libraries were reviewed (step 3).

### 3. Generate, read the errors, add entries

```bash
# JAVA_HOME must point to a JDK with a Java compiler (e.g. the JDK bundled with Android Studio)
./gradlew :app:generateFossDebugCredits      # variant name: check the flavors of the app (no flavor: generateDebugCredits)
cat app/build/reports/klaver-credits/fossDebug.txt
```

Each error says what to add. Typical cases, in `credits/libraries/<name>.json` (AboutLibraries format, plus our fields
`notice`, `pinned`, `optional`; `description` is for the reader of the file):

**Origin of a Fossify fork** (custom component: `uniqueId` ends with `:custom`; `pinned` puts it first, lowest first):

```json
{
  "uniqueId": "org.fossify.messages:custom",
  "name": "Fossify Messages",
  "developers": [{ "name": "Fossify, Simple Mobile Tools and contributors" }],
  "website": "https://github.com/FossifyOrg/Messages",
  "licenses": ["GPL-3.0-only"],
  "notice": "notices/fossify_messages.txt",
  "pinned": 1
}
```

with `credits/notices/fossify_messages.txt` saying what the app is a modified version of, by whom, under which license.
Fossify Commons is already listed by Commons (`pinned: 2`).

**Font or icons** (Figtree and Material Symbols come with Commons / `:credits`; an app's own font):

```json
{
  "uniqueId": "font.asap:custom",
  "name": "Asap",
  "developers": [{ "name": "The Asap Project Authors" }],
  "website": "https://github.com/Omnibus-Type/Asap",
  "licenses": ["OFL-1.1"],
  "notice": "notices/asap.txt"
}
```

OFL needs the font's copyright line (and Reserved Font Names) in the notice, from the font's `OFL.txt`.

**Native library bundled in an aar** (the build stops on `… ships native libraries`): find what the `.so` files are built
from (the library's README, build scripts, `git` of the wrapper), add one custom entry per third-party library inside
(e.g. LAME in TAndroidLame), then list the aar in `nativeLibsReviewed`:

```json
{
  "uniqueId": "lame:custom",
  "name": "LAME",
  "developers": [{ "name": "The LAME Project" }],
  "website": "https://lame.sourceforge.io",
  "description": "Built into libtandroidlame.so of com.github.naman14:TAndroidLame.",
  "licenses": ["LGPL-2.0-or-later"],
  "notice": "notices/lame.txt"
}
```

(`LGPL-2.0-or-later` is in the catalog; Voice-Recorder ships LAME's own `COPYING` as its text, see "License catalog".)

**License override** (POM without license, wrong license, missing copyright line): same `uniqueId` as the Maven module
(`group:artifact`), or `group:*` / `group*:*` for several modules; the fields given replace the POM's:

```json
{
  "uniqueId": "org.fossify:IndicatorFastScroll",
  "name": "IndicatorFastScroll",
  "developers": [{ "name": "Reddit, Fossify" }],
  "website": "https://github.com/FossifyOrg/IndicatorFastScroll",
  "description": "JitPack POM without license. MIT per the LICENSE of the repository.",
  "licenses": ["MIT"],
  "notice": "notices/indicator_fast_scroll.txt"
}
```

Always check the license in the library's repository (LICENSE file, README) at the version used, never guess from the
name. Put the source of the information in `description`.

**NOTICE in the repository, not in the jar** (Apache-2.0 §4(d)): an override with only a `notice` adds it (name, author
and licenses stay the POM's). The text is the verbatim upstream NOTICE at the tag of the version used (tag and commit
in `description`). When the NOTICE changes with the versions, `notice` maps versions (`*` allowed) to files; a version
not listed fails the build, so a bump means reading the NOTICE at the new tag and adding it:

```json
{
  "uniqueId": "org.jetbrains.kotlinx:kotlinx-coroutines-*",
  "description": "Adds the NOTICE of the repository (license/NOTICE.txt) … at tags 1.9.0 (d8d6f8f3) and 1.11.0 (8564f657).",
  "notice": { "1.9.0": "notices/kotlinx_coroutines_1.9.0.txt", "1.11.0": "notices/kotlinx_coroutines_1.11.0.txt" }
}
```

A module any app may ship goes in `commons/gradle/credits/shared/` (every app picks it up at its next build); an app's
own override of the same module wins field by field (its `notice` replaces the shared one). An override that matches no module fails the build (the
dependency was removed): delete it, or set `"optional": true` if another variant uses it.

**Copied or adapted code** (grep the sources: `grep -rniE "copyright|licensed under|SPDX|copied from|based on|adapted from|taken from|ported from|github.com/" app/src`):
a custom entry naming the project, its license and a notice with its copyright line and what file was adapted
(Messages: `Compressor` for `helpers/ImageCompressor.kt`). Snippets from Stack Overflow are CC BY-SA: keep the link in
the source; credit them only if they are substantial (ask).

**Something else bundled** (models, sounds, images from a third party): custom entry, same as a font.

### 4. Origin sentence, translated

In `app/src/main/res/values/strings.xml` and `values-fr/strings.xml`:

```xml
<string name="credits_app_origin">Messages is a fork of Fossify Messages, itself based on Simple SMS Messenger by Simple Mobile Tools.</string>
```

(The `:credits` module declares it empty; the app's value overrides it.)

### 5. Settings entry

**Settings made of views** (most Fossify forks): include the row as the **last** group of the settings column, then
wire it once (`onCreate`):

```xml
<!-- Credits and licenses: last group, the same in every app (commons/docs/credits.md) -->
<include layout="@layout/item_settings_credits" />
```

```kotlin
setupCreditsSettingsEntry(binding.root)
```

The row uses `Widget.Ardoise.SettingsGroup.Divided`, `SettingsHolderTextViewOneLinerStyle` and
`@string/credits_and_licenses`, with `ardoise_space_6` above it. `updateTextColors(…)` of the settings screen colors it
like the other rows, as long as the include is inside the view passed to it.

**Calendar, Launcher, Compose settings**: build the row the app's own way (same label `R.string.credits_and_licenses`,
last group), and open the screen with `startCreditsActivity()` (any `BaseSimpleActivity`) or
`startActivity(Intent(context, CreditsActivity::class.java))`.

No Kotlin is needed in the `Application`: `KlaverApp` apps (Contacts, Launcher, Phone, Voice-Recorder) work as is.
An app may still implement `CreditsProvider` to build `CreditsInfo` itself (Notes does).

### 6. Build, check, install

```bash
./gradlew assembleFossDebug          # runs generateFossDebugCredits; fails on a license problem
./gradlew --stop
adb -s <serial> install -r app/build/outputs/apk/foss/debug/<apk>
```

Then on the phone: Settings › Credits and licenses (last row) → the app block (name, copyright, origin, free software
sentence), the license row opens the full GPL, the source code row opens the browser, a component opens its author,
website, license, modules, notice and license texts; back returns to the list.

## Apps without Commons (Weather, Purr)

They depend on the `:credits` module only (Compose + Material 3, kotlinx-serialization-json; no Room, Glide, AppCompat).

1. Dependency, through the Commons composite build like the other apps, substituting only the module:

   ```kotlin
   // settings.gradle.kts
   includeBuild("../commons") {
       dependencySubstitution {
           substitute(module("com.klaver:credits")).using(project(":credits"))
       }
   }
   // app/build.gradle.kts
   implementation("com.klaver:credits:1.0.0")
   ```

   An included build must use the **same Android Gradle Plugin version** as the app (AGP refuses two versions in one
   build). Commons, Weather and Purr are on AGP 9.5.0: keep them aligned when bumping one, or publish the module
   instead (`cd ../commons && ./gradlew :credits:publishToMavenLocal -PVERSION=1.0.0`, `mavenLocal()` in the
   repositories, no `includeBuild`). Either way, the generator treats `com.klaver:*` as Klaver code and adds the
   components of `projects/credits/` (Figtree, Material Symbols).

   `:credits` has its own `minSdk` (24, Weather's), lower than the rest of Commons (`app-build-minimumSDK`, 36):
   the manifest merger refuses a library whose `minSdk` is above the app's (Purr: 30). Lint (`NewApi`) checks the
   module's code against it: keep `./gradlew :credits:lintDebug` passing when changing the module.

   The composite build shares `commons/credits/build/` with every app that includes Commons: two Gradle builds at
   the same time (one per app) can corrupt its Kotlin caches (`Failed to create MD5 hash … source-to-output.tab`).
   Run one build at a time.

2. The activity, in the app (declared in the manifest, `exported="false"`):

   ```kotlin
   class CreditsActivity : BaseCreditsActivity() {
       @Composable
       override fun Theme(content: @Composable () -> Unit) {
           val dark = isSystemInDarkTheme()
           AppTheme(darkTheme = dark) {          // the app's own MaterialTheme
               CreditsTheme(ArdoiseColors.fromColorScheme(MaterialTheme.colorScheme, isDark = dark), content)
           }
       }
   }
   ```

   `CreditsTheme` sets Figtree, the type scale, shapes and Material 3 mapping of the design tokens, and the colors taken
   from the app's color scheme (`background` → bg, `surfaceContainer` → groups, `onBackground` → ink,
   `onSurfaceVariant` → secondary ink, `outlineVariant` → lines, `primary` → accent). Weather's `BreezyWeatherTheme`
   already follows the design tokens: the screen is identical to the commons apps. Purr's own scheme gives the
   same structure in its colors; check that its `surfaceContainer` differs from `background` (else groups don't stand
   out) and that `onSurfaceVariant` is readable on it, in light and dark. A scheme that only sets a few roles leaves
   the others at the Material 3 defaults (purple): `surfaceContainerHighest` is the track of the loading indicator,
   so set it from the app's tokens (Purr: `colorScheme.copy(surfaceContainerHigh = …, surfaceContainerHighest = …)`).

3. Apply `klaver-credits.gradle` and fill `credits/` as above. Settings row: build it the app's way, last group, label
   from `R.string.klaver_credits_title` (`com.klaver.credits.R`). Weather replaced the AboutLibraries plugin and
   Breezy's dependencies screen with this; its `credits/` holds the former `config-fork/libraries` entries (checked
   against their repositories), the licenses only it ships (`credits/licenses/`: EUPL-1.2, Unicode-3.0, FTL, curl, ICU…)
   and one entry per library built into the native library of MapLibre.

## License rules to respect

- **Keep every copyright and attribution notice** of the upstream projects: Fossify app and Fossify Commons, Simple
  Mobile Tools (Tibor Kaputa) for the forks, the authors of any copied code. The forks have no explicit copyright
  line upstream: name the projects and their authors with the years of the git history.
- **GPL v3 (§4–6, §5(d))**: the app shows its notice (copyright, no warranty, license) — the screen's first block —
  ships the full license text and gives the source. A modified version says it is modified (origin sentence and the
  notice of the origin entry). Every component must be GPL-compatible: the build fails on a component whose only
  license has `gplCompatible: false` in the catalog.
- **LGPL v3** (Weather; LGPL libraries): ship the LGPL and the GPL texts (the catalog's `LGPL-3.0-only.txt` holds both;
  an LGPL app whose `LICENSE` is the LGPL alone lists `GPL-3.0-only` in `licenseFile`, plus its additional terms if it
  has some) and keep the LGPL part replaceable (dynamic linking for native code). An LGPL app ships no GPL-only
  component: the APK as a whole would then be GPL (the build fails).
- **Apache 2.0 §4**: license text + the NOTICE file of the component, when it has one (extracted automatically from the
  jar/aar; add it by hand in an override when the NOTICE is only in the repository, `shared/` for common modules).
  AndroidX and Material Components have no repository-wide NOTICE: the few modules that need one ship it in their jar.
- **MIT, BSD, ISC, OFL** (and in Weather: Unicode, ICU, curl, FTL, HarfBuzz's MIT variant): the copyright line must ship with the license text. The catalog marks them
  `needsCopyright`: the build fails when no notice of the component contains a copyright line.
- **OFL 1.1** fonts: copyright line and Reserved Font Names in the notice; don't sell the font alone.
- **CC BY / attribution licenses** (images, sounds): author, title, link and license in the entry.
- Never invent a license or a copyright holder: read the repository. Record the source in `description`.

## What the build check enforces

`generate<Variant>Credits` (and so every `assemble`/`install` of the variant) fails when:

- a shipped Maven module has no license in its POM chain and no override;
- a POM license is not recognised by the catalog (name or URL);
- an override or custom entry uses a license id that is not in the catalog;
- a license marked `needsCopyright` has no notice containing "Copyright", "(c)" or "©";
- an aar ships `jni/*.so` and is listed neither in the app's `nativeLibsReviewed` nor in the catalog's;
- `nativeLibsReviewed` lists an aar that ships no native library, an override matches no module, a `notice` file is
  missing, a `notice` by version has no entry for the version shipped, `app.json` is missing, or the app license is not
  in the catalog;
- the app is GPL/LGPL and a component is licensed only under licenses marked `gplCompatible: false`;
- the app is LGPL and a component is licensed only under the GPL (`GPL-*`, except the classpath exception).

It does not detect: code copied into the sources, assets or native code built into the app itself, a wrong license
in a POM, upstream copyright lines. Those are the manual steps of the checklist.

## License catalog

Add a license to `commons/gradle/credits/license-catalog.json` only after reading it: SPDX id as key, `name`, `url`,
`match.names` / `match.urls` (POM spellings), `needsCopyright`, `gplCompatible`, and its official text in
`licenses/<id>.txt` (from spdx.org or the license steward; `text` names another file when two ids share a text, as
`GPL-3.0-or-later`). A license specific to one app can instead go in `<repo>/credits/licenses/<id>.json` + `<id>.txt`
(same fields). An app may redefine a catalog license this way: its definition wins in that app (Calendar keeps
`CC-BY-SA-3.0` GPL-compatible for its holiday data, an aggregate; the catalog says no). Then run the generation of every
app that uses it.

POM matching takes the first catalog license whose URL or normalized name matches: never give an `-or-later` license a
spelling or URL that also names the `-only` one (`GPLv3+` normalizes to `GPLv3`); its `url` is the SPDX page.

## Checklist per app

1. Read the app's `build.gradle.kts` and its contributor docs; check the variant names (`productFlavors`).
2. Apply `klaver-credits.gradle`; write `credits/app.json` (license, `licenseFile`, source URL, copyright lines from
   the git history and the upstream projects).
3. Add the origin entry (`pinned: 1`) with its notice; `credits_app_origin` in `values` and `values-fr`.
4. Grep the sources for copied code and license headers; grep `assets/`, `res/raw`, `res/font` for third-party files;
   add an entry for each.
5. Run `generate<Variant>Credits`; fix every error with overrides checked against the repositories; review native
   libraries; read the report (names, authors, licenses, notices).
6. Settings: include `item_settings_credits` as the last group (or the app's own row) and wire it.
7. Build every flavor that is distributed (`assembleFossRelease` too if R8 is on: the screen only reads assets),
   install the debug APK, check the screen on the phone (list above).
8. Write down the components count, the manual entries and anything uncertain (in the commit message or pull request).

## Lessons from the first ten apps

What the integrations of Messages, Calendar, Clock, Contacts, Files, Launcher, Phone, Voice-Recorder, Purr and Weather
taught. Check each point when adding the screen to an app or a dependency to Commons.

**Sources and dates**

- A shallow clone has no history: `git fetch --unshallow` (or clone the upstream) before dating copyright lines.
  Date the upstream holders from the upstream history (first and last commit of the project or of the author), not
  from the fork.
- An "inspired by" / "ported from" comment is copied code until proven otherwise: find the upstream file and the date
  of the copy (`git log -S` in the fork), then read the upstream license at that date. It may have changed since
  (Phone: call_manage was MIT when Simple Dialer took `CallManager`, GPL v3 later; Files: Amaze was GPL v3 or later).
- Code copied from a library's extras or samples is not covered by the library's entry: its own custom entry (Clock:
  `RuntimeTypeAdapterFactory` of gson extras; Files: the GestureViews sample).
- Data generated by a script kept outside the APK: credit the data with its license, not the script (Calendar: the
  holiday `.ics` of date-holidays are CC BY-SA 3.0; its ISC code is not shipped). Note the generator and data version.
- Brand logos and images of unknown origin: don't guess a license, list them as open questions for the maintainer.
- Audit the assets added by the fork's own commits, not only the upstream ones: `git log --diff-filter=AM --name-only
  <fork point>..HEAD -- '*/res/*' '*/assets/*'` and read each commit and file header. A converted asset
  can carry no attribution at all (Weather: its animated weather icons were Meteocons 2.0.0, MIT, converted to
  vector drawables with only "Generated from the dashboard weather icons"; found by hashing the source SVGs against
  the upstream tags).

**Licenses and notices**

- NOTICE in the repository but not in the jar: look for `NOTICE*` anywhere in the repository at the tag used
  (`git ls-tree -r --name-only <tag> | grep -i notice`; Kotlin and kotlinx keep it in `license/`, Reprint in
  `core/src/main/res/`), copy it verbatim, version by version (see "NOTICE in the repository"). Common modules go in
  `shared/`; Files adds Zip4j's. No NOTICE upstream is common too (EventBus, AudioRecordView, hiddenapibypass: their
  apps add the copyright line of the sources, which the Apache License doesn't require but helps the reader).
- A license or copyright stated only in the README (TAndroidLame, mmslib, Mihon) or in a `license/README.md` of
  third-party code (kotlin-stdlib: ThreeTen-BP under BSD-3-Clause, whose binary clause needs its text): quote it in
  `description` and ship the needed texts in the notice.
- `-or-later` licenses: the catalog has `GPL-3.0-or-later`, `LGPL-2.0-or-later`, `LGPL-2.1-or-later`; an app may still
  ship the text its component distributes (Voice-Recorder: LAME's `COPYING`). The app takes the code under the version
  of its own license.
- Native `.so`: review the binary, not only the build scripts. `strings -a lib.so | grep -iE 'copyright|version|lame'`,
  `readelf -d lib.so` (NEEDED libraries), `readelf -Ws` (symbols: was a part built in or not). One entry per
  third-party library inside. LGPL native code: keep it a separate shared library, say where its source is (repository
  and commit) and ship the full LGPL texts (and the GPL it refers to).
- Dependency checks: POM licenses can be wrong or missing (Glide, JitPack builds); jsr305's POM says Apache 2.0 but
  the JSR-305 sources are BSD and its `javax.annotation.concurrent` annotations are CC BY 2.5 (shared override
  `jsr305.json`; `CC-BY-2.5` is accepted in the catalog for that use only: attribution-only license on annotation types).

**Builds and commits**

- Bumping Commons can break an app's compilation: `:credits` exposes `androidx.activity` 1.12 (`api`), whose
  `ActivityResultLauncher` is annotated for nullness (Launcher had to stop passing a nullable permission).
- One Gradle build at a time on the machine (shared composite build, RAM): before a build,
  `if pgrep -fa '[g]radle-wrapper.jar|[G]radleWrapperMain'; then …wait (bounded loop)…; fi`, and `./gradlew --stop`
  after it. The brackets keep the pattern from matching the shell that runs it.
- When the tree has unrelated changes (other work in progress), stage only your own hunks (explicit paths; in a
  file shared with other changes, `git add -p`, or `git apply --cached` of a patch of your hunks), never `git add -A`,
  and check `git diff --cached` before committing.
