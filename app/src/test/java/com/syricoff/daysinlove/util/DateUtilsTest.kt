package com.syricoff.daysinlove.util

import io.kotest.core.spec.style.StringSpec
import io.kotest.matchers.shouldBe
import java.time.LocalDate
import java.time.ZoneId
import java.time.ZoneOffset

class DateUtilsTest : StringSpec({

    "DatePicker UTC millis convert back to the same calendar date" {
        val date = LocalDate.of(2024, 2, 29)
        val pickerMillis = DateUtils.localDateToDatePickerMillis(date)

        DateUtils.datePickerMillisToLocalDate(pickerMillis) shouldBe date
    }

    "DatePicker value is UTC midnight, not local midnight" {
        val utcMidnight = LocalDate.of(2024, 3, 1)
            .atStartOfDay(ZoneOffset.UTC)
            .toInstant()
            .toEpochMilli()

        DateUtils.datePickerMillisToLocalDate(utcMidnight) shouldBe LocalDate.of(2024, 3, 1)
    }

    "local date round-trips in a negative UTC offset zone" {
        val zone = ZoneId.of("America/New_York")
        val date = LocalDate.of(2024, 1, 15)

        val millis = DateUtils.localDateToEpochMillis(date, zone)

        DateUtils.epochMillisToLocalDate(millis, zone) shouldBe date
    }

    "local date round-trips in a positive UTC offset zone" {
        val zone = ZoneId.of("Europe/Moscow")
        val date = LocalDate.of(2024, 7, 1)

        val millis = DateUtils.localDateToEpochMillis(date, zone)

        DateUtils.epochMillisToLocalDate(millis, zone) shouldBe date
    }

    "daysBetween returns calendar days across a DST transition" {
        // Clocks move forward in Europe/Berlin on 2024-03-31.
        val start = DateUtils.localDateToEpochMillis(LocalDate.of(2024, 3, 30))
        val end = DateUtils.localDateToEpochMillis(LocalDate.of(2024, 4, 1))

        DateUtils.daysBetween(start, end) shouldBe 2
    }

    "daysBetween ignores the time of day" {
        val date = LocalDate.of(2024, 5, 10)
        val start = DateUtils.localDateToEpochMillis(date)
        val end = DateUtils.localDateToEpochMillis(date.plusDays(3))

        DateUtils.daysBetween(start, end) shouldBe 3
        DateUtils.daysBetween(end, start) shouldBe -3
    }
})
