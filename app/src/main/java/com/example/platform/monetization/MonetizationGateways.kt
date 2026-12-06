package com.example.platform.monetization

import android.app.Activity

/**
 * مدل محصول پرداخت درون‌برنامه‌ای (آماده اتصال به کافه‌بازار / Poolakey)
 */
data class BazaarCoinProduct(
    val sku: String,
    val titleFa: String,
    val subtitleFa: String,
    val coinAmount: Int,
    val priceTomanLabel: String,
    val isPopular: Boolean = false
)

sealed class BazaarPurchaseResult {
    data class Success(val sku: String, val coinsGranted: Int) : BazaarPurchaseResult()
    data object Cancelled : BazaarPurchaseResult()
    data class NotConfigured(val messageFa: String) : BazaarPurchaseResult()
    data class Error(val messageFa: String) : BazaarPurchaseResult()
}

sealed class RewardedAdResult {
    data class Rewarded(val coinsGranted: Int) : RewardedAdResult()
    data object Dismissed : RewardedAdResult()
    data class NotConfigured(val messageFa: String) : RewardedAdResult()
    data class Failed(val messageFa: String) : RewardedAdResult()
}

/**
 * رابط استاندارد درگاه پرداخت درون‌برنامه‌ای کافه‌بازار.
 * در نسخه انتشار، پیاده‌سازی Poolakey جایگزین OfflineBazaarBillingGateway می‌شود.
 */
interface BazaarBillingGateway {
    val isSdkConnected: Boolean
    fun getCoinProducts(): List<BazaarCoinProduct>
    suspend fun purchaseProduct(activity: Activity?, sku: String): BazaarPurchaseResult
}

/**
 * رابط استاندارد تبلیغات ویدیویی جایزه‌دار (مانند تپسل، ادیوری یا AdMob).
 */
interface RewardedAdGateway {
    val isSdkConnected: Boolean
    val rewardCoinsAmount: Int
    fun isRewardedAdReady(): Boolean
    suspend fun showRewardedAd(activity: Activity?): RewardedAdResult
}

class OfflineBazaarBillingGateway : BazaarBillingGateway {

    override val isSdkConnected: Boolean = false

    override fun getCoinProducts(): List<BazaarCoinProduct> = listOf(
        BazaarCoinProduct(
            sku = "ramzgosha_coins_200",
            titleFa = "بسته ۲۰۰ سکه",
            subtitleFa = "مناسب برای دریافت چندین راهنما",
            coinAmount = 200,
            priceTomanLabel = "۱۹,۰۰۰ تومان"
        ),
        BazaarCoinProduct(
            sku = "ramzgosha_coins_600",
            titleFa = "بسته ۶۰۰ سکه",
            subtitleFa = "پرفروش‌ترین بسته برای مراحل سخت",
            coinAmount = 600,
            priceTomanLabel = "۴۹,۰۰۰ تومان",
            isPopular = true
        ),
        BazaarCoinProduct(
            sku = "ramzgosha_coins_1500",
            titleFa = "بسته ۱۵۰۰ سکه",
            subtitleFa = "بسته حرفه‌ای بدون محدودیت",
            coinAmount = 1500,
            priceTomanLabel = "۹۹,۰۰۰ تومان"
        )
    )

    override suspend fun purchaseProduct(activity: Activity?, sku: String): BazaarPurchaseResult {
        return BazaarPurchaseResult.NotConfigured(
            messageFa = "درگاه پرداخت کافه‌بازار (Poolakey) هنوز کلید RSA خود را دریافت نکرده است. این رابط آماده اتصال در نسخه انتشار است."
        )
    }
}

class OfflineRewardedAdGateway : RewardedAdGateway {

    override val isSdkConnected: Boolean = false
    override val rewardCoinsAmount: Int = 25

    override fun isRewardedAdReady(): Boolean = false

    override suspend fun showRewardedAd(activity: Activity?): RewardedAdResult {
        return RewardedAdResult.NotConfigured(
            messageFa = "سرویس تبلیغات ویدیویی (تپسل/ادیوری) هنوز با شناسه تبلیغاتی پیکربندی نشده است. رابط اتصال آماده است."
        )
    }
}
