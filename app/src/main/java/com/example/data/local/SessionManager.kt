package com.example.data.local

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "eproject_prefs")

class SessionManager(private val context: Context) {
  companion object {
    private val KEY_CURRENT_USER_ID = longPreferencesKey("current_user_id")
    private val KEY_DARK_MODE = booleanPreferencesKey("dark_mode")
    private val KEY_FOCUS_MODE = booleanPreferencesKey("focus_mode")
  }

  val currentUserIdFlow: Flow<Long?> =
    context.dataStore.data.map { prefs ->
      prefs[KEY_CURRENT_USER_ID]?.takeIf { it > 0L }
    }

  val darkModeFlow: Flow<Boolean?> =
    context.dataStore.data.map { prefs -> prefs[KEY_DARK_MODE] }

  val focusModeFlow: Flow<Boolean> =
    context.dataStore.data.map { prefs -> prefs[KEY_FOCUS_MODE] ?: false }

  suspend fun saveSession(userId: Long) {
    context.dataStore.edit { prefs -> prefs[KEY_CURRENT_USER_ID] = userId }
  }

  suspend fun clearSession() {
    context.dataStore.edit { prefs -> prefs.remove(KEY_CURRENT_USER_ID) }
  }

  suspend fun setDarkMode(enabled: Boolean?) {
    context.dataStore.edit { prefs ->
      if (enabled == null) prefs.remove(KEY_DARK_MODE) else prefs[KEY_DARK_MODE] = enabled
    }
  }

  suspend fun setFocusMode(enabled: Boolean) {
    context.dataStore.edit { prefs -> prefs[KEY_FOCUS_MODE] = enabled }
  }
}
