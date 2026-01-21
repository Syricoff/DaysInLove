package com.syricoff.daysinlove.data

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.syricoff.daysinlove.domain.models.CalendarEvent
import com.syricoff.daysinlove.domain.models.CustomEvent
import com.syricoff.daysinlove.domain.models.EventCustomization
import com.syricoff.daysinlove.domain.models.EventType
import com.syricoff.daysinlove.domain.models.WidgetInfo
import com.syricoff.daysinlove.util.MilestoneCalculator
import com.syricoff.daysinlove.R
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.withContext
import org.json.JSONArray
import org.json.JSONObject
import java.time.Instant
import java.time.LocalDate
import java.time.YearMonth
import java.time.ZoneId
import java.util.UUID

// Separate DataStore for calendar data
private val Context.calendarDataStore: DataStore<Preferences> by preferencesDataStore("calendar_preferences")

/**
 * Repository for managing calendar events and customizations
 * Uses DataStore with JSON serialization for persistence
 */
class CalendarRepository(private val context: Context) {

    private companion object {
        val CUSTOMIZATIONS = stringPreferencesKey("event_customizations")
        val CUSTOM_EVENTS = stringPreferencesKey("custom_events")
    }

    // region Customizations

    /**
     * Flow of all event customizations
     */
    val customizationsFlow: Flow<Map<String, EventCustomization>> = context.calendarDataStore.data.map { preferences ->
        val json = preferences[CUSTOMIZATIONS] ?: return@map emptyMap()
        parseCustomizationsJson(json)
    }

    /**
     * Save customization for an event
     */
    suspend fun saveCustomization(customization: EventCustomization) {
        context.calendarDataStore.edit { preferences ->
            val current = preferences[CUSTOMIZATIONS]?.let { parseCustomizationsJson(it) } ?: emptyMap()
            val updated = current.toMutableMap()
            updated[customization.eventKey] = customization
            preferences[CUSTOMIZATIONS] = serializeCustomizationsJson(updated)
        }
    }

    /**
     * Delete customization for an event
     */
    suspend fun deleteCustomization(eventKey: String) {
        context.calendarDataStore.edit { preferences ->
            val current = preferences[CUSTOMIZATIONS]?.let { parseCustomizationsJson(it) } ?: emptyMap()
            val updated = current.toMutableMap()
            updated.remove(eventKey)
            preferences[CUSTOMIZATIONS] = serializeCustomizationsJson(updated)
        }
    }

    /**
     * Get customization for a specific event
     */
    suspend fun getCustomization(eventKey: String): EventCustomization? {
        return customizationsFlow.first()[eventKey]
    }

    // endregion

    // region Custom Events

    /**
     * Flow of all custom events
     */
    val customEventsFlow: Flow<List<CustomEvent>> = context.calendarDataStore.data.map { preferences ->
        val json = preferences[CUSTOM_EVENTS] ?: return@map emptyList()
        parseCustomEventsJson(json)
    }

    /**
     * Add a new custom event
     */
    suspend fun addCustomEvent(event: CustomEvent) {
        context.calendarDataStore.edit { preferences ->
            val current = preferences[CUSTOM_EVENTS]?.let { parseCustomEventsJson(it) } ?: emptyList()
            val updated = current + event
            preferences[CUSTOM_EVENTS] = serializeCustomEventsJson(updated)
        }
    }

    /**
     * Update an existing custom event
     */
    suspend fun updateCustomEvent(event: CustomEvent) {
        context.calendarDataStore.edit { preferences ->
            val current = preferences[CUSTOM_EVENTS]?.let { parseCustomEventsJson(it) } ?: emptyList()
            val updated = current.map { if (it.id == event.id) event else it }
            preferences[CUSTOM_EVENTS] = serializeCustomEventsJson(updated)
        }
    }

    /**
     * Delete a custom event
     */
    suspend fun deleteCustomEvent(eventId: String) {
        context.calendarDataStore.edit { preferences ->
            val current = preferences[CUSTOM_EVENTS]?.let { parseCustomEventsJson(it) } ?: emptyList()
            val updated = current.filter { it.id != eventId }
            preferences[CUSTOM_EVENTS] = serializeCustomEventsJson(updated)
        }
    }

    // endregion

    // region Event Generation

