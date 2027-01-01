package com.example.ui.components

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.LocalTextStyle
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.TextLayoutResult
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.style.BaselineShift
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.em
import com.example.math.FormattedMathSequence
import com.example.math.MathNotationFormatter
import com.example.math.MathSpanKind

data class TypesetMathDisplay(
    val sequence: FormattedMathSequence,
    val annotatedText: AnnotatedString
) {
    fun toVisualOffset(rawCursor: Int): Int = sequence.toVisualOffset(rawCursor)
    fun toRawOffset(visualCursor: Int): Int = sequence.toRawOffset(visualCursor)
}

fun buildInteractiveTypesetMath(
    rawExpression: String,
    caretHintColor: Color,
    operatorTint: Color? = null
): TypesetMathDisplay {
    val seq = MathNotationFormatter.formatInteractive(rawExpression)
    val annotated = buildAnnotatedString {
        append(seq.displayText)
        for (span in seq.spans) {
            when (span.kind) {
                MathSpanKind.SUPERSCRIPT -> addStyle(
                    SpanStyle(
                        baselineShift = BaselineShift.Superscript,
                        fontSize = 0.68.em
                    ),
                    start = span.start,
                    end = span.endExclusive
                )
                MathSpanKind.SUBSCRIPT -> addStyle(
                    SpanStyle(
                        baselineShift = BaselineShift.Subscript,
                        fontSize = 0.72.em
                    ),
                    start = span.start,
                    end = span.endExclusive
                )
                MathSpanKind.PENDING_EXPONENT -> addStyle(
                    SpanStyle(
                        baselineShift = BaselineShift.Superscript,
                        fontSize = 0.72.em,
                        color = caretHintColor
                    ),
                    start = span.start,
                    end = span.endExclusive
                )
                MathSpanKind.OPERATOR_SYMBOL -> if (operatorTint != null) {
                    addStyle(
                        SpanStyle(color = operatorTint),
                        start = span.start,
                        end = span.endExclusive
                    )
                }
            }
        }
    }
    return TypesetMathDisplay(sequence = seq, annotatedText = annotated)
}

fun buildStaticTypesetMath(
    rawExpression: String,
    enableSubscripts: Boolean = true,
    operatorTint: Color? = null
): AnnotatedString {
    val seq = MathNotationFormatter.formatStatic(rawExpression, enableSubscripts = enableSubscripts)
    return buildAnnotatedString {
        append(seq.displayText)
        for (span in seq.spans) {
            when (span.kind) {
                MathSpanKind.SUPERSCRIPT -> addStyle(
                    SpanStyle(
                        baselineShift = BaselineShift.Superscript,
                        fontSize = 0.68.em
                    ),
                    start = span.start,
                    end = span.endExclusive
                )
                MathSpanKind.SUBSCRIPT -> addStyle(
                    SpanStyle(
                        baselineShift = BaselineShift.Subscript,
                        fontSize = 0.72.em
                    ),
                    start = span.start,
                    end = span.endExclusive
                )
                MathSpanKind.PENDING_EXPONENT -> Unit
                MathSpanKind.OPERATOR_SYMBOL -> if (operatorTint != null) {
                    addStyle(
                        SpanStyle(color = operatorTint),
                        start = span.start,
                        end = span.endExclusive
                    )
                }
            }
        }
    }
}

@Composable
fun TypesetMathText(
    expression: String,
    modifier: Modifier = Modifier,
    color: Color = Color.Unspecified,
    style: TextStyle = LocalTextStyle.current,
    enableSubscripts: Boolean = true,
    operatorTint: Color? = null,
    textAlign: TextAlign? = null,
    softWrap: Boolean = true,
    maxLines: Int = Int.MAX_VALUE,
    overflow: TextOverflow = TextOverflow.Clip,
    onTextLayout: ((TextLayoutResult) -> Unit)? = null
) {
    val annotated = remember(expression, enableSubscripts, operatorTint) {
        buildStaticTypesetMath(
            rawExpression = expression,
            enableSubscripts = enableSubscripts,
            operatorTint = operatorTint
        )
    }
    Text(
        text = annotated,
        color = color,
        style = style,
        textAlign = textAlign,
        softWrap = softWrap,
        maxLines = maxLines,
        overflow = overflow,
        onTextLayout = onTextLayout ?: {},
        modifier = modifier
    )
}

/**
 * Frames a matrix grid inside crisp architectural mathematical square brackets `[  ]`.
 */
@Composable
fun MatrixBracketContainer(
    bracketColor: Color,
    modifier: Modifier = Modifier,
    strokeWidth: Dp = 2.dp,
    serifLength: Dp = 8.dp,
    content: @Composable BoxScope.() -> Unit
) {
    Box(
        modifier = modifier
            .drawBehind {
                val strokePx = strokeWidth.toPx()
                val serifPx = serifLength.toPx()
                val halfStroke = strokePx / 2f
                val leftX = halfStroke + 1.dp.toPx()
                val rightX = size.width - halfStroke - 1.dp.toPx()
                val topY = halfStroke + 1.dp.toPx()
                val bottomY = size.height - halfStroke - 1.dp.toPx()

                if (rightX > leftX && bottomY > topY) {
                    // Left bracket [
                    drawLine(bracketColor, Offset(leftX, topY), Offset(leftX, bottomY), strokePx, StrokeCap.Square)
                    drawLine(bracketColor, Offset(leftX, topY), Offset(leftX + serifPx, topY), strokePx, StrokeCap.Square)
                    drawLine(bracketColor, Offset(leftX, bottomY), Offset(leftX + serifPx, bottomY), strokePx, StrokeCap.Square)

                    // Right bracket ]
                    drawLine(bracketColor, Offset(rightX, topY), Offset(rightX, bottomY), strokePx, StrokeCap.Square)
                    drawLine(bracketColor, Offset(rightX - serifPx, topY), Offset(rightX, topY), strokePx, StrokeCap.Square)
                    drawLine(bracketColor, Offset(rightX - serifPx, bottomY), Offset(rightX, bottomY), strokePx, StrokeCap.Square)
                }
            }
            .padding(horizontal = 10.dp, vertical = 4.dp),
        content = content
    )
}
