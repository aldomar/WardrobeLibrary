package com.wardrobelibrary.photo

import kotlin.math.abs
import kotlin.math.max
import kotlin.math.min
import kotlin.math.roundToInt

/**
 * The crop box on a photo, as fractions of the photo's width and height (0 = left or top edge, 1 = right or
 * bottom edge), so it doesn't depend on the size the photo is shown or saved at.
 */
data class CropBox(val left: Float, val top: Float, val right: Float, val bottom: Float) {
    val width: Float get() = right - left
    val height: Float get() = bottom - top
    val centerX: Float get() = (left + right) / 2
    val centerY: Float get() = (top + bottom) / 2

    /** For saving the box across Android closing the app. */
    fun toList(): List<Float> = listOf(left, top, right, bottom)

    companion object {
        val WHOLE = CropBox(0f, 0f, 1f, 1f)

        fun fromList(values: List<Float>): CropBox = CropBox(values[0], values[1], values[2], values[3])
    }
}

/** A corner of the crop box, for dragging. */
enum class Corner { TOP_LEFT, TOP_RIGHT, BOTTOM_LEFT, BOTTOM_RIGHT }

/** A rectangle in the photo's pixels: [left] and [top] included, [right] and [bottom] not. */
data class PixelRect(val left: Int, val top: Int, val right: Int, val bottom: Int) {
    val width: Int get() = right - left
    val height: Int get() = bottom - top
}

/**
 * The arithmetic of the Crop the tag screen. Pure Kotlin (no Android imports), so it unit-tests on the JVM.
 *
 * The box always stays inside the photo and at least [MIN_SIZE] wide and tall. It's kept in the coordinates of the
 * photo **as shown** (upright, then turned by the user); [toSource] maps it back to the photo file as stored.
 */
object CropMath {
    /** The smallest box, as a fraction of the photo's side: a tag can be small in the photo, but not a dot. */
    const val MIN_SIZE = 0.05f

    /** How far one TalkBack "move" or "bigger" / "smaller" action changes the box. */
    const val STEP = 0.05f

    /** Where the box starts: around the middle, where people usually aim the camera. */
    val START = CropBox(0.15f, 0.15f, 0.85f, 0.85f)

    /** The box with each edge pulled inside the photo, and grown to [MIN_SIZE] if needed (keeping its middle). */
    fun clamp(box: CropBox): CropBox {
        var left = min(box.left, box.right).coerceIn(0f, 1f)
        var right = max(box.left, box.right).coerceIn(0f, 1f)
        var top = min(box.top, box.bottom).coerceIn(0f, 1f)
        var bottom = max(box.top, box.bottom).coerceIn(0f, 1f)
        if (right - left < MIN_SIZE) {
            val start = ((left + right) / 2 - MIN_SIZE / 2).coerceIn(0f, 1f - MIN_SIZE)
            left = start
            right = start + MIN_SIZE
        }
        if (bottom - top < MIN_SIZE) {
            val start = ((top + bottom) / 2 - MIN_SIZE / 2).coerceIn(0f, 1f - MIN_SIZE)
            top = start
            bottom = start + MIN_SIZE
        }
        return CropBox(left, top, right, bottom)
    }

    /** The box between two tapped points (opposite corners, tapped in any order). */
    fun fromCorners(x1: Float, y1: Float, x2: Float, y2: Float): CropBox = clamp(CropBox(x1, y1, x2, y2))

    /** The whole box moved by [dx], [dy], stopping at the photo's edges without changing size. */
    fun move(box: CropBox, dx: Float, dy: Float): CropBox {
        val x = dx.coerceIn(-box.left, 1f - box.right)
        val y = dy.coerceIn(-box.top, 1f - box.bottom)
        return CropBox(box.left + x, box.top + y, box.right + x, box.bottom + y)
    }

    /**
     * One corner dragged by [dx], [dy]. The opposite corner stays put; the dragged one stops at the photo's edges and
     * at [MIN_SIZE] from the opposite edges (it doesn't flip over).
     */
    fun moveCorner(box: CropBox, corner: Corner, dx: Float, dy: Float): CropBox = when (corner) {
        Corner.TOP_LEFT -> box.copy(
            left = (box.left + dx).coerceIn(0f, box.right - MIN_SIZE),
            top = (box.top + dy).coerceIn(0f, box.bottom - MIN_SIZE),
        )
        Corner.TOP_RIGHT -> box.copy(
            right = (box.right + dx).coerceIn(box.left + MIN_SIZE, 1f),
            top = (box.top + dy).coerceIn(0f, box.bottom - MIN_SIZE),
        )
        Corner.BOTTOM_LEFT -> box.copy(
            left = (box.left + dx).coerceIn(0f, box.right - MIN_SIZE),
            bottom = (box.bottom + dy).coerceIn(box.top + MIN_SIZE, 1f),
        )
        Corner.BOTTOM_RIGHT -> box.copy(
            right = (box.right + dx).coerceIn(box.left + MIN_SIZE, 1f),
            bottom = (box.bottom + dy).coerceIn(box.top + MIN_SIZE, 1f),
        )
    }

