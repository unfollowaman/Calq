package com.example

import com.example.data.FormulaBookmarkCompat
import com.example.data.FormulaBookmarkDao
import com.example.data.FormulaBookmarkEntity
import com.example.data.FormulaBookmarkRepository
import com.example.data.FormulaCatalog
import com.example.data.FormulaCategory
import com.example.viewmodel.FormulaLibraryViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

class FakeFormulaBookmarkDao : FormulaBookmarkDao {
    private val map = linkedMapOf<String, FormulaBookmarkEntity>()
    private val flow = MutableStateFlow<List<String>>(emptyList())

    override fun getAllBookmarkedIds(): Flow<List<String>> = flow

    override suspend fun insertBookmark(bookmark: FormulaBookmarkEntity) {
        map[bookmark.formulaId] = bookmark
        flow.value = map.keys.toList()
    }

    override suspend fun deleteBookmark(formulaId: String) {
        map.remove(formulaId)
        flow.value = map.keys.toList()
    }

    override suspend fun isBookmarked(formulaId: String): Boolean = map.containsKey(formulaId)
}

@OptIn(ExperimentalCoroutinesApi::class)
class FormulaLibraryTest {

    private val testDispatcher = StandardTestDispatcher()

    private val original38Ids = setOf(
        "alg_quadratic", "alg_diff_squares", "alg_binomial_sq", "alg_arith_series",
        "alg_geom_series", "alg_log_base",
        "geo_pythagorean", "geo_circle_area", "geo_circle_circumference", "geo_heron",
        "geo_sphere_volume", "geo_cylinder_volume",
        "trig_pythagorean_id", "trig_law_sines", "trig_law_cosines", "trig_sine_sum",
        "trig_double_cos",
        "coord_distance", "coord_midpoint", "coord_slope", "coord_point_slope",
        "coord_circle_eq",
        "calc_power_deriv", "calc_product_rule", "calc_chain_rule", "calc_power_int",
        "calc_ftc",
        "prob_mean", "prob_std_dev", "prob_permutations", "prob_combinations", "prob_bayes",
        "phys_newton2", "phys_kinetic", "phys_potential", "phys_kinematics",
        "phys_ohm", "phys_wave"
    )

