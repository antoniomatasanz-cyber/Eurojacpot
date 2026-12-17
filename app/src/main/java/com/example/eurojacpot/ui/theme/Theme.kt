package com.example.eurojacpot.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val FuturisticLotteryScheme = darkColorScheme(
    primary = GoldPrimary,
    onPrimary = OnGold,
    primaryContainer = GoldContainer,
    onPrimaryContainer = OnGoldContainer,
    secondary = CyanTertiary,
    onSecondary = OnCyan,
    secondaryContainer = CyanContainer,
    onSecondaryContainer = OnCyanContainer,
    tertiary = CyanTertiary,
    onTertiary = OnCyan,
    tertiaryContainer = CyanContainer,
    onTertiaryContainer = OnCyanContainer,
    background = NightBackground,
    onBackground = IceText,
    surface = NightSurface,
    onSurface = IceText,
    surfaceVariant = NightSurfaceVariant,
    onSurfaceVariant = MutedText,
    outline = NightOutline,
    outlineVariant = NightOutline.copy(alpha = 0.5f),
    error = Color(0xFFFF5370),
    onError = Color(0xFF1A0005),
    errorContainer = Color(0xFF4A1024),
    onErrorContainer = Color(0xFFFFB4C0)
)

/**
 * Fixed dark, futuristic lottery theme (gold + cyan over deep navy).
 * Intentionally ignores the system light/dark setting so the app keeps
 * its own identity across devices (dynamic color is not used).
 */
@Composable
fun EurojacpotTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = FuturisticLotteryScheme,
        typography = Typography,
        content = content
    )
}
