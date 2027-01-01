package com.example.formula

import com.example.data.catalog.FormulaCatalog
import com.example.data.catalog.FormulaCategory
import com.example.formula.search.FormulaFuzzyMatcher
import com.example.formula.search.FormulaMatchType
import com.example.formula.search.FormulaQueryNormalizer
import com.example.formula.search.FormulaSearchEngine
import com.example.formula.search.FormulaSearchMetadata
import com.example.viewmodel.FormulaLibraryViewModel
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class FormulaSearchTest {

    @Test
    fun indexCoverage_all139FormulasIndexedWithZeroInvalidIds() {
        assertEquals(139, FormulaCatalog.allFormulas.size)
        assertEquals(139, FormulaSearchEngine.indexSize)
        assertEquals(FormulaCatalog.allFormulaIds, FormulaSearchEngine.indexedFormulaIds)

        val invalidMetaIds = FormulaSearchMetadata.byFormulaId.keys - FormulaCatalog.allFormulaIds
        assertTrue("Supplemental metadata has unknown formula IDs: $invalidMetaIds", invalidMetaIds.isEmpty())

        val docs = FormulaSearchEngine.allIndexedEntries
        var withAliases = 0
        var withSymbols = 0
        var withVars = 0
        var withUnits = 0
        var withDescCond = 0

        for (doc in docs) {
            assertTrue("Title not indexed for ${doc.entry.id}", doc.titleTokens.isNotEmpty() || doc.normalizedTitle.isNotEmpty())
            assertTrue("Title text blank for ${doc.entry.id}", doc.normalizedTitle.isNotBlank())
            if (doc.hasCustomAliases) withAliases++
            if (doc.hasSymbolMetadata) withSymbols++
            if (doc.hasVariableMetadata) withVars++
            if (doc.hasUnitMetadata) withUnits++
            if (doc.hasDescriptionOrConditionMetadata) withDescCond++
        }

        assertEquals(139, withAliases)
        assertEquals(139, withSymbols)
        assertEquals(139, withVars)
        assertEquals(139, withDescCond)
        assertTrue("Expected >= 45 formulas with real unit metadata, got $withUnits", withUnits >= 45)
        println(
            "COVERAGE: total=${docs.size}, indexed=${docs.size}, aliases=$withAliases, " +
                "symbols=$withSymbols, variables=$withVars, units=$withUnits, descCond=$withDescCond"
        )
    }

    @Test
    fun exactMatching_titleAliasSymbolUnitAndVariable() {
        val exactTitle = FormulaSearchEngine.search("Pythagorean Theorem")
        assertEquals("geo_pythagorean", exactTitle.entries.first().id)
        assertEquals(FormulaMatchType.EXACT_TITLE, exactTitle.hits.first().primaryMatchType)
        assertNull(exactTitle.correctionSuggestion)

        val exactAlias = FormulaSearchEngine.search("Sridharacharya formula")
        assertEquals("alg_quadratic", exactAlias.entries.first().id)

        val ncrAlias = FormulaSearchEngine.search("nCr formula")
        assertEquals(listOf("prob_combinations"), ncrAlias.entries.map { it.id })

        val emi = FormulaSearchEngine.search("emi")
        assertEquals("fin_emi", emi.entries.first().id)

        val unitDensity = FormulaSearchEngine.search("kg/m3")
        assertEquals("phys_density", unitDensity.entries.first().id)

        val unitJoules = FormulaSearchEngine.search("joules")
        assertTrue(unitJoules.entries.any { it.id == "phys_kinetic" })
        assertTrue(unitJoules.entries.any { it.id == "phys_potential" })

        val varRadius = FormulaSearchEngine.search("radius")
        assertTrue(varRadius.entries.any { it.id == "geo_circle_area" })
        assertTrue(varRadius.entries.any { it.id == "geo_circle_circumference" })

        val varHyp = FormulaSearchEngine.search("hypotenuse")
        assertEquals("geo_pythagorean", varHyp.entries.first().id)
    }

    @Test
    fun typoTolerance_commonMisspellingsRankRelevantFormulaFirst() {
        val cases = listOf(
            "pythagoras" to "geo_pythagorean",
            "pythagorian" to "geo_pythagorean",
            "pythagorus" to "geo_pythagorean",
            "qudratic" to "alg_quadratic",
            "circumfrence" to "geo_circle_circumference",
            "logrithm" to null, // must return logarithm formulas at top
            "varience" to null, // must return variance formulas at top
            "gravitation" to "phys_gravitation",
            "accelaration" to null // must return acceleration formulas
        )

        for ((query, expectedTopId) in cases) {
            val result = FormulaSearchEngine.search(query)
            assertTrue("Query '$query' returned no results", result.entries.isNotEmpty())
            val topIds = result.entries.take(5).map { it.id }
            println("TYPO '$query' -> top5=$topIds, correction=${result.correctionSuggestion?.displayLabel}")

            if (expectedTopId != null) {
                assertEquals(
                    "Query '$query' expected '$expectedTopId' first, got $topIds",
                    expectedTopId,
                    result.entries.first().id
                )
            } else {
                when (query) {
                    "logrithm" -> assertTrue(
                        "Expected logarithm formula in top 3 for '$query', got $topIds",
                        result.entries.take(3).all { it.category == FormulaCategory.LOGARITHMS }
                    )
                    "varience" -> assertTrue(
                        "Expected variance formulas in top 2 for '$query', got $topIds",
                        setOf("stat_pop_variance", "stat_sample_variance").all { it in result.entries.take(2).map { e -> e.id } }
                    )
                    "accelaration" -> assertTrue(
                        "Expected physics acceleration formula in top 4 for '$query', got $topIds",
                        topIds.any { it in setOf("phys_newton2", "phys_kinematics_v", "phys_kinematics", "phys_kinematics_v2") }
                    )
                }
            }
        }

        // Verify spelling correction suggestion surfaces for clear misspellings
        assertNotNull(FormulaSearchEngine.search("pythagorian").correctionSuggestion)
        assertNotNull(FormulaSearchEngine.search("circumfrence").correctionSuggestion)
        assertNotNull(FormulaSearchEngine.search("qudratic").correctionSuggestion)

        // Short queries must NOT trigger fuzzy edit-distance noise
        val pi = FormulaSearchEngine.search("pi")
        assertTrue(pi.entries.all { doc ->
            doc.id in FormulaSearchEngine.search("π").entries.map { it.id }
        })
        assertEquals(0, FormulaFuzzyMatcher.maxAllowedDistance(2))
        assertEquals(0, FormulaFuzzyMatcher.maxAllowedDistance(3))
    }

    @Test
    fun symbolAndUnitNormalization_equivalentNotationsMatch() {
        val piSymbol = FormulaSearchEngine.search("πr²")
        assertEquals("geo_circle_area", piSymbol.entries.first().id)

        val piText = FormulaSearchEngine.search("pi r squared")
        assertEquals("geo_circle_area", piText.entries.first().id)

        val twoPiR = FormulaSearchEngine.search("2πr")
        assertEquals("geo_circle_circumference", twoPiR.entries.first().id)

        val sqrtSym = FormulaSearchEngine.search("√")
        val sqrtWord = FormulaSearchEngine.search("sqrt")
        assertTrue(sqrtSym.entries.isNotEmpty())
        assertTrue(sqrtWord.entries.isNotEmpty())
        assertTrue(sqrtWord.entries.any { it.id == "geo_heron" })
        assertTrue(sqrtSym.entries.any { it.id == "geo_heron" })

        val densityAscii = FormulaSearchEngine.search("kg/m3").entries.map { it.id }
        val densityUnicode = FormulaSearchEngine.search("kg/m³").entries.map { it.id }
        assertEquals("phys_density", densityAscii.first())
        assertEquals(densityAscii, densityUnicode)

        val speedSpaced = FormulaSearchEngine.search("m / s").entries.map { it.id }
        val speedTight = FormulaSearchEngine.search("m/s").entries.map { it.id }
        assertEquals(speedTight.take(5), speedSpaced.take(5))

        // x^2 and x² normalize identically in power-preserving representation
        val x2Caret = FormulaSearchEngine.search("x^2").entries.map { it.id }
        val x2Sup = FormulaSearchEngine.search("x²").entries.map { it.id }
        assertEquals(x2Caret, x2Sup)
        assertTrue(x2Caret.isNotEmpty())

        // Heron plain-text substring preserved
        val heron = FormulaSearchEngine.search("sqrt(s*(s-a)")
        assertEquals(listOf("geo_heron"), heron.entries.map { it.id })

        // Unit synonym normalization (metre == meter)
        assertEquals(
            FormulaQueryNormalizer.canonicalizeUnitToken("metre"),
            FormulaQueryNormalizer.canonicalizeUnitToken("meter")
        )
        assertEquals(
            FormulaQueryNormalizer.canonicalizeUnitToken("metres"),
            FormulaQueryNormalizer.canonicalizeUnitToken("meters")
        )
    }

    @Test
    fun multiWordAndNaturalLanguageQueries_workRegardlessOfWordOrder() {
        val areaCircle = FormulaSearchEngine.search("area circle")
        val circleArea = FormulaSearchEngine.search("circle area")
        assertEquals("geo_circle_area", areaCircle.entries.first().id)
        assertEquals("geo_circle_area", circleArea.entries.first().id)

        val fma1 = FormulaSearchEngine.search("force mass acceleration")
        val fma2 = FormulaSearchEngine.search("mass acceleration force")
        assertEquals("phys_newton2", fma1.entries.first().id)
        assertEquals("phys_newton2", fma2.entries.first().id)

        val sdt = FormulaSearchEngine.search("speed distance time")
        assertTrue(
            "Expected average speed or unit rate in top 3 for 'speed distance time', got ${sdt.entries.take(5).map { it.id }}",
            sdt.entries.take(3).any { it.id == "arith_average_speed" || it.id == "arith_unit_rate" }
        )

        val elecRes = FormulaSearchEngine.search("electricity resistance")
        val elecTop = elecRes.entries.take(3).map { it.id }
        assertTrue("Expected phys_ohm in top 3, got $elecTop", "phys_ohm" in elecTop)
        assertTrue("Expected phys_electric_power in top 3, got $elecTop", "phys_electric_power" in elecTop)

        val variance = FormulaSearchEngine.search("variance")
        val varTop2 = variance.entries.take(2).map { it.id }.toSet()
        assertEquals(setOf("stat_pop_variance", "stat_sample_variance"), varTop2)

        val popVar = FormulaSearchEngine.search("population variance")
        assertEquals("stat_pop_variance", popVar.entries.first().id)

        val mean = FormulaSearchEngine.search("mean")
        assertEquals("prob_mean", mean.entries.first().id)

        val logarithm = FormulaSearchEngine.search("logarithm")
        assertTrue(logarithm.entries.isNotEmpty())
        assertEquals(FormulaCategory.LOGARITHMS, logarithm.entries.first().category)

        val partialPrefixes = listOf(
            "pyth" to "geo_pythagorean",
            "quad" to "alg_quadratic",
            "circum" to "geo_circle_circumference",
            "grav" to "phys_gravitation"
        )
        for ((prefix, expected) in partialPrefixes) {
            val res = FormulaSearchEngine.search(prefix)
            assertTrue("Prefix '$prefix' expected '$expected' in top 3, got ${res.entries.take(3).map { it.id }}",
                expected in res.entries.take(3).map { it.id })
        }
    }

    @Test
    fun rankingDeterminismAndNoDuplicates() {
        val exactVsFuzzy = FormulaSearchEngine.search("Quadratic Formula")
        assertEquals("alg_quadratic", exactVsFuzzy.entries.first().id)
        val fuzzyScore = FormulaSearchEngine.search("qudratic").hits.first().score
        assertTrue(exactVsFuzzy.hits.first().score > fuzzyScore)

        // Determinism across repeated runs
        val queries = listOf("area circle", "pythagorian", "πr²", "force mass", "variance", "logarithm")
        for (q in queries) {
            val run1 = FormulaSearchEngine.search(q).entries.map { it.id }
            val run2 = FormulaSearchEngine.search(q).entries.map { it.id }
            assertEquals("Non-deterministic results for '$q'", run1, run2)
            assertEquals("Duplicate IDs found for '$q'", run1.size, run1.toSet().size)
        }
    }

    @Test
    fun categoryFilterScoping_preservesCategoryAndReportsOutsideMatches() {
        val vm = FormulaLibraryViewModel()
        vm.selectCategory(FormulaCategory.GEOMETRY)
        vm.onSearchQueryChanged("circle")
        assertTrue(vm.uiState.value.filteredFormulas.isNotEmpty())
        assertTrue(vm.uiState.value.filteredFormulas.all { it.category == FormulaCategory.GEOMETRY })
        assertEquals(FormulaCategory.GEOMETRY, vm.uiState.value.selectedCategory)
        assertFalse(vm.uiState.value.hasMatchesOutsideCategory)

        // Search for Physics formula while Physics is NOT selected
        vm.onSearchQueryChanged("ohm")
        assertTrue(vm.uiState.value.filteredFormulas.isEmpty())
        assertTrue(vm.uiState.value.hasMatchesOutsideCategory)
        assertEquals(FormulaCategory.GEOMETRY, vm.uiState.value.selectedCategory)

        // Clearing query restores full Geometry list
        vm.clearSearch()
        assertEquals(FormulaCatalog.findByCategory(FormulaCategory.GEOMETRY).size, vm.uiState.value.filteredFormulas.size)
        assertFalse(vm.uiState.value.hasMatchesOutsideCategory)
    }

    @Test
    fun edgeCases_emptyWhitespaceVeryLongUnicodeAndNoResult() {
        assertEquals(139, FormulaSearchEngine.search("").entries.size)
        assertEquals(139, FormulaSearchEngine.search("   \t\n  ").entries.size)
        assertTrue(FormulaSearchEngine.search("zzzzqxjkpvw").entries.isEmpty())
        assertNull(FormulaSearchEngine.search("zzzzqxjkpvw").correctionSuggestion)

        // Very long query does not crash or hang
        val longQuery = "pythagorean ".repeat(40)
        assertTrue(FormulaSearchEngine.search(longQuery).entries.any { it.id == "geo_pythagorean" })

        // Repeated characters and punctuation
        val noisy = FormulaSearchEngine.search("   !!!pythagorean???   ")
        assertEquals("geo_pythagorean", noisy.entries.first().id)

        // Rapid query changes through ViewModel
        val vm = FormulaLibraryViewModel()
        listOf("p", "py", "pyt", "pyth", "pytha", "pythag", "pythago", "pythagor", "pythagori", "pythagoria", "pythagorian").forEach { q ->
            vm.onSearchQueryChanged(q)
        }
        assertEquals("geo_pythagorean", vm.uiState.value.filteredFormulas.first().id)
    }

    @Test
    fun performanceBenchmark_measuresActualLocalSearchSpeed() {
        val queries = listOf(
            "pythagorean", "pythagorian", "pythagorus", "quadratic", "qudratic",
            "area circle", "circumfrence", "speed distance time", "force mass acceleration",
            "emi", "electricity resistance", "variance", "mean", "πr²", "2πr", "kg/m3", "logarithm"
        )
        // Warm up JVM
        repeat(5) { queries.forEach { FormulaSearchEngine.search(it) } }

        val startNs = System.nanoTime()
        val iterations = 50
        repeat(iterations) {
            for (q in queries) {
                FormulaSearchEngine.search(q)
            }
        }
        val elapsedMs = (System.nanoTime() - startNs) / 1_000_000.0
        val avgMsPerQuery = elapsedMs / (iterations * queries.size)
        println("BENCHMARK: ${iterations * queries.size} searches in %.2f ms (avg %.4f ms/query)".format(elapsedMs, avgMsPerQuery))
        assertTrue("Expected fast local search (< 15ms/query avg), got $avgMsPerQuery ms", avgMsPerQuery < 15.0)
    }

    @Test
    fun reportMatrix_printsExactTopResultsForAllKeyQueries() {
        val queries = listOf(
            "pythagoras", "pythagorian", "pythagorus", "quadratic", "qudratic",
            "area circle", "circumfrence", "speed distance time", "force mass acceleration",
            "emi", "electricity resistance", "variance", "mean", "πr²", "2πr",
            "kg/m3", "kg/m³", "logarithm", "logrithm", "varience", "accelaration",
            "nCr formula", "sqrt(s*(s-a)", "joules", "hypotenuse", "wavelength", "pyth", "quad"
        )
        for (q in queries) {
            val res = FormulaSearchEngine.search(q)
            val top3 = res.hits.take(3).joinToString(", ") { "${it.entry.id}(${it.score}:${it.primaryMatchType.name})" }
            println("MATRIX | $q | top3=[$top3] | count=${res.hits.size} | correction=${res.correctionSuggestion?.displayLabel ?: "-"}")
        }
    }
}
