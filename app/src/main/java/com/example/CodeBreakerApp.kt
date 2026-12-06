package com.example

import android.app.Application
import com.example.data.local.AppDatabase
import com.example.data.local.SettingsDataStore
import com.example.data.repository.GameRepository
import com.example.platform.audio.HapticManager
import com.example.platform.audio.SoundEffectManager
import com.example.platform.monetization.BazaarBillingGateway
import com.example.platform.monetization.OfflineBazaarBillingGateway
import com.example.platform.monetization.OfflineRewardedAdGateway
import com.example.platform.monetization.RewardedAdGateway
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch

class AppContainer(application: Application) {
    val database: AppDatabase by lazy { AppDatabase.getInstance(application) }
    val settingsDataStore: SettingsDataStore by lazy { SettingsDataStore(application) }
    val repository: GameRepository by lazy { GameRepository(database) }
    val soundManager: SoundEffectManager by lazy { SoundEffectManager() }
    val hapticManager: HapticManager by lazy { HapticManager(application) }
    val billingGateway: BazaarBillingGateway by lazy { OfflineBazaarBillingGateway() }
    val adGateway: RewardedAdGateway by lazy { OfflineRewardedAdGateway() }
}

class CodeBreakerApp : Application() {

    lateinit var container: AppContainer
        private set

    private val appScope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

    override fun onCreate() {
        super.onCreate()
        container = AppContainer(this)
        appScope.launch {
            container.repository.ensureInitialized()
        }
        appScope.launch {
            container.settingsDataStore.settingsFlow.collectLatest { settings ->
                container.soundManager.isEnabled = settings.soundEnabled
                container.hapticManager.isEnabled = settings.vibrationEnabled
            }
        }
    }
}
