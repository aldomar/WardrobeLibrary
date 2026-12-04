# Phase 2 plan: Read the tag text

Status: **agreed 2026-12-04**. OCR library: Tesseract (owner's answer to question 1).

## Goal
Point the app at the tag photo already saved with an item and get the materials and the care instructions filled in
as **suggestions** the user checks before saving. Everything runs on the phone; the manual form keeps working
without it.

## How OCR works (in brief)
OCR (optical character recognition) turns a photo of text into text. A small neural network, shipped inside the app,
first finds where the text lines are in the photo, then reads each line letter by letter. It gives back text, not
meaning: "60% COTTON 40% POLYESTER MACHINE WASH COLD". Turning that into "cotton 60, polyester 40, symbol
`wash_30`" is a second, separate step: our own plain Kotlin rules (parsing), which unit-test on the PC.

## What the user can do
1. On the add/edit screen, an item can have **two tag photos** (front and back: many tags print materials on one
   side and care on the other). Once one is set, a **Read tag** button appears; it reads both and combines the text.
2. While it reads, a short "Reading the tag…" message (also spoken by TalkBack). It takes about a second.
3. A **"Found on the tag"** sheet shows, each with a checkbox, ticked by default:
   - Materials with their part, e.g. "Shell: 100% polyester", "Lining: 100% cotton". Ticked: they replace the form's materials (the sheet says so
     if the form already has some).
   - Care instructions, each with its icon **and** words. Ticked: added to the form's symbols (a found symbol
     replaces one in the same slot, the picker's usual rule).
   - The full text read, so the user can see what the phone saw; a "Copy to notes" choice.
   - If nothing useful was found: "Couldn't read materials or care words. Try a sharper, closer photo, or fill
     them in by hand."
4. **Use these** fills the form; nothing is saved until the user taps Save, as before.

## How it's built
- **Parser** (`model/TagTextParser`, pure Kotlin, no Android imports): input is the OCR text lines; output is
  `TagSuggestions(materials, careSymbols, otherLines)`.
  - Fixes common OCR slips before matching: `O`→`0` and `l`/`I`→`1` inside numbers ("6O %", "l00%"), stray spaces
    ("6 0 %"), mixed case, accents.
  - Fibers: a dictionary of names and synonyms mapped to one saved word (spandex / elastane / Lycra → spandex, owner's choice 2026-12-04,
    "poliéster" → polyester). Reuses `MaterialParser` for the number + fiber pairs.
  - Care words: a phrase table mapped to existing `CareSymbol` codes ("machine wash cold" → `wash_30`,
    "tumble dry low" → `tumble_low`, "cool iron" → `iron_low`, "dry clean only" → `dryclean_any`, "do not
    bleach" → `bleach_no`…). Two phrases for the same slot: keep the first, list the other under "other lines".
  - Parts: headings like "Shell", "Lining", "Body", "Trim", "Contrast", "Filling", "Pocketing" (and their
    Spanish/French forms) set the part for the fibers that follow.
  - Languages: English plus the usual Spanish and French copies on the same tag (owner, 2026-12-04).
- **OCR engine** behind a tiny interface (`TagReader`: photo file in, text lines out), so the engine can be swapped
  without touching the parser or the screens. Choice: question 1.
- **Material parts** (owner's choice): `MaterialPart` gains `part: String? = null`. Materials are saved as JSON, so
  old items read back with no part: **no migration**, guarded by a `ConvertersTest` case. In the form, each
  material row gets a part dropdown (Shell, Lining, Body, Trim, Contrast, Filling, Pocketing, None) plus "Custom…",
  saved as text like sizes. Detail and search show it ("Lining: 100% cotton").
- **Second tag photo** (owner's choice): a new column `tagPhotoBackFile`, so the database goes to **schema
  version 2** with a real `Migration` (adds the column, existing items keep their one tag photo) and a migration
  test the owner runs in Android Studio. Edit and detail show both; delete removes both.
- **Light on the phone**: the reader is created when Read tag is tapped, runs off the main thread, and is closed
  after. It reads the saved tag photo (1600 px). If small print reads poorly at that size, we try reading the
  original before downscaling (no change to what's saved).
- Suggestions land in existing fields (materials, care symbols, notes); OCR adds nothing to the database.

## Accessibility
Read tag button and every checkbox 48 dp, with labels ("Use 60% cotton"); progress and result announced by
TalkBack; care suggestions show words, not icons alone; the sheet works at 200% font size.

## Tests
- `TagTextParserTest`: ~25 tag texts, including OCR slips, multi-language tags, shell/lining, nothing found.
  Best source: **real tags from your closet** (see "Owner first").
- The rule that suggestions only use codes that exist in `CareSymbol`.
- A check that the merged app manifest has no `INTERNET` permission (libraries can add it without asking).
- `ConvertersTest`: materials saved before parts existed still read back. Room migration test 1 → 2 (instrumented).

## Not in this phase
Reading the care **symbols** (pictures) is phase 3. Brand and size from the tag, live camera scanning, other scripts
(Chinese, Japanese…).

## PR plan
1. **Data**: material parts and the second tag photo (schema version 2 + `Migration` + tests), in the form and
   detail screens. Useful on its own, before any OCR.
2. **Parser**: `TagTextParser`, fiber, part and care-phrase tables, tests. No new libraries; runs on the PC only.
3. **Read tag**: OCR library, `TagReader`, the button and sheet, docs (`README.md`, `docs/USAGE.md`,
   `docs/STATUS.md`, license in `docs/DECISIONS.md`). The owner syncs, builds and tries it on real tags.

## Real tags (done 2026-12-04)
The owner typed out five real tags and sent photos: `app/src/test/resources/tags/` (texts and right answers);
photos in `testdata-local/tag-photos/` (git-ignored, for trying OCR in PR 3).

## Owner's answer: Tesseract to start (2026-12-04)
1. **OCR library**. Google's ML Kit terms say it sends usage metrics (device model, app name, timings,
   error codes; not the photo or its text) to Google, and the Google APIs Terms say "You will not interfere with
   this monitoring". Removing the internet permission to stop those metrics could count as interfering, and this
   repo is public. Not legal advice, but it's a real grey area, and keeping the permission breaks the project's
   "no internet, no telemetry" rule. Options, all free:
   - **Tesseract** (`tesseract4android`, Apache 2.0) (recommended to start). Fully open source, no Google code,
     nothing to disclose. Weaker on small, curved, shiny print: needs a sharp, flat, close photo; we clean the
     image up first (grayscale, contrast, straighten). Adds a few MB.
   - **PaddleOCR mobile models** (Apache 2.0) run through an open-source runtime. Usually much better than
     Tesseract on photos, but more of our own code (finding text boxes, decoding letters). It overlaps with phase 3
     (running a model on the phone), so it could come later as an upgrade behind the same `TagReader`.
   - **ML Kit, keeping the internet permission** and disclosing the metrics. Best accuracy, least work, but it
     changes a project rule.
