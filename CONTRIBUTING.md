# Contributing to Tasks

Thanks for wanting to help. Tasks is a small, personal app with two promises: **your tasks never leave your phone**, and **it stays simple**. So the bar is: keep it private, keep it offline, keep it calm, and keep the README true.

## Ways to help

- **Report a bug** with the [bug report form](https://github.com/warwickbuilds/tasks/issues/new?template=bug_report.yml). Say which version (Settings → Updates), which phone and Android version, and the steps to make it happen.
- **Suggest an idea** with the [feature request form](https://github.com/warwickbuilds/tasks/issues/new?template=feature_request.yml). Check [Future enhancements](README.md#future-enhancements) first; it may already be planned.
- **Send a pull request.** For anything bigger than a small fix, open an issue first so we can agree on the approach before you spend time on it.
- **Security problems** go through [SECURITY.md](SECURITY.md), never a public issue.

## Ground rules

These are the app's standing rules. A PR that breaks one will be asked to change.

1. **Local-first, zero data collection.** No analytics, crash reporting, cloud sync, accounts, ads, AI or background network calls. The only permitted network call is the manual **Settings → Check for updates** request to GitHub Releases in `lib/UpdateChecker.kt` (enforced by `NetworkGuardTest`).
2. **Deliberately simple.** A task is a title, an optional Markdown description and an optional due date. No counts, badges or summaries anywhere in the UI.
3. **Rules live in `:core`.** Grouping, parsing, Markdown, backup and version logic go in the plain-Kotlin `core` module with unit tests. Android code stays thin.
4. **One way into the database.** All reads and writes go through `TaskRepository`, which refreshes the widgets after every write.
5. **Never lose data.** Schema changes need a Room migration (never destructive migration), and new tables must be added to the backup.
6. **Minimal permissions.** A new Android permission needs a very good reason, has to be added to the CI permission check, and must be listed in the README and [PRIVACY.md](PRIVACY.md).
7. **Every PR updates `README.md`** in the same PR: status, features, the changelog row, the version and dependency table if they change, architecture, security and privacy, maintenance steps and future enhancements. See [CLAUDE.md](CLAUDE.md).

## Setting up

You need JDK 17 and the Android SDK (Android Studio is easiest), and an Android 8.0+ phone or emulator.

```bash
git clone https://github.com/warwickbuilds/tasks.git
cd tasks
./gradlew :app:installDebug   # builds and installs on a connected phone
```

No Android SDK? `./gradlew -PcoreOnly=true :core:test` runs all the rule tests with just a JDK.

## Before you open a pull request

Run all checks. CI runs the same ones on every pull request, plus a permission check on the built APK.

```bash
./gradlew :core:test :app:testDebugUnitTest :app:lintDebug :app:assembleDebug
```

- Put logic in `core/` with a test in `core/src/test`.
- Changing the database? Bump the Room version and add a `Migration`. Read the README's [Maintenance](README.md#maintenance) notes.
- Adding a library? Make sure it doesn't add network access, tracking, Google Play services or new permissions, and add it to the dependency table in the README.
- Keep pull requests focused: one change per PR is easier to review and release.
- Fill in the pull request template, including screenshots (light and dark, with made-up tasks) for anything visual.

## Releases

Only the maintainer makes releases. `appVersion` in `gradle.properties` is bumped in a PR, and a tagged release builds the signed APK with GitHub Actions. See [Releases](README.md#releases).

## Code of conduct

Everyone taking part is expected to follow the [Code of Conduct](CODE_OF_CONDUCT.md).

## License

By contributing, you agree that your contributions are licensed under the [MIT License](LICENSE).
