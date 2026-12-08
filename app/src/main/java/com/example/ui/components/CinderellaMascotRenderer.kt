package com.example.ui.components

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.drawscope.scale
import androidx.compose.ui.graphics.drawscope.translate
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.sin

/**
 * CINDERELLA ("mascot_cinderella"): Midnight Princess
 *
 * Ground-up couture storybook Canvas renderer engineered with luxury proportions & silk physics:
 * - Sculpted asymmetrical side-parted golden honey waves, temple tendrils & coiled royal chignon
 *   encircled by a beveled sapphire satin headband
 * - Heart-oval porcelain portrait with airbrushed blush, winged sapphire eyes & rose-petal lips
 * - Slender anatomical neck, black velvet choker with gold-pearl cameo & pearl drop earrings
 * - Pleated off-the-shoulder translucent organza bertha collar over a princess-seamed corset
 * - Billowing satin ballgown with chiaroscuro fold shading, downward-draped ivory hip panniers &
 *   frothy scalloped petticoat peeking above unmistakable faceted Crystal Glass Slippers
 * - Continuous tapered arms in ivory opera gloves wielding a spinning prism-star Bibbidi wand
 */
private val cindyScratchPathA = Path()
private val cindyScratchPathB = Path()
private val cindyScratchPathC = Path()

private val CINDY_HAIR_COLORS = listOf(
    Color(0xFFFFF8D6),
    Color(0xFFF6C654),
    Color(0xFFD98A22),
    Color(0xFFA85F10)
)
private val CINDY_BUN_COLORS = listOf(
    Color(0xFFFFF6CC),
    Color(0xFFF2BC46),
    Color(0xFFC97818)
)
private val CINDY_SKIN_COLORS = listOf(
    Color(0xFFFFF8F3),
    Color(0xFFFFEFE6),
    Color(0xFFF3CFC0)
)
private val CINDY_BLUSH_COLORS = listOf(
    Color(0xFFF472B6).copy(alpha = 0.38f),
    Color(0xFFF472B6).copy(alpha = 0.14f),
    Color.Transparent
)
private val CINDY_IRIS_COLORS = listOf(
    Color(0xFF1E3A8A),
    Color(0xFF2563EB),
    Color(0xFF60A5FA),
    Color(0xFFBAE6FD)
)
private val CINDY_GLOVE_COLORS = listOf(
    Color(0xFFFFFFFF),
    Color(0xFFF1F7FF),
    Color(0xFFDCEAFB)
)
private val CINDY_SLIPPER_COLORS = listOf(
    Color.White.copy(alpha = 0.96f),
    Color(0xFFBAE6FD).copy(alpha = 0.86f),
    Color(0xFF60A5FA).copy(alpha = 0.68f)
)
private val CINDY_TIARA_COLORS = listOf(
    Color.White,
    Color(0xFFE0F2FE),
    Color(0xFF60A5FA)
)
private val CINDY_TIARA_HALO_COLORS = listOf(
    Color(0xFFFDE68A).copy(alpha = 0.54f),
    Color(0xFF93C5FD).copy(alpha = 0.34f),
    Color.Transparent
)
private val CINDY_FAIRY_RIBBON_COLORS = listOf(
    Color.Transparent,
    Color(0xFFFDE68A).copy(alpha = 0.62f),
    Color(0xFF93C5FD).copy(alpha = 0.56f),
    Color(0xFFFFFFFF).copy(alpha = 0.52f),
    Color.Transparent
)
private val CINDY_MIDNIGHT_HALO_COLORS = listOf(
    Color(0xFFFDE68A).copy(alpha = 0.24f),
    Color(0xFF3B82F6).copy(alpha = 0.18f),
    Color.Transparent
)
private val CINDY_FAIRY_SPARK_COLORS = listOf(
    Color(0xFFFEF08A),
    Color.White,
    Color(0xFFBAE6FD),
    Color(0xFFFDE68A)
)

/**
 * Per-mascot draw-phase Brush cache storing canonical-origin gradients keyed by canvas size
 * so 60–120fps animations avoid native Skia shader churn and per-frame allocations.
 */
internal class CinderellaBrushCache(val coat: MascotCoatColors) {
    private val champagneGold = Color(0xFFFDE68A)
    private val crystalMist = Color(0xFFF4F9FF)

    val groundColorsIdle = listOf(
        coat.body.copy(alpha = 0.36f),
        champagneGold.copy(alpha = 0.22f),
        Color.Transparent
    )
    val auraColorsIdle = listOf(
        coat.body.copy(alpha = 0.22f),
        champagneGold.copy(alpha = 0.15f),
        coat.accent.copy(alpha = 0.08f),
        Color.Transparent
    )
    val gownColors = listOf(coat.belly, coat.body, coat.shade)
    val pannierColors = listOf(
        Color.White.copy(alpha = 0.96f),
        crystalMist.copy(alpha = 0.84f),
        coat.belly.copy(alpha = 0.52f)
    )
    val pleatHighlightColors = listOf(
        Color.White.copy(alpha = 0.44f),
        champagneGold.copy(alpha = 0.16f),
        Color.White.copy(alpha = 0.05f)
    )
    val berthaColors = listOf(
        Color.White.copy(alpha = 0.96f),
        crystalMist.copy(alpha = 0.88f),
        coat.belly.copy(alpha = 0.58f)
    )
    val wandOrbColorsIdle = listOf(
        Color.White.copy(alpha = 0.95f),
        champagneGold.copy(alpha = 0.54f),
        coat.body.copy(alpha = 0.26f),
        Color.Transparent
    )
    val wandOrbColorsActive = listOf(
        Color.White.copy(alpha = 0.99f),
        champagneGold.copy(alpha = 0.78f),
        coat.body.copy(alpha = 0.40f),
        Color.Transparent
    )
    val fairyRibbonColors = listOf(
        champagneGold.copy(alpha = 0.92f),
        Color.White.copy(alpha = 0.78f),
        coat.body.copy(alpha = 0.50f),
        Color.Transparent
    )

    private var cachedW = -1f
    private var cachedH = -1f
    private var cachedHeadR = -1f
    private var cachedTiaraW = -1f
    private var cachedTiaraH = -1f

    lateinit var groundBrushIdle: Brush
    lateinit var auraBrushIdle: Brush
    lateinit var wandOrbBrushIdle: Brush
    lateinit var wandOrbBrushActive: Brush
    lateinit var eyeIrisBrush: Brush
    lateinit var blushBrush: Brush
    lateinit var fairyRibbonBrush: Brush
    lateinit var midnightHaloBrush: Brush

    lateinit var backHairBrush: Brush
    lateinit var chignonBrush: Brush
    lateinit var faceBrush: Brush
    lateinit var bangsBrush: Brush

    lateinit var tiaraHaloBrush: Brush
    lateinit var tiaraBrush: Brush

    fun ensureSizeBrushes(w: Float, h: Float) {
        if (w == cachedW && h == cachedH) return
        cachedW = w
        cachedH = h
        groundBrushIdle = Brush.radialGradient(
            colors = groundColorsIdle,
            center = Offset.Zero,
            radius = (w * 0.40f).coerceAtLeast(1f)
        )
        auraBrushIdle = Brush.radialGradient(
            colors = auraColorsIdle,
            center = Offset.Zero,
            radius = (w * 0.46f).coerceAtLeast(1f)
        )
        wandOrbBrushIdle = Brush.radialGradient(
            colors = wandOrbColorsIdle,
            center = Offset.Zero,
            radius = (w * 0.145f).coerceAtLeast(1f)
        )
        wandOrbBrushActive = Brush.radialGradient(
            colors = wandOrbColorsActive,
            center = Offset.Zero,
            radius = (w * 0.185f).coerceAtLeast(1f)
        )
        val eyeR = (w * 0.046f).coerceAtLeast(1f)
        eyeIrisBrush = Brush.verticalGradient(
            colors = CINDY_IRIS_COLORS,
            startY = -eyeR * 0.88f,
            endY = eyeR * 0.88f
        )
        blushBrush = Brush.radialGradient(
            colors = CINDY_BLUSH_COLORS,
            center = Offset.Zero,
            radius = (w * 0.056f).coerceAtLeast(1f)
        )
        fairyRibbonBrush = Brush.horizontalGradient(
            colors = CINDY_FAIRY_RIBBON_COLORS,
            startX = -w * 0.46f,
            endX = w * 0.46f
        )
        midnightHaloBrush = Brush.radialGradient(
            colors = CINDY_MIDNIGHT_HALO_COLORS,
            center = Offset.Zero,
            radius = (w * 0.47f).coerceAtLeast(1f)
        )
    }

    fun ensureHeadBrushes(headR: Float) {
        if (abs(headR - cachedHeadR) < 0.0005f) return
        cachedHeadR = headR
        backHairBrush = Brush.radialGradient(
            colors = CINDY_HAIR_COLORS,
            center = Offset(-headR * 0.18f, -headR * 0.32f),
            radius = (headR * 1.38f).coerceAtLeast(1f)
        )
        chignonBrush = Brush.radialGradient(
            colors = CINDY_BUN_COLORS,
            center = Offset(-headR * 0.14f, -headR * 0.20f),
            radius = (headR * 0.72f).coerceAtLeast(1f)
        )
        faceBrush = Brush.radialGradient(
            colors = CINDY_SKIN_COLORS,
            center = Offset(0f, -headR * 0.10f),
            radius = (headR * 1.15f).coerceAtLeast(1f)
        )
        bangsBrush = Brush.verticalGradient(
            colors = CINDY_HAIR_COLORS,
            startY = -headR * 1.18f,
            endY = headR * 0.56f
        )
    }

    fun ensureTiaraBrushes(tw: Float, th: Float, h: Float) {
        if (abs(tw - cachedTiaraW) < 0.0005f && h == cachedTiaraH) return
        cachedTiaraW = tw
        cachedTiaraH = h
        tiaraHaloBrush = Brush.radialGradient(
            colors = CINDY_TIARA_HALO_COLORS,
            center = Offset(0f, -th * 0.72f),
            radius = (tw * 0.52f).coerceAtLeast(1f)
        )
        tiaraBrush = Brush.verticalGradient(
            colors = CINDY_TIARA_COLORS,
            startY = -th * 1.24f,
            endY = h * 0.02f
        )
    }
}

private fun lerpFloat(a: Float, b: Float, t: Float): Float = a + (b - a) * t
private fun lerpOffset(a: Offset, b: Offset, t: Float): Offset =
    Offset(lerpFloat(a.x, b.x, t), lerpFloat(a.y, b.y, t))

