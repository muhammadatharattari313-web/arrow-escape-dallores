package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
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
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.VolumeUp
import androidx.compose.material.icons.filled.DeleteForever
import androidx.compose.material.icons.filled.HelpOutline
import androidx.compose.material.icons.filled.MusicNote
import androidx.compose.material.icons.filled.Vibration
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import com.example.data.PlayerProgress
import com.example.ui.components.NeonArcadeButton
import com.example.ui.theme.NavyCard
import com.example.ui.theme.NavyDeep
import com.example.ui.theme.NavyElevated
import com.example.ui.theme.NeonCoral
import com.example.ui.theme.NeonCyan
import com.example.ui.theme.NeonGreen
import com.example.ui.theme.NeonPink
import com.example.ui.theme.NeonPurple
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary

@Composable
fun SettingsScreen(
    progress: PlayerProgress,
    onToggleSound: (Boolean) -> Unit,
    onToggleMusic: (Boolean) -> Unit,
    onToggleVibration: (Boolean) -> Unit,
    onResetProgress: () -> Unit,
    onBack: () -> Unit
) {
    BackHandler(onBack = onBack)

    var showResetConfirm by remember { mutableStateOf(false) }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(NavyDeep)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .safeDrawingPadding()
                .padding(horizontal = 18.dp, vertical = 12.dp)
                .widthIn(max = 580.dp)
                .align(Alignment.TopCenter)
                .verticalScroll(rememberScrollState())
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(
                    onClick = onBack,
                    modifier = Modifier
                        .size(48.dp)
                        .testTag("settings_back_button")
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
                Text(
                    text = "SETTINGS",
                    style = MaterialTheme.typography.headlineMedium,
                    color = TextPrimary
                )
            }

            Spacer(Modifier.height(18.dp))

            // Audio & Haptics Card
            Surface(
                shape = RoundedCornerShape(22.dp),
                color = NavyCard,
                border = BorderStroke(1.5.dp, NeonCyan.copy(alpha = 0.45f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    SettingsToggleRow(
                        title = "Sound Effects",
                        subtitle = "Neon swooshes, bumps, and chimes",
                        icon = Icons.AutoMirrored.Filled.VolumeUp,
                        accentColor = NeonGreen,
                        checked = progress.soundEnabled,
                        testTag = "settings_sound_switch",
                        onCheckedChange = onToggleSound
                    )
                    Spacer(Modifier.height(12.dp))
                    SettingsToggleRow(
                        title = "Background Music",
                        subtitle = "Ambient 2D synthwave melody",
                        icon = Icons.Filled.MusicNote,
                        accentColor = NeonCyan,
                        checked = progress.musicEnabled,
                        testTag = "settings_music_switch",
                        onCheckedChange = onToggleMusic
                    )
                    Spacer(Modifier.height(12.dp))
                    SettingsToggleRow(
                        title = "Haptic Vibration",
                        subtitle = "Tactile feedback on arrow escape & bump",
                        icon = Icons.Filled.Vibration,
                        accentColor = NeonPink,
                        checked = progress.vibrationEnabled,
                        testTag = "settings_vibration_switch",
                        onCheckedChange = onToggleVibration
                    )
                }
            }

            Spacer(Modifier.height(16.dp))

            // 2D How To Play Guide Card
            Surface(
                shape = RoundedCornerShape(22.dp),
                color = NavyCard,
                border = BorderStroke(1.5.dp, NeonPurple.copy(alpha = 0.55f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Filled.HelpOutline,
                            contentDescription = null,
                            tint = NeonPurple
                        )
                        Spacer(Modifier.width(8.dp))
                        Text(
                            text = "How to Play Arrow Escape",
                            style = MaterialTheme.typography.titleLarge,
                            color = TextPrimary
                        )
                    }
                    Spacer(Modifier.height(10.dp))
                    Text(
                        text = "• Tap any neon arrow to launch it out in the direction its arrowhead points.\n" +
                                "• An arrow can only escape if the straight path in front of its head has NO other arrows blocking it.\n" +
                                "• Tapping a blocked arrow costs 1 Heart (3 Hearts per level).\n" +
                                "• Clear all arrows to win Stars, Coins, and advance toward Level 2,000 to rescue the Princess!",
                        style = MaterialTheme.typography.bodyMedium,
                        color = TextSecondary
                    )
                }
            }

            Spacer(Modifier.height(18.dp))

            // Reset Progress
            NeonArcadeButton(
                onClick = { showResetConfirm = true },
                gradientStart = NavyElevated,
                gradientEnd = NavyCard,
                borderColor = NeonCoral,
                testTag = "settings_reset_button",
                modifier = Modifier.fillMaxWidth()
            ) {
                Icon(Icons.Filled.DeleteForever, contentDescription = null, tint = NeonCoral)
                Spacer(Modifier.width(8.dp))
                Text(
                    text = "Reset All Local Progress",
                    style = MaterialTheme.typography.labelLarge,
                    color = NeonCoral
                )
            }

            Spacer(Modifier.height(18.dp))

            Text(
                text = "Arrow Escape – Neon Puzzle Adventure v1.0 • 100% 2D Offline Native Android",
                style = MaterialTheme.typography.bodyMedium,
                color = TextSecondary
            )
        }
    }

    if (showResetConfirm) {
        AlertDialog(
            onDismissRequest = { showResetConfirm = false },
            containerColor = NavyCard,
            title = { Text("Reset Progress?", color = TextPrimary) },
            text = {
                Text(
                    "This will reset all unlocked levels, stars, coins, and story progress back to Level 1.",
                    color = TextSecondary
                )
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        showResetConfirm = false
                        onResetProgress()
                    },
                    colors = ButtonDefaults.textButtonColors(contentColor = NeonCoral)
                ) {
                    Text("Reset")
                }
            },
            dismissButton = {
                TextButton(onClick = { showResetConfirm = false }) {
                    Text("Cancel", color = NeonCyan)
                }
            }
        )
    }
}

@Composable
private fun SettingsToggleRow(
    title: String,
    subtitle: String,
    icon: ImageVector,
    accentColor: Color,
    checked: Boolean,
    testTag: String,
    onCheckedChange: (Boolean) -> Unit
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Row(
            modifier = Modifier.weight(1f),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(accentColor.copy(alpha = 0.16f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(icon, contentDescription = title, tint = accentColor)
            }
            Spacer(Modifier.width(12.dp))
            Column {
                Text(title, style = MaterialTheme.typography.titleMedium, color = TextPrimary)
                Text(subtitle, style = MaterialTheme.typography.bodyMedium, color = TextSecondary)
            }
        }
        Switch(
            checked = checked,
            onCheckedChange = onCheckedChange,
            modifier = Modifier.testTag(testTag),
            colors = SwitchDefaults.colors(
                checkedThumbColor = NavyDeep,
                checkedTrackColor = accentColor
            )
        )
    }
}
