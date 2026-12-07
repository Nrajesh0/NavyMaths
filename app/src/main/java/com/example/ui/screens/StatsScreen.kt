package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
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
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.TrendingUp
import androidx.compose.material.icons.rounded.Analytics
import androidx.compose.material.icons.rounded.Bolt
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.EmojiEvents
import androidx.compose.material.icons.rounded.KeyboardArrowDown
import androidx.compose.material.icons.rounded.KeyboardArrowUp
import androidx.compose.material.icons.rounded.LocalFireDepartment
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Speed
import androidx.compose.material.icons.rounded.TrackChanges
import androidx.compose.material.icons.rounded.WorkspacePremium
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.audio.SoundEffectEngine
import com.example.data.local.ModeRecordSummary
import com.example.data.local.OperationStatEntity
import com.example.data.local.SessionHistoryEntity
import com.example.data.local.UserProfileEntity
import com.example.data.model.GameMode
import com.example.data.model.OperationType
import com.example.ui.components.AppTabHeader
import com.example.ui.components.AtmosphericScreenCanvas
import com.example.ui.components.ChunkyButton
import com.example.ui.components.CleanCard
import com.example.ui.components.ObsidianHeroCard
import com.example.ui.components.PerformanceTrendChart
import com.example.ui.components.RadarAxisPoint
import com.example.ui.components.SectionHeader
import com.example.ui.components.SegmentedControl
import com.example.ui.components.SettingsGearButton
import com.example.ui.components.SkillRadarChart
import com.example.ui.theme.BricolageFontFamily
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.ui.theme.LocalNumSparkPalette
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale
import java.util.TimeZone
import kotlin.math.roundToInt

private enum class StatsSection(val label: String) {
    OVERVIEW("Overview"),
    SKILLS("Skills"),
    HISTORY("History")
}

private enum class TrendMetric(val label: String, val unit: String) {
    SPEED("Speed", " QPM"),
    ACCURACY("Accuracy", "%"),
    SCORE("Score", " pts")
}

private enum class RunFilter(val label: String) {
    ALL("All"),
    SPRINTS("Sprints"),
    ARCADE("Arcade"),
    COMPETE("Quests & Duels")
}

private data class MilestoneBadge(
    val title: String,
    val subtitle: String,
    val progress: Float,
    val unlocked: Boolean,
    val icon: ImageVector,
    val accent: Color
)

private data class ModeRecordRow(
    val mode: GameMode,
    val bestScore: Int,
    val runCount: Int,
    val bestAccuracy: Int,
    val bestQpm: Double
)

private fun formatEpochDayLabel(epochDay: Long, todayEpochDay: Long): String {
    val diff = todayEpochDay - epochDay
    return when {
        diff == 0L -> "Today"
        diff == 1L -> "Yesterday"
        diff in 2L..6L -> "${diff}d ago"
        else -> {
            val utc = TimeZone.getTimeZone("UTC")
            val cal = Calendar.getInstance(utc).apply { timeInMillis = epochDay * 86_400_000L }
            SimpleDateFormat("MMM d", Locale.US).apply { timeZone = utc }.format(cal.time)
        }
    }
}

private fun weekdayInitialForEpochDay(epochDay: Long): String {
    val utc = TimeZone.getTimeZone("UTC")
    val cal = Calendar.getInstance(utc).apply { timeInMillis = epochDay * 86_400_000L }
    return when (cal.get(Calendar.DAY_OF_WEEK)) {
        Calendar.MONDAY -> "M"
        Calendar.TUESDAY -> "T"
        Calendar.WEDNESDAY -> "W"
        Calendar.THURSDAY -> "T"
        Calendar.FRIDAY -> "F"
        Calendar.SATURDAY -> "S"
        else -> "S"
    }
}

