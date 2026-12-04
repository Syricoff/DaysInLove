package com.syricoff.daysinlove.data

import com.syricoff.daysinlove.domain.models.CustomEvent
import com.syricoff.daysinlove.domain.models.EventCustomization

/**
 * Typed payload persisted for the calendar feature.
 *
 * The repository used to expose raw JSON strings from a Preferences DataStore.
 * Keeping a single typed value here means reads and writes are atomic and the
 * rest of the app never parses storage internals.
 */
data class CalendarData(
    val customizations: Map<String, EventCustomization> = emptyMap(),
    val customEvents: List<CustomEvent> = emptyList()
)
