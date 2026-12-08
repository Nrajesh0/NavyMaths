package com.example.ui.components

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

/**
 * Multi-channel animation rig enabling genuinely distinct physics, secondary props,
 * and coordinated parallel choreography for each of the 6 mascots.
 */
internal class MascotMotionRig {
    val jumpAnim = Animatable(0f)       // vertical lift (positive = up)
    val shiftXAnim = Animatable(0f)     // horizontal offset fraction of canvas width
    val tiltAnim = Animatable(0f)       // rotation in degrees
    val scaleXAnim = Animatable(1f)     // horizontal squash/stretch
    val scaleYAnim = Animatable(1f)     // vertical squash/stretch
    val extraPoseAnim = Animatable(0f)  // 0..1 mascot-specific secondary pose (yuzu toss, ear-copter, wing spread, etc.)
    val burstProgress = Animatable(1f)  // 0..1 bespoke trick particle burst (1f = inactive)

    suspend fun snapToNeutral() {
        jumpAnim.snapTo(0f)
        shiftXAnim.snapTo(0f)
        tiltAnim.snapTo(0f)
        scaleXAnim.snapTo(1f)
        scaleYAnim.snapTo(1f)
        extraPoseAnim.snapTo(0f)
        burstProgress.snapTo(1f)
    }

    suspend fun settleToNeutral() = coroutineScope {
        launch { jumpAnim.animateTo(0f, spring(dampingRatio = 0.65f, stiffness = Spring.StiffnessMediumLow)) }
        launch { shiftXAnim.animateTo(0f, spring(dampingRatio = 0.72f, stiffness = Spring.StiffnessMediumLow)) }
        launch {
            val cur = tiltAnim.value
            val normalized = ((cur % 360f) + 360f) % 360f
            val shortest = if (normalized > 180f) normalized - 360f else normalized
            tiltAnim.snapTo(shortest)
            tiltAnim.animateTo(0f, spring(dampingRatio = 0.72f, stiffness = Spring.StiffnessMediumLow))
        }
        launch { scaleXAnim.animateTo(1f, spring(dampingRatio = 0.60f, stiffness = Spring.StiffnessMedium)) }
        launch { scaleYAnim.animateTo(1f, spring(dampingRatio = 0.60f, stiffness = Spring.StiffnessMedium)) }
        launch { extraPoseAnim.animateTo(0f, tween(180, easing = FastOutSlowInEasing)) }
    }
}

/**
 * Plays a bespoke, species-matched signature tap animation (4 unique tricks per mascot = 24 total).
 * Always cleanly returns to neutral pose and resets [onMoodChange] to null so eyes return to normal!
 */