internal fun DrawScope.drawCinderellaMascot(
    coat: MascotCoatColors,
    mood: PipMood,
    effectiveHat: String,
    isBlinking: Boolean,
    breath: Float,
    fxPhase: Float,
    jumpVal: Float,
    shiftX: Float,
    tiltDeg: Float,
    scaleX: Float,
    scaleY: Float,
    extraPose: Float,
    isTrickExcited: Boolean,
    w: Float,
    h: Float,
    cinderellaCache: CinderellaBrushCache? = null
) {
    val cache = cinderellaCache?.also { it.ensureSizeBrushes(w, h) }
    val isHappy = mood == PipMood.CHEER || mood == PipMood.VICTORY || mood == PipMood.FEVER
    val isFever = mood == PipMood.FEVER

    val gownPrimary = coat.body
    val gownDeep = coat.shade
    val gownLight = coat.belly
    val champagneGold = Color(0xFFFDE68A)
    val richGold = Color(0xFFF59E0B)
    val hairHighlight = Color(0xFFFFF8D6)
    val hairShade = Color(0xFFB46914)
    val skinLight = Color(0xFFFFF6F0)
    val skinShade = Color(0xFFF0C7B5)
    val velvetBlack = Color(0xFF121726)
    val inkDeep = Color(0xFF15224A)
    val contourW = (w * 0.0095f).coerceAtLeast(0.85f)

    // Regal 3/4 ballroom waltz hover, poise tilt & silk dress lag
    val hoverSpeed = if (isHappy || isTrickExcited) 1.28f else 1.0f
    val floatX = sin(fxPhase * 0.62f * hoverSpeed) * w * 0.015f
    val floatY = -sin(fxPhase * 1.08f * hoverSpeed) * h * 0.018f - h * 0.010f
    val poiseTilt = sin(fxPhase * 0.80f * hoverSpeed) * 2.2f

    val cx = w * 0.5f + floatX + shiftX * w
    val dy = floatY - jumpVal * h * 0.082f
    val squashX = (1f + (breath - 0.5f) * 0.014f - jumpVal * 0.020f) * scaleX
    val squashY = (1f - (breath - 0.5f) * 0.014f + jumpVal * 0.024f) * scaleY

    // Secondary fabric lag from horizontal glide or tilt momentum
    val velocityLag = (-shiftX * 0.34f - (tiltDeg / 360f) * 0.14f).coerceIn(-0.08f, 0.08f) * w

    // =========================================================================
    // 0. BALLROOM MARBLE REFLECTION & GOLDEN FAIRY CREST AURA
    // =========================================================================
    val shScale = (1f - jumpVal * 0.18f - (-floatY / h).coerceAtLeast(0f) * 0.80f).coerceIn(0.48f, 1f)
    val groundY = h * 0.916f
    if (cache != null && extraPose <= 0.001f) {
        translate(left = cx, top = groundY) {
            scale(scale = shScale, pivot = Offset.Zero) {
                drawOval(
                    brush = cache.groundBrushIdle,
                    topLeft = Offset(-w * 0.37f, -h * 0.042f),
                    size = Size(w * 0.74f, h * 0.084f)
                )
            }
        }
    } else {
        drawOval(
            brush = Brush.radialGradient(
                colors = listOf(
                    gownPrimary.copy(alpha = 0.36f + extraPose * 0.22f),
                    champagneGold.copy(alpha = 0.22f),
                    Color.Transparent
                ),
                center = Offset(cx, groundY),
                radius = w * 0.40f * shScale
            ),
            topLeft = Offset(cx - w * 0.37f * shScale, groundY - h * 0.042f * shScale),
            size = Size(w * 0.74f * shScale, h * 0.084f * shScale)
        )
    }
    drawOval(
        color = champagneGold.copy(alpha = 0.42f + extraPose * 0.34f),
        topLeft = Offset(cx - w * 0.26f * shScale, groundY - h * 0.019f * shScale),
        size = Size(w * 0.52f * shScale, h * 0.038f * shScale),
        style = Stroke(width = (w * 0.0075f).coerceAtLeast(0.75f))
    )

    val auraCenter = Offset(cx, h * 0.50f + dy)
    val auraR = w * (0.46f + extraPose * 0.08f + sin(fxPhase) * 0.014f)
    if (cache != null && extraPose <= 0.001f) {
        val auraScale = auraR / (w * 0.46f)
        translate(left = auraCenter.x, top = auraCenter.y) {
            scale(scale = auraScale, pivot = Offset.Zero) {
                drawCircle(brush = cache.auraBrushIdle, radius = w * 0.46f, center = Offset.Zero)
            }
        }
    } else {
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(
                    gownPrimary.copy(alpha = 0.22f + extraPose * 0.20f),
                    champagneGold.copy(alpha = 0.15f + extraPose * 0.12f),
                    coat.accent.copy(alpha = 0.08f),
                    Color.Transparent
                ),
                center = auraCenter,
                radius = auraR
            ),
            radius = auraR,
            center = auraCenter
        )
    }

    if (extraPose > 0.06f || isHappy) {
        val clockAlpha = (0.22f + extraPose * 0.42f + if (isFever) 0.16f else 0f).coerceIn(0f, 0.72f)
        drawMidnightClockMandala(
            center = auraCenter,
            radius = w * (0.37f + extraPose * 0.06f),
            phase = fxPhase,
            goldColor = champagneGold.copy(alpha = clockAlpha),
            accentColor = gownLight.copy(alpha = clockAlpha * 0.85f),
            strokeWidth = (w * 0.009f).coerceAtLeast(0.85f)
        )
    }

    rotate(degrees = tiltDeg + poiseTilt, pivot = Offset(cx, h * 0.54f + dy)) {
        val headR = w * 0.184f * ((squashX + squashY) * 0.5f)
        cache?.ensureHeadBrushes(headR)
        val headCenterY = h * 0.312f + dy
        val headTop = headCenterY - headR
        val chinY = headCenterY + headR * 0.96f
        val shoulderY = chinY + h * 0.044f
        val waistY = shoulderY + h * 0.118f * squashY
        val hemY = h * 0.862f + dy * 0.60f

        // =========================================================================
        // 1. COUTURE CHIGNON BUN UPDO, SAPPHIRE SATIN HEADBAND & NAPE LOCKS
        // =========================================================================
        val bunCenter = Offset(cx, headTop - headR * 0.28f)
        val bunRx = headR * 0.47f
        val bunRy = headR * 0.36f
        if (cache != null) {
            translate(left = bunCenter.x, top = bunCenter.y) {
                drawOval(
                    brush = cache.chignonBrush,
                    topLeft = Offset(-bunRx, -bunRy),
                    size = Size(bunRx * 2f, bunRy * 2f)
                )
            }
        } else {
            drawOval(
                brush = Brush.radialGradient(
                    colors = CINDY_BUN_COLORS,
                    center = Offset(bunCenter.x - bunRx * 0.14f, bunCenter.y - bunRy * 0.20f),
                    radius = bunRx * 1.4f
                ),
                topLeft = Offset(bunCenter.x - bunRx, bunCenter.y - bunRy),
                size = Size(bunRx * 2f, bunRy * 2f)
            )
        }
        // Ribbed twisted chignon fold lines + top silk sheen
        for (rib in -1..1) {
            val offsetX = rib * bunRx * 0.28f
            val ribArc = cindyScratchPathB.apply {
                rewind()
                moveTo(bunCenter.x - bunRx * 0.58f + offsetX * 0.25f, bunCenter.y + bunRy * 0.25f)
                quadraticTo(
                    bunCenter.x + offsetX,
                    bunCenter.y - bunRy * 0.55f,
                    bunCenter.x + bunRx * 0.56f + offsetX * 0.25f,
                    bunCenter.y + bunRy * 0.18f
                )
            }
            drawPath(
                path = ribArc,
                color = if (rib == 0) hairHighlight.copy(alpha = 0.72f) else hairShade.copy(alpha = 0.38f),
                style = Stroke(width = (w * 0.008f).coerceAtLeast(0.7f), cap = StrokeCap.Round)
            )
        }
        drawOval(
            color = hairShade.copy(alpha = 0.78f),
            topLeft = Offset(bunCenter.x - bunRx, bunCenter.y - bunRy),
            size = Size(bunRx * 2f, bunRy * 2f),
            style = Stroke(width = contourW * 0.88f)
        )

        // Beveled 3D Sky-Sapphire Satin Headband cradling the chignon cleanly
        val bandTop = headTop - headR * 0.08f
        drawArc(
            color = gownDeep,
            startAngle = 194f,
            sweepAngle = 152f,
            useCenter = false,
            topLeft = Offset(cx - headR * 0.94f, bandTop),
            size = Size(headR * 1.88f, headR * 0.86f),
            style = Stroke(width = (w * 0.032f).coerceAtLeast(2.4f), cap = StrokeCap.Round)
        )
        drawArc(
            color = gownPrimary,
            startAngle = 196f,
            sweepAngle = 148f,
            useCenter = false,
            topLeft = Offset(cx - headR * 0.92f, bandTop - headR * 0.01f),
            size = Size(headR * 1.84f, headR * 0.84f),
            style = Stroke(width = (w * 0.023f).coerceAtLeast(1.8f), cap = StrokeCap.Round)
        )
        drawArc(
            color = Color.White.copy(alpha = 0.82f),
            startAngle = 216f,
            sweepAngle = 108f,
            useCenter = false,
            topLeft = Offset(cx - headR * 0.86f, bandTop + headR * 0.01f),
            size = Size(headR * 1.72f, headR * 0.76f),
            style = Stroke(width = (w * 0.0075f).coerceAtLeast(0.75f), cap = StrokeCap.Round)
        )

        // Soft full honey-blonde hair silhouette behind ears & crown
        if (cache != null) {
            translate(left = cx, top = headCenterY) {
                drawOval(
                    brush = cache.backHairBrush,
                    topLeft = Offset(-headR * 1.07f, -headR * 1.05f),
                    size = Size(headR * 2.14f, headR * 1.98f)
                )
            }
        } else {
            drawOval(
                brush = Brush.radialGradient(
                    colors = CINDY_HAIR_COLORS,
                    center = Offset(cx - headR * 0.18f, headCenterY - headR * 0.32f),
                    radius = headR * 1.38f
                ),
                topLeft = Offset(cx - headR * 1.07f, headCenterY - headR * 1.05f),
                size = Size(headR * 2.14f, headR * 1.98f)
            )
        }
        drawOval(
            color = hairShade.copy(alpha = 0.74f),
            topLeft = Offset(cx - headR * 1.07f, headCenterY - headR * 1.05f),
            size = Size(headR * 2.14f, headR * 1.98f),
            style = Stroke(width = contourW * 0.88f)
        )

        // =========================================================================
        // 2. CRYSTAL GLASS SLIPPERS (Distinct faceted heels peeking cleanly beneath front hem)
        // =========================================================================
        val slipperReveal = (0.86f + jumpVal * 0.14f + extraPose * 0.14f).coerceIn(0.84f, 1.0f)
        val waltzFootWave = sin(fxPhase * 1.4f) * h * 0.009f * (0.55f + extraPose)
        val slipperY = hemY + h * (0.018f + (jumpVal + extraPose) * 0.016f)
        drawCrystalGlassSlipper(
            center = Offset(cx - w * 0.072f + velocityLag * 0.25f, slipperY + waltzFootWave),
            size = w * 0.094f,
            flipped = true,
            alpha = slipperReveal,
            outlineColor = Color(0xFF1D4ED8)
        )
        drawCrystalGlassSlipper(
            center = Offset(cx + w * 0.074f + velocityLag * 0.25f, slipperY - waltzFootWave - h * 0.005f),
            size = w * 0.094f,
            flipped = false,
            alpha = slipperReveal,
            outlineColor = Color(0xFF1D4ED8)
        )

        // =========================================================================
        // 3. ROYAL BALLGOWN SKIRT, CHIAROSCURO SILK FOLDS & IVORY HIP PANNIERS
        // =========================================================================
        val skirtFlare = 1f + jumpVal * 0.075f + extraPose * 0.10f
        val skirtW = w * 0.305f * squashX * skirtFlare
        val gownSway = sin(fxPhase * 1.25f) * w * (0.014f + extraPose * 0.020f) + velocityLag
        val hemLift = jumpVal * h * 0.022f + extraPose * h * 0.014f
        val skirtBotY = hemY - hemLift

        // Frothy ivory lace crinoline petticoat peeking smoothly along the arched bottom edge
        val pettiPath = cindyScratchPathB.apply {
            rewind()
            moveTo(cx - skirtW * 0.90f + gownSway, skirtBotY - h * 0.010f)
            for (s in 0 until 6) {
                val tMid = (s + 0.5f) / 6f
                val tEnd = (s + 1f) / 6f
                val xMid = lerpFloat(cx - skirtW * 0.90f, cx + skirtW * 0.90f, tMid) + gownSway
                val xEnd = lerpFloat(cx - skirtW * 0.90f, cx + skirtW * 0.90f, tEnd) + gownSway
                val arch = 1f - abs(tMid - 0.5f) * 1.5f
                quadraticTo(
                    xMid,
                    skirtBotY + h * (0.036f + arch * 0.010f),
                    xEnd,
                    skirtBotY + h * (0.006f + arch * 0.006f)
                )
            }
            lineTo(cx, waistY + h * 0.06f)
            close()
        }
        drawPath(pettiPath, Color(0xFFF8FBFF).copy(alpha = 0.95f))
        drawPath(pettiPath, gownLight.copy(alpha = 0.58f), style = Stroke(contourW * 0.72f, join = StrokeJoin.Round))

        // Main Princess Ballgown Silhouette (tailored V-waist corset + sweeping tulip-bell skirt)
        val gownPath = cindyScratchPathA.apply {
            rewind()
            // Upper fitted sweetheart bodice
            moveTo(cx - w * 0.100f * squashX, shoulderY + h * 0.020f)
            quadraticTo(cx - w * 0.048f * squashX, shoulderY - h * 0.002f, cx, shoulderY + h * 0.038f)
            quadraticTo(cx + w * 0.048f * squashX, shoulderY - h * 0.002f, cx + w * 0.100f * squashX, shoulderY + h * 0.020f)
            // Tapered princess corset waist
            quadraticTo(cx + w * 0.070f * squashX, (shoulderY + waistY) * 0.54f, cx + w * 0.066f * squashX, waistY)
            // Grand sweeping skirt drape down to floor
            cubicTo(
                cx + skirtW * 0.68f + gownSway * 0.35f, waistY + (skirtBotY - waistY) * 0.30f,
                cx + skirtW * 1.02f + gownSway, skirtBotY - h * 0.075f,
                cx + skirtW + gownSway, skirtBotY - h * 0.008f
            )
            // Gentle central slipper reveal arch at front center hem
            quadraticTo(cx + skirtW * 0.44f + gownSway * 0.6f, skirtBotY + h * 0.034f, cx + gownSway * 0.5f, skirtBotY - h * 0.006f)
            quadraticTo(cx - skirtW * 0.44f + gownSway * 0.6f, skirtBotY + h * 0.034f, cx - skirtW + gownSway, skirtBotY - h * 0.008f)
            cubicTo(
                cx - skirtW * 1.02f + gownSway, skirtBotY - h * 0.075f,
                cx - skirtW * 0.68f + gownSway * 0.35f, waistY + (skirtBotY - waistY) * 0.30f,
                cx - w * 0.066f * squashX, waistY
            )
            quadraticTo(cx - w * 0.070f * squashX, (shoulderY + waistY) * 0.54f, cx - w * 0.100f * squashX, shoulderY + h * 0.020f)
            close()
        }
        drawPath(
            path = gownPath,
            brush = Brush.verticalGradient(
                colors = cache?.gownColors ?: listOf(gownLight, gownPrimary, gownDeep),
                startY = shoulderY,
                endY = skirtBotY + h * 0.03f
            )
        )

        // Central luminous satin highlight fold + sculpted chiaroscuro pleat ridges
        val centerPleat = cindyScratchPathB.apply {
            rewind()
            moveTo(cx, waistY + h * 0.022f)
            cubicTo(
                cx + skirtW * 0.14f, (waistY + skirtBotY) * 0.54f,
                cx + skirtW * 0.30f + gownSway * 0.6f, skirtBotY - h * 0.04f,
                cx + skirtW * 0.28f + gownSway * 0.6f, skirtBotY + h * 0.010f
            )
            quadraticTo(
                cx + gownSway * 0.5f,
                skirtBotY - h * 0.006f,
                cx - skirtW * 0.24f + gownSway * 0.6f,
                skirtBotY + h * 0.012f
            )
            cubicTo(
                cx - skirtW * 0.14f, (waistY + skirtBotY) * 0.54f,
                cx - w * 0.02f, waistY + h * 0.02f,
                cx, waistY + h * 0.022f
            )
            close()
        }
        drawPath(
            path = centerPleat,
            brush = Brush.verticalGradient(
                colors = cache?.pleatHighlightColors ?: listOf(
                    Color.White.copy(alpha = 0.44f),
                    champagneGold.copy(alpha = 0.16f),
                    Color.White.copy(alpha = 0.05f)
                ),
                startY = waistY,
                endY = skirtBotY
            )
        )
        for (foldIdx in -2..2) {
            if (foldIdx == 0) continue
            val frac = foldIdx / 2.5f
            val foldPath = cindyScratchPathC.apply {
                rewind()
                moveTo(cx + w * 0.034f * frac, waistY + h * 0.022f)
                quadraticTo(
                    cx + skirtW * 0.56f * frac + gownSway * 0.45f,
                    (waistY + skirtBotY) * 0.56f,
                    cx + skirtW * 0.78f * frac + gownSway * 0.85f,
                    skirtBotY + h * 0.004f
                )
            }
            drawPath(
                path = foldPath,
                color = if (foldIdx % 2 == 0) Color.White.copy(alpha = 0.28f) else gownDeep.copy(alpha = 0.30f),
                style = Stroke(width = (w * 0.0085f).coerceAtLeast(0.75f), cap = StrokeCap.Round)
            )
        }
        drawPath(
            path = gownPath,
            color = gownDeep.copy(alpha = 0.76f),
            style = Stroke(width = contourW * 0.95f, join = StrokeJoin.Round)
        )

        // PLUSH DRAPED DOWNWARD HIP PANNIERS (hug the skirt silhouette cleanly — NO protruding saucers!)
        val swagDrop = (skirtBotY - waistY) * 0.46f
        fun drawCouturePannier(side: Float) {
            val swagSway = gownSway * 0.50f + sin(fxPhase * 1.4f + side) * w * 0.007f
            val pannier = cindyScratchPathB.apply {
                rewind()
                moveTo(cx, waistY + h * 0.026f)
                quadraticTo(
                    cx + side * w * 0.048f * squashX,
                    waistY - h * 0.002f,
                    cx + side * w * 0.072f * squashX,
                    waistY + h * 0.006f
                )
                cubicTo(
                    cx + side * skirtW * 0.64f + swagSway * 0.4f, waistY + swagDrop * 0.22f,
                    cx + side * skirtW * 0.84f + swagSway, waistY + swagDrop * 0.76f,
                    cx + side * skirtW * 0.54f + swagSway, waistY + swagDrop * 0.98f
                )
                quadraticTo(
                    cx + side * skirtW * 0.26f + swagSway * 0.5f,
                    waistY + swagDrop * 0.72f,
                    cx,
                    waistY + swagDrop * 0.44f
                )
                close()
            }
            drawPath(
                path = pannier,
                brush = Brush.verticalGradient(
                    colors = cache?.pannierColors ?: listOf(
                        Color.White.copy(alpha = 0.96f),
                        Color(0xFFF4F9FF).copy(alpha = 0.84f),
                        gownLight.copy(alpha = 0.52f)
                    ),
                    startY = waistY,
                    endY = waistY + swagDrop
                )
            )
            // Soft silk fold crease inside each pannier drape
            val innerFold = cindyScratchPathC.apply {
                rewind()
                moveTo(cx + side * w * 0.036f * squashX, waistY + h * 0.020f)
                quadraticTo(
                    cx + side * skirtW * 0.42f + swagSway * 0.5f,
                    waistY + swagDrop * 0.44f,
                    cx + side * skirtW * 0.46f + swagSway * 0.8f,
                    waistY + swagDrop * 0.84f
                )
            }
            drawPath(
                innerFold,
                gownPrimary.copy(alpha = 0.28f),
                style = Stroke(contourW * 0.72f, cap = StrokeCap.Round)
            )
            drawPath(
                path = pannier,
                color = Color.White.copy(alpha = 0.95f),
                style = Stroke(width = (w * 0.0085f).coerceAtLeast(0.8f), join = StrokeJoin.Round)
            )
        }
        drawCouturePannier(-1f)
        drawCouturePannier(1f)

        // Tailored V-waist princess corset piping & golden filigree waist jewel
        drawLine(
            Color.White.copy(alpha = 0.42f),
            Offset(cx - w * 0.036f * squashX, shoulderY + h * 0.036f),
            Offset(cx - w * 0.020f * squashX, waistY + h * 0.004f),
            (w * 0.006f).coerceAtLeast(0.65f),
            StrokeCap.Round
        )
        drawLine(
            Color.White.copy(alpha = 0.42f),
            Offset(cx + w * 0.036f * squashX, shoulderY + h * 0.036f),
            Offset(cx + w * 0.020f * squashX, waistY + h * 0.004f),
            (w * 0.006f).coerceAtLeast(0.65f),
            StrokeCap.Round
        )
        val vWaist = cindyScratchPathB.apply {
            rewind()
            moveTo(cx - w * 0.068f * squashX, waistY)
            lineTo(cx, waistY + h * 0.026f)
            lineTo(cx + w * 0.068f * squashX, waistY)
        }
        drawPath(
            vWaist,
            champagneGold.copy(alpha = 0.92f),
            style = Stroke((w * 0.009f).coerceAtLeast(0.8f), cap = StrokeCap.Round, join = StrokeJoin.Round)
        )
        drawCircle(richGold, w * 0.015f, Offset(cx, waistY + h * 0.024f))
        drawCircle(champagneGold, w * 0.011f, Offset(cx, waistY + h * 0.024f))
        drawCircle(Color.White, w * 0.0055f, Offset(cx - w * 0.003f, waistY + h * 0.021f))

        // Twinkling diamond-dust stars stitched gracefully along lower skirt curve
        for (i in -2..2) {
            val sx = cx + (i / 2.2f) * skirtW * 0.78f + gownSway * 0.75f
            val sy = skirtBotY - h * (0.032f + (2 - abs(i)) * 0.013f)
            val tw = 0.56f + 0.44f * sin(fxPhase * 2.2f + i * 1.25f)
            drawStarSpark(Offset(sx, sy), w * 0.019f * tw, Color.White.copy(alpha = 0.90f * tw))
        }

        // =========================================================================
        // 4. ANATOMICAL NECK, BLACK VELVET CHOKER & OFF-SHOULDER CHIFFON BERTHA
        // =========================================================================
        val neckPath = cindyScratchPathB.apply {
            rewind()
            moveTo(cx - w * 0.025f, chinY - h * 0.012f)
            lineTo(cx + w * 0.025f, chinY - h * 0.012f)
            cubicTo(
                cx + w * 0.028f, shoulderY - h * 0.004f,
                cx + w * 0.072f, shoulderY + h * 0.012f,
                cx + w * 0.088f, shoulderY + h * 0.024f
            )
            quadraticTo(cx, shoulderY + h * 0.044f, cx - w * 0.088f, shoulderY + h * 0.024f)
            cubicTo(
                cx - w * 0.072f, shoulderY + h * 0.012f,
                cx - w * 0.028f, shoulderY - h * 0.004f,
                cx - w * 0.025f, chinY - h * 0.012f
            )
            close()
        }
        drawPath(neckPath, skinLight)
        drawOval(
            color = skinShade.copy(alpha = 0.50f),
            topLeft = Offset(cx - w * 0.025f, chinY - h * 0.010f),
            size = Size(w * 0.050f, h * 0.020f)
        )
        // Curved Black Velvet Choker with octagonal golden-pearl cameo
        val chokerY = lerpFloat(chinY, shoulderY, 0.45f)
        val chokerArc = cindyScratchPathC.apply {
            rewind()
            moveTo(cx - w * 0.029f, chokerY - h * 0.002f)
            quadraticTo(cx, chokerY + h * 0.008f, cx + w * 0.029f, chokerY - h * 0.002f)
        }
        drawPath(
            path = chokerArc,
            color = velvetBlack,
            style = Stroke(width = (w * 0.013f).coerceAtLeast(1.1f), cap = StrokeCap.Round)
        )
        drawCircle(champagneGold, w * 0.009f, Offset(cx, chokerY + h * 0.006f))
        drawCircle(Color.White, w * 0.0055f, Offset(cx, chokerY + h * 0.006f))

        // =========================================================================
        // 5. NATURAL CURVED OPERA-GLOVED ARMS & PLEATED OFF-SHOULDER CHIFFON COLLAR
        // =========================================================================
        val castLift = (if (isHappy || isTrickExcited) 1f else extraPose).coerceIn(0f, 1f)
        val leftShoulder = Offset(cx - w * 0.098f * squashX, shoulderY + h * 0.020f)
        val rightShoulder = Offset(cx + w * 0.098f * squashX, shoulderY + h * 0.020f)

        // Left arm (her right): gracefully lifting tulle pannier edge at rest -> poised royal waltz arch on cheers
        val idleLeftHand = Offset(
            cx - w * 0.198f + sin(fxPhase) * w * 0.010f + gownSway * 0.35f,
            waistY + h * 0.056f - sin(fxPhase * 1.2f) * h * 0.010f
        )
        val castLeftHand = Offset(
            cx - w * 0.228f - cos(fxPhase * 1.3f) * w * 0.015f,
            shoulderY - h * (0.068f + sin(fxPhase * 1.5f) * 0.016f)
        )
        val leftHandPos = lerpOffset(idleLeftHand, castLeftHand, castLift)
        val leftElbowCtrl = lerpOffset(
            Offset(cx - w * 0.172f, shoulderY + h * 0.072f),
            Offset(cx - w * 0.196f, shoulderY + h * 0.012f),
            castLift
        )
        val leftGloveStart = Offset(
            lerpFloat(leftShoulder.x, leftHandPos.x, 0.36f) + (leftElbowCtrl.x - (leftShoulder.x + leftHandPos.x) * 0.5f) * 0.5f,
            lerpFloat(leftShoulder.y, leftHandPos.y, 0.36f) + (leftElbowCtrl.y - (leftShoulder.y + leftHandPos.y) * 0.5f) * 0.5f
        )

        val leftArmCurve = cindyScratchPathB.apply {
            rewind()
            moveTo(leftShoulder.x, leftShoulder.y)
            quadraticTo(leftElbowCtrl.x, leftElbowCtrl.y, leftHandPos.x, leftHandPos.y)
        }
        drawPath(leftArmCurve, skinShade, style = Stroke(width = w * 0.025f, cap = StrokeCap.Round, join = StrokeJoin.Round))
        drawPath(leftArmCurve, skinLight, style = Stroke(width = w * 0.020f, cap = StrokeCap.Round, join = StrokeJoin.Round))
        val leftGloveCurve = cindyScratchPathC.apply {
            rewind()
            moveTo(leftGloveStart.x, leftGloveStart.y)
            quadraticTo(
                lerpOffset(leftElbowCtrl, leftHandPos, 0.58f).x,
                lerpOffset(leftElbowCtrl, leftHandPos, 0.58f).y,
                leftHandPos.x,
                leftHandPos.y
            )
        }
        drawPath(leftGloveCurve, CINDY_GLOVE_COLORS[2], style = Stroke(width = w * 0.023f, cap = StrokeCap.Round, join = StrokeJoin.Round))
        drawPath(leftGloveCurve, CINDY_GLOVE_COLORS[0], style = Stroke(width = w * 0.019f, cap = StrokeCap.Round, join = StrokeJoin.Round))
        // Pearl cuff & delicate gloved hand
        drawCircle(gownLight, w * 0.013f, leftGloveStart)
        drawCircle(champagneGold, w * 0.006f, leftGloveStart)
        drawOval(
            color = CINDY_GLOVE_COLORS[0],
            topLeft = Offset(leftHandPos.x - w * 0.017f, leftHandPos.y - w * 0.013f),
            size = Size(w * 0.034f, w * 0.026f)
        )
        drawOval(
            color = gownLight.copy(alpha = 0.55f),
            topLeft = Offset(leftHandPos.x - w * 0.017f, leftHandPos.y - w * 0.013f),
            size = Size(w * 0.034f, w * 0.026f),
            style = Stroke(contourW * 0.50f)
        )

        // Right arm (her left): smooth sweeping conductor curve holding the spinning Bibbidi Star Wand
        val wandArcX = sin(fxPhase * 1.12f) * w * 0.016f
        val wandArcY = cos(fxPhase * 1.12f) * h * 0.012f
        val rightHandPos = Offset(
            lerpFloat(cx + w * 0.220f, cx + w * 0.246f, castLift) + wandArcX,
            lerpFloat(shoulderY + h * 0.004f, shoulderY - h * 0.072f, castLift) + wandArcY
        )
        val rightElbowCtrl = Offset(
            cx + w * 0.184f,
            shoulderY + h * (0.074f - castLift * 0.036f)
        )
        val rightGloveStart = Offset(
            lerpFloat(rightShoulder.x, rightHandPos.x, 0.36f) + (rightElbowCtrl.x - (rightShoulder.x + rightHandPos.x) * 0.5f) * 0.5f,
            lerpFloat(rightShoulder.y, rightHandPos.y, 0.36f) + (rightElbowCtrl.y - (rightShoulder.y + rightHandPos.y) * 0.5f) * 0.5f
        )

        val rightArmCurve = cindyScratchPathB.apply {
            rewind()
            moveTo(rightShoulder.x, rightShoulder.y)
            quadraticTo(rightElbowCtrl.x, rightElbowCtrl.y, rightHandPos.x, rightHandPos.y)
        }
        drawPath(rightArmCurve, skinShade, style = Stroke(width = w * 0.025f, cap = StrokeCap.Round, join = StrokeJoin.Round))
        drawPath(rightArmCurve, skinLight, style = Stroke(width = w * 0.020f, cap = StrokeCap.Round, join = StrokeJoin.Round))
        val rightGloveCurve = cindyScratchPathC.apply {
            rewind()
            moveTo(rightGloveStart.x, rightGloveStart.y)
            quadraticTo(
                lerpOffset(rightElbowCtrl, rightHandPos, 0.58f).x,
                lerpOffset(rightElbowCtrl, rightHandPos, 0.58f).y,
                rightHandPos.x,
                rightHandPos.y
            )
        }
        drawPath(rightGloveCurve, CINDY_GLOVE_COLORS[2], style = Stroke(width = w * 0.023f, cap = StrokeCap.Round, join = StrokeJoin.Round))
        drawPath(rightGloveCurve, CINDY_GLOVE_COLORS[0], style = Stroke(width = w * 0.019f, cap = StrokeCap.Round, join = StrokeJoin.Round))
        drawCircle(gownLight, w * 0.013f, rightGloveStart)
        drawCircle(champagneGold, w * 0.006f, rightGloveStart)
        drawOval(
            color = CINDY_GLOVE_COLORS[0],
            topLeft = Offset(rightHandPos.x - w * 0.017f, rightHandPos.y - w * 0.013f),
            size = Size(w * 0.034f, w * 0.026f)
        )
        drawOval(
            color = gownLight.copy(alpha = 0.55f),
            topLeft = Offset(rightHandPos.x - w * 0.017f, rightHandPos.y - w * 0.013f),
            size = Size(w * 0.034f, w * 0.026f),
            style = Stroke(contourW * 0.50f)
        )

        // PLEATED OFF-THE-SHOULDER ORGANZA BERTHA COLLAR (replaces clunky white circle balls!)
        fun drawPleatedShoulderBertha(side: Float) {
            val sx = cx + side * w * 0.100f * squashX
            val sy = shoulderY + h * 0.020f
            val bertha = cindyScratchPathA.apply {
                rewind()
                moveTo(cx, shoulderY + h * 0.042f)
                quadraticTo(cx + side * w * 0.056f * squashX, shoulderY + h * 0.006f, sx + side * w * 0.018f, sy - h * 0.008f)
                cubicTo(
                    sx + side * w * 0.050f, sy - h * 0.010f,
                    sx + side * w * 0.058f, sy + h * 0.022f,
                    sx + side * w * 0.016f, sy + h * 0.034f
                )
                quadraticTo(cx + side * w * 0.045f * squashX, shoulderY + h * 0.052f, cx, shoulderY + h * 0.052f)
                close()
            }
            drawPath(
                path = bertha,
                brush = Brush.verticalGradient(
                    colors = cache?.berthaColors ?: listOf(
                        Color.White.copy(alpha = 0.96f),
                        Color(0xFFF4F9FF).copy(alpha = 0.88f),
                        gownLight.copy(alpha = 0.58f)
                    ),
                    startY = sy - h * 0.012f,
                    endY = shoulderY + h * 0.056f
                )
            )
            // Delicate diagonal pleat fold line across chiffon shawl
            drawLine(
                color = gownPrimary.copy(alpha = 0.28f),
                start = Offset(sx + side * w * 0.018f, sy + h * 0.002f),
                end = Offset(cx + side * w * 0.046f * squashX, shoulderY + h * 0.044f),
                strokeWidth = contourW * 0.65f,
                cap = StrokeCap.Round
            )
            drawPath(
                path = bertha,
                color = Color.White.copy(alpha = 0.95f),
                style = Stroke(width = contourW * 0.72f, join = StrokeJoin.Round)
            )
        }
        drawPleatedShoulderBertha(-1f)
        drawPleatedShoulderBertha(1f)
        // Tiny golden-pearl brooch centering the pleated bertha neckline
        drawCircle(champagneGold, w * 0.011f, Offset(cx, shoulderY + h * 0.046f))
        drawCircle(Color.White, w * 0.006f, Offset(cx, shoulderY + h * 0.046f))

        // ENCHANTED BIBBIDI-BOBBIDI STAR WAND & SWIRLING FAIRY RIBBON
        val wandTip = Offset(
            rightHandPos.x + w * 0.068f + sin(fxPhase * 1.6f) * w * 0.008f,
            rightHandPos.y - h * (0.112f + sin(fxPhase * 2.0f) * 0.010f)
        )
        drawLine(
            color = richGold,
            start = rightHandPos,
            end = wandTip,
            strokeWidth = (w * 0.013f).coerceAtLeast(1.1f),
            cap = StrokeCap.Round
        )
        drawLine(
            color = champagneGold,
            start = rightHandPos,
            end = wandTip,
            strokeWidth = (w * 0.008f).coerceAtLeast(0.8f),
            cap = StrokeCap.Round
        )
        val wandGlowR = w * (0.135f + extraPose * 0.04f)
        if (cache != null && extraPose <= 0.001f) {
            translate(left = wandTip.x, top = wandTip.y) {
                drawCircle(
                    brush = if (isHappy || isFever) cache.wandOrbBrushActive else cache.wandOrbBrushIdle,
                    radius = wandGlowR,
                    center = Offset.Zero
                )
            }
        } else {
            drawCircle(
                brush = Brush.radialGradient(
                    colors = if (isHappy || isFever) cache?.wandOrbColorsActive ?: listOf(
                        Color.White.copy(alpha = 0.98f),
                        champagneGold.copy(alpha = 0.76f),
                        gownPrimary.copy(alpha = 0.38f),
                        Color.Transparent
                    ) else cache?.wandOrbColorsIdle ?: listOf(
                        Color.White.copy(alpha = 0.94f),
                        champagneGold.copy(alpha = 0.52f),
                        gownPrimary.copy(alpha = 0.24f),
                        Color.Transparent
                    ),
                    center = wandTip,
                    radius = wandGlowR
                ),
                radius = wandGlowR,
                center = wandTip
            )
        }
        rotate(degrees = (fxPhase * 45f) % 360f, pivot = wandTip) {
            drawStarSpark(wandTip, w * (0.048f + extraPose * 0.016f), champagneGold)
            drawStarSpark(wandTip, w * (0.029f + extraPose * 0.010f), Color.White)
        }

        val ribbonWave = sin(fxPhase * 1.55f) * w * 0.036f
        val magicRibbon = cindyScratchPathC.apply {
            rewind()
            moveTo(wandTip.x, wandTip.y)
            cubicTo(
                wandTip.x + w * 0.075f, wandTip.y - h * 0.105f + ribbonWave,
                cx + w * 0.20f, headTop - h * 0.055f - ribbonWave,
                cx - w * 0.05f, headTop - h * 0.11f + ribbonWave * 0.35f
            )
        }
        drawPath(
            path = magicRibbon,
            brush = Brush.linearGradient(
                colors = cache?.fairyRibbonColors ?: listOf(
                    champagneGold.copy(alpha = 0.90f),
                    Color.White.copy(alpha = 0.76f),
                    gownPrimary.copy(alpha = 0.48f),
                    Color.Transparent
                ),
                start = wandTip,
                end = Offset(cx - w * 0.05f, headTop - h * 0.11f)
            ),
            style = Stroke(width = (w * (0.014f + extraPose * 0.010f)).coerceAtLeast(1.1f), cap = StrokeCap.Round)
        )

        // =========================================================================
        // 6. PORCELAIN FACE, PEARL DROP EARRINGS & LUSH SAPPHIRE EYES
        // =========================================================================
        // Twin Pearl Drop Earrings (gold stud + luminous pearl drop)
        for (earSide in listOf(-1f, 1f)) {
            val ex = cx + earSide * headR * 0.89f
            val ey = headCenterY + headR * 0.25f
            drawCircle(champagneGold, w * 0.008f, Offset(ex, ey - w * 0.008f))
            drawCircle(Color.White, w * 0.013f, Offset(ex, ey + w * 0.006f))
            drawCircle(gownLight.copy(alpha = 0.65f), w * 0.013f, Offset(ex, ey + w * 0.006f), style = Stroke(contourW * 0.45f))
        }

        // Tapered Heart-Oval Face Contour
        if (cache != null) {
            translate(left = cx, top = headCenterY) {
                val facePath = cindyScratchPathA.apply {
                    rewind()
                    val fLeft = -headR * 0.86f
                    val fRight = headR * 0.86f
                    val fTop = -headR * 0.86f
                    val fBot = headR * 0.96f
                    moveTo(0f, fTop)
                    cubicTo(headR * 0.60f, fTop, fRight, -headR * 0.24f, fRight, headR * 0.22f)
                    cubicTo(fRight, fBot - headR * 0.22f, headR * 0.32f, fBot, 0f, fBot)
                    cubicTo(-headR * 0.32f, fBot, fLeft, fBot - headR * 0.22f, fLeft, headR * 0.22f)
                    cubicTo(fLeft, -headR * 0.24f, -headR * 0.60f, fTop, 0f, fTop)
                    close()
                }
                drawPath(path = facePath, brush = cache.faceBrush)
                drawPath(
                    path = facePath,
                    color = Color(0xFFD4A28F).copy(alpha = 0.65f),
                    style = Stroke(width = contourW * 0.78f)
                )
            }
        } else {
            val facePath = cindyScratchPathA.apply {
                rewind()
                val fLeft = cx - headR * 0.86f
                val fRight = cx + headR * 0.86f
                val fTop = headCenterY - headR * 0.86f
                val fBot = headCenterY + headR * 0.96f
                moveTo(cx, fTop)
                cubicTo(cx + headR * 0.60f, fTop, fRight, headCenterY - headR * 0.24f, fRight, headCenterY + headR * 0.22f)
                cubicTo(fRight, fBot - headR * 0.22f, cx + headR * 0.32f, fBot, cx, fBot)
                cubicTo(cx - headR * 0.32f, fBot, fLeft, fBot - headR * 0.22f, fLeft, headCenterY + headR * 0.22f)
                cubicTo(fLeft, headCenterY - headR * 0.24f, cx - headR * 0.60f, fTop, cx, fTop)
                close()
            }
            drawPath(
                path = facePath,
                brush = Brush.radialGradient(
                    colors = CINDY_SKIN_COLORS,
                    center = Offset(cx, headCenterY - headR * 0.10f),
                    radius = headR * 1.15f
                )
            )
            drawPath(
                path = facePath,
                color = Color(0xFFD4A28F).copy(alpha = 0.65f),
                style = Stroke(width = contourW * 0.78f)
            )
        }

        val eyeY = headCenterY + headR * 0.12f
        val eyeX = headR * 0.38f
        val leftEye = Offset(cx - eyeX, eyeY)
        val rightEye = Offset(cx + eyeX, eyeY)

        // Airbrushed soft-rose cheeks (radial gradient glow rather than solid ovals)
        val blushR = w * 0.056f
        val blushAlpha = if (isHappy) 1.0f else 0.70f
        if (cache != null) {
            translate(left = leftEye.x - headR * 0.12f, top = eyeY + headR * 0.28f) {
                drawCircle(brush = cache.blushBrush, radius = blushR, center = Offset.Zero, alpha = blushAlpha)
            }
            translate(left = rightEye.x + headR * 0.12f, top = eyeY + headR * 0.28f) {
                drawCircle(brush = cache.blushBrush, radius = blushR, center = Offset.Zero, alpha = blushAlpha)
            }
        } else {
            drawCircle(
                brush = Brush.radialGradient(CINDY_BLUSH_COLORS, Offset(leftEye.x - headR * 0.12f, eyeY + headR * 0.28f), blushR),
                radius = blushR,
                center = Offset(leftEye.x - headR * 0.12f, eyeY + headR * 0.28f),
                alpha = blushAlpha
            )
            drawCircle(
                brush = Brush.radialGradient(CINDY_BLUSH_COLORS, Offset(rightEye.x + headR * 0.12f, eyeY + headR * 0.28f), blushR),
                radius = blushR,
                center = Offset(rightEye.x + headR * 0.12f, eyeY + headR * 0.28f),
                alpha = blushAlpha
            )
        }

        // Delicate Arched Honey-Brown Eyebrows
        val browCol = Color(0xFF8C561E)
        val browY = eyeY - headR * 0.36f
        val browStroke = (w * 0.0095f).coerceAtLeast(0.85f)
        val leftBrow = cindyScratchPathB.apply {
            rewind()
            moveTo(leftEye.x - headR * 0.23f, browY + headR * 0.05f)
            quadraticTo(leftEye.x - headR * 0.02f, browY - headR * 0.06f, leftEye.x + headR * 0.18f, browY - headR * 0.02f)
        }
        drawPath(leftBrow, browCol, style = Stroke(browStroke, cap = StrokeCap.Round))
        val rightBrow = cindyScratchPathC.apply {
            rewind()
            moveTo(rightEye.x - headR * 0.18f, browY - headR * 0.02f)
            quadraticTo(rightEye.x + headR * 0.02f, browY - headR * 0.06f, rightEye.x + headR * 0.23f, browY + headR * 0.05f)
        }
        drawPath(rightBrow, browCol, style = Stroke(browStroke, cap = StrokeCap.Round))

        // Luminous Royal Sapphire Eyes with Winged Lashes & Star Catchlights
        when {
            mood == PipMood.CHEER || mood == PipMood.VICTORY -> {
                drawHappyArcEye(leftEye, w * 0.047f, inkDeep)
                drawHappyArcEye(rightEye, w * 0.047f, inkDeep)
                drawLine(inkDeep, Offset(leftEye.x - w * 0.047f, eyeY + w * 0.006f), Offset(leftEye.x - w * 0.065f, eyeY - w * 0.012f), browStroke, StrokeCap.Round)
                drawLine(inkDeep, Offset(rightEye.x + w * 0.047f, eyeY + w * 0.006f), Offset(rightEye.x + w * 0.065f, eyeY - w * 0.012f), browStroke, StrokeCap.Round)
            }
            isBlinking -> {
                val blinkL = cindyScratchPathB.apply {
                    rewind()
                    moveTo(leftEye.x - w * 0.046f, eyeY)
                    quadraticTo(leftEye.x, eyeY + w * 0.020f, leftEye.x + w * 0.044f, eyeY)
                }
                drawPath(blinkL, inkDeep, style = Stroke((w * 0.016f).coerceAtLeast(1.2f), cap = StrokeCap.Round))
                val blinkR = cindyScratchPathB.apply {
                    rewind()
                    moveTo(rightEye.x - w * 0.044f, eyeY)
                    quadraticTo(rightEye.x, eyeY + w * 0.020f, rightEye.x + w * 0.046f, eyeY)
                }
                drawPath(blinkR, inkDeep, style = Stroke((w * 0.016f).coerceAtLeast(1.2f), cap = StrokeCap.Round))
            }
            mood == PipMood.OOPS -> {
                val r = w * 0.040f
                drawCircle(Color.White, r, leftEye)
                drawCircle(Color.White, r, rightEye)
                drawCircle(Color(0xFF2563EB), r * 0.64f, leftEye)
                drawCircle(Color(0xFF2563EB), r * 0.64f, rightEye)
                drawCircle(inkDeep, r * 0.35f, leftEye)
                drawCircle(inkDeep, r * 0.35f, rightEye)
                drawCircle(Color.White, r * 0.24f, Offset(leftEye.x - r * 0.22f, leftEye.y - r * 0.22f))
                drawCircle(Color.White, r * 0.24f, Offset(rightEye.x - r * 0.22f, rightEye.y - r * 0.22f))
                drawCircle(inkDeep, r, leftEye, style = Stroke(browStroke))
                drawCircle(inkDeep, r, rightEye, style = Stroke(browStroke))
            }
            else -> {
                fun drawCoutureSapphireEye(center: Offset, isLeft: Boolean) {
                    val dir = if (isLeft) -1f else 1f
                    val eyeR = w * 0.046f
                    // Upper eyelid fold crease
                    drawArc(
                        color = skinShade.copy(alpha = 0.72f),
                        startAngle = 205f,
                        sweepAngle = 130f,
                        useCenter = false,
                        topLeft = Offset(center.x - eyeR * 1.05f, center.y - eyeR * 1.48f),
                        size = Size(eyeR * 2.10f, eyeR * 1.50f),
                        style = Stroke(width = contourW * 0.55f, cap = StrokeCap.Round)
                    )
                    drawOval(
                        color = Color.White,
                        topLeft = Offset(center.x - eyeR * 1.04f, center.y - eyeR * 1.06f),
                        size = Size(eyeR * 2.08f, eyeR * 2.04f)
                    )
                    if (cache != null) {
                        translate(left = center.x, top = center.y) {
                            drawCircle(brush = cache.eyeIrisBrush, radius = eyeR * 0.86f, center = Offset.Zero)
                        }
                    } else {
                        drawCircle(
                            brush = Brush.verticalGradient(
                                colors = CINDY_IRIS_COLORS,
                                startY = center.y - eyeR * 0.88f,
                                endY = center.y + eyeR * 0.88f
                            ),
                            radius = eyeR * 0.86f,
                            center = center
                        )
                    }
                    if (isFever) {
                        drawStarSpark(center, eyeR * 0.78f, champagneGold)
                    } else {
                        drawCircle(inkDeep, eyeR * 0.43f, center)
                        drawArc(
                            color = Color(0xFFE0F2FE).copy(alpha = 0.92f),
                            startAngle = 24f,
                            sweepAngle = 132f,
                            useCenter = false,
                            topLeft = Offset(center.x - eyeR * 0.62f, center.y - eyeR * 0.62f),
                            size = Size(eyeR * 1.24f, eyeR * 1.24f),
                            style = Stroke((eyeR * 0.19f).coerceAtLeast(0.95f), cap = StrokeCap.Round)
                        )
                        // Sharp top-left highlight dot & secondary bottom sparkle
                        drawCircle(Color.White, eyeR * 0.30f, Offset(center.x - eyeR * 0.28f, center.y - eyeR * 0.30f))
                        drawCircle(Color.White.copy(alpha = 0.88f), eyeR * 0.14f, Offset(center.x + eyeR * 0.24f, center.y + eyeR * 0.22f))
                    }
                    // Thick swept upper lash arc + wing flick + delicate lower rim
                    val lashPath = cindyScratchPathB.apply {
                        rewind()
                        moveTo(center.x - eyeR * 1.04f, center.y - eyeR * 0.18f)
                        quadraticTo(center.x, center.y - eyeR * 1.32f, center.x + eyeR * 1.04f, center.y - eyeR * 0.18f)
                    }
                    drawPath(lashPath, inkDeep, style = Stroke(width = (w * 0.0175f).coerceAtLeast(1.35f), cap = StrokeCap.Round))
                    drawLine(
                        inkDeep,
                        Offset(center.x + dir * eyeR * 0.94f, center.y - eyeR * 0.26f),
                        Offset(center.x + dir * eyeR * 1.38f, center.y - eyeR * 0.68f),
                        (w * 0.0125f).coerceAtLeast(1.0f),
                        StrokeCap.Round
                    )
                    drawArc(
                        color = inkDeep.copy(alpha = 0.42f),
                        startAngle = 30f,
                        sweepAngle = 120f,
                        useCenter = false,
                        topLeft = Offset(center.x - eyeR * 0.90f, center.y - eyeR * 0.78f),
                        size = Size(eyeR * 1.80f, eyeR * 1.70f),
                        style = Stroke(width = contourW * 0.50f, cap = StrokeCap.Round)
                    )
                }
                drawCoutureSapphireEye(leftEye, isLeft = true)
                drawCoutureSapphireEye(rightEye, isLeft = false)
            }
        }

        // Delicate nose dimple + Sculpted Rose-Petal Princess Mouth
        drawCircle(skinShade.copy(alpha = 0.46f), w * 0.007f, Offset(cx, eyeY + headR * 0.24f))
        val mouthY = eyeY + headR * 0.44f
        when {
            isHappy -> {
                val smileW = w * 0.084f
                val smileH = h * 0.039f
                val smile = cindyScratchPathB.apply {
                    rewind()
                    moveTo(cx - smileW * 0.5f, mouthY - smileH * 0.08f)
                    quadraticTo(cx, mouthY + smileH * 0.90f, cx + smileW * 0.5f, mouthY - smileH * 0.08f)
                    close()
                }
                drawPath(smile, Color(0xFFE11D48).copy(alpha = 0.88f))
                drawPath(smile, Color(0xFF9F1239), style = Stroke((w * 0.0095f).coerceAtLeast(0.8f), join = StrokeJoin.Round))
                drawArc(
                    color = Color.White.copy(alpha = 0.92f),
                    startAngle = 18f,
                    sweepAngle = 144f,
                    useCenter = false,
                    topLeft = Offset(cx - smileW * 0.34f, mouthY - smileH * 0.04f),
                    size = Size(smileW * 0.68f, smileH * 0.32f),
                    style = Stroke(width = (w * 0.008f).coerceAtLeast(0.7f), cap = StrokeCap.Round)
                )
            }
            mood == PipMood.OOPS -> {
                drawCircle(Color(0xFFE11D48).copy(alpha = 0.85f), w * 0.017f, Offset(cx, mouthY + h * 0.007f))
            }
            else -> {
                // Soft rose-bud curved lips
                val upperLip = cindyScratchPathB.apply {
                    rewind()
                    moveTo(cx - w * 0.038f, mouthY + h * 0.002f)
                    quadraticTo(cx - w * 0.016f, mouthY - h * 0.008f, cx, mouthY)
                    quadraticTo(cx + w * 0.016f, mouthY - h * 0.008f, cx + w * 0.038f, mouthY + h * 0.002f)
                    quadraticTo(cx, mouthY + h * 0.022f, cx - w * 0.038f, mouthY + h * 0.002f)
                    close()
                }
                drawPath(upperLip, Color(0xFFD9486E).copy(alpha = 0.82f))
                val smileCrease = cindyScratchPathC.apply {
                    rewind()
                    moveTo(cx - w * 0.040f, mouthY + h * 0.001f)
                    quadraticTo(cx, mouthY + h * 0.017f, cx + w * 0.040f, mouthY + h * 0.001f)
                }
                drawPath(smileCrease, Color(0xFF9F1239).copy(alpha = 0.72f), style = Stroke((w * 0.008f).coerceAtLeast(0.75f), cap = StrokeCap.Round))
            }
        }

        // =========================================================================
        // 7. SCULPTED ASYMMETRICAL SIDE-PARTED WAVES & TEMPLE CURL TENDRILS
        //    (Authentic iconic parted sweep rather than flat bowl bangs!)
        // =========================================================================
        fun DrawScope.drawAsymmetricBangsLocal() {
            // Major sculpted sweep starting from a high left side-part and curving cleanly across the forehead & right temple
            val majorSweep = cindyScratchPathA.apply {
                rewind()
                moveTo(-headR * 0.42f, -headR * 0.94f)
                cubicTo(headR * 0.25f, -headR * 1.12f, headR * 1.12f, -headR * 0.74f, headR * 1.04f, headR * 0.36f)
                quadraticTo(headR * 0.95f, headR * 0.56f, headR * 0.82f, headR * 0.46f)
                cubicTo(headR * 0.92f, headR * 0.14f, headR * 0.80f, -headR * 0.34f, headR * 0.48f, -headR * 0.50f)
                quadraticTo(headR * 0.08f, -headR * 0.58f, -headR * 0.36f, -headR * 0.68f)
                quadraticTo(-headR * 0.48f, -headR * 0.80f, -headR * 0.42f, -headR * 0.94f)
                close()
            }
            // Counter-sweep lock on left temple framing cheek smoothly
            val leftSweep = cindyScratchPathC.apply {
                rewind()
                moveTo(-headR * 0.36f, -headR * 0.93f)
                cubicTo(-headR * 0.96f, -headR * 0.76f, -headR * 1.12f, -headR * 0.18f, -headR * 1.04f, headR * 0.36f)
                quadraticTo(-headR * 0.95f, headR * 0.56f, -headR * 0.82f, headR * 0.46f)
                cubicTo(-headR * 0.92f, headR * 0.12f, -headR * 0.82f, -headR * 0.38f, -headR * 0.36f, -headR * 0.68f)
                close()
            }
            if (cache != null) {
                drawPath(majorSweep, cache.bangsBrush)
                drawPath(leftSweep, cache.bangsBrush)
            } else {
                val bBrush = Brush.verticalGradient(
                    colors = CINDY_HAIR_COLORS,
                    startY = -headR * 1.18f,
                    endY = headR * 0.56f
                )
                drawPath(majorSweep, bBrush)
                drawPath(leftSweep, bBrush)
            }
            // Glossy honey-gold highlight ribbons hugging the curvature of her parted waves
            val sheen = cindyScratchPathB.apply {
                rewind()
                moveTo(-headR * 0.22f, -headR * 0.84f)
                quadraticTo(headR * 0.38f, -headR * 0.92f, headR * 0.78f, -headR * 0.48f)
                moveTo(-headR * 0.48f, -headR * 0.82f)
                quadraticTo(-headR * 0.82f, -headR * 0.66f, -headR * 0.90f, -headR * 0.22f)
            }
            drawPath(sheen, hairHighlight.copy(alpha = 0.88f), style = Stroke((w * 0.017f).coerceAtLeast(1.2f), cap = StrokeCap.Round))
            drawPath(majorSweep, hairShade.copy(alpha = 0.74f), style = Stroke(contourW * 0.82f, join = StrokeJoin.Round))
            drawPath(leftSweep, hairShade.copy(alpha = 0.74f), style = Stroke(contourW * 0.82f, join = StrokeJoin.Round))
        }
        translate(left = cx, top = headCenterY) {
            drawAsymmetricBangsLocal()
        }

        // =========================================================================
        // 8. EQUIPPABLE HATS (Anchored harmoniously atop her coiffure & headband)
        // =========================================================================
        if (effectiveHat == "hat_none") {
            drawStarSpark(Offset(cx, headTop - headR * 0.42f), w * 0.028f, champagneGold)
        } else {
            drawMascotHat(
                hatId = effectiveHat,
                mascotId = "mascot_cinderella",
                cx = cx,
                headTop = headTop - headR * 0.14f,
                bodyW = headR * 2.0f,
                eyeY = eyeY,
                w = w,
                h = h,
                cinderellaCache = cache
            )
        }
    }

    // =========================================================================
    // 9. FOREGROUND FLOATING GOLDEN BIBBIDI STARLIGHT MOTES
    // =========================================================================
    val twoPi = (2.0 * PI).toFloat()
    for (i in 0 until 4) {
        val norm = ((fxPhase / twoPi) + i * 0.25f) % 1f
        val mx = w * (0.14f + i * 0.24f) + sin(fxPhase + i * 1.8f) * w * 0.030f
        val my = h * (0.85f - norm * 0.70f)
        val fade = sin(norm * PI).toFloat().coerceIn(0f, 1f)
        drawStarSpark(
            center = Offset(mx, my),
            r = w * (0.025f + extraPose * 0.010f) * fade,
            color = if (i % 2 == 0) champagneGold.copy(alpha = 0.92f * fade) else gownLight.copy(alpha = 0.88f * fade)
        )
    }
}

