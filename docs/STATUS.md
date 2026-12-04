# Status

Read this first in a new conversation (`/pickup`). Keep it short: replace old status, don't add to it.
Session routine: `docs/SESSIONS.md`.

## Pick up here
_Rewritten at the end of every session (`/wrapup`)._
- Branch: `feature/phase3-care-symbols` (new, from `main`; STATUS and the handoff brief so far). No PR yet.
- Done: **Phase 2b (backup and restore) is finished**: PR #11 merged 2026-12-04. Settings screen with Save a backup,
  Restore from a backup and the app's version (now 0.2, build 2; rule in DECISIONS). Phone test passed: uninstalled,
  reinstalled, restored, everything back. Phase 2 (read the tag) finished before it (#6, #8, #9, #10).
- Half done: nothing.
- Next step: **Phase 3, read the care symbols** (`PLAN.md`), worked as handoff packages. First package (a):
  dataset, license and training framework, in a Claude desktop chat. When `RESULT.md` is back, bring it here.
- Handoff package: `docs/handoff/2026-12-04-phase3-dataset/` (open: `BRIEF.md` written, waiting for `RESULT.md`).
- Owner first: open a Claude desktop chat on the repo and paste the line from the handoff. Optional: run `tools/ocr-eval/eval.sh` on the PC (about 400 Tesseract readings,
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
- Website (GitHub Pages) live.
- Phase 2b (backup and restore) done: plan agreed and PR #11 merged 2026-12-04. Phase 3 (care symbols) is next.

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
- `feature/phase2b-backup`: Phase 2b (#11), merged.
- `feature/phase3-care-symbols`: Phase 3, handoff (a) first; no code yet.

## Owner's working preferences
- Plans first, one phase at a time, each phase runnable on a real phone.
- Explain new concepts (ML training, OCR) as we go; the project is for learning as well as using.
- Free tools only; ask before anything resource-heavy.
- VS Code (with Claude Code) for writing code; Android Studio, on the same folder, for sync, builds and running on the phone.
