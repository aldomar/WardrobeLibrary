# Phase 1 plan: Catalog

Status: **draft, waiting for the owner's OK.** Nothing here is built yet.

## Goal
Add clothes and accessories with a photo and a tag photo, record their care symbols (picked by hand), materials and
details, and browse and search them. Everything stays on the phone. This is the base every later phase builds on.

## What the user can do
1. **Closet** (home screen): a grid of item photos, filtered by category chips (All, Tops, Bottoms, Dresses, Outerwear,
   Shoes, Jewelry, Bags, Hair, Other) and a search box (name, brand, color, material, notes). An "Add item" button.
2. **Add / edit item**: take or choose a photo of the item, and optionally of its tag; name, category, colors, brand,
   size, materials (fiber + percent, e.g. 60% cotton, 40% polyester), care symbols, notes. Save, or cancel (asks first
   if something changed).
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
1. **Fix the package typo + dependencies**: Room, KSP, Navigation, Coil, serialization; update the template's old
   library versions; `allowBackup` off. App still shows a blank screen.
2. **Data + care symbols**: entity, DAO, repository, `CareSymbol` table + icons, unit tests.
3. **Screens**: closet grid, add/edit, picker, detail. Docs: `README.md`, `docs/USAGE.md`, `docs/STATUS.md`.

## Questions for the owner
1. Categories: is the list above right? (Ids are saved, so add rather than rename later.)
2. Size: free text, or pick from a list (XS–XL, numbers)? Free text is the suggestion.
3. OK to use the phone's camera app for now rather than an in-app camera?
