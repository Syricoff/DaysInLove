package com.syricoff.daysinlove.domain.models

import com.syricoff.daysinlove.data.WidgetIcon

/**
 * Domain model representing widget information
 */
data class WidgetInfo(
    val widgetId: Int,
    val title: String,
    val startDateMillis: Long,
    val icon: WidgetIcon
)
