package com.example.data.local

import android.content.Context
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.dataStore by preferencesDataStore(name = "mubasher_prefs")

data class AppPreferences(
  val darkMode: Boolean = true,
  val autoRefresh: Boolean = true,
  val autoPlay: Boolean = true,
  val keepScreenOn: Boolean = true,
)

class UserPreferences(private val context: Context) {
  private val darkModeKey = booleanPreferencesKey("dark_mode")
  private val autoRefreshKey = booleanPreferencesKey("auto_refresh")
  private val autoPlayKey = booleanPreferencesKey("auto_play")
  private val keepScreenOnKey = booleanPreferencesKey("keep_screen_on")

  val preferencesFlow: Flow<AppPreferences> =
    context.dataStore.data.map { prefs ->
      AppPreferences(
        darkMode = prefs[darkModeKey] ?: true,
        autoRefresh = prefs[autoRefreshKey] ?: true,
        autoPlay = prefs[autoPlayKey] ?: true,
        keepScreenOn = prefs[keepScreenOnKey] ?: true,
      )
    }

  suspend fun setDarkMode(enabled: Boolean) {
    context.dataStore.edit { it[darkModeKey] = enabled }
  }

  suspend fun setAutoRefresh(enabled: Boolean) {
    context.dataStore.edit { it[autoRefreshKey] = enabled }
  }

  suspend fun setAutoPlay(enabled: Boolean) {
    context.dataStore.edit { it[autoPlayKey] = enabled }
  }

  suspend fun setKeepScreenOn(enabled: Boolean) {
    context.dataStore.edit { it[keepScreenOnKey] = enabled }
  }
}
