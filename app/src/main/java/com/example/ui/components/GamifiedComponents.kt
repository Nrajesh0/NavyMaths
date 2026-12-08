package com.example.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Backspace
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.LocalFireDepartment
import androidx.compose.material.icons.rounded.MonetizationOn
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.material3.ripple
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.State
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.drawscope.translate
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.ui.theme.AppThemeAtmosphere
import com.example.ui.theme.BricolageFontFamily
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.ui.theme.LocalNumSparkPalette
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin
import kotlin.random.Random

private val DefaultThemeStoryPhaseState: State<Float> = mutableFloatStateOf(0.25f)

/**
 * Shared 0..1 ambient story animation phase provided by [AtmosphericScreenCanvas].
 * Read strictly inside draw lambdas ([onDrawBehind]) so zero recompositions occur while
 * backdrops, hero cards, bento cards, and headers animate in synchronized 60fps story motion.
 */
internal val LocalThemeStoryPhase = staticCompositionLocalOf<State<Float>> {
    DefaultThemeStoryPhaseState
}

/**
 * 2026 Ambient Spatial Canvas wrapper: projects a whisper-soft radial aura behind the top
 * of each tab so borderless bento tiles feel luminous and grounded rather than flat.
 */
@Composable
fun AtmosphericScreenCanvas(
    modifier: Modifier = Modifier,
    auraColor: Color = LocalNumSparkPalette.current.emerald,
    contentAlignment: Alignment = Alignment.TopCenter,
    content: @Composable BoxScope.() -> Unit
) {
    val palette = LocalNumSparkPalette.current
    val isLifecycleStarted = rememberIsLifecycleStarted()
    val storyPhaseState: State<Float> = if (palette.atmosphere != AppThemeAtmosphere.NONE && isLifecycleStarted) {
        val infinite = rememberInfiniteTransition(label = "ui_atmosphere")
        infinite.animateFloat(
            initialValue = 0f,
            targetValue = 1f,
            animationSpec = infiniteRepeatable(
                animation = tween(durationMillis = 14000, easing = LinearEasing),
                repeatMode = RepeatMode.Restart
            ),
            label = "atmosphere_phase"
        )
    } else {
        remember { mutableFloatStateOf(0.25f) }
    }
    val resolvedAura = when (palette.atmosphere) {
        AppThemeAtmosphere.FREYA_BOREALIS_NIGHT -> Color(0xFF38BDF8)
        AppThemeAtmosphere.FREYA_GLACIER_PALACE -> Color(0xFF67E8F9)
        AppThemeAtmosphere.CINDERELLA_MIDNIGHT_BALL -> Color(0xFFFDE68A)
        AppThemeAtmosphere.CINDERELLA_GLASS_SLIPPER -> Color(0xFF60A5FA)
        AppThemeAtmosphere.AURELIA_LANTERN_NIGHT -> Color(0xFFFBBF24)
        AppThemeAtmosphere.AURELIA_SUNDROP_BLOOM -> Color(0xFF9333EA)
        AppThemeAtmosphere.NONE -> auraColor
    }
    val auraAlpha = when (palette.atmosphere) {
        AppThemeAtmosphere.FREYA_BOREALIS_NIGHT -> 0.17f
        AppThemeAtmosphere.FREYA_GLACIER_PALACE -> 0.20f
        AppThemeAtmosphere.CINDERELLA_MIDNIGHT_BALL -> 0.16f
        AppThemeAtmosphere.CINDERELLA_GLASS_SLIPPER -> 0.20f
        AppThemeAtmosphere.AURELIA_LANTERN_NIGHT -> 0.17f
        AppThemeAtmosphere.AURELIA_SUNDROP_BLOOM -> 0.11f
        AppThemeAtmosphere.NONE -> if (palette.isDark) 0.14f else 0.08f
    }
    CompositionLocalProvider(LocalThemeStoryPhase provides storyPhaseState) {
        Box(
            modifier = modifier
                .fillMaxSize()
                .background(MaterialTheme.colorScheme.background)
                .drawWithCache {
                    val auraCenter = Offset(size.width * 0.82f, size.height * 0.05f)
                    val auraRadius = (size.width * 0.85f).coerceAtLeast(1f)
                    val auraBrush = Brush.radialGradient(
                        colors = listOf(
                            resolvedAura.copy(alpha = auraAlpha),
                            Color.Transparent
                        ),
                        center = auraCenter,
                        radius = auraRadius
                    )
                    onDrawBehind {
                        drawCircle(
                            brush = auraBrush,
                            radius = auraRadius,
                            center = auraCenter
                        )
                    }
                },
            contentAlignment = contentAlignment
        ) {
            if (palette.atmosphere != AppThemeAtmosphere.NONE) {
                ThemeAtmosphereBackdrop(
                    atmosphere = palette.atmosphere,
                    phaseState = storyPhaseState
                )
            }
            content()
        }
    }
}

private val BACKDROP_ANCHORS_6 = floatArrayOf(0.10f, 0.88f, 0.26f, 0.74f, 0.48f, 0.92f)
private val BACKDROP_ANCHORS_7 = floatArrayOf(0.08f, 0.90f, 0.22f, 0.78f, 0.42f, 0.64f, 0.14f)
private val SUN_BLOSSOM_COLORS = listOf(
    Color(0xFFC084FC),
    Color(0xFFF472B6),
    Color(0xFFFBBF24),
    Color(0xFFA855F7)
)
private val backdropAuroraScratchPath = Path()
private val backdropPrismScratchPath = Path()
private val backdropCindyRibbonScratchPath = Path()
private val backdropStaircaseScratchPath = Path()
private val cardFiligreeScratchPath = Path()

/**
 * Subtle, battery-friendly full-screen ambient animation expressing the equipped
 * mascot UI atmosphere (Freya's northern lights & glacier crystals, Cinderella's midnight ball
 * & palace staircase crystal slipper quest, or Aurelia's lanterns & blossoms).
 * Reads [phaseState] strictly in the draw phase and caches Brushes/Paths via [drawWithCache]
 * so per-frame recompositions and GC allocations stay at zero.
 */
