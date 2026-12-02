package com.example.pulse.ui

import com.example.pulse.model.ServiceStatus

enum class FilterType {
    All,
    Issues,
    Pinned
}

data class DashboardUiState(
    val searchQuery: String = "",
    val selectedFilter: FilterType = FilterType.All,
    val services: List<ServiceStatus> = emptyList(),
    val isLoading: Boolean = false
)