/**
 * High-contrast Swarovski-inspired Couture Stiletto High-Heel Pump with an open d'Orsay foot
 * collar (with visible inner insole depth), needle-thin vertical stiletto heel spike, high arched
 * bridge, sharp pointed toe box, and faceted crystal butterfly-bow brooch on the vamp.
 */
internal fun DrawScope.drawCrystalGlassSlipper(
    center: Offset,
    size: Float,
    flipped: Boolean = false,
    alpha: Float = 1f,
    outlineColor: Color = Color(0xFF1D4ED8),
    showRoyalCushion: Boolean = false
) {
    if (size <= 1f || alpha <= 0.02f) return
    val dir = if (flipped) -1f else 1f
    val sw = size
    val sh = size * 0.86f
    val groundY = center.y + sh * 0.40f
    val strokeBase = (size * 0.056f).coerceAtLeast(1.0f)

    // Optional Royal Velvet Cushion & Gold Tassels beneath the slipper (Grand Duke's proclamation pillow)
    if (showRoyalCushion) {
        val cushW = sw * 1.18f
        val cushH = sh * 0.24f
        val cushTop = groundY - cushH * 0.18f
        val cushionPath = cindyScratchPathA.apply {
            rewind()
            moveTo(center.x - cushW * 0.50f, cushTop + cushH * 0.55f)
            quadraticTo(center.x, cushTop - cushH * 0.35f, center.x + cushW * 0.50f, cushTop + cushH * 0.55f)
            quadraticTo(center.x, cushTop + cushH * 1.25f, center.x - cushW * 0.50f, cushTop + cushH * 0.55f)
            close()
        }
        drawPath(
            path = cushionPath,
            color = Color(0xFF1E3A8A).copy(alpha = 0.38f * alpha)
        )
        drawPath(
            path = cushionPath,
            color = Color(0xFFD97706).copy(alpha = 0.78f * alpha),
            style = Stroke(width = (strokeBase * 0.82f).coerceAtLeast(0.85f), join = StrokeJoin.Round)
        )
        // Gold corner tassels on the royal pillow
        drawCircle(
            color = Color(0xFFF59E0B).copy(alpha = 0.85f * alpha),
            radius = (size * 0.048f).coerceAtLeast(1.1f),
            center = Offset(center.x - cushW * 0.51f, cushTop + cushH * 0.56f)
        )
        drawCircle(
            color = Color(0xFFF59E0B).copy(alpha = 0.85f * alpha),
            radius = (size * 0.048f).coerceAtLeast(1.1f),
            center = Offset(center.x + cushW * 0.51f, cushTop + cushH * 0.56f)
        )
    }

    // 1. Far-side inner shoe opening & sapphire crystal insole cavity (unmistakable open pump mouth)
    val openingPath = cindyScratchPathA.apply {
        rewind()
        moveTo(center.x - dir * sw * 0.34f, center.y - sh * 0.42f)
        quadraticTo(
            center.x - dir * sw * 0.04f,
            center.y - sh * 0.28f,
            center.x + dir * sw * 0.14f,
            center.y + sh * 0.04f
        )
        quadraticTo(
            center.x - dir * sw * 0.16f,
            center.y + sh * 0.08f,
            center.x - dir * sw * 0.34f,
            center.y - sh * 0.42f
        )
        close()
    }
    drawPath(
        path = openingPath,
        color = outlineColor.copy(alpha = 0.24f * alpha)
    )
    drawPath(
        path = openingPath,
        color = outlineColor.copy(alpha = 0.55f * alpha),
        style = Stroke(width = (strokeBase * 0.65f).coerceAtLeast(0.7f), join = StrokeJoin.Round)
    )

    // 2. Main Couture Stiletto Pump Silhouette:
    // High heel counter -> deep low-cut vamp throat -> acute diamond-pointed toe -> flat sole pad ->
    // high dramatic stiletto arch gap -> needle-thin vertical stiletto heel spike
    val pumpPath = cindyScratchPathC.apply {
        rewind()
        // Top of heel collar
        moveTo(center.x - dir * sw * 0.44f, center.y - sh * 0.42f)
        lineTo(center.x - dir * sw * 0.33f, center.y - sh * 0.42f)
        // Plunging open foot cutout down to the front vamp throat
        cubicTo(
            center.x - dir * sw * 0.24f, center.y - sh * 0.04f,
            center.x - dir * sw * 0.06f, center.y + sh * 0.08f,
            center.x + dir * sw * 0.14f, center.y + sh * 0.04f
        )
        // Straight faceted vamp slope to a sharp pointed crystal stiletto toe tip
        lineTo(center.x + dir * sw * 0.50f, center.y + sh * 0.31f)
        // Upturned pointed toe underside down to the front sole contact pad
        lineTo(center.x + dir * sw * 0.34f, groundY)
        lineTo(center.x + dir * sw * 0.08f, groundY)
        // High dramatic stiletto arch sweeping way up under the instep
        cubicTo(
            center.x - dir * sw * 0.04f, groundY - sh * 0.06f,
            center.x - dir * sw * 0.16f, center.y - sh * 0.02f,
            center.x - dir * sw * 0.30f, center.y - sh * 0.04f
        )
        // Needle-thin vertical stiletto heel spike dropping straight to the ground
        lineTo(center.x - dir * sw * 0.33f, groundY)
        lineTo(center.x - dir * sw * 0.41f, groundY)
        // Slender stiletto heel back rising into curved heel counter
        lineTo(center.x - dir * sw * 0.39f, center.y - sh * 0.08f)
        quadraticTo(
            center.x - dir * sw * 0.48f,
            center.y - sh * 0.24f,
            center.x - dir * sw * 0.44f,
            center.y - sh * 0.42f
        )
        close()
    }

    drawPath(
        path = pumpPath,
        brush = Brush.verticalGradient(
            colors = CINDY_SLIPPER_COLORS,
            startY = center.y - sh * 0.44f,
            endY = groundY
        ),
        alpha = alpha
    )

    // 3. Internal Swarovski prism facet lines along heel cup, arch bridge & pointed toe box
    val facetW = (size * 0.028f).coerceAtLeast(0.6f)
    drawLine(
        color = Color.White.copy(alpha = 0.90f * alpha),
        start = Offset(center.x - dir * sw * 0.38f, center.y - sh * 0.32f),
        end = Offset(center.x - dir * sw * 0.26f, center.y - sh * 0.04f),
        strokeWidth = facetW,
        cap = StrokeCap.Round
    )
    drawLine(
        color = Color.White.copy(alpha = 0.90f * alpha),
        start = Offset(center.x - dir * sw * 0.14f, center.y + sh * 0.11f),
        end = Offset(center.x + dir * sw * 0.40f, center.y + sh * 0.32f),
        strokeWidth = facetW,
        cap = StrokeCap.Round
    )
    drawLine(
        color = outlineColor.copy(alpha = 0.42f * alpha),
        start = Offset(center.x + dir * sw * 0.12f, center.y + sh * 0.16f),
        end = Offset(center.x + dir * sw * 0.32f, groundY - sh * 0.03f),
        strokeWidth = facetW,
        cap = StrokeCap.Round
    )

    // 4. Crisp sapphire outer contour + luminous white inner specular rim
    drawPath(
        path = pumpPath,
        color = outlineColor.copy(alpha = 0.82f * alpha),
        style = Stroke(width = strokeBase, join = StrokeJoin.Round)
    )
    drawPath(
        path = pumpPath,
        color = Color.White.copy(alpha = 0.94f * alpha),
        style = Stroke(width = (strokeBase * 0.44f).coerceAtLeast(0.55f), join = StrokeJoin.Round)
    )

    // 5. Iconic Crystal Butterfly-Bow Brooch perched on the front vamp throat
    val broochCenter = Offset(center.x + dir * sw * 0.18f, center.y + sh * 0.03f)
    val bw = sw * 0.18f
    val bh = sh * 0.16f
    val bowPath = cindyScratchPathB.apply {
        rewind()
        moveTo(broochCenter.x, broochCenter.y)
        lineTo(broochCenter.x - dir * bw * 0.72f, broochCenter.y - bh * 0.78f)
        lineTo(broochCenter.x - dir * bw * 0.92f, broochCenter.y + bh * 0.16f)
        close()
        moveTo(broochCenter.x, broochCenter.y)
        lineTo(broochCenter.x + dir * bw * 0.78f, broochCenter.y - bh * 0.65f)
        lineTo(broochCenter.x + dir * bw * 0.42f, broochCenter.y + bh * 0.42f)
        close()
    }
    drawPath(
        path = bowPath,
        color = Color.White.copy(alpha = 0.95f * alpha)
    )
    drawPath(
        path = bowPath,
        color = outlineColor.copy(alpha = 0.85f * alpha),
        style = Stroke(width = (strokeBase * 0.62f).coerceAtLeast(0.65f), join = StrokeJoin.Round)
    )
    drawCircle(
        color = Color(0xFFF59E0B).copy(alpha = 0.95f * alpha),
        radius = (size * 0.042f).coerceAtLeast(0.9f),
        center = broochCenter
    )
    drawStarSpark(
        center = Offset(broochCenter.x + dir * bw * 0.15f, broochCenter.y - bh * 0.55f),
        r = size * 0.15f,
        color = Color.White.copy(alpha = 0.96f * alpha)
    )
}

