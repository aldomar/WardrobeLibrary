# Status

Read this first in a new conversation (`/pickup`). Keep it short: replace old status, don't add to it.
Session routine: `docs/SESSIONS.md`.

## Pick up here
_Rewritten at the end of every session (`/wrapup`)._
- Branch: `feature/phase1-data` (Phase 1, PR 2), PR #4 open, waiting for the owner's review.
- Done: categories, 39 care symbols (codes locked by tests) and their Compose icons, materials parsing, search,
  Room entity/DAO/database (schema v1 exported), repository that also deletes photo files. 40 JVM unit tests pass.
- Half done: nothing.
- Next step: after merge, start `feature/phase1-screens` from `main` for Phase 1, PR 3 (screens + README/USAGE).
- Handoff package: none.
- Owner first: in Android Studio, run `ItemDaoTest` (app/src/androidTest) on the phone or emulator and look at the
  care icon preview in `ui/care/CareSymbolIcon.kt`; then merge.
- Running Gradle from the VS Code terminal needs Android Studio's Java first:
  `$env:JAVA_HOME = "D:\Android\Android Studio\jbr"` (the Kotlin extension's bundled Java has no `jlink`).

## Now
- Phase 0 done: empty Compose app runs on the phone (package `com.wardrobelibrary`).
- Phase 1 plan agreed: `docs/plans/phase1-catalog.md`. PR 1 (dependencies) merged; PR 2 (data + care symbols) in review.
- Next: PR 3 (screens).

## Open branches and PRs
- `setup/project`: merged.
- `feature/phase1-deps`: Phase 1, PR 1 (#3), merged.
- `feature/phase1-data`: Phase 1, PR 2 (#4), in review.

## Owner's working preferences
- Plans first, one phase at a time, each phase runnable on a real phone.
- Explain new concepts (ML training, OCR) as we go; the project is for learning as well as using.
- Free tools only; ask before anything resource-heavy.
- VS Code (with Claude Code) for writing code; Android Studio, on the same folder, for sync, builds and running on the phone.
