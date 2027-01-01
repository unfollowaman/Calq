package com.example.persistence

import android.content.Context
import android.database.sqlite.SQLiteException
import android.os.Bundle
import android.provider.Settings
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.width
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import androidx.compose.ui.unit.dp
import androidx.lifecycle.SavedStateHandle
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import com.example.data.local.CalculationDao
import com.example.data.local.CalculationEntity
import com.example.data.local.CalculationRepository
import com.example.data.local.CalqDatabase
import com.example.data.local.SavedCalculationDao
import com.example.data.local.SavedCalculationEntity
import com.example.data.local.SavedCalculationRepository
import com.example.math.ConversionCategory
import com.example.math.NumberFormatStyle
import com.example.ui.screens.UnitConverterScreen
import com.example.ui.components.LocalIsDrawerOpen
import com.example.ui.theme.CalqMotion
import com.example.ui.theme.CalqTheme
import com.example.viewmodel.FormulaLibraryViewModel
import com.example.viewmodel.UnitConverterViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.runTest
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36], qualifiers = "w412dp-h844dp")
class Phase4SecondaryAndDbEfficiencyRobolectricTest {

    @get:Rule
    val composeTestRule = createComposeRule()

    private lateinit var context: Context
    private lateinit var database: CalqDatabase

    @Before
    fun setup() {
        context = ApplicationProvider.getApplicationContext()
        Settings.Global.putFloat(context.contentResolver, Settings.Global.ANIMATOR_DURATION_SCALE, 1f)
        database = Room.inMemoryDatabaseBuilder(context, CalqDatabase::class.java)
            .allowMainThreadQueries()
            .build()
    }

    @After
    fun tearDown() {
        Settings.Global.putFloat(context.contentResolver, Settings.Global.ANIMATOR_DURATION_SCALE, 1f)
        database.close()
    }

    // ---- Area 1: Unit Converter Caret Animation ----

    @Test
    fun unitConverter_caretStopsBlinkingAfterCycleLimit_resumesOnEdit_andDoesNotRecomposeWhileBlinking() {
        val vm = UnitConverterViewModel()
        var outerRecomposeCount = 0

        composeTestRule.setContent {
            CalqTheme(darkTheme = false) {
                Box(modifier = Modifier.width(412.dp).height(844.dp)) {
                    SideEffect { outerRecomposeCount++ }
                    UnitConverterScreen(
                        viewModel = vm,
                        numberFormat = NumberFormatStyle.STANDARD,
                        onOpenMenu = {},
                        onNavigateBack = {}
                    )
                }
            }
        }
        composeTestRule.waitForIdle()

        // Wait past full bounded blink window (5 cycles * 2 * 530ms = 5300ms).
        // Because caret stops blinking and never reads animated value during composition,
        // waitForIdle settles cleanly and outerRecomposeCount stays flat.
        val countAfterSettledInit = outerRecomposeCount
        val blinkWindowMs = (CalqMotion.caretBlinkCycleCount * 2 * CalqMotion.caretBlinkPeriodMs).toLong()
        composeTestRule.mainClock.advanceTimeBy(blinkWindowMs + 250L)
        composeTestRule.waitForIdle()
        assertEquals(countAfterSettledInit, outerRecomposeCount)

        // Digit input wakes caret and updates value cleanly
        composeTestRule.onNodeWithTag("converter_key_5").performClick()
        composeTestRule.waitForIdle()
        assertEquals("15", vm.uiState.value.inputText)

        // Backspace & double zero & tap-to-focus work cleanly and settle after blink window
        composeTestRule.onNodeWithTag("converter_key_backspace").performClick()
        composeTestRule.onNodeWithTag("converter_key_00").performClick()
        composeTestRule.onNodeWithTag("converter_input_field").performClick()
        composeTestRule.waitForIdle()
        assertEquals("100", vm.uiState.value.inputText)

        // Verify clearing into empty-value caret state also settles cleanly past blink window
        composeTestRule.onNodeWithTag("converter_clear_button").performClick()
        composeTestRule.waitForIdle()
        assertEquals("", vm.uiState.value.inputText)
        composeTestRule.mainClock.advanceTimeBy(blinkWindowMs + 250L)
        composeTestRule.waitForIdle()

        // Negative sign toggle & digit work cleanly on empty input
        vm.selectCategory(ConversionCategory.TEMPERATURE)
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("converter_toggle_sign_button").performClick()
        composeTestRule.onNodeWithTag("converter_key_4").performClick()
        composeTestRule.waitForIdle()
        assertEquals("-4", vm.uiState.value.inputText)
    }

