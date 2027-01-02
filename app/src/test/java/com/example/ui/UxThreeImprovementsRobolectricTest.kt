package com.example.ui

import android.content.ClipboardManager
import android.content.Context
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.width
import androidx.compose.ui.Modifier
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertTextEquals
import androidx.compose.ui.test.click
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performTextInput
import androidx.compose.ui.test.performTouchInput
import androidx.compose.ui.unit.dp
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import com.example.audio.TactileFeedbackManager
import com.example.data.local.CalculationEntity
import com.example.data.local.CalculationRepository
import com.example.data.local.CalqDatabase
import com.example.data.local.SavedCalculationEntity
import com.example.data.local.SavedCalculationRepository
import com.example.math.AngleUnit
import com.example.math.NumberFormatStyle
import com.example.ui.screens.CalculatorScreen
import com.example.ui.screens.HistoryScreen
import com.example.ui.screens.SavedCalculationsScreen
import com.example.ui.screens.filterHistoryEntries
import com.example.ui.screens.filterSavedCalculations
import com.example.ui.theme.CalqTheme
import com.example.viewmodel.CalculatorViewModel
import com.example.viewmodel.SavedCalculationsViewModel
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [33], qualifiers = "w412dp-h915dp-xxhdpi")
class UxThreeImprovementsRobolectricTest {

    @get:Rule
    val composeTestRule = createComposeRule()

    private val context: Context = ApplicationProvider.getApplicationContext()

    private fun createInMemoryDb(): CalqDatabase {
        return Room.inMemoryDatabaseBuilder(context, CalqDatabase::class.java)
            .allowMainThreadQueries()
            .setQueryExecutor { it.run() }
            .setTransactionExecutor { it.run() }
            .build()
    }

    @Test
    fun tapMainResult_copiesValueAndShowsCopiedFeedback() {
        val calcVm = CalculatorViewModel()
        calcVm.onDigit("4")
        calcVm.onDigit("2")
        calcVm.onOperator("+")
        calcVm.onDigit("8")
        calcVm.onEquals()

        val tactile = TactileFeedbackManager(context)
        try {
            composeTestRule.setContent {
                CalqTheme(darkTheme = false) {
                    Box(modifier = Modifier.width(412.dp).height(915.dp)) {
                        CalculatorScreen(
                            viewModel = calcVm,
                            soundManager = tactile,
                            onOpenMenu = {},
                            onSaveCalculation = { _, _, _ -> }
                        )
                    }
                }
            }
            composeTestRule.waitForIdle()
            composeTestRule.onNodeWithTag("display_main_text").assertTextEquals("50")

            composeTestRule.onNodeWithTag("display_main_text").performClick()
            composeTestRule.waitForIdle()

            composeTestRule.onNodeWithTag("calculator_copied_feedback").assertIsDisplayed()
            val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
            assertEquals("50", clipboard.primaryClip?.getItemAt(0)?.text?.toString())
        } finally {
            tactile.release()
        }
    }

    @Test
    fun historyRowCopyButton_copiesFormattedResultAndNotifies() {
        val db = createInMemoryDb()
        try {
            val now = System.currentTimeMillis()
            runBlocking {
                db.calculationDao().insertCalculation(
                    CalculationEntity(expression = "12 × 12", result = "144", timestamp = now)
                )
            }
            val repo = CalculationRepository(db.calculationDao())
            val calcVm = CalculatorViewModel(repository = repo)
            val messages = mutableListOf<String>()

            composeTestRule.setContent {
                CalqTheme(darkTheme = false) {
                    HistoryScreen(
                        calculatorViewModel = calcVm,
                        onOpenMenu = {},
                        onRecallCalculation = {},
                        onSaveCalculation = { _, _, _ -> },
                        onShowMessage = { messages += it }
                    )
                }
            }
            composeTestRule.waitForIdle()

            val firstId = calcVm.historyEntries.value.first().id
            composeTestRule.onNodeWithTag("copy_history_item_$firstId").performClick()
            composeTestRule.waitForIdle()

            val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
            assertEquals("144", clipboard.primaryClip?.getItemAt(0)?.text?.toString())
            assertTrue(messages.any { it.contains("Copied 144") })
        } finally {
            db.close()
        }
    }

