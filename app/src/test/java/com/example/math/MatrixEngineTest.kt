package com.example.math

import com.example.math.MatrixData
import com.example.math.MatrixEngine
import com.example.math.MatrixOperation
import com.example.math.MatrixResult
import com.example.viewmodel.MatrixViewModel
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class MatrixEngineTest {

    @Test
    fun addition_and_subtraction_2x2_exact() {
        val a = MatrixData(2, 2, listOf(listOf(1.0, 2.0), listOf(3.0, 4.0)))
        val b = MatrixData(2, 2, listOf(listOf(5.0, 6.0), listOf(7.0, 8.0)))

        val sum = MatrixEngine.add(a, b) as MatrixResult.MatrixOutput
        assertEquals(listOf(listOf(6.0, 8.0), listOf(10.0, 12.0)), sum.matrix.values)

        val diff = MatrixEngine.subtract(b, a) as MatrixResult.MatrixOutput
        assertEquals(listOf(listOf(4.0, 4.0), listOf(4.0, 4.0)), diff.matrix.values)
    }

    @Test
    fun addition_dimension_mismatch_returns_error() {
        val a = MatrixData(2, 2, listOf(listOf(1.0, 2.0), listOf(3.0, 4.0)))
        val b = MatrixData(2, 3, listOf(listOf(1.0, 2.0, 3.0), listOf(4.0, 5.0, 6.0)))

        val result = MatrixEngine.add(a, b)
        assertTrue(result is MatrixResult.Error)
    }

    @Test
    fun multiplication_rectangular_2x3_by_3x2() {
        val a = MatrixData(2, 3, listOf(listOf(1.0, 2.0, 3.0), listOf(4.0, 5.0, 6.0)))
        val b = MatrixData(3, 2, listOf(listOf(7.0, 8.0), listOf(9.0, 10.0), listOf(11.0, 12.0)))

        val product = MatrixEngine.multiply(a, b) as MatrixResult.MatrixOutput
        assertEquals(2, product.matrix.rows)
        assertEquals(2, product.matrix.cols)
        assertEquals(listOf(listOf(58.0, 64.0), listOf(139.0, 154.0)), product.matrix.values)
    }

    @Test
    fun multiplication_incompatible_dimensions_returns_error() {
        val a = MatrixData(2, 2, listOf(listOf(1.0, 2.0), listOf(3.0, 4.0)))
        val b = MatrixData(3, 2, listOf(listOf(1.0, 2.0), listOf(3.0, 4.0), listOf(5.0, 6.0)))

        val result = MatrixEngine.multiply(a, b)
        assertTrue(result is MatrixResult.Error)
    }

    @Test
    fun scalar_multiply_and_transpose() {
        val a = MatrixData(2, 3, listOf(listOf(1.0, -2.0, 3.0), listOf(4.0, 0.0, -5.0)))

        val scaled = MatrixEngine.scalarMultiply(a, 3.0) as MatrixResult.MatrixOutput
        assertEquals(listOf(listOf(3.0, -6.0, 9.0), listOf(12.0, 0.0, -15.0)), scaled.matrix.values)

        val transposed = MatrixEngine.transpose(a) as MatrixResult.MatrixOutput
        assertEquals(3, transposed.matrix.rows)
        assertEquals(2, transposed.matrix.cols)
        assertEquals(listOf(listOf(1.0, 4.0), listOf(-2.0, 0.0), listOf(3.0, -5.0)), transposed.matrix.values)
    }

    @Test
    fun determinant_2x2_3x3_and_4x4() {
        val m2 = MatrixData(2, 2, listOf(listOf(4.0, 6.0), listOf(3.0, 8.0)))
        val d2 = MatrixEngine.determinant(m2) as MatrixResult.ScalarOutput
        assertEquals(14.0, d2.value, 1e-9)

        val m3 = MatrixData(
            3, 3,
            listOf(
                listOf(6.0, 1.0, 1.0),
                listOf(4.0, -2.0, 5.0),
                listOf(2.0, 8.0, 7.0)
            )
        )
        val d3 = MatrixEngine.determinant(m3) as MatrixResult.ScalarOutput
        assertEquals(-306.0, d3.value, 1e-9)

        val m4 = MatrixData(
            4, 4,
            listOf(
                listOf(1.0, 0.0, 2.0, -1.0),
                listOf(3.0, 0.0, 0.0, 5.0),
                listOf(2.0, 1.0, 4.0, -3.0),
                listOf(1.0, 0.0, 5.0, 0.0)
            )
        )
        val d4 = MatrixEngine.determinant(m4) as MatrixResult.ScalarOutput
        assertEquals(30.0, d4.value, 1e-9)
    }

    @Test
    fun inverse_2x2_and_3x3_multiply_back_to_identity() {
        val m2 = MatrixData(2, 2, listOf(listOf(2.0, 1.0), listOf(5.0, 3.0)))
        val inv2 = (MatrixEngine.inverse(m2) as MatrixResult.MatrixOutput).matrix
        assertEquals(listOf(listOf(3.0, -1.0), listOf(-5.0, 2.0)), inv2.values)

        val m3 = MatrixData(
            3, 3,
            listOf(
                listOf(1.0, 2.0, 3.0),
                listOf(0.0, 1.0, 4.0),
                listOf(5.0, 6.0, 0.0)
            )
        )
        val inv3 = (MatrixEngine.inverse(m3) as MatrixResult.MatrixOutput).matrix
        val check = (MatrixEngine.multiply(m3, inv3) as MatrixResult.MatrixOutput).matrix
        val identity3 = MatrixData.identity(3)
        for (r in 0 until 3) {
            for (c in 0 until 3) {
                assertEquals(identity3[r, c], check[r, c], 1e-6)
            }
        }
    }

    @Test
    fun singular_matrix_inverse_returns_clear_error() {
        val singular = MatrixData(2, 2, listOf(listOf(2.0, 4.0), listOf(1.0, 2.0)))
        val det = MatrixEngine.determinant(singular) as MatrixResult.ScalarOutput
        assertEquals(0.0, det.value, 1e-9)

        val inv = MatrixEngine.inverse(singular)
        assertTrue(inv is MatrixResult.Error)
        assertTrue((inv as MatrixResult.Error).message.contains("singular", ignoreCase = true))
    }

    @Test
    fun non_square_determinant_and_inverse_return_error() {
        val rect = MatrixData(2, 3, listOf(listOf(1.0, 2.0, 3.0), listOf(4.0, 5.0, 6.0)))
        assertTrue(MatrixEngine.determinant(rect) is MatrixResult.Error)
        assertTrue(MatrixEngine.inverse(rect) is MatrixResult.Error)
    }

    @Test
    fun matrix_view_model_handles_validation_and_computation() {
        val vm = MatrixViewModel()
        vm.selectOperation(MatrixOperation.DETERMINANT)
        vm.compute()
        val det = vm.uiState.value.result as MatrixResult.ScalarOutput
        // Default Matrix A is [[2, 1], [5, 3]] -> det = 1
        assertEquals(1.0, det.value, 1e-9)

        vm.updateCell(isMatrixA = true, row = 0, col = 0, value = "abc")
        vm.compute()
        assertTrue(vm.uiState.value.result is MatrixResult.Error)
    }

    @Test
    fun small_magnitude_determinant_and_inverse_are_not_zeroed_out() {
        val tiny = MatrixData(2, 2, listOf(listOf(1e-6, 0.0), listOf(0.0, 1e-6)))

        val det = MatrixEngine.determinant(tiny)
        assertTrue("Expected ScalarOutput, got $det", det is MatrixResult.ScalarOutput)
        assertEquals(1e-12, (det as MatrixResult.ScalarOutput).value, 1e-22)

        val invRes = MatrixEngine.inverse(tiny)
        assertTrue("Expected MatrixOutput for non-singular tiny matrix, got $invRes", invRes is MatrixResult.MatrixOutput)
        val inv = (invRes as MatrixResult.MatrixOutput).matrix
        assertEquals(1e6, inv[0, 0], 1e-3)
        assertEquals(0.0, inv[0, 1], 1e-12)
        assertEquals(0.0, inv[1, 0], 1e-12)
        assertEquals(1e6, inv[1, 1], 1e-3)

        val prod = (MatrixEngine.multiply(tiny, inv) as MatrixResult.MatrixOutput).matrix
        assertEquals(1.0, prod[0, 0], 1e-9)
        assertEquals(0.0, prod[0, 1], 1e-9)
        assertEquals(0.0, prod[1, 0], 1e-9)
        assertEquals(1.0, prod[1, 1], 1e-9)
    }

    @Test
    fun negative_matrix_entries_and_negative_scalar_work_in_viewmodel() {
        val vm = MatrixViewModel()
        vm.selectOperation(MatrixOperation.SCALAR_MULTIPLY)
        vm.updateCell(isMatrixA = true, row = 0, col = 0, value = "-3.5")
        vm.updateCell(isMatrixA = true, row = 0, col = 1, value = "−2")
        vm.onScalarChanged("-4")
        vm.compute()

        val output = vm.uiState.value.result as MatrixResult.MatrixOutput
        assertEquals(14.0, output.matrix[0, 0], 1e-9)
        assertEquals(8.0, output.matrix[0, 1], 1e-9)
    }

    @Test
    fun rank_deficient_3x3_matrix_detected_as_singular() {
        val rank2 = MatrixData(
            3, 3,
            listOf(
                listOf(1.0, 2.0, 3.0),
                listOf(4.0, 5.0, 6.0),
                listOf(7.0, 8.0, 9.0)
            )
        )
        val det = MatrixEngine.determinant(rank2) as MatrixResult.ScalarOutput
        assertEquals(0.0, det.value, 1e-12)
        assertTrue(MatrixEngine.inverse(rank2) is MatrixResult.Error)
    }
}
