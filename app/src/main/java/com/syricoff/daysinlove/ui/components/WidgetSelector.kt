package com.syricoff.daysinlove.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.slideInVertically
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.res.stringResource
import com.syricoff.daysinlove.R
import com.syricoff.daysinlove.domain.models.WidgetInfo

@Composable
fun WidgetSelector(
    widgets: List<WidgetInfo>,
    selectedWidget: WidgetInfo?,
    onWidgetSelected: (WidgetInfo) -> Unit
) {
    Column(
        modifier = Modifier.fillMaxWidth()
    ) {
        Text(
            text = stringResource(R.string.your_memories),
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.padding(horizontal = 24.dp, vertical = 16.dp)
        )
        
        androidx.compose.foundation.lazy.LazyRow(
            contentPadding = PaddingValues(horizontal = 24.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            itemsIndexed(widgets, key = { _, widget -> widget.widgetId }) { _, widget ->
                WidgetListItem(
                    widget = widget,
                    isSelected = widget.widgetId == selectedWidget?.widgetId,
                    onClick = { onWidgetSelected(widget) }
                )
            }
        }
    }
}
