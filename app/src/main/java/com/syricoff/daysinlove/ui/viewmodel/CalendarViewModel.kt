package com.syricoff.daysinlove.ui.viewmodel

import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.syricoff.daysinlove.data.CalendarRepository
import com.syricoff.daysinlove.data.GoogleCalendarHelper
import com.syricoff.daysinlove.data.WidgetRepository
import com.syricoff.daysinlove.domain.models.CalendarEvent
import com.syricoff.daysinlove.domain.models.CustomEvent
import com.syricoff.daysinlove.domain.models.EventCustomization
import com.syricoff.daysinlove.domain.models.EventType
import com.syricoff.daysinlove.domain.models.WidgetInfo
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.time.LocalDate
import java.time.YearMonth
import java.time.ZoneId

/**
 * ViewModel for CalendarScreen
 * Manages calendar state, events, and user customizations
 */
class CalendarViewModel(context: Context) : ViewModel() {

    // Use applicationContext to prevent memory leaks
    private val appContext = context.applicationContext
    private val widgetRepository = WidgetRepository(appContext)
    private val calendarRepository = CalendarRepository(appContext)

    private val _uiState = MutableStateFlow(CalendarUiState())
    val uiState: StateFlow<CalendarUiState> = _uiState.asStateFlow()

    init {
        loadWidgets()
    }

