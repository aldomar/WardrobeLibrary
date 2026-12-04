package com.wardrobelibrary.data

import com.wardrobelibrary.model.MaterialPart
import org.junit.Assert.assertEquals
import org.junit.Test

class ConvertersTest {

    private val converters = Converters()

    @Test
    fun stringsRoundTrip() {
        val colors = listOf("Navy", "White", "Quote \" and comma ,")
        assertEquals(colors, converters.jsonToStrings(converters.stringsToJson(colors)))
        assertEquals(emptyList<String>(), converters.jsonToStrings(converters.stringsToJson(emptyList())))
    }

    @Test
    fun materialsRoundTrip() {
        val parts = listOf(MaterialPart("cotton", 60.0), MaterialPart("silk", null))
        assertEquals(parts, converters.jsonToMaterials(converters.materialsToJson(parts)))
    }

    /** The saved JSON format. If this fails, saved items would lose their materials: don't rename fields. */
    @Test
    fun materialsJsonFormatIsStable() {
        assertEquals(
            """[{"fiber":"cotton","percent":60.0},{"fiber":"silk","percent":null}]""",
            converters.materialsToJson(listOf(MaterialPart("cotton", 60.0), MaterialPart("silk", null))),
        )
        assertEquals(
            listOf(MaterialPart("wool", 100.0)),
            converters.jsonToMaterials("""[{"fiber":"wool","percent":100,"addedLater":"x"}]"""),
        )
    }

    /** Parts came in Phase 2. Materials saved before then have no "part" and must still read back. */
    @Test
    fun materialsSavedBeforePartsStillRead() {
        assertEquals(
            listOf(MaterialPart("cotton", 60.0, part = null)),
            converters.jsonToMaterials("""[{"fiber":"cotton","percent":60.0}]"""),
        )
    }

    @Test
    fun partIsSavedOnlyWhenSet() {
        assertEquals(
            """[{"fiber":"polyester","percent":100.0,"part":"Shell"},{"fiber":"cotton","percent":100.0}]""",
            converters.materialsToJson(listOf(MaterialPart("polyester", 100.0, "Shell"), MaterialPart("cotton", 100.0))),
        )
        val parts = listOf(MaterialPart("polyester", 100.0, "Shell"), MaterialPart("viscose", 100.0, "Lining"))
        assertEquals(parts, converters.jsonToMaterials(converters.materialsToJson(parts)))
    }
}
