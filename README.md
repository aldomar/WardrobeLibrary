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

How to use it: `docs/USAGE.md`, also on the website: https://aldomar.github.io/WardrobeLibrary/ (guide,
privacy, and later the download). Built to work with TalkBack and large text.

In progress: reading the tag's text automatically, on the phone, with the open-source Tesseract OCR (Phase 2).
Then recognising care symbols with the camera (Phase 3).
See `PLAN.md` for the roadmap and `docs/STATUS.md` for where work stands.

## Built with
Kotlin and Jetpack Compose, with free, open-source libraries: Room (the on-phone database), Navigation Compose,
Coil (photo thumbnails) and kotlinx-serialization, plus a few Material icons. Licenses are listed in
`docs/DECISIONS.md`.
