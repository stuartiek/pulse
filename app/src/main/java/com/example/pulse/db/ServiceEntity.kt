package com.example.pulse.db

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "monitored_services")
data class ServiceEntity(
    @PrimaryKey val id: String,
    val name: String,
    val description: String,
    val status: String,
    val isPinned: Boolean,
    val outageHistoryJson: String,
    val userNote: String = ""
)