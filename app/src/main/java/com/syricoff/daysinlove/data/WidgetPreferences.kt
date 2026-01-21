package com.syricoff.daysinlove.data

import android.content.Context
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.glance.GlanceId
import androidx.glance.appwidget.GlanceAppWidgetManager
import androidx.glance.appwidget.state.getAppWidgetState
import androidx.glance.appwidget.state.updateAppWidgetState
import androidx.glance.state.PreferencesGlanceStateDefinition
import com.syricoff.daysinlove.R

/**
 * Available icons for widget display
 */
enum class WidgetIcon(val resId: Int, val labelResId: Int) {
    HEART(R.drawable.ic_heart, R.string.icon_heart),
    RING(R.drawable.ic_ring, R.string.icon_ring),
    INFINITY(R.drawable.ic_infinity, R.string.icon_infinity),
    STAR(R.drawable.ic_star, R.string.icon_star),
    CAKE(R.drawable.ic_cake, R.string.icon_cake);

    companion object {
        fun fromOrdinal(ordinal: Int): WidgetIcon = entries.getOrElse(ordinal) { HEART }
    }
}

/**
 * Widget state management using Glance preferences.
 * Provides a clean API for reading and writing widget configuration.
 */
object WidgetPreferences {
    // Preference keys for widget state
    private val KEY_TITLE = stringPreferencesKey("title")
    private val KEY_START_DATE = longPreferencesKey("start_date")
    private val KEY_ICON = intPreferencesKey("icon")
    private val KEY_THEME = stringPreferencesKey("theme")
    
    // Default values
    const val DEFAULT_TITLE = "Day`s In Love"
    
    /**
     * Data class representing widget configuration
     */
    data class WidgetConfig(
        val title: String = DEFAULT_TITLE,
        val startDateMillis: Long = System.currentTimeMillis(),
        val icon: WidgetIcon = WidgetIcon.HEART,
        val theme: ColorSchemeType = ColorSchemeType.MONET
    )
    
    /**
     * Reads widget configuration from Glance state
     */
    suspend fun getConfig(context: Context, appWidgetId: Int): WidgetConfig {
        return try {
            val glanceId = getGlanceId(context, appWidgetId)
            val prefs = getAppWidgetState<Preferences>(
                context,
                PreferencesGlanceStateDefinition,
                glanceId
            )
            
            WidgetConfig(
                title = prefs[KEY_TITLE] ?: context.getString(R.string.widget_default_title_text),
                startDateMillis = prefs[KEY_START_DATE] ?: System.currentTimeMillis(),
                icon = WidgetIcon.fromOrdinal(prefs[KEY_ICON] ?: 0),
                theme = try {
                    ColorSchemeType.valueOf(prefs[KEY_THEME] ?: ColorSchemeType.MONET.name)
                } catch (e: Exception) {
                    ColorSchemeType.MONET
                }
            )
        } catch (e: Exception) {
            // Return defaults if state doesn't exist yet
            WidgetConfig()
        }
    }
    
    /**
     * Saves widget configuration to Glance state
     */
    suspend fun saveConfig(
        context: Context,
        appWidgetId: Int,
        config: WidgetConfig
    ) {
        val glanceId = getGlanceId(context, appWidgetId)
        updateAppWidgetState(context, glanceId) { prefs ->
            prefs[KEY_TITLE] = config.title
            prefs[KEY_START_DATE] = config.startDateMillis
            prefs[KEY_ICON] = config.icon.ordinal
            prefs[KEY_THEME] = config.theme.name
        }
    }
    
    /**
     * Reads widget configuration from Glance state using GlanceId
     */
    suspend fun getConfig(context: Context, glanceId: GlanceId): WidgetConfig {
        return try {
            val prefs = getAppWidgetState<Preferences>(
                context,
                PreferencesGlanceStateDefinition,
                glanceId
            )
            
            WidgetConfig(
                title = prefs[KEY_TITLE] ?: context.getString(R.string.widget_default_title_text),
                startDateMillis = prefs[KEY_START_DATE] ?: System.currentTimeMillis(),
                icon = WidgetIcon.fromOrdinal(prefs[KEY_ICON] ?: 0),
                theme = try {
                    ColorSchemeType.valueOf(prefs[KEY_THEME] ?: ColorSchemeType.MONET.name)
                } catch (e: Exception) {
                    ColorSchemeType.MONET
                }
            )
        } catch (e: Exception) {
            WidgetConfig()
        }
    }
    
    /**
     * Reads widget configuration from Preferences (for use in Composable)
     */
    fun getConfig(prefs: Preferences, defaultTitle: String = DEFAULT_TITLE): WidgetConfig {
        return WidgetConfig(
            title = prefs[KEY_TITLE] ?: defaultTitle,
            startDateMillis = prefs[KEY_START_DATE] ?: System.currentTimeMillis(),
            icon = WidgetIcon.fromOrdinal(prefs[KEY_ICON] ?: 0),
            theme = try {
                ColorSchemeType.valueOf(prefs[KEY_THEME] ?: ColorSchemeType.MONET.name)
            } catch (e: Exception) {
                ColorSchemeType.MONET
            }
        )
    }
    
    /**
     * Deletes widget preferences (called when widget is removed)
     */
    suspend fun deletePreferences(context: Context, appWidgetId: Int) {
        try {
            val glanceId = getGlanceId(context, appWidgetId)
            updateAppWidgetState(context, glanceId) { prefs ->
                prefs.clear()
            }
        } catch (e: Exception) {
            // Widget might already be deleted
        }
    }
    
    /**
     * Helper to get GlanceId from appWidgetId
     */
    private suspend fun getGlanceId(context: Context, appWidgetId: Int): GlanceId {
        val glanceManager = GlanceAppWidgetManager(context)
        return glanceManager.getGlanceIdBy(appWidgetId)
    }
}