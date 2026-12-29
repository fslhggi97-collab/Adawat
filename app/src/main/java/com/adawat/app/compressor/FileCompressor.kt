package com.adawat.app.compressor

import android.content.ContentValues
import android.content.Context
import android.net.Uri
import android.os.Build
import android.os.Environment
import android.provider.MediaStore
import android.provider.OpenableColumns
import androidx.core.content.FileProvider
import java.io.File
import java.io.FileOutputStream
import java.io.IOException
import java.util.Locale
import java.util.zip.Deflater
import java.util.zip.ZipEntry
import java.util.zip.ZipOutputStream

data class SelectedFile(
    val name: String,
    val size: Long,
)

data class CompressionResult(
    val shareUri: Uri,
    val zipName: String,
    val originalName: String,
    val originalSize: Long,
    val compressedSize: Long,
    val savedToDownloads: Boolean,
) {
    val savedBytes: Long
        get() = (originalSize - compressedSize).coerceAtLeast(0L)

    val savedPercent: Int
        get() = if (originalSize > 0L) ((savedBytes * 100.0) / originalSize).toInt() else 0
}

object FileCompressor {

    private const val BUFFER_SIZE = 64 * 1024

    /** Reads the display name and size of a content URI (size may be -1 if unknown). */
    fun readMetadata(context: Context, uri: Uri): SelectedFile {
        var name: String? = null
        var size = -1L
        try {
            context.contentResolver.query(
                uri,
                arrayOf(OpenableColumns.DISPLAY_NAME, OpenableColumns.SIZE),
                null,
                null,
                null,
            )?.use { cursor ->
                if (cursor.moveToFirst()) {
                    val nameIndex = cursor.getColumnIndex(OpenableColumns.DISPLAY_NAME)
                    if (nameIndex >= 0 && !cursor.isNull(nameIndex)) name = cursor.getString(nameIndex)
                    val sizeIndex = cursor.getColumnIndex(OpenableColumns.SIZE)
                    if (sizeIndex >= 0 && !cursor.isNull(sizeIndex)) size = cursor.getLong(sizeIndex)
                }
            }
        } catch (_: Exception) {
            // Fall back to the URI itself.
        }
        val fallback = uri.lastPathSegment?.substringAfterLast('/') ?: "file"
        return SelectedFile(name = name?.takeIf { it.isNotBlank() } ?: fallback, size = size)
    }

    /**
     * Streams the picked file into a single-entry ZIP using best compression,
     * saves a copy to Downloads/Adawat (API 29+) or the app folder (older),
     * and returns the result. Runs on a background thread.
     */
    fun compress(
        context: Context,
        uri: Uri,
        originalName: String,
        originalSize: Long,
        onProgress: (bytesRead: Long, totalBytes: Long) -> Unit = { _, _ -> },
    ): CompressionResult {
        val outDir = File(context.cacheDir, "compressed").apply { mkdirs() }
        outDir.listFiles()?.forEach { old -> if (old.isFile) old.delete() }

        val safeName = originalName.ifBlank { "file" }
        val base = safeName.substringBeforeLast('.', safeName).ifBlank { "file" }
        val zipName = "$base.zip"
        val cacheFile = File(outDir, zipName)

        var totalRead = 0L
        var lastReport = 0L

        try {
            val rawInput = context.contentResolver.openInputStream(uri)
                ?: throw IOException("Cannot open input stream")
            ZipOutputStream(FileOutputStream(cacheFile)).use { zip ->
                zip.setLevel(Deflater.BEST_COMPRESSION)
                zip.putNextEntry(ZipEntry(safeName))
                rawInput.use { input ->
                    val buffer = ByteArray(BUFFER_SIZE)
                    while (true) {
                        val read = input.read(buffer)
                        if (read < 0) break
                        zip.write(buffer, 0, read)
                        totalRead += read
                        if (totalRead - lastReport >= 128 * 1024) {
                            lastReport = totalRead
                            onProgress(totalRead, originalSize)
                        }
                    }
                }
                zip.closeEntry()
            }
            onProgress(totalRead, originalSize)
        } catch (e: Exception) {
            cacheFile.delete()
            throw e
        }

        val compressedSize = cacheFile.length()
        val actualOriginal = if (originalSize > 0L) originalSize else totalRead

        return try {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                val shareUri = saveToDownloads(context, cacheFile, zipName)
                CompressionResult(
                    shareUri = shareUri,
                    zipName = zipName,
                    originalName = safeName,
                    originalSize = actualOriginal,
                    compressedSize = compressedSize,
                    savedToDownloads = true,
                )
            } else {
                saveToAppFolder(context, cacheFile, zipName)
                val shareUri = FileProvider.getUriForFile(
                    context,
                    "${context.packageName}.fileprovider",
                    cacheFile,
                )
                CompressionResult(
                    shareUri = shareUri,
                    zipName = zipName,
                    originalName = safeName,
                    originalSize = actualOriginal,
                    compressedSize = compressedSize,
                    savedToDownloads = false,
                )
            }
        } catch (e: Exception) {
            cacheFile.delete()
            throw e
        }
    }

    private fun saveToDownloads(context: Context, cacheFile: File, zipName: String): Uri {
        val resolver = context.contentResolver
        val values = ContentValues().apply {
            put(MediaStore.Downloads.DISPLAY_NAME, zipName)
            put(MediaStore.Downloads.MIME_TYPE, "application/zip")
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
        return uri
    }

    private fun saveToAppFolder(context: Context, cacheFile: File, zipName: String) {
        val dir = context.getExternalFilesDir(Environment.DIRECTORY_DOWNLOADS) ?: context.filesDir
        if (!dir.exists()) dir.mkdirs()
        cacheFile.copyTo(File(dir, zipName), overwrite = true)
    }

    fun formatSize(bytes: Long): String {
        if (bytes < 0) return "—"
        if (bytes < 1024) return "$bytes B"
        val units = arrayOf("KB", "MB", "GB", "TB")
        var value = bytes / 1024.0
        var index = 0
        while (value >= 1024.0 && index < units.size - 1) {
            value /= 1024.0
            index++
        }
        return String.format(Locale.US, if (value >= 100) "%.0f %s" else "%.1f %s", value, units[index])
    }
}
