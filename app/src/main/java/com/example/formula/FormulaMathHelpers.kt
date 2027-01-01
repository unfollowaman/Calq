package com.example.formula

import com.example.data.catalog.AngleUnit
import java.math.BigInteger
import java.text.DecimalFormat
import java.text.DecimalFormatSymbols
import java.util.Locale
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.cbrt
import kotlin.math.cos
import kotlin.math.exp
import kotlin.math.floor
import kotlin.math.hypot
import kotlin.math.ln
import kotlin.math.pow
import kotlin.math.sin
import kotlin.math.sqrt

/**
 * Isolated numerically stable math helper layer for CALQ's Formula Library solvers.
 * Does NOT modify or depend on MathEngine's commercial calculator semantics.
 */
object FormulaMathHelpers {

    /** CODATA 2018 Universal Gravitational Constant (N·m²/kg²). */
    const val GRAVITATIONAL_CONSTANT: Double = 6.67430e-11

    /** Standard Earth gravitational acceleration (m/s²). */
    const val STANDARD_GRAVITY: Double = 9.80665

    /** Euler's number e. */
    const val EULER_E: Double = kotlin.math.E

    /** Safe exact factorial bound for BigInteger string output without excessive memory. */
    const val MAX_EXACT_FACTORIAL_N: Int = 500

    private val usSymbols = DecimalFormatSymbols(Locale.US)

    /** Strict scalar parser handling Unicode minus `−`, rejecting empty/NaN/Infinity/junk. */
    fun parseStrictNumber(raw: String): Double? {
        val cleaned = raw.trim().replace('−', '-').replace(",", "")
        if (cleaned.isEmpty()) return null
        val value = cleaned.toDoubleOrNull() ?: return null
        if (!value.isFinite()) return null
        return value
    }

    /** Parses a strict integer string (allows optional leading sign, rejects fractional values). */
    fun parseStrictInteger(raw: String): Long? {
        val cleaned = raw.trim().replace('−', '-').replace(",", "")
        if (cleaned.isEmpty()) return null
        cleaned.toLongOrNull()?.let { return it }
        // Accept exact integer notation like "5.0"
        val asDouble = cleaned.toDoubleOrNull() ?: return null
        if (!asDouble.isFinite()) return null
        val truncated = floor(asDouble)
        if (asDouble != truncated) return null
        if (asDouble < Long.MIN_VALUE.toDouble() || asDouble > Long.MAX_VALUE.toDouble()) return null
        return asDouble.toLong()
    }

    /** Parses comma, semicolon, tab, or newline separated numeric entries. */
    fun parseNumberList(raw: String): Result<List<Double>> {
        val trimmed = raw.trim()
        if (trimmed.isEmpty()) return Result.success(emptyList())
        val tokens = trimmed.split(Regex("[,;\\s\\n]+")).filter { it.isNotBlank() }
        val result = ArrayList<Double>(tokens.size)
        for ((index, token) in tokens.withIndex()) {
            val cleaned = token.replace('−', '-')
            val value = cleaned.toDoubleOrNull()
            if (value == null || !value.isFinite()) {
                return Result.failure(IllegalArgumentException("Invalid number at position ${index + 1}: \"$token\""))
            }
            result.add(value)
        }
        return Result.success(result)
    }

    /** Returns value if finite, or throws [ArithmeticException] for NaN/Infinity. */
    fun ensureFinite(value: Double, label: String = "Result"): Double {
        if (value.isNaN()) throw IllegalArgumentException("$label is undefined.")
        if (value.isInfinite()) throw ArithmeticException("$label exceeds numeric range.")
        return if (value == -0.0) 0.0 else value
    }

    /** Overflow-safe 2D Euclidean norm. */
    fun safeHypot2(a: Double, b: Double): Double = ensureFinite(hypot(a, b), "Distance")

    /** Overflow-safe 3D Euclidean norm via scaling by the largest component. */
    fun safeHypot3(a: Double, b: Double, c: Double): Double {
        val maxVal = maxOf(abs(a), abs(b), abs(c))
        if (maxVal == 0.0) return 0.0
        val sa = a / maxVal
        val sb = b / maxVal
        val sc = c / maxVal
        return ensureFinite(maxVal * sqrt(sa * sa + sb * sb + sc * sc), "3D distance")
    }

