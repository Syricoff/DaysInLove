package com.syricoff.daysinlove.domain.models

import androidx.compose.runtime.Immutable
import com.syricoff.daysinlove.data.WidgetIcon

/**
 * Domain model representing widget information
 */
@Immutable
data class WidgetInfo(
    val widgetId: Int,
    val title: String,
    val startDateMillis: Long,
    val icon: WidgetIcon
)
