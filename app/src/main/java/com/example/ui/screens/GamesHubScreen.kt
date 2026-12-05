package com.example.ui.screens

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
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
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.rounded.Calculate
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.EmojiEvents
import androidx.compose.material.icons.rounded.GridView
import androidx.compose.material.icons.rounded.Groups
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.SportsEsports
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.audio.SoundEffectEngine
import com.example.data.local.ModeRecordSummary
import com.example.data.local.UserProfileEntity
import com.example.data.model.Difficulty
import com.example.data.model.GameMode
import com.example.ui.components.BotAvatar2D
import com.example.ui.components.CoinsChip
import com.example.ui.components.SegmentedControl
import com.example.ui.components.SettingsGearButton
import com.example.ui.components.rememberIsLifecycleStarted
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.ui.theme.LocalNumSparkPalette
import com.example.ui.theme.NunitoFontFamily

@Composable
fun GamesHubScreen(
    profile: UserProfileEntity,
    modeRecords: Map<String, ModeRecordSummary>,
    onOpenBotArena: () -> Unit,
    onLaunchMathDrop: (Difficulty) -> Unit,
    onLaunchTrueFalse: (Difficulty) -> Unit,
    onLaunchTargetMatrix: (Difficulty) -> Unit,
    onLaunchOperatorRush: (Difficulty) -> Unit,
    onLaunchSplitDuel: () -> Unit,
    onOpenSettings: () -> Unit,
    modifier: Modifier = Modifier
) {
    val palette = LocalNumSparkPalette.current
    var selectedDifficulty by remember { mutableStateOf(Difficulty.MEDIUM) }

    val bestDrop = modeRecords[GameMode.ARCADE_DROP.name]?.bestScore ?: 0
    val bestTf = modeRecords[GameMode.ARCADE_TRUE_FALSE.name]?.bestScore ?: 0
    val bestMatrix = modeRecords[GameMode.ARCADE_MATRIX.name]?.bestScore ?: 0
    val bestOp = modeRecords[GameMode.ARCADE_OPERATOR.name]?.bestScore ?: 0

    Box(modifier = modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 580.dp)
                .testTag("games_hub_screen"),
            contentPadding = PaddingValues(start = 18.dp, end = 18.dp, top = 8.dp, bottom = 104.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // Integrated Games Header
            item {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .statusBarsPadding()
                        .padding(top = 4.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Games",
                        style = MaterialTheme.typography.headlineMedium.copy(
                            fontFamily = NunitoFontFamily,
                            fontWeight = FontWeight.ExtraBold
                        ),
                        color = MaterialTheme.colorScheme.onBackground
                    )
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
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

            // FEATURED LIVE-ANIMATED BANNER: MATH DROP
            item {
                Surface(
                    onClick = {
                        SoundEffectEngine.playTap()
                        onLaunchMathDrop(selectedDifficulty)
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("game_card_math_drop"),
                    shape = RoundedCornerShape(26.dp),
                    color = MaterialTheme.colorScheme.surface,
                    border = BorderStroke(1.2.dp, palette.emerald.copy(alpha = if (palette.isDark) 0.42f else 0.34f))
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(
                                Brush.linearGradient(
                                    colors = listOf(
                                        palette.emerald.copy(alpha = if (palette.isDark) 0.18f else 0.09f),
                                        Color.Transparent
                                    )
                                )
                            )
                            .padding(16.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            LiveAnimatedDropThumbnail(
                                emerald = palette.emerald,
                                amber = palette.amber,
                                sky = palette.sky,
                                modifier = Modifier.size(84.dp)
                            )
                            Spacer(Modifier.width(14.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    Surface(shape = RoundedCornerShape(8.dp), color = palette.emerald) {
                                        Text(
                                            text = "FEATURED",
                                            color = palette.onAccent,
                                            style = MaterialTheme.typography.labelSmall.copy(
                                                fontWeight = FontWeight.ExtraBold,
                                                fontSize = 9.5.sp
                                            ),
                                            modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp)
                                        )
                                    }
                                    Text(
                                        text = "3 Lives · Freeze Bonus",
                                        color = palette.emeraldDeep,
                                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                        maxLines = 1
                                    )
                                }
                                Spacer(Modifier.height(4.dp))
                                Text(
                                    text = "Math Drop",
                                    style = MaterialTheme.typography.titleLarge.copy(
                                        fontFamily = NunitoFontFamily,
                                        fontWeight = FontWeight.ExtraBold
                                    ),
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                Text(
                                    text = "Tap falling blocks fast.",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    maxLines = 1
                                )
                                Spacer(Modifier.height(9.dp))
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Icon(Icons.Rounded.EmojiEvents, null, tint = palette.amber, modifier = Modifier.size(15.dp))
                                        Spacer(Modifier.width(4.dp))
                                        Text(
                                            text = if (bestDrop > 0) "HI $bestDrop" else "New Record",
                                            color = palette.amberDeep,
                                            style = MaterialTheme.typography.labelMedium.copy(
                                                fontFamily = JetBrainsMonoFontFamily,
                                                fontWeight = FontWeight.Bold
                                            )
                                        )
                                    }
                                    Surface(shape = RoundedCornerShape(12.dp), color = palette.emerald) {
                                        Row(
                                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Icon(Icons.Rounded.PlayArrow, null, tint = palette.onAccent, modifier = Modifier.size(16.dp))
                                            Spacer(Modifier.width(3.dp))
                                            Text(
                                                text = "Play",
                                                color = palette.onAccent,
                                                style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.ExtraBold)
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // Arcade Difficulty Selector
            item {
                SegmentedControl(
                    options = listOf(Difficulty.EASY, Difficulty.MEDIUM, Difficulty.HARD),
                    selected = selectedDifficulty,
                    labelFor = { "${it.label} Mode" },
                    tagFor = { "arcade_diff_${it.name.lowercase()}" },
                    onSelect = {
                        SoundEffectEngine.playTap()
                        selectedDifficulty = it
                    }
                )
            }

            // 2×2 VIBRANT ARCADE GRID (Balanced, High-Contrast in Light & Dark)
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    // Bot Duel Arena Tile
                    ArcadeGridTile(
                        title = "Bot Arena",
                        subtitle = "6 ranked AI rivals",
                        tag = "${profile.botElo} ELO",
                        highScoreText = "1v1 Duels",
                        accent = palette.indigo,
                        textAccent = palette.indigoDeep,
                        soft = palette.indigoSoft,
                        testTag = "game_card_bot_arena",
                        onClick = {
                            SoundEffectEngine.playTap()
                            onOpenBotArena()
                        },
                        iconSlot = {
                            BotAvatar2D(accentColor = palette.indigo, variantIndex = 1, size = 44.dp)
                        },
                        modifier = Modifier.weight(1f)
                    )

                    // True / False Blitz Tile
                    ArcadeGridTile(
                        title = "True / False",
                        subtitle = "Spot sneaky decoys",
                        tag = "3 LIVES",
                        highScoreText = if (bestTf > 0) "HI $bestTf" else "Reflex",
                        accent = palette.sky,
                        textAccent = palette.skyDeep,
                        soft = palette.skySoft,
                        testTag = "game_card_true_false",
                        onClick = {
                            SoundEffectEngine.playTap()
                            onLaunchTrueFalse(selectedDifficulty)
                        },
                        iconSlot = {
                            IconTileBadge(Icons.Rounded.CheckCircle, palette.skyDeep, palette.skySoft, palette.sky)
                        },
                        modifier = Modifier.weight(1f)
                    )
                }
            }

            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    // Target Matrix Tile
                    ArcadeGridTile(
                        title = "Target Matrix",
                        subtitle = "3×3 pair scanner",
                        tag = "60S GRID",
                        highScoreText = if (bestMatrix > 0) "HI $bestMatrix" else "Visual",
                        accent = palette.amber,
                        textAccent = palette.amberDeep,
                        soft = palette.amberSoft,
                        testTag = "game_card_target_matrix",
                        onClick = {
                            SoundEffectEngine.playTap()
                            onLaunchTargetMatrix(selectedDifficulty)
                        },
                        iconSlot = {
                            IconTileBadge(Icons.Rounded.GridView, palette.amberDeep, palette.amberSoft, palette.amber)
                        },
                        modifier = Modifier.weight(1f)
                    )

                    // Operator Rush Tile
                    ArcadeGridTile(
                        title = "Operator Rush",
                        subtitle = "Pick +, −, ×, ÷ fast",
                        tag = "60S RUSH",
                        highScoreText = if (bestOp > 0) "HI $bestOp" else "Speed",
                        accent = palette.coral,
                        textAccent = palette.coralDeep,
                        soft = palette.coralSoft,
                        testTag = "game_card_operator_rush",
                        onClick = {
                            SoundEffectEngine.playTap()
                            onLaunchOperatorRush(selectedDifficulty)
                        },
                        iconSlot = {
                            IconTileBadge(Icons.Rounded.Calculate, palette.coralDeep, palette.coralSoft, palette.coral)
                        },
                        modifier = Modifier.weight(1f)
                    )
                }
            }

            // 2-PLAYER SPLIT DUEL PARTY BANNER (1v1 Face-to-Face on One Device!)
            item {
                Surface(
                    onClick = {
                        SoundEffectEngine.playTap()
                        onLaunchSplitDuel()
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("game_card_split_duel"),
                    shape = RoundedCornerShape(24.dp),
                    color = MaterialTheme.colorScheme.surface,
                    border = BorderStroke(1.dp, palette.border)
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(
                                Brush.horizontalGradient(
                                    listOf(
                                        palette.sky.copy(alpha = if (palette.isDark) 0.12f else 0.06f),
                                        palette.coral.copy(alpha = if (palette.isDark) 0.10f else 0.05f)
                                    )
                                )
                            )
                            .padding(16.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(14.dp)
                        ) {
                            Surface(
                                shape = RoundedCornerShape(16.dp),
                                color = palette.skySoft,
                                border = BorderStroke(1.dp, palette.sky.copy(alpha = 0.28f)),
                                modifier = Modifier.size(52.dp)
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Icon(
                                        imageVector = Icons.Rounded.Groups,
                                        contentDescription = "2-Player Split Duel",
                                        tint = palette.skyDeep,
                                        modifier = Modifier.size(28.dp)
                                    )
                                }
                            }
                            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    Surface(shape = RoundedCornerShape(7.dp), color = palette.coral) {
                                        Text(
                                            text = "2P PARTY",
                                            color = palette.onCoral,
                                            style = MaterialTheme.typography.labelSmall.copy(
                                                fontWeight = FontWeight.ExtraBold,
                                                fontSize = 9.5.sp
                                            ),
                                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                        )
                                    }
                                    Text(
                                        text = "Same Device · 180° Split",
                                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                        color = palette.skyDeep
                                    )
                                }
                                Text(
                                    text = "Split-Screen Duel",
                                    style = MaterialTheme.typography.titleMedium.copy(
                                        fontFamily = NunitoFontFamily,
                                        fontWeight = FontWeight.ExtraBold
                                    ),
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                Text(
                                    text = "1v1 on one screen.",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    maxLines = 1
                                )
                            }
                            Surface(
                                shape = CircleShape,
                                color = palette.sky,
                                modifier = Modifier.size(36.dp)
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Icon(
                                        Icons.AutoMirrored.Rounded.ArrowForward,
                                        contentDescription = "Play Split Duel",
                                        tint = palette.contentColorFor(palette.sky),
                                        modifier = Modifier.size(18.dp)
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // COMPACT ARCADE PROGRESS FOOTER (Balances the bottom of the screen cleanly)
            item {
                val totalArcadeRuns = remember(modeRecords) {
                    modeRecords.entries
                        .filter { (mode, _) -> mode.startsWith("ARCADE_") || mode == GameMode.BOT_DUEL.name }
                        .sumOf { it.value.runCount }
                }
                val topArcadeScore = maxOf(bestDrop, bestTf, bestMatrix, bestOp)
                Surface(
                    shape = RoundedCornerShape(20.dp),
                    color = MaterialTheme.colorScheme.surface,
                    border = BorderStroke(1.dp, palette.border),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 14.dp, vertical = 12.dp),
                        horizontalArrangement = Arrangement.SpaceEvenly,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        ArcadeFooterStat("Arcade Runs", "$totalArcadeRuns", palette.emeraldDeep, Modifier.weight(1f))
                        Box(
                            modifier = Modifier
                                .width(1.dp)
                                .height(28.dp)
                                .background(palette.border)
                        )
                        ArcadeFooterStat("Top Arcade", if (topArcadeScore > 0) "$topArcadeScore" else "—", palette.amberDeep, Modifier.weight(1f))
                        Box(
                            modifier = Modifier
                                .width(1.dp)
                                .height(28.dp)
                                .background(palette.border)
                        )
                        ArcadeFooterStat("Arena ELO", "${profile.botElo}", palette.indigoDeep, Modifier.weight(1f))
                    }
                }
            }
        }
    }
}

@Composable
private fun ArcadeFooterStat(
    label: String,
    value: String,
    accent: Color,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = value,
            style = MaterialTheme.typography.titleMedium.copy(
                fontFamily = JetBrainsMonoFontFamily,
                fontWeight = FontWeight.ExtraBold
            ),
            color = accent,
            maxLines = 1
        )
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            maxLines = 1
        )
    }
}

@Composable
private fun ArcadeGridTile(
    title: String,
    subtitle: String,
    tag: String,
    highScoreText: String,
    accent: Color,
    textAccent: Color,
    soft: Color,
    testTag: String,
    onClick: () -> Unit,
    iconSlot: @Composable () -> Unit,
    modifier: Modifier = Modifier
) {
    val palette = LocalNumSparkPalette.current
    Surface(
        onClick = onClick,
        modifier = modifier.testTag(testTag),
        shape = RoundedCornerShape(22.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, palette.border),
        shadowElevation = 0.dp
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(
                    Brush.verticalGradient(
                        colors = listOf(
                            accent.copy(alpha = if (palette.isDark) 0.11f else 0.05f),
                            Color.Transparent
                        )
                    )
                )
                .padding(14.dp)
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    iconSlot()
                    Surface(
                        shape = RoundedCornerShape(8.dp),
                        color = soft,
                        border = BorderStroke(1.dp, accent.copy(alpha = if (palette.isDark) 0.30f else 0.26f))
                    ) {
                        Text(
                            text = tag,
                            color = textAccent,
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontFamily = JetBrainsMonoFontFamily,
                                fontWeight = FontWeight.ExtraBold,
                                fontSize = 9.5.sp
                            ),
                            maxLines = 1,
                            softWrap = false,
                            modifier = Modifier.padding(horizontal = 7.dp, vertical = 3.dp)
                        )
                    }
                }

                Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    Text(
                        text = title,
                        style = MaterialTheme.typography.titleMedium.copy(
                            fontFamily = NunitoFontFamily,
                            fontWeight = FontWeight.ExtraBold
                        ),
                        color = MaterialTheme.colorScheme.onSurface,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = subtitle,
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = highScoreText,
                        color = textAccent,
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontFamily = JetBrainsMonoFontFamily,
                            fontWeight = FontWeight.ExtraBold
                        ),
                        maxLines = 1
                    )
                    Surface(
                        shape = CircleShape,
                        color = soft,
                        border = BorderStroke(1.dp, accent.copy(alpha = 0.28f))
                    ) {
                        Icon(
                            Icons.AutoMirrored.Rounded.ArrowForward,
                            contentDescription = "Play $title",
                            tint = textAccent,
                            modifier = Modifier
                                .padding(5.dp)
                                .size(14.dp)
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun IconTileBadge(icon: ImageVector, tint: Color, bg: Color, borderAccent: Color) {
    Surface(
        shape = RoundedCornerShape(14.dp),
        color = bg,
        border = BorderStroke(1.dp, borderAccent.copy(alpha = 0.28f)),
        modifier = Modifier.size(44.dp)
    ) {
        Box(contentAlignment = Alignment.Center) {
            Icon(icon, contentDescription = null, tint = tint, modifier = Modifier.size(23.dp))
        }
    }
}

@Composable
private fun LiveAnimatedDropThumbnail(
    emerald: Color,
    amber: Color,
    sky: Color,
    modifier: Modifier = Modifier
) {
    val isStarted = rememberIsLifecycleStarted()
    val fallState: androidx.compose.runtime.State<Float> = if (isStarted) {
        val inf = rememberInfiniteTransition(label = "drop_thumb")
        inf.animateFloat(
            initialValue = 0f,
            targetValue = 1f,
            animationSpec = infiniteRepeatable(tween(2400, easing = LinearEasing), RepeatMode.Restart),
            label = "drop_fall"
        )
    } else {
        remember { androidx.compose.runtime.mutableFloatStateOf(0.2f) }
    }

    val palette = LocalNumSparkPalette.current
    val boardBg = if (palette.isDark) MaterialTheme.colorScheme.background else palette.subtleSurface
    val laneLine = if (palette.isDark) Color.White.copy(alpha = 0.09f) else MaterialTheme.colorScheme.onSurface.copy(alpha = 0.09f)
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(18.dp),
        color = boardBg,
        border = BorderStroke(1.dp, palette.border)
    ) {
        Canvas(modifier = Modifier.fillMaxSize().padding(8.dp)) {
            val fall = fallState.value
            val w = size.width
            val h = size.height
            val colW = w / 3f
            drawLine(laneLine, Offset(colW, 0f), Offset(colW, h * 0.88f), 1.5f)
            drawLine(laneLine, Offset(colW * 2f, 0f), Offset(colW * 2f, h * 0.88f), 1.5f)

            val y1 = ((fall + 0.05f) % 1f) * h * 0.66f
            val y2 = ((fall + 0.42f) % 1f) * h * 0.66f
            val y3 = ((fall + 0.72f) % 1f) * h * 0.66f

            drawRoundRect(sky, Offset(2f, y1), Size(colW - 4f, h * 0.22f), CornerRadius(5f, 5f))
            drawRoundRect(emerald, Offset(colW + 2f, y2), Size(colW - 4f, h * 0.22f), CornerRadius(5f, 5f))
            drawRoundRect(amber, Offset(colW * 2f + 2f, y3), Size(colW - 4f, h * 0.22f), CornerRadius(5f, 5f))
            drawLine(palette.coral, Offset(0f, h * 0.90f), Offset(w, h * 0.90f), 3f)
        }
    }
}
