package com.example.ui.theme

import android.app.Activity
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.unit.dp
import androidx.core.view.WindowCompat

val LocalRulerPalette = staticCompositionLocalOf { LightRulerPalette }

private val LightColorScheme = lightColorScheme(
    primary = RulerMarkLight,
    onPrimary = RulerMarkInkLight,
    primaryContainer = RulerChipLight,
    onPrimaryContainer = RulerChipInkLight,
    secondary = RulerSegOnLight,
    onSecondary = RulerSegOnInkLight,
    background = RulerYellowBg,
    onBackground = RulerInkLight,
    surface = RulerSurfaceLight,
    onSurface = RulerSurfaceInkLight,
    surfaceVariant = RulerChipLight,
    onSurfaceVariant = RulerInkSoftLight,
    outline = RulerBorderLight,
    outlineVariant = RulerBorderLight.copy(alpha = 0.6f),
)

private val DarkColorScheme = darkColorScheme(
    primary = RulerMarkDark,
    onPrimary = RulerMarkInkDark,
    primaryContainer = RulerChipDark,
    onPrimaryContainer = RulerChipInkDark,
    secondary = RulerSegOnDark,
    onSecondary = RulerSegOnInkDark,
    background = RulerSlateBg,
    onBackground = RulerInkDark,
    surface = RulerSurfaceDark,
    onSurface = RulerSurfaceInkDark,
    surfaceVariant = RulerChipDark,
    onSurfaceVariant = RulerInkSoftDark,
    outline = RulerBorderDark,
    outlineVariant = RulerBorderDark.copy(alpha = 0.6f),
)

val MeterShapes = Shapes(
    small = RoundedCornerShape(8.dp),
    medium = RoundedCornerShape(10.dp),
    large = RoundedCornerShape(16.dp),
    extraLarge = RoundedCornerShape(24.dp),
)

object RulerTheme {
    val palette: RulerPalette
        @Composable
        @ReadOnlyComposable
        get() = LocalRulerPalette.current
}

@Composable
fun MeterA24Theme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit,
) {
    val palette = if (darkTheme) DarkRulerPalette else LightRulerPalette
    val colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme

    val view = LocalView.current
    if (!view.isInEditMode) {
        SideEffect {
            val window = (view.context as? Activity)?.window ?: return@SideEffect
            val insetsController = WindowCompat.getInsetsController(window, view)
            insetsController.isAppearanceLightStatusBars = !darkTheme
            insetsController.isAppearanceLightNavigationBars = !darkTheme
        }
    }

    CompositionLocalProvider(LocalRulerPalette provides palette) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = AppTypography,
            shapes = MeterShapes,
            content = content,
        )
    }
}
