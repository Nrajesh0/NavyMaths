package com.example.ui.screens

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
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
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.EmojiEvents
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material.icons.rounded.StarOutline
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.audio.SoundEffectEngine
import com.example.data.local.QuestProgressEntity
import com.example.data.model.ChapterChest
import com.example.data.model.GameCatalog
import com.example.data.model.QuestNode
import com.example.data.model.QuestRuleType
import com.example.ui.components.AnimatedQuestChest
import com.example.ui.components.ChunkyButton
import com.example.ui.components.CleanCard
import com.example.ui.components.MascotAvatar2D
import com.example.ui.components.PipMood
import com.example.ui.components.QuestChestOpeningOverlay
import com.example.ui.components.QuestChestState
import com.example.ui.components.SettingsGearButton
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.ui.theme.LocalNumSparkPalette
import com.example.ui.theme.NunitoFontFamily
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun QuestMapScreen(
    questProgress: Map<String, QuestProgressEntity>,
    claimedChestIds: Set<String>,
    equippedMascotId: String,
    equippedHatId: String,
    equippedColorId: String,
    equippedFxId: String,
    onStartQuest: (QuestNode) -> Unit,
    onClaimChest: (ChapterChest) -> Unit,
    onOpenSettings: () -> Unit,
    modifier: Modifier = Modifier
) {
    val palette = LocalNumSparkPalette.current
    val nodes = GameCatalog.questNodes
    val totalStars = questProgress.values.sumOf { it.starsEarned }
    val maxStars = nodes.size * 3
    var selectedNode by remember { mutableStateOf<QuestNode?>(null) }
    var openingChest by remember { mutableStateOf<Triple<ChapterChest, Color, Color>?>(null) }
    val lockedChestShakes = remember { mutableStateMapOf<String, Int>() }
    val listState = rememberLazyListState()
    val scope = rememberCoroutineScope()

    fun isNodeUnlocked(index: Int): Boolean {
        if (index == 0) return true
        return (questProgress[nodes[index - 1].id]?.starsEarned ?: 0) >= 1
    }

    val chapterThemes = listOf(
        palette.emerald to palette.emeraldDeep,
        palette.sky to palette.skyDeep,
        palette.indigo to palette.indigoDeep,
        palette.amber to palette.amberDeep
    )

    Box(modifier = modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
        LazyColumn(
            state = listState,
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 580.dp),
            contentPadding = PaddingValues(start = 18.dp, end = 18.dp, top = 8.dp, bottom = 104.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Integrated Quests Header + Chapter Jump Pills
            item {
                Column(
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                    modifier = Modifier
                        .statusBarsPadding()
                        .padding(top = 4.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Quests",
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
                            Surface(
                                shape = RoundedCornerShape(50),
                                color = palette.amberSoft
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Icon(Icons.Rounded.Star, null, tint = palette.amber, modifier = Modifier.size(16.dp))
                                    Spacer(Modifier.width(4.dp))
                                    Text(
                                        text = "$totalStars/$maxStars",
                                        color = palette.amberDeep,
                                        style = MaterialTheme.typography.labelLarge.copy(fontFamily = JetBrainsMonoFontFamily)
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

                    // Chapter Jump Pills (Ch 1 .. Ch 4)
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        for (ch in 1..4) {
                            val (chFill, _) = chapterThemes[ch - 1]
                            val chStars = nodes.filter { it.chapter == ch }
                                .sumOf { questProgress[it.id]?.starsEarned ?: 0 }
                            Surface(
                                onClick = {
                                    // Header is index 0; each chapter starts at 1 + (ch-1)*4
                                    scope.launch { listState.animateScrollToItem(1 + (ch - 1) * 4) }
                                },
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("quest_jump_ch_$ch"),
                                shape = RoundedCornerShape(12.dp),
                                color = palette.subtleSurface
                            ) {
                                Row(
                                    modifier = Modifier.padding(vertical = 8.dp, horizontal = 6.dp),
                                    horizontalArrangement = Arrangement.Center,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(8.dp)
                                            .clip(CircleShape)
                                            .background(chFill)
                                    )
                                    Spacer(Modifier.width(5.dp))
                                    Text(
                                        text = "Ch $ch",
                                        style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                                        color = MaterialTheme.colorScheme.onSurface
                                    )
                                    if (chStars > 0) {
                                        Spacer(Modifier.width(3.dp))
                                        Text(
                                            text = "$chStars★",
                                            style = MaterialTheme.typography.labelSmall.copy(fontFamily = JetBrainsMonoFontFamily),
                                            color = palette.amberDeep
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }

            itemsIndexed(nodes, key = { _, n -> n.id }) { index, node ->
                val isFirstInChapter = index == 0 || nodes[index - 1].chapter != node.chapter
                val isLastInChapter = index == nodes.lastIndex || nodes[index + 1].chapter != node.chapter
                val (chapterFill, chapterDeep) = chapterThemes[(node.chapter - 1).coerceIn(0, 3)]
                val unlocked = isNodeUnlocked(index)
                val progress = questProgress[node.id]
                val stars = progress?.starsEarned ?: 0
                val isCurrentFrontier = unlocked && stars == 0

                val offsetDp = when (index % 4) {
                    0 -> (-42).dp
                    1 -> 34.dp
                    2 -> 46.dp
                    else -> (-10).dp
                }

                Column(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    if (isFirstInChapter) {
                        Spacer(Modifier.height(4.dp))
                        val chStars = nodes.filter { it.chapter == node.chapter }
                            .sumOf { questProgress[it.id]?.starsEarned ?: 0 }
                        val bannerFg = palette.contentColorFor(chapterFill)
                        Surface(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(20.dp),
                            color = chapterFill
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 18.dp, vertical = 14.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column {
                                    Text(
                                        text = "CHAPTER ${node.chapter}  ·  ${node.difficulty.label.uppercase()}",
                                        color = bannerFg.copy(alpha = 0.84f),
                                        style = MaterialTheme.typography.labelSmall
                                    )
                                    Spacer(Modifier.height(2.dp))
                                    Text(
                                        text = node.chapterName,
                                        color = bannerFg,
                                        style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.ExtraBold)
                                    )
                                }
                                Surface(
                                    shape = RoundedCornerShape(12.dp),
                                    color = bannerFg.copy(alpha = 0.18f)
                                ) {
                                    Text(
                                        text = "$chStars / 12★",
                                        color = bannerFg,
                                        style = MaterialTheme.typography.labelMedium.copy(
                                            fontFamily = JetBrainsMonoFontFamily,
                                            fontWeight = FontWeight.Bold
                                        ),
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                                    )
                                }
                            }
                        }
                        Spacer(Modifier.height(14.dp))
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.Center,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        if (isCurrentFrontier && offsetDp >= 0.dp) {
                            MascotAvatar2D(
                                mascotId = equippedMascotId,
                                mood = PipMood.CHEER,
                                hatId = equippedHatId,
                                colorId = equippedColorId,
                                fxId = equippedFxId,
                                size = 68.dp,
                                modifier = Modifier.offset(x = offsetDp - 14.dp)
                            )
                        }

                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            modifier = Modifier
                                .offset(x = offsetDp)
                                .testTag("quest_node_${node.id}")
                                .clickable(
                                    interactionSource = remember { MutableInteractionSource() },
                                    indication = null,
                                    enabled = unlocked
                                ) { selectedNode = node }
                        ) {
                            val discSize = if (node.isBoss) 78.dp else 68.dp
                            val lipDepth = 6.dp
                            val faceColor = when {
                                !unlocked -> palette.subtleSurface
                                node.isBoss -> palette.amber
                                else -> chapterFill
                            }
                            val lipColor = when {
                                !unlocked -> palette.border
                                node.isBoss -> palette.amberLip
                                else -> palette.lipColorFor(faceColor)
                            }
                            val discIconTint = palette.contentColorFor(faceColor)

                            Box(modifier = Modifier.size(discSize, discSize + lipDepth)) {
                                Box(
                                    modifier = Modifier
                                        .align(Alignment.BottomCenter)
                                        .size(discSize)
                                        .clip(CircleShape)
                                        .background(lipColor)
                                )
                                Box(
                                    modifier = Modifier
                                        .align(Alignment.TopCenter)
                                        .size(discSize)
                                        .clip(CircleShape)
                                        .background(faceColor),
                                    contentAlignment = Alignment.Center
                                ) {
                                    when {
                                        !unlocked -> Icon(
                                            Icons.Rounded.Lock,
                                            contentDescription = "Locked stage",
                                            tint = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.5f),
                                            modifier = Modifier.size(24.dp)
                                        )
                                        node.isBoss -> Icon(
                                            Icons.Rounded.EmojiEvents,
                                            contentDescription = "Boss stage",
                                            tint = discIconTint,
                                            modifier = Modifier.size(32.dp)
                                        )
                                        stars > 0 -> Icon(
                                            Icons.Rounded.Check,
                                            contentDescription = "Completed",
                                            tint = discIconTint,
                                            modifier = Modifier.size(30.dp)
                                        )
                                        else -> Icon(
                                            Icons.Rounded.PlayArrow,
                                            contentDescription = "Start stage",
                                            tint = discIconTint,
                                            modifier = Modifier.size(32.dp)
                                        )
                                    }
                                }
                            }

                            Spacer(Modifier.height(6.dp))

                            Row(horizontalArrangement = Arrangement.spacedBy(2.dp)) {
                                for (s in 1..3) {
                                    Icon(
                                        imageVector = if (s <= stars) Icons.Rounded.Star else Icons.Rounded.StarOutline,
                                        contentDescription = null,
                                        tint = if (s <= stars) palette.amber else palette.border,
                                        modifier = Modifier.size(16.dp)
                                    )
                                }
                            }

                            Text(
                                text = node.title,
                                color = if (unlocked) MaterialTheme.colorScheme.onBackground
                                else MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.6f),
                                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                textAlign = TextAlign.Center
                            )
                            Spacer(Modifier.height(2.dp))
                            // Rule-Type Micro Badge
                            val ruleBg = when (node.ruleType) {
                                QuestRuleType.PRECISION -> palette.skySoft
                                QuestRuleType.SQUARES -> palette.indigoSoft
                                QuestRuleType.COMBO -> palette.amberSoft
                                QuestRuleType.BOSS -> palette.coralSoft
                                QuestRuleType.SPEED -> palette.subtleSurface
                            }
                            val ruleFg = when (node.ruleType) {
                                QuestRuleType.PRECISION -> palette.skyDeep
                                QuestRuleType.SQUARES -> palette.indigoDeep
                                QuestRuleType.COMBO -> palette.amberDeep
                                QuestRuleType.BOSS -> palette.coralDeep
                                QuestRuleType.SPEED -> MaterialTheme.colorScheme.onSurfaceVariant
                            }
                            Surface(shape = RoundedCornerShape(8.dp), color = ruleBg) {
                                Text(
                                    text = "${node.ruleType.badge} · ${node.operation.symbol}",
                                    color = ruleFg,
                                    style = MaterialTheme.typography.labelSmall.copy(
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 10.sp
                                    ),
                                    modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp)
                                )
                            }
                        }

                        if (isCurrentFrontier && offsetDp < 0.dp) {
                            MascotAvatar2D(
                                mascotId = equippedMascotId,
                                mood = PipMood.CHEER,
                                hatId = equippedHatId,
                                colorId = equippedColorId,
                                fxId = equippedFxId,
                                size = 68.dp,
                                modifier = Modifier.offset(x = offsetDp + 14.dp)
                            )
                        }
                    }

                    // Chapter Milestone Treasure Chest at the end of every chapter!
                    if (isLastInChapter) {
                        val chest = GameCatalog.chapterChests.firstOrNull { it.chapter == node.chapter }
                        if (chest != null) {
                            Spacer(Modifier.height(14.dp))
                            val chStars = nodes.filter { it.chapter == node.chapter }
                                .sumOf { questProgress[it.id]?.starsEarned ?: 0 }
                            val claimed = claimedChestIds.contains(chest.chestId)
                            val ready = !claimed && chStars >= chest.requiredStars
                            val chestState = when {
                                claimed -> QuestChestState.CLAIMED
                                ready -> QuestChestState.READY
                                else -> QuestChestState.LOCKED
                            }
                            val shakeNonce = lockedChestShakes[chest.chestId] ?: 0
                            val starProgress by animateFloatAsState(
                                targetValue = (chStars.toFloat() / chest.requiredStars.coerceAtLeast(1)).coerceIn(0f, 1f),
                                animationSpec = tween(durationMillis = 480),
                                label = "chest_star_progress_${chest.chestId}"
                            )
                            val handleOpenChest = {
                                onClaimChest(chest)
                                openingChest = Triple(chest, chapterFill, chapterDeep)
                            }

                            CleanCard(
                                borderColor = when {
                                    ready -> palette.amber
                                    claimed -> palette.success.copy(alpha = 0.55f)
                                    else -> palette.border
                                },
                                contentPadding = PaddingValues(14.dp),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("quest_chest_card_${chest.chestId}")
                                    .clickable(
                                        interactionSource = remember { MutableInteractionSource() },
                                        indication = null,
                                        enabled = !claimed
                                    ) {
                                        if (ready) {
                                            handleOpenChest()
                                        } else {
                                            SoundEffectEngine.playTap()
                                            lockedChestShakes[chest.chestId] = shakeNonce + 1
                                        }
                                    }
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        modifier = Modifier.weight(1f)
                                    ) {
                                        Box(
                                            modifier = Modifier
                                                .size(64.dp)
                                                .clip(RoundedCornerShape(16.dp))
                                                .background(
                                                    when {
                                                        ready -> palette.amberSoft
                                                        claimed -> palette.successSoft
                                                        else -> palette.subtleSurface
                                                    }
                                                ),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            AnimatedQuestChest(
                                                state = chestState,
                                                accentColor = chapterFill,
                                                accentDeep = chapterDeep,
                                                shakeNonce = shakeNonce,
                                                size = 58.dp
                                            )
                                        }
                                        Spacer(Modifier.width(12.dp))
                                        Column(modifier = Modifier.weight(1f)) {
                                            Text(
                                                text = chest.chapterName,
                                                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.ExtraBold),
                                                color = MaterialTheme.colorScheme.onSurface
                                            )
                                            Spacer(Modifier.height(2.dp))
                                            Text(
                                                text = "+${chest.rewardCoins} coins · +${chest.rewardXp} XP",
                                                style = MaterialTheme.typography.labelSmall.copy(
                                                    fontWeight = FontWeight.Bold
                                                ),
                                                color = if (ready) palette.amberDeep else MaterialTheme.colorScheme.onSurfaceVariant
                                            )
                                            Spacer(Modifier.height(6.dp))
                                            Row(
                                                verticalAlignment = Alignment.CenterVertically,
                                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                                            ) {
                                                Box(
                                                    modifier = Modifier
                                                        .weight(1f)
                                                        .height(6.dp)
                                                        .clip(RoundedCornerShape(50))
                                                        .background(palette.subtleSurface)
                                                ) {
                                                    Box(
                                                        modifier = Modifier
                                                            .fillMaxHeight()
                                                            .fillMaxWidth(starProgress)
                                                            .clip(RoundedCornerShape(50))
                                                            .background(
                                                                when {
                                                                    claimed -> palette.success
                                                                    ready -> palette.amber
                                                                    else -> chapterFill
                                                                }
                                                            )
                                                    )
                                                }
                                                Text(
                                                    text = if (claimed) "Claimed" else "$chStars/${chest.requiredStars}★",
                                                    style = MaterialTheme.typography.labelSmall.copy(
                                                        fontFamily = JetBrainsMonoFontFamily,
                                                        fontWeight = FontWeight.Bold
                                                    ),
                                                    color = when {
                                                        claimed -> palette.successDeep
                                                        ready -> palette.amberDeep
                                                        else -> MaterialTheme.colorScheme.onSurfaceVariant
                                                    }
                                                )
                                            }
                                        }
                                    }
                                    Spacer(Modifier.width(10.dp))
                                    when {
                                        claimed -> Surface(
                                            shape = RoundedCornerShape(12.dp),
                                            color = palette.successSoft
                                        ) {
                                            Row(
                                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                                                verticalAlignment = Alignment.CenterVertically,
                                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                                            ) {
                                                Icon(
                                                    imageVector = Icons.Rounded.CheckCircle,
                                                    contentDescription = "Opened chest",
                                                    tint = palette.success,
                                                    modifier = Modifier.size(16.dp)
                                                )
                                                Text(
                                                    text = "Opened",
                                                    color = palette.successDeep,
                                                    style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold)
                                                )
                                            }
                                        }
                                        ready -> ChunkyButton(
                                            text = "Open",
                                            containerColor = palette.amber,
                                            lipColor = palette.amberLip,
                                            contentColor = palette.onAmber,
                                            height = 42.dp,
                                            testTag = "open_${chest.chestId}",
                                            onClick = handleOpenChest,
                                            modifier = Modifier.width(84.dp)
                                        )
                                        else -> Surface(
                                            shape = RoundedCornerShape(12.dp),
                                            color = palette.subtleSurface
                                        ) {
                                            Row(
                                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
                                                verticalAlignment = Alignment.CenterVertically,
                                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                                            ) {
                                                Icon(
                                                    Icons.Rounded.Lock,
                                                    contentDescription = "Locked chest",
                                                    tint = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.6f),
                                                    modifier = Modifier.size(16.dp)
                                                )
                                                Text(
                                                    text = "${chest.requiredStars}★",
                                                    style = MaterialTheme.typography.labelSmall.copy(
                                                        fontFamily = JetBrainsMonoFontFamily,
                                                        fontWeight = FontWeight.Bold
                                                    ),
                                                    color = MaterialTheme.colorScheme.onSurfaceVariant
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

        val activeOpening = openingChest
        if (activeOpening != null) {
            QuestChestOpeningOverlay(
                chest = activeOpening.first,
                accentColor = activeOpening.second,
                accentDeep = activeOpening.third,
                onDismiss = { openingChest = null }
            )
        }
    }

    val active = selectedNode
    if (active != null) {
        val prev = questProgress[active.id]
        ModalBottomSheet(
            onDismissRequest = { selectedNode = null },
            sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
            containerColor = MaterialTheme.colorScheme.surface
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 22.dp, vertical = 10.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Surface(
                    shape = RoundedCornerShape(50),
                    color = if (active.isBoss) palette.amberSoft else palette.emeraldSoft
                ) {
                    Text(
                        text = "${active.ruleType.badge} · Stage ${active.stageNumber}",
                        color = if (active.isBoss) palette.amberDeep else palette.emeraldDeep,
                        style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 5.dp)
                    )
                }
                Spacer(Modifier.height(10.dp))
                Text(
                    text = active.title,
                    style = MaterialTheme.typography.headlineLarge,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Text(
                    text = active.subtitle,
                    style = MaterialTheme.typography.bodyLarge,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    textAlign = TextAlign.Center
                )

                Spacer(Modifier.height(16.dp))

                CleanCard(contentPadding = PaddingValues(16.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceEvenly
                    ) {
                        StageSpec("Target", "${active.targetCorrect} solved", palette.emeraldDeep)
                        StageSpec("Accuracy", "≥ ${active.targetAccuracy}%", palette.skyDeep)
                        if (active.targetCombo > 0) {
                            StageSpec("Streak", "${active.targetCombo}× combo", palette.amberDeep)
                        } else {
                            StageSpec("Reward", "+${active.rewardCoins} coins", palette.amberDeep)
                        }
                    }
                    if (prev != null) {
                        Spacer(Modifier.height(10.dp))
                        Text(
                            text = "Best: ${prev.bestScore} pts · ${prev.bestAccuracy}% · ${prev.starsEarned}★",
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.align(Alignment.CenterHorizontally)
                        )
                    }
                }

                Spacer(Modifier.height(18.dp))
                ChunkyButton(
                    text = "Start Stage (${active.durationSeconds}s)",
                    leadingIcon = Icons.Rounded.PlayArrow,
                    containerColor = if (active.isBoss) palette.amber else palette.emerald,
                    lipColor = if (active.isBoss) palette.amberLip else palette.accentLip,
                    onClick = {
                        val nodeToStart = active
                        selectedNode = null
                        onStartQuest(nodeToStart)
                    },
                    testTag = "launch_quest_stage_button",
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(Modifier.height(26.dp))
            }
        }
    }
}

@Composable
private fun StageSpec(label: String, value: String, color: Color) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(label, style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
        Spacer(Modifier.height(3.dp))
        Text(
            value,
            style = MaterialTheme.typography.titleMedium.copy(
                fontFamily = JetBrainsMonoFontFamily,
                fontWeight = FontWeight.Bold
            ),
            color = color
        )
    }
}
