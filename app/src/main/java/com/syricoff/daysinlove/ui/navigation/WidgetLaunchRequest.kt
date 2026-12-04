package com.syricoff.daysinlove.ui.navigation

/**
 * A request to open the app on a specific widget page.
 *
 * [requestId] makes repeated taps on the same widget observable: assigning a
 * new request instance re-runs effects even when the widget id did not change.
 */
data class WidgetLaunchRequest(
    val widgetId: Int,
    val requestId: Long = System.nanoTime()
)

const val EXTRA_WIDGET_ID = "widget_id"
