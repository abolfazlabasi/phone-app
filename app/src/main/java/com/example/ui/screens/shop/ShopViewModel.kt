package com.example.ui.screens.shop

import android.app.Activity
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.data.local.SettingsDataStore
import com.example.data.local.entity.PlayerProgressEntity
import com.example.data.repository.GameRepository
import com.example.domain.engine.CodeBreakerEngine
import com.example.domain.model.HintType
import com.example.platform.audio.HapticManager
import com.example.platform.audio.SoundEffectManager
import com.example.platform.monetization.BazaarBillingGateway
import com.example.platform.monetization.BazaarCoinProduct
import com.example.platform.monetization.BazaarPurchaseResult
import com.example.platform.monetization.RewardedAdGateway
import com.example.platform.monetization.RewardedAdResult
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class ShopUiState(
    val progress: PlayerProgressEntity = PlayerProgressEntity(),
    val usePersianDigits: Boolean = true,
    val todayDateKey: String = CodeBreakerEngine.getCurrentDateKey(),
    val bazaarProducts: List<BazaarCoinProduct> = emptyList(),
    val isBillingConnected: Boolean = false,
    val isAdConnected: Boolean = false,
    val rewardedAdCoins: Int = 25,
    val sdkNoticeDialogMessage: String? = null
) {
    val isDailyGiftClaimed: Boolean
        get() = progress.lastDailyGiftDate == todayDateKey
}

class ShopViewModel(
    private val repository: GameRepository,
    settingsDataStore: SettingsDataStore,
    private val soundManager: SoundEffectManager,
    private val hapticManager: HapticManager,
    private val billingGateway: BazaarBillingGateway,
    private val adGateway: RewardedAdGateway
) : ViewModel() {

    private val sdkNoticeMessage = MutableStateFlow<String?>(null)
    private val _snackbarEvents = MutableSharedFlow<String>(extraBufferCapacity = 8)
    val snackbarEvents: SharedFlow<String> = _snackbarEvents.asSharedFlow()

    val uiState: StateFlow<ShopUiState> = combine(
        repository.observePlayerProgress(),
        settingsDataStore.settingsFlow,
        sdkNoticeMessage
    ) { progress, settings, notice ->
        ShopUiState(
            progress = progress,
            usePersianDigits = settings.persianDigitsEnabled,
            bazaarProducts = billingGateway.getCoinProducts(),
            isBillingConnected = billingGateway.isSdkConnected,
            isAdConnected = adGateway.isSdkConnected,
            rewardedAdCoins = adGateway.rewardCoinsAmount,
            sdkNoticeDialogMessage = notice
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = ShopUiState(bazaarProducts = billingGateway.getCoinProducts())
    )

    fun claimDailyGift() {
        viewModelScope.launch {
            val today = CodeBreakerEngine.getCurrentDateKey()
            val claimed = repository.claimDailyGift(today, giftCoins = 30)
            if (claimed) {
                soundManager.playVictory()
                hapticManager.vibrateSuccess()
                _snackbarEvents.emit("۳۰ سکه هدیه روزانه به حساب شما اضافه شد!")
            } else {
                _snackbarEvents.emit("جایزه امروز قبلاً دریافت شده است.")
            }
        }
    }

    fun buyHintPack(hintType: HintType, quantity: Int, coinPrice: Int) {
        viewModelScope.launch {
            val ok = repository.buyHintWithCoins(hintType, quantity, coinPrice)
            if (ok) {
                soundManager.playHintUsed()
                hapticManager.vibrateSuccess()
                _snackbarEvents.emit("بسته ${hintType.titleFa} با موفقیت خریداری شد!")
            } else {
                soundManager.playError()
                hapticManager.vibrateError()
                _snackbarEvents.emit("سکه کافی ندارید!")
            }
        }
    }

    fun buyComboBundle(coinPrice: Int) {
        viewModelScope.launch {
            val ok = repository.buyComboHintBundle(coinPrice)
            if (ok) {
                soundManager.playVictory()
                hapticManager.vibrateSuccess()
                _snackbarEvents.emit("بسته ویژه ترکیبی با موفقیت اضافه شد!")
            } else {
                soundManager.playError()
                hapticManager.vibrateError()
                _snackbarEvents.emit("سکه کافی ندارید!")
            }
        }
    }

    fun purchaseBazaarProduct(activity: Activity?, sku: String) {
        viewModelScope.launch {
            when (val result = billingGateway.purchaseProduct(activity, sku)) {
                is BazaarPurchaseResult.Success -> {
                    repository.addCoins(result.coinsGranted)
                    soundManager.playVictory()
                    hapticManager.vibrateVictory()
                    _snackbarEvents.emit("${result.coinsGranted} سکه اضافه شد!")
                }
                is BazaarPurchaseResult.NotConfigured -> {
                    sdkNoticeMessage.value = result.messageFa
                }
                is BazaarPurchaseResult.Error -> {
                    _snackbarEvents.emit(result.messageFa)
                }
                BazaarPurchaseResult.Cancelled -> Unit
            }
        }
    }

    fun watchRewardedAd(activity: Activity?) {
        viewModelScope.launch {
            when (val result = adGateway.showRewardedAd(activity)) {
                is RewardedAdResult.Rewarded -> {
                    repository.addCoins(result.coinsGranted)
                    soundManager.playVictory()
                    hapticManager.vibrateSuccess()
                    _snackbarEvents.emit("${result.coinsGranted} سکه جایزه تبلیغ اضافه شد!")
                }
                is RewardedAdResult.NotConfigured -> {
                    sdkNoticeMessage.value = result.messageFa
                }
                is RewardedAdResult.Failed -> {
                    _snackbarEvents.emit(result.messageFa)
                }
                RewardedAdResult.Dismissed -> Unit
            }
        }
    }

    fun dismissSdkNotice() {
        sdkNoticeMessage.value = null
    }

    class Factory(
        private val repository: GameRepository,
        private val settingsDataStore: SettingsDataStore,
        private val soundManager: SoundEffectManager,
        private val hapticManager: HapticManager,
        private val billingGateway: BazaarBillingGateway,
        private val adGateway: RewardedAdGateway
    ) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            return ShopViewModel(
                repository = repository,
                settingsDataStore = settingsDataStore,
                soundManager = soundManager,
                hapticManager = hapticManager,
                billingGateway = billingGateway,
                adGateway = adGateway
            ) as T
        }
    }
}
