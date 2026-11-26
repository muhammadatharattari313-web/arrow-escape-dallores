package com.example.data

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "arrow_escape_progress")

data class PlayerProgress(
    val highestUnlockedLevel: Int = 1,
    val selectedLevel: Int = 1,
    val coins: Int = 150,
    val hints: Int = 5,
    val levelStars: Map<Int, Int> = emptyMap(),
    val soundEnabled: Boolean = true,
    val musicEnabled: Boolean = true,
    val vibrationEnabled: Boolean = true,
    val lastDailyClaimDay: Long = -1L,
    val dailyStreak: Int = 0,
    val princessRescued: Boolean = false
) {
    val totalStars: Int get() = levelStars.values.sum()
    val completedLevelsCount: Int get() = levelStars.size
}

class GameRepository(private val context: Context) {

    private object Keys {
        val HIGHEST_UNLOCKED = intPreferencesKey("highest_unlocked_level")
        val SELECTED_LEVEL = intPreferencesKey("selected_level")
        val COINS = intPreferencesKey("coins")
        val HINTS = intPreferencesKey("hints")
        val LEVEL_STARS = stringPreferencesKey("level_stars_encoded")
        val SOUND_ENABLED = booleanPreferencesKey("sound_enabled")
        val MUSIC_ENABLED = booleanPreferencesKey("music_enabled")
        val VIBRATION_ENABLED = booleanPreferencesKey("vibration_enabled")
        val LAST_DAILY_DAY = longPreferencesKey("last_daily_claim_day")
        val DAILY_STREAK = intPreferencesKey("daily_streak")
        val PRINCESS_RESCUED = booleanPreferencesKey("princess_rescued")
    }

    val progressFlow: Flow<PlayerProgress> = context.dataStore.data.map { prefs ->
        PlayerProgress(
            highestUnlockedLevel = prefs[Keys.HIGHEST_UNLOCKED] ?: 1,
            selectedLevel = prefs[Keys.SELECTED_LEVEL] ?: 1,
            coins = prefs[Keys.COINS] ?: 150,
            hints = prefs[Keys.HINTS] ?: 5,
            levelStars = decodeStars(prefs[Keys.LEVEL_STARS] ?: ""),
            soundEnabled = prefs[Keys.SOUND_ENABLED] ?: true,
            musicEnabled = prefs[Keys.MUSIC_ENABLED] ?: true,
            vibrationEnabled = prefs[Keys.VIBRATION_ENABLED] ?: true,
            lastDailyClaimDay = prefs[Keys.LAST_DAILY_DAY] ?: -1L,
            dailyStreak = prefs[Keys.DAILY_STREAK] ?: 0,
            princessRescued = prefs[Keys.PRINCESS_RESCUED] ?: false
        )
    }

    suspend fun recordLevelComplete(
        level: Int,
        starsEarned: Int,
        coinsEarned: Int,
        bonusHint: Int = 0
    ) {
        context.dataStore.edit { prefs ->
            val currentStars = decodeStars(prefs[Keys.LEVEL_STARS] ?: "").toMutableMap()
            val prevStars = currentStars[level] ?: 0
            if (starsEarned > prevStars) {
                currentStars[level] = starsEarned
                prefs[Keys.LEVEL_STARS] = encodeStars(currentStars)
            }
            val currentHighest = prefs[Keys.HIGHEST_UNLOCKED] ?: 1
            val nextLevel = level + 1
            if (nextLevel > currentHighest) {
                prefs[Keys.HIGHEST_UNLOCKED] = nextLevel
            }
            prefs[Keys.SELECTED_LEVEL] = nextLevel
            prefs[Keys.COINS] = (prefs[Keys.COINS] ?: 150) + coinsEarned
            if (bonusHint > 0) {
                prefs[Keys.HINTS] = (prefs[Keys.HINTS] ?: 5) + bonusHint
            }
            if (level >= 2000) {
                prefs[Keys.PRINCESS_RESCUED] = true
            }
        }
    }

