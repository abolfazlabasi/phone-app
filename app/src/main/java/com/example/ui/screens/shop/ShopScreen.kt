package com.example.ui.screens.shop

import android.app.Activity
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AddCircleOutline
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Block
import androidx.compose.material.icons.rounded.CardGiftcard
import androidx.compose.material.icons.rounded.MonetizationOn
import androidx.compose.material.icons.rounded.PlayCircle
import androidx.compose.material.icons.rounded.ShoppingBag
import androidx.compose.material.icons.rounded.Visibility
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.R
import com.example.domain.engine.PersianNumberFormatter
import com.example.domain.model.HintType
import com.example.ui.components.AmbientVaultBackground
import com.example.ui.components.CoinBadge
import com.example.ui.components.GlassCard
import com.example.ui.components.TopScreenHeader
import com.example.ui.theme.AmberWarning
import com.example.ui.theme.CyanGlow
import com.example.ui.theme.DeepNavyBackground
import com.example.ui.theme.EmeraldSuccess
import com.example.ui.theme.GoldCoin
import com.example.ui.theme.NavyCardBorder
import com.example.ui.theme.NavySurface
import com.example.ui.theme.NavySurfaceElevated
import com.example.ui.theme.PurpleGlow
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary

@Composable
fun ShopScreen(
    viewModel: ShopViewModel,
    onBack: () -> Unit
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }
    val activity = LocalContext.current as? Activity
    val usePersian = uiState.usePersianDigits

    LaunchedEffect(Unit) {
        viewModel.snackbarEvents.collect { msg ->
            snackbarHostState.showSnackbar(msg)
        }
    }

    AmbientVaultBackground {
        Scaffold(
            containerColor = Color.Transparent,
            snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
            topBar = {
                TopScreenHeader(
                    title = stringResource(R.string.shop_title),
                    onBack = onBack,
                    trailingContent = {
                        CoinBadge(
                            coins = uiState.progress.coins,
                            usePersianDigits = usePersian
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
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 18.dp, vertical = 12.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                // Current Inventory Card
                GlassCard(
                    modifier = Modifier.fillMaxWidth(),
                    contentPadding = PaddingValues(16.dp)
                ) {
                    Text(
                        text = "موجودی راهنماهای شما",
                        style = MaterialTheme.typography.titleMedium,
                        color = TextPrimary,
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceEvenly
                    ) {
                        InventoryCountChip(
                            label = "کشف رقم",
                            count = uiState.progress.revealHintTokens,
                            accent = EmeraldSuccess,
                            usePersianDigits = usePersian
                        )
                        InventoryCountChip(
                            label = "حذف ۲ عدد",
                            count = uiState.progress.eliminateHintTokens,
                            accent = PurpleGlow,
                            usePersianDigits = usePersian
                        )
                        InventoryCountChip(
                            label = "فرصت اضافه",
                            count = uiState.progress.extraAttemptTokens,
                            accent = CyanGlow,
                            usePersianDigits = usePersian
                        )
                    }
                }

                // Daily Free Gift Card
                Surface(
                    shape = RoundedCornerShape(20.dp),
                    color = NavySurfaceElevated,
                    border = BorderStroke(
                        1.2.dp,
                        if (uiState.isDailyGiftClaimed) NavyCardBorder else GoldCoin.copy(alpha = 0.65f)
                    )
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .size(48.dp)
                                .clip(RoundedCornerShape(14.dp))
                                .background(GoldCoin.copy(alpha = 0.16f)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.CardGiftcard,
                                contentDescription = null,
                                tint = GoldCoin
                            )
                        }
                        Spacer(modifier = Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = stringResource(R.string.shop_daily_gift_title),
                                style = MaterialTheme.typography.titleMedium,
                                color = TextPrimary,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = if (uiState.isDailyGiftClaimed) "فردا دوباره سر بزنید!" else "هر روز ۳۰ سکه رایگان هدیه بگیرید",
                                style = MaterialTheme.typography.bodyMedium,
                                color = TextSecondary
                            )
                        }
                        Button(
                            onClick = { viewModel.claimDailyGift() },
                            enabled = !uiState.isDailyGiftClaimed,
                            colors = ButtonDefaults.buttonColors(
                                containerColor = GoldCoin,
                                contentColor = DeepNavyBackground,
                                disabledContainerColor = NavySurface,
                                disabledContentColor = TextSecondary
                            ),
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier.testTag("shop_daily_gift_button")
                        ) {
                            Text(
                                text = if (uiState.isDailyGiftClaimed) "دریافت شد" else "دریافت",
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }

                // Buy Hints With Coins
                Text(
                    text = "خرید بسته راهنما با سکه",
                    style = MaterialTheme.typography.titleMedium,
                    color = CyanGlow,
                    fontWeight = FontWeight.Bold
                )

                ShopHintBundleCard(
                    title = "بسته ۳ تایی کشف رقم",
                    subtitle = "آشکار کردن قطعی یک رقم در جایگاه درست",
                    priceCoins = 95,
                    icon = Icons.Rounded.Visibility,
                    accent = EmeraldSuccess,
                    usePersianDigits = usePersian,
                    onBuy = { viewModel.buyHintPack(HintType.REVEAL_DIGIT, 3, 95) },
                    testTag = "shop_buy_reveal_pack"
                )

                ShopHintBundleCard(
                    title = "بسته ۳ تایی حذف ۲ عدد",
                    subtitle = "حذف سریع اعداد اشتباه از صفحه‌کلید",
                    priceCoins = 60,
                    icon = Icons.Rounded.Block,
                    accent = PurpleGlow,
                    usePersianDigits = usePersian,
                    onBuy = { viewModel.buyHintPack(HintType.ELIMINATE_TWO, 3, 60) },
                    testTag = "shop_buy_eliminate_pack"
                )

                ShopHintBundleCard(
                    title = "بسته ۳ تایی فرصت اضافه",
                    subtitle = "افزودن ۱ شانس حدس اضافه در مراحل سخت",
                    priceCoins = 85,
                    icon = Icons.Rounded.AddCircleOutline,
                    accent = CyanGlow,
                    usePersianDigits = usePersian,
                    onBuy = { viewModel.buyHintPack(HintType.EXTRA_ATTEMPT, 3, 85) },
                    testTag = "shop_buy_extra_pack"
                )

                ShopHintBundleCard(
                    title = "پکیج ویژه حرفه‌ای‌ها (۲+۲+۲)",
                    subtitle = "۲ کشف رقم + ۲ حذف عدد + ۲ فرصت اضافه",
                    priceCoins = 140,
                    icon = Icons.Rounded.AutoAwesome,
                    accent = AmberWarning,
                    usePersianDigits = usePersian,
                    onBuy = { viewModel.buyComboBundle(140) },
                    testTag = "shop_buy_combo_pack"
                )

                // Rewarded Ad Section (Prepared Gateway)
                Text(
                    text = stringResource(R.string.shop_ad_section),
                    style = MaterialTheme.typography.titleMedium,
                    color = PurpleGlow,
                    fontWeight = FontWeight.Bold
                )

                Surface(
                    shape = RoundedCornerShape(18.dp),
                    color = NavySurface,
                    border = BorderStroke(1.dp, PurpleGlow.copy(alpha = 0.45f))
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.PlayCircle,
                            contentDescription = null,
                            tint = PurpleGlow,
                            modifier = Modifier.size(34.dp)
                        )
                        Spacer(modifier = Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "تماشای ویدیو جایزه‌دار",
                                style = MaterialTheme.typography.titleMedium,
                                color = TextPrimary,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = "+${
                                    PersianNumberFormatter.formatNumber(uiState.rewardedAdCoins, usePersian)
                                } سکه رایگان پس از اتصال SDK تبلیغات",
                                style = MaterialTheme.typography.bodyMedium,
                                color = TextSecondary
                            )
                        }
                        Button(
                            onClick = { viewModel.watchRewardedAd(activity) },
                            colors = ButtonDefaults.buttonColors(
                                containerColor = PurpleGlow,
                                contentColor = TextPrimary
                            ),
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.testTag("shop_rewarded_ad_button")
                        ) {
                            Text("دریافت", fontWeight = FontWeight.Bold)
                        }
                    }
                }

                // Cafe Bazaar Coin Packs Section (Prepared Gateway)
                Text(
                    text = stringResource(R.string.shop_bazaar_section),
                    style = MaterialTheme.typography.titleMedium,
                    color = GoldCoin,
                    fontWeight = FontWeight.Bold
                )

                uiState.bazaarProducts.forEach { product ->
                    Surface(
                        shape = RoundedCornerShape(18.dp),
                        color = NavySurface,
                        border = BorderStroke(
                            1.dp,
                            if (product.isPopular) GoldCoin.copy(alpha = 0.65f) else NavyCardBorder
                        )
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(14.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(44.dp)
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(GoldCoin.copy(alpha = 0.14f)),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.ShoppingBag,
                                    contentDescription = null,
                                    tint = GoldCoin
                                )
                            }
                            Spacer(modifier = Modifier.width(12.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = PersianNumberFormatter.formatDigits(product.titleFa, usePersian),
                                    style = MaterialTheme.typography.titleMedium,
                                    color = TextPrimary,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    text = product.subtitleFa,
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = TextSecondary
                                )
                            }
                            Button(
                                onClick = { viewModel.purchaseBazaarProduct(activity, product.sku) },
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = NavySurfaceElevated,
                                    contentColor = GoldCoin
                                ),
                                border = BorderStroke(1.dp, GoldCoin.copy(alpha = 0.5f)),
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier.testTag("shop_bazaar_${product.sku}")
                            ) {
                                Text(
                                    text = PersianNumberFormatter.formatDigits(product.priceTomanLabel, usePersian),
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                    }
                }
            }
        }
    }

    val notice = uiState.sdkNoticeDialogMessage
    if (notice != null) {
        AlertDialog(
            onDismissRequest = { viewModel.dismissSdkNotice() },
            containerColor = NavySurfaceElevated,
            titleContentColor = TextPrimary,
            textContentColor = TextSecondary,
            title = { Text(stringResource(R.string.shop_sdk_not_configured_title), fontWeight = FontWeight.Bold) },
            text = { Text(notice) },
            confirmButton = {
                TextButton(
                    onClick = { viewModel.dismissSdkNotice() },
                    colors = ButtonDefaults.textButtonColors(contentColor = CyanGlow)
                ) {
                    Text(stringResource(R.string.action_confirm), fontWeight = FontWeight.Bold)
                }
            }
        )
    }
}

