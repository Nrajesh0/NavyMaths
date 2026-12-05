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
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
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
import androidx.compose.material.icons.automirrored.rounded.TrendingUp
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
import androidx.compose.ui.graphics.Brush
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
import com.example.ui.components.ChunkyButton
import com.example.ui.components.CleanCard
import com.example.ui.components.PerformanceTrendChart
import com.example.ui.components.RadarAxisPoint
import com.example.ui.components.SettingsGearButton
import com.example.ui.components.SkillRadarChart
import com.example.ui.components.SpeedIndexGauge
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.ui.theme.LocalNumSparkPalette
import com.example.ui.theme.NunitoFontFamily
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale
import java.util.TimeZone
import kotlin.math.roundToInt

private enum class TrendMetric(val label: String, val unit: String) {
    SPEED("Speed QPM", " QPM"),
    ACCURACY("Accuracy", "%"),
    SCORE("Score", " pts")
}

private enum class RunFilter(val label: String) {
    ALL("All"),
    SPRINTS("Sprints"),
    ARCADE("Arcade"),
    COMPETE("Duels & Quests")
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
    var selectedMetric by remember { mutableStateOf(TrendMetric.SPEED) }
    var selectedFilter by remember { mutableStateOf(RunFilter.ALL) }
    var showIndexBreakdown by remember { mutableStateOf(false) }
    var selectedHeatmapDay by remember(todayEpochDay) { mutableStateOf<Long?>(null) }

    val overallAcc = if (profile.totalSolved > 0) {
        ((profile.totalCorrect * 100.0) / profile.totalSolved).roundToInt()
    } else 0
    val statsMap = remember(operationStats) { operationStats.associateBy { it.operation } }
    val botDuelRuns = modeRecords[GameMode.BOT_DUEL.name]?.runCount ?: 0

    // Composite Potato Speed Index (0..999); only includes Arena ELO once a Bot Duel has been played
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

    // Identify strongest & weakest skill for actionable coach insight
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

    // Trend series (oldest -> newest over last 12 sessions)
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

    // Personal Bests per Mode (true all-time records from Room, sorted by activity & score)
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