/**
 * Animated crystal butterfly with flapping faceted wings for Cinderella's fairy-tale UI story glimpses.
 */
internal fun DrawScope.drawCrystalButterfly(
    center: Offset,
    wingspan: Float,
    flapPhase: Float,
    tiltDeg: Float = -18f,
    primaryColor: Color = Color(0xFF2563EB),
    accentColor: Color = Color(0xFFF59E0B),
    alpha: Float = 1f
) {
    if (wingspan <= 2f || alpha <= 0.02f) return
    val flapScale = 0.52f + 0.48f * abs(sin(flapPhase))
    val w = wingspan * 0.5f * flapScale
    val h = wingspan * 0.42f
    val strokeW = (wingspan * 0.055f).coerceAtLeast(0.8f)

    rotate(degrees = tiltDeg, pivot = center) {
        val wings = cindyScratchPathB.apply {
            rewind()
            // Upper left & right wings
            moveTo(center.x, center.y)
            cubicTo(center.x - w * 0.45f, center.y - h * 0.95f, center.x - w * 1.15f, center.y - h * 0.55f, center.x - w * 0.72f, center.y + h * 0.05f)
            close()
            moveTo(center.x, center.y)
            cubicTo(center.x + w * 0.45f, center.y - h * 0.95f, center.x + w * 1.15f, center.y - h * 0.55f, center.x + w * 0.72f, center.y + h * 0.05f)
            close()
            // Lower left & right wings
            moveTo(center.x, center.y)
            cubicTo(center.x - w * 0.85f, center.y + h * 0.15f, center.x - w * 0.65f, center.y + h * 0.85f, center.x - w * 0.12f, center.y + h * 0.48f)
            close()
            moveTo(center.x, center.y)
            cubicTo(center.x + w * 0.85f, center.y + h * 0.15f, center.x + w * 0.65f, center.y + h * 0.85f, center.x + w * 0.12f, center.y + h * 0.48f)
            close()
        }
        drawPath(
            path = wings,
            color = primaryColor.copy(alpha = 0.28f * alpha)
        )
        drawPath(
            path = wings,
            color = primaryColor.copy(alpha = 0.78f * alpha),
            style = Stroke(width = strokeW, join = StrokeJoin.Round)
        )
        // Golden diamond body
        drawLine(
            color = accentColor.copy(alpha = 0.90f * alpha),
            start = Offset(center.x, center.y - h * 0.35f),
            end = Offset(center.x, center.y + h * 0.45f),
            strokeWidth = strokeW * 1.2f,
            cap = StrokeCap.Round
        )
    }
}

