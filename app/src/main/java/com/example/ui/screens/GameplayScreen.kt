package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Undo
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.Lightbulb
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.data.PlayerProgress
import com.example.ui.components.AdMobBannerSlot
import com.example.ui.components.ArrowBoardCanvas
import com.example.ui.components.CoinsPill
import com.example.ui.components.HeartsRow
import com.example.ui.theme.GoldRoyal
import com.example.ui.theme.NavyCard
import com.example.ui.theme.NavyDeep
import com.example.ui.theme.NavyElevated
import com.example.ui.theme.NeonCyan
import com.example.ui.theme.NeonPink
import com.example.ui.theme.NeonPurple
import com.example.ui.theme.NeonYellow
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import com.example.viewmodel.GameplayUiState
import com.example.viewmodel.PlayStatus

@Composable
fun GameplayScreen(
    state: GameplayUiState,
    progress: PlayerProgress,
    onArrowTapped: (Int) -> Unit,
    onHintClick: () -> Unit,
    onUndoClick: () -> Unit,
    onRestartClick: () -> Unit,
    onPauseClick: () -> Unit,
    onResumeClick: () -> Unit,
    onNextLevelClick: () -> Unit,
    onReviveClick: () -> Unit,
    onToggleSound: (Boolean) -> Unit,
    onToggleMusic: (Boolean) -> Unit,
    onExitToMenu: () -> Unit
) {
    BackHandler {
        when (state.status) {
            PlayStatus.PLAYING -> onPauseClick()
            PlayStatus.PAUSED -> onResumeClick()
            PlayStatus.VICTORY, PlayStatus.GAME_OVER -> onExitToMenu()
        }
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
                .padding(horizontal = 14.dp, vertical = 10.dp)
                .widthIn(max = 600.dp)
                .align(Alignment.TopCenter),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // Top Controls Bar (mirrors reference screenshot cleanly)
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    IconButton(
                        onClick = onPauseClick,
                        modifier = Modifier
                            .size(48.dp)
                            .testTag("gameplay_pause_button")
                            .clip(RoundedCornerShape(14.dp))
                            .background(NavyCard)
                            .border(1.5.dp, NeonCyan.copy(alpha = 0.55f), RoundedCornerShape(14.dp))
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Pause,
                            contentDescription = "Pause",
                            tint = TextPrimary
                        )
                    }
                    CoinsPill(coins = progress.coins)
                }

                // Center Level Pill
                Surface(
                    shape = RoundedCornerShape(50),
                    color = NavyElevated,
                    border = BorderStroke(
                        1.5.dp,
                        if (state.isChallenge) GoldRoyal else state.tier.accentColor
                    )
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 7.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        if (state.isChallenge) {
                            Icon(
                                imageVector = Icons.Filled.Bolt,
                                contentDescription = "Challenge Stage",
                                tint = GoldRoyal,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(Modifier.width(4.dp))
                        }
                        Text(
                            text = "${state.levelNumber}",
                            style = MaterialTheme.typography.titleLarge,
                            color = TextPrimary,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }

                HeartsRow(hearts = state.hearts, maxHearts = state.maxHearts)
            }

            Spacer(Modifier.height(8.dp))

            // Compact Sub-HUD: Tier, Remaining Arrows, Moves
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 6.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = if (state.levelNumber == 2000) "FINAL BATTLE" else "${state.tier.displayName} • ${state.cols}x${state.rows}",
                    style = MaterialTheme.typography.labelMedium,
                    color = state.tier.accentColor
                )
                Text(
                    text = "Arrows left: ${state.activeArrows.size}/${state.totalArrowCount}",
                    style = MaterialTheme.typography.labelMedium,
                    color = TextSecondary
                )
                Text(
                    text = "Moves: ${state.moves}",
                    style = MaterialTheme.typography.labelMedium,
                    color = TextSecondary
                )
            }

            if (state.statusBannerMessage != null) {
                Spacer(Modifier.height(6.dp))
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = NavyCard,
                    border = BorderStroke(1.dp, NeonPink.copy(alpha = 0.7f))
                ) {
                    Text(
                        text = state.statusBannerMessage,
                        style = MaterialTheme.typography.bodyMedium,
                        color = TextPrimary,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 6.dp)
                    )
                }
            }

            Spacer(Modifier.height(8.dp))

            // Main 2D Neon Arrow Puzzle Board
            ArrowBoardCanvas(
                cols = state.cols,
                rows = state.rows,
                activeArrows = state.activeArrows,
                exitingArrows = state.exitingArrows,
                hintArrowId = state.hintArrowId,
                blockedArrowId = state.blockedArrowId,
                blockedTimestampMs = state.blockedTimestampMs,
                burstEvent = state.burstEvent,
                onArrowTapped = onArrowTapped,
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f)
            )

            Spacer(Modifier.height(10.dp))

            // Bottom Gameplay Action Bar: Hint, Undo, Restart
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                GameplayToolButton(
                    label = if (progress.hints > 0) "Hint (${progress.hints})" else "Hint (25c)",
                    icon = Icons.Filled.Lightbulb,
                    accentColor = NeonYellow,
                    enabled = state.status == PlayStatus.PLAYING && state.hintArrowId == null,
                    testTag = "gameplay_hint_button",
                    modifier = Modifier.weight(1f),
                    onClick = onHintClick
                )
                GameplayToolButton(
                    label = "Undo",
                    icon = Icons.AutoMirrored.Filled.Undo,
                    accentColor = NeonPurple,
                    enabled = state.status == PlayStatus.PLAYING && state.undoStack.isNotEmpty(),
                    testTag = "gameplay_undo_button",
                    modifier = Modifier.weight(1f),
                    onClick = onUndoClick
                )
                GameplayToolButton(
                    label = "Restart",
                    icon = Icons.Filled.Refresh,
                    accentColor = NeonCyan,
                    enabled = state.status != PlayStatus.VICTORY,
                    testTag = "gameplay_restart_button",
                    modifier = Modifier.weight(1f),
                    onClick = onRestartClick
                )
            }

            Spacer(Modifier.height(8.dp))

            // Dedicated bottom Banner Ad slot (never overlaps game board or buttons)
            AdMobBannerSlot()
        }

        // Overlays for Pause, Victory, and Game Over
        when (state.status) {
            PlayStatus.PAUSED -> {
                PauseOverlayDialog(
                    levelNumber = state.levelNumber,
                    soundEnabled = progress.soundEnabled,
                    musicEnabled = progress.musicEnabled,
                    onToggleSound = onToggleSound,
                    onToggleMusic = onToggleMusic,
                    onResume = onResumeClick,
                    onRestart = onRestartClick,
                    onMainMenu = onExitToMenu
                )
            }
            PlayStatus.VICTORY -> {
                VictoryScreenOverlay(
                    levelNumber = state.levelNumber,
                    stars = state.earnedStars,
                    coinsEarned = state.earnedCoins,
                    bonusHint = state.earnedBonusHint,
                    onNextLevel = onNextLevelClick,
                    onReplay = onRestartClick,
                    onMainMenu = onExitToMenu
                )
            }
            PlayStatus.GAME_OVER -> {
                GameOverScreenOverlay(
                    levelNumber = state.levelNumber,
                    coins = progress.coins,
                    onRevive = onReviveClick,
                    onRetry = onRestartClick,
                    onMainMenu = onExitToMenu
                )
            }
            PlayStatus.PLAYING -> Unit
        }
    }
}

