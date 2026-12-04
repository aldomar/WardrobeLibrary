package com.wardrobelibrary.model

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class SizeOptionsTest {

    @Test
    fun everyCategoryHasChoicesWithoutDuplicates() {
        Category.entries.forEach { category ->
            val options = SizeOptions.forCategory(category)
            assertTrue("$category has no sizes", options.isNotEmpty())
            assertEquals("$category has duplicates", options.size, options.toSet().size)
        }
    }

    @Test
    fun shoeSizesIncludeHalves() {
        val shoes = SizeOptions.forCategory(Category.SHOES)
        assertEquals("US 5", shoes.first())
        assertTrue("US 7.5" in shoes)
        assertTrue("US 13" in shoes)
        assertTrue("EU 38" in shoes)
    }

    @Test
    fun customSizeIsAnythingNotInTheList() {
        assertFalse(SizeOptions.isCustom("", Category.BOTTOMS))
        assertFalse(SizeOptions.isCustom("M", Category.BOTTOMS))
        assertFalse(SizeOptions.isCustom("8", Category.BOTTOMS))
        assertTrue(SizeOptions.isCustom("32×30", Category.BOTTOMS))
        assertTrue(SizeOptions.isCustom("M", Category.SHOES))
    }

    @Test
    fun paletteNamesAreUniqueAndFoundIgnoringCase() {
        val names = ColorPalette.colors.map { it.name.lowercase() }
        assertEquals(names.size, names.toSet().size)
        assertEquals("Navy", ColorPalette.find(" navy ")?.name)
        assertEquals(null, ColorPalette.find("Teal"))
    }
}