internal suspend fun playMascotSignatureTrick(
    mascotId: String,
    trickIndex: Int,
    rig: MascotMotionRig,
    onMoodChange: (PipMood?) -> Unit
) {
    rig.snapToNeutral()
    rig.burstProgress.snapTo(0f)

    when (mascotId) {
        // =========================================================================
        // 1. PIP (Spark Fox) — Electric, zippy, snappy dashes & agile flips
        // =========================================================================
        "mascot_pip" -> when (trickIndex % 4) {
            0 -> {
                // Volt Zig-Zag Dash: crouch -> fast electric dash left-right -> snap back
                onMoodChange(PipMood.FEVER)
                coroutineScope {
                    launch { rig.scaleXAnim.animateTo(1.16f, tween(80)) }
                    launch { rig.scaleYAnim.animateTo(0.84f, tween(80)) }
                    launch { rig.extraPoseAnim.animateTo(1f, tween(110)) }
                }
                coroutineScope {
                    launch { rig.burstProgress.animateTo(1f, tween(600, easing = LinearEasing)) }
                    launch {
                        rig.scaleXAnim.animateTo(0.94f, tween(70))
                        rig.scaleYAnim.animateTo(1.08f, tween(70))
                    }
                    launch {
                        rig.shiftXAnim.animateTo(-0.14f, tween(85, easing = FastOutSlowInEasing))
                        rig.shiftXAnim.animateTo(0.15f, tween(105, easing = FastOutSlowInEasing))
                        rig.shiftXAnim.animateTo(-0.08f, tween(90, easing = FastOutSlowInEasing))
                        rig.shiftXAnim.animateTo(0f, spring(dampingRatio = 0.55f, stiffness = Spring.StiffnessMedium))
                    }
                    launch {
                        rig.tiltAnim.animateTo(-14f, tween(85))
                        rig.tiltAnim.animateTo(15f, tween(105))
                        rig.tiltAnim.animateTo(-7f, tween(90))
                        rig.tiltAnim.animateTo(0f, tween(110))
                    }
                    launch {
                        rig.jumpAnim.animateTo(0.55f, tween(110))
                        rig.jumpAnim.animateTo(0f, spring(dampingRatio = 0.52f))
                    }
                }
            }
            1 -> {
                // Thunder Front-Flip: agile crouch -> crisp 360° somersault -> bouncy squash landing
                onMoodChange(PipMood.CHEER)
                coroutineScope {
                    launch { rig.scaleXAnim.animateTo(1.18f, tween(90)) }
                    launch { rig.scaleYAnim.animateTo(0.80f, tween(90)) }
                }
                coroutineScope {
                    launch { rig.burstProgress.animateTo(1f, tween(560, easing = LinearEasing)) }
                    launch { rig.extraPoseAnim.animateTo(1f, tween(180)) }
                    launch {
                        rig.scaleXAnim.animateTo(0.88f, tween(110))
                        delay(260)
                        rig.scaleXAnim.animateTo(1.14f, tween(90))
                        rig.scaleXAnim.animateTo(1f, spring(dampingRatio = 0.50f))
                    }
                    launch {
                        rig.scaleYAnim.animateTo(1.15f, tween(110))
                        delay(260)
                        rig.scaleYAnim.animateTo(0.86f, tween(90))
                        rig.scaleYAnim.animateTo(1f, spring(dampingRatio = 0.50f))
                    }
                    launch {
                        rig.jumpAnim.animateTo(1.38f, tween(210, easing = FastOutSlowInEasing))
                        rig.jumpAnim.animateTo(0f, spring(dampingRatio = 0.52f, stiffness = Spring.StiffnessMediumLow))
                    }
                    launch {
                        rig.tiltAnim.animateTo(360f, tween(410, easing = FastOutSlowInEasing))
                        rig.tiltAnim.snapTo(0f)
                    }
                }
            }
            2 -> {
                // Turbo Tail-Whirl & Double Spark Hop
                onMoodChange(PipMood.FEVER)
                coroutineScope {
                    launch { rig.burstProgress.animateTo(1f, tween(640, easing = LinearEasing)) }
                    launch { rig.extraPoseAnim.animateTo(1f, tween(140)) }
                    launch {
                        repeat(2) { i ->
                            rig.jumpAnim.animateTo(0.95f + i * 0.2f, tween(135, easing = FastOutSlowInEasing))
                            rig.jumpAnim.animateTo(0f, tween(135, easing = FastOutSlowInEasing))
                        }
                    }
                    launch {
                        for (deg in listOf(-10f, 10f, -8f, 8f, 0f)) {
                            rig.tiltAnim.animateTo(deg, tween(105))
                        }
                    }
                }
            }
            else -> {
                // Playful Fox Pounce Pop
                onMoodChange(PipMood.CHEER)
                coroutineScope {
                    launch { rig.scaleXAnim.animateTo(1.22f, tween(150, easing = FastOutSlowInEasing)) }
                    launch { rig.scaleYAnim.animateTo(0.76f, tween(150, easing = FastOutSlowInEasing)) }
                    launch { rig.tiltAnim.animateTo(-10f, tween(150)) }
                }
                coroutineScope {
                    launch { rig.burstProgress.animateTo(1f, tween(520, easing = LinearEasing)) }
                    launch { rig.extraPoseAnim.animateTo(1f, tween(120)) }
                    launch {
                        rig.jumpAnim.animateTo(1.35f, spring(dampingRatio = 0.44f, stiffness = Spring.StiffnessMedium))
                        rig.jumpAnim.animateTo(0f, spring(dampingRatio = 0.58f, stiffness = Spring.StiffnessLow))
                    }
                    launch {
                        rig.scaleXAnim.animateTo(0.86f, tween(120))
                        rig.scaleXAnim.animateTo(1f, spring(dampingRatio = 0.48f))
                    }
                    launch {
                        rig.scaleYAnim.animateTo(1.18f, tween(120))
                        rig.scaleYAnim.animateTo(1f, spring(dampingRatio = 0.48f))
                    }
                    launch {
                        rig.tiltAnim.animateTo(8f, tween(140))
                        rig.tiltAnim.animateTo(0f, spring(dampingRatio = 0.55f))
                    }
                }
            }
        }

        // =========================================================================
        // 2. MOCHI (Cloud Bunny) — Marshmallow squish, ear-copter hover & cloud drift
        // =========================================================================
        "mascot_mochi" -> when (trickIndex % 4) {
            0 -> {
                // Ear-Copter Levitation: rapidly flaps long ears to float up, sways gently, drifts down!
                onMoodChange(PipMood.CHEER)
                coroutineScope {
                    launch { rig.burstProgress.animateTo(1f, tween(760, easing = LinearEasing)) }
                    launch {
                        rig.extraPoseAnim.animateTo(1f, tween(130))
                        delay(420)
                        rig.extraPoseAnim.animateTo(0f, tween(220))
                    }
                    launch {
                        rig.jumpAnim.animateTo(1.32f, tween(300, easing = FastOutSlowInEasing))
                        delay(180)
                        rig.jumpAnim.animateTo(0f, tween(320, easing = FastOutSlowInEasing))
                    }
                    launch {
                        rig.shiftXAnim.animateTo(-0.08f, tween(220, easing = FastOutSlowInEasing))
                        rig.shiftXAnim.animateTo(0.08f, tween(260, easing = FastOutSlowInEasing))
                        rig.shiftXAnim.animateTo(0f, tween(240, easing = FastOutSlowInEasing))
                    }
                    launch {
                        rig.tiltAnim.animateTo(-9f, tween(220))
                        rig.tiltAnim.animateTo(9f, tween(260))
                        rig.tiltAnim.animateTo(0f, tween(240))
                    }
                }
            }
            1 -> {
                // Ultra-Squishy Marshmallow Boing (classic jelly squash-and-stretch)
                onMoodChange(PipMood.CHEER)
                coroutineScope {
                    launch { rig.burstProgress.animateTo(1f, tween(640, easing = LinearEasing)) }
                    launch {
                        rig.scaleXAnim.animateTo(1.28f, tween(130, easing = FastOutSlowInEasing))
                        rig.scaleXAnim.animateTo(0.80f, tween(140, easing = FastOutSlowInEasing))
                        rig.scaleXAnim.animateTo(1.12f, tween(120, easing = FastOutSlowInEasing))
                        rig.scaleXAnim.animateTo(1f, spring(dampingRatio = 0.42f, stiffness = Spring.StiffnessMediumLow))
                    }
                    launch {
                        rig.scaleYAnim.animateTo(0.72f, tween(130, easing = FastOutSlowInEasing))
                        rig.scaleYAnim.animateTo(1.24f, tween(140, easing = FastOutSlowInEasing))
                        rig.scaleYAnim.animateTo(0.88f, tween(120, easing = FastOutSlowInEasing))
                        rig.scaleYAnim.animateTo(1f, spring(dampingRatio = 0.42f, stiffness = Spring.StiffnessMediumLow))
                    }
                    launch {
                        delay(120)
                        rig.jumpAnim.animateTo(0.85f, tween(150, easing = FastOutSlowInEasing))
                        rig.jumpAnim.animateTo(0f, spring(dampingRatio = 0.50f))
                    }
                }
            }
            2 -> {
                // Dreamy Cloud Cradle Sway (blissful closed happy eyes & gentle dreamy rock)
                onMoodChange(PipMood.CHEER)
                coroutineScope {
                    launch { rig.burstProgress.animateTo(1f, tween(700, easing = LinearEasing)) }
                    launch { rig.extraPoseAnim.animateTo(0.75f, tween(200)) }
                    launch {
                        rig.jumpAnim.animateTo(0.75f, tween(260, easing = FastOutSlowInEasing))
                        delay(180)
                        rig.jumpAnim.animateTo(0f, tween(280, easing = FastOutSlowInEasing))
                    }
                    launch {
                        for (deg in listOf(-17f, 17f, -11f, 11f, 0f)) {
                            rig.tiltAnim.animateTo(deg, tween(130, easing = FastOutSlowInEasing))
                        }
                    }
                }
            }
            else -> {
                // Triple Bunny Hop (3 rhythmic escalating bunny hops!)
                onMoodChange(PipMood.CHEER)
                coroutineScope {
                    launch { rig.burstProgress.animateTo(1f, tween(680, easing = LinearEasing)) }
                    launch { rig.extraPoseAnim.animateTo(0.85f, tween(150)) }
                    launch {
                        val heights = listOf(0.55f, 0.85f, 1.25f)
                        val shifts = listOf(-0.07f, 0.07f, 0f)
                        heights.forEachIndexed { idx, h ->
                            launch { rig.shiftXAnim.animateTo(shifts[idx], tween(120)) }
                            rig.scaleYAnim.animateTo(1.12f, tween(90))
                            rig.jumpAnim.animateTo(h, tween(110, easing = FastOutSlowInEasing))
                            rig.jumpAnim.animateTo(0f, tween(105, easing = FastOutSlowInEasing))
                            rig.scaleYAnim.animateTo(0.88f, tween(60))
                            rig.scaleYAnim.animateTo(1f, tween(60))
                        }
                    }
                }
            }
        }

        // =========================================================================
        // 3. KIBO (Scholar Owl) — Poised owl head-cock, wide wing-flap hover & insight spin
        // =========================================================================
        "mascot_kibo" -> when (trickIndex % 4) {
            0 -> {
                // Curious Owl Head-Cock (signature real owl -24° hold -> +24° hold -> crisp center, eyes WIDE OPEN!)
                onMoodChange(null)
                coroutineScope {
                    launch { rig.burstProgress.animateTo(1f, tween(760, easing = LinearEasing)) }
                    launch { rig.extraPoseAnim.animateTo(1f, tween(160)) } // spectacle glint!
                    launch {
                        rig.tiltAnim.animateTo(-24f, spring(dampingRatio = 0.55f, stiffness = Spring.StiffnessMedium))
                        delay(150)
                        rig.tiltAnim.animateTo(24f, spring(dampingRatio = 0.55f, stiffness = Spring.StiffnessMedium))
                        delay(140)
                        onMoodChange(PipMood.CHEER)
                        rig.tiltAnim.animateTo(0f, spring(dampingRatio = 0.65f, stiffness = Spring.StiffnessMedium))
                    }
                    launch {
                        rig.scaleYAnim.animateTo(1.06f, tween(140))
                        delay(380)
                        rig.scaleYAnim.animateTo(1f, tween(160))
                    }
                }
            }
            1 -> {
                // Eureka Wing-Flap Hover: spreads owl wings wide & hovers with golden star-eyes
                onMoodChange(PipMood.FEVER)
                coroutineScope {
                    launch { rig.burstProgress.animateTo(1f, tween(720, easing = LinearEasing)) }
                    launch {
                        rig.extraPoseAnim.animateTo(1f, tween(130))
                        delay(380)
                        rig.extraPoseAnim.animateTo(0f, tween(200))
                    }
                    launch {
                        rig.jumpAnim.animateTo(1.25f, tween(220, easing = FastOutSlowInEasing))
                        rig.jumpAnim.animateTo(1.02f, tween(120, easing = FastOutSlowInEasing))
                        rig.jumpAnim.animateTo(1.28f, tween(120, easing = FastOutSlowInEasing))
                        rig.jumpAnim.animateTo(0f, spring(dampingRatio = 0.62f, stiffness = Spring.StiffnessMediumLow))
                    }
                }
            }
            2 -> {
                // Scholarly Bow & Proud Chest Puff
                onMoodChange(PipMood.CHEER)
                coroutineScope {
                    launch { rig.burstProgress.animateTo(1f, tween(640, easing = LinearEasing)) }
                    launch {
                        // Dignified dip
                        rig.scaleYAnim.animateTo(0.84f, tween(160, easing = FastOutSlowInEasing))
                        delay(90)
                        // Proud tall rise
                        rig.scaleYAnim.animateTo(1.14f, spring(dampingRatio = 0.52f, stiffness = Spring.StiffnessMedium))
                        delay(120)
                        rig.scaleYAnim.animateTo(1f, tween(180))
                    }
                    launch {
                        rig.scaleXAnim.animateTo(1.10f, tween(160))
                        delay(90)
                        rig.scaleXAnim.animateTo(0.95f, tween(160))
                        delay(120)
                        rig.scaleXAnim.animateTo(1f, tween(180))
                    }
                    launch {
                        rig.tiltAnim.animateTo(11f, tween(160))
                        delay(90)
                        rig.tiltAnim.animateTo(-4f, tween(160))
                        rig.tiltAnim.animateTo(0f, tween(160))
                    }
                    launch {
                        delay(200)
                        rig.extraPoseAnim.animateTo(1f, tween(180))
                    }
                }
            }
            else -> {
                // Starlight Insight Hover-Turn (graceful 360° wing-assisted pirouette)
                onMoodChange(PipMood.FEVER)
                coroutineScope {
                    launch { rig.burstProgress.animateTo(1f, tween(660, easing = LinearEasing)) }
                    launch { rig.extraPoseAnim.animateTo(1f, tween(160)) }
                    launch {
                        rig.jumpAnim.animateTo(1.10f, tween(200, easing = FastOutSlowInEasing))
                        delay(180)
                        rig.jumpAnim.animateTo(0f, spring(dampingRatio = 0.65f))
                    }
                    launch {
                        rig.tiltAnim.animateTo(360f, tween(460, easing = FastOutSlowInEasing))
                        rig.tiltAnim.snapTo(0f)
                    }
                }
            }
        }

        // =========================================================================
        // 4. AERO (Arc-Suit Hero) — Supersonic jet-boot banking, repulsor takeoff & Mach barrel-roll
        // =========================================================================
        "mascot_pebble" -> when (trickIndex % 4) {
            0 -> {
                // Supersonic Hover-Bank: sleek high-G banking swoop with deployed back stabilizers & cyan HUD!
                onMoodChange(PipMood.CHEER)
                coroutineScope {
                    launch { rig.burstProgress.animateTo(1f, tween(760, easing = LinearEasing)) }
                    launch {
                        rig.extraPoseAnim.animateTo(1f, tween(140, easing = FastOutSlowInEasing))
                        delay(420)
                        rig.extraPoseAnim.animateTo(0f, tween(200, easing = FastOutSlowInEasing))
                    }
                    launch {
                        rig.shiftXAnim.animateTo(-0.14f, tween(180, easing = FastOutSlowInEasing))
                        rig.shiftXAnim.animateTo(0.14f, tween(250, easing = FastOutSlowInEasing))
                        rig.shiftXAnim.animateTo(0f, spring(dampingRatio = 0.62f, stiffness = Spring.StiffnessMedium))
                    }
                    launch {
                        rig.jumpAnim.animateTo(1.12f, tween(180, easing = FastOutSlowInEasing))
                        rig.jumpAnim.animateTo(0.50f, tween(130, easing = FastOutSlowInEasing))
                        rig.jumpAnim.animateTo(1.18f, tween(140, easing = FastOutSlowInEasing))
                        rig.jumpAnim.animateTo(0f, spring(dampingRatio = 0.60f, stiffness = Spring.StiffnessMediumLow))
                    }
                    launch {
                        rig.tiltAnim.animateTo(-18f, tween(180, easing = FastOutSlowInEasing))
                        rig.tiltAnim.animateTo(18f, tween(250, easing = FastOutSlowInEasing))
                        rig.tiltAnim.animateTo(0f, spring(dampingRatio = 0.66f, stiffness = Spring.StiffnessMedium))
                    }
                }
            }
            1 -> {
                // Repulsor Super-Blast Takeoff: hero-landing charge -> explosive thruster surge -> beaming hover!
                onMoodChange(PipMood.FEVER)
                coroutineScope {
                    launch { rig.burstProgress.animateTo(1f, tween(740, easing = LinearEasing)) }
                    launch {
                        rig.scaleXAnim.animateTo(1.16f, tween(110, easing = FastOutSlowInEasing))
                        rig.scaleXAnim.animateTo(0.88f, tween(130, easing = FastOutSlowInEasing))
                        delay(190)
                        rig.scaleXAnim.animateTo(1.06f, tween(110))
                        rig.scaleXAnim.animateTo(1f, spring(dampingRatio = 0.58f))
                    }
                    launch {
                        rig.scaleYAnim.animateTo(0.84f, tween(110, easing = FastOutSlowInEasing))
                        rig.scaleYAnim.animateTo(1.16f, tween(130, easing = FastOutSlowInEasing))
                        delay(190)
                        rig.scaleYAnim.animateTo(0.94f, tween(110))
                        rig.scaleYAnim.animateTo(1f, spring(dampingRatio = 0.58f))
                    }
                    launch {
                        delay(100)
                        rig.extraPoseAnim.animateTo(1f, tween(160, easing = FastOutSlowInEasing))
                        rig.jumpAnim.animateTo(1.40f, spring(dampingRatio = 0.46f, stiffness = Spring.StiffnessMedium))
                        onMoodChange(PipMood.CHEER)
                        rig.extraPoseAnim.animateTo(0f, tween(220, easing = FastOutSlowInEasing))
                        rig.jumpAnim.animateTo(0f, spring(dampingRatio = 0.62f, stiffness = Spring.StiffnessMediumLow))
                    }
                }
            }
            2 -> {
                // Mach 360° Barrel-Roll: silky supersonic mid-air thruster spin with full stabilizer flare!
                onMoodChange(PipMood.CHEER)
                coroutineScope {
                    launch { rig.burstProgress.animateTo(1f, tween(720, easing = LinearEasing)) }
                    launch {
                        rig.extraPoseAnim.animateTo(1f, tween(140))
                        delay(360)
                        rig.extraPoseAnim.animateTo(0f, tween(200))
                    }
                    launch {
                        rig.jumpAnim.animateTo(1.28f, tween(200, easing = FastOutSlowInEasing))
                        delay(180)
                        rig.jumpAnim.animateTo(0f, spring(dampingRatio = 0.60f, stiffness = Spring.StiffnessMediumLow))
                    }
                    launch {
                        rig.tiltAnim.animateTo(360f, tween(470, easing = FastOutSlowInEasing))
                        rig.tiltAnim.snapTo(0f)
                    }
                }
            }
            else -> {
                // Heroic Hover-Pose & Arc-Core Pulse: buoyant double-thruster hover wave with beaming visor!
                onMoodChange(PipMood.CHEER)
                coroutineScope {
                    launch { rig.burstProgress.animateTo(1f, tween(740, easing = LinearEasing)) }
                    launch { rig.extraPoseAnim.animateTo(0.95f, tween(140)) }
                    launch {
                        for (h in listOf(0.80f, 0.34f, 1.15f, 0f)) {
                            rig.jumpAnim.animateTo(h, tween(155, easing = FastOutSlowInEasing))
                        }
                    }
                    launch {
                        for (deg in listOf(-12f, 12f, -8f, 8f, 0f)) {
                            rig.tiltAnim.animateTo(deg, tween(120, easing = FastOutSlowInEasing))
                        }
                    }
                    launch {
                        rig.shiftXAnim.animateTo(-0.08f, tween(165, easing = FastOutSlowInEasing))
                        rig.shiftXAnim.animateTo(0.08f, tween(195, easing = FastOutSlowInEasing))
                        rig.shiftXAnim.animateTo(0f, tween(175, easing = FastOutSlowInEasing))
                    }
                }
            }
        }

        // =========================================================================
        // 5. BYTE (8-Bit Arcade Pixel Bot) — Crisp quantized steps, glitch warp & 90° spins
        // =========================================================================
        "mascot_bloop" -> when (trickIndex % 4) {
            0 -> {
                // 8-Bit Warp Glitch: crisp discrete pixel-snaps left/right + equalizer visor!
                onMoodChange(PipMood.FEVER)
                coroutineScope {
                    launch { rig.burstProgress.animateTo(1f, tween(600, easing = LinearEasing)) }
                    launch { rig.extraPoseAnim.animateTo(1f, tween(80)) }
                    launch {
                        for (dx in listOf(-0.14f, 0.14f, -0.09f, 0.08f, 0f)) {
                            rig.shiftXAnim.snapTo(dx)
                            delay(85)
                        }
                    }
                    launch {
                        for (sy in listOf(1.12f, 0.90f, 1.08f, 0.94f, 1f)) {
                            rig.scaleYAnim.snapTo(sy)
                            delay(85)
                        }
                    }
                }
            }
            1 -> {
                // Retro Arcade Power-Up Stomp Jump (snappy stepped NES jump arc!)
                onMoodChange(PipMood.CHEER)
                coroutineScope {
                    launch { rig.burstProgress.animateTo(1f, tween(600, easing = LinearEasing)) }
                    launch {
                        // Crisp 8-bit frame steps
                        rig.scaleXAnim.snapTo(1.16f); rig.scaleYAnim.snapTo(0.84f)
                        delay(70)
                        rig.scaleXAnim.snapTo(0.92f); rig.scaleYAnim.snapTo(1.10f)
                        rig.jumpAnim.snapTo(0.70f)
                        delay(80)
                        rig.jumpAnim.snapTo(1.35f)
                        delay(120)
                        rig.jumpAnim.snapTo(0.65f)
                        delay(75)
                        rig.jumpAnim.snapTo(0f)
                        rig.scaleXAnim.snapTo(1.22f); rig.scaleYAnim.snapTo(0.78f)
                        delay(90)
                        rig.scaleXAnim.snapTo(1f); rig.scaleYAnim.snapTo(1f)
                    }
                }
            }
            2 -> {
                // Robot Antenna Radar Ping: stiff mechanical tilt ticks + square neon sonar wave
                onMoodChange(PipMood.CHEER)
                coroutineScope {
                    launch { rig.burstProgress.animateTo(1f, tween(660, easing = LinearEasing)) }
                    launch { rig.extraPoseAnim.animateTo(1f, tween(120)) }
                    launch {
                        for (deg in listOf(-12f, 0f, 12f, 0f, -6f, 0f)) {
                            rig.tiltAnim.snapTo(deg)
                            delay(95)
                        }
                    }
                }
            }
            else -> {
                // Quantized 90° Bit-Spin (snaps 90° -> 180° -> 270° -> 360° mid-air!)
                onMoodChange(PipMood.FEVER)
                coroutineScope {
                    launch { rig.burstProgress.animateTo(1f, tween(620, easing = LinearEasing)) }
                    launch {
                        rig.jumpAnim.snapTo(0.85f)
                        delay(85)
                        rig.tiltAnim.snapTo(90f)
                        rig.jumpAnim.snapTo(1.20f)
                        delay(95)
                        rig.tiltAnim.snapTo(180f)
                        delay(95)
                        rig.tiltAnim.snapTo(270f)
                        rig.jumpAnim.snapTo(0.85f)
                        delay(95)
                        rig.tiltAnim.snapTo(0f)
                        rig.jumpAnim.snapTo(0f)
                        rig.scaleXAnim.snapTo(1.16f); rig.scaleYAnim.snapTo(0.84f)
                        delay(80)
                        rig.scaleXAnim.snapTo(1f); rig.scaleYAnim.snapTo(1f)
                    }
                }
            }
        }

        // =========================================================================
        // 6. LUMI (Starlight Axolotl) — Fluid aquatic figure-8, bioluminescent bloom & barrel roll
        // =========================================================================
        "mascot_astro" -> when (trickIndex % 4) {
            0 -> {
                // Aquatic Figure-8 Swim Glide (fluid sweeping horizontal + vertical wave with joyful smile!)
                onMoodChange(PipMood.CHEER)
                coroutineScope {
                    launch { rig.burstProgress.animateTo(1f, tween(780, easing = LinearEasing)) }
                    launch { rig.extraPoseAnim.animateTo(1f, tween(180)) }
                    launch {
                        rig.shiftXAnim.animateTo(0.13f, tween(210, easing = FastOutSlowInEasing))
                        rig.shiftXAnim.animateTo(-0.13f, tween(280, easing = FastOutSlowInEasing))
                        rig.shiftXAnim.animateTo(0f, tween(220, easing = FastOutSlowInEasing))
                    }
                    launch {
                        rig.jumpAnim.animateTo(0.95f, tween(210, easing = FastOutSlowInEasing))
                        rig.jumpAnim.animateTo(0.45f, tween(140, easing = FastOutSlowInEasing))
                        rig.jumpAnim.animateTo(1.05f, tween(150, easing = FastOutSlowInEasing))
                        rig.jumpAnim.animateTo(0f, tween(220, easing = FastOutSlowInEasing))
                    }
                    launch {
                        rig.tiltAnim.animateTo(14f, tween(210, easing = FastOutSlowInEasing))
                        rig.tiltAnim.animateTo(-14f, tween(280, easing = FastOutSlowInEasing))
                        rig.tiltAnim.animateTo(0f, tween(220, easing = FastOutSlowInEasing))
                    }
                }
            }
            1 -> {
                // Bioluminescent Pulse Bloom (curls in then expands radiantly with flared gills & star-eyes)
                onMoodChange(PipMood.FEVER)
                coroutineScope {
                    launch { rig.burstProgress.animateTo(1f, tween(700, easing = LinearEasing)) }
                    launch {
                        rig.scaleXAnim.animateTo(0.84f, tween(150, easing = FastOutSlowInEasing))
                        rig.scaleXAnim.animateTo(1.18f, spring(dampingRatio = 0.42f, stiffness = Spring.StiffnessMedium))
                        delay(120)
                        rig.scaleXAnim.animateTo(1f, spring(dampingRatio = 0.60f))
                    }
                    launch {
                        rig.scaleYAnim.animateTo(0.84f, tween(150, easing = FastOutSlowInEasing))
                        rig.scaleYAnim.animateTo(1.18f, spring(dampingRatio = 0.42f, stiffness = Spring.StiffnessMedium))
                        delay(120)
                        rig.scaleYAnim.animateTo(1f, spring(dampingRatio = 0.60f))
                    }
                    launch {
                        delay(130)
                        rig.extraPoseAnim.animateTo(1f, tween(180))
                        rig.jumpAnim.animateTo(0.65f, tween(200, easing = FastOutSlowInEasing))
                        rig.jumpAnim.animateTo(0f, tween(240, easing = FastOutSlowInEasing))
                    }
                }
            }
            2 -> {
                // Starlight Aquatic Barrel-Roll
                onMoodChange(PipMood.CHEER)
                coroutineScope {
                    launch { rig.burstProgress.animateTo(1f, tween(680, easing = LinearEasing)) }
                    launch { rig.extraPoseAnim.animateTo(1f, tween(160)) }
                    launch {
                        rig.jumpAnim.animateTo(1.18f, tween(240, easing = FastOutSlowInEasing))
                        rig.jumpAnim.animateTo(0f, tween(340, easing = FastOutSlowInEasing))
                    }
                    launch {
                        rig.tiltAnim.animateTo(-360f, tween(520, easing = FastOutSlowInEasing))
                        rig.tiltAnim.snapTo(0f)
                    }
                }
            }
            else -> {
                // Gill-Flutter Buoyant Double Bob
                onMoodChange(PipMood.CHEER)
                coroutineScope {
                    launch { rig.burstProgress.animateTo(1f, tween(680, easing = LinearEasing)) }
                    launch { rig.extraPoseAnim.animateTo(1f, tween(120)) }
                    launch {
                        repeat(2) {
                            rig.jumpAnim.animateTo(0.85f, tween(155, easing = FastOutSlowInEasing))
                            rig.jumpAnim.animateTo(0.15f, tween(145, easing = FastOutSlowInEasing))
                        }
                        rig.jumpAnim.animateTo(0f, tween(140, easing = FastOutSlowInEasing))
                    }
                    launch {
                        for (deg in listOf(-10f, 10f, -8f, 8f, 0f)) {
                            rig.tiltAnim.animateTo(deg, tween(120, easing = FastOutSlowInEasing))
                        }
                    }
                }
            }
        }

        // =========================================================================
        // 7. FREYA (Frost Sovereign) — 8 Flagship Limited-Edition Tap Animations!
        // =========================================================================
        "mascot_frost_queen" -> when (trickIndex % 8) {
            0 -> {
                // 1. Glacial Spiral Twirl: graceful ascending 360° ice-skater pirouette with cape billow!
                onMoodChange(PipMood.CHEER)
                coroutineScope {
                    launch { rig.burstProgress.animateTo(1f, tween(820, easing = LinearEasing)) }
                    launch {
                        rig.extraPoseAnim.animateTo(1f, tween(170, easing = FastOutSlowInEasing))
                        delay(420)
                        rig.extraPoseAnim.animateTo(0f, tween(220, easing = FastOutSlowInEasing))
                    }
                    launch {
                        rig.jumpAnim.animateTo(1.25f, tween(260, easing = FastOutSlowInEasing))
                        delay(200)
                        rig.jumpAnim.animateTo(0f, spring(dampingRatio = 0.68f, stiffness = Spring.StiffnessMediumLow))
                    }
                    launch {
                        rig.tiltAnim.animateTo(360f, tween(560, easing = FastOutSlowInEasing))
                        rig.tiltAnim.snapTo(0f)
                    }
                }
            }
            1 -> {
                // 2. Aurora Levitation Flourish: serene float lift + blazing crystalline mandala bloom!
                onMoodChange(PipMood.FEVER)
                coroutineScope {
                    launch { rig.burstProgress.animateTo(1f, tween(880, easing = LinearEasing)) }
                    launch {
                        rig.scaleXAnim.animateTo(0.92f, tween(140, easing = FastOutSlowInEasing))
                        rig.scaleXAnim.animateTo(1.06f, tween(220, easing = FastOutSlowInEasing))
                        delay(180)
                        rig.scaleXAnim.animateTo(1f, spring(dampingRatio = 0.65f))
                    }
                    launch {
                        rig.scaleYAnim.animateTo(1.08f, tween(140, easing = FastOutSlowInEasing))
                        rig.scaleYAnim.animateTo(0.96f, tween(220, easing = FastOutSlowInEasing))
                        delay(180)
                        rig.scaleYAnim.animateTo(1f, spring(dampingRatio = 0.65f))
                    }
                    launch {
                        rig.extraPoseAnim.animateTo(1f, tween(160, easing = FastOutSlowInEasing))
                        rig.jumpAnim.animateTo(1.40f, tween(300, easing = FastOutSlowInEasing))
                        delay(240)
                        onMoodChange(PipMood.CHEER)
                        rig.extraPoseAnim.animateTo(0f, tween(240, easing = FastOutSlowInEasing))
                        rig.jumpAnim.animateTo(0f, spring(dampingRatio = 0.70f, stiffness = Spring.StiffnessLow))
                    }
                }
            }
            2 -> {
                // 3. Diamond Frost Waltz: silky sweeping figure-8 glacial glide with trailing crystals!
                onMoodChange(PipMood.CHEER)
                coroutineScope {
                    launch { rig.burstProgress.animateTo(1f, tween(860, easing = LinearEasing)) }
                    launch {
                        rig.extraPoseAnim.animateTo(0.95f, tween(160))
                        delay(460)
                        rig.extraPoseAnim.animateTo(0f, tween(200))
                    }
                    launch {
                        rig.shiftXAnim.animateTo(-0.14f, tween(220, easing = FastOutSlowInEasing))
                        rig.shiftXAnim.animateTo(0.14f, tween(290, easing = FastOutSlowInEasing))
                        rig.shiftXAnim.animateTo(0f, tween(240, easing = FastOutSlowInEasing))
                    }
                    launch {
                        rig.jumpAnim.animateTo(0.92f, tween(220, easing = FastOutSlowInEasing))
                        rig.jumpAnim.animateTo(0.45f, tween(140, easing = FastOutSlowInEasing))
                        rig.jumpAnim.animateTo(1.08f, tween(150, easing = FastOutSlowInEasing))
                        rig.jumpAnim.animateTo(0f, tween(240, easing = FastOutSlowInEasing))
                    }
                    launch {
                        rig.tiltAnim.animateTo(-14f, tween(220, easing = FastOutSlowInEasing))
                        rig.tiltAnim.animateTo(14f, tween(290, easing = FastOutSlowInEasing))
                        rig.tiltAnim.animateTo(0f, tween(240, easing = FastOutSlowInEasing))
                    }
                }
            }
            3 -> {
                // 4. Snowstorm Finale: graceful gather -> radiant snowflake shockwave!
                onMoodChange(PipMood.FEVER)
                coroutineScope {
                    launch { rig.scaleXAnim.animateTo(1.12f, tween(130, easing = FastOutSlowInEasing)) }
                    launch { rig.scaleYAnim.animateTo(0.88f, tween(130, easing = FastOutSlowInEasing)) }
                }
                coroutineScope {
                    launch { rig.burstProgress.animateTo(1f, tween(820, easing = LinearEasing)) }
                    launch {
                        rig.extraPoseAnim.animateTo(1f, tween(150))
                        delay(380)
                        rig.extraPoseAnim.animateTo(0f, tween(220))
                    }
                    launch {
                        rig.scaleXAnim.animateTo(0.92f, tween(140))
                        rig.scaleXAnim.animateTo(1f, spring(dampingRatio = 0.62f))
                    }
                    launch {
                        rig.scaleYAnim.animateTo(1.12f, tween(140))
                        rig.scaleYAnim.animateTo(1f, spring(dampingRatio = 0.62f))
                    }
                    launch {
                        rig.jumpAnim.animateTo(1.32f, spring(dampingRatio = 0.50f, stiffness = Spring.StiffnessMediumLow))
                        onMoodChange(PipMood.CHEER)
                        rig.jumpAnim.animateTo(0f, spring(dampingRatio = 0.68f, stiffness = Spring.StiffnessLow))
                    }
                }
            }
            4 -> {
                // 5. Twin Ice-Spire Summon: regal conjure dip -> soaring spire rise!
                onMoodChange(PipMood.FEVER)
                coroutineScope {
                    launch { rig.scaleYAnim.animateTo(0.86f, tween(120, easing = FastOutSlowInEasing)) }
                    launch { rig.scaleXAnim.animateTo(1.09f, tween(120, easing = FastOutSlowInEasing)) }
                }
                coroutineScope {
                    launch { rig.burstProgress.animateTo(1f, tween(860, easing = LinearEasing)) }
                    launch {
                        rig.extraPoseAnim.animateTo(1f, tween(110, easing = FastOutSlowInEasing))
                        delay(470)
                        rig.extraPoseAnim.animateTo(0f, tween(220, easing = FastOutSlowInEasing))
                    }
                    launch {
                        rig.scaleYAnim.animateTo(1.14f, tween(160, easing = FastOutSlowInEasing))
                        delay(200)
                        rig.scaleYAnim.animateTo(1f, spring(dampingRatio = 0.64f))
                    }
                    launch {
                        rig.scaleXAnim.animateTo(0.93f, tween(160, easing = FastOutSlowInEasing))
                        delay(200)
                        rig.scaleXAnim.animateTo(1f, spring(dampingRatio = 0.64f))
                    }
                    launch {
                        rig.jumpAnim.animateTo(1.18f, tween(220, easing = FastOutSlowInEasing))
                        delay(240)
                        onMoodChange(PipMood.CHEER)
                        rig.jumpAnim.animateTo(0f, spring(dampingRatio = 0.66f, stiffness = Spring.StiffnessMediumLow))
                    }
                    launch {
                        rig.tiltAnim.animateTo(-7f, tween(150))
                        rig.tiltAnim.animateTo(7f, tween(190))
                        rig.tiltAnim.animateTo(0f, tween(220))
                    }
                }
            }
            5 -> {
                // 6. Borealis Curtain Sweep: rhythmic overhead northern-lights weave left -> zenith -> right!
                onMoodChange(PipMood.CHEER)
                coroutineScope {
                    launch { rig.burstProgress.animateTo(1f, tween(920, easing = LinearEasing)) }
                    launch {
                        rig.extraPoseAnim.animateTo(1f, tween(150))
                        delay(520)
                        rig.extraPoseAnim.animateTo(0f, tween(220))
                    }
                    launch {
                        rig.shiftXAnim.animateTo(-0.11f, tween(210, easing = FastOutSlowInEasing))
                        rig.shiftXAnim.animateTo(0.11f, tween(280, easing = FastOutSlowInEasing))
                        rig.shiftXAnim.animateTo(-0.05f, tween(180, easing = FastOutSlowInEasing))
                        rig.shiftXAnim.animateTo(0f, tween(180, easing = FastOutSlowInEasing))
                    }
                    launch {
                        rig.tiltAnim.animateTo(16f, tween(210, easing = FastOutSlowInEasing))
                        rig.tiltAnim.animateTo(-16f, tween(280, easing = FastOutSlowInEasing))
                        rig.tiltAnim.animateTo(6f, tween(180, easing = FastOutSlowInEasing))
                        rig.tiltAnim.animateTo(0f, tween(180, easing = FastOutSlowInEasing))
                    }
                    launch {
                        rig.jumpAnim.animateTo(0.85f, tween(260, easing = FastOutSlowInEasing))
                        delay(260)
                        rig.jumpAnim.animateTo(0f, spring(dampingRatio = 0.72f, stiffness = Spring.StiffnessLow))
                    }
                }
            }
            6 -> {
                // 7. Royal Frost Curtsy & Star Shower: graceful royal dip followed by joyful starlit hop!
                onMoodChange(PipMood.CHEER)
                coroutineScope {
                    launch { rig.burstProgress.animateTo(1f, tween(900, easing = LinearEasing)) }
                    launch {
                        rig.scaleYAnim.animateTo(0.87f, tween(200, easing = FastOutSlowInEasing))
                        rig.scaleYAnim.animateTo(1.08f, tween(180, easing = FastOutSlowInEasing))
                        rig.scaleYAnim.animateTo(1f, spring(dampingRatio = 0.62f))
                    }
                    launch {
                        rig.scaleXAnim.animateTo(1.10f, tween(200, easing = FastOutSlowInEasing))
                        rig.scaleXAnim.animateTo(0.95f, tween(180, easing = FastOutSlowInEasing))
                        rig.scaleXAnim.animateTo(1f, spring(dampingRatio = 0.62f))
                    }
                    launch {
                        rig.tiltAnim.animateTo(-13f, tween(200, easing = FastOutSlowInEasing))
                        rig.tiltAnim.animateTo(12f, tween(220, easing = FastOutSlowInEasing))
                        rig.tiltAnim.animateTo(0f, spring(dampingRatio = 0.65f))
                    }
                    launch {
                        delay(190)
                        rig.extraPoseAnim.animateTo(0.95f, tween(150))
                        rig.jumpAnim.animateTo(1.12f, spring(dampingRatio = 0.52f, stiffness = Spring.StiffnessMediumLow))
                        delay(140)
                        rig.extraPoseAnim.animateTo(0f, tween(200))
                        rig.jumpAnim.animateTo(0f, spring(dampingRatio = 0.70f))
                    }
                }
            }
            else -> {
                // 8. Crystal Prism Supernova: double frost heartbeat -> radiant zenith lattice shatter!
                onMoodChange(PipMood.FEVER)
                coroutineScope {
                    launch {
                        rig.scaleXAnim.animateTo(1.08f, tween(95))
                        rig.scaleXAnim.animateTo(0.94f, tween(95))
                        rig.scaleXAnim.animateTo(1.11f, tween(105))
                    }
                    launch {
                        rig.scaleYAnim.animateTo(0.92f, tween(95))
                        rig.scaleYAnim.animateTo(1.06f, tween(95))
                        rig.scaleYAnim.animateTo(0.89f, tween(105))
                    }
                }
                coroutineScope {
                    launch { rig.burstProgress.animateTo(1f, tween(920, easing = LinearEasing)) }
                    launch {
                        rig.extraPoseAnim.animateTo(1f, tween(130))
                        delay(480)
                        rig.extraPoseAnim.animateTo(0f, tween(240))
                    }
                    launch {
                        rig.scaleXAnim.animateTo(0.92f, tween(140))
                        rig.scaleXAnim.animateTo(1.04f, tween(200))
                        rig.scaleXAnim.animateTo(1f, spring(dampingRatio = 0.65f))
                    }
                    launch {
                        rig.scaleYAnim.animateTo(1.13f, tween(140))
                        rig.scaleYAnim.animateTo(0.98f, tween(200))
                        rig.scaleYAnim.animateTo(1f, spring(dampingRatio = 0.65f))
                    }
                    launch {
                        rig.jumpAnim.animateTo(1.44f, tween(260, easing = FastOutSlowInEasing))
                        delay(260)
                        onMoodChange(PipMood.CHEER)
                        rig.jumpAnim.animateTo(0f, spring(dampingRatio = 0.68f, stiffness = Spring.StiffnessLow))
                    }
                    launch {
                        rig.tiltAnim.animateTo(-360f, tween(600, easing = FastOutSlowInEasing))
                        rig.tiltAnim.snapTo(0f)
                    }
                }
            }
        }

        // =========================================================================
        // 8. AURELIA (Sun-Lantern Princess) — 8 Rapunzel touch choreographies
        // =========================================================================
        "mascot_aurelia" -> when (trickIndex % 8) {
            0 -> {
                // 1. Sky-Lantern Release: gentle curtsy dip -> graceful lift opening palms toward the night sky
                onMoodChange(PipMood.VICTORY)
                coroutineScope {
                    launch { rig.jumpAnim.animateTo(-0.14f, tween(130, easing = FastOutSlowInEasing)) }
                    launch { rig.scaleYAnim.animateTo(0.93f, tween(130, easing = FastOutSlowInEasing)) }
                    launch { rig.scaleXAnim.animateTo(1.06f, tween(130, easing = FastOutSlowInEasing)) }
                    launch { rig.tiltAnim.animateTo(-7f, tween(130, easing = FastOutSlowInEasing)) }
                }
                coroutineScope {
                    launch { rig.burstProgress.animateTo(1f, tween(900, easing = LinearEasing)) }
                    launch {
                        rig.jumpAnim.animateTo(0.76f, tween(300, easing = FastOutSlowInEasing))
                        delay(120)
                        rig.jumpAnim.animateTo(0f, spring(dampingRatio = 0.66f, stiffness = Spring.StiffnessLow))
                    }
                    launch {
                        rig.scaleXAnim.animateTo(0.96f, tween(220, easing = FastOutSlowInEasing))
                        rig.scaleXAnim.animateTo(1f, spring(dampingRatio = 0.70f))
                    }
                    launch {
                        rig.scaleYAnim.animateTo(1.05f, tween(220, easing = FastOutSlowInEasing))
                        rig.scaleYAnim.animateTo(1f, spring(dampingRatio = 0.70f))
                    }
                    launch {
                        rig.tiltAnim.animateTo(9f, tween(280, easing = FastOutSlowInEasing))
                        rig.tiltAnim.animateTo(0f, tween(340, easing = FastOutSlowInEasing))
                    }
                    launch {
                        rig.extraPoseAnim.animateTo(1f, tween(300, easing = FastOutSlowInEasing))
                        rig.extraPoseAnim.animateTo(0f, tween(380, easing = FastOutSlowInEasing))
                    }
                }
            }
            1 -> {
                // 2. Sundrop Lagoon Splash & Hair Glow: dipped splash -> luminous golden Sundrop surge
                onMoodChange(PipMood.FEVER)
                coroutineScope {
                    launch { rig.burstProgress.animateTo(1f, tween(880, easing = LinearEasing)) }
                    launch {
                        rig.jumpAnim.animateTo(-0.22f, tween(160, easing = FastOutSlowInEasing))
                        rig.jumpAnim.animateTo(0.64f, tween(240, easing = FastOutSlowInEasing))
                        rig.jumpAnim.animateTo(0f, spring(dampingRatio = 0.70f, stiffness = Spring.StiffnessLow))
                    }
                    launch {
                        rig.scaleXAnim.animateTo(1.08f, tween(160, easing = FastOutSlowInEasing))
                        rig.scaleXAnim.animateTo(0.96f, tween(220, easing = FastOutSlowInEasing))
                        rig.scaleXAnim.animateTo(1f, tween(280, easing = FastOutSlowInEasing))
                    }
                    launch {
                        rig.scaleYAnim.animateTo(0.92f, tween(160, easing = FastOutSlowInEasing))
                        rig.scaleYAnim.animateTo(1.06f, tween(220, easing = FastOutSlowInEasing))
                        rig.scaleYAnim.animateTo(1f, tween(280, easing = FastOutSlowInEasing))
                    }
                    launch {
                        rig.extraPoseAnim.animateTo(1f, tween(240, easing = FastOutSlowInEasing))
                        rig.extraPoseAnim.animateTo(0f, tween(380, easing = FastOutSlowInEasing))
                    }
                }
            }
            2 -> {
                // 3. Mural Paintbrush Flourish: rhythmic figure-8 sway brushing magenta & gold arcs across the air
                onMoodChange(PipMood.CHEER)
                coroutineScope {
                    launch { rig.burstProgress.animateTo(1f, tween(900, easing = LinearEasing)) }
                    launch {
                        rig.shiftXAnim.animateTo(-0.12f, tween(210, easing = FastOutSlowInEasing))
                        rig.shiftXAnim.animateTo(0.12f, tween(270, easing = FastOutSlowInEasing))
                        rig.shiftXAnim.animateTo(0f, spring(dampingRatio = 0.70f, stiffness = Spring.StiffnessLow))
                    }
                    launch {
                        rig.tiltAnim.animateTo(-13f, tween(210, easing = FastOutSlowInEasing))
                        rig.tiltAnim.animateTo(13f, tween(270, easing = FastOutSlowInEasing))
                        rig.tiltAnim.animateTo(0f, tween(260, easing = FastOutSlowInEasing))
                    }
                    launch {
                        rig.jumpAnim.animateTo(0.45f, tween(250, easing = FastOutSlowInEasing))
                        rig.jumpAnim.animateTo(0f, spring(dampingRatio = 0.72f, stiffness = Spring.StiffnessLow))
                    }
                }
            }
            3 -> {
                // 4. Chameleon Double-Hop & Petal Toss: crisp cheerful double hop while Pascal flips & flicks tongue!
                onMoodChange(PipMood.CHEER)
                coroutineScope {
                    launch { rig.burstProgress.animateTo(1f, tween(860, easing = LinearEasing)) }
                    launch {
                        rig.jumpAnim.animateTo(0.42f, tween(160, easing = FastOutSlowInEasing))
                        rig.jumpAnim.animateTo(0.06f, tween(140, easing = FastOutSlowInEasing))
                        rig.jumpAnim.animateTo(0.56f, tween(180, easing = FastOutSlowInEasing))
                        rig.jumpAnim.animateTo(0f, spring(dampingRatio = 0.68f, stiffness = Spring.StiffnessLow))
                    }
                    launch {
                        rig.scaleYAnim.animateTo(0.90f, tween(110))
                        rig.scaleYAnim.animateTo(1.07f, tween(170))
                        rig.scaleYAnim.animateTo(1f, spring(dampingRatio = 0.70f))
                    }
                    launch {
                        rig.tiltAnim.animateTo(9f, tween(200, easing = FastOutSlowInEasing))
                        rig.tiltAnim.animateTo(-7f, tween(220, easing = FastOutSlowInEasing))
                        rig.tiltAnim.animateTo(0f, tween(240, easing = FastOutSlowInEasing))
                    }
                    launch {
                        rig.extraPoseAnim.animateTo(0.95f, tween(220, easing = FastOutSlowInEasing))
                        rig.extraPoseAnim.animateTo(0f, tween(340, easing = FastOutSlowInEasing))
                    }
                }
            }
            4 -> {
                // 5. Royal Sundrop Pirouette: smooth airborne 360° waltz spin flaring her gown skirt & golden mane!
                onMoodChange(PipMood.VICTORY)
                coroutineScope {
                    launch { rig.burstProgress.animateTo(1f, tween(920, easing = LinearEasing)) }
                    launch {
                        rig.jumpAnim.animateTo(0.68f, tween(250, easing = FastOutSlowInEasing))
                        delay(280L)
                        rig.jumpAnim.animateTo(0f, spring(dampingRatio = 0.70f, stiffness = Spring.StiffnessLow))
                    }
                    launch {
                        rig.tiltAnim.animateTo(360f, tween(640, easing = FastOutSlowInEasing))
                        rig.tiltAnim.snapTo(0f)
                    }
                    launch {
                        rig.extraPoseAnim.animateTo(1f, tween(260, easing = FastOutSlowInEasing))
                        rig.extraPoseAnim.animateTo(0f, tween(380, easing = FastOutSlowInEasing))
                    }
                }
            }
            5 -> {
                // 6. Wildflower Braid Lasso Swing: joyful double pendulum arc swinging her flower-woven braid
                onMoodChange(PipMood.CHEER)
                coroutineScope {
                    launch { rig.burstProgress.animateTo(1f, tween(860, easing = LinearEasing)) }
                    launch {
                        rig.shiftXAnim.animateTo(0.11f, tween(200, easing = FastOutSlowInEasing))
                        rig.shiftXAnim.animateTo(-0.11f, tween(260, easing = FastOutSlowInEasing))
                        rig.shiftXAnim.animateTo(0f, spring(dampingRatio = 0.72f, stiffness = Spring.StiffnessLow))
                    }
                    launch {
                        rig.tiltAnim.animateTo(12f, tween(200, easing = FastOutSlowInEasing))
                        rig.tiltAnim.animateTo(-12f, tween(260, easing = FastOutSlowInEasing))
                        rig.tiltAnim.animateTo(0f, tween(240, easing = FastOutSlowInEasing))
                    }
                    launch {
                        rig.extraPoseAnim.animateTo(-0.90f, tween(200, easing = FastOutSlowInEasing))
                        rig.extraPoseAnim.animateTo(0.95f, tween(260, easing = FastOutSlowInEasing))
                        rig.extraPoseAnim.animateTo(0f, tween(240, easing = FastOutSlowInEasing))
                    }
                }
            }
            6 -> {
                // 7. Sun-Crest Wish Rise: luminous upward poise lifting her lantern into a sacred Corona Sun Halo
                onMoodChange(PipMood.VICTORY)
                coroutineScope {
                    launch { rig.burstProgress.animateTo(1f, tween(880, easing = LinearEasing)) }
                    launch {
                        rig.shiftXAnim.animateTo(-0.07f, tween(180, easing = FastOutSlowInEasing))
                        rig.shiftXAnim.animateTo(0.08f, tween(240, easing = FastOutSlowInEasing))
                        rig.shiftXAnim.animateTo(0f, spring(dampingRatio = 0.68f, stiffness = Spring.StiffnessLow))
                    }
                    launch {
                        rig.jumpAnim.animateTo(0.80f, tween(280, easing = FastOutSlowInEasing))
                        rig.jumpAnim.animateTo(0f, spring(dampingRatio = 0.68f, stiffness = Spring.StiffnessLow))
                    }
                    launch {
                        rig.tiltAnim.animateTo(-8f, tween(180, easing = FastOutSlowInEasing))
                        rig.tiltAnim.animateTo(9f, tween(240, easing = FastOutSlowInEasing))
                        rig.tiltAnim.animateTo(0f, tween(260, easing = FastOutSlowInEasing))
                    }
                    launch {
                        rig.extraPoseAnim.animateTo(1f, tween(280, easing = FastOutSlowInEasing))
                        rig.extraPoseAnim.animateTo(0f, tween(340, easing = FastOutSlowInEasing))
                    }
                }
            }
            else -> {
                // 8. Grand Lantern Festival Finale: buoyant royal leap + 360° festival spin + sky lantern burst!
                onMoodChange(PipMood.FEVER)
                coroutineScope {
                    launch { rig.scaleXAnim.animateTo(1.08f, tween(110, easing = FastOutSlowInEasing)) }
                    launch { rig.scaleYAnim.animateTo(0.90f, tween(110, easing = FastOutSlowInEasing)) }
                }
                coroutineScope {
                    launch { rig.burstProgress.animateTo(1f, tween(960, easing = LinearEasing)) }
                    launch {
                        rig.jumpAnim.animateTo(0.92f, tween(280, easing = FastOutSlowInEasing))
                        delay(260L)
                        rig.jumpAnim.animateTo(0f, spring(dampingRatio = 0.64f, stiffness = Spring.StiffnessLow))
                    }
                    launch {
                        rig.scaleXAnim.animateTo(0.94f, tween(180, easing = FastOutSlowInEasing))
                        rig.scaleXAnim.animateTo(1.05f, tween(240, easing = FastOutSlowInEasing))
                        rig.scaleXAnim.animateTo(1f, spring(dampingRatio = 0.68f, stiffness = Spring.StiffnessLow))
                    }
                    launch {
                        rig.scaleYAnim.animateTo(1.08f, tween(180, easing = FastOutSlowInEasing))
                        rig.scaleYAnim.animateTo(0.96f, tween(240, easing = FastOutSlowInEasing))
                        rig.scaleYAnim.animateTo(1f, spring(dampingRatio = 0.68f, stiffness = Spring.StiffnessLow))
                    }
                    launch {
                        rig.tiltAnim.animateTo(-360f, tween(640, easing = FastOutSlowInEasing))
                        rig.tiltAnim.snapTo(0f)
                    }
                    launch {
                        rig.extraPoseAnim.animateTo(1f, tween(260, easing = FastOutSlowInEasing))
                        rig.extraPoseAnim.animateTo(0f, tween(360, easing = FastOutSlowInEasing))
                    }
                }
            }
        }

        // =========================================================================
        // 9. SOLENNE (Stained-Glass Cathedral Rose) — Poised Art Nouveau & stained-glass prism choreography
        // =========================================================================
        "mascot_solenne" -> when (trickIndex % 8) {
            0, 4 -> {
                // 1. Cathedral Rose Window Flare: majestic slow skyward arch lifting the stained-glass lantern
                onMoodChange(PipMood.VICTORY)
                coroutineScope {
                    launch { rig.burstProgress.animateTo(1f, tween(920, easing = LinearEasing)) }
                    launch {
                        rig.extraPoseAnim.animateTo(1f, tween(260, easing = FastOutSlowInEasing))
                        delay(280)
                        rig.extraPoseAnim.animateTo(0f, tween(340, easing = FastOutSlowInEasing))
                    }
                    launch {
                        rig.jumpAnim.animateTo(0.84f, tween(320, easing = FastOutSlowInEasing))
                        delay(200)
                        rig.jumpAnim.animateTo(0f, spring(dampingRatio = 0.76f, stiffness = Spring.StiffnessLow))
                    }
                    launch {
                        rig.scaleYAnim.animateTo(1.07f, tween(260, easing = FastOutSlowInEasing))
                        rig.scaleYAnim.animateTo(1f, tween(360, easing = FastOutSlowInEasing))
                    }
                }
            }
            1, 5 -> {
                // 2. Cloisonné Sunbeam Sweep: graceful stained-glass pendulum glide across diagonal cathedral rays
                onMoodChange(PipMood.CHEER)
                coroutineScope {
                    launch { rig.burstProgress.animateTo(1f, tween(880, easing = LinearEasing)) }
                    launch {
                        rig.shiftXAnim.animateTo(-0.08f, tween(240, easing = FastOutSlowInEasing))
                        rig.shiftXAnim.animateTo(0.08f, tween(280, easing = FastOutSlowInEasing))
                        rig.shiftXAnim.animateTo(0f, tween(260, easing = FastOutSlowInEasing))
                    }
                    launch {
                        rig.tiltAnim.animateTo(-9f, tween(240, easing = FastOutSlowInEasing))
                        rig.tiltAnim.animateTo(9f, tween(280, easing = FastOutSlowInEasing))
                        rig.tiltAnim.animateTo(0f, tween(260, easing = FastOutSlowInEasing))
                    }
                    launch {
                        rig.extraPoseAnim.animateTo(0.85f, tween(240, easing = FastOutSlowInEasing))
                        rig.extraPoseAnim.animateTo(0f, tween(420, easing = FastOutSlowInEasing))
                    }
                }
            }
            2, 6 -> {
                // 3. Art Nouveau Hair-Crescent Swirl: smooth 360° stained-glass mandala pirouette
                onMoodChange(PipMood.FEVER)
                coroutineScope {
                    launch { rig.burstProgress.animateTo(1f, tween(900, easing = LinearEasing)) }
                    launch {
                        rig.jumpAnim.animateTo(0.95f, tween(280, easing = FastOutSlowInEasing))
                        delay(200)
                        rig.jumpAnim.animateTo(0f, spring(dampingRatio = 0.72f, stiffness = Spring.StiffnessLow))
                    }
                    launch {
                        rig.tiltAnim.animateTo(360f, tween(620, easing = FastOutSlowInEasing))
                        rig.tiltAnim.snapTo(0f)
                    }
                    launch {
                        rig.extraPoseAnim.animateTo(1f, tween(220, easing = FastOutSlowInEasing))
                        rig.extraPoseAnim.animateTo(0f, tween(400, easing = FastOutSlowInEasing))
                    }
                }
            }
            else -> {
                // 4. Stained-Glass Solstice Benediction: reverent bow -> radiant cathedral rose bloom
                onMoodChange(PipMood.VICTORY)
                coroutineScope {
                    launch { rig.burstProgress.animateTo(1f, tween(940, easing = LinearEasing)) }
                    launch {
                        rig.scaleYAnim.animateTo(0.90f, tween(160, easing = FastOutSlowInEasing))
                        rig.scaleYAnim.animateTo(1.10f, tween(240, easing = FastOutSlowInEasing))
                        rig.scaleYAnim.animateTo(1f, spring(dampingRatio = 0.72f, stiffness = Spring.StiffnessLow))
                    }
                    launch {
                        rig.scaleXAnim.animateTo(1.08f, tween(160, easing = FastOutSlowInEasing))
                        rig.scaleXAnim.animateTo(0.94f, tween(240, easing = FastOutSlowInEasing))
                        rig.scaleXAnim.animateTo(1f, spring(dampingRatio = 0.72f, stiffness = Spring.StiffnessLow))
                    }
                    launch {
                        delay(140)
                        rig.extraPoseAnim.animateTo(1f, tween(220, easing = FastOutSlowInEasing))
                        rig.jumpAnim.animateTo(1.05f, tween(240, easing = FastOutSlowInEasing))
                        rig.extraPoseAnim.animateTo(0f, tween(340, easing = FastOutSlowInEasing))
                        rig.jumpAnim.animateTo(0f, spring(dampingRatio = 0.72f, stiffness = Spring.StiffnessLow))
                    }
                }
            }
        }

        // =========================================================================
        // 10. LYRA (Chibi Tower-Painter & Chameleon) — Bouncy anime chibi hops, paintbrush sweeps & chameleon leaps
        // =========================================================================
        "mascot_lyra" -> when (trickIndex % 8) {
            0, 4 -> {
                // 1. Chibi Double Braid-Bounce & Sun-Crest Brush Swipe: energetic squash -> double hop + wide brush sweep!
                onMoodChange(PipMood.VICTORY)
                coroutineScope {
                    launch { rig.burstProgress.animateTo(1f, tween(780, easing = LinearEasing)) }
                    launch {
                        rig.extraPoseAnim.animateTo(1f, tween(140, easing = FastOutSlowInEasing))
                        rig.extraPoseAnim.animateTo(-0.7f, tween(180, easing = FastOutSlowInEasing))
                        rig.extraPoseAnim.animateTo(0.9f, tween(180, easing = FastOutSlowInEasing))
                        rig.extraPoseAnim.animateTo(0f, tween(220, easing = FastOutSlowInEasing))
                    }
                    launch {
                        for (h in listOf(0.92f, 0.12f, 1.32f, 0f)) {
                            rig.jumpAnim.animateTo(h, tween(155, easing = FastOutSlowInEasing))
                        }
                    }
                    launch {
                        rig.scaleXAnim.animateTo(1.22f, tween(100))
                        rig.scaleXAnim.animateTo(0.84f, tween(120))
                        rig.scaleXAnim.animateTo(1.14f, tween(110))
                        rig.scaleXAnim.animateTo(1f, spring(dampingRatio = 0.46f, stiffness = Spring.StiffnessMedium))
                    }
                    launch {
                        rig.scaleYAnim.animateTo(0.78f, tween(100))
                        rig.scaleYAnim.animateTo(1.20f, tween(120))
                        rig.scaleYAnim.animateTo(0.86f, tween(110))
                        rig.scaleYAnim.animateTo(1f, spring(dampingRatio = 0.46f, stiffness = Spring.StiffnessMedium))
                    }
                }
            }
            1, 5 -> {
                // 2. Tower Mural Zig-Zag Paint Dash: zippy left-right painter dash splattering rainbow paint!
                onMoodChange(PipMood.FEVER)
                coroutineScope {
                    launch { rig.burstProgress.animateTo(1f, tween(760, easing = LinearEasing)) }
                    launch {
                        rig.shiftXAnim.animateTo(-0.15f, tween(150, easing = FastOutSlowInEasing))
                        rig.shiftXAnim.animateTo(0.15f, tween(190, easing = FastOutSlowInEasing))
                        rig.shiftXAnim.animateTo(-0.08f, tween(150, easing = FastOutSlowInEasing))
                        rig.shiftXAnim.animateTo(0f, spring(dampingRatio = 0.52f, stiffness = Spring.StiffnessMedium))
                    }
                    launch {
                        rig.tiltAnim.animateTo(-16f, tween(150))
                        rig.tiltAnim.animateTo(16f, tween(190))
                        rig.tiltAnim.animateTo(-9f, tween(150))
                        rig.tiltAnim.animateTo(0f, spring(dampingRatio = 0.55f))
                    }
                    launch {
                        rig.extraPoseAnim.animateTo(1f, tween(150))
                        delay(260)
                        rig.extraPoseAnim.animateTo(0f, tween(220))
                    }
                }
            }
            2, 6 -> {
                // 3. Chameleon High-Five Spin: bouncy 360° chibi cartwheel-spin with twin braids flaring!
                onMoodChange(PipMood.CHEER)
                coroutineScope {
                    launch { rig.burstProgress.animateTo(1f, tween(740, easing = LinearEasing)) }
                    launch {
                        rig.jumpAnim.animateTo(1.38f, tween(210, easing = FastOutSlowInEasing))
                        rig.jumpAnim.animateTo(0f, spring(dampingRatio = 0.48f, stiffness = Spring.StiffnessMediumLow))
                    }
                    launch {
                        rig.tiltAnim.animateTo(360f, tween(460, easing = FastOutSlowInEasing))
                        rig.tiltAnim.snapTo(0f)
                    }
                    launch {
                        rig.extraPoseAnim.animateTo(1f, tween(180))
                        rig.extraPoseAnim.animateTo(0f, tween(260))
                    }
                }
            }
            else -> {
                // 4. Masterpiece Ta-Da Pose: elastic chibi crouch -> sky-high star jump!
                onMoodChange(PipMood.VICTORY)
                coroutineScope {
                    launch { rig.scaleXAnim.animateTo(1.26f, tween(120)) }
                    launch { rig.scaleYAnim.animateTo(0.74f, tween(120)) }
                }
                coroutineScope {
                    launch { rig.burstProgress.animateTo(1f, tween(800, easing = LinearEasing)) }
                    launch {
                        rig.scaleXAnim.animateTo(0.84f, tween(130))
                        rig.scaleXAnim.animateTo(1f, spring(dampingRatio = 0.45f))
                    }
                    launch {
                        rig.scaleYAnim.animateTo(1.22f, tween(130))
                        rig.scaleYAnim.animateTo(1f, spring(dampingRatio = 0.45f))
                    }
                    launch {
                        rig.jumpAnim.animateTo(1.42f, spring(dampingRatio = 0.44f, stiffness = Spring.StiffnessMedium))
                        rig.jumpAnim.animateTo(0f, spring(dampingRatio = 0.56f, stiffness = Spring.StiffnessLow))
                    }
                    launch {
                        rig.extraPoseAnim.animateTo(1f, tween(180))
                        delay(220)
                        rig.extraPoseAnim.animateTo(0f, tween(240))
                    }
                }
            }
        }

        // =========================================================================
        // 11. SERAPHINA (Sundrop Gondola Enchantress) — Zero-gravity hair levitation & gondola wave motion
        // =========================================================================
        "mascot_seraphina" -> when (trickIndex % 8) {
            0, 4 -> {
                // 1. Sundrop Incantation Levitation: zero-gravity hair corona rises while gondola floats on a golden wave
                onMoodChange(PipMood.FEVER)
                coroutineScope {
                    launch { rig.burstProgress.animateTo(1f, tween(940, easing = LinearEasing)) }
                    launch {
                        rig.extraPoseAnim.animateTo(1f, tween(280, easing = FastOutSlowInEasing))
                        delay(280)
                        rig.extraPoseAnim.animateTo(0f, tween(340, easing = FastOutSlowInEasing))
                    }
                    launch {
                        rig.jumpAnim.animateTo(0.92f, tween(340, easing = FastOutSlowInEasing))
                        delay(180)
                        rig.jumpAnim.animateTo(0f, spring(dampingRatio = 0.74f, stiffness = Spring.StiffnessLow))
                    }
                    launch {
                        rig.scaleXAnim.animateTo(1.06f, tween(280, easing = FastOutSlowInEasing))
                        rig.scaleXAnim.animateTo(1f, tween(360, easing = FastOutSlowInEasing))
                    }
                }
            }
            1, 5 -> {
                // 2. Royal Gondola Lagoon Wave: gentle rolling boat rock left-right across starlit water ripples
                onMoodChange(PipMood.VICTORY)
                coroutineScope {
                    launch { rig.burstProgress.animateTo(1f, tween(900, easing = LinearEasing)) }
                    launch {
                        rig.shiftXAnim.animateTo(0.11f, tween(250, easing = FastOutSlowInEasing))
                        rig.shiftXAnim.animateTo(-0.11f, tween(290, easing = FastOutSlowInEasing))
                        rig.shiftXAnim.animateTo(0f, tween(260, easing = FastOutSlowInEasing))
                    }
                    launch {
                        rig.tiltAnim.animateTo(10f, tween(250, easing = FastOutSlowInEasing))
                        rig.tiltAnim.animateTo(-10f, tween(290, easing = FastOutSlowInEasing))
                        rig.tiltAnim.animateTo(0f, tween(260, easing = FastOutSlowInEasing))
                    }
                    launch {
                        rig.jumpAnim.animateTo(0.48f, tween(240, easing = FastOutSlowInEasing))
                        rig.jumpAnim.animateTo(-0.14f, tween(240, easing = FastOutSlowInEasing))
                        rig.jumpAnim.animateTo(0f, tween(260, easing = FastOutSlowInEasing))
                    }
                    launch {
                        rig.extraPoseAnim.animateTo(0.9f, tween(250, easing = FastOutSlowInEasing))
                        rig.extraPoseAnim.animateTo(0f, tween(420, easing = FastOutSlowInEasing))
                    }
                }
            }
            2, 6 -> {
                // 3. Miracle Flower Healing Pulse: double golden heartbeat pulse expanding bioluminescent hair streams
                onMoodChange(PipMood.FEVER)
                coroutineScope {
                    launch { rig.burstProgress.animateTo(1f, tween(920, easing = LinearEasing)) }
                    launch {
                        rig.scaleXAnim.animateTo(0.92f, tween(130))
                        rig.scaleXAnim.animateTo(1.10f, tween(200, easing = FastOutSlowInEasing))
                        rig.scaleXAnim.animateTo(0.96f, tween(140))
                        rig.scaleXAnim.animateTo(1.08f, tween(180))
                        rig.scaleXAnim.animateTo(1f, tween(220))
                    }
                    launch {
                        rig.scaleYAnim.animateTo(0.92f, tween(130))
                        rig.scaleYAnim.animateTo(1.10f, tween(200, easing = FastOutSlowInEasing))
                        rig.scaleYAnim.animateTo(0.96f, tween(140))
                        rig.scaleYAnim.animateTo(1.08f, tween(180))
                        rig.scaleYAnim.animateTo(1f, tween(220))
                    }
                    launch {
                        rig.extraPoseAnim.animateTo(1f, tween(220))
                        delay(340)
                        rig.extraPoseAnim.animateTo(0f, tween(280))
                    }
                }
            }
            else -> {
                // 4. Starlit Lagoon Ascension: serene gondola glide & floating lantern reflection bloom
                onMoodChange(PipMood.VICTORY)
                coroutineScope {
                    launch { rig.burstProgress.animateTo(1f, tween(940, easing = LinearEasing)) }
                    launch {
                        rig.jumpAnim.animateTo(0.86f, tween(300, easing = FastOutSlowInEasing))
                        delay(200)
                        rig.jumpAnim.animateTo(0f, spring(dampingRatio = 0.72f, stiffness = Spring.StiffnessLow))
                    }
                    launch {
                        rig.tiltAnim.animateTo(-7f, tween(240, easing = FastOutSlowInEasing))
                        rig.tiltAnim.animateTo(7f, tween(260, easing = FastOutSlowInEasing))
                        rig.tiltAnim.animateTo(0f, tween(260, easing = FastOutSlowInEasing))
                    }
                    launch {
                        rig.extraPoseAnim.animateTo(1f, tween(260, easing = FastOutSlowInEasing))
                        delay(220)
                        rig.extraPoseAnim.animateTo(0f, tween(340, easing = FastOutSlowInEasing))
                    }
                }
            }
        }

        // =========================================================================
        // 12. CINDERELLA (Midnight Princess) — 8 Signature Ballroom Dances & Magic Reveals!
        // =========================================================================
        "mascot_cinderella" -> when (trickIndex % 8) {
            0 -> {
                // 1. Royal Waltz 360° Pirouette: poised plié curtsy prep -> buoyant soaring 360° gown spin -> soft landing
                onMoodChange(PipMood.VICTORY)
                coroutineScope {
                    launch { rig.burstProgress.animateTo(1f, tween(880, easing = LinearEasing)) }
                    launch {
                        rig.extraPoseAnim.animateTo(1f, tween(170, easing = FastOutSlowInEasing))
                        delay(340)
                        rig.extraPoseAnim.animateTo(0f, tween(280, easing = FastOutSlowInEasing))
                    }
                    launch {
                        rig.scaleXAnim.animateTo(1.12f, tween(95, easing = FastOutSlowInEasing))
                        rig.scaleXAnim.animateTo(0.92f, tween(140, easing = FastOutSlowInEasing))
                        delay(260)
                        rig.scaleXAnim.animateTo(1.08f, tween(100))
                        rig.scaleXAnim.animateTo(1f, spring(dampingRatio = 0.62f))
                    }
                    launch {
                        rig.scaleYAnim.animateTo(0.88f, tween(95, easing = FastOutSlowInEasing))
                        rig.scaleYAnim.animateTo(1.10f, tween(140, easing = FastOutSlowInEasing))
                        delay(260)
                        rig.scaleYAnim.animateTo(0.92f, tween(100))
                        rig.scaleYAnim.animateTo(1f, spring(dampingRatio = 0.62f))
                    }
                    launch {
                        rig.jumpAnim.animateTo(-0.10f, tween(95, easing = FastOutSlowInEasing))
                        rig.jumpAnim.animateTo(1.05f, tween(250, easing = FastOutSlowInEasing))
                        delay(160)
                        rig.jumpAnim.animateTo(0f, spring(dampingRatio = 0.66f, stiffness = Spring.StiffnessLow))
                    }
                    launch {
                        delay(95)
                        rig.tiltAnim.animateTo(360f, tween(560, easing = FastOutSlowInEasing))
                        rig.tiltAnim.snapTo(0f)
                    }
                }
            }
            1 -> {
                // 2. Deep Ballroom Curtsy: sweeping skirt-wide curtsy dip (-0.18f) -> graceful gleaming rise
                onMoodChange(PipMood.CHEER)
                coroutineScope {
                    launch { rig.burstProgress.animateTo(1f, tween(820, easing = LinearEasing)) }
                    launch {
                        rig.scaleXAnim.animateTo(1.18f, tween(180, easing = FastOutSlowInEasing))
                        delay(230)
                        rig.scaleXAnim.animateTo(1f, spring(dampingRatio = 0.60f))
                    }
                    launch {
                        rig.scaleYAnim.animateTo(0.83f, tween(180, easing = FastOutSlowInEasing))
                        delay(230)
                        rig.scaleYAnim.animateTo(1f, spring(dampingRatio = 0.60f))
                    }
                    launch {
                        rig.jumpAnim.animateTo(-0.18f, tween(180, easing = FastOutSlowInEasing))
                        delay(210)
                        rig.jumpAnim.animateTo(0.20f, tween(170, easing = FastOutSlowInEasing))
                        rig.jumpAnim.animateTo(0f, spring(dampingRatio = 0.64f))
                    }
                    launch {
                        rig.tiltAnim.animateTo(-11f, tween(180, easing = FastOutSlowInEasing))
                        delay(200)
                        rig.tiltAnim.animateTo(4f, tween(150))
                        rig.tiltAnim.animateTo(0f, spring(dampingRatio = 0.65f))
                    }
                    launch {
                        rig.extraPoseAnim.animateTo(1f, tween(160))
                        delay(300)
                        rig.extraPoseAnim.animateTo(0f, tween(260))
                    }
                }
            }
            2 -> {
                // 3. Bibbidi-Bobbidi Starlight Leap: plié crouch prep -> high balletic leap (1.42f) -> gentle sway
                onMoodChange(PipMood.FEVER)
                coroutineScope {
                    launch { rig.burstProgress.animateTo(1f, tween(900, easing = LinearEasing)) }
                    launch {
                        rig.extraPoseAnim.animateTo(1f, tween(160, easing = FastOutSlowInEasing))
                        delay(340)
                        rig.extraPoseAnim.animateTo(0f, tween(260, easing = FastOutSlowInEasing))
                    }
                    launch {
                        rig.jumpAnim.animateTo(-0.14f, tween(105, easing = FastOutSlowInEasing))
                        rig.jumpAnim.animateTo(1.42f, spring(dampingRatio = 0.48f, stiffness = Spring.StiffnessMedium))
                        delay(90)
                        rig.jumpAnim.animateTo(0f, spring(dampingRatio = 0.62f, stiffness = Spring.StiffnessLow))
                    }
                    launch {
                        rig.scaleXAnim.animateTo(1.14f, tween(105))
                        rig.scaleXAnim.animateTo(0.89f, tween(130))
                        delay(220)
                        rig.scaleXAnim.animateTo(1.12f, tween(110))
                        rig.scaleXAnim.animateTo(1f, spring(dampingRatio = 0.56f))
                    }
                    launch {
                        rig.scaleYAnim.animateTo(0.86f, tween(105))
                        rig.scaleYAnim.animateTo(1.15f, tween(130))
                        delay(220)
                        rig.scaleYAnim.animateTo(0.89f, tween(110))
                        rig.scaleYAnim.animateTo(1f, spring(dampingRatio = 0.56f))
                    }
                    launch {
                        delay(110)
                        rig.tiltAnim.animateTo(-7f, tween(140))
                        rig.tiltAnim.animateTo(7f, tween(170))
                        rig.tiltAnim.animateTo(0f, spring(dampingRatio = 0.65f))
                    }
                }
            }
            3 -> {
                // 4. 11:59 Midnight XII Suspension: serene zero-gravity levitation + clock pendulum poise
                onMoodChange(PipMood.VICTORY)
                coroutineScope {
                    launch { rig.burstProgress.animateTo(1f, tween(960, easing = LinearEasing)) }
                    launch {
                        rig.jumpAnim.animateTo(1.16f, tween(310, easing = FastOutSlowInEasing))
                        delay(300)
                        rig.jumpAnim.animateTo(0f, spring(dampingRatio = 0.72f, stiffness = Spring.StiffnessLow))
                    }
                    launch {
                        rig.extraPoseAnim.animateTo(1f, tween(240))
                        delay(380)
                        rig.extraPoseAnim.animateTo(0f, tween(280))
                    }
                    launch {
                        rig.tiltAnim.animateTo(-8f, tween(220, easing = FastOutSlowInEasing))
                        rig.tiltAnim.animateTo(8f, tween(260, easing = FastOutSlowInEasing))
                        rig.tiltAnim.animateTo(0f, tween(220, easing = FastOutSlowInEasing))
                    }
                    launch {
                        rig.scaleXAnim.animateTo(1.06f, tween(280))
                        delay(280)
                        rig.scaleXAnim.animateTo(1f, spring(dampingRatio = 0.65f))
                    }
                }
            }
            4 -> {
                // 5. Pumpkin Carriage 3/4 Waltz: flowing 3-beat ballroom sweep (-0.15f -> +0.15f -> 0f) with bouncy gown billow
                onMoodChange(PipMood.CHEER)
                coroutineScope {
                    launch { rig.burstProgress.animateTo(1f, tween(920, easing = LinearEasing)) }
                    launch {
                        rig.shiftXAnim.animateTo(-0.15f, tween(185, easing = FastOutSlowInEasing))
                        rig.shiftXAnim.animateTo(0.15f, tween(250, easing = FastOutSlowInEasing))
                        rig.shiftXAnim.animateTo(0f, spring(dampingRatio = 0.58f, stiffness = Spring.StiffnessMediumLow))
                    }
                    launch {
                        rig.tiltAnim.animateTo(-12f, tween(185, easing = FastOutSlowInEasing))
                        rig.tiltAnim.animateTo(12f, tween(250, easing = FastOutSlowInEasing))
                        rig.tiltAnim.animateTo(0f, spring(dampingRatio = 0.62f))
                    }
                    launch {
                        rig.jumpAnim.animateTo(0.68f, tween(165, easing = FastOutSlowInEasing))
                        rig.jumpAnim.animateTo(0.20f, tween(145, easing = FastOutSlowInEasing))
                        rig.jumpAnim.animateTo(0.76f, tween(165, easing = FastOutSlowInEasing))
                        rig.jumpAnim.animateTo(0f, spring(dampingRatio = 0.62f))
                    }
                    launch {
                        rig.scaleXAnim.animateTo(1.10f, tween(180))
                        rig.scaleXAnim.animateTo(1.04f, tween(200))
                        rig.scaleXAnim.animateTo(1f, spring(dampingRatio = 0.60f))
                    }
                    launch {
                        rig.extraPoseAnim.animateTo(1f, tween(160))
                        delay(380)
                        rig.extraPoseAnim.animateTo(0f, tween(240))
                    }
                }
            }
            5 -> {
                // 6. Fairy Wand Ribbon Twirl: dainty anticipation -> counter-clockwise (-360°) wand spin + curtsy finish
                onMoodChange(PipMood.FEVER)
                coroutineScope {
                    launch { rig.burstProgress.animateTo(1f, tween(860, easing = LinearEasing)) }
                    launch {
                        rig.extraPoseAnim.animateTo(1f, tween(150))
                        delay(340)
                        rig.extraPoseAnim.animateTo(0f, tween(240))
                    }
                    launch {
                        rig.jumpAnim.animateTo(-0.08f, tween(80))
                        rig.jumpAnim.animateTo(0.92f, tween(220, easing = FastOutSlowInEasing))
                        delay(170)
                        rig.jumpAnim.animateTo(0f, spring(dampingRatio = 0.62f))
                    }
                    launch {
                        delay(80)
                        rig.tiltAnim.animateTo(-360f, tween(550, easing = FastOutSlowInEasing))
                        rig.tiltAnim.snapTo(0f)
                    }
                }
            }
            6 -> {
                // 7. Crystal Slipper Double Heel-Click: crisp two-beat ballet hop clicking crystal heels mid-air!
                onMoodChange(PipMood.CHEER)
                coroutineScope {
                    launch { rig.burstProgress.animateTo(1f, tween(840, easing = LinearEasing)) }
                    launch {
                        rig.jumpAnim.animateTo(-0.10f, tween(80))
                        rig.jumpAnim.animateTo(0.88f, tween(155, easing = FastOutSlowInEasing))
                        rig.jumpAnim.animateTo(0.18f, tween(135, easing = FastOutSlowInEasing))
                        rig.jumpAnim.animateTo(1.28f, tween(165, easing = FastOutSlowInEasing))
                        rig.jumpAnim.animateTo(0f, spring(dampingRatio = 0.60f))
                    }
                    launch {
                        rig.tiltAnim.animateTo(-10f, tween(150))
                        rig.tiltAnim.animateTo(10f, tween(170))
                        rig.tiltAnim.animateTo(0f, spring(dampingRatio = 0.62f))
                    }
                    launch {
                        rig.scaleXAnim.animateTo(1.10f, tween(80))
                        rig.scaleXAnim.animateTo(0.93f, tween(150))
                        rig.scaleXAnim.animateTo(1.10f, tween(130))
                        rig.scaleXAnim.animateTo(1f, spring(dampingRatio = 0.58f))
                    }
                    launch {
                        rig.extraPoseAnim.animateTo(1f, tween(140))
                        delay(380)
                        rig.extraPoseAnim.animateTo(0f, tween(220))
                    }
                }
            }
            else -> {
                // 8. Stroke-of-Midnight Grand Finale: double anticipation -> sky-high 360° spin + full gown bloom
                onMoodChange(PipMood.VICTORY)
                coroutineScope {
                    launch { rig.burstProgress.animateTo(1f, tween(1020, easing = LinearEasing)) }
                    launch {
                        rig.scaleXAnim.animateTo(1.18f, tween(110, easing = FastOutSlowInEasing))
                        rig.scaleXAnim.animateTo(0.88f, tween(140, easing = FastOutSlowInEasing))
                        delay(260)
                        rig.scaleXAnim.animateTo(1.10f, tween(110))
                        rig.scaleXAnim.animateTo(1f, spring(dampingRatio = 0.56f))
                    }
                    launch {
                        rig.scaleYAnim.animateTo(0.82f, tween(110, easing = FastOutSlowInEasing))
                        rig.scaleYAnim.animateTo(1.16f, tween(140, easing = FastOutSlowInEasing))
                        delay(260)
                        rig.scaleYAnim.animateTo(0.90f, tween(110))
                        rig.scaleYAnim.animateTo(1f, spring(dampingRatio = 0.56f))
                    }
                    launch {
                        rig.jumpAnim.animateTo(-0.14f, tween(110, easing = FastOutSlowInEasing))
                        rig.jumpAnim.animateTo(1.46f, spring(dampingRatio = 0.46f, stiffness = Spring.StiffnessMediumLow))
                        delay(200)
                        rig.jumpAnim.animateTo(0f, spring(dampingRatio = 0.64f, stiffness = Spring.StiffnessLow))
                    }
                    launch {
                        delay(110)
                        rig.tiltAnim.animateTo(360f, tween(580, easing = FastOutSlowInEasing))
                        rig.tiltAnim.snapTo(0f)
                    }
                    launch {
                        rig.extraPoseAnim.animateTo(1f, tween(180))
                        delay(420)
                        rig.extraPoseAnim.animateTo(0f, tween(280))
                    }
                }
            }
        }

        else -> {
            // Safe fallback
            onMoodChange(PipMood.CHEER)
            coroutineScope {
                launch { rig.burstProgress.animateTo(1f, tween(520, easing = LinearEasing)) }
                launch {
                    rig.jumpAnim.animateTo(1.1f, spring(dampingRatio = 0.45f))
                    rig.jumpAnim.animateTo(0f, spring(dampingRatio = 0.6f))
                }
            }
        }
    }

    // Smoothly settle pose and beam with warm happy expression so every tap feels joyful!
    onMoodChange(PipMood.CHEER)
    rig.settleToNeutral()
    // Contented happy exhale squish + beaming smile afterglow (~850ms)
    coroutineScope {
        launch {
            rig.scaleXAnim.animateTo(1.05f, tween(140, easing = FastOutSlowInEasing))
            rig.scaleXAnim.animateTo(1f, spring(dampingRatio = 0.65f, stiffness = Spring.StiffnessMediumLow))
        }
        launch {
            rig.scaleYAnim.animateTo(0.95f, tween(140, easing = FastOutSlowInEasing))
            rig.scaleYAnim.animateTo(1f, spring(dampingRatio = 0.65f, stiffness = Spring.StiffnessMediumLow))
        }
    }
    delay(720L)
    // ALWAYS restore normal open eyes cleanly!
    onMoodChange(null)
}

