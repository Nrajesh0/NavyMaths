package com.example.ui.components

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.GraphicEq
import androidx.compose.material.icons.rounded.Mic
import androidx.compose.material.icons.rounded.MicOff
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.VerifiedUser
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.audio.VoiceBlasterStatus
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.ui.theme.LocalNumSparkPalette
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.sin

@Composable
fun MathDropModePill(
    icon: ImageVector,
    label: String,
    selected: Boolean,
    onClick: () -> Unit,
    testTag: String,
    modifier: Modifier = Modifier
) {
    val palette = LocalNumSparkPalette.current
    val bgColor by animateColorAsState(
        targetValue = if (selected) palette.emeraldSoft else MaterialTheme.colorScheme.surface,
        animationSpec = tween(160),
        label = "mode_pill_bg"
    )
    val borderColor by animateColorAsState(
        targetValue = if (selected) palette.emerald else palette.border,
        animationSpec = tween(160),
        label = "mode_pill_border"
    )
    val contentColor = if (selected) palette.emeraldDeep else MaterialTheme.colorScheme.onSurfaceVariant

    Surface(
        modifier = modifier
            .defaultMinSize(minHeight = 48.dp)
            .clip(RoundedCornerShape(16.dp))
            .clickable(onClick = onClick)
            .testTag(testTag),
        shape = RoundedCornerShape(16.dp),
        color = bgColor,
        border = BorderStroke(if (selected) 1.6.dp else 1.dp, borderColor)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = contentColor,
                modifier = Modifier.size(18.dp)
            )
            Spacer(Modifier.width(6.dp))
            Text(
                text = label,
                color = contentColor,
                style = MaterialTheme.typography.labelLarge.copy(
                    fontWeight = if (selected) FontWeight.ExtraBold else FontWeight.SemiBold
                ),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
fun MathDropVoiceBlasterDock(
    status: VoiceBlasterStatus,
    rmsLevel: Float,
    transcript: String,
    muted: Boolean,
    blastNonce: Int,
    lastBlastGolden: Boolean,
    onToggleMute: () -> Unit,
    onRestartMic: () -> Unit,
    modifier: Modifier = Modifier
) {
    val palette = LocalNumSparkPalette.current
    val isLive = !muted && (status == VoiceBlasterStatus.LISTENING || status == VoiceBlasterStatus.SPEAKING)
    val isSpeaking = !muted && status == VoiceBlasterStatus.SPEAKING
    val isRestarting = !muted && status == VoiceBlasterStatus.RESTARTING

    val targetAccent = when {
        muted -> palette.amber
        isLive -> palette.emerald
        status == VoiceBlasterStatus.UNAVAILABLE -> palette.coral
        else -> palette.sky
    }
    val accentColor by animateColorAsState(
        targetValue = targetAccent,
        animationSpec = tween(220),
        label = "voice_dock_accent"
    )

    val safeRawRms = if (rmsLevel.isFinite()) rmsLevel.coerceIn(0f, 1f) else 0f
    val smoothRms by animateFloatAsState(
        targetValue = if (isLive) safeRawRms.coerceIn(0.06f, 1f) else 0f,
        animationSpec = spring(
            dampingRatio = 0.62f,
            stiffness = 460f
        ),
        label = "voice_smooth_rms"
    )

    // Continuous organic phase + halo + sonar animations
    val infinite = rememberInfiniteTransition(label = "voice_wave_loop")
    val wavePhase by infinite.animateFloat(
        initialValue = 0f,
        targetValue = (PI * 2.0).toFloat(),
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 1900, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "voice_wave_phase"
    )
    val secondaryPhase by infinite.animateFloat(
        initialValue = 0f,
        targetValue = (PI * 2.0).toFloat(),
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 3100, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "voice_secondary_phase"
    )
    val sonarProgress by infinite.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 1750, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "voice_sonar_ring"
    )
    val livePulse by infinite.animateFloat(
        initialValue = 0.35f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 900, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "voice_live_dot_pulse"
    )
    val restartSpin by infinite.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 950, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "voice_restart_spin"
    )

    // Shockwave burst animation whenever a spoken answer blasts a falling block
    val blastWave = remember { Animatable(1f) }
    val blastPop = remember { Animatable(1f) }
    LaunchedEffect(blastNonce) {
        if (blastNonce > 0) {
            blastWave.snapTo(0f)
            blastWave.animateTo(
                targetValue = 1f,
                animationSpec = tween(durationMillis = 480, easing = FastOutSlowInEasing)
            )
        }
    }
    LaunchedEffect(blastNonce) {
        if (blastNonce > 0) {
            blastPop.snapTo(1.18f)
            blastPop.animateTo(
                targetValue = 1f,
                animationSpec = spring(
                    dampingRatio = Spring.DampingRatioMediumBouncy,
                    stiffness = Spring.StiffnessMedium
                )
            )
        }
    }

    val blastColor = if (lastBlastGolden) palette.amber else palette.emerald
    val activeBlastAlpha = (1f - blastWave.value).coerceIn(0f, 1f)

    val statusText = when {
        muted -> "Mic muted · Tap to resume"
        isSpeaking -> "Hearing speech locally..."
        isLive -> "Listening locally · Say an answer"
        isRestarting -> "Reconnecting speech engine..."
        status == VoiceBlasterStatus.UNAVAILABLE -> "Offline speech unavailable"
        else -> "Voice standby"
    }

    val borderColor = if (activeBlastAlpha > 0.05f) {
        blastColor.copy(alpha = (0.65f + activeBlastAlpha * 0.35f).coerceIn(0f, 1f))
    } else {
        accentColor.copy(alpha = if (isLive) 0.85f else 0.45f)
    }

    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(22.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(if (activeBlastAlpha > 0.05f) 2.dp else 1.5.dp, borderColor)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 14.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            // Top bar: Verified On-Device privacy badge with live breathing indicator + Status
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Surface(
                    shape = RoundedCornerShape(50),
                    color = palette.emeraldSoft
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 9.dp, vertical = 4.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(5.dp)
                    ) {
                        Box(
                            modifier = Modifier.size(10.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            if (isLive) {
                                Box(
                                    modifier = Modifier
                                        .size(10.dp)
                                        .graphicsLayer {
                                            val s = 0.75f + livePulse * 0.55f
                                            scaleX = s
                                            scaleY = s
                                            alpha = (1.15f - livePulse) * 0.65f
                                        }
                                        .clip(CircleShape)
                                        .background(palette.emerald)
                                )
                            }
                            Box(
                                modifier = Modifier
                                    .size(6.dp)
                                    .clip(CircleShape)
                                    .background(accentColor)
                            )
                        }
                        Icon(
                            imageVector = Icons.Rounded.VerifiedUser,
                            contentDescription = "On-device offline speech processing",
                            tint = palette.emeraldDeep,
                            modifier = Modifier.size(13.dp)
                        )
                        Text(
                            text = "ON-DEVICE · OFFLINE",
                            color = palette.emeraldDeep,
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontFamily = JetBrainsMonoFontFamily,
                                fontWeight = FontWeight.ExtraBold,
                                letterSpacing = 0.4.sp
                            )
                        )
                    }
                }
                Text(
                    text = statusText,
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.padding(start = 8.dp)
                )
            }

            // Center animated voice visualizer + floating heard transcript
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f)
                    .padding(vertical = 10.dp),
                shape = RoundedCornerShape(18.dp),
                color = palette.subtleSurface
            ) {
                Box(modifier = Modifier.fillMaxSize()) {
                    // Ambient aura + fluid layered ribbons + 17-bar organic equalizer + blast shockwaves
                    Canvas(modifier = Modifier.fillMaxSize()) {
                        val w = size.width
                        val h = size.height
                        if (w <= 0f || h <= 0f) return@Canvas

                        val vizCenterY = h * 0.40f
                        val center = Offset(w * 0.5f, vizCenterY)
                        val energy = if (isLive) {
                            (0.22f + smoothRms * 0.78f + if (isSpeaking) 0.14f else 0f).coerceIn(0.18f, 1.15f)
                        } else if (isRestarting) {
                            0.20f
                        } else {
                            0.04f
                        }

                        // 1. Soft breathing radial glow behind the voice visualizer
                        val auraRadius = (w * 0.36f) * (0.88f + energy * 0.25f)
                        val auraColor = if (activeBlastAlpha > 0.05f) blastColor else accentColor
                        val auraAlpha = if (isLive) {
                            (0.10f + smoothRms * 0.16f + activeBlastAlpha * 0.18f).coerceIn(0f, 0.38f)
                        } else {
                            0.05f
                        }
                        drawCircle(
                            brush = Brush.radialGradient(
                                colors = listOf(auraColor.copy(alpha = auraAlpha), Color.Transparent),
                                center = center,
                                radius = auraRadius.coerceAtLeast(1f)
                            ),
                            radius = auraRadius,
                            center = center
                        )

                        // 2. Subtle sonar listening ripples when actively listening
                        if (isLive) {
                            for (ringIdx in 0..1) {
                                val p = (sonarProgress + ringIdx * 0.5f) % 1f
                                val ringRadius = (16.dp.toPx() + p * (w * 0.30f)) * (0.9f + smoothRms * 0.25f)
                                val ringAlpha = (1f - p) * (if (isSpeaking) 0.26f else 0.14f)
                                drawCircle(
                                    color = accentColor.copy(alpha = ringAlpha.coerceIn(0f, 0.35f)),
                                    radius = ringRadius,
                                    center = center,
                                    style = Stroke(width = (1.8f - p * 0.9f).coerceAtLeast(0.6f).dp.toPx())
                                )
                            }
                        }

                        // 3. Two translucent flowing sine ribbons gliding behind the equalizer bars
                        val waveInset = w * 0.08f
                        val waveSpan = w - waveInset * 2f
                        val maxWaveAmp = h * 0.18f
                        if (isLive || isRestarting) {
                            for (layer in 0..1) {
                                val path = Path()
                                val steps = 36
                                val phaseShift = if (layer == 0) wavePhase else -secondaryPhase * 1.2f
                                val freq = if (layer == 0) 2.2f else 3.1f
                                val amp = maxWaveAmp * energy * (if (layer == 0) 0.72f else 0.45f)
                                for (s in 0..steps) {
                                    val t = s / steps.toFloat()
                                    val x = waveInset + t * waveSpan
                                    // Hann-style envelope tapers smoothly to 0 at edges
                                    val envelope = sin(t * PI).toFloat()
                                    val y = vizCenterY + sin(t * PI * freq + phaseShift).toFloat() * amp * envelope
                                    if (s == 0) path.moveTo(x, y) else path.lineTo(x, y)
                                }
                                val ribbonColor = if (layer == 0) accentColor else palette.sky
                                drawPath(
                                    path = path,
                                    color = ribbonColor.copy(alpha = (if (layer == 0) 0.22f else 0.14f) * (0.5f + energy * 0.5f)),
                                    style = Stroke(
                                        width = (if (layer == 0) 2.2.dp else 1.5.dp).toPx(),
                                        cap = StrokeCap.Round
                                    )
                                )
                            }
                        }

                        // 4. 17-bar organic wave-modulated equalizer
                        val bars = 17
                        val barAreaW = (w * 0.74f).coerceAtMost(216.dp.toPx())
                        val gap = 4.dp.toPx()
                        val barW = ((barAreaW - gap * (bars - 1)) / bars).coerceAtLeast(3.dp.toPx())
                        val startX = (w - barAreaW) / 2f
                        val maxBarH = h * 0.44f
                        val inactiveColor = palette.border
                        val barBrush = Brush.verticalGradient(
                            colors = listOf(
                                if (activeBlastAlpha > 0.12f) blastColor else accentColor,
                                if (isLive) palette.sky else accentColor.copy(alpha = 0.7f)
                            ),
                            startY = vizCenterY - maxBarH / 2f,
                            endY = vizCenterY + maxBarH / 2f
                        )

                        for (i in 0 until bars) {
                            val norm = i / (bars - 1).toFloat() // 0..1
                            val centerBell = sin(norm * PI).toFloat().coerceIn(0.18f, 1f)
                            val hFrac = when {
                                isLive -> {
                                    val travelWave = 0.5f + 0.5f * sin(wavePhase * 1.6f + i * 0.58f)
                                    val harmonic = 0.5f + 0.5f * cos(secondaryPhase * 2.1f - i * 0.85f)
                                    val idleBreath = 0.16f + 0.22f * travelWave * centerBell
                                    val reactive = smoothRms * (0.58f + 0.42f * (travelWave * 0.65f + harmonic * 0.35f)) * centerBell
                                    val blastBoost = activeBlastAlpha * 0.35f * centerBell
                                    (idleBreath + reactive + blastBoost).coerceIn(0.14f, 1f)
                                }
                                isRestarting -> {
                                    // Smooth scanning pulse left-to-right while reconnecting
                                    val scanPos = (sonarProgress * 1.4f - 0.2f)
                                    val dist = abs(norm - scanPos)
                                    val glow = (1f - (dist * 4.5f)).coerceIn(0f, 1f)
                                    0.14f + glow * 0.45f
                                }
                                else -> 0.14f
                            }

                            val barH = (maxBarH * hFrac).coerceAtLeast(barW)
                            val x = startX + i * (barW + gap)
                            val y = vizCenterY - barH / 2f
                            if (isLive || isRestarting) {
                                drawRoundRect(
                                    brush = barBrush,
                                    topLeft = Offset(x, y),
                                    size = Size(barW, barH),
                                    cornerRadius = CornerRadius(barW / 2f, barW / 2f)
                                )
                            } else {
                                drawRoundRect(
                                    color = inactiveColor,
                                    topLeft = Offset(x, y),
                                    size = Size(barW, barH),
                                    cornerRadius = CornerRadius(barW / 2f, barW / 2f)
                                )
                            }
                        }

                        // 5. Crisp radial shockwave + sparkle burst when a spoken answer blasts a tile!
                        if (activeBlastAlpha > 0.01f) {
                            val p = blastWave.value
                            val shockR = 14.dp.toPx() + p * (w * 0.44f)
                            drawCircle(
                                color = blastColor.copy(alpha = activeBlastAlpha * 0.65f),
                                radius = shockR,
                                center = center,
                                style = Stroke(width = (3.5f * activeBlastAlpha).coerceAtLeast(0.8f).dp.toPx())
                            )
                            val sparkleCount = 8
                            for (k in 0 until sparkleCount) {
                                val angle = (k / sparkleCount.toFloat()) * (PI * 2.0) + p * 0.45
                                val dist = 18.dp.toPx() + p * (w * 0.34f)
                                val sx = center.x + (cos(angle) * dist).toFloat()
                                val sy = center.y + (sin(angle) * dist * 0.52f).toFloat()
                                drawCircle(
                                    color = blastColor.copy(alpha = activeBlastAlpha * 0.9f),
                                    radius = (3.5f * activeBlastAlpha).coerceAtLeast(1f).dp.toPx(),
                                    center = Offset(sx, sy)
                                )
                            }
                        }
                    }

                    // Bottom-docked animated transcript readout inside the visualizer card
                    Row(
                        modifier = Modifier
                            .align(Alignment.BottomCenter)
                            .fillMaxWidth()
                            .padding(horizontal = 14.dp, vertical = 10.dp)
                            .graphicsLayer {
                                scaleX = blastPop.value
                                scaleY = blastPop.value
                            },
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.Center
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.GraphicEq,
                            contentDescription = null,
                            tint = if (transcript.isNotBlank()) palette.emeraldDeep else MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.5f),
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(Modifier.width(6.dp))
                        AnimatedContent(
                            targetState = transcript,
                            transitionSpec = {
                                (fadeIn(tween(140)) + slideInVertically(tween(160)) { it / 3 } + scaleIn(tween(160), initialScale = 0.92f))
                                    .togetherWith(fadeOut(tween(110)) + slideOutVertically(tween(120)) { -it / 4 })
                            },
                            label = "voice_transcript_anim"
                        ) { heard ->
                            Text(
                                text = if (heard.isBlank()) "Say e.g. \"42\" or \"seven\"" else "\"$heard\"",
                                style = MaterialTheme.typography.titleMedium.copy(
                                    fontFamily = JetBrainsMonoFontFamily,
                                    fontWeight = if (heard.isBlank()) FontWeight.Medium else FontWeight.ExtraBold,
                                    fontSize = if (heard.isBlank()) 14.5.sp else 21.sp
                                ),
                                color = if (heard.isBlank()) {
                                    MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.7f)
                                } else {
                                    MaterialTheme.colorScheme.onSurface
                                },
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                }
            }

            // Bottom tactile action controls (48dp accessible pills) + hands-free hint
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Surface(
                        modifier = Modifier
                            .weight(1f)
                            .defaultMinSize(minHeight = 48.dp)
                            .clip(RoundedCornerShape(14.dp))
                            .clickable(onClick = onToggleMute)
                            .testTag("math_drop_voice_mute_btn"),
                        shape = RoundedCornerShape(14.dp),
                        color = if (muted) palette.amberSoft else palette.emeraldSoft
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.Center
                        ) {
                            Icon(
                                imageVector = if (muted) Icons.Rounded.MicOff else Icons.Rounded.Mic,
                                contentDescription = if (muted) "Unmute microphone" else "Mute microphone",
                                tint = if (muted) palette.amberDeep else palette.emeraldDeep,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(Modifier.width(6.dp))
                            Text(
                                text = if (muted) "Resume Mic" else "Mute Mic",
                                color = if (muted) palette.amberDeep else palette.emeraldDeep,
                                style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                                maxLines = 1
                            )
                        }
                    }

                    Surface(
                        modifier = Modifier
                            .weight(1f)
                            .defaultMinSize(minHeight = 48.dp)
                            .clip(RoundedCornerShape(14.dp))
                            .clickable(onClick = onRestartMic)
                            .testTag("math_drop_voice_restart_btn"),
                        shape = RoundedCornerShape(14.dp),
                        color = palette.subtleSurface
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.Center
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Refresh,
                                contentDescription = "Restart speech recognizer",
                                tint = MaterialTheme.colorScheme.onSurface,
                                modifier = Modifier
                                    .size(18.dp)
                                    .graphicsLayer {
                                        rotationZ = if (isRestarting) restartSpin else 0f
                                    }
                            )
                            Spacer(Modifier.width(6.dp))
                            Text(
                                text = "Restart Mic",
                                color = MaterialTheme.colorScheme.onSurface,
                                style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                                maxLines = 1
                            )
                        }
                    }
                }

                Text(
                    text = "Voice-paced speed · Say answers aloud or say \"pause\" anytime.",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    textAlign = TextAlign.Center,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        }
    }
}