    @Before
    fun setup() {
        Dispatchers.setMain(testDispatcher)
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    @Test
    fun testAllCategoriesPopulatedAndOrderedDeterministically() {
        val categories = FormulaCatalog.categories
        assertEquals(13, categories.size)
        assertEquals(categories.size, categories.map { it.id }.toSet().size)
        assertEquals(categories.sortedBy { it.displayOrder }, categories)
        assertEquals(categories, FormulaCatalog.nonEmptyCategories)

        categories.forEach { cat ->
            assertTrue("Category id blank for $cat", cat.id.isNotBlank())
            assertTrue("Category displayName blank for $cat", cat.displayName.isNotBlank())
            assertTrue("Category description blank for $cat", cat.description.isNotBlank())
            assertTrue("Category iconKey blank for $cat", cat.iconKey.isNotBlank())
            val count = FormulaCatalog.formulaCountByCategory(cat)
            assertTrue("Expected at least 8 formulas in $cat, found $count", count >= 8)
        }
    }

    @Test
    fun testCatalogueIntegrityNoDuplicatesOrBlankFields() {
        val all = FormulaCatalog.allFormulas
        assertTrue("Expected expanded catalogue >= 130 formulas, got ${all.size}", all.size >= 130)
        assertEquals("Duplicate formula IDs found", all.size, all.map { it.id }.toSet().size)

        val normalizedNames = all.map { it.name.trim().lowercase() }
        assertEquals("Duplicate formula names found", all.size, normalizedNames.toSet().size)

        val normalizedExpressions = all.map { it.expression.replace(Regex("\\s+"), "") }
        assertEquals(
            "Duplicate formula expressions found",
            all.size,
            normalizedExpressions.toSet().size
        )

        all.forEach { entry ->
            assertTrue("Blank id", entry.id.isNotBlank())
            assertTrue("Blank name for ${entry.id}", entry.name.isNotBlank())
            assertTrue("Blank expression for ${entry.id}", entry.expression.isNotBlank())
            assertTrue("Blank plainTextExpression for ${entry.id}", entry.plainTextExpression.isNotBlank())
            assertTrue("Blank explanation for ${entry.id}", entry.explanation.isNotBlank())
            assertTrue("Blank shortDescription for ${entry.id}", entry.shortDescription.isNotBlank())
            assertNotNull("Invalid category for ${entry.id}", FormulaCategory.fromId(entry.categoryId))
            assertTrue("No variables defined for ${entry.id}", entry.variables.isNotEmpty())
            entry.variables.forEach { v ->
                assertTrue("Blank variable id in ${entry.id}", v.id.isNotBlank())
                assertTrue("Blank variable symbol in ${entry.id}", v.symbol.isNotBlank())
                assertTrue("Blank variable description in ${entry.id}", v.description.isNotBlank())
            }
        }
    }

    @Test
    fun testAllOriginal38FormulaIdsPreserved() {
        val missing = original38Ids - FormulaCatalog.allFormulaIds
        assertTrue("Missing original formula IDs: $missing", missing.isEmpty())
    }

    @Test
    fun testLookupByStableIdAndCategoryId() {
        val ohm = FormulaCatalog.findById("phys_ohm")
        assertNotNull(ohm)
        assertEquals("Ohm's Law", ohm!!.name)
        assertEquals("physics", ohm.categoryId)

        assertNull(FormulaCatalog.findById("non_existent_formula_id"))

        val emi = FormulaCatalog.findByCategoryId("commercial_math")
        assertTrue(emi.any { it.id == "fin_emi" })
        assertTrue(FormulaCatalog.findByCategoryId("unknown_category").isEmpty())
    }

    @Test
    fun testSearchAndCategoryFilteringIncludingAliases() {
        val quadResults = FormulaCatalog.filter(query = "Quadratic")
        assertTrue(quadResults.any { it.id == "alg_quadratic" })

        val aliasResults = FormulaCatalog.filter(query = "nCr formula")
        assertEquals(listOf("prob_combinations"), aliasResults.map { it.id })

        val plainTextResults = FormulaCatalog.filter(query = "sqrt(s*(s-a)")
        assertEquals(listOf("geo_heron"), plainTextResults.map { it.id })

        val physicsResults = FormulaCatalog.filter(category = FormulaCategory.PHYSICS)
        assertTrue(physicsResults.all { it.category == FormulaCategory.PHYSICS })
        assertTrue(physicsResults.any { it.name.contains("Newton") })
    }

    @Test
    fun testBookmarkMigrationPreservesUnknownsAndIsIdempotent() {
        val stored = setOf("alg_quadratic", "old_legacy_id", "custom_unknown_id")
        val legacyMap = mapOf("old_legacy_id" to "phys_ohm")

        val pass1 = FormulaBookmarkCompat.migrateBookmarkIds(
            storedIds = stored,
            validCatalogIds = FormulaCatalog.allFormulaIds,
            idMap = legacyMap
        )
        assertEquals(setOf("alg_quadratic", "phys_ohm", "custom_unknown_id"), pass1.canonicalIds)
        assertEquals(mapOf("old_legacy_id" to "phys_ohm"), pass1.migratedMappings)
        assertEquals(setOf("custom_unknown_id"), pass1.unresolvedIds)

        // Running migration a second time produces identical canonical set with no new mappings.
        val pass2 = FormulaBookmarkCompat.migrateBookmarkIds(
            storedIds = pass1.canonicalIds,
            validCatalogIds = FormulaCatalog.allFormulaIds,
            idMap = legacyMap
        )
        assertEquals(pass1.canonicalIds, pass2.canonicalIds)
        assertTrue(pass2.migratedMappings.isEmpty())
        assertEquals(setOf("custom_unknown_id"), pass2.unresolvedIds)
    }

    @Test
    fun testBookmarkPersistenceAndFiltering() = runTest(testDispatcher) {
        val dao = FakeFormulaBookmarkDao()
        val repo = FormulaBookmarkRepository(dao)
        val vm = FormulaLibraryViewModel(repo)
        testScheduler.advanceUntilIdle()

        assertTrue(vm.uiState.value.bookmarkedIds.isEmpty())
        assertEquals(FormulaCatalog.nonEmptyCategories, vm.uiState.value.categories)

        vm.toggleBookmark("alg_quadratic")
        vm.toggleBookmark("phys_ohm")
        vm.toggleBookmark("fin_emi")
        testScheduler.advanceUntilIdle()

        assertEquals(setOf("alg_quadratic", "phys_ohm", "fin_emi"), vm.uiState.value.bookmarkedIds)

        vm.toggleBookmarkedOnly()
        assertEquals(3, vm.uiState.value.filteredFormulas.size)

        // Open detail by stable ID
        assertTrue(vm.openFormulaById("fin_emi"))
        assertEquals("fin_emi", vm.uiState.value.selectedFormula?.id)
        assertFalse(vm.openFormulaById("missing_id"))
        vm.closeFormulaDetail()
        assertNull(vm.uiState.value.selectedFormula)

        // Simulate restart with new ViewModel reading same repository
        val restoredVm = FormulaLibraryViewModel(repo)
        testScheduler.advanceUntilIdle()
        assertEquals(setOf("alg_quadratic", "phys_ohm", "fin_emi"), restoredVm.uiState.value.bookmarkedIds)

        // Unbookmark
        restoredVm.toggleBookmark("alg_quadratic")
        testScheduler.advanceUntilIdle()
        assertEquals(setOf("phys_ohm", "fin_emi"), restoredVm.uiState.value.bookmarkedIds)
    }
}
