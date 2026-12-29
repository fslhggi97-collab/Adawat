package com.adawat.app.scanner

import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Matrix
import android.graphics.Paint
import android.graphics.PointF
import androidx.exifinterface.media.ExifInterface
import java.io.File
import java.io.FileOutputStream
import kotlin.math.hypot
import kotlin.math.max

object BitmapUtils {

    /**
     * Decodes a JPEG file downscaled so its longest edge is at most [maxDim],
     * and applies the EXIF rotation written by CameraX.
     */
    fun decodeScaled(file: File, maxDim: Int = 2400): Bitmap? {
        val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
        BitmapFactory.decodeFile(file.absolutePath, bounds)
        if (bounds.outWidth <= 0 || bounds.outHeight <= 0) return null

        var sample = 1
        while (max(bounds.outWidth, bounds.outHeight) / sample > maxDim) {
            sample *= 2
        }
        val options = BitmapFactory.Options().apply {
            inSampleSize = sample
            inPreferredConfig = Bitmap.Config.ARGB_8888
        }
        val decoded = try {
            BitmapFactory.decodeFile(file.absolutePath, options)
        } catch (_: Exception) {
            null
        } ?: return null

        return applyExifRotation(decoded, file)
    }

    private fun applyExifRotation(bitmap: Bitmap, file: File): Bitmap {
        val orientation = try {
            ExifInterface(file.absolutePath).getAttributeInt(
                ExifInterface.TAG_ORIENTATION,
                ExifInterface.ORIENTATION_NORMAL,
            )
        } catch (_: Exception) {
            ExifInterface.ORIENTATION_NORMAL
        }

        val matrix = Matrix()
        when (orientation) {
            ExifInterface.ORIENTATION_ROTATE_90 -> matrix.postRotate(90f)
            ExifInterface.ORIENTATION_ROTATE_180 -> matrix.postRotate(180f)
            ExifInterface.ORIENTATION_ROTATE_270 -> matrix.postRotate(270f)
            ExifInterface.ORIENTATION_FLIP_HORIZONTAL -> matrix.postScale(-1f, 1f)
            ExifInterface.ORIENTATION_FLIP_VERTICAL -> matrix.postScale(1f, -1f)
            ExifInterface.ORIENTATION_TRANSPOSE -> {
                matrix.postRotate(90f)
                matrix.postScale(-1f, 1f)
            }
            ExifInterface.ORIENTATION_TRANSVERSE -> {
                matrix.postRotate(270f)
                matrix.postScale(-1f, 1f)
            }
            else -> return bitmap
        }

        return try {
            val rotated = Bitmap.createBitmap(bitmap, 0, 0, bitmap.width, bitmap.height, matrix, true)
            if (rotated !== bitmap) bitmap.recycle()
            rotated
        } catch (_: Exception) {
            bitmap
        }
    }

    fun saveJpeg(bitmap: Bitmap, file: File, quality: Int = 92): Boolean {
        return try {
            FileOutputStream(file).use { out ->
                bitmap.compress(Bitmap.CompressFormat.JPEG, quality, out)
            }
        } catch (_: Exception) {
            false
        }
    }

    /**
     * Applies a perspective transform (4-point polygon -> rectangle) to crop
     * the document. [corners] are normalized (0..1) in order: top-left,
     * top-right, bottom-right, bottom-left.
     */
    fun cropToQuad(source: Bitmap, corners: List<PointF>): Bitmap? {
        if (corners.size != 4) return null
        val w = source.width.toFloat()
        val h = source.height.toFloat()
        val src = floatArrayOf(
            corners[0].x * w, corners[0].y * h,
            corners[1].x * w, corners[1].y * h,
            corners[2].x * w, corners[2].y * h,
            corners[3].x * w, corners[3].y * h,
        )

        fun dist(x1: Float, y1: Float, x2: Float, y2: Float): Float =
            hypot((x1 - x2).toDouble(), (y1 - y2).toDouble()).toFloat()

        var outW = max(
            dist(src[0], src[1], src[2], src[3]), // top edge
            dist(src[6], src[7], src[4], src[5]), // bottom edge
        )
        var outH = max(
            dist(src[0], src[1], src[6], src[7]), // left edge
            dist(src[2], src[3], src[4], src[5]), // right edge
        )
        if (outW < 16f || outH < 16f) return null

        // Cap the output resolution to keep memory usage reasonable.
        val scale = minOf(1f, 2400f / max(outW, outH))
        outW = (outW * scale).coerceAtLeast(1f)
        outH = (outH * scale).coerceAtLeast(1f)

        val dst = floatArrayOf(0f, 0f, outW, 0f, outW, outH, 0f, outH)
        val matrix = Matrix()
        if (!matrix.setPolyToPoly(src, 0, dst, 0, 4)) return null

        return try {
            val output = Bitmap.createBitmap(
                outW.toInt().coerceAtLeast(1),
                outH.toInt().coerceAtLeast(1),
                Bitmap.Config.ARGB_8888,
            )
            val canvas = Canvas(output)
            canvas.drawColor(Color.WHITE)
            val paint = Paint(Paint.ANTI_ALIAS_FLAG or Paint.FILTER_BITMAP_FLAG).apply {
                isDither = true
            }
            canvas.drawBitmap(source, matrix, paint)
            output
        } catch (_: Exception) {
            null
        }
    }
}
