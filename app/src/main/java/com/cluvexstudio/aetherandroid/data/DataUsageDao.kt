package com.cluvexstudio.aetherandroid.data

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface DataUsageDao {

    @Query("SELECT * FROM daily_data_usage ORDER BY dateIso DESC")
    fun getAllDailyUsage(): Flow<List<DailyDataUsage>>

    @Query("SELECT * FROM daily_data_usage WHERE dateIso = :dateIso LIMIT 1")
    suspend fun getDailyUsageForDateSync(dateIso: String): DailyDataUsage?

    @Query("SELECT * FROM daily_data_usage WHERE dateIso = :dateIso LIMIT 1")
    fun getDailyUsageForDateFlow(dateIso: String): Flow<DailyDataUsage?>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertOrUpdate(usage: DailyDataUsage)

    @Query("DELETE FROM daily_data_usage")
    suspend fun clearAll()
}
