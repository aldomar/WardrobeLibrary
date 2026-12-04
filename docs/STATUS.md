# Status

Read this first in a new conversation (`/pickup`). Keep it short: replace old status, don't add to it.
Session routine: `docs/SESSIONS.md`.

## Pick up here
_Rewritten at the end of every session (`/wrapup`)._
- Branch: `feature/phase1-screens` (Phase 1, PR 3): PR open, waiting for the owner to merge. **Phase 1 is done**
  once it's merged (`PLAN.md` ticked).
- Done: closet grid (search; All / Tops / Bottoms / More ▾ chips), add/edit (camera + Photo Picker, downscaled photos,
  size dropdown, colors, materials, discard check), care symbol picker, item detail (edit, delete). Owner tested on
  the phone and is happy. 59 JVM unit tests pass.
- Half done: nothing.
- Next step: after the merge, start Phase 2 (read the tag text) by writing `docs/plans/phase2-tag-text.md` on a new
  branch from `main`, and agreeing it with the owner before any code. Explain on-device OCR as we go.
- Handoff package: none.
- Owner first: merge the PR 3 pull request.
- Nice to have later: the hand-wash care icon looks mitten-like and `steam_no` is busy; redraw if they bother you.
- Running Gradle from the VS Code terminal needs Android Studio's Java first:
  `$env:JAVA_HOME = "D:\Android\Android Studio\jbr"` (the Kotlin extension's bundled Java has no `jlink`).

## Now
- Phase 0 done: empty Compose app runs on the phone (package `com.wardrobelibrary`).
- Phase 1 plan agreed: `docs/plans/phase1-catalog.md`. PR 1 (dependencies) and PR 2 (data + care symbols) merged.
- PR 3 (screens) open for review. Phase 1 (catalog) complete once merged. Next: Phase 2 plan.

## Open branches and PRs
- `setup/project`: merged.
- `feature/phase1-deps`: Phase 1, PR 1 (#3), merged.
- `feature/phase1-data`: Phase 1, PR 2 (#4), merged.
- `feature/phase1-screens`: Phase 1, PR 3, PR open.

## Owner's working preferences
- Plans first, one phase at a time, each phase runnable on a real phone.
- Explain new concepts (ML training, OCR) as we go; the project is for learning as well as using.
- Free tools only; ask before anything resource-heavy.
- VS Code (with Claude Code) for writing code; Android Studio, on the same folder, for sync, builds and running on the phone.
