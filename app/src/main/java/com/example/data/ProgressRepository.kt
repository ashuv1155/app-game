package com.example.data

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.core.stringSetPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.ui.theme.ThemePreference
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.fireflyDataStore: DataStore<Preferences> by preferencesDataStore(
    name = "firefly_flow_progress"
)

data class PlayerProgress(
    val completedLevels: Set<Int> = emptySet(),
    val bestMovesByLevel: Map<Int, Int> = emptyMap(),
    val starsByLevel: Map<Int, Int> = emptyMap(),
    val completedDailyDates: Set<String> = emptySet(),
    val soundEnabled: Boolean = true,
    val vibrationEnabled: Boolean = true,
    val tutorialSeen: Boolean = false,
    val themePreference: ThemePreference = ThemePreference.DARK
) {
    val totalStars: Int
        get() = completedLevels.sumOf { id -> (starsByLevel[id] ?: 1).coerceIn(1, 3) }

    fun starsForLevel(levelId: Int): Int =
        if (levelId in completedLevels) (starsByLevel[levelId] ?: 1).coerceIn(1, 3) else 0

    fun isDailySolved(dateKey: String): Boolean = dateKey in completedDailyDates

    fun isLevelUnlocked(levelId: Int): Boolean =
        levelId <= 1 || (levelId - 1) in completedLevels

    fun highestUnlockedLevelId(totalLevels: Int): Int {
        var highest = 1
        for (id in 2..totalLevels) {
            if ((id - 1) in completedLevels) highest = id else break
        }
        return highest
    }
}

class ProgressRepository(private val context: Context) {

    private object Keys {
        val COMPLETED_LEVELS = stringSetPreferencesKey("completed_levels")
        val BEST_MOVES = stringPreferencesKey("best_moves_map")
        val STARS_MAP = stringPreferencesKey("stars_by_level_map")
        val COMPLETED_DAILIES = stringSetPreferencesKey("completed_daily_dates")
        val SOUND_ENABLED = booleanPreferencesKey("sound_enabled")
        val VIBRATION_ENABLED = booleanPreferencesKey("vibration_enabled")
        val TUTORIAL_SEEN = booleanPreferencesKey("tutorial_seen")
        val THEME_PREFERENCE = stringPreferencesKey("theme_preference")
    }

    val progressFlow: Flow<PlayerProgress> = context.fireflyDataStore.data.map { prefs ->
        val completed = prefs[Keys.COMPLETED_LEVELS]
            ?.mapNotNull { it.toIntOrNull() }
            ?.toSet()
            ?: emptySet()

        val bestMoves = decodeIntMap(prefs[Keys.BEST_MOVES].orEmpty())
        val starsMap = decodeIntMap(prefs[Keys.STARS_MAP].orEmpty())
        val dailies = prefs[Keys.COMPLETED_DAILIES] ?: emptySet()
        val themeName = prefs[Keys.THEME_PREFERENCE]
        val theme = ThemePreference.entries.firstOrNull { it.name == themeName }
            ?: ThemePreference.DARK

        PlayerProgress(
            completedLevels = completed,
            bestMovesByLevel = bestMoves,
            starsByLevel = starsMap,
            completedDailyDates = dailies,
            soundEnabled = prefs[Keys.SOUND_ENABLED] ?: true,
            vibrationEnabled = prefs[Keys.VIBRATION_ENABLED] ?: true,
            tutorialSeen = prefs[Keys.TUTORIAL_SEEN] ?: false,
            themePreference = theme
        )
    }

    suspend fun markLevelCompleted(levelId: Int, moves: Int, stars: Int) {
        context.fireflyDataStore.edit { prefs ->
            val currentCompleted = prefs[Keys.COMPLETED_LEVELS]?.toMutableSet() ?: mutableSetOf()
            currentCompleted.add(levelId.toString())
            prefs[Keys.COMPLETED_LEVELS] = currentCompleted

            val currentMoves = decodeIntMap(prefs[Keys.BEST_MOVES].orEmpty()).toMutableMap()
            val prevBest = currentMoves[levelId]
            if (prevBest == null || moves < prevBest) {
                currentMoves[levelId] = moves
            }
            prefs[Keys.BEST_MOVES] = encodeIntMap(currentMoves)

            val currentStars = decodeIntMap(prefs[Keys.STARS_MAP].orEmpty()).toMutableMap()
            val prevStars = currentStars[levelId] ?: 0
            val clampedStars = stars.coerceIn(1, 3)
            if (clampedStars > prevStars) {
                currentStars[levelId] = clampedStars
            }
            prefs[Keys.STARS_MAP] = encodeIntMap(currentStars)
        }
    }

    suspend fun markDailyCompleted(dateKey: String) {
        context.fireflyDataStore.edit { prefs ->
            val current = prefs[Keys.COMPLETED_DAILIES]?.toMutableSet() ?: mutableSetOf()
            current.add(dateKey)
            prefs[Keys.COMPLETED_DAILIES] = current
        }
    }

    suspend fun setSoundEnabled(enabled: Boolean) {
        context.fireflyDataStore.edit { prefs ->
            prefs[Keys.SOUND_ENABLED] = enabled
        }
    }

    suspend fun setVibrationEnabled(enabled: Boolean) {
        context.fireflyDataStore.edit { prefs ->
            prefs[Keys.VIBRATION_ENABLED] = enabled
        }
    }

    suspend fun setTutorialSeen(seen: Boolean) {
        context.fireflyDataStore.edit { prefs ->
            prefs[Keys.TUTORIAL_SEEN] = seen
        }
    }

    suspend fun setThemePreference(preference: ThemePreference) {
        context.fireflyDataStore.edit { prefs ->
            prefs[Keys.THEME_PREFERENCE] = preference.name
        }
    }

    suspend fun resetProgress() {
        context.fireflyDataStore.edit { prefs ->
            prefs.remove(Keys.COMPLETED_LEVELS)
            prefs.remove(Keys.BEST_MOVES)
            prefs.remove(Keys.STARS_MAP)
            prefs.remove(Keys.COMPLETED_DAILIES)
        }
    }

    private fun decodeIntMap(raw: String): Map<Int, Int> {
        if (raw.isBlank()) return emptyMap()
        return raw.split(",")
            .mapNotNull { entry ->
                val parts = entry.split(":")
                if (parts.size == 2) {
                    val id = parts[0].toIntOrNull()
                    val value = parts[1].toIntOrNull()
                    if (id != null && value != null) id to value else null
                } else null
            }
            .toMap()
    }

    private fun encodeIntMap(map: Map<Int, Int>): String =
        map.entries.sortedBy { it.key }.joinToString(",") { "${it.key}:${it.value}" }
}
