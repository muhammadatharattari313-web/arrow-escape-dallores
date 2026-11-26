package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CardGiftcard
import androidx.compose.material.icons.filled.Explore
import androidx.compose.material.icons.filled.GridView
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.PlayerProgress
import com.example.model.DifficultyTier
import com.example.model.StoryChapters
import com.example.ui.components.AdMobBannerSlot
import com.example.ui.components.CharacterPortrait2D
import com.example.ui.components.CoinsPill
import com.example.ui.components.PulsingPlayButton
import com.example.ui.components.StarsPill
import com.example.ui.theme.GoldRoyal
import com.example.ui.theme.NavyCard
import com.example.ui.theme.NavyDeep
import com.example.ui.theme.NavyElevated
import com.example.ui.theme.NeonCyan
import com.example.ui.theme.NeonGreen
import com.example.ui.theme.NeonPink
import com.example.ui.theme.NeonPurple
import com.example.ui.theme.NeonYellow
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary

@Composable
fun MainMenuScreen(
    progress: PlayerProgress,
    dailyAvailable: Boolean,
    dailyMessage: String?,
    onPlayClick: (Int) -> Unit,
    onLevelsClick: () -> Unit,
    onStoryMapClick: () -> Unit,
    onSettingsClick: () -> Unit,
    onClaimDailyReward: () -> Unit,
    onDismissDailyMessage: () -> Unit
) {
    var showDailyModal by remember { mutableStateOf(false) }

    val currentLevel = progress.highestUnlockedLevel
    val currentTier = DifficultyTier.fromLevel(currentLevel)
    val currentChapter = StoryChapters.currentChapterForLevel(currentLevel)

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(NavyDeep)
    ) {
        // 2D Kingdom night backdrop
        Image(
            painter = painterResource(id = R.drawable.img_kingdom_bg),
            contentDescription = null,
            contentScale = ContentScale.Crop,
            modifier = Modifier
                .fillMaxSize()
                .alpha(0.55f)
        )
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        listOf(
                            NavyDeep.copy(alpha = 0.72f),
                            NavyDeep.copy(alpha = 0.35f),
                            NavyDeep.copy(alpha = 0.88f)
                        )
                    )
                )
        )

        Column(
            modifier = Modifier
                .fillMaxSize()
                .safeDrawingPadding()
                .padding(horizontal = 20.dp, vertical = 10.dp)
                .widthIn(max = 560.dp)
                .align(Alignment.TopCenter),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f)
                    .verticalScroll(rememberScrollState()),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
            // Top HUD bar
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    CoinsPill(coins = progress.coins)
                    StarsPill(stars = progress.totalStars)
                }

                IconButton(
                    onClick = onSettingsClick,
                    modifier = Modifier
                        .size(48.dp)
                        .testTag("menu_settings_button")
                        .clip(CircleShape)
                        .background(NavyCard)
                        .border(1.5.dp, NeonCyan.copy(alpha = 0.6f), CircleShape)
                ) {
                    Icon(
                        imageVector = Icons.Filled.Settings,
                        contentDescription = "Settings",
                        tint = NeonCyan
                    )
                }
            }

            Spacer(Modifier.height(18.dp))

            // Title Crest
            Text(
                text = "ARROW ESCAPE",
                style = MaterialTheme.typography.displayLarge.copy(fontSize = 36.sp),
                color = GoldRoyal,
                fontWeight = FontWeight.ExtraBold,
                textAlign = TextAlign.Center
            )
            Text(
                text = "NEON PUZZLE ADVENTURE",
                style = MaterialTheme.typography.labelLarge.copy(letterSpacing = 2.sp),
                color = NeonCyan,
                textAlign = TextAlign.Center
            )

            Spacer(Modifier.height(18.dp))

            // 2D Hero Story Card featuring Prince & Current Kingdom
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(24.dp),
                color = NavyCard.copy(alpha = 0.90f),
                border = BorderStroke(2.dp, currentChapter.accentColor.copy(alpha = 0.7f))
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    CharacterPortrait2D(
                        imageRes = R.drawable.img_prince_hero,
                        contentDescription = "Prince Hero 2D Portrait",
                        borderColor = currentChapter.accentColor,
                        size = 86.dp
                    )
                    Spacer(Modifier.width(16.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Surface(
                            shape = RoundedCornerShape(50),
                            color = currentTier.accentColor.copy(alpha = 0.18f),
                            border = BorderStroke(1.dp, currentTier.accentColor.copy(alpha = 0.7f))
                        ) {
                            Text(
                                text = "CHAPTER ${currentChapter.id} • ${currentTier.displayName.uppercase()}",
                                style = MaterialTheme.typography.labelSmall,
                                color = currentTier.accentColor,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                            )
                        }
                        Spacer(Modifier.height(6.dp))
                        Text(
                            text = currentChapter.title,
                            style = MaterialTheme.typography.headlineMedium,
                            color = TextPrimary
                        )
                        Text(
                            text = if (progress.princessRescued) {
                                "Princess Rescued! Endless Master Mode"
                            } else {
                                "Stage $currentLevel of 2,000"
                            },
                            style = MaterialTheme.typography.bodyMedium,
                            color = TextSecondary
                        )
                    }
                }
            }

            Spacer(Modifier.height(22.dp))

            // Primary Neon PLAY Button
            PulsingPlayButton(
                text = "PLAY  LEVEL $currentLevel",
                onClick = { onPlayClick(currentLevel) },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(64.dp)
            )

            Spacer(Modifier.height(18.dp))

            // 4 Quick Action Cards (2x2 Grid)
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                MenuActionCard(
                    title = "Levels",
                    subtitle = "1 – 2,000+",
                    icon = Icons.Filled.GridView,
                    accentColor = NeonCyan,
                    modifier = Modifier.weight(1f),
                    testTag = "menu_levels_button",
                    onClick = onLevelsClick
                )
                MenuActionCard(
                    title = "Story Map",
                    subtitle = "8 Kingdoms",
                    icon = Icons.Filled.Explore,
                    accentColor = NeonPink,
                    modifier = Modifier.weight(1f),
                    testTag = "menu_story_button",
                    onClick = onStoryMapClick
                )
            }

            Spacer(Modifier.height(12.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                MenuActionCard(
                    title = "Daily Gift",
                    subtitle = if (dailyAvailable) "Ready to Claim!" else "Streak Day ${progress.dailyStreak}",
                    icon = Icons.Filled.CardGiftcard,
                    accentColor = if (dailyAvailable) NeonYellow else GoldRoyal,
                    highlightBadge = dailyAvailable,
                    modifier = Modifier.weight(1f),
                    testTag = "menu_daily_button",
                    onClick = { showDailyModal = true }
                )
                MenuActionCard(
                    title = "Practice",
                    subtitle = "Replay Lv 1",
                    icon = Icons.Filled.PlayArrow,
                    accentColor = NeonPurple,
                    modifier = Modifier.weight(1f),
                    testTag = "menu_practice_button",
                    onClick = { onPlayClick(1) }
                )
            }

            Spacer(Modifier.height(20.dp))

            // Bottom Story Callout Banner
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable(onClick = onStoryMapClick),
                shape = RoundedCornerShape(18.dp),
                color = NavyElevated.copy(alpha = 0.85f),
                border = BorderStroke(1.5.dp, NeonPurple.copy(alpha = 0.7f))
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.Center
                ) {
                    Icon(
                        imageVector = Icons.Filled.Shield,
                        contentDescription = null,
                        tint = GoldRoyal,
                        modifier = Modifier.size(22.dp)
                    )
                    Spacer(Modifier.width(10.dp))
                    Text(
                        text = if (progress.princessRescued) {
                            "Arrow Kingdom Saved! Replay or conquer 2001+"
                        } else {
                            "Solve Puzzles, Save the Princess!"
                        },
                        style = MaterialTheme.typography.titleMedium,
                        color = TextPrimary,
                        textAlign = TextAlign.Center
                    )
                }
            }
            }

            Spacer(Modifier.height(8.dp))
            AdMobBannerSlot()
        }
    }

    if (showDailyModal) {
        DailyRewardDialog(
            streak = progress.dailyStreak,
            dailyAvailable = dailyAvailable,
            claimMessage = dailyMessage,
            onClaim = onClaimDailyReward,
            onDismiss = {
                onDismissDailyMessage()
                showDailyModal = false
            }
        )
    }
}

