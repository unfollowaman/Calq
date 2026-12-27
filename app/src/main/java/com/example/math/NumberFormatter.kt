package com.example.math

import java.text.DecimalFormat
import java.text.DecimalFormatSymbols
import java.util.Locale
import kotlin.math.abs

enum class NumberFormatStyle(val label: String, val description: String) {
    STANDARD("Standard", "Clean decimal without grouping (e.g. 12345.67)"),
    THOUSANDS_SEPARATORS("Thousands Separators", "Grouped digits for readability (e.g. 12,345.67)"),
    SCIENTIFIC("Scientific Notation", "Normalized exponential format (e.g. 1.234567E4)")
}

/**
 * Presentation-only numeric formatter.
 * Never feed formatted output strings back into MathEngine as internal calculation state.
 */
object NumberFormatter {

    private val usSymbols = DecimalFormatSymbols(Locale.US)

    private val scientificFormat = object : ThreadLocal<DecimalFormat>() {
        override fun initialValue(): DecimalFormat = DecimalFormat("0.######E0", usSymbols)
    }

    private val groupedFormat = object : ThreadLocal<DecimalFormat>() {
        override fun initialValue(): DecimalFormat = DecimalFormat("#,##0.##########", usSymbols).apply {
            isGroupingUsed = true
        }
    }

    private val PARTIAL_TYPING_REGEX = Regex("""^(-?)(\d+)(\.\d*)?$""")

    fun formatDouble(value: Double, style: NumberFormatStyle): String {
        if (value.isNaN()) return "Error"
        if (value.isInfinite()) return if (value > 0) "∞" else "-∞"

        val cleaned = MathEngine.cleanupDouble(value)
        if (cleaned == 0.0) return "0"
        val absVal = abs(cleaned)

        return when (style) {
            NumberFormatStyle.STANDARD -> MathEngine.formatDisplayNumber(cleaned)

            NumberFormatStyle.THOUSANDS_SEPARATORS -> {
                if (absVal >= 1e12 || (absVal < 1e-5 && absVal > 0)) {
                    scientificFormat.get()!!.format(cleaned)
                } else {
                    groupedFormat.get()!!.format(cleaned)
                }
            }

            NumberFormatStyle.SCIENTIFIC -> {
                scientificFormat.get()!!.format(cleaned)
            }
        }
    }

    /**
     * Formats a raw display string (such as a final result or live preview) according to [style].
     * While a user is actively typing an incomplete decimal like "123." or "-0.0", preserves exact input
     * characters when formatting in STANDARD/THOUSANDS_SEPARATORS, only formatting finalized or pure numbers.
     */
    fun formatRawString(
        rawValue: String,
        style: NumberFormatStyle,
        isTypingInProgress: Boolean = false
    ): String {
        if (rawValue.isEmpty() || rawValue == "Error" || rawValue == "∞" || rawValue == "-∞") {
            return rawValue
        }

        // Preserve partial user input while actively typing (e.g., "12.", "0.00", "sin(", "π")
        if (isTypingInProgress) {
            if (style != NumberFormatStyle.THOUSANDS_SEPARATORS) return rawValue
            return formatPartialTypingWithCommas(rawValue)
        }

        val parsed = rawValue.toDoubleOrNull() ?: return rawValue
        return formatDouble(parsed, style)
    }

    private fun formatPartialTypingWithCommas(raw: String): String {
        // Only apply thousands commas if raw is purely an optional minus + digits + optional decimal part
        val match = PARTIAL_TYPING_REGEX.matchEntire(raw) ?: return raw
        val sign = match.groupValues[1]
        val intPart = match.groupValues[2]
        val fracPart = match.groupValues[3]
        if (intPart.length <= 3) return raw

        val groupedInt = buildString {
            val rem = intPart.length % 3
            for (i in intPart.indices) {
                if (i > 0 && (i - rem) % 3 == 0) append(',')
                append(intPart[i])
            }
        }
        return "$sign$groupedInt$fracPart"
    }
}
