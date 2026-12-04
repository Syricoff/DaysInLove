package com.syricoff.daysinlove.ui.components.calendar

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Celebration
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.Event
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.Star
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
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.util.Locale
import java.time.temporal.ChronoUnit

/** Neutral agenda row with a type-tinted icon and a days counter. */
@Composable
fun AgendaRow(
    event: CalendarEvent,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val eventDate = DateUtils.epochMillisToLocalDate(event.dateMillis)
    val daysUntil = ChronoUnit.DAYS.between(LocalDate.now(), eventDate).toInt()
    val isPast = daysUntil < 0

    Surface(
        modifier = modifier
            .fillMaxWidth()
            .clickable(onClick = onClick),
        shape = MaterialTheme.shapes.large,
        color = MaterialTheme.colorScheme.surfaceContainerLow
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Surface(
                shape = MaterialTheme.shapes.medium,
                color = iconContainerColor(event.type),
                contentColor = iconContentColor(event.type)
            ) {
                Box(
                    modifier = Modifier.size(40.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = eventIcon(event.type),
                        contentDescription = null,
                        modifier = Modifier.size(20.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.width(12.dp))

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = event.displayTitle,
                    style = MaterialTheme.typography.titleSmallEmphasized,
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = DateUtils.formatDate(event.dateMillis),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                if (!event.note.isNullOrBlank()) {
                    Text(
                        text = event.note,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.8f),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }

            Spacer(modifier = Modifier.width(8.dp))

            Column(horizontalAlignment = Alignment.End) {
                Text(
                    text = if (isPast) "${-daysUntil}" else "$daysUntil",
                    style = MaterialTheme.typography.titleLargeEmphasized,
                    color = if (isPast) {
                        MaterialTheme.colorScheme.onSurfaceVariant
                    } else {
                        MaterialTheme.colorScheme.onSurface
                    }
                )
                Text(
                    text = when {
                        isPast -> pluralStringResource(
                            R.plurals.days_ago_suffix,
                            -daysUntil,
                            -daysUntil
                        )
                        daysUntil == 0 -> stringResource(R.string.today)
                        else -> pluralStringResource(R.plurals.days_suffix, daysUntil, daysUntil)
                    },
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}

@Composable
fun AgendaDateHeader(
    date: LocalDate,
    modifier: Modifier = Modifier
) {
    val formatter = DateTimeFormatter.ofPattern("EEEE, d MMMM", Locale.getDefault())
    val label = date.format(formatter)
        .replaceFirstChar { if (it.isLowerCase()) it.titlecase(Locale.getDefault()) else it.toString() }

    Surface(
        modifier = modifier.fillMaxWidth(),
        color = MaterialTheme.colorScheme.surface
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelLargeEmphasized,
            color = MaterialTheme.colorScheme.primary,
            modifier = Modifier.padding(horizontal = 4.dp, vertical = 10.dp)
        )
    }
}

private fun eventIcon(type: EventType) = when (type) {
    EventType.ANNIVERSARY -> Icons.Filled.Celebration
    EventType.MONTHLY_ANNIVERSARY -> Icons.Filled.Favorite
    EventType.MILESTONE -> Icons.Filled.Star
    EventType.ROUND_DAYS -> Icons.Filled.EmojiEvents
    EventType.CUSTOM -> Icons.Filled.Event
}

@Composable
private fun iconContainerColor(type: EventType) = when (type) {
    EventType.ANNIVERSARY -> MaterialTheme.colorScheme.tertiaryContainer
    EventType.MONTHLY_ANNIVERSARY -> MaterialTheme.colorScheme.secondaryContainer
    EventType.MILESTONE -> MaterialTheme.colorScheme.secondaryContainer
    EventType.ROUND_DAYS -> MaterialTheme.colorScheme.primaryContainer
    EventType.CUSTOM -> MaterialTheme.colorScheme.surfaceContainerHighest
}

@Composable
private fun iconContentColor(type: EventType) = when (type) {
    EventType.ANNIVERSARY -> MaterialTheme.colorScheme.onTertiaryContainer
    EventType.MONTHLY_ANNIVERSARY -> MaterialTheme.colorScheme.onSecondaryContainer
    EventType.MILESTONE -> MaterialTheme.colorScheme.onSecondaryContainer
    EventType.ROUND_DAYS -> MaterialTheme.colorScheme.onPrimaryContainer
    EventType.CUSTOM -> MaterialTheme.colorScheme.onSurfaceVariant
}
