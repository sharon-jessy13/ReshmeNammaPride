package com.sericulture.reshmenammapride.data.db

import androidx.lifecycle.LiveData
import androidx.room.*
import com.sericulture.reshmenammapride.data.model.Batch

@Dao
interface BatchDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(batch: Batch): Long

    @Update
    suspend fun update(batch: Batch)

    @Query("SELECT * FROM batches WHERE isArchived = 0 ORDER BY startDate DESC")
    fun getActiveBatches(): LiveData<List<Batch>>

    @Query("SELECT * FROM batches ORDER BY startDate DESC")
    fun getAllBatches(): LiveData<List<Batch>>

    @Query("SELECT * FROM batches WHERE id = :id")
    suspend fun getBatchById(id: Int): Batch?

    @Query("UPDATE batches SET currentInstar = :instar WHERE id = :id")
    suspend fun updateInstar(id: Int, instar: Int)

    @Query("UPDATE batches SET isArchived = 1, yieldKg = :yield WHERE id = :id")
    suspend fun archiveBatch(id: Int, yield: Float)
}