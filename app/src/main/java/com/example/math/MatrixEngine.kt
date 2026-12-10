package com.example.math

import java.math.BigDecimal
import java.math.MathContext
import java.math.RoundingMode
import kotlin.math.abs
import kotlin.math.max

enum class MatrixOperation(
    val symbol: String,
    val label: String,
    val requiresMatrixB: Boolean,
    val requiresScalar: Boolean
) {
    ADD("A + B", "Add", requiresMatrixB = true, requiresScalar = false),
    SUBTRACT("A − B", "Subtract", requiresMatrixB = true, requiresScalar = false),
    MULTIPLY("A × B", "Multiply", requiresMatrixB = true, requiresScalar = false),
    SCALAR_MULTIPLY("k · A", "Scalar × A", requiresMatrixB = false, requiresScalar = true),
    TRANSPOSE("Aᵀ", "Transpose", requiresMatrixB = false, requiresScalar = false),
    DETERMINANT("det(A)", "Determinant", requiresMatrixB = false, requiresScalar = false),
    INVERSE("A⁻¹", "Inverse", requiresMatrixB = false, requiresScalar = false)
}

data class MatrixData(
    val rows: Int,
    val cols: Int,
    val values: List<List<Double>>
) {
    init {
        require(rows in MIN_SIZE..MAX_SIZE) { "Rows must be between $MIN_SIZE and $MAX_SIZE" }
        require(cols in MIN_SIZE..MAX_SIZE) { "Columns must be between $MIN_SIZE and $MAX_SIZE" }
        require(values.size == rows && values.all { it.size == cols }) {
            "Matrix values must match dimensions ${rows}x$cols"
        }
    }

    operator fun get(row: Int, col: Int): Double = values[row][col]

    val isSquare: Boolean get() = rows == cols

    companion object {
        const val MIN_SIZE = 2
        const val MAX_SIZE = 4

        fun zero(rows: Int, cols: Int): MatrixData = MatrixData(
            rows = rows,
            cols = cols,
            values = List(rows) { List(cols) { 0.0 } }
        )

        fun identity(size: Int): MatrixData = MatrixData(
            rows = size,
            cols = size,
            values = List(size) { r -> List(size) { c -> if (r == c) 1.0 else 0.0 } }
        )
    }
}

sealed class MatrixResult {
    data class MatrixOutput(val matrix: MatrixData) : MatrixResult()
    data class ScalarOutput(val value: Double) : MatrixResult()
    data class Error(val message: String) : MatrixResult()
}

/**
 * Pure-Kotlin offline matrix algebra engine supporting 2x2 through 4x4 matrices.
 */
object MatrixEngine {

    private const val RELATIVE_PIVOT_EPSILON = 1e-12
    private const val RELATIVE_RESIDUAL_EPSILON = 1e-11
    private const val ABSOLUTE_UNDERFLOW_FLOOR = 1e-300
    private val SIG_FIGS_CONTEXT = MathContext(12, RoundingMode.HALF_UP)

    fun execute(
        operation: MatrixOperation,
        matrixA: MatrixData,
        matrixB: MatrixData? = null,
        scalar: Double? = null
    ): MatrixResult {
        return when (operation) {
            MatrixOperation.ADD -> {
                val b = matrixB ?: return MatrixResult.Error("Matrix B is required for addition.")
                add(matrixA, b)
            }
            MatrixOperation.SUBTRACT -> {
                val b = matrixB ?: return MatrixResult.Error("Matrix B is required for subtraction.")
                subtract(matrixA, b)
            }
            MatrixOperation.MULTIPLY -> {
                val b = matrixB ?: return MatrixResult.Error("Matrix B is required for multiplication.")
                multiply(matrixA, b)
            }
            MatrixOperation.SCALAR_MULTIPLY -> {
                val k = scalar ?: return MatrixResult.Error("Scalar k is required.")
                scalarMultiply(matrixA, k)
            }
            MatrixOperation.TRANSPOSE -> transpose(matrixA)
            MatrixOperation.DETERMINANT -> determinant(matrixA)
            MatrixOperation.INVERSE -> inverse(matrixA)
        }
    }

