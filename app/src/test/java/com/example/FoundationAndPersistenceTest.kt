package com.example

import androidx.datastore.preferences.core.PreferenceDataStoreFactory
import androidx.sqlite.db.SupportSQLiteDatabase
import com.example.data.CalculationEntity
import com.example.data.CalqDatabase
import com.example.data.SavedCalculationDao
import com.example.data.SavedCalculationEntity
import com.example.data.SavedCalculationRepository
import com.example.data.preferences.AccentColorPreset
import com.example.data.preferences.DataStorePreferencesRepository
import com.example.data.preferences.InMemoryPreferencesRepository
import com.example.data.preferences.UserPreferences
import com.example.math.AngleUnit
import com.example.math.NumberFormatStyle
import com.example.math.NumberFormatter
import androidx.compose.ui.graphics.Color
import com.example.navigation.CalqRoutes
import com.example.navigation.DrawerDestination
import com.example.ui.groupHistoryByDate
import com.example.ui.theme.buildCalqMaterialColorScheme
import com.example.ui.theme.buildCalqPalette
import com.example.viewmodel.SavedCalculationsViewModel
import com.example.viewmodel.SettingsViewModel
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TemporaryFolder
import java.io.File
import java.lang.reflect.Proxy
import java.util.Calendar

class FakeSavedCalculationDao : SavedCalculationDao {
    private val items = mutableListOf<SavedCalculationEntity>()
    private var nextId = 1L
    private val flow = MutableStateFlow<List<SavedCalculationEntity>>(emptyList())

    override fun getAllSavedCalculations(): Flow<List<SavedCalculationEntity>> = flow

    override suspend fun insertSavedCalculation(saved: SavedCalculationEntity): Long {
        val id = nextId++
        items.add(0, saved.copy(id = id))
        flow.value = items.toList()
        return id
    }

    override suspend fun insertSavedCalculations(saved: List<SavedCalculationEntity>): List<Long> =
        saved.map { insertSavedCalculation(it) }

    override suspend fun updateTitle(id: Long, title: String) {
        val idx = items.indexOfFirst { it.id == id }
        if (idx >= 0) {
            items[idx] = items[idx].copy(title = title)
            flow.value = items.toList()
        }
    }

    override suspend fun deleteById(id: Long) {
        items.removeAll { it.id == id }
        flow.value = items.toList()
    }

    override suspend fun clearAll() {
        items.clear()
        flow.value = emptyList()
    }
}

@OptIn(ExperimentalCoroutinesApi::class)
class FoundationAndPersistenceTest {

    @get:Rule
    val tempFolder = TemporaryFolder()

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
    fun numberFormatter_presentation_styles_and_typing_safety() {
        assertEquals("1234567.89", NumberFormatter.formatRawString("1234567.89", NumberFormatStyle.STANDARD))
        assertEquals("1,234,567.89", NumberFormatter.formatRawString("1234567.89", NumberFormatStyle.THOUSANDS_SEPARATORS))
        assertEquals("-9,876,543", NumberFormatter.formatRawString("-9876543", NumberFormatStyle.THOUSANDS_SEPARATORS))

        // Partial decimal typing is preserved cleanly
        assertEquals("1,234.", NumberFormatter.formatRawString("1234.", NumberFormatStyle.THOUSANDS_SEPARATORS, isTypingInProgress = true))
        assertEquals("1234.00", NumberFormatter.formatRawString("1234.00", NumberFormatStyle.SCIENTIFIC, isTypingInProgress = true))

        // Scientific notation formatting
        val sci = NumberFormatter.formatRawString("12345.67", NumberFormatStyle.SCIENTIFIC)
        assertTrue("Expected scientific notation with E, got $sci", sci.contains("E"))
    }

    @Test
    fun dataStore_persists_all_six_settings_across_restarts() = runTest {
        val file = File(tempFolder.root, "calq_prefs_test.preferences_pb")

        assertFalse(UserPreferences().isSoundEnabled)

        // Session 1: write all 6 preferences to real Jetpack DataStore file
        val scope1 = CoroutineScope(SupervisorJob() + Dispatchers.IO)
        val store1 = PreferenceDataStoreFactory.create(scope = scope1) { file }
        val repo1 = DataStorePreferencesRepository(store1)

        assertFalse(repo1.userPreferences.first().isSoundEnabled)

        repo1.setDarkTheme(true)
        repo1.setAngleUnit(AngleUnit.RAD)
        repo1.setNumberFormat(NumberFormatStyle.SCIENTIFIC)
        repo1.setHapticsEnabled(false)
        repo1.setSoundEnabled(true)
        repo1.setAccentColor(AccentColorPreset.EMERALD_CHARCOAL)

        val savedInSession1 = repo1.userPreferences.first()
        assertTrue(savedInSession1.isDarkTheme)
        assertEquals(AngleUnit.RAD, savedInSession1.angleUnit)
        assertEquals(NumberFormatStyle.SCIENTIFIC, savedInSession1.numberFormat)
        assertFalse(savedInSession1.isHapticsEnabled)
        assertTrue(savedInSession1.isSoundEnabled)
        assertEquals(AccentColorPreset.EMERALD_CHARCOAL, savedInSession1.accentColor)
        scope1.cancel()

        // Session 2: reopen the same DataStore file to verify disk persistence
        val scope2 = CoroutineScope(SupervisorJob() + Dispatchers.IO)
        val store2 = PreferenceDataStoreFactory.create(scope = scope2) { file }
        val repo2 = DataStorePreferencesRepository(store2)

        val restored = repo2.userPreferences.first()
        assertEquals(savedInSession1, restored)
        scope2.cancel()
    }

