package com.noema.launcher.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp

object NoemaColors {
    val Background = Color(0xFF0A0D10)
    val Surface = Color(0xFF12171D)
    val SurfaceElevated = Color(0xFF182028)
    val Border = Color(0xFF26303B)
    val TextPrimary = Color(0xFFE6EDF3)
    val TextSecondary = Color(0xFF8B98A5)
    val ObserveAmber = Color(0xFFF59E0B)
    val ThinkCyan = Color(0xFF38BDF8)
    val PredictEmerald = Color(0xFF34D399)
    val AlertRose = Color(0xFFFB7185)
}

private val NoemaDarkScheme = darkColorScheme(
    primary = NoemaColors.ObserveAmber,
    secondary = NoemaColors.ThinkCyan,
    tertiary = NoemaColors.PredictEmerald,
    background = NoemaColors.Background,
    surface = NoemaColors.Surface,
    onBackground = NoemaColors.TextPrimary,
    onSurface = NoemaColors.TextPrimary,
    error = NoemaColors.AlertRose
)

private val NoemaTypography = Typography(
    headlineSmall = TextStyle(
        fontFamily = FontFamily.Monospace,
        fontWeight = FontWeight.Bold,
        fontSize = 20.sp,
        letterSpacing = 2.sp,
        color = NoemaColors.TextPrimary
    ),
    titleMedium = TextStyle(
        fontFamily = FontFamily.Monospace,
        fontWeight = FontWeight.SemiBold,
        fontSize = 14.sp,
        letterSpacing = 1.sp,
        color = NoemaColors.TextPrimary
    ),
    bodyMedium = TextStyle(
        fontFamily = FontFamily.Monospace,
        fontWeight = FontWeight.Normal,
        fontSize = 13.sp,
        lineHeight = 19.sp,
        color = NoemaColors.TextPrimary
    ),
    labelSmall = TextStyle(
        fontFamily = FontFamily.Monospace,
        fontWeight = FontWeight.Medium,
        fontSize = 10.sp,
        letterSpacing = 1.2.sp,
        color = NoemaColors.TextSecondary
    )
)

@Composable
fun NoemaTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = NoemaDarkScheme,
        typography = NoemaTypography,
        content = content
    )
}
