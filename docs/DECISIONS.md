# Decisions

One entry per decision: date, what was decided, why. Newest at the bottom. Change a decision with a new entry,
don't edit an old one. Claude reads this when a question touches an earlier choice; it is not loaded every session.

## 2026-12-03: Native Android (Kotlin + Compose)
Camera, on-device ML and offline storage are simplest natively, and the owner's Android setup
(Triangulation Locator) can be reused. iPhone support is out of scope for now.

## 2026-12-03: On-device only, no Google Play Services
Privacy and zero cost: no cloud AI APIs (they need paid plans or cards). Any ML library must have a
bundled (no Play Services) option. To verify in phase 2: which OCR library (bundled ML Kit text
recognition vs. Tesseract) meets this.

## 2026-12-03: Care symbols, manual first
The manual picker ships in phase 1 and always stays; the model (phase 3) only pre-fills it.

## 2026-12-03: VS Code for development, Android Studio for builds
The owner works in VS Code because the Claude Code extension is fuller there (Android Studio only has the command line),
as with Hangout Room. Unlike Hangout Room, the Gradle project sits at the repo root, so both editors open the same folder.
Kotlin in VS Code: the free "Kotlin by JetBrains" extension (alpha). Not "Java and Kotlin by IntelliJ IDEA", which needs a
paid IntelliJ license.

## 2026-12-03: Phase 1 plan agreed (`docs/plans/phase1-catalog.md`)
Phone camera app + Photo Picker (no permissions), Room with exported schema, care symbols as a pure-Kotlin table with
stable codes, Navigation Compose, Coil, `allowBackup` off. Sizes: a dropdown per category plus custom text, stored as text.
Categories are a starting list with stable ids; subcategories (shorts/skirts/pants) and a seasonal tag may come later.

## 2026-12-03: Short sessions + handoff packages
One Claude Code chat per PR (or after a break) to keep context small. Every session starts with `/pickup` and ends with
`/wrapup`, and "Pick up here" in `docs/STATUS.md` is the single place that says where work stopped. Work that needs a long
conversation (Phase 3 model training, design reviews) moves to a Claude desktop chat through a package in `docs/handoff/`,
like the design package used for the Mold Assessor app. Routine: `docs/SESSIONS.md`.

## 2026-12-03: Phase 1 libraries and their licenses
All free and open source, all Apache License 2.0:
- AndroidX Room 2.8.5 (database, with its Gradle plugin and `room-testing`), Navigation Compose 2.10.2,
  Lifecycle 2.11.1 (ViewModel and Compose helpers): Google / Android Open Source Project.
- KSP 2.3.15 (Kotlin Symbol Processing, generates Room's code at build time): Google.
- Coil 3.6.3 (loads photo thumbnails): Coil Contributors.
- kotlinx-serialization 1.13.0 (stores lists such as colors and materials as JSON text): JetBrains.
The template's older AndroidX libraries were updated to their current stable versions at the same time.

## 2026-12-03: Kotlin 2.4.10 (was 2.2.10)
kotlinx-serialization 1.13.0 is built with Kotlin 2.4.10, and Kotlin 2.2 can't reliably read libraries built two
versions ahead. AGP 9's built-in Kotlin aligns to the version of the Kotlin Compose plugin declared in the root
`build.gradle.kts`, so the single `kotlin` entry in `gradle/libs.versions.toml` sets it. Not 2.5.0 (newest), because
KSP's release notes don't mention it yet.

## 2026-12-03: No cloud backup; phone-to-phone transfer stays on
`android:allowBackup="false"` and both backup rules files exclude everything from cloud backup, so the closet never goes
to Google Drive. On Android 12+ a direct phone-to-phone transfer (started by the user when setting up a new phone, no
cloud) still copies the app's data, so the closet can move to a new phone. Change `data_extraction_rules.xml` if that
should also be blocked.

## 2026-12-03: Claude Code commands live in `.claude/commands/`
They had been created under `.gradle/.claude/commands/`, which is git-ignored and not where Claude Code looks for
project commands. Moved so `/pickup`, `/wrapup` and `/handoff` work and are kept in git.

## 2026-12-04: Care symbols, data layer shape
- 39 symbols in the ASTM D5489 / ISO 3758 style, labelled with US wording plus °C ("Machine wash cold, 30 °C").
  Saved by lowercase codes (`wash_30`, `iron_no`), not by enum names, so the Kotlin can be tidied without touching
  saved data. `CareSymbolTest` holds the list of released codes; it may only grow.
- "One per group" from the plan became one per **slot**: Dry has tumble drying and natural drying, Iron has ironing
  and "do not steam", Professional care has dry and wet cleaning, because real labels combine those.
- Icons are our own line drawings in Compose (no copied artwork, so no license to track). Letters P, F, W are drawn at
  a fixed size so they still fit at 200% font size; the words next to the icon carry the meaning.
- Search and category filtering run in Kotlin (`ItemSearch`), not SQL: a closet is hundreds of items, and searching
  JSON columns with `LIKE` would also match the JSON field names.
- Photos are saved as file names only (not paths), inside `filesDir/photos`. The repository deletes replaced and
  deleted photos, and refuses names that point outside that folder.
- Database file `wardrobe.db`, schema version 1, exported to `app/schemas/`.

## 2026-12-04: Build setup on the owner's PC
- Gradle runs on Android Studio's Java (`D:\Android\Android Studio\jbr`). The Java bundled with the VS Code Kotlin
  extension has no `jlink`, which Android builds need. In the VS Code terminal, set `JAVA_HOME` to it first.
- AVG Antivirus's Web Shield re-signs HTTPS traffic with its own root certificate, which Java doesn't trust, so new
  downloads from Google's and Maven's servers failed. Fixed on the PC, outside the repo (not in git).
- The "sun.misc.Unsafe" warning when running instrumented tests comes from Google's protobuf inside the test runner
  on Java 25. Harmless; nothing to fix here.

## Open questions
- Care-symbol dataset: which one, and is its license (e.g. CC BY 4.0) compatible? Record attribution here.
- Training framework: Ultralytics YOLO is AGPL-3.0 (fine for a public repo, but its terms apply to the
  trained model and the app). Compare with Apache-licensed options before phase 3.
