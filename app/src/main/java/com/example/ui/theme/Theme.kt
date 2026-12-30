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

enum class AppThemeMode(
    val id: String,
    val label: String
) {
    SYSTEM("system", "System"),
    LIGHT("light", "Light"),
    DARK("dark", "Dark");

    companion object {
        fun fromId(id: String?): AppThemeMode =
            entries.firstOrNull { it.id.equals(id, ignoreCase = true) } ?: SYSTEM
    }
}

@Immutable
data class MiranolSemanticColors(
    val isDark: Boolean,
    val blueSoft: Color,
    val blueFg: Color,
    val greenSoft: Color,
    val greenFg: Color,
    val amberSoft: Color,
    val amberFg: Color,
    val coralSoft: Color,
    val coralFg: Color,
    val tealSoft: Color,
    val tealFg: Color,
    val plumSoft: Color,
    val plumFg: Color,
    val successSoft: Color,
    val successFg: Color,
    val warningSoft: Color,
    val warningFg: Color,
    val errorSoft: Color,
    val errorFg: Color,
    val cloudSoft: Color,
    val cloudFg: Color
)

private val LightSemanticColors = MiranolSemanticColors(
    isDark = false,
    blueSoft = BrandBlueSoft,
    blueFg = BrandBlue,
    greenSoft = BrandGreenSoft,
    greenFg = BrandGreen,
    amberSoft = BrandAmberSoft,
    amberFg = Color(0xFF92400E),
    coralSoft = BrandCoralSoft,
    coralFg = BrandCoral,
    tealSoft = BrandTealSoft,
    tealFg = BrandTeal,
    plumSoft = BrandPlumSoft,
    plumFg = BrandPlum,
    successSoft = CorrectGreenSoft,
    successFg = CorrectGreen,
    warningSoft = TryAgainAmberSoft,
    warningFg = TryAgainAmber,
    errorSoft = ErrorRedSoft,
    errorFg = ErrorRed,
    cloudSoft = CloudBlueSoft,
    cloudFg = CloudBlue
)

private val DarkSemanticColors = MiranolSemanticColors(
    isDark = true,
    blueSoft = DarkBlueSoft,
    blueFg = DarkBlueAccent,
    greenSoft = DarkGreenSoft,
    greenFg = DarkGreenAccent,
    amberSoft = DarkAmberSoft,
    amberFg = DarkAmberAccent,
    coralSoft = DarkCoralSoft,
    coralFg = DarkCoralAccent,
    tealSoft = DarkTealSoft,
    tealFg = DarkTealAccent,
    plumSoft = DarkPlumSoft,
    plumFg = DarkPlumAccent,
    successSoft = DarkGreenSoft,
    successFg = DarkGreenAccent,
    warningSoft = DarkAmberSoft,
    warningFg = DarkAmberAccent,
    errorSoft = DarkErrorSoft,
    errorFg = DarkErrorAccent,
    cloudSoft = DarkCloudSoft,
    cloudFg = DarkCloudAccent
)

val LocalMiranolColors = staticCompositionLocalOf { LightSemanticColors }

private val MiranolLightColorScheme = lightColorScheme(
    primary = BrandBlue,
    onPrimary = Color.White,
    primaryContainer = BrandBlueSoft,
    onPrimaryContainer = BrandBlue,
    secondary = BrandGreen,
    onSecondary = Color.White,
    secondaryContainer = BrandGreenSoft,
    onSecondaryContainer = BrandGreen,
    tertiary = BrandAmber,
    onTertiary = Color.White,
    tertiaryContainer = BrandAmberSoft,
    onTertiaryContainer = TryAgainAmber,
    background = CreamBackground,
    onBackground = InkDark,
    surface = CardWhite,
    onSurface = InkDark,
    surfaceVariant = CreamSurface,
    onSurfaceVariant = InkMuted,
    outline = WarmOutline,
    outlineVariant = WarmDivider,
    error = ErrorRed,
    onError = Color.White,
    errorContainer = ErrorRedSoft,
    onErrorContainer = ErrorRed
)

private val MiranolDarkColorScheme = darkColorScheme(
    primary = DarkBlueAccent,
    onPrimary = Color(0xFF0A1F44),
    primaryContainer = DarkBlueSoft,
    onPrimaryContainer = Color(0xFFDBEAFE),
    secondary = DarkGreenAccent,
    onSecondary = Color(0xFF042F22),
    secondaryContainer = DarkGreenSoft,
    onSecondaryContainer = Color(0xFFD1FAE5),
    tertiary = DarkAmberAccent,
    onTertiary = Color(0xFF3A2400),
    tertiaryContainer = DarkAmberSoft,
    onTertiaryContainer = Color(0xFFFEF3C7),
    background = DarkBackground,
    onBackground = DarkInk,
    surface = DarkSurface,
    onSurface = DarkInk,
    surfaceVariant = DarkSurfaceElevated,
    onSurfaceVariant = DarkInkMuted,
    outline = DarkOutline,
    outlineVariant = DarkSurfaceElevated,
    error = DarkErrorAccent,
    onError = Color(0xFF450A0A),
    errorContainer = DarkErrorSoft,
    onErrorContainer = Color(0xFFFECACA)
)

val MiranolShapes = Shapes(
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(22.dp),
    extraLarge = RoundedCornerShape(28.dp)
)

object MiranolThemeTokens {
    val colors: MiranolSemanticColors
        @Composable get() = LocalMiranolColors.current
}

@Composable
fun MiranolTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) MiranolDarkColorScheme else MiranolLightColorScheme
    val semanticColors = if (darkTheme) DarkSemanticColors else LightSemanticColors
    CompositionLocalProvider(LocalMiranolColors provides semanticColors) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = MiranolTypography,
            shapes = MiranolShapes,
            content = content
        )
    }
}
