package com.syricoff.daysinlove.widget

import android.content.Context
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.DpSize
import androidx.compose.ui.unit.dp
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
import androidx.glance.text.FontFamily
import androidx.glance.text.FontWeight
import androidx.glance.text.Text
import androidx.glance.text.TextAlign
import androidx.glance.text.TextStyle
import com.syricoff.daysinlove.data.WidgetPreferences
import com.syricoff.daysinlove.util.DateUtils

/**
 * Day Counter Widget implementation using Jetpack Glance. Displays the number of days since a
 * configured start date with Material Design 3 styling.
 *
 * Supports:
 * - Dynamic colors on Android 12+ (uses system wallpaper colors)
 * - Fallback color scheme for older Android versions
 * - Light and dark theme adaptation
 */
class DayCounterWidget : GlanceAppWidget() {

    companion object {
        // Size breakpoints for responsive layout
        private val SMALL_SIZE = DpSize(120.dp, 72.dp)
        private val MEDIUM_SIZE = DpSize(180.dp, 100.dp)
        private val LARGE_SIZE = DpSize(250.dp, 140.dp)

        // Material Design 3 corner radius for widgets
        val WIDGET_CORNER_RADIUS = 26.dp
    }

    override val sizeMode: SizeMode =
            SizeMode.Responsive(setOf(SMALL_SIZE, MEDIUM_SIZE, LARGE_SIZE))

    override suspend fun provideGlance(context: Context, id: GlanceId) {
        provideContent {
            // Use dynamic colors on Android 12+ (API 31+), fallback otherwise
            GlanceTheme(
                    colors =
                        GlanceTheme
                                .colors // Uses dynamic colors automatically on Android 12+
            ) { WidgetContent() }
        }
    }
}

/**
 * Main widget content composable with Material Design 3 styling. Adapts layout based on available
 * widget size. Reads state from Glance preferences.
 *
 * Uses Material Design 3 guidelines:
 * - 28dp corner radius for widget background (consistent with MD3 large shape)
 * - Dynamic colors from GlanceTheme
 * - Semi-transparent primary overlay
 * - Icon and day count displayed prominently
 */
@Composable
private fun WidgetContent() {
    val size = LocalSize.current
    val prefs = currentState<Preferences>()

    // Read widget configuration using WidgetPreferences
    val config = WidgetPreferences.getConfig(prefs)

    // Calculate day count
    val dayCount = DateUtils.daysBetween(config.startDateMillis)

    WidgetLayout(
            title = config.title,
            dayCount = dayCount,
            iconResId = config.icon.resId,
            widgetWidth = size.width,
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
                                        color = GlanceTheme.colors.primary,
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
                                        color = GlanceTheme.colors.primary,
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
                        contentDescription = "Icon",
                        modifier = GlanceModifier.size(iconSize),
                        colorFilter = ColorFilter.tint(GlanceTheme.colors.primary),
                        contentScale = ContentScale.Fit
                )
            }
        }
    }
}
