package com.andarer.metabuilder.core.secure

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.*
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "metabuilder_settings")

class SettingsManager(private val context: Context) {

    companion object {
        val THEME_MODE = stringPreferencesKey("theme_mode") // SYSTEM, LIGHT, DARK
        val SELECTED_LANGUAGE = stringPreferencesKey("selected_language") // en, ru, uk
        val GITHUB_TOKEN = stringPreferencesKey("github_token")
        val GITHUB_USERNAME = stringPreferencesKey("github_username")
        val AUTO_PUSH_GITHUB = booleanPreferencesKey("auto_push_github")
    }

    val themeFlow: Flow<String> = context.dataStore.data.map { preferences ->
        preferences[THEME_MODE] ?: "SYSTEM"
    }

    val languageFlow: Flow<String> = context.dataStore.data.map { preferences ->
        preferences[SELECTED_LANGUAGE] ?: "en"
    }

    val githubTokenFlow: Flow<String> = context.dataStore.data.map { preferences ->
        preferences[GITHUB_TOKEN] ?: ""
    }

    val githubUsernameFlow: Flow<String> = context.dataStore.data.map { preferences ->
        preferences[GITHUB_USERNAME] ?: ""
    }

    val autoPushGithubFlow: Flow<Boolean> = context.dataStore.data.map { preferences ->
        preferences[AUTO_PUSH_GITHUB] ?: false
    }

    suspend fun setThemeMode(mode: String) {
        context.dataStore.edit { preferences ->
            preferences[THEME_MODE] = mode
        }
    }

    suspend fun setSelectedLanguage(lang: String) {
        context.dataStore.edit { preferences ->
            preferences[SELECTED_LANGUAGE] = lang
        }
    }

    suspend fun setGithubToken(token: String) {
        context.dataStore.edit { preferences ->
            preferences[GITHUB_TOKEN] = token
        }
    }

    suspend fun setGithubUsername(username: String) {
        context.dataStore.edit { preferences ->
            preferences[GITHUB_USERNAME] = username
        }
    }

    suspend fun setAutoPushGithub(enabled: Boolean) {
        context.dataStore.edit { preferences ->
            preferences[AUTO_PUSH_GITHUB] = enabled
        }
    }
}
