package com.example.ui.screens.start

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.data.local.SettingsDataStore
import com.example.data.local.UserSettings
import com.example.data.local.entity.ActiveSessionEntity
import com.example.data.local.entity.DailyChallengeEntity
import com.example.data.local.entity.LevelStatusEntity
import com.example.data.local.entity.PlayerProgressEntity
import com.example.data.repository.GameRepository
import com.example.domain.engine.CodeBreakerEngine
import com.example.domain.engine.LevelCatalog
import com.example.domain.model.DifficultyTier
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class HubUiState(
    val progress: PlayerProgressEntity = PlayerProgressEntity(),
    val levelStatuses: Map<Int, LevelStatusEntity> = emptyMap(),
    val dailyChallenge: DailyChallengeEntity? = null,
    val activeSession: ActiveSessionEntity? = null,
    val settings: UserSettings = UserSettings(),
    val selectedTierFilter: DifficultyTier? = null,
    val showTutorialModal: Boolean = false,
    val todayDateKey: String = CodeBreakerEngine.getCurrentDateKey()
) {
    val totalStars: Int
        get() = levelStatuses.values.sumOf { it.stars }

    val completedLevelsCount: Int
        get() = levelStatuses.values.count { it.isCompleted }

    val maxPossibleStars: Int
        get() = LevelCatalog.TOTAL_LEVELS * 3
}

class HubViewModel(
    private val repository: GameRepository,
    private val settingsDataStore: SettingsDataStore
) : ViewModel() {

    private val selectedTier = MutableStateFlow<DifficultyTier?>(null)
    private val manualTutorialVisible = MutableStateFlow(false)
    private val todayKey = CodeBreakerEngine.getCurrentDateKey()

    val uiState: StateFlow<HubUiState> = combine(
        repository.observePlayerProgress(),
        repository.observeAllLevelStatuses(),
        repository.observeDailyChallenge(todayKey),
        repository.observeActiveSession(),
        settingsDataStore.settingsFlow
    ) { progress, levels, daily, activeSession, settings ->
        HubUiState(
            progress = progress,
            levelStatuses = levels,
            dailyChallenge = daily,
            activeSession = activeSession,
            settings = settings,
            todayDateKey = todayKey
        )
    }.combine(selectedTier) { state, tier ->
        state.copy(selectedTierFilter = tier)
    }.combine(manualTutorialVisible) { state, manualTutorial ->
        state.copy(
            showTutorialModal = manualTutorial || !state.settings.hasCompletedTutorial
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = HubUiState()
    )

    fun selectTier(tier: DifficultyTier?) {
        selectedTier.value = tier
    }

    fun openTutorial() {
        manualTutorialVisible.value = true
    }

    fun dismissTutorial() {
        manualTutorialVisible.value = false
        viewModelScope.launch {
            settingsDataStore.setTutorialCompleted(true)
        }
    }

    fun completeTutorial() {
        manualTutorialVisible.value = false
        viewModelScope.launch {
            settingsDataStore.setTutorialCompleted(true)
        }
    }

    class Factory(
        private val repository: GameRepository,
        private val settingsDataStore: SettingsDataStore
    ) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            return HubViewModel(repository, settingsDataStore) as T
        }
    }
}
