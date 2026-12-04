package com.wardrobelibrary.model

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class CareSymbolTest {

    /**
     * Every code ever released. Codes are saved in the database, so this list may only GROW (new codes at
     * the end). If this test fails because a code changed or disappeared, put the old code back.
     */
    private val releasedCodes = listOf(
        "wash_30", "wash_30_permanent_press", "wash_30_gentle",
        "wash_40", "wash_40_permanent_press", "wash_40_gentle",
        "wash_50", "wash_50_permanent_press", "wash_60", "wash_60_permanent_press",
        "wash_70", "wash_95", "wash_hand", "wash_no",
        "bleach_any", "bleach_non_chlorine", "bleach_no",
        "tumble_normal", "tumble_low", "tumble_medium", "tumble_high", "tumble_no_heat", "tumble_no",
        "dry_line", "dry_drip", "dry_flat", "dry_shade",
        "iron_any", "iron_low", "iron_medium", "iron_high", "iron_no", "steam_no",
        "dryclean_any", "dryclean_p", "dryclean_f", "dryclean_no", "wetclean", "wetclean_no",
    )

    @Test
    fun releasedCodesStillExist() {
        val codes = CareSymbol.entries.map { it.code }.toSet()
        releasedCodes.forEach { assertTrue("Saved code '$it' was renamed or removed", it in codes) }
    }

    @Test
    fun codesAreUnique() {
        val codes = CareSymbol.entries.map { it.code }
        assertEquals(codes.size, codes.toSet().size)
    }

    @Test
    fun codesAreLowercaseSnakeCase() {
        CareSymbol.entries.forEach { assertTrue(it.code, it.code.matches(Regex("[a-z0-9_]+"))) }
    }

    @Test
    fun everySymbolHasWords() {
        CareSymbol.entries.forEach { assertTrue(it.name, it.label.isNotBlank()) }
    }

    @Test
    fun everyGroupHasSymbols() {
        CareGroup.entries.forEach { assertTrue(it.name, CareSymbol.inGroup(it).isNotEmpty()) }
    }

    @Test
    fun fromCodeFindsSymbolOrNull() {
        assertEquals(CareSymbol.WASH_30, CareSymbol.fromCode("wash_30"))
        assertNull(CareSymbol.fromCode("not_a_code"))
    }

    @Test
    fun pickingInSameSlotReplaces() {
        val picked = CareSymbol.toggle(setOf(CareSymbol.WASH_30), CareSymbol.WASH_40)
        assertEquals(setOf(CareSymbol.WASH_40), picked)
    }

    @Test
    fun pickingInOtherSlotOfSameGroupKeepsBoth() {
        val picked = CareSymbol.toggle(setOf(CareSymbol.TUMBLE_DRY_LOW), CareSymbol.DRY_FLAT)
        assertEquals(setOf(CareSymbol.TUMBLE_DRY_LOW, CareSymbol.DRY_FLAT), picked)
    }

    @Test
    fun pickingInOtherGroupKeepsBoth() {
        val picked = CareSymbol.toggle(setOf(CareSymbol.WASH_30), CareSymbol.DO_NOT_BLEACH)
        assertEquals(setOf(CareSymbol.WASH_30, CareSymbol.DO_NOT_BLEACH), picked)
    }

    @Test
    fun tappingAChosenSymbolRemovesIt() {
        val picked = CareSymbol.toggle(setOf(CareSymbol.WASH_30, CareSymbol.DO_NOT_BLEACH), CareSymbol.WASH_30)
        assertEquals(setOf(CareSymbol.DO_NOT_BLEACH), picked)
    }

    @Test
    fun washAndBleachAllowOnlyOne() {
        var picked = emptySet<CareSymbol>()
        CareSymbol.inGroup(CareGroup.WASH).forEach { picked = CareSymbol.toggle(picked, it) }
        assertEquals(1, picked.size)
        assertFalse(picked.isEmpty())
    }

    @Test
    fun sortedFollowsCareLabelOrder() {
        val sorted = CareSymbol.sorted(listOf(CareSymbol.DO_NOT_IRON, CareSymbol.WASH_30, CareSymbol.DO_NOT_BLEACH))
        assertEquals(listOf(CareSymbol.WASH_30, CareSymbol.DO_NOT_BLEACH, CareSymbol.DO_NOT_IRON), sorted)
    }
}
