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

## Open questions
- Care-symbol dataset: which one, and is its license (e.g. CC BY 4.0) compatible? Record attribution here.
- Training framework: Ultralytics YOLO is AGPL-3.0 (fine for a public repo, but its terms apply to the
  trained model and the app). Compare with Apache-licensed options before phase 3.
