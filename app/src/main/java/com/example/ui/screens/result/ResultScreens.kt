package com.example.ui.screens.result

import androidx.compose.animation.core.animateFloat
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.runtime.getValue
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.rounded.EmojiEvents
import androidx.compose.material.icons.rounded.GridView
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Storefront
import androidx.compose.material.icons.rounded.WorkspacePremium
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.domain.engine.LevelCatalog
import com.example.domain.engine.PersianNumberFormatter
import com.example.domain.model.MatchResultSummary
import com.example.ui.components.AmbientVaultBackground
import com.example.ui.components.GlassCard
import com.example.ui.components.GlowingPrimaryButton
import com.example.ui.components.SecondaryOutlineButton
import com.example.ui.components.StarsRow
import com.example.ui.theme.AmberWarning
import com.example.ui.theme.CrimsonContainer
import com.example.ui.theme.CrimsonError
import com.example.ui.theme.CyanGlow
import com.example.ui.theme.EmeraldContainer
import com.example.ui.theme.EmeraldSuccess
import com.example.ui.theme.GoldCoin
import com.example.ui.theme.NavyCardBorder
import com.example.ui.theme.NavySurfaceElevated
import com.example.ui.theme.PurpleGlow
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary

@Composable
fun VictoryScreen(
    summary: MatchResultSummary,
    usePersianDigits: Boolean,
    onNextLevel: (Int) -> Unit,
    onReplay: () -> Unit,
    onBackToLevels: () -> Unit
) {
    AmbientVaultBackground {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 24.dp, vertical = 20.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            val celebrationTransition = androidx.compose.animation.core.rememberInfiniteTransition(label = "victoryBurst")
            val burstPhase by celebrationTransition.animateFloat(
                initialValue = 0f,
                targetValue = 1f,
                animationSpec = androidx.compose.animation.core.infiniteRepeatable(
                    animation = androidx.compose.animation.core.tween(2400),
                    repeatMode = androidx.compose.animation.core.RepeatMode.Reverse
                ),
                label = "burstPhase"
            )

            Box(
                modifier = Modifier.size(130.dp),
                contentAlignment = Alignment.Center
            ) {
                androidx.compose.foundation.Canvas(modifier = Modifier.fillMaxSize()) {
                    val center = androidx.compose.ui.geometry.Offset(size.width / 2f, size.height / 2f)
                    val baseRadius = size.minDimension * 0.42f
                    drawCircle(
                        color = EmeraldSuccess.copy(alpha = 0.16f + 0.12f * burstPhase),
                        radius = baseRadius + 10.dp.toPx() * burstPhase,
                        center = center
                    )
                    val sparkleColors = listOf(GoldCoin, CyanGlow, PurpleGlow, EmeraldSuccess)
                    for (i in 0 until 8) {
                        val angleRad = (i * 45.0 + burstPhase * 20.0) * (Math.PI / 180.0)
                        val dist = baseRadius + 12.dp.toPx() + 6.dp.toPx() * burstPhase
                        val sx = center.x + (kotlin.math.cos(angleRad) * dist).toFloat()
                        val sy = center.y + (kotlin.math.sin(angleRad) * dist).toFloat()
                        drawCircle(
                            color = sparkleColors[i % sparkleColors.size].copy(alpha = 0.75f),
                            radius = (3.5f + (i % 2) * 1.5f).dp.toPx(),
                            center = androidx.compose.ui.geometry.Offset(sx, sy)
                        )
                    }
                }
                Box(
                    modifier = Modifier
                        .size(94.dp)
                        .clip(CircleShape)
                        .background(EmeraldContainer)
                        .border(2.dp, EmeraldSuccess, CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Rounded.EmojiEvents,
                        contentDescription = null,
                        tint = GoldCoin,
                        modifier = Modifier.size(50.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            Text(
                text = stringResource(R.string.victory_title),
                style = MaterialTheme.typography.headlineLarge,
                color = EmeraldSuccess
            )
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = if (summary.isDaily) "چالش روزانه با موفقیت حل شد"
                else "مرحله ${PersianNumberFormatter.formatNumber(summary.levelNumber, usePersianDigits)} تکمیل شد",
                style = MaterialTheme.typography.titleMedium,
                color = TextSecondary
            )

            Spacer(modifier = Modifier.height(16.dp))

            StarsRow(earnedStars = summary.starsEarned, starSize = 38.dp)

            if (summary.isNewRecord) {
                Spacer(modifier = Modifier.height(12.dp))
                Surface(
                    shape = RoundedCornerShape(50),
                    color = AmberWarning.copy(alpha = 0.16f),
                    border = BorderStroke(1.dp, AmberWarning)
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.WorkspacePremium,
                            contentDescription = null,
                            tint = AmberWarning,
                            modifier = Modifier.size(18.dp)
                        )
                        Text(
                            text = stringResource(R.string.victory_new_record),
                            style = MaterialTheme.typography.labelLarge,
                            color = AmberWarning,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(20.dp))

            RevealedCodeBox(
                code = summary.secretCode,
                accentColor = EmeraldSuccess,
                usePersianDigits = usePersianDigits
            )

            Spacer(modifier = Modifier.height(18.dp))

            GlassCard(
                modifier = Modifier.fillMaxWidth(),
                contentPadding = PaddingValues(18.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceEvenly
                ) {
                    ResultMetric(
                        label = "تعداد حدس",
                        value = "${PersianNumberFormatter.formatNumber(summary.attemptsUsed, usePersianDigits)}/${
                            PersianNumberFormatter.formatNumber(summary.maxAttempts, usePersianDigits)
                        }",
                        color = CyanGlow
                    )
                    ResultMetric(
                        label = "زمان",
                        value = PersianNumberFormatter.formatDuration(summary.elapsedSeconds, usePersianDigits),
                        color = PurpleGlow
                    )
                    ResultMetric(
                        label = "سکه دریافتی",
                        value = "+${PersianNumberFormatter.formatNumber(summary.coinsEarned, usePersianDigits)}",
                        color = GoldCoin
                    )
                    ResultMetric(
                        label = "امتیاز",
                        value = PersianNumberFormatter.formatNumber(summary.scoreEarned, usePersianDigits),
                        color = EmeraldSuccess
                    )
                }
            }

            Spacer(modifier = Modifier.height(24.dp))

            if (!summary.isDaily && summary.levelNumber < LevelCatalog.TOTAL_LEVELS) {
                GlowingPrimaryButton(
                    text = stringResource(R.string.action_next_level),
                    icon = Icons.AutoMirrored.Rounded.ArrowForward,
                    onClick = { onNextLevel(summary.levelNumber + 1) },
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("victory_next_level_button")
                )
                Spacer(modifier = Modifier.height(12.dp))
            }

            if (!summary.isDaily) {
                SecondaryOutlineButton(
                    text = stringResource(R.string.action_replay_level),
                    icon = Icons.Rounded.Refresh,
                    onClick = onReplay,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("victory_replay_button")
                )
                Spacer(modifier = Modifier.height(10.dp))
            }

            SecondaryOutlineButton(
                text = stringResource(R.string.action_back_to_levels),
                icon = Icons.Rounded.GridView,
                onClick = onBackToLevels,
                borderColor = NavyCardBorder,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("victory_levels_button")
            )
        }
    }
}

@Composable
fun DefeatScreen(
    summary: MatchResultSummary,
    usePersianDigits: Boolean,
    onRetry: () -> Unit,
    onOpenShop: () -> Unit,
    onBackToLevels: () -> Unit
) {
    AmbientVaultBackground {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 24.dp, vertical = 20.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Box(
                modifier = Modifier
                    .size(96.dp)
                    .clip(CircleShape)
                    .background(CrimsonContainer)
                    .border(2.dp, CrimsonError, CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Rounded.Lock,
                    contentDescription = null,
                    tint = CrimsonError,
                    modifier = Modifier.size(50.dp)
                )
            }

            Spacer(modifier = Modifier.height(16.dp))

            Text(
                text = stringResource(
                    if (summary.isTimeout) R.string.defeat_timeout_title else R.string.defeat_title
                ),
                style = MaterialTheme.typography.headlineMedium,
                color = CrimsonError,
                textAlign = TextAlign.Center
            )
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = stringResource(R.string.defeat_subtitle),
                style = MaterialTheme.typography.bodyLarge,
                color = TextSecondary,
                textAlign = TextAlign.Center
            )

            Spacer(modifier = Modifier.height(20.dp))

            RevealedCodeBox(
                code = summary.secretCode,
                accentColor = CrimsonError,
                usePersianDigits = usePersianDigits
            )

            Spacer(modifier = Modifier.height(18.dp))

            GlassCard(
                modifier = Modifier.fillMaxWidth(),
                contentPadding = PaddingValues(18.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceEvenly
                ) {
                    ResultMetric(
                        label = "حدس‌های انجام‌شده",
                        value = "${PersianNumberFormatter.formatNumber(summary.attemptsUsed, usePersianDigits)}/${
                            PersianNumberFormatter.formatNumber(summary.maxAttempts, usePersianDigits)
                        }",
                        color = CrimsonError
                    )
                    ResultMetric(
                        label = "زمان",
                        value = PersianNumberFormatter.formatDuration(summary.elapsedSeconds, usePersianDigits),
                        color = PurpleGlow
                    )
                }
            }

            Spacer(modifier = Modifier.height(24.dp))

            GlowingPrimaryButton(
                text = stringResource(R.string.action_retry),
                icon = Icons.Rounded.Refresh,
                onClick = onRetry,
                accentColor = CyanGlow,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("defeat_retry_button")
            )

            Spacer(modifier = Modifier.height(12.dp))

            SecondaryOutlineButton(
                text = stringResource(R.string.action_shop),
                icon = Icons.Rounded.Storefront,
                onClick = onOpenShop,
                borderColor = AmberWarning.copy(alpha = 0.55f),
                textColor = AmberWarning,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("defeat_shop_button")
            )

            Spacer(modifier = Modifier.height(10.dp))

            SecondaryOutlineButton(
                text = stringResource(R.string.action_back_to_levels),
                icon = Icons.Rounded.GridView,
                onClick = onBackToLevels,
                borderColor = NavyCardBorder,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("defeat_levels_button")
            )
        }
    }
}

@Composable
private fun RevealedCodeBox(
    code: String,
    accentColor: Color,
    usePersianDigits: Boolean
) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(
            text = "رمز مخفی این مرحله",
            style = MaterialTheme.typography.labelLarge,
            color = TextSecondary
        )
        Spacer(modifier = Modifier.height(10.dp))
        CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                for (ch in code) {
                    Box(
                        modifier = Modifier
                            .size(58.dp)
                            .clip(RoundedCornerShape(16.dp))
                            .background(NavySurfaceElevated)
                            .border(1.5.dp, accentColor.copy(alpha = 0.75f), RoundedCornerShape(16.dp)),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = PersianNumberFormatter.formatDigit(ch, usePersianDigits),
                            fontSize = 26.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = TextPrimary
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun ResultMetric(
    label: String,
    value: String,
    color: Color
) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(
            text = value,
            style = MaterialTheme.typography.titleMedium,
            color = color,
            fontWeight = FontWeight.ExtraBold
        )
        Spacer(modifier = Modifier.height(2.dp))
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = TextSecondary
        )
    }
}
