package com.example.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.foundation.BorderStroke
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.VolumeOff
import androidx.compose.material.icons.automirrored.rounded.VolumeUp
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.EmojiEvents
import androidx.compose.material.icons.rounded.MusicNote
import androidx.compose.material.icons.rounded.MusicOff
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Vibration
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.audio.SoundEffectEngine
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.ui.theme.LocalNumSparkPalette
import com.example.ui.theme.NunitoFontFamily

/**
 * Crisp 2026 Frosted Pause & Quick-Settings Overlay shared across all NavyMaths games and sprints.
 */
@Composable
fun GamePauseOverlay(
    visible: Boolean,
    gameTitle: String,
    score: Int,
    highScore: Int,
    mascotId: String,
    hatId: String,
    colorId: String,
    fxId: String,
    soundEnabled: Boolean,
    hapticsEnabled: Boolean,
    onToggleSound: () -> Unit,
    onToggleHaptics: () -> Unit,
    onResume: () -> Unit,
    onRestart: () -> Unit,
    onQuit: () -> Unit,
    musicEnabled: Boolean = true,
    onToggleMusic: (() -> Unit)? = null
) {
    val palette = LocalNumSparkPalette.current
    AnimatedVisibility(
        visible = visible,
        enter = fadeIn() + scaleIn(initialScale = 0.94f),
        exit = fadeOut() + scaleOut(targetScale = 0.96f)
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Color(0xCC060C1A))
                .clickable(
                    interactionSource = remember { MutableInteractionSource() },
                    indication = null,
                    onClick = {} // swallow background clicks
                ),
            contentAlignment = Alignment.Center
        ) {
            Surface(
                modifier = Modifier
                    .padding(horizontal = 24.dp)
                    .fillMaxWidth()
                    .widthIn(max = 420.dp)
                    .testTag("pause_overlay"),
                shape = RoundedCornerShape(28.dp),
                color = MaterialTheme.colorScheme.surface,
                border = BorderStroke(1.2.dp, palette.border),
                shadowElevation = 12.dp
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(22.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    MascotAvatar2D(
                        mascotId = mascotId,
                        mood = PipMood.IDLE,
                        hatId = hatId,
                        colorId = colorId,
                        fxId = fxId,
                        size = 82.dp
                    )
                    Spacer(Modifier.height(6.dp))
                    Text(
                        text = "Paused",
                        style = MaterialTheme.typography.headlineMedium.copy(
                            fontFamily = NunitoFontFamily,
                            fontWeight = FontWeight.ExtraBold
                        ),
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = gameTitle,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )

                    Spacer(Modifier.height(14.dp))

                    // Score vs High Score strip
                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = palette.subtleSurface,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 12.dp, horizontal = 16.dp),
                            horizontalArrangement = Arrangement.SpaceEvenly,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Text("CURRENT", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                Text(
                                    text = "$score",
                                    color = palette.emeraldDeep,
                                    style = MaterialTheme.typography.titleLarge.copy(
                                        fontFamily = JetBrainsMonoFontFamily,
                                        fontWeight = FontWeight.Bold
                                    )
                                )
                            }
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Text("HIGH SCORE", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                Text(
                                    text = "${maxOf(score, highScore)}",
                                    color = palette.amberDeep,
                                    style = MaterialTheme.typography.titleLarge.copy(
                                        fontFamily = JetBrainsMonoFontFamily,
                                        fontWeight = FontWeight.Bold
                                    )
                                )
                            }
                        }
                    }

                    Spacer(Modifier.height(14.dp))

                    // Quick Music, SFX & Haptics Toggles
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        if (onToggleMusic != null) {
                            Surface(
                                onClick = onToggleMusic,
                                modifier = Modifier
                                    .weight(1f)
                                    .height(48.dp)
                                    .testTag("pause_toggle_music"),
                                shape = RoundedCornerShape(14.dp),
                                color = if (musicEnabled) palette.emeraldSoft else palette.subtleSurface,
                                border = BorderStroke(1.dp, if (musicEnabled) palette.emerald.copy(alpha = 0.45f) else palette.border)
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.Center
                                ) {
                                    Icon(
                                        imageVector = if (musicEnabled) Icons.Rounded.MusicNote else Icons.Rounded.MusicOff,
                                        contentDescription = "Toggle music",
                                        tint = if (musicEnabled) palette.emerald else MaterialTheme.colorScheme.onSurfaceVariant,
                                        modifier = Modifier.size(17.dp)
                                    )
                                    Spacer(Modifier.width(4.dp))
                                    Text(
                                        text = if (musicEnabled) "Music" else "Off",
                                        color = if (musicEnabled) palette.emeraldDeep else MaterialTheme.colorScheme.onSurfaceVariant,
                                        style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                                        maxLines = 1
                                    )
                                }
                            }
                        }

                        Surface(
                            onClick = {
                                onToggleSound()
                            },
                            modifier = Modifier
                                .weight(1f)
                                .height(48.dp)
                                .testTag("pause_toggle_sound"),
                            shape = RoundedCornerShape(14.dp),
                            color = if (soundEnabled) palette.skySoft else palette.subtleSurface,
                            border = BorderStroke(1.dp, if (soundEnabled) palette.sky.copy(alpha = 0.45f) else palette.border)
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.Center
                            ) {
                                Icon(
                                    imageVector = if (soundEnabled) Icons.AutoMirrored.Rounded.VolumeUp else Icons.AutoMirrored.Rounded.VolumeOff,
                                    contentDescription = "Toggle sound",
                                    tint = if (soundEnabled) palette.sky else MaterialTheme.colorScheme.onSurfaceVariant,
                                    modifier = Modifier.size(17.dp)
                                )
                                Spacer(Modifier.width(4.dp))
                                Text(
                                    text = if (soundEnabled) "SFX" else "Muted",
                                    color = if (soundEnabled) palette.skyDeep else MaterialTheme.colorScheme.onSurfaceVariant,
                                    style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                                    maxLines = 1
                                )
                            }
                        }

                        Surface(
                            onClick = onToggleHaptics,
                            modifier = Modifier
                                .weight(1f)
                                .height(48.dp)
                                .testTag("pause_toggle_haptics"),
                            shape = RoundedCornerShape(14.dp),
                            color = if (hapticsEnabled) palette.indigoSoft else palette.subtleSurface,
                            border = BorderStroke(1.dp, if (hapticsEnabled) palette.indigo.copy(alpha = 0.45f) else palette.border)
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Vibration,
                                    contentDescription = "Toggle haptics",
                                    tint = if (hapticsEnabled) palette.indigo else MaterialTheme.colorScheme.onSurfaceVariant,
                                    modifier = Modifier.size(17.dp)
                                )
                                Spacer(Modifier.width(4.dp))
                                Text(
                                    text = if (hapticsEnabled) "Haptics" else "Off",
                                    color = if (hapticsEnabled) palette.indigoDeep else MaterialTheme.colorScheme.onSurfaceVariant,
                                    style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                                    maxLines = 1
                                )
                            }
                        }
                    }

                    Spacer(Modifier.height(18.dp))

                    ChunkyButton(
                        text = "Resume",
                        leadingIcon = Icons.Rounded.PlayArrow,
                        height = 50.dp,
                        testTag = "pause_resume_button",
                        onClick = {
                            SoundEffectEngine.playResume()
                            onResume()
                        },
                        modifier = Modifier.fillMaxWidth()
                    )

                    Spacer(Modifier.height(10.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Surface(
                            onClick = {
                                SoundEffectEngine.playTap()
                                onRestart()
                            },
                            modifier = Modifier
                                .weight(1f)
                                .height(48.dp)
                                .testTag("pause_restart_button"),
                            shape = RoundedCornerShape(14.dp),
                            color = palette.subtleSurface
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.Center
                            ) {
                                Icon(Icons.Rounded.Refresh, null, tint = MaterialTheme.colorScheme.onSurface, modifier = Modifier.size(18.dp))
                                Spacer(Modifier.width(5.dp))
                                Text("Restart", style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold))
                            }
                        }
                        Surface(
                            onClick = {
                                SoundEffectEngine.playTap()
                                onQuit()
                            },
                            modifier = Modifier
                                .weight(1f)
                                .height(48.dp)
                                .testTag("pause_quit_button"),
                            shape = RoundedCornerShape(14.dp),
                            color = palette.coralSoft
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.Center
                            ) {
                                Icon(Icons.Rounded.Close, null, tint = palette.coralDeep, modifier = Modifier.size(18.dp))
                                Spacer(Modifier.width(5.dp))
                                Text("Quit", color = palette.coralDeep, style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold))
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun PausePillButton(
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val palette = LocalNumSparkPalette.current
    Surface(
        onClick = {
            SoundEffectEngine.playPause()
            onClick()
        },
        modifier = modifier
            .size(48.dp)
            .testTag("game_pause_button"),
        shape = CircleShape,
        color = palette.subtleSurface,
        border = BorderStroke(1.dp, palette.border)
    ) {
        Box(contentAlignment = Alignment.Center) {
            Icon(
                imageVector = Icons.Rounded.Pause,
                contentDescription = "Pause game",
                tint = MaterialTheme.colorScheme.onSurface,
                modifier = Modifier.size(20.dp)
            )
        }
    }
}

