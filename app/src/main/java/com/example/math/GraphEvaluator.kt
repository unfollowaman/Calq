package com.example.math

import java.util.ArrayDeque
import kotlin.math.*

sealed class GraphToken {
    data class Number(val value: Double) : GraphToken()
    object VariableX : GraphToken()
    data class BinaryOp(val symbol: String, val precedence: Int, val isRightAssociative: Boolean = false) : GraphToken()
    object UnaryNeg : GraphToken()
    data class Func(val name: String) : GraphToken()
    object OpenParen : GraphToken()
    object CloseParen : GraphToken()
}

sealed class GraphCompileResult {
    data class Success(val compiled: CompiledGraphFunction) : GraphCompileResult()
    data class Error(val message: String) : GraphCompileResult()
}

data class CompiledGraphFunction(
    val sourceExpression: String,
    val rpn: List<GraphToken>
) {
    /**
     * Evaluates the pre-compiled RPN at the given [x] without re-parsing.
     * Returns [Double.NaN] on domain errors, division by zero, or non-finite values.
     */
    fun evaluateAt(x: Double, angleUnit: AngleUnit = AngleUnit.RAD): Double {
        return GraphEvaluator.evaluateRpn(rpn, x, angleUnit)
    }
}

/**
 * Pure Kotlin Shunting-Yard compiler & fast evaluator for 2D f(x) graphing expressions.
 * Compiles once into RPN and evaluates safely across hundreds of sample points per frame.
 */
object GraphEvaluator {

    private val SUPPORTED_FUNCTIONS = setOf(
        "sin", "cos", "tan",
        "asin", "acos", "atan",
        "ln", "log", "sqrt", "cbrt", "abs", "exp"
    )

    private val BINARY_OPS = mapOf(
        "+" to GraphToken.BinaryOp("+", precedence = 1),
        "-" to GraphToken.BinaryOp("-", precedence = 1),
        "*" to GraphToken.BinaryOp("*", precedence = 2),
        "/" to GraphToken.BinaryOp("/", precedence = 2),
        "^" to GraphToken.BinaryOp("^", precedence = 4, isRightAssociative = true)
    )

    private const val UNARY_NEG_PRECEDENCE = 3

    fun compile(rawExpression: String): GraphCompileResult {
        val cleaned = rawExpression
            .trim()
            .removePrefix("y=")
            .removePrefix("y =")
            .removePrefix("f(x)=")
            .removePrefix("f(x) =")
            .trim()

        if (cleaned.isEmpty()) {
            return GraphCompileResult.Error("Enter an expression in terms of x (e.g. sin(x) or x^2)")
        }

        val balanced = MathEngine.balanceParentheses(cleaned)

        val tokens = try {
            tokenize(balanced)
        } catch (e: IllegalArgumentException) {
            return GraphCompileResult.Error(e.message ?: "Unsupported expression")
        }

        if (tokens.isEmpty()) {
            return GraphCompileResult.Error("Enter a valid mathematical expression")
        }

        val rpn = try {
            toRpn(tokens)
        } catch (e: IllegalArgumentException) {
            return GraphCompileResult.Error(e.message ?: "Malformed expression")
        }

        // Dry-run structural validation (stack balance check)
        val validationError = validateRpnStructure(rpn)
        if (validationError != null) {
            return GraphCompileResult.Error(validationError)
        }

        return GraphCompileResult.Success(CompiledGraphFunction(cleaned, rpn))
    }