    // Milestones / Achievements (true all-time best combo)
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
                accent = palette.sky
            ),
            MilestoneBadge(
                title = "Sniper Focus",
                subtitle = "92%+ overall acc",
                progress = if (profile.totalSolved >= 20) (overallAcc / 92f).coerceIn(0f, 1f) else (profile.totalSolved / 20f) * 0.4f,
                unlocked = profile.totalSolved >= 20 && overallAcc >= 92,
                icon = Icons.Rounded.TrackChanges,
                accent = palette.indigo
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
                accent = palette.coral
            ),
            MilestoneBadge(
                title = "250 Club",
                subtitle = "Solve 250 problems",
                progress = (profile.totalSolved / 250f).coerceIn(0f, 1f),
                unlocked = profile.totalSolved >= 250,
                icon = Icons.Rounded.WorkspacePremium,
                accent = palette.emeraldDeep
            )
        )
    }

    // Filtered recent runs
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

    Box(modifier = modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 580.dp),
            contentPadding = PaddingValues(start = 18.dp, end = 18.dp, top = 8.dp, bottom = 104.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // 0. INTEGRATED STATS HEADER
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
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text(
                            text = "Stats",
                            style = MaterialTheme.typography.headlineMedium.copy(
                                fontFamily = NunitoFontFamily,
                                fontWeight = FontWeight.ExtraBold
                            ),
                            color = MaterialTheme.colorScheme.onBackground
                        )
                        Surface(
                            shape = RoundedCornerShape(10.dp),
                            color = if (profile.currentStreak > 0) palette.amberSoft else palette.skySoft
                        ) {
                            Text(
                                text = if (profile.currentStreak > 0) {
                                    "${profile.currentStreak}d streak · $solvedToday today"
                                } else {
                                    "$solvedToday solved today"
                                },
                                color = if (profile.currentStreak > 0) palette.amberDeep else palette.skyDeep,
                                style = MaterialTheme.typography.labelSmall.copy(
                                    fontFamily = JetBrainsMonoFontFamily,
                                    fontWeight = FontWeight.ExtraBold
                                ),
                                modifier = Modifier.padding(horizontal = 9.dp, vertical = 4.dp)
                            )
                        }
                    }
                    SettingsGearButton(
                        onClick = {
                            SoundEffectEngine.playTap()
                            onOpenSettings()
                        }
                    )
                }
            }

            // 1. HERO PERFORMANCE CARD: Circular Speed Index Gauge + Breakdown + Actionable Coach Insight
            item {
                Surface(
                    shape = RoundedCornerShape(26.dp),
                    color = MaterialTheme.colorScheme.surface,
                    border = BorderStroke(1.2.dp, palette.border),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(
                                Brush.linearGradient(
                                    colors = listOf(
                                        palette.sky.copy(alpha = if (palette.isDark) 0.14f else 0.06f),
                                        palette.indigo.copy(alpha = if (palette.isDark) 0.09f else 0.03f),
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
                                SpeedIndexGauge(
                                    score = brainScore,
                                    rankLabel = rankLabel,
                                    size = 126.dp
                                )
                                Spacer(Modifier.width(12.dp))
                                Column(
                                    modifier = Modifier.weight(1f),
                                    verticalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Text(
                                            text = "Speed Index",
                                            style = MaterialTheme.typography.titleLarge.copy(
                                                fontFamily = NunitoFontFamily,
                                                fontWeight = FontWeight.ExtraBold
                                            ),
                                            color = MaterialTheme.colorScheme.onSurface
                                        )
                                        Surface(
                                            onClick = {
                                                SoundEffectEngine.playTap()
                                                showIndexBreakdown = !showIndexBreakdown
                                            },
                                            shape = RoundedCornerShape(9.dp),
                                            color = palette.subtleSurface,
                                            border = BorderStroke(1.dp, palette.border.copy(alpha = 0.7f)),
                                            modifier = Modifier.testTag("stats_index_breakdown_btn")
                                        ) {
                                            Row(
                                                modifier = Modifier.padding(horizontal = 7.dp, vertical = 4.dp),
                                                verticalAlignment = Alignment.CenterVertically
                                            ) {
                                                Text(
                                                    text = "Split",
                                                    style = MaterialTheme.typography.labelSmall.copy(
                                                        fontWeight = FontWeight.Bold,
                                                        fontSize = 10.sp
                                                    ),
                                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                                )
                                                Icon(
                                                    imageVector = if (showIndexBreakdown) Icons.Rounded.KeyboardArrowUp else Icons.Rounded.KeyboardArrowDown,
                                                    contentDescription = "Toggle index breakdown",
                                                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                                    modifier = Modifier.size(14.dp)
                                                )
                                            }
                                        }
                                    }
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                                    ) {
                                        MiniStatTile("Solved", "${profile.totalSolved}", palette.emeraldDeep, Modifier.weight(1f))
                                        MiniStatTile("Accuracy", if (profile.totalSolved > 0) "$overallAcc%" else "—", palette.skyDeep, Modifier.weight(1f))
                                    }
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                                    ) {
                                        MiniStatTile("Peak QPM", String.format(Locale.US, "%.1f", profile.bestQpm), palette.indigoDeep, Modifier.weight(1f))
                                        MiniStatTile("Arena ELO", if (botDuelRuns > 0) "${profile.botElo}" else "1000*", palette.amberDeep, Modifier.weight(1f))
                                    }
                                }
                            }

                            AnimatedVisibility(visible = showIndexBreakdown) {
                                Surface(
                                    shape = RoundedCornerShape(14.dp),
                                    color = palette.subtleSurface,
                                    border = BorderStroke(1.dp, palette.border.copy(alpha = 0.65f)),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Column(
                                        modifier = Modifier.padding(12.dp),
                                        verticalArrangement = Arrangement.spacedBy(7.dp)
                                    ) {
                                        IndexPillarBar("Speed (QPM)", speedIdx, 350, palette.sky)
                                        IndexPillarBar("Accuracy", accIdx, 250, palette.emerald)
                                        IndexPillarBar(
                                            label = if (botDuelRuns > 0) "Arena ELO" else "Arena ELO (play 1 duel)",
                                            value = eloIdx,
                                            max = 250,
                                            color = palette.amber
                                        )
                                        IndexPillarBar("Streak", streakIdx, 150, palette.coral)
                                    }
                                }
                            }

                            // Actionable Coach Insight Strip (Strongest vs Focus Area + 1-tap Drill CTA)
                            Surface(
                                shape = RoundedCornerShape(16.dp),
                                color = palette.subtleSurface,
                                border = BorderStroke(1.dp, palette.border.copy(alpha = 0.7f)),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(horizontal = 12.dp, vertical = 10.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        val insightTitle = if (strongestOp != null && weakestOp != OperationType.MIXED && strongestOp != weakestOp) {
                                            "Focus: ${weakestOp.label} · Top: ${strongestOp.label}"
                                        } else if (profile.totalSolved == 0) {
                                            "Calibrate your index"
                                        } else {
                                            "Next boost: ${weakestOp.label}"
                                        }
                                        val insightSub = if (profile.totalSolved == 0) {
                                            "Run a 60s sprint to start"
                                        } else {
                                            "60s focused drill"
                                        }
                                        Text(
                                            text = insightTitle,
                                            style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.ExtraBold),
                                            color = MaterialTheme.colorScheme.onSurface,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                        Text(
                                            text = insightSub,
                                            style = MaterialTheme.typography.labelSmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    }
                                    Spacer(Modifier.width(10.dp))
                                    ChunkyButton(
                                        text = "Train",
                                        leadingIcon = Icons.Rounded.PlayArrow,
                                        height = 38.dp,
                                        horizontalPadding = 14.dp,
                                        containerColor = palette.emerald,
                                        lipColor = palette.accentLip,
                                        contentColor = palette.onAccent,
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
                }
            }

            // 2. PERFORMANCE TREND CURVE CARD (Speed QPM | Accuracy | Score)
            item {
                val trendColor = when (selectedMetric) {
                    TrendMetric.SPEED -> palette.sky
                    TrendMetric.ACCURACY -> palette.emerald
                    TrendMetric.SCORE -> palette.indigo
                }
                CleanCard(contentPadding = PaddingValues(16.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.AutoMirrored.Rounded.TrendingUp, null, tint = trendColor, modifier = Modifier.size(20.dp))
                            Spacer(Modifier.width(7.dp))
                            Text(
                                text = "Progression",
                                style = MaterialTheme.typography.titleLarge.copy(
                                    fontFamily = NunitoFontFamily,
                                    fontWeight = FontWeight.ExtraBold
                                ),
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
                                        fontWeight = FontWeight.ExtraBold
                                    ),
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                )
                            }
                        }
                    }

                    Spacer(Modifier.height(10.dp))

                    // Unified Container-Backed Metric Switcher
                    Surface(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(13.dp),
                        color = palette.subtleSurface,
                        border = BorderStroke(1.dp, palette.border.copy(alpha = 0.7f))
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(4.dp),
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            TrendMetric.entries.forEach { metric ->
                                val selected = selectedMetric == metric
                                Surface(
                                    onClick = {
                                        SoundEffectEngine.playTap()
                                        selectedMetric = metric
                                    },
                                    modifier = Modifier
                                        .weight(1f)
                                        .testTag("trend_metric_${metric.name.lowercase()}"),
                                    shape = RoundedCornerShape(10.dp),
                                    color = if (selected) trendColor else Color.Transparent
                                ) {
                                    Text(
                                        text = metric.label,
                                        color = if (selected) palette.contentColorFor(trendColor) else MaterialTheme.colorScheme.onSurfaceVariant,
                                        style = MaterialTheme.typography.labelMedium.copy(
                                            fontWeight = if (selected) FontWeight.ExtraBold else FontWeight.SemiBold
                                        ),
                                        textAlign = TextAlign.Center,
                                        maxLines = 1,
                                        softWrap = false,
                                        modifier = Modifier.padding(vertical = 8.dp, horizontal = 6.dp)
                                    )
                                }
                            }
                        }
                    }

                    Spacer(Modifier.height(10.dp))

                    PerformanceTrendChart(
                        values = trendValues,
                        lineColor = trendColor,
                        unitSuffix = selectedMetric.unit,
                        labels = trendLabels,
                        isDecimalMetric = selectedMetric == TrendMetric.SPEED
                    )
                }
            }

            // 3. COGNITIVE SKILL RADAR + OPERATION MASTERY BREAKDOWN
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

                CleanCard(contentPadding = PaddingValues(16.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text(
                                text = "Skill Map",
                                style = MaterialTheme.typography.titleLarge.copy(
                                    fontFamily = NunitoFontFamily,
                                    fontWeight = FontWeight.ExtraBold
                                ),
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Text(
                                text = "Accuracy & response speed",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }

                    Spacer(Modifier.height(8.dp))
                    SkillRadarChart(axes = radarAxes)
                    Spacer(Modifier.height(8.dp))
                    HorizontalDivider(color = palette.border)
                    Spacer(Modifier.height(10.dp))

                    masteryOps.forEachIndexed { idx, op ->
                        val stat = statsMap[op.name]
                        val attempts = stat?.totalAttempts ?: 0
                        val acc = if (attempts > 0) ((stat!!.correctAttempts * 100.0) / attempts).roundToInt() else 0
                        val avgSec = if (attempts > 0) (stat!!.totalResponseMs / attempts) / 1000.0 else 0.0
                        val col = opColor(op)
                        val textCol = opTextColor(op)
                        val speedHintColor = when {
                            attempts == 0 -> MaterialTheme.colorScheme.onSurfaceVariant
                            avgSec <= 2.4 -> palette.emeraldDeep
                            avgSec <= 4.5 -> MaterialTheme.colorScheme.onSurfaceVariant
                            else -> palette.amberDeep
                        }

                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 4.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(34.dp)
                                    .clip(RoundedCornerShape(10.dp))
                                    .background(col.copy(alpha = 0.14f)),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = op.symbol,
                                    color = textCol,
                                    style = MaterialTheme.typography.titleMedium.copy(
                                        fontWeight = FontWeight.ExtraBold,
                                        fontSize = if (op.symbol.length >= 3) 10.sp else 15.sp
                                    ),
                                    maxLines = 1
                                )
                            }
                            Spacer(Modifier.width(10.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = op.label,
                                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                        color = MaterialTheme.colorScheme.onSurface,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    Text(
                                        text = if (attempts > 0) "$acc% · ${String.format(Locale.US, "%.1fs", avgSec)} · $attempts" else "Not tested",
                                        style = MaterialTheme.typography.labelSmall.copy(fontFamily = JetBrainsMonoFontFamily),
                                        color = speedHintColor
                                    )
                                }
                                Spacer(Modifier.height(5.dp))
                                LinearProgressIndicator(
                                    progress = { (acc / 100f).coerceIn(0f, 1f) },
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(6.dp)
                                        .clip(RoundedCornerShape(50)),
                                    color = col,
                                    trackColor = palette.subtleSurface,
                                    strokeCap = StrokeCap.Round
                                )
                            }
                            Spacer(Modifier.width(8.dp))
                            Surface(
                                onClick = {
                                    SoundEffectEngine.playTap()
                                    onTrainOperation(op)
                                },
                                shape = RoundedCornerShape(10.dp),
                                color = col.copy(alpha = 0.15f),
                                border = BorderStroke(1.dp, col.copy(alpha = 0.25f)),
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
                                        color = textCol,
                                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.ExtraBold),
                                        maxLines = 1,
                                        softWrap = false
                                    )
                                }
                            }
                        }
                        if (idx < masteryOps.lastIndex) Spacer(Modifier.height(2.dp))
                    }
                }
            }

            // 4. PERSONAL RECORDS BY MODE (Horizontal Showcase)
            item {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text(
                        text = "Personal Records",
                        style = MaterialTheme.typography.titleLarge.copy(
                            fontFamily = NunitoFontFamily,
                            fontWeight = FontWeight.ExtraBold
                        ),
                        color = MaterialTheme.colorScheme.onBackground,
                        modifier = Modifier.padding(start = 2.dp)
                    )
                    LazyRow(
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        items(modeRecordList, key = { it.mode.name }) { rec ->
                            val mode = rec.mode
                            val (accent, textAccent) = when (mode) {
                                GameMode.SPEED_DRILL -> palette.emerald to palette.emeraldDeep
                                GameMode.DAILY_CHALLENGE -> palette.amber to palette.amberDeep
                                GameMode.ARCADE_DROP -> palette.sky to palette.skyDeep
                                GameMode.BOT_DUEL -> palette.indigo to palette.indigoDeep
                                GameMode.SURVIVAL -> palette.coral to palette.coralDeep
                                GameMode.ARCADE_TRUE_FALSE -> palette.amber to palette.amberDeep
                                GameMode.ARCADE_MATRIX -> palette.indigo to palette.indigoDeep
                                GameMode.ARCADE_OPERATOR -> palette.emerald to palette.emeraldDeep
                                GameMode.QUEST -> palette.amber to palette.amberDeep
                            }
                            Surface(
                                shape = RoundedCornerShape(18.dp),
                                color = MaterialTheme.colorScheme.surface,
                                border = BorderStroke(1.dp, if (rec.bestScore > 0) accent.copy(alpha = 0.40f) else palette.border),
                                modifier = Modifier.width(148.dp)
                            ) {
                                Column(modifier = Modifier.padding(13.dp)) {
                                    Surface(
                                        shape = RoundedCornerShape(8.dp),
                                        color = accent.copy(alpha = 0.14f)
                                    ) {
                                        Text(
                                            text = "${rec.runCount} ${if (rec.runCount == 1) "run" else "runs"}",
                                            color = textAccent,
                                            style = MaterialTheme.typography.labelSmall.copy(
                                                fontWeight = FontWeight.ExtraBold,
                                                fontSize = 10.sp
                                            ),
                                            modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp)
                                        )
                                    }
                                    Spacer(Modifier.height(10.dp))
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
                                        text = mode.label,
                                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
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
                                            fontFamily = JetBrainsMonoFontFamily,
                                            fontSize = 10.sp
                                        ),
                                        color = if (rec.runCount > 0) textAccent else MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.7f),
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // 5. MILESTONES & ACHIEVEMENT BADGES (2-Column Grid)
            item {
                val unlockedCount = milestones.count { it.unlocked }
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(horizontal = 2.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Milestones",
                            style = MaterialTheme.typography.titleLarge.copy(
                                fontFamily = NunitoFontFamily,
                                fontWeight = FontWeight.ExtraBold
                            ),
                            color = MaterialTheme.colorScheme.onBackground
                        )
                        Surface(shape = RoundedCornerShape(10.dp), color = palette.amberSoft) {
                            Text(
                                text = "$unlockedCount / ${milestones.size} unlocked",
                                color = palette.amberDeep,
                                style = MaterialTheme.typography.labelSmall.copy(
                                    fontFamily = JetBrainsMonoFontFamily,
                                    fontWeight = FontWeight.ExtraBold
                                ),
                                modifier = Modifier.padding(horizontal = 9.dp, vertical = 4.dp)
                            )
                        }
                    }

                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        milestones.chunked(2).forEach { pair ->
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                pair.forEach { badge ->
                                    Surface(
                                        modifier = Modifier.weight(1f),
                                        shape = RoundedCornerShape(18.dp),
                                        color = MaterialTheme.colorScheme.surface,
                                        border = BorderStroke(
                                            1.dp,
                                            if (badge.unlocked) badge.accent.copy(alpha = 0.45f) else palette.border
                                        )
                                    ) {
                                        Column(modifier = Modifier.padding(13.dp)) {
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
                                                            if (badge.unlocked) badge.accent.copy(alpha = 0.16f)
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
                                                        tint = badge.accent,
                                                        modifier = Modifier.size(18.dp)
                                                    )
                                                } else {
                                                    Text(
                                                        text = "${(badge.progress * 100).toInt()}%",
                                                        style = MaterialTheme.typography.labelSmall.copy(
                                                            fontFamily = JetBrainsMonoFontFamily,
                                                            fontWeight = FontWeight.Bold
                                                        ),
                                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                                    )
                                                }
                                            }
                                            Spacer(Modifier.height(8.dp))
                                            Text(
                                                text = badge.title,
                                                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.ExtraBold),
                                                color = MaterialTheme.colorScheme.onSurface,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis
                                            )
                                            Text(
                                                text = badge.subtitle,
                                                style = MaterialTheme.typography.labelSmall,
                                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis
                                            )
                                            Spacer(Modifier.height(7.dp))
                                            LinearProgressIndicator(
                                                progress = { badge.progress },
                                                modifier = Modifier
                                                    .fillMaxWidth()
                                                    .height(5.dp)
                                                    .clip(RoundedCornerShape(50)),
                                                color = badge.accent,
                                                trackColor = palette.subtleSurface,
                                                strokeCap = StrokeCap.Round
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // 6. INTERACTIVE 35-DAY CONSISTENCY HEATMAP WITH WEEKDAY LABELS & DAY INSPECTOR
            item {
                val startDay = todayEpochDay - 34L
                CleanCard(contentPadding = PaddingValues(18.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text(
                                text = "35-Day Consistency",
                                style = MaterialTheme.typography.titleLarge.copy(
                                    fontFamily = NunitoFontFamily,
                                    fontWeight = FontWeight.ExtraBold
                                ),
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Text(
                                text = "$activeDaysLast35 active days · $solvedToday solved today",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        Surface(shape = RoundedCornerShape(10.dp), color = palette.amberSoft) {
                            Text(
                                text = "Best ${profile.bestStreak}d",
                                color = palette.amberDeep,
                                style = MaterialTheme.typography.labelSmall.copy(
                                    fontFamily = JetBrainsMonoFontFamily,
                                    fontWeight = FontWeight.ExtraBold
                                ),
                                modifier = Modifier.padding(horizontal = 9.dp, vertical = 4.dp)
                            )
                        }
                    }

                    Spacer(Modifier.height(10.dp))

                    // Weekday column initials aligned with the 7 columns
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        for (col in 0 until 7) {
                            Text(
                                text = weekdayInitialForEpochDay(startDay + col),
                                style = MaterialTheme.typography.labelSmall.copy(
                                    fontFamily = JetBrainsMonoFontFamily,
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.Bold
                                ),
                                color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.72f),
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
                                            isToday -> BorderStroke(1.4.dp, palette.sky)
                                            else -> null
                                        }
                                    ) {}
                                }
                            }
                        }
                    }

                    Spacer(Modifier.height(10.dp))

                    // Inspected day readout + intensity legend
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        val inspectedDay = selectedHeatmapDay
                        if (inspectedDay != null) {
                            val cnt = heatmapActivity[inspectedDay] ?: 0
                            Surface(
                                shape = RoundedCornerShape(8.dp),
                                color = palette.subtleSurface
                            ) {
                                Text(
                                    text = "${formatEpochDayLabel(inspectedDay, todayEpochDay)} · $cnt solved",
                                    style = MaterialTheme.typography.labelSmall.copy(
                                        fontFamily = JetBrainsMonoFontFamily,
                                        fontWeight = FontWeight.Bold
                                    ),
                                    color = MaterialTheme.colorScheme.onSurface,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                                )
                            }
                        } else {
                            Spacer(Modifier.width(1.dp))
                        }

                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text("Less", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            Spacer(Modifier.width(6.dp))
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
                                        .size(12.dp)
                                        .clip(RoundedCornerShape(3.dp))
                                        .background(swatch)
                                )
                            }
                            Spacer(Modifier.width(6.dp))
                            Text("More", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                    }
                }
            }

            // 7. FILTERABLE RECENT RUNS LOG
            item {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text(
                        text = "Recent Runs",
                        style = MaterialTheme.typography.titleLarge.copy(
                            fontFamily = NunitoFontFamily,
                            fontWeight = FontWeight.ExtraBold
                        ),
                        color = MaterialTheme.colorScheme.onBackground,
                        modifier = Modifier.padding(start = 2.dp)
                    )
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
                                shape = RoundedCornerShape(12.dp),
                                color = if (selected) palette.emerald else palette.subtleSurface,
                                modifier = Modifier.testTag("runs_filter_${filter.name.lowercase()}")
                            ) {
                                Text(
                                    text = filter.label,
                                    color = if (selected) palette.onAccent else MaterialTheme.colorScheme.onSurfaceVariant,
                                    style = MaterialTheme.typography.labelMedium.copy(
                                        fontWeight = if (selected) FontWeight.ExtraBold else FontWeight.SemiBold
                                    ),
                                    maxLines = 1,
                                    softWrap = false,
                                    modifier = Modifier.padding(horizontal = 13.dp, vertical = 7.dp)
                                )
                            }
                        }
                    }
                }
            }

            item {
                if (filteredRuns.isEmpty()) {
                    CleanCard(contentPadding = PaddingValues(24.dp)) {
                        Column(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Icon(
                                Icons.Rounded.Analytics,
                                contentDescription = null,
                                tint = palette.sky,
                                modifier = Modifier.size(34.dp)
                            )
                            Spacer(Modifier.height(8.dp))
                            Text(
                                text = "No matching runs yet",
                                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Spacer(Modifier.height(2.dp))
                            Text(
                                text = "Finish a sprint, quest, or arcade game to chart your progress",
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
                            val accColor = when {
                                session.accuracyPercent >= 90 -> palette.emeraldDeep
                                session.accuracyPercent >= 75 -> palette.skyDeep
                                else -> palette.amberDeep
                            }
                            val dayTag = formatEpochDayLabel(session.epochDay, todayEpochDay)

                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 16.dp, vertical = 13.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(7.dp)
                                    ) {
                                        Text(
                                            text = modeLabel,
                                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                            color = MaterialTheme.colorScheme.onSurface,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis,
                                            modifier = Modifier.weight(1f, fill = false)
                                        )
                                        Surface(
                                            shape = RoundedCornerShape(8.dp),
                                            color = palette.subtleSurface
                                        ) {
                                            Text(
                                                text = session.difficulty.lowercase().replaceFirstChar { it.uppercase() },
                                                style = MaterialTheme.typography.labelSmall,
                                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                                modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp)
                                            )
                                        }
                                        if (session.botName != null) {
                                            Surface(
                                                shape = RoundedCornerShape(8.dp),
                                                color = if (session.wonBotMatch) palette.emeraldSoft else palette.coralSoft
                                            ) {
                                                Text(
                                                    text = "${session.botName} · ${if (session.wonBotMatch) "W" else "L"}",
                                                    style = MaterialTheme.typography.labelSmall.copy(
                                                        fontWeight = FontWeight.ExtraBold,
                                                        fontSize = 10.sp
                                                    ),
                                                    color = if (session.wonBotMatch) palette.emeraldDeep else palette.coralDeep,
                                                    maxLines = 1,
                                                    modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                                )
                                            }
                                        }
                                    }
                                    Spacer(Modifier.height(4.dp))
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                                    ) {
                                        Text(
                                            text = "${session.accuracyPercent}% acc",
                                            color = accColor,
                                            style = MaterialTheme.typography.labelSmall.copy(
                                                fontFamily = JetBrainsMonoFontFamily,
                                                fontWeight = FontWeight.Bold
                                            )
                                        )
                                        Text(
                                            text = "· ${String.format(Locale.US, "%.1f", session.qpm)} QPM · ${session.maxCombo}× · $dayTag",
                                            style = MaterialTheme.typography.labelSmall.copy(fontFamily = JetBrainsMonoFontFamily),
                                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    }
                                }
                                Spacer(Modifier.width(8.dp))
                                Column(horizontalAlignment = Alignment.End) {
                                    Text(
                                        text = "${session.score}",
                                        style = MaterialTheme.typography.titleLarge.copy(
                                            fontFamily = JetBrainsMonoFontFamily,
                                            fontWeight = FontWeight.ExtraBold
                                        ),
                                        color = palette.emeraldDeep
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

@Composable
private fun IndexPillarBar(
    label: String,
    value: Int,
    max: Int,
    color: Color
) {
    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                color = MaterialTheme.colorScheme.onSurface
            )
            Text(
                text = "$value / $max",
                style = MaterialTheme.typography.labelSmall.copy(
                    fontFamily = JetBrainsMonoFontFamily,
                    fontWeight = FontWeight.Bold
                ),
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
        LinearProgressIndicator(
            progress = { (value.toFloat() / max.coerceAtLeast(1)).coerceIn(0f, 1f) },
            modifier = Modifier
                .fillMaxWidth()
                .height(5.dp)
                .clip(RoundedCornerShape(50)),
            color = color,
            trackColor = MaterialTheme.colorScheme.surface,
            strokeCap = StrokeCap.Round
        )
    }
}

@Composable
private fun MiniStatTile(
    label: String,
    value: String,
    accent: Color,
    modifier: Modifier = Modifier
) {
    val palette = LocalNumSparkPalette.current
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(12.dp),
        color = palette.subtleSurface,
        border = BorderStroke(1.dp, palette.border.copy(alpha = 0.65f))
    ) {
        Column(modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp)) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall.copy(
                    fontSize = 10.sp,
                    fontWeight = FontWeight.SemiBold
                ),
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1
            )
            Spacer(Modifier.height(1.dp))
            Text(
                text = value,
                style = MaterialTheme.typography.titleSmall.copy(
                    fontFamily = JetBrainsMonoFontFamily,
                    fontWeight = FontWeight.ExtraBold
                ),
                color = accent,
                maxLines = 1
            )
        }
    }
}
