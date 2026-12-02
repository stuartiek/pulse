package com.example.pulse.ui

import com.example.pulse.model.ServiceStatus

data class DetailUiState(
    val service: ServiceStatus? = null,
    val notes: String = "",
    val selectedCategory: String? = null,
    val isReportSubmitted: Boolean = false
)