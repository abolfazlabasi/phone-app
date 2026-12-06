package com.example.ui.screens.splash

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.LockOpen
import androidx.compose.material.icons.rounded.Security
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.domain.engine.PersianNumberFormatter
import com.example.ui.components.AmbientVaultBackground
import com.example.ui.theme.CyanContainer
import com.example.ui.theme.CyanGlow
import com.example.ui.theme.EmeraldContainer
import com.example.ui.theme.EmeraldSuccess
import com.example.ui.theme.NavyCardBorder
import com.example.ui.theme.NavySurfaceElevated
import com.example.ui.theme.PurpleGlow
import com.example.ui.theme.SpaceGroteskFontFamily
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import com.example.ui.theme.YellowMatch
import kotlinx.coroutines.delay

@Composable
fun SplashLoadingScreen(
    usePersianDigits: Boolean,
    onLoadingComplete: () -> Unit
) {
    val progressAnim = remember { Animatable(0f) }
    val contentAlpha = remember { Animatable(0f) }
    val emblemScale = remember { Animatable(0.85f) }
    var lockedSlotsCount by remember { mutableIntStateOf(0) }
    var scramblingTick by remember { mutableIntStateOf(0) }

    val infiniteTransition = rememberInfiniteTransition(label = "splashRings")
    val outerAngle by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 4200, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "outerAngle"
    )
    val innerAngle by infiniteTransition.animateFloat(
        initialValue = 360f,
        targetValue = 0f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 3000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "innerAngle"
    )

    val targetDigits = listOf('4', '2', '7', '9')

    LaunchedEffect(Unit) {
        contentAlpha.animateTo(1f, animationSpec = tween(420))
        emblemScale.animateTo(1f, animationSpec = tween(550, easing = FastOutSlowInEasing))
    }

    LaunchedEffect(Unit) {
        // Animate loading progress & sequential digit lock-in
        val steps = 24
        for (i in 1..steps) {
            scramblingTick = i
            progressAnim.animateTo(
                targetValue = i / steps.toFloat(),
                animationSpec = tween(65, easing = LinearEasing)
            )
            lockedSlotsCount = when {
                i >= 20 -> 4
                i >= 15 -> 3
                i >= 10 -> 2
                i >= 5 -> 1
                else -> 0
            }
        }
        delay(240L)
        onLoadingComplete()
    }

    AmbientVaultBackground {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 28.dp)
                .alpha(contentAlpha.value)
                .testTag("splash_loading_screen"),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            // Rotating Futuristic Cryptographic Vault Ring
            Box(
                modifier = Modifier
                    .size(190.dp)
                    .scale(emblemScale.value),
                contentAlignment = Alignment.Center
            ) {
                Canvas(modifier = Modifier.fillMaxSize()) {
                    val strokeOuter = 5.dp.toPx()
                    val strokeInner = 3.5.dp.toPx()
                    val padOuter = 8.dp.toPx()
                    val padInner = 24.dp.toPx()

                    // Subtle base track
                    drawCircle(
                        color = NavyCardBorder.copy(alpha = 0.4f),
                        radius = size.minDimension / 2f - padOuter,
                        style = Stroke(width = 1.5.dp.toPx())
                    )

                    // Outer rotating cyan arcs
                    drawArc(
                        brush = Brush.sweepGradient(listOf(CyanGlow, PurpleGlow, CyanGlow)),
                        startAngle = outerAngle,
                        sweepAngle = 110f,
                        useCenter = false,
                        topLeft = Offset(padOuter, padOuter),
                        size = Size(size.width - padOuter * 2, size.height - padOuter * 2),
                        style = Stroke(width = strokeOuter, cap = StrokeCap.Round)
                    )
                    drawArc(
                        color = CyanGlow.copy(alpha = 0.45f),
                        startAngle = outerAngle + 180f,
                        sweepAngle = 75f,
                        useCenter = false,
                        topLeft = Offset(padOuter, padOuter),
                        size = Size(size.width - padOuter * 2, size.height - padOuter * 2),
                        style = Stroke(width = strokeOuter, cap = StrokeCap.Round)
                    )

                    // Inner counter-rotating purple arcs
                    drawArc(
                        color = PurpleGlow,
                        startAngle = innerAngle,
                        sweepAngle = 140f,
                        useCenter = false,
                        topLeft = Offset(padInner, padInner),
                        size = Size(size.width - padInner * 2, size.height - padInner * 2),
                        style = Stroke(width = strokeInner, cap = StrokeCap.Round)
                    )
                    drawArc(
                        color = YellowMatch.copy(alpha = 0.7f),
                        startAngle = innerAngle + 200f,
                        sweepAngle = 55f,
                        useCenter = false,
                        topLeft = Offset(padInner, padInner),
                        size = Size(size.width - padInner * 2, size.height - padInner * 2),
                        style = Stroke(width = strokeInner, cap = StrokeCap.Round)
                    )
                }

                // Core Glowing Shield / Unlocked Vault Icon
                Box(
                    modifier = Modifier
                        .size(92.dp)
                        .clip(CircleShape)
                        .background(
                            Brush.radialGradient(
                                colors = listOf(
                                    if (lockedSlotsCount == 4) EmeraldContainer else CyanContainer,
                                    NavySurfaceElevated
                                )
                            )
                        )
                        .border(
                            width = 1.5.dp,
                            color = if (lockedSlotsCount == 4) EmeraldSuccess else CyanGlow.copy(alpha = 0.65f),
                            shape = CircleShape
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = if (lockedSlotsCount == 4) Icons.Rounded.LockOpen else Icons.Rounded.Security,
                        contentDescription = null,
                        tint = if (lockedSlotsCount == 4) EmeraldSuccess else CyanGlow,
                        modifier = Modifier.size(44.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(24.dp))

            Text(
                text = stringResource(R.string.app_name),
                style = MaterialTheme.typography.displayLarge,
                color = TextPrimary,
                fontWeight = FontWeight.ExtraBold
            )
            Text(
                text = stringResource(R.string.app_subtitle_en),
                fontFamily = SpaceGroteskFontFamily,
                fontWeight = FontWeight.Bold,
                fontSize = 15.sp,
                letterSpacing = 4.sp,
                color = CyanGlow
            )

            Spacer(modifier = Modifier.height(22.dp))

            // 4-Digit Decoding Animation Row
            CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    for (idx in 0 until 4) {
                        val isLocked = idx < lockedSlotsCount
                        val displayedChar = if (isLocked) {
                            targetDigits[idx]
                        } else {
                            ('0' + ((scramblingTick * 3 + idx * 7) % 10))
                        }
                        Surface(
                            modifier = Modifier.size(48.dp),
                            shape = RoundedCornerShape(14.dp),
                            color = if (isLocked) EmeraldContainer else NavySurfaceElevated,
                            border = BorderStroke(
                                1.5.dp,
                                if (isLocked) EmeraldSuccess else PurpleGlow.copy(alpha = 0.55f)
                            )
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Text(
                                    text = PersianNumberFormatter.formatDigit(displayedChar, usePersianDigits),
                                    fontSize = 22.sp,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = if (isLocked) EmeraldSuccess else TextSecondary
                                )
                            }
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(28.dp))

            LinearProgressIndicator(
                progress = { progressAnim.value },
                modifier = Modifier
                    .fillMaxWidth(0.75f)
                    .height(7.dp)
                    .clip(RoundedCornerShape(50)),
                color = if (lockedSlotsCount == 4) EmeraldSuccess else CyanGlow,
                trackColor = NavySurfaceElevated
            )

            Spacer(modifier = Modifier.height(10.dp))

            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.Center
            ) {
                Text(
                    text = if (lockedSlotsCount == 4) "گاوصندوق آماده است!" else "در حال رمزگشایی سیستم...",
                    style = MaterialTheme.typography.bodyMedium,
                    color = if (lockedSlotsCount == 4) EmeraldSuccess else TextSecondary
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = "${PersianNumberFormatter.formatNumber((progressAnim.value * 100).toInt(), usePersianDigits)}٪",
                    style = MaterialTheme.typography.labelMedium,
                    color = CyanGlow,
                    fontWeight = FontWeight.Bold
                )
            }
        }
    }
}
