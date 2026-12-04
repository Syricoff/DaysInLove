package com.syricoff.daysinlove.ui.components.calendar

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.syricoff.daysinlove.domain.models.CalendarEvent
import com.syricoff.daysinlove.domain.models.EventType
import com.syricoff.daysinlove.util.HapticUtil
import java.time.LocalDate

/**
 * Simplified day cell: filled primary squircle for selection, ring for today,
 * a heart badge for a widget start date, and at most three event dots.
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
    val view = LocalView.current
    val shape = RoundedCornerShape(14.dp)

    val backgroundColor = when {
        !isCurrentMonth -> Color.Transparent
        isSelected -> MaterialTheme.colorScheme.primary
        isToday -> MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.55f)
        else -> Color.Transparent
    }
    val textColor = when {
        !isCurrentMonth -> MaterialTheme.colorScheme.onSurface.copy(alpha = 0.32f)
        isSelected -> MaterialTheme.colorScheme.onPrimary
        isToday -> MaterialTheme.colorScheme.onPrimaryContainer
        else -> MaterialTheme.colorScheme.onSurface
    }
    val borderColor = when {
        isToday && !isSelected -> MaterialTheme.colorScheme.primary
        else -> Color.Transparent
    }

    Box(
        modifier = modifier
            .aspectRatio(1f)
            .padding(2.dp)
            .clip(shape)
            .background(backgroundColor)
            .then(
                if (isToday && !isSelected) {
                    Modifier.border(1.5.dp, borderColor, shape)
                } else {
                    Modifier
                }
            )
            .clickable(enabled = isCurrentMonth) {
                if (isCurrentMonth) {
                    HapticUtil.performLightHaptic(view)
                    onClick()
                }
            },
        contentAlignment = Alignment.Center
    ) {
        if (isStartDate && isCurrentMonth) {
            Icon(
                imageVector = Icons.Filled.Favorite,
                contentDescription = null,
                tint = if (isSelected) {
                    MaterialTheme.colorScheme.onPrimary
                } else {
                    MaterialTheme.colorScheme.tertiary
                },
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .offset(x = (-4).dp, y = 4.dp)
                    .size(11.dp)
            )
        }

        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Text(
                text = date.dayOfMonth.toString(),
                style = MaterialTheme.typography.labelMedium,
                fontWeight = if (isToday || isSelected) FontWeight.Bold else FontWeight.Normal,
                color = textColor
            )

            if (events.isNotEmpty() && isCurrentMonth) {
                Row(
                    horizontalArrangement = Arrangement.spacedBy(2.dp),
                    modifier = Modifier.offset(y = (-1).dp)
                ) {
                    eventDotColors(events, isSelected).forEach { color ->
                        Surface(
                            modifier = Modifier.size(4.dp),
                            shape = CircleShape,
                            color = color
                        ) {}
                    }
                }
            }
        }
    }
}

private fun eventDotColors(events: List<CalendarEvent>, isSelected: Boolean): List<Color> {
    val colors = mutableListOf<Color>()
    events.take(3).forEach { event ->
        colors += when (event.type) {
            EventType.ANNIVERSARY -> Color(0xFFD9648E)
            EventType.MONTHLY_ANNIVERSARY -> Color(0xFF8A6BBE)
            EventType.MILESTONE -> Color(0xFFB58A3D)
            EventType.ROUND_DAYS -> Color(0xFF3D7BB5)
            EventType.CUSTOM -> Color(0xFF6B8E6B)
        }
    }
    return if (isSelected) colors.map { Color.White.copy(alpha = 0.9f) } else colors
}
