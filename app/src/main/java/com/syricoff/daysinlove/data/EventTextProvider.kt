package com.syricoff.daysinlove.data

import android.content.Context
import com.syricoff.daysinlove.R
import com.syricoff.daysinlove.util.MilestoneCalculator
import java.util.Locale

/**
 * Supplies localized titles for generated calendar events.
 *
 * Keeping Android resources behind this interface lets [CalendarRepository]
 * stay free of Context/Resources and makes event generation testable.
 */
interface EventTextProvider {
    fun anniversary(years: Int): String
    fun monthlyAnniversary(months: Int): String
    fun milestone(type: MilestoneCalculator.MilestoneType, multiplier: Int): String
    fun roundDays(days: Int): String
}

class AndroidEventTextProvider(context: Context) : EventTextProvider {

    private val resources = context.applicationContext.resources

    override fun anniversary(years: Int): String =
        resources.getQuantityString(R.plurals.anniversary_years, years, years)

    override fun monthlyAnniversary(months: Int): String =
        resources.getQuantityString(R.plurals.milestone_months, months, months)

    override fun milestone(
        type: MilestoneCalculator.MilestoneType,
        multiplier: Int
    ): String = when (type) {
        MilestoneCalculator.MilestoneType.WEEK ->
            resources.getQuantityString(R.plurals.milestone_weeks, multiplier, multiplier)

        MilestoneCalculator.MilestoneType.MONTH ->
            resources.getQuantityString(R.plurals.milestone_months, multiplier, multiplier)

        MilestoneCalculator.MilestoneType.SIX_MONTHS -> {
            if (multiplier == 1) {
                resources.getString(R.string.milestone_6_months)
            } else {
                val years = (multiplier * 6) / 12.0
                if (years % 1.0 == 0.0) {
                    resources.getQuantityString(
                        R.plurals.milestone_years,
                        years.toInt(),
                        years.toInt()
                    )
                } else {
                    val formattedYears = String.format(Locale.getDefault(), "%.1f", years)
                    resources.getQuantityString(
                        R.plurals.milestone_years_fractional,
                        years.toInt(),
                        formattedYears
                    )
                }
            }
        }

        MilestoneCalculator.MilestoneType.YEAR ->
            resources.getQuantityString(R.plurals.milestone_years, multiplier, multiplier)
    }

    override fun roundDays(days: Int): String =
        resources.getQuantityString(R.plurals.milestone_days, days, days)
}
