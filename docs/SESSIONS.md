# Sessions: starting, stopping and handing off

Work happens in short sessions: a new VS Code (Claude Code) chat for each PR, or after a break, so context stays
small. Bigger thinking (design reviews, the Phase 3 model work) happens in a Claude desktop chat. Nothing is
remembered between sessions except what is written in this repo, so every session starts and ends the same way.

## Starting a session (`/pickup` in Claude Code)
Read only these, in order, then stop and say what you'll do next:
1. `CLAUDE.md` (loaded automatically).
2. `docs/STATUS.md`, especially **"Pick up here"**: the branch, the last thing done, the next step.
3. The active plan it names in `docs/plans/`.
4. The handoff package it names, if any (`docs/handoff/<package>/`), starting with `RESULT.md` if it exists.
Then check `git status` and the current branch match "Pick up here". Read other docs only when the task needs them.

## Ending a session (`/wrapup` in Claude Code)
Do this at the end of a PR, before a break, or when the owner says "wrap up":
1. Commit work in progress to the feature branch (message starts with `WIP:` if unfinished). Never leave the only copy
   of work uncommitted, and never commit to `main`.
2. Rewrite **"Pick up here"** in `docs/STATUS.md` (replace it, don't add to it): branch, PR, what is done, what is half
   done (file and step), the exact next step, anything the owner must do first (sync Gradle, test on the phone, merge).
3. New decisions → `docs/DECISIONS.md`; a finished phase → tick `PLAN.md`; feature rules → a folder `CLAUDE.md`.
4. Tell the owner in one or two lines where things stand and what to say to start next time.

## Moving work between VS Code and a Claude desktop chat (handoff packages)
Use a package when a question needs a long conversation, research or hand-holding outside the code (model training,
dataset choice, a visual design review), so the coding sessions stay short.

- A package is a folder `docs/handoff/YYYY-MM-DD-topic/`. See `docs/handoff/README.md` for the template.
- **VS Code → desktop:** run `/handoff <topic>`. Claude Code writes `BRIEF.md` (the question, what's decided, the files
  that matter, what answer is needed back) and copies or links only the files needed. Commit it, then in the desktop chat
  connect the repo folder (or attach the package files) and say "Read `docs/handoff/<package>/BRIEF.md`".
- **Desktop → VS Code:** the desktop chat writes `RESULT.md` into the same folder: decisions, files it created, and the
  next steps for Claude Code as a checklist. Then `docs/STATUS.md` "Pick up here" points at it, so `/pickup` finds it.
- Lasting decisions from a package also go into `docs/DECISIONS.md`. Packages stay in git as a record; when one is done,
  mark its `BRIEF.md` status "closed".
- Keep packages small: no datasets, models over a few MB, photos of real clothes, or personal data.
