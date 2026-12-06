package com.example.domain.model

enum class DifficultyTier(
    val titleFa: String,
    val levelRange: IntRange,
    val descriptionFa: String
) {
    EASY(
        titleFa = "آسان",
        levelRange = 1..20,
        descriptionFa = "فرصت‌های فراوان برای یادگیری و تسلط بر منطق کشف رمز"
    ),
    MEDIUM(
        titleFa = "متوسط",
        levelRange = 21..50,
        descriptionFa = "کاهش فرصت‌ها و نیاز به استراتژی دقیق‌تر"
    ),
    HARD(
        titleFa = "سخت",
        levelRange = 51..80,
        descriptionFa = "محدودیت زمانی و فرصت‌های کم برای تحلیل‌گران حرفه‌ای"
    ),
    PRO(
        titleFa = "حرفه‌ای",
        levelRange = 81..100,
        descriptionFa = "چالش نهایی رمزگشایی با کمترین فرصت و فشار زمان"
    )
}

data class LevelConfig(
    val levelNumber: Int,
    val tier: DifficultyTier,
    val maxAttempts: Int,
    val timeLimitSeconds: Int?,
    val baseCoinReward: Int,
    val titleFa: String,
    val isBossLevel: Boolean = false
)

enum class DigitMatchStatus {
    EXACT,
    MISPLACED,
    WRONG
}

data class GuessEvaluation(
    val guess: String,
    val exactMatches: Int,
    val misplacedMatches: Int
)

enum class HintType(
    val titleFa: String,
    val descriptionFa: String,
    val coinCost: Int
) {
    REVEAL_DIGIT(
        titleFa = "کشف یک رقم",
        descriptionFa = "یکی از ارقام مخفی را در جایگاه دقیقش آشکار می‌کند",
        coinCost = 40
    ),
    ELIMINATE_TWO(
        titleFa = "حذف ۲ عدد غلط",
        descriptionFa = "دو عدد که در رمز وجود ندارند را خط می‌زند",
        coinCost = 25
    ),
    EXTRA_ATTEMPT(
        titleFa = "۱ فرصت اضافه",
        descriptionFa = "یک شانس حدس جدید به بازی فعلی اضافه می‌کند",
        coinCost = 35
    )
}

sealed class GameMode {
    data class Level(val levelNumber: Int) : GameMode()
    data class Daily(val dateKey: String) : GameMode()
}

data class MatchResultSummary(
    val isWin: Boolean,
    val isTimeout: Boolean,
    val isDaily: Boolean,
    val levelNumber: Int,
    val secretCode: String,
    val attemptsUsed: Int,
    val maxAttempts: Int,
    val elapsedSeconds: Int,
    val starsEarned: Int,
    val coinsEarned: Int,
    val scoreEarned: Int,
    val isNewRecord: Boolean
)
