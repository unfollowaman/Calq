package com.example.share

import android.content.ClipData
import android.content.Context
import android.content.Intent
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Canvas
import android.graphics.Paint
import android.graphics.Path
import android.graphics.Rect
import android.graphics.RectF
import android.graphics.Typeface
import android.net.Uri
import androidx.core.content.ContextCompat
import androidx.core.content.FileProvider
import androidx.core.content.res.ResourcesCompat
import androidx.core.graphics.withClip
import com.example.R
import java.io.File
import java.io.FileOutputStream
import java.io.OutputStream

/**
 * Shared PNG export utilities used across Calculator, Graph, and Formula card sharing:
 * bounded cache pruning, lossless PNG stream/cache encoding, FileProvider Intent construction,
 * safe font resolution, and CALQ brand logo badge rendering.
 */
object CalqPngShareUtil {

    const val DEFAULT_MAX_CACHED_FILES = 6
    const val DEFAULT_MAX_CACHE_AGE_MS = 60L * 60L * 1000L // 1 hour

    fun pruneCache(
        dir: File,
        nowMs: Long = System.currentTimeMillis(),
        maxFiles: Int = DEFAULT_MAX_CACHED_FILES,
        maxAgeMs: Long = DEFAULT_MAX_CACHE_AGE_MS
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

    fun contentUriFor(context: Context, pngFile: File): Uri {
        val authority = "${context.packageName}.fileprovider"
        return FileProvider.getUriForFile(context, authority, pngFile)
    }

    fun createImageShareIntent(
        context: Context,
        pngFile: File,
        subject: String,
        chooserTitle: String
    ): Intent {
        val uri = contentUriFor(context, pngFile)
        val sendIntent = Intent(Intent.ACTION_SEND).apply {
            type = "image/png"
            putExtra(Intent.EXTRA_STREAM, uri)
            putExtra(Intent.EXTRA_SUBJECT, subject)
            clipData = ClipData.newRawUri(subject, uri)
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        }
        return Intent.createChooser(sendIntent, chooserTitle).apply {
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        }
    }

    fun compressPngToStream(
        bitmap: Bitmap,
        stream: OutputStream,
        errorMessage: String = "Failed to encode PNG."
    ) {
        stream.use { out ->
            val ok = bitmap.compress(Bitmap.CompressFormat.PNG, 100, out)
            check(ok) { errorMessage }
            out.flush()
        }
    }

    fun writeBitmapToCachePng(
        context: Context,
        cacheSubDir: String,
        fileStem: String,
        bitmap: Bitmap,
        recycleAfterWrite: Boolean = true,
        maxFiles: Int = DEFAULT_MAX_CACHED_FILES,
        maxAgeMs: Long = DEFAULT_MAX_CACHE_AGE_MS,
        errorMessage: String = "Failed to encode PNG."
    ): File {
        val outDir = File(context.cacheDir, cacheSubDir).apply { mkdirs() }
        pruneCache(outDir, maxFiles = maxFiles, maxAgeMs = maxAgeMs)
        val outFile = File(outDir, "${fileStem}_${System.currentTimeMillis()}.png")
        try {
            compressPngToStream(bitmap, FileOutputStream(outFile), errorMessage)
        } finally {
            if (recycleAfterWrite && !bitmap.isRecycled) {
                bitmap.recycle()
            }
        }
        return outFile
    }

    fun safeFont(context: Context, resId: Int, fallback: Typeface, style: Int): Typeface {
        return try {
            val base = ResourcesCompat.getFont(context, resId) ?: fallback
            Typeface.create(base, style)
        } catch (_: Exception) {
            Typeface.create(fallback, style)
        }
    }

    fun drawBrandLogo(
        context: Context,
        canvas: Canvas,
        dstRect: RectF,
        logoResId: Int = R.drawable.ic_launcher_foreground,
        bgArgb: Int? = null,
        borderArgb: Int? = null,
        drawMonogramFallback: Boolean = false,
        fallbackBgArgb: Int = 0xFF111111.toInt(),
        fallbackFgArgb: Int = 0xFFFFFFFF.toInt()
    ) {
        val cornerRadius = dstRect.width() * 0.22f
        val rounded = Path().apply { addRoundRect(dstRect, cornerRadius, cornerRadius, Path.Direction.CW) }
        val resolvedBg = bgArgb ?: runCatching {
            ContextCompat.getColor(context, R.color.ic_launcher_background)
        }.getOrDefault(fallbackBgArgb)

        var decoded = false
        canvas.withClip(rounded) {
            if (bgArgb != null) {
                drawRect(
                    dstRect,
                    Paint(Paint.ANTI_ALIAS_FLAG).apply {
                        color = resolvedBg
                        style = Paint.Style.FILL
                    }
                )
            }
            try {
                val rawLogo = BitmapFactory.decodeResource(context.resources, logoResId)
                if (rawLogo != null) {
                    if (bgArgb == null) {
                        drawRect(
                            dstRect,
                            Paint(Paint.ANTI_ALIAS_FLAG).apply {
                                color = resolvedBg
                                style = Paint.Style.FILL
                            }
                        )
                    }
                    val insetX = (rawLogo.width * 0.14f).toInt()
                    val insetY = (rawLogo.height * 0.14f).toInt()
                    val srcRect = Rect(insetX, insetY, rawLogo.width - insetX, rawLogo.height - insetY)
                    drawBitmap(
                        rawLogo,
                        srcRect,
                        dstRect,
                        Paint(Paint.ANTI_ALIAS_FLAG or Paint.FILTER_BITMAP_FLAG)
                    )
                    rawLogo.recycle()
                    decoded = true
                }
            } catch (_: Exception) {
                // Fall through gracefully in headless test environments
            }
        }

        if (borderArgb != null) {
            canvas.drawRoundRect(
                dstRect,
                cornerRadius,
                cornerRadius,
                Paint(Paint.ANTI_ALIAS_FLAG).apply {
                    color = borderArgb
                    style = Paint.Style.STROKE
                    strokeWidth = 2f
                }
            )
        } else if (!decoded && drawMonogramFallback) {
            canvas.drawRoundRect(
                dstRect,
                cornerRadius,
                cornerRadius,
                Paint(Paint.ANTI_ALIAS_FLAG).apply {
                    color = fallbackBgArgb
                    style = Paint.Style.FILL
                }
            )
            val monoPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = fallbackFgArgb
                textSize = dstRect.width() * 0.44f
                typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD)
                textAlign = Paint.Align.CENTER
            }
            val baseline = dstRect.centerY() - (monoPaint.descent() + monoPaint.ascent()) / 2f
            canvas.drawText("Q", dstRect.centerX(), baseline, monoPaint)
        }
    }
}
