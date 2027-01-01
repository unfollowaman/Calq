package com.example.math

enum class MathSpanKind {
    SUPERSCRIPT,
    SUBSCRIPT,
    OPERATOR_SYMBOL,
    PENDING_EXPONENT
}

data class MathSpanRange(
    val start: Int,
    val endExclusive: Int,
    val kind: MathSpanKind
)

data class FormattedMathSequence(
    val displayText: String,
    val spans: List<MathSpanRange>,
    val rawToVisual: IntArray,
    val visualToRaw: IntArray
) {
    fun toVisualOffset(rawOffset: Int): Int {
        if (rawToVisual.isEmpty()) return 0
        return rawToVisual[rawOffset.coerceIn(0, rawToVisual.lastIndex)]
    }

    fun toRawOffset(visualOffset: Int): Int {
        if (visualToRaw.isEmpty()) return 0
        return visualToRaw[visualOffset.coerceIn(0, visualToRaw.lastIndex)]
    }

    override fun equals(other: Any?): Boolean {
        if (this === other) return true
        if (other !is FormattedMathSequence) return false
        return displayText == other.displayText &&
            spans == other.spans &&
            rawToVisual.contentEquals(other.rawToVisual) &&
            visualToRaw.contentEquals(other.visualToRaw)
    }

    override fun hashCode(): Int {
        var result = displayText.hashCode()
        result = 31 * result + spans.hashCode()
        result = 31 * result + rawToVisual.contentHashCode()
        result = 31 * result + visualToRaw.contentHashCode()
        return result
    }
}

/**
 * Pure Kotlin mathematical notation formatter supporting:
 * - Interactive expression formatting with exact bidirectional cursor offset mapping
 * - Static textbook formatting for formulas, worked examples, graphs, history, and saved entries
 */
object MathNotationFormatter {

    fun formatInteractive(raw: String): FormattedMathSequence {
        return formatInternal(
            raw = raw,
            stripOuterExponentParens = false,
            enableSubscripts = false,
            beautifyFunctions = false
        )
    }

    fun formatStatic(
        raw: String,
        enableSubscripts: Boolean = true
    ): FormattedMathSequence {
        return formatInternal(
            raw = raw,
            stripOuterExponentParens = true,
            enableSubscripts = enableSubscripts,
            beautifyFunctions = true
        )
    }

