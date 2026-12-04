package com.wardrobelibrary.model

import java.text.Normalizer

/**
 * What the parser found on a tag: suggestions the user checks before anything is saved.
 *
 * @property materials fibers with their percent and part, in tag order, each counted once even when the tag
 *   repeats it in Spanish or French.
 * @property careSymbols care instructions read from words, in care-label order, at most one per slot.
 * @property otherLines English phrases the parser didn't use ("Turn inside out", "Wash with like colors"),
 *   plus any care phrase that clashed with one already found. Offered for the item's notes.
 * @property checkPercents true when the percents were printed apart from their fibers (in columns), so which
 *   percent goes with which fiber is a guess the user should check.
 */
data class TagSuggestions(
    val materials: List<MaterialPart>,
    val careSymbols: List<CareSymbol>,
    val otherLines: List<String>,
    val checkPercents: Boolean = false,
) {
    /** Nothing useful: the sheet says "Couldn't read materials or care words…". */
    val foundNothing: Boolean get() = materials.isEmpty() && careSymbols.isEmpty()
}

internal object TagText {
    /**
     * Lowercase, accents removed ("Poliéster" -> "poliester"), and **the same length** as [text], so a match
     * found in the cleaned text points at the same characters in the original.
     */
    fun normalize(text: String): String {
        val out = StringBuilder(text.length)
        for (c in text) {
            val base = Normalizer.normalize(c.toString(), Normalizer.Form.NFD)[0]
            out.append(base.lowercaseChar())
        }
        return out.toString()
    }
}

/**
 * Turns the text lines OCR read off a tag into [TagSuggestions]. Pure Kotlin: no Android imports, so it is
 * unit-tested on the PC against real tag texts (`app/src/test/resources/tags/`).
 *
 * Materials are read as a stream of words, not line by line, because OCR often breaks a tag's layout:
 * a fiber can wrap onto the next line ("38% RECYCLED" / "POLYESTER"), come before its percent
 * ("COTTON 60%"), or a row of percents can come before a row of fibers when the tag has columns
 * ("73% 23%" / "COTTON ALGODÓN POLYESTER POLIÉSTER"). Percents and fibers wait in two queues and pair up in order.
 */
object TagTextParser {

    fun parse(lines: List<String>): TagSuggestions {
        val text = lines.joinToString("\n")
        val norm = TagText.normalize(text)
        val used = BooleanArray(text.length)
        val care = readCare(norm, used)
        val materials = MaterialReader(norm, used).read()
        return TagSuggestions(
            materials = materials.parts,
            careSymbols = care,
            otherLines = otherLines(text, norm, used),
            checkPercents = materials.guessed,
        )
    }

    fun parse(text: String): TagSuggestions = parse(text.lines())

    // ---- Care ---------------------------------------------------------------------------------------------

    private class CareHit(val range: IntRange, val symbol: CareSymbol)

    private fun readCare(norm: String, used: BooleanArray): List<CareSymbol> {
        val hits = CarePhrases.rules
            .flatMap { rule -> rule.regex.findAll(norm).mapNotNull { m -> rule.symbolFor(m)?.let { CareHit(m.range, it) } } }
            .sortedWith(compareBy<CareHit> { it.range.first }.thenByDescending { it.range.last })
        val chosen = LinkedHashMap<CareSlot, CareSymbol>()
        var lastEnd = -1
        for (hit in hits) {
            if (hit.range.first <= lastEnd) continue // overlaps a phrase already taken
            lastEnd = hit.range.last
            val existing = chosen[hit.symbol.slot]
            when {
                existing == null -> chosen[hit.symbol.slot] = hit.symbol
                existing != hit.symbol -> continue // clash: keep the first; this phrase stays in "other lines"
            }
            markUsed(used, hit.range)
        }
        return CareSymbol.sorted(chosen.values)
    }

    // ---- Materials ----------------------------------------------------------------------------------------

    private sealed class Token(val range: IntRange) {
        class Percent(range: IntRange, val value: Double) : Token(range)
        class Word(range: IntRange, val text: String) : Token(range)
        class Number(range: IntRange) : Token(range)
        class Colon(range: IntRange) : Token(range)
    }

    private class MaterialsFound(val parts: List<MaterialPart>, val guessed: Boolean)

    private class Fiber(val name: String, val ranges: List<IntRange>, val part: String?)
    private class Found(val part: MaterialPart, val ranges: List<IntRange>)

    // A number of 1 to 3 digits before "%", allowing OCR slips: O/o for 0, l/I/| for 1, a stray space ("6 0 %").
    private val percentRegex = Regex("""(?<![\p{L}\d])([0-9oil|](?: ?[0-9oil|]){0,2}(?:[.,]\d+)?)\s*%""")
    private val otherTokenRegex = Regex("""\p{L}+|\d+|:""")