/**
 * Ornate golden clockwork mandala featuring XII cardinal filigree marks & slender hands
 * poised just before midnight (11:59).
 */
internal fun DrawScope.drawMidnightClockMandala(
    center: Offset,
    radius: Float,
    phase: Float,
    goldColor: Color,
    accentColor: Color,
    strokeWidth: Float
) {
    if (radius <= 2f) return
    drawCircle(color = goldColor, radius = radius, center = center, style = Stroke(strokeWidth * 1.25f))
    drawCircle(color = accentColor, radius = radius * 0.88f, center = center, style = Stroke(strokeWidth * 0.70f))
    drawCircle(color = goldColor.copy(alpha = goldColor.alpha * 0.65f), radius = radius * 0.74f, center = center, style = Stroke(strokeWidth * 0.65f))
    for (i in 0 until 12) {
        val a = -PI / 2.0 + i * (PI / 6.0) + phase * 0.08
        val cosA = cos(a).toFloat()
        val sinA = sin(a).toFloat()
        val inner = if (i % 3 == 0) radius * 0.76f else radius * 0.84f
        val outer = radius * 0.96f
        drawLine(
            color = if (i == 0) Color.White.copy(alpha = goldColor.alpha.coerceAtLeast(0.45f)) else goldColor,
            start = Offset(center.x + cosA * inner, center.y + sinA * inner),
            end = Offset(center.x + cosA * outer, center.y + sinA * outer),
            strokeWidth = if (i % 3 == 0) strokeWidth * 1.38f else strokeWidth * 0.78f,
            cap = StrokeCap.Round
        )
    }
    val hourAngle = -PI / 2.0 - 0.12 + sin(phase * 0.5f) * 0.04
    val minAngle = -PI / 2.0 - 0.03 + cos(phase * 0.7f) * 0.03
    drawLine(
        color = goldColor,
        start = center,
        end = Offset(center.x + (cos(hourAngle) * radius * 0.48f).toFloat(), center.y + (sin(hourAngle) * radius * 0.48f).toFloat()),
        strokeWidth = strokeWidth * 1.25f,
        cap = StrokeCap.Round
    )
    drawLine(
        color = accentColor,
        start = center,
        end = Offset(center.x + (cos(minAngle) * radius * 0.70f).toFloat(), center.y + (sin(minAngle) * radius * 0.70f).toFloat()),
        strokeWidth = strokeWidth * 0.92f,
        cap = StrokeCap.Round
    )
    drawCircle(color = goldColor, radius = strokeWidth * 1.45f, center = center)
}

