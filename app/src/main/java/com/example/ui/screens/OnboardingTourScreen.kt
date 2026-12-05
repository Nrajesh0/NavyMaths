package com.example.ui.screens

import android.Manifest
import android.app.TimePickerDialog
import android.content.pm.PackageManager
import android.os.Build
import android.text.format.DateFormat
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedContent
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
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.automirrored.rounded.Backspace
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Bolt
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.LocalFireDepartment
import androidx.compose.material.icons.rounded.NotificationsActive
import androidx.compose.material.icons.rounded.NotificationsOff
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import com.example.audio.SoundEffectEngine
import com.example.data.local.UserProfileEntity
import com.example.data.model.Difficulty
import com.example.data.model.GameCatalog
import com.example.notifications.DailyReminderScheduler
import com.example.ui.components.ChunkyButton
import com.example.ui.components.CleanCard
import com.example.ui.components.ConfettiBurstOverlay
import com.example.ui.components.MascotAvatar2D
import com.example.ui.components.PipMood
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.ui.theme.LocalNumSparkPalette
import com.example.ui.theme.NunitoFontFamily
import kotlinx.coroutines.delay

private data class CalibrationPrompt(
    val expression: String,
    val answer: Int,
    val tip: String
)

private val calibrationPrompts = listOf(
    CalibrationPrompt("14 + 19", 33, "Add 20, subtract 1 -> 33"),
    CalibrationPrompt("8 × 7", 56, "56 = 7 × 8 (5, 6, 7, 8!)"),
    CalibrationPrompt("25% of 48", 12, "25% is simply ÷ 4 -> 48 ÷ 4 = 12")
)

private data class ReminderTimePreset(
    val label: String,
    val subtitle: String,
    val hour: Int,
    val minute: Int
)

private val reminderTimePresets = listOf(
    ReminderTimePreset("7:30 AM", "Morning", 7, 30),
    ReminderTimePreset("5:00 PM", "Evening", 17, 0),
    ReminderTimePreset("8:00 PM", "Night", 20, 0)
)

