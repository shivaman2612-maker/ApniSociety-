package com.example.ui.theme

import android.app.Activity
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalView
import androidx.core.view.WindowCompat

@Immutable
data class SocietyExtendedColors(
    val isDark: Boolean,
    val successContainer: Color,
    val onSuccessContainer: Color,
    val successSolid: Color,
    val warningContainer: Color,
    val onWarningContainer: Color,
    val warningSolid: Color,
    val dangerContainer: Color,
    val onDangerContainer: Color,
    val mutedText: Color,
    val heroCard: Color,
    val heroCardAlt: Color,
)

private val LightExtended = SocietyExtendedColors(
    isDark = false,
    successContainer = EmeraldContainer,
    onSuccessContainer = OnEmeraldContainer,
    successSolid = EmeraldSecondaryDark,
    warningContainer = SaffronContainer,
    onWarningContainer = OnSaffronContainer,
    warningSolid = SaffronWarning,
    dangerContainer = CoralErrorContainer,
    onDangerContainer = OnCoralErrorContainer,
    mutedText = TextMutedSlate,
    heroCard = HeroNavyCard,
    heroCardAlt = HeroNavyCardHighlight,
)

private val DarkExtended = SocietyExtendedColors(
    isDark = true,
    successContainer = DarkSecondaryContainer,
    onSuccessContainer = DarkOnSecondaryContainer,
    successSolid = DarkSecondary,
    warningContainer = DarkTertiaryContainer,
    onWarningContainer = DarkOnTertiaryContainer,
    warningSolid = DarkTertiary,
    dangerContainer = DarkErrorContainer,
    onDangerContainer = DarkOnErrorContainer,
    mutedText = DarkTextSecondary,
    heroCard = Color(0xFF14274A),
    heroCardAlt = Color(0xFF1D3663),
)

val LocalSocietyColors = staticCompositionLocalOf { LightExtended }

object SocietyTheme {
    val colors: SocietyExtendedColors
        @Composable
        @ReadOnlyComposable
        get() = LocalSocietyColors.current
}

private val ApniSocietyLightColorScheme = lightColorScheme(
    primary = NavyPrimary,
    onPrimary = OnNavyPrimary,
    primaryContainer = NavyContainer,
    onPrimaryContainer = OnNavyContainer,
    secondary = EmeraldSecondary,
    onSecondary = OnEmeraldSecondary,
    secondaryContainer = EmeraldContainer,
    onSecondaryContainer = OnEmeraldContainer,
    tertiary = SaffronWarning,
    onTertiary = OnSaffronWarning,
    tertiaryContainer = SaffronContainer,
    onTertiaryContainer = OnSaffronContainer,
    error = CoralError,
    onError = OnCoralError,
    errorContainer = CoralErrorContainer,
    onErrorContainer = OnCoralErrorContainer,
    background = CreamSurface,
    onBackground = TextPrimaryNavy,
    surface = CreamSurface,
    onSurface = TextPrimaryNavy,
    surfaceVariant = CreamSurfaceLow,
    onSurfaceVariant = TextSecondarySlate,
    surfaceContainerLowest = PureCardSurface,
    surfaceContainerLow = CreamSurfaceLow,
    surfaceContainer = PureCardSurface,
    surfaceContainerHigh = CreamSurfaceHigh,
    surfaceContainerHighest = CreamSurfaceHigh,
    outline = OutlineGray,
    outlineVariant = OutlineCreamVariant,
)

private val ApniSocietyDarkColorScheme = darkColorScheme(
    primary = DarkPrimary,
    onPrimary = DarkOnPrimary,
    primaryContainer = DarkPrimaryContainer,
    onPrimaryContainer = DarkOnPrimaryContainer,
    secondary = DarkSecondary,
    onSecondary = DarkOnSecondary,
    secondaryContainer = DarkSecondaryContainer,
    onSecondaryContainer = DarkOnSecondaryContainer,
    tertiary = DarkTertiary,
    onTertiary = DarkOnTertiary,
    tertiaryContainer = DarkTertiaryContainer,
    onTertiaryContainer = DarkOnTertiaryContainer,
    error = DarkError,
    onError = Color(0xFF2B0A0A),
    errorContainer = DarkErrorContainer,
    onErrorContainer = DarkOnErrorContainer,
    background = DarkBackground,
    onBackground = DarkTextPrimary,
    surface = DarkBackground,
    onSurface = DarkTextPrimary,
    surfaceVariant = DarkSurfaceLow,
    onSurfaceVariant = DarkTextSecondary,
    surfaceContainerLowest = DarkCardSurface,
    surfaceContainerLow = DarkSurfaceLow,
    surfaceContainer = DarkCardSurface,
    surfaceContainerHigh = DarkSurfaceHigh,
    surfaceContainerHighest = DarkSurfaceHigh,
    outline = DarkOutline,
    outlineVariant = DarkOutline,
)

@Composable
fun ApniSocietyTheme(
    darkTheme: Boolean = false,
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) ApniSocietyDarkColorScheme else ApniSocietyLightColorScheme
    val extended = if (darkTheme) DarkExtended else LightExtended

    val view = LocalView.current
    if (!view.isInEditMode) {
        SideEffect {
            val window = (view.context as? Activity)?.window ?: return@SideEffect
            WindowCompat.getInsetsController(window, view).apply {
                isAppearanceLightStatusBars = !darkTheme
                isAppearanceLightNavigationBars = !darkTheme
            }
        }
    }

    CompositionLocalProvider(LocalSocietyColors provides extended) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = ApniSocietyTypography,
            shapes = ApniSocietyShapes,
            content = content
        )
    }
}
