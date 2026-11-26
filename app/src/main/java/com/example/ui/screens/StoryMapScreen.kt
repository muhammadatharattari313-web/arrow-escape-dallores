package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import com.example.R
import com.example.data.PlayerProgress
import com.example.model.KingdomChapter
import com.example.model.StoryChapters
import com.example.model.StorySpeaker
import com.example.ui.components.AdMobBannerSlot
import com.example.ui.components.CharacterPortrait2D
import com.example.ui.components.NeonArcadeButton
import com.example.ui.components.StarsPill
import com.example.ui.theme.GoldRoyal
import com.example.ui.theme.NavyBoard
import com.example.ui.theme.NavyCard
import com.example.ui.theme.NavyDeep
import com.example.ui.theme.NavyElevated
import com.example.ui.theme.NeonCyan
import com.example.ui.theme.NeonGreen
import com.example.ui.theme.NeonPink
import com.example.ui.theme.NeonPurple
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary

@Composable
fun StoryMapScreen(
    progress: PlayerProgress,
    onPlayLevel: (Int) -> Unit,
    onBack: () -> Unit
) {
    BackHandler(onBack = onBack)

    var selectedChapter by remember { mutableStateOf<KingdomChapter?>(null) }
    val chaptersReversed = remember { StoryChapters.chapters.reversed() }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(NavyDeep)
    ) {
        Image(
            painter = painterResource(id = R.drawable.img_kingdom_bg),
            contentDescription = null,
            contentScale = ContentScale.Crop,
            modifier = Modifier
                .fillMaxSize()
                .alpha(0.38f)
        )

        Column(
            modifier = Modifier
                .fillMaxSize()
                .safeDrawingPadding()
                .padding(horizontal = 16.dp, vertical = 12.dp)
                .widthIn(max = 600.dp)
                .align(Alignment.TopCenter)
        ) {
            // Top Bar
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
                            .testTag("story_back_button")
                            .clip(CircleShape)
                            .background(NavyCard)
                            .border(1.5.dp, NeonPink.copy(alpha = 0.6f), CircleShape)
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Back",
                            tint = NeonPink
                        )
                    }
                    Spacer(Modifier.width(12.dp))
                    Column {
                        Text(
                            text = "2D STORY MAP",
                            style = MaterialTheme.typography.headlineMedium,
                            color = TextPrimary
                        )
                        Text(
                            text = "Quest to Level 2,000",
                            style = MaterialTheme.typography.bodyMedium,
                            color = TextSecondary
                        )
                    }
                }
                StarsPill(stars = progress.totalStars)
            }

            Spacer(Modifier.height(12.dp))

            // 2D Princess & Evil Queen Quest Banner
            Surface(
                shape = RoundedCornerShape(20.dp),
                color = NavyCard.copy(alpha = 0.92f),
                border = BorderStroke(1.5.dp, if (progress.princessRescued) GoldRoyal else NeonPink.copy(alpha = 0.6f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.padding(12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    CharacterPortrait2D(
                        imageRes = R.drawable.img_princess_story,
                        contentDescription = "Princess",
                        borderColor = NeonPink,
                        size = 56.dp
                    )
                    Spacer(Modifier.width(12.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = if (progress.princessRescued) {
                                "Princess Rescued! Light Restored!"
                            } else {
                                "Save the Princess at Level 2,000"
                            },
                            style = MaterialTheme.typography.titleMedium,
                            color = if (progress.princessRescued) GoldRoyal else TextPrimary
                        )
                        Spacer(Modifier.height(6.dp))
                        val frac = (progress.highestUnlockedLevel.coerceAtMost(2000) / 2000f)
                        LinearProgressIndicator(
                            progress = { frac },
                            color = NeonGreen,
                            trackColor = NavyBoard,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(8.dp)
                                .clip(RoundedCornerShape(50))
                        )
                        Spacer(Modifier.height(4.dp))
                        Text(
                            text = "Progress: ${progress.highestUnlockedLevel.coerceAtMost(2000)} / 2,000",
                            style = MaterialTheme.typography.labelMedium,
                            color = TextSecondary
                        )
                    }
                    Spacer(Modifier.width(12.dp))
                    CharacterPortrait2D(
                        imageRes = R.drawable.img_evil_queen,
                        contentDescription = "Evil Queen",
                        borderColor = NeonPurple,
                        size = 56.dp
                    )
                }
            }

            Spacer(Modifier.height(12.dp))

            // Winding 2D Kingdom Path (from Level 2000 Obsidian Throne down to Level 1 Neon Meadow)
            LazyColumn(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f),
                verticalArrangement = Arrangement.spacedBy(0.dp)
            ) {
                itemsIndexed(chaptersReversed, key = { _, item -> item.id }) { index, chapter ->
                    val unlocked = progress.highestUnlockedLevel >= chapter.startLevel
                    val completed = progress.highestUnlockedLevel > chapter.endLevel
                    val isCurrent = progress.highestUnlockedLevel in chapter.startLevel..chapter.endLevel
                    val alignEnd = index % 2 == 1

                    Column(modifier = Modifier.fillMaxWidth()) {
                        // 2D Path Connector Line between kingdoms
                        if (index > 0) {
                            Canvas(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(28.dp)
                            ) {
                                val startX = if (alignEnd) size.width * 0.35f else size.width * 0.65f
                                val endX = if (alignEnd) size.width * 0.65f else size.width * 0.35f
                                drawLine(
                                    color = if (unlocked) GoldRoyal else TextMuted.copy(alpha = 0.4f),
                                    start = Offset(startX, 0f),
                                    end = Offset(endX, size.height),
                                    strokeWidth = 6f,
                                    pathEffect = PathEffect.dashPathEffect(floatArrayOf(14f, 10f), 0f)
                                )
                            }
                        }

                        KingdomNodeCard2D(
                            chapter = chapter,
                            unlocked = unlocked,
                            completed = completed,
                            isCurrent = isCurrent,
                            onClick = { selectedChapter = chapter }
                        )
                    }
                }
            }

            Spacer(Modifier.height(8.dp))
            AdMobBannerSlot()
        }
    }

    selectedChapter?.let { chapter ->
        StoryChapterCutsceneDialog(
            chapter = chapter,
            unlocked = progress.highestUnlockedLevel >= chapter.startLevel,
            targetLevel = if (progress.highestUnlockedLevel in chapter.startLevel..chapter.endLevel) {
                progress.highestUnlockedLevel
            } else {
                chapter.startLevel
            },
            onPlayChapter = { lvl ->
                selectedChapter = null
                onPlayLevel(lvl)
            },
            onDismiss = { selectedChapter = null }
        )
    }
}

