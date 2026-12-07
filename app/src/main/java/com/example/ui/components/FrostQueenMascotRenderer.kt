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
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

/**
 * FREYA ("mascot_frost_queen"): Limited-Time Frost Sovereign
 *
 * Bespoke high-craft animated Canvas mascot engine featuring:
 * - Ethereal levitation & dual-harmonic translucent iridescent ice cape drapery
 * - Sculpted platinum-silver side-swept woven braid with traveling-wave physics & nested ice jewels
 * - Faceted crystalline royal gown with diamond lattice bodice & sheer frosted sleeves
 * - Expressive stylized portrait with luminous layered glacier eyes, winged lashes & natural blinks
 * - Active ice-magic conjuring palm cradling a live rotating 6-point fractal snowflake & swirling frost ribbon
 * - Reactive moods (IDLE, CHEER, VICTORY, FEVER, FOCUSED, OOPS) & dramatic spell-bloom on tap tricks
 */
private val frostScratchPathA = Path()
private val frostScratchPathB = Path()
private val frostScratchPathC = Path()

internal fun DrawScope.drawFrostQueenMascot(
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
    h: Float
) {
    val isHappy = mood == PipMood.CHEER || mood == PipMood.VICTORY || mood == PipMood.FEVER
    val isFever = mood == PipMood.FEVER
    val magicIntensity = (
        0.35f +
            extraPose * 0.65f +
            (if (isHappy) 0.25f else 0f) +
            (if (isFever) 0.25f else 0f)
        ).coerceIn(0f, 1.35f)

    // Signature glacier palette that harmonizes with Studio Coat swaps
    val gownPrimary = coat.body
    val gownDeep = coat.shade
    val frostLight = Color(0xFFE0F7FF)
    val iceDiamond = Color(0xFFF0FDFF)
    val auroraMint = Color(0xFF5EEAD4)
    val auroraViolet = Color(0xFFA78BFA)
    val hairBase = Color(0xFFF1F5FB)
    val hairHighlight = Color(0xFFFFFFFF)
    val hairShade = Color(0xFFCBD9EC)
    val skinLight = Color(0xFFFFF4EE)
    val skinShade = Color(0xFFF6D9CC)
    val inkDeep = Color(0xFF16243B)
    val contourW = (w * 0.011f).coerceAtLeast(0.95f)

    // Silky multi-harmonic ethereal levitation & gentle breeze sway
    val hoverSpeed = if (isHappy || isTrickExcited) 1.35f else 1.0f
    val floatX = cos(fxPhase * 0.5f * hoverSpeed) * w * 0.018f
    val floatY = -sin(fxPhase * hoverSpeed) * h * 0.026f - h * 0.018f
    val poiseTilt = sin(fxPhase * hoverSpeed) * 2.4f

    val cx = w * 0.5f + floatX + shiftX * w
    val dy = floatY - jumpVal * h * 0.092f
    val squashX = (1f + (breath - 0.5f) * 0.016f - jumpVal * 0.025f) * scaleX
    val squashY = (1f - (breath - 0.5f) * 0.016f + jumpVal * 0.032f) * scaleY

    // =========================================================================
    // 0. GROUND FROST-MANDALA GLOW & LUMINOUS AURORA AURA
    // =========================================================================
    val shScale = (1f - jumpVal * 0.22f - (-floatY / h).coerceAtLeast(0f) * 0.9f).coerceIn(0.48f, 1f)
    val groundY = h * 0.905f
    drawOval(
        brush = Brush.radialGradient(
            colors = listOf(
                gownPrimary.copy(alpha = 0.34f + extraPose * 0.22f),
                auroraViolet.copy(alpha = 0.14f),
                Color.Transparent
            ),
            center = Offset(cx, groundY),
            radius = w * 0.36f * shScale
        ),
        topLeft = Offset(cx - w * 0.34f * shScale, groundY - h * 0.045f * shScale),
        size = Size(w * 0.68f * shScale, h * 0.090f * shScale)
    )
    drawOval(
        color = frostLight.copy(alpha = 0.35f + extraPose * 0.30f),
        topLeft = Offset(cx - w * 0.24f * shScale, groundY - h * 0.024f * shScale),
        size = Size(w * 0.48f * shScale, h * 0.048f * shScale),
        style = Stroke(width = (w * 0.008f).coerceAtLeast(0.8f))
    )

    // Back aurora mist halo + blooming sacred-geometry snowflake mandala
    val auraCenter = Offset(cx, h * 0.48f + dy)
    val auraR = w * (0.44f + extraPose * 0.08f + sin(fxPhase) * 0.015f)
    drawCircle(
        brush = Brush.radialGradient(
            colors = listOf(
                gownPrimary.copy(alpha = 0.20f + extraPose * 0.22f),
                auroraMint.copy(alpha = 0.10f + extraPose * 0.10f),
                auroraViolet.copy(alpha = 0.06f + extraPose * 0.08f),
                Color.Transparent
            ),
            center = auraCenter,
            radius = auraR
        ),
        radius = auraR,
        center = auraCenter
    )
    if (extraPose > 0.06f || isHappy) {
        val mandalaAlpha = (0.20f + extraPose * 0.42f + if (isFever) 0.18f else 0f).coerceIn(0f, 0.72f)
        val mandalaR = w * (0.34f + extraPose * 0.08f)
        drawFractalSnowflake(
            center = auraCenter,
            radius = mandalaR,
            rotationDeg = (fxPhase * 28f) % 360f,
            color = frostLight.copy(alpha = mandalaAlpha),
            strokeWidth = (w * 0.010f).coerceAtLeast(0.9f),
            detailed = true
        )
    }

    rotate(degrees = tiltDeg + poiseTilt, pivot = Offset(cx, h * 0.54f + dy)) {
        val headR = w * 0.205f * ((squashX + squashY) * 0.5f)
        val headCenterY = h * 0.315f + dy
        val headTop = headCenterY - headR
        val neckY = headCenterY + headR * 0.92f
        val shoulderY = neckY + h * 0.036f
        val waistY = shoulderY + h * 0.135f * squashY
        val hemY = h * 0.855f + dy * 0.65f

        // =========================================================================
        // 1. FLOWING DUAL-LAYER TRANSLUCENT IRIDESCENT ICE CAPE (Harmonic Billow)
        // =========================================================================
        val capeWaveA = sin(fxPhase * 1.4f) * w * (0.040f + extraPose * 0.045f)
        val capeWaveB = cos(fxPhase * 1.8f + 0.9f) * w * (0.032f + extraPose * 0.038f)
        val capeSpread = w * (0.37f + extraPose * 0.075f + (if (isHappy) 0.03f else 0f))

        // Outer translucent aurora cape veil
        val outerCape = frostScratchPathA.apply {
            rewind()
            moveTo(cx - w * 0.12f, shoulderY)
            cubicTo(
                cx - capeSpread * 0.92f, shoulderY + h * 0.14f,
                cx - capeSpread * 1.08f + capeWaveA, hemY - h * 0.14f,
                cx - capeSpread * 0.92f + capeWaveB, hemY + h * 0.012f
            )
            quadraticTo(
                cx - w * 0.14f + capeWaveA * 0.5f, hemY + h * 0.055f,
                cx, hemY + h * 0.015f
            )
            quadraticTo(
                cx + w * 0.14f - capeWaveB * 0.5f, hemY + h * 0.055f,
                cx + capeSpread * 0.92f - capeWaveA, hemY + h * 0.012f
            )
            cubicTo(
                cx + capeSpread * 1.08f - capeWaveB, hemY - h * 0.14f,
                cx + capeSpread * 0.92f, shoulderY + h * 0.14f,
                cx + w * 0.12f, shoulderY
            )
            close()
        }
        drawPath(
            path = outerCape,
            brush = Brush.verticalGradient(
                colors = listOf(
                    frostLight.copy(alpha = 0.68f),
                    gownPrimary.copy(alpha = 0.38f),
                    auroraViolet.copy(alpha = 0.26f),
                    iceDiamond.copy(alpha = 0.18f)
                ),
                startY = shoulderY,
                endY = hemY + h * 0.05f
            )
        )
        drawPath(
            path = outerCape,
            color = frostLight.copy(alpha = 0.72f),
            style = Stroke(width = (w * 0.011f).coerceAtLeast(0.95f), join = StrokeJoin.Round)
        )

        // Shimmering snowflake embroidery dots dancing along the translucent cape hem
        for (i in -2..2) {
            val t = i / 2.2f
            val ex = cx + t * capeSpread * 0.78f + (if (i < 0) capeWaveB * 0.5f else -capeWaveA * 0.5f)
            val ey = hemY - h * (0.045f + (2 - kotlin.math.abs(i)) * 0.016f)
            val tw = 0.55f + 0.45f * sin(fxPhase * 2.2f + i * 1.1f)
            drawStarSpark(Offset(ex, ey), w * 0.022f * tw, Color.White.copy(alpha = 0.85f * tw))
        }

        // =========================================================================
        // 2. SCULPTED BACK HAIR & ICONIC PLATINUM SIDE-SWEPT WOVEN BRAID
        // =========================================================================
        // Soft voluminous platinum back-crown silhouette
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(hairHighlight, hairBase, hairShade),
                center = Offset(cx - headR * 0.15f, headCenterY - headR * 0.25f),
                radius = headR * 1.38f
            ),
            radius = headR * 1.16f,
            center = Offset(cx, headCenterY - headR * 0.04f)
        )
        drawCircle(
            color = hairShade,
            radius = headR * 1.16f,
            center = Offset(cx, headCenterY - headR * 0.04f),
            style = Stroke(width = contourW)
        )

        // =========================================================================
        // 3. FACETED CRYSTALLINE ROYAL GOWN & SHEER FROSTED SLEEVES
        // =========================================================================
        val skirtW = w * 0.265f * squashX
        val gownPath = frostScratchPathA.apply {
            rewind()
            // Sculpted royal bodice -> cinched waist -> flowing faceted crystal skirt
            moveTo(cx - w * 0.115f * squashX, shoulderY + h * 0.015f)
            lineTo(cx + w * 0.115f * squashX, shoulderY + h * 0.015f)
            quadraticTo(cx + w * 0.088f * squashX, waistY, cx + w * 0.082f * squashX, waistY)
            cubicTo(
                cx + skirtW * 0.65f, waistY + (hemY - waistY) * 0.42f,
                cx + skirtW * 0.96f, hemY - h * 0.06f,
                cx + skirtW, hemY
            )
            quadraticTo(cx, hemY + h * 0.042f, cx - skirtW, hemY)
            cubicTo(
                cx - skirtW * 0.96f, hemY - h * 0.06f,
                cx - skirtW * 0.65f, waistY + (hemY - waistY) * 0.42f,
                cx - w * 0.082f * squashX, waistY
            )
            quadraticTo(cx - w * 0.088f * squashX, waistY, cx - w * 0.115f * squashX, shoulderY + h * 0.015f)
            close()
        }
        drawPath(
            path = gownPath,
            brush = Brush.verticalGradient(
                colors = listOf(
                    frostLight,
                    gownPrimary,
                    gownDeep
                ),
                startY = shoulderY,
                endY = hemY + h * 0.03f
            )
        )

        // Faceted crystalline highlight pleats down the skirt (gives real diamond-ice sheen!)
        val pleatHighlight = frostScratchPathB.apply {
            rewind()
            moveTo(cx, waistY)
            lineTo(cx + skirtW * 0.30f, hemY + h * 0.015f)
            lineTo(cx - skirtW * 0.12f, hemY + h * 0.020f)
            close()
        }
        drawPath(
            path = pleatHighlight,
            brush = Brush.verticalGradient(
                colors = listOf(
                    Color.White.copy(alpha = 0.45f),
                    auroraMint.copy(alpha = 0.18f),
                    Color.White.copy(alpha = 0.06f)
                ),
                startY = waistY,
                endY = hemY
            )
        )
        // Secondary left crystal facet
        val leftFacet = frostScratchPathB.apply {
            rewind()
            moveTo(cx - w * 0.045f, waistY + h * 0.01f)
            lineTo(cx - skirtW * 0.36f, hemY + h * 0.008f)
            lineTo(cx - skirtW * 0.68f, hemY - h * 0.004f)
            close()
        }
        drawPath(path = leftFacet, color = Color.White.copy(alpha = 0.22f))

        // Crisp crystalline gown contour
        drawPath(
            path = gownPath,
            color = gownDeep.copy(alpha = 0.72f),
            style = Stroke(width = contourW, join = StrokeJoin.Round)
        )

        // Sweetheart crystalline neckline filigree & chest snowflake jewel
        val neckline = frostScratchPathB.apply {
            rewind()
            moveTo(cx - w * 0.105f * squashX, shoulderY + h * 0.032f)
            quadraticTo(cx - w * 0.052f * squashX, shoulderY + h * 0.002f, cx, shoulderY + h * 0.044f)
            quadraticTo(cx + w * 0.052f * squashX, shoulderY + h * 0.002f, cx + w * 0.105f * squashX, shoulderY + h * 0.032f)
        }
        drawPath(
            path = neckline,
            color = iceDiamond,
            style = Stroke(width = (w * 0.018f).coerceAtLeast(1.3f), cap = StrokeCap.Round, join = StrokeJoin.Round)
        )
        // Central diamond ice brooch at bodice center
        val broochCenter = Offset(cx, shoulderY + h * 0.056f)
        val br = w * 0.025f
        val diamond = frostScratchPathC.apply {
            rewind()
            moveTo(broochCenter.x, broochCenter.y - br * 1.25f)
            lineTo(broochCenter.x + br * 0.85f, broochCenter.y)
            lineTo(broochCenter.x, broochCenter.y + br * 1.25f)
            lineTo(broochCenter.x - br * 0.85f, broochCenter.y)
            close()
        }
        drawPath(diamond, iceDiamond)
        drawPath(diamond, gownPrimary, style = Stroke(width = (w * 0.008f).coerceAtLeast(0.75f)))

        // Shimmering frosted waist sash
        drawLine(
            color = frostLight.copy(alpha = 0.88f),
            start = Offset(cx - w * 0.082f * squashX, waistY),
            end = Offset(cx + w * 0.082f * squashX, waistY),
            strokeWidth = (w * 0.018f).coerceAtLeast(1.2f),
            cap = StrokeCap.Round
        )

        // Delicate frosted neck & upper sheer ice-mesh collar
        drawLine(
            color = skinShade,
            start = Offset(cx, neckY - h * 0.008f),
            end = Offset(cx, shoulderY + h * 0.022f),
            strokeWidth = w * 0.064f,
            cap = StrokeCap.Round
        )
        drawLine(
            color = skinLight,
            start = Offset(cx, neckY - h * 0.008f),
            end = Offset(cx, shoulderY + h * 0.020f),
            strokeWidth = w * 0.054f,
            cap = StrokeCap.Round
        )

        // =========================================================================
        // 4. GRACEFUL ARMS + ACTIVE ICE-MAGIC CONJURING HAND & FLOATING SNOWFLAKE!
        // =========================================================================
        val castLift = if (isHappy || isTrickExcited) 1f else extraPose
        // Left arm (her right): poised gently outward, sweeps high when casting/cheering!
        val leftShoulder = Offset(cx - w * 0.110f * squashX, shoulderY + h * 0.024f)
        val leftAngle = 24f + sin(fxPhase) * 5f + castLift * 88f
        val leftHandPos = run {
            val rad = Math.toRadians((90.0 + leftAngle))
            val len = w * 0.165f
            Offset(leftShoulder.x + (cos(rad) * len).toFloat(), leftShoulder.y + (sin(rad) * len).toFloat())
        }
        // Sheer crystalline sleeve + delicate hand
        drawLine(
            color = frostLight.copy(alpha = 0.88f),
            start = leftShoulder,
            end = Offset((leftShoulder.x + leftHandPos.x) * 0.5f, (leftShoulder.y + leftHandPos.y) * 0.5f),
            strokeWidth = w * 0.048f,
            cap = StrokeCap.Round
        )
        drawLine(
            color = skinLight,
            start = Offset((leftShoulder.x + leftHandPos.x) * 0.45f, (leftShoulder.y + leftHandPos.y) * 0.45f),
            end = leftHandPos,
            strokeWidth = w * 0.036f,
            cap = StrokeCap.Round
        )
        drawCircle(skinLight, w * 0.026f, leftHandPos)

        // Right arm (her left): ALWAYS gracefully raised conjuring shimmering crystal frost!
        val rightShoulder = Offset(cx + w * 0.110f * squashX, shoulderY + h * 0.024f)
        val rightAngle = -58f - sin(fxPhase * 1.15f) * 8f - castLift * 44f
        val rightHandPos = run {
            val rad = Math.toRadians((90.0 + rightAngle))
            val len = w * 0.180f
            Offset(rightShoulder.x + (cos(rad) * len).toFloat(), rightShoulder.y + (sin(rad) * len).toFloat())
        }
        drawLine(
            color = frostLight.copy(alpha = 0.88f),
            start = rightShoulder,
            end = Offset((rightShoulder.x + rightHandPos.x) * 0.5f, (rightShoulder.y + rightHandPos.y) * 0.5f),
            strokeWidth = w * 0.048f,
            cap = StrokeCap.Round
        )
        drawLine(
            color = skinLight,
            start = Offset((rightShoulder.x + rightHandPos.x) * 0.45f, (rightShoulder.y + rightHandPos.y) * 0.45f),
            end = rightHandPos,
            strokeWidth = w * 0.036f,
            cap = StrokeCap.Round
        )
        drawCircle(skinLight, w * 0.026f, rightHandPos)

        // LIVE CONJURED FLOATING 6-POINT FRACTAL SNOWFLAKE ORB ABOVE HER MAGIC PALM!
        val orbCenter = Offset(
            rightHandPos.x + w * 0.045f,
            rightHandPos.y - h * (0.072f + sin(fxPhase * 2f) * 0.012f)
        )
        val orbR = w * (0.075f + extraPose * 0.032f + if (isFever) 0.018f else 0f)
        // Soft ice-magic glow
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(
                    Color.White.copy(alpha = 0.85f),
                    gownPrimary.copy(alpha = 0.55f * magicIntensity.coerceAtMost(1f)),
                    auroraMint.copy(alpha = 0.22f),
                    Color.Transparent
                ),
                center = orbCenter,
                radius = orbR * 2.1f
            ),
            radius = orbR * 2.1f,
            center = orbCenter
        )
        // Spinning crystalline fractal snowflake right above her hand!
        drawFractalSnowflake(
            center = orbCenter,
            radius = orbR,
            rotationDeg = (fxPhase * 57.3f) % 360f,
            color = Color.White,
            strokeWidth = (w * 0.012f).coerceAtLeast(1.0f),
            detailed = true
        )
        drawCircle(frostLight, orbR * 0.24f, orbCenter)

        // Secondary twin frost-bloom above left hand during Cheer/Victory/Fever/Tricks!
        if (castLift > 0.25f) {
            val leftOrb = Offset(leftHandPos.x - w * 0.03f, leftHandPos.y - h * 0.065f)
            val lR = w * 0.065f * castLift
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(gownPrimary.copy(alpha = 0.65f * castLift), Color.Transparent),
                    center = leftOrb,
                    radius = lR * 2.2f
                ),
                radius = lR * 2.2f,
                center = leftOrb
            )
            drawFractalSnowflake(
                center = leftOrb,
                radius = lR,
                rotationDeg = -(fxPhase * 68f) % 360f,
                color = iceDiamond.copy(alpha = castLift),
                strokeWidth = (w * 0.011f).coerceAtLeast(0.9f),
                detailed = false
            )
        }

        // Swirling gossamer frost magic ribbon weaving gracefully from her magic palm
        val ribbonWave = sin(fxPhase * 1.5f) * w * 0.045f
        val frostRibbon = frostScratchPathC.apply {
            rewind()
            moveTo(rightHandPos.x, rightHandPos.y)
            cubicTo(
                orbCenter.x + w * 0.14f, orbCenter.y - h * 0.08f + ribbonWave,
                cx + w * 0.28f, headCenterY - h * 0.05f - ribbonWave,
                cx + w * 0.08f, headTop - h * 0.07f + ribbonWave * 0.4f
            )
        }
        drawPath(
            path = frostRibbon,
            brush = Brush.linearGradient(
                colors = listOf(
                    Color.White.copy(alpha = 0.85f),
                    gownPrimary.copy(alpha = 0.55f),
                    auroraMint.copy(alpha = 0.35f),
                    Color.Transparent
                ),
                start = rightHandPos,
                end = Offset(cx + w * 0.08f, headTop - h * 0.07f)
            ),
            style = Stroke(width = (w * (0.020f + extraPose * 0.014f)).coerceAtLeast(1.4f), cap = StrokeCap.Round)
        )

        // =========================================================================
        // 5. PLATINUM-SILVER WOVEN SIDE BRAID DRAPING OVER HER LEFT SHOULDER
        // =========================================================================
        val braidStartX = cx - headR * 0.72f
        val braidStartY = headCenterY + headR * 0.54f
        var prevBx = braidStartX
        var prevBy = braidStartY
        for (seg in 0 until 5) {
            val t = seg / 4f
            val sway = sin(fxPhase * 1.3f - seg * 0.55f) * w * (0.014f + t * 0.020f + extraPose * 0.015f)
            val bx = braidStartX - w * (0.015f * t) + sway
            val by = braidStartY + h * (0.056f * (seg + 1))
            val segR = w * (0.044f - t * 0.014f)
            // Soft outer braid shadow
            drawOval(
                color = hairShade,
                topLeft = Offset(bx - segR * 1.05f, by - segR * 0.82f),
                size = Size(segR * 2.1f, segR * 1.75f)
            )
            // Woven pearl-platinum plait lobe
            drawOval(
                brush = Brush.linearGradient(
                    colors = listOf(hairHighlight, hairBase, hairShade),
                    start = Offset(bx - segR, by - segR),
                    end = Offset(bx + segR, by + segR)
                ),
                topLeft = Offset(bx - segR * 0.94f, by - segR * 0.78f),
                size = Size(segR * 1.88f, segR * 1.56f)
            )
            // Tiny woven plait cross-crease
            drawLine(
                color = hairShade.copy(alpha = 0.85f),
                start = Offset(bx - segR * 0.45f, by - segR * 0.25f),
                end = Offset(bx + segR * 0.45f, by + segR * 0.25f),
                strokeWidth = (w * 0.007f).coerceAtLeast(0.7f),
                cap = StrokeCap.Round
            )
            // Micro snowflake hair jewels nestled on segments 1 & 3
            if (seg == 1 || seg == 3) {
                drawStarSpark(Offset(bx, by), w * 0.020f, gownPrimary)
                drawCircle(Color.White, w * 0.008f, Offset(bx, by))
            }
            prevBx = bx
            prevBy = by
        }
        // Tapered silky braid tail tip + icy crystal ribbon clasp
        val tailPath = frostScratchPathC.apply {
            rewind()
            moveTo(prevBx - w * 0.022f, prevBy + w * 0.012f)
            quadraticTo(prevBx + sin(fxPhase * 1.4f - 2.6f) * w * 0.025f, prevBy + h * 0.068f, prevBx - w * 0.004f, prevBy + h * 0.075f)
            quadraticTo(prevBx + w * 0.024f, prevBy + h * 0.032f, prevBx + w * 0.022f, prevBy + w * 0.012f)
            close()
        }
        drawPath(tailPath, hairBase)
        drawCircle(gownPrimary, w * 0.015f, Offset(prevBx, prevBy + w * 0.012f))
        drawCircle(Color.White, w * 0.007f, Offset(prevBx, prevBy + w * 0.012f))

        // =========================================================================
        // 6. ENCHANTING SNOW-QUEEN PORTRAIT (Porcelain Face, Luminous Glacier Eyes,
        //    Winged Lashes & Sculpted Platinum Bangs)
        // =========================================================================
        val facePath = frostScratchPathA.apply {
            rewind()
            val fLeft = cx - headR * 0.88f
            val fRight = cx + headR * 0.88f
            val fTop = headCenterY - headR * 0.86f
            val fBot = headCenterY + headR * 0.96f
            moveTo(cx, fTop)
            cubicTo(cx + headR * 0.62f, fTop, fRight, headCenterY - headR * 0.25f, fRight, headCenterY + headR * 0.22f)
            cubicTo(fRight, fBot - headR * 0.20f, cx + headR * 0.36f, fBot, cx, fBot)
            cubicTo(cx - headR * 0.36f, fBot, fLeft, fBot - headR * 0.20f, fLeft, headCenterY + headR * 0.22f)
            cubicTo(fLeft, headCenterY - headR * 0.25f, cx - headR * 0.62f, fTop, cx, fTop)
            close()
        }
        drawPath(
            path = facePath,
            brush = Brush.radialGradient(
                colors = listOf(skinLight, skinLight, skinShade),
                center = Offset(cx, headCenterY - headR * 0.08f),
                radius = headR * 1.15f
            )
        )
        drawPath(
            path = facePath,
            color = Color(0xFFD8B4A6).copy(alpha = 0.72f),
            style = Stroke(width = contourW * 0.85f)
        )

        // Delicate frosted rose blush cheeks
        val eyeY = headCenterY + headR * 0.14f
        val eyeX = headR * 0.39f
        val leftEye = Offset(cx - eyeX, eyeY)
        val rightEye = Offset(cx + eyeX, eyeY)
        val blushAlpha = if (isHappy) 0.44f else 0.26f
        drawOval(
            color = Color(0xFFFDA4AF).copy(alpha = blushAlpha),
            topLeft = Offset(leftEye.x - w * 0.068f, eyeY + headR * 0.22f),
            size = Size(w * 0.095f, h * 0.044f)
        )
        drawOval(
            color = Color(0xFFFDA4AF).copy(alpha = blushAlpha),
            topLeft = Offset(rightEye.x - w * 0.027f, eyeY + headR * 0.22f),
            size = Size(w * 0.095f, h * 0.044f)
        )

        // Delicate sculpted platinum-taupe eyebrows
        val browCol = Color(0xFF64748B)
        val browY = eyeY - headR * 0.38f
        val browStroke = (w * 0.011f).coerceAtLeast(0.95f)
        drawLine(browCol, Offset(leftEye.x - headR * 0.22f, browY + headR * 0.04f), Offset(leftEye.x + headR * 0.16f, browY - headR * 0.04f), browStroke, StrokeCap.Round)
        drawLine(browCol, Offset(rightEye.x - headR * 0.16f, browY - headR * 0.04f), Offset(rightEye.x + headR * 0.22f, browY + headR * 0.04f), browStroke, StrokeCap.Round)

        // LUMINOUS MULTI-LAYERED GLACIER EYES WITH WINGED LASHES!
        when {
            mood == PipMood.CHEER || mood == PipMood.VICTORY -> {
                drawHappyArcEye(leftEye, w * 0.052f, inkDeep)
                drawHappyArcEye(rightEye, w * 0.052f, inkDeep)
                // Delicate outer lash flicks
                drawLine(inkDeep, Offset(leftEye.x - w * 0.052f, eyeY + w * 0.008f), Offset(leftEye.x - w * 0.070f, eyeY - w * 0.010f), browStroke, StrokeCap.Round)
                drawLine(inkDeep, Offset(rightEye.x + w * 0.052f, eyeY + w * 0.008f), Offset(rightEye.x + w * 0.070f, eyeY - w * 0.010f), browStroke, StrokeCap.Round)
            }
            isBlinking -> {
                val blinkPathL = frostScratchPathB.apply {
                    rewind()
                    moveTo(leftEye.x - w * 0.052f, eyeY)
                    quadraticTo(leftEye.x, eyeY + w * 0.022f, leftEye.x + w * 0.048f, eyeY)
                }
                drawPath(blinkPathL, inkDeep, style = Stroke((w * 0.018f).coerceAtLeast(1.3f), cap = StrokeCap.Round))
                val blinkPathR = frostScratchPathB.apply {
                    rewind()
                    moveTo(rightEye.x - w * 0.048f, eyeY)
                    quadraticTo(rightEye.x, eyeY + w * 0.022f, rightEye.x + w * 0.052f, eyeY)
                }
                drawPath(blinkPathR, inkDeep, style = Stroke((w * 0.018f).coerceAtLeast(1.3f), cap = StrokeCap.Round))
            }
            mood == PipMood.OOPS -> {
                val r = w * 0.042f
                drawCircle(Color.White, r, leftEye)
                drawCircle(Color.White, r, rightEye)
                drawCircle(Color(0xFF0284C7), r * 0.65f, leftEye)
                drawCircle(Color(0xFF0284C7), r * 0.65f, rightEye)
                drawCircle(inkDeep, r * 0.36f, leftEye)
                drawCircle(inkDeep, r * 0.36f, rightEye)
                drawCircle(Color.White, r * 0.24f, Offset(leftEye.x - r * 0.22f, leftEye.y - r * 0.22f))
                drawCircle(Color.White, r * 0.24f, Offset(rightEye.x - r * 0.22f, rightEye.y - r * 0.22f))
                drawCircle(inkDeep, r, leftEye, style = Stroke(browStroke))
                drawCircle(inkDeep, r, rightEye, style = Stroke(browStroke))
            }
            else -> {
                fun drawGlacierEye(center: Offset, isLeft: Boolean) {
                    val dir = if (isLeft) -1f else 1f
                    val eyeR = w * 0.048f
                    // Soft sclera
                    drawOval(
                        color = Color.White,
                        topLeft = Offset(center.x - eyeR * 1.08f, center.y - eyeR * 1.12f),
                        size = Size(eyeR * 2.16f, eyeR * 2.12f)
                    )
                    // Luminous vertical glacier iris gradient (royal sapphire -> crystalline aqua -> diamond cyan)
                    drawCircle(
                        brush = Brush.verticalGradient(
                            colors = listOf(Color(0xFF0369A1), Color(0xFF0EA5E9), Color(0xFF67E8F9)),
                            startY = center.y - eyeR * 0.90f,
                            endY = center.y + eyeR * 0.90f
                        ),
                        radius = eyeR * 0.88f,
                        center = center
                    )
                    if (isFever) {
                        // Incandescent diamond-star eyes in Fever mode!
                        drawStarSpark(center, eyeR * 0.78f, Color.White)
                    } else {
                        // Deep royal pupil
                        drawCircle(inkDeep, eyeR * 0.44f, center)
                        // Lower luminescent ice crescent glow
                        drawArc(
                            color = frostLight.copy(alpha = 0.88f),
                            startAngle = 25f,
                            sweepAngle = 130f,
                            useCenter = false,
                            topLeft = Offset(center.x - eyeR * 0.62f, center.y - eyeR * 0.62f),
                            size = Size(eyeR * 1.24f, eyeR * 1.24f),
                            style = Stroke((eyeR * 0.20f).coerceAtLeast(1.0f), cap = StrokeCap.Round)
                        )
                        // Crisp starry twin specular catchlights
                        drawCircle(Color.White, eyeR * 0.30f, Offset(center.x - eyeR * 0.28f, center.y - eyeR * 0.30f))
                        drawCircle(Color.White.copy(alpha = 0.85f), eyeR * 0.14f, Offset(center.x + eyeR * 0.24f, center.y + eyeR * 0.22f))
                    }
                    // Sculpted upper winged eyelash arch
                    val lashPath = frostScratchPathB.apply {
                        rewind()
                        moveTo(center.x - eyeR * 1.05f, center.y - eyeR * 0.22f)
                        quadraticTo(center.x, center.y - eyeR * 1.38f, center.x + eyeR * 1.05f, center.y - eyeR * 0.22f)
                    }
                    drawPath(
                        lashPath,
                        inkDeep,
                        style = Stroke(width = (w * 0.020f).coerceAtLeast(1.5f), cap = StrokeCap.Round)
                    )
                    // Delicate outward winged eyelash flick
                    drawLine(
                        inkDeep,
                        Offset(center.x + dir * eyeR * 0.96f, center.y - eyeR * 0.28f),
                        Offset(center.x + dir * eyeR * 1.38f, center.y - eyeR * 0.68f),
                        (w * 0.014f).coerceAtLeast(1.1f),
                        StrokeCap.Round
                    )
                }
                drawGlacierEye(leftEye, isLeft = true)
                drawGlacierEye(rightEye, isLeft = false)
            }
        }

        // Expressive Princess Mouth
        val mouthY = eyeY + headR * 0.44f
        when {
            isHappy -> {
                val smileW = w * 0.095f
                val smileH = h * 0.045f
                val smile = frostScratchPathB.apply {
                    rewind()
                    moveTo(cx - smileW * 0.5f, mouthY - smileH * 0.10f)
                    quadraticTo(cx, mouthY + smileH * 0.92f, cx + smileW * 0.5f, mouthY - smileH * 0.10f)
                    close()
                }
                drawPath(smile, Color(0xFFE11D48).copy(alpha = 0.88f))
                drawPath(smile, Color(0xFF9F1239), style = Stroke((w * 0.010f).coerceAtLeast(0.85f), join = StrokeJoin.Round))
            }
            mood == PipMood.OOPS -> {
                drawCircle(Color(0xFFE11D48).copy(alpha = 0.85f), w * 0.018f, Offset(cx, mouthY + h * 0.008f))
            }
            else -> {
                val sereneSmile = frostScratchPathB.apply {
                    rewind()
                    moveTo(cx - w * 0.044f, mouthY)
                    quadraticTo(cx, mouthY + h * 0.022f, cx + w * 0.044f, mouthY)
                }
                drawPath(
                    sereneSmile,
                    Color(0xFFBE4B62),
                    style = Stroke(width = (w * 0.015f).coerceAtLeast(1.1f), cap = StrokeCap.Round)
                )
            }
        }

        // SCULPTED SWEPT PLATINUM-SILVER FRONT HAIR & ROYAL SIDE BANGS!
        val bangsPath = frostScratchPathA.apply {
            rewind()
            moveTo(cx - headR * 1.06f, headCenterY + headR * 0.14f)
            // Sweeping up over left temple to sculpted crown crest
            cubicTo(
                cx - headR * 1.08f, headCenterY - headR * 0.88f,
                cx - headR * 0.36f, headTop - headR * 0.30f,
                cx + headR * 0.16f, headTop - headR * 0.18f
            )
            // Dramatic high swept princess swoop across right crown
            cubicTo(
                cx + headR * 0.82f, headTop - headR * 0.14f,
                cx + headR * 1.12f, headCenterY - headR * 0.58f,
                cx + headR * 1.04f, headCenterY + headR * 0.16f
            )
            // Framing right cheek inward sweep
            quadraticTo(
                cx + headR * 0.82f, headCenterY - headR * 0.42f,
                cx + headR * 0.32f, headCenterY - headR * 0.48f
            )
            // Delicate parted princess bang curve
            quadraticTo(
                cx - headR * 0.06f, headCenterY - headR * 0.24f,
                cx - headR * 0.48f, headCenterY - headR * 0.46f
            )
            quadraticTo(
                cx - headR * 0.86f, headCenterY - headR * 0.34f,
                cx - headR * 1.06f, headCenterY + headR * 0.14f
            )
            close()
        }
        drawPath(
            path = bangsPath,
            brush = Brush.verticalGradient(
                colors = listOf(hairHighlight, hairBase, hairShade),
                startY = headTop - headR * 0.25f,
                endY = headCenterY + headR * 0.16f
            )
        )
        // Pearlescent hair crown specular ribbon sheen
        val hairSheen = frostScratchPathB.apply {
            rewind()
            moveTo(cx - headR * 0.46f, headTop + headR * 0.10f)
            quadraticTo(cx + headR * 0.08f, headTop - headR * 0.08f, cx + headR * 0.56f, headTop + headR * 0.16f)
        }
        drawPath(
            hairSheen,
            Color.White.copy(alpha = 0.85f),
            style = Stroke(width = (w * 0.022f).coerceAtLeast(1.4f), cap = StrokeCap.Round)
        )
        drawPath(
            path = bangsPath,
            color = Color(0xFF94A3B8).copy(alpha = 0.72f),
            style = Stroke(width = contourW * 0.90f, join = StrokeJoin.Round)
        )

        // =========================================================================
        // 7. EQUIPPABLE HATS (including Freya's Exclusive "Glacier Diadem"!)
        // =========================================================================
        if (effectiveHat == "hat_none") {
            // Subtle innate diamond snowflake hair-crest sparkle
            drawFractalSnowflake(
                center = Offset(cx - headR * 0.38f, headTop + headR * 0.08f),
                radius = w * 0.032f,
                rotationDeg = (fxPhase * 20f) % 360f,
                color = frostLight,
                strokeWidth = (w * 0.009f).coerceAtLeast(0.8f),
                detailed = false
            )
        } else {
            drawMascotHat(effectiveHat, "mascot_frost_queen", cx, headTop - headR * 0.12f, headR * 2.0f, eyeY, w, h)
        }
    }

    // =========================================================================
    // 8. FOREGROUND RISING DIAMOND FROST MOTES & DRIFTING MICRO SNOWFLAKES
    // =========================================================================
    val twoPi = (2.0 * PI).toFloat()
    for (i in 0 until 4) {
        val norm = ((fxPhase / twoPi) + i * 0.25f) % 1f
        val mx = w * (0.14f + i * 0.24f) + sin(fxPhase + i * 1.7f) * w * 0.035f
        val my = h * (0.86f - norm * 0.72f)
        val fade = sin(norm * PI).toFloat().coerceIn(0f, 1f)
        if (i % 2 == 0) {
            drawFractalSnowflake(
                center = Offset(mx, my),
                radius = w * (0.026f + extraPose * 0.010f),
                rotationDeg = (fxPhase * 42f + i * 55f) % 360f,
                color = Color.White.copy(alpha = 0.85f * fade),
                strokeWidth = (w * 0.008f).coerceAtLeast(0.75f),
                detailed = false
            )
        } else {
            drawStarSpark(
                center = Offset(mx, my),
                r = w * 0.028f * fade,
                color = if (i == 1) frostLight.copy(alpha = 0.90f * fade) else auroraMint.copy(alpha = 0.85f * fade)
            )
        }
    }
}

