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
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.sin

/**
 * AURELIA ("mascot_aurelia"): Sun-Lantern Princess
 *
 * Authentic storybook Rapunzel artwork & figure-8 lantern-waltz motion:
 * - Graceful storybook princess proportions inspired directly by classic Rapunzel:
 *   full-length A-line royal lavender corset gown with pastel lilac-rose center split panel,
 *   golden vine-and-blossom scroll filigree, crisscross golden bodice lacing, and vertical-striped puff sleeves.
 * - Iconic giant flower-woven golden braid sweeping over her right shoulder and cascading all the way down
 *   the front of her gown in overlapping heart-woven plait lobes studded with wildflowers, tied with a
 *   sculpted lavender satin bow, and curling into a golden teardrop brush tip near her hem.
 * - Both hands tenderly cupping and lifting a large, warm, translucent glowing Sky Lantern in front of her
 *   heart, casting real warm golden light onto her chin, cheeks, corset, and braid.
 * - Expressive heart-shaped face with bridge-of-nose freckles, sculpted golden wave crown with a wildflower
 *   cluster, and large soulful emerald-green eyes that stay luminous and open even during Victory/Cheer celebrations!
 * - Distinct Figure-8 Lantern Waltz & counter-tilted head motion with multi-segment traveling-wave braid physics.
 */
private val sunScratchPathA = Path()
private val sunScratchPathB = Path()
private val sunScratchPathC = Path()

private val SUN_DIRS = floatArrayOf(-1f, 1f)
private val SUN_FRECKLE_OFFSETS = floatArrayOf(-0.044f, -0.028f, -0.014f, 0.014f, 0.028f, 0.044f)
private val SUN_FLOWER_PALETTE = arrayOf(
    Color(0xFFC084FC), // Wisteria purple
    Color(0xFFFFFBEB), // Cream daisy
    Color(0xFFF9A8D4), // Sakura pink
    Color(0xFFD8B4FE), // Soft lilac
    Color(0xFFFDE047)  // Sun-drop gold
)
private val SUN_LANTERN_FX_PETAL_COLS = arrayOf(
    Color(0xFFE9D5FF),
    Color(0xFFF9A8D4),
    Color(0xFFFFFBEB)
)
private val SUN_SUNDROP_FX_PETAL_COLS = arrayOf(
    Color(0xFFFDE047),
    Color(0xFFC084FC),
    Color(0xFFF9A8D4),
    Color(0xFFFFFBEB)
)
private val sunBraidPtsX = FloatArray(13)
private val sunBraidPtsY = FloatArray(13)
private val SUN_HAIR_COLORS = listOf(Color(0xFFFFF9C4), Color(0xFFFACC15), Color(0xFFF59E0B))
private val SUN_SKIN_HAND_COLORS = listOf(Color(0xFFFFFBEB), Color(0xFFFFF1E6), Color(0xFFF0C2AA))
private val SUN_SKIN_FACE_COLORS = listOf(Color(0xFFFFF1E6), Color(0xFFFFF1E6), Color(0xFFFCE0CE), Color(0xFFF0C2AA))
private val SUN_IRIS_COLORS = listOf(Color(0xFF15803D), Color(0xFF22C55E), Color(0xFF86EFAC))
private val SUN_LANTERN_HALO_UNIT_BRUSH = Brush.radialGradient(
    colors = listOf(
        Color(0xFFFFF7AD).copy(alpha = 0.58f),
        Color(0xFFF59E0B).copy(alpha = 0.28f),
        Color.Transparent
    ),
    center = Offset.Zero,
    radius = 1f
)
private val SUN_BRAID_GLOW_UNIT_BRUSH = Brush.radialGradient(
    colors = listOf(
        Color(0xFFFFF9C4),
        Color(0xFFFBBF24).copy(alpha = 0.56f),
        Color.Transparent
    ),
    center = Offset.Zero,
    radius = 1f
)

