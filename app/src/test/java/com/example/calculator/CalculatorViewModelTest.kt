package com.example.calculator

import com.example.fakes.FakeCalculationDao

import com.example.data.local.CalculationDao
import com.example.data.local.CalculationEntity
import com.example.data.local.CalculationRepository
import com.example.data.local.SavedCalculationEntity
import com.example.data.preferences.InMemoryPreferencesRepository
import com.example.math.AngleUnit
import com.example.math.NumberFormatStyle
import com.example.viewmodel.CalculatorMode
import com.example.viewmodel.CalculatorViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.test.*
import org.junit.After
import org.junit.Assert.*
import org.junit.Before
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class CalculatorViewModelTest {

    private val testDispatcher = StandardTestDispatcher()
    private lateinit var fakeDao: FakeCalculationDao
    private lateinit var repository: CalculationRepository
    private lateinit var prefsRepository: InMemoryPreferencesRepository
    private lateinit var viewModel: CalculatorViewModel

    @Before
    fun setup() {
        Dispatchers.setMain(testDispatcher)
        fakeDao = FakeCalculationDao()
        repository = CalculationRepository(fakeDao)
        prefsRepository = InMemoryPreferencesRepository()
        viewModel = CalculatorViewModel(repository, prefsRepository)
        testDispatcher.scheduler.advanceUntilIdle()
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    @Test
    fun testInitialState() {
        val state = viewModel.sessionState.value
        assertEquals("0", state.displayValue)
        assertEquals("", state.expression)
        assertEquals(CalculatorMode.STANDARD, state.mode)
        assertEquals(AngleUnit.DEG, state.angleUnit)
        assertFalse(state.isDarkTheme)
        assertTrue(viewModel.historyEntries.value.isEmpty())
    }

    @Test
    fun testTypingDigits() {
        viewModel.onDigit("2")
        viewModel.onDigit("8")
        val state = viewModel.sessionState.value
        assertEquals("28", state.displayValue)
        assertEquals("28", state.expression)
    }

    @Test
    fun testEvaluationAndPersistence() {
        viewModel.onDigit("2")
        viewModel.onDigit("8")
        viewModel.onOperator("+")
        viewModel.onDigit("6")
        viewModel.onDigit("7")
        viewModel.onOperator("-")
        viewModel.onDigit("2")
        viewModel.onDigit("0")
        assertEquals("75", viewModel.sessionState.value.liveResultPreview)

        viewModel.onEquals()
        testDispatcher.scheduler.advanceUntilIdle()

        val state = viewModel.sessionState.value
        assertEquals("75", state.displayValue)
        assertEquals(1, viewModel.historyEntries.value.size)
        assertEquals("75", viewModel.historyEntries.value[0].result)
    }

    @Test
    fun testHistoryStoresMoreThanTenEntriesAndRespectsRetentionLimit() = runTest(testDispatcher) {
        // Default retention limit (200) keeps more than 10 calculations
        for (i in 1..15) {
            viewModel.onDigit(i.toString())
            viewModel.onOperator("+")
            viewModel.onDigit("1")
            viewModel.onEquals()
            testScheduler.advanceUntilIdle()
        }
        assertEquals(15, viewModel.historyEntries.value.size)

        // Configurable retention cap trims older entries properly
        val cappedDao = FakeCalculationDao()
        val cappedRepo = CalculationRepository(cappedDao, retentionLimit = 10)
        val cappedVm = CalculatorViewModel(cappedRepo, prefsRepository)
        testScheduler.advanceUntilIdle()
        for (i in 1..12) {
            cappedVm.onDigit(i.toString())
            cappedVm.onOperator("+")
            cappedVm.onDigit("1")
            cappedVm.onEquals()
            testScheduler.advanceUntilIdle()
        }
        assertEquals(10, cappedVm.historyEntries.value.size)
    }

    @Test
    fun testRecallCalculationAndSavedCalculation() {
        val entity = CalculationEntity(id = 1, expression = "15 × 3", result = "45")
        viewModel.recallCalculation(entity)
        assertEquals("15 × 3", viewModel.sessionState.value.expression)
        assertEquals("45", viewModel.sessionState.value.displayValue)

        val saved = SavedCalculationEntity(id = 2, title = "Hypotenuse", expression = "√(3^2+4^2)", result = "5")
        viewModel.recallSavedCalculation(saved)
        assertEquals("√(3^2+4^2)", viewModel.sessionState.value.expression)
        assertEquals("5", viewModel.sessionState.value.displayValue)
    }

    @Test
    fun testClear() {
        viewModel.onDigit("9")
        viewModel.onClear()
        val state = viewModel.sessionState.value
        assertEquals("0", state.displayValue)
        assertEquals("", state.expression)
    }

    @Test
    fun testClearHistory() = runTest(testDispatcher) {
        viewModel.onDigit("5")
        viewModel.onOperator("+")
        viewModel.onDigit("5")
        viewModel.onEquals()
        testScheduler.advanceUntilIdle()
        assertEquals(1, viewModel.historyEntries.value.size)

        viewModel.clearHistory()
        testScheduler.advanceUntilIdle()
        assertTrue(viewModel.historyEntries.value.isEmpty())
    }

    @Test
    fun testBackspace() {
        viewModel.onDigit("1")
        viewModel.onDigit("2")
        viewModel.onDigit("3")
        viewModel.onBackspace()
        assertEquals("12", viewModel.sessionState.value.displayValue)
    }

    @Test
    fun testTogglesPersistToPreferences() = runTest(testDispatcher) {
        viewModel.toggleTheme()
        testScheduler.advanceUntilIdle()
        assertTrue(viewModel.sessionState.value.isDarkTheme)

        viewModel.toggleMode()
        assertEquals(CalculatorMode.SCIENTIFIC, viewModel.sessionState.value.mode)

        viewModel.toggleAngleUnit()
        testScheduler.advanceUntilIdle()
        assertEquals(AngleUnit.RAD, viewModel.sessionState.value.angleUnit)

        assertFalse(viewModel.sessionState.value.isSoundEnabled)
        viewModel.toggleSound()
        testScheduler.advanceUntilIdle()
        assertTrue(viewModel.sessionState.value.isSoundEnabled)

        viewModel.toggleHaptics()
        testScheduler.advanceUntilIdle()
        assertFalse(viewModel.sessionState.value.isHapticsEnabled)
    }

    @Test
    fun testDecimalInput() {
        viewModel.onDigit("3")
        viewModel.onDecimal()
        viewModel.onDigit("1")
        viewModel.onDigit("4")
        assertEquals("3.14", viewModel.sessionState.value.displayValue)

        // Prevent duplicate decimal
        viewModel.onDecimal()
        assertEquals("3.14", viewModel.sessionState.value.displayValue)
    }

    @Test
    fun testNumberFormattingDoesNotCorruptInternalCalculation() = runTest(testDispatcher) {
        prefsRepository.setNumberFormat(NumberFormatStyle.THOUSANDS_SEPARATORS)
        testScheduler.advanceUntilIdle()

        viewModel.onDigit("1")
        viewModel.onDigit("0")
        viewModel.onDigit("0")
        viewModel.onDigit("0")
        viewModel.onOperator("×")
        viewModel.onDigit("2")
        viewModel.onEquals()
        testScheduler.advanceUntilIdle()

        // Internal displayValue remains raw unformatted "2000", formattedDisplayValue shows "2,000"
        assertEquals("2000", viewModel.sessionState.value.displayValue)
        assertEquals("2,000", viewModel.sessionState.value.formattedDisplayValue)

        // Chaining an operation after "=" must use the raw internal value safely
        viewModel.onOperator("+")
        viewModel.onDigit("500")
        viewModel.onEquals()
        testScheduler.advanceUntilIdle()
        assertEquals("2500", viewModel.sessionState.value.displayValue)
        assertEquals("2,500", viewModel.sessionState.value.formattedDisplayValue)
    }

    @Test
    fun testNegateRefreshesLivePreviewAndUnwraps() {
        viewModel.onDigit("1")
        viewModel.onDigit("0")
        viewModel.onOperator("+")
        viewModel.onDigit("5")
        assertEquals("15", viewModel.sessionState.value.liveResultPreview)

        viewModel.onNegate()
        assertEquals("10 + (-5)", viewModel.sessionState.value.expression)
        assertEquals("5", viewModel.sessionState.value.liveResultPreview)

        // Pressing +/- again unwraps (-5) back to 5
        viewModel.onNegate()
        assertEquals("10 + 5", viewModel.sessionState.value.expression)
        assertEquals("15", viewModel.sessionState.value.liveResultPreview)
    }

    @Test
    fun testDecimalRefreshesLivePreview() {
        viewModel.onDigit("5")
        viewModel.onOperator("+")
        viewModel.onDigit("2")
        assertEquals("7", viewModel.sessionState.value.liveResultPreview)

        viewModel.onDecimal()
        assertEquals("7", viewModel.sessionState.value.liveResultPreview)

        viewModel.onDigit("5")
        assertEquals("7.5", viewModel.sessionState.value.liveResultPreview)

        // Decimal right after operator inserts "0." and keeps live preview consistent
        viewModel.onClear()
        viewModel.onDigit("5")
        viewModel.onOperator("+")
        viewModel.onDecimal()
        assertEquals("5 + 0.", viewModel.sessionState.value.expression)
        assertEquals("5", viewModel.sessionState.value.liveResultPreview)
    }

    @Test
    fun testPostErrorScientificRecoveryAndBackspaceClearsError() {
        viewModel.onDigit("5")
        viewModel.onOperator("÷")
        viewModel.onDigit("0")
        viewModel.onEquals()
        testDispatcher.scheduler.advanceUntilIdle()
        assertTrue(viewModel.sessionState.value.hasError)
        assertFalse(viewModel.sessionState.value.canSaveCalculation)

        // Post-error scientific square must not produce "Error^2"
        viewModel.onScientificFunction("sqr")
        assertFalse(viewModel.sessionState.value.hasError)
        assertFalse(viewModel.sessionState.value.expression.contains("Error"))
        assertEquals("0^2", viewModel.sessionState.value.expression)

        // Trigger error again and verify backspace clears error state cleanly
        viewModel.onClear()
        viewModel.onDigit("5")
        viewModel.onOperator("÷")
        viewModel.onDigit("0")
        viewModel.onEquals()
        testDispatcher.scheduler.advanceUntilIdle()
        assertTrue(viewModel.sessionState.value.hasError)

        viewModel.onBackspace()
        assertFalse(viewModel.sessionState.value.hasError)
        assertNull(viewModel.sessionState.value.errorMessage)
        assertEquals("0", viewModel.sessionState.value.displayValue)
    }

    @Test
    fun testAtomicBackspaceForMultiCharFunctions() {
        viewModel.toggleInverse() // isInverse = true
        viewModel.onScientificFunction("ln") // inserts "e^("
        assertEquals("e^(", viewModel.sessionState.value.expression)
        viewModel.onBackspace()
        assertEquals("", viewModel.sessionState.value.expression)

        // isInverse is still true
        viewModel.onScientificFunction("log") // inserts "10^("
        assertEquals("10^(", viewModel.sessionState.value.expression)
        viewModel.onBackspace()
        assertEquals("", viewModel.sessionState.value.expression)
    }

    @Test
    fun testCanSaveCalculationRejectsIncompleteExpressions() {
        viewModel.onDigit("1")
        viewModel.onDigit("2")
        viewModel.onOperator("+")
        assertFalse(viewModel.sessionState.value.canSaveCalculation)

        viewModel.onDigit("3")
        assertTrue(viewModel.sessionState.value.canSaveCalculation)

        viewModel.onClear()
        viewModel.onScientificFunction("sin") // "sin("
        assertFalse(viewModel.sessionState.value.canSaveCalculation)
    }
}
