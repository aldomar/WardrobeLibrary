# Wardrobe Library: roadmap

A loose roadmap, not a spec. Each phase gets its own one-page plan in `docs/plans/` when we start it,
and ends with something that runs on a real phone.

## Goal
Know what you own, how to care for it, and actually wear it.
Portfolio angle: on-device computer vision (a custom-trained model), OCR, clean Android architecture, accessibility.

## Phases
- [x] **0. Setup**: the owner creates an empty Compose project in Android Studio **at the repo root** (so VS Code and Android
      Studio open the same folder), checks it runs on the phone, then opens the folder in VS Code with the
      "Kotlin by JetBrains" extension and Claude Code. Add a Gradle-aware `.gitignore`, push to GitHub, first PR with these docs.
- [x] **1. Catalog**: add an item (photo + tag photo), category (tops, bottoms, dresses, outerwear, shoes,
      jewelry, bags, hair accessories…), colors, materials, care symbols from a **manual picker**, notes.
      Grid and detail screens, search and filters. Room + photos in app-private storage.
      Care symbols drawn as vector icons with spoken labels.
- [x] **2. Read the tag text**: on-device OCR of the tag photo, then pure-Kotlin parsing of fiber content
      ("60% cotton, 40% polyester") and care words ("machine wash cold") into suggested fields to confirm.
- [ ] **2b. Backup and restore** (owner, 2026-12-04, after the closet was lost once): save the closet (database and
      photos) to one file in a folder the user picks, and restore it, on the phone, no internet. Needed before
      friends and family test the app.
- [ ] **3. Read the care symbols**: pick a free, openly licensed dataset; train a small detector in free Colab
      (`ml/`); export to TFLite/LiteRT; run on the phone; suggestions with confidence, user confirms.
      Measure accuracy on a held-out set and write it up in `ml/README.md` (great portfolio material).
      **Worked as handoff packages** (`docs/SESSIONS.md`): the owner is new to model training, so the explaining,
      dataset choice, Colab steps and reading the results happen in a Claude desktop chat, step by step; VS Code sessions
      only do the app side (LiteRT, the scan screen). Expected packages: (a) dataset + license choice, (b) training plan
      and Colab notebook, (c) results review and model export, (d) app integration checklist. Notebooks live in `ml/`
      and open in Colab straight from GitHub; datasets and training runs stay out of git.
- [ ] **4. Outfits**: build an outfit from items and accessories, save, name, tag (work, weekend, event),
      "wore it today" log.
- [ ] **5. Closet insights**: not worn in N days, most and least worn, laundry groups ("these can wash together cold").

## Alongside the phases
- **Website** (GitHub Pages, `site/`): user guide, privacy, and later the download for friends and family testers.
  Plan: `docs/plans/github-pages.md`.
- **Design review** (the app is plain black and white for now), then **restyle the website to match** (owner, 2026-12-04).

## Ideas parking lot (not planned yet)
- Background removal for cleaner item photos (on-device only)
- Subcategories (shorts, skirts, pants…) and a seasonal tag (owner, 2026-12-03)
- Packing lists for a trip
- Outfit suggestions from what hasn't been worn lately
- Laundry-day reminders (local notifications only)
