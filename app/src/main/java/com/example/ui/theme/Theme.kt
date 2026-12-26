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

private val LightColors = lightColorScheme(
    primary = BoomViolet,
    onPrimary = Color.White,
    primaryContainer = BoomVioletLight,
    onPrimaryContainer = BoomVioletDark,
    secondary = BoomCoral,
    onSecondary = Color.White,
    secondaryContainer = BoomCoralLight,
    onSecondaryContainer = BoomCoralDark,
    tertiary = BoomTeal,
    onTertiary = Color.White,
    tertiaryContainer = BoomTealLight,
    onTertiaryContainer = BoomTealDark,
    background = FiestaBackground,
    onBackground = FiestaOnSurface,
    surface = FiestaSurface,
    onSurface = FiestaOnSurface,
    surfaceVariant = FiestaSurfaceVariant,
    onSurfaceVariant = FiestaOnSurfaceVariant,
    outline = FiestaOutline,
    error = BoomCoralDark,
    onError = Color.White,
)

private val DarkColors = darkColorScheme(
    primary = Color(0xFFB18CFF),
    onPrimary = Color(0xFF1F0A4A),
    primaryContainer = BoomVioletDark,
    onPrimaryContainer = BoomVioletLight,
    secondary = Color(0xFFFF7AA2),
    onSecondary = Color(0xFF3E001A),
    secondaryContainer = BoomCoralDark,
    onSecondaryContainer = BoomCoralLight,
    tertiary = Color(0xFF4CEBD4),
    onTertiary = Color(0xFF003730),
    tertiaryContainer = BoomTealDark,
    onTertiaryContainer = BoomTealLight,
    background = StageBackground,
    onBackground = StageOnSurface,
    surface = StageSurface,
    onSurface = StageOnSurface,
    surfaceVariant = StageSurfaceVariant,
    onSurfaceVariant = StageOnSurfaceVariant,
    outline = StageOutline,
    error = Color(0xFFFF7B98),
    onError = Color(0xFF3B0012),
)

val TriviaBoomShapes = Shapes(
    small = RoundedCornerShape(12.dp),
    medium = RoundedCornerShape(20.dp),
    large = RoundedCornerShape(28.dp),
    extraLarge = RoundedCornerShape(36.dp)
)

@Composable
fun TriviaBoomTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) DarkColors else LightColors
    MaterialTheme(
        colorScheme = colorScheme,
        typography = Typography,
        shapes = TriviaBoomShapes,
        content = content
    )
}
