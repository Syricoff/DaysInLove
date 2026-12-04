package com.syricoff.daysinlove.data

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore

/**
 * Legacy Preferences DataStore that stored calendar data as JSON strings.
 * It is kept only to migrate existing installs to [CalendarData].
 */
internal val Context.legacyCalendarPreferences: DataStore<Preferences> by
    preferencesDataStore("calendar_preferences")

internal object LegacyCalendarKeys {
    val CUSTOMIZATIONS = stringPreferencesKey("event_customizations")
    val CUSTOM_EVENTS = stringPreferencesKey("custom_events")
}