    /**
     * Exact sign-preserving odd root (and principal real even root for non-negative values).
     * Avoids `Double.pow(-8.0, 1.0/3.0) == NaN`.
     */
    fun realNthRoot(value: Double, n: Int): Double {
        require(n >= 1) { "Root index n must be a positive integer." }
        if (n == 1) return value
        if (value == 0.0) return 0.0
        if (value < 0.0 && n % 2 == 0) {
            throw IllegalArgumentException("Even root of a negative number is not a real number.")
        }
        val mag = if (n == 3) cbrt(abs(value)) else abs(value).pow(1.0 / n.toDouble())
        val signed = if (value < 0.0) -mag else mag
        return ensureFinite(signed, "Root")
    }

    /**
     * Computes `a^(m/n) = ⁿ√(aᵐ)` safely with exact odd-root negative-base handling
     * and zero-base negative-exponent checks.
     */
    fun rationalPower(a: Double, m: Int, n: Int): Double {
        require(n >= 1) { "Root index n must be a positive integer (n ≥ 1)." }
        if (a == 0.0) {
            if (m < 0) throw IllegalArgumentException("0 cannot be raised to a negative exponent (division by zero).")
            if (m == 0) throw IllegalArgumentException("0⁰ is indeterminate.")
            return 0.0
        }
        // Reduce m/n by gcd in Long so e.g. (-8)^(2/6) = (-8)^(1/3) = -2 and Int.MIN_VALUE never overflows
        val mL = m.toLong()
        val nL = n.toLong()
        val g = gcdExact(abs(mL).toBigInteger(), nL.toBigInteger()).toLong()
        val rm = mL / g
        val rn = nL / g
        if (rm == 0L) return 1.0
        if (a < 0.0 && rn % 2L == 0L) {
            throw IllegalArgumentException("Even root of a negative base is not a real number.")
        }
        // Evaluate root first to reduce intermediate overflow: (sign * |a|^(1/rn))^rm
        val absRoot = if (rn == 3L) cbrt(abs(a)) else abs(a).pow(1.0 / rn.toDouble())
        val signedRoot = if (a < 0.0) -absRoot else absRoot
        val result = if (rm < 0L) {
            val absRm = -rm
            val posPow = absRoot.pow(absRm.toDouble())
            if (!posPow.isFinite() || posPow == 0.0) throw ArithmeticException("Result exceeds numeric range.")
            val sign = if (signedRoot < 0.0 && absRm % 2L != 0L) -1.0 else 1.0
            sign / posPow
        } else {
            val posPow = absRoot.pow(rm.toDouble())
            val sign = if (signedRoot < 0.0 && rm % 2L != 0L) -1.0 else 1.0
            sign * posPow
        }
        return ensureFinite(result, "Power")
    }

    /**
     * Overflow- and underflow-safe harmonic mean of two non-zero values: `2ab / (a + b)`.
     * Scales by `max(|a|, |b|)` so inputs near `Double.MIN_VALUE` (e.g. `1e-308`) or
     * `Double.MAX_VALUE` do not spuriously underflow to `0.0` or overflow to `Infinity`.
     */
    fun harmonicMean2(a: Double, b: Double): Double {
        val scale = maxOf(abs(a), abs(b))
        if (scale == 0.0) throw IllegalArgumentException("Harmonic mean is undefined when inputs are zero.")
        val sa = a / scale
        val sb = b / scale
        val denom = sa + sb
        if (denom == 0.0) throw IllegalArgumentException("Harmonic mean is undefined when a + b = 0.")
        val scaledResult = (2.0 * sa * sb) / denom
        return ensureFinite(scaledResult * scale, "Harmonic mean")
    }

    /**
     * Lanczos approximation for ln(Γ(x)), accurate to ~14 significant digits for x > 0.
     * Used for stable log-space factorials, combinatorics, Binomial, and Poisson PMFs.
     */
    fun logGamma(x: Double): Double {
        require(x > 0.0) { "logGamma requires positive argument." }
        // Coefficients for g = 7, n = 9 (Paul Godfrey / Numerical Recipes)
        val p = doubleArrayOf(
            0.99999999999980993,
            676.5203681218851,
            -1259.1392167224028,
            771.32342877765313,
            -176.61502916214059,
            12.507343278686905,
            -0.13857109526572012,
            9.9843695780195716e-6,
            1.5056327351493116e-7
        )
        if (x < 0.5) {
            return ln(PI / sin(PI * x)) - logGamma(1.0 - x)
        }
        val shifted = x - 1.0
        var a = p[0]
        val t = shifted + 7.5
        for (i in 1 until p.size) {
            a += p[i] / (shifted + i)
        }
        return 0.5 * ln(2.0 * PI) + (shifted + 0.5) * ln(t) - t + ln(a)
    }