    @Test
    fun settingsViewModel_updates_all_preferences() = runTest(testDispatcher) {
        val repo = InMemoryPreferencesRepository()
        val vm = SettingsViewModel(repo)

        assertFalse(repo.userPreferences.first().isSoundEnabled)

        vm.setDarkTheme(true)
        vm.setAngleUnit(AngleUnit.RAD)
        vm.setNumberFormat(NumberFormatStyle.THOUSANDS_SEPARATORS)
        vm.setHapticsEnabled(false)
        vm.setSoundEnabled(true)
        vm.setAccentColor(AccentColorPreset.COBALT_AMBER)
        testScheduler.advanceUntilIdle()

        val prefs = repo.userPreferences.first()
        assertTrue(prefs.isDarkTheme)
        assertEquals(AngleUnit.RAD, prefs.angleUnit)
        assertEquals(NumberFormatStyle.THOUSANDS_SEPARATORS, prefs.numberFormat)
        assertFalse(prefs.isHapticsEnabled)
        assertTrue(prefs.isSoundEnabled)
        assertEquals(AccentColorPreset.COBALT_AMBER, prefs.accentColor)
    }

    @Test
    fun savedCalculationsViewModel_supports_save_edit_delete() = runTest(testDispatcher) {
        val dao = FakeSavedCalculationDao()
        val repo = SavedCalculationRepository(dao)
        val vm = SavedCalculationsViewModel(repo)

        vm.saveCalculation("2*pi*10", "62.8318530718", "Circle Circumference")
        vm.saveCalculation("9.81*5", "49.05", "")
        testScheduler.advanceUntilIdle()

        val all = dao.getAllSavedCalculations().first()
        assertEquals(2, all.size)
        val firstId = all.first().id

        vm.updateTitle(firstId, "Gravity Force")
        testScheduler.advanceUntilIdle()
        assertEquals("Gravity Force", dao.getAllSavedCalculations().first().first { it.id == firstId }.title)

        vm.deleteSavedCalculation(firstId)
        testScheduler.advanceUntilIdle()
        assertEquals(1, dao.getAllSavedCalculations().first().size)
    }

    @Test
    fun history_date_grouping_classifies_today_yesterday_and_older() {
        val cal = Calendar.getInstance().apply {
            set(2026, Calendar.MAY, 15, 14, 0, 0)
            set(Calendar.MILLISECOND, 0)
        }
        val now = cal.timeInMillis
        val yesterday = (cal.clone() as Calendar).apply { add(Calendar.DAY_OF_YEAR, -1) }.timeInMillis
        val lastWeek = (cal.clone() as Calendar).apply { add(Calendar.DAY_OF_YEAR, -7) }.timeInMillis

        val entries = listOf(
            CalculationEntity(id = 1, expression = "1+1", result = "2", timestamp = now),
            CalculationEntity(id = 2, expression = "2+2", result = "4", timestamp = yesterday),
            CalculationEntity(id = 3, expression = "3+3", result = "6", timestamp = lastWeek)
        )

        val groups = groupHistoryByDate(entries, nowMillis = now)
        assertEquals(3, groups.size)
        assertEquals("Today", groups[0].dateLabel)
        assertEquals("Yesterday", groups[1].dateLabel)
        assertTrue(groups[2].dateLabel.contains("2026"))
    }

