package com.example.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.example.data.local.FontScaleLevel
import com.example.data.local.ThemeMode

private val LightColorScheme = lightColorScheme(
    primary = EmeraldPrimary,
    onPrimary = Color.White,
    primaryContainer = EmeraldContainer,
    onPrimaryContainer = OnEmeraldContainer,
    secondary = GoldSecondary,
    onSecondary = Color.White,
    secondaryContainer = GoldContainer,
    onSecondaryContainer = OnGoldContainer,
    tertiary = TerracottaTertiary,
    onTertiary = Color.White,
    tertiaryContainer = TerracottaContainer,
    background = IvoryBackground,
    onBackground = InkOnLight,
    surface = WarmSurface,
    onSurface = InkOnLight,
    surfaceVariant = WarmSurfaceVariant,
    onSurfaceVariant = InkMutedLight,
    outline = OutlineLight
)

private val DarkColorScheme = darkColorScheme(
    primary = EmeraldDarkPrimary,
    onPrimary = Color(0xFF062519),
    primaryContainer = EmeraldDarkContainer,
    onPrimaryContainer = Color(0xFFC3F5DC),
    secondary = GoldDarkSecondary,
    onSecondary = Color(0xFF2B1E00),
    secondaryContainer = GoldDarkContainer,
    onSecondaryContainer = Color(0xFFFFE5AE),
    tertiary = Color(0xFFF08A7B),
    onTertiary = Color(0xFF3E100A),
    background = ObsidianBackground,
    onBackground = InkOnDark,
    surface = SlateSurface,
    onSurface = InkOnDark,
    surfaceVariant = SlateSurfaceVariant,
    onSurfaceVariant = InkMutedDark,
    outline = OutlineDark
)

private val HighContrastLightScheme = lightColorScheme(
    primary = Color(0xFF004D2C),
    onPrimary = Color.White,
    primaryContainer = Color(0xFFA7F3D0),
    onPrimaryContainer = Color(0xFF001F11),
    secondary = Color(0xFF7A4B00),
    onSecondary = Color.White,
    secondaryContainer = Color(0xFFFFE0A3),
    onSecondaryContainer = Color(0xFF2B1700),
    background = Color.White,
    onBackground = Color.Black,
    surface = Color(0xFFF8F8F8),
    onSurface = Color.Black,
    surfaceVariant = Color(0xFFE6E6E6),
    onSurfaceVariant = Color(0xFF1F1F1F),
    outline = Color.Black
)

private val HighContrastDarkScheme = darkColorScheme(
    primary = Color(0xFF5EEAD4),
    onPrimary = Color.Black,
    primaryContainer = Color(0xFF065F46),
    onPrimaryContainer = Color.White,
    secondary = Color(0xFFFCD34D),
    onSecondary = Color.Black,
    secondaryContainer = Color(0xFF78350F),
    onSecondaryContainer = Color.White,
    background = Color.Black,
    onBackground = Color.White,
    surface = Color(0xFF111111),
    onSurface = Color.White,
    surfaceVariant = Color(0xFF222222),
    onSurfaceVariant = Color(0xFFF0F0F0),
    outline = Color.White
)

val AppShapes = Shapes(
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(22.dp)
)

private fun scaledTypography(base: Typography, factor: Float): Typography {
    if (factor == 1.0f) return base
    return Typography(
        displayLarge = base.displayLarge.copy(fontSize = base.displayLarge.fontSize * factor),
        headlineLarge = base.headlineLarge.copy(fontSize = base.headlineLarge.fontSize * factor),
        headlineMedium = base.headlineMedium.copy(fontSize = base.headlineMedium.fontSize * factor),
        headlineSmall = base.headlineSmall.copy(fontSize = base.headlineSmall.fontSize * factor),
        titleLarge = base.titleLarge.copy(fontSize = base.titleLarge.fontSize * factor),
        titleMedium = base.titleMedium.copy(fontSize = base.titleMedium.fontSize * factor),
        titleSmall = base.titleSmall.copy(fontSize = base.titleSmall.fontSize * factor),
        bodyLarge = base.bodyLarge.copy(fontSize = base.bodyLarge.fontSize * factor),
        bodyMedium = base.bodyMedium.copy(fontSize = base.bodyMedium.fontSize * factor),
        bodySmall = base.bodySmall.copy(fontSize = base.bodySmall.fontSize * factor),
        labelLarge = base.labelLarge.copy(fontSize = base.labelLarge.fontSize * factor),
        labelMedium = base.labelMedium.copy(fontSize = base.labelMedium.fontSize * factor),
        labelSmall = base.labelSmall.copy(fontSize = base.labelSmall.fontSize * factor)
    )
}

@Composable
fun ChessSchoolTheme(
    themeMode: ThemeMode = ThemeMode.SYSTEM,
    highContrastMode: Boolean = false,
    fontScaleLevel: FontScaleLevel = FontScaleLevel.MEDIUM,
    content: @Composable () -> Unit
) {
    val isDark = when (themeMode) {
        ThemeMode.SYSTEM -> isSystemInDarkTheme()
        ThemeMode.LIGHT -> false
        ThemeMode.DARK -> true
    }

    val colorScheme = when {
        highContrastMode && isDark -> HighContrastDarkScheme
        highContrastMode && !isDark -> HighContrastLightScheme
        isDark -> DarkColorScheme
        else -> LightColorScheme
    }

    MaterialTheme(
        colorScheme = colorScheme,
        typography = scaledTypography(AppTypography, fontScaleLevel.scaleFactor),
        shapes = AppShapes,
        content = content
    )
}
