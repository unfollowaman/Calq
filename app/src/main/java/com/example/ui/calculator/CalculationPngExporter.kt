package com.example.ui.calculator

import android.content.Context
import android.content.Intent
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Paint
import android.graphics.Path
import android.graphics.RectF
import android.graphics.Typeface
import android.text.Layout
import android.text.StaticLayout
import android.text.TextPaint
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import androidx.core.graphics.createBitmap
import androidx.core.graphics.withClip
import androidx.core.graphics.withTranslation
import com.example.R
import com.example.math.AngleUnit
import com.example.share.CalqPngShareUtil
import com.example.ui.theme.CalqThemeColors
import java.io.File
import kotlin.math.min

/**
 * Palette snapshot used when rendering standalone 3:4 portrait PNG exports of a calculation.
 */
data class CalculationExportPalette(
    val isDark: Boolean,
    val backgroundArgb: Int,
    val cardSurfaceArgb: Int,
    val footerSurfaceArgb: Int,
    val borderArgb: Int,
    val dotArgb: Int,
    val primaryTextArgb: Int,
    val secondaryTextArgb: Int,
    val accentArgb: Int,
    val accentContainerArgb: Int
) {
    companion object {
        fun fromCalqColors(colors: CalqThemeColors): CalculationExportPalette {
            val dotColor = if (colors.isDark) {
                colors.onSurfaceVariant.copy(alpha = 0.16f)
            } else {
                colors.outline.copy(alpha = 0.24f)
            }
            val resultInk = if (colors.isDark) colors.onSurface else colors.primary
            return CalculationExportPalette(
                isDark = colors.isDark,
                backgroundArgb = colors.background.toArgb(),
                cardSurfaceArgb = if (colors.isDark) {
                    colors.surfaceContainerLow.toArgb()
                } else {
                    colors.surfaceContainerLowest.toArgb()
                },
                footerSurfaceArgb = colors.surfaceContainerLow.toArgb(),
                borderArgb = colors.outlineVariant.toArgb(),
                dotArgb = dotColor.toArgb(),
                primaryTextArgb = resultInk.toArgb(),
                secondaryTextArgb = colors.onSurfaceVariant.toArgb(),
                accentArgb = colors.primary.toArgb(),
                accentContainerArgb = colors.primaryContainer.toArgb()
            )
        }
    }
}

/**
 * Renders standalone 3:4 portrait PNG cards of the active CALQ calculation with
 * a dotted paper display card, wrapped calculation steps, prominent result, and
 * official CALQ branding anchored cleanly at the bottom, then shares via Android FileProvider.
 */
object CalculationPngExporter {

    const val EXPORT_WIDTH_PX = 1200
    const val EXPORT_HEIGHT_PX = 1600
    const val SHARED_CALCULATIONS_DIR = "shared_calculations"
    const val MAX_CACHED_FILES = 6
    const val MAX_CACHE_AGE_MS = 60L * 60L * 1000L // 1 hour

    fun pruneCache(
        dir: File,
        nowMs: Long = System.currentTimeMillis(),
        maxFiles: Int = MAX_CACHED_FILES,
        maxAgeMs: Long = MAX_CACHE_AGE_MS
    ) = CalqPngShareUtil.pruneCache(dir, nowMs, maxFiles, maxAgeMs)

    /**
     * Renders a crisp 3:4 portrait Bitmap (`1200 × 1600` by default) displaying the calculation
     * card on top and official CALQ branding along the bottom band.
     */
    fun renderCalculationBitmap(
        context: Context,
        expression: String,
        primaryResult: String,
        angleUnit: AngleUnit,
        palette: CalculationExportPalette,
        widthPx: Int = EXPORT_WIDTH_PX,
        heightPx: Int = EXPORT_HEIGHT_PX
    ): Bitmap {
        val bitmap = createBitmap(widthPx, heightPx)
        val canvas = Canvas(bitmap)

        val displayBold = CalqPngShareUtil.safeFont(context, R.font.mulish_bold, Typeface.SANS_SERIF, Typeface.BOLD)
        val displaySemiBold = CalqPngShareUtil.safeFont(context, R.font.mulish_semibold, Typeface.SANS_SERIF, Typeface.BOLD)
        val bodyMedium = CalqPngShareUtil.safeFont(context, R.font.instrument_sans_medium, Typeface.SANS_SERIF, Typeface.NORMAL)
        val monoMedium = CalqPngShareUtil.safeFont(context, R.font.spline_sans_mono_semibold, Typeface.MONOSPACE, Typeface.BOLD)

        val margin = widthPx * 0.06f
        val contentWidth = widthPx - margin * 2f

        // 1. Background fill + subtle editorial frame + top crimson accent bar
        canvas.drawColor(palette.backgroundArgb)

        val outerFramePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = palette.borderArgb
            style = Paint.Style.STROKE
            strokeWidth = 2f
        }
        canvas.drawRoundRect(
            RectF(24f, 24f, widthPx - 24f, heightPx - 24f),
            28f,
            28f,
            outerFramePaint
        )