    @Test
    fun room_migration_1_to_2_creates_new_tables_without_modifying_calculations() {
        val migration = CalqDatabase.MIGRATION_1_2
        assertEquals(1, migration.startVersion)
        assertEquals(2, migration.endVersion)

        val executedSql = mutableListOf<String>()
        val recordingDb = Proxy.newProxyInstance(
            SupportSQLiteDatabase::class.java.classLoader,
            arrayOf(SupportSQLiteDatabase::class.java)
        ) { _, method, args ->
            if (method.name == "execSQL" && args != null && args.isNotEmpty()) {
                executedSql.add(args[0].toString())
            }
            null
        } as SupportSQLiteDatabase

        migration.migrate(recordingDb)

        assertEquals(2, executedSql.size)
        assertTrue(executedSql[0].contains("CREATE TABLE IF NOT EXISTS `saved_calculations`"))
        assertTrue(executedSql[1].contains("CREATE TABLE IF NOT EXISTS `formula_bookmarks`"))
        assertFalse(executedSql.any { it.contains("DROP TABLE", ignoreCase = true) })
        assertFalse(executedSql.any { it.contains("DELETE FROM", ignoreCase = true) })
    }

    @Test
    fun navigation_drawer_destinations_and_route_mapping() {
        assertEquals(8, DrawerDestination.entries.size)
        assertEquals(DrawerDestination.CALCULATOR, DrawerDestination.fromRoute(CalqRoutes.CALCULATOR))
        assertEquals(DrawerDestination.MODES, DrawerDestination.fromRoute(CalqRoutes.GRAPHING))
        assertEquals(DrawerDestination.MODES, DrawerDestination.fromRoute(CalqRoutes.MATRIX))
        assertEquals(DrawerDestination.FORMULA_LIBRARY, DrawerDestination.fromRoute(CalqRoutes.FORMULA_LIBRARY))
        assertEquals(DrawerDestination.SETTINGS, DrawerDestination.fromRoute(CalqRoutes.SETTINGS))
        assertEquals(DrawerDestination.ABOUT, DrawerDestination.fromRoute(CalqRoutes.ABOUT))
    }

    @Test
    fun theme_palettes_and_material_schemes_meet_wcag_aa_text_contrast() {
        fun linearize(channel: Float): Double {
            val c = channel.toDouble()
            return if (c <= 0.03928) c / 12.92 else Math.pow((c + 0.055) / 1.055, 2.4)
        }

        fun relativeLuminance(color: Color): Double {
            return 0.2126 * linearize(color.red) +
                0.7152 * linearize(color.green) +
                0.0722 * linearize(color.blue)
        }

        fun contrastRatio(fg: Color, bg: Color): Double {
            val l1 = relativeLuminance(fg)
            val l2 = relativeLuminance(bg)
            val lighter = maxOf(l1, l2)
            val darker = minOf(l1, l2)
            return (lighter + 0.05) / (darker + 0.05)
        }

        for (dark in listOf(false, true)) {
            for (preset in AccentColorPreset.entries) {
                val palette = buildCalqPalette(darkTheme = dark, accentPreset = preset)
                val scheme = buildCalqMaterialColorScheme(palette)
                val tag = "dark=$dark preset=$preset"

                assertTrue("$tag: onChassis vs chassisBg", contrastRatio(palette.onChassis, palette.chassisBg) >= 4.5)
                assertTrue("$tag: onChassis vs chassisInputBg", contrastRatio(palette.onChassis, palette.chassisInputBg) >= 4.5)
                assertTrue("$tag: screenText vs screenBg", contrastRatio(palette.screenText, palette.screenBg) >= 4.5)
                assertTrue("$tag: screenText vs screenInputBg", contrastRatio(palette.screenText, palette.screenInputBg) >= 4.5)
                assertTrue("$tag: M3 onSurface vs surface", contrastRatio(scheme.onSurface, scheme.surface) >= 4.5)
                assertTrue("$tag: M3 onBackground vs background", contrastRatio(scheme.onBackground, scheme.background) >= 4.5)
                assertTrue("$tag: M3 onSurfaceVariant vs surface", contrastRatio(scheme.onSurfaceVariant, scheme.surface) >= 3.0)
            }
        }
    }

    @Test
    fun exported_room_v2_schema_matches_migration_1_to_2_tables() {
        val candidates = listOf(
            File("schemas/com.example.data.CalqDatabase/2.json"),
            File("app/schemas/com.example.data.CalqDatabase/2.json")
        )
        val schemaFile = candidates.firstOrNull { it.exists() }
        assertTrue(
            "Expected Room exported schema 2.json to exist at ${candidates.map { it.path }}",
            schemaFile != null
        )
        val json = schemaFile!!.readText()
        assertTrue(json.contains("\"tableName\": \"calculations\""))
        assertTrue(json.contains("\"tableName\": \"saved_calculations\""))
        assertTrue(json.contains("\"tableName\": \"formula_bookmarks\""))
        assertTrue(json.contains("\"columnName\": \"formulaId\""))
        assertTrue(json.contains("\"columnName\": \"bookmarkedAt\""))
    }
}
