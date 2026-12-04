package com.wardrobelibrary.model

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class MaterialTest {

    @Test
    fun parsePercentAcceptsCommonForms() {
        assertEquals(60.0, MaterialParser.parsePercent("60")!!, 0.0)
        assertEquals(60.0, MaterialParser.parsePercent("60%")!!, 0.0)
        assertEquals(2.5, MaterialParser.parsePercent(" 2,5 % ")!!, 0.0)
        assertEquals(100.0, MaterialParser.parsePercent("100")!!, 0.0)
    }

    @Test
    fun parsePercentRejectsNonsense() {
        assertNull(MaterialParser.parsePercent(""))
        assertNull(MaterialParser.parsePercent("abc"))
        assertNull(MaterialParser.parsePercent("0"))
        assertNull(MaterialParser.parsePercent("-5"))
        assertNull(MaterialParser.parsePercent("101"))
    }

    @Test
    fun parseListPercentFirstWithCommas() {
        assertEquals(
            listOf(MaterialPart("cotton", 60.0), MaterialPart("polyester", 40.0)),
            MaterialParser.parseList("60% cotton, 40% polyester"),
        )
    }

    @Test
    fun parseListPercentFirstWithoutCommas() {
        assertEquals(
            listOf(MaterialPart("Cotton", 97.0), MaterialPart("Elastane", 3.0)),
            MaterialParser.parseList("97% Cotton 3% Elastane"),
        )
    }

    @Test
    fun parseListFiberFirst() {
        assertEquals(
            listOf(MaterialPart("Wool", 80.0), MaterialPart("Polyamide", 20.0)),
            MaterialParser.parseList("Wool 80%, Polyamide 20%"),
        )
    }

    @Test
    fun parseListKeepsMultiWordFibers() {
        assertEquals(
            listOf(MaterialPart("organic cotton", 95.0), MaterialPart("elastane", 5.0)),
            MaterialParser.parseList("95%  organic   cotton; 5% elastane"),
        )
    }

    @Test
    fun parseListWithoutPercents() {
        assertEquals(
            listOf(MaterialPart("cotton", null), MaterialPart("linen", null)),
            MaterialParser.parseList("cotton, linen"),
        )
        assertEquals(emptyList<MaterialPart>(), MaterialParser.parseList("   "))
    }

    @Test
    fun displayFormatsPercent() {
        assertEquals("60% cotton", MaterialPart("cotton", 60.0).display())
        assertEquals("2.5% elastane", MaterialPart("elastane", 2.5).display())
        assertEquals("silk", MaterialPart("silk", null).display())
        assertEquals("Lining: 100% cotton", MaterialPart("cotton", 100.0, "Lining").display())
        assertEquals("Trim: leather", MaterialPart("leather", null, "Trim").display())
    }

    @Test
    fun eachPartIsCheckedOnItsOwn() {
        val coat = listOf(
            MaterialPart("wool", 80.0, "Shell"),
            MaterialPart("polyamide", 20.0, "Shell"),
            MaterialPart("viscose", 100.0, "Lining"),
        )
        assertEquals(emptyList<String>(), MaterialCheck.warnings(coat))
        assertEquals(
            listOf("Lining adds up to 90%, not 100%."),
            MaterialCheck.warnings(coat.dropLast(1) + MaterialPart("viscose", 90.0, "Lining")),
        )
    }

    @Test
    fun warningWordingWithAndWithoutParts() {
        assertEquals(
            listOf("These add up to 90%, not 100%."),
            MaterialCheck.warnings(listOf(MaterialPart("cotton", 60.0), MaterialPart("polyester", 30.0))),
        )
        assertEquals(
            listOf("Fibers without a part add up to 50%, not 100%."),
            MaterialCheck.warnings(listOf(MaterialPart("cotton", 50.0), MaterialPart("silk", 100.0, "Lining"))),
        )
    }

    @Test
    fun noWarningWhenItAddsUpTo100() {
        assertFalse(MaterialCheck.shouldWarn(listOf(MaterialPart("cotton", 60.0), MaterialPart("polyester", 40.0))))
        assertFalse(MaterialCheck.shouldWarn(listOf(MaterialPart("cotton", 97.5), MaterialPart("elastane", 2.5))))
    }

    @Test
    fun warningWhenItDoesNot() {
        assertTrue(MaterialCheck.shouldWarn(listOf(MaterialPart("cotton", 60.0), MaterialPart("polyester", 30.0))))
        assertTrue(MaterialCheck.shouldWarn(listOf(MaterialPart("polyester", 100.0), MaterialPart("acetate", 100.0))))
    }

    @Test
    fun noWarningWithoutPercents() {
        assertFalse(MaterialCheck.shouldWarn(listOf(MaterialPart("cotton", null))))
        assertFalse(MaterialCheck.shouldWarn(emptyList()))
        assertNull(MaterialCheck.totalPercent(listOf(MaterialPart("cotton", null))))
    }
}
