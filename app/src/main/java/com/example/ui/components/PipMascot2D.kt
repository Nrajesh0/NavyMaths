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
import androidx.compose.runtime.State
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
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
        "color_aurora_emerald" -> MascotCoatColors(Color(0xFF10B981), Color(0xFF065F46), Color(0xFFD1FAE5), Color(0xFFA78BFA))
        "color_midnight_glacier" -> MascotCoatColors(Color(0xFF1E3A8A), Color(0xFF0F172A), Color(0xFFE0F2FE), Color(0xFF67E8F9))
        "color_sundrop_silk" -> MascotCoatColors(Color(0xFFBE185D), Color(0xFF831843), Color(0xFFFEF3C7), Color(0xFFFBBF24))
        "color_twilight_lagoon" -> MascotCoatColors(Color(0xFF3730A3), Color(0xFF1E1B4B), Color(0xFFE9D5FF), Color(0xFFFDE047))
        "color_midnight_waltz" -> MascotCoatColors(Color(0xFF1D4ED8), Color(0xFF0F172A), Color(0xFFDBEAFE), Color(0xFFFCD34D))
        "color_pink_blossom_gown" -> MascotCoatColors(Color(0xFFF472B6), Color(0xFFBE185D), Color(0xFFFDF2F8), Color(0xFFFDE68A))
        else -> when (mascotId) {
            "mascot_mochi" -> MascotCoatColors(Color(0xFFFCE7F3), Color(0xFFF9A8D4), Color(0xFFFFFFFF), Color(0xFFF472B6))
            "mascot_kibo" -> MascotCoatColors(Color(0xFF38BDF8), Color(0xFF0284C7), Color(0xFFF0F9FF), Color(0xFFFBBF24))
            // Aero: Glossy Crimson Metallic Armor + Brushed Gold Faceplate + Glowing Cyan Arc-Core
            "mascot_pebble" -> MascotCoatColors(Color(0xFFDC2626), Color(0xFF991B1B), Color(0xFFFBBF24), Color(0xFF38BDF8))
            // Byte: 8-Bit Arcade Cyan + Neon Lime
            "mascot_bloop" -> MascotCoatColors(Color(0xFF06B6D4), Color(0xFF0E7490), Color(0xFFECFEFF), Color(0xFFA3E635))
            // Lumi: Pastel Sakura Pink Axolotl + Electric Magenta Gills + Cyan Bioluminescence
            "mascot_astro" -> MascotCoatColors(Color(0xFFFFA6C9), Color(0xFFEC4899), Color(0xFFFFF0F6), Color(0xFF22D3EE))
            // Freya: Glacial Ice Aquamarine + Royal Sapphire Gown + Diamond Frost Sheen
            "mascot_frost_queen" -> MascotCoatColors(Color(0xFF38BDF8), Color(0xFF0369A1), Color(0xFFE0F7FF), Color(0xFF5EEAD4))
            // Aurelia: Storybook Royal Lavender Gown + Pastel Lilac Inset + Sundrop Gold Filigree
            "mascot_aurelia" -> MascotCoatColors(Color(0xFFA855F7), Color(0xFF7E22CE), Color(0xFFF3E8FF), Color(0xFFFBBF24))
            // Cinderella: Starlight Periwinkle Ballroom Gown + Royal Sapphire Shade + Champagne Gold Accent
            "mascot_cinderella" -> MascotCoatColors(Color(0xFF60A5FA), Color(0xFF1D4ED8), Color(0xFFEFF6FF), Color(0xFFFDE68A))
            else -> MascotCoatColors(Color(0xFF2ED48F), Color(0xFF15A96C), Color(0xFFECFDF5), Color(0xFFFDA4AF))
        }
    }
}