    /**
     * Generate all calendar events for a given month
     * Combines auto-generated milestones/anniversaries with custom events
     */
    suspend fun getEventsForMonth(
        yearMonth: YearMonth,
        widgets: List<WidgetInfo>
    ): List<CalendarEvent> = withContext(Dispatchers.IO) {
        val events = mutableListOf<CalendarEvent>()
        val customizations = customizationsFlow.first()
        val customEvents = customEventsFlow.first()

        val monthStart = yearMonth.atDay(1).atStartOfDay(ZoneId.systemDefault()).toInstant().toEpochMilli()
        val monthEnd = yearMonth.atEndOfMonth().atStartOfDay(ZoneId.systemDefault()).toInstant().toEpochMilli()

        // Generate events for each widget
        widgets.forEach { widget ->
            // Generate yearly anniversary event
            val anniversaryEvent = generateAnniversaryForMonth(widget, yearMonth, customizations)
            if (anniversaryEvent != null) {
                events.add(anniversaryEvent)
            }
            
            // Generate monthly anniversary event
            val monthlyAnniversaryEvent = generateMonthlyAnniversaryForMonth(widget, yearMonth, customizations)
            if (monthlyAnniversaryEvent != null) {
                events.add(monthlyAnniversaryEvent)
            }

            // Generate milestone events (6 months, etc.) - excluding yearly ones to avoid duplicates
            val milestoneEvents = generateMilestonesForMonth(widget, yearMonth, customizations)
            events.addAll(milestoneEvents)
            
            // Generate round days events (100, 500, 1000, etc.)
            val roundDaysEvents = generateRoundDaysForMonth(widget, yearMonth, customizations)
            events.addAll(roundDaysEvents)
        }

        // Add custom events for this month
        customEvents
            .filter { it.dateMillis in monthStart..monthEnd }
            .forEach { customEvent ->
                val eventKey = "custom_${customEvent.dateMillis}_${customEvent.id}"
                events.add(
                    CalendarEvent(
                        id = customEvent.id,
                        widgetId = customEvent.widgetId,
                        dateMillis = customEvent.dateMillis,
                        type = EventType.CUSTOM,
                        originalTitle = customEvent.title,
                        customTitle = null, // Custom events use title directly
                        note = customEvent.note,
                        googleCalendarEventId = customEvent.googleCalendarEventId
                    )
                )
            }

        events.sortedBy { it.dateMillis }
    }

    /**
     * Get all events for a specific date
     */
    suspend fun getEventsForDate(
        date: LocalDate,
        widgets: List<WidgetInfo>
    ): List<CalendarEvent> {
        val yearMonth = YearMonth.from(date)
        val allEvents = getEventsForMonth(yearMonth, widgets)
        
        val dayStart = date.atStartOfDay(ZoneId.systemDefault()).toInstant().toEpochMilli()
        val dayEnd = date.plusDays(1).atStartOfDay(ZoneId.systemDefault()).toInstant().toEpochMilli()
        
        return allEvents.filter { it.dateMillis in dayStart until dayEnd }
    }

    private fun generateAnniversaryForMonth(
        widget: WidgetInfo,
        yearMonth: YearMonth,
        customizations: Map<String, EventCustomization>
    ): CalendarEvent? {
        val startDate = Instant.ofEpochMilli(widget.startDateMillis)
            .atZone(ZoneId.systemDefault())
            .toLocalDate()

        // Check if anniversary falls in this month
        if (startDate.month != yearMonth.month) return null

        // Handle edge case for day that doesn't exist in some months (e.g., 31st)
        val dayOfMonth = minOf(startDate.dayOfMonth, yearMonth.lengthOfMonth())
        val anniversaryDate = LocalDate.of(yearMonth.year, startDate.month, dayOfMonth)
        
        // Skip if anniversary is before or on the start date (no 0th anniversary)
        if (!anniversaryDate.isAfter(startDate)) return null

        val years = yearMonth.year - startDate.year
        val originalTitle = context.resources.getQuantityString(R.plurals.anniversary_years, years, years)
        
        val dateMillis = anniversaryDate.atStartOfDay(ZoneId.systemDefault()).toInstant().toEpochMilli()
        val eventKey = "${widget.widgetId}_${dateMillis}_${EventType.ANNIVERSARY.name}"
        val customization = customizations[eventKey]

        return CalendarEvent(
            id = "${widget.widgetId}_anniversary_$years",
            widgetId = widget.widgetId,
            dateMillis = dateMillis,
            type = EventType.ANNIVERSARY,
            originalTitle = originalTitle,
            customTitle = customization?.customTitle,
            note = customization?.note,
            googleCalendarEventId = customization?.googleCalendarEventId
        )
    }
    
