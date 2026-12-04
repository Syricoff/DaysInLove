package com.syricoff.daysinlove.util

import com.syricoff.daysinlove.domain.models.Milestone
import java.time.Instant
import java.time.ZoneId
import java.time.temporal.ChronoUnit

/**
 * Calculator for computing milestone dates based on a start date.
 * Milestones include weeks, months, 6-month intervals, and years.
 */
object MilestoneCalculator {
    
    /**
     * Domain model representing a window of relevant milestones
     */
    data class MilestoneWindow(
        val lastPast: Milestone?,
        val upcoming: List<Milestone>
    )
    
    /**
     * Enum representing different types of milestones.
     * 
     * @property days The approximate number of days for this milestone type
     */
    enum class MilestoneType(val days: Long) {
        WEEK(7),
        MONTH(30),
        SIX_MONTHS(180),
        YEAR(365);
        
        /**
         * Generates multiple milestones of this type.
         * 
         * @param startDateMillis The start date in epoch milliseconds
         * @param count The number of milestones to generate
         * @return List of milestones
         */
        fun getMultiples(startDateMillis: Long, count: Int): List<Milestone> {
            val startDate = Instant.ofEpochMilli(startDateMillis)
                .atZone(ZoneId.systemDefault())
                .toLocalDate()
            
            val milestones = mutableListOf<Milestone>()
            for (i in 1..count) {
                val milestoneDate = when (this) {
                    WEEK -> startDate.plusWeeks(i.toLong())
                    MONTH -> startDate.plusMonths(i.toLong())
                    SIX_MONTHS -> startDate.plusMonths((i * 6).toLong())
                    YEAR -> startDate.plusYears(i.toLong())
                }
                
                val milestoneMillis = milestoneDate
                    .atStartOfDay(ZoneId.systemDefault())
                    .toInstant()
                    .toEpochMilli()
                
                val daysFromStart = ChronoUnit.DAYS.between(startDate, milestoneDate)
                
                milestones.add(
                    Milestone(
                        type = this,
                        multiplier = i,
                        dateMillis = milestoneMillis,
                        daysFromStart = daysFromStart
                    )
                )
            }
            return milestones
        }
    }
    
    /**
     * Calculates all milestones from a start date.
     *
     * Includes:
     * - Weeks 1-4 (first month)
     * - Months 1-12 (first year)
     * - Every 6 months up to 5 years
     * - Years 1-10
     *
     * Milestones that land on the same date are collapsed to the most
     * meaningful label (year > 6 months > month > week).
     *
     * @param startDateMillis The start date in epoch milliseconds
     * @return List of all calculated milestones, sorted by date
     */
    fun calculateMilestones(startDateMillis: Long): List<Milestone> {
        val allMilestones = mutableListOf<Milestone>()

        allMilestones.addAll(MilestoneType.WEEK.getMultiples(startDateMillis, 4))
        allMilestones.addAll(MilestoneType.MONTH.getMultiples(startDateMillis, 12))
        allMilestones.addAll(MilestoneType.SIX_MONTHS.getMultiples(startDateMillis, 10))
        allMilestones.addAll(MilestoneType.YEAR.getMultiples(startDateMillis, 10))

        return allMilestones
            .groupBy { it.dateMillis }
            .mapNotNull { (_, sameDate) ->
                sameDate.maxByOrNull { priority(it.type) }
            }
            .sortedBy { it.dateMillis }
    }

    private fun priority(type: MilestoneType): Int = when (type) {
        MilestoneType.WEEK -> 1
        MilestoneType.MONTH -> 2
        MilestoneType.SIX_MONTHS -> 3
        MilestoneType.YEAR -> 4
    }
    
    /**
     * Gets relevant milestones for display: 1 past and up to 3 upcoming.
     *
     * Comparison is done by calendar date, so a milestone that falls today is
     * still shown as upcoming instead of disappearing after midnight.
     *
     * @param startDateMillis The start date in epoch milliseconds
     * @param currentTimeMillis The current time in epoch milliseconds (defaults to now)
     * @return MilestoneWindow containing the last past milestone and upcoming milestones
     */
    fun getRelevantMilestones(
        startDateMillis: Long,
        currentTimeMillis: Long = System.currentTimeMillis()
    ): MilestoneWindow {
        val allMilestones = calculateMilestones(startDateMillis)
        val today = DateUtils.epochMillisToLocalDate(currentTimeMillis)

        val pastMilestones = allMilestones.filter {
            DateUtils.epochMillisToLocalDate(it.dateMillis) < today
        }
        val futureMilestones = allMilestones.filter {
            DateUtils.epochMillisToLocalDate(it.dateMillis) >= today
        }
        
        return MilestoneWindow(
            lastPast = pastMilestones.lastOrNull(),
            upcoming = futureMilestones.take(3)
        )
    }
}
