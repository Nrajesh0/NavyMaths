package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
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
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.automirrored.rounded.MenuBook
import androidx.compose.material.icons.rounded.AcUnit
import androidx.compose.material.icons.rounded.Bolt
import androidx.compose.material.icons.rounded.Cancel
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.EmojiEvents
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.FavoriteBorder
import androidx.compose.material.icons.rounded.Lightbulb
import androidx.compose.material.icons.rounded.LocalFireDepartment
import androidx.compose.material.icons.rounded.MonetizationOn
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material.icons.rounded.StarOutline
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import com.example.util.ShareResultHelper
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.audio.SoundEffectEngine
import com.example.data.model.GameCatalog
import com.example.data.model.GameMode
import com.example.data.model.QuestCampaignCatalog
import com.example.data.model.QuestNode
import com.example.data.model.QuestTipKind
import com.example.data.model.SessionSummaryResult
import com.example.ui.components.AutoPauseOnBackground
import com.example.ui.components.ChunkyButton
import com.example.ui.components.CleanCard
import com.example.ui.components.CleanSpeedNumpad
import com.example.ui.components.ConfettiBurstOverlay
import com.example.ui.components.GamePauseOverlay
import com.example.ui.components.HighScorePill
import com.example.ui.components.MascotAvatar2D
import com.example.ui.components.PausePillButton
import com.example.ui.components.PipMood
import com.example.ui.components.rememberIsLifecycleStarted
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.ui.theme.LocalNumSparkPalette
import com.example.viewmodel.FeedbackFlash
import com.example.viewmodel.GameSessionUiState
import com.example.viewmodel.GameSessionViewModel
import kotlinx.coroutines.delay
import java.util.Locale
import kotlin.math.roundToInt

