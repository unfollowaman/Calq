package com.example.formula.share

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Canvas
import android.graphics.Paint
import android.graphics.Path
import android.graphics.Rect
import android.graphics.RectF
import android.graphics.Typeface
import android.text.Layout
import android.text.StaticLayout
import android.text.TextPaint
import androidx.core.content.ContextCompat
import androidx.core.content.res.ResourcesCompat
import com.example.R
import kotlin.math.ceil
import kotlin.math.max
import kotlin.math.min

/**
 * Palette constants for exported CALQ formula cards.
 * Intentionally independent of the app's light/dark theme so shared cards
 * always have a consistent, publication-grade warm cream editorial aesthetic.
 */
object FormulaCardPalette {
    const val BACKGROUND = 0xFFF8F6F2.toInt()
    const val SURFACE = 0xFFFFFFFF.toInt()
    const val SURFACE_MUTED = 0xFFF2EFE8.toInt()
    const val INK_PRIMARY = 0xFF111111.toInt()
    const val INK_SECONDARY = 0xFF5C5A56.toInt()
    const val INK_TERTIARY = 0xFF7D7972.toInt()
    const val ACCENT = 0xFFC91F30.toInt()
    const val ACCENT_SOFT = 0xFFFFEDEC.toInt()
    const val BORDER_SUBTLE = 0xFFDDD8CE.toInt()
    const val BORDER_STRONG = 0xFF111111.toInt()
    const val DOT_GRID = 0xFFE5E0D6.toInt()
}

/**
 * Pure Android Canvas renderer for standalone educational CALQ formula PNG cards.
 *
 * Uses a two-pass layout algorithm:
 * 1. Measure every wrapped section accurately using [StaticLayout].
 * 2. Allocate a single `ARGB_8888` Bitmap sized at `1200 × max(1500, contentHeight)`
 *    (bounded safely by [MAX_HEIGHT_PX]) so short formulas use a crisp 4:5 aspect
 *    ratio while dense formulas expand cleanly with zero clipping or overlap.
 */
object FormulaCardRenderer {

    const val WIDTH_PX = 1200
    const val BASE_HEIGHT_PX = 1500
    const val MAX_HEIGHT_PX = 3000

    private const val MARGIN_X = 72f
    private const val MARGIN_TOP = 64f
    private const val MARGIN_BOTTOM = 56f
    private const val CONTENT_WIDTH = WIDTH_PX - MARGIN_X * 2f

    private const val HEADER_LOGO_SIZE = 62f
    private const val HEADER_DIVIDER_GAP = 26f
    private const val SECTION_GAP = 32f
    private const val FOOTER_HEIGHT = 56f

    private data class Fonts(
        val displayBold: Typeface,
        val displaySemiBold: Typeface,
        val bodyRegular: Typeface,
        val bodyMedium: Typeface,
        val bodyBold: Typeface,
        val monoRegular: Typeface,
        val monoSemiBold: Typeface
    )

    private data class MeasuredBlock(
        val height: Float,
        val draw: (Canvas, Float) -> Unit
    )

    fun render(context: Context, data: FormulaShareCardData): Bitmap {
        val fonts = loadFonts(context)
        val blocks = buildBlocks(context, data, fonts)

        val contentHeight = blocks.sumOf { it.height.toDouble() }.toFloat()
        val gapsHeight = if (blocks.size > 1) (blocks.size - 1) * SECTION_GAP else 0f
        val desiredHeight = ceil(MARGIN_TOP + contentHeight + gapsHeight + FOOTER_HEIGHT + MARGIN_BOTTOM).toInt()
        val finalHeight = desiredHeight.coerceIn(BASE_HEIGHT_PX, MAX_HEIGHT_PX)

        val bitmap = Bitmap.createBitmap(WIDTH_PX, finalHeight, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(bitmap)

        // 1. Warm cream paper background
        canvas.drawColor(FormulaCardPalette.BACKGROUND)

        // 2. Subtle outer editorial frame
        val framePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = FormulaCardPalette.BORDER_SUBTLE
            style = Paint.Style.STROKE
            strokeWidth = 2f
        }
        canvas.drawRoundRect(
            RectF(24f, 24f, WIDTH_PX - 24f, finalHeight - 24f),
            28f,
            28f,
            framePaint
        )

        // 3. Top crimson hairline signature accent
        val topBarPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = FormulaCardPalette.ACCENT
            style = Paint.Style.FILL
        }
        canvas.drawRoundRect(RectF(MARGIN_X, 24f, MARGIN_X + 120f, 30f), 3f, 3f, topBarPaint)

        // 4. Draw measured blocks sequentially with safe bottom clamp before footer
        val footerTop = finalHeight - MARGIN_BOTTOM - FOOTER_HEIGHT
        var y = MARGIN_TOP
        val blocksToDrawBottom = footerTop - 20f
        for ((index, block) in blocks.withIndex()) {
            if (y > blocksToDrawBottom) break
            canvas.save()
            // Clip only against extreme MAX_HEIGHT_PX overflow
            if (y + block.height > blocksToDrawBottom && finalHeight == MAX_HEIGHT_PX) {
                canvas.clipRect(0f, y, WIDTH_PX.toFloat(), blocksToDrawBottom)
            }
            block.draw(canvas, y)
            canvas.restore()
            y += block.height
            if (index < blocks.lastIndex) {
                y += SECTION_GAP
            }
        }

