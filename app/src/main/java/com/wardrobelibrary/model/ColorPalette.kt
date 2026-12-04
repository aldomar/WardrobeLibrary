package com.wardrobelibrary.model

/**
 * A color the user can tap in the form. Items save the [name] (plain text), never the swatch, so the
 * name is what search finds and what TalkBack reads. [argb] is only for the swatch; null for "Multicolor".
 */
data class NamedColor(val name: String, val argb: Long?)

object ColorPalette {
    val colors: List<NamedColor> = listOf(
        NamedColor("Black", 0xFF000000),
        NamedColor("White", 0xFFFFFFFF),
        NamedColor("Gray", 0xFF8E8E8E),
        NamedColor("Beige", 0xFFE3D3B4),
        NamedColor("Brown", 0xFF7B4A2A),
        NamedColor("Red", 0xFFD32F2F),
        NamedColor("Pink", 0xFFF48FB1),
        NamedColor("Orange", 0xFFF57C00),
        NamedColor("Yellow", 0xFFFDD835),
        NamedColor("Green", 0xFF388E3C),
        NamedColor("Blue", 0xFF1E88E5),
        NamedColor("Navy", 0xFF1A237E),
        NamedColor("Purple", 0xFF7B1FA2),
        NamedColor("Gold", 0xFFC9A227),
        NamedColor("Silver", 0xFFC0C0C0),
        NamedColor("Multicolor", null),
    )

    /** The palette entry called [name] (ignoring case), or null for a color the user typed in. */
    fun find(name: String): NamedColor? = colors.firstOrNull { it.name.equals(name.trim(), ignoreCase = true) }
}
