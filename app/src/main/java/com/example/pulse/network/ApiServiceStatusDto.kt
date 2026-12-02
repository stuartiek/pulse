package com.example.pulse.network

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class StatusPageSummaryDto(
    @SerialName("page") val page: StatusPageInfoDto? = null,
    @SerialName("status") val status: StatusPageStatusDto? = null,
    @SerialName("incidents") val incidents: List<StatusPageIncidentDto> = emptyList()
)

@Serializable
data class StatusPageInfoDto(
    @SerialName("name") val name: String = ""
)

@Serializable
data class StatusPageStatusDto(
    @SerialName("indicator") val indicator: String = "none",
    @SerialName("description") val description: String = "All Systems Operational"
)

@Serializable
data class StatusPageIncidentDto(
    @SerialName("id") val id: String = "",
    @SerialName("name") val name: String = "",
    @SerialName("status") val status: String = "",
    @SerialName("created_at") val createdAt: String = "",
    @SerialName("impact") val impact: String = "none"
)