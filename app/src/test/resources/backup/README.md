# Sample backups (never edit)

`format1/` is a backup in format 1 (`BackupFormat.FORMAT_VERSION = 1`, database version 2), unpacked so it can
be read in a review: `backup.json`, `items.json` and three stand-in "photos" (a few bytes of text each; the backup
reader never decodes photos). `BackupFormatTest` zips the folder and checks it restores exactly as written here.

A backup saved today must restore in every later version of the app, so **never change these files to make a
test pass**. When the format changes, add a `format2/` beside it and keep testing both.

The shirt has a care code this version doesn't know (`a_code_from_the_future`): a backup keeps codes as they are.
