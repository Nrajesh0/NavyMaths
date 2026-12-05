package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.EmojiEvents
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.FavoriteBorder
import androidx.compose.material.icons.rounded.LocalFireDepartment
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import com.example.util.ShareResultHelper
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.audio.SoundEffectEngine
import com.example.data.model.Difficulty
import com.example.data.model.GameMode
import com.example.data.model.OperationType
import com.example.data.model.SessionSummaryResult
import com.example.data.repository.OperationAttemptRecord
import com.example.domain.MathQuestionGenerator
import com.example.ui.components.ChunkyButton
import com.example.ui.components.CleanCard
import com.example.ui.components.ConfettiBurstOverlay
import com.example.ui.components.GamePauseOverlay
import com.example.ui.components.HighScorePill
import com.example.ui.components.MascotAvatar2D
import com.example.ui.components.PausePillButton
import com.example.ui.components.PipMood
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.ui.theme.LocalNumSparkPalette
import com.example.ui.theme.NunitoFontFamily
import kotlinx.coroutines.delay
import kotlin.math.roundToInt
import kotlin.random.Random

// =================================================================================
// GAME 3: TRUE / FALSE BLITZ (Pause/Resume, High Score, SFX, Shake, Mascot Live!)
// =================================================================================

private data class TrueFalseCard(
    val id: Int,
    val expression: String,
    val shownResult: Int,
    val isActuallyTrue: Boolean,
    val operation: OperationType
)

