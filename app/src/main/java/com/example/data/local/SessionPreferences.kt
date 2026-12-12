package com.example.data.local

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.model.TtsEngineMode
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.ayanDataStore: DataStore<Preferences> by preferencesDataStore(name = "ayan_session")

class SessionPreferences(private val context: Context) {
  private val loggedInUserIdKey = longPreferencesKey("logged_in_user_id")
  private val darkModeKey = booleanPreferencesKey("dark_mode_enabled")
  private val engineModeKey = stringPreferencesKey("preferred_engine_mode")

  val loggedInUserId: Flow<Long?> = context.ayanDataStore.data.map { prefs ->
    prefs[loggedInUserIdKey]?.takeIf { it > 0L }
  }

  val darkModeEnabled: Flow<Boolean?> = context.ayanDataStore.data.map { prefs ->
    prefs[darkModeKey]
  }

  val preferredEngineMode: Flow<TtsEngineMode> = context.ayanDataStore.data.map { prefs ->
    TtsEngineMode.fromName(prefs[engineModeKey] ?: TtsEngineMode.DEVICE_TTS.name)
  }

  suspend fun setLoggedInUserId(userId: Long?) {
    context.ayanDataStore.edit { prefs ->
      if (userId == null || userId <= 0L) {
        prefs.remove(loggedInUserIdKey)
      } else {
        prefs[loggedInUserIdKey] = userId
      }
    }
  }

  suspend fun setDarkModeEnabled(enabled: Boolean) {
    context.ayanDataStore.edit { prefs ->
      prefs[darkModeKey] = enabled
    }
  }

  suspend fun setPreferredEngineMode(mode: TtsEngineMode) {
    context.ayanDataStore.edit { prefs ->
      prefs[engineModeKey] = mode.name
    }
  }
}