    /** Stable ln(n!) for non-negative integers without overflow. */
    fun logFactorial(n: Int): Double {
        require(n >= 0) { "Factorial requires a non-negative integer." }
        return if (n <= 1) 0.0 else logGamma(n + 1.0)
    }

    /** Exact BigInteger factorial up to [MAX_EXACT_FACTORIAL_N]. */
    fun exactFactorial(n: Int): BigInteger {
        require(n in 0..MAX_EXACT_FACTORIAL_N) { "Exact factorial supported for 0 ≤ n ≤ $MAX_EXACT_FACTORIAL_N." }
        var acc = BigInteger.ONE
        for (i in 2..n) {
            acc = acc.multiply(BigInteger.valueOf(i.toLong()))
        }
        return acc
    }

    /** Exact Euclidean GCD on non-negative BigIntegers. */
    fun gcdExact(a: BigInteger, b: BigInteger): BigInteger {
        var x = a.abs()
        var y = b.abs()
        while (y != BigInteger.ZERO) {
            val r = x.remainder(y)
            x = y
            y = r
        }
        return x
    }

    /** Overflow-safe LCM via `(a / gcd(a, b)) * b`. */
    fun lcmExact(a: BigInteger, b: BigInteger): BigInteger {
        if (a == BigInteger.ZERO || b == BigInteger.ZERO) return BigInteger.ZERO
        val g = gcdExact(a, b)
        return a.abs().divide(g).multiply(b.abs())
    }

    /** Exact BigInteger permutations P(n, r) = n * (n - 1) * ... * (n - r + 1). */
    fun permutationsExact(n: Long, r: Long): BigInteger {
        require(n >= 0 && r >= 0 && r <= n) { "Requires integers with 0 ≤ r ≤ n." }
        if (r == 0L) return BigInteger.ONE
        require(r <= 2000L) { "Exact permutation listing capped at r ≤ 2000; use log-space for larger ranges." }
        var acc = BigInteger.ONE
        var k = 0L
        while (k < r) {
            acc = acc.multiply(BigInteger.valueOf(n - k))
            k++
        }
        return acc
    }

    /** Exact BigInteger combinations C(n, r) using symmetry and exact division. */
    fun combinationsExact(n: Long, r: Long): BigInteger {
        require(n >= 0 && r >= 0 && r <= n) { "Requires integers with 0 ≤ r ≤ n." }
        val k = minOf(r, n - r)
        if (k == 0L) return BigInteger.ONE
        require(k <= 2000L) { "Exact combination capped at min(r, n - r) ≤ 2000." }
        var acc = BigInteger.ONE
        var i = 1L
        while (i <= k) {
            acc = acc.multiply(BigInteger.valueOf(n - k + i)).divide(BigInteger.valueOf(i))
            i++
        }
        return acc
    }

    /** Stable ln(C(n, k)) for arbitrarily large non-negative integers. */
    fun logCombinations(n: Int, k: Int): Double {
        require(n >= 0 && k >= 0 && k <= n) { "Requires 0 ≤ k ≤ n." }
        if (k == 0 || k == n) return 0.0
        return logFactorial(n) - logFactorial(k) - logFactorial(n - k)
    }

    /**
     * Overflow-free Binomial PMF `P(X = k) = C(n, k) * p^k * (1 - p)^(n - k)` evaluated in log-space.
     */
    fun binomialPmf(n: Int, k: Int, p: Double): Double {
        require(n >= 0) { "Number of trials n must be a non-negative integer." }
        require(k in 0..n) { "Successes k must satisfy 0 ≤ k ≤ n." }
        require(p in 0.0..1.0) { "Probability p must satisfy 0 ≤ p ≤ 1." }
        if (p == 0.0) return if (k == 0) 1.0 else 0.0
        if (p == 1.0) return if (k == n) 1.0 else 0.0
        val logP = logCombinations(n, k) + k * ln(p) + (n - k) * Math.log1p(-p)
        val result = exp(logP)
        return ensureFinite(result.coerceIn(0.0, 1.0), "Binomial probability")
    }

    /**
     * Overflow-free Poisson PMF `P(X = k) = λ^k * e^(-λ) / k!` evaluated in log-space.
     */
    fun poissonPmf(lambda: Double, k: Int): Double {
        require(lambda > 0.0) { "Rate parameter λ must be strictly positive (λ > 0)." }
        require(k >= 0) { "Event count k must be a non-negative integer." }
        val logP = k * ln(lambda) - lambda - logFactorial(k)
        val result = exp(logP)
        return ensureFinite(result.coerceIn(0.0, 1.0), "Poisson probability")
    }

