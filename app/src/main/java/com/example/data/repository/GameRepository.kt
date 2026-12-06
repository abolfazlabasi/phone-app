package com.example.data.repository

import com.example.data.local.AppDatabase
import com.example.data.local.entity.ActiveSessionEntity
import com.example.data.local.entity.DailyChallengeEntity
import com.example.data.local.entity.LevelStatusEntity
import com.example.data.local.entity.MatchHistoryEntity
import com.example.data.local.entity.PlayerProgressEntity
import com.example.domain.engine.CodeBreakerEngine
import com.example.domain.engine.LevelCatalog
import com.example.domain.model.HintType
import com.example.domain.model.MatchResultSummary
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock

class GameRepository(private val database: AppDatabase) {

    private val progressDao = database.playerProgressDao()
    private val levelDao = database.levelStatusDao()
    private val dailyDao = database.dailyChallengeDao()
    private val activeSessionDao = database.activeSessionDao()
    private val historyDao = database.matchHistoryDao()
    private val writeMutex = Mutex()

    fun observePlayerProgress(): Flow<PlayerProgressEntity> =
        progressDao.observeProgress().map { it ?: PlayerProgressEntity() }

    fun observeAllLevelStatuses(): Flow<Map<Int, LevelStatusEntity>> =
        levelDao.observeAllLevels().map { list -> list.associateBy { it.levelNumber } }

    fun observeDailyChallenge(dateKey: String): Flow<DailyChallengeEntity?> =
        dailyDao.observeDailyChallenge(dateKey)

    fun observeActiveSession(): Flow<ActiveSessionEntity?> =
        activeSessionDao.observeActiveSession()

    fun observeRecentHistory(): Flow<List<MatchHistoryEntity>> =
        historyDao.observeRecentHistory()

    suspend fun ensureInitialized() {
        writeMutex.withLock {
            if (progressDao.getProgress() == null) {
                progressDao.upsertProgress(PlayerProgressEntity())
            }
        }
    }

    suspend fun getOrCreateLevelSession(
        levelNumber: Int,
        forceNew: Boolean = false
    ): ActiveSessionEntity {
        return writeMutex.withLock {
            val clampedLevel = levelNumber.coerceIn(1, LevelCatalog.TOTAL_LEVELS)
            val existing = activeSessionDao.getActiveSession()
            if (!forceNew && existing != null && !existing.isDaily && existing.levelNumber == clampedLevel) {
                return@withLock existing
            }

            val config = LevelCatalog.getLevel(clampedLevel)
            val levelStatus = levelDao.getLevelStatus(clampedLevel)
            val excludedCodes = buildSet {
                levelStatus?.lastSecretCode?.takeIf { it.isNotEmpty() }?.let { add(it) }
                existing?.secretCode?.takeIf { it.isNotEmpty() }?.let { add(it) }
                addAll(levelDao.getAllRecentSecretCodes().takeLast(20))
            }
            val secret = CodeBreakerEngine.generateSecretCode(excludeCodes = excludedCodes)

            // Update lastPlayedLevel
            val currentProgress = progressDao.getProgress() ?: PlayerProgressEntity()
            progressDao.upsertProgress(currentProgress.copy(lastPlayedLevel = clampedLevel))

            // Save last secret code for anti-duplicate tracking
            levelDao.upsertLevelStatus(
                (levelStatus ?: LevelStatusEntity(levelNumber = clampedLevel))
                    .copy(lastSecretCode = secret)
            )

            val newSession = ActiveSessionEntity(
                sessionId = 1,
                isDaily = false,
                levelNumber = clampedLevel,
                dateKey = "",
                secretCode = secret,
                maxAttempts = config.maxAttempts
            )
            activeSessionDao.upsertActiveSession(newSession)
            newSession
        }
    }

