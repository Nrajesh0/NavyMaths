package com.example.ui.screens

import android.Manifest
import android.app.TimePickerDialog
import android.content.pm.PackageManager
import android.os.Build
import android.text.format.DateFormat
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.VolumeUp
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.AutoMode
import androidx.compose.material.icons.rounded.CardGiftcard
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.ColorLens
import androidx.compose.material.icons.rounded.DarkMode
import androidx.compose.material.icons.rounded.GraphicEq
import androidx.compose.material.icons.rounded.KeyboardArrowDown
import androidx.compose.material.icons.rounded.LightMode
import androidx.compose.material.icons.rounded.LocalFireDepartment
import androidx.compose.material.icons.rounded.NotificationsActive
import androidx.compose.material.icons.rounded.Palette
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material.icons.rounded.Vibration
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import com.example.BuildConfig
import com.example.audio.SoundEffectEngine
import com.example.audio.SoundPackPreset
import com.example.data.local.UserProfileEntity
import com.example.data.model.GameCatalog
import com.example.notifications.DailyReminderScheduler
import com.example.ui.components.ChunkyButton
import com.example.ui.components.CleanCard
import com.example.ui.components.SegmentedControl
import com.example.ui.theme.AccentColorPreset
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.ui.theme.LocalNumSparkPalette
import com.example.ui.theme.NunitoFontFamily
import com.example.ui.theme.SurfaceThemePreset
import kotlin.math.roundToInt

