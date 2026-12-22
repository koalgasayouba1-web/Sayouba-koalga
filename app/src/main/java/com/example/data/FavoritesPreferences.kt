package com.example.data

import android.content.Context
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.core.stringSetPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.model.FavoriteClub
import com.example.model.ThemeMode
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.footDirectDataStore by preferencesDataStore(name = "footdirect_prefs")

class FavoritesPreferences(private val context: Context) {
    private object Keys {
        val FAVORITE_MATCH_IDS = stringSetPreferencesKey("favorite_match_ids")
        val FAVORITE_CLUBS = stringSetPreferencesKey("favorite_clubs")
        val THEME_MODE = stringPreferencesKey("theme_mode")
        val AUTO_REFRESH = booleanPreferencesKey("auto_refresh")
    }

    val favoriteMatchIds: Flow<Set<String>> = context.footDirectDataStore.data.map { prefs ->
        prefs[Keys.FAVORITE_MATCH_IDS] ?: emptySet()
    }

    val favoriteClubs: Flow<List<FavoriteClub>> = context.footDirectDataStore.data.map { prefs ->
        (prefs[Keys.FAVORITE_CLUBS] ?: emptySet())
            .mapNotNull { FavoriteClub.decode(it) }
            .sortedBy { it.name }
    }

    val themeMode: Flow<ThemeMode> = context.footDirectDataStore.data.map { prefs ->
        val raw = prefs[Keys.THEME_MODE] ?: ThemeMode.DARK.name
        runCatching { ThemeMode.valueOf(raw) }.getOrDefault(ThemeMode.DARK)
    }

    val autoRefreshEnabled: Flow<Boolean> = context.footDirectDataStore.data.map { prefs ->
        prefs[Keys.AUTO_REFRESH] ?: true
    }

    suspend fun toggleFavoriteMatch(matchId: String) {
        context.footDirectDataStore.edit { prefs ->
            val current = prefs[Keys.FAVORITE_MATCH_IDS]?.toMutableSet() ?: mutableSetOf()
            if (!current.add(matchId)) {
                current.remove(matchId)
            }
            prefs[Keys.FAVORITE_MATCH_IDS] = current
        }
    }

    suspend fun toggleFavoriteClub(club: FavoriteClub) {
        context.footDirectDataStore.edit { prefs ->
            val current = prefs[Keys.FAVORITE_CLUBS]?.toMutableSet() ?: mutableSetOf()
            val existing = current.firstOrNull { it.startsWith("${club.id}|") }
            if (existing != null) {
                current.remove(existing)
            } else {
                current.add(club.encode())
            }
            prefs[Keys.FAVORITE_CLUBS] = current
        }
    }

    suspend fun setThemeMode(mode: ThemeMode) {
        context.footDirectDataStore.edit { prefs ->
            prefs[Keys.THEME_MODE] = mode.name
        }
    }

    suspend fun setAutoRefresh(enabled: Boolean) {
        context.footDirectDataStore.edit { prefs ->
            prefs[Keys.AUTO_REFRESH] = enabled
        }
    }
}
