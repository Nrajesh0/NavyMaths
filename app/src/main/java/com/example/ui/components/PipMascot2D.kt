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
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.pow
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
            // Capy: Warm Toasted Caramel Capybara + Creamy Chest + Yuzu Tangerine
            "mascot_pebble" -> MascotCoatColors(Color(0xFFD99B66), Color(0xFFA66C38), Color(0xFFFFF3E0), Color(0xFFF59E0B))
            // Byte: 8-Bit Arcade Cyan + Neon Lime
            "mascot_bloop" -> MascotCoatColors(Color(0xFF06B6D4), Color(0xFF0E7490), Color(0xFFECFEFF), Color(0xFFA3E635))
            // Lumi: Pastel Sakura Pink Axolotl + Electric Magenta Gills + Cyan Bioluminescence
            "mascot_astro" -> MascotCoatColors(Color(0xFFFFA6C9), Color(0xFFEC4899), Color(0xFFFFF0F6), Color(0xFF22D3EE))
            // Nyx (Evil): Abyssal Obsidian-Violet Demon Cloak + Deep Void Cowl + Hellfire Crimson-Rose Glow
            "mascot_nyx" -> MascotCoatColors(Color(0xFF230B38), Color(0xFF0B0314), Color(0xFF3B0764), Color(0xFFF43F5E))
            // Shen (Dragon): Imperial Emerald-Jade Scales + Deep Sumi-e Pine + Silk Gold Belly + Celestial Gold
            "mascot_shen" -> MascotCoatColors(Color(0xFF0D9488), Color(0xFF115E59), Color(0xFFFEF08A), Color(0xFFFACC15))
            // Aether (Mythical): Starlight Alabaster-Azure Coat + Twilight Indigo Nebula Mane + Celestial Gold & Cyan
            "mascot_kuro" -> MascotCoatColors(Color(0xFFE0F2FE), Color(0xFF312E81), Color(0xFFFFFFFF), Color(0xFF38BDF8))
            else -> MascotCoatColors(Color(0xFF2ED48F), Color(0xFF15A96C), Color(0xFFECFDF5), Color(0xFFFDA4AF))
        }
    }
}

