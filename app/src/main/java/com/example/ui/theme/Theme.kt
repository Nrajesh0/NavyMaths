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

/**
 * Curated shades of White (Light) and Black (Dark) surfaces for NavyMaths.
 */
enum class SurfaceThemePreset(
    val id: String,
    val label: String,
    val subtitle: String,
    val isDark: Boolean,
    val background: Color,
    val surface: Color,
    val subtleSurface: Color,
    val border: Color,
    val onBackground: Color,
    val onSurface: Color,
    val onSurfaceVariant: Color,
    val keyShadow: Color
) {
    // --- Shades of White (Light) ---
    LIGHT_SNOW(
        id = "light_snow",
        label = "Pure Snow",
        subtitle = "Crisp gallery white",
        isDark = false,
        background = Color(0xFFEEF2F8),
        surface = Color(0xFFFFFFFF),
        subtleSurface = Color(0xFFE3EAF5),
        border = Color(0xFFC8D4E6),
        onBackground = Color(0xFF0C1830),
        onSurface = Color(0xFF0C1830),
        onSurfaceVariant = Color(0xFF475569),
        keyShadow = Color(0xFFC5D0E2)
    ),
    LIGHT_PAPER(
        id = "light_paper",
        label = "Warm Paper",
        subtitle = "Soft study cream",
        isDark = false,
        background = Color(0xFFF3EEE3),
        surface = Color(0xFFFFFDF9),
        subtleSurface = Color(0xFFE8E0D0),
        border = Color(0xFFD2C7B4),
        onBackground = Color(0xFF1F1C17),
        onSurface = Color(0xFF1F1C17),
        onSurfaceVariant = Color(0xFF574F44),
        keyShadow = Color(0xFFCDC2AE)
    ),
    LIGHT_MIST(
        id = "light_mist",
        label = "Soft Mist",
        subtitle = "Cool slate porcelain",
        isDark = false,
        background = Color(0xFFE4EBF4),
        surface = Color(0xFFF9FBFE),
        subtleSurface = Color(0xFFD5DFEE),
        border = Color(0xFFB8C7DC),
        onBackground = Color(0xFF111C2E),
        onSurface = Color(0xFF111C2E),
        onSurfaceVariant = Color(0xFF43536B),
        keyShadow = Color(0xFFB3C2D8)
    ),

    // --- Shades of Black (Dark) ---
    DARK_NAVY(
        id = "dark_navy",
        label = "Midnight Navy",
        subtitle = "Signature deep navy",
        isDark = true,
        background = Color(0xFF081226),
        surface = Color(0xFF101F3B),
        subtleSurface = Color(0xFF192D52),
        border = Color(0xFF284272),
        onBackground = Color(0xFFF6F9FF),
        onSurface = Color(0xFFF4F8FF),
        onSurfaceVariant = Color(0xFFB3C4E0),
        keyShadow = Color(0xFF050B18)
    ),
    DARK_CARBON(
        id = "dark_carbon",
        label = "Carbon Slate",
        subtitle = "Refined graphite gray",
        isDark = true,
        background = Color(0xFF121418),
        surface = Color(0xFF1B1F26),
        subtleSurface = Color(0xFF262B35),
        border = Color(0xFF363D4B),
        onBackground = Color(0xFFF7F9FC),
        onSurface = Color(0xFFF5F7FB),
        onSurfaceVariant = Color(0xFFB5BDCB),
        keyShadow = Color(0xFF0B0D10)
    ),
    DARK_OBSIDIAN(
        id = "dark_obsidian",
        label = "Obsidian",
        subtitle = "Deep studio charcoal",
        isDark = true,
        background = Color(0xFF0A0A0E),
        surface = Color(0xFF14141B),
        subtleSurface = Color(0xFF20202B),
        border = Color(0xFF313142),
        onBackground = Color(0xFFFAFAFC),
        onSurface = Color(0xFFF7F7FA),
        onSurfaceVariant = Color(0xFFB7B9C9),
        keyShadow = Color(0xFF050507)
    ),
    DARK_AMOLED(
        id = "dark_amoled",
        label = "AMOLED Pitch",
        subtitle = "True #000000 black",
        isDark = true,
        background = Color(0xFF000000),
        surface = Color(0xFF0E1015),
        subtleSurface = Color(0xFF1A1D26),
        border = Color(0xFF2B303E),
        onBackground = Color(0xFFFFFFFF),
        onSurface = Color(0xFFFAFAFC),
        onSurfaceVariant = Color(0xFFB8C0D0),
        keyShadow = Color(0xFF000000)
    );

    companion object {
        fun fromId(id: String, fallbackDark: Boolean = true): SurfaceThemePreset {
            return entries.firstOrNull { it.id == id }
                ?: if (fallbackDark) DARK_AMOLED else LIGHT_SNOW
        }
    }
}

