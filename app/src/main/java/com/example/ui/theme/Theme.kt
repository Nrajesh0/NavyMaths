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
data class NumSparkPalette(
    val emerald: Color,
    val emeraldDeep: Color,
    val emeraldSoft: Color,
    val sky: Color,
    val skyDeep: Color,
    val skySoft: Color,
    val amber: Color,
    val amberDeep: Color,
    val amberSoft: Color,
    val coral: Color,
    val coralDeep: Color,
    val coralSoft: Color,
    val indigo: Color,
    val indigoDeep: Color,
    val indigoSoft: Color,
    val border: Color,
    val subtleSurface: Color,
    val keyShadow: Color,
    val isDark: Boolean
)

val LocalNumSparkPalette = staticCompositionLocalOf {
    NumSparkPalette(
        emerald = BrandEmerald,
        emeraldDeep = BrandEmeraldDeep,
        emeraldSoft = BrandEmeraldSoft,
        sky = BrandSky,
        skyDeep = BrandSkyDeep,
        skySoft = BrandSkySoft,
        amber = BrandAmber,
        amberDeep = BrandAmberDeep,
        amberSoft = BrandAmberSoft,
        coral = BrandCoral,
        coralDeep = BrandCoralDeep,
        coralSoft = BrandCoralSoft,
        indigo = BrandIndigo,
        indigoDeep = BrandIndigoDeep,
        indigoSoft = BrandIndigoSoft,
        border = HairlineBorder,
        subtleSurface = SoftGrayContainer,
        keyShadow = Color(0xFFD9DEE8),
        isDark = false
    )
}

private val LightColorScheme = lightColorScheme(
    primary = BrandEmerald,
    onPrimary = Color.White,
    primaryContainer = BrandEmeraldSoft,
    onPrimaryContainer = BrandEmeraldDeep,
    secondary = BrandSky,
    onSecondary = Color.White,
    secondaryContainer = BrandSkySoft,
    onSecondaryContainer = BrandSkyDeep,
    tertiary = BrandAmber,
    onTertiary = Color.White,
    tertiaryContainer = BrandAmberSoft,
    onTertiaryContainer = BrandAmberDeep,
    error = BrandCoral,
    onError = Color.White,
    background = PorcelainBg,
    onBackground = CharcoalInk,
    surface = PureWhiteSurface,
    onSurface = CharcoalInk,
    surfaceVariant = SoftGrayContainer,
    onSurfaceVariant = SlateMuted,
    outline = HairlineBorder
)

private val DarkColorScheme = darkColorScheme(
    primary = Color(0xFF22C977),
    onPrimary = Color(0xFF0A140F),
    primaryContainer = Color(0xFF132E21),
    onPrimaryContainer = Color(0xFF5EE8A4),
    secondary = Color(0xFF38BDF8),
    onSecondary = Color(0xFF091520),
    secondaryContainer = Color(0xFF132638),
    onSecondaryContainer = Color(0xFF7DD3FC),
    tertiary = Color(0xFFFBBF24),
    onTertiary = Color(0xFF1E1605),
    tertiaryContainer = Color(0xFF33260B),
    onTertiaryContainer = Color(0xFFFDE68A),
    error = Color(0xFFF87171),
    onError = Color(0xFF200A0A),
    background = ObsidianBg,
    onBackground = ObsidianInk,
    surface = ObsidianSurface,
    onSurface = ObsidianInk,
    surfaceVariant = ObsidianContainer,
    onSurfaceVariant = ObsidianMuted,
    outline = ObsidianBorder
)

val NumSparkShapes = Shapes(
    small = RoundedCornerShape(12.dp),
    medium = RoundedCornerShape(18.dp),
    large = RoundedCornerShape(24.dp),
    extraLarge = RoundedCornerShape(30.dp)
)

@Composable
fun NumSparkTheme(
    darkTheme: Boolean = false,
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme
    val extra = if (darkTheme) {
        NumSparkPalette(
            emerald = Color(0xFF22C977),
            emeraldDeep = Color(0xFF159958),
            emeraldSoft = Color(0xFF132E21),
            sky = Color(0xFF38BDF8),
            skyDeep = Color(0xFF0284C7),
            skySoft = Color(0xFF132638),
            amber = Color(0xFFFBBF24),
            amberDeep = Color(0xFFD97706),
            amberSoft = Color(0xFF31250C),
            coral = Color(0xFFF87171),
            coralDeep = Color(0xFFDC2626),
            coralSoft = Color(0xFF33181A),
            indigo = Color(0xFF818CF8),
            indigoDeep = Color(0xFF4F46E5),
            indigoSoft = Color(0xFF1F2240),
            border = ObsidianBorder,
            subtleSurface = ObsidianContainer,
            keyShadow = Color(0xFF0A0C12),
            isDark = true
        )
    } else {
        NumSparkPalette(
            emerald = BrandEmerald,
            emeraldDeep = BrandEmeraldDeep,
            emeraldSoft = BrandEmeraldSoft,
            sky = BrandSky,
            skyDeep = BrandSkyDeep,
            skySoft = BrandSkySoft,
            amber = BrandAmber,
            amberDeep = BrandAmberDeep,
            amberSoft = BrandAmberSoft,
            coral = BrandCoral,
            coralDeep = BrandCoralDeep,
            coralSoft = BrandCoralSoft,
            indigo = BrandIndigo,
            indigoDeep = BrandIndigoDeep,
            indigoSoft = BrandIndigoSoft,
            border = HairlineBorder,
            subtleSurface = SoftGrayContainer,
            keyShadow = Color(0xFFD8DEE9),
            isDark = false
        )
    }

    CompositionLocalProvider(LocalNumSparkPalette provides extra) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = NumSparkTypography,
            shapes = NumSparkShapes,
            content = content
        )
    }
}