@Composable
fun ThemeAtmosphereBackdrop(
    atmosphere: AppThemeAtmosphere,
    modifier: Modifier = Modifier,
    phaseState: State<Float> = LocalThemeStoryPhase.current
) {
    if (atmosphere == AppThemeAtmosphere.NONE) return

    Box(
        modifier = modifier
            .fillMaxSize()
            .drawWithCache {
                val w = size.width
                val h = size.height
                val twoPi = (2.0 * PI).toFloat()

                // --- Restored Freya Borealis Night UI Brushes ---
                val borealisTopLeftCenter = Offset(w * 0.16f, h * 0.14f)
                val borealisTopLeftRadius = (w * 0.72f).coerceAtLeast(1f)
                val borealisTopLeftBrush = Brush.radialGradient(
                    colors = listOf(Color(0xFF5EEAD4).copy(alpha = 0.11f), Color.Transparent),
                    center = borealisTopLeftCenter,
                    radius = borealisTopLeftRadius
                )
                val borealisBotRightCenter = Offset(w * 0.84f, h * 0.84f)
                val borealisBotRightRadius = (w * 0.68f).coerceAtLeast(1f)
                val borealisBotRightBrush = Brush.radialGradient(
                    colors = listOf(Color(0xFFA78BFA).copy(alpha = 0.10f), Color.Transparent),
                    center = borealisBotRightCenter,
                    radius = borealisBotRightRadius
                )
                val borealisAuroraBrush = Brush.horizontalGradient(
                    colors = listOf(
                        Color.Transparent,
                        Color(0xFF5EEAD4).copy(alpha = 0.10f),
                        Color(0xFF38BDF8).copy(alpha = 0.13f),
                        Color(0xFFA78BFA).copy(alpha = 0.09f),
                        Color.Transparent
                    )
                )
                val borealisAuroraStroke = Stroke(width = h * 0.11f, cap = StrokeCap.Round)

                // --- Modern 2026 Elsa Liquid Ice Glass Depth Lenses & North Mountain Story Brushes ---
                val lightGlassLensRadiusA = (w * 0.76f).coerceAtLeast(1f)
                val lightGlassLensBrushA = Brush.radialGradient(
                    colors = listOf(
                        Color(0xFFFFFFFF).copy(alpha = 0.82f),
                        Color(0xFFBAE6FD).copy(alpha = 0.26f),
                        Color.Transparent
                    ),
                    center = Offset.Zero,
                    radius = lightGlassLensRadiusA
                )
                val lightGlassLensRadiusB = (w * 0.68f).coerceAtLeast(1f)
                val lightGlassLensBrushB = Brush.radialGradient(
                    colors = listOf(
                        Color(0xFF5EEAD4).copy(alpha = 0.22f),
                        Color(0xFF38BDF8).copy(alpha = 0.18f),
                        Color.Transparent
                    ),
                    center = Offset.Zero,
                    radius = lightGlassLensRadiusB
                )
                val lightGlassLensRadiusC = (w * 0.56f).coerceAtLeast(1f)
                val lightGlassLensBrushC = Brush.radialGradient(
                    colors = listOf(
                        Color(0xFFA78BFA).copy(alpha = 0.14f),
                        Color(0xFF7DD3FC).copy(alpha = 0.12f),
                        Color.Transparent
                    ),
                    center = Offset.Zero,
                    radius = lightGlassLensRadiusC
                )
                val glacierFrostRibbonBrush = Brush.horizontalGradient(
                    colors = listOf(
                        Color.Transparent,
                        Color(0xFF38BDF8).copy(alpha = 0.09f),
                        Color(0xFF5EEAD4).copy(alpha = 0.11f),
                        Color(0xFF7DD3FC).copy(alpha = 0.09f),
                        Color.Transparent
                    )
                )
                val glacierFrostRibbonStroke = Stroke(width = h * 0.095f, cap = StrokeCap.Round)

                // --- Cinderella Midnight Ball & Crystal Slipper Brushes ---
                val cindyBallBotLeftCenter = Offset(w * 0.18f, h * 0.85f)
                val cindyBallBotLeftRadius = (w * 0.76f).coerceAtLeast(1f)
                val cindyBallBotLeftBrush = Brush.radialGradient(
                    colors = listOf(Color(0xFF2563EB).copy(alpha = 0.22f), Color.Transparent),
                    center = cindyBallBotLeftCenter,
                    radius = cindyBallBotLeftRadius
                )
                val cindyChandelierLeftCenter = Offset(w * 0.14f, h * 0.05f)
                val cindyChandelierLeftRadius = (w * 0.60f).coerceAtLeast(1f)
                val cindyChandelierLeftBrush = Brush.radialGradient(
                    colors = listOf(
                        Color(0xFFFDE68A).copy(alpha = 0.20f),
                        Color(0xFFFBBF24).copy(alpha = 0.08f),
                        Color.Transparent
                    ),
                    center = cindyChandelierLeftCenter,
                    radius = cindyChandelierLeftRadius
                )
                val cindyChandelierRightCenter = Offset(w * 0.86f, h * 0.08f)
                val cindyChandelierRightRadius = (w * 0.66f).coerceAtLeast(1f)
                val cindyChandelierRightBrush = Brush.radialGradient(
                    colors = listOf(
                        Color(0xFFFDE68A).copy(alpha = 0.22f),
                        Color(0xFF60A5FA).copy(alpha = 0.08f),
                        Color.Transparent
                    ),
                    center = cindyChandelierRightCenter,
                    radius = cindyChandelierRightRadius
                )
                val cindyChandelierBeamBrush = Brush.verticalGradient(
                    colors = listOf(
                        Color(0xFFFDE68A).copy(alpha = 0.09f),
                        Color(0xFF60A5FA).copy(alpha = 0.03f),
                        Color.Transparent
                    ),
                    startY = 0f,
                    endY = h * 0.48f
                )
                val cindyFairyRibbonBrush = Brush.horizontalGradient(
                    colors = listOf(
                        Color.Transparent,
                        Color(0xFFFDE68A).copy(alpha = 0.16f),
                        Color(0xFF93C5FD).copy(alpha = 0.16f),
                        Color(0xFFFDE68A).copy(alpha = 0.12f),
                        Color.Transparent
                    )
                )
                val cindyFairyRibbonStroke = Stroke(width = h * 0.068f, cap = StrokeCap.Round)
                val cindyGlassRibbonBrush = Brush.linearGradient(
                    colors = listOf(
                        Color(0xFF3B82F6).copy(alpha = 0.12f),
                        Color(0xFFF59E0B).copy(alpha = 0.14f),
                        Color(0xFF60A5FA).copy(alpha = 0.15f),
                        Color.Transparent
                    ),
                    start = Offset(w * 0.85f, h * 0.12f),
                    end = Offset(w * 0.15f, h * 0.76f)
                )
                val cindyGlassRibbonStroke = Stroke(width = h * 0.042f, cap = StrokeCap.Round)
                val cindyGlassGoldBrush = Brush.radialGradient(
                    colors = listOf(
                        Color(0xFFFDE68A).copy(alpha = 0.26f),
                        Color(0xFF93C5FD).copy(alpha = 0.18f),
                        Color.Transparent
                    ),
                    center = Offset.Zero,
                    radius = lightGlassLensRadiusC
                )
                val cindySlipperSpotCenter = Offset(w * 0.78f, h * 0.70f)
                val cindySlipperSpotRadius = (w * 0.30f).coerceAtLeast(1f)
                val cindySlipperSpotBrush = Brush.radialGradient(
                    colors = listOf(
                        Color(0xFFFDE68A).copy(alpha = 0.32f),
                        Color(0xFF60A5FA).copy(alpha = 0.20f),
                        Color.Transparent
                    ),
                    center = cindySlipperSpotCenter,
                    radius = cindySlipperSpotRadius
                )
                val cindySlipperBeamBrush = Brush.verticalGradient(
                    colors = listOf(
                        Color.Transparent,
                        Color(0xFF3B82F6).copy(alpha = 0.08f),
                        Color(0xFFFDE68A).copy(alpha = 0.16f)
                    ),
                    startY = h * 0.36f,
                    endY = h * 0.73f
                )
                val cindyCoachWidth = (w * 0.26f).coerceAtLeast(52f)

                val lanternBotLeftCenter = Offset(w * 0.16f, h * 0.86f)
                val lanternBotLeftRadius = (w * 0.72f).coerceAtLeast(1f)
                val lanternBotLeftBrush = Brush.radialGradient(
                    colors = listOf(Color(0xFFA855F7).copy(alpha = 0.13f), Color.Transparent),
                    center = lanternBotLeftCenter,
                    radius = lanternBotLeftRadius
                )

                val sundropTopLeftCenter = Offset(w * 0.20f, h * 0.10f)
                val sundropTopLeftRadius = (w * 0.76f).coerceAtLeast(1f)
                val sundropTopLeftBrush = Brush.radialGradient(
                    colors = listOf(Color(0xFFFBBF24).copy(alpha = 0.14f), Color.Transparent),
                    center = sundropTopLeftCenter,
                    radius = sundropTopLeftRadius
                )
                val sundropBotRightCenter = Offset(w * 0.84f, h * 0.84f)
                val sundropBotRightRadius = (w * 0.70f).coerceAtLeast(1f)
                val sundropBotRightBrush = Brush.radialGradient(
                    colors = listOf(Color(0xFFC084FC).copy(alpha = 0.10f), Color.Transparent),
                    center = sundropBotRightCenter,
                    radius = sundropBotRightRadius
                )

                val stroke11 = 1.1.dp.toPx()
                val stroke14 = 1.4.dp.toPx()
                val stroke16 = 1.6.dp.toPx()
                val drift14 = 14.dp.toPx()
                val drift16 = 16.dp.toPx()
                val crestCenterHigh = Offset(w * 0.86f, h * 0.12f)
                val crestCenterBloom = Offset(w * 0.86f, h * 0.11f)
                val flakeRadii6 = FloatArray(6) { i -> (8f + (i % 3) * 3f).dp.toPx() }
                val starRadii6 = FloatArray(6) { i -> (4.5f + (i % 2) * 2.5f).dp.toPx() }
                val lanternUnits6 = FloatArray(6) { i -> (10f + (i % 3) * 3.5f).dp.toPx() }
                val blossomRadii7 = FloatArray(7) { i -> (7.5f + (i % 3) * 2f).dp.toPx() }
                val sunMoteRadii7 = FloatArray(7) { i -> (6f + (i % 2) * 2f).dp.toPx() }

                onDrawBehind {
                    val phase = phaseState.value
                    val angle = phase * twoPi
                    val flicker = 0.88f + 0.12f * sin(angle * 4f)

                    when (atmosphere) {
                        AppThemeAtmosphere.FREYA_BOREALIS_NIGHT -> {
                            drawCircle(
                                brush = borealisTopLeftBrush,
                                radius = borealisTopLeftRadius,
                                center = borealisTopLeftCenter,
                                alpha = flicker
                            )
                            drawCircle(
                                brush = borealisBotRightBrush,
                                radius = borealisBotRightRadius,
                                center = borealisBotRightCenter
                            )

                            val auroraSway = sin(angle) * w * 0.08f
                            backdropAuroraScratchPath.rewind()
                            backdropAuroraScratchPath.moveTo(-w * 0.05f, h * 0.22f)
                            backdropAuroraScratchPath.cubicTo(
                                w * 0.28f + auroraSway, h * 0.08f,
                                w * 0.72f - auroraSway, h * 0.26f,
                                w * 1.05f, h * 0.14f
                            )
                            drawPath(
                                path = backdropAuroraScratchPath,
                                brush = borealisAuroraBrush,
                                style = borealisAuroraStroke
                            )

                            drawFractalSnowflake(
                                center = crestCenterHigh,
                                radius = w * 0.21f,
                                rotationDeg = phase * 360f * 0.25f,
                                color = Color(0xFFBAE6FD).copy(alpha = 0.065f),
                                strokeWidth = stroke14,
                                detailed = true
                            )

                            for (i in 0 until 6) {
                                val p = (phase + i * 0.167f) % 1f
                                val fade = sin(p * PI).toFloat().coerceIn(0f, 1f)
                                val sx = w * BACKDROP_ANCHORS_6[i] + sin(angle + i * 1.5f) * (w * 0.036f)
                                val sy = h * (0.06f + p * 0.90f)
                                drawFractalSnowflake(
                                    center = Offset(sx, sy),
                                    radius = flakeRadii6[i],
                                    rotationDeg = (phase * 180f * (if (i % 2 == 0) 1f else -1f) + i * 35f) % 360f,
                                    color = Color(0xFFE0F2FE).copy(alpha = fade * 0.24f),
                                    strokeWidth = stroke11,
                                    detailed = i % 2 == 0
                                )
                            }

                            for (i in 0 until 6) {
                                val p = (phase * 1.25f + i * 0.18f) % 1f
                                val fade = sin(p * PI).toFloat().coerceIn(0f, 1f)
                                val mx = w * (0.08f + i * 0.165f) + cos(angle + i * 2.0f) * drift14
                                val my = h * (0.88f - p * 0.74f)
                                drawStarSpark(
                                    center = Offset(mx, my),
                                    r = starRadii6[i] * (0.7f + 0.3f * sin(angle * 3f + i)),
                                    color = if (i % 2 == 0) Color(0xFF67E8F9).copy(alpha = fade * 0.24f) else Color(0xFF5EEAD4).copy(alpha = fade * 0.20f)
                                )
                            }
                        }

                        AppThemeAtmosphere.FREYA_GLACIER_PALACE -> {
                            // 1. Glacial aurora depth lenses breathing beneath frosted liquid-glass cards
                            val ax = w * 0.22f + sin(angle) * w * 0.09f
                            val ay = h * 0.18f + cos(angle) * h * 0.05f
                            translate(ax, ay) {
                                drawCircle(
                                    brush = lightGlassLensBrushA,
                                    radius = lightGlassLensRadiusA,
                                    center = Offset.Zero
                                )
                            }
                            val bx = w * 0.82f - sin(angle) * w * 0.08f
                            val by = h * 0.62f + cos(angle * 0.5f) * h * 0.06f
                            translate(bx, by) {
                                drawCircle(
                                    brush = lightGlassLensBrushB,
                                    radius = lightGlassLensRadiusB,
                                    center = Offset.Zero,
                                    alpha = flicker
                                )
                            }
                            val cxOrb = w * 0.30f + cos(angle * 0.7f) * w * 0.07f
                            val cyOrb = h * 0.88f + sin(angle) * h * 0.04f
                            translate(cxOrb, cyOrb) {
                                drawCircle(
                                    brush = lightGlassLensBrushC,
                                    radius = lightGlassLensRadiusC,
                                    center = Offset.Zero
                                )
                            }

                            // 2. Soft Arctic Aurora Veil undulating gently across the upper sky
                            val frostWave = sin(angle) * (h * 0.035f)
                            backdropAuroraScratchPath.rewind()
                            backdropAuroraScratchPath.moveTo(-w * 0.05f, h * 0.20f)
                            backdropAuroraScratchPath.cubicTo(
                                w * 0.28f, h * 0.09f + frostWave,
                                w * 0.72f, h * 0.26f - frostWave,
                                w * 1.05f, h * 0.14f
                            )
                            drawPath(
                                path = backdropAuroraScratchPath,
                                brush = glacierFrostRibbonBrush,
                                style = glacierFrostRibbonStroke
                            )

                            // 3. Shaded 6-Fold Royal Frozen Crystal Crest watermark in the upper-right sky
                            drawRoyalSnowflakeCrest(
                                center = crestCenterBloom,
                                radius = w * 0.20f,
                                rotationDeg = (phase * 360f * 0.15f) % 360f,
                                primaryColor = Color(0xFF0284C7).copy(alpha = 0.09f),
                                accentColor = Color(0xFF38BDF8).copy(alpha = 0.12f),
                                strokeWidth = stroke14
                            )

                            // 4. Shaded Translucent Glacier Crystal Prisms anchored softly at the very bottom horizon
                            drawSculptedIceSpireCluster(
                                baseCenter = Offset(w * 0.82f, h * 0.98f),
                                width = w * 0.30f,
                                height = h * 0.16f,
                                litFacetColor = Color.White.copy(alpha = 0.38f),
                                shadowFacetColor = Color(0xFF38BDF8).copy(alpha = 0.11f)
                            )

                            // 5. Delicate drifting 6-point Frozen snowflakes & diamond-dust glints
                            for (i in 0 until 6) {
                                val p = (phase + i * 0.167f) % 1f
                                val fade = sin(p * PI).toFloat().coerceIn(0f, 1f)
                                val fx = w * (0.10f + i * 0.16f) + sin(angle * 1.25f + i * 1.4f) * drift14
                                val fy = h * (0.10f + p * 0.80f)
                                if (i % 2 == 0) {
                                    drawFractalSnowflake(
                                        center = Offset(fx, fy),
                                        radius = flakeRadii6[i] * 0.85f,
                                        rotationDeg = (phase * 140f + i * 45f) % 360f,
                                        color = Color(0xFF0284C7).copy(alpha = fade * 0.18f),
                                        strokeWidth = stroke11,
                                        detailed = true
                                    )
                                } else {
                                    drawStarSpark(
                                        center = Offset(fx, fy),
                                        r = starRadii6[i] * (0.82f + 0.20f * sin(angle * 3f + i)),
                                        color = Color(0xFF0284C7).copy(alpha = fade * 0.22f)
                                    )
                                }
                            }
                        }

                        AppThemeAtmosphere.CINDERELLA_MIDNIGHT_BALL -> {
                            // Deep royal sapphire floor glow & twin golden palace chandelier blooms
                            drawCircle(
                                brush = cindyBallBotLeftBrush,
                                radius = cindyBallBotLeftRadius,
                                center = cindyBallBotLeftCenter,
                                alpha = flicker
                            )
                            drawCircle(
                                brush = cindyChandelierLeftBrush,
                                radius = cindyChandelierLeftRadius,
                                center = cindyChandelierLeftCenter,
                                alpha = flicker
                            )
                            drawCircle(
                                brush = cindyChandelierRightBrush,
                                radius = cindyChandelierRightRadius,
                                center = cindyChandelierRightCenter,
                                alpha = 0.90f + 0.10f * cos(angle * 3f)
                            )

                            // Soft Palace Chandelier light beam cone fanning gently from the upper right vault
                            val beamShift = sin(angle) * w * 0.04f
                            backdropPrismScratchPath.rewind()
                            backdropPrismScratchPath.moveTo(w * 0.74f, 0f)
                            backdropPrismScratchPath.lineTo(w * 0.96f, 0f)
                            backdropPrismScratchPath.lineTo(w * 0.62f + beamShift, h * 0.48f)
                            backdropPrismScratchPath.lineTo(w * 0.24f + beamShift, h * 0.48f)
                            backdropPrismScratchPath.close()
                            drawPath(path = backdropPrismScratchPath, brush = cindyChandelierBeamBrush)

                            // Sweeping Bibbidi-Bobbidi golden & sapphire ballroom ribbon
                            val ribbonSway = sin(angle) * w * 0.06f
                            backdropCindyRibbonScratchPath.rewind()
                            backdropCindyRibbonScratchPath.moveTo(-w * 0.06f, h * 0.30f)
                            backdropCindyRibbonScratchPath.cubicTo(
                                w * 0.28f + ribbonSway, h * 0.15f,
                                w * 0.70f - ribbonSway, h * 0.36f,
                                w * 1.06f, h * 0.22f
                            )
                            drawPath(
                                path = backdropCindyRibbonScratchPath,
                                brush = cindyFairyRibbonBrush,
                                style = cindyFairyRibbonStroke
                            )

                            // Glowing XII Clockwork Mandala approaching midnight (11:59) + Midnight Chime Ripple
                            val chimePulse = (phase * 2f) % 1f
                            drawCircle(
                                color = Color(0xFFFDE68A).copy(alpha = (1f - chimePulse) * 0.16f),
                                radius = w * (0.22f + chimePulse * 0.16f),
                                center = crestCenterHigh,
                                style = Stroke(width = stroke11)
                            )
                            drawMidnightClockMandala(
                                center = crestCenterHigh,
                                radius = w * 0.22f,
                                phase = angle * 0.45f,
                                goldColor = Color(0xFFFDE68A).copy(alpha = 0.16f),
                                accentColor = Color(0xFF93C5FD).copy(alpha = 0.13f),
                                strokeWidth = stroke14
                            )

                            // Enchanted Pumpkin Coach gliding softly across the palace courtyard horizon
                            val coachTraverse = ((phase * 1.0f) % 1f)
                            val coachX = -w * 0.18f + coachTraverse * (w * 1.36f)
                            val coachAlpha = (sin(coachTraverse * PI).toFloat().coerceIn(0f, 1f)) * 0.21f
                            if (coachAlpha > 0.01f) {
                                drawPumpkinCoachSilhouette(
                                    center = Offset(coachX, h * 0.87f),
                                    width = cindyCoachWidth,
                                    phase = angle * 2.4f,
                                    goldColor = Color(0xFFFDE68A).copy(alpha = coachAlpha),
                                    carriageColor = Color(0xFF93C5FD).copy(alpha = coachAlpha * 0.90f),
                                    strokeWidth = stroke14
                                )
                            }

                            // Fluttering crystal butterflies & candlelit ballroom motes
                            for (i in 0 until 6) {
                                val p = (phase * 1.15f + i * 0.167f) % 1f
                                val fade = sin(p * PI).toFloat().coerceIn(0f, 1f)
                                val sx = w * BACKDROP_ANCHORS_6[i] + sin(angle + i * 1.4f) * drift14
                                val sy = h * (0.90f - p * 0.78f)
                                if (i == 1 || i == 4) {
                                    drawCrystalButterfly(
                                        center = Offset(sx, sy),
                                        wingspan = w * 0.056f,
                                        flapPhase = angle * 6f + i * 1.8f,
                                        tiltDeg = -16f + sin(angle + i) * 10f,
                                        primaryColor = Color(0xFF93C5FD),
                                        accentColor = Color(0xFFFDE68A),
                                        alpha = fade * 0.44f
                                    )
                                } else {
                                    drawStarSpark(
                                        center = Offset(sx, sy),
                                        r = starRadii6[i] * (0.75f + 0.25f * sin(angle * 3f + i)),
                                        color = if (i % 2 == 0) Color(0xFFFDE68A).copy(alpha = fade * 0.34f) else Color(0xFF93C5FD).copy(alpha = fade * 0.28f)
                                    )
                                }
                            }
                        }

                        AppThemeAtmosphere.CINDERELLA_GLASS_SLIPPER -> {
                            // Breathing crystal & royal champagne depth lenses
                            val ax = w * 0.22f + sin(angle) * w * 0.09f
                            val ay = h * 0.18f + cos(angle) * h * 0.05f
                            translate(ax, ay) {
                                drawCircle(brush = lightGlassLensBrushA, radius = lightGlassLensRadiusA, center = Offset.Zero)
                            }
                            val bx = w * 0.80f - sin(angle) * w * 0.08f
                            val by = h * 0.62f + cos(angle * 0.5f) * h * 0.06f
                            translate(bx, by) {
                                drawCircle(brush = lightGlassLensBrushB, radius = lightGlassLensRadiusB, center = Offset.Zero, alpha = flicker)
                            }
                            val cxOrb = w * 0.30f + cos(angle * 0.7f) * w * 0.07f
                            val cyOrb = h * 0.84f + sin(angle) * h * 0.04f
                            translate(cxOrb, cyOrb) {
                                drawCircle(brush = cindyGlassGoldBrush, radius = lightGlassLensRadiusC, center = Offset.Zero)
                            }

                            // 1. Swirling "Bibbidi-Bobbidi" Fairy Transformation Ribbon linking the 11:59 Clock Tower to the Lost Slipper
                            val ribbonWave = sin(angle) * w * 0.05f
                            backdropCindyRibbonScratchPath.rewind()
                            backdropCindyRibbonScratchPath.moveTo(w * 0.92f, h * 0.12f)
                            backdropCindyRibbonScratchPath.cubicTo(
                                w * 0.48f - ribbonWave, h * 0.24f,
                                w * 0.22f + ribbonWave, h * 0.52f,
                                cindySlipperSpotCenter.x, cindySlipperSpotCenter.y
                            )
                            drawPath(
                                path = backdropCindyRibbonScratchPath,
                                brush = cindyGlassRibbonBrush,
                                style = cindyGlassRibbonStroke
                            )

                            // 2. Grand Palace Marble Staircase & Classical Balustrade rising in perspective (h*0.64..0.78)
                            backdropStaircaseScratchPath.rewind()
                            val stepBaseY = h * 0.78f
                            val stepRise = h * 0.026f
                            backdropStaircaseScratchPath.moveTo(w * 0.08f, stepBaseY)
                            backdropStaircaseScratchPath.lineTo(w * 0.34f, stepBaseY)
                            backdropStaircaseScratchPath.lineTo(w * 0.34f, stepBaseY - stepRise)
                            backdropStaircaseScratchPath.lineTo(w * 0.60f, stepBaseY - stepRise)
                            backdropStaircaseScratchPath.lineTo(w * 0.60f, stepBaseY - stepRise * 2f)
                            backdropStaircaseScratchPath.lineTo(w * 0.86f, stepBaseY - stepRise * 2f)
                            backdropStaircaseScratchPath.lineTo(w * 0.86f, stepBaseY - stepRise * 3f)
                            backdropStaircaseScratchPath.lineTo(w, stepBaseY - stepRise * 3f)
                            drawPath(
                                path = backdropStaircaseScratchPath,
                                color = Color(0xFF1D4ED8).copy(alpha = 0.15f),
                                style = Stroke(width = stroke16, cap = StrokeCap.Round)
                            )
                            // Gilded carpet runner line along the palace steps
                            drawLine(
                                color = Color(0xFFD97706).copy(alpha = 0.18f),
                                start = Offset(w * 0.18f, stepBaseY - stepRise * 0.35f),
                                end = Offset(w * 0.92f, stepBaseY - stepRise * 3.1f),
                                strokeWidth = stroke14,
                                cap = StrokeCap.Round
                            )

                            // 3. Swaying Prismatic Refraction Beam & Resonance Rings around the Lost Crystal Stiletto Pump
                            val prismSway = sin(angle) * w * 0.035f
                            val slipperFloatY = sin(angle * 2f) * (h * 0.006f)
                            val activeSlipperCenter = Offset(cindySlipperSpotCenter.x, cindySlipperSpotCenter.y + slipperFloatY)
                            backdropPrismScratchPath.rewind()
                            backdropPrismScratchPath.moveTo(activeSlipperCenter.x - w * 0.07f, activeSlipperCenter.y)
                            backdropPrismScratchPath.lineTo(activeSlipperCenter.x + w * 0.07f, activeSlipperCenter.y)
                            backdropPrismScratchPath.lineTo(activeSlipperCenter.x + w * 0.18f + prismSway, h * 0.36f)
                            backdropPrismScratchPath.lineTo(activeSlipperCenter.x - w * 0.20f + prismSway, h * 0.36f)
                            backdropPrismScratchPath.close()
                            drawPath(path = backdropPrismScratchPath, brush = cindySlipperBeamBrush)

                            // 4. Stroke of Midnight XII Clock Tower + Expanding 12:00 Chime Shockwave Rings
                            for (ring in 0..1) {
                                val chimeP = (phase * 1.8f + ring * 0.5f) % 1f
                                drawCircle(
                                    color = Color(0xFF2563EB).copy(alpha = (1f - chimeP) * 0.13f),
                                    radius = w * (0.20f + chimeP * 0.16f),
                                    center = crestCenterBloom,
                                    style = Stroke(width = stroke11)
                                )
                            }
                            drawMidnightClockMandala(
                                center = crestCenterBloom,
                                radius = w * 0.22f,
                                phase = angle * 0.38f,
                                goldColor = Color(0xFF1D4ED8).copy(alpha = 0.12f),
                                accentColor = Color(0xFFD97706).copy(alpha = 0.11f),
                                strokeWidth = stroke14
                            )

                            // 5. Enchanted Pumpkin Coach gliding softly along the lower palace terrace before reverting at midnight
                            val coachTraverse = ((phase * 0.9f + 0.15f) % 1f)
                            val coachX = -w * 0.16f + coachTraverse * (w * 1.32f)
                            val coachAlpha = (sin(coachTraverse * PI).toFloat().coerceIn(0f, 1f)) * 0.16f
                            if (coachAlpha > 0.01f) {
                                drawPumpkinCoachSilhouette(
                                    center = Offset(coachX, h * 0.83f),
                                    width = cindyCoachWidth * 0.90f,
                                    phase = angle * 2.2f,
                                    goldColor = Color(0xFFD97706).copy(alpha = coachAlpha),
                                    carriageColor = Color(0xFF2563EB).copy(alpha = coachAlpha * 0.95f),
                                    strokeWidth = stroke14
                                )
                            }

                            // 6. The Lost High-Heel Crystal Stiletto Pump resting on the Grand Duke's Royal Velvet Cushion
                            drawCircle(
                                brush = cindySlipperSpotBrush,
                                radius = cindySlipperSpotRadius,
                                center = activeSlipperCenter,
                                alpha = flicker
                            )
                            val ringPulse = (phase * 2.2f) % 1f
                            drawOval(
                                color = Color(0xFFD97706).copy(alpha = (1f - ringPulse) * 0.22f),
                                topLeft = Offset(
                                    activeSlipperCenter.x - w * (0.10f + ringPulse * 0.08f),
                                    activeSlipperCenter.y + w * 0.04f - w * (0.03f + ringPulse * 0.025f)
                                ),
                                size = Size(
                                    w * (0.20f + ringPulse * 0.16f),
                                    w * (0.06f + ringPulse * 0.05f)
                                ),
                                style = Stroke(width = stroke11)
                            )
                            drawCrystalGlassSlipper(
                                center = activeSlipperCenter,
                                size = w * 0.165f,
                                flipped = false,
                                alpha = 0.42f,
                                outlineColor = Color(0xFF1D4ED8),
                                showRoyalCushion = true
                            )

                            // 7. Animated Fluttering Crystal Butterflies & Rising Diamond-Dust Sparks
                            for (i in 0 until 6) {
                                val p = (phase + i * 0.167f) % 1f
                                val fade = sin(p * PI).toFloat().coerceIn(0f, 1f)
                                val sx = w * (0.12f + i * 0.16f) + sin(angle * 1.3f + i * 1.5f) * drift14
                                val sy = h * (0.82f - p * 0.68f)
                                if (i % 2 == 0) {
                                    drawCrystalButterfly(
                                        center = Offset(sx, sy),
                                        wingspan = w * 0.058f,
                                        flapPhase = angle * 6.5f + i * 1.9f,
                                        tiltDeg = -18f + cos(angle + i) * 12f,
                                        primaryColor = Color(0xFF2563EB),
                                        accentColor = Color(0xFFD97706),
                                        alpha = fade * 0.36f
                                    )
                                } else {
                                    drawStarSpark(
                                        center = Offset(sx, sy),
                                        r = starRadii6[i] * (0.80f + 0.25f * sin(angle * 3f + i)),
                                        color = if (i == 1 || i == 5) Color(0xFFD97706).copy(alpha = fade * 0.34f) else Color(0xFF2563EB).copy(alpha = fade * 0.28f)
                                    )
                                }
                            }
                        }

                        AppThemeAtmosphere.AURELIA_LANTERN_NIGHT -> {
                            drawCircle(
                                brush = lanternBotLeftBrush,
                                radius = lanternBotLeftRadius,
                                center = lanternBotLeftCenter
                            )

                            drawSunCrestMandala(
                                center = crestCenterHigh,
                                radius = w * 0.22f,
                                rotationDeg = phase * 360f * 0.25f,
                                color = Color(0xFFFDE68A).copy(alpha = 0.055f),
                                strokeWidth = stroke14
                            )

                            for (i in 0 until 6) {
                                val p = (phase + i * 0.167f) % 1f
                                val fade = sin(p * PI).toFloat().coerceIn(0f, 1f)
                                val lx = w * BACKDROP_ANCHORS_6[i] + sin(angle + i * 1.4f) * (w * 0.032f)
                                val ly = h * (0.96f - p * 0.92f)
                                drawFloatingSkyLantern(
                                    center = Offset(lx, ly),
                                    sizeUnit = lanternUnits6[i],
                                    alpha = fade * 0.26f,
                                    flicker = flicker,
                                    softBokeh = i % 2 == 1,
                                    showSunCrest = false
                                )
                            }

                            for (i in 0 until 6) {
                                val p = (phase * 1.3f + i * 0.19f) % 1f
                                val fade = sin(p * PI).toFloat().coerceIn(0f, 1f)
                                val sx = w * (0.08f + i * 0.165f) + cos(angle + i * 2.1f) * drift14
                                val sy = h * (0.88f - p * 0.74f)
                                drawStarSpark(
                                    center = Offset(sx, sy),
                                    r = starRadii6[i] * (0.7f + 0.3f * sin(angle * 3f + i)),
                                    color = Color(0xFFFDE68A).copy(alpha = fade * 0.22f)
                                )
                            }
                        }

                        AppThemeAtmosphere.AURELIA_SUNDROP_BLOOM -> {
                            drawCircle(
                                brush = sundropTopLeftBrush,
                                radius = sundropTopLeftRadius,
                                center = sundropTopLeftCenter,
                                alpha = flicker
                            )
                            drawCircle(
                                brush = sundropBotRightBrush,
                                radius = sundropBotRightRadius,
                                center = sundropBotRightCenter
                            )

                            drawSunCrestMandala(
                                center = crestCenterBloom,
                                radius = w * 0.24f,
                                rotationDeg = phase * 360f * 0.25f,
                                color = Color(0xFFD97706).copy(alpha = 0.08f),
                                strokeWidth = stroke16
                            )

                            for (i in 0 until 7) {
                                val p = (phase + i * 0.143f) % 1f
                                val fade = sin(p * PI).toFloat().coerceIn(0f, 1f)
                                val fx = w * BACKDROP_ANCHORS_7[i] + sin(angle * 1.5f + i * 1.3f) * drift16
                                val fy = h * (0.06f + p * 0.88f)
                                if (i % 2 == 0) {
                                    drawMiniWildflower(
                                        center = Offset(fx, fy),
                                        radius = blossomRadii7[i],
                                        petalColor = SUN_BLOSSOM_COLORS[i % SUN_BLOSSOM_COLORS.size],
                                        centerColor = Color(0xFFFDE047),
                                        alpha = fade * 0.24f
                                    )
                                } else {
                                    drawStarSpark(
                                        center = Offset(fx, fy),
                                        r = sunMoteRadii7[i],
                                        color = Color(0xFFF59E0B).copy(alpha = fade * 0.22f)
                                    )
                                }
                            }
                        }

                        AppThemeAtmosphere.NONE -> Unit
                    }
                }
            }
    )
}