    suspend fun getOrCreateDailySession(dateKey: String): ActiveSessionEntity {
        return writeMutex.withLock {
            val existing = activeSessionDao.getActiveSession()
            if (existing != null && existing.isDaily && existing.dateKey == dateKey) {
                return@withLock existing
            }
            val dailyRecord = dailyDao.getDailyChallenge(dateKey)
            val secret = dailyRecord?.secretCode ?: CodeBreakerEngine.generateDailySecretCode(dateKey)
            if (dailyRecord == null) {
                dailyDao.upsertDailyChallenge(
                    DailyChallengeEntity(
                        dateKey = dateKey,
                        secretCode = secret
                    )
                )
            }
            val config = LevelCatalog.getDailyChallengeConfig()
            val newSession = ActiveSessionEntity(
                sessionId = 1,
                isDaily = true,
                levelNumber = 0,
                dateKey = dateKey,
                secretCode = secret,
                maxAttempts = config.maxAttempts
            )
            activeSessionDao.upsertActiveSession(newSession)
            newSession
        }
    }

    suspend fun saveActiveSession(session: ActiveSessionEntity) {
        writeMutex.withLock {
            activeSessionDao.upsertActiveSession(session)
        }
    }

    suspend fun clearActiveSession() {
        writeMutex.withLock {
            activeSessionDao.clear()
        }
    }

    suspend fun recordVictory(
        isDaily: Boolean,
        levelNumber: Int,
        dateKey: String,
        secretCode: String,
        attemptsUsed: Int,
        maxAttempts: Int,
        elapsedSeconds: Int
    ): MatchResultSummary {
        return writeMutex.withLock {
            val progress = progressDao.getProgress() ?: PlayerProgressEntity()
            val config = if (isDaily) {
                LevelCatalog.getDailyChallengeConfig()
            } else {
                LevelCatalog.getLevel(levelNumber)
            }

            val stars = CodeBreakerEngine.calculateStars(attemptsUsed, maxAttempts)
            val existingLevel = if (!isDaily) levelDao.getLevelStatus(levelNumber) else null
            val existingDaily = if (isDaily) dailyDao.getDailyChallenge(dateKey) else null

            val isFirstClear = if (isDaily) {
                existingDaily?.isCompleted != true
            } else {
                existingLevel?.isCompleted != true
            }

            val coinsEarned = CodeBreakerEngine.calculateCoinsEarned(
                baseReward = config.baseCoinReward,
                attemptsUsed = attemptsUsed,
                maxAttempts = maxAttempts,
                isFirstTimeClear = isFirstClear
            )

            val scoreEarned = CodeBreakerEngine.calculateScore(
                levelNumber = levelNumber,
                attemptsUsed = attemptsUsed,
                maxAttempts = maxAttempts,
                elapsedSeconds = elapsedSeconds,
                isDaily = isDaily
            )

            val isNewBestScore = scoreEarned > progress.bestScore
            val newStreak = progress.currentStreak + 1
            val newBestStreak = maxOf(progress.bestStreak, newStreak)

            val nextUnlocked = if (!isDaily) {
                maxOf(
                    progress.highestUnlockedLevel,
                    (levelNumber + 1).coerceAtMost(LevelCatalog.TOTAL_LEVELS)
                )
            } else {
                progress.highestUnlockedLevel
            }

            progressDao.upsertProgress(
                progress.copy(
                    coins = progress.coins + coinsEarned,
                    highestUnlockedLevel = nextUnlocked,
                    lastPlayedLevel = if (!isDaily) {
                        (levelNumber + 1).coerceAtMost(LevelCatalog.TOTAL_LEVELS)
                    } else {
                        progress.lastPlayedLevel
                    },
                    totalWins = progress.totalWins + 1,
                    currentStreak = newStreak,
                    bestStreak = newBestStreak,
                    bestScore = maxOf(progress.bestScore, scoreEarned),
                    dailyWins = if (isDaily && isFirstClear) progress.dailyWins + 1 else progress.dailyWins
                )
            )

            if (isDaily) {
                dailyDao.upsertDailyChallenge(
                    DailyChallengeEntity(
                        dateKey = dateKey,
                        secretCode = secretCode,
                        isCompleted = true,
                        isFailed = false,
                        attemptsUsed = attemptsUsed,
                        elapsedSeconds = elapsedSeconds
                    )
                )
            } else {
                val prev = existingLevel ?: LevelStatusEntity(levelNumber = levelNumber)
                val bestAttempts = if (prev.bestAttempts == 0) attemptsUsed else minOf(prev.bestAttempts, attemptsUsed)
                val bestTime = if (prev.bestTimeSeconds == 0) elapsedSeconds else minOf(prev.bestTimeSeconds, elapsedSeconds)
                levelDao.upsertLevelStatus(
                    prev.copy(
                        isCompleted = true,
                        stars = maxOf(prev.stars, stars),
                        bestAttempts = bestAttempts,
                        bestTimeSeconds = bestTime,
                        lastSecretCode = secretCode
                    )
                )
            }

            historyDao.insertHistory(
                MatchHistoryEntity(
                    levelNumber = levelNumber,
                    isDaily = isDaily,
                    isWin = true,
                    attemptsUsed = attemptsUsed,
                    maxAttempts = maxAttempts,
                    elapsedSeconds = elapsedSeconds,
                    scoreEarned = scoreEarned
                )
            )
            activeSessionDao.clear()

            MatchResultSummary(
                isWin = true,
                isTimeout = false,
                isDaily = isDaily,
                levelNumber = levelNumber,
                secretCode = secretCode,
                attemptsUsed = attemptsUsed,
                maxAttempts = maxAttempts,
                elapsedSeconds = elapsedSeconds,
                starsEarned = stars,
                coinsEarned = coinsEarned,
                scoreEarned = scoreEarned,
                isNewRecord = isNewBestScore
            )
        }
    }

