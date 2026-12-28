package com.example.math

import java.math.BigDecimal
import java.math.MathContext
import java.math.RoundingMode
import java.text.DecimalFormat
import java.text.DecimalFormatSymbols
import java.util.ArrayDeque
import java.util.Locale
import kotlin.math.*

enum class AngleUnit {
    DEG, RAD
}

sealed class MathToken {
    data class NumberToken(val value: Double, val rawText: String? = null) : MathToken()
    data class OperatorToken(val symbol: String, val precedence: Int, val isRightAssociative: Boolean = false) : MathToken()
    object UnaryNeg : MathToken()
    data class FunctionToken(val name: String) : MathToken()
    object OpenParen : MathToken()
    object CloseParen : MathToken()
    object Percent : MathToken()
}

data class EvaluationResult(
    val value: Double,
    val formatted: String,
    val isError: Boolean = false,
    val errorMessage: String? = null
)

@androidx.compose.runtime.Immutable
sealed class SaveValidationResult {
    data class Valid(val expression: String, val canonicalResult: String) : SaveValidationResult()
    data class Invalid(val reason: String) : SaveValidationResult()
}

object MathEngine {

    private const val UNARY_NEG_PRECEDENCE = 3
    private const val MAX_EVAL_CACHE_SIZE = 64
    private const val MAX_CACHED_EXPR_LENGTH = 256

    private val OP_PLUS = MathToken.OperatorToken("+", precedence = 1)
    private val OP_MINUS = MathToken.OperatorToken("-", precedence = 1)
    private val OP_MULT = MathToken.OperatorToken("×", precedence = 2)
    private val OP_DIV = MathToken.OperatorToken("÷", precedence = 2)
    private val OP_POW = MathToken.OperatorToken("^", precedence = 4, isRightAssociative = true)
    private val FN_FACT = MathToken.FunctionToken("fact")
    private val FN_SQRT = MathToken.FunctionToken("sqrt")

    private val OPERATORS = mapOf(
        "+" to OP_PLUS,
        "-" to OP_MINUS,
        "×" to OP_MULT,
        "*" to OP_MULT,
        "÷" to OP_DIV,
        "/" to OP_DIV,
        "^" to OP_POW
    )

    private data class EvalCacheKey(val expression: String, val angleUnit: AngleUnit)

    private val evalCache = object : LinkedHashMap<EvalCacheKey, EvaluationResult>(
        MAX_EVAL_CACHE_SIZE,
        0.75f,
        true
    ) {
        override fun removeEldestEntry(eldest: MutableMap.MutableEntry<EvalCacheKey, EvaluationResult>?): Boolean {
            return size > MAX_EVAL_CACHE_SIZE
        }
    }

    private val usDecimalSymbols = DecimalFormatSymbols(Locale.US)

    private val sciDisplayFormat = object : ThreadLocal<DecimalFormat>() {
        override fun initialValue(): DecimalFormat = DecimalFormat("0.######E0", usDecimalSymbols)
    }

    private val standardDisplayFormat = object : ThreadLocal<DecimalFormat>() {
        override fun initialValue(): DecimalFormat = DecimalFormat("#,##0.##########", usDecimalSymbols).apply {
            isGroupingUsed = false
        }
    }

    private val FUNCTIONS = setOf(
        "sin", "cos", "tan",
        "asin", "acos", "atan",
        "ln", "log", "log10",
        "√", "sqrt", "cbrt",
        "abs", "fact"
    )

    private fun sanitizeExpression(raw: String): String {
        var needsSanitize = false
        for (i in raw.indices) {
            val ch = raw[i]
            if (ch == ' ' || ch == '×' || ch == '÷' || ch == '−' || ch == '·') {
                needsSanitize = true
                break
            }
        }
        if (!needsSanitize) return raw
        val sb = StringBuilder(raw.length)
        for (i in raw.indices) {
            when (val ch = raw[i]) {
                ' ' -> Unit
                '×', '·' -> sb.append('*')
                '÷' -> sb.append('/')
                '−' -> sb.append('-')
                else -> sb.append(ch)
            }
        }
        return sb.toString()
    }

