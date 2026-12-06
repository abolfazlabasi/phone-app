package com.example.ui.screens.stats

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.data.local.SettingsDataStore
import com.example.data.local.entity.LevelStatusEntity
import com.example.data.local.entity.MatchHistoryEntity
import com.example.data.local.entity.PlayerProgressEntity
import com.example.data.repository.GameRepository
import com.example.domain.engine.LevelCatalog
import com.example.domain.model.DifficultyTier
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn

data class StatsUiState(
    val progress: PlayerProgressEntity = PlayerProgressEntity(),
    val levelStatuses: Map<Int, LevelStatusEntity> = emptyMap(),
    val recentHistory: List<MatchHistoryEntity> = emptyList(),
    val usePersianDigits: Boolean = true
) {
    val totalGames: Int get() = progress.totalWins + progress.totalLosses
    val winRatePercent: Int
        get() = if (totalGames == 0) 0 else ((progress.totalWins * 100f) / totalGames).toInt()
    val totalStars: Int get() = levelStatuses.values.sumOf { it.stars }
    val completedLevels: Int get() = levelStatuses.values.count { it.isCompleted }

    fun completedInTier(tier: DifficultyTier): Int {
        return tier.levelRange.count { levelStatuses[it]?.isCompleted == true }
    }

    fun totalInTier(tier: DifficultyTier): Int = tier.levelRange.count()
}

class StatsViewModel(
    repository: GameRepository,
    settingsDataStore: SettingsDataStore
) : ViewModel() {

    val uiState: StateFlow<StatsUiState> = combine(
        repository.observePlayerProgress(),
        repository.observeAllLevelStatuses(),
        repository.observeRecentHistory(),
        settingsDataStore.settingsFlow
    ) { progress, levels, history, settings ->
        StatsUiState(
            progress = progress,
            levelStatuses = levels,
            recentHistory = history,
            usePersianDigits = settings.persianDigitsEnabled
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = StatsUiState()
    )

    class Factory(
        private val repository: GameRepository,
        private val settingsDataStore: SettingsDataStore
    ) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            return StatsViewModel(repository, settingsDataStore) as T
        }
    }
}