    private fun tokenize(expression: String): List<GraphToken> {
        val s = expression
            .replace(" ", "")
            .replace("×", "*")
            .replace("÷", "/")
            .replace("−", "-")

        val tokens = mutableListOf<GraphToken>()
        var i = 0
        val len = s.length
        var lastToken: GraphToken? = null

        fun needsImplicitMult(): Boolean {
            return lastToken is GraphToken.Number ||
                lastToken is GraphToken.VariableX ||
                lastToken is GraphToken.CloseParen
        }

        while (i < len) {
            val c = s[i]
            when {
                c == 'π' -> {
                    if (needsImplicitMult()) tokens.add(BINARY_OPS["*"]!!)
                    val tok = GraphToken.Number(Math.PI)
                    tokens.add(tok)
                    lastToken = tok
                    i++
                }

                c == '√' -> {
                    if (needsImplicitMult()) tokens.add(BINARY_OPS["*"]!!)
                    val tok = GraphToken.Func("sqrt")
                    tokens.add(tok)
                    lastToken = tok
                    i++
                }

                c.isDigit() || (c == '.' && i + 1 < len && s[i + 1].isDigit()) -> {
                    if (needsImplicitMult()) tokens.add(BINARY_OPS["*"]!!)
                    val start = i
                    var hasDot = (c == '.')
                    i++
                    while (i < len) {
                        val ch = s[i]
                        if (ch.isDigit()) {
                            i++
                        } else if (ch == '.' && !hasDot) {
                            hasDot = true
                            i++
                        } else {
                            break
                        }
                    }
                    val numStr = s.substring(start, i)
                    val value = numStr.toDoubleOrNull()
                        ?: throw IllegalArgumentException("Invalid number: '$numStr'")
                    val tok = GraphToken.Number(value)
                    tokens.add(tok)
                    lastToken = tok
                }

                c == '(' -> {
                    if (needsImplicitMult()) tokens.add(BINARY_OPS["*"]!!)
                    tokens.add(GraphToken.OpenParen)
                    lastToken = GraphToken.OpenParen
                    i++
                }

                c == ')' -> {
                    tokens.add(GraphToken.CloseParen)
                    lastToken = GraphToken.CloseParen
                    i++
                }

                c == '+' || c == '-' || c == '*' || c == '/' || c == '^' -> {
                    val isUnaryPosition = lastToken == null ||
                        lastToken is GraphToken.BinaryOp ||
                        lastToken is GraphToken.UnaryNeg ||
                        lastToken is GraphToken.OpenParen ||
                        lastToken is GraphToken.Func

                    if (isUnaryPosition) {
                        when (c) {
                            '-' -> {
                                tokens.add(GraphToken.UnaryNeg)
                                lastToken = GraphToken.UnaryNeg
                            }
                            '+' -> {
                                // Unary plus is a no-op
                            }
                            else -> throw IllegalArgumentException("Unexpected operator '$c'")
                        }
                    } else {
                        val op = BINARY_OPS[c.toString()]!!
                        tokens.add(op)
                        lastToken = op
                    }
                    i++
                }

                c.isLetter() -> {
                    val start = i
                    while (i < len && s[i].isLetter()) i++
                    val word = s.substring(start, i).lowercase()
                    when {
                        word == "x" -> {
                            if (needsImplicitMult()) tokens.add(BINARY_OPS["*"]!!)
                            tokens.add(GraphToken.VariableX)
                            lastToken = GraphToken.VariableX
                        }
                        word == "pi" -> {
                            if (needsImplicitMult()) tokens.add(BINARY_OPS["*"]!!)
                            val tok = GraphToken.Number(Math.PI)
                            tokens.add(tok)
                            lastToken = tok
                        }
                        word == "e" -> {
                            if (needsImplicitMult()) tokens.add(BINARY_OPS["*"]!!)
                            val tok = GraphToken.Number(Math.E)
                            tokens.add(tok)
                            lastToken = tok
                        }
                        word in SUPPORTED_FUNCTIONS -> {
                            if (needsImplicitMult()) tokens.add(BINARY_OPS["*"]!!)
                            val tok = GraphToken.Func(word)
                            tokens.add(tok)
                            lastToken = tok
                        }
                        // Support implicit product like "xsin(x)" or "ex" -> split leading x/e if followed by known function/x
                        word.startsWith("x") && word.length > 1 && isKnownTail(word.substring(1)) -> {
                            if (needsImplicitMult()) tokens.add(BINARY_OPS["*"]!!)
                            tokens.add(GraphToken.VariableX)
                            lastToken = GraphToken.VariableX
                            // Rewind to parse the remainder
                            i = start + 1
                        }
                        word.startsWith("e") && word.length > 1 && word.substring(1) == "x" -> {
                            if (needsImplicitMult()) tokens.add(BINARY_OPS["*"]!!)
                            val tok = GraphToken.Number(Math.E)
                            tokens.add(tok)
                            lastToken = tok
                            i = start + 1
                        }
                        else -> throw IllegalArgumentException(
                            "Unsupported function or variable: '$word'. Use x and supported functions (sin, cos, tan, asin, acos, atan, ln, log, sqrt, cbrt, abs, exp)."
                        )
                    }
                }

                else -> throw IllegalArgumentException("Unsupported character: '$c'")
            }
        }

        return tokens
    }

