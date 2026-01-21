package com.syricoff.daysinlove.data

import android.content.Context
import androidx.glance.appwidget.GlanceAppWidgetManager
import com.syricoff.daysinlove.domain.models.WidgetInfo
import com.syricoff.daysinlove.widget.DayCounterWidget
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.flowOn

/**
 * Repository for accessing widget data
 */
class WidgetRepository(private val context: Context) {
    
    private val appContext = context.applicationContext
    
    fun getAllWidgets(): Flow<List<WidgetInfo>> = flow {
        val glanceManager = GlanceAppWidgetManager(appContext)
        val glanceIds = glanceManager.getGlanceIds(DayCounterWidget::class.java)
        
        val widgets = glanceIds.mapNotNull { glanceId ->
            try {
                val appWidgetId = glanceManager.getAppWidgetId(glanceId)
                val config = WidgetPreferences.getConfig(appContext, appWidgetId)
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
    }.flowOn(Dispatchers.IO)
}
