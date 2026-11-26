package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CardGiftcard
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Lightbulb
import androidx.compose.material.icons.filled.MonetizationOn
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import com.example.R
import com.example.ui.components.CharacterPortrait2D
import com.example.ui.components.NeonArcadeButton
import com.example.ui.components.StarRatingRow
import com.example.ui.theme.GoldRoyal
import com.example.ui.theme.NavyBoard
import com.example.ui.theme.NavyCard
import com.example.ui.theme.NavyDeep
import com.example.ui.theme.NavyElevated
import com.example.ui.theme.NeonCoral
import com.example.ui.theme.NeonCyan
import com.example.ui.theme.NeonGreen
import com.example.ui.theme.NeonPink
import com.example.ui.theme.NeonPurple
import com.example.ui.theme.NeonYellow
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import kotlin.random.Random

@Composable
fun VictoryScreenOverlay(
    levelNumber: Int,
    stars: Int,
    coinsEarned: Int,
    bonusHint: Int,
    onNextLevel: () -> Unit,
    onReplay: () -> Unit,
    onMainMenu: () -> Unit
) {
    val isPrincessRescue = levelNumber == 2000
    val confetti = remember(levelNumber) {
        val rng = Random(levelNumber * 97)
        val palette = listOf(NeonCyan, NeonGreen, NeonPink, NeonYellow, NeonPurple)
        List(36) {
            Triple(
                Offset(rng.nextFloat(), rng.nextFloat()),
                4f + rng.nextFloat() * 7f,
                palette[it % palette.size]
            )
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(NavyDeep.copy(alpha = 0.88f)),
        contentAlignment = Alignment.Center
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            for ((pos, radius, color) in confetti) {
                drawCircle(
                    color = color.copy(alpha = 0.55f),
                    radius = radius,
                    center = Offset(pos.x * size.width, pos.y * size.height)
                )
            }
        }

        Surface(
            modifier = Modifier
                .padding(24.dp)
                .widthIn(max = 440.dp)
                .fillMaxWidth(),
            shape = RoundedCornerShape(28.dp),
            color = NavyCard,
            border = BorderStroke(2.5.dp, if (isPrincessRescue) GoldRoyal else NeonGreen)
        ) {
            Column(
                modifier = Modifier.padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                if (isPrincessRescue) {
                    CharacterPortrait2D(
                        imageRes = R.drawable.img_princess_story,
                        contentDescription = "Princess Rescued",
                        borderColor = GoldRoyal,
                        size = 96.dp
                    )
                    Spacer(Modifier.height(12.dp))
                    Text(
                        text = "PRINCESS RESCUED!",
                        style = MaterialTheme.typography.headlineLarge,
                        color = GoldRoyal,
                        textAlign = TextAlign.Center
                    )
                    Text(
                        text = "You defeated the Evil Queen at Level 2,000!",
                        style = MaterialTheme.typography.bodyMedium,
                        color = TextPrimary,
                        textAlign = TextAlign.Center
                    )
                } else {
                    Text(
                        text = "LEVEL $levelNumber CLEARED!",
                        style = MaterialTheme.typography.headlineLarge,
                        color = NeonGreen,
                        textAlign = TextAlign.Center
                    )
                }

                Spacer(Modifier.height(18.dp))
                StarRatingRow(stars = stars, starSize = 44.dp)
                Spacer(Modifier.height(18.dp))

                Surface(
                    shape = RoundedCornerShape(18.dp),
                    color = NavyBoard,
                    border = BorderStroke(1.5.dp, GoldRoyal.copy(alpha = 0.5f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(14.dp),
                        horizontalArrangement = Arrangement.SpaceEvenly,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Filled.MonetizationOn, contentDescription = null, tint = GoldRoyal)
                            Spacer(Modifier.width(6.dp))
                            Text(
                                text = "+$coinsEarned Coins",
                                style = MaterialTheme.typography.titleMedium,
                                color = TextPrimary
                            )
                        }
                        if (bonusHint > 0) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Filled.Lightbulb, contentDescription = null, tint = NeonYellow)
                                Spacer(Modifier.width(6.dp))
                                Text(
                                    text = "+$bonusHint Hint",
                                    style = MaterialTheme.typography.titleMedium,
                                    color = NeonYellow
                                )
                            }
                        }
                    }
                }

                Spacer(Modifier.height(22.dp))

                NeonArcadeButton(
                    onClick = onNextLevel,
                    gradientStart = Color(0xFF39FF6E),
                    gradientEnd = Color(0xFF0E9F41),
                    borderColor = NeonGreen,
                    testTag = "victory_next_button",
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Icon(Icons.Filled.PlayArrow, contentDescription = null, tint = NavyDeep)
                    Spacer(Modifier.width(8.dp))
                    Text(
                        text = "NEXT LEVEL (${levelNumber + 1})",
                        style = MaterialTheme.typography.titleLarge,
                        color = NavyDeep,
                        fontWeight = FontWeight.ExtraBold
                    )
                }

                Spacer(Modifier.height(12.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    NeonArcadeButton(
                        onClick = onReplay,
                        gradientStart = NavyElevated,
                        gradientEnd = NavyBoard,
                        borderColor = NeonCyan,
                        testTag = "victory_replay_button",
                        modifier = Modifier.weight(1f)
                    ) {
                        Icon(Icons.Filled.Refresh, contentDescription = null, tint = NeonCyan)
                        Spacer(Modifier.width(6.dp))
                        Text("Replay", color = TextPrimary, style = MaterialTheme.typography.labelLarge)
                    }
                    NeonArcadeButton(
                        onClick = onMainMenu,
                        gradientStart = NavyElevated,
                        gradientEnd = NavyBoard,
                        borderColor = NeonPurple,
                        testTag = "victory_menu_button",
                        modifier = Modifier.weight(1f)
                    ) {
                        Icon(Icons.Filled.Home, contentDescription = null, tint = NeonPurple)
                        Spacer(Modifier.width(6.dp))
                        Text("Menu", color = TextPrimary, style = MaterialTheme.typography.labelLarge)
                    }
                }
            }
        }
    }
}