@Composable
fun GamePlayScreen(
    viewModel: GameSessionViewModel,
    highScore: Int,
    soundEnabled: Boolean,
    hapticsEnabled: Boolean,
    equippedMascotId: String,
    equippedHatId: String,
    equippedColorId: String,
    equippedFxId: String,
    onToggleSound: () -> Unit,
    onToggleHaptics: () -> Unit,
    onExit: () -> Unit,
    onPlayAgain: () -> Unit,
    onNextQuestStage: ((QuestNode) -> Unit)? = null
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val palette = LocalNumSparkPalette.current
    var mascotTrickNonce by remember { mutableIntStateOf(0) }

    BackHandler {
        if (state.isFinished) {
            onExit()
        } else {
            val nextPause = !state.isPaused
            if (nextPause) SoundEffectEngine.playPause() else SoundEffectEngine.playResume()
            viewModel.setPaused(nextPause)
        }
    }

    AutoPauseOnBackground(enabled = !state.isFinished && !state.isPaused) {
        viewModel.setPaused(true)
    }

    val summary = state.summary
    if (state.isFinished && summary != null) {
        SessionSummaryView(
            summary = summary,
            equippedMascotId = equippedMascotId,
            equippedHatId = equippedHatId,
            equippedColorId = equippedColorId,
            equippedFxId = equippedFxId,
            onPlayAgain = onPlayAgain,
            onNextQuestStage = onNextQuestStage,
            onDone = onExit
        )
        return
    }

    val shakeX = remember { Animatable(0f) }
    LaunchedEffect(state.feedbackNonce) {
        if (state.feedbackFlash == FeedbackFlash.WRONG || state.feedbackFlash == FeedbackFlash.RETRY) {
            shakeX.snapTo(0f)
            val pattern = if (state.feedbackFlash == FeedbackFlash.RETRY) {
                listOf(-9f, 9f, -5f, 5f, 0f)
            } else {
                listOf(-13f, 13f, -9f, 9f, -4f, 0f)
            }
            for (dx in pattern) {
                shakeX.animateTo(dx, tween(32))
            }
        }
    }

    val stageBorder by animateColorAsState(
        targetValue = when {
            state.feedbackFlash == FeedbackFlash.WRONG -> palette.coral
            state.feedbackFlash == FeedbackFlash.RETRY -> palette.amber
            state.isFeverMode -> palette.amber.copy(alpha = 0.72f)
            state.feedbackFlash == FeedbackFlash.CORRECT -> palette.success.copy(alpha = 0.72f)
            else -> palette.border
        },
        animationSpec = tween(180),
        label = "stage_border"
    )

    val ambientGlowColor by animateColorAsState(
        targetValue = when {
            state.feedbackFlash == FeedbackFlash.WRONG -> palette.coral.copy(alpha = if (palette.isDark) 0.16f else 0.08f)
            state.feedbackFlash == FeedbackFlash.RETRY -> palette.amber.copy(alpha = if (palette.isDark) 0.15f else 0.08f)
            state.isFeverMode -> palette.amber.copy(alpha = if (palette.isDark) 0.18f else 0.10f)
            state.feedbackFlash == FeedbackFlash.CORRECT -> palette.success.copy(alpha = if (palette.isDark) 0.16f else 0.09f)
            else -> palette.emerald.copy(alpha = if (palette.isDark) 0.12f else 0.05f)
        },
        animationSpec = tween(280),
        label = "ambient_glow"
    )

    val underlineColor by animateColorAsState(
        targetValue = when {
            state.feedbackFlash == FeedbackFlash.WRONG -> palette.coral
            state.feedbackFlash == FeedbackFlash.RETRY -> palette.amber
            state.typedInput.isNotEmpty() -> palette.emerald
            else -> palette.border
        },
        animationSpec = tween(150),
        label = "underline_col"
    )

    val mascotMood = when {
        state.feedbackFlash == FeedbackFlash.WRONG -> PipMood.OOPS
        state.feedbackFlash == FeedbackFlash.RETRY -> PipMood.OOPS
        state.isFeverMode -> PipMood.FEVER
        state.feedbackFlash == FeedbackFlash.CORRECT -> PipMood.CHEER
        state.mode == GameMode.BOT_DUEL -> PipMood.FOCUSED
        else -> PipMood.IDLE
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        // Subtle 2026 radial ambient focus backdrop
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(380.dp)
                .align(Alignment.TopCenter)
                .background(
                    Brush.verticalGradient(
                        colors = listOf(ambientGlowColor, Color.Transparent)
                    )
                )
        )

        Column(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 580.dp)
                .align(Alignment.Center)
                .statusBarsPadding()
                .navigationBarsPadding()
                .padding(horizontal = 16.dp, vertical = 8.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // 1. Sleek Minimal Focus HUD with Pause & High Score
            MinimalGameTopBar(
                state = state,
                highScore = highScore,
                onPause = { viewModel.setPaused(true) },
                onToggleAutoSubmit = viewModel::toggleAutoSubmitInSession
            )

            Spacer(Modifier.height(8.dp))

            // 2. Razor-clean Progress / Bot Tug-of-War Strip
            MinimalModeStrip(state = state)

            Spacer(Modifier.height(12.dp))

            // 3. Modern 2026 Elevated Focus Stage Card
            Surface(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .graphicsLayer { translationX = shakeX.value * density },
                shape = RoundedCornerShape(28.dp),
                color = MaterialTheme.colorScheme.surface,
                border = BorderStroke(if (state.isFeverMode) 1.6.dp else 1.2.dp, stageBorder),
                shadowElevation = if (palette.isDark) 0.dp else 2.dp
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(horizontal = 18.dp, vertical = 14.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.SpaceBetween
                ) {
                    // Stage Top Strip: Operation Tag · 3-Try Dots · Score + Streak
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Surface(
                                shape = RoundedCornerShape(10.dp),
                                color = palette.subtleSurface
                            ) {
                                Text(
                                    text = state.currentQuestion.tag.uppercase(Locale.US),
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    style = MaterialTheme.typography.labelSmall.copy(
                                        fontWeight = FontWeight.ExtraBold,
                                        letterSpacing = 0.7.sp,
                                        fontSize = 10.sp
                                    ),
                                    modifier = Modifier.padding(horizontal = 9.dp, vertical = 4.dp)
                                )
                            }
                            if (state.currentQuestion.isReview) {
                                Surface(
                                    shape = RoundedCornerShape(10.dp),
                                    color = palette.amberSoft
                                ) {
                                    Text(
                                        text = "REVIEW",
                                        color = palette.amberDeep,
                                        style = MaterialTheme.typography.labelSmall.copy(
                                            fontWeight = FontWeight.ExtraBold,
                                            letterSpacing = 0.7.sp,
                                            fontSize = 10.sp
                                        ),
                                        modifier = Modifier.padding(horizontal = 7.dp, vertical = 4.dp)
                                    )
                                }
                            }
                        }

                        // 3-Chance Visual Try Dots
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(5.dp),
                            modifier = Modifier.testTag("tries_indicator")
                        ) {
                            repeat(3) { idx ->
                                val active = idx < state.triesRemaining
                                val dotScale by animateFloatAsState(
                                    targetValue = if (active) 1f else 0.7f,
                                    animationSpec = spring(stiffness = Spring.StiffnessMedium),
                                    label = "try_dot_$idx"
                                )
                                Box(
                                    modifier = Modifier
                                        .size(8.dp)
                                        .scale(dotScale)
                                        .clip(CircleShape)
                                        .background(
                                            when {
                                                active && state.triesRemaining == 1 -> palette.coral
                                                active && state.triesRemaining == 2 -> palette.amber
                                                active -> palette.emerald
                                                else -> palette.border
                                            }
                                        )
                                )
                            }
                        }

                        Row(
                            horizontalArrangement = Arrangement.spacedBy(5.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            if (state.currentCombo >= 3) {
                                Surface(shape = RoundedCornerShape(10.dp), color = palette.amberSoft) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 7.dp, vertical = 3.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Icon(
                                            Icons.Rounded.LocalFireDepartment,
                                            contentDescription = null,
                                            tint = palette.amber,
                                            modifier = Modifier.size(13.dp)
                                        )
                                        Text(
                                            text = "${state.currentCombo}×",
                                            color = palette.amberDeep,
                                            style = MaterialTheme.typography.labelSmall.copy(
                                                fontFamily = JetBrainsMonoFontFamily,
                                                fontWeight = FontWeight.Bold
                                            )
                                        )
                                    }
                                }
                            }
                            Surface(shape = RoundedCornerShape(10.dp), color = palette.emeraldSoft) {
                                Text(
                                    text = "${state.score}",
                                    color = palette.emeraldDeep,
                                    style = MaterialTheme.typography.labelMedium.copy(
                                        fontFamily = JetBrainsMonoFontFamily,
                                        fontWeight = FontWeight.Bold
                                    ),
                                    modifier = Modifier.padding(horizontal = 9.dp, vertical = 3.dp)
                                )
                            }
                        }
                    }

                    // Centerpiece: Crisp Equation + Modern Inline Glowing Answer Slot
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        AnimatedContent(
                            targetState = state.currentQuestion,
                            transitionSpec = {
                                (slideInVertically(tween(140)) { it / 3 } + fadeIn(tween(120)))
                                    .togetherWith(slideOutVertically(tween(100)) { -it / 3 } + fadeOut(tween(80)))
                            },
                            label = "eq_swap"
                        ) { q ->
                            Text(
                                text = q.expression,
                                color = MaterialTheme.colorScheme.onSurface,
                                textAlign = TextAlign.Center,
                                style = MaterialTheme.typography.displayLarge.copy(
                                    fontFamily = JetBrainsMonoFontFamily,
                                    fontSize = if (q.expression.length >= 10) 38.sp else 48.sp,
                                    fontWeight = FontWeight.Bold,
                                    letterSpacing = (-1.2).sp
                                ),
                                modifier = Modifier.testTag("equation_text")
                            )
                        }

                        Spacer(Modifier.height(16.dp))

                        // Sleek Inline Modern Answer Field (No clunky old box!)
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            modifier = Modifier.width(200.dp)
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.Center,
                                modifier = Modifier
                                    .height(48.dp)
                                    .testTag("answer_display")
                            ) {
                                if (state.typedInput.isNotEmpty()) {
                                    Text(
                                        text = state.typedInput,
                                        color = MaterialTheme.colorScheme.onSurface,
                                        style = MaterialTheme.typography.displayMedium.copy(
                                            fontFamily = JetBrainsMonoFontFamily,
                                            fontSize = 36.sp,
                                            fontWeight = FontWeight.Bold,
                                            letterSpacing = 1.5.sp
                                        )
                                    )
                                }
                                // Isolated pulsing focus caret (zero parent recompositions!)
                                PulsingAnswerCaret(
                                    color = underlineColor,
                                    modifier = Modifier.padding(start = if (state.typedInput.isEmpty()) 0.dp else 3.dp)
                                )
                            }
                            Spacer(Modifier.height(4.dp))
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(3.dp)
                                    .clip(RoundedCornerShape(2.dp))
                                    .background(underlineColor)
                            )
                        }
                    }

                    // Bottom Coach Bar inside Stage: Active Animated Mascot + Live Reaction + Points Delta
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.Center
                    ) {
                        MascotAvatar2D(
                            mascotId = equippedMascotId,
                            mood = mascotMood,
                            hatId = equippedHatId,
                            colorId = equippedColorId,
                            fxId = equippedFxId,
                            size = 54.dp,
                            reactionNonce = state.feedbackNonce,
                            trickNonce = mascotTrickNonce,
                            modifier = Modifier.clickable(
                                interactionSource = remember { MutableInteractionSource() },
                                indication = null
                            ) {
                                mascotTrickNonce++
                                SoundEffectEngine.playMascotJoy(mascotTrickNonce, equippedMascotId)
                            }
                        )
                        Spacer(Modifier.width(10.dp))
                        Column(
                            modifier = Modifier.weight(1f, fill = false),
                            verticalArrangement = Arrangement.spacedBy(2.dp)
                        ) {
                            val statusMsg = state.tierUpBannerText
                                ?: state.lastCorrectionText
                                ?: state.pipReactionLine
                            val statusColor = when {
                                state.tierUpBannerText != null -> palette.amberDeep
                                state.feedbackFlash == FeedbackFlash.RETRY -> palette.amberDeep
                                state.lastCorrectionText != null -> palette.coral
                                else -> MaterialTheme.colorScheme.onSurfaceVariant
                            }
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Text(
                                    text = statusMsg,
                                    color = statusColor,
                                    style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.SemiBold),
                                    maxLines = 1
                                )
                                state.lastPointsText?.let { pts ->
                                    Surface(shape = RoundedCornerShape(8.dp), color = palette.emeraldSoft) {
                                        Text(
                                            text = pts,
                                            color = palette.emeraldDeep,
                                            style = MaterialTheme.typography.labelSmall.copy(
                                                fontFamily = JetBrainsMonoFontFamily,
                                                fontWeight = FontWeight.Bold
                                            ),
                                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }

            Spacer(Modifier.height(12.dp))

            // 4. Ultra-Clean Tactile Numpad
            CleanSpeedNumpad(
                onDigit = viewModel::onDigitPressed,
                onBackspace = viewModel::onBackspace,
                onClear = viewModel::onClear,
                onSubmit = viewModel::onManualSubmit,
                autoSubmitEnabled = state.autoSubmitEnabled,
                hapticsEnabled = hapticsEnabled
            )
            Spacer(Modifier.height(4.dp))
        }

        val sessionTitle = when (state.mode) {
            GameMode.DAILY_CHALLENGE -> "Daily Gauntlet · Seeded"
            GameMode.QUEST -> state.questNode?.title ?: "Quest Stage"
            GameMode.BOT_DUEL -> "vs ${state.botOpponent?.name ?: "Bot"}"
            GameMode.SURVIVAL -> "Endless Surge · ${state.difficulty.label}"
            else -> "Speed Sprint · ${state.difficulty.label}"
        }
        GamePauseOverlay(
            visible = state.isPaused && !state.isFinished,
            gameTitle = sessionTitle,
            score = state.score,
            highScore = highScore,
            mascotId = equippedMascotId,
            hatId = equippedHatId,
            colorId = equippedColorId,
            fxId = equippedFxId,
            soundEnabled = soundEnabled,
            hapticsEnabled = hapticsEnabled,
            onToggleSound = onToggleSound,
            onToggleHaptics = onToggleHaptics,
            onResume = { viewModel.setPaused(false) },
            onRestart = {
                viewModel.setPaused(false)
                onPlayAgain()
            },
            onQuit = {
                viewModel.setPaused(false)
                if (state.totalAnswered > 0) viewModel.finishEarly() else onExit()
            }
        )
    }
}

