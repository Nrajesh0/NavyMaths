package com.example.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Backspace
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.LocalFireDepartment
import androidx.compose.material.icons.rounded.MonetizationOn
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.material3.ripple
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.ui.theme.LocalNumSparkPalette
import com.example.ui.theme.NunitoFontFamily
import kotlin.math.sin
import kotlin.random.Random

/**
 * Clean 2026 minimalist elevated surface card with crisp hairline border and zero visual clutter.
 */
@Composable
fun CleanCard(
    modifier: Modifier = Modifier,
    containerColor: Color = MaterialTheme.colorScheme.surface,
    borderColor: Color = LocalNumSparkPalette.current.border,
    cornerRadius: Dp = 22.dp,
    contentPadding: PaddingValues = PaddingValues(18.dp),
    onClick: (() -> Unit)? = null,
    content: @Composable ColumnScope.() -> Unit
) {
    val palette = LocalNumSparkPalette.current
    val shape = RoundedCornerShape(cornerRadius)
    Surface(
        modifier = modifier
            .clip(shape)
            .then(
                if (onClick != null) {
                    Modifier.clickable(
                        interactionSource = remember { MutableInteractionSource() },
                        indication = ripple(),
                        onClick = onClick
                    )
                } else Modifier
            ),
        shape = shape,
        color = containerColor,
        border = BorderStroke(1.dp, borderColor.copy(alpha = if (palette.isDark) 0.9f else 0.72f)),
        shadowElevation = if (palette.isDark) 0.dp else 1.5.dp
    ) {
        Column(modifier = Modifier.padding(contentPadding), content = content)
    }
}

/**
 * Modern Duolingo/Brilliant-inspired chunky 3D-lip pressable CTA button.
 */
@Composable
fun ChunkyButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    containerColor: Color = LocalNumSparkPalette.current.emerald,
    lipColor: Color = LocalNumSparkPalette.current.accentLip,
    contentColor: Color = Color.Unspecified,
    leadingIcon: ImageVector? = null,
    enabled: Boolean = true,
    height: Dp = 52.dp,
    horizontalPadding: Dp = if (height <= 42.dp) 10.dp else 16.dp,
    testTag: String = ""
) {
    val palette = LocalNumSparkPalette.current
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()
    val haptic = LocalHapticFeedback.current
    val lipHeight = if (height <= 42.dp) 3.dp else 4.dp
    val pressOffsetState = animateDpAsState(
        targetValue = if (isPressed && enabled) lipHeight else 0.dp,
        animationSpec = spring(stiffness = Spring.StiffnessHigh),
        label = "chunky_press"
    )

    // Keep 3D button lips richly shaded in dark themes even if a caller passes a *Deep text token.
    val resolvedLip = if (palette.isDark && lipColor != palette.border && lipColor != palette.accentLip && lipColor != palette.successLip && lipColor != palette.amberLip && lipColor != palette.coralLip) {
        palette.lipColorFor(containerColor)
    } else {
        lipColor
    }
    val resolvedContentColor = if (contentColor == Color.Unspecified) {
        palette.contentColorFor(containerColor)
    } else {
        contentColor
    }

    val activeFill = if (enabled) containerColor else containerColor.copy(alpha = 0.35f)
    val activeLip = if (enabled) resolvedLip else resolvedLip.copy(alpha = 0.25f)
    val corner = if (height <= 42.dp) 13.dp else 16.dp
    val labelSize = if (height <= 42.dp) 13.5.sp else 15.5.sp
    val iconSize = if (height <= 42.dp) 17.dp else 20.dp

    Box(
        modifier = modifier
            .height(height + lipHeight)
            .minimumInteractiveComponentSize()
            .then(if (testTag.isNotEmpty()) Modifier.testTag(testTag) else Modifier)
            .clickable(
                interactionSource = interactionSource,
                indication = null,
                enabled = enabled,
                onClick = {
                    haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                    onClick()
                }
            )
    ) {
        Box(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .fillMaxWidth()
                .height(height)
                .clip(RoundedCornerShape(corner))
                .background(activeLip)
        )
        Box(
            modifier = Modifier
                .align(Alignment.TopCenter)
                .graphicsLayer { translationY = pressOffsetState.value.toPx() }
                .fillMaxWidth()
                .height(height)
                .clip(RoundedCornerShape(corner))
                .background(activeFill)
                .padding(horizontal = horizontalPadding),
            contentAlignment = Alignment.Center
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.Center
            ) {
                if (leadingIcon != null) {
                    Icon(
                        imageVector = leadingIcon,
                        contentDescription = null,
                        tint = resolvedContentColor,
                        modifier = Modifier.size(iconSize)
                    )
                    Spacer(Modifier.width(5.dp))
                }
                Text(
                    text = text,
                    color = resolvedContentColor,
                    maxLines = 1,
                    softWrap = false,
                    overflow = TextOverflow.Ellipsis,
                    style = MaterialTheme.typography.titleMedium.copy(
                        fontFamily = NunitoFontFamily,
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = labelSize
                    )
                )
            }
        }
    }
}

