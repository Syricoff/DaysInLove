package com.syricoff.daysinlove.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.syricoff.daysinlove.data.CalendarExporter
import com.syricoff.daysinlove.data.CalendarRepository
import com.syricoff.daysinlove.data.WidgetRepository
import com.syricoff.daysinlove.domain.models.CalendarEvent
import com.syricoff.daysinlove.domain.models.CustomEvent
import com.syricoff.daysinlove.domain.models.EventCustomization
import com.syricoff.daysinlove.domain.models.EventType
import com.syricoff.daysinlove.domain.models.WidgetInfo
import com.syricoff.daysinlove.ui.navigation.CalendarBadgeState
import com.syricoff.daysinlove.util.DateUtils
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.time.LocalDate
import java.time.YearMonth

/**
 * ViewModel for CalendarScreen
 * Manages calendar state, events, and user customizations
 */
class CalendarViewModel(
    private val widgetRepository: WidgetRepository,
    private val calendarRepository: CalendarRepository,
    private val calendarExporter: CalendarExporter
) : ViewModel() {

    private val _uiState = MutableStateFlow(CalendarUiState())
    val uiState: StateFlow<CalendarUiState> = _uiState.asStateFlow()

    private var loadEventsJob: Job? = null
    private var selectDateJob: Job? = null
    private var hasInitializedSelection = false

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
                        val selected = state.selectedWidget
                            ?.let { current ->
                                widgets.find { it.widgetId == current.widgetId }
                            }
                            ?: widgets.firstOrNull()
                        state.copy(
                            widgets = widgets,
                            selectedWidget = selected,
                            isLoading = false
                        )
                    }
                    // Load events for current month
                    loadEventsForCurrentMonth()
                    if (!hasInitializedSelection) {
                        hasInitializedSelection = true
                        selectDate(LocalDate.now())
                    }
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
        _uiState.value.selectedDate?.let { selectDate(it) }
    }
    
    /**
     * Select all widgets to view all events
     */
    fun selectAllWidgets() {
        _uiState.update { it.copy(showAllWidgets = true) }
        loadEventsForCurrentMonth()
        _uiState.value.selectedDate?.let { selectDate(it) }
    }

    /**
     * Navigate to a specific month
     */
    fun navigateToMonth(yearMonth: YearMonth) {
        val today = LocalDate.now()
        if (yearMonth == YearMonth.from(today)) {
            _uiState.update {
                it.copy(currentMonth = yearMonth, selectedDate = today)
            }
            loadEventsForMonth(yearMonth)
            selectDate(today)
        } else {
            _uiState.update {
                it.copy(
                    currentMonth = yearMonth,
                    selectedDate = null,
                    selectedDateEvents = emptyList()
                )
            }
            loadEventsForMonth(yearMonth)
        }
    }

    /**
     * Navigate to the current month and select today.
     */
    fun goToToday() {
        val today = LocalDate.now()
        val month = YearMonth.from(today)
        if (month != _uiState.value.currentMonth) {
            loadEventsForMonth(month)
        }
        _uiState.update { it.copy(currentMonth = month, selectedDate = today) }
        selectDate(today)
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
        selectDateJob?.cancel()
        selectDateJob = viewModelScope.launch {
            val widgets = currentWidgetFilter()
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
            val existing = calendarRepository.getCustomization(event.eventKey)
                ?: EventCustomization(eventKey = event.eventKey)
            val customization = existing.copy(
                customTitle = customTitle?.takeIf {
                    it.isNotBlank() && it != event.originalTitle
                },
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
            val dateMillis = DateUtils.localDateToEpochMillis(date)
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
     * Export event to Google Calendar.
     *
     * Events that were already exported are not opened again. The mark is
     * stored only after the calendar app was launched successfully.
     */
    fun exportToGoogleCalendar(event: CalendarEvent): Boolean {
        if (event.exportedAt != null) return false

        val widgetTitle = _uiState.value.widgets
            .find { it.widgetId == event.widgetId }
            ?.title

        val exported = calendarExporter.export(event, widgetTitle)
        if (exported) {
            viewModelScope.launch {
                calendarRepository.markExported(event)
                loadEventsForCurrentMonth()
                _uiState.value.selectedDate?.let { selectDate(it) }
            }
        }
        return exported
    }

    private fun loadEventsForCurrentMonth() {
        loadEventsForMonth(_uiState.value.currentMonth)
    }

    /**
     * Widgets currently visible in the calendar: either all widgets when
     * "All events" is selected, or just the selected widget.
     */
    private fun currentWidgetFilter(): List<WidgetInfo> {
        val state = _uiState.value
        return if (state.showAllWidgets) {
            state.widgets
        } else {
            state.selectedWidget?.let { listOf(it) } ?: state.widgets
        }
    }

    private fun loadEventsForMonth(yearMonth: YearMonth) {
        loadEventsJob?.cancel()
        loadEventsJob = viewModelScope.launch {
            try {
                val events = calendarRepository.getEventsForMonth(
                    yearMonth,
                    currentWidgetFilter()
                )
                
                _uiState.update { state ->
                    state.copy(eventsForMonth = events, error = null)
                }
                CalendarBadgeState.set(
                    events.any {
                        DateUtils.epochMillisToLocalDate(it.dateMillis) == LocalDate.now()
                    }
                )
            } catch (e: kotlinx.coroutines.CancellationException) {
                throw e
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
        get() {
            val today = LocalDate.now()
            return eventsForMonth
                .filter { DateUtils.epochMillisToLocalDate(it.dateMillis) >= today }
                .take(5)
        }
}
