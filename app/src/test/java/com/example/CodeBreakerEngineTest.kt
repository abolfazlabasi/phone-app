package com.example

import com.example.domain.engine.CodeBreakerEngine
import com.example.domain.engine.LevelCatalog
import com.example.domain.engine.PersianNumberFormatter
import com.example.domain.model.DifficultyTier
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class CodeBreakerEngineTest {

    @Test
    fun levelCatalog_has100ProgressivelyHarderLevels() {
        val levels = LevelCatalog.allLevels
        assertEquals(100, levels.size)
        assertEquals(DifficultyTier.EASY, levels.first().tier)
        assertEquals(DifficultyTier.PRO, levels.last().tier)
        assertTrue(levels.first().maxAttempts > levels.last().maxAttempts)
        assertTrue(levels[50].timeLimitSeconds != null)
        assertTrue(levels[10].timeLimitSeconds == null)
    }

    @Test
    fun generateSecretCode_alwaysUniqueDigitsAndExcludesPrevious() {
        val excluded = mutableSetOf<String>()
        repeat(50) {
            val code = CodeBreakerEngine.generateSecretCode(excludeCodes = excluded)
            assertTrue(CodeBreakerEngine.isValidGuess(code))
            assertFalse(code in excluded)
            excluded.add(code)
        }
    }

    @Test
    fun dailySecretCode_isDeterministicPerDate() {
        val codeA1 = CodeBreakerEngine.generateDailySecretCode("2026-12-06")
        val codeA2 = CodeBreakerEngine.generateDailySecretCode("2026-12-06")
        val codeB = CodeBreakerEngine.generateDailySecretCode("2026-12-07")
        assertEquals(codeA1, codeA2)
        assertNotEquals(codeA1, codeB)
        assertTrue(CodeBreakerEngine.isValidGuess(codeA1))
    }

    @Test
    fun evaluateGuess_computesExactAndMisplacedAccurately() {
        val eval1 = CodeBreakerEngine.evaluateGuess(secret = "4279", guess = "4715")
        assertEquals(1, eval1.exactMatches)
        assertEquals(1, eval1.misplacedMatches)

        val evalWin = CodeBreakerEngine.evaluateGuess(secret = "4279", guess = "4279")
        assertEquals(4, evalWin.exactMatches)
        assertEquals(0, evalWin.misplacedMatches)

        val statuses = CodeBreakerEngine.evaluateDigitStatuses(secret = "4279", guess = "4715")
        assertEquals(
            listOf(
                com.example.domain.model.DigitMatchStatus.EXACT,
                com.example.domain.model.DigitMatchStatus.MISPLACED,
                com.example.domain.model.DigitMatchStatus.WRONG,
                com.example.domain.model.DigitMatchStatus.WRONG
            ),
            statuses
        )
    }

    @Test
    fun persianFormatter_formatsDigitsAndDuration() {
        assertEquals("۰۲:۰۵", PersianNumberFormatter.formatDuration(125, usePersianDigits = true))
        assertEquals("02:05", PersianNumberFormatter.formatDuration(125, usePersianDigits = false))
    }
}