    suspend fun setSelectedLevel(level: Int) {
        context.dataStore.edit { prefs ->
            prefs[Keys.SELECTED_LEVEL] = level
        }
    }

    suspend fun consumeHintOrCoins(hintCostCoins: Int = 25): Boolean {
        var success = false
        context.dataStore.edit { prefs ->
            val hints = prefs[Keys.HINTS] ?: 5
            val coins = prefs[Keys.COINS] ?: 150
            if (hints > 0) {
                prefs[Keys.HINTS] = hints - 1
                success = true
            } else if (coins >= hintCostCoins) {
                prefs[Keys.COINS] = coins - hintCostCoins
                success = true
            }
        }
        return success
    }

    suspend fun spendCoins(amount: Int): Boolean {
        var success = false
        context.dataStore.edit { prefs ->
            val coins = prefs[Keys.COINS] ?: 150
            if (coins >= amount) {
                prefs[Keys.COINS] = coins - amount
                success = true
            }
        }
        return success
    }

    suspend fun claimDailyReward(epochDay: Long): Pair<Int, Int>? {
        var reward: Pair<Int, Int>? = null
        context.dataStore.edit { prefs ->
            val lastDay = prefs[Keys.LAST_DAILY_DAY] ?: -1L
            if (lastDay == epochDay) return@edit
            val prevStreak = prefs[Keys.DAILY_STREAK] ?: 0
            val newStreak = if (lastDay == epochDay - 1L) (prevStreak % 7) + 1 else 1
            val coinReward = 50 + (newStreak - 1) * 25
            val hintReward = if (newStreak >= 5) 2 else 1

            prefs[Keys.LAST_DAILY_DAY] = epochDay
            prefs[Keys.DAILY_STREAK] = newStreak
            prefs[Keys.COINS] = (prefs[Keys.COINS] ?: 150) + coinReward
            prefs[Keys.HINTS] = (prefs[Keys.HINTS] ?: 5) + hintReward
            reward = coinReward to hintReward
        }
        return reward
    }

    suspend fun setSoundEnabled(enabled: Boolean) {
        context.dataStore.edit { it[Keys.SOUND_ENABLED] = enabled }
    }

    suspend fun setMusicEnabled(enabled: Boolean) {
        context.dataStore.edit { it[Keys.MUSIC_ENABLED] = enabled }
    }

    suspend fun setVibrationEnabled(enabled: Boolean) {
        context.dataStore.edit { it[Keys.VIBRATION_ENABLED] = enabled }
    }

    suspend fun resetAllProgress() {
        context.dataStore.edit { prefs ->
            prefs[Keys.HIGHEST_UNLOCKED] = 1
            prefs[Keys.SELECTED_LEVEL] = 1
            prefs[Keys.COINS] = 150
            prefs[Keys.HINTS] = 5
            prefs[Keys.LEVEL_STARS] = ""
            prefs[Keys.LAST_DAILY_DAY] = -1L
            prefs[Keys.DAILY_STREAK] = 0
            prefs[Keys.PRINCESS_RESCUED] = false
        }
    }

    private fun encodeStars(map: Map<Int, Int>): String {
        if (map.isEmpty()) return ""
        return map.entries.joinToString(",") { "${it.key}:${it.value}" }
    }

    private fun decodeStars(encoded: String): Map<Int, Int> {
        if (encoded.isBlank()) return emptyMap()
        val result = HashMap<Int, Int>()
        for (entry in encoded.split(",")) {
            val parts = entry.split(":")
            if (parts.size == 2) {
                val lvl = parts[0].toIntOrNull()
                val stars = parts[1].toIntOrNull()
                if (lvl != null && stars != null) {
                    result[lvl] = stars.coerceIn(1, 3)
                }
            }
        }
        return result
    }
}