/**
 * 2026 Expressive Tab Header: tracked micro-kicker above tight-tracked Bricolage Grotesque display
 * title, paired with clean floating capsule actions.
 */
@Composable
fun AppTabHeader(
    title: String,
    subtitle: String? = null,
    onTitleClick: (() -> Unit)? = null,
    trailing: @Composable RowScope.() -> Unit = {},
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .statusBarsPadding()
            .padding(top = 12.dp, bottom = 2.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(
            modifier = Modifier
                .weight(1f)
                .padding(end = 12.dp)
                .then(
                    if (onTitleClick != null) {
                        Modifier.clickable(
                            interactionSource = remember { MutableInteractionSource() },
                            indication = null,
                            onClick = onTitleClick
                        )
                    } else Modifier
                ),
            verticalArrangement = Arrangement.spacedBy(2.dp)
        ) {
            val palette = LocalNumSparkPalette.current
            if (subtitle != null) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    if (palette.atmosphere == AppThemeAtmosphere.FREYA_GLACIER_PALACE ||
                        palette.atmosphere == AppThemeAtmosphere.FREYA_BOREALIS_NIGHT
                    ) {
                        val isBorealis = palette.atmosphere == AppThemeAtmosphere.FREYA_BOREALIS_NIGHT
                        Box(
                            modifier = Modifier
                                .size(16.dp)
                                .drawWithCache {
                                    val r = size.minDimension * 0.44f
                                    val sw = 1.05.dp.toPx()
                                    val pCol = if (isBorealis) Color(0xFF67E8F9) else Color(0xFF0284C7)
                                    val aCol = if (isBorealis) Color(0xFF5EEAD4) else Color(0xFF38BDF8)
                                    onDrawBehind {
                                        drawRoyalSnowflakeCrest(
                                            center = center,
                                            radius = r,
                                            rotationDeg = 0f,
                                            primaryColor = pCol,
                                            accentColor = aCol,
                                            strokeWidth = sw
                                        )
                                    }
                                }
                        )
                    } else if (palette.atmosphere == AppThemeAtmosphere.CINDERELLA_MIDNIGHT_BALL ||
                        palette.atmosphere == AppThemeAtmosphere.CINDERELLA_GLASS_SLIPPER
                    ) {
                        val isMidnight = palette.atmosphere == AppThemeAtmosphere.CINDERELLA_MIDNIGHT_BALL
                        Box(
                            modifier = Modifier
                                .size(18.dp)
                                .drawWithCache {
                                    val r = size.minDimension * 0.44f
                                    val sw = 1.1.dp.toPx()
                                    val slipperW = size.minDimension * 0.88f
                                    onDrawBehind {
                                        if (isMidnight) {
                                            drawMidnightClockMandala(
                                                center = center,
                                                radius = r,
                                                phase = 0.4f,
                                                goldColor = Color(0xFFFDE68A),
                                                accentColor = Color(0xFF93C5FD),
                                                strokeWidth = sw
                                            )
                                        } else {
                                            drawCrystalGlassSlipper(
                                                center = center,
                                                size = slipperW,
                                                flipped = false,
                                                alpha = 0.98f,
                                                outlineColor = Color(0xFF1D4ED8)
                                            )
                                            drawStarSpark(
                                                center = Offset(center.x + r * 0.52f, center.y - r * 0.48f),
                                                r = size.minDimension * 0.18f,
                                                color = Color(0xFFD97706)
                                            )
                                        }
                                    }
                                }
                        )
                    }
                    Text(
                        text = subtitle.uppercase(),
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontFamily = JetBrainsMonoFontFamily,
                            fontWeight = FontWeight.Bold,
                            letterSpacing = 0.9.sp,
                            fontSize = 11.5.sp
                        ),
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
            Text(
                text = title,
                style = MaterialTheme.typography.headlineLarge.copy(
                    fontFamily = BricolageFontFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = 29.sp,
                    letterSpacing = (-0.3).sp
                ),
                color = MaterialTheme.colorScheme.onBackground,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            content = trailing
        )
    }
}

/**
 * Clean 2026 editorial section heading with optional inline right action.
 */
@Composable
fun SectionHeader(
    title: String,
    modifier: Modifier = Modifier,
    trailing: @Composable (RowScope.() -> Unit)? = null
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 2.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = title,
            style = MaterialTheme.typography.titleLarge.copy(
                fontFamily = BricolageFontFamily,
                fontWeight = FontWeight.Bold,
                letterSpacing = (-0.15).sp
            ),
            color = MaterialTheme.colorScheme.onBackground,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.weight(1f)
        )
        if (trailing != null) {
            Spacer(Modifier.width(10.dp))
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                content = trailing
            )
        }
    }
}

