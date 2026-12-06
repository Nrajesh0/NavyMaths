package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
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
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxHeight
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
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.rounded.CardGiftcard
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.Map
import androidx.compose.material.icons.rounded.MyLocation
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.audio.SoundEffectEngine
import com.example.data.local.QuestProgressEntity
import com.example.data.model.ChapterChest
import com.example.data.model.GameCatalog
import com.example.data.model.QuestNode
import com.example.ui.components.AnimatedQuestChest
import com.example.ui.components.ChapterAtlasModalSheet
import com.example.ui.components.ChunkyButton
import com.example.ui.components.CleanCard
import com.example.ui.components.QuestCampaignRankBanner
import com.example.ui.components.QuestChapterHeaderBanner
import com.example.ui.components.QuestChapterMeta
import com.example.ui.components.QuestChestOpeningOverlay
import com.example.ui.components.QuestChestState
import com.example.ui.components.QuestPathConnector
import com.example.ui.components.QuestStageBriefingSheet
import com.example.ui.components.QuestStageNodeRow
import com.example.ui.components.SettingsGearButton
import com.example.ui.components.StickyChapterNavigatorBar
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.ui.theme.LocalNumSparkPalette
import com.example.ui.theme.NunitoFontFamily
import kotlinx.coroutines.launch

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
    val chestsByChapter = remember { GameCatalog.chapterChests.associateBy { it.chapter } }
    val totalStars = remember(questProgress) { questProgress.values.sumOf { it.starsEarned } }
    val maxStars = nodes.size * 3

    var selectedNode by remember { mutableStateOf<QuestNode?>(null) }
    var showAtlasSheet by remember { mutableStateOf(false) }
    var openingChest by remember { mutableStateOf<Triple<ChapterChest, Color, Color>?>(null) }
    val lockedChestShakes = remember { mutableStateMapOf<String, Int>() }
    val listState = rememberLazyListState()
    val chapterRowState = rememberLazyListState()
    val scope = rememberCoroutineScope()

    fun isNodeUnlocked(index: Int): Boolean {
        if (index == 0) return true
        val curStars = questProgress[nodes[index].id]?.starsEarned ?: 0
        val prevStars = questProgress[nodes[index - 1].id]?.starsEarned ?: 0
        return curStars >= 1 || prevStars >= 1
    }

    val frontierIndex = remember(nodes, questProgress) {
        var found = nodes.lastIndex
        for (i in nodes.indices) {
            val unlocked = i == 0 ||
                (questProgress[nodes[i].id]?.starsEarned ?: 0) >= 1 ||
                (questProgress[nodes[i - 1].id]?.starsEarned ?: 0) >= 1
            val cleared = (questProgress[nodes[i].id]?.starsEarned ?: 0) > 0
            if (unlocked && !cleared) {
                found = i
                break
            }
        }
        found
    }
    val frontierNode = nodes[frontierIndex]

    val chapterMetas = remember(nodes, questProgress, claimedChestIds) {
        val grouped = nodes.withIndex().groupBy { it.value.chapter }
        grouped.entries.sortedBy { it.key }.map { (ch, indexedNodes) ->
            val first = indexedNodes.first()
            val earned = indexedNodes.sumOf { questProgress[it.value.id]?.starsEarned ?: 0 }
            val cleared = indexedNodes.count { (questProgress[it.value.id]?.starsEarned ?: 0) > 0 }
            val unlocked = indexedNodes.any { (idx, n) ->
                idx == 0 ||
                    (questProgress[n.id]?.starsEarned ?: 0) >= 1 ||
                    (questProgress[nodes[idx - 1].id]?.starsEarned ?: 0) >= 1
            }
            val chestId = chestsByChapter[ch]?.chestId
            QuestChapterMeta(
                chapter = ch,
                name = first.value.chapterName,
                arcName = first.value.arcName,
                difficultyLabel = indexedNodes.last().value.difficulty.label,
                startIndex = first.index,
                stageCount = indexedNodes.size,
                clearedStages = cleared,
                earnedStars = earned,
                maxStars = indexedNodes.size * 3,
                unlocked = unlocked,
                chestClaimed = chestId != null && claimedChestIds.contains(chestId)
            )
        }
    }

    val readyChests = remember(chapterMetas, chestsByChapter, claimedChestIds) {
        chapterMetas.mapNotNull { meta ->
            val chest = chestsByChapter[meta.chapter] ?: return@mapNotNull null
            if (!claimedChestIds.contains(chest.chestId) && meta.earnedStars >= chest.requiredStars) {
                meta to chest
            } else null
        }
    }

    val stageInChapterIndex = remember(nodes) {
        var curCh = -1
        var count = 0
        IntArray(nodes.size) { i ->
            val ch = nodes[i].chapter
            if (ch != curCh) {
                curCh = ch
                count = 0
            } else {
                count++
            }
            count
        }
    }

    val offsetForStage: (Int) -> androidx.compose.ui.unit.Dp = remember(stageInChapterIndex) {
        { idx ->
            when (stageInChapterIndex[idx] % 4) {
                0 -> (-36).dp
                1 -> 30.dp
                2 -> 40.dp
                else -> (-10).dp
            }
        }
    }

    val chapterThemes = remember(palette) {
        listOf(
            palette.emerald to palette.emeraldDeep,
            palette.sky to palette.skyDeep,
            palette.indigo to palette.indigoDeep,
            palette.amber to palette.amberDeep,
            palette.coral to palette.coralDeep
        )
    }

    // Smart jump avoids slow multi-second animated scrolling across 170 items
    fun jumpToListIndex(targetItemIndex: Int, targetChapter: Int) {
        val current = listState.firstVisibleItemIndex
        val distance = kotlin.math.abs(current - targetItemIndex)
        scope.launch {
            if (distance > 14) {
                listState.scrollToItem(targetItemIndex.coerceAtLeast(0))
            } else {
                listState.animateScrollToItem(targetItemIndex.coerceAtLeast(0))
            }
            chapterRowState.scrollToItem((targetChapter - 1).coerceAtLeast(0))
        }
    }

    // Sync top chapter indicator dynamically with scrolled position
    val visibleChapter by remember {
        derivedStateOf {
            val firstIdx = (listState.firstVisibleItemIndex - 1).coerceIn(0, nodes.lastIndex)
            nodes[firstIdx].chapter
        }
    }
    val showStickyChapterBar by remember {
        derivedStateOf { listState.firstVisibleItemIndex >= 1 }
    }
    val showReturnToFrontier by remember {
        derivedStateOf {
            listState.firstVisibleItemIndex >= 1 && visibleChapter != frontierNode.chapter
        }
    }

    // Scroll straight to the player's active frontier on first visit if they've progressed past Ch 1
    var didInitialAutoScroll by rememberSaveable { mutableStateOf(false) }
    LaunchedEffect(Unit) {
        if (!didInitialAutoScroll && frontierIndex >= 4) {
            didInitialAutoScroll = true
            listState.scrollToItem((1 + frontierIndex - 1).coerceAtLeast(1))
            chapterRowState.scrollToItem((frontierNode.chapter - 2).coerceAtLeast(0))
        } else {
            didInitialAutoScroll = true
        }
    }

    Box(modifier = modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
        LazyColumn(
            state = listState,
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 580.dp),
            contentPadding = PaddingValues(start = 18.dp, end = 18.dp, top = 8.dp, bottom = 104.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            // Integrated Quests Header, Continue Frontier Card, and 20-Chapter Switcher + Atlas Trigger
            item {
                Column(
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                    modifier = Modifier
                        .statusBarsPadding()
                        .padding(top = 4.dp, bottom = 6.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text(
                                text = "Quests",
                                style = MaterialTheme.typography.headlineMedium.copy(
                                    fontFamily = NunitoFontFamily,
                                    fontWeight = FontWeight.ExtraBold
                                ),
                                color = MaterialTheme.colorScheme.onBackground
                            )
                            Text(
                                text = "20 Chapters · ${nodes.size} Stages",
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Surface(
                                shape = RoundedCornerShape(50),
                                color = palette.amberSoft
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 11.dp, vertical = 6.dp),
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
                            Surface(
                                onClick = {
                                    SoundEffectEngine.playTap()
                                    showAtlasSheet = true
                                },
                                shape = CircleShape,
                                color = palette.subtleSurface,
                                modifier = Modifier
                                    .size(48.dp)
                                    .testTag("quest_open_atlas_button")
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Icon(
                                        imageVector = Icons.Rounded.Map,
                                        contentDescription = "Open 20-Chapter Campaign Atlas",
                                        tint = MaterialTheme.colorScheme.onSurface,
                                        modifier = Modifier.size(21.dp)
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

                    // Campaign Rank Progression Strip (Spark Apprentice -> Astral Legend)
                    QuestCampaignRankBanner(
                        totalStars = totalStars,
                        maxStars = maxStars
                    )

                    // Unclaimed Ready Chest Alert Pill (1-tap jump straight to the chest)
                    val firstReady = readyChests.firstOrNull()
                    if (firstReady != null) {
                        val (readyMeta, readyChest) = firstReady
                        Surface(
                            onClick = {
                                SoundEffectEngine.playTap()
                                val targetItemIdx = 1 + readyMeta.startIndex + readyMeta.stageCount - 1
                                jumpToListIndex(targetItemIdx, readyMeta.chapter)
                            },
                            shape = RoundedCornerShape(14.dp),
                            color = palette.amberSoft,
                            border = BorderStroke(1.3.dp, palette.amber),
                            modifier = Modifier
                                .fillMaxWidth()
                                .defaultMinSize(minHeight = 48.dp)
                                .testTag("quest_ready_chest_pill")
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 14.dp, vertical = 10.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                                    modifier = Modifier.weight(1f)
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.CardGiftcard,
                                        contentDescription = "Ready milestone chest",
                                        tint = palette.amberDeep,
                                        modifier = Modifier.size(20.dp)
                                    )
                                    Text(
                                        text = if (readyChests.size > 1) {
                                            "${readyChests.size} Milestone Chests Ready · Jump to Ch ${readyMeta.chapter}"
                                        } else {
                                            "Chest Ready: ${readyChest.chapterName} (+${readyChest.rewardCoins}c)"
                                        },
                                        style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.ExtraBold),
                                        color = palette.amberDeep,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                                Icon(
                                    imageVector = Icons.AutoMirrored.Rounded.ArrowForward,
                                    contentDescription = "Jump to chest",
                                    tint = palette.amberDeep,
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                        }
                    }

                    // Active Frontier / Quick-Continue Card
                    val (fFill, fDeep) = chapterThemes[(frontierNode.chapter - 1) % chapterThemes.size]
                    val allCleared = totalStars > 0 && (questProgress[nodes.last().id]?.starsEarned ?: 0) > 0
                    CleanCard(
                        borderColor = fFill.copy(alpha = 0.48f),
                        contentPadding = PaddingValues(14.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = if (allCleared) "CAMPAIGN CONQUERED" else "ACTIVE FRONTIER · CH ${frontierNode.chapter}",
                                    style = MaterialTheme.typography.labelSmall.copy(
                                        fontWeight = FontWeight.ExtraBold,
                                        letterSpacing = 0.6.sp
                                    ),
                                    color = fDeep
                                )
                                Spacer(Modifier.height(2.dp))
                                Text(
                                    text = "Stage ${frontierNode.stageNumber}: ${frontierNode.title}",
                                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.ExtraBold),
                                    color = MaterialTheme.colorScheme.onSurface,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                if (frontierNode.conceptTag.isNotBlank()) {
                                    Text(
                                        text = "Learn: ${frontierNode.conceptTag}",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                            }
                            Spacer(Modifier.width(10.dp))
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Surface(
                                    onClick = {
                                        SoundEffectEngine.playTap()
                                        jumpToListIndex(1 + frontierIndex, frontierNode.chapter)
                                    },
                                    shape = RoundedCornerShape(12.dp),
                                    color = palette.subtleSurface,
                                    modifier = Modifier
                                        .defaultMinSize(minWidth = 48.dp, minHeight = 48.dp)
                                        .testTag("quest_jump_active")
                                ) {
                                    Box(contentAlignment = Alignment.Center, modifier = Modifier.padding(horizontal = 10.dp)) {
                                        Icon(
                                            imageVector = Icons.Rounded.MyLocation,
                                            contentDescription = "Locate active stage",
                                            tint = fDeep,
                                            modifier = Modifier.size(20.dp)
                                        )
                                    }
                                }
                                Surface(
                                    onClick = {
                                        SoundEffectEngine.playTap()
                                        selectedNode = frontierNode
                                    },
                                    shape = RoundedCornerShape(12.dp),
                                    color = fFill,
                                    modifier = Modifier
                                        .defaultMinSize(minWidth = 48.dp, minHeight = 48.dp)
                                        .testTag("quest_continue_frontier")
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                                    ) {
                                        Icon(
                                            imageVector = Icons.Rounded.PlayArrow,
                                            contentDescription = "Briefing for active stage",
                                            tint = palette.contentColorFor(fFill),
                                            modifier = Modifier.size(18.dp)
                                        )
                                        Text(
                                            text = "Play",
                                            color = palette.contentColorFor(fFill),
                                            style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.ExtraBold)
                                        )
                                    }
                                }
                            }
                        }
                    }

                    // Horizontal 20-Chapter Jump Strip synced with scroll position
                    LazyRow(
                        state = chapterRowState,
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        items(chapterMetas, key = { it.chapter }) { meta ->
                            val (chFill, chDeep) = chapterThemes[(meta.chapter - 1) % chapterThemes.size]
                            val isViewed = meta.chapter == visibleChapter
                            val isCompletedCh = meta.earnedStars >= meta.maxStars
                            Surface(
                                onClick = {
                                    SoundEffectEngine.playTap()
                                    jumpToListIndex(1 + meta.startIndex, meta.chapter)
                                },
                                modifier = Modifier
                                    .defaultMinSize(minHeight = 48.dp)
                                    .testTag("quest_jump_ch_${meta.chapter}"),
                                shape = RoundedCornerShape(14.dp),
                                color = if (isViewed) chFill.copy(alpha = 0.16f) else palette.subtleSurface,
                                border = if (isViewed) BorderStroke(1.3.dp, chFill) else null
                            ) {
                                Row(
                                    modifier = Modifier.padding(vertical = 8.dp, horizontal = 12.dp),
                                    horizontalArrangement = Arrangement.Center,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(8.dp)
                                            .clip(CircleShape)
                                            .background(if (meta.unlocked) chFill else palette.border)
                                    )
                                    Spacer(Modifier.width(6.dp))
                                    Text(
                                        text = "Ch ${meta.chapter}",
                                        style = MaterialTheme.typography.labelMedium.copy(
                                            fontWeight = if (isViewed) FontWeight.ExtraBold else FontWeight.Bold
                                        ),
                                        color = if (isViewed) chDeep else MaterialTheme.colorScheme.onSurface
                                    )
                                    if (isCompletedCh) {
                                        Spacer(Modifier.width(4.dp))
                                        Icon(
                                            imageVector = Icons.Rounded.CheckCircle,
                                            contentDescription = "Chapter completed",
                                            tint = palette.success,
                                            modifier = Modifier.size(14.dp)
                                        )
                                    } else if (meta.earnedStars > 0) {
                                        Spacer(Modifier.width(4.dp))
                                        Text(
                                            text = "${meta.earnedStars}★",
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
                val (chapterFill, chapterDeep) = chapterThemes[(node.chapter - 1) % chapterThemes.size]
                val unlocked = isNodeUnlocked(index)
                val progress = questProgress[node.id]
                val stars = progress?.starsEarned ?: 0
                val isCurrentFrontier = index == frontierIndex && unlocked && stars == 0
                val meta = chapterMetas[node.chapter - 1]
                val offsetDp = offsetForStage(index)

                Column(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    if (isFirstInChapter) {
                        Spacer(Modifier.height(6.dp))
                        QuestChapterHeaderBanner(
                            meta = meta,
                            fillColor = chapterFill,
                            deepColor = chapterDeep
                        )
                        Spacer(Modifier.height(14.dp))
                    } else {
                        val prevOffset = offsetForStage(index - 1)
                        QuestPathConnector(
                            fromOffset = prevOffset,
                            toOffset = offsetDp,
                            activeColor = chapterFill,
                            isLit = unlocked
                        )
                        Spacer(Modifier.height(4.dp))
                    }

                    QuestStageNodeRow(
                        node = node,
                        unlocked = unlocked,
                        stars = stars,
                        isCurrentFrontier = isCurrentFrontier,
                        offsetDp = offsetDp,
                        chapterFill = chapterFill,
                        equippedMascotId = equippedMascotId,
                        equippedHatId = equippedHatId,
                        equippedColorId = equippedColorId,
                        equippedFxId = equippedFxId,
                        onSelect = {
                            SoundEffectEngine.playTap()
                            selectedNode = node
                        }
                    )

                    // Chapter Milestone Treasure Chest at the end of every chapter
                    if (isLastInChapter) {
                        val chest = chestsByChapter[node.chapter]
                        if (chest != null) {
                            Spacer(Modifier.height(14.dp))
                            val chStars = meta.earnedStars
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
                                    .padding(bottom = 10.dp)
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
                                                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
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
                                            height = 48.dp,
                                            testTag = "open_${chest.chestId}",
                                            onClick = handleOpenChest,
                                            modifier = Modifier.width(88.dp)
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

        // Floating Sticky Chapter Dock (prev/next chapter + tap to open 5-Arc Atlas anywhere on map)
        AnimatedVisibility(
            visible = showStickyChapterBar,
            enter = slideInVertically(initialOffsetY = { -it }) + fadeIn(tween(180)),
            exit = slideOutVertically(targetOffsetY = { -it }) + fadeOut(tween(150)),
            modifier = Modifier
                .align(Alignment.TopCenter)
                .widthIn(max = 580.dp)
                .statusBarsPadding()
                .padding(horizontal = 14.dp, vertical = 8.dp)
        ) {
            val stickyMeta = chapterMetas[(visibleChapter - 1).coerceIn(0, chapterMetas.lastIndex)]
            val (sFill, sDeep) = chapterThemes[(stickyMeta.chapter - 1) % chapterThemes.size]
            StickyChapterNavigatorBar(
                meta = stickyMeta,
                totalChapters = chapterMetas.size,
                chapterFill = sFill,
                chapterDeep = sDeep,
                onPrevChapter = {
                    val prev = chapterMetas[(stickyMeta.chapter - 2).coerceAtLeast(0)]
                    jumpToListIndex(1 + prev.startIndex, prev.chapter)
                },
                onNextChapter = {
                    val next = chapterMetas[stickyMeta.chapter.coerceAtMost(chapterMetas.lastIndex)]
                    jumpToListIndex(1 + next.startIndex, next.chapter)
                },
                onOpenAtlas = { showAtlasSheet = true }
            )
        }

        // Floating "Jump to Active Stage" pill (Duolingo-style return pill when browsing other chapters)
        AnimatedVisibility(
            visible = showReturnToFrontier,
            enter = slideInVertically(initialOffsetY = { it }) + fadeIn(tween(180)),
            exit = slideOutVertically(targetOffsetY = { it }) + fadeOut(tween(150)),
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .padding(end = 18.dp, bottom = 18.dp)
        ) {
            val (fFill, _) = chapterThemes[(frontierNode.chapter - 1) % chapterThemes.size]
            Surface(
                onClick = {
                    SoundEffectEngine.playTap()
                    jumpToListIndex(1 + frontierIndex, frontierNode.chapter)
                },
                shape = RoundedCornerShape(50),
                color = fFill,
                shadowElevation = 6.dp,
                modifier = Modifier
                    .defaultMinSize(minHeight = 48.dp)
                    .testTag("quest_floating_return_frontier")
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.MyLocation,
                        contentDescription = "Jump back to active stage",
                        tint = palette.contentColorFor(fFill),
                        modifier = Modifier.size(18.dp)
                    )
                    Text(
                        text = "Ch ${frontierNode.chapter} · Stage ${frontierNode.stageNumber}",
                        color = palette.contentColorFor(fFill),
                        style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.ExtraBold)
                    )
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

    if (showAtlasSheet) {
        ChapterAtlasModalSheet(
            chapterMetas = chapterMetas,
            activeChapter = frontierNode.chapter,
            chapterThemes = chapterThemes,
            onSelectChapter = { meta ->
                showAtlasSheet = false
                jumpToListIndex(1 + meta.startIndex, meta.chapter)
            },
            onDismiss = { showAtlasSheet = false }
        )
    }

    val active = selectedNode
    if (active != null) {
        val (chFill, chDeep) = chapterThemes[(active.chapter - 1) % chapterThemes.size]
        val activeIndex = nodes.indexOfFirst { it.id == active.id }.coerceAtLeast(0)
        QuestStageBriefingSheet(
            node = active,
            previousProgress = questProgress[active.id],
            isUnlocked = isNodeUnlocked(activeIndex),
            chapterFill = chFill,
            chapterDeep = chDeep,
            onDismiss = { selectedNode = null },
            onStart = { nodeToStart ->
                selectedNode = null
                onStartQuest(nodeToStart)
            }
        )
    }
}
