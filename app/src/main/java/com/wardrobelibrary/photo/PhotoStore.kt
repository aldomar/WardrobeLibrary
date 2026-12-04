package com.wardrobelibrary.photo

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Matrix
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
 */
class PhotoStore(private val context: Context) {
    val dir: File = File(context.filesDir, "photos")

    /** Where the camera app writes a new photo before it is imported. Shared through FileProvider (`file_paths.xml`). */
    private val captureFile: File get() = File(File(context.cacheDir, "camera"), "capture.jpg")

    fun file(name: String): File = File(dir, name)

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

        val (width, height) = PhotoScaling.targetSize(decoded.width, decoded.height)
        val matrix = Matrix().apply {
            postScale(width.toFloat() / decoded.width, height.toFloat() / decoded.height)
            postRotate(PhotoScaling.rotationDegrees(orientation).toFloat())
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
        name
    }

    /** Deletes a photo this screen imported but the user didn't keep. Only plain names inside [dir]. */
    suspend fun delete(name: String) = withContext(Dispatchers.IO) {
        if (name.isNotEmpty() && File(name).name == name) file(name).delete()
    }

    private companion object {
        const val JPEG_QUALITY = 85
    }
}
