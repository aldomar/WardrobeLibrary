# Real tag texts (owner's closet, 2026-12-04)

Typed out by the owner from real clothing tags, one file per item. Test cases for `TagTextParser`
(Phase 2, PR 2). Kept as typed, including slips like "A Frold" and "elástíco", because OCR makes similar ones.

The owner also sent photos of these tags. They are **not** in git (they show hands and the garments), but they show
the real layout, so the right answers below come from them. Two typed texts read across columns, the way OCR can:
they stay as they are, as tests of that.

## What each tag really says (the parser's right answer)

| File | Materials | Care symbols | Other |
|---|---|---|---|
| `cardigan.txt` | 100% acrylic | Machine wash cold, gentle; non-chlorine bleach; tumble dry low; iron low | Size L/G. "Turn inside out". Front and back of one tag. |
| `sweater.txt` | 100% cotton (excluding trims) | Hand wash; do not bleach; do not tumble dry; iron low; do not dry clean | Size M, Charcoal. Inside out, like colors, don't iron on studs. Two tags. |
| `shirt.txt` | Shell: 57% cotton, 38% recycled polyester, 5% spandex. Front lining: the same | Machine wash cold; non-chlorine bleach; tumble dry low; iron low | Like colors, remove promptly, don't iron on label. |
| `pants.txt` | 73% cotton, 23% polyester, **1% spandex, 3% other fiber** | Machine wash cold, gentle; do not bleach; line dry; iron medium | Size 6, Black. Typed **across two columns**: the photo shows 73% cotton + 1% spandex on the left, 23% polyester + 3% other fiber on the right. |
| `leather-jacket.txt` | Shell: 100% leather. Lining: 100% polyester. Filling: 100% polyester | None (no symbol for "leather expert") | Typed with words out of place; the tag reads "SHELL : 100 % LEATHER", "LINING : 100 % POLYESTER", "FILLER : 100 % POLYESTER", then Spanish ARMAZON / FORRO / FILLER with CUERO, POLIESTER. Care goes to notes: "Clean professionally by a leather or suede expert". |

Care words to symbols, as the tags use them: "cool iron" = iron low, "warm iron" = iron medium, "hand wash cold"
= hand wash, "only non-chlorine bleach when needed" = non-chlorine bleach.
