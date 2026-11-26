package com.example.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.audio.SoundManager
import com.example.data.GameRepository
import com.example.data.PlayerProgress
import com.example.engine.PuzzleEngine
import com.example.engine.PuzzleGenerator
import com.example.model.ArrowEntity
import com.example.model.DifficultyTier
import com.example.model.GridPos
import com.example.model.NeonColor
import com.example.model.PuzzleLevel
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

enum class PlayStatus {
    PLAYING,
    PAUSED,
    VICTORY,
    GAME_OVER
}

data class ExitingArrowState(
    val arrow: ArrowEntity,
    val startTimeMs: Long
)

data class ParticleBurstEvent(
    val id: Long,
    val cell: GridPos,
    val color: NeonColor,
    val isCollision: Boolean
)

data class GameplayUiState(
    val levelNumber: Int = 1,
    val cols: Int = 5,
    val rows: Int = 5,
    val tier: DifficultyTier = DifficultyTier.EASY,
    val isChallenge: Boolean = false,
    val totalArrowCount: Int = 5,
    val activeArrows: List<ArrowEntity> = emptyList(),
    val exitingArrows: List<ExitingArrowState> = emptyList(),
    val undoStack: List<List<ArrowEntity>> = emptyList(),
    val moves: Int = 0,
    val hearts: Int = 3,
    val maxHearts: Int = 3,
    val mistakes: Int = 0,
    val hintArrowId: Int? = null,
    val blockedArrowId: Int? = null,
    val blockedTimestampMs: Long = 0L,
    val burstEvent: ParticleBurstEvent? = null,
    val status: PlayStatus = PlayStatus.PLAYING,
    val earnedStars: Int = 0,
    val earnedCoins: Int = 0,
    val earnedBonusHint: Int = 0,
    val statusBannerMessage: String? = null
)

class GameViewModel(application: Application) : AndroidViewModel(application) {

    private val repository = GameRepository(application.applicationContext)
    val soundManager = SoundManager(application.applicationContext)

