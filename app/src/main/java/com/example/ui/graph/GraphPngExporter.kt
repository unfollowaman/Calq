package com.example.ui.graph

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
import android.text.TextPaint
import android.text.TextUtils
import androidx.compose.ui.graphics.toArgb
import androidx.core.content.ContextCompat
import androidx.core.content.FileProvider
import com.example.R
import com.example.math.AngleUnit
import com.example.math.GraphEvaluator
import com.example.ui.screens.formatTick
import com.example.ui.screens.niceGridStep
import com.example.ui.theme.CalqThemeColors
import com.example.viewmodel.GraphViewport
import com.example.viewmodel.PlottedFunction
import java.io.File
import java.io.FileOutputStream
import java.text.DecimalFormat
import kotlin.math.abs
import kotlin.math.ceil

/**
 * Palette snapshot used when rendering standalone 3:4 portrait PNG exports.
 */
data class GraphExportPalette(
    val backgroundArgb: Int,
    val plotSurfaceArgb: Int,
    val legendSurfaceArgb: Int,
    val borderArgb: Int,
    val gridArgb: Int,
    val axisArgb: Int,
    val primaryTextArgb: Int,
    val secondaryTextArgb: Int,
    val accentArgb: Int
) {
    companion object {
        fun fromCalqColors(colors: CalqThemeColors): GraphExportPalette = GraphExportPalette(
            backgroundArgb = colors.background.toArgb(),
            plotSurfaceArgb = colors.surfaceContainerLowest.toArgb(),
            legendSurfaceArgb = colors.surfaceContainerLow.toArgb(),
            borderArgb = colors.outlineVariant.toArgb(),
            gridArgb = colors.outlineVariant.toArgb(),
            axisArgb = colors.outline.toArgb(),
            primaryTextArgb = colors.onSurface.toArgb(),
            secondaryTextArgb = colors.onSurfaceVariant.toArgb(),
            accentArgb = colors.primary.toArgb()
        )
    }
}

/**
 * Renders standalone 3:4 portrait PNG exports of the active CALQ graph with
 * CALQ branding, coordinate grid/axes/labels, strictly clipped visible curves,
 * and a color-matched equation legend, then shares via Android FileProvider.
 */
object GraphPngExporter {

    const val EXPORT_WIDTH_PX = 1200
    const val EXPORT_HEIGHT_PX = 1600
    const val SHARED_GRAPHS_DIR = "shared_graphs"
    const val MAX_CACHED_FILES = 6
    const val MAX_CACHE_AGE_MS = 60L * 60L * 1000L // 1 hour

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
     * Returns only currently visible, compiled functions in their display order.
     */
    fun visibleFunctions(functions: List<PlottedFunction>): List<PlottedFunction> {
        return functions.filter { it.isEnabled && it.compiled != null }
    }

