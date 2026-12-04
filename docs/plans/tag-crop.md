# Plan: crop and turn the tag photo (Phase 2, PR 4)

Status: **agreed 2026-12-04, built in PR 4**. The crop screen opens automatically after every tag photo; the PC
scoring kit goes in `tools/ocr-eval/` (owner's answers). On the phone: clear printed tags read great; stitched,
woven and dotted tags still struggle (see "Not in this plan").

## Why
On the phone, Read tag found little on real tags (the cardigan's care side: nothing). We measured why on the PC,
with the same Tesseract and the same "fast" language files, on the owner's nine tag photos, scoring the parser's
suggestions against the typed tags (14 materials and 17 care instructions over five items):

| What the reader gets | Materials | Care | Wrong suggestions |
|---|---|---|---|
| Whole photo, as saved today (what PR 3 does) | 6 | 5 | 1 |
| Tag cropped from the full-size photo, turned upright | 6 | 8 | 3 |
| Cropped + enlarged 2× + read twice ("one block" and "scattered text"), texts joined | 5 | **11** | 3 |

What gets in the way, from the photos:
- **The tag is a small part of the photo.** At 1,600 px the letters are about 20 px tall; Tesseract wants 30 or more.
  The knit, fingers and other tags around it look like text too.
- **Sideways text.** Two of the nine photos (the shirt, the pants' care side) have text running top to bottom.
  Tesseract only reads upright lines.
- **Stitched and dotted letters** (the cardigan's woven tag, the leather jacket's dot print). Tesseract sees separate
  dots, not letters. Blurring and black-and-white help a person read them, but Tesseract still gets only scraps
  ("URN INSIUE OUT"). Cropping doesn't fix these; see "Not in this plan".

## What the user can do
1. After **Take tag photo** or **Choose tag photo** (front or back), a **Crop the tag** screen opens on the photo.
2. A box starts around the middle of the photo. The user can:
   - drag its corners (48 dp handles) or drag inside it to move it;
   - or, without dragging (WCAG 2.2, 2.5.7), **tap two opposite corners** of the tag;
   - **Turn left** / **Turn right** (90° each) until the text reads left to right;
   - **Use whole photo** (skip cropping) or **Done**. Back / **Cancel** keeps the previous photo, as today.
3. An existing tag photo gets a **Crop tag photo** button too (crops the saved copy).
4. Read tag then reads the cropped photo.

## How it's built
- **Crop from the full-size original**, before it's shrunk: the cut-out is turned, then saved at most 1,600 px on its
  long side, as today. A tag cut from a 12 MP photo is usually smaller than that, so it's saved at full detail.
  Only the cut-out is kept (the rest of the photo is not saved), so tag photos get smaller, not bigger.
- **Light on the phone**: the screen shows a preview decoded at screen size. The cut-out is read from the original
  with Android's `BitmapRegionDecoder` (only that part is loaded), so a 50 MP photo doesn't fill the memory.
- **Pure-Kotlin crop arithmetic** (`photo/CropMath`, no Android imports, unit-tested): box in 0–1 coordinates,
  kept inside the photo and at least a minimum size; tap-two-corners to a box; turning the box with the photo; mapping
  the box back to the original's pixels through the camera's EXIF turn (the photos are stored sideways with a
  "turn me" note).
- **Reader changes** (`TesseractTagReader`): enlarge 2× and stretch the contrast, read twice (Tesseract's "one
  block" and "scattered text" layouts), join the two texts for the parser (it counts repeats once). Reading twice
  makes Read tag slower (a guess: 2–4 seconds for two photos); we time it on the phone.
- The screen survives Android closing the app while the camera is open (box, turn and target are saved, as the
  photo target is today).
- No new library. No database change (the saved file is still one JPEG per tag side).

## Accessibility
Every button 48 dp with words ("Turn left", "Use whole photo"). TalkBack: the photo is described ("Tag photo,
box around the middle"), turning is announced ("Turned right"), and the box has TalkBack actions (move up, down,
left, right, bigger, smaller), so nothing needs dragging. Works at 200% font size (buttons wrap below the photo).

## Tests
- `CropMathTest`: clamping, minimum size, two taps in any order, turns, EXIF 1/3/6/8 mapping (the owner's photos are
  6, and 3 for one).
- The PC scoring kit from this investigation, kept in `tools/ocr-eval/` (owner's choice): prepares the photos
  and scores Tesseract settings against the typed tags, so later changes are measured, not guessed. The photos stay
  in `testdata-local/` (not in git).
- On the phone: the owner crops and reads the five items again; we compare with the table above.

## Not in this plan
- **Stitched and dotted tags** (cardigan, leather jacket). Options for later: the bigger "best" language files
  (about 15 MB more for English; quick to test on the PC first), PaddleOCR behind the same `TagReader`, or, for care,
  Phase 3: the cardigan's care side also has the **symbols**, which Phase 3 reads from the picture.
- Turning automatically (Tesseract's orientation detection needs another language file); the turn buttons cover it.
- Cropping the item photo (parking lot).

## PR plan
- **PR 3 (Read tag)** goes in as it is: on whole photos its setting was already the best of those tried.
- **PR 4 (this plan)**: crop screen, `CropMath` + tests, reader changes, docs (`docs/USAGE.md`, README if needed,
  STATUS, DECISIONS).

## Owner's answers (2026-12-04)
1. The crop screen opens **automatically** after every tag photo (one tap to skip).
2. The PC scoring kit goes in the repo, `tools/ocr-eval/` (a few small files, no photos).
