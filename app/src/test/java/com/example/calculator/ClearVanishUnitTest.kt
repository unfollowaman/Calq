package com.example.calculator

import com.example.fakes.FakeCalculationDao

import com.example.data.local.CalculationRepository
import com.example.ui.theme.CalqMotion
import com.example.viewmodel.CalculatorViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class ClearVanishUnitTest {

    private val testDispatcher = StandardTestDispatcher()

    @Before
    fun setup() {
        Dispatchers.setMain(testDispatcher)
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    @Test
    fun calqMotion_numeralVanishTokensAreCrispAndRestrained() {
        assertTrue(CalqMotion.clearVanishDurationMs in 140..220)
        assertTrue(CalqMotion.clearZeroSettleDelayMs in 40..100)
        assertTrue(CalqMotion.clearZeroSettleDurationMs in 100..180)
        assertTrue(CalqMotion.allClearPulseDurationMs in 120..180)
        assertTrue(CalqMotion.clearVanishScale in 0.94f..0.99f)
        assertTrue(CalqMotion.clearExpressionVanishScale in 0.95f..0.995f)
        assertTrue(CalqMotion.clearVanishLiftDp in 4f..12f)
        assertTrue(CalqMotion.clearExpressionLiftDp in 2f..10f)
        assertTrue(CalqMotion.clearVanishBlurDp in 0f..3f)
    }

    @Test
    fun onClear_tracksClearEventIdAndContentFlag_withoutDisturbingEvalOrHistory() = runTest {
        val dao = FakeCalculationDao()
        val vm = CalculatorViewModel(CalculationRepository(dao))
        advanceUntilIdle()

        assertEquals(0L, vm.uiState.value.clearEventId)
        assertFalse(vm.uiState.value.lastClearHadContent)

        // AC at rest ("0") increments clearEventId with lastClearHadContent = false
        vm.onClear()
        assertEquals(1L, vm.uiState.value.clearEventId)
        assertFalse(vm.uiState.value.lastClearHadContent)
        assertEquals(0L, vm.uiState.value.evaluationEventId)
        assertEquals(0L, vm.uiState.value.errorEventId)

        // Typing expression and tapping C sets lastClearHadContent = true
        vm.onDigit("1")
        vm.onDigit("2")
        vm.onOperator("+")
        vm.onDigit("8")
        vm.onEquals()
        advanceUntilIdle()
        assertEquals(1, dao.getCount())
        assertEquals("20", vm.uiState.value.displayValue)

        vm.onClear()
        assertEquals(2L, vm.uiState.value.clearEventId)
        assertTrue(vm.uiState.value.lastClearHadContent)
        assertEquals("", vm.uiState.value.expression)
        assertEquals("0", vm.uiState.value.displayValue)
        assertEquals(1L, vm.uiState.value.evaluationEventId)
        // Saved history entry must remain intact after C
        assertEquals(1, dao.getCount())

        // Clearing an error state also counts as having content
        vm.onDigit("9")
        vm.onOperator("/")
        vm.onDigit("0")
        vm.onEquals()
        advanceUntilIdle()
        assertTrue(vm.uiState.value.hasError)

        vm.onClear()
        assertEquals(3L, vm.uiState.value.clearEventId)
        assertTrue(vm.uiState.value.lastClearHadContent)
        assertFalse(vm.uiState.value.hasError)
        assertEquals("0", vm.uiState.value.displayValue)

        // Subsequent AC at rest sets lastClearHadContent = false again
        vm.onClear()
        assertEquals(4L, vm.uiState.value.clearEventId)
        assertFalse(vm.uiState.value.lastClearHadContent)
    }
}