    /**
     * Auto-balances unclosed parentheses by counting opening and closing parens.
     */
    fun balanceParentheses(expression: String): String {
        var openCount = 0
        var closeCount = 0
        for (ch in expression) {
            if (ch == '(') openCount++
            else if (ch == ')') closeCount++
        }
        val diff = openCount - closeCount
        return if (diff > 0) {
            expression + ")".repeat(diff)
        } else {
            expression
        }
    }

    /**
     * Tokenizes the raw mathematical string into structured tokens.
     * Supports Unicode π and ASCII pi (case-insensitive), Euler's constant e,
     * distinct unary negation, and implicit multiplication.
     */
    fun tokenize(rawExpression: String): List<MathToken> {
        val sanitized = sanitizeExpression(rawExpression)

        val tokens = ArrayList<MathToken>(sanitized.length.coerceAtLeast(4))
        var i = 0
        val len = sanitized.length

        var lastToken: MathToken? = null

        fun shouldInsertImplicitMult(nextIsGroupOrFuncOrNumber: Boolean): Boolean {
            return when (val prev = lastToken) {
                is MathToken.NumberToken,
                is MathToken.Percent,
                MathToken.CloseParen -> nextIsGroupOrFuncOrNumber
                is MathToken.FunctionToken -> prev.name == "fact" && nextIsGroupOrFuncOrNumber
                else -> false
            }
        }

        while (i < len) {
            val c = sanitized[i]

            when {
                c == 'π' -> {
                    if (shouldInsertImplicitMult(true)) {
                        tokens.add(OP_MULT)
                    }
                    val tok = MathToken.NumberToken(Math.PI, "π")
                    tokens.add(tok)
                    lastToken = tok
                    i++
                }

                c.isDigit() || (c == '.' && i + 1 < len && sanitized[i + 1].isDigit()) -> {
                    if (shouldInsertImplicitMult(true)) {
                        tokens.add(OP_MULT)
                    }
                    val start = i
                    var hasDot = (c == '.')
                    i++
                    while (i < len) {
                        val ch = sanitized[i]
                        if (ch.isDigit()) {
                            i++
                        } else if (ch == '.' && !hasDot) {
                            hasDot = true
                            i++
                        } else if ((ch == 'e' || ch == 'E') && i + 1 < len && (sanitized[i + 1].isDigit() || sanitized[i + 1] == '+' || sanitized[i + 1] == '-')) {
                            // Scientific notation literal (e.g. 1.2e-5, 1E+4)
                            val expStart = i
                            i++
                            if (i < len && (sanitized[i] == '+' || sanitized[i] == '-')) i++
                            val digitsStart = i
                            while (i < len && sanitized[i].isDigit()) i++
                            if (i == digitsStart) {
                                // Not a valid scientific exponent (e.g. "2e+1" where + has no exponent or "2e-sin") -> rewind
                                i = expStart
                            }
                            break
                        } else {
                            break
                        }
                    }
                    val numStr = sanitized.substring(start, i)
                    val numVal = numStr.toDoubleOrNull()
                        ?: throw IllegalArgumentException("Invalid number: $numStr")
                    val tok = MathToken.NumberToken(numVal, numStr)
                    tokens.add(tok)
                    lastToken = tok
                }

                c == '(' -> {
                    if (shouldInsertImplicitMult(true)) {
                        tokens.add(OP_MULT)
                    }
                    tokens.add(MathToken.OpenParen)
                    lastToken = MathToken.OpenParen
                    i++
                }

                c == ')' -> {
                    tokens.add(MathToken.CloseParen)
                    lastToken = MathToken.CloseParen
                    i++
                }

                c == '%' -> {
                    tokens.add(MathToken.Percent)
                    lastToken = MathToken.Percent
                    i++
                }

                c == '!' -> {
                    tokens.add(FN_FACT)
                    lastToken = FN_FACT
                    i++
                }

                c == '+' || c == '-' || c == '*' || c == '/' || c == '^' -> {
                    val prev = lastToken
                    val isUnary = (prev == null ||
                        prev is MathToken.OperatorToken ||
                        prev is MathToken.UnaryNeg ||
                        prev == MathToken.OpenParen ||
                        (prev is MathToken.FunctionToken && prev.name != "fact"))

                    if (isUnary) {
                        when (c) {
                            '-' -> {
                                tokens.add(MathToken.UnaryNeg)
                                lastToken = MathToken.UnaryNeg
                            }
                            '+' -> {
                                // Unary plus is a no-op
                            }
                            else -> throw IllegalArgumentException("Unexpected operator: $c")
                        }
                        i++
                    } else {
                        val opToken = when (c) {
                            '+' -> OP_PLUS
                            '-' -> OP_MINUS
                            '*' -> OP_MULT
                            '/' -> OP_DIV
                            '^' -> OP_POW
                            else -> OPERATORS[c.toString()] ?: MathToken.OperatorToken(c.toString(), 1)
                        }
                        tokens.add(opToken)
                        lastToken = opToken
                        i++
                    }
                }

                c == '√' -> {
                    if (shouldInsertImplicitMult(true)) {
                        tokens.add(OP_MULT)
                    }
                    tokens.add(FN_SQRT)
                    lastToken = FN_SQRT
                    i++
                }

                c.isLetter() -> {
                    val start = i
                    while (i < len && sanitized[i].isLetter()) {
                        i++
                    }
                    val rawWord = sanitized.substring(start, i)
                    val lower = rawWord.lowercase(Locale.US)

                    when (lower) {
                        "pi" -> {
                            if (shouldInsertImplicitMult(true)) {
                                tokens.add(OP_MULT)
                            }
                            val tok = MathToken.NumberToken(Math.PI, rawWord)
                            tokens.add(tok)
                            lastToken = tok
                        }
                        "e" -> {
                            if (shouldInsertImplicitMult(true)) {
                                tokens.add(OP_MULT)
                            }
                            val tok = MathToken.NumberToken(Math.E, rawWord)
                            tokens.add(tok)
                            lastToken = tok
                        }
                        else -> {
                            if (shouldInsertImplicitMult(true)) {
                                tokens.add(OP_MULT)
                            }
                            val mappedName = when (lower) {
                                "sqrt" -> "sqrt"
                                "cbrt" -> "cbrt"
                                "abs" -> "abs"
                                "log10" -> "log"
                                else -> lower
                            }
                            if (mappedName !in FUNCTIONS) {
                                throw IllegalArgumentException("Unknown identifier: $rawWord")
                            }
                            val fnToken = MathToken.FunctionToken(mappedName)
                            tokens.add(fnToken)
                            lastToken = fnToken
                        }
                    }
                }

                else -> {
                    throw IllegalArgumentException("Unexpected character: '$c'")
                }
            }
        }

        return tokens
    }

