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
 * Curated 2026 Light & Dark spatial surface themes.
 * All existing preset IDs are preserved verbatim for seamless user settings migration.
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
    val keyShadow: Color,
    val heroSurface: Color,
    val heroSurfaceElevated: Color,
    val dockSurface: Color
) {
    // --- Light Spatial Palettes ---
    LIGHT_PAPER(
        id = "light_paper",
        label = "Mineral Porcelain",
        subtitle = "Crisp 2026 studio light",
        isDark = false,
        background = Color(0xFFF2F2F5),
        surface = Color(0xFFFFFFFF),
        subtleSurface = Color(0xFFE7E8EE),
        border = Color(0xFFD9DCE5),
        onBackground = Color(0xFF0E1117),
        onSurface = Color(0xFF0E1117),
        onSurfaceVariant = Color(0xFF5A6270),
        keyShadow = Color(0xFFCFD4DF),
        heroSurface = Color(0xFF11141C),
        heroSurfaceElevated = Color(0xFF1D2230),
        dockSurface = Color(0xFF12151E)
    ),
    LIGHT_SNOW(
        id = "light_snow",
        label = "Pure Snow",
        subtitle = "High-key glacier white",
        isDark = false,
        background = Color(0xFFF4F6FA),
        surface = Color(0xFFFFFFFF),
        subtleSurface = Color(0xFFE9EDF5),
        border = Color(0xFFD6DDE9),
        onBackground = Color(0xFF0B1220),
        onSurface = Color(0xFF0B1220),
        onSurfaceVariant = Color(0xFF4C5A70),
        keyShadow = Color(0xFFCBD4E3),
        heroSurface = Color(0xFF0D1526),
        heroSurfaceElevated = Color(0xFF18243D),
        dockSurface = Color(0xFF0E1729)
    ),
    LIGHT_MIST(
        id = "light_mist",
        label = "Sage Mist",
        subtitle = "Soft botanical mineral",
        isDark = false,
        background = Color(0xFFEDF2EE),
        surface = Color(0xFFFAFDFB),
        subtleSurface = Color(0xFFDFE9E2),
        border = Color(0xFFC8D7CC),
        onBackground = Color(0xFF0F1F17),
        onSurface = Color(0xFF0F1F17),
        onSurfaceVariant = Color(0xFF465C50),
        keyShadow = Color(0xFFBCD0C2),
        heroSurface = Color(0xFF101D17),
        heroSurfaceElevated = Color(0xFF1B2E25),
        dockSurface = Color(0xFF111F18)
    ),

    // --- Dark Spatial Palettes ---
    DARK_NAVY(
        id = "dark_navy",
        label = "Midnight Navy",
        subtitle = "Deep spatial cobalt",
        isDark = true,
        background = Color(0xFF080C15),
        surface = Color(0xFF111827),
        subtleSurface = Color(0xFF1B2437),
        border = Color(0xFF28344D),
        onBackground = Color(0xFFF8FAFC),
        onSurface = Color(0xFFF8FAFC),
        onSurfaceVariant = Color(0xFF9EABC2),
        keyShadow = Color(0xFF050810),
        heroSurface = Color(0xFF162036),
        heroSurfaceElevated = Color(0xFF22304D),
        dockSurface = Color(0xFF182236)
    ),
    DARK_CARBON(
        id = "dark_carbon",
        label = "Warm Espresso",
        subtitle = "Nocturne warm ink",
        isDark = true,
        background = Color(0xFF11100E),
        surface = Color(0xFF1C1A17),
        subtleSurface = Color(0xFF282520),
        border = Color(0xFF3A352E),
        onBackground = Color(0xFFF7F4EE),
        onSurface = Color(0xFFF7F4EE),
        onSurfaceVariant = Color(0xFFB5ADA0),
        keyShadow = Color(0xFF090807),
        heroSurface = Color(0xFF23201B),
        heroSurfaceElevated = Color(0xFF312D26),
        dockSurface = Color(0xFF24211C)
    ),
    DARK_OBSIDIAN(
        id = "dark_obsidian",
        label = "Graphite",
        subtitle = "Neutral studio dark",
        isDark = true,
        background = Color(0xFF0C0E13),
        surface = Color(0xFF151821),
        subtleSurface = Color(0xFF202532),
        border = Color(0xFF30374A),
        onBackground = Color(0xFFF8FAFC),
        onSurface = Color(0xFFF8FAFC),
        onSurfaceVariant = Color(0xFFA2ABB9),
        keyShadow = Color(0xFF06070A),
        heroSurface = Color(0xFF1B202D),
        heroSurfaceElevated = Color(0xFF282F40),
        dockSurface = Color(0xFF1C212E)
    ),
    DARK_AMOLED(
        id = "dark_amoled",
        label = "AMOLED Pitch",
        subtitle = "True #000000 OLED",
        isDark = true,
        background = Color(0xFF000000),
        surface = Color(0xFF0E1016),
        subtleSurface = Color(0xFF191D26),
        border = Color(0xFF29303E),
        onBackground = Color(0xFFFFFFFF),
        onSurface = Color(0xFFFFFFFF),
        onSurfaceVariant = Color(0xFFA8B3C7),
        keyShadow = Color(0xFF000000),
        heroSurface = Color(0xFF141822),
        heroSurfaceElevated = Color(0xFF202636),
        dockSurface = Color(0xFF151923)
    );

    companion object {
        fun fromId(id: String, fallbackDark: Boolean = false): SurfaceThemePreset {
            return entries.firstOrNull { it.id == id }
                ?: if (fallbackDark) DARK_NAVY else LIGHT_PAPER
        }
    }
}