        val accentBarPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = palette.accentArgb
            style = Paint.Style.FILL
        }
        canvas.drawRoundRect(RectF(margin, 24f, margin + 120f, 30f), 3f, 3f, accentBarPaint)

        // 2. Reserve bottom band exclusively for CALQ branding
        val brandingBarHeight = 148f
        val brandingTop = heightPx - margin - brandingBarHeight
        val cardTop = margin + 12f
        val cardBottom = (brandingTop - 32f).coerceAtLeast(cardTop + 600f)
        val cardRect = RectF(margin, cardTop, widthPx - margin, cardBottom)

        // 3. Main dotted calculation display card
        val cardFillPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = palette.cardSurfaceArgb
            style = Paint.Style.FILL
        }
        val cardBorderPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = palette.borderArgb
            style = Paint.Style.STROKE
            strokeWidth = 2.5f
        }
        canvas.drawRoundRect(cardRect, 32f, 32f, cardFillPaint)

        val cardClip = Path().apply { addRoundRect(cardRect, 32f, 32f, Path.Direction.CW) }
        canvas.withClip(cardClip) {
            drawDottedGrid(this, cardRect, palette.dotArgb)

            val innerPad = 56f
            val innerLeft = cardRect.left + innerPad
            val innerRight = cardRect.right - innerPad
            val innerWidth = (innerRight - innerLeft).coerceAtLeast(200f)
            val innerTop = cardRect.top + innerPad
            val innerBottom = cardRect.bottom - innerPad

            // Top-left DEG/RAD pill inside card
            val angleText = angleUnit.name
            val angleTextPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = palette.accentArgb
                textSize = 26f
                typeface = monoMedium
                letterSpacing = 0.06f
            }
            val pillPadH = 26f
            val pillWidth = angleTextPaint.measureText(angleText) + pillPadH * 2f
            val pillHeight = 52f
            val pillRect = RectF(innerLeft, innerTop, innerLeft + pillWidth, innerTop + pillHeight)
            val pillFill = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = palette.accentContainerArgb
                style = Paint.Style.FILL
            }
            drawRoundRect(pillRect, 14f, 14f, pillFill)
            val pillTextY = pillRect.centerY() - (angleTextPaint.descent() + angleTextPaint.ascent()) / 2f
            drawText(angleText, pillRect.left + pillPadH, pillTextY, angleTextPaint)

            // Bottom-anchored calculation steps + result inside the dotted card
            val cleanedResult = primaryResult.trim().ifEmpty { "0" }
            val cleanedExpr = expression.trim()
            val showExprLine = cleanedExpr.isNotEmpty() && cleanedExpr != cleanedResult

            val resultPaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
                color = palette.primaryTextArgb
                typeface = displayBold
                letterSpacing = -0.02f
                textSize = fitSingleLineTextSize(
                    text = cleanedResult,
                    paintBase = this,
                    maxWidth = innerWidth,
                    startSizePx = 136f,
                    minSizePx = 52f
                )
            }
            val resultLayout = buildStaticLayout(cleanedResult, resultPaint, innerWidth.toInt())
            val resultTop = (innerBottom - resultLayout.height).coerceAtLeast(pillRect.bottom + 40f)

            if (showExprLine) {
                val exprAreaBottom = resultTop - 34f
                val exprAreaMaxHeight = (exprAreaBottom - (pillRect.bottom + 40f)).coerceAtLeast(60f)

                var chosenExprSize = 54f
                var exprLayout: StaticLayout
                while (true) {
                    val exprPaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
                        color = palette.secondaryTextArgb
                        typeface = displaySemiBold
                        textSize = chosenExprSize
                    }
                    exprLayout = buildStaticLayout(cleanedExpr, exprPaint, innerWidth.toInt())
                    if (exprLayout.height <= exprAreaMaxHeight || chosenExprSize <= 26f) {
                        break
                    }
                    chosenExprSize -= 6f
                }

                val exprTop = (exprAreaBottom - exprLayout.height).coerceAtLeast(pillRect.bottom + 40f)
                withClip(innerLeft, pillRect.bottom + 32f, innerRight, exprAreaBottom) {
                    withTranslation(innerLeft, exprTop) {
                        exprLayout.draw(this)
                    }
                }

                // Subtle rule separating steps and final answer
                val rulePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                    color = palette.borderArgb
                    strokeWidth = 2f
                }
                val ruleWidth = min(innerWidth * 0.32f, 260f)
                val ruleY = resultTop - 16f
                drawLine(innerRight - ruleWidth, ruleY, innerRight, ruleY, rulePaint)
            }

            withTranslation(innerLeft, resultTop) {
                resultLayout.draw(this)
            }
        }
        canvas.drawRoundRect(cardRect, 32f, 32f, cardBorderPaint)

        // 4. Bottom CALQ Branding Band
        val brandAreaRect = RectF(margin, brandingTop, widthPx - margin, heightPx - margin)
        val brandDividerPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = palette.borderArgb
            strokeWidth = 2f
        }
        canvas.drawLine(
            brandAreaRect.left + 8f,
            brandAreaRect.top,
            brandAreaRect.right - 8f,
            brandAreaRect.top,
            brandDividerPaint
        )

        val logoSize = 84f
        val logoTop = brandAreaRect.top + (brandAreaRect.height() - logoSize) / 2f + 6f
        val logoRect = RectF(brandAreaRect.left, logoTop, brandAreaRect.left + logoSize, logoTop + logoSize)
        CalqPngShareUtil.drawBrandLogo(
            context = context,
            canvas = canvas,
            dstRect = logoRect,
            logoResId = if (palette.isDark) R.drawable.ic_launcher_foreground else R.drawable.calq_splash_foreground_light,
            bgArgb = if (palette.isDark) 0xFF1A1A18.toInt() else palette.cardSurfaceArgb,
            borderArgb = palette.borderArgb
        )

        val wordmarkPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = if (palette.isDark) 0xFFFFFFFF.toInt() else Color(0xFF111111).toArgb()
            textSize = 44f
            typeface = displayBold
            letterSpacing = 0.03f
        }
        val subtitlePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = palette.secondaryTextArgb
            textSize = 24f
            typeface = bodyMedium
        }

        val textX = logoRect.right + 24f
        canvas.drawText("CALQ", textX, logoRect.top + 40f, wordmarkPaint)
        canvas.drawText("Scientific Calculator", textX, logoRect.top + 74f, subtitlePaint)

        // Bottom-right subtle badge balancing the CALQ wordmark
        val badgeLabel = "CALCULATION"
        val badgePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = palette.secondaryTextArgb
            textSize = 21f
            typeface = monoMedium
            letterSpacing = 0.08f
        }
        val badgeW = badgePaint.measureText(badgeLabel) + 40f
        val badgeH = 48f
        val badgeRect = RectF(
            brandAreaRect.right - badgeW,
            logoRect.centerY() - badgeH / 2f,
            brandAreaRect.right,
            logoRect.centerY() + badgeH / 2f
        )
        val badgeBgPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = palette.footerSurfaceArgb
            style = Paint.Style.FILL
        }
        canvas.drawRoundRect(badgeRect, 14f, 14f, badgeBgPaint)
        canvas.drawRoundRect(badgeRect, 14f, 14f, outerFramePaint)
        val badgeY = badgeRect.centerY() - (badgePaint.descent() + badgePaint.ascent()) / 2f
        canvas.drawText(badgeLabel, badgeRect.left + 20f, badgeY, badgePaint)

        return bitmap
    }

    private fun drawDottedGrid(canvas: Canvas, rect: RectF, dotArgb: Int) {
        val dotPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = dotArgb
            style = Paint.Style.FILL
        }
        val spacing = 36f
        val edgePad = 24f
        val radius = 2.1f
        var y = rect.top + edgePad
        while (y <= rect.bottom - edgePad) {
            var x = rect.left + edgePad
            while (x <= rect.right - edgePad) {
                canvas.drawCircle(x, y, radius, dotPaint)
                x += spacing
            }
            y += spacing
        }
    }

    private fun fitSingleLineTextSize(
        text: String,
        paintBase: TextPaint,
        maxWidth: Float,
        startSizePx: Float,
        minSizePx: Float
    ): Float {
        var size = startSizePx
        val probe = TextPaint(paintBase)
        while (size > minSizePx) {
            probe.textSize = size
            if (probe.measureText(text) <= maxWidth) {
                return size
            }
            size -= 6f
        }
        return minSizePx
    }

    private fun buildStaticLayout(text: CharSequence, paint: TextPaint, widthPx: Int): StaticLayout {
        return StaticLayout.Builder.obtain(text, 0, text.length, paint, widthPx.coerceAtLeast(1))
            .setAlignment(Layout.Alignment.ALIGN_OPPOSITE)
            .setLineSpacing(0f, 1.15f)
            .setIncludePad(false)
            .build()
    }

    /**
     * Writes the rendered 3:4 portrait PNG into the app's cache directory (`shared_calculations/`)
     * and cleans up stale temporary exports.
     */
    fun exportToCachePng(
        context: Context,
        expression: String,
        primaryResult: String,
        angleUnit: AngleUnit,
        palette: CalculationExportPalette
    ): Result<File> = runCatching {
        val bitmap = renderCalculationBitmap(
            context = context,
            expression = expression,
            primaryResult = primaryResult,
            angleUnit = angleUnit,
            palette = palette
        )
        CalqPngShareUtil.writeBitmapToCachePng(
            context = context,
            cacheSubDir = SHARED_CALCULATIONS_DIR,
            fileStem = "calq_calc",
            bitmap = bitmap,
            recycleAfterWrite = true,
            maxFiles = MAX_CACHED_FILES,
            maxAgeMs = MAX_CACHE_AGE_MS,
            errorMessage = "Failed to encode calculation PNG."
        )
    }

    /**
     * Builds the native Android share Intent for a cached calculation PNG via FileProvider.
     */
    fun createShareIntent(context: Context, pngFile: File): Intent =
        CalqPngShareUtil.createImageShareIntent(
            context = context,
            pngFile = pngFile,
            subject = "CALQ Calculation",
            chooserTitle = "Share Calculation"
        )
}