    private fun generateMonthlyAnniversaryForMonth(
        widget: WidgetInfo,
        yearMonth: YearMonth,
        customizations: Map<String, EventCustomization>
    ): CalendarEvent? {
        val startDate = Instant.ofEpochMilli(widget.startDateMillis)
            .atZone(ZoneId.systemDefault())
            .toLocalDate()

        // Handle edge case for day that doesn't exist in some months (e.g., 31st)
        val dayOfMonth = minOf(startDate.dayOfMonth, yearMonth.lengthOfMonth())
        val monthlyDate = LocalDate.of(yearMonth.year, yearMonth.month, dayOfMonth)
        
        // Skip if this is the start date itself
        if (!monthlyDate.isAfter(startDate)) return null
        
        // Skip if this is a yearly anniversary (already covered by ANNIVERSARY type)
        if (startDate.month == yearMonth.month && startDate.dayOfMonth == dayOfMonth) return null

        val totalMonths = (yearMonth.year - startDate.year) * 12 + (yearMonth.monthValue - startDate.monthValue)
        val originalTitle = context.resources.getQuantityString(R.plurals.milestone_months, totalMonths, totalMonths)
        
        val dateMillis = monthlyDate.atStartOfDay(ZoneId.systemDefault()).toInstant().toEpochMilli()
        val eventKey = "${widget.widgetId}_${dateMillis}_${EventType.MONTHLY_ANNIVERSARY.name}"
        val customization = customizations[eventKey]

        return CalendarEvent(
            id = "${widget.widgetId}_monthly_$totalMonths",
            widgetId = widget.widgetId,
            dateMillis = dateMillis,
            type = EventType.MONTHLY_ANNIVERSARY,
            originalTitle = originalTitle,
            customTitle = customization?.customTitle,
            note = customization?.note,
            googleCalendarEventId = customization?.googleCalendarEventId
        )
    }

    private fun generateMilestonesForMonth(
        widget: WidgetInfo,
        yearMonth: YearMonth,
        customizations: Map<String, EventCustomization>
    ): List<CalendarEvent> {
        val milestones = MilestoneCalculator.calculateMilestones(widget.startDateMillis)
        
        val monthStart = yearMonth.atDay(1).atStartOfDay(ZoneId.systemDefault()).toInstant().toEpochMilli()
        val monthEnd = yearMonth.atEndOfMonth().plusDays(1).atStartOfDay(ZoneId.systemDefault()).toInstant().toEpochMilli()

        val startDate = Instant.ofEpochMilli(widget.startDateMillis)
            .atZone(ZoneId.systemDefault())
            .toLocalDate()

        return milestones
            .filter { it.dateMillis in monthStart until monthEnd }
            // Skip milestones that are exactly on yearly anniversaries to avoid duplicates
            .filter { milestone ->
                val milestoneDate = Instant.ofEpochMilli(milestone.dateMillis)
                    .atZone(ZoneId.systemDefault())
                    .toLocalDate()
                // Not a yearly anniversary (same month and day as start)
                !(milestoneDate.month == startDate.month && milestoneDate.dayOfMonth == startDate.dayOfMonth)
            }
            .map { milestone ->
                val eventKey = "${widget.widgetId}_${milestone.dateMillis}_${EventType.MILESTONE.name}"
                val customization = customizations[eventKey]
                
                // Construct display name using resources
                val displayName = when (milestone.type) {
                    MilestoneCalculator.MilestoneType.WEEK -> 
                         context.resources.getQuantityString(R.plurals.milestone_weeks, milestone.multiplier, milestone.multiplier)
                    MilestoneCalculator.MilestoneType.MONTH -> 
                         context.resources.getQuantityString(R.plurals.milestone_months, milestone.multiplier, milestone.multiplier)
                    MilestoneCalculator.MilestoneType.SIX_MONTHS -> {
                         if (milestone.multiplier == 1) {
                             context.getString(R.string.milestone_6_months)
                         } else {
                             val years = (milestone.multiplier * 6) / 12.0
                             if (years % 1.0 == 0.0) {
                                 context.resources.getQuantityString(R.plurals.milestone_years, years.toInt(), years.toInt())
                             } else {
                                 val formattedYears = String.format(java.util.Locale.getDefault(), "%.1f", years)
                                 context.resources.getQuantityString(R.plurals.milestone_years_fractional, years.toInt(), formattedYears)
                             }
                         }
                    }
                    MilestoneCalculator.MilestoneType.YEAR -> 
                         context.resources.getQuantityString(R.plurals.milestone_years, milestone.multiplier, milestone.multiplier)
                }

                CalendarEvent(
                    id = "${widget.widgetId}_milestone_${milestone.type.name}_${milestone.multiplier}",
                    widgetId = widget.widgetId,
                    dateMillis = milestone.dateMillis,
                    type = EventType.MILESTONE,
                    originalTitle = displayName,
                    customTitle = customization?.customTitle,
                    note = customization?.note,
                    googleCalendarEventId = customization?.googleCalendarEventId
                )
            }
    }
    
