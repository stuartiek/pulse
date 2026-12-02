package com.example.pulse.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.pulse.model.ServiceStatus
import com.example.pulse.repository.PulseRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class DetailViewModel(
    private val repository: PulseRepository = PulseRepository()
) : ViewModel() {

    private val _uiState = MutableStateFlow(DetailUiState())
    val uiState: StateFlow<DetailUiState> = _uiState.asStateFlow()

    fun loadService(service: ServiceStatus) {
        _uiState.update { currentState ->
            currentState.copy(service = service)
        }
    }

    fun onNotesChanged(newNotes: String) {
        val serviceId = _uiState.value.service?.id
        _uiState.update { currentState ->
            currentState.copy(notes = newNotes)
        }
        if (serviceId != null) {
            viewModelScope.launch {
                try {
                    repository.saveUserNote(serviceId, newNotes)
                } catch (_: Throwable) {
                }
            }
        }
    }

    fun onCategorySelected(category: String) {
        _uiState.update { currentState ->
            val updated = if (currentState.selectedCategory == category) null else category
            currentState.copy(selectedCategory = updated)
        }
    }

    fun onSubmitReport() {
        _uiState.update { currentState ->
            currentState.copy(isReportSubmitted = true)
        }
    }
}