package com.example.data.local

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.settingsDataStore: DataStore<Preferences> by preferencesDataStore(
    name = "ramzgosha_settings"
)

data class UserSettings(
    val soundEnabled: Boolean = true,
    val vibrationEnabled: Boolean = true,
    val persianDigitsEnabled: Boolean = true,
    val hasCompletedTutorial: Boolean = false
)

class SettingsDataStore(private val context: Context) {

    private object Keys {
        val SOUND_ENABLED = booleanPreferencesKey("sound_enabled")
        val VIBRATION_ENABLED = booleanPreferencesKey("vibration_enabled")
        val PERSIAN_DIGITS = booleanPreferencesKey("persian_digits_enabled")
        val TUTORIAL_COMPLETED = booleanPreferencesKey("has_completed_tutorial")
    }

    val settingsFlow: Flow<UserSettings> = context.settingsDataStore.data.map { prefs ->
        UserSettings(
            soundEnabled = prefs[Keys.SOUND_ENABLED] ?: true,
            vibrationEnabled = prefs[Keys.VIBRATION_ENABLED] ?: true,
            persianDigitsEnabled = prefs[Keys.PERSIAN_DIGITS] ?: true,
            hasCompletedTutorial = prefs[Keys.TUTORIAL_COMPLETED] ?: false
        )
    }

    suspend fun setSoundEnabled(enabled: Boolean) {
        context.settingsDataStore.edit { it[Keys.SOUND_ENABLED] = enabled }
    }

    suspend fun setVibrationEnabled(enabled: Boolean) {
        context.settingsDataStore.edit { it[Keys.VIBRATION_ENABLED] = enabled }
    }

    suspend fun setPersianDigitsEnabled(enabled: Boolean) {
        context.settingsDataStore.edit { it[Keys.PERSIAN_DIGITS] = enabled }
    }

    suspend fun setTutorialCompleted(completed: Boolean) {
        context.settingsDataStore.edit { it[Keys.TUTORIAL_COMPLETED] = completed }
    }
}
