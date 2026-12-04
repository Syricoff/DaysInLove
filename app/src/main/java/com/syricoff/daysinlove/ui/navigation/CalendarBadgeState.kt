package com.syricoff.daysinlove.ui.navigation

import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

/**
 * Whether the calendar tab has something worth flagging today. CalendarViewModel
 * derives this from the visible month and the active widget filter.
 */
object CalendarBadgeState {
    private val _hasTodayEvents = MutableStateFlow(false)
    val hasTodayEvents: StateFlow<Boolean> = _hasTodayEvents.asStateFlow()

    fun set(hasTodayEvents: Boolean) {
        _hasTodayEvents.value = hasTodayEvents
    }
}