    val progress: StateFlow<PlayerProgress> = repository.progressFlow
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = PlayerProgress()
        )

    private val _gameplayState = MutableStateFlow(GameplayUiState())
    val gameplayState: StateFlow<GameplayUiState> = _gameplayState.asStateFlow()

    private val _dailyRewardMessage = MutableStateFlow<String?>(null)
    val dailyRewardMessage: StateFlow<String?> = _dailyRewardMessage.asStateFlow()

    private var burstCounter = 0L

    init {
        viewModelScope.launch {
            repository.progressFlow.collect { prog ->
                soundManager.updateSettings(
                    sound = prog.soundEnabled,
                    music = prog.musicEnabled,
                    vibration = prog.vibrationEnabled
                )
            }
        }
    }

    fun onAppForeground() {
        if (progress.value.musicEnabled) {
            soundManager.startMusic()
        }
    }

    fun onAppBackground() {
        soundManager.stopMusic()
    }

    fun startLevel(levelNumber: Int) {
        val level: PuzzleLevel = PuzzleGenerator.generateLevel(levelNumber)
        viewModelScope.launch {
            repository.setSelectedLevel(level.levelNumber)
        }
        _gameplayState.value = GameplayUiState(
            levelNumber = level.levelNumber,
            cols = level.cols,
            rows = level.rows,
            tier = level.tier,
            isChallenge = level.isChallenge,
            totalArrowCount = level.arrows.size,
            activeArrows = level.arrows,
            exitingArrows = emptyList(),
            undoStack = emptyList(),
            moves = 0,
            hearts = 3,
            maxHearts = 3,
            mistakes = 0,
            hintArrowId = null,
            blockedArrowId = null,
            status = PlayStatus.PLAYING,
            statusBannerMessage = if (level.levelNumber == 2000) {
                "Final Battle! Break the Evil Queen's seal!"
            } else if (level.isChallenge) {
                "Challenge Stage! Bonus rewards await!"
            } else null
        )
    }

    fun restartLevel() {
        soundManager.playButtonClick()
        startLevel(_gameplayState.value.levelNumber)
    }

    fun pauseGame() {
        soundManager.playButtonClick()
        _gameplayState.update {
            if (it.status == PlayStatus.PLAYING) it.copy(status = PlayStatus.PAUSED) else it
        }
    }

    fun resumeGame() {
        soundManager.playButtonClick()
        _gameplayState.update {
            if (it.status == PlayStatus.PAUSED) it.copy(status = PlayStatus.PLAYING) else it
        }
    }

    fun onArrowTapped(arrowId: Int) {
        val state = _gameplayState.value
        if (state.status != PlayStatus.PLAYING) return
        val tappedArrow = state.activeArrows.firstOrNull { it.id == arrowId } ?: return

        val collision = PuzzleEngine.findBlockingCollision(
            activeArrows = state.activeArrows,
            targetArrowId = arrowId,
            cols = state.cols,
            rows = state.rows
        )

        if (collision == null) {
            // Path is clear! Slide arrow out and award progress
            soundManager.playExitSwoosh()
            val now = System.currentTimeMillis()
            val updatedActive = state.activeArrows.filter { it.id != arrowId }
            val updatedUndo = state.undoStack + listOf(state.activeArrows)
            val exiting = ExitingArrowState(tappedArrow, now)
            burstCounter++
            val burst = ParticleBurstEvent(
                id = burstCounter,
                cell = tappedArrow.head,
                color = tappedArrow.color,
                isCollision = false
            )

            _gameplayState.update {
                it.copy(
                    activeArrows = updatedActive,
                    exitingArrows = it.exitingArrows + exiting,
                    undoStack = updatedUndo,
                    moves = it.moves + 1,
                    hintArrowId = if (it.hintArrowId == arrowId) null else it.hintArrowId,
                    blockedArrowId = null,
                    burstEvent = burst,
                    statusBannerMessage = null
                )
            }

            // Clean up finished exit animation after 380ms
            viewModelScope.launch {
                delay(380L)
                _gameplayState.update { current ->
                    current.copy(exitingArrows = current.exitingArrows.filterNot { it.startTimeMs == now && it.arrow.id == arrowId })
                }
            }

            if (updatedActive.isEmpty()) {
                handleVictory()
            }
        } else {
            // Blocked! Shake arrow, flash collision cell, lose 1 heart
            soundManager.playBlockedBump()
            val now = System.currentTimeMillis()
            val newHearts = (state.hearts - 1).coerceAtLeast(0)
            val newMistakes = state.mistakes + 1
            burstCounter++
            val burst = ParticleBurstEvent(
                id = burstCounter,
                cell = collision.second,
                color = NeonColor.CORAL,
                isCollision = true
            )

            _gameplayState.update {
                it.copy(
                    moves = it.moves + 1,
                    hearts = newHearts,
                    mistakes = newMistakes,
                    blockedArrowId = arrowId,
                    blockedTimestampMs = now,
                    burstEvent = burst,
                    statusBannerMessage = "Path blocked! Tap clear arrows first."
                )
            }

            if (newHearts <= 0) {
                viewModelScope.launch {
                    delay(280L)
                    soundManager.playGameOverTone()
                    _gameplayState.update { it.copy(status = PlayStatus.GAME_OVER) }
                }
            } else {
                viewModelScope.launch {
                    delay(350L)
                    _gameplayState.update { current ->
                        if (current.blockedTimestampMs == now) {
                            current.copy(blockedArrowId = null)
                        } else current
                    }
                }
            }
        }
    }

    private fun handleVictory() {
        val state = _gameplayState.value
        val stars = when {
            state.mistakes == 0 -> 3
            state.mistakes == 1 -> 2
            else -> 1
        }
        val baseCoins = 15 + (state.tier.ordinal * 5)
        val challengeBonus = if (state.isChallenge) 25 else 0
        val bossBonus = if (state.levelNumber == 2000) 500 else 0
        val coinsEarned = baseCoins + challengeBonus + bossBonus + (stars * 5)
        val bonusHint = if (state.isChallenge) 1 else 0

        viewModelScope.launch {
            delay(260L)
            soundManager.playVictoryFanfare()
            repository.recordLevelComplete(
                level = state.levelNumber,
                starsEarned = stars,
                coinsEarned = coinsEarned,
                bonusHint = bonusHint
            )
            _gameplayState.update {
                it.copy(
                    status = PlayStatus.VICTORY,
                    earnedStars = stars,
                    earnedCoins = coinsEarned,
                    earnedBonusHint = bonusHint
                )
            }
        }
    }

    fun undoLastMove() {
        val state = _gameplayState.value
        if (state.status != PlayStatus.PLAYING || state.undoStack.isEmpty()) return
        soundManager.playButtonClick()
        val previousArrows = state.undoStack.last()
        _gameplayState.update {
            it.copy(
                activeArrows = previousArrows,
                undoStack = it.undoStack.dropLast(1),
                hintArrowId = null,
                statusBannerMessage = null
            )
        }
    }

    fun useHint() {
        val state = _gameplayState.value
        if (state.status != PlayStatus.PLAYING || state.activeArrows.isEmpty()) return
        if (state.hintArrowId != null) return

        viewModelScope.launch {
            val consumed = repository.consumeHintOrCoins(hintCostCoins = 25)
            if (!consumed) {
                soundManager.playBlockedBump()
                _gameplayState.update {
                    it.copy(statusBannerMessage = "Need 25 coins or a hint! Claim Daily Reward on Menu.")
                }
                return@launch
            }
            val suggestedId = PuzzleEngine.findHintArrowId(
                activeArrows = state.activeArrows,
                cols = state.cols,
                rows = state.rows
            )
            if (suggestedId != null) {
                soundManager.playHintChime()
                _gameplayState.update {
                    it.copy(
                        hintArrowId = suggestedId,
                        statusBannerMessage = "Tap the glowing arrow!"
                    )
                }
            }
        }
    }

    fun reviveWithCoins() {
        val state = _gameplayState.value
        if (state.status != PlayStatus.GAME_OVER) return
        viewModelScope.launch {
            if (repository.spendCoins(50)) {
                soundManager.playCoinClaim()
                _gameplayState.update {
                    it.copy(
                        hearts = 1,
                        status = PlayStatus.PLAYING,
                        blockedArrowId = null,
                        statusBannerMessage = "Revived! +1 Heart restored."
                    )
                }
            } else {
                soundManager.playBlockedBump()
                _gameplayState.update {
                    it.copy(statusBannerMessage = "Not enough coins (50 needed).")
                }
            }
        }
    }

    fun isDailyRewardAvailable(): Boolean {
        val today = System.currentTimeMillis() / 86_400_000L
        return progress.value.lastDailyClaimDay != today
    }

    fun claimDailyReward() {
        val today = System.currentTimeMillis() / 86_400_000L
        viewModelScope.launch {
            val result = repository.claimDailyReward(today)
            if (result != null) {
                soundManager.playCoinClaim()
                _dailyRewardMessage.value = "+${result.first} Coins & +${result.second} Hint claimed!"
            } else {
                _dailyRewardMessage.value = "Today's reward already claimed! Come back tomorrow."
            }
        }
    }

    fun clearDailyRewardMessage() {
        _dailyRewardMessage.value = null
    }

    fun toggleSound(enabled: Boolean) {
        viewModelScope.launch { repository.setSoundEnabled(enabled) }
    }

    fun toggleMusic(enabled: Boolean) {
        viewModelScope.launch { repository.setMusicEnabled(enabled) }
    }

    fun toggleVibration(enabled: Boolean) {
        viewModelScope.launch { repository.setVibrationEnabled(enabled) }
    }

    fun resetProgress() {
        soundManager.playButtonClick()
        viewModelScope.launch { repository.resetAllProgress() }
    }

    override fun onCleared() {
        super.onCleared()
        soundManager.stopMusic()
    }
}