@Composable
private fun InventoryCountChip(
    label: String,
    count: Int,
    accent: Color,
    usePersianDigits: Boolean
) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(
            text = PersianNumberFormatter.formatNumber(count, usePersianDigits),
            style = MaterialTheme.typography.titleLarge,
            color = accent,
            fontWeight = FontWeight.ExtraBold
        )
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = TextSecondary
        )
    }
}

@Composable
private fun ShopHintBundleCard(
    title: String,
    subtitle: String,
    priceCoins: Int,
    icon: ImageVector,
    accent: Color,
    usePersianDigits: Boolean,
    onBuy: () -> Unit,
    testTag: String
) {
    Surface(
        shape = RoundedCornerShape(18.dp),
        color = NavySurface,
        border = BorderStroke(1.dp, NavyCardBorder)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(44.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(accent.copy(alpha = 0.15f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(imageVector = icon, contentDescription = null, tint = accent)
            }
            Spacer(modifier = Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = PersianNumberFormatter.formatDigits(title, usePersianDigits),
                    style = MaterialTheme.typography.titleMedium,
                    color = TextPrimary,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = PersianNumberFormatter.formatDigits(subtitle, usePersianDigits),
                    style = MaterialTheme.typography.bodyMedium,
                    color = TextSecondary
                )
            }
            Spacer(modifier = Modifier.width(8.dp))
            Button(
                onClick = onBuy,
                colors = ButtonDefaults.buttonColors(
                    containerColor = accent.copy(alpha = 0.2f),
                    contentColor = accent
                ),
                border = BorderStroke(1.dp, accent.copy(alpha = 0.6f)),
                shape = RoundedCornerShape(12.dp),
                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp),
                modifier = Modifier.testTag(testTag)
            ) {
                Icon(
                    imageVector = Icons.Rounded.MonetizationOn,
                    contentDescription = null,
                    tint = GoldCoin,
                    modifier = Modifier.size(16.dp)
                )
                Spacer(modifier = Modifier.width(4.dp))
                Text(
                    text = PersianNumberFormatter.formatNumber(priceCoins, usePersianDigits),
                    fontWeight = FontWeight.Bold,
                    color = GoldCoin
                )
            }
        }
    }
}
