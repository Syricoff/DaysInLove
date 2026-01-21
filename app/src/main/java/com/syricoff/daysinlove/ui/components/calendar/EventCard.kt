package com.syricoff.daysinlove.ui.components.calendar

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Celebration
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.Event
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.syricoff.daysinlove.R
import com.syricoff.daysinlove.domain.models.CalendarEvent
import com.syricoff.daysinlove.domain.models.EventType
import com.syricoff.daysinlove.util.DateUtils
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId
import java.time.temporal.ChronoUnit

/**
 * Card displaying a calendar event in a list
 */
@Composable
fun EventCard(
    event: CalendarEvent,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    // Calculate days until using proper date comparison
    val eventDate = Instant.ofEpochMilli(event.dateMillis)
        .atZone(ZoneId.systemDefault())
        .toLocalDate()
    val today = LocalDate.now()
    val daysUntil = ChronoUnit.DAYS.between(today, eventDate).toInt()
    val isPast = daysUntil < 0
    
    val containerColor = when (event.type) {
        EventType.ANNIVERSARY -> if (isPast) 
            MaterialTheme.colorScheme.surfaceVariant 
        else 
            MaterialTheme.colorScheme.tertiaryContainer
        EventType.MONTHLY_ANNIVERSARY -> if (isPast) 
            MaterialTheme.colorScheme.surfaceVariant 
        else 
            MaterialTheme.colorScheme.secondaryContainer
        EventType.MILESTONE -> if (isPast) 
            MaterialTheme.colorScheme.surfaceVariant 
        else 
            MaterialTheme.colorScheme.secondaryContainer
        EventType.ROUND_DAYS -> if (isPast) 
            MaterialTheme.colorScheme.surfaceVariant 
        else 
            MaterialTheme.colorScheme.primaryContainer
        EventType.CUSTOM -> if (isPast) 
            MaterialTheme.colorScheme.surfaceVariant 
        else 
            MaterialTheme.colorScheme.surfaceContainerHigh
    }
    
    val contentColor = when (event.type) {
        EventType.ANNIVERSARY -> if (isPast) 
            MaterialTheme.colorScheme.onSurfaceVariant 
        else 
            MaterialTheme.colorScheme.onTertiaryContainer
        EventType.MONTHLY_ANNIVERSARY -> if (isPast) 
            MaterialTheme.colorScheme.onSurfaceVariant 
        else 
            MaterialTheme.colorScheme.onSecondaryContainer
        EventType.MILESTONE -> if (isPast) 
            MaterialTheme.colorScheme.onSurfaceVariant 
        else 
            MaterialTheme.colorScheme.onSecondaryContainer
        EventType.ROUND_DAYS -> if (isPast) 
            MaterialTheme.colorScheme.onSurfaceVariant 
        else 
            MaterialTheme.colorScheme.onPrimaryContainer
        EventType.CUSTOM -> if (isPast) 
            MaterialTheme.colorScheme.onSurfaceVariant 
        else 
            MaterialTheme.colorScheme.onSurface
    }
    
    val eventIcon = when (event.type) {
        EventType.ANNIVERSARY -> Icons.Filled.Celebration
        EventType.MONTHLY_ANNIVERSARY -> Icons.Filled.Favorite
        EventType.MILESTONE -> Icons.Filled.Star
        EventType.ROUND_DAYS -> Icons.Filled.EmojiEvents
        EventType.CUSTOM -> Icons.Filled.Event
    }
    
    Card(
        modifier = modifier
            .fillMaxWidth()
            .clickable(onClick = onClick),
        colors = CardDefaults.cardColors(containerColor = containerColor),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp),
        shape = MaterialTheme.shapes.medium
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Event icon
            Surface(
                shape = MaterialTheme.shapes.small,
                color = contentColor.copy(alpha = 0.15f)
            ) {
                Icon(
                    imageVector = eventIcon,
                    contentDescription = null,
                    modifier = Modifier
                        .padding(8.dp)
                        .size(20.dp),
                    tint = contentColor
                )
            }
            
            Spacer(modifier = Modifier.width(12.dp))
            
            // Event info
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = event.displayTitle,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = contentColor,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                
                Spacer(modifier = Modifier.height(2.dp))
                
                Text(
                    text = DateUtils.formatDate(event.dateMillis),
                    style = MaterialTheme.typography.bodyMedium,
                    color = contentColor.copy(alpha = 0.8f)
                )
                
                // Show note preview if available
                if (!event.note.isNullOrBlank()) {
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = event.note,
                        style = MaterialTheme.typography.bodySmall,
                        color = contentColor.copy(alpha = 0.7f),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
            
            Spacer(modifier = Modifier.width(12.dp))
            
            // Days counter
            Column(horizontalAlignment = Alignment.End) {
                Text(
                    text = if (isPast) "${-daysUntil}" else "$daysUntil",
                    style = MaterialTheme.typography.headlineSmall,
                    fontWeight = FontWeight.Bold,
                    color = contentColor
                )
                Text(
                    text = if (isPast) 
                        pluralStringResource(R.plurals.days_ago_suffix, -daysUntil) 
                    else if (daysUntil == 0) 
                        stringResource(R.string.today) 
                    else 
                        pluralStringResource(R.plurals.days_suffix, daysUntil),
                    style = MaterialTheme.typography.labelSmall,
                    color = contentColor.copy(alpha = 0.8f)
                )
            }
        }
    }
}
