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

/**
 * [TagReader] built on Tesseract (Tesseract4Android, Apache 2.0): fully on the phone, no Google code, no internet.
 *
 * Tesseract reads its language files from a folder on disk, so the first time it runs, the files shipped in the
 * app (`assets/tessdata`, the small "fast" English, Spanish and French models) are copied into the app's private
 * folder. Later runs reuse them.
 */
class TesseractTagReader private constructor(private val api: TessBaseAPI) : TagReader {

    override fun read(photo: File): List<String> {
        val decoded = BitmapFactory.decodeFile(photo.path) ?: throw IOException("Not a readable photo: $photo")
        val gray = grayscale(decoded)
        try {
            api.setImage(gray)
            val text = api.getUTF8Text().orEmpty()
            api.clear()
            return text.lines().map { it.trim() }.filter { it.isNotEmpty() }
        } finally {
            if (gray !== decoded) gray.recycle()
            decoded.recycle()
        }
    }

    override fun close() = api.recycle()

    companion object {
        /** Tag languages: English plus the Spanish and French copies many tags carry. */
        private const val LANGUAGES = "eng+spa+fra"
        private val LANGUAGE_FILES = listOf("eng", "spa", "fra").map { "$it.traineddata" }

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
            // Find the text blocks on the photo by itself (a tag is rarely one tidy block).
            api.setPageSegMode(TessBaseAPI.PageSegMode.PSM_AUTO)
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

        /** Gray copy of the photo: color only gets in the way of reading print. */
        private fun grayscale(source: Bitmap): Bitmap {
            val out = Bitmap.createBitmap(source.width, source.height, Bitmap.Config.ARGB_8888)
            val paint = Paint().apply { colorFilter = ColorMatrixColorFilter(ColorMatrix().apply { setSaturation(0f) }) }
            Canvas(out).drawBitmap(source, 0f, 0f, paint)
            return out
        }
    }
}