    /**
     * Renders a crisp 3:4 portrait Bitmap representing the current graph viewport and visible curves.
     */
    fun renderGraphBitmap(
        context: Context,
        functions: List<PlottedFunction>,
        viewport: GraphViewport,
        angleUnit: AngleUnit,
        palette: GraphExportPalette,
        widthPx: Int = EXPORT_WIDTH_PX,
        heightPx: Int = EXPORT_HEIGHT_PX
    ): Bitmap {
        val bitmap = Bitmap.createBitmap(widthPx, heightPx, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(bitmap)
        val visible = visibleFunctions(functions)

        val margin = widthPx * 0.055f
        val contentWidth = widthPx - margin * 2f

        // 1. Background fill
        canvas.drawColor(palette.backgroundArgb)

        // 2. Branded CALQ Header (Official logo + title + angle unit pill)
        val headerTop = margin
        val logoSize = 72f
        val logoRect = RectF(margin, headerTop, margin + logoSize, headerTop + logoSize)
        drawBrandLogo(context, canvas, logoRect)

        val titlePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = palette.primaryTextArgb
            textSize = 40f
            typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD)
        }
        val subtitlePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = palette.secondaryTextArgb
            textSize = 24f
            typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.NORMAL)
        }

        val textStartX = logoRect.right + 20f
        canvas.drawText("CALQ", textStartX, headerTop + 34f, titlePaint)
        canvas.drawText("Cartesian Graph", textStartX, headerTop + 64f, subtitlePaint)

        // Angle unit badge on right
        val badgeText = angleUnit.name
        val badgePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = palette.primaryTextArgb
            textSize = 24f
            typeface = Typeface.create(Typeface.MONOSPACE, Typeface.BOLD)
        }
        val badgeTextWidth = badgePaint.measureText(badgeText)
        val badgeWidth = badgeTextWidth + 36f
        val badgeHeight = 46f
        val badgeRect = RectF(
            widthPx - margin - badgeWidth,
            headerTop + (logoSize - badgeHeight) / 2f,
            widthPx - margin,
            headerTop + (logoSize + badgeHeight) / 2f
        )
        val badgeFillPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = palette.legendSurfaceArgb
            style = Paint.Style.FILL
        }
        val borderPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = palette.borderArgb
            style = Paint.Style.STROKE
            strokeWidth = 2f
        }
        canvas.drawRoundRect(badgeRect, 10f, 10f, badgeFillPaint)
        canvas.drawRoundRect(badgeRect, 10f, 10f, borderPaint)
        val badgeTextY = badgeRect.centerY() - (badgePaint.descent() + badgePaint.ascent()) / 2f
        canvas.drawText(badgeText, badgeRect.left + 18f, badgeTextY, badgePaint)

        // Header divider
        val dividerY = headerTop + logoSize + 24f
        canvas.drawLine(margin, dividerY, widthPx - margin, dividerY, borderPaint)

        // 3. Plot Rectangle (strictly clipped coordinate plane)
        val plotTop = dividerY + 26f
        val legendReservedHeight = when {
            visible.size <= 3 -> 320f
            visible.size <= 6 -> 380f
            else -> 420f
        }
        val footerHeight = 44f
        val plotBottom = (heightPx - margin - footerHeight - legendReservedHeight - 24f)
            .coerceAtLeast(plotTop + 420f)
        val plotRect = RectF(margin, plotTop, widthPx - margin, plotBottom)

        val plotBgPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = palette.plotSurfaceArgb
            style = Paint.Style.FILL
        }
        canvas.drawRoundRect(plotRect, 16f, 16f, plotBgPaint)

        // Strict clip to plot rectangle so curves and grid never escape bounds
        canvas.save()
        val clipPath = Path().apply { addRoundRect(plotRect, 16f, 16f, Path.Direction.CW) }
        canvas.clipPath(clipPath)
        drawPlotRegion(
            canvas = canvas,
            plotRect = plotRect,
            visibleFunctions = visible,
            viewport = viewport,
            angleUnit = angleUnit,
            palette = palette
        )
        canvas.restore()

        // Crisp border frame over plot edges
        canvas.drawRoundRect(plotRect, 16f, 16f, borderPaint)

        // 4. Color-Matched Equation Legend Card
        val legendTop = plotRect.bottom + 24f
        val legendBottom = heightPx - margin - footerHeight
        val legendRect = RectF(margin, legendTop, widthPx - margin, legendBottom)
        canvas.drawRoundRect(legendRect, 16f, 16f, badgeFillPaint)
        canvas.drawRoundRect(legendRect, 16f, 16f, borderPaint)

        drawLegendSection(
            canvas = canvas,
            legendRect = legendRect,
            visibleFunctions = visible,
            palette = palette
        )

        // 5. Subtle footer with viewport range & branding
        val labelFormatter = DecimalFormat("#.##")
        val xMin = viewport.centerX - viewport.xSpan / 2.0
        val xMax = viewport.centerX + viewport.xSpan / 2.0
        val footerPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = palette.secondaryTextArgb
            textSize = 21f
            typeface = Typeface.create(Typeface.MONOSPACE, Typeface.NORMAL)
        }
        val rangeText = "x ∈ [${formatTick(xMin, labelFormatter)}, ${formatTick(xMax, labelFormatter)}]"
        val footerY = heightPx - margin - 8f
        canvas.drawText(rangeText, margin, footerY, footerPaint)

        val rightNote = "CALQ"
        val rightNoteW = footerPaint.measureText(rightNote)
        canvas.drawText(rightNote, margin + contentWidth - rightNoteW, footerY, footerPaint)

        return bitmap
    }

    private fun drawBrandLogo(context: Context, canvas: Canvas, dstRect: RectF) {
        try {
            val rawLogo = BitmapFactory.decodeResource(context.resources, R.drawable.ic_launcher_foreground)
            if (rawLogo != null) {
                canvas.save()
                val radius = dstRect.width() * 0.22f
                val rounded = Path().apply { addRoundRect(dstRect, radius, radius, Path.Direction.CW) }
                canvas.clipPath(rounded)
                val bgPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                    color = ContextCompat.getColor(context, R.color.ic_launcher_background)
                    style = Paint.Style.FILL
                }
                canvas.drawRect(dstRect, bgPaint)
                val insetX = (rawLogo.width * 0.14f).toInt()
                val insetY = (rawLogo.height * 0.14f).toInt()
                val srcRect = Rect(insetX, insetY, rawLogo.width - insetX, rawLogo.height - insetY)
                canvas.drawBitmap(rawLogo, srcRect, dstRect, Paint(Paint.ANTI_ALIAS_FLAG or Paint.FILTER_BITMAP_FLAG))
                canvas.restore()
                rawLogo.recycle()
            }
        } catch (_: Exception) {
            // Fall back cleanly if resource cannot be decoded in a headless unit test environment
        }
    }

    private fun drawPlotRegion(
        canvas: Canvas,
        plotRect: RectF,
        visibleFunctions: List<PlottedFunction>,
        viewport: GraphViewport,
        angleUnit: AngleUnit,
        palette: GraphExportPalette
    ) {
        val w = plotRect.width()
        val h = plotRect.height()
        if (w <= 0f || h <= 0f) return

        val xSpan = viewport.xSpan
        val unitsPerPx = xSpan / w.toDouble()
        val ySpan = unitsPerPx * h.toDouble()

        val xMin = viewport.centerX - xSpan / 2.0
        val xMax = viewport.centerX + xSpan / 2.0
        val yMin = viewport.centerY - ySpan / 2.0
        val yMax = viewport.centerY + ySpan / 2.0

        fun toX(x: Double): Float = plotRect.left + ((x - xMin) / xSpan * w).toFloat()
        fun toY(y: Double): Float = plotRect.top + ((yMax - y) / ySpan * h).toFloat()

        val gridStep = niceGridStep(xSpan / 7.0)
        val labelFormatter = DecimalFormat("#.##")

        val gridPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = palette.gridArgb
            strokeWidth = 1.5f
            style = Paint.Style.STROKE
        }
        val axisPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = palette.axisArgb
            strokeWidth = 3f
            style = Paint.Style.STROKE
        }
        val tickPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = palette.secondaryTextArgb
            textSize = 22f
            typeface = Typeface.MONOSPACE
        }

        // Vertical grid lines & X tick labels
        val firstX = ceil(xMin / gridStep) * gridStep
        val axisYScreen = toY(0.0).coerceIn(plotRect.top + 32f, plotRect.bottom - 18f)
        var gx = firstX
        var guard = 0
        while (gx <= xMax && guard < 100) {
            val sx = toX(gx)
            canvas.drawLine(sx, plotRect.top, sx, plotRect.bottom, gridPaint)
            if (abs(gx) > gridStep * 0.01) {
                canvas.drawText(formatTick(gx, labelFormatter), sx + 5f, axisYScreen - 8f, tickPaint)
            }
            gx += gridStep
            guard++
        }

        // Horizontal grid lines & Y tick labels
        val firstY = ceil(yMin / gridStep) * gridStep
        val axisXScreen = toX(0.0).coerceIn(plotRect.left + 10f, plotRect.right - 68f)
        var gy = firstY
        guard = 0
        while (gy <= yMax && guard < 100) {
            val sy = toY(gy)
            canvas.drawLine(plotRect.left, sy, plotRect.right, sy, gridPaint)
            if (abs(gy) > gridStep * 0.01) {
                canvas.drawText(formatTick(gy, labelFormatter), axisXScreen + 8f, sy - 6f, tickPaint)
            }
            gy += gridStep
            guard++
        }

        // Primary axes
        if (yMin <= 0.0 && yMax >= 0.0) {
            val sy0 = toY(0.0)
            canvas.drawLine(plotRect.left, sy0, plotRect.right, sy0, axisPaint)
        }
        if (xMin <= 0.0 && xMax >= 0.0) {
            val sx0 = toX(0.0)
            canvas.drawLine(sx0, plotRect.top, sx0, plotRect.bottom, axisPaint)
        }

        // Plot each visible curve using the exact GraphEvaluator & discontinuity logic
        val samples = 720
        val dx = xSpan / samples.toDouble()
        val yRenderLimit = ySpan * 4.0

        for (fn in visibleFunctions) {
            val compiled = fn.compiled ?: continue
            val curvePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = fn.colorArgb.toInt()
                style = Paint.Style.STROKE
                strokeWidth = 5.5f
                strokeCap = Paint.Cap.ROUND
                strokeJoin = Paint.Join.ROUND
            }
            val path = Path()
            var hasActiveSegment = false
            var prevMathX = 0.0
            var prevMathY = 0.0

            for (i in 0..samples) {
                val x = xMin + i * dx
                val y = compiled.evaluateAt(x, angleUnit)
                if (!y.isFinite() || abs(y - viewport.centerY) > yRenderLimit.coerceAtLeast(1e6)) {
                    hasActiveSegment = false
                    continue
                }

                val sx = toX(x)
                val sy = toY(y)
                if (!sx.isFinite() || !sy.isFinite()) {
                    hasActiveSegment = false
                    continue
                }

                if (!hasActiveSegment) {
                    path.moveTo(sx, sy)
                    hasActiveSegment = true
                } else if (GraphEvaluator.hasDiscontinuityBetween(
                        compiled = compiled,
                        xPrev = prevMathX,
                        yPrev = prevMathY,
                        xCurr = x,
                        yCurr = y,
                        ySpan = ySpan,
                        angleUnit = angleUnit
                    )
                ) {
                    path.moveTo(sx, sy)
                } else {
                    path.lineTo(sx, sy)
                }
                prevMathX = x
                prevMathY = y
            }

            canvas.drawPath(path, curvePaint)
        }
    }

    private fun drawLegendSection(
        canvas: Canvas,
        legendRect: RectF,
        visibleFunctions: List<PlottedFunction>,
        palette: GraphExportPalette
    ) {
        val padX = 28f
        val padY = 26f
        val headerPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = palette.secondaryTextArgb
            textSize = 22f
            typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD)
            letterSpacing = 0.08f
        }
        canvas.drawText("EQUATIONS", legendRect.left + padX, legendRect.top + padY + 18f, headerPaint)

        val contentTop = legendRect.top + padY + 48f
        if (visibleFunctions.isEmpty()) {
            val emptyPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = palette.secondaryTextArgb
                textSize = 26f
                typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.NORMAL)
            }
            canvas.drawText("No visible curves", legendRect.left + padX, contentTop + 34f, emptyPaint)
            return
        }

        val useTwoColumns = visibleFunctions.size > 4
        val columnCount = if (useTwoColumns) 2 else 1
        val availableWidth = legendRect.width() - padX * 2f
        val columnGap = if (useTwoColumns) 28f else 0f
        val colWidth = (availableWidth - columnGap) / columnCount

        val exprPaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
            color = palette.primaryTextArgb
            textSize = if (useTwoColumns) 25f else 28f
            typeface = Typeface.MONOSPACE
        }
        val rowHeight = if (useTwoColumns) 54f else 62f
        val maxRowsPerCol = ((legendRect.bottom - contentTop - 16f) / rowHeight).toInt().coerceAtLeast(1)
        val maxItems = maxRowsPerCol * columnCount

        val displayed = visibleFunctions.take(maxItems)
        displayed.forEachIndexed { idx, fn ->
            val col = if (useTwoColumns) idx % columnCount else 0
            val row = if (useTwoColumns) idx / columnCount else idx
            val itemX = legendRect.left + padX + col * (colWidth + columnGap)
            val rowCenterY = contentTop + row * rowHeight + rowHeight * 0.48f

            val swatchPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = fn.colorArgb.toInt()
                style = Paint.Style.FILL
            }
            val swatchRect = RectF(itemX, rowCenterY - 14f, itemX + 10f, rowCenterY + 14f)
            canvas.drawRoundRect(swatchRect, 5f, 5f, swatchPaint)

            val label = "f(x) = ${fn.expression}"
            val maxTextWidth = (colWidth - 28f).coerceAtLeast(80f)
            val ellipsized = TextUtils.ellipsize(label, exprPaint, maxTextWidth, TextUtils.TruncateAt.END).toString()
            val baselineY = rowCenterY - (exprPaint.descent() + exprPaint.ascent()) / 2f
            canvas.drawText(ellipsized, swatchRect.right + 16f, baselineY, exprPaint)
        }
    }

    /**
     * Writes the rendered 3:4 portrait PNG into the app's cache directory (`shared_graphs/`)
     * and cleans up stale temporary exports.
     */
    fun exportToCachePng(
        context: Context,
        functions: List<PlottedFunction>,
        viewport: GraphViewport,
        angleUnit: AngleUnit,
        palette: GraphExportPalette
    ): Result<File> = runCatching {
        val outDir = File(context.cacheDir, SHARED_GRAPHS_DIR).apply { mkdirs() }
        pruneCache(outDir)

        val outFile = File(outDir, "calq_graph_${System.currentTimeMillis()}.png")
        val bitmap = renderGraphBitmap(
            context = context,
            functions = functions,
            viewport = viewport,
            angleUnit = angleUnit,
            palette = palette
        )
        try {
            FileOutputStream(outFile).use { stream ->
                val ok = bitmap.compress(Bitmap.CompressFormat.PNG, 100, stream)
                check(ok) { "Failed to encode graph PNG." }
                stream.flush()
            }
        } finally {
            bitmap.recycle()
        }
        outFile
    }

    /**
     * Builds the native Android share Intent for a cached graph PNG via FileProvider.
     */
    fun createShareIntent(context: Context, pngFile: File): Intent {
        val authority = "${context.packageName}.fileprovider"
        val uri = FileProvider.getUriForFile(context, authority, pngFile)
        val sendIntent = Intent(Intent.ACTION_SEND).apply {
            type = "image/png"
            putExtra(Intent.EXTRA_STREAM, uri)
            putExtra(Intent.EXTRA_SUBJECT, "CALQ Graph")
            clipData = ClipData.newRawUri("CALQ Graph", uri)
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        }
        return Intent.createChooser(sendIntent, "Share Graph").apply {
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        }
    }
}