@Composable
fun OnboardingTourScreen(
    profile: UserProfileEntity,
    onComplete: (
        displayName: String,
        dailyGoalMinutes: Int,
        recommendedDifficulty: Difficulty,
        reminderEnabled: Boolean,
        reminderHour: Int,
        reminderMinute: Int
    ) -> Unit,
    modifier: Modifier = Modifier
) {
    val palette = LocalNumSparkPalette.current
    val context = LocalContext.current
    val haptic = LocalHapticFeedback.current
    val focusManager = LocalFocusManager.current

    var step by remember { mutableIntStateOf(0) } // 0: Welcome, 1: Daily Goal, 2: Reminder, 3: Live Calibration
    var nameDraft by remember { mutableStateOf(if (profile.displayName == "Speedster") "" else profile.displayName) }
    var selectedGoalMinutes by remember { mutableIntStateOf(profile.dailyGoalMinutes.takeIf { it in listOf(5, 10, 15, 25) } ?: 10) }
    var reminderEnabled by remember { mutableStateOf(profile.reminderEnabled) }
    var reminderHour by remember { mutableIntStateOf(profile.reminderHour) }
    var reminderMinute by remember { mutableIntStateOf(profile.reminderMinute) }
    var notificationStatusNote by remember { mutableStateOf<String?>(null) }

    // Calibration state
    var calIndex by remember { mutableIntStateOf(0) }
    var calInput by remember { mutableStateOf("") }
    var calCorrect by remember { mutableIntStateOf(0) }
    var calTotalMs by remember { mutableLongStateOf(0L) }
    var calPromptStartMs by remember { mutableLongStateOf(System.currentTimeMillis()) }
    var calDone by remember { mutableStateOf(false) }
    var calFeedback by remember { mutableStateOf<Boolean?>(null) } // true=correct, false=wrong
    var mascotReaction by remember { mutableIntStateOf(0) }
    var celebrationKey by remember { mutableIntStateOf(0) }

    val permissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted) {
            reminderEnabled = true
            DailyReminderScheduler.scheduleDailyReminder(context, reminderHour, reminderMinute)
            notificationStatusNote = "Scheduled for ${DailyReminderScheduler.formatTimeLabel(reminderHour, reminderMinute)}"
            SoundEffectEngine.playVictory()
            mascotReaction++
        } else {
            reminderEnabled = false
            notificationStatusNote = "Notifications off — enable anytime in Settings"
            SoundEffectEngine.playTap()
        }
    }

    fun requestOrEnableReminder(hour: Int, minute: Int) {
        reminderHour = hour
        reminderMinute = minute
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            val hasPerm = ContextCompat.checkSelfPermission(
                context,
                Manifest.permission.POST_NOTIFICATIONS
            ) == PackageManager.PERMISSION_GRANTED
            if (hasPerm) {
                reminderEnabled = true
                DailyReminderScheduler.scheduleDailyReminder(context, hour, minute)
                notificationStatusNote = "Scheduled for ${DailyReminderScheduler.formatTimeLabel(hour, minute)}"
                SoundEffectEngine.playVictory()
                mascotReaction++
            } else {
                permissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
            }
        } else {
            reminderEnabled = true
            DailyReminderScheduler.scheduleDailyReminder(context, hour, minute)
            notificationStatusNote = "Scheduled for ${DailyReminderScheduler.formatTimeLabel(hour, minute)}"
            SoundEffectEngine.playVictory()
            mascotReaction++
        }
    }

    LaunchedEffect(step) {
        if (step == 3 && !calDone) {
            calPromptStartMs = System.currentTimeMillis()
        }
    }

    LaunchedEffect(calFeedback) {
        if (calFeedback != null) {
            delay(360L)
            calFeedback = null
        }
    }

    BackHandler {
        if (step > 0 && !calDone) {
            SoundEffectEngine.playTap()
            step--
        }
    }

    val resolvedName = nameDraft.trim().ifBlank { "Speedster" }
    val recommendedDifficulty = remember(calCorrect, calTotalMs, calDone) {
        val avgMs = if (calCorrect > 0) calTotalMs / calCorrect else 5000L
        when {
            calCorrect == 3 && avgMs < 2600L -> Difficulty.HARD
            calCorrect >= 2 -> Difficulty.MEDIUM
            else -> Difficulty.EASY
        }
    }

    val progressFraction by animateFloatAsState(
        targetValue = (step + 1) / 4f,
        animationSpec = spring(stiffness = Spring.StiffnessMediumLow),
        label = "tour_progress"
    )

    val infinite = rememberInfiniteTransition(label = "tour_glow")
    val glowPulse by infinite.animateFloat(
        initialValue = 0.14f,
        targetValue = 0.28f,
        animationSpec = infiniteRepeatable(tween(2400, easing = FastOutSlowInEasing), RepeatMode.Reverse),
        label = "glow_pulse"
    )

    val activeMascotMood = when {
        calDone -> PipMood.VICTORY
        calFeedback == true -> PipMood.CHEER
        calFeedback == false -> PipMood.OOPS
        step == 3 -> PipMood.FOCUSED
        else -> PipMood.IDLE
    }

    val speechPrompt = when (step) {
        0 -> if (nameDraft.isBlank()) "Hey! I'm Pip. What's your name?" else "Hey $resolvedName! Ready to start?"
        1 -> "How many minutes a day?"
        2 -> "Want a daily reminder?"
        else -> when {
            calDone -> "All set, $resolvedName! Starting pace: ${recommendedDifficulty.label}."
            calFeedback == true -> "Fast!"
            calFeedback == false -> calibrationPrompts[calIndex].tip
            else -> "3 quick warm-up questions."
        }
    }

    fun finishCalibrationPrompt(typed: String) {
        val prompt = calibrationPrompts[calIndex]
        val parsed = typed.toIntOrNull()
        val now = System.currentTimeMillis()
        if (parsed == prompt.answer) {
            calCorrect++
            calTotalMs += (now - calPromptStartMs).coerceIn(300L, 12_000L)
            calFeedback = true
            mascotReaction++
            SoundEffectEngine.playCorrect(calCorrect)
            if (profile.hapticsEnabled) haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
            calInput = ""
            if (calIndex + 1 >= calibrationPrompts.size) {
                calDone = true
                celebrationKey++
                SoundEffectEngine.playVictory()
            } else {
                calIndex++
                calPromptStartMs = System.currentTimeMillis()
            }
        } else if (typed.length >= prompt.answer.toString().length) {
            calFeedback = false
            SoundEffectEngine.playWrong()
            calInput = ""
            if (calIndex + 1 >= calibrationPrompts.size) {
                calDone = true
                celebrationKey++
                SoundEffectEngine.playVictory()
            } else {
                calIndex++
                calPromptStartMs = System.currentTimeMillis()
            }
        }
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .testTag("onboarding_tour_screen")
    ) {
        // Modern ambient electric-blue top radial aura
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(340.dp)
                .background(
                    Brush.verticalGradient(
                        colors = listOf(
                            palette.emerald.copy(alpha = glowPulse),
                            palette.sky.copy(alpha = glowPulse * 0.45f),
                            Color.Transparent
                        )
                    )
                )
        )

        Column(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 560.dp)
                .align(Alignment.Center)
                .statusBarsPadding()
                .navigationBarsPadding()
                .padding(horizontal = 20.dp, vertical = 10.dp),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            // Top progress header
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                if (step > 0 && !calDone) {
                    IconButton(
                        onClick = {
                            SoundEffectEngine.playTap()
                            step--
                        },
                        modifier = Modifier
                            .size(44.dp)
                            .testTag("tour_back_btn")
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                            contentDescription = "Previous step",
                            tint = MaterialTheme.colorScheme.onBackground
                        )
                    }
                } else {
                    Spacer(Modifier.size(44.dp))
                }

                // Spring-animated pill progress bar
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .height(8.dp)
                        .clip(RoundedCornerShape(50))
                        .background(palette.subtleSurface)
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth(progressFraction)
                            .height(8.dp)
                            .clip(RoundedCornerShape(50))
                            .background(
                                Brush.horizontalGradient(listOf(palette.emerald, palette.sky))
                            )
                    )
                }

                Surface(
                    onClick = {
                        SoundEffectEngine.playTap()
                        onComplete(
                            resolvedName,
                            selectedGoalMinutes,
                            Difficulty.MEDIUM,
                            reminderEnabled,
                            reminderHour,
                            reminderMinute
                        )
                    },
                    shape = RoundedCornerShape(10.dp),
                    color = Color.Transparent,
                    modifier = Modifier.testTag("tour_skip_btn")
                ) {
                    Text(
                        text = "Skip",
                        style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp)
                    )
                }
            }

            // Center interactive mascot stage + animated step card
            Column(
                modifier = Modifier
                    .weight(1f)
                    .verticalScroll(rememberScrollState()),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                Spacer(Modifier.height(4.dp))

                // Living Companion Stage (Cloud Sky default!)
                Box(
                    modifier = Modifier
                        .size(if (step == 3 && !calDone) 96.dp else 118.dp)
                        .clip(CircleShape)
                        .background(
                            Brush.radialGradient(
                                listOf(
                                    palette.emerald.copy(alpha = 0.24f),
                                    palette.sky.copy(alpha = 0.08f),
                                    Color.Transparent
                                )
                            )
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    MascotAvatar2D(
                        mascotId = profile.equippedMascotId,
                        mood = activeMascotMood,
                        hatId = profile.equippedHatId,
                        colorId = profile.equippedColorId,
                        fxId = profile.equippedFxId,
                        size = if (step == 3 && !calDone) 86.dp else 108.dp,
                        reactionNonce = mascotReaction
                    )
                }

                // Mascot Speech Bubble
                Surface(
                    shape = RoundedCornerShape(18.dp),
                    color = MaterialTheme.colorScheme.surface,
                    border = BorderStroke(1.dp, palette.emerald.copy(alpha = 0.35f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = speechPrompt,
                        style = MaterialTheme.typography.bodyMedium.copy(
                            fontFamily = NunitoFontFamily,
                            fontWeight = FontWeight.Bold
                        ),
                        color = MaterialTheme.colorScheme.onSurface,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp)
                    )
                }

                // Step-specific content with spring slide transitions
                AnimatedContent(
                    targetState = step,
                    transitionSpec = {
                        (slideInHorizontally { it / 3 } + fadeIn(tween(240))) togetherWith
                            (slideOutHorizontally { -it / 3 } + fadeOut(tween(180)))
                    },
                    label = "tour_step_content",
                    modifier = Modifier.fillMaxWidth()
                ) { activeStep ->
                    when (activeStep) {
                        0 -> TourWelcomeStep(
                            nameDraft = nameDraft,
                            onNameChange = { if (it.length <= 18) nameDraft = it },
                            onDoneIme = {
                                focusManager.clearFocus()
                                SoundEffectEngine.playLessonStep()
                                step = 1
                            }
                        )

                        1 -> TourDailyGoalStep(
                            selectedMinutes = selectedGoalMinutes,
                            onSelectMinutes = { mins ->
                                SoundEffectEngine.playLessonStep()
                                selectedGoalMinutes = mins
                                mascotReaction++
                            }
                        )

                        2 -> TourReminderStep(
                            reminderEnabled = reminderEnabled,
                            selectedHour = reminderHour,
                            selectedMinute = reminderMinute,
                            statusNote = notificationStatusNote,
                            onSelectTime = { h, m ->
                                SoundEffectEngine.playTap()
                                reminderHour = h
                                reminderMinute = m
                                if (reminderEnabled) {
                                    DailyReminderScheduler.scheduleDailyReminder(context, h, m)
                                    notificationStatusNote = "Scheduled for ${DailyReminderScheduler.formatTimeLabel(h, m)}"
                                }
                            },
                            onEnableReminder = { requestOrEnableReminder(reminderHour, reminderMinute) },
                            onDisableReminder = {
                                reminderEnabled = false
                                DailyReminderScheduler.cancelDailyReminder(context)
                                notificationStatusNote = "Reminders paused"
                                SoundEffectEngine.playTap()
                            }
                        )

                        else -> TourCalibrationStep(
                            calDone = calDone,
                            promptIndex = calIndex,
                            prompt = calibrationPrompts[calIndex],
                            typedInput = calInput,
                            feedback = calFeedback,
                            correctCount = calCorrect,
                            recommendedDifficulty = recommendedDifficulty,
                            onDigit = { d ->
                                if (calInput.length < 4 && !calDone) {
                                    if (profile.hapticsEnabled) haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                    SoundEffectEngine.playTap()
                                    val next = calInput + d
                                    calInput = next
                                    val expected = calibrationPrompts[calIndex].answer.toString()
                                    if (next == expected || next.length >= expected.length) {
                                        finishCalibrationPrompt(next)
                                    }
                                }
                            },
                            onBackspace = {
                                if (calInput.isNotEmpty()) {
                                    SoundEffectEngine.playTap()
                                    calInput = calInput.dropLast(1)
                                }
                            }
                        )
                    }
                }
            }

            // Bottom primary CTA
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 10.dp, bottom = 6.dp)
            ) {
                when (step) {
                    0 -> ChunkyButton(
                        text = "Next",
                        leadingIcon = Icons.AutoMirrored.Rounded.ArrowForward,
                        onClick = {
                            focusManager.clearFocus()
                            SoundEffectEngine.playLessonStep()
                            mascotReaction++
                            step = 1
                        },
                        testTag = "tour_next_step_0",
                        modifier = Modifier.fillMaxWidth()
                    )

                    1 -> ChunkyButton(
                        text = "Set $selectedGoalMinutes min Goal",
                        leadingIcon = Icons.Rounded.LocalFireDepartment,
                        onClick = {
                            SoundEffectEngine.playLessonStep()
                            mascotReaction++
                            step = 2
                        },
                        testTag = "tour_next_step_1",
                        modifier = Modifier.fillMaxWidth()
                    )

                    2 -> ChunkyButton(
                        text = "Continue",
                        leadingIcon = Icons.Rounded.Bolt,
                        onClick = {
                            SoundEffectEngine.playLessonStep()
                            mascotReaction++
                            step = 3
                        },
                        testTag = "tour_next_step_2",
                        modifier = Modifier.fillMaxWidth()
                    )

                    else -> if (calDone) {
                        ChunkyButton(
                            text = "Start (+60 Coins)",
                            leadingIcon = Icons.Rounded.AutoAwesome,
                            onClick = {
                                onComplete(
                                    resolvedName,
                                    selectedGoalMinutes,
                                    recommendedDifficulty,
                                    reminderEnabled,
                                    reminderHour,
                                    reminderMinute
                                )
                            },
                            testTag = "tour_finish_button",
                            modifier = Modifier.fillMaxWidth()
                        )
                    } else {
                        Text(
                            text = "Question ${calIndex + 1} / ${calibrationPrompts.size}",
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            textAlign = TextAlign.Center,
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 8.dp)
                        )
                    }
                }
            }
        }

        ConfettiBurstOverlay(triggerKey = celebrationKey)
    }
}

