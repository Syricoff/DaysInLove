package com.syricoff.daysinlove.domain.models

/**
 * User customization for an event
 * Stored in DataStore and applied on top of auto-generated events
 *
 * @property eventKey Unique key matching CalendarEvent.eventKey
 * @property customTitle User-edited title (null to keep original)
 * @property note User-added note/description
 * @property googleCalendarEventId ID if exported to Google Calendar
 * @property exportedAt Timestamp of the last successful export
 */
data class EventCustomization(
    val eventKey: String,
    val customTitle: String? = null,
    val note: String? = null,
    val googleCalendarEventId: String? = null,
    val exportedAt: Long? = null
)

/**
 * Custom event created by user (not auto-generated)
 * Stored separately from customizations
 *
 * @property id Unique identifier
 * @property widgetId Optional associated widget
 * @property dateMillis Date of the event
 * @property title Event title
 * @property note Event note/description
 * @property googleCalendarEventId ID if exported to Google Calendar
 * @property exportedAt Timestamp of the last successful export
 */
data class CustomEvent(
    val id: String,
    val widgetId: Int? = null,
    val dateMillis: Long,
    val title: String,
    val note: String? = null,
    val googleCalendarEventId: String? = null,
    val exportedAt: Long? = null
)
