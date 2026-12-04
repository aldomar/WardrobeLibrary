# Plan: backup and restore (Phase 2b)

Status: **agreed 2026-12-04** (owner's answers at the bottom): restore replaces the closet, a new Settings screen
holds backup and the app's version, one PR.

## Why
The closet lives only inside the app: cloud backup is off on purpose (DECISIONS, 2026-12-03), so when the app
disappeared from the phone once, the closet went with it. The user needs to save the whole closet (items and
photos) to **one file in a folder they pick**, and bring it back later, on the phone, with no internet.
Needed before friends and family test the app.

## What the user can do
1. Closet screen, top bar: a **Settings** button (icon with a label) opens a new **Settings** screen, a place for
   later options too. Its **Backup** section has two buttons and a line saying when the last backup was saved
   ("Last backup: never" / "Last backup: 4 December 2026, 32 items"). At the bottom: **"Version 0.2 (build 2)"**,
   so the owner and testers can tell which build is on the phone (see "App version" below).
2. **Save a backup**: Android's own "Save to" screen opens with a suggested name, `wardrobe-backup-2026-12-04.zip`.
   The user picks the folder: Downloads, an SD card or USB stick, or any other place the phone offers. The app
   writes the file, checks it, and says "Backup saved: 32 items, 85 photos".
3. **Restore from a backup**: Android's "Open" screen; the user picks a backup file. The app checks it and asks
   "Replace your closet (12 items) with this backup (32 items, saved 4 December 2026)?" **Replace** / **Cancel**.
   Then "Closet restored: 32 items".
4. If the file can't be used, nothing in the closet changes and the app says why in words: "This isn't a Wardrobe
   Library backup", "This backup was made by a newer version of the app. Update the app first", "The file is
   damaged: 3 photos are missing".

Files in Downloads or on a card **stay when the app is uninstalled**, which is the point. The file is not
encrypted: anyone with the file can see the closet. `docs/USAGE.md` and the website's privacy page say so, and
that picking Google Drive in the "Save to" screen sends the file to the cloud (the user's choice; the app still has
no internet permission).

## What's in the backup file
A normal `.zip` file (opens on a PC too):
- `backup.json`: what this file is. `app: "Wardrobe Library"`, `formatVersion: 1`, `databaseVersion: 2` (for
  information), `appVersion`, `savedAt`, `itemCount`, `photoCount`.
- `items.json`: every item, written field by field (name, category code, colors, brand, size, materials, care codes,
  notes, photo file names, dates, **and its id**, so Phase 4's outfits will still point to the right items).
- `photos/`: the item and tag photos, copied as they are (already downscaled; no re-saving, no quality loss).
  Stored without compression (JPEGs don't shrink), so saving is fast. Rough size: 100 items with 3 photos each,
  about 60–100 MB.

**Not** a copy of the database file itself: a copy is tied to one schema version and Room's working files, while
`items.json` can be read by any later version of the app.

## Keeping the database version in step
- The **backup format** has its own version number, separate from the database's. Adding a column (a database
  change) normally means adding a field to `items.json` with a default, and **old backups still restore** (the new
  field is empty, as a Migration would leave it). `formatVersion` goes up only if old files can't be read that way.
- The app restores every format version it knows; a **newer** format is refused with "update the app first".
- Unknown category or care codes are kept as they are (saved ids are never renamed, so they stay meaningful).
- **Never-change invariant**: a small sample backup (format 1, two items, tiny photos) is committed under
  `app/src/test/resources/backup/` with a unit test that it always reads correctly. A comment beside the reader says
  so. Every later format or schema change must keep that test passing.

## How it's built
- **No new library, no new permission.** `java.util.zip` (part of Android) and kotlinx.serialization (already in the
  app). Folders are picked with Android's Storage Access Framework (`CreateDocument` / `OpenDocument`), which
  needs no storage permission.
- **Pure Kotlin, unit-tested** (`backup/BackupFormat`, no Android imports): items to JSON and back, version checks,
  checking a file before restoring (every photo the items name is in the zip; only plain `uuid.jpg` names, so a
  crafted file can't write outside the photos folder; size limits).
- **Android side** (`backup/ClosetBackup`; the zip itself is `backup/BackupArchive`, pure Kotlin): streams the
  zip to and from the picked file on a background thread, with a progress bar ("Saving photo 40 of 85").
  After saving, it reads the file back to check it.
- **Restore is all or nothing**: unpack into a private temporary folder and check everything first; copy the photos
  in; then, in one database transaction, replace all items; then delete photos no item uses any more. If any step
  fails before the transaction, the added photos are removed and the old closet is untouched.
- The date of the last backup is kept in a small settings file (not the database: no schema change).

## App version
Today the app is always `versionName "1.0"`, `versionCode 1`, so builds can't be told apart. From this PR:
- **Every PR that changes the app adds 1 to `versionCode`** and sets `versionName` to `"0.<versionCode>"`
  (this PR: build 2, `"0.2"`). **`1.0`** is kept for the first release to friends and family.
- Settings shows it (read from Android's package info, so no extra Gradle setting); `backup.json` records it.
- The rule goes in `docs/DECISIONS.md` and a comment beside `versionCode` in `app/build.gradle.kts` (a Gradle
  change: sync in Android Studio after).

## Accessibility
Buttons with words, 48 dp. The progress bar and every result are read out by TalkBack (live region). The Replace
question is a dialog with both counts in words, not color. Works at 200% font size.

## Tests
- `BackupFormatTest`: round trip (items to JSON and back, unchanged), the committed sample backup, a newer format
  refused, missing photo, bad file names (`../x.jpg`), not-a-backup zip, empty closet.
- On the phone (owner): save a backup to Downloads, add an item, restore, check the extra item is gone and the
  photos are back. Then **uninstall the app, reinstall, and restore**: the case that lost the closet.

## Not in this plan
- Automatic or scheduled backups, and a "you haven't backed up in a while" reminder (later, if wanted).
- Encrypting the file with a password.
- Choosing single items to restore, or adding a backup to the current closet (owner: restore is for moving to a
  new phone or reinstalling, dropping the old closet in place).

## PR plan
One PR (owner's choice): Settings screen and app version, `BackupFormat` + tests + sample file, save, all-or-nothing
restore with the Replace dialog, docs (`docs/USAGE.md`, README, website privacy page, STATUS, DECISIONS with the
backup format and the version rule).

## Owner's answers (2026-12-04)
1. **Replace only.** Restore is mostly for a new phone or a reinstall: drop the old closet in place.
2. A new **Settings** screen, which is also a good spot for the app's version number to track changes.
3. **One PR.**
