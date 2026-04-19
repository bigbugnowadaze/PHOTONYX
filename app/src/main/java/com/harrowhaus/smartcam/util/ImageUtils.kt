package com.harrowhaus.smartcam.util

import android.content.ContentValues
import android.content.Context
import android.graphics.ImageFormat
import android.graphics.Rect
import android.graphics.YuvImage
import android.net.Uri
import android.os.Environment
import android.provider.MediaStore
import android.util.Log
import androidx.exifinterface.media.ExifInterface
import java.io.File
import java.util.Arrays

object ImageUtils {
    /**
     * Saves a raw NV21 byte array to the MediaStore as a JPEG.
     */
    fun saveResultToJpeg(
        context: Context,
        nv21: ByteArray,
        width: Int,
        height: Int,
        prefix: String,
        rotationDegrees: Int
    ): String? {
        val filename = "smartcam_${prefix}_${System.currentTimeMillis()}.jpg"
        val contentValues = ContentValues().apply {
            put(MediaStore.MediaColumns.DISPLAY_NAME, filename)
            put(MediaStore.MediaColumns.MIME_TYPE, "image/jpeg")
            put(MediaStore.MediaColumns.RELATIVE_PATH, Environment.DIRECTORY_PICTURES + "/SmartCam")
        }

        val resolver = context.contentResolver
        val uri = resolver.insert(MediaStore.Images.Media.EXTERNAL_CONTENT_URI, contentValues)

        return try {
            uri?.let {
                resolver.openOutputStream(it).use { out ->
                    val yuvImage = YuvImage(nv21, ImageFormat.NV21, width, height, null)
                    yuvImage.compressToJpeg(Rect(0, 0, width, height), 95, out)
                }

                // Write EXIF orientation
                resolver.openFileDescriptor(it, "rw")?.use { pfd ->
                    val exif = ExifInterface(pfd.fileDescriptor)
                    val orientation = when (rotationDegrees) {
                        90 -> ExifInterface.ORIENTATION_ROTATE_90
                        180 -> ExifInterface.ORIENTATION_ROTATE_180
                        270 -> ExifInterface.ORIENTATION_ROTATE_270
                        else -> ExifInterface.ORIENTATION_NORMAL
                    }
                    exif.setAttribute(ExifInterface.TAG_ORIENTATION, orientation.toString())
                    exif.saveAttributes()
                }
                filename
            }
        } catch (e: Exception) {
            Log.e("SmartCam", "Failed to save to MediaStore", e)
            null
        }
    }

    /**
     * Constructs a full NV21 buffer from Y, U, and V planes.
     * Handles different strides and interleaves U/V correctly.
     */
    fun constructNv21(
        y: ByteArray, u: ByteArray, v: ByteArray,
        width: Int, height: Int,
        yStride: Int, uStride: Int, vStride: Int,
        uPixelStride: Int, vPixelStride: Int
    ): ByteArray {
        val nv21 = ByteArray(width * height * 3 / 2)
        // Copy Y (compact it if stride > width)
        for (row in 0 until height) {
            System.arraycopy(y, row * yStride, nv21, row * width, width)
        }
        
        val uvStart = width * height
        val uvWidth = width / 2
        val uvHeight = height / 2

        if (u.isEmpty() || v.isEmpty()) {
            Arrays.fill(nv21, uvStart, nv21.size, 128.toByte())
            return nv21
        }

        for (row in 0 until uvHeight) {
            for (col in 0 until uvWidth) {
                val vIdx = row * vStride + col * vPixelStride
                val uIdx = row * uStride + col * uPixelStride
                // NV21 is V, U, V, U...
                nv21[uvStart + row * width + col * 2] = v[vIdx]
                nv21[uvStart + row * width + col * 2 + 1] = u[uIdx]
            }
        }
        return nv21
    }
}
