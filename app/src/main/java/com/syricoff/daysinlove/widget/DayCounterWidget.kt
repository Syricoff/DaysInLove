package com.syricoff.daysinlove.widget

import android.content.Context
import android.os.Build
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.DpSize
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.datastore.preferences.core.Preferences
import androidx.glance.ColorFilter
import androidx.glance.GlanceId
import androidx.glance.GlanceModifier
import androidx.glance.GlanceTheme
import androidx.glance.Image
import androidx.glance.ImageProvider
import androidx.glance.LocalSize
import androidx.glance.appwidget.GlanceAppWidget
import androidx.glance.appwidget.SizeMode
import androidx.glance.appwidget.cornerRadius
import androidx.glance.appwidget.provideContent
import androidx.glance.background
import androidx.glance.currentState
import androidx.glance.layout.Alignment
import androidx.glance.layout.Box
import androidx.glance.layout.Column
import androidx.glance.layout.ContentScale
import androidx.glance.layout.Spacer
import androidx.glance.layout.fillMaxSize
import androidx.glance.layout.height
import androidx.glance.layout.padding
import androidx.glance.layout.size
import androidx.glance.state.PreferencesGlanceStateDefinition
import androidx.glance.text.FontFamily
import androidx.glance.text.FontWeight
import androidx.glance.text.Text
import androidx.glance.text.TextAlign
import androidx.glance.text.TextStyle
import androidx.glance.unit.ColorProvider
import android.content.Intent
import androidx.glance.action.clickable
import androidx.glance.appwidget.AppWidgetId
import androidx.glance.appwidget.action.actionStartActivity
import androidx.glance.color.ColorProviders
import androidx.glance.material3.ColorProviders as Material3ColorProviders
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.glance.LocalContext
import com.syricoff.daysinlove.MainActivity
import com.syricoff.daysinlove.R
import com.syricoff.daysinlove.data.ColorSchemeType
import com.syricoff.daysinlove.data.WidgetPreferences
import com.syricoff.daysinlove.ui.theme.getStaticColorScheme
import com.syricoff.daysinlove.util.DateUtils

/**
 * Day Counter Widget implementation using Jetpack Glance. Displays the number of days since a
 * configured start date with Material Design 3 styling.
 *
 * Supports:
 * - Dynamic colors on Android 12+ (uses system wallpaper colors)
 * - Static color schemes (Blue, Green, Red, Purple)
 * - Light and dark theme adaptation
 */
class DayCounterWidget : GlanceAppWidget() {

    companion object {
        // Size breakpoints for responsive layout (2x2 default)
        private val SMALL_SIZE = DpSize(146.dp, 146.dp)
        private val MEDIUM_SIZE = DpSize(219.dp, 219.dp)
        private val LARGE_SIZE = DpSize(292.dp, 292.dp)

        // Material Design 3 corner radius for widgets
        val WIDGET_CORNER_RADIUS = 26.dp
    }

    // Use Exact size mode for better compatibility across all devices
    override val sizeMode: SizeMode = SizeMode.Exact

    // Use PreferencesGlanceStateDefinition for proper state management
    override val stateDefinition = PreferencesGlanceStateDefinition

    override suspend fun provideGlance(context: Context, id: GlanceId) {
                // Build an Intent that opens MainActivity and passes the widget id
                val appWidgetId = (id as? AppWidgetId)?.appWidgetId
                val intent = Intent(context, MainActivity::class.java).apply {
                        // Only add widget_id extra if we have a valid ID
                        if (appWidgetId != null && appWidgetId > 0) {
                            putExtra("widget_id", appWidgetId)
                        }
                        flags = Intent.FLAG_ACTIVITY_NEW_TASK
                }

                provideContent {
                        val prefs = currentState<Preferences>()
                        val context = LocalContext.current
                        val defaultTitle = context.getString(R.string.widget_default_title_text)
                        val config = WidgetPreferences.getConfig(prefs, defaultTitle)

                        // Use dynamic colors on Android 12+ (API 31+), fallback otherwise
                        GlanceTheme(colors = getGlanceColorProviders(config.theme)) {
                                WidgetContent(openIntent = intent)
                        }
                }
    }
}

@Composable
private fun getGlanceColorProviders(type: ColorSchemeType): ColorProviders {
    val context = LocalContext.current
    return if (type == ColorSchemeType.MONET) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            Material3ColorProviders(
                light = dynamicLightColorScheme(context),
                dark = dynamicDarkColorScheme(context)
            )
        } else {
            Material3ColorProviders(
                light = getStaticColorScheme(type, false),
                dark = getStaticColorScheme(type, true)
            )
        }
    } else {
        Material3ColorProviders(
            light = getStaticColorScheme(type, false),
            dark = getStaticColorScheme(type, true)
        )
    }
}

