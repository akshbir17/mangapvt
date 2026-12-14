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
data class DeimosExtendedColors(
    val inkBorder: Color,
    val subtleBorder: Color,
    val hardShadow: Color,
    val halftoneDot: Color,
    val paperPanel: Color,
    val invertedSurface: Color,
    val onInvertedSurface: Color,
    val mutedText: Color,
    val codeBackground: Color
)

val LocalDeimosColors = staticCompositionLocalOf {
    DeimosExtendedColors(
        inkBorder = PureBlack,
        subtleBorder = SubtleBorderLight,
        hardShadow = PureBlack,
        halftoneDot = Color(0x22000000),
        paperPanel = PaperTint,
        invertedSurface = PureBlack,
        onInvertedSurface = PureWhite,
        mutedText = MutedInkLight,
        codeBackground = LightGray
    )
}

private val MangaLightColorScheme = lightColorScheme(
    primary = PureBlack,
    onPrimary = PureWhite,
    primaryContainer = LightGray,
    onPrimaryContainer = PureBlack,
    secondary = DarkCharcoal,
    onSecondary = PureWhite,
    secondaryContainer = PaperTint,
    onSecondaryContainer = PureBlack,
    tertiary = DarkCharcoal,
    onTertiary = PureWhite,
    background = PureWhite,
    onBackground = PureBlack,
    surface = PureWhite,
    onSurface = PureBlack,
    surfaceVariant = LightGray,
    onSurfaceVariant = DarkCharcoal,
    outline = PureBlack,
    outlineVariant = SubtleBorderLight,
    inverseSurface = PureBlack,
    inverseOnSurface = PureWhite,
    error = PureBlack,
    onError = PureWhite
)

private val MidnightInkDarkColorScheme = darkColorScheme(
    primary = PureWhite,
    onPrimary = PureBlack,
    primaryContainer = DeepInk,
    onPrimaryContainer = PureWhite,
    secondary = LightGray,
    onSecondary = PureBlack,
    secondaryContainer = DarkCharcoal,
    onSecondaryContainer = PureWhite,
    tertiary = LightGray,
    onTertiary = PureBlack,
    background = PureBlack,
    onBackground = PureWhite,
    surface = DarkCharcoal,
    onSurface = PureWhite,
    surfaceVariant = DeepInk,
    onSurfaceVariant = LightGray,
    outline = PureWhite,
    outlineVariant = SubtleBorderDark,
    inverseSurface = PureWhite,
    inverseOnSurface = PureBlack,
    error = PureWhite,
    onError = PureBlack
)

private val DeimosShapes = Shapes(
    extraSmall = RoundedCornerShape(0.dp),
    small = RoundedCornerShape(2.dp),
    medium = RoundedCornerShape(2.dp),
    large = RoundedCornerShape(4.dp),
    extraLarge = RoundedCornerShape(4.dp)
)

@Composable
fun DeimosTheme(
    darkTheme: Boolean = false,
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) MidnightInkDarkColorScheme else MangaLightColorScheme
    val extended = if (darkTheme) {
        DeimosExtendedColors(
            inkBorder = PureWhite,
            subtleBorder = SubtleBorderDark,
            hardShadow = Color(0xFF3A3A3A),
            halftoneDot = Color(0x28FFFFFF),
            paperPanel = DeepInk,
            invertedSurface = PureWhite,
            onInvertedSurface = PureBlack,
            mutedText = MutedInkDark,
            codeBackground = DeepInk
        )
    } else {
        DeimosExtendedColors(
            inkBorder = PureBlack,
            subtleBorder = SubtleBorderLight,
            hardShadow = PureBlack,
            halftoneDot = Color(0x22000000),
            paperPanel = PaperTint,
            invertedSurface = PureBlack,
            onInvertedSurface = PureWhite,
            mutedText = MutedInkLight,
            codeBackground = LightGray
        )
    }

    CompositionLocalProvider(LocalDeimosColors provides extended) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = DeimosTypography,
            shapes = DeimosShapes,
            content = content
        )
    }
}
