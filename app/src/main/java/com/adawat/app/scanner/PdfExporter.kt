package com.adawat.app.scanner

import android.content.ContentValues
import android.content.Context
import android.graphics.Paint
import android.graphics.RectF
import android.graphics.pdf.PdfDocument
import android.net.Uri
import android.os.Build
import android.os.Environment
import android.provider.MediaStore
import androidx.core.content.FileProvider
import java.io.File
import java.io.FileOutputStream
import java.io.IOException
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

data class PdfExportResult(
    val shareUri: Uri,
    val fileName: String,
    val savedToDownloads: Boolean,
)

object PdfExporter {

    private const val PAGE_WIDTH = 595 // A4 at 72 dpi
    private const val PAGE_HEIGHT = 842
    private const val MARGIN = 22f

    /**
     * Builds a PDF from the captured page images (each already cropped) and
     * saves it to Downloads/Adawat on Android 10+, or the app documents folder
     * on older versions. Runs on a background thread.
     */
    fun export(
        context: Context,
        pageFiles: List<File>,
        filePrefix: String = "مستند",
    ): PdfExportResult {
        if (pageFiles.isEmpty()) throw IOException("No pages to export")

        val pdfDir = File(context.cacheDir, "pdfs").apply { mkdirs() }
        // Keep only the file we are about to create.
        pdfDir.listFiles()?.forEach { old ->
            if (old.isFile) old.delete()
        }

        val stamp = SimpleDateFormat("yyyyMMdd-HHmmss", Locale.US).format(Date())
        val fileName = "$filePrefix-$stamp.pdf"
        val cacheFile = File(pdfDir, fileName)

        val document = PdfDocument()
        try {
            var pageNumber = 0
            for (file in pageFiles) {
                val bitmap = BitmapUtils.decodeScaled(file, maxDim = 2400) ?: continue
                pageNumber++
                val pageInfo = PdfDocument.PageInfo.Builder(PAGE_WIDTH, PAGE_HEIGHT, pageNumber).create()
                val page = document.startPage(pageInfo)
                val canvas = page.canvas
                canvas.drawColor(android.graphics.Color.WHITE)

                val availableW = PAGE_WIDTH - MARGIN * 2
                val availableH = PAGE_HEIGHT - MARGIN * 2
                val scale = minOf(availableW / bitmap.width, availableH / bitmap.height)
                val drawW = bitmap.width * scale
                val drawH = bitmap.height * scale
                val left = (PAGE_WIDTH - drawW) / 2f
                val top = (PAGE_HEIGHT - drawH) / 2f
                val paint = Paint(Paint.ANTI_ALIAS_FLAG or Paint.FILTER_BITMAP_FLAG)
                canvas.drawBitmap(
                    bitmap,
                    null,
                    RectF(left, top, left + drawW, top + drawH),
                    paint,
                )
                document.finishPage(page)
                bitmap.recycle()
            }
            if (pageNumber == 0) throw IOException("No readable pages")

            FileOutputStream(cacheFile).use { out ->
                document.writeTo(out)
            }
        } catch (e: Exception) {
            cacheFile.delete()
            throw e
        } finally {
            document.close()
        }

        return try {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                saveToDownloads(context, cacheFile, fileName)
            } else {
                saveToAppDocuments(context, cacheFile, fileName)
            }
        } catch (e: Exception) {
            cacheFile.delete()
            throw e
        }
    }

    private fun saveToDownloads(context: Context, cacheFile: File, fileName: String): PdfExportResult {
        val resolver = context.contentResolver
        val values = ContentValues().apply {
            put(MediaStore.Downloads.DISPLAY_NAME, fileName)
            put(MediaStore.Downloads.MIME_TYPE, "application/pdf")
            put(MediaStore.Downloads.RELATIVE_PATH, Environment.DIRECTORY_DOWNLOADS + "/Adawat")
            put(MediaStore.Downloads.IS_PENDING, 1)
        }
        val uri = resolver.insert(MediaStore.Downloads.EXTERNAL_CONTENT_URI, values)
            ?: throw IOException("Could not create file in Downloads")

        try {
            resolver.openOutputStream(uri)?.use { out ->
                cacheFile.inputStream().use { input -> input.copyTo(out) }
            } ?: throw IOException("Could not open output stream")

            val done = ContentValues().apply { put(MediaStore.Downloads.IS_PENDING, 0) }
            resolver.update(uri, done, null, null)
        } catch (e: Exception) {
            runCatching { resolver.delete(uri, null, null) }
            throw e
        }

        return PdfExportResult(
            shareUri = uri,
            fileName = fileName,
            savedToDownloads = true,
        )
    }

    private fun saveToAppDocuments(context: Context, cacheFile: File, fileName: String): PdfExportResult {
        val dir = context.getExternalFilesDir(Environment.DIRECTORY_DOCUMENTS) ?: context.filesDir
        val destination = File(dir, fileName)
        cacheFile.copyTo(destination, overwrite = true)
        val shareUri = FileProvider.getUriForFile(
            context,
            "${context.packageName}.fileprovider",
            cacheFile,
        )
        return PdfExportResult(
            shareUri = shareUri,
            fileName = fileName,
            savedToDownloads = false,
        )
    }
}