/**
 * Multi-Style Animated 2D Mascot Engine featuring 6 distinct characters, art styles, and idle motions:
 * - Pip ("mascot_pip"): Kawaii vector Spark Fox with wagging tail & kinetic ear twitch
 * - Mochi ("mascot_mochi"): Pastel vector Cloud Bunny with dreamy float & floppy ear sway
 * - Kibo ("mascot_kibo"): Analytical vector Scholar Owl with spectacles & wise head tilt
 * - Aero ("mascot_pebble"): Sleek metallic crimson-and-gold Arc-Suit Hero with live cyan jet thrusters & pulsing arc core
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
    animated: Boolean = true,
    modifier: Modifier = Modifier
) {
    val coat = remember(mascotId, colorId) { mascotCoatFor(mascotId, colorId) }
    val needsFrostCache = mascotId == "mascot_frost_queen" ||
        hatId == "hat_frost_tiara" ||
        fxId == "fx_frost_blizzard" ||
        fxId == "fx_borealis_flurry" ||
        fxId == "fx_glacier_palace" ||
        fxId == "fx_glacier_prisms"
    val frostCache = remember(needsFrostCache, coat) {
        if (needsFrostCache) FrostBrushCache(coat) else null
    }
    val needsCinderellaCache = mascotId == "mascot_cinderella" ||
        hatId == "hat_glass_tiara" ||
        hatId == "hat_bibbidi_fascinator" ||
        fxId == "fx_fairy_godmother" ||
        fxId == "fx_midnight_chime" ||
        fxId == "theme_midnight_ball" ||
        fxId == "theme_glass_slipper"
    val cinderellaCache = remember(needsCinderellaCache, coat) {
        if (needsCinderellaCache) CinderellaBrushCache(coat) else null
    }
    val isLifecycleStarted = if (animated) rememberIsLifecycleStarted() else false
    val shouldAnimate = animated && isLifecycleStarted

    val breathPeriod = when (mood) {
        PipMood.FEVER, PipMood.VICTORY -> 680
        PipMood.CHEER -> 840
        else -> when (mascotId) {
            "mascot_pip" -> 1100
            "mascot_mochi" -> 1850
            "mascot_kibo" -> 2100
            "mascot_pebble" -> 1420
            "mascot_astro" -> 1500
            "mascot_frost_queen" -> 1720
            "mascot_cinderella" -> 1780
            "mascot_aurelia" -> 1920
            "mascot_solenne" -> 2040
            else -> 1650
        }
    }

    val needsContinuousFxPhase = fxId != "fx_none" ||
        mood == PipMood.FEVER ||
        mood == PipMood.VICTORY ||
        mood == PipMood.CHEER ||
        mascotId == "mascot_pebble" ||
        mascotId == "mascot_astro" ||
        mascotId == "mascot_bloop" ||
        mascotId == "mascot_frost_queen" ||
        mascotId == "mascot_cinderella" ||
        mascotId == "mascot_aurelia" ||
        mascotId == "mascot_solenne"

    val breathState: State<Float>
    val fxPhaseState: State<Float>
    if (shouldAnimate) {
        val infinite = rememberInfiniteTransition(label = "mascot_life")
        breathState = infinite.animateFloat(
            initialValue = 0f,
            targetValue = 1f,
            animationSpec = infiniteRepeatable(
                animation = tween(breathPeriod, easing = FastOutSlowInEasing),
                repeatMode = RepeatMode.Reverse
            ),
            label = "mascot_breath"
        )
        fxPhaseState = if (needsContinuousFxPhase) {
            infinite.animateFloat(
                initialValue = 0f,
                targetValue = (2 * PI).toFloat(),
                animationSpec = infiniteRepeatable(
                    animation = tween(2600, easing = LinearEasing),
                    repeatMode = RepeatMode.Restart
                ),
                label = "mascot_fx"
            )
        } else {
            remember(breathState) {
                androidx.compose.runtime.derivedStateOf { breathState.value * PI.toFloat() }
            }
        }
    } else {
        breathState = remember { mutableFloatStateOf(0.25f) }
        fxPhaseState = remember { mutableFloatStateOf(0.6f) }
    }

    var isBlinking by remember(mascotId) { mutableStateOf(false) }
    val rig = remember { MascotMotionRig() }
    var trickMoodOverride by remember(mascotId) { mutableStateOf<PipMood?>(null) }
    var activeTrickIndex by remember(mascotId) { mutableStateOf(-1) }
    var isTrickActive by remember(mascotId) { mutableStateOf(false) }
    val baselineTrickNonce = remember(mascotId) { trickNonce }

    val activeMood = trickMoodOverride ?: mood

    // Reset pose & mood cleanly whenever switching mascots
    LaunchedEffect(mascotId) {
        trickMoodOverride = null
        isTrickActive = false
        activeTrickIndex = -1
        isBlinking = false
        rig.snapToNeutral()
    }

    // Natural blinking that NEVER gets stuck closed if mood changes mid-blink
    LaunchedEffect(activeMood, mascotId, shouldAnimate) {
        isBlinking = false
        if (!shouldAnimate || (activeMood != PipMood.IDLE && activeMood != PipMood.FOCUSED)) return@LaunchedEffect
        val blinkIntervalMs = when (mascotId) {
            "mascot_kibo" -> 3900L
            "mascot_pebble" -> 3350L
            "mascot_bloop" -> 2700L
            else -> 3100L
        }
        try {
            while (true) {
                delay(blinkIntervalMs)
                isBlinking = true
                delay(125L)
                isBlinking = false
            }
        } finally {
            isBlinking = false
        }
    }

    // Gameplay reaction bounces (only when not running a tap signature trick)
    LaunchedEffect(reactionNonce, mood, animated) {
        if (!animated || isTrickActive) return@LaunchedEffect
        when (mood) {
            PipMood.CHEER, PipMood.VICTORY, PipMood.FEVER -> {
                rig.jumpAnim.snapTo(0f)
                rig.jumpAnim.animateTo(1f, spring(dampingRatio = 0.42f, stiffness = Spring.StiffnessMedium))
                rig.jumpAnim.animateTo(0f, spring(dampingRatio = 0.65f, stiffness = Spring.StiffnessLow))
            }
            PipMood.OOPS -> {
                rig.tiltAnim.snapTo(0f)
                for (deg in listOf(-9f, 9f, -5f, 4f, 0f)) {
                    rig.tiltAnim.animateTo(deg, tween(52))
                }
            }
            else -> {
                rig.jumpAnim.animateTo(0f, tween(180))
                rig.tiltAnim.animateTo(0f, tween(180))
            }
        }
    }

    // Unique Species-Matched Tap Tricks per Mascot (4 standard, 8 flagship tricks for Limited Sovereign Freya!)
    // Guaranteed to restore normal open eyes when finished or cancelled.
    LaunchedEffect(trickNonce, mascotId) {
        if (trickNonce <= baselineTrickNonce) return@LaunchedEffect
        val isEightTrickMascot = mascotId == "mascot_frost_queen" ||
            mascotId == "mascot_cinderella" ||
            mascotId == "mascot_aurelia" ||
            mascotId == "mascot_solenne"
        val trickCount = if (isEightTrickMascot) 8 else 4
        val nextTrickIndex = Math.floorMod(trickNonce - 1, trickCount)
        activeTrickIndex = nextTrickIndex
        isTrickActive = true
        try {
            playMascotSignatureTrick(
                mascotId = mascotId,
                trickIndex = nextTrickIndex,
                rig = rig,
                onMoodChange = { trickMoodOverride = it }
            )
        } finally {
            trickMoodOverride = null
            isTrickActive = false
        }
    }

    val isPrincessMascot = mascotId == "mascot_frost_queen" ||
        mascotId == "mascot_cinderella" ||
        mascotId == "mascot_aurelia" ||
        mascotId == "mascot_solenne"
    val effectiveHat = when {
        activeMood == PipMood.VICTORY && hatId == "hat_none" -> when (mascotId) {
            "mascot_frost_queen" -> "hat_frost_tiara"
            "mascot_cinderella" -> "hat_glass_tiara"
            "mascot_aurelia", "mascot_solenne" -> "hat_sun_diadem"
            else -> "hat_crown"
        }
        activeMood == PipMood.FOCUSED && hatId == "hat_none" -> if (isPrincessMascot) "hat_none" else "hat_visor"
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
        val breath = breathState.value
        val fxPhase = fxPhaseState.value
        val jumpVal = rig.jumpAnim.value
        val shiftX = rig.shiftXAnim.value
        val tiltDeg = rig.tiltAnim.value
        val scaleX = rig.scaleXAnim.value
        val scaleY = rig.scaleYAnim.value
        val extraPose = rig.extraPoseAnim.value
        val isTrickExcited = isTrickActive || rig.burstProgress.value < 0.98f

        // Background FX (Aurora / Orbit back layer)
        drawMascotFxBehind(fxId, cx + shiftX * w, h * 0.54f, w, h, fxPhase, frostCache = frostCache, cinderellaCache = cinderellaCache)

        // Dispatch by mascot art style & unique motion signature!
        when (mascotId) {
            "mascot_frost_queen" -> {
                drawFrostQueenMascot(
                    coat = coat,
                    mood = activeMood,
                    effectiveHat = effectiveHat,
                    isBlinking = isBlinking,
                    breath = breath,
                    fxPhase = fxPhase,
                    jumpVal = jumpVal,
                    shiftX = shiftX,
                    tiltDeg = tiltDeg,
                    scaleX = scaleX,
                    scaleY = scaleY,
                    extraPose = extraPose,
                    isTrickExcited = isTrickExcited,
                    w = w,
                    h = h,
                    frostCache = frostCache
                )
            }
            "mascot_cinderella" -> {
                drawCinderellaMascot(
                    coat = coat,
                    mood = activeMood,
                    effectiveHat = effectiveHat,
                    isBlinking = isBlinking,
                    breath = breath,
                    fxPhase = fxPhase,
                    jumpVal = jumpVal,
                    shiftX = shiftX,
                    tiltDeg = tiltDeg,
                    scaleX = scaleX,
                    scaleY = scaleY,
                    extraPose = extraPose,
                    isTrickExcited = isTrickExcited,
                    w = w,
                    h = h,
                    cinderellaCache = cinderellaCache
                )
            }
            "mascot_aurelia" -> {
                drawSunLanternMascot(
                    coat = coat,
                    mood = activeMood,
                    effectiveHat = effectiveHat,
                    isBlinking = isBlinking,
                    breath = breath,
                    fxPhase = fxPhase,
                    jumpVal = jumpVal,
                    shiftX = shiftX,
                    tiltDeg = tiltDeg,
                    scaleX = scaleX,
                    scaleY = scaleY,
                    extraPose = extraPose,
                    isTrickExcited = isTrickExcited,
                    activeTrickIndex = if (isTrickActive) activeTrickIndex else -1,
                    burstProgress = rig.burstProgress.value,
                    w = w,
                    h = h
                )
            }
            "mascot_pebble" -> {
                drawAeroArcSuitHero(
                    coat = coat,
                    mood = activeMood,
                    effectiveHat = effectiveHat,
                    isBlinking = isBlinking,
                    breath = breath,
                    fxPhase = fxPhase,
                    jumpVal = jumpVal,
                    shiftX = shiftX,
                    tiltDeg = tiltDeg,
                    scaleX = scaleX,
                    scaleY = scaleY,
                    extraPose = extraPose,
                    isTrickExcited = isTrickExcited,
                    w = w,
                    h = h
                )
            }
            "mascot_bloop" -> {
                drawBytePixelBot(
                    coat = coat,
                    mood = activeMood,
                    effectiveHat = effectiveHat,
                    isBlinking = isBlinking,
                    fxPhase = fxPhase,
                    jumpVal = jumpVal,
                    shiftX = shiftX,
                    tiltDeg = tiltDeg,
                    scaleX = scaleX,
                    scaleY = scaleY,
                    extraPose = extraPose,
                    isTrickExcited = isTrickExcited,
                    w = w,
                    h = h
                )
            }
            "mascot_astro" -> {
                drawLumiStarlightAxolotl(
                    coat = coat,
                    mood = activeMood,
                    effectiveHat = effectiveHat,
                    isBlinking = isBlinking,
                    breath = breath,
                    fxPhase = fxPhase,
                    jumpVal = jumpVal,
                    shiftX = shiftX,
                    tiltDeg = tiltDeg,
                    scaleX = scaleX,
                    scaleY = scaleY,
                    extraPose = extraPose,
                    isTrickExcited = isTrickExcited,
                    w = w,
                    h = h
                )
            }
            "mascot_kibo" -> {
                drawKiboScholarOwl(
                    coat = coat,
                    mood = activeMood,
                    effectiveHat = effectiveHat,
                    isBlinking = isBlinking,
                    breath = breath,
                    fxPhase = fxPhase,
                    jumpVal = jumpVal,
                    shiftX = shiftX,
                    tiltDeg = tiltDeg,
                    scaleX = scaleX,
                    scaleY = scaleY,
                    extraPose = extraPose,
                    isTrickExcited = isTrickExcited,
                    w = w,
                    h = h
                )
            }
            else -> {
                drawVectorMascotTrio(
                    mascotId = mascotId,
                    coat = coat,
                    mood = activeMood,
                    effectiveHat = effectiveHat,
                    isBlinking = isBlinking,
                    breath = breath,
                    fxPhase = fxPhase,
                    jumpVal = jumpVal,
                    shiftX = shiftX,
                    tiltDeg = tiltDeg,
                    scaleX = scaleX,
                    scaleY = scaleY,
                    extraPose = extraPose,
                    isTrickExcited = isTrickExcited,
                    w = w,
                    h = h
                )
            }
        }

        // Foreground Live Animated FX & Mood Sparkles
        drawMascotFxFront(fxId, activeMood, cx + shiftX * w, h * 0.52f, w, h, fxPhase)

        // Bespoke Per-Mascot Interactive Tap Trick Bursts
        if (activeTrickIndex >= 0) {
            drawMascotTrickBurst(
                mascotId = mascotId,
                trickIndex = activeTrickIndex,
                bp = rig.burstProgress.value,
                w = w,
                h = h
            )
        }
    }
}

/**
 * 1. VECTOR TRIO: Pip (kinetic fox), Mochi (dreamy bunny)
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
    shiftX: Float,
    tiltDeg: Float,
    scaleX: Float,
    scaleY: Float,
    extraPose: Float,
    isTrickExcited: Boolean,
    w: Float,
    h: Float
) {
    val idleDriftX = if (mascotId == "mascot_mochi") cos(fxPhase * 0.5f) * w * 0.022f else 0f
    val cx = w * 0.5f + idleDriftX + shiftX * w
    val idleBob = when (mascotId) {
        "mascot_mochi" -> -sin(fxPhase) * h * 0.034f
        else -> -sin(breath * PI).toFloat() * h * 0.024f
    }
    val idleTilt = when (mascotId) {
        "mascot_mochi" -> cos(fxPhase) * 3.2f
        else -> sin(fxPhase * 1.4f) * 2.2f
    }
    val jumpLift = jumpVal * h * 0.095f
    val dy = idleBob - jumpLift
    val squashFactor = if (mascotId == "mascot_mochi") 0.042f else 0.030f
    val squashX = (1f + (breath - 0.5f) * squashFactor - jumpVal * 0.042f) * scaleX
    val squashY = (1f - (breath - 0.5f) * squashFactor + jumpVal * 0.052f) * scaleY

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

        // Tail / Ears behind body (species-specific secondary motion!)
        when (mascotId) {
            "mascot_pip" -> {
                // Turbo fox tail-whirl & electric twin ear-flare during Pip's tricks
                val tailFreq = 2.4f + extraPose * 4.8f
                val tailAmp = 14f + extraPose * 20f
                val tailWag = sin(fxPhase * tailFreq) * tailAmp
                rotate(degrees = 18f + tailWag, pivot = Offset(bodyLeft + bodyW * 0.82f, bodyTop + bodyH * 0.74f)) {
                    val tail = mascotScratchPathA.apply {
                        rewind()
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
                val earTwitch = (sin(fxPhase * 2.5f).coerceAtLeast(0.75f) - 0.75f) * 32f
                val earFlare = extraPose * 14f
                rotate(degrees = -earFlare, pivot = Offset(cx - bodyW * 0.28f, bodyTop + bodyH * 0.12f)) {
                    drawPointedEar(
                        Offset(cx - bodyW * 0.34f, bodyTop - h * 0.13f),
                        Offset(cx - bodyW * 0.46f, bodyTop + bodyH * 0.22f),
                        Offset(cx - bodyW * 0.11f, bodyTop + bodyH * 0.08f),
                        coat.body, coat.accent
                    )
                }
                rotate(degrees = earTwitch + earFlare, pivot = Offset(cx + bodyW * 0.28f, bodyTop + bodyH * 0.12f)) {
                    drawPointedEar(
                        Offset(cx + bodyW * 0.34f, bodyTop - h * 0.13f),
                        Offset(cx + bodyW * 0.11f, bodyTop + bodyH * 0.08f),
                        Offset(cx + bodyW * 0.46f, bodyTop + bodyH * 0.22f),
                        coat.body, coat.accent
                    )
                }
            }
            "mascot_mochi" -> {
                // Mochi's signature floppy bunny ears with crisp rose rim + inner blush so they never blend into pink backgrounds!
                val earCopter = sin(fxPhase * 8.0f) * 34f * extraPose
                val earL = sin(fxPhase) * 8f + earCopter
                val earR = sin(fxPhase + 0.85f) * 8f + earCopter
                val earStrokeW = (w * 0.022f).coerceAtLeast(1.4f)
                val earOutlineCol = Color(0xFFDB2777).copy(alpha = 0.72f)

                rotate(-12f - earL, pivot = Offset(cx - bodyW * 0.22f, bodyTop + h * 0.04f)) {
                    // Outer rose shade ear rim
                    drawRoundRect(
                        color = coat.shade,
                        topLeft = Offset(cx - bodyW * 0.355f, bodyTop - h * 0.28f),
                        size = Size(w * 0.165f, h * 0.355f),
                        cornerRadius = CornerRadius(w * 0.088f, w * 0.088f)
                    )
                    // Main plush ear fill
                    drawRoundRect(
                        color = coat.body,
                        topLeft = Offset(cx - bodyW * 0.34f, bodyTop - h * 0.268f),
                        size = Size(w * 0.142f, h * 0.335f),
                        cornerRadius = CornerRadius(w * 0.078f, w * 0.078f)
                    )
                    // Crisp contour stroke so ear edges pop against light/pink cards
                    drawRoundRect(
                        color = earOutlineCol,
                        topLeft = Offset(cx - bodyW * 0.34f, bodyTop - h * 0.268f),
                        size = Size(w * 0.142f, h * 0.335f),
                        cornerRadius = CornerRadius(w * 0.078f, w * 0.078f),
                        style = Stroke(width = earStrokeW)
                    )
                    // Inner sakura pink ear hollow
                    drawRoundRect(
                        color = coat.accent.copy(alpha = 0.58f),
                        topLeft = Offset(cx - bodyW * 0.305f, bodyTop - h * 0.215f),
                        size = Size(w * 0.074f, h * 0.235f),
                        cornerRadius = CornerRadius(w * 0.04f, w * 0.04f)
                    )
                }
                rotate(14f + earR, pivot = Offset(cx + bodyW * 0.22f, bodyTop + h * 0.04f)) {
                    // Outer rose shade ear rim
                    drawRoundRect(
                        color = coat.shade,
                        topLeft = Offset(cx + bodyW * 0.19f, bodyTop - h * 0.28f),
                        size = Size(w * 0.165f, h * 0.355f),
                        cornerRadius = CornerRadius(w * 0.088f, w * 0.088f)
                    )
                    // Main plush ear fill
                    drawRoundRect(
                        color = coat.body,
                        topLeft = Offset(cx + bodyW * 0.198f, bodyTop - h * 0.268f),
                        size = Size(w * 0.142f, h * 0.335f),
                        cornerRadius = CornerRadius(w * 0.078f, w * 0.078f)
                    )
                    // Crisp contour stroke
                    drawRoundRect(
                        color = earOutlineCol,
                        topLeft = Offset(cx + bodyW * 0.198f, bodyTop - h * 0.268f),
                        size = Size(w * 0.142f, h * 0.335f),
                        cornerRadius = CornerRadius(w * 0.078f, w * 0.078f),
                        style = Stroke(width = earStrokeW)
                    )
                    // Inner sakura pink ear hollow
                    drawRoundRect(
                        color = coat.accent.copy(alpha = 0.58f),
                        topLeft = Offset(cx + bodyW * 0.232f, bodyTop - h * 0.215f),
                        size = Size(w * 0.074f, h * 0.235f),
                        cornerRadius = CornerRadius(w * 0.04f, w * 0.04f)
                    )
                }
            }
            else -> {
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

        // Compact, snugly tucked rounded paws pivoted symmetrically at the shoulders
        val pawColor = coat.shade
        val excitedArms = mood == PipMood.CHEER || mood == PipMood.VICTORY || mood == PipMood.FEVER || isTrickExcited
        val pawSwing = if (excitedArms) 112f else (22f + breath * 5f)
        val pawW = w * 0.090f
        val pawH = h * 0.096f
        val shoulderY = bodyTop + bodyH * 0.56f
        val leftShoulderX = bodyLeft + w * 0.012f
        val rightShoulderX = bodyLeft + bodyW - w * 0.012f

        rotate(degrees = pawSwing, pivot = Offset(leftShoulderX, shoulderY)) {
            drawRoundRect(
                color = pawColor,
                topLeft = Offset(leftShoulderX - pawW * 0.5f, shoulderY - pawH * 0.22f),
                size = Size(pawW, pawH),
                cornerRadius = CornerRadius(pawW * 0.5f, pawW * 0.5f)
            )
        }
        rotate(degrees = -pawSwing, pivot = Offset(rightShoulderX, shoulderY)) {
            drawRoundRect(
                color = pawColor,
                topLeft = Offset(rightShoulderX - pawW * 0.5f, shoulderY - pawH * 0.22f),
                size = Size(pawW, pawH),
                cornerRadius = CornerRadius(pawW * 0.5f, pawW * 0.5f)
            )
        }

        // Feet
        val footColor = coat.shade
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
        if (mascotId == "mascot_mochi") {
            drawRoundRect(
                color = Color(0xFFDB2777).copy(alpha = 0.65f),
                topLeft = Offset(bodyLeft, bodyTop),
                size = Size(bodyW, bodyH * 0.96f),
                cornerRadius = CornerRadius(bodyW * 0.47f, bodyH * 0.47f),
                style = Stroke(width = (w * 0.022f).coerceAtLeast(1.4f))
            )
        }

        // Belly patch
        drawOval(
            color = coat.belly.copy(alpha = 0.92f),
            topLeft = Offset(cx - bodyW * 0.30f, bodyTop + bodyH * 0.48f),
            size = Size(bodyW * 0.60f, bodyH * 0.42f)
        )

        // Subtle forehead sheen
        drawOval(
            color = Color.White.copy(alpha = 0.24f),
            topLeft = Offset(cx - bodyW * 0.22f, bodyTop + bodyH * 0.07f),
            size = Size(bodyW * 0.44f, bodyH * 0.14f)
        )

        // Face features
        val eyeY = bodyTop + bodyH * 0.38f
        val eyeX = bodyW * 0.22f
        val leftEye = Offset(cx - eyeX, eyeY)
        val rightEye = Offset(cx + eyeX, eyeY)
        val inkColor = Color(0xFF181E2C)

        // Rosy cheeks (puffier & warmer when happy!)
        val isHappyMood = mood == PipMood.CHEER || mood == PipMood.VICTORY || mood == PipMood.FEVER
        val cheekColor = if (isHappyMood) Color(0xFFFB7185).copy(alpha = 0.62f) else coat.accent.copy(alpha = 0.42f)
        val cheekW = if (isHappyMood) w * 0.122f else w * 0.105f
        val cheekH = if (isHappyMood) h * 0.068f else h * 0.058f
        val cheekY = if (isHappyMood) eyeY + h * 0.032f else eyeY + h * 0.040f
        drawOval(
            color = cheekColor,
            topLeft = Offset(cx - bodyW * 0.42f, cheekY),
            size = Size(cheekW, cheekH)
        )
        drawOval(
            color = cheekColor,
            topLeft = Offset(cx + bodyW * 0.42f - cheekW, cheekY),
            size = Size(cheekW, cheekH)
        )

        // Eyes
        when {
            mood == PipMood.CHEER || mood == PipMood.VICTORY -> {
                drawHappyArcEye(leftEye, w * 0.072f, inkColor)
                drawHappyArcEye(rightEye, w * 0.072f, inkColor)
            }
            isBlinking -> {
                drawLine(inkColor, Offset(leftEye.x - w * 0.05f, eyeY), Offset(leftEye.x + w * 0.05f, eyeY), w * 0.026f, StrokeCap.Round)
                drawLine(inkColor, Offset(rightEye.x - w * 0.05f, eyeY), Offset(rightEye.x + w * 0.05f, eyeY), w * 0.026f, StrokeCap.Round)
            }
            mood == PipMood.OOPS -> {
                val r = w * 0.036f
                drawLine(inkColor, Offset(leftEye.x - r, eyeY - r), Offset(leftEye.x + r, eyeY + r), w * 0.026f, StrokeCap.Round)
                drawLine(inkColor, Offset(leftEye.x + r, eyeY - r), Offset(leftEye.x - r, eyeY + r), w * 0.026f, StrokeCap.Round)
                drawLine(inkColor, Offset(rightEye.x - r, eyeY - r), Offset(rightEye.x + r, eyeY + r), w * 0.026f, StrokeCap.Round)
                drawLine(inkColor, Offset(rightEye.x + r, eyeY - r), Offset(rightEye.x - r, eyeY + r), w * 0.026f, StrokeCap.Round)
            }
            else -> {
                val eyeR = w * 0.056f
                drawCircle(inkColor, eyeR, leftEye)
                drawCircle(inkColor, eyeR, rightEye)
                if (mood == PipMood.FEVER) {
                    drawStarSpark(leftEye, eyeR * 0.78f, Color(0xFFFDE047))
                    drawStarSpark(rightEye, eyeR * 0.78f, Color(0xFFFDE047))
                    // Subtle joyful lower-cheek smile curve so starry eyes look thrilled, not staring
                    drawOval(coat.body, Offset(leftEye.x - eyeR * 1.05f, leftEye.y + eyeR * 0.52f), Size(eyeR * 2.1f, eyeR * 0.85f))
                    drawOval(coat.body, Offset(rightEye.x - eyeR * 1.05f, rightEye.y + eyeR * 0.52f), Size(eyeR * 2.1f, eyeR * 0.85f))
                } else {
                    drawCircle(Color.White, eyeR * 0.36f, Offset(leftEye.x - eyeR * 0.25f, leftEye.y - eyeR * 0.25f))
                    drawCircle(Color.White, eyeR * 0.36f, Offset(rightEye.x - eyeR * 0.25f, rightEye.y - eyeR * 0.25f))
                    drawCircle(Color.White.copy(alpha = 0.7f), eyeR * 0.16f, Offset(leftEye.x + eyeR * 0.22f, leftEye.y + eyeR * 0.22f))
                    drawCircle(Color.White.copy(alpha = 0.7f), eyeR * 0.16f, Offset(rightEye.x + eyeR * 0.22f, rightEye.y + eyeR * 0.22f))
                }
            }
        }

        // Cute nose & expressive mouth
        val noseY = eyeY + h * 0.048f
        if (mascotId == "mascot_mochi") {
            drawOval(Color(0xFFEC4899), Offset(cx - w * 0.022f, noseY - h * 0.012f), Size(w * 0.044f, h * 0.028f))
        } else {
            val nose = mascotScratchPathA.apply {
                rewind()
                moveTo(cx - w * 0.024f, noseY - h * 0.010f)
                lineTo(cx + w * 0.024f, noseY - h * 0.010f)
                lineTo(cx, noseY + h * 0.016f)
                close()
            }
            drawPath(nose, inkColor)
        }

        val mouthY = noseY + h * 0.026f
        when (mood) {
            PipMood.CHEER, PipMood.VICTORY, PipMood.FEVER -> {
                drawBigHappySmile(
                    center = Offset(cx, mouthY),
                    width = w * 0.165f,
                    height = h * 0.088f,
                    inkColor = inkColor
                )
            }
            PipMood.OOPS -> {
                drawCircle(inkColor, w * 0.028f, Offset(cx, mouthY + h * 0.014f), style = Stroke((w * 0.020f).coerceAtLeast(1.3f)))
            }
            else -> {
                val wSmile = mascotScratchPathA.apply {
                    rewind()
                    moveTo(cx - w * 0.060f, mouthY - h * 0.004f)
                    quadraticTo(cx - w * 0.030f, mouthY + h * 0.030f, cx, mouthY + h * 0.004f)
                    quadraticTo(cx + w * 0.030f, mouthY + h * 0.030f, cx + w * 0.060f, mouthY - h * 0.004f)
                }
                drawPath(wSmile, inkColor, style = Stroke((w * 0.022f).coerceAtLeast(1.3f), cap = StrokeCap.Round))
            }
        }

        drawMascotHat(effectiveHat, mascotId, cx, bodyTop, bodyW, eyeY, w, h)
    }
}

/**
 * 1B. KIBO ("mascot_kibo"): Scholar Owl with heart facial disc, spectacles, layered wings & amber eyes
 */
