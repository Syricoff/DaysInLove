package com.syricoff.daysinlove.util

import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId
import java.time.ZoneOffset
import java.time.format.DateTimeFormatter
import java.time.temporal.ChronoUnit

/**
 * Utility object for date calculations and formatting.
 *
 * The app stores all "calendar dates" as epoch milliseconds of local midnight
 * ([ZoneId.systemDefault]). Material3 `DatePicker`, however, works with UTC
 * midnight. The conversion helpers below keep those two representations apart
 * so a selected date never shifts by a day in negative UTC offsets.
 */
object DateUtils {

    /**
     * Converts a local calendar date to epoch milliseconds at local midnight.
     */
    fun localDateToEpochMillis(
        date: LocalDate,
        zoneId: ZoneId = ZoneId.systemDefault()
    ): Long = date.atStartOfDay(zoneId).toInstant().toEpochMilli()

    /**
     * Converts epoch milliseconds to the local calendar date they represent.
     */
    fun epochMillisToLocalDate(
        epochMillis: Long,
        zoneId: ZoneId = ZoneId.systemDefault()
    ): LocalDate = Instant.ofEpochMilli(epochMillis).atZone(zoneId).toLocalDate()

    /**
     * Converts the value returned by Material3 `DatePicker`
     * (UTC midnight) to a local calendar date.
     */
    fun datePickerMillisToLocalDate(utcMillis: Long): LocalDate =
        Instant.ofEpochMilli(utcMillis).atZone(ZoneOffset.UTC).toLocalDate()

    /**
     * Converts a local calendar date to the value expected by Material3
     * `DatePicker` (UTC midnight).
     */
    fun localDateToDatePickerMillis(date: LocalDate): Long =
        date.atStartOfDay(ZoneOffset.UTC).toInstant().toEpochMilli()

    /**
     * Epoch milliseconds for today's local midnight.
     */
    fun startOfTodayMillis(zoneId: ZoneId = ZoneId.systemDefault()): Long =
        localDateToEpochMillis(LocalDate.now(zoneId), zoneId)

    /**
     * Calculates the number of calendar days between two instants.
     * Time of day and DST transitions do not affect the result.
     *
     * @param startEpochMillis The start date as epoch milliseconds
     * @param endEpochMillis The end date as epoch milliseconds (defaults to now)
     * @return The number of days between the dates. Negative if start is after end.
     */
    fun daysBetween(
        startEpochMillis: Long,
        endEpochMillis: Long = System.currentTimeMillis()
    ): Long {
        val startDate = epochMillisToLocalDate(startEpochMillis)
        val endDate = epochMillisToLocalDate(endEpochMillis)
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
        val date = epochMillisToLocalDate(epochMillis)
        val formatter = DateTimeFormatter.ofPattern(pattern)
        return date.format(formatter)
    }

    /**
     * Parses a date string to epoch milliseconds at local midnight.
     *
     * @param dateString The date string to parse
     * @param pattern The format pattern (defaults to "dd.MM.yyyy")
     * @return The epoch milliseconds value, or null if parsing fails
     */
    fun parseDate(dateString: String, pattern: String = "dd.MM.yyyy"): Long? {
        return try {
            val formatter = DateTimeFormatter.ofPattern(pattern)
            localDateToEpochMillis(LocalDate.parse(dateString, formatter))
        } catch (e: Exception) {
            null
        }
    }
}
