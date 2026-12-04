# Status

Read this first in a new conversation (`/pickup`). Keep it short: replace old status, don't add to it.
Session routine: `docs/SESSIONS.md`.

## Pick up here
_Rewritten at the end of every session (`/wrapup`)._
- Branch: `feature/phase2b-backup` (from `main`). Phase 2b built (one PR, not opened yet).
- Done: **Phase 2 (read the tag) is finished**: PRs #6, #8, #9, #10 merged (#10: Crop the tag, 2026-12-04). Clear
  printed tags read well on the phone; stitched, woven and dotted tags still struggle (accepted for now).
- Half done: **Phase 2b, backup and restore**: built; owner's phone test passed 2026-12-04 (saved to Downloads,
  uninstalled, reinstalled to an empty closet, restored: everything back). Version is now 0.2 (build 2).
- Next step: owner reviews and merges the Phase 2b PR (plan `docs/plans/phase2b-backup.md`).
- Handoff package: none.
- Owner first: review the Phase 2b PR. Optional: run `tools/ocr-eval/eval.sh` on the PC (about 400 Tesseract readings,
  takes a while) to check the kit end to end; then delete the old copy in `testdata-local/ocr-eval/`.
- Later, for hard tags (stitched, woven, dotted): try the bigger "best" language files on the PC first with the kit,
  or PaddleOCR behind `TagReader`; Phase 3 reads the care symbols from the picture anyway.
  Later: screenshots from a few sample items for the website's home page. Sample item photos:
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
  Never run Gradle here while Android Studio builds or syncs: the two break Kotlin's caches ("Could not close
  incremental caches"). Fix: `gradlew --stop`, delete `app/build/kotlin`, build again.

## Now
- Phase 0 done: empty Compose app runs on the phone (package `com.wardrobelibrary`).
- Phase 1 plan agreed: `docs/plans/phase1-catalog.md`. PR 1 (dependencies) and PR 2 (data + care symbols) merged.
- Phase 1 (catalog) done: PR 3 (screens) merged.
- Phase 2 (read the tag text) plan agreed 2026-12-04. PR 1 (data: parts, back-of-tag photo) merged. PR 2 (parser, #8) merged. PR 3 (Read tag, #9) merged. PR 4 (crop the tag photo, #10) merged. Phase 2 done: clear print reads well, stitched and dotted tags still struggle.
- Website (GitHub Pages) live. Phase 2b (backup and restore) plan agreed 2026-12-04, built, being tested.

## Open branches and PRs
- `setup/project`: merged.
- `feature/phase1-deps`: Phase 1, PR 1 (#3), merged.
- `feature/phase1-data`: Phase 1, PR 2 (#4), merged.
- `feature/phase1-screens`: Phase 1, PR 3 (#5), merged.
- `feature/phase2-data`: Phase 2, PR 1 (#6), merged.
- `feature/github-pages`: website (#7), merged.
- `feature/phase2-parser`: Phase 2, PR 2 (#8), merged.
- `feature/phase2-read-tag`: Phase 2, PR 3 (#9), merged.
- `feature/phase2-tag-crop`: Phase 2, PR 4 (#10), merged.
- `feature/phase2b-backup`: Phase 2b (backup and restore, Settings, version 0.2), PR not opened yet.

## Owner's working preferences
- Plans first, one phase at a time, each phase runnable on a real phone.
- Explain new concepts (ML training, OCR) as we go; the project is for learning as well as using.
- Free tools only; ask before anything resource-heavy.
- VS Code (with Claude Code) for writing code; Android Studio, on the same folder, for sync, builds and running on the phone.