    /** Exact closed-form sums using BigInteger to eliminate Long overflow. */
    fun sumNaturalExact(n: BigInteger): BigInteger = n.multiply(n.add(BigInteger.ONE)).divide(BigInteger.valueOf(2))

    fun sumSquaresExact(n: BigInteger): BigInteger =
        n.multiply(n.add(BigInteger.ONE)).multiply(n.multiply(BigInteger.valueOf(2)).add(BigInteger.ONE))
            .divide(BigInteger.valueOf(6))

    fun sumCubesExact(n: BigInteger): BigInteger {
        val tri = sumNaturalExact(n)
        return tri.multiply(tri)
    }

    /** Welford's online algorithm for mean, population variance, sample variance, and sample SD. */
    data class DescriptiveStats(
        val count: Int,
        val mean: Double,
        val m2: Double,
        val popVariance: Double,
        val sampleVariance: Double?,
        val sampleStdDev: Double?
    )

    fun welfordStats(values: List<Double>): DescriptiveStats {
        require(values.isNotEmpty()) { "Enter at least one data value." }
        var count = 0
        var mean = 0.0
        var m2 = 0.0
        for (x in values) {
            count++
            val delta = x - mean
            mean += delta / count
            val delta2 = x - mean
            m2 += delta * delta2
        }
        val popVar = (m2 / count).coerceAtLeast(0.0)
        val sampleVar = if (count > 1) (m2 / (count - 1)).coerceAtLeast(0.0) else null
        val sampleSd = sampleVar?.let { sqrt(it) }
        return DescriptiveStats(
            count = count,
            mean = ensureFinite(mean, "Mean"),
            m2 = ensureFinite(m2, "Sum of squared deviations"),
            popVariance = ensureFinite(popVar, "Population variance"),
            sampleVariance = sampleVar?.let { ensureFinite(it, "Sample variance") },
            sampleStdDev = sampleSd?.let { ensureFinite(it, "Sample standard deviation") }
        )
    }

    /** Numerically stable Kahan sorted Heron's formula avoiding cancellation on thin triangles. */
    fun heronAreaStable(a: Double, b: Double, c: Double): Double {
        require(a > 0.0 && b > 0.0 && c > 0.0) { "All triangle sides must be positive." }
        val sorted = doubleArrayOf(a, b, c).also { it.sortDescending() }
        val s1 = sorted[0]
        val s2 = sorted[1]
        val s3 = sorted[2]
        if (s2 + s3 <= s1) {
            throw IllegalArgumentException("Triangle inequality violated: the sum of any two sides must exceed the third side.")
        }
        val term1 = s1 + (s2 + s3)
        val term2 = s3 - (s1 - s2)
        val term3 = s3 + (s1 - s2)
        val term4 = s1 + (s2 - s3)
        val product = term1 * term2 * term3 * term4
        if (product <= 0.0) {
            throw IllegalArgumentException("Triangle inequality violated or degenerate triangle.")
        }
        return ensureFinite(0.25 * sqrt(product), "Triangle area")
    }

    /** Result of solving ax² + bx + c = 0. */
    sealed class QuadraticSolution {
        data class TwoReal(val x1: Double, val x2: Double, val discriminant: Double) : QuadraticSolution()
        data class RepeatedReal(val x: Double, val discriminant: Double) : QuadraticSolution()
        data class ComplexConjugate(val realPart: Double, val imagPart: Double, val discriminant: Double) : QuadraticSolution()
    }

    /**
     * Numerically stable Citardauq-style quadratic solver preventing catastrophic cancellation
     * when `b² >> 4ac`.
     */
    fun solveQuadraticStable(a: Double, b: Double, c: Double): QuadraticSolution {
        require(a != 0.0) { "Coefficient a cannot be zero for a quadratic equation (use linear equation bx + c = 0)." }
        val disc = b * b - 4.0 * a * c
        ensureFinite(disc, "Discriminant")
        // Scale-aware tolerance for numerically zero discriminant
        val scale = maxOf(abs(b * b), abs(4.0 * a * c), 1.0)
        return when {
            abs(disc) <= 1e-14 * scale && disc <= 0.0 || disc == 0.0 -> {
                val root = ensureFinite(-b / (2.0 * a), "Root")
                QuadraticSolution.RepeatedReal(root, 0.0)
            }
            disc > 0.0 -> {
                val sqrtD = sqrt(disc)
                val q = if (b >= 0.0) -0.5 * (b + sqrtD) else -0.5 * (b - sqrtD)
                val r1 = if (q != 0.0) q / a else 0.0
                val r2 = if (q != 0.0) c / q else (-b / a)
                val lo = minOf(ensureFinite(r1, "Root 1"), ensureFinite(r2, "Root 2"))
                val hi = maxOf(r1, r2)
                QuadraticSolution.TwoReal(lo, hi, disc)
            }
            else -> {
                val real = ensureFinite(-b / (2.0 * a), "Real part")
                val imag = ensureFinite(sqrt(-disc) / (2.0 * abs(a)), "Imaginary part")
                QuadraticSolution.ComplexConjugate(real, imag, disc)
            }
        }
    }

