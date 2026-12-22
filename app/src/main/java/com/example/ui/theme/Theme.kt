package com.example.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

@Immutable
data class FootDirectColors(
    val live: Color,
    val liveContainer: Color,
    val cardYellow: Color,
    val cardYellowContainer: Color,
    val champions: Color,
    val europa: Color,
    val conference: Color,
    val relegation: Color,
    val hairline: Color,
    val elevatedCard: Color,
    val isDark: Boolean,
)

private val DarkExtendedColors = FootDirectColors(
    live = LiveCoral,
    liveContainer = LiveCoralContainer,
    cardYellow = CardAmber,
    cardYellowContainer = CardAmberSoft,
    champions = ChampionsBlue,
    europa = EuropaOrange,
    conference = ConferenceTeal,
    relegation = RelegationRed,
    hairline = HairlineDark,
    elevatedCard = CarbonElevated,
    isDark = true,
)

private val LightExtendedColors = FootDirectColors(
    live = LiveCoral,
    liveContainer = LiveCoralLightContainer,
    cardYellow = Color(0xFFC98600),
    cardYellowContainer = Color(0xFFFFF2CF),
    champions = Color(0xFF1368E0),
    europa = Color(0xFFE0651A),
    conference = Color(0xFF0A8F87),
    relegation = Color(0xFFD12440),
    hairline = HairlineLight,
    elevatedCard = SoftGrayElevated,
    isDark = false,
)

val LocalFootDirectColors = staticCompositionLocalOf { DarkExtendedColors }

private val DarkColorScheme = darkColorScheme(
    primary = PitchEmerald,
    onPrimary = OnPitchEmerald,
    primaryContainer = PitchEmeraldContainer,
    onPrimaryContainer = PitchEmerald,
    secondary = ChampionsBlue,
    onSecondary = Color.White,
    tertiary = CardAmber,
    onTertiary = Color(0xFF1E1600),
    background = ObsidianCanvas,
    onBackground = InkLight,
    surface = CarbonSurface,
    onSurface = InkLight,
    surfaceVariant = CarbonElevated,
    onSurfaceVariant = InkMutedDark,
    surfaceContainerLowest = ObsidianCanvas,
    surfaceContainerLow = CarbonSurface,
    surfaceContainer = CarbonElevated,
    surfaceContainerHigh = CarbonHigh,
    surfaceContainerHighest = Color(0xFF283645),
    outline = HairlineDark,
    outlineVariant = Color(0xFF1B2530),
    error = LiveCoral,
    onError = Color.White,
)

private val LightColorScheme = lightColorScheme(
    primary = EmeraldDayPrimary,
    onPrimary = Color.White,
    primaryContainer = EmeraldDayContainer,
    onPrimaryContainer = Color(0xFF003B1D),
    secondary = Color(0xFF1368E0),
    onSecondary = Color.White,
    tertiary = Color(0xFFC98600),
    onTertiary = Color.White,
    background = PorcelainCanvas,
    onBackground = InkDark,
    surface = PureWhiteSurface,
    onSurface = InkDark,
    surfaceVariant = SoftGrayElevated,
    onSurfaceVariant = InkMutedLight,
    surfaceContainerLowest = PureWhiteSurface,
    surfaceContainerLow = PorcelainCanvas,
    surfaceContainer = SoftGrayElevated,
    surfaceContainerHigh = Color(0xFFE0E8EF),
    surfaceContainerHighest = Color(0xFFD5DFE8),
    outline = HairlineLight,
    outlineVariant = Color(0xFFE6EDF3),
    error = Color(0xFFD12440),
    onError = Color.White,
)

private val AppShapes = Shapes(
    extraSmall = RoundedCornerShape(6.dp),
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(14.dp),
    large = RoundedCornerShape(20.dp),
    extraLarge = RoundedCornerShape(28.dp),
)

@Composable
fun FootDirectTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit,
) {
    val colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme
    val extended = if (darkTheme) DarkExtendedColors else LightExtendedColors

    CompositionLocalProvider(LocalFootDirectColors provides extended) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = AppTypography,
            shapes = AppShapes,
            content = content
        )
    }
}

object FootDirectThemeTokens {
    val colors: FootDirectColors
        @Composable get() = LocalFootDirectColors.current
}
