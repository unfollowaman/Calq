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

object MathEngine {

    private val OPERATORS = mapOf(
        "+" to MathToken.OperatorToken("+", precedence = 1),
        "-" to MathToken.OperatorToken("-", precedence = 1),
        "×" to MathToken.OperatorToken("×", precedence = 2),
        "*" to MathToken.OperatorToken("×", precedence = 2),
        "÷" to MathToken.OperatorToken("÷", precedence = 2),
        "/" to MathToken.OperatorToken("÷", precedence = 2),
        "^" to MathToken.OperatorToken("^", precedence = 3, isRightAssociative = true)
    )

    private val FUNCTIONS = setOf(
        "sin", "cos", "tan",
        "asin", "acos", "atan",
        "ln", "log", "log10",
        "√", "sqrt", "cbrt",
        "abs", "fact"
    )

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
     * Inserts implicit multiplication where appropriate:
     * - number followed by '('
     * - ')' followed by '('
     * - ')' followed by number
     * - number followed by constant (π, e) or function (sin, cos, etc.)
     * - constant followed by number or '(' or constant
     */
    fun tokenize(rawExpression: String): List<MathToken> {
        val sanitized = rawExpression
            .replace(" ", "")
            .replace("×", "*")
            .replace("÷", "/")

        val tokens = mutableListOf<MathToken>()
        var i = 0
        val len = sanitized.length

        var lastToken: MathToken? = null

        fun shouldInsertImplicitMult(nextIsGroupOrFuncOrNumber: Boolean): Boolean {
            return when (lastToken) {
                is MathToken.NumberToken,
                is MathToken.Percent,
                MathToken.CloseParen -> nextIsGroupOrFuncOrNumber
                else -> false
            }
        }

        while (i < len) {
            val c = sanitized[i]

            when {
                c == 'π' -> {
                    if (shouldInsertImplicitMult(true)) {
                        tokens.add(OPERATORS["*"]!!)
                    }
                    val tok = MathToken.NumberToken(Math.PI, "π")
                    tokens.add(tok)
                    lastToken = tok
                    i++
                }

                c == 'e' && (lastToken !is MathToken.NumberToken || i + 1 == len || (!sanitized[i+1].isDigit() && sanitized[i+1] != '+' && sanitized[i+1] != '-')) -> {
                    if (shouldInsertImplicitMult(true)) {
                        tokens.add(OPERATORS["*"]!!)
                    }
                    val tok = MathToken.NumberToken(Math.E, "e")
                    tokens.add(tok)
                    lastToken = tok
                    i++
                }
                c.isDigit() || (c == '.' && i + 1 < len && sanitized[i + 1].isDigit()) -> {
                    if (shouldInsertImplicitMult(true)) {
                        tokens.add(OPERATORS["*"]!!)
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
                            // scientific notation support (e.g. 1.2e-5)
                            i++
                            if (sanitized[i] == '+' || sanitized[i] == '-') i++
                            while (i < len && sanitized[i].isDigit()) i++
                            break
                        } else {
                            break
                        }
                    }
                    val numStr = sanitized.substring(start, i)
                    val numVal = numStr.toDoubleOrNull() ?: 0.0
                    val tok = MathToken.NumberToken(numVal, numStr)
                    tokens.add(tok)
                    lastToken = tok
                }

                c == '(' -> {
                    if (shouldInsertImplicitMult(true)) {
                        tokens.add(OPERATORS["*"]!!)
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
                    // Factorial treated as function applied to previous term
                    tokens.add(MathToken.FunctionToken("fact"))
                    lastToken = MathToken.FunctionToken("fact")
                    i++
                }

                c == '+' || c == '-' || c == '*' || c == '/' || c == '^' -> {
                    // Check if '-' or '+' is a unary operator
                    val isUnary = (lastToken == null ||
                            lastToken is MathToken.OperatorToken ||
                            lastToken == MathToken.OpenParen)

                    if (isUnary) {
                        if (c == '-') {
                            // Unary minus: represented as 0 - term
                            tokens.add(MathToken.NumberToken(0.0))
                            tokens.add(OPERATORS["-"]!!)
                            lastToken = OPERATORS["-"]
                        } else if (c == '+') {
                            // Unary plus can be ignored
                        }
                        i++
                    } else {
                        val opToken = OPERATORS[c.toString()] ?: MathToken.OperatorToken(c.toString(), 1)
                        tokens.add(opToken)
                        lastToken = opToken
                        i++
                    }
                }

                c == '√' -> {
                    if (shouldInsertImplicitMult(true)) {
                        tokens.add(OPERATORS["*"]!!)
                    }
                    val fnToken = MathToken.FunctionToken("sqrt")
                    tokens.add(fnToken)
                    lastToken = fnToken
                    i++
                }

                c.isLetter() -> {
                    val start = i
                    while (i < len && sanitized[i].isLetter()) {
                        i++
                    }
                    val name = sanitized.substring(start, i)
                    if (shouldInsertImplicitMult(true)) {
                        tokens.add(OPERATORS["*"]!!)
                    }
                    val mappedName = when (name.lowercase()) {
                        "sqrt" -> "sqrt"
                        "cbrt" -> "cbrt"
                        "abs" -> "abs"
                        "log10" -> "log"
                        else -> name.lowercase()
                    }
                    val fnToken = MathToken.FunctionToken(mappedName)
                    tokens.add(fnToken)
                    lastToken = fnToken
                }

                else -> {
                    i++ // Skip unrecognized character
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
                // Determine the operand before %
                // Look back to find if there was an operator like + or - before this operand
                // For instance: [100, +, 15, %]
                if (result.isNotEmpty() && result.last() is MathToken.NumberToken) {
                    val bToken = result.removeAt(result.size - 1) as MathToken.NumberToken
                    val bVal = bToken.value

                    // Check if there is an operator before B
                    if (result.size >= 2 &&
                        result[result.size - 1] is MathToken.OperatorToken &&
                        result[result.size - 2] is MathToken.NumberToken
                    ) {
                        val op = result[result.size - 1] as MathToken.OperatorToken
                        val aVal = (result[result.size - 2] as MathToken.NumberToken).value

                        if (op.symbol == "+" || op.symbol == "-") {
                            // Commercial percentage: replace B% with (A * B / 100)
                            val percentAmount = aVal * (bVal / 100.0)
                            result.add(MathToken.NumberToken(percentAmount))
                        } else {
                            // For * or / or other: simply B / 100
                            result.add(MathToken.NumberToken(bVal / 100.0))
                        }
                    } else {
                        // Standalone B% => B / 100
                        result.add(MathToken.NumberToken(bVal / 100.0))
                    }
                } else {
                    // Fallback
                    result.add(MathToken.NumberToken(0.01))
                }
            } else {
                result.add(token)
            }
            i++
        }
        return result
    }

    /**
     * Dijkstra's Shunting-Yard Algorithm to convert Infix tokens to RPN (Reverse Polish Notation)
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
                        // Factorial is a postfix unary operator, can go directly or with highest precedence
                        outputQueue.add(token)
                    } else {
                        operatorStack.push(token)
                    }
                }

                is MathToken.OperatorToken -> {
                    while (operatorStack.isNotEmpty()) {
                        val top = operatorStack.peek()
                        if (top is MathToken.OperatorToken) {
                            val condition = if (token.isRightAssociative) {
                                token.precedence < top.precedence
                            } else {
                                token.precedence <= top.precedence
                            }
                            if (condition) {
                                outputQueue.add(operatorStack.pop())
                            } else {
                                break
                            }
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
                    while (operatorStack.isNotEmpty() && operatorStack.peek() != MathToken.OpenParen) {
                        outputQueue.add(operatorStack.pop())
                    }
                    if (operatorStack.isNotEmpty() && operatorStack.peek() == MathToken.OpenParen) {
                        operatorStack.pop()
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
        val stack = ArrayDeque<Double>()

        for (token in rpn) {
            when (token) {
                is MathToken.NumberToken -> {
                    stack.push(token.value)
                }

                is MathToken.OperatorToken -> {
                    if (stack.size < 2) throw IllegalArgumentException("Malformed expression")
                    val b = stack.pop()
                    val a = stack.pop()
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
                    stack.push(res)
                }

                is MathToken.FunctionToken -> {
                    if (stack.isEmpty()) throw IllegalArgumentException("Missing operand for ${token.name}")
                    val a = stack.pop()
                    val res = when (token.name) {
                        "sin" -> {
                            val rad = if (angleUnit == AngleUnit.DEG) Math.toRadians(a) else a
                            // Clean up exact values like sin(180°) = 0
                            val v = sin(rad)
                            if (abs(v) < 1e-12) 0.0 else v
                        }
                        "cos" -> {
                            val rad = if (angleUnit == AngleUnit.DEG) Math.toRadians(a) else a
                            // Clean up exact values like cos(90°) = 0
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
                    stack.push(res)
                }

                MathToken.Percent -> {
                    if (stack.isEmpty()) throw IllegalArgumentException("Missing operand for %")
                    val a = stack.pop()
                    stack.push(a / 100.0)
                }

                else -> {}
            }
        }

        if (stack.size != 1) {
            throw IllegalArgumentException("Malformed expression")
        }

        return stack.pop()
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
     * Primary evaluation function:
     * - Auto-balances unclosed parentheses
     * - Tokenizes
     * - Preprocesses commercial percentages
     * - Runs Shunting-Yard to RPN
     * - Evaluates RPN
     * - Cleans up IEEE-754 floating point inaccuracies
     */
    fun evaluate(expression: String, angleUnit: AngleUnit = AngleUnit.DEG): EvaluationResult {
        val trimmed = expression.trim()
        if (trimmed.isEmpty()) {
            return EvaluationResult(0.0, "0")
        }

        return try {
            val balanced = balanceParentheses(trimmed)
            val tokens = tokenize(balanced)
            if (tokens.isEmpty()) {
                return EvaluationResult(0.0, "0")
            }
            val processedTokens = preprocessPercentages(tokens)
            val rpn = toRpn(processedTokens)
            val rawValue = evaluateRpn(rpn, angleUnit)

            val cleaned = cleanupDouble(rawValue)
            EvaluationResult(
                value = cleaned,
                formatted = formatDisplayNumber(cleaned)
            )
        } catch (e: ArithmeticException) {
            EvaluationResult(
                value = Double.NaN,
                formatted = "Error",
                isError = true,
                errorMessage = e.message ?: "Math Error"
            )
        } catch (e: Exception) {
            EvaluationResult(
                value = Double.NaN,
                formatted = "Error",
                isError = true,
                errorMessage = "Invalid syntax"
            )
        }
    }

    /**
     * Cleans up floating point precision errors like 0.1 + 0.2 = 0.30000000000000004
     */
    fun cleanupDouble(value: Double): Double {
        if (value.isNaN() || value.isInfinite()) return value
        // Round to 12 decimal places to remove floating noise
        return try {
            val bd = BigDecimal(value, MathContext(12, RoundingMode.HALF_UP))
            bd.toDouble()
        } catch (e: Exception) {
            value
        }
    }

    /**
     * Formats output for display:
     * - Integers formatted without trailing ".0"
     * - Removes redundant zeros
     * - Numbers greater than 1e11 or smaller than 1e-6 formatted with scientific notation
     */
    fun formatDisplayNumber(value: Double): String {
        if (value.isNaN()) return "Error"
        if (value.isInfinite()) return if (value > 0) "∞" else "-∞"

        val absVal = abs(value)
        if (absVal == 0.0) return "0"

        if (absVal >= 1e11 || (absVal < 1e-5 && absVal > 0)) {
            val df = DecimalFormat("0.######E0", DecimalFormatSymbols(Locale.US))
            return df.format(value)
        }

        // Standard clean decimal formatting
        val df = DecimalFormat("#,##0.##########", DecimalFormatSymbols(Locale.US))
        df.isGroupingUsed = false
        val formatted = df.format(value)
        return formatted
    }
}
