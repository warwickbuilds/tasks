## What this changes

<!-- What does this PR do, and why? Link the issue if there is one (Fixes #123). -->

## Screenshots

<!-- For anything visual: before and after, light and dark. Made-up tasks only. Delete this section if nothing on screen changes. -->

## Checklist

- [ ] `./gradlew :core:test :app:testDebugUnitTest :app:lintDebug :app:assembleDebug` passes
- [ ] `README.md` is updated: status, features, a changelog row, versions, architecture, security and privacy, maintenance and future enhancements, wherever this change touches them
- [ ] `appVersion` bumped in `gradle.properties` if this is going into a release
- [ ] Database change? Room version bumped with a `Migration` (no destructive migration), and the backup still covers every table
- [ ] Still local-only: no new network calls, permissions, analytics or tracking
- [ ] No counts, badges or summaries added to the UI
- [ ] No keystores, passwords or real personal data committed
