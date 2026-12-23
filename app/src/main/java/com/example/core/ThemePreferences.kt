package com.example.core

import android.content.Context
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.appDataStore by preferencesDataStore(name = "indian_karaoke_prefs")

class ThemePreferences(private val context: Context) {
    private val darkThemeKey = booleanPreferencesKey("dark_theme")
    private val uiLanguageKey = stringPreferencesKey("ui_language")

    val darkThemeFlow: Flow<Boolean> = context.appDataStore.data.map { prefs ->
        prefs[darkThemeKey] ?: true
    }

    val uiLanguageFlow: Flow<String> = context.appDataStore.data.map { prefs ->
        prefs[uiLanguageKey] ?: "English"
    }

    suspend fun setDarkTheme(enabled: Boolean) {
        context.appDataStore.edit { prefs ->
            prefs[darkThemeKey] = enabled
        }
    }

    suspend fun setUiLanguage(language: String) {
        context.appDataStore.edit { prefs ->
            prefs[uiLanguageKey] = language
        }
    }
}