/**
 * Clean 2026 iOS/Linear-inspired segmented pill bar.
 */
@Composable
fun <T> SegmentedControl(
    options: List<T>,
    selected: T,
    labelFor: (T) -> String,
    tagFor: (T) -> String = { "" },
    onSelect: (T) -> Unit,
    modifier: Modifier = Modifier
) {
    val palette = LocalNumSparkPalette.current
    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(13.dp),
        color = palette.subtleSurface.copy(alpha = if (palette.isDark) 0.85f else 0.78f),
        border = BorderStroke(1.dp, palette.border.copy(alpha = if (palette.isDark) 0.6f else 0.45f))
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(3.5.dp),
            horizontalArrangement = Arrangement.spacedBy(3.5.dp)
        ) {
            options.forEach { option ->
                val isSelected = option == selected
                val bg by animateColorAsState(
                    targetValue = if (isSelected) MaterialTheme.colorScheme.surface else Color.Transparent,
                    animationSpec = tween(160),
                    label = "seg_bg"
                )
                val textColor by animateColorAsState(
                    targetValue = if (isSelected) MaterialTheme.colorScheme.onSurface
                    else MaterialTheme.colorScheme.onSurfaceVariant,
                    animationSpec = tween(160),
                    label = "seg_text"
                )
                val tag = tagFor(option)
                Surface(
                    onClick = { onSelect(option) },
                    modifier = Modifier
                        .weight(1f)
                        .height(35.dp)
                        .then(if (tag.isNotEmpty()) Modifier.testTag(tag) else Modifier),
                    shape = RoundedCornerShape(10.dp),
                    color = bg,
                    border = if (isSelected) BorderStroke(1.dp, palette.border.copy(alpha = if (palette.isDark) 0.85f else 0.65f)) else null,
                    shadowElevation = if (isSelected && !palette.isDark) 1.5.dp else 0.dp
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Text(
                            text = labelFor(option),
                            color = textColor,
                            maxLines = 1,
                            softWrap = false,
                            overflow = TextOverflow.Ellipsis,
                            style = MaterialTheme.typography.labelLarge.copy(
                                fontWeight = if (isSelected) FontWeight.ExtraBold else FontWeight.SemiBold,
                                fontSize = 13.sp
                            )
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun StreakChip(streak: Int, modifier: Modifier = Modifier) {
    val palette = LocalNumSparkPalette.current
    Surface(
        modifier = modifier.height(36.dp),
        shape = RoundedCornerShape(50),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, palette.border.copy(alpha = if (palette.isDark) 0.9f else 0.75f)),
        shadowElevation = if (palette.isDark) 0.dp else 1.dp
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = Icons.Rounded.LocalFireDepartment,
                contentDescription = "Daily streak",
                tint = palette.amber,
                modifier = Modifier.size(16.dp)
            )
            Spacer(Modifier.width(4.dp))
            Text(
                text = "$streak",
                color = MaterialTheme.colorScheme.onSurface,
                maxLines = 1,
                softWrap = false,
                style = MaterialTheme.typography.labelLarge.copy(
                    fontFamily = JetBrainsMonoFontFamily,
                    fontWeight = FontWeight.ExtraBold,
                    fontSize = 13.sp
                )
            )
        }
    }
}

@Composable
fun CoinsChip(coins: Int, modifier: Modifier = Modifier) {
    val palette = LocalNumSparkPalette.current
    Surface(
        modifier = modifier.height(36.dp),
        shape = RoundedCornerShape(50),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, palette.border.copy(alpha = if (palette.isDark) 0.9f else 0.75f)),
        shadowElevation = if (palette.isDark) 0.dp else 1.dp
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = Icons.Rounded.MonetizationOn,
                contentDescription = "Spark coins",
                tint = palette.amber,
                modifier = Modifier.size(16.dp)
            )
            Spacer(Modifier.width(4.dp))
            Text(
                text = "$coins",
                color = MaterialTheme.colorScheme.onSurface,
                maxLines = 1,
                softWrap = false,
                style = MaterialTheme.typography.labelLarge.copy(
                    fontFamily = JetBrainsMonoFontFamily,
                    fontWeight = FontWeight.ExtraBold,
                    fontSize = 13.sp
                )
            )
        }
    }
}

