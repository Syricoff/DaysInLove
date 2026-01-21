package com.syricoff.daysinlove.ui.components

import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Celebration
import androidx.compose.material.icons.filled.Celebration
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.syricoff.daysinlove.R
import com.syricoff.daysinlove.domain.models.Milestone
import com.syricoff.daysinlove.util.DateUtils
import com.syricoff.daysinlove.util.MilestoneCalculator

@Composable
fun MilestoneCard(
    milestone: Milestone,
    isPast: Boolean,
    currentTimeMillis: Long
) {
    val context = LocalContext.current
    val daysUntil = ((milestone.dateMillis - currentTimeMillis) / (24 * 60 * 60 * 1000)).toInt()
    
    // Calculate display name locally using resources
    val displayName = when (milestone.type) {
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
                     val formattedYears = String.format(java.util.Locale.getDefault(), "%.1f", years)
                     pluralStringResource(R.plurals.milestone_years_fractional, years.toInt(), formattedYears)
                 }
             }
        }
        MilestoneCalculator.MilestoneType.YEAR -> 
             pluralStringResource(R.plurals.milestone_years, milestone.multiplier, milestone.multiplier)
    }

    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(
            containerColor = if (isPast) 
                MaterialTheme.colorScheme.surfaceVariant
            else 
                MaterialTheme.colorScheme.secondaryContainer
        ),
        elevation = CardDefaults.cardElevation(
            defaultElevation = 0.dp
        ),
        shape = MaterialTheme.shapes.medium
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Milestone icon
            Surface(
                shape = MaterialTheme.shapes.small,
                color = if (isPast)
                    MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.1f)
                else
                    MaterialTheme.colorScheme.onSecondaryContainer.copy(alpha = 0.15f)
            ) {
                Icon(
                    imageVector = if (isPast) Icons.Outlined.Celebration else Icons.Filled.Celebration,
                    contentDescription = null,
                    modifier = Modifier
                        .padding(8.dp)
                        .size(20.dp),
                    tint = if (isPast)
                        MaterialTheme.colorScheme.onSurfaceVariant
                    else
                        MaterialTheme.colorScheme.onSecondaryContainer
                )
            }
            
            Column(
                modifier = Modifier.weight(1f)
            ) {
                Text(
                    text = displayName,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = if (isPast)
                        MaterialTheme.colorScheme.onSurface
                    else
                        MaterialTheme.colorScheme.onSecondaryContainer
                )
                
                Spacer(modifier = Modifier.height(4.dp))
                
                Text(
                    text = DateUtils.formatDate(milestone.dateMillis),
                    style = MaterialTheme.typography.bodyMedium,
                    color = if (isPast)
                        MaterialTheme.colorScheme.onSurfaceVariant
                    else
                        MaterialTheme.colorScheme.onSecondaryContainer.copy(alpha = 0.8f)
                )
            }
            
            Column(
                horizontalAlignment = Alignment.End
            ) {
                val displayCount = if (isPast) -daysUntil else daysUntil
                
                Text(
                    text = "$displayCount",
                    style = MaterialTheme.typography.headlineSmall,
                    fontWeight = FontWeight.Bold,
                    color = if (isPast)
                        MaterialTheme.colorScheme.onSurface
                    else
                        MaterialTheme.colorScheme.onSecondaryContainer
                )
                
                Text(
                    text = if (isPast) {
                        pluralStringResource(R.plurals.days_ago_suffix, displayCount, displayCount)
                    } else {
                        pluralStringResource(R.plurals.days_suffix, displayCount, displayCount)
                    },
                    style = MaterialTheme.typography.labelSmall,
                    color = if (isPast)
                        MaterialTheme.colorScheme.onSurfaceVariant
                    else
                        MaterialTheme.colorScheme.onSecondaryContainer.copy(alpha = 0.8f)
                )
            }
        }
    }
}
