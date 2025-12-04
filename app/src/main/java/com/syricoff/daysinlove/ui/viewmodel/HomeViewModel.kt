package com.syricoff.daysinlove.ui.viewmodel

import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.syricoff.daysinlove.data.WidgetRepository
import com.syricoff.daysinlove.domain.models.WidgetInfo
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

/**
 * ViewModel for HomeScreen
 * Manages widget list state and selection
 */
class HomeViewModel(context: Context) : ViewModel() {
    
    private val widgetRepository = WidgetRepository(context)
    
    private val _uiState = MutableStateFlow<HomeUiState>(HomeUiState.Loading)
    val uiState: StateFlow<HomeUiState> = _uiState.asStateFlow()
    
    private val _selectedWidget = MutableStateFlow<WidgetInfo?>(null)
    val selectedWidget: StateFlow<WidgetInfo?> = _selectedWidget.asStateFlow()
    
    init {
        loadWidgets()
    }
    
    fun loadWidgets() {
        viewModelScope.launch {
            _uiState.value = HomeUiState.Loading
            try {
                widgetRepository.getAllWidgets().collect { widgets ->
                    if (widgets.isEmpty()) {
                        _uiState.value = HomeUiState.Empty
                    } else {
                        _uiState.value = HomeUiState.Success(widgets)
                        // Auto-select first widget if none selected
                        if (_selectedWidget.value == null) {
                            _selectedWidget.value = widgets.firstOrNull()
                        }
                    }
                }
            } catch (e: Exception) {
                _uiState.value = HomeUiState.Error(e.message ?: "Unknown error")
            }
        }
    }
    
    fun selectWidget(widget: WidgetInfo) {
        _selectedWidget.value = widget
    }
    
    fun selectWidgetById(widgetId: Int) {
        val currentState = _uiState.value
        if (currentState is HomeUiState.Success) {
            val widget = currentState.widgets.find { it.widgetId == widgetId }
            if (widget != null) {
                _selectedWidget.value = widget
            }
        } else {
            // If widgets are not loaded yet, we might need to store the pending ID
            // For now, let's just try to load and select
             viewModelScope.launch {
                widgetRepository.getAllWidgets().collect { widgets ->
                    val widget = widgets.find { it.widgetId == widgetId }
                    if (widget != null) {
                        _selectedWidget.value = widget
                    }
                }
             }
        }
    }
    
    fun refresh() {
        loadWidgets()
    }
}

/**
 * UI State for HomeScreen
 */
sealed class HomeUiState {
    data object Loading : HomeUiState()
    data object Empty : HomeUiState()
    data class Success(val widgets: List<WidgetInfo>) : HomeUiState()
    data class Error(val message: String) : HomeUiState()
}