    private fun isKnownTail(tail: String): Boolean {
        return tail == "x" || tail == "pi" || tail == "e" || tail in SUPPORTED_FUNCTIONS
    }

    private fun toRpn(tokens: List<GraphToken>): List<GraphToken> {
        val output = mutableListOf<GraphToken>()
        val stack = ArrayDeque<GraphToken>()

        for (token in tokens) {
            when (token) {
                is GraphToken.Number, GraphToken.VariableX -> output.add(token)

                is GraphToken.Func -> stack.push(token)

                GraphToken.UnaryNeg -> {
                    // Prefix unary operator never pops binary operators beneath it
                    stack.push(token)
                }

                is GraphToken.BinaryOp -> {
                    while (stack.isNotEmpty()) {
                        val top = stack.peek()
                        val shouldPop = when (top) {
                            is GraphToken.BinaryOp -> if (token.isRightAssociative) {
                                token.precedence < top.precedence
                            } else {
                                token.precedence <= top.precedence
                            }
                            GraphToken.UnaryNeg -> if (token.isRightAssociative) {
                                token.precedence < UNARY_NEG_PRECEDENCE
                            } else {
                                token.precedence <= UNARY_NEG_PRECEDENCE
                            }
                            else -> false
                        }
                        if (shouldPop) {
                            output.add(stack.pop())
                        } else {
                            break
                        }
                    }
                    stack.push(token)
                }

                GraphToken.OpenParen -> stack.push(token)

                GraphToken.CloseParen -> {
                    var foundOpen = false
                    while (stack.isNotEmpty()) {
                        val top = stack.pop()
                        if (top == GraphToken.OpenParen) {
                            foundOpen = true
                            break
                        }
                        output.add(top)
                    }
                    if (!foundOpen) {
                        throw IllegalArgumentException("Mismatched closing parenthesis ')'")
                    }
                    if (stack.isNotEmpty() && stack.peek() is GraphToken.Func) {
                        output.add(stack.pop())
                    }
                }
            }
        }

        while (stack.isNotEmpty()) {
            val top = stack.pop()
            if (top == GraphToken.OpenParen || top == GraphToken.CloseParen) {
                throw IllegalArgumentException("Mismatched parentheses")
            }
            output.add(top)
        }

        return output
    }

    private fun validateRpnStructure(rpn: List<GraphToken>): String? {
        var depth = 0
        for (token in rpn) {
            when (token) {
                is GraphToken.Number, GraphToken.VariableX -> depth++
                GraphToken.UnaryNeg, is GraphToken.Func -> {
                    if (depth < 1) return "Missing operand in expression"
                }
                is GraphToken.BinaryOp -> {
                    if (depth < 2) return "Missing operand for '${token.symbol}'"
                    depth--
                }
                else -> {}
            }
        }
        return if (depth == 1) null else "Incomplete or malformed expression"
    }