/**
 * Multi-Style Animated 2D Mascot Engine featuring 6 distinct characters, art styles, and idle motions:
 * - Pip ("mascot_pip"): Kawaii vector Spark Fox with wagging tail & kinetic ear twitch
 * - Mochi ("mascot_mochi"): Pastel vector Cloud Bunny with dreamy float & floppy ear sway
 * - Kibo ("mascot_kibo"): Analytical vector Scholar Owl with spectacles & wise head tilt
 * - Capy ("mascot_pebble"): Unbothered Yuzu-Onsen Capybara with ear wiggles, balanced yuzu & cozy steam
 * - Byte ("mascot_bloop"): True Quantized 8-Bit Pixel Bot with stepped NES bounce & live CRT visor
 * - Lumi ("mascot_astro"): Neon Bioluminescent Starlight Axolotl with 6 fluttering gill fronds & aquatic drift
 */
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
        PipMood.FEVER, PipMood.VICTORY -> 680
        PipMood.CHEER -> 840
        else -> when (mascotId) {
            "mascot_pip" -> 1100
            "mascot_mochi" -> 1850
            "mascot_kibo" -> 2100
            "mascot_pebble" -> 2350
            "mascot_astro" -> 1500
            "mascot_nyx" -> 1550
            "mascot_shen" -> 1900
            "mascot_kuro" -> 1450
            else -> 1650
        }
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
    LaunchedEffect(mood, mascotId) {
        while (true) {
            delay(if (mascotId == "mascot_kibo") 3800 else 3000)
            if (mood == PipMood.IDLE || mood == PipMood.FOCUSED) {
                isBlinking = true
                delay(125)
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

    // 6 Interactive Tap Trick Animations (each mascot expresses its personality naturally)
    LaunchedEffect(trickNonce) {
        if (trickNonce <= 0) return@LaunchedEffect
        val trickType = Math.floorMod(trickNonce - 1, 6)
        activeTrickType = trickType
        burstProgress.snapTo(0f)
        when (trickType) {
            0 -> {
                jumpAnim.snapTo(0f)
                scalePulse.snapTo(0.88f)
                scalePulse.animateTo(1.10f, tween(125))
                jumpAnim.animateTo(1.50f, spring(dampingRatio = 0.45f, stiffness = Spring.StiffnessMedium))
                burstProgress.animateTo(1f, tween(420, easing = LinearEasing))
                scalePulse.animateTo(1f, spring(dampingRatio = 0.55f))
                jumpAnim.animateTo(0f, spring(dampingRatio = 0.55f, stiffness = Spring.StiffnessLow))
            }
            1 -> {
                jumpAnim.snapTo(0f)
                tiltAnim.snapTo(0f)
                jumpAnim.animateTo(1.22f, tween(155))
                tiltAnim.animateTo(360f, tween(410, easing = FastOutSlowInEasing))
                burstProgress.animateTo(1f, tween(280))
                tiltAnim.snapTo(0f)
                jumpAnim.animateTo(0f, spring(dampingRatio = 0.48f, stiffness = Spring.StiffnessMedium))
            }
            2 -> {
                tiltAnim.snapTo(0f)
                for (deg in listOf(-15f, 15f, -12f, 12f, -6f, 6f, 0f)) {
                    tiltAnim.animateTo(deg, tween(70))
                }
                burstProgress.animateTo(1f, tween(340))
            }
            3 -> {
                jumpAnim.snapTo(0f)
                scalePulse.animateTo(1.12f, tween(140))
                jumpAnim.animateTo(0.85f, spring(dampingRatio = 0.5f))
                burstProgress.animateTo(1f, tween(580, easing = LinearEasing))
                scalePulse.animateTo(1f, tween(140))
                jumpAnim.animateTo(0f, spring(dampingRatio = 0.6f))
            }
            4 -> {
                repeat(2) {
                    jumpAnim.animateTo(1.08f, tween(125, easing = FastOutSlowInEasing))
                    jumpAnim.animateTo(0f, tween(125, easing = FastOutSlowInEasing))
                }
                burstProgress.animateTo(1f, tween(320))
            }
            else -> {
                scalePulse.snapTo(0.78f)
                scalePulse.animateTo(1.20f, spring(dampingRatio = 0.36f, stiffness = Spring.StiffnessMedium))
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
            .semantics { contentDescription = "Animated mascot $mascotId" }
    ) {
        val w = this.size.width
        val h = this.size.height
        val cx = w * 0.5f

        // Background FX (Aurora / Orbit back layer)
        drawMascotFxBehind(fxId, cx, h * 0.54f, w, h, fxPhase)

        // Dispatch by mascot art style & unique motion signature!
        when (mascotId) {
            "mascot_pebble" -> {
                // CAPY: Unbothered Yuzu-Onsen Capybara
                drawCapyChillCapybara(
                    coat = coat,
                    mood = mood,
                    effectiveHat = effectiveHat,
                    isBlinking = isBlinking,
                    breath = breath,
                    fxPhase = fxPhase,
                    jumpVal = jumpAnim.value,
                    tiltDeg = tiltAnim.value,
                    scaleVal = scalePulse.value,
                    isTrickExcited = burstProgress.value < 0.98f,
                    w = w,
                    h = h
                )
            }
            "mascot_bloop" -> {
                // BYTE: True Quantized 8-Bit Arcade Bot
                drawBytePixelBot(
                    coat = coat,
                    mood = mood,
                    effectiveHat = effectiveHat,
                    isBlinking = isBlinking,
                    fxPhase = fxPhase,
                    jumpVal = jumpAnim.value,
                    tiltDeg = tiltAnim.value,
                    scaleVal = scalePulse.value,
                    isTrickExcited = burstProgress.value < 0.98f,
                    w = w,
                    h = h
                )
            }
            "mascot_astro" -> {
                // LUMI: Neon Bioluminescent Starlight Axolotl
                drawLumiStarlightAxolotl(
                    coat = coat,
                    mood = mood,
                    effectiveHat = effectiveHat,
                    isBlinking = isBlinking,
                    breath = breath,
                    fxPhase = fxPhase,
                    jumpVal = jumpAnim.value,
                    tiltDeg = tiltAnim.value,
                    scaleVal = scalePulse.value,
                    isTrickExcited = burstProgress.value < 0.98f,
                    w = w,
                    h = h
                )
            }
            "mascot_kibo" -> {
                // KIBO: Iconic Scholar Owl with heart facial disc, layered wings & amber eyes
                drawKiboScholarOwl(
                    coat = coat,
                    mood = mood,
                    effectiveHat = effectiveHat,
                    isBlinking = isBlinking,
                    breath = breath,
                    fxPhase = fxPhase,
                    jumpVal = jumpAnim.value,
                    tiltDeg = tiltAnim.value,
                    scaleVal = scalePulse.value,
                    isTrickExcited = burstProgress.value < 0.98f,
                    w = w,
                    h = h
                )
            }
            "mascot_nyx" -> {
                // NYX (EVIL): Abyssal Void Demon Lord with unfolding bat-wings, rune horns & 2.5D orbiting hellfire
                drawNyxVoidReaper(
                    coat = coat,
                    mood = mood,
                    effectiveHat = effectiveHat,
                    isBlinking = isBlinking,
                    breath = breath,
                    fxPhase = fxPhase,
                    jumpVal = jumpAnim.value,
                    tiltDeg = tiltAnim.value,
                    scaleVal = scalePulse.value,
                    isTrickExcited = burstProgress.value < 0.98f,
                    w = w,
                    h = h
                )
            }
            "mascot_shen" -> {
                // SHEN (DRAGON): Coiling Imperial Jade & Sumi-e Ink Dragon with thunder pearl & golden scales
                drawShenInkDragon(
                    coat = coat,
                    mood = mood,
                    effectiveHat = effectiveHat,
                    isBlinking = isBlinking,
                    breath = breath,
                    fxPhase = fxPhase,
                    jumpVal = jumpAnim.value,
                    tiltDeg = tiltAnim.value,
                    scaleVal = scalePulse.value,
                    isTrickExcited = burstProgress.value < 0.98f,
                    w = w,
                    h = h
                )
            }
            "mascot_kuro" -> {
                // AETHER (MYTHICAL CREATURE): Astral Winged Kirin with flapping feathered wings, nebula mane & crystal horn
                drawAetherMythicKirin(
                    coat = coat,
                    mood = mood,
                    effectiveHat = effectiveHat,
                    isBlinking = isBlinking,
                    breath = breath,
                    fxPhase = fxPhase,
                    jumpVal = jumpAnim.value,
                    tiltDeg = tiltAnim.value,
                    scaleVal = scalePulse.value,
                    isTrickExcited = burstProgress.value < 0.98f,
                    w = w,
                    h = h
                )
            }
            else -> {
                // PIP (Spark Fox) & MOCHI (Cloud Bunny) — Expressive Vector Buddies
                drawVectorMascotTrio(
                    mascotId = mascotId,
                    coat = coat,
                    mood = mood,
                    effectiveHat = effectiveHat,
                    isBlinking = isBlinking,
                    breath = breath,
                    fxPhase = fxPhase,
                    jumpVal = jumpAnim.value,
                    tiltDeg = tiltAnim.value,
                    scaleVal = scalePulse.value,
                    isTrickExcited = burstProgress.value < 0.98f,
                    w = w,
                    h = h
                )
            }
        }

        // Foreground Live Animated FX & Mood Sparkles
        drawMascotFxFront(fxId, mood, cx, h * 0.52f, w, h, fxPhase)

        // Interactive Tap Trick Particle Bursts (art-style aware!)
        val bp = burstProgress.value
        if (bp < 0.99f && activeTrickType >= 0) {
            val alpha = (1f - bp).coerceIn(0f, 1f)
            when {
                mascotId == "mascot_bloop" -> {
                    // Crisp square 8-bit arcade pixel burst
                    val px = (w / 18f).coerceAtLeast(1.5f)
                    val pixelColors = listOf(Color(0xFF06B6D4), Color(0xFFA3E635), Color(0xFFFDE047), Color(0xFFEC4899))
                    for (i in 0 until 8) {
                        val angle = (i / 8.0) * 2.0 * PI
                        val dist = w * (0.22f + bp * 0.28f)
                        val sx = cx + (cos(angle) * dist).toFloat()
                        val sy = h * 0.48f + (sin(angle) * dist * 0.85f).toFloat()
                        drawRect(
                            color = pixelColors[i % pixelColors.size].copy(alpha = alpha),
                            topLeft = Offset(sx - px * 0.5f, sy - px * 0.5f),
                            size = Size(px * 1.15f, px * 1.15f)
                        )
                    }
                }
                mascotId == "mascot_pebble" -> {
                    // Cozy yuzu citrus & warm onsen bubble burst
                    val yuzuCols = listOf(Color(0xFFF59E0B), Color(0xFFFDE047), Color(0xFF4ADE80), Color(0xFF38BDF8))
                    for (i in 0 until 6) {
                        val angle = (i / 6.0) * 2.0 * PI + bp * 0.7
                        val dist = w * (0.20f + bp * 0.27f)
                        val sx = cx + (cos(angle) * dist).toFloat()
                        val sy = h * 0.48f + (sin(angle) * dist * 0.85f).toFloat()
                        val r = w * 0.044f * alpha
                        drawCircle(yuzuCols[i % yuzuCols.size].copy(alpha = alpha), r, Offset(sx, sy))
                        drawCircle(Color.White.copy(alpha = alpha * 0.75f), r * 0.35f, Offset(sx - r * 0.28f, sy - r * 0.28f))
                    }
                }
                mascotId == "mascot_astro" -> {
                    // Bioluminescent neon bubble & starlight ripple burst
                    val glowCols = listOf(Color(0xFF22D3EE), Color(0xFFFF7EB6), Color(0xFFA855F7), Color(0xFFFDE047))
                    for (i in 0 until 7) {
                        val angle = (i / 7.0) * 2.0 * PI + bp * 0.9
                        val dist = w * (0.21f + bp * 0.28f)
                        val sx = cx + (cos(angle) * dist).toFloat()
                        val sy = h * 0.47f + (sin(angle) * dist * 0.85f).toFloat()
                        if (i % 2 == 0) {
                            drawCircle(
                                color = glowCols[i % glowCols.size].copy(alpha = alpha),
                                radius = w * 0.045f * alpha,
                                center = Offset(sx, sy),
                                style = Stroke(width = (w * 0.014f).coerceAtLeast(1f))
                            )
                        } else {
                            drawStarSpark(Offset(sx, sy), w * 0.052f * alpha, glowCols[i % glowCols.size].copy(alpha = alpha))
                        }
                    }
                }
                mascotId == "mascot_nyx" -> {
                    // Hellfire crimson-violet demonic sigil pulse + cursed soul-flame eruption
                    val voidCols = listOf(Color(0xFFF43F5E), Color(0xFFA855F7), Color(0xFFE879F9), Color(0xFFFB7185))
                    drawCircle(
                        color = Color(0xFFF43F5E).copy(alpha = alpha * 0.80f),
                        radius = w * (0.18f + bp * 0.30f),
                        center = Offset(cx, h * 0.50f),
                        style = Stroke(width = (w * 0.026f * alpha).coerceAtLeast(1f))
                    )
                    for (i in 0 until 8) {
                        val a = (i / 8.0) * 2.0 * PI - bp * 1.6
                        val dist = w * (0.20f + bp * 0.28f)
                        val sx = cx + (cos(a) * dist).toFloat()
                        val sy = h * 0.48f + (sin(a) * dist * 0.85f).toFloat()
                        val r = w * 0.044f * alpha
                        drawOrigamiDiamond(Offset(sx, sy), r * 1.15f, voidCols[i % voidCols.size].copy(alpha = alpha))
                    }
                }
                mascotId == "mascot_shen" -> {
                    // Imperial dragon thunder-pearl shockwave + golden qi sparks
                    val shenCols = listOf(Color(0xFFFACC15), Color(0xFF0D9488), Color(0xFFFEF08A), Color(0xFF2DD4BF))
                    for (i in 0 until 8) {
                        val a = (i / 8.0) * 2.0 * PI + bp * 1.2
                        val dist = w * (0.20f + bp * 0.28f)
                        val sx = cx + (cos(a) * dist).toFloat()
                        val sy = h * 0.48f + (sin(a) * dist * 0.85f).toFloat()
                        if (i % 2 == 0) {
                            drawStarSpark(Offset(sx, sy), w * 0.056f * alpha, shenCols[i % shenCols.size].copy(alpha = alpha))
                        } else {
                            drawCircle(shenCols[i % shenCols.size].copy(alpha = alpha), w * 0.038f * alpha, Offset(sx, sy))
                        }
                    }
                }
                mascotId == "mascot_kuro" -> {
                    // Astral Kirin constellation stardust ring + golden feather sparks
                    val astralCols = listOf(Color(0xFF38BDF8), Color(0xFFFACC15), Color(0xFF818CF8), Color(0xFFE0F2FE))
                    drawCircle(
                        color = Color(0xFF38BDF8).copy(alpha = alpha * 0.72f),
                        radius = w * (0.19f + bp * 0.29f),
                        center = Offset(cx, h * 0.49f),
                        style = Stroke(width = (w * 0.020f * alpha).coerceAtLeast(1f))
                    )
                    for (i in 0 until 8) {
                        val a = (i / 8.0) * 2.0 * PI + bp * 1.1
                        val dist = w * (0.21f + bp * 0.28f)
                        val sx = cx + (cos(a) * dist).toFloat()
                        val sy = h * 0.48f + (sin(a) * dist * 0.85f).toFloat()
                        drawStarSpark(Offset(sx, sy), w * 0.055f * alpha, astralCols[i % astralCols.size].copy(alpha = alpha))
                    }
                }
                activeTrickType == 3 -> {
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
                activeTrickType == 5 -> {
                    drawCircle(
                        color = Color(0xFF38BDF8).copy(alpha = alpha * 0.85f),
                        radius = w * (0.20f + bp * 0.32f),
                        center = Offset(cx, h * 0.54f),
                        style = Stroke(width = w * 0.035f * alpha)
                    )
                }
                else -> {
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

/**
 * 1. VECTOR TRIO: Pip (kinetic fox), Mochi (dreamy bunny), Kibo (analytical owl)
 * Each with its own distinct idle physics & silhouette!
 */
private fun DrawScope.drawVectorMascotTrio(
    mascotId: String,
    coat: MascotCoatColors,
    mood: PipMood,
    effectiveHat: String,
    isBlinking: Boolean,
    breath: Float,
    fxPhase: Float,
    jumpVal: Float,
    tiltDeg: Float,
    scaleVal: Float,
    isTrickExcited: Boolean,
    w: Float,
    h: Float
) {
    val cx = w * 0.5f

    // Distinct per-mascot idle physics!
    val idleBob = when (mascotId) {
        "mascot_pip" -> -kotlin.math.abs(sin(fxPhase * 2f)) * h * 0.028f // bouncy kinetic trot
        "mascot_mochi" -> sin(fxPhase) * h * 0.036f                      // silky cloud hover
        else -> (breath - 0.5f) * h * 0.014f                             // steady owl posture
    }
    val idleTilt = when (mascotId) {
        "mascot_kibo" -> sin(fxPhase * 0.7f) * 5.5f                      // wise scholar head tilt
        "mascot_pip" -> sin(fxPhase * 2f) * 2.2f                         // restless forward lean
        else -> 0f
    }

    val jumpLift = jumpVal * h * 0.088f
    val dy = idleBob - jumpLift
    val squashFactor = if (mascotId == "mascot_kibo") 0.016f else 0.032f
    val squashX = (1f + (breath - 0.5f) * squashFactor - jumpVal * 0.045f) * scaleVal
    val squashY = (1f - (breath - 0.5f) * squashFactor + jumpVal * 0.055f) * scaleVal

    val shadowScale = (1f - jumpVal * 0.22f - (-idleBob / h).coerceAtLeast(0f) * 1.4f).coerceIn(0.45f, 1f)
    drawOval(
        color = Color(0xFF0F172A).copy(alpha = 0.11f),
        topLeft = Offset(cx - w * 0.26f * shadowScale, h * 0.87f),
        size = Size(w * 0.52f * shadowScale, h * 0.085f * shadowScale)
    )

    rotate(degrees = tiltDeg + idleTilt, pivot = Offset(cx, h * 0.58f)) {
        val bodyW = w * 0.60f * squashX
        val bodyH = h * 0.52f * squashY
        val bodyLeft = cx - bodyW * 0.5f
        val bodyTop = h * 0.35f + dy
        val armRaise = if (mood == PipMood.CHEER || mood == PipMood.VICTORY || mood == PipMood.FEVER || isTrickExcited) -34f else (breath * 10f)

        // Tail / Wings / Ears behind body
        when (mascotId) {
            "mascot_pip" -> {
                // Energetic wagging bushy fox tail!
                val tailWag = sin(fxPhase * 2.4f) * 14f
                rotate(degrees = 18f + tailWag, pivot = Offset(bodyLeft + bodyW * 0.82f, bodyTop + bodyH * 0.74f)) {
                    val tail = Path().apply {
                        moveTo(bodyLeft + bodyW * 0.78f, bodyTop + bodyH * 0.75f)
                        quadraticTo(
                            bodyLeft + bodyW * 1.24f, bodyTop + bodyH * 0.38f,
                            bodyLeft + bodyW * 1.16f, bodyTop + bodyH * 0.14f
                        )
                        quadraticTo(
                            bodyLeft + bodyW * 0.92f, bodyTop + bodyH * 0.32f,
                            bodyLeft + bodyW * 0.78f, bodyTop + bodyH * 0.58f
                        )
                        close()
                    }
                    drawPath(tail, coat.shade)
                    drawCircle(coat.belly, w * 0.055f, Offset(bodyLeft + bodyW * 1.13f, bodyTop + bodyH * 0.20f))
                }
                // Pip Spark Fox ears (right ear twitches periodically!)
                val earTwitch = (sin(fxPhase * 2.5f).coerceAtLeast(0.75f) - 0.75f) * 32f
                drawPointedEar(
                    Offset(cx - bodyW * 0.34f, bodyTop - h * 0.13f),
                    Offset(cx - bodyW * 0.46f, bodyTop + bodyH * 0.22f),
                    Offset(cx - bodyW * 0.11f, bodyTop + bodyH * 0.08f),
                    coat.body, coat.accent
                )
                rotate(degrees = earTwitch, pivot = Offset(cx + bodyW * 0.28f, bodyTop + bodyH * 0.12f)) {
                    drawPointedEar(
                        Offset(cx + bodyW * 0.34f, bodyTop - h * 0.13f),
                        Offset(cx + bodyW * 0.11f, bodyTop + bodyH * 0.08f),
                        Offset(cx + bodyW * 0.46f, bodyTop + bodyH * 0.22f),
                        coat.body, coat.accent
                    )
                }
            }
            "mascot_mochi" -> {
                // Tall floppy-tip bunny ears swaying asynchronously!
                val earL = sin(fxPhase) * 8f
                val earR = sin(fxPhase + 0.85f) * 8f
                rotate(-12f - earL, pivot = Offset(cx - bodyW * 0.22f, bodyTop + h * 0.04f)) {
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
                rotate(14f + earR, pivot = Offset(cx + bodyW * 0.22f, bodyTop + h * 0.04f)) {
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
            else -> {
                // Kibo owl tufts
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
        }

        // Paws / Owl Wings
        val pawColor = coat.shade
        val owlWingLift = if (mascotId == "mascot_kibo" && mood == PipMood.IDLE) -4f + breath * 5f else armRaise
        rotate(degrees = -22f - owlWingLift, pivot = Offset(bodyLeft + w * 0.03f, bodyTop + bodyH * 0.54f)) {
            drawRoundRect(
                color = pawColor,
                topLeft = Offset(bodyLeft - w * 0.07f, bodyTop + bodyH * 0.44f),
                size = Size(w * 0.125f, if (mascotId == "mascot_kibo") h * 0.19f else h * 0.155f),
                cornerRadius = CornerRadius(w * 0.07f, w * 0.07f)
            )
        }
        rotate(degrees = 22f + owlWingLift, pivot = Offset(bodyLeft + bodyW - w * 0.03f, bodyTop + bodyH * 0.54f)) {
            drawRoundRect(
                color = pawColor,
                topLeft = Offset(bodyLeft + bodyW - w * 0.055f, bodyTop + bodyH * 0.44f),
                size = Size(w * 0.125f, if (mascotId == "mascot_kibo") h * 0.19f else h * 0.155f),
                cornerRadius = CornerRadius(w * 0.07f, w * 0.07f)
            )
        }

        // Feet
        val footColor = if (mascotId == "mascot_kibo") Color(0xFFF59E0B) else coat.shade
        val footY = bodyTop + bodyH - h * 0.05f
        drawOval(footColor, Offset(cx - bodyW * 0.27f, footY), Size(bodyW * 0.20f, h * 0.09f))
        drawOval(footColor, Offset(cx + bodyW * 0.07f, footY), Size(bodyW * 0.20f, h * 0.09f))

        // Main body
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

        // Belly patch
        drawOval(
            color = coat.belly,
            topLeft = Offset(cx - bodyW * 0.30f, bodyTop + bodyH * 0.50f),
            size = Size(bodyW * 0.60f, bodyH * 0.40f)
        )

        val eyeY = bodyTop + bodyH * 0.40f
        val eyeSpacing = bodyW * 0.22f

        if (mascotId == "mascot_kibo") {
            // Owl eye discs + subtle scholar feather scallops on chest
            drawCircle(coat.belly, w * 0.115f, Offset(cx - eyeSpacing, eyeY))
            drawCircle(coat.belly, w * 0.115f, Offset(cx + eyeSpacing, eyeY))
            val scallopY = bodyTop + bodyH * 0.68f
            for (dx in listOf(-0.09f, 0f, 0.09f)) {
                drawHappyArcEye(Offset(cx + w * dx, scallopY), w * 0.036f, coat.shade.copy(alpha = 0.45f))
            }
        }

        // Cheeks
        val cheekColor = if (mood == PipMood.FEVER) Color(0xFFFB7185).copy(alpha = 0.72f)
        else Color(0xFFFDA4AF).copy(alpha = 0.65f)
        drawOval(cheekColor, Offset(cx - eyeSpacing - w * 0.09f, eyeY + h * 0.055f), Size(w * 0.11f, h * 0.055f))
        drawOval(cheekColor, Offset(cx + eyeSpacing - w * 0.02f, eyeY + h * 0.055f), Size(w * 0.11f, h * 0.055f))

        // Expressive eyes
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

        // Kibo's round brass scholar spectacles frame (unless wearing visor)
        if (mascotId == "mascot_kibo" && effectiveHat != "hat_visor") {
            val specColor = Color(0xFFF59E0B)
            val specStroke = w * 0.022f
            drawCircle(specColor, w * 0.115f, leftEye, style = Stroke(specStroke))
            drawCircle(specColor, w * 0.115f, rightEye, style = Stroke(specStroke))
            drawLine(specColor, Offset(leftEye.x + w * 0.11f, eyeY), Offset(rightEye.x - w * 0.11f, eyeY), specStroke, StrokeCap.Round)
        }

        // Nose / Beak / Mouth
        val mouthY = eyeY + h * 0.072f
        if (mascotId == "mascot_kibo") {
            val beak = Path().apply {
                moveTo(cx - w * 0.048f, eyeY + h * 0.032f)
                lineTo(cx + w * 0.048f, eyeY + h * 0.032f)
                lineTo(cx, eyeY + h * 0.105f)
                close()
            }
            drawPath(beak, Color(0xFFF59E0B))
        } else {
            if (mascotId == "mascot_mochi") {
                drawOval(Color(0xFFF472B6), Offset(cx - w * 0.025f, eyeY + h * 0.03f), Size(w * 0.05f, h * 0.03f))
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
                    val smile = Path().apply {
                        moveTo(cx - w * 0.054f, mouthY)
                        quadraticTo(cx, mouthY + h * 0.055f, cx + w * 0.054f, mouthY)
                    }
                    drawPath(smile, inkColor, style = Stroke(w * 0.03f, cap = StrokeCap.Round))
                }
            }
        }

        // Equippable Hats
        drawMascotHat(effectiveHat, mascotId, cx, bodyTop, bodyW, eyeY, w, h)
    }
}

/**
 * 1B. KIBO ("mascot_kibo"): Authentic 2D Scholar Owl
 * Swept feather ear-tufts, tucked teardrop wings, heart-shaped facial plumage mask,
 * golden-amber owl eyes, delicate round scholar spectacles, diamond beak, downward feather scallops & talons!
 */
private fun DrawScope.drawKiboScholarOwl(
    coat: MascotCoatColors,
    mood: PipMood,
    effectiveHat: String,
    isBlinking: Boolean,
    breath: Float,
    fxPhase: Float,
    jumpVal: Float,
    tiltDeg: Float,
    scaleVal: Float,
    isTrickExcited: Boolean,
    w: Float,
    h: Float
) {
    val cx = w * 0.5f
    val idleBob = (breath - 0.5f) * h * 0.014f
    val wiseHeadTilt = sin(fxPhase * 0.7f) * 5.5f
    val jumpLift = jumpVal * h * 0.088f
    val dy = idleBob - jumpLift
    val squashX = (1f + (breath - 0.5f) * 0.016f - jumpVal * 0.04f) * scaleVal
    val squashY = (1f - (breath - 0.5f) * 0.016f + jumpVal * 0.05f) * scaleVal

    val shadowScale = (1f - jumpVal * 0.22f).coerceIn(0.45f, 1f)
    drawOval(
        color = Color(0xFF0F172A).copy(alpha = 0.12f),
        topLeft = Offset(cx - w * 0.25f * shadowScale, h * 0.875f),
        size = Size(w * 0.50f * shadowScale, h * 0.08f * shadowScale)
    )

    rotate(degrees = tiltDeg + wiseHeadTilt, pivot = Offset(cx, h * 0.60f)) {
        val bodyW = w * 0.62f * squashX
        val bodyH = h * 0.54f * squashY
        val bodyLeft = cx - bodyW * 0.5f
        val bodyTop = h * 0.34f + dy
        val excited = mood == PipMood.CHEER || mood == PipMood.VICTORY || mood == PipMood.FEVER || isTrickExcited

        // 1. Short tail feathers peeking below on jump/flap
        val tailPath = Path().apply {
            moveTo(cx - bodyW * 0.14f, bodyTop + bodyH * 0.86f)
            lineTo(cx, bodyTop + bodyH + h * 0.045f)
            lineTo(cx + bodyW * 0.14f, bodyTop + bodyH * 0.86f)
            close()
        }
        drawPath(tailPath, coat.shade)

        // 2. Swept Owl Ear-Tuft Plumes ("Horns") angled outward!
        val tuftFlutter = sin(fxPhase * 1.4f) * 2.5f
        val leftTuft = Path().apply {
            moveTo(cx - bodyW * 0.42f, bodyTop + bodyH * 0.18f)
            quadraticTo(cx - bodyW * 0.54f, bodyTop - h * 0.06f, cx - bodyW * 0.50f, bodyTop - h * (0.11f + tuftFlutter * 0.002f))
            quadraticTo(cx - bodyW * 0.28f, bodyTop - h * 0.03f, cx - bodyW * 0.16f, bodyTop + bodyH * 0.08f)
            close()
        }
        val rightTuft = Path().apply {
            moveTo(cx + bodyW * 0.42f, bodyTop + bodyH * 0.18f)
            quadraticTo(cx + bodyW * 0.54f, bodyTop - h * 0.06f, cx + bodyW * 0.50f, bodyTop - h * (0.11f + tuftFlutter * 0.002f))
            quadraticTo(cx + bodyW * 0.28f, bodyTop - h * 0.03f, cx + bodyW * 0.16f, bodyTop + bodyH * 0.08f)
            close()
        }
        drawPath(leftTuft, coat.shade)
        drawPath(rightTuft, coat.shade)
        // Bright tip accent on ear tufts
        drawCircle(coat.accent, w * 0.022f, Offset(cx - bodyW * 0.48f, bodyTop - h * 0.09f))
        drawCircle(coat.accent, w * 0.022f, Offset(cx + bodyW * 0.48f, bodyTop - h * 0.09f))

        // 3. Tucked Feathered Teardrop Owl Wings (flap out when excited!)
        val wingFlap = if (excited) -34f else (breath - 0.5f) * 6f
        rotate(degrees = 10f - wingFlap, pivot = Offset(bodyLeft + bodyW * 0.08f, bodyTop + bodyH * 0.44f)) {
            val leftWing = Path().apply {
                moveTo(bodyLeft + bodyW * 0.08f, bodyTop + bodyH * 0.36f)
                quadraticTo(bodyLeft - w * 0.11f, bodyTop + bodyH * 0.62f, bodyLeft + bodyW * 0.04f, bodyTop + bodyH * 0.88f)
                quadraticTo(bodyLeft + bodyW * 0.16f, bodyTop + bodyH * 0.70f, bodyLeft + bodyW * 0.14f, bodyTop + bodyH * 0.42f)
                close()
            }
            drawPath(leftWing, coat.shade)
        }
        rotate(degrees = -10f + wingFlap, pivot = Offset(bodyLeft + bodyW * 0.92f, bodyTop + bodyH * 0.44f)) {
            val rightWing = Path().apply {
                moveTo(bodyLeft + bodyW * 0.92f, bodyTop + bodyH * 0.36f)
                quadraticTo(bodyLeft + bodyW + w * 0.11f, bodyTop + bodyH * 0.62f, bodyLeft + bodyW * 0.96f, bodyTop + bodyH * 0.88f)
                quadraticTo(bodyLeft + bodyW * 0.84f, bodyTop + bodyH * 0.70f, bodyLeft + bodyW * 0.86f, bodyTop + bodyH * 0.42f)
                close()
            }
            drawPath(rightWing, coat.shade)
        }

        // 4. Three-Toed Golden Owl Talons / Claws at base!
        val talonColor = Color(0xFFF59E0B)
        val talonY = bodyTop + bodyH - h * 0.015f
        for (footSide in listOf(-1f, 1f)) {
            val fx = cx + footSide * bodyW * 0.21f
            for (toe in listOf(-1, 0, 1)) {
                drawRoundRect(
                    color = talonColor,
                    topLeft = Offset(fx + toe * w * 0.028f - w * 0.014f, talonY),
                    size = Size(w * 0.028f, h * 0.055f),
                    cornerRadius = CornerRadius(w * 0.014f, w * 0.014f)
                )
            }
        }

        // 5. Plump Rounded Owl Torso
        drawRoundRect(
            color = coat.shade,
            topLeft = Offset(bodyLeft, bodyTop + h * 0.025f),
            size = Size(bodyW, bodyH * 0.98f),
            cornerRadius = CornerRadius(bodyW * 0.46f, bodyH * 0.46f)
        )
        drawRoundRect(
            color = coat.body,
            topLeft = Offset(bodyLeft, bodyTop),
            size = Size(bodyW, bodyH * 0.95f),
            cornerRadius = CornerRadius(bodyW * 0.46f, bodyH * 0.46f)
        )

        // 6. Cream Scalloped Owl Belly + Downward U-Shaped Feather Chevrons!
        val bellyTop = bodyTop + bodyH * 0.50f
        drawOval(
            color = coat.belly,
            topLeft = Offset(cx - bodyW * 0.33f, bellyTop),
            size = Size(bodyW * 0.66f, bodyH * 0.41f)
        )
        val featherStroke = (w * 0.018f).coerceAtLeast(1f)
        val featherColor = coat.shade.copy(alpha = 0.40f)
        val row1Y = bodyTop + bodyH * 0.66f
        val row2Y = bodyTop + bodyH * 0.76f
        for (dx in listOf(-0.10f, 0f, 0.10f)) {
            val fx = cx + w * dx
            val uPath = Path().apply {
                moveTo(fx - w * 0.032f, row1Y)
                quadraticTo(fx, row1Y + h * 0.032f, fx + w * 0.032f, row1Y)
            }
            drawPath(uPath, featherColor, style = Stroke(featherStroke, cap = StrokeCap.Round))
        }
        for (dx in listOf(-0.055f, 0.055f)) {
            val fx = cx + w * dx
            val uPath = Path().apply {
                moveTo(fx - w * 0.032f, row2Y)
                quadraticTo(fx, row2Y + h * 0.032f, fx + w * 0.032f, row2Y)
            }
            drawPath(uPath, featherColor, style = Stroke(featherStroke, cap = StrokeCap.Round))
        }

        // 7. Signature Heart-Shaped Owl Facial Disc (V-Brow + twin eye circles + chin point!)
        val eyeY = bodyTop + bodyH * 0.34f
        val eyeSpacing = bodyW * 0.21f
        val leftEye = Offset(cx - eyeSpacing, eyeY)
        val rightEye = Offset(cx + eyeSpacing, eyeY)

        drawCircle(coat.belly, w * 0.135f, leftEye)
        drawCircle(coat.belly, w * 0.135f, rightEye)
        // Lower facial heart bridge connecting cleanly beneath beak
        val faceBridge = Path().apply {
            moveTo(cx - eyeSpacing - w * 0.04f, eyeY + h * 0.05f)
            lineTo(cx, eyeY + h * 0.15f)
            lineTo(cx + eyeSpacing + w * 0.04f, eyeY + h * 0.05f)
            lineTo(cx, bodyTop + bodyH * 0.22f)
            close()
        }
        drawPath(faceBridge, coat.belly)

        // Subtle feathered V-brow dip from crown between eyes (classic owl expression!)
        val vBrow = Path().apply {
            moveTo(cx - bodyW * 0.22f, bodyTop + bodyH * 0.13f)
            lineTo(cx, eyeY - h * 0.045f)
            lineTo(cx + bodyW * 0.22f, bodyTop + bodyH * 0.13f)
            lineTo(cx, bodyTop + bodyH * 0.06f)
            close()
        }
        drawPath(vBrow, coat.body)

        // 8. Expressive Amber-Gold & Ink Owl Eyes (NO pink human cheeks!)
        val inkColor = Color(0xFF0F172A)
        val amberIris = Color(0xFFF59E0B)
        when {
            mood == PipMood.CHEER || mood == PipMood.VICTORY -> {
                drawHappyArcEye(leftEye, w * 0.062f, inkColor)
                drawHappyArcEye(rightEye, w * 0.062f, inkColor)
            }
            isBlinking -> {
                drawLine(inkColor, Offset(leftEye.x - w * 0.052f, eyeY), Offset(leftEye.x + w * 0.052f, eyeY), w * 0.028f, StrokeCap.Round)
                drawLine(inkColor, Offset(rightEye.x - w * 0.052f, eyeY), Offset(rightEye.x + w * 0.052f, eyeY), w * 0.028f, StrokeCap.Round)
            }
            mood == PipMood.OOPS -> {
                // Wide stunned owl eyes + cartoon sweat drop on side (never crying!)
                drawCircle(amberIris, w * 0.072f, leftEye)
                drawCircle(amberIris, w * 0.072f, rightEye)
                drawCircle(inkColor, w * 0.028f, leftEye)
                drawCircle(inkColor, w * 0.028f, rightEye)
                val drop = Path().apply {
                    moveTo(cx + bodyW * 0.41f, bodyTop + bodyH * 0.12f)
                    quadraticTo(cx + bodyW * 0.48f, bodyTop + bodyH * 0.23f, cx + bodyW * 0.41f, bodyTop + bodyH * 0.26f)
                    quadraticTo(cx + bodyW * 0.34f, bodyTop + bodyH * 0.23f, cx + bodyW * 0.41f, bodyTop + bodyH * 0.12f)
                    close()
                }
                drawPath(drop, Color(0xFF38BDF8))
            }
            else -> {
                val irisR = w * 0.076f
                val pupilR = w * 0.048f
                drawCircle(amberIris, irisR, leftEye)
                drawCircle(amberIris, irisR, rightEye)
                drawCircle(inkColor, pupilR, leftEye)
                drawCircle(inkColor, pupilR, rightEye)
                if (mood == PipMood.FEVER) {
                    drawStarSpark(leftEye, pupilR * 0.85f, Color(0xFFFDE047))
                    drawStarSpark(rightEye, pupilR * 0.85f, Color(0xFFFDE047))
                } else {
                    drawCircle(Color.White, pupilR * 0.38f, Offset(leftEye.x - pupilR * 0.32f, leftEye.y - pupilR * 0.30f))
                    drawCircle(Color.White, pupilR * 0.38f, Offset(rightEye.x - pupilR * 0.32f, rightEye.y - pupilR * 0.30f))
                }
            }
        }

        // 9. Refined Thin Scholar Spectacles (sitting neatly inside the owl mask!)
        if (effectiveHat != "hat_visor") {
            val specColor = Color(0xFFD97706)
            val specStroke = (w * 0.015f).coerceAtLeast(1.1f)
            val frameR = w * 0.105f
            drawCircle(specColor, frameR, leftEye, style = Stroke(specStroke))
            drawCircle(specColor, frameR, rightEye, style = Stroke(specStroke))
            val bridge = Path().apply {
                moveTo(leftEye.x + frameR * 0.92f, eyeY - h * 0.008f)
                quadraticTo(cx, eyeY - h * 0.03f, rightEye.x - frameR * 0.92f, eyeY - h * 0.008f)
            }
            drawPath(bridge, specColor, style = Stroke(specStroke, cap = StrokeCap.Round))
        }

        // 10. Crisp Diamond Layered Golden Owl Beak!
        val beakTop = eyeY + h * 0.015f
        val beakMid = eyeY + h * 0.062f
        val beakTip = eyeY + h * 0.118f
        val upperBeak = Path().apply {
            moveTo(cx, beakTop)
            lineTo(cx + w * 0.046f, beakMid)
            lineTo(cx, beakMid + h * 0.014f)
            lineTo(cx - w * 0.046f, beakMid)
            close()
        }
        val lowerBeak = Path().apply {
            moveTo(cx - w * 0.034f, beakMid)
            lineTo(cx + w * 0.034f, beakMid)
            lineTo(cx, beakTip)
            close()
        }
        drawPath(lowerBeak, Color(0xFFD97706))
        drawPath(upperBeak, Color(0xFFFBBF24))

        // 11. Equippable Hats (sitting cleanly between Kibo's ear tufts)
        drawMascotHat(effectiveHat, "mascot_kibo", cx, bodyTop, bodyW, eyeY, w, h)
    }
}

/**
 * 2. CAPY ("mascot_pebble"): Unbothered Yuzu-Onsen Capybara
 * Chubby warm loaf body, signature blocky rounded capybara snout, unbothered zen eyes,
 * independent ear wiggles, balanced yuzu citrus fruit on head, and soothing onsen steam puffs!
 */
private fun DrawScope.drawCapyChillCapybara(
    coat: MascotCoatColors,
    mood: PipMood,
    effectiveHat: String,
    isBlinking: Boolean,
    breath: Float,
    fxPhase: Float,
    jumpVal: Float,
    tiltDeg: Float,
    scaleVal: Float,
    isTrickExcited: Boolean,
    w: Float,
    h: Float
) {
    val cx = w * 0.5f
    val slowBob = sin(fxPhase) * h * 0.016f
    val dy = slowBob - jumpVal * h * 0.085f
    val breathX = (1f + (breath - 0.5f) * 0.032f) * scaleVal
    val breathY = (1f - (breath - 0.5f) * 0.018f) * scaleVal

    // Warm onsen water ripple + soft ground shadow
    val shScale = (1f - jumpVal * 0.24f).coerceIn(0.48f, 1f)
    val ripplePhase = ((fxPhase / (2 * PI)).toFloat()) % 1f
    drawOval(
        color = Color(0xFF38BDF8).copy(alpha = (1f - ripplePhase) * 0.25f),
        topLeft = Offset(cx - w * (0.31f + ripplePhase * 0.09f) * shScale, h * 0.855f),
        size = Size(w * (0.62f + ripplePhase * 0.18f) * shScale, h * 0.095f * shScale),
        style = Stroke(width = (w * 0.014f).coerceAtLeast(1f))
    )
    drawOval(
        color = Color(0xFF0F172A).copy(alpha = 0.15f),
        topLeft = Offset(cx - w * 0.29f * shScale, h * 0.865f),
        size = Size(w * 0.58f * shScale, h * 0.085f * shScale)
    )

    // Rising cozy onsen steam puffs on left & right
    for (i in 0..1) {
        val t = ((fxPhase / (2 * PI)).toFloat() + i * 0.5f) % 1f
        val steamAlpha = (sin(t * PI).toFloat() * 0.38f).coerceIn(0f, 0.38f)
        val sx = if (i == 0) w * 0.13f + sin(fxPhase + i) * w * 0.02f else w * 0.87f - sin(fxPhase + i) * w * 0.02f
        val sy = h * (0.58f - t * 0.28f)
        drawCircle(
            color = Color.White.copy(alpha = steamAlpha),
            radius = w * (0.026f + t * 0.018f),
            center = Offset(sx, sy)
        )
    }

    rotate(degrees = tiltDeg + sin(fxPhase * 0.7f) * 1.4f, pivot = Offset(cx, h * 0.60f)) {
        val bodyW = w * 0.66f * breathX
        val bodyH = h * 0.50f * breathY
        val headTop = h * 0.31f + dy
        val torsoBottom = headTop + bodyH + h * 0.08f

        // 1. Little Dark Cocoa Capybara Paws (grounded at bottom)
        val pawColor = Color(0xFF5C3A21)
        drawRoundRect(
            color = pawColor,
            topLeft = Offset(cx - bodyW * 0.34f, torsoBottom - h * 0.055f),
            size = Size(w * 0.14f, h * 0.075f),
            cornerRadius = CornerRadius(w * 0.06f, w * 0.06f)
        )
        drawRoundRect(
            color = pawColor,
            topLeft = Offset(cx + bodyW * 0.34f - w * 0.14f, torsoBottom - h * 0.055f),
            size = Size(w * 0.14f, h * 0.075f),
            cornerRadius = CornerRadius(w * 0.06f, w * 0.06f)
        )

        // 2. Plump Pear-Shaped Lower Loaf Torso
        val torsoW = bodyW * 1.02f
        val torsoH = bodyH * 0.68f
        val torsoTop = headTop + bodyH * 0.42f
        drawRoundRect(
            color = coat.shade,
            topLeft = Offset(cx - torsoW * 0.5f, torsoTop),
            size = Size(torsoW, torsoH),
            cornerRadius = CornerRadius(torsoW * 0.44f, torsoW * 0.44f)
        )
        drawRoundRect(
            color = coat.body,
            topLeft = Offset(cx - torsoW * 0.48f, torsoTop),
            size = Size(torsoW * 0.96f, torsoH * 0.93f),
            cornerRadius = CornerRadius(torsoW * 0.42f, torsoW * 0.42f)
        )

        // Warm Cream Chest Patch
        drawOval(
            color = coat.belly.copy(alpha = 0.90f),
            topLeft = Offset(cx - torsoW * 0.25f, torsoTop + torsoH * 0.18f),
            size = Size(torsoW * 0.50f, torsoH * 0.66f)
        )

        // Cute front paws resting on belly (or raised on Cheer/Victory!)
        val frontPawY = if (mood == PipMood.CHEER || mood == PipMood.VICTORY || mood == PipMood.FEVER || isTrickExcited) {
            torsoTop + torsoH * 0.06f
        } else {
            torsoTop + torsoH * 0.36f
        }
        drawRoundRect(
            color = pawColor,
            topLeft = Offset(cx - torsoW * 0.34f, frontPawY),
            size = Size(w * 0.105f, h * 0.068f),
            cornerRadius = CornerRadius(w * 0.05f, w * 0.05f)
        )
        drawRoundRect(
            color = pawColor,
            topLeft = Offset(cx + torsoW * 0.34f - w * 0.105f, frontPawY),
            size = Size(w * 0.105f, h * 0.068f),
            cornerRadius = CornerRadius(w * 0.05f, w * 0.05f)
        )

        // 3. Signature Small Rounded Capybara Ears (with independent cheerful ear flick!)
        val earFlick = if (isTrickExcited || mood == PipMood.CHEER || mood == PipMood.FEVER) {
            sin(fxPhase * 4f) * 14f
        } else {
            (sin(fxPhase * 2f).pow(3) * 7f).toFloat()
        }
        val earY = headTop + h * 0.02f
        val earDistX = bodyW * 0.36f

        rotate(degrees = -14f - earFlick, pivot = Offset(cx - earDistX, earY + h * 0.04f)) {
            drawOval(
                color = pawColor,
                topLeft = Offset(cx - earDistX - w * 0.075f, earY - h * 0.045f),
                size = Size(w * 0.135f, h * 0.115f)
            )
            drawOval(
                color = coat.shade,
                topLeft = Offset(cx - earDistX - w * 0.048f, earY - h * 0.02f),
                size = Size(w * 0.082f, h * 0.07f)
            )
        }
        rotate(degrees = 14f + earFlick, pivot = Offset(cx + earDistX, earY + h * 0.04f)) {
            drawOval(
                color = pawColor,
                topLeft = Offset(cx + earDistX - w * 0.06f, earY - h * 0.045f),
                size = Size(w * 0.135f, h * 0.115f)
            )
            drawOval(
                color = coat.shade,
                topLeft = Offset(cx + earDistX - w * 0.034f, earY - h * 0.02f),
                size = Size(w * 0.082f, h * 0.07f)
            )
        }

        // 4. Broad, Rounded-Rectangular Capybara Head
        val headW = bodyW * 0.90f
        val headH = bodyH * 0.56f
        drawRoundRect(
            color = coat.shade,
            topLeft = Offset(cx - headW * 0.5f, headTop),
            size = Size(headW, headH + h * 0.02f),
            cornerRadius = CornerRadius(headW * 0.38f, headW * 0.38f)
        )
        drawRoundRect(
            color = coat.body,
            topLeft = Offset(cx - headW * 0.5f, headTop),
            size = Size(headW, headH),
            cornerRadius = CornerRadius(headW * 0.38f, headW * 0.38f)
        )

        // Rosy cozy cheek blushes
        val eyeY = headTop + headH * 0.44f
        drawOval(
            color = Color(0xFFFB7185).copy(alpha = 0.38f),
            topLeft = Offset(cx - headW * 0.43f, eyeY + h * 0.03f),
            size = Size(w * 0.095f, h * 0.052f)
        )
        drawOval(
            color = Color(0xFFFB7185).copy(alpha = 0.38f),
            topLeft = Offset(cx + headW * 0.43f - w * 0.095f, eyeY + h * 0.03f),
            size = Size(w * 0.095f, h * 0.052f)
        )

        // 5. Iconic Prominent Rounded-Square Cocoa Capybara Snout / Muzzle Block!
        val snoutW = headW * 0.44f
        val snoutH = headH * 0.58f
        val snoutTop = headTop + headH * 0.34f
        drawRoundRect(
            color = coat.shade,
            topLeft = Offset(cx - snoutW * 0.5f, snoutTop),
            size = Size(snoutW, snoutH),
            cornerRadius = CornerRadius(snoutW * 0.36f, snoutW * 0.36f)
        )
        drawRoundRect(
            color = pawColor,
            topLeft = Offset(cx - snoutW * 0.46f, snoutTop + snoutH * 0.04f),
            size = Size(snoutW * 0.92f, snoutH * 0.88f),
            cornerRadius = CornerRadius(snoutW * 0.34f, snoutW * 0.34f)
        )

        // Soft nostrils + classic vertical philtrum & unbothered `ㅅ` mouth
        val nostrilY = snoutTop + snoutH * 0.30f
        drawOval(
            color = Color(0xFF2B1810),
            topLeft = Offset(cx - snoutW * 0.25f, nostrilY),
            size = Size(w * 0.032f, h * 0.024f)
        )
        drawOval(
            color = Color(0xFF2B1810),
            topLeft = Offset(cx + snoutW * 0.25f - w * 0.032f, nostrilY),
            size = Size(w * 0.032f, h * 0.024f)
        )
        // Snout highlight
        drawOval(
            color = Color.White.copy(alpha = 0.16f),
            topLeft = Offset(cx - snoutW * 0.18f, snoutTop + snoutH * 0.10f),
            size = Size(snoutW * 0.36f, snoutH * 0.18f)
        )

        val mouthCenterY = snoutTop + snoutH * 0.62f
        val mouthStroke = (w * 0.018f).coerceAtLeast(1.2f)
        drawLine(
            color = Color(0xFF2B1810),
            start = Offset(cx, nostrilY + h * 0.018f),
            end = Offset(cx, mouthCenterY),
            strokeWidth = mouthStroke,
            cap = StrokeCap.Round
        )
        val mouthPath = Path().apply {
            moveTo(cx - snoutW * 0.20f, mouthCenterY + h * 0.018f)
            quadraticTo(cx - snoutW * 0.08f, mouthCenterY + h * 0.002f, cx, mouthCenterY)
            quadraticTo(cx + snoutW * 0.08f, mouthCenterY + h * 0.002f, cx + snoutW * 0.20f, mouthCenterY + h * 0.018f)
        }
        drawPath(mouthPath, Color(0xFF2B1810), style = Stroke(width = mouthStroke, cap = StrokeCap.Round))

        // 6. Unbothered Relaxed Capybara Eyes (set wide on sides of the snout!)
        val eyeX = headW * 0.33f
        val eyeDark = Color(0xFF1E140C)
        when {
            mood == PipMood.CHEER || mood == PipMood.VICTORY -> {
                drawHappyArcEye(Offset(cx - eyeX, eyeY), w * 0.048f, eyeDark)
                drawHappyArcEye(Offset(cx + eyeX, eyeY), w * 0.048f, eyeDark)
            }
            isBlinking -> {
                drawLine(eyeDark, Offset(cx - eyeX - w * 0.040f, eyeY), Offset(cx - eyeX + w * 0.040f, eyeY), w * 0.026f, StrokeCap.Round)
                drawLine(eyeDark, Offset(cx + eyeX - w * 0.040f, eyeY), Offset(cx + eyeX + w * 0.040f, eyeY), w * 0.026f, StrokeCap.Round)
            }
            mood == PipMood.OOPS -> {
                drawLine(eyeDark, Offset(cx - eyeX - w * 0.028f, eyeY - h * 0.018f), Offset(cx - eyeX + w * 0.028f, eyeY + h * 0.018f), w * 0.024f, StrokeCap.Round)
                drawLine(eyeDark, Offset(cx - eyeX + w * 0.028f, eyeY - h * 0.018f), Offset(cx - eyeX - w * 0.028f, eyeY + h * 0.018f), w * 0.024f, StrokeCap.Round)
                drawLine(eyeDark, Offset(cx + eyeX - w * 0.028f, eyeY - h * 0.018f), Offset(cx + eyeX + w * 0.028f, eyeY + h * 0.018f), w * 0.024f, StrokeCap.Round)
                drawLine(eyeDark, Offset(cx + eyeX + w * 0.028f, eyeY - h * 0.018f), Offset(cx + eyeX - w * 0.028f, eyeY + h * 0.018f), w * 0.024f, StrokeCap.Round)
            }
            mood == PipMood.FEVER -> {
                // Locked-in glowing star eyes when Capy hits Fever!
                drawCircle(eyeDark, w * 0.042f, Offset(cx - eyeX, eyeY))
                drawCircle(eyeDark, w * 0.042f, Offset(cx + eyeX, eyeY))
                drawStarSpark(Offset(cx - eyeX, eyeY), w * 0.036f, Color(0xFFFDE047))
                drawStarSpark(Offset(cx + eyeX, eyeY), w * 0.036f, Color(0xFFFDE047))
            }
            else -> {
                // Iconic half-lidded chill capybara eyes (dark warm oval + flat upper eyelid line!)
                val er = w * 0.038f
                drawCircle(eyeDark, er, Offset(cx - eyeX, eyeY + h * 0.004f))
                drawCircle(eyeDark, er, Offset(cx + eyeX, eyeY + h * 0.004f))
                drawCircle(Color.White, er * 0.34f, Offset(cx - eyeX - er * 0.25f, eyeY))
                drawCircle(Color.White, er * 0.34f, Offset(cx + eyeX - er * 0.25f, eyeY))
                // Flat relaxed upper lid bar
                drawLine(
                    color = eyeDark,
                    start = Offset(cx - eyeX - er * 1.25f, eyeY - er * 0.58f),
                    end = Offset(cx - eyeX + er * 1.25f, eyeY - er * 0.45f),
                    strokeWidth = (w * 0.024f).coerceAtLeast(1.4f),
                    cap = StrokeCap.Round
                )
                drawLine(
                    color = eyeDark,
                    start = Offset(cx + eyeX - er * 1.25f, eyeY - er * 0.45f),
                    end = Offset(cx + eyeX + er * 1.25f, eyeY - er * 0.58f),
                    strokeWidth = (w * 0.024f).coerceAtLeast(1.4f),
                    cap = StrokeCap.Round
                )
            }
        }

        // 7. Equippable Hats (with default signature Yuzu Tangerine balanced on Capy's head!)
        if (effectiveHat == "hat_none") {
            val yuzuHop = if (isTrickExcited || mood == PipMood.CHEER || mood == PipMood.VICTORY) {
                -abs(sin(fxPhase * 3f)) * h * 0.045f
            } else {
                sin(fxPhase * 2f) * h * 0.006f
            }
            val yuzuCenter = Offset(cx, headTop - h * 0.042f + yuzuHop)
            drawOval(
                color = Color(0xFFF59E0B),
                topLeft = Offset(yuzuCenter.x - w * 0.085f, yuzuCenter.y - h * 0.062f),
                size = Size(w * 0.17f, h * 0.135f)
            )
            drawOval(
                color = Color(0xFFFDE047).copy(alpha = 0.55f),
                topLeft = Offset(yuzuCenter.x - w * 0.055f, yuzuCenter.y - h * 0.045f),
                size = Size(w * 0.065f, h * 0.045f)
            )
            // Fresh green citrus leaf
            val leaf = Path().apply {
                moveTo(yuzuCenter.x, yuzuCenter.y - h * 0.058f)
                quadraticTo(yuzuCenter.x + w * 0.055f, yuzuCenter.y - h * 0.11f, yuzuCenter.x + w * 0.085f, yuzuCenter.y - h * 0.065f)
                quadraticTo(yuzuCenter.x + w * 0.045f, yuzuCenter.y - h * 0.042f, yuzuCenter.x, yuzuCenter.y - h * 0.058f)
                close()
            }
            drawPath(leaf, Color(0xFF22C55E))
        } else {
            drawMascotHat(effectiveHat, "mascot_pebble", cx, headTop, headW, eyeY, w, h)
        }
    }
}

/**
 * 3. BYTE ("mascot_bloop"): Pure Quantized 8-Bit Arcade Pixel Bot
 * Every rectangle snaps cleanly to pixel blocks (zero curves!), 2-step discrete NES bounce, live CRT visor!
 */
private fun DrawScope.drawBytePixelBot(
    coat: MascotCoatColors,
    mood: PipMood,
    effectiveHat: String,
    isBlinking: Boolean,
    fxPhase: Float,
    jumpVal: Float,
    tiltDeg: Float,
    scaleVal: Float,
    isTrickExcited: Boolean,
    w: Float,
    h: Float
) {
    val cx = w * 0.5f
    val px = (w / 18f) * scaleVal
    val py = (h / 18f) * scaleVal

    // Quantized 2-step discrete pixel hop! Snaps cleanly like an 8-bit sprite!
    val stepTick = ((fxPhase / PI).toInt() % 2)
    val pixelHop = if (mood == PipMood.FEVER || mood == PipMood.VICTORY) -stepTick * py * 0.85f else -stepTick * py * 0.45f
    val dy = pixelHop - jumpVal * h * 0.09f

    // Crisp rectangular pixel shadow (zero oval!)
    val shFactor = if (stepTick == 1 || jumpVal > 0.1f) 0.78f else 1f
    drawRect(
        color = Color(0xFF0F172A).copy(alpha = 0.16f),
        topLeft = Offset(cx - 5f * px * shFactor, h * 0.88f),
        size = Size(10f * px * shFactor, py * 0.9f)
    )

    // Floating 8-bit ambient pixels beside Byte
    val bitAlpha = 0.45f + 0.5f * ((stepTick xor 1).toFloat())
    drawRect(coat.accent.copy(alpha = bitAlpha), Offset(w * 0.09f, h * (0.28f - stepTick * 0.04f)), Size(px * 0.9f, py * 0.9f))
    drawRect(coat.body.copy(alpha = 0.75f), Offset(w * 0.86f, h * (0.64f - stepTick * 0.03f)), Size(px * 0.9f, py * 0.9f))

    rotate(degrees = tiltDeg, pivot = Offset(cx, h * 0.56f)) {
        val bodyLeft = cx - 5f * px
        val headTop = h * 0.30f + dy

        // Pixel Antenna
        val ledOn = (fxPhase / (PI * 0.5)).toInt() % 2 == 0
        drawRect(coat.shade, Offset(cx - 0.5f * px, headTop - 2.3f * py), Size(px, 2.3f * py))
        drawRect(
            color = if (ledOn || mood == PipMood.FEVER) Color(0xFFFDE047) else coat.accent,
            topLeft = Offset(cx - 0.9f * px, headTop - 3.6f * py),
            size = Size(1.8f * px, 1.5f * py)
        )

        // Pixel Side Ears / Bolts
        drawRect(coat.shade, Offset(bodyLeft - 1.1f * px, headTop + 2.2f * py), Size(1.1f * px, 2.6f * py))
        drawRect(coat.shade, Offset(bodyLeft + 10f * px, headTop + 2.2f * py), Size(1.1f * px, 2.6f * py))

        // Pixel Arms (raise up sharply on Cheer/Fever/Trick!)
        val armY = if (mood == PipMood.CHEER || mood == PipMood.VICTORY || mood == PipMood.FEVER || isTrickExcited) {
            headTop + 3.0f * py
        } else {
            headTop + 5.6f * py + stepTick * py * 0.4f
        }
        drawRect(coat.shade, Offset(bodyLeft - 1.8f * px, armY), Size(1.8f * px, 2.5f * py))
        drawRect(coat.accent, Offset(bodyLeft - 1.8f * px, armY + 1.8f * py), Size(1.8f * px, 0.9f * py))
        drawRect(coat.shade, Offset(bodyLeft + 10f * px, armY), Size(1.8f * px, 2.5f * py))
        drawRect(coat.accent, Offset(bodyLeft + 10f * px, armY + 1.8f * py), Size(1.8f * px, 0.9f * py))

        // Pixel Boots
        val bootY = headTop + 9.2f * py
        drawRect(Color(0xFF0F172A), Offset(cx - 3.6f * px, bootY), Size(2.4f * px, 1.3f * py))
        drawRect(Color(0xFF0F172A), Offset(cx + 1.2f * px, bootY), Size(2.4f * px, 1.3f * py))

        // Main Blocky Pixel Chassis (Stepped silhouette: dark border + main body + belly chest bar)
        drawRect(coat.shade, Offset(bodyLeft - 0.4f * px, headTop + 0.4f * py), Size(10.8f * px, 9.2f * py))
        drawRect(coat.body, Offset(bodyLeft, headTop), Size(10f * px, 8.8f * py))
        // Crisp 8-bit highlight edge on top-left
        drawRect(coat.belly.copy(alpha = 0.55f), Offset(bodyLeft, headTop), Size(10f * px, 0.7f * py))

        // Lower Pixel Belly Panel
        drawRect(coat.belly, Offset(cx - 3.4f * px, headTop + 5.7f * py), Size(6.8f * px, 2.4f * py))
        drawRect(coat.accent, Offset(cx - 2.4f * px, headTop + 6.4f * py), Size(1.4f * px, 1.0f * py))
        drawRect(Color(0xFFFDE047), Offset(cx + 1.0f * px, headTop + 6.4f * py), Size(1.4f * px, 1.0f * py))

        // Dark CRT Pixel Visor Screen
        val visorLeft = cx - 4.0f * px
        val visorTop = headTop + 1.4f * py
        val visorW = 8.0f * px
        val visorH = 3.6f * py
        drawRect(Color(0xFF090F1C), Offset(visorLeft, visorTop), Size(visorW, visorH))

        val eyeColor = if (mood == PipMood.OOPS) Color(0xFFFB7185) else coat.accent
        val eyeY = visorTop + 1.1f * py
        val eyeLx = cx - 2.4f * px
        val eyeRx = cx + 1.2f * px

        when {
            mood == PipMood.FEVER -> {
                // Live 4-bar 8-bit arcade equalizer inside CRT visor!
                for (b in 0 until 4) {
                    val bars = (1 + ((stepTick + b) % 3)) * 0.75f
                    drawRect(
                        color = if (b % 2 == 0) Color(0xFFA3E635) else Color(0xFF38BDF8),
                        topLeft = Offset(visorLeft + (0.8f + b * 1.8f) * px, visorTop + visorH - (0.5f + bars) * py),
                        size = Size(1.2f * px, bars * py)
                    )
                }
            }
            mood == PipMood.CHEER || mood == PipMood.VICTORY -> {
                // 8-bit stepped ^ ^ pixel eyes
                drawRect(eyeColor, Offset(eyeLx - 0.4f * px, eyeY + 0.6f * py), Size(0.7f * px, 0.7f * py))
                drawRect(eyeColor, Offset(eyeLx + 0.3f * px, eyeY), Size(0.7f * px, 0.7f * py))
                drawRect(eyeColor, Offset(eyeLx + 1.0f * px, eyeY + 0.6f * py), Size(0.7f * px, 0.7f * py))

                drawRect(eyeColor, Offset(eyeRx - 0.4f * px, eyeY + 0.6f * py), Size(0.7f * px, 0.7f * py))
                drawRect(eyeColor, Offset(eyeRx + 0.3f * px, eyeY), Size(0.7f * px, 0.7f * py))
                drawRect(eyeColor, Offset(eyeRx + 1.0f * px, eyeY + 0.6f * py), Size(0.7f * px, 0.7f * py))
            }
            isBlinking -> {
                drawRect(eyeColor, Offset(eyeLx, eyeY + 0.7f * py), Size(1.5f * px, 0.6f * py))
                drawRect(eyeColor, Offset(eyeRx, eyeY + 0.7f * py), Size(1.5f * px, 0.6f * py))
            }
            mood == PipMood.OOPS -> {
                // 8-bit X X eyes
                drawRect(eyeColor, Offset(eyeLx, eyeY), Size(0.6f * px, 0.6f * py))
                drawRect(eyeColor, Offset(eyeLx + 1.0f * px, eyeY), Size(0.6f * px, 0.6f * py))
                drawRect(eyeColor, Offset(eyeLx + 0.5f * px, eyeY + 0.5f * py), Size(0.6f * px, 0.6f * py))
                drawRect(eyeColor, Offset(eyeLx, eyeY + 1.0f * py), Size(0.6f * px, 0.6f * py))
                drawRect(eyeColor, Offset(eyeLx + 1.0f * px, eyeY + 1.0f * py), Size(0.6f * px, 0.6f * py))

                drawRect(eyeColor, Offset(eyeRx, eyeY), Size(0.6f * px, 0.6f * py))
                drawRect(eyeColor, Offset(eyeRx + 1.0f * px, eyeY), Size(0.6f * px, 0.6f * py))
                drawRect(eyeColor, Offset(eyeRx + 0.5f * px, eyeY + 0.5f * py), Size(0.6f * px, 0.6f * py))
                drawRect(eyeColor, Offset(eyeRx, eyeY + 1.0f * py), Size(0.6f * px, 0.6f * py))
                drawRect(eyeColor, Offset(eyeRx + 1.0f * px, eyeY + 1.0f * py), Size(0.6f * px, 0.6f * py))
            }
            else -> {
                drawRect(eyeColor, Offset(eyeLx, eyeY), Size(1.4f * px, 1.7f * py))
                drawRect(eyeColor, Offset(eyeRx, eyeY), Size(1.4f * px, 1.7f * py))
                drawRect(Color.White, Offset(eyeLx + 0.2f * px, eyeY + 0.2f * py), Size(0.55f * px, 0.55f * py))
                drawRect(Color.White, Offset(eyeRx + 0.2f * px, eyeY + 0.2f * py), Size(0.55f * px, 0.55f * py))
            }
        }

        // Equippable Hats (aligned cleanly to Byte's boxy pixel top!)
        drawMascotHat(effectiveHat, "mascot_bloop", cx, headTop, 10f * px, visorTop + visorH * 0.5f, w, h)
    }
}

/**
 * 4. LUMI ("mascot_astro"): Neon Bioluminescent Starlight Axolotl
 * Cute wide gummy axolotl head, 6 independently fluttering external feathery gill stalks (3 per side)
 * with glowing bioluminescent tips, translucent wavy tail fin, stubby waving paws, and starry eyes!
 */
private fun DrawScope.drawLumiStarlightAxolotl(
    coat: MascotCoatColors,
    mood: PipMood,
    effectiveHat: String,
    isBlinking: Boolean,
    breath: Float,
    fxPhase: Float,
    jumpVal: Float,
    tiltDeg: Float,
    scaleVal: Float,
    isTrickExcited: Boolean,
    w: Float,
    h: Float
) {
    val cx = w * 0.5f
    val swimFloat = sin(fxPhase) * h * 0.034f
    val dy = swimFloat - jumpVal * h * 0.09f
    val scale = (1f + (breath - 0.5f) * 0.025f) * scaleVal

    // Bioluminescent aquatic ground reflection
    val shScale = (1f - jumpVal * 0.25f - (-swimFloat / h).coerceAtLeast(0f) * 0.7f).coerceIn(0.45f, 1f)
    drawOval(
        color = coat.accent.copy(alpha = 0.22f),
        topLeft = Offset(cx - w * 0.25f * shScale, h * 0.875f),
        size = Size(w * 0.50f * shScale, h * 0.07f * shScale)
    )

    // Soft bioluminescent aura bloom behind Lumi
    drawCircle(
        brush = Brush.radialGradient(
            colors = listOf(coat.shade.copy(alpha = 0.20f), coat.accent.copy(alpha = 0.08f), Color.Transparent),
            center = Offset(cx, h * 0.52f + dy),
            radius = w * 0.44f
        ),
        radius = w * 0.44f,
        center = Offset(cx, h * 0.52f + dy)
    )

    rotate(degrees = tiltDeg + cos(fxPhase) * 2.4f, pivot = Offset(cx, h * 0.54f + dy)) {
        val headW = w * 0.58f * scale
        val headH = h * 0.36f * scale
        val headTop = h * 0.28f + dy
        val torsoTop = headTop + headH * 0.74f
        val torsoW = headW * 0.72f
        val torsoH = h * 0.27f * scale

        // 1. Wavy Translucent Axolotl Tail Fin (swishing behind torso!)
        val tailSwish = sin(fxPhase * 2f) * w * 0.06f
        val tailOuter = Path().apply {
            moveTo(cx + torsoW * 0.10f, torsoTop + torsoH * 0.45f)
            cubicTo(
                cx + torsoW * 0.68f, torsoTop + torsoH * 0.25f,
                cx + torsoW * 0.85f + tailSwish, torsoTop - h * 0.02f,
                cx + torsoW * 0.74f + tailSwish, torsoTop + torsoH * 0.78f
            )
            cubicTo(
                cx + torsoW * 0.58f, torsoTop + torsoH * 1.05f,
                cx + torsoW * 0.28f, torsoTop + torsoH * 0.92f,
                cx + torsoW * 0.08f, torsoTop + torsoH * 0.82f
            )
            close()
        }
        drawPath(tailOuter, coat.shade.copy(alpha = 0.55f))
        drawPath(tailOuter, coat.accent.copy(alpha = 0.45f), style = Stroke(width = (w * 0.014f).coerceAtLeast(1f)))

        // 2. 6 Signature Feathery External Gill Stalks (3 on each side, fluttering with phase lag!)
        val gillSpeed = if (isTrickExcited || mood == PipMood.FEVER || mood == PipMood.CHEER) 3.2f else 1.4f
        val gillAnglesLeft = listOf(212f, 182f, 152f)
        val gillAnglesRight = listOf(-32f, -2f, 28f)
        val gillBaseY = headTop + headH * 0.46f

        fun drawGillFrond(anchor: Offset, baseDeg: Float, phaseOffset: Float, isLeft: Boolean) {
            val flutter = sin(fxPhase * gillSpeed + phaseOffset) * 9.5f
            val deg = baseDeg + if (isLeft) flutter else -flutter
            val rad = Math.toRadians(deg.toDouble())
            val len = w * 0.165f * scale
            val tip = Offset(
                anchor.x + (cos(rad) * len).toFloat(),
                anchor.y + (sin(rad) * len).toFloat()
            )
            // Feathery gill filaments along the stalk
            val perpRad1 = rad + PI * 0.32
            val perpRad2 = rad - PI * 0.32
            for (f in 1..2) {
                val frac = f * 0.34f
                val mid = Offset(
                    anchor.x + (cos(rad) * len * frac).toFloat(),
                    anchor.y + (sin(rad) * len * frac).toFloat()
                )
                val fLen = w * 0.042f
                drawLine(
                    color = coat.shade,
                    start = mid,
                    end = Offset(mid.x + (cos(perpRad1) * fLen).toFloat(), mid.y + (sin(perpRad1) * fLen).toFloat()),
                    strokeWidth = (w * 0.020f).coerceAtLeast(1.2f),
                    cap = StrokeCap.Round
                )
                drawLine(
                    color = coat.shade,
                    start = mid,
                    end = Offset(mid.x + (cos(perpRad2) * fLen).toFloat(), mid.y + (sin(perpRad2) * fLen).toFloat()),
                    strokeWidth = (w * 0.020f).coerceAtLeast(1.2f),
                    cap = StrokeCap.Round
                )
            }
            // Main gill stalk
            drawLine(
                color = coat.shade,
                start = anchor,
                end = tip,
                strokeWidth = (w * 0.036f).coerceAtLeast(2f),
                cap = StrokeCap.Round
            )
            // Bioluminescent glowing pearl tip!
            drawCircle(
                color = coat.accent.copy(alpha = 0.42f),
                radius = w * 0.034f,
                center = tip
            )
            drawCircle(
                color = coat.accent,
                radius = w * 0.020f,
                center = tip
            )
            drawCircle(
                color = Color.White,
                radius = w * 0.009f,
                center = tip
            )
        }

        val leftGillAnchor = Offset(cx - headW * 0.43f, gillBaseY)
        val rightGillAnchor = Offset(cx + headW * 0.43f, gillBaseY)
        gillAnglesLeft.forEachIndexed { idx, a ->
            drawGillFrond(leftGillAnchor, a, idx * 0.75f, isLeft = true)
        }
        gillAnglesRight.forEachIndexed { idx, a ->
            drawGillFrond(rightGillAnchor, a, idx * 0.75f, isLeft = false)
        }

        // 3. Cute Compact Axolotl Torso & Glowing Belly
        drawRoundRect(
            color = coat.shade,
            topLeft = Offset(cx - torsoW * 0.5f, torsoTop),
            size = Size(torsoW, torsoH),
            cornerRadius = CornerRadius(torsoW * 0.46f, torsoW * 0.46f)
        )
        drawRoundRect(
            color = coat.body,
            topLeft = Offset(cx - torsoW * 0.48f, torsoTop),
            size = Size(torsoW * 0.96f, torsoH * 0.94f),
            cornerRadius = CornerRadius(torsoW * 0.44f, torsoW * 0.44f)
        )
        drawOval(
            color = coat.belly,
            topLeft = Offset(cx - torsoW * 0.28f, torsoTop + torsoH * 0.16f),
            size = Size(torsoW * 0.56f, torsoH * 0.68f)
        )
        // Little glowing starlight heart on Lumi's chest
        drawStarSpark(
            Offset(cx, torsoTop + torsoH * 0.46f),
            w * (0.036f + breath * 0.008f),
            coat.accent
        )

        // Stubby little axolotl feet & waving hands
        val footY = torsoTop + torsoH * 0.78f
        drawOval(coat.shade, Offset(cx - torsoW * 0.42f, footY), Size(w * 0.11f, h * 0.065f))
        drawOval(coat.shade, Offset(cx + torsoW * 0.42f - w * 0.11f, footY), Size(w * 0.11f, h * 0.065f))

        val armLift = if (isTrickExcited || mood == PipMood.CHEER || mood == PipMood.VICTORY || mood == PipMood.FEVER) {
            -h * 0.065f
        } else {
            sin(fxPhase) * h * 0.015f
        }
        drawOval(
            color = coat.body,
            topLeft = Offset(cx - torsoW * 0.58f, torsoTop + torsoH * 0.24f + armLift),
            size = Size(w * 0.115f, h * 0.068f)
        )
        drawOval(
            color = coat.body,
            topLeft = Offset(cx + torsoW * 0.58f - w * 0.115f, torsoTop + torsoH * 0.24f + armLift),
            size = Size(w * 0.115f, h * 0.068f)
        )

        // 4. Wide, Squishy Mochi-Bean Axolotl Head
        drawRoundRect(
            color = coat.shade,
            topLeft = Offset(cx - headW * 0.5f, headTop + h * 0.015f),
            size = Size(headW, headH),
            cornerRadius = CornerRadius(headH * 0.52f, headH * 0.52f)
        )
        drawRoundRect(
            color = coat.body,
            topLeft = Offset(cx - headW * 0.5f, headTop),
            size = Size(headW, headH * 0.96f),
            cornerRadius = CornerRadius(headH * 0.50f, headH * 0.50f)
        )
        // Glossy jelly highlight across forehead
        drawOval(
            color = Color.White.copy(alpha = 0.34f),
            topLeft = Offset(cx - headW * 0.26f, headTop + headH * 0.10f),
            size = Size(headW * 0.52f, headH * 0.20f)
        )

        // Bioluminescent cheek freckles & blush
        val eyeY = headTop + headH * 0.48f
        val eyeX = headW * 0.25f
        drawOval(
            color = coat.shade.copy(alpha = 0.35f),
            topLeft = Offset(cx - headW * 0.38f, eyeY + h * 0.032f),
            size = Size(w * 0.095f, h * 0.048f)
        )
        drawOval(
            color = coat.shade.copy(alpha = 0.35f),
            topLeft = Offset(cx + headW * 0.38f - w * 0.095f, eyeY + h * 0.032f),
            size = Size(w * 0.095f, h * 0.048f)
        )
        // Cyan bioluminescent cheek dots
        drawCircle(coat.accent, w * 0.011f, Offset(cx - headW * 0.35f, eyeY + h * 0.052f))
        drawCircle(coat.accent, w * 0.011f, Offset(cx + headW * 0.35f, eyeY + h * 0.052f))

        // 5. Big Glossy Starlight Axolotl Eyes + Happy `w` Smile
        val eyeDark = Color(0xFF1E1B4B)
        when {
            mood == PipMood.CHEER || mood == PipMood.VICTORY -> {
                drawHappyArcEye(Offset(cx - eyeX, eyeY), w * 0.052f, eyeDark)
                drawHappyArcEye(Offset(cx + eyeX, eyeY), w * 0.052f, eyeDark)
            }
            isBlinking -> {
                drawLine(eyeDark, Offset(cx - eyeX - w * 0.042f, eyeY), Offset(cx - eyeX + w * 0.042f, eyeY), w * 0.025f, StrokeCap.Round)
                drawLine(eyeDark, Offset(cx + eyeX - w * 0.042f, eyeY), Offset(cx + eyeX + w * 0.042f, eyeY), w * 0.025f, StrokeCap.Round)
            }
            mood == PipMood.OOPS -> {
                drawLine(eyeDark, Offset(cx - eyeX - w * 0.03f, eyeY - h * 0.02f), Offset(cx - eyeX + w * 0.03f, eyeY + h * 0.02f), w * 0.024f, StrokeCap.Round)
                drawLine(eyeDark, Offset(cx - eyeX + w * 0.03f, eyeY - h * 0.02f), Offset(cx - eyeX - w * 0.03f, eyeY + h * 0.02f), w * 0.024f, StrokeCap.Round)
                drawLine(eyeDark, Offset(cx + eyeX - w * 0.03f, eyeY - h * 0.02f), Offset(cx + eyeX + w * 0.03f, eyeY + h * 0.02f), w * 0.024f, StrokeCap.Round)
                drawLine(eyeDark, Offset(cx + eyeX + w * 0.03f, eyeY - h * 0.02f), Offset(cx + eyeX - w * 0.03f, eyeY + h * 0.02f), w * 0.024f, StrokeCap.Round)
            }
            else -> {
                val er = w * 0.052f
                drawCircle(eyeDark, er, Offset(cx - eyeX, eyeY))
                drawCircle(eyeDark, er, Offset(cx + eyeX, eyeY))
                // Cyan lower iris shimmer
                drawCircle(coat.accent.copy(alpha = 0.75f), er * 0.45f, Offset(cx - eyeX + er * 0.15f, eyeY + er * 0.25f))
                drawCircle(coat.accent.copy(alpha = 0.75f), er * 0.45f, Offset(cx + eyeX + er * 0.15f, eyeY + er * 0.25f))
                // Big star/circle highlights
                drawCircle(Color.White, er * 0.36f, Offset(cx - eyeX - er * 0.24f, eyeY - er * 0.24f))
                drawCircle(Color.White, er * 0.36f, Offset(cx + eyeX - er * 0.24f, eyeY - er * 0.24f))
                if (mood == PipMood.FEVER) {
                    drawStarSpark(Offset(cx - eyeX, eyeY), er * 0.65f, Color(0xFFFDE047))
                    drawStarSpark(Offset(cx + eyeX, eyeY), er * 0.65f, Color(0xFFFDE047))
                }
            }
        }

        // Cute wide axolotl `w` smile
        val smileY = eyeY + h * 0.044f
        val smilePath = Path().apply {
            moveTo(cx - w * 0.055f, smileY)
            quadraticTo(cx - w * 0.027f, smileY + h * 0.026f, cx, smileY + h * 0.004f)
            quadraticTo(cx + w * 0.027f, smileY + h * 0.026f, cx + w * 0.055f, smileY)
        }
        drawPath(
            path = smilePath,
            color = eyeDark,
            style = Stroke(width = (w * 0.020f).coerceAtLeast(1.2f), cap = StrokeCap.Round)
        )

        // 6. Equippable Hats
        drawMascotHat(effectiveHat, "mascot_astro", cx, headTop, headW * 0.90f, eyeY, w, h)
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

    if (mood == PipMood.CHEER || mood == PipMood.FEVER || mood == PipMood.VICTORY) {
        drawStarSpark(Offset(w * 0.14f, h * 0.22f), w * 0.052f * s1, Color(0xFFF59E0B))
        drawStarSpark(Offset(w * 0.86f, h * 0.18f), w * 0.048f * s2, Color(0xFF38BDF8))
    }
}

private fun DrawScope.drawOrigamiDiamond(center: Offset, r: Float, color: Color) {
    val p = Path().apply {
        moveTo(center.x, center.y - r)
        lineTo(center.x + r * 0.78f, center.y)
        lineTo(center.x, center.y + r)
        lineTo(center.x - r * 0.78f, center.y)
        close()
    }
    drawPath(p, color)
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
        "hat_crown" -> {
            val primary = Color(0xFFFBBF24)
            val rim = Color(0xFFF59E0B)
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
            drawCircle(Color(0xFFEF4444), w * 0.022f, Offset(cx, baseY - ch * 0.34f))
            drawCircle(Color(0xFF38BDF8), w * 0.017f, Offset(cx - cw * 0.25f, baseY - ch * 0.26f))
            drawCircle(Color(0xFF38BDF8), w * 0.017f, Offset(cx + cw * 0.25f, baseY - ch * 0.26f))
        }
        "hat_astro_supernova" -> {
            // Lumi Exclusive: Cyber Pearl Halo (Iridescent Y2K bubble ring + floating cyan/pink pearls + starlight gem)
            val haloY = headTop - h * 0.068f
            drawOval(
                color = Color(0xFF22D3EE),
                topLeft = Offset(cx - bodyW * 0.44f, haloY - h * 0.045f),
                size = Size(bodyW * 0.88f, h * 0.09f),
                style = Stroke(w * 0.024f)
            )
            drawOval(
                color = Color(0xFFFF7EB6),
                topLeft = Offset(cx - bodyW * 0.30f, haloY - h * 0.028f),
                size = Size(bodyW * 0.60f, h * 0.056f),
                style = Stroke(w * 0.016f)
            )
            // Floating holographic pearls on the crown
            drawCircle(Color(0xFF22D3EE), w * 0.028f, Offset(cx - bodyW * 0.32f, haloY - h * 0.02f))
            drawCircle(Color.White, w * 0.011f, Offset(cx - bodyW * 0.33f, haloY - h * 0.028f))
            drawCircle(Color(0xFF22D3EE), w * 0.028f, Offset(cx + bodyW * 0.32f, haloY - h * 0.02f))
            drawCircle(Color.White, w * 0.011f, Offset(cx + bodyW * 0.31f, haloY - h * 0.028f))
            drawStarSpark(Offset(cx, haloY - h * 0.065f), w * 0.064f, Color(0xFFFF7EB6))
            drawCircle(Color.White, w * 0.020f, Offset(cx, haloY - h * 0.065f))
        }
        "hat_visor" -> {
            val vw = bodyW * 0.84f
            val vh = h * 0.145f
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
            // Capy Exclusive: Folded White Spa Onsen Head-Towel + Golden Yuzu Orange Perched on Top!
            val towelW = bodyW * 0.64f
            val towelH = h * 0.085f
            val towelTop = headTop - h * 0.045f
            drawRoundRect(
                color = Color(0xFFE2E8F0),
                topLeft = Offset(cx - towelW * 0.5f, towelTop + h * 0.01f),
                size = Size(towelW, towelH),
                cornerRadius = CornerRadius(towelH * 0.45f, towelH * 0.45f)
            )
            drawRoundRect(
                color = Color(0xFFFFFFFF),
                topLeft = Offset(cx - towelW * 0.5f, towelTop),
                size = Size(towelW, towelH * 0.88f),
                cornerRadius = CornerRadius(towelH * 0.45f, towelH * 0.45f)
            )
            // Subtle sky-blue spa towel stripe
            drawLine(
                color = Color(0xFF38BDF8),
                start = Offset(cx - towelW * 0.36f, towelTop + towelH * 0.44f),
                end = Offset(cx + towelW * 0.36f, towelTop + towelH * 0.44f),
                strokeWidth = (w * 0.016f).coerceAtLeast(1f),
                cap = StrokeCap.Round
            )
            // Yuzu citrus sitting proudly on the folded towel
            val yuzuY = towelTop - h * 0.055f
            drawOval(
                color = Color(0xFFF59E0B),
                topLeft = Offset(cx - w * 0.085f, yuzuY),
                size = Size(w * 0.17f, h * 0.13f)
            )
            drawCircle(Color(0xFF22C55E), w * 0.026f, Offset(cx + w * 0.035f, yuzuY))
        }
        "hat_bloop_tiara" -> {
            // Byte Exclusive: Stepped 8-Bit Golden Arcade Pixel Crown!
            val px = (w / 18f)
            val py = (h / 18f)
            val baseY = headTop - 0.1f * py
            val gold = Color(0xFFFACC15)
            val goldShade = Color(0xFFCA8A04)
            drawRect(goldShade, Offset(cx - 3.6f * px, baseY - 1.1f * py), Size(7.2f * px, 1.2f * py))
            drawRect(gold, Offset(cx - 3.6f * px, baseY - 2.1f * py), Size(1.5f * px, 1.4f * py))
            drawRect(gold, Offset(cx - 0.9f * px, baseY - 2.9f * py), Size(1.8f * px, 2.2f * py))
            drawRect(gold, Offset(cx + 2.1f * px, baseY - 2.1f * py), Size(1.5f * px, 1.4f * py))
            // Ruby pixel gem
            drawRect(Color(0xFFEF4444), Offset(cx - 0.5f * px, baseY - 1.7f * py), Size(1.0f * px, 0.9f * py))
        }
        "hat_nyx_eclipse" -> {
            // Nyx Trial Signature: Levitating Crimson-Obsidian Blood Eclipse Crown
            val crownY = headTop - h * 0.045f
            val cw = bodyW * 0.58f
            val crown = Path().apply {
                moveTo(cx - cw * 0.46f, crownY + h * 0.02f)
                lineTo(cx - cw * 0.54f, crownY - h * 0.09f)
                lineTo(cx - cw * 0.22f, crownY - h * 0.03f)
                lineTo(cx, crownY - h * 0.145f)
                lineTo(cx + cw * 0.22f, crownY - h * 0.03f)
                lineTo(cx + cw * 0.54f, crownY - h * 0.09f)
                lineTo(cx + cw * 0.46f, crownY + h * 0.02f)
                quadraticTo(cx, crownY + h * 0.05f, cx - cw * 0.46f, crownY + h * 0.02f)
                close()
            }
            drawPath(crown, Color(0xFF090312))
            drawPath(crown, Color(0xFFF43F5E), style = Stroke(w * 0.017f, join = StrokeJoin.Round))
            drawCircle(Color(0xFFF43F5E), w * 0.046f, Offset(cx, crownY - h * 0.075f))
            drawCircle(Color(0xFF090312), w * 0.028f, Offset(cx, crownY - h * 0.075f))
            drawOrigamiDiamond(Offset(cx, crownY - h * 0.01f), w * 0.026f, Color(0xFFFACC15))
        }
        "hat_shen_celestial" -> {
            // Shen Trial Signature: Imperial Golden Dragon-Cloud Diadem with Jade Sun-Pearl
            val haloY = headTop - h * 0.035f
            val cw = bodyW * 0.62f
            val band = Path().apply {
                moveTo(cx - cw * 0.48f, haloY + h * 0.02f)
                quadraticTo(cx, haloY - h * 0.06f, cx + cw * 0.48f, haloY + h * 0.02f)
                quadraticTo(cx, haloY + h * 0.04f, cx - cw * 0.48f, haloY + h * 0.02f)
                close()
            }
            drawPath(band, Color(0xFFFACC15))
            drawPath(band, Color(0xFF091526), style = Stroke(w * 0.014f))
            drawCircle(Color(0xFFFACC15), w * 0.056f, Offset(cx, haloY - h * 0.035f))
            drawCircle(Color(0xFF091526), w * 0.056f, Offset(cx, haloY - h * 0.035f), style = Stroke(w * 0.014f))
            drawCircle(Color(0xFF10B981), w * 0.036f, Offset(cx, haloY - h * 0.035f))
            drawCircle(Color.White, w * 0.013f, Offset(cx - w * 0.012f, haloY - h * 0.046f))
        }
        "hat_kuro_kitsune" -> {
            // Aether Trial Signature: Celestial Torii-Sun Diadem with Winged Gold Crests
            val diademY = headTop - h * 0.01f
            val dw = bodyW * 0.64f
            for (side in listOf(-1f, 1f)) {
                val wingCrest = Path().apply {
                    moveTo(cx + side * dw * 0.10f, diademY)
                    quadraticTo(cx + side * dw * 0.44f, diademY - h * 0.11f, cx + side * dw * 0.54f, diademY - h * 0.035f)
                    quadraticTo(cx + side * dw * 0.36f, diademY + h * 0.025f, cx + side * dw * 0.10f, diademY + h * 0.02f)
                    close()
                }
                drawPath(wingCrest, Color(0xFFFACC15))
                drawPath(wingCrest, Color(0xFF1E1B4B), style = Stroke(w * 0.012f))
            }
            drawCircle(Color(0xFFF43F5E), w * 0.046f, Offset(cx, diademY - h * 0.025f))
            drawCircle(Color(0xFFFACC15), w * 0.046f, Offset(cx, diademY - h * 0.025f), style = Stroke(w * 0.014f))
            drawStarSpark(Offset(cx, diademY - h * 0.025f), w * 0.032f, Color.White)
        }
        else -> {
            if (mascotId == "mascot_pip") {
                drawMiniBolt(Offset(cx + w * 0.01f, headTop - h * 0.06f), w * 0.065f, Color(0xFFFBBF24))
            }
        }
    }
}

// =========================================================================================
// 5. NYX ("mascot_nyx" — EVIL): Hellfire Archfiend (Hollow Knight × Cult of the Lamb Style)
//    Cohesive designer-chibi dark fantasy boss rig:
//    - Barbed spade-tipped whipping demon tail
//    - Articulated 3-ribbed leathery bat wings with bone thumb-claws & scalloped webbing
//    - Grounded clawed fiend boots, ribbed torso with pulsing Cursed Soul-Heart, & high gothic collar cape
//    - Sculpted fiend cranium crowned by a carved Bone-Porcelain Upper Skull Mask & Crimson Ritual Slash
//    - Massive tiered swept-back archfiend horns with armor bands & molten rim light
//    - Full mood-reactive predatory eyes, fangs, & 2.5D Z-sorted orbiting hellfire soul-flames
// =========================================================================================
private fun DrawScope.drawNyxVoidReaper(
    coat: MascotCoatColors,
    mood: PipMood,
    effectiveHat: String,
    isBlinking: Boolean,
    breath: Float,
    fxPhase: Float,
    jumpVal: Float,
    tiltDeg: Float,
    scaleVal: Float,
    isTrickExcited: Boolean,
    w: Float,
    h: Float
) {
    val cx = w * 0.5f
    val excited = mood == PipMood.CHEER || mood == PipMood.VICTORY || mood == PipMood.FEVER || isTrickExcited
    val hoverY = sin(fxPhase * 1.25f) * h * 0.024f - jumpVal * h * 0.090f
    val pulseGlow = 0.75f + 0.25f * sin(fxPhase * 2.2f)
    val wingFlapDeg = sin(fxPhase * 1.8f) * 9f + (if (excited) 11f else 0f)

    val obsidianInk = Color(0xFF07030D)
    val darkPlum = coat.body
    val crimsonFire = Color(0xFFF43F5E)
    val deepCrimson = Color(0xFF881337)
    val boneWhite = Color(0xFFF8FAFC)
    val boneShade = Color(0xFFCBD5E1)
    val soulGold = Color(0xFFFACC15)

    // 1. Abyssal Ritual Ground Shadow & Rising Hellfire Embers
    val shScale = (1f - jumpVal * 0.22f).coerceIn(0.5f, 1f)
    drawOval(
        brush = Brush.radialGradient(
            colors = listOf(crimsonFire.copy(alpha = 0.38f), obsidianInk.copy(alpha = 0.28f), Color.Transparent),
            center = Offset(cx, h * 0.885f),
            radius = w * 0.34f * shScale
        ),
        topLeft = Offset(cx - w * 0.32f * shScale, h * 0.845f),
        size = Size(w * 0.64f * shScale, h * 0.08f * shScale)
    )

    rotate(degrees = tiltDeg + sin(fxPhase * 0.8f) * 1.8f, pivot = Offset(cx, h * 0.55f)) {
        val headTop = h * 0.24f + hoverY
        val headW = w * 0.54f * scaleVal
        val headH = h * 0.34f * scaleVal
        val torsoTop = headTop + headH * 0.78f
        val torsoW = w * 0.48f * scaleVal
        val torsoH = h * 0.29f * scaleVal

        // Helper for 2.5D Z-sorted orbiting soul-flame lanterns
        fun drawSoulFlameWisp(i: Int) {
            val angle = fxPhase * 1.4f + i * (2.0 * PI / 3.0)
            val wx = cx + (cos(angle) * w * 0.41f).toFloat()
            val wy = headTop + h * 0.30f + (sin(angle) * h * 0.12f).toFloat()
            val wispCol = if (i % 2 == 0) crimsonFire else Color(0xFFA855F7)
            val wr = w * 0.038f * (0.85f + 0.18f * pulseGlow)
            val flame = Path().apply {
                moveTo(wx - wr, wy)
                quadraticTo(wx - wr * 0.4f, wy - wr * 2.2f, wx + sin(fxPhase * 3f + i) * wr * 0.4f, wy - wr * 2.9f)
                quadraticTo(wx + wr * 0.9f, wy - wr * 1.3f, wx + wr, wy)
                close()
            }
            drawCircle(wispCol.copy(alpha = 0.28f), wr * 1.8f, Offset(wx, wy - wr * 0.5f))
            drawPath(flame, wispCol.copy(alpha = 0.88f))
            drawCircle(wispCol, wr, Offset(wx, wy))
            drawCircle(Color.White, wr * 0.48f, Offset(wx, wy))
        }

        // Back-layer 2.5D soul-flames
        for (i in 0 until 3) {
            val angle = fxPhase * 1.4f + i * (2.0 * PI / 3.0)
            if (sin(angle) < 0.0) drawSoulFlameWisp(i)
        }

        // 2. Whipping Spade-Tipped Demon Tail (sculpted tapered volume + barbed spade head!)
        val tailSwish = sin(fxPhase * 2.2f) * w * 0.045f
        val tailBaseX = cx + torsoW * 0.25f
        val tailBaseY = torsoTop + torsoH * 0.72f
        val tailTipX = cx + w * 0.39f + tailSwish
        val tailTipY = torsoTop + torsoH * 0.18f - tailSwish * 0.4f
        val tailPath = Path().apply {
            moveTo(tailBaseX, tailBaseY - h * 0.025f)
            cubicTo(
                cx + w * 0.34f, tailBaseY + h * 0.04f,
                cx + w * 0.42f + tailSwish, torsoTop + torsoH * 0.50f,
                tailTipX, tailTipY
            )
            cubicTo(
                cx + w * 0.46f + tailSwish, torsoTop + torsoH * 0.54f,
                cx + w * 0.36f, tailBaseY + h * 0.09f,
                tailBaseX, tailBaseY + h * 0.025f
            )
            close()
        }
        drawPath(tailPath, obsidianInk)
        drawPath(tailPath, crimsonFire.copy(alpha = 0.65f), style = Stroke(w * 0.010f))
        // Barbed crimson demon spade at tail tip
        val spade = Path().apply {
            moveTo(tailTipX, tailTipY - h * 0.055f)
            lineTo(tailTipX + w * 0.052f, tailTipY + h * 0.012f)
            lineTo(tailTipX + w * 0.012f, tailTipY - h * 0.002f)
            lineTo(tailTipX, tailTipY + h * 0.032f)
            lineTo(tailTipX - w * 0.012f, tailTipY - h * 0.002f)
            lineTo(tailTipX - w * 0.052f, tailTipY + h * 0.012f)
            close()
        }
        drawPath(spade, crimsonFire)
        drawPath(spade, obsidianInk, style = Stroke(w * 0.012f, join = StrokeJoin.Round))

        // 3. Articulated 3-Ribbed Bat Wings with Bone Thumb-Claws & Scalloped Webbing
        for (side in listOf(-1f, 1f)) {
            val pivotX = cx + side * torsoW * 0.32f
            val pivotY = torsoTop + h * 0.04f
            rotate(degrees = side * wingFlapDeg, pivot = Offset(pivotX, pivotY)) {
                val apexX = cx + side * w * 0.38f
                val apexY = headTop + h * 0.06f
                val outerTipX = cx + side * w * 0.47f
                val outerTipY = torsoTop + h * 0.04f
                val midTipX = cx + side * w * 0.42f
                val midTipY = torsoTop + h * 0.21f
                val innerTipX = cx + side * w * 0.28f
                val innerTipY = torsoTop + h * 0.25f

                val wingMembrane = Path().apply {
                    moveTo(pivotX, pivotY)
                    quadraticTo(cx + side * w * 0.25f, headTop + h * 0.12f, apexX, apexY)
                    quadraticTo(cx + side * w * 0.44f, headTop + h * 0.14f, outerTipX, outerTipY)
                    quadraticTo(cx + side * w * 0.39f, torsoTop + h * 0.11f, midTipX, midTipY)
                    quadraticTo(cx + side * w * 0.33f, torsoTop + h * 0.17f, innerTipX, innerTipY)
                    quadraticTo(cx + side * w * 0.22f, torsoTop + h * 0.16f, pivotX, pivotY + h * 0.12f)
                    close()
                }
                drawPath(
                    path = wingMembrane,
                    brush = Brush.verticalGradient(
                        colors = listOf(deepCrimson, darkPlum, obsidianInk),
                        startY = apexY,
                        endY = innerTipY
                    )
                )
                drawPath(wingMembrane, obsidianInk, style = Stroke(w * 0.018f, join = StrokeJoin.Round))
                // Upper wing bone arm & inner finger ribs
                val upperBone = Path().apply {
                    moveTo(pivotX, pivotY)
                    quadraticTo(cx + side * w * 0.25f, headTop + h * 0.12f, apexX, apexY)
                    lineTo(outerTipX, outerTipY)
                }
                drawPath(upperBone, crimsonFire, style = Stroke(w * 0.016f, cap = StrokeCap.Round, join = StrokeJoin.Round))
                drawLine(crimsonFire.copy(alpha = 0.75f), Offset(apexX, apexY), Offset(midTipX, midTipY), w * 0.012f, StrokeCap.Round)
                drawLine(crimsonFire.copy(alpha = 0.65f), Offset(apexX, apexY), Offset(innerTipX, innerTipY), w * 0.011f, StrokeCap.Round)
                // Bone-white wing thumb claw at apex
                val thumbClaw = Path().apply {
                    moveTo(apexX - side * w * 0.015f, apexY + h * 0.01f)
                    lineTo(apexX + side * w * 0.022f, apexY - h * 0.048f)
                    lineTo(apexX + side * w * 0.018f, apexY + h * 0.015f)
                    close()
                }
                drawPath(thumbClaw, boneWhite)
            }
        }

        // 4. Grounded Clawed Fiend Boots, Ribbed Torso & Upturned Gothic Collar Cape
        val footY = torsoTop + torsoH - h * 0.02f
        for (side in listOf(-1f, 1f)) {
            val fx = cx + side * torsoW * 0.24f
            drawRoundRect(
                color = obsidianInk,
                topLeft = Offset(fx - w * 0.065f, footY),
                size = Size(w * 0.13f, h * 0.075f),
                cornerRadius = CornerRadius(w * 0.05f, w * 0.05f)
            )
            // Crimson boot talon tips
            drawCircle(crimsonFire, w * 0.014f, Offset(fx - w * 0.028f, footY + h * 0.062f))
            drawCircle(crimsonFire, w * 0.014f, Offset(fx + w * 0.028f, footY + h * 0.062f))
        }

        // High-Collared Vampire/Archfiend Cape & Ribbed Chest Armor
        val capePath = Path().apply {
            // Left upturned gothic collar peak
            moveTo(cx - torsoW * 0.56f, torsoTop - h * 0.07f)
            lineTo(cx - torsoW * 0.25f, torsoTop + h * 0.03f)
            lineTo(cx + torsoW * 0.25f, torsoTop + h * 0.03f)
            // Right upturned gothic collar peak
            lineTo(cx + torsoW * 0.56f, torsoTop - h * 0.07f)
            // Flared cape sides down to scalloped hem
            cubicTo(
                cx + torsoW * 0.64f, torsoTop + torsoH * 0.35f,
                cx + torsoW * 0.68f, torsoTop + torsoH * 0.78f,
                cx + torsoW * 0.58f, torsoTop + torsoH * 0.96f
            )
            quadraticTo(cx + torsoW * 0.28f, torsoTop + torsoH * 0.86f, cx, torsoTop + torsoH * 1.02f)
            quadraticTo(cx - torsoW * 0.28f, torsoTop + torsoH * 0.86f, cx - torsoW * 0.58f, torsoTop + torsoH * 0.96f)
            cubicTo(
                cx - torsoW * 0.68f, torsoTop + torsoH * 0.78f,
                cx - torsoW * 0.64f, torsoTop + torsoH * 0.35f,
                cx - torsoW * 0.56f, torsoTop - h * 0.07f
            )
            close()
        }
        drawPath(
            path = capePath,
            brush = Brush.verticalGradient(
                colors = listOf(deepCrimson, darkPlum, obsidianInk),
                startY = torsoTop - h * 0.07f,
                endY = torsoTop + torsoH
            )
        )
        drawPath(capePath, obsidianInk, style = Stroke(w * 0.020f, join = StrokeJoin.Round))
        // Inner dark chest armor & Bone Rib Clasp around Pulsing Soul-Heart Core
        drawOval(
            color = obsidianInk,
            topLeft = Offset(cx - torsoW * 0.30f, torsoTop + h * 0.03f),
            size = Size(torsoW * 0.60f, torsoH * 0.76f)
        )
        for (ribRow in 0..1) {
            val ry = torsoTop + h * (0.09f + ribRow * 0.065f)
            drawArc(
                color = boneShade,
                startAngle = 15f,
                sweepAngle = 150f,
                useCenter = false,
                topLeft = Offset(cx - torsoW * 0.22f, ry),
                size = Size(torsoW * 0.44f, h * 0.055f),
                style = Stroke(w * 0.016f, cap = StrokeCap.Round)
            )
        }
        // Pulsing Crimson Soul-Heart Gem in center of chest
        drawOrigamiDiamond(Offset(cx, torsoTop + h * 0.11f), w * 0.044f * (0.9f + 0.15f * breath), crimsonFire)
        drawOrigamiDiamond(Offset(cx, torsoTop + h * 0.11f), w * 0.020f, Color.White)

        // 5. Sculpted Archfiend Head & Carved Hollow-Knight Bone-Porcelain Skull Mask
        // Lower obsidian face with flared cheek-spikes
        val facePath = Path().apply {
            moveTo(cx, headTop + h * 0.01f)
            cubicTo(
                cx + headW * 0.48f, headTop + h * 0.02f,
                cx + headW * 0.56f, headTop + headH * 0.48f,
                cx + headW * 0.52f, headTop + headH * 0.68f
            )
            // Cheek spike & tapered chin
            quadraticTo(cx + headW * 0.28f, headTop + headH * 0.98f, cx, headTop + headH * 0.98f)
            quadraticTo(cx - headW * 0.28f, headTop + headH * 0.98f, cx - headW * 0.52f, headTop + headH * 0.68f)
            cubicTo(
                cx - headW * 0.56f, headTop + headH * 0.48f,
                cx - headW * 0.48f, headTop + h * 0.02f,
                cx, headTop + h * 0.01f
            )
            close()
        }
        drawPath(facePath, obsidianInk)
        drawPath(facePath, darkPlum, style = Stroke(w * 0.018f, join = StrokeJoin.Round))

        // Carved Bone-Porcelain Upper Skull Mask (Hollow Knight / Cult of the Lamb aesthetic!)
        val skullMask = Path().apply {
            moveTo(cx, headTop - h * 0.01f)
            cubicTo(
                cx + headW * 0.46f, headTop - h * 0.01f,
                cx + headW * 0.54f, headTop + headH * 0.28f,
                cx + headW * 0.49f, headTop + headH * 0.52f
            )
            // Fierce sculpted V-brow arch over the eyes
            quadraticTo(cx + headW * 0.24f, headTop + headH * 0.34f, cx, headTop + headH * 0.52f)
            quadraticTo(cx - headW * 0.24f, headTop + headH * 0.34f, cx - headW * 0.49f, headTop + headH * 0.52f)
            cubicTo(
                cx - headW * 0.54f, headTop + headH * 0.28f,
                cx - headW * 0.46f, headTop - h * 0.01f,
                cx, headTop - h * 0.01f
            )
            close()
        }
        drawPath(
            path = skullMask,
            brush = Brush.verticalGradient(
                colors = listOf(boneWhite, boneShade),
                startY = headTop,
                endY = headTop + headH * 0.52f
            )
        )
        drawPath(skullMask, obsidianInk, style = Stroke(w * 0.020f, join = StrokeJoin.Round))

        // Glowing Crimson Ritual Slash & Third-Eye Rune carved down the center of the bone mask
        val runeY = headTop + headH * 0.22f
        drawOrigamiDiamond(
            center = Offset(cx, runeY),
            r = w * (if (mood == PipMood.FEVER) 0.052f else 0.038f),
            color = if (mood == PipMood.FEVER) soulGold else crimsonFire
        )
        drawLine(
            color = crimsonFire,
            start = Offset(cx, headTop + headH * 0.05f),
            end = Offset(cx, headTop + headH * 0.40f),
            strokeWidth = w * 0.016f,
            cap = StrokeCap.Round
        )

        // 6. Massive Tiered Swept-Back Archfiend Horns with Carved Armor Bands & Crimson Rim Light
        for (side in listOf(-1f, 1f)) {
            val hornPath = Path().apply {
                moveTo(cx + side * headW * 0.28f, headTop + headH * 0.16f)
                cubicTo(
                    cx + side * headW * 0.68f, headTop + headH * 0.02f,
                    cx + side * headW * 0.78f, headTop - h * 0.16f,
                    cx + side * headW * 0.42f, headTop - h * 0.23f
                )
                cubicTo(
                    cx + side * headW * 0.52f, headTop - h * 0.10f,
                    cx + side * headW * 0.44f, headTop + h * 0.02f,
                    cx + side * headW * 0.14f, headTop + headH * 0.06f
                )
                close()
            }
            drawPath(hornPath, obsidianInk)
            // Molten crimson inner horn rim-light
            val hornRim = Path().apply {
                moveTo(cx + side * headW * 0.18f, headTop + headH * 0.07f)
                quadraticTo(
                    cx + side * headW * 0.48f, headTop - h * 0.04f,
                    cx + side * headW * 0.42f, headTop - h * 0.21f
                )
            }
            drawPath(hornRim, crimsonFire.copy(alpha = 0.90f * pulseGlow), style = Stroke(w * 0.016f, cap = StrokeCap.Round))
            // Carved horn armor ring bands
            drawLine(
                color = boneShade.copy(alpha = 0.65f),
                start = Offset(cx + side * headW * 0.34f, headTop + h * 0.02f),
                end = Offset(cx + side * headW * 0.48f, headTop + h * 0.05f),
                strokeWidth = w * 0.013f,
                cap = StrokeCap.Round
            )
        }

        // 7. Expressive Predatory Archfiend Eyes & Fanged Mouth (Full Mood Reactivity!)
        val eyeY = headTop + headH * 0.61f
        val eyeDX = headW * 0.23f
        val eyeColor = if (mood == PipMood.FEVER) soulGold else crimsonFire

        when {
            mood == PipMood.CHEER || mood == PipMood.VICTORY -> {
                for (side in listOf(-1f, 1f)) {
                    val ex = cx + side * eyeDX
                    drawHappyArcEye(Offset(ex, eyeY), w * 0.058f, eyeColor)
                }
            }
            isBlinking -> {
                drawLine(eyeColor, Offset(cx - eyeDX - w * 0.052f, eyeY), Offset(cx - eyeDX + w * 0.052f, eyeY), w * 0.024f, StrokeCap.Round)
                drawLine(eyeColor, Offset(cx + eyeDX - w * 0.052f, eyeY), Offset(cx + eyeDX + w * 0.052f, eyeY), w * 0.024f, StrokeCap.Round)
            }
            mood == PipMood.OOPS -> {
                for (side in listOf(-1f, 1f)) {
                    val ex = cx + side * eyeDX
                    drawCircle(crimsonFire, w * 0.054f, Offset(ex, eyeY), style = Stroke(w * 0.018f))
                    drawCircle(Color.White, w * 0.016f, Offset(ex, eyeY))
                }
            }
            else -> {
                for (side in listOf(-1f, 1f)) {
                    val ex = cx + side * eyeDX
                    val eyeShape = Path().apply {
                        moveTo(ex - side * w * 0.070f, eyeY + h * 0.015f)
                        quadraticTo(ex, eyeY - h * 0.056f, ex + side * w * 0.072f, eyeY - h * 0.024f)
                        quadraticTo(ex, eyeY + h * 0.042f, ex - side * w * 0.070f, eyeY + h * 0.015f)
                        close()
                    }
                    // Outer crimson glow + fiery iris fill + razor vertical slit pupil + twin catchlights
                    drawPath(eyeShape, eyeColor.copy(alpha = 0.38f), style = Stroke(w * 0.024f))
                    drawPath(eyeShape, eyeColor)
                    drawOval(
                        color = obsidianInk,
                        topLeft = Offset(ex - w * 0.011f, eyeY - h * 0.025f),
                        size = Size(w * 0.022f, h * 0.048f)
                    )
                    drawCircle(Color.White, w * 0.013f, Offset(ex - side * w * 0.018f, eyeY - h * 0.012f))
                }
            }
        }

        // Sculpted Fanged Smirk / Laughing Demon Maw (with actual triangular porcelain fangs!)
        val mouthY = headTop + headH * 0.81f
        if (excited) {
            val maw = Path().apply {
                moveTo(cx - headW * 0.22f, mouthY - h * 0.015f)
                quadraticTo(cx, mouthY + h * 0.075f, cx + headW * 0.22f, mouthY - h * 0.015f)
                close()
            }
            drawPath(maw, crimsonFire)
            for (side in listOf(-1f, 1f)) {
                val fang = Path().apply {
                    moveTo(cx + side * headW * 0.14f - w * 0.016f, mouthY - h * 0.01f)
                    lineTo(cx + side * headW * 0.14f + w * 0.016f, mouthY - h * 0.01f)
                    lineTo(cx + side * headW * 0.14f, mouthY + h * 0.028f)
                    close()
                }
                drawPath(fang, boneWhite)
            }
        } else {
            val smirk = Path().apply {
                moveTo(cx - headW * 0.19f, mouthY)
                quadraticTo(cx, mouthY + h * 0.036f, cx + headW * 0.21f, mouthY - h * 0.014f)
            }
            drawPath(smirk, crimsonFire, style = Stroke(w * 0.016f, cap = StrokeCap.Round))
            // Two overlapping triangular porcelain fangs
            for (side in listOf(-1f, 1f)) {
                val fx = cx + side * headW * 0.11f
                val fang = Path().apply {
                    moveTo(fx - w * 0.015f, mouthY + h * 0.004f)
                    lineTo(fx + w * 0.015f, mouthY + h * 0.004f)
                    lineTo(fx, mouthY + h * 0.034f)
                    close()
                }
                drawPath(fang, boneWhite)
            }
        }

        // Front-layer 2.5D soul-flames
        for (i in 0 until 3) {
            val angle = fxPhase * 1.4f + i * (2.0 * PI / 3.0)
            if (sin(angle) >= 0.0) drawSoulFlameWisp(i)
        }

        // 8. Hat / Abyssal Blood-Eclipse Crown
        drawMascotHat(effectiveHat, "mascot_nyx", cx, headTop, headW, eyeY, w, h)
    }
}

// =========================================================================================
// 6. SHEN ("mascot_shen" — DRAGON): Chibi Storm-Jade Wyrmling (Cel-Shaded Anime Dragon)
//    Cohesive full-bodied seated chibi dragon rig (Toothless / Studio Ghibli / Modern Anime style):
//    - Thick tapered bezier dragon tail curling out to the right with golden dorsal spine scales & flame tuft
//    - Fluttering mini jade-and-gold shoulder wings with golden thumb claws
//    - Seated chibi dragon torso with 5 curved golden ventral armor belly plates & grounded 3-clawed hind paws
//    - Raised front dragon paws conjuring a crackling Azure-Gold Dragon's Pearl of Thunder at the chest
//    - Sculpted draconic head with 3 flared cheek fin-frills per side, tapered golden horns, & flowing whiskers
//    - Large jewel-like multi-layered anime reptile eyes with diamond-slit pupils & full mood expressions
// =========================================================================================
private fun DrawScope.drawShenInkDragon(
    coat: MascotCoatColors,
    mood: PipMood,
    effectiveHat: String,
    isBlinking: Boolean,
    breath: Float,
    fxPhase: Float,
    jumpVal: Float,
    tiltDeg: Float,
    scaleVal: Float,
    isTrickExcited: Boolean,
    w: Float,
    h: Float
) {
    val cx = w * 0.5f
    val excited = mood == PipMood.CHEER || mood == PipMood.VICTORY || mood == PipMood.FEVER || isTrickExcited
    val floatY = sin(fxPhase * 1.3f) * h * 0.022f - jumpVal * h * 0.088f
    val waveS = sin(fxPhase * 1.9f)
    val waveC = cos(fxPhase * 1.9f)
    val wingFlap = sin(fxPhase * 2.2f) * 10f + (if (excited) 12f else 0f)

    val inkOutline = Color(0xFF071722)
    val jadeLight = Color(0xFF14B8A6)
    val jadeBody = coat.body
    val jadeShade = coat.shade
    val imperialGold = Color(0xFFFACC15)
    val amberShade = Color(0xFFD97706)
    val creamGold = Color(0xFFFEF08A)
    val thunderCyan = Color(0xFF38BDF8)

    // Ground shadow
    val shScale = (1f - jumpVal * 0.22f).coerceIn(0.48f, 1f)
    drawOval(
        color = inkOutline.copy(alpha = 0.16f),
        topLeft = Offset(cx - w * 0.30f * shScale, h * 0.875f),
        size = Size(w * 0.60f * shScale, h * 0.075f * shScale)
    )

    rotate(degrees = tiltDeg + sin(fxPhase * 0.9f) * 1.8f, pivot = Offset(cx, h * 0.56f)) {
        val headTop = h * 0.22f + floatY
        val headW = w * 0.55f * scaleVal
        val headH = h * 0.34f * scaleVal
        val torsoTop = headTop + headH * 0.76f
        val torsoW = w * 0.52f * scaleVal
        val torsoH = h * 0.34f * scaleVal

        // 1. Thick Tapered Bezier Dragon Tail with Golden Dorsal Scales & Crimson-Gold Flame Tuft
        val tailTipX = cx + w * 0.41f + waveS * w * 0.035f
        val tailTipY = torsoTop + torsoH * 0.12f + waveC * h * 0.035f
        val tailBody = Path().apply {
            moveTo(cx + torsoW * 0.20f, torsoTop + torsoH * 0.55f)
            cubicTo(
                cx + w * 0.38f, torsoTop + torsoH * 0.88f,
                cx + w * 0.48f, torsoTop + torsoH * 0.42f,
                tailTipX, tailTipY
            )
            cubicTo(
                cx + w * 0.39f, torsoTop + torsoH * 0.38f,
                cx + w * 0.32f, torsoTop + torsoH * 0.68f,
                cx + torsoW * 0.12f, torsoTop + torsoH * 0.84f
            )
            close()
        }
        drawPath(tailBody, jadeShade)
        drawPath(tailBody, inkOutline, style = Stroke(w * 0.018f, join = StrokeJoin.Round))
        // 3 Sculpted Golden Dorsal Spine Scales along the tail curve
        for (sIdx in 0..2) {
            val sx = cx + w * (0.31f + sIdx * 0.045f)
            val sy = torsoTop + torsoH * (0.58f - sIdx * 0.15f)
            drawOrigamiDiamond(Offset(sx, sy), w * 0.022f, imperialGold)
        }
        // Two-Tone Crimson & Imperial Gold Flame-Brush Tuft at Tail Tip
        val tailFlameOuter = Path().apply {
            moveTo(tailTipX, tailTipY)
            quadraticTo(tailTipX + w * 0.12f, tailTipY - h * 0.06f, tailTipX + w * 0.07f, tailTipY - h * 0.17f)
            quadraticTo(tailTipX - w * 0.04f, tailTipY - h * 0.09f, tailTipX, tailTipY)
            close()
        }
        drawPath(tailFlameOuter, Color(0xFFF43F5E))
        drawPath(tailFlameOuter, inkOutline, style = Stroke(w * 0.014f, join = StrokeJoin.Round))
        val tailFlameInner = Path().apply {
            moveTo(tailTipX, tailTipY)
            quadraticTo(tailTipX + w * 0.07f, tailTipY - h * 0.05f, tailTipX + w * 0.045f, tailTipY - h * 0.12f)
            quadraticTo(tailTipX - w * 0.01f, tailTipY - h * 0.06f, tailTipX, tailTipY)
            close()
        }
        drawPath(tailFlameInner, imperialGold)

        // 2. Fluttering Chibi Dragon Shoulder Wings (Left & Right)
        for (side in listOf(-1f, 1f)) {
            val wpX = cx + side * torsoW * 0.36f
            val wpY = torsoTop + h * 0.05f
            rotate(degrees = side * wingFlap, pivot = Offset(wpX, wpY)) {
                val wing = Path().apply {
                    moveTo(wpX, wpY)
                    quadraticTo(cx + side * w * 0.42f, torsoTop - h * 0.10f, cx + side * w * 0.46f, torsoTop + h * 0.02f)
                    quadraticTo(cx + side * w * 0.38f, torsoTop + h * 0.10f, cx + side * w * 0.40f, torsoTop + h * 0.18f)
                    quadraticTo(cx + side * w * 0.28f, torsoTop + h * 0.16f, wpX, wpY + h * 0.12f)
                    close()
                }
                drawPath(
                    path = wing,
                    brush = Brush.verticalGradient(
                        colors = listOf(jadeLight, imperialGold),
                        startY = torsoTop - h * 0.08f,
                        endY = torsoTop + h * 0.18f
                    )
                )
                drawPath(wing, inkOutline, style = Stroke(w * 0.016f, join = StrokeJoin.Round))
            }
        }

        // 3. Plump Seated Chibi Dragon Torso, Segmented Golden Armor Belly & 3-Clawed Hind Feet
        val torsoPath = Path().apply {
            moveTo(cx - torsoW * 0.34f, torsoTop)
            cubicTo(
                cx - torsoW * 0.56f, torsoTop + torsoH * 0.32f,
                cx - torsoW * 0.54f, torsoTop + torsoH * 0.92f,
                cx - torsoW * 0.24f, torsoTop + torsoH
            )
            lineTo(cx + torsoW * 0.24f, torsoTop + torsoH)
            cubicTo(
                cx + torsoW * 0.54f, torsoTop + torsoH * 0.92f,
                cx + torsoW * 0.56f, torsoTop + torsoH * 0.32f,
                cx + torsoW * 0.34f, torsoTop
            )
            close()
        }
        drawPath(
            path = torsoPath,
            brush = Brush.verticalGradient(
                colors = listOf(jadeLight, jadeBody, jadeShade),
                startY = torsoTop,
                endY = torsoTop + torsoH
            )
        )
        drawPath(torsoPath, inkOutline, style = Stroke(w * 0.020f, join = StrokeJoin.Round))

        // Sculpted Golden Dragon Ventral Belly Armor with 4 Curved Scale Bands
        val bellyW = torsoW * 0.60f
        val bellyH = torsoH * 0.82f
        val bellyTop = torsoTop + torsoH * 0.12f
        drawOval(
            brush = Brush.verticalGradient(listOf(creamGold, imperialGold, amberShade)),
            topLeft = Offset(cx - bellyW * 0.5f, bellyTop),
            size = Size(bellyW, bellyH)
        )
        drawOval(
            color = inkOutline,
            topLeft = Offset(cx - bellyW * 0.5f, bellyTop),
            size = Size(bellyW, bellyH),
            style = Stroke(w * 0.014f)
        )
        for (bandIdx in 1..3) {
            val by = bellyTop + bellyH * (bandIdx * 0.23f)
            drawArc(
                color = amberShade,
                startAngle = 20f,
                sweepAngle = 140f,
                useCenter = false,
                topLeft = Offset(cx - bellyW * 0.42f, by - h * 0.02f),
                size = Size(bellyW * 0.84f, h * 0.045f),
                style = Stroke(w * 0.013f, cap = StrokeCap.Round)
            )
        }

        // Grounded Chubby Dragon Hind Feet with 3 Golden Claws Each
        val footY = torsoTop + torsoH - h * 0.045f
        for (side in listOf(-1f, 1f)) {
            val fx = cx + side * torsoW * 0.33f
            drawOval(jadeShade, Offset(fx - w * 0.085f, footY), Size(w * 0.17f, h * 0.085f))
            drawOval(inkOutline, Offset(fx - w * 0.085f, footY), Size(w * 0.17f, h * 0.085f), style = Stroke(w * 0.016f))
            for (clawIdx in -1..1) {
                val cxClaw = fx + clawIdx * w * 0.036f
                drawCircle(creamGold, w * 0.016f, Offset(cxClaw, footY + h * 0.068f))
                drawCircle(inkOutline, w * 0.016f, Offset(cxClaw, footY + h * 0.068f), style = Stroke(w * 0.008f))
            }
        }

        // 4. Raised Front Dragon Paws Conjuring the Crackling Azure-Gold Thunder Pearl
        val pearlY = torsoTop + torsoH * 0.44f - (if (excited) h * 0.03f else 0f) + waveS * h * 0.015f
        for (side in listOf(-1f, 1f)) {
            val pawX = cx + side * torsoW * 0.28f
            val pawY = torsoTop + torsoH * 0.36f
            drawOval(jadeBody, Offset(pawX - w * 0.06f, pawY), Size(w * 0.12f, h * 0.075f))
            drawOval(inkOutline, Offset(pawX - w * 0.06f, pawY), Size(w * 0.12f, h * 0.075f), style = Stroke(w * 0.015f))
        }
        // Crackling Dragon's Pearl of Thunder hovering between Shen's front paws!
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(thunderCyan.copy(alpha = 0.58f), imperialGold.copy(alpha = 0.25f), Color.Transparent),
                center = Offset(cx, pearlY),
                radius = w * 0.12f
            ),
            radius = w * 0.12f,
            center = Offset(cx, pearlY)
        )
        drawCircle(thunderCyan, w * 0.052f, Offset(cx, pearlY))
        drawCircle(inkOutline, w * 0.052f, Offset(cx, pearlY), style = Stroke(w * 0.013f))
        drawStarSpark(Offset(cx, pearlY), w * 0.038f, creamGold)

        // 5. Sculpted Draconic Head, 3 Flared Cheek Fin-Frills, Tapered Golden Horns & Whiskers
        // 3 Swept Cheek Fin-Frills on each side of the head (Toothless / Sea-Dragon style)
        for (side in listOf(-1f, 1f)) {
            for (finIdx in 0..2) {
                val fy = headTop + headH * (0.28f + finIdx * 0.16f)
                val finLen = w * (0.13f - finIdx * 0.02f)
                val finPath = Path().apply {
                    moveTo(cx + side * headW * 0.42f, fy - h * 0.03f)
                    quadraticTo(
                        cx + side * (headW * 0.46f + finLen),
                        fy - h * 0.04f + waveS * h * 0.015f,
                        cx + side * (headW * 0.42f + finLen * 0.85f),
                        fy + h * 0.025f
                    )
                    quadraticTo(
                        cx + side * headW * 0.46f,
                        fy + h * 0.03f,
                        cx + side * headW * 0.40f,
                        fy + h * 0.02f
                    )
                    close()
                }
                drawPath(finPath, if (finIdx == 0) imperialGold else jadeLight)
                drawPath(finPath, inkOutline, style = Stroke(w * 0.013f, join = StrokeJoin.Round))
            }

            // Sculpted Tapered Imperial Gold Dragon Horns (filled bezier volume, NEVER stick lines!)
            val horn = Path().apply {
                moveTo(cx + side * headW * 0.18f, headTop + h * 0.04f)
                cubicTo(
                    cx + side * headW * 0.36f, headTop - h * 0.10f,
                    cx + side * headW * 0.56f, headTop - h * 0.16f,
                    cx + side * headW * 0.48f, headTop - h * 0.21f
                )
                cubicTo(
                    cx + side * headW * 0.62f, headTop - h * 0.10f,
                    cx + side * headW * 0.48f, headTop + h * 0.02f,
                    cx + side * headW * 0.32f, headTop + h * 0.08f
                )
                close()
            }
            drawPath(
                path = horn,
                brush = Brush.verticalGradient(listOf(creamGold, imperialGold, amberShade))
            )
            drawPath(horn, inkOutline, style = Stroke(w * 0.017f, join = StrokeJoin.Round))
        }

        // Main Sculpted Draconic Head Silhouette (broad cheekbones + rounded dragon snout jowls)
        val dragonHead = Path().apply {
            moveTo(cx, headTop)
            cubicTo(
                cx + headW * 0.44f, headTop,
                cx + headW * 0.54f, headTop + headH * 0.36f,
                cx + headW * 0.50f, headTop + headH * 0.68f
            )
            cubicTo(
                cx + headW * 0.44f, headTop + headH * 0.96f,
                cx + headW * 0.22f, headTop + headH * 1.02f,
                cx, headTop + headH * 1.02f
            )
            cubicTo(
                cx - headW * 0.22f, headTop + headH * 1.02f,
                cx - headW * 0.44f, headTop + headH * 0.96f,
                cx - headW * 0.50f, headTop + headH * 0.68f
            )
            cubicTo(
                cx - headW * 0.54f, headTop + headH * 0.36f,
                cx - headW * 0.44f, headTop,
                cx, headTop
            )
            close()
        }
        drawPath(
            path = dragonHead,
            brush = Brush.verticalGradient(
                colors = listOf(jadeLight, jadeBody, jadeShade),
                startY = headTop,
                endY = headTop + headH
            )
        )
        drawPath(dragonHead, inkOutline, style = Stroke(w * 0.021f, join = StrokeJoin.Round))

        // Forehead Golden Scale Diamond & Specular Highlight
        drawOrigamiDiamond(Offset(cx, headTop + headH * 0.20f), w * 0.036f, imperialGold)
        drawOval(
            color = Color.White.copy(alpha = 0.22f),
            topLeft = Offset(cx - headW * 0.24f, headTop + headH * 0.06f),
            size = Size(headW * 0.48f, headH * 0.14f)
        )

        // Tapered Flowing Silk-Gold Dragon Whiskers (filled bezier ribbons tapering to a point!)
        val snoutY = headTop + headH * 0.72f
        for (side in listOf(-1f, 1f)) {
            val wx0 = cx + side * headW * 0.24f
            val whiskerRibbon = Path().apply {
                moveTo(wx0, snoutY - h * 0.012f)
                cubicTo(
                    wx0 + side * w * 0.14f, snoutY - h * 0.07f + waveS * h * 0.035f,
                    wx0 + side * w * 0.24f, snoutY + h * 0.05f - waveC * h * 0.035f,
                    wx0 + side * w * 0.32f, snoutY - h * 0.02f + waveS * h * 0.045f
                )
                cubicTo(
                    wx0 + side * w * 0.23f, snoutY + h * 0.08f - waveC * h * 0.035f,
                    wx0 + side * w * 0.13f, snoutY - h * 0.03f + waveS * h * 0.035f,
                    wx0, snoutY + h * 0.014f
                )
                close()
            }
            drawPath(whiskerRibbon, imperialGold)
            drawPath(whiskerRibbon, inkOutline, style = Stroke(w * 0.011f, join = StrokeJoin.Round))
        }

        // 6. Large Jewel-Like Anime Reptile Eyes & Expressive Fanged Snout (Full Mood Reactivity!)
        val eyeY = headTop + headH * 0.49f
        val eyeDX = headW * 0.23f

        for (side in listOf(-1f, 1f)) {
            val ex = cx + side * eyeDX
            when {
                mood == PipMood.CHEER || mood == PipMood.VICTORY -> {
                    drawHappyArcEye(Offset(ex, eyeY), w * 0.058f, inkOutline)
                }
                isBlinking -> {
                    drawLine(inkOutline, Offset(ex - w * 0.052f, eyeY), Offset(ex + w * 0.052f, eyeY), w * 0.024f, StrokeCap.Round)
                }
                mood == PipMood.OOPS -> {
                    drawCircle(imperialGold, w * 0.055f, Offset(ex, eyeY))
                    drawCircle(inkOutline, w * 0.055f, Offset(ex, eyeY), style = Stroke(w * 0.015f))
                    drawCircle(inkOutline, w * 0.018f, Offset(ex, eyeY))
                }
                else -> {
                    val erX = w * 0.060f
                    val erY = h * 0.054f
                    // Jewel amber-gold iris with warm inner glow
                    drawOval(
                        brush = Brush.verticalGradient(listOf(amberShade, imperialGold, creamGold)),
                        topLeft = Offset(ex - erX, eyeY - erY),
                        size = Size(erX * 2f, erY * 2f)
                    )
                    drawOval(
                        color = inkOutline,
                        topLeft = Offset(ex - erX, eyeY - erY),
                        size = Size(erX * 2f, erY * 2f),
                        style = Stroke(w * 0.016f)
                    )
                    // Diamond-slit draconic pupil
                    drawOrigamiDiamond(Offset(ex, eyeY), w * 0.032f, inkOutline)
                    // Crisp dual anime specular catchlights
                    drawCircle(Color.White, w * 0.019f, Offset(ex - w * 0.020f, eyeY - h * 0.018f))
                    drawCircle(Color.White, w * 0.010f, Offset(ex + w * 0.018f, eyeY + h * 0.016f))
                    if (mood == PipMood.FEVER) {
                        drawStarSpark(Offset(ex, eyeY), w * 0.028f, thunderCyan)
                    }
                }
            }
            // Swept golden flame eyebrow
            val brow = Path().apply {
                moveTo(ex - side * w * 0.045f, eyeY - h * 0.052f)
                quadraticTo(ex, eyeY - h * 0.088f, ex + side * w * 0.075f, eyeY - h * 0.075f)
            }
            drawPath(brow, inkOutline, style = Stroke(w * 0.026f, cap = StrokeCap.Round))
            drawPath(brow, imperialGold, style = Stroke(w * 0.016f, cap = StrokeCap.Round))
        }

        // Cute Draconic Snout Nostrils & Proud Fanged Grin
        drawCircle(inkOutline, w * 0.012f, Offset(cx - w * 0.032f, snoutY - h * 0.018f))
        drawCircle(inkOutline, w * 0.012f, Offset(cx + w * 0.032f, snoutY - h * 0.018f))
        val grinY = headTop + headH * 0.81f
        val grin = Path().apply {
            moveTo(cx - w * 0.072f, grinY - h * 0.006f)
            quadraticTo(cx - w * 0.035f, grinY + h * 0.024f, cx, grinY + h * 0.004f)
            quadraticTo(cx + w * 0.035f, grinY + h * 0.024f, cx + w * 0.072f, grinY - h * 0.006f)
        }
        drawPath(grin, inkOutline, style = Stroke(w * 0.016f, cap = StrokeCap.Round))
        // Little white dragon fang peeking out
        val fang = Path().apply {
            moveTo(cx + w * 0.036f, grinY + h * 0.010f)
            lineTo(cx + w * 0.054f, grinY + h * 0.006f)
            lineTo(cx + w * 0.045f, grinY + h * 0.030f)
            close()
        }
        drawPath(fang, Color.White)

        // 7. Hat / Imperial Cloud Diadem
        drawMascotHat(effectiveHat, "mascot_shen", cx, headTop, headW, eyeY, w, h)
    }
}

// =========================================================================================
// 7. AETHER ("mascot_kuro" — MYTHICAL CREATURE): Astral Five-Tailed Spirit Kitsune
//    Luminous Okami × Ori Spirit-Brush Art Style:
//    - Magnificent fan of 5 billowing cosmic nebula fox-tails with starlight tips & embedded stars
//    - Graceful seated spirit-beast torso with dainty indigo-tipped paws & 3-lobed cloud-scroll fur ruff
//    - Golden sun-medallion talisman at the throat
//    - Sculpted diamond-cheek fox-spirit head with Okami crimson & gold celestial flame markings
//    - Long swept spirit ears with golden rings & levitating crystalline Astral Prism horn
//    - Mesmerizing star-sapphire anime spirit eyes with 4-point golden star pupils & full mood support
// =========================================================================================
private fun DrawScope.drawAetherMythicKirin(
    coat: MascotCoatColors,
    mood: PipMood,
    effectiveHat: String,
    isBlinking: Boolean,
    breath: Float,
    fxPhase: Float,
    jumpVal: Float,
    tiltDeg: Float,
    scaleVal: Float,
    isTrickExcited: Boolean,
    w: Float,
    h: Float
) {
    val cx = w * 0.5f
    val excited = mood == PipMood.CHEER || mood == PipMood.VICTORY || mood == PipMood.FEVER || isTrickExcited
    val soarY = sin(fxPhase * 1.25f) * h * 0.024f - jumpVal * h * 0.090f

    val spiritInk = Color(0xFF1E1B4B)
    val alabasterFur = Color(0xFFF8FAFC)
    val iceCyanShade = Color(0xFFBAE6FD)
    val starlightCyan = Color(0xFF38BDF8)
    val nebulaIndigo = Color(0xFF312E81)
    val nebulaViolet = Color(0xFF6366F1)
    val celestialGold = Color(0xFFFACC15)
    val okamiCrimson = Color(0xFFF43F5E)

    // Shimmering celestial aura ground shadow
    val shScale = (1f - jumpVal * 0.22f).coerceIn(0.48f, 1f)
    drawOval(
        brush = Brush.radialGradient(
            colors = listOf(starlightCyan.copy(alpha = 0.34f), nebulaViolet.copy(alpha = 0.14f), Color.Transparent),
            center = Offset(cx, h * 0.885f),
            radius = w * 0.34f * shScale
        ),
        topLeft = Offset(cx - w * 0.32f * shScale, h * 0.845f),
        size = Size(w * 0.64f * shScale, h * 0.075f * shScale)
    )

    rotate(degrees = tiltDeg + sin(fxPhase * 0.75f) * 1.6f, pivot = Offset(cx, h * 0.55f)) {
        val headTop = h * 0.24f + soarY
        val headW = w * 0.54f * scaleVal
        val headH = h * 0.33f * scaleVal
        val torsoTop = headTop + headH * 0.76f
        val torsoW = w * 0.44f * scaleVal
        val torsoH = h * 0.32f * scaleVal

        // 1. Magnificent Fan of 5 Billowing Cosmic Nebula Tails (Symmetrical Spirit Fan Behind Body!)
        val tailPivotX = cx
        val tailPivotY = torsoTop + torsoH * 0.65f
        val tailBaseAngles = listOf(-56f, -28f, 0f, 28f, 56f)

        tailBaseAngles.forEachIndexed { idx, baseDeg ->
            val tailSway = sin(fxPhase * 1.8f + idx * 0.75f) * (if (excited) 8.5f else 5.2f)
            rotate(degrees = baseDeg + tailSway, pivot = Offset(tailPivotX, tailPivotY)) {
                val tailLen = h * (if (idx == 2) 0.50f else if (idx == 1 || idx == 3) 0.46f else 0.42f) * scaleVal
                val tailW = w * 0.155f * scaleVal
                val tipY = tailPivotY - tailLen
                val tailPath = Path().apply {
                    moveTo(tailPivotX, tailPivotY)
                    cubicTo(
                        tailPivotX - tailW * 0.95f, tailPivotY - tailLen * 0.35f,
                        tailPivotX - tailW * 0.75f, tailPivotY - tailLen * 0.80f,
                        tailPivotX + sin(fxPhase * 2f + idx) * w * 0.018f, tipY
                    )
                    cubicTo(
                        tailPivotX + tailW * 0.75f, tailPivotY - tailLen * 0.80f,
                        tailPivotX + tailW * 0.95f, tailPivotY - tailLen * 0.35f,
                        tailPivotX, tailPivotY
                    )
                    close()
                }
                drawPath(
                    path = tailPath,
                    brush = Brush.verticalGradient(
                        colors = listOf( alabasterFur, starlightCyan, nebulaViolet, nebulaIndigo),
                        startY = tipY,
                        endY = tailPivotY
                    )
                )
                drawPath(tailPath, celestialGold.copy(alpha = 0.72f), style = Stroke(w * 0.012f, join = StrokeJoin.Round))
                // Twinkling constellation star embedded inside each nebula tail
                drawStarSpark(
                    center = Offset(tailPivotX, tailPivotY - tailLen * 0.58f),
                    r = w * 0.022f,
                    color = Color.White.copy(alpha = 0.85f)
                )
            }
        }

        // 2. Graceful Seated Spirit-Fox Torso, Dainty Indigo-Tipped Paws & Cloud-Scroll Chest Ruff
        val bodyPath = Path().apply {
            moveTo(cx - torsoW * 0.32f, torsoTop)
            cubicTo(
                cx - torsoW * 0.54f, torsoTop + torsoH * 0.38f,
                cx - torsoW * 0.48f, torsoTop + torsoH * 0.92f,
                cx - torsoW * 0.22f, torsoTop + torsoH
            )
            lineTo(cx + torsoW * 0.22f, torsoTop + torsoH)
            cubicTo(
                cx + torsoW * 0.48f, torsoTop + torsoH * 0.92f,
                cx + torsoW * 0.54f, torsoTop + torsoH * 0.38f,
                cx + torsoW * 0.32f, torsoTop
            )
            close()
        }
        drawPath(
            path = bodyPath,
            brush = Brush.verticalGradient(
                colors = listOf(alabasterFur, iceCyanShade),
                startY = torsoTop,
                endY = torsoTop + torsoH
            )
        )
        drawPath(bodyPath, spiritInk, style = Stroke(w * 0.018f, join = StrokeJoin.Round))

        // Dainty Midnight-Indigo Spirit Paws with Golden Ankle Rings at Base
        val pawY = torsoTop + torsoH - h * 0.045f
        for (side in listOf(-1f, 1f)) {
            val px = cx + side * torsoW * 0.21f
            drawOval(nebulaIndigo, Offset(px - w * 0.06f, pawY), Size(w * 0.12f, h * 0.065f))
            drawOval(spiritInk, Offset(px - w * 0.06f, pawY), Size(w * 0.12f, h * 0.065f), style = Stroke(w * 0.013f))
            drawLine(celestialGold, Offset(px - w * 0.04f, pawY + h * 0.01f), Offset(px + w * 0.04f, pawY + h * 0.01f), w * 0.014f, StrokeCap.Round)
        }

        // Lush 3-Lobed Cloud-Scroll Fur Ruff & Golden Celestial Sun-Medallion on Chest
        val ruffTop = torsoTop - h * 0.01f
        drawCircle(alabasterFur, w * 0.095f, Offset(cx - torsoW * 0.24f, ruffTop + h * 0.07f))
        drawCircle(alabasterFur, w * 0.095f, Offset(cx + torsoW * 0.24f, ruffTop + h * 0.07f))
        drawCircle(alabasterFur, w * 0.115f, Offset(cx, ruffTop + h * 0.09f))
        drawArc(
            color = spiritInk,
            startAngle = 15f,
            sweepAngle = 150f,
            useCenter = false,
            topLeft = Offset(cx - w * 0.115f, ruffTop - h * 0.01f),
            size = Size(w * 0.23f, h * 0.19f),
            style = Stroke(w * 0.016f, cap = StrokeCap.Round)
        )
        // Golden Sun-Medallion & Star-Sapphire Talisman at Throat
        drawCircle(celestialGold, w * 0.044f, Offset(cx, ruffTop + h * 0.08f))
        drawCircle(spiritInk, w * 0.044f, Offset(cx, ruffTop + h * 0.08f), style = Stroke(w * 0.012f))
        drawOrigamiDiamond(Offset(cx, ruffTop + h * 0.08f), w * 0.026f, starlightCyan)

        // 3. Tall Swept Fox-Spirit Ears with Cosmic Inner Fur & Independent Ear Flick
        val earFlick = sin(fxPhase * 2.1f) * (if (excited) 7f else 3f)
        for (side in listOf(-1f, 1f)) {
            val epX = cx + side * headW * 0.26f
            val epY = headTop + h * 0.06f
            rotate(degrees = side * (14f + earFlick), pivot = Offset(epX, epY)) {
                val earOuter = Path().apply {
                    moveTo(epX - side * w * 0.07f, epY + h * 0.04f)
                    quadraticTo(epX + side * w * 0.02f, epY - h * 0.18f, epX + side * w * 0.14f, epY - h * 0.22f)
                    quadraticTo(epX + side * w * 0.16f, epY - h * 0.04f, epX + side * w * 0.09f, epY + h * 0.08f)
                    close()
                }
                drawPath(earOuter, alabasterFur)
                drawPath(earOuter, spiritInk, style = Stroke(w * 0.018f, join = StrokeJoin.Round))
                val earInner = Path().apply {
                    moveTo(epX - side * w * 0.02f, epY + h * 0.02f)
                    lineTo(epX + side * w * 0.11f, epY - h * 0.16f)
                    lineTo(epX + side * w * 0.06f, epY + h * 0.05f)
                    close()
                }
                drawPath(earInner, nebulaIndigo)
                // Starlight cyan & gold ear tip accent
                drawCircle(celestialGold, w * 0.016f, Offset(epX + side * w * 0.13f, epY - h * 0.20f))
            }
        }

        // 4. Sculpted Diamond-Cheek Fox-Spirit Head & Okami Celestial Flame Markings
        val foxHead = Path().apply {
            moveTo(cx, headTop)
            cubicTo(
                cx + headW * 0.42f, headTop,
                cx + headW * 0.48f, headTop + headH * 0.34f,
                // Flared fox cheek-fur tuft!
                cx + headW * 0.58f, headTop + headH * 0.58f
            )
            // Tapered vulpine jawline to delicate fox muzzle chin
            quadraticTo(cx + headW * 0.26f, headTop + headH * 0.98f, cx, headTop + headH * 0.98f)
            quadraticTo(cx - headW * 0.26f, headTop + headH * 0.98f, cx - headW * 0.58f, headTop + headH * 0.58f)
            cubicTo(
                cx - headW * 0.48f, headTop + headH * 0.34f,
                cx - headW * 0.42f, headTop,
                cx, headTop
            )
            close()
        }
        drawPath(
            path = foxHead,
            brush = Brush.verticalGradient(
                colors = listOf(alabasterFur, alabasterFur, iceCyanShade),
                startY = headTop,
                endY = headTop + headH
            )
        )
        drawPath(foxHead, spiritInk, style = Stroke(w * 0.019f, join = StrokeJoin.Round))

        // Okami-Style Crimson & Gold Celestial Spirit-Flame Markings on Forehead & Cheeks!
        drawOrigamiDiamond(Offset(cx, headTop + headH * 0.23f), w * 0.044f, okamiCrimson)
        drawOrigamiDiamond(Offset(cx, headTop + headH * 0.23f), w * 0.022f, celestialGold)
        for (side in listOf(-1f, 1f)) {
            val cheekFlame = Path().apply {
                moveTo(cx + side * headW * 0.32f, headTop + headH * 0.65f)
                quadraticTo(
                    cx + side * headW * 0.44f, headTop + headH * 0.56f,
                    cx + side * headW * 0.50f, headTop + headH * 0.60f
                )
            }
            drawPath(cheekFlame, okamiCrimson, style = Stroke(w * 0.016f, cap = StrokeCap.Round))
        }

        // 5. Mesmerizing Star-Sapphire Spirit Eyes & Delicate Fox Muzzle (Full Mood Support!)
        val eyeY = headTop + headH * 0.52f
        val eyeDX = headW * 0.23f
        for (side in listOf(-1f, 1f)) {
            val ex = cx + side * eyeDX
            when {
                mood == PipMood.CHEER || mood == PipMood.VICTORY -> {
                    drawHappyArcEye(Offset(ex, eyeY), w * 0.056f, spiritInk)
                }
                isBlinking -> {
                    drawLine(spiritInk, Offset(ex - w * 0.050f, eyeY), Offset(ex + w * 0.050f, eyeY), w * 0.022f, StrokeCap.Round)
                }
                mood == PipMood.OOPS -> {
                    drawCircle(nebulaIndigo, w * 0.052f, Offset(ex, eyeY), style = Stroke(w * 0.016f))
                    drawCircle(starlightCyan, w * 0.018f, Offset(ex, eyeY))
                }
                else -> {
                    val erX = w * 0.056f
                    val erY = h * 0.050f
                    drawOval(
                        brush = Brush.verticalGradient(listOf(nebulaIndigo, nebulaViolet, starlightCyan)),
                        topLeft = Offset(ex - erX, eyeY - erY),
                        size = Size(erX * 2f, erY * 2f)
                    )
                    drawOval(
                        color = spiritInk,
                        topLeft = Offset(ex - erX, eyeY - erY),
                        size = Size(erX * 2f, erY * 2f),
                        style = Stroke(w * 0.015f)
                    )
                    // 4-point glowing golden star pupil
                    drawStarSpark(Offset(ex, eyeY), w * 0.036f, celestialGold)
                    drawCircle(Color.White, w * 0.017f, Offset(ex - w * 0.018f, eyeY - h * 0.016f))
                    drawCircle(Color.White, w * 0.009f, Offset(ex + w * 0.016f, eyeY + h * 0.014f))
                }
            }
            // Winged Okami crimson-and-gold upper eyelash sweep
            val lash = Path().apply {
                moveTo(ex - side * w * 0.048f, eyeY - h * 0.042f)
                quadraticTo(ex, eyeY - h * 0.068f, ex + side * w * 0.076f, eyeY - h * 0.064f)
            }
            drawPath(lash, okamiCrimson, style = Stroke(w * 0.020f, cap = StrokeCap.Round))
        }

        // Dainty Spirit-Fox Nose & Serene `w` Fox Smile
        val noseY = headTop + headH * 0.72f
        val nose = Path().apply {
            moveTo(cx - w * 0.022f, noseY)
            lineTo(cx + w * 0.022f, noseY)
            lineTo(cx, noseY + h * 0.020f)
            close()
        }
        drawPath(nose, spiritInk)
        val smileY = noseY + h * 0.026f
        val foxSmile = Path().apply {
            moveTo(cx - w * 0.048f, smileY)
            quadraticTo(cx - w * 0.024f, smileY + h * 0.022f, cx, smileY + h * 0.004f)
            quadraticTo(cx + w * 0.024f, smileY + h * 0.022f, cx + w * 0.048f, smileY)
        }
        drawPath(foxSmile, spiritInk, style = Stroke(w * 0.015f, cap = StrokeCap.Round))

        // 6. Levitating Crystalline Astral Prism Horn & Golden Sun-Halo above Forehead
        val prismY = headTop - h * 0.075f + sin(fxPhase * 2.3f) * h * 0.014f
        drawOrigamiDiamond(Offset(cx, prismY), w * 0.052f, starlightCyan)
        drawOrigamiDiamond(Offset(cx, prismY), w * 0.052f, celestialGold, )
        drawOrigamiDiamond(Offset(cx, prismY), w * 0.036f, starlightCyan)
        drawStarSpark(Offset(cx, prismY), w * 0.028f, Color.White)

        // 7. Hat / Celestial Torii-Sun Diadem
        drawMascotHat(effectiveHat, "mascot_kuro", cx, headTop, headW, eyeY, w, h)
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
