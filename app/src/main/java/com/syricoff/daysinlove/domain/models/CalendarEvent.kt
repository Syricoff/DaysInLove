package com.syricoff.daysinlove.domain.models

/**
 * Type of calendar event
 */
enum class EventType {
    /** Anniversary - yearly recurring date from widget start */
    ANNIVERSARY,
    /** Monthly anniversary - same day each month */
    MONTHLY_ANNIVERSARY,
    /** Milestone - significant date like 100 days, 6 months, etc. */
    MILESTONE,
    /** Round days milestone - 100, 500, 1000 days etc. */
    ROUND_DAYS,
    /** Custom event created by user */
    CUSTOM
}

/**
 * Domain model representing a calendar event
 *
 * @property id Unique identifier for the event
 * @property widgetId Associated widget ID (null for custom events not tied to a widget)
 * @property dateMillis Date of the event in epoch milliseconds
 * @property type Type of the event
 * @property originalTitle Auto-generated title (e.g., "1 Year Anniversary")
 * @property customTitle User-edited title (null if not customized)
 * @property note User-added note (e.g., date plan)
 * @property googleCalendarEventId ID of the event in Google Calendar (null if not exported)
 * @property exportedAt Timestamp of the last successful export (null if never exported)
 */
data class CalendarEvent(
    val id: String,
    val widgetId: Int?,
    val dateMillis: Long,
    val type: EventType,
    val originalTitle: String,
    val customTitle: String? = null,
    val note: String? = null,
    val googleCalendarEventId: String? = null,
    val exportedAt: Long? = null
) {
    /**
     * Returns the display title - custom title if set, otherwise original title
     */
    val displayTitle: String
        get() = customTitle ?: originalTitle

    /**
     * Unique key for storing customizations
     * Format: "widgetId_dateMillis_type" or "custom_dateMillis_id" for custom events
     */
    val eventKey: String
        get() = if (type == EventType.CUSTOM) {
            "custom_${dateMillis}_$id"
        } else {
            "${widgetId}_${dateMillis}_${type.name}"
        }
}