    /** The box grown (positive [by]) or shrunk on every side, around its middle, kept inside the photo. */
    fun resize(box: CropBox, by: Float): CropBox {
        val halfWidth = max(box.width / 2 + by, MIN_SIZE / 2)
        val halfHeight = max(box.height / 2 + by, MIN_SIZE / 2)
        return clamp(
            CropBox(box.centerX - halfWidth, box.centerY - halfHeight, box.centerX + halfWidth, box.centerY + halfHeight),
        )
    }

    /**
     * The corner within [reach] of the point ([x], [y]), the nearest one if several are; null if none is.
     * Distances are in the same units as [width] and [height] (the size the photo is shown at), so the reach
     * is the same in every direction even on a long photo.
     */
    fun cornerAt(box: CropBox, x: Float, y: Float, width: Float, height: Float, reach: Float): Corner? {
        fun distance(cx: Float, cy: Float) = max(abs(cx - x) * width, abs(cy - y) * height)
        return listOf(
            Corner.TOP_LEFT to distance(box.left, box.top),
            Corner.TOP_RIGHT to distance(box.right, box.top),
            Corner.BOTTOM_LEFT to distance(box.left, box.bottom),
            Corner.BOTTOM_RIGHT to distance(box.right, box.bottom),
        ).filter { it.second <= reach }.minByOrNull { it.second }?.first
    }

    fun contains(box: CropBox, x: Float, y: Float): Boolean = x in box.left..box.right && y in box.top..box.bottom

    /** The box after the photo is turned 90° clockwise ("Turn right"): it stays on the same part of the photo. */
    fun turnRight(box: CropBox): CropBox = CropBox(1f - box.bottom, box.left, 1f - box.top, box.right)

    /** The box after the photo is turned 90° counterclockwise ("Turn left"). */
    fun turnLeft(box: CropBox): CropBox = CropBox(box.top, 1f - box.right, box.bottom, 1f - box.left)

    /** Quarter turns to the right, between 0 and 3, from any number of right (+) and left (−) turns. */
    fun quarterTurns(turns: Int): Int = ((turns % 4) + 4) % 4

    /**
     * How far, clockwise, the stored photo is turned to show it: the camera's EXIF turn ([exifDegrees]: 0, 90, 180
     * or 270), then the user's [turns] (right +1, left −1). Between 0 and 270.
     */
    fun totalDegrees(exifDegrees: Int, turns: Int): Int = quarterTurns(exifDegrees / 90 + turns) * 90

    /**
     * The box drawn on the photo as shown (turned clockwise by [degrees] from the file) mapped back onto the photo
     * file as stored: the shown box turned back the same number of quarter turns.
     */
    fun toSource(box: CropBox, degrees: Int): CropBox {
        var result = box
        repeat(quarterTurns(degrees / 90)) { result = turnLeft(result) }
        return result
    }

    /** The box in the pixels of a [width] × [height] photo, at least one pixel each way and inside the photo. */
    fun toPixels(box: CropBox, width: Int, height: Int): PixelRect {
        val left = (box.left * width).roundToInt().coerceIn(0, width - 1)
        val top = (box.top * height).roundToInt().coerceIn(0, height - 1)
        val right = (box.right * width).roundToInt().coerceIn(left + 1, width)
        val bottom = (box.bottom * height).roundToInt().coerceIn(top + 1, height)
        return PixelRect(left, top, right, bottom)
    }

    /**
     * The box in words, for TalkBack: where its middle is and how much of the photo it covers,
     * e.g. "Box around the top left, 20% of the photo".
     */
    fun describe(box: CropBox): String {
        val vertical = when {
            box.centerY < 1f / 3 -> "top"
            box.centerY > 2f / 3 -> "bottom"
            else -> "middle"
        }
        val horizontal = when {
            box.centerX < 1f / 3 -> "left"
            box.centerX > 2f / 3 -> "right"
            else -> "middle"
        }
        val where = when {
            vertical == "middle" && horizontal == "middle" -> "the middle"
            vertical == "middle" -> "the $horizontal"
            horizontal == "middle" -> "the $vertical"
            else -> "the $vertical $horizontal"
        }
        val percent = (box.width * box.height * 100).roundToInt().coerceIn(1, 100)
        return if (percent == 100) "Box around the whole photo" else "Box around $where, $percent% of the photo"
    }
}