@Composable
fun SettingsGearButton(
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val palette = LocalNumSparkPalette.current
    Box(
        modifier = modifier
            .minimumInteractiveComponentSize()
            .testTag("open_settings_button")
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null,
                onClick = onClick
            ),
        contentAlignment = Alignment.Center
    ) {
        Surface(
            shape = CircleShape,
            color = MaterialTheme.colorScheme.surface,
            border = BorderStroke(1.dp, palette.border.copy(alpha = if (palette.isDark) 0.9f else 0.75f)),
            shadowElevation = if (palette.isDark) 0.dp else 1.dp,
            modifier = Modifier.size(36.dp)
        ) {
            Box(contentAlignment = Alignment.Center) {
                Icon(
                    imageVector = Icons.Rounded.Settings,
                    contentDescription = "Settings",
                    tint = MaterialTheme.colorScheme.onSurface,
                    modifier = Modifier.size(18.dp)
                )
            }
        }
    }
}

private data class ConfettiBit(
    val startX: Float,
    val speedY: Float,
    val drift: Float,
    val sizeDp: Float,
    val spin: Float,
    val color: Color,
    val circle: Boolean
)

@Composable
fun ConfettiBurstOverlay(
    triggerKey: Int,
    modifier: Modifier = Modifier
) {
    val palette = LocalNumSparkPalette.current
    val colors = remember(palette) {
        listOf(palette.emerald, palette.sky, palette.amber, palette.indigo, palette.coral)
    }
    val pieces = remember(triggerKey) {
        val rng = Random(triggerKey * 733 + 17)
        List(44) {
            ConfettiBit(
                startX = rng.nextFloat(),
                speedY = 0.65f + rng.nextFloat() * 0.85f,
                drift = (rng.nextFloat() - 0.5f) * 0.22f,
                sizeDp = 6f + rng.nextFloat() * 6f,
                spin = (rng.nextFloat() - 0.5f) * 480f,
                color = colors[rng.nextInt(colors.size)],
                circle = rng.nextBoolean()
            )
        }
    }
    val progress = remember(triggerKey) { Animatable(0f) }
    var active by remember(triggerKey) { mutableStateOf(triggerKey > 0) }

    LaunchedEffect(triggerKey) {
        if (triggerKey > 0) {
            active = true
            progress.snapTo(0f)
            progress.animateTo(1f, tween(2400, easing = LinearEasing))
            active = false
        }
    }

    if (active) {
        Canvas(modifier = modifier.fillMaxSize()) {
            val t = progress.value
            if (t >= 1f) return@Canvas
            val alpha = if (t > 0.72f) ((1f - t) / 0.28f).coerceIn(0f, 1f) else 1f
            pieces.forEach { p ->
                val x = (p.startX + sin(t * 5.5 + p.startX * 9.0).toFloat() * 0.035f + p.drift * t) * size.width
                val y = (-0.06f + t * 1.22f * p.speedY) * size.height
                val px = p.sizeDp * density
                if (y in -30f..(size.height + 30f)) {
                    if (p.circle) {
                        drawCircle(p.color.copy(alpha = alpha), px * 0.42f, Offset(x, y))
                    } else {
                        rotate(p.spin * t, Offset(x, y)) {
                            drawRect(
                                color = p.color.copy(alpha = alpha),
                                topLeft = Offset(x - px * 0.45f, y - px * 0.28f),
                                size = Size(px * 0.9f, px * 0.56f)
                            )
                        }
                    }
                }
            }
        }
    }
}

/**
 * Ultra-crisp 2026 tactile keypad: clean rounded white keys with subtle physical 3dp bottom lip.
 */
