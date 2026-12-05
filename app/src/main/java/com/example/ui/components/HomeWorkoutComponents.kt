package com.example.ui.components

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AcUnit
import androidx.compose.material.icons.rounded.Bolt
import androidx.compose.material.icons.rounded.CardGiftcard
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.LocalFireDepartment
import androidx.compose.material.icons.rounded.LockOpen
import androidx.compose.material.icons.rounded.School
import androidx.compose.material.icons.rounded.SportsEsports
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.audio.SoundEffectEngine
import com.example.data.local.DailyMissionEntity
import com.example.data.local.UserProfileEntity
import com.example.data.model.GameCatalog
import com.example.ui.components.rememberIsLifecycleStarted
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.ui.theme.LocalNumSparkPalette
import com.example.ui.theme.NunitoFontFamily
import java.time.LocalDate
import java.time.format.TextStyle
import java.util.Locale

private data class MilestoneChestSpec(
    val tier: Int,
    val title: String,
    val shortLabel: String,
    val requiredSteps: Int,
    val coins: Int,
    val xp: Int
)

private val dailyMilestoneChests = listOf(
    MilestoneChestSpec(1, "Bronze Pouch", "Bronze", 1, 35, 35),
    MilestoneChestSpec(2, "Silver Crate", "Silver", 2, 60, 60),
    MilestoneChestSpec(3, "Royal Chest", "Royal", 3, 120, 100)
)

