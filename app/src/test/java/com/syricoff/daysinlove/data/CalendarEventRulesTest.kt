package com.syricoff.daysinlove.data

import com.syricoff.daysinlove.domain.models.CalendarEvent
import com.syricoff.daysinlove.domain.models.CustomEvent
import com.syricoff.daysinlove.domain.models.EventType
import io.kotest.core.spec.style.StringSpec
import io.kotest.matchers.collections.shouldContainExactlyInAnyOrder
import io.kotest.matchers.collections.shouldHaveSize
import io.kotest.matchers.shouldBe

class CalendarEventRulesTest : StringSpec({

    fun generated(
        type: EventType,
        widgetId: Int = 1,
        dateMillis: Long = 1_000L
    ) = CalendarEvent(
        id = "${type.name}_$widgetId",
        widgetId = widgetId,
        dateMillis = dateMillis,
        type = type,
        originalTitle = type.name
    )

    "yearly anniversary wins over monthly anniversary and milestone on the same day" {
        val events = listOf(
            generated(EventType.MONTHLY_ANNIVERSARY),
            generated(EventType.MILESTONE),
            generated(EventType.ANNIVERSARY)
        )

        val result = CalendarEventRules.deduplicate(events)

        result shouldHaveSize 1
        result.single().type shouldBe EventType.ANNIVERSARY
    }

    "one-month milestone replaces the duplicate monthly anniversary" {
        val events = listOf(
            generated(EventType.MONTHLY_ANNIVERSARY),
            generated(EventType.MILESTONE)
        )

        val result = CalendarEventRules.deduplicate(events)

        result.single().type shouldBe EventType.MILESTONE
    }

    "round-day milestone is dropped when it matches a yearly anniversary" {
        val events = listOf(
            generated(EventType.ROUND_DAYS),
            generated(EventType.ANNIVERSARY)
        )

        CalendarEventRules.deduplicate(events).single().type shouldBe EventType.ANNIVERSARY
    }

    "custom events are never merged away by generated events" {
        val custom = generated(EventType.CUSTOM)
        val events = listOf(
            generated(EventType.ANNIVERSARY),
            custom
        )

        CalendarEventRules.deduplicate(events) shouldContainExactlyInAnyOrder
            listOf(generated(EventType.ANNIVERSARY), custom)
    }

    "the same date on different widgets keeps one event per widget" {
        val events = listOf(
            generated(EventType.ANNIVERSARY, widgetId = 1),
            generated(EventType.ANNIVERSARY, widgetId = 2)
        )

        CalendarEventRules.deduplicate(events) shouldHaveSize 2
    }

    "custom events are filtered by the selected widget, global events stay" {
        val events = listOf(
            CustomEvent(id = "a", widgetId = 1, dateMillis = 1, title = "A"),
            CustomEvent(id = "b", widgetId = 2, dateMillis = 1, title = "B"),
            CustomEvent(id = "c", widgetId = null, dateMillis = 1, title = "C")
        )

        val result = CalendarEventRules.filterCustomEvents(events, setOf(1))

        result.map { it.id } shouldBe listOf("a", "c")
    }
})
