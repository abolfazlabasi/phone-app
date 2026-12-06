package com.example.domain.engine

import com.example.domain.model.DifficultyTier
import com.example.domain.model.LevelConfig

object LevelCatalog {

    const val TOTAL_LEVELS = 100

    private val milestoneTitles = mapOf(
        1 to "اولین قفل",
        10 to "نگهبان برنزی",
        20 to "دروازه نقره‌ای",
        21 to "ورود به بخش میانی",
        35 to "رمزگذار هوشمند",
        50 to "برج میانی",
        51 to "تالار سختی",
        65 to "شکنجه زمان",
        80 to "دژ پولادین",
        81 to "حوزه حرفه‌ای",
        90 to "چالش استادان",
        100 to "گاوصندوق نهایی"
    )

    val allLevels: List<LevelConfig> by lazy {
        (1..TOTAL_LEVELS).map { buildLevelConfig(it) }
    }

    fun getLevel(levelNumber: Int): LevelConfig {
        val clamped = levelNumber.coerceIn(1, TOTAL_LEVELS)
        return allLevels[clamped - 1]
    }

    fun getDailyChallengeConfig(): LevelConfig {
        return LevelConfig(
            levelNumber = 0,
            tier = DifficultyTier.MEDIUM,
            maxAttempts = 7,
            timeLimitSeconds = null,
            baseCoinReward = 80,
            titleFa = "چالش روزانه",
            isBossLevel = false
        )
    }

    private fun buildLevelConfig(level: Int): LevelConfig {
        val tier = when (level) {
            in 1..20 -> DifficultyTier.EASY
            in 21..50 -> DifficultyTier.MEDIUM
            in 51..80 -> DifficultyTier.HARD
            else -> DifficultyTier.PRO
        }

        val maxAttempts = when (level) {
            in 1..10 -> 10
            in 11..20 -> 9
            in 21..35 -> 8
            in 36..50 -> 7
            in 51..65 -> 7
            in 66..80 -> 6
            in 81..90 -> 6
            else -> 5
        }

        val timeLimitSeconds = when (level) {
            in 1..50 -> null
            in 51..65 -> 240
            in 66..80 -> 210
            in 81..90 -> 180
            else -> 150
        }

        val isBoss = (level % 10 == 0)

        val baseCoinReward = when (level) {
            in 1..20 -> 25 + (level / 2)
            in 21..50 -> 40 + ((level - 20) / 3)
            in 51..80 -> 60 + ((level - 50) / 2)
            in 81..99 -> 85 + (level - 80)
            else -> 250
        } + if (isBoss && level < 100) 25 else 0

        val title = milestoneTitles[level] ?: when {
            isBoss -> "قفل ویژه"
            tier == DifficultyTier.EASY -> "رمز مقدماتی"
            tier == DifficultyTier.MEDIUM -> "رمز تاکتیکی"
            tier == DifficultyTier.HARD -> "رمز پیچیده"
            else -> "رمز نخبگان"
        }

        return LevelConfig(
            levelNumber = level,
            tier = tier,
            maxAttempts = maxAttempts,
            timeLimitSeconds = timeLimitSeconds,
            baseCoinReward = baseCoinReward,
            titleFa = title,
            isBossLevel = isBoss
        )
    }
}
