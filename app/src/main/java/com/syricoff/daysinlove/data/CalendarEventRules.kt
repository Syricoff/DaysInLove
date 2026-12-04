package com.syricoff.daysinlove.data

import com.syricoff.daysinlove.domain.models.CalendarEvent
import com.syricoff.daysinlove.domain.models.CustomEvent
import com.syricoff.daysinlove.domain.models.EventType

/**
 * Pure business rules for combining generated and custom calendar events.
 *
 * Kept free of Android dependencies so it can be unit tested without a Context.
 */
internal object CalendarEventRules {

    /**
     * When several auto-generated events for the same widget land on the same
     * day, only the most meaningful one should be shown:
     * yearly anniversary > milestone > monthly anniversary > round days.
     *
     * Custom events are user-created and are always kept, even if they share a
     * date with a generated event.
     */
    fun deduplicate(events: List<CalendarEvent>): List<CalendarEvent> {
        return events
            .groupBy { it.widgetId to it.dateMillis }
            .flatMap { (_, group) ->
                val customEvents = group.filter { it.type == EventType.CUSTOM }
                val generatedEvent = group
                    .filter { it.type != EventType.CUSTOM }
                    .maxByOrNull { priority(it.type) }
                customEvents + listOfNotNull(generatedEvent)
            }
            .sortedBy { it.dateMillis }
    }

    /**
     * Custom events with no widget are global; the rest belong to a widget and
     * must not leak into a calendar filtered by another widget.
     */
    fun filterCustomEvents(
        events: List<CustomEvent>,
        widgetIds: Set<Int>
    ): List<CustomEvent> {
        return events.filter { event ->
            event.widgetId == null || event.widgetId in widgetIds
        }
    }

    private fun priority(type: EventType): Int = when (type) {
        EventType.ANNIVERSARY -> 4
        EventType.MILESTONE -> 3
        EventType.MONTHLY_ANNIVERSARY -> 2
        EventType.ROUND_DAYS -> 1
        EventType.CUSTOM -> 0
    }
}
