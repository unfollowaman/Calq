package com.example.calculator

import com.example.fakes.FakeCalculationDao

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.local.CalculationEntity
import com.example.data.local.CalculationRepository
import com.example.data.local.SavedCalculationEntity
import com.example.data.preferences.InMemoryPreferencesRepository
import com.example.math.AngleUnit
import com.example.math.SaveValidationResult
import com.example.ui.screens.DisplayVanishBuffer
import com.example.viewmodel.CalculatorMode
import com.example.viewmodel.CalculatorViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNotSame
import org.junit.Assert.assertSame
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class Phase2CalculatorHotPathTest {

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
    fun hotPathInputAndHistoryUpdates_doNotProjectLegacyUiStateWhenOnlySessionStateUsed() = runTest {
        val dao = FakeCalculationDao()
        val prefs = InMemoryPreferencesRepository()
        val vm = CalculatorViewModel(CalculationRepository(dao), prefs)
        advanceUntilIdle()

        val observedSessions = mutableListOf<String>()
        val collectJob = launch {
            vm.sessionState.collect { observedSessions.add(it.expression) }
        }
        advanceUntilIdle()

        // Drive heavy typing, functions, equals, history write, toggles, and clear
        vm.onDigit("1")
        vm.onDigit("2")
        vm.onOperator("+")
        vm.onDigit("8")
        vm.onEquals()
        advanceUntilIdle()

        vm.onDigit("5")
        vm.onScientificFunction("sqr")
        vm.onEquals()
        advanceUntilIdle()

        vm.toggleMode()
        vm.toggleInverse()
        vm.toggleAngleUnit()
        vm.onScientificFunction("sin")
        vm.onDigit("3")
        vm.onDigit("0")
        vm.onParenthesis(false)
        vm.onClear()
        advanceUntilIdle()

        // Zero legacy CalculatorUiState mirror allocations occurred while updating session & history
        assertEquals(0, vm.legacyUiStateProjectionCount)
        assertTrue(observedSessions.isNotEmpty())
        assertEquals(2, vm.historyEntries.value.size)
        assertTrue(vm.hasHistory.value)
        assertEquals(CalculatorMode.SCIENTIFIC, vm.mode.value)
        assertEquals("", vm.sessionState.value.expression)
        assertEquals("0", vm.sessionState.value.displayValue)

        // When legacy compatibility uiState IS accessed synchronously or collected, it stays accurate & cached
        val compat1 = vm.uiState.value
        val compat2 = vm.uiState.value
        assertEquals(1, vm.legacyUiStateProjectionCount)
        assertSame(compat1, compat2)
        assertEquals(2, compat1.persistedHistory.size)
        assertEquals("0", compat1.displayValue)

        val collectedCompat = vm.uiState.first()
        assertEquals(compat1, collectedCompat)
        assertEquals(1, vm.legacyUiStateProjectionCount)

        collectJob.cancel()
    }

    @Test
    fun precomputedSaveValidation_matchesAllValidityStatesAndRecoversAcrossRapidChanges() = runTest {
        val vm = CalculatorViewModel()

        // Initial resting state is invalid
        assertFalse(vm.sessionState.value.canSaveCalculation)
        assertTrue(vm.sessionState.value.saveValidation is SaveValidationResult.Invalid)

        // Single plain number IS valid & saveable
        vm.onDigit("4")
        vm.onDigit("2")
        assertTrue(vm.sessionState.value.canSaveCalculation)
        val plainValid = vm.sessionState.value.saveValidation as SaveValidationResult.Valid
        assertEquals("42", plainValid.expression)
        assertEquals("42", plainValid.canonicalResult)

        // Trailing operator -> invalid
        vm.onOperator("+")
        assertFalse(vm.sessionState.value.canSaveCalculation)
        assertTrue(vm.sessionState.value.saveValidation is SaveValidationResult.Invalid)

        // Completing operand -> valid immediately with canonical result
        vm.onDigit("8")
        assertTrue(vm.sessionState.value.canSaveCalculation)
        val exprValid = vm.sessionState.value.saveValidation as SaveValidationResult.Valid
        assertEquals("42 + 8", exprValid.expression)
        assertEquals("50", exprValid.canonicalResult)

        // Equals preserves valid save state
        vm.onEquals()
        assertTrue(vm.sessionState.value.canSaveCalculation)
        val eqValid = vm.sessionState.value.saveValidation as SaveValidationResult.Valid
        assertEquals("42 + 8", eqValid.expression)
        assertEquals("50", eqValid.canonicalResult)

        // Division by zero -> invalid both live and after equals
        vm.onClear()
        assertFalse(vm.sessionState.value.canSaveCalculation)
        vm.onDigit("5")
        vm.onOperator("÷")
        vm.onDigit("0")
        assertFalse(vm.sessionState.value.canSaveCalculation)
        assertTrue(vm.sessionState.value.isResultErrorState)
        vm.onEquals()
        assertTrue(vm.sessionState.value.hasError)
        assertFalse(vm.sessionState.value.canSaveCalculation)

        // Unclosed function & empty parentheses -> invalid
        vm.onClear()
        vm.onScientificFunction("sin") // "sin("
        assertFalse(vm.sessionState.value.canSaveCalculation)
        vm.onParenthesis(false) // "sin()"
        assertFalse(vm.sessionState.value.canSaveCalculation)

        // Domain error sqrt(-1) -> invalid
        vm.onClear()
        vm.onScientificFunction("sqrt")
        vm.onOperator("-")
        vm.onDigit("1")
        vm.onParenthesis(false)
        assertFalse(vm.sessionState.value.canSaveCalculation)

        // Angle unit change updates saveValidation canonical result cleanly
        vm.onClear()
        vm.onScientificFunction("sin")
        vm.onDigit("9")
        vm.onDigit("0")
        vm.onParenthesis(false)
        val degValid = vm.sessionState.value.saveValidation as SaveValidationResult.Valid
        assertEquals("1", degValid.canonicalResult)
        vm.toggleAngleUnit()
        assertEquals(AngleUnit.RAD, vm.sessionState.value.angleUnit)
        val radValid = vm.sessionState.value.saveValidation as SaveValidationResult.Valid
        assertTrue(radValid.canonicalResult.startsWith("0.8939"))

        // Recalling saved or history item preserves exact validity
        vm.onClear()
        assertFalse(vm.sessionState.value.canSaveCalculation)
        vm.recallCalculation(CalculationEntity(id = 7L, expression = "15 × 4", result = "60"))
        val recalledValid = vm.sessionState.value.saveValidation as SaveValidationResult.Valid
        assertEquals("15 × 4", recalledValid.expression)
        assertEquals("60", recalledValid.canonicalResult)

        vm.onClear()
        vm.recallSavedCalculation(
            SavedCalculationEntity(
                id = 2L,
                title = "Sample",
                expression = "100 ÷ 4",
                result = "25",
                timestamp = 1L
            )
        )
        val savedRecalled = vm.sessionState.value.saveValidation as SaveValidationResult.Valid
        assertEquals("100 ÷ 4", savedRecalled.expression)
        assertEquals("25", savedRecalled.canonicalResult)
    }

    @Test
    fun displayVanishBuffer_zeroAllocationsDuringTypingAndSingleAllocationPerClearEvent() {
        val buffer = DisplayVanishBuffer()

        // Simulate 120 normal keystroke / live preview / cursor / theme compositions at clearEventId == lastHandledClearEventId
        for (i in 1..120) {
            buffer.recordCurrent(
                expression = "125 + $i",
                primaryResult = "${125 + i}",
                resultFontSize = 48.sp,
                primaryResultColor = Color.Black,
                isErrorState = false,
                supportingErrorText = null,
                expressionFontSize = 22.sp,
                lineSpacing = 8.dp
            )
        }
        assertTrue(buffer.hasRecordedContent)
        assertEquals(0, buffer.snapshotAllocationsCount)

        // First clear transition acquires exactly 1 immutable DisplayVanishSnapshot even when queried in both
        // pre-effect composition (activeGhost) and LaunchedEffect(clearEventId)
        val composeFrameSnapshot = buffer.acquireSnapshotForClear(clearEventId = 1L)
        val effectSnapshot = buffer.acquireSnapshotForClear(clearEventId = 1L)
        assertNotNull(composeFrameSnapshot)
        assertSame(composeFrameSnapshot, effectSnapshot)
        assertEquals("125 + 120", composeFrameSnapshot?.expression)
        assertEquals("245", composeFrameSnapshot?.primaryResult)
        assertEquals(1, buffer.snapshotAllocationsCount)

        // Release snapshot after vanish completion/interruption and record new session content
        buffer.releaseCapturedSnapshot()
        buffer.recordCurrent(
            expression = "9 × 9",
            primaryResult = "81",
            resultFontSize = 48.sp,
            primaryResultColor = Color.Black,
            isErrorState = false,
            supportingErrorText = null,
            expressionFontSize = 22.sp,
            lineSpacing = 8.dp
        )
        assertEquals(1, buffer.snapshotAllocationsCount)

        val secondSnapshot = buffer.acquireSnapshotForClear(clearEventId = 2L)
        assertNotNull(secondSnapshot)
        assertNotSame(composeFrameSnapshot, secondSnapshot)
        assertEquals("9 × 9", secondSnapshot?.expression)
        assertEquals("81", secondSnapshot?.primaryResult)
        assertEquals(2, buffer.snapshotAllocationsCount)
    }

    @Test
    fun rapidInputBurstAndCursorEdits_maintainConsistentSessionStateAndHistoryOrdering() = runTest {
        val dao = FakeCalculationDao()
        val vm = CalculatorViewModel(CalculationRepository(dao))
        advanceUntilIdle()

        // Burst 1: 10 + 25 = 35
        vm.onDigit("1")
        vm.onDigit("0")
        vm.onOperator("+")
        vm.onDigit("2")
        vm.onDigit("5")
        vm.onEquals()
        advanceUntilIdle()
        assertEquals("35", vm.sessionState.value.displayValue)

        // Edit via cursor inside expression: insert '0' after "10 + 2" -> "10 + 205" -> preview 215
        vm.setCursorIndex(6) // "10 + 2|"
        vm.onDigit("0")
        assertEquals("10 + 205", vm.sessionState.value.expression)
        assertEquals("215", vm.sessionState.value.primaryResultText)
        vm.onEquals()
        advanceUntilIdle()

        // History preserves most recent first ordering
        val history = vm.historyEntries.value
        assertEquals(2, history.size)
        assertEquals("10 + 205", history[0].expression)
        assertEquals("215", history[0].result)
        assertEquals("10 + 25", history[1].expression)
        assertEquals("35", history[1].result)
    }
}
