package com.sericulture.reshmenammapride.data.db

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import com.sericulture.reshmenammapride.data.model.Batch
import com.sericulture.reshmenammapride.data.model.ClimateLog

@Database(entities = [Batch::class, ClimateLog::class], version = 1, exportSchema = false)
abstract class AppDatabase : RoomDatabase() {
    abstract fun batchDao(): BatchDao
    abstract fun climateLogDao(): ClimateLogDao

    companion object {
        @Volatile private var INSTANCE: AppDatabase? = null

        fun getInstance(context: Context): AppDatabase {
            return INSTANCE ?: synchronized(this) {
                Room.databaseBuilder(context.applicationContext, AppDatabase::class.java, "reshme_db")
                    .build().also { INSTANCE = it }
            }
        }
    }
}