    /** After this many unrelated words, a percent or fiber still waiting for its partner is given up on. */
    private const val MAX_GAP_WORDS = 3

    private val fiberEntries: List<Pair<List<String>, String>> =
        TagVocabulary.fibers.map { (name, saved) -> name.split(' ') to saved }
    private val partEntries: List<Pair<List<String>, String>> =
        TagVocabulary.parts.map { (name, part) -> name.split(' ') to part }

    private class MaterialReader(private val norm: String, private val used: BooleanArray) {
        private val tokens = tokenize()
        private val found = mutableListOf<Found>()
        private val pendingPercents = ArrayDeque<Token.Percent>()
        private val pendingFibers = ArrayDeque<Fiber>()
        private val unpaired = mutableListOf<Fiber>()
        private var part: String? = null
        private var lastFiber: String? = null
        private var gap = 0
        private var columns = false
        private var guessed = false

        fun read(): MaterialsFound {
            var i = 0
            while (i < tokens.size) {
                i = heading(i) ?: fiber(i) ?: step(i)
            }
            val result = if (found.isNotEmpty()) {
                found
            } else {
                // No percents anywhere ("COTTON / LINEN"): offer the fibers alone.
                (unpaired + pendingFibers).map { Found(MaterialPart(it.name, null, it.part), it.ranges) }
            }
            val seen = mutableSetOf<Pair<String?, String>>()
            val parts = result.mapNotNull { f ->
                f.ranges.forEach { markUsed(used, it) }
                // A Spanish or French copy repeats a fiber in the same part: count it once.
                if (seen.add(f.part.part to f.part.fiber)) f.part else null
            }
            return MaterialsFound(parts, guessed)
        }

        /** A percent, colon, number or ordinary word. Returns the next index. */
        private fun step(i: Int): Int {
            when (val t = tokens[i]) {
                is Token.Percent -> {
                    lastFiber = null
                    gap = 0
                    val fiber = pendingFibers.removeFirstOrNull()
                    if (fiber != null) {
                        pair(fiber, t)
                    } else {
                        if (pendingPercents.isNotEmpty()) columns = true
                        pendingPercents.addLast(t)
                    }
                }
                is Token.Colon -> Unit
                is Token.Word, is Token.Number -> {
                    lastFiber = null
                    if (++gap > MAX_GAP_WORDS) giveUp()
                }
            }
            return i + 1
        }

        /** "Lining:", "FRONT LINING:", "SHELL 100 %". Returns the next index, or null if [i] isn't a heading. */
        private fun heading(i: Int): Int? {
            val (length, name) = matchPhrase(i, partEntries) ?: return null
            val next = tokens.getOrNull(i + length)
            if (next !is Token.Colon && next !is Token.Percent && next !is Token.Number) return null
            val qualifier = (tokens.getOrNull(i - 1) as? Token.Word)
                ?.takeIf { it.text in TagVocabulary.partQualifiers && '\n' !in norm.substring(it.range.last + 1, tokens[i].range.first) }
            // Fibers seen under the previous heading stay there, without a percent; fibers seen before any
            // heading carry over (OCR sometimes reads "LEATHER" above "SHELL 100 %").
            pendingFibers.filter { it.part != null }.forEach { unpaired += it; pendingFibers.remove(it) }
            pendingPercents.clear()
            lastFiber = null
            gap = 0
            part = if (qualifier != null) "${qualifier.text.replaceFirstChar { it.uppercase() }} ${name.lowercase()}" else name
            qualifier?.let { markUsed(used, it.range) }
            for (k in i until i + length) markUsed(used, tokens[k].range)
            if (next is Token.Colon) markUsed(used, next.range)
            return i + length + if (next is Token.Colon) 1 else 0
        }

        /** A fiber, with "recycled" or "organic" before or after it. Returns the next index, or null. */
        private fun fiber(i: Int): Int? {
            var start = i
            var modifier: String? = (tokens[i] as? Token.Word)?.let { TagVocabulary.fiberModifiers[it.text] }
            if (modifier != null) start++ else modifier = null
            val (length, saved) = matchPhrase(start, fiberEntries) ?: return null
            var end = start + length
            if (modifier == null) {
                modifier = (tokens.getOrNull(end) as? Token.Word)?.let { TagVocabulary.fiberModifiers[it.text] }
                if (modifier != null) end++
            }
            val name = if (modifier != null) "$modifier $saved" else saved
            val ranges = (i until end).map { tokens[it].range }
            gap = 0
            if (name == lastFiber) {
                // The same fiber again with nothing in between: the tag's translation ("COTTON ALGODÓN").
                ranges.forEach { markUsed(used, it) }
                return end
            }
            lastFiber = name
            val fiber = Fiber(name, ranges, part)
            val percent = pendingPercents.removeFirstOrNull()
            if (percent != null) {
                pair(fiber, percent)
            } else {
                if (pendingFibers.isNotEmpty()) columns = true
                pendingFibers.addLast(fiber)
            }
            return end
        }

