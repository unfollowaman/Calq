package com.example.formula.search

import java.text.Normalizer
import java.util.Locale

/**
 * Deterministic text, Unicode, mathematical symbol, and unit normalizer for CALQ's
 * offline Formula Library search.
 *
 * Does not attempt full symbolic parsing; focuses on unambiguous equivalent notations
 * such as `pi`/`π`, `sqrt`/`√`, `x²`/`x^2`, `kg/m3`/`kg/m³`, and spacing around operators.
 */
object FormulaQueryNormalizer {

    val STOP_WORDS: Set<String> = setOf(
        "of", "the", "a", "an", "for", "in", "to", "with", "and", "or",
        "by", "from", "is", "on", "at", "as", "into", "that", "this",
        "how", "find", "calculate", "get", "what", "formula", "equation"
    )

    /** High-signal short math/finance/stats tokens that must never be discarded as noise. */
    val SIGNIFICANT_SHORT_TOKENS: Set<String> = setOf(
        "pi", "si", "ci", "sd", "ap", "gp", "hm", "pv", "fv", "ev", "bv",
        "cp", "sp", "mp", "pe", "ke", "sa", "ln", "lg", "cv", "pm", "2d", "3d",
        "m", "s", "g", "n", "j", "w", "v", "a", "r", "f", "c", "p", "h", "d",
        "b", "k", "t", "q", "z", "x", "y", "e", "l", "u"
    )

    private val GREEK_TO_ASCII: List<Pair<String, String>> = listOf(
        "π" to " pi ",
        "θ" to " theta ",
        "α" to " alpha ",
        "β" to " beta ",
        "λ" to " lambda ",
        "μ" to " mu ",
        "σ" to " sigma ",
        "ρ" to " rho ",
        "Δ" to " delta ",
        "δ" to " delta ",
        "Σ" to " sum ",
        "∑" to " sum ",
        "Ω" to " ohm ",
        "ω" to " omega ",
        "∞" to " inf ",
        "∈" to " in ",
        "∫" to " integral "
    )

    private val SUPERSCRIPT_MAP: Map<Char, String> = mapOf(
        '⁰' to "0", '¹' to "1", '²' to "2", '³' to "3", '⁴' to "4",
        '⁵' to "5", '⁶' to "6", '⁷' to "7", '⁸' to "8", '⁹' to "9",
        '⁺' to "+", '⁻' to "-", 'ⁿ' to "n", 'ᵐ' to "m", 'ᵏ' to "k",
        'ˣ' to "x", 'ⁱ' to "i"
    )

    private val SUBSCRIPT_MAP: Map<Char, String> = mapOf(
        '₀' to "0", '₁' to "1", '₂' to "2", '₃' to "3", '₄' to "4",
        '₅' to "5", '₆' to "6", '₇' to "7", '₈' to "8", '₉' to "9",
        'ₙ' to "n", 'ᵢ' to "i", 'ₖ' to "k", 'ₓ' to "x", 'ₐ' to "a", 'ᵇ' to "b"
    )

    private val UNIT_SYNONYMS: Map<String, String> = mapOf(
        "metre" to "meter",
        "metres" to "meter",
        "meters" to "meter",
        "kilometre" to "kilometer",
        "kilometres" to "kilometer",
        "kilometers" to "kilometer",
        "centimetre" to "centimeter",
        "centimetres" to "centimeter",
        "centimeters" to "centimeter",
        "millimetre" to "millimeter",
        "millimetres" to "millimeter",
        "millimeters" to "millimeter",
        "gramme" to "gram",
        "grammes" to "gram",
        "grams" to "gram",
        "kilogramme" to "kilogram",
        "kilogrammes" to "kilogram",
        "kilograms" to "kilogram",
        "litre" to "liter",
        "litres" to "liter",
        "liters" to "liter",
        "joules" to "joule",
        "newtons" to "newton",
        "watts" to "watt",
        "volts" to "volt",
        "amperes" to "ampere",
        "amps" to "ampere",
        "amp" to "ampere",
        "ohms" to "ohm",
        "degrees" to "degree",
        "deg" to "degree",
        "radians" to "radian",
        "rad" to "radian",
        "seconds" to "second",
        "minutes" to "minute",
        "hours" to "hour",
        "years" to "year",
        "miles" to "mile",
        "feet" to "foot",
        "inches" to "inch",
        "yards" to "yard",
        "pounds" to "pound",
        "calories" to "calorie",
        "kph" to "km/h",
        "kmh" to "km/h",
        "kmph" to "km/h",
        "mps" to "m/s"
    )

