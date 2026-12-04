package com.syricoff.daysinlove.data

import android.content.Context
import android.content.Intent
import android.provider.CalendarContract
import com.syricoff.daysinlove.R
import com.syricoff.daysinlove.domain.models.CalendarEvent
import com.syricoff.daysinlove.domain.models.EventType
import com.syricoff.daysinlove.util.DateUtils

/**
 * Helper for adding events to Google Calendar using Intent.
 * Uses ACTION_INSERT which doesn't require WRITE_CALENDAR permission.
 */
object GoogleCalendarHelper {

    /**
     * Creates an intent to add an event to Google Calendar.
     * The user will be prompted to confirm the event in their calendar app.
     *
     * All-day events are interpreted by CalendarContract in UTC, while the app
     * stores local calendar dates. The conversion below keeps "3 March" on
     * 3 March in every time zone, including DST transition days.
     */
    fun createAddEventIntent(
        context: Context,
        event: CalendarEvent,
        widgetTitle: String? = null
    ): Intent {
        return Intent(Intent.ACTION_INSERT).apply {
            data = CalendarContract.Events.CONTENT_URI
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)

            putExtra(CalendarContract.Events.TITLE, event.displayTitle)

            // All-day event boundaries must be UTC midnight.
            putExtra(CalendarContract.EXTRA_EVENT_ALL_DAY, true)
            putExtra(CalendarContract.EXTRA_EVENT_BEGIN_TIME, allDayStartUtc(event.dateMillis))
            putExtra(CalendarContract.EXTRA_EVENT_END_TIME, allDayEndUtc(event.dateMillis))

            buildDescription(context, event, widgetTitle).takeIf { it.isNotEmpty() }?.let {
                putExtra(CalendarContract.Events.DESCRIPTION, it)
            }

            putExtra(CalendarContract.Events.AVAILABILITY, CalendarContract.Events.AVAILABILITY_FREE)
        }
    }

    /**
     * Creates an intent to add an event with custom parameters.
     *
     * @param title Event title
     * @param dateMillis Event date in epoch milliseconds
     * @param description Optional description/note
     * @param isAllDay Whether this is an all-day event (default true)
     */
    fun createAddEventIntent(
        context: Context,
        title: String,
        dateMillis: Long,
        description: String? = null,
        isAllDay: Boolean = true
    ): Intent {
        return Intent(Intent.ACTION_INSERT).apply {
            data = CalendarContract.Events.CONTENT_URI
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)

            putExtra(CalendarContract.Events.TITLE, title)
            putExtra(CalendarContract.EXTRA_EVENT_ALL_DAY, isAllDay)
            putExtra(
                CalendarContract.EXTRA_EVENT_BEGIN_TIME,
                if (isAllDay) allDayStartUtc(dateMillis) else dateMillis
            )

            if (isAllDay) {
                putExtra(CalendarContract.EXTRA_EVENT_END_TIME, allDayEndUtc(dateMillis))
            }

            description?.takeIf { it.isNotBlank() }?.let {
                putExtra(CalendarContract.Events.DESCRIPTION, it)
            }

            putExtra(CalendarContract.Events.AVAILABILITY, CalendarContract.Events.AVAILABILITY_FREE)
        }
    }

    /**
     * Opens the calendar app to add an event.
     *
     * @return true if calendar app was opened, false if no calendar app is available
     */
    fun addEventToCalendar(
        context: Context,
        event: CalendarEvent,
        widgetTitle: String? = null
    ): Boolean {
        val intent = createAddEventIntent(context, event, widgetTitle)
        return try {
            context.startActivity(intent)
            true
        } catch (e: Exception) {
            false
        }
    }

    /**
     * Opens the calendar app to add an event with custom parameters.
     */
    fun addEventToCalendar(
        context: Context,
        title: String,
        dateMillis: Long,
        description: String? = null
    ): Boolean {
        val intent = createAddEventIntent(context, title, dateMillis, description)
        return try {
            context.startActivity(intent)
            true
        } catch (e: Exception) {
            false
        }
    }

    /** UTC midnight of the local calendar date. */
    private fun allDayStartUtc(dateMillis: Long): Long {
        val date = DateUtils.epochMillisToLocalDate(dateMillis)
        return DateUtils.localDateToDatePickerMillis(date)
    }

    /** UTC midnight of the day after the local calendar date. */
    private fun allDayEndUtc(dateMillis: Long): Long {
        val date = DateUtils.epochMillisToLocalDate(dateMillis).plusDays(1)
        return DateUtils.localDateToDatePickerMillis(date)
    }

    private fun buildDescription(
        context: Context,
        event: CalendarEvent,
        widgetTitle: String?
    ): String {
        val parts = mutableListOf<String>()

        widgetTitle?.takeIf { it.isNotBlank() }?.let {
            parts.add("💑 $it")
        }

        parts.add(
            when (event.type) {
                EventType.ANNIVERSARY -> context.getString(R.string.event_type_anniversary)
                EventType.MONTHLY_ANNIVERSARY ->
                    context.getString(R.string.event_type_monthly_anniversary)
                EventType.MILESTONE -> context.getString(R.string.event_type_milestone)
                EventType.ROUND_DAYS -> context.getString(R.string.event_type_days_milestone)
                EventType.CUSTOM -> context.getString(R.string.event_type_custom)
            }
        )

        event.note?.takeIf { it.isNotBlank() }?.let {
            parts.add("")
            parts.add(it)
        }

        parts.add("")
        parts.add(context.getString(R.string.google_calendar_attribution))

        return parts.joinToString("\n")
    }
}

/**
 * Small seam around the Android calendar intent so ViewModels stay testable
 * and do not depend on a Context directly.
 */
interface CalendarExporter {
    fun export(event: CalendarEvent, widgetTitle: String?): Boolean
}

class AndroidCalendarExporter(context: Context) : CalendarExporter {
    private val appContext = context.applicationContext

    override fun export(event: CalendarEvent, widgetTitle: String?): Boolean =
        GoogleCalendarHelper.addEventToCalendar(appContext, event, widgetTitle)
}