    suspend fun recordDefeat(
        isDaily: Boolean,
        levelNumber: Int,
        dateKey: String,
        secretCode: String,
        attemptsUsed: Int,
        maxAttempts: Int,
        elapsedSeconds: Int,
        isTimeout: Boolean
    ): MatchResultSummary {
        return writeMutex.withLock {
            val progress = progressDao.getProgress() ?: PlayerProgressEntity()
            progressDao.upsertProgress(
                progress.copy(
                    totalLosses = progress.totalLosses + 1,
                    currentStreak = 0
                )
            )

            if (isDaily) {
                val existing = dailyDao.getDailyChallenge(dateKey)
                dailyDao.upsertDailyChallenge(
                    DailyChallengeEntity(
                        dateKey = dateKey,
                        secretCode = secretCode,
                        isCompleted = existing?.isCompleted ?: false,
                        isFailed = existing?.isCompleted != true,
                        attemptsUsed = attemptsUsed,
                        elapsedSeconds = elapsedSeconds
                    )
                )
            } else {
                val prev = levelDao.getLevelStatus(levelNumber) ?: LevelStatusEntity(levelNumber = levelNumber)
                levelDao.upsertLevelStatus(prev.copy(lastSecretCode = secretCode))
            }

            historyDao.insertHistory(
                MatchHistoryEntity(
                    levelNumber = levelNumber,
                    isDaily = isDaily,
                    isWin = false,
                    attemptsUsed = attemptsUsed,
                    maxAttempts = maxAttempts,
                    elapsedSeconds = elapsedSeconds,
                    scoreEarned = 0
                )
            )
            activeSessionDao.clear()

            MatchResultSummary(
                isWin = false,
                isTimeout = isTimeout,
                isDaily = isDaily,
                levelNumber = levelNumber,
                secretCode = secretCode,
                attemptsUsed = attemptsUsed,
                maxAttempts = maxAttempts,
                elapsedSeconds = elapsedSeconds,
                starsEarned = 0,
                coinsEarned = 0,
                scoreEarned = 0,
                isNewRecord = false
            )
        }
    }

