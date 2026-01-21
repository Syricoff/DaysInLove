package com.syricoff.daysinlove.domain.models

import androidx.compose.runtime.Immutable
import com.syricoff.daysinlove.util.MilestoneCalculator

/**
 * Domain model representing a milestone
 */
@Immutable
data class Milestone(
    val type: MilestoneCalculator.MilestoneType,
    val multiplier: Int,
    val dateMillis: Long,
    val daysFromStart: Long
)
