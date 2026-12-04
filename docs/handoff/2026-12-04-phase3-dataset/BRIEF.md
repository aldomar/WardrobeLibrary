# Phase 3 (a): care-symbol dataset and license
Status: open
From: VS Code (Claude Code)   Date: 2026-12-04   Branch: `feature/phase3-care-symbols`

## The question
Phase 3 teaches the app to spot the **laundry care symbols** in a tag photo and pre-fill the care symbol picker.
Before any training, pick **which dataset(s)** to train on, and check each license lets us use it in a public repo
and an app shared with friends and family. Also pick the **training framework** (its license affects the model
and the app).

The owner is **new to model training**: explain as you go (what a dataset for object detection looks like, what
"labels" and "classes" are, why a held-out test set matters). Step by step, no jargon left unexplained.

Questions to answer:
1. Which openly licensed care-symbol datasets exist (Roboflow Universe, Kaggle, papers, GitHub...)? For each: license,
   number of images, which symbols it covers, photo style (real tags vs. clean drawings), box labels or not.
2. How well do their classes map onto the app's **39 symbols** (`CareSymbol.kt`)? Which of ours would have few or no
   examples? Is it fine for the model to cover only the common ones (the picker handles the rest)?
3. Framework: Ultralytics YOLO is AGPL-3.0. Compare with Apache/MIT options that export to **LiteRT (TFLite)** and
   train in **free Colab**: for example a TensorFlow / MediaPipe Model Maker detector, or others you'd suggest.
   Recommend one and say what its license means for this repo and the app.
4. A **real-world test set**: the owner has photos of real tags on the PC (`testdata-local/tag-photos/`, not in git;
   5 items, about 9 photos). Is that enough to judge the model honestly, and how should it be labelled?

## Already decided (don't reopen)
- The **manual picker always stays**; the model only pre-fills suggestions the user checks (DECISIONS 2026-12-03,
  "Care symbols, manual first"; CLAUDE.md "AI suggests, the user decides").
- The 39 symbols and their saved codes are fixed; codes are never renamed, only added (DECISIONS 2026-12-04,
  "Care symbols, data layer shape").
- Runs **on the phone**, no internet, no Google Play Services. Model runs only while its screen is open.
- Training in free Google Colab; notebooks in `ml/`; datasets and training runs stay out of git (`PLAN.md`, phase 3).
- Later packages: (b) training plan + notebook, (c) results and export, (d) app checklist. This one is only (a).

## Context to read
- `PLAN.md`: phase 3 paragraph.
- `docs/DECISIONS.md`: "Care symbols, manual first", "Care symbols, data layer shape", and "Open questions" at the
  bottom (dataset license, YOLO's AGPL).
- `app/src/main/java/com/wardrobelibrary/model/CareSymbol.kt`: the 39 symbols, their codes and words.
- `CLAUDE.md`: the project rules (free only, on-device, private, accessible).

## Constraints
- **Free only**: dataset, framework, Colab tier. No card, no trial, no paid labelling tool. If something might cost
  money, say so and offer a free option.
- License must allow: a public GitHub repo, a free sideloaded app, and training a model we ship. Note attribution
  each one needs (it goes in `docs/DECISIONS.md` and the app's about text).
- Model small enough for a mid-range Android phone (a few MB, under about 1 second per photo).
- Real tag photos matter more than clean drawings: tags are curved, stitched, faded, small.

## What to send back
`docs/handoff/2026-12-04-phase3-dataset/RESULT.md` with:
- **Decision**: the dataset(s) and framework chosen, with links, licenses and the attribution text.
- A short **table**: candidate datasets (license, images, symbols covered, real photos?), and why the others lost.
- **Class mapping**: dataset class → our `CareSymbol` code, plus our symbols left out for now.
- **Test set plan** for the owner's real tag photos.
- Text to add to `docs/DECISIONS.md` (dated entry, licenses) and to close the two "Open questions".
- **Next steps** as a checklist: what package (b) needs, and anything the owner must do first (accounts, downloads;
  all free).
