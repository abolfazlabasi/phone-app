package com.example.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Backspace
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.LockOpen
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.domain.engine.CodeBreakerEngine
import com.example.domain.engine.PersianNumberFormatter
import com.example.domain.model.DigitMatchStatus
import com.example.ui.screens.game.GuessHistoryItem
import com.example.ui.theme.CyanContainer
import com.example.ui.theme.CyanGlow
import com.example.ui.theme.DeepNavyBackground
import com.example.ui.theme.EmeraldContainer
import com.example.ui.theme.EmeraldSuccess
import com.example.ui.theme.NavyCardBorder
import com.example.ui.theme.NavySurface
import com.example.ui.theme.NavySurfaceElevated
import com.example.ui.theme.PurpleGlow
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import com.example.ui.theme.YellowContainer
import com.example.ui.theme.YellowMatch

@Composable
fun VaultPinIndicatorRow(
    discoveredExactPositions: Map<Int, Char>,
    usePersianDigits: Boolean,
    modifier: Modifier = Modifier
) {
    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
        Row(
            modifier = modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp, Alignment.CenterHorizontally),
            verticalAlignment = Alignment.CenterVertically
        ) {
            for (pos in 0 until CodeBreakerEngine.CODE_LENGTH) {
                val solvedDigit = discoveredExactPositions[pos]
                val isCracked = solvedDigit != null
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = if (isCracked) EmeraldContainer.copy(alpha = 0.8f) else NavySurface,
                    border = BorderStroke(
                        width = 1.dp,
                        color = if (isCracked) EmeraldSuccess.copy(alpha = 0.75f) else NavyCardBorder
                    )
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Icon(
                            imageVector = if (isCracked) Icons.Rounded.LockOpen else Icons.Rounded.Lock,
                            contentDescription = null,
                            tint = if (isCracked) EmeraldSuccess else TextMuted,
                            modifier = Modifier.size(13.dp)
                        )
                        Text(
                            text = if (isCracked) {
                                PersianNumberFormatter.formatDigit(solvedDigit, usePersianDigits)
                            } else {
                                PersianNumberFormatter.formatNumber(pos + 1, usePersianDigits)
                            },
                            style = MaterialTheme.typography.labelSmall,
                            color = if (isCracked) EmeraldSuccess else TextMuted,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun ColorLegendStrip(modifier: Modifier = Modifier) {
    Row(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.Center,
        verticalAlignment = Alignment.CenterVertically
    ) {
        LegendDotItem(color = EmeraldSuccess, label = "درست و به‌جا")
        Spacer(modifier = Modifier.width(14.dp))
        LegendDotItem(color = YellowMatch, label = "رقم درست (نابه‌جا)")
        Spacer(modifier = Modifier.width(14.dp))
        LegendDotItem(color = TextMuted.copy(alpha = 0.6f), label = "ناموجود")
    }
}

@Composable
private fun LegendDotItem(color: Color, label: String) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(5.dp)
    ) {
        Box(
            modifier = Modifier
                .size(9.dp)
                .clip(CircleShape)
                .background(color)
        )
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = TextSecondary,
            fontSize = 10.sp
        )
    }
}