    suspend fun consumeHint(hintType: HintType): Boolean {
        return writeMutex.withLock {
            val progress = progressDao.getProgress() ?: PlayerProgressEntity()
            val updated = when (hintType) {
                HintType.REVEAL_DIGIT -> when {
                    progress.revealHintTokens > 0 ->
                        progress.copy(revealHintTokens = progress.revealHintTokens - 1)
                    progress.coins >= hintType.coinCost ->
                        progress.copy(coins = progress.coins - hintType.coinCost)
                    else -> return@withLock false
                }
                HintType.ELIMINATE_TWO -> when {
                    progress.eliminateHintTokens > 0 ->
                        progress.copy(eliminateHintTokens = progress.eliminateHintTokens - 1)
                    progress.coins >= hintType.coinCost ->
                        progress.copy(coins = progress.coins - hintType.coinCost)
                    else -> return@withLock false
                }
                HintType.EXTRA_ATTEMPT -> when {
                    progress.extraAttemptTokens > 0 ->
                        progress.copy(extraAttemptTokens = progress.extraAttemptTokens - 1)
                    progress.coins >= hintType.coinCost ->
                        progress.copy(coins = progress.coins - hintType.coinCost)
                    else -> return@withLock false
                }
            }
            progressDao.upsertProgress(updated)
            true
        }
    }

    suspend fun buyHintWithCoins(hintType: HintType, quantity: Int, coinPrice: Int): Boolean {
        return writeMutex.withLock {
            val progress = progressDao.getProgress() ?: PlayerProgressEntity()
            if (progress.coins < coinPrice) return@withLock false
            val updated = when (hintType) {
                HintType.REVEAL_DIGIT -> progress.copy(
                    coins = progress.coins - coinPrice,
                    revealHintTokens = progress.revealHintTokens + quantity
                )
                HintType.ELIMINATE_TWO -> progress.copy(
                    coins = progress.coins - coinPrice,
                    eliminateHintTokens = progress.eliminateHintTokens + quantity
                )
                HintType.EXTRA_ATTEMPT -> progress.copy(
                    coins = progress.coins - coinPrice,
                    extraAttemptTokens = progress.extraAttemptTokens + quantity
                )
            }
            progressDao.upsertProgress(updated)
            true
        }
    }

    suspend fun buyComboHintBundle(coinPrice: Int): Boolean {
        return writeMutex.withLock {
            val progress = progressDao.getProgress() ?: PlayerProgressEntity()
            if (progress.coins < coinPrice) return@withLock false
            progressDao.upsertProgress(
                progress.copy(
                    coins = progress.coins - coinPrice,
                    revealHintTokens = progress.revealHintTokens + 2,
                    eliminateHintTokens = progress.eliminateHintTokens + 2,
                    extraAttemptTokens = progress.extraAttemptTokens + 2
                )
            )
            true
        }
    }

    suspend fun claimDailyGift(dateKey: String, giftCoins: Int = 30): Boolean {
        return writeMutex.withLock {
            val progress = progressDao.getProgress() ?: PlayerProgressEntity()
            if (progress.lastDailyGiftDate == dateKey) return@withLock false
            progressDao.upsertProgress(
                progress.copy(
                    coins = progress.coins + giftCoins,
                    lastDailyGiftDate = dateKey
                )
            )
            true
        }
    }

    suspend fun addCoins(amount: Int) {
        writeMutex.withLock {
            val progress = progressDao.getProgress() ?: PlayerProgressEntity()
            progressDao.upsertProgress(progress.copy(coins = progress.coins + amount))
        }
    }

    suspend fun resetAllProgress() {
        writeMutex.withLock {
            activeSessionDao.clear()
            levelDao.clear()
            dailyDao.clear()
            historyDao.clear()
            progressDao.clear()
            progressDao.upsertProgress(PlayerProgressEntity())
        }
    }
}
