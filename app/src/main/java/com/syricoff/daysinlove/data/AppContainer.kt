package com.syricoff.daysinlove.data

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.core.DataStoreFactory
import androidx.datastore.core.handlers.ReplaceFileCorruptionHandler
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import java.io.File

/**
 * Manual dependency container owned by [com.syricoff.daysinlove.DaysInLoveApp].
 *
 * Screens and ViewModels receive repositories from here instead of constructing
 * them with a Context. This keeps object lifetimes predictable and makes it
 * easy to swap fakes in tests later.
 */
class AppContainer(context: Context) {

    private val appContext = context.applicationContext

    val appPreferences: AppPreferences by lazy {
        AppPreferences(appContext)
    }

    val widgetRepository: WidgetRepository by lazy {
        WidgetRepository(appContext)
    }

    val eventTextProvider: EventTextProvider by lazy {
        AndroidEventTextProvider(appContext)
    }

    val calendarExporter: CalendarExporter by lazy {
        AndroidCalendarExporter(appContext)
    }

    private val calendarDataStore: DataStore<CalendarData> by lazy {
        DataStoreFactory.create(
            serializer = CalendarDataSerializer,
            corruptionHandler = ReplaceFileCorruptionHandler { CalendarData() },
            scope = CoroutineScope(SupervisorJob() + Dispatchers.IO),
            produceFile = {
                File(appContext.filesDir, "datastore/calendar_data.json").also {
                    it.parentFile?.mkdirs()
                }
            }
        )
    }

    val calendarRepository: CalendarRepository by lazy {
        CalendarRepository(
            dataStore = calendarDataStore,
            textProvider = eventTextProvider,
            legacyPreferences = appContext.legacyCalendarPreferences
        )
    }
}
