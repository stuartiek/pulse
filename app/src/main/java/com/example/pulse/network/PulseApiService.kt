package com.example.pulse.network

import retrofit2.http.GET
import retrofit2.http.Url

interface PulseApiService {

    @GET
    suspend fun getStatusPageSummary(@Url url: String): StatusPageSummaryDto
}