/**
 * Curated 2026 Luminous Accent Presets (crisp electric chroma with WCAG-safe contrast).
 */
enum class AccentColorPreset(
    val id: String,
    val label: String,
    val lightPrimary: Color,
    val onLightPrimary: Color,
    val lightTextOnSoft: Color,
    val lightSoft: Color,
    val lightLip: Color,
    val darkPrimary: Color,
    val onDarkPrimary: Color,
    val darkTextOnSoft: Color,
    val darkSoft: Color,
    val darkLip: Color
) {
    INDIGO(
        id = "accent_indigo",
        label = "Electric Cobalt",
        lightPrimary = Color(0xFF2E5BFF),
        onLightPrimary = Color.White,
        lightTextOnSoft = Color(0xFF1D40C4),
        lightSoft = Color(0xFFE9EEFF),
        lightLip = Color(0xFF1F42CC),
        darkPrimary = Color(0xFF6B8EFF),
        onDarkPrimary = Color(0xFF06102B),
        darkTextOnSoft = Color(0xFFB5C8FF),
        darkSoft = Color(0xFF19274D),
        darkLip = Color(0xFF4769D6)
    ),
    EMERALD(
        id = "accent_emerald",
        label = "Mint Volt",
        lightPrimary = Color(0xFF0D9488),
        onLightPrimary = Color.White,
        lightTextOnSoft = Color(0xFF0F766E),
        lightSoft = Color(0xFFE5F7F5),
        lightLip = Color(0xFF0B736A),
        darkPrimary = Color(0xFF2DD4BF),
        onDarkPrimary = Color(0xFF03221F),
        darkTextOnSoft = Color(0xFF81EFE0),
        darkSoft = Color(0xFF0E322E),
        darkLip = Color(0xFF17A090)
    ),
    CYAN(
        id = "accent_cyan",
        label = "Hyper Sky",
        lightPrimary = Color(0xFF0284C7),
        onLightPrimary = Color.White,
        lightTextOnSoft = Color(0xFF0369A1),
        lightSoft = Color(0xFFE5F4FD),
        lightLip = Color(0xFF036499),
        darkPrimary = Color(0xFF38BDF8),
        onDarkPrimary = Color(0xFF041C2B),
        darkTextOnSoft = Color(0xFF8ADCFC),
        darkSoft = Color(0xFF0E2C42),
        darkLip = Color(0xFF178CC2)
    ),
    AMBER(
        id = "accent_amber",
        label = "Solar Amber",
        lightPrimary = Color(0xFFD97706),
        onLightPrimary = Color.White,
        lightTextOnSoft = Color(0xFF92400E),
        lightSoft = Color(0xFFFEF3DC),
        lightLip = Color(0xFFA65803),
        darkPrimary = Color(0xFFFBBF24),
        onDarkPrimary = Color(0xFF211602),
        darkTextOnSoft = Color(0xFFFDE28A),
        darkSoft = Color(0xFF38290D),
        darkLip = Color(0xFFC28C0E)
    ),
    ROSE(
        id = "accent_rose",
        label = "Neon Coral",
        lightPrimary = Color(0xFFE11D48),
        onLightPrimary = Color.White,
        lightTextOnSoft = Color(0xFF9F1239),
        lightSoft = Color(0xFFFDE8ED),
        lightLip = Color(0xFFB31438),
        darkPrimary = Color(0xFFFB7185),
        onDarkPrimary = Color(0xFF26070D),
        darkTextOnSoft = Color(0xFFFDA4B4),
        darkSoft = Color(0xFF3C1722),
        darkLip = Color(0xFFC93E56)
    ),
    VIOLET(
        id = "accent_violet",
        label = "Ultraviolet",
        lightPrimary = Color(0xFF7C3AED),
        onLightPrimary = Color.White,
        lightTextOnSoft = Color(0xFF5B21B6),
        lightSoft = Color(0xFFF1EBFE),
        lightLip = Color(0xFF5C28BD),
        darkPrimary = Color(0xFFA78BFA),
        onDarkPrimary = Color(0xFF160A2E),
        darkTextOnSoft = Color(0xFFD9CAFF),
        darkSoft = Color(0xFF281D4D),
        darkLip = Color(0xFF7756CC)
    );

    companion object {
        fun fromId(id: String): AccentColorPreset {
            return entries.firstOrNull { it.id == id } ?: INDIGO
        }
    }
}