@Composable
fun TrueFalseBlitzScreen(
    difficulty: Difficulty,
    highScore: Int,
    mascotId: String,
    hatId: String,
    colorId: String,
    fxId: String,
    soundEnabled: Boolean,
    hapticsEnabled: Boolean,
    onToggleSound: () -> Unit,
    onToggleHaptics: () -> Unit,
    onRecordSession: (
        GameMode, Difficulty, Int, Int, Int, Int, Int, Int, Int,
        List<OperationAttemptRecord>, (SessionSummaryResult) -> Unit
    ) -> Unit,
    onExit: () -> Unit,
    modifier: Modifier = Modifier
) {
    val palette = LocalNumSparkPalette.current
    val haptic = LocalHapticFeedback.current
    val generator = remember { MathQuestionGenerator() }
    val rng = remember { Random.Default }

    var restartKey by remember { mutableIntStateOf(0) }
    val attempts = remember(restartKey) { mutableListOf<OperationAttemptRecord>() }
    var cardId by remember(restartKey) { mutableIntStateOf(1) }

    fun nextCard(solved: Int): TrueFalseCard {
        val tier = (1 + solved / 8).coerceAtMost(4)
        // Exclude OperationType.MISSING so we never render "a + ? = c" above "= shownResult"
        val cleanOps = listOf(
            OperationType.ADD,
            OperationType.SUB,
            OperationType.MUL,
            OperationType.DIV,
            OperationType.SQUARES,
            OperationType.PERCENT,
            OperationType.CHAINS
        )
        val q = generator.nextQuestion(difficulty, cleanOps.random(rng), tier)
        val isTrue = rng.nextBoolean()
        val shown = if (isTrue) {
            q.correctAnswer
        } else {
            val offsets = listOf(-10, -2, -1, 1, 2, 10).filter { q.correctAnswer + it > 0 }
            q.correctAnswer + offsets.random(rng)
        }
        return TrueFalseCard(cardId++, q.expression, shown, isTrue, q.operation)
    }

    var currentCard by remember(restartKey) { mutableStateOf(nextCard(0)) }
    var cardShownAtMs by remember(restartKey) { mutableLongStateOf(System.currentTimeMillis()) }
    var lives by remember(restartKey) { mutableIntStateOf(3) }
    var score by remember(restartKey) { mutableIntStateOf(0) }
    var correctCount by remember(restartKey) { mutableIntStateOf(0) }
    var wrongCount by remember(restartKey) { mutableIntStateOf(0) }
    var combo by remember(restartKey) { mutableIntStateOf(0) }
    var maxCombo by remember(restartKey) { mutableIntStateOf(0) }
    var barFraction by remember(restartKey) { mutableFloatStateOf(1f) }
    var elapsedSec by remember(restartKey) { mutableIntStateOf(0) }
    var feedbackColor by remember(restartKey) { mutableStateOf<Color?>(null) }
    var lastDeltaText by remember(restartKey) { mutableStateOf<String?>(null) }
    var reactionNonce by remember(restartKey) { mutableIntStateOf(0) }
    var isPaused by remember(restartKey) { mutableStateOf(false) }
    var isFinished by remember(restartKey) { mutableStateOf(false) }
    var summary by remember(restartKey) { mutableStateOf<SessionSummaryResult?>(null) }
    val shakeX = remember { Animatable(0f) }

    BackHandler { if (isFinished) onExit() else isPaused = !isPaused }

    fun finish() {
        if (isFinished) return
        isFinished = true
        if (score > 0) SoundEffectEngine.playVictory() else SoundEffectEngine.playWrong()
        onRecordSession(
            GameMode.ARCADE_TRUE_FALSE, difficulty,
            elapsedSec.coerceAtLeast(10), elapsedSec.coerceAtLeast(5),
            correctCount, wrongCount, score, maxCombo,
            (1 + correctCount / 8).coerceAtMost(4), attempts.toList()
        ) { summary = it }
    }

    fun submitChoice(choseTrue: Boolean?, timedOut: Boolean = false) {
        if (isFinished || isPaused) return
        if (hapticsEnabled) haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
        val ok = !timedOut && choseTrue == currentCard.isActuallyTrue
        val now = System.currentTimeMillis()
        val responseMs = (now - cardShownAtMs).coerceIn(200L, 10_000L)
        attempts.add(OperationAttemptRecord(currentCard.operation, ok, responseMs))
        reactionNonce++
        if (ok) {
            correctCount++
            combo++
            maxCombo = maxOf(maxCombo, combo)
            val mult = if (combo >= 10) 3 else if (combo >= 5) 2 else 1
            val pts = (12 * difficulty.scoreMultiplier * mult).roundToInt()
            score += pts
            lastDeltaText = "+$pts"
            feedbackColor = palette.emerald
            if (combo == 5 || combo == 10) SoundEffectEngine.playFever() else SoundEffectEngine.playCorrect(combo)
            currentCard = nextCard(correctCount)
            cardShownAtMs = now
            barFraction = 1f
        } else {
            wrongCount++
            combo = 0
            lives = (lives - 1).coerceAtLeast(0)
            lastDeltaText = if (timedOut) "TIME!" else "OOPS!"
            feedbackColor = palette.coral
            SoundEffectEngine.playWrong()
            if (lives <= 0) {
                finish()
            } else {
                currentCard = nextCard(correctCount)
                cardShownAtMs = now
                barFraction = 1f
            }
        }
    }

    // Per-card draining reflex bar (pauses cleanly when isPaused == true!)
    LaunchedEffect(currentCard.id, isFinished, isPaused, restartKey) {
        if (isFinished || isPaused) return@LaunchedEffect
        cardShownAtMs = System.currentTimeMillis()
        val limitMs = (4600L - correctCount * 55L).coerceAtLeast(2200L)
        while (barFraction > 0f && !isFinished && !isPaused) {
            delay(40L)
            barFraction = (barFraction - 40f / limitMs.toFloat()).coerceIn(0f, 1f)
        }
        if (!isFinished && !isPaused && barFraction <= 0f) submitChoice(null, timedOut = true)
    }

    LaunchedEffect(restartKey, isFinished, isPaused) {
        while (!isFinished && !isPaused) {
            delay(1000L)
            elapsedSec++
        }
    }

    LaunchedEffect(feedbackColor, reactionNonce) {
        if (feedbackColor == palette.coral) {
            shakeX.snapTo(0f)
            for (dx in listOf(-12f, 12f, -7f, 7f, 0f)) shakeX.animateTo(dx, tween(30))
        }
        if (feedbackColor != null) {
            delay(260L)
            feedbackColor = null
        }
    }

    if (isFinished) {
        ArcadeSummaryView(
            title = "True / False Blitz",
            summary = summary,
            highScore = maxOf(highScore, score),
            isNewRecord = score > highScore && score > 0,
            mascotId = mascotId, hatId = hatId, colorId = colorId, fxId = fxId,
            onPlayAgain = { restartKey++ },
            onExit = onExit,
            modifier = modifier
        )
        return
    }

    val cardBorder by animateColorAsState(
        targetValue = feedbackColor ?: if (combo >= 5) palette.amber.copy(alpha = 0.7f) else palette.border,
        animationSpec = tween(140),
        label = "tf_border"
    )

    Box(modifier = modifier.fillMaxSize()) {
        // Subtle Ambient Arcade Glow
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(340.dp)
                .background(
                    Brush.verticalGradient(
                        listOf(
                            (if (combo >= 5) palette.amber else palette.sky).copy(alpha = if (palette.isDark) 0.16f else 0.08f),
                            Color.Transparent
                        )
                    )
                )
        )

        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding()
                .padding(horizontal = 18.dp, vertical = 10.dp)
                .testTag("true_false_screen"),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            // HUD
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                PausePillButton(onClick = { isPaused = true })
                Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                    repeat(3) { i ->
                        Icon(
                            if (i < lives) Icons.Rounded.Favorite else Icons.Rounded.FavoriteBorder,
                            contentDescription = null,
                            tint = if (i < lives) palette.coral else MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.3f),
                            modifier = Modifier.size(22.dp)
                        )
                    }
                }
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
                    HighScorePill(score = score, highScore = highScore)
                    Surface(shape = RoundedCornerShape(12.dp), color = palette.skySoft) {
                        Text(
                            text = "$score",
                            color = palette.skyDeep,
                            style = MaterialTheme.typography.labelLarge.copy(
                                fontFamily = JetBrainsMonoFontFamily,
                                fontWeight = FontWeight.ExtraBold
                            ),
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                        )
                    }
                }
            }

            // Center Stage
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .offset { IntOffset(shakeX.value.roundToInt(), 0) },
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    MascotAvatar2D(
                        mascotId = mascotId,
                        mood = when {
                            feedbackColor == palette.coral -> PipMood.OOPS
                            combo >= 5 -> PipMood.FEVER
                            combo >= 1 -> PipMood.CHEER
                            else -> PipMood.FOCUSED
                        },
                        hatId = hatId, colorId = colorId, fxId = fxId,
                        size = 70.dp,
                        reactionNonce = reactionNonce
                    )
                    Column {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Text(
                                text = "True or False?",
                                style = MaterialTheme.typography.titleMedium.copy(
                                    fontFamily = NunitoFontFamily,
                                    fontWeight = FontWeight.ExtraBold
                                ),
                                color = MaterialTheme.colorScheme.onBackground
                            )
                            lastDeltaText?.let { delta ->
                                Surface(
                                    shape = RoundedCornerShape(8.dp),
                                    color = if (delta.startsWith("+")) palette.emeraldSoft else palette.coralSoft
                                ) {
                                    Text(
                                        text = delta,
                                        color = if (delta.startsWith("+")) palette.emeraldDeep else palette.coralDeep,
                                        style = MaterialTheme.typography.labelSmall.copy(
                                            fontFamily = JetBrainsMonoFontFamily,
                                            fontWeight = FontWeight.ExtraBold
                                        ),
                                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                    )
                                }
                            }
                        }
                        Text(
                            text = if (combo >= 3) "${combo}× Reflex Fever!" else "Watch out for sneaky off-by-1 traps!",
                            style = MaterialTheme.typography.bodySmall,
                            color = if (combo >= 3) palette.amberDeep else MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }

                LinearProgressIndicator(
                    progress = { barFraction },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(9.dp)
                        .clip(RoundedCornerShape(5.dp)),
                    color = if (barFraction < 0.3f) palette.coral else palette.sky,
                    trackColor = palette.subtleSurface,
                    strokeCap = StrokeCap.Round
                )

                AnimatedContent(
                    targetState = currentCard,
                    transitionSpec = {
                        (slideInHorizontally { it / 2 } + fadeIn(tween(150)))
                            .togetherWith(slideOutHorizontally { -it / 2 } + fadeOut(tween(110)))
                    },
                    label = "tf_card_anim"
                ) { card ->
                    CleanCard(
                        borderColor = cardBorder,
                        cornerRadius = 28.dp,
                        contentPadding = PaddingValues(vertical = 36.dp, horizontal = 20.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Text(
                                text = card.expression,
                                style = MaterialTheme.typography.displayMedium.copy(
                                    fontFamily = JetBrainsMonoFontFamily,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = if (card.expression.length > 10) 30.sp else 38.sp
                                ),
                                color = MaterialTheme.colorScheme.onSurface,
                                textAlign = TextAlign.Center
                            )
                            Spacer(Modifier.height(12.dp))
                            Surface(shape = RoundedCornerShape(16.dp), color = palette.subtleSurface) {
                                Text(
                                    text = "= ${card.shownResult}",
                                    style = MaterialTheme.typography.displayMedium.copy(
                                        fontFamily = JetBrainsMonoFontFamily,
                                        fontWeight = FontWeight.ExtraBold,
                                        fontSize = 36.sp
                                    ),
                                    color = palette.skyDeep,
                                    modifier = Modifier.padding(horizontal = 24.dp, vertical = 8.dp)
                                )
                            }
                        }
                    }
                }
            }

            // Massive tactile FALSE / TRUE buttons
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 12.dp),
                horizontalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                ChunkyButton(
                    text = "FALSE",
                    leadingIcon = Icons.Rounded.Close,
                    containerColor = palette.coral,
                    lipColor = Color(0xFFB91C1C),
                    height = 66.dp,
                    testTag = "tf_false_button",
                    onClick = { submitChoice(false) },
                    modifier = Modifier.weight(1f)
                )
                ChunkyButton(
                    text = "TRUE",
                    leadingIcon = Icons.Rounded.Check,
                    containerColor = palette.emerald,
                    lipColor = palette.emeraldDeep,
                    height = 66.dp,
                    testTag = "tf_true_button",
                    onClick = { submitChoice(true) },
                    modifier = Modifier.weight(1f)
                )
            }
        }

        GamePauseOverlay(
            visible = isPaused && !isFinished,
            gameTitle = "True / False Blitz · ${difficulty.label}",
            score = score,
            highScore = highScore,
            mascotId = mascotId,
            hatId = hatId,
            colorId = colorId,
            fxId = fxId,
            soundEnabled = soundEnabled,
            hapticsEnabled = hapticsEnabled,
            onToggleSound = onToggleSound,
            onToggleHaptics = onToggleHaptics,
            onResume = { isPaused = false },
            onRestart = { restartKey++ },
            onQuit = onExit
        )
    }
}

