package com.homestock.data.repository

import android.content.Context
import androidx.datastore.preferences.core.stringPreferencesKey
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class SettingsRepository @Inject constructor(
    @ApplicationContext private val context: Context
) {
    companion object {
        private val SERVER_URL_KEY = stringPreferencesKey("server_url")
        private val LANGUAGE_KEY = stringPreferencesKey("language")
        const val DEFAULT_URL = "http://10.113.45.143:8084"
        const val LANG_ZH = "zh"
        const val LANG_EN = "en"
    }

    val serverUrl: Flow<String> = context.settingsDataStore.data.map { preferences ->
        preferences[SERVER_URL_KEY] ?: DEFAULT_URL
    }

    val language: Flow<String> = context.settingsDataStore.data.map { preferences ->
        preferences[LANGUAGE_KEY] ?: LANG_ZH
    }

    suspend fun setServerUrl(url: String) {
        context.settingsDataStore.updateData { preferences ->
            preferences.toMutablePreferences().apply {
                this[SERVER_URL_KEY] = url
            }
        }
    }

    suspend fun setLanguage(lang: String) {
        context.settingsDataStore.updateData { preferences ->
            preferences.toMutablePreferences().apply {
                this[LANGUAGE_KEY] = lang
            }
        }
    }
}
