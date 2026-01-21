package com.syricoff.daysinlove.ui.viewmodel

import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import com.syricoff.daysinlove.data.AppPreferences

/**
 * Factory for creating ViewModels with dependencies
 */
class ViewModelFactory(
    context: Context,
    private val appPreferences: AppPreferences
) : ViewModelProvider.Factory {
    
    // Use applicationContext to prevent memory leaks
    private val appContext = context.applicationContext
    
    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        return when {
            modelClass.isAssignableFrom(HomeViewModel::class.java) -> {
                HomeViewModel(appContext) as T
            }
            modelClass.isAssignableFrom(SettingsViewModel::class.java) -> {
                SettingsViewModel(appPreferences) as T
            }
            modelClass.isAssignableFrom(CalendarViewModel::class.java) -> {
                CalendarViewModel(appContext) as T
            }
            else -> throw IllegalArgumentException("Unknown ViewModel class: ${modelClass.name}")
        }
    }
}