@Composable
private fun PulsingAnswerCaret(
    color: Color,
    modifier: Modifier = Modifier
) {
    val isStarted = rememberIsLifecycleStarted()
    val caretAlphaState: androidx.compose.runtime.State<Float> = if (isStarted) {
        val caretInf = rememberInfiniteTransition(label = "caret_pulse")
        caretInf.animateFloat(
            initialValue = 0.22f,
            targetValue = 1f,
            animationSpec = infiniteRepeatable(tween(550, easing = FastOutSlowInEasing), RepeatMode.Reverse),
            label = "caret_alpha"
        )
    } else {
        remember { androidx.compose.runtime.mutableFloatStateOf(1f) }
    }
    Box(
        modifier = modifier
            .width(3.dp)
            .height(30.dp)
            .graphicsLayer { alpha = caretAlphaState.value }
            .clip(RoundedCornerShape(2.dp))
            .background(color)
    )
}

@Composable
private fun MinimalGameTopBar(
    state: GameSessionUiState,
    highScore: Int,
    onPause: () -> Unit,
    onToggleAutoSubmit: () -> Unit
) {
    val palette = LocalNumSparkPalette.current
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        PausePillButton(onClick = onPause)

        if (state.mode == GameMode.SURVIVAL) {
            Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                repeat(3) { i ->
                    val alive = i < state.heartsRemaining
                    Icon(
                        imageVector = if (alive) Icons.Rounded.Favorite else Icons.Rounded.FavoriteBorder,
                        contentDescription = null,
                        tint = if (alive) palette.coral else palette.border,
                        modifier = Modifier.size(24.dp)
                    )
                }
            }
        } else {
            val mins = state.remainingSeconds / 60
            val secs = state.remainingSeconds % 60
            val urgent = state.remainingSeconds <= 10
            Surface(
                shape = RoundedCornerShape(50),
                color = if (urgent) palette.coralSoft else MaterialTheme.colorScheme.surface,
                border = BorderStroke(1.dp, if (urgent) palette.coral else palette.border)
            ) {
                Text(
                    text = String.format(Locale.US, "%d:%02d", mins, secs),
                    color = if (urgent) palette.coral else MaterialTheme.colorScheme.onSurface,
                    style = MaterialTheme.typography.titleMedium.copy(
                        fontFamily = JetBrainsMonoFontFamily,
                        fontWeight = FontWeight.Bold
                    ),
                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 6.dp)
                )
            }
        }

        Row(
            horizontalArrangement = Arrangement.spacedBy(6.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            HighScorePill(score = state.score, highScore = highScore)
            Surface(
                onClick = onToggleAutoSubmit,
                shape = RoundedCornerShape(50),
                color = if (state.autoSubmitEnabled) palette.emeraldSoft else palette.subtleSurface,
                modifier = Modifier.testTag("toggle_auto_submit_hud")
            ) {
                Text(
                    text = if (state.autoSubmitEnabled) "Auto" else "Manual",
                    color = if (state.autoSubmitEnabled) palette.emeraldDeep else MaterialTheme.colorScheme.onSurfaceVariant,
                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                    modifier = Modifier.padding(horizontal = 9.dp, vertical = 5.dp)
                )
            }
        }
    }
}

