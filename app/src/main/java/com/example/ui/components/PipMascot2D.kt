package com.example.ui.components

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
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
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.delay
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

enum class PipMood {
    IDLE,
    CHEER,
    FOCUSED,
    FEVER,
    OOPS,
    VICTORY
}

data class MascotCoatColors(
    val body: Color,
    val shade: Color,
    val belly: Color,
    val accent: Color
)

fun mascotCoatFor(mascotId: String, colorId: String): MascotCoatColors {
    return when (colorId) {
        "color_sky" -> MascotCoatColors(Color(0xFF38BDF8), Color(0xFF0284C7), Color(0xFFE0F2FE), Color(0xFFFDA4AF))
        "color_peach" -> MascotCoatColors(Color(0xFFFB923C), Color(0xFFEA580C), Color(0xFFFFEDD5), Color(0xFFFCA5A5))
        "color_lavender" -> MascotCoatColors(Color(0xFFA78BFA), Color(0xFF7C3AED), Color(0xFFF3E8FF), Color(0xFFF9A8D4))
        "color_gold" -> MascotCoatColors(Color(0xFFFBBF24), Color(0xFFD97706), Color(0xFFFEF3C7), Color(0xFFFDA4AF))
        "color_midnight" -> MascotCoatColors(Color(0xFF475569), Color(0xFF1E293B), Color(0xFFE2E8F0), Color(0xFF38BDF8))
        else -> when (mascotId) {
            "mascot_mochi" -> MascotCoatColors(Color(0xFFFCE7F3), Color(0xFFF9A8D4), Color(0xFFFFFFFF), Color(0xFFF472B6))
            "mascot_kibo" -> MascotCoatColors(Color(0xFF38BDF8), Color(0xFF0284C7), Color(0xFFF0F9FF), Color(0xFFFBBF24))
            "mascot_pebble" -> MascotCoatColors(Color(0xFFFB923C), Color(0xFFC2410C), Color(0xFFFFF7ED), Color(0xFF3E2723))
            "mascot_bloop" -> MascotCoatColors(Color(0xFFFDA4AF), Color(0xFFF43F5E), Color(0xFFFFF1F2), Color(0xFFE11D48))
            "mascot_astro" -> MascotCoatColors(Color(0xFF818CF8), Color(0xFF4F46E5), Color(0xFFEEF2FF), Color(0xFFFDE047))
            else -> MascotCoatColors(Color(0xFF2ED48F), Color(0xFF15A96C), Color(0xFFECFDF5), Color(0xFFFDA4AF))
        }
    }
}

/**
 * Handcrafted 2D Vector Animated Mascot Studio supporting 6 completely distinct cute characters
 * (Pip Fox, Mochi Bunny, Kibo Owl, Pebble Red Panda, Bloop Axolotl, Astro Star Dragon),
 * live eye blinking, squash-and-stretch breathing, reactive bounce/wobble animations,
 * 11 hats (including mascot-exclusive gear), and 6 live animated Canvas FX effects!
 */
fun mascotTrickLabel(trickNonce: Int, mascotName: String): String {
    val lines = listOf(
        "$mascotName did a Super Leap!",
        "$mascotName nailed a 360° Backflip!",
        "$mascotName is doing the Victory Wiggle!",
        "$mascotName sends you brain-power hearts!",
        "$mascotName hit a Double Turbo Hop!",
        "$mascotName popped a Hyper Spark!"
    )
    return lines[Math.floorMod((trickNonce - 1).coerceAtLeast(0), lines.size)]
}

