package com.example.ui.screens.levels

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CalendarToday
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.Timer
import androidx.compose.material.icons.rounded.WorkspacePremium
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.domain.engine.LevelCatalog
import com.example.domain.engine.PersianNumberFormatter
import com.example.domain.model.DifficultyTier
import com.example.domain.model.LevelConfig
import com.example.ui.components.AmbientVaultBackground
import com.example.ui.components.CoinBadge
import com.example.ui.components.StarsRow
import com.example.ui.components.TopScreenHeader
import com.example.ui.screens.start.HubUiState
import com.example.ui.theme.AmberWarning
import com.example.ui.theme.CyanContainer
import com.example.ui.theme.CyanGlow
import com.example.ui.theme.DeepNavyBackground
import com.example.ui.theme.EmeraldSuccess
import com.example.ui.theme.NavyCardBorder
import com.example.ui.theme.NavySurface
import com.example.ui.theme.NavySurfaceElevated
import com.example.ui.theme.PurpleGlow
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import kotlinx.coroutines.launch

@Composable
fun LevelSelectScreen(
    uiState: HubUiState,
    onSelectTier: (DifficultyTier?) -> Unit,
    onLevelSelected: (Int) -> Unit,
    onDailySelected: () -> Unit,
    onOpenShop: () -> Unit,
    onBack: () -> Unit
) {
    val usePersian = uiState.settings.persianDigitsEnabled
    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()

    val filteredLevels = remember(uiState.selectedTierFilter) {
        val tier = uiState.selectedTierFilter
        if (tier == null) LevelCatalog.allLevels
        else LevelCatalog.allLevels.filter { it.tier == tier }
    }

    AmbientVaultBackground {
        Scaffold(
            containerColor = Color.Transparent,
            snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
            topBar = {
                TopScreenHeader(
                    title = stringResource(R.string.action_level_select),
                    onBack = onBack,
                    trailingContent = {
                        CoinBadge(
                            coins = uiState.progress.coins,
                            usePersianDigits = usePersian,
                            onClick = onOpenShop
                        )
                    }
                )
            }
        ) { innerPadding ->
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
                    .navigationBarsPadding()
            ) {
                // Vault Mastery Banner
                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 4.dp),
                    shape = RoundedCornerShape(18.dp),
                    color = NavySurface,
                    border = BorderStroke(1.dp, CyanGlow.copy(alpha = 0.35f))
                ) {
                    val masteryFraction = (uiState.completedLevelsCount / 100f).coerceIn(0f, 1f)
                    Column(
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "پیشرفت کلی مراحل",
                                style = MaterialTheme.typography.labelLarge,
                                color = TextPrimary,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = "${
                                    PersianNumberFormatter.formatNumber(uiState.completedLevelsCount, usePersian)
                                } / ${
                                    PersianNumberFormatter.formatNumber(100, usePersian)
                                }  •  ★ ${
                                    PersianNumberFormatter.formatNumber(uiState.totalStars, usePersian)
                                }",
                                style = MaterialTheme.typography.labelMedium,
                                color = CyanGlow,
                                fontWeight = FontWeight.Bold
                            )
                        }
                        androidx.compose.material3.LinearProgressIndicator(
                            progress = { masteryFraction },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(6.dp)
                                .clip(RoundedCornerShape(50)),
                            color = CyanGlow,
                            trackColor = NavySurfaceElevated
                        )
                    }
                }

                // Tier Filter Chips
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState())
                        .padding(horizontal = 16.dp, vertical = 6.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    TierChip(
                        label = stringResource(R.string.tier_all),
                        selected = uiState.selectedTierFilter == null,
                        accent = CyanGlow,
                        onClick = { onSelectTier(null) }
                    )
                    DifficultyTier.entries.forEach { tier ->
                        val rangeLabel = "${
                            PersianNumberFormatter.formatNumber(tier.levelRange.first, usePersian)
                        }-${
                            PersianNumberFormatter.formatNumber(tier.levelRange.last, usePersian)
                        }"
                        TierChip(
                            label = "${tier.titleFa} ($rangeLabel)",
                            selected = uiState.selectedTierFilter == tier,
                            accent = tierColor(tier),
                            onClick = { onSelectTier(tier) }
                        )
                    }
                }

                LazyVerticalGrid(
                    columns = GridCells.Adaptive(minSize = 86.dp),
                    contentPadding = PaddingValues(16.dp),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                    modifier = Modifier.fillMaxSize()
                ) {
                    // Daily Challenge Card
                    item(span = { GridItemSpan(maxLineSpan) }) {
                        val dailyDone = uiState.dailyChallenge?.isCompleted == true
                        Surface(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(18.dp))
                                .clickable(onClick = onDailySelected)
                                .testTag("levels_daily_card"),
                            shape = RoundedCornerShape(18.dp),
                            color = NavySurfaceElevated,
                            border = BorderStroke(
                                1.2.dp,
                                if (dailyDone) EmeraldSuccess.copy(alpha = 0.55f) else PurpleGlow.copy(alpha = 0.6f)
                            )
                        ) {
                            Row(
                                modifier = Modifier.padding(14.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.CalendarToday,
                                    contentDescription = null,
                                    tint = if (dailyDone) EmeraldSuccess else PurpleGlow
                                )
                                Spacer(modifier = Modifier.width(12.dp))
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = "چالش روزانه (${PersianNumberFormatter.formatDigits(uiState.todayDateKey, usePersian)})",
                                        style = MaterialTheme.typography.titleMedium,
                                        color = TextPrimary,
                                        fontWeight = FontWeight.Bold
                                    )
                                    Text(
                                        text = if (dailyDone) "چالش امروز با موفقیت حل شد" else "رمز روزانه با ۷ فرصت • جایزه ۸۰ سکه",
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = if (dailyDone) EmeraldSuccess else TextSecondary
                                    )
                                }
                            }
                        }
                    }

                    items(filteredLevels, key = { it.levelNumber }) { level ->
                        val status = uiState.levelStatuses[level.levelNumber]
                        val isUnlocked = level.levelNumber <= uiState.progress.highestUnlockedLevel
                        val isCompleted = status?.isCompleted == true
                        val isCurrent = level.levelNumber == uiState.progress.highestUnlockedLevel && !isCompleted

                        LevelGridCell(
                            level = level,
                            isUnlocked = isUnlocked,
                            isCompleted = isCompleted,
                            isCurrent = isCurrent,
                            stars = status?.stars ?: 0,
                            usePersianDigits = usePersian,
                            onClick = {
                                if (isUnlocked) {
                                    onLevelSelected(level.levelNumber)
                                } else {
                                    scope.launch {
                                        snackbarHostState.showSnackbar(
                                            "برای باز شدن مرحله ${
                                                PersianNumberFormatter.formatNumber(level.levelNumber, usePersian)
                                            } ابتدا مراحل قبلی را حل کنید."
                                        )
                                    }
                                }
                            }
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun TierChip(
    label: String,
    selected: Boolean,
    accent: Color,
    onClick: () -> Unit
) {
    FilterChip(
        selected = selected,
        onClick = onClick,
        label = {
            Text(
                text = label,
                style = MaterialTheme.typography.labelLarge,
                fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium
            )
        },
        colors = FilterChipDefaults.filterChipColors(
            selectedContainerColor = accent.copy(alpha = 0.2f),
            selectedLabelColor = accent,
            containerColor = NavySurface,
            labelColor = TextSecondary
        ),
        border = FilterChipDefaults.filterChipBorder(
            enabled = true,
            selected = selected,
            selectedBorderColor = accent,
            borderColor = NavyCardBorder
        ),
        shape = RoundedCornerShape(14.dp)
    )
}

@Composable
private fun LevelGridCell(
    level: LevelConfig,
    isUnlocked: Boolean,
    isCompleted: Boolean,
    isCurrent: Boolean,
    stars: Int,
    usePersianDigits: Boolean,
    onClick: () -> Unit
) {
    val tierAccent = tierColor(level.tier)
    val bgColor = when {
        !isUnlocked -> DeepNavyBackground.copy(alpha = 0.65f)
        isCurrent -> CyanContainer.copy(alpha = 0.7f)
        isCompleted -> NavySurfaceElevated
        else -> NavySurface
    }
    val borderColor = when {
        !isUnlocked -> NavyCardBorder.copy(alpha = 0.45f)
        isCurrent -> CyanGlow
        level.isBossLevel -> AmberWarning.copy(alpha = 0.65f)
        isCompleted -> EmeraldSuccess.copy(alpha = 0.4f)
        else -> tierAccent.copy(alpha = 0.45f)
    }

    Surface(
        modifier = Modifier
            .aspectRatio(0.92f)
            .clip(RoundedCornerShape(18.dp))
            .clickable(onClick = onClick)
            .testTag("level_card_${level.levelNumber}"),
        shape = RoundedCornerShape(18.dp),
        color = bgColor,
        border = BorderStroke(if (isCurrent) 2.dp else 1.dp, borderColor)
    ) {
        Box(modifier = Modifier.fillMaxSize().padding(8.dp)) {
            // Top badges (Timer / Boss)
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .align(Alignment.TopCenter),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                if (level.timeLimitSeconds != null && isUnlocked) {
                    Icon(
                        imageVector = Icons.Rounded.Timer,
                        contentDescription = "زمان‌دار",
                        tint = PurpleGlow,
                        modifier = Modifier.size(14.dp)
                    )
                } else {
                    Spacer(modifier = Modifier.size(14.dp))
                }
                if (level.isBossLevel) {
                    Icon(
                        imageVector = Icons.Rounded.WorkspacePremium,
                        contentDescription = "مرحله ویژه",
                        tint = AmberWarning,
                        modifier = Modifier.size(15.dp)
                    )
                }
            }

            // Center Level Number or Lock
            Column(
                modifier = Modifier.align(Alignment.Center),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                if (!isUnlocked) {
                    Icon(
                        imageVector = Icons.Rounded.Lock,
                        contentDescription = "قفل",
                        tint = TextMuted.copy(alpha = 0.5f),
                        modifier = Modifier.size(20.dp)
                    )
                    Spacer(modifier = Modifier.height(2.dp))
                }
                Text(
                    text = PersianNumberFormatter.formatNumber(level.levelNumber, usePersianDigits),
                    fontSize = if (isUnlocked) 22.sp else 15.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = when {
                        !isUnlocked -> TextMuted.copy(alpha = 0.55f)
                        isCurrent -> CyanGlow
                        else -> TextPrimary
                    }
                )
            }

            // Bottom Stars or Current Indicator
            Box(modifier = Modifier.align(Alignment.BottomCenter)) {
                when {
                    isCompleted -> StarsRow(earnedStars = stars, starSize = 14.dp)
                    isCurrent -> Text(
                        text = "مرحله فعلی",
                        style = MaterialTheme.typography.labelSmall,
                        color = CyanGlow,
                        fontSize = 9.sp,
                        fontWeight = FontWeight.Bold
                    )
                    isUnlocked -> Text(
                        text = level.tier.titleFa,
                        style = MaterialTheme.typography.labelSmall,
                        color = tierAccent,
                        fontSize = 9.sp
                    )
                }
            }
        }
    }
}

private fun tierColor(tier: DifficultyTier): Color = when (tier) {
    DifficultyTier.EASY -> EmeraldSuccess
    DifficultyTier.MEDIUM -> CyanGlow
    DifficultyTier.HARD -> PurpleGlow
    DifficultyTier.PRO -> AmberWarning
}
