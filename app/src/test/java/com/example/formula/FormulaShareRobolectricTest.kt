package com.example.formula

import android.content.Context
import android.content.Intent
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import androidx.test.core.app.ApplicationProvider
import com.example.data.catalog.FormulaCatalog
import com.example.data.catalog.FormulaCategory
import com.example.data.catalog.FormulaEntry
import com.example.data.catalog.VariableDefinition
import com.example.formula.FormulaCalculationResult
import com.example.formula.FormulaSolverRegistry
import com.example.formula.share.FormulaCardPalette
import com.example.formula.share.FormulaCardRenderer
import com.example.formula.share.FormulaCardVariant
import com.example.formula.share.FormulaImageExporter
import com.example.formula.share.FormulaShareDataBuilder
import com.example.ui.formula.FormulaSharePreviewDialog
import com.example.ui.theme.CalqTheme
import com.example.viewmodel.FormulaCalculatorState
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode
import java.io.File
import java.io.FileOutputStream

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
@GraphicsMode(GraphicsMode.Mode.NATIVE)
class FormulaShareRobolectricTest {

    @get:Rule
    val composeRule = createComposeRule()

    private val context: Context
        get() = ApplicationProvider.getApplicationContext()

    @Test
    fun renderReferenceAndCalculatedCardsProduceExpectedDimensionsAndTheme() {
        val pyth = FormulaCatalog.allFormulas.first { it.id == "geo_pythagorean" }
        val refData = FormulaShareDataBuilder.build(pyth, null)

        val t0 = System.nanoTime()
        val refBmp = FormulaCardRenderer.render(context, refData)
        val refMs = (System.nanoTime() - t0) / 1_000_000.0
        assertEquals(FormulaCardRenderer.WIDTH_PX, refBmp.width)
        assertTrue(refBmp.height in FormulaCardRenderer.BASE_HEIGHT_PX..FormulaCardRenderer.MAX_HEIGHT_PX)
        assertEquals(FormulaCardPalette.BACKGROUND, refBmp.getPixel(5, 5))
        assertTrue("Card must contain distinct rendered colors", hasMultipleColors(refBmp))

        val calcState0 = FormulaCalculatorState.forFormula(pyth.id).let {
            it.copy(
                scalarInputs = it.scalarInputs + mapOf("leg_a" to "3", "leg_b" to "4"),
                inputUnits = it.inputUnits + mapOf("leg_a" to "cm", "leg_b" to "cm"),
                outputUnits = mapOf("hyp_c" to "cm")
            )
        }
        val calcRes = FormulaCalculatorState.evaluate(calcState0)
        assertTrue(calcRes is FormulaCalculationResult.Success)
        val calcData = FormulaShareDataBuilder.build(pyth, calcState0.copy(result = calcRes))

        val t1 = System.nanoTime()
        val calcBmp = FormulaCardRenderer.render(context, calcData)
        val calcMs = (System.nanoTime() - t1) / 1_000_000.0
        assertEquals(FormulaCardRenderer.WIDTH_PX, calcBmp.width)
        assertTrue(calcBmp.height in FormulaCardRenderer.BASE_HEIGHT_PX..FormulaCardRenderer.MAX_HEIGHT_PX)
        assertEquals(FormulaCardPalette.BACKGROUND, calcBmp.getPixel(5, 5))
        assertTrue("Calculated card must contain crimson accent pixels", hasAccentColor(calcBmp))

        println("PHASE5_BENCHMARK ref_ms=${"%.1f".format(refMs)} (${refBmp.width}x${refBmp.height}) calc_ms=${"%.1f".format(calcMs)} (${calcBmp.width}x${calcBmp.height})")

        // Export sample PNGs inside build/ for optional visual inspection
        val sampleDir = File("build/phase5_samples").apply { mkdirs() }
        saveSample(refBmp, File(sampleDir, "pythagorean_reference.png"))
        saveSample(calcBmp, File(sampleDir, "pythagorean_calculated.png"))

        // Also render quadratic complex-root calculated card & a reference-only calculus/trig card
        val quad = FormulaCatalog.allFormulas.first { it.id == "alg_quadratic" }
        val qState0 = FormulaCalculatorState.forFormula(quad.id).copy(
            scalarInputs = mapOf("coeff_a" to "1", "coeff_b" to "2", "coeff_c" to "5")
        )
        val qRes = FormulaCalculatorState.evaluate(qState0)
        val qBmp = FormulaCardRenderer.render(context, FormulaShareDataBuilder.build(quad, qState0.copy(result = qRes)))
        saveSample(qBmp, File(sampleDir, "quadratic_complex_calculated.png"))
        qBmp.recycle()

        val refOnly = FormulaCatalog.allFormulas.first { !FormulaSolverRegistry.isExecutable(it.id) }
        val roBmp = FormulaCardRenderer.render(context, FormulaShareDataBuilder.build(refOnly, null))
        saveSample(roBmp, File(sampleDir, "reference_only_sample.png"))
        roBmp.recycle()

        refBmp.recycle()
        calcBmp.recycle()
    }

