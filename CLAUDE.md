# CLAUDE.md

Guidance for Claude Code in this repo. Keep this file short: it is loaded at the start of every session.

**Sessions are short** (a new chat per PR or after a break). Start with `/pickup` and end with `/wrapup`
(`.claude/commands/`); the routine and handoff packages for Claude desktop chats are in `docs/SESSIONS.md`.
Read only what "Pick up here" in `docs/STATUS.md` points to; open other docs when the task needs them.
Roadmap: `PLAN.md`. Why things are the way they are: `docs/DECISIONS.md`.

## Project
Wardrobe Library: an Android app (Kotlin + Jetpack Compose) for cataloguing clothes and accessories.
Each item has a photo, a photo of its tag, care symbols, materials and notes. Outfits are built from items,
so things at the back of the closet get worn. Care symbols and tag text are read **on the device**.
Sideloaded APK; a public GitHub repo that doubles as a portfolio piece.

## Rules
- **Never commit to `main`.** Work on a feature branch and open a pull request.
- **Never approve or merge pull requests.** The owner always does that.
- **Plan first** for any feature or data change: write `docs/plans/<feature>.md` (one page) and get it agreed before coding.
- **Ask before resource-heavy work** (Gradle builds, emulator runs, large downloads, model training).
- **Free only.** Every tool, library, model, dataset and service must be free. If anything could cost money
  (paid API, card required, trial), stop and ask. Record every third-party license in `docs/DECISIONS.md`.
- **On-device and private.** No accounts, cloud sync, analytics, ads, crash reporting or telemetry.
  No `INTERNET` permission unless a plan adds an opt-in feature that needs it. No Google Play Services.
- **Accessible by default (Section 508 / WCAG 2.2 AA).** Every image and icon has a TalkBack label
  (care symbols are read out as words, e.g. "Machine wash cold"), 48 dp touch targets, AA contrast,
  works at 200% font size, never color alone to show meaning.
- **AI suggests, the user decides.** Scan results are pre-filled suggestions the user can check and change;
  a manual picker always works without the model.
- **Light on the phone.** Camera and models run only while their screen is visible. Photos are saved downscaled.
- **Docs for every major change:** `README.md`, `docs/STATUS.md`, and `docs/USAGE.md` once it exists.
  Written for readers with limited technical experience.

## Keeping knowledge in the right place
Don't grow this file with history or feature details. Instead:
- A decision and its reason → `docs/DECISIONS.md` (dated, newest at the bottom).
- Rules for one area → a short `CLAUDE.md` in that folder (e.g. `ml/CLAUDE.md`).
- "Never change X" invariants → a comment beside the code **and** a unit test.
- At the end of each phase, check this file: anything not needed every session moves out.

## Layout (fill in as code arrives)
- `app/`: the Android app (package `com.wardrobelibrary`)
- `ml/`: model training notebooks and scripts (run in free Google Colab), dataset notes, exported model
- `docs/`: status, decisions, plans (`plans/`), handoff packages (`handoff/`), session routine (`SESSIONS.md`)
- `.claude/commands/`: `/pickup`, `/wrapup`, `/handoff <topic>`

## Tools: VS Code first, Android Studio for builds
- **Day-to-day work happens in VS Code** with Claude Code, opened on the repo root. The Kotlin extension there is the free
  "Kotlin by JetBrains" (alpha), so expect weaker Android support than Android Studio: rely on unit tests and builds, not the editor.
- **Android Studio opens the same repo root** (one Gradle project at the root, not a subfolder) for Gradle sync, builds,
  running on the phone or emulator, Compose previews, Logcat and the Layout Inspector. The owner does these.
- Don't edit the same file in both editors at once. After changing a Gradle file, remind the owner to sync in Android Studio.
- `./gradlew testDebugUnitTest` (pure-Kotlin unit tests) may run from the VS Code terminal **after asking**; full builds, installs
  and emulator runs are the owner's, in Android Studio.

## Conventions
- Storage: Room. Schema changes need a real `Migration`; never destructive fallback.
- Pure logic (symbol mapping, fiber parsing, outfit rules) has no Android imports, so it unit-tests on the JVM.
- Saved ids (care symbol codes, categories) are never renamed; new ones are added at the end.