/**
 * Enchanted Pumpkin Carriage & spoked golden coach wheel silhouette for Midnight Ball story glimpses.
 */
internal fun DrawScope.drawPumpkinCoachSilhouette(
    center: Offset,
    width: Float,
    phase: Float,
    goldColor: Color,
    carriageColor: Color,
    strokeWidth: Float
) {
    if (width <= 4f) return
    val ch = width * 0.58f
    val coachCx = center.x
    val coachCy = center.y - ch * 0.12f
    val cabRx = width * 0.28f
    val cabRy = ch * 0.34f
    drawOval(
        color = carriageColor,
        topLeft = Offset(coachCx - cabRx, coachCy - cabRy),
        size = Size(cabRx * 2f, cabRy * 2f),
        style = Stroke(strokeWidth * 1.15f)
    )
    drawOval(
        color = goldColor.copy(alpha = goldColor.alpha * 0.70f),
        topLeft = Offset(coachCx - cabRx * 0.52f, coachCy - cabRy),
        size = Size(cabRx * 1.04f, cabRy * 2f),
        style = Stroke(strokeWidth * 0.85f)
    )
    // Baroque curved roof finial
    drawStarSpark(Offset(coachCx, coachCy - cabRy - ch * 0.09f), width * 0.056f, goldColor)
    val runner = cindyScratchPathC.apply {
        rewind()
        moveTo(coachCx - width * 0.45f, coachCy + cabRy * 0.70f)
        quadraticTo(coachCx, coachCy + cabRy * 1.25f, coachCx + width * 0.45f, coachCy + cabRy * 0.70f)
    }
    drawPath(runner, goldColor, style = Stroke(strokeWidth * 1.05f, cap = StrokeCap.Round))
    val wheelR = width * 0.135f
    fun drawSpokedWheel(wx: Float, wy: Float) {
        val wc = Offset(wx, wy)
        drawCircle(goldColor, wheelR, wc, style = Stroke(strokeWidth))
        drawCircle(goldColor, wheelR * 0.25f, wc)
        for (s in 0 until 6) {
            val a = phase * 0.45f + s * (PI / 3.0).toFloat()
            drawLine(
                color = goldColor.copy(alpha = goldColor.alpha * 0.75f),
                start = wc,
                end = Offset(wx + cos(a) * wheelR, wy + sin(a) * wheelR),
                strokeWidth = strokeWidth * 0.65f
            )
        }
    }
    val wheelY = coachCy + cabRy * 0.88f
    drawSpokedWheel(coachCx - width * 0.25f, wheelY)
    drawSpokedWheel(coachCx + width * 0.25f, wheelY)
}