@Composable
fun CodeSlotsRow(
    currentInput: String,
    revealedPositions: Map<Int, Char>,
    usePersianDigits: Boolean,
    modifier: Modifier = Modifier
) {
    val infiniteTransition = rememberInfiniteTransition(label = "slotPulse")
    val pulseAlpha by infiniteTransition.animateFloat(
        initialValue = 0.35f,
        targetValue = 0.95f,
        animationSpec = infiniteRepeatable(
            animation = tween(750),
            repeatMode = RepeatMode.Reverse
        ),
        label = "pulseAlpha"
    )

    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
        Row(
            modifier = modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp, Alignment.CenterHorizontally),
            verticalAlignment = Alignment.CenterVertically
        ) {
            for (index in 0 until CodeBreakerEngine.CODE_LENGTH) {
                val enteredChar = currentInput.getOrNull(index)
                val revealedChar = revealedPositions[index]
                val isNextActive = index == currentInput.length
                val isFilled = enteredChar != null
                val borderColor = when {
                    isFilled -> CyanGlow
                    isNextActive -> CyanGlow.copy(alpha = pulseAlpha)
                    revealedChar != null -> EmeraldSuccess.copy(alpha = 0.75f)
                    else -> NavyCardBorder
                }
                val bgBrush = when {
                    isFilled -> Brush.verticalGradient(
                        listOf(CyanContainer.copy(alpha = 0.85f), NavySurfaceElevated)
                    )
                    revealedChar != null -> Brush.verticalGradient(
                        listOf(EmeraldContainer.copy(alpha = 0.55f), NavySurfaceElevated)
                    )
                    else -> Brush.verticalGradient(
                        listOf(NavySurfaceElevated, NavySurface)
                    )
                }
                val scale by animateFloatAsState(
                    targetValue = if (isFilled) 1.05f else 1f,
                    animationSpec = spring(stiffness = Spring.StiffnessMedium),
                    label = "slotScale"
                )

                Box(
                    modifier = Modifier
                        .size(width = 64.dp, height = 66.dp)
                        .scale(scale)
                        .then(
                            if (isFilled) {
                                Modifier.shadow(
                                    elevation = 10.dp,
                                    shape = RoundedCornerShape(18.dp),
                                    ambientColor = CyanGlow,
                                    spotColor = CyanGlow
                                )
                            } else Modifier
                        )
                        .clip(RoundedCornerShape(18.dp))
                        .background(bgBrush)
                        .border(
                            width = if (isNextActive || isFilled) 2.dp else 1.2.dp,
                            color = borderColor,
                            shape = RoundedCornerShape(18.dp)
                        )
                        .testTag("code_slot_$index"),
                    contentAlignment = Alignment.Center
                ) {
                    when {
                        enteredChar != null -> {
                            Text(
                                text = PersianNumberFormatter.formatDigit(enteredChar, usePersianDigits),
                                fontSize = 28.sp,
                                fontWeight = FontWeight.ExtraBold,
                                color = TextPrimary
                            )
                        }
                        revealedChar != null -> {
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Text(
                                    text = PersianNumberFormatter.formatDigit(revealedChar, usePersianDigits),
                                    fontSize = 22.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = EmeraldSuccess
                                )
                                Icon(
                                    imageVector = Icons.Rounded.LockOpen,
                                    contentDescription = "آشکار شده",
                                    tint = EmeraldSuccess,
                                    modifier = Modifier.size(12.dp)
                                )
                            }
                        }
                        else -> {
                            Text(
                                text = if (isNextActive) "•" else "؟",
                                fontSize = 22.sp,
                                color = if (isNextActive) CyanGlow else TextMuted
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun GuessHistoryRow(
    attemptIndex: Int,
    item: GuessHistoryItem,
    usePersianDigits: Boolean,
    isNewest: Boolean,
    modifier: Modifier = Modifier
) {
    val evaluation = item.evaluation
    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        color = if (isNewest) NavySurfaceElevated else NavySurface.copy(alpha = 0.88f),
        border = BorderStroke(
            width = if (isNewest) 1.3.dp else 1.dp,
            color = if (isNewest) CyanGlow.copy(alpha = 0.5f) else NavyCardBorder
        )
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            // Attempt badge
            Box(
                modifier = Modifier
                    .size(30.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .background(CyanGlow.copy(alpha = 0.14f))
                    .border(1.dp, CyanGlow.copy(alpha = 0.35f), RoundedCornerShape(10.dp)),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = PersianNumberFormatter.formatNumber(attemptIndex, usePersianDigits),
                    style = MaterialTheme.typography.labelLarge,
                    color = CyanGlow,
                    fontWeight = FontWeight.Bold
                )
            }

            // 4 digits always LTR with per-digit color highlight!
            CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
                Row(horizontalArrangement = Arrangement.spacedBy(7.dp)) {
                    evaluation.guess.forEachIndexed { idx, ch ->
                        val status = item.digitStatuses.getOrElse(idx) { DigitMatchStatus.WRONG }
                        val tileBg = when (status) {
                            DigitMatchStatus.EXACT -> EmeraldContainer
                            DigitMatchStatus.MISPLACED -> YellowContainer
                            DigitMatchStatus.WRONG -> DeepNavyBackground.copy(alpha = 0.72f)
                        }
                        val tileBorder = when (status) {
                            DigitMatchStatus.EXACT -> EmeraldSuccess
                            DigitMatchStatus.MISPLACED -> YellowMatch
                            DigitMatchStatus.WRONG -> NavyCardBorder.copy(alpha = 0.6f)
                        }
                        val digitColor = when (status) {
                            DigitMatchStatus.EXACT -> EmeraldSuccess
                            DigitMatchStatus.MISPLACED -> YellowMatch
                            DigitMatchStatus.WRONG -> TextSecondary
                        }

                        Box(
                            modifier = Modifier
                                .size(38.dp)
                                .clip(RoundedCornerShape(11.dp))
                                .background(tileBg)
                                .border(
                                    width = if (status == DigitMatchStatus.WRONG) 1.dp else 1.6.dp,
                                    color = tileBorder,
                                    shape = RoundedCornerShape(11.dp)
                                )
                                .testTag("history_digit_${attemptIndex}_$idx"),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = PersianNumberFormatter.formatDigit(ch, usePersianDigits),
                                style = MaterialTheme.typography.titleMedium,
                                color = digitColor,
                                fontWeight = FontWeight.ExtraBold
                            )
                        }
                    }
                }
            }

            // Summary Pills
            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                FeedbackPill(
                    count = evaluation.exactMatches,
                    label = "به‌جا",
                    bgColor = EmeraldContainer,
                    accentColor = EmeraldSuccess,
                    usePersianDigits = usePersianDigits
                )
                FeedbackPill(
                    count = evaluation.misplacedMatches,
                    label = "نابه‌جا",
                    bgColor = YellowContainer,
                    accentColor = YellowMatch,
                    usePersianDigits = usePersianDigits
                )
            }
        }
    }
}

