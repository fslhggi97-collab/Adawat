package com.adawat.app.qr

import androidx.camera.core.ImageAnalysis
import androidx.camera.core.ImageProxy
import com.google.zxing.BarcodeFormat
import com.google.zxing.BinaryBitmap
import com.google.zxing.DecodeHintType
import com.google.zxing.MultiFormatReader
import com.google.zxing.NotFoundException
import com.google.zxing.PlanarYUVLuminanceSource
import com.google.zxing.common.HybridBinarizer

data class QrResult(
    val text: String,
    val format: String,
)

/**
 * Decodes barcodes / QR codes from CameraX YUV frames using ZXing core.
 * Pure on-device, no network and no Google Play services required.
 */
class QrAnalyzer(
    private val onResult: (QrResult) -> Unit,
) : ImageAnalysis.Analyzer {

    private val reader = MultiFormatReader().apply {
        val hints = mapOf(
            DecodeHintType.TRY_HARDER to true,
            DecodeHintType.POSSIBLE_FORMATS to listOf(
                BarcodeFormat.QR_CODE,
                BarcodeFormat.DATA_MATRIX,
                BarcodeFormat.AZTEC,
                BarcodeFormat.CODE_128,
                BarcodeFormat.CODE_39,
                BarcodeFormat.CODE_93,
                BarcodeFormat.EAN_13,
                BarcodeFormat.EAN_8,
                BarcodeFormat.UPC_A,
                BarcodeFormat.UPC_E,
                BarcodeFormat.PDF_417,
                BarcodeFormat.ITF,
                BarcodeFormat.CODABAR,
            ),
        )
        setHints(hints)
    }

    @Volatile
    private var paused = false

    fun pause() {
        paused = true
    }

    fun resume() {
        paused = false
    }

    override fun analyze(image: ImageProxy) {
        if (paused) {
            image.close()
            return
        }
        try {
            val rotation = image.imageInfo.rotationDegrees
            val plane = image.planes[0]
            val buffer = plane.buffer
            val width = image.width
            val height = image.height
            val rowStride = plane.rowStride

            val yData = ByteArray(width * height)
            buffer.rewind()
            if (rowStride == width) {
                buffer.get(yData, 0, minOf(buffer.remaining(), width * height))
            } else {
                val row = ByteArray(rowStride)
                for (r in 0 until height) {
                    val toRead = minOf(rowStride, buffer.remaining())
                    if (toRead <= 0) break
                    buffer.get(row, 0, toRead)
                    System.arraycopy(row, 0, yData, r * width, minOf(width, toRead))
                }
            }

            val upright = rotateY(yData, width, height, rotation)
            val (uprightWidth, uprightHeight) =
                if (rotation == 90 || rotation == 270) height to width else width to height

            val source = PlanarYUVLuminanceSource(
                upright,
                uprightWidth,
                uprightHeight,
                0,
                0,
                uprightWidth,
                uprightHeight,
                false,
            )
            val bitmap = BinaryBitmap(HybridBinarizer(source))

            try {
                val result = reader.decodeWithState(bitmap)
                if (!paused) {
                    paused = true
                    onResult(QrResult(result.text, result.barcodeFormat.name))
                }
            } catch (_: NotFoundException) {
                // No code in this frame; keep scanning.
            } catch (_: Exception) {
                // Ignore malformed frames.
            } finally {
                reader.reset()
            }
        } catch (_: Exception) {
            // Ignore malformed frames.
        } finally {
            image.close()
        }
    }

    /**
     * Rotates a luminance plane clockwise by [degrees] so it is upright.
     * Output width/height swap for 90 and 270 degrees.
     */
    private fun rotateY(src: ByteArray, width: Int, height: Int, degrees: Int): ByteArray {
        return when (degrees) {
            90 -> {
                // New size: width' = height, height' = width
                val out = ByteArray(width * height)
                for (y in 0 until width) {
                    val rowBase = y * height
                    for (x in 0 until height) {
                        out[rowBase + x] = src[(height - 1 - x) * width + y]
                    }
                }
                out
            }
            180 -> {
                val size = width * height
                val out = ByteArray(size)
                for (i in 0 until size) {
                    out[i] = src[size - 1 - i]
                }
                out
            }
            270 -> {
                // New size: width' = height, height' = width
                val out = ByteArray(width * height)
                for (y in 0 until width) {
                    val rowBase = y * height
                    for (x in 0 until height) {
                        out[rowBase + x] = src[x * width + (width - 1 - y)]
                    }
                }
                out
            }
            else -> src
        }
    }
}
