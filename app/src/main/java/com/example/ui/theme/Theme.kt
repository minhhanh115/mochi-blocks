package com.example.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable

private val MochiDarkPastelColorScheme = darkColorScheme(
    primary = MochiBerryAccent,
    onPrimary = MochiOnAccentText,
    primaryContainer = MochiCardTinted,
    onPrimaryContainer = MochiBerryBright,
    secondary = MochiMintAccent,
    onSecondary = MochiOnAccentText,
    secondaryContainer = MochiCardTinted,
    onSecondaryContainer = MochiMintLight,
    tertiary = MochiLavenderAccent,
    onTertiary = MochiOnAccentText,
    tertiaryContainer = MochiCardTinted,
    onTertiaryContainer = MochiLavenderLight,
    background = MochiDarkTop,
    onBackground = MochiPrimaryText,
    surface = MochiCardSurface,
    onSurface = MochiPrimaryText,
    surfaceVariant = MochiBoardFrame,
    onSurfaceVariant = MochiMutedText,
    outline = MochiHairline,
    outlineVariant = MochiCellBorder,
    error = MochiWarningCoral,
    onError = MochiOnAccentText
)

@Composable
fun MochiBlocksTheme(
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = MochiDarkPastelColorScheme,
        typography = Typography,
        content = content
    )
}