    private fun formatInternal(
        raw: String,
        stripOuterExponentParens: Boolean,
        enableSubscripts: Boolean,
        beautifyFunctions: Boolean
    ): FormattedMathSequence {
        if (raw.isEmpty()) {
            return FormattedMathSequence(
                displayText = "",
                spans = emptyList(),
                rawToVisual = intArrayOf(0),
                visualToRaw = intArrayOf(0)
            )
        }

        val out = StringBuilder(raw.length)
        val spans = ArrayList<MathSpanRange>()
        val rawToVisual = IntArray(raw.length + 1)
        val visualToRawList = ArrayList<Int>(raw.length + 1)

        fun emitChar(ch: Char, rawIndex: Int) {
            rawToVisual[rawIndex] = out.length
            visualToRawList.add(rawIndex)
            out.append(ch)
        }

        fun emitLiteral(str: String, rawStart: Int, rawLen: Int) {
            for (k in 0 until rawLen) {
                rawToVisual[rawStart + k] = out.length
            }
            for (c in str) {
                visualToRawList.add(rawStart)
                out.append(c)
            }
        }

        fun mapHidden(rawIndex: Int) {
            rawToVisual[rawIndex] = out.length
        }

        var i = 0
        while (i < raw.length) {
            val ch = raw[i]

            if (beautifyFunctions && raw.startsWith("sqrt(", startIndex = i)) {
                val validBoundary = i == 0 || !raw[i - 1].isLetterOrDigit()
                if (validBoundary) {
                    emitLiteral("√(", rawStart = i, rawLen = 5)
                    i += 5
                    continue
                }
            }

            if (beautifyFunctions && raw.startsWith("cbrt(", startIndex = i)) {
                val validBoundary = i == 0 || !raw[i - 1].isLetterOrDigit()
                if (validBoundary) {
                    emitLiteral("∛(", rawStart = i, rawLen = 5)
                    i += 5
                    continue
                }
            }

            if (ch == '^') {
                val expRange = findExponentRange(raw, i + 1)
                if (expRange == null) {
                    val vStart = out.length
                    emitChar('^', i)
                    spans.add(MathSpanRange(vStart, out.length, MathSpanKind.PENDING_EXPONENT))
                    i++
                    continue
                }

                // Hide '^'
                mapHidden(i)
                val (expStart, expEnd, hasBalancedParens) = expRange
                val vStart = out.length

                if (stripOuterExponentParens && hasBalancedParens && expEnd - expStart >= 2) {
                    mapHidden(expStart)
                    var inner = expStart + 1
                    while (inner < expEnd - 1) {
                        val c = raw[inner]
                        if (beautifyFunctions && raw.startsWith("sqrt(", startIndex = inner)) {
                            emitLiteral("√(", inner, 5)
                            inner += 5
                            continue
                        }
                        emitChar(if (c == '*') '×' else c, inner)
                        inner++
                    }
                    mapHidden(expEnd - 1)
                } else {
                    var k = expStart
                    while (k < expEnd) {
                        val c = raw[k]
                        if (beautifyFunctions && raw.startsWith("sqrt(", startIndex = k)) {
                            emitLiteral("√(", k, 5)
                            k += 5
                            continue
                        }
                        emitChar(if (c == '*') '×' else c, k)
                        k++
                    }
                }

                if (out.length > vStart) {
                    spans.add(MathSpanRange(vStart, out.length, MathSpanKind.SUPERSCRIPT))
                }
                i = expEnd
                continue
            }

            if (enableSubscripts && ch == '_') {
                val subRange = findSubscriptRange(raw, i + 1)
                if (subRange != null) {
                    mapHidden(i)
                    val (subStart, subEnd, hasBraces) = subRange
                    val vStart = out.length
                    if (hasBraces && subEnd - subStart >= 2) {
                        mapHidden(subStart)
                        for (k in (subStart + 1) until (subEnd - 1)) {
                            emitChar(raw[k], k)
                        }
                        mapHidden(subEnd - 1)
                    } else {
                        for (k in subStart until subEnd) {
                            emitChar(raw[k], k)
                        }
                    }
                    if (out.length > vStart) {
                        spans.add(MathSpanRange(vStart, out.length, MathSpanKind.SUBSCRIPT))
                    }
                    i = subEnd
                    continue
                }
            }

            val displayChar = when (ch) {
                '*' -> '×'
                else -> ch
            }
            val vStart = out.length
            emitChar(displayChar, i)
            if (displayChar == '+' || displayChar == '×' || displayChar == '÷') {
                spans.add(MathSpanRange(vStart, out.length, MathSpanKind.OPERATOR_SYMBOL))
            }
            i++
        }

        rawToVisual[raw.length] = out.length
        visualToRawList.add(raw.length)

        return FormattedMathSequence(
            displayText = out.toString(),
            spans = spans,
            rawToVisual = rawToVisual,
            visualToRaw = visualToRawList.toIntArray()
        )
    }

    private data class TokenBounds(
        val start: Int,
        val endExclusive: Int,
        val hasGroupingDelimiters: Boolean
    )

    private fun findExponentRange(raw: String, startIndex: Int): TokenBounds? {
        if (startIndex >= raw.length) return null
        val first = raw[startIndex]
        if (first == '(') {
            var depth = 0
            for (idx in startIndex until raw.length) {
                when (raw[idx]) {
                    '(' -> depth++
                    ')' -> {
                        depth--
                        if (depth == 0) {
                            return TokenBounds(startIndex, idx + 1, hasGroupingDelimiters = true)
                        }
                    }
                }
            }
            return TokenBounds(startIndex, raw.length, hasGroupingDelimiters = false)
        }

        var idx = startIndex
        if (first == '-' || first == '+' || first == '−') {
            if (idx + 1 >= raw.length) {
                return TokenBounds(startIndex, idx + 1, hasGroupingDelimiters = false)
            }
            idx++
        }
        val bodyStart = idx
        while (idx < raw.length) {
            val c = raw[idx]
            if (c.isLetterOrDigit() || c == '.' || c == 'π') {
                idx++
            } else {
                break
            }
        }
        return if (idx > bodyStart) {
            TokenBounds(startIndex, idx, hasGroupingDelimiters = false)
        } else {
            null
        }
    }

    private fun findSubscriptRange(raw: String, startIndex: Int): TokenBounds? {
        if (startIndex >= raw.length) return null
        if (raw[startIndex] == '{') {
            val closeIdx = raw.indexOf('}', startIndex + 1)
            if (closeIdx > startIndex + 1) {
                return TokenBounds(startIndex, closeIdx + 1, hasGroupingDelimiters = true)
            }
        }
        var idx = startIndex
        while (idx < raw.length && (raw[idx].isLetterOrDigit() || raw[idx] == 'ᵢ' || raw[idx] == 'ₙ')) {
            idx++
        }
        return if (idx > startIndex) {
            TokenBounds(startIndex, idx, hasGroupingDelimiters = false)
        } else {
            null
        }
    }
}
