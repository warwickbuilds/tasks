<p align="center">
  <img src="docs/banner.svg" width="100%" alt="Tasks: a calm, simple to-do list that stays on your phone. No account, no tracking, open source" />
</p>

<p align="center">
  <a href="https://github.com/warwickbuilds/tasks/releases/latest"><img src="https://img.shields.io/github/v/release/warwickbuilds/tasks?style=for-the-badge&label=Latest&logo=github" alt="Latest release" /></a>
  <a href="https://github.com/warwickbuilds/tasks/releases"><img src="https://img.shields.io/github/downloads/warwickbuilds/tasks/total?style=for-the-badge&label=Downloads&logo=android&logoColor=white" alt="Total downloads" /></a>
  <a href="LICENSE"><img src="https://img.shields.io/github/license/warwickbuilds/tasks?style=for-the-badge&label=License" alt="MIT License" /></a>
</p>

<p align="center">
  <img src="https://img.shields.io/badge/tasks-100%25%20on%20your%20phone-2F6B5A?style=flat-square&logo=android&logoColor=white" alt="Tasks stay on your phone" />
  <img src="https://img.shields.io/badge/account-not%20needed-2F6B5A?style=flat-square" alt="No account needed" />
  <img src="https://img.shields.io/badge/tracking%20%26%20analytics-zero-2F6B5A?style=flat-square" alt="Zero tracking" />
  <img src="https://img.shields.io/badge/ads-none-2F6B5A?style=flat-square" alt="No ads" />
  <img src="https://img.shields.io/badge/Google%20cloud%20backup-off-2F6B5A?style=flat-square" alt="Google cloud backup switched off" />
</p>

<p align="center">
  <a href="https://github.com/warwickbuilds/tasks/actions/workflows/ci.yml"><img src="https://img.shields.io/github/actions/workflow/status/warwickbuilds/tasks/ci.yml?branch=main&style=flat-square&label=CI&logo=githubactions&logoColor=white" alt="CI status" /></a>
  <a href="https://github.com/warwickbuilds/tasks/actions/workflows/android-release.yml"><img src="https://img.shields.io/github/actions/workflow/status/warwickbuilds/tasks/android-release.yml?style=flat-square&label=APK%20build&logo=android&logoColor=white" alt="APK build status" /></a>
  <img src="https://img.shields.io/badge/Android-8.0%2B-3DDC84?style=flat-square&logo=android&logoColor=white" alt="Android 8.0 and newer" />
  <img src="https://img.shields.io/badge/Kotlin-2.2-7F52FF?style=flat-square&logo=kotlin&logoColor=white" alt="Kotlin 2.2" />
  <img src="https://img.shields.io/badge/Jetpack%20Compose-Material%203-4285F4?style=flat-square&logo=jetpackcompose&logoColor=white" alt="Jetpack Compose, Material 3" />
  <a href="CONTRIBUTING.md"><img src="https://img.shields.io/badge/PRs-welcome-brightgreen?style=flat-square" alt="Pull requests welcome" /></a>
  <a href="https://github.com/warwickbuilds/tasks/commits/main"><img src="https://img.shields.io/github/last-commit/warwickbuilds/tasks?style=flat-square&label=Last%20commit" alt="Last commit" /></a>
</p>

<p align="center">
  <a href="https://github.com/warwickbuilds/tasks/releases/latest"><b>Download the latest APK</b></a> ·
  <a href="#install">Install guide</a> ·
  <a href="#what-it-does">Features</a> ·
  <a href="#privacy-first-by-design">Privacy</a> ·
  <a href="#for-developers">For developers</a> ·
  <a href="CONTRIBUTING.md">Contributing</a>
</p>

**Tasks is a deliberately simple, open-source to-do list for Android.** A task is a title, an optional Markdown description and an optional due date. Tags like **Today**, **Movies to watch** and **Books to read** group them, one tap switches between groups, and home-screen widgets show what's on for today or keep one task's notes in view.

Everything stays on your phone: no account, no login, no cloud, no ads, no analytics. The only network request Tasks can ever make is checking GitHub Releases when you tap **Settings → Check for updates**. Free and open source under the [MIT License](LICENSE), so anyone can check every claim on this page.

## Contents

