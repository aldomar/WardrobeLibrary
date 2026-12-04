# Handoff packages

One folder per handoff: `docs/handoff/YYYY-MM-DD-topic/` (for example `2027-01-10-phase3-dataset`).
How and when to use them: `docs/SESSIONS.md`.

## Files in a package
- `BRIEF.md` (written by whoever hands off), from the template below.
- `RESULT.md` (written by whoever answers): what was decided, files made, next steps as a checklist.
- Optional small supporting files: screenshots, a notebook, sample outputs, a short table of numbers.

## BRIEF.md template
```markdown
# <Topic>
Status: open | answered | closed
From: VS Code (Claude Code) | Claude desktop   Date: YYYY-MM-DD   Branch: <branch or none>

## The question
What needs deciding or doing, in a few lines.

## Already decided (don't reopen)
- ... (link to docs/DECISIONS.md entries)

## Context to read
- `path/to/file`: why it matters (keep this list short)

## Constraints
Free only; on-device; Section 508; anything specific to this topic.

## What to send back
The form of the answer: a decision, a plan, files to add, a checklist for Claude Code.
```
