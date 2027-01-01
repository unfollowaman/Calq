package com.example.calculator

import com.example.ui.components.KeyPressFeedbackState
import com.example.ui.components.computeDottedSurfaceGeometry
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import kotlin.math.abs

class Phase3KeypadAndRenderingTest {

    @Test
    fun computeDottedSurfaceGeometry_producesSymmetricCenteredGridMatchingExactSpacing() {
        val geom = computeDottedSurfaceGeometry(
            widthPx = 400f,
            heightPx = 200f,
            dotDiameterPx = 4f,
            spacingDpPx = 56f,
            edgePaddingPx = 32f
        )

        // usableWidth = 400 - 64 = 336 -> cols = (336 / 56).toInt() + 1 = 7
        // usableHeight = 200 - 64 = 136 -> rows = (136 / 56).toInt() + 1 = 3
        assertEquals(7, geom.cols)
        assertEquals(3, geom.rows)
        assertEquals(21, geom.points.size)
        assertEquals(4f, geom.strokeWidthPx, 0.001f)
        assertEquals(56f, geom.spacingPx, 0.001f)

        val first = geom.points.first()
        val last = geom.points.last()
        // Horizontal and vertical symmetry around canvas center
        assertEquals(first.x, 400f - last.x, 0.001f)
        assertEquals(first.y, 200f - last.y, 0.001f)

        // Row-major order and exact spacing increments
        var index = 0
        for (r in 0 until geom.rows) {
            for (c in 0 until geom.cols) {
                val p = geom.points[index++]
                assertEquals(geom.startX + c * geom.spacingPx, p.x, 0.001f)
                assertEquals(geom.startY + r * geom.spacingPx, p.y, 0.001f)
            }
        }
    }

    @Test
    fun computeDottedSurfaceGeometry_clampsMinimumSpacingAndHandlesDegenerateBounds() {
        // dotDiameter = 10 -> radius = 5 -> min spacing = radius * 4 = 20
        val clamped = computeDottedSurfaceGeometry(
            widthPx = 100f,
            heightPx = 100f,
            dotDiameterPx = 10f,
            spacingDpPx = 6f,
            edgePaddingPx = 10f
        )
        assertEquals(20f, clamped.spacingPx, 0.001f)
        assertEquals(5, clamped.cols) // (80 / 20) + 1 = 5
        assertEquals(5, clamped.rows)
        assertEquals(25, clamped.points.size)

        // Zero-usable boundary still centers 1x1 dot cleanly
        val singleDot = computeDottedSurfaceGeometry(
            widthPx = 32f,
            heightPx = 32f,
            dotDiameterPx = 4f,
            spacingDpPx = 28f,
            edgePaddingPx = 16f
        )
        assertEquals(1, singleDot.cols)
        assertEquals(1, singleDot.rows)
        assertEquals(1, singleDot.points.size)
        assertEquals(16f, singleDot.points.first().x, 0.001f)
        assertEquals(16f, singleDot.points.first().y, 0.001f)

        // Undersized / non-finite bounds yield empty points safely
        listOf(
            computeDottedSurfaceGeometry(0f, 0f, 4f, 28f, 16f),
            computeDottedSurfaceGeometry(20f, 100f, 4f, 28f, 16f),
            computeDottedSurfaceGeometry(Float.NaN, 100f, 4f, 28f, 16f),
            computeDottedSurfaceGeometry(100f, Float.POSITIVE_INFINITY, 4f, 28f, 16f)
        ).forEach { degenerate ->
            assertTrue(degenerate.points.isEmpty())
            assertEquals(0, degenerate.cols)
            assertEquals(0, degenerate.rows)
        }
    }

    @Test
    fun keyPressFeedbackState_reducedMotionSnapsBgAndZeroesScaleImmediately() = runTest {
        val state = KeyPressFeedbackState()
        assertEquals(0f, state.bgProgress, 0.0001f)
        assertEquals(0f, state.scaleProgress, 0.0001f)

        state.animateTo(pressed = true, reducedMotion = true)
        assertEquals(1f, state.bgProgress, 0.0001f)
        assertEquals(0f, state.scaleProgress, 0.0001f)

        state.animateTo(pressed = false, reducedMotion = true)
        assertEquals(0f, state.bgProgress, 0.0001f)
        assertEquals(0f, state.scaleProgress, 0.0001f)

        state.snapTo(pressed = true)
        assertEquals(1f, state.bgProgress, 0.0001f)
        assertTrue(abs(state.scaleProgress) < 0.0001f)
    }
}