- [Highlights](#highlights)
- [Privacy first, by design](#privacy-first-by-design)
- [What it does](#what-it-does)
- [Install](#install)
- [Getting started](#getting-started)
- [Your data and privacy](#your-data-and-privacy)
- [FAQ](#faq)
- [For developers](#for-developers): [tech stack](#tech-stack), [status](#status), [features in detail](#features), [changelog](#versions-and-changelog), [architecture](#architecture), [security and privacy](#security-and-privacy), [services](#services), [releases](#releases), [running it](#running-it), [maintenance](#maintenance), [future enhancements](#future-enhancements)
- [Contributing](#contributing), [security](#security), [license](#license) and [acknowledgements](#acknowledgements)

## Highlights

| | |
| --- | --- |
| 👉 **Swipe to sort your day** | Swipe right to put a task in Today, left to delete it, both with Undo. Tap the tick box when it's done. |
| ✅ **Just tasks** | A title, an optional Markdown description and an optional due date. No projects, priorities, streaks or productivity scores. |
| 🏷️ **Tags as groups** | **All**, **Due**, **Today**, then your own tags as chips. Tap to switch. No counts or badges, just the list. |
| ⚡ **Tag as you type** | `#books Dune` adds "Dune" tagged Books to read. New tags are made for you. |
| 📌 **Pin one task** | It sits on top with its description, and a widget can keep it on your home screen. |
| ☑️ **Tick lists inside tasks** | `- [ ]` checklists tick straight from the task, the pinned card and the Task widget. |
| 🏠 **Two widgets** | **Today** lists today's tasks with tick-to-complete and quick add. **Task** shows one task's whole description. |
| 🔒 **Private by design** | No account, no tracking, no cloud. Google backup is switched off. Your backup is a file you keep. |
| 🔍 **Open source** | MIT licensed. Read the code, build it yourself, check the APK's permissions and signature. |

## Privacy first, by design

Most to-do apps want an account, sync to their cloud and ship analytics. Tasks does none of that. There is no server, so there is nothing to collect, nothing to sell and nothing to breach.

| | Tasks | Typical to-do app |
| --- | --- | --- |
| Account or login | ❌ **Never** | Usually required |
| Cloud sync of your tasks | ❌ **Never** | On by default |
| Background network access | ❌ **None** (manual GitHub update check only) | Always |
| Ads, analytics, telemetry, crash reporting | ❌ **Zero** | Common |
| AI features that send your tasks somewhere | ❌ **None** | Increasingly common |
| Google cloud backup of your data | ❌ **Switched off on purpose** | Often on |
| Export your own data | ✅ **Readable JSON file you keep** | Sometimes |
| Source code you can audit | ✅ **Open source, MIT** | Rarely |

**What that means in practice**

- **Zero data collection.** No developer server, analytics, telemetry, crash reports, usage stats or advertising ID.
- **Works offline, update check on request only.** The only network code is an unauthenticated `GET` to GitHub's public releases API in `lib/UpdateChecker.kt`, made when you tap **Settings → Check for updates**. A unit test (`NetworkGuardTest`) fails the build if network code appears anywhere else.
- **No account, no identity.** The app never knows who you are.
- **Minimal permissions.** Internet (only for that update check), plus the two that Android's widget library needs to keep widgets fresh. CI fails if the APK asks for anything more.
- **Nothing in Google's cloud.** Android's automatic backup and device-to-device transfer are off, so your tasks never end up in a Google Drive backup.
- **Your data, your file.** Export everything to a plain JSON file whenever you like, and import it on any phone.
- **Transparent and auditable.** Every release is built by GitHub Actions from this repo and signed with one published certificate.

Read the short [Privacy policy](PRIVACY.md) and the technical [security notes](#security-and-privacy).

### Check it yourself

With the Android SDK build tools on a computer:

```bash
# Permissions: only INTERNET, WAKE_LOCK and RECEIVE_BOOT_COMPLETED
aapt2 dump permissions tasks-<version>.apk

# Signed with the published release certificate (see SECURITY.md)
apksigner verify --print-certs tasks-<version>.apk
```

On the phone: **Settings → Apps → Tasks → Mobile data & Wi-Fi** shows no background data, only the tiny update checks you asked for.

## What it does

- **Tasks, nothing else.** A title, plus an optional description in Markdown (headings, bold and italic, lists, checklists, links, code) and an optional due date shown as a quiet label.
- **Tags as groups.** Chips across the top: **All**, **Due**, **Today**, then your tags. Tap a chip to switch (swiping sideways still works on the pinned card or an empty part of the list). No counts, badges or summaries, just the list.
- **Swipe a task.** Swipe right to add it to **Today** (or take it out again), swipe left to delete it, both with Undo. Tap the round tick box to mark it done.
- **Tag as you type.** `#books Dune` adds "Dune" tagged Books to read. Unknown tags are created for you. Adding a task while you're in a tag gives it that tag.
- **Today, fresh every day.** Tasks tagged Today, plus anything due today or overdue. Each morning Today starts empty: the first time you open the app on a new day it offers to bring back yesterday's unfinished Today tasks (tick the ones you want). Tap the little calendar button on any task to put it in Today with one tap. Long-press the Today chip to **Clear Today** any time.
- **Pin one task.** It sits at the top of every group it belongs to, with its description, and first on the Today widget.
- **Tick lists inside tasks.** `- [ ]` checklist items in a description can be ticked straight from the task (and from a pinned task's card).
- **Home-screen widgets.** **Today** lists your Today tasks: tick them off right there (they stay, struck through, until the day ends), tap one to open it, tap the header or empty space to open **All** (newest first), or tap **+** to add one to Today. **Task** shows one task with its whole description, checklists you can tick included. When you add it you pick the task, or leave it on **Pinned task** to always show whatever you've pinned.
- **Backup to a file.** Export everything to a readable JSON file you keep, and import it on any phone.
- **Calm by default.** Soft sage green Material 3 theme that follows your phone's light or dark mode. Switch on **Match wallpaper colours** for Material You.

## Install

Tasks isn't on the Play Store (that would mean a Google developer account and policies it doesn't need). You install the signed APK straight from GitHub Releases.

1. On your Android phone (8.0 or newer), open the [latest release](https://github.com/warwickbuilds/tasks/releases/latest) and download `tasks-<version>.apk`.
2. Open it. Android asks whether your browser (or Files app) may install unknown apps: tap **Settings**, turn on **Allow from this source**, go back and tap **Install**. You only need to do this once.
3. **Play Protect** may say the app is unrecognised because it isn't from the Play Store. Tap **More details → Install anyway**.
4. Open Tasks. There's no sign-up.

**Updating:** Tasks never checks the network by itself. Tap **Settings → Check for updates** whenever you like, or press **Watch → Custom → Releases** on GitHub to be emailed. Installing a new APK over the old one keeps your tasks. Every release is signed with the same key; if Android ever says the app "conflicts with an existing package", **don't uninstall to get around it** (that deletes your tasks). Export a backup first.

Builds from pull requests are signed with a debug key and can't be installed over a release.

## Getting started

1. Tap **New task**, type a title and press Enter. Keep typing to add more. Add `#today` or `#books` to tag as you go.
2. Tap **Add details** (or tap a task, then the pencil) for the full editor: description with a Write/Preview toggle and a formatting toolbar, due date, pin and tags.
3. Swipe a task right to put it in Today, or left to delete it. Tap its tick box when it's done. Long-press it to pin it or change its tags.
4. Long-press your home screen, choose **Widgets → Tasks → Today** (or **Task** for one task's notes), and drop it where you like. The Task widget asks which task to show; long-press it later to change (Android 12+).
5. Go to **Settings → Export tasks** now and then, and keep the file somewhere safe.

Reinstalling or on a new phone? Go to **Settings → Import tasks** and pick your backup file. Importing adds to what's there; it never deletes anything.

## Your data and privacy

- **Nothing leaves your phone.** No servers, no accounts, no analytics, crash reporting, ads or tracking SDKs.
- **One network call, only when you ask.** **Settings → Check for updates** sends a single unauthenticated GET to `api.github.com` for this repo's latest release. It sends nothing about you or your tasks.
- **Uninstalling the app, or clearing its storage, deletes your tasks permanently.** Android's cloud backup is switched off on purpose and there's no Tasks cloud to recover from, so export a backup and keep it somewhere safe, ideally off the phone.
- **Backups are plain JSON**, readable in any text editor. They aren't encrypted, so keep them somewhere private.
- **Widgets are on your home screen.** Anyone holding your unlocked phone can see the tasks they show.
- The full details are in the [Privacy policy](PRIVACY.md).

## FAQ

**Why no sync between my phone and computer?**
Sync means an account, a server and a company holding your lists. Tasks is for the phone in your pocket. Export a backup file to move your tasks.

**Why no counts like "5 tasks left"?**
On purpose. Numbers turn a list into a scoreboard. Tasks shows what's there, and that's it.

**Does it remind me when something is due?**
Not yet. Due dates are a quiet label for now. Reminders are on the [future list](#future-enhancements).

**What happens if I lose my phone?**
Your tasks go with it, unless you've exported a backup. Import that file on your new phone.

**Why isn't it on the Play Store?**
It may be one day. For now GitHub Releases keeps it simple, free and transparent: the APK is built in public from this repo.

---

# For developers

Everything below is about how the app is built, released and maintained. `CLAUDE.md` has the standing rules for every PR, and [CONTRIBUTING.md](CONTRIBUTING.md) explains how to help.

## Tech stack

<p>
  <img src="https://img.shields.io/badge/Kotlin-7F52FF?style=flat-square&logo=kotlin&logoColor=white" alt="Kotlin" />
  <img src="https://img.shields.io/badge/Jetpack%20Compose-4285F4?style=flat-square&logo=jetpackcompose&logoColor=white" alt="Jetpack Compose" />
  <img src="https://img.shields.io/badge/Material%203-757575?style=flat-square&logo=materialdesign&logoColor=white" alt="Material 3" />
  <img src="https://img.shields.io/badge/Room%20(SQLite)-003B57?style=flat-square&logo=sqlite&logoColor=white" alt="Room on SQLite" />
  <img src="https://img.shields.io/badge/Gradle-02303A?style=flat-square&logo=gradle&logoColor=white" alt="Gradle" />
  <img src="https://img.shields.io/badge/JUnit%20%2B%20Robolectric-25A162?style=flat-square&logo=junit5&logoColor=white" alt="JUnit and Robolectric" />
  <img src="https://img.shields.io/badge/GitHub%20Actions-2088FF?style=flat-square&logo=githubactions&logoColor=white" alt="GitHub Actions" />
</p>

| Layer | What's used |
| --- | --- |
| App | Kotlin 2.2, Jetpack Compose with Material 3, Navigation Compose, `minSdk` 26 (Android 8.0), `targetSdk` 36 |
| Data | Room (SQLite) with three tables; SharedPreferences for a few settings |
| Rules | A plain-Kotlin `:core` module (grouping, `#tag` parsing, Markdown, backup, versions) with no Android code, so it tests in seconds on any JDK |
| Markdown | commonmark-java (+ task lists, strikethrough), drawn by the app's own Compose and Glance renderers |
| Widgets | Jetpack Glance (app widgets, Material 3) |
| Backup | kotlinx-serialization JSON through Android's file picker (Storage Access Framework) |
| Quality | JUnit (core rules), Robolectric (repository against a real Room database), Android lint, `NetworkGuardTest` |
| Releases | GitHub Actions builds an R8-shrunk APK, checks its permissions with `aapt2` and its certificate with `apksigner`, and publishes to GitHub Releases |

No Google Play services, Firebase or proprietary libraries, so the same build would suit F-Droid. Full versions are in [Dependencies](#dependencies).

## Developer contents

- [Tech stack](#tech-stack)
- [Status](#status)
- [Features](#features)
- [Versions and changelog](#versions-and-changelog)
- [Architecture](#architecture)
- [Security and privacy](#security-and-privacy)
- [Services](#services)
- [Releases](#releases)
- [Running it](#running-it)
- [Maintenance](#maintenance)
- [Future enhancements](#future-enhancements)
- [Contributing](#contributing), [Security](#security), [License](#license), [Acknowledgements](#acknowledgements)

## Status

Version **0.6.1**: line breaks in a description now show exactly where you typed them. 0.6.0: Today starts empty each day, ticked tasks stay struck through on the widget until the day ends, the widget opens All, a one-tap Today button on every task, and a morning offer to bring back yesterday's unfinished tasks. 0.5.1 let you tap a task's title or description to start editing it. 0.5.0 made the editor save as you type, with no Save button. Before that, 0.4.0 brought swipe gestures, tag chips that wrap so every tag is visible, and the Task widget fix. Everything in phase 1 of the plan, plus `#tag` typing, Clear Today and swiping between groups from phase 2, and a single-task widget.

| Area | State |
| --- | --- |
| Tasks: add, edit, delete with Undo, Markdown descriptions, due dates, pin | Done (PR #1) |
| Tags and groups: chips, swipe between groups, `#tag` quick add, Clear Today | Done (PR #1) |
| Group chips wrap so every tag is visible at once | Done (PR #6) |
| Task widget stays on its task after edits; compact Today widget rows | Done (PR #5) |
| Editor saves on its own as you type, no Save button | Done (PR #7) |
| Tap a task's title or description to edit it | Done (PR #8) |
| Today starts empty each day; ticked tasks stay on the widget until the day ends; widget opens All; one-tap Today button; offer to bring back yesterday's unfinished tasks | Done (PR #9) |
| Descriptions keep new lines and blank lines as typed | Done (PR #10) |
| Today widget with tick-to-complete and quick add | Done (PR #1) |
| Task widget showing one task's full description | Done (PR #2) |
| JSON export and import | Done (PR #1) |
| Manual update check and About | Done (PR #1) |
| Signed APKs on GitHub Releases | Done (v0.1.0, v0.2.0, v0.4.0, v0.5.0) |
| Swipe right to add to Today, swipe left to delete | Done (PR #4) |
| Open source polish: banner and badges, highlights, privacy comparison, FAQ, security policy, contributing guide, code of conduct, issue forms, PR template | Done (PR #3) |
| Screenshots in the README | Planned (made-up tasks only) |

## Features

| Area | What works |
| --- | --- |
| Task list | Compact group chips (All, Due, Today, your tags, **+** to add a tag) that wrap onto extra lines so every tag is visible at once, no sideways scrolling; swipe between groups; newest first (Due: soonest first); pinned card on top with its description; collapsed Done section with **Delete done** (asks first); tap to open, long-press for Pin, Tags and Delete; tick box to complete with Undo; a **Today button** (calendar icon) on each open task outside Today adds it to Today, or takes it out, in one tap with Undo; **swipe right** to add to Today (or remove from Today if it's tagged Today) with Undo; **swipe left** to delete with Undo (done tasks swipe left only; the pinned card doesn't swipe). Screen readers get Add to Today and Delete as actions |
| Quick add | Bottom sheet, Enter adds and stays open; `#tag` parsing with a live preview of the tags it'll get; the current group's tag is added; **Add details** opens the full editor |
| Task view | Title, due date, tags, rendered Markdown with tickable checklists, new lines and blank lines kept as typed, Mark done, pin, edit, delete. Tap the title or description to go straight into the editor with the cursor there (ticking a checklist item still just ticks it) |
| Editor | Full-screen, kept clear of the status bar, gesture bar and keyboard. Title (also takes `#tags`), Write/Preview, toolbar (heading, bold, italic, checklist, bullets, link, code), Enter continues lists, due date picker, pin, tag picker with new tags. **Saves on its own** like a notes app: a moment after you stop typing, when you switch apps, and when you go back. No Save button; back or the arrow just leaves. `#tags` typed in the title are applied when you leave. A new task left with no title takes the first line of its description; one left empty isn't kept. Widgets refresh after each save |
| Tags | Starter set: Today, Movies to watch, Books to read, TV shows, Projects. Add, rename, recolour (8 colours), reorder, delete. Today can't be renamed or deleted |
| Today | Tagged Today, or open and due today or earlier. **Starts empty each day**: the first time the app or widget wakes on a new day (or a quiet alarm just after midnight), the Today tag comes off every task. Tasks due today or overdue still show. The first open of the day then offers the tasks left unfinished in Today, all ticked, to **Add to Today** or **Not now** (Settings can turn the offer off). Clear Today (long-press its chip) removes the tag from every task any time |
| Today widget | Glance widget, resizable scrolling list of Today with the pinned task first, one compact line per task (no tag or "Pinned" label; only an overdue date shows, in red); tick to complete, and a ticked task stays in place, struck through, until the day ends (tick it again to undo); tap a task to open it; tap the header or empty space to open the app on **All**, newest first; **+** adds to Today. Refreshes on every change, hourly, and just after midnight, when it empties for the new day |
| Task widget | One task's title and full description, drawn from Markdown as blocks (headings, paragraphs, bullets, numbers, quotes, code, rules, with new lines kept as typed; a line is bold, italic or struck through only when all of it is). Checklist items tick right on the widget. Tap to open the task. Picks its task when added: **Pinned task** (default, follows whatever is pinned) or any open task. Reconfigure by long-pressing it (Android 12+), or tap it when its task is gone or nothing is pinned. Each widget keeps its own choice |
| Settings | Tags, Offer yesterday's unfinished tasks (on by default), Match wallpaper colours (Android 12+), Export and Import JSON, manual update check, About with links |

**Defaults picked for open questions** (easy to change):

- Tasks due today or overdue appear in **Today** automatically, without the tag. Done ones drop out (on the widget, at the end of the day).
- The day rolls over at local midnight. The first day after updating to 0.6.0 keeps whatever is already in Today.
- Tapping a task on the Today widget still opens that task; the header and empty space open **All**.
- The Today widget always shows the **pinned task first**, even if it isn't tagged Today.
- The Task widget keeps showing a task after it's done (struck through), until you pick another.
- Due dates are a label only, no reminder notifications.
- Licence: MIT, the same as Cards.

## Versions and changelog

| Version | Date | PR | Changes |
| --- | --- | --- | --- |
| 0.6.1 | 2026-12-30 | #10 | Fix: a task's description keeps the new lines you typed, instead of joining plain lines into one paragraph. Extra blank lines are kept too. Applies to the task view, the editor's Preview, the pinned card (new lines only) and the Task widget. The bar beside a quote now runs its full height |
| 0.6.0 | 2026-12-04 | #9 | Today starts empty each day: at the first open (or widget refresh, or a quiet alarm just after midnight) on a new day the Today tag comes off every task. Ticked tasks stay on the Today widget, struck through, until the day ends; tick again to undo. Tapping the widget's header or empty space opens **All**, newest first. A one-tap Today button on every open task outside Today. The first open of a new day offers yesterday's unfinished Today tasks back, each ticked, with a Settings switch to turn the offer off |
| 0.5.1 | 2026-11-30 | #8 | Tap a task's title or description to go straight into editing it, with the cursor at the end of what you tapped, like a notes app. Ticking a checklist item on the task still just ticks it. The edit button still works |
| 0.5.0 | 2026-11-30 | #7 | The task editor saves on its own, like Google Keep: a moment after you stop typing, when you switch apps and when you go back. The Save button and the "Discard changes?" check are gone, and the close button is now a back arrow. `#tags` typed in the title are applied when you leave the editor (not mid-word). A new task with only a description gets its first line as the title; an emptied new task isn't kept. Each save refreshes the widgets, and the Task widget stays on its task |
| 0.4.0 | 2026-11-29 | #6 | Group chips wrap onto extra lines instead of scrolling sideways, and are a little more compact, so every tag shows at a glance |
| 0.4.0 | 2026-11-29 | #4 | Swipe a task right to add it to Today (or take it out if it's already tagged Today) and left to delete it, each with Undo; the tick box still marks it done. Swipe actions are also screen-reader actions. Includes the **Delete done** confirmation from #3. Swiping on a task row now swipes the task, so switch groups by tapping a chip (swiping sideways still works on the pinned card or empty space). |
| 0.4.0 | 2026-11-29 | #5 | Fix: the Task widget no longer turns into the Today list after you edit a task (in release builds R8 merged the two widget classes, so a refresh drew Today on both). Today widget rows are one compact line, without the "Pinned" label under them |
| 0.3.0 | 2026-11-29 | (none) | Skipped: a `v0.3.0` tag was pushed before the version was bumped, so its release build stopped at the version check and published no APK. Those changes ship in 0.4.0. |
| 0.2.0 (docs) | 2026-11-29 | #3 | Docs and repo polish, in line with the Cards and Calories and Steps repos: banner, more badges, highlights, privacy comparison and "check it yourself", FAQ, tech stack, status table, screens and folder layout, security table, services, fuller release steps with the certificate fingerprint; new SECURITY.md, CONTRIBUTING.md, CODE_OF_CONDUCT.md, bug and feature issue forms and a PR template; more key file types in `.gitignore`. One small app change (ships in the next release): **Delete done** now asks before deleting every finished task. |
| 0.2.0 | 2026-11-29 | #2 | Editor's top bar no longer sits under the status bar (and its toolbar stays above the gesture bar); new **Task** widget showing one task's full description, chosen when added (pinned task by default), with tickable checklists |
| 0.1.0 | 2026-11-27 | #1 | First version: tasks, Markdown descriptions, due dates, pin, tags and groups, `#tag` quick add, Today widget, JSON backup, manual update check, About |

### Dependencies

| What | Version |
| --- | --- |
| Android Gradle plugin | 8.13.0 |
| Gradle | 8.14.3 |
| Kotlin, Compose compiler, serialization | 2.2.21 |
| KSP | 2.2.21-2.0.4 |
| Compose BOM (Material 3) | 2025.06.00 |
| Room | 2.7.2 |
| Glance (app widget, Material 3) | 1.1.1 |
| Navigation Compose | 2.9.0 |
| Lifecycle | 2.9.1 |
| Activity Compose | 1.10.1 |
| Core KTX | 1.16.0 |
| Coroutines | 1.10.2 |
| commonmark-java (+ task list, strikethrough) | 0.24.0 |
| kotlinx-serialization-json | 1.9.0 |
| Robolectric (tests) | 4.16 |

`compileSdk` and `targetSdk` 36, `minSdk` 26 (Android 8.0). JDK 17.

## Architecture

```
Compose screens (app/ui)                 Glance widgets (app/widget)
        │                                         │
        └──────────── TaskRepository ─────────────┘   the only way in; refreshes
                     (app/data)                         the widgets after every write
                          │
              Room database tasks.db (task, tag, task_tag)

:core (plain Kotlin, no Android): grouping and sort order, #tag parsing,
Markdown blocks and checklist ticking, editor helpers, due labels,
backup format and merge, version checks, Task widget choice. Unit tested.
```

Two Gradle modules:

- **`core/`**: plain Kotlin, no Android. Everything with rules in it, so it's fast to test anywhere with a JDK:
  - `Model.kt`: `Task`, `Tag`, the starter tags (`today` has a fixed id).
  - `Grouping.kt`: the groups (All, Due, one per tag), which tasks belong where, sort order, and what the widget lists.
  - `QuickAdd.kt`: reads `#tags` out of a typed title.
  - `Markdown.kt`: commonmark-java turns a description into simple blocks (headings, paragraphs, list and checklist items with their source line, quotes, code, extra blank lines) that Compose draws. Unlike standard Markdown, a single new line stays a new line; also checklist ticking and one-line previews.
  - `MarkdownEditing.kt`: the editor toolbar and list continuation, as pure text functions.
  - `DueLabel.kt`: "Today", "Tomorrow", "Sat", "28 Nov".
  - `Backup.kt`: the JSON backup format and the merge used by import.
  - `Updates.kt`: version parsing and GitHub release checks.
  - `DayRollover.kt`: when a new day starts, which unfinished Today tasks to offer back, the local day a task was ticked, and the next midnight.
  - `TaskWidgetChoice.kt`: which task a Task widget shows (pinned, or one task by id), how that's stored, and the list offered when picking.
- **`app/`**: the Android app.
  - `data/`: Room database and `TaskRepository`, the only way in for the app and the widgets.
  - `ui/`: Jetpack Compose screens, shared `components/` (Markdown view, dialogs, due label, checkbox) and `theme/` (Calm colours and tag colours).
  - `widget/`: Glance widgets. `TodayWidget` (with its tick-to-complete action), `TaskWidget` (one task's Markdown, with tick-a-checklist-item), `TaskWidgetConfigActivity` (the "Show on widget" picker shown when a Task widget is added or reconfigured), and `Widgets.refresh`, which the repository calls after every write. It finds each kind of widget by its receiver (`AppWidgetManager.getAppWidgetIds`), not Glance's `updateAll`, which goes by class name and mixed the two widgets up once R8 merged their classes. `proguard-rules.pro` also keeps every `GlanceAppWidget` class.
  - `lib/UpdateChecker.kt`: the one network call.
  - `lib/DayStart.kt`: empties Today on a new day (`TaskRepository.startNewDay`) and stores the unfinished task ids to offer back. Runs from `MainActivity.onResume`, the Today widget's redraw and `DayStartReceiver`, a non-waking `AlarmManager.RTC` alarm just after local midnight (no exact-alarm permission). A run that finds one already going returns straight away, because its write refreshes the widget, which runs the check again.
  - `TasksApplication` holds the database, repository, settings (SharedPreferences: last group, wallpaper colours, each Task widget's chosen task id, the day the Today list belongs to, the bring-back offer switch and the task ids to offer) and an app-wide coroutine scope so writes finish even if the screen closes.

Only one task can be pinned: pinning one unpins the rest, and finishing a task unpins it.

### Screens

| Route | File | What |
| --- | --- | --- |
| `list` | `ui/list/TaskListScreen.kt`, `QuickAddSheet.kt` | Chip row, swipeable groups, pinned card, Done section, quick add |
| `task/{id}` | `ui/task/TaskDetailScreen.kt` | Read a task, tick its checklists, mark done, pin, delete; tap the title or description to edit |
| `edit?id&title&tag&focus` | `ui/task/TaskEditScreen.kt` | New task (no `id`) or edit one: Write/Preview, toolbar, due date, pin, tags. Auto-saves through `ui/task/DraftSaver.kt` (one ordered queue on the app scope, so saves finish after the screen closes); title rules in `core/Drafts.kt` |
| `tags` | `ui/tags/TagsScreen.kt` | Add, rename, recolour, reorder and delete tags |
| `settings` | `ui/settings/SettingsScreen.kt` | Organise, Backup, Updates, About |
| (activity) | `widget/TaskWidgetConfigActivity.kt` | Pick the task for a Task widget |

The widgets reach the app through three intents on `MainActivity`: `OPEN_TASK` (open one task), `QUICK_ADD` (open quick add with a tag) and `OPEN_GROUP` (open the list on a group; the Today widget opens All).

### Tables

| Table | Holds |
| --- | --- |
| `task` | id, title, description (Markdown), dueDate (ISO date or null), pinned, completedAt, sortOrder (reserved for drag to reorder), createdAt, updatedAt |
| `tag` | id, name, colour index, sortOrder |
| `task_tag` | taskId + tagId; deleted with either side (foreign keys cascade) |

Room schema version 1. Every table is in the JSON backup.

### Folder layout

```
core/src/main/…/core/        rules: Model, Grouping, DayRollover, QuickAdd, Markdown, MarkdownEditing, DueLabel, Backup, Updates, TaskWidgetChoice
core/src/test/…/core/        unit tests, including NetworkGuardTest
app/src/main/…/tasks/data/   Room entities, DAO, database, TaskRepository
app/src/main/…/tasks/ui/     Compose screens, components and theme
app/src/main/…/tasks/widget/ Glance widgets and the Task widget picker
app/src/main/…/tasks/lib/    UpdateChecker (the one network call), DayStart (empties Today each day)
app/src/main/res/            launcher icon, widget info, backup exclusion rules
app/src/test/                Robolectric tests for TaskRepository and DayStart
docs/banner.svg              README banner (follows light and dark mode)
.github/                     CI and release workflows, PR template, issue forms
PRIVACY.md, SECURITY.md, CONTRIBUTING.md, CODE_OF_CONDUCT.md   project policies
```

## Security and privacy

| Concern | Protection |
| --- | --- |
| Data leaving the phone | No servers, analytics, crash reporting or background network calls. `INTERNET` is used only by `lib/UpdateChecker.kt`: a GET to `api.github.com/repos/warwickbuilds/tasks/releases/latest` with a 10 s timeout, when you tap **Check for updates**. Download links are only offered if they're HTTPS on `github.com` under this repo's releases. `NetworkGuardTest` fails if network code appears in any other file, if the checker talks to any other host, or if the manifest asks for another permission. |
| Cloud and device-transfer backups | `android:allowBackup="false"` and `data_extraction_rules.xml` exclude everything from Google cloud backup and device-to-device transfer. |
| What's stored | The Room database (`tasks.db`) and a small preferences file (last group, wallpaper colours, each Task widget's chosen task id, the Today list's day and the ids of tasks to offer back), both in the app's private storage. Nothing else. |
| Exports | Plain JSON written only to a file you pick with Android's file picker (Storage Access Framework). No storage permission. Import only adds and updates; it never deletes. |
| Over-broad permissions | `INTERNET`, plus `WAKE_LOCK` and `RECEIVE_BOOT_COMPLETED` that Glance's WorkManager adds for widget updates. `ACCESS_NETWORK_STATE` and `FOREGROUND_SERVICE`, which WorkManager also adds, are removed in the manifest. CI and the release build fail if the APK asks for anything else (`aapt2 dump permissions`). |
| Links in descriptions | Open in your browser only when you tap them. |
| Supply chain | No Google Play services, Firebase or tracking SDKs. No `dependenciesInfo` blob in the APK. |

Release APKs are signed with one key; its certificate SHA-256 is `991af7bdfffb26604ac2b945861adff77f8778a7ec9d6820b094770fdd6b8c15` (see [SECURITY.md](SECURITY.md#checking-a-download)).

Limits worth knowing: the database isn't encrypted beyond Android's own file-based encryption, the widgets show tasks on your home screen, and an exported backup is readable by anyone who has the file.

## Services

- **GitHub Releases API** (`api.github.com/repos/warwickbuilds/tasks/releases/latest`): called **only** when you tap **Settings → Check for updates**. Unauthenticated, read-only, no keys, no accounts, never in the background.

That's the only outside service. Android permissions: **Internet** (that check), **Wake lock** and **Run at startup** (widget updates, added by Glance's WorkManager).

## Releases

Release APKs are built and signed by GitHub Actions (`.github/workflows/android-release.yml`): an R8-shrunk, resource-shrunk APK for Android 8.0 and newer, named `tasks-<version>.apk`.

### One-time setup: the release key

Android only installs an update signed with the same key as the installed app. **If the key is lost, no update can ever install over the existing app again**, and the only way forward is uninstalling, which wipes everyone's tasks. So make it once, keep two backups, and never commit it. Use a **separate key for Tasks** (alias `tasks`), not the Cards or Calories and Steps one.

1. Make the key. `keytool` comes with a JDK (Android Studio includes one).

   - **Windows (PowerShell, one line):**

     ```powershell
     & "C:\Program Files\Android\Android Studio\jbr\bin\keytool.exe" -genkeypair -v -storetype PKCS12 -keystore tasks-release.jks -alias tasks -keyalg RSA -keysize 4096 -validity 36500 -dname "CN=Tasks"
     ```

   - **macOS / Linux:**

     ```bash
     keytool -genkeypair -v -storetype PKCS12 -keystore tasks-release.jks \
       -alias tasks -keyalg RSA -keysize 4096 -validity 36500 -dname "CN=Tasks"
     ```

2. Back it up: the `.jks` file and its password in your password manager, plus a second copy offline (for example a USB stick). Don't put it in the repo folder.
3. Encode it for GitHub:
   - macOS / Linux: `base64 -i tasks-release.jks | tr -d '\n' > keystore.txt`
   - Windows PowerShell: `[Convert]::ToBase64String([IO.File]::ReadAllBytes("tasks-release.jks")) | Set-Content keystore.txt`
4. Get the certificate fingerprint: `keytool -list -v -keystore tasks-release.jks -alias tasks` and copy the `SHA256:` line.
5. In GitHub, open **Settings → Secrets and variables → Actions → New repository secret** and add:

   | Secret | Value |
   | --- | --- |
   | `ANDROID_KEYSTORE_BASE64` | Contents of `keystore.txt` |
   | `ANDROID_KEYSTORE_PASSWORD` | The password |
   | `ANDROID_KEY_ALIAS` | `tasks` |
   | `ANDROID_KEY_PASSWORD` | The password (same as above) |
   | `ANDROID_CERT_SHA256` | The SHA-256 fingerprint (optional, but the build then refuses to publish an APK signed with any other key) |

6. Delete `keystore.txt`.
7. Keep the repo public so the APK links and the in-app update check work without signing in.

The current release certificate SHA-256 is `991af7bdfffb26604ac2b945861adff77f8778a7ec9d6820b094770fdd6b8c15`. Every release must show this same fingerprint; the release notes list it.

### Making a release

1. In a PR, bump `appVersion` in `gradle.properties` (for example 0.2.0 → 0.3.0) and add a changelog row. `versionCode` is worked out from it (1.2.3 → 10203).
2. After it merges, on GitHub open **Releases → Draft a new release**, type `v0.3.0` as a new tag on `main`, and publish (or push the tag: `git tag v0.3.0 origin/main && git push origin v0.3.0`).
3. The workflow checks the tag matches `appVersion`, runs the tests and lint, builds and signs `tasks-0.3.0.apk`, verifies its permissions and certificate, and attaches it to the release with the fingerprint in the notes.

**Run workflow** on the Actions tab builds an APK for any branch without releasing it, kept as an artifact for 7 days. Every pull request's CI run also keeps a debug APK (**tasks-debug-apk**) for 7 days.

## Running it

Needs JDK 17 and the Android SDK (Android Studio is easiest).

```bash
./gradlew :core:test :app:testDebugUnitTest   # all tests
./gradlew :app:lintDebug                        # Android lint
./gradlew :app:assembleDebug                    # debug APK
./gradlew :app:installDebug                     # build and install on a connected phone
./gradlew -PcoreOnly=true :core:test            # core tests only, no Android SDK needed
```

To try a PR without building: open its CI run under **Actions** and download **tasks-debug-apk**.

## Maintenance

- **Before a PR:** run `./gradlew :core:test :app:testDebugUnitTest :app:lintDebug :app:assembleDebug` (CI runs them too, plus the permission check). Update this README in the same PR (see `CLAUDE.md`) and fill in the PR template.
- **Database changes:** bump the Room `version`, add a `Migration`, and turn on `exportSchema` with a `room.schemaLocation` so schemas are committed. Never use destructive migration. New tables must also go into the backup (`core/Backup.kt`, `TaskRepository.exportJson/importJson`).
- **Upgrading dependencies:** versions live in `build.gradle.kts` (plugins), `app/build.gradle.kts` and `core/build.gradle.kts`. Kotlin, the Compose compiler and serialization plugins share one version; KSP must match it. Update the dependency table above.
- **Screens and insets:** the app draws edge to edge. Screens built on `Scaffold` get the system-bar padding for free; a screen without one (like the editor) must add `safeDrawingPadding()` or its top bar slides under the status bar.
- **Widgets:** a new widget needs its receiver and `xml/*_widget_info.xml` in the manifest, and a line in `Widgets.refresh` (via `Widgets.update` with its receiver) so it redraws after writes. Don't use Glance's `updateAll` for this.
- **Permissions:** a new permission must be added to the allow-list in both workflows' permission checks, to `NetworkGuardTest` if it's network-related, and to this README and PRIVACY.md.
- **Network rule:** the only allowed network code is `lib/UpdateChecker.kt`. Don't add analytics, crash reporting, sync, ads or AI.
- **Cloud sessions:** Google's Maven isn't reachable from Claude's cloud sandbox, so Android builds only run in GitHub Actions there; `-PcoreOnly=true :core:test` works locally.

## Future enhancements

- Choose when the day rolls over (for example 4 AM for night owls) instead of midnight
- Bring back yesterday's tasks from a notification or the widget, not only on the first open of the app
- A bottom-sheet task menu with quick actions (Add to Today, Due date, Pin, Tags, Delete) in place of the long-press dialog
- Due dates in quick add: `tomorrow`, `fri` or `28 nov` typed in a title set the due date, like `#tags` do
- Search
- If the tag list grows long enough that the wrapped chips take too much room, collapse them to one line with a **More** chip that opens the full set
- Reminder notification on the due date (optional, per task)
- Share to Tasks: share text or a link from any app to make a task
- Undo in the editor (back to how the task was when you opened it), now that edits save on their own and there is no "Discard changes?"
- App shortcuts on the launcher icon (New task, Today)
- Theme choice: System, Light, Dark and a true-black dark mode
- A gentle backup reminder, or automatic export to a folder you pick
- Room schema export turned on now, before the first migration is needed
- Screenshots in this README, made with made-up tasks (for example by Robolectric screenshot tests in CI)
- Inline bold, italic and links within a line on the Task widget (Glance draws one style per line)
- A way to change a Task widget's task on Android 8 to 11 (no long-press reconfigure there)
- A widget that can show any tag, picked when you place it
- Markdown export (one readable file per task)
- Drag to reorder tasks (the `sortOrder` column is ready)
- Tick checklist items from the Today widget (the Task widget can already)
- Voice add with the on-device speech recogniser
- Gemini adding tasks via AppFunctions (still an experimental preview, Android 16+, needs Google's approval)
- Dependabot for Gradle and GitHub Actions versions, and a Gradle version catalog
- Accessibility pass, F-Droid listing, reproducible builds

## Contributing

Bug reports, ideas and pull requests are welcome. Read [CONTRIBUTING.md](CONTRIBUTING.md) for the ground rules (on-device only, no network, analytics or AI; no counts or badges; every PR updates this README) and how to run the checks. Everyone taking part follows the [Code of Conduct](CODE_OF_CONDUCT.md).

- [Report a bug](https://github.com/warwickbuilds/tasks/issues/new?template=bug_report.yml)
- [Suggest an idea](https://github.com/warwickbuilds/tasks/issues/new?template=feature_request.yml)

## Security

Please report security problems privately through the repo's [Security tab](https://github.com/warwickbuilds/tasks/security), not as a public issue. [SECURITY.md](SECURITY.md) explains what's in scope, how the release keystore is kept out of the repo, and how to check an APK's signature. [PRIVACY.md](PRIVACY.md) is the privacy policy.

## License

[MIT](LICENSE) © 2026 warwickbuilds. You're free to use, change and share the code, as long as the copyright notice comes with it.

The Code of Conduct is adapted from the [Contributor Covenant](https://www.contributor-covenant.org) (CC BY 4.0).

## Acknowledgements

- [Jetpack Compose](https://developer.android.com/compose), [Room](https://developer.android.com/training/data-storage/room) and [Glance](https://developer.android.com/develop/ui/compose/glance) by the Android team
- [commonmark-java](https://github.com/commonmark/commonmark-java), for Markdown parsing
- [kotlinx.serialization](https://github.com/Kotlin/kotlinx.serialization), for the backup format
- [Robolectric](https://robolectric.org), for fast database tests
- Badges by [shields.io](https://shields.io)
