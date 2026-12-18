# Klaver Commons

Klaver Commons is the shared Android library behind the Klaver apps. It provides the base activities, settings screens,
dialogs and views the apps have in common, plus the app's design tokens as XML resources and Compose components.

## Features

- Base activities for views-based and Compose screens, splash screen, app lock (PIN, pattern, biometrics), appearance
  and customization screens.
- About 30 dialogs: confirmation, file and storage pickers, color pickers, rename, properties, permissions, and others.
- Settings components in views and in Compose (groups, rows, switches, radio dialogs).
- Custom views (text, buttons, spinners, fast scroller, breadcrumbs, bottom action menus) and layout managers.
- The app's design tokens (colors, dimensions, type scale, shapes, themes) as XML resources, with Compose
  counterparts and the Figtree font.
- A "Credits and licenses" screen that lists every component an app ships, with its license text offline. A Gradle
  script generates the list from the APK classpath and fails the build when a component has no identified license.
- A Room database for contacts, helpers for files, dates, permissions and blocked numbers, and Kotlin extensions.
- Translations in about 100 languages.

The `:credits` module (Compose and Material 3 only, minSdk 24) holds the credits screen and the Compose design tokens.
Apps that do not use `:commons` can depend on it alone.

## Building

See [docs/DEVELOPMENT.md](docs/DEVELOPMENT.md) for prerequisites, Gradle tasks, the samples app, and how an app
consumes the library.

## License

Klaver Commons is released under the GNU General Public License v3.0, see [LICENSE](LICENSE).

It is a modified version of [Fossify Commons](https://github.com/FossifyOrg/Commons), itself derived from
[Simple Commons](https://github.com/SimpleMobileTools/Simple-Commons) by Simple Mobile Tools.

- Copyright © 2026 Klaver
- Copyright © 2023–2026 the authors of Fossify Commons
- Copyright © 2016–2023 Simple Mobile Tools and the authors of Simple Commons

## Credits

[docs/credits.md](docs/credits.md) explains the credits screen and the license check. Every Klaver app shows the
screen under Settings › Credits and licenses.
