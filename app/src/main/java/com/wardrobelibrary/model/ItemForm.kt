package com.wardrobelibrary.model

/**
 * One materials row in the form, as typed: the percent stays text until it's saved. [part] is "" for none
 * (the whole item), or a part such as "Lining".
 */
data class MaterialRow(val fiber: String = "", val percent: String = "", val part: String = "")

/**
 * What the add / edit screen holds while the user types. Pure Kotlin, so its rules unit-test on the JVM.
 * Comparing two forms with `==` tells whether anything changed (for "Discard changes?").
 */
data class ItemForm(
    val name: String = "",
    val category: Category = Category.TOPS,
    val colors: List<String> = emptyList(),
    val brand: String = "",
    val size: String = "",
    val materials: List<MaterialRow> = emptyList(),
    val careSymbols: Set<CareSymbol> = emptySet(),
    val notes: String = "",
    val photoFile: String? = null,
    val tagPhotoFile: String? = null,
    val tagPhotoBackFile: String? = null,
) {
    val nameError: String?
        get() = if (name.isBlank()) "Add a name, for example Blue linen shirt" else null

    /** The problem with one materials row, or null. A row with no fiber and no percent is fine (it isn't saved). */
    fun rowError(row: MaterialRow): String? = when {
        row.percent.isNotBlank() && MaterialParser.parsePercent(row.percent) == null ->
            "Percent must be a number above 0, up to 100"
        row.fiber.isBlank() && row.percent.isNotBlank() -> "Add the fiber, for example cotton"
        else -> null
    }

    val isValid: Boolean
        get() = nameError == null && materials.none { rowError(it) != null }

    /** The materials that will be saved: rows with a fiber only. */
    fun materialParts(): List<MaterialPart> = materials
        .filter { it.fiber.isNotBlank() }
        .map { MaterialPart(clean(it.fiber), MaterialParser.parsePercent(it.percent), clean(it.part).ifEmpty { null }) }

    /** Every photo file the form currently uses. */
    fun photoFiles(): Set<String> = setOfNotNull(photoFile, tagPhotoFile, tagPhotoBackFile)

    /** Adds the color if it isn't chosen yet (ignoring case), removes it if it is. */
    fun toggleColor(color: String): ItemForm {
        val clean = color.trim()
        if (clean.isEmpty()) return this
        val existing = colors.firstOrNull { it.equals(clean, ignoreCase = true) }
        return copy(colors = if (existing != null) colors - existing else colors + clean)
    }

    /**
     * The item to save. [original] is the item being edited (keeps its id and creation time), or null for a
     * new item.
     */
    fun toItem(original: Item?): Item = (original ?: Item(name = "", category = category)).copy(
        name = name.trim(),
        category = category,
        colors = colors,
        brand = brand.trim(),
        size = size.trim(),
        materials = materialParts(),
        careSymbols = CareSymbol.sorted(careSymbols),
        notes = notes.trim(),
        photoFile = photoFile,
        tagPhotoFile = tagPhotoFile,
        tagPhotoBackFile = tagPhotoBackFile,
    )

    companion object {
        fun from(item: Item) = ItemForm(
            name = item.name,
            category = item.category,
            colors = item.colors,
            brand = item.brand,
            size = item.size,
            materials = item.materials.map {
                MaterialRow(it.fiber, it.percent?.let(::formatPercent) ?: "", it.part ?: "")
            },
            careSymbols = item.careSymbols.toSet(),
            notes = item.notes,
            photoFile = item.photoFile,
            tagPhotoFile = item.tagPhotoFile,
            tagPhotoBackFile = item.tagPhotoBackFile,
        )

        private fun clean(text: String) = text.trim().replace(Regex("""\s+"""), " ")
    }
}
