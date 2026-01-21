package com.syricoff.daysinlove.data

import android.content.Context
import android.content.Intent
import android.provider.CalendarContract
import com.syricoff.daysinlove.domain.models.CalendarEvent

/**
 * Helper for adding events to Google Calendar using Intent
 * Uses ACTION_INSERT which doesn't require WRITE_CALENDAR permission
 */
object GoogleCalendarHelper {

    /**
     * Creates an intent to add an event to Google Calendar
     * The user will be prompted to confirm the event in their calendar app
     *
     * @param event The calendar event to add
     * @param widgetTitle Optional widget title to include in the description
     * @return Intent that can be used with startActivity
     */
    fun createAddEventIntent(
        event: CalendarEvent,
        widgetTitle: String? = null
    ): Intent {
        return Intent(Intent.ACTION_INSERT).apply {
            data = CalendarContract.Events.CONTENT_URI
            
            // Set event title
            putExtra(CalendarContract.Events.TITLE, event.displayTitle)
            
            // Set event time (all-day event)
            putExtra(CalendarContract.EXTRA_EVENT_ALL_DAY, true)
            putExtra(CalendarContract.EXTRA_EVENT_BEGIN_TIME, event.dateMillis)
            putExtra(CalendarContract.EXTRA_EVENT_END_TIME, event.dateMillis + 24 * 60 * 60 * 1000) // +1 day
            
            // Build description
            val description = buildDescription(event, widgetTitle)
            if (description.isNotEmpty()) {
                putExtra(CalendarContract.Events.DESCRIPTION, description)
            }
            
            // Set availability to free (doesn't block calendar)
            putExtra(CalendarContract.Events.AVAILABILITY, CalendarContract.Events.AVAILABILITY_FREE)
        }
    }

    /**
     * Creates an intent to add an event with custom parameters
     *
     * @param title Event title
     * @param dateMillis Event date in epoch milliseconds
     * @param description Optional description/note
     * @param isAllDay Whether this is an all-day event (default true)
     * @return Intent that can be used with startActivity
     */
    fun createAddEventIntent(
        title: String,
        dateMillis: Long,
        description: String? = null,
        isAllDay: Boolean = true
    ): Intent {
        return Intent(Intent.ACTION_INSERT).apply {
            data = CalendarContract.Events.CONTENT_URI
            
            putExtra(CalendarContract.Events.TITLE, title)
            putExtra(CalendarContract.EXTRA_EVENT_ALL_DAY, isAllDay)
            putExtra(CalendarContract.EXTRA_EVENT_BEGIN_TIME, dateMillis)
            
            if (isAllDay) {
                putExtra(CalendarContract.EXTRA_EVENT_END_TIME, dateMillis + 24 * 60 * 60 * 1000)
            }
            
            description?.let {
                putExtra(CalendarContract.Events.DESCRIPTION, it)
            }
            
            putExtra(CalendarContract.Events.AVAILABILITY, CalendarContract.Events.AVAILABILITY_FREE)
        }
    }

    /**
     * Opens the calendar app to add an event
     * 
     * @param context Android context
     * @param event The event to add
     * @param widgetTitle Optional widget title
     * @return true if calendar app was opened, false if no calendar app is available
     */
    fun addEventToCalendar(
        context: Context,
        event: CalendarEvent,
        widgetTitle: String? = null
    ): Boolean {
        val intent = createAddEventIntent(event, widgetTitle)
        return try {
            context.startActivity(intent)
            true
        } catch (e: Exception) {
            false
        }
    }

    /**
     * Opens the calendar app to add an event with custom parameters
     */
    fun addEventToCalendar(
        context: Context,
        title: String,
        dateMillis: Long,
        description: String? = null
    ): Boolean {
        val intent = createAddEventIntent(title, dateMillis, description)
        return try {
            context.startActivity(intent)
            true
        } catch (e: Exception) {
            false
        }
    }

    private fun buildDescription(event: CalendarEvent, widgetTitle: String?): String {
        val parts = mutableListOf<String>()
        
        // Add widget title if available
        widgetTitle?.let {
            parts.add("💑 $it")
        }
        
        // Add event type
        val typeLabel = when (event.type) {
            com.syricoff.daysinlove.domain.models.EventType.ANNIVERSARY -> "🎉 Anniversary"
            com.syricoff.daysinlove.domain.models.EventType.MONTHLY_ANNIVERSARY -> "💕 Monthly Anniversary"
            com.syricoff.daysinlove.domain.models.EventType.MILESTONE -> "🏆 Milestone"
            com.syricoff.daysinlove.domain.models.EventType.ROUND_DAYS -> "🎯 Days Milestone"
            com.syricoff.daysinlove.domain.models.EventType.CUSTOM -> "📝 Note"
        }
        parts.add(typeLabel)
        
        // Add note if available
        event.note?.let {
            parts.add("")
            parts.add(it)
        }
        
        // Add app attribution
        parts.add("")
        parts.add("— Days In Love")
        
        return parts.joinToString("\n")
    }
}
