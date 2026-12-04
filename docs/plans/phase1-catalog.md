# Phase 1 plan: Catalog

Status: **agreed 2026-12-03** (owner's answers below). **Built** in PRs #3, #4 and the screens PR (2026-12-04).

## Goal
Add clothes and accessories with a photo and a tag photo, record their care symbols (picked by hand), materials and
details, and browse and search them. Everything stays on the phone. This is the base every later phase builds on.

## What the user can do
1. **Closet** (home screen): a grid of item photos, filtered by category chips (All, Tops, Bottoms, Dresses, Outerwear,
   Shoes, Jewelry, Bags, Hair, Other; a starting list, ids saved so later splits add new ones) and a search box
   (name, brand, color, material, notes). An "Add item" button.
2. **Add / edit item**: take or choose a photo of the item, and optionally of its tag; name, category, colors, brand,
   size, materials (fiber + percent, e.g. 60% cotton, 40% polyester), care symbols, notes. Save, or cancel (asks first
   if something changed). Size is a dropdown suited to the category (XS–XXL, numeric, shoe sizes, One size) with a
   "Custom…" choice for anything else (e.g. men's pants 32×30); stored as text either way.
3. **Care symbol picker**: symbols grouped as Wash, Bleach, Dry, Iron, Professional care. Each shows its icon **and**
   its words ("Machine wash cold"); at most one choice per group where the standard allows only one.
4. **Item detail**: big photo, tag photo, care symbols written out as instructions, materials, details. Edit, delete
   (asks first; deletes the photos too).

## How it's built
- **Photos**: the phone's own camera app (`ActivityResultContracts.TakePicture`) and the system Photo Picker. Neither
  needs a permission. Saved in app-private storage (`filesDir/photos`), downscaled to 1600 px on the long side,
  never in the Gallery. CameraX waits for phase 3, when a live scan needs it.
- **Storage**: Room (`ItemEntity`, schema version 1, `exportSchema = true` with the schema JSON committed, so every
  later change needs a tested `Migration`). Lists (colors, materials, care codes) are stored as JSON strings through
  type converters.
- **Care symbols**: a pure-Kotlin table `CareSymbol` (stable `code`, `group`, spoken `label`), no Android imports,
  so it unit-tests on the JVM. Icons are our own vector drawings in Compose. **Codes are saved: never rename them.**
- **Screens**: Jetpack Compose + Material 3, one `ViewModel` per screen, Navigation Compose with type-safe routes
  (4 screens with arguments; Triangulation's simple enum would get awkward here).
- **Images in lists**: Coil (Apache 2.0) for thumbnails, so the grid stays smooth.
- **Privacy**: `android:allowBackup="false"` (the template's default would copy the closet to the user's Google Drive
  backup). No `INTERNET` permission.

## Accessibility (part of "done", not polish)
- Every photo has a description ("Photo of Blue linen shirt"); every care icon reads out its words.
- 48 dp touch targets, AA contrast in light and dark theme, works at 200% font size and with TalkBack only.
- Color chips show the color name, not only the swatch.

## Tests
- `CareSymbol`: codes unique, every symbol has a label and a group, picker rules per group.
- Materials: percent parsing and the "adds up to 100%" check (a warning, not a block).
- A Room test that saves and reads an item back (instrumented, run by the owner in Android Studio).

## Not in this phase
Reading tag text (phase 2), the care-symbol model (phase 3), outfits and the worn log (phase 4), backup/export,
background removal.

## PR plan
1. **Dependencies** (the package typo was already fixed in Phase 0): Room, KSP, Navigation, Coil, serialization; update the template's old
   library versions; `allowBackup` off. App still shows a blank screen.
2. **Data + care symbols**: entity, DAO, repository, `CareSymbol` table + icons, unit tests.
3. **Screens**: closet grid, add/edit, picker, detail. Docs: `README.md`, `docs/USAGE.md`, `docs/STATUS.md`.

## Owner's answers (2026-12-03)
1. Categories: a good start. Later ideas: split Bottoms (shorts, skirts, pants) and a seasonal tag for pieces only worn
   in one season. So category ids are stable strings; subcategories and tags come later with a migration.
2. Size: both. A dropdown by default plus custom entry, stored as text.
3. Camera: the phone's camera app is fine for now.
