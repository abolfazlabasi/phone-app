package com.example.ui.screens.stats

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.History
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.R
import com.example.data.local.entity.MatchHistoryEntity
import com.example.domain.engine.LevelCatalog
import com.example.domain.engine.PersianNumberFormatter
import com.example.domain.model.DifficultyTier
import com.example.ui.components.AmbientVaultBackground
import com.example.ui.components.EmptyTipState
import com.example.ui.components.GlassCard
import com.example.ui.components.TopScreenHeader
import com.example.ui.theme.AmberWarning
import com.example.ui.theme.CrimsonError
import com.example.ui.theme.CyanGlow
import com.example.ui.theme.EmeraldSuccess
import com.example.ui.theme.GoldCoin
import com.example.ui.theme.NavyCardBorder
import com.example.ui.theme.NavySurface
import com.example.ui.theme.NavySurfaceElevated
import com.example.ui.theme.PurpleGlow
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary

@Composable
fun StatsScreen(
    viewModel: StatsViewModel,
    onBack: () -> Unit
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val usePersian = uiState.usePersianDigits

    AmbientVaultBackground {
        Scaffold(
            containerColor = Color.Transparent,
            topBar = {
                TopScreenHeader(
                    title = stringResource(R.string.stats_title),
                    onBack = onBack
                )
            }
        ) { innerPadding ->
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
                    .navigationBarsPadding(),
                contentPadding = PaddingValues(horizontal = 18.dp, vertical = 12.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                // Top 2x3 Metrics Grid
                item {
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            StatTileCard(
                                label = stringResource(R.string.stats_wins),
                                value = PersianNumberFormatter.formatNumber(uiState.progress.totalWins, usePersian),
                                accent = EmeraldSuccess,
                                modifier = Modifier.weight(1f)
                            )
                            StatTileCard(
                                label = stringResource(R.string.stats_losses),
                                value = PersianNumberFormatter.formatNumber(uiState.progress.totalLosses, usePersian),
                                accent = CrimsonError,
                                modifier = Modifier.weight(1f)
                            )
                            StatTileCard(
                                label = stringResource(R.string.stats_win_rate),
                                value = "${PersianNumberFormatter.formatNumber(uiState.winRatePercent, usePersian)}٪",
                                accent = CyanGlow,
                                modifier = Modifier.weight(1f)
                            )
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            StatTileCard(
                                label = stringResource(R.string.stats_best_score),
                                value = PersianNumberFormatter.formatNumber(uiState.progress.bestScore, usePersian),
                                accent = GoldCoin,
                                modifier = Modifier.weight(1f)
                            )
                            StatTileCard(
                                label = stringResource(R.string.stats_best_streak),
                                value = PersianNumberFormatter.formatNumber(uiState.progress.bestStreak, usePersian),
                                accent = PurpleGlow,
                                modifier = Modifier.weight(1f)
                            )
                            StatTileCard(
                                label = stringResource(R.string.stats_total_stars),
                                value = "${PersianNumberFormatter.formatNumber(uiState.totalStars, usePersian)}/${
                                    PersianNumberFormatter.formatNumber(LevelCatalog.TOTAL_LEVELS * 3, usePersian)
                                }",
                                accent = AmberWarning,
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }
                }

                // Tier Mastery Progress Card
                item {
                    GlassCard(
                        modifier = Modifier.fillMaxWidth(),
                        contentPadding = PaddingValues(16.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "پیشرفت بخش‌های بازی",
                                style = MaterialTheme.typography.titleMedium,
                                color = TextPrimary,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = "${
                                    PersianNumberFormatter.formatNumber(uiState.completedLevels, usePersian)
                                } از ${
                                    PersianNumberFormatter.formatNumber(LevelCatalog.TOTAL_LEVELS, usePersian)
                                }",
                                style = MaterialTheme.typography.labelLarge,
                                color = CyanGlow
                            )
                        }
                        Spacer(modifier = Modifier.height(14.dp))

                        DifficultyTier.entries.forEach { tier ->
                            val done = uiState.completedInTier(tier)
                            val total = uiState.totalInTier(tier)
                            val fraction = if (total == 0) 0f else done.toFloat() / total.toFloat()
                            val barColor = when (tier) {
                                DifficultyTier.EASY -> EmeraldSuccess
                                DifficultyTier.MEDIUM -> CyanGlow
                                DifficultyTier.HARD -> PurpleGlow
                                DifficultyTier.PRO -> AmberWarning
                            }
                            Column(modifier = Modifier.padding(vertical = 5.dp)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Text(
                                        text = tier.titleFa,
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = TextPrimary,
                                        fontWeight = FontWeight.SemiBold
                                    )
                                    Text(
                                        text = "${PersianNumberFormatter.formatNumber(done, usePersian)} / ${
                                            PersianNumberFormatter.formatNumber(total, usePersian)
                                        }",
                                        style = MaterialTheme.typography.labelMedium,
                                        color = barColor
                                    )
                                }
                                Spacer(modifier = Modifier.height(5.dp))
                                LinearProgressIndicator(
                                    progress = { fraction },
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(8.dp)
                                        .clip(RoundedCornerShape(50)),
                                    color = barColor,
                                    trackColor = NavySurfaceElevated
                                )
                            }
                        }
                    }
                }

                // Recent History Section Header
                item {
                    Text(
                        text = "تاریخچه آخرین بازی‌ها",
                        style = MaterialTheme.typography.titleMedium,
                        color = CyanGlow,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(top = 4.dp)
                    )
                }

                if (uiState.recentHistory.isEmpty()) {
                    item {
                        GlassCard(modifier = Modifier.fillMaxWidth()) {
                            EmptyTipState(
                                icon = Icons.Rounded.History,
                                title = "هنوز مسابقه‌ای ثبت نشده",
                                subtitle = "پس از پایان اولین مرحله، نتایج شما در اینجا نمایش داده می‌شود."
                            )
                        }
                    }
                } else {
                    items(uiState.recentHistory, key = { it.id }) { entry ->
                        MatchHistoryCard(entry = entry, usePersianDigits = usePersian)
                    }
                }
            }
        }
    }
}

