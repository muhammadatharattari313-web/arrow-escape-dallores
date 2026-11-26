package com.example

import android.graphics.Color
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.example.ui.screens.GameplayScreen
import com.example.ui.screens.LevelSelectScreen
import com.example.ui.screens.MainMenuScreen
import com.example.ui.screens.SettingsScreen
import com.example.ui.screens.SplashScreen
import com.example.ui.screens.StoryMapScreen
import com.example.ui.theme.ArrowEscapeTheme
import com.example.viewmodel.GameViewModel
import com.google.android.gms.ads.MobileAds

object Routes {
    const val SPLASH = "splash"
    const val MAIN_MENU = "main_menu"
    const val GAMEPLAY = "gameplay"
    const val LEVEL_SELECT = "level_select"
    const val STORY_MAP = "story_map"
    const val SETTINGS = "settings"
}

class MainActivity : ComponentActivity() {

    private val viewModel: GameViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        try {
            MobileAds.initialize(this) {}
        } catch (_: Throwable) {
            // Safe fallback if Play Services is unavailable
        }
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.dark(Color.TRANSPARENT),
            navigationBarStyle = SystemBarStyle.dark(Color.TRANSPARENT)
        )
        setContent {
            ArrowEscapeTheme {
                ArrowEscapeApp(viewModel = viewModel)
            }
        }
    }

    override fun onStart() {
        super.onStart()
        viewModel.onAppForeground()
    }

    override fun onStop() {
        super.onStop()
        viewModel.onAppBackground()
    }
}

@Composable
fun ArrowEscapeApp(viewModel: GameViewModel) {
    val navController = rememberNavController()
    val progress by viewModel.progress.collectAsStateWithLifecycle()
    val gameplayState by viewModel.gameplayState.collectAsStateWithLifecycle()
    val dailyMessage by viewModel.dailyRewardMessage.collectAsStateWithLifecycle()

    NavHost(
        navController = navController,
        startDestination = Routes.SPLASH
    ) {
        composable(Routes.SPLASH) {
            SplashScreen(
                onFinished = {
                    navController.navigate(Routes.MAIN_MENU) {
                        popUpTo(Routes.SPLASH) { inclusive = true }
                    }
                }
            )
        }

        composable(Routes.MAIN_MENU) {
            MainMenuScreen(
                progress = progress,
                dailyAvailable = viewModel.isDailyRewardAvailable(),
                dailyMessage = dailyMessage,
                onPlayClick = { level ->
                    viewModel.soundManager.playButtonClick()
                    viewModel.startLevel(level)
                    navController.navigate(Routes.GAMEPLAY)
                },
                onLevelsClick = {
                    viewModel.soundManager.playButtonClick()
                    navController.navigate(Routes.LEVEL_SELECT)
                },
                onStoryMapClick = {
                    viewModel.soundManager.playButtonClick()
                    navController.navigate(Routes.STORY_MAP)
                },
                onSettingsClick = {
                    viewModel.soundManager.playButtonClick()
                    navController.navigate(Routes.SETTINGS)
                },
                onClaimDailyReward = { viewModel.claimDailyReward() },
                onDismissDailyMessage = { viewModel.clearDailyRewardMessage() }
            )
        }

        composable(Routes.GAMEPLAY) {
            GameplayScreen(
                state = gameplayState,
                progress = progress,
                onArrowTapped = { id -> viewModel.onArrowTapped(id) },
                onHintClick = { viewModel.useHint() },
                onUndoClick = { viewModel.undoLastMove() },
                onRestartClick = { viewModel.restartLevel() },
                onPauseClick = { viewModel.pauseGame() },
                onResumeClick = { viewModel.resumeGame() },
                onNextLevelClick = {
                    viewModel.soundManager.playButtonClick()
                    viewModel.startLevel(gameplayState.levelNumber + 1)
                },
                onReviveClick = { viewModel.reviveWithCoins() },
                onToggleSound = { viewModel.toggleSound(it) },
                onToggleMusic = { viewModel.toggleMusic(it) },
                onExitToMenu = {
                    viewModel.soundManager.playButtonClick()
                    navController.popBackStack(Routes.MAIN_MENU, inclusive = false)
                }
            )
        }

        composable(Routes.LEVEL_SELECT) {
            LevelSelectScreen(
                progress = progress,
                onSelectLevel = { level ->
                    viewModel.soundManager.playButtonClick()
                    viewModel.startLevel(level)
                    navController.navigate(Routes.GAMEPLAY)
                },
                onBack = {
                    viewModel.soundManager.playButtonClick()
                    navController.popBackStack()
                }
            )
        }

        composable(Routes.STORY_MAP) {
            StoryMapScreen(
                progress = progress,
                onPlayLevel = { level ->
                    viewModel.soundManager.playButtonClick()
                    viewModel.startLevel(level)
                    navController.navigate(Routes.GAMEPLAY)
                },
                onBack = {
                    viewModel.soundManager.playButtonClick()
                    navController.popBackStack()
                }
            )
        }

        composable(Routes.SETTINGS) {
            SettingsScreen(
                progress = progress,
                onToggleSound = { viewModel.toggleSound(it) },
                onToggleMusic = { viewModel.toggleMusic(it) },
                onToggleVibration = { viewModel.toggleVibration(it) },
                onResetProgress = { viewModel.resetProgress() },
                onBack = {
                    viewModel.soundManager.playButtonClick()
                    navController.popBackStack()
                }
            )
        }
    }
}
