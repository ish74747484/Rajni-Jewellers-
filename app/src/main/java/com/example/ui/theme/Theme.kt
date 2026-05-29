package com.example.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable

private val RoyalLightColorScheme = lightColorScheme(
    primary = GoldHeritage,
    onPrimary = SlateDark,
    primaryContainer = GlassCardWhite,
    onPrimaryContainer = SlateDark,
    secondary = GoldChampagne,
    onSecondary = SlateDark,
    tertiary = RoseGoldHeritage,
    onTertiary = BackgroundCream,
    background = BackgroundCream,
    onBackground = SlateDark,
    surface = GlassCardWhite,
    onSurface = SlateDark,
    surfaceVariant = GlassCardElevated,
    onSurfaceVariant = SlateMuted,
    outline = GoldHeritage,
    outlineVariant = BorderGoldGlow
)

private val RoyalDarkColorScheme = RoyalLightColorScheme

@Composable
fun MyApplicationTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    dynamicColor: Boolean = false, // High contrast brand themed colors preferred
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = RoyalLightColorScheme,
        typography = Typography,
        content = content
    )
}