@Composable
private fun KingdomNodeCard2D(
    chapter: KingdomChapter,
    unlocked: Boolean,
    completed: Boolean,
    isCurrent: Boolean,
    onClick: () -> Unit
) {
    val portraitRes = when (chapter.speaker) {
        StorySpeaker.PRINCE -> R.drawable.img_prince_hero
        StorySpeaker.PRINCESS -> R.drawable.img_princess_story
        StorySpeaker.EVIL_QUEEN -> R.drawable.img_evil_queen
    }

    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("kingdom_node_${chapter.id}")
            .clip(RoundedCornerShape(22.dp))
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(22.dp),
        color = when {
            isCurrent -> NavyElevated
            unlocked -> NavyCard.copy(alpha = 0.94f)
            else -> NavyCard.copy(alpha = 0.55f)
        },
        border = BorderStroke(
            width = if (isCurrent) 2.5.dp else 1.5.dp,
            color = if (unlocked) chapter.accentColor else TextMuted.copy(alpha = 0.35f)
        )
    ) {
        Row(
            modifier = Modifier.padding(14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            CharacterPortrait2D(
                imageRes = portraitRes,
                contentDescription = chapter.title,
                borderColor = if (unlocked) chapter.accentColor else TextMuted,
                size = 64.dp
            )
            Spacer(Modifier.width(14.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "KINGDOM ${chapter.id}",
                    style = MaterialTheme.typography.labelMedium,
                    color = if (unlocked) chapter.accentColor else TextMuted
                )
                Text(
                    text = chapter.title,
                    style = MaterialTheme.typography.titleLarge,
                    color = if (unlocked) TextPrimary else TextMuted,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = chapter.subtitle,
                    style = MaterialTheme.typography.bodyMedium,
                    color = TextSecondary
                )
            }
            when {
                completed -> {
                    Icon(
                        imageVector = Icons.Filled.CheckCircle,
                        contentDescription = "Cleared",
                        tint = NeonGreen,
                        modifier = Modifier.size(30.dp)
                    )
                }
                isCurrent -> {
                    Surface(
                        shape = RoundedCornerShape(50),
                        color = NeonGreen
                    ) {
                        Text(
                            text = "HERE",
                            style = MaterialTheme.typography.labelMedium,
                            color = NavyDeep,
                            fontWeight = FontWeight.ExtraBold,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                        )
                    }
                }
                unlocked -> {
                    Icon(
                        imageVector = Icons.Filled.PlayArrow,
                        contentDescription = "Play Kingdom",
                        tint = chapter.accentColor,
                        modifier = Modifier.size(30.dp)
                    )
                }
                else -> {
                    Icon(
                        imageVector = Icons.Filled.Lock,
                        contentDescription = "Locked",
                        tint = TextMuted,
                        modifier = Modifier.size(26.dp)
                    )
                }
            }
        }
    }
}

