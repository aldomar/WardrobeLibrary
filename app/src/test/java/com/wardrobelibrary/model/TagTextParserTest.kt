package com.wardrobelibrary.model

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class TagTextParserTest {

    private fun tag(name: String): TagSuggestions {
        val text = checkNotNull(javaClass.classLoader?.getResource("tags/$name")) { "missing tags/$name" }.readText()
        return TagTextParser.parse(text)
    }

    private fun codes(s: TagSuggestions) = s.careSymbols.map { it.code }

    // ---- Real tags (app/src/test/resources/tags/, right answers in its README) -------------------------

    @Test
    fun cardigan() {
        val s = tag("cardigan.txt")
        assertEquals(listOf(MaterialPart("acrylic", 100.0)), s.materials) // Spanish "ACRILICO" counted once
        assertEquals(listOf("wash_30_gentle", "bleach_non_chlorine", "tumble_low", "iron_low"), codes(s))
        assertTrue(s.otherLines.any { it.equals("TURN INSIDE OUT", ignoreCase = true) })
        assertFalse(s.checkPercents)
    }

    @Test
    fun sweater() {
        val s = tag("sweater.txt")
        assertEquals(listOf(MaterialPart("cotton", 100.0)), s.materials) // Cotton / Coton / Algodón once
        assertEquals(listOf("wash_hand", "bleach_no", "tumble_no", "iron_low", "dryclean_no"), codes(s))
        // "Do not iron on studs" is about one spot, not "do not iron": it stays a note.
        assertTrue(s.otherLines.any { it.contains("DO NOT IRON ON STUDS", ignoreCase = true) })
        assertTrue(s.otherLines.any { it.contains("Excluding embroidery", ignoreCase = true) })
        // The Spanish and French copies of the care text don't come back as notes.
        assertFalse(s.otherLines.any { it.contains("Lavar", ignoreCase = true) || it.contains("Laver", ignoreCase = true) })
    }

    @Test
    fun shirt() {
        val s = tag("shirt.txt")
        val fibers = listOf("cotton" to 57.0, "recycled polyester" to 38.0, "spandex" to 5.0)
        val expected = fibers.map { (f, p) -> MaterialPart(f, p, "Shell") } +
            fibers.map { (f, p) -> MaterialPart(f, p, "Front lining") }
        assertEquals(expected, s.materials)
        assertEquals(listOf("wash_30", "bleach_non_chlorine", "tumble_low", "iron_low"), codes(s))
        assertTrue(s.otherLines.any { it.contains("REMOVE PROMPTLY", ignoreCase = true) })
        assertTrue(s.otherLines.any { it.contains("DO NOT IRON ON LABEL", ignoreCase = true) })
    }

    @Test
    fun pantsColumnsAreReadButFlaggedForChecking() {
        val s = tag("pants.txt")
        // The text reads "73% 23%" then the fibers, and "3% 1%" then the fibers: the columns are mixed up.
        // Cotton and polyester pair up right. The tag really says 1% spandex and 3% other fiber, but the typed
        // text lists 3% first; nothing in the text says which is which, so the parser asks the user to check.
        assertEquals(MaterialPart("cotton", 73.0), s.materials[0])
        assertEquals(MaterialPart("polyester", 23.0), s.materials[1])
        assertEquals(setOf("spandex", "other fiber"), s.materials.drop(2).map { it.fiber }.toSet())
        assertEquals(setOf(1.0, 3.0), s.materials.drop(2).map { it.percent }.toSet())
        assertEquals(4, s.materials.size)
        assertTrue(s.checkPercents)
        assertEquals(listOf("wash_30_gentle", "bleach_no", "dry_line", "iron_medium"), codes(s))
        assertTrue(s.otherLines.any { it.contains("TURN GARMENT INSIDE OUT", ignoreCase = true) })
    }

    @Test
    fun leatherJacket() {
        val s = tag("leather-jacket.txt")
        // "LEATHER" is read above "SHELL 100 %" and still pairs with it. The typed "FILLER: 100" has no fiber
        // or % after it, so there is nothing to suggest for the filling.
        assertEquals(
            listOf(MaterialPart("leather", 100.0, "Shell"), MaterialPart("polyester", 100.0, "Lining")),
            s.materials,
        )
        assertEquals(emptyList<String>(), codes(s)) // no symbol for "leather expert"
        // ...so the care sentence goes to the notes; "leather" and "suede" in it are not materials.
        assertTrue(s.otherLines.any { it.contains("CLEAN PROFESSIONALLY BY A LEATHER OR SUEDE EXPERT") })
    }

    // ---- OCR slips ------------------------------------------------------------------------------------

    @Test
    fun lettersReadAsDigitsInsidePercents() {
        val s = TagTextParser.parse("6O% COTTON 4O% POLYESTER")
        assertEquals(listOf(MaterialPart("cotton", 60.0), MaterialPart("polyester", 40.0)), s.materials)
        assertEquals(listOf(MaterialPart("wool", 100.0)), TagTextParser.parse("l00% WOOL").materials)
        assertEquals(listOf(MaterialPart("silk", 100.0)), TagTextParser.parse("IOO% SILK").materials)
    }

    @Test
    fun straySpacesInsidePercents() {
        val s = TagTextParser.parse("6 0 % cotton 4 0 % polyester")
        assertEquals(listOf(MaterialPart("cotton", 60.0), MaterialPart("polyester", 40.0)), s.materials)
    }

    @Test
    fun wordsAreNotMistakenForPercents() {
        assertEquals(null, TagTextParser.percentValue("oil"))
        assertEquals(60.0, TagTextParser.percentValue("6o")!!, 0.0)
        assertEquals(23.0, TagTextParser.percentValue("73 23")!!, 0.0) // too big together: the last number
        assertEquals(2.5, TagTextParser.percentValue("2,5")!!, 0.0)
    }

    @Test
    fun mixedCaseAndAccents() {
        val s = TagTextParser.parse("100% Poliéster")
        assertEquals(listOf(MaterialPart("polyester", 100.0)), s.materials)
    }

    // ---- Materials ------------------------------------------------------------------------------------

    @Test
    fun synonymsMapToOneSavedWord() {
        val s = TagTextParser.parse("95% Algodón 5% Lycra")
        assertEquals(listOf(MaterialPart("cotton", 95.0), MaterialPart("spandex", 5.0)), s.materials)
    }

    @Test
    fun fiberBeforePercent() {
        val s = TagTextParser.parse("Cotton 60%, Polyester 40%")
        assertEquals(listOf(MaterialPart("cotton", 60.0), MaterialPart("polyester", 40.0)), s.materials)
        assertFalse(s.checkPercents)
    }

    @Test
    fun decimalPercent() {
        val s = TagTextParser.parse("97,5% cotton 2,5% elastane")
        assertEquals(listOf(MaterialPart("cotton", 97.5), MaterialPart("spandex", 2.5)), s.materials)
    }

    @Test
    fun fibersWithoutPercents() {
        val s = TagTextParser.parse("COTTON / LINEN")
        assertEquals(listOf(MaterialPart("cotton", null), MaterialPart("linen", null)), s.materials)
    }

    @Test
    fun partsInEnglishSpanishAndFrenchCountOnce() {
        val s = TagTextParser.parse(
            "SHELL: 100% NYLON\nLINING: 100% POLYESTER\nEXTERIOR: 100% NAILON\nFORRO: 100% POLIESTER\nDOUBLURE: 100% POLYESTER",
        )
        assertEquals(listOf(MaterialPart("nylon", 100.0, "Shell"), MaterialPart("polyester", 100.0, "Lining")), s.materials)
    }

    @Test
    fun partWordInASentenceIsNotAHeading() {
        val s = TagTextParser.parse("100% cotton (excluding trim and lining)")
        assertEquals(listOf(MaterialPart("cotton", 100.0)), s.materials)
    }

    @Test
    fun fiberWithoutPercentStaysInItsPart() {
        val s = TagTextParser.parse("Lining: polyester\nShell: 100% cotton")
        assertEquals(listOf(MaterialPart("cotton", 100.0, "Shell")), s.materials)
    }

    @Test
    fun modifierAfterFiberInSpanish() {
        val s = TagTextParser.parse("60% algodón 40% poliéster reciclado")
        assertEquals(listOf(MaterialPart("cotton", 60.0), MaterialPart("recycled polyester", 40.0)), s.materials)
    }

    // ---- Care -----------------------------------------------------------------------------------------

    @Test
    fun negativesWinOverThePhraseInsideThem() {
        val s = TagTextParser.parse("DO NOT TUMBLE DRY. DO NOT DRY CLEAN. DO NOT BLEACH. DO NOT IRON.")
        assertEquals(listOf("bleach_no", "tumble_no", "iron_no", "dryclean_no"), codes(s))
    }

    @Test
    fun phraseWrapsOntoTheNextLine() {
        val s = TagTextParser.parse(listOf("MACHINE WASH", "WARM, PERMANENT", "PRESS CYCLE"))
        assertEquals(listOf("wash_40_permanent_press"), codes(s))
    }

    @Test
    fun celsiusAndOtherCareWords() {
        val s = TagTextParser.parse("Machine wash 40°C. Tumble dry medium. Dry flat. Hot iron. Dry clean only.")
        assertEquals(listOf("wash_40", "tumble_medium", "dry_flat", "iron_high", "dryclean_any"), codes(s))
    }

    @Test
    fun clashingPhraseKeepsTheFirstAndListsTheOther() {
        val s = TagTextParser.parse("MACHINE WASH COLD\nMACHINE WASH WARM")
        assertEquals(listOf("wash_30"), codes(s))
        assertTrue(s.otherLines.any { it == "MACHINE WASH WARM" })
    }

    @Test
    fun frenchOnlyCare() {
        val s = TagTextParser.parse("Laver en machine à 30°C. Ne pas blanchir. Sécher à plat. Repasser à basse température.")
        assertEquals(listOf("wash_30", "bleach_no", "dry_flat", "iron_low"), codes(s))
    }

    @Test
    fun everySuggestedSymbolIsOneTheAppKnows() {
        // The rule tables return CareSymbol values, never codes; check every saved code still round-trips.
        val text = listOf("cardigan.txt", "sweater.txt", "shirt.txt", "pants.txt", "leather-jacket.txt")
        for (name in text) {
            for (symbol in tag(name).careSymbols) assertEquals(symbol, CareSymbol.fromCode(symbol.code))
        }
    }

    // ---- Nothing found --------------------------------------------------------------------------------

    @Test
    fun nothingUseful() {
        val s = TagTextParser.parse("MADE IN CHINA\nRN 12345")
        assertTrue(s.foundNothing)
        assertEquals(emptyList<String>(), s.otherLines)
        assertTrue(TagTextParser.parse("").foundNothing)
    }
}
