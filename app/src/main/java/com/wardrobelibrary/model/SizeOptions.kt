package com.wardrobelibrary.model

/**
 * The choices in the size dropdown, by category. Sizes are saved as plain text, so this list can change freely:
 * a saved size that isn't in the list simply shows as a custom size.
 */
object SizeOptions {
    const val ONE_SIZE = "One size"

    val LETTERS: List<String> = listOf("XXS", "XS", "S", "M", "L", "XL", "XXL", "XXXL")

    /** US women's numeric sizes 0 to 20. */
    val NUMERIC: List<String> = (0..20 step 2).map { it.toString() }

    /** US shoe sizes 5 to 13 in half sizes, then EU 35 to 47. */
    val SHOES: List<String> =
        (10..26).map { "US " + formatPercent(it / 2.0) } + (35..47).map { "EU $it" }

    fun forCategory(category: Category): List<String> = when (category) {
        Category.TOPS, Category.OUTERWEAR, Category.OTHER -> LETTERS + ONE_SIZE
        Category.BOTTOMS, Category.DRESSES -> LETTERS + NUMERIC + ONE_SIZE
        Category.SHOES -> SHOES
        Category.JEWELRY, Category.BAGS, Category.HAIR -> listOf(ONE_SIZE)
    }

    /** True when [size] is filled in but isn't one of the dropdown's choices for [category]. */
    fun isCustom(size: String, category: Category): Boolean =
        size.isNotBlank() && size.trim() !in forCategory(category)
}
