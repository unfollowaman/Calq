package com.example

import com.example.data.CalculationDao
import com.example.data.CalculationEntity
import com.example.data.CalculationRepository
import com.example.math.AngleUnit
import com.example.viewmodel.CalculatorMode
import com.example.viewmodel.CalculatorViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.test.*
import org.junit.After
import org.junit.Assert.*
import org.junit.Before
import org.junit.Test

class FakeCalculationDao : CalculationDao {
    private val items = mutableListOf<CalculationEntity>()
    private val flow = MutableStateFlow<List<CalculationEntity>>(emptyList())

    override fun getLastTenCalculations(): Flow<List<CalculationEntity>> = flow

    override suspend fun insertCalculation(calculation: CalculationEntity): Long {
        val id = (items.size + 1).toLong()
        val saved = calculation.copy(id = id)
        items.add(0, saved)
        flow.value = items.take(10)
        return id
    }

    override suspend fun trimOldCalculations() {
        if (items.size > 10) {
            val trimmed = items.take(10).toMutableList()
            items.clear()
            items.addAll(trimmed)
            flow.value = items.toList()
        }
    }

    override suspend fun deleteCalculationById(id: Long) {
        items.removeAll { it.id == id }
        flow.value = items.take(10)
    }

    override suspend fun clearAllCalculations() {
        items.clear()
        flow.value = emptyList()
    }

    override suspend fun getCount(): Int = items.size
}

@OptIn(ExperimentalCoroutinesApi::class)
class CalculatorViewModelTest {

    private val testDispatcher = StandardTestDispatcher()
    private lateinit var fakeDao: FakeCalculationDao
    private lateinit var repository: CalculationRepository
    private lateinit var viewModel: CalculatorViewModel

    @Before
    fun setup() {
        Dispatchers.setMain(testDispatcher)
        fakeDao = FakeCalculationDao()
        repository = CalculationRepository(fakeDao)
        viewModel = CalculatorViewModel(repository)
        testDispatcher.scheduler.advanceUntilIdle()
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    @Test
    fun testInitialState() {
        val state = viewModel.uiState.value
        assertEquals("0", state.displayValue)
        assertEquals("", state.expression)
        assertEquals(CalculatorMode.STANDARD, state.mode)
        assertEquals(AngleUnit.DEG, state.angleUnit)
        assertFalse(state.isDarkTheme)
        assertTrue(state.persistedHistory.isEmpty())
    }

    @Test
    fun testTypingDigits() {
        viewModel.onDigit("2")
        viewModel.onDigit("8")
        val state = viewModel.uiState.value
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
        // Expression: 28 + 67 - 20
        assertEquals("75", viewModel.uiState.value.liveResultPreview)

        viewModel.onEquals()
        testDispatcher.scheduler.advanceUntilIdle()

        val state = viewModel.uiState.value
        assertEquals("75", state.displayValue)
        assertEquals(1, state.persistedHistory.size)
        assertEquals("75", state.persistedHistory[0].result)
    }

    @Test
    fun testHistoryCapAtTenCalculations() = runTest(testDispatcher) {
        // Perform 12 calculations
        for (i in 1..12) {
            viewModel.onDigit(i.toString())
            viewModel.onOperator("+")
            viewModel.onDigit("1")
            viewModel.onEquals()
            testScheduler.advanceUntilIdle()
        }

        val state = viewModel.uiState.value
        assertEquals(10, state.persistedHistory.size)
    }

    @Test
    fun testRecallCalculation() {
        val entity = CalculationEntity(id = 1, expression = "15 × 3", result = "45")
        viewModel.recallCalculation(entity)
        val state = viewModel.uiState.value
        assertEquals("15 × 3", state.expression)
        assertEquals("45", state.displayValue)
    }

    @Test
    fun testClear() {
        viewModel.onDigit("9")
        viewModel.onClear()
        val state = viewModel.uiState.value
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
        assertEquals(1, viewModel.uiState.value.persistedHistory.size)

        viewModel.clearHistory()
        testScheduler.advanceUntilIdle()
        assertTrue(viewModel.uiState.value.persistedHistory.isEmpty())
    }

    @Test
    fun testBackspace() {
        viewModel.onDigit("1")
        viewModel.onDigit("2")
        viewModel.onDigit("3")
        viewModel.onBackspace()
        assertEquals("12", viewModel.uiState.value.displayValue)
    }

    @Test
    fun testToggles() {
        viewModel.toggleTheme()
        assertTrue(viewModel.uiState.value.isDarkTheme)

        viewModel.toggleMode()
        assertEquals(CalculatorMode.SCIENTIFIC, viewModel.uiState.value.mode)

        viewModel.toggleAngleUnit()
        assertEquals(AngleUnit.RAD, viewModel.uiState.value.angleUnit)

        viewModel.toggleSound()
        assertFalse(viewModel.uiState.value.isSoundEnabled)

        viewModel.toggleHaptics()
        assertFalse(viewModel.uiState.value.isHapticsEnabled)
    }

    @Test
    fun testDecimalInput() {
        viewModel.onDigit("3")
        viewModel.onDecimal()
        viewModel.onDigit("1")
        viewModel.onDigit("4")
        assertEquals("3.14", viewModel.uiState.value.displayValue)

        // Prevent duplicate decimal
        viewModel.onDecimal()
        assertEquals("3.14", viewModel.uiState.value.displayValue)
    }
}
