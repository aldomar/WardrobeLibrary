package com.wardrobelibrary.photo

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.BitmapRegionDecoder
import android.graphics.Matrix
import android.graphics.Rect
import android.media.ExifInterface
import android.net.Uri
import androidx.core.content.FileProvider
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File
import java.io.IOException
import java.util.UUID

/**
 * Item and tag photos, kept in the app's private folder (`filesDir/photos`), never in the Gallery.
 * Every photo is saved downscaled ([PhotoScaling.MAX_LONG_SIDE]) and upright, as a JPEG with a random name.
 *
 * A new tag photo is first **set aside** full size (`cacheDir/crop`: private, not shared with other apps) while the
 * user crops it, so the cut-out keeps the camera's full detail. Then only the cut-out is saved ([importCrop]) and
 * the full-size copy is deleted.
 */
class PhotoStore(private val context: Context) {
    val dir: File = File(context.filesDir, "photos")

    /** Where the camera app writes a new photo before it is imported. Shared through FileProvider (`file_paths.xml`). */
    private val captureFile: File get() = File(File(context.cacheDir, "camera"), "capture.jpg")

    /** Full-size photos waiting to be cropped. One at a time: setting one aside clears the folder. */
    private val cropDir: File get() = File(context.cacheDir, "crop")

    fun file(name: String): File = File(dir, name)

    /** A full-size photo set aside for cropping by [setAsideCapture] or [setAside]. */
    fun setAsideFile(name: String): File = File(cropDir, name)

    /** A fresh address for the camera app to save its photo to. */
    fun newCaptureUri(): Uri {
        val target = captureFile
        target.parentFile?.mkdirs()
        target.delete()
        return FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", target)
    }

    /** Imports the photo the camera app just took, then removes the full-size original. */
    suspend fun importCapture(): String = try {
        import(Uri.fromFile(captureFile))
    } finally {
        withContext(Dispatchers.IO) { captureFile.delete() }
    }

    /**
     * Copies the photo at [uri] (camera or Photo Picker) into the photos folder, downscaled and turned upright.
     * Returns the new file name. Throws [IOException] if the photo can't be read.
     */
    suspend fun import(uri: Uri): String = withContext(Dispatchers.IO) {
        val resolver = context.contentResolver
        val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
        resolver.openInputStream(uri)?.use { BitmapFactory.decodeStream(it, null, bounds) }
        if (bounds.outWidth <= 0 || bounds.outHeight <= 0) throw IOException("Not a readable photo: $uri")

        val options = BitmapFactory.Options().apply {
            inSampleSize = PhotoScaling.sampleSize(bounds.outWidth, bounds.outHeight)
        }
        val decoded = resolver.openInputStream(uri)?.use { BitmapFactory.decodeStream(it, null, options) }
            ?: throw IOException("Could not decode photo: $uri")
        val orientation = try {
            resolver.openInputStream(uri)?.use {
                ExifInterface(it).getAttributeInt(ExifInterface.TAG_ORIENTATION, ExifInterface.ORIENTATION_NORMAL)
            } ?: ExifInterface.ORIENTATION_NORMAL
        } catch (_: IOException) {
            ExifInterface.ORIENTATION_NORMAL
        }
        save(decoded, PhotoScaling.rotationDegrees(orientation))
    }

    /**
     * Sets the photo the camera app just took aside for cropping, full size. Returns its name for [setAsideFile].
     * A move, not a copy: both folders are in the app's cache.
     */
    suspend fun setAsideCapture(): String = withContext(Dispatchers.IO) {
        val target = newSetAsideFile()
        if (!captureFile.renameTo(target)) {
            captureFile.delete()
            throw IOException("Could not set the photo aside")
        }
        checkReadable(target)
        target.name
    }

    /**
     * Copies the photo at [uri] (Photo Picker) aside for cropping, full size. A copy, because the permission to read
     * a picked photo doesn't outlast Android closing the app. Returns its name for [setAsideFile].
     */
    suspend fun setAside(uri: Uri): String = withContext(Dispatchers.IO) {
        val target = newSetAsideFile()
        try {
            val input = context.contentResolver.openInputStream(uri) ?: throw IOException("Could not open $uri")
            input.use { source -> target.outputStream().use { source.copyTo(it) } }
            checkReadable(target)
        } catch (e: IOException) {
            target.delete()
            throw e
        }
        target.name
    }

    /** Deletes a photo set aside for cropping, once it's cropped or the crop is cancelled. Only plain names. */
    suspend fun deleteSetAside(name: String) = withContext(Dispatchers.IO) {
        if (name.isNotEmpty() && File(name).name == name) setAsideFile(name).delete()
    }

