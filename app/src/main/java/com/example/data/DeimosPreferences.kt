package com.example.data

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.deimosDataStore: DataStore<Preferences> by preferencesDataStore(name = "deimos_prefs")

data class DeimosSettingsState(
    val isDarkMonochrome: Boolean = false,
    val isAiEnabled: Boolean = true
)

class DeimosPreferences(private val context: Context) {
    private val darkModeKey = booleanPreferencesKey("dark_monochrome_mode")
    private val aiEnabledKey = booleanPreferencesKey("ai_assistant_enabled")

    val settingsFlow: Flow<DeimosSettingsState> = context.deimosDataStore.data.map { prefs ->
        DeimosSettingsState(
            isDarkMonochrome = prefs[darkModeKey] ?: false,
            isAiEnabled = prefs[aiEnabledKey] ?: true
        )
    }

    suspend fun setDarkMonochrome(enabled: Boolean) {
        context.deimosDataStore.edit { it[darkModeKey] = enabled }
    }

    suspend fun setAiEnabled(enabled: Boolean) {
        context.deimosDataStore.edit { it[aiEnabledKey] = enabled }
    }
}