/**
 * Draws a crisp, symmetrical 6-point crystalline fractal snowflake at [center].
 * Reused across Freya's live conjuring hand, her Borealis Snowfall FX, tap trick bursts,
 * Glacier Diadem tiara, and Aurora unlock reveal.
 */
internal fun DrawScope.drawFractalSnowflake(
    center: Offset,
    radius: Float,
    rotationDeg: Float,
    color: Color,
    strokeWidth: Float,
    detailed: Boolean = true
) {
    if (radius <= 0.5f) return
    val baseRad = Math.toRadians(rotationDeg.toDouble())
    for (i in 0 until 6) {
        val a = baseRad + i * (PI / 3.0)
        val cosA = cos(a).toFloat()
        val sinA = sin(a).toFloat()
        val tip = Offset(center.x + cosA * radius, center.y + sinA * radius)
        drawLine(color = color, start = center, end = tip, strokeWidth = strokeWidth, cap = StrokeCap.Round)

        if (detailed) {
            val midDist = radius * 0.58f
            val branchLen = radius * 0.34f
            val mid = Offset(center.x + cosA * midDist, center.y + sinA * midDist)
            val b1a = a + PI / 4.2
            val b2a = a - PI / 4.2
            drawLine(
                color = color,
                start = mid,
                end = Offset(mid.x + (cos(b1a) * branchLen).toFloat(), mid.y + (sin(b1a) * branchLen).toFloat()),
                strokeWidth = strokeWidth * 0.78f,
                cap = StrokeCap.Round
            )
            drawLine(
                color = color,
                start = mid,
                end = Offset(mid.x + (cos(b2a) * branchLen).toFloat(), mid.y + (sin(b2a) * branchLen).toFloat()),
                strokeWidth = strokeWidth * 0.78f,
                cap = StrokeCap.Round
            )
        }
    }
}

