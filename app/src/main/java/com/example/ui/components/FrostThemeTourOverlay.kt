package com.example.ui.components

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AcUnit
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.CardGiftcard
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Palette
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.audio.SoundEffectEngine
import com.example.data.local.UserProfileEntity
import com.example.data.model.GameCatalog
import com.example.ui.theme.BricolageFontFamily
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.ui.theme.LocalNumSparkPalette

/**
 * Interactive guided tour introduced when UI Themes were separated from Mascot Effects.
 * - Explains why UI Themes now have their own Studio -> Themes category.
 * - Makes clear that both Borealis Night UI & Glacier Palace UI are 100% Free Gifts
 *   to celebrate Freya as the app's very first limited-edition character.
 * - Helps the user navigate to Studio -> Themes and apply either theme live in 1 tap.
 */
@Composable
fun FrostThemeTourOverlay(
    visible: Boolean,
    profile: UserProfileEntity,
    onOpenThemesTab: () -> Unit,
    onApplyTheme: (String) -> Unit,
    onFinish: () -> Unit,
    modifier: Modifier = Modifier
) {
    val palette = LocalNumSparkPalette.current
    var stepIndex by remember(visible) { mutableIntStateOf(0) }

    AnimatedVisibility(
        visible = visible,
        enter = fadeIn(tween(220)),
        exit = fadeOut(tween(180))
    ) {
        BackHandler {
            SoundEffectEngine.playTap()
            if (stepIndex > 0) {
                stepIndex = 0
            } else {
                onFinish()
            }
        }

        val isStepOne = stepIndex == 0

        Box(
            modifier = modifier
                .fillMaxSize()
                .background(Color.Black.copy(alpha = if (isStepOne) 0.64f else 0.48f))
                .clickable(
                    interactionSource = remember { MutableInteractionSource() },
                    indication = null,
                    onClick = {}
                )
                .navigationBarsPadding()
                .padding(
                    start = 18.dp,
                    end = 18.dp,
                    bottom = if (isStepOne) 28.dp else 94.dp
                )
                .testTag("frost_theme_tour_overlay"),
            contentAlignment = if (isStepOne) Alignment.Center else Alignment.BottomCenter
        ) {
            Surface(
                shape = RoundedCornerShape(28.dp),
                color = MaterialTheme.colorScheme.surface,
                border = BorderStroke(
                    width = 1.4.dp,
                    color = Color(0xFF67E8F9).copy(alpha = 0.72f)
                ),
                shadowElevation = 14.dp,
                modifier = Modifier.widthIn(max = 500.dp)
            ) {
                Column(
                    modifier = Modifier.padding(20.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    // Header Pill Row
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Surface(
                            shape = RoundedCornerShape(50),
                            color = Color(0xFF0E3456),
                            border = BorderStroke(0.8.dp, Color(0xFF67E8F9).copy(alpha = 0.5f))
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(5.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.CardGiftcard,
                                    contentDescription = null,
                                    tint = Color(0xFF5EEAD4),
                                    modifier = Modifier.size(14.dp)
                                )
                                Text(
                                    text = if (isStepOne) "FIRST LIMITED CHARACTER GIFT" else "THEME GUIDE",
                                    style = MaterialTheme.typography.labelSmall.copy(
                                        fontFamily = JetBrainsMonoFontFamily,
                                        fontWeight = FontWeight.ExtraBold,
                                        letterSpacing = 0.5.sp
                                    ),
                                    color = Color(0xFFE0F2FE)
                                )
                            }
                        }

                        Text(
                            text = "${stepIndex + 1}/2",
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontFamily = JetBrainsMonoFontFamily,
                                fontWeight = FontWeight.Bold
                            ),
                            color = palette.emeraldDeep
                        )
                    }

                    if (isStepOne) {
                        // Step 1: Spotlight Freya + Gift Explanation
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(14.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(86.dp)
                                    .clip(RoundedCornerShape(22.dp))
                                    .background(
                                        Brush.radialGradient(
                                            colors = listOf(Color(0xFF164E63), Color(0xFF071A30))
                                        )
                                    ),
                                contentAlignment = Alignment.Center
                            ) {
                                MascotAvatar2D(
                                    mascotId = GameCatalog.FROST_QUEEN_MASCOT_ID,
                                    mood = PipMood.VICTORY,
                                    hatId = "hat_frost_tiara",
                                    colorId = "color_default",
                                    fxId = GameCatalog.FROST_THEME_BOREALIS_ID,
                                    size = 76.dp,
                                    animated = true
                                )
                            }

                            Column(
                                modifier = Modifier.weight(1f),
                                verticalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Text(
                                    text = "Both UI Themes Are Free Gifts!",
                                    style = MaterialTheme.typography.titleLarge.copy(
                                        fontFamily = BricolageFontFamily,
                                        fontWeight = FontWeight.ExtraBold
                                    ),
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                Text(
                                    text = "Full-App UI Themes now live in their own Themes tab separate from Effects. Because Freya is our very first limited character, both Borealis Night UI and Glacier Palace UI are gifted free forever!",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Surface(
                                onClick = {
                                    SoundEffectEngine.playTap()
                                    onFinish()
                                },
                                shape = RoundedCornerShape(14.dp),
                                color = Color.Transparent,
                                modifier = Modifier
                                    .height(48.dp)
                                    .testTag("frost_theme_tour_later")
                            ) {
                                Box(
                                    modifier = Modifier.padding(horizontal = 16.dp),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        text = "Later",
                                        style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }

                            ChunkyButton(
                                text = "Go to Themes",
                                leadingIcon = Icons.Rounded.Palette,
                                containerColor = Color(0xFF38BDF8),
                                contentColor = Color(0xFF041426),
                                height = 48.dp,
                                onClick = {
                                    SoundEffectEngine.playLessonStep()
                                    onOpenThemesTab()
                                    stepIndex = 1
                                },
                                testTag = "frost_theme_tour_go_themes",
                                modifier = Modifier.weight(1f)
                            )
                        }
                    } else {
                        // Step 2: Live Apply Helper inside Studio -> Themes
                        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            Text(
                                text = "Choose Your Free App Theme",
                                style = MaterialTheme.typography.titleMedium.copy(
                                    fontFamily = BricolageFontFamily,
                                    fontWeight = FontWeight.ExtraBold
                                ),
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Text(
                                text = "Tap either gifted Freya theme below to preview & apply it across the entire app right now:",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }

                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            ThemeTourOptionRow(
                                title = "Borealis Night UI",
                                subtitle = "Free Gift · Dark aurora veil & snowfall",
                                badgeColor = Color(0xFF071B34),
                                accentColor = Color(0xFF67E8F9),
                                isActive = profile.equippedThemeId == GameCatalog.FROST_THEME_BOREALIS_ID,
                                onClick = {
                                    onOpenThemesTab()
                                    onApplyTheme(GameCatalog.FROST_THEME_BOREALIS_ID)
                                },
                                testTag = "frost_theme_tour_apply_borealis"
                            )
                            ThemeTourOptionRow(
                                title = "Glacier Palace UI",
                                subtitle = "Free Gift · Crisp icy daylight & prisms",
                                badgeColor = Color(0xFFE0F2FE),
                                accentColor = Color(0xFF0284C7),
                                isActive = profile.equippedThemeId == GameCatalog.FROST_THEME_GLACIER_ID,
                                onClick = {
                                    onOpenThemesTab()
                                    onApplyTheme(GameCatalog.FROST_THEME_GLACIER_ID)
                                },
                                testTag = "frost_theme_tour_apply_glacier"
                            )
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            if (profile.equippedThemeId != GameCatalog.DEFAULT_THEME_ID) {
                                Surface(
                                    onClick = {
                                        SoundEffectEngine.playTap()
                                        onApplyTheme(GameCatalog.DEFAULT_THEME_ID)
                                    },
                                    shape = RoundedCornerShape(12.dp),
                                    color = palette.subtleSurface,
                                    modifier = Modifier
                                        .height(48.dp)
                                        .testTag("frost_theme_tour_standard")
                                ) {
                                    Box(
                                        modifier = Modifier.padding(horizontal = 14.dp),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Text(
                                            text = "Standard UI",
                                            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                }
                            } else {
                                Row(
                                    horizontalArrangement = Arrangement.spacedBy(5.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(8.dp)
                                            .clip(CircleShape)
                                            .background(palette.border)
                                    )
                                    Box(
                                        modifier = Modifier
                                            .height(8.dp)
                                            .width(20.dp)
                                            .clip(CircleShape)
                                            .background(palette.emerald)
                                    )
                                }
                            }

                            ChunkyButton(
                                text = "Done",
                                leadingIcon = Icons.Rounded.Check,
                                height = 48.dp,
                                onClick = {
                                    SoundEffectEngine.playVictory()
                                    onFinish()
                                },
                                testTag = "frost_theme_tour_done",
                                modifier = Modifier.width(124.dp)
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun ThemeTourOptionRow(
    title: String,
    subtitle: String,
    badgeColor: Color,
    accentColor: Color,
    isActive: Boolean,
    onClick: () -> Unit,
    testTag: String
) {
    val palette = LocalNumSparkPalette.current
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(18.dp),
        color = if (isActive) palette.emeraldSoft else palette.subtleSurface,
        border = BorderStroke(
            width = if (isActive) 1.4.dp else 0.9.dp,
            color = if (isActive) palette.emerald else palette.border
        ),
        modifier = Modifier
            .fillMaxWidth()
            .testTag(testTag)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(badgeColor),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Rounded.AcUnit,
                    contentDescription = null,
                    tint = accentColor,
                    modifier = Modifier.size(20.dp)
                )
            }

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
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

            if (isActive) {
                Surface(
                    shape = RoundedCornerShape(50),
                    color = palette.emerald
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.CheckCircle,
                            contentDescription = "Active",
                            tint = palette.onAccent,
                            modifier = Modifier.size(14.dp)
                        )
                        Text(
                            text = "Active",
                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                            color = palette.onAccent
                        )
                    }
                }
            } else {
                Surface(
                    shape = RoundedCornerShape(50),
                    color = palette.dockSurface
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.AutoAwesome,
                            contentDescription = null,
                            tint = Color(0xFF67E8F9),
                            modifier = Modifier.size(13.dp)
                        )
                        Text(
                            text = "Apply",
                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                            color = Color.White
                        )
                    }
                }
            }
        }
    }
}
