package com.example.persistence

import android.os.Bundle
import androidx.lifecycle.SavedStateHandle
import com.example.data.catalog.AngleUnit
import com.example.data.local.FormulaBookmarkDao
import com.example.data.local.FormulaBookmarkEntity
import com.example.data.local.FormulaBookmarkRepository
import com.example.data.catalog.FormulaCategory
import com.example.formula.FormulaCalculationResult
import com.example.formula.SolverValue
import com.example.formula.examples.WorkedExampleCatalog
import com.example.viewmodel.FormulaLibraryViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.launch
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

@OptIn(ExperimentalCoroutinesApi::class)
class Phase4SecondaryAndDbEfficiencyTest {

    private val testDispatcher = StandardTestDispatcher()

    private class MutableBookmarkDao : FormulaBookmarkDao {
        private val idsFlow = MutableStateFlow<List<String>>(emptyList())

        override fun getAllBookmarkedIds(): Flow<List<String>> = idsFlow

        override suspend fun isBookmarked(formulaId: String): Boolean = formulaId in idsFlow.value

        override suspend fun insertBookmark(bookmark: FormulaBookmarkEntity) {
            if (bookmark.formulaId !in idsFlow.value) {
                idsFlow.value = idsFlow.value + bookmark.formulaId
            }
        }

        override suspend fun deleteBookmark(formulaId: String) {
            idsFlow.value = idsFlow.value - formulaId
        }
    }