    @Test
    fun unitConverter_reducedMotionAndDrawerOpen_keepCaretStableWithoutInfiniteLoop() {
        val vm = UnitConverterViewModel()
        var drawerOpen by mutableStateOf(false)

        Settings.Global.putFloat(context.contentResolver, Settings.Global.ANIMATOR_DURATION_SCALE, 0f)
        composeTestRule.setContent {
            CompositionLocalProvider(LocalIsDrawerOpen provides drawerOpen) {
                CalqTheme(darkTheme = true) {
                    Box(modifier = Modifier.width(412.dp).height(844.dp)) {
                        UnitConverterScreen(
                            viewModel = vm,
                            numberFormat = NumberFormatStyle.STANDARD,
                            onOpenMenu = {},
                            onNavigateBack = {}
                        )
                    }
                }
            }
        }
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("converter_key_7").performClick()
        composeTestRule.waitForIdle()
        assertEquals("17", vm.uiState.value.inputText)

        Settings.Global.putFloat(context.contentResolver, Settings.Global.ANIMATOR_DURATION_SCALE, 1f)
        drawerOpen = true
        composeTestRule.waitForIdle()
        drawerOpen = false
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("converter_input_value_text").assertIsDisplayed()
    }

    // ---- Area 2: True Android SavedStateHandle Bundle Roundtrip ----

    @Test
    fun formulaLibrary_savedStateHandle_survivesRealBundleSaveAndRestoreWithoutNestedBundles() {
        val originalHandle = SavedStateHandle()
        val vm = FormulaLibraryViewModel(savedStateHandle = originalHandle)
        assertTrue(vm.openFormulaById("geo_pythagorean"))
        vm.onScalarInputChanged("leg_a", "6")
        vm.onScalarInputChanged("leg_b", "8")
        vm.calculateFormula()

        val savedBundle: Bundle = originalHandle.savedStateProvider().saveState()
        val savedKeys = savedBundle.getStringArrayList("keys").orEmpty()
        assertEquals(listOf(FormulaLibraryViewModel.KEY_DETAIL_SNAPSHOT), savedKeys)
        @Suppress("DEPRECATION")
        val savedValues = savedBundle.get("values") as? List<*> ?: emptyList<Any?>()
        assertEquals(1, savedValues.size)
        assertTrue(savedValues.first() is String)
        assertFalse(savedValues.any { it is Bundle })

        val recreatedHandle = SavedStateHandle.createHandle(savedBundle, null)
        val recreatedVm = FormulaLibraryViewModel(savedStateHandle = recreatedHandle)
        assertEquals("geo_pythagorean", recreatedVm.uiState.value.selectedFormula?.id)
        assertEquals("6", recreatedVm.uiState.value.calculatorState.scalarInputs["leg_a"])
        assertEquals("8", recreatedVm.uiState.value.calculatorState.scalarInputs["leg_b"])
        assertTrue(recreatedVm.uiState.value.calculatorState.result != null)
    }

    // ---- Area 4: Room Transaction Atomicity, Rollback & Batch Operations ----

    @Test
    fun roomCalculationRepository_concurrentSavesMaintainRetentionLimitAtomically() = runTest {
        val dao = database.calculationDao()
        val repo = CalculationRepository(dao, retentionLimit = 5)

        coroutineScope {
            repeat(24) { idx ->
                launch(Dispatchers.IO) {
                    repo.saveCalculation(expression = "$idx+1", result = "${idx + 1}")
                }
            }
        }

        val count = dao.getCount()
        assertEquals(5, count)
        val recent = repo.recentCalculations.first()
        assertEquals(5, recent.size)
    }