private fun DrawScope.drawKiboScholarOwl(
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
    val cx = w * 0.5f + shiftX * w
    val idleBob = (breath - 0.5f) * h * 0.014f
    val wiseTilt = sin(fxPhase * 0.5f) * 3.0f
    val dy = idleBob - jumpVal * h * 0.09f
    val squashX = (1f + (breath - 0.5f) * 0.018f - jumpVal * 0.04f) * scaleX
    val squashY = (1f - (breath - 0.5f) * 0.018f + jumpVal * 0.05f) * scaleY

    val shScale = (1f - jumpVal * 0.22f).coerceIn(0.45f, 1f)
    drawOval(
        color = Color(0xFF0F172A).copy(alpha = 0.12f),
        topLeft = Offset(cx - w * 0.26f * shScale, h * 0.875f),
        size = Size(w * 0.52f * shScale, h * 0.08f * shScale)
    )

    rotate(degrees = tiltDeg + wiseTilt, pivot = Offset(cx, h * 0.56f)) {
        val bodyW = w * 0.62f * squashX
        val bodyH = h * 0.55f * squashY
        val bodyLeft = cx - bodyW * 0.5f
        val bodyTop = h * 0.32f + dy

        // Owl ear tufts
        drawPointedEar(
            Offset(cx - bodyW * 0.40f, bodyTop - h * 0.10f),
            Offset(cx - bodyW * 0.46f, bodyTop + bodyH * 0.18f),
            Offset(cx - bodyW * 0.14f, bodyTop + bodyH * 0.06f),
            coat.shade, coat.body
        )
        drawPointedEar(
            Offset(cx + bodyW * 0.40f, bodyTop - h * 0.10f),
            Offset(cx + bodyW * 0.14f, bodyTop + bodyH * 0.06f),
            Offset(cx + bodyW * 0.46f, bodyTop + bodyH * 0.18f),
            coat.shade, coat.body
        )

        // Layered fluttering owl wings (dramatic scholar wing-spread driven by extraPose!)
        val wingFlap = when {
            extraPose > 0.05f -> 14f + extraPose * (42f + sin(fxPhase * 7.5f) * 18f)
            mood == PipMood.CHEER || mood == PipMood.VICTORY || mood == PipMood.FEVER || isTrickExcited -> {
                28f + sin(fxPhase * 4f) * 10f
            }
            else -> 6f + breath * 4f
        }
        rotate(degrees = wingFlap, pivot = Offset(bodyLeft + w * 0.03f, bodyTop + bodyH * 0.44f)) {
            drawOval(
                color = coat.shade,
                topLeft = Offset(bodyLeft - w * 0.075f, bodyTop + bodyH * 0.36f),
                size = Size(w * 0.15f, h * 0.26f)
            )
        }
        rotate(degrees = -wingFlap, pivot = Offset(bodyLeft + bodyW - w * 0.03f, bodyTop + bodyH * 0.44f)) {
            drawOval(
                color = coat.shade,
                topLeft = Offset(bodyLeft + bodyW - w * 0.075f, bodyTop + bodyH * 0.36f),
                size = Size(w * 0.15f, h * 0.26f)
            )
        }

        // Golden owl feet
        val footY = bodyTop + bodyH - h * 0.045f
        drawOval(Color(0xFFF59E0B), Offset(cx - bodyW * 0.27f, footY), Size(bodyW * 0.21f, h * 0.085f))
        drawOval(Color(0xFFF59E0B), Offset(cx + bodyW * 0.06f, footY), Size(bodyW * 0.21f, h * 0.085f))

        // Plump owl body
        drawRoundRect(
            color = coat.shade,
            topLeft = Offset(bodyLeft, bodyTop + h * 0.025f),
            size = Size(bodyW, bodyH),
            cornerRadius = CornerRadius(bodyW * 0.46f, bodyH * 0.46f)
        )
        drawRoundRect(
            color = coat.body,
            topLeft = Offset(bodyLeft, bodyTop),
            size = Size(bodyW, bodyH * 0.96f),
            cornerRadius = CornerRadius(bodyW * 0.46f, bodyH * 0.46f)
        )

        // Cream belly with feather scallops
        drawOval(
            color = coat.belly,
            topLeft = Offset(cx - bodyW * 0.31f, bodyTop + bodyH * 0.46f),
            size = Size(bodyW * 0.62f, bodyH * 0.45f)
        )
        val scallopY = bodyTop + bodyH * 0.64f
        for (dx in listOf(-0.10f, 0f, 0.10f)) {
            drawHappyArcEye(Offset(cx + w * dx, scallopY), w * 0.036f, coat.shade.copy(alpha = 0.45f))
        }

        // Heart-shaped owl facial disc
        val eyeY = bodyTop + bodyH * 0.35f
        val eyeX = bodyW * 0.20f
        drawCircle(coat.belly.copy(alpha = 0.92f), bodyW * 0.24f, Offset(cx - eyeX * 0.86f, eyeY))
        drawCircle(coat.belly.copy(alpha = 0.92f), bodyW * 0.24f, Offset(cx + eyeX * 0.86f, eyeY))

        // Warm rosy cheeks beneath Kibo's spectacles (glow brighter when happy!)
        val isKiboHappy = mood == PipMood.CHEER || mood == PipMood.VICTORY || mood == PipMood.FEVER
        val kiboBlushAlpha = if (isKiboHappy) 0.56f else 0.22f
        val kiboBlushW = if (isKiboHappy) w * 0.095f else w * 0.078f
        val kiboBlushH = if (isKiboHappy) h * 0.052f else h * 0.042f
        drawOval(Color(0xFFFB7185).copy(alpha = kiboBlushAlpha), Offset(cx - bodyW * 0.40f, eyeY + h * 0.062f), Size(kiboBlushW, kiboBlushH))
        drawOval(Color(0xFFFB7185).copy(alpha = kiboBlushAlpha), Offset(cx + bodyW * 0.40f - kiboBlushW, eyeY + h * 0.062f), Size(kiboBlushW, kiboBlushH))

        // Expressive eyes
        val leftEye = Offset(cx - eyeX, eyeY)
        val rightEye = Offset(cx + eyeX, eyeY)
        val inkColor = Color(0xFF181E2C)
        when {
            mood == PipMood.CHEER || mood == PipMood.VICTORY -> {
                drawHappyArcEye(leftEye, w * 0.068f, inkColor)
                drawHappyArcEye(rightEye, w * 0.068f, inkColor)
            }
            isBlinking -> {
                drawLine(inkColor, Offset(leftEye.x - w * 0.05f, eyeY), Offset(leftEye.x + w * 0.05f, eyeY), w * 0.026f, StrokeCap.Round)
                drawLine(inkColor, Offset(rightEye.x - w * 0.05f, eyeY), Offset(rightEye.x + w * 0.05f, eyeY), w * 0.026f, StrokeCap.Round)
            }
            mood == PipMood.OOPS -> {
                val r = w * 0.036f
                drawLine(inkColor, Offset(leftEye.x - r, eyeY - r), Offset(leftEye.x + r, eyeY + r), w * 0.025f, StrokeCap.Round)
                drawLine(inkColor, Offset(leftEye.x + r, eyeY - r), Offset(leftEye.x - r, eyeY + r), w * 0.025f, StrokeCap.Round)
                drawLine(inkColor, Offset(rightEye.x - r, eyeY - r), Offset(rightEye.x + r, eyeY + r), w * 0.025f, StrokeCap.Round)
                drawLine(inkColor, Offset(rightEye.x + r, eyeY - r), Offset(rightEye.x - r, eyeY + r), w * 0.025f, StrokeCap.Round)
            }
            else -> {
                val irisR = w * 0.062f
                val pupilR = w * 0.042f
                drawCircle(Color(0xFFF59E0B), irisR, leftEye)
                drawCircle(Color(0xFFF59E0B), irisR, rightEye)
                drawCircle(inkColor, pupilR, leftEye)
                drawCircle(inkColor, pupilR, rightEye)
                if (mood == PipMood.FEVER) {
                    drawStarSpark(leftEye, pupilR * 0.88f, Color(0xFFFDE047))
                    drawStarSpark(rightEye, pupilR * 0.88f, Color(0xFFFDE047))
                } else {
                    drawCircle(Color.White, pupilR * 0.36f, Offset(leftEye.x - pupilR * 0.25f, leftEye.y - pupilR * 0.25f))
                    drawCircle(Color.White, pupilR * 0.36f, Offset(rightEye.x - pupilR * 0.25f, rightEye.y - pupilR * 0.25f))
                }
            }
        }

        // Golden scholar spectacles (+ animated anime scholar lens glint during Kibo tricks!)
        val specR = w * 0.095f
        val specStroke = (w * 0.018f).coerceAtLeast(1.3f)
        drawCircle(Color(0xFFD97706), specR, leftEye, style = Stroke(specStroke))
        drawCircle(Color(0xFFD97706), specR, rightEye, style = Stroke(specStroke))
        drawLine(Color(0xFFD97706), Offset(leftEye.x + specR, eyeY), Offset(rightEye.x - specR, eyeY), specStroke, StrokeCap.Round)
        if (extraPose > 0.1f) {
            val glintAlpha = (extraPose * 0.75f).coerceIn(0f, 0.75f)
            drawLine(
                Color.White.copy(alpha = glintAlpha),
                Offset(leftEye.x - specR * 0.45f, eyeY - specR * 0.55f),
                Offset(leftEye.x + specR * 0.25f, eyeY + specR * 0.45f),
                (w * 0.022f).coerceAtLeast(1.2f),
                StrokeCap.Round
            )
            drawLine(
                Color.White.copy(alpha = glintAlpha),
                Offset(rightEye.x - specR * 0.45f, eyeY - specR * 0.55f),
                Offset(rightEye.x + specR * 0.25f, eyeY + specR * 0.45f),
                (w * 0.022f).coerceAtLeast(1.2f),
                StrokeCap.Round
            )
        }

        // Golden owl beak (opens in a joyful smiling chirp when happy!)
        val beakTop = eyeY + h * 0.024f
        if (isKiboHappy) {
            // Rosy joyful open mouth behind upper beak
            val openMouth = mascotScratchPathA.apply {
                rewind()
                moveTo(cx - w * 0.052f, beakTop + h * 0.032f)
                quadraticTo(cx, beakTop + h * 0.112f, cx + w * 0.052f, beakTop + h * 0.032f)
                close()
            }
            drawPath(openMouth, Color(0xFFE11D48))
            val tongue = mascotScratchPathB.apply {
                rewind()
                moveTo(cx - w * 0.030f, beakTop + h * 0.064f)
                quadraticTo(cx, beakTop + h * 0.095f, cx + w * 0.030f, beakTop + h * 0.064f)
                close()
            }
            drawPath(tongue, Color(0xFFFB7185))
            drawPath(openMouth, Color(0xFFB45309), style = Stroke((w * 0.015f).coerceAtLeast(1.1f), join = StrokeJoin.Round))
            // Cheerfully lifted upper golden beak
            val upperBeak = mascotScratchPathA.apply {
                rewind()
                moveTo(cx, beakTop - h * 0.008f)
                lineTo(cx + w * 0.052f, beakTop + h * 0.034f)
                quadraticTo(cx, beakTop + h * 0.024f, cx - w * 0.052f, beakTop + h * 0.034f)
                close()
            }
            drawPath(upperBeak, Color(0xFFF59E0B))
            drawPath(upperBeak, Color(0xFFB45309), style = Stroke((w * 0.013f).coerceAtLeast(1f), join = StrokeJoin.Round))
        } else {
            val beak = mascotScratchPathA.apply {
                rewind()
                moveTo(cx, beakTop)
                lineTo(cx + w * 0.038f, beakTop + h * 0.036f)
                lineTo(cx, beakTop + h * 0.072f)
                lineTo(cx - w * 0.038f, beakTop + h * 0.036f)
                close()
            }
            drawPath(beak, Color(0xFFF59E0B))
            drawPath(beak, Color(0xFFB45309), style = Stroke((w * 0.012f).coerceAtLeast(1f), join = StrokeJoin.Round))
        }

        drawMascotHat(effectiveHat, "mascot_kibo", cx, bodyTop, bodyW, eyeY, w, h)
    }
}

