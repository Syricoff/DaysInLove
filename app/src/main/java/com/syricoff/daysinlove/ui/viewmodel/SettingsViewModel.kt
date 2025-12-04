package com.syricoff.daysinlove.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.syricoff.daysinlove.data.AppPreferences
import com.syricoff.daysinlove.data.AppTheme
import com.syricoff.daysinlove.data.ColorSchemeType
import com.syricoff.daysinlove.data.ThemeMode
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

/**
 * ViewModel for SettingsScreen
 * Manages theme and color scheme settings
 */
class SettingsViewModel(private val appPreferences: AppPreferences) : ViewModel() {
    
    private val _themeState = MutableStateFlow(AppTheme.default())
    val themeState: StateFlow<AppTheme> = _themeState.asStateFlow()
    
    init {
        observeThemeChanges()
    }
    
    private fun observeThemeChanges() {
        viewModelScope.launch {
            appPreferences.themeFlow.collect { theme ->
                _themeState.value = theme
            }
        }
    }
    
    fun setThemeMode(mode: ThemeMode) {
        viewModelScope.launch {
            appPreferences.setThemeMode(mode)
        }
    }
    
    fun setColorScheme(scheme: ColorSchemeType) {
        viewModelScope.launch {
            appPreferences.setColorScheme(scheme)
        }
    }
}
