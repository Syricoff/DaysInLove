package com.syricoff.daysinlove.util

import io.kotest.core.spec.style.StringSpec
import io.kotest.matchers.collections.shouldBeSortedBy
import io.kotest.matchers.collections.shouldHaveSize
import io.kotest.matchers.shouldBe
import java.time.LocalDate

class MilestoneCalculatorTest : StringSpec({

    "first month milestone is exactly one month after the start date" {
        val start = LocalDate.of(2024, 1, 15)
        val startMillis = DateUtils.localDateToEpochMillis(start)

        val milestones = MilestoneCalculator.calculateMilestones(startMillis)
        val firstMonth = milestones.first {
            it.type == MilestoneCalculator.MilestoneType.MONTH
        }

        DateUtils.epochMillisToLocalDate(firstMonth.dateMillis) shouldBe LocalDate.of(2024, 2, 15)
        firstMonth.multiplier shouldBe 1
    }

    "six-month milestones are generated for half-year anniversaries" {
        val start = LocalDate.of(2024, 1, 15)
        val startMillis = DateUtils.localDateToEpochMillis(start)

        val milestones = MilestoneCalculator.calculateMilestones(startMillis)
        val firstHalfYear = milestones.first {
            it.type == MilestoneCalculator.MilestoneType.SIX_MONTHS && it.multiplier == 1
        }

        DateUtils.epochMillisToLocalDate(firstHalfYear.dateMillis) shouldBe LocalDate.of(2024, 7, 15)
    }

    "weekly milestones are generated for the first month" {
        val start = LocalDate.of(2024, 1, 15)
        val startMillis = DateUtils.localDateToEpochMillis(start)

        val milestones = MilestoneCalculator.calculateMilestones(startMillis)
        val firstWeek = milestones.first {
            it.type == MilestoneCalculator.MilestoneType.WEEK && it.multiplier == 1
        }

        DateUtils.epochMillisToLocalDate(firstWeek.dateMillis) shouldBe LocalDate.of(2024, 1, 22)
    }

    "milestones sharing a date keep the most meaningful label" {
        val start = LocalDate.of(2024, 1, 1)
        val startMillis = DateUtils.localDateToEpochMillis(start)

        val sixMonths = MilestoneCalculator.calculateMilestones(startMillis).filter {
            DateUtils.epochMillisToLocalDate(it.dateMillis) == LocalDate.of(2024, 7, 1)
        }

        sixMonths shouldHaveSize 1
        sixMonths.single().type shouldBe MilestoneCalculator.MilestoneType.SIX_MONTHS
    }

    "milestones are sorted by date" {
        val startMillis = DateUtils.localDateToEpochMillis(LocalDate.of(2023, 5, 20))

        val milestones = MilestoneCalculator.calculateMilestones(startMillis)

        milestones shouldBeSortedBy { it.dateMillis }
    }

    "relevant milestones split past and upcoming around now" {
        val startMillis = DateUtils.localDateToEpochMillis(LocalDate.of(2024, 1, 1))
        val now = DateUtils.localDateToEpochMillis(LocalDate.of(2024, 3, 1))

        val window = MilestoneCalculator.getRelevantMilestones(startMillis, now)

        window.lastPast?.let {
            (it.dateMillis < now) shouldBe true
        }
        window.upcoming.forEach {
            (it.dateMillis >= now) shouldBe true
        }
    }

    "a milestone that falls today stays in the upcoming list" {
        // 2024-01-29 is exactly 4 weeks after the start date.
        val startMillis = DateUtils.localDateToEpochMillis(LocalDate.of(2024, 1, 1))
        val today = DateUtils.localDateToEpochMillis(LocalDate.of(2024, 1, 29))

        val window = MilestoneCalculator.getRelevantMilestones(startMillis, today)

        DateUtils.epochMillisToLocalDate(window.upcoming.first().dateMillis) shouldBe
            LocalDate.of(2024, 1, 29)
    }
})
