package com.example.ui.screens.game

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.slideInVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.AddCircleOutline
import androidx.compose.material.icons.rounded.AutoFixHigh
import androidx.compose.material.icons.rounded.Block
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Timer
import androidx.compose.material.icons.rounded.Visibility
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarDuration
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.SnackbarResult
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.R
import com.example.domain.engine.PersianNumberFormatter
import com.example.domain.model.HintType
import com.example.domain.model.MatchResultSummary
import com.example.ui.components.AmbientVaultBackground
import com.example.ui.components.CodeSlotsRow
import com.example.ui.components.CoinBadge
import com.example.ui.components.ColorLegendStrip
import com.example.ui.components.EmptyTipState
import com.example.ui.components.GuessHistoryRow
import com.example.ui.components.NumericKeypad
import com.example.ui.components.VaultPinIndicatorRow
import com.example.ui.theme.AmberWarning
import com.example.ui.theme.CrimsonError
import com.example.ui.theme.CyanGlow
import com.example.ui.theme.EmeraldSuccess
import com.example.ui.theme.GoldCoin
import com.example.ui.theme.NavyCardBorder
import com.example.ui.theme.NavySurface
import com.example.ui.theme.NavySurfaceElevated
import com.example.ui.theme.PurpleGlow
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary

@Composable
fun GameScreen(
    viewModel: GameViewModel,
    onMatchFinished: (MatchResultSummary) -> Unit,
    onOpenShop: () -> Unit,
    onBack: () -> Unit
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }
    val listState = rememberLazyListState()
    var showRestartDialog by remember { mutableStateOf(false) }

    val lifecycleOwner = LocalLifecycleOwner.current
    DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
            when (event) {
                Lifecycle.Event.ON_PAUSE -> viewModel.setPaused(true)
                Lifecycle.Event.ON_RESUME -> viewModel.setPaused(false)
                else -> Unit
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose {
            viewModel.setPaused(true)
            lifecycleOwner.lifecycle.removeObserver(observer)
        }
    }

    LaunchedEffect(Unit) {
        viewModel.events.collect { event ->
            when (event) {
                is GameEvent.Finished -> onMatchFinished(event.summary)
                is GameEvent.ShowMessage -> {
                    val result = snackbarHostState.showSnackbar(
                        message = event.message,
                        actionLabel = if (event.suggestShop) "فروشگاه" else null,
                        duration = SnackbarDuration.Short
                    )
                    if (result == SnackbarResult.ActionPerformed && event.suggestShop) {
                        onOpenShop()
                    }
                }
            }
        }
    }

    LaunchedEffect(uiState.guesses.size) {
        if (uiState.guesses.isNotEmpty()) {
            listState.animateScrollToItem(uiState.guesses.lastIndex)
        }
    }

    val usePersian = uiState.usePersianDigits

    AmbientVaultBackground {
        Scaffold(
            containerColor = Color.Transparent,
            snackbarHost = { SnackbarHost(hostState = snackbarHostState) }
        ) { innerPadding ->
            if (uiState.isLoading) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(innerPadding),
                    contentAlignment = Alignment.Center
                ) {
                    CircularProgressIndicator(color = CyanGlow)
                }
            } else {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .statusBarsPadding()
                        .navigationBarsPadding()
                        .padding(horizontal = 16.dp, vertical = 8.dp)
                ) {
                    // Top Bar
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Surface(
                                shape = CircleShape,
                                color = NavySurfaceElevated,
                                border = BorderStroke(1.dp, NavyCardBorder)
                            ) {
                                IconButton(
                                    onClick = onBack,
                                    modifier = Modifier
                                        .size(48.dp)
                                        .testTag("game_back_button")
                                ) {
                                    Icon(
                                        imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                                        contentDescription = stringResource(R.string.nav_back),
                                        tint = TextPrimary
                                    )
                                }
                            }
                            Spacer(modifier = Modifier.width(10.dp))
                            Column {
                                Text(
                                    text = if (uiState.isDaily) {
                                        stringResource(R.string.game_daily_title)
                                    } else {
                                        "مرحله ${
                                            PersianNumberFormatter.formatNumber(
                                                uiState.levelConfig.levelNumber,
                                                usePersian
                                            )
                                        }"
                                    },
                                    style = MaterialTheme.typography.titleLarge,
                                    color = TextPrimary,
                                    fontWeight = FontWeight.ExtraBold
                                )
                                Text(
                                    text = "${uiState.levelConfig.tier.titleFa} • ${uiState.levelConfig.titleFa}",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = CyanGlow
                                )
                            }
                        }

                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            CoinBadge(
                                coins = uiState.progress.coins,
                                usePersianDigits = usePersian,
                                onClick = onOpenShop
                            )
                            Surface(
                                shape = CircleShape,
                                color = NavySurfaceElevated,
                                border = BorderStroke(1.dp, NavyCardBorder)
                            ) {
                                IconButton(
                                    onClick = {
                                        if (uiState.guesses.isNotEmpty()) {
                                            viewModel.setPaused(true)
                                            showRestartDialog = true
                                        } else {
                                            viewModel.restartRound()
                                        }
                                    },
                                    modifier = Modifier
                                        .size(48.dp)
                                        .testTag("game_restart_button")
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.Refresh,
                                        contentDescription = "شروع مجدد مرحله",
                                        tint = TextPrimary
                                    )
                                }
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(8.dp))

                    // Attempts & Timer Status Card with visual progress bar
                    val attemptsColor = when {
                        uiState.attemptsRemaining <= 1 -> CrimsonError
                        uiState.attemptsRemaining <= 2 -> AmberWarning
                        else -> EmeraldSuccess
                    }
                    val attemptsFraction = (uiState.attemptsRemaining.toFloat() / uiState.maxAttempts.coerceAtLeast(1).toFloat())
                        .coerceIn(0f, 1f)

                    Surface(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(16.dp),
                        color = NavySurface,
                        border = BorderStroke(1.dp, NavyCardBorder)
                    ) {
                        Column(
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 9.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = "فرصت باقی‌مانده: ${
                                        PersianNumberFormatter.formatNumber(uiState.attemptsRemaining, usePersian)
                                    } از ${
                                        PersianNumberFormatter.formatNumber(uiState.maxAttempts, usePersian)
                                    }",
                                    style = MaterialTheme.typography.labelLarge,
                                    color = attemptsColor,
                                    fontWeight = FontWeight.Bold
                                )

                                val countdown = uiState.timeRemainingSeconds
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(
                                        imageVector = Icons.Rounded.Timer,
                                        contentDescription = "زمان",
                                        tint = if (countdown != null && countdown <= 30) CrimsonError else PurpleGlow,
                                        modifier = Modifier.size(16.dp)
                                    )
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text(
                                        text = PersianNumberFormatter.formatDuration(
                                            countdown ?: uiState.elapsedSeconds,
                                            usePersian
                                        ),
                                        style = MaterialTheme.typography.labelLarge,
                                        color = if (countdown != null && countdown <= 30) CrimsonError else TextPrimary,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                            }

                            LinearProgressIndicator(
                                progress = { attemptsFraction },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(5.dp)
                                    .clip(RoundedCornerShape(50)),
                                color = attemptsColor,
                                trackColor = NavySurfaceElevated
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(8.dp))

                    // Hint Action Strip
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        HintActionChip(
                            title = stringResource(R.string.hint_reveal_digit),
                            tokenCount = uiState.progress.revealHintTokens,
                            coinCost = HintType.REVEAL_DIGIT.coinCost,
                            icon = Icons.Rounded.Visibility,
                            accent = EmeraldSuccess,
                            usePersianDigits = usePersian,
                            onClick = { viewModel.useHint(HintType.REVEAL_DIGIT) },
                            modifier = Modifier
                                .weight(1f)
                                .testTag("hint_reveal_button")
                        )
                        HintActionChip(
                            title = stringResource(R.string.hint_eliminate_two),
                            tokenCount = uiState.progress.eliminateHintTokens,
                            coinCost = HintType.ELIMINATE_TWO.coinCost,
                            icon = Icons.Rounded.Block,
                            accent = PurpleGlow,
                            usePersianDigits = usePersian,
                            onClick = { viewModel.useHint(HintType.ELIMINATE_TWO) },
                            modifier = Modifier
                                .weight(1f)
                                .testTag("hint_eliminate_button")
                        )
                        HintActionChip(
                            title = stringResource(R.string.hint_extra_attempt),
                            tokenCount = uiState.progress.extraAttemptTokens,
                            coinCost = HintType.EXTRA_ATTEMPT.coinCost,
                            icon = Icons.Rounded.AddCircleOutline,
                            accent = CyanGlow,
                            usePersianDigits = usePersian,
                            onClick = { viewModel.useHint(HintType.EXTRA_ATTEMPT) },
                            modifier = Modifier
                                .weight(1f)
                                .testTag("hint_extra_attempt_button")
                        )
                    }

                    Spacer(modifier = Modifier.height(8.dp))

                    // Color Legend Strip for immediate understanding
                    ColorLegendStrip()

                    Spacer(modifier = Modifier.height(6.dp))

                    // Guess History List
                    Surface(
                        modifier = Modifier
                            .fillMaxWidth()
                            .weight(1f),
                        shape = RoundedCornerShape(22.dp),
                        color = NavySurface.copy(alpha = 0.78f),
                        border = BorderStroke(1.dp, NavyCardBorder)
                    ) {
                        if (uiState.guesses.isEmpty()) {
                            EmptyTipState(
                                icon = Icons.Rounded.Lock,
                                title = stringResource(R.string.game_empty_history),
                                subtitle = stringResource(R.string.game_duplicate_digit_hint),
                                modifier = Modifier.fillMaxSize()
                            )
                        } else {
                            LazyColumn(
                                state = listState,
                                contentPadding = PaddingValues(12.dp),
                                verticalArrangement = Arrangement.spacedBy(8.dp),
                                modifier = Modifier.fillMaxSize()
                            ) {
                                itemsIndexed(
                                    items = uiState.guesses,
                                    key = { idx, item -> "${idx}_${item.evaluation.guess}" }
                                ) { idx, historyItem ->
                                    AnimatedVisibility(
                                        visible = true,
                                        enter = fadeIn() + slideInVertically { it / 2 }
                                    ) {
                                        GuessHistoryRow(
                                            attemptIndex = idx + 1,
                                            item = historyItem,
                                            usePersianDigits = usePersian,
                                            isNewest = idx == uiState.guesses.lastIndex
                                        )
                                    }
                                }
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(8.dp))

                    // 4-Pin Vault Lock Progress Row
                    VaultPinIndicatorRow(
                        discoveredExactPositions = uiState.discoveredExactPositions,
                        usePersianDigits = usePersian
                    )

                    Spacer(modifier = Modifier.height(8.dp))

                    // Active 4-digit input slots
                    CodeSlotsRow(
                        currentInput = uiState.currentInput,
                        revealedPositions = uiState.revealedPositions,
                        usePersianDigits = usePersian
                    )

                    Spacer(modifier = Modifier.height(4.dp))

                    Text(
                        text = stringResource(R.string.game_scratch_tip),
                        style = MaterialTheme.typography.labelSmall,
                        color = TextMuted,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.fillMaxWidth()
                    )

                    Spacer(modifier = Modifier.height(6.dp))

                    // Custom Numeric Keypad with live discovered green/yellow/wrong states
                    NumericKeypad(
                        currentInput = uiState.currentInput,
                        eliminatedDigits = uiState.eliminatedDigits,
                        userMarkedDigits = uiState.userMarkedDigits,
                        exactDigits = uiState.keypadExactDigits,
                        yellowDigits = uiState.keypadYellowDigits,
                        wrongTriedDigits = uiState.keypadWrongDigits,
                        usePersianDigits = usePersian,
                        onDigitClick = viewModel::onDigitPressed,
                        onDigitLongClick = viewModel::onDigitLongPressed,
                        onBackspaceClick = viewModel::onBackspacePressed,
                        onSubmitClick = viewModel::onSubmitGuess
                    )
                }
            }
        }
    }

    if (showRestartDialog) {
        AlertDialog(
            onDismissRequest = {
                showRestartDialog = false
                viewModel.setPaused(false)
            },
            containerColor = NavySurfaceElevated,
            titleContentColor = TextPrimary,
            textContentColor = TextSecondary,
            title = { Text("شروع مجدد این مرحله؟", fontWeight = FontWeight.Bold) },
            text = {
                Text("حدس‌های فعلی پاک می‌شوند و یک رمز مخفی جدید برای این مرحله ساخته می‌شود.")
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        showRestartDialog = false
                        viewModel.setPaused(false)
                        viewModel.restartRound()
                    },
                    colors = ButtonDefaults.textButtonColors(contentColor = CyanGlow)
                ) {
                    Text("شروع مجدد", fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(
                    onClick = {
                        showRestartDialog = false
                        viewModel.setPaused(false)
                    },
                    colors = ButtonDefaults.textButtonColors(contentColor = TextSecondary)
                ) {
                    Text("انصراف")
                }
            }
        )
    }
}