@Composable
fun HighScorePill(
    score: Int,
    highScore: Int,
    modifier: Modifier = Modifier
) {
    val palette = LocalNumSparkPalette.current
    val isNewBest = score > 0 && score > highScore
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(12.dp),
        color = if (isNewBest) palette.amberSoft else palette.subtleSurface,
        border = BorderStroke(1.dp, if (isNewBest) palette.amber.copy(alpha = 0.6f) else palette.border)
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 9.dp, vertical = 5.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Icon(
                imageVector = Icons.Rounded.EmojiEvents,
                contentDescription = null,
                tint = if (isNewBest) palette.amber else MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.size(14.dp)
            )
            Text(
                text = if (isNewBest) "NEW BEST" else "HI ${maxOf(score, highScore)}",
                color = if (isNewBest) palette.amberDeep else MaterialTheme.colorScheme.onSurfaceVariant,
                style = MaterialTheme.typography.labelSmall.copy(
                    fontFamily = JetBrainsMonoFontFamily,
                    fontWeight = FontWeight.ExtraBold,
                    fontSize = 10.5.sp
                ),
                maxLines = 1,
                textAlign = TextAlign.Center
            )
        }
    }
}

/**
 * Automatically triggers [onPause] when the app moves to the background (e.g., incoming call or
 * switching apps) so active timers and survival hearts never unfairly expire while away.
 */
@Composable
fun AutoPauseOnBackground(
    enabled: Boolean,
    onPause: () -> Unit
) {
    val lifecycleOwner = LocalLifecycleOwner.current
    val currentEnabled by rememberUpdatedState(enabled)
    val currentOnPause by rememberUpdatedState(onPause)

    DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_PAUSE && currentEnabled) {
                currentOnPause()
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose {
            lifecycleOwner.lifecycle.removeObserver(observer)
        }
    }
}
