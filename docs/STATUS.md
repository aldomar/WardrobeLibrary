# Status

Read this first in a new conversation (`/pickup`). Keep it short: replace old status, don't add to it.
Session routine: `docs/SESSIONS.md`.

## Pick up here
_Rewritten at the end of every session (`/wrapup`)._
- Branch: `feature/phase1-screens` (Phase 1, PR 3), just created from `main`; only this STATUS update so far, no PR yet.
- Done: PR 2 (#4) merged: categories, 39 care symbols + icons, materials, search, Room database v1, repository.
  `ItemDaoTest` passed on the phone; owner checked the icon preview.
- Half done: nothing.
- Next step: PR 3 from `docs/plans/phase1-catalog.md`: closet grid, add/edit (photo + tag photo, size dropdown,
  materials rows), care symbol picker, item detail; then `README.md`, new `docs/USAGE.md`, STATUS.
  Check the care icons at real size on the phone once the picker exists (hand-wash icon is mitten-like; `steam_no` is busy).
- Handoff package: none.
- Owner first: nothing.
- Running Gradle from the VS Code terminal needs Android Studio's Java first:
  `$env:JAVA_HOME = "D:\Android\Android Studio\jbr"` (the Kotlin extension's bundled Java has no `jlink`).

## Now
- Phase 0 done: empty Compose app runs on the phone (package `com.wardrobelibrary`).
- Phase 1 plan agreed: `docs/plans/phase1-catalog.md`. PR 1 (dependencies) and PR 2 (data + care symbols) merged.
- Next: PR 3 (screens).

## Open branches and PRs
- `setup/project`: merged.
- `feature/phase1-deps`: Phase 1, PR 1 (#3), merged.
- `feature/phase1-data`: Phase 1, PR 2 (#4), merged.
- `feature/phase1-screens`: Phase 1, PR 3, started.

## Owner's working preferences
- Plans first, one phase at a time, each phase runnable on a real phone.
- Explain new concepts (ML training, OCR) as we go; the project is for learning as well as using.
- Free tools only; ask before anything resource-heavy.
- VS Code (with Claude Code) for writing code; Android Studio, on the same folder, for sync, builds and running on the phone.
