package com.example.pulse.repository

import com.example.pulse.db.ServiceDao
import com.example.pulse.db.ServiceEntity
import com.example.pulse.model.ServiceStatus
import com.example.pulse.network.NetworkClient
import com.example.pulse.network.StatusPageIncidentDto
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.withContext
import java.time.OffsetDateTime

private data class RealCompanyConfig(
    val id: String,
    val name: String,
    val url: String,
    val defaultPinned: Boolean
)

class PulseRepository(
    private val serviceDao: ServiceDao? = null
) {

    private val realCompanyEndpoints = listOf(
        RealCompanyConfig("1", "GitHub", "https://www.githubstatus.com/api/v2/summary.json", defaultPinned = true),
        RealCompanyConfig("2", "Discord", "https://discordstatus.com/api/v2/summary.json", defaultPinned = false),
        RealCompanyConfig("3", "Cloudflare", "https://cloudflarestatus.com/api/v2/summary.json", defaultPinned = true),
        RealCompanyConfig("4", "Reddit", "https://www.redditstatus.com/api/v2/summary.json", defaultPinned = false),
        RealCompanyConfig("5", "Vercel", "https://www.vercel-status.com/api/v2/summary.json", defaultPinned = false),
        RealCompanyConfig("6", "Dropbox", "https://status.dropbox.com/api/v2/summary.json", defaultPinned = false)
    )

    fun getServicesFlow(): Flow<List<ServiceStatus>>? {
        return serviceDao?.getAllServices()?.map { entities ->
            entities.map { entity ->
                ServiceStatus(
                    id = entity.id,
                    name = entity.name,
                    description = entity.description,
                    status = entity.status,
                    isPinned = entity.isPinned,
                    outageHistory = parseOutageHistoryJson(entity.outageHistoryJson)
                )
            }
        }
    }

    suspend fun refreshServices() = withContext(Dispatchers.IO) {
        try {
            val fetchedEntities = coroutineScope {
                realCompanyEndpoints.map { company ->
                    async {
                        fetchSingleCompanyEntity(company)
                    }
                }.awaitAll()
            }

            if (serviceDao != null) {
                val mergedEntities = fetchedEntities.map { newEntity ->
                    val existing = serviceDao.getServiceById(newEntity.id)
                    if (existing != null) {
                        newEntity.copy(
                            isPinned = existing.isPinned,
                            userNote = existing.userNote
                        )
                    } else {
                        newEntity
                    }
                }
                serviceDao.upsertServices(mergedEntities)
            }
        } catch (_: Throwable) {
        }
    }

    suspend fun togglePinStatus(serviceId: String, isPinned: Boolean) = withContext(Dispatchers.IO) {
        try {
            serviceDao?.updatePinStatus(serviceId, isPinned)
        } catch (_: Throwable) {
        }
    }

    suspend fun saveUserNote(serviceId: String, note: String) = withContext(Dispatchers.IO) {
        try {
            serviceDao?.updateUserNote(serviceId, note)
        } catch (_: Throwable) {
        }
    }

    suspend fun fetchFallbackList(): List<ServiceStatus> = withContext(Dispatchers.IO) {
        try {
            val entities = coroutineScope {
                realCompanyEndpoints.map { company ->
                    async {
                        fetchSingleCompanyEntity(company)
                    }
                }.awaitAll()
            }
            entities.map { entity ->
                ServiceStatus(
                    id = entity.id,
                    name = entity.name,
                    description = entity.description,
                    status = entity.status,
                    isPinned = entity.isPinned,
                    outageHistory = parseOutageHistoryJson(entity.outageHistoryJson)
                )
            }
        } catch (_: Throwable) {
            emptyList()
        }
    }

    private suspend fun fetchSingleCompanyEntity(company: RealCompanyConfig): ServiceEntity = withContext(Dispatchers.IO) {
        try {
            val summary = NetworkClient.fetchStatusPageSummary(company.url)
            val indicator = summary?.status?.indicator ?: "none"
            val statusStr = when (indicator.lowercase()) {
                "none" -> "OPERATIONAL"
                "minor" -> "DEGRADED"
                "major", "critical" -> "OUTAGE"
                else -> "OPERATIONAL"
            }
            val descriptionStr = summary?.status?.description ?: "${company.name} Live Status"
            val realSpikeHistory = calculateLive24HourSpikes(summary?.incidents ?: emptyList())

            ServiceEntity(
                id = company.id,
                name = summary?.page?.name?.ifBlank { company.name } ?: company.name,
                description = descriptionStr,
                status = statusStr,
                isPinned = company.defaultPinned,
                outageHistoryJson = realSpikeHistory.joinToString(",")
            )
        } catch (_: Throwable) {
            ServiceEntity(
                id = company.id,
                name = company.name,
                description = "Live Status Telemetry",
                status = "OPERATIONAL",
                isPinned = company.defaultPinned,
                outageHistoryJson = List(24) { 0 }.joinToString(",")
            )
        }
    }

    private fun calculateLive24HourSpikes(incidents: List<StatusPageIncidentDto>): List<Int> {
        val hourlyCounts = IntArray(24)
        val now = System.currentTimeMillis()
        val oneHourMs = 3600_000L

        for (incident in incidents) {
            if (incident.createdAt.isBlank()) continue
            try {
                val incidentTime = OffsetDateTime.parse(incident.createdAt).toInstant().toEpochMilli()
                val ageMs = now - incidentTime
                val hoursAgo = (ageMs / oneHourMs).toInt()

                if (hoursAgo in 0..23) {
                    val index = 23 - hoursAgo
                    val impactWeight = when (incident.impact.lowercase()) {
                        "critical", "major" -> 4
                        "minor" -> 2
                        else -> 1
                    }
                    hourlyCounts[index] += impactWeight
                }
            } catch (_: Throwable) {
            }
        }
        return hourlyCounts.toList()
    }

    private fun parseOutageHistoryJson(json: String): List<Int> {
        return if (json.isBlank()) {
            List(24) { 0 }
        } else {
            try {
                json.split(",").map { it.trim().toInt() }
            } catch (_: Throwable) {
                List(24) { 0 }
            }
        }
    }
}