/**
 * Clean tactile action row for grouped bento lists.
 */
@Composable
fun GroupedActionRow(
    icon: ImageVector,
    title: String,
    subtitle: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    iconTint: Color = MaterialTheme.colorScheme.onSurface,
    iconBg: Color = LocalNumSparkPalette.current.subtleSurface,
    trailingText: String? = null,
    trailingColor: Color = MaterialTheme.colorScheme.onSurfaceVariant,
    showChevron: Boolean = true,
    testTag: String = ""
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .then(if (testTag.isNotEmpty()) Modifier.testTag(testTag) else Modifier)
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = ripple(),
                onClick = onClick
            )
            .padding(horizontal = 18.dp, vertical = 15.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(42.dp)
                .clip(RoundedCornerShape(14.dp))
                .background(iconBg),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = iconTint,
                modifier = Modifier.size(20.dp)
            )
        }
        Spacer(Modifier.width(14.dp))
        Column(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(2.dp)
        ) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onSurface,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
        if (trailingText != null) {
            Spacer(Modifier.width(10.dp))
            Text(
                text = trailingText,
                style = MaterialTheme.typography.labelMedium.copy(
                    fontFamily = JetBrainsMonoFontFamily,
                    fontWeight = FontWeight.Bold
                ),
                color = trailingColor,
                maxLines = 1
            )
        }
        if (showChevron) {
            Spacer(Modifier.width(6.dp))
            Icon(
                imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowRight,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.55f),
                modifier = Modifier.size(20.dp)
            )
        }
    }
}

@Composable
private fun rememberSpatialGlassBorder(
    top: Color,
    bottom: Color,
    width: Dp
): BorderStroke = remember(top, bottom, width) {
    BorderStroke(
        width = width,
        brush = Brush.linearGradient(colors = listOf(top, bottom))
    )
}

/**
 * 2026 Borderless Tonal Bento Tile: relies on crisp surface contrast & generous 26dp squircle
 * geometry instead of noisy 1dp boxes on light themes, and transforms into translucent
 * Apple-inspired Liquid Glass panes with directional specular rims & top sheen on Freya's themes.
 */
