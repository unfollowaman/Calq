package com.example.calculator

import android.content.Context
import android.view.HapticFeedbackConstants
import android.view.View
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import com.example.audio.HapticType
import com.example.audio.TactileFeedbackManager
import com.example.data.local.CalculationEntity
import com.example.data.local.CalculationRepository
import com.example.data.local.CalqDatabase
import com.example.data.local.SavedCalculationEntity
import com.example.data.local.SavedCalculationRepository
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [33])
class MicroInteractionRobolectricTest {

    private lateinit var context: Context
    private lateinit var database: CalqDatabase

    @Before
    fun setup() {
        context = ApplicationProvider.getApplicationContext()
        database = Room.inMemoryDatabaseBuilder(context, CalqDatabase::class.java)
            .allowMainThreadQueries()
            .build()
    }

    @After
    fun tearDown() {
        database.close()
    }

    @Test
    fun historyRestoration_preservesExactIdTimestampAndOrderInRoom() = runTest {
        val dao = database.calculationDao()
        val repo = CalculationRepository(dao)

        val e1 = CalculationEntity(id = 101L, expression = "10+5", result = "15", timestamp = 1_000L)
        val e2 = CalculationEntity(id = 102L, expression = "20*3", result = "60", timestamp = 2_000L)
        val e3 = CalculationEntity(id = 103L, expression = "99-9", result = "90", timestamp = 3_000L)

        dao.insertCalculation(e1)
        dao.insertCalculation(e2)
        dao.insertCalculation(e3)

        // Delete middle and newest items
        repo.deleteCalculation(e2.id)
        repo.deleteCalculation(e3.id)

        val afterDelete = repo.recentCalculations.first()
        assertEquals(listOf(101L), afterDelete.map { it.id })

        // Restore batch — exact IDs, expressions, results, timestamps, and DESC order must match
        repo.restoreCalculations(listOf(e2, e3))

        val restored = repo.recentCalculations.first()
        assertEquals(listOf(e3, e2, e1), restored)
    }

    @Test
    fun savedCalculationRestoration_preservesExactIdTitleTimestampAndOrderInRoom() = runTest {
        val dao = database.savedCalculationDao()
        val repo = SavedCalculationRepository(dao)

        val s1 = SavedCalculationEntity(id = 201L, title = "Area", expression = "pi*5^2", result = "78.5398", timestamp = 10_000L)
        val s2 = SavedCalculationEntity(id = 202L, title = "Force", expression = "12*9.81", result = "117.72", timestamp = 20_000L)
        val s3 = SavedCalculationEntity(id = 203L, title = "Loan", expression = "500*12", result = "6000", timestamp = 30_000L)

        dao.insertSavedCalculation(s1)
        dao.insertSavedCalculation(s2)
        dao.insertSavedCalculation(s3)

        // Delete middle item
        repo.deleteSavedCalculation(s2.id)
        assertEquals(listOf(203L, 201L), repo.savedCalculations.first().map { it.id })

        // Restore single item — exact ID, title, expression, result, timestamp, and DESC order preserved
        repo.restoreSavedCalculation(s2)
        val restored = repo.savedCalculations.first()
        assertEquals(listOf(s3, s2, s1), restored)
    }

    @Test
    fun tactileFeedbackManager_previewDoesNotMutateFlags_andNeverUsesIgnoreGlobalFlag() {
        val recordedCalls = mutableListOf<Pair<Int, Int>>()
        val trackingView = object : View(context) {
            override fun performHapticFeedback(feedbackConstant: Int): Boolean {
                recordedCalls += feedbackConstant to 0
                return true
            }

            override fun performHapticFeedback(feedbackConstant: Int, flags: Int): Boolean {
                recordedCalls += feedbackConstant to flags
                return true
            }
        }

        val manager = TactileFeedbackManager(context)
        try {
            manager.isHapticsEnabled = false
            manager.isSoundEnabled = false

            // Normal performHaptic stays silent when app preference is disabled
            manager.performHaptic(trackingView, HapticType.KEY_PRESS)
            assertEquals(0, recordedCalls.size)

            // Preview fires exactly once with CONFIRM and zero flags, without mutating preference flag
            manager.previewHaptic(trackingView)
            assertEquals(1, recordedCalls.size)
            assertEquals(HapticFeedbackConstants.CONFIRM to 0, recordedCalls.first())
            assertFalse(manager.isHapticsEnabled)

            // Subsequent normal performHaptic remains silent
            manager.performHaptic(trackingView, HapticType.TOGGLE)
            assertEquals(1, recordedCalls.size)

            // Preview click sound does not mutate isSoundEnabled
            manager.previewClickSound()
            assertFalse(manager.isSoundEnabled)
        } finally {
            manager.release()
        }
    }
}
