package com.syricoff.daysinlove.widget

import android.appwidget.AppWidgetManager
import android.content.Context
import android.content.Intent
import androidx.glance.appwidget.GlanceAppWidget
import androidx.glance.appwidget.GlanceAppWidgetManager
import androidx.glance.appwidget.GlanceAppWidgetReceiver
import com.syricoff.daysinlove.data.WidgetPreferences
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch

/**
 * Receiver for the Day Counter Widget.
 * Handles widget lifecycle events including cleanup when widgets are removed.
 * Also handles date/time changes to ensure widget always shows correct day count.
 */
class DayCounterWidgetReceiver : GlanceAppWidgetReceiver() {
    
    override val glanceAppWidget: GlanceAppWidget = DayCounterWidget()
    
    private val coroutineScope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

    /**
     * Called when the first widget is added.
     * Starts the periodic update worker.
     */
    override fun onEnabled(context: Context) {
        super.onEnabled(context)
        // Schedule periodic updates when first widget is added
        WidgetUpdateWorker.schedule(context)
    }

    /**
     * Called when the last widget is removed.
     * Cancels the periodic update worker.
     */
    override fun onDisabled(context: Context) {
        super.onDisabled(context)
        // Cancel periodic updates when last widget is removed
        WidgetUpdateWorker.cancel(context)
    }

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
        appWidgetManager: AppWidgetManager,
        appWidgetIds: IntArray
    ) {
        super.onUpdate(context, appWidgetManager, appWidgetIds)
        // Force update all widgets to ensure they show the correct day count
        coroutineScope.launch {
            updateAllWidgets(context)
        }
    }

    /**
     * Handle system broadcasts for date/time changes
     */
    override fun onReceive(context: Context, intent: Intent) {
        super.onReceive(context, intent)
        
        when (intent.action) {
            Intent.ACTION_DATE_CHANGED,
            Intent.ACTION_TIMEZONE_CHANGED,
            Intent.ACTION_TIME_CHANGED,
            Intent.ACTION_BOOT_COMPLETED,
            Intent.ACTION_MY_PACKAGE_REPLACED -> {
                // Update all widgets when date/time changes
                coroutineScope.launch {
                    updateAllWidgets(context)
                }
                // Reschedule worker after boot or app update
                if (intent.action == Intent.ACTION_BOOT_COMPLETED || 
                    intent.action == Intent.ACTION_MY_PACKAGE_REPLACED) {
                    WidgetUpdateWorker.schedule(context)
                }
            }
        }
    }

    /**
     * Updates all widget instances
     */
    private suspend fun updateAllWidgets(context: Context) {
        try {
            val manager = GlanceAppWidgetManager(context)
            val glanceIds = manager.getGlanceIds(DayCounterWidget::class.java)
            glanceIds.forEach { glanceId ->
                glanceAppWidget.update(context, glanceId)
            }
        } catch (e: Exception) {
            // Ignore errors during update
        }
    }
}