internal fun DrawScope.drawSunLanternMascot(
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
    activeTrickIndex: Int = -1,
    burstProgress: Float = 1f,
    w: Float,
    h: Float
) {
    val isHappy = mood == PipMood.CHEER || mood == PipMood.VICTORY || mood == PipMood.FEVER
    val isFever = mood == PipMood.FEVER
    val trickMod = if (activeTrickIndex >= 0) activeTrickIndex % 8 else -1
    val trickPulse = if (trickMod >= 0 && burstProgress < 0.99f) {
        sin(burstProgress * PI).toFloat().coerceIn(0f, 1f)
    } else 0f

    // Authentic storybook Rapunzel palette (responsive to Studio Coat swaps!)
    val gownPrimary = coat.body
    val gownDeep = coat.shade
    val lilacInset = if (coat.belly == Color(0xFFF3E8FF)) Color(0xFFE9D5FF) else coat.belly
    val lilacLight = if (coat.belly == Color(0xFFFEF3C7)) Color(0xFFFFFBEB) else Color(0xFFF7F0FF)
    val sunGold = Color(0xFFFBBF24)
    val sunAmber = Color(0xFFF59E0B)
    val sunCream = Color(0xFFFFFBEB)
    val roseStripe = if (coat.accent != sunGold && coat.accent != Color(0xFFFDE047)) {
        Color(0xFFF9A8D4)
    } else {
        coat.accent
    }
    val hairHighlight = Color(0xFFFFF9C4)
    val hairBase = Color(0xFFFACC15)
    val hairGolden = Color(0xFFF59E0B)
    val hairDeep = Color(0xFFB45309)
    val skinLight = Color(0xFFFFF1E6)
    val skinMid = Color(0xFFFCE0CE)
    val skinShade = Color(0xFFF0C2AA)
    val contourW = (w * 0.0095f).coerceAtLeast(0.85f)

    val lanternFlicker = 0.90f + 0.07f * sin(fxPhase * 3f) + 0.03f * cos(fxPhase * 5f + 0.7f)
    val twoPi = (2.0 * PI).toFloat()

    // Dreamy Figure-8 Lantern Waltz motion (distinct from Freya's vertical levitation!)
    val waltzSpeed = if (isHappy || isTrickExcited) 1.30f else 1.0f
    val waltzX = sin(fxPhase * waltzSpeed) * w * 0.020f
    val waltzY = cos(fxPhase * 2f * waltzSpeed) * h * 0.009f - (breath - 0.5f) * h * 0.010f
    val bodyWaltzDeg = sin(fxPhase * waltzSpeed) * 2.4f + tiltDeg * 0.65f

    val cx = w * 0.5f + waltzX + shiftX * w * 0.65f
    val dy = waltzY - jumpVal * h * 0.080f
    val squashX = (1f + (breath - 0.5f) * 0.012f) * scaleX
    val squashY = (1f - (breath - 0.5f) * 0.012f) * scaleY

    // =========================================================================
    // 0. TWILIGHT WATER-RIPPLE REFLECTION & TRANSLUCENT SUN-CREST BACKDROP
    // =========================================================================
    val shScale = (1f - jumpVal * 0.18f).coerceIn(0.55f, 1f)
    val groundY = h * 0.915f
    drawOval(
        brush = Brush.radialGradient(
            colors = listOf(
                sunGold.copy(alpha = 0.36f * lanternFlicker),
                gownPrimary.copy(alpha = 0.24f),
                Color.Transparent
            ),
            center = Offset(cx, groundY),
            radius = w * 0.38f * shScale
        ),
        topLeft = Offset(cx - w * 0.36f * shScale, groundY - h * 0.042f * shScale),
        size = Size(w * 0.72f * shScale, h * 0.084f * shScale)
    )
    val lagoonSplashBoost = if (trickMod == 1) trickPulse * 0.35f else 0f
    drawOval(
        color = sunGold.copy(alpha = (0.34f + extraPose * 0.22f + lagoonSplashBoost) * lanternFlicker),
        topLeft = Offset(cx - w * (0.25f + lagoonSplashBoost * 0.14f) * shScale, groundY - h * 0.022f * shScale),
        size = Size(w * (0.50f + lagoonSplashBoost * 0.28f) * shScale, h * 0.044f * shScale),
        style = Stroke(width = (w * 0.007f).coerceAtLeast(0.75f))
    )
    if (trickMod == 1 && trickPulse > 0.05f) {
        val outerRipple = w * (0.30f + burstProgress * 0.16f)
        drawOval(
            color = Color(0xFFE9D5FF).copy(alpha = trickPulse * 0.55f),
            topLeft = Offset(cx - outerRipple, groundY - h * 0.030f),
            size = Size(outerRipple * 2f, h * 0.060f),
            style = Stroke(width = (w * 0.0085f).coerceAtLeast(0.85f))
        )
    }

    // Warm translucent golden lantern aura & Corona Sun-Crest halo behind her silhouette
    val poseEnergy = abs(extraPose).coerceIn(0f, 1f).coerceAtLeast(trickPulse * 0.85f)
    val crestBoost = if (trickMod == 6 || trickMod == 7) trickPulse else 0f
    val auraCenter = Offset(cx, h * 0.46f + dy)
    val auraR = w * (0.45f + poseEnergy * 0.07f + crestBoost * 0.08f)
    drawCircle(
        brush = Brush.radialGradient(
            colors = listOf(
                sunGold.copy(alpha = (0.24f + poseEnergy * 0.18f + crestBoost * 0.20f) * lanternFlicker),
                gownPrimary.copy(alpha = 0.15f + crestBoost * 0.10f),
                Color.Transparent
            ),
            center = auraCenter,
            radius = auraR
        ),
        radius = auraR,
        center = auraCenter
    )
    drawSunCrestMandala(
        center = Offset(cx, h * 0.42f + dy),
        radius = w * (0.33f + extraPose * 0.05f + crestBoost * 0.12f),
        rotationDeg = (fxPhase * 16f + crestBoost * 45f) % 360f,
        color = sunGold.copy(alpha = (0.16f + extraPose * 0.26f + crestBoost * 0.36f).coerceIn(0.14f, 0.72f)),
        strokeWidth = (w * (0.0085f + crestBoost * 0.004f)).coerceAtLeast(0.75f)
    )

    // Distant bokeh sky lanterns drifting softly upward in the background
    for (i in 0 until 4) {
        val p = ((fxPhase / twoPi) + i * 0.25f + 0.08f) % 1f
        val lx = w * (0.12f + i * 0.25f) + sin(fxPhase + i * 1.6f) * w * 0.025f
        val ly = h * (0.84f - p * 0.68f)
        val fade = sin(p * PI).toFloat().coerceIn(0f, 1f)
        drawFloatingSkyLantern(
            center = Offset(lx, ly),
            sizeUnit = w * (0.042f + (i % 2) * 0.008f),
            alpha = fade * 0.62f,
            flicker = lanternFlicker,
            softBokeh = true
        )
    }

    rotate(degrees = bodyWaltzDeg, pivot = Offset(cx, h * 0.56f + dy)) {
        // Storybook princess proportions harmonized with Freya's gentle silhouette
        val headR = w * 0.194f * ((squashX + squashY) * 0.5f)
        val headCenterY = h * 0.288f + dy
        val headTop = headCenterY - headR
        val neckBaseY = headCenterY + headR * 0.90f
        val shoulderY = neckBaseY + h * 0.032f
        val waistY = shoulderY + h * 0.125f * squashY
        val hemY = h * 0.875f + dy * 0.65f

        val flowerPalette = SUN_FLOWER_PALETTE

        // =========================================================================
        // 1. LUSH SUNLIT GOLDEN MANE & FLOWING BACK-HAIR WAVES FRAMING HER GOWN
        // =========================================================================
        drawCircle(
            brush = Brush.radialGradient(
                colors = SUN_HAIR_COLORS,
                center = Offset(cx - headR * 0.14f, headCenterY - headR * 0.22f),
                radius = headR * 1.38f
            ),
            radius = headR * 1.18f,
            center = Offset(cx, headCenterY - headR * 0.04f)
        )
        drawCircle(
            color = hairDeep.copy(alpha = 0.42f),
            radius = headR * 1.18f,
            center = Offset(cx, headCenterY - headR * 0.04f),
            style = Stroke(width = contourW * 0.85f)
        )

        // Cascading golden Rapunzel waterfall waves flowing behind both shoulders & down along her skirt
        val pirouetteFan = if (trickMod == 4) trickPulse * w * 0.068f else 0f
        val hairWaveA = sin(fxPhase * 1.35f) * w * (0.022f + poseEnergy * 0.025f)
        val hairWaveB = cos(fxPhase * 1.65f + 0.8f) * w * (0.018f + poseEnergy * 0.020f)
        val maneSpread = w * (0.315f + poseEnergy * 0.030f) + pirouetteFan
        val maneBottomY = hemY - h * 0.055f
        val backHairPath = sunScratchPathA.apply {
            rewind()
            moveTo(cx - headR * 1.04f, headCenterY + headR * 0.02f)
            cubicTo(
                cx - maneSpread * 0.92f, shoulderY + h * 0.02f,
                cx - maneSpread * 1.06f + hairWaveA, waistY + h * 0.10f,
                cx - maneSpread * 0.94f + hairWaveB, maneBottomY
            )
            quadraticTo(
                cx - maneSpread * 0.56f + hairWaveA * 0.5f, maneBottomY + h * 0.032f,
                cx - w * 0.04f, maneBottomY - h * 0.02f
            )
            lineTo(cx + w * 0.04f, maneBottomY - h * 0.02f)
            quadraticTo(
                cx + maneSpread * 0.56f - hairWaveB * 0.5f, maneBottomY + h * 0.032f,
                cx + maneSpread * 0.94f - hairWaveA, maneBottomY
            )
            cubicTo(
                cx + maneSpread * 1.06f - hairWaveB, waistY + h * 0.10f,
                cx + maneSpread * 0.92f, shoulderY + h * 0.02f,
                cx + headR * 1.04f, headCenterY + headR * 0.02f
            )
            close()
        }
        drawPath(
            path = backHairPath,
            brush = Brush.verticalGradient(
                colors = SUN_HAIR_COLORS,
                startY = headCenterY,
                endY = maneBottomY + h * 0.03f
            )
        )
        // Subtle idle traveling Sundrop sheen band flowing through her long golden waterfall hair
        val idleHairSheenY = shoulderY + (maneBottomY - shoulderY) * ((0.5f + 0.5f * sin(fxPhase * 0.95f)))
        drawOval(
            brush = Brush.verticalGradient(
                colors = listOf(Color.Transparent, hairHighlight.copy(alpha = 0.28f), Color.Transparent),
                startY = idleHairSheenY - h * 0.08f,
                endY = idleHairSheenY + h * 0.08f
            ),
            topLeft = Offset(cx - maneSpread * 0.92f, idleHairSheenY - h * 0.08f),
            size = Size(maneSpread * 1.84f, h * 0.16f)
        )
        drawPath(
            path = backHairPath,
            color = hairDeep.copy(alpha = 0.44f),
            style = Stroke(width = contourW * 0.85f, join = StrokeJoin.Round)
        )
        // Silky sunlit golden strand highlights sweeping down both outer cascades
        for (dir in SUN_DIRS) {
            val strandWave = if (dir < 0f) hairWaveB else -hairWaveA
            val strandPath = sunScratchPathB.apply {
                rewind()
                moveTo(cx + dir * headR * 0.90f, headCenterY + headR * 0.28f)
                cubicTo(
                    cx + dir * maneSpread * 0.84f, shoulderY + h * 0.08f,
                    cx + dir * maneSpread * 0.96f + strandWave * 0.6f, waistY + h * 0.12f,
                    cx + dir * maneSpread * 0.82f + strandWave, maneBottomY - h * 0.02f
                )
            }
            drawPath(
                path = strandPath,
                color = hairHighlight.copy(alpha = 0.72f),
                style = Stroke(width = (w * 0.015f).coerceAtLeast(1.1f), cap = StrokeCap.Round)
            )
        }

        // =========================================================================
        // 2. DAINTY PURPLE PRINCESS SLIPPERS PEEKING UNDERNEATH HER GOWN HEM
        // =========================================================================
        val shoeY = hemY + h * 0.020f
        for (dir in SUN_DIRS) {
            val sx = cx + dir * w * 0.036f
            drawOval(
                brush = Brush.verticalGradient(
                    colors = listOf(lilacInset, gownPrimary, gownDeep),
                    startY = shoeY - h * 0.016f,
                    endY = shoeY + h * 0.022f
                ),
                topLeft = Offset(sx - w * 0.030f, shoeY - h * 0.015f),
                size = Size(w * 0.060f, h * 0.036f)
            )
            drawOval(
                color = gownDeep.copy(alpha = 0.85f),
                topLeft = Offset(sx - w * 0.030f, shoeY - h * 0.015f),
                size = Size(w * 0.060f, h * 0.036f),
                style = Stroke(width = contourW * 0.85f)
            )
            drawCircle(sunGold, w * 0.008f, Offset(sx, shoeY + h * 0.003f))
        }

        // =========================================================================
        // 3. GRACEFUL A-LINE ROYAL LAVENDER CORSET GOWN WITH SPLIT PETTICOAT & GOLD FILIGREE
        // =========================================================================
        val skirtSway = -shiftX * w * 0.14f + sin(fxPhase * 1.3f) * w * (0.012f + poseEnergy * 0.012f)
        val pirouetteSkirtBoost = if (trickMod == 4) trickPulse * 0.055f else 0f
        val skirtW = w * (0.275f + poseEnergy * 0.014f + pirouetteSkirtBoost) * squashX
        val waistHalfW = w * 0.074f * squashX
        val shoulderHalfW = w * 0.102f * squashX

        // Delicate white lace under-hem ruffle running along the bottom of the skirt
        val laceHemY = hemY + h * 0.008f
        for (k in -6..6) {
            val t = k / 6f
            val lx = cx + t * skirtW * 0.90f + skirtSway
            val ly = laceHemY + (1f - t * t) * h * 0.024f
            drawCircle(
                color = Color(0xFFFFFBF5).copy(alpha = 0.92f),
                radius = w * 0.022f,
                center = Offset(lx, ly)
            )
        }

        // Main A-line royal gown silhouette (bodice + flared floor-length skirt)
        val gownPath = sunScratchPathA.apply {
            rewind()
            moveTo(cx - shoulderHalfW, shoulderY)
            lineTo(cx + shoulderHalfW, shoulderY)
            lineTo(cx + waistHalfW, waistY)
            cubicTo(
                cx + skirtW * 0.56f, waistY + (hemY - waistY) * 0.36f,
                cx + skirtW * 0.92f + skirtSway, hemY - h * 0.05f,
                cx + skirtW + skirtSway, hemY
            )
            quadraticTo(cx + skirtSway, hemY + h * 0.036f, cx - skirtW + skirtSway, hemY)
            cubicTo(
                cx - skirtW * 0.92f + skirtSway, hemY - h * 0.05f,
                cx - skirtW * 0.56f, waistY + (hemY - waistY) * 0.36f,
                cx - waistHalfW, waistY
            )
            close()
        }
        drawPath(
            path = gownPath,
            brush = Brush.verticalGradient(
                colors = listOf(gownPrimary, gownPrimary, gownDeep),
                startY = shoulderY,
                endY = hemY + h * 0.03f
            )
        )

        // Central luminous pastel lilac-pink split petticoat panel
        val panelTopW = w * 0.016f * squashX
        val panelBotW = skirtW * 0.44f
        val centerPanelPath = sunScratchPathB.apply {
            rewind()
            moveTo(cx - panelTopW, waistY + h * 0.010f)
            lineTo(cx + panelTopW, waistY + h * 0.010f)
            cubicTo(
                cx + panelBotW * 0.55f, waistY + (hemY - waistY) * 0.45f,
                cx + panelBotW * 0.92f + skirtSway, hemY - h * 0.03f,
                cx + panelBotW + skirtSway, hemY + h * 0.012f
            )
            quadraticTo(
                cx + skirtSway,
                hemY + h * 0.034f,
                cx - panelBotW + skirtSway,
                hemY + h * 0.012f
            )
            cubicTo(
                cx - panelBotW * 0.92f + skirtSway, hemY - h * 0.03f,
                cx - panelBotW * 0.55f, waistY + (hemY - waistY) * 0.45f,
                cx - panelTopW, waistY + h * 0.010f
            )
            close()
        }
        drawPath(
            path = centerPanelPath,
            brush = Brush.horizontalGradient(
                colors = listOf(
                    gownPrimary.copy(alpha = 0.65f),
                    lilacInset,
                    lilacLight,
                    lilacInset,
                    gownPrimary.copy(alpha = 0.65f)
                ),
                startX = cx - panelBotW,
                endX = cx + panelBotW
            )
        )

        // Satin gown sheen sweep (gentle traveling silk highlight across her skirt)
        val sheenProgress = (0.5f + 0.5f * sin(fxPhase * 0.85f))
        val sheenCenterX = cx - skirtW * 0.48f + sheenProgress * skirtW * 0.96f + skirtSway
        val sheenY = waistY + (hemY - waistY) * (0.28f + sheenProgress * 0.42f)
        drawOval(
            brush = Brush.radialGradient(
                colors = listOf(sunCream.copy(alpha = 0.22f), Color.Transparent),
                center = Offset(sheenCenterX, sheenY),
                radius = skirtW * 0.52f
            ),
            topLeft = Offset(sheenCenterX - skirtW * 0.42f, sheenY - (hemY - waistY) * 0.22f),
            size = Size(skirtW * 0.84f, (hemY - waistY) * 0.44f)
        )

        // Soft vertical satin pleat shading lines on outer and inner skirt
        for (dir in SUN_DIRS) {
            drawLine(
                color = gownDeep.copy(alpha = 0.35f),
                start = Offset(cx + dir * waistHalfW * 0.62f, waistY + h * 0.015f),
                end = Offset(cx + dir * skirtW * 0.70f + skirtSway, hemY + h * 0.005f),
                strokeWidth = (w * 0.010f).coerceAtLeast(0.8f),
                cap = StrokeCap.Round
            )
            // Golden split-seam piping + botanical vine scroll dots along both sides of the center panel!
            val seamStart = Offset(cx + dir * panelTopW, waistY + h * 0.010f)
            val seamEnd = Offset(cx + dir * panelBotW + skirtSway, hemY + h * 0.012f)
            drawLine(
                color = sunGold.copy(alpha = 0.90f),
                start = seamStart,
                end = seamEnd,
                strokeWidth = (w * 0.011f).coerceAtLeast(0.9f),
                cap = StrokeCap.Round
            )
            for (step in 1..5) {
                val st = step / 6f
                val vx = seamStart.x + (seamEnd.x - seamStart.x) * st + dir * w * 0.018f
                val vy = seamStart.y + (seamEnd.y - seamStart.y) * st
                drawCircle(sunGold.copy(alpha = 0.85f), w * 0.0085f, Offset(vx, vy))
                drawCircle(sunGold.copy(alpha = 0.65f), w * 0.0055f, Offset(vx + dir * w * 0.010f, vy - h * 0.010f))
            }
        }

        // Golden hem border trim & central golden floral crest near the bottom of the petticoat
        val hemBorderPath = sunScratchPathC.apply {
            rewind()
            moveTo(cx - skirtW + skirtSway, hemY - h * 0.006f)
            quadraticTo(cx + skirtSway, hemY + h * 0.028f, cx + skirtW + skirtSway, hemY - h * 0.006f)
        }
        drawPath(
            path = hemBorderPath,
            color = sunGold.copy(alpha = 0.88f),
            style = Stroke(width = (w * 0.011f).coerceAtLeast(0.9f), cap = StrokeCap.Round)
        )
        drawMiniWildflower(
            center = Offset(cx + skirtSway, hemY - h * 0.042f),
            radius = w * 0.022f,
            petalColor = sunGold.copy(alpha = 0.85f),
            centerColor = sunCream
        )
        for (hIdx in -2..2) {
            if (hIdx != 0) {
                val hx = cx + hIdx * skirtW * 0.34f + skirtSway
                val hy = hemY - h * 0.022f + (1f - (hIdx * 0.4f) * (hIdx * 0.4f)) * h * 0.012f
                drawCircle(sunGold.copy(alpha = 0.82f), w * 0.009f, Offset(hx, hy))
            }
        }

        // Crisp royal gown outer contour
        drawPath(
            path = gownPath,
            color = gownDeep.copy(alpha = 0.82f),
            style = Stroke(width = contourW, join = StrokeJoin.Round)
        )

        // =========================================================================
        // 4. ROYAL CORSET BODICE (Square Lace Neckline, Golden Crisscross Lacing & V-Waist)
        // =========================================================================
        drawLine(
            color = skinShade,
            start = Offset(cx, neckBaseY - h * 0.042f),
            end = Offset(cx, shoulderY + h * 0.018f),
            strokeWidth = w * 0.056f,
            cap = StrokeCap.Round
        )
        drawLine(
            color = skinLight,
            start = Offset(cx, neckBaseY - h * 0.042f),
            end = Offset(cx, shoulderY + h * 0.016f),
            strokeWidth = w * 0.046f,
            cap = StrokeCap.Round
        )
        val decolletagePath = sunScratchPathB.apply {
            rewind()
            moveTo(cx - w * 0.068f * squashX, shoulderY)
            lineTo(cx + w * 0.068f * squashX, shoulderY)
            lineTo(cx + w * 0.058f * squashX, shoulderY + h * 0.026f)
            quadraticTo(cx, shoulderY + h * 0.032f, cx - w * 0.058f * squashX, shoulderY + h * 0.026f)
            close()
        }
        drawPath(decolletagePath, skinMid)

        // White lace-trimmed square/sweetheart neckline border
        val necklineY = shoulderY + h * 0.026f
        val necklinePath = sunScratchPathB.apply {
            rewind()
            moveTo(cx - w * 0.072f * squashX, shoulderY + h * 0.004f)
            lineTo(cx - w * 0.060f * squashX, necklineY)
            quadraticTo(cx, necklineY + h * 0.008f, cx + w * 0.060f * squashX, necklineY)
            lineTo(cx + w * 0.072f * squashX, shoulderY + h * 0.004f)
        }
        drawPath(
            path = necklinePath,
            color = Color(0xFFFFFBF5),
            style = Stroke(width = (w * 0.015f).coerceAtLeast(1.1f), cap = StrokeCap.Round, join = StrokeJoin.Round)
        )

        // Central rose-lilac corset stomacher panel with 3 golden crisscross X laces
        val corsetTopY = necklineY + h * 0.006f
        val corsetBotY = waistY + h * 0.012f
        val corsetW = w * 0.036f * squashX
        for (dir in SUN_DIRS) {
            drawLine(
                color = sunGold,
                start = Offset(cx + dir * corsetW, corsetTopY),
                end = Offset(cx + dir * corsetW * 0.72f, corsetBotY - h * 0.010f),
                strokeWidth = (w * 0.009f).coerceAtLeast(0.75f),
                cap = StrokeCap.Round
            )
        }
        val rowStep = ((corsetBotY - corsetTopY) - h * 0.012f).coerceAtLeast(h * 0.01f) / 3f
        for (row in 0..2) {
            val y1 = corsetTopY + row * rowStep
            val y2 = y1 + rowStep * 0.82f
            val xSpan = corsetW * (0.90f - row * 0.08f)
            drawLine(roseStripe, Offset(cx - xSpan, y1), Offset(cx + xSpan, y2), (w * 0.008f).coerceAtLeast(0.75f), StrokeCap.Round)
            drawLine(roseStripe, Offset(cx + xSpan, y1), Offset(cx - xSpan, y2), (w * 0.008f).coerceAtLeast(0.75f), StrokeCap.Round)
        }

        // V-pointed golden waist belt with delicate lace trim
        val vWaistPath = sunScratchPathB.apply {
            rewind()
            moveTo(cx - waistHalfW, waistY - h * 0.004f)
            lineTo(cx, waistY + h * 0.018f)
            lineTo(cx + waistHalfW, waistY - h * 0.004f)
        }
        drawPath(
            path = vWaistPath,
            color = sunGold,
            style = Stroke(width = (w * 0.013f).coerceAtLeast(1.0f), cap = StrokeCap.Round, join = StrokeJoin.Round)
        )

        // =========================================================================
        // 5. SIGNATURE VERTICAL-STRIPED PUFF SLEEVES & TRANSLUCENT LILAC FOREARM SLEEVES
        // =========================================================================
        for (dir in SUN_DIRS) {
            val puffCx = cx + dir * (shoulderHalfW + w * 0.018f)
            val puffCy = shoulderY + h * 0.034f
            val puffW = w * 0.072f
            val puffH = h * 0.068f
            drawOval(
                brush = Brush.verticalGradient(
                    colors = listOf(lilacLight, gownPrimary, gownDeep),
                    startY = puffCy - puffH * 0.5f,
                    endY = puffCy + puffH * 0.5f
                ),
                topLeft = Offset(puffCx - puffW * 0.5f, puffCy - puffH * 0.5f),
                size = Size(puffW, puffH)
            )
            // 3 vertical pastel-pink & gold puff stripes
            for (sIdx in -1..1) {
                val sx = puffCx + sIdx * puffW * 0.22f
                drawLine(
                    color = if (sIdx == 0) sunGold.copy(alpha = 0.78f) else roseStripe.copy(alpha = 0.88f),
                    start = Offset(sx, puffCy - puffH * 0.42f),
                    end = Offset(sx, puffCy + puffH * 0.42f),
                    strokeWidth = (w * 0.010f).coerceAtLeast(0.8f),
                    cap = StrokeCap.Round
                )
            }
            drawOval(
                color = gownDeep.copy(alpha = 0.80f),
                topLeft = Offset(puffCx - puffW * 0.5f, puffCy - puffH * 0.5f),
                size = Size(puffW, puffH),
                style = Stroke(width = contourW * 0.85f)
            )
            // White lace cuff at bottom of puff sleeve
            drawLine(
                color = Color(0xFFFFFBF5),
                start = Offset(puffCx - puffW * 0.36f, puffCy + puffH * 0.46f),
                end = Offset(puffCx + puffW * 0.36f, puffCy + puffH * 0.46f),
                strokeWidth = (w * 0.012f).coerceAtLeast(0.95f),
                cap = StrokeCap.Round
            )
        }

        // =========================================================================
        // 5B. LIVING EMERALD CHAMELEON BUDDY PERCHED ON HER RIGHT PUFF SLEEVE
        // =========================================================================
        run {
            val chamHop = if (trickMod == 3) trickPulse * h * 0.036f else 0f
            val chamBounce = sin(fxPhase * 2.2f) * h * 0.005f - jumpVal * h * 0.015f - poseEnergy * h * 0.008f - chamHop
            val chamPivot = Offset(
                cx + shoulderHalfW + w * 0.026f,
                shoulderY + h * 0.006f + chamBounce
            )
            val chamBreath = 1f + 0.075f * sin(fxPhase * 2.2f)
            val chamBodyCol = when {
                trickMod == 3 && trickPulse > 0.1f -> {
                    if ((burstProgress * 4f).toInt() % 2 == 0) Color(0xFF2DD4BF) else Color(0xFFC084FC)
                }
                isFever -> Color(0xFFFACC15)
                isTrickExcited -> Color(0xFF34D399)
                else -> Color(0xFF10B981)
            }
            val chamBellyCol = Color(0xFFA7F3D0)
            val chamDeepCol = Color(0xFF065F46)
            val chamUnit = w * 0.036f
            val tailCurlPhase = sin(fxPhase * 2.4f) * 7f + (if (trickMod == 3) trickPulse * 14f else 0f)
            rotate(degrees = -8f + tailCurlPhase, pivot = chamPivot) {
                // Coiled chameleon tail
                drawArc(
                    color = chamDeepCol,
                    startAngle = -35f,
                    sweepAngle = 250f,
                    useCenter = false,
                    topLeft = Offset(chamPivot.x + chamUnit * 0.35f, chamPivot.y - chamUnit * 0.28f),
                    size = Size(chamUnit * 0.78f, chamUnit * 0.78f),
                    style = Stroke(width = (chamUnit * 0.24f).coerceAtLeast(1.1f), cap = StrokeCap.Round)
                )
                // Dorsal crest spines along back
                for (sp in 0..2) {
                    drawCircle(
                        color = chamDeepCol.copy(alpha = 0.85f),
                        radius = chamUnit * (0.11f - sp * 0.015f),
                        center = Offset(chamPivot.x - chamUnit * (0.18f - sp * 0.22f), chamPivot.y - chamUnit * 0.44f * chamBreath)
                    )
                }
                // Curved breathing chameleon body
                drawOval(
                    color = chamBodyCol,
                    topLeft = Offset(chamPivot.x - chamUnit * 0.55f, chamPivot.y - chamUnit * 0.42f * chamBreath),
                    size = Size(chamUnit * 1.15f, chamUnit * 0.76f * chamBreath)
                )
                drawOval(
                    color = chamBellyCol.copy(alpha = 0.78f),
                    topLeft = Offset(chamPivot.x - chamUnit * 0.35f, chamPivot.y - chamUnit * 0.12f),
                    size = Size(chamUnit * 0.72f, chamUnit * 0.38f * chamBreath)
                )
                // Head & crest facing inward toward Rapunzel
                val headOffset = Offset(chamPivot.x - chamUnit * 0.52f, chamPivot.y - chamUnit * 0.16f)
                drawCircle(chamBodyCol, chamUnit * 0.42f, headOffset)
                drawCircle(chamDeepCol, chamUnit * 0.16f, Offset(headOffset.x + chamUnit * 0.14f, headOffset.y - chamUnit * 0.36f))
                // Playful pink curled tongue flick on Trick 3!
                if (trickMod == 3 && trickPulse > 0.18f) {
                    val tLen = chamUnit * 0.95f * trickPulse
                    val tongueEnd = Offset(headOffset.x - chamUnit * 0.35f - tLen, headOffset.y + chamUnit * 0.06f)
                    drawLine(
                        color = Color(0xFFF472B6),
                        start = Offset(headOffset.x - chamUnit * 0.28f, headOffset.y + chamUnit * 0.08f),
                        end = tongueEnd,
                        strokeWidth = (chamUnit * 0.14f).coerceAtLeast(1f),
                        cap = StrokeCap.Round
                    )
                    drawCircle(Color(0xFFF472B6), chamUnit * 0.14f, tongueEnd)
                }
                // Big curious turret eye (blinks gently with Rapunzel + catches golden lantern glint!)
                drawCircle(Color.White, chamUnit * 0.22f, Offset(headOffset.x - chamUnit * 0.10f, headOffset.y - chamUnit * 0.06f))
                if (isBlinking) {
                    drawLine(
                        color = chamDeepCol,
                        start = Offset(headOffset.x - chamUnit * 0.26f, headOffset.y - chamUnit * 0.06f),
                        end = Offset(headOffset.x + chamUnit * 0.06f, headOffset.y - chamUnit * 0.06f),
                        strokeWidth = (chamUnit * 0.12f).coerceAtLeast(1f),
                        cap = StrokeCap.Round
                    )
                } else {
                    drawCircle(chamDeepCol, chamUnit * 0.12f, Offset(headOffset.x - chamUnit * 0.13f, headOffset.y - chamUnit * 0.06f))
                    drawCircle(sunGold.copy(alpha = 0.85f), chamUnit * 0.055f, Offset(headOffset.x - chamUnit * 0.06f, headOffset.y - chamUnit * 0.01f))
                    drawCircle(Color.White, chamUnit * 0.05f, Offset(headOffset.x - chamUnit * 0.16f, headOffset.y - chamUnit * 0.10f))
                }
            }
        }

        // =========================================================================
        // 6. TWO HANDS TENDERLY CUPPING HER GLOWING TRANSLUCENT SKY LANTERN AT HER HEART!
        // =========================================================================
        val extraLanternLift = when (trickMod) {
            0 -> trickPulse * h * 0.048f
            7 -> trickPulse * h * 0.028f
            else -> 0f
        }
        val lanternLift = sin(fxPhase * 1.4f) * h * 0.013f +
            (if (isHappy || isTrickExcited) h * 0.022f else 0f) +
            poseEnergy * h * 0.030f +
            extraLanternLift
        val lanternSwingX = sin(fxPhase * 1.05f) * w * 0.010f + extraPose * w * 0.020f
        val lanternCenter = Offset(cx + w * 0.024f + lanternSwingX, shoulderY + h * 0.104f - lanternLift)
        val lanternSize = w * (0.106f + poseEnergy * 0.015f + (if (trickMod == 0) trickPulse * 0.012f else 0f))

        // Translucent lilac lower 3/4 sleeves & warm forearms angling inward from puff sleeves to cup the lantern!
        val handRaiseY = if (trickMod == 0) -trickPulse * h * 0.018f else 0f
        val leftElbow = Offset(cx - shoulderHalfW - w * 0.025f, shoulderY + h * 0.072f)
        val rightElbow = Offset(cx + shoulderHalfW + w * 0.025f, shoulderY + h * 0.072f)
        val leftWrist = Offset(lanternCenter.x - lanternSize * 0.44f, lanternCenter.y + lanternSize * 0.46f + handRaiseY)
        val rightWrist = Offset(lanternCenter.x + lanternSize * 0.44f, lanternCenter.y + lanternSize * 0.46f + handRaiseY)

        for (armIdx in 0..1) {
            val elbow = if (armIdx == 0) leftElbow else rightElbow
            val wrist = if (armIdx == 0) leftWrist else rightWrist
            val midForearm = Offset((elbow.x + wrist.x) * 0.52f, (elbow.y + wrist.y) * 0.52f)
            drawLine(
                color = lilacInset,
                start = elbow,
                end = midForearm,
                strokeWidth = w * 0.042f,
                cap = StrokeCap.Round
            )
            drawCircle(Color(0xFFFFFBF5), w * 0.023f, midForearm)
            drawLine(
                color = skinLight,
                start = midForearm,
                end = wrist,
                strokeWidth = w * 0.032f,
                cap = StrokeCap.Round
            )
        }

        // Enchanted artist's paintbrush flourishing beside her hand on Trick 2!
        if (trickMod == 2 && trickPulse > 0.08f) {
            val brushPivot = Offset(rightWrist.x + w * 0.035f, rightWrist.y - h * 0.025f)
            val brushAngle = -35f + sin(burstProgress * 3.5f * PI).toFloat() * 48f
            rotate(degrees = brushAngle, pivot = brushPivot) {
                drawLine(
                    color = Color(0xFF92400E),
                    start = Offset(brushPivot.x - w * 0.02f, brushPivot.y + h * 0.02f),
                    end = Offset(brushPivot.x + w * 0.075f, brushPivot.y - h * 0.075f),
                    strokeWidth = (w * 0.013f).coerceAtLeast(1.1f),
                    cap = StrokeCap.Round
                )
                drawCircle(
                    color = Color(0xFFF472B6).copy(alpha = 0.92f),
                    radius = w * 0.017f,
                    center = Offset(brushPivot.x + w * 0.082f, brushPivot.y - h * 0.082f)
                )
                drawCircle(
                    color = sunGold,
                    radius = w * 0.009f,
                    center = Offset(brushPivot.x + w * 0.086f, brushPivot.y - h * 0.086f)
                )
            }
        }

        // Warm translucent volumetric golden candlelight radiating softly onto her corset, neck, and face
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(
                    Color(0xFFFFFBEB).copy(alpha = (0.58f + trickPulse * 0.14f) * lanternFlicker),
                    sunGold.copy(alpha = (0.32f + trickPulse * 0.12f) * lanternFlicker),
                    sunAmber.copy(alpha = 0.12f * lanternFlicker),
                    Color.Transparent
                ),
                center = lanternCenter,
                radius = lanternSize * 1.92f
            ),
            radius = lanternSize * 1.92f,
            center = lanternCenter
        )

        // Hero glowing translucent Sky Lantern with golden botanical & sun-crest emblem
        drawFloatingSkyLantern(
            center = lanternCenter,
            sizeUnit = lanternSize,
            alpha = 1f,
            flicker = lanternFlicker,
            softBokeh = false,
            showSunCrest = true
        )

        // Both delicate hands & fingers cupping the bottom rim of the glowing lantern (drawn in front of the lantern base!)
        for (dir in SUN_DIRS) {
            val handCx = lanternCenter.x + dir * lanternSize * 0.36f
            val handCy = lanternCenter.y + lanternSize * 0.52f + handRaiseY
            drawOval(
                brush = Brush.radialGradient(
                    colors = SUN_SKIN_HAND_COLORS,
                    center = Offset(handCx - dir * w * 0.006f, handCy - h * 0.005f),
                    radius = w * 0.035f
                ),
                topLeft = Offset(handCx - w * 0.026f, handCy - h * 0.014f),
                size = Size(w * 0.052f, h * 0.028f)
            )
            drawOval(
                color = Color(0xFFD69E88).copy(alpha = 0.78f),
                topLeft = Offset(handCx - w * 0.026f, handCy - h * 0.014f),
                size = Size(w * 0.052f, h * 0.028f),
                style = Stroke(width = contourW * 0.75f)
            )
        }

        // =========================================================================
        // 7. ICONIC FLOOR-SWEEPING GIANT FLOWER-WOVEN GOLDEN BRAID!
        //    Drapes boldly OVER her left shoulder, cascades down her side, and
        //    coils gracefully right across the front of her skirt hem!
        // =========================================================================
        val sundropActive = isHappy || isFever || isTrickExcited || poseEnergy > 0.08f
        val braidLasso = if (trickMod == 5) sin(burstProgress * 2.0 * PI).toFloat() * trickPulse else 0f
        val braidStart = Offset(cx - headR * 0.74f, headCenterY + headR * 0.44f)
        val bP1 = Offset(cx - w * 0.22f, shoulderY + h * 0.06f)
        val bP2 = Offset(cx - w * 0.28f + skirtSway * 0.4f + braidLasso * w * 0.08f, waistY + h * 0.12f)
        val bP3 = Offset(cx - w * 0.22f + skirtSway * 0.8f + braidLasso * w * 0.12f, hemY - h * 0.025f - abs(braidLasso) * h * 0.04f)
        val bQ1 = Offset(cx - w * 0.14f + skirtSway * 0.8f + braidLasso * w * 0.10f, hemY + h * 0.036f - abs(braidLasso) * h * 0.04f)
        val bQ2 = Offset(cx + w * 0.06f + skirtSway * 0.6f + braidLasso * w * 0.06f, hemY + h * 0.032f - abs(braidLasso) * h * 0.03f)
        val bQ3 = Offset(cx + w * 0.20f + skirtSway * 0.5f + braidLasso * w * 0.04f, hemY - h * 0.010f)

        fun evalCubic(p0: Offset, p1: Offset, p2: Offset, p3: Offset, u: Float): Offset {
            val inv = 1f - u
            val b0 = inv * inv * inv
            val b1 = 3f * inv * inv * u
            val b2 = 3f * inv * u * u
            val b3 = u * u * u
            return Offset(
                b0 * p0.x + b1 * p1.x + b2 * p2.x + b3 * p3.x,
                b0 * p0.y + b1 * p1.y + b2 * p2.y + b3 * p3.y
            )
        }

        fun evalBraidPoint(t: Float, idx: Int): Offset {
            val base = if (t <= 0.62f) {
                evalCubic(braidStart, bP1, bP2, bP3, (t / 0.62f).coerceIn(0f, 1f))
            } else {
                evalCubic(bP3, bQ1, bQ2, bQ3, ((t - 0.62f) / 0.38f).coerceIn(0f, 1f))
            }
            val waveAmp = w * (0.007f + t * 0.010f + poseEnergy * 0.012f + abs(braidLasso) * 0.014f)
            val waveOffset = sin(fxPhase * 1.55f - idx * 0.44f) * waveAmp
            val inertia = -shiftX * w * 0.24f * t
            val xOff = (waveOffset + inertia) * (1f - t * 0.45f)
            val yOff = waveOffset * 0.42f * t
            return Offset(base.x + xOff, base.y + yOff)
        }

        val braidSegments = 13
        for (seg in 0 until braidSegments) {
            val p = evalBraidPoint(seg / (braidSegments - 1f), seg)
            sunBraidPtsX[seg] = p.x
            sunBraidPtsY[seg] = p.y
        }

        for (seg in 0 until braidSegments) {
            val t = seg / (braidSegments - 1f)
            val pt = Offset(sunBraidPtsX[seg], sunBraidPtsY[seg])
            val prevIdx = (seg - 1).coerceAtLeast(0)
            val nextIdx = (seg + 1).coerceAtMost(braidSegments - 1)
            val tangentX = sunBraidPtsX[nextIdx] - sunBraidPtsX[prevIdx]
            val tangentY = sunBraidPtsY[nextIdx] - sunBraidPtsY[prevIdx]
            val plaitRotDeg = (atan2(tangentY, tangentX) * (180f / PI.toFloat())) - 90f

            val segW = w * (0.068f - t * 0.014f)
            val segH = h * (0.052f - t * 0.010f)

            // Continuous gentle "Flower, Gleam & Glow" golden Sundrop luster wave (intensifies on touch/trick/lagoon!)
            val glowWave = (0.5f + 0.5f * sin(fxPhase * 2.4f - seg * 0.52f)).coerceIn(0f, 1f)
            val baseSundrop = if (sundropActive) {
                (0.22f + glowWave * 0.34f) * (if (isFever || trickMod == 1) 1.22f else 1f)
            } else {
                0.08f + glowWave * 0.14f
            }
            val glowRadius = segW * 1.48f
            translate(left = pt.x, top = pt.y) {
                scale(scaleX = glowRadius, scaleY = glowRadius, pivot = Offset.Zero) {
                    drawCircle(
                        brush = SUN_BRAID_GLOW_UNIT_BRUSH,
                        radius = 1f,
                        center = Offset.Zero,
                        alpha = baseSundrop.coerceAtMost(0.66f)
                    )
                }
            }

            // Plump 3D heart-woven sunlit golden plait lobes rotated smoothly along the curve!
            rotate(degrees = plaitRotDeg, pivot = pt) {
                for (side in SUN_DIRS) {
                    val lobeX = pt.x + side * segW * 0.27f
                    val lobeY = pt.y + (if (side < 0) -segH * 0.07f else segH * 0.07f)
                    rotate(degrees = side * -24f, pivot = Offset(lobeX, lobeY)) {
                        drawOval(
                            color = hairBase,
                            topLeft = Offset(lobeX - segW * 0.52f, lobeY - segH * 0.50f),
                            size = Size(segW * 1.04f, segH)
                        )
                        drawOval(
                            color = hairDeep.copy(alpha = 0.44f),
                            topLeft = Offset(lobeX - segW * 0.52f, lobeY - segH * 0.50f),
                            size = Size(segW * 1.04f, segH),
                            style = Stroke(width = contourW * 0.72f)
                        )
                        drawLine(
                            color = sunCream.copy(alpha = 0.80f),
                            start = Offset(lobeX - segW * 0.22f, lobeY - segH * 0.16f),
                            end = Offset(lobeX + segW * 0.18f, lobeY + segH * 0.12f),
                            strokeWidth = (w * 0.008f).coerceAtLeast(0.75f),
                            cap = StrokeCap.Round
                        )
                    }
                }
            }

            // Dainty pastel wildflowers woven neatly along the center seam (keeping the gold braid the star!)
            if (seg % 2 == 1) {
                drawMiniWildflower(
                    center = pt,
                    radius = w * (0.017f - t * 0.002f),
                    petalColor = flowerPalette[(seg / 2) % flowerPalette.size],
                    centerColor = if (seg % 4 == 1) sunGold else sunCream
                )
            }
        }

        // Lush curling golden teardrop brush tip sweeping up from the lavender bow at the hem!
        val lastBraidPt = Offset(sunBraidPtsX[braidSegments - 1], sunBraidPtsY[braidSegments - 1])
        val tipSway = sin(fxPhase * 1.6f - 3.5f) * w * 0.016f
        val braidTailPath = sunScratchPathC.apply {
            rewind()
            moveTo(lastBraidPt.x + w * 0.012f, lastBraidPt.y - h * 0.014f)
            cubicTo(
                lastBraidPt.x + w * 0.068f + tipSway, lastBraidPt.y - h * 0.026f,
                lastBraidPt.x + w * 0.105f + tipSway, lastBraidPt.y + h * 0.014f,
                lastBraidPt.x + w * 0.072f + tipSway, lastBraidPt.y + h * 0.036f
            )
            cubicTo(
                lastBraidPt.x + w * 0.042f + tipSway * 0.5f, lastBraidPt.y + h * 0.046f,
                lastBraidPt.x + w * 0.022f, lastBraidPt.y + h * 0.026f,
                lastBraidPt.x + w * 0.008f, lastBraidPt.y + h * 0.014f
            )
            close()
        }
        drawPath(
            path = braidTailPath,
            brush = Brush.horizontalGradient(
                colors = SUN_HAIR_COLORS,
                startX = lastBraidPt.x,
                endX = lastBraidPt.x + w * 0.10f
            )
        )
        drawPath(braidTailPath, hairDeep.copy(alpha = 0.48f), style = Stroke(contourW * 0.78f))

        // Sculpted Lavender Satin Ribbon Bow tying the end of her floor-length golden braid!
        val bowCenter = Offset(lastBraidPt.x + w * 0.010f, lastBraidPt.y)
        rotate(degrees = -52f, pivot = bowCenter) {
            for (side in SUN_DIRS) {
                val loopPath = sunScratchPathB.apply {
                    rewind()
                    moveTo(bowCenter.x, bowCenter.y)
                    cubicTo(
                        bowCenter.x + side * w * 0.042f, bowCenter.y - h * 0.022f,
                        bowCenter.x + side * w * 0.046f, bowCenter.y + h * 0.018f,
                        bowCenter.x, bowCenter.y + h * 0.004f
                    )
                    close()
                }
                drawPath(loopPath, lilacInset)
                drawPath(loopPath, gownPrimary, style = Stroke((w * 0.007f).coerceAtLeast(0.7f)))
                drawLine(
                    color = lilacInset,
                    start = bowCenter,
                    end = Offset(bowCenter.x + side * w * 0.024f + tipSway * 0.3f, bowCenter.y + h * 0.034f),
                    strokeWidth = (w * 0.011f).coerceAtLeast(0.9f),
                    cap = StrokeCap.Round
                )
            }
            drawCircle(gownPrimary, w * 0.011f, bowCenter)
        }

        // =========================================================================
        // 8. SWEET STORYBOOK SUN-PRINCESS PORTRAIT (Soft Rounded Porcelain Face,
        //    Gentle Brows, Luminous Spring-Emerald Eyes & Plush Golden Bangs)
        // =========================================================================
        val headTiltDeg = -sin(fxPhase * 0.9f + 0.5f) * 3.0f + extraPose * 3.5f
        rotate(degrees = headTiltDeg, pivot = Offset(cx, neckBaseY - h * 0.02f)) {
            // Delicate ears peeking gently behind her golden hair
            for (dir in SUN_DIRS) {
                val earX = cx + dir * headR * 0.85f
                val earY = headCenterY + headR * 0.12f
                drawOval(
                    color = skinMid,
                    topLeft = Offset(earX - w * 0.014f, earY - h * 0.020f),
                    size = Size(w * 0.028f, h * 0.040f)
                )
            }

            // Soft, sweet rounded storybook princess face (gentle cheeks & curved chin)
            val facePath = sunScratchPathA.apply {
                rewind()
                val fLeft = cx - headR * 0.86f
                val fRight = cx + headR * 0.86f
                val fTop = headCenterY - headR * 0.84f
                val fBot = headCenterY + headR * 0.94f
                moveTo(cx, fTop)
                cubicTo(cx + headR * 0.60f, fTop, fRight, headCenterY - headR * 0.24f, fRight, headCenterY + headR * 0.20f)
                cubicTo(fRight, fBot - headR * 0.20f, cx + headR * 0.35f, fBot, cx, fBot)
                cubicTo(cx - headR * 0.35f, fBot, fLeft, fBot - headR * 0.20f, fLeft, headCenterY + headR * 0.20f)
                cubicTo(fLeft, headCenterY - headR * 0.24f, cx - headR * 0.60f, fTop, cx, fTop)
                close()
            }
            drawPath(
                path = facePath,
                brush = Brush.radialGradient(
                    colors = SUN_SKIN_FACE_COLORS,
                    center = Offset(cx, headCenterY - headR * 0.06f),
                    radius = headR * 1.12f
                )
            )
            // Subtle warm lantern candlelight bounce softly warming her lower cheeks and chin
            drawOval(
                brush = Brush.radialGradient(
                    colors = listOf(
                        sunGold.copy(alpha = (0.16f + trickPulse * 0.12f) * lanternFlicker),
                        Color.Transparent
                    ),
                    center = Offset(cx, headCenterY + headR * 0.72f),
                    radius = headR * 0.85f
                ),
                topLeft = Offset(cx - headR * 0.72f, headCenterY + headR * 0.16f),
                size = Size(headR * 1.44f, headR * 0.76f)
            )
            drawPath(
                path = facePath,
                color = Color(0xFFD8B4A6).copy(alpha = 0.72f),
                style = Stroke(width = contourW * 0.85f)
            )

            // Soft warm rose cheek blush & delicate sunlit freckles (clean nose, no harsh blob!)
            val eyeY = headCenterY + headR * 0.12f
            val eyeX = headR * 0.38f
            val leftEye = Offset(cx - eyeX, eyeY)
            val rightEye = Offset(cx + eyeX, eyeY)
            val blushAlpha = if (isHappy) 0.44f else 0.28f
            drawOval(
                color = Color(0xFFFDA4AF).copy(alpha = blushAlpha),
                topLeft = Offset(leftEye.x - w * 0.064f, eyeY + headR * 0.22f),
                size = Size(w * 0.090f, h * 0.042f)
            )
            drawOval(
                color = Color(0xFFFDA4AF).copy(alpha = blushAlpha),
                topLeft = Offset(rightEye.x - w * 0.026f, eyeY + headR * 0.22f),
                size = Size(w * 0.090f, h * 0.042f)
            )
            val freckleCol = Color(0xFFE08E79).copy(alpha = 0.28f)
            val freckleR = (w * 0.0036f).coerceAtLeast(0.45f)
            for (fxOff in SUN_FRECKLE_OFFSETS) {
                val fyOff = if (abs(fxOff) < 0.02f) 0.20f else 0.27f
                drawCircle(freckleCol, freckleR, Offset(cx + w * fxOff, eyeY + headR * fyOff))
            }

            // Gentle, innocent warm honey eyebrows sloping upward toward the center
            val browCol = Color(0xFF9A6324)
            val browY = eyeY - headR * 0.37f
            val browStroke = (w * 0.011f).coerceAtLeast(0.95f)
            drawLine(
                browCol,
                Offset(leftEye.x - headR * 0.21f, browY + headR * 0.04f),
                Offset(leftEye.x + headR * 0.16f, browY - headR * 0.04f),
                browStroke,
                StrokeCap.Round
            )
            drawLine(
                browCol,
                Offset(rightEye.x - headR * 0.16f, browY - headR * 0.04f),
                Offset(rightEye.x + headR * 0.21f, browY + headR * 0.04f),
                browStroke,
                StrokeCap.Round
            )

            // LUMINOUS, WARM SPRING-EMERALD EYES (Soft cocoa lashes, bright jade iris & mint glow)
            val lashBrown = Color(0xFF4A2511)
            when {
                mood == PipMood.CHEER -> {
                    drawHappyArcEye(leftEye, w * 0.050f, lashBrown)
                    drawHappyArcEye(rightEye, w * 0.050f, lashBrown)
                    drawLine(
                        lashBrown,
                        Offset(leftEye.x - w * 0.050f, eyeY + w * 0.008f),
                        Offset(leftEye.x - w * 0.066f, eyeY - w * 0.008f),
                        browStroke,
                        StrokeCap.Round
                    )
                    drawLine(
                        lashBrown,
                        Offset(rightEye.x + w * 0.050f, eyeY + w * 0.008f),
                        Offset(rightEye.x + w * 0.066f, eyeY - w * 0.008f),
                        browStroke,
                        StrokeCap.Round
                    )
                }
                isBlinking -> {
                    for (eye in listOf(leftEye, rightEye)) {
                        val blinkArc = sunScratchPathB.apply {
                            rewind()
                            moveTo(eye.x - w * 0.048f, eyeY)
                            quadraticTo(eye.x, eyeY + w * 0.020f, eye.x + w * 0.048f, eyeY)
                        }
                        drawPath(blinkArc, lashBrown, style = Stroke((w * 0.017f).coerceAtLeast(1.2f), cap = StrokeCap.Round))
                    }
                }
                mood == PipMood.OOPS -> {
                    val r = w * 0.041f
                    drawCircle(Color.White, r, leftEye)
                    drawCircle(Color.White, r, rightEye)
                    drawCircle(Color(0xFF16A34A), r * 0.65f, leftEye)
                    drawCircle(Color(0xFF16A34A), r * 0.65f, rightEye)
                    drawCircle(Color(0xFF1E293B), r * 0.36f, leftEye)
                    drawCircle(Color(0xFF1E293B), r * 0.36f, rightEye)
                    drawCircle(Color.White, r * 0.24f, Offset(leftEye.x - r * 0.22f, leftEye.y - r * 0.22f))
                    drawCircle(Color.White, r * 0.24f, Offset(rightEye.x - r * 0.22f, rightEye.y - r * 0.22f))
                    drawCircle(lashBrown, r, leftEye, style = Stroke(browStroke))
                    drawCircle(lashBrown, r, rightEye, style = Stroke(browStroke))
                }
                else -> {
                    val gazeX = sin(fxPhase * 0.7f) * w * 0.0025f
                    val gazeY = if (isHappy) -h * 0.0015f else cos(fxPhase * 0.7f) * h * 0.0015f
                    fun drawSweetEmeraldEye(center: Offset, isLeft: Boolean) {
                        val dir = if (isLeft) -1f else 1f
                        val eyeR = w * 0.046f
                        // Clean soft white sclera
                        drawOval(
                            color = Color.White,
                            topLeft = Offset(center.x - eyeR * 1.08f, center.y - eyeR * 1.12f),
                            size = Size(eyeR * 2.16f, eyeR * 2.12f)
                        )
                        // Bright, cheerful spring-emerald iris gradient
                        val irisCenter = Offset(center.x + gazeX, center.y + gazeY)
                        drawCircle(
                            brush = Brush.verticalGradient(
                                colors = SUN_IRIS_COLORS,
                                startY = irisCenter.y - eyeR * 0.88f,
                                endY = irisCenter.y + eyeR * 0.88f
                            ),
                            radius = eyeR * 0.86f,
                            center = irisCenter
                        )
                        if (isFever) {
                            drawStarSpark(irisCenter, eyeR * 0.76f, Color.White)
                        } else {
                            // Soft slate-espresso pupil (never harsh/eerie)
                            drawCircle(Color(0xFF1E293B), eyeR * 0.42f, irisCenter)
                            // Gentle mint-cream lower crescent highlight
                            drawArc(
                                color = Color(0xFFDCFCE7).copy(alpha = 0.90f),
                                startAngle = 25f,
                                sweepAngle = 130f,
                                useCenter = false,
                                topLeft = Offset(irisCenter.x - eyeR * 0.60f, irisCenter.y - eyeR * 0.60f),
                                size = Size(eyeR * 1.20f, eyeR * 1.20f),
                                style = Stroke((eyeR * 0.19f).coerceAtLeast(0.95f), cap = StrokeCap.Round)
                            )
                            // Crisp twin white specular catchlights + warm golden lantern reflection glint
                            drawCircle(Color.White, eyeR * 0.30f, Offset(irisCenter.x - eyeR * 0.27f, irisCenter.y - eyeR * 0.29f))
                            drawCircle(Color.White.copy(alpha = 0.86f), eyeR * 0.14f, Offset(irisCenter.x + eyeR * 0.23f, irisCenter.y + eyeR * 0.22f))
                            drawCircle(
                                sunGold.copy(alpha = 0.65f * lanternFlicker),
                                eyeR * 0.16f,
                                Offset(irisCenter.x - dir * eyeR * 0.14f, irisCenter.y + eyeR * 0.34f)
                            )
                            if (mood == PipMood.VICTORY) {
                                drawStarSpark(
                                    center = Offset(irisCenter.x - eyeR * 0.26f, irisCenter.y - eyeR * 0.28f),
                                    r = eyeR * 0.42f,
                                    color = Color.White
                                )
                            }
                        }
                        // Soft rounded upper cocoa eyelash arch
                        val lashPath = sunScratchPathB.apply {
                            rewind()
                            moveTo(center.x - eyeR * 1.02f, center.y - eyeR * 0.20f)
                            quadraticTo(center.x, center.y - eyeR * 1.34f, center.x + eyeR * 1.02f, center.y - eyeR * 0.20f)
                        }
                        drawPath(
                            lashPath,
                            lashBrown,
                            style = Stroke(width = (w * 0.018f).coerceAtLeast(1.35f), cap = StrokeCap.Round)
                        )
                        // Subtle delicate outer lash flick
                        drawLine(
                            lashBrown,
                            Offset(center.x + dir * eyeR * 0.94f, center.y - eyeR * 0.25f),
                            Offset(center.x + dir * eyeR * 1.24f, center.y - eyeR * 0.52f),
                            (w * 0.012f).coerceAtLeast(0.95f),
                            StrokeCap.Round
                        )
                    }
                    drawSweetEmeraldEye(leftEye, isLeft = true)
                    drawSweetEmeraldEye(rightEye, isLeft = false)
                }
            }

            // Sweet storybook rose-pink smile (soft & warm, zero harsh teeth or dark liner)
            val mouthY = eyeY + headR * 0.44f
            when {
                isHappy -> {
                    val smileW = w * 0.090f
                    val smileH = h * 0.040f
                    val smilePath = sunScratchPathB.apply {
                        rewind()
                        moveTo(cx - smileW * 0.5f, mouthY - smileH * 0.10f)
                        quadraticTo(cx, mouthY + smileH * 0.90f, cx + smileW * 0.5f, mouthY - smileH * 0.10f)
                        close()
                    }
                    drawPath(smilePath, Color(0xFFF43F5E).copy(alpha = 0.85f))
                    drawPath(
                        smilePath,
                        Color(0xFFBE123C).copy(alpha = 0.72f),
                        style = Stroke((w * 0.0095f).coerceAtLeast(0.8f), join = StrokeJoin.Round)
                    )
                }
                mood == PipMood.OOPS -> {
                    drawCircle(Color(0xFFF43F5E).copy(alpha = 0.82f), w * 0.017f, Offset(cx, mouthY + h * 0.007f))
                }
                else -> {
                    val sereneSmile = sunScratchPathB.apply {
                        rewind()
                        moveTo(cx - w * 0.042f, mouthY)
                        quadraticTo(cx, mouthY + h * 0.020f, cx + w * 0.042f, mouthY)
                    }
                    drawPath(
                        sereneSmile,
                        Color(0xFFCC5B72),
                        style = Stroke(width = (w * 0.014f).coerceAtLeast(1.05f), cap = StrokeCap.Round)
                    )
                }
            }

            // =========================================================================
            // 9. LUSH, PLUMP ROUNDED GOLDEN PRINCESS BANGS & WILDFLOWER HAIR CLUSTER!
            // =========================================================================
            // Soft flowing golden side-framing locks curling gently alongside her cheeks
            for (dir in SUN_DIRS) {
                val curlPath = sunScratchPathC.apply {
                    rewind()
                    moveTo(cx + dir * headR * 0.92f, headCenterY - headR * 0.08f)
                    cubicTo(
                        cx + dir * headR * 1.10f, headCenterY + headR * 0.24f,
                        cx + dir * headR * 1.02f, headCenterY + headR * 0.62f,
                        cx + dir * headR * 0.78f, headCenterY + headR * 0.72f
                    )
                    quadraticTo(
                        cx + dir * headR * 0.86f, headCenterY + headR * 0.34f,
                        cx + dir * headR * 0.80f, headCenterY + headR * 0.02f
                    )
                    close()
                }
                drawPath(
                    path = curlPath,
                    color = hairBase
                )
                drawPath(
                    path = curlPath,
                    color = hairDeep.copy(alpha = 0.42f),
                    style = Stroke(width = contourW * 0.72f, join = StrokeJoin.Round)
                )
            }

            val bangsPath = sunScratchPathA.apply {
                rewind()
                moveTo(cx - headR * 1.04f, headCenterY + headR * 0.14f)
                cubicTo(
                    cx - headR * 1.06f, headCenterY - headR * 0.84f,
                    cx - headR * 0.36f, headTop - headR * 0.28f,
                    cx + headR * 0.14f, headTop - headR * 0.18f
                )
                cubicTo(
                    cx + headR * 0.80f, headTop - headR * 0.14f,
                    cx + headR * 1.08f, headCenterY - headR * 0.58f,
                    cx + headR * 1.02f, headCenterY + headR * 0.15f
                )
                quadraticTo(
                    cx + headR * 0.80f, headCenterY - headR * 0.40f,
                    cx + headR * 0.30f, headCenterY - headR * 0.46f
                )
                quadraticTo(
                    cx - headR * 0.06f, headCenterY - headR * 0.26f,
                    cx - headR * 0.46f, headCenterY - headR * 0.44f
                )
                quadraticTo(
                    cx - headR * 0.84f, headCenterY - headR * 0.34f,
                    cx - headR * 1.04f, headCenterY + headR * 0.14f
                )
                close()
            }
            drawPath(
                path = bangsPath,
                brush = Brush.verticalGradient(
                    colors = SUN_HAIR_COLORS,
                    startY = headTop - headR * 0.25f,
                    endY = headCenterY + headR * 0.16f
                )
            )
            // Soft sunlit golden sheen ribbon across crown
            val hairSheen = sunScratchPathB.apply {
                rewind()
                moveTo(cx - headR * 0.44f, headTop + headR * 0.10f)
                quadraticTo(cx + headR * 0.08f, headTop - headR * 0.06f, cx + headR * 0.54f, headTop + headR * 0.15f)
            }
            drawPath(
                hairSheen,
                sunCream.copy(alpha = 0.84f),
                style = Stroke(width = (w * 0.020f).coerceAtLeast(1.3f), cap = StrokeCap.Round)
            )
            drawPath(
                path = bangsPath,
                color = hairDeep.copy(alpha = 0.52f),
                style = Stroke(width = contourW * 0.85f, join = StrokeJoin.Round)
            )

            // Signature cluster of pastel wildflowers tucked into the upper-left side of her golden waves
            drawMiniWildflower(
                center = Offset(cx - headR * 0.72f, headCenterY - headR * 0.36f),
                radius = w * 0.021f,
                petalColor = Color(0xFFFFFBEB),
                centerColor = sunGold
            )
            drawMiniWildflower(
                center = Offset(cx - headR * 0.56f, headCenterY - headR * 0.54f),
                radius = w * 0.018f,
                petalColor = Color(0xFFC084FC),
                centerColor = sunCream
            )
            drawMiniWildflower(
                center = Offset(cx - headR * 0.78f, headCenterY - headR * 0.16f),
                radius = w * 0.015f,
                petalColor = roseStripe,
                centerColor = sunGold
            )

            if (effectiveHat != "hat_none") {
                drawMascotHat(effectiveHat, "mascot_aurelia", cx, headTop - headR * 0.11f, headR * 1.98f, eyeY, w, h)
            }
        }
    }

    // =========================================================================
    // 10. FOREGROUND RISING SKY LANTERNS & DRIFTING SUNDROP SPARKLES
    // =========================================================================
    val fgLanternProg = ((fxPhase / twoPi) + 0.46f) % 1f
    val fgLanternFade = sin(fgLanternProg * PI).toFloat().coerceIn(0f, 1f)
    drawFloatingSkyLantern(
        center = Offset(
            w * 0.86f + sin(fxPhase * 1.2f) * w * 0.022f,
            h * (0.82f - fgLanternProg * 0.64f)
        ),
        sizeUnit = w * 0.050f,
        alpha = fgLanternFade * 0.88f,
        flicker = lanternFlicker,
        softBokeh = false,
        showSunCrest = true
    )

    for (i in 0 until 4) {
        val norm = ((fxPhase / twoPi) + i * 0.25f) % 1f
        val mx = w * (0.14f + i * 0.24f) + sin(fxPhase + i * 1.7f) * w * 0.028f
        val my = h * (0.84f - norm * 0.68f)
        val fade = sin(norm * PI).toFloat().coerceIn(0f, 1f)
        if (i % 2 == 0) {
            drawMiniWildflower(
                center = Offset(mx, my),
                radius = w * (0.019f + extraPose * 0.006f),
                petalColor = if (i == 0) Color(0xFFE9D5FF) else roseStripe,
                centerColor = sunGold,
                alpha = 0.86f * fade
            )
        } else {
            drawStarSpark(
                center = Offset(mx, my),
                r = w * 0.024f * fade,
                color = if (i == 1) sunCream.copy(alpha = 0.92f * fade) else sunGold.copy(alpha = 0.88f * fade)
            )
        }
    }
}

