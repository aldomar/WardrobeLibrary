package com.wardrobelibrary.ocr

import java.io.File

/**
 * Reads the text on a tag photo (OCR). The rest of the app only knows this interface, so the engine
 * (Tesseract today, maybe PaddleOCR later) can change without touching the parser or the screens.
 *
 * A reader is made when the user taps Read tag and closed right after (light on the phone).
 * It is slow (about a second per photo): only call it off the main thread.
 */
interface TagReader : AutoCloseable {
    /** The text lines read off [photo], top to bottom, blank lines dropped. Throws if the photo can't be read. */
    fun read(photo: File): List<String>
}
