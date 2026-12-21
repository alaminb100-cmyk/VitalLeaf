package com.example.data

import kotlinx.coroutines.flow.Flow

class HealthTipsRepository(private val dao: HealthTipDao) {
    val allTips: Flow<List<HealthTipEntity>> = dao.observeAllTips()
    val dailyLogs: Flow<List<DailyLogEntity>> = dao.observeDailyLogs()

    suspend fun ensureSeeded() {
        if (dao.countTips() == 0) {
            dao.insertAllIgnore(SeedData.tips)
        }
    }

    suspend fun toggleBookmark(tip: HealthTipEntity) {
        dao.setBookmarked(tip.id, !tip.isBookmarked)
    }

    suspend fun markRead(tipId: String) {
        dao.markRead(tipId)
    }

    suspend fun toggleCompletedToday(tip: HealthTipEntity) {
        val today = LocalDayUtil.currentEpochDay()
        val currentlyCompletedToday = tip.isCompletedOn(today)
        val newEpochDay = if (currentlyCompletedToday) null else today
        dao.setCompletedEpochDay(tip.id, newEpochDay)

        val currentLog = dao.getDailyLog(today) ?: DailyLogEntity(epochDay = today)
        val delta = if (currentlyCompletedToday) -1 else 1
        val nextCount = (currentLog.completedCount + delta).coerceAtLeast(0)
        dao.upsertDailyLog(currentLog.copy(completedCount = nextCount))
    }

    suspend fun adjustWaterGlasses(delta: Int) {
        val today = LocalDayUtil.currentEpochDay()
        val currentLog = dao.getDailyLog(today) ?: DailyLogEntity(epochDay = today)
        val nextWater = (currentLog.waterGlasses + delta).coerceIn(0, 16)
        dao.upsertDailyLog(currentLog.copy(waterGlasses = nextWater))
    }

    fun calculateStreak(logs: List<DailyLogEntity>, todayEpochDay: Long = LocalDayUtil.currentEpochDay()): Int {
        val activeDays = logs.filter { it.completedCount > 0 }.map { it.epochDay }.toSet()
        if (activeDays.isEmpty()) return 0

        var cursor = if (activeDays.contains(todayEpochDay)) {
            todayEpochDay
        } else if (activeDays.contains(todayEpochDay - 1)) {
            todayEpochDay - 1
        } else {
            return 0
        }

        var streak = 0
        while (activeDays.contains(cursor)) {
            streak++
            cursor--
        }
        return streak
    }
}