@Composable
fun CleanSpeedNumpad(
    onDigit: (String) -> Unit,
    onBackspace: () -> Unit,
    onClear: () -> Unit,
    onSubmit: () -> Unit,
    autoSubmitEnabled: Boolean,
    hapticsEnabled: Boolean,
    modifier: Modifier = Modifier
) {
    val palette = LocalNumSparkPalette.current
    val haptic = LocalHapticFeedback.current

    fun buzz() {
        if (hapticsEnabled) haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
    }

    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(24.dp),
        color = palette.subtleSurface
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(10.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            val rows = listOf(
                listOf("1", "2", "3"),
                listOf("4", "5", "6"),
                listOf("7", "8", "9")
            )
            rows.forEach { row ->
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    row.forEach { d ->
                        CleanKey(
                            label = d,
                            modifier = Modifier
                                .weight(1f)
                                .testTag("numpad_$d"),
                            onClick = {
                                buzz()
                                onDigit(d)
                            }
                        )
                    }
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                CleanKey(
                    label = "C",
                    containerColor = palette.coralSoft,
                    lipColor = palette.coral.copy(alpha = 0.25f),
                    contentColor = palette.coral,
                    modifier = Modifier
                        .weight(1f)
                        .testTag("numpad_clear"),
                    onClick = {
                        buzz()
                        onClear()
                    }
                )
                CleanKey(
                    label = "0",
                    modifier = Modifier
                        .weight(1f)
                        .testTag("numpad_0"),
                    onClick = {
                        buzz()
                        onDigit("0")
                    }
                )
                if (autoSubmitEnabled) {
                    CleanIconKey(
                        icon = Icons.AutoMirrored.Rounded.Backspace,
                        contentDescription = stringResource(R.string.cd_backspace),
                        containerColor = MaterialTheme.colorScheme.surface,
                        lipColor = palette.keyShadow,
                        contentColor = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier
                            .weight(1f)
                            .testTag("numpad_backspace"),
                        onClick = {
                            buzz()
                            onBackspace()
                        }
                    )
                } else {
                    CleanIconKey(
                        icon = Icons.Rounded.Check,
                        contentDescription = stringResource(R.string.cd_submit),
                        containerColor = palette.emerald,
                        lipColor = palette.accentLip,
                        contentColor = palette.onAccent,
                        modifier = Modifier
                            .weight(1f)
                            .testTag("numpad_submit"),
                        onClick = {
                            buzz()
                            onSubmit()
                        }
                    )
                }
            }

            if (!autoSubmitEnabled) {
                CleanIconKey(
                    icon = Icons.AutoMirrored.Rounded.Backspace,
                    contentDescription = stringResource(R.string.cd_backspace),
                    containerColor = MaterialTheme.colorScheme.surface,
                    lipColor = palette.keyShadow,
                    contentColor = MaterialTheme.colorScheme.onSurfaceVariant,
                    height = 46.dp,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("numpad_backspace"),
                    onClick = {
                        buzz()
                        onBackspace()
                    }
                )
            }
        }
    }
}

@Composable
private fun CleanKey(
    label: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    containerColor: Color = MaterialTheme.colorScheme.surface,
    lipColor: Color = LocalNumSparkPalette.current.keyShadow,
    contentColor: Color = MaterialTheme.colorScheme.onSurface,
    height: Dp = 54.dp
) {
    val interactionSource = remember { MutableInteractionSource() }
    val pressed by interactionSource.collectIsPressedAsState()
    val lip = 3.dp
    val offsetYState = animateDpAsState(
        targetValue = if (pressed) lip else 0.dp,
        animationSpec = spring(stiffness = Spring.StiffnessHigh),
        label = "clean_key_y"
    )
    val scaleState = animateFloatAsState(
        targetValue = if (pressed) 0.97f else 1f,
        animationSpec = spring(stiffness = Spring.StiffnessHigh),
        label = "clean_key_scale"
    )

    Box(
        modifier = modifier
            .height(height + lip)
            .graphicsLayer {
                val s = scaleState.value
                scaleX = s
                scaleY = s
            }
            .clickable(interactionSource = interactionSource, indication = null, onClick = onClick)
    ) {
        Box(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .fillMaxWidth()
                .height(height)
                .clip(RoundedCornerShape(14.dp))
                .background(lipColor)
        )
        Box(
            modifier = Modifier
                .align(Alignment.TopCenter)
                .graphicsLayer { translationY = offsetYState.value.toPx() }
                .fillMaxWidth()
                .height(height)
                .clip(RoundedCornerShape(14.dp))
                .background(containerColor),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = label,
                color = contentColor,
                style = MaterialTheme.typography.headlineMedium.copy(
                    fontFamily = JetBrainsMonoFontFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = 23.sp
                )
            )
        }
    }
}

@Composable
private fun CleanIconKey(
    icon: ImageVector,
    contentDescription: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    containerColor: Color,
    lipColor: Color,
    contentColor: Color,
    height: Dp = 54.dp
) {
    val interactionSource = remember { MutableInteractionSource() }
    val pressed by interactionSource.collectIsPressedAsState()
    val lip = 3.dp
    val offsetYState = animateDpAsState(
        targetValue = if (pressed) lip else 0.dp,
        animationSpec = spring(stiffness = Spring.StiffnessHigh),
        label = "clean_icon_y"
    )

    Box(
        modifier = modifier
            .height(height + lip)
            .clickable(interactionSource = interactionSource, indication = null, onClick = onClick)
    ) {
        Box(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .fillMaxWidth()
                .height(height)
                .clip(RoundedCornerShape(14.dp))
                .background(lipColor)
        )
        Box(
            modifier = Modifier
                .align(Alignment.TopCenter)
                .graphicsLayer { translationY = offsetYState.value.toPx() }
                .fillMaxWidth()
                .height(height)
                .clip(RoundedCornerShape(14.dp))
                .background(containerColor),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = icon,
                contentDescription = contentDescription,
                tint = contentColor,
                modifier = Modifier.size(24.dp)
            )
        }
    }
}