@Composable
fun CleanCard(
    modifier: Modifier = Modifier,
    containerColor: Color = Color.Unspecified,
    borderColor: Color = Color.Unspecified,
    cornerRadius: Dp = 26.dp,
    contentPadding: PaddingValues = PaddingValues(18.dp),
    onClick: (() -> Unit)? = null,
    content: @Composable ColumnScope.() -> Unit
) {
    val palette = LocalNumSparkPalette.current
    val shape = RoundedCornerShape(cornerRadius)
    val resolvedContainer = when {
        containerColor != Color.Unspecified -> containerColor
        palette.isSpatialGlass -> palette.glassCardSurface
        else -> MaterialTheme.colorScheme.surface
    }
    val spatialGlassBorder = if (palette.isSpatialGlass) {
        rememberSpatialGlassBorder(palette.glassRimTop, palette.glassRimBottom, 0.95.dp)
    } else null
    val resolvedBorder = when {
        borderColor != Color.Unspecified && borderColor != palette.border ->
            BorderStroke(1.25.dp, borderColor)
        spatialGlassBorder != null -> spatialGlassBorder
        palette.cardAccentBorder != null ->
            BorderStroke(0.95.dp, palette.cardAccentBorder)
        palette.isDark ->
            BorderStroke(0.9.dp, Color.White.copy(alpha = 0.08f))
        else -> null
    }

    Surface(
        modifier = modifier
            .clip(shape)
            .then(
                if (onClick != null) {
                    Modifier.clickable(
                        interactionSource = remember { MutableInteractionSource() },
                        indication = ripple(),
                        onClick = onClick
                    )
                } else Modifier
            ),
        shape = shape,
        color = resolvedContainer,
        border = resolvedBorder,
        shadowElevation = if (palette.isDark || palette.isSpatialGlass) 0.dp else 1.5.dp
    ) {
        val isFreyaGlacier = palette.atmosphere == AppThemeAtmosphere.FREYA_GLACIER_PALACE
        val isFreyaBorealis = palette.atmosphere == AppThemeAtmosphere.FREYA_BOREALIS_NIGHT
        val isCindyBall = palette.atmosphere == AppThemeAtmosphere.CINDERELLA_MIDNIGHT_BALL
        val isCindySlipper = palette.atmosphere == AppThemeAtmosphere.CINDERELLA_GLASS_SLIPPER
        Column(
            modifier = Modifier
                .then(
                    if ((palette.isSpatialGlass && palette.glassSheenTop != Color.Unspecified) ||
                        isFreyaGlacier || isFreyaBorealis || isCindyBall || isCindySlipper
                    ) {
                        Modifier.drawWithCache {
                            val twoPi = (2.0 * PI).toFloat()
                            val sheenBrush = if (palette.isSpatialGlass && palette.glassSheenTop != Color.Unspecified) {
                                Brush.verticalGradient(
                                    colors = listOf(palette.glassSheenTop, Color.Transparent),
                                    startY = 0f,
                                    endY = size.height * 0.24f
                                )
                            } else if (isCindyBall) {
                                Brush.verticalGradient(
                                    colors = listOf(Color(0xFFFDE68A).copy(alpha = 0.06f), Color.Transparent),
                                    startY = 0f,
                                    endY = size.height * 0.24f
                                )
                            } else if (isFreyaBorealis) {
                                Brush.verticalGradient(
                                    colors = listOf(Color(0xFF67E8F9).copy(alpha = 0.06f), Color.Transparent),
                                    startY = 0f,
                                    endY = size.height * 0.24f
                                )
                            } else null
                            val prismGlowBrush = when {
                                isFreyaGlacier -> Brush.radialGradient(
                                    colors = listOf(
                                        Color(0xFF38BDF8).copy(alpha = 0.14f),
                                        Color(0xFF5EEAD4).copy(alpha = 0.07f),
                                        Color.Transparent
                                    ),
                                    center = Offset(size.width * 0.88f, size.height * 0.84f),
                                    radius = (size.width * 0.45f).coerceAtLeast(1f)
                                )
                                isCindySlipper -> Brush.radialGradient(
                                    colors = listOf(
                                        Color(0xFFFDE68A).copy(alpha = 0.14f),
                                        Color(0xFF93C5FD).copy(alpha = 0.06f),
                                        Color.Transparent
                                    ),
                                    center = Offset(size.width * 0.88f, size.height * 0.84f),
                                    radius = (size.width * 0.44f).coerceAtLeast(1f)
                                )
                                else -> null
                            }
                            val cornerInset = 10.dp.toPx()
                            val bracketLen = 13.dp.toPx()
                            val filigreeStroke = Stroke(width = 1.05.dp.toPx(), cap = StrokeCap.Round)
                            val filigreeColor = Color(0xFFFDE68A).copy(alpha = 0.30f)
                            val slipperSize = (size.minDimension * 0.26f).coerceIn(20.dp.toPx(), 32.dp.toPx())
                            val slipperCenter = Offset(size.width - 24.dp.toPx(), size.height - 20.dp.toPx())
                            val bobAmp = 1.6.dp.toPx()
                            val prismLineStroke = Stroke(width = 1.05.dp.toPx(), cap = StrokeCap.Round)
                            val prismLineColor = Color(0xFF2563EB).copy(alpha = 0.18f)
                            val stairGoldColor = Color(0xFFD97706).copy(alpha = 0.20f)
                            val minWideCardPx = 230.dp.toPx()
                            val minTallCardPx = 104.dp.toPx()
                            val crestStrokeW = 1.0.dp.toPx()
                            val sparkR35 = 3.5.dp.toPx()
                            val sparkR32 = 3.2.dp.toPx()
                            val stepRise4 = 4.dp.toPx()
                            onDrawBehind {
                                if (sheenBrush != null) {
                                    drawRect(brush = sheenBrush)
                                }
                                if (prismGlowBrush != null) {
                                    drawRect(brush = prismGlowBrush)
                                }
                                if ((isFreyaGlacier || isFreyaBorealis) &&
                                    size.width >= minWideCardPx &&
                                    size.height >= minTallCardPx
                                ) {
                                    // Cached shaded 6-fold Frozen crystal watermark tucked cleanly in the top-right of wide bento cards only
                                    val crestR = (size.minDimension * 0.16f).coerceIn(14.dp.toPx(), 24.dp.toPx())
                                    drawRoyalSnowflakeCrest(
                                        center = Offset(size.width - crestR * 1.15f, crestR * 1.15f),
                                        radius = crestR,
                                        rotationDeg = 0f,
                                        primaryColor = if (isFreyaBorealis) {
                                            Color(0xFF67E8F9).copy(alpha = 0.10f)
                                        } else {
                                            Color(0xFF0284C7).copy(alpha = 0.08f)
                                        },
                                        accentColor = if (isFreyaBorealis) {
                                            Color(0xFF5EEAD4).copy(alpha = 0.12f)
                                        } else {
                                            Color(0xFF38BDF8).copy(alpha = 0.11f)
                                        },
                                        strokeWidth = crestStrokeW
                                    )
                                } else if (isCindyBall) {
                                    // Royal ballroom gold filigree corner brackets + twinkling chandelier spark
                                    cardFiligreeScratchPath.rewind()
                                    cardFiligreeScratchPath.moveTo(cornerInset, cornerInset + bracketLen)
                                    cardFiligreeScratchPath.lineTo(cornerInset, cornerInset)
                                    cardFiligreeScratchPath.lineTo(cornerInset + bracketLen, cornerInset)
                                    cardFiligreeScratchPath.moveTo(size.width - cornerInset - bracketLen, size.height - cornerInset)
                                    cardFiligreeScratchPath.lineTo(size.width - cornerInset, size.height - cornerInset)
                                    cardFiligreeScratchPath.lineTo(size.width - cornerInset, size.height - cornerInset - bracketLen)
                                    drawPath(cardFiligreeScratchPath, filigreeColor, style = filigreeStroke)
                                    if (size.width > 120f && size.height > 72f) {
                                        drawStarSpark(
                                            center = Offset(cornerInset + 5.dp.toPx(), cornerInset + 5.dp.toPx()),
                                            r = sparkR35,
                                            color = Color(0xFFFDE68A).copy(alpha = 0.34f)
                                        )
                                    }
                                } else if (isCindySlipper && size.width > 115f && size.height > 68f) {
                                    // Top-left crystal filigree corner bracket + curling golden pumpkin-coach vine scroll
                                    cardFiligreeScratchPath.rewind()
                                    cardFiligreeScratchPath.moveTo(cornerInset, cornerInset + bracketLen)
                                    cardFiligreeScratchPath.lineTo(cornerInset, cornerInset)
                                    cardFiligreeScratchPath.lineTo(cornerInset + bracketLen, cornerInset)
                                    cardFiligreeScratchPath.quadraticTo(
                                        cornerInset + bracketLen * 1.45f,
                                        cornerInset + bracketLen * 0.45f,
                                        cornerInset + bracketLen * 1.15f,
                                        cornerInset + bracketLen * 0.72f
                                    )
                                    drawPath(cardFiligreeScratchPath, prismLineColor, style = prismLineStroke)
                                    drawStarSpark(
                                        center = Offset(cornerInset + bracketLen * 1.35f, cornerInset + 3.dp.toPx()),
                                        r = sparkR32,
                                        color = Color(0xFFD97706).copy(alpha = 0.34f)
                                    )

                                    // Bottom-right Palace Staircase terrace steps + Couture Stiletto Pump on Royal Cushion
                                    val stepY = slipperCenter.y + slipperSize * 0.44f
                                    cardFiligreeScratchPath.rewind()
                                    cardFiligreeScratchPath.moveTo(slipperCenter.x - slipperSize * 1.15f, stepY)
                                    cardFiligreeScratchPath.lineTo(slipperCenter.x - slipperSize * 0.48f, stepY)
                                    cardFiligreeScratchPath.lineTo(slipperCenter.x - slipperSize * 0.48f, stepY - stepRise4)
                                    cardFiligreeScratchPath.lineTo(slipperCenter.x + slipperSize * 0.65f, stepY - stepRise4)
                                    drawPath(cardFiligreeScratchPath, stairGoldColor, style = prismLineStroke)

                                    drawCrystalGlassSlipper(
                                        center = slipperCenter,
                                        size = slipperSize,
                                        flipped = false,
                                        alpha = 0.22f,
                                        outlineColor = Color(0xFF1D4ED8),
                                        showRoyalCushion = true
                                    )
                                    drawCrystalButterfly(
                                        center = Offset(
                                            slipperCenter.x - slipperSize * 0.52f,
                                            slipperCenter.y - slipperSize * 0.42f
                                        ),
                                        wingspan = (slipperSize * 0.44f).coerceAtLeast(10f),
                                        flapPhase = 0.8f,
                                        tiltDeg = -18f,
                                        primaryColor = Color(0xFF2563EB),
                                        accentColor = Color(0xFFD97706),
                                        alpha = 0.26f
                                    )
                                }
                            }
                        }
                    } else Modifier
                )
                .padding(contentPadding),
            content = content
        )
    }
}

/**
 * Signature 2026 Inverted Obsidian Spatial Hero Container: deep obsidian ink surface with an
 * internal luminous radial glow, ultra-fine top glass specular stroke, and live synchronized
 * story panorama animations on Freya's & Ella's themes.
 */
