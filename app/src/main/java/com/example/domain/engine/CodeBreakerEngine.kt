package com.example.domain.engine

import com.example.domain.model.GuessEvaluation
import java.util.Calendar
import java.util.Locale
import kotlin.math.ceil
import kotlin.math.max
import kotlin.random.Random

object CodeBreakerEngine {

    const val CODE_LENGTH = 4
    private val digitsPool = listOf('0', '1', '2', '3', '4', '5', '6', '7', '8', '9')

    fun generateSecretCode(
        excludeCodes: Set<String> = emptySet(),
        random: Random = Random.Default
    ): String {
        repeat(250) {
            val candidate = digitsPool.shuffled(random).take(CODE_LENGTH).joinToString("")
            if (candidate !in excludeCodes) {
                return candidate
            }
        }
        // Fallback deterministic scan across all 5040 valid permutations
        for (a in digitsPool) {
            for (b in digitsPool) {
                if (b == a) continue
                for (c in digitsPool) {
                    if (c == a || c == b) continue
                    for (d in digitsPool) {
                        if (d == a || d == b || d == c) continue
                        val code = "$a$b$c$d"
                        if (code !in excludeCodes) return code
                    }
                }
            }
        }
        return digitsPool.shuffled(random).take(CODE_LENGTH).joinToString("")
    }

    fun generateDailySecretCode(dateKey: String): String {
        var seed = 0x9E3779B97F4A7C15UL.toLong()
        for (ch in dateKey) {
            seed = seed * 31L + ch.code.toLong() + 0x517CC1B727220A95L
        }
        val seededRandom = Random(seed)
        return generateSecretCode(random = seededRandom)
    }

    fun getCurrentDateKey(calendar: Calendar = Calendar.getInstance()): String {
        val year = calendar.get(Calendar.YEAR)
        val month = calendar.get(Calendar.MONTH) + 1
        val day = calendar.get(Calendar.DAY_OF_MONTH)
        return String.format(Locale.US, "%04d-%02d-%02d", year, month, day)
    }

    fun isValidGuess(guess: String): Boolean {
        if (guess.length != CODE_LENGTH) return false
        if (!guess.all { it in '0'..'9' }) return false
        return guess.toSet().size == CODE_LENGTH
    }

    fun evaluateGuess(secret: String, guess: String): GuessEvaluation {
        require(secret.length == CODE_LENGTH && guess.length == CODE_LENGTH) {
            "Secret and guess must be $CODE_LENGTH digits"
        }
        var exact = 0
        var misplaced = 0
        for (i in 0 until CODE_LENGTH) {
            val gChar = guess[i]
            if (secret[i] == gChar) {
                exact++
            } else if (secret.contains(gChar)) {
                misplaced++
            }
        }
        return GuessEvaluation(
            guess = guess,
            exactMatches = exact,
            misplacedMatches = misplaced
        )
    }

    fun evaluateDigitStatuses(
        secret: String,
        guess: String
    ): List<com.example.domain.model.DigitMatchStatus> {
        require(secret.length == CODE_LENGTH && guess.length == CODE_LENGTH) {
            "Secret and guess must be $CODE_LENGTH digits"
        }
        return guess.mapIndexed { index, ch ->
            when {
                secret[index] == ch -> com.example.domain.model.DigitMatchStatus.EXACT
                secret.contains(ch) -> com.example.domain.model.DigitMatchStatus.MISPLACED
                else -> com.example.domain.model.DigitMatchStatus.WRONG
            }
        }
    }

    fun getPlayerRankTitleFa(completedLevels: Int): String = when {
        completedLevels >= 85 -> "استاد اعظم رمزگشایی"
        completedLevels >= 55 -> "تحلیل‌گر نخبگان"
        completedLevels >= 25 -> "رمزگشای حرفه‌ای"
        completedLevels >= 10 -> "شکارچی کد"
        else -> "کارآموز رمزگشایی"
    }

    fun calculateStars(attemptsUsed: Int, maxAttempts: Int): Int {
        val threeStarLimit = max(2, ceil(maxAttempts * 0.45).toInt())
        val twoStarLimit = max(threeStarLimit + 1, maxAttempts - 2)
        return when {
            attemptsUsed <= threeStarLimit -> 3
            attemptsUsed <= twoStarLimit -> 2
            else -> 1
        }
    }

    fun calculateCoinsEarned(
        baseReward: Int,
        attemptsUsed: Int,
        maxAttempts: Int,
        isFirstTimeClear: Boolean
    ): Int {
        val remainingAttempts = max(0, maxAttempts - attemptsUsed)
        val efficiencyBonus = remainingAttempts * 5
        val firstClearBonus = if (isFirstTimeClear) 15 else 0
        val replayScale = if (isFirstTimeClear) 1.0 else 0.4
        return max(10, (baseReward * replayScale).toInt() + efficiencyBonus + firstClearBonus)
    }

    fun calculateScore(
        levelNumber: Int,
        attemptsUsed: Int,
        maxAttempts: Int,
        elapsedSeconds: Int,
        isDaily: Boolean
    ): Int {
        val difficultyMultiplier = if (isDaily) 15 else 10 + (levelNumber / 5)
        val remainingBonus = max(1, (maxAttempts - attemptsUsed) + 1) * 120
        val speedBonus = max(0, 300 - elapsedSeconds) * 2
        return (difficultyMultiplier * 35) + remainingBonus + speedBonus
    }

    fun pickDigitToReveal(
        secret: String,
        alreadyRevealedPositions: Set<Int>,
        random: Random = Random.Default
    ): Pair<Int, Char>? {
        val available = (0 until CODE_LENGTH).filter { it !in alreadyRevealedPositions }
        if (available.isEmpty()) return null
        val chosenIndex = available.random(random)
        return chosenIndex to secret[chosenIndex]
    }

    fun pickDigitsToEliminate(
        secret: String,
        alreadyEliminated: Set<Char>,
        count: Int = 2,
        random: Random = Random.Default
    ): Set<Char> {
        val candidates = digitsPool
            .filter { it !in secret && it !in alreadyEliminated }
            .shuffled(random)
            .take(count)
        return candidates.toSet()
    }
}
