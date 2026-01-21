package com.syricoff.daysinlove.ui.components.calendar

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.syricoff.daysinlove.domain.models.CalendarEvent
import com.syricoff.daysinlove.domain.models.EventType
import java.time.LocalDate

import androidx.compose.ui.platform.LocalView
import android.view.HapticFeedbackConstants

/**
 * Cell representing a single day in the calendar grid
 */
@Composable
fun CalendarDayCell(
    date: LocalDate,
    isSelected: Boolean,
    isToday: Boolean,
    isCurrentMonth: Boolean,
    isStartDate: Boolean,
    events: List<CalendarEvent>,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val hasAnniversary = events.any { it.type == EventType.ANNIVERSARY }
    val hasMonthlyAnniversary = events.any { it.type == EventType.MONTHLY_ANNIVERSARY }
    val hasMilestone = events.any { it.type == EventType.MILESTONE }
    val hasRoundDays = events.any { it.type == EventType.ROUND_DAYS }
    val hasCustomEvent = events.any { it.type == EventType.CUSTOM }
    
    val backgroundColor = when {
        !isCurrentMonth -> Color.Transparent
        isSelected -> MaterialTheme.colorScheme.primaryContainer
        isStartDate -> MaterialTheme.colorScheme.tertiaryContainer
        hasAnniversary -> MaterialTheme.colorScheme.tertiaryContainer.copy(alpha = 0.6f)
        hasRoundDays -> MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.5f)
        hasMonthlyAnniversary -> MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.4f)
        hasMilestone -> MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.3f)
        else -> Color.Transparent
    }
    
    val textColor = when {
        !isCurrentMonth -> MaterialTheme.colorScheme.onSurface.copy(alpha = 0.38f)
        isSelected -> MaterialTheme.colorScheme.onPrimaryContainer
        isStartDate -> MaterialTheme.colorScheme.onTertiaryContainer
        hasAnniversary -> MaterialTheme.colorScheme.onTertiaryContainer
        hasRoundDays -> MaterialTheme.colorScheme.onPrimaryContainer
        hasMonthlyAnniversary -> MaterialTheme.colorScheme.onSecondaryContainer
        hasMilestone -> MaterialTheme.colorScheme.onSecondaryContainer
        else -> MaterialTheme.colorScheme.onSurface
    }
    
    val borderColor = when {
        isToday -> MaterialTheme.colorScheme.primary
        else -> Color.Transparent
    }
    
    val view = LocalView.current

    Box(
        modifier = modifier
            .aspectRatio(1f)
            .padding(2.dp)
            .clip(CircleShape)
            .background(backgroundColor)
            .then(
                if (isToday) {
                    Modifier.border(2.dp, borderColor, CircleShape)
                } else {
                    Modifier
                }
            )
            .clickable(enabled = isCurrentMonth) { 
                if (isCurrentMonth) {
                    view.performHapticFeedback(HapticFeedbackConstants.CLOCK_TICK)
                    onClick()
                }
            },
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Text(
                text = date.dayOfMonth.toString(),
                style = MaterialTheme.typography.bodyMedium,
                fontWeight = if (isToday || isSelected) FontWeight.Bold else FontWeight.Normal,
                color = textColor
            )
            
            // Event indicators
            if (events.isNotEmpty() && isCurrentMonth) {
                Row(
                    horizontalArrangement = Arrangement.spacedBy(2.dp),
                    modifier = Modifier.offset(y = (-2).dp)
                ) {
                    if (hasAnniversary) {
                        EventDot(color = MaterialTheme.colorScheme.tertiary)
                    }
                    if (hasRoundDays) {
                        EventDot(color = MaterialTheme.colorScheme.primary)
                    }
                    if (hasMonthlyAnniversary || hasMilestone) {
                        EventDot(color = MaterialTheme.colorScheme.secondary)
                    }
                    if (hasCustomEvent) {
                        EventDot(color = MaterialTheme.colorScheme.outline)
                    }
                }
            }
        }
    }
}

@Composable
private fun EventDot(
    color: Color,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier.size(4.dp),
        shape = CircleShape,
        color = color
    ) {}
}