@Composable
fun StatsScreen(
    profile: UserProfileEntity,
    recentSessions: List<SessionHistoryEntity>,
    modeRecords: Map<String, ModeRecordSummary>,
    operationStats: List<OperationStatEntity>,
    heatmapActivity: Map<Long, Int>,
    todayEpochDay: Long,
    onTrainOperation: (OperationType) -> Unit,
    onOpenSettings: () -> Unit,
    modifier: Modifier = Modifier
) {
    val palette = LocalNumSparkPalette.current
    var activeSection by remember { mutableStateOf(StatsSection.OVERVIEW) }
    var selectedMetric by remember { mutableStateOf(TrendMetric.SPEED) }
    var selectedFilter by remember { mutableStateOf(RunFilter.ALL) }
    var showIndexBreakdown by remember { mutableStateOf(false) }
    var selectedHeatmapDay by remember(todayEpochDay) { mutableStateOf<Long?>(null) }

    val overallAcc = if (profile.totalSolved > 0) {
        ((profile.totalCorrect * 100.0) / profile.totalSolved).roundToInt()
    } else 0
    val statsMap = remember(operationStats) { operationStats.associateBy { it.operation } }
    val botDuelRuns = modeRecords[GameMode.BOT_DUEL.name]?.runCount ?: 0

    val speedIdx = ((profile.bestQpm / 45.0) * 350.0).coerceIn(0.0, 350.0).roundToInt()
    val accIdx = (overallAcc * 2.5).roundToInt()
    val eloIdx = if (botDuelRuns > 0) {
        (((profile.botElo - 600) / 1800.0) * 250.0).coerceIn(0.0, 250.0).roundToInt()
    } else 0
    val streakIdx = (profile.bestStreak * 15).coerceAtMost(150)
    val brainScore = if (profile.totalSolved == 0) 0 else (speedIdx + accIdx + eloIdx + streakIdx).coerceIn(0, 999)

    val rankLabel = when {
        profile.totalSolved == 0 -> "Unranked"
        brainScore >= 850 -> "Grandmaster"
        brainScore >= 700 -> "Virtuoso"
        brainScore >= 550 -> "Prodigy"
        brainScore >= 380 -> "Tactician"
        brainScore >= 200 -> "Sprinter"
        else -> "Rookie"
    }

    val coreOps = listOf(
        OperationType.ADD,
        OperationType.SUB,
        OperationType.MUL,
        OperationType.DIV,
        OperationType.SQUARES
    )

    fun opColor(op: OperationType): Color = when (op) {
        OperationType.ADD -> palette.emerald
        OperationType.SUB -> palette.sky
        OperationType.MUL -> palette.indigo
        OperationType.DIV -> palette.amber
        OperationType.SQUARES -> palette.coral
        OperationType.PERCENT -> palette.emerald
        OperationType.ROOTS_CUBES -> palette.indigo
        OperationType.MISSING -> palette.sky
        else -> palette.amber
    }

    fun opTextColor(op: OperationType): Color = when (op) {
        OperationType.ADD -> palette.emeraldDeep
        OperationType.SUB -> palette.skyDeep
        OperationType.MUL -> palette.indigoDeep
        OperationType.DIV -> palette.amberDeep
        OperationType.SQUARES -> palette.coralDeep
        OperationType.PERCENT -> palette.emeraldDeep
        OperationType.ROOTS_CUBES -> palette.indigoDeep
        OperationType.MISSING -> palette.skyDeep
        else -> palette.amberDeep
    }

    val advancedOps = listOf(
        OperationType.PERCENT,
        OperationType.ROOTS_CUBES,
        OperationType.MISSING,
        OperationType.CHAINS
    ).filter { (statsMap[it.name]?.totalAttempts ?: 0) > 0 }
    val masteryOps = coreOps + advancedOps

    val attemptedOps = coreOps.mapNotNull { op ->
        val stat = statsMap[op.name]
        if (stat != null && stat.totalAttempts >= 2) op to stat else null
    }
    val strongestOp = attemptedOps.maxByOrNull { (_, s) ->
        (s.correctAttempts.toDouble() / s.totalAttempts) - (s.totalResponseMs.toDouble() / s.totalAttempts / 20000.0)
    }?.first
    val weakestOp = attemptedOps.minByOrNull { (_, s) ->
        (s.correctAttempts.toDouble() / s.totalAttempts) - (s.totalResponseMs.toDouble() / s.totalAttempts / 20000.0)
    }?.first ?: OperationType.MIXED

    val chronologicalRuns = remember(recentSessions) { recentSessions.take(12).reversed() }
    val trendValues = remember(chronologicalRuns, selectedMetric) {
        chronologicalRuns.map { s ->
            when (selectedMetric) {
                TrendMetric.SPEED -> s.qpm.toFloat()
                TrendMetric.ACCURACY -> s.accuracyPercent.toFloat()
                TrendMetric.SCORE -> s.score.toFloat()
            }
        }
    }
    val trendLabels = remember(chronologicalRuns) {
        chronologicalRuns.map { s ->
            val modeLabel = GameMode.entries.firstOrNull { it.name == s.mode }?.label ?: s.mode
            val diffLabel = s.difficulty.lowercase().replaceFirstChar { it.uppercase() }
            "$modeLabel · $diffLabel"
        }
    }
    val trendDelta = remember(trendValues) {
        if (trendValues.size >= 4) {
            val mid = trendValues.size / 2
            val prevAvg = trendValues.take(mid).average()
            val recentAvg = trendValues.drop(mid).average()
            recentAvg - prevAvg
        } else if (trendValues.size >= 2) {
            (trendValues.last() - trendValues.first()).toDouble()
        } else 0.0
    }

    val modeRecordList = remember(modeRecords) {
        GameMode.entries.map { mode ->
            val rec = modeRecords[mode.name]
            ModeRecordRow(
                mode = mode,
                bestScore = rec?.bestScore ?: 0,
                runCount = rec?.runCount ?: 0,
                bestAccuracy = rec?.bestAccuracy ?: 0,
                bestQpm = rec?.bestQpm ?: 0.0
            )
        }.sortedWith(
            compareByDescending<ModeRecordRow> { it.runCount > 0 }
                .thenByDescending { it.bestScore }
                .thenByDescending { it.runCount }
        )
    }

    val bestComboEver = remember(modeRecords, recentSessions) {
        maxOf(
            modeRecords.values.maxOfOrNull { it.bestCombo } ?: 0,
            recentSessions.maxOfOrNull { it.maxCombo } ?: 0
        )
    }
    val milestones = remember(profile, overallAcc, bestComboEver) {
        listOf(
            MilestoneBadge(
                title = "Fast Ignition",
                subtitle = "Solve 50 problems",
                progress = (profile.totalSolved / 50f).coerceIn(0f, 1f),
                unlocked = profile.totalSolved >= 50,
                icon = Icons.Rounded.Bolt,
                accent = palette.emerald
            ),
            MilestoneBadge(
                title = "Speed Demon",
                subtitle = "Reach 25+ QPM",
                progress = (profile.bestQpm.toFloat() / 25f).coerceIn(0f, 1f),
                unlocked = profile.bestQpm >= 25.0,
                icon = Icons.Rounded.Speed,
                accent = palette.emerald
            ),
            MilestoneBadge(
                title = "Sniper Focus",
                subtitle = "92%+ overall accuracy",
                progress = if (profile.totalSolved >= 20) (overallAcc / 92f).coerceIn(0f, 1f) else (profile.totalSolved / 20f) * 0.4f,
                unlocked = profile.totalSolved >= 20 && overallAcc >= 92,
                icon = Icons.Rounded.TrackChanges,
                accent = palette.emerald
            ),
            MilestoneBadge(
                title = "Combo Royalty",
                subtitle = "Hit a 15× streak",
                progress = (bestComboEver / 15f).coerceIn(0f, 1f),
                unlocked = bestComboEver >= 15,
                icon = Icons.Rounded.LocalFireDepartment,
                accent = palette.amber
            ),
            MilestoneBadge(
                title = "7-Day Cadence",
                subtitle = "7-day daily streak",
                progress = (profile.bestStreak / 7f).coerceIn(0f, 1f),
                unlocked = profile.bestStreak >= 7,
                icon = Icons.Rounded.EmojiEvents,
                accent = palette.amber
            ),
            MilestoneBadge(
                title = "250 Club",
                subtitle = "Solve 250 problems",
                progress = (profile.totalSolved / 250f).coerceIn(0f, 1f),
                unlocked = profile.totalSolved >= 250,
                icon = Icons.Rounded.WorkspacePremium,
                accent = palette.emerald
            )
        )
    }

    val filteredRuns = remember(recentSessions, selectedFilter) {
        recentSessions.filter { s ->
            when (selectedFilter) {
                RunFilter.ALL -> true
                RunFilter.SPRINTS -> s.mode == GameMode.SPEED_DRILL.name ||
                    s.mode == GameMode.SURVIVAL.name ||
                    s.mode == GameMode.DAILY_CHALLENGE.name
                RunFilter.ARCADE -> s.mode.startsWith("ARCADE_")
                RunFilter.COMPETE -> s.mode == GameMode.BOT_DUEL.name || s.mode == GameMode.QUEST.name
            }
        }
    }

    val activeDaysLast35 = remember(heatmapActivity, todayEpochDay) {
        val start = todayEpochDay - 34L
        heatmapActivity.count { (day, cnt) -> day in start..todayEpochDay && cnt > 0 }
    }
    val solvedToday = heatmapActivity[todayEpochDay] ?: 0

    AtmosphericScreenCanvas(modifier = modifier) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 580.dp),
            contentPadding = PaddingValues(start = 18.dp, end = 18.dp, top = 2.dp, bottom = 128.dp),
            verticalArrangement = Arrangement.spacedBy(18.dp)
        ) {
            // 0. UNIFIED HEADER
            item {
                AppTabHeader(
                    title = "Stats",
                    subtitle = if (profile.currentStreak > 0) {
                        "${profile.currentStreak}-day streak · $solvedToday solved today"
                    } else {
                        "$solvedToday solved today"
                    },
                    trailing = {
                        SettingsGearButton(
                            onClick = {
                                SoundEffectEngine.playTap()
                                onOpenSettings()
                            }
                        )
                    }
                )
            }

            // 1. CLEAN 3-SECTION ORGANIZER (Overview | Skills | History)
            item {
                SegmentedControl(
                    options = StatsSection.entries,
                    selected = activeSection,
                    labelFor = { it.label },
                    tagFor = { "stats_tab_${it.name.lowercase()}" },
                    onSelect = {
                        SoundEffectEngine.playTap()
                        activeSection = it
                    }
                )
            }

            when (activeSection) {
                StatsSection.OVERVIEW -> {
                    // 2026 OBSIDIAN SPEED INDEX TELEMETRY HERO
                    item {
                        ObsidianHeroCard(
                            glowColor = palette.heroAccent,
                            contentPadding = PaddingValues(20.dp)
                        ) {
                            Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
                                // Top Telemetry Score + Rank + Split Toggle
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.Top
                                ) {
                                    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                        Text(
                                            text = "SPEED INDEX",
                                            style = MaterialTheme.typography.labelSmall.copy(
                                                fontFamily = JetBrainsMonoFontFamily,
                                                letterSpacing = 0.9.sp
                                            ),
                                            color = palette.heroMutedInk
                                        )
                                        Row(
                                            verticalAlignment = Alignment.Bottom,
                                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                                        ) {
                                            Text(
                                                text = "$brainScore",
                                                style = MaterialTheme.typography.displayLarge.copy(
                                                    fontFamily = JetBrainsMonoFontFamily,
                                                    fontWeight = FontWeight.Bold,
                                                    fontSize = 44.sp,
                                                    letterSpacing = (-1.5).sp
                                                ),
                                                color = palette.heroInk
                                            )
                                            Surface(
                                                shape = RoundedCornerShape(50),
                                                color = palette.heroSurfaceElevated,
                                                border = BorderStroke(0.8.dp, Color.White.copy(alpha = 0.12f)),
                                                modifier = Modifier.padding(bottom = 6.dp)
                                            ) {
                                                Text(
                                                    text = rankLabel.uppercase(),
                                                    style = MaterialTheme.typography.labelSmall.copy(
                                                        fontFamily = JetBrainsMonoFontFamily,
                                                        fontWeight = FontWeight.Bold,
                                                        letterSpacing = 0.6.sp
                                                    ),
                                                    color = palette.heroAccent,
                                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                                                )
                                            }
                                        }
                                    }

                                    Surface(
                                        onClick = {
                                            SoundEffectEngine.playTap()
                                            showIndexBreakdown = !showIndexBreakdown
                                        },
                                        shape = RoundedCornerShape(50),
                                        color = palette.heroSurfaceElevated,
                                        border = BorderStroke(0.8.dp, Color.White.copy(alpha = 0.12f)),
                                        modifier = Modifier.testTag("stats_index_breakdown_btn")
                                    ) {
                                        Row(
                                            modifier = Modifier.padding(horizontal = 11.dp, vertical = 6.dp),
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(3.dp)
                                        ) {
                                            Text(
                                                text = "Split",
                                                style = MaterialTheme.typography.labelSmall,
                                                color = palette.heroInk
                                            )
                                            Icon(
                                                imageVector = if (showIndexBreakdown) Icons.Rounded.KeyboardArrowUp else Icons.Rounded.KeyboardArrowDown,
                                                contentDescription = "Toggle index breakdown",
                                                tint = palette.heroMutedInk,
                                                modifier = Modifier.size(16.dp)
                                            )
                                        }
                                    }
                                }

                                // Luminous Index Meter Bar
                                LinearProgressIndicator(
                                    progress = { (brainScore / 999f).coerceIn(0f, 1f) },
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(7.dp)
                                        .clip(RoundedCornerShape(50)),
                                    color = palette.heroAccent,
                                    trackColor = Color.White.copy(alpha = 0.12f),
                                    strokeCap = StrokeCap.Round,
                                    gapSize = 0.dp,
                                    drawStopIndicator = {}
                                )

                                // 2x2 Dark-Glass Telemetry Cells
                                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                                    ) {
                                        DarkTelemetryTile("SOLVED", "${profile.totalSolved}", Modifier.weight(1f))
                                        DarkTelemetryTile("ACCURACY", if (profile.totalSolved > 0) "$overallAcc%" else "—", Modifier.weight(1f))
                                    }
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                                    ) {
                                        DarkTelemetryTile("PEAK QPM", String.format(Locale.US, "%.1f", profile.bestQpm), Modifier.weight(1f))
                                        DarkTelemetryTile("ARENA ELO", if (botDuelRuns > 0) "${profile.botElo}" else "1000*", Modifier.weight(1f))
                                    }
                                }

                                AnimatedVisibility(visible = showIndexBreakdown) {
                                    Surface(
                                        shape = RoundedCornerShape(18.dp),
                                        color = palette.heroSurfaceElevated,
                                        border = BorderStroke(0.8.dp, Color.White.copy(alpha = 0.08f)),
                                        modifier = Modifier.fillMaxWidth()
                                    ) {
                                        Column(
                                            modifier = Modifier.padding(14.dp),
                                            verticalArrangement = Arrangement.spacedBy(10.dp)
                                        ) {
                                            IndexPillarBar("Speed (QPM)", speedIdx, 350, palette.heroAccent, onDark = true)
                                            IndexPillarBar("Accuracy", accIdx, 250, palette.success, onDark = true)
                                            IndexPillarBar(
                                                label = if (botDuelRuns > 0) "Arena ELO" else "Arena ELO (play 1 duel)",
                                                value = eloIdx,
                                                max = 250,
                                                color = palette.amber,
                                                onDark = true
                                            )
                                            IndexPillarBar("Streak", streakIdx, 150, palette.coral, onDark = true)
                                        }
                                    }
                                }

                                HorizontalDivider(color = Color.White.copy(alpha = 0.10f))

                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                        val insightTitle = if (strongestOp != null && weakestOp != OperationType.MIXED && strongestOp != weakestOp) {
                                            "Focus: ${weakestOp.label} · Top: ${strongestOp.label}"
                                        } else if (profile.totalSolved == 0) {
                                            "Calibrate your index"
                                        } else {
                                            "Next focus: ${weakestOp.label}"
                                        }
                                        val insightSub = if (profile.totalSolved == 0) {
                                            "Complete a 60s sprint to start"
                                        } else {
                                            "60s targeted drill"
                                        }
                                        Text(
                                            text = insightTitle,
                                            style = MaterialTheme.typography.titleSmall.copy(fontFamily = BricolageFontFamily),
                                            color = palette.heroInk,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                        Text(
                                            text = insightSub,
                                            style = MaterialTheme.typography.bodySmall,
                                            color = palette.heroMutedInk,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    }
                                    Spacer(Modifier.width(12.dp))
                                    ChunkyButton(
                                        text = "Train",
                                        leadingIcon = Icons.Rounded.PlayArrow,
                                        containerColor = palette.heroAccent,
                                        contentColor = palette.onHeroAccent,
                                        height = 42.dp,
                                        horizontalPadding = 16.dp,
                                        onClick = {
                                            SoundEffectEngine.playTap()
                                            onTrainOperation(weakestOp)
                                        },
                                        testTag = "stats_train_weakest_btn",
                                        modifier = Modifier.widthIn(min = 104.dp)
                                    )
                                }
                            }
                        }
                    }

                    // PROGRESSION CURVE
                    item {
                        val trendColor = palette.emerald
                        CleanCard(contentPadding = PaddingValues(18.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(
                                        Icons.AutoMirrored.Rounded.TrendingUp,
                                        contentDescription = null,
                                        tint = trendColor,
                                        modifier = Modifier.size(20.dp)
                                    )
                                    Spacer(Modifier.width(8.dp))
                                    Text(
                                        text = "Progression",
                                        style = MaterialTheme.typography.titleLarge,
                                        color = MaterialTheme.colorScheme.onSurface
                                    )
                                }
                                if (trendValues.size >= 2) {
                                    val positive = trendDelta >= 0.0
                                    val deltaStr = if (selectedMetric == TrendMetric.SPEED) {
                                        String.format(Locale.US, "%s%.1f%s", if (positive) "+" else "", trendDelta, selectedMetric.unit)
                                    } else {
                                        String.format(Locale.US, "%s%d%s", if (positive) "+" else "", trendDelta.roundToInt(), selectedMetric.unit)
                                    }
                                    Surface(
                                        shape = RoundedCornerShape(10.dp),
                                        color = if (positive) palette.successSoft else palette.coralSoft
                                    ) {
                                        Text(
                                            text = deltaStr,
                                            color = if (positive) palette.successDeep else palette.coralDeep,
                                            style = MaterialTheme.typography.labelSmall.copy(
                                                fontFamily = JetBrainsMonoFontFamily,
                                                fontWeight = FontWeight.Bold
                                            ),
                                            modifier = Modifier.padding(horizontal = 9.dp, vertical = 4.dp)
                                        )
                                    }
                                }
                            }

                            Spacer(Modifier.height(12.dp))

                            SegmentedControl(
                                options = TrendMetric.entries,
                                selected = selectedMetric,
                                labelFor = { it.label },
                                tagFor = { "trend_metric_${it.name.lowercase()}" },
                                onSelect = {
                                    SoundEffectEngine.playTap()
                                    selectedMetric = it
                                }
                            )

                            Spacer(Modifier.height(12.dp))

                            PerformanceTrendChart(
                                values = trendValues,
                                lineColor = trendColor,
                                unitSuffix = selectedMetric.unit,
                                labels = trendLabels,
                                isDecimalMetric = selectedMetric == TrendMetric.SPEED
                            )
                        }
                    }

                    // MILESTONES GRID
                    item {
                        val unlockedCount = milestones.count { it.unlocked }
                        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                            SectionHeader(
                                title = "Milestones",
                                trailing = {
                                    Text(
                                        text = "$unlockedCount / ${milestones.size}",
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        style = MaterialTheme.typography.labelMedium.copy(
                                            fontFamily = JetBrainsMonoFontFamily,
                                            fontWeight = FontWeight.Bold
                                        )
                                    )
                                }
                            )

                            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                                milestones.chunked(2).forEach { pair ->
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                                    ) {
                                        pair.forEach { badge ->
                                            CleanCard(
                                                modifier = Modifier.weight(1f),
                                                contentPadding = PaddingValues(15.dp)
                                            ) {
                                                Row(
                                                    modifier = Modifier.fillMaxWidth(),
                                                    horizontalArrangement = Arrangement.SpaceBetween,
                                                    verticalAlignment = Alignment.CenterVertically
                                                ) {
                                                    Box(
                                                        modifier = Modifier
                                                            .size(34.dp)
                                                            .clip(CircleShape)
                                                            .background(
                                                                if (badge.unlocked) badge.accent.copy(alpha = 0.14f)
                                                                else palette.subtleSurface
                                                            ),
                                                        contentAlignment = Alignment.Center
                                                    ) {
                                                        Icon(
                                                            imageVector = badge.icon,
                                                            contentDescription = null,
                                                            tint = if (badge.unlocked) badge.accent else MaterialTheme.colorScheme.onSurfaceVariant,
                                                            modifier = Modifier.size(18.dp)
                                                        )
                                                    }
                                                    if (badge.unlocked) {
                                                        Icon(
                                                            Icons.Rounded.CheckCircle,
                                                            contentDescription = "Unlocked",
                                                            tint = palette.success,
                                                            modifier = Modifier.size(18.dp)
                                                        )
                                                    } else {
                                                        Text(
                                                            text = "${(badge.progress * 100).toInt()}%",
                                                            style = MaterialTheme.typography.labelSmall.copy(
                                                                fontFamily = JetBrainsMonoFontFamily
                                                            ),
                                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                                        )
                                                    }
                                                }
                                                Spacer(Modifier.height(10.dp))
                                                Text(
                                                    text = badge.title,
                                                    style = MaterialTheme.typography.titleSmall,
                                                    color = MaterialTheme.colorScheme.onSurface,
                                                    maxLines = 1,
                                                    overflow = TextOverflow.Ellipsis
                                                )
                                                Spacer(Modifier.height(2.dp))
                                                Text(
                                                    text = badge.subtitle,
                                                    style = MaterialTheme.typography.bodySmall,
                                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                                    maxLines = 1,
                                                    overflow = TextOverflow.Ellipsis
                                                )
                                                Spacer(Modifier.height(9.dp))
                                                LinearProgressIndicator(
                                                    progress = { badge.progress },
                                                    modifier = Modifier
                                                        .fillMaxWidth()
                                                        .height(5.dp)
                                                        .clip(RoundedCornerShape(50)),
                                                    color = if (badge.unlocked) palette.success else palette.emerald,
                                                    trackColor = palette.subtleSurface,
                                                    strokeCap = StrokeCap.Round,
                                                    gapSize = 0.dp,
                                                    drawStopIndicator = {}
                                                )
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }

                StatsSection.SKILLS -> {
                    // SKILL RADAR + OPERATION MASTERY
                    item {
                        val radarAxes = coreOps.map { op ->
                            val stat = statsMap[op.name]
                            val isTested = stat != null && stat.totalAttempts > 0
                            val masteryFrac = if (stat != null && stat.totalAttempts > 0) {
                                val accFrac = (stat.correctAttempts.toFloat() / stat.totalAttempts.toFloat()).coerceIn(0f, 1f)
                                val avgMs = (stat.totalResponseMs.toFloat() / stat.totalAttempts.toFloat()).coerceAtLeast(300f)
                                val speedFrac = (1f - ((avgMs - 1500f) / 7600f)).coerceIn(0.15f, 1f)
                                (accFrac * 0.70f + speedFrac * 0.30f).coerceIn(0f, 1f)
                            } else 0f
                            RadarAxisPoint(
                                symbol = op.symbol,
                                label = op.label,
                                valueFraction = masteryFrac,
                                accent = opColor(op),
                                textAccent = opTextColor(op),
                                isTested = isTested
                            )
                        }

                        CleanCard(contentPadding = PaddingValues(18.dp)) {
                            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                Text(
                                    text = "Skill Map",
                                    style = MaterialTheme.typography.titleLarge,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                Text(
                                    text = "Accuracy and average response speed per operation",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }

                            Spacer(Modifier.height(10.dp))
                            SkillRadarChart(axes = radarAxes)
                            Spacer(Modifier.height(12.dp))
                            HorizontalDivider(color = palette.border.copy(alpha = 0.55f))
                            Spacer(Modifier.height(12.dp))

                            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                                masteryOps.forEach { op ->
                                    val stat = statsMap[op.name]
                                    val attempts = stat?.totalAttempts ?: 0
                                    val acc = if (attempts > 0) ((stat!!.correctAttempts * 100.0) / attempts).roundToInt() else 0
                                    val avgSec = if (attempts > 0) (stat!!.totalResponseMs / attempts) / 1000.0 else 0.0

                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Box(
                                            modifier = Modifier
                                                .size(38.dp)
                                                .clip(RoundedCornerShape(10.dp))
                                                .background(palette.subtleSurface),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            Text(
                                                text = op.symbol,
                                                color = MaterialTheme.colorScheme.onSurface,
                                                style = MaterialTheme.typography.titleSmall.copy(
                                                    fontFamily = JetBrainsMonoFontFamily,
                                                    fontWeight = FontWeight.Bold
                                                ),
                                                maxLines = 1
                                            )
                                        }
                                        Spacer(Modifier.width(12.dp))
                                        Column(modifier = Modifier.weight(1f)) {
                                            Row(
                                                modifier = Modifier.fillMaxWidth(),
                                                horizontalArrangement = Arrangement.SpaceBetween,
                                                verticalAlignment = Alignment.CenterVertically
                                            ) {
                                                Text(
                                                    text = op.label,
                                                    style = MaterialTheme.typography.titleSmall,
                                                    color = MaterialTheme.colorScheme.onSurface,
                                                    maxLines = 1,
                                                    overflow = TextOverflow.Ellipsis
                                                )
                                                Text(
                                                    text = if (attempts > 0) "$acc% · ${String.format(Locale.US, "%.1fs", avgSec)}" else "Not tested",
                                                    style = MaterialTheme.typography.labelSmall.copy(fontFamily = JetBrainsMonoFontFamily),
                                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                                )
                                            }
                                            Spacer(Modifier.height(6.dp))
                                            LinearProgressIndicator(
                                                progress = { (acc / 100f).coerceIn(0f, 1f) },
                                                modifier = Modifier
                                                    .fillMaxWidth()
                                                    .height(6.dp)
                                                    .clip(RoundedCornerShape(50)),
                                                color = palette.emerald,
                                                trackColor = palette.subtleSurface,
                                                strokeCap = StrokeCap.Round,
                                                gapSize = 0.dp,
                                                drawStopIndicator = {}
                                            )
                                        }
                                        Spacer(Modifier.width(10.dp))
                                        Surface(
                                            onClick = {
                                                SoundEffectEngine.playTap()
                                                onTrainOperation(op)
                                            },
                                            shape = RoundedCornerShape(50),
                                            color = palette.subtleSurface,
                                            modifier = Modifier
                                                .minimumInteractiveComponentSize()
                                                .heightIn(min = 36.dp)
                                                .testTag("drill_op_${op.name.lowercase()}")
                                        ) {
                                            Box(
                                                contentAlignment = Alignment.Center,
                                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp)
                                            ) {
                                                Text(
                                                    text = "Drill",
                                                    color = MaterialTheme.colorScheme.onSurface,
                                                    style = MaterialTheme.typography.labelMedium,
                                                    maxLines = 1,
                                                    softWrap = false
                                                )
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }

                    // PERSONAL RECORDS
                    item {
                        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                            SectionHeader(title = "Personal Records")
                            LazyRow(
                                horizontalArrangement = Arrangement.spacedBy(10.dp),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                items(modeRecordList, key = { it.mode.name }) { rec ->
                                    CleanCard(
                                        contentPadding = PaddingValues(15.dp),
                                        modifier = Modifier.width(154.dp)
                                    ) {
                                        Text(
                                            text = "${rec.runCount} ${if (rec.runCount == 1) "run" else "runs"}",
                                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                                            style = MaterialTheme.typography.labelSmall.copy(
                                                fontFamily = JetBrainsMonoFontFamily
                                            )
                                        )
                                        Spacer(Modifier.height(8.dp))
                                        Text(
                                            text = if (rec.bestScore > 0) "${rec.bestScore}" else "—",
                                            style = MaterialTheme.typography.headlineSmall.copy(
                                                fontFamily = JetBrainsMonoFontFamily,
                                                fontWeight = FontWeight.ExtraBold
                                            ),
                                            color = MaterialTheme.colorScheme.onSurface
                                        )
                                        Spacer(Modifier.height(2.dp))
                                        Text(
                                            text = rec.mode.label,
                                            style = MaterialTheme.typography.titleSmall,
                                            color = MaterialTheme.colorScheme.onSurface,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                        Spacer(Modifier.height(4.dp))
                                        Text(
                                            text = if (rec.runCount > 0) {
                                                "${rec.bestAccuracy}% · ${String.format(Locale.US, "%.1f", rec.bestQpm)} QPM"
                                            } else {
                                                "No runs yet"
                                            },
                                            style = MaterialTheme.typography.labelSmall.copy(
                                                fontFamily = JetBrainsMonoFontFamily
                                            ),
                                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    }
                                }
                            }
                        }
                    }
                }

                StatsSection.HISTORY -> {
                    // 35-DAY CONSISTENCY HEATMAP
                    item {
                        val startDay = todayEpochDay - 34L
                        CleanCard(contentPadding = PaddingValues(18.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                    Text(
                                        text = "35-Day Activity",
                                        style = MaterialTheme.typography.titleLarge,
                                        color = MaterialTheme.colorScheme.onSurface
                                    )
                                    Text(
                                        text = "$activeDaysLast35 active days · Best streak ${profile.bestStreak}d",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }

                            Spacer(Modifier.height(14.dp))

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                for (col in 0 until 7) {
                                    Text(
                                        text = weekdayInitialForEpochDay(startDay + col),
                                        style = MaterialTheme.typography.labelSmall.copy(
                                            fontFamily = JetBrainsMonoFontFamily
                                        ),
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        textAlign = TextAlign.Center,
                                        modifier = Modifier.weight(1f)
                                    )
                                }
                            }

                            Spacer(Modifier.height(6.dp))

                            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                for (row in 0 until 5) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                                    ) {
                                        for (col in 0 until 7) {
                                            val day = startDay + (row * 7 + col)
                                            val count = heatmapActivity[day] ?: 0
                                            val isToday = day == todayEpochDay
                                            val isSelected = selectedHeatmapDay == day
                                            val cellColor = when {
                                                count >= 80 -> palette.emerald
                                                count >= 40 -> palette.emerald.copy(alpha = 0.72f)
                                                count >= 15 -> palette.emerald.copy(alpha = 0.45f)
                                                count > 0 -> palette.emerald.copy(alpha = 0.24f)
                                                else -> palette.subtleSurface
                                            }
                                            Surface(
                                                onClick = {
                                                    SoundEffectEngine.playTap()
                                                    selectedHeatmapDay = if (selectedHeatmapDay == day) null else day
                                                },
                                                modifier = Modifier
                                                    .weight(1f)
                                                    .aspectRatio(1.38f),
                                                shape = RoundedCornerShape(6.dp),
                                                color = cellColor,
                                                border = when {
                                                    isSelected -> BorderStroke(1.8.dp, palette.amber)
                                                    isToday -> BorderStroke(1.4.dp, palette.emeraldDeep)
                                                    else -> null
                                                }
                                            ) {}
                                        }
                                    }
                                }
                            }

                            Spacer(Modifier.height(12.dp))

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                val inspectedDay = selectedHeatmapDay
                                if (inspectedDay != null) {
                                    val cnt = heatmapActivity[inspectedDay] ?: 0
                                    Text(
                                        text = "${formatEpochDayLabel(inspectedDay, todayEpochDay)} · $cnt solved",
                                        style = MaterialTheme.typography.labelMedium.copy(
                                            fontFamily = JetBrainsMonoFontFamily
                                        ),
                                        color = MaterialTheme.colorScheme.onSurface
                                    )
                                } else {
                                    Text(
                                        text = "Tap any day to inspect",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }

                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Text("Less", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                    Spacer(Modifier.width(5.dp))
                                    listOf(
                                        palette.subtleSurface,
                                        palette.emerald.copy(alpha = 0.24f),
                                        palette.emerald.copy(alpha = 0.48f),
                                        palette.emerald.copy(alpha = 0.75f),
                                        palette.emerald
                                    ).forEach { swatch ->
                                        Box(
                                            modifier = Modifier
                                                .padding(horizontal = 2.dp)
                                                .size(11.dp)
                                                .clip(RoundedCornerShape(3.dp))
                                                .background(swatch)
                                        )
                                    }
                                    Spacer(Modifier.width(5.dp))
                                    Text("More", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                }
                            }
                        }
                    }

                    // FILTERABLE RECENT RUNS
                    item {
                        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            SectionHeader(title = "Recent Sessions")
                            LazyRow(
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                items(RunFilter.entries) { filter ->
                                    val selected = selectedFilter == filter
                                    Surface(
                                        onClick = {
                                            SoundEffectEngine.playTap()
                                            selectedFilter = filter
                                        },
                                        shape = RoundedCornerShape(50),
                                        color = if (selected) palette.dockSurface else MaterialTheme.colorScheme.surface,
                                        shadowElevation = if (selected || palette.isDark) 0.dp else 1.dp,
                                        modifier = Modifier.testTag("runs_filter_${filter.name.lowercase()}")
                                    ) {
                                        Text(
                                            text = filter.label,
                                            color = if (selected) palette.heroInk else MaterialTheme.colorScheme.onSurface,
                                            style = MaterialTheme.typography.labelMedium.copy(
                                                fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium
                                            ),
                                            maxLines = 1,
                                            softWrap = false,
                                            modifier = Modifier.padding(horizontal = 15.dp, vertical = 9.dp)
                                        )
                                    }
                                }
                            }
                        }
                    }

                    item {
                        if (filteredRuns.isEmpty()) {
                            CleanCard(contentPadding = PaddingValues(28.dp)) {
                                Column(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    verticalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    Icon(
                                        Icons.Rounded.Analytics,
                                        contentDescription = null,
                                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                        modifier = Modifier.size(32.dp)
                                    )
                                    Text(
                                        text = "No sessions yet",
                                        style = MaterialTheme.typography.titleMedium,
                                        color = MaterialTheme.colorScheme.onSurface
                                    )
                                    Text(
                                        text = "Complete a sprint, quest, or arcade run to see your history here.",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        textAlign = TextAlign.Center
                                    )
                                }
                            }
                        } else {
                            val itemsToShow = filteredRuns.take(15)
                            CleanCard(contentPadding = PaddingValues(0.dp)) {
                                itemsToShow.forEachIndexed { idx, session ->
                                    val modeEnum = GameMode.entries.firstOrNull { it.name == session.mode }
                                    val modeLabel = modeEnum?.label ?: session.mode
                                    val dayTag = formatEpochDayLabel(session.epochDay, todayEpochDay)
                                    val diffLabel = session.difficulty.lowercase().replaceFirstChar { it.uppercase() }

                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(horizontal = 18.dp, vertical = 14.dp),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Column(
                                            modifier = Modifier.weight(1f),
                                            verticalArrangement = Arrangement.spacedBy(3.dp)
                                        ) {
                                            Row(
                                                verticalAlignment = Alignment.CenterVertically,
                                                horizontalArrangement = Arrangement.spacedBy(7.dp)
                                            ) {
                                                Text(
                                                    text = modeLabel,
                                                    style = MaterialTheme.typography.titleMedium,
                                                    color = MaterialTheme.colorScheme.onSurface,
                                                    maxLines = 1,
                                                    overflow = TextOverflow.Ellipsis,
                                                    modifier = Modifier.weight(1f, fill = false)
                                                )
                                                Text(
                                                    text = diffLabel,
                                                    style = MaterialTheme.typography.labelSmall,
                                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                                )
                                                if (session.botName != null) {
                                                    Text(
                                                        text = "· ${session.botName} (${if (session.wonBotMatch) "W" else "L"})",
                                                        style = MaterialTheme.typography.labelSmall,
                                                        color = if (session.wonBotMatch) palette.successDeep else palette.coralDeep,
                                                        maxLines = 1
                                                    )
                                                }
                                            }
                                            Text(
                                                text = "${session.accuracyPercent}% acc · ${String.format(Locale.US, "%.1f", session.qpm)} QPM · ${session.maxCombo}× · $dayTag",
                                                style = MaterialTheme.typography.bodySmall.copy(fontFamily = JetBrainsMonoFontFamily),
                                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis
                                            )
                                        }
                                        Spacer(Modifier.width(12.dp))
                                        Column(horizontalAlignment = Alignment.End) {
                                            Text(
                                                text = "${session.score}",
                                                style = MaterialTheme.typography.titleMedium.copy(
                                                    fontFamily = JetBrainsMonoFontFamily,
                                                    fontWeight = FontWeight.Bold
                                                ),
                                                color = MaterialTheme.colorScheme.onSurface
                                            )
                                            Text(
                                                text = "${session.correctCount}/${session.totalAnswered}",
                                                style = MaterialTheme.typography.labelSmall.copy(fontFamily = JetBrainsMonoFontFamily),
                                                color = MaterialTheme.colorScheme.onSurfaceVariant
                                            )
                                        }
                                    }
                                    if (idx < itemsToShow.lastIndex) {
                                        HorizontalDivider(
                                            color = palette.border.copy(alpha = 0.55f),
                                            modifier = Modifier.padding(horizontal = 18.dp)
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

@Composable
private fun IndexPillarBar(
    label: String,
    value: Int,
    max: Int,
    color: Color,
    onDark: Boolean = false
) {
    val palette = LocalNumSparkPalette.current
    Column(verticalArrangement = Arrangement.spacedBy(5.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelMedium,
                color = if (onDark) palette.heroInk else MaterialTheme.colorScheme.onSurface
            )
            Text(
                text = "$value / $max",
                style = MaterialTheme.typography.labelSmall.copy(
                    fontFamily = JetBrainsMonoFontFamily
                ),
                color = if (onDark) palette.heroMutedInk else MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
        LinearProgressIndicator(
            progress = { (value.toFloat() / max.coerceAtLeast(1)).coerceIn(0f, 1f) },
            modifier = Modifier
                .fillMaxWidth()
                .height(5.dp)
                .clip(RoundedCornerShape(50)),
            color = color,
            trackColor = if (onDark) Color.White.copy(alpha = 0.12f) else MaterialTheme.colorScheme.surface,
            strokeCap = StrokeCap.Round,
            gapSize = 0.dp,
            drawStopIndicator = {}
        )
    }
}

@Composable
private fun DarkTelemetryTile(
    label: String,
    value: String,
    modifier: Modifier = Modifier
) {
    val palette = LocalNumSparkPalette.current
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(16.dp),
        color = palette.heroSurfaceElevated,
        border = BorderStroke(0.8.dp, Color.White.copy(alpha = 0.08f))
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 13.dp, vertical = 10.dp),
            verticalArrangement = Arrangement.spacedBy(2.dp)
        ) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall.copy(
                    fontFamily = JetBrainsMonoFontFamily,
                    letterSpacing = 0.6.sp
                ),
                color = palette.heroMutedInk,
                maxLines = 1
            )
            Text(
                text = value,
                style = MaterialTheme.typography.titleMedium.copy(
                    fontFamily = JetBrainsMonoFontFamily,
                    fontWeight = FontWeight.Bold
                ),
                color = palette.heroInk,
                maxLines = 1
            )
        }
    }
}