    /**
     * Load all widgets and their events
     */
    fun loadWidgets() {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true) }
            try {
                widgetRepository.getAllWidgets().collect { widgets ->
                    _uiState.update { state ->
                        state.copy(
                            widgets = widgets,
                            selectedWidget = widgets.firstOrNull() ?: state.selectedWidget,
                            isLoading = false
                        )
                    }
                    // Load events for current month
                    loadEventsForCurrentMonth()
                }
            } catch (e: Exception) {
                _uiState.update { it.copy(isLoading = false, error = e.message) }
            }
        }
    }

    /**
     * Select a widget to view its events
     */
    fun selectWidget(widget: WidgetInfo) {
        _uiState.update { it.copy(selectedWidget = widget, showAllWidgets = false) }
        loadEventsForCurrentMonth()
    }
    
    /**
     * Select all widgets to view all events
     */
    fun selectAllWidgets() {
        _uiState.update { it.copy(showAllWidgets = true) }
        loadEventsForCurrentMonth()
    }

    /**
     * Navigate to a specific month
     */
    fun navigateToMonth(yearMonth: YearMonth) {
        _uiState.update { it.copy(currentMonth = yearMonth, selectedDate = null) }
        loadEventsForMonth(yearMonth)
    }

    /**
     * Navigate to previous month
     */
    fun previousMonth() {
        val newMonth = _uiState.value.currentMonth.minusMonths(1)
        navigateToMonth(newMonth)
    }

    /**
     * Navigate to next month
     */
    fun nextMonth() {
        val newMonth = _uiState.value.currentMonth.plusMonths(1)
        navigateToMonth(newMonth)
    }

    /**
     * Select a specific date to view its events
     */
    fun selectDate(date: LocalDate) {
        viewModelScope.launch {
            val widgets = _uiState.value.selectedWidget?.let { listOf(it) }
                ?: _uiState.value.widgets
            val eventsForDate = calendarRepository.getEventsForDate(date, widgets)
            
            _uiState.update { state ->
                state.copy(
                    selectedDate = date,
                    selectedDateEvents = eventsForDate
                )
            }
        }
    }

    /**
     * Clear date selection
     */
    fun clearDateSelection() {
        _uiState.update { it.copy(selectedDate = null, selectedDateEvents = emptyList()) }
    }

    /**
     * Select an event for viewing/editing
     */
    fun selectEvent(event: CalendarEvent) {
        _uiState.update { it.copy(selectedEvent = event) }
    }

    /**
     * Clear event selection
     */
    fun clearEventSelection() {
        _uiState.update { it.copy(selectedEvent = null) }
    }

    /**
     * Save customization for an event (title and/or note)
     */
    fun saveEventCustomization(
        event: CalendarEvent,
        customTitle: String?,
        note: String?
    ) {
        viewModelScope.launch {
            val customization = EventCustomization(
                eventKey = event.eventKey,
                customTitle = customTitle?.takeIf { it.isNotBlank() && it != event.originalTitle },
                note = note?.takeIf { it.isNotBlank() }
            )
            calendarRepository.saveCustomization(customization)
            
            // Refresh events
            loadEventsForCurrentMonth()
            
            // Update selected date events if applicable
            _uiState.value.selectedDate?.let { selectDate(it) }
            
            clearEventSelection()
        }
    }

    /**
     * Delete customization for an event (reset to original)
     */
    fun resetEventCustomization(event: CalendarEvent) {
        viewModelScope.launch {
            calendarRepository.deleteCustomization(event.eventKey)
            loadEventsForCurrentMonth()
            _uiState.value.selectedDate?.let { selectDate(it) }
        }
    }

    /**
     * Add a new custom event
     */
    fun addCustomEvent(
        date: LocalDate,
        title: String,
        note: String? = null,
        widgetId: Int? = null
    ) {
        viewModelScope.launch {
            val dateMillis = date.atStartOfDay(ZoneId.systemDefault()).toInstant().toEpochMilli()
            val event = calendarRepository.createCustomEvent(
                widgetId = widgetId ?: _uiState.value.selectedWidget?.widgetId,
                dateMillis = dateMillis,
                title = title,
                note = note
            )
            calendarRepository.addCustomEvent(event)
            
            loadEventsForCurrentMonth()
            selectDate(date)
        }
    }

    /**
     * Update a custom event
     */
    fun updateCustomEvent(event: CustomEvent) {
        viewModelScope.launch {
            calendarRepository.updateCustomEvent(event)
            loadEventsForCurrentMonth()
            _uiState.value.selectedDate?.let { selectDate(it) }
        }
    }

    /**
     * Delete a custom event
     */
    fun deleteCustomEvent(eventId: String) {
        viewModelScope.launch {
            calendarRepository.deleteCustomEvent(eventId)
            loadEventsForCurrentMonth()
            _uiState.value.selectedDate?.let { selectDate(it) }
        }
    }

    /**
     * Export event to Google Calendar
     */
    fun exportToGoogleCalendar(event: CalendarEvent): Boolean {
        val widgetTitle = _uiState.value.widgets
            .find { it.widgetId == event.widgetId }
            ?.title
        
        return GoogleCalendarHelper.addEventToCalendar(appContext, event, widgetTitle)
    }

    /**
     * Get the start date marker for calendar (for highlighting)
     */
    fun getStartDates(): List<Pair<Int, LocalDate>> {
        return _uiState.value.widgets.map { widget ->
            val date = java.time.Instant.ofEpochMilli(widget.startDateMillis)
                .atZone(ZoneId.systemDefault())
                .toLocalDate()
            widget.widgetId to date
        }
    }

    /**
     * Check if a date has events
     */
    fun hasEventsOnDate(date: LocalDate): Boolean {
        val dayStart = date.atStartOfDay(ZoneId.systemDefault()).toInstant().toEpochMilli()
        val dayEnd = date.plusDays(1).atStartOfDay(ZoneId.systemDefault()).toInstant().toEpochMilli()
        
        return _uiState.value.eventsForMonth.any { it.dateMillis in dayStart until dayEnd }
    }

    /**
     * Get events for a specific date from cached month events
     */
    fun getEventsOnDate(date: LocalDate): List<CalendarEvent> {
        val dayStart = date.atStartOfDay(ZoneId.systemDefault()).toInstant().toEpochMilli()
        val dayEnd = date.plusDays(1).atStartOfDay(ZoneId.systemDefault()).toInstant().toEpochMilli()
        
        return _uiState.value.eventsForMonth.filter { it.dateMillis in dayStart until dayEnd }
    }

    private fun loadEventsForCurrentMonth() {
        loadEventsForMonth(_uiState.value.currentMonth)
    }

    private fun loadEventsForMonth(yearMonth: YearMonth) {
        viewModelScope.launch {
            try {
                val widgets = if (_uiState.value.showAllWidgets) {
                    _uiState.value.widgets
                } else {
                    _uiState.value.selectedWidget?.let { listOf(it) } ?: _uiState.value.widgets
                }
                val events = calendarRepository.getEventsForMonth(yearMonth, widgets)
                
                _uiState.update { state ->
                    state.copy(eventsForMonth = events, error = null)
                }
            } catch (e: Exception) {
                _uiState.update { it.copy(error = e.message) }
            }
        }
    }

    fun refresh() {
        loadWidgets()
    }
}

/**
 * UI State for CalendarScreen
 */
data class CalendarUiState(
    val isLoading: Boolean = true,
    val error: String? = null,
    val widgets: List<WidgetInfo> = emptyList(),
    val selectedWidget: WidgetInfo? = null,
    val showAllWidgets: Boolean = true, // true = show events from all widgets
    val currentMonth: YearMonth = YearMonth.now(),
    val eventsForMonth: List<CalendarEvent> = emptyList(),
    val selectedDate: LocalDate? = null,
    val selectedDateEvents: List<CalendarEvent> = emptyList(),
    val selectedEvent: CalendarEvent? = null
) {
    val hasWidgets: Boolean get() = widgets.isNotEmpty()
    
    val upcomingEvents: List<CalendarEvent>
        get() = eventsForMonth
            .filter { it.dateMillis >= System.currentTimeMillis() }
            .take(5)
}
