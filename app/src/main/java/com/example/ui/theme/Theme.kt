package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.dp

private val PibLightColorScheme = lightColorScheme(
    primary = PrimaryPurple,
    onPrimary = PureWhite,
    primaryContainer = Lavender,
    onPrimaryContainer = DarkPurple,
    secondary = PibGold,
    onSecondary = Charcoal,
    secondaryContainer = GoldContainer,
    onSecondaryContainer = OnGoldContainer,
    tertiary = DarkPurple,
    onTertiary = PureWhite,
    background = LightBackground,
    onBackground = Charcoal,
    surface = PureWhite,
    onSurface = Charcoal,
    surfaceVariant = LavenderSurfaceVariant,
    onSurfaceVariant = SecondaryText,
    outline = SoftLavenderBorder,
    outlineVariant = Lavender,
    error = ErrorRed,
    onError = PureWhite,
    errorContainer = ErrorContainer
)

private val PibDarkColorScheme = darkColorScheme(
    primary = LightPurpleAccent,
    onPrimary = DarkPurple,
    primaryContainer = DarkPurple,
    onPrimaryContainer = Lavender,
    secondary = PibGold,
    onSecondary = Charcoal,
    secondaryContainer = OnGoldContainer,
    onSecondaryContainer = GoldContainer,
    tertiary = PrimaryPurple,
    onTertiary = PureWhite,
    background = DarkBackground,
    onBackground = PureWhite,
    surface = DarkSurface,
    onSurface = PureWhite,
    surfaceVariant = DarkSurfaceVariant,
    onSurfaceVariant = ColorTokens.DarkSecondaryText,
    outline = DarkSurfaceVariant,
    error = ErrorRed,
    onError = PureWhite
)

private object ColorTokens {
    val DarkSecondaryText = androidx.compose.ui.graphics.Color(0xFFB5AECE)
}

val PibShapes = Shapes(
    extraSmall = RoundedCornerShape(8.dp),
    small = RoundedCornerShape(12.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(22.dp),
    extraLarge = RoundedCornerShape(28.dp)
)

@Composable
fun PIBMarketTheme(
    darkTheme: Boolean = false,
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) PibDarkColorScheme else PibLightColorScheme
    MaterialTheme(
        colorScheme = colorScheme,
        typography = PibTypography,
        shapes = PibShapes,
        content = content
    )
}