    @Before
    fun setup() {
        Dispatchers.setMain(testDispatcher)
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    @Test
    fun formulaLibrary_savedStateHandle_avoidsBundleAllocationsAndUsesSingleDetailSnapshot() {
        val handle = SavedStateHandle()
        val vm = FormulaLibraryViewModel(savedStateHandle = handle)

        assertTrue(vm.openFormulaById("geo_pythagorean"))
        vm.selectCalculatorMode("solve_leg_a")
        vm.onScalarInputChanged("hyp_c", "5")
        vm.onScalarInputChanged("leg_b", "4")
        vm.calculateFormula()

        // Verify zero Bundle values were written into SavedStateHandle and only 1 detail snapshot key exists
        val detailKeys = handle.keys().filter { it.startsWith("fl_calc") || it.startsWith("fl_detail") || it.startsWith("fl_selected_formula") || it.startsWith("fl_examples") || it.startsWith("fl_last_loaded") }
        assertEquals(listOf(FormulaLibraryViewModel.KEY_DETAIL_SNAPSHOT), detailKeys)
        for (key in handle.keys()) {
            assertFalse("Unexpected Bundle stored for key=$key", handle.get<Any?>(key) is Bundle)
        }
        assertTrue(handle.get<Any?>(FormulaLibraryViewModel.KEY_DETAIL_SNAPSHOT) is String)

        // Restore in a fresh ViewModel from the same SavedStateHandle
        val restored = FormulaLibraryViewModel(savedStateHandle = handle)
        val state = restored.uiState.value
        assertEquals("geo_pythagorean", state.selectedFormula?.id)
        assertEquals("solve_leg_a", state.calculatorState.activeModeId)
        assertEquals("5", state.calculatorState.scalarInputs["hyp_c"])
        assertEquals("4", state.calculatorState.scalarInputs["leg_b"])
        val res = state.calculatorState.result
        assertTrue("Expected Success after restore, got $res", res is FormulaCalculationResult.Success)
        val legA = (res as FormulaCalculationResult.Success).outputs.first().value as SolverValue.Scalar
        assertEquals(3.0, legA.value, 1e-9)

        // Closing clears detail snapshot cleanly
        vm.closeFormulaDetail()
        assertFalse(handle.contains(FormulaLibraryViewModel.KEY_DETAIL_SNAPSHOT))
        val closedRestore = FormulaLibraryViewModel(savedStateHandle = handle)
        assertNull(closedRestore.uiState.value.selectedFormula)
    }

    @Test
    fun formulaLibrary_restoresStructuredListsPairedRowsAngleUnitsExamplesAndScrollAcrossHandles() {
        val handle = SavedStateHandle()
        val vm = FormulaLibraryViewModel(savedStateHandle = handle)

        vm.onSearchQueryChanged("regression")
        vm.saveListScrollPosition(index = 4, offset = 72)

        assertTrue(vm.openFormulaById("stat_linear_regression"))
        assertNull(vm.pastePairedBulk("xy_pairs", "1, 2\n2, 4\n3, 6"))
        vm.addPairedRow("xy_pairs")
        vm.onPairedRowChanged("xy_pairs", 3, "4", "8")
        vm.onScalarInputChanged("predict_x", "5:special\nline")
        vm.toggleExamplesExpanded()
        val example = WorkedExampleCatalog.forFormula("stat_linear_regression").firstOrNull()
        assertNotNull(example)
        vm.selectWorkedExample(example!!.id)

        val restoredPairedVm = FormulaLibraryViewModel(savedStateHandle = handle)
        assertEquals("regression", restoredPairedVm.uiState.value.searchQuery)
        assertEquals(4, restoredPairedVm.savedListScrollIndex)
        assertEquals(72, restoredPairedVm.savedListScrollOffset)
        assertEquals("stat_linear_regression", restoredPairedVm.uiState.value.selectedFormula?.id)
        val rows = restoredPairedVm.uiState.value.calculatorState.pairedInputs["xy_pairs"].orEmpty()
        assertEquals(4, rows.size)
        assertEquals("4" to "8", rows[3].xText to rows[3].yText)
        assertEquals("5:special\nline", restoredPairedVm.uiState.value.calculatorState.scalarInputs["predict_x"])
        assertTrue(restoredPairedVm.uiState.value.isExamplesExpanded)
        assertEquals(example.id, restoredPairedVm.uiState.value.selectedExampleId)

        // List input + worked example application + angle unit restoration
        assertTrue(vm.openFormulaById("trig_double_sin"))
        vm.selectAngleUnit(AngleUnit.RAD)
        vm.onScalarInputChanged("angle_theta", "0.5")
        vm.calculateFormula()

        val restoredTrig = FormulaLibraryViewModel(savedStateHandle = handle)
        assertEquals("trig_double_sin", restoredTrig.uiState.value.selectedFormula?.id)
        assertEquals(AngleUnit.RAD, restoredTrig.uiState.value.calculatorState.angleUnit)
        assertEquals("0.5", restoredTrig.uiState.value.calculatorState.scalarInputs["angle_theta"])
        assertTrue(restoredTrig.uiState.value.calculatorState.result is FormulaCalculationResult.Success)
    }

    @Test
    fun formulaLibrary_concurrentInputUpdates_neverOverwriteWithStaleSnapshot() = runTest {
        val handle = SavedStateHandle()
        val vm = FormulaLibraryViewModel(savedStateHandle = handle)
        assertTrue(vm.openFormulaById("alg_quadratic"))

        coroutineScope {
            repeat(40) { step ->
                launch(Dispatchers.Default) {
                    vm.onScalarInputChanged("coeff_a", (step + 1).toString())
                    vm.onScalarInputChanged("coeff_b", (step * 2).toString())
                }
            }
        }

        val liveCalc = vm.uiState.value.calculatorState
        val restored = FormulaLibraryViewModel(savedStateHandle = handle).uiState.value.calculatorState
        assertEquals(liveCalc.scalarInputs["coeff_a"], restored.scalarInputs["coeff_a"])
        assertEquals(liveCalc.scalarInputs["coeff_b"], restored.scalarInputs["coeff_b"])
        assertEquals(liveCalc.scalarInputs["coeff_c"], restored.scalarInputs["coeff_c"])
    }

    @Test
    fun formulaLibrary_bookmarkUpdatesSkipSearchWhenNotFilteringBookmarks_andReactWhenEnabled() = runTest(testDispatcher) {
        val dao = MutableBookmarkDao()
        val repo = FormulaBookmarkRepository(dao)
        val vm = FormulaLibraryViewModel(bookmarkRepository = repo)
        testScheduler.advanceUntilIdle()

        val initialSearchCount = vm.searchExecutionCount
        assertEquals(1, initialSearchCount)

        // With showBookmarkedOnly == false, bookmark toggles/updates must NOT rerun search
        vm.onSearchQueryChanged("pythagorean")
        val afterQueryCount = vm.searchExecutionCount
        assertEquals(initialSearchCount + 1, afterQueryCount)

        // Identical query / category must not rerun search
        vm.onSearchQueryChanged("pythagorean")
        vm.selectCategory(null)
        assertEquals(afterQueryCount, vm.searchExecutionCount)

        vm.toggleBookmark("geo_pythagorean")
        vm.toggleBookmark("phys_ohm")
        vm.toggleBookmark("fin_emi")
        testScheduler.advanceUntilIdle()
        assertEquals(setOf("geo_pythagorean", "phys_ohm", "fin_emi"), vm.uiState.value.bookmarkedIds)
        assertEquals("Bookmark updates while showBookmarkedOnly=false must skip search", afterQueryCount, vm.searchExecutionCount)

        // Same verification with no-repo local fallback
        val localVm = FormulaLibraryViewModel()
        val localBaseline = localVm.searchExecutionCount
        localVm.toggleBookmark("geo_pythagorean")
        assertEquals(localBaseline, localVm.searchExecutionCount)

        // Enable showBookmarkedOnly == true -> reactive search runs once and filters correctly
        vm.clearSearch()
        val beforeBookmarkModeCount = vm.searchExecutionCount
        vm.toggleBookmarkedOnly()
        assertEquals(beforeBookmarkModeCount + 1, vm.searchExecutionCount)
        assertEquals(3, vm.uiState.value.filteredFormulas.size)

        // Removing a bookmark while showBookmarkedOnly == true DOES rerun search reactively
        vm.toggleBookmark("fin_emi")
        testScheduler.advanceUntilIdle()
        assertEquals(beforeBookmarkModeCount + 2, vm.searchExecutionCount)
        assertEquals(2, vm.uiState.value.filteredFormulas.size)
        assertFalse(vm.uiState.value.filteredFormulas.any { it.id == "fin_emi" })

        // Typo-tolerant search & category filtering remain intact
        vm.toggleBookmarkedOnly()
        vm.selectCategory(FormulaCategory.GEOMETRY)
        vm.onSearchQueryChanged("pythagoren")
        assertTrue(vm.uiState.value.filteredFormulas.any { it.id == "geo_pythagorean" })
    }
}