@Composable
private fun MinimalModeStrip(state: GameSessionUiState) {
    val palette = LocalNumSparkPalette.current
    Column(modifier = Modifier.fillMaxWidth()) {
        when (state.mode) {
            GameMode.BOT_DUEL -> {
                val bot = state.botOpponent ?: return
                val total = (state.score + state.botScore).coerceAtLeast(1)
                val playerFrac by animateFloatAsState(
                    targetValue = if (state.score == 0 && state.botScore == 0) 0.5f
                    else (state.score.toFloat() / total.toFloat()).coerceIn(0.12f, 0.88f),
                    animationSpec = spring(stiffness = Spring.StiffnessMediumLow),
                    label = "bot_split"
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = "You  ${state.score}",
                        style = MaterialTheme.typography.labelMedium.copy(
                            fontFamily = JetBrainsMonoFontFamily,
                            fontWeight = FontWeight.Bold
                        ),
                        color = palette.emeraldDeep
                    )
                    Text(
                        text = state.botStatusTicker,
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1
                    )
                    Text(
                        text = "${state.botScore}  ${bot.name}",
                        style = MaterialTheme.typography.labelMedium.copy(
                            fontFamily = JetBrainsMonoFontFamily,
                            fontWeight = FontWeight.Bold
                        ),
                        color = palette.indigo
                    )
                }
                Spacer(Modifier.height(6.dp))
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(8.dp)
                        .clip(RoundedCornerShape(50))
                        .background(palette.indigo.copy(alpha = 0.75f))
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth(playerFrac)
                            .fillMaxHeight()
                            .clip(RoundedCornerShape(50))
                            .background(palette.emerald)
                    )
                }
            }

            GameMode.QUEST -> {
                val node = state.questNode ?: return
                val liveStars = node.evaluateStars(
                    correctCount = state.correctCount,
                    accuracyPercent = state.accuracyPercent,
                    maxCombo = state.maxCombo
                )
                val targetForBar = if (liveStars >= 1) node.threeStarTarget else node.targetCorrect
                val progress by animateFloatAsState(
                    targetValue = (state.correctCount.toFloat() / targetForBar.coerceAtLeast(1).toFloat()).coerceIn(0f, 1f),
                    label = "q_bar"
                )
                val accMet = state.totalAnswered == 0 || state.accuracyPercent >= node.targetAccuracy
                val countMet = state.correctCount >= node.targetCorrect
                val comboMet = node.targetCombo <= 0 || state.maxCombo >= node.targetCombo

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Stage ${node.stageNumber} · ${node.title}",
                        style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                        color = MaterialTheme.colorScheme.onSurface,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f)
                    )
                    Spacer(Modifier.width(8.dp))
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(2.dp)
                    ) {
                        for (s in 1..3) {
                            Icon(
                                imageVector = if (s <= liveStars) Icons.Rounded.Star else Icons.Rounded.StarOutline,
                                contentDescription = if (s <= liveStars) "Star $s earned" else "Star $s pending",
                                tint = if (s <= liveStars) palette.amber else palette.border,
                                modifier = Modifier.size(16.dp)
                            )
                        }
                    }
                }
                Spacer(Modifier.height(4.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Solved ${state.correctCount}/${node.targetCorrect}",
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontFamily = JetBrainsMonoFontFamily,
                            fontWeight = FontWeight.Bold
                        ),
                        color = if (countMet) palette.successDeep else MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Text(
                        text = "Acc ${state.accuracyPercent}%/${node.targetAccuracy}%",
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontFamily = JetBrainsMonoFontFamily,
                            fontWeight = FontWeight.Bold
                        ),
                        color = if (accMet) palette.skyDeep else palette.coralDeep
                    )
                    if (node.targetCombo > 0) {
                        Text(
                            text = "Streak ${state.maxCombo}/${node.targetCombo}×",
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontFamily = JetBrainsMonoFontFamily,
                                fontWeight = FontWeight.Bold
                            ),
                            color = if (comboMet) palette.amberDeep else MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
                Spacer(Modifier.height(6.dp))
                LinearProgressIndicator(
                    progress = { progress },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(7.dp)
                        .clip(RoundedCornerShape(50)),
                    color = when {
                        liveStars >= 3 -> palette.amber
                        liveStars >= 1 -> palette.success
                        else -> palette.emerald
                    },
                    trackColor = palette.subtleSurface,
                    strokeCap = StrokeCap.Round
                )
            }

            GameMode.SURVIVAL -> {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = "Tier ${state.currentTier} · ${state.correctCount} solved",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Text(
                        text = "Streak ${state.currentCombo}",
                        style = MaterialTheme.typography.labelMedium.copy(fontFamily = JetBrainsMonoFontFamily),
                        color = palette.amberDeep
                    )
                }
                Spacer(Modifier.height(6.dp))
                LinearProgressIndicator(
                    progress = { state.survivalQuestionProgress },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(6.dp)
                        .clip(RoundedCornerShape(50)),
                    color = if (state.survivalQuestionProgress < 0.3f) palette.coral else palette.sky,
                    trackColor = palette.subtleSurface,
                    strokeCap = StrokeCap.Round
                )
            }

            GameMode.DAILY_CHALLENGE -> {
                val (nextLabel, nextTarget) = when {
                    state.score >= 2000 -> "💎 Diamond Unlocked!" to 2000
                    state.score >= 1300 -> "Next: 💎 Diamond (2000)" to 2000
                    state.score >= 750 -> "Next: 🥇 Gold (1300)" to 1300
                    state.score >= 350 -> "Next: 🥈 Silver (750)" to 750
                    else -> "Next: 🥉 Bronze (350)" to 350
                }
                val medalFrac by animateFloatAsState(
                    targetValue = (state.score.toFloat() / nextTarget.toFloat()).coerceIn(0f, 1f),
                    label = "daily_bar"
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = "Daily Gauntlet · Tier ${state.currentTier}/4",
                        style = MaterialTheme.typography.labelMedium,
                        color = palette.amberDeep
                    )
                    Text(
                        text = nextLabel,
                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                Spacer(Modifier.height(6.dp))
                LinearProgressIndicator(
                    progress = { medalFrac },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(7.dp)
                        .clip(RoundedCornerShape(50)),
                    color = palette.amber,
                    trackColor = palette.subtleSurface,
                    strokeCap = StrokeCap.Round
                )
            }

            else -> {
                val animFrac by animateFloatAsState(state.tierProgress, label = "t_bar")
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = "${state.difficulty.label} · Speed Tier ${state.currentTier}/4",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Text(
                        text = "${state.correctCount} solved",
                        style = MaterialTheme.typography.labelMedium.copy(fontFamily = JetBrainsMonoFontFamily),
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                Spacer(Modifier.height(6.dp))
                LinearProgressIndicator(
                    progress = { animFrac },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(6.dp)
                        .clip(RoundedCornerShape(50)),
                    color = if (state.currentTier >= 4) palette.amber else palette.emerald,
                    trackColor = palette.subtleSurface,
                    strokeCap = StrokeCap.Round
                )
            }
        }
    }
}

