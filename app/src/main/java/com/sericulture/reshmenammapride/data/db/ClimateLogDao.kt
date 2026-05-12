package com.sericulture.reshmenammapride.data.db

import androidx.lifecycle.LiveData
import androidx.room.*
import com.sericulture.reshmenammapride.data.model.ClimateLog

@Dao
interface ClimateLogDao {
    @Insert
    suspend fun insert(log: ClimateLog)

    @Query("SELECT * FROM climate_logs WHERE batchId = :batchId ORDER BY timestamp DESC")
    fun getLogsForBatch(batchId: Int): LiveData<List<ClimateLog>>

    @Query("SELECT * FROM climate_logs WHERE batchId = :batchId ORDER BY timestamp DESC LIMIT 1")
    suspend fun getLatestLog(batchId: Int): ClimateLog?

    @Query("SELECT COUNT(*) FROM climate_logs WHERE batchId = :batchId AND timestamp > :since")
    suspend fun countLogsToday(batchId: Int, since: Long): Int
}