# Status

Read this first in a new conversation (`/pickup`). Keep it short: replace old status, don't add to it.
Session routine: `docs/SESSIONS.md`.

## Pick up here
_Rewritten at the end of every session (`/wrapup`)._
- Branch: `feature/github-pages`: website PR open (plan `docs/plans/github-pages.md`, agreed). Phase 2 PR 1
  (material parts, back-of-tag photo, schema version 2) is merged.
- Done: `site/` (home, privacy, guide made from `docs/USAGE.md` by pandoc), workflow `.github/workflows/pages.yml`.
  Pages is switched on (source: GitHub Actions). Roadmap: phase 2b backup/restore added; design review then
  restyle the site, noted in `PLAN.md`.
- Half done: nothing.
- Next step: Phase 2 PR 2 (parser): `TagTextParser` in pure Kotlin, tested against the owner's tag texts in
  `app/src/test/resources/tags/` (right answers in its README). No new libraries. New branch from `main`.
  Tag photos for PR 3 are in `testdata-local/tag-photos/` (git-ignored, this PC only).
- Handoff package: none.
- Owner first: merge the website PR, then check https://aldomar.github.io/WardrobeLibrary/ (first publish runs on
  merge, a minute or two). Later: screenshots from a few sample items for the home page.
- Nice to have later: the hand-wash care icon looks mitten-like and `steam_no` is busy; redraw if they bother you.
- Running Gradle from the VS Code terminal needs Android Studio's Java first:
  `$env:JAVA_HOME = "D:\Android\Android Studio\jbr"` (the Kotlin extension's bundled Java has no `jlink`).
  `testDebugUnitTest` takes ~10 minutes there, so run it in the background. If KSP fails with "failed to make
  parent directories" (after a crash), run `gradlew --stop` and delete `app/build/generated/ksp` and `app/build/kspCaches`.

## Now
- Phase 0 done: empty Compose app runs on the phone (package `com.wardrobelibrary`).
- Phase 1 plan agreed: `docs/plans/phase1-catalog.md`. PR 1 (dependencies) and PR 2 (data + care symbols) merged.
- Phase 1 (catalog) done: PR 3 (screens) merged.
- Phase 2 (read the tag text) plan agreed 2026-12-04. PR 1 (data: parts, back-of-tag photo) merged. Next: PR 2.
- Website (GitHub Pages) PR open. Phase 2b (backup and restore) added to the roadmap.

## Open branches and PRs
- `setup/project`: merged.
- `feature/phase1-deps`: Phase 1, PR 1 (#3), merged.
- `feature/phase1-data`: Phase 1, PR 2 (#4), merged.
- `feature/phase1-screens`: Phase 1, PR 3 (#5), merged.
- `feature/phase2-data`: Phase 2, PR 1 (#6), merged.
- `feature/github-pages`: website, PR open.

## Owner's working preferences
- Plans first, one phase at a time, each phase runnable on a real phone.
- Explain new concepts (ML training, OCR) as we go; the project is for learning as well as using.
- Free tools only; ask before anything resource-heavy.
- VS Code (with Claude Code) for writing code; Android Studio, on the same folder, for sync, builds and running on the phone.