    /**
     * Resolves commercial percentages in token streams:
     * e.g., A + B% => A + (A * (B / 100))
     *       A - B% => A - (A * (B / 100))
     *       A * B% => A * (B / 100)
     *       A / B% => A / (B / 100)
     *       Standalone B% => (B / 100)
     */
    private fun preprocessPercentages(tokens: List<MathToken>): List<MathToken> {
        if (!tokens.any { it is MathToken.Percent }) return tokens

        val result = mutableListOf<MathToken>()
        var i = 0
        while (i < tokens.size) {
            val token = tokens[i]
            if (token is MathToken.Percent) {
                if (result.isNotEmpty() && result.last() is MathToken.NumberToken) {
                    val bToken = result.removeAt(result.size - 1) as MathToken.NumberToken
                    val bVal = bToken.value

                    if (result.size >= 2 &&
                        result[result.size - 1] is MathToken.OperatorToken &&
                        result[result.size - 2] is MathToken.NumberToken
                    ) {
                        val op = result[result.size - 1] as MathToken.OperatorToken
                        val aVal = (result[result.size - 2] as MathToken.NumberToken).value

                        if (op.symbol == "+" || op.symbol == "-") {
                            val percentAmount = aVal * (bVal / 100.0)
                            result.add(MathToken.NumberToken(percentAmount))
                        } else {
                            result.add(MathToken.NumberToken(bVal / 100.0))
                        }
                    } else {
                        result.add(MathToken.NumberToken(bVal / 100.0))
                    }
                } else {
                    throw IllegalArgumentException("Malformed percentage")
                }
            } else {
                result.add(token)
            }
            i++
        }
        return result
    }

