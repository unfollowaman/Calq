package com.example.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.local.SavedCalculationEntity
import com.example.data.local.SavedCalculationRepository
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class SavedCalculationsViewModel(
    private val repository: SavedCalculationRepository
) : ViewModel() {

    val savedCalculations: StateFlow<List<SavedCalculationEntity>> = repository.savedCalculations
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = emptyList()
        )

    fun saveCalculation(expression: String, result: String, title: String = "") {
        if (expression.isBlank() && result.isBlank()) return
        viewModelScope.launch {
            repository.saveCalculation(
                expression = expression.ifBlank { result },
                result = result,
                title = title
            )
        }
    }

    fun updateTitle(id: Long, title: String) {
        viewModelScope.launch {
            repository.updateTitle(id, title)
        }
    }

    fun deleteSavedCalculation(id: Long) {
        viewModelScope.launch {
            repository.deleteSavedCalculation(id)
        }
    }

    fun restoreSavedCalculations(entities: List<SavedCalculationEntity>) {
        if (entities.isEmpty()) return
        viewModelScope.launch {
            repository.restoreSavedCalculations(entities)
        }
    }
}