@Composable
private fun TourWelcomeStep(
    nameDraft: String,
    onNameChange: (String) -> Unit,
    onDoneIme: () -> Unit
) {
    val palette = LocalNumSparkPalette.current
    CleanCard(contentPadding = PaddingValues(16.dp)) {
        Text(
            text = "Your Name",
            style = MaterialTheme.typography.titleMedium.copy(
                fontFamily = NunitoFontFamily,
                fontWeight = FontWeight.ExtraBold
            ),
            color = MaterialTheme.colorScheme.onSurface
        )
        Spacer(Modifier.height(8.dp))
        OutlinedTextField(
            value = nameDraft,
            onValueChange = onNameChange,
            singleLine = true,
            placeholder = { Text("Speedster") },
            keyboardOptions = KeyboardOptions(
                capitalization = KeyboardCapitalization.Words,
                imeAction = ImeAction.Done
            ),
            keyboardActions = KeyboardActions(onDone = { onDoneIme() }),
            shape = RoundedCornerShape(14.dp),
            colors = OutlinedTextFieldDefaults.colors(
                focusedBorderColor = palette.emerald,
                unfocusedBorderColor = palette.border
            ),
            modifier = Modifier
                .fillMaxWidth()
                .testTag("tour_name_input")
        )
    }
}