@Composable
private fun GameplayToolButton(
    label: String,
    icon: ImageVector,
    accentColor: Color,
    enabled: Boolean,
    testTag: String,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    val shape = RoundedCornerShape(16.dp)
    Surface(
        modifier = modifier
            .height(54.dp)
            .testTag(testTag)
            .clip(shape)
            .clickable(enabled = enabled, onClick = onClick),
        shape = shape,
        color = if (enabled) NavyCard else NavyCard.copy(alpha = 0.45f),
        border = BorderStroke(
            1.5.dp,
            if (enabled) accentColor.copy(alpha = 0.75f) else TextMuted.copy(alpha = 0.25f)
        )
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center
        ) {
            Box(
                modifier = Modifier
                    .size(28.dp)
                    .clip(CircleShape)
                    .background(
                        if (enabled) accentColor.copy(alpha = 0.18f) else TextMuted.copy(alpha = 0.1f)
                    ),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = label,
                    tint = if (enabled) accentColor else TextMuted,
                    modifier = Modifier.size(18.dp)
                )
            }
            Spacer(Modifier.width(6.dp))
            Text(
                text = label,
                style = MaterialTheme.typography.labelLarge,
                color = if (enabled) TextPrimary else TextMuted,
                maxLines = 1
            )
        }
    }
}
