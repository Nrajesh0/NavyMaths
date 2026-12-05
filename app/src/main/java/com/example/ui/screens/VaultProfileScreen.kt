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
import androidx.compose.material.icons.rounded.AcUnit
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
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
import com.example.audio.SoundEffectEngine
import com.example.data.local.UserProfileEntity
import com.example.data.model.CompanionVoice
import com.example.data.model.GameCatalog
import com.example.data.model.MascotDefinition
import com.example.data.model.RewardCategory
import com.example.data.model.RewardItem
import com.example.ui.components.ChunkyButton
import com.example.ui.components.CleanCard
import com.example.ui.components.CoinsChip
import com.example.ui.components.MascotAvatar2D
import com.example.ui.components.PipMood
import com.example.ui.components.SettingsGearButton
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.ui.theme.LocalNumSparkPalette
import com.example.ui.theme.NunitoFontFamily
import kotlinx.coroutines.delay

private fun readableAccentOnSurface(raw: Color, isDark: Boolean): Color {
    return if (!isDark) raw else Color(
        red = (raw.red * 0.58f + 0.42f).coerceIn(0f, 1f),
        green = (raw.green * 0.58f + 0.42f).coerceIn(0f, 1f),
        blue = (raw.blue * 0.58f + 0.42f).coerceIn(0f, 1f),
        alpha = 1f
    )
}