    /**
     * Dijkstra's Shunting-Yard Algorithm to convert Infix tokens to RPN (Reverse Polish Notation).
     * Distinct UnaryNeg (precedence 3) binds looser than right-associative exponentiation (^, prec 4)
     * and tighter than multiplication/division (prec 2) and addition/subtraction (prec 1).
     */
    fun toRpn(tokens: List<MathToken>): List<MathToken> {
        val outputQueue = mutableListOf<MathToken>()
        val operatorStack = ArrayDeque<MathToken>()

        for (token in tokens) {
            when (token) {
                is MathToken.NumberToken -> {
                    outputQueue.add(token)
                }

                is MathToken.FunctionToken -> {
                    if (token.name == "fact") {
                        outputQueue.add(token)
                    } else {
                        operatorStack.push(token)
                    }
                }

                MathToken.UnaryNeg -> {
                    // Prefix unary negation never pops binary operators beneath it
                    operatorStack.push(token)
                }

                is MathToken.OperatorToken -> {
                    while (operatorStack.isNotEmpty()) {
                        val top = operatorStack.peek()
                        val shouldPop = when (top) {
                            is MathToken.OperatorToken -> if (token.isRightAssociative) {
                                token.precedence < top.precedence
                            } else {
                                token.precedence <= top.precedence
                            }
                            MathToken.UnaryNeg -> if (token.isRightAssociative) {
                                token.precedence < UNARY_NEG_PRECEDENCE
                            } else {
                                token.precedence <= UNARY_NEG_PRECEDENCE
                            }
                            else -> false
                        }
                        if (shouldPop) {
                            outputQueue.add(operatorStack.pop())
                        } else {
                            break
                        }
                    }
                    operatorStack.push(token)
                }

                MathToken.OpenParen -> {
                    operatorStack.push(token)
                }

                MathToken.CloseParen -> {
                    var foundOpen = false
                    while (operatorStack.isNotEmpty()) {
                        val top = operatorStack.pop()
                        if (top == MathToken.OpenParen) {
                            foundOpen = true
                            break
                        }
                        outputQueue.add(top)
                    }
                    if (!foundOpen) {
                        throw IllegalArgumentException("Mismatched closing parenthesis")
                    }
                    if (operatorStack.isNotEmpty() && operatorStack.peek() is MathToken.FunctionToken) {
                        outputQueue.add(operatorStack.pop())
                    }
                }

                MathToken.Percent -> {
                    outputQueue.add(token)
                }
            }
        }

        while (operatorStack.isNotEmpty()) {
            val top = operatorStack.pop()
            if (top != MathToken.OpenParen && top != MathToken.CloseParen) {
                outputQueue.add(top)
            }
        }

        return outputQueue
    }