    internal fun evaluateRpn(
        rpn: List<GraphToken>,
        x: Double,
        angleUnit: AngleUnit
    ): Double {
        val stack = DoubleArray(rpn.size + 4)
        var sp = 0

        for (token in rpn) {
            when (token) {
                is GraphToken.Number -> stack[sp++] = token.value
                GraphToken.VariableX -> stack[sp++] = x
                GraphToken.UnaryNeg -> {
                    if (sp < 1) return Double.NaN
                    stack[sp - 1] = -stack[sp - 1]
                }
                is GraphToken.BinaryOp -> {
                    if (sp < 2) return Double.NaN
                    val b = stack[--sp]
                    val a = stack[--sp]
                    val res = when (token.symbol) {
                        "+" -> a + b
                        "-" -> a - b
                        "*" -> a * b
                        "/" -> if (abs(b) < 1e-12) Double.NaN else a / b
                        "^" -> a.pow(b)
                        else -> Double.NaN
                    }
                    if (!res.isFinite()) return Double.NaN
                    stack[sp++] = res
                }
                is GraphToken.Func -> {
                    if (sp < 1) return Double.NaN
                    val a = stack[--sp]
                    val res = when (token.name) {
                        "sin" -> sin(if (angleUnit == AngleUnit.DEG) Math.toRadians(a) else a)
                        "cos" -> cos(if (angleUnit == AngleUnit.DEG) Math.toRadians(a) else a)
                        "tan" -> {
                            val rad = if (angleUnit == AngleUnit.DEG) Math.toRadians(a) else a
                            if (abs(cos(rad)) < 1e-6) Double.NaN else tan(rad)
                        }
                        "asin" -> if (a < -1.0 || a > 1.0) Double.NaN else {
                            val r = asin(a)
                            if (angleUnit == AngleUnit.DEG) Math.toDegrees(r) else r
                        }
                        "acos" -> if (a < -1.0 || a > 1.0) Double.NaN else {
                            val r = acos(a)
                            if (angleUnit == AngleUnit.DEG) Math.toDegrees(r) else r
                        }
                        "atan" -> {
                            val r = atan(a)
                            if (angleUnit == AngleUnit.DEG) Math.toDegrees(r) else r
                        }
                        "ln" -> if (a <= 0.0) Double.NaN else ln(a)
                        "log" -> if (a <= 0.0) Double.NaN else log10(a)
                        "sqrt" -> if (a < 0.0) Double.NaN else sqrt(a)
                        "cbrt" -> cbrt(a)
                        "abs" -> abs(a)
                        "exp" -> exp(a)
                        else -> Double.NaN
                    }
                    if (!res.isFinite()) return Double.NaN
                    stack[sp++] = res
                }
                else -> {}
            }
        }

        return if (sp == 1 && stack[0].isFinite()) stack[0] else Double.NaN
    }

    /**
     * Detects vertical asymptotes and jump discontinuities between adjacent samples
     * [xPrev, yPrev] and [xCurr, yCurr] regardless of zoom level.
     *
     * Uses both a viewport-relative jump check and a 4-step sign-flip bisection probe
     * so poles such as 1/x or tan(x) are never bridged by a vertical line even when zoomed
     * far out, while smooth zero-crossings (x, x^3, sin(x)) remain continuous.
     */
    fun hasDiscontinuityBetween(
        compiled: CompiledGraphFunction,
        xPrev: Double,
        yPrev: Double,
        xCurr: Double,
        yCurr: Double,
        ySpan: Double,
        angleUnit: AngleUnit
    ): Boolean {
        if (!yPrev.isFinite() || !yCurr.isFinite()) return true

        val jump = abs(yCurr - yPrev)
        if (jump > ySpan * 1.15) return true

        // When adjacent finite samples have opposite signs, bisect 4 times toward the sign flip:
        // continuous roots shrink toward 0, whereas vertical asymptotes diverge toward ±infinity.
        if ((yPrev < 0.0 && yCurr > 0.0) || (yPrev > 0.0 && yCurr < 0.0)) {
            var lo = xPrev
            var yLo = yPrev
            var hi = xCurr
            var yHi = yCurr
            repeat(4) {
                val mid = (lo + hi) * 0.5
                val yMid = compiled.evaluateAt(mid, angleUnit)
                val edgeMax = max(abs(yLo), abs(yHi))
                if (!yMid.isFinite() || abs(yMid) > edgeMax * 1.25) {
                    return true
                }
                if (yMid == 0.0) return false
                if ((yLo < 0.0 && yMid > 0.0) || (yLo > 0.0 && yMid < 0.0)) {
                    hi = mid
                    yHi = yMid
                } else {
                    lo = mid
                    yLo = yMid
                }
            }
        }
        return false
    }
}
