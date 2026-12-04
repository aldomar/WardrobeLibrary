package com.wardrobelibrary.photo

import kotlin.math.max
import kotlin.math.roundToInt

/** The arithmetic for saving photos downscaled. Pure Kotlin (no Android imports), so it unit-tests on the JVM. */
object PhotoScaling {
    /** Saved photos are at most this many pixels on their long side. */
    const val MAX_LONG_SIDE = 1600

    /**
     * The largest power of two to shrink by while decoding, keeping the long side at least [maxLongSide].
     * Decoding at a smaller size first keeps a 50-megapixel camera photo from filling the phone's memory.
     */
    fun sampleSize(width: Int, height: Int, maxLongSide: Int = MAX_LONG_SIDE): Int {
        val longSide = max(width, height)
        var sample = 1
        while (longSide / (sample * 2) >= maxLongSide) sample *= 2
        return sample
    }

    /** The final size: same shape, long side at most [maxLongSide]. Never enlarges. */
    fun targetSize(width: Int, height: Int, maxLongSide: Int = MAX_LONG_SIDE): Pair<Int, Int> {
        val longSide = max(width, height)
        if (longSide <= maxLongSide) return width to height
        val scale = maxLongSide.toDouble() / longSide
        return (width * scale).roundToInt().coerceAtLeast(1) to (height * scale).roundToInt().coerceAtLeast(1)
    }

    /**
     * How far to turn the picture so it stands upright, from the EXIF orientation the camera wrote
     * (6 = turn 90°, 3 = 180°, 8 = 270°). Mirrored orientations (2, 4, 5, 7) are rare in phone photos and
     * are left as they are.
     */
    fun rotationDegrees(exifOrientation: Int): Int = when (exifOrientation) {
        6 -> 90
        3 -> 180
        8 -> 270
        else -> 0
    }
}