@Composable
private fun StoryChapterCutsceneDialog(
    chapter: KingdomChapter,
    unlocked: Boolean,
    targetLevel: Int,
    onPlayChapter: (Int) -> Unit,
    onDismiss: () -> Unit
) {
    val portraitRes = when (chapter.speaker) {
        StorySpeaker.PRINCE -> R.drawable.img_prince_hero
        StorySpeaker.PRINCESS -> R.drawable.img_princess_story
        StorySpeaker.EVIL_QUEEN -> R.drawable.img_evil_queen
    }
    val speakerName = when (chapter.speaker) {
        StorySpeaker.PRINCE -> "Prince Leo"
        StorySpeaker.PRINCESS -> "Princess Aria"
        StorySpeaker.EVIL_QUEEN -> "The Evil Queen"
    }

    Dialog(onDismissRequest = onDismiss) {
        Surface(
            shape = RoundedCornerShape(26.dp),
            color = NavyCard,
            border = BorderStroke(2.dp, chapter.accentColor),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier.padding(22.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                CharacterPortrait2D(
                    imageRes = portraitRes,
                    contentDescription = speakerName,
                    borderColor = chapter.accentColor,
                    size = 92.dp
                )
                Spacer(Modifier.height(10.dp))
                Text(
                    text = chapter.title,
                    style = MaterialTheme.typography.headlineMedium,
                    color = chapter.accentColor
                )
                Text(
                    text = speakerName,
                    style = MaterialTheme.typography.labelLarge,
                    color = GoldRoyal
                )
                Spacer(Modifier.height(12.dp))
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(NavyBoard, RoundedCornerShape(16.dp))
                        .padding(14.dp)
                ) {
                    Text(
                        text = "\"${chapter.storyText}\"",
                        style = MaterialTheme.typography.bodyLarge,
                        color = TextPrimary
                    )
                }
                Spacer(Modifier.height(18.dp))
                if (unlocked) {
                    NeonArcadeButton(
                        onClick = { onPlayChapter(targetLevel) },
                        gradientStart = Color(0xFF39FF6E),
                        gradientEnd = Color(0xFF0E9F41),
                        borderColor = NeonGreen,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = "PLAY LEVEL $targetLevel",
                            color = NavyDeep,
                            style = MaterialTheme.typography.titleLarge
                        )
                    }
                } else {
                    Text(
                        text = "Reach Level ${chapter.startLevel} to enter ${chapter.title}!",
                        style = MaterialTheme.typography.bodyMedium,
                        color = NeonPink
                    )
                }
                Spacer(Modifier.height(8.dp))
                TextButton(onClick = onDismiss) {
                    Text("Close", color = TextSecondary)
                }
            }
        }
    }
}
