package com.example.ui.theme

import android.app.Activity
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.unit.dp
import androidx.core.view.WindowCompat

@Immutable
data class CalculatorPalette(
    val isDark: Boolean,
    val backgroundTop: Color,
    val backgroundBottom: Color,
    val displayCardTop: Color,
    val displayCardBottom: Color,
    val displayBorder: Color,
    val numberKeyTop: Color,
    val numberKeyBottom: Color,
    val numberKeyText: Color,
    val numberKeyBorder: Color,
    val operatorKeyTop: Color,
    val operatorKeyBottom: Color,
    val operatorKeyText: Color,
    val operatorKeyBorder: Color,
    val actionKeyTop: Color,
    val actionKeyBottom: Color,
    val actionKeyText: Color,
    val actionKeyBorder: Color,
    val scientificKeyBg: Color,
    val scientificKeyText: Color,
    val scientificKeyBorder: Color,
    val equalsGradientStart: Color,
    val equalsGradientEnd: Color,
    val equalsText: Color,
    val neonGlow: Color,
    val memoryPillBg: Color,
    val memoryPillText: Color,
    val clearKeyText: Color,
)

private val DarkCalculatorPalette = CalculatorPalette(
    isDark = true,
    backgroundTop = Color(0xFF07070C),
    backgroundBottom = Color(0xFF0E0B1A),
    displayCardTop = Color(0xFF11101D),
    displayCardBottom = Color(0xFF0B0A14),
    displayBorder = Color(0xFF38265E),
    numberKeyTop = Color(0xFF191928),
    numberKeyBottom = Color(0xFF12121E),
    numberKeyText = Color(0xFFF8F7FF),
    numberKeyBorder = Color(0xFF282542),
    operatorKeyTop = Color(0xFF2B1648),
    operatorKeyBottom = Color(0xFF1E1034),
    operatorKeyText = Color(0xFFD8B4FE),
    operatorKeyBorder = Color(0xFF6B21A8),
    actionKeyTop = Color(0xFF211E33),
    actionKeyBottom = Color(0xFF171426),
    actionKeyText = Color(0xFFC4B5FD),
    actionKeyBorder = Color(0xFF3D3466),
    scientificKeyBg = Color(0xFF141222),
    scientificKeyText = Color(0xFFE9D5FF),
    scientificKeyBorder = Color(0xFF36285A),
    equalsGradientStart = Color(0xFF9333EA),
    equalsGradientEnd = Color(0xFFD946EF),
    equalsText = Color(0xFFFFFFFF),
    neonGlow = Color(0xFFA855F7),
    memoryPillBg = Color(0xFF1B1530),
    memoryPillText = Color(0xFFD8B4FE),
    clearKeyText = Color(0xFFFB7185),
)

private val LightCalculatorPalette = CalculatorPalette(
    isDark = false,
    backgroundTop = Color(0xFFF9F7FE),
    backgroundBottom = Color(0xFFF1ECFC),
    displayCardTop = Color(0xFFFFFFFF),
    displayCardBottom = Color(0xFFF7F4FD),
    displayBorder = Color(0xFFDCCDF7),
    numberKeyTop = Color(0xFFFFFFFF),
    numberKeyBottom = Color(0xFFF7F5FC),
    numberKeyText = Color(0xFF18122B),
    numberKeyBorder = Color(0xFFE7DDF8),
    operatorKeyTop = Color(0xFFF2E6FF),
    operatorKeyBottom = Color(0xFFE6D1FF),
    operatorKeyText = Color(0xFF6B21A8),
    operatorKeyBorder = Color(0xFFC084FC),
    actionKeyTop = Color(0xFFEDE8F7),
    actionKeyBottom = Color(0xFFE2DAF2),
    actionKeyText = Color(0xFF4C1D95),
    actionKeyBorder = Color(0xFFD4C4F0),
    scientificKeyBg = Color(0xFFF4EEFD),
    scientificKeyText = Color(0xFF5B21B6),
    scientificKeyBorder = Color(0xFFDDD0F7),
    equalsGradientStart = Color(0xFF7E22CE),
    equalsGradientEnd = Color(0xFFA855F7),
    equalsText = Color(0xFFFFFFFF),
    neonGlow = Color(0xFF9333EA),
    memoryPillBg = Color(0xFFEDE3FC),
    memoryPillText = Color(0xFF6B21A8),
    clearKeyText = Color(0xFFE11D48),
)

val LocalCalculatorPalette = staticCompositionLocalOf { DarkCalculatorPalette }

private val DarkColorScheme = darkColorScheme(
    primary = NeonPurplePrimary,
    onPrimary = Color.White,
    primaryContainer = Color(0xFF3B0764),
    onPrimaryContainer = Color(0xFFF3E8FF),
    secondary = NeonPurpleBright,
    onSecondary = Color(0xFF1D0736),
    secondaryContainer = NeonBlackSurfaceElevated,
    onSecondaryContainer = NeonTextPrimary,
    tertiary = NeonMagentaGlow,
    onTertiary = Color.White,
    background = NeonBlackBg,
    onBackground = NeonTextPrimary,
    surface = NeonBlackSurface,
    onSurface = NeonTextPrimary,
    surfaceVariant = NeonBlackSurfaceElevated,
    onSurfaceVariant = NeonTextSecondary,
    outline = NeonBorderDark,
    error = NeonErrorDark,
    onError = Color.White,
)

private val LightColorScheme = lightColorScheme(
    primary = LightPurplePrimary,
    onPrimary = Color.White,
    primaryContainer = LightPurpleSoft,
    onPrimaryContainer = Color(0xFF3B0764),
    secondary = LightPurpleVibrant,
    onSecondary = Color.White,
    secondaryContainer = LightSurfaceElevated,
    onSecondaryContainer = LightTextPrimary,
    tertiary = LightMagentaAccent,
    onTertiary = Color.White,
    background = LightBg,
    onBackground = LightTextPrimary,
    surface = LightSurface,
    onSurface = LightTextPrimary,
    surfaceVariant = LightSurfaceElevated,
    onSurfaceVariant = LightTextSecondary,
    outline = LightBorder,
    error = LightError,
    onError = Color.White,
)

val AppShapes = Shapes(
    small = RoundedCornerShape(14.dp),
    medium = RoundedCornerShape(20.dp),
    large = RoundedCornerShape(28.dp),
    extraLarge = RoundedCornerShape(32.dp),
)

@Composable
fun NavoraCalculatorTheme(
    darkTheme: Boolean,
    content: @Composable () -> Unit,
) {
    val colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme
    val palette = if (darkTheme) DarkCalculatorPalette else LightCalculatorPalette

    val view = LocalView.current
    if (!view.isInEditMode) {
        SideEffect {
            val window = (view.context as? Activity)?.window
            if (window != null) {
                WindowCompat.getInsetsController(window, view).apply {
                    isAppearanceLightStatusBars = !darkTheme
                    isAppearanceLightNavigationBars = !darkTheme
                }
            }
        }
    }

    CompositionLocalProvider(LocalCalculatorPalette provides palette) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = AppTypography,
            shapes = AppShapes,
            content = content,
        )
    }
}
