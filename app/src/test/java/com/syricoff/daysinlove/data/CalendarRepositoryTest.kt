package com.syricoff.daysinlove.data

import com.syricoff.daysinlove.domain.models.CustomEvent
import com.syricoff.daysinlove.domain.models.EventCustomization
import com.syricoff.daysinlove.domain.models.EventType
import com.syricoff.daysinlove.domain.models.WidgetInfo
import com.syricoff.daysinlove.util.DateUtils
import com.syricoff.daysinlove.util.MilestoneCalculator
import io.kotest.core.spec.style.StringSpec
import io.kotest.matchers.collections.shouldBeEmpty
import io.kotest.matchers.collections.shouldContainExactly
import io.kotest.matchers.collections.shouldHaveSize
import io.kotest.matchers.maps.shouldBeEmpty as shouldBeEmptyMap
import io.kotest.matchers.shouldBe
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import java.time.LocalDate
import java.time.YearMonth

class CalendarRepositoryTest : StringSpec({

    val startDate = LocalDate.of(2024, 1, 1)
    val widget = WidgetInfo(
        widgetId = 1,
        title = "Widget",
        startDateMillis = DateUtils.localDateToEpochMillis(startDate),
        icon = com.syricoff.daysinlove.data.WidgetIcon.HEART
    )

    fun repository(
        store: FakeCalendarDataStore = FakeCalendarDataStore()
    ) = CalendarRepository(store, FakeEventTextProvider)

    "custom events are filtered by the selected widget, global events stay" {
        runTest {
            val repository = repository()
            val date = DateUtils.localDateToEpochMillis(LocalDate.of(2025, 5, 10))

            repository.addCustomEvent(CustomEvent("a", 1, date, "A"))
            repository.addCustomEvent(CustomEvent("b", 2, date, "B"))
            repository.addCustomEvent(CustomEvent("c", null, date, "C"))

            val events = repository.getEventsForMonth(YearMonth.of(2025, 5), listOf(widget))

            events.filter { it.type == EventType.CUSTOM }
                .map { it.id }
                .shouldContainExactly("a", "c")
        }
    }

    "a six-month milestone on a monthly anniversary keeps one event" {
        runTest {
            val repository = repository()

            // Month 6 and six-month milestone both land on 2024-07-01.
            val events = repository.getEventsForMonth(
                YearMonth.of(2024, 7),
                listOf(widget)
            ).filter { DateUtils.epochMillisToLocalDate(it.dateMillis) == LocalDate.of(2024, 7, 1) }

            events shouldHaveSize 1
            events.single().type shouldBe EventType.MONTHLY_ANNIVERSARY
            events.single().originalTitle shouldBe "MONTH 6"
        }
    }

    "exporting an event stores a persistent exported marker" {
        runTest {
            val repository = repository()
            val event = repository.getEventsForMonth(
                YearMonth.of(2025, 1),
                listOf(widget)
            ).first { it.type == EventType.ANNIVERSARY }

            repository.markExported(event, exportedAt = 123L)

            val updated = repository.getEventsForMonth(
                YearMonth.of(2025, 1),
                listOf(widget)
            ).first { it.id == event.id }

            updated.exportedAt shouldBe 123L
        }
    }

    "deleting a widget removes its custom events and customizations" {
        runTest {
            val repository = repository()
            val date = DateUtils.localDateToEpochMillis(LocalDate.of(2025, 5, 10))
            repository.addCustomEvent(CustomEvent("keep", 2, date, "Keep"))
            repository.addCustomEvent(CustomEvent("remove", 1, date, "Remove"))
            repository.saveCustomization(
                EventCustomization(eventKey = "1_100_ANNIVERSARY", note = "note")
            )
            repository.saveCustomization(
                EventCustomization(eventKey = "2_100_ANNIVERSARY", note = "note")
            )

            repository.deleteWidgetData(1)

            repository.customEventsFlow.first().map { it.id }.shouldContainExactly("keep")
            repository.customizationsFlow.first().keys.shouldContainExactly("2_100_ANNIVERSARY")
        }
    }

    "a fresh store has no events or customizations" {
        runTest {
            val repository = repository()

            repository.customEventsFlow.first().shouldBeEmpty()
            repository.customizationsFlow.first().shouldBeEmptyMap()
        }
    }
})

private class FakeCalendarDataStore(
    initial: CalendarData = CalendarData()
) : androidx.datastore.core.DataStore<CalendarData> {

    private val state = MutableStateFlow(initial)

    override val data: Flow<CalendarData> = state

    override suspend fun updateData(
        transform: suspend (t: CalendarData) -> CalendarData
    ): CalendarData {
        val updated = transform(state.value)
        state.value = updated
        return updated
    }
}

private object FakeEventTextProvider : EventTextProvider {
    override fun anniversary(years: Int): String = "ANNIVERSARY $years"
    override fun monthlyAnniversary(months: Int): String = "MONTH $months"
    override fun milestone(type: MilestoneCalculator.MilestoneType, multiplier: Int): String =
        "${type.name} $multiplier"
    override fun roundDays(days: Int): String = "ROUND $days"
}
