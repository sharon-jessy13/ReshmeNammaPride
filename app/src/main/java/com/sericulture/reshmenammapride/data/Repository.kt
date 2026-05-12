package com.sericulture.reshmenammapride.data

import android.content.Context
import com.sericulture.reshmenammapride.data.db.AppDatabase
import com.sericulture.reshmenammapride.data.model.Batch
import com.sericulture.reshmenammapride.data.model.ClimateLog

class Repository(context: Context) {
    private val db = AppDatabase.getInstance(context)
    private val batchDao = db.batchDao()
    private val climateDao = db.climateLogDao()

    // Batch operations
    suspend fun insertBatch(batch: Batch) = batchDao.insert(batch)
    suspend fun updateInstar(batchId: Int, instar: Int) = batchDao.updateInstar(batchId, instar)
    suspend fun archiveBatch(batchId: Int, yield: Float) = batchDao.archiveBatch(batchId, yield)
    fun getActiveBatches() = batchDao.getActiveBatches()
    fun getAllBatches() = batchDao.getAllBatches()
    suspend fun getBatchById(id: Int) = batchDao.getBatchById(id)

    // Climate log operations
    suspend fun insertLog(log: ClimateLog) = climateDao.insert(log)
    fun getLogsForBatch(batchId: Int) = climateDao.getLogsForBatch(batchId)
    suspend fun getLatestLog(batchId: Int) = climateDao.getLatestLog(batchId)
}