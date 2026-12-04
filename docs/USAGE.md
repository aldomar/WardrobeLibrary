# Using Wardrobe Library

A short guide to the app as it is today. Everything you add stays on your phone.

## The closet
The app opens on **Closet**: a grid of photos of everything you've added, newest changes first.

- **Search**: type in the box at the top. It looks in names, brands, colors, materials (and their parts, so
  "lining" works) and notes. Several words
  narrow it down ("blue linen" finds items that mention both).
- **Categories**: tap **Tops** or **Bottoms** to see only those. For anything else, tap **More** and pick from the
  list (it shows how many items each category has); the chip then shows that category's name. Tap **All** to see
  everything again. The chosen chip has a check mark.
- Tap a photo to see the item. Tap **Add item** to add a new one.
- **Settings** (top right) has backup and restore, and the app's version.

## Adding or editing an item
1. **Photo**: tap **Take photo** to use your phone's camera app, or **Choose photo** to pick one you already have.
   Photos are copied into the app at a smaller size; they don't appear in your Gallery. **Remove photo** takes it off.
2. **Tag photo** (optional): a photo of the label inside the item, so you can check it later. Once it's set, a
   **Back of the tag** slot appears too: many tags print the materials on one side and the care on the other.
   After each new tag photo, **Crop the tag** opens (see below). A tag photo you already have can be cropped with
   **Crop tag photo**.
3. **Name** is the only thing you must fill in, for example "Blue linen shirt".
4. **Category**, **Brand**, **Size**: the size list changes with the category (letters, numbers, shoe sizes, or
   One size). If your size isn't there, choose **Custom…** and type it, for example 32×30.
5. **Colors**: tap every color the item has. If one is missing, type it under **Other color** and tap **Add color**.
6. **Materials**: tap **Add material** for each fiber on the tag, for example cotton 60 and polyester 40. If the
   tag lists parts separately (for example "Shell: 100% leather, Lining: 100% polyester"), choose the **part** for
   each fiber: Shell, Lining, Body, Trim, Contrast, Filling, Pocketing, or **Custom…** to type your own. Leave it
   on **Whole item** otherwise. Each part's percents should add up to 100; if they don't, the app tells you, but
   still saves.
7. **Care symbols**: tap **Choose care symbols** and tick what the care label shows. Each symbol is written out in
   words. Picking a second symbol of the same kind (for example a different wash temperature) replaces the first.
   Tap **Done** when finished.
8. **Notes**: anything else, for example "Gift from Mum" or "Needs a button".
9. Tap **Save**. To leave without saving, tap the **X** (or go back); if you changed anything, the app asks first.

## Cropping the tag
After you take or choose a tag photo, **Crop the tag** opens on it. Only the part in the box is kept, and it's what
**Read tag** reads, so the phone sees the letters bigger and isn't confused by the fabric around the tag.
- **Drag the corners** of the box to fit the tag, or drag inside the box to move it. If dragging is hard, **tap two
  opposite corners** of the tag instead (for example top left, then bottom right).
- **Turn left** / **Turn right** until the text on the tag reads left to right. The phone can only read upright text.
- **Done** keeps the part in the box. **Use whole photo** keeps all of it (turned, if you turned it).
  **Cancel** (the X, or going back) keeps the tag photo you had before.
- With TalkBack, the photo says where the box is ("Box around the middle, 49% of the photo"). Swipe up or down on
  it for actions: move the box up, down, left or right, or make it bigger or smaller.

## Reading the tag
Once an item has a tag photo, a **Read tag** button appears under the tag photos. It reads the words on the tag
(both sides, if you added the back) and suggests the materials and care for you. It works on your phone, without
the internet, and takes a few seconds (it reads each photo twice, in two ways); "Reading the tag…" shows meanwhile.

Then **Found on the tag** opens, with a tick box beside each suggestion:
- **Materials**, with their parts, for example "Lining: 100% polyester". Ticked ones **replace** the materials
  already in the form (it tells you if there are some). If the tag prints its percents in a separate column, the
  app says so: check that each percent goes with the right fiber.
- **Care**, each with its symbol and words. Ticked ones are added to the form's care symbols; one of the same kind
  (for example another wash temperature) replaces the one you had.
- **Add to notes**: other instructions found on the tag, such as "Turn inside out". Not ticked unless you tick them.
- **Show the text read from the tag**: everything the phone read, so you can see what it saw. You can select and
  copy part of it.

Tap **Use these** to fill in the form, or **Cancel** to leave it as it was. Nothing is saved until you tap **Save**,
so check the form first: reading isn't perfect.

Tips for a good read:
- Take the tag photo close up, flat and in focus, with good light and no glare. Smooth out wrinkles.
- Crop the tag snugly and turn it upright: this helps more than anything else.
- Stitched or woven letters and dotted print are hard for the phone to read; fill those in by hand for now.
- English tags work best; the Spanish and French copies on the same tag are understood too.
- If it can't find anything, try a sharper photo, or fill in materials and care by hand. The care symbols
  themselves (the pictures) aren't read yet: only the words.

## An item's page
Shows the big photo, details, materials (with their parts), the care instructions in words, both sides of the tag
and your notes.

- **Edit** (pencil) opens the form again.
- **Delete** (bin) asks first, then removes the item **and its photos** from your phone. This can't be undone.

## Backing up your closet
Your closet lives only in the app. To keep it safe, save a backup now and then, and always before you change
phones or uninstall the app.

**Save a backup**
1. On **Closet**, tap **Settings**, then **Save a backup**.
2. Android's "Save to" screen opens with a name like `wardrobe-backup-2026-12-04.zip`. Pick a folder, such as
   **Downloads**, and tap **Save**.
3. The app saves every item and photo into that one file, checks it, and says "Backup saved: 32 items, 85 photos".
   Settings shows when you last saved one.

Keep a copy somewhere other than the phone too (a computer, a USB stick): a backup on the phone doesn't help if the
phone is lost. The file is a normal `.zip`, so it opens on a computer. It isn't locked with a password, so anyone
with the file can see your closet. If you pick Google Drive in the "Save to" screen, the file goes to your Drive:
that's your choice; the app itself still never goes online.

**Restore a backup** (on a new phone, or after reinstalling the app)
1. Copy the backup file onto the phone if it isn't there (for example into Downloads).
2. Tap **Settings**, then **Restore from a backup**, and pick the file.
3. The app checks the whole file first, then asks "Replace your closet?" with how many items each has.
   **Restoring replaces every item in the app with the backup's.** It can't be undone: if the app already has
   items you want to keep, save a backup of them first.
4. Tap **Replace**. "Closet restored: 32 items".

If the file can't be used (it isn't a backup, it's damaged, or it was made by a newer version of the app), the app
says so and **nothing in your closet changes**.

## Accessibility
- Works with TalkBack: photos are described ("Photo of Blue linen shirt"), and care symbols are read as words
  ("Machine wash cold, 30 °C").
- Works with large text (up to 200%) and in dark theme. Choices are shown with check marks, not only with color.

## Your data
- No account, no internet, no ads, no tracking. Nothing is sent anywhere. Reading the tag happens on your phone too.
- Your closet is **not** copied to Google Drive backup. If you uninstall the app, your closet is deleted with it,
  unless you saved a backup (see "Backing up your closet").
- The app's version is at the bottom of **Settings** ("Version 0.2 (build 2)"). Mention it when you report a problem.
- When setting up a new phone, a direct phone-to-phone transfer can copy the app's data across.