@Composable
fun SettingsScreen(
    profile: UserProfileEntity,
    onSelectSurfaceTheme: (String) -> Unit,
    onSelectAccentColor: (String) -> Unit,
    onToggleAutoSubmit: (Boolean) -> Unit,
    onToggleSound: (Boolean) -> Unit,
    onUpdateSfxVolume: (Float) -> Unit,
    onToggleMascotVoices: (Boolean) -> Unit,
    onSelectSoundPack: (String) -> Unit,
    onToggleHaptics: (Boolean) -> Unit,
    onUpdateDailyGoalMinutes: (Int) -> Unit,
    onUpdateReminderSettings: (enabled: Boolean, hour: Int, minute: Int) -> Unit,
    onStartAppTour: () -> Unit,
    onReplayGuidedTour: () -> Unit,
    onRedeemCode: (String) -> Unit,
    onBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    val palette = LocalNumSparkPalette.current
    val context = LocalContext.current
    val focusManager = LocalFocusManager.current
    val keyboardController = LocalSoftwareKeyboardController.current
    val activeSurface = SurfaceThemePreset.fromId(profile.surfaceThemeId, fallbackDark = profile.darkThemeEnabled)
    val activeAccent = AccentColorPreset.fromId(profile.accentColorId)

    var surfaceExpanded by remember { mutableStateOf(false) }
    var accentExpanded by remember { mutableStateOf(false) }
    var sfxExpanded by remember { mutableStateOf(false) }
    var codeDraft by remember { mutableStateOf("") }
    var reminderNotice by remember { mutableStateOf<String?>(null) }

    val notificationPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted) {
            DailyReminderScheduler.scheduleDailyReminder(context, profile.reminderHour, profile.reminderMinute)
            onUpdateReminderSettings(true, profile.reminderHour, profile.reminderMinute)
            reminderNotice = "Daily reminder scheduled for ${DailyReminderScheduler.formatTimeLabel(profile.reminderHour, profile.reminderMinute)}"
        } else {
            DailyReminderScheduler.cancelDailyReminder(context)
            onUpdateReminderSettings(false, profile.reminderHour, profile.reminderMinute)
            reminderNotice = "Notification permission denied — enable in Android Settings anytime."
        }
    }

    val lightPresets = SurfaceThemePreset.entries.filter { !it.isDark }
    val darkPresets = SurfaceThemePreset.entries.filter { it.isDark }

    val surfaceChevronAngle by animateFloatAsState(
        targetValue = if (surfaceExpanded) 180f else 0f,
        animationSpec = tween(220),
        label = "surface_chevron"
    )
    val accentChevronAngle by animateFloatAsState(
        targetValue = if (accentExpanded) 180f else 0f,
        animationSpec = tween(220),
        label = "accent_chevron"
    )
    val sfxChevronAngle by animateFloatAsState(
        targetValue = if (sfxExpanded) 180f else 0f,
        animationSpec = tween(220),
        label = "sfx_chevron"
    )

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
        contentAlignment = Alignment.TopCenter
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 580.dp)
                .statusBarsPadding()
                .navigationBarsPadding()
        ) {
            // Crisp Settings Top Bar
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 10.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(
                    onClick = {
                        SoundEffectEngine.playTap()
                        onBack()
                    },
                    modifier = Modifier
                        .size(48.dp)
                        .testTag("settings_back_button")
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                        contentDescription = "Back",
                        tint = MaterialTheme.colorScheme.onBackground
                    )
                }
                Spacer(Modifier.width(4.dp))
                Column {
                    Text(
                        text = "Settings",
                        style = MaterialTheme.typography.headlineSmall.copy(
                            fontFamily = NunitoFontFamily,
                            fontWeight = FontWeight.ExtraBold
                        ),
                        color = MaterialTheme.colorScheme.onBackground
                    )
                    Text(
                        text = "Themes, audio & reminders",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(start = 18.dp, end = 18.dp, top = 6.dp, bottom = 36.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                // 1. APPEARANCE GROUP (Collapsible Surface Theme + Collapsible Accent Color)
                item {
                    Text(
                        text = "Appearance",
                        style = MaterialTheme.typography.titleLarge.copy(
                            fontFamily = NunitoFontFamily,
                            fontWeight = FontWeight.ExtraBold
                        ),
                        color = MaterialTheme.colorScheme.onBackground,
                        modifier = Modifier.padding(start = 2.dp)
                    )
                }

                item {
                    CleanCard(contentPadding = PaddingValues(0.dp)) {
                        // Collapsible Surface Theme Accordion Header
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable {
                                    SoundEffectEngine.playTap()
                                    surfaceExpanded = !surfaceExpanded
                                }
                                .padding(horizontal = 16.dp, vertical = 14.dp)
                                .testTag("toggle_surface_theme_section"),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier.weight(1f)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(36.dp)
                                        .clip(RoundedCornerShape(11.dp))
                                        .background(palette.subtleSurface),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.Palette,
                                        contentDescription = null,
                                        tint = palette.emerald,
                                        modifier = Modifier.size(19.dp)
                                    )
                                }
                                Spacer(Modifier.width(12.dp))
                                Column {
                                    Text(
                                        text = "Surface Theme",
                                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                        color = MaterialTheme.colorScheme.onSurface
                                    )
                                    Text(
                                        text = "Light & dark study palettes",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }

                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Surface(
                                    shape = RoundedCornerShape(10.dp),
                                    color = activeSurface.background,
                                    border = BorderStroke(1.dp, activeSurface.border)
                                ) {
                                    Text(
                                        text = activeSurface.label,
                                        color = activeSurface.onBackground,
                                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                        modifier = Modifier.padding(horizontal = 9.dp, vertical = 4.dp)
                                    )
                                }
                                Icon(
                                    imageVector = Icons.Rounded.KeyboardArrowDown,
                                    contentDescription = if (surfaceExpanded) "Collapse" else "Expand",
                                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                    modifier = Modifier
                                        .size(22.dp)
                                        .rotate(surfaceChevronAngle)
                                )
                            }
                        }

                        AnimatedVisibility(
                            visible = surfaceExpanded,
                            enter = expandVertically(tween(220)) + fadeIn(tween(180)),
                            exit = shrinkVertically(tween(200)) + fadeOut(tween(150))
                        ) {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(start = 16.dp, end = 16.dp, bottom = 16.dp)
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    Icon(Icons.Rounded.LightMode, null, tint = palette.amber, modifier = Modifier.size(14.dp))
                                    Text(
                                        text = "LIGHT STUDY PALETTES",
                                        style = MaterialTheme.typography.labelSmall.copy(
                                            fontWeight = FontWeight.ExtraBold,
                                            letterSpacing = 0.8.sp
                                        ),
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                                Spacer(Modifier.height(8.dp))
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    lightPresets.forEach { preset ->
                                        SurfaceThemeTile(
                                            preset = preset,
                                            selected = activeSurface == preset,
                                            accentColor = palette.emerald,
                                            onClick = {
                                                SoundEffectEngine.playTap()
                                                onSelectSurfaceTheme(preset.id)
                                            },
                                            modifier = Modifier.weight(1f)
                                        )
                                    }
                                }

                                Spacer(Modifier.height(14.dp))

                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    Icon(Icons.Rounded.DarkMode, null, tint = palette.sky, modifier = Modifier.size(14.dp))
                                    Text(
                                        text = "DARK FOCUS PALETTES",
                                        style = MaterialTheme.typography.labelSmall.copy(
                                            fontWeight = FontWeight.ExtraBold,
                                            letterSpacing = 0.8.sp
                                        ),
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                                Spacer(Modifier.height(8.dp))
                                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                    darkPresets.chunked(2).forEach { pair ->
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                                        ) {
                                            pair.forEach { preset ->
                                                SurfaceThemeTile(
                                                    preset = preset,
                                                    selected = activeSurface == preset,
                                                    accentColor = palette.emerald,
                                                    onClick = {
                                                        SoundEffectEngine.playTap()
                                                        onSelectSurfaceTheme(preset.id)
                                                    },
                                                    modifier = Modifier.weight(1f)
                                                )
                                            }
                                        }
                                    }
                                }
                            }
                        }

                        HorizontalDivider(color = palette.border, modifier = Modifier.padding(horizontal = 16.dp))

                        // Collapsible Accent Color Accordion Header
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable {
                                    SoundEffectEngine.playTap()
                                    accentExpanded = !accentExpanded
                                }
                                .padding(horizontal = 16.dp, vertical = 14.dp)
                                .testTag("toggle_accent_color_section"),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier.weight(1f)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(36.dp)
                                        .clip(RoundedCornerShape(11.dp))
                                        .background(palette.emeraldSoft),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.ColorLens,
                                        contentDescription = null,
                                        tint = palette.emerald,
                                        modifier = Modifier.size(19.dp)
                                    )
                                }
                                Spacer(Modifier.width(12.dp))
                                Column {
                                    Text(
                                        text = "Accent Color",
                                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                        color = MaterialTheme.colorScheme.onSurface
                                    )
                                    Text(
                                        text = "Buttons & tabs (game green/red stay clear)",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }

                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Surface(
                                    shape = RoundedCornerShape(10.dp),
                                    color = palette.emeraldSoft
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 9.dp, vertical = 4.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(5.dp)
                                    ) {
                                        Box(
                                            modifier = Modifier
                                                .size(10.dp)
                                                .clip(CircleShape)
                                                .background(palette.emerald)
                                        )
                                        Text(
                                            text = activeAccent.label.substringBefore(" "),
                                            color = palette.emeraldDeep,
                                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold)
                                        )
                                    }
                                }
                                Icon(
                                    imageVector = Icons.Rounded.KeyboardArrowDown,
                                    contentDescription = if (accentExpanded) "Collapse" else "Expand",
                                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                    modifier = Modifier
                                        .size(22.dp)
                                        .rotate(accentChevronAngle)
                                )
                            }
                        }

                        AnimatedVisibility(
                            visible = accentExpanded,
                            enter = expandVertically(tween(220)) + fadeIn(tween(180)),
                            exit = shrinkVertically(tween(200)) + fadeOut(tween(150))
                        ) {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(start = 16.dp, end = 16.dp, bottom = 16.dp),
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                AccentColorPreset.entries.chunked(3).forEach { rowPresets ->
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                                    ) {
                                        rowPresets.forEach { preset ->
                                            val isSelected = activeAccent == preset
                                            val swatchColor = if (palette.isDark) preset.darkPrimary else preset.lightPrimary
                                            val textCol = if (palette.isDark) preset.darkTextOnSoft else preset.lightTextOnSoft
                                            val softBg = if (palette.isDark) preset.darkSoft else preset.lightSoft

                                            Surface(
                                                onClick = {
                                                    SoundEffectEngine.playTap()
                                                    onSelectAccentColor(preset.id)
                                                },
                                                modifier = Modifier
                                                    .weight(1f)
                                                    .testTag("accent_${preset.id}"),
                                                shape = RoundedCornerShape(14.dp),
                                                color = if (isSelected) softBg else palette.subtleSurface,
                                                border = BorderStroke(
                                                    width = if (isSelected) 1.8.dp else 1.dp,
                                                    color = if (isSelected) swatchColor else palette.border
                                                )
                                            ) {
                                                Row(
                                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 10.dp),
                                                    verticalAlignment = Alignment.CenterVertically,
                                                    horizontalArrangement = Arrangement.spacedBy(7.dp)
                                                ) {
                                                    Box(
                                                        modifier = Modifier
                                                            .size(20.dp)
                                                            .clip(CircleShape)
                                                            .background(swatchColor),
                                                        contentAlignment = Alignment.Center
                                                    ) {
                                                        if (isSelected) {
                                                            Icon(
                                                                imageVector = Icons.Rounded.Check,
                                                                contentDescription = "Selected",
                                                                tint = if (palette.isDark) preset.onDarkPrimary else preset.onLightPrimary,
                                                                modifier = Modifier.size(13.dp)
                                                            )
                                                        }
                                                    }
                                                    Text(
                                                        text = preset.label.substringBefore(" "),
                                                        style = MaterialTheme.typography.labelMedium.copy(
                                                            fontWeight = if (isSelected) FontWeight.ExtraBold else FontWeight.SemiBold
                                                        ),
                                                        color = if (isSelected) textCol else MaterialTheme.colorScheme.onSurface,
                                                        maxLines = 1,
                                                        overflow = TextOverflow.Ellipsis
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

                // 2. SOUND EFFECTS (Collapsible & Compact — Focus-First, No Distracting Music)
                item {
                    Text(
                        text = "Sound Effects",
                        style = MaterialTheme.typography.titleLarge.copy(
                            fontFamily = NunitoFontFamily,
                            fontWeight = FontWeight.ExtraBold
                        ),
                        color = MaterialTheme.colorScheme.onBackground,
                        modifier = Modifier.padding(top = 4.dp, start = 2.dp)
                    )
                }

                item {
                    val activePack = SoundPackPreset.fromId(profile.soundPackId)
                    val activeMascot = remember(profile.equippedMascotId) {
                        GameCatalog.getMascotById(profile.equippedMascotId)
                    }
                    var sfxVolDraft by remember(profile.sfxVolume) { mutableStateOf(profile.sfxVolume) }
                    var previewIndex by remember { mutableStateOf(0) }

                    CleanCard(contentPadding = PaddingValues(0.dp)) {
                        // Collapsible Sound Effects Header
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable {
                                    SoundEffectEngine.playTap()
                                    sfxExpanded = !sfxExpanded
                                }
                                .padding(horizontal = 16.dp, vertical = 13.dp)
                                .testTag("toggle_sfx_section"),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier.weight(1f)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(34.dp)
                                        .clip(RoundedCornerShape(10.dp))
                                        .background(if (profile.soundEnabled) palette.skySoft else palette.subtleSurface),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        imageVector = Icons.AutoMirrored.Rounded.VolumeUp,
                                        contentDescription = null,
                                        tint = if (profile.soundEnabled) palette.sky else MaterialTheme.colorScheme.onSurfaceVariant,
                                        modifier = Modifier.size(18.dp)
                                    )
                                }
                                Spacer(Modifier.width(12.dp))
                                Column {
                                    Text(
                                        text = "Sound Effects & Voices",
                                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                        color = MaterialTheme.colorScheme.onSurface
                                    )
                                    Text(
                                        text = if (profile.soundEnabled) {
                                            val voiceText = if (profile.mascotVoicesEnabled) "${activeMascot.name} voice" else "Voices off"
                                            "${activePack.label} · ${(sfxVolDraft * 100f).roundToInt()}% · $voiceText"
                                        } else {
                                            "Sound cues & mascot voices muted"
                                        },
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                            }

                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Surface(
                                    shape = RoundedCornerShape(9.dp),
                                    color = if (profile.soundEnabled) palette.skySoft else palette.subtleSurface,
                                    border = BorderStroke(
                                        1.dp,
                                        if (profile.soundEnabled) palette.sky.copy(alpha = 0.4f) else palette.border
                                    )
                                ) {
                                    Text(
                                        text = if (profile.soundEnabled) activePack.label else "Off",
                                        color = if (profile.soundEnabled) palette.skyDeep else MaterialTheme.colorScheme.onSurfaceVariant,
                                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                                    )
                                }
                                Icon(
                                    imageVector = Icons.Rounded.KeyboardArrowDown,
                                    contentDescription = if (sfxExpanded) "Collapse" else "Expand",
                                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                    modifier = Modifier
                                        .size(22.dp)
                                        .rotate(sfxChevronAngle)
                                )
                            }
                        }

                        AnimatedVisibility(
                            visible = sfxExpanded,
                            enter = expandVertically(tween(200)) + fadeIn(tween(160)),
                            exit = shrinkVertically(tween(180)) + fadeOut(tween(140))
                        ) {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(start = 16.dp, end = 16.dp, bottom = 14.dp),
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                // Compact Enable Toggle
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Text(
                                        text = "Enable Sound Effects",
                                        style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.SemiBold),
                                        color = MaterialTheme.colorScheme.onSurface
                                    )
                                    Switch(
                                        checked = profile.soundEnabled,
                                        onCheckedChange = onToggleSound,
                                        modifier = Modifier.testTag("setting_sound")
                                    )
                                }

                                if (profile.soundEnabled) {
                                    // Compact SFX Volume Row
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                                    ) {
                                        Text(
                                            text = "Volume",
                                            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                        Slider(
                                            value = sfxVolDraft,
                                            onValueChange = {
                                                sfxVolDraft = it
                                                SoundEffectEngine.sfxVolume = it
                                            },
                                            onValueChangeFinished = {
                                                onUpdateSfxVolume(sfxVolDraft)
                                                SoundEffectEngine.playCorrect(3)
                                            },
                                            valueRange = 0.1f..1f,
                                            colors = SliderDefaults.colors(
                                                thumbColor = palette.sky,
                                                activeTrackColor = palette.sky,
                                                inactiveTrackColor = palette.border
                                            ),
                                            modifier = Modifier
                                                .weight(1f)
                                                .height(30.dp)
                                                .testTag("setting_sfx_volume")
                                        )
                                        Text(
                                            text = "${(sfxVolDraft * 100f).roundToInt()}%",
                                            style = MaterialTheme.typography.labelSmall.copy(
                                                fontFamily = JetBrainsMonoFontFamily,
                                                fontWeight = FontWeight.ExtraBold
                                            ),
                                            color = palette.skyDeep
                                        )
                                    }

                                    // Compact Sound Pack Header
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.SpaceBetween
                                    ) {
                                        Row(
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(5.dp)
                                        ) {
                                            Icon(
                                                imageVector = Icons.Rounded.GraphicEq,
                                                contentDescription = null,
                                                tint = palette.sky,
                                                modifier = Modifier.size(13.dp)
                                            )
                                            Text(
                                                text = "SOUND STYLE",
                                                style = MaterialTheme.typography.labelSmall.copy(
                                                    fontWeight = FontWeight.ExtraBold,
                                                    letterSpacing = 0.8.sp
                                                ),
                                                color = MaterialTheme.colorScheme.onSurfaceVariant
                                            )
                                        }
                                        Text(
                                            text = activePack.subtitle,
                                            style = MaterialTheme.typography.labelSmall.copy(fontSize = 11.sp),
                                            color = palette.skyDeep,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    }

                                    // 5 Distinctive App-Wide Sound Pack Chips (3 + 2 compact rows)
                                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                        SoundPackPreset.entries.chunked(3).forEach { rowPacks ->
                                            Row(
                                                modifier = Modifier.fillMaxWidth(),
                                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                                            ) {
                                                rowPacks.forEach { preset ->
                                                    val selected = activePack == preset
                                                    Surface(
                                                        onClick = { onSelectSoundPack(preset.id) },
                                                        shape = RoundedCornerShape(10.dp),
                                                        color = if (selected) palette.skySoft else palette.subtleSurface,
                                                        border = BorderStroke(
                                                            width = if (selected) 1.5.dp else 1.dp,
                                                            color = if (selected) palette.sky else palette.border
                                                        ),
                                                        modifier = Modifier
                                                            .weight(1f)
                                                            .testTag("sound_pack_${preset.id}")
                                                    ) {
                                                        Text(
                                                            text = preset.label,
                                                            style = MaterialTheme.typography.labelSmall.copy(
                                                                fontWeight = if (selected) FontWeight.ExtraBold else FontWeight.SemiBold,
                                                                fontSize = 11.5.sp
                                                            ),
                                                            color = if (selected) palette.skyDeep else MaterialTheme.colorScheme.onSurface,
                                                            textAlign = TextAlign.Center,
                                                            maxLines = 1,
                                                            overflow = TextOverflow.Ellipsis,
                                                            modifier = Modifier.padding(horizontal = 4.dp, vertical = 7.dp)
                                                        )
                                                    }
                                                }
                                            }
                                        }
                                    }

                                    HorizontalDivider(color = palette.border.copy(alpha = 0.6f))

                                    // Compact Mascot Voices Toggle Row
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.SpaceBetween
                                    ) {
                                        Column(modifier = Modifier.weight(1f)) {
                                            Text(
                                                text = "Mascot Signature Voices",
                                                style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.SemiBold),
                                                color = MaterialTheme.colorScheme.onSurface
                                            )
                                            Text(
                                                text = "Expressive cheers for ${activeMascot.name} & friends",
                                                style = MaterialTheme.typography.labelSmall,
                                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis
                                            )
                                        }
                                        Spacer(Modifier.width(8.dp))
                                        Switch(
                                            checked = profile.mascotVoicesEnabled,
                                            onCheckedChange = onToggleMascotVoices,
                                            modifier = Modifier.testTag("setting_mascot_voices")
                                        )
                                    }

                                    // Compact Preview Strip
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                                    ) {
                                        Surface(
                                            onClick = {
                                                previewIndex++
                                                SoundEffectEngine.playMascotJoy(
                                                    variant = previewIndex,
                                                    mascotId = profile.equippedMascotId
                                                )
                                            },
                                            shape = RoundedCornerShape(10.dp),
                                            color = palette.indigoSoft,
                                            border = BorderStroke(1.dp, palette.indigo.copy(alpha = 0.35f)),
                                            modifier = Modifier
                                                .weight(1f)
                                                .testTag("setting_preview_mascot_voice")
                                        ) {
                                            Row(
                                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 7.dp),
                                                verticalAlignment = Alignment.CenterVertically,
                                                horizontalArrangement = Arrangement.Center
                                            ) {
                                                Icon(
                                                    imageVector = Icons.Rounded.PlayArrow,
                                                    contentDescription = null,
                                                    tint = palette.indigo,
                                                    modifier = Modifier.size(15.dp)
                                                )
                                                Spacer(Modifier.width(4.dp))
                                                Text(
                                                    text = "Hear ${activeMascot.name}",
                                                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                                    color = palette.indigoDeep,
                                                    maxLines = 1,
                                                    overflow = TextOverflow.Ellipsis
                                                )
                                            }
                                        }

                                        Surface(
                                            onClick = {
                                                SoundEffectEngine.playMascotUnlockFanfare(profile.equippedMascotId)
                                            },
                                            shape = RoundedCornerShape(10.dp),
                                            color = palette.amberSoft,
                                            border = BorderStroke(1.dp, palette.amber.copy(alpha = 0.4f)),
                                            modifier = Modifier
                                                .weight(1f)
                                                .testTag("setting_preview_fanfare")
                                        ) {
                                            Row(
                                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 7.dp),
                                                verticalAlignment = Alignment.CenterVertically,
                                                horizontalArrangement = Arrangement.Center
                                            ) {
                                                Icon(
                                                    imageVector = Icons.Rounded.AutoAwesome,
                                                    contentDescription = null,
                                                    tint = palette.amberDeep,
                                                    modifier = Modifier.size(14.dp)
                                                )
                                                Spacer(Modifier.width(4.dp))
                                                Text(
                                                    text = "Test Fanfare",
                                                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                                    color = palette.amberDeep,
                                                    maxLines = 1
                                                )
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }

                // 2B. GAMEPLAY & TACTILE PREFERENCES
                item {
                    Text(
                        text = "Gameplay & Feel",
                        style = MaterialTheme.typography.titleLarge.copy(
                            fontFamily = NunitoFontFamily,
                            fontWeight = FontWeight.ExtraBold
                        ),
                        color = MaterialTheme.colorScheme.onBackground,
                        modifier = Modifier.padding(top = 4.dp, start = 2.dp)
                    )
                }

                item {
                    CleanCard(contentPadding = PaddingValues(0.dp)) {
                        SettingsSwitchRow(
                            icon = Icons.Rounded.AutoMode,
                            title = "Auto-Submit Answers",
                            subtitle = "Advance when digits match",
                            checked = profile.autoSubmitEnabled,
                            onCheckedChange = onToggleAutoSubmit,
                            testTag = "setting_auto_submit"
                        )
                        HorizontalDivider(color = palette.border, modifier = Modifier.padding(horizontal = 16.dp))
                        SettingsSwitchRow(
                            icon = Icons.Rounded.Vibration,
                            title = "Haptic Feedback",
                            subtitle = "Tactile keypad taps",
                            checked = profile.hapticsEnabled,
                            onCheckedChange = onToggleHaptics,
                            testTag = "setting_haptics"
                        )
                    }
                }

                // 2B. DAILY GOAL, REMINDERS & GUIDED TOUR
                item {
                    Text(
                        text = "Daily Habit & Reminders",
                        style = MaterialTheme.typography.titleLarge.copy(
                            fontFamily = NunitoFontFamily,
                            fontWeight = FontWeight.ExtraBold
                        ),
                        color = MaterialTheme.colorScheme.onBackground,
                        modifier = Modifier.padding(top = 4.dp, start = 2.dp)
                    )
                }

                item {
                    val goalOptions = listOf(5, 10, 15, 25)
                    val timePresets = listOf(
                        Triple("7:30 AM", 7, 30),
                        Triple("5:00 PM", 17, 0),
                        Triple("8:00 PM", 20, 0)
                    )

                    CleanCard(contentPadding = PaddingValues(0.dp)) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 16.dp, vertical = 14.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.LocalFireDepartment,
                                        contentDescription = null,
                                        tint = palette.amber,
                                        modifier = Modifier.size(20.dp)
                                    )
                                    Column {
                                        Text(
                                            text = "Daily Speed Goal",
                                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                            color = MaterialTheme.colorScheme.onSurface
                                        )
                                        Text(
                                            text = "${GameCatalog.dailyGoalSolvedTarget(profile.dailyGoalMinutes)} problems / day",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                }
                            }

                            SegmentedControl(
                                options = goalOptions,
                                selected = if (profile.dailyGoalMinutes in goalOptions) profile.dailyGoalMinutes else 10,
                                labelFor = { "${it}m" },
                                tagFor = { "setting_goal_$it" },
                                onSelect = { mins ->
                                    SoundEffectEngine.playTap()
                                    onUpdateDailyGoalMinutes(mins)
                                }
                            )
                        }

                        HorizontalDivider(color = palette.border, modifier = Modifier.padding(horizontal = 16.dp))

                        SettingsSwitchRow(
                            icon = Icons.Rounded.NotificationsActive,
                            title = "Daily Streak Reminder",
                            subtitle = if (profile.reminderEnabled) {
                                "Daily at ${DailyReminderScheduler.formatTimeLabel(profile.reminderHour, profile.reminderMinute)}"
                            } else {
                                "Daily streak ping"
                            },
                            checked = profile.reminderEnabled,
                            onCheckedChange = { wantEnable ->
                                SoundEffectEngine.playTap()
                                if (wantEnable) {
                                    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                                        val granted = ContextCompat.checkSelfPermission(
                                            context,
                                            Manifest.permission.POST_NOTIFICATIONS
                                        ) == PackageManager.PERMISSION_GRANTED
                                        if (granted) {
                                            DailyReminderScheduler.scheduleDailyReminder(
                                                context,
                                                profile.reminderHour,
                                                profile.reminderMinute
                                            )
                                            onUpdateReminderSettings(true, profile.reminderHour, profile.reminderMinute)
                                            reminderNotice = null
                                        } else {
                                            notificationPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                                        }
                                    } else {
                                        DailyReminderScheduler.scheduleDailyReminder(
                                            context,
                                            profile.reminderHour,
                                            profile.reminderMinute
                                        )
                                        onUpdateReminderSettings(true, profile.reminderHour, profile.reminderMinute)
                                        reminderNotice = null
                                    }
                                } else {
                                    DailyReminderScheduler.cancelDailyReminder(context)
                                    onUpdateReminderSettings(false, profile.reminderHour, profile.reminderMinute)
                                    reminderNotice = null
                                }
                            },
                            testTag = "setting_daily_reminder"
                        )

                        AnimatedVisibility(visible = profile.reminderEnabled) {
                            val isCustomTime = timePresets.none {
                                it.second == profile.reminderHour && it.third == profile.reminderMinute
                            }
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(start = 16.dp, end = 16.dp, bottom = 14.dp),
                                horizontalArrangement = Arrangement.spacedBy(7.dp)
                            ) {
                                timePresets.forEach { (label, hr, min) ->
                                    val isSel = profile.reminderHour == hr && profile.reminderMinute == min
                                    Surface(
                                        onClick = {
                                            SoundEffectEngine.playTap()
                                            DailyReminderScheduler.scheduleDailyReminder(context, hr, min)
                                            onUpdateReminderSettings(true, hr, min)
                                        },
                                        shape = RoundedCornerShape(11.dp),
                                        color = if (isSel) palette.emeraldSoft else palette.subtleSurface,
                                        border = BorderStroke(
                                            if (isSel) 1.4.dp else 1.dp,
                                            if (isSel) palette.emerald else palette.border
                                        ),
                                        modifier = Modifier
                                            .weight(1f)
                                            .testTag("setting_time_${hr}_$min")
                                    ) {
                                        Text(
                                            text = label,
                                            color = if (isSel) palette.emeraldDeep else MaterialTheme.colorScheme.onSurfaceVariant,
                                            style = MaterialTheme.typography.labelSmall.copy(
                                                fontFamily = JetBrainsMonoFontFamily,
                                                fontWeight = FontWeight.ExtraBold,
                                                fontSize = 10.sp
                                            ),
                                            textAlign = TextAlign.Center,
                                            maxLines = 1,
                                            modifier = Modifier.padding(vertical = 8.dp, horizontal = 2.dp)
                                        )
                                    }
                                }

                                Surface(
                                    onClick = {
                                        SoundEffectEngine.playTap()
                                        TimePickerDialog(
                                            context,
                                            { _, pickedHour, pickedMinute ->
                                                DailyReminderScheduler.scheduleDailyReminder(context, pickedHour, pickedMinute)
                                                onUpdateReminderSettings(true, pickedHour, pickedMinute)
                                            },
                                            profile.reminderHour,
                                            profile.reminderMinute,
                                            DateFormat.is24HourFormat(context)
                                        ).show()
                                    },
                                    shape = RoundedCornerShape(11.dp),
                                    color = if (isCustomTime) palette.emeraldSoft else palette.subtleSurface,
                                    border = BorderStroke(
                                        if (isCustomTime) 1.4.dp else 1.dp,
                                        if (isCustomTime) palette.emerald else palette.border
                                    ),
                                    modifier = Modifier
                                        .weight(1f)
                                        .testTag("setting_time_custom")
                                ) {
                                    Text(
                                        text = if (isCustomTime) {
                                            DailyReminderScheduler.formatTimeLabel(profile.reminderHour, profile.reminderMinute)
                                        } else {
                                            "Custom"
                                        },
                                        color = if (isCustomTime) palette.emeraldDeep else MaterialTheme.colorScheme.onSurfaceVariant,
                                        style = MaterialTheme.typography.labelSmall.copy(
                                            fontFamily = JetBrainsMonoFontFamily,
                                            fontWeight = FontWeight.ExtraBold,
                                            fontSize = 10.sp
                                        ),
                                        textAlign = TextAlign.Center,
                                        maxLines = 1,
                                        modifier = Modifier.padding(vertical = 8.dp, horizontal = 2.dp)
                                    )
                                }
                            }
                        }

                        if (reminderNotice != null) {
                            Text(
                                text = reminderNotice!!,
                                style = MaterialTheme.typography.labelSmall,
                                color = palette.skyDeep,
                                modifier = Modifier.padding(start = 16.dp, end = 16.dp, bottom = 12.dp)
                            )
                        }

                        HorizontalDivider(color = palette.border, modifier = Modifier.padding(horizontal = 16.dp))

                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable {
                                    SoundEffectEngine.playTap()
                                    onStartAppTour()
                                }
                                .padding(horizontal = 16.dp, vertical = 14.dp)
                                .testTag("setting_app_tour"),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(12.dp),
                                modifier = Modifier.weight(1f)
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.AutoAwesome,
                                    contentDescription = null,
                                    tint = palette.sky,
                                    modifier = Modifier.size(20.dp)
                                )
                                Column {
                                    Text(
                                        text = "App Walkthrough",
                                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                        color = MaterialTheme.colorScheme.onSurface
                                    )
                                    Text(
                                        text = "Quick tour of all 5 tabs",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                            Surface(shape = RoundedCornerShape(9.dp), color = palette.skySoft) {
                                Text(
                                    text = "Tour",
                                    color = palette.skyDeep,
                                    style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.ExtraBold),
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                                )
                            }
                        }

                        HorizontalDivider(color = palette.border, modifier = Modifier.padding(horizontal = 16.dp))

                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable {
                                    SoundEffectEngine.playTap()
                                    onReplayGuidedTour()
                                }
                                .padding(horizontal = 16.dp, vertical = 14.dp)
                                .testTag("setting_replay_tour"),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(12.dp),
                                modifier = Modifier.weight(1f)
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Tune,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                    modifier = Modifier.size(20.dp)
                                )
                                Column {
                                    Text(
                                        text = "Redo Initial Setup",
                                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                        color = MaterialTheme.colorScheme.onSurface
                                    )
                                    Text(
                                        text = "Goal, reminder & speed check",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                            Surface(shape = RoundedCornerShape(9.dp), color = palette.subtleSurface) {
                                Text(
                                    text = "Redo",
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.ExtraBold),
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                                )
                            }
                        }
                    }
                }

                // 3. REDEEM CODE
                item {
                    Text(
                        text = "Redeem Code",
                        style = MaterialTheme.typography.titleLarge.copy(
                            fontFamily = NunitoFontFamily,
                            fontWeight = FontWeight.ExtraBold
                        ),
                        color = MaterialTheme.colorScheme.onBackground,
                        modifier = Modifier.padding(top = 4.dp, start = 2.dp)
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
                                    text = "Bonus & Promo Codes",
                                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                Text(
                                    text = "Enter a coin code",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }

                        Spacer(Modifier.height(12.dp))

                        val submitCode = {
                            val trimmed = codeDraft.trim()
                            if (trimmed.isNotEmpty()) {
                                focusManager.clearFocus()
                                keyboardController?.hide()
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
                                horizontalPadding = 12.dp,
                                onClick = submitCode,
                                testTag = "redeem_code_button",
                                modifier = Modifier.width(108.dp)
                            )
                        }
                    }
                }

                // 4. CREATOR SIGNATURE FOOTER AT THE VERY BOTTOM
                item {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = 18.dp, bottom = 12.dp)
                            .testTag("creator_footer"),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Text(
                            text = buildAnnotatedString {
                                append("Crafted with ")
                                withStyle(SpanStyle(color = palette.coral)) {
                                    append("❤️")
                                }
                                append(" by ")
                                withStyle(
                                    SpanStyle(
                                        color = MaterialTheme.colorScheme.onBackground,
                                        fontWeight = FontWeight.ExtraBold
                                    )
                                ) {
                                    append("Navya")
                                }
                            },
                            style = MaterialTheme.typography.bodyMedium.copy(
                                fontFamily = NunitoFontFamily,
                                fontWeight = FontWeight.SemiBold
                            ),
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            textAlign = TextAlign.Center
                        )
                        Text(
                            text = "Potato v${BuildConfig.VERSION_NAME} · 100% Offline",
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontFamily = JetBrainsMonoFontFamily
                            ),
                            color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.75f),
                            textAlign = TextAlign.Center
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun SurfaceThemeTile(
    preset: SurfaceThemePreset,
    selected: Boolean,
    accentColor: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        onClick = onClick,
        modifier = modifier.testTag("surface_theme_${preset.id}"),
        shape = RoundedCornerShape(16.dp),
        color = preset.background,
        border = BorderStroke(
            width = if (selected) 2.2.dp else 1.2.dp,
            color = if (selected) accentColor else preset.border
        )
    ) {
        Column(modifier = Modifier.padding(10.dp)) {
            Surface(
                shape = RoundedCornerShape(9.dp),
                color = preset.surface,
                border = BorderStroke(1.dp, preset.border),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(34.dp)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(horizontal = 7.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
                        Box(
                            modifier = Modifier
                                .width(26.dp)
                                .height(4.dp)
                                .clip(RoundedCornerShape(2.dp))
                                .background(preset.onSurface.copy(alpha = 0.85f))
                        )
                        Box(
                            modifier = Modifier
                                .width(18.dp)
                                .height(3.dp)
                                .clip(RoundedCornerShape(2.dp))
                                .background(preset.onSurfaceVariant.copy(alpha = 0.65f))
                        )
                    }
                    Box(
                        modifier = Modifier
                            .size(16.dp)
                            .clip(CircleShape)
                            .background(if (selected) accentColor else preset.subtleSurface),
                        contentAlignment = Alignment.Center
                    ) {
                        if (selected) {
                            val checkLuma = 0.299f * accentColor.red + 0.587f * accentColor.green + 0.114f * accentColor.blue
                            Icon(
                                imageVector = Icons.Rounded.Check,
                                contentDescription = "Selected",
                                tint = if (checkLuma > 0.56f) Color(0xFF0A1220) else Color.White,
                                modifier = Modifier.size(11.dp)
                            )
                        }
                    }
                }
            }
            Spacer(Modifier.height(7.dp))
            Text(
                text = preset.label,
                style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.ExtraBold),
                color = preset.onBackground,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                text = preset.subtitle,
                style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
                color = preset.onSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
private fun SettingsSwitchRow(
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
            .padding(horizontal = 16.dp, vertical = 13.dp),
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
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                    color = MaterialTheme.colorScheme.onSurface
                )
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
        Spacer(Modifier.width(8.dp))
        Switch(
            checked = checked,
            onCheckedChange = onCheckedChange,
            modifier = Modifier.testTag(testTag)
        )
    }
}