@Composable
fun ObsidianHeroCard(
    modifier: Modifier = Modifier,
    glowColor: Color = LocalNumSparkPalette.current.heroAccent,
    cornerRadius: Dp = 30.dp,
    contentPadding: PaddingValues = PaddingValues(20.dp),
    animateStoryArt: Boolean = true,
    onClick: (() -> Unit)? = null,
    content: @Composable ColumnScope.() -> Unit
) {
    val palette = LocalNumSparkPalette.current
    val storyPhaseState = LocalThemeStoryPhase.current
    val shape = RoundedCornerShape(cornerRadius)
    val isFreyaGlacierHero = palette.atmosphere == AppThemeAtmosphere.FREYA_GLACIER_PALACE
    val isFreyaBorealisHero = palette.atmosphere == AppThemeAtmosphere.FREYA_BOREALIS_NIGHT
    val isCindyBallHero = palette.atmosphere == AppThemeAtmosphere.CINDERELLA_MIDNIGHT_BALL
    val isCindySlipperHero = palette.atmosphere == AppThemeAtmosphere.CINDERELLA_GLASS_SLIPPER
    val hasStoryHeroArt = isFreyaGlacierHero || isFreyaBorealisHero || isCindyBallHero || isCindySlipperHero
    val heroBorder = when {
        palette.isSpatialGlass ->
            rememberSpatialGlassBorder(palette.heroRimTop, palette.heroRimBottom, 1.15.dp)
        palette.atmosphere == AppThemeAtmosphere.FREYA_BOREALIS_NIGHT ->
            BorderStroke(1.1.dp, Color(0xFF67E8F9).copy(alpha = 0.30f))
        palette.atmosphere == AppThemeAtmosphere.CINDERELLA_MIDNIGHT_BALL ->
            remember {
                BorderStroke(
                    width = 1.25.dp,
                    brush = Brush.linearGradient(
                        listOf(
                            Color(0xFFFDE68A).copy(alpha = 0.55f),
                            Color(0xFF60A5FA).copy(alpha = 0.34f),
                            Color(0xFFFDE68A).copy(alpha = 0.38f)
                        )
                    )
                )
            }
        palette.atmosphere != AppThemeAtmosphere.NONE ->
            BorderStroke(1.1.dp, Color(0xFFFBBF24).copy(alpha = 0.28f))
        else -> BorderStroke(1.dp, Color.White.copy(alpha = 0.10f))
    }
    Surface(
        modifier = modifier
            .fillMaxWidth()
            .clip(shape)
            .then(
                if (onClick != null) {
                    Modifier.clickable(
                        interactionSource = remember { MutableInteractionSource() },
                        indication = ripple(color = Color.White),
                        onClick = onClick
                    )
                } else Modifier
            ),
        shape = shape,
        color = palette.heroSurface,
        border = heroBorder,
        shadowElevation = if (palette.isDark || palette.isSpatialGlass) 0.dp else 8.dp
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .drawWithCache {
                    val twoPi = (2.0 * PI).toFloat()
                    val primaryCenter = Offset(size.width * 0.18f, size.height * 0.16f)
                    val primaryRadius = (size.width * 0.72f).coerceAtLeast(1f)
                    val primaryBrush = Brush.radialGradient(
                        colors = listOf(
                            glowColor.copy(alpha = if (palette.isSpatialGlass) 0.18f else 0.24f),
                            glowColor.copy(alpha = 0.04f),
                            Color.Transparent
                        ),
                        center = primaryCenter,
                        radius = primaryRadius
                    )
                    val secondaryCenter = Offset(size.width * 0.92f, size.height * 0.85f)
                    val secondaryRadius = (size.width * 0.45f).coerceAtLeast(1f)
                    val secondaryColor = if (palette.isSpatialGlass) palette.sky else palette.amber
                    val secondaryBrush = Brush.radialGradient(
                        colors = listOf(
                            secondaryColor.copy(alpha = if (palette.isSpatialGlass) 0.14f else 0.10f),
                            Color.Transparent
                        ),
                        center = secondaryCenter,
                        radius = secondaryRadius
                    )
                    val glassSpecularBrush = if (palette.isSpatialGlass || isCindyBallHero || isFreyaBorealisHero) {
                        Brush.verticalGradient(
                            colors = listOf(
                                when {
                                    isCindyBallHero -> Color(0xFFFDE68A).copy(alpha = 0.10f)
                                    isFreyaBorealisHero -> Color(0xFF67E8F9).copy(alpha = 0.08f)
                                    else -> Color.White.copy(alpha = 0.06f)
                                },
                                Color.White.copy(alpha = 0.01f),
                                Color.Transparent
                            ),
                            startY = 0f,
                            endY = size.height * 0.36f
                        )
                    } else null
                    val heroRibbonBrush = when {
                        isFreyaGlacierHero || isFreyaBorealisHero -> Brush.horizontalGradient(
                            colors = listOf(
                                Color.Transparent,
                                Color(0xFF38BDF8).copy(alpha = 0.10f),
                                Color(0xFF5EEAD4).copy(alpha = 0.13f),
                                Color(0xFF7DD3FC).copy(alpha = 0.10f),
                                Color.Transparent
                            )
                        )
                        isCindyBallHero || isCindySlipperHero -> Brush.horizontalGradient(
                            colors = listOf(
                                Color.Transparent,
                                Color(0xFFFDE68A).copy(alpha = 0.16f),
                                Color(0xFF93C5FD).copy(alpha = 0.18f),
                                Color.Transparent
                            )
                        )
                        else -> null
                    }
                    val heroMandalaCenter = Offset(size.width * 0.87f, size.height * 0.25f)
                    val heroMandalaRadius = (size.minDimension * 0.28f).coerceAtLeast(24f)
                    val heroFreyaCrestCenter = Offset(size.width * 0.86f, size.height * 0.24f)
                    val heroFreyaCrestRadius = (size.minDimension * 0.22f).coerceIn(22f, 44.dp.toPx())
                    val heroSlipperCenter = Offset(size.width * 0.86f, size.height * 0.74f)
                    val heroSlipperSize = (size.minDimension * 0.28f).coerceAtLeast(28f)
                    val heroCoachCenter = Offset(size.width * 0.16f, size.height * 0.84f)
                    val heroCoachWidth = (size.minDimension * 0.34f).coerceAtLeast(34f)
                    val heroStrokeW = 1.25.dp.toPx()
                    val freyaRibbonStroke = Stroke(width = 22.dp.toPx(), cap = StrokeCap.Round)
                    val cindyRibbonStroke = Stroke(width = 8.dp.toPx(), cap = StrokeCap.Round)
                    val cindyChimeStroke = Stroke(width = heroStrokeW * 0.8f)
                    val cindyFiligreeStroke = Stroke(width = heroStrokeW, cap = StrokeCap.Round)
                    val freyaCrestStrokeW = 1.1.dp.toPx()
                    val freyaFlakeStrokeW = 0.95.dp.toPx()
                    val freyaFlakeRadius = 7.dp.toPx()
                    val bob4Px = 4.dp.toPx()
                    val bob3Px = 3.dp.toPx()
                    val spark38Px = 3.8.dp.toPx()
                    val spark35Px = 3.5.dp.toPx()
                    val spark50Px = 5.dp.toPx()
                    val cornerIn = 12.dp.toPx()
                    val cornerArm = 16.dp.toPx()
                    onDrawBehind {
                        if (glassSpecularBrush != null) {
                            drawRect(brush = glassSpecularBrush)
                        }
                        drawCircle(
                            brush = primaryBrush,
                            radius = primaryRadius,
                            center = primaryCenter
                        )
                        drawCircle(
                            brush = secondaryBrush,
                            radius = secondaryRadius,
                            center = secondaryCenter
                        )
                        if (hasStoryHeroArt) {
                            val phase = if (animateStoryArt) storyPhaseState.value else 0.25f
                            val angle = phase * twoPi
                            if (isFreyaGlacierHero || isFreyaBorealisHero) {
                                // 1. Soft Northern Lights Aurora Veil gracefully framing the upper stage above all text
                                if (heroRibbonBrush != null) {
                                    val wave = sin(angle) * (size.height * 0.04f)
                                    cardFiligreeScratchPath.rewind()
                                    cardFiligreeScratchPath.moveTo(0f, size.height * 0.34f)
                                    cardFiligreeScratchPath.cubicTo(
                                        size.width * 0.32f, size.height * 0.16f + wave,
                                        size.width * 0.68f, size.height * 0.38f - wave,
                                        size.width, size.height * 0.20f
                                    )
                                    drawPath(
                                        path = cardFiligreeScratchPath,
                                        brush = heroRibbonBrush,
                                        style = freyaRibbonStroke
                                    )
                                }

                                // 2. Top-Right: Shaded 6-Fold Royal Frozen Crystal Crest watermark (tucked cleanly in upper corner)
                                drawRoyalSnowflakeCrest(
                                    center = heroFreyaCrestCenter,
                                    radius = heroFreyaCrestRadius,
                                    rotationDeg = (phase * 90f) % 360f,
                                    primaryColor = Color(0xFFBAE6FD).copy(alpha = 0.17f),
                                    accentColor = Color(0xFF38BDF8).copy(alpha = 0.15f),
                                    strokeWidth = freyaCrestStrokeW
                                )

                                // 3. Delicate floating miniature snowflakes & diamond star glints in the upper stage only (never over text)
                                val leftFlakeY = size.height * 0.32f + sin(angle * 2f) * bob4Px
                                drawFractalSnowflake(
                                    center = Offset(size.width * 0.14f, leftFlakeY),
                                    radius = freyaFlakeRadius,
                                    rotationDeg = (phase * 160f) % 360f,
                                    color = Color(0xFFBAE6FD).copy(alpha = 0.24f),
                                    strokeWidth = freyaFlakeStrokeW,
                                    detailed = true
                                )
                                drawStarSpark(
                                    center = Offset(size.width * 0.22f, size.height * 0.22f + cos(angle * 2f) * bob3Px),
                                    r = spark38Px * (0.75f + 0.25f * sin(angle * 3f)),
                                    color = Color(0xFF67E8F9).copy(alpha = 0.34f)
                                )
                                drawStarSpark(
                                    center = Offset(size.width * 0.76f, size.height * 0.38f + sin(angle * 2f) * bob3Px),
                                    r = spark35Px * (0.75f + 0.25f * cos(angle * 3f)),
                                    color = Color(0xFF5EEAD4).copy(alpha = 0.32f)
                                )
                            }
                            if (isCindyBallHero || isCindySlipperHero) {
                                // 1. Undulating Bibbidi-Bobbidi Golden & Sapphire Stardust Ribbon across the hero card
                                if (heroRibbonBrush != null) {
                                    val wave = sin(angle) * (size.height * 0.06f)
                                    cardFiligreeScratchPath.rewind()
                                    cardFiligreeScratchPath.moveTo(size.width * 0.08f, size.height * 0.72f)
                                    cardFiligreeScratchPath.cubicTo(
                                        size.width * 0.36f, size.height * 0.44f + wave,
                                        size.width * 0.64f, size.height * 0.62f - wave,
                                        size.width * 0.92f, size.height * 0.28f
                                    )
                                    drawPath(
                                        path = cardFiligreeScratchPath,
                                        brush = heroRibbonBrush,
                                        style = cindyRibbonStroke
                                    )
                                }

                                // 2. Top-Right: Live Ticking XII Midnight Clockwork Mandala + Expanding Chime Ripple
                                val chimePulse = (phase * 2f) % 1f
                                drawCircle(
                                    color = Color(0xFFFDE68A).copy(alpha = (1f - chimePulse) * 0.16f),
                                    radius = heroMandalaRadius * (1.0f + chimePulse * 0.45f),
                                    center = heroMandalaCenter,
                                    style = cindyChimeStroke
                                )
                                drawMidnightClockMandala(
                                    center = heroMandalaCenter,
                                    radius = heroMandalaRadius,
                                    phase = angle * 0.65f,
                                    goldColor = Color(0xFFFDE68A).copy(alpha = 0.18f),
                                    accentColor = Color(0xFF93C5FD).copy(alpha = 0.14f),
                                    strokeWidth = heroStrokeW
                                )

                                // 3. Bottom-Left: Subtle Enchanted Pumpkin Coach silhouette with spinning spoked wheels
                                drawPumpkinCoachSilhouette(
                                    center = heroCoachCenter,
                                    width = heroCoachWidth,
                                    phase = angle * 2.2f,
                                    goldColor = Color(0xFFFDE68A).copy(alpha = 0.15f),
                                    carriageColor = Color(0xFF93C5FD).copy(alpha = 0.14f),
                                    strokeWidth = heroStrokeW * 0.85f
                                )
                            }
                            if (isCindyBallHero) {
                                // Royal Ballroom Gilded Filigree Corner Brackets
                                cardFiligreeScratchPath.rewind()
                                cardFiligreeScratchPath.moveTo(cornerIn, cornerIn + cornerArm)
                                cardFiligreeScratchPath.lineTo(cornerIn, cornerIn)
                                cardFiligreeScratchPath.lineTo(cornerIn + cornerArm, cornerIn)
                                cardFiligreeScratchPath.moveTo(size.width - cornerIn - cornerArm, size.height - cornerIn)
                                cardFiligreeScratchPath.lineTo(size.width - cornerIn, size.height - cornerIn)
                                cardFiligreeScratchPath.lineTo(size.width - cornerIn, size.height - cornerIn - cornerArm)
                                drawPath(
                                    path = cardFiligreeScratchPath,
                                    color = Color(0xFFFDE68A).copy(alpha = 0.34f),
                                    style = cindyFiligreeStroke
                                )
                                drawCrystalButterfly(
                                    center = Offset(
                                        heroMandalaCenter.x - heroMandalaRadius * 1.15f + cos(angle) * bob4Px,
                                        heroMandalaCenter.y + heroMandalaRadius * 0.55f + sin(angle * 2f) * bob3Px
                                    ),
                                    wingspan = (heroMandalaRadius * 0.48f).coerceAtLeast(12f),
                                    flapPhase = angle * 6f,
                                    tiltDeg = -16f,
                                    primaryColor = Color(0xFF93C5FD),
                                    accentColor = Color(0xFFFDE68A),
                                    alpha = 0.34f
                                )
                            } else if (isCindySlipperHero) {
                                // Bottom-Right: Levitating Couture Stiletto Pump on Royal Cushion + Fluttering Crystal Butterfly
                                val floatOffset = sin(angle * 2f) * bob3Px
                                val activeSlipperPos = Offset(heroSlipperCenter.x, heroSlipperCenter.y + floatOffset)
                                drawCrystalGlassSlipper(
                                    center = activeSlipperPos,
                                    size = heroSlipperSize,
                                    flipped = false,
                                    alpha = 0.36f,
                                    outlineColor = Color(0xFF93C5FD),
                                    showRoyalCushion = true
                                )
                                drawCrystalButterfly(
                                    center = Offset(
                                        activeSlipperPos.x - heroSlipperSize * 0.62f + cos(angle) * bob3Px,
                                        activeSlipperPos.y - heroSlipperSize * 0.45f
                                    ),
                                    wingspan = (heroSlipperSize * 0.48f).coerceAtLeast(13f),
                                    flapPhase = angle * 6.5f,
                                    tiltDeg = -18f,
                                    primaryColor = Color(0xFF93C5FD),
                                    accentColor = Color(0xFFFDE68A),
                                    alpha = 0.38f
                                )
                                drawStarSpark(
                                    center = Offset(
                                        activeSlipperPos.x + heroSlipperSize * 0.34f,
                                        activeSlipperPos.y - heroSlipperSize * 0.38f
                                    ),
                                    r = spark50Px * (0.75f + 0.25f * cos(angle * 3f)),
                                    color = Color(0xFFFDE68A).copy(alpha = 0.44f)
                                )
                            }
                        }
                    }
                }
                .padding(contentPadding),
            content = content
        )
    }
}