/**
 * Freya Exclusive Hat ("hat_frost_tiara"): Glacier Diadem — sculpted 5-spire platinum-and-diamond
 * ice tiara with glowing central sapphire crystal & hovering rotating diamond prism!
 */
internal fun DrawScope.drawFrostQueenTiara(
    cx: Float,
    headTop: Float,
    bodyW: Float,
    w: Float,
    h: Float
) {
    val tw = bodyW * 0.74f
    val th = h * 0.17f
    val baseY = headTop + h * 0.032f
    val strokeW = (w * 0.011f).coerceAtLeast(0.9f)

    // Delicate outer icy halo behind central spire
    drawCircle(
        brush = Brush.radialGradient(
            colors = listOf(Color(0xFF67E8F9).copy(alpha = 0.55f), Color.Transparent),
            center = Offset(cx, baseY - th * 0.70f),
            radius = tw * 0.42f
        ),
        radius = tw * 0.42f,
        center = Offset(cx, baseY - th * 0.70f)
    )

    // 5-Spire Sculpted Crystalline Ice Tiara Silhouette
    val tiaraPath = frostScratchPathA.apply {
        rewind()
        moveTo(cx - tw * 0.48f, baseY)
        lineTo(cx - tw * 0.52f, baseY - th * 0.52f)
        lineTo(cx - tw * 0.31f, baseY - th * 0.24f)
        lineTo(cx - tw * 0.22f, baseY - th * 0.80f)
        lineTo(cx - tw * 0.09f, baseY - th * 0.42f)
        lineTo(cx, baseY - th * 1.18f)
        lineTo(cx + tw * 0.09f, baseY - th * 0.42f)
        lineTo(cx + tw * 0.22f, baseY - th * 0.80f)
        lineTo(cx + tw * 0.31f, baseY - th * 0.24f)
        lineTo(cx + tw * 0.52f, baseY - th * 0.52f)
        lineTo(cx + tw * 0.48f, baseY)
        quadraticTo(cx, baseY + h * 0.018f, cx - tw * 0.48f, baseY)
        close()
    }
    drawPath(
        path = tiaraPath,
        brush = Brush.verticalGradient(
            colors = listOf(Color.White, Color(0xFFBAE6FD), Color(0xFF38BDF8)),
            startY = baseY - th * 1.18f,
            endY = baseY + h * 0.02f
        )
    )
    drawPath(
        path = tiaraPath,
        color = Color(0xFF0284C7).copy(alpha = 0.82f),
        style = Stroke(width = strokeW, join = StrokeJoin.Round)
    )

    // Central faceted glacier-sapphire diamond gem
    val gemY = baseY - th * 0.42f
    val gr = w * 0.024f
    val gem = frostScratchPathB.apply {
        rewind()
        moveTo(cx, gemY - gr * 1.25f)
        lineTo(cx + gr * 0.82f, gemY)
        lineTo(cx, gemY + gr * 1.25f)
        lineTo(cx - gr * 0.82f, gemY)
        close()
    }
    drawPath(gem, Color(0xFF0EA5E9))
    drawCircle(Color.White, gr * 0.34f, Offset(cx - gr * 0.16f, gemY - gr * 0.22f))

    // Twin side diamond dots + hovering crown apex crystal star
    drawCircle(Color(0xFFE0F2FE), w * 0.013f, Offset(cx - tw * 0.22f, baseY - th * 0.48f))
    drawCircle(Color(0xFFE0F2FE), w * 0.013f, Offset(cx + tw * 0.22f, baseY - th * 0.48f))
    drawStarSpark(Offset(cx, baseY - th * 1.22f), w * 0.036f, Color.White)
}

