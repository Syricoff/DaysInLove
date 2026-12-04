package com.syricoff.daysinlove.data

import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import com.syricoff.daysinlove.domain.models.CalendarEvent
import com.syricoff.daysinlove.domain.models.CustomEvent
import com.syricoff.daysinlove.domain.models.EventCustomization
import com.syricoff.daysinlove.domain.models.EventType
import com.syricoff.daysinlove.domain.models.WidgetInfo
import com.syricoff.daysinlove.util.DateUtils
import com.syricoff.daysinlove.util.MilestoneCalculator
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.emitAll
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext
import timber.log.Timber
import java.time.LocalDate
import java.time.YearMonth
import java.util.UUID

/**
 * Repository for managing calendar events and customizations.
 *
 * Storage is a typed [DataStore] of [CalendarData]; generated event titles come
 * from [EventTextProvider]. The repository itself has no Android dependency.
 */
class CalendarRepository(
    private val dataStore: DataStore<CalendarData>,
    private val textProvider: EventTextProvider,
    private val legacyPreferences: DataStore<Preferences>? = null
) {

    private val migrationMutex = Mutex()

    @Volatile
    private var migrated = false

    private fun dataFlow(): Flow<CalendarData> = flow {
        ensureMigrated()
        emitAll(dataStore.data)
    }

    // region Migrations

    /**
     * Moves JSON stored in the old Preferences DataStore into [CalendarData].
     * Runs at most once per process and only when the new store is empty.
     */
    private suspend fun ensureMigrated() {
        if (migrated) return
        migrationMutex.withLock {
            if (migrated) return
            try {
                val legacy = legacyPreferences
                if (legacy != null) {
                    val current = dataStore.data.first()
                    if (current.customizations.isEmpty() && current.customEvents.isEmpty()) {
                        val prefs = legacy.data.first()
                        val customizations = prefs[LegacyCalendarKeys.CUSTOMIZATIONS]
                            ?.let { CalendarJsonCodec.decodeLegacyCustomizations(it) }
                            ?: emptyMap()
                        val customEvents = prefs[LegacyCalendarKeys.CUSTOM_EVENTS]
                            ?.let { CalendarJsonCodec.decodeLegacyCustomEvents(it) }
                            ?: emptyList()

                        if (customizations.isNotEmpty() || customEvents.isNotEmpty()) {
                            dataStore.updateData {
                                CalendarData(
                                    customizations = customizations,
                                    customEvents = customEvents
                                )
                            }
                        }
                    }
                }
            } catch (e: Exception) {
                Timber.e(e, "Unable to migrate legacy calendar data")
            } finally {
                migrated = true
            }
        }
    }

    // endregion

    // region Customizations

    /**
     * Flow of all event customizations.
     */
    val customizationsFlow: Flow<Map<String, EventCustomization>> =
        dataFlow().map { it.customizations }

    /**
     * Save customization for an event.
     */
    suspend fun saveCustomization(customization: EventCustomization) {
        ensureMigrated()
        dataStore.updateData { data ->
            data.copy(
                customizations = data.customizations + (customization.eventKey to customization)
            )
        }
    }

    /**
     * Delete customization for an event.
     */
    suspend fun deleteCustomization(eventKey: String) {
        ensureMigrated()
        dataStore.updateData { data ->
            data.copy(customizations = data.customizations - eventKey)
        }
    }

    /**
     * Get customization for a specific event.
     */
    suspend fun getCustomization(eventKey: String): EventCustomization? {
        return customizationsFlow.first()[eventKey]
    }

    /**
     * Remember that an event was exported to Google Calendar so it cannot be
     * exported twice by accident.
     */
    suspend fun markExported(event: CalendarEvent, exportedAt: Long = System.currentTimeMillis()) {
        ensureMigrated()
        if (event.type == EventType.CUSTOM) {
            dataStore.updateData { data ->
                data.copy(
                    customEvents = data.customEvents.map { customEvent ->
                        if (customEvent.id == event.id) {
                            customEvent.copy(exportedAt = exportedAt)
                        } else {
                            customEvent
                        }
                    }
                )
            }
        } else {
            dataStore.updateData { data ->
                val existing = data.customizations[event.eventKey]
                    ?: EventCustomization(event.eventKey)
                data.copy(
                    customizations = data.customizations + (
                        event.eventKey to existing.copy(exportedAt = exportedAt)
                        )
                )
            }
        }
    }

    // endregion

    // region Custom Events

    /**
     * Flow of all custom events.
     */
    val customEventsFlow: Flow<List<CustomEvent>> =
        dataFlow().map { it.customEvents }

    /**
     * Add a new custom event.
     */
    suspend fun addCustomEvent(event: CustomEvent) {
        ensureMigrated()
        dataStore.updateData { data ->
            data.copy(customEvents = data.customEvents + event)
        }
    }

    /**
     * Update an existing custom event.
     */
    suspend fun updateCustomEvent(event: CustomEvent) {
        ensureMigrated()
        dataStore.updateData { data ->
            data.copy(
                customEvents = data.customEvents.map {
                    if (it.id == event.id) event else it
                }
            )
        }
    }

    /**
     * Delete a custom event.
     */
    suspend fun deleteCustomEvent(eventId: String) {
        ensureMigrated()
        dataStore.updateData { data ->
            data.copy(customEvents = data.customEvents.filter { it.id != eventId })
        }
    }

    /**
     * Remove every calendar record that belongs to a deleted widget.
     */
    suspend fun deleteWidgetData(widgetId: Int) {
        ensureMigrated()
        val widgetKeyPrefix = "${widgetId}_"
        dataStore.updateData { data ->
            data.copy(
                customEvents = data.customEvents.filter { it.widgetId != widgetId },
                customizations = data.customizations.filterKeys {
                    !it.startsWith(widgetKeyPrefix)
                }
            )
        }
    }

    // endregion

    // region Event Generation

    /**
     * Generate all calendar events for a given month.
     * Combines auto-generated milestones/anniversaries with custom events.
     */
    suspend fun getEventsForMonth(
        yearMonth: YearMonth,
        widgets: List<WidgetInfo>
    ): List<CalendarEvent> = withContext(Dispatchers.IO) {
        val events = mutableListOf<CalendarEvent>()
        val customizations = customizationsFlow.first()
        val customEvents = customEventsFlow.first()

        val monthStartDate = yearMonth.atDay(1)
        val monthStart = DateUtils.localDateToEpochMillis(monthStartDate)
        val nextMonthStart = DateUtils.localDateToEpochMillis(monthStartDate.plusMonths(1))
        val widgetIds = widgets.map { it.widgetId }.toSet()

        widgets.forEach { widget ->
            generateAnniversaryForMonth(widget, yearMonth, customizations)?.let(events::add)
            generateMonthlyAnniversaryForMonth(widget, yearMonth, customizations)
                ?.let(events::add)
            events.addAll(generateMilestonesForMonth(widget, yearMonth, customizations))
            events.addAll(generateRoundDaysForMonth(widget, yearMonth, customizations))
        }

        CalendarEventRules.filterCustomEvents(customEvents, widgetIds)
            .filter { it.dateMillis in monthStart until nextMonthStart }
            .forEach { customEvent ->
                events.add(
                    CalendarEvent(
                        id = customEvent.id,
                        widgetId = customEvent.widgetId,
                        dateMillis = customEvent.dateMillis,
                        type = EventType.CUSTOM,
                        originalTitle = customEvent.title,
                        customTitle = null,
                        note = customEvent.note,
                        googleCalendarEventId = customEvent.googleCalendarEventId,
                        exportedAt = customEvent.exportedAt
                    )
                )
            }

        CalendarEventRules.deduplicate(events)
    }

    /**
     * Get all events for a specific date.
     */
    suspend fun getEventsForDate(
        date: LocalDate,
        widgets: List<WidgetInfo>
    ): List<CalendarEvent> {
        val yearMonth = YearMonth.from(date)
        val allEvents = getEventsForMonth(yearMonth, widgets)

        val dayStart = DateUtils.localDateToEpochMillis(date)
        val dayEnd = DateUtils.localDateToEpochMillis(date.plusDays(1))

        return allEvents.filter { it.dateMillis in dayStart until dayEnd }
    }

    private fun generateAnniversaryForMonth(
        widget: WidgetInfo,
        yearMonth: YearMonth,
        customizations: Map<String, EventCustomization>
    ): CalendarEvent? {
        val startDate = DateUtils.epochMillisToLocalDate(widget.startDateMillis)

        if (startDate.month != yearMonth.month) return null

        val dayOfMonth = minOf(startDate.dayOfMonth, yearMonth.lengthOfMonth())
        val anniversaryDate = LocalDate.of(yearMonth.year, startDate.month, dayOfMonth)

        if (!anniversaryDate.isAfter(startDate)) return null

        val years = yearMonth.year - startDate.year
        val dateMillis = DateUtils.localDateToEpochMillis(anniversaryDate)
        val eventKey = "${widget.widgetId}_${dateMillis}_${EventType.ANNIVERSARY.name}"
        val customization = customizations[eventKey]

        return CalendarEvent(
            id = "${widget.widgetId}_anniversary_$years",
            widgetId = widget.widgetId,
            dateMillis = dateMillis,
            type = EventType.ANNIVERSARY,
            originalTitle = textProvider.anniversary(years),
            customTitle = customization?.customTitle,
            note = customization?.note,
            googleCalendarEventId = customization?.googleCalendarEventId,
            exportedAt = customization?.exportedAt
        )
    }

    private fun generateMonthlyAnniversaryForMonth(
        widget: WidgetInfo,
        yearMonth: YearMonth,
        customizations: Map<String, EventCustomization>
    ): CalendarEvent? {
        val startDate = DateUtils.epochMillisToLocalDate(widget.startDateMillis)

        val dayOfMonth = minOf(startDate.dayOfMonth, yearMonth.lengthOfMonth())
        val monthlyDate = LocalDate.of(yearMonth.year, yearMonth.month, dayOfMonth)

        if (!monthlyDate.isAfter(startDate)) return null

        // Yearly anniversaries are covered by ANNIVERSARY.
        if (startDate.month == yearMonth.month && startDate.dayOfMonth == dayOfMonth) return null

        val totalMonths =
            (yearMonth.year - startDate.year) * 12 + (yearMonth.monthValue - startDate.monthValue)
        val dateMillis = DateUtils.localDateToEpochMillis(monthlyDate)
        val eventKey = "${widget.widgetId}_${dateMillis}_${EventType.MONTHLY_ANNIVERSARY.name}"
        val customization = customizations[eventKey]

        return CalendarEvent(
            id = "${widget.widgetId}_monthly_$totalMonths",
            widgetId = widget.widgetId,
            dateMillis = dateMillis,
            type = EventType.MONTHLY_ANNIVERSARY,
            originalTitle = textProvider.monthlyAnniversary(totalMonths),
            customTitle = customization?.customTitle,
            note = customization?.note,
            googleCalendarEventId = customization?.googleCalendarEventId,
            exportedAt = customization?.exportedAt
        )
    }

    private fun generateMilestonesForMonth(
        widget: WidgetInfo,
        yearMonth: YearMonth,
        customizations: Map<String, EventCustomization>
    ): List<CalendarEvent> {
        val milestones = MilestoneCalculator.calculateMilestones(widget.startDateMillis)

        val monthStartDate = yearMonth.atDay(1)
        val monthStart = DateUtils.localDateToEpochMillis(monthStartDate)
        val monthEnd = DateUtils.localDateToEpochMillis(monthStartDate.plusMonths(1))

        val startDate = DateUtils.epochMillisToLocalDate(widget.startDateMillis)
        val monthlyDate = LocalDate.of(
            yearMonth.year,
            yearMonth.month,
            minOf(startDate.dayOfMonth, yearMonth.lengthOfMonth())
        )

        return milestones
            .filter { it.dateMillis in monthStart until monthEnd }
            .filter { milestone ->
                val milestoneDate = DateUtils.epochMillisToLocalDate(milestone.dateMillis)
                val isYearlyAnniversary =
                    milestoneDate.month == startDate.month &&
                        milestoneDate.dayOfMonth == startDate.dayOfMonth
                val isMonthlyAnniversary =
                    monthlyDate.isAfter(startDate) && milestoneDate == monthlyDate
                !isYearlyAnniversary && !isMonthlyAnniversary
            }
            .map { milestone ->
                val eventKey =
                    "${widget.widgetId}_${milestone.dateMillis}_${EventType.MILESTONE.name}"
                val customization = customizations[eventKey]

                CalendarEvent(
                    id = "${widget.widgetId}_milestone_${milestone.type.name}_${milestone.multiplier}",
                    widgetId = widget.widgetId,
                    dateMillis = milestone.dateMillis,
                    type = EventType.MILESTONE,
                    originalTitle = textProvider.milestone(
                        milestone.type,
                        milestone.multiplier
                    ),
                    customTitle = customization?.customTitle,
                    note = customization?.note,
                    googleCalendarEventId = customization?.googleCalendarEventId,
                    exportedAt = customization?.exportedAt
                )
            }
    }

    private fun generateRoundDaysForMonth(
        widget: WidgetInfo,
        yearMonth: YearMonth,
        customizations: Map<String, EventCustomization>
    ): List<CalendarEvent> {
        val startDate = DateUtils.epochMillisToLocalDate(widget.startDateMillis)

        val monthStart = yearMonth.atDay(1)
        val monthEnd = yearMonth.atEndOfMonth()

        val roundDays = listOf(
            50, 100, 150, 200, 250, 300, 365, 500, 750, 1000,
            1500, 2000, 2500, 3000, 3650, 5000, 7300, 10000
        )

        return roundDays.mapNotNull { days ->
            val eventDate = startDate.plusDays(days.toLong())

            if (eventDate.isBefore(monthStart) || eventDate.isAfter(monthEnd)) {
                return@mapNotNull null
            }

            val dateMillis = DateUtils.localDateToEpochMillis(eventDate)
            val eventKey = "${widget.widgetId}_${dateMillis}_${EventType.ROUND_DAYS.name}"
            val customization = customizations[eventKey]

            CalendarEvent(
                id = "${widget.widgetId}_rounddays_$days",
                widgetId = widget.widgetId,
                dateMillis = dateMillis,
                type = EventType.ROUND_DAYS,
                originalTitle = textProvider.roundDays(days),
                customTitle = customization?.customTitle,
                note = customization?.note,
                googleCalendarEventId = customization?.googleCalendarEventId,
                exportedAt = customization?.exportedAt
            )
        }
    }

    // endregion

    // region Helpers

    /**
     * Create a new custom event with a unique ID.
     */
    fun createCustomEvent(
        widgetId: Int? = null,
        dateMillis: Long,
        title: String,
        note: String? = null
    ): CustomEvent {
        return CustomEvent(
            id = UUID.randomUUID().toString(),
            widgetId = widgetId,
            dateMillis = dateMillis,
            title = title,
            note = note
        )
    }

    // endregion
}
