package com.syricoff.daysinlove.data

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.map
import timber.log.Timber

// Extension property for DataStore
private val Context.dataStore: DataStore<Preferences> by preferencesDataStore("app_preferences")

/**
 * Manages app-level preferences using DataStore
 * Handles theme mode and color scheme persistence
 */
class AppPreferences(private val context: Context) {
    
    private companion object {
        val THEME_MODE = stringPreferencesKey("theme_mode")
        val COLOR_SCHEME = stringPreferencesKey("color_scheme")
    }
    
    /**
     * Flow of current app theme configuration
     * Emits default values if no preferences are saved or on error
     */
    val themeFlow: Flow<AppTheme> = context.dataStore.data
        .catch { e ->
            Timber.e(e, "Error reading theme preferences")
            emit(androidx.datastore.preferences.core.emptyPreferences())
        }
        .map { preferences ->
        AppTheme(
            themeMode = preferences[THEME_MODE]?.let { 
                try {
                    ThemeMode.valueOf(it)
                } catch (e: IllegalArgumentException) {
                    ThemeMode.SYSTEM
                }
            } ?: ThemeMode.SYSTEM,
            colorScheme = preferences[COLOR_SCHEME]?.let {
                try {
                    ColorSchemeType.valueOf(it)
                } catch (e: IllegalArgumentException) {
                    ColorSchemeType.MONET
                }
            } ?: ColorSchemeType.MONET
        )
    }
    
    /**
     * Sets the theme mode and persists it to DataStore
     */
    suspend fun setThemeMode(mode: ThemeMode) {
        context.dataStore.edit { preferences ->
            preferences[THEME_MODE] = mode.name
        }
    }
    
    /**
     * Sets the color scheme and persists it to DataStore
     */
    suspend fun setColorScheme(scheme: ColorSchemeType) {
        context.dataStore.edit { preferences ->
            preferences[COLOR_SCHEME] = scheme.name
        }
    }
}
