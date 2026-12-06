package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp

private val ColorOutlineSubtle = androidx.compose.ui.graphics.Color(0xFF1A2547)

private val CodeBreakerDarkScheme = darkColorScheme(
    primary = CyanGlow,
    onPrimary = DeepNavyBackground,
    primaryContainer = CyanContainer,
    onPrimaryContainer = CyanGlow,
    secondary = PurpleGlow,
    onSecondary = TextPrimary,
    secondaryContainer = PurpleContainer,
    onSecondaryContainer = TextPrimary,
    tertiary = GoldCoin,
    onTertiary = DeepNavyBackground,
    background = DeepNavyBackground,
    onBackground = TextPrimary,
    surface = NavySurface,
    onSurface = TextPrimary,
    surfaceVariant = NavySurfaceElevated,
    onSurfaceVariant = TextSecondary,
    outline = NavyCardBorder,
    outlineVariant = ColorOutlineSubtle,
    error = CrimsonError,
    onError = TextPrimary,
    errorContainer = CrimsonContainer,
    onErrorContainer = CrimsonError
)

val AppShapes = Shapes(
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(24.dp),
    extraLarge = RoundedCornerShape(32.dp)
)

@Composable
fun CodeBreakerTheme(
    content: @Composable () -> Unit
) {
    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
        MaterialTheme(
            colorScheme = CodeBreakerDarkScheme,
            typography = AppTypography,
            shapes = AppShapes,
            content = content
        )
    }
}
