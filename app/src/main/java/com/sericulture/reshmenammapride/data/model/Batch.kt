package com.sericulture.reshmenammapride.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "batches")
data class Batch(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val startDate: Long = System.currentTimeMillis(),
    val breed: String,           // "Bivoltine" or "Multivoltine"
    val currentInstar: Int,      // 1 to 5
    val yieldKg: Float = 0f,
    val isArchived: Boolean = false
)