/**
 * Curated vibrant Accent Color presets with high-contrast Light & Dark variants.
 */
enum class AccentColorPreset(
    val id: String,
    val label: String,
    val lightPrimary: Color,
    val lightTextOnSoft: Color,
    val lightSoft: Color,
    val lightLip: Color,
    val darkPrimary: Color,
    val darkTextOnSoft: Color,
    val darkSoft: Color,
    val darkLip: Color
) {
    EMERALD(
        id = "accent_emerald",
        label = "Emerald",
        lightPrimary = Color(0xFF12B76A),
        lightTextOnSoft = Color(0xFF0A7D47),
        lightSoft = Color(0xFFE3F9EE),
        lightLip = Color(0xFF0C8C50),
        darkPrimary = Color(0xFF22C977),
        darkTextOnSoft = Color(0xFF6EE7B7),
        darkSoft = Color(0xFF123226),
        darkLip = Color(0xFF11824B)
    ),
    CYAN(
        id = "accent_cyan",
        label = "Electric Cyan",
        lightPrimary = Color(0xFF0EA5E9),
        lightTextOnSoft = Color(0xFF0369A1),
        lightSoft = Color(0xFFE0F4FF),
        lightLip = Color(0xFF0284C7),
        darkPrimary = Color(0xFF38BDF8),
        darkTextOnSoft = Color(0xFF7DD3FC),
        darkSoft = Color(0xFF112D44),
        darkLip = Color(0xFF0284C7)
    ),
    INDIGO(
        id = "accent_indigo",
        label = "Royal Indigo",
        lightPrimary = Color(0xFF4F6BF7),
        lightTextOnSoft = Color(0xFF344BD6),
        lightSoft = Color(0xFFE9EDFF),
        lightLip = Color(0xFF364FC7),
        darkPrimary = Color(0xFF748FFC),
        darkTextOnSoft = Color(0xFFA5B4FC),
        darkSoft = Color(0xFF1F2752),
        darkLip = Color(0xFF425AD6)
    ),
    AMBER(
        id = "accent_amber",
        label = "Solar Gold",
        lightPrimary = Color(0xFFEB980A),
        lightTextOnSoft = Color(0xFFB45309),
        lightSoft = Color(0xFFFEF4DC),
        lightLip = Color(0xFFC27803),
        darkPrimary = Color(0xFFFBBF24),
        darkTextOnSoft = Color(0xFFFDE68A),
        darkSoft = Color(0xFF382A0E),
        darkLip = Color(0xFFB47409)
    ),
    ROSE(
        id = "accent_rose",
        label = "Coral Rose",
        lightPrimary = Color(0xFFF43F5E),
        lightTextOnSoft = Color(0xFFBE123C),
        lightSoft = Color(0xFFFFE4E8),
        lightLip = Color(0xFFC81E42),
        darkPrimary = Color(0xFFFB7185),
        darkTextOnSoft = Color(0xFFFDA4AF),
        darkSoft = Color(0xFF3B1924),
        darkLip = Color(0xFFBE1E42)
    ),
    VIOLET(
        id = "accent_violet",
        label = "Violet Pulse",
        lightPrimary = Color(0xFF8B5CF6),
        lightTextOnSoft = Color(0xFF6D28D9),
        lightSoft = Color(0xFFF1EBFF),
        lightLip = Color(0xFF6D28D9),
        darkPrimary = Color(0xFFA78BFA),
        darkTextOnSoft = Color(0xFFD8B4FE),
        darkSoft = Color(0xFF2B1F4A),
        darkLip = Color(0xFF6D3FD1)
    );

    companion object {
        fun fromId(id: String): AccentColorPreset {
            return entries.firstOrNull { it.id == id } ?: EMERALD
        }
    }
}

