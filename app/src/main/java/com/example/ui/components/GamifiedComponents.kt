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
    val resolvedAura = when (palette.atmosphere) {
        AppThemeAtmosphere.FREYA_BOREALIS_NIGHT -> Color(0xFF38BDF8)
        AppThemeAtmosphere.FREYA_GLACIER_PALACE -> Color(0xFF67E8F9)
        AppThemeAtmosphere.AURELIA_LANTERN_NIGHT -> Color(0xFFFBBF24)
        AppThemeAtmosphere.AURELIA_SUNDROP_BLOOM -> Color(0xFF9333EA)
        AppThemeAtmosphere.NONE -> auraColor
    }
    val auraAlpha = when (palette.atmosphere) {
        AppThemeAtmosphere.FREYA_BOREALIS_NIGHT -> 0.17f
        AppThemeAtmosphere.FREYA_GLACIER_PALACE -> 0.20f
        AppThemeAtmosphere.AURELIA_LANTERN_NIGHT -> 0.17f
        AppThemeAtmosphere.AURELIA_SUNDROP_BLOOM -> 0.11f
        AppThemeAtmosphere.NONE -> if (palette.isDark) 0.14f else 0.08f
    }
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
            ThemeAtmosphereBackdrop(atmosphere = palette.atmosphere)
        }
        content()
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

/**
 * Subtle, battery-friendly full-screen ambient animation expressing the equipped
 * mascot UI atmosphere (Freya's northern lights & glacier crystals, or Aurelia's lanterns & blossoms).
 * Reads [phaseState] strictly in the draw phase and caches Brushes/Paths via [drawWithCache]
 * so per-frame recompositions and GC allocations stay at zero.
 */
