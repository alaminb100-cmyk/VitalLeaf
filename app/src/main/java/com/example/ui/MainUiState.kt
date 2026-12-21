package com.example.ui

import com.example.data.HealthCategory
import com.example.data.HealthTipEntity

enum class ExploreSortMode(val label: String) {
    RECOMMENDED("Recommended"),
    QUICKEST("Quick Wins"),
    UNREAD("Unread First"),
}

enum class HomeFeedFilter(val label: String) {
    ALL("All Tips"),
    QUICK_WINS("Quick Wins"),
    UNREAD("Unread"),
}

enum class SavedTab(val label: String) {
    BOOKMARKED("Bookmarked"),
    COMPLETED("Completed"),
}

data class VitalLeafUiState(
    val isLoading: Boolean = true,
    val allTips: List<HealthTipEntity> = emptyList(),
    val featuredTip: HealthTipEntity? = null,
    val homeFeedFilter: HomeFeedFilter = HomeFeedFilter.ALL,
    val selectedCategory: HealthCategory? = null,
    val searchQuery: String = "",
    val sortMode: ExploreSortMode = ExploreSortMode.RECOMMENDED,
    val savedTab: SavedTab = SavedTab.BOOKMARKED,
    val todayEpochDay: Long = 0L,
    val completedTodayCount: Int = 0,
    val dailyGoalCount: Int = 3,
    val totalCompletedCount: Int = 0,
    val currentStreak: Int = 0,
    val waterGlasses: Int = 0,
    val waterGoal: Int = 8,
    val checkedStepsByTip: Map<String, Set<Int>> = emptyMap(),
    val showBreathingSheet: Boolean = false,
) {
    val homeTips: List<HealthTipEntity>
        get() {
            val base = allTips.filter { it.id != featuredTip?.id }
            return when (homeFeedFilter) {
                HomeFeedFilter.ALL -> base
                HomeFeedFilter.QUICK_WINS -> base.filter { it.difficulty == "Quick Win" }
                HomeFeedFilter.UNREAD -> base.filter { !it.isRead }
            }
        }

    val exploreTips: List<HealthTipEntity>
        get() {
            val query = searchQuery.trim().lowercase()
            val filtered = allTips.filter { tip ->
                val matchesCategory = selectedCategory == null || tip.category == selectedCategory
                val matchesQuery = query.isEmpty() ||
                    tip.title.lowercase().contains(query) ||
                    tip.summary.lowercase().contains(query) ||
                    tip.body.lowercase().contains(query) ||
                    tip.category.label.lowercase().contains(query)
                matchesCategory && matchesQuery
            }
            return when (sortMode) {
                ExploreSortMode.RECOMMENDED -> filtered
                ExploreSortMode.QUICKEST -> filtered.sortedWith(
                    compareBy<HealthTipEntity> { it.difficulty != "Quick Win" }
                        .thenBy { it.readTimeMinutes },
                )
                ExploreSortMode.UNREAD -> filtered.sortedWith(
                    compareBy<HealthTipEntity> { it.isRead }
                        .thenBy { it.createdOrder },
                )
            }
        }

    val bookmarkedTips: List<HealthTipEntity>
        get() = allTips.filter { it.isBookmarked }

    val completedTips: List<HealthTipEntity>
        get() = allTips
            .filter { it.lastCompletedEpochDay != null }
            .sortedByDescending { it.lastCompletedEpochDay ?: 0L }
}