    /**
     * Normalizes general text for matching while keeping meaningful word and math boundaries.
     */
    fun normalizeText(raw: String): String {
        if (raw.isBlank()) return ""

        var s = raw
            .replace('’', '\'')
            .replace('‘', '\'')
            .replace('ʼ', '\'')
            .replace('–', '-')
            .replace('—', '-')
            .replace('−', '-')
            .replace('×', '*')
            .replace('·', '*')
            .replace('∙', '*')
            .replace('÷', '/')
            .replace('±', ' ')
            .replace('∓', ' ')
            .replace('⇔', ' ')
            .replace('≠', ' ')
            .replace('≤', ' ')
            .replace('≥', ' ')
            .replace("x̄", "x_bar")
            .replace("ȳ", "y_bar")
            .replace("ŷ", "y_hat")
            .replace('°', ' ')
            .replace("√", " sqrt ")
            .replace("∪", " union ")
            .replace("∩", " intersect ")

        // Replace combining overline/accent characters after NFKD decomposition for safe folding.
        s = Normalizer.normalize(s, Normalizer.Form.NFC)

        val sb = StringBuilder(s.length + 16)
        var i = 0
        while (i < s.length) {
            val ch = s[i]
            val sup = SUPERSCRIPT_MAP[ch]
            val sub = SUBSCRIPT_MAP[ch]
            when {
                sup != null -> {
                    sb.append('^').append(sup)
                }
                sub != null -> {
                    sb.append(sub)
                }
                ch == '\u0304' -> Unit // combining macron stripped cleanly
                else -> sb.append(ch)
            }
            i++
        }
        s = sb.toString()

        // Greek symbols -> padded ASCII words so "πr²" becomes " pi r^2"
        for ((sym, replacement) in GREEK_TO_ASCII) {
            if (s.contains(sym)) {
                s = s.replace(sym, replacement)
            }
        }

        s = s.lowercase(Locale.ROOT)

        // Normalize common textual math phrases before tokenization
        s = s
            .replace(Regex("\\bsquare\\s+root\\b"), "sqrt")
            .replace(Regex("\\bsquared\\b"), "2")
            .replace(Regex("\\bsquare\\b"), "2")
            .replace(Regex("\\bcubed\\b"), "3")
            .replace(Regex("\\bcube\\s+root\\b"), "cbrt")
            .replace(Regex("\\bper\\s+cent\\b"), "percent")
            .replace(Regex("\\bkm\\s*/\\s*h\\b"), "km/h")
            .replace(Regex("\\bm\\s*/\\s*s\\s*\\^?\\s*2\\b"), "m/s2")
            .replace(Regex("\\bm\\s*/\\s*s\\b"), "m/s")
            .replace(Regex("\\bkg\\s*/\\s*m\\s*\\^?\\s*3\\b"), "kg/m3")
            .replace(Regex("\\bg\\s*/\\s*cm\\s*\\^?\\s*3\\b"), "g/cm3")
            .replace(Regex("\\bg\\s*/\\s*l\\b"), "g/l")
            .replace(Regex("\\bn\\s*\\*\\s*m\\s*\\^?\\s*2\\s*/\\s*kg\\s*\\^?\\s*2\\b"), "nm2/kg2")
            .replace(Regex("\\b([a-z0-9])\\s*\\^\\s*([0-9a-z]+)"), "$1^$2")
            .replace(Regex("\\s+"), " ")
            .trim()

        return s
    }

    /**
     * Canonical compact expression representation for symbol/formula pattern queries
     * like `πr²`, `pi r squared`, `2πr`, `kg/m3`, `kg/m³`, `x^2`, `x²`, `F=ma`, `sqrt(s*(s-a)`.
     * Strips whitespace and normalizes multiplication, powers, pi, and sqrt while preserving
     * structural operators like `/`, `+`, `-`, `=`, `(`, `)`.
     */
    fun normalizeCompactExpression(raw: String): String {
        if (raw.isBlank()) return ""

        var s = raw
            .replace('×', '*')
            .replace('·', '*')
            .replace('∙', '*')
            .replace('÷', '/')
            .replace('–', '-')
            .replace('—', '-')
            .replace('−', '-')
            .replace('±', '±')
            .replace("°", "deg")
            .replace("√", "sqrt")
            .replace("π", "pi")
            .replace("θ", "theta")
            .replace("α", "alpha")
            .replace("β", "beta")
            .replace("λ", "lambda")
            .replace("μ", "mu")
            .replace("σ", "sigma")
            .replace("ρ", "rho")
            .replace("Δ", "delta")
            .replace("δ", "delta")
            .replace("Σ", "sum")
            .replace("∑", "sum")
            .replace("Ω", "ohm")
            .replace("∫", "int")
            .replace("x̄", "xbar")
            .replace("ȳ", "ybar")
            .replace("ŷ", "yhat")

        val sb = StringBuilder(s.length + 8)
        for (ch in s) {
            val sup = SUPERSCRIPT_MAP[ch]
            val sub = SUBSCRIPT_MAP[ch]
            when {
                sup != null -> sb.append(sup)
                sub != null -> sb.append(sub)
                ch == '\u0304' -> Unit
                ch == '^' -> Unit // unify x^2 and x² and x2 inside compact expression comparisons
                ch == '*' -> Unit // unify 2*pi*r and 2pir and pi*r^2 and pir2
                ch.isWhitespace() -> Unit
                else -> sb.append(ch.lowercaseChar())
            }
        }
        return sb.toString()
            .replace("squared", "2")
            .replace("square", "2")
            .replace("cubed", "3")
    }

