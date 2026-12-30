package com.example.ui.theme

import android.app.Activity
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.SideEffect
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.core.view.WindowCompat

enum class ReadingTheme(val labelFa: String) {
    DAY("روز (کاغذی)"),
    SEPIA("سپیا"),
    NIGHT("شب")
}

private val GanjoorDayColorScheme = lightColorScheme(
    primary = GanjoorDayPrimary,
    onPrimary = GanjoorDayOnPrimary,
    primaryContainer = GanjoorDayPrimaryContainer,
    onPrimaryContainer = GanjoorDayOnPrimaryContainer,
    secondary = GanjoorDaySecondary,
    onSecondary = GanjoorDayOnSecondary,
    secondaryContainer = GanjoorDaySecondaryContainer,
    onSecondaryContainer = GanjoorDayOnSecondaryContainer,
    tertiary = GanjoorDayTertiary,
    background = GanjoorDayBackground,
    onBackground = GanjoorDayText,
    surface = GanjoorDaySurface,
    onSurface = GanjoorDayText,
    surfaceVariant = GanjoorDaySurfaceVariant,
    onSurfaceVariant = GanjoorDayMutedText,
    outline = GanjoorDayOutline,
    outlineVariant = GanjoorDayOutline.copy(alpha = 0.6f)
)

private val GanjoorSepiaColorScheme = lightColorScheme(
    primary = GanjoorSepiaPrimary,
    onPrimary = GanjoorSepiaOnPrimary,
    primaryContainer = GanjoorSepiaPrimaryContainer,
    onPrimaryContainer = GanjoorSepiaOnPrimaryContainer,
    secondary = GanjoorSepiaSecondary,
    onSecondary = GanjoorSepiaOnSecondary,
    secondaryContainer = GanjoorSepiaSecondaryContainer,
    onSecondaryContainer = GanjoorSepiaOnSecondaryContainer,
    tertiary = GanjoorSepiaTertiary,
    background = GanjoorSepiaBackground,
    onBackground = GanjoorSepiaText,
    surface = GanjoorSepiaSurface,
    onSurface = GanjoorSepiaText,
    surfaceVariant = GanjoorSepiaSurfaceVariant,
    onSurfaceVariant = GanjoorSepiaMutedText,
    outline = GanjoorSepiaOutline,
    outlineVariant = GanjoorSepiaOutline.copy(alpha = 0.6f)
)

private val GanjoorNightColorScheme = darkColorScheme(
    primary = GanjoorNightPrimary,
    onPrimary = GanjoorNightOnPrimary,
    primaryContainer = GanjoorNightPrimaryContainer,
    onPrimaryContainer = GanjoorNightOnPrimaryContainer,
    secondary = GanjoorNightSecondary,
    onSecondary = GanjoorNightOnSecondary,
    secondaryContainer = GanjoorNightSecondaryContainer,
    onSecondaryContainer = GanjoorNightOnSecondaryContainer,
    tertiary = GanjoorNightTertiary,
    background = GanjoorNightBackground,
    onBackground = GanjoorNightText,
    surface = GanjoorNightSurface,
    onSurface = GanjoorNightText,
    surfaceVariant = GanjoorNightSurfaceVariant,
    onSurfaceVariant = GanjoorNightMutedText,
    outline = GanjoorNightOutline,
    outlineVariant = GanjoorNightOutline.copy(alpha = 0.6f)
)

val GanjoorShapes = Shapes(
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(14.dp),
    large = RoundedCornerShape(20.dp),
    extraLarge = RoundedCornerShape(28.dp)
)

@Composable
fun GanjoorTheme(
    readingTheme: ReadingTheme = ReadingTheme.DAY,
    content: @Composable () -> Unit
) {
    val colorScheme = when (readingTheme) {
        ReadingTheme.DAY -> GanjoorDayColorScheme
        ReadingTheme.SEPIA -> GanjoorSepiaColorScheme
        ReadingTheme.NIGHT -> GanjoorNightColorScheme
    }

    val view = LocalView.current
    if (!view.isInEditMode) {
        SideEffect {
            val window = (view.context as? Activity)?.window
            if (window != null) {
                val isLight = readingTheme != ReadingTheme.NIGHT
                val controller = WindowCompat.getInsetsController(window, view)
                controller.isAppearanceLightStatusBars = isLight
                controller.isAppearanceLightNavigationBars = isLight
            }
        }
    }

    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = GanjoorTypography,
            shapes = GanjoorShapes,
            content = content
        )
    }
}
