package com.example.ui.screens

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AcUnit
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.CardGiftcard
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.Palette
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.draw.scale
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.repeatOnLifecycle
import com.example.audio.SoundEffectEngine
import com.example.data.local.UserProfileEntity
import com.example.data.model.CompanionVoice
import com.example.data.model.GameCatalog
import com.example.data.model.MascotDefinition
import com.example.data.model.RewardCategory
import com.example.data.model.RewardItem
import com.example.ui.components.AppTabHeader
import com.example.ui.components.AtmosphericScreenCanvas
import com.example.ui.components.ChunkyButton
import com.example.ui.components.CleanCard
import com.example.ui.components.CoinsChip
import com.example.ui.components.MascotAvatar2D
import com.example.ui.components.ObsidianHeroCard
import com.example.ui.components.PipMood
import com.example.ui.components.SectionHeader
import com.example.ui.components.SettingsGearButton
import com.example.ui.theme.BricolageFontFamily
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.ui.theme.LocalNumSparkPalette
import kotlinx.coroutines.delay

@Composable
fun VaultProfileScreen(
    profile: UserProfileEntity,
    unlockedRewardIds: Set<String>,
    todayEpochDay: Long = 0L,
    requestedCategory: RewardCategory? = null,
    onConsumeRequestedCategory: () -> Unit = {},
    canLaunchThemeGuide: Boolean = false,
    onOpenThemeGuide: () -> Unit = {},
    onBuyOrEquipMascot: (MascotDefinition) -> Unit,
    onBuyOrEquipReward: (RewardItem) -> Unit,
    onBuyStreakFreeze: () -> Unit,
    onBuyPrestigeStar: () -> Unit,
    onUpdateDisplayName: (String) -> Unit,
    onOpenSettings: () -> Unit,
    modifier: Modifier = Modifier
) {
    val palette = LocalNumSparkPalette.current
    val haptic = LocalHapticFeedback.current
    var selectedCategory by remember { mutableStateOf(RewardCategory.MASCOT) }

    LaunchedEffect(requestedCategory) {
        if (requestedCategory != null) {
            selectedCategory = requestedCategory
            onConsumeRequestedCategory()
        }
    }
    var equipNonce by remember { mutableIntStateOf(0) }
    var trickNonce by remember { mutableIntStateOf(0) }
    var lastEquippedLabel by remember { mutableStateOf<String?>(null) }
    val equipScale = remember { Animatable(1f) }
    val equipSweep = remember { Animatable(1f) }
    var showNameDialog by remember { mutableStateOf(false) }
    var nameDraft by remember(profile.displayName) { mutableStateOf(profile.displayName) }

    LaunchedEffect(equipNonce) {
        if (equipNonce <= 0) return@LaunchedEffect
        equipSweep.snapTo(0f)
        equipScale.snapTo(0.88f)
        equipScale.animateTo(
            targetValue = 1.06f,
            animationSpec = tween(140, easing = FastOutSlowInEasing)
        )
        equipScale.animateTo(
            targetValue = 1f,
            animationSpec = spring(dampingRatio = 0.56f, stiffness = Spring.StiffnessMedium)
        )
    }

    LaunchedEffect(equipNonce) {
        if (equipNonce <= 0) return@LaunchedEffect
        equipSweep.snapTo(0f)
        equipSweep.animateTo(1f, tween(560, easing = FastOutSlowInEasing))
        delay(1250L)
        lastEquippedLabel = null
    }

    val activeMascot = GameCatalog.getMascotById(profile.equippedMascotId)
    val rawMascotAccent = Color(activeMascot.accentHex)
    val (bondLevel, _) = GameCatalog.calculateMascotBond(profile.mascotBondXp)
    val equippedTitle = GameCatalog.rewards.firstOrNull { it.id == profile.equippedTitleId }?.name ?: "Spark Rookie"
    val visibleMascots = GameCatalog.mascots.filter { mascot ->
        GameCatalog.isMascotVisibleInShop(
            mascot = mascot,
            isOwned = unlockedRewardIds.contains(mascot.id),
            firstSeenEpochDay = profile.frostEventFirstSeenEpochDay,
            todayEpochDay = todayEpochDay
        )
    }
    val trialMascots = visibleMascots.filter { it.isTrial }
    val promoLimitedMascots = visibleMascots.filter {
        it.isLimitedTime && !it.isTrial &&
            it.id != GameCatalog.CINDERELLA_MASCOT_ID &&
            !unlockedRewardIds.contains(it.id)
    }
    val cinderellaShowcaseMascots = visibleMascots.filter {
        !it.isTrial &&
            it.id == GameCatalog.CINDERELLA_MASCOT_ID &&
            !unlockedRewardIds.contains(it.id)
    }
    val gridMascots = visibleMascots.filterNot {
        it.isTrial ||
            (it.isLimitedTime && !unlockedRewardIds.contains(it.id)) ||
            (it.id == GameCatalog.CINDERELLA_MASCOT_ID && !unlockedRewardIds.contains(it.id))
    }
    val filteredRewards = GameCatalog.rewards.filter { reward ->
        reward.category == selectedCategory && GameCatalog.isRewardVisibleInShop(
            item = reward,
            unlockedRewardIds = unlockedRewardIds,
            firstSeenEpochDay = profile.frostEventFirstSeenEpochDay,
            todayEpochDay = todayEpochDay
        )
    }

    var ambientSeed by remember { mutableIntStateOf(profile.totalSolved % 5) }
    var studioSpeech by remember(activeMascot.id, profile.displayName) {
        mutableStateOf(
            CompanionVoice.studioGreeting(
                mascotId = activeMascot.id,
                userName = profile.displayName
            )
        )
    }

    val lifecycleOwner = LocalLifecycleOwner.current
    LaunchedEffect(lifecycleOwner, activeMascot.id, profile.displayName, trickNonce, equipNonce) {
        lifecycleOwner.repeatOnLifecycle(Lifecycle.State.STARTED) {
            while (true) {
                delay(10_500L)
                ambientSeed++
                studioSpeech = CompanionVoice.ambientThought(
                    mascotId = activeMascot.id,
                    userName = profile.displayName,
                    seed = ambientSeed,
                    inStudio = true
                )
            }
        }
    }

    if (showNameDialog) {
        AlertDialog(
            onDismissRequest = { showNameDialog = false },
            title = { Text("Display Name") },
            text = {
                OutlinedTextField(
                    value = nameDraft,
                    onValueChange = { if (it.length <= 20) nameDraft = it },
                    singleLine = true,
                    label = { Text("Your name") }
                )
            },
            confirmButton = {
                TextButton(onClick = {
                    onUpdateDisplayName(nameDraft)
                    showNameDialog = false
                }) { Text("Save") }
            },
            dismissButton = {
                TextButton(onClick = { showNameDialog = false }) { Text("Cancel") }
            }
        )
    }

    AtmosphericScreenCanvas(modifier = modifier, auraColor = rawMascotAccent) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 580.dp),
            contentPadding = PaddingValues(start = 18.dp, end = 18.dp, top = 2.dp, bottom = 128.dp),
            verticalArrangement = Arrangement.spacedBy(18.dp)
        ) {
            // 2026 Header
            item {
                AppTabHeader(
                    title = "Studio",
                    subtitle = "Companion & Collectibles",
                    trailing = {
                        CoinsChip(coins = profile.sparkCoins)
                        SettingsGearButton(
                            onClick = {
                                SoundEffectEngine.playTap()
                                onOpenSettings()
                            }
                        )
                    }
                )
            }

            // CINEMATIC OBSIDIAN MASCOT STAGE SHOWCASE
            item {
                ObsidianHeroCard(
                    glowColor = rawMascotAccent,
                    contentPadding = PaddingValues(20.dp)
                ) {
                    Column(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        // Top metadata row: Editable Name Pill + Bond Badge
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Surface(
                                onClick = { showNameDialog = true },
                                shape = RoundedCornerShape(50),
                                color = palette.heroSurfaceElevated,
                                border = BorderStroke(0.8.dp, Color.White.copy(alpha = 0.12f))
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    Text(
                                        text = profile.displayName,
                                        style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                                        color = palette.heroInk,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    Icon(
                                        Icons.Rounded.Edit,
                                        contentDescription = "Edit name",
                                        tint = palette.heroMutedInk,
                                        modifier = Modifier.size(14.dp)
                                    )
                                }
                            }
                            Surface(
                                shape = RoundedCornerShape(50),
                                color = palette.heroSurfaceElevated,
                                border = BorderStroke(0.9.dp, Color.White.copy(alpha = 0.22f))
                            ) {
                                Text(
                                    text = "BOND LV $bondLevel",
                                    style = MaterialTheme.typography.labelSmall.copy(
                                        fontFamily = JetBrainsMonoFontFamily,
                                        fontWeight = FontWeight.Bold,
                                        letterSpacing = 0.6.sp
                                    ),
                                    color = if (palette.isSpatialGlass) palette.heroAccent else Color(0xFFFDE047),
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                                )
                            }
                        }

                        Spacer(Modifier.height(14.dp))

                        // Radial Spotlight Stage for Mascot
                        Box(
                            modifier = Modifier
                                .size(152.dp)
                                .clip(CircleShape)
                                .drawWithCache {
                                    val spotlightBrush = Brush.radialGradient(
                                        colors = listOf(
                                            rawMascotAccent.copy(alpha = 0.40f),
                                            rawMascotAccent.copy(alpha = 0.10f),
                                            Color.Transparent
                                        )
                                    )
                                    onDrawBehind {
                                        drawCircle(brush = spotlightBrush)
                                    }
                                }
                                .clickable(
                                    interactionSource = remember { MutableInteractionSource() },
                                    indication = null
                                ) {
                                    trickNonce++
                                    if (profile.hapticsEnabled) {
                                        haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                    }
                                    SoundEffectEngine.playMascotJoy(trickNonce, activeMascot.id)
                                    studioSpeech = CompanionVoice.playfulReply(
                                        mascotId = activeMascot.id,
                                        userName = profile.displayName,
                                        nonce = trickNonce
                                    )
                                }
                                .testTag("studio_mascot_tap"),
                            contentAlignment = Alignment.Center
                        ) {
                            val sweep = equipSweep.value
                            if (sweep < 0.99f) {
                                Canvas(modifier = Modifier.fillMaxSize()) {
                                    val cx = size.width * 0.5f
                                    val cy = size.height * 0.54f
                                    val fade = (1f - sweep).coerceIn(0f, 1f)
                                    val r = size.minDimension * (0.24f + sweep * 0.25f)
                                    drawCircle(
                                        color = rawMascotAccent.copy(alpha = 0.72f * fade),
                                        radius = r,
                                        center = Offset(cx, cy),
                                        style = Stroke(width = (3.dp.toPx() * fade).coerceAtLeast(1f))
                                    )
                                }
                            }

                            Box(modifier = Modifier.scale(equipScale.value)) {
                                MascotAvatar2D(
                                    mascotId = profile.equippedMascotId,
                                    mood = PipMood.IDLE,
                                    hatId = profile.equippedHatId,
                                    colorId = profile.equippedColorId,
                                    fxId = profile.equippedFxId,
                                    size = 132.dp,
                                    reactionNonce = 0,
                                    trickNonce = trickNonce
                                )
                            }
                        }

                        AnimatedContent(
                            targetState = lastEquippedLabel,
                            transitionSpec = {
                                (fadeIn(tween(180)) + scaleIn(initialScale = 0.92f)) togetherWith
                                    (fadeOut(tween(180)) + scaleOut(targetScale = 0.92f))
                            },
                            label = "studio_equipped_badge"
                        ) { badge ->
                            if (badge != null) {
                                Surface(
                                    shape = RoundedCornerShape(50),
                                    color = palette.heroAccent,
                                    modifier = Modifier.padding(top = 8.dp)
                                ) {
                                    Text(
                                        text = "Equipped · $badge",
                                        color = palette.onHeroAccent,
                                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 4.dp)
                                    )
                                }
                            } else {
                                Spacer(Modifier.height(8.dp))
                            }
                        }

                        Text(
                            text = "${activeMascot.name} · $equippedTitle",
                            style = MaterialTheme.typography.titleLarge.copy(fontFamily = BricolageFontFamily),
                            color = palette.heroInk,
                            textAlign = TextAlign.Center
                        )

                        Spacer(Modifier.height(4.dp))

                        val metaSummary = buildString {
                            append(activeMascot.perkLabel)
                            append(" · ")
                            append("${profile.streakFreezes} Shields")
                            if (profile.prestigeStars > 0) {
                                append(" · ★${profile.prestigeStars}")
                            }
                        }
                        Text(
                            text = metaSummary,
                            style = MaterialTheme.typography.labelMedium.copy(fontFamily = JetBrainsMonoFontFamily),
                            color = palette.heroAccent,
                            textAlign = TextAlign.Center
                        )

                        Spacer(Modifier.height(10.dp))

                        AnimatedContent(
                            targetState = studioSpeech,
                            transitionSpec = { fadeIn(tween(180)) togetherWith fadeOut(tween(140)) },
                            label = "studio_speech_anim"
                        ) { line ->
                            Text(
                                text = "“$line”",
                                style = MaterialTheme.typography.bodyMedium,
                                color = palette.heroMutedInk,
                                textAlign = TextAlign.Center,
                                maxLines = 2,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                }
            }

            // Sleek Capsule Category Strip
            item {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    SectionHeader(title = "Gallery")
                    LazyRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        items(RewardCategory.entries) { cat ->
                            val selected = selectedCategory == cat
                            val catSelectedFill = if (palette.isSpatialGlass && palette.dockActiveBg != Color.Unspecified) {
                                palette.dockActiveBg
                            } else {
                                palette.heroSurface
                            }
                            val catSelectedInk = if (palette.isSpatialGlass && palette.dockActiveInk != Color.Unspecified) {
                                palette.dockActiveInk
                            } else {
                                palette.heroInk
                            }
                            val catUnselectedFill = if (palette.isSpatialGlass) {
                                palette.glassCardSurface
                            } else {
                                MaterialTheme.colorScheme.surface
                            }
                            val catBorder = when {
                                selected -> null
                                palette.isSpatialGlass -> BorderStroke(
                                    0.95.dp,
                                    Brush.linearGradient(listOf(palette.glassRimTop, palette.glassRimBottom))
                                )
                                palette.isDark -> BorderStroke(0.8.dp, palette.border.copy(alpha = 0.45f))
                                else -> BorderStroke(0.8.dp, palette.border.copy(alpha = 0.35f))
                            }
                            Surface(
                                onClick = {
                                    SoundEffectEngine.playTap()
                                    selectedCategory = cat
                                },
                                shape = RoundedCornerShape(50),
                                color = if (selected) catSelectedFill else catUnselectedFill,
                                border = catBorder,
                                shadowElevation = if (selected || palette.isDark || palette.isSpatialGlass) 0.dp else 1.dp,
                                modifier = Modifier.testTag("vault_cat_${cat.name.lowercase()}")
                            ) {
                                Text(
                                    text = cat.label,
                                    color = if (selected) catSelectedInk else MaterialTheme.colorScheme.onSurface,
                                    style = MaterialTheme.typography.labelMedium.copy(
                                        fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium
                                    ),
                                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 10.dp)
                                )
                            }
                        }
                    }
                }
            }

            // FEATURED FREE TRIAL + LIMITED-TIME SHOWCASE + 2-COLUMN VISUAL COLLECTIBLE GRID: MASCOTS
            if (selectedCategory == RewardCategory.MASCOT) {
                if (GameCatalog.isAureliaEventActive) {
                    items(trialMascots, key = { "trial_${it.id}" }) { mascot ->
                        val unlocked = unlockedRewardIds.contains(mascot.id)
                        val equipped = profile.equippedMascotId == mascot.id
                        val daysLeft = GameCatalog.limitedEventDaysRemaining(
                            firstSeenEpochDay = profile.frostEventFirstSeenEpochDay,
                            todayEpochDay = todayEpochDay,
                            durationDays = mascot.limitedDurationDays
                        )
                        TrialSunLanternShowcaseCard(
                            mascot = mascot,
                            unlocked = unlocked,
                            equipped = equipped,
                            daysLeft = daysLeft,
                            hapticsEnabled = profile.hapticsEnabled,
                            onTryOrEquip = {
                                lastEquippedLabel = mascot.name
                                equipNonce++
                                onBuyOrEquipMascot(mascot)
                            }
                        )
                    }
                }

                items(promoLimitedMascots, key = { "limited_${it.id}" }) { mascot ->
                    val unlocked = unlockedRewardIds.contains(mascot.id)
                    val equipped = profile.equippedMascotId == mascot.id
                    val daysLeft = GameCatalog.limitedEventDaysRemaining(
                        firstSeenEpochDay = profile.frostEventFirstSeenEpochDay,
                        todayEpochDay = todayEpochDay,
                        durationDays = mascot.limitedDurationDays
                    )
                    LimitedFrostShowcaseCard(
                        mascot = mascot,
                        unlocked = unlocked,
                        equipped = equipped,
                        daysLeft = daysLeft,
                        sparkCoins = profile.sparkCoins,
                        hapticsEnabled = profile.hapticsEnabled,
                        onBuyOrEquip = {
                            val canProceed = unlocked || profile.sparkCoins >= mascot.costCoins || mascot.costCoins == 0
                            if (canProceed) {
                                lastEquippedLabel = mascot.name
                                equipNonce++
                            }
                            onBuyOrEquipMascot(mascot)
                        }
                    )
                }

                if (GameCatalog.isCinderellaEventActive) {
                    items(cinderellaShowcaseMascots, key = { "showcase_${it.id}" }) { mascot ->
                        val unlocked = unlockedRewardIds.contains(mascot.id)
                        val equipped = profile.equippedMascotId == mascot.id
                        CinderellaShowcaseCard(
                            mascot = mascot,
                            unlocked = unlocked,
                            equipped = equipped,
                            sparkCoins = profile.sparkCoins,
                            hapticsEnabled = profile.hapticsEnabled,
                            onBuyOrEquip = {
                                val canProceed = unlocked || profile.sparkCoins >= mascot.costCoins || mascot.costCoins == 0
                                if (canProceed) {
                                    lastEquippedLabel = mascot.name
                                    equipNonce++
                                }
                                onBuyOrEquipMascot(mascot)
                            }
                        )
                    }
                }

                items(gridMascots.chunked(2)) { pair ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        pair.forEach { mascot ->
                            val unlocked = unlockedRewardIds.contains(mascot.id)
                            val equipped = profile.equippedMascotId == mascot.id
                            val rawAccent = Color(mascot.accentHex)

                            CleanCard(
                                borderColor = if (equipped) palette.emerald else Color.Unspecified,
                                contentPadding = PaddingValues(15.dp),
                                modifier = Modifier.weight(1f)
                            ) {
                                Column(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    verticalArrangement = Arrangement.spacedBy(10.dp)
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .height(92.dp)
                                            .clip(RoundedCornerShape(20.dp))
                                            .background(rawAccent.copy(alpha = if (palette.isDark) 0.18f else 0.11f)),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        MascotAvatar2D(
                                            mascotId = mascot.id,
                                            mood = PipMood.IDLE,
                                            hatId = "hat_none",
                                            colorId = "color_default",
                                            fxId = "fx_none",
                                            size = 76.dp,
                                            animated = equipped
                                        )
                                    }

                                    Column(
                                        horizontalAlignment = Alignment.CenterHorizontally,
                                        verticalArrangement = Arrangement.spacedBy(2.dp)
                                    ) {
                                        Text(
                                            text = mascot.name,
                                            style = MaterialTheme.typography.titleMedium.copy(
                                                fontFamily = BricolageFontFamily
                                            ),
                                            color = MaterialTheme.colorScheme.onSurface,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                        Text(
                                            text = mascot.perkLabel,
                                            style = MaterialTheme.typography.labelSmall,
                                            color = palette.emeraldDeep,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    }

                                    when {
                                        equipped -> ActiveTag(modifier = Modifier.fillMaxWidth())
                                        unlocked -> ChunkyButton(
                                            text = "Select",
                                            height = 38.dp,
                                            onClick = {
                                                lastEquippedLabel = mascot.name
                                                equipNonce++
                                                onBuyOrEquipMascot(mascot)
                                            },
                                            testTag = "equip_${mascot.id}",
                                            modifier = Modifier.fillMaxWidth()
                                        )
                                        else -> {
                                            val canAfford = profile.sparkCoins >= mascot.costCoins
                                            val btnLabel = if (mascot.costCoins == 0) "Try" else "${mascot.costCoins}c"
                                            val btnBg = if (mascot.costCoins == 0) palette.emerald else if (canAfford) palette.amber else palette.subtleSurface
                                            ChunkyButton(
                                                text = btnLabel,
                                                containerColor = btnBg,
                                                contentColor = if (canAfford || mascot.costCoins == 0) palette.contentColorFor(btnBg) else MaterialTheme.colorScheme.onSurfaceVariant,
                                                height = 38.dp,
                                                onClick = {
                                                    if (canAfford || mascot.costCoins == 0) {
                                                        lastEquippedLabel = mascot.name
                                                        equipNonce++
                                                    }
                                                    onBuyOrEquipMascot(mascot)
                                                },
                                                testTag = "buy_${mascot.id}",
                                                modifier = Modifier.fillMaxWidth()
                                            )
                                        }
                                    }
                                }
                            }
                        }
                        if (pair.size == 1) {
                            Spacer(Modifier.weight(1f))
                        }
                    }
                }
            } else if (selectedCategory == RewardCategory.BOOST) {
                item(key = "boost_streak_freeze") {
                    val atMax = profile.streakFreezes >= GameCatalog.STREAK_FREEZE_MAX
                    val canAfford = profile.sparkCoins >= GameCatalog.STREAK_FREEZE_COST && !atMax
                    CleanCard(contentPadding = PaddingValues(18.dp)) {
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
                                        .size(48.dp)
                                        .clip(RoundedCornerShape(16.dp))
                                        .background(palette.skySoft),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        Icons.Rounded.AcUnit,
                                        contentDescription = null,
                                        tint = palette.skyDeep,
                                        modifier = Modifier.size(24.dp)
                                    )
                                }
                                Spacer(Modifier.width(14.dp))
                                Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                    Text(
                                        text = "Streak Freeze (${profile.streakFreezes}/${GameCatalog.STREAK_FREEZE_MAX})",
                                        style = MaterialTheme.typography.titleMedium,
                                        color = MaterialTheme.colorScheme.onSurface
                                    )
                                    Text(
                                        text = "Protects your streak if you miss a day",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                            Spacer(Modifier.width(12.dp))
                            ChunkyButton(
                                text = if (atMax) "Max" else "${GameCatalog.STREAK_FREEZE_COST}c",
                                containerColor = if (canAfford) palette.emerald else palette.subtleSurface,
                                contentColor = if (canAfford) palette.onAccent else MaterialTheme.colorScheme.onSurfaceVariant,
                                height = 40.dp,
                                onClick = onBuyStreakFreeze,
                                testTag = "buy_streak_freeze",
                                modifier = Modifier.width(86.dp)
                            )
                        }
                    }
                }

                item(key = "boost_prestige_star") {
                    val canAfford = profile.sparkCoins >= GameCatalog.PRESTIGE_STAR_COST
                    CleanCard(contentPadding = PaddingValues(18.dp)) {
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
                                        .size(48.dp)
                                        .clip(RoundedCornerShape(16.dp))
                                        .background(palette.amberSoft),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        Icons.Rounded.Star,
                                        contentDescription = null,
                                        tint = if (palette.isDark) palette.amber else palette.amberDeep,
                                        modifier = Modifier.size(24.dp)
                                    )
                                }
                                Spacer(Modifier.width(14.dp))
                                Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                    Text(
                                        text = if (profile.prestigeStars > 0) "Mastery Star (★${profile.prestigeStars})" else "Mastery Star",
                                        style = MaterialTheme.typography.titleMedium,
                                        color = MaterialTheme.colorScheme.onSurface
                                    )
                                    Text(
                                        text = "Prestige badge + 60 Bond XP",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                            Spacer(Modifier.width(12.dp))
                            ChunkyButton(
                                text = "${GameCatalog.PRESTIGE_STAR_COST}c",
                                containerColor = if (canAfford) palette.amber else palette.subtleSurface,
                                contentColor = if (canAfford) palette.onAmber else MaterialTheme.colorScheme.onSurfaceVariant,
                                height = 40.dp,
                                onClick = onBuyPrestigeStar,
                                testTag = "buy_prestige_star",
                                modifier = Modifier.width(86.dp)
                            )
                        }
                    }
                }
            } else {
                if (selectedCategory == RewardCategory.THEME && canLaunchThemeGuide) {
                    item(key = "theme_guide_row") {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 2.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "Free gift UI themes unlocked with Freya",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.weight(1f)
                            )
                            Spacer(Modifier.width(8.dp))
                            Surface(
                                onClick = {
                                    SoundEffectEngine.playTap()
                                    onOpenThemeGuide()
                                },
                                shape = RoundedCornerShape(50),
                                color = palette.emeraldSoft,
                                border = BorderStroke(0.9.dp, palette.emerald.copy(alpha = 0.45f)),
                                modifier = Modifier.testTag("vault_open_theme_guide")
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(5.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.Palette,
                                        contentDescription = null,
                                        tint = palette.emeraldDeep,
                                        modifier = Modifier.size(14.dp)
                                    )
                                    Text(
                                        text = "Theme Guide",
                                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                        color = palette.emeraldDeep
                                    )
                                }
                            }
                        }
                    }
                }

                // 2-COLUMN VISUAL COLLECTIBLE GRID: HATS, EFFECTS, THEMES, COATS, TITLES
                items(filteredRewards.chunked(2)) { pair ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        pair.forEach { item ->
                            val unlocked = unlockedRewardIds.contains(item.id)
                            val equipped = profile.equippedHatId == item.id ||
                                profile.equippedColorId == item.id ||
                                profile.equippedFxId == item.id ||
                                profile.equippedThemeId == item.id ||
                                profile.equippedTitleId == item.id
                            val swatch = Color(item.accentHex)
                            val exclusiveMascot = item.exclusiveMascotId?.let { GameCatalog.getMascotById(it) }
                            val lockedByMascot = exclusiveMascot != null &&
                                !unlockedRewardIds.contains(exclusiveMascot.id) &&
                                !unlockedRewardIds.contains(item.id)

                            CleanCard(
                                borderColor = if (equipped) palette.emerald else Color.Unspecified,
                                contentPadding = PaddingValues(15.dp),
                                modifier = Modifier.weight(1f)
                            ) {
                                Column(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    verticalArrangement = Arrangement.spacedBy(10.dp)
                                ) {
                                    val isFrostExclusive = item.exclusiveMascotId == GameCatalog.FROST_QUEEN_MASCOT_ID
                                    val isCinderellaExclusive = item.exclusiveMascotId == GameCatalog.CINDERELLA_MASCOT_ID
                                    val isAureliaExclusive = item.exclusiveMascotId == GameCatalog.AURELIA_MASCOT_ID
                                    val isThemeCategory = item.category == RewardCategory.THEME
                                    val isFullAppTheme = isThemeCategory && item.id != GameCatalog.DEFAULT_THEME_ID
                                    val previewShape = RoundedCornerShape(18.dp)
                                    val previewModifier = when {
                                        item.id == GameCatalog.FROST_THEME_GLACIER_ID -> Modifier
                                            .fillMaxWidth()
                                            .height(80.dp)
                                            .clip(previewShape)
                                            .background(
                                                Brush.linearGradient(
                                                    listOf(Color(0xFF0B2748), Color(0xFF0284C7), Color(0xFFBAE6FD))
                                                )
                                            )
                                            .border(
                                                width = 1.1.dp,
                                                brush = Brush.linearGradient(
                                                    listOf(Color.White, Color(0xFF38BDF8).copy(alpha = 0.72f))
                                                ),
                                                shape = previewShape
                                            )
                                        item.id == GameCatalog.CINDERELLA_THEME_GLASS_SLIPPER_ID -> Modifier
                                            .fillMaxWidth()
                                            .height(80.dp)
                                            .clip(previewShape)
                                            .background(
                                                Brush.linearGradient(
                                                    listOf(Color(0xFFFFFFFF), Color(0xFFDBEAFE))
                                                )
                                            )
                                            .border(
                                                width = 1.dp,
                                                brush = Brush.linearGradient(
                                                    listOf(Color.White, Color(0xFF93C5FD).copy(alpha = 0.65f))
                                                ),
                                                shape = previewShape
                                            )
                                        isFrostExclusive -> Modifier
                                            .fillMaxWidth()
                                            .height(80.dp)
                                            .clip(previewShape)
                                            .background(Color(0xFF0A203A))
                                        isCinderellaExclusive -> Modifier
                                            .fillMaxWidth()
                                            .height(80.dp)
                                            .clip(previewShape)
                                            .background(Color(0xFF0A1636))
                                            .border(
                                                width = 1.dp,
                                                color = Color(0xFFFDE68A).copy(alpha = 0.36f),
                                                shape = previewShape
                                            )
                                        isAureliaExclusive -> Modifier
                                            .fillMaxWidth()
                                            .height(80.dp)
                                            .clip(previewShape)
                                            .background(Color(0xFF1F1135))
                                        else -> Modifier
                                            .fillMaxWidth()
                                            .height(80.dp)
                                            .clip(previewShape)
                                            .background(palette.subtleSurface)
                                            .border(
                                                width = 1.dp,
                                                color = palette.border.copy(alpha = 0.48f),
                                                shape = previewShape
                                            )
                                    }
                                    Box(
                                        modifier = previewModifier,
                                        contentAlignment = Alignment.Center
                                    ) {
                                        if (item.category == RewardCategory.HAT ||
                                            item.category == RewardCategory.FX ||
                                            item.category == RewardCategory.COLOR ||
                                            isThemeCategory
                                        ) {
                                            MascotAvatar2D(
                                                mascotId = exclusiveMascot?.id ?: profile.equippedMascotId,
                                                mood = PipMood.IDLE,
                                                hatId = if (item.category == RewardCategory.HAT) item.id else "hat_none",
                                                colorId = if (item.category == RewardCategory.COLOR) item.id else "color_default",
                                                fxId = when {
                                                    item.category == RewardCategory.FX -> item.id
                                                    isFullAppTheme -> item.id
                                                    else -> "fx_none"
                                                },
                                                size = 64.dp,
                                                animated = equipped || (isFullAppTheme && (isFrostExclusive || isCinderellaExclusive || isAureliaExclusive))
                                            )
                                        } else {
                                            Box(
                                                modifier = Modifier
                                                    .size(34.dp)
                                                    .clip(CircleShape)
                                                    .background(swatch)
                                            )
                                        }
                                        if (item.isGift) {
                                            Surface(
                                                shape = RoundedCornerShape(50),
                                                color = Color(0xFF5EEAD4),
                                                modifier = Modifier
                                                    .align(Alignment.TopEnd)
                                                    .padding(6.dp)
                                            ) {
                                                Text(
                                                    text = "FREE GIFT",
                                                    style = MaterialTheme.typography.labelSmall.copy(
                                                        fontFamily = JetBrainsMonoFontFamily,
                                                        fontWeight = FontWeight.ExtraBold,
                                                        fontSize = 9.sp
                                                    ),
                                                    color = Color(0xFF042320),
                                                    modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                                )
                                            }
                                        } else if (isFullAppTheme) {
                                            Surface(
                                                shape = RoundedCornerShape(50),
                                                color = when {
                                                    isFrostExclusive -> Color(0xFF67E8F9)
                                                    isCinderellaExclusive -> Color(0xFFFDE68A)
                                                    else -> Color(0xFFFBBF24)
                                                },
                                                modifier = Modifier
                                                    .align(Alignment.TopEnd)
                                                    .padding(6.dp)
                                            ) {
                                                Text(
                                                    text = "APP UI",
                                                    style = MaterialTheme.typography.labelSmall.copy(
                                                        fontFamily = JetBrainsMonoFontFamily,
                                                        fontWeight = FontWeight.ExtraBold,
                                                        fontSize = 9.sp
                                                    ),
                                                    color = when {
                                                        isFrostExclusive -> Color(0xFF041629)
                                                        isCinderellaExclusive -> Color(0xFF221703)
                                                        else -> Color(0xFF251202)
                                                    },
                                                    modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                                )
                                            }
                                        }
                                    }

                                    Column(
                                        horizontalAlignment = Alignment.CenterHorizontally,
                                        verticalArrangement = Arrangement.spacedBy(2.dp)
                                    ) {
                                        Text(
                                            text = item.name,
                                            style = MaterialTheme.typography.titleSmall.copy(
                                                fontFamily = BricolageFontFamily,
                                                fontWeight = FontWeight.Bold
                                            ),
                                            color = MaterialTheme.colorScheme.onSurface,
                                            textAlign = TextAlign.Center,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                        Text(
                                            text = if (lockedByMascot) {
                                                "Needs ${exclusiveMascot.name}"
                                            } else item.description,
                                            style = MaterialTheme.typography.labelSmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                                            textAlign = TextAlign.Center,
                                            maxLines = 2,
                                            minLines = 2,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    }

                                    when {
                                        lockedByMascot -> {
                                            Surface(
                                                shape = RoundedCornerShape(50),
                                                color = palette.subtleSurface,
                                                modifier = Modifier.fillMaxWidth()
                                            ) {
                                                Row(
                                                    modifier = Modifier.padding(vertical = 8.dp),
                                                    horizontalArrangement = Arrangement.Center,
                                                    verticalAlignment = Alignment.CenterVertically
                                                ) {
                                                    Icon(
                                                        Icons.Rounded.Lock,
                                                        contentDescription = "Mascot locked",
                                                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                                        modifier = Modifier.size(15.dp)
                                                    )
                                                    Spacer(Modifier.width(4.dp))
                                                    Text(
                                                        text = if (item.isGift) "Gift w/ ${exclusiveMascot.name}" else "Locked",
                                                        style = MaterialTheme.typography.labelSmall,
                                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                                    )
                                                }
                                            }
                                        }
                                        equipped -> ActiveTag(modifier = Modifier.fillMaxWidth())
                                        unlocked -> ChunkyButton(
                                            text = if (isThemeCategory) "Apply" else "Equip",
                                            height = 38.dp,
                                            onClick = {
                                                lastEquippedLabel = item.name
                                                equipNonce++
                                                studioSpeech = CompanionVoice.outfitReaction(
                                                    mascotId = activeMascot.id,
                                                    itemName = item.name,
                                                    nonce = equipNonce
                                                )
                                                onBuyOrEquipReward(item)
                                            },
                                            testTag = "equip_${item.id}",
                                            modifier = Modifier.fillMaxWidth()
                                        )
                                        else -> {
                                            val canAfford = profile.sparkCoins >= item.costCoins
                                            val btnLabel = when {
                                                item.isGift && item.costCoins == 0 -> "Claim Free"
                                                item.costCoins == 0 -> "Try"
                                                else -> "${item.costCoins}c"
                                            }
                                            val itemBg = if (item.costCoins == 0) palette.emerald else if (canAfford) palette.amber else palette.subtleSurface
                                            ChunkyButton(
                                                text = btnLabel,
                                                containerColor = itemBg,
                                                contentColor = if (canAfford || item.costCoins == 0) palette.contentColorFor(itemBg) else MaterialTheme.colorScheme.onSurfaceVariant,
                                                height = 38.dp,
                                                onClick = {
                                                    if (canAfford || item.costCoins == 0) {
                                                        lastEquippedLabel = item.name
                                                        equipNonce++
                                                        studioSpeech = CompanionVoice.outfitReaction(
                                                            mascotId = activeMascot.id,
                                                            itemName = item.name,
                                                            nonce = equipNonce
                                                        )
                                                    }
                                                    onBuyOrEquipReward(item)
                                                },
                                                testTag = "buy_${item.id}",
                                                modifier = Modifier.fillMaxWidth()
                                            )
                                        }
                                    }
                                }
                            }
                        }
                        if (pair.size == 1) {
                            Spacer(Modifier.weight(1f))
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun ActiveTag(modifier: Modifier = Modifier) {
    val palette = LocalNumSparkPalette.current
    Surface(
        shape = RoundedCornerShape(50),
        color = palette.emeraldSoft,
        modifier = modifier.height(38.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxSize(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center
        ) {
            Icon(
                Icons.Rounded.CheckCircle,
                contentDescription = null,
                tint = palette.emeraldDeep,
                modifier = Modifier.size(15.dp)
            )
            Spacer(Modifier.width(5.dp))
            Text(
                text = "Active",
                color = palette.emeraldDeep,
                style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold)
            )
        }
    }
}

@Composable
private fun LimitedFrostShowcaseCard(
    mascot: MascotDefinition,
    unlocked: Boolean,
    equipped: Boolean,
    daysLeft: Int,
    sparkCoins: Int,
    hapticsEnabled: Boolean,
    onBuyOrEquip: () -> Unit
) {
    val haptic = LocalHapticFeedback.current
    var previewTrickNonce by remember { mutableIntStateOf(0) }
    val canAfford = sparkCoins >= mascot.costCoins

    val borderColor = when {
        equipped -> Color(0xFF67E8F9)
        unlocked -> Color(0xFF38BDF8).copy(alpha = 0.72f)
        else -> Color(0xFF7DD3FC).copy(alpha = 0.58f)
    }

    Surface(
        shape = RoundedCornerShape(28.dp),
        color = Color(0xFF07162A),
        border = BorderStroke(if (equipped) 1.6.dp else 1.1.dp, borderColor),
        shadowElevation = 6.dp,
        modifier = Modifier
            .fillMaxWidth()
            .testTag("limited_showcase_${mascot.id}")
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .drawWithCache {
                    val bgGradient = Brush.linearGradient(
                        colors = listOf(
                            Color(0xFF071529),
                            Color(0xFF0D2745),
                            Color(0xFF14385A)
                        ),
                        start = Offset.Zero,
                        end = Offset(size.width, size.height)
                    )
                    val auroraGlow = Brush.radialGradient(
                        colors = listOf(
                            Color(0xFF38BDF8).copy(alpha = 0.28f),
                            Color(0xFF2DD4BF).copy(alpha = 0.12f),
                            Color.Transparent
                        ),
                        center = Offset(size.width * 0.24f, size.height * 0.54f),
                        radius = size.width * 0.56f
                    )
                    val topRightShimmer = Brush.radialGradient(
                        colors = listOf(
                            Color(0xFFA5F3FC).copy(alpha = 0.18f),
                            Color.Transparent
                        ),
                        center = Offset(size.width * 0.92f, size.height * 0.14f),
                        radius = size.width * 0.42f
                    )
                    onDrawBehind {
                        drawRect(brush = bgGradient)
                        drawRect(brush = auroraGlow)
                        drawRect(brush = topRightShimmer)
                    }
                }
                .padding(18.dp)
        ) {
            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                // Top Event Countdown + Perk Badges
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Surface(
                        shape = RoundedCornerShape(50),
                        color = Color(0xFF0E3456),
                        border = BorderStroke(0.8.dp, Color(0xFF67E8F9).copy(alpha = 0.55f))
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(5.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.AcUnit,
                                contentDescription = null,
                                tint = Color(0xFF67E8F9),
                                modifier = Modifier.size(13.dp)
                            )
                            Text(
                                text = if (unlocked) "LIMITED · OWNED FOREVER" else "LIMITED · ${daysLeft}D LEFT",
                                style = MaterialTheme.typography.labelSmall.copy(
                                    fontFamily = JetBrainsMonoFontFamily,
                                    fontWeight = FontWeight.Bold,
                                    letterSpacing = 0.5.sp
                                ),
                                color = Color(0xFFE0F2FE),
                                maxLines = 1
                            )
                        }
                    }

                    Surface(
                        shape = RoundedCornerShape(50),
                        color = Color(0xFF0F3C4C),
                        border = BorderStroke(0.8.dp, Color(0xFF2DD4BF).copy(alpha = 0.45f))
                    ) {
                        Text(
                            text = mascot.perkLabel,
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontFamily = JetBrainsMonoFontFamily,
                                fontWeight = FontWeight.Bold
                            ),
                            color = Color(0xFF5EEAD4),
                            modifier = Modifier.padding(horizontal = 9.dp, vertical = 5.dp),
                            maxLines = 1
                        )
                    }
                }

                // Live Interactive Frost Stage + Details
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(15.dp)
                ) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(5.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(116.dp)
                                .clip(CircleShape)
                                .background(Color(0xFF081B33))
                                .drawWithCache {
                                    val halo = Brush.radialGradient(
                                        colors = listOf(
                                            Color(0xFF67E8F9).copy(alpha = 0.34f),
                                            Color(0xFF38BDF8).copy(alpha = 0.10f),
                                            Color.Transparent
                                        )
                                    )
                                    onDrawBehind {
                                        drawCircle(brush = halo)
                                    }
                                }
                                .clickable(
                                    interactionSource = remember { MutableInteractionSource() },
                                    indication = null
                                ) {
                                    previewTrickNonce++
                                    if (hapticsEnabled) {
                                        haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                    }
                                    SoundEffectEngine.playMascotJoy(previewTrickNonce, mascot.id)
                                }
                                .testTag("limited_preview_tap_${mascot.id}"),
                            contentAlignment = Alignment.Center
                        ) {
                            MascotAvatar2D(
                                mascotId = mascot.id,
                                mood = PipMood.IDLE,
                                hatId = "hat_frost_tiara",
                                colorId = "color_default",
                                fxId = "fx_frost_blizzard",
                                size = 108.dp,
                                animated = true,
                                trickNonce = previewTrickNonce
                            )
                        }
                        Text(
                            text = "Tap to cast",
                            style = MaterialTheme.typography.labelSmall,
                            color = Color(0xFF7DD3FC).copy(alpha = 0.85f)
                        )
                    }

                    Column(
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Text(
                            text = mascot.name,
                            style = MaterialTheme.typography.headlineSmall.copy(
                                fontFamily = BricolageFontFamily,
                                fontWeight = FontWeight.Bold
                            ),
                            color = Color.White,
                            maxLines = 1
                        )
                        Text(
                            text = mascot.speciesLabel,
                            style = MaterialTheme.typography.labelMedium.copy(
                                fontWeight = FontWeight.SemiBold,
                                letterSpacing = 0.4.sp
                            ),
                            color = Color(0xFF67E8F9),
                            maxLines = 1
                        )
                        Text(
                            text = if (unlocked) {
                                "Yours forever · 2 Free Full-App UI Themes gifted in Studio → Themes + ice crowns & frost gowns."
                            } else {
                                "30-day event · Keep forever + 2 Free Full-App UI Themes gifted on unlock!"
                            },
                            style = MaterialTheme.typography.bodySmall,
                            color = Color(0xFFBAE6FD).copy(alpha = 0.88f),
                            maxLines = 3,
                            overflow = TextOverflow.Ellipsis
                        )

                        Spacer(Modifier.height(2.dp))

                        when {
                            equipped -> {
                                Surface(
                                    shape = RoundedCornerShape(50),
                                    color = Color(0xFF0E475B),
                                    border = BorderStroke(1.dp, Color(0xFF67E8F9).copy(alpha = 0.7f)),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(40.dp)
                                ) {
                                    Row(
                                        modifier = Modifier.fillMaxSize(),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.Center
                                    ) {
                                        Icon(
                                            Icons.Rounded.CheckCircle,
                                            contentDescription = null,
                                            tint = Color(0xFF67E8F9),
                                            modifier = Modifier.size(16.dp)
                                        )
                                        Spacer(Modifier.width(6.dp))
                                        Text(
                                            text = "Active Companion",
                                            color = Color.White,
                                            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold)
                                        )
                                    }
                                }
                            }
                            unlocked -> {
                                ChunkyButton(
                                    text = "Select ${mascot.name}",
                                    containerColor = Color(0xFF38BDF8),
                                    contentColor = Color(0xFF041426),
                                    height = 40.dp,
                                    onClick = onBuyOrEquip,
                                    testTag = "equip_${mascot.id}",
                                    modifier = Modifier.fillMaxWidth()
                                )
                            }
                            else -> {
                                ChunkyButton(
                                    text = "Unlock · 6,000c",
                                    containerColor = if (canAfford) Color(0xFF67E8F9) else Color(0xFF173654),
                                    contentColor = if (canAfford) Color(0xFF041629) else Color(0xFFBAE6FD),
                                    height = 40.dp,
                                    onClick = onBuyOrEquip,
                                    testTag = "buy_${mascot.id}",
                                    modifier = Modifier.fillMaxWidth()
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
private fun TrialSunLanternShowcaseCard(
    mascot: MascotDefinition,
    unlocked: Boolean,
    equipped: Boolean,
    daysLeft: Int,
    hapticsEnabled: Boolean,
    onTryOrEquip: () -> Unit
) {
    val haptic = LocalHapticFeedback.current
    var previewTrickNonce by remember { mutableIntStateOf(0) }

    Surface(
        shape = RoundedCornerShape(26.dp),
        color = Color(0xFF1F1135),
        border = BorderStroke(
            width = 1.4.dp,
            brush = Brush.linearGradient(
                listOf(Color(0xFFFDE68A), Color(0xFFC084FC), Color(0xFFF59E0B))
            )
        ),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("trial_showcase_${mascot.id}")
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(
                    Brush.linearGradient(
                        colors = listOf(Color(0xFF1A0E2E), Color(0xFF2D164D), Color(0xFF3A1D42))
                    )
                )
                .padding(18.dp)
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Surface(
                        shape = RoundedCornerShape(50),
                        color = Color(0xFFF59E0B).copy(alpha = 0.24f),
                        border = BorderStroke(1.dp, Color(0xFFFDE68A).copy(alpha = 0.65f))
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(5.dp),
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                        ) {
                            Icon(
                                Icons.Rounded.AutoAwesome,
                                contentDescription = null,
                                tint = Color(0xFFFDE047),
                                modifier = Modifier.size(13.dp)
                            )
                            Text(
                                text = if (mascot.isLimitedTime && daysLeft > 0) {
                                    "LIMITED TRIAL · ${daysLeft}D LEFT"
                                } else {
                                    mascot.trialTagline.ifBlank { "FREE TRIAL" }
                                },
                                style = MaterialTheme.typography.labelSmall.copy(
                                    fontFamily = JetBrainsMonoFontFamily,
                                    fontWeight = FontWeight.ExtraBold,
                                    letterSpacing = 0.5.sp
                                ),
                                color = Color(0xFFFFFBEB)
                            )
                        }
                    }

                    Surface(
                        shape = RoundedCornerShape(50),
                        color = Color(0xFFA855F7).copy(alpha = 0.24f)
                    ) {
                        Text(
                            text = mascot.perkLabel,
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontFamily = JetBrainsMonoFontFamily,
                                fontWeight = FontWeight.Bold
                            ),
                            color = Color(0xFFE9D5FF),
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                        )
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(116.dp)
                                .clip(RoundedCornerShape(22.dp))
                                .background(
                                    Brush.radialGradient(
                                        colors = listOf(
                                            Color(0xFFF59E0B).copy(alpha = 0.28f),
                                            Color(0xFF6D28D9).copy(alpha = 0.24f),
                                            Color(0xFF140A24)
                                        )
                                    )
                                )
                                .clickable(
                                    interactionSource = remember { MutableInteractionSource() },
                                    indication = null
                                ) {
                                    previewTrickNonce++
                                    if (hapticsEnabled) {
                                        haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                    }
                                    SoundEffectEngine.playMascotJoy(previewTrickNonce, mascot.id)
                                }
                                .testTag("trial_preview_tap_${mascot.id}"),
                            contentAlignment = Alignment.Center
                        ) {
                            MascotAvatar2D(
                                mascotId = mascot.id,
                                mood = PipMood.IDLE,
                                hatId = "hat_none",
                                colorId = "color_default",
                                fxId = "fx_sky_lanterns",
                                size = 108.dp,
                                animated = true,
                                trickNonce = previewTrickNonce
                            )
                        }
                        Text(
                            text = "Tap to dance",
                            style = MaterialTheme.typography.labelSmall,
                            color = Color(0xFFFDE68A).copy(alpha = 0.88f)
                        )
                    }

                    Column(
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Text(
                            text = mascot.name,
                            style = MaterialTheme.typography.headlineSmall.copy(
                                fontFamily = BricolageFontFamily,
                                fontWeight = FontWeight.Bold
                            ),
                            color = Color.White,
                            maxLines = 1
                        )
                        Text(
                            text = mascot.speciesLabel,
                            style = MaterialTheme.typography.labelMedium.copy(
                                fontWeight = FontWeight.SemiBold,
                                letterSpacing = 0.4.sp
                            ),
                            color = Color(0xFFFCD34D),
                            maxLines = 1
                        )
                        val artDescription = when (mascot.id) {
                            "mascot_solenne" ->
                                "Art Nouveau cathedral rose window, amethyst-and-gold filigree gown, 270° flower-woven braid train & twin levitating sky lanterns!"
                            else ->
                                "Classic 3D storybook princess with a front-swept flower-woven golden braid, laced royal lavender corset gown & two hands cupping a glowing sky lantern!"
                        }
                        Text(
                            text = artDescription,
                            style = MaterialTheme.typography.bodySmall,
                            color = Color(0xFFF3E8FF).copy(alpha = 0.90f),
                            maxLines = 3,
                            overflow = TextOverflow.Ellipsis
                        )

                        Spacer(Modifier.height(2.dp))

                        when {
                            equipped -> {
                                Surface(
                                    shape = RoundedCornerShape(50),
                                    color = Color(0xFF4C1D95),
                                    border = BorderStroke(1.dp, Color(0xFFFCD34D).copy(alpha = 0.78f)),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(40.dp)
                                ) {
                                    Row(
                                        modifier = Modifier.fillMaxSize(),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.Center
                                    ) {
                                        Icon(
                                            Icons.Rounded.CheckCircle,
                                            contentDescription = null,
                                            tint = Color(0xFFFDE047),
                                            modifier = Modifier.size(16.dp)
                                        )
                                        Spacer(Modifier.width(6.dp))
                                        Text(
                                            text = "Active Trial Buddy",
                                            color = Color.White,
                                            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold)
                                        )
                                    }
                                }
                            }
                            unlocked -> {
                                ChunkyButton(
                                    text = "Select ${mascot.name}",
                                    containerColor = Color(0xFFFBBF24),
                                    contentColor = Color(0xFF2E1065),
                                    height = 40.dp,
                                    onClick = onTryOrEquip,
                                    testTag = "equip_${mascot.id}",
                                    modifier = Modifier.fillMaxWidth()
                                )
                            }
                            else -> {
                                ChunkyButton(
                                    text = "Try Free · 0c",
                                    containerColor = Color(0xFFFBBF24),
                                    contentColor = Color(0xFF2E1065),
                                    height = 40.dp,
                                    onClick = onTryOrEquip,
                                    testTag = "buy_${mascot.id}",
                                    modifier = Modifier.fillMaxWidth()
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
private fun CinderellaShowcaseCard(
    mascot: MascotDefinition,
    unlocked: Boolean,
    equipped: Boolean,
    sparkCoins: Int,
    hapticsEnabled: Boolean,
    onBuyOrEquip: () -> Unit
) {
    val haptic = LocalHapticFeedback.current
    var previewTrickNonce by remember { mutableIntStateOf(0) }
    val canAfford = sparkCoins >= mascot.costCoins

    val borderColor = when {
        equipped -> Color(0xFFFDE68A)
        unlocked -> Color(0xFF60A5FA).copy(alpha = 0.78f)
        else -> Color(0xFFFBBF24).copy(alpha = 0.56f)
    }

    Surface(
        shape = RoundedCornerShape(28.dp),
        color = Color(0xFF061026),
        border = BorderStroke(if (equipped) 1.6.dp else 1.1.dp, borderColor),
        shadowElevation = 6.dp,
        modifier = Modifier
            .fillMaxWidth()
            .testTag("cinderella_showcase_${mascot.id}")
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .drawWithCache {
                    val bgGradient = Brush.linearGradient(
                        colors = listOf(
                            Color(0xFF060F26),
                            Color(0xFF0D214F),
                            Color(0xFF17316B)
                        ),
                        start = Offset.Zero,
                        end = Offset(size.width, size.height)
                    )
                    val ballroomGlow = Brush.radialGradient(
                        colors = listOf(
                            Color(0xFF60A5FA).copy(alpha = 0.28f),
                            Color(0xFFFBBF24).copy(alpha = 0.14f),
                            Color.Transparent
                        ),
                        center = Offset(size.width * 0.24f, size.height * 0.54f),
                        radius = size.width * 0.58f
                    )
                    val chandelierShimmer = Brush.radialGradient(
                        colors = listOf(
                            Color(0xFFFDE68A).copy(alpha = 0.18f),
                            Color.Transparent
                        ),
                        center = Offset(size.width * 0.90f, size.height * 0.14f),
                        radius = size.width * 0.44f
                    )
                    onDrawBehind {
                        drawRect(brush = bgGradient)
                        drawRect(brush = ballroomGlow)
                        drawRect(brush = chandelierShimmer)
                    }
                }
                .padding(18.dp)
        ) {
            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Surface(
                        shape = RoundedCornerShape(50),
                        color = Color(0xFF132652),
                        border = BorderStroke(0.8.dp, Color(0xFFFDE68A).copy(alpha = 0.62f))
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(5.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.AutoAwesome,
                                contentDescription = null,
                                tint = Color(0xFFFDE68A),
                                modifier = Modifier.size(13.dp)
                            )
                            Text(
                                text = "ROYAL BALLROOM",
                                style = MaterialTheme.typography.labelSmall.copy(
                                    fontFamily = JetBrainsMonoFontFamily,
                                    fontWeight = FontWeight.Bold,
                                    letterSpacing = 0.5.sp
                                ),
                                color = Color(0xFFFFFBEB),
                                maxLines = 1
                            )
                        }
                    }

                    Surface(
                        shape = RoundedCornerShape(50),
                        color = Color(0xFF15315E),
                        border = BorderStroke(0.8.dp, Color(0xFF60A5FA).copy(alpha = 0.55f))
                    ) {
                        Text(
                            text = mascot.perkLabel,
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontFamily = JetBrainsMonoFontFamily,
                                fontWeight = FontWeight.Bold
                            ),
                            color = Color(0xFFBAE6FD),
                            modifier = Modifier.padding(horizontal = 9.dp, vertical = 5.dp),
                            maxLines = 1
                        )
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(15.dp)
                ) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(5.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(116.dp)
                                .clip(CircleShape)
                                .background(Color(0xFF0A1636))
                                .drawWithCache {
                                    val halo = Brush.radialGradient(
                                        colors = listOf(
                                            Color(0xFFFDE68A).copy(alpha = 0.28f),
                                            Color(0xFF60A5FA).copy(alpha = 0.16f),
                                            Color.Transparent
                                        )
                                    )
                                    onDrawBehind {
                                        drawCircle(brush = halo)
                                    }
                                }
                                .clickable(
                                    interactionSource = remember { MutableInteractionSource() },
                                    indication = null
                                ) {
                                    previewTrickNonce++
                                    if (hapticsEnabled) {
                                        haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                    }
                                    SoundEffectEngine.playMascotJoy(previewTrickNonce, mascot.id)
                                }
                                .testTag("cinderella_preview_tap_${mascot.id}"),
                            contentAlignment = Alignment.Center
                        ) {
                            MascotAvatar2D(
                                mascotId = mascot.id,
                                mood = PipMood.IDLE,
                                hatId = "hat_glass_tiara",
                                colorId = "color_default",
                                fxId = "fx_fairy_godmother",
                                size = 108.dp,
                                animated = true,
                                trickNonce = previewTrickNonce
                            )
                        }
                        Text(
                            text = "Tap to waltz",
                            style = MaterialTheme.typography.labelSmall,
                            color = Color(0xFFFDE68A).copy(alpha = 0.88f)
                        )
                    }

                    Column(
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Text(
                            text = mascot.name,
                            style = MaterialTheme.typography.headlineSmall.copy(
                                fontFamily = BricolageFontFamily,
                                fontWeight = FontWeight.Bold
                            ),
                            color = Color.White,
                            maxLines = 1
                        )
                        Text(
                            text = mascot.speciesLabel,
                            style = MaterialTheme.typography.labelMedium.copy(
                                fontWeight = FontWeight.SemiBold,
                                letterSpacing = 0.4.sp
                            ),
                            color = Color(0xFFFDE68A),
                            maxLines = 1
                        )
                        Text(
                            text = "Crystal glass slippers, spinning fairy star wand, 8 waltz animations & exclusive Midnight Ball + Crystal Slipper UI themes!",
                            style = MaterialTheme.typography.bodySmall,
                            color = Color(0xFFDBEAFE).copy(alpha = 0.90f),
                            maxLines = 3,
                            overflow = TextOverflow.Ellipsis
                        )

                        Spacer(Modifier.height(2.dp))

                        when {
                            equipped -> {
                                Surface(
                                    shape = RoundedCornerShape(50),
                                    color = Color(0xFF173566),
                                    border = BorderStroke(1.dp, Color(0xFFFDE68A).copy(alpha = 0.78f)),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(40.dp)
                                ) {
                                    Row(
                                        modifier = Modifier.fillMaxSize(),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.Center
                                    ) {
                                        Icon(
                                            Icons.Rounded.CheckCircle,
                                            contentDescription = null,
                                            tint = Color(0xFFFDE68A),
                                            modifier = Modifier.size(16.dp)
                                        )
                                        Spacer(Modifier.width(6.dp))
                                        Text(
                                            text = "Active Companion",
                                            color = Color.White,
                                            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold)
                                        )
                                    }
                                }
                            }
                            unlocked -> {
                                ChunkyButton(
                                    text = "Select ${mascot.name}",
                                    containerColor = Color(0xFF60A5FA),
                                    contentColor = Color(0xFF041226),
                                    height = 40.dp,
                                    onClick = onBuyOrEquip,
                                    testTag = "equip_${mascot.id}",
                                    modifier = Modifier.fillMaxWidth()
                                )
                            }
                            else -> {
                                ChunkyButton(
                                    text = "Unlock · 5,500c",
                                    containerColor = if (canAfford) Color(0xFFFDE68A) else Color(0xFF172C57),
                                    contentColor = if (canAfford) Color(0xFF221703) else Color(0xFFBAE6FD),
                                    height = 40.dp,
                                    onClick = onBuyOrEquip,
                                    testTag = "buy_${mascot.id}",
                                    modifier = Modifier.fillMaxWidth()
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