@Composable
fun GameOverScreenOverlay(
    levelNumber: Int,
    coins: Int,
    onRevive: () -> Unit,
    onRetry: () -> Unit,
    onMainMenu: () -> Unit
) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(NavyDeep.copy(alpha = 0.90f)),
        contentAlignment = Alignment.Center
    ) {
        Surface(
            modifier = Modifier
                .padding(24.dp)
                .widthIn(max = 440.dp)
                .fillMaxWidth(),
            shape = RoundedCornerShape(28.dp),
            color = NavyCard,
            border = BorderStroke(2.5.dp, NeonCoral)
        ) {
            Column(
                modifier = Modifier.padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                CharacterPortrait2D(
                    imageRes = R.drawable.img_evil_queen,
                    contentDescription = "Evil Queen",
                    borderColor = NeonPurple,
                    size = 86.dp
                )
                Spacer(Modifier.height(14.dp))
                Text(
                    text = "OUT OF HEARTS!",
                    style = MaterialTheme.typography.headlineLarge,
                    color = NeonCoral,
                    textAlign = TextAlign.Center
                )
                Spacer(Modifier.height(6.dp))
                Text(
                    text = "Level $levelNumber paths got tangled! Only tap arrows whose forward track is clear.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = TextSecondary,
                    textAlign = TextAlign.Center
                )

                Spacer(Modifier.height(22.dp))

                NeonArcadeButton(
                    onClick = onRevive,
                    enabled = coins >= 50,
                    gradientStart = Color(0xFFFFCA28),
                    gradientEnd = Color(0xFFFF8F00),
                    borderColor = GoldRoyal,
                    testTag = "gameover_revive_button",
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Icon(Icons.Filled.MonetizationOn, contentDescription = null, tint = NavyDeep)
                    Spacer(Modifier.width(8.dp))
                    Text(
                        text = if (coins >= 50) "REVIVE +1 HEART (50 Coins)" else "NEED 50 COINS TO REVIVE",
                        style = MaterialTheme.typography.labelLarge,
                        color = if (coins >= 50) NavyDeep else TextSecondary,
                        fontWeight = FontWeight.ExtraBold
                    )
                }

                Spacer(Modifier.height(12.dp))

                NeonArcadeButton(
                    onClick = onRetry,
                    gradientStart = Color(0xFF00E5FF),
                    gradientEnd = Color(0xFF0091EA),
                    borderColor = NeonCyan,
                    testTag = "gameover_retry_button",
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Icon(Icons.Filled.Refresh, contentDescription = null, tint = NavyDeep)
                    Spacer(Modifier.width(8.dp))
                    Text(
                        text = "TRY AGAIN",
                        style = MaterialTheme.typography.titleLarge,
                        color = NavyDeep,
                        fontWeight = FontWeight.ExtraBold
                    )
                }

                Spacer(Modifier.height(10.dp))

                TextButton(
                    onClick = onMainMenu,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Icon(Icons.Filled.Home, contentDescription = null, tint = TextSecondary)
                    Spacer(Modifier.width(6.dp))
                    Text("Back to Main Menu", color = TextSecondary)
                }
            }
        }
    }
}

