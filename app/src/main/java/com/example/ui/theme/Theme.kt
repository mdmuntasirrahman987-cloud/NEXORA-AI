package com.example.ui.theme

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
data class NexoraExtendedColors(
    val glassSurface: Color,
    val glassBorder: Color,
    val codeBackground: Color,
    val statusHealthy: Color,
    val statusWarning: Color,
    val statusError: Color
)

private val DarkExtendedColors = NexoraExtendedColors(
    glassSurface = GlassSurfaceDark,
    glassBorder = GlassBorderDark,
    codeBackground = CodeBackgroundDark,
    statusHealthy = StatusHealthy,
    statusWarning = StatusWarning,
    statusError = StatusError
)

private val LightExtendedColors = NexoraExtendedColors(
    glassSurface = GlassSurfaceLight,
    glassBorder = GlassBorderLight,
    codeBackground = CodeBackgroundLight,
    statusHealthy = Color(0xFF059669),
    statusWarning = Color(0xFFD97706),
    statusError = Color(0xFFDC2626)
)

val LocalNexoraColors = staticCompositionLocalOf { DarkExtendedColors }

private val NexoraDarkColorScheme = darkColorScheme(
    primary = ElectricBlueLight,
    onPrimary = Color(0xFF06132E),
    primaryContainer = Color(0xFF1B336B),
    onPrimaryContainer = Color(0xFFDCE7FF),
    secondary = CyberCyan,
    onSecondary = Color(0xFF032329),
    secondaryContainer = Color(0xFF103744),
    onSecondaryContainer = Color(0xFFCFFAFE),
    tertiary = CyberVioletLight,
    onTertiary = Color(0xFF1F0D4A),
    tertiaryContainer = Color(0xFF332066),
    onTertiaryContainer = Color(0xFFEDE9FE),
    background = NexoraObsidian,
    onBackground = TextPrimaryDark,
    surface = NexoraCharcoal,
    onSurface = TextPrimaryDark,
    surfaceVariant = NexoraSlateElevated,
    onSurfaceVariant = TextSecondaryDark,
    surfaceContainerHigh = NexoraSlateHigh,
    outline = OutlineDark,
    outlineVariant = Color(0xFF1E263B),
    error = StatusError,
    onError = Color.White
)

private val NexoraLightColorScheme = lightColorScheme(
    primary = ElectricBlueDark,
    onPrimary = Color.White,
    primaryContainer = Color(0xFFDBEAFE),
    onPrimaryContainer = Color(0xFF1E3A8A),
    secondary = CyberCyanDark,
    onSecondary = Color.White,
    secondaryContainer = Color(0xFFCFFAFE),
    onSecondaryContainer = Color(0xFF164E63),
    tertiary = CyberVioletDark,
    onTertiary = Color.White,
    tertiaryContainer = Color(0xFFEDE9FE),
    onTertiaryContainer = Color(0xFF4C1D95),
    background = NexoraLightBg,
    onBackground = TextPrimaryLight,
    surface = NexoraLightSurface,
    onSurface = TextPrimaryLight,
    surfaceVariant = NexoraLightSurfaceVariant,
    onSurfaceVariant = TextSecondaryLight,
    surfaceContainerHigh = Color(0xFFE2E8F0),
    outline = OutlineLight,
    outlineVariant = Color(0xFFE2E8F0),
    error = Color(0xFFDC2626),
    onError = Color.White
)

private val NexoraShapes = Shapes(
    extraSmall = RoundedCornerShape(6.dp),
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(22.dp),
    extraLarge = RoundedCornerShape(28.dp)
)

@Composable
fun NexoraTheme(
    darkTheme: Boolean = true,
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) NexoraDarkColorScheme else NexoraLightColorScheme
    val extendedColors = if (darkTheme) DarkExtendedColors else LightExtendedColors

    CompositionLocalProvider(LocalNexoraColors provides extendedColors) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = NexoraTypography,
            shapes = NexoraShapes,
            content = content
        )
    }
}
