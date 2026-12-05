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
 * Curated Light & Dark paper-inspired surface themes for NavyMaths.
 * Warm Paper is the preserved signature default.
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
    // --- Light Study Palettes ---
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
    LIGHT_SNOW(
        id = "light_snow",
        label = "Pure Snow",
        subtitle = "Crisp gallery white",
        isDark = false,
        background = Color(0xFFF5F7FA),
        surface = Color(0xFFFFFFFF),
        subtleSurface = Color(0xFFEBEEF4),
        border = Color(0xFFD4DCE7),
        onBackground = Color(0xFF111827),
        onSurface = Color(0xFF111827),
        onSurfaceVariant = Color(0xFF4B5565),
        keyShadow = Color(0xFFCBD4E1)
    ),
    LIGHT_MIST(
        id = "light_mist",
        label = "Sage Mist",
        subtitle = "Calm botanical tint",
        isDark = false,
        background = Color(0xFFEBF0EC),
        surface = Color(0xFFF9FCF9),
        subtleSurface = Color(0xFFDDE7E0),
        border = Color(0xFFC1D0C5),
        onBackground = Color(0xFF14231B),
        onSurface = Color(0xFF14231B),
        onSurfaceVariant = Color(0xFF455A4E),
        keyShadow = Color(0xFFB9C9BE)
    ),

    // --- Dark Focus Palettes ---
    DARK_NAVY(
        id = "dark_navy",
        label = "Midnight Navy",
        subtitle = "Signature deep navy",
        isDark = true,
        background = Color(0xFF081226),
        surface = Color(0xFF101E38),
        subtleSurface = Color(0xFF182C4F),
        border = Color(0xFF263F6B),
        onBackground = Color(0xFFF4F8FF),
        onSurface = Color(0xFFF2F6FF),
        onSurfaceVariant = Color(0xFFAEBFDC),
        keyShadow = Color(0xFF050B18)
    ),
    DARK_CARBON(
        id = "dark_carbon",
        label = "Warm Espresso",
        subtitle = "Cozy dark parchment",
        isDark = true,
        background = Color(0xFF161411),
        surface = Color(0xFF211E19),
        subtleSurface = Color(0xFF2D2822),
        border = Color(0xFF403930),
        onBackground = Color(0xFFF5F0E6),
        onSurface = Color(0xFFF3EDE2),
        onSurfaceVariant = Color(0xFFB7AEA1),
        keyShadow = Color(0xFF0D0B09)
    ),
    DARK_OBSIDIAN(
        id = "dark_obsidian",
        label = "Graphite",
        subtitle = "Neutral studio slate",
        isDark = true,
        background = Color(0xFF111318),
        surface = Color(0xFF1A1D24),
        subtleSurface = Color(0xFF252A34),
        border = Color(0xFF363D4C),
        onBackground = Color(0xFFF5F7FB),
        onSurface = Color(0xFFF2F5FA),
        onSurfaceVariant = Color(0xFFB0B8C7),
        keyShadow = Color(0xFF090B0E)
    ),
    DARK_AMOLED(
        id = "dark_amoled",
        label = "AMOLED Pitch",
        subtitle = "True #000000 black",
        isDark = true,
        background = Color(0xFF000000),
        surface = Color(0xFF0E1015),
        subtleSurface = Color(0xFF1A1E27),
        border = Color(0xFF2B3140),
        onBackground = Color(0xFFFFFFFF),
        onSurface = Color(0xFFFAFAFC),
        onSurfaceVariant = Color(0xFFB5BECF),
        keyShadow = Color(0xFF000000)
    );

    companion object {
        fun fromId(id: String, fallbackDark: Boolean = false): SurfaceThemePreset {
            return entries.firstOrNull { it.id == id }
                ?: if (fallbackDark) DARK_NAVY else LIGHT_PAPER
        }
    }
}

