package com.silver.calculator.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color

@Immutable
data class SilverPalette(
    val backgroundTop: Color,
    val backgroundBottom: Color,
    val displaySurface: Color,
    val displayBorder: Color,
    val numberKey: Color,
    val numberKeyText: Color,
    val functionKey: Color,
    val functionKeyText: Color,
    val operatorKey: Color,
    val operatorKeyText: Color,
    val equalsKey: Color,
    val equalsKeyText: Color,
    val subtleText: Color,
    val accentSilver: Color
)

private val DarkPalette = SilverPalette(
    backgroundTop = Color(0xFF0D1117),
    backgroundBottom = Color(0xFF151B24),
    displaySurface = Color(0xFF1A212C),
    displayBorder = Color(0xFF2D3748),
    numberKey = Color(0xFF1F2733),
    numberKeyText = Color(0xFFF1F5F9),
    functionKey = Color(0xFF2B3545),
    functionKeyText = Color(0xFFE2E8F0),
    operatorKey = Color(0xFF223347),
    operatorKeyText = Color(0xFF7DD3FC),
    equalsKey = Color(0xFF38BDF8),
    equalsKeyText = Color(0xFF082F49),
    subtleText = Color(0xFF94A3B8),
    accentSilver = Color(0xFFCBD5E1)
)

private val LightPalette = SilverPalette(
    backgroundTop = Color(0xFFF1F5F9),
    backgroundBottom = Color(0xFFE2E8F0),
    displaySurface = Color(0xFFFFFFFF),
    displayBorder = Color(0xFFCBD5E1),
    numberKey = Color(0xFFFFFFFF),
    numberKeyText = Color(0xFF0F172A),
    functionKey = Color(0xFFDCE3EC),
    functionKeyText = Color(0xFF1E293B),
    operatorKey = Color(0xFFE0F2FE),
    operatorKeyText = Color(0xFF0369A1),
    equalsKey = Color(0xFF0284C7),
    equalsKeyText = Color(0xFFFFFFFF),
    subtleText = Color(0xFF64748B),
    accentSilver = Color(0xFF475569)
)

val LocalSilverPalette = staticCompositionLocalOf { DarkPalette }

private val DarkColorScheme = darkColorScheme(
    primary = Color(0xFF38BDF8),
    background = Color(0xFF0D1117),
    surface = Color(0xFF1A212C),
    onBackground = Color(0xFFF1F5F9),
    onSurface = Color(0xFFF1F5F9)
)

private val LightColorScheme = lightColorScheme(
    primary = Color(0xFF0284C7),
    background = Color(0xFFF1F5F9),
    surface = Color(0xFFFFFFFF),
    onBackground = Color(0xFF0F172A),
    onSurface = Color(0xFF0F172A)
)

@Composable
fun SilverCalculatorTheme(
    darkTheme: Boolean = true,
    content: @Composable () -> Unit
) {
    val palette = if (darkTheme) DarkPalette else LightPalette
    val colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme

    CompositionLocalProvider(LocalSilverPalette provides palette) {
        MaterialTheme(
            colorScheme = colorScheme,
            content = content
        )
    }
}
