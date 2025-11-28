package com.syricoff.daysinlove.widget

import android.content.Context
import androidx.glance.appwidget.GlanceAppWidgetReceiver
import com.syricoff.daysinlove.data.WidgetPreferences
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch

/**
 * Receiver for the Day Counter Widget.
 * Handles widget lifecycle events including cleanup when widgets are removed.
 */
class DayCounterWidgetReceiver : GlanceAppWidgetReceiver() {
    
    override val glanceAppWidget = DayCounterWidget()
    
    private val coroutineScope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

    /**
     * Called when one or more widgets are deleted.
     * Cleans up stored preferences for each deleted widget ID.
     * Requirements: 6.2
     */
    override fun onDeleted(context: Context, appWidgetIds: IntArray) {
        super.onDeleted(context, appWidgetIds)
        
        // Clean up preferences for each deleted widget
        appWidgetIds.forEach { widgetId ->
            coroutineScope.launch {
                WidgetPreferences.deletePreferences(context, widgetId)
            }
        }
    }
    
    /**
     * Called when widget update is requested.
     * Ensures the widget is properly updated with latest data.
     */
    override fun onUpdate(
        context: Context,
        appWidgetManager: android.appwidget.AppWidgetManager,
        appWidgetIds: IntArray
    ) {
        super.onUpdate(context, appWidgetManager, appWidgetIds)
        // GlanceAppWidgetReceiver handles the actual update via glanceAppWidget
        // This ensures widgets are refreshed with current data from DataStore
    }
}