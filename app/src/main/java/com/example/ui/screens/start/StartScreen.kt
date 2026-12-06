package com.example.ui.screens.start

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.BarChart
import androidx.compose.material.icons.rounded.CalendarToday
import androidx.compose.material.icons.rounded.GridView
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.School
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material.icons.rounded.Storefront
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.domain.engine.PersianNumberFormatter
import com.example.ui.components.AmbientVaultBackground
import com.example.ui.components.CoinBadge
import com.example.ui.components.GlassCard
import com.example.ui.components.GlowingPrimaryButton
import com.example.ui.theme.AmberWarning
import com.example.ui.theme.CyanGlow
import com.example.ui.theme.DeepNavyBackground
import com.example.ui.theme.EmeraldSuccess
import com.example.ui.theme.NavyCardBorder
import com.example.ui.theme.NavySurface
import com.example.ui.theme.NavySurfaceElevated
import com.example.ui.theme.PurpleGlow
import com.example.ui.theme.SpaceGroteskFontFamily
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary

@Composable
fun StartScreen(
    uiState: HubUiState,
    onContinuePlay: (levelNumber: Int, isDaily: Boolean) -> Unit,
    onOpenLevels: () -> Unit,
    onOpenDaily: () -> Unit,
    onOpenShop: () -> Unit,
    onOpenStats: () -> Unit,
    onOpenSettings: () -> Unit,
    onOpenTutorial: () -> Unit
) {
    val usePersian = uiState.settings.persianDigitsEnabled
    val hasActiveDaily = uiState.activeSession?.isDaily == true
    val targetLevel = uiState.activeSession?.takeIf { !it.isDaily }?.levelNumber
        ?: uiState.progress.lastPlayedLevel.coerceIn(1, uiState.progress.highestUnlockedLevel)
    val dailyDone = uiState.dailyChallenge?.isCompleted == true

    AmbientVaultBackground {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 14.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // Top Bar: Coins + Settings + Tutorial
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                CoinBadge(
                    coins = uiState.progress.coins,
                    usePersianDigits = usePersian,
                    onClick = onOpenShop,
                    modifier = Modifier.testTag("start_coin_badge")
                )

                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Surface(
                        shape = CircleShape,
                        color = NavySurfaceElevated,
                        border = BorderStroke(1.dp, NavyCardBorder)
                    ) {
                        IconButton(
                            onClick = onOpenTutorial,
                            modifier = Modifier
                                .size(48.dp)
                                .testTag("start_tutorial_button")
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.School,
                                contentDescription = stringResource(R.string.action_tutorial),
                                tint = CyanGlow
                            )
                        }
                    }

                    Surface(
                        shape = CircleShape,
                        color = NavySurfaceElevated,
                        border = BorderStroke(1.dp, NavyCardBorder)
                    ) {
                        IconButton(
                            onClick = onOpenSettings,
                            modifier = Modifier
                                .size(48.dp)
                                .testTag("start_settings_button")
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Settings,
                                contentDescription = stringResource(R.string.action_settings),
                                tint = TextPrimary
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Hero Artwork Card with Rank Pill
            val rankTitle = com.example.domain.engine.CodeBreakerEngine.getPlayerRankTitleFa(
                uiState.completedLevelsCount
            )
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(28.dp),
                border = BorderStroke(1.5.dp, CyanGlow.copy(alpha = 0.45f)),
                color = NavySurface,
                shadowElevation = 12.dp
            ) {
                Box(modifier = Modifier.height(216.dp)) {
                    Image(
                        painter = painterResource(id = R.drawable.img_vault_hero_1796585289960),
                        contentDescription = stringResource(R.string.app_name),
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize()
                    )
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(
                                Brush.verticalGradient(
                                    colors = listOf(
                                        DeepNavyBackground.copy(alpha = 0.2f),
                                        DeepNavyBackground.copy(alpha = 0.94f)
                                    )
                                )
                            )
                    )
                    // Rank Chip Top-Start
                    Surface(
                        modifier = Modifier
                            .align(Alignment.TopStart)
                            .padding(14.dp),
                        shape = RoundedCornerShape(50),
                        color = DeepNavyBackground.copy(alpha = 0.78f),
                        border = BorderStroke(1.dp, PurpleGlow.copy(alpha = 0.65f))
                    ) {
                        Text(
                            text = "درجه: $rankTitle",
                            style = MaterialTheme.typography.labelMedium,
                            color = PurpleGlow,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 5.dp)
                        )
                    }

                    Column(
                        modifier = Modifier
                            .align(Alignment.BottomCenter)
                            .padding(18.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(
                            text = stringResource(R.string.app_name),
                            style = MaterialTheme.typography.displayLarge,
                            color = TextPrimary
                        )
                        Text(
                            text = stringResource(R.string.app_subtitle_en),
                            fontFamily = SpaceGroteskFontFamily,
                            fontWeight = FontWeight.Bold,
                            fontSize = 14.sp,
                            letterSpacing = 3.sp,
                            color = CyanGlow
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = stringResource(R.string.app_tagline),
                            style = MaterialTheme.typography.bodyMedium,
                            color = TextSecondary,
                            textAlign = TextAlign.Center
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Quick Progress Summary Strip
            GlassCard(
                modifier = Modifier.fillMaxWidth(),
                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 14.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceEvenly,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    SummaryStatItem(
                        label = "مرحله فعلی",
                        value = PersianNumberFormatter.formatNumber(
                            uiState.progress.highestUnlockedLevel,
                            usePersian
                        ),
                        accent = CyanGlow
                    )
                    SummaryStatItem(
                        label = "ستاره‌ها",
                        value = "${PersianNumberFormatter.formatNumber(uiState.totalStars, usePersian)} / ${
                            PersianNumberFormatter.formatNumber(uiState.maxPossibleStars, usePersian)
                        }",
                        accent = AmberWarning,
                        leadingStar = true
                    )
                    SummaryStatItem(
                        label = "برد متوالی",
                        value = PersianNumberFormatter.formatNumber(
                            uiState.progress.bestStreak,
                            usePersian
                        ),
                        accent = PurpleGlow
                    )
                }
            }

            Spacer(modifier = Modifier.height(18.dp))

            // Primary Continue / Play CTA
            val playButtonText = when {
                hasActiveDaily -> "ادامه چالش روزانه"
                uiState.activeSession != null -> "ادامه مرحله ${
                    PersianNumberFormatter.formatNumber(targetLevel, usePersian)
                }"
                uiState.completedLevelsCount > 0 -> "ادامه بازی • مرحله ${
                    PersianNumberFormatter.formatNumber(targetLevel, usePersian)
                }"
                else -> "شروع بازی • مرحله ${PersianNumberFormatter.formatNumber(1, usePersian)}"
            }

            GlowingPrimaryButton(
                text = playButtonText,
                icon = Icons.Rounded.PlayArrow,
                onClick = { onContinuePlay(targetLevel, hasActiveDaily) },
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("start_play_button")
            )

            Spacer(modifier = Modifier.height(12.dp))

            // Daily Challenge Banner Card
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(20.dp))
                    .clickable(onClick = onOpenDaily)
                    .testTag("start_daily_button"),
                shape = RoundedCornerShape(20.dp),
                color = NavySurfaceElevated,
                border = BorderStroke(
                    1.2.dp,
                    if (dailyDone) EmeraldSuccess.copy(alpha = 0.5f) else PurpleGlow.copy(alpha = 0.6f)
                )
            ) {
                Row(
                    modifier = Modifier.padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(48.dp)
                            .clip(RoundedCornerShape(14.dp))
                            .background(
                                if (dailyDone) EmeraldSuccess.copy(alpha = 0.16f)
                                else PurpleGlow.copy(alpha = 0.18f)
                            ),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.CalendarToday,
                            contentDescription = null,
                            tint = if (dailyDone) EmeraldSuccess else PurpleGlow
                        )
                    }
                    Spacer(modifier = Modifier.width(14.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = stringResource(R.string.action_daily_challenge),
                            style = MaterialTheme.typography.titleMedium,
                            color = TextPrimary,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = if (dailyDone) "چالش امروز را حل کرده‌اید!" else "رمز ویژه امروز • جایزه ۸۰ سکه",
                            style = MaterialTheme.typography.bodyMedium,
                            color = if (dailyDone) EmeraldSuccess else TextSecondary
                        )
                    }
                    Surface(
                        shape = RoundedCornerShape(10.dp),
                        color = if (dailyDone) EmeraldSuccess.copy(alpha = 0.15f) else CyanGlow.copy(alpha = 0.15f)
                    ) {
                        Text(
                            text = if (dailyDone) "تکمیل" else "بازی کن",
                            style = MaterialTheme.typography.labelMedium,
                            color = if (dailyDone) EmeraldSuccess else CyanGlow,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            // Navigation Grid (Levels, Shop, Stats, Settings)
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                HubTileCard(
                    title = stringResource(R.string.action_level_select),
                    subtitle = "${PersianNumberFormatter.formatNumber(uiState.completedLevelsCount, usePersian)} از ${PersianNumberFormatter.formatNumber(100, usePersian)} مرحله",
                    icon = Icons.Rounded.GridView,
                    accent = CyanGlow,
                    onClick = onOpenLevels,
                    modifier = Modifier
                        .weight(1f)
                        .testTag("start_levels_button")
                )
                HubTileCard(
                    title = stringResource(R.string.action_shop),
                    subtitle = "سکه و بسته راهنما",
                    icon = Icons.Rounded.Storefront,
                    accent = AmberWarning,
                    onClick = onOpenShop,
                    modifier = Modifier
                        .weight(1f)
                        .testTag("start_shop_button")
                )
            }

            Spacer(modifier = Modifier.height(12.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                HubTileCard(
                    title = stringResource(R.string.action_stats),
                    subtitle = "${PersianNumberFormatter.formatNumber(uiState.progress.totalWins, usePersian)} برد ثبت‌شده",
                    icon = Icons.Rounded.BarChart,
                    accent = PurpleGlow,
                    onClick = onOpenStats,
                    modifier = Modifier
                        .weight(1f)
                        .testTag("start_stats_button")
                )
                HubTileCard(
                    title = stringResource(R.string.action_settings),
                    subtitle = "صدا، ویبره و زبان اعداد",
                    icon = Icons.Rounded.Settings,
                    accent = TextSecondary,
                    onClick = onOpenSettings,
                    modifier = Modifier
                        .weight(1f)
                        .testTag("start_settings_tile")
                )
            }
        }
    }
}

@Composable
private fun SummaryStatItem(
    label: String,
    value: String,
    accent: Color,
    leadingStar: Boolean = false
) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            if (leadingStar) {
                Icon(
                    imageVector = Icons.Rounded.Star,
                    contentDescription = null,
                    tint = accent,
                    modifier = Modifier.size(16.dp)
                )
                Spacer(modifier = Modifier.width(3.dp))
            }
            Text(
                text = value,
                style = MaterialTheme.typography.titleMedium,
                color = accent,
                fontWeight = FontWeight.ExtraBold
            )
        }
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = TextSecondary
        )
    }
}

@Composable
private fun HubTileCard(
    title: String,
    subtitle: String,
    icon: ImageVector,
    accent: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier
            .clip(RoundedCornerShape(20.dp))
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(20.dp),
        color = NavySurface,
        border = BorderStroke(1.dp, NavyCardBorder)
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(42.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(accent.copy(alpha = 0.14f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = accent,
                    modifier = Modifier.size(22.dp)
                )
            }
            Text(
                text = title,
                style = MaterialTheme.typography.titleMedium,
                color = TextPrimary,
                fontWeight = FontWeight.Bold
            )
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodyMedium,
                color = TextSecondary
            )
        }
    }
}
