package com.example.ui.screens.settings

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.data.local.SettingsDataStore
import com.example.data.local.UserSettings
import com.example.data.repository.GameRepository
import com.example.platform.audio.HapticManager
import com.example.platform.audio.SoundEffectManager
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class SettingsViewModel(
    private val settingsDataStore: SettingsDataStore,
    private val repository: GameRepository,
    private val soundManager: SoundEffectManager,
    private val hapticManager: HapticManager
) : ViewModel() {

    val settingsState: StateFlow<UserSettings> = settingsDataStore.settingsFlow.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = UserSettings()
    )

    private val _events = MutableSharedFlow<String>(extraBufferCapacity = 4)
    val events: SharedFlow<String> = _events.asSharedFlow()

    fun setSoundEnabled(enabled: Boolean) {
        viewModelScope.launch {
            settingsDataStore.setSoundEnabled(enabled)
            soundManager.isEnabled = enabled
            if (enabled) soundManager.playDigitTap()
        }
    }

    fun setVibrationEnabled(enabled: Boolean) {
        viewModelScope.launch {
            settingsDataStore.setVibrationEnabled(enabled)
            hapticManager.isEnabled = enabled
            if (enabled) hapticManager.vibrateTap()
        }
    }

    fun setPersianDigitsEnabled(enabled: Boolean) {
        viewModelScope.launch {
            settingsDataStore.setPersianDigitsEnabled(enabled)
        }
    }

    fun resetAllProgress() {
        viewModelScope.launch {
            repository.resetAllProgress()
            soundManager.playHintUsed()
            hapticManager.vibrateSuccess()
            _events.emit("تمام پیشرفت بازی با موفقیت به حالت اولیه بازگشت.")
        }
    }

    class Factory(
        private val settingsDataStore: SettingsDataStore,
        private val repository: GameRepository,
        private val soundManager: SoundEffectManager,
        private val hapticManager: HapticManager
    ) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            return SettingsViewModel(
                settingsDataStore = settingsDataStore,
                repository = repository,
                soundManager = soundManager,
                hapticManager = hapticManager
            ) as T
        }
    }
}
