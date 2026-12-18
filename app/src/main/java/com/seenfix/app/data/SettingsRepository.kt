package com.seenfix.app.data

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "seenfix_settings")

class SettingsRepository(private val context: Context) {

    private object Keys {
        val OVERLAY_ENABLED = booleanPreferencesKey("overlay_enabled")
        val OVERLAY_MODE = stringPreferencesKey("overlay_mode")
        val OVERLAY_DURATION_SEC = intPreferencesKey("overlay_duration_sec")
        val AI_PROVIDER = stringPreferencesKey("ai_provider")
        val AI_API_KEY = stringPreferencesKey("ai_api_key")
        val AI_ENDPOINT = stringPreferencesKey("ai_endpoint")
    }

    val overlayEnabled: Flow<Boolean> = context.dataStore.data.map {
        it[Keys.OVERLAY_ENABLED] ?: true
    }

    val overlayMode: Flow<String> = context.dataStore.data.map {
        it[Keys.OVERLAY_MODE] ?: "EXPANDED"
    }

    val overlayDurationSec: Flow<Int> = context.dataStore.data.map {
        it[Keys.OVERLAY_DURATION_SEC] ?: 6
    }

    val aiProvider: Flow<String> = context.dataStore.data.map {
        it[Keys.AI_PROVIDER] ?: "local"
    }

    val aiApiKey: Flow<String> = context.dataStore.data.map {
        it[Keys.AI_API_KEY] ?: ""
    }

    suspend fun setOverlayEnabled(enabled: Boolean) {
        context.dataStore.edit { it[Keys.OVERLAY_ENABLED] = enabled }
    }

    suspend fun setOverlayMode(mode: String) {
        context.dataStore.edit { it[Keys.OVERLAY_MODE] = mode }
    }

    suspend fun setOverlayDurationSec(sec: Int) {
        context.dataStore.edit { it[Keys.OVERLAY_DURATION_SEC] = sec }
    }

    suspend fun setAiProvider(provider: String) {
        context.dataStore.edit { it[Keys.AI_PROVIDER] = provider }
    }

    suspend fun setAiApiKey(key: String) {
        context.dataStore.edit { it[Keys.AI_API_KEY] = key }
    }
}
