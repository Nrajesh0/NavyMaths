package com.example.ui.screens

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
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.VolumeUp
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.AutoMode
import androidx.compose.material.icons.rounded.CardGiftcard
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.DarkMode
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.Vibration
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.audio.SoundEffectEngine
import com.example.data.local.UserProfileEntity
import com.example.data.model.GameCatalog
import com.example.data.model.MascotDefinition
import com.example.data.model.RewardCategory
import com.example.data.model.RewardItem
import com.example.ui.components.ChunkyButton
import com.example.ui.components.CleanCard
import com.example.ui.components.MascotAvatar2D
import com.example.ui.components.PipMood
import com.example.ui.components.mascotTrickLabel
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.ui.theme.LocalNumSparkPalette

@Composable
fun VaultProfileScreen(
    profile: UserProfileEntity,
    unlockedRewardIds: Set<String>,
    onBuyOrEquipMascot: (MascotDefinition) -> Unit,
    onBuyOrEquipReward: (RewardItem) -> Unit,
    onToggleAutoSubmit: (Boolean) -> Unit,
    onToggleSound: (Boolean) -> Unit,
    onToggleHaptics: (Boolean) -> Unit,
    onToggleDarkTheme: (Boolean) -> Unit,
    onUpdateDisplayName: (String) -> Unit,
    onRedeemCode: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val palette = LocalNumSparkPalette.current
    val haptic = LocalHapticFeedback.current
    var selectedCategory by remember { mutableStateOf(RewardCategory.MASCOT) }
    var equipNonce by remember { mutableIntStateOf(0) }
    var trickNonce by remember { mutableIntStateOf(0) }
    var showNameDialog by remember { mutableStateOf(false) }
    var nameDraft by remember(profile.displayName) { mutableStateOf(profile.displayName) }
    var codeDraft by remember { mutableStateOf("") }

    val activeMascot = GameCatalog.getMascotById(profile.equippedMascotId)
    val (bondLevel, _) = GameCatalog.calculateMascotBond(profile.mascotBondXp)
    val equippedTitle = GameCatalog.rewards.firstOrNull { it.id == profile.equippedTitleId }?.name ?: "Spark Rookie"
    val filteredRewards = GameCatalog.rewards.filter { it.category == selectedCategory }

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
            // Live Interactive 2D Mascot Studio Pedestal (Tap for 6 Animations!)
            item {
                val mascotAccent = Color(activeMascot.accentHex)
                CleanCard(contentPadding = PaddingValues(18.dp)) {
                    Column(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(24.dp))
                                .clickable(
                                    interactionSource = remember { MutableInteractionSource() },
                                    indication = null
                                ) {
                                    trickNonce++
                                    if (profile.hapticsEnabled) {
                                        haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                    }
                                    SoundEffectEngine.playMascotJoy(trickNonce)
                                }
                                .testTag("studio_mascot_tap"),
                            contentAlignment = Alignment.Center
                        ) {
                            MascotAvatar2D(
                                mascotId = profile.equippedMascotId,
                                mood = if (equipNonce > 0 || trickNonce > 0) PipMood.CHEER else PipMood.IDLE,
                                hatId = profile.equippedHatId,
                                colorId = profile.equippedColorId,
                                fxId = profile.equippedFxId,
                                size = 132.dp,
                                reactionNonce = equipNonce,
                                trickNonce = trickNonce
                            )
                        }
                        Spacer(Modifier.height(4.dp))
                        Text(
                            text = if (trickNonce > 0) {
                                mascotTrickLabel(trickNonce, activeMascot.name)
                            } else {
                                "Tap ${activeMascot.name} to cycle 6 animations!"
                            },
                            style = MaterialTheme.typography.labelMedium,
                            color = mascotAccent
                        )
                        Spacer(Modifier.height(6.dp))
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(
                                text = profile.displayName,
                                style = MaterialTheme.typography.headlineMedium,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            IconButton(
                                onClick = { showNameDialog = true },
                                modifier = Modifier.size(34.dp)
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
                        Spacer(Modifier.height(8.dp))
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Surface(
                                shape = RoundedCornerShape(10.dp),
                                color = mascotAccent.copy(alpha = 0.14f)
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 9.dp, vertical = 4.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    Icon(
                                        Icons.Rounded.AutoAwesome,
                                        contentDescription = null,
                                        tint = mascotAccent,
                                        modifier = Modifier.size(13.dp)
                                    )
                                    Text(
                                        text = activeMascot.perkLabel,
                                        color = mascotAccent,
                                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold)
                                    )
                                }
                            }
                            Surface(
                                shape = RoundedCornerShape(10.dp),
                                color = palette.coralSoft
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 9.dp, vertical = 4.dp),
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
                                        color = palette.coral,
                                        style = MaterialTheme.typography.labelSmall.copy(
                                            fontFamily = JetBrainsMonoFontFamily,
                                            fontWeight = FontWeight.Bold
                                        )
                                    )
                                }
                            }
                        }
                        Spacer(Modifier.height(6.dp))
                        Text(
                            text = "${profile.sparkCoins} Spark Coins available",
                            style = MaterialTheme.typography.labelMedium.copy(
                                fontFamily = JetBrainsMonoFontFamily,
                                fontWeight = FontWeight.Bold
                            ),
                            color = palette.skyDeep
                        )
                    }
                }
            }

            // Studio Category Filter Pills (Scrollable 5 Categories!)
            item {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        text = "Mascot Studio",
                        style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.ExtraBold),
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
                                onClick = { selectedCategory = cat },
                                shape = RoundedCornerShape(14.dp),
                                color = if (selected) palette.emerald else palette.subtleSurface,
                                modifier = Modifier.testTag("vault_cat_${cat.name.lowercase()}")
                            ) {
                                Text(
                                    text = cat.label,
                                    color = if (selected) Color.White else MaterialTheme.colorScheme.onSurfaceVariant,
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
                    val accent = Color(mascot.accentHex)

                    CleanCard(
                        borderColor = if (equipped) accent.copy(alpha = 0.65f) else palette.border,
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
                                    color = accent.copy(alpha = 0.12f),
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
                                        Surface(shape = RoundedCornerShape(8.dp), color = accent.copy(alpha = 0.14f)) {
                                            Text(
                                                text = mascot.speciesLabel,
                                                color = accent,
                                                style = MaterialTheme.typography.labelSmall.copy(
                                                    fontWeight = FontWeight.Bold,
                                                    fontSize = 10.sp
                                                ),
                                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                            )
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
                                            Text("Active", color = palette.emeraldDeep, style = MaterialTheme.typography.labelSmall)
                                        }
                                    }
                                }
                                unlocked -> {
                                    ChunkyButton(
                                        text = "Select",
                                        height = 38.dp,
                                        onClick = {
                                            equipNonce++
                                            onBuyOrEquipMascot(mascot)
                                        },
                                        testTag = "equip_${mascot.id}",
                                        modifier = Modifier.width(82.dp)
                                    )
                                }
                                else -> {
                                    val canAfford = profile.sparkCoins >= mascot.costCoins
                                    ChunkyButton(
                                        text = "${mascot.costCoins}",
                                        containerColor = if (canAfford) palette.amber else palette.subtleSurface,
                                        lipColor = if (canAfford) palette.amberDeep else palette.border,
                                        contentColor = if (canAfford) Color.White else MaterialTheme.colorScheme.onSurfaceVariant,
                                        height = 38.dp,
                                        onClick = {
                                            if (canAfford) equipNonce++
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
                                // Live Mini Preview for Hats, FX, & Coats!
                                if (item.category == RewardCategory.HAT || item.category == RewardCategory.FX || item.category == RewardCategory.COLOR) {
                                    Surface(
                                        shape = RoundedCornerShape(14.dp),
                                        color = swatch.copy(alpha = 0.12f),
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
                                            .background(swatch.copy(alpha = 0.16f)),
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
                                            Surface(
                                                shape = RoundedCornerShape(6.dp),
                                                color = Color(exclusiveMascot.accentHex).copy(alpha = 0.15f)
                                            ) {
                                                Text(
                                                    text = exclusiveMascot.name,
                                                    color = Color(exclusiveMascot.accentHex),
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
                                            Text("On", color = palette.emeraldDeep, style = MaterialTheme.typography.labelSmall)
                                        }
                                    }
                                }
                                unlocked -> {
                                    ChunkyButton(
                                        text = "Equip",
                                        height = 38.dp,
                                        onClick = {
                                            equipNonce++
                                            onBuyOrEquipReward(item)
                                        },
                                        testTag = "equip_${item.id}",
                                        modifier = Modifier.width(82.dp)
                                    )
                                }
                                else -> {
                                    val canAfford = profile.sparkCoins >= item.costCoins
                                    ChunkyButton(
                                        text = "${item.costCoins}",
                                        containerColor = if (canAfford) palette.amber else palette.subtleSurface,
                                        lipColor = if (canAfford) palette.amberDeep else palette.border,
                                        contentColor = if (canAfford) Color.White else MaterialTheme.colorScheme.onSurfaceVariant,
                                        height = 38.dp,
                                        onClick = {
                                            if (canAfford) equipNonce++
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

            // Grouped Preferences Card
            item {
                Text(
                    text = "Preferences",
                    style = MaterialTheme.typography.titleLarge,
                    color = MaterialTheme.colorScheme.onBackground,
                    modifier = Modifier.padding(top = 6.dp, start = 2.dp)
                )
            }

            item {
                CleanCard(contentPadding = PaddingValues(0.dp)) {
                    MinimalSettingRow(
                        icon = Icons.Rounded.AutoMode,
                        title = "Auto-Submit Answers",
                        subtitle = "Advance instantly when typed digits match",
                        checked = profile.autoSubmitEnabled,
                        onCheckedChange = onToggleAutoSubmit,
                        testTag = "setting_auto_submit"
                    )
                    HorizontalDivider(color = palette.border, modifier = Modifier.padding(horizontal = 18.dp))
                    MinimalSettingRow(
                        icon = Icons.AutoMirrored.Rounded.VolumeUp,
                        title = "Sound Effects",
                        subtitle = "Offline chimes, fever fanfares & mascot tones",
                        checked = profile.soundEnabled,
                        onCheckedChange = onToggleSound,
                        testTag = "setting_sound"
                    )
                    HorizontalDivider(color = palette.border, modifier = Modifier.padding(horizontal = 18.dp))
                    MinimalSettingRow(
                        icon = Icons.Rounded.Vibration,
                        title = "Haptic Feedback",
                        subtitle = "Subtle tactile taps on keypad",
                        checked = profile.hapticsEnabled,
                        onCheckedChange = onToggleHaptics,
                        testTag = "setting_haptics"
                    )
                    HorizontalDivider(color = palette.border, modifier = Modifier.padding(horizontal = 18.dp))
                    MinimalSettingRow(
                        icon = Icons.Rounded.DarkMode,
                        title = "Dark Mode",
                        subtitle = "Switch to Midnight Navy theme",
                        checked = profile.darkThemeEnabled,
                        onCheckedChange = onToggleDarkTheme,
                        testTag = "setting_dark_theme"
                    )
                }
            }

            // Redeem Code Card at the very bottom of the last page
            item {
                Text(
                    text = "Redeem Code",
                    style = MaterialTheme.typography.titleLarge,
                    color = MaterialTheme.colorScheme.onBackground,
                    modifier = Modifier.padding(top = 6.dp, start = 2.dp)
                )
            }

            item {
                CleanCard(contentPadding = PaddingValues(16.dp)) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(38.dp)
                                .clip(RoundedCornerShape(12.dp))
                                .background(palette.amberSoft),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.CardGiftcard,
                                contentDescription = null,
                                tint = palette.amber,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "Bonus & Creator Codes",
                                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Text(
                                text = "Enter a secret code to unlock special rewards",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }

                    Spacer(Modifier.height(12.dp))

                    val submitCode = {
                        val trimmed = codeDraft.trim()
                        if (trimmed.isNotEmpty()) {
                            if (trimmed.equals("POTATO", ignoreCase = true)) {
                                SoundEffectEngine.playVictory()
                            } else {
                                SoundEffectEngine.playTap()
                            }
                            onRedeemCode(trimmed)
                            codeDraft = ""
                        }
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        OutlinedTextField(
                            value = codeDraft,
                            onValueChange = { if (it.length <= 24) codeDraft = it },
                            singleLine = true,
                            placeholder = { Text("Enter code") },
                            keyboardOptions = KeyboardOptions(
                                capitalization = KeyboardCapitalization.Characters,
                                imeAction = ImeAction.Done
                            ),
                            keyboardActions = KeyboardActions(onDone = { submitCode() }),
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier
                                .weight(1f)
                                .testTag("redeem_code_input")
                        )
                        ChunkyButton(
                            text = "Redeem",
                            height = 52.dp,
                            containerColor = palette.sky,
                            lipColor = palette.skyDeep,
                            contentColor = Color.White,
                            onClick = submitCode,
                            testTag = "redeem_code_button",
                            modifier = Modifier.width(104.dp)
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun MinimalSettingRow(
    icon: ImageVector,
    title: String,
    subtitle: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    testTag: String
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 18.dp, vertical = 14.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.weight(1f)
        ) {
            Icon(
                icon,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.size(20.dp)
            )
            Spacer(Modifier.width(12.dp))
            Column {
                Text(title, style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.onSurface)
                Text(subtitle, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }
        Switch(
            checked = checked,
            onCheckedChange = onCheckedChange,
            modifier = Modifier.testTag(testTag)
        )
    }
}