@Composable
private fun StatTileCard(
    label: String,
    value: String,
    accent: Color,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(18.dp),
        color = NavySurface,
        border = BorderStroke(1.dp, accent.copy(alpha = 0.35f))
    ) {
        Column(
            modifier = Modifier.padding(vertical = 14.dp, horizontal = 8.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = value,
                style = MaterialTheme.typography.titleLarge,
                color = accent,
                fontWeight = FontWeight.ExtraBold
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                color = TextSecondary
            )
        }
    }
}

@Composable
private fun MatchHistoryCard(
    entry: MatchHistoryEntity,
    usePersianDigits: Boolean
) {
    Surface(
        shape = RoundedCornerShape(16.dp),
        color = NavySurface,
        border = BorderStroke(
            1.dp,
            if (entry.isWin) EmeraldSuccess.copy(alpha = 0.3f) else CrimsonError.copy(alpha = 0.3f)
        )
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column {
                Text(
                    text = if (entry.isDaily) "چالش روزانه" else "مرحله ${
                        PersianNumberFormatter.formatNumber(entry.levelNumber, usePersianDigits)
                    }",
                    style = MaterialTheme.typography.titleMedium,
                    color = TextPrimary,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = "${
                        PersianNumberFormatter.formatNumber(entry.attemptsUsed, usePersianDigits)
                    } از ${
                        PersianNumberFormatter.formatNumber(entry.maxAttempts, usePersianDigits)
                    } حدس • ${
                        PersianNumberFormatter.formatDuration(entry.elapsedSeconds, usePersianDigits)
                    }",
                    style = MaterialTheme.typography.bodyMedium,
                    color = TextSecondary
                )
            }

            Row(verticalAlignment = Alignment.CenterVertically) {
                if (entry.isWin && entry.scoreEarned > 0) {
                    Text(
                        text = "+${PersianNumberFormatter.formatNumber(entry.scoreEarned, usePersianDigits)} امتیاز",
                        style = MaterialTheme.typography.labelMedium,
                        color = GoldCoin,
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                }
                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = if (entry.isWin) EmeraldSuccess.copy(alpha = 0.16f) else CrimsonError.copy(alpha = 0.16f)
                ) {
                    Text(
                        text = if (entry.isWin) "پیروزی" else "شکست",
                        style = MaterialTheme.typography.labelMedium,
                        color = if (entry.isWin) EmeraldSuccess else CrimsonError,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                    )
                }
            }
        }
    }
}
