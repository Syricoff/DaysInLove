package com.syricoff.daysinlove.widget

import android.appwidget.AppWidgetManager
import android.content.Context
import android.content.Intent
import androidx.glance.appwidget.GlanceAppWidget
import androidx.glance.appwidget.GlanceAppWidgetReceiver
import com.syricoff.daysinlove.DaysInLoveApp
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

    private companion object {
        // System broadcast sent when the wallpaper (and therefore the Material
        // You palette) changes.
        const val ACTION_WALLPAPER_CHANGED = "android.intent.action.WALLPAPER_CHANGED"
    }
    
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
        
        // Clean up preferences and calendar data for each deleted widget
        coroutineScope.launch {
            val container = (context.applicationContext as DaysInLoveApp).container
            appWidgetIds.forEach { widgetId ->
                WidgetPreferences.deletePreferences(context, widgetId)
                container.calendarRepository.deleteWidgetData(widgetId)
            }
        }
    }
    
    /**
     * Called when widget update is requested.
     * GlanceAppWidgetReceiver already updates every widget id it receives, so
     * no additional refresh is scheduled here.
     */
    override fun onUpdate(
        context: Context,
        appWidgetManager: AppWidgetManager,
        appWidgetIds: IntArray
    ) {
        super.onUpdate(context, appWidgetManager, appWidgetIds)
    }

    /**
     * Handle system broadcasts for date/time changes and Material You palette
     * changes. Wallpaper changes require an explicit widget refresh because the
     * launcher does not re-render app widgets automatically.
     */
    override fun onReceive(context: Context, intent: Intent) {
        super.onReceive(context, intent)

        val action = intent.action ?: return
        val shouldUpdateWidgets = action == ACTION_WALLPAPER_CHANGED ||
            action == Intent.ACTION_DATE_CHANGED ||
            action == Intent.ACTION_TIMEZONE_CHANGED ||
            action == Intent.ACTION_TIME_CHANGED ||
            action == Intent.ACTION_BOOT_COMPLETED ||
            action == Intent.ACTION_MY_PACKAGE_REPLACED

        if (shouldUpdateWidgets) {
            // Keep the broadcast alive until Glance has re-rendered the widgets.
            val pendingResult = goAsync()
            coroutineScope.launch {
                try {
                    WidgetUpdater.updateAll(context)
                } catch (_: Exception) {
                    // Ignore: the periodic worker will retry.
                } finally {
                    pendingResult.finish()
                }
            }
        }

        // Reschedule worker after boot or app update.
        if (action == Intent.ACTION_BOOT_COMPLETED ||
            action == Intent.ACTION_MY_PACKAGE_REPLACED
        ) {
            WidgetUpdateWorker.schedule(context)
        }
    }
}