    fun toRadians(value: Double, unit: AngleUnit): Double = when (unit) {
        AngleUnit.DEG -> value * (PI / 180.0)
        AngleUnit.RAD -> value
    }

    fun fromRadians(rad: Double, unit: AngleUnit): Double = when (unit) {
        AngleUnit.DEG -> rad * (180.0 / PI)
        AngleUnit.RAD -> rad
    }

    fun isTanSingular(value: Double, unit: AngleUnit): Boolean {
        return when (unit) {
            AngleUnit.DEG -> {
                val mod = ((value % 180.0) + 180.0) % 180.0
                abs(mod - 90.0) < 1e-9
            }
            AngleUnit.RAD -> {
                val mod = ((value % PI) + PI) % PI
                abs(mod - PI / 2.0) < 1e-9
            }
        }
    }

    fun sinSafe(value: Double, unit: AngleUnit): Double {
        if (unit == AngleUnit.DEG) {
            val mod = ((value % 360.0) + 360.0) % 360.0
            if (abs(mod) < 1e-12 || abs(mod - 180.0) < 1e-12 || abs(mod - 360.0) < 1e-12) return 0.0
            if (abs(mod - 90.0) < 1e-12) return 1.0
            if (abs(mod - 270.0) < 1e-12) return -1.0
        }
        return sin(toRadians(value, unit))
    }

    fun cosSafe(value: Double, unit: AngleUnit): Double {
        if (unit == AngleUnit.DEG) {
            val mod = ((value % 360.0) + 360.0) % 360.0
            if (abs(mod - 90.0) < 1e-12 || abs(mod - 270.0) < 1e-12) return 0.0
            if (abs(mod) < 1e-12 || abs(mod - 360.0) < 1e-12) return 1.0
            if (abs(mod - 180.0) < 1e-12) return -1.0
        }
        return cos(toRadians(value, unit))
    }

    fun tanSafe(value: Double, unit: AngleUnit): Double {
        if (isTanSingular(value, unit)) {
            val detail = if (unit == AngleUnit.DEG) "90° + 180°·k" else "π/2 + k·π"
            throw IllegalArgumentException("tan(θ) is undefined at odd multiples of $detail.")
        }
        return ensureFinite(kotlin.math.tan(toRadians(value, unit)), "tan(θ)")
    }

    /** Clamps floating-point drift strictly near ±1 for inverse trig arguments. */
    fun clampUnitIntervalOrThrow(value: Double, tolerance: Double = 1e-12, label: String = "Argument"): Double {
        if (value in -1.0..1.0) return value
        if (value > 1.0 && value <= 1.0 + tolerance) return 1.0
        if (value < -1.0 && value >= -1.0 - tolerance) return -1.0
        throw IllegalArgumentException("$label ($value) is outside [-1, 1]; no real angle exists.")
    }

    /** Clean presentation formatter that never outputs raw NaN or Infinity. */
    fun formatDouble(value: Double): String {
        if (!value.isFinite()) return if (value.isNaN()) "Undefined" else "Out of range"
        val cleaned = if (value == -0.0 || abs(value) == 0.0) 0.0 else value
        if (cleaned == 0.0) return "0"
        val absVal = abs(cleaned)
        return if (absVal >= 1e10 || absVal < 1e-5) {
            DecimalFormat("0.######E0", usSymbols).format(cleaned)
        } else {
            val df = DecimalFormat("#,##0.########", usSymbols)
            df.isGroupingUsed = false
            df.format(cleaned)
        }
    }

    fun formatComplex(real: Double, imag: Double): String {
        val r = if (abs(real) < 1e-12) 0.0 else real
        val im = if (abs(imag) < 1e-12) 0.0 else imag
        if (im == 0.0) return formatDouble(r)
        val imStr = if (abs(abs(im) - 1.0) < 1e-12) "i" else "${formatDouble(abs(im))}i"
        return if (r == 0.0) {
            if (im < 0) "-$imStr" else imStr
        } else {
            val sign = if (im < 0) " - " else " + "
            "${formatDouble(r)}$sign$imStr"
        }
    }
}