/**
 * Reusable translucent glowing golden sky lantern with warm paper gradient, bamboo rim,
 * flickering candle flame core, and optional miniature 8-ray royal sun crest emblem.
 */
internal fun DrawScope.drawFloatingSkyLantern(
    center: Offset,
    sizeUnit: Float,
    alpha: Float = 1f,
    flicker: Float = 1f,
    softBokeh: Boolean = false,
    showSunCrest: Boolean = false
) {
    if (alpha <= 0.02f || sizeUnit <= 0.5f) return
    val lw = sizeUnit * 0.96f
    val lh = sizeUnit * 1.22f

    val haloRadius = sizeUnit * (if (softBokeh) 1.65f else 1.50f)
    translate(left = center.x, top = center.y) {
        scale(scaleX = haloRadius, scaleY = haloRadius, pivot = Offset.Zero) {
            drawCircle(
                brush = SUN_LANTERN_HALO_UNIT_BRUSH,
                radius = 1f,
                center = Offset.Zero,
                alpha = (alpha * flicker).coerceIn(0f, 1f)
            )
        }
    }

    val bodyPath = sunScratchPathA.apply {
        rewind()
        moveTo(center.x - lw * 0.44f, center.y - lh * 0.46f)
        quadraticTo(center.x, center.y - lh * 0.58f, center.x + lw * 0.44f, center.y - lh * 0.46f)
        cubicTo(
            center.x + lw * 0.54f, center.y - lh * 0.08f,
            center.x + lw * 0.46f, center.y + lh * 0.28f,
            center.x + lw * 0.34f, center.y + lh * 0.48f
        )
        quadraticTo(center.x, center.y + lh * 0.54f, center.x - lw * 0.34f, center.y + lh * 0.48f)
        cubicTo(
            center.x - lw * 0.46f, center.y + lh * 0.28f,
            center.x - lw * 0.54f, center.y - lh * 0.08f,
            center.x - lw * 0.44f, center.y - lh * 0.46f
        )
        close()
    }
    drawPath(
        path = bodyPath,
        color = Color(0xFFFDE047).copy(alpha = 0.92f * alpha)
    )

    if (!softBokeh) {
        val rimStroke = (sizeUnit * 0.075f).coerceAtLeast(0.8f)
        drawPath(bodyPath, Color(0xFFB45309).copy(alpha = 0.68f * alpha), style = Stroke(rimStroke))
        drawOval(
            color = Color(0xFF92400E).copy(alpha = 0.72f * alpha),
            topLeft = Offset(center.x - lw * 0.33f, center.y + lh * 0.42f),
            size = Size(lw * 0.66f, lh * 0.13f)
        )
        drawCircle(
            color = Color(0xFFFFFBEB).copy(alpha = 0.96f * alpha * flicker),
            radius = lw * 0.16f,
            center = Offset(center.x, center.y + lh * 0.34f)
        )
        if (showSunCrest) {
            drawSunCrestMandala(
                center = Offset(center.x, center.y - lh * 0.04f),
                radius = lw * 0.27f,
                rotationDeg = 0f,
                color = Color(0xFFB45309).copy(alpha = 0.65f * alpha),
                strokeWidth = rimStroke * 0.85f
            )
        }
    }
}

