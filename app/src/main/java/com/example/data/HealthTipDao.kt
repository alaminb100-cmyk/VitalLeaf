package com.example.data

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface HealthTipDao {
    @Query("SELECT * FROM health_tips ORDER BY createdOrder ASC")
    fun observeAllTips(): Flow<List<HealthTipEntity>>

    @Query("SELECT COUNT(*) FROM health_tips")
    suspend fun countTips(): Int

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertAllIgnore(tips: List<HealthTipEntity>)

    @Query("UPDATE health_tips SET isBookmarked = :bookmarked WHERE id = :id")
    suspend fun setBookmarked(id: String, bookmarked: Boolean)

    @Query("UPDATE health_tips SET isRead = 1 WHERE id = :id")
    suspend fun markRead(id: String)

    @Query("UPDATE health_tips SET lastCompletedEpochDay = :epochDay, isRead = 1 WHERE id = :id")
    suspend fun setCompletedEpochDay(id: String, epochDay: Long?)

    @Query("SELECT * FROM daily_logs ORDER BY epochDay DESC")
    fun observeDailyLogs(): Flow<List<DailyLogEntity>>

    @Query("SELECT * FROM daily_logs WHERE epochDay = :epochDay LIMIT 1")
    suspend fun getDailyLog(epochDay: Long): DailyLogEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertDailyLog(log: DailyLogEntity)
}