@Composable
fun StreakDailyPulseCard(
    profile: UserProfileEntity,
    heatmapActivity: Map<Long, Int>,
    todayEpochDay: Long,
    modifier: Modifier = Modifier
) {
    val palette = LocalNumSparkPalette.current
    val todaySolved = heatmapActivity[todayEpochDay] ?: 0
    val goalTarget = GameCatalog.dailyGoalSolvedTarget(profile.dailyGoalMinutes)
    val goalFraction by animateFloatAsState(
        targetValue = (todaySolved.toFloat() / goalTarget.toFloat()).coerceIn(0f, 1f),
        animationSpec = spring(stiffness = Spring.StiffnessMediumLow),
        label = "daily_goal_ring"
    )
    val goalMet = todaySolved >= goalTarget

    val last7Days = (6 downTo 0).map { offset ->
        val day = todayEpochDay - offset
        val date = LocalDate.ofEpochDay(day)
        val letter = date.dayOfWeek.getDisplayName(TextStyle.NARROW, Locale.US)
        val active = (heatmapActivity[day] ?: 0) > 0 ||
            (offset == 0 && profile.lastPlayedEpochDay == todayEpochDay && profile.currentStreak > 0)
        Triple(day, letter, active)
    }

    CleanCard(
        modifier = modifier
            .fillMaxWidth()
            .testTag("streak_daily_pulse_card"),
        borderColor = if (goalMet) palette.emerald.copy(alpha = 0.45f) else palette.border,
        contentPadding = PaddingValues(16.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // Animated Circular Daily Goal Progress Ring
            Box(
                modifier = Modifier.size(64.dp),
                contentAlignment = Alignment.Center
            ) {
                val trackColor = palette.subtleSurface
                val ringColor = if (goalMet) palette.emerald else palette.sky
                Canvas(modifier = Modifier.fillMaxSize()) {
                    val stroke = 6.5.dp.toPx()
                    drawArc(
                        color = trackColor,
                        startAngle = 0f,
                        sweepAngle = 360f,
                        useCenter = false,
                        style = Stroke(width = stroke, cap = StrokeCap.Round)
                    )
                    drawArc(
                        color = ringColor,
                        startAngle = -90f,
                        sweepAngle = (360f * goalFraction).coerceAtLeast(if (todaySolved > 0) 14f else 0f),
                        useCenter = false,
                        style = Stroke(width = stroke, cap = StrokeCap.Round)
                    )
                }
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(
                        text = "$todaySolved",
                        style = MaterialTheme.typography.titleMedium.copy(
                            fontFamily = JetBrainsMonoFontFamily,
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = 16.sp
                        ),
                        color = if (goalMet) palette.emeraldDeep else MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = "/$goalTarget",
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontFamily = JetBrainsMonoFontFamily,
                            fontSize = 9.5.sp
                        ),
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(5.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.LocalFireDepartment,
                            contentDescription = "Streak flame",
                            tint = palette.amber,
                            modifier = Modifier.size(19.dp)
                        )
                        Text(
                            text = if (profile.currentStreak > 0) "${profile.currentStreak}-Day Streak" else "Start a Streak",
                            style = MaterialTheme.typography.titleMedium.copy(
                                fontFamily = NunitoFontFamily,
                                fontWeight = FontWeight.ExtraBold
                            ),
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    }

                    Surface(
                        shape = RoundedCornerShape(9.dp),
                        color = palette.skySoft,
                        border = BorderStroke(1.dp, palette.sky.copy(alpha = 0.28f))
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 7.dp, vertical = 3.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(3.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.AcUnit,
                                contentDescription = "Streak shields",
                                tint = palette.skyDeep,
                                modifier = Modifier.size(12.dp)
                            )
                            Text(
                                text = "${profile.streakFreezes}",
                                style = MaterialTheme.typography.labelSmall.copy(
                                    fontFamily = JetBrainsMonoFontFamily,
                                    fontWeight = FontWeight.ExtraBold
                                ),
                                color = palette.skyDeep
                            )
                        }
                    }
                }

                Text(
                    text = if (goalMet) {
                        "Daily ${profile.dailyGoalMinutes}m goal smashed! Best: ${profile.bestStreak}d"
                    } else {
                        "${(goalTarget - todaySolved).coerceAtLeast(0)} Qs left for your ${profile.dailyGoalMinutes}m daily goal"
                    },
                    style = MaterialTheme.typography.labelSmall,
                    color = if (goalMet) palette.emeraldDeep else MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }

        Spacer(Modifier.height(12.dp))

        // 7-Day Flame Calendar Strip
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            last7Days.forEach { (epochDay, dayLetter, isActive) ->
                val isToday = epochDay == todayEpochDay
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Surface(
                        shape = CircleShape,
                        color = when {
                            isActive -> palette.amberSoft
                            isToday -> palette.emeraldSoft
                            else -> palette.subtleSurface
                        },
                        border = BorderStroke(
                            width = if (isToday) 1.5.dp else 1.dp,
                            color = when {
                                isActive -> palette.amber
                                isToday -> palette.emerald
                                else -> palette.border
                            }
                        ),
                        modifier = Modifier.size(32.dp)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            if (isActive) {
                                Icon(
                                    imageVector = Icons.Rounded.LocalFireDepartment,
                                    contentDescription = "Active day",
                                    tint = palette.amber,
                                    modifier = Modifier.size(17.dp)
                                )
                            } else {
                                Text(
                                    text = if (isToday) "•" else "",
                                    color = palette.emeraldDeep,
                                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.ExtraBold)
                                )
                            }
                        }
                    }
                    Text(
                        text = dayLetter,
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontWeight = if (isToday) FontWeight.ExtraBold else FontWeight.Medium,
                            fontSize = 10.5.sp
                        ),
                        color = if (isToday) palette.emeraldDeep else MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }
    }
}

