package com.wardrobelibrary.model

/**
 * The "Found on the tag" sheet: what was read and which suggestions the user has ticked. Pure Kotlin, so the
 * rules for filling in the form unit-test on the PC.
 *
 * Materials and care start ticked; leftover lines (offered for the notes) start unticked.
 *
 * @property text every line the phone read, so the user can see what it saw.
 * @property materials indexes into `found.materials` that are ticked.
 * @property notes indexes into `found.otherLines` that are ticked.
 */
data class TagChoices(
    val found: TagSuggestions,
    val text: List<String>,
    val materials: Set<Int> = found.materials.indices.toSet(),
    val care: Set<CareSymbol> = found.careSymbols.toSet(),
    val notes: Set<Int> = emptySet(),
) {
    fun toggleMaterial(index: Int) = copy(materials = materials.toggle(index))
    fun toggleCare(symbol: CareSymbol) = copy(care = care.toggle(symbol))
    fun toggleNote(index: Int) = copy(notes = notes.toggle(index))

    /** True if using the ticked materials would replace materials already in [form] (the sheet says so). */
    fun replacesMaterials(form: ItemForm): Boolean = materials.isNotEmpty() && form.materialParts().isNotEmpty()

    /**
     * The form with the ticked suggestions filled in. Nothing is saved: the user still taps Save.
     * - Ticked materials **replace** the form's materials (none ticked: the form's stay).
     * - Ticked care symbols are **added**; one replaces a symbol in the same slot (the picker's rule).
     * - Ticked lines are added to the end of the notes, each on its own line, unless the notes already have it.
     */
    fun applyTo(form: ItemForm): ItemForm {
        val chosenMaterials = found.materials.filterIndexed { i, _ -> i in materials }
        val careSymbols = care.fold(form.careSymbols) { current, symbol ->
            current.filterTo(mutableSetOf()) { it.slot != symbol.slot } + symbol
        }
        val existingNotes = form.notes.lines().map { it.trim().lowercase() }.toSet()
        val newLines = found.otherLines
            .filterIndexed { i, _ -> i in notes }
            .filter { it.trim().lowercase() !in existingNotes }
        val notesText = if (newLines.isEmpty()) {
            form.notes
        } else {
            (listOf(form.notes.trimEnd()).filter { it.isNotEmpty() } + newLines).joinToString("\n")
        }
        return form.copy(
            materials = if (chosenMaterials.isEmpty()) form.materials else chosenMaterials.map { it.toRow() },
            careSymbols = careSymbols,
            notes = notesText,
        )
    }

    private fun MaterialPart.toRow() = MaterialRow(fiber, percent?.let(::formatPercent) ?: "", part ?: "")

    private fun <T> Set<T>.toggle(value: T): Set<T> = if (value in this) this - value else this + value
}