/**
 * 2026 Tactile Spring Pill Button: sleek capsule geometry with elastic press-scale and subtle
 * top specular sheen (replaces outdated cartoon 3D drop-lip buttons everywhere).
 */
@Composable
fun ChunkyButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    containerColor: Color = LocalNumSparkPalette.current.emerald,
    lipColor: Color = LocalNumSparkPalette.current.accentLip,
    contentColor: Color = Color.Unspecified,
    leadingIcon: ImageVector? = null,
    enabled: Boolean = true,
    height: Dp = 52.dp,
    horizontalPadding: Dp = if (height <= 42.dp) 14.dp else 20.dp,
    testTag: String = ""
) {
    val palette = LocalNumSparkPalette.current
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()
    val haptic = LocalHapticFeedback.current

    val scale by animateFloatAsState(
        targetValue = if (isPressed && enabled) 0.965f else 1f,
        animationSpec = spring(dampingRatio = 0.65f, stiffness = Spring.StiffnessHigh),
        label = "pill_btn_scale"
    )

    val resolvedContentColor = if (contentColor == Color.Unspecified) {
        palette.contentColorFor(containerColor)
    } else {
        contentColor
    }
    val activeFill = if (enabled) containerColor else containerColor.copy(alpha = 0.35f)
    val labelSize = if (height <= 42.dp) 13.5.sp else 15.5.sp
    val iconSize = if (height <= 42.dp) 17.dp else 20.dp

    Surface(
        onClick = {
            if (enabled) {
                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                onClick()
            }
        },
        enabled = enabled,
        interactionSource = interactionSource,
        shape = RoundedCornerShape(50),
        color = activeFill,
        border = when {
            !enabled -> null
            palette.isSpatialGlass -> rememberSpatialGlassBorder(
                Color.White.copy(alpha = 0.62f),
                Color.White.copy(alpha = 0.16f),
                1.dp
            )
            else -> BorderStroke(0.8.dp, Color.White.copy(alpha = 0.18f))
        },
        shadowElevation = if (enabled && !palette.isDark && !palette.isSpatialGlass) 2.dp else 0.dp,
        modifier = modifier
            .height(height)
            .minimumInteractiveComponentSize()
            .graphicsLayer {
                scaleX = scale
                scaleY = scale
            }
            .then(if (testTag.isNotEmpty()) Modifier.testTag(testTag) else Modifier)
    ) {
        Row(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = horizontalPadding),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center
        ) {
            if (leadingIcon != null) {
                Icon(
                    imageVector = leadingIcon,
                    contentDescription = null,
                    tint = resolvedContentColor,
                    modifier = Modifier.size(iconSize)
                )
                Spacer(Modifier.width(6.dp))
            }
            Text(
                text = text,
                color = resolvedContentColor,
                maxLines = 1,
                softWrap = false,
                overflow = TextOverflow.Ellipsis,
                style = MaterialTheme.typography.titleMedium.copy(
                    fontFamily = BricolageFontFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = labelSize,
                    letterSpacing = 0.sp
                )
            )
        }
    }
}

/**
 * 2026 Full-Capsule Segmented Pill Switcher.
 */
@Composable
fun <T> SegmentedControl(
    options: List<T>,
    selected: T,
    labelFor: (T) -> String,
    tagFor: (T) -> String = { "" },
    onSelect: (T) -> Unit,
    modifier: Modifier = Modifier
) {
    val palette = LocalNumSparkPalette.current
    val glassBorder = if (palette.isSpatialGlass) {
        rememberSpatialGlassBorder(palette.glassRimTop, palette.glassRimBottom, 1.dp)
    } else null
    val selectedGlassBorder = if (palette.isSpatialGlass) {
        rememberSpatialGlassBorder(palette.glassRimTop, palette.glassRimBottom, 0.9.dp)
    } else null
    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(50),
        color = if (palette.isSpatialGlass) palette.glassSubtleSurface else palette.subtleSurface,
        border = glassBorder
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(4.dp),
            horizontalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            options.forEach { option ->
                val isSelected = option == selected
                val selectedFill = if (palette.isSpatialGlass) palette.glassCardSurface else MaterialTheme.colorScheme.surface
                val bg by animateColorAsState(
                    targetValue = if (isSelected) selectedFill else Color.Transparent,
                    animationSpec = tween(180),
                    label = "seg_bg"
                )
                val textColor by animateColorAsState(
                    targetValue = if (isSelected) MaterialTheme.colorScheme.onSurface
                    else MaterialTheme.colorScheme.onSurfaceVariant,
                    animationSpec = tween(180),
                    label = "seg_text"
                )
                val tag = tagFor(option)
                Surface(
                    onClick = { onSelect(option) },
                    modifier = Modifier
                        .weight(1f)
                        .height(38.dp)
                        .then(if (tag.isNotEmpty()) Modifier.testTag(tag) else Modifier),
                    shape = RoundedCornerShape(50),
                    color = bg,
                    border = if (isSelected) selectedGlassBorder else null,
                    shadowElevation = if (isSelected && !palette.isDark && !palette.isSpatialGlass) 2.dp else 0.dp
                ) {
                    Box(contentAlignment = Alignment.Center, modifier = Modifier.padding(horizontal = 8.dp)) {
                        Text(
                            text = labelFor(option),
                            color = textColor,
                            maxLines = 1,
                            softWrap = false,
                            overflow = TextOverflow.Ellipsis,
                            style = MaterialTheme.typography.labelLarge.copy(
                                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                                fontSize = 13.5.sp
                            )
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun StreakChip(streak: Int, modifier: Modifier = Modifier) {
    val palette = LocalNumSparkPalette.current
    Surface(
        modifier = modifier.height(38.dp),
        shape = RoundedCornerShape(50),
        color = if (palette.isSpatialGlass) palette.glassCardSurface else MaterialTheme.colorScheme.surface,
        border = if (palette.isSpatialGlass) {
            rememberSpatialGlassBorder(palette.glassRimTop, palette.glassRimBottom, 1.dp)
        } else null,
        shadowElevation = if (palette.isDark || palette.isSpatialGlass) 0.dp else 1.dp
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = Icons.Rounded.LocalFireDepartment,
                contentDescription = "Daily streak",
                tint = if (palette.isDark) palette.amber else palette.amberDeep,
                modifier = Modifier.size(16.dp)
            )
            Spacer(Modifier.width(4.dp))
            Text(
                text = "$streak",
                color = MaterialTheme.colorScheme.onSurface,
                maxLines = 1,
                softWrap = false,
                style = MaterialTheme.typography.labelLarge.copy(
                    fontFamily = JetBrainsMonoFontFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = 13.sp
                )
            )
        }
    }
}

@Composable
fun CoinsChip(coins: Int, modifier: Modifier = Modifier) {
    val palette = LocalNumSparkPalette.current
    Surface(
        modifier = modifier.height(38.dp),
        shape = RoundedCornerShape(50),
        color = if (palette.isSpatialGlass) palette.glassCardSurface else MaterialTheme.colorScheme.surface,
        border = if (palette.isSpatialGlass) {
            rememberSpatialGlassBorder(palette.glassRimTop, palette.glassRimBottom, 1.dp)
        } else null,
        shadowElevation = if (palette.isDark || palette.isSpatialGlass) 0.dp else 1.dp
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = Icons.Rounded.MonetizationOn,
                contentDescription = "Spark coins",
                tint = if (palette.isDark) palette.amber else palette.amberDeep,
                modifier = Modifier.size(16.dp)
            )
            Spacer(Modifier.width(4.dp))
            Text(
                text = "$coins",
                color = MaterialTheme.colorScheme.onSurface,
                maxLines = 1,
                softWrap = false,
                style = MaterialTheme.typography.labelLarge.copy(
                    fontFamily = JetBrainsMonoFontFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = 13.sp
                )
            )
        }
    }
}

/**
 * Combined floating Streak + Coins capsule for top headers.
 */
@Composable
fun UnifiedStatusPill(
    streak: Int,
    coins: Int,
    modifier: Modifier = Modifier
) {
    val palette = LocalNumSparkPalette.current
    val iconAmberTint = if (palette.isDark) palette.amber else palette.amberDeep
    Surface(
        modifier = modifier.height(38.dp),
        shape = RoundedCornerShape(50),
        color = if (palette.isSpatialGlass) palette.glassCardSurface else MaterialTheme.colorScheme.surface,
        border = when {
            palette.isSpatialGlass ->
                rememberSpatialGlassBorder(palette.glassRimTop, palette.glassRimBottom, 1.dp)
            palette.isDark -> BorderStroke(0.8.dp, Color.White.copy(alpha = 0.09f))
            else -> null
        },
        shadowElevation = if (palette.isDark || palette.isSpatialGlass) 0.dp else 1.5.dp
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = Icons.Rounded.LocalFireDepartment,
                    contentDescription = "Daily streak",
                    tint = iconAmberTint,
                    modifier = Modifier.size(15.dp)
                )
                Spacer(Modifier.width(3.dp))
                Text(
                    text = "$streak",
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 1,
                    style = MaterialTheme.typography.labelMedium.copy(
                        fontFamily = JetBrainsMonoFontFamily,
                        fontWeight = FontWeight.Bold
                    )
                )
            }
            Box(
                modifier = Modifier
                    .width(1.dp)
                    .height(13.dp)
                    .background(palette.border)
            )
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = Icons.Rounded.MonetizationOn,
                    contentDescription = "Spark coins",
                    tint = iconAmberTint,
                    modifier = Modifier.size(15.dp)
                )
                Spacer(Modifier.width(3.dp))
                Text(
                    text = "$coins",
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 1,
                    style = MaterialTheme.typography.labelMedium.copy(
                        fontFamily = JetBrainsMonoFontFamily,
                        fontWeight = FontWeight.Bold
                    )
                )
            }
        }
    }
}