/**
 * 3. BYTE ("mascot_bloop"): Pure Quantized 8-Bit Arcade Pixel Bot
 */
private fun DrawScope.drawBytePixelBot(
    coat: MascotCoatColors,
    mood: PipMood,
    effectiveHat: String,
    isBlinking: Boolean,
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
    val cx = w * 0.5f + shiftX * w
    val px = (w / 18f) * scaleX
    val py = (h / 18f) * scaleY

    val stepTick = ((fxPhase / PI).toInt() % 2)
    val pixelHop = if (mood == PipMood.FEVER || mood == PipMood.VICTORY) -stepTick * py * 0.85f else -stepTick * py * 0.45f
    val dy = pixelHop - jumpVal * h * 0.09f

    val shFactor = if (stepTick == 1 || jumpVal > 0.1f) 0.78f else 1f
    drawRect(
        color = Color(0xFF0F172A).copy(alpha = 0.16f),
        topLeft = Offset(cx - 5f * px * shFactor, h * 0.88f),
        size = Size(10f * px * shFactor, py * 0.9f)
    )

    val bitAlpha = 0.45f + 0.5f * ((stepTick xor 1).toFloat())
    drawRect(coat.accent.copy(alpha = bitAlpha), Offset(w * 0.09f, h * (0.28f - stepTick * 0.04f)), Size(px * 0.9f, py * 0.9f))
    drawRect(coat.body.copy(alpha = 0.75f), Offset(w * 0.86f, h * (0.64f - stepTick * 0.03f)), Size(px * 0.9f, py * 0.9f))

    rotate(degrees = tiltDeg, pivot = Offset(cx, h * 0.56f)) {
        val bodyLeft = cx - 5f * px
        val headTop = h * 0.30f + dy

        val ledOn = (fxPhase / (PI * 0.5)).toInt() % 2 == 0
        drawRect(coat.shade, Offset(cx - 0.5f * px, headTop - 2.3f * py), Size(px, 2.3f * py))
        drawRect(
            color = if (ledOn || mood == PipMood.FEVER || extraPose > 0.2f) Color(0xFFFDE047) else coat.accent,
            topLeft = Offset(cx - 0.9f * px, headTop - 3.6f * py),
            size = Size(1.8f * px, 1.5f * py)
        )
        // Radar ping halo around Byte's antenna during radar/glitch tricks
        if (extraPose > 0.1f) {
            val pingS = (2.2f + extraPose * 2.4f) * px
            drawRect(
                color = Color(0xFFA3E635).copy(alpha = (0.75f * extraPose).coerceIn(0f, 0.75f)),
                topLeft = Offset(cx - pingS * 0.5f, headTop - 2.9f * py - pingS * 0.5f),
                size = Size(pingS, pingS),
                style = Stroke(width = (px * 0.38f).coerceAtLeast(1f))
            )
        }

        drawRect(coat.shade, Offset(bodyLeft - 1.1f * px, headTop + 2.2f * py), Size(1.1f * px, 2.6f * py))
        drawRect(coat.shade, Offset(bodyLeft + 10f * px, headTop + 2.2f * py), Size(1.1f * px, 2.6f * py))

        val armY = if (mood == PipMood.CHEER || mood == PipMood.VICTORY || mood == PipMood.FEVER || isTrickExcited) {
            headTop + 3.0f * py
        } else {
            headTop + 5.6f * py + stepTick * py * 0.4f
        }
        drawRect(coat.shade, Offset(bodyLeft - 1.8f * px, armY), Size(1.8f * px, 2.5f * py))
        drawRect(coat.accent, Offset(bodyLeft - 1.8f * px, armY + 1.8f * py), Size(1.8f * px, 0.9f * py))
        drawRect(coat.shade, Offset(bodyLeft + 10f * px, armY), Size(1.8f * px, 2.5f * py))
        drawRect(coat.accent, Offset(bodyLeft + 10f * px, armY + 1.8f * py), Size(1.8f * px, 0.9f * py))

        val bootY = headTop + 9.2f * py
        drawRect(Color(0xFF0F172A), Offset(cx - 3.6f * px, bootY), Size(2.4f * px, 1.3f * py))
        drawRect(Color(0xFF0F172A), Offset(cx + 1.2f * px, bootY), Size(2.4f * px, 1.3f * py))

        drawRect(coat.shade, Offset(bodyLeft - 0.4f * px, headTop + 0.4f * py), Size(10.8f * px, 9.2f * py))
        drawRect(coat.body, Offset(bodyLeft, headTop), Size(10f * px, 8.8f * py))
        drawRect(coat.belly.copy(alpha = 0.55f), Offset(bodyLeft, headTop), Size(10f * px, 0.7f * py))

        drawRect(coat.belly, Offset(cx - 3.4f * px, headTop + 5.7f * py), Size(6.8f * px, 2.4f * py))
        drawRect(coat.accent, Offset(cx - 2.4f * px, headTop + 6.4f * py), Size(1.4f * px, 1.0f * py))
        drawRect(Color(0xFFFDE047), Offset(cx + 1.0f * px, headTop + 6.4f * py), Size(1.4f * px, 1.0f * py))

        val visorLeft = cx - 4.0f * px
        val visorTop = headTop + 1.4f * py
        val visorW = 8.0f * px
        val visorH = 3.6f * py
        drawRect(Color(0xFF090F1C), Offset(visorLeft, visorTop), Size(visorW, visorH))

        val eyeColor = if (mood == PipMood.OOPS) Color(0xFFFB7185) else coat.accent
        val eyeY = visorTop + 0.7f * py
        val eyeLx = cx - 2.6f * px
        val eyeRx = cx + 1.1f * px
        val pixelBlush = Color(0xFFF472B6)
        val smileY = visorTop + 2.45f * py

        when {
            mood == PipMood.FEVER -> {
                // Excited glowing neon pixel star-eyes + wide happy pixel grin + pulsing pink cheeks!
                val starCol = Color(0xFFFDE047)
                // Left pixel star (+)
                drawRect(starCol, Offset(eyeLx + 0.45f * px, eyeY - 0.1f * py), Size(0.65f * px, 1.55f * py))
                drawRect(starCol, Offset(eyeLx - 0.05f * px, eyeY + 0.35f * py), Size(1.65f * px, 0.65f * py))
                // Right pixel star (+)
                drawRect(starCol, Offset(eyeRx + 0.45f * px, eyeY - 0.1f * py), Size(0.65f * px, 1.55f * py))
                drawRect(starCol, Offset(eyeRx - 0.05f * px, eyeY + 0.35f * py), Size(1.65f * px, 0.65f * py))
                // Pink pixel blush
                drawRect(pixelBlush, Offset(visorLeft + 0.45f * px, smileY - 0.15f * py), Size(0.85f * px, 0.55f * py))
                drawRect(pixelBlush, Offset(visorLeft + visorW - 1.30f * px, smileY - 0.15f * py), Size(0.85f * px, 0.55f * py))
                // Wide pixel happy grin
                drawRect(eyeColor, Offset(cx - 1.5f * px, smileY - 0.35f * py), Size(0.55f * px, 0.55f * py))
                drawRect(eyeColor, Offset(cx + 0.95f * px, smileY - 0.35f * py), Size(0.55f * px, 0.55f * py))
                drawRect(eyeColor, Offset(cx - 1.0f * px, smileY + 0.15f * py), Size(2.0f * px, 0.55f * py))
            }
            mood == PipMood.CHEER || mood == PipMood.VICTORY -> {
                // Crisp 8-bit happy squinting `^ ^` pixel eyes + pink pixel cheeks + joyful pixel smile!
                // Left `^`
                drawRect(eyeColor, Offset(eyeLx - 0.25f * px, eyeY + 0.75f * py), Size(0.65f * px, 0.65f * py))
                drawRect(eyeColor, Offset(eyeLx + 0.35f * px, eyeY + 0.15f * py), Size(0.85f * px, 0.65f * py))
                drawRect(eyeColor, Offset(eyeLx + 1.15f * px, eyeY + 0.75f * py), Size(0.65f * px, 0.65f * py))
                // Right `^`
                drawRect(eyeColor, Offset(eyeRx - 0.25f * px, eyeY + 0.75f * py), Size(0.65f * px, 0.65f * py))
                drawRect(eyeColor, Offset(eyeRx + 0.35f * px, eyeY + 0.15f * py), Size(0.85f * px, 0.65f * py))
                drawRect(eyeColor, Offset(eyeRx + 1.15f * px, eyeY + 0.75f * py), Size(0.65f * px, 0.65f * py))
                // Glowing pink pixel cheeks
                drawRect(pixelBlush, Offset(visorLeft + 0.45f * px, smileY - 0.20f * py), Size(0.90f * px, 0.55f * py))
                drawRect(pixelBlush, Offset(visorLeft + visorW - 1.35f * px, smileY - 0.20f * py), Size(0.90f * px, 0.55f * py))
                // Bright pixel smile (`◡`)
                drawRect(eyeColor, Offset(cx - 1.45f * px, smileY - 0.25f * py), Size(0.55f * px, 0.50f * py))
                drawRect(eyeColor, Offset(cx + 0.90f * px, smileY - 0.25f * py), Size(0.55f * px, 0.50f * py))
                drawRect(eyeColor, Offset(cx - 0.95f * px, smileY + 0.20f * py), Size(1.90f * px, 0.55f * py))
            }
            isBlinking -> {
                drawRect(eyeColor, Offset(eyeLx, eyeY + 0.75f * py), Size(1.5f * px, 0.55f * py))
                drawRect(eyeColor, Offset(eyeRx, eyeY + 0.75f * py), Size(1.5f * px, 0.55f * py))
                // Friendly subtle pixel smile even while blinking
                drawRect(eyeColor.copy(alpha = 0.85f), Offset(cx - 0.75f * px, smileY + 0.15f * py), Size(1.50f * px, 0.45f * py))
            }
            mood == PipMood.OOPS -> {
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
                // Tiny pixel `o` mouth
                drawRect(eyeColor, Offset(cx - 0.45f * px, smileY), Size(0.90f * px, 0.65f * py))
            }
            else -> {
                drawRect(eyeColor, Offset(eyeLx + 0.05f * px, eyeY + 0.05f * py), Size(1.4f * px, 1.55f * py))
                drawRect(eyeColor, Offset(eyeRx + 0.05f * px, eyeY + 0.05f * py), Size(1.4f * px, 1.55f * py))
                drawRect(Color.White, Offset(eyeLx + 0.25f * px, eyeY + 0.25f * py), Size(0.55f * px, 0.55f * py))
                drawRect(Color.White, Offset(eyeRx + 0.25f * px, eyeY + 0.25f * py), Size(0.55f * px, 0.55f * py))
                // Subtle warm friendly pixel smile at rest
                drawRect(eyeColor.copy(alpha = 0.85f), Offset(cx - 0.95f * px, smileY - 0.05f * py), Size(0.45f * px, 0.40f * py))
                drawRect(eyeColor.copy(alpha = 0.85f), Offset(cx + 0.50f * px, smileY - 0.05f * py), Size(0.45f * px, 0.40f * py))
                drawRect(eyeColor.copy(alpha = 0.85f), Offset(cx - 0.55f * px, smileY + 0.25f * py), Size(1.10f * px, 0.42f * py))
            }
        }

        drawMascotHat(effectiveHat, "mascot_bloop", cx, headTop, 10f * px, visorTop + visorH * 0.5f, w, h)
    }
}