        private fun pair(fiber: Fiber, percent: Token.Percent) {
            if (columns) guessed = true
            if (pendingPercents.isEmpty() && pendingFibers.isEmpty()) columns = false
            found += Found(MaterialPart(fiber.name, percent.value, part), fiber.ranges + listOf(percent.range))
        }

        private fun giveUp() {
            pendingPercents.clear()
            unpaired += pendingFibers
            pendingFibers.clear()
            columns = false
        }

        /** The longest entry whose words match the words starting at token [i]: (number of words, value). */
        private fun matchPhrase(i: Int, entries: List<Pair<List<String>, String>>): Pair<Int, String>? {
            var best: Pair<Int, String>? = null
            for ((words, value) in entries) {
                if (best != null && words.size <= best.first) continue
                val fits = words.indices.all { k ->
                    val t = tokens.getOrNull(i + k) as? Token.Word
                    t != null && sameWord(t.text, words[k])
                }
                if (fits) best = words.size to value
            }
            return best
        }

        private fun tokenize(): List<Token> {
            val percents = percentRegex.findAll(norm).mapNotNull { m ->
                percentValue(m.groupValues[1])?.let { Token.Percent(m.range, it) }
            }.toList()
            val others = otherTokenRegex.findAll(norm)
                .filter { m -> percents.none { p -> m.range.first <= p.range.last && p.range.first <= m.range.last } }
                .map { m ->
                    when {
                        m.value == ":" -> Token.Colon(m.range)
                        m.value[0].isDigit() -> Token.Number(m.range)
                        else -> Token.Word(m.range, m.value)
                    }
                }
            return (percents + others).sortedBy { it.range.first }
        }
    }

    /** "60", "6o", "l00", "6 0", "2,5" -> the percent, or null if it isn't one from 0 to 100. */
    internal fun percentValue(raw: String): Double? {
        val pieces = raw.split(' ')
        // Try the whole number first; if it's too big, a stray space may have joined two numbers ("73 23").
        for (drop in pieces.indices) {
            val candidate = pieces.drop(drop).joinToString("")
            val digits = candidate.map {
                when (it) {
                    'o' -> '0'
                    'i', 'l', '|' -> '1'
                    else -> it
                }
            }.joinToString("")
            // Letters alone are a word ("oil"), except the common misreading of 100 ("loo", "IOO").
            if (candidate.none { it.isDigit() } && digits != "100") continue
            MaterialParser.parsePercent(digits)?.let { return it }
        }
        return null
    }

    /** "fibra" matches "fibras", "fiber" matches "fibers". */
    private fun sameWord(a: String, b: String): Boolean = a == b || a == b + "s" || b == a + "s"

    // ---- Other lines --------------------------------------------------------------------------------------

    private const val BREAKS = "\n.;/"

    /**
     * What's left of the text once materials, headings and care phrases are taken out, cut at line and
     * sentence breaks. Kept: English phrases of two words or more that aren't labelling boilerplate.
     */
    private fun otherLines(text: String, norm: String, used: BooleanArray): List<String> {
        val fragments = mutableListOf<IntRange>()
        var start = -1
        for (i in 0..text.length) {
            val breaks = i == text.length || used[i] || text[i] in BREAKS
            if (breaks) {
                if (start >= 0) fragments += start until i
                start = -1
            } else if (start < 0) {
                start = i
            }
        }
        val seen = mutableSetOf<String>()
        return fragments.mapNotNull { range ->
            val original = clean(text.substring(range.first, range.last + 1))
            val lower = clean(norm.substring(range.first, range.last + 1))
            val words = Regex("""\p{L}+""").findAll(lower).map { it.value }.toList()
            val english = words.count { it in TagVocabulary.englishWords }
            val foreign = words.count { it in TagVocabulary.foreignWords }
            when {
                words.size < 2 -> null
                TagVocabulary.boilerplate.containsMatchIn(lower) -> null
                english == 0 && foreign > 0 -> null // a Spanish or French copy of something already read
                !seen.add(lower) -> null
                else -> original
            }
        }
    }

    private fun clean(fragment: String): String =
        fragment.trim { it.isWhitespace() || it in ",:;-()" }.replace(Regex("""\s+"""), " ")

    private fun markUsed(used: BooleanArray, range: IntRange) {
        for (i in range) used[i] = true
    }
}
