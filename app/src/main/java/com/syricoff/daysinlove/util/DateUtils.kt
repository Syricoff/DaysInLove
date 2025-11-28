package com.syricoff.daysinlove.util

import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.time.temporal.ChronoUnit

/**
 * Utility object for date calculations and formatting.
 * Provides functions for calculating days between dates, formatting dates,
 * and parsing date strings.
 */
object DateUtils {

    /**
     * Calculates the number of days between two dates.
     * 
     * @param startEpochMillis The start date as epoch milliseconds
     * @param endEpochMillis The end date as epoch milliseconds (defaults to current time)
     * @return The number of days between the dates. Negative if start is after end.
     */
    fun daysBetween(
        startEpochMillis: Long,
        endEpochMillis: Long = System.currentTimeMillis()
    ): Long {
        val startDate = Instant.ofEpochMilli(startEpochMillis)
            .atZone(ZoneId.systemDefault())
            .toLocalDate()
        val endDate = Instant.ofEpochMilli(endEpochMillis)
            .atZone(ZoneId.systemDefault())
            .toLocalDate()
        
        return ChronoUnit.DAYS.between(startDate, endDate)
    }

    /**
     * Formats an epoch milliseconds value to a date string.
     * 
     * @param epochMillis The date as epoch milliseconds
     * @param pattern The format pattern (defaults to "dd.MM.yyyy")
     * @return The formatted date string
     */
    fun formatDate(epochMillis: Long, pattern: String = "dd.MM.yyyy"): String {
        val date = Instant.ofEpochMilli(epochMillis)
            .atZone(ZoneId.systemDefault())
            .toLocalDate()
        val formatter = DateTimeFormatter.ofPattern(pattern)
        return date.format(formatter)
    }

    /**
     * Parses a date string to epoch milliseconds.
     * 
     * @param dateString The date string to parse
     * @param pattern The format pattern (defaults to "dd.MM.yyyy")
     * @return The epoch milliseconds value, or null if parsing fails
     */
    fun parseDate(dateString: String, pattern: String = "dd.MM.yyyy"): Long? {
        return try {
            val formatter = DateTimeFormatter.ofPattern(pattern)
            val localDate = LocalDate.parse(dateString, formatter)
            localDate.atStartOfDay(ZoneId.systemDefault())
                .toInstant()
                .toEpochMilli()
        } catch (e: Exception) {
            null
        }
    }
}