/**
 * 4. LUMI ("mascot_astro"): Neon Bioluminescent Starlight Axolotl
 */
private fun DrawScope.drawLumiStarlightAxolotl(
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
    val idleDriftX = sin(fxPhase * 0.5f) * w * 0.026f
    val cx = w * 0.5f + idleDriftX + shiftX * w
    val swimFloat = sin(fxPhase) * h * 0.034f
    val dy = swimFloat - jumpVal * h * 0.09f
    val scaleW = (1f + (breath - 0.5f) * 0.025f) * scaleX
    val scaleH = (1f + (breath - 0.5f) * 0.025f) * scaleY
    val scale = (scaleW + scaleH) * 0.5f

    val shScale = (1f - jumpVal * 0.25f - (-swimFloat / h).coerceAtLeast(0f) * 0.7f).coerceIn(0.45f, 1f)
    drawOval(
        color = coat.accent.copy(alpha = 0.22f + extraPose * 0.16f),
        topLeft = Offset(cx - w * 0.25f * shScale, h * 0.875f),
        size = Size(w * 0.50f * shScale, h * 0.07f * shScale)
    )

    // Radiant bioluminescent aura blooms stronger during Lumi's tricks!
    val auraR = w * (0.44f + extraPose * 0.08f)
    drawCircle(
        brush = Brush.radialGradient(
            colors = listOf(
                coat.shade.copy(alpha = 0.20f + extraPose * 0.16f),
                coat.accent.copy(alpha = 0.08f + extraPose * 0.14f),
                Color.Transparent
            ),
            center = Offset(cx, h * 0.52f + dy),
            radius = auraR
        ),
        radius = auraR,
        center = Offset(cx, h * 0.52f + dy)
    )

    rotate(degrees = tiltDeg + cos(fxPhase) * 2.6f, pivot = Offset(cx, h * 0.54f + dy)) {
        val headW = w * 0.58f * scaleW
        val headH = h * 0.36f * scaleH
        val headTop = h * 0.28f + dy
        val torsoTop = headTop + headH * 0.74f
        val torsoW = headW * 0.72f
        val torsoH = h * 0.27f * scaleH

        val tailSwish = sin(fxPhase * (2f + extraPose * 3.5f)) * w * (0.06f + extraPose * 0.05f)
        val tailOuter = mascotScratchPathA.apply {
            rewind()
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
        drawPath(tailOuter, coat.accent.copy(alpha = 0.45f + extraPose * 0.35f), style = Stroke(width = (w * 0.014f).coerceAtLeast(1f)))

        val gillSpeed = if (extraPose > 0.1f) 5.5f else if (isTrickExcited || mood == PipMood.FEVER || mood == PipMood.CHEER) 3.2f else 1.4f
        val gillAnglesLeft = listOf(212f, 182f, 152f)
        val gillAnglesRight = listOf(-32f, -2f, 28f)
        val gillBaseY = headTop + headH * 0.46f

        fun drawGillFrond(anchor: Offset, baseDeg: Float, phaseOffset: Float, isLeft: Boolean) {
            val flutter = sin(fxPhase * gillSpeed + phaseOffset) * (9.5f + extraPose * 11f)
            val deg = baseDeg + if (isLeft) flutter else -flutter
            val rad = Math.toRadians(deg.toDouble())
            val len = w * (0.165f + extraPose * 0.032f) * scale
            val tip = Offset(anchor.x + (cos(rad) * len).toFloat(), anchor.y + (sin(rad) * len).toFloat())
            val perpRad1 = rad + PI * 0.32
            val perpRad2 = rad - PI * 0.32
            for (f in 1..2) {
                val frac = f * 0.34f
                val mid = Offset(anchor.x + (cos(rad) * len * frac).toFloat(), anchor.y + (sin(rad) * len * frac).toFloat())
                val fLen = w * 0.042f
                drawLine(coat.shade, mid, Offset(mid.x + (cos(perpRad1) * fLen).toFloat(), mid.y + (sin(perpRad1) * fLen).toFloat()), (w * 0.020f).coerceAtLeast(1.2f), StrokeCap.Round)
                drawLine(coat.shade, mid, Offset(mid.x + (cos(perpRad2) * fLen).toFloat(), mid.y + (sin(perpRad2) * fLen).toFloat()), (w * 0.020f).coerceAtLeast(1.2f), StrokeCap.Round)
            }
            drawLine(coat.shade, anchor, tip, (w * 0.036f).coerceAtLeast(2f), StrokeCap.Round)
            drawCircle(coat.accent.copy(alpha = 0.42f), w * 0.034f, tip)
            drawCircle(coat.accent, w * 0.020f, tip)
            drawCircle(Color.White, w * 0.009f, tip)
        }

        val leftGillAnchor = Offset(cx - headW * 0.43f, gillBaseY)
        val rightGillAnchor = Offset(cx + headW * 0.43f, gillBaseY)
        gillAnglesLeft.forEachIndexed { idx, a -> drawGillFrond(leftGillAnchor, a, idx * 0.75f, isLeft = true) }
        gillAnglesRight.forEachIndexed { idx, a -> drawGillFrond(rightGillAnchor, a, idx * 0.75f, isLeft = false) }

        drawRoundRect(coat.shade, Offset(cx - torsoW * 0.5f, torsoTop), Size(torsoW, torsoH), CornerRadius(torsoW * 0.46f, torsoW * 0.46f))
        drawRoundRect(coat.body, Offset(cx - torsoW * 0.48f, torsoTop), Size(torsoW * 0.96f, torsoH * 0.94f), CornerRadius(torsoW * 0.44f, torsoW * 0.44f))
        drawOval(coat.belly, Offset(cx - torsoW * 0.28f, torsoTop + torsoH * 0.16f), Size(torsoW * 0.56f, torsoH * 0.68f))
        drawStarSpark(Offset(cx, torsoTop + torsoH * 0.46f), w * (0.036f + breath * 0.008f), coat.accent)

        val footY = torsoTop + torsoH * 0.78f
        drawOval(coat.shade, Offset(cx - torsoW * 0.42f, footY), Size(w * 0.11f, h * 0.065f))
        drawOval(coat.shade, Offset(cx + torsoW * 0.42f - w * 0.11f, footY), Size(w * 0.11f, h * 0.065f))

        val armLift = if (isTrickExcited || mood == PipMood.CHEER || mood == PipMood.VICTORY || mood == PipMood.FEVER) -h * 0.065f else sin(fxPhase) * h * 0.015f
        drawOval(coat.body, Offset(cx - torsoW * 0.58f, torsoTop + torsoH * 0.24f + armLift), Size(w * 0.115f, h * 0.068f))
        drawOval(coat.body, Offset(cx + torsoW * 0.58f - w * 0.115f, torsoTop + torsoH * 0.24f + armLift), Size(w * 0.115f, h * 0.068f))

        drawRoundRect(coat.shade, Offset(cx - headW * 0.5f, headTop + h * 0.015f), Size(headW, headH), CornerRadius(headH * 0.52f, headH * 0.52f))
        drawRoundRect(coat.body, Offset(cx - headW * 0.5f, headTop), Size(headW, headH * 0.96f), CornerRadius(headH * 0.50f, headH * 0.50f))
        drawOval(Color.White.copy(alpha = 0.34f), Offset(cx - headW * 0.26f, headTop + headH * 0.10f), Size(headW * 0.52f, headH * 0.20f))

        val isLumiHappy = mood == PipMood.CHEER || mood == PipMood.VICTORY || mood == PipMood.FEVER
        val eyeY = headTop + headH * 0.48f
        val eyeX = headW * 0.25f
        val lumiBlushAlpha = if (isLumiHappy) 0.62f else 0.35f
        val lumiBlushW = if (isLumiHappy) w * 0.112f else w * 0.095f
        val lumiBlushH = if (isLumiHappy) h * 0.058f else h * 0.048f
        drawOval(coat.shade.copy(alpha = lumiBlushAlpha), Offset(cx - headW * 0.39f, eyeY + h * 0.028f), Size(lumiBlushW, lumiBlushH))
        drawOval(coat.shade.copy(alpha = lumiBlushAlpha), Offset(cx + headW * 0.39f - lumiBlushW, eyeY + h * 0.028f), Size(lumiBlushW, lumiBlushH))
        drawCircle(coat.accent, w * 0.011f, Offset(cx - headW * 0.35f, eyeY + h * 0.052f))
        drawCircle(coat.accent, w * 0.011f, Offset(cx + headW * 0.35f, eyeY + h * 0.052f))

        val eyeDark = Color(0xFF1E1B4B)
        when {
            mood == PipMood.CHEER || mood == PipMood.VICTORY -> {
                drawHappyArcEye(Offset(cx - eyeX, eyeY), w * 0.062f, eyeDark)
                drawHappyArcEye(Offset(cx + eyeX, eyeY), w * 0.062f, eyeDark)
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
                drawCircle(coat.accent.copy(alpha = 0.75f), er * 0.45f, Offset(cx - eyeX + er * 0.15f, eyeY + er * 0.25f))
                drawCircle(coat.accent.copy(alpha = 0.75f), er * 0.45f, Offset(cx + eyeX + er * 0.15f, eyeY + er * 0.25f))
                drawCircle(Color.White, er * 0.36f, Offset(cx - eyeX - er * 0.24f, eyeY - er * 0.24f))
                drawCircle(Color.White, er * 0.36f, Offset(cx + eyeX - er * 0.24f, eyeY - er * 0.24f))
                if (mood == PipMood.FEVER) {
                    drawStarSpark(Offset(cx - eyeX, eyeY), er * 0.68f, Color(0xFFFDE047))
                    drawStarSpark(Offset(cx + eyeX, eyeY), er * 0.68f, Color(0xFFFDE047))
                }
            }
        }

        val smileY = eyeY + h * 0.036f
        when {
            isLumiHappy -> {
                drawBigHappySmile(
                    center = Offset(cx, smileY),
                    width = w * 0.165f,
                    height = h * 0.076f,
                    inkColor = eyeDark
                )
            }
            mood == PipMood.OOPS -> {
                drawCircle(eyeDark, w * 0.024f, Offset(cx, smileY + h * 0.014f), style = Stroke((w * 0.018f).coerceAtLeast(1.2f)))
            }
            else -> {
                val smilePath = mascotScratchPathA.apply {
                    rewind()
                    moveTo(cx - w * 0.058f, smileY)
                    quadraticTo(cx - w * 0.028f, smileY + h * 0.028f, cx, smileY + h * 0.004f)
                    quadraticTo(cx + w * 0.028f, smileY + h * 0.028f, cx + w * 0.058f, smileY)
                }
                drawPath(smilePath, eyeDark, style = Stroke(width = (w * 0.020f).coerceAtLeast(1.2f), cap = StrokeCap.Round))
            }
        }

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

private val AURORA_FX_COLORS = listOf(
    Color(0xFF18B86A).copy(alpha = 0.42f),
    Color(0xFF38BDF8).copy(alpha = 0.45f),
    Color(0xFFEC4899).copy(alpha = 0.42f),
    Color(0xFFF59E0B).copy(alpha = 0.45f),
    Color(0xFF18B86A).copy(alpha = 0.42f)
)

private fun DrawScope.drawMascotFxBehind(
    fxId: String,
    cx: Float,
    cy: Float,
    w: Float,
    h: Float,
    phase: Float,
    frostCache: FrostBrushCache? = null,
    cinderellaCache: CinderellaBrushCache? = null
) {
    when (fxId) {
        "fx_aurora" -> {
            val r = w * 0.43f
            drawCircle(
                brush = Brush.sweepGradient(
                    colors = AURORA_FX_COLORS,
                    center = Offset(cx, cy)
                ),
                radius = r,
                center = Offset(cx, cy),
                style = Stroke(width = w * 0.055f)
            )
        }
        "fx_orbit" -> {
            drawOval(
                color = Color(0xFF6366F1).copy(alpha = 0.24f),
                topLeft = Offset(cx - w * 0.44f, cy - h * 0.18f),
                size = Size(w * 0.88f, h * 0.36f),
                style = Stroke(width = w * 0.018f)
            )
            val ox = cx + cos(phase) * w * 0.42f
            val oy = cy + sin(phase) * h * 0.16f
            if (sin(phase) < 0f) {
                drawCircle(Color(0xFF6366F1), w * 0.042f, Offset(ox, oy))
            }
        }
        "fx_frost_blizzard", "fx_borealis_flurry" -> {
            drawFrostBlizzardFxBehind(cx, cy, w, h, phase, frostCache = frostCache)
        }
        "fx_glacier_palace", "fx_glacier_prisms" -> {
            drawGlacierPalaceFxBehind(cx, cy, w, h, phase, frostCache = frostCache)
        }
        "fx_fairy_godmother", "theme_glass_slipper" -> {
            drawFairyGodmotherFxBehind(cx, cy, w, h, phase, cinderellaCache = cinderellaCache)
        }
        "fx_midnight_chime", "theme_midnight_ball" -> {
            drawMidnightChimeFxBehind(cx, cy, w, h, phase, cinderellaCache = cinderellaCache)
        }
        "fx_sky_lanterns", "fx_lantern_flotilla" -> {
            drawSkyLanternFestivalFxBehind(cx, cy, w, h, phase)
        }
        "fx_sundrop_bloom", "fx_sundrop_petals" -> {
            drawSundropBloomFxBehind(cx, cy, w, h, phase)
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
            val b1y = h * (0.78f - ((phase / (2 * PI)).toFloat() * 0.60f))
            val b2y = h * (0.82f - ((((phase + 2.2f) % (2 * PI)) / (2 * PI)).toFloat() * 0.62f))
            val b3y = h * (0.74f - ((((phase + 4.1f) % (2 * PI)) / (2 * PI)).toFloat() * 0.56f))
            drawCircle(Color(0xFF38BDF8).copy(alpha = 0.42f), w * 0.048f, Offset(w * 0.15f, b1y))
            drawCircle(Color.White.copy(alpha = 0.7f), w * 0.015f, Offset(w * 0.138f, b1y - w * 0.012f))
            drawCircle(Color(0xFFF472B6).copy(alpha = 0.42f), w * 0.04f, Offset(w * 0.86f, b2y))
            drawCircle(Color(0xFF34D399).copy(alpha = 0.42f), w * 0.032f, Offset(w * 0.22f, b3y))
        }
        "fx_orbit" -> {
            val ox = cx + cos(phase) * w * 0.42f
            val oy = cy + sin(phase) * h * 0.16f
            if (sin(phase) >= 0f) {
                drawCircle(Color(0xFF38BDF8), w * 0.046f, Offset(ox, oy))
                drawCircle(Color.White.copy(alpha = 0.7f), w * 0.015f, Offset(ox - w * 0.012f, oy - w * 0.012f))
            }
            val ox2 = cx + cos(phase + PI.toFloat()) * w * 0.42f
            val oy2 = cy + sin(phase + PI.toFloat()) * h * 0.16f
            drawStarSpark(Offset(ox2, oy2), w * 0.058f, Color(0xFFF59E0B))
        }
        "fx_lightning" -> {
            val pulse = 0.6f + 0.4f * sin(phase * 2f)
            drawMiniBolt(Offset(w * 0.13f, h * 0.36f), w * 0.068f * pulse, Color(0xFFFBBF24))
            drawMiniBolt(Offset(w * 0.87f, h * 0.44f), w * 0.064f * (1.2f - pulse * 0.4f), Color(0xFF22C977))
        }
        "fx_aurora" -> {
            drawStarSpark(Offset(w * 0.14f, h * 0.20f), w * 0.052f * s1, Color(0xFFEC4899))
            drawStarSpark(Offset(w * 0.86f, h * 0.22f), w * 0.052f * s2, Color(0xFF38BDF8))
        }
        "fx_frost_blizzard", "fx_borealis_flurry" -> {
            drawFrostBlizzardFxFront(w, h, phase)
        }
        "fx_glacier_palace", "fx_glacier_prisms" -> {
            drawGlacierPalaceFxFront(w, h, phase)
        }
        "fx_sky_lanterns", "fx_lantern_flotilla" -> {
            drawSkyLanternFestivalFxFront(w, h, phase)
        }
        "fx_sundrop_bloom", "fx_sundrop_petals" -> {
            drawSundropBloomFxFront(w, h, phase)
        }
        "fx_fairy_godmother", "theme_glass_slipper" -> {
            drawFairyGodmotherFxFront(w, h, phase)
        }
        "fx_midnight_chime", "theme_midnight_ball" -> {
            drawMidnightChimeFxFront(w, h, phase)
        }
    }

    if (mood == PipMood.CHEER || mood == PipMood.FEVER || mood == PipMood.VICTORY) {
        drawStarSpark(Offset(w * 0.14f, h * 0.22f), w * 0.052f * s1, Color(0xFFF59E0B))
        drawStarSpark(Offset(w * 0.86f, h * 0.18f), w * 0.048f * s2, Color(0xFF38BDF8))
    }
}

private val mascotScratchPathA = Path()
private val mascotScratchPathB = Path()

private fun DrawScope.drawMiniBolt(center: Offset, r: Float, color: Color) {
    val p = mascotScratchPathA.apply {
        rewind()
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
    val outer = mascotScratchPathA.apply {
        rewind()
        moveTo(baseLeft.x, baseLeft.y)
        quadraticTo(tip.x - (baseRight.x - baseLeft.x) * 0.12f, tip.y, tip.x, tip.y)
        quadraticTo(tip.x + (baseRight.x - baseLeft.x) * 0.18f, tip.y, baseRight.x, baseRight.y)
        close()
    }
    drawPath(outer, outerColor)

    val center = Offset((tip.x + baseLeft.x + baseRight.x) / 3f, (tip.y + baseLeft.y + baseRight.y) / 3f)
    fun lerp(a: Offset, b: Offset, t: Float) = Offset(a.x + (b.x - a.x) * t, a.y + (b.y - a.y) * t)
    val inner = mascotScratchPathA.apply {
        rewind()
        moveTo(lerp(center, baseLeft, 0.55f).x, lerp(center, baseLeft, 0.55f).y)
        lineTo(lerp(center, tip, 0.62f).x, lerp(center, tip, 0.62f).y)
        lineTo(lerp(center, baseRight, 0.55f).x, lerp(center, baseRight, 0.55f).y)
        close()
    }
    drawPath(inner, innerColor)
}

internal fun DrawScope.drawHappyArcEye(center: Offset, radius: Float, color: Color) {
    val path = mascotScratchPathA.apply {
        rewind()
        moveTo(center.x - radius, center.y + radius * 0.32f)
        quadraticTo(center.x, center.y - radius * 1.15f, center.x + radius, center.y + radius * 0.32f)
    }
    drawPath(
        path = path,
        color = color,
        style = Stroke(width = (radius * 0.34f).coerceAtLeast(1.8f), cap = StrokeCap.Round, join = StrokeJoin.Round)
    )
}

internal fun DrawScope.drawBigHappySmile(
    center: Offset,
    width: Float,
    height: Float,
    inkColor: Color
) {
    val halfW = width * 0.5f
    val topY = center.y - height * 0.10f
    val smilePath = mascotScratchPathA.apply {
        rewind()
        moveTo(center.x - halfW, topY)
        quadraticTo(center.x, topY + height * 0.14f, center.x + halfW, topY)
        quadraticTo(center.x + halfW * 0.85f, topY + height * 1.05f, center.x, topY + height * 1.05f)
        quadraticTo(center.x - halfW * 0.85f, topY + height * 1.05f, center.x - halfW, topY)
        close()
    }
    drawPath(smilePath, Color(0xFFBE123C))
    val tonguePath = mascotScratchPathB.apply {
        rewind()
        moveTo(center.x - halfW * 0.54f, topY + height * 0.62f)
        quadraticTo(center.x, topY + height * 0.36f, center.x + halfW * 0.54f, topY + height * 0.62f)
        quadraticTo(center.x, topY + height * 1.04f, center.x - halfW * 0.54f, topY + height * 0.62f)
        close()
    }
    drawPath(tonguePath, Color(0xFFFB7185))
    drawPath(
        path = smilePath,
        color = inkColor,
        style = Stroke(width = (width * 0.11f).coerceAtLeast(1.4f), cap = StrokeCap.Round, join = StrokeJoin.Round)
    )
}

internal fun DrawScope.drawStarSpark(center: Offset, r: Float, color: Color) {
    val path = mascotScratchPathA.apply {
        rewind()
        moveTo(center.x, center.y - r)
        quadraticTo(center.x, center.y, center.x + r, center.y)
        quadraticTo(center.x, center.y, center.x, center.y + r)
        quadraticTo(center.x, center.y, center.x - r, center.y)
        quadraticTo(center.x, center.y, center.x, center.y - r)
        close()
    }
    drawPath(path, color)
}

internal fun DrawScope.drawMascotHat(
    hatId: String,
    mascotId: String,
    cx: Float,
    headTop: Float,
    bodyW: Float,
    eyeY: Float,
    w: Float,
    h: Float,
    frostCache: FrostBrushCache? = null,
    cinderellaCache: CinderellaBrushCache? = null
) {
    when (hatId) {
        "hat_crown" -> {
            val primary = Color(0xFFFBBF24)
            val rim = Color(0xFFF59E0B)
            val cw = bodyW * 0.54f
            val ch = h * 0.19f
            val baseY = headTop + h * 0.04f
            val crownPath = mascotScratchPathA.apply {
                rewind()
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
            val haloY = headTop - h * 0.068f
            drawOval(Color(0xFF22D3EE), Offset(cx - bodyW * 0.44f, haloY - h * 0.045f), Size(bodyW * 0.88f, h * 0.09f), style = Stroke(w * 0.024f))
            drawOval(Color(0xFFFF7EB6), Offset(cx - bodyW * 0.30f, haloY - h * 0.028f), Size(bodyW * 0.60f, h * 0.056f), style = Stroke(w * 0.016f))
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
            val bandPath = mascotScratchPathA.apply {
                rewind()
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
            val cone = mascotScratchPathA.apply {
                rewind()
                moveTo(cx - bodyW * 0.28f, brimY)
                lineTo(cx + w * 0.04f, headTop - h * 0.25f)
                lineTo(cx + bodyW * 0.28f, brimY)
                close()
            }
            drawPath(cone, Color(0xFF4F46E5))
            drawStarSpark(Offset(cx, headTop - h * 0.08f), w * 0.04f, Color(0xFFFDE047))
        }
        "hat_pebble_chef" -> {
            // Aero Exclusive: Holo HUD Crest — sleek golden tech-crest fins + glowing cyan holographic HUD ring!
            val baseY = headTop + h * 0.015f
            val crestW = bodyW * 0.72f
            val finStroke = (w * 0.015f).coerceAtLeast(1.1f)
            // Swept golden mecha V-crest above forehead
            val vCrest = mascotScratchPathA.apply {
                rewind()
                moveTo(cx - crestW * 0.48f, baseY - h * 0.075f)
                lineTo(cx, baseY + h * 0.012f)
                lineTo(cx + crestW * 0.48f, baseY - h * 0.075f)
                lineTo(cx + crestW * 0.36f, baseY - h * 0.008f)
                lineTo(cx, baseY + h * 0.036f)
                lineTo(cx - crestW * 0.36f, baseY - h * 0.008f)
                close()
            }
            drawPath(vCrest, Color(0xFFFBBF24))
            drawPath(vCrest, Color(0xFF78350F), style = Stroke(finStroke, join = StrokeJoin.Round))
            // Hovering glowing cyan holographic HUD arc-ring
            val hudY = baseY - h * 0.095f
            drawOval(
                color = Color(0xFF38BDF8).copy(alpha = 0.85f),
                topLeft = Offset(cx - crestW * 0.42f, hudY - h * 0.028f),
                size = Size(crestW * 0.84f, h * 0.056f),
                style = Stroke((w * 0.018f).coerceAtLeast(1.2f))
            )
            drawCircle(Color(0xFF38BDF8), w * 0.030f, Offset(cx, baseY + h * 0.004f))
            drawCircle(Color(0xFFE0F2FE), w * 0.014f, Offset(cx, baseY + h * 0.004f))
        }
        "hat_frost_tiara" -> {
            drawFrostQueenTiara(cx, headTop, bodyW, w, h, frostCache = frostCache)
        }
        "hat_frost_veil_crown" -> {
            drawSnowflakeCoronetHat(cx, headTop, bodyW, w, h)
        }
        "hat_glass_tiara" -> {
            drawGlassSlipperTiara(cx, headTop, bodyW, w, h, cinderellaCache = cinderellaCache)
        }
        "hat_bibbidi_fascinator" -> {
            drawBibbidiCircletHat(cx, headTop, bodyW, w, h)
        }
        "hat_sun_diadem" -> {
            drawSunDiademTiara(cx, headTop, bodyW, w, h)
        }
        "hat_floral_braid_crown" -> {
            drawWildflowerGarlandCrown(cx, headTop, bodyW, w, h)
        }
        "hat_pascal_pal" -> {
            drawCrownlingChameleonHat(cx, headTop, bodyW, w, h)
        }
        "hat_bloop_tiara" -> {
            val px = (w / 18f)
            val py = (h / 18f)
            val baseY = headTop - 0.1f * py
            val gold = Color(0xFFFACC15)
            val goldShade = Color(0xFFCA8A04)
            drawRect(goldShade, Offset(cx - 3.6f * px, baseY - 1.1f * py), Size(7.2f * px, 1.2f * py))
            drawRect(gold, Offset(cx - 3.6f * px, baseY - 2.1f * py), Size(1.5f * px, 1.4f * py))
            drawRect(gold, Offset(cx - 0.9f * px, baseY - 2.9f * py), Size(1.8f * px, 2.2f * py))
            drawRect(gold, Offset(cx + 2.1f * px, baseY - 2.1f * py), Size(1.5f * px, 1.4f * py))
            drawRect(Color(0xFFEF4444), Offset(cx - 0.5f * px, baseY - 1.7f * py), Size(1.0f * px, 0.9f * py))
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