    fun add(a: MatrixData, b: MatrixData): MatrixResult {
        if (a.rows != b.rows || a.cols != b.cols) {
            return MatrixResult.Error(
                "Addition requires matching dimensions: A is ${a.rows}×${a.cols}, B is ${b.rows}×${b.cols}."
            )
        }
        val out = List(a.rows) { r ->
            List(a.cols) { c ->
                val scale = max(abs(a[r, c]), abs(b[r, c]))
                cleanValue(a[r, c] + b[r, c], referenceScale = scale)
            }
        }
        return MatrixResult.MatrixOutput(MatrixData(a.rows, a.cols, out))
    }

    fun subtract(a: MatrixData, b: MatrixData): MatrixResult {
        if (a.rows != b.rows || a.cols != b.cols) {
            return MatrixResult.Error(
                "Subtraction requires matching dimensions: A is ${a.rows}×${a.cols}, B is ${b.rows}×${b.cols}."
            )
        }
        val out = List(a.rows) { r ->
            List(a.cols) { c ->
                val scale = max(abs(a[r, c]), abs(b[r, c]))
                cleanValue(a[r, c] - b[r, c], referenceScale = scale)
            }
        }
        return MatrixResult.MatrixOutput(MatrixData(a.rows, a.cols, out))
    }

    fun multiply(a: MatrixData, b: MatrixData): MatrixResult {
        if (a.cols != b.rows) {
            return MatrixResult.Error(
                "Multiplication requires columns of A (${a.cols}) to equal rows of B (${b.rows})."
            )
        }
        val out = List(a.rows) { r ->
            List(b.cols) { c ->
                var sum = 0.0
                var magnitudeScale = 0.0
                for (k in 0 until a.cols) {
                    val prod = a[r, k] * b[k, c]
                    sum += prod
                    magnitudeScale += abs(prod)
                }
                cleanValue(sum, referenceScale = magnitudeScale)
            }
        }
        return MatrixResult.MatrixOutput(MatrixData(a.rows, b.cols, out))
    }

    fun scalarMultiply(a: MatrixData, scalar: Double): MatrixResult {
        if (!scalar.isFinite()) {
            return MatrixResult.Error("Scalar must be a valid finite number.")
        }
        val out = List(a.rows) { r ->
            List(a.cols) { c -> cleanValue(a[r, c] * scalar) }
        }
        return MatrixResult.MatrixOutput(MatrixData(a.rows, a.cols, out))
    }

    fun transpose(a: MatrixData): MatrixResult {
        val out = List(a.cols) { r ->
            List(a.rows) { c -> cleanValue(a[c, r]) }
        }
        return MatrixResult.MatrixOutput(MatrixData(a.cols, a.rows, out))
    }

    /**
     * Computes determinant via Gaussian elimination with partial pivoting and scale-aware
     * singularity detection so well-conditioned small-magnitude matrices are not zeroed out.
     */
    fun determinant(a: MatrixData): MatrixResult {
        if (!a.isSquare) {
            return MatrixResult.Error(
                "Determinant requires a square matrix (current size is ${a.rows}×${a.cols})."
            )
        }
        val matrixNorm = maxAbsNorm(a)
        if (matrixNorm == 0.0) {
            return MatrixResult.ScalarOutput(0.0)
        }
        val pivotThreshold = (matrixNorm * RELATIVE_PIVOT_EPSILON).coerceAtLeast(ABSOLUTE_UNDERFLOW_FLOOR)

        val n = a.rows
        val work = Array(n) { r -> DoubleArray(n) { c -> a[r, c] } }
        var sign = 1.0

        for (col in 0 until n) {
            var pivotRow = col
            var maxAbs = abs(work[col][col])
            for (r in col + 1 until n) {
                val candidate = abs(work[r][col])
                if (candidate > maxAbs) {
                    maxAbs = candidate
                    pivotRow = r
                }
            }

            if (maxAbs < pivotThreshold) {
                return MatrixResult.ScalarOutput(0.0)
            }

            if (pivotRow != col) {
                val temp = work[col]
                work[col] = work[pivotRow]
                work[pivotRow] = temp
                sign = -sign
            }

            val pivot = work[col][col]
            for (r in col + 1 until n) {
                val factor = work[r][col] / pivot
                for (c in col until n) {
                    work[r][c] -= factor * work[col][c]
                }
            }
        }

        var det = sign
        for (i in 0 until n) {
            det *= work[i][i]
        }
        if (!det.isFinite()) {
            return MatrixResult.Error("Determinant overflowed numeric range.")
        }
        return MatrixResult.ScalarOutput(cleanValue(det))
    }

