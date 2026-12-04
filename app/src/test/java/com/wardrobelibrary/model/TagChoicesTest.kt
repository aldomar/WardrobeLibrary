package com.wardrobelibrary.model

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class TagChoicesTest {

    private val found = TagSuggestions(
        materials = listOf(
            MaterialPart("cotton", 60.0, "Shell"),
            MaterialPart("polyester", 40.0, "Shell"),
            MaterialPart("cotton", 100.0, "Lining"),
        ),
        careSymbols = listOf(CareSymbol.WASH_HAND, CareSymbol.DO_NOT_BLEACH, CareSymbol.IRON_LOW),
        otherLines = listOf("Turn inside out", "Wash with like colors"),
    )
    private val choices = TagChoices(found, text = listOf("SHELL: 60% COTTON 40% POLYESTER"))

    @Test
    fun materialsAndCareStartTickedNotesDont() {
        assertEquals(setOf(0, 1, 2), choices.materials)
        assertEquals(found.careSymbols.toSet(), choices.care)
        assertTrue(choices.notes.isEmpty())
    }

    @Test
    fun tickedMaterialsReplaceTheFormsMaterials() {
        val form = ItemForm(name = "Coat", materials = listOf(MaterialRow("wool", "100")))
        assertTrue(choices.replacesMaterials(form))
        val filled = choices.toggleMaterial(1).applyTo(form)
        assertEquals(
            listOf(MaterialRow("cotton", "60", "Shell"), MaterialRow("cotton", "100", "Lining")),
            filled.materials,
        )
    }

    @Test
    fun noMaterialsTickedKeepsTheFormsMaterials() {
        val form = ItemForm(name = "Coat", materials = listOf(MaterialRow("wool", "100")))
        val none = choices.toggleMaterial(0).toggleMaterial(1).toggleMaterial(2)
        assertFalse(none.replacesMaterials(form))
        assertEquals(form.materials, none.applyTo(form).materials)
    }

    @Test
    fun careIsAddedAndReplacesTheSameSlot() {
        val form = ItemForm(careSymbols = setOf(CareSymbol.IRON_HIGH, CareSymbol.BLEACH_ANY, CareSymbol.DO_NOT_WASH))
        val filled = choices.toggleCare(CareSymbol.DO_NOT_BLEACH).applyTo(form)
        assertEquals(
            setOf(CareSymbol.WASH_HAND, CareSymbol.BLEACH_ANY, CareSymbol.IRON_LOW),
            filled.careSymbols,
        )
    }

    @Test
    fun tickedLinesGoToTheEndOfTheNotesOnce() {
        val form = ItemForm(notes = "Gift from Ana\nturn inside out\n")
        val filled = choices.toggleNote(0).toggleNote(1).applyTo(form)
        assertEquals("Gift from Ana\nturn inside out\nWash with like colors", filled.notes)
    }

    @Test
    fun emptyNotesGetJustTheLines() {
        val filled = choices.toggleNote(1).applyTo(ItemForm())
        assertEquals("Wash with like colors", filled.notes)
    }

    @Test
    fun nothingTickedChangesNothing() {
        val form = ItemForm(name = "Coat", notes = "Keep", careSymbols = setOf(CareSymbol.IRON_HIGH))
        val none = TagChoices(found, emptyList(), materials = emptySet(), care = emptySet())
        assertEquals(form, none.applyTo(form))
    }

    @Test
    fun percentsAreWrittenTheWayTheFormShowsThem() {
        val found = TagSuggestions(listOf(MaterialPart("spandex", 2.5), MaterialPart("linen", null)), emptyList(), emptyList())
        val filled = TagChoices(found, emptyList()).applyTo(ItemForm())
        assertEquals(listOf(MaterialRow("spandex", "2.5"), MaterialRow("linen", "")), filled.materials)
    }
}
