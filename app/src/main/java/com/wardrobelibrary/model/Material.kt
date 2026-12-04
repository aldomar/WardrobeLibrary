package com.wardrobelibrary.model

import kotlinx.serialization.Serializable
import kotlin.math.abs
import kotlin.math.roundToLong

/**
 * One fiber in an item, e.g. 60% cotton. [percent] is null when the tag doesn't say. [part] is the piece of the
 * garment it belongs to ("Shell", "Lining"), or null for the whole item.
 *
 * Saved as JSON (`{"fiber":"cotton","percent":60.0}`, plus `"part":"Lining"` when set): NEVER RENAME the
 * properties, or saved items lose their materials. [part] was added later with a default, so materials saved
 * before it existed still read back (no database migration). Guarded by `ConvertersTest`.
 */
@Serializable
data class MaterialPart(val fiber: String, val percent: Double?, val part: String? = null) {
    /** "60% cotton", "Lining: 100% cotton", or just "cotton" when there's no percent. */
    fun display(): String {
        val amount = if (percent == null) fiber else "${formatPercent(percent)}% $fiber"
        return if (part == null) amount else "$part: $amount"
    }
}

/** Parts offered in the form's dropdown. Saved as text, like sizes, so this list can change freely. */
object MaterialParts {
    val common: List<String> = listOf("Shell", "Lining", "Body", "Trim", "Contrast", "Filling", "Pocketing")
}

/** 60.0 -> "60", 2.5 -> "2.5". */
fun formatPercent(value: Double): String {
    val tenths = (value * 10).roundToLong()
    return if (tenths % 10 == 0L) (tenths / 10).toString() else "${tenths / 10}.${abs(tenths % 10)}"
}

object MaterialParser {
    private const val NUMBER = """(\d{1,3}(?:[.,]\d+)?)"""
    private val percentFirst = Regex("""$NUMBER\s*%\s*([\p{L}][\p{L}'\- ]*)""")
    private val fiberFirst = Regex("""([\p{L}][\p{L}'\- ]*?)\s*$NUMBER\s*%""")

    /**
     * Reads what the user typed in a percent box: "60", "60%", " 2,5 % ". Returns null if it isn't a
     * number above 0 and at most 100.
     */
    fun parsePercent(text: String): Double? {
        val cleaned = text.trim().removeSuffix("%").trim().replace(',', '.')
        val value = cleaned.toDoubleOrNull() ?: return null
        return value.takeIf { it > 0.0 && it <= 100.0 }
    }

    /**
     * Reads a whole materials line, as typed or (from phase 2) read off a tag:
     * "60% cotton, 40% polyester", "60% Cotton 40% Polyester", "Cotton 60%, Polyester 40%",
     * or just "cotton, linen" (no percents).
     */
    fun parseList(text: String): List<MaterialPart> {
        val trimmed = text.trim()
        if (trimmed.isEmpty()) return emptyList()
        if ('%' !in trimmed) {
            return trimmed.split(',', ';', '/', '\n')
                .map { cleanFiber(it) }
                .filter { it.isNotEmpty() }
                .map { MaterialPart(it, null) }
        }
        return if (trimmed.first().isDigit()) {
            percentFirst.findAll(trimmed).mapNotNull { part(fiber = it.groupValues[2], number = it.groupValues[1]) }
        } else {
            fiberFirst.findAll(trimmed).mapNotNull { part(fiber = it.groupValues[1], number = it.groupValues[2]) }
        }.toList()
    }

    private fun part(fiber: String, number: String): MaterialPart? {
        val name = cleanFiber(fiber)
        val percent = parsePercent(number)
        return if (name.isEmpty() || percent == null) null else MaterialPart(name, percent)
    }

    private fun cleanFiber(text: String): String = text.trim().replace(Regex("""\s+"""), " ")
}

object MaterialCheck {
    /** Sum of the percents given, or null if no fiber has a percent. */
    fun totalPercent(parts: List<MaterialPart>): Double? {
        val percents = parts.mapNotNull { it.percent }
        return if (percents.isEmpty()) null else percents.sum()
    }

    /**
     * One note per part whose percents are given and don't add up to 100 ("Lining adds up to 90%, not 100%.").
     * Each part (shell, lining…) is checked on its own; fibers without a part count as one group. The form
     * shows these but still saves: the user decides.
     */
    fun warnings(parts: List<MaterialPart>): List<String> {
        val groups = parts.groupBy { it.part }
        return groups.mapNotNull { (part, fibers) ->
            val total = totalPercent(fibers) ?: return@mapNotNull null
            if (abs(total - 100.0) <= 0.05) return@mapNotNull null
            val subject = when {
                part != null -> "$part adds"
                groups.size == 1 -> "These add"
                else -> "Fibers without a part add"
            }
            "$subject up to ${formatPercent(total)}%, not 100%."
        }
    }

    fun shouldWarn(parts: List<MaterialPart>): Boolean = warnings(parts).isNotEmpty()
}
