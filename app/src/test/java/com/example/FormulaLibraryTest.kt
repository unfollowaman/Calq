package com.example

import com.example.data.FormulaBookmarkDao
import com.example.data.FormulaBookmarkEntity
import com.example.data.FormulaBookmarkRepository
import com.example.data.FormulaCatalog
import com.example.data.FormulaCategory
import com.example.viewmodel.FormulaLibraryViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.*
import org.junit.Before
import org.junit.Test

class FakeFormulaBookmarkDao : FormulaBookmarkDao {
    private val map = linkedMapOf<String, FormulaBookmarkEntity>()
    private val flow = MutableStateFlow<List<String>>(emptyList())

    override fun getAllBookmarkedIds(): Flow<List<String>> = flow

    override suspend fun insertBookmark(bookmark: FormulaBookmarkEntity) {
        map[bookmark.formulaId] = bookmark
        flow.value = map.keys.toList()
    }

    override suspend fun deleteBookmark(formulaId: String) {
        map.remove(formulaId)
        flow.value = map.keys.toList()
    }

    override suspend fun isBookmarked(formulaId: String): Boolean = map.containsKey(formulaId)
}

@OptIn(ExperimentalCoroutinesApi::class)
class FormulaLibraryTest {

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
    fun testAllSevenCategoriesPopulatedAndIdsUnique() {
        val all = FormulaCatalog.allFormulas
        assertTrue(all.size >= 30)
        assertEquals(all.size, all.map { it.id }.toSet().size)

        FormulaCategory.entries.forEach { cat ->
            val count = all.count { it.category == cat }
            assertTrue("Expected formulas in $cat", count >= 5)
        }
    }

    @Test
    fun testSearchAndCategoryFiltering() {
        val quadResults = FormulaCatalog.filter(query = "Quadratic")
        assertEquals(1, quadResults.size)
        assertEquals("alg_quadratic", quadResults.first().id)

        val physicsResults = FormulaCatalog.filter(category = FormulaCategory.PHYSICS)
        assertTrue(physicsResults.all { it.category == FormulaCategory.PHYSICS })
        assertTrue(physicsResults.any { it.name.contains("Newton") })
    }

    @Test
    fun testBookmarkPersistenceAndFiltering() = runTest(testDispatcher) {
        val dao = FakeFormulaBookmarkDao()
        val repo = FormulaBookmarkRepository(dao)
        val vm = FormulaLibraryViewModel(repo)
        testScheduler.advanceUntilIdle()

        assertTrue(vm.uiState.value.bookmarkedIds.isEmpty())

        vm.toggleBookmark("alg_quadratic")
        vm.toggleBookmark("phys_ohm")
        testScheduler.advanceUntilIdle()

        assertEquals(setOf("alg_quadratic", "phys_ohm"), vm.uiState.value.bookmarkedIds)

        vm.toggleBookmarkedOnly()
        assertEquals(2, vm.uiState.value.filteredFormulas.size)

        // Simulate restart with new ViewModel reading same repository
        val restoredVm = FormulaLibraryViewModel(repo)
        testScheduler.advanceUntilIdle()
        assertEquals(setOf("alg_quadratic", "phys_ohm"), restoredVm.uiState.value.bookmarkedIds)

        // Unbookmark
        restoredVm.toggleBookmark("alg_quadratic")
        testScheduler.advanceUntilIdle()
        assertEquals(setOf("phys_ohm"), restoredVm.uiState.value.bookmarkedIds)
    }
}