// =================================================================================
// GAME 4: TARGET MATRIX (Pause/Resume, High Score, SFX, Glowing 3×3 Grid!)
// =================================================================================

private data class MatrixPuzzle(
    val id: Int,
    val isMultiply: Boolean,
    val target: Int,
    val grid: List<Int>
)

@Composable
fun TargetMatrixScreen(
    difficulty: Difficulty,
    highScore: Int,
    mascotId: String,
    hatId: String,
    colorId: String,
    fxId: String,
    soundEnabled: Boolean,
    hapticsEnabled: Boolean,
    onToggleSound: () -> Unit,
    onToggleHaptics: () -> Unit,
    onRecordSession: (
        GameMode, Difficulty, Int, Int, Int, Int, Int, Int, Int,
        List<OperationAttemptRecord>, (SessionSummaryResult) -> Unit
    ) -> Unit,
    onExit: () -> Unit,
    modifier: Modifier = Modifier
) {
    val palette = LocalNumSparkPalette.current
    val haptic = LocalHapticFeedback.current
    val rng = remember { Random.Default }

    var restartKey by remember { mutableIntStateOf(0) }
    val attempts = remember(restartKey) { mutableListOf<OperationAttemptRecord>() }
    var puzzleId by remember(restartKey) { mutableIntStateOf(1) }

    fun generatePuzzle(round: Int): MatrixPuzzle {
        val isMul = when (difficulty) {
            Difficulty.EASY -> round > 3 && rng.nextFloat() < 0.30f
            Difficulty.MEDIUM -> rng.nextFloat() < 0.45f
            else -> rng.nextFloat() < 0.55f
        }
        val (a, b) = if (isMul) {
            when (difficulty) {
                Difficulty.EASY -> rng.nextInt(3, 10) to rng.nextInt(3, 10)
                Difficulty.MEDIUM -> rng.nextInt(4, 14) to rng.nextInt(3, 12)
                else -> rng.nextInt(6, 19) to rng.nextInt(4, 15)
            }
        } else {
            when (difficulty) {
                Difficulty.EASY -> rng.nextInt(6, 26) to rng.nextInt(5, 25)
                Difficulty.MEDIUM -> rng.nextInt(14, 58) to rng.nextInt(12, 48)
                else -> rng.nextInt(28, 96) to rng.nextInt(25, 88)
            }
        }
        val target = if (isMul) a * b else a + b
        val grid = mutableListOf(a, b)
        val rangeLo = if (isMul) 2 else (minOf(a, b) - 12).coerceAtLeast(3)
        val rangeHi = if (isMul) (maxOf(a, b) + 6) else (maxOf(a, b) + 16)
        var tries = 0
        while (grid.size < 9 && tries < 60) {
            tries++
            val cand = rng.nextInt(rangeLo, rangeHi.coerceAtLeast(rangeLo + 6))
            if (cand !in grid) grid.add(cand)
        }
        var fill = rangeHi.coerceAtLeast(rangeLo + 6)
        while (grid.size < 9) {
            if (fill !in grid) grid.add(fill)
            fill++
        }
        grid.shuffle(rng)
        return MatrixPuzzle(puzzleId++, isMul, target, grid)
    }

    var puzzle by remember(restartKey) { mutableStateOf(generatePuzzle(0)) }
    var puzzleShownAtMs by remember(restartKey) { mutableLongStateOf(System.currentTimeMillis()) }
    var selectedIndices by remember(restartKey) { mutableStateOf<List<Int>>(emptyList()) }
    var remainingSec by remember(restartKey) { mutableIntStateOf(60) }
    var score by remember(restartKey) { mutableIntStateOf(0) }
    var correctCount by remember(restartKey) { mutableIntStateOf(0) }
    var wrongCount by remember(restartKey) { mutableIntStateOf(0) }
    var combo by remember(restartKey) { mutableIntStateOf(0) }
    var maxCombo by remember(restartKey) { mutableIntStateOf(0) }
    var reactionNonce by remember(restartKey) { mutableIntStateOf(0) }
    var wrongFlash by remember(restartKey) { mutableStateOf(false) }
    var isPaused by remember(restartKey) { mutableStateOf(false) }
    var isFinished by remember(restartKey) { mutableStateOf(false) }
    var summary by remember(restartKey) { mutableStateOf<SessionSummaryResult?>(null) }

    BackHandler { if (isFinished) onExit() else isPaused = !isPaused }

    LaunchedEffect(restartKey, isFinished, isPaused) {
        if (!isPaused && !isFinished) puzzleShownAtMs = System.currentTimeMillis()
        while (!isFinished && !isPaused && remainingSec > 0) {
            delay(1000L)
            remainingSec = (remainingSec - 1).coerceAtLeast(0)
            if (remainingSec in 1..5) {
                SoundEffectEngine.playCountdownTick(urgent = remainingSec <= 2)
            }
        }
        if (!isFinished && !isPaused && remainingSec == 0) {
            isFinished = true
            if (score > 0) SoundEffectEngine.playVictory() else SoundEffectEngine.playWrong()
            onRecordSession(
                GameMode.ARCADE_MATRIX, difficulty,
                60, 60,
                correctCount, wrongCount, score, maxCombo, 2, attempts.toList()
            ) { summary = it }
        }
    }

    LaunchedEffect(wrongFlash) {
        if (wrongFlash) {
            delay(280L)
            wrongFlash = false
            selectedIndices = emptyList()
        }
    }

    if (isFinished) {
        ArcadeSummaryView(
            title = "Target Matrix",
            summary = summary,
            highScore = maxOf(highScore, score),
            isNewRecord = score > highScore && score > 0,
            mascotId = mascotId, hatId = hatId, colorId = colorId, fxId = fxId,
            onPlayAgain = { restartKey++ },
            onExit = onExit,
            modifier = modifier
        )
        return
    }

    Box(modifier = modifier.fillMaxSize()) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(320.dp)
                .background(
                    Brush.verticalGradient(
                        listOf(
                            palette.amber.copy(alpha = if (palette.isDark) 0.14f else 0.08f),
                            Color.Transparent
                        )
                    )
                )
        )

        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding()
                .padding(horizontal = 18.dp, vertical = 10.dp)
                .testTag("target_matrix_screen"),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                PausePillButton(onClick = { isPaused = true })
                Surface(
                    shape = RoundedCornerShape(50),
                    color = if (remainingSec <= 10) palette.coralSoft else palette.subtleSurface
                ) {
                    Text(
                        text = "0:${remainingSec.toString().padStart(2, '0')}",
                        style = MaterialTheme.typography.titleMedium.copy(
                            fontFamily = JetBrainsMonoFontFamily,
                            fontWeight = FontWeight.Bold
                        ),
                        color = if (remainingSec <= 10) palette.coralDeep else MaterialTheme.colorScheme.onSurface,
                        modifier = Modifier.padding(horizontal = 15.dp, vertical = 6.dp)
                    )
                }
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
                    HighScorePill(score = score, highScore = highScore)
                    Surface(shape = RoundedCornerShape(12.dp), color = palette.amberSoft) {
                        Text(
                            text = "$score",
                            color = palette.amberDeep,
                            style = MaterialTheme.typography.labelLarge.copy(
                                fontFamily = JetBrainsMonoFontFamily,
                                fontWeight = FontWeight.ExtraBold
                            ),
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                        )
                    }
                }
            }

            // Prompt Card
            CleanCard(
                borderColor = palette.amber.copy(alpha = 0.4f),
                contentPadding = PaddingValues(18.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column {
                        Text(
                            text = if (puzzle.isMultiply) "TAP 2 TILES THAT MULTIPLY TO" else "TAP 2 TILES THAT ADD TO",
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontWeight = FontWeight.ExtraBold,
                                letterSpacing = 0.7.sp
                            ),
                            color = palette.amberDeep
                        )
                        Spacer(Modifier.height(4.dp))
                        Text(
                            text = "${puzzle.target}",
                            style = MaterialTheme.typography.displayMedium.copy(
                                fontFamily = JetBrainsMonoFontFamily,
                                fontWeight = FontWeight.Bold,
                                fontSize = 44.sp
                            ),
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    }
                    MascotAvatar2D(
                        mascotId = mascotId,
                        mood = if (wrongFlash) PipMood.OOPS else if (combo >= 4) PipMood.FEVER else PipMood.FOCUSED,
                        hatId = hatId, colorId = colorId, fxId = fxId,
                        size = 68.dp,
                        reactionNonce = reactionNonce
                    )
                }
            }

            // 3×3 Interactive Tile Grid
            AnimatedContent(
                targetState = puzzle,
                transitionSpec = { (scaleIn(tween(170), initialScale = 0.94f) + fadeIn(tween(150))).togetherWith(fadeOut(tween(100))) },
                label = "matrix_grid"
            ) { p ->
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    for (row in 0..2) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            for (col in 0..2) {
                                val idx = row * 3 + col
                                val value = p.grid[idx]
                                val isSelected = idx in selectedIndices
                                val scale by animateFloatAsState(
                                    targetValue = if (isSelected) 0.93f else 1f,
                                    animationSpec = spring(stiffness = Spring.StiffnessMediumLow),
                                    label = "tile_scale"
                                )
                                val tileBg = when {
                                    isSelected && wrongFlash -> palette.coral
                                    isSelected -> palette.amber
                                    else -> MaterialTheme.colorScheme.surface
                                }
                                val textCol = if (isSelected) Color.White else MaterialTheme.colorScheme.onSurface
                                Surface(
                                    modifier = Modifier
                                        .weight(1f)
                                        .aspectRatio(1.12f)
                                        .scale(scale)
                                        .testTag("matrix_tile_$idx")
                                        .clip(RoundedCornerShape(20.dp))
                                        .clickable(enabled = !wrongFlash && !isPaused) {
                                            if (hapticsEnabled) haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                            if (idx in selectedIndices) {
                                                SoundEffectEngine.playTap()
                                                selectedIndices = selectedIndices - idx
                                            } else {
                                                val nextSel = selectedIndices + idx
                                                selectedIndices = nextSel
                                                if (nextSel.size == 1) {
                                                    SoundEffectEngine.playTap()
                                                } else if (nextSel.size == 2) {
                                                    val v1 = p.grid[nextSel[0]]
                                                    val v2 = p.grid[nextSel[1]]
                                                    val computed = if (p.isMultiply) v1 * v2 else v1 + v2
                                                    val op = if (p.isMultiply) OperationType.MUL else OperationType.ADD
                                                    val now = System.currentTimeMillis()
                                                    val responseMs = (now - puzzleShownAtMs).coerceIn(250L, 12_000L)
                                                    reactionNonce++
                                                    if (computed == p.target) {
                                                        attempts.add(OperationAttemptRecord(op, true, responseMs))
                                                        correctCount++
                                                        combo++
                                                        maxCombo = maxOf(maxCombo, combo)
                                                        val mult = if (combo >= 8) 3 else if (combo >= 4) 2 else 1
                                                        score += (18 * difficulty.scoreMultiplier * mult).roundToInt()
                                                        if (combo == 4 || combo == 8) SoundEffectEngine.playFever() else SoundEffectEngine.playCorrect(combo)
                                                        selectedIndices = emptyList()
                                                        puzzle = generatePuzzle(correctCount)
                                                        puzzleShownAtMs = now
                                                    } else {
                                                        attempts.add(OperationAttemptRecord(op, false, responseMs))
                                                        wrongCount++
                                                        combo = 0
                                                        SoundEffectEngine.playWrong()
                                                        wrongFlash = true
                                                    }
                                                }
                                            }
                                        },
                                    shape = RoundedCornerShape(20.dp),
                                    color = tileBg,
                                    border = BorderStroke(
                                        width = if (isSelected) 2.dp else 1.2.dp,
                                        color = if (isSelected) tileBg else palette.border
                                    )
                                ) {
                                    Box(contentAlignment = Alignment.Center) {
                                        Text(
                                            text = "$value",
                                            color = textCol,
                                            style = MaterialTheme.typography.headlineMedium.copy(
                                                fontFamily = JetBrainsMonoFontFamily,
                                                fontWeight = FontWeight.Bold,
                                                fontSize = 26.sp
                                            )
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 8.dp),
                horizontalArrangement = Arrangement.Center,
                verticalAlignment = Alignment.CenterVertically
            ) {
                if (combo >= 2) {
                    Icon(Icons.Rounded.LocalFireDepartment, null, tint = palette.amber, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(4.dp))
                    Text(
                        text = "${combo}× Streak · $correctCount boards cleared",
                        color = palette.amberDeep,
                        style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.ExtraBold)
                    )
                } else {
                    Text(
                        text = "$correctCount boards cleared",
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        style = MaterialTheme.typography.labelLarge
                    )
                }
            }
        }

        GamePauseOverlay(
            visible = isPaused && !isFinished,
            gameTitle = "Target Matrix · ${difficulty.label}",
            score = score,
            highScore = highScore,
            mascotId = mascotId,
            hatId = hatId,
            colorId = colorId,
            fxId = fxId,
            soundEnabled = soundEnabled,
            hapticsEnabled = hapticsEnabled,
            onToggleSound = onToggleSound,
            onToggleHaptics = onToggleHaptics,
            onResume = { isPaused = false },
            onRestart = { restartKey++ },
            onQuit = onExit
        )
    }
}

