# Status

Read this first in a new conversation (`/pickup`). Keep it short: replace old status, don't add to it.
Session routine: `docs/SESSIONS.md`.

## Pick up here
_Rewritten at the end of every session (`/wrapup`)._
- Branch: `feature/phase2-data` (Phase 2, PR 1 of 3): PR open. Plan agreed: `docs/plans/phase2-tag-text.md`
  (OCR = Tesseract, not ML Kit; reason in `docs/DECISIONS.md`).
- Done in PR 1: material parts (Shell, Lining… per fiber, saved in the materials JSON, no migration), back-of-tag
  photo (database schema version 2 + `MIGRATION_1_2` + `MigrationTest`), per-part "adds up to 100%" notes, search
  by part. 67 JVM unit tests pass. Owner's real tag texts saved in `app/src/test/resources/tags/` with the right
  answers in its README; the tag photos are in `testdata-local/tag-photos/` (git-ignored, this PC only).
- Half done: nothing.
- Next step: after the merge, PR 2 (parser): `TagTextParser` in pure Kotlin, tested against the owner's tag texts.
  No new libraries. New branch from `main`.
- Handoff package: none.
- Owner first: run the instrumented tests in Android Studio (`MigrationTest`, `ItemDaoTest`), try parts and the
  back-of-tag photo on the phone (the existing closet must survive the upgrade), then merge.
- Nice to have later: the hand-wash care icon looks mitten-like and `steam_no` is busy; redraw if they bother you.
- Running Gradle from the VS Code terminal needs Android Studio's Java first:
  `$env:JAVA_HOME = "D:\Android\Android Studio\jbr"` (the Kotlin extension's bundled Java has no `jlink`).
  `testDebugUnitTest` takes ~10 minutes there, so run it in the background. If KSP fails with "failed to make
  parent directories" (after a crash), run `gradlew --stop` and delete `app/build/generated/ksp` and `app/build/kspCaches`.

## Now
- Phase 0 done: empty Compose app runs on the phone (package `com.wardrobelibrary`).
- Phase 1 plan agreed: `docs/plans/phase1-catalog.md`. PR 1 (dependencies) and PR 2 (data + care symbols) merged.
- Phase 1 (catalog) done: PR 3 (screens) merged.
- Phase 2 (read the tag text) plan agreed 2026-12-04. PR 1 (data: parts, back-of-tag photo) open.

## Open branches and PRs
- `setup/project`: merged.
- `feature/phase1-deps`: Phase 1, PR 1 (#3), merged.
- `feature/phase1-data`: Phase 1, PR 2 (#4), merged.
- `feature/phase1-screens`: Phase 1, PR 3 (#5), merged.
- `feature/phase2-data`: Phase 2, PR 1, PR open.

## Owner's working preferences
- Plans first, one phase at a time, each phase runnable on a real phone.
- Explain new concepts (ML training, OCR) as we go; the project is for learning as well as using.
- Free tools only; ask before anything resource-heavy.
- VS Code (with Claude Code) for writing code; Android Studio, on the same folder, for sync, builds and running on the phone.