@Composable
private fun SessionSummaryView(
    summary: SessionSummaryResult,
    equippedMascotId: String,
    equippedHatId: String,
    equippedColorId: String,
    equippedFxId: String,
    onPlayAgain: () -> Unit,
    onNextQuestStage: ((QuestNode) -> Unit)? = null,
    onDone: () -> Unit
) {
    val palette = LocalNumSparkPalette.current
    val context = LocalContext.current
    val questNode = remember(summary.questNodeId) {
        if (summary.mode == GameMode.QUEST && summary.questNodeId != null) {
            GameCatalog.getQuestById(summary.questNodeId)
        } else null
    }
    val nextQuestNode = remember(summary.questNodeId) {
        if (summary.mode == GameMode.QUEST && summary.questNodeId != null) {
            QuestCampaignCatalog.nextNodeAfter(summary.questNodeId)
        } else null
    }
    val isVictory = when (summary.mode) {
        GameMode.QUEST -> summary.questCleared
        GameMode.BOT_DUEL -> summary.wonBotMatch
        else -> summary.correctCount > 0
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 560.dp)
                .align(Alignment.Center)
                .verticalScroll(rememberScrollState())
                .statusBarsPadding()
                .navigationBarsPadding()
                .padding(horizontal = 22.dp, vertical = 20.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Spacer(Modifier.height(8.dp))

            MascotAvatar2D(
                mascotId = equippedMascotId,
                mood = if (isVictory) PipMood.VICTORY else PipMood.IDLE,
                hatId = equippedHatId,
                colorId = equippedColorId,
                fxId = equippedFxId,
                size = 124.dp,
                reactionNonce = summary.score + 1
            )

            Spacer(Modifier.height(10.dp))

            val title = when {
                summary.mode == GameMode.DAILY_CHALLENGE && summary.dailyChallengeMedal != null ->
                    "${summary.dailyChallengeMedal} Medal Earned!"
                summary.mode == GameMode.DAILY_CHALLENGE -> "Daily Gauntlet Done!"
                summary.mode == GameMode.BOT_DUEL && summary.wonBotMatch -> "You beat ${summary.botName}!"
                summary.mode == GameMode.BOT_DUEL -> "${summary.botName} edged ahead"
                summary.mode == GameMode.QUEST && summary.questCleared -> "Stage cleared!"
                summary.mode == GameMode.QUEST -> "Almost there!"
                summary.isNewPersonalBest -> "New personal best!"
                else -> "Great sprint!"
            }

            Text(
                text = title,
                style = MaterialTheme.typography.displayMedium,
                color = MaterialTheme.colorScheme.onBackground,
                textAlign = TextAlign.Center
            )

            if (summary.streakFreezeUsed) {
                Spacer(Modifier.height(8.dp))
                Surface(shape = RoundedCornerShape(12.dp), color = palette.skySoft) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Icon(Icons.Rounded.AcUnit, null, tint = palette.sky, modifier = Modifier.size(16.dp))
                        Text(
                            text = "Streak Freeze saved your daily streak!",
                            color = palette.skyDeep,
                            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold)
                        )
                    }
                }
            }

            if (summary.mode == GameMode.DAILY_CHALLENGE && summary.dailyChallengeMedal != null) {
                Spacer(Modifier.height(8.dp))
                Surface(shape = RoundedCornerShape(12.dp), color = palette.amberSoft) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Icon(Icons.Rounded.EmojiEvents, null, tint = palette.amber, modifier = Modifier.size(16.dp))
                        Text(
                            text = "Today's Seeded Run · ${summary.dailyChallengeMedal}",
                            color = palette.amberDeep,
                            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.ExtraBold)
                        )
                    }
                }
            }

            if (summary.mode == GameMode.QUEST) {
                LaunchedEffect(summary.questStarsEarned) {
                    if (summary.questStarsEarned > 0) {
                        delay(420L)
                        for (star in 1..summary.questStarsEarned) {
                            SoundEffectEngine.playStarEarned(star)
                            delay(210L)
                        }
                    }
                }
                Spacer(Modifier.height(8.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    for (s in 1..3) {
                        Icon(
                            imageVector = if (s <= summary.questStarsEarned) Icons.Rounded.Star else Icons.Rounded.StarOutline,
                            contentDescription = null,
                            tint = if (s <= summary.questStarsEarned) palette.amber else palette.border,
                            modifier = Modifier.size(34.dp)
                        )
                    }
                }
                if (questNode != null) {
                    Spacer(Modifier.height(12.dp))
                    QuestGoalChecklistCard(
                        node = questNode,
                        summary = summary
                    )
                    if (!summary.questCleared && questNode.tipKind != QuestTipKind.NONE && questNode.learningTip.isNotBlank()) {
                        val isRecall = questNode.tipKind == QuestTipKind.RECALL
                        val boxBg = if (isRecall) palette.indigoSoft else palette.skySoft
                        val boxBorder = if (isRecall) palette.indigo.copy(alpha = 0.28f) else palette.sky.copy(alpha = 0.28f)
                        val accentFg = if (isRecall) palette.indigoDeep else palette.skyDeep
                        val heading = if (isRecall) "Quick Recall Review" else "Quick Shortcut · ${questNode.conceptTag}"

                        Spacer(Modifier.height(10.dp))
                        Surface(
                            shape = RoundedCornerShape(16.dp),
                            color = boxBg,
                            border = BorderStroke(1.dp, boxBorder),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("summary_quest_strategy_card")
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
                                verticalAlignment = Alignment.Top,
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Icon(
                                    imageVector = if (isRecall) Icons.AutoMirrored.Rounded.MenuBook else Icons.Rounded.Lightbulb,
                                    contentDescription = heading,
                                    tint = accentFg,
                                    modifier = Modifier.size(20.dp)
                                )
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = heading,
                                        style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.ExtraBold),
                                        color = accentFg
                                    )
                                    Spacer(Modifier.height(2.dp))
                                    Text(
                                        text = questNode.learningTip,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurface
                                    )
                                    if (questNode.exampleWalkthrough.isNotBlank()) {
                                        Spacer(Modifier.height(6.dp))
                                        Surface(
                                            shape = RoundedCornerShape(10.dp),
                                            color = MaterialTheme.colorScheme.surface.copy(alpha = 0.88f)
                                        ) {
                                            Text(
                                                text = questNode.exampleWalkthrough,
                                                style = MaterialTheme.typography.labelSmall.copy(
                                                    fontFamily = JetBrainsMonoFontFamily,
                                                    fontWeight = FontWeight.Bold
                                                ),
                                                color = accentFg,
                                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }

            if (summary.mode == GameMode.BOT_DUEL && summary.botName != null) {
                Spacer(Modifier.height(12.dp))
                CleanCard(contentPadding = PaddingValues(16.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceEvenly,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text("You", style = MaterialTheme.typography.labelMedium, color = palette.emeraldDeep)
                            Text(
                                "${summary.score}",
                                style = MaterialTheme.typography.headlineLarge.copy(fontFamily = JetBrainsMonoFontFamily),
                                color = MaterialTheme.colorScheme.onSurface
                            )
                        }
                        Text("vs", style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text(summary.botName, style = MaterialTheme.typography.labelMedium, color = palette.indigoDeep)
                            Text(
                                "${summary.botScore}",
                                style = MaterialTheme.typography.headlineLarge.copy(fontFamily = JetBrainsMonoFontFamily),
                                color = MaterialTheme.colorScheme.onSurface
                            )
                        }
                    }
                    Spacer(Modifier.height(6.dp))
                    val sign = if (summary.eloDelta >= 0) "+" else ""
                    val bountySuffix = when {
                        !summary.wonBotMatch -> ""
                        summary.isFirstDailyBotWin -> "  ·  Full Daily Bounty!"
                        else -> "  ·  Repeat Win (25%)"
                    }
                    Text(
                        text = "Arena ELO $sign${summary.eloDelta}$bountySuffix",
                        color = if (summary.eloDelta >= 0) palette.successDeep else palette.coralDeep,
                        style = MaterialTheme.typography.labelLarge,
                        modifier = Modifier.align(Alignment.CenterHorizontally)
                    )
                }
            }

            Spacer(Modifier.height(16.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                SummaryCardMetric("Score", "${summary.score}", palette.emeraldDeep, Modifier.weight(1f))
                SummaryCardMetric("Accuracy", "${summary.accuracyPercent}%", palette.skyDeep, Modifier.weight(1f))
            }
            Spacer(Modifier.height(10.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                SummaryCardMetric(
                    "Speed",
                    String.format(Locale.US, "%.1f QPM", summary.qpm),
                    palette.indigoDeep,
                    Modifier.weight(1f)
                )
                SummaryCardMetric(
                    "Solved · Combo",
                    "${summary.correctCount}/${summary.totalAnswered} · ${summary.maxCombo}×",
                    palette.amberDeep,
                    Modifier.weight(1f)
                )
            }

            Spacer(Modifier.height(14.dp))

            CleanCard(contentPadding = PaddingValues(horizontal = 18.dp, vertical = 14.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceEvenly,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Rounded.Bolt, null, tint = palette.sky, modifier = Modifier.size(20.dp))
                        Spacer(Modifier.width(5.dp))
                        Text(
                            text = "+${summary.xpEarned} XP",
                            color = MaterialTheme.colorScheme.onSurface,
                            style = MaterialTheme.typography.titleLarge.copy(fontFamily = JetBrainsMonoFontFamily)
                        )
                    }
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Rounded.MonetizationOn, null, tint = palette.amber, modifier = Modifier.size(20.dp))
                        Spacer(Modifier.width(5.dp))
                        Text(
                            text = "+${summary.coinsEarned} Coins",
                            color = MaterialTheme.colorScheme.onSurface,
                            style = MaterialTheme.typography.titleLarge.copy(fontFamily = JetBrainsMonoFontFamily)
                        )
                    }
                }
                if (summary.leveledUp) {
                    Spacer(Modifier.height(10.dp))
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = palette.amberSoft,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = "Level Up! Welcome to Level ${summary.newLevel} (+50 bonus coins)",
                            color = palette.amberDeep,
                            style = MaterialTheme.typography.labelLarge,
                            textAlign = TextAlign.Center,
                            modifier = Modifier.padding(10.dp)
                        )
                    }
                }
            }

            // END-OF-RUN MISTAKE COACH REVIEW CARD (Exact missed problems + 1-line mental shortcuts)
            if (summary.missedQuestions.isNotEmpty()) {
                Spacer(Modifier.height(14.dp))
                CleanCard(
                    contentPadding = PaddingValues(16.dp),
                    borderColor = palette.coral.copy(alpha = 0.28f),
                    modifier = Modifier.testTag("mistake_review_card")
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(30.dp)
                                .clip(RoundedCornerShape(9.dp))
                                .background(palette.amberSoft),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Lightbulb,
                                contentDescription = null,
                                tint = palette.amber,
                                modifier = Modifier.size(17.dp)
                            )
                        }
                        Column {
                            Text(
                                text = "Mistake Coach",
                                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.ExtraBold),
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Text(
                                text = "${summary.missedQuestions.size} to master · quick mental shortcuts",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }

                    Spacer(Modifier.height(12.dp))

                    summary.missedQuestions.forEachIndexed { idx, item ->
                        Column(
                            modifier = Modifier.fillMaxWidth(),
                            verticalArrangement = Arrangement.spacedBy(3.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = "${item.expression} = ${item.correctAnswer}",
                                    style = MaterialTheme.typography.titleSmall.copy(
                                        fontFamily = JetBrainsMonoFontFamily,
                                        fontWeight = FontWeight.ExtraBold
                                    ),
                                    color = palette.emeraldDeep
                                )
                                if (!item.userAnswer.isNullOrBlank()) {
                                    Text(
                                        text = "You: ${item.userAnswer}",
                                        style = MaterialTheme.typography.labelSmall.copy(
                                            fontFamily = JetBrainsMonoFontFamily,
                                            fontWeight = FontWeight.SemiBold
                                        ),
                                        color = palette.coralDeep
                                    )
                                }
                            }
                            Text(
                                text = item.hint,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        if (idx < summary.missedQuestions.lastIndex) {
                            HorizontalDivider(
                                color = palette.border,
                                modifier = Modifier.padding(vertical = 9.dp)
                            )
                        }
                    }
                }
            }

            Spacer(Modifier.height(22.dp))

            if (summary.mode == GameMode.QUEST && summary.questCleared && nextQuestNode != null && onNextQuestStage != null) {
                ChunkyButton(
                    text = "Next · Stage ${nextQuestNode.stageNumber}: ${nextQuestNode.title}",
                    leadingIcon = Icons.AutoMirrored.Rounded.ArrowForward,
                    containerColor = if (nextQuestNode.isBoss) palette.amber else palette.emerald,
                    lipColor = if (nextQuestNode.isBoss) palette.amberLip else palette.lipColorFor(palette.emerald),
                    contentColor = if (nextQuestNode.isBoss) palette.onAmber else palette.contentColorFor(palette.emerald),
                    onClick = { onNextQuestStage(nextQuestNode) },
                    testTag = "summary_next_quest_stage",
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(Modifier.height(10.dp))
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                val isPrimaryRetry = !(summary.mode == GameMode.QUEST && summary.questCleared && nextQuestNode != null)
                ChunkyButton(
                    text = if (summary.mode == GameMode.QUEST && !summary.questCleared) "Retry Stage" else "Play Again",
                    leadingIcon = Icons.Rounded.Refresh,
                    containerColor = if (isPrimaryRetry) palette.emerald else MaterialTheme.colorScheme.surface,
                    lipColor = if (isPrimaryRetry) palette.lipColorFor(palette.emerald) else palette.border,
                    contentColor = if (isPrimaryRetry) palette.contentColorFor(palette.emerald) else MaterialTheme.colorScheme.onSurface,
                    onClick = onPlayAgain,
                    testTag = "summary_play_again",
                    modifier = Modifier.weight(1f)
                )
                ChunkyButton(
                    text = "Share",
                    leadingIcon = Icons.Rounded.Share,
                    containerColor = palette.sky,
                    lipColor = palette.skyDeep,
                    onClick = {
                        ShareResultHelper.shareScoreCard(
                            context = context,
                            modeLabel = summary.mode.label,
                            score = summary.score,
                            accuracyPercent = summary.accuracyPercent,
                            solvedCount = summary.correctCount,
                            qpm = summary.qpm,
                            maxCombo = summary.maxCombo,
                            medalLabel = summary.dailyChallengeMedal?.let { "$it Medal" }
                                ?: summary.botName?.let { if (summary.wonBotMatch) "Beat $it" else "vs $it" }
                        )
                    },
                    testTag = "summary_share_button",
                    modifier = Modifier.weight(0.68f)
                )
            }
            Spacer(Modifier.height(10.dp))
            ChunkyButton(
                text = if (summary.mode == GameMode.QUEST) "Back to Quest Map" else "Done",
                containerColor = MaterialTheme.colorScheme.surface,
                lipColor = palette.border,
                contentColor = MaterialTheme.colorScheme.onSurface,
                onClick = onDone,
                testTag = "summary_continue",
                modifier = Modifier.fillMaxWidth()
            )
        }

        if (isVictory) {
            ConfettiBurstOverlay(triggerKey = summary.score + summary.xpEarned + 1)
        }
    }
}