/**
 * Freya Exclusive Live FX ("fx_frost_blizzard") — Back Aurora Borealis Ribbon Veil.
 */
internal fun DrawScope.drawFrostBlizzardFxBehind(
    cx: Float,
    cy: Float,
    w: Float,
    h: Float,
    phase: Float
) {
    val sway = sin(phase) * w * 0.06f
    val ribbon = frostScratchPathC.apply {
        rewind()
        moveTo(cx - w * 0.44f, cy + h * 0.18f)
        cubicTo(
            cx - w * 0.26f + sway, cy - h * 0.32f,
            cx + w * 0.22f - sway, cy - h * 0.36f,
            cx + w * 0.46f, cy - h * 0.04f
        )
    }
    drawPath(
        path = ribbon,
        brush = Brush.horizontalGradient(
            colors = listOf(
                Color.Transparent,
                Color(0xFF5EEAD4).copy(alpha = 0.42f),
                Color(0xFF38BDF8).copy(alpha = 0.52f),
                Color(0xFFA78BFA).copy(alpha = 0.42f),
                Color.Transparent
            ),
            startX = cx - w * 0.46f,
            endX = cx + w * 0.46f
        ),
        style = Stroke(width = w * 0.095f, cap = StrokeCap.Round)
    )
    drawCircle(
        brush = Brush.radialGradient(
            colors = listOf(Color(0xFF38BDF8).copy(alpha = 0.22f), Color.Transparent),
            center = Offset(cx, cy),
            radius = w * 0.46f
        ),
        radius = w * 0.46f,
        center = Offset(cx, cy)
    )
}