// =================================================================================
// GAME 5: OPERATOR RUSH (Pause/Resume, High Score, SFX, Fast 2×2 Controls!)
// =================================================================================

private data class OperatorPuzzle(
    val id: Int,
    val left: Int,
    val right: Int,
    val result: Int,
    val answerOp: OperationType
)

@Composable
fun OperatorRushScreen(
    difficulty: Difficulty,
    highScore: Int,
    mascotId: String,
    hatId: String,
    colorId: String,
    fxId: String,
    soundEnabled: Boolean,
    hapticsEnabled: Boolean,
    onToggleSound: () -> Unit,
    onToggleHaptics: () -> Unit,
    onRecordSession: (
        GameMode, Difficulty, Int, Int, Int, Int, Int, Int, Int,
        List<OperationAttemptRecord>, (SessionSummaryResult) -> Unit
    ) -> Unit,
    onExit: () -> Unit,
    modifier: Modifier = Modifier
) {
    val palette = LocalNumSparkPalette.current
    val haptic = LocalHapticFeedback.current
    val rng = remember { Random.Default }

    var restartKey by remember { mutableIntStateOf(0) }
    val attempts = remember(restartKey) { mutableListOf<OperationAttemptRecord>() }
    var puzzleId by remember(restartKey) { mutableIntStateOf(1) }

    fun nextOpPuzzle(): OperatorPuzzle {
        val ops = listOf(OperationType.ADD, OperationType.SUB, OperationType.MUL, OperationType.DIV)
        repeat(25) {
            val op = ops.random(rng)
            val (a, b, res) = when (op) {
                OperationType.ADD -> {
                    val x = when (difficulty) { Difficulty.EASY -> rng.nextInt(4, 25); Difficulty.MEDIUM -> rng.nextInt(14, 65); else -> rng.nextInt(25, 95) }
                    val y = when (difficulty) { Difficulty.EASY -> rng.nextInt(3, 22); Difficulty.MEDIUM -> rng.nextInt(11, 55); else -> rng.nextInt(18, 85) }
                    Triple(x, y, x + y)
                }
                OperationType.SUB -> {
                    val x = when (difficulty) { Difficulty.EASY -> rng.nextInt(12, 35); Difficulty.MEDIUM -> rng.nextInt(25, 85); else -> rng.nextInt(45, 130) }
                    val y = rng.nextInt(3, x - 2)
                    Triple(x, y, x - y)
                }
                OperationType.MUL -> {
                    val x = when (difficulty) { Difficulty.EASY -> rng.nextInt(3, 11); Difficulty.MEDIUM -> rng.nextInt(5, 16); else -> rng.nextInt(7, 24) }
                    val y = when (difficulty) { Difficulty.EASY -> rng.nextInt(3, 10); Difficulty.MEDIUM -> rng.nextInt(3, 12); else -> rng.nextInt(4, 14) }
                    Triple(x, y, x * y)
                }
                else -> {
                    val divisor = when (difficulty) { Difficulty.EASY -> rng.nextInt(2, 10); Difficulty.MEDIUM -> rng.nextInt(3, 13); else -> rng.nextInt(4, 16) }
                    val quotient = when (difficulty) { Difficulty.EASY -> rng.nextInt(3, 11); Difficulty.MEDIUM -> rng.nextInt(4, 16); else -> rng.nextInt(6, 22) }
                    Triple(divisor * quotient, divisor, quotient)
                }
            }
            val matchingOps = ops.count { candidate ->
                when (candidate) {
                    OperationType.ADD -> a + b == res
                    OperationType.SUB -> a - b == res
                    OperationType.MUL -> a * b == res
                    OperationType.DIV -> b != 0 && a % b == 0 && a / b == res
                    else -> false
                }
            }
            if (matchingOps == 1) return OperatorPuzzle(puzzleId++, a, b, res, op)
        }
        return OperatorPuzzle(puzzleId++, 14, 6, 84, OperationType.MUL)
    }

    var puzzle by remember(restartKey) { mutableStateOf(nextOpPuzzle()) }
    var puzzleShownAtMs by remember(restartKey) { mutableLongStateOf(System.currentTimeMillis()) }
    var remainingSec by remember(restartKey) { mutableIntStateOf(60) }
    var score by remember(restartKey) { mutableIntStateOf(0) }
    var correctCount by remember(restartKey) { mutableIntStateOf(0) }
    var wrongCount by remember(restartKey) { mutableIntStateOf(0) }
    var combo by remember(restartKey) { mutableIntStateOf(0) }
    var maxCombo by remember(restartKey) { mutableIntStateOf(0) }
    var reactionNonce by remember(restartKey) { mutableIntStateOf(0) }
    var flashColor by remember(restartKey) { mutableStateOf<Color?>(null) }
    var isPaused by remember(restartKey) { mutableStateOf(false) }
    var isFinished by remember(restartKey) { mutableStateOf(false) }
    var summary by remember(restartKey) { mutableStateOf<SessionSummaryResult?>(null) }

    BackHandler { if (isFinished) onExit() else isPaused = !isPaused }

    LaunchedEffect(restartKey, isFinished, isPaused) {
        if (!isPaused && !isFinished) puzzleShownAtMs = System.currentTimeMillis()
        while (!isFinished && !isPaused && remainingSec > 0) {
            delay(1000L)
            remainingSec = (remainingSec - 1).coerceAtLeast(0)
            if (remainingSec in 1..5) {
                SoundEffectEngine.playCountdownTick(urgent = remainingSec <= 2)
            }
        }
        if (!isFinished && !isPaused && remainingSec == 0) {
            isFinished = true
            if (score > 0) SoundEffectEngine.playVictory() else SoundEffectEngine.playWrong()
            onRecordSession(
                GameMode.ARCADE_OPERATOR, difficulty,
                60, 60,
                correctCount, wrongCount, score, maxCombo, 2, attempts.toList()
            ) { summary = it }
        }
    }

    LaunchedEffect(flashColor) {
        if (flashColor != null) {
            delay(200L)
            flashColor = null
        }
    }

    if (isFinished) {
        ArcadeSummaryView(
            title = "Operator Rush",
            summary = summary,
            highScore = maxOf(highScore, score),
            isNewRecord = score > highScore && score > 0,
            mascotId = mascotId, hatId = hatId, colorId = colorId, fxId = fxId,
            onPlayAgain = { restartKey++ },
            onExit = onExit,
            modifier = modifier
        )
        return
    }

    val stageBorder by animateColorAsState(
        targetValue = flashColor ?: palette.border,
        animationSpec = tween(140),
        label = "op_border"
    )

    Box(modifier = modifier.fillMaxSize()) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(320.dp)
                .background(
                    Brush.verticalGradient(
                        listOf(
                            palette.coral.copy(alpha = if (palette.isDark) 0.14f else 0.08f),
                            Color.Transparent
                        )
                    )
                )
        )

        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding()
                .padding(horizontal = 18.dp, vertical = 10.dp)
                .testTag("operator_rush_screen"),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                PausePillButton(onClick = { isPaused = true })
                Surface(
                    shape = RoundedCornerShape(50),
                    color = if (remainingSec <= 10) palette.coralSoft else palette.subtleSurface
                ) {
                    Text(
                        text = "0:${remainingSec.toString().padStart(2, '0')}",
                        style = MaterialTheme.typography.titleMedium.copy(
                            fontFamily = JetBrainsMonoFontFamily,
                            fontWeight = FontWeight.Bold
                        ),
                        color = if (remainingSec <= 10) palette.coralDeep else MaterialTheme.colorScheme.onSurface,
                        modifier = Modifier.padding(horizontal = 15.dp, vertical = 6.dp)
                    )
                }
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
                    HighScorePill(score = score, highScore = highScore)
                    Surface(shape = RoundedCornerShape(12.dp), color = palette.coralSoft) {
                        Text(
                            text = "$score",
                            color = palette.coralDeep,
                            style = MaterialTheme.typography.labelLarge.copy(
                                fontFamily = JetBrainsMonoFontFamily,
                                fontWeight = FontWeight.ExtraBold
                            ),
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                        )
                    }
                }
            }

            Column(
                modifier = Modifier.fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                MascotAvatar2D(
                    mascotId = mascotId,
                    mood = if (flashColor == palette.coral) PipMood.OOPS else if (combo >= 5) PipMood.FEVER else PipMood.FOCUSED,
                    hatId = hatId, colorId = colorId, fxId = fxId,
                    size = 78.dp,
                    reactionNonce = reactionNonce
                )
                CleanCard(
                    borderColor = stageBorder,
                    cornerRadius = 28.dp,
                    contentPadding = PaddingValues(vertical = 32.dp, horizontal = 18.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(
                            text = if (combo >= 3) "${combo}× COMBO · PICK THE OPERATOR" else "CHOOSE THE MISSING OPERATOR",
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontWeight = FontWeight.ExtraBold,
                                letterSpacing = 0.8.sp
                            ),
                            color = if (combo >= 3) palette.amberDeep else MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Spacer(Modifier.height(14.dp))
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Text(
                                text = "${puzzle.left}",
                                style = MaterialTheme.typography.displayMedium.copy(
                                    fontFamily = JetBrainsMonoFontFamily,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 34.sp
                                )
                            )
                            Surface(
                                shape = RoundedCornerShape(14.dp),
                                color = palette.coralSoft,
                                border = BorderStroke(1.5.dp, palette.coral)
                            ) {
                                Text(
                                    text = "?",
                                    color = palette.coralDeep,
                                    style = MaterialTheme.typography.headlineMedium.copy(
                                        fontFamily = JetBrainsMonoFontFamily,
                                        fontWeight = FontWeight.ExtraBold
                                    ),
                                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 4.dp)
                                )
                            }
                            Text(
                                text = "${puzzle.right}  =  ${puzzle.result}",
                                style = MaterialTheme.typography.displayMedium.copy(
                                    fontFamily = JetBrainsMonoFontFamily,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 34.sp
                                )
                            )
                        }
                    }
                }
            }

            // 2×2 Chunky Operator Buttons
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 10.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                val pickOp: (OperationType) -> Unit = { chosen ->
                    if (!isPaused && !isFinished) {
                        if (hapticsEnabled) haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                        val ok = chosen == puzzle.answerOp
                        val now = System.currentTimeMillis()
                        val responseMs = (now - puzzleShownAtMs).coerceIn(200L, 10_000L)
                        attempts.add(OperationAttemptRecord(puzzle.answerOp, ok, responseMs))
                        reactionNonce++
                        if (ok) {
                            correctCount++
                            combo++
                            maxCombo = maxOf(maxCombo, combo)
                            val mult = if (combo >= 10) 3 else if (combo >= 5) 2 else 1
                            score += (12 * difficulty.scoreMultiplier * mult).roundToInt()
                            flashColor = palette.emerald
                            if (combo == 5 || combo == 10) SoundEffectEngine.playFever() else SoundEffectEngine.playCorrect(combo)
                        } else {
                            wrongCount++
                            combo = 0
                            flashColor = palette.coral
                            SoundEffectEngine.playWrong()
                        }
                        puzzle = nextOpPuzzle()
                        puzzleShownAtMs = now
                    }
                }

                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    ChunkyButton(
                        text = "+",
                        containerColor = palette.emerald,
                        lipColor = palette.emeraldDeep,
                        height = 68.dp,
                        testTag = "op_btn_add",
                        onClick = { pickOp(OperationType.ADD) },
                        modifier = Modifier.weight(1f)
                    )
                    ChunkyButton(
                        text = "−",
                        containerColor = palette.sky,
                        lipColor = palette.skyDeep,
                        height = 68.dp,
                        testTag = "op_btn_sub",
                        onClick = { pickOp(OperationType.SUB) },
                        modifier = Modifier.weight(1f)
                    )
                }
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    ChunkyButton(
                        text = "×",
                        containerColor = palette.indigo,
                        lipColor = Color(0xFF3730A3),
                        height = 68.dp,
                        testTag = "op_btn_mul",
                        onClick = { pickOp(OperationType.MUL) },
                        modifier = Modifier.weight(1f)
                    )
                    ChunkyButton(
                        text = "÷",
                        containerColor = palette.amber,
                        lipColor = palette.amberDeep,
                        height = 68.dp,
                        testTag = "op_btn_div",
                        onClick = { pickOp(OperationType.DIV) },
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        }

        GamePauseOverlay(
            visible = isPaused && !isFinished,
            gameTitle = "Operator Rush · ${difficulty.label}",
            score = score,
            highScore = highScore,
            mascotId = mascotId,
            hatId = hatId,
            colorId = colorId,
            fxId = fxId,
            soundEnabled = soundEnabled,
            hapticsEnabled = hapticsEnabled,
            onToggleSound = onToggleSound,
            onToggleHaptics = onToggleHaptics,
            onResume = { isPaused = false },
            onRestart = { restartKey++ },
            onQuit = onExit
        )
    }
}