@Composable
fun SettingsGearButton(
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val palette = LocalNumSparkPalette.current
    Box(
        modifier = modifier
            .minimumInteractiveComponentSize()
            .testTag("open_settings_button")
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null,
                onClick = onClick
            ),
        contentAlignment = Alignment.Center
    ) {
        Surface(
            shape = CircleShape,
            color = if (palette.isSpatialGlass) palette.glassCardSurface else MaterialTheme.colorScheme.surface,
            border = when {
                palette.isSpatialGlass ->
                    rememberSpatialGlassBorder(palette.glassRimTop, palette.glassRimBottom, 1.dp)
                palette.isDark -> BorderStroke(0.8.dp, Color.White.copy(alpha = 0.09f))
                else -> null
            },
            shadowElevation = if (palette.isDark || palette.isSpatialGlass) 0.dp else 1.5.dp,
            modifier = Modifier.size(38.dp)
        ) {
            Box(contentAlignment = Alignment.Center) {
                Icon(
                    imageVector = Icons.Rounded.Settings,
                    contentDescription = "Settings",
                    tint = MaterialTheme.colorScheme.onSurface,
                    modifier = Modifier.size(18.dp)
                )
            }
        }
    }
}

private data class ConfettiBit(
    val startX: Float,
    val speedY: Float,
    val drift: Float,
    val sizeDp: Float,
    val spin: Float,
    val color: Color,
    val circle: Boolean
)

@Composable
fun ConfettiBurstOverlay(
    triggerKey: Int,
    modifier: Modifier = Modifier
) {
    val palette = LocalNumSparkPalette.current
    val colors = remember(palette) {
        listOf(palette.emerald, palette.sky, palette.amber, palette.indigo, palette.coral)
    }
    val pieces = remember(triggerKey) {
        val rng = Random(triggerKey * 733 + 17)
        List(44) {
            ConfettiBit(
                startX = rng.nextFloat(),
                speedY = 0.65f + rng.nextFloat() * 0.85f,
                drift = (rng.nextFloat() - 0.5f) * 0.22f,
                sizeDp = 6f + rng.nextFloat() * 6f,
                spin = (rng.nextFloat() - 0.5f) * 480f,
                color = colors[rng.nextInt(colors.size)],
                circle = rng.nextBoolean()
            )
        }
    }
    val progress = remember(triggerKey) { Animatable(0f) }
    var active by remember(triggerKey) { mutableStateOf(triggerKey > 0) }

    LaunchedEffect(triggerKey) {
        if (triggerKey > 0) {
            active = true
            progress.snapTo(0f)
            progress.animateTo(1f, tween(2400, easing = LinearEasing))
            active = false
        }
    }

    if (active) {
        Canvas(modifier = modifier.fillMaxSize()) {
            val t = progress.value
            if (t >= 1f) return@Canvas
            val alpha = if (t > 0.72f) ((1f - t) / 0.28f).coerceIn(0f, 1f) else 1f
            pieces.forEach { p ->
                val x = (p.startX + sin(t * 5.5 + p.startX * 9.0).toFloat() * 0.035f + p.drift * t) * size.width
                val y = (-0.06f + t * 1.22f * p.speedY) * size.height
                val px = p.sizeDp * density
                if (y in -30f..(size.height + 30f)) {
                    if (p.circle) {
                        drawCircle(p.color.copy(alpha = alpha), px * 0.42f, Offset(x, y))
                    } else {
                        rotate(p.spin * t, Offset(x, y)) {
                            drawRect(
                                color = p.color.copy(alpha = alpha),
                                topLeft = Offset(x - px * 0.45f, y - px * 0.28f),
                                size = Size(px * 0.9f, px * 0.56f)
                            )
                        }
                    }
                }
            }
        }
    }
}

val LocalCalculatorNumpadLayout = staticCompositionLocalOf { false }

/**
 * 2026 Precision Tactile Numpad: sleek squircle keys with snappy elastic scale feedback.
 * Automatically respects Phone (1-2-3 top) vs Calculator (7-8-9 top) preference via [LocalCalculatorNumpadLayout].
 */
@Composable
fun CleanSpeedNumpad(
    onDigit: (String) -> Unit,
    onBackspace: () -> Unit,
    onClear: () -> Unit,
    onSubmit: () -> Unit,
    autoSubmitEnabled: Boolean,
    hapticsEnabled: Boolean,
    modifier: Modifier = Modifier,
    compact: Boolean = false
) {
    val palette = LocalNumSparkPalette.current
    val haptic = LocalHapticFeedback.current
    val calculatorLayout = LocalCalculatorNumpadLayout.current
    val keyHeight = if (compact) 48.dp else 56.dp
    val gridGap = if (compact) 6.dp else 8.dp
    val outerPad = if (compact) 8.dp else 10.dp

    fun buzz() {
        if (hapticsEnabled) haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
    }

    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(if (compact) 22.dp else 28.dp),
        color = if (palette.isSpatialGlass) palette.glassSubtleSurface else palette.subtleSurface,
        border = if (palette.isSpatialGlass) {
            rememberSpatialGlassBorder(palette.glassRimTop, palette.glassRimBottom, 1.dp)
        } else null
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(outerPad),
            verticalArrangement = Arrangement.spacedBy(gridGap)
        ) {
            val rows = if (calculatorLayout) {
                listOf(
                    listOf("7", "8", "9"),
                    listOf("4", "5", "6"),
                    listOf("1", "2", "3")
                )
            } else {
                listOf(
                    listOf("1", "2", "3"),
                    listOf("4", "5", "6"),
                    listOf("7", "8", "9")
                )
            }
            rows.forEach { row ->
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(gridGap)
                ) {
                    row.forEach { d ->
                        CleanKey(
                            label = d,
                            height = keyHeight,
                            modifier = Modifier
                                .weight(1f)
                                .testTag("numpad_$d"),
                            onClick = {
                                buzz()
                                onDigit(d)
                            }
                        )
                    }
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(gridGap)
            ) {
                CleanKey(
                    label = "C",
                    height = keyHeight,
                    containerColor = if (palette.isSpatialGlass) palette.glassSubtleSurface else MaterialTheme.colorScheme.surface.copy(alpha = 0.72f),
                    contentColor = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier
                        .weight(1f)
                        .testTag("numpad_clear"),
                    onClick = {
                        buzz()
                        onClear()
                    }
                )
                CleanKey(
                    label = "0",
                    height = keyHeight,
                    modifier = Modifier
                        .weight(1f)
                        .testTag("numpad_0"),
                    onClick = {
                        buzz()
                        onDigit("0")
                    }
                )
                if (autoSubmitEnabled) {
                    CleanIconKey(
                        icon = Icons.AutoMirrored.Rounded.Backspace,
                        contentDescription = stringResource(R.string.cd_backspace),
                        containerColor = if (palette.isSpatialGlass) palette.glassSubtleSurface else MaterialTheme.colorScheme.surface.copy(alpha = 0.72f),
                        contentColor = MaterialTheme.colorScheme.onSurfaceVariant,
                        height = keyHeight,
                        modifier = Modifier
                            .weight(1f)
                            .testTag("numpad_backspace"),
                        onClick = {
                            buzz()
                            onBackspace()
                        }
                    )
                } else {
                    CleanIconKey(
                        icon = Icons.Rounded.Check,
                        contentDescription = stringResource(R.string.cd_submit),
                        containerColor = palette.emerald,
                        contentColor = palette.onAccent,
                        height = keyHeight,
                        modifier = Modifier
                            .weight(1f)
                            .testTag("numpad_submit"),
                        onClick = {
                            buzz()
                            onSubmit()
                        }
                    )
                }
            }

            if (!autoSubmitEnabled) {
                CleanIconKey(
                    icon = Icons.AutoMirrored.Rounded.Backspace,
                    contentDescription = stringResource(R.string.cd_backspace),
                    containerColor = if (palette.isSpatialGlass) palette.glassSubtleSurface else MaterialTheme.colorScheme.surface.copy(alpha = 0.72f),
                    contentColor = MaterialTheme.colorScheme.onSurfaceVariant,
                    height = 46.dp,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("numpad_backspace"),
                    onClick = {
                        buzz()
                        onBackspace()
                    }
                )
            }
        }
    }
}

@Composable
private fun CleanKey(
    label: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    containerColor: Color = Color.Unspecified,
    contentColor: Color = MaterialTheme.colorScheme.onSurface,
    height: Dp = 56.dp
) {
    val palette = LocalNumSparkPalette.current
    val resolvedFill = when {
        containerColor != Color.Unspecified -> containerColor
        palette.isSpatialGlass -> palette.glassCardSurface
        else -> MaterialTheme.colorScheme.surface
    }
    val interactionSource = remember { MutableInteractionSource() }
    val pressed by interactionSource.collectIsPressedAsState()
    val scaleState = animateFloatAsState(
        targetValue = if (pressed) 0.94f else 1f,
        animationSpec = spring(dampingRatio = 0.6f, stiffness = Spring.StiffnessHigh),
        label = "clean_key_scale"
    )

    Surface(
        onClick = onClick,
        interactionSource = interactionSource,
        shape = RoundedCornerShape(18.dp),
        color = resolvedFill,
        border = when {
            palette.isSpatialGlass ->
                rememberSpatialGlassBorder(palette.glassRimTop, palette.glassRimBottom, 1.dp)
            palette.isDark -> BorderStroke(0.8.dp, Color.White.copy(alpha = 0.07f))
            else -> null
        },
        shadowElevation = if (palette.isDark || palette.isSpatialGlass) 0.dp else 1.dp,
        modifier = modifier
            .height(height)
            .graphicsLayer {
                val s = scaleState.value
                scaleX = s
                scaleY = s
            }
    ) {
        Box(contentAlignment = Alignment.Center) {
            Text(
                text = label,
                color = contentColor,
                style = MaterialTheme.typography.headlineMedium.copy(
                    fontFamily = JetBrainsMonoFontFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = 23.sp
                )
            )
        }
    }
}

@Composable
private fun CleanIconKey(
    icon: ImageVector,
    contentDescription: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    containerColor: Color,
    contentColor: Color,
    height: Dp = 56.dp
) {
    val palette = LocalNumSparkPalette.current
    val interactionSource = remember { MutableInteractionSource() }
    val pressed by interactionSource.collectIsPressedAsState()
    val scaleState = animateFloatAsState(
        targetValue = if (pressed) 0.94f else 1f,
        animationSpec = spring(dampingRatio = 0.6f, stiffness = Spring.StiffnessHigh),
        label = "clean_icon_scale"
    )

    Surface(
        onClick = onClick,
        interactionSource = interactionSource,
        shape = RoundedCornerShape(18.dp),
        color = containerColor,
        border = when {
            palette.isSpatialGlass ->
                rememberSpatialGlassBorder(palette.glassRimTop, palette.glassRimBottom, 1.dp)
            palette.isDark -> BorderStroke(0.8.dp, Color.White.copy(alpha = 0.07f))
            else -> null
        },
        shadowElevation = if (palette.isDark || palette.isSpatialGlass) 0.dp else 1.dp,
        modifier = modifier
            .height(height)
            .graphicsLayer {
                val s = scaleState.value
                scaleX = s
                scaleY = s
            }
    ) {
        Box(contentAlignment = Alignment.Center) {
            Icon(
                imageVector = icon,
                contentDescription = contentDescription,
                tint = contentColor,
                modifier = Modifier.size(23.dp)
            )
        }
    }
}
