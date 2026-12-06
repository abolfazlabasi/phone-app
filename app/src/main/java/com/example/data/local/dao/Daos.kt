package com.example.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.example.data.local.entity.ActiveSessionEntity
import com.example.data.local.entity.DailyChallengeEntity
import com.example.data.local.entity.LevelStatusEntity
import com.example.data.local.entity.MatchHistoryEntity
import com.example.data.local.entity.PlayerProgressEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface PlayerProgressDao {
    @Query("SELECT * FROM player_progress WHERE id = 1")
    fun observeProgress(): Flow<PlayerProgressEntity?>

    @Query("SELECT * FROM player_progress WHERE id = 1")
    suspend fun getProgress(): PlayerProgressEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertProgress(progress: PlayerProgressEntity)

    @Query("DELETE FROM player_progress")
    suspend fun clear()
}

@Dao
interface LevelStatusDao {
    @Query("SELECT * FROM level_status ORDER BY levelNumber ASC")
    fun observeAllLevels(): Flow<List<LevelStatusEntity>>

    @Query("SELECT * FROM level_status WHERE levelNumber = :levelNumber")
    suspend fun getLevelStatus(levelNumber: Int): LevelStatusEntity?

    @Query("SELECT lastSecretCode FROM level_status WHERE lastSecretCode != ''")
    suspend fun getAllRecentSecretCodes(): List<String>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertLevelStatus(status: LevelStatusEntity)

    @Query("DELETE FROM level_status")
    suspend fun clear()
}

@Dao
interface DailyChallengeDao {
    @Query("SELECT * FROM daily_challenge WHERE dateKey = :dateKey")
    fun observeDailyChallenge(dateKey: String): Flow<DailyChallengeEntity?>

    @Query("SELECT * FROM daily_challenge WHERE dateKey = :dateKey")
    suspend fun getDailyChallenge(dateKey: String): DailyChallengeEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertDailyChallenge(challenge: DailyChallengeEntity)

    @Query("DELETE FROM daily_challenge")
    suspend fun clear()
}

@Dao
interface ActiveSessionDao {
    @Query("SELECT * FROM active_session WHERE sessionId = 1")
    fun observeActiveSession(): Flow<ActiveSessionEntity?>

    @Query("SELECT * FROM active_session WHERE sessionId = 1")
    suspend fun getActiveSession(): ActiveSessionEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertActiveSession(session: ActiveSessionEntity)

    @Query("DELETE FROM active_session")
    suspend fun clear()
}

@Dao
interface MatchHistoryDao {
    @Query("SELECT * FROM match_history ORDER BY timestampMillis DESC LIMIT 30")
    fun observeRecentHistory(): Flow<List<MatchHistoryEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertHistory(entry: MatchHistoryEntity)

    @Query("DELETE FROM match_history")
    suspend fun clear()
}