@Immutable
data class NumSparkPalette(
    val emerald: Color,
    val emeraldDeep: Color, // High-contrast label text on emeraldSoft / dark surfaces
    val emeraldSoft: Color,
    val accentLip: Color,   // Rich 3D lip color for primary ChunkyButtons
    val sky: Color,
    val skyDeep: Color,     // High-contrast label text on skySoft / dark surfaces
    val skySoft: Color,
    val amber: Color,
    val amberDeep: Color,   // High-contrast label text on amberSoft / dark surfaces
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
        accentLip = BrandEmeraldDeep,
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

val NumSparkShapes = Shapes(
    small = RoundedCornerShape(12.dp),
    medium = RoundedCornerShape(18.dp),
    large = RoundedCornerShape(24.dp),
    extraLarge = RoundedCornerShape(30.dp)
)

@Composable
fun NumSparkTheme(
    surfaceThemeId: String = SurfaceThemePreset.DARK_AMOLED.id,
    accentColorId: String = AccentColorPreset.EMERALD.id,
    darkThemeFallback: Boolean = true,
    content: @Composable () -> Unit
) {
    val surfacePreset = SurfaceThemePreset.fromId(surfaceThemeId, fallbackDark = darkThemeFallback)
    val accentPreset = AccentColorPreset.fromId(accentColorId)
    val isDark = surfacePreset.isDark

    val primaryMain = if (isDark) accentPreset.darkPrimary else accentPreset.lightPrimary
    val primaryText = if (isDark) accentPreset.darkTextOnSoft else accentPreset.lightTextOnSoft
    val primarySoft = if (isDark) accentPreset.darkSoft else accentPreset.lightSoft
    val primaryLip = if (isDark) accentPreset.darkLip else accentPreset.lightLip

    val colorScheme = if (isDark) {
        darkColorScheme(
            primary = primaryMain,
            onPrimary = Color(0xFF07101C),
            primaryContainer = primarySoft,
            onPrimaryContainer = primaryText,
            secondary = Color(0xFF38BDF8),
            onSecondary = Color(0xFF061524),
            secondaryContainer = Color(0xFF122C42),
            onSecondaryContainer = Color(0xFF93E0FF),
            tertiary = Color(0xFFFBBF24),
            onTertiary = Color(0xFF1F1604),
            tertiaryContainer = Color(0xFF382A0E),
            onTertiaryContainer = Color(0xFFFDE68A),
            error = Color(0xFFFB7185),
            onError = Color(0xFF24090F),
            background = surfacePreset.background,
            onBackground = surfacePreset.onBackground,
            surface = surfacePreset.surface,
            onSurface = surfacePreset.onSurface,
            surfaceVariant = surfacePreset.subtleSurface,
            onSurfaceVariant = surfacePreset.onSurfaceVariant,
            outline = surfacePreset.border
        )
    } else {
        lightColorScheme(
            primary = primaryMain,
            onPrimary = Color.White,
            primaryContainer = primarySoft,
            onPrimaryContainer = primaryText,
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
            background = surfacePreset.background,
            onBackground = surfacePreset.onBackground,
            surface = surfacePreset.surface,
            onSurface = surfacePreset.onSurface,
            surfaceVariant = surfacePreset.subtleSurface,
            onSurfaceVariant = surfacePreset.onSurfaceVariant,
            outline = surfacePreset.border
        )
    }

    // In dark themes, every *Deep text token is inverted to a crisp, luminous high-contrast tint!
    val extra = if (isDark) {
        NumSparkPalette(
            emerald = primaryMain,
            emeraldDeep = primaryText,
            emeraldSoft = primarySoft,
            accentLip = primaryLip,
            sky = Color(0xFF38BDF8),
            skyDeep = Color(0xFF7DD3FC),      // Crisp bright ice-blue on dark navy/black!
            skySoft = Color(0xFF112C45),
            amber = Color(0xFFFBBF24),
            amberDeep = Color(0xFFFDE047),    // Crisp bright warm gold on dark surfaces!
            amberSoft = Color(0xFF36280B),
            coral = Color(0xFFFB7185),        // Luminous coral pink/red on dark!
            coralDeep = Color(0xFFFDA4AF),
            coralSoft = Color(0xFF3B1821),
            indigo = Color(0xFF8CA0FF),       // Bright readable periwinkle!
            indigoDeep = Color(0xFFC7D2FE),
            indigoSoft = Color(0xFF1D244D),
            border = surfacePreset.border,
            subtleSurface = surfacePreset.subtleSurface,
            keyShadow = surfacePreset.keyShadow,
            isDark = true
        )
    } else {
        NumSparkPalette(
            emerald = primaryMain,
            emeraldDeep = primaryText,
            emeraldSoft = primarySoft,
            accentLip = primaryLip,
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
            border = surfacePreset.border,
            subtleSurface = surfacePreset.subtleSurface,
            keyShadow = surfacePreset.keyShadow,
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
