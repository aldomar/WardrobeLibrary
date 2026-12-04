# Status

Read this first in a new conversation (`/pickup`). Keep it short: replace old status, don't add to it.
Session routine: `docs/SESSIONS.md`.

## Pick up here
_Rewritten at the end of every session (`/wrapup`)._
- Branch: `feature/phase1-deps` (Phase 1, PR 1), PR #3 open, waiting for the owner's review.
- Done: dependencies added (Room, KSP, Navigation, Coil, serialization), old versions updated, Kotlin 2.2.10 → 2.4.10,
  cloud backup off, Claude Code commands moved to `.claude/commands/`.
- Half done: nothing.
- Next step: after merge, start `feature/phase1-data` from `main` for Phase 1, PR 2 (data + care symbols).
- Handoff package: none.
- Owner first: Gradle sync + build in Android Studio, check the blank app still runs on the phone, then merge.

## Now
- Phase 0 done: empty Compose app runs on the phone (package `com.wardrobelibrary`).
- Phase 1 plan agreed: `docs/plans/phase1-catalog.md`. PR 1 (dependencies) in review.
- Next: PR 2 (data + care symbols), then PR 3 (screens).

## Open branches and PRs
- `setup/project`: merged.
- `feature/phase1-deps`: Phase 1, PR 1 (#3), in review.

## Owner's working preferences
- Plans first, one phase at a time, each phase runnable on a real phone.
- Explain new concepts (ML training, OCR) as we go; the project is for learning as well as using.
- Free tools only; ask before anything resource-heavy.
- VS Code (with Claude Code) for writing code; Android Studio, on the same folder, for sync, builds and running on the phone.
