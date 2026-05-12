package com.sericulture.reshmenammapride.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "climate_logs")
data class ClimateLog(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val batchId: Int,
    val temperature: Float,
    val humidity: Float,
    val timestamp: Long = System.currentTimeMillis(),
    val session: String   // "morning", "afternoon", "evening"
)