    @Test
    fun all139CatalogFormulasRenderWithoutCrashOrInvalidDimensions() {
        assertEquals(139, FormulaCatalog.allFormulas.size)
        for (entry in FormulaCatalog.allFormulas) {
            val data = FormulaShareDataBuilder.build(entry, null)
            val bmp = FormulaCardRenderer.render(context, data)
            assertEquals("Width mismatch for ${entry.id}", FormulaCardRenderer.WIDTH_PX, bmp.width)
            assertTrue("Height out of bounds for ${entry.id}: ${bmp.height}", bmp.height in FormulaCardRenderer.BASE_HEIGHT_PX..FormulaCardRenderer.MAX_HEIGHT_PX)
            bmp.recycle()
        }
    }

    @Test
    fun extremeLongFormulaExpandsAdaptivelyWithoutCrash() {
        val manyVars = (1..14).map { VariableDefinition("v$it", "Detailed description of mathematical parameter number $it with extended notes.") }
        val extreme = FormulaEntry(
            id = "stress_card",
            name = "Extended Multivariate Statistical Estimator With Adaptive Card Height Verification",
            expression = "θ̂ = argmin_θ [ (1/N) ∑ᵢ₌₁ᴺ (yᵢ − β₀ − β₁xᵢ₁ − β₂xᵢ₂ − β₃xᵢ₃)² + λ ∑ⱼ₌₁ᵖ |βⱼ| ]",
            category = FormulaCategory.STATISTICS,
            variables = manyVars,
            explanation = "This stress-test formula validates adaptive height expansion, multi-line expression wrapping, and clean vertical spacing across fourteen variable definitions and multiple domain conditions without clipping or overlapping text.",
            units = "dimensionless or matching y units",
            conditions = listOf("N ≥ 1 sample observations", "λ ≥ 0 regularization weight", "Finite real-valued predictors"),
            specialCases = listOf("When λ = 0 this reduces to ordinary least squares.")
        )
        val bmp = FormulaCardRenderer.render(context, FormulaShareDataBuilder.build(extreme, null))
        assertEquals(FormulaCardRenderer.WIDTH_PX, bmp.width)
        assertTrue("Expected adaptive height > 1500 px, got ${bmp.height}", bmp.height > FormulaCardRenderer.BASE_HEIGHT_PX)
        assertTrue(bmp.height <= FormulaCardRenderer.MAX_HEIGHT_PX)
        bmp.recycle()
    }