/**
 * Cinderella Exclusive Hat ("hat_glass_tiara"): Upgraded Filigree Crystal Tiara —
 * lacy cathedral-crystal scrollwork, openwork sapphire arches, side pearl spires & diamond crest.
 */
internal fun DrawScope.drawGlassSlipperTiara(
    cx: Float,
    headTop: Float,
    bodyW: Float,
    w: Float,
    h: Float,
    cinderellaCache: CinderellaBrushCache? = null
) {
    val tw = bodyW * 0.74f
    val th = h * 0.165f
    val baseY = headTop + h * 0.016f
    val strokeW = (w * 0.010f).coerceAtLeast(0.9f)
    val cache = cinderellaCache?.also {
        it.ensureSizeBrushes(w, h)
        it.ensureTiaraBrushes(tw, th, h)
    }

    if (cache != null) {
        translate(left = cx, top = baseY) {
            drawCircle(brush = cache.tiaraHaloBrush, radius = tw * 0.46f, center = Offset(0f, -th * 0.68f))
            val tiaraPath = cindyScratchPathA.apply {
                rewind()
                moveTo(-tw * 0.48f, 0f)
                cubicTo(-tw * 0.40f, -th * 0.55f, -tw * 0.28f, -th * 0.76f, -tw * 0.20f, -th * 0.44f)
                cubicTo(-tw * 0.12f, -th * 0.96f, -tw * 0.05f, -th * 1.18f, 0f, -th * 1.22f)
                cubicTo(tw * 0.05f, -th * 1.18f, tw * 0.12f, -th * 0.96f, tw * 0.20f, -th * 0.44f)
                cubicTo(tw * 0.28f, -th * 0.76f, tw * 0.40f, -th * 0.55f, tw * 0.48f, 0f)
                quadraticTo(0f, h * 0.015f, -tw * 0.48f, 0f)
                close()
            }
            drawPath(path = tiaraPath, brush = cache.tiaraBrush)
            drawPath(path = tiaraPath, color = Color(0xFF1D4ED8).copy(alpha = 0.80f), style = Stroke(strokeW, join = StrokeJoin.Round))
            val scroll = cindyScratchPathB.apply {
                rewind()
                moveTo(-tw * 0.34f, -th * 0.10f)
                quadraticTo(-tw * 0.18f, -th * 0.52f, 0f, -th * 0.16f)
                quadraticTo(tw * 0.18f, -th * 0.52f, tw * 0.34f, -th * 0.10f)
            }
            drawPath(scroll, Color.White.copy(alpha = 0.94f), style = Stroke(strokeW * 0.85f, cap = StrokeCap.Round))
        }
    } else {
        drawCircle(
            brush = Brush.radialGradient(
                colors = CINDY_TIARA_HALO_COLORS,
                center = Offset(cx, baseY - th * 0.68f),
                radius = tw * 0.46f
            ),
            radius = tw * 0.46f,
            center = Offset(cx, baseY - th * 0.68f)
        )
        val tiaraPath = cindyScratchPathA.apply {
            rewind()
            moveTo(cx - tw * 0.48f, baseY)
            cubicTo(cx - tw * 0.40f, baseY - th * 0.55f, cx - tw * 0.28f, baseY - th * 0.76f, cx - tw * 0.20f, baseY - th * 0.44f)
            cubicTo(cx - tw * 0.12f, baseY - th * 0.96f, cx - tw * 0.05f, baseY - th * 1.18f, cx, baseY - th * 1.22f)
            cubicTo(cx + tw * 0.05f, baseY - th * 1.18f, cx + tw * 0.12f, baseY - th * 0.96f, cx + tw * 0.20f, baseY - th * 0.44f)
            cubicTo(cx + tw * 0.28f, baseY - th * 0.76f, cx + tw * 0.40f, baseY - th * 0.55f, cx + tw * 0.48f, baseY)
            quadraticTo(cx, baseY + h * 0.015f, cx - tw * 0.48f, baseY)
            close()
        }
        drawPath(
            path = tiaraPath,
            brush = Brush.verticalGradient(colors = CINDY_TIARA_COLORS, startY = baseY - th * 1.22f, endY = baseY + h * 0.02f)
        )
        drawPath(path = tiaraPath, color = Color(0xFF1D4ED8).copy(alpha = 0.80f), style = Stroke(strokeW, join = StrokeJoin.Round))
        val scroll = cindyScratchPathB.apply {
            rewind()
            moveTo(cx - tw * 0.34f, baseY - th * 0.10f)
            quadraticTo(cx - tw * 0.18f, baseY - th * 0.52f, cx, baseY - th * 0.16f)
            quadraticTo(cx + tw * 0.18f, baseY - th * 0.52f, cx + tw * 0.34f, baseY - th * 0.10f)
        }
        drawPath(scroll, Color.White.copy(alpha = 0.94f), style = Stroke(strokeW * 0.85f, cap = StrokeCap.Round))
    }

    // Center sapphire heart-diamond gem + side gold pearls & star apex
    val gemY = baseY - th * 0.50f
    val gr = w * 0.022f
    val gem = cindyScratchPathB.apply {
        rewind()
        moveTo(cx, gemY - gr * 1.25f)
        lineTo(cx + gr * 0.82f, gemY)
        lineTo(cx, gemY + gr * 1.25f)
        lineTo(cx - gr * 0.82f, gemY)
        close()
    }
    drawPath(gem, Color(0xFF2563EB))
    drawCircle(Color.White, gr * 0.32f, Offset(cx - gr * 0.15f, gemY - gr * 0.22f))
    drawCircle(Color(0xFFFDE68A), w * 0.011f, Offset(cx - tw * 0.28f, baseY - th * 0.62f))
    drawCircle(Color(0xFFFDE68A), w * 0.011f, Offset(cx + tw * 0.28f, baseY - th * 0.62f))
    drawStarSpark(Offset(cx, baseY - th * 1.26f), w * 0.036f, Color(0xFFFDE68A))
}

