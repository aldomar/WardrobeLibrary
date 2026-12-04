package com.wardrobelibrary.ocr

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Canvas
import android.graphics.ColorMatrix
import android.graphics.ColorMatrixColorFilter
import android.graphics.Paint
import com.googlecode.tesseract.android.TessBaseAPI
import java.io.File
import java.io.IOException
import kotlin.math.roundToInt

/**
 * [TagReader] built on Tesseract (Tesseract4Android, Apache 2.0): fully on the phone, no Google code, no internet.
 *
 * Tesseract reads its language files from a folder on disk, so the first time it runs, the files shipped in the
 * app (`assets/tessdata`, the small "fast" English, Spanish and French models) are copied into the app's private
 * folder. Later runs reuse them.
 *
 * Each photo is made gray, its contrast stretched and enlarged ([OcrPrep]), then read twice: once as one block of
 * text and once as scattered text, and the two texts are joined. Measured on real tags with the PC kit in
 * `tools/ocr-eval/`: on the owner's cropped tags this found 11 of 17 care instructions, against 8 for one plain
 * reading.
 */
class TesseractTagReader private constructor(private val api: TessBaseAPI) : TagReader {

    override fun read(photo: File): List<String> {
        val decoded = BitmapFactory.decodeFile(photo.path) ?: throw IOException("Not a readable photo: $photo")
        val prepared = try {
            prepare(decoded)
        } finally {
            decoded.recycle()
        }
        try {
            val readings = LAYOUTS.map { layout ->
                api.setPageSegMode(layout)
                api.setImage(prepared)
                val text = api.getUTF8Text().orEmpty()
                api.clear()
                text
            }
            return OcrPrep.join(*readings.toTypedArray())
        } finally {
            prepared.recycle()
        }
    }

    override fun close() = api.recycle()

    companion object {
        /** Tag languages: English plus the Spanish and French copies many tags carry. */
        private const val LANGUAGES = "eng+spa+fra"
        private val LANGUAGE_FILES = listOf("eng", "spa", "fra").map { "$it.traineddata" }

        /**
         * The two ways the photo is read: "one block" suits a tidy tag; "scattered text" picks up lines the first
         * misses on a busy one (washing instructions in odd places, a second language beside the first).
         */
        private val LAYOUTS = listOf(TessBaseAPI.PageSegMode.PSM_SINGLE_BLOCK, TessBaseAPI.PageSegMode.PSM_SPARSE_TEXT)

        /**
         * The folder holding `tessdata/`. Its name carries a version: if the shipped language files ever change,
         * change the name so the new files are copied (and delete the old folder).
         */
        private const val DATA_DIR = "tesseract-fast-1"

        /** Copies the language files if needed and starts Tesseract. Slow: call off the main thread. */
        fun create(context: Context): TesseractTagReader {
            val dataDir = File(context.filesDir, DATA_DIR)
            copyLanguageFiles(context, File(dataDir, "tessdata"))
            val api = TessBaseAPI()
            if (!api.init(dataDir.absolutePath, LANGUAGES)) {
                api.recycle()
                throw IOException("Tesseract could not start")
            }
            // Photos carry no print resolution; without one Tesseract guesses 70 dpi and warns.
            api.setVariable("user_defined_dpi", "300")
            return TesseractTagReader(api)
        }

        private fun copyLanguageFiles(context: Context, tessdata: File) {
            tessdata.mkdirs()
            for (name in LANGUAGE_FILES) {
                val target = File(tessdata, name)
                if (target.exists()) continue
                // Copy to a temporary name first, so a copy cut short (app closed) is never mistaken for a whole file.
                val partial = File(tessdata, "$name.part")
                context.assets.open("tessdata/$name").use { input ->
                    partial.outputStream().use { input.copyTo(it) }
                }
                if (!partial.renameTo(target)) throw IOException("Could not save $name")
            }
        }

        /**
         * A gray, contrast-stretched, enlarged copy of the photo, made in one drawing step: color only gets in the
         * way of reading print, a dull tag photo reads better at full contrast, and Tesseract wants taller letters.
         */
        private fun prepare(source: Bitmap): Bitmap {
            val color = ColorMatrix().apply { setSaturation(0f) }
            OcrPrep.contrastLevels(histogram(source))?.let { levels ->
                val s = levels.scale
                val o = levels.offset
                color.postConcat(
                    ColorMatrix(floatArrayOf(s, 0f, 0f, 0f, o, 0f, s, 0f, 0f, o, 0f, 0f, s, 0f, o, 0f, 0f, 0f, 1f, 0f)),
                )
            }
            val factor = OcrPrep.enlargeFactor(source.width, source.height)
            val out = Bitmap.createBitmap(
                (source.width * factor).roundToInt(),
                (source.height * factor).roundToInt(),
                Bitmap.Config.ARGB_8888,
            )
            val paint = Paint(Paint.FILTER_BITMAP_FLAG).apply { colorFilter = ColorMatrixColorFilter(color) }
            Canvas(out).apply { scale(factor, factor) }.drawBitmap(source, 0f, 0f, paint)
            return out
        }

        /** How many pixels of each gray level the photo has. Read a row at a time to keep memory low. */
        private fun histogram(bitmap: Bitmap): IntArray {
            val counts = IntArray(256)
            val row = IntArray(bitmap.width)
            for (y in 0 until bitmap.height) {
                bitmap.getPixels(row, 0, bitmap.width, 0, y, bitmap.width, 1)
                for (pixel in row) counts[OcrPrep.gray(pixel)]++
            }
            return counts
        }
    }
}
