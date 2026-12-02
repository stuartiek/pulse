package com.example.pulse.model

data class ServiceStatus(
    val id: String,
    val name: String,
    val description: String,
    val status: String,
    val isPinned: Boolean = false,
    val outageHistory: List<Int> = emptyList()
)