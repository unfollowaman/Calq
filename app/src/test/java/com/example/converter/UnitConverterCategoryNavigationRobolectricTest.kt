package com.example.converter

import android.content.Context
import android.provider.Settings
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.width
import androidx.compose.ui.Modifier
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.getUnclippedBoundsInRoot
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.width
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import com.example.data.local.CalculationRepository
import com.example.data.local.CalqDatabase
import com.example.data.local.FormulaBookmarkRepository
import com.example.data.local.SavedCalculationRepository
import com.example.data.preferences.InMemoryPreferencesRepository
import com.example.math.ConversionCategory
import com.example.math.UnitConverterEngine
import com.example.ui.CalqAppShell
import com.example.ui.screens.UnitConverterCategoryScreen
import com.example.ui.theme.CalqTheme
import com.example.viewmodel.CalculatorViewModel
import com.example.viewmodel.FormulaLibraryViewModel
import com.example.viewmodel.GraphingViewModel
import com.example.viewmodel.MatrixViewModel
import com.example.viewmodel.SavedCalculationsViewModel
import com.example.viewmodel.SettingsViewModel
import com.example.viewmodel.UnitConverterViewModel
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import kotlin.math.abs

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class UnitConverterCategoryNavigationRobolectricTest {

    @get:Rule
    val composeTestRule = createComposeRule()

    private val context: Context = ApplicationProvider.getApplicationContext()

    @After
    fun resetAnimatorScale() {
        Settings.Global.putFloat(context.contentResolver, Settings.Global.ANIMATOR_DURATION_SCALE, 1f)
    }

    @Test
    fun categoryGrid_displaysExactSevenCategories_inThreeColumnOrderWithoutStretchingSpeed() {
        composeTestRule.setContent {
            CalqTheme(darkTheme = false) {
                Box(modifier = Modifier.width(390.dp).height(844.dp)) {
                    UnitConverterCategoryScreen(
                        onSelectCategory = {},
                        onOpenMenu = {},
                        onNavigateBack = {}
                    )
                }
            }
        }
        composeTestRule.waitForIdle()

        composeTestRule.onNodeWithText("Unit Converter").assertIsDisplayed()

        // Verify all 7 exact labels exist and are visible
        val expectedLabels = listOf(
            "Length", "Area", "Volume",
            "Mass / Weight", "Temperature", "Time",
            "Speed"
        )
        expectedLabels.forEach { label ->
            composeTestRule.onNodeWithText(label).assertIsDisplayed()
        }

        // Verify disallowed categories are not present
        listOf("Currency", "Pressure", "Power", "Number System").forEach { extra ->
            composeTestRule.onNodeWithText(extra).assertDoesNotExist()
        }

        val length = composeTestRule.onNodeWithTag("converter_category_LENGTH").getUnclippedBoundsInRoot()
        val area = composeTestRule.onNodeWithTag("converter_category_AREA").getUnclippedBoundsInRoot()
        val volume = composeTestRule.onNodeWithTag("converter_category_VOLUME").getUnclippedBoundsInRoot()
        val mass = composeTestRule.onNodeWithTag("converter_category_MASS").getUnclippedBoundsInRoot()
        val temp = composeTestRule.onNodeWithTag("converter_category_TEMPERATURE").getUnclippedBoundsInRoot()
        val time = composeTestRule.onNodeWithTag("converter_category_TIME").getUnclippedBoundsInRoot()
        val speed = composeTestRule.onNodeWithTag("converter_category_SPEED").getUnclippedBoundsInRoot()

        // Row alignment
        assertEquals(length.top.value, area.top.value, 1f)
        assertEquals(area.top.value, volume.top.value, 1f)
        assertEquals(mass.top.value, temp.top.value, 1f)
        assertEquals(temp.top.value, time.top.value, 1f)
        assertTrue(mass.top > length.bottom)
        assertTrue(speed.top > mass.bottom)

        // Column order
        assertTrue(length.left < area.left && area.left < volume.left)
        assertTrue(mass.left < temp.left && temp.left < time.left)

        // Speed card aligns with first column and matches card width (never stretched full-width)
        assertEquals(length.left.value, speed.left.value, 1f)
        assertEquals(length.width.value, speed.width.value, 1f)
        assertTrue(abs(area.width.value - length.width.value) <= 1f)
        assertTrue(abs(volume.width.value - length.width.value) <= 1f)
        assertTrue(abs(mass.width.value - length.width.value) <= 1f)
        assertTrue(abs(temp.width.value - length.width.value) <= 1f)
        assertTrue(abs(time.width.value - length.width.value) <= 1f)
    }

    @Test
    fun categoryGrid_darkThemeAndLandscape_keepThreeColumnStructure() {
        composeTestRule.setContent {
            CalqTheme(darkTheme = true) {
                Box(modifier = Modifier.width(800.dp).height(390.dp)) {
                    UnitConverterCategoryScreen(
                        onSelectCategory = {},
                        onOpenMenu = {},
                        onNavigateBack = {}
                    )
                }
            }
        }
        composeTestRule.waitForIdle()

        val length = composeTestRule.onNodeWithTag("converter_category_LENGTH").getUnclippedBoundsInRoot()
        val area = composeTestRule.onNodeWithTag("converter_category_AREA").getUnclippedBoundsInRoot()
        val volume = composeTestRule.onNodeWithTag("converter_category_VOLUME").getUnclippedBoundsInRoot()
        val speed = composeTestRule.onNodeWithTag("converter_category_SPEED").getUnclippedBoundsInRoot()

        assertEquals(length.top.value, area.top.value, 1f)
        assertEquals(area.top.value, volume.top.value, 1f)
        assertEquals(length.left.value, speed.left.value, 1f)
        assertEquals(length.width.value, speed.width.value, 1f)
    }

    @Test
    @Config(sdk = [36], qualifiers = "w412dp-h844dp")
    fun appShell_allSevenCategoriesNavigateToConverterWithoutTabs_andReturnToGrid() {
        val db = Room.inMemoryDatabaseBuilder(context, CalqDatabase::class.java)
            .allowMainThreadQueries()
            .build()
        val prefsRepo = InMemoryPreferencesRepository()
        val calcVm = CalculatorViewModel(CalculationRepository(db.calculationDao()), prefsRepo)
        val settingsVm = SettingsViewModel(prefsRepo)
        val savedVm = SavedCalculationsViewModel(SavedCalculationRepository(db.savedCalculationDao()))
        val converterVm = UnitConverterViewModel()
        val formulaVm = FormulaLibraryViewModel(FormulaBookmarkRepository(db.formulaBookmarkDao()))
        val graphVm = GraphingViewModel(prefsRepo)
        val matrixVm = MatrixViewModel()

        try {
            composeTestRule.setContent {
                CalqTheme {
                    Box(modifier = Modifier.width(412.dp).height(844.dp)) {
                        CalqAppShell(
                            calculatorViewModel = calcVm,
                            settingsViewModel = settingsVm,
                            savedCalculationsViewModel = savedVm,
                            unitConverterViewModel = converterVm,
                            formulaLibraryViewModel = formulaVm,
                            graphingViewModel = graphVm,
                            matrixViewModel = matrixVm
                        )
                    }
                }
            }
            composeTestRule.waitForIdle()

            // Navigate to Unit Converter from drawer
            composeTestRule.onNodeWithTag("hamburger_menu_button").performClick()
            composeTestRule.waitForIdle()
            composeTestRule.onNodeWithTag("drawer_item_conversions").performScrollTo().performClick()
            composeTestRule.waitForIdle()
            composeTestRule.onNodeWithTag("unit_converter_category_screen").assertIsDisplayed()

            // Verify every single category opens its converter, shows no old tabs, preserves all units, and navigates back
            ConversionCategory.entries.forEach { category ->
                composeTestRule.onNodeWithTag("converter_category_${category.name}")
                    .performScrollTo()
                    .performClick()
                composeTestRule.waitForIdle()

                composeTestRule.onNodeWithTag("unit_converter_screen").assertIsDisplayed()
                composeTestRule.onNodeWithTag("unit_converter_category_screen").assertDoesNotExist()
                assertEquals(category, converterVm.uiState.value.selectedCategory)
                assertEquals(
                    UnitConverterEngine.unitsForCategory(category),
                    converterVm.uiState.value.availableUnits
                )
                // Old horizontal category tabs must not exist on converter screen
                ConversionCategory.entries.forEach { tabCat ->
                    composeTestRule.onNodeWithTag("converter_category_${tabCat.name}").assertDoesNotExist()
                }
                composeTestRule.onNodeWithText(category.displayName).assertIsDisplayed()

                // Return to category grid via back button
                composeTestRule.onNodeWithTag("section_back_button").performClick()
                composeTestRule.waitForIdle()
                composeTestRule.onNodeWithTag("unit_converter_category_screen").assertIsDisplayed()
            }

            // Verify conversion calculation, swap, factor footer, and clear inside Length
            composeTestRule.onNodeWithTag("converter_category_LENGTH").performClick()
            composeTestRule.waitForIdle()

            composeTestRule.onNodeWithTag("converter_clear_button").performClick()
            composeTestRule.onNodeWithTag("converter_key_2").performClick()
            composeTestRule.waitForIdle()
            assertEquals("m", converterVm.uiState.value.sourceUnit.id)
            assertEquals("ft", converterVm.uiState.value.targetUnit.id)
            composeTestRule.onNodeWithTag("converter_factor_text").assertIsDisplayed()
            composeTestRule.onNodeWithTag("converter_output_text").assertIsDisplayed()
            assertTrue(converterVm.uiState.value.outputRaw.startsWith("6.5616"))

            // Swap units (ft -> m)
            composeTestRule.onNodeWithTag("converter_swap_button").performClick()
            composeTestRule.waitForIdle()
            assertEquals("ft", converterVm.uiState.value.sourceUnit.id)
            assertEquals("m", converterVm.uiState.value.targetUnit.id)
            assertEquals("0.6096", converterVm.uiState.value.outputRaw)

            // Clear input
            composeTestRule.onNodeWithTag("converter_clear_button").performClick()
            composeTestRule.waitForIdle()
            assertEquals("", converterVm.uiState.value.inputText)
            assertEquals("", converterVm.uiState.value.outputRaw)
        } finally {
            db.close()
        }
    }
}
