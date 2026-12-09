package com.example.ui.components

import androidx.compose.ui.geometry.CornerRadius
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
 * Aero ("mascot_pebble") orbital star-pilot Canvas renderer:
 * - Panoramic curved glass visor with expressive glowing HUD eyes and swept aero temple fins
 * - Flowing translucent holographic energy scarf and swept delta jet-wings
 * - Paneled flight suit with V-chevron comet chest emblem, wrist holo-rings, and plasma jet boots
 */
private val aeroScratchPathA = Path()
private val aeroScratchPathB = Path()

internal fun DrawScope.drawAeroArcSuitHero(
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
    val visorDeep = Color(0xFF0A1124)
    val visorMid = Color(0xFF162447)
    val darkSeam = Color(0xFF0F172A)
    val armorLight = coat.belly
    val armorBright = Color(0xFFF8FAFC)
    val armorShade = Color(0xFF94A3B8)
    val neonGlow = coat.accent
    val neonHot = Color(0xFFE0F2FE)
    val seamW = (w * 0.013f).coerceAtLeast(1.05f)

    // Smooth hovering drift and subtle aerodynamic bank tilt
    val hoverSpeed = if (isHappy || isTrickExcited) 1.45f else 1.0f
    val idleHoverX = sin(fxPhase * hoverSpeed) * w * 0.024f
    val idleHoverY = sin(fxPhase * hoverSpeed * 2f) * h * 0.022f - h * 0.024f
    val bankTilt = cos(fxPhase * hoverSpeed) * 3.4f

    val cx = w * 0.5f + idleHoverX + shiftX * w
    val dy = idleHoverY - jumpVal * h * 0.095f
    val squashX = (1f + (breath - 0.5f) * 0.016f - jumpVal * 0.030f) * scaleX
    val squashY = (1f - (breath - 0.5f) * 0.016f + jumpVal * 0.038f) * scaleY

    // Ground plasma reflection shadow
    val shScale = (1f - jumpVal * 0.24f - (-idleHoverY / h).coerceAtLeast(0f) * 1.1f).coerceIn(0.45f, 1f)
    drawOval(
        brush = Brush.radialGradient(
            colors = listOf(
                neonGlow.copy(alpha = 0.26f + extraPose * 0.18f),
                darkSeam.copy(alpha = 0.14f),
                Color.Transparent
            ),
            center = Offset(cx, h * 0.91f),
            radius = w * 0.32f * shScale
        ),
        topLeft = Offset(cx - w * 0.30f * shScale, h * 0.87f),
        size = Size(w * 0.60f * shScale, h * 0.08f * shScale)
    )

    // Energy boost aura during tricks and cheers
    if (extraPose > 0.05f || isHappy) {
        val auraR = w * (0.43f + extraPose * 0.08f)
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(
                    neonGlow.copy(alpha = 0.18f + extraPose * 0.18f),
                    coat.body.copy(alpha = 0.08f + extraPose * 0.08f),
                    Color.Transparent
                ),
                center = Offset(cx, h * 0.50f + dy),
                radius = auraR
            ),
            radius = auraR,
            center = Offset(cx, h * 0.50f + dy)
        )
    }

    rotate(degrees = tiltDeg + bankTilt, pivot = Offset(cx, h * 0.54f + dy)) {
        val headW = w * 0.52f * squashX
        val headH = h * 0.38f * squashY
        val headTop = h * 0.150f + dy

        val torsoW = w * 0.35f * squashX
        val torsoH = h * 0.245f * squashY
        val torsoTop = headTop + headH * 0.91f
        val legTop = torsoTop + torsoH * 0.84f

        // Swept delta star-wings behind the torso
        val wingSpread = 8f + extraPose * 28f + (if (isHappy) 8f else 0f) + sin(fxPhase * 2.2f) * 3f
        val wingY = torsoTop + torsoH * 0.22f
        fun drawDeltaWing(isLeft: Boolean) {
            val dir = if (isLeft) -1f else 1f
            val pivot = Offset(cx + dir * torsoW * 0.34f, wingY)
            rotate(degrees = if (isLeft) wingSpread else -wingSpread, pivot = pivot) {
                val wingPath = aeroScratchPathA.apply {
                    rewind()
                    moveTo(pivot.x, pivot.y - h * 0.015f)
                    lineTo(pivot.x + dir * w * 0.24f, pivot.y - h * 0.115f)
                    lineTo(pivot.x + dir * w * 0.26f, pivot.y - h * 0.045f)
                    lineTo(pivot.x + dir * w * 0.14f, pivot.y + h * 0.068f)
                    lineTo(pivot.x, pivot.y + h * 0.080f)
                    close()
                }
                drawPath(
                    wingPath,
                    Brush.linearGradient(
                        colors = listOf(armorBright, armorLight, coat.body),
                        start = pivot,
                        end = Offset(pivot.x + dir * w * 0.25f, pivot.y - h * 0.09f)
                    )
                )
                // Glowing neon plasma trim strip along wing leading edge
                drawLine(
                    neonGlow,
                    Offset(pivot.x + dir * w * 0.04f, pivot.y - h * 0.015f),
                    Offset(pivot.x + dir * w * 0.23f, pivot.y - h * 0.102f),
                    (w * 0.018f).coerceAtLeast(1.3f),
                    StrokeCap.Round
                )
                drawLine(
                    neonHot,
                    Offset(pivot.x + dir * w * 0.06f, pivot.y - h * 0.022f),
                    Offset(pivot.x + dir * w * 0.21f, pivot.y - h * 0.092f),
                    (w * 0.008f).coerceAtLeast(0.8f),
                    StrokeCap.Round
                )
                drawPath(wingPath, darkSeam, style = Stroke(seamW * 0.85f, join = StrokeJoin.Round))
            }
        }
        drawDeltaWing(isLeft = true)
        drawDeltaWing(isLeft = false)

        // Flowing translucent holographic energy scarf streaming to the right
        val scarfWaveA = sin(fxPhase * 2.6f) * h * 0.028f
        val scarfWaveB = cos(fxPhase * 2.2f + 0.8f) * h * 0.036f
        val scarfTailPath = aeroScratchPathA.apply {
            rewind()
            moveTo(cx + torsoW * 0.18f, torsoTop - h * 0.004f)
            cubicTo(
                cx + w * 0.24f, torsoTop - h * 0.028f + scarfWaveA,
                cx + w * 0.34f, torsoTop + h * 0.035f - scarfWaveB,
                cx + w * 0.43f, torsoTop - h * 0.012f + scarfWaveB
            )
            lineTo(cx + w * 0.39f, torsoTop + h * 0.068f + scarfWaveB * 0.8f)
            cubicTo(
                cx + w * 0.29f, torsoTop + h * 0.098f - scarfWaveA,
                cx + w * 0.20f, torsoTop + h * 0.045f + scarfWaveA * 0.6f,
                cx + torsoW * 0.12f, torsoTop + h * 0.048f
            )
            close()
        }
        drawPath(
            path = scarfTailPath,
            brush = Brush.horizontalGradient(
                colors = listOf(neonGlow.copy(alpha = 0.92f), neonHot.copy(alpha = 0.72f), neonGlow.copy(alpha = 0.15f)),
                startX = cx + torsoW * 0.12f,
                endX = cx + w * 0.44f
            )
        )
        drawPath(
            path = scarfTailPath,
            color = Color.White.copy(alpha = 0.65f),
            style = Stroke((w * 0.009f).coerceAtLeast(0.8f), join = StrokeJoin.Round)
        )

        // Tapered jet-skates and plasma thruster plumes
        val thrustPower = 1f + extraPose * 0.62f + jumpVal * 0.40f + (if (isHappy) 0.18f else 0f) + sin(fxPhase * 6.5f) * 0.10f
        fun drawJetBoot(isLeft: Boolean) {
            val dir = if (isLeft) -1f else 1f
            val bx = cx + dir * torsoW * 0.25f
            val bootW = w * 0.122f * squashX
            val bootH = h * 0.135f * squashY
            val soleY = legTop + bootH

            val jetH = h * 0.115f * thrustPower
            val jetW = bootW * 0.52f
            drawOval(
                brush = Brush.radialGradient(
                    colors = listOf(neonGlow.copy(alpha = 0.55f), Color.Transparent),
                    center = Offset(bx, soleY + jetH * 0.42f),
                    radius = jetW * 2.1f
                ),
                topLeft = Offset(bx - jetW * 1.9f, soleY - h * 0.01f),
                size = Size(jetW * 3.8f, jetH * 1.25f)
            )
            val outerJet = aeroScratchPathA.apply {
                rewind()
                moveTo(bx - jetW, soleY - h * 0.005f)
                quadraticTo(bx - jetW * 0.62f, soleY + jetH * 0.65f, bx, soleY + jetH)
                quadraticTo(bx + jetW * 0.62f, soleY + jetH * 0.65f, bx + jetW, soleY - h * 0.005f)
                close()
            }
            drawPath(outerJet, neonGlow)
            val coreJet = aeroScratchPathA.apply {
                rewind()
                moveTo(bx - jetW * 0.50f, soleY - h * 0.005f)
                quadraticTo(bx, soleY + jetH * 0.72f, bx + jetW * 0.50f, soleY - h * 0.005f)
                close()
            }
            drawPath(coreJet, neonHot)

            val ringPhase = ((fxPhase / (2f * PI.toFloat())) * 2.4f + (if (isLeft) 0f else 0.5f)) % 1f
            val ringAlpha = (1f - ringPhase) * (0.45f + extraPose * 0.35f)
            val ringW = bootW * (0.65f + ringPhase * 0.55f)
            drawOval(
                color = neonHot.copy(alpha = ringAlpha.coerceIn(0f, 0.8f)),
                topLeft = Offset(bx - ringW * 0.5f, soleY + jetH * (0.18f + ringPhase * 0.72f)),
                size = Size(ringW, h * 0.022f),
                style = Stroke((w * 0.011f).coerceAtLeast(1f))
            )

            // Dark pilot flight leg + white-and-cobalt armored greave
            drawRoundRect(
                color = visorMid,
                topLeft = Offset(bx - bootW * 0.42f, legTop - h * 0.01f),
                size = Size(bootW * 0.84f, bootH * 0.48f),
                cornerRadius = CornerRadius(bootW * 0.35f, bootW * 0.35f)
            )
            drawRoundRect(
                brush = Brush.horizontalGradient(
                    colors = listOf(armorLight, armorBright, armorShade),
                    startX = bx - bootW * 0.5f,
                    endX = bx + bootW * 0.5f
                ),
                topLeft = Offset(bx - bootW * 0.50f, legTop + bootH * 0.32f),
                size = Size(bootW, bootH * 0.68f),
                cornerRadius = CornerRadius(bootW * 0.36f, bootW * 0.36f)
            )
            // Cobalt knee stripe
            drawRoundRect(
                color = coat.body,
                topLeft = Offset(bx - bootW * 0.44f, legTop + bootH * 0.40f),
                size = Size(bootW * 0.88f, bootH * 0.20f),
                cornerRadius = CornerRadius(bootW * 0.18f, bootW * 0.18f)
            )
            drawRoundRect(
                color = darkSeam,
                topLeft = Offset(bx - bootW * 0.44f, soleY - h * 0.018f),
                size = Size(bootW * 0.88f, h * 0.022f),
                cornerRadius = CornerRadius(w * 0.015f, w * 0.015f)
            )
            drawRoundRect(
                color = darkSeam,
                topLeft = Offset(bx - bootW * 0.50f, legTop + bootH * 0.32f),
                size = Size(bootW, bootH * 0.68f),
                cornerRadius = CornerRadius(bootW * 0.36f, bootW * 0.36f),
                style = Stroke(seamW * 0.8f)
            )
        }
        drawJetBoot(isLeft = true)
        drawJetBoot(isLeft = false)

        // Paneled orbital flight jacket torso
        val torsoPath = aeroScratchPathA.apply {
            rewind()
            moveTo(cx - torsoW * 0.54f, torsoTop + torsoH * 0.10f)
            quadraticTo(cx, torsoTop - h * 0.010f, cx + torsoW * 0.54f, torsoTop + torsoH * 0.10f)
            lineTo(cx + torsoW * 0.42f, torsoTop + torsoH * 0.94f)
            quadraticTo(cx, torsoTop + torsoH * 1.04f, cx - torsoW * 0.42f, torsoTop + torsoH * 0.94f)
            close()
        }
        drawPath(
            torsoPath,
            Brush.verticalGradient(
                colors = listOf(armorBright, armorLight, armorShade),
                startY = torsoTop,
                endY = torsoTop + torsoH
            )
        )
        // Cobalt flight-jacket side panels
        val leftJacket = aeroScratchPathB.apply {
            rewind()
            moveTo(cx - torsoW * 0.52f, torsoTop + torsoH * 0.12f)
            lineTo(cx - torsoW * 0.18f, torsoTop + torsoH * 0.16f)
            lineTo(cx - torsoW * 0.16f, torsoTop + torsoH * 0.92f)
            lineTo(cx - torsoW * 0.42f, torsoTop + torsoH * 0.92f)
            close()
        }
        drawPath(leftJacket, coat.body)
        val rightJacket = aeroScratchPathB.apply {
            rewind()
            moveTo(cx + torsoW * 0.52f, torsoTop + torsoH * 0.12f)
            lineTo(cx + torsoW * 0.18f, torsoTop + torsoH * 0.16f)
            lineTo(cx + torsoW * 0.16f, torsoTop + torsoH * 0.92f)
            lineTo(cx + torsoW * 0.42f, torsoTop + torsoH * 0.92f)
            close()
        }
        drawPath(rightJacket, coat.body)

        // Dark tactical utility belt
        drawRoundRect(
            color = visorMid,
            topLeft = Offset(cx - torsoW * 0.42f, torsoTop + torsoH * 0.72f),
            size = Size(torsoW * 0.84f, torsoH * 0.20f),
            cornerRadius = CornerRadius(torsoH * 0.08f, torsoH * 0.08f)
        )
        drawRoundRect(
            color = neonGlow,
            topLeft = Offset(cx - torsoW * 0.12f, torsoTop + torsoH * 0.75f),
            size = Size(torsoW * 0.24f, torsoH * 0.14f),
            cornerRadius = CornerRadius(torsoH * 0.05f, torsoH * 0.05f)
        )
        drawPath(torsoPath, darkSeam, style = Stroke(seamW, join = StrokeJoin.Round))

        // Angular V-chevron comet energy emblem across the chest (replaces circular/diamond chest reactor)
        val chevY = torsoTop + torsoH * 0.34f
        val chevW = torsoW * 0.34f
        val chevPulse = 0.82f + 0.18f * sin(fxPhase * 3.0f) + extraPose * 0.18f
        val chevronPath = aeroScratchPathB.apply {
            rewind()
            moveTo(cx - chevW, chevY - torsoH * 0.06f)
            lineTo(cx, chevY + torsoH * 0.20f)
            lineTo(cx + chevW, chevY - torsoH * 0.06f)
            lineTo(cx + chevW * 0.80f, chevY + torsoH * 0.06f)
            lineTo(cx, chevY + torsoH * 0.34f)
            lineTo(cx - chevW * 0.80f, chevY + torsoH * 0.06f)
            close()
        }
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(neonGlow.copy(alpha = (0.55f * chevPulse).coerceAtMost(0.9f)), Color.Transparent),
                center = Offset(cx, chevY + torsoH * 0.14f),
                radius = chevW * 1.45f
            ),
            radius = chevW * 1.45f,
            center = Offset(cx, chevY + torsoH * 0.14f)
        )
        drawPath(chevronPath, neonGlow)
        drawPath(chevronPath, neonHot, style = Stroke((w * 0.010f).coerceAtLeast(0.85f), join = StrokeJoin.Round))

        // Glowing collar band connecting the energy scarf
        drawRoundRect(
            color = neonGlow,
            topLeft = Offset(cx - torsoW * 0.32f, torsoTop - h * 0.008f),
            size = Size(torsoW * 0.64f, h * 0.032f),
            cornerRadius = CornerRadius(h * 0.016f, h * 0.016f)
        )
        drawRoundRect(
            color = Color.White.copy(alpha = 0.7f),
            topLeft = Offset(cx - torsoW * 0.24f, torsoTop - h * 0.002f),
            size = Size(torsoW * 0.48f, h * 0.012f),
            cornerRadius = CornerRadius(h * 0.006f, h * 0.006f)
        )

        // Flight gauntlets with holographic wrist rings
        val armSwing = if (isHappy || isTrickExcited) 118f else (22f + sin(fxPhase * 2f) * 5f)
        val shoulderY = torsoTop + torsoH * 0.20f
        fun drawPilotArm(isLeft: Boolean) {
            val dir = if (isLeft) -1f else 1f
            val pivot = Offset(cx + dir * torsoW * 0.50f, shoulderY)
            drawCircle(coat.body, w * 0.050f, pivot)
            drawCircle(darkSeam, w * 0.050f, pivot, style = Stroke(seamW * 0.75f))

            rotate(degrees = if (isLeft) armSwing else -armSwing, pivot = pivot) {
                val armW = w * 0.092f
                val armH = h * 0.145f
                val armLeft = pivot.x - armW * 0.5f
                val armTop = pivot.y - h * 0.010f
                // Sleek dark pilot sleeve
                drawRoundRect(
                    color = visorMid,
                    topLeft = Offset(armLeft + armW * 0.10f, armTop),
                    size = Size(armW * 0.80f, armH * 0.48f),
                    cornerRadius = CornerRadius(armW * 0.4f, armW * 0.4f)
                )
                // White armored forearm gauntlet
                drawRoundRect(
                    color = armorLight,
                    topLeft = Offset(armLeft, armTop + armH * 0.36f),
                    size = Size(armW, armH * 0.64f),
                    cornerRadius = CornerRadius(armW * 0.45f, armW * 0.45f)
                )
                drawRoundRect(
                    color = darkSeam,
                    topLeft = Offset(armLeft, armTop + armH * 0.36f),
                    size = Size(armW, armH * 0.64f),
                    cornerRadius = CornerRadius(armW * 0.45f, armW * 0.45f),
                    style = Stroke(seamW * 0.8f)
                )
                // Glowing cyan holo-cuff ring around the wrist
                drawLine(
                    neonGlow,
                    Offset(armLeft - armW * 0.12f, armTop + armH * 0.62f),
                    Offset(armLeft + armW * 1.12f, armTop + armH * 0.62f),
                    (w * 0.016f).coerceAtLeast(1.2f),
                    StrokeCap.Round
                )
                drawLine(
                    neonHot,
                    Offset(armLeft, armTop + armH * 0.62f),
                    Offset(armLeft + armW, armTop + armH * 0.62f),
                    (w * 0.007f).coerceAtLeast(0.7f),
                    StrokeCap.Round
                )
            }
        }
        drawPilotArm(isLeft = true)
        drawPilotArm(isLeft = false)

        // Swept-back twin aero helmet fins rising above the temples
        val finBaseY = headTop + headH * 0.36f
        for (dir in listOf(-1f, 1f)) {
            val finPath = aeroScratchPathA.apply {
                rewind()
                moveTo(cx + dir * headW * 0.46f, finBaseY + headH * 0.14f)
                lineTo(cx + dir * headW * 0.68f, headTop - headH * 0.18f)
                lineTo(cx + dir * headW * 0.56f, headTop - headH * 0.04f)
                lineTo(cx + dir * headW * 0.44f, finBaseY - headH * 0.06f)
                close()
            }
            drawPath(finPath, armorLight)
            drawLine(
                neonGlow,
                Offset(cx + dir * headW * 0.48f, finBaseY + headH * 0.06f),
                Offset(cx + dir * headW * 0.65f, headTop - headH * 0.15f),
                (w * 0.014f).coerceAtLeast(1.0f),
                StrokeCap.Round
            )
            drawPath(finPath, darkSeam, style = Stroke(seamW * 0.8f, join = StrokeJoin.Round))
        }

        // Sleek rounded orbital pilot helmet shell
        val helmetPath = aeroScratchPathA.apply {
            rewind()
            val left = cx - headW * 0.50f
            val right = cx + headW * 0.50f
            val top = headTop
            val bottom = headTop + headH
            moveTo(cx, top)
            cubicTo(cx + headW * 0.40f, top, right, top + headH * 0.22f, right, top + headH * 0.56f)
            cubicTo(right, bottom - headH * 0.12f, cx + headW * 0.30f, bottom, cx, bottom)
            cubicTo(cx - headW * 0.30f, bottom, left, bottom - headH * 0.12f, left, top + headH * 0.56f)
            cubicTo(left, top + headH * 0.22f, cx - headW * 0.40f, top, cx, top)
            close()
        }
        drawPath(
            helmetPath,
            Brush.radialGradient(
                colors = listOf(coat.body, coat.body, coat.shade),
                center = Offset(cx, headTop + headH * 0.24f),
                radius = headW * 0.72f
            )
        )
        // White central helmet racing stripe on the crown
        drawRoundRect(
            color = armorBright.copy(alpha = 0.92f),
            topLeft = Offset(cx - headW * 0.085f, headTop + headH * 0.02f),
            size = Size(headW * 0.17f, headH * 0.24f),
            cornerRadius = CornerRadius(headW * 0.06f, headW * 0.06f)
        )
        // Curved white-titanium chin guard framing the bottom of the visor
        val chinGuard = aeroScratchPathB.apply {
            rewind()
            moveTo(cx - headW * 0.44f, headTop + headH * 0.70f)
            quadraticTo(cx, headTop + headH * 0.88f, cx + headW * 0.44f, headTop + headH * 0.70f)
            cubicTo(cx + headW * 0.36f, headTop + headH * 0.96f, cx + headW * 0.16f, headTop + headH, cx, headTop + headH)
            cubicTo(cx - headW * 0.16f, headTop + headH, cx - headW * 0.36f, headTop + headH * 0.96f, cx - headW * 0.44f, headTop + headH * 0.70f)
            close()
        }
        drawPath(
            chinGuard,
            Brush.verticalGradient(
                colors = listOf(armorBright, armorLight, armorShade),
                startY = headTop + headH * 0.68f,
                endY = headTop + headH
            )
        )

        // Wide panoramic curved dark glass pilot visor spanning the front face
        val visorPath = aeroScratchPathB.apply {
            rewind()
            val vTop = headTop + headH * 0.24f
            val vBot = headTop + headH * 0.83f
            val vHalfW = headW * 0.44f
            moveTo(cx, vTop)
            cubicTo(cx + vHalfW * 0.78f, vTop, cx + vHalfW, vTop + headH * 0.16f, cx + vHalfW, headTop + headH * 0.54f)
            cubicTo(cx + vHalfW, vBot - headH * 0.06f, cx + vHalfW * 0.56f, vBot, cx, vBot + headH * 0.03f)
            cubicTo(cx - vHalfW * 0.56f, vBot, cx - vHalfW, vBot - headH * 0.06f, cx - vHalfW, headTop + headH * 0.54f)
            cubicTo(cx - vHalfW, vTop + headH * 0.16f, cx - vHalfW * 0.78f, vTop, cx, vTop)
            close()
        }
        drawPath(
            visorPath,
            Brush.verticalGradient(
                colors = listOf(visorMid, visorDeep, Color(0xFF060B18)),
                startY = headTop + headH * 0.24f,
                endY = headTop + headH * 0.86f
            )
        )
        // Subtle neon visor rim glow and top-left curved glass reflection
        drawPath(visorPath, neonGlow.copy(alpha = 0.55f), style = Stroke(seamW * 0.95f, join = StrokeJoin.Round))
        val visorSheen = aeroScratchPathA.apply {
            rewind()
            moveTo(cx - headW * 0.30f, headTop + headH * 0.36f)
            quadraticTo(cx - headW * 0.12f, headTop + headH * 0.27f, cx + headW * 0.12f, headTop + headH * 0.31f)
        }
        drawPath(
            visorSheen,
            Color.White.copy(alpha = 0.34f),
            style = Stroke((w * 0.016f).coerceAtLeast(1.2f), cap = StrokeCap.Round)
        )
        drawPath(helmetPath, darkSeam, style = Stroke(seamW, join = StrokeJoin.Round))

        // Expressive glowing holographic HUD eyes inside the panoramic glass visor
        val eyeY = headTop + headH * 0.54f
        val eyeX = headW * 0.205f
        val leftEye = Offset(cx - eyeX, eyeY)
        val rightEye = Offset(cx + eyeX, eyeY)

        if (isHappy) {
            drawOval(Color(0xFFFB7185).copy(alpha = 0.48f), Offset(cx - headW * 0.33f, eyeY + h * 0.034f), Size(w * 0.080f, h * 0.036f))
            drawOval(Color(0xFFFB7185).copy(alpha = 0.48f), Offset(cx + headW * 0.33f - w * 0.080f, eyeY + h * 0.034f), Size(w * 0.080f, h * 0.036f))
        }

        when {
            mood == PipMood.CHEER || mood == PipMood.VICTORY -> {
                val arcR = w * 0.060f
                drawHappyArcEye(leftEye, arcR, neonGlow)
                drawHappyArcEye(rightEye, arcR, neonGlow)
                drawHappyArcEye(Offset(leftEye.x, leftEye.y - h * 0.002f), arcR * 0.68f, neonHot)
                drawHappyArcEye(Offset(rightEye.x, rightEye.y - h * 0.002f), arcR * 0.68f, neonHot)
            }
            isBlinking -> {
                drawLine(neonGlow, Offset(leftEye.x - w * 0.048f, eyeY), Offset(leftEye.x + w * 0.048f, eyeY), w * 0.020f, StrokeCap.Round)
                drawLine(neonGlow, Offset(rightEye.x - w * 0.048f, eyeY), Offset(rightEye.x + w * 0.048f, eyeY), w * 0.020f, StrokeCap.Round)
                drawLine(neonHot, Offset(leftEye.x - w * 0.036f, eyeY), Offset(leftEye.x + w * 0.036f, eyeY), w * 0.009f, StrokeCap.Round)
                drawLine(neonHot, Offset(rightEye.x - w * 0.036f, eyeY), Offset(rightEye.x + w * 0.036f, eyeY), w * 0.009f, StrokeCap.Round)
            }
            mood == PipMood.OOPS -> {
                val r = w * 0.034f
                val oopsCol = Color(0xFFFB7185)
                drawLine(oopsCol, Offset(leftEye.x - r, eyeY - r), Offset(leftEye.x + r, eyeY + r), w * 0.024f, StrokeCap.Round)
                drawLine(oopsCol, Offset(leftEye.x + r, eyeY - r), Offset(leftEye.x - r, eyeY + r), w * 0.024f, StrokeCap.Round)
                drawLine(oopsCol, Offset(rightEye.x - r, eyeY - r), Offset(rightEye.x + r, eyeY + r), w * 0.024f, StrokeCap.Round)
                drawLine(oopsCol, Offset(rightEye.x + r, eyeY - r), Offset(rightEye.x - r, eyeY + r), w * 0.024f, StrokeCap.Round)
            }
            mood == PipMood.FEVER -> {
                drawStarSpark(leftEye, w * 0.056f, neonGlow)
                drawStarSpark(rightEye, w * 0.056f, neonGlow)
                drawStarSpark(leftEye, w * 0.030f, Color.White)
                drawStarSpark(rightEye, w * 0.030f, Color.White)
            }
            else -> {
                // Rounded luminescent digital pilot eyes inside the glass visor
                fun drawVisorEye(center: Offset) {
                    val ew = w * 0.088f
                    val eh = h * 0.068f
                    drawCircle(
                        brush = Brush.radialGradient(
                            colors = listOf(neonGlow.copy(alpha = 0.45f), Color.Transparent),
                            center = center,
                            radius = ew * 0.95f
                        ),
                        radius = ew * 0.95f,
                        center = center
                    )
                    drawOval(
                        color = neonGlow,
                        topLeft = Offset(center.x - ew * 0.5f, center.y - eh * 0.5f),
                        size = Size(ew, eh)
                    )
                    drawOval(
                        color = neonHot,
                        topLeft = Offset(center.x - ew * 0.32f, center.y - eh * 0.34f),
                        size = Size(ew * 0.64f, eh * 0.62f)
                    )
                    drawCircle(Color.White, ew * 0.16f, Offset(center.x - ew * 0.16f, center.y - eh * 0.18f))
                }
                drawVisorEye(leftEye)
                drawVisorEye(rightEye)
            }
        }

        // Expressive glowing digital HUD smile inside the lower visor
        val mouthY = headTop + headH * 0.72f
        when {
            isHappy -> {
                val ledSmile = aeroScratchPathB.apply {
                    rewind()
                    moveTo(cx - w * 0.058f, mouthY - h * 0.004f)
                    quadraticTo(cx, mouthY + h * 0.044f, cx + w * 0.058f, mouthY - h * 0.004f)
                    close()
                }
                drawPath(ledSmile, neonGlow)
                drawPath(ledSmile, neonHot, style = Stroke((w * 0.009f).coerceAtLeast(0.8f), join = StrokeJoin.Round))
            }
            mood == PipMood.OOPS -> {
                drawCircle(Color(0xFFFB7185), w * 0.018f, Offset(cx, mouthY + h * 0.006f))
            }
            else -> {
                val smileCurve = aeroScratchPathA.apply {
                    rewind()
                    moveTo(cx - w * 0.052f, mouthY)
                    quadraticTo(cx, mouthY + h * 0.020f, cx + w * 0.052f, mouthY)
                }
                drawPath(smileCurve, neonGlow, style = Stroke((w * 0.014f).coerceAtLeast(1.1f), cap = StrokeCap.Round))
            }
        }

        // Holographic HUD targeting ring during tricks
        if (extraPose > 0.1f) {
            val hudAlpha = (extraPose * 0.65f).coerceIn(0f, 0.65f)
            val hudR = headW * 0.64f
            drawCircle(
                color = neonGlow.copy(alpha = hudAlpha),
                radius = hudR,
                center = Offset(cx, headTop + headH * 0.48f),
                style = Stroke((w * 0.012f).coerceAtLeast(1f))
            )
        }

        // Equippable hats
        drawMascotHat(effectiveHat, "mascot_pebble", cx, headTop, headW, eyeY, w, h)
    }
}