@Composable
fun ThemeAtmosphereBackdrop(
    atmosphere: AppThemeAtmosphere,
    modifier: Modifier = Modifier
) {
    if (atmosphere == AppThemeAtmosphere.NONE) return
    val isLifecycleStarted = rememberIsLifecycleStarted()
    val phaseState: State<Float> = if (isLifecycleStarted) {
        val infinite = rememberInfiniteTransition(label = "ui_atmosphere")
        infinite.animateFloat(
            initialValue = 0f,
            targetValue = 1f,
            animationSpec = infiniteRepeatable(
                animation = tween(durationMillis = 16000, easing = LinearEasing),
                repeatMode = RepeatMode.Restart
            ),
            label = "atmosphere_phase"
        )
    } else {
        remember { mutableFloatStateOf(0.25f) }
    }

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

                // --- Modern 2026 Elsa Liquid Ice Glass Depth Lenses ---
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
                        Color(0xFF5EEAD4).copy(alpha = 0.20f),
                        Color(0xFF38BDF8).copy(alpha = 0.16f),
                        Color.Transparent
                    ),
                    center = Offset.Zero,
                    radius = lightGlassLensRadiusB
                )
                val lightGlassLensRadiusC = (w * 0.56f).coerceAtLeast(1f)
                val lightGlassLensBrushC = Brush.radialGradient(
                    colors = listOf(
                        Color(0xFFA78BFA).copy(alpha = 0.12f),
                        Color(0xFF7DD3FC).copy(alpha = 0.10f),
                        Color.Transparent
                    ),
                    center = Offset.Zero,
                    radius = lightGlassLensRadiusC
                )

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
                            // Modern smooth glacial aurora depth lenses breathing beneath crisp white liquid-glass cards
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

                            // Crisp Elsa 6-point crystal watermark subtly etched behind the top glass corner
                            drawFractalSnowflake(
                                center = crestCenterBloom,
                                radius = w * 0.22f,
                                rotationDeg = phase * 360f * 0.14f,
                                color = Color(0xFF0284C7).copy(alpha = 0.055f),
                                strokeWidth = stroke14,
                                detailed = true
                            )

                            // Delicate minimalist drifting specular glints & tiny Elsa frost flakes
                            for (i in 0 until 5) {
                                val p = (phase + i * 0.20f) % 1f
                                val fade = sin(p * PI).toFloat().coerceIn(0f, 1f)
                                val fx = w * (0.12f + i * 0.19f) + sin(angle * 1.2f + i * 1.4f) * drift14
                                val fy = h * (0.10f + p * 0.82f)
                                if (i % 2 == 0) {
                                    drawFractalSnowflake(
                                        center = Offset(fx, fy),
                                        radius = flakeRadii6[i] * 0.78f,
                                        rotationDeg = (phase * 120f + i * 45f) % 360f,
                                        color = Color(0xFF0284C7).copy(alpha = fade * 0.12f),
                                        strokeWidth = stroke11,
                                        detailed = false
                                    )
                                } else {
                                    drawStarSpark(
                                        center = Offset(fx, fy),
                                        r = starRadii6[i] * 0.82f,
                                        color = Color.White.copy(alpha = fade * 0.65f)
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
            if (subtitle != null) {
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
            Text(
                text = title,
                style = MaterialTheme.typography.headlineLarge.copy(
                    fontFamily = BricolageFontFamily,
                    fontWeight = FontWeight.ExtraBold,
                    fontSize = 30.sp,
                    letterSpacing = (-0.9).sp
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
                letterSpacing = (-0.4).sp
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
        Column(
            modifier = Modifier
                .then(
                    if (palette.isSpatialGlass && palette.glassSheenTop != Color.Unspecified) {
                        Modifier.drawWithCache {
                            val sheenBrush = Brush.verticalGradient(
                                colors = listOf(palette.glassSheenTop, Color.Transparent),
                                startY = 0f,
                                endY = size.height * 0.26f
                            )
                            onDrawBehind {
                                drawRect(brush = sheenBrush)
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
 * internal luminous radial glow and ultra-fine top glass specular stroke.
 */
@Composable
fun ObsidianHeroCard(
    modifier: Modifier = Modifier,
    glowColor: Color = LocalNumSparkPalette.current.heroAccent,
    cornerRadius: Dp = 30.dp,
    contentPadding: PaddingValues = PaddingValues(20.dp),
    onClick: (() -> Unit)? = null,
    content: @Composable ColumnScope.() -> Unit
) {
    val palette = LocalNumSparkPalette.current
    val shape = RoundedCornerShape(cornerRadius)
    val heroBorder = when {
        palette.isSpatialGlass ->
            rememberSpatialGlassBorder(palette.heroRimTop, palette.heroRimBottom, 1.05.dp)
        palette.atmosphere == AppThemeAtmosphere.FREYA_BOREALIS_NIGHT ->
            BorderStroke(1.1.dp, Color(0xFF67E8F9).copy(alpha = 0.30f))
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
                    val primaryCenter = Offset(size.width * 0.18f, size.height * 0.16f)
                    val primaryRadius = (size.width * 0.72f).coerceAtLeast(1f)
                    val primaryBrush = Brush.radialGradient(
                        colors = listOf(
                            glowColor.copy(alpha = if (palette.isSpatialGlass) 0.34f else 0.28f),
                            glowColor.copy(alpha = 0.06f),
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
                            secondaryColor.copy(alpha = if (palette.isSpatialGlass) 0.18f else 0.10f),
                            Color.Transparent
                        ),
                        center = secondaryCenter,
                        radius = secondaryRadius
                    )
                    val glassSpecularBrush = if (palette.isSpatialGlass) {
                        Brush.verticalGradient(
                            colors = listOf(
                                Color.White.copy(alpha = 0.16f),
                                Color.White.copy(alpha = 0.03f),
                                Color.Transparent
                            ),
                            startY = 0f,
                            endY = size.height * 0.42f
                        )
                    } else null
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
                    letterSpacing = (-0.2).sp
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
                tint = palette.amber,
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
                tint = palette.amber,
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
                    tint = palette.amber,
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
                    tint = palette.amber,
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
    modifier: Modifier = Modifier
) {
    val palette = LocalNumSparkPalette.current
    val haptic = LocalHapticFeedback.current
    val calculatorLayout = LocalCalculatorNumpadLayout.current

    fun buzz() {
        if (hapticsEnabled) haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
    }

    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(28.dp),
        color = if (palette.isSpatialGlass) palette.glassSubtleSurface else palette.subtleSurface,
        border = if (palette.isSpatialGlass) {
            rememberSpatialGlassBorder(palette.glassRimTop, palette.glassRimBottom, 1.dp)
        } else null
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(10.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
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
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    row.forEach { d ->
                        CleanKey(
                            label = d,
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
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                CleanKey(
                    label = "C",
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