/**
 * Miniature 5-petal wildflower used in Aurelia's golden braid, tap petal swirls, and reveal.
 */
internal fun DrawScope.drawMiniWildflower(
    center: Offset,
    radius: Float,
    petalColor: Color,
    centerColor: Color = Color(0xFFFCD34D),
    alpha: Float = 1f
) {
    if (radius <= 0.5f || alpha <= 0.02f) return
    for (i in 0 until 5) {
        val a = (i * 72.0 - 90.0) * PI / 180.0
        val px = center.x + (cos(a) * radius * 0.68f).toFloat()
        val py = center.y + (sin(a) * radius * 0.68f).toFloat()
        drawCircle(petalColor.copy(alpha = alpha), radius * 0.48f, Offset(px, py))
    }
    drawCircle(centerColor.copy(alpha = alpha), radius * 0.34f, center)
}

/**
 * Radiant 8-ray royal sun crest mandala used on Aurelia's floating lantern, twilight sky, tap FX, and unlock reveal.
 */
internal fun DrawScope.drawSunCrestMandala(
    center: Offset,
    radius: Float,
    rotationDeg: Float,
    color: Color,
    strokeWidth: Float = 2f
) {
    if (radius <= 0.5f) return
    rotate(degrees = rotationDeg, pivot = center) {
        drawCircle(color, radius * 0.34f, center, style = Stroke(strokeWidth))
        drawCircle(color.copy(alpha = color.alpha * 0.45f), radius * 0.22f, center)
        for (i in 0 until 8) {
            val a = i * PI / 4.0
            val inner = radius * 0.40f
            val outer = if (i % 2 == 0) radius else radius * 0.74f
            drawLine(
                color = color,
                start = Offset(center.x + (cos(a) * inner).toFloat(), center.y + (sin(a) * inner).toFloat()),
                end = Offset(center.x + (cos(a) * outer).toFloat(), center.y + (sin(a) * outer).toFloat()),
                strokeWidth = if (i % 2 == 0) strokeWidth * 1.15f else strokeWidth * 0.82f,
                cap = StrokeCap.Round
            )
        }
    }
}

