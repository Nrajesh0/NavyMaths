package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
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
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material.icons.rounded.StarOutline
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.audio.SoundEffectEngine
import com.example.ui.theme.BricolageFontFamily
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.ui.theme.LocalNumSparkPalette

data class ResultMetric(
    val label: String,
    val value: String,
    val accentColor: Color? = null
)

data class ResultRewardPill(
    val text: String,
    val icon: ImageVector,
    val tint: Color
)

/**
 * Unified, minimal 2026 Obsidian & Spatial Bento end-screen layout used across every mode
 * (Quests, Sprints, Exam Blitz, 3-Min Warm-Up, Memory Vault, Arcade Games, Bot & Split Duels).
 *
 * Keeps visual hierarchy calm and scannable:
 * - 1 signature Obsidian hero card (header + focal score/scoreboard + inline rewards + telemetry strip)
 * - Optional quiet supporting drawer/card (never duplicating hero metrics)
 * - Pinned 1-row footer inside navigationBarsPadding() so buttons are never clipped or stacked
 */
@Composable
fun UnifiedResultSummaryScaffold(
    kicker: String,
    headline: String,
    heroGlow: Color,
    metrics: List<ResultMetric>,
    primaryActionLabel: String,
    primaryActionColor: Color,
    primaryActionContentColor: Color,
    onPrimaryAction: () -> Unit,
    secondaryActionLabel: String,
    onSecondaryAction: () -> Unit,
    modifier: Modifier = Modifier,
    heroValue: String = "",
    heroValueLabel: String = "SCORE",
    subtitle: String? = null,
    starsEarned: Int? = null,
    bannerText: String? = null,
    bannerColor: Color? = null,
    rewards: List<ResultRewardPill> = emptyList(),
    leadingBadge: (@Composable () -> Unit)? = null,
    heroCenterOverride: (@Composable ColumnScope.() -> Unit)? = null,
    supportingContent: (@Composable ColumnScope.() -> Unit)? = null,
    primaryActionIcon: ImageVector? = null,
    primaryActionTag: String = "summary_primary_action",
    secondaryActionTag: String = "summary_secondary_action",
    onShare: (() -> Unit)? = null,
    shareTag: String = "summary_share_button",
    showConfetti: Boolean = false,
    confettiKey: Int = 1
) {
    val palette = LocalNumSparkPalette.current

    AtmosphericScreenCanvas(modifier = modifier, auraColor = heroGlow) {
        Box(modifier = Modifier.fillMaxSize()) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .widthIn(max = 540.dp)
                    .align(Alignment.Center)
                    .navigationBarsPadding()
            ) {
                // Scrollable Body (centered vertically when content fits comfortably)
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth()
                        .verticalScroll(rememberScrollState())
                        .padding(horizontal = 18.dp, vertical = 16.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp, Alignment.CenterVertically),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    // 1. SIGNATURE OBSIDIAN RESULT HERO
                    ObsidianHeroCard(
                        glowColor = heroGlow,
                        cornerRadius = 28.dp,
                        contentPadding = PaddingValues(22.dp)
                    ) {
                        Column(
                            modifier = Modifier.fillMaxWidth(),
                            verticalArrangement = Arrangement.spacedBy(16.dp)
                        ) {
                            // Header Row: Optional Mascot/Icon Pod + Kicker + Headline + Stars
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                if (leadingBadge != null) {
                                    Box(
                                        modifier = Modifier
                                            .size(60.dp)
                                            .clip(RoundedCornerShape(18.dp))
                                            .background(palette.heroSurfaceElevated)
                                            .drawWithCache {
                                                val glowBrush = Brush.radialGradient(
                                                    colors = listOf(heroGlow.copy(alpha = 0.34f), Color.Transparent)
                                                )
                                                onDrawBehind {
                                                    drawCircle(brush = glowBrush)
                                                }
                                            },
                                        contentAlignment = Alignment.Center
                                    ) {
                                        leadingBadge()
                                    }
                                    Spacer(Modifier.width(14.dp))
                                }

                                Column(
                                    modifier = Modifier.weight(1f),
                                    verticalArrangement = Arrangement.spacedBy(2.dp)
                                ) {
                                    Text(
                                        text = kicker.uppercase(),
                                        style = MaterialTheme.typography.labelSmall.copy(
                                            fontFamily = JetBrainsMonoFontFamily,
                                            letterSpacing = 0.8.sp,
                                            fontWeight = FontWeight.Bold
                                        ),
                                        color = palette.heroAccent,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    Text(
                                        text = headline,
                                        style = MaterialTheme.typography.headlineMedium.copy(
                                            fontFamily = BricolageFontFamily,
                                            fontWeight = FontWeight.Bold
                                        ),
                                        color = palette.heroInk,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    if (!subtitle.isNullOrBlank()) {
                                        Text(
                                            text = subtitle,
                                            style = MaterialTheme.typography.bodySmall,
                                            color = palette.heroMutedInk,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    }
                                }

                                if (starsEarned != null) {
                                    Spacer(Modifier.width(8.dp))
                                    Row(horizontalArrangement = Arrangement.spacedBy(2.dp)) {
                                        for (s in 1..3) {
                                            Icon(
                                                imageVector = if (s <= starsEarned) Icons.Rounded.Star else Icons.Rounded.StarOutline,
                                                contentDescription = if (s <= starsEarned) "Star $s earned" else "Star $s empty",
                                                tint = if (s <= starsEarned) palette.amber else Color.White.copy(alpha = 0.22f),
                                                modifier = Modifier.size(20.dp)
                                            )
                                        }
                                    }
                                }
                            }

                            // Focal Metric OR Custom Center Scoreboard (for Duels)
                            if (heroCenterOverride != null) {
                                heroCenterOverride()
                            } else {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.Bottom
                                ) {
                                    Column {
                                        Text(
                                            text = heroValueLabel.uppercase(),
                                            style = MaterialTheme.typography.labelSmall.copy(
                                                fontFamily = JetBrainsMonoFontFamily,
                                                letterSpacing = 0.8.sp
                                            ),
                                            color = palette.heroMutedInk
                                        )
                                        Text(
                                            text = heroValue,
                                            style = MaterialTheme.typography.displayLarge.copy(
                                                fontFamily = JetBrainsMonoFontFamily,
                                                fontSize = 42.sp,
                                                fontWeight = FontWeight.Bold
                                            ),
                                            color = palette.heroInk
                                        )
                                    }

                                    if (rewards.isNotEmpty()) {
                                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                            rewards.forEach { pill ->
                                                Surface(
                                                    shape = RoundedCornerShape(50),
                                                    color = palette.heroSurfaceElevated,
                                                    border = BorderStroke(0.8.dp, Color.White.copy(alpha = 0.10f))
                                                ) {
                                                    Row(
                                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                                                        verticalAlignment = Alignment.CenterVertically,
                                                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                                                    ) {
                                                        Icon(
                                                            imageVector = pill.icon,
                                                            contentDescription = null,
                                                            tint = pill.tint,
                                                            modifier = Modifier.size(14.dp)
                                                        )
                                                        Text(
                                                            text = pill.text,
                                                            style = MaterialTheme.typography.labelMedium.copy(
                                                                fontFamily = JetBrainsMonoFontFamily,
                                                                fontWeight = FontWeight.Bold
                                                            ),
                                                            color = palette.heroInk
                                                        )
                                                    }
                                                }
                                            }
                                        }
                                    }
                                }
                            }

                            // Optional Single Callout Banner (Level Up / New Best / Next Star)
                            if (!bannerText.isNullOrBlank()) {
                                val bColor = bannerColor ?: palette.amber
                                Surface(
                                    shape = RoundedCornerShape(12.dp),
                                    color = bColor.copy(alpha = 0.16f),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Text(
                                        text = bannerText,
                                        color = bColor,
                                        style = MaterialTheme.typography.labelMedium.copy(
                                            fontFamily = JetBrainsMonoFontFamily,
                                            fontWeight = FontWeight.Bold
                                        ),
                                        textAlign = TextAlign.Center,
                                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)
                                    )
                                }
                            }

                            // Clean Telemetry Strip
                            if (metrics.isNotEmpty()) {
                                HorizontalDivider(color = Color.White.copy(alpha = 0.10f))
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    metrics.forEach { metric ->
                                        Column(
                                            modifier = Modifier.weight(1f),
                                            horizontalAlignment = Alignment.CenterHorizontally,
                                            verticalArrangement = Arrangement.spacedBy(2.dp)
                                        ) {
                                            Text(
                                                text = metric.value,
                                                style = MaterialTheme.typography.titleMedium.copy(
                                                    fontFamily = JetBrainsMonoFontFamily,
                                                    fontWeight = FontWeight.Bold
                                                ),
                                                color = metric.accentColor ?: palette.heroInk,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis
                                            )
                                            Text(
                                                text = metric.label.uppercase(),
                                                style = MaterialTheme.typography.labelSmall.copy(
                                                    fontFamily = JetBrainsMonoFontFamily,
                                                    fontSize = 10.sp,
                                                    letterSpacing = 0.6.sp
                                                ),
                                                color = palette.heroMutedInk,
                                                maxLines = 1
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }

                    // 2. OPTIONAL SUPPORTING CONTENT (Collapsible Mistakes / Compact Goal Status)
                    if (supportingContent != null) {
                        supportingContent()
                    }
                }

                // 3. PINNED MINIMAL SINGLE-ROW FOOTER
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 18.dp, vertical = 14.dp),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    ChunkyButton(
                        text = primaryActionLabel,
                        leadingIcon = primaryActionIcon,
                        containerColor = primaryActionColor,
                        contentColor = primaryActionContentColor,
                        onClick = {
                            SoundEffectEngine.playTap()
                            onPrimaryAction()
                        },
                        testTag = primaryActionTag,
                        modifier = Modifier.weight(1f)
                    )
                    ChunkyButton(
                        text = secondaryActionLabel,
                        containerColor = palette.subtleSurface,
                        contentColor = MaterialTheme.colorScheme.onSurface,
                        onClick = {
                            SoundEffectEngine.playTap()
                            onSecondaryAction()
                        },
                        testTag = secondaryActionTag,
                        modifier = Modifier.weight(0.58f)
                    )
                    if (onShare != null) {
                        Surface(
                            onClick = {
                                SoundEffectEngine.playTap()
                                onShare()
                            },
                            shape = CircleShape,
                            color = MaterialTheme.colorScheme.surface,
                            shadowElevation = if (palette.isDark) 0.dp else 1.dp,
                            modifier = Modifier
                                .size(52.dp)
                                .testTag(shareTag)
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    imageVector = Icons.Rounded.Share,
                                    contentDescription = "Share result",
                                    tint = MaterialTheme.colorScheme.onSurface,
                                    modifier = Modifier.size(20.dp)
                                )
                            }
                        }
                    }
                }
            }

            if (showConfetti) {
                ConfettiBurstOverlay(triggerKey = confettiKey)
            }
        }
    }
}
