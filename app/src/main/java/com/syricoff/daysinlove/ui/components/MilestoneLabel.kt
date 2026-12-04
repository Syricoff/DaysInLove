package com.syricoff.daysinlove.ui.components

import androidx.compose.runtime.Composable
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import com.syricoff.daysinlove.R
import com.syricoff.daysinlove.domain.models.Milestone
import com.syricoff.daysinlove.util.MilestoneCalculator
import java.util.Locale

/** Human-readable milestone name, shared by the hero card and timeline. */
@Composable
fun milestoneDisplayName(milestone: Milestone): String = when (milestone.type) {
    MilestoneCalculator.MilestoneType.WEEK ->
        pluralStringResource(R.plurals.milestone_weeks, milestone.multiplier, milestone.multiplier)

    MilestoneCalculator.MilestoneType.MONTH ->
        pluralStringResource(R.plurals.milestone_months, milestone.multiplier, milestone.multiplier)

    MilestoneCalculator.MilestoneType.SIX_MONTHS -> {
        if (milestone.multiplier == 1) {
            stringResource(R.string.milestone_6_months)
        } else {
            val years = (milestone.multiplier * 6) / 12.0
            if (years % 1.0 == 0.0) {
                pluralStringResource(R.plurals.milestone_years, years.toInt(), years.toInt())
            } else {
                val formattedYears = String.format(Locale.getDefault(), "%.1f", years)
                pluralStringResource(R.plurals.milestone_years_fractional, years.toInt(), formattedYears)
            }
        }
    }

    MilestoneCalculator.MilestoneType.YEAR ->
        pluralStringResource(R.plurals.milestone_years, milestone.multiplier, milestone.multiplier)
}