@Composable
private fun SummaryCardMetric(
    label: String,
    value: String,
    accent: Color,
    modifier: Modifier = Modifier
) {
    CleanCard(
        modifier = modifier,
        contentPadding = PaddingValues(16.dp)
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Spacer(Modifier.height(4.dp))
        Text(
            text = value,
            style = MaterialTheme.typography.headlineMedium.copy(
                fontFamily = JetBrainsMonoFontFamily,
                fontWeight = FontWeight.Bold
            ),
            color = accent
        )
    }
}

@Composable
private fun QuestGoalChecklistCard(
    node: QuestNode,
    summary: SessionSummaryResult
) {
    val palette = LocalNumSparkPalette.current
    val countMet = summary.correctCount >= node.targetCorrect
    val accMet = summary.accuracyPercent >= node.targetAccuracy
    val comboMet = node.targetCombo <= 0 || summary.maxCombo >= node.targetCombo

    CleanCard(
        contentPadding = PaddingValues(14.dp),
        borderColor = if (summary.questCleared) palette.success.copy(alpha = 0.35f) else palette.coral.copy(alpha = 0.35f),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("summary_quest_goals_card")
    ) {
        Text(
            text = "Stage ${node.stageNumber} · ${node.title}",
            style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.ExtraBold),
            color = MaterialTheme.colorScheme.onSurface
        )
        Spacer(Modifier.height(8.dp))
        QuestGoalCheckRow(
            label = "Solved Goal",
            progressText = "${summary.correctCount} / ${node.targetCorrect}",
            met = countMet
        )
        Spacer(Modifier.height(5.dp))
        QuestGoalCheckRow(
            label = "Accuracy Goal",
            progressText = "${summary.accuracyPercent}% / ${node.targetAccuracy}%",
            met = accMet
        )
        if (node.targetCombo > 0) {
            Spacer(Modifier.height(5.dp))
            QuestGoalCheckRow(
                label = "Streak Goal",
                progressText = "${summary.maxCombo}× / ${node.targetCombo}×",
                met = comboMet
            )
        }
        if (summary.questCleared && summary.questStarsEarned < 3) {
            Spacer(Modifier.height(8.dp))
            val nextStarLabel = if (summary.questStarsEarned == 1) {
                "Next: 2★ at ${node.twoStarTarget} solved & ${node.twoStarAccuracy}% accuracy"
            } else {
                "Next: 3★ Master at ${node.threeStarTarget} solved & ${node.threeStarAccuracy}% accuracy"
            }
            Surface(
                shape = RoundedCornerShape(10.dp),
                color = palette.amberSoft,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    text = nextStarLabel,
                    style = MaterialTheme.typography.labelSmall.copy(
                        fontFamily = JetBrainsMonoFontFamily,
                        fontWeight = FontWeight.Bold
                    ),
                    color = palette.amberDeep,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                )
            }
        }
    }
}

@Composable
private fun QuestGoalCheckRow(
    label: String,
    progressText: String,
    met: Boolean
) {
    val palette = LocalNumSparkPalette.current
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Icon(
                imageVector = if (met) Icons.Rounded.CheckCircle else Icons.Rounded.Cancel,
                contentDescription = if (met) "Goal met" else "Goal missed",
                tint = if (met) palette.success else palette.coral,
                modifier = Modifier.size(16.dp)
            )
            Text(
                text = label,
                style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.SemiBold),
                color = MaterialTheme.colorScheme.onSurface
            )
        }
        Text(
            text = progressText,
            style = MaterialTheme.typography.labelMedium.copy(
                fontFamily = JetBrainsMonoFontFamily,
                fontWeight = FontWeight.Bold
            ),
            color = if (met) palette.successDeep else palette.coralDeep
        )
    }
}