// =================================================================================
// SHARED ARCADE SUMMARY VIEW (Confetti + Active Mascot + New Record Celebration!)
// =================================================================================

@Composable
fun ArcadeSummaryView(
    title: String,
    summary: SessionSummaryResult?,
    highScore: Int = 0,
    isNewRecord: Boolean = false,
    mascotId: String,
    hatId: String,
    colorId: String,
    fxId: String,
    onPlayAgain: () -> Unit,
    onExit: () -> Unit,
    modifier: Modifier = Modifier
) {
    val palette = LocalNumSparkPalette.current
    val context = LocalContext.current
    Box(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .statusBarsPadding()
            .navigationBarsPadding()
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 18.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(15.dp)
        ) {
            Spacer(Modifier.height(6.dp))
            MascotAvatar2D(
                mascotId = mascotId,
                mood = if ((summary?.score ?: 1) > 0) PipMood.VICTORY else PipMood.IDLE,
                hatId = hatId,
                colorId = colorId,
                fxId = fxId,
                size = 116.dp
            )
            if (isNewRecord) {
                Surface(shape = RoundedCornerShape(50), color = palette.amberSoft) {
                    Row(
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(Icons.Rounded.EmojiEvents, null, tint = palette.amber, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(5.dp))
                        Text(
                            text = "NEW HIGH SCORE!",
                            color = palette.amberDeep,
                            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.ExtraBold)
                        )
                    }
                }
            }
            Text(
                text = "$title Complete!",
                style = MaterialTheme.typography.headlineMedium.copy(
                    fontFamily = NunitoFontFamily,
                    fontWeight = FontWeight.ExtraBold
                ),
                color = MaterialTheme.colorScheme.onBackground,
                textAlign = TextAlign.Center
            )

            if (summary != null) {
                CleanCard(modifier = Modifier.fillMaxWidth()) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceEvenly
                    ) {
                        SummaryStatItem("Score", "${summary.score}", palette.emeraldDeep)
                        SummaryStatItem("High Score", "$highScore", palette.amberDeep)
                        SummaryStatItem("Accuracy", "${summary.accuracyPercent}%", palette.skyDeep)
                    }
                    Spacer(Modifier.height(14.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceEvenly
                    ) {
                        SummaryStatItem("Solved", "${summary.correctCount}", MaterialTheme.colorScheme.onSurface)
                        SummaryStatItem("XP Earned", "+${summary.xpEarned}", palette.indigoDeep)
                        SummaryStatItem("Coins", "+${summary.coinsEarned}", palette.skyDeep)
                    }
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                ChunkyButton(
                    text = "Play Again",
                    leadingIcon = Icons.Rounded.Refresh,
                    onClick = {
                        SoundEffectEngine.playTap()
                        onPlayAgain()
                    },
                    testTag = "arcade_play_again",
                    modifier = Modifier.weight(1f)
                )
                if (summary != null) {
                    ChunkyButton(
                        text = "Share",
                        leadingIcon = Icons.Rounded.Share,
                        containerColor = palette.sky,
                        lipColor = palette.skyDeep,
                        onClick = {
                            SoundEffectEngine.playTap()
                            ShareResultHelper.shareScoreCard(
                                context = context,
                                modeLabel = title,
                                score = summary.score,
                                accuracyPercent = summary.accuracyPercent,
                                solvedCount = summary.correctCount,
                                qpm = summary.qpm,
                                maxCombo = summary.maxCombo,
                                medalLabel = if (isNewRecord) "NEW RECORD!" else null
                            )
                        },
                        testTag = "arcade_share_button",
                        modifier = Modifier.weight(0.68f)
                    )
                }
            }
            Surface(
                onClick = {
                    SoundEffectEngine.playTap()
                    onExit()
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(50.dp)
                    .testTag("arcade_done_button"),
                shape = RoundedCornerShape(16.dp),
                color = palette.subtleSurface
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Text(
                        text = "Back to Games Hub",
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                        color = MaterialTheme.colorScheme.onSurface
                    )
                }
            }
        }
        ConfettiBurstOverlay(triggerKey = if (summary != null && summary.score > 0) 1 else 0)
    }
}

@Composable
private fun SummaryStatItem(label: String, value: String, color: Color) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(
            text = value,
            color = color,
            style = MaterialTheme.typography.titleLarge.copy(
                fontFamily = JetBrainsMonoFontFamily,
                fontWeight = FontWeight.Bold
            )
        )
        Text(
            text = label,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            style = MaterialTheme.typography.labelSmall
        )
    }
}
