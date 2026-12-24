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
import com.example.domain.model.AnimationMode
import com.example.domain.model.AppThemeMode

@Immutable
data class DivyaSemanticColors(
    val isDark: Boolean,
    val background: Color,
    val cardSurface: Color,
    val secondarySurface: Color,
    val softBorder: Color,
    val goldBorder: Color,
    val saffron: Color,
    val templeGold: Color,
    val goldHighlightText: Color,
    val primaryText: Color,
    val mutedText: Color,
    val saffronSoftBg: Color,
    val goldSoftBg: Color,
    val auspicious: Color,
    val auspiciousBg: Color,
    val warning: Color,
    val warningBg: Color,
    val crimson: Color,
    val crimsonBg: Color
)

private val LightDivyaColors = DivyaSemanticColors(
    isDark = false,
    background = WarmIvoryBg,
    cardSurface = PureWhiteCard,
    secondarySurface = SecondaryCream,
    softBorder = SoftBorder,
    goldBorder = TempleGold.copy(alpha = 0.55f),
    saffron = SaffronPrimary,
    templeGold = TempleGold,
    goldHighlightText = TempleGoldContrast,
    primaryText = DeepCharcoalText,
    mutedText = MutedText,
    saffronSoftBg = SaffronSoftLight,
    goldSoftBg = GoldSoftLight,
    auspicious = AuspiciousGreenLight,
    auspiciousBg = AuspiciousBgLight,
    warning = WarningAmberLight,
    warningBg = WarningBgLight,
    crimson = RahuCrimsonLight,
    crimsonBg = RahuBgLight
)

private val DarkDivyaColors = DivyaSemanticColors(
    isDark = true,
    background = DarkBackground,
    cardSurface = DarkCard,
    secondarySurface = DarkSecondarySurface,
    softBorder = DarkSoftBorder,
    goldBorder = TempleGold.copy(alpha = 0.55f),
    saffron = SaffronPrimary,
    templeGold = TempleGold,
    goldHighlightText = TempleGold,
    primaryText = DarkText,
    mutedText = DarkMutedText,
    saffronSoftBg = SaffronSoftDark,
    goldSoftBg = GoldSoftDark,
    auspicious = AuspiciousGreenDark,
    auspiciousBg = AuspiciousBgDark,
    warning = WarningAmberDark,
    warningBg = WarningBgDark,
    crimson = RahuCrimsonDark,
    crimsonBg = RahuBgDark
)

val LocalDivyaColors = staticCompositionLocalOf { LightDivyaColors }

val MaterialTheme.divyaColors: DivyaSemanticColors
    @Composable
    get() = LocalDivyaColors.current

private val SaffronDivineLightScheme = lightColorScheme(
    primary = SaffronPrimary,
    onPrimary = Color.White,
    primaryContainer = SecondaryCream,
    onPrimaryContainer = DeepCharcoalText,
    secondary = TempleGold,
    onSecondary = DeepCharcoalText,
    secondaryContainer = GoldSoftLight,
    onSecondaryContainer = DeepCharcoalText,
    tertiary = TempleGoldContrast,
    onTertiary = Color.White,
    background = WarmIvoryBg,
    onBackground = DeepCharcoalText,
    surface = PureWhiteCard,
    onSurface = DeepCharcoalText,
    surfaceVariant = SecondaryCream,
    onSurfaceVariant = MutedText,
    surfaceContainerLowest = PureWhiteCard,
    surfaceContainerLow = WarmIvoryBg,
    surfaceContainer = PureWhiteCard,
    surfaceContainerHigh = SecondaryCream,
    surfaceContainerHighest = SecondaryCream,
    outline = SoftBorder,
    outlineVariant = TempleGold.copy(alpha = 0.45f),
    error = RahuCrimsonLight,
    onError = Color.White
)

private val SaffronDivineDarkScheme = darkColorScheme(
    primary = SaffronPrimary,
    onPrimary = Color.White,
    primaryContainer = DarkSecondarySurface,
    onPrimaryContainer = DarkText,
    secondary = TempleGold,
    onSecondary = DarkBackground,
    secondaryContainer = GoldSoftDark,
    onSecondaryContainer = TempleGold,
    tertiary = TempleGold,
    onTertiary = DarkBackground,
    background = DarkBackground,
    onBackground = DarkText,
    surface = DarkCard,
    onSurface = DarkText,
    surfaceVariant = DarkSecondarySurface,
    onSurfaceVariant = DarkMutedText,
    surfaceContainerLowest = DarkBackground,
    surfaceContainerLow = DarkCard,
    surfaceContainer = DarkCard,
    surfaceContainerHigh = DarkSecondarySurface,
    surfaceContainerHighest = DarkSecondarySurface,
    outline = DarkSoftBorder,
    outlineVariant = TempleGold.copy(alpha = 0.45f),
    error = RahuCrimsonDark,
    onError = DarkBackground
)

val DivyaShapes = Shapes(
    extraSmall = RoundedCornerShape(10.dp),
    small = RoundedCornerShape(14.dp),
    medium = RoundedCornerShape(18.dp),
    large = RoundedCornerShape(22.dp),
    extraLarge = RoundedCornerShape(28.dp)
)

@Composable
fun DivyaPanchangTheme(
    themeMode: AppThemeMode = AppThemeMode.LIGHT,
    animationMode: AnimationMode = AnimationMode.FULL,
    content: @Composable () -> Unit
) {
    val isDark = when (themeMode) {
        AppThemeMode.LIGHT -> false
        AppThemeMode.DARK -> true
        AppThemeMode.SYSTEM -> isSystemInDarkTheme()
    }
    val divyaColors = if (isDark) DarkDivyaColors else LightDivyaColors
    val colorScheme = if (isDark) SaffronDivineDarkScheme else SaffronDivineLightScheme

    CompositionLocalProvider(
        LocalDivyaColors provides divyaColors,
        LocalAnimationMode provides animationMode
    ) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = DivyaTypography,
            shapes = DivyaShapes,
            content = content
        )
    }
}
