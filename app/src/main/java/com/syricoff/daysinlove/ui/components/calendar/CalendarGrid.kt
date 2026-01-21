package com.syricoff.daysinlove.ui.components.calendar

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.syricoff.daysinlove.domain.models.CalendarEvent
import java.time.DayOfWeek
import java.time.LocalDate
import java.time.YearMonth
import java.time.ZoneId
import java.time.format.TextStyle
import java.time.temporal.WeekFields
import java.util.Locale

/**
 * Calendar grid showing days of the month with events
 */
@Composable
fun CalendarGrid(
    yearMonth: YearMonth,
    selectedDate: LocalDate?,
    events: List<CalendarEvent>,
    startDates: List<LocalDate>,
    onDateSelected: (LocalDate) -> Unit,
    modifier: Modifier = Modifier
) {
    val today = remember { LocalDate.now() }
    val firstDayOfWeek = remember { WeekFields.of(Locale.getDefault()).firstDayOfWeek }
    
    // Generate day headers (Mon, Tue, etc.)
    val dayHeaders = remember(firstDayOfWeek) {
        (0..6).map { offset ->
            val day = firstDayOfWeek.plus(offset.toLong())
            day.getDisplayName(TextStyle.SHORT, Locale.getDefault())
        }
    }
    
    // Calculate calendar grid
    val calendarDays = remember(yearMonth, firstDayOfWeek) {
        calculateCalendarDays(yearMonth, firstDayOfWeek)
    }
    
    Column(modifier = modifier.fillMaxWidth()) {
        // Day of week headers
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 8.dp),
            horizontalArrangement = Arrangement.SpaceEvenly
        ) {
            dayHeaders.forEach { dayName ->
                Box(
                    modifier = Modifier.weight(1f),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = dayName,
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.Medium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        textAlign = TextAlign.Center
                    )
                }
            }
        }
        
        // Calendar grid (6 weeks max)
        calendarDays.chunked(7).forEach { week ->
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceEvenly
            ) {
                week.forEach { date ->
                    val dayEvents = getEventsForDate(date, events)
                    // Only highlight as start date if it's the exact start date (with year check)
                    val isStartDate = startDates.any { it == date }
                    
                    CalendarDayCell(
                        date = date,
                        isSelected = date == selectedDate,
                        isToday = date == today,
                        isCurrentMonth = date.month == yearMonth.month,
                        isStartDate = isStartDate,
                        events = dayEvents,
                        onClick = { onDateSelected(date) },
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        }
    }
}

/**
 * Calculate all days to display in the calendar grid (including days from adjacent months)
 */
private fun calculateCalendarDays(
    yearMonth: YearMonth,
    firstDayOfWeek: DayOfWeek
): List<LocalDate> {
    val days = mutableListOf<LocalDate>()
    val firstOfMonth = yearMonth.atDay(1)
    
    // Find the first day to display (may be from previous month)
    var current = firstOfMonth
    while (current.dayOfWeek != firstDayOfWeek) {
        current = current.minusDays(1)
    }
    
    // Add 6 weeks (42 days) to cover all possible month layouts
    repeat(42) {
        days.add(current)
        current = current.plusDays(1)
    }
    
    return days
}

/**
 * Get events that fall on a specific date
 */
private fun getEventsForDate(
    date: LocalDate,
    events: List<CalendarEvent>
): List<CalendarEvent> {
    val dayStart = date.atStartOfDay(ZoneId.systemDefault()).toInstant().toEpochMilli()
    val dayEnd = date.plusDays(1).atStartOfDay(ZoneId.systemDefault()).toInstant().toEpochMilli()
    
    return events.filter { it.dateMillis in dayStart until dayEnd }
}
