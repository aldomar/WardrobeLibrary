package com.wardrobelibrary.ocr

import kotlin.math.max
import kotlin.math.min
import kotlin.math.roundToInt

/**
 * How a tag photo is prepared before Tesseract reads it. Pure Kotlin (no Android imports), so it unit-tests on the
 * JVM. Measured on the owner's tag photos with the PC kit in `tools/ocr-eval/` (see `docs/plans/tag-crop.md`):
 * enlarging 2× and stretching the contrast helped most once the tag is cropped.
 */
object OcrPrep {
    /** Enlarge this much: Tesseract reads letters best at 30 px or taller; a saved tag photo has about 20. */
    const val ENLARGE = 2f

    /** ...but never past this long side, so a whole (uncropped) photo doesn't take too much memory. */
    const val MAX_LONG_SIDE = 3200

    /** How much to enlarge a [width] × [height] photo: [ENLARGE], less if that would pass [MAX_LONG_SIDE], never shrink. */
    fun enlargeFactor(width: Int, height: Int): Float {
        val longSide = max(width, height)
        if (longSide <= 0) return 1f
        return max(1f, min(ENLARGE, MAX_LONG_SIDE.toFloat() / longSide))
    }

    /**
     * The gray levels to stretch to black and white, from a 256-bin [histogram] of the photo's gray values:
     * the darkest 1% become black and the lightest 1% white, so a dull, gray tag photo gets full contrast while a
     * few very dark or bright spots (a shadow, a reflection) don't decide it. Null when there's nothing to stretch
     * (a photo of one flat gray).
     */
    fun contrastLevels(histogram: IntArray): Levels? {
        require(histogram.size == 256) { "Need 256 gray levels" }
        val total = histogram.fold(0L) { sum, count -> sum + count }
        if (total == 0L) return null
        val low = level(histogram, total / 100)
        val high = level(histogram, total * 99 / 100)
        return if (high > low) Levels(low, high) else null
    }

    /**
     * The gray level (0–255) of a color pixel packed as Android does (alpha, red, green, blue: 8 bits each), with
     * the same weights Android's "no color" filter uses, so the levels match the gray photo Tesseract gets.
     */
    fun gray(argb: Int): Int {
        val red = (argb shr 16) and 0xFF
        val green = (argb shr 8) and 0xFF
        val blue = argb and 0xFF
        return (0.213f * red + 0.715f * green + 0.072f * blue).roundToInt().coerceIn(0, 255)
    }

    /** The gray value of the pixel at [index] if all pixels were sorted from dark to light. */
    private fun level(histogram: IntArray, index: Long): Int {
        var seen = 0L
        for (value in 0..255) {
            seen += histogram[value]
            if (seen > index) return value
        }
        return 255
    }

    /** [low] becomes black and [high] white; in between is spread evenly: out = in × [scale] + [offset]. */
    data class Levels(val low: Int, val high: Int) {
        val scale: Float get() = 255f / (high - low)
        val offset: Float get() = -low * scale

        fun apply(gray: Int): Int = (gray * scale + offset).roundToInt().coerceIn(0, 255)
    }

    /**
     * The text of the two readings (Tesseract's "one block" and "scattered text" layouts) joined for the parser:
     * the first reading's lines, then the second's that aren't already there. Lines read slightly differently both
     * stay; the parser counts a material or care instruction once however often it appears.
     */
    fun join(vararg readings: String): List<String> =
        readings.flatMap { text -> text.lines().map { it.trim() }.filter { it.isNotEmpty() } }.distinct()
}