/**
 * Freya Exclusive Live FX ("fx_frost_blizzard") — Foreground Drifting 6-Point Fractal Snowfall.
 */
internal fun DrawScope.drawFrostBlizzardFxFront(
    w: Float,
    h: Float,
    phase: Float
) {
    val twoPi = (2.0 * PI).toFloat()
    val cols = listOf(Color.White, Color(0xFFBAE6FD), Color(0xFF67E8F9), Color(0xFFE0F2FE))
    for (i in 0 until 4) {
        val progress = ((phase / twoPi) + i * 0.25f) % 1f
        val x = w * (0.12f + i * 0.25f) + sin(phase * 1.4f + i * 1.5f) * w * 0.055f
        val y = h * (0.10f + progress * 0.80f)
        val alpha = (sin(progress * PI).toFloat() * 0.92f).coerceIn(0f, 0.95f)
        val r = w * (0.044f - (i % 2) * 0.010f)
        drawFractalSnowflake(
            center = Offset(x, y),
            radius = r,
            rotationDeg = (phase * 57.3f * (if (i % 2 == 0) 1f else -1f) + i * 40f) % 360f,
            color = cols[i % cols.size].copy(alpha = alpha),
            strokeWidth = (w * 0.010f).coerceAtLeast(0.85f),
            detailed = true
        )
    }
}