@Composable
private fun FeedbackPill(
    count: Int,
    label: String,
    bgColor: Color,
    accentColor: Color,
    usePersianDigits: Boolean
) {
    Surface(
        shape = RoundedCornerShape(10.dp),
        color = bgColor,
        border = BorderStroke(1.dp, accentColor.copy(alpha = 0.55f))
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = PersianNumberFormatter.formatNumber(count, usePersianDigits),
                style = MaterialTheme.typography.labelLarge,
                color = accentColor,
                fontWeight = FontWeight.ExtraBold
            )
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                color = TextSecondary,
                fontSize = 9.sp
            )
        }
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun NumericKeypad(
    currentInput: String,
    eliminatedDigits: Set<Char>,
    userMarkedDigits: Set<Char>,
    exactDigits: Set<Char>,
    yellowDigits: Set<Char>,
    wrongTriedDigits: Set<Char>,
    usePersianDigits: Boolean,
    onDigitClick: (Char) -> Unit,
    onDigitLongClick: (Char) -> Unit,
    onBackspaceClick: () -> Unit,
    onSubmitClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val row1 = listOf('1', '2', '3', '4', '5')
    val row2 = listOf('6', '7', '8', '9', '0')
    val canSubmit = currentInput.length == CodeBreakerEngine.CODE_LENGTH

    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                listOf(row1, row2).forEach { rowDigits ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        rowDigits.forEach { digit ->
                            val isSelected = currentInput.contains(digit)
                            val isEliminated = digit in eliminatedDigits
                            val isUserMarked = digit in userMarkedDigits
                            val isExact = digit in exactDigits
                            val isYellow = digit in yellowDigits
                            val isTriedWrong = digit in wrongTriedDigits
                            val isDisabled = isEliminated || isSelected || currentInput.length >= 4

                            val bgColor by animateColorAsState(
                                targetValue = when {
                                    isSelected -> CyanContainer
                                    isEliminated -> DeepNavyBackground.copy(alpha = 0.4f)
                                    isExact -> EmeraldContainer.copy(alpha = 0.78f)
                                    isYellow -> YellowContainer.copy(alpha = 0.82f)
                                    isTriedWrong -> DeepNavyBackground.copy(alpha = 0.55f)
                                    isUserMarked -> NavySurface.copy(alpha = 0.55f)
                                    else -> NavySurfaceElevated
                                },
                                label = "keyBg"
                            )
                            val borderColor = when {
                                isSelected -> CyanGlow
                                isEliminated -> Color.Transparent
                                isExact -> EmeraldSuccess
                                isYellow -> YellowMatch
                                isUserMarked -> PurpleGlow.copy(alpha = 0.45f)
                                isTriedWrong -> NavyCardBorder.copy(alpha = 0.4f)
                                else -> NavyCardBorder
                            }
                            val textColor = when {
                                isSelected -> CyanGlow
                                isEliminated -> TextMuted.copy(alpha = 0.35f)
                                isExact -> EmeraldSuccess
                                isYellow -> YellowMatch
                                isTriedWrong -> TextMuted.copy(alpha = 0.55f)
                                isUserMarked -> TextMuted
                                else -> TextPrimary
                            }

                            Surface(
                                modifier = Modifier
                                    .weight(1f)
                                    .height(52.dp)
                                    .clip(RoundedCornerShape(14.dp))
                                    .combinedClickable(
                                        enabled = !isEliminated,
                                        onClick = {
                                            if (!isDisabled) onDigitClick(digit)
                                        },
                                        onLongClick = { onDigitLongClick(digit) }
                                    )
                                    .testTag("keypad_digit_$digit"),
                                shape = RoundedCornerShape(14.dp),
                                color = bgColor,
                                border = BorderStroke(
                                    width = if (isExact || isYellow || isSelected) 1.5.dp else 1.dp,
                                    color = borderColor
                                )
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Text(
                                        text = PersianNumberFormatter.formatDigit(digit, usePersianDigits),
                                        fontSize = 21.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = textColor,
                                        textDecoration = if (isEliminated || isUserMarked) {
                                            TextDecoration.LineThrough
                                        } else {
                                            TextDecoration.None
                                        }
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Surface(
                modifier = Modifier
                    .weight(0.38f)
                    .height(54.dp)
                    .clip(RoundedCornerShape(16.dp))
                    .combinedClickable(
                        enabled = currentInput.isNotEmpty(),
                        onClick = onBackspaceClick,
                        onLongClick = {
                            repeat(currentInput.length) { onBackspaceClick() }
                        }
                    )
                    .testTag("keypad_backspace"),
                shape = RoundedCornerShape(16.dp),
                color = NavySurfaceElevated,
                border = BorderStroke(1.dp, NavyCardBorder)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.Center,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.Backspace,
                        contentDescription = stringResource(R.string.game_clear_digit),
                        tint = if (currentInput.isNotEmpty()) TextPrimary else TextMuted,
                        modifier = Modifier.size(20.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = stringResource(R.string.game_clear_digit),
                        style = MaterialTheme.typography.labelLarge,
                        color = if (currentInput.isNotEmpty()) TextPrimary else TextMuted
                    )
                }
            }

            Button(
                onClick = onSubmitClick,
                enabled = canSubmit,
                modifier = Modifier
                    .weight(0.62f)
                    .height(54.dp)
                    .testTag("submit_guess_button"),
                shape = RoundedCornerShape(16.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = CyanGlow,
                    contentColor = DeepNavyBackground,
                    disabledContainerColor = NavySurfaceElevated,
                    disabledContentColor = TextMuted
                )
            ) {
                Icon(
                    imageVector = Icons.Rounded.CheckCircle,
                    contentDescription = null,
                    modifier = Modifier.size(20.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = stringResource(R.string.game_submit_guess),
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
            }
        }
    }
}
