package com.example.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "daily_logs")
data class DailyLogEntity(
    @PrimaryKey val epochDay: Long,
    val completedCount: Int = 0,
    val waterGlasses: Int = 0,
    val waterGoal: Int = 8,
)
