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
import com.syricoff.daysinlove.util.DateUtils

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
 * Visual designs available for the home screen widget.
 */
enum class WidgetDesign(val labelResId: Int) {
    CLASSIC(R.string.widget_design_classic),
    MINIMAL(R.string.widget_design_minimal),
    SPLIT(R.string.widget_design_split);

    companion object {
        fun fromName(name: String?): WidgetDesign =
            entries.firstOrNull { it.name == name } ?: CLASSIC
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
    private val KEY_DESIGN = stringPreferencesKey("design")
    private val KEY_DATE_VERSION = intPreferencesKey("start_date_version")

    // Bumped when the meaning of KEY_START_DATE changes.
    // 0/missing = legacy value coming from Material3 DatePicker (UTC midnight),
    // 2 = local midnight epoch millis.
    private const val DATE_VERSION = 2
    
    // Default values
    const val DEFAULT_TITLE = "Days In Love"
    
    /**
     * Data class representing widget configuration
     */
    data class WidgetConfig(
        val title: String = DEFAULT_TITLE,
        val startDateMillis: Long = DateUtils.startOfTodayMillis(),
        val icon: WidgetIcon = WidgetIcon.HEART,
        val theme: ColorSchemeType = ColorSchemeType.MONET,
        val design: WidgetDesign = WidgetDesign.CLASSIC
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
                startDateMillis = resolveStartDate(prefs),
                icon = WidgetIcon.fromOrdinal(prefs[KEY_ICON] ?: 0),
                theme = try {
                    ColorSchemeType.valueOf(prefs[KEY_THEME] ?: ColorSchemeType.MONET.name)
                } catch (e: Exception) {
                    ColorSchemeType.MONET
                },
                design = WidgetDesign.fromName(prefs[KEY_DESIGN])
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
            prefs[KEY_DATE_VERSION] = DATE_VERSION
            prefs[KEY_ICON] = config.icon.ordinal
            prefs[KEY_THEME] = config.theme.name
            prefs[KEY_DESIGN] = config.design.name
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
                startDateMillis = resolveStartDate(prefs),
                icon = WidgetIcon.fromOrdinal(prefs[KEY_ICON] ?: 0),
                theme = try {
                    ColorSchemeType.valueOf(prefs[KEY_THEME] ?: ColorSchemeType.MONET.name)
                } catch (e: Exception) {
                    ColorSchemeType.MONET
                },
                design = WidgetDesign.fromName(prefs[KEY_DESIGN])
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
            startDateMillis = resolveStartDate(prefs),
            icon = WidgetIcon.fromOrdinal(prefs[KEY_ICON] ?: 0),
            theme = try {
                ColorSchemeType.valueOf(prefs[KEY_THEME] ?: ColorSchemeType.MONET.name)
            } catch (e: Exception) {
                ColorSchemeType.MONET
            },
            design = WidgetDesign.fromName(prefs[KEY_DESIGN])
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
     * Resolves the stored start date, migrating legacy values written by
     * Material3 DatePicker (UTC midnight) to local midnight.
     */
    private fun resolveStartDate(prefs: Preferences): Long {
        val stored = prefs[KEY_START_DATE] ?: return DateUtils.startOfTodayMillis()
        val version = prefs[KEY_DATE_VERSION] ?: 0
        return if (version >= DATE_VERSION) {
            stored
        } else {
            DateUtils.localDateToEpochMillis(
                DateUtils.datePickerMillisToLocalDate(stored)
            )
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