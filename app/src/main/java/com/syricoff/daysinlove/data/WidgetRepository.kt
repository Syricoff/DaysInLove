package com.syricoff.daysinlove.data

import android.content.Context
import androidx.glance.appwidget.GlanceAppWidgetManager
import com.syricoff.daysinlove.domain.models.WidgetInfo
import com.syricoff.daysinlove.widget.DayCounterWidget
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow

/**
 * Repository for accessing widget data
 */
class WidgetRepository(private val context: Context) {
    
    suspend fun getAllWidgets(): Flow<List<WidgetInfo>> = flow {
        val glanceManager = GlanceAppWidgetManager(context)
        val glanceIds = glanceManager.getGlanceIds(DayCounterWidget::class.java)
        
        val widgets = glanceIds.mapNotNull { glanceId ->
            try {
                val appWidgetId = glanceManager.getAppWidgetId(glanceId)
                val config = WidgetPreferences.getConfig(context, appWidgetId)
                WidgetInfo(
                    widgetId = appWidgetId,
                    title = config.title,
                    startDateMillis = config.startDateMillis,
                    icon = config.icon
                )
            } catch (e: Exception) {
                null
            }
        }
        
        emit(widgets)
    }
}
