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

class DashboardViewModel(
    private val repository: PulseRepository = PulseRepository()
) : ViewModel() {

    private val sampleInitialServices = listOf(
        ServiceStatus("1", "GitHub", "All Systems Operational", "OPERATIONAL", true, listOf(0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0)),
        ServiceStatus("2", "Discord", "All Systems Operational", "OPERATIONAL", false, listOf(0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0)),
        ServiceStatus("3", "Cloudflare", "Minor Degradation in US-East", "DEGRADED", true, listOf(0, 0, 0, 1, 3, 5, 2, 0, 0, 0, 0, 0, 0, 0, 0, 2, 4, 1, 0, 0, 0, 0, 0, 0)),
        ServiceStatus("4", "Reddit", "All Systems Operational", "OPERATIONAL", false, listOf(0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0)),
        ServiceStatus("5", "Vercel", "All Systems Operational", "OPERATIONAL", false, listOf(0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0)),
        ServiceStatus("6", "Dropbox", "All Systems Operational", "OPERATIONAL", false, listOf(0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0))
    )

    private var masterServicesList: List<ServiceStatus> = sampleInitialServices

    private val _uiState = MutableStateFlow(
        DashboardUiState(services = sampleInitialServices, isLoading = false)
    )
    val uiState: StateFlow<DashboardUiState> = _uiState.asStateFlow()

    init {
        loadData()
    }

    fun refreshData() {
        loadData()
    }

    private fun loadData() {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true) }
            try {
                val fetched = repository.fetchFallbackList()
                if (fetched.isNotEmpty()) {
                    masterServicesList = fetched
                }
            } catch (_: Throwable) {
            } finally {
                _uiState.update { currentState ->
                    val filtered = filterServices(currentState.searchQuery, currentState.selectedFilter, masterServicesList)
                    currentState.copy(
                        isLoading = false,
                        services = filtered
                    )
                }
            }
        }
    }

    private fun filterServices(query: String, filter: FilterType, list: List<ServiceStatus>): List<ServiceStatus> {
        return list.filter { service ->
            val matchesQuery = query.isBlank() ||
                    service.name.contains(query, ignoreCase = true) ||
                    service.description.contains(query, ignoreCase = true)

            val matchesFilter = when (filter) {
                FilterType.All -> true
                FilterType.Issues -> service.status != "OPERATIONAL"
                FilterType.Pinned -> service.isPinned
            }

            matchesQuery && matchesFilter
        }
    }

    fun onSearchQueryChanged(query: String) {
        _uiState.update { currentState ->
            val filtered = filterServices(query, currentState.selectedFilter, masterServicesList)
            currentState.copy(
                searchQuery = query,
                services = filtered
            )
        }
    }

    fun onFilterSelected(filter: FilterType) {
        _uiState.update { currentState ->
            val filtered = filterServices(currentState.searchQuery, filter, masterServicesList)
            currentState.copy(
                selectedFilter = filter,
                services = filtered
            )
        }
    }

    fun onPinToggle(serviceId: String) {
        masterServicesList = masterServicesList.map { service ->
            if (service.id == serviceId) {
                service.copy(isPinned = !service.isPinned)
            } else {
                service
            }
        }
        _uiState.update { currentState ->
            val filtered = filterServices(currentState.searchQuery, currentState.selectedFilter, masterServicesList)
            currentState.copy(services = filtered)
        }
    }
}
