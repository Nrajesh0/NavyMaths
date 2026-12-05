package com.example.ui.screens

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Bolt
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.EmojiEvents
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.School
import androidx.compose.material.icons.rounded.TrackChanges
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material.icons.rounded.WavingHand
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
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import kotlinx.coroutines.delay
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.audio.SoundEffectEngine
import com.example.data.local.DailyMissionEntity
import com.example.data.local.OperationStatEntity
import com.example.data.local.UserProfileEntity
import com.example.data.model.CompanionVoice
import com.example.data.model.Difficulty
import com.example.data.model.GameCatalog
import com.example.data.model.OperationType
import com.example.ui.components.ChunkyButton
import com.example.ui.components.CleanCard
import com.example.ui.components.CoinsChip
import com.example.ui.components.MascotAvatar2D
import com.example.ui.components.PipMood
import com.example.ui.components.SegmentedControl
import com.example.ui.components.SettingsGearButton
import com.example.ui.components.StreakChip
import com.example.ui.components.StreakDailyPulseCard
import com.example.ui.components.UnifiedDailyGoalsCard
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.ui.theme.LocalNumSparkPalette
import com.example.ui.theme.NunitoFontFamily
import com.example.viewmodel.QuickDrillConfig

private enum class GoalsTab(val label: String) {
    DAILY("Daily"),
    WEEKLY("Weekly")
}