/**
 * Aurelia Exclusive Hat ("hat_sun_diadem"): Solstice Tiara — sculpted golden filigree diadem
 * with a glowing royal amethyst jewel & sunburst crown star.
 */
internal fun DrawScope.drawSunDiademTiara(
    cx: Float,
    headTop: Float,
    bodyW: Float,
    w: Float,
    h: Float
) {
    val tw = bodyW * 0.72f
    val th = h * 0.145f
    val baseY = headTop + h * 0.028f
    val strokeW = (w * 0.010f).coerceAtLeast(0.85f)

    drawCircle(
        brush = Brush.radialGradient(
            colors = listOf(Color(0xFFFDE047).copy(alpha = 0.52f), Color.Transparent),
            center = Offset(cx, baseY - th * 0.68f),
            radius = tw * 0.40f
        ),
        radius = tw * 0.40f,
        center = Offset(cx, baseY - th * 0.68f)
    )

    val tiaraPath = sunScratchPathA.apply {
        rewind()
        moveTo(cx - tw * 0.48f, baseY)
        lineTo(cx - tw * 0.52f, baseY - th * 0.48f)
        lineTo(cx - tw * 0.31f, baseY - th * 0.22f)
        lineTo(cx - tw * 0.22f, baseY - th * 0.76f)
        lineTo(cx - tw * 0.09f, baseY - th * 0.38f)
        lineTo(cx, baseY - th * 1.12f)
        lineTo(cx + tw * 0.09f, baseY - th * 0.38f)
        lineTo(cx + tw * 0.22f, baseY - th * 0.76f)
        lineTo(cx + tw * 0.31f, baseY - th * 0.22f)
        lineTo(cx + tw * 0.52f, baseY - th * 0.48f)
        lineTo(cx + tw * 0.48f, baseY)
        quadraticTo(cx, baseY + h * 0.016f, cx - tw * 0.48f, baseY)
        close()
    }
    drawPath(
        path = tiaraPath,
        brush = Brush.verticalGradient(
            colors = listOf(Color(0xFFFFFBEB), Color(0xFFFDE047), Color(0xFFF59E0B)),
            startY = baseY - th * 1.12f,
            endY = baseY + h * 0.02f
        )
    )
    drawPath(
        path = tiaraPath,
        color = Color(0xFFB45309).copy(alpha = 0.84f),
        style = Stroke(width = strokeW, join = StrokeJoin.Round)
    )

    val gemY = baseY - th * 0.40f
    val gr = w * 0.021f
    val gem = sunScratchPathB.apply {
        rewind()
        moveTo(cx, gemY - gr * 1.25f)
        lineTo(cx + gr * 0.82f, gemY)
        lineTo(cx, gemY + gr * 1.25f)
        lineTo(cx - gr * 0.82f, gemY)
        close()
    }
    drawPath(gem, Color(0xFFA855F7))
    drawCircle(Color.White, gr * 0.34f, Offset(cx - gr * 0.16f, gemY - gr * 0.22f))

    drawCircle(Color(0xFFFFFBEB), w * 0.011f, Offset(cx - tw * 0.22f, baseY - th * 0.46f))
    drawCircle(Color(0xFFFFFBEB), w * 0.011f, Offset(cx + tw * 0.22f, baseY - th * 0.46f))
    drawStarSpark(Offset(cx, baseY - th * 1.18f), w * 0.030f, Color(0xFFFFFBEB))
}