@Immutable
data class NumSparkPalette(
    // Active User Accent Tokens
    val emerald: Color,
    val emeraldDeep: Color,
    val emeraldSoft: Color,
    val accentLip: Color,
    val onAccent: Color,

    // Fixed Semantic Success Tokens
    val success: Color,
    val successDeep: Color,
    val successSoft: Color,
    val successLip: Color,
    val onSuccess: Color,

    // Fixed Semantic Info Tokens
    val sky: Color,
    val skyDeep: Color,
    val skySoft: Color,

    // Fixed Semantic Reward / Streak / Gold Tokens
    val amber: Color,
    val amberDeep: Color,
    val amberSoft: Color,
    val amberLip: Color,
    val onAmber: Color,

    // Fixed Semantic Error / Danger Tokens
    val coral: Color,
    val coralDeep: Color,
    val coralSoft: Color,
    val coralLip: Color,
    val onCoral: Color,

    // Fixed Semantic Study / Indigo Tokens
    val indigo: Color,
    val indigoDeep: Color,
    val indigoSoft: Color,

    // 2026 Spatial Hero & Floating Dock Tokens
    val heroSurface: Color,
    val heroSurfaceElevated: Color,
    val heroInk: Color,
    val heroMutedInk: Color,
    val heroAccent: Color,
    val onHeroAccent: Color,
    val dockSurface: Color,

    // Neutral Structural Tokens
    val border: Color,
    val subtleSurface: Color,
    val keyShadow: Color,
    val isDark: Boolean
) {
    fun contentColorFor(fill: Color): Color {
        val luma = 0.299f * fill.red + 0.587f * fill.green + 0.114f * fill.blue
        return if (luma > 0.56f) Color(0xFF0B111C) else Color.White
    }

    fun lipColorFor(fill: Color): Color = Color(
        red = (fill.red * 0.74f).coerceIn(0f, 1f),
        green = (fill.green * 0.74f).coerceIn(0f, 1f),
        blue = (fill.blue * 0.74f).coerceIn(0f, 1f),
        alpha = fill.alpha
    )
}

