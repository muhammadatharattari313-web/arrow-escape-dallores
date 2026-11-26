package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.outlined.StarOutline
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.PlayerProgress
import com.example.model.DifficultyTier
import com.example.ui.components.AdMobBannerSlot
import com.example.ui.components.StarsPill
import com.example.ui.theme.GoldRoyal
import com.example.ui.theme.NavyCard
import com.example.ui.theme.NavyDeep
import com.example.ui.theme.NavyElevated
import com.example.ui.theme.NeonCyan
import com.example.ui.theme.NeonGreen
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary

@Composable
fun LevelSelectScreen(
    progress: PlayerProgress,
    onSelectLevel: (Int) -> Unit,
    onBack: () -> Unit
) {
    BackHandler(onBack = onBack)

    var selectedTier by remember {
        mutableStateOf(DifficultyTier.fromLevel(progress.highestUnlockedLevel))
    }

    val tierLevels = remember(selectedTier) {
        val range = if (selectedTier == DifficultyTier.MASTER) {
            1001..2050
        } else {
            selectedTier.levelRange
        }
        range.toList()
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(NavyDeep)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .safeDrawingPadding()
                .padding(horizontal = 16.dp, vertical = 12.dp)
                .widthIn(max = 620.dp)
                .align(Alignment.TopCenter)
        ) {
            // Header
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconButton(
                        onClick = onBack,
                        modifier = Modifier
                            .size(48.dp)
                            .testTag("levels_back_button")
                            .clip(CircleShape)
                            .background(NavyCard)
                            .border(1.5.dp, NeonCyan.copy(alpha = 0.6f), CircleShape)
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Back",
                            tint = NeonCyan
                        )
                    }
                    Spacer(Modifier.width(12.dp))
                    Column {
                        Text(
                            text = "SELECT LEVEL",
                            style = MaterialTheme.typography.headlineMedium,
                            color = TextPrimary
                        )
                        Text(
                            text = "Unlocked: ${progress.highestUnlockedLevel} / 2,050+",
                            style = MaterialTheme.typography.bodyMedium,
                            color = TextSecondary
                        )
                    }
                }
                StarsPill(stars = progress.totalStars)
            }

            Spacer(Modifier.height(14.dp))

            // Difficulty Tier Filter Tabs
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                for (tier in DifficultyTier.entries) {
                    val active = tier == selectedTier
                    Surface(
                        modifier = Modifier
                            .clip(RoundedCornerShape(50))
                            .clickable { selectedTier = tier },
                        shape = RoundedCornerShape(50),
                        color = if (active) tier.accentColor else NavyCard,
                        border = BorderStroke(1.5.dp, tier.accentColor.copy(alpha = if (active) 1f else 0.5f))
                    ) {
                        Text(
                            text = "${tier.displayName} (${tier.levelRange.first}–${tier.levelRange.last})",
                            style = MaterialTheme.typography.labelLarge,
                            color = if (active) NavyDeep else TextPrimary,
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 9.dp)
                        )
                    }
                }
            }

            Spacer(Modifier.height(14.dp))

            // Level Grid
            LazyVerticalGrid(
                columns = GridCells.Adaptive(minSize = 74.dp),
                contentPadding = PaddingValues(bottom = 12.dp),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f)
            ) {
                items(tierLevels, key = { it }) { level ->
                    val unlocked = level <= progress.highestUnlockedLevel
                    val isCurrent = level == progress.highestUnlockedLevel
                    val stars = progress.levelStars[level] ?: 0
                    val isChallenge = level % 5 == 0

                    val borderColor = when {
                        isCurrent -> NeonGreen
                        unlocked && isChallenge -> GoldRoyal
                        unlocked -> selectedTier.accentColor.copy(alpha = 0.6f)
                        else -> TextMuted.copy(alpha = 0.25f)
                    }

                    Surface(
                        modifier = Modifier
                            .aspectRatio(0.92f)
                            .testTag("level_tile_$level")
                            .clip(RoundedCornerShape(16.dp))
                            .clickable(enabled = unlocked) { onSelectLevel(level) },
                        shape = RoundedCornerShape(16.dp),
                        color = when {
                            isCurrent -> NavyElevated
                            unlocked -> NavyCard
                            else -> NavyCard.copy(alpha = 0.45f)
                        },
                        border = BorderStroke(if (isCurrent) 2.2.dp else 1.5.dp, borderColor)
                    ) {
                        Box(modifier = Modifier.fillMaxSize().padding(6.dp)) {
                            if (isChallenge) {
                                Icon(
                                    imageVector = Icons.Filled.Bolt,
                                    contentDescription = "Challenge Stage",
                                    tint = if (unlocked) GoldRoyal else TextMuted,
                                    modifier = Modifier
                                        .size(14.dp)
                                        .align(Alignment.TopEnd)
                                )
                            }

                            Column(
                                modifier = Modifier.align(Alignment.Center),
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                if (unlocked) {
                                    Text(
                                        text = level.toString(),
                                        style = MaterialTheme.typography.titleLarge,
                                        color = if (isCurrent) NeonGreen else TextPrimary,
                                        fontWeight = FontWeight.Bold
                                    )
                                    Spacer(Modifier.height(4.dp))
                                    Row(horizontalArrangement = Arrangement.spacedBy(2.dp)) {
                                        for (s in 1..3) {
                                            Icon(
                                                imageVector = if (s <= stars) Icons.Filled.Star else Icons.Outlined.StarOutline,
                                                contentDescription = null,
                                                tint = if (s <= stars) GoldRoyal else TextMuted.copy(alpha = 0.45f),
                                                modifier = Modifier.size(12.dp)
                                            )
                                        }
                                    }
                                } else {
                                    Icon(
                                        imageVector = Icons.Filled.Lock,
                                        contentDescription = "Locked",
                                        tint = TextMuted,
                                        modifier = Modifier.size(20.dp)
                                    )
                                    Spacer(Modifier.height(2.dp))
                                    Text(
                                        text = level.toString(),
                                        style = MaterialTheme.typography.labelMedium,
                                        color = TextMuted
                                    )
                                }
                            }
                        }
                    }
                }
            }

            Spacer(Modifier.height(8.dp))
            AdMobBannerSlot()
        }
    }
}
