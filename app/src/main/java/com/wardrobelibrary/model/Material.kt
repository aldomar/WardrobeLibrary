package com.wardrobelibrary.model

import kotlinx.serialization.Serializable
import kotlin.math.abs
import kotlin.math.roundToLong

/**
 * One fiber in an item, e.g. 60% cotton. [percent] is null when the tag doesn't say.
 *
 * Saved as JSON (`{"fiber":"cotton","percent":60.0}`): NEVER RENAME the properties, or saved items lose
 * their materials. Guarded by `ConvertersTest`.
 */
@Serializable
data class MaterialPart(val fiber: String, val percent: Double?) {
    /** "60% cotton", or just "cotton" when there's no percent. */
    fun display(): String = if (percent == null) fiber else "${formatPercent(percent)}% $fiber"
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
    /** Sum of the percents given, or null if no part has a percent. */
    fun totalPercent(parts: List<MaterialPart>): Double? {
        val percents = parts.mapNotNull { it.percent }
        return if (percents.isEmpty()) null else percents.sum()
    }

    /**
     * True when the percents are given and don't add up to 100. The form shows a warning but still saves:
     * some tags list shell and lining separately (100% + 100%), and the user decides.
     */
    fun shouldWarn(parts: List<MaterialPart>): Boolean {
        val total = totalPercent(parts) ?: return false
        return abs(total - 100.0) > 0.05
    }
}