@Composable
fun HomeScreen(
    profile: UserProfileEntity,
    quickConfig: QuickDrillConfig,
    dailyMissions: List<DailyMissionEntity>,
    weeklyMissions: List<DailyMissionEntity>,
    operationStats: List<OperationStatEntity>,
    heatmapActivity: Map<Long, Int>,
    claimedChestIds: Set<String>,
    completedLessonCount: Int,
    totalLessonCount: Int,
    todayEpochDay: Long,
    showStreakPulse: Boolean,
    onDismissStreakPulse: () -> Unit,
    onOpenSettings: () -> Unit,
    onSelectDifficulty: (Difficulty) -> Unit,
    onSelectDuration: (Int) -> Unit,
    onSelectOperation: (OperationType) -> Unit,
    onStartSpeedDrill: () -> Unit,
    onStartSurvival: () -> Unit,
    onStartDailyChallenge: () -> Unit,
    onStartSmartDrill: (OperationType) -> Unit,
    onOpenExamDojo: () -> Unit,
    onOpenCustomLab: () -> Unit,
    onOpenGamesTab: () -> Unit,
    onClaimDailyChest: (tier: Int, title: String, coins: Int, xp: Int) -> Unit,
    onHighFiveMascot: () -> Unit,
    onClaimMission: (DailyMissionEntity) -> Unit,
    modifier: Modifier = Modifier
) {
    val palette = LocalNumSparkPalette.current
    val haptic = LocalHapticFeedback.current
    val (level, levelProgress) = GameCatalog.calculateLevelFromXp(profile.xp)
    val (bondLevel, bondProgress) = GameCatalog.calculateMascotBond(profile.mascotBondXp)
    val equippedTitle = GameCatalog.rewards.firstOrNull { it.id == profile.equippedTitleId }?.name ?: "Spark Rookie"
    val activeMascot = GameCatalog.getMascotById(profile.equippedMascotId)
    val rawMascotAccent = Color(activeMascot.accentHex)
    val mascotAccent = if (palette.isDark) {
        Color(
            red = (rawMascotAccent.red * 0.58f + 0.42f).coerceIn(0f, 1f),
            green = (rawMascotAccent.green * 0.58f + 0.42f).coerceIn(0f, 1f),
            blue = (rawMascotAccent.blue * 0.58f + 0.42f).coerceIn(0f, 1f),
            alpha = 1f
        )
    } else rawMascotAccent
    val dailyGiftReady = profile.lastMascotGiftDay != todayEpochDay

    // Identify weakest operation for 1-tap Smart Drill (falls back to 60s Mixed Warm-Up)
    val smartTargetOp = remember(operationStats) {
        val eligible = operationStats.filter { it.totalAttempts >= 3 }
        val weakest = eligible.minWithOrNull(
            compareBy<OperationStatEntity> { it.correctAttempts.toDouble() / it.totalAttempts.coerceAtLeast(1) }
                .thenByDescending { it.totalResponseMs.toDouble() / it.totalAttempts.coerceAtLeast(1) }
        )
        OperationType.entries.firstOrNull { it.name == weakest?.operation } ?: OperationType.MIXED
    }

    var ambientSeed by remember { mutableIntStateOf(profile.totalSolved % 5) }
    var trickNonce by remember { mutableIntStateOf(0) }
    var speechLine by remember(activeMascot.id, profile.displayName) {
        mutableStateOf(
            CompanionVoice.homeGreeting(
                mascotId = activeMascot.id,
                userName = profile.displayName,
                streak = profile.currentStreak,
                totalSolved = profile.totalSolved
            )
        )
    }
    var selectedGoalsTab by remember { mutableStateOf(GoalsTab.DAILY) }

    // Show streak spotlight card only on first open of the app, then collapse smoothly
    LaunchedEffect(showStreakPulse) {
        if (showStreakPulse) {
            delay(4_200L)
            onDismissStreakPulse()
        }
    }

    // Gentle autonomous companion chatter so your buddy feels alive on its own
    LaunchedEffect(activeMascot.id, profile.displayName, trickNonce) {
        while (true) {
            delay(11_000L)
            ambientSeed++
            speechLine = CompanionVoice.ambientThought(
                mascotId = activeMascot.id,
                userName = profile.displayName,
                seed = ambientSeed,
                inStudio = false
            )
        }
    }

    val dailyReadyCount = dailyMissions.count { !it.claimed && it.currentCount >= it.targetCount }
    val weeklyReadyCount = weeklyMissions.count { !it.claimed && it.currentCount >= it.targetCount }

    fun triggerCompanionReaction() {
        trickNonce++
        if (profile.hapticsEnabled) haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
        SoundEffectEngine.playMascotJoy(trickNonce)
        speechLine = CompanionVoice.playfulReply(
            mascotId = activeMascot.id,
            userName = profile.displayName,
            nonce = trickNonce
        )
    }

    Box(modifier = modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 580.dp),
            contentPadding = PaddingValues(start = 18.dp, end = 18.dp, top = 8.dp, bottom = 104.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // 0. INTEGRATED TRAIN HEADER (Greeting + Level + Streak + Coins + Settings)
            item {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .statusBarsPadding()
                        .padding(top = 4.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(7.dp),
                        modifier = Modifier.weight(1f)
                    ) {
                        Text(
                            text = "Hi, ${profile.displayName}",
                            style = MaterialTheme.typography.headlineSmall.copy(
                                fontFamily = NunitoFontFamily,
                                fontWeight = FontWeight.ExtraBold
                            ),
                            color = MaterialTheme.colorScheme.onBackground,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.weight(1f, fill = false)
                        )
                        Surface(
                            shape = RoundedCornerShape(8.dp),
                            color = palette.emeraldSoft
                        ) {
                            Text(
                                text = "Lv $level",
                                color = palette.emeraldDeep,
                                style = MaterialTheme.typography.labelSmall.copy(
                                    fontFamily = JetBrainsMonoFontFamily,
                                    fontWeight = FontWeight.ExtraBold
                                ),
                                modifier = Modifier.padding(horizontal = 7.dp, vertical = 3.dp),
                                maxLines = 1
                            )
                        }
                    }

                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        StreakChip(streak = profile.currentStreak)
                        CoinsChip(coins = profile.sparkCoins)
                        SettingsGearButton(
                            onClick = {
                                SoundEffectEngine.playTap()
                                onOpenSettings()
                            }
                        )
                    }
                }
            }
            // 1. SIGNATURE INTERACTIVE COMPANION HERO CARD (Main Attraction!)
            item {
                Surface(
                    shape = RoundedCornerShape(26.dp),
                    color = MaterialTheme.colorScheme.surface,
                    border = BorderStroke(1.2.dp, mascotAccent.copy(alpha = if (palette.isDark) 0.38f else 0.25f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(
                                Brush.linearGradient(
                                    colors = listOf(
                                        mascotAccent.copy(alpha = if (palette.isDark) 0.16f else 0.10f),
                                        palette.indigo.copy(alpha = if (palette.isDark) 0.10f else 0.04f),
                                        Color.Transparent
                                    )
                                )
                            )
                            .padding(16.dp)
                    ) {
                        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                // Interactive Tap Stage for Active Mascot (6 Unique Tricks!)
                                Box(
                                    modifier = Modifier
                                        .size(96.dp)
                                        .clip(RoundedCornerShape(22.dp))
                                        .background(mascotAccent.copy(alpha = if (palette.isDark) 0.16f else 0.12f))
                                        .testTag("home_mascot_avatar")
                                        .clickable(
                                            interactionSource = remember { MutableInteractionSource() },
                                            indication = null
                                        ) { triggerCompanionReaction() },
                                    contentAlignment = Alignment.Center
                                ) {
                                    MascotAvatar2D(
                                        mascotId = profile.equippedMascotId,
                                        mood = if (trickNonce > 0) PipMood.CHEER else PipMood.IDLE,
                                        hatId = profile.equippedHatId,
                                        colorId = profile.equippedColorId,
                                        fxId = profile.equippedFxId,
                                        size = 86.dp,
                                        trickNonce = trickNonce
                                    )
                                }

                                Spacer(Modifier.width(14.dp))

                                Column(
                                    modifier = Modifier.weight(1f),
                                    verticalArrangement = Arrangement.spacedBy(5.dp)
                                ) {
                                    Text(
                                        text = "${activeMascot.name} · $equippedTitle",
                                        style = MaterialTheme.typography.titleMedium.copy(
                                            fontFamily = NunitoFontFamily,
                                            fontWeight = FontWeight.ExtraBold
                                        ),
                                        color = MaterialTheme.colorScheme.onSurface,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )

                                    // Active Mascot Perk + Bond Level Pill Row
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                                    ) {
                                        Surface(
                                            shape = RoundedCornerShape(8.dp),
                                            color = mascotAccent.copy(alpha = 0.16f)
                                        ) {
                                            Text(
                                                text = activeMascot.perkLabel,
                                                color = mascotAccent,
                                                style = MaterialTheme.typography.labelSmall.copy(
                                                    fontWeight = FontWeight.ExtraBold,
                                                    fontSize = 10.5.sp
                                                ),
                                                modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp),
                                                maxLines = 1
                                            )
                                        }
                                        Text(
                                            text = "Bond Lv $bondLevel",
                                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                                            maxLines = 1
                                        )
                                    }

                                    // Clean Dual Progress (Player XP + Companion Bond)
                                    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                        LinearProgressIndicator(
                                            progress = { levelProgress },
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .height(6.dp)
                                                .clip(RoundedCornerShape(50)),
                                            color = palette.emerald,
                                            trackColor = palette.subtleSurface,
                                            strokeCap = StrokeCap.Round
                                        )
                                        LinearProgressIndicator(
                                            progress = { bondProgress },
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .height(4.dp)
                                                .clip(RoundedCornerShape(50)),
                                            color = mascotAccent,
                                            trackColor = palette.subtleSurface,
                                            strokeCap = StrokeCap.Round
                                        )
                                    }

                                    Text(
                                        text = "${(levelProgress * 100).toInt()}% to Lv ${level + 1}",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        maxLines = 1
                                    )
                                }
                            }

                            // Living Companion Speech Bubble
                            Surface(
                                shape = RoundedCornerShape(14.dp),
                                color = palette.subtleSurface.copy(alpha = 0.9f),
                                border = BorderStroke(1.dp, mascotAccent.copy(alpha = if (palette.isDark) 0.24f else 0.16f)),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 9.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(7.dp)
                                            .clip(CircleShape)
                                            .background(mascotAccent)
                                    )
                                    AnimatedContent(
                                        targetState = speechLine,
                                        transitionSpec = { fadeIn() togetherWith fadeOut() },
                                        label = "speech_anim",
                                        modifier = Modifier.weight(1f)
                                    ) { line ->
                                        Text(
                                            text = line,
                                            style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Medium),
                                            color = MaterialTheme.colorScheme.onSurface,
                                            maxLines = 2,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    }
                                }
                            }

                            // Evenly Balanced Companion Action Strip (High-Five + Smart Drill)
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Surface(
                                    onClick = {
                                        triggerCompanionReaction()
                                        onHighFiveMascot()
                                    },
                                    modifier = Modifier
                                        .weight(1f)
                                        .height(40.dp)
                                        .testTag("companion_high_five_btn"),
                                    shape = RoundedCornerShape(12.dp),
                                    color = if (dailyGiftReady) palette.amberSoft else palette.subtleSurface,
                                    border = BorderStroke(
                                        1.dp,
                                        if (dailyGiftReady) palette.amber.copy(alpha = 0.55f) else palette.border
                                    )
                                ) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.Center,
                                        modifier = Modifier.padding(horizontal = 10.dp)
                                    ) {
                                        Icon(
                                            imageVector = Icons.Rounded.WavingHand,
                                            contentDescription = "High-five mascot",
                                            tint = if (dailyGiftReady) palette.amber else mascotAccent,
                                            modifier = Modifier.size(16.dp)
                                        )
                                        Spacer(Modifier.width(6.dp))
                                        Text(
                                            text = if (dailyGiftReady) "High-Five +25" else "Cheer Buddy",
                                            color = if (dailyGiftReady) palette.amberDeep else MaterialTheme.colorScheme.onSurface,
                                            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.ExtraBold),
                                            maxLines = 1
                                        )
                                    }
                                }

                                Surface(
                                    onClick = {
                                        SoundEffectEngine.playTap()
                                        onStartSmartDrill(smartTargetOp)
                                    },
                                    modifier = Modifier
                                        .weight(1f)
                                        .height(40.dp)
                                        .testTag("smart_drill_button"),
                                    shape = RoundedCornerShape(12.dp),
                                    color = palette.skySoft,
                                    border = BorderStroke(1.dp, palette.sky.copy(alpha = 0.35f))
                                ) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.Center,
                                        modifier = Modifier.padding(horizontal = 10.dp)
                                    ) {
                                        Icon(
                                            imageVector = Icons.Rounded.TrackChanges,
                                            contentDescription = "Smart drill",
                                            tint = palette.sky,
                                            modifier = Modifier.size(16.dp)
                                        )
                                        Spacer(Modifier.width(6.dp))
                                        Text(
                                            text = if (smartTargetOp == OperationType.MIXED) "60s Warm-Up"
                                            else "Fix: ${smartTargetOp.label}",
                                            color = palette.skyDeep,
                                            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.ExtraBold),
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // 1B. FIRST-OPEN STREAK SPOTLIGHT (Auto-collapses smoothly after first view)
            item {
                AnimatedVisibility(
                    visible = showStreakPulse,
                    exit = fadeOut(tween(420)) + shrinkVertically(tween(420))
                ) {
                    StreakDailyPulseCard(
                        profile = profile,
                        heatmapActivity = heatmapActivity,
                        todayEpochDay = todayEpochDay,
                        modifier = Modifier.clickable(
                            interactionSource = remember { MutableInteractionSource() },
                            indication = null
                        ) { onDismissStreakPulse() }
                    )
                }
            }

            // 2. SPEED SPRINT LAUNCHER CARD
            item {
                CleanCard(contentPadding = PaddingValues(16.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Speed Sprint",
                            style = MaterialTheme.typography.titleLarge.copy(
                                fontFamily = NunitoFontFamily,
                                fontWeight = FontWeight.ExtraBold
                            ),
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Surface(
                            shape = RoundedCornerShape(10.dp),
                            color = palette.subtleSurface
                        ) {
                            Text(
                                text = "Adaptive",
                                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                maxLines = 1,
                                modifier = Modifier.padding(horizontal = 9.dp, vertical = 4.dp)
                            )
                        }
                    }

                    Spacer(Modifier.height(12.dp))

                    // Full-Width Zero-Wrap Duration Bar (1 min | 2 min | 5 min)
                    SegmentedControl(
                        options = GameCatalog.timedDurationsSeconds,
                        selected = quickConfig.durationSeconds,
                        labelFor = { "${it / 60} min" },
                        tagFor = { "duration_$it" },
                        onSelect = {
                            SoundEffectEngine.playTap()
                            onSelectDuration(it)
                        }
                    )

                    Spacer(Modifier.height(8.dp))

                    // Full-Width Difficulty Control (Easy | Medium | Hard | Expert)
                    SegmentedControl(
                        options = Difficulty.entries,
                        selected = quickConfig.difficulty,
                        labelFor = { it.label },
                        tagFor = { "diff_${it.name.lowercase()}" },
                        onSelect = {
                            SoundEffectEngine.playTap()
                            onSelectDifficulty(it)
                        }
                    )

                    Spacer(Modifier.height(10.dp))

                    // Crisp Scrollable 10-Operation Strip (Mix, +, −, ×, ÷, x², %, √³, ?=, 2-Step)
                    LazyRow(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(7.dp)
                    ) {
                        items(OperationType.entries) { op ->
                            val selected = quickConfig.operation == op
                            Surface(
                                onClick = {
                                    SoundEffectEngine.playTap()
                                    onSelectOperation(op)
                                },
                                modifier = Modifier
                                    .height(38.dp)
                                    .testTag("op_${op.name.lowercase()}"),
                                shape = RoundedCornerShape(11.dp),
                                color = if (selected) palette.emerald else palette.subtleSurface
                            ) {
                                Box(
                                    contentAlignment = Alignment.Center,
                                    modifier = Modifier.padding(horizontal = 13.dp)
                                ) {
                                    Text(
                                        text = op.symbol,
                                        color = if (selected) Color.White else MaterialTheme.colorScheme.onSurfaceVariant,
                                        style = MaterialTheme.typography.labelLarge.copy(
                                            fontWeight = if (selected) FontWeight.ExtraBold else FontWeight.SemiBold,
                                            fontSize = if (op.symbol.length >= 3) 12.sp else 14.sp
                                        ),
                                        maxLines = 1
                                    )
                                }
                            }
                        }
                    }

                    Spacer(Modifier.height(14.dp))

                    val opTag = if (quickConfig.operation == OperationType.MIXED) "" else " · ${quickConfig.operation.label}"
                    ChunkyButton(
                        text = "Start ${quickConfig.durationSeconds / 60} min ${quickConfig.difficulty.label}$opTag",
                        leadingIcon = Icons.Rounded.PlayArrow,
                        height = 50.dp,
                        onClick = {
                            SoundEffectEngine.playTap()
                            onStartSpeedDrill()
                        },
                        testTag = "start_speed_drill_button",
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }

            // 3. SYMMETRICAL 2×2 QUICK MODES (Exam Dojo | Custom Lab / Endless Surge | Daily Gauntlet)
            item {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        CleanCard(
                            modifier = Modifier
                                .weight(1f)
                                .testTag("open_exam_dojo_card"),
                            borderColor = palette.indigo.copy(alpha = 0.30f),
                            contentPadding = PaddingValues(15.dp),
                            onClick = {
                                SoundEffectEngine.playTap()
                                onOpenExamDojo()
                            }
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(38.dp)
                                        .clip(RoundedCornerShape(12.dp))
                                        .background(palette.indigoSoft),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        Icons.Rounded.School,
                                        contentDescription = null,
                                        tint = palette.indigo,
                                        modifier = Modifier.size(20.dp)
                                    )
                                }
                                Surface(shape = RoundedCornerShape(8.dp), color = palette.indigoSoft) {
                                    Text(
                                        text = "$completedLessonCount/$totalLessonCount",
                                        color = palette.indigoDeep,
                                        style = MaterialTheme.typography.labelSmall.copy(
                                            fontFamily = JetBrainsMonoFontFamily,
                                            fontWeight = FontWeight.ExtraBold
                                        ),
                                        modifier = Modifier.padding(horizontal = 7.dp, vertical = 3.dp)
                                    )
                                }
                            }
                            Spacer(Modifier.height(10.dp))
                            Text(
                                text = "Exam Dojo",
                                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.ExtraBold),
                                color = MaterialTheme.colorScheme.onSurface,
                                maxLines = 1
                            )
                            Spacer(Modifier.height(2.dp))
                            Text(
                                text = "8 Exam tricks",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }

                        CleanCard(
                            modifier = Modifier
                                .weight(1f)
                                .testTag("open_custom_lab_card"),
                            borderColor = palette.sky.copy(alpha = 0.32f),
                            contentPadding = PaddingValues(15.dp),
                            onClick = {
                                SoundEffectEngine.playTap()
                                onOpenCustomLab()
                            }
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(38.dp)
                                        .clip(RoundedCornerShape(12.dp))
                                        .background(palette.skySoft),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        Icons.Rounded.Tune,
                                        contentDescription = null,
                                        tint = palette.sky,
                                        modifier = Modifier.size(20.dp)
                                    )
                                }
                                Surface(shape = RoundedCornerShape(8.dp), color = palette.skySoft) {
                                    Text(
                                        text = "LAB",
                                        color = palette.skyDeep,
                                        style = MaterialTheme.typography.labelSmall.copy(
                                            fontFamily = JetBrainsMonoFontFamily,
                                            fontWeight = FontWeight.ExtraBold
                                        ),
                                        modifier = Modifier.padding(horizontal = 7.dp, vertical = 3.dp)
                                    )
                                }
                            }
                            Spacer(Modifier.height(10.dp))
                            Text(
                                text = "Custom Lab",
                                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.ExtraBold),
                                color = MaterialTheme.colorScheme.onSurface,
                                maxLines = 1
                            )
                            Spacer(Modifier.height(2.dp))
                            Text(
                                text = "Custom ranges",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                    CleanCard(
                        modifier = Modifier
                            .weight(1f)
                            .testTag("start_survival_card"),
                        borderColor = palette.coral.copy(alpha = 0.25f),
                        contentPadding = PaddingValues(15.dp),
                        onClick = {
                            SoundEffectEngine.playTap()
                            onStartSurvival()
                        }
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(38.dp)
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(palette.coralSoft),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    Icons.Rounded.Favorite,
                                    contentDescription = null,
                                    tint = palette.coral,
                                    modifier = Modifier.size(20.dp)
                                )
                            }
                            Surface(shape = RoundedCornerShape(8.dp), color = palette.coralSoft) {
                                Text(
                                    text = "3 ♥",
                                    color = palette.coralDeep,
                                    style = MaterialTheme.typography.labelSmall.copy(
                                        fontFamily = JetBrainsMonoFontFamily,
                                        fontWeight = FontWeight.ExtraBold
                                    ),
                                    modifier = Modifier.padding(horizontal = 7.dp, vertical = 3.dp)
                                )
                            }
                        }
                        Spacer(Modifier.height(10.dp))
                        Text(
                            text = "Endless Surge",
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.ExtraBold),
                            color = MaterialTheme.colorScheme.onSurface,
                            maxLines = 1
                        )
                        Spacer(Modifier.height(2.dp))
                        Text(
                            text = "3 lives · Endless",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }

                    val todayMedal = if (profile.dailyChallengeDay == todayEpochDay) profile.dailyChallengeMedal else ""
                    val todayBest = if (profile.dailyChallengeDay == todayEpochDay) profile.dailyChallengeBestScore else 0
                    val dailyBadgeText = when (todayMedal) {
                        "DIAMOND" -> "💎 DIA"
                        "GOLD" -> "🥇 GOLD"
                        "SILVER" -> "🥈 SLV"
                        "BRONZE" -> "🥉 BRZ"
                        else -> "2m"
                    }
                    CleanCard(
                        modifier = Modifier
                            .weight(1f)
                            .testTag("start_daily_challenge_card"),
                        borderColor = palette.amber.copy(alpha = 0.30f),
                        contentPadding = PaddingValues(15.dp),
                        onClick = {
                            SoundEffectEngine.playTap()
                            onStartDailyChallenge()
                        }
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(38.dp)
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(palette.amberSoft),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    Icons.Rounded.EmojiEvents,
                                    contentDescription = null,
                                    tint = palette.amber,
                                    modifier = Modifier.size(20.dp)
                                )
                            }
                            Surface(shape = RoundedCornerShape(8.dp), color = palette.amberSoft) {
                                Text(
                                    text = dailyBadgeText,
                                    color = palette.amberDeep,
                                    style = MaterialTheme.typography.labelSmall.copy(
                                        fontFamily = JetBrainsMonoFontFamily,
                                        fontWeight = FontWeight.ExtraBold
                                    ),
                                    modifier = Modifier.padding(horizontal = 7.dp, vertical = 3.dp)
                                )
                            }
                        }
                        Spacer(Modifier.height(10.dp))
                        Text(
                            text = "Daily Gauntlet",
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.ExtraBold),
                            color = MaterialTheme.colorScheme.onSurface,
                            maxLines = 1
                        )
                        Spacer(Modifier.height(2.dp))
                        Text(
                            text = if (todayBest > 0) "Best: $todayBest" else "Daily Medal",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                    }
                }
            }

            // 4. UNIFIED GOALS CARD (Zero duplicate mission cards!)
            if (dailyMissions.isNotEmpty() || weeklyMissions.isNotEmpty()) {
                item {
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = if (selectedGoalsTab == GoalsTab.DAILY) "Today's Goals" else "Weekly Grind",
                                style = MaterialTheme.typography.titleLarge.copy(
                                    fontFamily = NunitoFontFamily,
                                    fontWeight = FontWeight.ExtraBold
                                ),
                                color = MaterialTheme.colorScheme.onBackground,
                                maxLines = 1,
                                modifier = Modifier.weight(1f)
                            )

                            Spacer(Modifier.width(10.dp))

                            Surface(
                                shape = RoundedCornerShape(12.dp),
                                color = palette.subtleSurface
                            ) {
                                Row(
                                    modifier = Modifier.padding(3.dp),
                                    horizontalArrangement = Arrangement.spacedBy(3.dp)
                                ) {
                                    GoalsTab.entries.forEach { tab ->
                                        val isSel = selectedGoalsTab == tab
                                        val hasReady = (tab == GoalsTab.DAILY && dailyReadyCount > 0) ||
                                            (tab == GoalsTab.WEEKLY && weeklyReadyCount > 0)
                                        Surface(
                                            onClick = {
                                                SoundEffectEngine.playTap()
                                                selectedGoalsTab = tab
                                            },
                                            shape = RoundedCornerShape(9.dp),
                                            color = if (isSel) MaterialTheme.colorScheme.surface else Color.Transparent,
                                            modifier = Modifier.testTag("goals_tab_${tab.name.lowercase()}")
                                        ) {
                                            Row(
                                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                                                verticalAlignment = Alignment.CenterVertically,
                                                horizontalArrangement = Arrangement.spacedBy(5.dp)
                                            ) {
                                                Text(
                                                    text = tab.label,
                                                    color = if (isSel) MaterialTheme.colorScheme.onSurface
                                                    else MaterialTheme.colorScheme.onSurfaceVariant,
                                                    style = MaterialTheme.typography.labelMedium.copy(
                                                        fontWeight = if (isSel) FontWeight.ExtraBold else FontWeight.SemiBold
                                                    ),
                                                    maxLines = 1
                                                )
                                                if (hasReady) {
                                                    Box(
                                                        modifier = Modifier
                                                            .size(7.dp)
                                                            .clip(CircleShape)
                                                            .background(palette.amber)
                                                    )
                                                }
                                            }
                                        }
                                    }
                                }
                            }
                        }

                        if (selectedGoalsTab == GoalsTab.DAILY) {
                            UnifiedDailyGoalsCard(
                                profile = profile,
                                dailyMissions = dailyMissions,
                                claimedChestIds = claimedChestIds,
                                todayEpochDay = todayEpochDay,
                                onStartSprint = onStartSpeedDrill,
                                onOpenGamesTab = onOpenGamesTab,
                                onClaimMission = onClaimMission,
                                onClaimDailyChest = onClaimDailyChest
                            )
                        } else {
                            CleanCard(contentPadding = PaddingValues(0.dp)) {
                                weeklyMissions.forEachIndexed { idx, mission ->
                                    val completed = mission.currentCount >= mission.targetCount
                                    val progress = (mission.currentCount.toFloat() / mission.targetCount.toFloat()).coerceIn(0f, 1f)

                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(horizontal = 16.dp, vertical = 14.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.SpaceBetween
                                    ) {
                                        Column(modifier = Modifier.weight(1f)) {
                                            Text(
                                                text = mission.title,
                                                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                                color = MaterialTheme.colorScheme.onSurface,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis
                                            )
                                            Spacer(Modifier.height(6.dp))
                                            LinearProgressIndicator(
                                                progress = { progress },
                                                modifier = Modifier
                                                    .fillMaxWidth()
                                                    .height(6.dp)
                                                    .clip(RoundedCornerShape(50)),
                                                color = if (completed) palette.amber else palette.indigo,
                                                trackColor = palette.subtleSurface,
                                                strokeCap = StrokeCap.Round
                                            )
                                            Spacer(Modifier.height(5.dp))
                                            Text(
                                                text = "${mission.currentCount}/${mission.targetCount} · +${mission.rewardCoins} coins · +${mission.rewardXp} XP",
                                                style = MaterialTheme.typography.labelSmall,
                                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                                maxLines = 1
                                            )
                                        }
                                        Spacer(Modifier.width(12.dp))
                                        when {
                                            mission.claimed -> Icon(
                                                Icons.Rounded.CheckCircle,
                                                contentDescription = "Goal claimed",
                                                tint = palette.emerald,
                                                modifier = Modifier.size(26.dp)
                                            )
                                            completed -> ChunkyButton(
                                                text = "Claim",
                                                containerColor = palette.amber,
                                                lipColor = palette.amberDeep,
                                                contentColor = Color.White,
                                                height = 38.dp,
                                                onClick = {
                                                    SoundEffectEngine.playVictory()
                                                    onClaimMission(mission)
                                                },
                                                testTag = "claim_${mission.missionType}",
                                                modifier = Modifier.width(84.dp)
                                            )
                                            else -> Text(
                                                text = "${(progress * 100).toInt()}%",
                                                style = MaterialTheme.typography.labelLarge.copy(fontFamily = JetBrainsMonoFontFamily),
                                                color = MaterialTheme.colorScheme.onSurfaceVariant
                                            )
                                        }
                                    }
                                    if (idx < weeklyMissions.lastIndex) {
                                        HorizontalDivider(
                                            color = palette.border,
                                            modifier = Modifier.padding(horizontal = 16.dp)
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