        // 5. Restrained footer anchored cleanly at the bottom
        drawFooter(canvas, data, fonts, footerTop)

        return bitmap
    }

    private fun loadFonts(context: Context): Fonts {
        fun safeFont(resId: Int, fallback: Typeface, style: Int): Typeface {
            return try {
                val base = ResourcesCompat.getFont(context, resId) ?: fallback
                Typeface.create(base, style)
            } catch (_: Exception) {
                Typeface.create(fallback, style)
            }
        }

        return Fonts(
            displayBold = safeFont(R.font.mulish_bold, Typeface.SANS_SERIF, Typeface.BOLD),
            displaySemiBold = safeFont(R.font.mulish_semibold, Typeface.SANS_SERIF, Typeface.BOLD),
            bodyRegular = safeFont(R.font.instrument_sans, Typeface.SANS_SERIF, Typeface.NORMAL),
            bodyMedium = safeFont(R.font.instrument_sans_medium, Typeface.SANS_SERIF, Typeface.NORMAL),
            bodyBold = safeFont(R.font.instrument_sans_bold, Typeface.SANS_SERIF, Typeface.BOLD),
            monoRegular = safeFont(R.font.spline_sans_mono, Typeface.MONOSPACE, Typeface.NORMAL),
            monoSemiBold = safeFont(R.font.spline_sans_mono_semibold, Typeface.MONOSPACE, Typeface.BOLD)
        )
    }

    private fun buildBlocks(
        context: Context,
        data: FormulaShareCardData,
        fonts: Fonts
    ): List<MeasuredBlock> {
        val blocks = mutableListOf<MeasuredBlock>()

        // Header + category/title + hero equation
        blocks += createHeaderBlock(context, data, fonts)
        blocks += createTitleBlock(data, fonts)
        blocks += createEquationHeroBlock(data, fonts)

        if (data.variant == FormulaCardVariant.CALCULATED) {
            if (data.inputs.isNotEmpty()) {
                blocks += createInputsBlock(data, fonts)
            }
            if (data.steps.isNotEmpty()) {
                blocks += createStepsBlock(data, fonts)
            }
            if (data.outputs.isNotEmpty()) {
                blocks += createFinalAnswerBlock(data, fonts)
            }
            if (data.warnings.isNotEmpty()) {
                blocks += createBulletSectionBlock(
                    heading = "NOTES",
                    items = data.warnings,
                    fonts = fonts,
                    muted = true
                )
            }
            if (data.variables.isNotEmpty()) {
                blocks += createVariablesBlock(
                    heading = "SYMBOLS",
                    variables = data.variables.take(6),
                    fonts = fonts,
                    compact = true
                )
            }
        } else {
            if (data.variables.isNotEmpty()) {
                blocks += createVariablesBlock(
                    heading = "VARIABLES",
                    variables = data.variables,
                    fonts = fonts,
                    compact = false
                )
            }
            if (data.explanation.isNotBlank()) {
                blocks += createExplanationBlock(data.explanation, fonts)
            }
            if (!data.unitsSummary.isNullOrBlank() || data.constants.isNotEmpty()) {
                blocks += createMetaStripBlock(data.unitsSummary, data.constants, fonts)
            }
            if (data.conditions.isNotEmpty()) {
                blocks += createBulletSectionBlock(
                    heading = "CONDITIONS & DOMAIN",
                    items = data.conditions,
                    fonts = fonts,
                    muted = false
                )
            }
            if (data.specialCases.isNotEmpty()) {
                blocks += createBulletSectionBlock(
                    heading = "SPECIAL CASES",
                    items = data.specialCases,
                    fonts = fonts,
                    muted = true
                )
            }
        }

        return blocks
    }

    private fun createHeaderBlock(
        context: Context,
        data: FormulaShareCardData,
        fonts: Fonts
    ): MeasuredBlock {
        val totalHeight = HEADER_LOGO_SIZE + HEADER_DIVIDER_GAP
        return MeasuredBlock(totalHeight) { canvas, top ->
            val logoRect = RectF(MARGIN_X, top, MARGIN_X + HEADER_LOGO_SIZE, top + HEADER_LOGO_SIZE)
            drawBrandLogo(context, canvas, logoRect)

            val wordmarkPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = FormulaCardPalette.INK_PRIMARY
                textSize = 34f
                typeface = fonts.displayBold
                letterSpacing = 0.04f
            }
            val subPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = FormulaCardPalette.INK_SECONDARY
                textSize = 20f
                typeface = fonts.bodyRegular
            }
            val subtitle = if (data.variant == FormulaCardVariant.CALCULATED) {
                "Formula Calculation"
            } else {
                "Formula Library"
            }
            val textX = logoRect.right + 18f
            canvas.drawText("CALQ", textX, top + 30f, wordmarkPaint)
            canvas.drawText(subtitle, textX, top + 55f, subPaint)

            // Right-side variant badge pill
            val isCalc = data.variant == FormulaCardVariant.CALCULATED
            val badgeText = data.variant.badgeLabel
            val badgePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = if (isCalc) FormulaCardPalette.ACCENT else FormulaCardPalette.INK_SECONDARY
                textSize = 18f
                typeface = fonts.bodyBold
                letterSpacing = 0.09f
            }
            val badgePadX = 20f
            val badgeW = badgePaint.measureText(badgeText) + badgePadX * 2f
            val badgeH = 42f
            val badgeRect = RectF(
                WIDTH_PX - MARGIN_X - badgeW,
                top + (HEADER_LOGO_SIZE - badgeH) / 2f,
                WIDTH_PX - MARGIN_X,
                top + (HEADER_LOGO_SIZE + badgeH) / 2f
            )
            val fillPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = if (isCalc) FormulaCardPalette.ACCENT_SOFT else FormulaCardPalette.SURFACE_MUTED
                style = Paint.Style.FILL
            }
            val strokePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = if (isCalc) FormulaCardPalette.ACCENT else FormulaCardPalette.BORDER_SUBTLE
                style = Paint.Style.STROKE
                strokeWidth = 1.6f
            }
            canvas.drawRoundRect(badgeRect, badgeH / 2f, badgeH / 2f, fillPaint)
            canvas.drawRoundRect(badgeRect, badgeH / 2f, badgeH / 2f, strokePaint)
            val baseline = badgeRect.centerY() - (badgePaint.descent() + badgePaint.ascent()) / 2f
            canvas.drawText(badgeText, badgeRect.left + badgePadX, baseline, badgePaint)

            // Crisp hairline divider
            val dividerY = top + HEADER_LOGO_SIZE + HEADER_DIVIDER_GAP
            val divPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = FormulaCardPalette.BORDER_SUBTLE
                strokeWidth = 1.5f
            }
            canvas.drawLine(MARGIN_X, dividerY, WIDTH_PX - MARGIN_X, dividerY, divPaint)
        }
    }

    private fun createTitleBlock(data: FormulaShareCardData, fonts: Fonts): MeasuredBlock {
        val metaParts = buildList {
            add(data.categoryName.uppercase())
            if (!data.angleUnitLabel.isNullOrBlank()) {
                add(data.angleUnitLabel.uppercase())
            }
            if (data.variant == FormulaCardVariant.REFERENCE && data.isInteractive) {
                add("INTERACTIVE")
            }
        }
        val metaText = metaParts.joinToString("  ·  ")

        val metaPaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
            color = FormulaCardPalette.ACCENT
            textSize = 20f
            typeface = fonts.bodyBold
            letterSpacing = 0.1f
        }
        val titleSize = when {
            data.title.length > 52 -> 38f
            data.title.length > 34 -> 44f
            else -> 50f
        }
        val titlePaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
            color = FormulaCardPalette.INK_PRIMARY
            textSize = titleSize
            typeface = fonts.displayBold
        }
        val titleLayout = buildStaticLayout(data.title, titlePaint, CONTENT_WIDTH.toInt(), Layout.Alignment.ALIGN_NORMAL, 1.12f)
        val metaH = 28f
        val modeExtraH = if (!data.modeLabel.isNullOrBlank()) 38f else 0f
        val totalH = metaH + 10f + titleLayout.height + modeExtraH

        return MeasuredBlock(totalH) { canvas, top ->
            val metaBase = top - metaPaint.ascent()
            canvas.drawText(metaText, MARGIN_X, metaBase, metaPaint)

            val titleTop = top + metaH + 10f
            canvas.save()
            canvas.translate(MARGIN_X, titleTop)
            titleLayout.draw(canvas)
            canvas.restore()

            if (!data.modeLabel.isNullOrBlank()) {
                val modeTop = titleTop + titleLayout.height + 10f
                val modeText = "Mode: ${data.modeLabel}"
                val modePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                    color = FormulaCardPalette.INK_SECONDARY
                    textSize = 22f
                    typeface = fonts.bodyMedium
                }
                val modeBaseline = modeTop - modePaint.ascent()
                canvas.drawText(modeText, MARGIN_X, modeBaseline, modePaint)
            }
        }
    }

    private fun createEquationHeroBlock(data: FormulaShareCardData, fonts: Fonts): MeasuredBlock {
        val innerPadX = 48f
        val innerPadY = 44f
        val exprMaxWidth = (CONTENT_WIDTH - innerPadX * 2f - 16f).toInt()
        val exprText = data.displayExpression.trim()
        val exprSize = when {
            exprText.length > 68 -> 30f
            exprText.length > 44 -> 36f
            exprText.length > 26 -> 44f
            exprText.length > 16 -> 52f
            else -> 60f
        }
        val exprPaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
            color = FormulaCardPalette.INK_PRIMARY
            textSize = exprSize
            typeface = fonts.monoSemiBold
        }
        val exprLayout = buildStaticLayout(exprText, exprPaint, exprMaxWidth, Layout.Alignment.ALIGN_CENTER, 1.24f)
        val boxHeight = max(172f, exprLayout.height + innerPadY * 2f)

        return MeasuredBlock(boxHeight) { canvas, top ->
            val rect = RectF(MARGIN_X, top, WIDTH_PX - MARGIN_X, top + boxHeight)

            // Crisp white paper fill
            val fillPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = FormulaCardPalette.SURFACE
                style = Paint.Style.FILL
            }
            canvas.drawRoundRect(rect, 20f, 20f, fillPaint)

            // Signature CALQ faint dot grid clipped inside equation hero
            canvas.save()
            val clip = Path().apply { addRoundRect(rect, 20f, 20f, Path.Direction.CW) }
            canvas.clipPath(clip)
            val dotPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = FormulaCardPalette.DOT_GRID
                style = Paint.Style.FILL
            }
            val dotSpacing = 32f
            var dx = rect.left + dotSpacing
            while (dx < rect.right - 8f) {
                var dy = rect.top + dotSpacing
                while (dy < rect.bottom - 8f) {
                    canvas.drawCircle(dx, dy, 2.0f, dotPaint)
                    dy += dotSpacing
                }
                dx += dotSpacing
            }

            // Subtle crimson left spine inside the card
            val spinePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = FormulaCardPalette.ACCENT
                style = Paint.Style.FILL
            }
            canvas.drawRect(rect.left, rect.top, rect.left + 11f, rect.bottom, spinePaint)
            canvas.restore()

            // Strong editorial border
            val borderPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = FormulaCardPalette.BORDER_STRONG
                style = Paint.Style.STROKE
                strokeWidth = 2.2f
            }
            canvas.drawRoundRect(rect, 20f, 20f, borderPaint)

            // Draw expression centered vertically inside box
            val textTop = rect.centerY() - exprLayout.height / 2f
            canvas.save()
            canvas.translate(rect.left + innerPadX + 8f, textTop)
            exprLayout.draw(canvas)
            canvas.restore()
        }
    }

    private fun createVariablesBlock(
        heading: String,
        variables: List<ExportVariableItem>,
        fonts: Fonts,
        compact: Boolean
    ): MeasuredBlock {
        val labelPaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
            color = FormulaCardPalette.INK_SECONDARY
            textSize = 19f
            typeface = fonts.bodyBold
            letterSpacing = 0.1f
        }
        val symPaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
            color = FormulaCardPalette.ACCENT
            textSize = if (compact) 21f else 24f
            typeface = fonts.monoSemiBold
        }
        val descPaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
            color = FormulaCardPalette.INK_PRIMARY
            textSize = if (compact) 20f else 23f
            typeface = fonts.bodyRegular
        }

        val cardPadX = 28f
        val cardPadY = if (compact) 16f else 20f
        val maxSymChars = variables.maxOfOrNull { it.symbol.length } ?: 1
        val symColW = when {
            maxSymChars <= 2 -> 72f
            maxSymChars <= 4 -> 108f
            else -> 152f
        }
        val rowPadY = if (compact) 9f else 13f
        val descMaxW = (CONTENT_WIDTH - cardPadX * 2f - symColW - 20f).toInt().coerceAtLeast(180)

        val measuredRows = variables.map { v ->
            val symLayout = buildStaticLayout(v.symbol, symPaint, (symColW - 12f).toInt(), Layout.Alignment.ALIGN_NORMAL, 1.15f)
            val fullDesc = if (!v.unit.isNullOrBlank() && !compact) "${v.description}  (${v.unit})" else v.description
            val descLayout = buildStaticLayout(fullDesc, descPaint, descMaxW, Layout.Alignment.ALIGN_NORMAL, 1.22f)
            val rowH = max(symLayout.height, descLayout.height) + rowPadY * 2f
            Triple(symLayout, descLayout, rowH)
        }

        val headingH = 26f + 12f
        val cardH = cardPadY * 2f + measuredRows.sumOf { it.third.toDouble() }.toFloat()
        val totalH = headingH + cardH

        return MeasuredBlock(totalH) { canvas, top ->
            canvas.drawText(heading, MARGIN_X, top - labelPaint.ascent(), labelPaint)

            val cardTop = top + headingH
            val cardRect = RectF(MARGIN_X, cardTop, WIDTH_PX - MARGIN_X, cardTop + cardH)
            drawCardSurface(canvas, cardRect, FormulaCardPalette.SURFACE, FormulaCardPalette.BORDER_SUBTLE, 18f, 1.6f)

            val dividerPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = FormulaCardPalette.BORDER_SUBTLE
                strokeWidth = 1f
            }
            var ry = cardTop + cardPadY
            measuredRows.forEachIndexed { idx, (symLayout, descLayout, rowH) ->
                val contentH = max(symLayout.height, descLayout.height)
                val symY = ry + rowPadY + (contentH - symLayout.height) / 2f
                val descY = ry + rowPadY + (contentH - descLayout.height) / 2f

                canvas.save()
                canvas.translate(cardRect.left + cardPadX, symY)
                symLayout.draw(canvas)
                canvas.restore()

                canvas.save()
                canvas.translate(cardRect.left + cardPadX + symColW + 20f, descY)
                descLayout.draw(canvas)
                canvas.restore()

                ry += rowH
                if (idx < measuredRows.lastIndex) {
                    canvas.drawLine(
                        cardRect.left + cardPadX,
                        ry,
                        cardRect.right - cardPadX,
                        ry,
                        dividerPaint
                    )
                }
            }
        }
    }

    private fun createExplanationBlock(explanation: String, fonts: Fonts): MeasuredBlock {
        val labelPaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
            color = FormulaCardPalette.INK_SECONDARY
            textSize = 19f
            typeface = fonts.bodyBold
            letterSpacing = 0.1f
        }
        val bodyPaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
            color = FormulaCardPalette.INK_PRIMARY
            textSize = 24f
            typeface = fonts.bodyRegular
        }
        val layout = buildStaticLayout(explanation, bodyPaint, CONTENT_WIDTH.toInt(), Layout.Alignment.ALIGN_NORMAL, 1.32f)
        val headingH = 26f + 10f
        return MeasuredBlock(headingH + layout.height) { canvas, top ->
            canvas.drawText("EXPLANATION", MARGIN_X, top - labelPaint.ascent(), labelPaint)
            canvas.save()
            canvas.translate(MARGIN_X, top + headingH)
            layout.draw(canvas)
            canvas.restore()
        }
    }

    private fun createMetaStripBlock(
        unitsSummary: String?,
        constants: List<String>,
        fonts: Fonts
    ): MeasuredBlock {
        val keyPaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
            color = FormulaCardPalette.INK_SECONDARY
            textSize = 18f
            typeface = fonts.bodyBold
            letterSpacing = 0.08f
        }
        val valPaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
            color = FormulaCardPalette.INK_PRIMARY
            textSize = 21f
            typeface = fonts.monoRegular
        }

        val rows = buildList {
            if (!unitsSummary.isNullOrBlank()) add("TYPICAL UNITS" to unitsSummary)
            if (constants.isNotEmpty()) add("CONSTANTS" to constants.joinToString("   ·   "))
        }

        val padX = 26f
        val padY = 18f
        val valMaxW = (CONTENT_WIDTH - padX * 2f - 220f).toInt().coerceAtLeast(240)
        val measured = rows.map { (k, v) ->
            k to buildStaticLayout(v, valPaint, valMaxW, Layout.Alignment.ALIGN_NORMAL, 1.25f)
        }
        val contentH = measured.sumOf { max(28, it.second.height).toDouble() }.toFloat() +
            (measured.size - 1).coerceAtLeast(0) * 14f
        val cardH = padY * 2f + contentH

        return MeasuredBlock(cardH) { canvas, top ->
            val rect = RectF(MARGIN_X, top, WIDTH_PX - MARGIN_X, top + cardH)
            drawCardSurface(canvas, rect, FormulaCardPalette.SURFACE_MUTED, FormulaCardPalette.BORDER_SUBTLE, 16f, 1.5f)
            var ry = top + padY
            for ((idx, pair) in measured.withIndex()) {
                val (k, vLayout) = pair
                val rowH = max(28, vLayout.height).toFloat()
                canvas.drawText(k, rect.left + padX, ry + (rowH / 2f) - (keyPaint.descent() + keyPaint.ascent()) / 2f, keyPaint)
                canvas.save()
                canvas.translate(rect.left + padX + 220f, ry + (rowH - vLayout.height) / 2f)
                vLayout.draw(canvas)
                canvas.restore()
                ry += rowH
                if (idx < measured.lastIndex) ry += 14f
            }
        }
    }

    private fun createInputsBlock(data: FormulaShareCardData, fonts: Fonts): MeasuredBlock {
        val labelPaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
            color = FormulaCardPalette.INK_SECONDARY
            textSize = 19f
            typeface = fonts.bodyBold
            letterSpacing = 0.1f
        }
        val itemLabelPaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
            color = FormulaCardPalette.INK_SECONDARY
            textSize = 19f
            typeface = fonts.bodyMedium
        }
        val itemValuePaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
            color = FormulaCardPalette.INK_PRIMARY
            textSize = 27f
            typeface = fonts.monoSemiBold
        }

        val colCount = when {
            data.inputs.size == 3 && data.inputs.all { it.formattedWithUnit().length <= 12 } -> 3
            data.inputs.size >= 2 && data.inputs.all { it.formattedWithUnit().length <= 18 } -> 2
            else -> 1
        }
        val colGap = 18f
        val rowGap = 16f
        val tilePadX = 24f
        val tilePadY = 18f
        val colW = (CONTENT_WIDTH - colGap * (colCount - 1)) / colCount
        val valueMaxW = (colW - tilePadX * 2f).toInt().coerceAtLeast(140)

        val tileLayouts = data.inputs.map { inp ->
            val lbl = buildStaticLayout(inp.label, itemLabelPaint, valueMaxW, Layout.Alignment.ALIGN_NORMAL, 1.15f)
            val valText = "${inp.symbol} = ${inp.formattedWithUnit()}"
            val vl = buildStaticLayout(valText, itemValuePaint, valueMaxW, Layout.Alignment.ALIGN_NORMAL, 1.18f)
            Triple(lbl, vl, tilePadY * 2f + lbl.height + 8f + vl.height)
        }

        val rowCount = (tileLayouts.size + colCount - 1) / colCount
        val rowHeights = (0 until rowCount).map { row ->
            val start = row * colCount
            val end = min(start + colCount, tileLayouts.size)
            (start until end).maxOf { tileLayouts[it].third }
        }
        val headingH = 26f + 12f
        val totalGridH = rowHeights.sum() + (rowCount - 1).coerceAtLeast(0) * rowGap

        return MeasuredBlock(headingH + totalGridH) { canvas, top ->
            canvas.drawText("GIVEN INPUTS", MARGIN_X, top - labelPaint.ascent(), labelPaint)
            var ry = top + headingH
            for (row in 0 until rowCount) {
                val rh = rowHeights[row]
                val start = row * colCount
                val end = min(start + colCount, tileLayouts.size)
                for (idx in start until end) {
                    val col = idx - start
                    val left = MARGIN_X + col * (colW + colGap)
                    drawInputTile(canvas, RectF(left, ry, left + colW, ry + rh), tileLayouts[idx], tilePadX, tilePadY)
                }
                ry += rh + rowGap
            }
        }
    }

    private fun drawInputTile(
        canvas: Canvas,
        rect: RectF,
        layouts: Triple<StaticLayout, StaticLayout, Float>,
        padX: Float,
        padY: Float
    ) {
        drawCardSurface(canvas, rect, FormulaCardPalette.SURFACE, FormulaCardPalette.BORDER_SUBTLE, 16f, 1.5f)
        val (lbl, vl, _) = layouts
        canvas.save()
        canvas.translate(rect.left + padX, rect.top + padY)
        lbl.draw(canvas)
        canvas.translate(0f, lbl.height + 8f)
        vl.draw(canvas)
        canvas.restore()
    }

    private fun createStepsBlock(data: FormulaShareCardData, fonts: Fonts): MeasuredBlock {
        val labelPaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
            color = FormulaCardPalette.INK_SECONDARY
            textSize = 19f
            typeface = fonts.bodyBold
            letterSpacing = 0.1f
        }
        val stepLabelPaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
            color = FormulaCardPalette.INK_TERTIARY
            textSize = 19f
            typeface = fonts.bodyBold
        }
        val stepExprPaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
            color = FormulaCardPalette.INK_PRIMARY
            textSize = 25f
            typeface = fonts.monoRegular
        }

        val padX = 28f
        val padY = 20f
        val stepLabelW = 166f
        val exprMaxW = (CONTENT_WIDTH - padX * 2f - stepLabelW - 18f).toInt().coerceAtLeast(200)
        val rowPadY = 10f

        val measured = data.steps.map { step ->
            val lblLayout = buildStaticLayout(step.label, stepLabelPaint, (stepLabelW - 12f).toInt(), Layout.Alignment.ALIGN_NORMAL, 1.15f)
            val exprLayout = buildStaticLayout(step.expression, stepExprPaint, exprMaxW, Layout.Alignment.ALIGN_NORMAL, 1.24f)
            Triple(lblLayout, exprLayout, max(lblLayout.height, exprLayout.height) + rowPadY * 2f)
        }
        val headingH = 26f + 12f
        val cardH = padY * 2f + measured.sumOf { it.third.toDouble() }.toFloat()

        return MeasuredBlock(headingH + cardH) { canvas, top ->
            canvas.drawText("EVALUATION", MARGIN_X, top - labelPaint.ascent(), labelPaint)
            val cardTop = top + headingH
            val cardRect = RectF(MARGIN_X, cardTop, WIDTH_PX - MARGIN_X, cardTop + cardH)
            drawCardSurface(canvas, cardRect, FormulaCardPalette.SURFACE, FormulaCardPalette.BORDER_SUBTLE, 18f, 1.5f)

            val divPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = FormulaCardPalette.BORDER_SUBTLE
                strokeWidth = 1f
            }
            var ry = cardTop + padY
            measured.forEachIndexed { idx, (lblLayout, exprLayout, rh) ->
                val contentH = max(lblLayout.height, exprLayout.height)
                canvas.save()
                canvas.translate(cardRect.left + padX, ry + rowPadY + (contentH - lblLayout.height) / 2f)
                lblLayout.draw(canvas)
                canvas.restore()

                canvas.save()
                canvas.translate(cardRect.left + padX + stepLabelW + 18f, ry + rowPadY + (contentH - exprLayout.height) / 2f)
                exprLayout.draw(canvas)
                canvas.restore()

                ry += rh
                if (idx < measured.lastIndex) {
                    canvas.drawLine(cardRect.left + padX, ry, cardRect.right - padX, ry, divPaint)
                }
            }
        }
    }

    private fun createFinalAnswerBlock(data: FormulaShareCardData, fonts: Fonts): MeasuredBlock {
        val headerBarH = 50f
        val padX = 32f
        val rowPadY = 22f
        val maxValW = (CONTENT_WIDTH - padX * 2f).toInt().coerceAtLeast(240)

        val headerPaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
            color = FormulaCardPalette.ACCENT
            textSize = 19f
            typeface = fonts.bodyBold
            letterSpacing = 0.11f
        }
        val outLabelPaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
            color = FormulaCardPalette.INK_SECONDARY
            textSize = 21f
            typeface = fonts.bodyMedium
        }
        val classPaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
            color = FormulaCardPalette.ACCENT
            textSize = 19f
            typeface = fonts.bodyBold
        }
        val notePaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
            color = FormulaCardPalette.INK_SECONDARY
            textSize = 19f
            typeface = fonts.bodyRegular
        }

        val measuredOutputs = data.outputs.mapIndexed { index, out ->
            val valueStr = out.formattedValue()
            val valueSize = when {
                index == 0 && valueStr.length <= 18 -> 50f
                index == 0 && valueStr.length <= 32 -> 38f
                valueStr.length <= 24 -> 34f
                else -> 27f
            }
            val valPaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
                color = FormulaCardPalette.INK_PRIMARY
                textSize = valueSize
                typeface = fonts.monoSemiBold
            }
            val labelLayout = buildStaticLayout("${out.label} (${out.symbol})", outLabelPaint, maxValW, Layout.Alignment.ALIGN_NORMAL, 1.15f)
            val classLayout = out.classification?.let { buildStaticLayout(it, classPaint, maxValW, Layout.Alignment.ALIGN_NORMAL, 1.15f) }
            val valLayout = buildStaticLayout(valueStr, valPaint, maxValW, Layout.Alignment.ALIGN_NORMAL, 1.18f)
            val noteLayout = out.note?.let { buildStaticLayout(it, notePaint, maxValW, Layout.Alignment.ALIGN_NORMAL, 1.2f) }

            val h = rowPadY * 2f +
                labelLayout.height + 6f +
                (classLayout?.let { it.height + 6f } ?: 0f) +
                valLayout.height +
                (noteLayout?.let { it.height + 8f } ?: 0f)
            MeasuredOutput(labelLayout, classLayout, valLayout, noteLayout, h)
        }

        val cardH = headerBarH + measuredOutputs.sumOf { it.height.toDouble() }.toFloat()

        return MeasuredBlock(cardH) { canvas, top ->
            val cardRect = RectF(MARGIN_X, top, WIDTH_PX - MARGIN_X, top + cardH)

            // Main fill
            val fillPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = FormulaCardPalette.SURFACE
                style = Paint.Style.FILL
            }
            canvas.drawRoundRect(cardRect, 20f, 20f, fillPaint)

            // Clipped soft crimson top band
            canvas.save()
            val clip = Path().apply { addRoundRect(cardRect, 20f, 20f, Path.Direction.CW) }
            canvas.clipPath(clip)
            val bandPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = FormulaCardPalette.ACCENT_SOFT
                style = Paint.Style.FILL
            }
            canvas.drawRect(cardRect.left, cardRect.top, cardRect.right, cardRect.top + headerBarH, bandPaint)
            canvas.restore()

            val headerText = if (data.outputs.size > 1) "FINAL RESULTS" else "FINAL ANSWER"
            val headerBaseline = cardRect.top + (headerBarH / 2f) - (headerPaint.descent() + headerPaint.ascent()) / 2f
            canvas.drawText(headerText, cardRect.left + padX, headerBaseline, headerPaint)

            val divPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = FormulaCardPalette.BORDER_SUBTLE
                strokeWidth = 1.2f
            }
            canvas.drawLine(cardRect.left, cardRect.top + headerBarH, cardRect.right, cardRect.top + headerBarH, divPaint)

            var ry = cardRect.top + headerBarH
            measuredOutputs.forEachIndexed { idx, out ->
                var cy = ry + rowPadY
                canvas.save()
                canvas.translate(cardRect.left + padX, cy)
                out.labelLayout.draw(canvas)
                canvas.restore()
                cy += out.labelLayout.height + 6f

                out.classLayout?.let { cl ->
                    canvas.save()
                    canvas.translate(cardRect.left + padX, cy)
                    cl.draw(canvas)
                    canvas.restore()
                    cy += cl.height + 6f
                }

                canvas.save()
                canvas.translate(cardRect.left + padX, cy)
                out.valLayout.draw(canvas)
                canvas.restore()
                cy += out.valLayout.height

                out.noteLayout?.let { nl ->
                    cy += 8f
                    canvas.save()
                    canvas.translate(cardRect.left + padX, cy)
                    nl.draw(canvas)
                    canvas.restore()
                }

                ry += out.height
                if (idx < measuredOutputs.lastIndex) {
                    canvas.drawLine(cardRect.left + padX, ry, cardRect.right - padX, ry, divPaint)
                }
            }

            // Highlight crimson border framing final answer
            val borderPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = FormulaCardPalette.ACCENT
                style = Paint.Style.STROKE
                strokeWidth = 2.6f
            }
            canvas.drawRoundRect(cardRect, 20f, 20f, borderPaint)
        }
    }

    private data class MeasuredOutput(
        val labelLayout: StaticLayout,
        val classLayout: StaticLayout?,
        val valLayout: StaticLayout,
        val noteLayout: StaticLayout?,
        val height: Float
    )

    private fun createBulletSectionBlock(
        heading: String,
        items: List<String>,
        fonts: Fonts,
        muted: Boolean
    ): MeasuredBlock {
        val labelPaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
            color = FormulaCardPalette.INK_SECONDARY
            textSize = 18f
            typeface = fonts.bodyBold
            letterSpacing = 0.1f
        }
        val textPaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
            color = if (muted) FormulaCardPalette.INK_SECONDARY else FormulaCardPalette.INK_PRIMARY
            textSize = 21f
            typeface = fonts.bodyRegular
        }
        val bulletIndent = 24f
        val layouts = items.map { item ->
            buildStaticLayout(item, textPaint, (CONTENT_WIDTH - bulletIndent).toInt(), Layout.Alignment.ALIGN_NORMAL, 1.24f)
        }
        val headingH = 24f + 10f
        val bodyH = layouts.sumOf { it.height.toDouble() }.toFloat() + (layouts.size - 1).coerceAtLeast(0) * 8f

        return MeasuredBlock(headingH + bodyH) { canvas, top ->
            canvas.drawText(heading, MARGIN_X, top - labelPaint.ascent(), labelPaint)
            val bulletPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = FormulaCardPalette.ACCENT
                style = Paint.Style.FILL
            }
            var ry = top + headingH
            for (layout in layouts) {
                canvas.drawCircle(MARGIN_X + 6f, ry + 14f, 3.5f, bulletPaint)
                canvas.save()
                canvas.translate(MARGIN_X + bulletIndent, ry)
                layout.draw(canvas)
                canvas.restore()
                ry += layout.height + 8f
            }
        }
    }

    private fun drawFooter(
        canvas: Canvas,
        data: FormulaShareCardData,
        fonts: Fonts,
        footerTop: Float
    ) {
        val divPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = FormulaCardPalette.BORDER_SUBTLE
            strokeWidth = 1.4f
        }
        canvas.drawLine(MARGIN_X, footerTop, WIDTH_PX - MARGIN_X, footerTop, divPaint)

        val footerPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = FormulaCardPalette.INK_TERTIARY
            textSize = 19f
            typeface = fonts.bodyMedium
        }
        val rightPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = FormulaCardPalette.INK_TERTIARY
            textSize = 19f
            typeface = fonts.monoRegular
        }
        val baseline = footerTop + 34f
        canvas.drawText("CALQ  ·  Offline Math Reference", MARGIN_X, baseline, footerPaint)

        val rightText = data.categoryName
        val rw = rightPaint.measureText(rightText)
        canvas.drawText(rightText, WIDTH_PX - MARGIN_X - rw, baseline, rightPaint)
    }

    private fun drawCardSurface(
        canvas: Canvas,
        rect: RectF,
        fillArgb: Int,
        borderArgb: Int,
        radius: Float,
        strokeWidth: Float
    ) {
        val fill = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = fillArgb
            style = Paint.Style.FILL
        }
        val border = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = borderArgb
            style = Paint.Style.STROKE
            this.strokeWidth = strokeWidth
        }
        canvas.drawRoundRect(rect, radius, radius, fill)
        canvas.drawRoundRect(rect, radius, radius, border)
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
                return
            }
        } catch (_: Exception) {
            // Fall through to clean vector-style monogram fallback
        }

        val bgPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = FormulaCardPalette.INK_PRIMARY
            style = Paint.Style.FILL
        }
        canvas.drawRoundRect(dstRect, dstRect.width() * 0.22f, dstRect.width() * 0.22f, bgPaint)
        val monoPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = FormulaCardPalette.SURFACE
            textSize = dstRect.width() * 0.44f
            typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD)
            textAlign = Paint.Align.CENTER
        }
        val baseline = dstRect.centerY() - (monoPaint.descent() + monoPaint.ascent()) / 2f
        canvas.drawText("Q", dstRect.centerX(), baseline, monoPaint)
    }

    private fun buildStaticLayout(
        text: String,
        paint: TextPaint,
        widthPx: Int,
        alignment: Layout.Alignment,
        lineSpacingMult: Float
    ): StaticLayout {
        val safeWidth = max(40, widthPx)
        return StaticLayout.Builder.obtain(text, 0, text.length, paint, safeWidth)
            .setAlignment(alignment)
            .setLineSpacing(0f, lineSpacingMult)
            .setIncludePad(false)
            .build()
    }
}