@Composable
fun VaultProfileScreen(
    profile: UserProfileEntity,
    unlockedRewardIds: Set<String>,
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
            targetValue = 1.07f,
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
    val (bondLevel, _) = GameCatalog.calculateMascotBond(profile.mascotBondXp)
    val equippedTitle = GameCatalog.rewards.firstOrNull { it.id == profile.equippedTitleId }?.name ?: "Spark Rookie"
    val filteredRewards = GameCatalog.rewards.filter { it.category == selectedCategory }

    var ambientSeed by remember { mutableIntStateOf(profile.totalSolved % 5) }
    var studioSpeech by remember(activeMascot.id, profile.displayName) {
        mutableStateOf(
            CompanionVoice.studioGreeting(
                mascotId = activeMascot.id,
                userName = profile.displayName
            )
        )
    }

    // Autonomous companion chatter in Studio so your buddy feels alive
    LaunchedEffect(activeMascot.id, profile.displayName, trickNonce, equipNonce) {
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

    Box(modifier = modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 580.dp),
            contentPadding = PaddingValues(start = 18.dp, end = 18.dp, top = 8.dp, bottom = 104.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // Integrated Studio Header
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
                        text = "Studio",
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

            // Live Interactive 2D Mascot Studio Pedestal
            item {
                val rawMascotAccent = Color(activeMascot.accentHex)
                val mascotTextAccent = readableAccentOnSurface(rawMascotAccent, palette.isDark)
                CleanCard(contentPadding = PaddingValues(18.dp)) {
                    Column(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        // Living Companion Speech Bubble
                        Surface(
                            shape = RoundedCornerShape(16.dp),
                            color = palette.subtleSurface.copy(alpha = 0.92f),
                            border = BorderStroke(
                                1.dp,
                                rawMascotAccent.copy(alpha = if (palette.isDark) 0.30f else 0.20f)
                            )
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 13.dp, vertical = 7.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(7.dp)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(7.dp)
                                        .clip(CircleShape)
                                        .background(mascotTextAccent)
                                )
                                AnimatedContent(
                                    targetState = studioSpeech,
                                    transitionSpec = { fadeIn() togetherWith fadeOut() },
                                    label = "studio_speech_anim"
                                ) { line ->
                                    Text(
                                        text = line,
                                        style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Medium),
                                        color = MaterialTheme.colorScheme.onSurface,
                                        textAlign = TextAlign.Center,
                                        maxLines = 2,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                            }
                        }

                        Spacer(Modifier.height(6.dp))

                        Box(
                            modifier = Modifier
                                .size(152.dp)
                                .clip(RoundedCornerShape(28.dp))
                                .clickable(
                                    interactionSource = remember { MutableInteractionSource() },
                                    indication = null
                                ) {
                                    trickNonce++
                                    if (profile.hapticsEnabled) {
                                        haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                    }
                                    SoundEffectEngine.playMascotJoy(trickNonce)
                                    studioSpeech = CompanionVoice.playfulReply(
                                        mascotId = activeMascot.id,
                                        userName = profile.displayName,
                                        nonce = trickNonce
                                    )
                                }
                                .testTag("studio_mascot_tap"),
                            contentAlignment = Alignment.Center
                        ) {
                            // Unified Studio Equip Shimmer Sweep + Expanding Glass Halo
                            val sweep = equipSweep.value
                            if (sweep < 0.99f) {
                                Canvas(modifier = Modifier.fillMaxSize()) {
                                    val cx = size.width * 0.5f
                                    val cy = size.height * 0.54f
                                    val fade = (1f - sweep).coerceIn(0f, 1f)
                                    val r = size.minDimension * (0.24f + sweep * 0.25f)
                                    drawCircle(
                                        brush = Brush.radialGradient(
                                            colors = listOf(
                                                rawMascotAccent.copy(alpha = 0.26f * fade),
                                                Color.Transparent
                                            ),
                                            center = Offset(cx, cy),
                                            radius = r * 1.15f
                                        ),
                                        radius = r * 1.15f,
                                        center = Offset(cx, cy)
                                    )
                                    drawCircle(
                                        color = rawMascotAccent.copy(alpha = 0.72f * fade),
                                        radius = r,
                                        center = Offset(cx, cy),
                                        style = Stroke(width = (3.5.dp.toPx() * fade).coerceAtLeast(1f))
                                    )
                                    // Smooth vertical prismatic light scan across the pedestal
                                    val scanY = size.height * (0.95f - sweep * 0.90f)
                                    drawLine(
                                        brush = Brush.horizontalGradient(
                                            colors = listOf(
                                                Color.Transparent,
                                                Color.White.copy(alpha = 0.65f * fade),
                                                rawMascotAccent.copy(alpha = 0.7f * fade),
                                                Color.Transparent
                                            )
                                        ),
                                        start = Offset(size.width * 0.16f, scanY),
                                        end = Offset(size.width * 0.84f, scanY),
                                        strokeWidth = 3.dp.toPx()
                                    )
                                }
                            }

                            Box(modifier = Modifier.scale(equipScale.value)) {
                                MascotAvatar2D(
                                    mascotId = profile.equippedMascotId,
                                    mood = if (trickNonce > 0) PipMood.CHEER else PipMood.IDLE,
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
                                    color = rawMascotAccent.copy(alpha = if (palette.isDark) 0.24f else 0.14f),
                                    modifier = Modifier.padding(top = 4.dp, bottom = 2.dp)
                                ) {
                                    Text(
                                        text = "Equipped · $badge",
                                        color = mascotTextAccent,
                                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.ExtraBold),
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 3.dp)
                                    )
                                }
                            } else {
                                Spacer(Modifier.height(6.dp))
                            }
                        }
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(
                                text = profile.displayName,
                                style = MaterialTheme.typography.headlineMedium.copy(
                                    fontFamily = NunitoFontFamily,
                                    fontWeight = FontWeight.ExtraBold
                                ),
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            IconButton(
                                onClick = { showNameDialog = true },
                                modifier = Modifier.size(36.dp)
                            ) {
                                Icon(
                                    Icons.Rounded.Edit,
                                    contentDescription = "Edit name",
                                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                    modifier = Modifier.size(16.dp)
                                )
                            }
                        }
                        Text(
                            text = "${activeMascot.name} the ${activeMascot.speciesLabel}  ·  $equippedTitle",
                            style = MaterialTheme.typography.labelLarge,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Spacer(Modifier.height(10.dp))
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Surface(
                                shape = RoundedCornerShape(10.dp),
                                color = rawMascotAccent.copy(alpha = if (palette.isDark) 0.22f else 0.14f)
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    Icon(
                                        Icons.Rounded.AutoAwesome,
                                        contentDescription = null,
                                        tint = mascotTextAccent,
                                        modifier = Modifier.size(13.dp)
                                    )
                                    Text(
                                        text = activeMascot.perkLabel,
                                        color = mascotTextAccent,
                                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.ExtraBold)
                                    )
                                }
                            }
                            Surface(
                                shape = RoundedCornerShape(10.dp),
                                color = palette.coralSoft
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    Icon(
                                        Icons.Rounded.Favorite,
                                        contentDescription = null,
                                        tint = palette.coral,
                                        modifier = Modifier.size(12.dp)
                                    )
                                    Text(
                                        text = "Bond Lv $bondLevel",
                                        color = palette.coralDeep,
                                        style = MaterialTheme.typography.labelSmall.copy(
                                            fontFamily = JetBrainsMonoFontFamily,
                                            fontWeight = FontWeight.ExtraBold
                                        )
                                    )
                                }
                            }
                        }
                        Spacer(Modifier.height(6.dp))
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "❄ ${profile.streakFreezes} Shields",
                                style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                                color = palette.skyDeep
                            )
                            if (profile.prestigeStars > 0) {
                                Text(
                                    text = "·",
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                Text(
                                    text = "★${profile.prestigeStars}",
                                    style = MaterialTheme.typography.labelLarge.copy(
                                        fontFamily = JetBrainsMonoFontFamily,
                                        fontWeight = FontWeight.ExtraBold
                                    ),
                                    color = palette.amberDeep
                                )
                            }
                        }
                    }
                }
            }

            // ART STYLE TRIAL LAB: Instant 1-tap switcher to compare Nyx (Evil), Shen (Dragon) & Aether (Mythical)
            item(key = "art_style_trial_lab") {
                val trialMascots = remember { GameCatalog.mascots.filter { it.isTrial } }
                CleanCard(contentPadding = PaddingValues(14.dp)) {
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Icon(
                                    Icons.Rounded.AutoAwesome,
                                    contentDescription = null,
                                    tint = palette.amber,
                                    modifier = Modifier.size(16.dp)
                                )
                                Text(
                                    text = "Art Style Trial Lab",
                                    style = MaterialTheme.typography.titleMedium.copy(
                                        fontFamily = NunitoFontFamily,
                                        fontWeight = FontWeight.ExtraBold
                                    ),
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                            }
                            Surface(
                                shape = RoundedCornerShape(8.dp),
                                color = palette.amberSoft
                            ) {
                                Text(
                                    text = "FREE TO TEST",
                                    color = palette.amberDeep,
                                    style = MaterialTheme.typography.labelSmall.copy(
                                        fontFamily = JetBrainsMonoFontFamily,
                                        fontWeight = FontWeight.ExtraBold,
                                        fontSize = 10.sp
                                    ),
                                    modifier = Modifier.padding(horizontal = 7.dp, vertical = 3.dp)
                                )
                            }
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            trialMascots.forEach { mascot ->
                                val isEquipped = profile.equippedMascotId == mascot.id
                                val isUnlocked = unlockedRewardIds.contains(mascot.id)
                                val rawAccent = Color(mascot.accentHex)
                                val textAccent = readableAccentOnSurface(rawAccent, palette.isDark)
                                Surface(
                                    onClick = {
                                        lastEquippedLabel = mascot.name
                                        equipNonce++
                                        onBuyOrEquipMascot(mascot)
                                    },
                                    shape = RoundedCornerShape(16.dp),
                                    color = if (isEquipped) {
                                        rawAccent.copy(alpha = if (palette.isDark) 0.22f else 0.14f)
                                    } else {
                                        palette.subtleSurface
                                    },
                                    border = BorderStroke(
                                        width = if (isEquipped) 1.5.dp else 1.dp,
                                        color = if (isEquipped) rawAccent else palette.border
                                    ),
                                    modifier = Modifier
                                        .weight(1f)
                                        .testTag("trial_lab_${mascot.id}")
                                ) {
                                    Column(
                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 10.dp),
                                        horizontalAlignment = Alignment.CenterHorizontally,
                                        verticalArrangement = Arrangement.spacedBy(4.dp)
                                    ) {
                                        Surface(
                                            shape = RoundedCornerShape(6.dp),
                                            color = rawAccent.copy(alpha = if (palette.isDark) 0.26f else 0.16f)
                                        ) {
                                            Text(
                                                text = mascot.styleTag,
                                                color = textAccent,
                                                style = MaterialTheme.typography.labelSmall.copy(
                                                    fontWeight = FontWeight.ExtraBold,
                                                    fontSize = 9.sp
                                                ),
                                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                            )
                                        }
                                        MascotAvatar2D(
                                            mascotId = mascot.id,
                                            mood = if (isEquipped) PipMood.CHEER else PipMood.IDLE,
                                            hatId = "hat_none",
                                            colorId = "color_default",
                                            fxId = "fx_none",
                                            size = 54.dp
                                        )
                                        Text(
                                            text = mascot.name,
                                            style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.ExtraBold),
                                            color = MaterialTheme.colorScheme.onSurface
                                        )
                                        Text(
                                            text = when {
                                                isEquipped -> "Active"
                                                isUnlocked -> "Tap to Use"
                                                else -> "Tap Reveal"
                                            },
                                            style = MaterialTheme.typography.labelSmall.copy(
                                                fontWeight = FontWeight.Bold,
                                                fontSize = 10.sp
                                            ),
                                            color = if (isEquipped) palette.emerald else textAccent
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // Studio Category Filter Pills
            item {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        text = "Collection",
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
                        items(RewardCategory.entries) { cat ->
                            val selected = selectedCategory == cat
                            Surface(
                                onClick = {
                                    SoundEffectEngine.playTap()
                                    selectedCategory = cat
                                },
                                shape = RoundedCornerShape(14.dp),
                                color = if (selected) palette.emerald else palette.subtleSurface,
                                modifier = Modifier.testTag("vault_cat_${cat.name.lowercase()}")
                            ) {
                                Text(
                                    text = cat.label,
                                    color = if (selected) Color.White else MaterialTheme.colorScheme.onSurface,
                                    style = MaterialTheme.typography.labelLarge.copy(
                                        fontWeight = if (selected) FontWeight.ExtraBold else FontWeight.SemiBold
                                    ),
                                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 9.dp)
                                )
                            }
                        }
                    }
                }
            }

            // MASCOTS TAB: 6 Distinct Animated 2D Buddies!
            if (selectedCategory == RewardCategory.MASCOT) {
                items(GameCatalog.mascots, key = { it.id }) { mascot ->
                    val unlocked = unlockedRewardIds.contains(mascot.id)
                    val equipped = profile.equippedMascotId == mascot.id
                    val rawAccent = Color(mascot.accentHex)
                    val textAccent = readableAccentOnSurface(rawAccent, palette.isDark)

                    CleanCard(
                        borderColor = if (equipped) rawAccent.copy(alpha = 0.72f) else palette.border,
                        contentPadding = PaddingValues(14.dp)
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
                                Surface(
                                    shape = RoundedCornerShape(18.dp),
                                    color = rawAccent.copy(alpha = if (palette.isDark) 0.18f else 0.12f),
                                    modifier = Modifier.size(66.dp)
                                ) {
                                    Box(contentAlignment = Alignment.Center) {
                                        MascotAvatar2D(
                                            mascotId = mascot.id,
                                            mood = if (equipped) PipMood.CHEER else PipMood.IDLE,
                                            hatId = "hat_none",
                                            colorId = "color_default",
                                            fxId = "fx_none",
                                            size = 56.dp
                                        )
                                    }
                                }
                                Spacer(Modifier.width(12.dp))
                                Column {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                                    ) {
                                        Text(
                                            text = mascot.name,
                                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.ExtraBold),
                                            color = MaterialTheme.colorScheme.onSurface
                                        )
                                        Surface(
                                            shape = RoundedCornerShape(8.dp),
                                            color = rawAccent.copy(alpha = if (palette.isDark) 0.22f else 0.14f)
                                        ) {
                                            Text(
                                                text = mascot.speciesLabel,
                                                color = textAccent,
                                                style = MaterialTheme.typography.labelSmall.copy(
                                                    fontWeight = FontWeight.Bold,
                                                    fontSize = 10.sp
                                                ),
                                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                            )
                                        }
                                        if (mascot.isTrial) {
                                            Surface(
                                                shape = RoundedCornerShape(8.dp),
                                                color = palette.amberSoft
                                            ) {
                                                Text(
                                                    text = "TRIAL · ${mascot.styleTag.uppercase()}",
                                                    color = palette.amberDeep,
                                                    style = MaterialTheme.typography.labelSmall.copy(
                                                        fontFamily = JetBrainsMonoFontFamily,
                                                        fontWeight = FontWeight.ExtraBold,
                                                        fontSize = 9.sp
                                                    ),
                                                    modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                                )
                                            }
                                        }
                                    }
                                    Spacer(Modifier.height(2.dp))
                                    Text(
                                        text = mascot.personality,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                    Spacer(Modifier.height(4.dp))
                                    Surface(
                                        shape = RoundedCornerShape(7.dp),
                                        color = palette.skySoft
                                    ) {
                                        Text(
                                            text = "Perk: ${mascot.perkLabel}",
                                            color = palette.skyDeep,
                                            style = MaterialTheme.typography.labelSmall.copy(
                                                fontWeight = FontWeight.Bold,
                                                fontSize = 10.sp
                                            ),
                                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                        )
                                    }
                                }
                            }

                            Spacer(Modifier.width(10.dp))

                            when {
                                equipped -> {
                                    Surface(shape = RoundedCornerShape(50), color = palette.emeraldSoft) {
                                        Row(
                                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Icon(Icons.Rounded.CheckCircle, null, tint = palette.emerald, modifier = Modifier.size(15.dp))
                                            Spacer(Modifier.width(4.dp))
                                            Text("Active", color = palette.emeraldDeep, style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold))
                                        }
                                    }
                                }
                                unlocked -> {
                                    ChunkyButton(
                                        text = "Select",
                                        height = 38.dp,
                                        onClick = {
                                            lastEquippedLabel = mascot.name
                                            equipNonce++
                                            onBuyOrEquipMascot(mascot)
                                        },
                                        testTag = "equip_${mascot.id}",
                                        modifier = Modifier.width(82.dp)
                                    )
                                }
                                else -> {
                                    val canAfford = profile.sparkCoins >= mascot.costCoins
                                    val btnLabel = if (mascot.costCoins == 0) "Try" else "${mascot.costCoins}"
                                    ChunkyButton(
                                        text = btnLabel,
                                        containerColor = if (mascot.costCoins == 0) rawAccent else if (canAfford) palette.amber else palette.subtleSurface,
                                        lipColor = if (mascot.costCoins == 0) rawAccent.copy(alpha = 0.7f) else if (canAfford) palette.amberDeep else palette.border,
                                        contentColor = if (canAfford || mascot.costCoins == 0) Color.White else MaterialTheme.colorScheme.onSurfaceVariant,
                                        height = 38.dp,
                                        onClick = {
                                            if (canAfford || mascot.costCoins == 0) {
                                                lastEquippedLabel = mascot.name
                                                equipNonce++
                                            }
                                            onBuyOrEquipMascot(mascot)
                                        },
                                        testTag = "buy_${mascot.id}",
                                        modifier = Modifier.width(82.dp)
                                    )
                                }
                            }
                        }
                    }
                }
            } else if (selectedCategory == RewardCategory.BOOST) {
                // ONGOING COIN SINKS: Streak Freezes & Repeatable Mastery Prestige Stars
                item(key = "boost_streak_freeze") {
                    val atMax = profile.streakFreezes >= GameCatalog.STREAK_FREEZE_MAX
                    val canAfford = profile.sparkCoins >= GameCatalog.STREAK_FREEZE_COST && !atMax
                    CleanCard(contentPadding = PaddingValues(16.dp)) {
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
                                        .size(54.dp)
                                        .clip(RoundedCornerShape(16.dp))
                                        .background(palette.skySoft),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        Icons.Rounded.AcUnit,
                                        contentDescription = null,
                                        tint = palette.sky,
                                        modifier = Modifier.size(28.dp)
                                    )
                                }
                                Spacer(Modifier.width(12.dp))
                                Column {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                                    ) {
                                        Text(
                                            text = "Streak Freeze",
                                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.ExtraBold),
                                            color = MaterialTheme.colorScheme.onSurface
                                        )
                                        Surface(
                                            shape = RoundedCornerShape(8.dp),
                                            color = palette.skySoft
                                        ) {
                                            Text(
                                                text = "${profile.streakFreezes}/${GameCatalog.STREAK_FREEZE_MAX}",
                                                color = palette.skyDeep,
                                                style = MaterialTheme.typography.labelSmall.copy(
                                                    fontFamily = JetBrainsMonoFontFamily,
                                                    fontWeight = FontWeight.ExtraBold
                                                ),
                                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                            )
                                        }
                                    }
                                    Spacer(Modifier.height(2.dp))
                                    Text(
                                        text = "Saves your streak if you miss a day",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                            Spacer(Modifier.width(10.dp))
                            ChunkyButton(
                                text = if (atMax) "Max" else "${GameCatalog.STREAK_FREEZE_COST}",
                                containerColor = if (canAfford) palette.sky else palette.subtleSurface,
                                lipColor = if (canAfford) palette.skyDeep else palette.border,
                                contentColor = if (canAfford) Color.White else MaterialTheme.colorScheme.onSurfaceVariant,
                                height = 38.dp,
                                onClick = onBuyStreakFreeze,
                                testTag = "buy_streak_freeze",
                                modifier = Modifier.width(82.dp)
                            )
                        }
                    }
                }

                item(key = "boost_prestige_star") {
                    val canAfford = profile.sparkCoins >= GameCatalog.PRESTIGE_STAR_COST
                    CleanCard(contentPadding = PaddingValues(16.dp)) {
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
                                        .size(54.dp)
                                        .clip(RoundedCornerShape(16.dp))
                                        .background(palette.amberSoft),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        Icons.Rounded.Star,
                                        contentDescription = null,
                                        tint = palette.amber,
                                        modifier = Modifier.size(28.dp)
                                    )
                                }
                                Spacer(Modifier.width(12.dp))
                                Column {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                                    ) {
                                        Text(
                                            text = "Mastery Star",
                                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.ExtraBold),
                                            color = MaterialTheme.colorScheme.onSurface
                                        )
                                        if (profile.prestigeStars > 0) {
                                            Surface(
                                                shape = RoundedCornerShape(8.dp),
                                                color = palette.amberSoft
                                            ) {
                                                Text(
                                                    text = "★${profile.prestigeStars}",
                                                    color = palette.amberDeep,
                                                    style = MaterialTheme.typography.labelSmall.copy(
                                                        fontFamily = JetBrainsMonoFontFamily,
                                                        fontWeight = FontWeight.ExtraBold
                                                    ),
                                                    modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                                )
                                            }
                                        }
                                    }
                                    Spacer(Modifier.height(2.dp))
                                    Text(
                                        text = "Prestige ★ badge + 60 Bond XP",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                            Spacer(Modifier.width(10.dp))
                            ChunkyButton(
                                text = "${GameCatalog.PRESTIGE_STAR_COST}",
                                containerColor = if (canAfford) palette.amber else palette.subtleSurface,
                                lipColor = if (canAfford) palette.amberDeep else palette.border,
                                contentColor = if (canAfford) Color.White else MaterialTheme.colorScheme.onSurfaceVariant,
                                height = 38.dp,
                                onClick = onBuyPrestigeStar,
                                testTag = "buy_prestige_star",
                                modifier = Modifier.width(82.dp)
                            )
                        }
                    }
                }
            } else {
                // HATS, LIVE EFFECTS, COATS, TITLES
                items(filteredRewards, key = { it.id }) { item ->
                    val unlocked = unlockedRewardIds.contains(item.id)
                    val equipped = profile.equippedHatId == item.id ||
                        profile.equippedColorId == item.id ||
                        profile.equippedFxId == item.id ||
                        profile.equippedTitleId == item.id
                    val swatch = Color(item.accentHex)
                    val exclusiveMascot = item.exclusiveMascotId?.let { GameCatalog.getMascotById(it) }
                    val lockedByMascot = exclusiveMascot != null && !unlockedRewardIds.contains(exclusiveMascot.id)

                    CleanCard(contentPadding = PaddingValues(14.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier.weight(1f)
                            ) {
                                if (item.category == RewardCategory.HAT || item.category == RewardCategory.FX || item.category == RewardCategory.COLOR) {
                                    Surface(
                                        shape = RoundedCornerShape(14.dp),
                                        color = swatch.copy(alpha = if (palette.isDark) 0.18f else 0.12f),
                                        modifier = Modifier.size(54.dp)
                                    ) {
                                        Box(contentAlignment = Alignment.Center) {
                                            MascotAvatar2D(
                                                mascotId = exclusiveMascot?.id ?: profile.equippedMascotId,
                                                mood = PipMood.IDLE,
                                                hatId = if (item.category == RewardCategory.HAT) item.id else "hat_none",
                                                colorId = if (item.category == RewardCategory.COLOR) item.id else "color_default",
                                                fxId = if (item.category == RewardCategory.FX) item.id else "fx_none",
                                                size = 46.dp
                                            )
                                        }
                                    }
                                } else {
                                    Box(
                                        modifier = Modifier
                                            .size(44.dp)
                                            .clip(CircleShape)
                                            .background(swatch.copy(alpha = if (palette.isDark) 0.24f else 0.16f)),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Box(
                                            modifier = Modifier
                                                .size(16.dp)
                                                .clip(CircleShape)
                                                .background(swatch)
                                        )
                                    }
                                }
                                Spacer(Modifier.width(12.dp))
                                Column {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(5.dp)
                                    ) {
                                        Text(
                                            text = item.name,
                                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                            color = MaterialTheme.colorScheme.onSurface
                                        )
                                        if (exclusiveMascot != null) {
                                            val exRaw = Color(exclusiveMascot.accentHex)
                                            val exText = readableAccentOnSurface(exRaw, palette.isDark)
                                            Surface(
                                                shape = RoundedCornerShape(6.dp),
                                                color = exRaw.copy(alpha = if (palette.isDark) 0.22f else 0.15f)
                                            ) {
                                                Text(
                                                    text = exclusiveMascot.name,
                                                    color = exText,
                                                    style = MaterialTheme.typography.labelSmall.copy(
                                                        fontWeight = FontWeight.ExtraBold,
                                                        fontSize = 10.sp
                                                    ),
                                                    modifier = Modifier.padding(horizontal = 5.dp, vertical = 1.dp)
                                                )
                                            }
                                        }
                                    }
                                    Text(
                                        text = if (lockedByMascot && exclusiveMascot != null) {
                                            "Unlock ${exclusiveMascot.name} first to collect this"
                                        } else item.description,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }

                            Spacer(Modifier.width(10.dp))

                            when {
                                lockedByMascot -> {
                                    Surface(shape = RoundedCornerShape(12.dp), color = palette.subtleSurface) {
                                        Row(
                                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Icon(
                                                Icons.Rounded.Lock,
                                                contentDescription = "Mascot locked",
                                                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                                modifier = Modifier.size(15.dp)
                                            )
                                        }
                                    }
                                }
                                equipped -> {
                                    Surface(
                                        shape = RoundedCornerShape(50),
                                        color = palette.emeraldSoft
                                    ) {
                                        Row(
                                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Icon(Icons.Rounded.CheckCircle, null, tint = palette.emerald, modifier = Modifier.size(15.dp))
                                            Spacer(Modifier.width(4.dp))
                                            Text("On", color = palette.emeraldDeep, style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold))
                                        }
                                    }
                                }
                                unlocked -> {
                                    ChunkyButton(
                                        text = "Equip",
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
                                        modifier = Modifier.width(82.dp)
                                    )
                                }
                                else -> {
                                    val canAfford = profile.sparkCoins >= item.costCoins
                                    val btnLabel = if (item.costCoins == 0) "Try" else "${item.costCoins}"
                                    ChunkyButton(
                                        text = btnLabel,
                                        containerColor = if (item.costCoins == 0) swatch else if (canAfford) palette.amber else palette.subtleSurface,
                                        lipColor = if (item.costCoins == 0) swatch.copy(alpha = 0.7f) else if (canAfford) palette.amberDeep else palette.border,
                                        contentColor = if (canAfford || item.costCoins == 0) Color.White else MaterialTheme.colorScheme.onSurfaceVariant,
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
                                        modifier = Modifier.width(82.dp)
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