    /**
     * Saves the part [box] of the photo [source] into the photos folder as a new photo: turned upright by its EXIF
     * note plus the user's [turns] (right +1, left −1), and downscaled like every photo. [box] is drawn on the photo
     * as shown on screen (upright, then turned). Only that part of the photo is loaded ([BitmapRegionDecoder]), so a
     * 50-megapixel photo doesn't fill the phone's memory. Returns the new file name.
     */
    suspend fun importCrop(source: File, box: CropBox, turns: Int): String = withContext(Dispatchers.IO) {
        val degrees = CropMath.totalDegrees(exifDegrees(source), turns)
        val decoder = try {
            newRegionDecoder(source)
        } catch (_: IOException) {
            // A format the part-loader can't open (HEIC on older Android): load the photo smaller and cut from that.
            return@withContext save(cutFromWhole(source, CropMath.toSource(box, degrees)), degrees)
        }
        val decoded = try {
            val pixels = CropMath.toPixels(CropMath.toSource(box, degrees), decoder.width, decoder.height)
            val options = BitmapFactory.Options().apply {
                inSampleSize = PhotoScaling.sampleSize(pixels.width, pixels.height)
            }
            decoder.decodeRegion(Rect(pixels.left, pixels.top, pixels.right, pixels.bottom), options)
                ?: throw IOException("Could not decode photo: $source")
        } finally {
            decoder.recycle()
        }
        save(decoded, degrees)
    }

    /**
     * A copy of [source] small enough to show on screen (long side at least [longSide] if the photo has it), turned
     * upright by its EXIF note but not by the user's turns. For the Crop the tag screen.
     */
    suspend fun preview(source: File, longSide: Int): Bitmap = withContext(Dispatchers.IO) {
        val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
        BitmapFactory.decodeFile(source.path, bounds)
        if (bounds.outWidth <= 0 || bounds.outHeight <= 0) throw IOException("Not a readable photo: $source")
        val options = BitmapFactory.Options().apply {
            inSampleSize = PhotoScaling.sampleSize(bounds.outWidth, bounds.outHeight, longSide)
        }
        val decoded = BitmapFactory.decodeFile(source.path, options) ?: throw IOException("Could not decode $source")
        rotate(decoded, exifDegrees(source))
    }

    /** Deletes a photo this screen imported but the user didn't keep. Only plain names inside [dir]. */
    suspend fun delete(name: String) = withContext(Dispatchers.IO) {
        if (name.isNotEmpty() && File(name).name == name) file(name).delete()
    }

    /** The camera's "turn me" note on [file], in degrees (0, 90, 180 or 270). Photos this app saved have none. */
    private fun exifDegrees(file: File): Int = try {
        PhotoScaling.rotationDegrees(
            ExifInterface(file.path).getAttributeInt(ExifInterface.TAG_ORIENTATION, ExifInterface.ORIENTATION_NORMAL),
        )
    } catch (_: IOException) {
        0
    }

    /** The part [sourceBox] (on the stored photo) of [source], from the whole photo decoded at about saved size. */
    private fun cutFromWhole(source: File, sourceBox: CropBox): Bitmap {
        val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
        BitmapFactory.decodeFile(source.path, bounds)
        if (bounds.outWidth <= 0 || bounds.outHeight <= 0) throw IOException("Not a readable photo: $source")
        val options = BitmapFactory.Options().apply {
            inSampleSize = PhotoScaling.sampleSize(bounds.outWidth, bounds.outHeight)
        }
        val whole = BitmapFactory.decodeFile(source.path, options) ?: throw IOException("Could not decode $source")
        val pixels = CropMath.toPixels(sourceBox, whole.width, whole.height)
        val part = Bitmap.createBitmap(whole, pixels.left, pixels.top, pixels.width, pixels.height)
        if (part !== whole) whole.recycle()
        return part
    }

    @Suppress("DEPRECATION") // newInstance(String) is API 31+; the app supports Android 8 (API 26).
    private fun newRegionDecoder(file: File): BitmapRegionDecoder =
        BitmapRegionDecoder.newInstance(file.path, false) ?: throw IOException("Not a readable photo: $file")

    private fun newSetAsideFile(): File {
        val folder = cropDir
        folder.listFiles()?.forEach { it.delete() }
        folder.mkdirs()
        return File(folder, "${UUID.randomUUID()}.jpg")
    }

    private fun checkReadable(file: File) {
        val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
        BitmapFactory.decodeFile(file.path, bounds)
        if (bounds.outWidth <= 0 || bounds.outHeight <= 0) {
            file.delete()
            throw IOException("Not a readable photo")
        }
    }

    /** Downscales [decoded], turns it [degrees] clockwise and saves it as a new JPEG. Recycles [decoded]. */
    private fun save(decoded: Bitmap, degrees: Int): String {
        val (width, height) = PhotoScaling.targetSize(decoded.width, decoded.height)
        val matrix = Matrix().apply {
            postScale(width.toFloat() / decoded.width, height.toFloat() / decoded.height)
            postRotate(degrees.toFloat())
        }
        val upright = Bitmap.createBitmap(decoded, 0, 0, decoded.width, decoded.height, matrix, true)

        dir.mkdirs()
        val name = "${UUID.randomUUID()}.jpg"
        val out = file(name)
        try {
            out.outputStream().use { upright.compress(Bitmap.CompressFormat.JPEG, JPEG_QUALITY, it) }
        } catch (e: IOException) {
            out.delete()
            throw e
        } finally {
            if (upright !== decoded) upright.recycle()
            decoded.recycle()
        }
        return name
    }

    private fun rotate(bitmap: Bitmap, degrees: Int): Bitmap {
        if (degrees == 0) return bitmap
        val matrix = Matrix().apply { postRotate(degrees.toFloat()) }
        val turned = Bitmap.createBitmap(bitmap, 0, 0, bitmap.width, bitmap.height, matrix, true)
        if (turned !== bitmap) bitmap.recycle()
        return turned
    }

    private companion object {
        const val JPEG_QUALITY = 85
    }
}
