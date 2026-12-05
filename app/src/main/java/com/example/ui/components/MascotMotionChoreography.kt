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

    // Smoothly settle pose and beam with warm closed happy eyes + big smile so every tap feels joyful!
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
