package com.syricoff.daysinlove.ui.components.calendar

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Celebration
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.Event
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.SheetState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.syricoff.daysinlove.R
import com.syricoff.daysinlove.domain.models.CalendarEvent
import com.syricoff.daysinlove.domain.models.EventType
import com.syricoff.daysinlove.util.DateUtils
import java.time.LocalDate
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.util.Locale

/**
 * Bottom sheet for viewing and editing event details
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun EventDetailSheet(
    event: CalendarEvent,
    onDismiss: () -> Unit,
    onSave: (customTitle: String?, note: String?) -> Unit,
    onExportToCalendar: () -> Unit,
    sheetState: SheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
    modifier: Modifier = Modifier
) {
    var editedTitle by remember(event) { mutableStateOf(event.displayTitle) }
    var editedNote by remember(event) { mutableStateOf(event.note ?: "") }
    var isEditing by remember { mutableStateOf(false) }
    
    val eventIcon = when (event.type) {
        EventType.ANNIVERSARY -> Icons.Filled.Celebration
        EventType.MONTHLY_ANNIVERSARY -> Icons.Filled.Favorite
        EventType.MILESTONE -> Icons.Filled.Star
        EventType.ROUND_DAYS -> Icons.Filled.EmojiEvents
        EventType.CUSTOM -> Icons.Filled.Event
    }
    
    val eventTypeLabel = when (event.type) {
        EventType.ANNIVERSARY -> stringResource(R.string.event_type_anniversary)
        EventType.MONTHLY_ANNIVERSARY -> stringResource(R.string.event_type_monthly_anniversary)
        EventType.MILESTONE -> stringResource(R.string.event_type_milestone)
        EventType.ROUND_DAYS -> stringResource(R.string.event_type_days_milestone)
        EventType.CUSTOM -> stringResource(R.string.event_type_custom)
    }
    
    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = MaterialTheme.colorScheme.surface,
        modifier = modifier
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 24.dp)
                .padding(bottom = 32.dp)
                .verticalScroll(rememberScrollState())
        ) {
            // Header with event type icon
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.fillMaxWidth()
            ) {
                Surface(
                    shape = MaterialTheme.shapes.medium,
                    color = when (event.type) {
                        EventType.ANNIVERSARY -> MaterialTheme.colorScheme.tertiaryContainer
                        EventType.MONTHLY_ANNIVERSARY -> MaterialTheme.colorScheme.secondaryContainer
                        EventType.MILESTONE -> MaterialTheme.colorScheme.secondaryContainer
                        EventType.ROUND_DAYS -> MaterialTheme.colorScheme.primaryContainer
                        EventType.CUSTOM -> MaterialTheme.colorScheme.surfaceContainerHigh
                    }
                ) {
                    Icon(
                        imageVector = eventIcon,
                        contentDescription = null,
                        modifier = Modifier
                            .padding(12.dp)
                            .size(24.dp),
                        tint = when (event.type) {
                            EventType.ANNIVERSARY -> MaterialTheme.colorScheme.onTertiaryContainer
                            EventType.MONTHLY_ANNIVERSARY -> MaterialTheme.colorScheme.onSecondaryContainer
                            EventType.MILESTONE -> MaterialTheme.colorScheme.onSecondaryContainer
                            EventType.ROUND_DAYS -> MaterialTheme.colorScheme.onPrimaryContainer
                            EventType.CUSTOM -> MaterialTheme.colorScheme.onSurface
                        }
                    )
                }
                
                Spacer(modifier = Modifier.width(16.dp))
                
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = eventTypeLabel,
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Text(
                        text = DateUtils.formatDate(event.dateMillis),
                        style = MaterialTheme.typography.bodyMedium,
                        fontWeight = FontWeight.Medium,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                }
                
                if (!isEditing && event.type != EventType.CUSTOM) {
                    IconButton(onClick = { isEditing = true }) {
                        Icon(
                            imageVector = Icons.Filled.Edit,
                            contentDescription = stringResource(R.string.action_edit),
                            tint = MaterialTheme.colorScheme.primary
                        )
                    }
                }
            }
            
            Spacer(modifier = Modifier.height(24.dp))
            
            // Title section
            if (isEditing) {
                OutlinedTextField(
                    value = editedTitle,
                    onValueChange = { editedTitle = it },
                    label = { Text(stringResource(R.string.label_title)) },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
            } else {
                Text(
                    text = event.displayTitle,
                    style = MaterialTheme.typography.headlineSmall,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface
                )
                
                // Show original title if customized
                if (event.customTitle != null && event.customTitle != event.originalTitle) {
                    Text(
                        text = stringResource(R.string.label_originally, event.originalTitle),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
            
            Spacer(modifier = Modifier.height(16.dp))
            
            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f))
            
            Spacer(modifier = Modifier.height(16.dp))
            
            // Note section
            Text(
                text = stringResource(R.string.label_note),
                style = MaterialTheme.typography.labelLarge,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurface
            )
            
            Spacer(modifier = Modifier.height(8.dp))
            
            if (isEditing || event.type == EventType.CUSTOM) {
                OutlinedTextField(
                    value = editedNote,
                    onValueChange = { editedNote = it },
                    label = { Text(stringResource(R.string.hint_add_note_placeholder)) },
                    minLines = 3,
                    maxLines = 6,
                    modifier = Modifier.fillMaxWidth()
                )
            } else if (event.note.isNullOrBlank()) {
                TextButton(
                    onClick = { isEditing = true }
                ) {
                    Text(stringResource(R.string.action_add_note))
                }
            } else {
                Text(
                    text = event.note,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            
            Spacer(modifier = Modifier.height(24.dp))
            
            // Action buttons
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                OutlinedButton(
                    onClick = onExportToCalendar,
                    modifier = Modifier.weight(1f)
                ) {
                    Icon(
                        imageVector = Icons.Filled.Event,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(stringResource(R.string.action_add_to_calendar))
                }
                
                if (isEditing) {
                    Button(
                        onClick = {
                            val customTitle = editedTitle.takeIf { 
                                it.isNotBlank() && it != event.originalTitle 
                            }
                            val note = editedNote.takeIf { it.isNotBlank() }
                            onSave(customTitle, note)
                            isEditing = false
                        },
                        modifier = Modifier.weight(1f)
                    ) {
                        Text(stringResource(R.string.action_save))
                    }
                }
            }
        }
    }
}

/**
 * Bottom sheet for adding a new custom event
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddEventSheet(
    date: LocalDate,
    onDismiss: () -> Unit,
    onSave: (title: String, note: String?) -> Unit,
    sheetState: SheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
    modifier: Modifier = Modifier
) {
    var title by remember { mutableStateOf("") }
    var note by remember { mutableStateOf("") }
    var titleError by remember { mutableStateOf(false) }
    
    val formattedDate = remember(date) {
        date.format(DateTimeFormatter.ofPattern("d MMMM yyyy", Locale.getDefault()))
    }
    
    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = MaterialTheme.colorScheme.surface,
        modifier = modifier
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 24.dp)
                .padding(bottom = 32.dp)
                .verticalScroll(rememberScrollState())
        ) {
            Text(
                text = stringResource(R.string.title_new_event),
                style = MaterialTheme.typography.headlineSmall,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurface
            )
            
            Spacer(modifier = Modifier.height(4.dp))
            
            Text(
                text = formattedDate,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            
            Spacer(modifier = Modifier.height(24.dp))
            
            OutlinedTextField(
                value = title,
                onValueChange = { 
                    title = it
                    titleError = false
                },
                label = { Text(stringResource(R.string.label_title)) },
                placeholder = { Text(stringResource(R.string.hint_event_title)) },
                singleLine = true,
                isError = titleError,
                supportingText = if (titleError) {
                    { Text(stringResource(R.string.error_title_required)) }
                } else null,
                modifier = Modifier.fillMaxWidth()
            )
            
            Spacer(modifier = Modifier.height(16.dp))
            
            OutlinedTextField(
                value = note,
                onValueChange = { note = it },
                label = { Text(stringResource(R.string.label_note_optional)) },
                placeholder = { Text(stringResource(R.string.hint_note_optional)) },
                minLines = 3,
                maxLines = 6,
                modifier = Modifier.fillMaxWidth()
            )
            
            Spacer(modifier = Modifier.height(24.dp))
            
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                OutlinedButton(
                    onClick = onDismiss,
                    modifier = Modifier.weight(1f)
                ) {
                    Text(stringResource(R.string.action_cancel))
                }
                
                Button(
                    onClick = {
                        if (title.isBlank()) {
                            titleError = true
                        } else {
                            onSave(title, note.takeIf { it.isNotBlank() })
                        }
                    },
                    modifier = Modifier.weight(1f)
                ) {
                    Text(stringResource(R.string.action_save))
                }
            }
        }
    }
}