/**
 * Cinderella Exclusive Hat ("hat_bibbidi_fascinator"): Bibbidi Silk Bow — sculpted double
 * satin sapphire bow accented with a champagne pearl clasp and twin crystal starlets.
 */
internal fun DrawScope.drawBibbidiCircletHat(
    cx: Float,
    headTop: Float,
    bodyW: Float,
    w: Float,
    h: Float
) {
    val bowW = bodyW * 0.64f
    val bowH = h * 0.088f
    val by = headTop + h * 0.012f
    val strokeW = (w * 0.010f).coerceAtLeast(0.9f)

    val arch = cindyScratchPathA.apply {
        rewind()
        moveTo(cx - bodyW * 0.42f, by + h * 0.028f)
        quadraticTo(cx, by - h * 0.024f, cx + bodyW * 0.42f, by + h * 0.028f)
    }
    drawPath(arch, Color(0xFF2563EB), style = Stroke((w * 0.022f).coerceAtLeast(1.8f), cap = StrokeCap.Round))

    val bowPath = cindyScratchPathB.apply {
        rewind()
        moveTo(cx, by - bowH * 0.15f)
        cubicTo(cx - bowW * 0.55f, by - bowH * 1.05f, cx - bowW * 0.62f, by + bowH * 0.68f, cx, by + bowH * 0.14f)
        cubicTo(cx + bowW * 0.62f, by + bowH * 0.68f, cx + bowW * 0.55f, by - bowH * 1.05f, cx, by - bowH * 0.15f)
        close()
    }
    drawPath(
        path = bowPath,
        brush = Brush.verticalGradient(
            colors = listOf(Color(0xFF93C5FD), Color(0xFF3B82F6), Color(0xFF1D4ED8)),
            startY = by - bowH,
            endY = by + bowH * 0.6f
        )
    )
    drawPath(bowPath, Color.White.copy(alpha = 0.85f), style = Stroke(strokeW, join = StrokeJoin.Round))

    drawCircle(Color(0xFFFDE68A), w * 0.026f, Offset(cx, by))
    drawCircle(Color.White, w * 0.013f, Offset(cx - w * 0.006f, by - w * 0.006f))
    drawStarSpark(Offset(cx - bowW * 0.34f, by - bowH * 0.42f), w * 0.022f, Color.White)
    drawStarSpark(Offset(cx + bowW * 0.34f, by - bowH * 0.42f), w * 0.022f, Color(0xFFFDE68A))
}

/**
 * Cinderella Exclusive Live FX ("fx_fairy_godmother") — Back Dual-Strand Golden Bibbidi Magic Ribbon Veil.
 */
internal fun DrawScope.drawFairyGodmotherFxBehind(
    cx: Float,
    cy: Float,
    w: Float,
    h: Float,
    phase: Float,
    cinderellaCache: CinderellaBrushCache? = null
) {
    val sway = sin(phase * 1.2f) * w * 0.06f
    val cache = cinderellaCache?.also { it.ensureSizeBrushes(w, h) }
    if (cache != null) {
        translate(left = cx, top = cy) {
            val ribbon = cindyScratchPathC.apply {
                rewind()
                moveTo(-w * 0.45f, h * 0.16f)
                cubicTo(
                    -w * 0.24f + sway, -h * 0.34f,
                    w * 0.24f - sway, -h * 0.30f,
                    w * 0.46f, h * 0.04f
                )
            }
            drawPath(ribbon, cache.fairyRibbonBrush, style = Stroke(width = w * 0.088f, cap = StrokeCap.Round))
            drawCircle(brush = cache.auraBrushIdle, radius = w * 0.44f, center = Offset.Zero)
        }
    } else {
        val ribbon = cindyScratchPathC.apply {
            rewind()
            moveTo(cx - w * 0.45f, cy + h * 0.16f)
            cubicTo(
                cx - w * 0.24f + sway, cy - h * 0.34f,
                cx + w * 0.24f - sway, cy - h * 0.30f,
                cx + w * 0.46f, cy + h * 0.04f
            )
        }
        drawPath(
            path = ribbon,
            brush = Brush.horizontalGradient(colors = CINDY_FAIRY_RIBBON_COLORS, startX = cx - w * 0.46f, endX = cx + w * 0.46f),
            style = Stroke(width = w * 0.088f, cap = StrokeCap.Round)
        )
    }
}

/**
 * Cinderella Exclusive Live FX ("fx_fairy_godmother") — Foreground Swirling Golden Fairy Stardust.
 */
internal fun DrawScope.drawFairyGodmotherFxFront(
    w: Float,
    h: Float,
    phase: Float
) {
    val twoPi = (2.0 * PI).toFloat()
    val cols = CINDY_FAIRY_SPARK_COLORS
    for (i in 0 until 5) {
        val progress = ((phase / twoPi) + i * 0.20f) % 1f
        val x = w * (0.12f + i * 0.19f) + sin(phase * 1.5f + i * 1.6f) * w * 0.055f
        val y = h * (0.86f - progress * 0.74f)
        val alpha = (sin(progress * PI).toFloat() * 0.94f).coerceIn(0f, 0.96f)
        when (i) {
            0 -> {
                drawCrystalGlassSlipper(
                    center = Offset(x, y),
                    size = w * 0.105f,
                    flipped = false,
                    alpha = alpha,
                    outlineColor = Color(0xFF1D4ED8),
                    showRoyalCushion = true
                )
            }
            2 -> {
                drawCrystalButterfly(
                    center = Offset(x, y),
                    wingspan = w * 0.088f,
                    flapPhase = phase * 5.5f,
                    tiltDeg = -16f,
                    primaryColor = Color(0xFF2563EB),
                    accentColor = Color(0xFFF59E0B),
                    alpha = alpha
                )
            }
            else -> {
                drawStarSpark(
                    center = Offset(x, y),
                    r = w * (0.040f - (i % 2) * 0.010f),
                    color = cols[i % cols.size].copy(alpha = alpha)
                )
            }
        }
    }
}

/**
 * Cinderella Exclusive Live FX ("fx_midnight_chime") — Back Rotating XII Clock Mandala Aura.
 */
internal fun DrawScope.drawMidnightChimeFxBehind(
    cx: Float,
    cy: Float,
    w: Float,
    h: Float,
    phase: Float,
    cinderellaCache: CinderellaBrushCache? = null
) {
    val pulse = 0.94f + 0.06f * sin(phase * 2f)
    val cache = cinderellaCache?.also { it.ensureSizeBrushes(w, h) }
    if (cache != null) {
        translate(left = cx, top = cy) {
            drawCircle(brush = cache.midnightHaloBrush, radius = w * 0.47f, center = Offset.Zero, alpha = pulse)
        }
    } else {
        drawCircle(
            brush = Brush.radialGradient(colors = CINDY_MIDNIGHT_HALO_COLORS, center = Offset(cx, cy), radius = w * 0.47f),
            radius = w * 0.47f,
            center = Offset(cx, cy),
            alpha = pulse
        )
    }
    drawMidnightClockMandala(
        center = Offset(cx, cy),
        radius = w * 0.42f * pulse,
        phase = phase,
        goldColor = Color(0xFFFDE68A).copy(alpha = 0.56f),
        accentColor = Color(0xFF93C5FD).copy(alpha = 0.46f),
        strokeWidth = (w * 0.011f).coerceAtLeast(0.95f)
    )
}

/**
 * Cinderella Exclusive Live FX ("fx_midnight_chime") — Foreground Midnight Chime Sparks & Floating Slipper Gleams.
 */
internal fun DrawScope.drawMidnightChimeFxFront(
    w: Float,
    h: Float,
    phase: Float
) {
    val twoPi = (2.0 * PI).toFloat()
    for (i in 0 until 4) {
        val progress = ((phase / twoPi) + i * 0.25f) % 1f
        val angle = progress * twoPi + i * 1.1f
        val x = w * 0.5f + cos(angle) * w * 0.36f
        val y = h * 0.52f + sin(angle) * h * 0.32f
        val alpha = (0.55f + 0.40f * sin(phase * 2f + i)).coerceIn(0.25f, 0.95f)
        when (i) {
            0 -> {
                drawCrystalGlassSlipper(
                    center = Offset(x, y),
                    size = w * 0.102f,
                    flipped = false,
                    alpha = alpha,
                    outlineColor = Color(0xFF1D4ED8),
                    showRoyalCushion = true
                )
            }
            2 -> {
                drawCrystalButterfly(
                    center = Offset(x, y),
                    wingspan = w * 0.084f,
                    flapPhase = phase * 5.5f,
                    tiltDeg = -18f,
                    primaryColor = Color(0xFF93C5FD),
                    accentColor = Color(0xFFFDE68A),
                    alpha = alpha
                )
            }
            else -> {
                drawStarSpark(
                    Offset(x, y),
                    w * 0.032f,
                    if (i % 2 == 1) Color(0xFFFDE68A).copy(alpha = alpha) else Color.White.copy(alpha = alpha)
                )
            }
        }
    }
}