val LocalNumSparkPalette = staticCompositionLocalOf {
    NumSparkPalette(
        emerald = AccentColorPreset.INDIGO.lightPrimary,
        emeraldDeep = AccentColorPreset.INDIGO.lightTextOnSoft,
        emeraldSoft = AccentColorPreset.INDIGO.lightSoft,
        accentLip = AccentColorPreset.INDIGO.lightLip,
        onAccent = AccentColorPreset.INDIGO.onLightPrimary,
        success = BrandSuccess,
        successDeep = BrandSuccessDeep,
        successSoft = BrandSuccessSoft,
        successLip = BrandSuccessLip,
        onSuccess = Color.White,
        sky = BrandSky,
        skyDeep = BrandSkyDeep,
        skySoft = BrandSkySoft,
        amber = BrandAmber,
        amberDeep = BrandAmberDeep,
        amberSoft = BrandAmberSoft,
        amberLip = BrandAmberLip,
        onAmber = Color(0xFF1F1503),
        coral = BrandCoral,
        coralDeep = BrandCoralDeep,
        coralSoft = BrandCoralSoft,
        coralLip = BrandCoralLip,
        onCoral = Color.White,
        indigo = BrandIndigo,
        indigoDeep = BrandIndigoDeep,
        indigoSoft = BrandIndigoSoft,
        heroSurface = HeroObsidian,
        heroSurfaceElevated = HeroObsidianElevated,
        heroInk = HeroObsidianInk,
        heroMutedInk = HeroObsidianMuted,
        heroAccent = AccentColorPreset.INDIGO.darkPrimary,
        onHeroAccent = AccentColorPreset.INDIGO.onDarkPrimary,
        dockSurface = Color(0xFF12151E),
        border = HairlineBorder,
        subtleSurface = SoftGrayContainer,
        keyShadow = Color(0xFFCFD4DF),
        isDark = false
    )
}

val NumSparkShapes = Shapes(
    small = RoundedCornerShape(12.dp),
    medium = RoundedCornerShape(18.dp),
    large = RoundedCornerShape(26.dp),
    extraLarge = RoundedCornerShape(32.dp)
)

