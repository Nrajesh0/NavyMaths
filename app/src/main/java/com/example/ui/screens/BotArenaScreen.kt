package com.example.ui.screens

import androidx.activity.compose.BackHandler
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.local.SessionHistoryEntity
import com.example.data.local.UserProfileEntity
import com.example.data.model.BotOpponent
import com.example.data.model.GameCatalog
import com.example.data.model.GameMode
import com.example.ui.components.BotAvatar2D
import com.example.ui.components.ChunkyButton
import com.example.ui.components.CleanCard
import com.example.ui.components.MascotAvatar2D
import com.example.ui.components.PipMood
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.ui.theme.LocalNumSparkPalette
import java.util.Locale

@Composable
fun BotArenaScreen(
    profile: UserProfileEntity,
    recentSessions: List<SessionHistoryEntity>,
    todayEpochDay: Long,
    onChallengeBot: (BotOpponent) -> Unit,
    onBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    BackHandler { onBack() }
    val palette = LocalNumSparkPalette.current
    val botMatches = recentSessions.filter { it.mode == GameMode.BOT_DUEL.name }
    val wins = botMatches.count { it.wonBotMatch }
    val losses = botMatches.size - wins
    val beatenTodayIds = if (profile.dailyBotWinsEpochDay == todayEpochDay && profile.dailyBotWinsIds.isNotBlank()) {
        profile.dailyBotWinsIds.split(",").toSet()
    } else emptySet()

    val rankTitle = when {
        profile.botElo >= 2200 -> "Apex Grandmaster"
        profile.botElo >= 1800 -> "Diamond Nova"
        profile.botElo >= 1450 -> "Gold Prism"
        profile.botElo >= 1150 -> "Silver Volt"
        else -> "Spark Challenger"
    }

    val botColors = listOf(
        palette.emerald,
        palette.sky,
        palette.indigo,
        palette.amber,
        palette.coral,
        palette.amberDeep
    )

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .statusBarsPadding()
            .navigationBarsPadding(),
        contentAlignment = Alignment.TopCenter
    ) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 580.dp),
            contentPadding = PaddingValues(start = 18.dp, end = 18.dp, top = 8.dp, bottom = 36.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    IconButton(
                        onClick = onBack,
                        modifier = Modifier
                            .size(48.dp)
                            .testTag("bot_arena_back")
                    ) {
                        Icon(
                            Icons.AutoMirrored.Rounded.ArrowBack,
                            contentDescription = "Back to Games",
                            tint = MaterialTheme.colorScheme.onBackground
                        )
                    }
                    Spacer(Modifier.width(4.dp))
                    Column {
                        Text(
                            text = "Bot Duel Arena",
                            style = MaterialTheme.typography.headlineMedium,
                            color = MaterialTheme.colorScheme.onBackground
                        )
                        Text(
                            text = "1v1 real-time offline speed duels",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }

            // Rank Card with Active Mascot
            item {
                CleanCard(contentPadding = PaddingValues(18.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        MascotAvatar2D(
                            mascotId = profile.equippedMascotId,
                            mood = PipMood.FOCUSED,
                            hatId = profile.equippedHatId,
                            colorId = profile.equippedColorId,
                            fxId = profile.equippedFxId,
                            size = 76.dp
                        )
                        Spacer(Modifier.width(14.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Surface(
                                shape = RoundedCornerShape(50),
                                color = palette.indigoSoft
                            ) {
                                Text(
                                    text = rankTitle,
                                    color = palette.indigo,
                                    style = MaterialTheme.typography.labelMedium,
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                                )
                            }
                            Spacer(Modifier.height(6.dp))
                            Row(
                                verticalAlignment = Alignment.Bottom,
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Text(
                                    text = "${profile.botElo}",
                                    style = MaterialTheme.typography.displayMedium.copy(
                                        fontFamily = JetBrainsMonoFontFamily,
                                        fontWeight = FontWeight.Bold
                                    ),
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                Text(
                                    text = "ELO  ·  ${wins}W ${losses}L",
                                    style = MaterialTheme.typography.labelLarge,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    modifier = Modifier.padding(bottom = 5.dp)
                                )
                            }
                        }
                    }
                }
            }

            item {
                Text(
                    text = "Ranked Opponents",
                    style = MaterialTheme.typography.titleLarge,
                    color = MaterialTheme.colorScheme.onBackground,
                    modifier = Modifier.padding(top = 4.dp, start = 2.dp)
                )
            }

            itemsIndexed(GameCatalog.bots, key = { _, b -> b.id }) { idx, bot ->
                val accent = botColors[idx % botColors.size]
                val beaten = botMatches.any { it.botName == bot.name && it.wonBotMatch }
                val dailyClaimed = beatenTodayIds.contains(bot.id)
                val repeatCoins = (bot.rewardCoins * 0.25).toInt().coerceAtLeast(10)

                CleanCard(contentPadding = PaddingValues(16.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        BotAvatar2D(
                            accentColor = accent,
                            variantIndex = idx,
                            size = 56.dp
                        )
                        Spacer(Modifier.width(14.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Text(
                                    text = bot.name,
                                    style = MaterialTheme.typography.titleLarge,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                Surface(
                                    shape = RoundedCornerShape(8.dp),
                                    color = accent.copy(alpha = if (palette.isDark) 0.22f else 0.13f)
                                ) {
                                    Text(
                                        text = bot.playStyle.badge,
                                        color = if (palette.isDark) Color.White else accent,
                                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                        modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp)
                                    )
                                }
                            }
                            Spacer(Modifier.height(2.dp))
                            Text(
                                text = "ELO ${bot.elo} · ${bot.difficulty.label} · ${String.format(Locale.US, "~%.1fs/q", bot.avgSecondsPerQuestion)}",
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Spacer(Modifier.height(3.dp))
                            Text(
                                text = if (!dailyClaimed) {
                                    "+${bot.rewardCoins} daily bounty · ${bot.durationSeconds}s"
                                } else {
                                    "Daily claimed · +$repeatCoins repeat · ${if (beaten) "Beaten" else ""}"
                                },
                                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                                color = if (!dailyClaimed) palette.amberDeep else MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        Spacer(Modifier.width(10.dp))
                        ChunkyButton(
                            text = "Duel",
                            containerColor = palette.emerald,
                            lipColor = palette.emeraldDeep,
                            contentColor = Color.White,
                            height = 40.dp,
                            onClick = { onChallengeBot(bot) },
                            testTag = "challenge_bot_${bot.id}",
                            modifier = Modifier.width(84.dp)
                        )
                    }
                }
            }
        }
    }
}
