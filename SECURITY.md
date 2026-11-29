# Security policy

Tasks holds people's to-do lists and notes to themselves, which can be personal. Thank you for helping keep them private.

## Supported versions

Only the [latest release](https://github.com/warwickbuilds/tasks/releases/latest) gets fixes. Tasks never checks for updates in the background, so please tap **Settings → Check for updates** to make sure you're on the latest version before reporting.

| Version | Supported |
| --- | --- |
| Latest release | Yes |
| Anything older | No |

## Reporting a vulnerability

**Please don't open a public issue for a security problem.**

Use GitHub's private reporting instead: open the repo's [Security tab](https://github.com/warwickbuilds/tasks/security) and choose **Report a vulnerability**. Only the maintainer can see it.

Please include:

- The app version, phone model and Android version
- What the problem is and what someone could do with it
- Steps to reproduce it, or a proof of concept

**Never attach your real tasks or a real backup file.** Use made-up tasks.

You should hear back within a week. Once a fix is released, you'll be credited in the changelog if you'd like.

## What's in scope

Things we especially want to hear about:

- Any network request other than the manual **Settings → Check for updates** call to `api.github.com` in `app/src/main/kotlin/com/warwickbuilds/tasks/lib/UpdateChecker.kt`, any background network activity, or an update link that leads anywhere other than this repo's GitHub Releases
- Tasks ending up outside the app's private storage: logs, the clipboard, Android cloud backup or device transfer, or files nobody asked to export
- Another app reading or changing tasks through the widgets, the widget configuration screen or the `OPEN_TASK` / `QUICK_ADD` intents
- A crafted backup file that corrupts data, crashes the app or does anything other than add tasks on import
- Links in Markdown descriptions opening without a tap, or opening something other than what the text shows
- Release APKs that aren't signed with the published certificate
- Anything in the GitHub Actions workflows that could expose the signing secrets

Out of scope: attacks that need a rooted or already compromised phone, and what anyone holding your unlocked phone can see (including the home-screen widgets, which show task titles and, for the Task widget, a whole description).

## How the project keeps secrets out of the repo

- **There are no app secrets.** Tasks has no servers, API keys or accounts.
- **The release signing key is never committed.** `*.jks`, `*.keystore`, `*.p12`, `*.p8`, `*.key`, `*.pem` and `keystore.txt` are in `.gitignore`. The keystore only lives in GitHub Actions secrets (`ANDROID_KEYSTORE_BASE64` and friends) and in the maintainer's offline backups.
- **Release builds check their own signature.** When `ANDROID_CERT_SHA256` is set, the workflow refuses to publish an APK signed with any other key.
- Pull request builds from forks get no secrets and are signed with a throwaway debug key, so they can't be installed over a real release.

## Checking a download

Every release is signed with the same key. Its certificate SHA-256 is:

```
991af7bdfffb26604ac2b945861adff77f8778a7ec9d6820b094770fdd6b8c15
```

Check an APK with `apksigner verify --print-certs tasks-<version>.apk` (Android SDK build tools) and compare the `SHA-256 digest` line. Check its permissions with `aapt2 dump permissions tasks-<version>.apk`: only `INTERNET` (for the manual update check), plus `WAKE_LOCK` and `RECEIVE_BOOT_COMPLETED` for widget updates, are requested.

The full security notes are in the README under [Security and privacy](README.md#security-and-privacy). The privacy policy is [PRIVACY.md](PRIVACY.md).
