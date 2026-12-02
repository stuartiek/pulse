package com.example.pulse.db

import androidx.room.Dao
import androidx.room.Query
import androidx.room.Upsert
import kotlinx.coroutines.flow.Flow

@Dao
interface ServiceDao {

    @Query("SELECT * FROM monitored_services")
    fun getAllServices(): Flow<List<ServiceEntity>>

    @Query("SELECT * FROM monitored_services WHERE id = :id")
    suspend fun getServiceById(id: String): ServiceEntity?

    @Upsert
    suspend fun upsertServices(services: List<ServiceEntity>)

    @Query("UPDATE monitored_services SET isPinned = :isPinned WHERE id = :id")
    suspend fun updatePinStatus(id: String, isPinned: Boolean)

    @Query("UPDATE monitored_services SET userNote = :note WHERE id = :id")
    suspend fun updateUserNote(id: String, note: String)
}