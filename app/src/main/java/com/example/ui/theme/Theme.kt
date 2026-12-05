package com.example.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

private val KaznuLightColorScheme = lightColorScheme(
    primary = KaznuNavy,
    onPrimary = KaznuWhite,
    primaryContainer = KaznuBlueSoft,
    onPrimaryContainer = KaznuNavyDark,
    secondary = KaznuGold,
    onSecondary = KaznuNavyDark,
    secondaryContainer = KaznuGoldSoft,
    onSecondaryContainer = KaznuGoldDark,
    tertiary = KaznuRoyalBlue,
    onTertiary = KaznuWhite,
    background = KaznuBackground,
    onBackground = KaznuTextPrimary,
    surface = KaznuWhite,
    onSurface = KaznuTextPrimary,
    surfaceVariant = KaznuSurfaceVariant,
    onSurfaceVariant = KaznuTextSecondary,
    outline = KaznuOutline,
    error = StatusDanger,
    onError = KaznuWhite,
    errorContainer = StatusDangerBg,
    onErrorContainer = StatusDanger
)

private val KaznuDarkColorScheme = darkColorScheme(
    primary = Color(0xFF7CB4F0),
    onPrimary = KaznuNavyDark,
    primaryContainer = KaznuRoyalBlue,
    onPrimaryContainer = KaznuWhite,
    secondary = KaznuGold,
    onSecondary = KaznuNavyDark,
    secondaryContainer = Color(0xFF47370A),
    onSecondaryContainer = KaznuGoldSoft,
    tertiary = Color(0xFF9AC5F4),
    onTertiary = KaznuNavyDark,
    background = KaznuDarkBg,
    onBackground = KaznuDarkText,
    surface = KaznuDarkSurface,
    onSurface = KaznuDarkText,
    surfaceVariant = KaznuDarkSurfaceVariant,
    onSurfaceVariant = Color(0xFFB3C2D9),
    outline = Color(0xFF334766),
    error = Color(0xFFFFB4AB),
    onError = Color(0xFF690005)
)

val KaizenShapes = Shapes(
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(22.dp),
    extraLarge = RoundedCornerShape(28.dp)
)

@Composable
fun KaizenHubTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) KaznuDarkColorScheme else KaznuLightColorScheme
    MaterialTheme(
        colorScheme = colorScheme,
        typography = KaizenTypography,
        shapes = KaizenShapes,
        content = content
    )
}