@Composable
private fun TourDailyGoalStep(
    selectedMinutes: Int,
    onSelectMinutes: (Int) -> Unit
) {
    val palette = LocalNumSparkPalette.current
    val goals = listOf(
        Triple(5, "Casual", "Light warm-up"),
        Triple(10, "Steady", "Balanced pace"),
        Triple(15, "Focused", "Faster speed"),
        Triple(25, "Exam Prep", "Quant pace")
    )

    Column(verticalArrangement = Arrangement.spacedBy(9.dp)) {
        goals.forEach { (mins, label, desc) ->
            val selected = selectedMinutes == mins
            val problems = GameCatalog.dailyGoalSolvedTarget(mins)
            Surface(
                onClick = { onSelectMinutes(mins) },
                shape = RoundedCornerShape(18.dp),
                color = if (selected) palette.emeraldSoft else MaterialTheme.colorScheme.surface,
                border = BorderStroke(
                    width = if (selected) 1.8.dp else 1.dp,
                    color = if (selected) palette.emerald else palette.border
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("tour_goal_$mins")
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 13.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Text(
                                text = "$mins min / day",
                                style = MaterialTheme.typography.titleMedium.copy(
                                    fontFamily = NunitoFontFamily,
                                    fontWeight = FontWeight.ExtraBold
                                ),
                                color = if (selected) palette.emeraldDeep else MaterialTheme.colorScheme.onSurface
                            )
                            Surface(
                                shape = RoundedCornerShape(8.dp),
                                color = if (selected) palette.emerald else palette.subtleSurface
                            ) {
                                Text(
                                    text = label,
                                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.ExtraBold),
                                    color = if (selected) Color.White else MaterialTheme.colorScheme.onSurfaceVariant,
                                    modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp)
                                )
                            }
                        }
                        Spacer(Modifier.height(2.dp))
                        Text(
                            text = desc,
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    Text(
                        text = "$problems Qs",
                        style = MaterialTheme.typography.titleSmall.copy(
                            fontFamily = JetBrainsMonoFontFamily,
                            fontWeight = FontWeight.ExtraBold
                        ),
                        color = if (selected) palette.emeraldDeep else MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }
    }
}

@Composable
private fun TourReminderStep(
    reminderEnabled: Boolean,
    selectedHour: Int,
    selectedMinute: Int,
    statusNote: String?,
    onSelectTime: (Int, Int) -> Unit,
    onEnableReminder: () -> Unit,
    onDisableReminder: () -> Unit
) {
    val palette = LocalNumSparkPalette.current
    val context = LocalContext.current
    val isPreset = reminderTimePresets.any { it.hour == selectedHour && it.minute == selectedMinute }

    fun openCustomPicker() {
        SoundEffectEngine.playTap()
        TimePickerDialog(
            context,
            { _, hourOfDay, minute ->
                onSelectTime(hourOfDay, minute)
            },
            selectedHour,
            selectedMinute,
            DateFormat.is24HourFormat(context)
        ).show()
    }

    CleanCard(contentPadding = PaddingValues(16.dp)) {
        Text(
            text = "Reminder Time",
            style = MaterialTheme.typography.titleMedium.copy(
                fontFamily = NunitoFontFamily,
                fontWeight = FontWeight.ExtraBold
            ),
            color = MaterialTheme.colorScheme.onSurface
        )
        Spacer(Modifier.height(10.dp))

        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                reminderTimePresets.take(2).forEach { preset ->
                    val isSel = selectedHour == preset.hour && selectedMinute == preset.minute
                    Surface(
                        onClick = { onSelectTime(preset.hour, preset.minute) },
                        shape = RoundedCornerShape(14.dp),
                        color = if (isSel) palette.emeraldSoft else palette.subtleSurface,
                        border = BorderStroke(
                            if (isSel) 1.6.dp else 1.dp,
                            if (isSel) palette.emerald else palette.border
                        ),
                        modifier = Modifier
                            .weight(1f)
                            .testTag("tour_time_${preset.hour}_${preset.minute}")
                    ) {
                        Column(modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp)) {
                            Text(
                                text = preset.label,
                                style = MaterialTheme.typography.titleSmall.copy(
                                    fontFamily = JetBrainsMonoFontFamily,
                                    fontWeight = FontWeight.ExtraBold
                                ),
                                color = if (isSel) palette.emeraldDeep else MaterialTheme.colorScheme.onSurface
                            )
                            Text(
                                text = preset.subtitle,
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                val third = reminderTimePresets[2]
                val isThirdSel = selectedHour == third.hour && selectedMinute == third.minute
                Surface(
                    onClick = { onSelectTime(third.hour, third.minute) },
                    shape = RoundedCornerShape(14.dp),
                    color = if (isThirdSel) palette.emeraldSoft else palette.subtleSurface,
                    border = BorderStroke(
                        if (isThirdSel) 1.6.dp else 1.dp,
                        if (isThirdSel) palette.emerald else palette.border
                    ),
                    modifier = Modifier
                        .weight(1f)
                        .testTag("tour_time_${third.hour}_${third.minute}")
                ) {
                    Column(modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp)) {
                        Text(
                            text = third.label,
                            style = MaterialTheme.typography.titleSmall.copy(
                                fontFamily = JetBrainsMonoFontFamily,
                                fontWeight = FontWeight.ExtraBold
                            ),
                            color = if (isThirdSel) palette.emeraldDeep else MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = third.subtitle,
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }

                val isCustomSel = !isPreset
                Surface(
                    onClick = ::openCustomPicker,
                    shape = RoundedCornerShape(14.dp),
                    color = if (isCustomSel) palette.emeraldSoft else palette.subtleSurface,
                    border = BorderStroke(
                        if (isCustomSel) 1.6.dp else 1.dp,
                        if (isCustomSel) palette.emerald else palette.border
                    ),
                    modifier = Modifier
                        .weight(1f)
                        .testTag("tour_time_custom")
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column {
                            Text(
                                text = if (isCustomSel) {
                                    DailyReminderScheduler.formatTimeLabel(selectedHour, selectedMinute)
                                } else {
                                    "Custom"
                                },
                                style = MaterialTheme.typography.titleSmall.copy(
                                    fontFamily = JetBrainsMonoFontFamily,
                                    fontWeight = FontWeight.ExtraBold
                                ),
                                color = if (isCustomSel) palette.emeraldDeep else MaterialTheme.colorScheme.onSurface
                            )
                            Text(
                                text = "Pick time",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        Icon(
                            imageVector = Icons.Rounded.Schedule,
                            contentDescription = "Pick custom time",
                            tint = if (isCustomSel) palette.emeraldDeep else MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }
            }
        }

        Spacer(Modifier.height(14.dp))

        if (reminderEnabled) {
            Surface(
                onClick = onDisableReminder,
                shape = RoundedCornerShape(14.dp),
                color = palette.emeraldSoft,
                border = BorderStroke(1.2.dp, palette.emerald),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp)
                    .testTag("tour_reminder_enabled_pill")
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.Center,
                    modifier = Modifier.padding(horizontal = 12.dp)
                ) {
                    Icon(Icons.Rounded.CheckCircle, null, tint = palette.emeraldDeep, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(8.dp))
                    Text(
                        text = "On · ${DailyReminderScheduler.formatTimeLabel(selectedHour, selectedMinute)}",
                        style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.ExtraBold),
                        color = palette.emeraldDeep
                    )
                }
            }
        } else {
            ChunkyButton(
                text = "Turn On Reminders",
                leadingIcon = Icons.Rounded.NotificationsActive,
                containerColor = palette.sky,
                lipColor = palette.skyDeep,
                height = 48.dp,
                onClick = onEnableReminder,
                testTag = "tour_enable_reminder_btn",
                modifier = Modifier.fillMaxWidth()
            )
        }

        if (statusNote != null) {
            Spacer(Modifier.height(8.dp))
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Icon(
                    imageVector = if (reminderEnabled) Icons.Rounded.NotificationsActive else Icons.Rounded.NotificationsOff,
                    contentDescription = null,
                    tint = if (reminderEnabled) palette.emeraldDeep else MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.size(15.dp)
                )
                Text(
                    text = statusNote,
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}

@Composable
private fun TourCalibrationStep(
    calDone: Boolean,
    promptIndex: Int,
    prompt: CalibrationPrompt,
    typedInput: String,
    feedback: Boolean?,
    correctCount: Int,
    recommendedDifficulty: Difficulty,
    onDigit: (String) -> Unit,
    onBackspace: () -> Unit
) {
    val palette = LocalNumSparkPalette.current

    if (calDone) {
        CleanCard(
            borderColor = palette.emerald.copy(alpha = 0.45f),
            contentPadding = PaddingValues(18.dp)
        ) {
            Column(
                modifier = Modifier.fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Surface(shape = RoundedCornerShape(10.dp), color = palette.emeraldSoft) {
                    Text(
                        text = "READY · $correctCount/3",
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontFamily = JetBrainsMonoFontFamily,
                            fontWeight = FontWeight.ExtraBold
                        ),
                        color = palette.emeraldDeep,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                    )
                }
                Text(
                    text = "Pace: ${recommendedDifficulty.label}",
                    style = MaterialTheme.typography.headlineSmall.copy(
                        fontFamily = NunitoFontFamily,
                        fontWeight = FontWeight.ExtraBold
                    ),
                    color = MaterialTheme.colorScheme.onSurface
                )
                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.padding(top = 4.dp)
                ) {
                    Surface(shape = RoundedCornerShape(10.dp), color = palette.amberSoft) {
                        Text(
                            text = "+60 Coins",
                            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.ExtraBold),
                            color = palette.amberDeep,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                        )
                    }
                    Surface(shape = RoundedCornerShape(10.dp), color = palette.skySoft) {
                        Text(
                            text = "+40 XP",
                            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.ExtraBold),
                            color = palette.skyDeep,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                        )
                    }
                }
            }
        }
        return
    }

    val borderCol = when (feedback) {
        true -> palette.emerald
        false -> palette.coral
        null -> palette.border
    }

    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        CleanCard(
            borderColor = borderCol,
            contentPadding = PaddingValues(vertical = 18.dp, horizontal = 16.dp)
        ) {
            Column(
                modifier = Modifier.fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    repeat(calibrationPrompts.size) { i ->
                        Box(
                            modifier = Modifier
                                .height(6.dp)
                                .width(if (i == promptIndex) 24.dp else 8.dp)
                                .clip(RoundedCornerShape(50))
                                .background(
                                    when {
                                        i < promptIndex -> palette.emerald
                                        i == promptIndex -> palette.sky
                                        else -> palette.subtleSurface
                                    }
                                )
                        )
                    }
                }
                Text(
                    text = prompt.expression,
                    style = MaterialTheme.typography.displaySmall.copy(
                        fontFamily = JetBrainsMonoFontFamily,
                        fontWeight = FontWeight.Bold
                    ),
                    color = MaterialTheme.colorScheme.onSurface
                )
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = palette.subtleSurface,
                    border = BorderStroke(1.2.dp, palette.emerald.copy(alpha = 0.45f)),
                    modifier = Modifier.width(120.dp)
                ) {
                    Text(
                        text = typedInput.ifEmpty { "?" },
                        style = MaterialTheme.typography.headlineSmall.copy(
                            fontFamily = JetBrainsMonoFontFamily,
                            fontWeight = FontWeight.ExtraBold
                        ),
                        color = if (typedInput.isEmpty()) MaterialTheme.colorScheme.onSurfaceVariant else palette.emeraldDeep,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.padding(vertical = 8.dp)
                    )
                }
            }
        }

        // Compact sleek mini keypad
        Surface(
            shape = RoundedCornerShape(20.dp),
            color = palette.subtleSurface,
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier.padding(8.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                val rows = listOf(
                    listOf("1", "2", "3"),
                    listOf("4", "5", "6"),
                    listOf("7", "8", "9")
                )
                rows.forEach { row ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        row.forEach { d ->
                            MiniTourKey(
                                label = d,
                                onClick = { onDigit(d) },
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("tour_key_$d")
                            )
                        }
                    }
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Spacer(Modifier.weight(1f))
                    MiniTourKey(
                        label = "0",
                        onClick = { onDigit("0") },
                        modifier = Modifier
                            .weight(1f)
                            .testTag("tour_key_0")
                    )
                    Surface(
                        onClick = onBackspace,
                        shape = RoundedCornerShape(13.dp),
                        color = MaterialTheme.colorScheme.surface,
                        border = BorderStroke(1.dp, palette.border),
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp)
                            .testTag("tour_key_back")
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Rounded.Backspace,
                                contentDescription = "Backspace",
                                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun MiniTourKey(
    label: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val palette = LocalNumSparkPalette.current
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(13.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, palette.border),
        modifier = modifier.height(48.dp)
    ) {
        Box(contentAlignment = Alignment.Center) {
            Text(
                text = label,
                style = MaterialTheme.typography.titleLarge.copy(
                    fontFamily = JetBrainsMonoFontFamily,
                    fontWeight = FontWeight.Bold
                ),
                color = MaterialTheme.colorScheme.onSurface
            )
        }
    }
}
