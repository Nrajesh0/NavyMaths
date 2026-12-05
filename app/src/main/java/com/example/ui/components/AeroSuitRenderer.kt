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
 * AERO ("mascot_pebble"): Arc-Suit Hero
 * Sleek metallic chibi armored superhero inspired by high-tech crimson-and-gold flight suits:
 * - Glossy crimson metallic helmet with iconic sculpted brushed-gold faceplate & crimson brow notch
 * - Glowing cyan chest Arc-Reactor core pulsing dynamically with power
 * - Continuous live cyan-white boot repulsor thrusters + deployable back jet-stabilizer flaps
 * - Glowing palm repulsor emitters & expressive cyan LED visor eyes that curve into happy `^ ^` arcs on tap!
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
    val gunmetal = Color(0xFF1E293B)
    val darkSeam = Color(0xFF3B0A0A)
    val goldPlate = coat.belly          // Brushed Titanium Gold on default coat, adapts to custom coats!
    val goldBright = Color(0xFFFEF08A)
    val goldShade = Color(0xFFD97706)
    val arcCyan = coat.accent           // Glowing Cyan Arc-Core & LED Eyes (adapts nicely to coats)
    val arcHot = Color(0xFFE0F2FE)
    val seamW = (w * 0.014f).coerceAtLeast(1.1f)

    // Smooth hovering jet-flight drift & aerodynamic turn banking
    val hoverSpeed = if (isHappy || isTrickExcited) 1.45f else 1.0f
    val idleHoverX = sin(fxPhase * hoverSpeed) * w * 0.024f
    val idleHoverY = sin(fxPhase * hoverSpeed * 2f) * h * 0.022f - h * 0.024f
    val bankTilt = cos(fxPhase * hoverSpeed) * 3.4f

    val cx = w * 0.5f + idleHoverX + shiftX * w
    val dy = idleHoverY - jumpVal * h * 0.095f
    val squashX = (1f + (breath - 0.5f) * 0.016f - jumpVal * 0.030f) * scaleX
    val squashY = (1f - (breath - 0.5f) * 0.016f + jumpVal * 0.038f) * scaleY

    // Grounded glowing cyan repulsor hover reflection beneath Aero
    val shScale = (1f - jumpVal * 0.24f - (-idleHoverY / h).coerceAtLeast(0f) * 1.1f).coerceIn(0.45f, 1f)
    drawOval(
        brush = Brush.radialGradient(
            colors = listOf(
                arcCyan.copy(alpha = 0.26f + extraPose * 0.18f),
                Color(0xFF0F172A).copy(alpha = 0.14f),
                Color.Transparent
            ),
            center = Offset(cx, h * 0.91f),
            radius = w * 0.32f * shScale
        ),
        topLeft = Offset(cx - w * 0.30f * shScale, h * 0.87f),
        size = Size(w * 0.60f * shScale, h * 0.08f * shScale)
    )

    // Subtle atmospheric cyan arc-energy aura during tricks & supercharge
    if (extraPose > 0.05f || isHappy) {
        val auraR = w * (0.42f + extraPose * 0.08f)
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(
                    arcCyan.copy(alpha = 0.16f + extraPose * 0.18f),
                    goldPlate.copy(alpha = 0.06f + extraPose * 0.08f),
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
        val headW = w * 0.50f * squashX
        val headH = h * 0.375f * squashY
        val headTop = h * 0.155f + dy

        val torsoW = w * 0.36f * squashX
        val torsoH = h * 0.245f * squashY
        val torsoTop = headTop + headH * 0.92f
        val legTop = torsoTop + torsoH * 0.84f

        // =========================================================================
        // 1. DEPLOYABLE BACK JET-STABILIZER FLAPS (flare open during flight tricks!)
        // =========================================================================
        val flapSpread = 10f + extraPose * 34f + (if (isHappy) 10f else 0f) + sin(fxPhase * 2.2f) * 3f
        val flapY = torsoTop + torsoH * 0.20f
        fun drawJetFlap(isLeft: Boolean) {
            val dir = if (isLeft) -1f else 1f
            val pivot = Offset(cx + dir * torsoW * 0.36f, flapY)
            rotate(degrees = if (isLeft) flapSpread else -flapSpread, pivot = pivot) {
                val flapPath = aeroScratchPathA.apply {
                    rewind()
                    moveTo(pivot.x, pivot.y)
                    lineTo(pivot.x + dir * w * 0.175f, pivot.y - h * 0.075f)
                    lineTo(pivot.x + dir * w * 0.150f, pivot.y + h * 0.055f)
                    lineTo(pivot.x, pivot.y + h * 0.075f)
                    close()
                }
                drawPath(flapPath, coat.shade)
                // Gold aerodynamic trim edge + cyan exhaust glow
                drawLine(
                    goldPlate,
                    Offset(pivot.x + dir * w * 0.02f, pivot.y - h * 0.004f),
                    Offset(pivot.x + dir * w * 0.165f, pivot.y - h * 0.068f),
                    (w * 0.018f).coerceAtLeast(1.2f),
                    StrokeCap.Round
                )
                if (extraPose > 0.1f || isHappy) {
                    drawCircle(
                        arcCyan.copy(alpha = 0.65f),
                        w * 0.026f,
                        Offset(pivot.x + dir * w * 0.135f, pivot.y + h * 0.032f)
                    )
                }
                drawPath(flapPath, darkSeam, style = Stroke(seamW * 0.85f, join = StrokeJoin.Round))
            }
        }
        drawJetFlap(isLeft = true)
        drawJetFlap(isLeft = false)

        // =========================================================================
        // 2. ARMORED JET-BOOTS + LIVE BLAZING CYAN REPULSOR PLUMES!
        // =========================================================================
        val thrustPower = 1f + extraPose * 0.62f + jumpVal * 0.40f + (if (isHappy) 0.18f else 0f) + sin(fxPhase * 6.5f) * 0.10f
        fun drawJetBoot(isLeft: Boolean) {
            val dir = if (isLeft) -1f else 1f
            val bx = cx + dir * torsoW * 0.25f
            val bootW = w * 0.125f * squashX
            val bootH = h * 0.135f * squashY
            val soleY = legTop + bootH

            // Live 3-layer glowing cyan plasma thruster plume firing straight down!
            val jetH = h * 0.115f * thrustPower
            val jetW = bootW * 0.54f
            // Soft outer plasma halo
            drawOval(
                brush = Brush.radialGradient(
                    colors = listOf(arcCyan.copy(alpha = 0.55f), Color.Transparent),
                    center = Offset(bx, soleY + jetH * 0.42f),
                    radius = jetW * 2.1f
                ),
                topLeft = Offset(bx - jetW * 1.9f, soleY - h * 0.01f),
                size = Size(jetW * 3.8f, jetH * 1.25f)
            )
            // Outer electric cyan jet cone
            val outerJet = aeroScratchPathA.apply {
                rewind()
                moveTo(bx - jetW, soleY - h * 0.005f)
                quadraticTo(bx - jetW * 0.65f, soleY + jetH * 0.65f, bx, soleY + jetH)
                quadraticTo(bx + jetW * 0.65f, soleY + jetH * 0.65f, bx + jetW, soleY - h * 0.005f)
                close()
            }
            drawPath(outerJet, arcCyan)
            // Blazing white-hot plasma core
            val coreJet = aeroScratchPathA.apply {
                rewind()
                moveTo(bx - jetW * 0.52f, soleY - h * 0.005f)
                quadraticTo(bx, soleY + jetH * 0.72f, bx + jetW * 0.52f, soleY - h * 0.005f)
                close()
            }
            drawPath(coreJet, arcHot)

            // Animated expanding sonic thrust ring drifting down
            val ringPhase = ((fxPhase / (2f * PI.toFloat())) * 2.4f + (if (isLeft) 0f else 0.5f)) % 1f
            val ringAlpha = (1f - ringPhase) * (0.45f + extraPose * 0.35f)
            val ringW = bootW * (0.65f + ringPhase * 0.55f)
            drawOval(
                color = arcHot.copy(alpha = ringAlpha.coerceIn(0f, 0.8f)),
                topLeft = Offset(bx - ringW * 0.5f, soleY + jetH * (0.18f + ringPhase * 0.72f)),
                size = Size(ringW, h * 0.022f),
                style = Stroke((w * 0.011f).coerceAtLeast(1f))
            )

            // Armored thigh (gold upper armor + crimson lower boot)
            drawRoundRect(
                color = goldPlate,
                topLeft = Offset(bx - bootW * 0.44f, legTop - h * 0.01f),
                size = Size(bootW * 0.88f, bootH * 0.48f),
                cornerRadius = CornerRadius(bootW * 0.35f, bootW * 0.35f)
            )
            drawRoundRect(
                brush = Brush.horizontalGradient(
                    colors = listOf(coat.shade, coat.body, coat.shade),
                    startX = bx - bootW * 0.5f,
                    endX = bx + bootW * 0.5f
                ),
                topLeft = Offset(bx - bootW * 0.50f, legTop + bootH * 0.34f),
                size = Size(bootW, bootH * 0.66f),
                cornerRadius = CornerRadius(bootW * 0.36f, bootW * 0.36f)
            )
            // Dark boot sole nozzle
            drawRoundRect(
                color = gunmetal,
                topLeft = Offset(bx - bootW * 0.44f, soleY - h * 0.018f),
                size = Size(bootW * 0.88f, h * 0.022f),
                cornerRadius = CornerRadius(w * 0.015f, w * 0.015f)
            )
            drawRoundRect(
                color = darkSeam,
                topLeft = Offset(bx - bootW * 0.50f, legTop + bootH * 0.34f),
                size = Size(bootW, bootH * 0.66f),
                cornerRadius = CornerRadius(bootW * 0.36f, bootW * 0.36f),
                style = Stroke(seamW * 0.8f)
            )
        }
        drawJetBoot(isLeft = true)
        drawJetBoot(isLeft = false)

        // =========================================================================
        // 3. SLEEK ARMORED CHEST TORSO + GLOWING CYAN ARC-REACTOR CORE!
        // =========================================================================
        val torsoPath = aeroScratchPathA.apply {
            rewind()
            moveTo(cx - torsoW * 0.52f, torsoTop + torsoH * 0.10f)
            quadraticTo(cx, torsoTop - h * 0.012f, cx + torsoW * 0.52f, torsoTop + torsoH * 0.10f)
            lineTo(cx + torsoW * 0.42f, torsoTop + torsoH * 0.94f)
            quadraticTo(cx, torsoTop + torsoH * 1.04f, cx - torsoW * 0.42f, torsoTop + torsoH * 0.94f)
            close()
        }
        drawPath(
            torsoPath,
            Brush.verticalGradient(
                colors = listOf(coat.body, coat.body, coat.shade),
                startY = torsoTop,
                endY = torsoTop + torsoH
            )
        )
        // Gold armored side-rib & waist belt accents
        drawRoundRect(
            color = goldPlate,
            topLeft = Offset(cx - torsoW * 0.40f, torsoTop + torsoH * 0.68f),
            size = Size(torsoW * 0.80f, torsoH * 0.22f),
            cornerRadius = CornerRadius(torsoH * 0.10f, torsoH * 0.10f)
        )
        // Metallic chest specular highlight
        drawOval(
            color = Color.White.copy(alpha = 0.18f),
            topLeft = Offset(cx - torsoW * 0.34f, torsoTop + torsoH * 0.08f),
            size = Size(torsoW * 0.68f, torsoH * 0.20f)
        )
        drawPath(torsoPath, darkSeam, style = Stroke(seamW, join = StrokeJoin.Round))

        // THE SIGNATURE GLOWING CYAN CHEST ARC-REACTOR CORE!
        val coreCenter = Offset(cx, torsoTop + torsoH * 0.40f)
        val corePulse = 1f + sin(fxPhase * 3.0f) * 0.08f + extraPose * 0.18f + (if (isHappy) 0.10f else 0f)
        val coreR = w * 0.056f * corePulse
        // Radiant outer cyan energy bloom
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(arcCyan.copy(alpha = 0.72f), Color.Transparent),
                center = coreCenter,
                radius = coreR * 2.25f
            ),
            radius = coreR * 2.25f,
            center = coreCenter
        )
        // Gunmetal reactor bezel
        drawCircle(gunmetal, coreR * 1.08f, coreCenter)
        // Glowing triangular-circle cyan arc energy core
        drawCircle(arcCyan, coreR * 0.84f, coreCenter)
        val arcTri = aeroScratchPathA.apply {
            rewind()
            moveTo(coreCenter.x - coreR * 0.62f, coreCenter.y - coreR * 0.38f)
            lineTo(coreCenter.x + coreR * 0.62f, coreCenter.y - coreR * 0.38f)
            lineTo(coreCenter.x, coreCenter.y + coreR * 0.68f)
            close()
        }
        drawPath(arcTri, arcHot)
        drawCircle(Color.White, coreR * 0.30f, coreCenter)

        // =========================================================================
        // 4. ARTICULATED ARMORED GAUNTLETS + GLOWING CYAN PALM REPULSORS!
        // =========================================================================
        val armSwing = if (isHappy || isTrickExcited) 118f else (20f + sin(fxPhase * 2f) * 5f)
        val shoulderY = torsoTop + torsoH * 0.20f
        fun drawArmoredArm(isLeft: Boolean) {
            val dir = if (isLeft) -1f else 1f
            val pivot = Offset(cx + dir * torsoW * 0.48f, shoulderY)
            // Brushed gold shoulder pauldron cap
            drawCircle(goldPlate, w * 0.052f, pivot)
            drawCircle(darkSeam, w * 0.052f, pivot, style = Stroke(seamW * 0.75f))

            rotate(degrees = if (isLeft) armSwing else -armSwing, pivot = pivot) {
                val armW = w * 0.095f
                val armH = h * 0.145f
                val armLeft = pivot.x - armW * 0.5f
                val armTop = pivot.y - h * 0.010f
                // Upper bicep in gold
                drawRoundRect(
                    color = goldPlate,
                    topLeft = Offset(armLeft + armW * 0.08f, armTop),
                    size = Size(armW * 0.84f, armH * 0.46f),
                    cornerRadius = CornerRadius(armW * 0.4f, armW * 0.4f)
                )
                // Forearm gauntlet in glossy crimson
                drawRoundRect(
                    color = coat.body,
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
                // Glowing cyan palm repulsor emitter!
                val palmCenter = Offset(pivot.x, armTop + armH * 0.86f)
                val repR = w * (0.026f + extraPose * 0.020f + if (isHappy) 0.008f else 0f)
                if (extraPose > 0.1f || isHappy) {
                    drawCircle(
                        brush = Brush.radialGradient(
                            colors = listOf(arcCyan.copy(alpha = 0.82f), Color.Transparent),
                            center = palmCenter,
                            radius = repR * 2.8f
                        ),
                        radius = repR * 2.8f,
                        center = palmCenter
                    )
                }
                drawCircle(arcCyan, repR, palmCenter)
                drawCircle(Color.White, repR * 0.52f, palmCenter)
            }
        }
        drawArmoredArm(isLeft = true)
        drawArmoredArm(isLeft = false)

        // =========================================================================
        // 5. ICONIC CRIMSON & GOLD ARMORED HELMET + EXPRESSIVE GLOWING CYAN LED EYES!
        // =========================================================================
        // Side brushed-gold ear-thruster pods
        val earPodY = headTop + headH * 0.44f
        val earPodW = w * 0.068f
        val earPodH = h * 0.115f
        drawRoundRect(goldPlate, Offset(cx - headW * 0.54f, earPodY), Size(earPodW, earPodH), CornerRadius(earPodW * 0.45f, earPodW * 0.45f))
        drawRoundRect(darkSeam, Offset(cx - headW * 0.54f, earPodY), Size(earPodW, earPodH), CornerRadius(earPodW * 0.45f, earPodW * 0.45f), style = Stroke(seamW * 0.8f))
        drawRoundRect(goldPlate, Offset(cx + headW * 0.54f - earPodW, earPodY), Size(earPodW, earPodH), CornerRadius(earPodW * 0.45f, earPodW * 0.45f))
        drawRoundRect(darkSeam, Offset(cx + headW * 0.54f - earPodW, earPodY), Size(earPodW, earPodH), CornerRadius(earPodW * 0.45f, earPodW * 0.45f), style = Stroke(seamW * 0.8f))

        // Main Glossy Crimson Armored Helmet Dome (sleek rounded-heroic silhouette)
        val helmetPath = aeroScratchPathA.apply {
            rewind()
            val left = cx - headW * 0.50f
            val right = cx + headW * 0.50f
            val top = headTop
            val bottom = headTop + headH
            moveTo(cx, top)
            cubicTo(cx + headW * 0.38f, top, right, top + headH * 0.20f, right, top + headH * 0.54f)
            cubicTo(right, bottom - headH * 0.10f, cx + headW * 0.28f, bottom, cx, bottom)
            cubicTo(cx - headW * 0.28f, bottom, left, bottom - headH * 0.10f, left, top + headH * 0.54f)
            cubicTo(left, top + headH * 0.20f, cx - headW * 0.38f, top, cx, top)
            close()
        }
        drawPath(
            helmetPath,
            Brush.radialGradient(
                colors = listOf(coat.body, coat.body, coat.shade),
                center = Offset(cx, headTop + headH * 0.26f),
                radius = headW * 0.72f
            )
        )

        // ICONIC SCULPTED BRUSHED-GOLD FACEPLATE MASK (with signature crimson brow notch!)
        val facePath = aeroScratchPathB.apply {
            rewind()
            val fTop = headTop + headH * 0.16f
            val fBot = headTop + headH * 0.93f
            val fW = headW * 0.40f
            val notchBottom = headTop + headH * 0.30f
            val notchHalfW = headW * 0.105f
            // Start at left side of signature crimson forehead V-notch
            moveTo(cx - notchHalfW, fTop)
            lineTo(cx - notchHalfW * 0.76f, notchBottom)
            lineTo(cx + notchHalfW * 0.76f, notchBottom)
            lineTo(cx + notchHalfW, fTop)
            // Sweep across right brow, down angled gold cheek-plate to sculpted chin
            lineTo(cx + fW * 0.86f, fTop + headH * 0.05f)
            lineTo(cx + fW, headTop + headH * 0.52f)
            lineTo(cx + fW * 0.76f, headTop + headH * 0.84f)
            lineTo(cx + fW * 0.34f, fBot)
            lineTo(cx - fW * 0.34f, fBot)
            lineTo(cx - fW * 0.76f, headTop + headH * 0.84f)
            lineTo(cx - fW, headTop + headH * 0.52f)
            lineTo(cx - fW * 0.86f, fTop + headH * 0.05f)
            close()
        }
        drawPath(
            facePath,
            Brush.verticalGradient(
                colors = listOf(goldBright, goldPlate, goldShade),
                startY = headTop + headH * 0.16f,
                endY = headTop + headH * 0.94f
            )
        )
        drawPath(facePath, darkSeam, style = Stroke(seamW * 0.90f, join = StrokeJoin.Round))

        // Glossy metallic crown shine streak on crimson helmet dome
        drawOval(
            color = Color.White.copy(alpha = 0.28f),
            topLeft = Offset(cx - headW * 0.24f, headTop + headH * 0.05f),
            size = Size(headW * 0.48f, headH * 0.11f)
        )
        drawPath(helmetPath, darkSeam, style = Stroke(seamW, join = StrokeJoin.Round))

        // Sculpted golden faceplate jaw-line seam accents (iconic mech detail!)
        val jawY = headTop + headH * 0.78f
        drawLine(
            darkSeam.copy(alpha = 0.55f),
            Offset(cx - headW * 0.30f, jawY),
            Offset(cx - headW * 0.18f, jawY + headH * 0.07f),
            seamW * 0.7f,
            StrokeCap.Round
        )
        drawLine(
            darkSeam.copy(alpha = 0.55f),
            Offset(cx + headW * 0.30f, jawY),
            Offset(cx + headW * 0.18f, jawY + headH * 0.07f),
            seamW * 0.7f,
            StrokeCap.Round
        )

        // =========================================================================
        // 6. EXPRESSIVE GLOWING CYAN LED EYES, HOLO-BLUSH & HAPPY SMILE!
        // =========================================================================
        val eyeY = headTop + headH * 0.53f
        val eyeX = headW * 0.205f
        val leftEye = Offset(cx - eyeX, eyeY)
        val rightEye = Offset(cx + eyeX, eyeY)

        // Warm rosy holographic cheek glows when happy!
        if (isHappy) {
            drawOval(Color(0xFFFB7185).copy(alpha = 0.52f), Offset(cx - headW * 0.34f, eyeY + h * 0.030f), Size(w * 0.088f, h * 0.042f))
            drawOval(Color(0xFFFB7185).copy(alpha = 0.52f), Offset(cx + headW * 0.34f - w * 0.088f, eyeY + h * 0.030f), Size(w * 0.088f, h * 0.042f))
        }

        // Glowing LED Visor Eyes (super crisp & expressive!)
        when {
            mood == PipMood.CHEER || mood == PipMood.VICTORY -> {
                // Dark inset glow + bright radiant cyan-white happy squinting `^ ^` LED arcs!
                val arcR = w * 0.062f
                drawHappyArcEye(leftEye, arcR * 1.08f, gunmetal)
                drawHappyArcEye(rightEye, arcR * 1.08f, gunmetal)
                drawHappyArcEye(leftEye, arcR, arcCyan)
                drawHappyArcEye(rightEye, arcR, arcCyan)
                drawHappyArcEye(Offset(leftEye.x, leftEye.y - h * 0.002f), arcR * 0.72f, arcHot)
                drawHappyArcEye(Offset(rightEye.x, rightEye.y - h * 0.002f), arcR * 0.72f, arcHot)
            }
            isBlinking -> {
                drawLine(gunmetal, Offset(leftEye.x - w * 0.052f, eyeY), Offset(leftEye.x + w * 0.052f, eyeY), w * 0.032f, StrokeCap.Round)
                drawLine(gunmetal, Offset(rightEye.x - w * 0.052f, eyeY), Offset(rightEye.x + w * 0.052f, eyeY), w * 0.032f, StrokeCap.Round)
                drawLine(arcCyan, Offset(leftEye.x - w * 0.046f, eyeY), Offset(leftEye.x + w * 0.046f, eyeY), w * 0.018f, StrokeCap.Round)
                drawLine(arcCyan, Offset(rightEye.x - w * 0.046f, eyeY), Offset(rightEye.x + w * 0.046f, eyeY), w * 0.018f, StrokeCap.Round)
            }
            mood == PipMood.OOPS -> {
                val r = w * 0.034f
                val oopsCol = Color(0xFFFB7185)
                drawLine(oopsCol, Offset(leftEye.x - r, eyeY - r), Offset(leftEye.x + r, eyeY + r), w * 0.026f, StrokeCap.Round)
                drawLine(oopsCol, Offset(leftEye.x + r, eyeY - r), Offset(leftEye.x - r, eyeY + r), w * 0.026f, StrokeCap.Round)
                drawLine(oopsCol, Offset(rightEye.x - r, eyeY - r), Offset(rightEye.x + r, eyeY + r), w * 0.026f, StrokeCap.Round)
                drawLine(oopsCol, Offset(rightEye.x + r, eyeY - r), Offset(rightEye.x - r, eyeY + r), w * 0.026f, StrokeCap.Round)
            }
            mood == PipMood.FEVER -> {
                // Supercharged glowing cyan star-HUD eyes!
                drawCircle(gunmetal, w * 0.056f, leftEye)
                drawCircle(gunmetal, w * 0.056f, rightEye)
                drawStarSpark(leftEye, w * 0.054f, arcCyan)
                drawStarSpark(rightEye, w * 0.054f, arcCyan)
                drawStarSpark(leftEye, w * 0.030f, Color.White)
                drawStarSpark(rightEye, w * 0.030f, Color.White)
            }
            else -> {
                // Iconic glowing angled heroic visor eye slits (crisp dark bezel + radiant cyan LED!)
                fun drawHeroEyeSlit(center: Offset, isLeft: Boolean) {
                    val dir = if (isLeft) -1f else 1f
                    val slitW = w * 0.112f
                    val slitH = h * 0.052f
                    val eyePath = aeroScratchPathA.apply {
                        rewind()
                        moveTo(center.x - dir * slitW * 0.48f, center.y + slitH * 0.10f)
                        lineTo(center.x + dir * slitW * 0.50f, center.y - slitH * 0.45f)
                        lineTo(center.x + dir * slitW * 0.44f, center.y + slitH * 0.46f)
                        lineTo(center.x - dir * slitW * 0.44f, center.y + slitH * 0.56f)
                        close()
                    }
                    // Subtle outer cyan glow halo
                    drawCircle(
                        brush = Brush.radialGradient(
                            colors = listOf(arcCyan.copy(alpha = 0.42f), Color.Transparent),
                            center = center,
                            radius = slitW * 0.90f
                        ),
                        radius = slitW * 0.90f,
                        center = center
                    )
                    // Dark gunmetal visor recess
                    drawPath(eyePath, gunmetal, style = Stroke((w * 0.024f).coerceAtLeast(1.8f), join = StrokeJoin.Round))
                    // Bright glowing cyan LED fill + hot white center gleam
                    drawPath(eyePath, arcCyan)
                    drawLine(
                        arcHot,
                        Offset(center.x - slitW * 0.28f, center.y + slitH * 0.04f),
                        Offset(center.x + slitW * 0.28f, center.y + slitH * 0.04f),
                        (w * 0.018f).coerceAtLeast(1.2f),
                        StrokeCap.Round
                    )
                }
                drawHeroEyeSlit(leftEye, isLeft = true)
                drawHeroEyeSlit(rightEye, isLeft = false)
            }
        }

        // Expressive Faceplate Smile / Mouth Vent (warm & friendly at rest, beaming joy on tap!)
        val mouthY = headTop + headH * 0.74f
        when {
            isHappy -> {
                // Warm joyful beaming smile right on Aero's gold faceplate!
                val happyArc = aeroScratchPathA.apply {
                    rewind()
                    moveTo(cx - w * 0.072f, mouthY - h * 0.008f)
                    quadraticTo(cx, mouthY + h * 0.056f, cx + w * 0.072f, mouthY - h * 0.008f)
                    close()
                }
                drawPath(happyArc, gunmetal)
                val ledSmile = aeroScratchPathB.apply {
                    rewind()
                    moveTo(cx - w * 0.058f, mouthY - h * 0.002f)
                    quadraticTo(cx, mouthY + h * 0.044f, cx + w * 0.058f, mouthY - h * 0.002f)
                    close()
                }
                drawPath(ledSmile, arcCyan)
                drawPath(happyArc, darkSeam, style = Stroke((w * 0.014f).coerceAtLeast(1.1f), join = StrokeJoin.Round))
            }
            mood == PipMood.OOPS -> {
                drawCircle(gunmetal, w * 0.024f, Offset(cx, mouthY + h * 0.010f))
                drawCircle(Color(0xFFFB7185), w * 0.014f, Offset(cx, mouthY + h * 0.010f))
            }
            else -> {
                // Sleek confident slightly-upturned metallic faceplate smile slit
                val ventSmile = aeroScratchPathA.apply {
                    rewind()
                    moveTo(cx - w * 0.068f, mouthY + h * 0.002f)
                    quadraticTo(cx, mouthY + h * 0.022f, cx + w * 0.068f, mouthY + h * 0.002f)
                }
                drawPath(ventSmile, gunmetal, style = Stroke((w * 0.018f).coerceAtLeast(1.3f), cap = StrokeCap.Round))
            }
        }

        // Translucent Holographic HUD Targeting Ring sweeping beside helmet during tricks!
        if (extraPose > 0.1f) {
            val hudAlpha = (extraPose * 0.65f).coerceIn(0f, 0.65f)
            val hudR = headW * 0.64f
            drawCircle(
                color = arcCyan.copy(alpha = hudAlpha),
                radius = hudR,
                center = Offset(cx, headTop + headH * 0.48f),
                style = Stroke((w * 0.012f).coerceAtLeast(1f))
            )
        }

        // 7. Equippable Hats (including Aero's Exclusive "Holo HUD Crest")
        drawMascotHat(effectiveHat, "mascot_pebble", cx, headTop, headW, eyeY, w, h)
    }
}