/**
 * Aurelia Exclusive Live FX ("fx_sky_lanterns") — Back Twilight Lagoon Glow & Ascending Lantern Flotilla.
 */
internal fun DrawScope.drawSkyLanternFestivalFxBehind(
    cx: Float,
    cy: Float,
    w: Float,
    h: Float,
    phase: Float
) {
    val flicker = 0.90f + 0.10f * sin(phase * 3f)
    drawCircle(
        brush = Brush.radialGradient(
            colors = listOf(
                Color(0xFFFDE047).copy(alpha = 0.24f * flicker),
                Color(0xFFA855F7).copy(alpha = 0.14f),
                Color.Transparent
            ),
            center = Offset(cx, cy),
            radius = w * 0.48f
        ),
        radius = w * 0.48f,
        center = Offset(cx, cy)
    )
    for (i in 0 until 5) {
        val p = ((phase / (2f * PI.toFloat())) + i * 0.20f) % 1f
        val lx = w * (0.12f + i * 0.19f) + sin(phase + i * 1.4f) * w * 0.032f
        val ly = h * (0.88f - p * 0.78f)
        val a = sin(p * PI).toFloat().coerceIn(0f, 1f)
        drawFloatingSkyLantern(
            center = Offset(lx, ly),
            sizeUnit = w * (0.042f + (i % 2) * 0.012f),
            alpha = a * 0.76f,
            flicker = flicker,
            softBokeh = true
        )
    }
}