    @Test
    fun roomCalculationDao_insertAndTrimRollsBackEntireTransactionOnTrimFailure() = runTest {
        val realDao = database.calculationDao()
        val seed = CalculationEntity(id = 1L, expression = "1+1", result = "2", timestamp = 1_000L)
        realDao.insertCalculation(seed)
        assertEquals(1, realDao.getCount())

        // Install a SQLite trigger that aborts inside DELETE (trimOldCalculations) after insert succeeded
        database.openHelper.writableDatabase.execSQL(
            """
            CREATE TRIGGER fail_trim_trigger
            BEFORE DELETE ON calculations
            BEGIN
                SELECT RAISE(ABORT, 'simulated trim failure');
            END;
            """.trimIndent()
        )

        val failingRepo = CalculationRepository(realDao, retentionLimit = 1)
        var threw = false
        try {
            failingRepo.saveCalculation(expression = "2+2", result = "4")
        } catch (_: SQLiteException) {
            threw = true
        }
        assertTrue("Expected SQLiteException from trim failure", threw)

        // Because insertAndTrimCalculation runs in @Transaction, the inserted "2+2" row was rolled back!
        val rows = realDao.getRecentCalculations(10).first()
        assertEquals(listOf(seed), rows)

        // Batch restoreCalculationsAndTrim also rolls back atomically when trim fails
        threw = false
        try {
            failingRepo.restoreCalculations(
                listOf(
                    CalculationEntity(id = 10L, expression = "3+3", result = "6", timestamp = 2_000L),
                    CalculationEntity(id = 11L, expression = "4+4", result = "8", timestamp = 3_000L)
                )
            )
        } catch (_: SQLiteException) {
            threw = true
        }
        assertTrue("Expected SQLiteException from batch restore trim failure", threw)
        assertEquals(listOf(seed), realDao.getRecentCalculations(10).first())

        database.openHelper.writableDatabase.execSQL("DROP TRIGGER fail_trim_trigger")
    }

    @Test
    fun roomBatchRestore_replacesDuplicateIds_preservesOrderingAndRollsBackSavedBatchOnFailure() = runTest {
        val calcDao = database.calculationDao()
        val calcRepo = CalculationRepository(calcDao, retentionLimit = 10)

        val existing = CalculationEntity(id = 50L, expression = "5+5", result = "10", timestamp = 1_000L)
        calcRepo.restoreCalculation(existing)

        // Batch restore with duplicate id = 50L (updated expression/result) plus new rows
        val updated50 = CalculationEntity(id = 50L, expression = "5*5", result = "25", timestamp = 2_500L)
        val new51 = CalculationEntity(id = 51L, expression = "6*6", result = "36", timestamp = 3_500L)
        val new52 = CalculationEntity(id = 52L, expression = "7*7", result = "49", timestamp = 1_500L)
        calcRepo.restoreCalculations(listOf(updated50, new51, new52))

        val recent = calcRepo.recentCalculations.first()
        assertEquals(3, recent.size)
        assertEquals(listOf(new51, updated50, new52), recent)

        // Saved calculations batch restore & rollback check
        val savedDao = database.savedCalculationDao()
        val savedRepo = SavedCalculationRepository(savedDao)
        val s1 = SavedCalculationEntity(id = 100L, title = "First", expression = "1+2", result = "3", timestamp = 1_000L)
        savedRepo.restoreSavedCalculation(s1)

        // Trigger failure on duplicate title "FAIL"
        database.openHelper.writableDatabase.execSQL(
            """
            CREATE TRIGGER fail_saved_insert
            BEFORE INSERT ON saved_calculations
            WHEN NEW.title = 'FAIL'
            BEGIN
                SELECT RAISE(ABORT, 'simulated batch saved insert failure');
            END;
            """.trimIndent()
        )
        val failingBatch = listOf(
            SavedCalculationEntity(id = 101L, title = "Valid", expression = "2+3", result = "5", timestamp = 2_000L),
            SavedCalculationEntity(id = 102L, title = "FAIL", expression = "bad", result = "0", timestamp = 3_000L)
        )
        var savedThrew = false
        try {
            savedRepo.restoreSavedCalculations(failingBatch)
        } catch (_: SQLiteException) {
            savedThrew = true
        }
        assertTrue(savedThrew)
        // Row 101L inserted before the failure in the same transaction was rolled back!
        assertEquals(listOf(s1), savedRepo.savedCalculations.first())

        database.openHelper.writableDatabase.execSQL("DROP TRIGGER fail_saved_insert")

        // Succeeding batch restores both in DESC timestamp order
        val s2 = SavedCalculationEntity(id = 101L, title = "Second", expression = "2+3", result = "5", timestamp = 2_000L)
        val s3 = SavedCalculationEntity(id = 102L, title = "Third", expression = "3+4", result = "7", timestamp = 3_000L)
        savedRepo.restoreSavedCalculations(listOf(s2, s3))
        assertEquals(listOf(s3, s2, s1), savedRepo.savedCalculations.first())
    }
}