@Composable
private fun HintActionChip(
    title: String,
    tokenCount: Int,
    coinCost: Int,
    icon: ImageVector,
    accent: Color,
    usePersianDigits: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier
            .clip(RoundedCornerShape(14.dp))
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(14.dp),
        color = NavySurfaceElevated,
        border = BorderStroke(1.dp, accent.copy(alpha = 0.4f))
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 6.dp, vertical = 8.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(3.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = title,
                    tint = accent,
                    modifier = Modifier.size(15.dp)
                )
                Text(
                    text = title,
                    style = MaterialTheme.typography.labelSmall,
                    color = TextPrimary,
                    fontWeight = FontWeight.SemiBold,
                    maxLines = 1
                )
            }
            if (tokenCount > 0) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Rounded.AutoFixHigh,
                        contentDescription = null,
                        tint = EmeraldSuccess,
                        modifier = Modifier.size(12.dp)
                    )
                    Spacer(modifier = Modifier.width(2.dp))
                    Text(
                        text = "${PersianNumberFormatter.formatNumber(tokenCount, usePersianDigits)} رایگان",
                        fontSize = 10.sp,
                        color = EmeraldSuccess,
                        fontWeight = FontWeight.Bold
                    )
                }
            } else {
                Text(
                    text = "${PersianNumberFormatter.formatNumber(coinCost, usePersianDigits)} سکه",
                    fontSize = 10.sp,
                    color = GoldCoin,
                    fontWeight = FontWeight.Bold
                )
            }
        }
    }
}
