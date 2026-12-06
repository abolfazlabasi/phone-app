package com.example.ui.screens.game

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.data.local.SettingsDataStore
import com.example.data.local.entity.ActiveSessionEntity
import com.example.data.local.entity.PlayerProgressEntity
import com.example.data.repository.GameRepository
import com.example.domain.engine.CodeBreakerEngine
import com.example.domain.engine.LevelCatalog
import com.example.domain.model.DigitMatchStatus
import com.example.domain.model.GuessEvaluation
import com.example.domain.model.HintType
import com.example.domain.model.LevelConfig
import com.example.domain.model.MatchResultSummary
import com.example.platform.audio.HapticManager
import com.example.platform.audio.SoundEffectManager
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch

data class GuessHistoryItem(
    val evaluation: GuessEvaluation,
    val digitStatuses: List<DigitMatchStatus>
)

data class GameUiState(
    val isLoading: Boolean = true,
    val isDaily: Boolean = false,
    val levelConfig: LevelConfig = LevelCatalog.getLevel(1),
    val dateKey: String = "",
    val secretCode: String = "",
    val maxAttempts: Int = 10,
    val guesses: List<GuessHistoryItem> = emptyList(),
    val currentInput: String = "",
    val revealedPositions: Map<Int, Char> = emptyMap(),
    val eliminatedDigits: Set<Char> = emptySet(),
    val userMarkedDigits: Set<Char> = emptySet(),
    val elapsedSeconds: Int = 0,
    val progress: PlayerProgressEntity = PlayerProgressEntity(),
    val usePersianDigits: Boolean = true,
    val isFinished: Boolean = false
) {
    val attemptsUsed: Int get() = guesses.size
    val attemptsRemaining: Int get() = (maxAttempts - guesses.size).coerceAtLeast(0)
    val timeRemainingSeconds: Int?
        get() = levelConfig.timeLimitSeconds?.let { (it - elapsedSeconds).coerceAtLeast(0) }

    val discoveredExactPositions: Map<Int, Char>
        get() = buildMap {
            putAll(revealedPositions)
            for (item in guesses) {
                item.digitStatuses.forEachIndexed { idx, status ->
                    if (status == DigitMatchStatus.EXACT) {
                        put(idx, item.evaluation.guess[idx])
                    }
                }
            }
        }

    val keypadExactDigits: Set<Char>
        get() = discoveredExactPositions.values.toSet()

    val keypadYellowDigits: Set<Char>
        get() = buildSet {
            for (item in guesses) {
                item.digitStatuses.forEachIndexed { idx, status ->
                    if (status == DigitMatchStatus.MISPLACED) {
                        val ch = item.evaluation.guess[idx]
                        if (ch !in keypadExactDigits) add(ch)
                    }
                }
            }
        }

    val keypadWrongDigits: Set<Char>
        get() = buildSet {
            for (item in guesses) {
                item.digitStatuses.forEachIndexed { idx, status ->
                    if (status == DigitMatchStatus.WRONG) {
                        add(item.evaluation.guess[idx])
                    }
                }
            }
        }
}

sealed class GameEvent {
    data class Finished(val summary: MatchResultSummary) : GameEvent()
    data class ShowMessage(val message: String, val suggestShop: Boolean = false) : GameEvent()
}

