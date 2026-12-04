package com.wardrobelibrary.model

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class ItemFormTest {

    @Test
    fun nameIsRequired() {
        assertNotNull(ItemForm(name = "  ").nameError)
        assertFalse(ItemForm(name = "").isValid)
        assertTrue(ItemForm(name = "Blue shirt").isValid)
    }

    @Test
    fun badPercentBlocksSaving() {
        val form = ItemForm(name = "Shirt", materials = listOf(MaterialRow("cotton", "abc")))
        assertNotNull(form.rowError(form.materials[0]))
        assertFalse(form.isValid)
    }

    @Test
    fun percentWithoutFiberBlocksSaving() {
        val form = ItemForm(name = "Shirt", materials = listOf(MaterialRow("", "40")))
        assertNotNull(form.rowError(form.materials[0]))
        assertFalse(form.isValid)
    }

    @Test
    fun emptyRowsAreFineAndNotSaved() {
        val form = ItemForm(
            name = "Shirt",
            materials = listOf(MaterialRow("  cotton ", "60%"), MaterialRow("", ""), MaterialRow("linen", "")),
        )
        assertTrue(form.isValid)
        assertEquals(listOf(MaterialPart("cotton", 60.0), MaterialPart("linen", null)), form.materialParts())
    }

    @Test
    fun percentsNotAddingUpTo100StillSave() {
        // A warning only (MaterialCheck.shouldWarn), never a block.
        val form = ItemForm(name = "Coat", materials = listOf(MaterialRow("wool", "100"), MaterialRow("viscose", "100")))
        assertTrue(form.isValid)
        assertTrue(MaterialCheck.shouldWarn(form.materialParts()))
    }

    @Test
    fun toggleColorAddsAndRemovesIgnoringCase() {
        val one = ItemForm().toggleColor("Blue")
        assertEquals(listOf("Blue"), one.colors)
        assertEquals(emptyList<String>(), one.toggleColor("blue").colors)
        assertEquals(one, one.toggleColor("   "))
    }

    @Test
    fun roundTripThroughItemIsUnchanged() {
        val item = Item(
            id = 7,
            name = "Blue linen shirt",
            category = Category.TOPS,
            colors = listOf("Blue", "White"),
            brand = "Acme",
            size = "M",
            materials = listOf(
                MaterialPart("linen", 55.0, "Shell"),
                MaterialPart("cotton", 45.0, "Shell"),
                MaterialPart("silk", null),
            ),
            careSymbols = listOf(CareSymbol.WASH_30, CareSymbol.DO_NOT_BLEACH),
            notes = "Gift",
            photoFile = "a.jpg",
            tagPhotoFile = "b.jpg",
            tagPhotoBackFile = "c.jpg",
            createdAt = 100,
            updatedAt = 200,
        )
        val form = ItemForm.from(item)
        // Unchanged form = nothing to discard.
        assertEquals(form, ItemForm.from(item))
        assertEquals(item, form.toItem(item))
    }

    @Test
    fun newItemTrimsTextAndSortsCareSymbols() {
        val item = ItemForm(
            name = "  Jeans ",
            category = Category.BOTTOMS,
            brand = " Levi ",
            careSymbols = setOf(CareSymbol.DO_NOT_IRON, CareSymbol.WASH_40),
        ).toItem(null)
        assertEquals(0L, item.id)
        assertEquals("Jeans", item.name)
        assertEquals("Levi", item.brand)
        assertEquals(Category.BOTTOMS, item.category)
        assertEquals(listOf(CareSymbol.WASH_40, CareSymbol.DO_NOT_IRON), item.careSymbols)
    }

    @Test
    fun partIsTrimmedAndBlankMeansWholeItem() {
        val form = ItemForm(
            name = "Coat",
            materials = listOf(MaterialRow("wool", "100", "  Hood   lining "), MaterialRow("cotton", "", "  ")),
        )
        assertEquals(
            listOf(MaterialPart("wool", 100.0, "Hood lining"), MaterialPart("cotton", null, null)),
            form.materialParts(),
        )
    }

    @Test
    fun photoFilesListsAllThree() {
        assertEquals(setOf("a.jpg", "c.jpg"), ItemForm(photoFile = "a.jpg", tagPhotoBackFile = "c.jpg").photoFiles())
        assertEquals(emptySet<String>(), ItemForm().photoFiles())
    }

    @Test
    fun noErrorOnCleanRow() {
        assertNull(ItemForm().rowError(MaterialRow("cotton", "2,5")))
    }
}