@Composable
fun PauseOverlayDialog(
    levelNumber: Int,
    soundEnabled: Boolean,
    musicEnabled: Boolean,
    onToggleSound: (Boolean) -> Unit,
    onToggleMusic: (Boolean) -> Unit,
    onResume: () -> Unit,
    onRestart: () -> Unit,
    onMainMenu: () -> Unit
) {
    Dialog(onDismissRequest = onResume) {
        Surface(
            shape = RoundedCornerShape(26.dp),
            color = NavyCard,
            border = BorderStroke(2.dp, NeonCyan),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier.padding(22.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    text = "PAUSED • LEVEL $levelNumber",
                    style = MaterialTheme.typography.headlineMedium,
                    color = NeonCyan
                )
                Spacer(Modifier.height(16.dp))

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 4.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("Sound Effects", style = MaterialTheme.typography.titleMedium, color = TextPrimary)
                    Switch(
                        checked = soundEnabled,
                        onCheckedChange = onToggleSound,
                        colors = SwitchDefaults.colors(checkedThumbColor = NavyDeep, checkedTrackColor = NeonGreen)
                    )
                }

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 4.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("Background Music", style = MaterialTheme.typography.titleMedium, color = TextPrimary)
                    Switch(
                        checked = musicEnabled,
                        onCheckedChange = onToggleMusic,
                        colors = SwitchDefaults.colors(checkedThumbColor = NavyDeep, checkedTrackColor = NeonCyan)
                    )
                }

                Spacer(Modifier.height(18.dp))

                NeonArcadeButton(
                    onClick = onResume,
                    gradientStart = Color(0xFF39FF6E),
                    gradientEnd = Color(0xFF0E9F41),
                    borderColor = NeonGreen,
                    testTag = "pause_resume_button",
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("RESUME", color = NavyDeep, style = MaterialTheme.typography.titleLarge)
                }

                Spacer(Modifier.height(10.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    NeonArcadeButton(
                        onClick = onRestart,
                        gradientStart = NavyElevated,
                        gradientEnd = NavyBoard,
                        borderColor = NeonYellow,
                        modifier = Modifier.weight(1f)
                    ) {
                        Text("Restart", color = TextPrimary, style = MaterialTheme.typography.labelLarge)
                    }
                    NeonArcadeButton(
                        onClick = onMainMenu,
                        gradientStart = NavyElevated,
                        gradientEnd = NavyBoard,
                        borderColor = NeonPink,
                        modifier = Modifier.weight(1f)
                    ) {
                        Text("Menu", color = TextPrimary, style = MaterialTheme.typography.labelLarge)
                    }
                }
            }
        }
    }
}

@Composable
fun DailyRewardDialog(
    streak: Int,
    dailyAvailable: Boolean,
    claimMessage: String?,
    onClaim: () -> Unit,
    onDismiss: () -> Unit
) {
    Dialog(onDismissRequest = onDismiss) {
        Surface(
            shape = RoundedCornerShape(26.dp),
            color = NavyCard,
            border = BorderStroke(2.dp, GoldRoyal),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier.padding(22.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Icon(
                    imageVector = Icons.Filled.CardGiftcard,
                    contentDescription = "Daily Reward",
                    tint = GoldRoyal,
                    modifier = Modifier.size(52.dp)
                )
                Spacer(Modifier.height(10.dp))
                Text(
                    text = "DAILY REWARDS",
                    style = MaterialTheme.typography.headlineMedium,
                    color = GoldRoyal
                )
                Text(
                    text = "Current Streak: Day ${streak.coerceAtLeast(1)} / 7",
                    style = MaterialTheme.typography.bodyMedium,
                    color = TextSecondary
                )
                Spacer(Modifier.height(16.dp))

                if (claimMessage != null) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(NeonGreen.copy(alpha = 0.14f), RoundedCornerShape(14.dp))
                            .border(1.dp, NeonGreen, RoundedCornerShape(14.dp))
                            .padding(12.dp)
                    ) {
                        Text(
                            text = claimMessage,
                            style = MaterialTheme.typography.titleMedium,
                            color = NeonGreen,
                            textAlign = TextAlign.Center,
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                    Spacer(Modifier.height(16.dp))
                }

                NeonArcadeButton(
                    onClick = onClaim,
                    enabled = dailyAvailable && claimMessage == null,
                    gradientStart = Color(0xFFFFCA28),
                    gradientEnd = Color(0xFFFF8F00),
                    borderColor = GoldRoyal,
                    testTag = "daily_claim_button",
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = if (dailyAvailable && claimMessage == null) "CLAIM TODAY'S GIFT" else "CLAIMED FOR TODAY",
                        color = if (dailyAvailable && claimMessage == null) NavyDeep else TextSecondary,
                        style = MaterialTheme.typography.labelLarge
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