@Composable
fun MascotAvatar2D(
    mascotId: String = "mascot_pip",
    mood: PipMood = PipMood.IDLE,
    hatId: String = "hat_none",
    colorId: String = "color_default",
    fxId: String = "fx_none",
    size: Dp = 88.dp,
    reactionNonce: Int = 0,
    trickNonce: Int = 0,
    modifier: Modifier = Modifier
) {
    val coat = remember(mascotId, colorId) { mascotCoatFor(mascotId, colorId) }
    val infinite = rememberInfiniteTransition(label = "mascot_life")

    val breathPeriod = when (mood) {
        PipMood.FEVER, PipMood.VICTORY -> 700
        PipMood.CHEER -> 850
        else -> 1650
    }
    val breath by infinite.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(breathPeriod, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "mascot_breath"
    )

    val fxPhase by infinite.animateFloat(
        initialValue = 0f,
        targetValue = (2 * PI).toFloat(),
        animationSpec = infiniteRepeatable(
            animation = tween(2600, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "mascot_fx"
    )

    var isBlinking by remember { mutableStateOf(false) }
    LaunchedEffect(mood) {
        while (true) {
            delay(3200)
            if (mood == PipMood.IDLE || mood == PipMood.FOCUSED) {
                isBlinking = true
                delay(130)
                isBlinking = false
            }
        }
    }

    val jumpAnim = remember { Animatable(0f) }
    val tiltAnim = remember { Animatable(0f) }
    val scalePulse = remember { Animatable(1f) }
    val burstProgress = remember { Animatable(1f) }
    var activeTrickType by remember { mutableStateOf(-1) }

    LaunchedEffect(reactionNonce, mood) {
        if (trickNonce > 0) return@LaunchedEffect
        when (mood) {
            PipMood.CHEER, PipMood.VICTORY, PipMood.FEVER -> {
                jumpAnim.snapTo(0f)
                jumpAnim.animateTo(1f, spring(dampingRatio = 0.42f, stiffness = Spring.StiffnessMedium))
                jumpAnim.animateTo(0f, spring(dampingRatio = 0.65f, stiffness = Spring.StiffnessLow))
            }
            PipMood.OOPS -> {
                tiltAnim.snapTo(0f)
                for (deg in listOf(-9f, 9f, -5f, 4f, 0f)) {
                    tiltAnim.animateTo(deg, tween(52))
                }
            }
            else -> {
                jumpAnim.animateTo(0f, tween(180))
                tiltAnim.animateTo(0f, tween(180))
            }
        }
    }

    // 6 Distinct Interactive Tap Trick Animations!
    LaunchedEffect(trickNonce) {
        if (trickNonce <= 0) return@LaunchedEffect
        val trickType = Math.floorMod(trickNonce - 1, 6)
        activeTrickType = trickType
        burstProgress.snapTo(0f)
        when (trickType) {
            0 -> {
                // Super Jump & Golden Star Burst
                jumpAnim.snapTo(0f)
                scalePulse.snapTo(0.88f)
                scalePulse.animateTo(1.10f, tween(130))
                jumpAnim.animateTo(1.55f, spring(dampingRatio = 0.45f, stiffness = Spring.StiffnessMedium))
                burstProgress.animateTo(1f, tween(420, easing = LinearEasing))
                scalePulse.animateTo(1f, spring(dampingRatio = 0.55f))
                jumpAnim.animateTo(0f, spring(dampingRatio = 0.55f, stiffness = Spring.StiffnessLow))
            }
            1 -> {
                // 360° Backflip Spin!
                jumpAnim.snapTo(0f)
                tiltAnim.snapTo(0f)
                jumpAnim.animateTo(1.25f, tween(160))
                tiltAnim.animateTo(360f, tween(420, easing = FastOutSlowInEasing))
                burstProgress.animateTo(1f, tween(280))
                tiltAnim.snapTo(0f)
                jumpAnim.animateTo(0f, spring(dampingRatio = 0.48f, stiffness = Spring.StiffnessMedium))
            }
            2 -> {
                // Happy Wiggle Dance!
                tiltAnim.snapTo(0f)
                for (deg in listOf(-16f, 16f, -14f, 14f, -8f, 8f, 0f)) {
                    tiltAnim.animateTo(deg, tween(75))
                }
                burstProgress.animateTo(1f, tween(340))
            }
            3 -> {
                // Heart Float & Blush Hop!
                jumpAnim.snapTo(0f)
                scalePulse.animateTo(1.12f, tween(140))
                jumpAnim.animateTo(0.85f, spring(dampingRatio = 0.5f))
                burstProgress.animateTo(1f, tween(620, easing = LinearEasing))
                scalePulse.animateTo(1f, tween(140))
                jumpAnim.animateTo(0f, spring(dampingRatio = 0.6f))
            }
            4 -> {
                // Double Turbo Hop!
                repeat(2) {
                    jumpAnim.animateTo(1.1f, tween(130, easing = FastOutSlowInEasing))
                    jumpAnim.animateTo(0f, tween(130, easing = FastOutSlowInEasing))
                }
                burstProgress.animateTo(1f, tween(320))
            }
            else -> {
                // Elastic Zoom Boing Pop + Ring Burst!
                scalePulse.snapTo(0.76f)
                scalePulse.animateTo(1.22f, spring(dampingRatio = 0.36f, stiffness = Spring.StiffnessMedium))
                burstProgress.animateTo(1f, tween(420, easing = LinearEasing))
                scalePulse.animateTo(1f, spring(dampingRatio = 0.5f))
            }
        }
    }

    val effectiveHat = when {
        mood == PipMood.VICTORY && hatId == "hat_none" -> "hat_crown"
        mood == PipMood.FOCUSED && hatId == "hat_none" -> "hat_visor"
        else -> hatId
    }

    Canvas(
        modifier = modifier
            .size(size)
            .semantics { contentDescription = "Animated 2D mascot $mascotId" }
    ) {
        val w = this.size.width
        val h = this.size.height
        val cx = w * 0.5f

        val idleBob = (breath - 0.5f) * h * 0.03f
        val jumpLift = jumpAnim.value * h * 0.085f
        val dy = idleBob - jumpLift
        val squashX = (1f + (breath - 0.5f) * 0.028f - jumpAnim.value * 0.045f) * scalePulse.value
        val squashY = (1f - (breath - 0.5f) * 0.028f + jumpAnim.value * 0.055f) * scalePulse.value

        // Background FX (Aurora / Orbit back layer)
        drawMascotFxBehind(fxId, cx, h * 0.54f, w, h, fxPhase)

        // Soft ground shadow
        val shadowScale = (1f - jumpAnim.value * 0.22f).coerceIn(0.45f, 1f)
        drawOval(
            color = Color(0xFF0F172A).copy(alpha = 0.11f),
            topLeft = Offset(cx - w * 0.26f * shadowScale, h * 0.87f),
            size = Size(w * 0.52f * shadowScale, h * 0.085f * shadowScale)
        )

        rotate(degrees = tiltAnim.value, pivot = Offset(cx, h * 0.58f)) {
            val bodyW = w * 0.60f * squashX
            val bodyH = h * 0.52f * squashY
            val bodyLeft = cx - bodyW * 0.5f
            val bodyTop = h * 0.35f + dy
            val isTrickExcited = burstProgress.value < 0.98f
            val armRaise = if (mood == PipMood.CHEER || mood == PipMood.VICTORY || mood == PipMood.FEVER || isTrickExcited) -34f else (breath * 10f)

            // 1. Species-specific silhouette features behind body (Ears, Gills, Wings, Horns!)
            when (mascotId) {
                "mascot_mochi" -> {
                    // Tall adorable floppy-tip bunny ears!
                    val earWiggle = (breath - 0.5f) * 7f
                    rotate(-12f - earWiggle, pivot = Offset(cx - bodyW * 0.22f, bodyTop + h * 0.04f)) {
                        drawRoundRect(
                            color = coat.body,
                            topLeft = Offset(cx - bodyW * 0.34f, bodyTop - h * 0.27f),
                            size = Size(w * 0.145f, h * 0.34f),
                            cornerRadius = CornerRadius(w * 0.08f, w * 0.08f)
                        )
                        drawRoundRect(
                            color = coat.accent.copy(alpha = 0.45f),
                            topLeft = Offset(cx - bodyW * 0.305f, bodyTop - h * 0.22f),
                            size = Size(w * 0.075f, h * 0.24f),
                            cornerRadius = CornerRadius(w * 0.04f, w * 0.04f)
                        )
                    }
                    rotate(14f + earWiggle, pivot = Offset(cx + bodyW * 0.22f, bodyTop + h * 0.04f)) {
                        drawRoundRect(
                            color = coat.body,
                            topLeft = Offset(cx + bodyW * 0.195f, bodyTop - h * 0.27f),
                            size = Size(w * 0.145f, h * 0.34f),
                            cornerRadius = CornerRadius(w * 0.08f, w * 0.08f)
                        )
                        drawRoundRect(
                            color = coat.accent.copy(alpha = 0.45f),
                            topLeft = Offset(cx + bodyW * 0.23f, bodyTop - h * 0.22f),
                            size = Size(w * 0.075f, h * 0.24f),
                            cornerRadius = CornerRadius(w * 0.04f, w * 0.04f)
                        )
                    }
                }
                "mascot_kibo" -> {
                    // Fluffy owl ear tufts
                    drawPointedEar(
                        Offset(cx - bodyW * 0.38f, bodyTop - h * 0.09f),
                        Offset(cx - bodyW * 0.46f, bodyTop + bodyH * 0.16f),
                        Offset(cx - bodyW * 0.14f, bodyTop + bodyH * 0.05f),
                        coat.shade, coat.body
                    )
                    drawPointedEar(
                        Offset(cx + bodyW * 0.38f, bodyTop - h * 0.09f),
                        Offset(cx + bodyW * 0.14f, bodyTop + bodyH * 0.05f),
                        Offset(cx + bodyW * 0.46f, bodyTop + bodyH * 0.16f),
                        coat.shade, coat.body
                    )
                }
                "mascot_pebble" -> {
                    // Cute round bear / red panda ears with cream rims
                    drawCircle(coat.body, w * 0.115f, Offset(cx - bodyW * 0.34f, bodyTop + h * 0.02f))
                    drawCircle(coat.belly, w * 0.068f, Offset(cx - bodyW * 0.34f, bodyTop + h * 0.02f))
                    drawCircle(coat.body, w * 0.115f, Offset(cx + bodyW * 0.34f, bodyTop + h * 0.02f))
                    drawCircle(coat.belly, w * 0.068f, Offset(cx + bodyW * 0.34f, bodyTop + h * 0.02f))
                }
                "mascot_bloop" -> {
                    // Adorable 3 frilly coral axolotl gills on each side!
                    val gillSway = (breath - 0.5f) * 8f
                    val gillAngles = listOf(-26f, 0f, 26f)
                    gillAngles.forEachIndexed { idx, baseAngle ->
                        val gy = bodyTop + bodyH * (0.24f + idx * 0.14f)
                        rotate(baseAngle - gillSway, pivot = Offset(bodyLeft + w * 0.04f, gy)) {
                            drawRoundRect(
                                color = coat.accent,
                                topLeft = Offset(bodyLeft - w * 0.14f, gy - h * 0.032f),
                                size = Size(w * 0.18f, h * 0.064f),
                                cornerRadius = CornerRadius(h * 0.032f, h * 0.032f)
                            )
                        }
                        rotate(-baseAngle + gillSway, pivot = Offset(bodyLeft + bodyW - w * 0.04f, gy)) {
                            drawRoundRect(
                                color = coat.accent,
                                topLeft = Offset(bodyLeft + bodyW - w * 0.04f, gy - h * 0.032f),
                                size = Size(w * 0.18f, h * 0.064f),
                                cornerRadius = CornerRadius(h * 0.032f, h * 0.032f)
                            )
                        }
                    }
                }
                "mascot_astro" -> {
                    // Cute star dragon horns + fluttering mini wings!
                    val wingFlap = (breath - 0.5f) * 18f
                    rotate(-18f - wingFlap, pivot = Offset(bodyLeft + w * 0.06f, bodyTop + bodyH * 0.45f)) {
                        drawOval(
                            color = coat.shade,
                            topLeft = Offset(bodyLeft - w * 0.15f, bodyTop + bodyH * 0.25f),
                            size = Size(w * 0.21f, h * 0.17f)
                        )
                    }
                    rotate(18f + wingFlap, pivot = Offset(bodyLeft + bodyW - w * 0.06f, bodyTop + bodyH * 0.45f)) {
                        drawOval(
                            color = coat.shade,
                            topLeft = Offset(bodyLeft + bodyW - w * 0.06f, bodyTop + bodyH * 0.25f),
                            size = Size(w * 0.21f, h * 0.17f)
                        )
                    }
                    drawPointedEar(
                        Offset(cx - bodyW * 0.28f, bodyTop - h * 0.13f),
                        Offset(cx - bodyW * 0.36f, bodyTop + h * 0.05f),
                        Offset(cx - bodyW * 0.14f, bodyTop + h * 0.02f),
                        Color(0xFFFDE047), Color(0xFFFEF08A)
                    )
                    drawPointedEar(
                        Offset(cx + bodyW * 0.28f, bodyTop - h * 0.13f),
                        Offset(cx + bodyW * 0.14f, bodyTop + h * 0.02f),
                        Offset(cx + bodyW * 0.36f, bodyTop + h * 0.05f),
                        Color(0xFFFDE047), Color(0xFFFEF08A)
                    )
                }
                else -> {
                    // Pip Spark Fox ears
                    drawPointedEar(
                        Offset(cx - bodyW * 0.34f, bodyTop - h * 0.13f),
                        Offset(cx - bodyW * 0.46f, bodyTop + bodyH * 0.22f),
                        Offset(cx - bodyW * 0.11f, bodyTop + bodyH * 0.08f),
                        coat.body, coat.accent
                    )
                    drawPointedEar(
                        Offset(cx + bodyW * 0.34f, bodyTop - h * 0.13f),
                        Offset(cx + bodyW * 0.11f, bodyTop + bodyH * 0.08f),
                        Offset(cx + bodyW * 0.46f, bodyTop + bodyH * 0.22f),
                        coat.body, coat.accent
                    )
                }
            }

            // 2. Side Paws / Wings
            val pawColor = if (mascotId == "mascot_pebble") Color(0xFF3E2723) else coat.shade
            rotate(degrees = -22f - armRaise, pivot = Offset(bodyLeft + w * 0.03f, bodyTop + bodyH * 0.54f)) {
                drawRoundRect(
                    color = pawColor,
                    topLeft = Offset(bodyLeft - w * 0.07f, bodyTop + bodyH * 0.44f),
                    size = Size(w * 0.125f, h * 0.155f),
                    cornerRadius = CornerRadius(w * 0.07f, w * 0.07f)
                )
            }
            rotate(degrees = 22f + armRaise, pivot = Offset(bodyLeft + bodyW - w * 0.03f, bodyTop + bodyH * 0.54f)) {
                drawRoundRect(
                    color = pawColor,
                    topLeft = Offset(bodyLeft + bodyW - w * 0.055f, bodyTop + bodyH * 0.44f),
                    size = Size(w * 0.125f, h * 0.155f),
                    cornerRadius = CornerRadius(w * 0.07f, w * 0.07f)
                )
            }

            // 3. Little Feet
            val footColor = when (mascotId) {
                "mascot_kibo" -> Color(0xFFF59E0B)
                "mascot_pebble" -> Color(0xFF3E2723)
                else -> coat.shade
            }
            val footY = bodyTop + bodyH - h * 0.05f
            drawOval(footColor, Offset(cx - bodyW * 0.27f, footY), Size(bodyW * 0.20f, h * 0.09f))
            drawOval(footColor, Offset(cx + bodyW * 0.07f, footY), Size(bodyW * 0.20f, h * 0.09f))

            // 4. Main Chubby Rounded 2D Body
            drawRoundRect(
                color = coat.shade,
                topLeft = Offset(bodyLeft, bodyTop + h * 0.025f),
                size = Size(bodyW, bodyH),
                cornerRadius = CornerRadius(bodyW * 0.47f, bodyH * 0.47f)
            )
            drawRoundRect(
                color = coat.body,
                topLeft = Offset(bodyLeft, bodyTop),
                size = Size(bodyW, bodyH * 0.96f),
                cornerRadius = CornerRadius(bodyW * 0.47f, bodyH * 0.47f)
            )

            // 5. Belly Patch & Species Face Accents
            drawOval(
                color = coat.belly,
                topLeft = Offset(cx - bodyW * 0.30f, bodyTop + bodyH * 0.50f),
                size = Size(bodyW * 0.60f, bodyH * 0.40f)
            )

            val eyeY = bodyTop + bodyH * 0.40f
            val eyeSpacing = bodyW * 0.22f

            if (mascotId == "mascot_kibo") {
                // Big cozy owl eye discs
                drawCircle(coat.belly, w * 0.115f, Offset(cx - eyeSpacing, eyeY))
                drawCircle(coat.belly, w * 0.115f, Offset(cx + eyeSpacing, eyeY))
            } else if (mascotId == "mascot_pebble") {
                // Red panda white cheek fur patches
                drawOval(coat.belly, Offset(cx - eyeSpacing - w * 0.09f, eyeY + h * 0.03f), Size(w * 0.17f, h * 0.11f))
                drawOval(coat.belly, Offset(cx + eyeSpacing - w * 0.08f, eyeY + h * 0.03f), Size(w * 0.17f, h * 0.11f))
            } else if (mascotId == "mascot_astro") {
                // Cute golden crescent / star forehead emblem
                drawStarSpark(Offset(cx, bodyTop + bodyH * 0.19f), w * 0.045f, Color(0xFFFDE047))
            }

            // 6. Rosy Cheeks
            val cheekColor = if (mood == PipMood.FEVER) Color(0xFFFB7185).copy(alpha = 0.72f)
            else Color(0xFFFDA4AF).copy(alpha = 0.65f)
            drawOval(cheekColor, Offset(cx - eyeSpacing - w * 0.09f, eyeY + h * 0.055f), Size(w * 0.11f, h * 0.055f))
            drawOval(cheekColor, Offset(cx + eyeSpacing - w * 0.02f, eyeY + h * 0.055f), Size(w * 0.11f, h * 0.055f))

            // 7. Expressive Animated Eyes
            val inkColor = Color(0xFF1A202C)
            val leftEye = Offset(cx - eyeSpacing, eyeY)
            val rightEye = Offset(cx + eyeSpacing, eyeY)

            when {
                mood == PipMood.CHEER || mood == PipMood.VICTORY -> {
                    drawHappyArcEye(leftEye, w * 0.065f, inkColor)
                    drawHappyArcEye(rightEye, w * 0.065f, inkColor)
                }
                isBlinking -> {
                    drawLine(inkColor, Offset(leftEye.x - w * 0.05f, leftEye.y), Offset(leftEye.x + w * 0.05f, leftEye.y), w * 0.035f, StrokeCap.Round)
                    drawLine(inkColor, Offset(rightEye.x - w * 0.05f, rightEye.y), Offset(rightEye.x + w * 0.05f, rightEye.y), w * 0.035f, StrokeCap.Round)
                }
                else -> {
                    val eyeR = if (mood == PipMood.OOPS) w * 0.063f else w * 0.057f
                    drawCircle(inkColor, eyeR, leftEye)
                    drawCircle(inkColor, eyeR, rightEye)
                    if (mood == PipMood.FEVER) {
                        drawStarSpark(leftEye, eyeR * 0.72f, Color(0xFFFDE047))
                        drawStarSpark(rightEye, eyeR * 0.72f, Color(0xFFFDE047))
                    } else {
                        drawCircle(Color.White, eyeR * 0.36f, Offset(leftEye.x - eyeR * 0.28f, leftEye.y - eyeR * 0.28f))
                        drawCircle(Color.White, eyeR * 0.18f, Offset(leftEye.x + eyeR * 0.28f, leftEye.y + eyeR * 0.25f))
                        drawCircle(Color.White, eyeR * 0.36f, Offset(rightEye.x - eyeR * 0.28f, rightEye.y - eyeR * 0.28f))
                        drawCircle(Color.White, eyeR * 0.18f, Offset(rightEye.x + eyeR * 0.28f, rightEye.y + eyeR * 0.25f))
                    }
                }
            }

            // 8. Species Nose/Beak & Mouth
            val mouthY = eyeY + h * 0.072f
            if (mascotId == "mascot_kibo") {
                // Cute golden owl beak
                val beak = Path().apply {
                    moveTo(cx - w * 0.048f, eyeY + h * 0.032f)
                    lineTo(cx + w * 0.048f, eyeY + h * 0.032f)
                    lineTo(cx, eyeY + h * 0.105f)
                    close()
                }
                drawPath(beak, Color(0xFFF59E0B))
            } else {
                if (mascotId == "mascot_mochi" || mascotId == "mascot_pebble") {
                    val noseColor = if (mascotId == "mascot_mochi") Color(0xFFF472B6) else Color(0xFF3E2723)
                    drawOval(noseColor, Offset(cx - w * 0.025f, eyeY + h * 0.03f), Size(w * 0.05f, h * 0.03f))
                }
                when (mood) {
                    PipMood.OOPS -> {
                        drawCircle(inkColor, w * 0.033f, Offset(cx, mouthY + h * 0.01f), style = Stroke(w * 0.025f))
                        val drop = Path().apply {
                            moveTo(cx + bodyW * 0.38f, bodyTop + bodyH * 0.15f)
                            quadraticTo(cx + bodyW * 0.46f, bodyTop + bodyH * 0.27f, cx + bodyW * 0.38f, bodyTop + bodyH * 0.30f)
                            quadraticTo(cx + bodyW * 0.30f, bodyTop + bodyH * 0.27f, cx + bodyW * 0.38f, bodyTop + bodyH * 0.15f)
                            close()
                        }
                        drawPath(drop, Color(0xFF38BDF8))
                    }
                    PipMood.CHEER, PipMood.VICTORY, PipMood.FEVER -> {
                        val smile = Path().apply {
                            moveTo(cx - w * 0.065f, mouthY - h * 0.004f)
                            quadraticTo(cx, mouthY + h * 0.09f, cx + w * 0.065f, mouthY - h * 0.004f)
                            close()
                        }
                        drawPath(smile, inkColor)
                        drawOval(Color(0xFFFB7185), Offset(cx - w * 0.03f, mouthY + h * 0.02f), Size(w * 0.06f, h * 0.03f))
                    }
                    else -> {
                        val widthFactor = if (mascotId == "mascot_bloop") 0.082f else 0.054f
                        val smile = Path().apply {
                            moveTo(cx - w * widthFactor, mouthY)
                            quadraticTo(cx, mouthY + h * 0.055f, cx + w * widthFactor, mouthY)
                        }
                        drawPath(smile, inkColor, style = Stroke(w * 0.03f, cap = StrokeCap.Round))
                    }
                }
            }

            // 9. Equippable 2D Hats (Universal + Mascot Exclusives!)
            drawMascotHat(effectiveHat, mascotId, cx, bodyTop, bodyW, eyeY, w, h)
        }

        // 10. Foreground Live Animated FX & Reaction Sparkles!
        drawMascotFxFront(fxId, mood, cx, h * 0.52f, w, h, fxPhase)

        // 11. Interactive Tap Trick Particle Bursts (Stars, Hearts, Shockwave Ring!)
        val bp = burstProgress.value
        if (bp < 0.99f && activeTrickType >= 0) {
            val alpha = (1f - bp).coerceIn(0f, 1f)
            when (activeTrickType) {
                3 -> {
                    // Floating pastel pink hearts!
                    val heartCol = Color(0xFFFB7185).copy(alpha = alpha)
                    listOf(-0.22f to 0.0f, 0.0f to -0.10f, 0.22f to 0.04f).forEach { (dxF, dyF) ->
                        val hx = cx + w * dxF * (0.7f + bp * 0.6f)
                        val hy = h * (0.34f + dyF - bp * 0.26f)
                        val hr = w * 0.045f * (0.8f + bp * 0.35f)
                        drawCircle(heartCol, hr, Offset(hx - hr * 0.55f, hy))
                        drawCircle(heartCol, hr, Offset(hx + hr * 0.55f, hy))
                        val hp = Path().apply {
                            moveTo(hx - hr * 1.45f, hy + hr * 0.3f)
                            lineTo(hx, hy + hr * 1.85f)
                            lineTo(hx + hr * 1.45f, hy + hr * 0.3f)
                            close()
                        }
                        drawPath(hp, heartCol)
                    }
                }
                5 -> {
                    // Expanding electric cyan shockwave ring!
                    drawCircle(
                        color = Color(0xFF38BDF8).copy(alpha = alpha * 0.85f),
                        radius = w * (0.20f + bp * 0.32f),
                        center = Offset(cx, h * 0.54f),
                        style = Stroke(width = w * 0.035f * alpha)
                    )
                }
                else -> {
                    // Radial star & spark burst!
                    val starColors = listOf(Color(0xFFFBBF24), Color(0xFF38BDF8), Color(0xFF22C977), Color(0xFFEC4899))
                    for (i in 0 until 6) {
                        val angle = (i / 6.0) * 2.0 * PI + 0.3
                        val dist = w * (0.18f + bp * 0.30f)
                        val sx = cx + (cos(angle) * dist).toFloat()
                        val sy = h * 0.45f + (sin(angle) * dist * 0.85f).toFloat()
                        drawStarSpark(Offset(sx, sy), w * 0.052f * alpha, starColors[i % starColors.size].copy(alpha = alpha))
                    }
                }
            }
        }
    }
}

/** Backwards-compatible wrapper for Pip */
@Composable
fun PipMascot2D(
    mood: PipMood = PipMood.IDLE,
    hatId: String = "hat_none",
    colorId: String = "color_default",
    mascotId: String = "mascot_pip",
    fxId: String = "fx_none",
    size: Dp = 88.dp,
    reactionNonce: Int = 0,
    modifier: Modifier = Modifier
) {
    MascotAvatar2D(
        mascotId = mascotId,
        mood = mood,
        hatId = hatId,
        colorId = colorId,
        fxId = fxId,
        size = size,
        reactionNonce = reactionNonce,
        modifier = modifier
    )
}

private fun DrawScope.drawMascotFxBehind(
    fxId: String,
    cx: Float,
    cy: Float,
    w: Float,
    h: Float,
    phase: Float
) {
    when (fxId) {
        "fx_aurora" -> {
            rotate(degrees = (phase * 180f / PI).toFloat(), pivot = Offset(cx, cy)) {
                drawCircle(
                    brush = Brush.sweepGradient(
                        listOf(
                            Color(0xFF38BDF8).copy(alpha = 0.45f),
                            Color(0xFFEC4899).copy(alpha = 0.45f),
                            Color(0xFFFBBF24).copy(alpha = 0.45f),
                            Color(0xFF18B86A).copy(alpha = 0.45f),
                            Color(0xFF38BDF8).copy(alpha = 0.45f)
                        )
                    ),
                    radius = w * 0.44f,
                    center = Offset(cx, cy),
                    style = Stroke(width = w * 0.045f)
                )
            }
        }
        "fx_orbit" -> {
            drawOval(
                color = Color(0xFF6366F1).copy(alpha = 0.2f),
                topLeft = Offset(cx - w * 0.44f, cy - h * 0.14f),
                size = Size(w * 0.88f, h * 0.28f),
                style = Stroke(width = w * 0.018f)
            )
        }
    }
}

private fun DrawScope.drawMascotFxFront(
    fxId: String,
    mood: PipMood,
    cx: Float,
    cy: Float,
    w: Float,
    h: Float,
    phase: Float
) {
    val s1 = 0.65f + 0.35f * sin(phase)
    val s2 = 0.65f + 0.35f * cos(phase)

    when (fxId) {
        "fx_sparkles" -> {
            drawStarSpark(Offset(w * 0.14f, h * 0.24f), w * 0.055f * s1, Color(0xFFF59E0B))
            drawStarSpark(Offset(w * 0.86f, h * 0.22f), w * 0.048f * s2, Color(0xFF38BDF8))
            drawStarSpark(Offset(w * 0.88f, h * 0.66f), w * 0.042f * s1, Color(0xFFEC4899))
            drawStarSpark(Offset(w * 0.12f, h * 0.68f), w * 0.038f * s2, Color(0xFF18B86A))
        }
        "fx_bubbles" -> {
            val t1 = ((phase / (2 * PI)).toFloat()) % 1f
            val t2 = (t1 + 0.5f) % 1f
            val t3 = (t1 + 0.25f) % 1f
            listOf(
                Triple(w * 0.14f, h * (0.82f - t1 * 0.68f), w * 0.052f),
                Triple(w * 0.86f, h * (0.80f - t2 * 0.68f), w * 0.044f),
                Triple(w * 0.22f, h * (0.86f - t3 * 0.68f), w * 0.034f)
            ).forEach { (bx, by, br) ->
                drawCircle(Color(0xFF38BDF8).copy(alpha = 0.22f), br, Offset(bx, by))
                drawCircle(Color(0xFF38BDF8).copy(alpha = 0.65f), br, Offset(bx, by), style = Stroke(w * 0.014f))
                drawCircle(Color.White.copy(alpha = 0.85f), br * 0.28f, Offset(bx - br * 0.3f, by - br * 0.3f))
            }
        }
        "fx_orbit" -> {
            val ox1 = cx + cos(phase) * w * 0.43f
            val oy1 = cy + sin(phase) * h * 0.13f
            val ox2 = cx + cos(phase + PI).toFloat() * w * 0.43f
            val oy2 = cy + sin(phase + PI).toFloat() * h * 0.13f
            drawCircle(Color(0xFF6366F1), w * 0.048f, Offset(ox1, oy1))
            drawStarSpark(Offset(ox2, oy2), w * 0.058f, Color(0xFFF59E0B))
        }
        "fx_lightning" -> {
            val lx1 = cx + cos(phase * 1.4f) * w * 0.41f
            val ly1 = cy + sin(phase * 1.4f) * h * 0.32f
            val lx2 = cx + cos(phase * 1.4f + PI).toFloat() * w * 0.41f
            val ly2 = cy + sin(phase * 1.4f + PI).toFloat() * h * 0.32f
            drawMiniBolt(Offset(lx1, ly1), w * 0.06f, Color(0xFFFBBF24))
            drawMiniBolt(Offset(lx2, ly2), w * 0.055f, Color(0xFF18B86A))
        }
        "fx_aurora" -> {
            drawStarSpark(Offset(w * 0.14f, h * 0.20f), w * 0.052f * s1, Color(0xFFEC4899))
            drawStarSpark(Offset(w * 0.86f, h * 0.22f), w * 0.052f * s2, Color(0xFF38BDF8))
        }
    }

    // Extra celebration sparkles on Cheer/Fever/Victory
    if (mood == PipMood.CHEER || mood == PipMood.FEVER || mood == PipMood.VICTORY) {
        drawStarSpark(Offset(w * 0.14f, h * 0.22f), w * 0.052f * s1, Color(0xFFF59E0B))
        drawStarSpark(Offset(w * 0.86f, h * 0.18f), w * 0.048f * s2, Color(0xFF38BDF8))
    }
}

private fun DrawScope.drawMiniBolt(center: Offset, r: Float, color: Color) {
    val p = Path().apply {
        moveTo(center.x + r * 0.2f, center.y - r)
        lineTo(center.x - r * 0.55f, center.y + r * 0.05f)
        lineTo(center.x, center.y + r * 0.05f)
        lineTo(center.x - r * 0.2f, center.y + r)
        lineTo(center.x + r * 0.55f, center.y - r * 0.05f)
        lineTo(center.x, center.y - r * 0.05f)
        close()
    }
    drawPath(p, color)
}

private fun DrawScope.drawPointedEar(
    tip: Offset,
    baseLeft: Offset,
    baseRight: Offset,
    outerColor: Color,
    innerColor: Color
) {
    val outer = Path().apply {
        moveTo(baseLeft.x, baseLeft.y)
        quadraticTo(tip.x - (baseRight.x - baseLeft.x) * 0.12f, tip.y, tip.x, tip.y)
        quadraticTo(tip.x + (baseRight.x - baseLeft.x) * 0.18f, tip.y, baseRight.x, baseRight.y)
        close()
    }
    drawPath(outer, outerColor)

    val center = Offset((tip.x + baseLeft.x + baseRight.x) / 3f, (tip.y + baseLeft.y + baseRight.y) / 3f)
    fun lerp(a: Offset, b: Offset, t: Float) = Offset(a.x + (b.x - a.x) * t, a.y + (b.y - a.y) * t)
    val inner = Path().apply {
        moveTo(lerp(center, baseLeft, 0.55f).x, lerp(center, baseLeft, 0.55f).y)
        lineTo(lerp(center, tip, 0.62f).x, lerp(center, tip, 0.62f).y)
        lineTo(lerp(center, baseRight, 0.55f).x, lerp(center, baseRight, 0.55f).y)
        close()
    }
    drawPath(inner, innerColor)
}

private fun DrawScope.drawHappyArcEye(center: Offset, radius: Float, color: Color) {
    val path = Path().apply {
        moveTo(center.x - radius, center.y + radius * 0.25f)
        quadraticTo(center.x, center.y - radius * 0.95f, center.x + radius, center.y + radius * 0.25f)
    }
    drawPath(path, color, style = Stroke(radius * 0.52f, cap = StrokeCap.Round, join = StrokeJoin.Round))
}

private fun DrawScope.drawStarSpark(center: Offset, r: Float, color: Color) {
    val path = Path().apply {
        moveTo(center.x, center.y - r)
        quadraticTo(center.x, center.y, center.x + r, center.y)
        quadraticTo(center.x, center.y, center.x, center.y + r)
        quadraticTo(center.x, center.y, center.x - r, center.y)
        quadraticTo(center.x, center.y, center.x, center.y - r)
        close()
    }
    drawPath(path, color)
}

private fun DrawScope.drawMascotHat(
    hatId: String,
    mascotId: String,
    cx: Float,
    headTop: Float,
    bodyW: Float,
    eyeY: Float,
    w: Float,
    h: Float
) {
    when (hatId) {
        "hat_crown", "hat_astro_supernova" -> {
            val isSuper = hatId == "hat_astro_supernova"
            val primary = if (isSuper) Color(0xFF7C3AED) else Color(0xFFFBBF24)
            val rim = if (isSuper) Color(0xFFFDE047) else Color(0xFFF59E0B)
            val cw = bodyW * 0.54f
            val ch = h * 0.19f
            val baseY = headTop + h * 0.04f
            val crownPath = Path().apply {
                moveTo(cx - cw * 0.45f, baseY)
                lineTo(cx - cw * 0.52f, baseY - ch * 0.85f)
                lineTo(cx - cw * 0.18f, baseY - ch * 0.42f)
                lineTo(cx, baseY - ch * 1.12f)
                lineTo(cx + cw * 0.18f, baseY - ch * 0.42f)
                lineTo(cx + cw * 0.52f, baseY - ch * 0.85f)
                lineTo(cx + cw * 0.45f, baseY)
                close()
            }
            drawPath(crownPath, primary)
            drawRoundRect(rim, Offset(cx - cw * 0.46f, baseY - h * 0.03f), Size(cw * 0.92f, h * 0.045f), CornerRadius(h * 0.02f, h * 0.02f))
            if (isSuper) {
                drawStarSpark(Offset(cx, baseY - ch * 0.42f), w * 0.035f, Color(0xFFFDE047))
            } else {
                drawCircle(Color(0xFFEF4444), w * 0.022f, Offset(cx, baseY - ch * 0.34f))
                drawCircle(Color(0xFF38BDF8), w * 0.017f, Offset(cx - cw * 0.25f, baseY - ch * 0.26f))
                drawCircle(Color(0xFF38BDF8), w * 0.017f, Offset(cx + cw * 0.25f, baseY - ch * 0.26f))
            }
        }
        "hat_visor" -> {
            val vw = bodyW * 0.84f
            val vh = h * 0.15f
            drawRoundRect(Color(0xFF0EA5E9).copy(alpha = 0.82f), Offset(cx - vw * 0.5f, eyeY - vh * 0.52f), Size(vw, vh), CornerRadius(vh * 0.45f, vh * 0.45f))
            drawRoundRect(Color(0xFF0369A1), Offset(cx - vw * 0.5f, eyeY - vh * 0.52f), Size(vw, vh), CornerRadius(vh * 0.45f, vh * 0.45f), style = Stroke(w * 0.025f))
            drawLine(Color.White.copy(alpha = 0.65f), Offset(cx - vw * 0.3f, eyeY - vh * 0.25f), Offset(cx - vw * 0.14f, eyeY + vh * 0.22f), w * 0.03f, StrokeCap.Round)
        }
        "hat_beanie" -> {
            val bw = bodyW * 0.72f
            val bh = h * 0.21f
            drawOval(Color(0xFFF43F5E), Offset(cx - bw * 0.5f, headTop - bh * 0.52f), Size(bw, bh))
            drawRoundRect(Color(0xFFE11D48), Offset(cx - bw * 0.53f, headTop - h * 0.015f), Size(bw * 1.06f, h * 0.07f), CornerRadius(h * 0.035f, h * 0.035f))
            drawCircle(Color(0xFFFFE4E6), w * 0.055f, Offset(cx, headTop - bh * 0.58f))
        }
        "hat_headphones" -> {
            val bandPath = Path().apply {
                moveTo(cx - bodyW * 0.50f, eyeY - h * 0.02f)
                cubicTo(cx - bodyW * 0.52f, headTop - h * 0.14f, cx + bodyW * 0.52f, headTop - h * 0.14f, cx + bodyW * 0.50f, eyeY - h * 0.02f)
            }
            drawPath(bandPath, Color(0xFF4F46E5), style = Stroke(w * 0.048f, cap = StrokeCap.Round))
            drawRoundRect(Color(0xFF6366F1), Offset(cx - bodyW * 0.58f, eyeY - h * 0.07f), Size(w * 0.10f, h * 0.17f), CornerRadius(w * 0.05f, w * 0.05f))
            drawRoundRect(Color(0xFF6366F1), Offset(cx + bodyW * 0.48f, eyeY - h * 0.07f), Size(w * 0.10f, h * 0.17f), CornerRadius(w * 0.05f, w * 0.05f))
        }
        "hat_halo" -> {
            drawOval(Color(0xFFFBBF24), Offset(cx - bodyW * 0.34f, headTop - h * 0.15f), Size(bodyW * 0.68f, h * 0.09f), style = Stroke(w * 0.042f))
        }
        "hat_mochi_bow" -> {
            val by = headTop + h * 0.01f
            drawOval(Color(0xFFEC4899), Offset(cx - w * 0.14f, by - h * 0.06f), Size(w * 0.13f, h * 0.10f))
            drawOval(Color(0xFFEC4899), Offset(cx + w * 0.01f, by - h * 0.06f), Size(w * 0.13f, h * 0.10f))
            drawCircle(Color(0xFFFCE7F3), w * 0.036f, Offset(cx, by - h * 0.01f))
        }
        "hat_kibo_wizard" -> {
            val brimY = headTop + h * 0.02f
            drawOval(Color(0xFF4338CA), Offset(cx - bodyW * 0.44f, brimY - h * 0.04f), Size(bodyW * 0.88f, h * 0.09f))
            val cone = Path().apply {
                moveTo(cx - bodyW * 0.28f, brimY)
                lineTo(cx + w * 0.04f, headTop - h * 0.25f)
                lineTo(cx + bodyW * 0.28f, brimY)
                close()
            }
            drawPath(cone, Color(0xFF4F46E5))
            drawStarSpark(Offset(cx, headTop - h * 0.08f), w * 0.04f, Color(0xFFFDE047))
        }
        "hat_pebble_chef" -> {
            val baseY = headTop + h * 0.01f
            drawCircle(Color.White, w * 0.105f, Offset(cx - w * 0.09f, baseY - h * 0.11f))
            drawCircle(Color.White, w * 0.115f, Offset(cx, baseY - h * 0.14f))
            drawCircle(Color.White, w * 0.105f, Offset(cx + w * 0.09f, baseY - h * 0.11f))
            drawRoundRect(Color(0xFFF1F5F9), Offset(cx - bodyW * 0.30f, baseY - h * 0.06f), Size(bodyW * 0.60f, h * 0.09f), CornerRadius(w * 0.03f, w * 0.03f))
        }
        "hat_bloop_tiara" -> {
            val ty = headTop + h * 0.03f
            val tiara = Path().apply {
                moveTo(cx - bodyW * 0.28f, ty)
                quadraticTo(cx, ty - h * 0.15f, cx + bodyW * 0.28f, ty)
            }
            drawPath(tiara, Color(0xFFF59E0B), style = Stroke(w * 0.036f, cap = StrokeCap.Round))
            drawCircle(Color.White, w * 0.034f, Offset(cx, ty - h * 0.085f))
            drawCircle(Color(0xFFFDA4AF), w * 0.022f, Offset(cx - bodyW * 0.16f, ty - h * 0.045f))
            drawCircle(Color(0xFFFDA4AF), w * 0.022f, Offset(cx + bodyW * 0.16f, ty - h * 0.045f))
        }
        else -> {
            if (mascotId == "mascot_pip") {
                drawMiniBolt(Offset(cx + w * 0.01f, headTop - h * 0.06f), w * 0.065f, Color(0xFFFBBF24))
            }
        }
    }
}

/**
 * Clean flat 2D vector robot avatar for Bot Arena opponents.
 */
@Composable
fun BotAvatar2D(
    accentColor: Color,
    variantIndex: Int,
    size: Dp = 54.dp,
    modifier: Modifier = Modifier
) {
    Canvas(
        modifier = modifier
            .size(size)
            .semantics { contentDescription = "AI Bot avatar" }
    ) {
        val w = this.size.width
        val h = this.size.height
        val cx = w * 0.5f

        drawLine(accentColor, Offset(cx, h * 0.24f), Offset(cx, h * 0.10f), w * 0.06f, StrokeCap.Round)
        drawCircle(accentColor, w * 0.075f, Offset(cx, h * 0.09f))

        drawRoundRect(accentColor.copy(alpha = 0.16f), Offset(w * 0.12f, h * 0.22f), Size(w * 0.76f, h * 0.68f), CornerRadius(w * 0.22f, w * 0.22f))
        drawRoundRect(accentColor, Offset(w * 0.12f, h * 0.22f), Size(w * 0.76f, h * 0.68f), CornerRadius(w * 0.22f, w * 0.22f), style = Stroke(w * 0.055f))
        drawRoundRect(Color(0xFF181E2C), Offset(w * 0.22f, h * 0.36f), Size(w * 0.56f, h * 0.30f), CornerRadius(w * 0.12f, w * 0.12f))

        val eyeY = h * 0.51f
        when (variantIndex % 3) {
            0 -> {
                drawCircle(accentColor, w * 0.065f, Offset(cx - w * 0.12f, eyeY))
                drawCircle(accentColor, w * 0.065f, Offset(cx + w * 0.12f, eyeY))
            }
            1 -> {
                drawRoundRect(accentColor, Offset(cx - w * 0.18f, eyeY - h * 0.045f), Size(w * 0.12f, h * 0.09f), CornerRadius(w * 0.04f, w * 0.04f))
                drawRoundRect(accentColor, Offset(cx + w * 0.06f, eyeY - h * 0.045f), Size(w * 0.12f, h * 0.09f), CornerRadius(w * 0.04f, w * 0.04f))
            }
            else -> {
                drawHappyArcEye(Offset(cx - w * 0.12f, eyeY + h * 0.01f), w * 0.068f, accentColor)
                drawHappyArcEye(Offset(cx + w * 0.12f, eyeY + h * 0.01f), w * 0.068f, accentColor)
            }
        }
        drawLine(accentColor, Offset(cx - w * 0.10f, h * 0.77f), Offset(cx + w * 0.10f, h * 0.77f), w * 0.045f, StrokeCap.Round)
    }
}
