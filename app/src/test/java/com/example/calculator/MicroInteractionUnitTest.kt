package com.example.calculator

import com.example.fakes.FakeCalculationDao

import android.os.Build
import android.view.HapticFeedbackConstants
import com.example.audio.HapticType
import com.example.audio.TactileFeedbackManager
import com.example.data.local.CalculationEntity
import com.example.data.local.CalculationRepository
import com.example.math.ConversionCategory
import com.example.math.MatrixOperation
import com.example.viewmodel.CalculatorViewModel
import com.example.viewmodel.GraphingViewModel
import com.example.viewmodel.MatrixViewModel
import com.example.viewmodel.PendingUndoBatch
import com.example.viewmodel.UnitConverterViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class MicroInteractionUnitTest {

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
    fun pendingUndoBatch_accumulatesRapidDeletes_andPreventsDuplicateRestore() {
        val batch = PendingUndoBatch<CalculationEntity, Long> { it.id }

        val e1 = CalculationEntity(id = 10L, expression = "2+2", result = "4", timestamp = 1000L)
        val e2 = CalculationEntity(id = 11L, expression = "3*5", result = "15", timestamp = 2000L)
        val e3 = CalculationEntity(id = 12L, expression = "9-4", result = "5", timestamp = 3000L)

        val snap1 = batch.recordDeletion(e1)
        assertEquals(1, snap1.items.size)
        assertEquals(1L, snap1.version)

        val snap2 = batch.recordDeletion(e2)
        assertEquals(2, snap2.items.size)
        assertEquals(2L, snap2.version)

        // Duplicate deletion of same ID must deduplicate by entity ID
        val snap3 = batch.recordDeletion(e2)
        assertEquals(2, snap3.items.size)
        assertEquals(3L, snap3.version)

        val snap4 = batch.recordDeletion(e3)
        assertEquals(3, snap4.items.size)
        assertEquals(listOf(10L, 11L, 12L), snap4.items.map { it.id })

        // First undo drains all 3 items atomically
        val restoredFirst = batch.consumeForUndo()
        assertEquals(listOf(e1, e2, e3), restoredFirst)
        assertEquals(0, batch.pendingCount())

        // Second undo (e.g. rapid double-tap) must NOT restore duplicates
        val restoredSecond = batch.consumeForUndo()
        assertTrue(restoredSecond.isEmpty())
    }

    @Test
    fun pendingUndoBatch_timeoutOnlyExpiresMatchingVersion() {
        val batch = PendingUndoBatch<CalculationEntity, Long> { it.id }

        val e1 = CalculationEntity(id = 1L, expression = "1+1", result = "2", timestamp = 100L)
        val e2 = CalculationEntity(id = 2L, expression = "2+3", result = "5", timestamp = 200L)

        val v1 = batch.recordDeletion(e1).version
        val v2 = batch.recordDeletion(e2).version

        // Stale snackbar dismiss for v1 must NOT drop newer pending items
        batch.expireIfVersionMatches(v1)
        assertEquals(2, batch.pendingCount())

        // Timeout for latest version v2 clears pending batch cleanly
        batch.expireIfVersionMatches(v2)
        assertEquals(0, batch.pendingCount())
        assertTrue(batch.consumeForUndo().isEmpty())
    }

    @Test
    fun matrixViewModel_computeEventId_incrementsOnlyOnExplicitCompute() {
        val vm = MatrixViewModel()
        assertEquals(0L, vm.uiState.value.computeEventId)

        // Cell edits and operation switches must NOT trigger computeEventId
        vm.updateCell(isMatrixA = true, row = 0, col = 0, value = "4")
        vm.updateCell(isMatrixA = true, row = 0, col = 1, value = "1")
        vm.updateCell(isMatrixA = true, row = 1, col = 0, value = "2")
        vm.updateCell(isMatrixA = true, row = 1, col = 1, value = "3")
        vm.selectOperation(MatrixOperation.DETERMINANT)
        assertEquals(0L, vm.uiState.value.computeEventId)

        // Explicit valid compute increments once
        vm.compute()
        assertEquals(1L, vm.uiState.value.computeEventId)
        assertNotNull(vm.uiState.value.result)

        // Switching to singular matrix and computing error also increments once
        vm.clearMatrix(isMatrixA = true)
        vm.selectOperation(MatrixOperation.INVERSE)
        assertEquals(1L, vm.uiState.value.computeEventId)
        vm.compute()
        assertEquals(2L, vm.uiState.value.computeEventId)
    }

    @Test
    fun calculatorViewModel_evaluationAndErrorEventIds_incrementOncePerRelevantEvent() = runTest {
        val repo = CalculationRepository(FakeCalculationDao())
        val vm = CalculatorViewModel(repo)
        advanceUntilIdle()

        assertEquals(0L, vm.sessionState.value.evaluationEventId)
        assertEquals(0L, vm.sessionState.value.errorEventId)

        // No-op equals on default "0" should not fire evaluation or error events
        vm.onEquals()
        assertEquals(0L, vm.sessionState.value.evaluationEventId)
        assertEquals(0L, vm.sessionState.value.errorEventId)

        // Typing expression should not increment event counters
        vm.onDigit("7")
        vm.onOperator("+")
        vm.onDigit("8")
        assertEquals(0L, vm.sessionState.value.evaluationEventId)
        assertEquals(0L, vm.sessionState.value.errorEventId)

        // Valid evaluation increments evaluationEventId only
        vm.onEquals()
        advanceUntilIdle()
        assertEquals("15", vm.sessionState.value.displayValue)
        assertEquals(1L, vm.sessionState.value.evaluationEventId)
        assertEquals(0L, vm.sessionState.value.errorEventId)

        // Division by zero increments errorEventId only
        vm.onClear()
        vm.onDigit("5")
        vm.onOperator("/")
        vm.onDigit("0")
        vm.onEquals()
        advanceUntilIdle()
        assertTrue(vm.sessionState.value.hasError)
        assertEquals(1L, vm.sessionState.value.evaluationEventId)
        assertEquals(1L, vm.sessionState.value.errorEventId)
    }

    @Test
    fun unitConverterViewModel_errorEventId_triggersOncePerNewErrorNotRepeatedKeystrokes() {
        val vm = UnitConverterViewModel()
        assertEquals(0L, vm.uiState.value.errorEventId)
        assertNull(vm.uiState.value.errorMessage)

        // Invalid input increments once
        vm.onInputChanged("abc")
        assertNotNull(vm.uiState.value.errorMessage)
        assertEquals(1L, vm.uiState.value.errorEventId)

        // Continuing to type invalid characters with same error message does NOT re-increment
        vm.onInputChanged("abcd")
        assertEquals(1L, vm.uiState.value.errorEventId)

        // Valid recovery clears error without incrementing
        vm.onInputChanged("25")
        assertNull(vm.uiState.value.errorMessage)
        assertEquals(1L, vm.uiState.value.errorEventId)

        // New invalid input increments again
        vm.onInputChanged("xyz")
        assertEquals(2L, vm.uiState.value.errorEventId)

        // Temperature below absolute zero transitions to a distinct error message -> increments
        vm.selectCategory(ConversionCategory.TEMPERATURE)
        vm.onInputChanged("-300")
        assertNotNull(vm.uiState.value.errorMessage)
        assertEquals(3L, vm.uiState.value.errorEventId)
    }

    @Test
    fun graphingViewModel_addSuccessAndErrorEventIds_incrementOncePerAction() {
        val vm = GraphingViewModel()
        assertEquals(0L, vm.uiState.value.addSuccessEventId)
        assertEquals(0L, vm.uiState.value.errorEventId)

        // Typing alone never fires event IDs
        vm.onInputChanged("sin(x)")
        assertEquals(0L, vm.uiState.value.addSuccessEventId)
        assertEquals(0L, vm.uiState.value.errorEventId)

        // Valid add increments addSuccessEventId only
        vm.addFunction()
        assertEquals(1L, vm.uiState.value.addSuccessEventId)
        assertEquals(0L, vm.uiState.value.errorEventId)

        // Empty input add increments errorEventId only
        vm.onInputChanged("   ")
        vm.addFunction()
        assertEquals(1L, vm.uiState.value.addSuccessEventId)
        assertEquals(1L, vm.uiState.value.errorEventId)

        // Syntax error increments errorEventId only
        vm.onInputChanged("sin(")
        vm.addFunction()
        assertEquals(1L, vm.uiState.value.addSuccessEventId)
        assertEquals(2L, vm.uiState.value.errorEventId)
    }

    @Test
    fun tactileFeedbackManager_resolveFeedbackConstant_mapsSafelyAcrossApiLevels() {
        // API 24 (minSdk) fallbacks
        assertEquals(
            HapticFeedbackConstants.VIRTUAL_KEY,
            TactileFeedbackManager.resolveFeedbackConstant(HapticType.KEY_PRESS, Build.VERSION_CODES.N)
        )
        assertEquals(
            HapticFeedbackConstants.CONTEXT_CLICK,
            TactileFeedbackManager.resolveFeedbackConstant(HapticType.CONFIRM, Build.VERSION_CODES.N)
        )
        assertEquals(
            HapticFeedbackConstants.LONG_PRESS,
            TactileFeedbackManager.resolveFeedbackConstant(HapticType.REJECT, Build.VERSION_CODES.N)
        )
        assertEquals(
            HapticFeedbackConstants.CONTEXT_CLICK,
            TactileFeedbackManager.resolveFeedbackConstant(HapticType.TOGGLE, Build.VERSION_CODES.N)
        )
        assertEquals(
            HapticFeedbackConstants.CLOCK_TICK,
            TactileFeedbackManager.resolveFeedbackConstant(HapticType.TICK, Build.VERSION_CODES.N)
        )

        // API 27 (O_MR1) unlocks KEYBOARD_PRESS
        assertEquals(
            HapticFeedbackConstants.KEYBOARD_PRESS,
            TactileFeedbackManager.resolveFeedbackConstant(HapticType.KEY_PRESS, Build.VERSION_CODES.O_MR1)
        )

        // API 30 (R) unlocks CONFIRM and REJECT
        assertEquals(
            HapticFeedbackConstants.CONFIRM,
            TactileFeedbackManager.resolveFeedbackConstant(HapticType.CONFIRM, Build.VERSION_CODES.R)
        )
        assertEquals(
            HapticFeedbackConstants.REJECT,
            TactileFeedbackManager.resolveFeedbackConstant(HapticType.REJECT, Build.VERSION_CODES.R)
        )
    }
}