    /**
     * Evaluates RPN tokens with the given angle unit.
     */
    fun evaluateRpn(rpn: List<MathToken>, angleUnit: AngleUnit): Double {
        val stack = DoubleArray(rpn.size.coerceAtLeast(1) + 4)
        var sp = 0

        for (token in rpn) {
            when (token) {
                is MathToken.NumberToken -> {
                    stack[sp++] = token.value
                }

                MathToken.UnaryNeg -> {
                    if (sp < 1) throw IllegalArgumentException("Malformed expression")
                    stack[sp - 1] = -stack[sp - 1]
                }

                is MathToken.OperatorToken -> {
                    if (sp < 2) throw IllegalArgumentException("Malformed expression")
                    val b = stack[--sp]
                    val a = stack[--sp]
                    val res = when (token.symbol) {
                        "+" -> a + b
                        "-" -> a - b
                        "×", "*" -> a * b
                        "÷", "/" -> {
                            if (abs(b) < 1e-15) throw ArithmeticException("Division by zero")
                            a / b
                        }
                        "^" -> a.pow(b)
                        else -> throw IllegalArgumentException("Unknown operator: ${token.symbol}")
                    }
                    stack[sp++] = res
                }

                is MathToken.FunctionToken -> {
                    if (sp < 1) throw IllegalArgumentException("Missing operand for ${token.name}")
                    val a = stack[--sp]
                    val res = when (token.name) {
                        "sin" -> {
                            val rad = if (angleUnit == AngleUnit.DEG) Math.toRadians(a) else a
                            val v = sin(rad)
                            if (abs(v) < 1e-12) 0.0 else v
                        }
                        "cos" -> {
                            val rad = if (angleUnit == AngleUnit.DEG) Math.toRadians(a) else a
                            val v = cos(rad)
                            if (abs(v) < 1e-12) 0.0 else v
                        }
                        "tan" -> {
                            val rad = if (angleUnit == AngleUnit.DEG) Math.toRadians(a) else a
                            if (angleUnit == AngleUnit.DEG && abs((abs(a) % 180.0) - 90.0) < 1e-9) {
                                throw ArithmeticException("Tangent undefined at 90°")
                            }
                            val v = tan(rad)
                            if (abs(v) < 1e-12) 0.0 else v
                        }
                        "asin" -> {
                            if (a < -1.0 || a > 1.0) throw ArithmeticException("Domain error for asin")
                            val r = asin(a)
                            if (angleUnit == AngleUnit.DEG) Math.toDegrees(r) else r
                        }
                        "acos" -> {
                            if (a < -1.0 || a > 1.0) throw ArithmeticException("Domain error for acos")
                            val r = acos(a)
                            if (angleUnit == AngleUnit.DEG) Math.toDegrees(r) else r
                        }
                        "atan" -> {
                            val r = atan(a)
                            if (angleUnit == AngleUnit.DEG) Math.toDegrees(r) else r
                        }
                        "ln" -> {
                            if (a <= 0) throw ArithmeticException("Domain error: ln(x) for x <= 0")
                            ln(a)
                        }
                        "log", "log10" -> {
                            if (a <= 0) throw ArithmeticException("Domain error: log(x) for x <= 0")
                            log10(a)
                        }
                        "sqrt" -> {
                            if (a < 0) throw ArithmeticException("Domain error: √ of negative number")
                            sqrt(a)
                        }
                        "cbrt" -> cbrt(a)
                        "abs" -> abs(a)
                        "fact" -> {
                            if (a < 0 || a != floor(a) || a > 100) {
                                throw ArithmeticException("Factorial requires non-negative integer <= 100")
                            }
                            factorial(a.toInt())
                        }
                        else -> throw IllegalArgumentException("Unknown function: ${token.name}")
                    }
                    stack[sp++] = res
                }

                MathToken.Percent -> {
                    if (sp < 1) throw IllegalArgumentException("Missing operand for %")
                    stack[sp - 1] = stack[sp - 1] / 100.0
                }

                else -> {}
            }
        }

        if (sp != 1) {
            throw IllegalArgumentException("Malformed expression")
        }

        return stack[0]
    }

    private fun factorial(n: Int): Double {
        if (n == 0 || n == 1) return 1.0
        var res = 1.0
        for (i in 2..n) {
            res *= i
        }
        return res
    }