/**
 * Main widget content composable with Material Design 3 styling. Adapts layout based on available
 * widget size. Reads state from Glance preferences.
 *
 * Uses Material Design 3 guidelines:
 * - 28dp corner radius for widget background (consistent with MD3 large shape)
 * - Dynamic colors from GlanceTheme or static color schemes
 * - Semi-transparent primary overlay
 * - Icon and day count displayed prominently
 * - Color scheme support for personalization
 */
@Composable
private fun WidgetContent(openIntent: Intent) {
        val size = LocalSize.current
        val prefs = currentState<Preferences>()
        val context = LocalContext.current

        // Read widget configuration using WidgetPreferences
        val config = WidgetPreferences.getConfig(prefs, context.getString(R.string.widget_default_title_text))

        // Calculate day count
        val dayCount = DateUtils.daysBetween(config.startDateMillis)

        val action = actionStartActivity(openIntent)

        WidgetLayout(
                        title = config.title,
                        dayCount = dayCount,
                        iconResId = config.icon.resId,
                        widgetWidth = size.width,
                        modifier = GlanceModifier.clickable(action)
        )
}

/**
 * Shared widget layout composable that can be used both in actual widget and preview. This
 * eliminates code duplication between widget and configuration screen. Uses WidgetSizing for
 * adaptive sizing based on content and dimensions.
 */
@Composable
fun WidgetLayout(
        title: String,
        dayCount: Long,
        iconResId: Int,
        widgetWidth: androidx.compose.ui.unit.Dp,
        modifier: GlanceModifier = GlanceModifier
) {
    val widthValue = widgetWidth.value

    // Calculate sizes using adaptive sizing logic
    val fontSize = WidgetSizing.getDayCountFontSize(widthValue, dayCount)
    val titleFontSize = WidgetSizing.getTitleFontSize(widthValue, title.length)
    val outerPadding = WidgetSizing.getOuterPadding(widthValue)
    
    // Icon size is now proportional to day count font size
    val iconSize = WidgetSizing.getIconSize(fontSize)
    
    // Calculate adaptive spacer heights based on widget size and font sizes
    val titleToCountSpacing = WidgetSizing.getTitleToCountSpacerHeight(widthValue, titleFontSize)
    val countToIconSpacing = WidgetSizing.getCountToIconSpacerHeight(widthValue, fontSize)
    
    // Calculate proportional padding to compensate for font metrics
    val dayCountSpacing = WidgetSizing.getCompactSpacingForFontSize(fontSize)
    
    // Use dynamic Material Design 3 colors from system theme
    val contentColor = GlanceTheme.colors.primary

    // Outer box with surface background
    Box(
            modifier =
                    modifier.fillMaxSize()
                            .cornerRadius(DayCounterWidget.WIDGET_CORNER_RADIUS)
                            .background(GlanceTheme.colors.widgetBackground)
                            .padding(outerPadding),
            contentAlignment = Alignment.Center
    ) {
        // Primary overlay container
        Box(
                modifier =
                        GlanceModifier.fillMaxSize()
                                .cornerRadius(20.dp)
                                .background(GlanceTheme.colors.inversePrimary),
                contentAlignment = Alignment.Center,
        ) {
            // Content column - centered with adaptive spacers
            Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalAlignment = Alignment.CenterVertically,
            ) {
                // Title
                Text(
                        text = title,
                        style =
                                TextStyle(
                                        color = contentColor,
                                        fontSize = titleFontSize,
                                        fontWeight = FontWeight.Bold,
                                        fontFamily = FontFamily("inter"),
                                        textAlign = TextAlign.Center
                                ),
                        maxLines = 1,
                )
                
                // Adaptive spacer between title and day count
                Spacer(modifier = GlanceModifier.height(titleToCountSpacing))

                // Day count with compact padding to compensate for font metrics
                Text(
                        text = dayCount.toString(),
                        style =
                                TextStyle(
                                        color = contentColor,
                                        fontSize = fontSize,
                                        fontWeight = FontWeight.Bold,
                                        fontFamily = FontFamily("inter"),
                                        textAlign = TextAlign.Center
                                ),
                        maxLines = 1,
                        modifier = GlanceModifier.padding(top = dayCountSpacing, bottom = dayCountSpacing)
                )
                
                // Adaptive spacer between day count and icon
                Spacer(modifier = GlanceModifier.height(countToIconSpacing))

                // Icon
                Image(
                        provider = ImageProvider(iconResId),
                        contentDescription = LocalContext.current.getString(R.string.content_description_icon),
                        modifier = GlanceModifier.size(iconSize),
                        colorFilter = ColorFilter.tint(contentColor),
                        contentScale = ContentScale.Fit
                )
            }
        }
    }
}
