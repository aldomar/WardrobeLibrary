# Status

Read this first in a new conversation (`/pickup`). Keep it short: replace old status, don't add to it.
Session routine: `docs/SESSIONS.md`.

## Pick up here
_Rewritten at the end of every session (`/wrapup`)._
- Branch: `feature/phase2-read-tag` (Phase 2, PR 3 of 4). Plan: `docs/plans/phase2-tag-text.md`.
- Done: Phase 2 PR 1 (#6), the website (#7) and PR 2 (#8, parser) merged.
- Written on this branch, **not yet built**: Tesseract4Android 4.9.0 from JitPack (limited to its group),
  `tessdata_fast` eng/spa/fra in `app/src/main/assets/tessdata` (owner chose "fast"), `ocr/TagReader` +
  `ocr/TesseractTagReader`, `model/TagChoices` (+ `TagChoicesTest`, 8 tests), Read tag button and
  `ui/edit/TagChoicesSheet`, `NoInternetPermissionTest` (on the phone), docs (README, USAGE, DECISIONS, site).
  Model tests (TagChoices, ItemForm, TagTextParser: 43) pass with the scratch compiler; nothing Android compiled yet.
- It builds (owner; JitPack first failed because AVG antivirus re-signs HTTPS, fixed on the owner's PC). On the phone
  it reads little: the cardigan's care side nothing. `NoInternetPermissionTest` passes. PR 3 open as it is (#9).
  Measured on the PC (Tesseract 5.4 installed at `C:\Program Files\Tesseract-OCR`, same fast files): cropping +
  turning the tag is the big win (care 5 → 11 of 17); stitched and dotted tags stay unreadable.
- Next step: when PR 3 is merged, PR 4 on a new branch from `main`: `docs/plans/tag-crop.md` (agreed: crop screen
  opens automatically; scoring kit goes in `tools/ocr-eval/`). The kit is in `testdata-local/ocr-eval/`
  (`Prep.java`, `Score.kt`, `run.sh`, `crops.txt`; git-ignored): move it to `tools/ocr-eval/` with a short README.
- Handoff package: none.
- Owner first: review and merge PR 3. Later: screenshots from a few sample items for the website's home page. Sample item photos:
  Pexels (free license, no attribution needed); crop out brands and logos (the "unicef" box, the shoe insole).
  Links (move to `docs/DECISIONS.md` when the screenshots go on the site): pexels.com/photo/19878531 (oak wardrobe),
  /18984601 (dress in wardrobe), /6034060 (wardrobe with bag), /11689092 (floral dress in cabinet),
  /14440412 (traditional costumes on wall: the red robe).
- Nice to have later: the hand-wash care icon looks mitten-like and `steam_no` is busy; redraw if they bother you.
- Running Gradle from the VS Code terminal needs Android Studio's Java first:
  `$env:JAVA_HOME = "D:\Android\Android Studio\jbr"` (the Kotlin extension's bundled Java has no `jlink`).
  `testDebugUnitTest` takes ~10 minutes there, so run it in the background. For quick checks of pure-Kotlin code,
  the Kotlin compiler and JUnit jars in the Gradle cache run from a scratch folder in seconds (DECISIONS, parser). If KSP fails with "failed to make
  parent directories" (after a crash), run `gradlew --stop` and delete `app/build/generated/ksp` and `app/build/kspCaches`.

## Now
- Phase 0 done: empty Compose app runs on the phone (package `com.wardrobelibrary`).
- Phase 1 plan agreed: `docs/plans/phase1-catalog.md`. PR 1 (dependencies) and PR 2 (data + care symbols) merged.
- Phase 1 (catalog) done: PR 3 (screens) merged.
- Phase 2 (read the tag text) plan agreed 2026-12-04. PR 1 (data: parts, back-of-tag photo) merged. PR 2 (parser, #8) merged. PR 3 (Read tag, #9) open. PR 4 (crop the tag photo) planned and agreed.
- Website (GitHub Pages) live. Phase 2b (backup and restore) added to the roadmap.

## Open branches and PRs
- `setup/project`: merged.
- `feature/phase1-deps`: Phase 1, PR 1 (#3), merged.
- `feature/phase1-data`: Phase 1, PR 2 (#4), merged.
- `feature/phase1-screens`: Phase 1, PR 3 (#5), merged.
- `feature/phase2-data`: Phase 2, PR 1 (#6), merged.
- `feature/github-pages`: website (#7), merged.
- `feature/phase2-parser`: Phase 2, PR 2 (#8), merged.
- `feature/phase2-read-tag`: Phase 2, PR 3 (#9), open.

## Owner's working preferences
- Plans first, one phase at a time, each phase runnable on a real phone.
- Explain new concepts (ML training, OCR) as we go; the project is for learning as well as using.
- Free tools only; ask before anything resource-heavy.
- VS Code (with Claude Code) for writing code; Android Studio, on the same folder, for sync, builds and running on the phone.
