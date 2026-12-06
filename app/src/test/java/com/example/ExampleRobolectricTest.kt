package com.example

import android.content.Context
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import com.example.data.local.AppDatabase
import com.example.data.repository.GameRepository
import com.example.domain.model.HintType
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class ExampleRobolectricTest {

    private lateinit var db: AppDatabase
    private lateinit var repository: GameRepository

    @Before
    fun setup() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        db = Room.inMemoryDatabaseBuilder(context, AppDatabase::class.java)
            .allowMainThreadQueries()
            .build()
        repository = GameRepository(db)
    }

    @After
    fun tearDown() {
        db.close()
    }

    @Test
    fun appName_isLocalizedInPersian() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        assertEquals("رمزگشا", context.getString(R.string.app_name))
    }

    @Test
    fun repository_unlocksNextLevelAndPreventsDuplicateSecretOnRetry() = runTest {
        repository.ensureInitialized()
        val firstSession = repository.getOrCreateLevelSession(1)
        val winSummary = repository.recordVictory(
            isDaily = false,
            levelNumber = 1,
            dateKey = "",
            secretCode = firstSession.secretCode,
            attemptsUsed = 3,
            maxAttempts = 10,
            elapsedSeconds = 25
        )
        assertTrue(winSummary.isWin)
        assertTrue(winSummary.coinsEarned > 0)

        val progress = repository.observePlayerProgress().first()
        assertEquals(2, progress.highestUnlockedLevel)
        assertEquals(1, progress.totalWins)

        val retryLevel1 = repository.getOrCreateLevelSession(1, forceNew = true)
        assertNotEquals(firstSession.secretCode, retryLevel1.secretCode)
    }

    @Test
    fun repository_consumesHintTokensBeforeCoins() = runTest {
        repository.ensureInitialized()
        val before = repository.observePlayerProgress().first()
        val consumed = repository.consumeHint(HintType.REVEAL_DIGIT)
        assertTrue(consumed)
        val after = repository.observePlayerProgress().first()
        assertEquals(before.revealHintTokens - 1, after.revealHintTokens)
        assertEquals(before.coins, after.coins)
    }
}