    /**
     * Computes matrix inverse via Gauss-Jordan elimination with partial pivoting on [A | I]
     * using scale-aware singularity detection and relative residual cleanup.
     */
    fun inverse(a: MatrixData): MatrixResult {
        if (!a.isSquare) {
            return MatrixResult.Error(
                "Inverse requires a square matrix (current size is ${a.rows}×${a.cols})."
            )
        }
        val matrixNorm = maxAbsNorm(a)
        if (matrixNorm == 0.0) {
            return MatrixResult.Error(
                "Matrix is singular (determinant is 0) and does not have an inverse."
            )
        }
        val pivotThreshold = (matrixNorm * RELATIVE_PIVOT_EPSILON).coerceAtLeast(ABSOLUTE_UNDERFLOW_FLOOR)

        val n = a.rows
        val aug = Array(n) { r ->
            DoubleArray(2 * n) { c ->
                if (c < n) a[r, c] else if (c - n == r) 1.0 else 0.0
            }
        }

        for (col in 0 until n) {
            var pivotRow = col
            var maxAbs = abs(aug[col][col])
            for (r in col + 1 until n) {
                val candidate = abs(aug[r][col])
                if (candidate > maxAbs) {
                    maxAbs = candidate
                    pivotRow = r
                }
            }

            if (maxAbs < pivotThreshold) {
                return MatrixResult.Error(
                    "Matrix is singular (determinant is 0) and does not have an inverse."
                )
            }

            if (pivotRow != col) {
                val temp = aug[col]
                aug[col] = aug[pivotRow]
                aug[pivotRow] = temp
            }

            val pivot = aug[col][col]
            for (c in 0 until 2 * n) {
                aug[col][c] /= pivot
            }

            for (r in 0 until n) {
                if (r == col) continue
                val factor = aug[r][col]
                if (factor != 0.0) {
                    for (c in 0 until 2 * n) {
                        aug[r][c] -= factor * aug[col][c]
                    }
                }
            }
        }

        var invNorm = 0.0
        for (r in 0 until n) {
            for (c in 0 until n) {
                val entry = aug[r][n + c]
                if (!entry.isFinite()) {
                    return MatrixResult.Error("Matrix is ill-conditioned; inverse overflowed numeric range.")
                }
                invNorm = max(invNorm, abs(entry))
            }
        }

        val inv = List(n) { r ->
            List(n) { c -> cleanValue(aug[r][n + c], referenceScale = invNorm) }
        }
        return MatrixResult.MatrixOutput(MatrixData(n, n, inv))
    }

    private fun maxAbsNorm(a: MatrixData): Double {
        var norm = 0.0
        for (r in 0 until a.rows) {
            for (c in 0 until a.cols) {
                norm = max(norm, abs(a[r, c]))
            }
        }
        return norm
    }

    /**
     * Rounds floating-point artifacts to 12 significant figures without destroying
     * legitimate small-magnitude results. When [referenceScale] > 0, residuals smaller
     * than [referenceScale] * [RELATIVE_RESIDUAL_EPSILON] are snapped to 0.0.
     */
    internal fun cleanValue(value: Double, referenceScale: Double = 0.0): Double {
        if (!value.isFinite()) return value
        if (value == 0.0) return 0.0
        if (referenceScale > 0.0 && abs(value) < referenceScale * RELATIVE_RESIDUAL_EPSILON) {
            return 0.0
        }
        val rounded = BigDecimal.valueOf(value)
            .round(SIG_FIGS_CONTEXT)
            .stripTrailingZeros()
            .toDouble()
        return if (rounded == 0.0) 0.0 else rounded
    }
}