    private fun generateRoundDaysForMonth(
        widget: WidgetInfo,
        yearMonth: YearMonth,
        customizations: Map<String, EventCustomization>
    ): List<CalendarEvent> {
        val startDate = Instant.ofEpochMilli(widget.startDateMillis)
            .atZone(ZoneId.systemDefault())
            .toLocalDate()
        
        val monthStart = yearMonth.atDay(1)
        val monthEnd = yearMonth.atEndOfMonth()
        
        // Round day milestones to generate
        val roundDays = listOf(50, 100, 150, 200, 250, 300, 365, 500, 750, 1000, 1500, 2000, 2500, 3000, 3650, 5000, 7300, 10000)
        
        return roundDays.mapNotNull { days ->
            val eventDate = startDate.plusDays(days.toLong())
            
            // Check if this date falls within the month
            if (eventDate.isBefore(monthStart) || eventDate.isAfter(monthEnd)) return@mapNotNull null
            
            val dateMillis = eventDate.atStartOfDay(ZoneId.systemDefault()).toInstant().toEpochMilli()
            val eventKey = "${widget.widgetId}_${dateMillis}_${EventType.ROUND_DAYS.name}"
            val customization = customizations[eventKey]
            
            val originalTitle = context.resources.getQuantityString(R.plurals.milestone_days, days, days)
            
            CalendarEvent(
                id = "${widget.widgetId}_rounddays_$days",
                widgetId = widget.widgetId,
                dateMillis = dateMillis,
                type = EventType.ROUND_DAYS,
                originalTitle = originalTitle,
                customTitle = customization?.customTitle,
                note = customization?.note,
                googleCalendarEventId = customization?.googleCalendarEventId
            )
        }
    }

    // endregion

    // region JSON Serialization

    private fun parseCustomizationsJson(json: String): Map<String, EventCustomization> {
        return try {
            val jsonObject = JSONObject(json)
            val result = mutableMapOf<String, EventCustomization>()
            jsonObject.keys().forEach { key ->
                val obj = jsonObject.getJSONObject(key)
                result[key] = EventCustomization(
                    eventKey = key,
                    customTitle = obj.optString("customTitle").takeIf { it.isNotEmpty() },
                    note = obj.optString("note").takeIf { it.isNotEmpty() },
                    googleCalendarEventId = obj.optString("googleCalendarEventId").takeIf { it.isNotEmpty() }
                )
            }
            result
        } catch (e: Exception) {
            emptyMap()
        }
    }

    private fun serializeCustomizationsJson(customizations: Map<String, EventCustomization>): String {
        val jsonObject = JSONObject()
        customizations.forEach { (key, value) ->
            val obj = JSONObject()
            value.customTitle?.let { obj.put("customTitle", it) }
            value.note?.let { obj.put("note", it) }
            value.googleCalendarEventId?.let { obj.put("googleCalendarEventId", it) }
            jsonObject.put(key, obj)
        }
        return jsonObject.toString()
    }

    private fun parseCustomEventsJson(json: String): List<CustomEvent> {
        return try {
            val jsonArray = JSONArray(json)
            (0 until jsonArray.length()).map { i ->
                val obj = jsonArray.getJSONObject(i)
                CustomEvent(
                    id = obj.getString("id"),
                    widgetId = obj.optInt("widgetId", -1).takeIf { it != -1 },
                    dateMillis = obj.getLong("dateMillis"),
                    title = obj.getString("title"),
                    note = obj.optString("note").takeIf { it.isNotEmpty() },
                    googleCalendarEventId = obj.optString("googleCalendarEventId").takeIf { it.isNotEmpty() }
                )
            }
        } catch (e: Exception) {
            emptyList()
        }
    }

    private fun serializeCustomEventsJson(events: List<CustomEvent>): String {
        val jsonArray = JSONArray()
        events.forEach { event ->
            val obj = JSONObject()
            obj.put("id", event.id)
            event.widgetId?.let { obj.put("widgetId", it) }
            obj.put("dateMillis", event.dateMillis)
            obj.put("title", event.title)
            event.note?.let { obj.put("note", it) }
            event.googleCalendarEventId?.let { obj.put("googleCalendarEventId", it) }
            jsonArray.put(obj)
        }
        return jsonArray.toString()
    }

    // endregion

    // region Helpers

    /**
     * Create a new custom event with a unique ID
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
