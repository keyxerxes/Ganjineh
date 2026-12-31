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
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.core.view.WindowCompat

enum class ReadingTheme(val labelFa: String) {
    DAY("روز شیشه‌ای"),
    NIGHT("شب شیشه‌ای")
}

@Immutable
data class GlassTokens(
    val isDark: Boolean,
    val cardTint: Color,
    val elevatedCardTint: Color,
    val barTint: Color,
    val sheetTint: Color,
    val accentTint: Color,
    val fallbackBackdrop: Color,
    val borderTop: Color,
    val borderBottom: Color,
    val hairlineDivider: Color,
    val specularTop: Color,
    val specularBottom: Color,
    val meshBase: Color,
    val meshBlobOne: Color,
    val meshBlobTwo: Color,
    val meshBlobThree: Color,
    val meshBlobFour: Color
)

private val DayGlassTokens = GlassTokens(
    isDark = false,
    cardTint = Color.White.copy(alpha = 0.35f),
    elevatedCardTint = Color.White.copy(alpha = 0.48f),
    barTint = Color(0xFFFDFBF6).copy(alpha = 0.56f),
    sheetTint = Color(0xFFFDFBF6).copy(alpha = 0.72f),
    accentTint = Color(0xFFD2ECEB).copy(alpha = 0.46f),
    fallbackBackdrop = GlassDayBackground,
    borderTop = Color.White.copy(alpha = 0.55f),
    borderBottom = Color.White.copy(alpha = 0.16f),
    hairlineDivider = Color.White.copy(alpha = 0.30f),
    specularTop = Color.White.copy(alpha = 0.24f),
    specularBottom = Color.White.copy(alpha = 0.03f),
    meshBase = GlassDayBackground,
    meshBlobOne = GlassDayMeshGold,
    meshBlobTwo = GlassDayMeshSage,
    meshBlobThree = GlassDayMeshSand,
    meshBlobFour = GlassDayMeshMist
)

private val NightGlassTokens = GlassTokens(
    isDark = true,
    cardTint = Color.Black.copy(alpha = 0.40f),
    elevatedCardTint = Color(0xFF141826).copy(alpha = 0.52f),
    barTint = Color(0xFF10131F).copy(alpha = 0.62f),
    sheetTint = Color(0xFF141724).copy(alpha = 0.76f),
    accentTint = Color(0xFF1A323A).copy(alpha = 0.48f),
    fallbackBackdrop = GlassNightBackground,
    borderTop = Color.White.copy(alpha = 0.26f),
    borderBottom = Color.White.copy(alpha = 0.07f),
    hairlineDivider = Color.White.copy(alpha = 0.12f),
    specularTop = Color.White.copy(alpha = 0.11f),
    specularBottom = Color.White.copy(alpha = 0.01f),
    meshBase = GlassNightBackground,
    meshBlobOne = GlassNightMeshViolet,
    meshBlobTwo = GlassNightMeshTeal,
    meshBlobThree = GlassNightMeshMid,
    meshBlobFour = GlassNightMeshIndigo
)

val LocalGlassTokens = staticCompositionLocalOf { DayGlassTokens }

private val GanjoorDayColorScheme = lightColorScheme(
    primary = GlassDayPrimary,
    onPrimary = GlassDayOnPrimary,
    primaryContainer = GlassDayPrimaryContainer,
    onPrimaryContainer = GlassDayOnPrimaryContainer,
    secondary = GlassDaySecondary,
    onSecondary = GlassDayOnSecondary,
    secondaryContainer = GlassDaySecondaryContainer,
    onSecondaryContainer = GlassDayOnSecondaryContainer,
    tertiary = GlassDayTertiary,
    background = GlassDayBackground,
    onBackground = GlassDayText,
    surface = GlassDaySurface,
    onSurface = GlassDayText,
    surfaceVariant = GlassDaySurfaceVariant,
    onSurfaceVariant = GlassDayMutedText,
    outline = GlassDayOutline,
    outlineVariant = GlassDayOutline.copy(alpha = 0.6f)
)

private val GanjoorNightColorScheme = darkColorScheme(
    primary = GlassNightPrimary,
    onPrimary = GlassNightOnPrimary,
    primaryContainer = GlassNightPrimaryContainer,
    onPrimaryContainer = GlassNightOnPrimaryContainer,
    secondary = GlassNightSecondary,
    onSecondary = GlassNightOnSecondary,
    secondaryContainer = GlassNightSecondaryContainer,
    onSecondaryContainer = GlassNightOnSecondaryContainer,
    tertiary = GlassNightTertiary,
    background = GlassNightBackground,
    onBackground = GlassNightText,
    surface = GlassNightSurface,
    onSurface = GlassNightText,
    surfaceVariant = GlassNightSurfaceVariant,
    onSurfaceVariant = GlassNightMutedText,
    outline = GlassNightOutline,
    outlineVariant = GlassNightOutline.copy(alpha = 0.6f)
)

val GanjoorShapes = Shapes(
    small = RoundedCornerShape(12.dp),
    medium = RoundedCornerShape(18.dp),
    large = RoundedCornerShape(24.dp),
    extraLarge = RoundedCornerShape(30.dp)
)

@Composable
fun GanjoorTheme(
    readingTheme: ReadingTheme = ReadingTheme.DAY,
    content: @Composable () -> Unit
) {
    val colorScheme = when (readingTheme) {
        ReadingTheme.DAY -> GanjoorDayColorScheme
        ReadingTheme.NIGHT -> GanjoorNightColorScheme
    }
    val glassTokens = when (readingTheme) {
        ReadingTheme.DAY -> DayGlassTokens
        ReadingTheme.NIGHT -> NightGlassTokens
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

    CompositionLocalProvider(
        LocalLayoutDirection provides LayoutDirection.Rtl,
        LocalGlassTokens provides glassTokens
    ) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = GanjoorTypography,
            shapes = GanjoorShapes,
            content = content
        )
    }
}