    /**
     * Checks whether a query appears to contain explicit mathematical notation or compound units.
     */
    fun looksLikeMathOrUnitQuery(raw: String): Boolean {
        val trimmed = raw.trim()
        if (trimmed.isEmpty()) return false
        return trimmed.any {
            it in "πθΔσμλρΣΩ∫√²³⁴ⁿᵐ⁺⁻=^*/÷×·()+-"
        } || Regex("\\b[a-z]+/[a-z0-9]+\\b", RegexOption.IGNORE_CASE).containsMatchIn(trimmed)
    }

    /**
     * Tokenizes normalized text into clean alphanumeric/slash tokens (keeping compound units like
     * `m/s`, `km/h`, `kg/m3`, and collapsing apostrophes in possessives like `newton's` -> `newton`).
     */
    fun tokenize(raw: String, removeStopWords: Boolean = false): List<String> {
        val normalized = normalizeText(raw)
        if (normalized.isEmpty()) return emptyList()

        val cleaned = normalized
            .replace(Regex("'s\\b"), "")
            .replace("'", "")
            .replace(Regex("[^a-z0-9/^+\\-_\\s]"), " ")
            // Keep `/` inside compound units (m/s, km/h, kg/m3, g/cm3) but split standalone operators
            .replace(Regex("\\s+/\\s+"), " ")
            .replace(Regex("[+\\^]"), " ")
            .replace(Regex("[-_]"), " ")
            .trim()

        if (cleaned.isEmpty()) return emptyList()

        val tokens = cleaned.split(Regex("\\s+"))
            .map { it.trim('/') }
            .filter { it.isNotEmpty() }
            .map { canonicalizeUnitToken(it) }

        return if (removeStopWords) {
            val filtered = tokens.filter { it !in STOP_WORDS }
            // Never discard everything if user typed only stop words
            filtered.ifEmpty { tokens }
        } else {
            tokens
        }
    }

    fun canonicalizeUnitToken(token: String): String = UNIT_SYNONYMS[token] ?: token

    /**
     * Extracts individual searchable words plus compact unit variants from a unit description string.
     */
    fun extractUnitForms(raw: String): Pair<Set<String>, Set<String>> {
        val tokens = LinkedHashSet<String>()
        val compact = LinkedHashSet<String>()
        val normalized = normalizeText(raw)
        if (normalized.isEmpty()) return tokens to compact

        for (t in tokenize(normalized, removeStopWords = false)) {
            if (t.isNotEmpty()) {
                tokens.add(t)
                compact.add(normalizeCompactExpression(t))
                // Also add split pieces of compound units so "kg" or "m3" inside "kg/m3" can match
                if ('/' in t) {
                    t.split('/').filter { it.isNotEmpty() }.forEach { part ->
                        tokens.add(canonicalizeUnitToken(part))
                    }
                }
            }
        }
        val compactFull = normalizeCompactExpression(raw)
        if (compactFull.isNotEmpty() && compactFull.length <= 16) {
            compact.add(compactFull)
        }
        return tokens to compact
    }

    /**
     * Extracts lightweight clean plain-text words for spelling correction vocabulary.
     */
    fun extractCleanWords(raw: String): List<String> {
        return raw
            .replace('’', '\'')
            .replace(Regex("'s\\b"), "")
            .replace("'", "")
            .lowercase(Locale.ROOT)
            .split(Regex("[^a-z0-9]+"))
            .filter { it.length >= 3 && it !in STOP_WORDS }
    }
}