/**
 * Curated Accent Color presets tuned for Warm Paper & Dark Mode with WCAG-safe foreground colors.
 * Accent choices style navigation, primary buttons, and active states without overriding
 * semantic gameplay feedback (Success Green, Error Red, Reward Gold).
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
        label = "Navy Cobalt",
        lightPrimary = Color(0xFF264FD6),
        onLightPrimary = Color.White,
        lightTextOnSoft = Color(0xFF1E3FA8),
        lightSoft = Color(0xFFE6ECFF),
        lightLip = Color(0xFF1A399E),
        darkPrimary = Color(0xFF6C92FF),
        onDarkPrimary = Color(0xFF071126),
        darkTextOnSoft = Color(0xFFA8C0FF),
        darkSoft = Color(0xFF1A264D),
        darkLip = Color(0xFF4266CC)
    ),
    EMERALD(
        id = "accent_emerald",
        label = "Forest Emerald",
        lightPrimary = Color(0xFF0E9460),
        onLightPrimary = Color.White,
        lightTextOnSoft = Color(0xFF096B44),
        lightSoft = Color(0xFFDFF5EA),
        lightLip = Color(0xFF096B44),
        darkPrimary = Color(0xFF2ED18A),
        onDarkPrimary = Color(0xFF052115),
        darkTextOnSoft = Color(0xFF7AEAB8),
        darkSoft = Color(0xFF113124),
        darkLip = Color(0xFF16965E)
    ),
    CYAN(
        id = "accent_cyan",
        label = "Ocean Teal",
        lightPrimary = Color(0xFF0D8A9E),
        onLightPrimary = Color.White,
        lightTextOnSoft = Color(0xFF0A6473),
        lightSoft = Color(0xFFDEF3F7),
        lightLip = Color(0xFF086575),
        darkPrimary = Color(0xFF38C6DB),
        onDarkPrimary = Color(0xFF051E24),
        darkTextOnSoft = Color(0xFF7EE4F2),
        darkSoft = Color(0xFF102E38),
        darkLip = Color(0xFF148CA0)
    ),
    AMBER(
        id = "accent_amber",
        label = "Honey Amber",
        lightPrimary = Color(0xFFC97A08),
        onLightPrimary = Color.White,
        lightTextOnSoft = Color(0xFF965704),
        lightSoft = Color(0xFFFCEFD4),
        lightLip = Color(0xFF995A04),
        darkPrimary = Color(0xFFF5B82E),
        onDarkPrimary = Color(0xFF211603),
        darkTextOnSoft = Color(0xFFFDE08B),
        darkSoft = Color(0xFF36280E),
        darkLip = Color(0xFFB38010)
    ),
    ROSE(
        id = "accent_rose",
        label = "Crimson Rose",
        lightPrimary = Color(0xFFD13853),
        onLightPrimary = Color.White,
        lightTextOnSoft = Color(0xFF9E2239),
        lightSoft = Color(0xFFFDE5EA),
        lightLip = Color(0xFFA3223A),
        darkPrimary = Color(0xFFFB7189),
        onDarkPrimary = Color(0xFF26080E),
        darkTextOnSoft = Color(0xFFFDA4B5),
        darkSoft = Color(0xFF3B1822),
        darkLip = Color(0xFFC23E58)
    ),
    VIOLET(
        id = "accent_violet",
        label = "Plum Violet",
        lightPrimary = Color(0xFF7145D6),
        onLightPrimary = Color.White,
        lightTextOnSoft = Color(0xFF542EA8),
        lightSoft = Color(0xFFEFE8FF),
        lightLip = Color(0xFF522DA6),
        darkPrimary = Color(0xFFA78BFA),
        onDarkPrimary = Color(0xFF160B2E),
        darkTextOnSoft = Color(0xFFD8C7FF),
        darkSoft = Color(0xFF291E4A),
        darkLip = Color(0xFF7454C9)
    );

    companion object {
        fun fromId(id: String): AccentColorPreset {
            return entries.firstOrNull { it.id == id } ?: INDIGO
        }
    }
}

@Immutable
data class NumSparkPalette(
    // Active User Accent Tokens (Buttons, active tabs, selected chips, highlights)
    val emerald: Color,
    val emeraldDeep: Color, // High-contrast label text on emeraldSoft / card surfaces
    val emeraldSoft: Color,
    val accentLip: Color,   // Rich 3D underside lip for primary ChunkyButtons
    val onAccent: Color,    // Guaranteed readable foreground on top of emerald fill

    // Fixed Semantic Success Tokens (ALWAYS true green for correct answers & completed checks)
    val success: Color,
    val successDeep: Color,
    val successSoft: Color,
    val successLip: Color,
    val onSuccess: Color,

    // Fixed Semantic Info / Cool Secondary Tokens
    val sky: Color,
    val skyDeep: Color,
    val skySoft: Color,

    // Fixed Semantic Reward / Streak / Retry / Fever Gold Tokens
    val amber: Color,
    val amberDeep: Color,
    val amberSoft: Color,
    val amberLip: Color,
    val onAmber: Color,

    // Fixed Semantic Error / Danger / Lives Coral Tokens
    val coral: Color,
    val coralDeep: Color,
    val coralSoft: Color,
    val coralLip: Color,
    val onCoral: Color,

    // Fixed Semantic Study / Dojo / ELO Indigo Tokens
    val indigo: Color,
    val indigoDeep: Color,
    val indigoSoft: Color,

    // Neutral Structural Tokens
    val border: Color,
    val subtleSurface: Color,
    val keyShadow: Color,
    val isDark: Boolean
) {
    /**
     * Returns high-contrast ink or white for any filled button, pill, or banner background.
     */
    fun contentColorFor(fill: Color): Color {
        val luma = 0.299f * fill.red + 0.587f * fill.green + 0.114f * fill.blue
        return if (luma > 0.56f) Color(0xFF0A1220) else Color.White
    }

    /**
     * Returns a rich darkened 3D lip shade for any filled button or disc face.
     */
    fun lipColorFor(fill: Color): Color = Color(
        red = (fill.red * 0.72f).coerceIn(0f, 1f),
        green = (fill.green * 0.72f).coerceIn(0f, 1f),
        blue = (fill.blue * 0.72f).coerceIn(0f, 1f),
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
        onAmber = Color.White,
        coral = BrandCoral,
        coralDeep = BrandCoralDeep,
        coralSoft = BrandCoralSoft,
        coralLip = BrandCoralLip,
        onCoral = Color.White,
        indigo = Color(0xFF4F5CE6),
        indigoDeep = Color(0xFF3740B0),
        indigoSoft = Color(0xFFE8EBFF),
        border = HairlineBorder,
        subtleSurface = SoftGrayContainer,
        keyShadow = Color(0xFFCDC2AE),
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

    // Blend soft tints directly onto the active theme surface so pills naturally inherit
    // Warm Paper's cream warmth, Sage Mist's botanical calm, or Warm Espresso's dark richness.
    fun softTint(accent: Color, lightAlpha: Float = 0.11f, darkAlpha: Float = 0.17f): Color {
        val alpha = if (isDark) darkAlpha else lightAlpha
        val r = accent.red * alpha + surfacePreset.surface.red * (1f - alpha)
        val g = accent.green * alpha + surfacePreset.surface.green * (1f - alpha)
        val b = accent.blue * alpha + surfacePreset.surface.blue * (1f - alpha)
        return Color(r.coerceIn(0f, 1f), g.coerceIn(0f, 1f), b.coerceIn(0f, 1f), 1f)
    }

    val primarySoft = softTint(primaryMain, lightAlpha = 0.11f, darkAlpha = 0.18f)
    val successMain = if (isDark) Color(0xFF2ED182) else BrandSuccess
    val skyMain = if (isDark) Color(0xFF38BDF8) else BrandSky
    val amberMain = if (isDark) Color(0xFFFBBF24) else BrandAmber
    val coralMain = if (isDark) Color(0xFFF87171) else BrandCoral
    val indigoMain = if (isDark) Color(0xFF8BA0FF) else Color(0xFF4F5CE6)

    val successSoftHarmonized = softTint(successMain, lightAlpha = 0.12f, darkAlpha = 0.17f)
    val skySoftHarmonized = softTint(skyMain, lightAlpha = 0.10f, darkAlpha = 0.17f)
    val amberSoftHarmonized = softTint(amberMain, lightAlpha = 0.13f, darkAlpha = 0.18f)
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
            onTertiary = Color.White,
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
            onAmber = Color.White,
            coral = coralMain,
            coralDeep = BrandCoralDeep,
            coralSoft = coralSoftHarmonized,
            coralLip = BrandCoralLip,
            onCoral = Color.White,
            indigo = indigoMain,
            indigoDeep = Color(0xFF3740B0),
            indigoSoft = indigoSoftHarmonized,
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
