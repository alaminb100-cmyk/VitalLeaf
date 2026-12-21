package com.example.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.HealthCategory
import com.example.data.HealthTipEntity
import com.example.data.HealthTipsRepository
import com.example.data.LocalDayUtil
import com.example.data.VitalLeafDatabase
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class VitalLeafViewModel(application: Application) : AndroidViewModel(application) {
    private val repository = HealthTipsRepository(
        VitalLeafDatabase.getInstance(application).healthTipDao(),
    )

    private val featuredOffset = MutableStateFlow(0)
    private val homeFeedFilter = MutableStateFlow(HomeFeedFilter.ALL)
    private val selectedCategory = MutableStateFlow<HealthCategory?>(null)
    private val searchQuery = MutableStateFlow("")
    private val sortMode = MutableStateFlow(ExploreSortMode.RECOMMENDED)
    private val savedTab = MutableStateFlow(SavedTab.BOOKMARKED)
    private val checkedStepsByTip = MutableStateFlow<Map<String, Set<Int>>>(emptyMap())
    private val showBreathingSheet = MutableStateFlow(false)

    private data class FilterInputs(
        val offset: Int,
        val homeFilter: HomeFeedFilter,
        val category: HealthCategory?,
        val query: String,
        val sort: ExploreSortMode,
        val savedTab: SavedTab,
        val checkedSteps: Map<String, Set<Int>>,
        val breathingVisible: Boolean,
    )

    private val filterFlow = combine(
        featuredOffset,
        homeFeedFilter,
        selectedCategory,
        searchQuery,
        sortMode,
    ) { offset, homeFilter, category, query, sort ->
        FilterInputs(
            offset = offset,
            homeFilter = homeFilter,
            category = category,
            query = query,
            sort = sort,
            savedTab = SavedTab.BOOKMARKED,
            checkedSteps = emptyMap(),
            breathingVisible = false,
        )
    }.combine(
        combine(savedTab, checkedStepsByTip, showBreathingSheet) { tab, steps, breathing ->
            Triple(tab, steps, breathing)
        },
    ) { partial, extra ->
        partial.copy(
            savedTab = extra.first,
            checkedSteps = extra.second,
            breathingVisible = extra.third,
        )
    }

    val uiState: StateFlow<VitalLeafUiState> = combine(
        repository.allTips,
        repository.dailyLogs,
        filterFlow,
    ) { tips, logs, filters ->
        val today = LocalDayUtil.currentEpochDay()
        val todayLog = logs.firstOrNull { it.epochDay == today }
        val featuredIndex = if (tips.isNotEmpty()) {
            Math.floorMod(today.toInt() + filters.offset, tips.size)
        } else {
            0
        }
        val completedTodayCount = tips.count { it.isCompletedOn(today) }
        val totalCompletedCount = tips.count { it.lastCompletedEpochDay != null }

        VitalLeafUiState(
            isLoading = tips.isEmpty(),
            allTips = tips,
            featuredTip = tips.getOrNull(featuredIndex),
            homeFeedFilter = filters.homeFilter,
            selectedCategory = filters.category,
            searchQuery = filters.query,
            sortMode = filters.sort,
            savedTab = filters.savedTab,
            todayEpochDay = today,
            completedTodayCount = completedTodayCount,
            dailyGoalCount = 3,
            totalCompletedCount = totalCompletedCount,
            currentStreak = repository.calculateStreak(logs, today),
            waterGlasses = todayLog?.waterGlasses ?: 0,
            waterGoal = todayLog?.waterGoal ?: 8,
            checkedStepsByTip = filters.checkedSteps,
            showBreathingSheet = filters.breathingVisible,
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = VitalLeafUiState(),
    )

    init {
        viewModelScope.launch {
            repository.ensureSeeded()
        }
    }

    fun getTipById(id: String): HealthTipEntity? =
        uiState.value.allTips.firstOrNull { it.id == id }

    fun shuffleFeaturedTip() {
        featuredOffset.update { it + 1 }
    }

    fun selectHomeFilter(filter: HomeFeedFilter) {
        homeFeedFilter.value = filter
    }

    fun selectCategory(category: HealthCategory?) {
        selectedCategory.value = category
    }

    fun updateSearchQuery(query: String) {
        searchQuery.value = query
    }

    fun selectSortMode(mode: ExploreSortMode) {
        sortMode.value = mode
    }

    fun selectSavedTab(tab: SavedTab) {
        savedTab.value = tab
    }

    fun toggleBookmark(tip: HealthTipEntity) {
        viewModelScope.launch {
            repository.toggleBookmark(tip)
        }
    }

    fun markRead(tipId: String) {
        viewModelScope.launch {
            repository.markRead(tipId)
        }
    }

    fun toggleCompletedToday(tip: HealthTipEntity) {
        viewModelScope.launch {
            repository.toggleCompletedToday(tip)
        }
    }

    fun addWaterGlass() {
        viewModelScope.launch {
            repository.adjustWaterGlasses(1)
        }
    }

    fun removeWaterGlass() {
        viewModelScope.launch {
            repository.adjustWaterGlasses(-1)
        }
    }

    fun toggleStepCheck(tipId: String, stepIndex: Int) {
        checkedStepsByTip.update { current ->
            val existing = current[tipId].orEmpty()
            val updated = if (stepIndex in existing) existing - stepIndex else existing + stepIndex
            current + (tipId to updated)
        }
    }

    fun openBreathingSheet() {
        showBreathingSheet.value = true
    }

    fun closeBreathingSheet() {
        showBreathingSheet.value = false
    }
}
