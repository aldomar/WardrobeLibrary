package com.wardrobelibrary.photo

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class CropMathTest {

    private fun assertBox(expected: CropBox, actual: CropBox) {
        assertEquals("left", expected.left, actual.left, 1e-5f)
        assertEquals("top", expected.top, actual.top, 1e-5f)
        assertEquals("right", expected.right, actual.right, 1e-5f)
        assertEquals("bottom", expected.bottom, actual.bottom, 1e-5f)
    }

    // A photo as the camera stores it: 4000 × 3000, landscape. The phone was held upright, so the shown photo is
    // 3000 × 4000. The box covers the shown photo's top-left: left half, top quarter.
    private val shownTopLeft = CropBox(0f, 0f, 0.5f, 0.25f)

    @Test
    fun clampKeepsTheBoxInsideThePhoto() {
        assertBox(CropBox(0f, 0f, 1f, 1f), CropMath.clamp(CropBox(-0.2f, -1f, 1.3f, 2f)))
        assertBox(CropBox(0.1f, 0.2f, 0.5f, 0.6f), CropMath.clamp(CropBox(0.1f, 0.2f, 0.5f, 0.6f)))
    }

    @Test
    fun clampGrowsATinyBoxToTheMinimumAroundItsMiddle() {
        val box = CropMath.clamp(CropBox(0.5f, 0.5f, 0.51f, 0.5f))
        assertEquals(CropMath.MIN_SIZE, box.width, 1e-5f)
        assertEquals(CropMath.MIN_SIZE, box.height, 1e-5f)
        assertEquals(0.505f, box.centerX, 1e-5f)
        // At the edge it grows inwards.
        assertBox(CropBox(1f - CropMath.MIN_SIZE, 0f, 1f, CropMath.MIN_SIZE), CropMath.clamp(CropBox(1f, 0f, 1f, 0f)))
    }

    @Test
    fun twoTapsInAnyOrderMakeTheSameBox() {
        val expected = CropBox(0.2f, 0.3f, 0.7f, 0.9f)
        assertBox(expected, CropMath.fromCorners(0.2f, 0.3f, 0.7f, 0.9f))
        assertBox(expected, CropMath.fromCorners(0.7f, 0.9f, 0.2f, 0.3f))
        assertBox(expected, CropMath.fromCorners(0.7f, 0.3f, 0.2f, 0.9f))
        assertBox(expected, CropMath.fromCorners(0.2f, 0.9f, 0.7f, 0.3f))
    }

    @Test
    fun twoTapsOnTheSameSpotMakeTheSmallestBox() {
        val box = CropMath.fromCorners(0.4f, 0.4f, 0.4f, 0.4f)
        assertEquals(CropMath.MIN_SIZE, box.width, 1e-5f)
        assertEquals(CropMath.MIN_SIZE, box.height, 1e-5f)
    }

    @Test
    fun moveStopsAtTheEdgesWithoutShrinking() {
        val box = CropBox(0.2f, 0.2f, 0.6f, 0.5f)
        assertBox(CropBox(0.3f, 0.1f, 0.7f, 0.4f), CropMath.move(box, 0.1f, -0.1f))
        assertBox(CropBox(0.6f, 0.7f, 1f, 1f), CropMath.move(box, 5f, 5f))
        assertBox(CropBox(0f, 0f, 0.4f, 0.3f), CropMath.move(box, -5f, -5f))
    }

    @Test
    fun moveCornerKeepsTheOppositeCornerAndNeverFlips() {
        val box = CropBox(0.2f, 0.2f, 0.6f, 0.6f)
        assertBox(CropBox(0.1f, 0.2f, 0.6f, 0.7f), CropMath.moveCorner(box, Corner.BOTTOM_LEFT, -0.1f, 0.1f))
        assertBox(CropBox(0f, 0f, 0.6f, 0.6f), CropMath.moveCorner(box, Corner.TOP_LEFT, -1f, -1f))
        // Dragged past the opposite corner: stops at the minimum size.
        val squeezed = CropMath.moveCorner(box, Corner.TOP_RIGHT, -1f, 1f)
        assertBox(CropBox(0.2f, 0.6f - CropMath.MIN_SIZE, 0.2f + CropMath.MIN_SIZE, 0.6f), squeezed)
        assertBox(CropBox(0.2f, 0.2f, 1f, 1f), CropMath.moveCorner(box, Corner.BOTTOM_RIGHT, 1f, 1f))
    }

    @Test
    fun resizeGrowsAndShrinksAroundTheMiddle() {
        val box = CropBox(0.3f, 0.3f, 0.7f, 0.5f)
        assertBox(CropBox(0.25f, 0.25f, 0.75f, 0.55f), CropMath.resize(box, CropMath.STEP))
        assertBox(CropBox(0.35f, 0.35f, 0.65f, 0.45f), CropMath.resize(box, -CropMath.STEP))
        val smallest = CropMath.resize(box, -1f)
        assertEquals(CropMath.MIN_SIZE, smallest.width, 1e-5f)
        assertEquals(CropMath.MIN_SIZE, smallest.height, 1e-5f)
        assertBox(CropBox.WHOLE, CropMath.resize(box, 2f))
    }

    @Test
    fun cornerAtFindsTheNearestCornerWithinReach() {
        val box = CropBox(0.2f, 0.2f, 0.6f, 0.6f)
        // Shown at 1000 × 2000 px, reach 50 px.
        assertEquals(Corner.TOP_LEFT, CropMath.cornerAt(box, 0.21f, 0.21f, 1000f, 2000f, 50f))
        assertEquals(Corner.BOTTOM_RIGHT, CropMath.cornerAt(box, 0.64f, 0.61f, 1000f, 2000f, 50f))
        // 0.03 of 2000 px = 60 px: out of reach.
        assertNull(CropMath.cornerAt(box, 0.2f, 0.23f, 1000f, 2000f, 50f))
        assertNull(CropMath.cornerAt(box, 0.4f, 0.4f, 1000f, 2000f, 50f))
        assertTrue(CropMath.contains(box, 0.4f, 0.4f))
    }

    @Test
    fun fourTurnsEitherWayGiveTheSameBox() {
        val box = CropBox(0.1f, 0.2f, 0.4f, 0.9f)
        var right = box
        var left = box
        repeat(4) {
            right = CropMath.turnRight(right)
            left = CropMath.turnLeft(left)
        }
        assertBox(box, right)
        assertBox(box, left)
        assertBox(box, CropMath.turnLeft(CropMath.turnRight(box)))
    }

    @Test
    fun turningRightMovesTheTopLeftToTheTopRight() {
        // The top-left of a photo turned clockwise ends up at the top-right, lying on its side.
        assertBox(CropBox(0.75f, 0f, 1f, 0.5f), CropMath.turnRight(shownTopLeft))
        assertBox(CropBox(0f, 0.5f, 0.25f, 1f), CropMath.turnLeft(shownTopLeft))
    }

    @Test
    fun totalDegreesAddsTheCameraTurnAndTheUsersTurns() {
        assertEquals(0, CropMath.totalDegrees(0, 0))
        assertEquals(90, CropMath.totalDegrees(90, 0))
        assertEquals(180, CropMath.totalDegrees(90, 1))
        assertEquals(0, CropMath.totalDegrees(90, -1))
        assertEquals(270, CropMath.totalDegrees(0, -1))
        assertEquals(90, CropMath.totalDegrees(270, 2))
        assertEquals(0, CropMath.totalDegrees(180, 6))
    }

    @Test
    fun exif1PhotoNeedsNoTurning() {
        val source = CropMath.toSource(shownTopLeft, CropMath.totalDegrees(PhotoScaling.rotationDegrees(1), 0))
        assertEquals(PixelRect(0, 0, 2000, 750), CropMath.toPixels(source, 4000, 3000))
    }

    @Test
    fun exif6PhotoIsStoredTurnedLeft() {
        // Shown x 0..1500 is stored y 3000..1500; shown y 0..1000 is stored x 0..1000.
        val source = CropMath.toSource(shownTopLeft, CropMath.totalDegrees(PhotoScaling.rotationDegrees(6), 0))
        assertEquals(PixelRect(0, 1500, 1000, 3000), CropMath.toPixels(source, 4000, 3000))
    }

    @Test
    fun exif8PhotoIsStoredTurnedRight() {
        val source = CropMath.toSource(shownTopLeft, CropMath.totalDegrees(PhotoScaling.rotationDegrees(8), 0))
        assertEquals(PixelRect(3000, 0, 4000, 1500), CropMath.toPixels(source, 4000, 3000))
    }

    @Test
    fun exif3PhotoIsStoredUpsideDown() {
        // Shown 4000 × 3000 (no swap): top-left 0..2000 × 0..750 is stored at the bottom-right.
        val source = CropMath.toSource(shownTopLeft, CropMath.totalDegrees(PhotoScaling.rotationDegrees(3), 0))
        assertEquals(PixelRect(2000, 2250, 4000, 3000), CropMath.toPixels(source, 4000, 3000))
    }

    @Test
    fun theUsersTurnIsUndoneToo() {
        // An exif-6 photo the user turned right once more is shown upside down from the file (180°),
        // the same as an exif-3 photo.
        val source = CropMath.toSource(shownTopLeft, CropMath.totalDegrees(90, 1))
        assertEquals(PixelRect(2000, 2250, 4000, 3000), CropMath.toPixels(source, 4000, 3000))
        // Turned left once, it's shown as stored.
        assertEquals(
            PixelRect(0, 0, 2000, 750),
            CropMath.toPixels(CropMath.toSource(shownTopLeft, CropMath.totalDegrees(90, -1)), 4000, 3000),
        )
    }

    @Test
    fun aBoxTurnedWithThePhotoStaysOnTheSamePixels() {
        // Draw a box, turn the photo right (the box turns with it): it still covers the same part of the file.
        val box = CropBox(0.1f, 0.3f, 0.45f, 0.8f)
        val before = CropMath.toPixels(CropMath.toSource(box, CropMath.totalDegrees(90, 0)), 4000, 3000)
        val after = CropMath.toPixels(CropMath.toSource(CropMath.turnRight(box), CropMath.totalDegrees(90, 1)), 4000, 3000)
        assertEquals(before, after)
    }

    @Test
    fun toPixelsIsAlwaysAtLeastOnePixelAndInside() {
        assertEquals(PixelRect(0, 0, 4000, 3000), CropMath.toPixels(CropBox.WHOLE, 4000, 3000))
        assertEquals(PixelRect(9, 9, 10, 10), CropMath.toPixels(CropBox(1f, 1f, 1f, 1f), 10, 10))
    }

    @Test
    fun describeSaysWhereTheBoxIs() {
        assertEquals("Box around the middle, 49% of the photo", CropMath.describe(CropMath.START))
        assertEquals("Box around the top left, 13% of the photo", CropMath.describe(shownTopLeft))
        assertEquals("Box around the right, 10% of the photo", CropMath.describe(CropBox(0.8f, 0.25f, 1f, 0.75f)))
        assertEquals("Box around the bottom, 10% of the photo", CropMath.describe(CropBox(0.25f, 0.8f, 0.75f, 1f)))
        assertEquals("Box around the whole photo", CropMath.describe(CropBox.WHOLE))
    }

    @Test
    fun boxSurvivesSavingAsAList() {
        val box = CropBox(0.1f, 0.2f, 0.3f, 0.4f)
        assertEquals(box, CropBox.fromList(box.toList()))
    }
}
