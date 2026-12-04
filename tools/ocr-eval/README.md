# OCR scoring kit

A small PC toolkit for checking how well the app's tag reading works, so changes to it are **measured, not
guessed**. It was used to plan the "Crop the tag" step (`docs/plans/tag-crop.md`): it showed that cropping and
turning the tag, enlarging it 2× and reading it twice raised the care instructions found from 5 to 11 of 17.

It runs the same OCR engine as the app (Tesseract, with the app's own language files) on photos of real tags,
then scores the app's parser on what was read against a typed copy of each tag.

## What you need (all free)
- **Tesseract 5** for Windows (the UB Mannheim installer), in `C:\Program Files\Tesseract-OCR`. Another place:
  set `TESSERACT` to the full path of `tesseract.exe`.
- **Java**: Android Studio's own (`D:\Android\Android Studio\jbr`). Another place: set `JAVA` to `java.exe`.
- The **Gradle cache** from building the app once (the scorer borrows its Kotlin compiler from there).
- **Git Bash** to run the scripts.

## The photos (never in git)
Tag photos are private, so they stay on the PC in `testdata-local/tag-photos/` (git ignores `testdata-local/`).
Each is named after its item: `cardigan-front.jpg`, `shirt.jpg`, …. The typed copies of the tags, which are only
text, are in `app/src/test/resources/tags/` (also used by the parser's unit tests).

## The files
| File | What it does |
|---|---|
| `crops.txt` | For each photo: its name, how far to turn it upright, where the tag is (x, y, width, height in pixels of the upright photo), and how far to turn the cut-out so its text reads left to right. |
| `Prep.java` | Makes the versions of one photo to compare: whole and cropped; gray; enlarged 2×; contrast stretched; blurred; black and white. Runs as `java Prep.java …` (no compiling). |
| `run.sh` | Reads one prepared image with Tesseract in one page layout (3 automatic, 6 one block, 11 scattered text). |
| `Score.kt` | Runs the app's parser on each reading and counts materials and care instructions found, and wrong suggestions. Also tries combinations (join two readings, keep the most confident). |
| `score.sh` | Compiles `Score.kt` with the parser and prints the table. |
| `eval.sh` | Does all of it: prepare, read, score. |

## Running it
From the repo root, in Git Bash:

```bash
tools/ocr-eval/eval.sh
```

This takes a while: about 400 Tesseract readings. The results go to `testdata-local/ocr-eval-out/`. To score again
without reading again (after changing the parser, say):

```bash
tools/ocr-eval/score.sh testdata-local/ocr-eval-out
tools/ocr-eval/score.sh testdata-local/ocr-eval-out shirt:crop-up2s-psm6-t0   # also print one reading's text
```

Each row is one way of preparing and reading the photos. Each item's column shows materials found / on the tag,
then care instructions found / on the tag. The last column is the total, with the count of wrong suggestions.
**What the app does today** is the row `JOIN up2s 6+11` (cropped, enlarged, contrast stretched, read as one block
and as scattered text). The row `base-psm3-t0` is what Read tag did before cropping (PR 3).

## Adding a tag
1. Put its photo in `testdata-local/tag-photos/`.
2. Type the tag's text into `app/src/test/resources/tags/<item>.txt`.
3. Add a line to `crops.txt` and the item to the `items` list at the top of `Score.kt`.
