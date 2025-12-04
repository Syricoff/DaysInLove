package com.syricoff.daysinlove.domain.models

import com.syricoff.daysinlove.util.MilestoneCalculator

/**
 * Domain model representing a milestone
 */
data class Milestone(
    val type: MilestoneCalculator.MilestoneType,
    val multiplier: Int,
    val dateMillis: Long,
    val daysFromStart: Long
) {
    val displayName: String
        get() = when (type) {
            MilestoneCalculator.MilestoneType.WEEK -> "$multiplier Week${if (multiplier > 1) "s" else ""}"
            MilestoneCalculator.MilestoneType.MONTH -> "$multiplier Month${if (multiplier > 1) "s" else ""}"
            MilestoneCalculator.MilestoneType.SIX_MONTHS -> {
                if (multiplier == 1) {
                    "6 Months"
                } else {
                    val years = (multiplier * 6) / 12.0
                    if (years % 1.0 == 0.0) {
                        "${years.toInt()} Year${if (years >= 2) "s" else ""}"
                    } else {
                        "$years Years"
                    }
                }
            }
            MilestoneCalculator.MilestoneType.YEAR -> "$multiplier Year${if (multiplier > 1) "s" else ""}"
        }
}
