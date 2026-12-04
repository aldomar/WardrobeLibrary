package com.wardrobelibrary.ocr

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class OcrPrepTest {

    @Test
    fun enlargesTwiceUpToTheLimit() {
        assertEquals(2f, OcrPrep.enlargeFactor(800, 600), 1e-5f)
        assertEquals(2f, OcrPrep.enlargeFactor(1600, 1200), 1e-5f)
        assertEquals(1.6f, OcrPrep.enlargeFactor(1500, 2000), 1e-5f)
        // Already past the limit: left as it is, never shrunk.
        assertEquals(1f, OcrPrep.enlargeFactor(4000, 3000), 1e-5f)
        assertEquals(1f, OcrPrep.enlargeFactor(0, 0), 1e-5f)
    }

    @Test
    fun contrastLevelsSkipTheDarkestAndLightestPercent() {
        // 1000 pixels: 5 black specks, then grays 60..160 (dull print on a gray tag), then 5 white glints.
        val histogram = IntArray(256)
        histogram[0] = 5
        histogram[255] = 5
        for (value in 60 until 160) histogram[value] = 9
        histogram[160] = 90
        val levels = OcrPrep.contrastLevels(histogram)!!
        // The 10th darkest pixel (1%) is in the 60s; the 990th (99%) is at 160.
        assertEquals(60, levels.low)
        assertEquals(160, levels.high)
        assertEquals(0, levels.apply(60))
        assertEquals(255, levels.apply(160))
        assertEquals(102, levels.apply(100))
        assertEquals(0, levels.apply(0))
        assertEquals(255, levels.apply(255))
    }

    @Test
    fun grayUsesAndroidsWeights() {
        assertEquals(0, OcrPrep.gray(0xFF000000.toInt()))
        assertEquals(255, OcrPrep.gray(0xFFFFFFFF.toInt()))
        assertEquals(54, OcrPrep.gray(0xFFFF0000.toInt())) // red: 0.213 × 255
        assertEquals(182, OcrPrep.gray(0xFF00FF00.toInt())) // green: 0.715 × 255
        assertEquals(18, OcrPrep.gray(0xFF0000FF.toInt())) // blue: 0.072 × 255
        assertEquals(128, OcrPrep.gray(0x80808080.toInt())) // gray stays gray; alpha ignored
    }

    @Test
    fun aFlatPhotoIsLeftAlone() {
        val histogram = IntArray(256).also { it[128] = 1000 }
        assertNull(OcrPrep.contrastLevels(histogram))
        assertNull(OcrPrep.contrastLevels(IntArray(256)))
    }

    @Test
    fun joinKeepsTheFirstReadingsOrderAndDropsRepeats() {
        val block = "100% COTTON\n\n  MACHINE WASH COLD \nDO NOT BLEACH"
        val sparse = "MACHINE WASH COLD\nTUMBLE DRY LOW\n100% COTTON"
        assertEquals(
            listOf("100% COTTON", "MACHINE WASH COLD", "DO NOT BLEACH", "TUMBLE DRY LOW"),
            OcrPrep.join(block, sparse),
        )
    }
}