class GameViewModel(
    private val repository: GameRepository,
    private val settingsDataStore: SettingsDataStore,
    private val soundManager: SoundEffectManager,
    private val hapticManager: HapticManager,
    private val initialLevelNumber: Int,
    private val initialIsDaily: Boolean,
    private val forceNew: Boolean
) : ViewModel() {

    private val _uiState = MutableStateFlow(GameUiState())
    val uiState: StateFlow<GameUiState> = _uiState.asStateFlow()

    private val _events = MutableSharedFlow<GameEvent>(extraBufferCapacity = 8)
    val events: SharedFlow<GameEvent> = _events.asSharedFlow()

    private var timerJob: Job? = null
    private var isPausedForDialog = false

    init {
        observeSettingsAndProgress()
        loadSession(forceRestart = forceNew)
    }

    private fun observeSettingsAndProgress() {
        viewModelScope.launch {
            repository.observePlayerProgress().collectLatest { progress ->
                _uiState.update { it.copy(progress = progress) }
            }
        }
        viewModelScope.launch {
            settingsDataStore.settingsFlow.collectLatest { settings ->
                _uiState.update { it.copy(usePersianDigits = settings.persianDigitsEnabled) }
            }
        }
    }

    private fun loadSession(forceRestart: Boolean) {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, isFinished = false) }
            val dateKey = CodeBreakerEngine.getCurrentDateKey()
            val session = if (initialIsDaily) {
                repository.getOrCreateDailySession(dateKey)
            } else {
                repository.getOrCreateLevelSession(initialLevelNumber, forceNew = forceRestart)
            }
            val config = if (session.isDaily) {
                LevelCatalog.getDailyChallengeConfig()
            } else {
                LevelCatalog.getLevel(session.levelNumber)
            }

            val parsedGuesses = session.guessesSerialized
                .split(",")
                .filter { it.length == CodeBreakerEngine.CODE_LENGTH }
                .map { guess ->
                    GuessHistoryItem(
                        evaluation = CodeBreakerEngine.evaluateGuess(session.secretCode, guess),
                        digitStatuses = CodeBreakerEngine.evaluateDigitStatuses(session.secretCode, guess)
                    )
                }

            val revealedMap = session.revealedPositionsSerialized
                .split(",")
                .mapNotNull { it.toIntOrNull() }
                .filter { it in 0 until CodeBreakerEngine.CODE_LENGTH }
                .associateWith { pos -> session.secretCode[pos] }

            val eliminatedSet = session.eliminatedDigitsSerialized.toSet()
            val markedSet = session.userNotesSerialized.toSet()

            _uiState.update {
                it.copy(
                    isLoading = false,
                    isDaily = session.isDaily,
                    levelConfig = config,
                    dateKey = session.dateKey,
                    secretCode = session.secretCode,
                    maxAttempts = session.maxAttempts,
                    guesses = parsedGuesses,
                    currentInput = "",
                    revealedPositions = revealedMap,
                    eliminatedDigits = eliminatedSet,
                    userMarkedDigits = markedSet,
                    elapsedSeconds = session.elapsedSeconds,
                    isFinished = false
                )
            }
            startTimer()
        }
    }

    private fun startTimer() {
        timerJob?.cancel()
        timerJob = viewModelScope.launch {
            while (isActive) {
                delay(1000L)
                val state = _uiState.value
                if (state.isLoading || state.isFinished || isPausedForDialog) continue

                val nextSeconds = state.elapsedSeconds + 1
                _uiState.update { it.copy(elapsedSeconds = nextSeconds) }

                val limit = state.levelConfig.timeLimitSeconds
                if (limit != null && nextSeconds >= limit) {
                    handleTimeout()
                    break
                } else if (nextSeconds % 5 == 0) {
                    persistCurrentSession()
                }
            }
        }
    }

    fun setPaused(paused: Boolean) {
        isPausedForDialog = paused
        if (paused) {
            persistCurrentSessionAsync()
        }
    }

    fun onDigitPressed(digit: Char) {
        val state = _uiState.value
        if (state.isLoading || state.isFinished) return
        if (digit in state.eliminatedDigits) return
        if (state.currentInput.contains(digit) || state.currentInput.length >= CodeBreakerEngine.CODE_LENGTH) {
            soundManager.playError()
            return
        }
        soundManager.playDigitTap()
        hapticManager.vibrateTap()
        _uiState.update { it.copy(currentInput = it.currentInput + digit) }
    }

    fun onDigitLongPressed(digit: Char) {
        val state = _uiState.value
        if (state.isLoading || state.isFinished || digit in state.eliminatedDigits) return
        hapticManager.vibrateTap()
        val updated = if (digit in state.userMarkedDigits) {
            state.userMarkedDigits - digit
        } else {
            state.userMarkedDigits + digit
        }
        _uiState.update { it.copy(userMarkedDigits = updated) }
        persistCurrentSessionAsync()
    }

    fun onBackspacePressed() {
        val state = _uiState.value
        if (state.currentInput.isEmpty() || state.isFinished) return
        soundManager.playDeleteTap()
        hapticManager.vibrateTap()
        _uiState.update { it.copy(currentInput = it.currentInput.dropLast(1)) }
    }

    fun onSubmitGuess() {
        val state = _uiState.value
        if (state.isLoading || state.isFinished) return
        if (!CodeBreakerEngine.isValidGuess(state.currentInput)) {
            soundManager.playError()
            hapticManager.vibrateError()
            _events.tryEmit(GameEvent.ShowMessage("لطفاً ۴ رقم متفاوت انتخاب کنید"))
            return
        }

        val evaluation = CodeBreakerEngine.evaluateGuess(state.secretCode, state.currentInput)
        val digitStatuses = CodeBreakerEngine.evaluateDigitStatuses(state.secretCode, state.currentInput)
        val historyItem = GuessHistoryItem(evaluation = evaluation, digitStatuses = digitStatuses)
        val updatedGuesses = state.guesses + historyItem
        val isWin = evaluation.exactMatches == CodeBreakerEngine.CODE_LENGTH
        val isOutOfAttempts = !isWin && updatedGuesses.size >= state.maxAttempts

        _uiState.update {
            it.copy(
                guesses = updatedGuesses,
                currentInput = "",
                isFinished = isWin || isOutOfAttempts
            )
        }

        viewModelScope.launch {
            when {
                isWin -> {
                    timerJob?.cancel()
                    soundManager.playVictory()
                    hapticManager.vibrateVictory()
                    val summary = repository.recordVictory(
                        isDaily = state.isDaily,
                        levelNumber = state.levelConfig.levelNumber,
                        dateKey = state.dateKey,
                        secretCode = state.secretCode,
                        attemptsUsed = updatedGuesses.size,
                        maxAttempts = state.maxAttempts,
                        elapsedSeconds = state.elapsedSeconds
                    )
                    _events.emit(GameEvent.Finished(summary))
                }
                isOutOfAttempts -> {
                    timerJob?.cancel()
                    soundManager.playDefeat()
                    hapticManager.vibrateError()
                    val summary = repository.recordDefeat(
                        isDaily = state.isDaily,
                        levelNumber = state.levelConfig.levelNumber,
                        dateKey = state.dateKey,
                        secretCode = state.secretCode,
                        attemptsUsed = updatedGuesses.size,
                        maxAttempts = state.maxAttempts,
                        elapsedSeconds = state.elapsedSeconds,
                        isTimeout = false
                    )
                    _events.emit(GameEvent.Finished(summary))
                }
                else -> {
                    soundManager.playSubmitGuess()
                    hapticManager.vibrateSuccess()
                    persistCurrentSession()
                }
            }
        }
    }

    fun useHint(hintType: HintType) {
        val state = _uiState.value
        if (state.isLoading || state.isFinished) return

        when (hintType) {
            HintType.REVEAL_DIGIT -> {
                if (state.revealedPositions.size >= CodeBreakerEngine.CODE_LENGTH) {
                    _events.tryEmit(GameEvent.ShowMessage("تمام ارقام رمز قبلاً آشکار شده‌اند!"))
                    return
                }
            }
            HintType.ELIMINATE_TWO -> {
                val remainingWrong = ('0'..'9').count {
                    it !in state.secretCode && it !in state.eliminatedDigits
                }
                if (remainingWrong == 0) {
                    _events.tryEmit(GameEvent.ShowMessage("رقم نادرست دیگری برای حذف باقی نمانده است!"))
                    return
                }
            }
            HintType.EXTRA_ATTEMPT -> Unit
        }

        viewModelScope.launch {
            val consumed = repository.consumeHint(hintType)
            if (!consumed) {
                soundManager.playError()
                hapticManager.vibrateError()
                _events.emit(
                    GameEvent.ShowMessage(
                        message = "سکه کافی برای این راهنما ندارید!",
                        suggestShop = true
                    )
                )
                return@launch
            }

            soundManager.playHintUsed()
            hapticManager.vibrateSuccess()

            when (hintType) {
                HintType.REVEAL_DIGIT -> {
                    val revealed = CodeBreakerEngine.pickDigitToReveal(
                        secret = state.secretCode,
                        alreadyRevealedPositions = state.revealedPositions.keys
                    )
                    if (revealed != null) {
                        _uiState.update {
                            it.copy(revealedPositions = it.revealedPositions + revealed)
                        }
                        _events.emit(
                            GameEvent.ShowMessage("رقم جایگاه ${revealed.first + 1} آشکار شد!")
                        )
                    }
                }
                HintType.ELIMINATE_TWO -> {
                    val newlyEliminated = CodeBreakerEngine.pickDigitsToEliminate(
                        secret = state.secretCode,
                        alreadyEliminated = state.eliminatedDigits,
                        count = 2
                    )
                    _uiState.update { current ->
                        val cleanedInput = current.currentInput.filter { it !in newlyEliminated }
                        current.copy(
                            eliminatedDigits = current.eliminatedDigits + newlyEliminated,
                            currentInput = cleanedInput
                        )
                    }
                    _events.emit(GameEvent.ShowMessage("۲ عدد نادرست از صفحه‌کلید حذف شد!"))
                }
                HintType.EXTRA_ATTEMPT -> {
                    _uiState.update { it.copy(maxAttempts = it.maxAttempts + 1) }
                    _events.emit(GameEvent.ShowMessage("۱ فرصت جدید به بازی اضافه شد!"))
                }
            }
            persistCurrentSession()
        }
    }

    fun restartRound() {
        viewModelScope.launch {
            if (initialIsDaily) {
                repository.clearActiveSession()
            }
            loadSession(forceRestart = true)
        }
    }

    private suspend fun handleTimeout() {
        val state = _uiState.value
        if (state.isFinished) return
        _uiState.update { it.copy(isFinished = true) }
        soundManager.playDefeat()
        hapticManager.vibrateError()
        val summary = repository.recordDefeat(
            isDaily = state.isDaily,
            levelNumber = state.levelConfig.levelNumber,
            dateKey = state.dateKey,
            secretCode = state.secretCode,
            attemptsUsed = state.guesses.size,
            maxAttempts = state.maxAttempts,
            elapsedSeconds = state.elapsedSeconds,
            isTimeout = true
        )
        _events.emit(GameEvent.Finished(summary))
    }

    private fun persistCurrentSessionAsync() {
        viewModelScope.launch {
            persistCurrentSession()
        }
    }

    private suspend fun persistCurrentSession() {
        val state = _uiState.value
        if (state.isLoading || state.isFinished || state.secretCode.isEmpty()) return
        repository.saveActiveSession(
            ActiveSessionEntity(
                sessionId = 1,
                isDaily = state.isDaily,
                levelNumber = state.levelConfig.levelNumber,
                dateKey = state.dateKey,
                secretCode = state.secretCode,
                maxAttempts = state.maxAttempts,
                guessesSerialized = state.guesses.joinToString(",") { it.evaluation.guess },
                revealedPositionsSerialized = state.revealedPositions.keys.joinToString(","),
                eliminatedDigitsSerialized = state.eliminatedDigits.joinToString(""),
                userNotesSerialized = state.userMarkedDigits.joinToString(""),
                elapsedSeconds = state.elapsedSeconds
            )
        )
    }

    override fun onCleared() {
        timerJob?.cancel()
        super.onCleared()
    }

    class Factory(
        private val repository: GameRepository,
        private val settingsDataStore: SettingsDataStore,
        private val soundManager: SoundEffectManager,
        private val hapticManager: HapticManager,
        private val levelNumber: Int,
        private val isDaily: Boolean,
        private val forceNew: Boolean
    ) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            return GameViewModel(
                repository = repository,
                settingsDataStore = settingsDataStore,
                soundManager = soundManager,
                hapticManager = hapticManager,
                initialLevelNumber = levelNumber,
                initialIsDaily = isDaily,
                forceNew = forceNew
            ) as T
        }
    }
}
