package com.example.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "health_tips")
data class HealthTipEntity(
    @PrimaryKey val id: String,
    val title: String,
    val summary: String,
    val whyItHelps: String,
    val body: String,
    val actionStepsSerialized: String,
    val categoryId: String,
    val readTimeMinutes: Int,
    val difficulty: String,
    val sourceNote: String,
    val isBookmarked: Boolean = false,
    val isRead: Boolean = false,
    val lastCompletedEpochDay: Long? = null,
    val createdOrder: Int = 0,
) {
    val category: HealthCategory
        get() = HealthCategory.fromId(categoryId)

    val actionSteps: List<String>
        get() = actionStepsSerialized
            .split("||")
            .map { it.trim() }
            .filter { it.isNotEmpty() }

    fun isCompletedOn(epochDay: Long): Boolean = lastCompletedEpochDay == epochDay
}
