package com.example.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "player_progress")
data class PlayerProgressEntity(
    @PrimaryKey val id: Int = 1,
    val coins: Int = 120,
    val revealHintTokens: Int = 1,
    val eliminateHintTokens: Int = 1,
    val extraAttemptTokens: Int = 0,
    val highestUnlockedLevel: Int = 1,
    val lastPlayedLevel: Int = 1,
    val totalWins: Int = 0,
    val totalLosses: Int = 0,
    val currentStreak: Int = 0,
    val bestStreak: Int = 0,
    val bestScore: Int = 0,
    val dailyWins: Int = 0,
    val lastDailyGiftDate: String = ""
)

@Entity(tableName = "level_status")
data class LevelStatusEntity(
    @PrimaryKey val levelNumber: Int,
    val isCompleted: Boolean = false,
    val stars: Int = 0,
    val bestAttempts: Int = 0,
    val bestTimeSeconds: Int = 0,
    val lastSecretCode: String = ""
)

@Entity(tableName = "daily_challenge")
data class DailyChallengeEntity(
    @PrimaryKey val dateKey: String,
    val secretCode: String,
    val isCompleted: Boolean = false,
    val isFailed: Boolean = false,
    val attemptsUsed: Int = 0,
    val elapsedSeconds: Int = 0
)

@Entity(tableName = "active_session")
data class ActiveSessionEntity(
    @PrimaryKey val sessionId: Int = 1,
    val isDaily: Boolean,
    val levelNumber: Int,
    val dateKey: String,
    val secretCode: String,
    val maxAttempts: Int,
    val guessesSerialized: String = "",
    val revealedPositionsSerialized: String = "",
    val eliminatedDigitsSerialized: String = "",
    val userNotesSerialized: String = "",
    val elapsedSeconds: Int = 0
)

@Entity(tableName = "match_history")
data class MatchHistoryEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val levelNumber: Int,
    val isDaily: Boolean,
    val isWin: Boolean,
    val attemptsUsed: Int,
    val maxAttempts: Int,
    val elapsedSeconds: Int,
    val scoreEarned: Int,
    val timestampMillis: Long = System.currentTimeMillis()
)
