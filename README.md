# WardrobeLibrary
An Android app to help you document everything in your wardrobe: a photo of each piece, its care label,
materials and notes, so you can find things and wear what's at the back of the closet.

Everything stays on your phone: no account, no cloud, no ads, no tracking.

## What it does today
Phase 1, the catalog:
- A **closet** of photos you can search (name, brand, color, material, notes) and filter by category.
- **Add and edit items**: a photo and photos of both sides of the tag (taken with your camera app or chosen
  from your photos), name, category, colors, brand, size, materials with percentages and parts (shell, lining…),
  care symbols and notes.
- A **care symbol picker** where every symbol is shown with its meaning in words.
- An **item page** with the care instructions written out, and delete (which also removes the photos).

Phase 2, reading the tag:
- **Read tag** reads the text on the tag photos, on the phone, with the open-source Tesseract OCR, and suggests
  the materials (with their parts) and care instructions it finds. You tick what to use; nothing is saved until
  you tap Save. English tags, with their usual Spanish and French copies.
- **Crop the tag**: after each tag photo, a box to drag (or two corners to tap) around the tag, and buttons to
  turn it upright. Only the tag is kept, so Read tag sees bigger letters and no fabric around them.

Phase 2b, backup and restore:
- **Settings** has **Save a backup**: the whole closet, items and photos, in one `.zip` file in a folder you pick
  (Downloads, a card…), and **Restore from a backup**, which checks the file first and then replaces the closet.
  On the phone, no internet. Settings also shows the app's version.

How to use it: `docs/USAGE.md`, also on the website: https://aldomar.github.io/WardrobeLibrary/ (guide,
privacy, and later the download). Built to work with TalkBack and large text.

Next: recognising care symbols in the tag photo (Phase 3).
See `PLAN.md` for the roadmap and `docs/STATUS.md` for where work stands.

## Built with
Kotlin and Jetpack Compose, with free, open-source libraries: Room (the on-phone database), Navigation Compose,
Coil (photo thumbnails), kotlinx-serialization and Tesseract4Android (reading tag text, with Tesseract's
"fast" English, Spanish and French language files), plus a few Material icons. Licenses are listed in
`docs/DECISIONS.md`.
