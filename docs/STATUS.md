# Status

Read this first in a new conversation (`/pickup`). Keep it short: replace old status, don't add to it.
Session routine: `docs/SESSIONS.md`.

## Pick up here
_Rewritten at the end of every session (`/wrapup`)._
- Branch: `feature/phase1-screens` (Phase 1, PR 3). All four screens written and pushed; no PR opened yet.
- Done: closet grid (search, category chips), add/edit (camera + Photo Picker, downscaled photos, size dropdown with
  Custom…, colors, material rows, discard check), care symbol picker (full-screen dialog), item detail (edit, delete).
  Docs: `README.md`, new `docs/USAGE.md`, `docs/DECISIONS.md`. Compiles; 57 JVM unit tests pass. Not yet run on a phone.
- Half done: nothing in code. Phone testing pending (below).
- Next step: fix whatever the owner's phone test finds, then open the PR for PR 3. That finishes Phase 1 (tick `PLAN.md`).
- Handoff package: none.
- Owner first: sync Gradle in Android Studio (manifest changed: `WardrobeApp`, FileProvider), run on the phone and try:
  add an item with camera + tag photo; choose from photos; edit and cancel (asks first); delete; search and chips;
  TalkBack on the picker and detail; font size at max; dark theme. Check the care icons at real size in the picker
  (hand-wash icon is mitten-like; `steam_no` is busy).
- Running Gradle from the VS Code terminal needs Android Studio's Java first:
  `$env:JAVA_HOME = "D:\Android\Android Studio\jbr"` (the Kotlin extension's bundled Java has no `jlink`).

## Now
- Phase 0 done: empty Compose app runs on the phone (package `com.wardrobelibrary`).
- Phase 1 plan agreed: `docs/plans/phase1-catalog.md`. PR 1 (dependencies) and PR 2 (data + care symbols) merged.
- PR 3 (screens) written; waiting for a phone test before the PR.

## Open branches and PRs
- `setup/project`: merged.
- `feature/phase1-deps`: Phase 1, PR 1 (#3), merged.
- `feature/phase1-data`: Phase 1, PR 2 (#4), merged.
- `feature/phase1-screens`: Phase 1, PR 3, written and pushed, PR not opened yet.

## Owner's working preferences
- Plans first, one phase at a time, each phase runnable on a real phone.
- Explain new concepts (ML training, OCR) as we go; the project is for learning as well as using.
- Free tools only; ask before anything resource-heavy.
- VS Code (with Claude Code) for writing code; Android Studio, on the same folder, for sync, builds and running on the phone.