    @Test
    fun quickHistoryButton_opensSheetRecallsCalculationAndNavigatesToAllHistory() {
        val db = createInMemoryDb()
        val tactile = TactileFeedbackManager(context)
        try {
            val now = System.currentTimeMillis()
            runBlocking {
                db.calculationDao().insertCalculation(
                    CalculationEntity(expression = "9 × 9", result = "81", timestamp = now)
                )
            }
            val repo = CalculationRepository(db.calculationDao())
            val calcVm = CalculatorViewModel(repository = repo)
            var openedFullHistory = false

            composeTestRule.setContent {
                CalqTheme(darkTheme = false) {
                    Box(modifier = Modifier.width(412.dp).height(915.dp)) {
                        CalculatorScreen(
                            viewModel = calcVm,
                            soundManager = tactile,
                            onOpenMenu = {},
                            onSaveCalculation = { _, _, _ -> },
                            onOpenHistory = { openedFullHistory = true }
                        )
                    }
                }
            }
            composeTestRule.waitForIdle()

            composeTestRule.onNodeWithTag("calculator_history_button").performClick()
            composeTestRule.waitForIdle()
            composeTestRule.onNodeWithTag("quick_history_sheet").assertIsDisplayed()

            val firstId = calcVm.historyEntries.value.first().id
            composeTestRule.onNodeWithTag("quick_history_item_$firstId").performClick()
            composeTestRule.waitForIdle()

            assertEquals("9 × 9", calcVm.sessionState.value.expression)
            assertEquals("81", calcVm.sessionState.value.displayValue)

            composeTestRule.onNodeWithTag("calculator_history_button").performClick()
            composeTestRule.waitForIdle()
            composeTestRule.onNodeWithTag("quick_history_view_all_button").performClick()
            composeTestRule.waitForIdle()
            assertTrue(openedFullHistory)
        } finally {
            tactile.release()
            db.close()
        }
    }

    @Test
    fun historyAndSavedSearchFilters_matchCorrectlyAndSupportEmptyStateClear() {
        val now = 1_700_000_000_000L
        val historyEntries = listOf(
            CalculationEntity(id = 1L, expression = "100 + 25", result = "125", timestamp = now),
            CalculationEntity(id = 2L, expression = "sin(30)", result = "0.5", timestamp = now - 1000L)
        )
        assertEquals(listOf(historyEntries[1]), filterHistoryEntries(historyEntries, "sin"))
        assertEquals(listOf(historyEntries[0]), filterHistoryEntries(historyEntries, "125"))

        val savedEntries = listOf(
            SavedCalculationEntity(id = 10L, title = "Monthly Rent", expression = "1850 × 12", result = "22200", timestamp = now),
            SavedCalculationEntity(id = 11L, title = "Tax Estimate", expression = "4500 × 0.22", result = "990", timestamp = now - 1000L)
        )
        assertEquals(listOf(savedEntries[0]), filterSavedCalculations(savedEntries, "rent", NumberFormatStyle.STANDARD))
        assertEquals(listOf(savedEntries[0]), filterSavedCalculations(savedEntries, "22,200", NumberFormatStyle.THOUSANDS_SEPARATORS))
        assertEquals(listOf(savedEntries[1]), filterSavedCalculations(savedEntries, "0.22", NumberFormatStyle.STANDARD))

        val db = createInMemoryDb()
        try {
            runBlocking {
                db.savedCalculationDao().insertSavedCalculation(
                    SavedCalculationEntity(title = "Circle Area", expression = "pi × 25", result = "78.5398", timestamp = now)
                )
            }
            val savedVm = SavedCalculationsViewModel(SavedCalculationRepository(db.savedCalculationDao()))

            composeTestRule.setContent {
                CalqTheme(darkTheme = false) {
                    SavedCalculationsScreen(
                        viewModel = savedVm,
                        numberFormat = NumberFormatStyle.STANDARD,
                        angleUnit = AngleUnit.DEG,
                        onOpenMenu = {},
                        onRecallSaved = {}
                    )
                }
            }
            composeTestRule.waitForIdle()

            composeTestRule.onNodeWithTag("saved_search_input").performTextInput("zzzz")
            composeTestRule.waitForIdle()
            composeTestRule.onNodeWithText("No matching saved items").assertIsDisplayed()

            composeTestRule.onNodeWithTag("saved_empty_clear_search_button").performClick()
            composeTestRule.waitForIdle()
            composeTestRule.onNodeWithText("Circle Area").assertIsDisplayed()
        } finally {
            db.close()
        }
    }