@Composable
fun NumSparkTheme(
    surfaceThemeId: String = SurfaceThemePreset.LIGHT_PAPER.id,
    accentColorId: String = AccentColorPreset.INDIGO.id,
    darkThemeFallback: Boolean = false,
    content: @Composable () -> Unit
) {
    val surfacePreset = SurfaceThemePreset.fromId(surfaceThemeId, fallbackDark = darkThemeFallback)
    val accentPreset = AccentColorPreset.fromId(accentColorId)
    val isDark = surfacePreset.isDark

    val primaryMain = if (isDark) accentPreset.darkPrimary else accentPreset.lightPrimary
    val onPrimaryMain = if (isDark) accentPreset.onDarkPrimary else accentPreset.onLightPrimary
    val primaryText = if (isDark) accentPreset.darkTextOnSoft else accentPreset.lightTextOnSoft
    val primaryLip = if (isDark) accentPreset.darkLip else accentPreset.lightLip

    fun softTint(accent: Color, lightAlpha: Float = 0.10f, darkAlpha: Float = 0.18f): Color {
        val alpha = if (isDark) darkAlpha else lightAlpha
        val r = accent.red * alpha + surfacePreset.surface.red * (1f - alpha)
        val g = accent.green * alpha + surfacePreset.surface.green * (1f - alpha)
        val b = accent.blue * alpha + surfacePreset.surface.blue * (1f - alpha)
        return Color(r.coerceIn(0f, 1f), g.coerceIn(0f, 1f), b.coerceIn(0f, 1f), 1f)
    }

    val primarySoft = softTint(primaryMain, lightAlpha = 0.11f, darkAlpha = 0.20f)
    val successMain = if (isDark) Color(0xFF34D399) else BrandSuccess
    val skyMain = if (isDark) Color(0xFF38BDF8) else BrandSky
    val amberMain = if (isDark) Color(0xFFFBBF24) else BrandAmber
    val coralMain = if (isDark) Color(0xFFF87171) else BrandCoral
    val indigoMain = if (isDark) Color(0xFF8BA0FF) else BrandIndigo

    val successSoftHarmonized = softTint(successMain, lightAlpha = 0.11f, darkAlpha = 0.18f)
    val skySoftHarmonized = softTint(skyMain, lightAlpha = 0.10f, darkAlpha = 0.18f)
    val amberSoftHarmonized = softTint(amberMain, lightAlpha = 0.14f, darkAlpha = 0.19f)
    val coralSoftHarmonized = softTint(coralMain, lightAlpha = 0.10f, darkAlpha = 0.18f)
    val indigoSoftHarmonized = softTint(indigoMain, lightAlpha = 0.10f, darkAlpha = 0.18f)

    val colorScheme = if (isDark) {
        darkColorScheme(
            primary = primaryMain,
            onPrimary = onPrimaryMain,
            primaryContainer = primarySoft,
            onPrimaryContainer = primaryText,
            secondary = skyMain,
            onSecondary = Color(0xFF061524),
            secondaryContainer = skySoftHarmonized,
            onSecondaryContainer = Color(0xFF7DD3FC),
            tertiary = amberMain,
            onTertiary = Color(0xFF1F1503),
            tertiaryContainer = amberSoftHarmonized,
            onTertiaryContainer = Color(0xFFFDE068),
            error = coralMain,
            onError = Color(0xFF26070A),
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
            onPrimary = onPrimaryMain,
            primaryContainer = primarySoft,
            onPrimaryContainer = primaryText,
            secondary = skyMain,
            onSecondary = Color.White,
            secondaryContainer = skySoftHarmonized,
            onSecondaryContainer = BrandSkyDeep,
            tertiary = amberMain,
            onTertiary = Color(0xFF1F1503),
            tertiaryContainer = amberSoftHarmonized,
            onTertiaryContainer = BrandAmberDeep,
            error = coralMain,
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

    val extra = if (isDark) {
        NumSparkPalette(
            emerald = primaryMain,
            emeraldDeep = primaryText,
            emeraldSoft = primarySoft,
            accentLip = primaryLip,
            onAccent = onPrimaryMain,
            success = successMain,
            successDeep = Color(0xFF7AEAB4),
            successSoft = successSoftHarmonized,
            successLip = Color(0xFF189458),
            onSuccess = Color(0xFF052113),
            sky = skyMain,
            skyDeep = Color(0xFF7DD3FC),
            skySoft = skySoftHarmonized,
            amber = amberMain,
            amberDeep = Color(0xFFFDE068),
            amberSoft = amberSoftHarmonized,
            amberLip = Color(0xFFB5820E),
            onAmber = Color(0xFF1F1503),
            coral = coralMain,
            coralDeep = Color(0xFFFCA5A5),
            coralSoft = coralSoftHarmonized,
            coralLip = Color(0xFFB83B45),
            onCoral = Color(0xFF26070A),
            indigo = indigoMain,
            indigoDeep = Color(0xFFC7D2FE),
            indigoSoft = indigoSoftHarmonized,
            heroSurface = surfacePreset.heroSurface,
            heroSurfaceElevated = surfacePreset.heroSurfaceElevated,
            heroInk = HeroObsidianInk,
            heroMutedInk = HeroObsidianMuted,
            heroAccent = accentPreset.darkPrimary,
            onHeroAccent = accentPreset.onDarkPrimary,
            dockSurface = surfacePreset.dockSurface,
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
            onAccent = onPrimaryMain,
            success = successMain,
            successDeep = BrandSuccessDeep,
            successSoft = successSoftHarmonized,
            successLip = BrandSuccessLip,
            onSuccess = Color.White,
            sky = skyMain,
            skyDeep = BrandSkyDeep,
            skySoft = skySoftHarmonized,
            amber = amberMain,
            amberDeep = BrandAmberDeep,
            amberSoft = amberSoftHarmonized,
            amberLip = BrandAmberLip,
            onAmber = Color(0xFF1F1503),
            coral = coralMain,
            coralDeep = BrandCoralDeep,
            coralSoft = coralSoftHarmonized,
            coralLip = BrandCoralLip,
            onCoral = Color.White,
            indigo = indigoMain,
            indigoDeep = BrandIndigoDeep,
            indigoSoft = indigoSoftHarmonized,
            heroSurface = surfacePreset.heroSurface,
            heroSurfaceElevated = surfacePreset.heroSurfaceElevated,
            heroInk = HeroObsidianInk,
            heroMutedInk = HeroObsidianMuted,
            heroAccent = accentPreset.darkPrimary,
            onHeroAccent = accentPreset.onDarkPrimary,
            dockSurface = surfacePreset.dockSurface,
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
