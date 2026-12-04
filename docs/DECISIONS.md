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

## 2026-12-04: Screens (Phase 1, PR 3)
- **Icons**: seven Material icons (back, add, search, close, delete, edit, check) copied as small vector files into
  `app/src/main/res/drawable/ic_*.xml`. License: Apache License 2.0 (Google, Material Icons); noted in each file.
  Chosen over the `material-icons` library to avoid a new dependency for seven icons.
- **Care symbol picker** is a full-screen dialog over the edit form, not a separate navigation screen: the choices
  live in the form's ViewModel, so nothing has to be passed back between screens. Changes apply as they're made.
- **Photos**: imported (downscaled to 1600 px, turned upright from the camera's EXIF orientation, JPEG quality 85)
  as soon as they're taken or chosen. Ones the user doesn't keep are deleted when the edit is saved or abandoned.
  The camera app writes to `cache/camera/` through a FileProvider (`res/xml/file_paths.xml`), the only folder
  another app can see. No CAMERA permission is declared, so none is asked for.
- **Name is required**; everything else is optional. A materials row with a bad percent, or a percent without a
  fiber, blocks saving with a message; a total other than 100% is only a note.
- **Size dropdown**: the lists (letters, US numeric 0–20, US and EU shoe sizes, One size) live in `SizeOptions`.
  Sizes are saved as text, so these lists can change without a migration.
- **Colors**: 16 named colors with swatches (`ColorPalette`) plus any color typed in. Items save the name only.
- **Category chips** (owner's choice after the first phone test): All, Tops, Bottoms, then "More ▾" with the
  other categories and their item counts. Ten chips needed a sideways swipe that was easy to miss. The pinned
  ones are fixed (`CategoryFilter.PINNED`), not "most used", so chips never move around.
- **Search box state** is Compose state in the ViewModel, not a Flow, so typing never lags or moves the cursor.
- **Text** is written in Kotlin, not `strings.xml`, like the category and care labels; it moves to string
  resources if the app is ever translated.

## 2026-12-04: Phase 2 plan agreed (`docs/plans/phase2-tag-text.md`)
- **OCR: Tesseract** (`tesseract4android`, Apache 2.0), not Google ML Kit. ML Kit's terms say it sends usage metrics
  to Google, and the Google APIs Terms say "You will not interfere with this monitoring". Blocking them by removing
  the `INTERNET` permission could count as interfering, and keeping the permission breaks the no-internet rule. The
  owner chose to stay clear of the question. Behind a `TagReader` interface, so PaddleOCR (Apache 2.0) can replace
  it later if accuracy disappoints.
- **Material parts** (Shell, Lining…): `MaterialPart.part`, an optional field in the saved JSON, so no migration.
- **Second tag photo** (back of the tag): new column, database schema version 2 with a real `Migration`.
- Tag languages: English plus the usual Spanish and French copies.

## 2026-12-04: Backup and restore becomes phase 2b
The owner's closet was lost once when the app disappeared from the phone (not the database upgrade: the app was
gone before the new build was installed). With cloud backup off on purpose, the closet only lives in the app, so
save-to-a-file and restore come right after Phase 2, before friends and family test the app.

## 2026-12-04: Website on GitHub Pages (`docs/plans/github-pages.md`)
- For friends and family who will test the app: home, guide, privacy; download later, with the first release.
- Plain HTML and CSS in `site/`, published by `.github/workflows/pages.yml` (builds only on pull requests,
  publishes from `main`). Not from `docs/`, which holds working notes.
- The guide page is made from `docs/USAGE.md` by **pandoc** (GPL-2.0-or-later, John MacFarlane), installed only on
  GitHub's build machine; nothing of it ships in the app or the site. GitHub's actions (`checkout`,
  `configure-pages`, `upload-pages-artifact`, `deploy-pages`): MIT License.
- No cookies, analytics, JavaScript or third-party files. Black and white like the app until its design review.

## 2026-12-04: How the tag text parser reads a tag (Phase 2, PR 2)
- **A stream of words, not lines.** OCR breaks layouts: fibers wrap onto the next line, come before their percent,
  or a row of percents comes before a row of fibers (tags printed in columns). Percents and fibers wait in two
  queues and pair up in order. When more than one was waiting (columns), the pairing is a guess, so
  `TagSuggestions.checkPercents` tells the sheet to ask the user to check (an addition to the plan). The pants tag
  shows why: its text lists "3% 1%" before "spandex… other fibers", but the tag says 1% spandex, 3% other.
- **Spandex, elastane and Lycra are saved as "spandex"** (owner's choice, changed from the plan's "elastane"): it's
  the word US tags use. "Spandex/elastane" was considered and dropped as too long on screen.
- **Translations count once**: the same fiber in the same part is kept once; care phrases in Spanish and French map
  to the same symbols. Leftover phrases with only Spanish or French words aren't offered as notes.
- **Part headings count only before a colon or a number** ("Lining: 100%…"), so "excluding trim and lining" in a
  sentence doesn't start a lining.
- **"Do not iron on label / studs / print"** is not "do not iron": it stays a note.
- Quick checks while writing it: the Kotlin compiler and JUnit jars already in the Gradle cache, run from a scratch
  folder (seconds, no Gradle build). The real check is still `testDebugUnitTest`.

## 2026-12-04: Read tag (Phase 2, PR 3): OCR library and language files
- **Tesseract4Android 4.9.0** (`cz.adaptech.tesseract4android:tesseract4android`), Apache License 2.0
  (Adaptech s.r.o., Robert Pösel). Bundles Tesseract 5.5.1 (Apache 2.0), Leptonica (BSD 2-clause), libjpeg
  (IJG license) and libpng (libpng license), all free and open source. Declares no permissions.
- It's published only on **JitPack** (free), so `settings.gradle.kts` adds JitPack **for this one library's group
  only**: nothing else can be fetched from there.
- **Language files: `tessdata_fast`** English, Spanish, French (owner, 2026-12-04: "fast" to start), from
  github.com/tesseract-ocr/tessdata_fast, Apache License 2.0 (Google). About 7.5 MB in `app/src/main/assets/tessdata`,
  committed. On first use they're copied to the app's private folder (`filesDir/tesseract-fast-1`), because
  Tesseract reads files from disk. If accuracy disappoints, try `tessdata_best` (bigger, slower) or PaddleOCR,
  behind the same `TagReader`.
- Settings: automatic layout (`PSM_AUTO`, a tag is rarely one tidy text block) and a gray copy of the photo.
  Reads the saved 1600 px photo.
- **The sheet's "Add to notes"** offers the parser's leftover English lines ("Turn inside out"), unticked; the whole
  text read is shown under "Show the text read from the tag" and can be selected and copied. This replaces the
  plan's single "Copy to notes" choice, which would have pasted the Spanish and French copies too.
- `NoInternetPermissionTest` (on the phone) checks the installed app doesn't ask for the internet.

## 2026-12-04: Crop the tag (Phase 2, PR 4)
- **Why**: on the phone, Read tag found little. Measured on the PC with the same Tesseract and language files
  (`tools/ocr-eval/`, plan `docs/plans/tag-crop.md`): cropping and turning the tag, enlarging it 2×, stretching
  the contrast and reading it twice raised the care instructions found from 5 to 11 of 17.
- **The crop screen opens automatically** after every new tag photo (owner's choice); "Use whole photo" skips it.
  A **Crop tag photo** button crops a tag photo already saved.
- **Crop from the full-size original**: a new tag photo is set aside full size in the app's cache (`cache/crop`, not
  shared with other apps) until Done; only the cut-out is saved (at most 1,600 px, as before), and the full-size copy
  is deleted. Only the box's part of the photo is loaded (`BitmapRegionDecoder`), so a big photo doesn't fill memory.
  A picked photo is copied aside, because the permission to read it doesn't outlast Android closing the app.
- **The box is kept as fractions of the photo as shown** (`photo/CropMath`, pure Kotlin, unit-tested) and mapped
  back to the stored file through the camera's EXIF turn plus the user's turns. The box turns with the photo.
- **Accessible without dragging** (WCAG 2.2, 2.5.7): tapping two opposite corners also sets the box, and TalkBack
  gets six actions on the photo (move up, down, left, right, bigger, smaller) and a spoken description of where the
  box is. A drag that starts outside the box scrolls the page instead (it scrolls at large font sizes).
- **Reader** (`TesseractTagReader` + `ocr/OcrPrep`, pure Kotlin, unit-tested): gray and contrast stretch (darkest 1%
  to black, lightest 1% to white) and the 2× enlarging in one drawing step, capped at 3,200 px on the long side so an
  uncropped photo isn't too big; then Tesseract's "one block" (6) and "scattered text" (11) layouts, the texts joined
  with exact repeats dropped. Was: automatic layout (3) on the gray photo. Slower; to be timed on the phone.
- **Result on the phone** (owner): tags in clear print read great; stitched, woven and dotted ones still struggle.
  Accepted for now (owner: "move on"); see below for later options.
- **Not now**: stitched and dotted letters (the PC tests found cropping doesn't fix them); automatic turning
  (needs another language file); cropping the item photo.
- **`tools/ocr-eval/`** (owner's choice): the PC scoring kit, a few small files; the photos stay in
  `testdata-local/` (git-ignored). Tesseract for Windows (UB Mannheim build, Apache 2.0) is installed on the PC only.
  No new library in the app.

## 2026-12-04: Backup and restore (Phase 2b, `docs/plans/phase2b-backup.md`)
- **One `.zip` file** in a folder the user picks with Android's own "Save to" / "Open" screens (Storage Access
  Framework): no storage permission, no new library (`java.util.zip`, kotlinx.serialization already in the app).
  Inside: `backup.json` (what it is, format version), `items.json` (every item field by field, ids kept for Phase
  4's outfits), `photos/` (copied as they are, stored without compression).
- **Not a copy of the database file**, which is tied to one schema version. The backup has its **own format version**
  (1): a new database column becomes a new JSON field with a default, so old backups still restore. A newer format
  is refused ("update the app first"). Rules beside the code (`backup/BackupFormat.kt`); the committed sample
  `app/src/test/resources/backup/format1/` must always restore (`BackupFormatTest`).
- **Restore replaces the closet** (owner: it's for a new phone or a reinstall). The whole file is checked first
  (counts, every photo present, only plain photo names, size limits); photos go in first, then the items are
  swapped in one database transaction; if anything fails, the closet is untouched. No "add to my closet".
- The file is **not encrypted**; the guide and privacy page say so. Picking Google Drive as the folder is the
  user's choice; the app still has no internet permission. Last-backup date kept in a small settings file.
- **New Settings screen** (Closet's top bar), owner's choice, also showing the app's version. New icon
  `ic_settings.xml`: Material icon "settings", Apache License 2.0 (Google), like the other seven.

## 2026-12-04: App version rule
Every PR that changes the app adds 1 to `versionCode` and sets `versionName` to `"0.<versionCode>"` (Phase 2b: build
2, "0.2"). `1.0` is kept for the first release to friends and family. Shown in Settings and written into backups, so
a build on a phone, or a backup, can be matched to its code. Android only compares `versionCode`, so 0.2 installs
over the old 1.0 (build 1).

## Open questions
- Care-symbol dataset: which one, and is its license (e.g. CC BY 4.0) compatible? Record attribution here.
- Training framework: Ultralytics YOLO is AGPL-3.0 (fine for a public repo, but its terms apply to the
  trained model and the app). Compare with Apache-licensed options before phase 3.
