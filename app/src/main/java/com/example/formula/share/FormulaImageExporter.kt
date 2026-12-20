package com.example.formula.share

import android.content.ClipData
import android.content.ContentValues
import android.content.Context
import android.content.Intent
import android.graphics.Bitmap
import android.net.Uri
import android.os.Build
import android.os.Environment
import android.provider.MediaStore
import androidx.core.content.FileProvider
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File
import java.io.FileOutputStream

/**
 * Handles off-main-thread PNG encoding, bounded cache lifecycle management,
 * Android `FileProvider` sharing intents, and scoped-storage gallery saving
 * for CALQ Formula Library image cards.
 *
 * Requires zero broad storage permissions (`MediaStore` scoped storage on API 29+).
 */
object FormulaImageExporter {

    const val SHARED_FORMULAS_DIR = "shared_formulas"
    const val MAX_CACHED_FILES = 6
    const val MAX_CACHE_AGE_MS = 60L * 60L * 1000L // 1 hour

    /**
     * Renders [data] into a crisp standalone Bitmap off the main thread.
     */
    suspend fun renderBitmapAsync(context: Context, data: FormulaShareCardData): Result<Bitmap> =
        withContext(Dispatchers.Default) {
            runCatching {
                FormulaCardRenderer.render(context.applicationContext, data)
            }
        }

    /**
     * Writes [bitmap] to `cacheDir/shared_formulas/` as a lossless PNG without recycling [bitmap],
     * allowing the caller to keep displaying it in the preview dialog until dismissed.
     */
    suspend fun writePngToCache(
        context: Context,
        bitmap: Bitmap,
        suggestedFileName: String
    ): Result<File> = withContext(Dispatchers.IO) {
        runCatching {
            check(!bitmap.isRecycled) { "Formula preview image is no longer available." }
            val outDir = File(context.cacheDir, SHARED_FORMULAS_DIR).apply { mkdirs() }
            pruneCache(outDir)

            val safeName = sanitizeFileName(suggestedFileName)
            val stem = safeName.removeSuffix(".png")
            val outFile = File(outDir, "${stem}_${System.currentTimeMillis()}.png")
            FileOutputStream(outFile).use { stream ->
                val ok = bitmap.compress(Bitmap.CompressFormat.PNG, 100, stream)
                check(ok) { "Failed to encode formula image as PNG." }
                stream.flush()
            }
            outFile
        }
    }

    /**
     * Removes stale cached exports older than [maxAgeMs] and caps total retained files
     * at [maxFiles] so repeated formula shares never accumulate unbounded temp storage.
     */
    fun pruneCache(
        dir: File,
        nowMs: Long = System.currentTimeMillis(),
        maxFiles: Int = MAX_CACHED_FILES,
        maxAgeMs: Long = MAX_CACHE_AGE_MS
    ) {
        val files = dir.listFiles()?.filter { it.isFile && it.name.endsWith(".png") } ?: return
        val fresh = mutableListOf<File>()
        for (file in files) {
            if (nowMs - file.lastModified() > maxAgeMs) {
                file.delete()
            } else {
                fresh += file
            }
        }
        fresh.sortedByDescending { it.lastModified() }
            .drop(maxFiles.coerceAtLeast(0))
            .forEach { it.delete() }
    }

    /**
     * Resolves a secure `content://` URI for [pngFile] via the existing app [FileProvider].
     */
    fun contentUriFor(context: Context, pngFile: File): Uri {
        val authority = "${context.packageName}.fileprovider"
        return FileProvider.getUriForFile(context, authority, pngFile)
    }

    /**
     * Builds the native Android `ACTION_SEND` chooser Intent for sharing a formula PNG card.
     */
    fun createShareIntent(context: Context, pngFile: File, subject: String): Intent {
        val uri = contentUriFor(context, pngFile)
        val sendIntent = Intent(Intent.ACTION_SEND).apply {
            type = "image/png"
            putExtra(Intent.EXTRA_STREAM, uri)
            putExtra(Intent.EXTRA_SUBJECT, subject)
            clipData = ClipData.newRawUri(subject, uri)
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        }
        return Intent.createChooser(sendIntent, "Share Formula Image").apply {
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        }
    }

    /**
     * Saves [bitmap] into the user's Pictures/CALQ gallery folder via Scoped Storage
     * (`MediaStore.Images.Media` + `IS_PENDING` on API 29+) with zero storage permissions.
     */
    suspend fun saveImageToGallery(
        context: Context,
        bitmap: Bitmap,
        suggestedFileName: String
    ): Result<Uri> = withContext(Dispatchers.IO) {
        runCatching {
            check(!bitmap.isRecycled) { "Formula image is no longer available." }
            val resolver = context.contentResolver
            val safeName = sanitizeFileName(suggestedFileName)
            val stem = safeName.removeSuffix(".png")
            val displayName = "${stem}_${System.currentTimeMillis()}.png"

            val values = ContentValues().apply {
                put(MediaStore.Images.Media.DISPLAY_NAME, displayName)
                put(MediaStore.Images.Media.MIME_TYPE, "image/png")
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                    put(MediaStore.Images.Media.RELATIVE_PATH, "${Environment.DIRECTORY_PICTURES}/CALQ")
                    put(MediaStore.Images.Media.IS_PENDING, 1)
                }
            }

            val collection = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                MediaStore.Images.Media.getContentUri(MediaStore.VOLUME_EXTERNAL_PRIMARY)
            } else {
                MediaStore.Images.Media.EXTERNAL_CONTENT_URI
            }

            val uri = resolver.insert(collection, values)
                ?: error("Unable to create image entry in gallery.")

            try {
                val out = resolver.openOutputStream(uri)
                    ?: error("Unable to open gallery output stream.")
                out.use { stream ->
                    val ok = bitmap.compress(Bitmap.CompressFormat.PNG, 100, stream)
                    check(ok) { "Failed to encode formula PNG for gallery." }
                    stream.flush()
                }
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                    val publish = ContentValues().apply {
                        put(MediaStore.Images.Media.IS_PENDING, 0)
                    }
                    resolver.update(uri, publish, null, null)
                }
                uri
            } catch (t: Throwable) {
                runCatching { resolver.delete(uri, null, null) }
                throw t
            }
        }
    }

    /**
     * Writes [bitmap] as a PNG to a user-selected Storage Access Framework document [destinationUri].
     * Used on API 26–28 (Android 8.0–9.0) where direct `MediaStore` writes require legacy
     * `WRITE_EXTERNAL_STORAGE` permission.
     */
    suspend fun writePngToUri(
        context: Context,
        bitmap: Bitmap,
        destinationUri: Uri
    ): Result<Uri> = withContext(Dispatchers.IO) {
        runCatching {
            check(!bitmap.isRecycled) { "Formula image is no longer available." }
            val out = context.contentResolver.openOutputStream(destinationUri)
                ?: error("Unable to open selected file location.")
            out.use { stream ->
                val ok = bitmap.compress(Bitmap.CompressFormat.PNG, 100, stream)
                check(ok) { "Failed to encode formula PNG." }
                stream.flush()
            }
            destinationUri
        }
    }

    internal fun sanitizeFileName(raw: String): String {
        val cleaned = raw.lowercase()
            .replace(Regex("[^a-z0-9._-]+"), "_")
            .trim('_', '.')
            .ifEmpty { "calq_formula.png" }
        return if (cleaned.endsWith(".png")) cleaned else "$cleaned.png"
    }
}