    @Test
    fun writePngToCacheCreatesValidFileProviderUriAndPrunesStaleExports() = runBlocking {
        val pyth = FormulaCatalog.allFormulas.first { it.id == "geo_pythagorean" }
        val data = FormulaShareDataBuilder.build(pyth, null)
        val bmp = FormulaCardRenderer.render(context, data)

        val result = FormulaImageExporter.writePngToCache(context, bmp, data.suggestedFileName)
        assertTrue(result.isSuccess)
        val file = result.getOrThrow()
        assertTrue(file.exists() && file.length() > 1_000L)

        // Verify exported file decodes as valid PNG with identical dimensions
        val decoded = BitmapFactory.decodeFile(file.absolutePath)
        assertNotNull(decoded)
        assertEquals(bmp.width, decoded.width)
        assertEquals(bmp.height, decoded.height)
        decoded.recycle()

        // Verify FileProvider intent
        val chooser = FormulaImageExporter.createShareIntent(context, file, data.shareSubject)
        assertEquals(Intent.ACTION_CHOOSER, chooser.action)
        @Suppress("DEPRECATION")
        val target = chooser.getParcelableExtra<Intent>(Intent.EXTRA_INTENT)
        assertNotNull(target)
        assertEquals(Intent.ACTION_SEND, target!!.action)
        assertEquals("image/png", target.type)
        assertTrue((target.flags and Intent.FLAG_GRANT_READ_URI_PERMISSION) != 0)
        @Suppress("DEPRECATION")
        val uri = target.getParcelableExtra<android.net.Uri>(Intent.EXTRA_STREAM)
        assertNotNull(uri)
        assertEquals("content", uri!!.scheme)
        assertTrue(uri.authority!!.endsWith(".fileprovider"))

        // Verify cache pruning removes expired files and caps file count
        val testDir = File(context.cacheDir, "shared_formulas_prune_test").apply {
            deleteRecursively()
            mkdirs()
        }
        val now = 1_000_000_000L
        val oldFile = File(testDir, "old.png").apply {
            writeBytes(byteArrayOf(1))
            setLastModified(now - FormulaImageExporter.MAX_CACHE_AGE_MS - 5000L)
        }
        val freshFiles = (1..8).map { i ->
            File(testDir, "f$i.png").apply {
                writeBytes(byteArrayOf(1))
                setLastModified(now - (10 - i) * 1000L)
            }
        }
        FormulaImageExporter.pruneCache(testDir, nowMs = now, maxFiles = 4)
        assertFalse(oldFile.exists())
        val remaining = testDir.listFiles()?.filter { it.name.endsWith(".png") }.orEmpty()
        assertEquals(4, remaining.size)
        assertTrue(freshFiles.last().exists())
        testDir.deleteRecursively()

        bmp.recycle()
    }

    @Test
    fun previewDialogRendersControlsAndHandlesDarkThemeAndDismissal() {
        val pyth = FormulaCatalog.allFormulas.first { it.id == "geo_pythagorean" }
        val cardData = FormulaShareDataBuilder.build(pyth, null)
        assertEquals(FormulaCardVariant.REFERENCE, cardData.variant)
        var dismissed = false

        composeRule.setContent {
            CalqTheme(darkTheme = true) {
                FormulaSharePreviewDialog(
                    cardData = cardData,
                    onDismiss = { dismissed = true }
                )
            }
        }

        composeRule.onNodeWithTag("formula_share_preview_dialog").assertIsDisplayed()
        composeRule.onNodeWithTag("formula_share_variant_label").assertIsDisplayed()
        composeRule.onNodeWithTag("formula_save_image_button").assertIsDisplayed()
        composeRule.onNodeWithTag("formula_share_confirm_button").assertIsDisplayed()
        composeRule.onNodeWithTag("formula_share_cancel_button").assertIsDisplayed().performClick()
        assertTrue(dismissed)
    }

    private fun saveSample(bmp: Bitmap, file: File) {
        FileOutputStream(file).use { out ->
            bmp.compress(Bitmap.CompressFormat.PNG, 100, out)
            out.flush()
        }
    }

    private fun hasMultipleColors(bmp: Bitmap): Boolean {
        val seen = mutableSetOf<Int>()
        for (y in 0 until bmp.height step 24) {
            for (x in 0 until bmp.width step 24) {
                seen += bmp.getPixel(x, y)
                if (seen.size >= 4) return true
            }
        }
        return false
    }

    private fun hasAccentColor(bmp: Bitmap): Boolean {
        val targetR = android.graphics.Color.red(FormulaCardPalette.ACCENT)
        val targetG = android.graphics.Color.green(FormulaCardPalette.ACCENT)
        val targetB = android.graphics.Color.blue(FormulaCardPalette.ACCENT)
        for (y in 0 until bmp.height step 12) {
            for (x in 0 until bmp.width step 12) {
                val p = bmp.getPixel(x, y)
                if (kotlin.math.abs(android.graphics.Color.red(p) - targetR) < 18 &&
                    kotlin.math.abs(android.graphics.Color.green(p) - targetG) < 18 &&
                    kotlin.math.abs(android.graphics.Color.blue(p) - targetB) < 18
                ) {
                    return true
                }
            }
        }
        return false
    }
}