private val choreographyScratchPath = Path()

/**
 * Art-style-aware, mascot-specific particle bursts accompanying each signature trick.
 */
internal fun DrawScope.drawMascotTrickBurst(
    mascotId: String,
    trickIndex: Int,
    bp: Float,
    w: Float,
    h: Float
) {
    if (bp >= 0.99f) return
    val cx = w * 0.5f
    val alpha = (1f - bp).coerceIn(0f, 1f)

    when (mascotId) {
        "mascot_pip" -> {
            // Electric lightning sparks + crisp yellow/emerald kinetic ring
            drawCircle(
                color = Color(0xFFFBBF24).copy(alpha = alpha * 0.65f),
                radius = w * (0.20f + bp * 0.30f),
                center = Offset(cx, h * 0.52f),
                style = Stroke(width = (w * 0.026f * alpha).coerceAtLeast(1f))
            )
            val cols = listOf(Color(0xFFFBBF24), Color(0xFF2ED48F), Color(0xFF38BDF8))
            for (i in 0 until 6) {
                val angle = (i / 6.0) * 2.0 * PI + bp * 0.55 + trickIndex * 0.4
                val dist = w * (0.20f + bp * 0.29f)
                val sx = cx + (cos(angle) * dist).toFloat()
                val sy = h * 0.48f + (sin(angle) * dist * 0.85f).toFloat()
                drawStarSpark(Offset(sx, sy), w * 0.050f * alpha, cols[i % cols.size].copy(alpha = alpha))
            }
        }

        "mascot_mochi" -> {
            // Floating pastel hearts & sakura cloud puffs
            val heartCol = Color(0xFFF472B6).copy(alpha = alpha)
            val puffCol = Color(0xFFFCE7F3).copy(alpha = alpha * 0.9f)
            if (trickIndex % 2 == 1) {
                listOf(-0.24f to 0.02f, 0.0f to -0.10f, 0.24f to 0.04f).forEach { (dxF, dyF) ->
                    val hx = cx + w * dxF * (0.65f + bp * 0.55f)
                    val hy = h * (0.36f + dyF - bp * 0.25f)
                    val hr = w * 0.044f * (0.75f + bp * 0.30f)
                    drawCircle(heartCol, hr, Offset(hx - hr * 0.52f, hy))
                    drawCircle(heartCol, hr, Offset(hx + hr * 0.52f, hy))
                    val hp = choreographyScratchPath.apply {
                        reset()
                        moveTo(hx - hr * 1.40f, hy + hr * 0.28f)
                        lineTo(hx, hy + hr * 1.75f)
                        lineTo(hx + hr * 1.40f, hy + hr * 0.28f)
                        close()
                    }
                    drawPath(hp, heartCol)
                }
            } else {
                for (i in 0 until 7) {
                    val angle = (i / 7.0) * 2.0 * PI + bp * 0.45
                    val dist = w * (0.19f + bp * 0.28f)
                    val sx = cx + (cos(angle) * dist).toFloat()
                    val sy = h * 0.46f + (sin(angle) * dist * 0.80f).toFloat()
                    drawCircle(if (i % 2 == 0) heartCol else puffCol, w * 0.042f * alpha, Offset(sx, sy))
                }
            }
        }

        "mascot_kibo" -> {
            // Golden scholar insight ring + precision stars
            drawCircle(
                color = Color(0xFFF59E0B).copy(alpha = alpha * 0.72f),
                radius = w * (0.22f + bp * 0.26f),
                center = Offset(cx, h * 0.48f),
                style = Stroke(width = (w * 0.020f * alpha).coerceAtLeast(1f))
            )
            val cols = listOf(Color(0xFFFBBF24), Color(0xFF38BDF8), Color(0xFFFDE047))
            for (i in 0 until 6) {
                val angle = (i / 6.0) * 2.0 * PI - bp * 0.5
                val dist = w * (0.21f + bp * 0.26f)
                val sx = cx + (cos(angle) * dist).toFloat()
                val sy = h * 0.44f + (sin(angle) * dist * 0.85f).toFloat()
                drawStarSpark(Offset(sx, sy), w * 0.054f * alpha, cols[i % cols.size].copy(alpha = alpha))
            }
        }

        "mascot_pebble" -> {
            // Aero Arc-Suit Hero: Cyan/gold supersonic repulsor shockwaves + HUD reticle ticks & plasma sparks!
            val outerR = w * (0.22f + bp * 0.28f)
            val center = Offset(cx, h * 0.50f)
            drawCircle(
                color = Color(0xFF38BDF8).copy(alpha = alpha * 0.80f),
                radius = outerR,
                center = center,
                style = Stroke(width = (w * 0.025f * alpha).coerceAtLeast(1.1f))
            )
            drawCircle(
                color = Color(0xFFFBBF24).copy(alpha = alpha * 0.65f),
                radius = w * (0.15f + bp * 0.23f),
                center = center,
                style = Stroke(width = (w * 0.015f * alpha).coerceAtLeast(1f))
            )
            // 4 crisp HUD targeting notches on the sonic ring
            for (k in 0 until 4) {
                val a = k * (PI / 2.0) + bp * 0.8
                val p1 = Offset(cx + (cos(a) * (outerR - w * 0.035f)).toFloat(), center.y + (sin(a) * (outerR - w * 0.035f)).toFloat())
                val p2 = Offset(cx + (cos(a) * (outerR + w * 0.035f)).toFloat(), center.y + (sin(a) * (outerR + w * 0.035f)).toFloat())
                drawLine(
                    color = Color(0xFFE0F2FE).copy(alpha = alpha * 0.9f),
                    start = p1,
                    end = p2,
                    strokeWidth = (w * 0.016f * alpha).coerceAtLeast(1f),
                    cap = StrokeCap.Round
                )
            }
            val aeroCols = listOf(Color(0xFF38BDF8), Color(0xFFFBBF24), Color(0xFFDC2626), Color(0xFFE0F2FE))
            for (i in 0 until 8) {
                val angle = (i / 8.0) * 2.0 * PI + bp * 1.05 + trickIndex * 0.35
                val dist = w * (0.20f + bp * 0.30f)
                val sx = cx + (cos(angle) * dist).toFloat()
                val sy = h * 0.48f + (sin(angle) * dist * 0.84f).toFloat()
                if (i % 2 == 0) {
                    drawStarSpark(Offset(sx, sy), w * 0.052f * alpha, aeroCols[i % aeroCols.size].copy(alpha = alpha))
                } else {
                    val r = w * 0.028f * alpha
                    drawCircle(aeroCols[i % aeroCols.size].copy(alpha = alpha), r, Offset(sx, sy))
                    drawCircle(Color.White.copy(alpha = alpha * 0.85f), r * 0.42f, Offset(sx, sy))
                }
            }
        }

        "mascot_bloop" -> {
            // Quantized 8-bit square pixels + retro square sonar pulse on radar ping
            val px = (w / 18f).coerceAtLeast(1.5f)
            if (trickIndex % 4 == 2) {
                val half = w * (0.14f + bp * 0.32f)
                drawRect(
                    color = Color(0xFFA3E635).copy(alpha = alpha * 0.85f),
                    topLeft = Offset(cx - half, h * 0.44f - half),
                    size = Size(half * 2f, half * 2f),
                    style = Stroke(width = (px * 0.55f).coerceAtLeast(1.2f))
                )
            }
            val pixelColors = listOf(Color(0xFF06B6D4), Color(0xFFA3E635), Color(0xFFFDE047), Color(0xFFEC4899))
            for (i in 0 until 8) {
                val angle = (i / 8.0) * 2.0 * PI + trickIndex * 0.3
                val dist = w * (0.22f + bp * 0.27f)
                val sx = cx + (cos(angle) * dist).toFloat()
                val sy = h * 0.48f + (sin(angle) * dist * 0.85f).toFloat()
                drawRect(
                    color = pixelColors[i % pixelColors.size].copy(alpha = alpha),
                    topLeft = Offset(sx - px * 0.55f, sy - px * 0.55f),
                    size = Size(px * 1.15f, px * 1.15f)
                )
            }
        }

        "mascot_astro" -> {
            // Bioluminescent neon ripple ring + alternating cyan bubbles & starlight sparks
            drawCircle(
                color = Color(0xFF22D3EE).copy(alpha = alpha * 0.72f),
                radius = w * (0.22f + bp * 0.28f),
                center = Offset(cx, h * 0.50f),
                style = Stroke(width = (w * 0.022f * alpha).coerceAtLeast(1f))
            )
            val glowCols = listOf(Color(0xFF22D3EE), Color(0xFFFF7EB6), Color(0xFFA855F7), Color(0xFFFDE047))
            for (i in 0 until 7) {
                val angle = (i / 7.0) * 2.0 * PI + bp * 0.9
                val dist = w * (0.21f + bp * 0.28f)
                val sx = cx + (cos(angle) * dist).toFloat()
                val sy = h * 0.47f + (sin(angle) * dist * 0.85f).toFloat()
                if (i % 2 == 0) {
                    drawCircle(
                        color = glowCols[i % glowCols.size].copy(alpha = alpha),
                        radius = w * 0.044f * alpha,
                        center = Offset(sx, sy),
                        style = Stroke(width = (w * 0.014f).coerceAtLeast(1f))
                    )
                } else {
                    drawStarSpark(Offset(sx, sy), w * 0.052f * alpha, glowCols[i % glowCols.size].copy(alpha = alpha))
                }
            }
        }

        "mascot_frost_queen" -> {
            // Freya (Frost Sovereign): 8 bespoke frost-magic FX signatures — one for each tap animation!
            val center = Offset(cx, h * 0.48f)
            val frostCols = listOf(Color.White, Color(0xFF67E8F9), Color(0xFF5EEAD4), Color(0xFFC4B5FD))
            when (trickIndex % 8) {
                0 -> {
                    // 1. Glacial Pirouette: twin spinning aurora ribbon arcs + orbiting snow crystals
                    for (arm in 0..1) {
                        val sweepStart = (bp * 360f + arm * 180f) % 360f
                        val r = w * (0.24f + bp * 0.24f)
                        drawArc(
                            color = (if (arm == 0) Color(0xFF67E8F9) else Color(0xFF5EEAD4)).copy(alpha = alpha * 0.85f),
                            startAngle = sweepStart,
                            sweepAngle = 120f,
                            useCenter = false,
                            topLeft = Offset(cx - r, center.y - r * 0.86f),
                            size = Size(r * 2f, r * 1.72f),
                            style = Stroke(width = (w * 0.024f * alpha).coerceAtLeast(1.1f), cap = StrokeCap.Round)
                        )
                    }
                    for (i in 0 until 6) {
                        val a = (i / 6.0) * 2.0 * PI + bp * 3.8
                        val dist = w * (0.21f + bp * 0.27f)
                        drawFractalSnowflake(
                            center = Offset(cx + (cos(a) * dist).toFloat(), center.y + (sin(a) * dist * 0.86f).toFloat()),
                            radius = w * 0.052f * alpha,
                            rotationDeg = (bp * 220f + i * 60f) % 360f,
                            color = frostCols[i % frostCols.size].copy(alpha = alpha),
                            strokeWidth = (w * 0.011f * alpha).coerceAtLeast(0.85f),
                            detailed = false
                        )
                    }
                }
                1 -> {
                    // 2. Aurora Levitation Bloom: counter-rotating crystalline mandala + radiant sunbeam rays
                    val mandalaR = w * (0.18f + bp * 0.30f)
                    drawFractalSnowflake(
                        center = center,
                        radius = mandalaR,
                        rotationDeg = bp * 90f,
                        color = Color(0xFFA5F3FC).copy(alpha = alpha * 0.62f),
                        strokeWidth = (w * 0.014f * alpha).coerceAtLeast(0.9f),
                        detailed = true
                    )
                    drawCircle(
                        color = Color(0xFF5EEAD4).copy(alpha = alpha * 0.72f),
                        radius = mandalaR * 0.92f,
                        center = center,
                        style = Stroke(width = (w * 0.016f * alpha).coerceAtLeast(1f))
                    )
                    for (i in 0 until 8) {
                        val a = i * (PI / 4.0) - bp * 0.7
                        val sx = cx + (cos(a) * mandalaR * 1.05f).toFloat()
                        val sy = center.y + (sin(a) * mandalaR * 1.05f).toFloat()
                        drawStarSpark(Offset(sx, sy), w * 0.052f * alpha, frostCols[i % frostCols.size].copy(alpha = alpha))
                    }
                }
                2 -> {
                    // 3. Diamond Frost Waltz: figure-8 crystal trail + floating faceted diamond gems
                    for (i in 0 until 10) {
                        val t = (bp * 1.4f - i * 0.08f).coerceIn(0f, 1f)
                        val figA = t * 2.0 * PI
                        val sx = cx + (sin(figA) * w * 0.36f).toFloat()
                        val sy = center.y + (sin(figA * 2.0) * h * 0.16f).toFloat()
                        val r = w * 0.036f * alpha * (1f - i * 0.06f).coerceAtLeast(0.35f)
                        val diamond = choreographyScratchPath.apply {
                            reset()
                            moveTo(sx, sy - r * 1.4f)
                            lineTo(sx + r * 0.85f, sy)
                            lineTo(sx, sy + r * 1.4f)
                            lineTo(sx - r * 0.85f, sy)
                            close()
                        }
                        drawPath(diamond, frostCols[i % frostCols.size].copy(alpha = alpha * 0.88f))
                    }
                }
                3 -> {
                    // 4. Snowstorm Finale: expanding blizzard shockwave + 8 giant detailed fractal snowflakes
                    val ringR = w * (0.20f + bp * 0.32f)
                    drawCircle(
                        color = Color(0xFF67E8F9).copy(alpha = alpha * 0.88f),
                        radius = ringR,
                        center = center,
                        style = Stroke(width = (w * 0.024f * alpha).coerceAtLeast(1.1f))
                    )
                    drawCircle(
                        color = Color(0xFFA78BFA).copy(alpha = alpha * 0.58f),
                        radius = w * (0.13f + bp * 0.24f),
                        center = center,
                        style = Stroke(width = (w * 0.015f * alpha).coerceAtLeast(0.9f))
                    )
                    for (i in 0 until 8) {
                        val a = (i / 8.0) * 2.0 * PI + bp * 0.9
                        val dist = w * (0.19f + bp * 0.31f)
                        val sx = cx + (cos(a) * dist).toFloat()
                        val sy = center.y + (sin(a) * dist * 0.88f).toFloat()
                        drawFractalSnowflake(
                            center = Offset(sx, sy),
                            radius = w * 0.060f * (0.45f + alpha * 0.65f),
                            rotationDeg = (bp * 170f + i * 45f) % 360f,
                            color = frostCols[i % frostCols.size].copy(alpha = alpha),
                            strokeWidth = (w * 0.012f * alpha).coerceAtLeast(0.85f),
                            detailed = true
                        )
                    }
                }
                4 -> {
                    // 5. Twin Ice-Spire Summon: symmetrical crystalline ice-pillars shooting up on both sides!
                    val rise = (bp * 2.1f).coerceAtMost(1f)
                    val baseY = h * 0.84f
                    val spireH = h * 0.52f * rise
                    val spireW = w * 0.11f * (0.5f + alpha * 0.5f)
                    listOf(w * 0.18f, w * 0.82f).forEachIndexed { idx, xPos ->
                        val spire = choreographyScratchPath.apply {
                            reset()
                            moveTo(xPos, baseY - spireH)
                            lineTo(xPos + spireW, baseY - spireH * 0.25f)
                            lineTo(xPos + spireW * 0.65f, baseY)
                            lineTo(xPos - spireW * 0.65f, baseY)
                            lineTo(xPos - spireW, baseY - spireH * 0.25f)
                            close()
                        }
                        drawPath(spire, Color(0xFF67E8F9).copy(alpha = alpha * 0.72f))
                        drawPath(
                            spire,
                            Color.White.copy(alpha = alpha * 0.90f),
                            style = Stroke(width = (w * 0.012f * alpha).coerceAtLeast(0.9f))
                        )
                        // Tip crystal sparkle
                        drawStarSpark(
                            Offset(xPos, baseY - spireH),
                            w * 0.056f * alpha,
                            if (idx == 0) Color.White.copy(alpha = alpha) else Color(0xFF5EEAD4).copy(alpha = alpha)
                        )
                    }
                    // Rising frost dust between spires
                    for (k in 0 until 4) {
                        val dx = if (k % 2 == 0) -0.26f else 0.26f
                        val sy = baseY - spireH * (0.45f + (k * 0.16f)) - bp * h * 0.14f
                        drawCircle(Color(0xFFE0F2FE).copy(alpha = alpha * 0.85f), w * 0.022f * alpha, Offset(cx + w * dx, sy))
                    }
                }
                5 -> {
                    // 6. Borealis Curtain Sweep: 3 flowing emerald-cyan-violet Northern Lights wave ribbons!
                    val ribbonCols = listOf(Color(0xFF2DD4BF), Color(0xFF38BDF8), Color(0xFFA78BFA))
                    ribbonCols.forEachIndexed { rIdx, col ->
                        val yBase = h * (0.16f + rIdx * 0.09f)
                        val wavePath = choreographyScratchPath.apply {
                            reset()
                            moveTo(w * 0.08f, yBase + sin((bp * 4f + rIdx).toDouble()).toFloat() * h * 0.05f)
                            cubicTo(
                                w * 0.34f, yBase - h * 0.10f * sin((bp * 3.5f + rIdx).toDouble()).toFloat(),
                                w * 0.66f, yBase + h * 0.10f * cos((bp * 3.5f + rIdx).toDouble()).toFloat(),
                                w * 0.92f, yBase - sin((bp * 4f + rIdx).toDouble()).toFloat() * h * 0.05f
                            )
                        }
                        drawPath(
                            path = wavePath,
                            color = col.copy(alpha = alpha * 0.78f),
                            style = Stroke(width = (w * 0.030f * alpha).coerceAtLeast(1.4f), cap = StrokeCap.Round)
                        )
                    }
                    for (i in 0 until 6) {
                        val sx = w * (0.16f + i * 0.135f)
                        val sy = h * (0.14f + ((i % 3) * 0.08f) + bp * 0.10f)
                        drawStarSpark(Offset(sx, sy), w * 0.044f * alpha, Color.White.copy(alpha = alpha * 0.9f))
                    }
                }
                6 -> {
                    // 7. Royal Frost Curtsy & Star Shower: cascading snowfall & frost stars raining from above!
                    for (i in 0 until 9) {
                        val xFrac = 0.14f + (i / 8f) * 0.72f
                        val fallOffset = (i % 3) * 0.10f
                        val sy = h * (0.08f + fallOffset + bp * 0.64f)
                        val sway = sin((bp * 6.0 + i * 1.1)).toFloat() * w * 0.045f
                        val pt = Offset(w * xFrac + sway, sy)
                        if (i % 2 == 0) {
                            drawStarSpark(pt, w * 0.048f * alpha, frostCols[i % frostCols.size].copy(alpha = alpha))
                        } else {
                            drawFractalSnowflake(
                                center = pt,
                                radius = w * 0.044f * alpha,
                                rotationDeg = bp * 190f + i * 40f,
                                color = Color.White.copy(alpha = alpha * 0.92f),
                                strokeWidth = (w * 0.010f * alpha).coerceAtLeast(0.8f),
                                detailed = false
                            )
                        }
                    }
                }
                else -> {
                    // 8. Crystal Prism Supernova: giant rotating hexagonal lattice + 12 exploding prismatic shards!
                    val hexR = w * (0.16f + bp * 0.34f)
                    val hexPath = choreographyScratchPath.apply {
                        reset()
                        for (k in 0 until 6) {
                            val a = k * (PI / 3.0) + bp * 1.25
                            val px = cx + (cos(a) * hexR).toFloat()
                            val py = center.y + (sin(a) * hexR).toFloat()
                            if (k == 0) moveTo(px, py) else lineTo(px, py)
                        }
                        close()
                    }
                    drawPath(
                        path = hexPath,
                        color = Color(0xFFBAE6FD).copy(alpha = alpha * 0.90f),
                        style = Stroke(width = (w * 0.022f * alpha).coerceAtLeast(1.1f))
                    )
                    drawFractalSnowflake(
                        center = center,
                        radius = hexR * 0.88f,
                        rotationDeg = (bp * 120f) % 360f,
                        color = Color(0xFF5EEAD4).copy(alpha = alpha * 0.70f),
                        strokeWidth = (w * 0.013f * alpha).coerceAtLeast(0.9f),
                        detailed = true
                    )
                    for (i in 0 until 12) {
                        val a = (i / 12.0) * 2.0 * PI + bp * 0.75
                        val dist = w * (0.18f + bp * 0.35f)
                        val sx = cx + (cos(a) * dist).toFloat()
                        val sy = center.y + (sin(a) * dist).toFloat()
                        if (i % 3 == 0) {
                            drawStarSpark(Offset(sx, sy), w * 0.056f * alpha, Color(0xFFFDE68A).copy(alpha = alpha))
                        } else {
                            drawCircle(frostCols[i % frostCols.size].copy(alpha = alpha), w * 0.026f * alpha, Offset(sx, sy))
                        }
                    }
                }
            }
        }

        "mascot_aurelia" -> {
            // Aurelia (Sun-Lantern Princess): 8 bespoke sunlit lantern, blossom & mandala FX bursts!
            val center = Offset(cx, h * 0.48f)
            val blossomCols = listOf(Color(0xFFE9D5FF), Color(0xFFFBCFE8), Color(0xFFFFFBEB), Color(0xFFFDE047))
            when (trickIndex % 8) {
                0 -> {
                    // 1. Sky Lantern Release: 3 glowing golden sky lanterns rising gracefully upward with sun crest
                    for (i in 0 until 3) {
                        val lx = cx + (i - 1) * w * 0.24f + sin(bp * 5f + i) * w * 0.03f
                        val ly = h * (0.64f - bp * (0.50f + i * 0.06f))
                        drawFloatingSkyLantern(
                            center = Offset(lx, ly),
                            sizeUnit = w * (0.064f - i * 0.006f),
                            alpha = alpha,
                            flicker = 1f,
                            softBokeh = false,
                            showSunCrest = true
                        )
                    }
                    drawStarSpark(Offset(cx, h * (0.36f - bp * 0.20f)), w * 0.056f * alpha, Color(0xFFFDE047).copy(alpha = alpha))
                }
                1 -> {
                    // 2. Sundrop Lagoon Splash & Hair Glow: expanding twilight water-ripple ovals + sunlit water sparks
                    val poolY = h * 0.86f
                    for (ring in 0..2) {
                        val rx = w * (0.18f + bp * 0.28f + ring * 0.07f)
                        val ry = rx * 0.26f
                        drawOval(
                            color = (if (ring % 2 == 0) Color(0xFFFDE047) else Color(0xFFC084FC)).copy(alpha = alpha * (0.78f - ring * 0.18f)),
                            topLeft = Offset(cx - rx, poolY - ry),
                            size = Size(rx * 2f, ry * 2f),
                            style = Stroke(width = (w * 0.018f * alpha).coerceAtLeast(1f))
                        )
                    }
                    for (i in 0 until 8) {
                        val a = (i / 8.0) * PI
                        val dist = w * (0.14f + bp * 0.30f)
                        drawStarSpark(
                            Offset(cx + (cos(a) * dist).toFloat(), poolY - (sin(a) * dist * 0.85f).toFloat()),
                            w * 0.054f * alpha,
                            if (i % 2 == 0) Color(0xFFFFF7AD).copy(alpha = alpha) else Color(0xFFE9D5FF).copy(alpha = alpha)
                        )
                    }
                }
                2 -> {
                    // 3. Mural Paintbrush Flourish: sweeping magenta-rose & golden paint ribbon arcs + wildflower blossoms
                    val paintCols = listOf(Color(0xFFF472B6), Color(0xFFFBBF24), Color(0xFFC084FC))
                    paintCols.forEachIndexed { rIdx, col ->
                        val yBase = h * (0.34f + rIdx * 0.11f)
                        val paintPath = choreographyScratchPath.apply {
                            reset()
                            moveTo(w * 0.12f, yBase + sin((bp * 4f + rIdx).toDouble()).toFloat() * h * 0.05f)
                            cubicTo(
                                w * 0.36f, yBase - h * 0.12f * sin((bp * 3.5f + rIdx).toDouble()).toFloat(),
                                w * 0.64f, yBase + h * 0.12f * cos((bp * 3.5f + rIdx).toDouble()).toFloat(),
                                w * 0.88f, yBase - sin((bp * 4f + rIdx).toDouble()).toFloat() * h * 0.05f
                            )
                        }
                        drawPath(
                            path = paintPath,
                            color = col.copy(alpha = alpha * 0.84f),
                            style = Stroke(width = (w * 0.028f * alpha).coerceAtLeast(1.3f), cap = StrokeCap.Round)
                        )
                    }
                    for (i in 0 until 5) {
                        val a = (i / 5.0) * 2.0 * PI + bp * 3.2
                        val dist = w * (0.22f + bp * 0.26f)
                        drawMiniWildflower(
                            center = Offset(cx + (cos(a) * dist).toFloat(), center.y + (sin(a) * dist * 0.85f).toFloat()),
                            radius = w * 0.036f * alpha,
                            petalColor = blossomCols[i % blossomCols.size],
                            alpha = alpha
                        )
                    }
                }
                3 -> {
                    // 4. Chameleon Hop & Petal Toss: iridescent emerald/lilac sparkles + wildflower arc
                    for (i in 0 until 7) {
                        val a = i * 1.15 + bp * 4.2
                        val rad = w * (0.16f + (i / 7f) * 0.24f)
                        val py = h * (0.76f - bp * 0.56f - i * 0.03f)
                        drawMiniWildflower(
                            center = Offset(cx + (cos(a) * rad).toFloat(), py),
                            radius = w * 0.035f * alpha,
                            petalColor = if (i == 3) Color(0xFF34D399) else blossomCols[i % blossomCols.size],
                            alpha = alpha
                        )
                    }
                }
                4 -> {
                    // 5. Royal Pirouette & Lantern Orbit: twin golden lanterns orbiting while she spins
                    val r = w * (0.30f + bp * 0.14f)
                    drawOval(
                        color = Color(0xFFFDE68A).copy(alpha = alpha * 0.52f),
                        topLeft = Offset(cx - r, center.y - r * 0.45f),
                        size = Size(r * 2f, r * 0.90f),
                        style = Stroke(width = (w * 0.016f * alpha).coerceAtLeast(0.9f))
                    )
                    for (k in 0..1) {
                        val a = bp * 2.0 * PI + k * PI
                        drawFloatingSkyLantern(
                            center = Offset(cx + (cos(a) * r).toFloat(), center.y + (sin(a) * r * 0.45f).toFloat()),
                            sizeUnit = w * 0.062f,
                            alpha = alpha,
                            flicker = 1f,
                            softBokeh = false,
                            showSunCrest = true
                        )
                    }
                }
                5 -> {
                    // 6. Wildflower Braid Lasso: sweeping pastel wildflower ribbon across twilight air
                    for (i in 0 until 7) {
                        val px = w * (0.12f + i * 0.125f) + sin(bp * 4f + i) * w * 0.04f
                        val py = h * (0.32f + sin(i * 1.1f + bp * 3f) * 0.16f - bp * 0.12f)
                        drawMiniWildflower(
                            center = Offset(px, py),
                            radius = w * 0.034f * alpha,
                            petalColor = blossomCols[i % blossomCols.size],
                            alpha = alpha
                        )
                    }
                    drawStarSpark(Offset(w * 0.18f, h * (0.28f - bp * 0.12f)), w * 0.052f * alpha, Color(0xFFFDE047).copy(alpha = alpha))
                    drawStarSpark(Offset(w * 0.82f, h * (0.24f - bp * 0.12f)), w * 0.050f * alpha, Color(0xFFE9D5FF).copy(alpha = alpha))
                }
                6 -> {
                    // 7. Corona Sun-Crest Wish: expanding sacred 8-ray golden sun-crest mandala halo
                    drawSunCrestMandala(
                        center = center,
                        radius = w * (0.22f + bp * 0.34f),
                        rotationDeg = bp * 95f,
                        color = Color(0xFFFCD34D).copy(alpha = alpha * 0.90f),
                        strokeWidth = (w * 0.019f * alpha).coerceAtLeast(1f)
                    )
                    for (i in 0 until 6) {
                        val a = (i / 6.0) * 2.0 * PI - bp * 1.5
                        val dist = w * (0.22f + bp * 0.26f)
                        drawStarSpark(
                            Offset(cx + (cos(a) * dist).toFloat(), center.y + (sin(a) * dist).toFloat()),
                            w * 0.048f * alpha,
                            blossomCols[i % blossomCols.size].copy(alpha = alpha)
                        )
                    }
                }
                else -> {
                    // 8. Grand Lantern Festival Finale: rotating golden sun-crest + 4 rising lanterns + twilight sparkles
                    drawSunCrestMandala(
                        center = center,
                        radius = w * (0.22f + bp * 0.36f),
                        rotationDeg = bp * 120f,
                        color = Color(0xFFFDE68A).copy(alpha = alpha * 0.88f),
                        strokeWidth = (w * 0.020f * alpha).coerceAtLeast(1f)
                    )
                    for (i in 0 until 4) {
                        val lx = w * (0.16f + i * 0.22f)
                        val ly = h * (0.70f - bp * (0.48f + (i % 2) * 0.14f))
                        drawFloatingSkyLantern(
                            center = Offset(lx, ly),
                            sizeUnit = w * 0.056f,
                            alpha = alpha,
                            flicker = 1f,
                            softBokeh = false,
                            showSunCrest = true
                        )
                    }
                    for (i in 0 until 8) {
                        val a = (i / 8.0) * 2.0 * PI + bp * 0.9
                        val dist = w * (0.20f + bp * 0.32f)
                        drawStarSpark(
                            Offset(cx + (cos(a) * dist).toFloat(), center.y + (sin(a) * dist).toFloat()),
                            w * 0.048f * alpha,
                            blossomCols[i % blossomCols.size].copy(alpha = alpha)
                        )
                    }
                }
            }
        }

        "mascot_solenne" -> {
            // Solenne (Stained-Glass Cathedral Rose): Jewel-toned diamond glass shards + gold-leaf cloisonné mandala flare!
            val center = Offset(cx, h * 0.44f)
            val glassCols = listOf(Color(0xFFC084FC), Color(0xFFF43F5E), Color(0xFFFBBF24), Color(0xFF10B981))
            val r = w * (0.20f + bp * 0.32f)
            drawSunCrestMandala(
                center = center,
                radius = r,
                rotationDeg = bp * 120f,
                color = Color(0xFFFDE047).copy(alpha = alpha * 0.90f),
                strokeWidth = (w * 0.018f * alpha).coerceAtLeast(1f)
            )
            for (i in 0 until 8) {
                val a = (i / 8.0) * 2.0 * PI + bp * 0.8
                val dist = w * (0.18f + bp * 0.31f)
                val sx = cx + (cos(a) * dist).toFloat()
                val sy = center.y + (sin(a) * dist).toFloat()
                val shardR = w * 0.042f * alpha
                val shard = choreographyScratchPath.apply {
                    reset()
                    moveTo(sx, sy - shardR * 1.3f)
                    lineTo(sx + shardR * 0.85f, sy)
                    lineTo(sx, sy + shardR * 1.3f)
                    lineTo(sx - shardR * 0.85f, sy)
                    close()
                }
                drawPath(shard, glassCols[i % glassCols.size].copy(alpha = alpha * 0.86f))
                drawPath(shard, Color(0xFFFDE047).copy(alpha = alpha), style = Stroke(width = (w * 0.008f).coerceAtLeast(0.8f)))
            }
        }

        "mascot_lyra" -> {
            // Lyra (Chibi Tower-Painter & Chameleon): Vibrant magenta/gold/amethyst paint-splatter arcs + wildflowers & star sparks!
            val center = Offset(cx, h * 0.48f)
            val paintCols = listOf(Color(0xFFF472B6), Color(0xFFFACC15), Color(0xFFC084FC), Color(0xFF34D399))
            for (rIdx in 0..2) {
                val arcR = w * (0.18f + rIdx * 0.06f + bp * 0.24f)
                drawArc(
                    color = paintCols[rIdx].copy(alpha = alpha * 0.86f),
                    startAngle = -150f + bp * 110f + rIdx * 45f,
                    sweepAngle = 110f,
                    useCenter = false,
                    topLeft = Offset(cx - arcR, center.y - arcR * 0.85f),
                    size = Size(arcR * 2f, arcR * 1.70f),
                    style = Stroke(width = (w * 0.028f * alpha).coerceAtLeast(1.2f), cap = StrokeCap.Round)
                )
            }
            for (i in 0 until 7) {
                val a = (i / 7.0) * 2.0 * PI + bp * 1.4
                val dist = w * (0.20f + bp * 0.30f)
                val sx = cx + (cos(a) * dist).toFloat()
                val sy = center.y + (sin(a) * dist * 0.88f).toFloat()
                if (i % 2 == 0) {
                    drawMiniWildflower(
                        center = Offset(sx, sy),
                        radius = w * 0.038f * alpha,
                        petalColor = paintCols[i % paintCols.size],
                        alpha = alpha
                    )
                } else {
                    drawStarSpark(Offset(sx, sy), w * 0.054f * alpha, Color(0xFFFDE047).copy(alpha = alpha))
                }
            }
        }

        "mascot_seraphina" -> {
            // Seraphina (Sundrop Gondola Enchantress): Expanding golden Sundrop healing rings + water-reflection ripples & rising sky lanterns!
            val center = Offset(cx, h * 0.48f)
            val poolY = h * 0.86f
            for (ring in 0..1) {
                val rx = w * (0.20f + bp * 0.30f + ring * 0.08f)
                val ry = rx * 0.25f
                drawOval(
                    color = Color(0xFFFDE047).copy(alpha = alpha * (0.82f - ring * 0.25f)),
                    topLeft = Offset(cx - rx, poolY - ry),
                    size = Size(rx * 2f, ry * 2f),
                    style = Stroke(width = (w * 0.018f * alpha).coerceAtLeast(1f))
                )
            }
            drawSunCrestMandala(
                center = center,
                radius = w * (0.18f + bp * 0.34f),
                rotationDeg = -bp * 100f,
                color = Color(0xFFFFF7AD).copy(alpha = alpha * 0.88f),
                strokeWidth = (w * 0.018f * alpha).coerceAtLeast(1f)
            )
            for (i in 0 until 3) {
                val lx = cx + (i - 1) * w * 0.26f
                val ly = h * (0.68f - bp * (0.46f + i * 0.05f))
                drawFloatingSkyLantern(
                    center = Offset(lx, ly),
                    sizeUnit = w * 0.056f,
                    alpha = alpha,
                    flicker = 1f,
                    softBokeh = false
                )
            }
        }

        "mascot_cinderella" -> {
            // Cinderella (Midnight Princess): Pumpkin Coach, Golden XII Clockwork, Crystal Slippers & Bibbidi Ribbons
            val center = Offset(cx, h * 0.46f)
            val gold = Color(0xFFFDE68A)
            val sapphire = Color(0xFF93C5FD)
            when (trickIndex % 8) {
                0 -> {
                    // Expanding sapphire-gold ballroom waltz halo + swirling fairy stardust
                    drawCircle(
                        color = gold.copy(alpha = alpha * 0.74f),
                        radius = w * (0.20f + bp * 0.34f),
                        center = center,
                        style = Stroke(width = (w * 0.022f * alpha).coerceAtLeast(1f))
                    )
                    for (i in 0 until 8) {
                        val a = (i / 8.0) * 2.0 * PI + bp * 1.4
                        val dist = w * (0.22f + bp * 0.30f)
                        drawStarSpark(
                            Offset(cx + (cos(a) * dist).toFloat(), center.y + (sin(a) * dist * 0.90f).toFloat()),
                            w * 0.048f * alpha,
                            if (i % 2 == 0) gold.copy(alpha = alpha) else sapphire.copy(alpha = alpha)
                        )
                    }
                }
                4 -> {
                    // Gliding Enchanted Pumpkin Coach sweeping beneath her waltz + golden starlight spokes
                    val glideX = cx + (-0.30f + bp * 0.60f) * w
                    drawPumpkinCoachSilhouette(
                        center = Offset(glideX, h * 0.80f),
                        width = w * 0.42f,
                        phase = bp * 5.0f,
                        goldColor = gold.copy(alpha = alpha * 0.92f),
                        carriageColor = sapphire.copy(alpha = alpha * 0.86f),
                        strokeWidth = (w * 0.015f).coerceAtLeast(1.0f)
                    )
                    for (i in 0 until 6) {
                        val a = (i / 6.0) * 2.0 * PI + bp * 1.5
                        val dist = w * (0.22f + bp * 0.28f)
                        drawStarSpark(
                            Offset(cx + (cos(a) * dist).toFloat(), center.y + (sin(a) * dist * 0.85f).toFloat()),
                            w * 0.042f * alpha,
                            if (i % 2 == 0) gold.copy(alpha = alpha) else Color.White.copy(alpha = alpha)
                        )
                    }
                }
                1, 6 -> {
                    // Twin orbiting faceted Crystal Glass Slippers + sparkling heel-click diamond dust
                    for (k in 0..1) {
                        val a = bp * 1.8 * PI + k * PI
                        val sx = cx + (cos(a) * w * (0.24f + bp * 0.16f)).toFloat()
                        val sy = center.y + (sin(a) * h * 0.16f).toFloat()
                        drawCrystalGlassSlipper(Offset(sx, sy), w * 0.115f, flipped = k == 1, alpha = alpha)
                    }
                    for (i in 0 until 6) {
                        val a = (i / 6.0) * 2.0 * PI - bp
                        val dist = w * (0.18f + bp * 0.28f)
                        drawStarSpark(
                            Offset(cx + (cos(a) * dist).toFloat(), center.y + (sin(a) * dist).toFloat()),
                            w * 0.044f * alpha,
                            if (i % 2 == 0) Color.White.copy(alpha = alpha) else sapphire.copy(alpha = alpha)
                        )
                    }
                }
                2, 5 -> {
                    // Bibbidi-Bobbidi sweeping dual fairy-dust ribbon arcs & golden stars
                    for (ring in 0..2) {
                        val arcR = w * (0.18f + bp * 0.28f + ring * 0.06f)
                        drawArc(
                            color = (when (ring) {
                                0 -> gold
                                1 -> sapphire
                                else -> Color.White
                            }).copy(alpha = alpha * 0.86f),
                            startAngle = -145f + bp * 130f + ring * 52f,
                            sweepAngle = 128f,
                            useCenter = false,
                            topLeft = Offset(cx - arcR, center.y - arcR * 0.85f),
                            size = Size(arcR * 2f, arcR * 1.70f),
                            style = Stroke(width = (w * (0.022f - ring * 0.004f) * alpha).coerceAtLeast(1.0f), cap = StrokeCap.Round)
                        )
                    }
                    for (i in 0 until 7) {
                        val a = (i / 7.0) * 2.0 * PI + bp * 1.6
                        val dist = w * (0.19f + bp * 0.30f)
                        drawStarSpark(
                            Offset(cx + (cos(a) * dist).toFloat(), center.y + (sin(a) * dist).toFloat()),
                            w * 0.050f * alpha,
                            if (i % 2 == 0) gold.copy(alpha = alpha) else Color.White.copy(alpha = alpha)
                        )
                    }
                }
                else -> {
                    // Stroke-of-Midnight Grand Clock Mandala + chime ripple + hovering crystal slipper crest
                    drawCircle(
                        color = sapphire.copy(alpha = alpha * 0.45f),
                        radius = w * (0.24f + bp * 0.38f),
                        center = center,
                        style = Stroke(width = (w * 0.014f * alpha).coerceAtLeast(0.9f))
                    )
                    drawMidnightClockMandala(
                        center = center,
                        radius = w * (0.20f + bp * 0.34f),
                        phase = bp * 3f,
                        goldColor = gold.copy(alpha = alpha * 0.90f),
                        accentColor = sapphire.copy(alpha = alpha * 0.85f),
                        strokeWidth = (w * 0.018f * alpha).coerceAtLeast(1f)
                    )
                    drawCrystalGlassSlipper(
                        center = Offset(cx, h * (0.26f - bp * 0.14f)),
                        size = w * 0.125f,
                        flipped = false,
                        alpha = alpha
                    )
                }
            }
        }

        else -> {
            val cols = listOf(Color(0xFFFBBF24), Color(0xFF38BDF8), Color(0xFF22C977), Color(0xFFEC4899))
            for (i in 0 until 6) {
                val angle = (i / 6.0) * 2.0 * PI
                val dist = w * (0.20f + bp * 0.28f)
                drawStarSpark(
                    Offset(cx + (cos(angle) * dist).toFloat(), h * 0.48f + (sin(angle) * dist * 0.85f).toFloat()),
                    w * 0.05f * alpha,
                    cols[i % cols.size].copy(alpha = alpha)
                )
            }
        }
    }
}
