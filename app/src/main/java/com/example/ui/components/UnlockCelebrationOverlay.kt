package com.example.ui.components

import androidx.compose.animation.AnimatedVisibility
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
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.scale
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.audio.SoundEffectEngine
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.ui.theme.NunitoFontFamily
import com.example.viewmodel.UnlockCelebrationEvent
import kotlinx.coroutines.delay
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

/**
 * Full-screen celebratory reveal modal when unlocking a new Mascot, Hat, Effect, Coat, or Title.
 * Features rotating sunburst rays, expanding shockwave rings, confetti burst, bouncy entrance,
 * interactive mascot tap tricks, and celebratory fanfare.
 */
@Composable
fun UnlockCelebrationOverlay(
    event: UnlockCelebrationEvent?,
    hapticsEnabled: Boolean,
    onDismiss: () -> Unit
) {
    AnimatedVisibility(
        visible = event != null,
        enter = fadeIn(tween(200)),
        exit = fadeOut(tween(180))
    ) {
        val current = event ?: return@AnimatedVisibility
        val accent = Color(current.accentHex)
        val brightAccent = Color(
            red = (accent.red * 0.55f + 0.45f).coerceIn(0f, 1f),
            green = (accent.green * 0.55f + 0.45f).coerceIn(0f, 1f),
            blue = (accent.blue * 0.55f + 0.45f).coerceIn(0f, 1f),
            alpha = 1f
        )
        val haptic = LocalHapticFeedback.current

        val popScale = remember(current.id) { Animatable(0.25f) }
        val shockwave = remember(current.id) { Animatable(0f) }
        var tapTrickNonce by remember(current.id) { mutableIntStateOf(1) }

        LaunchedEffect(current.id) {
            if (hapticsEnabled) {
                haptic.performHapticFeedback(HapticFeedbackType.LongPress)
            }
            popScale.animateTo(
                targetValue = 1f,
                animationSpec = spring(
                    dampingRatio = Spring.DampingRatioMediumBouncy,
                    stiffness = Spring.StiffnessMediumLow
                )
            )
        }

        LaunchedEffect(current.id) {
            shockwave.snapTo(0f)
            shockwave.animateTo(1f, tween(850, easing = FastOutSlowInEasing))
            // Second celebratory wave for multi-reward jackpots (e.g., Redeem Code)
            if (current.highlightBadges.isNotEmpty()) {
                delay(420L)
                tapTrickNonce++
                if (hapticsEnabled) {
                    haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                }
                shockwave.snapTo(0f)
                shockwave.animateTo(1f, tween(800, easing = FastOutSlowInEasing))
            }
        }

        val inf = rememberInfiniteTransition(label = "unlock_rays")
        val rayRotation by inf.animateFloat(
            initialValue = 0f,
            targetValue = 360f,
            animationSpec = infiniteRepeatable(tween(14000, easing = LinearEasing), RepeatMode.Restart),
            label = "ray_angle"
        )
        val haloPulse by inf.animateFloat(
            initialValue = 0.92f,
            targetValue = 1.08f,
            animationSpec = infiniteRepeatable(tween(1300, easing = FastOutSlowInEasing), RepeatMode.Reverse),
            label = "halo_pulse"
        )

        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Color(0xEB050B18))
                .clickable(
                    interactionSource = remember { MutableInteractionSource() },
                    indication = null,
                    onClick = {}
                )
                .testTag("unlock_celebration_overlay"),
            contentAlignment = Alignment.Center
        ) {
            // 1. Rotating Sunburst Rays + Expanding Shockwave Rings + Twinkling Stars
            Canvas(modifier = Modifier.fillMaxSize()) {
                val cx = size.width / 2f
                val cy = size.height * 0.42f
                val maxR = size.maxDimension * 0.72f

                // Radial spotlight bloom
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(
                            accent.copy(alpha = 0.36f),
                            accent.copy(alpha = 0.08f),
                            Color.Transparent
                        ),
                        center = Offset(cx, cy),
                        radius = 240.dp.toPx() * haloPulse
                    ),
                    radius = 240.dp.toPx() * haloPulse,
                    center = Offset(cx, cy)
                )

                // 12 rotating sunburst wedges
                rotate(degrees = rayRotation, pivot = Offset(cx, cy)) {
                    val rayCount = 12
                    val slice = 360.0 / rayCount
                    for (i in 0 until rayCount) {
                        val a1 = Math.toRadians(i * slice)
                        val a2 = Math.toRadians(i * slice + slice * 0.38)
                        val path = Path().apply {
                            moveTo(cx, cy)
                            lineTo(cx + (maxR * cos(a1)).toFloat(), cy + (maxR * sin(a1)).toFloat())
                            lineTo(cx + (maxR * cos(a2)).toFloat(), cy + (maxR * sin(a2)).toFloat())
                            close()
                        }
                        drawPath(
                            path = path,
                            brush = Brush.radialGradient(
                                colors = listOf(
                                    brightAccent.copy(alpha = 0.22f),
                                    Color.Transparent
                                ),
                                center = Offset(cx, cy),
                                radius = maxR * 0.65f
                            )
                        )
                    }
                }

                // Expanding shockwave ring on reveal
                val wave = shockwave.value
                if (wave < 0.99f) {
                    val ringR = (50.dp.toPx() + 260.dp.toPx() * wave)
                    drawCircle(
                        color = brightAccent.copy(alpha = (1f - wave) * 0.75f),
                        radius = ringR,
                        center = Offset(cx, cy),
                        style = Stroke(width = (8.dp.toPx() * (1f - wave)).coerceAtLeast(1f))
                    )
                }

                // Orbiting sparkle dots around hero
                for (i in 0 until 8) {
                    val angle = Math.toRadians(rayRotation * 1.4 + i * 45.0)
                    val orbitR = (108.dp.toPx() + (i % 2) * 24.dp.toPx()) * haloPulse
                    val sx = cx + (orbitR * cos(angle)).toFloat()
                    val sy = cy + (orbitR * sin(angle)).toFloat()
                    drawCircle(
                        color = if (i % 2 == 0) Color(0xFFFDE047) else brightAccent,
                        radius = if (i % 2 == 0) 4.dp.toPx() else 3.dp.toPx(),
                        center = Offset(sx, sy)
                    )
                }
            }

            // 2. Hero Reveal Card & Interactive Mascot Stage
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 420.dp)
                    .padding(horizontal = 24.dp)
                    .scale(popScale.value),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                // Rarity / Category Ribbon Pill
                Surface(
                    shape = RoundedCornerShape(50),
                    color = accent.copy(alpha = 0.24f),
                    border = BorderStroke(1.2.dp, brightAccent.copy(alpha = 0.75f))
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 7.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.AutoAwesome,
                            contentDescription = null,
                            tint = Color(0xFFFDE047),
                            modifier = Modifier.size(16.dp)
                        )
                        Text(
                            text = current.rarityLabel,
                            color = Color.White,
                            style = MaterialTheme.typography.labelMedium.copy(
                                fontFamily = NunitoFontFamily,
                                fontWeight = FontWeight.ExtraBold,
                                letterSpacing = 1.2.sp
                            )
                        )
                    }
                }

                Spacer(Modifier.height(22.dp))

                // Interactive Oversized Mascot Stage (Tap for extra celebratory tricks!)
                Box(
                    modifier = Modifier
                        .size(196.dp)
                        .clickable(
                            interactionSource = remember { MutableInteractionSource() },
                            indication = null
                        ) {
                            tapTrickNonce++
                            if (hapticsEnabled) {
                                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                            }
                            SoundEffectEngine.playMascotJoy(tapTrickNonce)
                        }
                        .testTag("unlock_mascot_stage"),
                    contentAlignment = Alignment.Center
                ) {
                    MascotAvatar2D(
                        mascotId = current.mascotId,
                        mood = PipMood.VICTORY,
                        hatId = current.hatId,
                        colorId = current.colorId,
                        fxId = current.fxId,
                        size = 176.dp,
                        reactionNonce = tapTrickNonce,
                        trickNonce = tapTrickNonce
                    )
                }

                Spacer(Modifier.height(14.dp))

                Text(
                    text = current.title,
                    style = MaterialTheme.typography.displaySmall.copy(
                        fontFamily = NunitoFontFamily,
                        fontWeight = FontWeight.ExtraBold
                    ),
                    color = Color.White,
                    textAlign = TextAlign.Center
                )

                Spacer(Modifier.height(6.dp))

                Text(
                    text = current.subtitle,
                    style = MaterialTheme.typography.bodyMedium,
                    color = Color(0xFFC8D6EE),
                    textAlign = TextAlign.Center,
                    modifier = Modifier.padding(horizontal = 12.dp)
                )

                if (!current.perkLabel.isNullOrBlank()) {
                    Spacer(Modifier.height(16.dp))
                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = Color(0xFF12213C),
                        border = BorderStroke(1.dp, brightAccent.copy(alpha = 0.5f))
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 16.dp, vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.CheckCircle,
                                contentDescription = null,
                                tint = brightAccent,
                                modifier = Modifier.size(18.dp)
                            )
                            Text(
                                text = current.perkLabel,
                                color = Color.White,
                                style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.ExtraBold)
                            )
                        }
                    }
                }

                if (current.highlightBadges.isNotEmpty()) {
                    Spacer(Modifier.height(14.dp))
                    Column(
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        current.highlightBadges.chunked(2).forEach { pair ->
                            Row(
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                pair.forEach { badge ->
                                    Surface(
                                        shape = RoundedCornerShape(12.dp),
                                        color = accent.copy(alpha = 0.22f),
                                        border = BorderStroke(1.dp, brightAccent.copy(alpha = 0.65f))
                                    ) {
                                        Text(
                                            text = badge,
                                            color = Color.White,
                                            style = MaterialTheme.typography.labelMedium.copy(
                                                fontFamily = JetBrainsMonoFontFamily,
                                                fontWeight = FontWeight.ExtraBold
                                            ),
                                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                                        )
                                    }
                                }
                            }
                        }
                    }
                }

                Spacer(Modifier.height(10.dp))

                Text(
                    text = current.customNote ?: com.example.data.model.CompanionVoice.unlockWelcomeLine(current.mascotId),
                    style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Medium),
                    color = Color(0xFFA7BCE0),
                    textAlign = TextAlign.Center
                )

                Spacer(Modifier.height(24.dp))

                ChunkyButton(
                    text = current.ctaLabel,
                    containerColor = accent,
                    lipColor = Color(
                        red = (accent.red * 0.65f).coerceIn(0f, 1f),
                        green = (accent.green * 0.65f).coerceIn(0f, 1f),
                        blue = (accent.blue * 0.65f).coerceIn(0f, 1f)
                    ),
                    contentColor = Color.White,
                    height = 54.dp,
                    testTag = "unlock_celebration_dismiss",
                    onClick = {
                        SoundEffectEngine.playTap()
                        onDismiss()
                    },
                    modifier = Modifier.fillMaxWidth()
                )
            }

            // 3. Full-Screen Confetti Explosion on Top!
            ConfettiBurstOverlay(triggerKey = current.id.hashCode() + tapTrickNonce)
        }
    }
}
