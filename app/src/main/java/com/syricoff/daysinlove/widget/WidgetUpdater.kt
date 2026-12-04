package com.syricoff.daysinlove.widget

import android.content.Context
import androidx.glance.appwidget.GlanceAppWidgetManager
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch

/**
 * Single entry point for re-rendering every widget instance.
 *
 * Re-rendering is what re-resolves the dynamic Material You palette, so this is
 * called from the widget receiver, the periodic worker, the app-level wallpaper
 * listener and when the app returns to the foreground.
 */
object WidgetUpdater {

    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

    /**
     * Re-renders all widget instances. Exceptions are propagated so callers
     * such as the periodic worker can retry.
     */
    suspend fun updateAll(context: Context) {
        val appContext = context.applicationContext
        val manager = GlanceAppWidgetManager(appContext)
        val widget = DayCounterWidget()
        manager.getGlanceIds(DayCounterWidget::class.java).forEach { glanceId ->
            widget.update(appContext, glanceId)
        }
    }

    /**
     * Fire-and-forget refresh for callers that cannot suspend (broadcast
     * receivers, wallpaper callbacks, activity lifecycle).
     */
    fun requestUpdate(context: Context) {
        val appContext = context.applicationContext
        scope.launch {
            try {
                updateAll(appContext)
            } catch (_: Exception) {
                // Ignore: the periodic worker will refresh again.
            }
        }
    }
}