    /**
     * Primary evaluation function.
     */
    fun evaluate(expression: String, angleUnit: AngleUnit = AngleUnit.DEG): EvaluationResult {
        val trimmed = expression.trim()
        if (trimmed.isEmpty()) {
            return EvaluationResult(0.0, "0")
        }

        val cacheKey = if (trimmed.length <= MAX_CACHED_EXPR_LENGTH) {
            EvalCacheKey(trimmed, angleUnit)
        } else {
            null
        }

        if (cacheKey != null) {
            synchronized(evalCache) {
                evalCache[cacheKey]?.let { return it }
            }
        }

        val computed = try {
            val balanced = balanceParentheses(trimmed)
            val tokens = tokenize(balanced)
            if (tokens.isEmpty()) {
                EvaluationResult(0.0, "0")
            } else {
                val processedTokens = preprocessPercentages(tokens)
                val rpn = toRpn(processedTokens)
                val rawValue = evaluateRpn(rpn, angleUnit)

                when {
                    rawValue.isNaN() -> EvaluationResult(
                        value = Double.NaN,
                        formatted = "Error",
                        isError = true,
                        errorMessage = "Math Error"
                    )
                    rawValue.isInfinite() -> EvaluationResult(
                        value = rawValue,
                        formatted = if (rawValue > 0) "∞" else "-∞",
                        isError = true,
                        errorMessage = "Result overflow"
                    )
                    else -> {
                        val cleaned = cleanupDouble(rawValue)
                        EvaluationResult(
                            value = cleaned,
                            formatted = formatDisplayNumber(cleaned)
                        )
                    }
                }
            }
        } catch (e: ArithmeticException) {
            val msg = e.message.orEmpty()
            when {
                msg.contains("Division by zero", ignoreCase = true) -> EvaluationResult(
                    value = Double.NaN,
                    formatted = "Undefined",
                    isError = true,
                    errorMessage = "Not defined in real arithmetic"
                )
                msg.contains("Tangent undefined", ignoreCase = true) -> EvaluationResult(
                    value = Double.NaN,
                    formatted = "Undefined",
                    isError = true,
                    errorMessage = "Not defined in real arithmetic"
                )
                else -> EvaluationResult(
                    value = Double.NaN,
                    formatted = "Domain error",
                    isError = true,
                    errorMessage = e.message ?: "Math Error"
                )
            }
        } catch (e: Exception) {
            EvaluationResult(
                value = Double.NaN,
                formatted = "Error",
                isError = true,
                errorMessage = "Invalid syntax"
            )
        }

        if (cacheKey != null) {
            synchronized(evalCache) {
                evalCache[cacheKey] = computed
            }
        }

        return computed
    }

    /**
     * Strict validation used before persisting a Saved Calculation.
     * Always evaluates freshly, rejects empty/incomplete/malformed expressions,
     * errors, and non-finite results, and never relies on stale UI previews.
     */
    fun validateForSaving(
        rawExpression: String,
        angleUnit: AngleUnit = AngleUnit.DEG
    ): SaveValidationResult {
        val trimmed = rawExpression.trim()
        if (trimmed.isEmpty()) {
            return SaveValidationResult.Invalid("Enter an expression to save.")
        }
        if (
            trimmed.equals("Error", ignoreCase = true) ||
            trimmed.equals("Undefined", ignoreCase = true) ||
            trimmed.equals("Domain error", ignoreCase = true) ||
            trimmed == "∞" ||
            trimmed == "-∞"
        ) {
            return SaveValidationResult.Invalid("Cannot save an error or non-finite result.")
        }

        // Reject incomplete trailing operators or open parentheses with no argument
        val compact = trimmed.replace(" ", "")
        val lastChar = compact.last()
        if (lastChar in charArrayOf('+', '-', '×', '*', '÷', '/', '^', '−', '(')) {
            return SaveValidationResult.Invalid("Expression is incomplete.")
        }
        if (compact.contains("()")) {
            return SaveValidationResult.Invalid("Expression contains empty parentheses.")
        }

        val eval = evaluate(trimmed, angleUnit)
        if (eval.isError || !eval.value.isFinite() || eval.formatted == "Error" || eval.formatted == "Undefined") {
            return SaveValidationResult.Invalid(eval.errorMessage ?: "Invalid mathematical expression.")
        }
        return SaveValidationResult.Valid(trimmed, eval.formatted)
    }

    /**
     * Cleans up floating point precision errors like 0.1 + 0.2 = 0.30000000000000004
     */
    fun cleanupDouble(value: Double): Double {
        if (value.isNaN() || value.isInfinite()) return value
        return try {
            val bd = BigDecimal(value, MathContext(12, RoundingMode.HALF_UP))
            val d = bd.toDouble()
            if (d == 0.0) 0.0 else d
        } catch (e: Exception) {
            value
        }
    }

    /**
     * Formats output for display:
     * - Integers formatted without trailing ".0"
     * - Removes redundant zeros
     * - Numbers greater than 1e11 or smaller than 1e-5 formatted with scientific notation
     */
    fun formatDisplayNumber(value: Double): String {
        if (value.isNaN()) return "Error"
        if (value.isInfinite()) return if (value > 0) "∞" else "-∞"

        val absVal = abs(value)
        if (absVal == 0.0) return "0"

        if (absVal >= 1e11 || (absVal < 1e-5 && absVal > 0)) {
            return sciDisplayFormat.get()!!.format(value)
        }

        return standardDisplayFormat.get()!!.format(value)
    }
}