    @Test
    fun historyScreen_searchInputAndClearRestoreAllItems() {
        val db = createInMemoryDb()
        try {
            val now = System.currentTimeMillis()
            runBlocking {
                db.calculationDao().insertCalculation(
                    CalculationEntity(expression = "7 × 8", result = "56", timestamp = now)
                )
                db.calculationDao().insertCalculation(
                    CalculationEntity(expression = "99 - 9", result = "90", timestamp = now - 1000L)
                )
            }
            val calcVm = CalculatorViewModel(repository = CalculationRepository(db.calculationDao()))

            composeTestRule.setContent {
                CalqTheme(darkTheme = false) {
                    HistoryScreen(
                        calculatorViewModel = calcVm,
                        onOpenMenu = {},
                        onRecallCalculation = {},
                        onSaveCalculation = { _, _, _ -> }
                    )
                }
            }
            composeTestRule.waitForIdle()

            composeTestRule.onNodeWithTag("history_search_input").performTextInput("56")
            composeTestRule.waitForIdle()
            composeTestRule.onNodeWithText("7 × 8").assertIsDisplayed()
            composeTestRule.onNodeWithText("99 - 9").assertDoesNotExist()

            composeTestRule.onNodeWithTag("history_search_clear_button").performClick()
            composeTestRule.waitForIdle()
            composeTestRule.onNodeWithText("99 - 9").assertIsDisplayed()
        } finally {
            db.close()
        }
    }

    @Test
    fun calculatorViewModel_cursorEditing_insertsReplacesAndBackspacesAtCursor() {
        val vm = CalculatorViewModel()
        vm.onDigit("2")
        vm.onDigit("5")
        vm.onOperator("+")
        vm.onDigit("3")
        assertEquals("25 + 3", vm.sessionState.value.expression)
        assertEquals(6, vm.sessionState.value.cursorIndex)

        // Move cursor between '2' and '5' and insert '0' -> "205 + 3" = 208
        vm.setCursorIndex(1)
        vm.onDigit("0")
        assertEquals("205 + 3", vm.sessionState.value.expression)
        assertEquals(2, vm.sessionState.value.cursorIndex)
        assertEquals("208", vm.sessionState.value.liveResultPreview)

        // Backspace at cursor index 2 deletes '0', leaving "25 + 3" and cursor at 1
        vm.onBackspace()
        assertEquals("25 + 3", vm.sessionState.value.expression)
        assertEquals(1, vm.sessionState.value.cursorIndex)
        assertEquals("28", vm.sessionState.value.liveResultPreview)

        // Decimal guard prevents a second '.' inside an existing decimal number
        vm.onClear()
        vm.onDigit("1")
        vm.onDecimal()
        vm.onDigit("2")
        vm.setCursorIndex(1)
        vm.onDecimal()
        assertEquals("1.2", vm.sessionState.value.expression)

        // Post-equals expression becomes editable cleanly without clearing on setCursorIndex
        vm.setCursorIndex(3)
        vm.onOperator("+")
        vm.onDigit("3")
        vm.onEquals()
        assertTrue(vm.sessionState.value.isNewCalculation)
        vm.setCursorIndex(1)
        assertFalse(vm.sessionState.value.isNewCalculation)
        vm.onDigit("0")
        assertEquals("10.2 + 3", vm.sessionState.value.expression)
        assertEquals("13.2", vm.sessionState.value.liveResultPreview)

        // Multi-char token backspace mid-expression
        vm.onClear()
        vm.onScientificFunction("sin")
        vm.onDigit("3")
        vm.onDigit("0")
        vm.onParenthesis(false)
        assertEquals("sin(30)", vm.sessionState.value.expression)
        vm.setCursorIndex(4) // right after "sin("
        vm.onBackspace()
        assertEquals("30)", vm.sessionState.value.expression)
        assertEquals(0, vm.sessionState.value.cursorIndex)
    }

    @Test
    fun calculatorScreen_tappingExpressionMovesCursorAndInsertsDigitMidExpression() {
        val calcVm = CalculatorViewModel()
        calcVm.onDigit("1")
        calcVm.onDigit("0")
        calcVm.onDigit("0")
        calcVm.onOperator("+")
        calcVm.onDigit("5")

        val tactile = TactileFeedbackManager(context)
        try {
            composeTestRule.setContent {
                CalqTheme(darkTheme = false) {
                    Box(modifier = Modifier.width(412.dp).height(915.dp)) {
                        CalculatorScreen(
                            viewModel = calcVm,
                            soundManager = tactile,
                            onOpenMenu = {},
                            onSaveCalculation = { _, _, _ -> }
                        )
                    }
                }
            }
            composeTestRule.waitForIdle()

            // Tap near the start edge of the expression text to place cursor before the end
            composeTestRule.onNodeWithTag("display_expression_text").performTouchInput {
                click(centerLeft)
            }
            composeTestRule.waitForIdle()

            val cursorAfterTap = calcVm.sessionState.value.cursorIndex
            assertTrue("Expected cursor before expression end after left tap, was $cursorAfterTap", cursorAfterTap < calcVm.sessionState.value.expression.length)

            composeTestRule.onNodeWithTag("key_9").performClick()
            composeTestRule.waitForIdle()
            assertEquals(cursorAfterTap + 1, calcVm.sessionState.value.cursorIndex)
        } finally {
            tactile.release()
        }
    }
}