@Composable
fun UnifiedDailyGoalsCard(
    profile: UserProfileEntity,
    dailyMissions: List<DailyMissionEntity>,
    claimedChestIds: Set<String>,
    todayEpochDay: Long,
    onStartSprint: () -> Unit,
    onOpenGamesTab: () -> Unit,
    onClaimMission: (DailyMissionEntity) -> Unit,
    onClaimDailyChest: (tier: Int, title: String, coins: Int, xp: Int) -> Unit,
    modifier: Modifier = Modifier
) {
    val palette = LocalNumSparkPalette.current
    val mask = if (profile.dailyWorkoutEpochDay == todayEpochDay) profile.dailyWorkoutStepsMask else 0
    val workoutCompletedCount = listOf((mask and 1) != 0, (mask and 2) != 0, (mask and 4) != 0).count { it }
    val missionCompletedCount = dailyMissions.count { it.currentCount >= it.targetCount }
    val totalMilestones = maxOf(workoutCompletedCount, missionCompletedCount).coerceIn(0, 3)

    val railProgress by animateFloatAsState(
        targetValue = totalMilestones / 3f,
        animationSpec = spring(stiffness = Spring.StiffnessMediumLow),
        label = "chest_rail"
    )

    val anyChestReady = dailyMilestoneChests.any { chest ->
        val chestKey = "daily_milestone_${todayEpochDay}_${chest.tier}"
        totalMilestones >= chest.requiredSteps && !claimedChestIds.contains(chestKey)
    }
    val isStarted = rememberIsLifecycleStarted()
    val readyScaleState = if (anyChestReady && isStarted) {
        val pulseInf = rememberInfiniteTransition(label = "chest_pulse")
        pulseInf.animateFloat(
            initialValue = 1f,
            targetValue = 1.05f,
            animationSpec = infiniteRepeatable(tween(750, easing = FastOutSlowInEasing), RepeatMode.Reverse),
            label = "ready_chest_scale"
        )
    } else null

    CleanCard(
        modifier = modifier
            .fillMaxWidth()
            .testTag("daily_workout_chests_card"),
        borderColor = palette.emerald.copy(alpha = if (palette.isDark) 0.30f else 0.22f),
        contentPadding = PaddingValues(16.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "Daily Chests",
                style = MaterialTheme.typography.titleMedium.copy(
                    fontFamily = NunitoFontFamily,
                    fontWeight = FontWeight.ExtraBold
                ),
                color = MaterialTheme.colorScheme.onSurface
            )
            Surface(shape = RoundedCornerShape(9.dp), color = palette.emeraldSoft) {
                Text(
                    text = "$totalMilestones/3",
                    style = MaterialTheme.typography.labelMedium.copy(
                        fontFamily = JetBrainsMonoFontFamily,
                        fontWeight = FontWeight.ExtraBold
                    ),
                    color = palette.emeraldDeep,
                    modifier = Modifier.padding(horizontal = 9.dp, vertical = 4.dp)
                )
            }
        }

        Spacer(Modifier.height(10.dp))

        LinearProgressIndicator(
            progress = { railProgress },
            modifier = Modifier
                .fillMaxWidth()
                .height(6.dp)
                .clip(RoundedCornerShape(50)),
            color = palette.amber,
            trackColor = palette.subtleSurface,
            strokeCap = StrokeCap.Round
        )

        Spacer(Modifier.height(10.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            dailyMilestoneChests.forEach { chest ->
                val chestKey = "daily_milestone_${todayEpochDay}_${chest.tier}"
                val isClaimed = claimedChestIds.contains(chestKey)
                val isUnlocked = totalMilestones >= chest.requiredSteps
                val isReady = isUnlocked && !isClaimed

                Surface(
                    onClick = {
                        if (isReady) {
                            onClaimDailyChest(chest.tier, chest.title, chest.coins, chest.xp)
                        } else {
                            SoundEffectEngine.playTap()
                        }
                    },
                    shape = RoundedCornerShape(15.dp),
                    color = when {
                        isReady -> palette.amberSoft
                        isClaimed -> palette.emeraldSoft
                        else -> palette.subtleSurface
                    },
                    border = BorderStroke(
                        width = if (isReady) 1.6.dp else 1.dp,
                        color = when {
                            isReady -> palette.amber
                            isClaimed -> palette.emerald.copy(alpha = 0.45f)
                            else -> palette.border
                        }
                    ),
                    modifier = Modifier
                        .weight(1f)
                        .graphicsLayer {
                            val s = if (isReady) (readyScaleState?.value ?: 1f) else 1f
                            scaleX = s
                            scaleY = s
                        }
                        .testTag("daily_chest_${chest.tier}")
                ) {
                    Column(
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 9.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(3.dp)
                    ) {
                        Icon(
                            imageVector = when {
                                isClaimed -> Icons.Rounded.CheckCircle
                                isReady -> Icons.Rounded.LockOpen
                                else -> Icons.Rounded.CardGiftcard
                            },
                            contentDescription = chest.title,
                            tint = when {
                                isReady -> palette.amber
                                isClaimed -> palette.emeraldDeep
                                else -> MaterialTheme.colorScheme.onSurfaceVariant
                            },
                            modifier = Modifier.size(19.dp)
                        )
                        Text(
                            text = if (isReady) "OPEN!" else chest.shortLabel,
                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.ExtraBold),
                            color = when {
                                isReady -> palette.amberDeep
                                isClaimed -> palette.emeraldDeep
                                else -> MaterialTheme.colorScheme.onSurface
                            },
                            maxLines = 1
                        )
                        Text(
                            text = if (isClaimed) "Opened" else "+${chest.coins}",
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontFamily = JetBrainsMonoFontFamily,
                                fontSize = 10.sp
                            ),
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 1
                        )
                    }
                }
            }
        }

        if (dailyMissions.isNotEmpty()) {
            Spacer(Modifier.height(14.dp))
            HorizontalDivider(color = palette.border)
            Spacer(Modifier.height(10.dp))

            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                dailyMissions.forEachIndexed { idx, mission ->
                    val completed = mission.currentCount >= mission.targetCount
                    val progress = (mission.currentCount.toFloat() / mission.targetCount.toFloat()).coerceIn(0f, 1f)

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = mission.title,
                                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.ExtraBold),
                                color = MaterialTheme.colorScheme.onSurface,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Spacer(Modifier.height(5.dp))
                            LinearProgressIndicator(
                                progress = { progress },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(5.dp)
                                    .clip(RoundedCornerShape(50)),
                                color = if (completed) palette.amber else palette.emerald,
                                trackColor = palette.subtleSurface,
                                strokeCap = StrokeCap.Round
                            )
                            Spacer(Modifier.height(4.dp))
                            Text(
                                text = "${mission.currentCount}/${mission.targetCount} · +${mission.rewardCoins} coins · +${mission.rewardXp} XP",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                        Spacer(Modifier.width(12.dp))
                        when {
                            mission.claimed -> Icon(
                                Icons.Rounded.CheckCircle,
                                contentDescription = "Goal claimed",
                                tint = palette.success,
                                modifier = Modifier.size(24.dp)
                            )
                            completed -> ChunkyButton(
                                text = "Claim",
                                containerColor = palette.amber,
                                lipColor = palette.amberLip,
                                contentColor = palette.onAmber,
                                height = 36.dp,
                                onClick = {
                                    SoundEffectEngine.playVictory()
                                    onClaimMission(mission)
                                },
                                testTag = "claim_${mission.missionType}",
                                modifier = Modifier.width(80.dp)
                            )
                            else -> Surface(
                                onClick = {
                                    SoundEffectEngine.playTap()
                                    if (mission.missionType == "PLAY_ARCADE_OR_QUEST") {
                                        onOpenGamesTab()
                                    } else {
                                        onStartSprint()
                                    }
                                },
                                shape = RoundedCornerShape(10.dp),
                                color = palette.subtleSurface,
                                border = BorderStroke(1.dp, palette.border),
                                modifier = Modifier.testTag("go_${mission.missionType}")
                            ) {
                                Text(
                                    text = "Go",
                                    style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.ExtraBold),
                                    color = MaterialTheme.colorScheme.onSurface,
                                    modifier = Modifier.padding(horizontal = 13.dp, vertical = 7.dp)
                                )
                            }
                        }
                    }
                    if (idx < dailyMissions.lastIndex) {
                        HorizontalDivider(color = palette.border.copy(alpha = 0.6f))
                    }
                }
            }
        }
    }
}