@Composable
private fun MenuActionCard(
    title: String,
    subtitle: String,
    icon: ImageVector,
    accentColor: Color,
    modifier: Modifier = Modifier,
    highlightBadge: Boolean = false,
    testTag: String,
    onClick: () -> Unit
) {
    Surface(
        modifier = modifier
            .defaultMinSize(minHeight = 84.dp)
            .testTag(testTag)
            .clip(RoundedCornerShape(20.dp))
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(20.dp),
        color = NavyCard.copy(alpha = 0.92f),
        border = BorderStroke(1.8.dp, accentColor.copy(alpha = if (highlightBadge) 1f else 0.6f))
    ) {
        Box(modifier = Modifier.padding(14.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    modifier = Modifier
                        .size(44.dp)
                        .clip(RoundedCornerShape(14.dp))
                        .background(accentColor.copy(alpha = 0.16f)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = icon,
                        contentDescription = title,
                        tint = accentColor,
                        modifier = Modifier.size(26.dp)
                    )
                }
                Spacer(Modifier.width(12.dp))
                Column {
                    Text(
                        text = title,
                        style = MaterialTheme.typography.titleMedium,
                        color = TextPrimary
                    )
                    Text(
                        text = subtitle,
                        style = MaterialTheme.typography.bodyMedium,
                        color = if (highlightBadge) NeonGreen else TextSecondary
                    )
                }
            }
            if (highlightBadge) {
                Box(
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .size(10.dp)
                        .clip(CircleShape)
                        .background(NeonGreen)
                )
            }
        }
    }
}
