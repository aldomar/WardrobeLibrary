package com.wardrobelibrary.photo

import org.junit.Assert.assertEquals
import org.junit.Test

class PhotoScalingTest {

    @Test
    fun smallPhotosAreNotEnlarged() {
        assertEquals(800 to 600, PhotoScaling.targetSize(800, 600))
        assertEquals(1600 to 1200, PhotoScaling.targetSize(1600, 1200))
        assertEquals(1, PhotoScaling.sampleSize(800, 600))
    }

    @Test
    fun largePhotosKeepTheirShape() {
        assertEquals(1600 to 1200, PhotoScaling.targetSize(4000, 3000))
        assertEquals(1200 to 1600, PhotoScaling.targetSize(3000, 4000))
        assertEquals(1600 to 1600, PhotoScaling.targetSize(8000, 8000))
    }

    @Test
    fun sampleSizeNeverGoesBelowTheTarget() {
        // 8160 / 4 = 2040, still >= 1600; / 8 = 1020 would be too small.
        assertEquals(4, PhotoScaling.sampleSize(8160, 6120))
        assertEquals(2, PhotoScaling.sampleSize(4000, 3000))
        assertEquals(2, PhotoScaling.sampleSize(3200, 2400))
        assertEquals(1, PhotoScaling.sampleSize(3199, 2400))
    }

    @Test
    fun exifRotation() {
        assertEquals(0, PhotoScaling.rotationDegrees(1))
        assertEquals(90, PhotoScaling.rotationDegrees(6))
        assertEquals(180, PhotoScaling.rotationDegrees(3))
        assertEquals(270, PhotoScaling.rotationDegrees(8))
        assertEquals(0, PhotoScaling.rotationDegrees(0))
    }
}