/**
 * Aurelia Exclusive Live FX ("fx_sky_lanterns") — Foreground Rising Sky Lanterns & Drifting Wildflowers.
 */
internal fun DrawScope.drawSkyLanternFestivalFxFront(
    w: Float,
    h: Float,
    phase: Float
) {
    val flicker = 0.88f + 0.12f * cos(phase * 3f)
    val p1 = ((phase / (2f * PI.toFloat())) + 0.12f) % 1f
    val p2 = ((phase / (2f * PI.toFloat())) + 0.62f) % 1f
    drawFloatingSkyLantern(
        center = Offset(w * 0.12f + sin(phase * 1.1f) * w * 0.025f, h * (0.84f - p1 * 0.70f)),
        sizeUnit = w * 0.056f,
        alpha = sin(p1 * PI).toFloat().coerceIn(0f, 1f) * 0.92f,
        flicker = flicker,
        softBokeh = false,
        showSunCrest = true
    )
    drawFloatingSkyLantern(
        center = Offset(w * 0.88f + cos(phase * 1.2f) * w * 0.025f, h * (0.80f - p2 * 0.68f)),
        sizeUnit = w * 0.052f,
        alpha = sin(p2 * PI).toFloat().coerceIn(0f, 1f) * 0.88f,
        flicker = flicker,
        softBokeh = false,
        showSunCrest = true
    )
    for (i in 0 until 3) {
        val pp = ((phase / (2f * PI.toFloat())) + i * 0.33f) % 1f
        val px = w * (0.20f + i * 0.30f) + cos(phase * 1.5f + i) * w * 0.05f
        val py = h * (0.14f + pp * 0.68f)
        val pa = sin(pp * PI).toFloat().coerceIn(0f, 1f)
        drawMiniWildflower(
            center = Offset(px, py),
            radius = w * 0.026f,
            petalColor = SUN_LANTERN_FX_PETAL_COLS[i % SUN_LANTERN_FX_PETAL_COLS.size],
            centerColor = Color(0xFFFBBF24),
            alpha = pa * 0.88f
        )
    }
}

/**
 * Aurelia Exclusive Hat ("hat_floral_braid_crown"): Wildflower Garland — braided emerald-vine
 * halo studded with spring blossoms & a golden butterfly.
 */
internal fun DrawScope.drawWildflowerGarlandCrown(
    cx: Float,
    headTop: Float,
    bodyW: Float,
    w: Float,
    h: Float
) {
    val gw = bodyW * 0.84f
    val gy = headTop + h * 0.032f
    val vineStroke = (w * 0.016f).coerceAtLeast(1.3f)

    val vineArc = sunScratchPathA.apply {
        rewind()
        moveTo(cx - gw * 0.50f, gy + h * 0.014f)
        quadraticTo(cx, gy - h * 0.044f, cx + gw * 0.50f, gy + h * 0.014f)
    }
    drawPath(vineArc, Color(0xFF15803D), style = Stroke(width = vineStroke, cap = StrokeCap.Round))
    drawPath(vineArc, Color(0xFF4ADE80), style = Stroke(width = vineStroke * 0.48f, cap = StrokeCap.Round))

    for (i in 0..4) {
        val t = (i - 2) / 2f
        val fx = cx + t * gw * 0.42f
        val fy = gy - h * (0.022f - t * t * 0.024f)
        drawMiniWildflower(
            center = Offset(fx, fy),
            radius = w * (if (i == 2) 0.028f else 0.022f),
            petalColor = SUN_FLOWER_PALETTE[i],
            centerColor = if (i % 2 == 0) Color(0xFFFBBF24) else Color(0xFFFFFBEB)
        )
    }
    // Delicate golden butterfly resting on the right side of her garland
    val bf = Offset(cx + gw * 0.34f, gy - h * 0.040f)
    drawOval(Color(0xFFFDE047), Offset(bf.x - w * 0.020f, bf.y - h * 0.016f), Size(w * 0.022f, h * 0.020f))
    drawOval(Color(0xFFFBBF24), Offset(bf.x, bf.y - h * 0.014f), Size(w * 0.020f, h * 0.018f))
    drawCircle(Color(0xFF78350F), w * 0.005f, bf)
}

/**
 * Aurelia Exclusive Hat ("hat_pascal_pal"): Crownling Pal — tiny curious emerald chameleon
 * wearing a miniature gold royal crown perched atop her head.
 */
internal fun DrawScope.drawCrownlingChameleonHat(
    cx: Float,
    headTop: Float,
    bodyW: Float,
    w: Float,
    h: Float
) {
    val u = (w * 0.042f).coerceAtLeast(bodyW * 0.11f)
    val base = Offset(cx + bodyW * 0.06f, headTop - h * 0.012f)
    val deep = Color(0xFF065F46)
    val bodyCol = Color(0xFF10B981)
    val bellyCol = Color(0xFFA7F3D0)

    // Coiled tail
    drawArc(
        color = deep,
        startAngle = -30f,
        sweepAngle = 250f,
        useCenter = false,
        topLeft = Offset(base.x + u * 0.35f, base.y - u * 0.24f),
        size = Size(u * 0.80f, u * 0.80f),
        style = Stroke(width = (u * 0.24f).coerceAtLeast(1.1f), cap = StrokeCap.Round)
    )
    // Plump oval body & belly
    drawOval(bodyCol, Offset(base.x - u * 0.62f, base.y - u * 0.42f), Size(u * 1.24f, u * 0.78f))
    drawOval(bellyCol.copy(alpha = 0.82f), Offset(base.x - u * 0.42f, base.y - u * 0.10f), Size(u * 0.78f, u * 0.36f))
    // Cute head & turret eye
    val headCenter = Offset(base.x - u * 0.54f, base.y - u * 0.18f)
    drawCircle(bodyCol, u * 0.44f, headCenter)
    drawCircle(Color.White, u * 0.23f, Offset(headCenter.x - u * 0.10f, headCenter.y - u * 0.06f))
    drawCircle(deep, u * 0.12f, Offset(headCenter.x - u * 0.13f, headCenter.y - u * 0.06f))
    drawCircle(Color.White, u * 0.05f, Offset(headCenter.x - u * 0.16f, headCenter.y - u * 0.10f))

    // Miniature 3-point golden royal crown perched on top of the chameleon!
    val crY = headCenter.y - u * 0.40f
    val crownPath = sunScratchPathB.apply {
        rewind()
        moveTo(headCenter.x - u * 0.28f, crY)
        lineTo(headCenter.x - u * 0.32f, crY - u * 0.30f)
        lineTo(headCenter.x - u * 0.12f, crY - u * 0.12f)
        lineTo(headCenter.x, crY - u * 0.38f)
        lineTo(headCenter.x + u * 0.12f, crY - u * 0.12f)
        lineTo(headCenter.x + u * 0.32f, crY - u * 0.30f)
        lineTo(headCenter.x + u * 0.28f, crY)
        close()
    }
    drawPath(crownPath, Color(0xFFFBBF24))
    drawPath(crownPath, Color(0xFFB45309), style = Stroke((u * 0.07f).coerceAtLeast(0.75f)))
}

/**
 * Aurelia Exclusive Full-App Theme FX ("fx_sundrop_bloom") — Rotating Corona Sun Crest & sunlit golden halo.
 */
internal fun DrawScope.drawSundropBloomFxBehind(
    cx: Float,
    cy: Float,
    w: Float,
    h: Float,
    phase: Float
) {
    val pulse = 0.90f + 0.10f * sin(phase * 2.2f)
    drawCircle(
        brush = Brush.radialGradient(
            colors = listOf(
                Color(0xFFFDE047).copy(alpha = 0.28f * pulse),
                Color(0xFFC084FC).copy(alpha = 0.16f),
                Color.Transparent
            ),
            center = Offset(cx, cy),
            radius = w * 0.50f
        ),
        radius = w * 0.50f,
        center = Offset(cx, cy)
    )
    drawSunCrestMandala(
        center = Offset(cx, cy - h * 0.04f),
        radius = w * 0.38f * pulse,
        rotationDeg = (phase * 22f) % 360f,
        color = Color(0xFFFBBF24).copy(alpha = 0.56f),
        strokeWidth = (w * 0.013f).coerceAtLeast(1f)
    )
}

/**
 * Aurelia Exclusive Full-App Theme FX ("fx_sundrop_bloom") — Swirling Sundrop wildflowers & sun motes.
 */
internal fun DrawScope.drawSundropBloomFxFront(
    w: Float,
    h: Float,
    phase: Float
) {
    for (i in 0 until 6) {
        val norm = ((phase / (2f * PI.toFloat())) + i * 0.17f) % 1f
        val px = w * (0.12f + i * 0.15f) + sin(phase * 1.4f + i * 1.3f) * w * 0.045f
        val py = h * (0.14f + norm * 0.72f)
        val alpha = sin(norm * PI).toFloat().coerceIn(0f, 1f)
        if (i % 2 == 0) {
            drawMiniWildflower(
                center = Offset(px, py),
                radius = w * 0.025f,
                petalColor = SUN_SUNDROP_FX_PETAL_COLS[i % SUN_SUNDROP_FX_PETAL_COLS.size],
                centerColor = Color(0xFFF59E0B),
                alpha = alpha * 0.90f
            )
        } else {
            drawStarSpark(
                center = Offset(px, py),
                r = w * 0.026f * alpha,
                color = Color(0xFFFDE047).copy(alpha = alpha * 0.92f)
            )
        }
    }
}
